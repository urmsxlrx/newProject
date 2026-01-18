package com.example.sportapp

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.User
import kotlin.apply
import kotlin.text.toCharArray

class AuthenticationManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val bcrypt = BCrypt.verifyer()

    fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray())
    }

    fun verifyPassword(password: String, hash: String): Boolean {
        return bcrypt.verify(password.toCharArray(), hash).verified
    }


    fun saveCurrentUser(userId: Int, login: String) {
        prefs.edit().apply {
            putInt("current_user_id", userId)
            putString("current_user_login", login)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun getCurrentUserId(): Int = prefs.getInt("current_user_id", -1)
    fun getCurrentUserLogin(): String = prefs.getString("current_user_login", "") ?: ""
    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun logout() {
        prefs.edit().clear().apply()
    }


    fun userExists(login: String, db: SportDatabase): Boolean {
        val user = db.getUserByLogin(login)
        Log.d("AuthManager", "userExists($login) = $user")
        return user != null
    }


    fun registerUser(
        login: String,
        password: String,
        dailyCalorieGoal: Int = 350,
        db: SportDatabase
    ): Boolean {

        Log.d("AuthManager", "Попытка регистрации login=$login")

        if (userExists(login, db)) {
            Log.d("AuthManager", "Ошибка: пользователь с таким логином уже существует")
            return false
        }

        val hashed = hashPassword(password)

        val newUser = User(
            login = login,
            password = hashed,
            photoUri = null,
            dailyCalorieGoal = dailyCalorieGoal
        )

        val userId = db.addUser(newUser)

        if (userId == -1L) {
            Log.e("AuthManager", "Ошибка добавления пользователя!")
            return false
        }
        saveCurrentUser(userId.toInt(), login)
        Log.d("AuthManager", "Регистрация успешна. ID=$userId login=$login")

        return true
    }


    fun loginUser(login: String, password: String, db: SportDatabase): Boolean {
        val user = db.getUserByLogin(login)

        if (user == null) {
            Log.d("AuthManager", "loginUser: пользователь не найден $login")
            return false
        }

        val correct = verifyPassword(password, user.password)

        if (!correct) {
            Log.d("AuthManager", "loginUser: неверный пароль")
            return false
        }

        saveCurrentUser(user.userId, login)
        Log.d("AuthManager", "loginUser: вход успешен для $login")

        return true
    }
}