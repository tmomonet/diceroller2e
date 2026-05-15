package edu.cnm.deepdive.diceroller.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.cnm.deepdive.diceroller.domain.db.AppDatabase
import edu.cnm.deepdive.diceroller.domain.db.Converters
import edu.cnm.deepdive.diceroller.domain.db.dao.BuffDao
import edu.cnm.deepdive.diceroller.domain.db.dao.CharacterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineDao
import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineStepDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SavedRollDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellCasterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellDao
import edu.cnm.deepdive.diceroller.domain.db.dao.WeaponDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideConverters(): Converters = Converters()

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        converters: Converters
    ): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "diceroller.db")
            .addTypeConverter(converters)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
            .build()

    @Provides fun provideCharacterDao(db: AppDatabase): CharacterDao = db.characterDao()
    @Provides fun provideWeaponDao(db: AppDatabase): WeaponDao = db.weaponDao()
    @Provides fun provideSpellCasterDao(db: AppDatabase): SpellCasterDao = db.spellCasterDao()
    @Provides fun provideSpellDao(db: AppDatabase): SpellDao = db.spellDao()
    @Provides fun provideSavedRollDao(db: AppDatabase): SavedRollDao = db.savedRollDao()
    @Provides fun provideRoutineDao(db: AppDatabase): RoutineDao = db.routineDao()
    @Provides fun provideRoutineStepDao(db: AppDatabase): RoutineStepDao = db.routineStepDao()
    @Provides fun provideBuffDao(db: AppDatabase): BuffDao = db.buffDao()
}
