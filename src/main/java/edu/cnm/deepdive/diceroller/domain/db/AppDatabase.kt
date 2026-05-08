package edu.cnm.deepdive.diceroller.domain.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import edu.cnm.deepdive.diceroller.domain.db.dao.BuffDao
import edu.cnm.deepdive.diceroller.domain.db.dao.CharacterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineDao
import edu.cnm.deepdive.diceroller.domain.db.dao.RoutineStepDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SavedRollDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellCasterDao
import edu.cnm.deepdive.diceroller.domain.db.dao.SpellDao
import edu.cnm.deepdive.diceroller.domain.db.dao.WeaponDao
import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SavedRollEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellCasterEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.SpellEntity
import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity

@Database(
    entities = [
        CharacterEntity::class,
        WeaponEntity::class,
        SpellCasterEntity::class,
        SpellEntity::class,
        SavedRollEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        BuffEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun weaponDao(): WeaponDao
    abstract fun spellCasterDao(): SpellCasterDao
    abstract fun spellDao(): SpellDao
    abstract fun savedRollDao(): SavedRollDao
    abstract fun routineDao(): RoutineDao
    abstract fun routineStepDao(): RoutineStepDao
    abstract fun buffDao(): BuffDao
}
