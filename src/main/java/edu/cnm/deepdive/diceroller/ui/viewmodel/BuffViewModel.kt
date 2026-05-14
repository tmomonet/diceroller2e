package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.repository.BuffRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BuffViewModel @Inject constructor(
    private val buffRepo: BuffRepository
) : ViewModel() {

    private val _characterId = MutableStateFlow<Long?>(null)

    // Called by Fragments when the current character is known
    fun setCharacterId(id: Long) { _characterId.value = id }

    @OptIn(ExperimentalCoroutinesApi::class)
    val buffs: StateFlow<List<BuffEntity>> = _characterId.flatMapLatest { id ->
        if (id != null) buffRepo.getForCharacter(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addBuff(
        name: String,
        bonusType: BonusType,
        value: Int,
        appliesTo: AppliesTo,
        target: String?
    ) {
        val charId = _characterId.value ?: return
        viewModelScope.launch {
            buffRepo.insert(
                BuffEntity(
                    characterId = charId,
                    name = name,
                    bonusType = bonusType,
                    value = value,
                    appliesTo = appliesTo,
                    specificTarget = target?.takeIf { it.isNotBlank() },
                    active = true
                )
            )
        }
    }

    fun toggleActive(buff: BuffEntity) {
        viewModelScope.launch { buffRepo.toggleActive(buff.id, !buff.active) }
    }

    fun delete(buff: BuffEntity) {
        viewModelScope.launch { buffRepo.delete(buff) }
    }

    // TODO: Negative Conditions (stretch goal)
    // When conditions are added, expose:
    //   val conditions: StateFlow<List<ConditionEntry>> (or re-use buffs with value < 0)
    //   fun applyCondition(type: PredefinedCondition, severity: Int)
    //   fun decrementCondition(conditionId: Long) — for Frightened end-of-turn reduction
    //   fun clearCondition(conditionId: Long)
    // BonusCalculator.forSkill / forSave / forAttack already accept negative-value pairs, so
    // condition penalties will flow through automatically once BuffEntities exist for them.
}
