# PF2e Dice Roller — Feature Specification

## 1. Overview

Android application for Pathfinder 2e players. Imports a Pathbuilder 2e character JSON export, supports attack/skill/save/damage rolls with PF2e rules, custom roll expressions, named routines, active buff tracking, and spell data enrichment via aonprd.com parsing.

**Scope:** Single-character for now; multi-character architecture prepared but not exposed in UI.

---

## Clarifications

### Session 2026-05-08

- Q: When a second Pathbuilder JSON is imported, what happens to the existing character? → A: Show a confirmation dialog ("This will replace your current character. Continue?"). On confirm, delete existing character and all cascaded children in a single @Transaction, then insert the new one. On cancel, abort with no DB change.
- Q: In the lores array — e.g. `[["Boneyard", 6]]` — what does the second value represent? → A: It is a `ProficiencyRank.bonus` value (0/2/4/6/8). Apply `ProficiencyRank.fromBonus(value).totalBonus(level)` — same formula as all other skills.
- Q: When an aonprd.com spell doesn't match any spell in the character's list by name, what should happen? → A: Reject with an error message. `SpellEntity.spellCasterId` remains non-nullable; no orphan rows are created.
- Q: Does modsJson ever contain bonus types other than Item Bonus? → A: Treat as opaque — store all subkeys from Pathbuilder as-is; roll formulas only read the "Item Bonus" subkey.
- Q: When the aonprd.com fetch or parse fails, what should the app do? → A: Emit an error state from `SpellEnrichmentViewModel` via `StateFlow`; Fragment observes and shows a Snackbar. Existing DB data is never modified on failure.

---

## 2. Architecture

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | XML layouts, ViewBinding, Navigation Component |
| DI | Hilt |
| Database | Room |
| HTTP | OkHttp |
| HTML Parsing | Jsoup |
| JSON | Moshi (with Kotlin codegen) |
| Async | Kotlin Coroutines + StateFlow |
| ViewModel | AndroidX ViewModel |

---

## 3. Enums & Type Converters

All enum columns are stored in Room via a shared `Converters` class annotated with `@ProvidedTypeConverter` and registered on the `@Database`.

```kotlin
enum class ProficiencyRank(val bonus: Int, val label: String) {
    UNTRAINED(0, "Untrained"),
    TRAINED(2, "Trained"),
    EXPERT(4, "Expert"),
    MASTER(6, "Master"),
    LEGENDARY(8, "Legendary");

    fun totalBonus(level: Int) = if (this == UNTRAINED) 0 else bonus + level

    companion object {
        fun fromBonus(value: Int) = entries.first { it.bonus == value }
    }
}

enum class BonusType { STATUS, CIRCUMSTANCE, ITEM, UNTYPED }

enum class AppliesTo {
    ALL_ATTACKS, ALL_DAMAGE,
    SPECIFIC_SKILL,
    FORTITUDE, REFLEX, WILL, ALL_SAVES,
    ALL
}

enum class MagicTradition { ARCANE, DIVINE, OCCULT, PRIMAL }

enum class CastingType { PREPARED, SPONTANEOUS, INNATE }

// RollType and HeightenType defined in sections 4 and 3.5 respectively;
// all use name-based String converters except ProficiencyRank which uses its Int bonus.
```

**TypeConverter strategy:**
- `ProficiencyRank` ↔ `Int`: via `rank.bonus` / `ProficiencyRank.fromBonus(value)`
- All other enums ↔ `String`: via `enum.name` / `enumValueOf<T>(value)`

One `Converters` class handles all types; registered once at the `@Database` level.

---

## 4. Room Data Model

### 4.1 `CharacterEntity`

