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
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentRoutineBuilderBinding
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
                WeaponBuilderSheet.show(childFragmentManager)
            }
        )

        childFragmentManager.setFragmentResultListener(WeaponBuilderSheet.REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val idx = weaponPickerTargetIndex
            if (idx < 0) return@setFragmentResultListener
            val damageExpr = WeaponBuilderSheet.damageExpressionFromBundle(bundle)
            val isAgile = bundle.getBoolean(WeaponBuilderSheet.KEY_IS_AGILE, false)
            val label = bundle.getString(WeaponBuilderSheet.KEY_NAME, "")
            val deadlyDie = bundle.getString(WeaponBuilderSheet.KEY_DEADLY_DIE, "")
            val fatalDie = bundle.getString(WeaponBuilderSheet.KEY_FATAL_DIE, "")
            val numDice = bundle.getInt(WeaponBuilderSheet.KEY_NUM_DICE, 1)
            val current = vm.steps.value.getOrNull(idx) ?: return@setFragmentResultListener
            vm.updateStep(idx, current.copy(
                damageExpression = damageExpr,
                isAgile = isAgile,
                label = label.ifBlank { current.label },
                deadlyDie = deadlyDie ?: "",
                fatalDie = fatalDie ?: "",
                numDice = numDice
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

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
