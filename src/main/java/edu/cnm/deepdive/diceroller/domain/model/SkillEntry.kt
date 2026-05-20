package edu.cnm.deepdive.diceroller.domain.model

import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank

data class SkillEntry(
    val displayName: String,
    val abilityScore: Int,
    val rank: ProficiencyRank,
    val itemBonus: Int = 0,
    val isLore: Boolean = false
)
