package edu.cnm.deepdive.diceroller.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.cnm.deepdive.diceroller.data.repository.RoomBuffRepository
import edu.cnm.deepdive.diceroller.data.repository.RoomCharacterRepository
import edu.cnm.deepdive.diceroller.data.repository.RoomRollRepository
import edu.cnm.deepdive.diceroller.data.repository.RoomRoutineRepository
import edu.cnm.deepdive.diceroller.data.repository.RoomSpellRepository
import edu.cnm.deepdive.diceroller.data.repository.RoomWeaponRepository
import edu.cnm.deepdive.diceroller.domain.repository.BuffRepository
import edu.cnm.deepdive.diceroller.domain.repository.CharacterRepository
import edu.cnm.deepdive.diceroller.domain.repository.RollRepository
import edu.cnm.deepdive.diceroller.domain.repository.RoutineRepository
import edu.cnm.deepdive.diceroller.domain.repository.SpellRepository
import edu.cnm.deepdive.diceroller.domain.repository.WeaponRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindCharacterRepository(impl: RoomCharacterRepository): CharacterRepository

    @Binds @Singleton
    abstract fun bindWeaponRepository(impl: RoomWeaponRepository): WeaponRepository

    @Binds @Singleton
    abstract fun bindSpellRepository(impl: RoomSpellRepository): SpellRepository

    @Binds @Singleton
    abstract fun bindRollRepository(impl: RoomRollRepository): RollRepository

    @Binds @Singleton
    abstract fun bindRoutineRepository(impl: RoomRoutineRepository): RoutineRepository

    @Binds @Singleton
    abstract fun bindBuffRepository(impl: RoomBuffRepository): BuffRepository
}
