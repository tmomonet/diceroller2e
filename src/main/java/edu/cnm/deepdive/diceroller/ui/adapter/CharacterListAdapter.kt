package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemCharacterBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity

class CharacterListAdapter(
    private val onSelect: (CharacterEntity) -> Unit,
    private val onEdit: (CharacterEntity) -> Unit,
    private val onDelete: (CharacterEntity) -> Unit
) : ListAdapter<CharacterEntity, CharacterListAdapter.ViewHolder>(DiffCallback) {

    var activeCharacterId: Long = 0L
        set(value) { field = value; notifyDataSetChanged() }

    inner class ViewHolder(private val b: ItemCharacterBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(character: CharacterEntity) {
            b.charName.text = character.name
            b.charSubtitle.text = "${character.className} · Level ${character.level}"
            b.root.isActivated = character.id == activeCharacterId
            b.root.setOnClickListener { onSelect(character) }
            b.btnCharMenu.setOnClickListener { anchor ->
                val popup = PopupMenu(anchor.context, anchor)
                popup.menu.add(0, 0, 0, "Open")
                popup.menu.add(0, 1, 1, "Delete")
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        0 -> onEdit(character)
                        1 -> onDelete(character)
                    }
                    true
                }
                popup.show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCharacterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object DiffCallback : DiffUtil.ItemCallback<CharacterEntity>() {
        override fun areItemsTheSame(a: CharacterEntity, b: CharacterEntity) = a.id == b.id
        override fun areContentsTheSame(a: CharacterEntity, b: CharacterEntity) = a == b
    }
}
