package com.healthmate.app.ui

import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.healthmate.app.R
import com.healthmate.app.data.GoalEntry
import com.healthmate.app.databinding.ActivitySettingsBinding
import com.healthmate.app.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var viewModel: HealthViewModel
    private lateinit var goalsAdapter: GoalsAdapter
    
    private var editingGoalId: Long? = null
    
    private var selectedGoalType = "DAILY"
    private var selectedStartDate: Long? = null
    private var selectedEndDate: Long? = null
    private var selectedDayOfWeek: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        viewModel = ViewModelProvider(this)[HealthViewModel::class.java]

        setupToolbar()
        setupGoalTypeToggle()
        setupInputs()
        setupActiveGoalsList()
        setupSaveButton()
        
        observeGoals()

        // Check for edit intent from Home
        val editGoalId = intent.getLongExtra("EDIT_GOAL_ID", -1L)
        if (editGoalId != -1L) {
             viewModel.allActiveGoals.observe(this) { goals ->
                 val goalToEdit = goals.find { it.id == editGoalId }
                 if (goalToEdit != null) {
                     populateFormForEditing(goalToEdit)
                 }
             }
        }
    }
    
    private fun setupToolbar() {
        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupGoalTypeToggle() {
        binding.toggleGoalType.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnDaily -> {
                        selectedGoalType = "DAILY"
                        binding.layoutDayOfWeek.visibility = View.GONE
                        binding.layoutCustomDates.visibility = View.GONE
                        binding.editGoalName.hint = "Goal Name (Optional)"
                    }
                    R.id.btnWeekly -> {
                        selectedGoalType = "WEEKLY"
                        binding.layoutDayOfWeek.visibility = View.VISIBLE
                        binding.layoutCustomDates.visibility = View.GONE
                        binding.editGoalName.hint = "Goal Name (e.g., Weekend)"
                    }
                    R.id.btnCustom -> {
                        selectedGoalType = "CUSTOM"
                        binding.layoutDayOfWeek.visibility = View.GONE
                        binding.layoutCustomDates.visibility = View.VISIBLE
                        binding.editGoalName.hint = "Goal Name (e.g., Vacation)"
                    }
                }
            }
        }
    }
    
    private fun setupInputs() {
        // Pre-fill defaults
        binding.editStepsGoal.setText("10000")
        binding.editWaterGoal.setText("2000")
        binding.editSleepGoal.setText("8.0")
        binding.editCaloriesGoal.setText("2000")

        // Dropdown for Week Days
        val days = resources.getStringArray(R.array.days_of_week)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, days)
        binding.dropdownDayOfWeek.setAdapter(adapter)
        
        binding.dropdownDayOfWeek.setOnItemClickListener { _, _, position, _ ->
            // Position 0 = Sunday (Calendar.SUNDAY = 1), so +1 to match Calendar constants
            selectedDayOfWeek = position + 1
        }
        
        // Date Pickers
        binding.btnStartDate.setOnClickListener {
            showDatePicker { date ->
                selectedStartDate = date
                binding.btnStartDate.text = formatDate(date)
            }
        }
        
        binding.btnEndDate.setOnClickListener {
            showDatePicker { date ->
                selectedEndDate = date
                binding.btnEndDate.text = formatDate(date)
            }
        }
    }
    
    private fun setupActiveGoalsList() {
        goalsAdapter = GoalsAdapter(
            onDeleteClick = { goal ->
                viewModel.deleteGoal(goal)
                Toast.makeText(this, "Goal deleted", Toast.LENGTH_SHORT).show()
            },
            onItemClick = { goal ->
                populateFormForEditing(goal)
            }
        )
        
        binding.recyclerGoals.apply {
            layoutManager = LinearLayoutManager(this@SettingsActivity)
            adapter = goalsAdapter
        }
    }
    
    private fun observeGoals() {
        viewModel.allActiveGoals.observe(this) { goals ->
            goalsAdapter.submitList(goals)
        }
    }
    
    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            android.util.Log.d("SettingsActivity", "Save button clicked")
            if (validateInputs()) {
                android.util.Log.d("SettingsActivity", "Validation passed")
                val goal = createGoalFromInputs().copy(id = editingGoalId ?: 0L)
                android.util.Log.d("SettingsActivity", "Creating/Updating goal: $goal")
                viewModel.addGoal(goal)
                Toast.makeText(this, if (editingGoalId != null) "Goal Updated!" else "Goal Saved!", Toast.LENGTH_SHORT).show()
                resetInputs()
            } else {
                android.util.Log.e("SettingsActivity", "Validation failed")
                Toast.makeText(this, "Please check input fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun validateInputs(): Boolean {
        // Reset errors
        binding.editStepsGoal.error = null
        binding.editWaterGoal.error = null
        binding.editSleepGoal.error = null
        binding.editCaloriesGoal.error = null
        
        // Specific Type Validation
        if (selectedGoalType == "WEEKLY" && selectedDayOfWeek == null) {
            Toast.makeText(this, "Please select a day of the week", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (selectedGoalType == "CUSTOM") {
            if (selectedStartDate == null || selectedEndDate == null) {
                Toast.makeText(this, "Please select start and end dates", Toast.LENGTH_SHORT).show()
                return false
            }
            if (selectedEndDate!! < selectedStartDate!!) {
                Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show()
                return false
            }
        }

        val steps = binding.editStepsGoal.text.toString().toIntOrNull()
        val water = binding.editWaterGoal.text.toString().toIntOrNull()
        val sleep = binding.editSleepGoal.text.toString().toFloatOrNull()
        val calories = binding.editCaloriesGoal.text.toString().toIntOrNull()

        var isValid = true

        if (steps == null || steps !in 1000..50000) {
            binding.editStepsGoal.error = "1,000 - 50,000"
            isValid = false
        }
        if (water == null || water !in 500..10000) {
            binding.editWaterGoal.error = "500 - 10,000"
            isValid = false
        }
        if (sleep == null || sleep !in 1.0..16.0) {
            binding.editSleepGoal.error = "1 - 16 hours"
            isValid = false
        }
        if (calories == null || calories !in 500..10000) {
            binding.editCaloriesGoal.error = "500 - 10,000"
            isValid = false
        }

        return isValid
    }
    
    private fun createGoalFromInputs(): GoalEntry {
        val nameInput = binding.editGoalName.text.toString()
        val defaultName = when(selectedGoalType) {
            "DAILY" -> "My Daily Goals" 
            "WEEKLY" -> "${binding.dropdownDayOfWeek.text} Goals"
            "CUSTOM" -> "Custom Period Goals"
            else -> "Goal"
        }
        
        val finalName = if (nameInput.isNotBlank()) nameInput else defaultName
        
        return GoalEntry(
            type = selectedGoalType,
            name = finalName,
            stepsGoal = binding.editStepsGoal.text.toString().toInt(),
            waterGoal = binding.editWaterGoal.text.toString().toInt(),
            sleepGoal = binding.editSleepGoal.text.toString().toFloat(),
            caloriesGoal = binding.editCaloriesGoal.text.toString().toInt(),
            startDate = if (selectedGoalType == "CUSTOM") selectedStartDate else null,
            endDate = if (selectedGoalType == "CUSTOM") selectedEndDate else null,
            dayOfWeek = if (selectedGoalType == "WEEKLY") selectedDayOfWeek else null
        )
    }
    
    private fun resetInputs() {
        editingGoalId = null
        binding.buttonSave.text = "Save Goal"
        
        binding.editGoalName.text?.clear()
        selectedStartDate = null
        selectedEndDate = null
        binding.btnStartDate.text = "Start Date"
        binding.btnEndDate.text = "End Date"
        
        // Reset to defaults
        binding.editStepsGoal.setText("10000")
        binding.editWaterGoal.setText("2000")
        binding.editSleepGoal.setText("8.0")
        binding.editCaloriesGoal.setText("2000")
    }

    private fun showDatePicker(onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        val picker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth, 0, 0, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                onDateSelected(calendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        // Prevent picking past dates for start date? Optional.
        picker.datePicker.minDate = System.currentTimeMillis() - 86400000 // Allow today
        picker.show()
    }
    
    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    private fun populateFormForEditing(goal: com.healthmate.app.data.GoalEntry) {
        editingGoalId = goal.id
        binding.buttonSave.text = "Update Goal"

        // Type
        when (goal.type) {
            "DAILY" -> binding.toggleGoalType.check(R.id.btnDaily)
            "WEEKLY" -> binding.toggleGoalType.check(R.id.btnWeekly)
            "CUSTOM" -> binding.toggleGoalType.check(R.id.btnCustom)
        }

        // Name
        binding.editGoalName.setText(goal.name)

        // Metrics
        binding.editStepsGoal.setText(goal.stepsGoal.toString())
        binding.editWaterGoal.setText(goal.waterGoal.toString())
        binding.editSleepGoal.setText(goal.sleepGoal.toString())
        binding.editCaloriesGoal.setText(goal.caloriesGoal.toString())

        // Dates
        selectedStartDate = goal.startDate
        selectedEndDate = goal.endDate
        binding.btnStartDate.text = formatDate(goal.startDate ?: 0L)
        binding.btnEndDate.text = formatDate(goal.endDate ?: 0L)

        // Day of Week
        selectedDayOfWeek = goal.dayOfWeek
        if (goal.dayOfWeek != null) {
            // Spinner is 0-indexed, Calendar days are 1-based (Sun=1)
            // So index = day - 1
            // Check bounds just in case
            val adapter = binding.dropdownDayOfWeek.adapter
            if (adapter.count >= goal.dayOfWeek) {
                 binding.dropdownDayOfWeek.setText(adapter.getItem(goal.dayOfWeek - 1).toString(), false)
            }
        }
        
        // Scroll to top
        binding.root.findViewById<androidx.core.widget.NestedScrollView>(R.id.scrollView)?.smoothScrollTo(0, 0)
        
        Toast.makeText(this, "Editing: ${goal.name ?: "Goal"}", Toast.LENGTH_SHORT).show()
    }
}
