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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentRoutineBuilderBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.DamageExpressionBuilder
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import edu.cnm.deepdive.diceroller.ui.adapter.RoutineStepBuilderAdapter
import edu.cnm.deepdive.diceroller.ui.sheet.WeaponBuilderSheet
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RoutineBuilderViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoutineBuilderFragment : Fragment() {

    private var _binding: FragmentRoutineBuilderBinding? = null
    private val binding get() = _binding!!
    private val vm: RoutineBuilderViewModel by viewModels()
    private val characterVm: CharacterViewModel by activityViewModels()
    private lateinit var adapter: RoutineStepBuilderAdapter
    private var weaponPickerTargetIndex = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutineBuilderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RoutineStepBuilderAdapter(
            onUpdate = { index, draft -> vm.updateStep(index, draft) },
            onRemove = { index -> vm.removeStep(index) },
            onBrowseWeapon = { index ->
                weaponPickerTargetIndex = index
                val weapons = characterVm.weapons.value
                if (weapons.isEmpty()) {
                    WeaponBuilderSheet.show(childFragmentManager)
                } else {
                    showCharacterWeaponPicker(weapons)
                }
            },
            onAddRune = { index -> showRunePicker(index) }
        )

        // Result from catalog picker (WeaponBuilderSheet)
        childFragmentManager.setFragmentResultListener(WeaponBuilderSheet.REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val idx = weaponPickerTargetIndex
            if (idx < 0) return@setFragmentResultListener
            val damageExpr = WeaponBuilderSheet.damageExpressionFromBundle(bundle)
            val isAgile = bundle.getBoolean(WeaponBuilderSheet.KEY_IS_AGILE, false)
            val label = bundle.getString(WeaponBuilderSheet.KEY_NAME, "")
            val deadlyDie = bundle.getString(WeaponBuilderSheet.KEY_DEADLY_DIE, "")
            val fatalDie = bundle.getString(WeaponBuilderSheet.KEY_FATAL_DIE, "")
            val numDice = bundle.getInt(WeaponBuilderSheet.KEY_NUM_DICE, 1)
            val atkBonus = bundle.getInt(WeaponBuilderSheet.KEY_ATTACK_BONUS, 0).let { if (it == 0) null else it }
            val current = vm.steps.value.getOrNull(idx) ?: return@setFragmentResultListener
            vm.updateStep(idx, current.copy(
                damageExpression = damageExpr,
                isAgile = isAgile,
                label = label.ifBlank { current.label },
                deadlyDie = deadlyDie ?: "",
                fatalDie = fatalDie ?: "",
                numDice = numDice,
                attackBonusOverride = atkBonus
            ))
            weaponPickerTargetIndex = -1
        }

        binding.stepsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.stepsRecycler.adapter = adapter

        val routineId = arguments?.getLong("routineId", 0L) ?: 0L
        if (routineId != 0L) vm.loadRoutine(routineId)

        binding.routineNameInput.doAfterTextChanged { t -> vm.setName(t?.toString() ?: "") }
        binding.routineDescInput.doAfterTextChanged { t -> vm.setDescription(t?.toString() ?: "") }
        binding.btnAddStep.setOnClickListener {
            binding.stepsRecycler.findFocus()?.clearFocus()
            vm.addStep()
        }

        binding.btnSaveRoutine.setOnClickListener {
            if (vm.name.value.isBlank()) {
                Snackbar.make(binding.root, "Enter a routine name", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            binding.stepsRecycler.findFocus()?.clearFocus()
            vm.save(characterVm.character.value?.id)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.steps.collect { steps -> adapter.submitList(steps) }
                }
                launch {
                    vm.name.collect { name ->
                        if (binding.routineNameInput.text?.toString() != name)
                            binding.routineNameInput.setText(name)
                    }
                }
                launch {
                    vm.description.collect { desc ->
                        if (binding.routineDescInput.text?.toString() != desc)
                            binding.routineDescInput.setText(desc)
                    }
                }
                launch {
                    vm.saved.collect { done ->
                        if (done) { vm.resetSaved(); findNavController().navigateUp() }
                    }
                }
            }
        }
    }

    private fun showCharacterWeaponPicker(weapons: List<WeaponEntity>) {
        val names = weapons.map { it.displayName }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Pick Character Weapon")
            .setItems(names) { _, which ->
                val idx = weaponPickerTargetIndex
                weaponPickerTargetIndex = -1
                if (idx < 0) return@setItems
                val current = vm.steps.value.getOrNull(idx) ?: return@setItems
                val weapon = weapons[which]
                vm.updateStep(idx, current.copy(
                    label = weapon.displayName.ifBlank { current.label },
                    damageExpression = DamageExpressionBuilder.buildWeaponExpression(weapon),
                    isAgile = weapon.isAgile,
                    deadlyDie = weapon.deadlyDie,
                    fatalDie = weapon.fatalDie,
                    numDice = weapon.numDice,
                    attackBonusOverride = weapon.totalAttackBonus.takeIf { it != 0 },
                    weaponId = weapon.id
                ))
            }
            .setNeutralButton("Browse Catalog") { _, _ ->
                WeaponBuilderSheet.show(childFragmentManager)
            }
            .setNegativeButton("Cancel") { _, _ ->
                weaponPickerTargetIndex = -1
            }
            .show()
    }

    private fun showRunePicker(index: Int) {
        val allRunes = PropertyRune.entries.filter { it.hasDamage }
        val current = vm.steps.value.getOrNull(index) ?: return
        val checked = BooleanArray(allRunes.size) { allRunes[it] in current.selectedRunes }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Property Runes")
            .setMultiChoiceItems(allRunes.map { it.displayName }.toTypedArray(), checked) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton("OK") { _, _ ->
                val updated = vm.steps.value.getOrNull(index) ?: return@setPositiveButton
                val newRunes = allRunes.filterIndexed { i, _ -> checked[i] }.toSet()
                vm.updateStep(index, updated.copy(selectedRunes = newRunes))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
