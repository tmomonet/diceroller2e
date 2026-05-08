package edu.cnm.deepdive.diceroller.data.repository

import edu.cnm.deepdive.diceroller.domain.db.dao.BuffDao
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.repository.BuffRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBuffRepository @Inject constructor(
    private val buffDao: BuffDao
) : BuffRepository {

    override fun getForCharacter(characterId: Long): Flow<List<BuffEntity>> =
        buffDao.getForCharacter(characterId)

    override suspend fun insert(buff: BuffEntity): Long =
        buffDao.insert(buff)

    override suspend fun delete(buff: BuffEntity) {
        buffDao.delete(buff)
    }

    override suspend fun toggleActive(id: Long, active: Boolean) {
        buffDao.toggleActive(id, active)
    }
}
