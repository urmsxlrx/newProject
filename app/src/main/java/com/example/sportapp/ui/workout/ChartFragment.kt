package com.example.sportapp.ui.workout

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import java.text.SimpleDateFormat
import java.util.*

class ChartFragment : Fragment(R.layout.fragment_chart) {

    private val viewModel: ChartViewModel by viewModels()
    private lateinit var db: SportDatabase
    private var userId: Int = 0

    private lateinit var week: TextView
    private lateinit var month: TextView
    private lateinit var year: TextView
    private lateinit var days: TextView
    private lateinit var leftArrow: View
    private lateinit var rightArrow: View
    private lateinit var containerChart: LinearLayout
    private lateinit var yAxisContainer: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        week = view.findViewById(R.id.week)
        month = view.findViewById(R.id.month)
        year = view.findViewById(R.id.year)
        days = view.findViewById(R.id.days)
        leftArrow = view.findViewById(R.id.leftArrow)
        rightArrow = view.findViewById(R.id.rightArrow)
        containerChart = view.findViewById(R.id.chartContainer)
        yAxisContainer = view.findViewById(R.id.yAxisContainer)


        val auth = AuthenticationManager(requireContext())
        val currentUserId = auth.getCurrentUserId()
        userId = if (currentUserId == -1) 0 else currentUserId.toInt()

        db = SportDatabase.getInstance(requireContext())
        viewModel.init(db, userId)

