package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.engine.BonusCalculator
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.domain.model.SkillEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

data class SkillRollState(
    val skill: SkillEntry,
    val rollTotal: Int,
    val dieface: Int,
    val modifier: Int
)

@HiltViewModel
class SkillRollViewModel @Inject constructor() : ViewModel() {

    private val engine = RollEngine()

    private val _selectedSkill = MutableStateFlow<SkillEntry?>(null)
    val selectedSkill: StateFlow<SkillEntry?> = _selectedSkill

    private val _result = MutableStateFlow<SkillRollState?>(null)
    val result: StateFlow<SkillRollState?> = _result

    fun buildSkillList(character: CharacterEntity): List<SkillEntry> {
        val mods = parseModsJson(character.modsJson)
        return buildList {
            add(SkillEntry("Perception",    character.wis,          character.profPerception,    mods["Perception"]   ?: 0))
            add(SkillEntry("Acrobatics",    character.dex,          character.profAcrobatics,    mods["Acrobatics"]   ?: 0))
            add(SkillEntry("Arcana",        character.intelligence, character.profArcana,        mods["Arcana"]       ?: 0))
            add(SkillEntry("Athletics",     character.str,          character.profAthletics,     mods["Athletics"]    ?: 0))
            add(SkillEntry("Crafting",      character.intelligence, character.profCrafting,      mods["Crafting"]     ?: 0))
            add(SkillEntry("Deception",     character.cha,          character.profDeception,     mods["Deception"]    ?: 0))
            add(SkillEntry("Diplomacy",     character.cha,          character.profDiplomacy,     mods["Diplomacy"]    ?: 0))
            add(SkillEntry("Intimidation",  character.cha,          character.profIntimidation,  mods["Intimidation"] ?: 0))
            add(SkillEntry("Medicine",      character.wis,          character.profMedicine,      mods["Medicine"]     ?: 0))
            add(SkillEntry("Nature",        character.wis,          character.profNature,        mods["Nature"]       ?: 0))
            add(SkillEntry("Occultism",     character.intelligence, character.profOccultism,     mods["Occultism"]    ?: 0))
            add(SkillEntry("Performance",   character.cha,          character.profPerformance,   mods["Performance"]  ?: 0))
            add(SkillEntry("Religion",      character.wis,          character.profReligion,      mods["Religion"]     ?: 0))
            add(SkillEntry("Society",       character.intelligence, character.profSociety,       mods["Society"]      ?: 0))
            add(SkillEntry("Stealth",       character.dex,          character.profStealth,       mods["Stealth"]      ?: 0))
            add(SkillEntry("Survival",      character.wis,          character.profSurvival,      mods["Survival"]     ?: 0))
            add(SkillEntry("Thievery",      character.dex,          character.profThievery,      mods["Thievery"]     ?: 0))
            parseLoreSkills(character.loreSkillsJson, character.intelligence, mods).forEach { add(it) }
        }
    }

    private val _rollMode = MutableStateFlow(RollMode.CHARACTER)
    val rollMode: StateFlow<RollMode> = _rollMode

    private val _manualModifier = MutableStateFlow(0)
    private val _manualLabel = MutableStateFlow("")

    fun setRollMode(mode: RollMode) { _rollMode.value = mode; _result.value = null }
    fun setManualModifier(mod: Int) { _manualModifier.value = mod }
    fun setManualLabel(label: String) { _manualLabel.value = label }

    fun selectSkill(skill: SkillEntry) { _selectedSkill.value = skill }

    fun roll(character: CharacterEntity?, activeBuffs: List<BuffEntity>, historyVm: RollHistoryViewModel? = null) {
        if (character == null) return
        val skill = _selectedSkill.value ?: return
        viewModelScope.launch {
            try {
                val manualTotal = parseSkillTotals(character.modsJson)[skill.displayName]
                val result = if (manualTotal != null) {
                    engine.rollManualCheck(manualTotal)
                } else {
                    val buffPairs = BonusCalculator.forSkill(skill.displayName, activeBuffs)
                    engine.rollSkill(skill.abilityScore, skill.rank, character.level, skill.itemBonus, buffPairs)
                }
                val dieface = result.dieface!!
                val modifier = result.total - dieface
                _result.value = SkillRollState(skill, result.total, dieface, modifier)
                historyVm?.push(RollHistoryEntry(
                    label = skill.displayName,
                    rollType = RollType.SKILL,
                    expression = if (modifier >= 0) "+$modifier" else "$modifier",
                    dieface = dieface,
                    total = result.total
                ))
            } catch (e: Exception) {
                _result.value = null
            }
        }
    }

    fun rollManual(historyVm: RollHistoryViewModel? = null) {
        viewModelScope.launch {
            val modifier = _manualModifier.value
            val label = _manualLabel.value.ifBlank { "Manual" }
            val result = engine.rollManualCheck(modifier)
            val syntheticEntry = SkillEntry(label, 0, ProficiencyRank.UNTRAINED, 0)
            _result.value = SkillRollState(syntheticEntry, result.total, result.dieface!!, modifier)
            historyVm?.push(RollHistoryEntry(
                label = "Skill: $label",
                rollType = RollType.SKILL,
                expression = if (modifier >= 0) "+$modifier" else "$modifier",
                dieface = result.dieface!!,
                total = result.total
            ))
        }
    }

    private fun parseModsJson(json: String): Map<String, Int> = try {
        val obj = JSONObject(json)
        buildMap {
            obj.keys().forEach { key ->
                val bonus = obj.optJSONObject(key)?.optInt("Item Bonus", 0) ?: 0
                if (bonus != 0) put(key, bonus)
            }
        }
    } catch (_: Exception) { emptyMap() }

    fun parseSkillTotals(json: String): Map<String, Int> = try {
        val obj = JSONObject(json)
        buildMap {
            obj.keys().forEach { key ->
                val entry = obj.optJSONObject(key) ?: return@forEach
                if (entry.has("Skill Total")) put(key, entry.getInt("Skill Total"))
            }
        }
    } catch (_: Exception) { emptyMap() }

    private fun parseLoreSkills(json: String, intScore: Int, mods: Map<String, Int>): List<SkillEntry> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            val name = obj.getString("name")
            val rank = ProficiencyRank.fromBonus(obj.getInt("bonus"))
            val displayName = "$name Lore"
            SkillEntry(displayName, intScore, rank, mods[displayName] ?: 0, isLore = true)
        }
    } catch (_: Exception) { emptyList() }
}
