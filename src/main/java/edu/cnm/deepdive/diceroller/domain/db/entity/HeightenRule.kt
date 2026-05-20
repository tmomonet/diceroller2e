package edu.cnm.deepdive.diceroller.domain.db.entity

import edu.cnm.deepdive.diceroller.domain.enums.HeightenType

data class HeightenRule(
    val type: HeightenType,
    val levelInterval: Int?,
    val atLevel: Int?,
    val additionalDamage: String?,
    val rawText: String
)
