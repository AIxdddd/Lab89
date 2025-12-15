package com.example.lab1

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): LiveData<List<User>>

    @Query("SELECT COUNT(*) FROM users")
    fun getUserCount(): Int

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: Long): User?

    @Query("SELECT * FROM users WHERE login = :login")
    fun getUserByLogin(login: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: User): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUsers(vararg users: User)

    @Delete
    fun deleteUser(user: User): Int

    @Query("DELETE FROM users WHERE id = :userId")
    fun deleteUserById(userId: Long): Int

    @Update
    fun updateUser(user: User): Int

    @Query("SELECT * FROM users")
    fun getAllUsersSync(): List<User>
}