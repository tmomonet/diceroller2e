package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.model.RollHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class RollHistoryViewModel @Inject constructor() : ViewModel() {

    private val buffer = ArrayDeque<RollHistoryEntry>(CAPACITY)

    private val _entries = MutableStateFlow<List<RollHistoryEntry>>(emptyList())
    val entries: StateFlow<List<RollHistoryEntry>> = _entries

    fun push(entry: RollHistoryEntry) {
        if (buffer.size >= CAPACITY) buffer.removeFirst()
        buffer.addLast(entry)
        _entries.value = buffer.reversed()
    }

    fun clear() {
        buffer.clear()
        _entries.value = emptyList()
    }

    companion object {
        private const val CAPACITY = 15
    }
}
