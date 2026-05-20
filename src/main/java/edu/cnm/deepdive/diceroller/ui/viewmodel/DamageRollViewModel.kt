package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.DamageExpressionBuilder
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.model.RollMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DamageRollState(
    val expression: String,
    val regular: Int,
    val critTotal: Int,
    val breakdown: String
)

@HiltViewModel
class DamageRollViewModel @Inject constructor() : ViewModel() {

    private val engine = RollEngine()

    private val _selectedWeapon = MutableStateFlow<WeaponEntity?>(null)
    val selectedWeapon: StateFlow<WeaponEntity?> = _selectedWeapon

    private val _customExpression = MutableStateFlow("")
    val customExpression: StateFlow<String> = _customExpression

    private val _result = MutableStateFlow<DamageRollState?>(null)
    val result: StateFlow<DamageRollState?> = _result

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _rollMode = MutableStateFlow(RollMode.CHARACTER)
    val rollMode: StateFlow<RollMode> = _rollMode

    fun setRollMode(mode: RollMode) {
        _rollMode.value = mode
        _result.value = null
        _error.value = null
        if (mode == RollMode.MANUAL) _selectedWeapon.value = null
    }

    fun selectWeapon(weapon: WeaponEntity?) { _selectedWeapon.value = weapon }
    fun setCustomExpression(expr: String) { _customExpression.value = expr }

    fun roll(historyVm: RollHistoryViewModel? = null) {
        val weapon = _selectedWeapon.value
        val expr = if (weapon != null) {
            DamageExpressionBuilder.buildWeaponExpression(weapon)
        } else {
            _customExpression.value.trim()
        }
        if (expr.isEmpty()) { _error.value = "Enter a damage expression"; return }
        viewModelScope.launch {
            try {
                val result = engine.rollDamage(expr, weapon?.damageType ?: "")
                _error.value = null
                _result.value = DamageRollState(
                    expression = expr,
                    regular = result.regular.total,
                    critTotal = result.critTotal,
                    breakdown = result.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
                )
                val label = weapon?.displayName?.let { "Damage: $it" } ?: "Damage: $expr"
                historyVm?.push(RollHistoryEntry(
                    label = label,
                    rollType = RollType.DAMAGE,
                    expression = expr,
                    dieface = 0,
                    total = result.regular.total,
                    damage = result.regular.total
                ))
            } catch (e: Exception) {
                _error.value = "Invalid expression: ${e.message}"
            }
        }
    }
}
