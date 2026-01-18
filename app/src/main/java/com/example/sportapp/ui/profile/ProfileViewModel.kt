package com.example.sportapp.ui.profile

import android.content.ContentValues
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.User

class ProfileViewModel : ViewModel() {

    private lateinit var db: SportDatabase
    private var userId: Int = 0

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    fun init(db: SportDatabase, userId: Int) {
        this.db = db
        this.userId = userId
        loadUser()
    }

    private fun loadUser() {
        val currentUser = db.getUserById(userId) ?: return
        _user.value = currentUser
    }

    fun saveNewGoal(newGoal: Int) {
        val currentUser = _user.value ?: return

        val cv = ContentValues().apply {
            put(SportDatabase.COLUMN_DAILY_GOAL, newGoal)
        }

        db.writableDatabase.update(
            SportDatabase.TABLE_USERS,
            cv,
            "${SportDatabase.COLUMN_USER_ID} = ?",
            arrayOf(currentUser.userId.toString())
        )

        _user.value = currentUser.copy(dailyCalorieGoal = newGoal)
    }

    fun savePhoto(uri: String) {
        val currentUser = _user.value ?: return

        val cv = ContentValues().apply {
            put(SportDatabase.COLUMN_PHOTO_URI, uri)
        }

        db.writableDatabase.update(
            SportDatabase.TABLE_USERS,
            cv,
            "${SportDatabase.COLUMN_USER_ID} = ?",
            arrayOf(currentUser.userId.toString())
        )

        _user.value = currentUser.copy(photoUri = uri)
    }
}
