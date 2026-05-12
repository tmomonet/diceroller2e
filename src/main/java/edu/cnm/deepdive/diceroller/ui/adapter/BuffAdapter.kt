package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity

class BuffAdapter(
    private val onToggle: (BuffEntity) -> Unit,
    private val onDelete: (BuffEntity) -> Unit
) : ListAdapter<BuffEntity, BuffAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val nameText: TextView = view.findViewById(R.id.buffName)
        private val valueText: TextView = view.findViewById(R.id.buffValue)
        private val scopeText: TextView = view.findViewById(R.id.buffScope)

        fun bind(buff: BuffEntity) {
            nameText.text = buff.name
            val sign = if (buff.value >= 0) "+" else ""
            valueText.text = "$sign${buff.value} ${buff.bonusType.name.lowercase()}"
            scopeText.text = buff.appliesTo.name.replace('_', ' ').lowercase()
            itemView.alpha = if (buff.active) 1f else 0.4f
            itemView.setOnClickListener { onToggle(buff) }
            itemView.setOnLongClickListener { onDelete(buff); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_buff, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object DiffCallback : DiffUtil.ItemCallback<BuffEntity>() {
        override fun areItemsTheSame(a: BuffEntity, b: BuffEntity) = a.id == b.id
        override fun areContentsTheSame(a: BuffEntity, b: BuffEntity) = a == b
    }
}
