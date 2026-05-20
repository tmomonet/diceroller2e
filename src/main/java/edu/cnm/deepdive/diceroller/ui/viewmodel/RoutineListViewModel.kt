package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutineListViewModel @Inject constructor(
    private val routineRepo: RoutineRepository
) : ViewModel() {

    val routines: StateFlow<List<RoutineEntity>> = routineRepo.getAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun delete(routine: RoutineEntity) {
        viewModelScope.launch { routineRepo.delete(routine) }
    }
}
