package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentSavedRollsBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.ui.adapter.SavedRollsAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SavedRollsViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SavedRollsFragment : Fragment() {

    private var _binding: FragmentSavedRollsBinding? = null
    private val binding get() = _binding!!
    private val vm: SavedRollsViewModel by viewModels()
    private val characterVm: CharacterViewModel by activityViewModels()
    private val historyVm: RollHistoryViewModel by activityViewModels()
    private lateinit var adapter: SavedRollsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSavedRollsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SavedRollsAdapter(
            onRoll = { roll -> vm.rollSaved(roll, historyVm) },
            onEdit = { roll -> showEditDialog(roll) },
            onDelete = { roll ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete \"${roll.name}\"?")
                    .setPositiveButton("Delete") { _, _ -> vm.delete(roll) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        binding.savedRollsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.savedRollsRecycler.adapter = adapter

        binding.fabAddSavedRoll.setOnClickListener { showAddDialog() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c ->
                        vm.setCharacterId(c?.id)
                    }
                }
                launch {
                    vm.rolls.collect { rolls ->
                        adapter.submitList(rolls)
                        binding.emptySavedRollsText.visibility = if (rolls.isEmpty()) View.VISIBLE else View.GONE
                        binding.savedRollsRecycler.visibility = if (rolls.isEmpty()) View.GONE else View.VISIBLE
                    }
                }
                launch {
                    vm.lastResult.collect { result ->
                        if (result != null) Snackbar.make(binding.root, result, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showAddDialog() = showRollDialog(existing = null)

    private fun showEditDialog(roll: SavedRollEntity) = showRollDialog(existing = roll)

    private fun showRollDialog(existing: SavedRollEntity?) {
        val nameInput = TextInputEditText(requireContext()).apply {
            setText(existing?.name ?: "")
        }
        val exprInput = TextInputEditText(requireContext()).apply {
            setText(existing?.expression ?: "")
            hint = "e.g. 2d6+3"
        }

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(TextInputLayout(requireContext()).apply {
                hint = "Name"
                addView(nameInput)
            })
            addView(TextInputLayout(requireContext()).apply {
                hint = "Expression"
                addView(exprInput)
            })
        }

        val title = if (existing == null) "Add Saved Roll" else "Edit Saved Roll"
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val name = nameInput.text?.toString()?.trim().orEmpty()
                val expr = exprInput.text?.toString()?.trim().orEmpty()
                if (name.isNotBlank() && expr.isNotBlank()) {
                    if (existing != null) {
                        vm.update(existing.copy(name = name, expression = expr))
                    } else {
                        vm.insert(SavedRollEntity(
                            name = name,
                            expression = expr,
                            rollType = RollType.DAMAGE,
                            characterId = characterVm.character.value?.id
                        ))
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