```
id: Long (PK, autoGenerate)
name: String
className: String
level: Int
ancestry: String
heritage: String
background: String
keyAbility: String

// Ability scores (raw)
str: Int
dex: Int
con: Int
intelligence: Int
wis: Int
cha: Int

// Derived (computed at import, cached)
maxHp: Int          // ancestryhp + (classhp × level) + bonushp + (bonushpPerLevel × level)
speed: Int          // attributes.speed + attributes.speedBonus
ac: Int             // acTotal.acTotal
shieldBonus: Int    // acTotal.shieldBonus (parse as Int)

// Proficiency ranks — stored as Int (bonus value) via ProficiencyRank TypeConverter
profPerception: ProficiencyRank
profFortitude: ProficiencyRank
profReflex: ProficiencyRank
profWill: ProficiencyRank
profClassDC: ProficiencyRank
profAcrobatics: ProficiencyRank
profArcana: ProficiencyRank
profAthletics: ProficiencyRank
profCrafting: ProficiencyRank
profDeception: ProficiencyRank
profDiplomacy: ProficiencyRank
profIntimidation: ProficiencyRank
profMedicine: ProficiencyRank
profNature: ProficiencyRank
profOccultism: ProficiencyRank
profPerformance: ProficiencyRank
profReligion: ProficiencyRank
profSociety: ProficiencyRank
profStealth: ProficiencyRank
profSurvival: ProficiencyRank
profThievery: ProficiencyRank
profCastingArcane: ProficiencyRank
profCastingDivine: ProficiencyRank
profCastingOccult: ProficiencyRank
profCastingPrimal: ProficiencyRank

// Item/other mods — stored as JSON blob
// Structure: Map<String, Map<String, Int>>
// e.g. {"Intimidation": {"Item Bonus": 1}, "Fortitude": {"Item Bonus": 1}}
// modsJson is opaque: all subkeys from Pathbuilder are stored as-is.
// Only "Item Bonus" subkeys are read by skill/save roll formulas; other subkeys are preserved but unused.
modsJson: String

// Serialized List<LoreJson> — custom INT-based skill entries
loreSkillsJson: String

rawJson: String     // full original Pathbuilder export for re-parsing
```

**Proficiency bonus formula:** `rank.totalBonus(character.level)` — encapsulated on the enum.

### 4.2 `WeaponEntity`

```
id: Long (PK, autoGenerate)
characterId: Long (FK → CharacterEntity, CASCADE)
name: String
displayName: String
prof: String            // simple / martial / advanced / unarmed
dieSize: Int            // 4 / 6 / 8 / 10 / 12
numDice: Int            // derived from striking rune (see below)
damageType: String      // B / P / S
damageBonus: Int        // pre-calculated flat bonus from Pathbuilder
totalAttackBonus: Int   // pre-calculated from Pathbuilder weapon.attack
extraDamageJson: String // serialized List<String>, e.g. ["1d6 Spirit"]
runesJson: String       // serialized List<String>
potency: Int            // potency bonus (display only — already in totalAttackBonus)
```

**Striking rune → `numDice` mapping:**

| `str` field | `numDice` |
|---|---|
| `""` | 1 |
| `"striking"` | 2 |
| `"greaterStriking"` | 3 |
| `"majorStriking"` | 4 |

### 4.3 `SpellCasterEntity`

```
id: Long (PK, autoGenerate)
characterId: Long (FK, CASCADE)
name: String                // e.g. "Well Awakening"
tradition: MagicTradition   // stored as String via TypeConverter
castingType: CastingType    // stored as String via TypeConverter
ability: String             // str / dex / con / int / wis / cha
proficiencyRank: ProficiencyRank
innate: Boolean
perDayJson: String          // serialized Int[11] — index = spell level
```

### 4.4 `SpellEntity`

```
id: Long (PK, autoGenerate)
spellCasterId: Long (FK, CASCADE)
spellLevel: Int
name: String

// AON-enriched fields (nullable until fetched)
aonUrl: String?
traits: String?
castingTime: String?
range: String?
area: String?
targets: String?
savingThrow: String?        // "Reflex" / "Will" / "Fortitude" / null
isBasicSave: Boolean
duration: String?
description: String?
baseDamageExpression: String?   // e.g. "4d6(fire)" at base level
heightenRulesJson: String?      // serialized List<HeightenRule>
baseSpellLevel: Int?
```

### 4.5 `HeightenRule` (serialized within SpellEntity)

```kotlin
data class HeightenRule(
    val type: HeightenType,
    val levelInterval: Int?,
    val atLevel: Int?,
    val additionalDamage: String?,
    val rawText: String
)

enum class HeightenType { PER_LEVEL, SPECIFIC }
```

### 4.6 `SavedRollEntity`

```
id: Long (PK, autoGenerate)
characterId: Long?          // null = global
name: String
expression: String          // e.g. "2d8+4+1d6(fire)"
rollType: RollType          // stored as String via TypeConverter
description: String?
```

### 4.7 `RoutineEntity`

```
id: Long (PK, autoGenerate)
characterId: Long?
name: String
description: String?
```

### 4.8 `RoutineStepEntity`

```
id: Long (PK, autoGenerate)
routineId: Long (FK → RoutineEntity, CASCADE)
stepOrder: Int
label: String
hasAttackRoll: Boolean
mapPenalty: Int             // 0 / -5 / -10 (user-configured per step)
agile: Boolean
attackBonusOverride: Int?
weaponId: Long?
damageExpression: String
critDamageExpression: String
```

