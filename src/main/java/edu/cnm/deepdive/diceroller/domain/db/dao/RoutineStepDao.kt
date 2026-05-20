package edu.cnm.deepdive.diceroller.domain.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineStepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<RoutineStepEntity>)

    @Update
    suspend fun update(step: RoutineStepEntity)

    @Delete
    suspend fun delete(step: RoutineStepEntity)

    @Query("SELECT * FROM routine_step WHERE routineId = :routineId ORDER BY stepOrder")
    fun getForRoutine(routineId: Long): Flow<List<RoutineStepEntity>>

    @Query("DELETE FROM routine_step WHERE routineId = :routineId")
    suspend fun deleteForRoutine(routineId: Long)
}
