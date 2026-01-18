package com.example.sportapp.ui.home

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.Workout
import com.example.sportapp.data.models.User
import com.example.sportapp.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel
    private var userId: Int = 0
    private lateinit var db: SportDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        val auth = AuthenticationManager(requireContext())
        val currentUserId = auth.getCurrentUserId()
        userId = if (currentUserId == -1) 0 else currentUserId.toInt()

        db = SportDatabase.getInstance(requireContext())
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        viewModel.init(db, userId)

        addTestWorkoutIfNeeded()
        setupUI()

        return view
    }
    private fun addTestWorkoutIfNeeded() {
        val existingWorkouts = db.getWorkoutsForUser(userId)

        if (existingWorkouts.isEmpty()) {
            try {
                val testWorkout = Workout(
                    workoutId = 0,
                    userId = userId,
                    name = "Утренняя зарядка",
                    date = System.currentTimeMillis(),
                    durationMinutes = 30,
                    caloriesBurned = 250,
                    activityTypeId = null,
                    isCustom = true
                )

                val workoutIdLong = db.addWorkout(testWorkout)

                if (workoutIdLong > 0) {
                    Toast.makeText(
                        requireContext(),
                        "Добавлена тестовая тренировка",
                        Toast.LENGTH_SHORT
                    ).show()


                    viewModel.loadData()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Не удалось создать тестовую тренировку",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupUI() {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        binding.dateTxt.text = sdf.format(Date())

        viewModel.user.observe(viewLifecycleOwner) { user: User ->
            binding.numbeCalories.text = "${user.dailyCalorieGoal}кк"
            updateProgressBar()
        }

        viewModel.spentCalories.observe(viewLifecycleOwner) { spent ->
            binding.progreeNumberKk.text = "$spent кк"
            val goal = viewModel.user.value?.dailyCalorieGoal ?: 2000
            val percent = ((spent.toFloat() / goal) * 100).toInt().coerceAtMost(100)
            binding.progressBar.progress = percent
            updateProgressBar()
        }
        viewModel.todayWorkouts.observe(viewLifecycleOwner) { workouts ->
            setupTodayWorkoutsUI(workouts)
            updateProgressBar()
        }

        binding.edditKk.setOnClickListener { showEditGoalDialog() }
    }
    private fun updateProgressBar(spentCalories: Int? = null) {
        val spent = spentCalories ?: viewModel.spentCalories.value ?: 0
        val goal = viewModel.user.value?.dailyCalorieGoal ?: 2000


        binding.progreeNumberKk.text = "$spent кк"

        val percent = if (goal > 0) {
            ((spent.toFloat() / goal) * 100).toInt().coerceAtMost(100)
        } else {
            0
        }

        binding.progressBar.progress = percent
    }

    private fun setupTodayWorkoutsUI(workouts: List<Workout>) {
        binding.containerActionToDay.removeAllViews()

        if (workouts.isEmpty()) {
            val txt = TextView(requireContext()).apply {
                text = "Нет тренировок сегодня"
                textSize = 16f
                setPadding(8, 8, 8, 8)
            }
            binding.containerActionToDay.addView(txt)
        } else {
            workouts.forEach { workout ->
                addWorkoutCard(workout)
            }
        }
    }

    private fun addWorkoutCard(workout: Workout) {
        val view = layoutInflater.inflate(R.layout.item_card_action, binding.containerActionToDay, false)
        val dateTxt = view.findViewById<TextView>(R.id.dateTxt)
        val nameTxt = view.findViewById<TextView>(R.id.nameWorkout)
        val timeTxt = view.findViewById<TextView>(R.id.time)
        val kkTxt = view.findViewById<TextView>(R.id.Kk)
        val exercisesLayout = view.findViewById<LinearLayout>(R.id.exercisesLayout)
        val header = view.findViewById<LinearLayout>(R.id.headerLayout)

        dateTxt.text = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(workout.date))
        nameTxt.text = workout.name
        timeTxt.text = "${workout.durationMinutes} мин"
        kkTxt.text = "${workout.caloriesBurned} кк"
        exercisesLayout.visibility = View.GONE

        header.setOnClickListener {
            exercisesLayout.visibility =
                if (exercisesLayout.visibility == View.GONE) {
                    loadExercises(workout.workoutId, exercisesLayout)
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        header.setOnLongClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Удалить тренировку?")
                .setMessage("Вы точно хотите удалить эту тренировку и все её упражнения?")
                .setPositiveButton("Да") { _, _ ->
                    db.deleteWorkout(workout.workoutId)
                    binding.containerActionToDay.removeView(view)
                    viewModel.loadData()
                }
                .setNegativeButton("Нет", null)
                .show()
            true
        }

        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(0, 0, 0, 16)
        binding.containerActionToDay.addView(view, layoutParams)
    }

    private fun loadExercises(workoutId: Int, container: LinearLayout) {
        container.removeAllViews()
        val exercises = db.getExercisesForWorkout(workoutId)
        val types = db.getAllExerciseTypes()

        exercises.forEach { exercise ->
            val type = types.first { it.exerciseTypeId == exercise.exerciseTypeId }
            val view = layoutInflater.inflate(R.layout.item_exercise_card_mini, container, false)
            view.findViewById<TextView>(R.id.category).text = type.category
            view.findViewById<TextView>(R.id.nameG).text = type.name
            view.findViewById<TextView>(R.id.numbeRaz).text = "${exercise.repetitions}x"
            view.findViewById<TextView>(R.id.numbePovtor).text = exercise.sets.toString()
            view.findViewById<TextView>(R.id.Kk).text = "${exercise.caloriesBurned.toInt()} кк"
            container.addView(view)
        }
    }

    private fun showEditGoalDialog() {
        val currentGoal = viewModel.user.value?.dailyCalorieGoal ?: return
        val dialogView = layoutInflater.inflate(R.layout.item_eddit_kk, null)
        val editText = dialogView.findViewById<EditText>(R.id.editCaloriesGoal)
        editText.setText(currentGoal.toString())

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }
        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val newGoal = editText.text.toString().toIntOrNull()
            if (newGoal != null) {
                viewModel.saveNewGoal(newGoal)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Введите число", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.hide()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
