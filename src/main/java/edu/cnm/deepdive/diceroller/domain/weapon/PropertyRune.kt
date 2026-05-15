package edu.cnm.deepdive.diceroller.domain.weapon

enum class PropertyRune(
    val displayName: String,
    val diceExpr: String,
    val damageTag: String
) {
    // ── Damage-adding runes ──────────────────────────────────────────────────
    CORROSIVE("Corrosive",     "1d6", "acid"),
    FLAMING("Flaming",         "1d6", "fire"),
    FROST("Frost",             "1d6", "cold"),
    SERRATING("Serrating",     "1d4", "slashing"),
    SHOCK("Shock",             "1d6", "electricity"),
    THUNDERING("Thundering",   "1d6", "sonic"),
    WOUNDING("Wounding",       "1d6", "bleed"),
    ANARCHIC("Anarchic",       "2d6", "chaotic"),
    AXIOMATIC("Axiomatic",     "2d6", "lawful"),
    BRILLIANT("Brilliant",     "1d4", "fire"),
    DISRUPTING("Disrupting",   "2d6", "positive"),
    HOLY("Holy",               "2d6", "spirit"),
    UNHOLY("Unholy",           "2d6", "spirit"),

    // ── Non-damage runes (no extra dice, included for reference) ─────────────
    DANCING("Dancing",         "", ""),
    GHOST_TOUCH("Ghost Touch", "", ""),
    KEEN("Keen",               "", ""),
    RETURNING("Returning",     "", ""),
    SHIFTING("Shifting",       "", ""),
    SPEED("Speed",             "", ""),
    VORPAL("Vorpal",           "", "");

    val hasDamage: Boolean get() = diceExpr.isNotBlank()

    /** Format stored in extraDamageJson: "1d6 fire" (empty string for non-damage runes). */
    val extraString get() = "$diceExpr $damageTag".trim()
}
