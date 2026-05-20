package edu.cnm.deepdive.diceroller.domain.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "routine_step",
    foreignKeys = [ForeignKey(
        entity = RoutineEntity::class,
        parentColumns = ["id"],
        childColumns = ["routineId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("routineId")]
)
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val stepOrder: Int,
    val label: String,
    val hasAttackRoll: Boolean,
    val mapPenalty: Int,
    val agile: Boolean,
    val attackBonusOverride: Int? = null,
    val weaponId: Long? = null,
    val damageExpression: String,
    val critDamageExpression: String,
    val stepTemplate: String = "ATTACK_DAMAGE",
    val targetAc: Int? = null,
    val saveDc: Int? = null,
    val deadlyDie: String = "",
    val fatalDie: String = "",
    val numDice: Int = 1,
    val runeJson: String = "[]"
)
