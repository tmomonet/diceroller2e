package edu.cnm.deepdive.diceroller.domain.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 6,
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

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE weapon ADD COLUMN isAgile INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE weapon ADD COLUMN deadlyDie TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE weapon ADD COLUMN fatalDie TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_step ADD COLUMN stepTemplate TEXT NOT NULL DEFAULT 'ATTACK_DAMAGE'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_step ADD COLUMN targetAc INTEGER")
                db.execSQL("ALTER TABLE routine_step ADD COLUMN saveDc INTEGER")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_step ADD COLUMN deadlyDie TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routine_step ADD COLUMN fatalDie TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routine_step ADD COLUMN numDice INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_step ADD COLUMN runeJson TEXT NOT NULL DEFAULT '[]'")
            }
        }
    }
}
