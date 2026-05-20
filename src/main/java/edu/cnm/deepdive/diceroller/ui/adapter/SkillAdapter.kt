package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.domain.model.SkillEntry

class SkillAdapter(
    private val onClick: (SkillEntry) -> Unit,
    private val onLongClick: ((SkillEntry) -> Unit)? = null
) : ListAdapter<SkillEntry, SkillAdapter.ViewHolder>(DiffCallback) {

    private var selectedPosition = RecyclerView.NO_ID.toInt()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val nameText: TextView = view.findViewById(R.id.skillName)
        private val rankText: TextView = view.findViewById(R.id.skillRank)

        fun bind(entry: SkillEntry, selected: Boolean, position: Int) {
            nameText.text = entry.displayName
            rankText.text = entry.rank.label
            itemView.isSelected = selected
            itemView.setOnClickListener {
                val prev = selectedPosition
                selectedPosition = position
                notifyItemChanged(prev)
                notifyItemChanged(selectedPosition)
                onClick(entry)
            }
            itemView.setOnLongClickListener {
                onLongClick?.invoke(entry)
                onLongClick != null
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_skill, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition, position)
    }

    companion object DiffCallback : DiffUtil.ItemCallback<SkillEntry>() {
        override fun areItemsTheSame(a: SkillEntry, b: SkillEntry) = a.displayName == b.displayName
        override fun areContentsTheSame(a: SkillEntry, b: SkillEntry) = a == b
    }
}
