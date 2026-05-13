package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StepDraft(
    val label: String = "",
    val hasAttackRoll: Boolean = true,
    val mapPenalty: Int = 0,
    val weaponId: Long? = null,
    val damageExpression: String = "",
    val critDamageExpression: String = ""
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

    fun setName(n: String) { _name.value = n }
    fun setDescription(d: String) { _description.value = d }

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
        val routine = RoutineEntity(name = _name.value.trim(), description = _description.value.trim().ifBlank { null }, characterId = characterId)
        viewModelScope.launch {
            val routineId = routineRepo.insert(routine)
            val steps = _steps.value.mapIndexed { i, draft ->
                RoutineStepEntity(
                    routineId = routineId,
                    stepOrder = i,
                    label = draft.label,
                    hasAttackRoll = draft.hasAttackRoll,
                    mapPenalty = draft.mapPenalty,
                    agile = false,
                    weaponId = draft.weaponId,
                    damageExpression = draft.damageExpression,
                    critDamageExpression = draft.critDamageExpression
                )
            }
            routineRepo.insertSteps(steps)
            _saved.value = true
        }
    }

    fun resetSaved() { _saved.value = false }
}
