package com.healthmate.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.healthmate.app.R
import com.healthmate.app.data.HealthEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HealthEntryAdapter(
    private val onItemClicked: (HealthEntry) -> Unit,
    private val onDeleteClicked: (HealthEntry) -> Unit
) : ListAdapter<HealthEntry, HealthEntryAdapter.HealthEntryViewHolder>(HealthEntryComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HealthEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_health_entry, parent, false)
        return HealthEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HealthEntryViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)
    }

    inner class HealthEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateView: TextView = itemView.findViewById(R.id.textViewDate)
        private val timeView: TextView = itemView.findViewById(R.id.textViewTime)
        private val weightView: TextView = itemView.findViewById(R.id.textViewWeight)
        private val stepsView: TextView = itemView.findViewById(R.id.textViewSteps)
        private val waterView: TextView = itemView.findViewById(R.id.textViewWater)
        private val sleepView: TextView = itemView.findViewById(R.id.textViewSleep)
        private val caloriesView: TextView = itemView.findViewById(R.id.textViewCalories)
        private val moodView: TextView = itemView.findViewById(R.id.textViewMood)
        private val notesView: TextView = itemView.findViewById(R.id.textViewNotes)
        private val notesContainer: LinearLayout = itemView.findViewById(R.id.notesContainer)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.buttonDelete)

        fun bind(entry: HealthEntry) {
            val dateCal = java.util.Calendar.getInstance()
            dateCal.timeInMillis = entry.date
            
            val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            
            dateView.text = dateFormat.format(Date(entry.date))
            timeView.text = timeFormat.format(Date(entry.date))
            
            weightView.text = "${entry.weight} kg"
            stepsView.text = String.format("%,d", entry.steps)
            waterView.text = "${entry.waterIntake} ml"
            sleepView.text = "${entry.sleep} hrs"
            caloriesView.text = String.format("%,d", entry.calories)
            moodView.text = entry.mood

            if (!entry.notes.isNullOrEmpty()) {
                notesContainer.visibility = View.VISIBLE
                notesView.text = entry.notes
            } else {
                notesContainer.visibility = View.GONE
            }

            itemView.setOnClickListener { onItemClicked(entry) }
            deleteButton.setOnClickListener { onDeleteClicked(entry) }
        }
    }

    class HealthEntryComparator : DiffUtil.ItemCallback<HealthEntry>() {
        override fun areItemsTheSame(oldItem: HealthEntry, newItem: HealthEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: HealthEntry, newItem: HealthEntry): Boolean {
            return oldItem == newItem
        }
    }
}
