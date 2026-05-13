package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentSkillRollBinding
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.ui.adapter.SkillAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SkillRollViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SkillRollFragment : Fragment() {

    private var _binding: FragmentSkillRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val vm: SkillRollViewModel by viewModels()

    private val adapter = SkillAdapter { vm.selectSkill(it) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSkillRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.skillList.layoutManager = LinearLayoutManager(requireContext())
        binding.skillList.adapter = adapter

        // Mode toggle
        binding.modeToggle.setOnCheckedChangeListener { _, checkedId ->
            val mode = if (checkedId == R.id.modeManual) RollMode.MANUAL else RollMode.CHARACTER
            vm.setRollMode(mode)
        }

        // Manual inputs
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
                    }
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
                vm.rollManual()
            } else {
                vm.roll(characterVm.character.value, buffVm.buffs.value.filter { it.active })
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
