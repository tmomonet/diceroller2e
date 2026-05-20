package edu.cnm.deepdive.diceroller.domain.weapon

enum class PropertyRune(
    val displayName: String,
    val diceExpr: String,
    val damageTag: String
) {
    // ── Damage-adding runes (constant extra dice on every hit) ────────────────
    CORROSIVE("Corrosive",       "1d6", "acid"),
    FLAMING("Flaming",           "1d6", "fire"),
    FROST("Frost",               "1d6", "cold"),
    SERRATING("Serrating",       "1d4", "slashing"),
    SHOCK("Shock",               "1d6", "electricity"),
    THUNDERING("Thundering",     "1d6", "sonic"),
    WOUNDING("Wounding",         "1d6", "bleed"),
    ANARCHIC("Anarchic",         "2d6", "chaotic"),   // Legacy only in Remaster
    AXIOMATIC("Axiomatic",       "2d6", "lawful"),    // Legacy only in Remaster
    BRILLIANT("Brilliant",       "1d4", "fire"),
    DISRUPTING("Disrupting",     "2d6", "positive"),  // Legacy; Remaster = Vitalizing
    HOLY("Holy",                 "2d6", "spirit"),
    UNHOLY("Unholy",             "2d6", "spirit"),
    DECAYING("Decaying",         "1d4", "void"),
    IMPACTFUL("Impactful",       "1d6", "force"),
    VITALIZING("Vitalizing",     "1d6", "vitality"),  // Remaster replacement for Disrupting

    // ── Non-damage / conditional / utility runes ──────────────────────────────
    ANCHORING("Anchoring",               "", ""),
    ANIMATED("Animated",                 "", ""),
    ASHEN("Ashen",                       "", ""),
    ASTRAL("Astral",                     "", ""),     // spirit dmg vs ethereal — conditional
    AUTHORIZED("Authorized",             "", ""),
    BANE("Bane",                         "", ""),     // conditional 1d6 vs chosen creature type
    BLOODBANE("Bloodbane",               "", ""),     // clan dagger, dwarf-specific
    BLOODTHIRSTY("Bloodthirsty",         "", ""),     // persistent bleed on crit — conditional
    CALLED("Called",                     "", ""),
    COATING("Coating",                   "", ""),
    CONDUCTING("Conducting",             "", ""),     // reactive energy damage
    CRUSHING("Crushing",                 "", ""),     // clumsy + enfeebled on crit
    CUNNING("Cunning",                   "", ""),
    DANCING("Dancing",                   "", ""),
    DEATHDRINKING("Deathdrinking",       "", ""),
    DEMOLISHING("Demolishing",           "", ""),
    EARTHBINDING("Earthbinding",         "", ""),
    ENERGIZING("Energizing",             "", ""),     // reactive energy absorption
    EXTENDING("Extending",               "", ""),
    FANGED("Fanged",                     "", ""),
    FEARSOME("Fearsome",                 "", ""),     // frightened on crit
    FLICKERING("Flickering",             "", ""),
    FLURRYING("Flurrying",               "", ""),     // monk weapons only
    GHOST_TOUCH("Ghost Touch",           "", ""),
    GIANT_KILLING("Giant-Killing",       "", ""),
    GRIEVOUS("Grievous",                 "", ""),     // enhances crit specialization
    HAULING("Hauling",                   "", ""),
    HOOKED("Hooked",                     "", ""),
    HOPEFUL("Hopeful",                   "", ""),
    IMPOSSIBLE("Impossible",             "", ""),
    KIN_WARDING("Kin-Warding",           "", ""),     // clan dagger only
    KEEN("Keen",                         "", ""),
    MERCIFUL("Merciful",                 "", ""),
    NIGHTMARE("Nightmare",               "", ""),
    PACIFYING("Pacifying",               "", ""),
    QUICKSTRIKE("Quickstrike",           "", ""),     // Remaster Speed
    RETURNING("Returning",               "", ""),
    ROOTING("Rooting",                   "", ""),
    SHIFTING("Shifting",                 "", ""),
    SHOCKWAVE("Shockwave",               "", ""),     // splash = weapon dice count
    SPEED("Speed",                       "", ""),     // Legacy; Remaster = Quickstrike
    SPELL_RESERVOIR("Spell Reservoir",   "", ""),
    SWARMING("Swarming",                 "", ""),
    UNDERWATER("Underwater",             "", ""),
    VORPAL("Vorpal",                     "", "");

    val hasDamage: Boolean get() = diceExpr.isNotBlank()

    /** Format stored in extraDamageJson: "1d6 fire" (empty string for non-damage runes). */
    val extraString get() = "$diceExpr $damageTag".trim()
}
