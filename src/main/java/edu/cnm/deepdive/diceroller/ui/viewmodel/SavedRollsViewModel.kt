package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.RollType
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import edu.cnm.deepdive.diceroller.domain.repository.RollRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedRollsViewModel @Inject constructor(
    private val rollRepo: RollRepository
) : ViewModel() {

    private val engine = RollEngine()

    private val _characterId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val rolls: StateFlow<List<SavedRollEntity>> = _characterId.flatMapLatest { cid ->
        if (cid != null) rollRepo.getForCharacter(cid) else rollRepo.getAll()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _lastResult = MutableStateFlow<String?>(null)
    val lastResult: StateFlow<String?> = _lastResult

    fun setCharacterId(id: Long?) { _characterId.value = id }

    fun rollSaved(savedRoll: SavedRollEntity, historyVm: RollHistoryViewModel? = null) {
        viewModelScope.launch {
            try {
                val result = engine.rollDamage(savedRoll.expression)
                _lastResult.value = "${savedRoll.name}: ${result.regular.total}"
                historyVm?.push(
                    RollHistoryEntry(
                        label = "Saved: ${savedRoll.name}",
                        rollType = savedRoll.rollType,
                        expression = savedRoll.expression,
                        dieface = 0,
                        total = result.regular.total
                    )
                )
            } catch (e: Exception) {
                _lastResult.value = "Error: ${e.message}"
            }
        }
    }

    fun insert(roll: SavedRollEntity) {
        viewModelScope.launch { rollRepo.insert(roll) }
    }

    fun update(roll: SavedRollEntity) {
        viewModelScope.launch { rollRepo.update(roll) }
    }

    fun delete(roll: SavedRollEntity) {
        viewModelScope.launch { rollRepo.delete(roll) }
    }
}
