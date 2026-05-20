package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemRollHistoryBinding
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class RollHistoryAdapter : ListAdapter<RollHistoryEntry, RollHistoryAdapter.ViewHolder>(DIFF) {

    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())

    inner class ViewHolder(private val b: ItemRollHistoryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(entry: RollHistoryEntry) {
            b.historyLabel.text = "${timeFmt.format(entry.timestamp)} · ${entry.label}"
            b.historyTotal.text = entry.total.toString()
            if (entry.damage != null) {
                b.historyDamage.text = "dmg ${entry.damage}"
                b.historyDamage.visibility = android.view.View.VISIBLE
            } else {
                b.historyDamage.visibility = android.view.View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemRollHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RollHistoryEntry>() {
            override fun areItemsTheSame(a: RollHistoryEntry, b: RollHistoryEntry) =
                a.timestamp == b.timestamp
            override fun areContentsTheSame(a: RollHistoryEntry, b: RollHistoryEntry) = a == b
        }
    }
}
