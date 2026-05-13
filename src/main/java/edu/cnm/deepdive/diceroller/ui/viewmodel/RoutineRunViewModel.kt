package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StepResult(
    val label: String,
    val attackTotal: Int?,
    val dieface: Int?,
    val regularDamage: Int,
    val critDamage: Int,
    val damageBreakdown: String,
    val isNat20: Boolean = false,
    val isNat1: Boolean = false
)

@HiltViewModel
class RoutineRunViewModel @Inject constructor(
    private val routineRepo: RoutineRepository
) : ViewModel() {

    private val engine = RollEngine()

    private val _stepResults = MutableStateFlow<List<StepResult>>(emptyList())
    val stepResults: StateFlow<List<StepResult>> = _stepResults

    private val _combinedDamage = MutableStateFlow(0)
    val combinedDamage: StateFlow<Int> = _combinedDamage

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun runRoutine(routineId: Long) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val steps = routineRepo.getStepsForRoutine(routineId).first()
                val jobs = steps.map { step ->
                    async { rollStep(step) }
                }
                val results = jobs.awaitAll()
                _stepResults.value = results
                _combinedDamage.value = results.sumOf { it.regularDamage }
            } finally {
                _loading.value = false
            }
        }
    }

    private fun rollStep(step: RoutineStepEntity): StepResult {
        return try {
            if (step.damageExpression.isBlank()) {
                return StepResult(label = step.label, attackTotal = null, dieface = null,
                    regularDamage = 0, critDamage = 0, damageBreakdown = "No expression")
            }
            val damageResult = engine.rollDamage(step.damageExpression)
            val dmg = damageResult.regular.total

            if (step.hasAttackRoll) {
                val attackResult = engine.rollManualCheck(step.mapPenalty)
                val isNat20 = AcBandClassifier.isNat20(attackResult.dieface ?: 0)
                StepResult(
                    label = step.label,
                    attackTotal = attackResult.total,
                    dieface = attackResult.dieface,
                    regularDamage = dmg,
                    critDamage = dmg * 2,
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" },
                    isNat20 = isNat20,
                    isNat1 = AcBandClassifier.isNat1(attackResult.dieface ?: 0)
                )
            } else {
                StepResult(
                    label = step.label,
                    attackTotal = null,
                    dieface = null,
                    regularDamage = dmg,
                    critDamage = dmg * 2,
                    damageBreakdown = damageResult.regular.terms
                        .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
                )
            }
        } catch (e: Exception) {
            StepResult(label = step.label, attackTotal = null, dieface = null,
                regularDamage = 0, critDamage = 0, damageBreakdown = "Error: ${e.message}")
        }
    }
}
