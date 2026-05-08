package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import kotlinx.coroutines.flow.Flow

interface BuffRepository {
    fun getForCharacter(characterId: Long): Flow<List<BuffEntity>>
    suspend fun insert(buff: BuffEntity): Long
    suspend fun delete(buff: BuffEntity)
    suspend fun toggleActive(id: Long, active: Boolean)
}
