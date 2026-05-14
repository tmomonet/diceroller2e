package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import kotlinx.coroutines.flow.Flow

interface RollRepository {
    fun getAll(): Flow<List<SavedRollEntity>>
    fun getForCharacter(characterId: Long): Flow<List<SavedRollEntity>>
    suspend fun insert(roll: SavedRollEntity): Long
    suspend fun update(roll: SavedRollEntity)
    suspend fun delete(roll: SavedRollEntity)
}
