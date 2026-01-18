package com.example.sportapp.ui.home

import android.content.ContentValues
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.User
import com.example.sportapp.data.models.Workout
import java.util.*

class HomeViewModel : ViewModel() {

    private lateinit var db: SportDatabase
    private var userId: Int = 0

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val _todayWorkouts = MutableLiveData<List<Workout>>()
    val todayWorkouts: LiveData<List<Workout>> = _todayWorkouts

    private val _spentCalories = MutableLiveData<Int>()
    val spentCalories: LiveData<Int> = _spentCalories

    fun init(db: SportDatabase, userId: Int) {
        this.db = db
        this.userId = userId
        loadData()
    }

    fun loadData() {
        val currentUser = db.getUserById(userId) ?: return
        _user.value = currentUser

        val workouts = db.getWorkoutsForUser(userId)

        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayEnd = todayStart + 24 * 60 * 60 * 1000

        val todayList = workouts.filter { it.date in todayStart until todayEnd }
        _todayWorkouts.value = todayList
        _spentCalories.value = todayList.sumOf { it.caloriesBurned }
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
}
