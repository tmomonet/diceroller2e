package edu.cnm.deepdive.diceroller.domain.engine

/**
 * Hardcoded deadly/fatal trait lookup for PF2e base weapons.
 * Used as a fallback when Pathbuilder does not export the traits array.
 * Keys are lowercase base weapon names; Pair is (deadlyDie, fatalDie) — empty = absent.
 */
object WeaponTraitLookup {

    private val table: Map<String, Pair<String, String>> = mapOf(
        // ── Simple ───────────────────────────────────────────────────────────
        "light pick"               to Pair("d6",  ""),
        "hand crossbow"            to Pair("d6",  ""),
        "clan dagger"              to Pair("",    "d6"),

        // ── Martial ──────────────────────────────────────────────────────────
        "pick"                     to Pair("d10", ""),
        "crossbow"                 to Pair("d10", ""),
        "heavy crossbow"           to Pair("d10", ""),
        "aldori dueling sword"     to Pair("d8",  ""),
        "elven curve blade"        to Pair("d8",  ""),
        "gnome flickmace"          to Pair("d8",  ""),
        "gnome hooked hammer"      to Pair("",    "d10"),
        "halfling sling staff"     to Pair("d10", ""),
        "katana"                   to Pair("d8",  ""),
        "sawtooth saber"           to Pair("d4",  ""),
        "filcher's fork"           to Pair("d4",  ""),

        // ── Advanced / Firearms ───────────────────────────────────────────────
        "arquebus"                 to Pair("",    "d12"),
        "repeating hand crossbow"  to Pair("d8",  ""),
        "repeating crossbow"       to Pair("d10", ""),
        "repeating heavy crossbow" to Pair("d10", ""),
    )

    /** Returns (deadlyDie, fatalDie) for [name], or null if unknown. */
    fun traitsFor(name: String): Pair<String, String>? = table[name.lowercase().trim()]
}
