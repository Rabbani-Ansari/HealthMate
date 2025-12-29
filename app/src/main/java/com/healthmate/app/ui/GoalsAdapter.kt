package com.healthmate.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.healthmate.app.R
import com.healthmate.app.data.GoalEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GoalsAdapter(
    private val onDeleteClick: (GoalEntry) -> Unit,
    private val onItemClick: (GoalEntry) -> Unit
) : ListAdapter<GoalEntry, GoalsAdapter.GoalViewHolder>(GoalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textType: TextView = itemView.findViewById(R.id.textGoalType)
        private val textName: TextView = itemView.findViewById(R.id.textGoalName)
        private val textApplicability: TextView = itemView.findViewById(R.id.textGoalApplicability)
        private val textSummary: TextView = itemView.findViewById(R.id.textGoalSummary)
        private val buttonDelete: View = itemView.findViewById(R.id.buttonDelete)

        fun bind(goal: GoalEntry) {
            textType.text = goal.type
            textName.text = goal.name ?: "Unnamed Goal"
            
            // Format applicability text
            textApplicability.text = when (goal.type) {
                "DAILY" -> "Active every day unless overridden"
                "WEEKLY" -> "Every ${getDayName(goal.dayOfWeek ?: 1)}"
                "CUSTOM" -> "${formatDate(goal.startDate)} - ${formatDate(goal.endDate)}"
                else -> ""
            }
            
            // Format summary
            textSummary.text = "${goal.stepsGoal} steps • ${goal.waterGoal}ml water • ${goal.sleepGoal}h sleep"
            
            buttonDelete.setOnClickListener {
                onDeleteClick(goal)
            }

            itemView.setOnClickListener {
                onItemClick(goal)
            }
            
            // Cannot delete the last active DAILY goal (simple safety check, logic handled in VM)
             if (goal.type == "DAILY" && itemCount == 1) {
                 buttonDelete.visibility = View.GONE 
             } else {
                 buttonDelete.visibility = View.VISIBLE
             }
        }
        
        private fun getDayName(day: Int): String {
            // Calendar constants: 1=Sun, 2=Mon, ...
            return when(day) {
                1 -> "Sunday"
                2 -> "Monday"
                3 -> "Tuesday"
                4 -> "Wednesday"
                5 -> "Thursday"
                6 -> "Friday"
                7 -> "Saturday"
                else -> "Unknown"
            }
        }
        
        private fun formatDate(timestamp: Long?): String {
            if (timestamp == null) return ""
            val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    class GoalDiffCallback : DiffUtil.ItemCallback<GoalEntry>() {
        override fun areItemsTheSame(oldItem: GoalEntry, newItem: GoalEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GoalEntry, newItem: GoalEntry): Boolean {
            return oldItem == newItem
        }
    }
}
