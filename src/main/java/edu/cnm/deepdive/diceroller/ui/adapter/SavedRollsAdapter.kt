package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemSavedRollBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity

class SavedRollsAdapter(
    private val onRoll: (SavedRollEntity) -> Unit,
    private val onDelete: (SavedRollEntity) -> Unit
) : ListAdapter<SavedRollEntity, SavedRollsAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemSavedRollBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(roll: SavedRollEntity) {
            b.savedRollName.text = roll.name
            b.savedRollExpr.text = roll.expression
            b.btnRollSaved.setOnClickListener { onRoll(roll) }
            b.root.setOnLongClickListener { onDelete(roll); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemSavedRollBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SavedRollEntity>() {
            override fun areItemsTheSame(a: SavedRollEntity, b: SavedRollEntity) = a.id == b.id
            override fun areContentsTheSame(a: SavedRollEntity, b: SavedRollEntity) = a == b
        }
    }
}
