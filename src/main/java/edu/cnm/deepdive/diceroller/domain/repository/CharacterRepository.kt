package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.data.pathbuilder.PendingImport
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getFirstCharacter(): Flow<CharacterEntity?>
    fun getAll(): Flow<List<CharacterEntity>>
    fun getById(id: Long): Flow<CharacterEntity?>
    suspend fun importCharacter(pending: PendingImport)
    suspend fun insert(character: CharacterEntity): Long
    suspend fun update(character: CharacterEntity)
    suspend fun delete(character: CharacterEntity)
}
