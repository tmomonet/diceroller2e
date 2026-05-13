package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.diceroller.databinding.ItemRoutineStepBuilderBinding
import edu.cnm.deepdive.diceroller.ui.viewmodel.StepDraft

class RoutineStepBuilderAdapter(
    private val onUpdate: (Int, StepDraft) -> Unit,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<RoutineStepBuilderAdapter.ViewHolder>() {

    private val items = mutableListOf<StepDraft>()

    fun submitList(list: List<StepDraft>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val b: ItemRoutineStepBuilderBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(index: Int, draft: StepDraft) {
            b.stepLabelInput.setText(draft.label)
            b.stepDamageInput.setText(draft.damageExpression)

            b.stepLabelInput.doAfterTextChanged { t ->
                onUpdate(index, draft.copy(label = t?.toString() ?: ""))
            }
            b.stepDamageInput.doAfterTextChanged { t ->
                onUpdate(index, draft.copy(damageExpression = t?.toString() ?: ""))
            }
            b.btnRemoveStep.setOnClickListener { onRemove(index) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemRoutineStepBuilderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(position, items[position])
    override fun getItemCount() = items.size
}
