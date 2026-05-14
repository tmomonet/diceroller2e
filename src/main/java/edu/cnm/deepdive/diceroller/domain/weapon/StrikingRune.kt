package edu.cnm.deepdive.diceroller.domain.weapon

enum class StrikingRune(val displayName: String, val extraDice: Int, val potency: Int) {
    NONE("None", 0, 0),
    STRIKING("Striking (+1 die)", 1, 1),
    GREATER("Greater Striking (+2 dice)", 2, 2),
    MAJOR("Major Striking (+3 dice)", 3, 3)
}
