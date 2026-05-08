package edu.cnm.deepdive.diceroller.data.repository

import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineDao
import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineStepDao
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomRoutineRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val routineStepDao: RoutineStepDao
) : RoutineRepository {

    override fun getAll(): Flow<List<RoutineEntity>> =
        routineDao.getAll()

    override fun getForCharacter(characterId: Long): Flow<List<RoutineEntity>> =
        routineDao.getForCharacter(characterId)

    override fun getStepsForRoutine(routineId: Long): Flow<List<RoutineStepEntity>> =
        routineStepDao.getForRoutine(routineId)

    override suspend fun insert(routine: RoutineEntity): Long =
        routineDao.insert(routine)

    override suspend fun update(routine: RoutineEntity) {
        routineDao.update(routine)
    }

    override suspend fun delete(routine: RoutineEntity) {
        routineDao.delete(routine)
    }

    override suspend fun insertSteps(steps: List<RoutineStepEntity>) {
        routineStepDao.insertAll(steps)
    }

    override suspend fun deleteStepsForRoutine(routineId: Long) {
        routineStepDao.deleteForRoutine(routineId)
    }
}
