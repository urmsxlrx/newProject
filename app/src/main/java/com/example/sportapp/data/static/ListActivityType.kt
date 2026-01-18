package com.example.sportapp.data.static

import com.example.sportapp.data.models.ActivityType
import com.example.sportapp.data.db.SportDatabase

object ListActivityType {

    fun seedActivityType(db: SportDatabase, userId: Int) {
        val activities = listOf(
            ActivityType(activityTypeId  = 1, name = "Бег", caloriesPerMinute = 10.0, isPopular = true),
            ActivityType(activityTypeId  = 2, name = "Ходьба", caloriesPerMinute = 4.0),
            ActivityType(activityTypeId  = 3, name = "Велоспорт", caloriesPerMinute = 8.0),
            ActivityType(activityTypeId  = 4, name = "Плавание", caloriesPerMinute = 9.0),
            ActivityType(activityTypeId  = 5, name = "Йога", caloriesPerMinute = 3.5),
            ActivityType(activityTypeId  = 7, name = "Скакалка", caloriesPerMinute = 12.0),
            ActivityType(activityTypeId  = 8, name = "Танцы", caloriesPerMinute = 6.5)
        )

        activities.forEach { activity ->
            db.addActivityType(activity.copy(activityTypeId  = 0))
        }
    }
}
