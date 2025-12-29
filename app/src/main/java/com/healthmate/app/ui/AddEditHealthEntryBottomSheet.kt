package com.healthmate.app.ui

import android.widget.Button
import android.widget.EditText

import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry

import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat


import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController

class AddEditHealthEntryBottomSheet : BottomSheetDialogFragment() {
    private val healthViewModel: com.healthmate.app.viewmodel.HealthViewModel by activityViewModels()
    private var entry: HealthEntry? = null

    private var selectedMood: String? = null // Changed to nullable - no default mood

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_edit_health_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            if (it.containsKey("healthEntry")) {
                entry = it.getParcelable("healthEntry")
            }
        }

        setupMoodSelection(view)
        setupDatePicker(view)
        setupSaveButton(view)
        setupCloseButton(view)
        populateFields(view)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): android.app.Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        // Enable keyboard adjustment
        dialog.window?.setSoftInputMode(
            android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.peekHeight = 0
                behavior.isDraggable = true

                // Set appropriate height
                val displayMetrics = resources.displayMetrics
                val height = (displayMetrics.heightPixels * 0.90).toInt()
                it.layoutParams.height = height
            }
        }
        return dialog
    }

    private fun setupMoodSelection(view: View) {
        val moods = mapOf(
            R.id.moodAwful to R.id.moodLayoutAwful,
            R.id.moodBad to R.id.moodLayoutBad,
            R.id.moodOkay to R.id.moodLayoutOkay,
            R.id.moodGood to R.id.moodLayoutGood,
            R.id.moodGreat to R.id.moodLayoutGreat
        )

        moods.forEach { (buttonId, layoutId) ->
            view.findViewById<View>(layoutId).setOnClickListener {
                val moodName = when (buttonId) {
                    R.id.moodAwful -> "awful"
                    R.id.moodBad -> "bad"
                    R.id.moodOkay -> "okay"
                    R.id.moodGood -> "good"
                    else -> "great"
                }
                selectMood(moodName, layoutId, view)
            }
        }
    }

    private fun selectMood(mood: String, selectedLayoutId: Int, view: View) {
        selectedMood = mood

        val moodLayouts = listOf(
            R.id.moodLayoutAwful,
            R.id.moodLayoutBad,
            R.id.moodLayoutOkay,
            R.id.moodLayoutGood,
            R.id.moodLayoutGreat
        )

        val selectedColor = 0xFF007AFF.toInt()
        val defaultBgColor = 0xFFF2F2F7.toInt()
        val defaultTextColor = 0xFF8E8E93.toInt()

        moodLayouts.forEach { layoutId ->
            val layout = view.findViewById<LinearLayout>(layoutId)
            val buttonId = when (layoutId) {
                R.id.moodLayoutAwful -> R.id.moodAwful
                R.id.moodLayoutBad -> R.id.moodBad
                R.id.moodLayoutOkay -> R.id.moodOkay
                R.id.moodLayoutGood -> R.id.moodGood
                else -> R.id.moodGreat
            }

            val button = layout.findViewById<TextView>(buttonId)
            val label = layout.getChildAt(1) as TextView

            if (layoutId == selectedLayoutId) {
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(selectedColor)
                label.setTextColor(selectedColor)
            } else {
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(defaultBgColor)
                label.setTextColor(defaultTextColor)
            }
        }
    }

    private fun setupDatePicker(view: View) {
        val dateEditText = view.findViewById<TextInputEditText>(R.id.editTextDate)

        // Set default date to today
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        dateEditText.setText(dateFormat.format(calendar.time))

        dateEditText.setOnClickListener {
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    dateEditText.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }
    }

    private fun setupSaveButton(view: View) {
        view.findViewById<MaterialButton>(R.id.buttonSave).setOnClickListener {
            if (validateAndSave(view)) {
                dismiss()
            }
        }
    }

    private fun validateAndSave(view: View): Boolean {
        val dateEditText = view.findViewById<TextInputEditText>(R.id.editTextDate)
        val weightEditText = view.findViewById<TextInputEditText>(R.id.editTextWeight)
        val stepsEditText = view.findViewById<TextInputEditText>(R.id.editTextSteps)
        val waterEditText = view.findViewById<TextInputEditText>(R.id.editTextWater)
        val sleepEditText = view.findViewById<TextInputEditText>(R.id.editTextSleep)
        val caloriesEditText = view.findViewById<TextInputEditText>(R.id.editTextCalories)
        val notesEditText = view.findViewById<TextInputEditText>(R.id.editTextNotes)

        // Parse Date
        val dateStr = dateEditText.text.toString()
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        val date = try {
            dateFormat.parse(dateStr)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        val weight = weightEditText.text.toString().toFloatOrNull() ?: 0f
        val steps = stepsEditText.text.toString().toIntOrNull() ?: 0
        val water = waterEditText.text.toString().toIntOrNull() ?: 0
        val sleep = sleepEditText.text.toString().toFloatOrNull() ?: 0f
        val calories = caloriesEditText.text.toString().toIntOrNull() ?: 0
        val notes = notesEditText.text.toString().trim()

        // Validation: Check if at least one field is filled (excluding date which always has value)
        val hasData = selectedMood != null ||
                weight > 0f ||
                steps > 0 ||
                water > 0 ||
                sleep > 0f ||
                calories > 0 ||
                notes.isNotEmpty()

        if (!hasData && entry == null) {
            // Show user-friendly message
            showValidationMessage(view, "Please fill at least one field to create a record")
            return false
        }

        // For editing, allow saving even if user clears all data (they might want to update date only)
        if (entry == null) {
            val newEntry = HealthEntry(
                id = 0,
                date = date,
                weight = weight,
                steps = steps,
                waterIntake = water,
                sleep = sleep,
                calories = calories,
                mood = selectedMood ?: "", // Empty mood if not selected
                notes = notes
            )
            healthViewModel.insert(newEntry)
            showSuccessMessage(view, "Record added successfully!")
        } else {
            val updatedEntry = entry!!.copy(
                date = date,
                weight = weight,
                steps = steps,
                waterIntake = water,
                sleep = sleep,
                calories = calories,
                mood = selectedMood ?: entry!!.mood, // Keep old mood if not changed
                notes = notes
            )
            healthViewModel.update(updatedEntry)
            showSuccessMessage(view, "Record updated successfully!")
        }

        return true
    }

    private fun showValidationMessage(view: View, message: String) {
        // Use Snackbar for user-friendly feedback
        com.google.android.material.snackbar.Snackbar.make(
            view,
            message,
            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
        ).setAnchorView(view.findViewById<MaterialButton>(R.id.buttonSave))
            .setBackgroundTint(0xFFFF3B30.toInt()) // Red color for error
            .setTextColor(0xFFFFFFFF.toInt())
            .show()
    }

    private fun showSuccessMessage(view: View, message: String) {
        com.google.android.material.snackbar.Snackbar.make(
            view,
            message,
            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
        ).setAnchorView(view.findViewById<MaterialButton>(R.id.buttonSave))
            .setBackgroundTint(0xFF34C759.toInt()) // Green color for success
            .setTextColor(0xFFFFFFFF.toInt())
            .show()
    }

    private fun setupCloseButton(view: View) {
        view.findViewById<ImageButton>(R.id.buttonClose).setOnClickListener {
            dismiss()
        }
    }

    private fun populateFields(view: View) {
        entry?.let { e ->
            val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
            view.findViewById<TextInputEditText>(R.id.editTextDate)?.setText(dateFormat.format(Date(e.date)))

            // Only populate non-zero values to keep UI clean
            if (e.weight > 0f) {
                view.findViewById<TextInputEditText>(R.id.editTextWeight)?.setText(
                    if (e.weight % 1 == 0f) e.weight.toInt().toString() else e.weight.toString()
                )
            }
            if (e.steps > 0) {
                view.findViewById<TextInputEditText>(R.id.editTextSteps)?.setText(e.steps.toString())
            }
            if (e.waterIntake > 0) {
                view.findViewById<TextInputEditText>(R.id.editTextWater)?.setText(e.waterIntake.toString())
            }
            if (e.sleep > 0f) {
                view.findViewById<TextInputEditText>(R.id.editTextSleep)?.setText(
                    if (e.sleep % 1 == 0f) e.sleep.toInt().toString() else e.sleep.toString()
                )
            }
            if (e.calories > 0) {
                view.findViewById<TextInputEditText>(R.id.editTextCalories)?.setText(e.calories.toString())
            }
            e.notes?.let {
                if (it.isNotEmpty()) {
                    view.findViewById<TextInputEditText>(R.id.editTextNotes)?.setText(e.notes)
                }
            }

            // Set title
            view.findViewById<TextView>(R.id.textViewTitle)?.text = "Edit Record"
            view.findViewById<MaterialButton>(R.id.buttonSave)?.text = "Update Record"

            // Select existing mood if available
            if (e.mood.isNotEmpty()) {
                val moodLayoutId = when (e.mood) {
                    "awful" -> R.id.moodLayoutAwful
                    "bad" -> R.id.moodLayoutBad
                    "good" -> R.id.moodLayoutGood
                    "great" -> R.id.moodLayoutGreat
                    else -> R.id.moodLayoutOkay
                }
                selectMood(e.mood, moodLayoutId, view)
            }
        }
    }
}
