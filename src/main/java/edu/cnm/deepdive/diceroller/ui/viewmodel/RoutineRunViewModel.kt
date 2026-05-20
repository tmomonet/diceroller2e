package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.engine.AcBand
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.StepTemplate
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import org.json.JSONArray
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random
import javax.inject.Inject

data class StepResult(
    val label: String,
    val template: StepTemplate,
    val targetAc: Int? = null,
    val saveDc: Int? = null,
    val attackTotal: Int? = null,
    val dieface: Int? = null,
    val determinedBand: AcBand? = null,   // non-null when targetAc was set
    val baseDamage: Int = 0,              // raw rolled damage before band modifier
    val regularDamage: Int = 0,           // used for combined total
    val critDamage: Int = 0,
    val halfDamage: Int = 0,
    val damageBreakdown: String = "",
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

    private val _startingStrike = MutableStateFlow(0)

    fun setStartingStrike(count: Int) { _startingStrike.value = count.coerceIn(0, 2) }

    private fun startingMapOffset(isAgile: Boolean): Int = when (_startingStrike.value) {
        1 -> if (isAgile) -4 else -5
        2 -> if (isAgile) -8 else -10
        else -> 0
    }

    fun runRoutine(routineId: Long) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val steps = routineRepo.getStepsForRoutine(routineId).first()
                val jobs = steps.map { step -> async { rollStep(step) } }
                val results = jobs.awaitAll()
                _stepResults.value = results
                _combinedDamage.value = results.sumOf { it.regularDamage }
            } finally {
                _loading.value = false
            }
        }
    }

    private fun rollStep(step: RoutineStepEntity): StepResult {
        val template = try { StepTemplate.valueOf(step.stepTemplate) } catch (e: Exception) { StepTemplate.ATTACK_DAMAGE }
        return try {
            when (template) {
                StepTemplate.ATTACK_DAMAGE -> rollAttackDamage(step, template)
                StepTemplate.SKILL_CHECK   -> rollSkillCheck(step, template)
                StepTemplate.BASIC_SAVE    -> rollBasicSave(step, template)
            }
        } catch (e: Exception) {
            StepResult(label = step.label, template = template, damageBreakdown = "Error: ${e.message}")
        }
    }

    private fun rollAttackDamage(step: RoutineStepEntity, template: StepTemplate): StepResult {
        val attackBonus = step.attackBonusOverride ?: 0
        val attackResult = engine.rollManualCheck(step.mapPenalty + attackBonus + startingMapOffset(step.agile))
        val dieface = attackResult.dieface ?: 0
        val isNat20 = AcBandClassifier.isNat20(dieface)
        val isNat1  = AcBandClassifier.isNat1(dieface)

        // Classify band if AC is set, applying PF2e nat20/nat1 degree shift.
        val band = step.targetAc?.let { ac ->
            var b = AcBandClassifier.classify(attackResult.total, ac)
            if (isNat20) b = b.upgraded()
            if (isNat1)  b = b.downgraded()
            b
        }

        val fullExpr = buildFullExpression(step.damageExpression, step.runeJson)
        val damageResult = if (fullExpr.isNotBlank()) engine.rollDamage(fullExpr) else null
        val base = damageResult?.regular?.total ?: 0
        val breakdown = damageResult?.regular?.terms
            ?.joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
            ?: "No expression"

        val crit = computeRoutineCritDamage(step, base)
        val actual = when (band) {
            AcBand.CRIT_SUCCESS -> crit
            AcBand.SUCCESS      -> base
            AcBand.FAILURE,
            AcBand.CRIT_FAILURE -> 0
            null                -> base   // AC unknown — assume hit for combined total
        }

        return StepResult(
            label = step.label,
            template = template,
            targetAc = step.targetAc,
            attackTotal = attackResult.total,
            dieface = dieface,
            determinedBand = band,
            baseDamage = base,
            regularDamage = actual,
            critDamage = crit,
            halfDamage = base / 2,
            damageBreakdown = breakdown,
            isNat20 = isNat20,
            isNat1 = isNat1
        )
    }

    private fun rollSkillCheck(step: RoutineStepEntity, template: StepTemplate): StepResult {
        val result = engine.rollManualCheck(step.mapPenalty)
        return StepResult(
            label = step.label,
            template = template,
            attackTotal = result.total,
            dieface = result.dieface,
            isNat20 = AcBandClassifier.isNat20(result.dieface ?: 0),
            isNat1  = AcBandClassifier.isNat1(result.dieface ?: 0)
        )
    }

    private fun rollBasicSave(step: RoutineStepEntity, template: StepTemplate): StepResult {
        val fullExpr = buildFullExpression(step.damageExpression, step.runeJson)
        if (fullExpr.isBlank()) return StepResult(
            label = step.label, template = template, saveDc = step.saveDc,
            damageBreakdown = "No expression"
        )
        val damageResult = engine.rollDamage(fullExpr)
        val base = damageResult.regular.total
        val breakdown = damageResult.regular.terms
            .joinToString(" + ") { "${it.expression}=[${it.rolls.joinToString(",")}]" }
        return StepResult(
            label = step.label,
            template = template,
            saveDc = step.saveDc,
            baseDamage = base,
            regularDamage = base,
            critDamage = base * 2,
            halfDamage = base / 2,
            damageBreakdown = breakdown
        )
    }

    private fun computeRoutineCritDamage(step: RoutineStepEntity, regularDamage: Int): Int {
        val fatalStr  = step.fatalDie
        val deadlyStr = step.deadlyDie
        return when {
            fatalStr.isNotBlank() -> {
                val faces = parseDieFaces(fatalStr)
                // Re-roll all weapon dice with the fatal die size, double, then add 1 extra (not doubled).
                // Note: damageBonus is embedded in damageExpression and already reflected in regularDamage;
                // we approximate here by rolling fresh fatal dice without the bonus to avoid double-counting.
                val fatalBase = (1..step.numDice).sumOf { rollDie(faces) }
                fatalBase * 2 + rollDie(faces)
            }
            deadlyStr.isNotBlank() -> {
                val faces = parseDieFaces(deadlyStr)
                val count = deadlyDiceCount(step.numDice)
                regularDamage * 2 + (1..count).sumOf { rollDie(faces) }
            }
            else -> regularDamage * 2
        }
    }

    private fun deadlyDiceCount(numDice: Int): Int = when {
        numDice >= 4 -> 3
        numDice == 3 -> 2
        else         -> 1
    }

    private fun parseDieFaces(s: String) =
        s.removePrefix("d").removePrefix("D").toIntOrNull() ?: 6

    private fun rollDie(faces: Int) = Random.nextInt(1, faces + 1)

    private fun buildFullExpression(base: String, runeJson: String): String {
        if (runeJson.isBlank() || runeJson == "[]") return base
        val extra = try {
            val arr = JSONArray(runeJson)
            (0 until arr.length()).mapNotNull { idx ->
                try {
                    val rune = PropertyRune.valueOf(arr.getString(idx))
                    if (rune.hasDamage) "${rune.diceExpr}(${rune.damageTag})" else null
                } catch (e: Exception) { null }
            }.joinToString("+")
        } catch (e: Exception) { "" }
        return if (extra.isEmpty()) base else if (base.isBlank()) extra else "$base+$extra"
    }

    // PF2e §2: nat 20 upgrades one degree, nat 1 downgrades one degree.
    private fun AcBand.upgraded(): AcBand = when (this) {
        AcBand.CRIT_FAILURE -> AcBand.FAILURE
        AcBand.FAILURE      -> AcBand.SUCCESS
        AcBand.SUCCESS      -> AcBand.CRIT_SUCCESS
        AcBand.CRIT_SUCCESS -> AcBand.CRIT_SUCCESS
    }

    private fun AcBand.downgraded(): AcBand = when (this) {
        AcBand.CRIT_SUCCESS -> AcBand.SUCCESS
        AcBand.SUCCESS      -> AcBand.FAILURE
        AcBand.FAILURE      -> AcBand.CRIT_FAILURE
        AcBand.CRIT_FAILURE -> AcBand.CRIT_FAILURE
    }
}
