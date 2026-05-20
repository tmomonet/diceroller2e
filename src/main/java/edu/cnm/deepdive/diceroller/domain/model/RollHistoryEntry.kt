package edu.cnm.deepdive.diceroller.domain.model

import edu.cnm.deepdive.diceroller.domain.enums.RollType
import java.time.Instant

data class RollHistoryEntry(
    val timestamp: Instant = Instant.now(),
    val label: String,
    val rollType: RollType,
    val expression: String,
    val dieface: Int,
    val total: Int,
    val damage: Int? = null
)
