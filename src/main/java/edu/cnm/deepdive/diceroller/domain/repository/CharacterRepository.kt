package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.data.pathbuilder.PendingImport
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getFirstCharacter(): Flow<CharacterEntity?>
    suspend fun importCharacter(pending: PendingImport)
}
