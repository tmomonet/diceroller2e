package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import kotlinx.coroutines.flow.Flow

interface SpellRepository {
    fun getCastersForCharacter(characterId: Long): Flow<List<SpellCasterEntity>>
    fun getSpellsForCaster(casterId: Long): Flow<List<SpellEntity>>
    suspend fun getSpellByName(casterId: Long, name: String): SpellEntity?
    suspend fun insertSpell(spell: SpellEntity)
    suspend fun updateSpell(spell: SpellEntity)
}
