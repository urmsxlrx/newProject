package com.example.sportapp.data.models

data class User (
    val userId: Int = 0,
    var login: String,
    var password: String,
    var photoUri: String? = null,
    val dailyCalorieGoal: Int
)