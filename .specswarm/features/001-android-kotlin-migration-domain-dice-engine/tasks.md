# Tasks — Feature 001

### T001 · Gradle migration
Replace java plugin with Android + Kotlin + kapt; add all spec §14 deps; configure minSdk/targetSdk.

### T002 · Enums
Implement all 8 enums from spec §3 in `domain/enums/`.

### T003 · Converters
`@ProvidedTypeConverter` class with all TypeConverter methods; Int↔ProficiencyRank, String↔all others.

### T004 · Domain model data classes
`TermResult` and `RollResult` in `domain/engine/model/`.

### T005 · DiceParser
Recursive-descent parser for spec §5.1 grammar; returns `List<ParsedTerm>`; throws on malformed input.

### T006 · DiceRoller
Rolls a `List<ParsedTerm>` with injected `Random`; returns `RollResult`; crit = total × 2.

### T007 · AcBandClassifier
Given `dieface + bonus`, classify into CRIT/HIT/MISS/CRIT_MISS band; nat-20/nat-1 flags.

### T008 · Pf2eFormulas
Pure functions: `abilityMod`, `proficiencyBonus`, `buffStack` (stacking rules), `skillTotal`.

### T009 · Unit tests — parser
Valid expressions, empty input, malformed tokens, type tags.

### T010 · Unit tests — roller
d20 in-range, multi-term sums, type tag assignment, crit doubling.

### T011 · Unit tests — AC band classifier
Boundary values, nat-20/nat-1 flag detection.

### T012 · Unit tests — PF2e formulas
All ProficiencyRank × level combos, ability mod, buff stacking rules (STATUS/CIRCUMSTANCE/ITEM/UNTYPED).
