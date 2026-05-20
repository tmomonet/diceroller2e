package edu.cnm.deepdive.diceroller.data.repository

import androidx.room.withTransaction
import edu.cnm.deepdive.diceroller.data.pathbuilder.PendingImport
import edu.cnm.deepdive.diceroller.domain.db.AppDatabase
import edu.cnm.deepdive.diceroller.domain.db.dao.BuffDao
import edu.cnm.deepdive.diceroller.domain.db.dao.CharacterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellCasterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellDao
import edu.cnm.deepdive.diceroller.domain.db.dao.WeaponDao
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomCharacterRepository @Inject constructor(
    private val db: AppDatabase,
    private val characterDao: CharacterDao,
    private val weaponDao: WeaponDao,
    private val spellCasterDao: SpellCasterDao,
    private val spellDao: SpellDao,
    private val buffDao: BuffDao
) : CharacterRepository {

    override fun getFirstCharacter(): Flow<CharacterEntity?> =
        characterDao.getAll().map { it.firstOrNull() }

    override fun getAll(): Flow<List<CharacterEntity>> = characterDao.getAll()
    override fun getById(id: Long): Flow<CharacterEntity?> = characterDao.getById(id)
    override suspend fun insert(character: CharacterEntity): Long = characterDao.insert(character)
    override suspend fun update(character: CharacterEntity) = characterDao.update(character)
    override suspend fun delete(character: CharacterEntity) = characterDao.delete(character)

    override suspend fun importCharacter(pending: PendingImport) {
        db.withTransaction {
            val characterId = characterDao.insert(pending.character)

            weaponDao.insertAll(pending.weapons.map { it.copy(characterId = characterId) })

            for ((caster, spells) in pending.spellCasters) {
                val casterId = spellCasterDao.insert(caster.copy(characterId = characterId))
                spellDao.insertAll(spells.map { it.copy(spellCasterId = casterId) })
            }

            pending.buffs.forEach { buffDao.insert(it.copy(characterId = characterId)) }
        }
    }
}
