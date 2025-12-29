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


class AddEditHealthEntryBottomSheet(
    private val entry: HealthEntry?,
    private val onSave: (String, Double, Int, Int, Double, Int, String, String) -> Unit
) : BottomSheetDialogFragment() {

    private var selectedMood = "okay"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_add_edit_health_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMoodSelection(view)
        setupDatePicker(view)
        setupSaveButton(view)
        setupCloseButton(view)
        populateFields(view)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): android.app.Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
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
            view.findViewById<MaterialButton>(buttonId).setOnClickListener {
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
        val defaultStrokeColor = 0xFFE5E5EA.toInt()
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

            val button = layout.findViewById<MaterialButton>(buttonId)
            val label = layout.getChildAt(1) as TextView

            if (layoutId == selectedLayoutId) {
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(selectedColor)
                button.strokeColor = android.content.res.ColorStateList.valueOf(selectedColor)
                label.setTextColor(selectedColor)
            } else {
                button.backgroundTintList = android.content.res.ColorStateList.valueOf(defaultBgColor)
                button.strokeColor = android.content.res.ColorStateList.valueOf(defaultStrokeColor)
                label.setTextColor(defaultTextColor)
            }
        }
    }

    private fun setupDatePicker(view: View) {
        val dateEditText = view.findViewById<TextInputEditText>(R.id.editTextDate)
        dateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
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
            val dateEditText = view.findViewById<TextInputEditText>(R.id.editTextDate)
            val weightEditText = view.findViewById<TextInputEditText>(R.id.editTextWeight)
            val stepsEditText = view.findViewById<TextInputEditText>(R.id.editTextSteps)
            val waterEditText = view.findViewById<TextInputEditText>(R.id.editTextWater)
            val sleepEditText = view.findViewById<TextInputEditText>(R.id.editTextSleep)
            val caloriesEditText = view.findViewById<TextInputEditText>(R.id.editTextCalories)
            val notesEditText = view.findViewById<TextInputEditText>(R.id.editTextNotes)

            val date = dateEditText.text.toString()
            val weight = weightEditText.text.toString().toDoubleOrNull() ?: 0.0
            val steps = stepsEditText.text.toString().toIntOrNull() ?: 0
            val water = waterEditText.text.toString().toIntOrNull() ?: 0
            val sleep = sleepEditText.text.toString().toDoubleOrNull() ?: 0.0
            val calories = caloriesEditText.text.toString().toIntOrNull() ?: 0
            val notes = notesEditText.text.toString()

            onSave(date, weight, steps, water, sleep, calories, selectedMood, notes)
            dismiss()
        }
    }

    private fun setupCloseButton(view: View) {
        view.findViewById<ImageButton>(R.id.buttonClose).setOnClickListener {
            dismiss()
        }
    }

    private fun populateFields(view: View) {
        entry?.let { e ->
            // ✅ EXPLICIT String conversion - THIS FIXES THE ERROR
            view.findViewById<TextInputEditText>(R.id.editTextDate)?.setText(e.date.toString())
            view.findViewById<TextInputEditText>(R.id.editTextWeight)?.setText(e.weight.toString())
            view.findViewById<TextInputEditText>(R.id.editTextSteps)?.setText(e.steps.toString())
            view.findViewById<TextInputEditText>(R.id.editTextWater)?.setText(e.waterIntake.toString())
            view.findViewById<TextInputEditText>(R.id.editTextSleep)?.setText(e.sleep.toString())
            view.findViewById<TextInputEditText>(R.id.editTextCalories)?.setText(e.calories.toString())
            view.findViewById<TextInputEditText>(R.id.editTextNotes)?.setText(e.notes.toString())

            // Set title
            view.findViewById<TextView>(R.id.textViewTitle)?.text = "Edit Record"

            // Select existing mood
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
