package edu.cnm.deepdive.diceroller.domain.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank

@Entity(tableName = "character")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val className: String,
    val level: Int,
    val ancestry: String,
    val heritage: String,
    val background: String,
    val keyAbility: String,

    val str: Int,
    val dex: Int,
    val con: Int,
    val intelligence: Int,
    val wis: Int,
    val cha: Int,

    val maxHp: Int,
    val speed: Int,
    val ac: Int,
    val shieldBonus: Int,

    val profPerception: ProficiencyRank,
    val profFortitude: ProficiencyRank,
    val profReflex: ProficiencyRank,
    val profWill: ProficiencyRank,
    val profClassDC: ProficiencyRank,
    val profAcrobatics: ProficiencyRank,
    val profArcana: ProficiencyRank,
    val profAthletics: ProficiencyRank,
    val profCrafting: ProficiencyRank,
    val profDeception: ProficiencyRank,
    val profDiplomacy: ProficiencyRank,
    val profIntimidation: ProficiencyRank,
    val profMedicine: ProficiencyRank,
    val profNature: ProficiencyRank,
    val profOccultism: ProficiencyRank,
    val profPerformance: ProficiencyRank,
    val profReligion: ProficiencyRank,
    val profSociety: ProficiencyRank,
    val profStealth: ProficiencyRank,
    val profSurvival: ProficiencyRank,
    val profThievery: ProficiencyRank,
    val profCastingArcane: ProficiencyRank,
    val profCastingDivine: ProficiencyRank,
    val profCastingOccult: ProficiencyRank,
    val profCastingPrimal: ProficiencyRank,

    val modsJson: String,
    val loreSkillsJson: String,
    val rawJson: String
)
