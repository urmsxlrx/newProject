package com.example.sportapp.data.models

data class Exercise(
    val exerciseId: Int = 0,
    val workoutId: Int,
    val exerciseTypeId: Int,
    val repetitions: Int,
    val sets: Int,
    val caloriesBurned: Double = 0.0
)
