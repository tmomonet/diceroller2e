package edu.cnm.deepdive.diceroller.ui.sheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import edu.cnm.deepdive.diceroller.databinding.SheetWeaponEditBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import edu.cnm.deepdive.diceroller.domain.weapon.StrikingRune

class WeaponEditSheet : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "WeaponEditSheet"
        const val REQUEST_KEY = "weapon_edit"

        const val KEY_WEAPON_ID    = "we_id"
        const val KEY_DISPLAY_NAME = "we_display_name"
        const val KEY_ATTACK_BONUS = "we_attack_bonus"
        const val KEY_DAMAGE_BONUS = "we_damage_bonus"
        const val KEY_POTENCY      = "we_potency"
        const val KEY_NUM_DICE     = "we_num_dice"
        const val KEY_EXTRA_JSON   = "we_extra_json"

        fun show(fm: FragmentManager, weapon: WeaponEntity) {
            WeaponEditSheet().apply {
                arguments = bundleOf(
                    KEY_WEAPON_ID    to weapon.id,
                    KEY_DISPLAY_NAME to weapon.displayName,
                    KEY_ATTACK_BONUS to weapon.totalAttackBonus,
                    KEY_DAMAGE_BONUS to weapon.damageBonus,
                    KEY_POTENCY      to weapon.potency,
                    KEY_NUM_DICE     to weapon.numDice,
                    KEY_EXTRA_JSON   to weapon.extraDamageJson
                )
            }.show(fm, TAG)
        }
    }

    private var _binding: SheetWeaponEditBinding? = null
    private val binding get() = _binding!!

    private var selectedStriking = StrikingRune.NONE
    private val selectedRunes = mutableSetOf<PropertyRune>()
    private val runeChecks = mutableMapOf<PropertyRune, CheckBox>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetWeaponEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()

        binding.editDisplayName.setText(args.getString(KEY_DISPLAY_NAME, ""))
        binding.attackBonusInput.setText(args.getInt(KEY_ATTACK_BONUS, 0).toString())
        binding.damageBonusInput.setText(args.getInt(KEY_DAMAGE_BONUS, 0).toString())

        val initialPotency = args.getInt(KEY_POTENCY, 0)
        selectedStriking = StrikingRune.entries.find { it.potency == initialPotency } ?: StrikingRune.NONE
        val strikingNames = StrikingRune.entries.map { it.displayName }
        binding.strikingDropdown.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, strikingNames)
        )
        binding.strikingDropdown.setText(selectedStriking.displayName, false)
        binding.strikingDropdown.setOnItemClickListener { _, _, pos, _ ->
            selectedStriking = StrikingRune.entries[pos]
        }

        val preChecked = parseExtraJson(args.getString(KEY_EXTRA_JSON, "[]") ?: "[]")
        selectedRunes.addAll(preChecked)

        PropertyRune.entries.forEach { rune ->
            val checkBox = CheckBox(requireContext()).apply {
                text = rune.displayName
                isChecked = rune in preChecked
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedRunes.add(rune) else selectedRunes.remove(rune)
                }
            }
            runeChecks[rune] = checkBox
            binding.propertyRuneGroup.addView(checkBox)
        }

        binding.runeSearchInput.doAfterTextChanged { text ->
            val q = text?.toString()?.trim()?.lowercase() ?: ""
            runeChecks.forEach { (rune, checkBox) ->
                checkBox.visibility = if (q.isEmpty() || rune.displayName.lowercase().contains(q))
                    View.VISIBLE else View.GONE
            }
        }

        binding.btnSaveWeapon.setOnClickListener { saveAndDismiss() }
    }

    private fun parseExtraJson(json: String): Set<PropertyRune> {
        val items = json.trim().removePrefix("[").removeSuffix("]")
            .split(",")
            .map { it.trim().trim('"') }
            .filter { it.isNotEmpty() }
            .toSet()
        return PropertyRune.entries.filter { it.hasDamage && it.extraString in items }.toSet()
    }

    private fun saveAndDismiss() {
        val args = requireArguments()
        val originalPotency = args.getInt(KEY_POTENCY, 0)
        val originalNumDice = args.getInt(KEY_NUM_DICE, 1)
        // potency == extraDice for every StrikingRune entry
        val baseNumDice = originalNumDice - originalPotency
        val newNumDice = (baseNumDice + selectedStriking.extraDice).coerceAtLeast(1)

        val extraJson = if (selectedRunes.isEmpty()) "[]"
            else selectedRunes.joinToString(",", "[", "]") { "\"${it.extraString}\"" }

        parentFragmentManager.setFragmentResult(
            REQUEST_KEY,
            bundleOf(
                KEY_WEAPON_ID    to args.getLong(KEY_WEAPON_ID, -1L),
                KEY_DISPLAY_NAME to (binding.editDisplayName.text?.toString()?.trim() ?: ""),
                KEY_ATTACK_BONUS to (binding.attackBonusInput.text?.toString()?.toIntOrNull() ?: args.getInt(KEY_ATTACK_BONUS, 0)),
                KEY_DAMAGE_BONUS to (binding.damageBonusInput.text?.toString()?.toIntOrNull() ?: args.getInt(KEY_DAMAGE_BONUS, 0)),
                KEY_POTENCY      to selectedStriking.potency,
                KEY_NUM_DICE     to newNumDice,
                KEY_EXTRA_JSON   to extraJson
            )
        )
        dismiss()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
