package com.example.sportapp.ui.workout

import android.app.AlertDialog
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.LinearLayout
import androidx.navigation.fragment.findNavController
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.databinding.FragmentWorkoutBinding
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import com.example.sportapp.data.models.Exercise
import com.example.sportapp.data.models.ExerciseType
import com.example.sportapp.data.models.Workout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class WorkoutFragment : Fragment(R.layout.fragment_workout) {

    private var _binding: FragmentWorkoutBinding? = null
    private val binding get() = _binding!!
    private var userId: Int = 0
    private lateinit var db: SportDatabase

    private val viewModel: WorkoutViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWorkoutBinding.bind(view)



        val auth = AuthenticationManager(requireContext())
        val currentUserId = auth.getCurrentUserId()
        userId = if (currentUserId == -1) 0 else currentUserId.toInt()


        db = SportDatabase.getInstance(requireContext())



        setupClicks()
        observeViewModel()

        viewModel.loadStats(userId)
        loadWorkouts()
    }


    private fun observeViewModel() {

        viewModel.totalTime.observe(viewLifecycleOwner) {
            binding.allTime.text = formatTime(it)
        }

        viewModel.workoutCount.observe(viewLifecycleOwner) {
            binding.allWorkout.text = it.toString()
        }

        viewModel.totalCalories.observe(viewLifecycleOwner) {
            binding.allKk.text = it.toString()
        }
    }



    private fun setupClicks() {

        binding.btnChart.setOnClickListener {
            findNavController().navigate(
                R.id.action_navigation_dumbbell_to_chartFragment
            )
        }

        binding.btnAdd.setOnClickListener { view ->

            val popupMenu = PopupMenu(requireContext(), view)

            popupMenu.menu.add(0, 1, 0, "Добавить тренировку")
            popupMenu.menu.add(0, 2, 1, "Создать свою тренировку")

            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        findNavController().navigate(
                            R.id.action_navigation_dumbbell_to_addWorkoutFragment
                        )
                        true
                    }

                    2 -> {
                        findNavController().navigate(
                            R.id.action_navigation_dumbbell_to_createNewWorkoutFragment
                        )
                        true
                    }

                    else -> false
                }
            }

            popupMenu.show()
        }
    }

    private fun formatTime(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return String.format("%02d:%02d", h, m)
    }

    private fun loadWorkouts() {
        binding.containerActionToDay.removeAllViews()

        val workouts = db.getWorkoutsForUser(userId)

        workouts.forEach { workout ->
            addWorkoutCard(workout)
        }
    }

    private fun addWorkoutCard(workout: Workout) {
        val view = layoutInflater.inflate(
            R.layout.item_card_action,
            binding.containerActionToDay,
            false
        )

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
                    viewModel.loadStats(userId)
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

        exercises.forEach { exercise: Exercise ->
            val type = types.first { it.exerciseTypeId == exercise.exerciseTypeId }
            addExerciseCard(exercise, type, container)
        }
    }

    private fun addExerciseCard(
        exercise: Exercise,
        type: ExerciseType,
        container: LinearLayout
    ) {
        val view = layoutInflater.inflate(
            R.layout.item_exercise_card_mini,
            container,
            false
        )

        view.findViewById<TextView>(R.id.category).text = type.category
        view.findViewById<TextView>(R.id.nameG).text = type.name
        view.findViewById<TextView>(R.id.numbeRaz).text = "${exercise.repetitions}x"
        view.findViewById<TextView>(R.id.numbePovtor).text = exercise.sets.toString()
        view.findViewById<TextView>(R.id.Kk).text = "${exercise.caloriesBurned.toInt()} кк"

        container.addView(view)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
