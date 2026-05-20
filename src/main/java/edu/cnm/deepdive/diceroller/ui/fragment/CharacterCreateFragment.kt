package edu.cnm.deepdive.diceroller.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AdapterView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.diceroller.databinding.FragmentCharacterCreateBinding
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.ui.viewmodel.CharacterViewModel

@AndroidEntryPoint
class CharacterCreateFragment : Fragment() {

    private var _binding: FragmentCharacterCreateBinding? = null
    private val binding get() = _binding!!
    private val characterVm: CharacterViewModel by activityViewModels()

    private val rankLabels = ProficiencyRank.entries.map { it.label }
    private var fortRank = ProficiencyRank.TRAINED

    companion object {
        val PF2E_CLASSES = listOf(
            "Alchemist", "Animist", "Barbarian", "Bard", "Champion", "Cleric",
            "Commander", "Druid", "Exemplar", "Fighter", "Gunslinger", "Inventor",
            "Investigator", "Kineticist", "Magus", "Monk", "Oracle", "Psychic",
            "Ranger", "Rogue", "Sorcerer", "Summoner", "Swashbuckler",
            "Thaumaturge", "Witch", "Wizard"
        )
    }
    private var reflexRank = ProficiencyRank.TRAINED
    private var willRank = ProficiencyRank.TRAINED

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.inputClass.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, PF2E_CLASSES)
        )

        val rankAdapter = { ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, rankLabels)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) } }

        binding.spinnerFort.adapter = rankAdapter()
        binding.spinnerFort.setSelection(ProficiencyRank.TRAINED.ordinal)
        binding.spinnerFort.onItemSelectedListener = rankListener { fortRank = it }

        binding.spinnerReflex.adapter = rankAdapter()
        binding.spinnerReflex.setSelection(ProficiencyRank.TRAINED.ordinal)
        binding.spinnerReflex.onItemSelectedListener = rankListener { reflexRank = it }

        binding.spinnerWill.adapter = rankAdapter()
        binding.spinnerWill.setSelection(ProficiencyRank.TRAINED.ordinal)
        binding.spinnerWill.onItemSelectedListener = rankListener { willRank = it }

        binding.btnSaveCharacter.setOnClickListener { saveCharacter() }
    }

    private fun rankListener(onSelected: (ProficiencyRank) -> Unit) = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
            onSelected(ProficiencyRank.entries[pos])
        }
        override fun onNothingSelected(parent: AdapterView<*>) {}
    }

    private fun saveCharacter() {
        val name = binding.inputName.text?.toString()?.trim().orEmpty()
        val cls = binding.inputClass.text?.toString()?.trim().orEmpty()
        val level = binding.inputLevel.text?.toString()?.toIntOrNull() ?: 1
        if (name.isBlank()) {
            Snackbar.make(binding.root, "Enter a character name", Snackbar.LENGTH_SHORT).show()
            return
        }
        fun score(text: CharSequence?) = text?.toString()?.toIntOrNull() ?: 10
        val str = score(binding.inputStr.text)
        val dex = score(binding.inputDex.text)
        val con = score(binding.inputCon.text)
        val int = score(binding.inputInt.text)
        val wis = score(binding.inputWis.text)
        val cha = score(binding.inputCha.text)

        val character = CharacterEntity(
            name = name, className = cls.ifBlank { "Adventurer" }, level = level,
            ancestry = "", heritage = "", background = "", keyAbility = "",
            str = str, dex = dex, con = con, intelligence = int, wis = wis, cha = cha,
            maxHp = 0, speed = 25, ac = 10 + (dex - 10) / 2, shieldBonus = 0,
            profPerception = ProficiencyRank.TRAINED,
            profFortitude = fortRank, profReflex = reflexRank, profWill = willRank,
            profClassDC = ProficiencyRank.TRAINED,
            profAcrobatics = ProficiencyRank.UNTRAINED,
            profArcana = ProficiencyRank.UNTRAINED,
            profAthletics = ProficiencyRank.UNTRAINED,
            profCrafting = ProficiencyRank.UNTRAINED,
            profDeception = ProficiencyRank.UNTRAINED,
            profDiplomacy = ProficiencyRank.UNTRAINED,
            profIntimidation = ProficiencyRank.UNTRAINED,
            profMedicine = ProficiencyRank.UNTRAINED,
            profNature = ProficiencyRank.UNTRAINED,
            profOccultism = ProficiencyRank.UNTRAINED,
            profPerformance = ProficiencyRank.UNTRAINED,
            profReligion = ProficiencyRank.UNTRAINED,
            profSociety = ProficiencyRank.UNTRAINED,
            profStealth = ProficiencyRank.UNTRAINED,
            profSurvival = ProficiencyRank.UNTRAINED,
            profThievery = ProficiencyRank.UNTRAINED,
            profCastingArcane = ProficiencyRank.UNTRAINED,
            profCastingDivine = ProficiencyRank.UNTRAINED,
            profCastingOccult = ProficiencyRank.UNTRAINED,
            profCastingPrimal = ProficiencyRank.UNTRAINED,
            modsJson = "{}", loreSkillsJson = "[]", rawJson = "{}"
        )
        characterVm.createCharacter(character)
        findNavController().navigateUp()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
