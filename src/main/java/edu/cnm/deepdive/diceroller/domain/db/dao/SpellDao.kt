package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpellDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(spells: List<SpellEntity>)

    @Update
    suspend fun update(spell: SpellEntity)

    @Delete
    suspend fun delete(spell: SpellEntity)

    @Query("SELECT * FROM spell WHERE spellCasterId = :casterId")
    fun getForCaster(casterId: Long): Flow<List<SpellEntity>>

    @Query("SELECT * FROM spell WHERE spellCasterId = :casterId AND name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getByName(casterId: Long, name: String): SpellEntity?
}
