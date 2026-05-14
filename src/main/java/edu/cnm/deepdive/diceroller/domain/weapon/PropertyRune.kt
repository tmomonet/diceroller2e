package edu.cnm.deepdive.diceroller.domain.weapon

enum class PropertyRune(
    val displayName: String,
    val diceExpr: String,
    val damageTag: String
) {
    FLAMING("Flaming",       "1d6", "fire"),
    FROST("Frost",           "1d6", "cold"),
    SHOCK("Shock",           "1d6", "electricity"),
    THUNDERING("Thundering", "1d6", "sonic"),
    CORROSIVE("Corrosive",   "1d6", "acid"),
    SERRATING("Serrating",   "1d4", "slashing"),
    DISRUPTING("Disrupting", "2d6", "positive"),
    HOLY("Holy",             "2d6", "good"),
    UNHOLY("Unholy",         "2d6", "evil"),
    ANARCHIC("Anarchic",     "2d6", "chaotic"),
    AXIOMATIC("Axiomatic",   "2d6", "lawful");

    /** Format stored in extraDamageJson: "1d6 fire" */
    val extraString get() = "$diceExpr $damageTag"
}
