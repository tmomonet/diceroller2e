package edu.cnm.deepdive.diceroller.data.repository

import edu.cnm.deepdive.diceroller.domain.db.dao.SpellCasterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellDao
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.repository.SpellRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomSpellRepository @Inject constructor(
    private val spellCasterDao: SpellCasterDao,
    private val spellDao: SpellDao
) : SpellRepository {

    override fun getCastersForCharacter(characterId: Long): Flow<List<SpellCasterEntity>> =
        spellCasterDao.getForCharacter(characterId)

    override fun getSpellsForCaster(casterId: Long): Flow<List<SpellEntity>> =
        spellDao.getForCaster(casterId)

    override suspend fun getSpellByName(casterId: Long, name: String): SpellEntity? =
        spellDao.getByName(casterId, name)

    override suspend fun insertSpell(spell: SpellEntity) {
        spellDao.insertAll(listOf(spell))
    }

    override suspend fun updateSpell(spell: SpellEntity) {
        spellDao.update(spell)
    }
}
