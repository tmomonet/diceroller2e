package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpellCasterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(caster: SpellCasterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(casters: List<SpellCasterEntity>): List<Long>

    @Update
    suspend fun update(caster: SpellCasterEntity)

    @Delete
    suspend fun delete(caster: SpellCasterEntity)

    @Query("SELECT * FROM spell_caster WHERE characterId = :characterId")
    fun getForCharacter(characterId: Long): Flow<List<SpellCasterEntity>>

    @Query("DELETE FROM spell_caster WHERE characterId = :characterId")
    suspend fun deleteForCharacter(characterId: Long)
}
