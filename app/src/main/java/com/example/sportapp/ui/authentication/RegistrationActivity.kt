package com.example.sportapp.ui.authentication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.MainActivity
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.R

class RegistrationActivity : ComponentActivity() {

    private lateinit var authManager: AuthenticationManager
    private lateinit var db: SportDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        db = SportDatabase.getInstance(this)
        authManager = AuthenticationManager(this)

        val loginField = findViewById<EditText>(R.id.login)
        val passwordField = findViewById<EditText>(R.id.password)
        val registerButton = findViewById<Button>(R.id.button)
        val loginBtn = findViewById<TextView>(R.id.loginBtn)

        registerButton.setOnClickListener {
            val login = loginField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = authManager.registerUser(login, password, db = db)

            if (success) {
                Toast.makeText(this, "Регистрация успешна", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Ошибка регистрации. Пользователь уже существует", Toast.LENGTH_SHORT).show()
            }
        }

        loginBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
