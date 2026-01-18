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
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.static.ListUser

class LoginActivity : ComponentActivity() {

    private lateinit var authManager: AuthenticationManager
    private lateinit var db: SportDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = SportDatabase.getInstance(this)
        authManager = AuthenticationManager(this)

        ListUser.seedUsers(db)

        val loginField = findViewById<EditText>(R.id.login)
        val passwordField = findViewById<EditText>(R.id.password)
        val loginButton = findViewById<Button>(R.id.button)
        val registrationBtn = findViewById<TextView>(R.id.registBtn)

        loginButton.setOnClickListener {
            val login = loginField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = authManager.loginUser(login, password, db)

            if (success) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
            }
        }

        registrationBtn.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }
}
