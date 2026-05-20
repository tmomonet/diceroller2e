package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.HeightenRule
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.engine.HeightenResolver
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.HeightenType
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.domain.repository.SpellRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject

data class SpellRollState(
    val spellName: String,
    val castLevel: Int,
    val expression: String,
    val regular: Int,
    val critTotal: Int,
    val isBasicSave: Boolean,
    val savingThrow: String?,
    val spellDc: Int = 0
)

@HiltViewModel
class SpellRollViewModel @Inject constructor(
    private val spellRepo: SpellRepository
) : ViewModel() {

    private val engine = RollEngine()

    private val _selectedCaster = MutableStateFlow<SpellCasterEntity?>(null)
    val selectedCaster: StateFlow<SpellCasterEntity?> = _selectedCaster

    @OptIn(ExperimentalCoroutinesApi::class)
    val spells: StateFlow<List<SpellEntity>> = _selectedCaster.flatMapLatest { caster ->
        if (caster != null) spellRepo.getSpellsForCaster(caster.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _selectedSpell = MutableStateFlow<SpellEntity?>(null)
    val selectedSpell: StateFlow<SpellEntity?> = _selectedSpell

    private val _castLevel = MutableStateFlow(1)
    val castLevel: StateFlow<Int> = _castLevel

    private val _result = MutableStateFlow<SpellRollState?>(null)
    val result: StateFlow<SpellRollState?> = _result

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _rollMode = MutableStateFlow(RollMode.CHARACTER)
    val rollMode: StateFlow<RollMode> = _rollMode

    private val _manualDamageExpr = MutableStateFlow("")
    private val _manualCastLevel = MutableStateFlow(1)

    private val _strikeCount = MutableStateFlow(0)
    val strikeCount: StateFlow<Int> = _strikeCount

    private val _spellDc = MutableStateFlow(0)
    val spellDc: StateFlow<Int> = _spellDc

    private var cachedCharacter: CharacterEntity? = null

    fun incrementStrike() { if (_strikeCount.value < 2) _strikeCount.value++ }
    fun resetStrikeCount() { _strikeCount.value = 0 }

    fun setRollMode(mode: RollMode) { _rollMode.value = mode; _result.value = null; _error.value = null }
    fun setManualDamageExpr(expr: String) { _manualDamageExpr.value = expr }
    fun setManualCastLevel(level: Int) { _manualCastLevel.value = level }
    fun setSpellDc(dc: Int) { _spellDc.value = dc }

    fun setCharacter(character: CharacterEntity?) {
        cachedCharacter = character
        recomputeDc()
    }

    private fun recomputeDc() {
        val char = cachedCharacter ?: return
        val caster = _selectedCaster.value ?: return
        val score = when (caster.ability.lowercase()) {
            "str" -> char.str
            "dex" -> char.dex
            "con" -> char.con
            "int" -> char.intelligence
            "wis" -> char.wis
            "cha" -> char.cha
            else -> 10
        }
        val abilityMod = (score - 10) / 2
        _spellDc.value = 10 + caster.proficiencyRank.totalBonus(char.level) + abilityMod
    }

    fun rollManual() {
        val expr = _manualDamageExpr.value.trim()
        if (expr.isEmpty()) { _error.value = "Enter a damage expression"; return }
        viewModelScope.launch {
            try {
                val result = engine.rollDamage(expr)
                _error.value = null
                _result.value = SpellRollState(
                    spellName = "Manual",
                    castLevel = _manualCastLevel.value,
                    expression = expr,
                    regular = result.regular.total,
                    critTotal = result.critTotal,
                    isBasicSave = false,
                    savingThrow = null
                )
            } catch (e: Exception) {
                _error.value = "Invalid expression: ${e.message}"
            }
        }
    }

    fun selectCaster(caster: SpellCasterEntity) {
        _selectedCaster.value = caster
        _selectedSpell.value = null
        recomputeDc()
    }

    fun selectSpell(spell: SpellEntity) {
        _selectedSpell.value = spell
        _castLevel.value = spell.spellLevel
    }

    fun setCastLevel(level: Int) { _castLevel.value = level }

    fun roll(historyVm: RollHistoryViewModel? = null) {
        val spell = _selectedSpell.value ?: return
        viewModelScope.launch {
            try {
                val baseExpr = spell.baseDamageExpression
                if (baseExpr == null) {
                    _error.value = "No damage expression — enrich this spell via aonprd.com first."
                    return@launch
                }
                val rules = parseHeightenRules(spell.heightenRulesJson)
                val baseLevel = (spell.baseSpellLevel ?: spell.spellLevel).coerceAtLeast(1)
                val resolved = HeightenResolver.resolve(baseExpr, rules, baseLevel, _castLevel.value) ?: baseExpr
                val result = engine.rollDamage(resolved)
                _error.value = null
                _result.value = SpellRollState(
                    spellName = spell.name,
                    castLevel = _castLevel.value,
                    expression = resolved,
                    regular = result.regular.total,
                    critTotal = result.critTotal,
                    isBasicSave = spell.isBasicSave,
                    savingThrow = spell.savingThrow,
                    spellDc = _spellDc.value
                )
                historyVm?.push(
                    RollHistoryEntry(
                        label = "Spell: ${spell.name} (lv ${_castLevel.value})",
                        rollType = RollType.DAMAGE,
                        expression = resolved,
                        dieface = 0,
                        total = result.regular.total,
                        damage = result.regular.total
                    )
                )
            } catch (e: Exception) {
                _error.value = "Roll failed: ${e.message}"
            }
        }
    }

    private fun parseHeightenRules(json: String?): List<HeightenRule> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val typeStr = obj.optString("type") ?: return@mapNotNull null
                val type = try { HeightenType.valueOf(typeStr) } catch (_: Exception) { return@mapNotNull null }
                HeightenRule(
                    type = type,
                    levelInterval = obj.optInt("levelInterval", 0).takeIf { it > 0 },
                    atLevel = obj.optInt("atLevel", 0).takeIf { it > 0 },
                    additionalDamage = obj.optString("additionalDamage").takeIf { it.isNotBlank() },
                    rawText = obj.optString("rawText", "")
                )
            }
        } catch (_: Exception) { emptyList() }
    }
}
