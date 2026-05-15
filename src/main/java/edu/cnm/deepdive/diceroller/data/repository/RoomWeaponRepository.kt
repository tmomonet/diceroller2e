package edu.cnm.deepdive.diceroller.data.repository

import edu.cnm.deepdive.diceroller.domain.db.dao.WeaponDao
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.repository.WeaponRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomWeaponRepository @Inject constructor(
    private val weaponDao: WeaponDao
) : WeaponRepository {

    override fun getForCharacter(characterId: Long): Flow<List<WeaponEntity>> =
        weaponDao.getForCharacter(characterId)

    override suspend fun insert(weapon: WeaponEntity): Long = weaponDao.insert(weapon)
    override suspend fun update(weapon: WeaponEntity) = weaponDao.update(weapon)
    override suspend fun delete(weapon: WeaponEntity) = weaponDao.delete(weapon)
}
