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

    fun selectSave(save: SaveType) { _selectedSave.value = save }

    fun roll(character: CharacterEntity, activeBuffs: List<BuffEntity>) {
        val save = _selectedSave.value
        viewModelScope.launch {
            val (abilityScore, rank, itemBonus) = saveParams(character, save)
            val buffPairs = BonusCalculator.forSave(save.appliesTo, activeBuffs)
            val result = engine.rollSkill(abilityScore, rank, character.level, itemBonus, buffPairs)
            _result.value = SaveRollState(save, result.total, result.dieface!!, result.total - result.dieface)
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
}
