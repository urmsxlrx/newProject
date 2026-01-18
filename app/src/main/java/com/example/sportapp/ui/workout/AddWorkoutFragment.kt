package com.example.sportapp.ui.workout

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.sportapp.AuthenticationManager
import com.example.sportapp.R
import com.example.sportapp.data.db.SportDatabase
import com.example.sportapp.data.models.ActivityType
import com.example.sportapp.data.models.Workout
import com.example.sportapp.data.static.ListActivityType
import com.example.sportapp.databinding.FragmentAddWorkoutBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddWorkoutFragment : Fragment(R.layout.fragment_add_workout) {

    private var _binding: FragmentAddWorkoutBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: SportDatabase
    private lateinit var activityList: List<ActivityType>
    private var selectedActivityId: Int? = null
    private var userId: Int = 0
    private val calendar = Calendar.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAddWorkoutBinding.bind(view)

        val auth = AuthenticationManager(requireContext())
        val currentUserId = auth.getCurrentUserId()
        userId = if (currentUserId == -1) 0 else currentUserId.toInt()

        db = SportDatabase.getInstance(requireContext())

        setupDurationInput()
        setupDatePicker()
        loadActivities()
        setupClicks()
    }

    private fun setupDurationInput() {
        binding.time.inputType = android.text.InputType.TYPE_CLASS_NUMBER
    }

    private fun setupDatePicker() {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        binding.dateW.setText(sdf.format(calendar.time))

        binding.dateW.isFocusable = false
        binding.dateW.isClickable = true

        binding.dateW.setOnClickListener {
            val dpd = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    binding.dateW.setText(sdf.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }
    }

    private fun loadActivities() {
        activityList = db.getAllActivityTypes()
        if (activityList.isEmpty()) {
            ListActivityType.seedActivityType(db, userId)
            activityList = db.getAllActivityTypes()
        }

        val names = activityList.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.nameWorkout.adapter = adapter

        binding.nameWorkout.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedActivityId = activityList[position].activityTypeId
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedActivityId = null
            }
        }
    }

    private fun setupClicks() {
        binding.btnsave.setOnClickListener { saveWorkout() }
        binding.btnclance.setOnClickListener { findNavController().popBackStack() }
    }

    private fun saveWorkout() {
        val name = binding.nameWorkout.selectedItem?.toString() ?: return
        val durationStr = binding.time.text.toString()
        val dateStr = binding.dateW.text.toString()

        if (durationStr.isBlank() || dateStr.isBlank() || selectedActivityId == null) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val duration = durationStr.toIntOrNull()
        if (duration == null) {
            Toast.makeText(requireContext(), "Неверная длительность", Toast.LENGTH_SHORT).show()
            return
        }

        val dateLong = try {
            val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            sdf.parse(dateStr)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        val activity = activityList.firstOrNull { it.activityTypeId == selectedActivityId }
        if (activity != null) {
            val calories = (duration * activity.caloriesPerMinute).toInt()
            val workout = Workout(
                workoutId = 0,
                userId = userId,
                name = name,
                date = dateLong,
                durationMinutes = duration,
                caloriesBurned = calories,
                activityTypeId = selectedActivityId!!,
                isCustom = true
            )
            db.addWorkout(workout)
            Toast.makeText(requireContext(), "Тренировка добавлена", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        } else {
            Toast.makeText(requireContext(), "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
