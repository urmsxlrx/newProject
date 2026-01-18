package com.example.sportapp.data.static

import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.User
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.text.toCharArray

object ListUser {

    fun seedUsers(db: SportDatabase) {

        val existingUsers = db.getAllUsers()
        if (existingUsers.isNotEmpty()) return

        // Хеширование паролей
        val password1 = BCrypt.withDefaults().hashToString(12, "1".toCharArray())

        val users = listOf(
            User(
                userId = 0,
                login = "1",
                password = password1,
                photoUri = null,
                dailyCalorieGoal = 350
            ),


            )

        users.forEach { db.addUser(it) }
    }
}
