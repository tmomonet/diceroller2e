package edu.cnm.deepdive.diceroller.domain.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weapon",
    foreignKeys = [ForeignKey(
        entity = CharacterEntity::class,
        parentColumns = ["id"],
        childColumns = ["characterId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("characterId")]
)
data class WeaponEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val characterId: Long,
    val name: String,
    val displayName: String,
    val prof: String,
    val dieSize: Int,
    val numDice: Int,
    val damageType: String,
    val damageBonus: Int,
    val totalAttackBonus: Int,
    val extraDamageJson: String,
    val runesJson: String,
    val potency: Int,
    val isAgile: Boolean = false,
    val deadlyDie: String = "",
    val fatalDie: String = ""
)
