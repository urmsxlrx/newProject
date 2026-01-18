package com.example.sportapp.data.models

data class ExerciseType(
    val exerciseTypeId: Int = 0,
    val category: String,
    val name: String,
    val caloriesPerRepetition: Double
)
