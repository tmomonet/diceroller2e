package edu.cnm.deepdive.diceroller.domain.enums

enum class ProficiencyRank(val bonus: Int, val label: String) {
    UNTRAINED(0, "Untrained"),
    TRAINED(2, "Trained"),
    EXPERT(4, "Expert"),
    MASTER(6, "Master"),
    LEGENDARY(8, "Legendary");

    fun totalBonus(level: Int) = if (this == UNTRAINED) 0 else bonus + level

    companion object {
        fun fromBonus(value: Int): ProficiencyRank =
            entries.firstOrNull { it.bonus == value } ?: UNTRAINED
    }
}
