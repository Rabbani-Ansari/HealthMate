package com.healthmate.app.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry
import com.healthmate.app.viewmodel.HealthViewModel

import com.google.android.material.chip.Chip
import com.healthmate.app.viewmodel.FilterPeriod

class JournalFragment : Fragment(R.layout.fragment_journal) {

    private val healthViewModel: HealthViewModel by activityViewModels()
    private lateinit var adapter: HealthEntryAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView(view)
        setupFilters(view)
        observeData(view)
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        adapter = HealthEntryAdapter(
            onItemClicked = { entry -> showAddEditDialog(entry) },
            onDeleteClicked = { entry -> showDeleteConfirmation(entry) }
        )
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)
    }
    
    private fun setupFilters(view: View) {
        view.findViewById<Chip>(R.id.chipAllTime).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.ALL_TIME) }
        view.findViewById<Chip>(R.id.chipLast7Days).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.LAST_7_DAYS) }
        view.findViewById<Chip>(R.id.chipLast30Days).setOnClickListener { healthViewModel.setFilterPeriod(FilterPeriod.LAST_30_DAYS) }
        
        // FAB setup
        view.findViewById<View>(R.id.fabAdd).setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun observeData(view: View) {
        val textViewEmpty = view.findViewById<TextView>(R.id.textViewEmpty)
        val recordCount = view.findViewById<TextView>(R.id.recordCount)

        // Observe filtered entries instead of all entries
        android.util.Log.d("JournalFragment", "Observing filteredEntries")
        healthViewModel.filteredEntries.observe(viewLifecycleOwner) { entries ->
            android.util.Log.d("JournalFragment", "Received entries: ${entries?.size}")
            entries?.let {
                adapter.submitList(it)

                if (it.isEmpty()) {
                    android.util.Log.d("JournalFragment", "List is empty, showing empty view")
                    textViewEmpty.visibility = View.VISIBLE
                    recordCount.text = "0 records"
                } else {
                    android.util.Log.d("JournalFragment", "List has items, hiding empty view")
                    textViewEmpty.visibility = View.GONE
                    recordCount.text = "${it.size} records"
                } // ... rest of logic
            }
        }
    }

    private fun showAddEditDialog(entry: HealthEntry?) {
        val dialog = AddEditHealthEntryDialog(entry) { date, weight, steps, water, sleep, calories, mood, notes ->
            if (entry == null) {
                // Should technically be handled, but Journal allows editing mostly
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

    private fun showDeleteConfirmation(entry: HealthEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this entry?")
            .setPositiveButton("Delete") { _, _ ->
                healthViewModel.delete(entry)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
