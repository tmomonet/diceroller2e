package edu.cnm.deepdive.diceroller.domain.repository

import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import kotlinx.coroutines.flow.Flow

interface RoutineRepository {
    fun getAll(): Flow<List<RoutineEntity>>
    fun getForCharacter(characterId: Long): Flow<List<RoutineEntity>>
    fun getStepsForRoutine(routineId: Long): Flow<List<RoutineStepEntity>>
    suspend fun insert(routine: RoutineEntity): Long
    suspend fun update(routine: RoutineEntity)
    suspend fun delete(routine: RoutineEntity)
    suspend fun insertSteps(steps: List<RoutineStepEntity>)
    suspend fun deleteStepsForRoutine(routineId: Long)
}
