package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.DialogEditWeaponBinding
import edu.cnm.deepdive.diceroller.databinding.FragmentAttackRollBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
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
                        binding.btnManageWeapons.isEnabled = weapons.isNotEmpty()
                        if (weapons.isEmpty()) {
                            binding.rollButton.isEnabled = false
                        } else {
                            binding.rollButton.isEnabled = true
                            val names = weapons.map { it.displayName }
                            val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

                            // Determine selection before touching the spinner
                            val currentWeapon = vm.selectedWeapon.value
                            val targetPos = if (currentWeapon != null && currentWeapon in weapons) {
                                weapons.indexOf(currentWeapon)
                            } else {
                                vm.selectWeapon(weapons[0])
                                0
                            }

                            // Null listener first so the spurious onItemSelected(0) that Spinner
                            // fires on setAdapter doesn't reset the selection.
                            binding.weaponSpinner.onItemSelectedListener = null
                            binding.weaponSpinner.adapter = spinnerAdapter
                            binding.weaponSpinner.setSelection(targetPos, false)
                            // Re-attach after the layout passes triggered above have settled.
                            binding.weaponSpinner.post {
                                if (view == null) return@post
                                binding.weaponSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                                        if (pos < weapons.size) vm.selectWeapon(weapons[pos])
                                    }
                                    override fun onNothingSelected(parent: AdapterView<*>) {}
                                }
                            }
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
                        when {
                            state.isNat20 -> {
                                binding.critRow.text     = "AC ≤ $r   │  CRIT  │  ${state.critDamage} dmg"
                                binding.hitRow.text      = "AC ${r+1}–${r+10}   │  HIT   │  ${state.regularDamage} dmg  [${state.damageBreakdown}]"
                                binding.missRow.text     = "AC ≥ ${r+11}   │  MISS  │  —"
                                binding.critMissRow.text = "—   │  C.MISS │  impossible on nat 20"
                            }
                            state.isNat1 -> {
                                binding.critRow.text     = "—   │  CRIT  │  impossible on nat 1"
                                binding.hitRow.text      = "AC ≤ ${r-10}   │  HIT   │  ${state.regularDamage} dmg  [${state.damageBreakdown}]"
                                binding.missRow.text     = "AC ${r-9}–$r   │  MISS  │  —"
                                binding.critMissRow.text = "AC ≥ ${r+1}   │  C.MISS │  —"
                            }
                            else -> {
                                binding.critRow.text     = "AC ≤ ${AcBandClassifier.critSuccessMaxAc(r)}   │  CRIT  │  ${state.critDamage} dmg"
                                binding.hitRow.text      = "AC ${r-9}–$r   │  HIT   │  ${state.regularDamage} dmg  [${state.damageBreakdown}]"
                                binding.missRow.text     = "AC ${r+1}–${r+10}   │  MISS  │  —"
                                binding.critMissRow.text = "AC ≥ ${AcBandClassifier.critFailureMinAc(r)}   │  C.MISS │  —"
                            }
                        }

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
            vm.roll(buffVm.buffs.value.filter { it.active }, historyVm)
        }

        childFragmentManager.setFragmentResultListener(WeaponBuilderSheet.REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val characterId = characterVm.character.value?.id
            if (characterId == null) {
                Snackbar.make(binding.root, "Load a character first to save a weapon", Snackbar.LENGTH_SHORT).show()
                return@setFragmentResultListener
            }
            characterVm.addWeapon(WeaponBuilderSheet.weaponEntityFromBundle(bundle, characterId))
        }

        binding.btnAddWeapon.setOnClickListener { WeaponBuilderSheet.show(childFragmentManager) }
        binding.btnManageWeapons.setOnClickListener {
            showManageWeaponsDialog(characterVm.weapons.value)
        }
        binding.fabAddWeapon.setOnClickListener { WeaponBuilderSheet.show(childFragmentManager) }
    }

    private fun showManageWeaponsDialog(weapons: List<WeaponEntity>) {
        if (weapons.isEmpty()) return
        val names = weapons.map { it.displayName }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.manage_weapons)
            .setItems(names) { _, which -> showWeaponActionsDialog(weapons[which]) }
            .setNeutralButton(R.string.add_weapon) { _, _ -> WeaponBuilderSheet.show(childFragmentManager) }
            .show()
    }

    private fun showWeaponActionsDialog(weapon: WeaponEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(weapon.displayName)
            .setItems(arrayOf(getString(R.string.edit), getString(R.string.delete_weapon))) { _, which ->
                when (which) {
                    0 -> showEditWeaponDialog(weapon)
                    1 -> confirmDeleteWeapon(weapon)
                }
            }
            .show()
    }

    private fun showEditWeaponDialog(weapon: WeaponEntity) {
        val dialogBinding = DialogEditWeaponBinding.inflate(layoutInflater)
        dialogBinding.editWeaponName.setText(weapon.displayName)
        dialogBinding.editAttackBonus.setText(weapon.totalAttackBonus.toString())
        dialogBinding.editDamageBonus.setText(weapon.damageBonus.toString())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_weapon)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialogBinding.editWeaponName.text?.toString()?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: weapon.displayName
                val atk = dialogBinding.editAttackBonus.text?.toString()?.toIntOrNull()
                    ?: weapon.totalAttackBonus
                val dmg = dialogBinding.editDamageBonus.text?.toString()?.toIntOrNull()
                    ?: weapon.damageBonus
                characterVm.updateWeapon(
                    weapon.copy(name = name.lowercase(), displayName = name, totalAttackBonus = atk, damageBonus = dmg)
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDeleteWeapon(weapon: WeaponEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_weapon)
            .setMessage(getString(R.string.delete_weapon_confirm, weapon.displayName))
            .setPositiveButton(R.string.delete) { _, _ -> characterVm.deleteWeapon(weapon) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