### 4.9 `BuffEntity`

```
id: Long (PK, autoGenerate)
characterId: Long (FK, CASCADE)
name: String
bonusType: BonusType        // stored as String via TypeConverter
value: Int                  // positive = bonus, negative = penalty
appliesTo: AppliesTo        // stored as String via TypeConverter
specificTarget: String?
active: Boolean
```

---

## 5. Dice Expression Engine

### 5.1 Grammar

```
expression  := term ('+' term)*
term        := dice_term | flat_term
dice_term   := INT 'd' INT type_tag?
flat_term   := INT type_tag?
type_tag    := '(' WORD ')'
```

Examples:
- `2d8+4` → two terms, both implicitly the weapon's base damage type
- `2d8+4+1d6(fire)` → 2d8+4 [base type], 1d6 [fire]
- `3d12+9+1d6(spirit)` → 3d12+9 [base type], 1d6 [spirit]
- `10d6(fire)` → 10d6 [fire] (spell, explicit type)

Implicit type resolution: the calling context supplies the default type.

### 5.2 Roll Result Types

```kotlin
data class TermResult(
    val expression: String,
    val rolls: List<Int>,
    val damageType: String,
    val subtotal: Int
)

data class RollResult(
    val terms: List<TermResult>,
    val total: Int,
    val dieface: Int?   // d20 face for ATTACK/SKILL/SAVE rolls
)
```

### 5.3 Roll Types

```kotlin
enum class RollType {
    ATTACK,     // d20 + attack bonus → AC band display
    SKILL,      // d20 + skill modifier → flat result
    SAVE,       // d20 + save modifier → flat result
    DAMAGE,     // expression → regular + crit display
    CUSTOM      // expression → flat result
}
```

### 5.4 Crit Damage Rule

Standard PF2e: **double the total damage result**.
`critTotal = regularTotal × 2`

---

## 6. Attack Roll — AC Band Display

Given roll result `R = d20_face + totalAttackBonus`:

| Band | AC Range | Label |
|---|---|---|
| Crit Success | AC ≤ R − 10 | **CRIT** |
| Success | R−9 ≤ AC ≤ R | **HIT** |
| Failure | R+1 ≤ AC ≤ R+10 | **MISS** |
| Crit Failure | AC ≥ R+11 | **CRIT MISS** |

**Nat 20 / Nat 1:** Banner only — bands never shifted programmatically.

**Display layout:**
```
Roll: 24   (d20: 11  +13 mod)
─────────────────────────────
AC ≤ 14   │ CRIT   │ 18 dmg  (9 × 2)
AC 15–24  │  HIT   │  9 dmg  [2,3,1 + 3]
AC 25–34  │  MISS  │  —
AC ≥ 35   │ C.MISS │  —
```

---

## 7. Skill & Save Rolls

### 7.1 Skill Check
```
total = d20 + ability_mod + proficiency_bonus + item_bonus + active_buffs
```
- `ability_mod` = `(score − 10) / 2`
- `proficiency_bonus` = `rank.totalBonus(level)`
- `item_bonus` = from `modsJson` (key: skill display name, subkey: "Item Bonus")

### 7.2 Saves
| Save | Ability |
|---|---|
| Fortitude | CON |
| Reflex | DEX |
| Will | WIS |

### 7.3 Lore Skills
Stored in `loreSkillsJson` on CharacterEntity. INT-based. Displayed alongside standard skills in the skill roll picker. Display name: "{Name} Lore".

The second value in the `lores` Pathbuilder array (e.g., `[["Boneyard", 6]]`) is a `ProficiencyRank.bonus` value (0/2/4/6/8). Use `ProficiencyRank.fromBonus(value).totalBonus(level)` — the same formula as all other proficiency-ranked skills. Do **not** treat it as a pre-calculated total.

**Lore roll formula:** `total = d20 + INT_mod + ProficiencyRank.fromBonus(loreBonus).totalBonus(level) + item_bonus + active_buffs`

---

## 8. Buff System

### 8.1 Stacking Rules
| Type | Rule |
|---|---|
| STATUS | Take highest bonus; most negative penalty |
| CIRCUMSTANCE | Same |
| ITEM | Same |
| UNTYPED | All stack |

### 8.2 UI
- Collapsible buff panel on all roll screens
- Add buff: name, BonusType dropdown, signed int, AppliesTo scope
- Toggle active/inactive without deleting
- Persisted in Room per character

---

## 9. Pathbuilder JSON Import

