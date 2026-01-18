package com.example.sportapp.ui.workout

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.Workout
import java.text.SimpleDateFormat
import java.util.*

class ChartViewModel : ViewModel() {

    private lateinit var db: SportDatabase
    private var userId: Int = 0

    enum class Period { WEEK, MONTH, YEAR }
    private var _selectedPeriod = MutableLiveData(Period.WEEK)
    val selectedPeriod: LiveData<Period> get() = _selectedPeriod

    private var _currentCalendar = Calendar.getInstance()
    val currentCalendar: Calendar get() = _currentCalendar

    private val _workouts = MutableLiveData<List<Workout>>(emptyList())
    val workouts: LiveData<List<Workout>> get() = _workouts

    fun init(db: SportDatabase, userId: Int) {
        this.db = db
        this.userId = userId
        _currentCalendar = Calendar.getInstance()
        loadWorkouts()
    }

    fun setPeriod(period: Period) {
        _selectedPeriod.value = period

        when (period) {
            Period.WEEK -> {
                _currentCalendar = Calendar.getInstance()
            }
            Period.MONTH -> {
                _currentCalendar = Calendar.getInstance()
            }
            Period.YEAR -> {
                _currentCalendar = Calendar.getInstance()
            }
        }

        loadWorkouts()
    }

    fun movePeriod(step: Int) {
        when (_selectedPeriod.value) {
            Period.WEEK -> _currentCalendar.add(Calendar.WEEK_OF_YEAR, step)
            Period.MONTH -> _currentCalendar.add(Calendar.MONTH, step)
            Period.YEAR -> _currentCalendar.add(Calendar.YEAR, step)
            else -> {}
        }
        loadWorkouts()
    }

    private fun loadWorkouts() {
        val allWorkouts = db.getWorkoutsForUser(userId)
        val (startTime, endTime) = getPeriodRange()
        _workouts.value = allWorkouts.filter { it.date in startTime..endTime }
    }

    fun getMonthsForCurrentYear(): List<Pair<String, Long>> {
        val months = mutableListOf<Pair<String, Long>>()
        val calendar = Calendar.getInstance()
        calendar.time = _currentCalendar.time

        calendar.set(Calendar.MONTH, Calendar.JANUARY)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

        for (month in 0..11) {
            calendar.set(Calendar.MONTH, month)
            val monthName = monthFormat.format(calendar.time)
            val startOfMonth = calendar.timeInMillis

            months.add(monthName to startOfMonth)
        }

        return months
    }

    fun getMonthRange(monthStart: Long): Pair<Long, Long> {
        val startCalendar = Calendar.getInstance().apply {
            timeInMillis = monthStart
        }

        val endCalendar = startCalendar.clone() as Calendar
        endCalendar.set(Calendar.DAY_OF_MONTH, endCalendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        endCalendar.set(Calendar.HOUR_OF_DAY, 23)
        endCalendar.set(Calendar.MINUTE, 59)
        endCalendar.set(Calendar.SECOND, 59)
        endCalendar.set(Calendar.MILLISECOND, 999)

        return monthStart to endCalendar.timeInMillis
    }


    fun getDaysForCurrentWeek(): List<Pair<String, Long>> {
        val days = mutableListOf<Pair<String, Long>>()
        val calendar = Calendar.getInstance()
        calendar.time = _currentCalendar.time

        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val dayFormat = SimpleDateFormat("dd", Locale.getDefault())

        for (day in 0..6) {
            val dayName = dayFormat.format(calendar.time)
            val startOfDay = calendar.timeInMillis
            days.add(dayName to startOfDay)

            // Переходим к следующему дню
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return days
    }
    fun getDayRange(dayStart: Long): Pair<Long, Long> {
        val startCalendar = Calendar.getInstance().apply {
            timeInMillis = dayStart
        }

        val endCalendar = startCalendar.clone() as Calendar
        endCalendar.set(Calendar.HOUR_OF_DAY, 23)
        endCalendar.set(Calendar.MINUTE, 59)
        endCalendar.set(Calendar.SECOND, 59)
        endCalendar.set(Calendar.MILLISECOND, 999)

        return dayStart to endCalendar.timeInMillis
    }


    private fun getPeriodRange(): Pair<Long, Long> {
        val start = _currentCalendar.clone() as Calendar
        val end = _currentCalendar.clone() as Calendar

        when (_selectedPeriod.value) {
            Period.WEEK -> {
                start.set(Calendar.DAY_OF_WEEK, start.firstDayOfWeek)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)

                end.timeInMillis = start.timeInMillis
                end.add(Calendar.DAY_OF_WEEK, 6)
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
            Period.MONTH -> {
                start.set(Calendar.DAY_OF_MONTH, 1)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)

                end.timeInMillis = start.timeInMillis
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
            Period.YEAR -> {
                start.set(Calendar.DAY_OF_YEAR, 1)
                start.set(Calendar.HOUR_OF_DAY, 0)
                start.set(Calendar.MINUTE, 0)
                start.set(Calendar.SECOND, 0)
                start.set(Calendar.MILLISECOND, 0)

                end.timeInMillis = start.timeInMillis
                end.set(Calendar.DAY_OF_YEAR, end.getActualMaximum(Calendar.DAY_OF_YEAR))
                end.set(Calendar.HOUR_OF_DAY, 23)
                end.set(Calendar.MINUTE, 59)
                end.set(Calendar.SECOND, 59)
                end.set(Calendar.MILLISECOND, 999)
            }
            else -> {}
        }
        return start.timeInMillis to end.timeInMillis
    }
}

