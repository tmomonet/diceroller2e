package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.repository.CharacterRepository
import edu.cnm.deepdive.diceroller.domain.repository.SpellRepository
import edu.cnm.deepdive.diceroller.domain.repository.WeaponRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val characterRepo: CharacterRepository,
    private val weaponRepo: WeaponRepository,
    private val spellRepo: SpellRepository
) : ViewModel() {

    val allCharacters: StateFlow<List<CharacterEntity>> = characterRepo.getAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _activeCharacterId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val character: StateFlow<CharacterEntity?> = _activeCharacterId.flatMapLatest { id ->
        if (id != null) characterRepo.getById(id)
        else characterRepo.getAll().map { it.firstOrNull() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val weapons: StateFlow<List<WeaponEntity>> = character.flatMapLatest { c ->
        if (c != null) weaponRepo.getForCharacter(c.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val spellCasters: StateFlow<List<SpellCasterEntity>> = character.flatMapLatest { c ->
        if (c != null) spellRepo.getCastersForCharacter(c.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun selectCharacter(id: Long) { _activeCharacterId.value = id }
    fun clearCharacter() { _activeCharacterId.value = null }

    fun addWeapon(weapon: WeaponEntity) {
        viewModelScope.launch { weaponRepo.insert(weapon) }
    }

    fun updateWeapon(weapon: WeaponEntity) {
        viewModelScope.launch { weaponRepo.update(weapon) }
    }

    fun deleteWeapon(weapon: WeaponEntity) {
        viewModelScope.launch { weaponRepo.delete(weapon) }
    }

    fun updateCharacter(updated: CharacterEntity) {
        viewModelScope.launch { characterRepo.update(updated) }
    }

    fun createCharacter(character: CharacterEntity) {
        viewModelScope.launch {
            val id = characterRepo.insert(character)
            _activeCharacterId.value = id
        }
    }

    fun deleteCharacter(character: CharacterEntity) {
        viewModelScope.launch {
            characterRepo.delete(character)
            if (_activeCharacterId.value == character.id) _activeCharacterId.value = null
        }
    }
}
