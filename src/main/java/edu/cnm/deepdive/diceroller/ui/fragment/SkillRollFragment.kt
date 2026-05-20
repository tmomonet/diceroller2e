package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentSkillRollBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.domain.model.SkillEntry
import edu.cnm.deepdive.diceroller.ui.adapter.SkillAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SkillRollViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject

@AndroidEntryPoint
class SkillRollFragment : Fragment() {

    private var _binding: FragmentSkillRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val historyVm: RollHistoryViewModel by activityViewModels()
    private val vm: SkillRollViewModel by viewModels()

    private val adapter = SkillAdapter(
        onClick = { vm.selectSkill(it) },
        onLongClick = { showEditSkillDialog(it) }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSkillRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.skillList.layoutManager = LinearLayoutManager(requireContext())
        binding.skillList.adapter = adapter

        binding.modeToggle.setOnCheckedChangeListener { _, checkedId ->
            val mode = if (checkedId == R.id.modeManual) RollMode.MANUAL else RollMode.CHARACTER
            vm.setRollMode(mode)
        }

        binding.manualModifierInput.doAfterTextChanged { text ->
            vm.setManualModifier(text?.toString()?.toIntOrNull() ?: 0)
        }
        binding.manualLabelInput.doAfterTextChanged { text ->
            vm.setManualLabel(text?.toString() ?: "")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c ->
                        if (c != null) {
                            buffVm.setCharacterId(c.id)
                            adapter.submitList(vm.buildSkillList(c))
                        }
                    }
                }
                launch {
                    vm.rollMode.collect { mode ->
                        val isManual = mode == RollMode.MANUAL
                        binding.skillList.visibility = if (isManual) View.GONE else View.VISIBLE
                        binding.manualPanel.visibility = if (isManual) View.VISIBLE else View.GONE
                        if (isManual) binding.buffScrollView.visibility = View.GONE
                        else refreshBuffChips(buffVm.buffs.value)
                    }
                }
                launch {
                    buffVm.buffs.collect { buffs -> refreshBuffChips(buffs) }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.resultTitle.text = state.skill.displayName
                        binding.resultTotal.text = "Total: ${state.rollTotal}"
                        binding.resultDetail.text = "d20: ${state.dieface}  +${state.modifier} mod"
                    }
                }
            }
        }

        binding.rollButton.setOnClickListener {
            if (vm.rollMode.value == RollMode.MANUAL) {
                vm.rollManual(historyVm)
            } else {
                vm.roll(characterVm.character.value, buffVm.buffs.value.filter { it.active }, historyVm)
            }
        }
    }

    private fun refreshBuffChips(buffs: List<BuffEntity>) {
        if (vm.rollMode.value == RollMode.MANUAL) return
        binding.activeBuffsGroup.removeAllViews()
        if (buffs.isEmpty()) {
            binding.buffScrollView.visibility = View.GONE
            return
        }
        binding.buffScrollView.visibility = View.VISIBLE
        buffs.forEach { buff ->
            val chip = Chip(requireContext()).apply {
                val sign = if (buff.value >= 0) "+" else ""
                text = "${buff.name} $sign${buff.value}"
                isCheckable = true
                isChecked = buff.active
                setOnClickListener { buffVm.toggleActive(buff) }
            }
            binding.activeBuffsGroup.addView(chip)
        }
    }

    private fun showEditSkillDialog(skill: SkillEntry) {
        val character = characterVm.character.value ?: return
        val currentTotal = vm.parseSkillTotals(character.modsJson)[skill.displayName]

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
        }
        container.addView(TextView(requireContext()).apply {
            text = "Override total modifier for ${skill.displayName}:"
            setPadding(0, 0, 0, 8)
        })
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            hint = getString(R.string.skill_total_hint)
            setText(currentTotal?.toString() ?: "")
            container.addView(this)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(skill.displayName)
            .setView(container)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val newTotal = input.text?.toString()?.toIntOrNull()
                val updatedJson = mergeSkillTotal(character.modsJson, skill.displayName, newTotal)
                characterVm.updateCharacter(character.copy(modsJson = updatedJson))
            }
            .setNeutralButton("Clear override") { _, _ ->
                val updatedJson = mergeSkillTotal(character.modsJson, skill.displayName, null)
                characterVm.updateCharacter(character.copy(modsJson = updatedJson))
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun mergeSkillTotal(json: String, skillName: String, total: Int?): String {
        val obj = try { JSONObject(json) } catch (_: Exception) { JSONObject() }
        val entry = obj.optJSONObject(skillName) ?: JSONObject()
        if (total != null) entry.put("Skill Total", total) else entry.remove("Skill Total")
        obj.put(skillName, entry)
        return obj.toString()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
