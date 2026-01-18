package com.example.sportapp.ui.workout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sportapp.data.db.SportDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorkoutViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = SportDatabase.getInstance(application)

    private val _totalTime = MutableLiveData<Int>()
    val totalTime: LiveData<Int> = _totalTime

    private val _workoutCount = MutableLiveData<Int>()
    val workoutCount: LiveData<Int> = _workoutCount

    private val _totalCalories = MutableLiveData<Int>()
    val totalCalories: LiveData<Int> = _totalCalories


    fun loadStats(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {

            val workouts = db.getWorkoutsForUser(userId)

            val time = workouts.sumOf { it.durationMinutes }
            val calories = workouts.sumOf { it.caloriesBurned }
            val count = workouts.size

            withContext(Dispatchers.Main) {
                _totalTime.value = time
                _totalCalories.value = calories
                _workoutCount.value = count
            }
        }
    }
}
