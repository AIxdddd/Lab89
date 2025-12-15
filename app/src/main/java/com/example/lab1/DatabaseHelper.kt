package com.example.lab1

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseHelper(context: Context) {
    private val appDatabase = AppDatabase.getInstance(context)
    private val userDao = appDatabase.userDao()

    suspend fun addUser(user: User): Long = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(userId: Long): Boolean = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.deleteUser(user) > 0
        } else {
            false
        }
    }

    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        userDao.getAllUsersSync()
    }

    suspend fun hasUsers(): Boolean = withContext(Dispatchers.IO) {
        userDao.getUserCount() > 0
    }
}