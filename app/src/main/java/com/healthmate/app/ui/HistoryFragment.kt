package com.healthmate.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.healthmate.app.R
import com.healthmate.app.viewmodel.HealthViewModel

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private val healthViewModel: HealthViewModel by activityViewModels()
    private lateinit var adapter: GoalsAdapter // Reusing GoalsAdapter for now, or create dedicated one

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView(view)
        setupViews(view)
        observeData(view)
    }
    
    private fun setupViews(view: View) {
        view.findViewById<ImageButton>(R.id.buttonSettings).setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerGoalHistory)
        
        // Reusing GoalsAdapter logic for now. 
        // In a real history we might want read-only, but ability to delete history is fine too.
        adapter = GoalsAdapter(
            onDeleteClick = { goal ->
                // Delete support
                healthViewModel.deleteGoal(goal)
            },
            onItemClick = { goal ->
                // Maybe open details or edit? For now, we can link to SettingsActivity for editing
                 val intent = Intent(requireContext(), SettingsActivity::class.java)
                 intent.putExtra("EDIT_GOAL_ID", goal.id)
                 startActivity(intent)
            }
        )
        
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)
    }

    private fun observeData(view: View) {
        val textEmpty = view.findViewById<TextView>(R.id.textEmpty)
        
        healthViewModel.allGoalsHistory.observe(viewLifecycleOwner) { goals ->
            adapter.submitList(goals)
            
            if (goals.isEmpty()) {
                textEmpty.visibility = View.VISIBLE
            } else {
                textEmpty.visibility = View.GONE
            }
        }
    }
}
