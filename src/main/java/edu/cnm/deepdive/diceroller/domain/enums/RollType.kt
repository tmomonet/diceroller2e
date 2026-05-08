package edu.cnm.deepdive.diceroller.domain.enums

enum class RollType {
    ATTACK,  // d20 + attack bonus → AC band display
    SKILL,   // d20 + skill modifier → flat result
    SAVE,    // d20 + save modifier → flat result
    DAMAGE,  // expression → regular + crit display
    CUSTOM   // expression → flat result
}
