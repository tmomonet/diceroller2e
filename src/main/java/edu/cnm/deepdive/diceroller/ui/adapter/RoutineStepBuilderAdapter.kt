package edu.cnm.deepdive.diceroller.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import edu.cnm.deepdive.diceroller.databinding.ItemRoutineStepBuilderBinding
import edu.cnm.deepdive.diceroller.domain.enums.StepTemplate
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import edu.cnm.deepdive.diceroller.ui.viewmodel.StepDraft

class RoutineStepBuilderAdapter(
    private val onUpdate: (Int, StepDraft) -> Unit,
    private val onRemove: (Int) -> Unit,
    private val onBrowseWeapon: (Int) -> Unit = {},
    private val onAddRune: (Int) -> Unit = {}
) : ListAdapter<StepDraft, RoutineStepBuilderAdapter.ViewHolder>(DiffCallback()) {

    private class DiffCallback : DiffUtil.ItemCallback<StepDraft>() {
        override fun areItemsTheSame(a: StepDraft, b: StepDraft) = a.draftId == b.draftId
        override fun areContentsTheSame(a: StepDraft, b: StepDraft) = a == b
    }

    inner class ViewHolder(private val b: ItemRoutineStepBuilderBinding) : RecyclerView.ViewHolder(b.root) {

        private val templateNames = StepTemplate.entries.map { it.displayName }

        init {
            b.templateDropdown.setAdapter(
                ArrayAdapter(b.root.context, android.R.layout.simple_dropdown_item_1line, templateNames)
            )
            // Commit on focus loss — avoids per-keystroke VM updates that cause async DiffUtil
            // to dispatch notifyItemChanged mid-input and reset the cursor to position 0.
            b.stepLabelInput.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commitLabel() }
            b.stepDamageInput.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commitDamage() }
            b.targetAcInput.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commitAc() }
            b.saveDcInput.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commitDc() }
            b.atkBonusInput.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commitAtkBonus() }

            b.templateDropdown.setOnItemClickListener { _, _, position, _ ->
                val pos = adapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnItemClickListener
                val newTemplate = StepTemplate.entries[position]
                val current = getItem(pos)
                val newLabel = if (current.label.isBlank() || current.label == current.stepTemplate.displayName)
                    newTemplate.displayName else current.label
                onUpdate(pos, current.copy(stepTemplate = newTemplate, label = newLabel))
            }
            b.btnRemoveStep.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) onRemove(pos)
            }
            b.btnBrowseWeapon.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) onBrowseWeapon(pos)
            }
            b.btnAddRune.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) onAddRune(pos)
            }
        }

        fun commitLabel() {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION)
                onUpdate(pos, getItem(pos).copy(label = b.stepLabelInput.text?.toString() ?: ""))
        }

        fun commitDamage() {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION)
                onUpdate(pos, getItem(pos).copy(damageExpression = b.stepDamageInput.text?.toString() ?: ""))
        }

        fun commitAc() {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION)
                onUpdate(pos, getItem(pos).copy(targetAc = b.targetAcInput.text?.toString()?.toIntOrNull()))
        }

        fun commitDc() {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION)
                onUpdate(pos, getItem(pos).copy(saveDc = b.saveDcInput.text?.toString()?.toIntOrNull()))
        }

        fun commitAtkBonus() {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION)
                onUpdate(pos, getItem(pos).copy(attackBonusOverride = b.atkBonusInput.text?.toString()?.toIntOrNull()))
        }

        fun bind(draft: StepDraft) {
            val isAttack = draft.stepTemplate == StepTemplate.ATTACK_DAMAGE
            val displayName = draft.stepTemplate.displayName
            if (b.templateDropdown.text?.toString() != displayName)
                b.templateDropdown.setText(displayName, false)

            b.btnBrowseWeapon.visibility       = if (isAttack) View.VISIBLE else View.GONE
            b.atkBonusInputLayout.visibility   = if (isAttack) View.VISIBLE else View.GONE
            b.runeSectionLayout.visibility     = if (isAttack) View.VISIBLE else View.GONE
            b.stepDamageInputLayout.visibility = if (draft.stepTemplate == StepTemplate.SKILL_CHECK) View.GONE else View.VISIBLE
            b.targetAcInputLayout.visibility   = if (isAttack) View.VISIBLE else View.GONE
            b.saveDcInputLayout.visibility     = if (draft.stepTemplate == StepTemplate.BASIC_SAVE) View.VISIBLE else View.GONE

            if (!b.stepLabelInput.hasFocus() && b.stepLabelInput.text?.toString() != draft.label)
                b.stepLabelInput.setText(draft.label)
            if (!b.stepDamageInput.hasFocus() && b.stepDamageInput.text?.toString() != draft.damageExpression)
                b.stepDamageInput.setText(draft.damageExpression)

            val acText = draft.targetAc?.toString() ?: ""
            if (!b.targetAcInput.hasFocus() && b.targetAcInput.text?.toString() != acText)
                b.targetAcInput.setText(acText)

            val dcText = draft.saveDc?.toString() ?: ""
            if (!b.saveDcInput.hasFocus() && b.saveDcInput.text?.toString() != dcText)
                b.saveDcInput.setText(dcText)

            val bonusText = draft.attackBonusOverride?.toString() ?: ""
            if (!b.atkBonusInput.hasFocus() && b.atkBonusInput.text?.toString() != bonusText)
                b.atkBonusInput.setText(bonusText)

            // Rebuild rune chips
            b.runeChipGroup.removeAllViews()
            draft.selectedRunes.filter { it.hasDamage }.forEach { rune ->
                val chip = Chip(b.root.context).apply {
                    text = rune.displayName
                    isCloseIconVisible = true
                    setOnCloseIconClickListener {
                        val pos = adapterPosition
                        if (pos != RecyclerView.NO_POSITION) {
                            onUpdate(pos, getItem(pos).copy(selectedRunes = getItem(pos).selectedRunes - rune))
                        }
                    }
                }
                b.runeChipGroup.addView(chip)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemRoutineStepBuilderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))
}
