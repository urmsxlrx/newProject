package com.example.sportapp.data.models


data class Workout(
    val workoutId: Int = 0,
    val userId: Int,
    val name: String,
    val date: Long,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val activityTypeId: Int? = null,
    val isCustom: Boolean

)