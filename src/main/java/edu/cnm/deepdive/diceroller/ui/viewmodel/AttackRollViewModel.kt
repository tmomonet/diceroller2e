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
import edu.cnm.deepdive.diceroller.domain.formula.Pf2eFormulas
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AttackRollState(
    val rollTotal: Int,
    val dieface: Int,
    val totalModifier: Int,
    val weapon: WeaponEntity?,
    val regularDamage: Int,
    val critDamage: Int,
    val isNat20: Boolean,
    val isNat1: Boolean,
    val damageBreakdown: String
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

    private val _manualBonus = MutableStateFlow(0)
    private val _manualDamageExpr = MutableStateFlow("")

    fun selectWeapon(weapon: WeaponEntity) { _selectedWeapon.value = weapon }

    fun setRollMode(mode: RollMode) {
        _rollMode.value = mode
        _result.value = null
        _error.value = null
    }

    fun setManualBonus(bonus: Int) { _manualBonus.value = bonus }
    fun setManualDamageExpr(expr: String) { _manualDamageExpr.value = expr }

    fun roll(activeBuffs: List<BuffEntity>) {
        val weapon = _selectedWeapon.value ?: return
        viewModelScope.launch {
            try {
                _error.value = null
                val attackBuffs = BonusCalculator.forAttacks(activeBuffs)
                val attackResult = engine.rollAttack(weapon, attackBuffs)

                val damageExpr = DamageExpressionBuilder.buildWeaponExpression(weapon)
                val damageBuffs = BonusCalculator.forDamage(activeBuffs)
                val damageResult = engine.rollDamage(damageExpr, weapon.damageType)
                val buffedDamage = damageResult.regular.total + Pf2eFormulas.buffStack(damageBuffs)

                _result.value = AttackRollState(
                    rollTotal = attackResult.rollResult.total,
                    dieface = attackResult.rollResult.dieface!!,
                    totalModifier = attackResult.totalModifier,
                    weapon = weapon,
                    regularDamage = buffedDamage,
                    critDamage = buffedDamage * 2,
                    isNat20 = AcBandClassifier.isNat20(attackResult.rollResult.dieface),
                    isNat1 = AcBandClassifier.isNat1(attackResult.rollResult.dieface),
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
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
                val bonus = _manualBonus.value
                val attackResult = engine.rollManualCheck(bonus)
                val damageResult = engine.rollDamage(expr)
                val dmg = damageResult.regular.total
                _error.value = null
                _result.value = AttackRollState(
                    rollTotal = attackResult.total,
                    dieface = attackResult.dieface!!,
                    totalModifier = bonus,
                    weapon = null,
                    regularDamage = dmg,
                    critDamage = dmg * 2,
                    isNat20 = AcBandClassifier.isNat20(attackResult.dieface),
                    isNat1 = AcBandClassifier.isNat1(attackResult.dieface),
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
                )
            } catch (e: Exception) {
                _error.value = "Roll failed: ${e.message}"
            }
        }
    }
}
