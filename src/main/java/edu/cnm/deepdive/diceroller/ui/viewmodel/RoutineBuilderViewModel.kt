package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.enums.StepTemplate
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import edu.cnm.deepdive.diceroller.domain.weapon.PropertyRune
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject

data class StepDraft(
    val draftId: Long = System.nanoTime(),
    val label: String = "",
    val stepTemplate: StepTemplate = StepTemplate.ATTACK_DAMAGE,
    val mapPenalty: Int = 0,
    val weaponId: Long? = null,
    val damageExpression: String = "",
    val critDamageExpression: String = "",
    val targetAc: Int? = null,
    val saveDc: Int? = null,
    val isAgile: Boolean = false,
    val deadlyDie: String = "",
    val fatalDie: String = "",
    val numDice: Int = 1,
    val attackBonusOverride: Int? = null,
    val selectedRunes: Set<PropertyRune> = emptySet()
)

@HiltViewModel
class RoutineBuilderViewModel @Inject constructor(
    private val routineRepo: RoutineRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description

    private val _steps = MutableStateFlow<List<StepDraft>>(emptyList())
    val steps: StateFlow<List<StepDraft>> = _steps

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved

    private var editingRoutineId: Long? = null

    fun setName(n: String) { _name.value = n }
    fun setDescription(d: String) { _description.value = d }

    fun loadRoutine(routineId: Long) {
        if (routineId == 0L) return
        editingRoutineId = routineId
        viewModelScope.launch {
            val steps = routineRepo.getStepsForRoutine(routineId).first()
            _steps.value = steps.map { s ->
                StepDraft(
                    draftId = s.id,
                    label = s.label,
                    stepTemplate = parseTemplate(s.stepTemplate),
                    mapPenalty = s.mapPenalty,
                    weaponId = s.weaponId,
                    damageExpression = s.damageExpression,
                    critDamageExpression = s.critDamageExpression,
                    targetAc = s.targetAc,
                    saveDc = s.saveDc,
                    isAgile = s.agile,
                    deadlyDie = s.deadlyDie,
                    fatalDie = s.fatalDie,
                    numDice = s.numDice,
                    attackBonusOverride = s.attackBonusOverride,
                    selectedRunes = parseRuneJson(s.runeJson)
                )
            }
            val routine = routineRepo.getAll().first().find { it.id == routineId }
            if (routine != null) {
                _name.value = routine.name
                _description.value = routine.description ?: ""
            }
        }
    }

    fun addStep() {
        _steps.value = _steps.value + StepDraft(label = "Step ${_steps.value.size + 1}")
    }

    fun removeStep(index: Int) {
        _steps.value = _steps.value.toMutableList().also { it.removeAt(index) }
    }

    fun updateStep(index: Int, draft: StepDraft) {
        _steps.value = _steps.value.toMutableList().also { it[index] = draft }
    }

    fun save(characterId: Long?) {
        viewModelScope.launch {
            val existingId = editingRoutineId
            val routineId = if (existingId != null) {
                routineRepo.update(RoutineEntity(
                    id = existingId,
                    name = _name.value.trim(),
                    description = _description.value.trim().ifBlank { null },
                    characterId = characterId
                ))
                routineRepo.deleteStepsForRoutine(existingId)
                existingId
            } else {
                routineRepo.insert(RoutineEntity(
                    name = _name.value.trim(),
                    description = _description.value.trim().ifBlank { null },
                    characterId = characterId
                ))
            }
            val steps = _steps.value.mapIndexed { i, draft ->
                RoutineStepEntity(
                    routineId = routineId,
                    stepOrder = i,
                    label = draft.label,
                    hasAttackRoll = draft.stepTemplate != StepTemplate.BASIC_SAVE,
                    mapPenalty = draft.mapPenalty,
                    agile = draft.isAgile,
                    attackBonusOverride = draft.attackBonusOverride,
                    weaponId = draft.weaponId,
                    damageExpression = draft.damageExpression,
                    critDamageExpression = draft.critDamageExpression,
                    stepTemplate = draft.stepTemplate.name,
                    targetAc = draft.targetAc,
                    saveDc = draft.saveDc,
                    deadlyDie = draft.deadlyDie,
                    fatalDie = draft.fatalDie,
                    numDice = draft.numDice,
                    runeJson = serializeRunes(draft.selectedRunes)
                )
            }
            routineRepo.insertSteps(steps)
            _saved.value = true
        }
    }

    fun resetSaved() { _saved.value = false }

    private fun parseTemplate(raw: String) =
        try { StepTemplate.valueOf(raw) } catch (e: Exception) { StepTemplate.ATTACK_DAMAGE }

    private fun parseRuneJson(json: String): Set<PropertyRune> {
        if (json.isBlank() || json == "[]") return emptySet()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { idx ->
                try { PropertyRune.valueOf(arr.getString(idx)) } catch (e: Exception) { null }
            }.toSet()
        } catch (e: Exception) { emptySet() }
    }

    private fun serializeRunes(runes: Set<PropertyRune>): String =
        runes.filter { it.hasDamage }
            .joinToString(",", "[", "]") { "\"${it.name}\"" }
}
