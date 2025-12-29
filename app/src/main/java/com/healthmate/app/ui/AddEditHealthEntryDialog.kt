package com.healthmate.app.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddEditHealthEntryDialog(
    private val entry: HealthEntry? = null,
    private val onSave: (Long, Float, Int, Int, Float, Int, String, String?) -> Unit
) : BottomSheetDialogFragment() {

    private var selectedDate: Long = System.currentTimeMillis()
    private var selectedMood: String = "Okay"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_edit_health_entry, container, false)
    }

    override fun onStart() {
        super.onStart()
        // Configure bottom sheet behavior
        dialog?.let {
            val bottomSheet = it.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->
                val behavior = com.google.android.material.bottomsheet.BottomSheetBehavior.from(sheet)
                behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isDraggable = true
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val titleView = view.findViewById<TextView>(R.id.textViewTitle)
        val closeButton = view.findViewById<ImageButton>(R.id.buttonClose)
        val editDate = view.findViewById<EditText>(R.id.editTextDate)
        val editWeight = view.findViewById<EditText>(R.id.editTextWeight)
        val editSteps = view.findViewById<EditText>(R.id.editTextSteps)
        val editWater = view.findViewById<EditText>(R.id.editTextWater)
        val editSleep = view.findViewById<EditText>(R.id.editTextSleep)
        val editCalories = view.findViewById<EditText>(R.id.editTextCalories)
        val editNotes = view.findViewById<EditText>(R.id.editTextNotes)
        val buttonSave = view.findViewById<Button>(R.id.buttonSave)

        val moodButtons = listOf(
            view.findViewById<TextView>(R.id.moodAwful) to "Awful",
            view.findViewById<TextView>(R.id.moodBad) to "Bad",
            view.findViewById<TextView>(R.id.moodOkay) to "Okay",
            view.findViewById<TextView>(R.id.moodGood) to "Good",
            view.findViewById<TextView>(R.id.moodGreat) to "Great"
        )

        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        if (entry != null) {
            selectedDate = entry.date
            selectedMood = entry.mood
            editWeight.setText(entry.weight.toString())
            editSteps.setText(entry.steps.toString())
            editWater.setText(entry.waterIntake.toString())
            editSleep.setText(entry.sleep.toString())
            editCalories.setText(entry.calories.toString())
            editNotes.setText(entry.notes)
            titleView.text = "Edit Health Record"
            buttonSave.text = "Update Record"
        } else {
            titleView.text = "New Health Record"
            buttonSave.text = "Add Record"
        }

        editDate.setText(dateFormat.format(Date(selectedDate)))
        
        // Setup mood selection - using parent LinearLayout for click handling
        val moodLayouts = listOf(
            view.findViewById<View>(R.id.moodLayoutAwful) to "Awful",
            view.findViewById<View>(R.id.moodLayoutBad) to "Bad",
            view.findViewById<View>(R.id.moodLayoutOkay) to "Okay",
            view.findViewById<View>(R.id.moodLayoutGood) to "Good",
            view.findViewById<View>(R.id.moodLayoutGreat) to "Great"
        )
        
        moodLayouts.forEach { (layout, mood) ->
            layout.setOnClickListener {
                selectedMood = mood
                updateMoodButtons(moodButtons, mood)
            }
        }
        updateMoodButtons(moodButtons, selectedMood)

        editDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selectedDate
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedDate = calendar.timeInMillis
                    editDate.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        closeButton.setOnClickListener {
            dismiss()
        }

        buttonSave.setOnClickListener {
            val weight = editWeight.text.toString().toFloatOrNull()
            val steps = editSteps.text.toString().toIntOrNull()
            val water = editWater.text.toString().toIntOrNull()
            val sleep = editSleep.text.toString().toFloatOrNull()
            val calories = editCalories.text.toString().toIntOrNull()
            val notes = editNotes.text.toString()

            var hasError = false
            
            // Validate Weight
            if (weight == null || weight < 20 || weight > 300) {
                editWeight.error = "Valid weight (20-300kg) required"
                hasError = true
            }
            
            // Validate Steps
            if (steps == null || steps < 0 || steps > 100000) {
                editSteps.error = "Valid steps (0-100k) required"
                hasError = true
            }
            
            // Validate Water
            if (water == null || water < 0 || water > 10000) {
                editWater.error = "Valid water (0-10k ml) required"
                hasError = true
            }
            
            // Validate Sleep
            if (sleep == null || sleep < 0 || sleep > 24) {
                editSleep.error = "Valid sleep (0-24 hrs) required"
                hasError = true
            }
            
            // Validate Calories
            if (calories == null || calories < 0 || calories > 10000) {
                editCalories.error = "Valid calories (0-10k) required"
                hasError = true
            }

            if (!hasError) {
                onSave(selectedDate, weight!!, steps!!, water!!, sleep!!, calories!!, selectedMood, notes)
                dismiss()
            }
        }
    }

    private fun updateMoodButtons(buttons: List<Pair<TextView, String>>, selectedMood: String) {
        buttons.forEach { (button, mood) ->
            if (mood == selectedMood) {
                button.alpha = 1.0f
                button.scaleX = 1.1f
                button.scaleY = 1.1f
            } else {
                button.alpha = 0.5f
                button.scaleX = 1.0f
                button.scaleY = 1.0f
            }
        }
    }
}
