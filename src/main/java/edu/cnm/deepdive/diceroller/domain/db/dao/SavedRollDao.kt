package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRollDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(roll: SavedRollEntity): Long

    @Update
    suspend fun update(roll: SavedRollEntity)

    @Delete
    suspend fun delete(roll: SavedRollEntity)

    @Query("SELECT * FROM saved_roll")
    fun getAll(): Flow<List<SavedRollEntity>>

    @Query("SELECT * FROM saved_roll WHERE characterId = :characterId OR characterId IS NULL")
    fun getForCharacter(characterId: Long): Flow<List<SavedRollEntity>>
}
