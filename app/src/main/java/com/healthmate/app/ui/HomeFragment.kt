package com.healthmate.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.chip.Chip
import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry
import com.healthmate.app.viewmodel.FilterPeriod
import com.healthmate.app.viewmodel.HealthViewModel
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val healthViewModel: HealthViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViews(view)
        observeData(view)
    }

    private fun setupViews(view: View) {
        // Settings button
        view.findViewById<ImageButton>(R.id.buttonSettings).setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        // FAB setup
        view.findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddEditDialog(null)
        }

        // Filter chips
        view.findViewById<Chip>(R.id.chipAllTime).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.ALL_TIME) }
        view.findViewById<Chip>(R.id.chipLast7Days).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.LAST_7_DAYS) }
        view.findViewById<Chip>(R.id.chipLast30Days).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.LAST_30_DAYS) }
    }

    private fun observeData(view: View) {
        // Observe filtered averages
        healthViewModel.filteredAverages.observe(viewLifecycleOwner) { averages ->
            val df = DecimalFormat("#.#")
            val averageCount = view.findViewById<TextView>(R.id.averageCount)
            val textViewDateRange = view.findViewById<TextView>(R.id.textViewDateRange)

            if (averages.entryCount == 0) {
                averageCount.text = "Based on 0 records"
                textViewDateRange.text = ""
                view.findViewById<TextView>(R.id.avgWeight).text = "--"
                view.findViewById<TextView>(R.id.avgSteps).text = "--"
                view.findViewById<TextView>(R.id.avgWater).text = "--"
                view.findViewById<TextView>(R.id.avgSleep).text = "--"
                view.findViewById<TextView>(R.id.avgCalories).text = "--"
            } else {
                averageCount.text = "Based on ${averages.entryCount} records"
                
                if (averages.startDate != null && averages.endDate != null) {
                    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    textViewDateRange.text = "${dateFormat.format(Date(averages.startDate))} - ${dateFormat.format(Date(averages.endDate))}"
                }

                view.findViewById<TextView>(R.id.avgWeight).text = "${df.format(averages.avgWeight)} kg"
                view.findViewById<TextView>(R.id.avgSteps).text = "${averages.avgSteps} daily"
                view.findViewById<TextView>(R.id.avgWater).text = "${averages.avgWater} ml"
                view.findViewById<TextView>(R.id.avgSleep).text = "${df.format(averages.avgSleep)} hrs"
                view.findViewById<TextView>(R.id.avgCalories).text = "${averages.avgCalories}"
            }
        }

        // Observe today's totals and current goal
        var previousStepsProgress = 0
        var previousWaterProgress = 0
        var previousSleepProgress = 0
        var previousCaloriesProgress = 0

        healthViewModel.todayTotals.observe(viewLifecycleOwner) { totals ->
            val goal = healthViewModel.currentEffectiveGoal.value ?: return@observe
            
            updateProgressUI(view, totals, goal)

            // Goal achievement celebration logic (simplified for fragment)
            val stepsProgress = healthViewModel.calculateProgress(totals.totalSteps, goal.stepsGoal)
            if (stepsProgress >= 100 && previousStepsProgress < 100) {
                 Toast.makeText(context, "🎉 Steps goal achieved!", Toast.LENGTH_SHORT).show()
            }
            previousStepsProgress = stepsProgress
            // ... (other notifications omitted for brevity but logic is same)
        }
        
        // Also observe goal changes
        healthViewModel.currentEffectiveGoal.observe(viewLifecycleOwner) { goal ->
            val totals = healthViewModel.todayTotals.value ?: return@observe
            if (goal != null) {
                updateProgressUI(view, totals, goal)
            }
        }
    }

    private fun updateProgressUI(view: View, totals: com.healthmate.app.data.DailyTotals, goal: com.healthmate.app.data.GoalEntry) {
        val todaySteps = view.findViewById<TextView>(R.id.todaySteps)
        val progressSteps = view.findViewById<ProgressBar>(R.id.progressSteps)
        
        val stepsProgress = healthViewModel.calculateProgress(totals.totalSteps, goal.stepsGoal)
        todaySteps.text = "Today: ${totals.totalSteps} / ${goal.stepsGoal}"
        progressSteps.progress = stepsProgress
        progressSteps.progressTintList = android.content.res.ColorStateList.valueOf(
            getProgressColor(healthViewModel.getProgressColorState(stepsProgress))
        )
        
        // Similar updates for Water, Sleep, Calories...
        val waterProgress = healthViewModel.calculateProgress(totals.totalWater, goal.waterGoal)
        view.findViewById<TextView>(R.id.todayWater).text = "Today: ${totals.totalWater} / ${goal.waterGoal} ml"
        val pWater = view.findViewById<ProgressBar>(R.id.progressWater)
        pWater.progress = waterProgress
        pWater.progressTintList = android.content.res.ColorStateList.valueOf(getProgressColor(healthViewModel.getProgressColorState(waterProgress)))

        val sleepProgress = healthViewModel.calculateProgress(totals.totalSleep, goal.sleepGoal)
        view.findViewById<TextView>(R.id.todaySleep).text = "Today: ${"%.1f".format(totals.totalSleep)} / ${goal.sleepGoal} hrs"
        val pSleep = view.findViewById<ProgressBar>(R.id.progressSleep)
        pSleep.progress = sleepProgress
        pSleep.progressTintList = android.content.res.ColorStateList.valueOf(getProgressColor(healthViewModel.getProgressColorState(sleepProgress)))

        val calProgress = healthViewModel.calculateProgress(totals.totalCalories, goal.caloriesGoal)
        view.findViewById<TextView>(R.id.todayCalories).text = "Today: ${totals.totalCalories} / ${goal.caloriesGoal}"
        val pCal = view.findViewById<ProgressBar>(R.id.progressCalories)
        pCal.progress = calProgress
        pCal.progressTintList = android.content.res.ColorStateList.valueOf(getProgressColor(healthViewModel.getProgressColorState(calProgress)))
    }

    private fun getProgressColor(state: Int): Int {
        return when (state) {
            2 -> requireContext().getColor(android.R.color.holo_green_dark)
            1 -> requireContext().getColor(android.R.color.holo_orange_dark)
            else -> requireContext().getColor(android.R.color.holo_red_dark)
        }
    }

    private fun showAddEditDialog(entry: HealthEntry?) {
        val dialog = AddEditHealthEntryDialog(entry) { date, weight, steps, water, sleep, calories, mood, notes ->
            if (entry == null) {
                val newEntry = HealthEntry(0, date, weight, steps, water, sleep, calories, mood, notes)
                healthViewModel.insert(newEntry)
            } else {
                 val updatedEntry = entry.copy(
                    date = date,
                    weight = weight,
                    steps = steps,
                    waterIntake = water,
                    sleep = sleep,
                    calories = calories,
                    mood = mood,
                    notes = notes
                )
                healthViewModel.update(updatedEntry)
            }
        }
        dialog.show(parentFragmentManager, "AddEditHealthEntryDialog")
    }
    
    override fun onResume() {
        super.onResume()
        healthViewModel.refreshTodayData()
    }
}
