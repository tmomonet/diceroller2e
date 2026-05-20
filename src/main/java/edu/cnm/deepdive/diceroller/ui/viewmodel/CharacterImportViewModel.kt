package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.data.pathbuilder.ImportMapper
import edu.cnm.deepdive.diceroller.data.pathbuilder.PendingImport
import edu.cnm.deepdive.diceroller.domain.repository.CharacterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ImportPreview(
    val name: String,
    val className: String,
    val level: Int,
    val weaponCount: Int,
    val casterCount: Int
)

@HiltViewModel
class CharacterImportViewModel @Inject constructor(
    private val characterRepo: CharacterRepository
) : ViewModel() {

    private val _preview = MutableStateFlow<ImportPreview?>(null)
    val preview: StateFlow<ImportPreview?> = _preview

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _imported = MutableStateFlow(false)
    val imported: StateFlow<Boolean> = _imported

    private var pendingImport: PendingImport? = null

    fun parseJson(json: String) {
        viewModelScope.launch {
            try {
                val pending = withContext(Dispatchers.Default) { ImportMapper.parse(json) }
                pendingImport = pending
                _error.value = null
                _preview.value = ImportPreview(
                    name = pending.character.name,
                    className = pending.character.className,
                    level = pending.character.level,
                    weaponCount = pending.weapons.size,
                    casterCount = pending.spellCasters.size
                )
            } catch (e: Exception) {
                _error.value = "Parse failed: ${e.message}"
                _preview.value = null
            }
        }
    }

    fun confirmImport() {
        val pending = pendingImport ?: return
        viewModelScope.launch {
            try {
                characterRepo.importCharacter(pending)
                _imported.value = true
            } catch (e: Exception) {
                _error.value = "Import failed: ${e.message}"
            }
        }
    }

    fun resetImportedFlag() { _imported.value = false }
}
