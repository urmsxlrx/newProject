package com.example.sportapp.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sportapp.data.models.*

class SportDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "sport_app.db"
        private const val DATABASE_VERSION = 8

        @Volatile
        private var instance: SportDatabase? = null

        fun getInstance(context: Context): SportDatabase {
            return instance ?: synchronized(this) {
                val newInstance = SportDatabase(context.applicationContext)
                instance = newInstance
                newInstance
            }
        }

        // USERS
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_LOGIN = "login"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_PHOTO_URI = "photo_uri"
        const val COLUMN_DAILY_GOAL = "daily_calorie_goal"

        // ACTIVITY TYPES
        const val TABLE_ACTIVITY_TYPES = "activity_types"
        const val COLUMN_ACTIVITY_ID = "activity_id"
        const val COLUMN_ACTIVITY_NAME = "name"
        const val COLUMN_CALORIES_PER_MIN = "calories_per_minute"
        const val COLUMN_IS_POPULAR = "is_popular"

        // WORKOUTS
        const val TABLE_WORKOUTS = "workouts"
        const val COLUMN_WORKOUT_ID = "workout_id"
        const val COLUMN_WORKOUT_USER_ID = "user_id"
        const val COLUMN_WORKOUT_NAME = "name"
        const val COLUMN_DATE = "date"
        const val COLUMN_DURATION = "duration_minutes"
        const val COLUMN_CALORIES = "calories_burned"
        const val COLUMN_ACTIVITY_TYPE_ID = "activity_type_id"
        const val COLUMN_IS_CUSTOM = "is_custom"

        // EXERCISES
        const val TABLE_EXERCISES = "exercises"
        const val COLUMN_EXERCISE_ID = "exercise_id"
        const val COLUMN_EXERCISE_WORKOUT_ID = "workout_id"
        const val COLUMN_EXERCISE_TYPE_ID_FK = "exercise_type_id"
        const val COLUMN_REPS = "repetitions"
        const val COLUMN_SETS = "sets"
        const val COLUMN_CALORIES_EX = "calories"

        // EXERCISE TYPES
        const val TABLE_EXERCISE_TYPES = "exercise_types"
        const val COLUMN_EXERCISE_TYPE_ID = "exercise_type_id"
        const val COLUMN_EXERCISE_CATEGORY = "category"
        const val COLUMN_EXERCISE_TYPE_NAME = "name"
        const val COLUMN_CALORIES_PER_REP = "calories_per_repetition"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LOGIN TEXT NOT NULL UNIQUE,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_PHOTO_URI TEXT,
                $COLUMN_DAILY_GOAL INTEGER
            )
        """.trimIndent()

        val createActivityTypes = """
            CREATE TABLE $TABLE_ACTIVITY_TYPES (
                $COLUMN_ACTIVITY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ACTIVITY_NAME TEXT NOT NULL,
                $COLUMN_CALORIES_PER_MIN REAL NOT NULL,
                $COLUMN_IS_POPULAR INTEGER DEFAULT 1
            )
        """.trimIndent()

        val createWorkouts = """
            CREATE TABLE $TABLE_WORKOUTS (
                $COLUMN_WORKOUT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORKOUT_USER_ID INTEGER NOT NULL,
                $COLUMN_WORKOUT_NAME TEXT NOT NULL,
                $COLUMN_DATE INTEGER NOT NULL,
                $COLUMN_DURATION INTEGER NOT NULL,
                $COLUMN_CALORIES INTEGER NOT NULL,
                $COLUMN_ACTIVITY_TYPE_ID INTEGER,
                $COLUMN_IS_CUSTOM INTEGER NOT NULL,
                FOREIGN KEY($COLUMN_WORKOUT_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY($COLUMN_ACTIVITY_TYPE_ID) REFERENCES $TABLE_ACTIVITY_TYPES($COLUMN_ACTIVITY_ID)
            )
        """.trimIndent()

        val createExercises = """
    CREATE TABLE $TABLE_EXERCISES (
        $COLUMN_EXERCISE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
        $COLUMN_EXERCISE_WORKOUT_ID INTEGER NOT NULL,
        $COLUMN_EXERCISE_TYPE_ID_FK INTEGER NOT NULL,
        $COLUMN_REPS INTEGER,
        $COLUMN_SETS INTEGER,
        $COLUMN_CALORIES_EX REAL,
        FOREIGN KEY($COLUMN_EXERCISE_WORKOUT_ID) REFERENCES $TABLE_WORKOUTS($COLUMN_WORKOUT_ID),
        FOREIGN KEY($COLUMN_EXERCISE_TYPE_ID_FK) REFERENCES $TABLE_EXERCISE_TYPES($COLUMN_EXERCISE_TYPE_ID)
    )
""".trimIndent()

        val createExerciseTypes = """
    CREATE TABLE $TABLE_EXERCISE_TYPES (
        $COLUMN_EXERCISE_TYPE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
        $COLUMN_EXERCISE_CATEGORY TEXT NOT NULL,
        $COLUMN_EXERCISE_TYPE_NAME TEXT NOT NULL,
        $COLUMN_CALORIES_PER_REP REAL NOT NULL
    )
""".trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createActivityTypes)
        db.execSQL(createWorkouts)
        db.execSQL(createExercises)
        db.execSQL(createExerciseTypes)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXERCISES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORKOUTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ACTIVITY_TYPES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXERCISE_TYPES")
        onCreate(db)
    }

    // USERS
    fun addUser(user: User): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_LOGIN, user.login)
            put(COLUMN_PASSWORD, user.password)
            put(COLUMN_PHOTO_URI, user.photoUri)
            put(COLUMN_DAILY_GOAL, user.dailyCalorieGoal)
        }
        return db.insert(TABLE_USERS, null, cv)
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString()),   // SQLite ожидает String в аргументах
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                login = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGIN)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                photoUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_URI)),
                dailyCalorieGoal = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DAILY_GOAL))
            )
        }
        cursor.close()
        return user
    }

    fun getAllUsers(): List<User> {
        val users = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_USER_ID ASC"
        )

        while (cursor.moveToNext()) {
            val user = User(
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                login = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGIN)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                photoUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_URI)),
                dailyCalorieGoal = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DAILY_GOAL))
            )
            users.add(user)
        }
        cursor.close()
        return users
    }

    fun getUserByLogin(login: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_LOGIN = ?",
            arrayOf(login),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                login = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGIN)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                photoUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_URI)),
                dailyCalorieGoal = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DAILY_GOAL))
            )
        }
        cursor.close()
        return user
    }

    // ACTIVITY TYPES
    fun addActivityType(type: ActivityType): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_ACTIVITY_NAME, type.name)
            put(COLUMN_CALORIES_PER_MIN, type.caloriesPerMinute)
            put(COLUMN_IS_POPULAR, if (type.isPopular) 1 else 0)
        }
        return db.insert(TABLE_ACTIVITY_TYPES, null, cv)
    }

    fun getAllActivityTypes(): List<ActivityType> {
        val list = mutableListOf<ActivityType>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_ACTIVITY_TYPES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_ACTIVITY_ID ASC"
        )

        while (cursor.moveToNext()) {
            val type = ActivityType(
                activityTypeId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ACTIVITY_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACTIVITY_NAME)),
                caloriesPerMinute = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_CALORIES_PER_MIN
                    )
                ),
                isPopular = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_POPULAR)) == 1
            )
            list.add(type)
        }
        cursor.close()
        return list
    }

    // WORKOUTS
    fun addWorkout(workout: Workout): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_WORKOUT_USER_ID, workout.userId)
            put(COLUMN_WORKOUT_NAME, workout.name)
            put(COLUMN_DATE, workout.date)
            put(COLUMN_DURATION, workout.durationMinutes)
            put(COLUMN_CALORIES, workout.caloriesBurned)
            put(COLUMN_ACTIVITY_TYPE_ID, workout.activityTypeId)
            put(COLUMN_IS_CUSTOM, if (workout.isCustom) 1 else 0)
        }
        return db.insert(TABLE_WORKOUTS, null, cv)
    }

    fun getWorkoutsForUser(userId: Int): List<Workout> {
        val list = mutableListOf<Workout>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_WORKOUTS,
            null,
            "$COLUMN_WORKOUT_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_DATE DESC"
        )

        while (cursor.moveToNext()) {
            val activityTypeIndex = cursor.getColumnIndexOrThrow(COLUMN_ACTIVITY_TYPE_ID)
            val activityTypeId: Int? =
                if (cursor.isNull(activityTypeIndex)) null else cursor.getInt(activityTypeIndex)

            list.add(
                Workout(
                    workoutId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORKOUT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_WORKOUT_USER_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORKOUT_NAME)),
                    date = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    durationMinutes = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                    caloriesBurned = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES)),
                    activityTypeId = activityTypeId,
                    isCustom = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_CUSTOM)) == 1
                )
            )
        }
        cursor.close()
        return list
    }

    // EXERCISES
    fun addExercise(exercise: Exercise): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_EXERCISE_WORKOUT_ID, exercise.workoutId)
            put(COLUMN_EXERCISE_TYPE_ID_FK, exercise.exerciseTypeId)
            put(COLUMN_REPS, exercise.repetitions)
            put(COLUMN_SETS, exercise.sets)
            put(COLUMN_CALORIES_EX, exercise.caloriesBurned)
        }
        return db.insert(TABLE_EXERCISES, null, cv)
    }

    fun deleteExercise(exerciseId: Int) {
        val db = writableDatabase
        db.delete(
            TABLE_EXERCISES,
            "$COLUMN_EXERCISE_ID = ?",
            arrayOf(exerciseId.toString())
        )
    }
    fun deleteWorkout(workoutId: Int) {
        val db = writableDatabase
        db.delete(TABLE_EXERCISES, "$COLUMN_EXERCISE_WORKOUT_ID = ?", arrayOf(workoutId.toString()))
        db.delete(TABLE_WORKOUTS, "$COLUMN_WORKOUT_ID = ?", arrayOf(workoutId.toString()))
    }
    fun getExercisesForWorkout(workoutId: Int): List<Exercise> {
        val list = mutableListOf<Exercise>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_EXERCISES,
            null,
            "$COLUMN_EXERCISE_WORKOUT_ID = ?",
            arrayOf(workoutId.toString()),
            null,
            null,
            "$COLUMN_EXERCISE_ID ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                Exercise(
                    exerciseId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_ID)),
                    workoutId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_WORKOUT_ID)),
                    exerciseTypeId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_TYPE_ID_FK)),
                    repetitions = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REPS)),
                    sets = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SETS)),
                    caloriesBurned = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_CALORIES_EX))
                )
            )
        }
        cursor.close()
        return list
    }

    // EXERCISE TYPES
    fun addExerciseType(type: ExerciseType): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_EXERCISE_CATEGORY, type.category)
            put(COLUMN_EXERCISE_TYPE_NAME, type.name)
            put(COLUMN_CALORIES_PER_REP, type.caloriesPerRepetition)
        }
        return db.insert(TABLE_EXERCISE_TYPES, null, cv)
    }

    fun getAllExerciseTypes(): List<ExerciseType> {
        val list = mutableListOf<ExerciseType>()
        val db = readableDatabase
        val cursor = db.query(TABLE_EXERCISE_TYPES, null, null, null, null, null, "$COLUMN_EXERCISE_TYPE_ID ASC")
        while (cursor.moveToNext()) {
            list.add(
                ExerciseType(
                    exerciseTypeId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_TYPE_ID)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_CATEGORY)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXERCISE_TYPE_NAME)),
                    caloriesPerRepetition = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_CALORIES_PER_REP))
                )
            )
        }
        cursor.close()
        return list
    }

}
