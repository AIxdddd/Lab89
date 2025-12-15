package com.example.lab1

import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val userDao: UserDao) {

    val allUsers: LiveData<List<User>> = userDao.getAllUsers()

    suspend fun addUser(user: User): Long = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(userId: Long): Boolean = withContext(Dispatchers.IO) {
        val deleted = userDao.deleteUserById(userId)
        deleted > 0
    }

    suspend fun getAllUsersSync(): List<User> = withContext(Dispatchers.IO) {
        userDao.getAllUsersSync()
    }

    suspend fun hasUsers(): Boolean = withContext(Dispatchers.IO) {
        userDao.getUserCount() > 0
    }

    suspend fun addUsers(vararg users: User) = withContext(Dispatchers.IO) {
        userDao.insertUsers(*users)
    }

    fun getUserCount(): Int = userDao.getUserCount()
}