package com.example.lab1

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.lab1.ui.theme.Lab1Theme

class ComposeRegisterActivity : ComponentActivity() {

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
                    RegisterScreen(
                        dbHelper = dbHelper,
                        sharedPreferences = sharedPreferences,
                        onNavigateToAdmin = {
                            // После успешной регистрации сразу переходим в админку
                            val adminIntent = Intent(this@ComposeRegisterActivity, ComposeAdminActivity::class.java)
                            startActivity(adminIntent)
                            finish()
                        },
                        onBackPressed = {
                            finish()
                        }
                    )
                }
            }
        }
    }

}

@Composable
fun RegisterScreen(
    dbHelper: DatabaseHelper,
    sharedPreferences: SharedPreferences,
    onNavigateToAdmin: () -> Unit,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Состояния для полей ввода
    val loginState = remember { mutableStateOf("") }
    val nameState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    val birthDateState = remember { mutableStateOf("") }

    // Состояния для чекбоксов пола
    val maleChecked = remember { mutableStateOf(false) }
    val femaleChecked = remember { mutableStateOf(false) }

    // Состояние ошибки
    val loginError = remember { mutableStateOf(false) }

    // Проверка валидности формы
    val isFormValid = remember(loginState.value, nameState.value, passwordState.value) {
        val hasAtSymbol = loginState.value.contains("@")
        val fieldsFilled = loginState.value.isNotEmpty() &&
                nameState.value.isNotEmpty() &&
                passwordState.value.isNotEmpty()
        hasAtSymbol && fieldsFilled
    }

    // Обновление ошибки при изменении логина
    LaunchedEffect(loginState.value) {
        val hasAtSymbol = loginState.value.contains("@")
        loginError.value = loginState.value.isNotEmpty() && !hasAtSymbol
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        // Заголовок
        Text(
            text = "Регистрация",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        // Поле логина
        OutlinedTextField(
            value = loginState.value,
            onValueChange = { loginState.value = it },
            label = { Text("Логин (с @)") },
            modifier = Modifier.fillMaxWidth(),
            isError = loginError.value,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        if (loginError.value) {
            Text(
                text = "Логин должен содержать символ @",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Поле имени
        OutlinedTextField(
            value = nameState.value,
            onValueChange = { nameState.value = it },
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Поле пароля
        OutlinedTextField(
            value = passwordState.value,
            onValueChange = { passwordState.value = it },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Поле даты рождения
        OutlinedTextField(
            value = birthDateState.value,
            onValueChange = { birthDateState.value = it },
            label = { Text("Дата рождения") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Выбор пола
        Text(
            text = "Пол:",
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Чекбокс "Мужской"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        maleChecked.value = !maleChecked.value
                        if (maleChecked.value) femaleChecked.value = false
                    }
            ) {
                Checkbox(
                    checked = maleChecked.value,
                    onCheckedChange = { checked ->
                        maleChecked.value = checked
                        if (checked) femaleChecked.value = false
                    }
                )
                Text("Мужской")
            }

            // Чекбокс "Женский"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        femaleChecked.value = !femaleChecked.value
                        if (femaleChecked.value) maleChecked.value = false
                    }
            ) {
                Checkbox(
                    checked = femaleChecked.value,
                    onCheckedChange = { checked ->
                        femaleChecked.value = checked
                        if (checked) maleChecked.value = false
                    }
                )
                Text("Женский")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка регистрации
        Button(
            onClick = {
                if (isFormValid) {
                    scope.launch {
                        try {
                            val userId = withContext(Dispatchers.IO) {
                                val isFirstUser = !dbHelper.hasUsers()

                                val gender = when {
                                    maleChecked.value -> "Мужской"
                                    femaleChecked.value -> "Женский"
                                    else -> ""
                                }

                                val user = User(
                                    login = loginState.value,
                                    password = passwordState.value,
                                    name = nameState.value,
                                    birthDate = birthDateState.value,
                                    gender = gender,
                                    isAdmin = isFirstUser
                                )

                                dbHelper.addUser(user)
                            }

                            if (userId != -1L) {
                                // Сохраняем данные пользователя
                                with(sharedPreferences.edit()) {
                                    putLong("current_user_id", userId)
                                    putString("current_user_login", loginState.value)
                                    putBoolean("current_user_is_admin", !dbHelper.hasUsers())
                                    apply()
                                }

                                Toast.makeText(
                                    context,
                                    if (!dbHelper.hasUsers())
                                        "Регистрация успешна! Вы первый пользователь и стали администратором!"
                                    else
                                        "Регистрация успешна!",
                                    Toast.LENGTH_LONG
                                ).show()

                                onNavigateToAdmin()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Ошибка регистрации. Возможно, логин уже занят.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Ошибка при регистрации: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                            android.util.Log.e("RegisterScreen", "Registration error", e)
                        }
                    }
                } else {
                    Toast.makeText(
                        context,
                        "Заполните все обязательные поля",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isFormValid
        ) {
            Text("Зарегистрироваться", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопка назад
        OutlinedButton(
            onClick = onBackPressed,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Назад", fontSize = 18.sp)
        }
    }
}