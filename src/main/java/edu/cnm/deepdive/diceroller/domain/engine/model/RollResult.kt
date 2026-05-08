package edu.cnm.deepdive.diceroller.domain.engine.model

data class RollResult(
    val terms: List<TermResult>,
    val total: Int,
    val dieface: Int?  // d20 face value for ATTACK/SKILL/SAVE rolls; null for DAMAGE/CUSTOM
)
