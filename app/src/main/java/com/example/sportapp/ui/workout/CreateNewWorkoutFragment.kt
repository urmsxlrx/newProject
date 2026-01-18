package com.example.sportapp.ui.workout

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.Exercise
import com.example.sportapp.data.models.ExerciseType
import com.example.sportapp.data.models.Workout
import com.example.sportapp.data.static.ListExerciseType
import java.text.SimpleDateFormat
import java.util.*

class CreateNewWorkoutFragment : Fragment() {

    private lateinit var containerExercises: LinearLayout
    private lateinit var editWorkoutName: EditText
    private lateinit var editDuration: EditText
    private lateinit var editDate: EditText
    private val calendar = Calendar.getInstance()
    private var userId: Int = 0

    private val categories = mutableListOf<String>()
    private val exercises = mutableListOf<ExerciseType>()
    private val selectedExercises = mutableListOf<Exercise>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_new_workout, container, false)

        containerExercises = view.findViewById(R.id.containernewGymnastics)
        editWorkoutName = view.findViewById(R.id.nameWorkout)
        editDuration = view.findViewById(R.id.time)
        editDate = view.findViewById(R.id.dateW)
        editDate.inputType = InputType.TYPE_NULL

        val auth = AuthenticationManager(requireContext())
        val currentUserId = auth.getCurrentUserId()
        userId = if (currentUserId == -1) 0 else currentUserId.toInt()


        loadExerciseTypes()

        view.findViewById<LinearLayout>(R.id.newGymnastics).setOnClickListener { addExerciseCard() }
        view.findViewById<Button>(R.id.btnsave).setOnClickListener { saveWorkout() }
        view.findViewById<Button>(R.id.btnclance).setOnClickListener { requireActivity().onBackPressed() }

        setupDatePicker()
        return view
    }

    private fun loadExerciseTypes() {
        val db = SportDatabase.getInstance(requireContext())
        if (db.getAllExerciseTypes().isEmpty()) {
            ListExerciseType.seedExerciseType(db)
        }

        exercises.clear()
        exercises.addAll(db.getAllExerciseTypes())
        categories.clear()
        categories.addAll(exercises.map { it.category }.distinct())
    }
    private fun addExerciseCard() {
        val inflater = layoutInflater
        val exerciseView = inflater.inflate(R.layout.item_new_exercise, containerExercises, false)

        val spinnerCategory = exerciseView.findViewById<Spinner>(R.id.categoryGymnastics)
        val spinnerName = exerciseView.findViewById<Spinner>(R.id.nameGymnastics)
        val editReps = exerciseView.findViewById<EditText>(R.id.numberGymnastics)
        val editSets = exerciseView.findViewById<EditText>(R.id.podhodsGymnastics)
        val btnOk = exerciseView.findViewById<Button>(R.id.btnSave)
        val btnCancel = exerciseView.findViewById<Button>(R.id.btnCancel)

        val adapterCat = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapterCat

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val category = categories[position]
                val names = exercises.filter { it.category == category }.map { it.name }
                val adapterName = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                adapterName.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerName.adapter = adapterName
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnOk.setOnClickListener {
            val category = spinnerCategory.selectedItem.toString()
            val name = spinnerName.selectedItem.toString()
            val reps = editReps.text.toString().toIntOrNull() ?: 0
            val sets = editSets.text.toString().toIntOrNull() ?: 0
            val type = exercises.first { it.name == name && it.category == category }
            val calories = reps * sets * type.caloriesPerRepetition

            val exercise = Exercise(
                workoutId = 0,
                exerciseTypeId = type.exerciseTypeId,
                repetitions = reps,
                sets = sets,
                caloriesBurned = calories
            )
            selectedExercises.add(exercise)
            addExerciseToContainer(exercise, type)

            containerExercises.removeView(exerciseView)
        }

        btnCancel.setOnClickListener { containerExercises.removeView(exerciseView) }

        containerExercises.addView(exerciseView)
    }

    private fun addExerciseToContainer(exercise: Exercise, type: ExerciseType) {
        val inflater = layoutInflater
        val cardView = inflater.inflate(R.layout.item_exercise_card, containerExercises, false)

        cardView.findViewById<TextView>(R.id.category).text = type.category
        cardView.findViewById<TextView>(R.id.nameG).text = type.name
        cardView.findViewById<TextView>(R.id.numbeRaz).text = "${exercise.repetitions}x"
        cardView.findViewById<TextView>(R.id.numbePovtor).text = "${exercise.sets}"
        cardView.findViewById<TextView>(R.id.Kk).text = "${exercise.caloriesBurned} кк"


        cardView.setOnLongClickListener {
            val alertDialog = android.app.AlertDialog.Builder(requireContext())
                .setTitle("Удалить упражнение?")
                .setMessage("Вы точно хотите удалить это упражнение?")
                .setPositiveButton("Да") { _, _ ->
                    containerExercises.removeView(cardView)
                    selectedExercises.remove(exercise)
                }
                .setNegativeButton("Нет", null)
                .create()
            alertDialog.show()
            true
        }

        containerExercises.addView(cardView)
    }

    private fun saveWorkout() {
        val name = editWorkoutName.text.toString()
        val duration = editDuration.text.toString().toIntOrNull() ?: 0
        val date = calendar.timeInMillis

        val db = SportDatabase.getInstance(requireContext())
        val workout = Workout(
            userId = userId,
            name = name,
            date = date,
            durationMinutes = duration,
            caloriesBurned = selectedExercises.sumOf { it.caloriesBurned.toInt() },
            activityTypeId = null,
            isCustom = true
        )
        val workoutId = db.addWorkout(workout).toInt()


        selectedExercises.forEach { exercise ->
            val result = db.addExercise(exercise.copy(workoutId = workoutId))
            if (result <= 0) {
                throw Exception("Не удалось сохранить упражнение")
            }
        }

        requireActivity().onBackPressed()
    }


    private fun setupDatePicker() {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        editDate.setText(sdf.format(calendar.time))

        editDate.isFocusable = false
        editDate.isClickable = true

        editDate.setOnClickListener {
            val dpd = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    editDate.setText(sdf.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }
    }
}
