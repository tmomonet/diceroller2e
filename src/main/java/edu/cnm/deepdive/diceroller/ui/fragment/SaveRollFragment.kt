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
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentSaveRollBinding
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SaveRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SaveType
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SaveRollFragment : Fragment() {

    private var _binding: FragmentSaveRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val vm: SaveRollViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSaveRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnFortitude.setOnClickListener { vm.selectSave(SaveType.FORTITUDE) }
        binding.btnReflex.setOnClickListener    { vm.selectSave(SaveType.REFLEX) }
        binding.btnWill.setOnClickListener      { vm.selectSave(SaveType.WILL) }

        // Mode toggle
        binding.modeToggle.setOnCheckedChangeListener { _, checkedId ->
            val mode = if (checkedId == R.id.modeManual) RollMode.MANUAL else RollMode.CHARACTER
            vm.setRollMode(mode)
        }

        // Manual modifier input
        binding.manualModifierInput.doAfterTextChanged { text ->
            vm.setManualModifier(text?.toString()?.toIntOrNull() ?: 0)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c -> if (c != null) buffVm.setCharacterId(c.id) }
                }
                launch {
                    vm.rollMode.collect { mode ->
                        binding.manualPanel.visibility =
                            if (mode == RollMode.MANUAL) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    vm.selectedSave.collect { save ->
                        binding.btnFortitude.isSelected = save == SaveType.FORTITUDE
                        binding.btnReflex.isSelected    = save == SaveType.REFLEX
                        binding.btnWill.isSelected      = save == SaveType.WILL
                    }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.resultTitle.text = state.saveType.label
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
