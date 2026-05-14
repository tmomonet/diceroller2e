package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.engine.BonusCalculator
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

enum class SaveType(val label: String, val appliesTo: AppliesTo) {
    FORTITUDE("Fortitude", AppliesTo.FORTITUDE),
    REFLEX("Reflex",       AppliesTo.REFLEX),
    WILL("Will",           AppliesTo.WILL)
}

data class SaveRollState(
    val saveType: SaveType,
    val rollTotal: Int,
    val dieface: Int,
    val modifier: Int
)

@HiltViewModel
class SaveRollViewModel @Inject constructor() : ViewModel() {

    private val engine = RollEngine()

    private val _selectedSave = MutableStateFlow(SaveType.FORTITUDE)
    val selectedSave: StateFlow<SaveType> = _selectedSave

    private val _result = MutableStateFlow<SaveRollState?>(null)
    val result: StateFlow<SaveRollState?> = _result

    private val _rollMode = MutableStateFlow(RollMode.CHARACTER)
    val rollMode: StateFlow<RollMode> = _rollMode

    private val _manualModifier = MutableStateFlow(0)

    fun setRollMode(mode: RollMode) { _rollMode.value = mode; _result.value = null }
    fun setManualModifier(mod: Int) { _manualModifier.value = mod }

    fun selectSave(save: SaveType) { _selectedSave.value = save }

    fun rollManual(historyVm: RollHistoryViewModel? = null) {
        viewModelScope.launch {
            val modifier = _manualModifier.value
            val save = _selectedSave.value
            val result = engine.rollManualCheck(modifier)
            _result.value = SaveRollState(save, result.total, result.dieface!!, modifier)
            historyVm?.push(RollHistoryEntry(
                label = save.label,
                rollType = RollType.SAVE,
                expression = if (modifier >= 0) "+$modifier" else "$modifier",
                dieface = result.dieface!!,
                total = result.total
            ))
        }
    }

    fun roll(character: CharacterEntity?, activeBuffs: List<BuffEntity>, historyVm: RollHistoryViewModel? = null) {
        if (character == null) return
        val save = _selectedSave.value
        viewModelScope.launch {
            try {
                val manualTotals = parseSaveTotals(character.modsJson)
                val manualTotal = manualTotals[save.label]
                val result = if (manualTotal != null) {
                    engine.rollManualCheck(manualTotal)
                } else {
                    val (abilityScore, rank, itemBonus) = saveParams(character, save)
                    val buffPairs = BonusCalculator.forSave(save.appliesTo, activeBuffs)
                    engine.rollSkill(abilityScore, rank, character.level, itemBonus, buffPairs)
                }
                val dieface = result.dieface!!
                val modifier = result.total - dieface
                _result.value = SaveRollState(save, result.total, dieface, modifier)
                historyVm?.push(RollHistoryEntry(
                    label = save.label,
                    rollType = RollType.SAVE,
                    expression = if (modifier >= 0) "+$modifier" else "$modifier",
                    dieface = dieface,
                    total = result.total
                ))
            } catch (e: Exception) {
                _result.value = null
            }
        }
    }

    private fun saveParams(character: CharacterEntity, save: SaveType): Triple<Int, ProficiencyRank, Int> {
        val mods = parseModsJson(character.modsJson)
        return when (save) {
            SaveType.FORTITUDE -> Triple(character.con, character.profFortitude, mods["Fortitude"] ?: 0)
            SaveType.REFLEX    -> Triple(character.dex, character.profReflex,    mods["Reflex"]    ?: 0)
            SaveType.WILL      -> Triple(character.wis, character.profWill,      mods["Will"]      ?: 0)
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

    private fun parseSaveTotals(json: String): Map<String, Int> = try {
        val obj = JSONObject(json)
        buildMap {
            SaveType.entries.forEach { save ->
                val entry = obj.optJSONObject(save.label) ?: return@forEach
                if (entry.has("Save Total")) put(save.label, entry.getInt("Save Total"))
            }
        }
    } catch (_: Exception) { emptyMap() }
}