        setupClicks()
        observeViewModel()
    }

    private fun setupClicks() {
        week.setOnClickListener { viewModel.setPeriod(ChartViewModel.Period.WEEK) }
        month.setOnClickListener { viewModel.setPeriod(ChartViewModel.Period.MONTH) }
        year.setOnClickListener { viewModel.setPeriod(ChartViewModel.Period.YEAR) }

        leftArrow.setOnClickListener { viewModel.movePeriod(-1) }
        rightArrow.setOnClickListener { viewModel.movePeriod(1) }
    }

    private fun observeViewModel() {
        viewModel.selectedPeriod.observe(viewLifecycleOwner) { period ->
            updatePeriodUI(period)
        }

        viewModel.workouts.observe(viewLifecycleOwner) { workouts ->
            updateDaysText()
            containerChart.post {
                drawChart(workouts)
            }
        }
    }

    private fun updatePeriodUI(period: ChartViewModel.Period) {
        week.setTextColor(if (period == ChartViewModel.Period.WEEK) resources.getColor(R.color.purple_500) else Color.BLACK)
        month.setTextColor(if (period == ChartViewModel.Period.MONTH) resources.getColor(R.color.purple_500) else Color.BLACK)
        year.setTextColor(if (period == ChartViewModel.Period.YEAR) resources.getColor(R.color.purple_500) else Color.BLACK)
    }

    private fun updateDaysText() {
        val sdf = when (viewModel.selectedPeriod.value) {
            ChartViewModel.Period.WEEK -> SimpleDateFormat("dd MMM", Locale.getDefault())
            ChartViewModel.Period.MONTH -> {
                SimpleDateFormat("MMMM", Locale.getDefault())
            }

            ChartViewModel.Period.YEAR -> SimpleDateFormat("yyyy", Locale.getDefault())
            else -> SimpleDateFormat("dd MMM", Locale.getDefault())
        }

        val cal = viewModel.currentCalendar
        val start = cal.clone() as Calendar
        val end = cal.clone() as Calendar

        when (viewModel.selectedPeriod.value) {
            ChartViewModel.Period.WEEK -> {
                start.set(Calendar.DAY_OF_WEEK, start.firstDayOfWeek)
                end.timeInMillis = start.timeInMillis
                end.add(Calendar.DAY_OF_WEEK, 6)

                val startFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
                val endFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
                days.text = "${startFormat.format(start.time)} - ${endFormat.format(end.time)}"
            }

            ChartViewModel.Period.MONTH -> {
                val monthFormat = SimpleDateFormat("MMMM", Locale.getDefault())
                days.text = monthFormat.format(start.time)
            }

            ChartViewModel.Period.YEAR -> {
                val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
                days.text = yearFormat.format(start.time)
            }
        }
    }

    private fun drawChart(workouts: List<com.example.sportapp.data.models.Workout>) {
        Log.d("ChartFragment", "drawChart called, workouts size = ${workouts.size}")


        if (containerChart.height <= 0) {
            containerChart.postDelayed({
                drawChart(workouts)
            }, 100)
            return
        }

        val chartHeightPx = containerChart.height

        containerChart.removeAllViews()
        yAxisContainer.removeAllViews()


        containerChart.layoutParams.width = LinearLayout.LayoutParams.WRAP_CONTENT

        when (viewModel.selectedPeriod.value) {
            ChartViewModel.Period.WEEK, ChartViewModel.Period.MONTH -> {
                drawWeekMonthChart(workouts, chartHeightPx)
            }

            ChartViewModel.Period.YEAR -> {
                drawYearChart(workouts, chartHeightPx)
            }
        }


        containerChart.requestLayout()
        yAxisContainer.requestLayout()
    }

    private fun drawWeekMonthChart(
        workouts: List<com.example.sportapp.data.models.Workout>,
        chartHeightPx: Int
    ) {
        val calStart = viewModel.currentCalendar.clone() as Calendar
        val calEnd = viewModel.currentCalendar.clone() as Calendar

        when (viewModel.selectedPeriod.value) {
            ChartViewModel.Period.WEEK -> {
                calStart.set(Calendar.DAY_OF_WEEK, calStart.firstDayOfWeek)
                calEnd.timeInMillis = calStart.timeInMillis
                calEnd.add(Calendar.DAY_OF_WEEK, 6)
            }

            ChartViewModel.Period.MONTH -> {
                calStart.set(Calendar.DAY_OF_MONTH, 1)
                calEnd.timeInMillis = calStart.timeInMillis
                calEnd.set(Calendar.DAY_OF_MONTH, calEnd.getActualMaximum(Calendar.DAY_OF_MONTH))
            }

            else -> {

                return
            }
        }

        Log.d(
            "ChartFragment",
            "Period range: ${Date(calStart.timeInMillis)} - ${Date(calEnd.timeInMillis)}"
        )


        val caloriesByDay = workouts.groupBy {
            val cal = Calendar.getInstance()
            cal.time = Date(it.date)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.mapValues { entry -> entry.value.sumOf { it.caloriesBurned } }

        caloriesByDay.forEach { (dayMillis, cals) ->
            Log.d("ChartFragment", "Workout day: ${Date(dayMillis)}, calories: $cals")
        }


        val allDays = mutableListOf<Pair<Long, Int>>()
        val tempCal = calStart.clone() as Calendar
        while (!tempCal.after(calEnd)) {
            tempCal.set(Calendar.HOUR_OF_DAY, 0)
            tempCal.set(Calendar.MINUTE, 0)
            tempCal.set(Calendar.SECOND, 0)
            tempCal.set(Calendar.MILLISECOND, 0)

            val dayMillis = tempCal.timeInMillis
            val totalCalories = caloriesByDay[dayMillis] ?: 0
            allDays.add(dayMillis to totalCalories)
            tempCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        allDays.forEach { (dayMillis, cals) ->
            Log.d("ChartFragment", "Day for chart: ${Date(dayMillis)}, calories: $cals")
        }

        val maxCalories = allDays.maxOfOrNull { it.second } ?: 0


        val columnWidth = 50
        val columnSpacing = 30
        val textHeight = 40
        val caloriesTextMargin = 4

        val dateFormat = when (viewModel.selectedPeriod.value) {
            ChartViewModel.Period.WEEK -> SimpleDateFormat("dd", Locale.getDefault())
            ChartViewModel.Period.MONTH -> SimpleDateFormat("dd", Locale.getDefault())
            else -> SimpleDateFormat("dd", Locale.getDefault())
        }

        allDays.forEachIndexed { index, (dayMillis, totalCalories) ->
            val barHeight =
                if (maxCalories > 0 && chartHeightPx - textHeight > 0)
                    (totalCalories.toFloat() / maxCalories * (chartHeightPx - textHeight)).toInt()
                else 0

            Log.d(
                "ChartFragment",
                "Bar height for ${Date(dayMillis)} = $barHeight, calories = $totalCalories"
            )


            val columnLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    columnWidth + columnSpacing,
                    LinearLayout.LayoutParams.MATCH_PARENT
                ).apply {

                    rightMargin = columnSpacing / 2
                    leftMargin = columnSpacing / 2
                }
            }


            val topSection = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }


            val topSpace = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }
            topSection.addView(topSpace)


            val caloriesText = TextView(requireContext()).apply {
                text = totalCalories.toString()
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {

                    bottomMargin = caloriesTextMargin
                }
            }
            topSection.addView(caloriesText)

            columnLayout.addView(topSection)


            val bar = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(columnWidth, barHeight).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                }
                setBackgroundColor(resources.getColor(R.color.purple_500))
            }
            columnLayout.addView(bar)


            val label = TextView(requireContext()).apply {
                text = dateFormat.format(Date(dayMillis))
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    textHeight
                )
            }
            columnLayout.addView(label)

            containerChart.addView(columnLayout)
        }


        yAxisContainer.removeAllViews()

        val steps = 4
        for (i in steps downTo 0) {
            val value = maxCalories * i / steps
            val tv = TextView(requireContext()).apply {
                text = value.toString()
                textSize = 12f
                gravity = Gravity.END
                setTextColor(Color.GRAY)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    0,
                    1f
                )
            }
            yAxisContainer.addView(tv)
        }
    }

    private fun drawYearChart(
        workouts: List<com.example.sportapp.data.models.Workout>,
        chartHeightPx: Int
    ) {
        val columnWidth = 40
        val columnSpacing = 20
        val textHeight = 40
        val caloriesTextMargin = 4


        val months = viewModel.getMonthsForCurrentYear()

        val caloriesByMonth = mutableMapOf<Long, Int>()
        months.forEach { (monthName, monthStart) ->
            val (monthStartMillis, monthEndMillis) = viewModel.getMonthRange(monthStart)
            val calories = workouts.filter { it.date in monthStartMillis..monthEndMillis }
                .sumOf { it.caloriesBurned }
            caloriesByMonth[monthStart] = calories
        }

        val maxCalories = caloriesByMonth.values.maxOrNull() ?: 1

        months.forEachIndexed { index, (monthName, monthStart) ->
            val totalCalories = caloriesByMonth[monthStart] ?: 0

            val availableHeight = chartHeightPx - textHeight
            val barHeight = if (maxCalories > 0 && availableHeight > 0)
                (totalCalories.toFloat() / maxCalories * availableHeight).toInt()
            else 0

            val columnLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    columnWidth + columnSpacing,
                    LinearLayout.LayoutParams.MATCH_PARENT
                ).apply {
                    rightMargin = columnSpacing / 2
                    leftMargin = columnSpacing / 2
                }
            }

            val topSection = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }

            val topSpace = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }
            topSection.addView(topSpace)

            val caloriesText = TextView(requireContext()).apply {
                text = totalCalories.toString()
                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = caloriesTextMargin
                }
            }
            topSection.addView(caloriesText)
            columnLayout.addView(topSection)

            val bar = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(columnWidth, barHeight).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                }
                setBackgroundColor(resources.getColor(R.color.purple_500))
            }
            columnLayout.addView(bar)

            val label = TextView(requireContext()).apply {
                text = monthName
                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    textHeight
                )
            }
            columnLayout.addView(label)

            containerChart.addView(columnLayout)
        }

        yAxisContainer.removeAllViews()

        val steps = 4
        for (i in steps downTo 0) {
            val value = maxCalories * i / steps
            val tv = TextView(requireContext()).apply {
                text = value.toString()
                textSize = 12f
                gravity = Gravity.END
                setTextColor(Color.GRAY)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    0,
                    1f
                )
            }
            yAxisContainer.addView(tv)
        }
    }
}
