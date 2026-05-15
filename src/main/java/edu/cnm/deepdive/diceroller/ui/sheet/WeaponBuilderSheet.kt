package edu.cnm.deepdive.diceroller.ui.sheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import edu.cnm.deepdive.diceroller.databinding.ItemWeaponCatalogBinding
import edu.cnm.deepdive.diceroller.databinding.SheetWeaponBuilderBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.DamageExpressionBuilder
import edu.cnm.deepdive.diceroller.domain.weapon.PF2E_BASE_WEAPONS
import edu.cnm.deepdive.diceroller.domain.weapon.PF2eWeapon
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import edu.cnm.deepdive.diceroller.domain.weapon.StrikingRune

class WeaponBuilderSheet : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "WeaponBuilderSheet"
        const val REQUEST_KEY = "weapon_builder"

        const val KEY_NAME          = "wb_name"
        const val KEY_DIE_SIZE      = "wb_die_size"
        const val KEY_NUM_DICE      = "wb_num_dice"
        const val KEY_DAMAGE_TYPE   = "wb_damage_type"
        const val KEY_IS_AGILE      = "wb_is_agile"
        const val KEY_DEADLY_DIE    = "wb_deadly_die"
        const val KEY_FATAL_DIE     = "wb_fatal_die"
        const val KEY_EXTRA_JSON    = "wb_extra_json"
        const val KEY_ATTACK_BONUS  = "wb_attack_bonus"
        const val KEY_DAMAGE_BONUS  = "wb_damage_bonus"
        const val KEY_POTENCY       = "wb_potency"

        fun show(fm: FragmentManager) = WeaponBuilderSheet().show(fm, TAG)

        fun weaponEntityFromBundle(bundle: Bundle, characterId: Long) = WeaponEntity(
            characterId    = characterId,
            name           = bundle.getString(KEY_NAME, "").lowercase(),
            displayName    = bundle.getString(KEY_NAME, ""),
            prof           = "martial",
            dieSize        = bundle.getInt(KEY_DIE_SIZE, 6),
            numDice        = bundle.getInt(KEY_NUM_DICE, 1),
            damageType     = bundle.getString(KEY_DAMAGE_TYPE, "B"),
            damageBonus    = bundle.getInt(KEY_DAMAGE_BONUS, 0),
            totalAttackBonus = bundle.getInt(KEY_ATTACK_BONUS, 0),
            extraDamageJson  = bundle.getString(KEY_EXTRA_JSON, "[]"),
            runesJson      = "[]",
            potency        = bundle.getInt(KEY_POTENCY, 0),
            isAgile        = bundle.getBoolean(KEY_IS_AGILE, false),
            deadlyDie      = bundle.getString(KEY_DEADLY_DIE, ""),
            fatalDie       = bundle.getString(KEY_FATAL_DIE, "")
        )

        fun damageExpressionFromBundle(bundle: Bundle): String {
            val n    = bundle.getInt(KEY_NUM_DICE, 1)
            val d    = bundle.getInt(KEY_DIE_SIZE, 6)
            val bonus = bundle.getInt(KEY_DAMAGE_BONUS, 0)
            val extra = DamageExpressionBuilder.parseSimpleStringArray(
                bundle.getString(KEY_EXTRA_JSON, "[]")
            ).map { DamageExpressionBuilder.convertExtraDamage(it) }
            val base = "${n}d${d}+${bonus}"
            return if (extra.isEmpty()) base else "$base+${extra.joinToString("+")}"
        }
    }

    private var _binding: SheetWeaponBuilderBinding? = null
    private val binding get() = _binding!!

    private var selectedWeapon: PF2eWeapon? = null
    private var selectedStriking = StrikingRune.NONE
    private val selectedRunes = mutableSetOf<PropertyRune>()
    private val runeChips = mutableMapOf<PropertyRune, Chip>()

    private lateinit var catalogAdapter: CatalogAdapter
    private var allWeapons = PF2E_BASE_WEAPONS
    private var filtered = allWeapons

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetWeaponBuilderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Weapon list
        catalogAdapter = CatalogAdapter { onWeaponSelected(it) }
        binding.weaponList.layoutManager = LinearLayoutManager(requireContext())
        binding.weaponList.adapter = catalogAdapter
        catalogAdapter.submitList(filtered)

        // Search filter
        binding.searchInput.doAfterTextChanged { text ->
            val q = text?.toString()?.trim()?.lowercase() ?: ""
            filtered = if (q.isEmpty()) allWeapons
            else allWeapons.filter { it.name.lowercase().contains(q) }
            catalogAdapter.submitList(filtered)
        }

        // Striking rune dropdown
        val strikingNames = StrikingRune.entries.map { it.displayName }
        binding.strikingDropdown.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, strikingNames)
        )
        binding.strikingDropdown.setText(StrikingRune.NONE.displayName, false)
        binding.strikingDropdown.setOnItemClickListener { _, _, pos, _ ->
            selectedStriking = StrikingRune.entries[pos]
        }

        // Property rune chips (added programmatically so they're checkable FilterChips)
        PropertyRune.entries.forEach { rune ->
            val chip = Chip(requireContext(), null, com.google.android.material.R.style.Widget_MaterialComponents_Chip_Filter).apply {
                text = rune.displayName
                isCheckable = true
                isChecked = false
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedRunes.add(rune) else selectedRunes.remove(rune)
                }
            }
            runeChips[rune] = chip
            binding.propertyRuneGroup.addView(chip)
        }

        // Rune search filter
        binding.runeSearchInput.doAfterTextChanged { text ->
            val q = text?.toString()?.trim()?.lowercase() ?: ""
            runeChips.forEach { (rune, chip) ->
                chip.visibility = if (q.isEmpty() || rune.displayName.lowercase().contains(q))
                    android.view.View.VISIBLE else android.view.View.GONE
            }
        }

        binding.btnUseWeapon.setOnClickListener { confirmAndDismiss() }
    }

    private fun onWeaponSelected(weapon: PF2eWeapon) {
        selectedWeapon = weapon
        selectedStriking = StrikingRune.NONE
        selectedRunes.clear()

        // Reset chips
        runeChips.values.forEach { it.isChecked = false }
        binding.strikingDropdown.setText(StrikingRune.NONE.displayName, false)
        binding.attackBonusInput.text?.clear()
        binding.damageBonusInput.text?.clear()

        binding.selectedWeaponLabel.text = "${weapon.name}  ${weapon.diceDisplay} ${weapon.damageType}"
        binding.configSection.visibility = View.VISIBLE
        binding.btnUseWeapon.isEnabled = true

        // Scroll list to show selected item
        val idx = filtered.indexOf(weapon)
        if (idx >= 0) binding.weaponList.scrollToPosition(idx)

        // Refresh list so the selected row highlights
        catalogAdapter.notifyDataSetChanged()
    }

    private fun confirmAndDismiss() {
        val w = selectedWeapon ?: return
        val dieSize = w.die.removePrefix("d").toIntOrNull() ?: 6
        val numDice = w.numDice + selectedStriking.extraDice
        val extraJson = selectedRunes.joinToString(",", "[", "]") { "\"${it.extraString}\"" }

        parentFragmentManager.setFragmentResult(
            REQUEST_KEY,
            bundleOf(
                KEY_NAME         to w.name,
                KEY_DIE_SIZE     to dieSize,
                KEY_NUM_DICE     to numDice,
                KEY_DAMAGE_TYPE  to w.damageType,
                KEY_IS_AGILE     to w.isAgile,
                KEY_DEADLY_DIE   to w.deadlyDie,
                KEY_FATAL_DIE    to w.fatalDie,
                KEY_EXTRA_JSON   to extraJson,
                KEY_ATTACK_BONUS to (binding.attackBonusInput.text?.toString()?.toIntOrNull() ?: 0),
                KEY_DAMAGE_BONUS to (binding.damageBonusInput.text?.toString()?.toIntOrNull() ?: 0),
                KEY_POTENCY      to selectedStriking.potency
            )
        )
        dismiss()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    // ── Inner RecyclerView adapter ────────────────────────────────────────────

    private inner class CatalogAdapter(
        private val onClick: (PF2eWeapon) -> Unit
    ) : ListAdapter<PF2eWeapon, CatalogAdapter.VH>(
        object : DiffUtil.ItemCallback<PF2eWeapon>() {
            override fun areItemsTheSame(a: PF2eWeapon, b: PF2eWeapon) = a.name == b.name
            override fun areContentsTheSame(a: PF2eWeapon, b: PF2eWeapon) = a == b
        }
    ) {
        inner class VH(val b: ItemWeaponCatalogBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(weapon: PF2eWeapon) {
                b.weaponName.text = weapon.name
                b.weaponSubtitle.text = weapon.subtitle
                b.weaponProfBadge.text = weapon.prof.replaceFirstChar { it.uppercase() }
                b.root.isActivated = weapon == selectedWeapon
                b.root.setOnClickListener { onClick(weapon) }
            }
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
            ItemWeaponCatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
        override fun onBindViewHolder(holder: VH, pos: Int) = holder.bind(getItem(pos))
    }
}
