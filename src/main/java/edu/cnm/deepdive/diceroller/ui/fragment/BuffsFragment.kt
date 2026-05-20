package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentBuffsBinding
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.ui.adapter.BuffAdapter
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BuffsFragment : Fragment() {

    private var _binding: FragmentBuffsBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val buffAdapter = BuffAdapter(
        onToggle = { buffVm.toggleActive(it) },
        onDelete = { showDeleteConfirm(it.name) { buffVm.delete(it) } }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBuffsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buffList.layoutManager = LinearLayoutManager(requireContext())
        binding.buffList.adapter = buffAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    characterVm.character.collect { c -> if (c != null) buffVm.setCharacterId(c.id) }
                }
                launch {
                    buffVm.buffs.collect { buffs ->
                        buffAdapter.submitList(buffs)
                        binding.emptyText.visibility = if (buffs.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }

        binding.fab.setOnClickListener { showAddBuffDialog() }
    }

    private fun showAddBuffDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_buff, null)
        val nameInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.buffNameInput)
        val valueInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.buffValueInput)
        val typeSpinner = dialogView.findViewById<Spinner>(R.id.bonusTypeSpinner)
        val appliesToSpinner = dialogView.findViewById<Spinner>(R.id.appliesToSpinner)
        val targetInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.specificTargetInput)

        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, BonusType.entries.map { it.name })
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        typeSpinner.adapter = typeAdapter

        val appliesToAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, AppliesTo.entries.map { it.name })
        appliesToAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        appliesToSpinner.adapter = appliesToAdapter

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_buff)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = nameInput.text?.toString()?.trim() ?: return@setPositiveButton
                val value = valueInput.text?.toString()?.toIntOrNull() ?: return@setPositiveButton
                val type = BonusType.entries[typeSpinner.selectedItemPosition]
                val appliesTo = AppliesTo.entries[appliesToSpinner.selectedItemPosition]
                val target = targetInput.text?.toString()?.trim()
                buffVm.addBuff(name, type, value, appliesTo, target)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showDeleteConfirm(name: String, onConfirm: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_buff)
            .setMessage(getString(R.string.delete_buff_confirm, name))
            .setPositiveButton(R.string.delete) { _, _ -> onConfirm() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    // TODO: Negative Conditions (stretch goal)
    // PF2e common conditions that impose penalties rather than bonuses:
    //   Frightened N  → -N to all checks/DCs (reduces by 1 per turn at end of turn)
    //   Sickened N    → -N to all checks and DCs; must spend action to attempt to recover
    //   Clumsy N      → -N to DEX-based checks (AC, Reflex, Acrobatics, Stealth, Thievery)
    //   Enfeebled N   → -N to STR-based checks (Athletics, melee damage)
    //   Stunned N     → lose N actions; also treated as Flat-Footed
    //   Flat-Footed   → -2 circumstance penalty to AC
    //   Off-Guard     → same as Flat-Footed in Remaster
    //   Stupefied N   → -N to INT/WIS/CHA-based checks and spell attack rolls/DCs
    //   Drained N     → -N to CON-based checks; max HP reduced by N × level
    //   Slowed N      → lose N actions per round
    //
    // Integration plan:
    //   1. Add a PredefinedCondition enum or data class listing the above with:
    //      - name, severity (Int, 0 means boolean), affected AppliesTo values, BonusType.CIRCUMSTANCE
    //   2. Add a "Conditions" section above the custom buffs list in this fragment.
    //      Show the common conditions as chips with +/- steppers for conditions with severity N.
    //   3. Each active condition creates a negative-value BuffEntity (or a parallel ConditionEntity
    //      if we want separate Room table) for the character.
    //   4. BonusCalculator already handles negative values for circumstance bonuses, so roll
    //      ViewModels should apply them automatically once the BuffEntity is present.
    //   5. Frightened's end-of-turn reduction is a session concern — store current severity
    //      in the condition entity; expose a "End turn" button or per-round decrement UI.
}
