package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentAttackRollBinding
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import edu.cnm.deepdive.diceroller.ui.sheet.WeaponBuilderSheet
import edu.cnm.deepdive.diceroller.ui.viewmodel.AttackRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AttackRollFragment : Fragment() {

    private var _binding: FragmentAttackRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val historyVm: RollHistoryViewModel by activityViewModels()
    private val vm: AttackRollViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAttackRollBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.modeToggle.setOnCheckedChangeListener { _, checkedId ->
            val mode = if (checkedId == R.id.modeManual) RollMode.MANUAL else RollMode.CHARACTER
            vm.setRollMode(mode)
        }

        binding.manualBonusInput.doAfterTextChanged { text ->
            vm.setManualBonus(text?.toString()?.toIntOrNull() ?: 0)
        }
        binding.manualDamageInput.doAfterTextChanged { text ->
            vm.setManualDamageExpr(text?.toString() ?: "")
        }

        binding.btnNextStrike.setOnClickListener { vm.incrementStrike() }
        binding.btnResetStrike.setOnClickListener { vm.resetStrikeCount() }

        PropertyRune.entries.filter { it.hasDamage }.forEach { rune ->
            val chip = Chip(requireContext(), null, com.google.android.material.R.style.Widget_MaterialComponents_Chip_Filter).apply {
                text = rune.displayName
                isCheckable = true
                isChecked = false
                setOnCheckedChangeListener { _, checked -> vm.toggleExtraRune(rune, checked) }
            }
            binding.runeChipGroup.addView(chip)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c ->
                        if (c != null) buffVm.setCharacterId(c.id)
                    }
                }
                launch {
                    characterVm.weapons.collect { weapons ->
                        if (weapons.isEmpty()) {
                            binding.rollButton.isEnabled = vm.rollMode.value == RollMode.MANUAL
                        } else {
                            binding.rollButton.isEnabled = true
                            val names = weapons.map { it.displayName }
                            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            binding.weaponSpinner.adapter = adapter
                            binding.weaponSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                    if (pos < weapons.size) vm.selectWeapon(weapons[pos])
                                }
                                override fun onNothingSelected(parent: AdapterView<*>) {}
                            }
                            // Only auto-select on first load; preserve selection on tab-switch re-emissions
                            if (vm.selectedWeapon.value == null || vm.selectedWeapon.value !in weapons) {
                                vm.selectWeapon(weapons[0])
                            }
                        }
                    }
                }
                launch {
                    vm.rollMode.collect { mode ->
                        val isManual = mode == RollMode.MANUAL
                        binding.characterPanel.visibility = if (isManual) View.GONE else View.VISIBLE
                        binding.manualPanel.visibility = if (isManual) View.VISIBLE else View.GONE
                        if (!isManual && characterVm.weapons.value.isEmpty()) {
                            binding.rollButton.isEnabled = false
                        }
                    }
                }
                launch {
                    vm.strikeCount.collect { count ->
                        val weapon = vm.selectedWeapon.value
                        val isAgile = weapon?.isAgile ?: false
                        val penalty = when (count) {
                            1 -> if (isAgile) -4 else -5
                            2 -> if (isAgile) -8 else -10
                            else -> 0
                        }
                        val penaltyStr = if (penalty == 0) "+0" else penalty.toString()
                        binding.strikeCountText.text = "Strike ${count + 1} ($penaltyStr)"
                    }
                }
                launch {
                    vm.error.collect { msg ->
                        if (msg != null) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
                launch {
                    vm.result.collect { state ->
                        if (state == null) { binding.resultCard.visibility = View.GONE; return@collect }
                        binding.resultCard.visibility = View.VISIBLE
                        binding.rollTotal.text = "Roll: ${state.rollTotal}"
                        val modStr = if (state.totalModifier >= 0) "+${state.totalModifier}" else "${state.totalModifier}"
                        binding.rollDetail.text = "d20: ${state.dieface}  ${modStr}"
                        when {
                            state.isNat20 -> binding.natBanner.text = "NAT 20!"
                            state.isNat1  -> binding.natBanner.text = "NAT 1"
                            else          -> binding.natBanner.text = ""
                        }

                        val r = state.rollTotal
                        binding.critRow.text    = "AC ≤ ${AcBandClassifier.critSuccessMaxAc(r)}   │  CRIT  │  ${state.critDamage} dmg"
                        binding.hitRow.text     = "AC ${r - 9}–${r}   │  HIT   │  ${state.regularDamage} dmg  [${state.damageBreakdown}]"
                        binding.missRow.text    = "AC ${r + 1}–${r + 10}   │  MISS  │  —"
                        binding.critMissRow.text = "AC ≥ ${AcBandClassifier.critFailureMinAc(r)}   │  C.MISS │  —"

                        if (state.critBreakdown.isNotBlank()) {
                            binding.critBreakdown.text = state.critBreakdown
                            binding.critBreakdown.visibility = View.VISIBLE
                        } else {
                            binding.critBreakdown.visibility = View.GONE
                        }
                    }
                }
            }
        }

        binding.rollButton.setOnClickListener {
            if (vm.rollMode.value == RollMode.MANUAL) {
                vm.rollManual()
            } else {
                vm.roll(buffVm.buffs.value.filter { it.active }, historyVm)
            }
        }

        childFragmentManager.setFragmentResultListener(WeaponBuilderSheet.REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val characterId = characterVm.character.value?.id
            if (characterId == null) {
                Snackbar.make(binding.root, "Load a character first to save a weapon", Snackbar.LENGTH_SHORT).show()
                return@setFragmentResultListener
            }
            characterVm.addWeapon(WeaponBuilderSheet.weaponEntityFromBundle(bundle, characterId))
        }

        binding.fabAddWeapon.setOnClickListener { WeaponBuilderSheet.show(childFragmentManager) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
