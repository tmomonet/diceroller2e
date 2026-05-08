package edu.cnm.deepdive.diceroller.domain.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "spell",
    foreignKeys = [ForeignKey(
        entity = SpellCasterEntity::class,
        parentColumns = ["id"],
        childColumns = ["spellCasterId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("spellCasterId")]
)
data class SpellEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spellCasterId: Long,
    val spellLevel: Int,
    val name: String,
    val aonUrl: String? = null,
    val traits: String? = null,
    val castingTime: String? = null,
    val range: String? = null,
    val area: String? = null,
    val targets: String? = null,
    val savingThrow: String? = null,
    val isBasicSave: Boolean = false,
    val duration: String? = null,
    val description: String? = null,
    val baseDamageExpression: String? = null,
    val heightenRulesJson: String? = null,
    val baseSpellLevel: Int? = null
)
