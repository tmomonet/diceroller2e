package edu.cnm.deepdive.diceroller.domain.weapon

data class PF2eWeapon(
    val name: String,
    val prof: String,       // "simple" | "martial" | "advanced" | "unarmed"
    val die: String,        // "d4" | "d6" | "d8" | "d10" | "d12"
    val numDice: Int = 1,
    val damageType: String, // "P" | "S" | "B"
    val isAgile: Boolean = false,
    val deadlyDie: String = "",
    val fatalDie: String = ""
) {
    val diceDisplay: String get() = if (numDice == 1) die else "$numDice×$die"
    val subtitle: String get() = buildString {
        append("$diceDisplay $damageType")
        if (isAgile) append(" · agile")
        if (deadlyDie.isNotEmpty()) append(" · deadly $deadlyDie")
        if (fatalDie.isNotEmpty()) append(" · fatal $fatalDie")
    }
}

val PF2E_BASE_WEAPONS: List<PF2eWeapon> = listOf(

    // ── Unarmed ──────────────────────────────────────────────────────────────
    PF2eWeapon("Fist",                    "unarmed", "d4",  damageType = "B", isAgile = true),

    // ── Simple Melee ──────────────────────────────────────────────────────────
    PF2eWeapon("Clan Dagger",             "simple",  "d4",  damageType = "P", isAgile = true, fatalDie = "d6"),
    PF2eWeapon("Club",                    "simple",  "d6",  damageType = "B"),
    PF2eWeapon("Dagger",                  "simple",  "d4",  damageType = "P", isAgile = true),
    PF2eWeapon("Gauntlet",                "simple",  "d4",  damageType = "B", isAgile = true),
    PF2eWeapon("Light Mace",              "simple",  "d4",  damageType = "B", isAgile = true),
    PF2eWeapon("Longspear",               "simple",  "d8",  damageType = "P"),
    PF2eWeapon("Mace",                    "simple",  "d6",  damageType = "B"),
    PF2eWeapon("Morningstar",             "simple",  "d6",  damageType = "B"),
    PF2eWeapon("Sickle",                  "simple",  "d4",  damageType = "S", isAgile = true),
    PF2eWeapon("Spear",                   "simple",  "d6",  damageType = "P"),
    PF2eWeapon("Staff",                   "simple",  "d4",  damageType = "B"),

    // ── Simple Ranged ─────────────────────────────────────────────────────────
    PF2eWeapon("Crossbow",                "simple",  "d8",  damageType = "P", deadlyDie = "d10"),
    PF2eWeapon("Dart",                    "simple",  "d4",  damageType = "P", isAgile = true),
    PF2eWeapon("Hand Crossbow",           "simple",  "d6",  damageType = "P", deadlyDie = "d6"),
    PF2eWeapon("Heavy Crossbow",          "simple",  "d10", damageType = "P", deadlyDie = "d10"),
    PF2eWeapon("Javelin",                 "simple",  "d6",  damageType = "P"),
    PF2eWeapon("Sling",                   "simple",  "d6",  damageType = "B"),

    // ── Martial Melee ─────────────────────────────────────────────────────────
    PF2eWeapon("Aldori Dueling Sword",    "martial", "d8",  damageType = "S", deadlyDie = "d8"),
    PF2eWeapon("Bastard Sword",           "martial", "d8",  damageType = "S"),
    PF2eWeapon("Battle Axe",             "martial", "d8",  damageType = "S"),
    PF2eWeapon("Bo Staff",               "martial", "d8",  damageType = "B"),
    PF2eWeapon("Elven Curve Blade",       "martial", "d8",  damageType = "S", deadlyDie = "d8"),
    PF2eWeapon("Falchion",               "martial", "d4",  numDice = 2, damageType = "S"),
    PF2eWeapon("Filcher's Fork",          "martial", "d4",  damageType = "P", isAgile = true, deadlyDie = "d4"),
    PF2eWeapon("Flail",                  "martial", "d6",  damageType = "B"),
    PF2eWeapon("Glaive",                 "martial", "d8",  damageType = "S", deadlyDie = "d8"),
    PF2eWeapon("Gnome Flickmace",         "martial", "d8",  damageType = "B", deadlyDie = "d8"),
    PF2eWeapon("Gnome Hooked Hammer",     "martial", "d6",  damageType = "B", fatalDie = "d10"),
    PF2eWeapon("Greataxe",               "martial", "d12", damageType = "S"),
    PF2eWeapon("Greatclub",              "martial", "d10", damageType = "B"),
    PF2eWeapon("Greatpick",              "martial", "d10", damageType = "P", fatalDie = "d12"),
    PF2eWeapon("Greatsword",             "martial", "d6",  numDice = 2, damageType = "S"),
    PF2eWeapon("Guisarme",               "martial", "d10", damageType = "S"),
    PF2eWeapon("Halberd",                "martial", "d10", damageType = "P"),
    PF2eWeapon("Hatchet",                "martial", "d6",  damageType = "S", isAgile = true),
    PF2eWeapon("Kama",                   "martial", "d6",  damageType = "S", isAgile = true),
    PF2eWeapon("Katana",                 "martial", "d6",  damageType = "S", deadlyDie = "d8"),
    PF2eWeapon("Kukri",                  "martial", "d6",  damageType = "S", isAgile = true),
    PF2eWeapon("Lance",                  "martial", "d8",  damageType = "P", deadlyDie = "d8"),
    PF2eWeapon("Light Hammer",           "martial", "d6",  damageType = "B", isAgile = true),
    PF2eWeapon("Light Pick",             "martial", "d4",  damageType = "P", isAgile = true, deadlyDie = "d6"),
    PF2eWeapon("Longsword",              "martial", "d8",  damageType = "S"),
    PF2eWeapon("Main-Gauche",            "martial", "d4",  damageType = "P", isAgile = true),
    PF2eWeapon("Maul",                   "martial", "d12", damageType = "B"),
    PF2eWeapon("Nunchaku",               "martial", "d6",  damageType = "B", isAgile = true),
    PF2eWeapon("Orc Knuckle Dagger",     "martial", "d6",  damageType = "P", isAgile = true),
    PF2eWeapon("Pick",                   "martial", "d6",  damageType = "P", fatalDie = "d10"),
    PF2eWeapon("Ranseur",                "martial", "d10", damageType = "P"),
    PF2eWeapon("Rapier",                 "martial", "d6",  damageType = "P", deadlyDie = "d8"),
    PF2eWeapon("Sap",                    "martial", "d6",  damageType = "B", isAgile = true),
    PF2eWeapon("Sawtooth Saber",         "martial", "d6",  damageType = "S", isAgile = true, deadlyDie = "d4"),
    PF2eWeapon("Scimitar",               "martial", "d6",  damageType = "S"),
    PF2eWeapon("Scythe",                 "martial", "d10", damageType = "S", deadlyDie = "d10"),
    PF2eWeapon("Shield Bash",            "martial", "d4",  damageType = "B", isAgile = true),
    PF2eWeapon("Shield Boss",            "martial", "d6",  damageType = "B"),
    PF2eWeapon("Shield Spikes",          "martial", "d6",  damageType = "P"),
    PF2eWeapon("Shortsword",             "martial", "d6",  damageType = "P", isAgile = true),
    PF2eWeapon("Spiked Chain",           "martial", "d8",  damageType = "S"),
    PF2eWeapon("Temple Sword",           "martial", "d8",  damageType = "S"),
    PF2eWeapon("Trident",                "martial", "d8",  damageType = "P"),
    PF2eWeapon("War Flail",              "martial", "d10", damageType = "B"),
    PF2eWeapon("Warhammer",              "martial", "d8",  damageType = "B"),

    // ── Martial Ranged ────────────────────────────────────────────────────────
    PF2eWeapon("Composite Longbow",      "martial", "d8",  damageType = "P", deadlyDie = "d10"),
    PF2eWeapon("Composite Shortbow",     "martial", "d6",  damageType = "P", deadlyDie = "d8"),
    PF2eWeapon("Halfling Sling Staff",   "martial", "d10", damageType = "B", deadlyDie = "d10"),
    PF2eWeapon("Longbow",                "martial", "d8",  damageType = "P", deadlyDie = "d10"),
    PF2eWeapon("Shortbow",               "martial", "d6",  damageType = "P", deadlyDie = "d8"),

    // ── Advanced / Firearms (Guns & Gears) ────────────────────────────────────
    PF2eWeapon("Arquebus",               "advanced","d8",  damageType = "P", fatalDie = "d12"),
    PF2eWeapon("Double-Barreled Musket", "advanced","d6",  damageType = "P", fatalDie = "d10"),
    PF2eWeapon("Double-Barreled Pistol", "advanced","d4",  damageType = "P", fatalDie = "d8"),
    PF2eWeapon("Flintlock Musket",       "advanced","d6",  damageType = "P", fatalDie = "d10"),
    PF2eWeapon("Flintlock Pistol",       "advanced","d4",  damageType = "P", fatalDie = "d8"),
    PF2eWeapon("Repeating Crossbow",     "advanced","d8",  damageType = "P", deadlyDie = "d10"),
    PF2eWeapon("Repeating Hand Crossbow","advanced","d6",  damageType = "P", deadlyDie = "d8"),
    PF2eWeapon("Repeating Heavy Crossbow","advanced","d10", damageType = "P", deadlyDie = "d10"),
).sortedBy { it.name }
