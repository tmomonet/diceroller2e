package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import edu.cnm.deepdive.diceroller.domain.engine.BonusCalculator
import edu.cnm.deepdive.diceroller.domain.engine.DamageExpressionBuilder
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.engine.WeaponTraitLookup
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.formula.Pf2eFormulas
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class AttackRollState(
    val rollTotal: Int,
    val dieface: Int,
    val totalModifier: Int,
    val weapon: WeaponEntity?,
    val regularDamage: Int,
    val critDamage: Int,
    val isNat20: Boolean,
    val isNat1: Boolean,
    val damageBreakdown: String,
    val critBreakdown: String = ""
)

@HiltViewModel
class AttackRollViewModel @Inject constructor() : ViewModel() {

    private val engine = RollEngine()

    private val _selectedWeapon = MutableStateFlow<WeaponEntity?>(null)
    val selectedWeapon: StateFlow<WeaponEntity?> = _selectedWeapon

    private val _result = MutableStateFlow<AttackRollState?>(null)
    val result: StateFlow<AttackRollState?> = _result

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _rollMode = MutableStateFlow(RollMode.CHARACTER)
    val rollMode: StateFlow<RollMode> = _rollMode

    private val _strikeCount = MutableStateFlow(0)
    val strikeCount: StateFlow<Int> = _strikeCount

    private val _manualBonus = MutableStateFlow(0)
    private val _manualDamageExpr = MutableStateFlow("")

    private val _extraRunes = MutableStateFlow<Set<PropertyRune>>(emptySet())
    val extraRunes: StateFlow<Set<PropertyRune>> = _extraRunes

    fun toggleExtraRune(rune: PropertyRune, selected: Boolean) {
        _extraRunes.value = _extraRunes.value.toMutableSet().apply {
            if (selected) add(rune) else remove(rune)
        }
    }

    fun setExtraRunes(runes: Set<PropertyRune>) { _extraRunes.value = runes }

    fun selectWeapon(weapon: WeaponEntity) {
        _selectedWeapon.value = patchTraits(weapon)
        _strikeCount.value = 0
    }

    private fun patchTraits(weapon: WeaponEntity): WeaponEntity {
        if (weapon.deadlyDie.isNotEmpty() || weapon.fatalDie.isNotEmpty()) return weapon
        val lookup = WeaponTraitLookup.traitsFor(weapon.name) ?: return weapon
        return weapon.copy(deadlyDie = lookup.first, fatalDie = lookup.second)
    }

    fun setRollMode(mode: RollMode) {
        _rollMode.value = mode
        _result.value = null
        _error.value = null
    }

    fun setManualBonus(bonus: Int) { _manualBonus.value = bonus }
    fun setManualDamageExpr(expr: String) { _manualDamageExpr.value = expr }

    fun setStrikeCount(count: Int) { _strikeCount.value = count.coerceIn(0, 2) }

    private fun mapPenalty(weapon: WeaponEntity?): Int {
        val isAgile = weapon?.isAgile ?: false
        return when (_strikeCount.value) {
            1 -> if (isAgile) -4 else -5
            2 -> if (isAgile) -8 else -10
            else -> 0
        }
    }

