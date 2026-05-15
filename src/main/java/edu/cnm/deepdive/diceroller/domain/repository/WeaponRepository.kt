package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import kotlinx.coroutines.flow.Flow

interface WeaponRepository {
    fun getForCharacter(characterId: Long): Flow<List<WeaponEntity>>
    suspend fun insert(weapon: WeaponEntity): Long
    suspend fun update(weapon: WeaponEntity)
    suspend fun delete(weapon: WeaponEntity)
}
