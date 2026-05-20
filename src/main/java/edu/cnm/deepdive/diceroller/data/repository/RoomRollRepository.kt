package edu.cnm.deepdive.diceroller.data.repository

import edu.cnm.deepdive.diceroller.domain.db.dao.SavedRollDao
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import edu.cnm.deepdive.diceroller.domain.repository.RollRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRollRepository @Inject constructor(
    private val savedRollDao: SavedRollDao
) : RollRepository {

    override fun getAll(): Flow<List<SavedRollEntity>> =
        savedRollDao.getAll()

    override fun getForCharacter(characterId: Long): Flow<List<SavedRollEntity>> =
        savedRollDao.getForCharacter(characterId)

    override suspend fun insert(roll: SavedRollEntity): Long =
        savedRollDao.insert(roll)

    override suspend fun update(roll: SavedRollEntity) {
        savedRollDao.update(roll)
    }

    override suspend fun delete(roll: SavedRollEntity) {
        savedRollDao.delete(roll)
    }
}
