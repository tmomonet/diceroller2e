package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuffDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(buff: BuffEntity): Long

    @Delete
    suspend fun delete(buff: BuffEntity)

    @Query("SELECT * FROM buff WHERE characterId = :characterId")
    fun getForCharacter(characterId: Long): Flow<List<BuffEntity>>

    @Query("UPDATE buff SET active = :active WHERE id = :id")
    suspend fun toggleActive(id: Long, active: Boolean)
}
