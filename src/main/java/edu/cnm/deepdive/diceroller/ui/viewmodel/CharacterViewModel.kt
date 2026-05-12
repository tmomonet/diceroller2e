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
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val characterRepo: CharacterRepository,
    private val weaponRepo: WeaponRepository,
    private val spellRepo: SpellRepository
) : ViewModel() {

    val character: StateFlow<CharacterEntity?> = characterRepo.getFirstCharacter()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val weapons: StateFlow<List<WeaponEntity>> = character.flatMapLatest { c ->
        if (c != null) weaponRepo.getForCharacter(c.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val spellCasters: StateFlow<List<SpellCasterEntity>> = character.flatMapLatest { c ->
        if (c != null) spellRepo.getCastersForCharacter(c.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}