    fun roll(activeBuffs: List<BuffEntity>, historyVm: RollHistoryViewModel? = null) {
        val weapon = _selectedWeapon.value ?: return
        viewModelScope.launch {
            try {
                _error.value = null
                val attackBuffs = BonusCalculator.forAttacks(activeBuffs)
                val mapBonus = mapPenalty(weapon)
                val attackResult = engine.rollAttack(weapon, attackBuffs, extraBonus = mapBonus)

                val baseExpr = DamageExpressionBuilder.buildWeaponExpression(weapon)
                val extraRunePart = _extraRunes.value
                    .filter { it.hasDamage }
                    .joinToString("+") { "${it.diceExpr}(${it.damageTag})" }
                val damageExpr = if (extraRunePart.isNotEmpty()) "$baseExpr+$extraRunePart" else baseExpr
                val damageBuffs = BonusCalculator.forDamage(activeBuffs)
                val damageResult = engine.rollDamage(damageExpr, weapon.damageType)
                val buffedDamage = damageResult.regular.total + Pf2eFormulas.buffStack(damageBuffs)

                val isNat20 = AcBandClassifier.isNat20(attackResult.rollResult.dieface ?: 0)
                val critInfo = computeCritDamage(weapon, buffedDamage, isNat20)

                _result.value = AttackRollState(
                    rollTotal = attackResult.rollResult.total,
                    dieface = attackResult.rollResult.dieface ?: 0,
                    totalModifier = attackResult.totalModifier,
                    weapon = weapon,
                    regularDamage = buffedDamage,
                    critDamage = critInfo.first,
                    isNat20 = isNat20,
                    isNat1 = AcBandClassifier.isNat1(attackResult.rollResult.dieface ?: 0),
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" },
                    critBreakdown = critInfo.second
                )
                historyVm?.push(
                    RollHistoryEntry(
                        label = "Attack: ${weapon.displayName}" + if (mapBonus != 0) " (MAP $mapBonus)" else "",
                        rollType = RollType.ATTACK,
                        expression = "+${weapon.totalAttackBonus}",
                        dieface = attackResult.rollResult.dieface ?: 0,
                        total = attackResult.rollResult.total,
                        damage = buffedDamage
                    )
                )
            } catch (e: Exception) {
                _error.value = "Roll failed: ${e.message}"
            }
        }
    }

    fun rollManual() {
        val expr = _manualDamageExpr.value.trim()
        if (expr.isEmpty()) { _error.value = "Enter a damage expression"; return }
        viewModelScope.launch {
            try {
                val bonus = _manualBonus.value + mapPenalty(null)
                val attackResult = engine.rollManualCheck(bonus)
                val damageResult = engine.rollDamage(expr)
                val dmg = damageResult.regular.total
                val isNat20 = AcBandClassifier.isNat20(attackResult.dieface ?: 0)
                _error.value = null
                _result.value = AttackRollState(
                    rollTotal = attackResult.total,
                    dieface = attackResult.dieface ?: 0,
                    totalModifier = bonus,
                    weapon = null,
                    regularDamage = dmg,
                    critDamage = dmg * 2,
                    isNat20 = isNat20,
                    isNat1 = AcBandClassifier.isNat1(attackResult.dieface ?: 0),
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
                )
            } catch (e: Exception) {
                _error.value = "Roll failed: ${e.message}"
            }
        }
    }

    private fun computeCritDamage(weapon: WeaponEntity, regularDamage: Int, @Suppress("UNUSED_PARAMETER") isNat20: Boolean): Pair<Int, String> {
        val fatalDieStr = weapon.fatalDie
        val deadlyDieStr = weapon.deadlyDie

        return when {
            fatalDieStr.isNotBlank() -> {
                val fatalFaces = parseDieFaces(fatalDieStr)
                // Replace all weapon dice with fatal die, double, then add one extra fatal die
                val fatalBase = (1..weapon.numDice).sumOf { rollDie(fatalFaces) }
                val doubled = (fatalBase + weapon.damageBonus) * 2
                val extraFatal = rollDie(fatalFaces)
                Pair(doubled + extraFatal, "Fatal ${fatalDieStr}: ${doubled}+${extraFatal}extra")
            }
            deadlyDieStr.isNotBlank() -> {
                val deadlyFaces = parseDieFaces(deadlyDieStr)
                val deadlyCount = deadlyDiceCount(weapon.numDice)
                val deadlyBonus = (1..deadlyCount).sumOf { rollDie(deadlyFaces) }
                val base = regularDamage * 2
                Pair(base + deadlyBonus, "Deadly ${deadlyDieStr}×$deadlyCount: $deadlyBonus")
            }
            else -> Pair(regularDamage * 2, "")
        }
    }

    private fun deadlyDiceCount(numDice: Int): Int = when {
        numDice >= 4 -> 3
        numDice == 3 -> 2
        else -> 1
    }

    private fun parseDieFaces(dieStr: String): Int =
        dieStr.removePrefix("d").removePrefix("D").toIntOrNull() ?: 6

    private fun rollDie(faces: Int): Int = Random.nextInt(1, faces + 1)
}
