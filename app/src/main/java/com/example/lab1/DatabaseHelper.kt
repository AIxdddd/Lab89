package com.example.lab1

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DatabaseHelper(context: Context) {
    private val appDatabase = AppDatabase.getInstance(context)
    private val userDao = appDatabase.userDao()
    private val repository = UserRepository(userDao)

    suspend fun addUser(user: User): Long = withContext(Dispatchers.IO) {
        repository.addUser(user)
    }

    suspend fun deleteUser(userId: Long): Boolean = withContext(Dispatchers.IO) {
        repository.deleteUser(userId)
    }

    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        repository.getAllUsersSync()
    }

    suspend fun getUserCount(): Int = withContext(Dispatchers.IO) {
        repository.getUserCount()
    }

    suspend fun hasUsers(): Boolean = withContext(Dispatchers.IO) {
        repository.hasUsers()
    }

    // Метод для обратной совместимости с существующим кодом
    fun addUserAsync(user: User, callback: (Long) -> Unit) {
        GlobalScope.launch(Dispatchers.IO) {
            val id = addUser(user)
            GlobalScope.launch(Dispatchers.Main) {
                callback(id)
            }
        }
    }

    fun getAllUsersAsync(callback: (List<User>) -> Unit) {
        GlobalScope.launch(Dispatchers.IO) {
            val users = getAllUsers()
            GlobalScope.launch(Dispatchers.Main) {
                callback(users)
            }
        }
    }

    fun deleteUserAsync(userId: Long, callback: (Boolean) -> Unit) {
        GlobalScope.launch(Dispatchers.IO) {
            val success = deleteUser(userId)
            GlobalScope.launch(Dispatchers.Main) {
                callback(success)
            }
        }
    }
}