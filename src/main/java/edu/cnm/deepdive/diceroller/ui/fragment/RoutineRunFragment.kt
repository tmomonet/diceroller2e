package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentRoutineRunBinding
import edu.cnm.deepdive.diceroller.databinding.ItemStepResultBinding
import edu.cnm.deepdive.diceroller.domain.engine.AcBand
import edu.cnm.deepdive.diceroller.domain.enums.StepTemplate
import edu.cnm.deepdive.diceroller.ui.viewmodel.RoutineRunViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.StepResult
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoutineRunFragment : Fragment() {

    private var _binding: FragmentRoutineRunBinding? = null
    private val binding get() = _binding!!
    private val vm: RoutineRunViewModel by viewModels()
    private var routineId: Long = 0L

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutineRunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        routineId = arguments?.getLong("routineId") ?: 0L

        binding.mapToggleGroup.addOnButtonCheckedListener { group, _, _ ->
            vm.setStartingStrike(when (group.checkedButtonId) {
                R.id.btn2ndAttack -> 1
                R.id.btn3rdAttack -> 2
                else -> 0
            })
        }

        val adapter = StepResultAdapter()
        binding.stepResultsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.stepResultsRecycler.adapter = adapter
        binding.btnReRunRoutine.setOnClickListener { vm.runRoutine(routineId) }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { vm.loading.collect { loading ->
                    binding.runProgress.visibility = if (loading) View.VISIBLE else View.GONE
                }}
                launch { vm.stepResults.collect { results -> adapter.submitList(results) } }
                launch { vm.combinedDamage.collect { total -> binding.combinedDamageText.text = "$total" } }
            }
        }

        vm.runRoutine(routineId)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    private inner class StepResultAdapter :
        ListAdapter<StepResult, StepResultAdapter.VH>(DIFF) {

        inner class VH(private val b: ItemStepResultBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(result: StepResult) {
                b.stepResultLabel.text = result.label
                when (result.template) {
                    StepTemplate.ATTACK_DAMAGE -> bindAttackDamage(result)
                    StepTemplate.SKILL_CHECK   -> bindSkillCheck(result)
                    StepTemplate.BASIC_SAVE    -> bindBasicSave(result)
                }
            }

            private fun natTag(r: StepResult) = when {
                r.isNat20 -> "  ★ NAT 20"
                r.isNat1  -> "  ☆ NAT 1"
                else      -> ""
            }

            private fun AcBand.label() = when (this) {
                AcBand.CRIT_SUCCESS -> "CRIT HIT"
                AcBand.SUCCESS      -> "HIT"
                AcBand.FAILURE      -> "MISS"
                AcBand.CRIT_FAILURE -> "CRIT MISS"
            }

            private fun AcBand.damage(base: Int, half: Int, crit: Int) = when (this) {
                AcBand.CRIT_SUCCESS -> crit
                AcBand.SUCCESS      -> base
                AcBand.FAILURE,
                AcBand.CRIT_FAILURE -> 0
            }

            private fun bindAttackDamage(r: StepResult) {
                // Attack line
                val acTag = if (r.targetAc != null) "  vs AC ${r.targetAc}" else ""
                b.stepResultAttack.text = "Attack: ${r.attackTotal}  (d20: ${r.dieface})${natTag(r)}$acTag"
                b.stepResultAttack.visibility = View.VISIBLE

                b.stepResultBands.text = if (r.determinedBand != null) {
                    // AC known — show determined outcome then all bands for reference
                    val dmg = r.determinedBand.damage(r.baseDamage, r.halfDamage, r.critDamage)
                    buildString {
                        appendLine("→ ${r.determinedBand.label()}  $dmg dmg")
                        appendLine()
                        appendLine("[${r.damageBreakdown}]")
                        appendLine()
                        appendLine("CRIT HIT  ${r.critDamage}")
                        appendLine("HIT       ${r.baseDamage}")
                        append(    "MISS       0")
                    }
                } else {
                    // AC unknown — show all bands
                    buildString {
                        appendLine("[${r.damageBreakdown}]")
                        appendLine()
                        appendLine("CRIT HIT  ${r.critDamage}")
                        appendLine("HIT       ${r.baseDamage}")
                        append(    "MISS       0")
                    }
                }
                b.stepResultBands.visibility = View.VISIBLE
            }

            private fun bindSkillCheck(r: StepResult) {
                b.stepResultAttack.text = "Roll: ${r.attackTotal}  (d20: ${r.dieface})${natTag(r)}"
                b.stepResultAttack.visibility = View.VISIBLE
                b.stepResultBands.visibility = View.GONE
            }

            private fun bindBasicSave(r: StepResult) {
                b.stepResultAttack.text = "Damage: ${r.baseDamage}  [${r.damageBreakdown}]"
                b.stepResultAttack.visibility = View.VISIBLE

                b.stepResultBands.text = if (r.saveDc != null) {
                    val dc = r.saveDc
                    buildString {
                        appendLine("Crit Fail  (≤ ${dc - 10})  ${r.critDamage}")
                        appendLine("Fail       (≤ ${dc - 1})   ${r.baseDamage}")
                        appendLine("Success    (≤ ${dc + 9})    ${r.halfDamage}")
                        append(    "Crit Succ  (≥ ${dc + 10})    0")
                    }
                } else {
                    buildString {
                        appendLine("Crit Fail   ${r.critDamage}")
                        appendLine("Fail        ${r.baseDamage}")
                        appendLine("Success     ${r.halfDamage}")
                        append(    "Crit Succ    0")
                    }
                }
                b.stepResultBands.visibility = View.VISIBLE
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
            ItemStepResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<StepResult>() {
            override fun areItemsTheSame(a: StepResult, b: StepResult) = a.label == b.label
            override fun areContentsTheSame(a: StepResult, b: StepResult) = a == b
        }
    }
}
