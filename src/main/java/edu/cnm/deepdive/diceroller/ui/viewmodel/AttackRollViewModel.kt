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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AttackRollState(
    val rollTotal: Int,
    val dieface: Int,
    val totalModifier: Int,
    val weapon: WeaponEntity,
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

    fun selectWeapon(weapon: WeaponEntity) { _selectedWeapon.value = weapon }

    fun roll(activeBuffs: List<BuffEntity>) {
        val weapon = _selectedWeapon.value ?: return
        viewModelScope.launch {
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
        }
    }
}