### 9.1 Flow
1. User pastes raw JSON or reads from clipboard
2. Validate: `success == true`, `build` present
3. If a character already exists in the DB, show a confirmation dialog: "This will replace your current character. Continue?" — Cancel aborts with no DB change; Confirm proceeds.
4. `ImportMapper.parse()` → `PendingImport`
5. `CharacterRepository.importCharacter(PendingImport)` — single `@Transaction`: delete existing character + all cascaded children, then insert new
6. Show import summary

### 9.2 HP Formula
```kotlin
val maxHp = ancestryhp + (classhp * level) + bonushp + (bonushpPerLevel * level)
```

### 9.3 Key Field Mappings
- `weapon.attack` → `totalAttackBonus` (pre-calculated, use directly)
- `weapon.die` → parse "d8" to dieSize = 8
- `weapon.str` → striking rune → numDice
- `weapon.extraDamage` → `["1d6 Spirit"]` → extraDamageJson
- `acTotal.shieldBonus` → String "2" → `toIntOrNull() ?: 0`
- `spellCasters[].proficiency` → `ProficiencyRank.fromBonus()`
- `lores` → `[["Boneyard", 6], ...]` → `loreSkillsJson` (LoreAdapter trims whitespace)

---

## 10. Spell Enrichment (aonprd.com)

### 10.1 Flow
1. User pastes aonprd.com spell URL
2. OkHttp fetches HTML
3. Jsoup parses: name, traits, cast/range/area/targets/duration, saving throw, base damage, heightening rules
4. Matched to `SpellEntity` by name (case-insensitive) — if no match found, reject with an error: "No spell named '{name}' found in your spell list." No new SpellEntity is created. `SpellEntity.spellCasterId` remains non-nullable.

**Failure handling:** Network errors, timeouts, and parse failures emit an error state from `SpellEnrichmentViewModel` via `StateFlow`. The Fragment observes and displays a Snackbar. Existing DB enrichment for the spell is never modified on failure.

### 10.2 Heightening Parse
- `Heightened (+N)` → `HeightenRule(PER_LEVEL, levelInterval=N)`
- `Heightened (Nth)` → `HeightenRule(SPECIFIC, atLevel=N)`

### 10.3 Cast Level Selection
- User picks cast level → app resolves damage expression
- PER_LEVEL: `base + (additional × (castLevel - baseLevel))`
- SPECIFIC: rule matching `atLevel == castLevel`, else nearest below

### 10.4 Basic Save Display
```
Critical Success │  No damage
Success          │  D ÷ 2
Failure          │  D
Critical Failure │  D × 2
```

---

## 11. Routines

### 11.1 Step Config
- Label, hasAttackRoll, mapPenalty (0/-5/-10, user-set), weaponId (optional), damageExpression, critDamageExpression

### 11.2 Run Display
Each step → card showing AR + AC band table + damage. All cards shown simultaneously after "Roll Routine".

**Double Slice example:** Two steps, both MAP 0 (explicitly configured).

---

## 12. Custom Saved Rolls
- Expression validated by parser before save
- RollType determines display mode
- Global or character-scoped

---

## 13. Navigation Structure

```
MainActivity (single NavHost)
├── HomeFragment               character header + quick-action chips
├── CharacterImportFragment    paste JSON → preview → import
├── CharacterDetailFragment    read-only sheet
├── RollHubFragment
│   ├── AttackRollFragment     weapon picker → roll → AC band card
│   ├── SkillRollFragment      skill/lore/perception picker → roll
│   ├── SaveRollFragment       save picker → roll
│   ├── DamageRollFragment     weapon or custom → roll → regular + crit
│   └── SpellRollFragment      spell picker + cast level → roll
├── RoutineListFragment
│   ├── RoutineBuilderFragment
│   └── RoutineRunFragment
├── SavedRollsFragment
├── BuffsFragment
└── SpellEnrichmentFragment
```

---

## 14. Dependencies

```kotlin
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")
implementation("com.google.dagger:hilt-android:2.51")
kapt("com.google.dagger:hilt-compiler:2.51")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("org.jsoup:jsoup:1.17.2")
implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
kapt("com.squareup.moshi:moshi-kotlin-codegen:1.15.1")
implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
```

---

## 15. Open Questions / Deferred

- **Initiative / encounter tracking**: deferred
- **Condition tracking**: deferred — buffs system partially covers this manually
- **Item enrichment from aonprd**: same scrape flow as spells; deferred
- **Multi-character**: Room schema supports it via `characterId` FKs; single-character UI for now
- **Spring Boot + MySQL backend**: Repository abstraction allows swap without ViewModel changes
- **Lore skills**: INT-based, parsed from `lores[]`, stored as JSON blob in CharacterEntity
