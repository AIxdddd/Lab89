package com.example.lab1

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.lab1.ui.theme.Lab1Theme

class ComposeAdminActivity : ComponentActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this)
        sharedPreferences = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        setContent {
            Lab1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AdminScreen(
                        dbHelper = dbHelper,
                        sharedPreferences = sharedPreferences,
                        onNavigateToRegister = {
                            // Переход к регистрации нового пользователя
                            val registerIntent = Intent(this@ComposeAdminActivity, ComposeRegisterActivity::class.java)
                            startActivity(registerIntent)
                        },
                        onBackPressed = {
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        // При возвращении на экран обновляем данные
        recreate()
        android.util.Log.i("ComposeAdminActivity", "onRestart")
    }

    override fun onStart() {
        super.onStart()
        android.util.Log.i("ComposeAdminActivity", "onStart")
    }

    override fun onResume() {
        super.onResume()
        android.util.Log.i("ComposeAdminActivity", "onResume")
    }

    override fun onPause() {
        super.onPause()
        android.util.Log.i("ComposeAdminActivity", "onPause")
    }

    override fun onStop() {
        super.onStop()
        android.util.Log.i("ComposeAdminActivity", "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        android.util.Log.i("ComposeAdminActivity", "onDestroy")
    }
}

@Composable
fun AdminScreen(
    dbHelper: DatabaseHelper,
    sharedPreferences: SharedPreferences,
    onNavigateToRegister: () -> Unit,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Состояние для списка пользователей
    val usersState = remember { mutableStateOf<List<User>>(emptyList()) }
    val isLoading = remember { mutableStateOf(false) }

    // Функция загрузки пользователей
    fun loadUsers() {
        scope.launch {
            isLoading.value = true
            try {
                val users = withContext(Dispatchers.IO) {
                    dbHelper.getAllUsers()
                }
                usersState.value = users
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка загрузки пользователей", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading.value = false
            }
        }
    }

    // Загружаем пользователей при создании экрана
    LaunchedEffect(Unit) {
        loadUsers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок
        Text(
            text = "Администрирование",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        // Панель управления
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Кнопка назад
            Button(
                onClick = onBackPressed,
                modifier = Modifier.weight(1f)
            ) {
                Text("Назад")
            }

            // Кнопка добавления тестовых пользователей
            Button(
                onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            // Добавляем тестовых пользователей
                            val testUsers = listOf(
                                User(
                                    login = "test1@example.com",
                                    password = "password123",
                                    name = "Тестовый Пользователь 1",
                                    birthDate = "01.01.1990",
                                    gender = "Мужской",
                                    isAdmin = false
                                ),
                                User(
                                    login = "test2@example.com",
                                    password = "password123",
                                    name = "Тестовая Пользователь 2",
                                    birthDate = "15.05.1995",
                                    gender = "Женский",
                                    isAdmin = false
                                ),
                                User(
                                    login = "admin_test@example.com",
                                    password = "admin123",
                                    name = "Тестовый Администратор",
                                    birthDate = "10.10.1985",
                                    gender = "Мужской",
                                    isAdmin = true
                                )
                            )

                            var addedCount = 0
                            for (user in testUsers) {
                                val userId = dbHelper.addUser(user)
                                if (userId != -1L) {
                                    addedCount++
                                }
                            }

                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "Добавлено $addedCount тестовых пользователей",
                                    Toast.LENGTH_LONG
                                ).show()
                                loadUsers()
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Тестовые")
            }

            // Кнопка нового пользователя
            Button(
                onClick = onNavigateToRegister,
                modifier = Modifier.weight(1f)
            ) {
                Text("Новый")
            }
        }

        // Информация о количестве
        Text(
            text = "Всего пользователей: ${usersState.value.size}",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        // Список пользователей
        if (isLoading.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (usersState.value.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет зарегистрированных пользователей",
                    style = TextStyle(
                        fontSize = 18.sp,
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                itemsIndexed(usersState.value) { index, user ->
                    UserListItem(
                        user = user,
                        index = index + 1,
                        onDelete = {
                            scope.launch {
                                val success = withContext(Dispatchers.IO) {
                                    dbHelper.deleteUser(user.id)
                                }
                                withContext(Dispatchers.Main) {
                                    if (success) {
                                        Toast.makeText(
                                            context,
                                            "Пользователь удален",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        loadUsers()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Ошибка при удалении",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }

        // Кнопка обновления
        OutlinedButton(
            onClick = { loadUsers() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Обновить список")
        }
    }
}

@Composable
fun UserListItem(
    user: User,
    index: Int,
    onDelete: () -> Unit
) {
    // Фон для админа отличается
    val backgroundColor = if (user.isAdmin) Color(0xFFFFF8E1) else Color.White

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        color = backgroundColor,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Информация о пользователе
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Имя и статус
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$index. ${user.name}",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    if (user.isAdmin) {
                        Box(
                            modifier = Modifier
                                .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Админ",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Red
                                )
                            )
                        }
                    }
                }

                // Логин
                Text(
                    text = user.login,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color.Gray
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Дополнительная информация
                if (user.birthDate.isNotEmpty() || user.gender.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (user.birthDate.isNotEmpty()) {
                            Text(
                                text = user.birthDate,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            )
                        }

                        if (user.gender.isNotEmpty()) {
                            Text(
                                text = user.gender,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            )
                        }
                    }
                }
            }

            // Кнопка удаления
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = Color.Red
                )
            }
        }
    }

    // Разделитель
    Divider(
        modifier = Modifier.fillMaxWidth(),
        color = Color.LightGray,
        thickness = 0.5.dp
    )
}