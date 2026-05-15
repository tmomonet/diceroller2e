package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeaponDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weapon: WeaponEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(weapons: List<WeaponEntity>)

    @Update
    suspend fun update(weapon: WeaponEntity)

    @Delete
    suspend fun delete(weapon: WeaponEntity)

    @Query("SELECT * FROM weapon WHERE characterId = :characterId")
    fun getForCharacter(characterId: Long): Flow<List<WeaponEntity>>

    @Query("DELETE FROM weapon WHERE characterId = :characterId")
    suspend fun deleteForCharacter(characterId: Long)
}
