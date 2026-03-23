package com.example.projectmedisafe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class Medication(
    val id: String,
    val name: String,
    val time: String,
    val strength: String? = "",
    val unit: String? = "",
    val notes: String? = ""
)

class MedicationAdapter(
    private var medications: List<Medication>,
    private val onEditClick: (Medication) -> Unit,
    private val onDeleteClick: (Medication) -> Unit
) : RecyclerView.Adapter<MedicationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameText: TextView = view.findViewById(R.id.medNameText)
        val infoText: TextView = view.findViewById(R.id.medInfoText)
        val timeText: TextView = view.findViewById(R.id.medTimeText)
        val notesText: TextView = view.findViewById(R.id.medNotesText)
        val editButton: View = view.findViewById(R.id.editButton)
        val deleteButton: View = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medication, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val med = medications[position]
        holder.nameText.text = med.name ?: ""
        
        if (!med.strength.isNullOrEmpty()) {
            holder.infoText.text = "${med.strength} ${med.unit ?: ""}"
            holder.infoText.visibility = View.VISIBLE
        } else {
            holder.infoText.visibility = View.GONE
        }
        
        holder.timeText.text = "เวลา: ${med.time ?: ""}"
        
        if (!med.notes.isNullOrEmpty()) {
            holder.notesText.text = "หมายเหตุ: ${med.notes}"
            holder.notesText.visibility = View.VISIBLE
        } else {
            holder.notesText.visibility = View.GONE
        }

        holder.editButton.setOnClickListener { onEditClick(med) }
        holder.deleteButton.setOnClickListener { onDeleteClick(med) }
    }

    override fun getItemCount() = medications.size

    fun updateData(newData: List<Medication>) {
        this.medications = newData
        notifyDataSetChanged()
    }
}
