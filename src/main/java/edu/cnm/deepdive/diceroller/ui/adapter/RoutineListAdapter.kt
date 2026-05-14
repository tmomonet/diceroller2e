package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemRoutineListBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity

class RoutineListAdapter(
    private val onRun: (RoutineEntity) -> Unit,
    private val onEdit: (RoutineEntity) -> Unit,
    private val onDelete: (RoutineEntity) -> Unit
) : ListAdapter<RoutineEntity, RoutineListAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemRoutineListBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(routine: RoutineEntity) {
            b.routineName.text = routine.name
            if (!routine.description.isNullOrBlank()) {
                b.routineDesc.text = routine.description
                b.routineDesc.visibility = View.VISIBLE
            } else {
                b.routineDesc.visibility = View.GONE
            }
            b.btnRunRoutine.setOnClickListener { onRun(routine) }
            b.btnEditRoutine.setOnClickListener { onEdit(routine) }
            b.btnDeleteRoutine.setOnClickListener { onDelete(routine) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemRoutineListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RoutineEntity>() {
            override fun areItemsTheSame(a: RoutineEntity, b: RoutineEntity) = a.id == b.id
            override fun areContentsTheSame(a: RoutineEntity, b: RoutineEntity) = a == b
        }
    }
}
