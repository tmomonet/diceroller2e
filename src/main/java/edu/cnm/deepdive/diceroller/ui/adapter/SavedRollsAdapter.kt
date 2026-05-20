package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemSavedRollBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity

class SavedRollsAdapter(
    private val onRoll: (SavedRollEntity) -> Unit,
    private val onEdit: (SavedRollEntity) -> Unit,
    private val onDelete: (SavedRollEntity) -> Unit
) : ListAdapter<SavedRollEntity, SavedRollsAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemSavedRollBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(roll: SavedRollEntity) {
            b.savedRollName.text = roll.name
            b.savedRollExpr.text = roll.expression
            b.btnRollSaved.setOnClickListener { onRoll(roll) }
            b.btnSavedRollMenu.setOnClickListener { anchor ->
                val popup = PopupMenu(anchor.context, anchor)
                popup.menu.add(0, 0, 0, "Edit")
                popup.menu.add(0, 1, 1, "Delete")
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        0 -> onEdit(roll)
                        1 -> onDelete(roll)
                    }
                    true
                }
                popup.show()
            }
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
