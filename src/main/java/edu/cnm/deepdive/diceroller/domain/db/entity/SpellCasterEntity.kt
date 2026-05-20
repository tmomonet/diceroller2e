package edu.cnm.deepdive.diceroller.domain.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import edu.cnm.deepdive.diceroller.domain.enums.CastingType
import edu.cnm.deepdive.diceroller.domain.enums.MagicTradition
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank

@Entity(
    tableName = "spell_caster",
    foreignKeys = [ForeignKey(
        entity = CharacterEntity::class,
        parentColumns = ["id"],
        childColumns = ["characterId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("characterId")]
)
data class SpellCasterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val characterId: Long,
    val name: String,
    val tradition: MagicTradition,
    val castingType: CastingType,
    val ability: String,
    val proficiencyRank: ProficiencyRank,
    val innate: Boolean,
    val perDayJson: String
)
