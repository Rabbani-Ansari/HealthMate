package com.healthmate.app.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry
import com.healthmate.app.viewmodel.HealthViewModel

import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.healthmate.app.viewmodel.FilterPeriod

class JournalFragment : Fragment(R.layout.fragment_journal) {

    private val healthViewModel: HealthViewModel by activityViewModels()
    private lateinit var adapter: HealthEntryAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Handle window insets for FAB positioning
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val fab = view.findViewById<FloatingActionButton>(R.id.fabAdd)

            // Position FAB above bottom nav (56dp) + system bars + 16dp margin
            val bottomMargin = 56.dpToPx() + systemBars.bottom + 16.dpToPx()
            (fab.layoutParams as ConstraintLayout.LayoutParams).bottomMargin = bottomMargin
            fab.requestLayout()

            insets
        }

        setupRecyclerView(view)
        setupFilters(view)
        observeData(view)
    }

    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()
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
        val bundle = android.os.Bundle().apply {
            putParcelable("healthEntry", entry)
        }
        findNavController().navigate(R.id.dialog_add_edit_health_entry, bundle)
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
