package com.example.sportapp.data.models

data class ActivityType(
    val activityTypeId: Int = 0,
    val name: String,
    val caloriesPerMinute: Double,
    val isPopular: Boolean = true
)