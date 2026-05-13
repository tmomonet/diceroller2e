package edu.cnm.deepdive.diceroller.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.cnm.deepdive.diceroller.domain.db.entity.CharacterEntity
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.formula.Pf2eFormulas
import javax.inject.Inject

data class SkillRow(val name: String, val total: Int)

data class CharacterSheet(
    val name: String,
    val className: String,
    val level: Int,
    val str: Int, val dex: Int, val con: Int, val int: Int, val wis: Int, val cha: Int,
    val strMod: Int, val dexMod: Int, val conMod: Int, val intMod: Int, val wisMod: Int, val chaMod: Int,
    val ac: Int,
    val maxHp: Int,
    val speed: Int,
    val perception: Int,
    val fortitude: Int,
    val reflex: Int,
    val will: Int,
    val skills: List<SkillRow>
)

@HiltViewModel
class CharacterDetailViewModel @Inject constructor() : ViewModel() {

    fun buildSheet(c: CharacterEntity): CharacterSheet {
        val level = c.level
        fun skill(abilityScore: Int, rank: ProficiencyRank) =
            Pf2eFormulas.skillTotal(abilityScore, rank, level, 0, emptyList())

        val strMod = Pf2eFormulas.abilityMod(c.str)
        val dexMod = Pf2eFormulas.abilityMod(c.dex)
        val conMod = Pf2eFormulas.abilityMod(c.con)
        val intMod = Pf2eFormulas.abilityMod(c.intelligence)
        val wisMod = Pf2eFormulas.abilityMod(c.wis)
        val chaMod = Pf2eFormulas.abilityMod(c.cha)

        val skills = listOf(
            SkillRow("Acrobatics", skill(c.dex, c.profAcrobatics)),
            SkillRow("Arcana", skill(c.intelligence, c.profArcana)),
            SkillRow("Athletics", skill(c.str, c.profAthletics)),
            SkillRow("Crafting", skill(c.intelligence, c.profCrafting)),
            SkillRow("Deception", skill(c.cha, c.profDeception)),
            SkillRow("Diplomacy", skill(c.cha, c.profDiplomacy)),
            SkillRow("Intimidation", skill(c.cha, c.profIntimidation)),
            SkillRow("Medicine", skill(c.wis, c.profMedicine)),
            SkillRow("Nature", skill(c.wis, c.profNature)),
            SkillRow("Occultism", skill(c.intelligence, c.profOccultism)),
            SkillRow("Performance", skill(c.cha, c.profPerformance)),
            SkillRow("Religion", skill(c.wis, c.profReligion)),
            SkillRow("Society", skill(c.intelligence, c.profSociety)),
            SkillRow("Stealth", skill(c.dex, c.profStealth)),
            SkillRow("Survival", skill(c.wis, c.profSurvival)),
            SkillRow("Thievery", skill(c.dex, c.profThievery))
        )

        return CharacterSheet(
            name = c.name,
            className = c.className,
            level = level,
            str = c.str, dex = c.dex, con = c.con, int = c.intelligence, wis = c.wis, cha = c.cha,
            strMod = strMod, dexMod = dexMod, conMod = conMod, intMod = intMod, wisMod = wisMod, chaMod = chaMod,
            ac = c.ac,
            maxHp = c.maxHp,
            speed = c.speed,
            perception = skill(c.wis, c.profPerception),
            fortitude = skill(c.con, c.profFortitude),
            reflex = skill(c.dex, c.profReflex),
            will = skill(c.wis, c.profWill),
            skills = skills
        )
    }
}
