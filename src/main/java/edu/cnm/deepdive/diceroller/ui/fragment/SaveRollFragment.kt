package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.text.InputType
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.R
import edu.cnm.deepdive.diceroller.databinding.FragmentSaveRollBinding
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import org.json.JSONObject
import edu.cnm.deepdive.diceroller.ui.viewmodel.BuffViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.RollHistoryViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SaveRollViewModel
import edu.cnm.deepdive.diceroller.ui.viewmodel.SaveType
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SaveRollFragment : Fragment() {

    private var _binding: FragmentSaveRollBinding? = null
    private val binding get() = _binding!!

    private val characterVm: CharacterViewModel by activityViewModels()
    private val buffVm: BuffViewModel by activityViewModels()
    private val historyVm: RollHistoryViewModel by activityViewModels()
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
                vm.rollManual(historyVm)
            } else {
                vm.roll(characterVm.character.value, buffVm.buffs.value.filter { it.active }, historyVm)
            }
        }

        binding.btnConfigureSaves.setOnClickListener { showConfigureSavesDialog() }
    }

    private fun showConfigureSavesDialog() {
        val character = characterVm.character.value ?: return
        val currentTotals = parseSaveTotals(character.modsJson)

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
        }

        fun modRow(label: String, current: Int?): EditText {
            container.addView(TextView(requireContext()).apply {
                text = label; setPadding(0, 16, 0, 4)
            })
            return EditText(requireContext()).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
                hint = "Total modifier (e.g. 12)"
                setText(current?.toString() ?: "")
                container.addView(this)
            }
        }

        val fortEdit   = modRow("Fortitude total modifier", currentTotals["Fortitude"])
        val reflexEdit = modRow("Reflex total modifier",    currentTotals["Reflex"])
        val willEdit   = modRow("Will total modifier",      currentTotals["Will"])

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.configure_saves))
            .setMessage("Set the total save modifier for each save (d20 + this number). Leave blank to use the character sheet formula.")
            .setView(container)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val fortTotal   = fortEdit.text?.toString()?.toIntOrNull()
                val reflexTotal = reflexEdit.text?.toString()?.toIntOrNull()
                val willTotal   = willEdit.text?.toString()?.toIntOrNull()
                val updatedModsJson = mergeSaveTotals(character.modsJson, fortTotal, reflexTotal, willTotal)
                characterVm.updateCharacter(character.copy(modsJson = updatedModsJson))
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun parseSaveTotals(json: String): Map<String, Int> = try {
        val obj = JSONObject(json)
        buildMap {
            listOf("Fortitude", "Reflex", "Will").forEach { key ->
                val entry = obj.optJSONObject(key) ?: return@forEach
                if (entry.has("Save Total")) put(key, entry.getInt("Save Total"))
            }
        }
    } catch (_: Exception) { emptyMap() }

    private fun mergeSaveTotals(json: String, fort: Int?, reflex: Int?, will: Int?): String {
        val obj = try { JSONObject(json) } catch (_: Exception) { JSONObject() }
        fun setOrClear(key: String, total: Int?) {
            val entry = obj.optJSONObject(key) ?: JSONObject()
            if (total != null) entry.put("Save Total", total) else entry.remove("Save Total")
            obj.put(key, entry)
        }
        setOrClear("Fortitude", fort)
        setOrClear("Reflex", reflex)
        setOrClear("Will", will)
        return obj.toString()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
