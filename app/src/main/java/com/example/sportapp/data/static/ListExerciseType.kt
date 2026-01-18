package com.example.sportapp.data.static

import com.example.sportapp.data.models.ExerciseType
import com.example.sportapp.data.db.SportDatabase

object ListExerciseType {

    fun seedExerciseType(db: SportDatabase) {
        val exercises = listOf(
            // Спина
            ExerciseType(category = "Спина", name = "Подтягивания", caloriesPerRepetition = 0.8),
            ExerciseType(category = "Спина", name = "Тяга штанги в наклоне", caloriesPerRepetition = 0.9),
            ExerciseType(category = "Спина", name = "Гиперэкстензия", caloriesPerRepetition = 0.3),
            ExerciseType(category = "Тест ", name = "Гиперэкстензия", caloriesPerRepetition = 0.3),


            // Ноги
            ExerciseType(category = "Ноги", name = "Приседания со штангой", caloriesPerRepetition = 1.1),
            ExerciseType(category = "Ноги", name = "Выпады одна нога", caloriesPerRepetition = 0.6),

            // Грудь
            ExerciseType(category = "Грудь", name = "Жим лёжа", caloriesPerRepetition = 0.6),
            ExerciseType(category = "Грудь", name = "Отжимания", caloriesPerRepetition = 0.4)
        )

        exercises.forEach { db.addExerciseType(it.copy(exerciseTypeId = 0)) }
    }


}
