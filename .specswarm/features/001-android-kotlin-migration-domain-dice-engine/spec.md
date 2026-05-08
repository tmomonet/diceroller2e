# Feature 001 — Android Kotlin Migration + Domain Layer + Dice Engine

## Summary

Migrate the project from a plain Java Gradle stub to a fully wired Android Kotlin application, then implement the complete pure-Kotlin domain layer: all enums, type converters, the dice expression engine, the AC band classifier, and PF2e roll formulas. This phase produces everything that is independently testable on the JVM without an Android emulator.

## Acceptance Criteria

- `build.gradle.kts` uses `com.android.application` + `kotlin-android` + `kotlin-kapt`; all spec §14 dependencies declared; project syncs clean in Android Studio
- All enums from spec §3 exist with correct entries and behaviour (`ProficiencyRank.totalBonus`, `ProficiencyRank.fromBonus`, `BonusType`, `AppliesTo`, `MagicTradition`, `CastingType`, `RollType`, `HeightenType`)
- `Converters` class handles all Room TypeConverters: `Int` for `ProficiencyRank`, `String/name` for all others
- Dice expression parser accepts the spec §5.1 grammar and rejects malformed input
- `DiceRoller` produces `RollResult`/`TermResult` with correct multi-term sums and type tags
- `AcBandClassifier` returns correct band at every crit/hit/miss/crit-miss boundary including nat-20 and nat-1 flags
- PF2e formula functions (`abilityMod`, `skillTotal`, `buffStack`) are pure Kotlin with no Android imports
- Buff stacking respects spec §8.1 (STATUS/CIRCUMSTANCE/ITEM: highest bonus + most-negative penalty; UNTYPED: all stack)
- All modules covered ≥ 95% by JUnit 5 unit tests runnable with `./gradlew test`

## Scope

**In:** Gradle migration, enums, Converters, dice engine, AC band classifier, PF2e formula functions, unit tests.

**Out:** Room entities/DAOs, Hilt modules, Pathbuilder import, UI, ViewModel, network code.

## Technical Notes

- No Android framework imports (`android.*`, `androidx.*`) anywhere in `engine/` or `formula/` packages
- `Converters` class must use `@ProvidedTypeConverter` so Room doesn't instantiate it — registered at `@Database` level later
- Parser handles only `+` as separator (spec grammar); subtraction is not supported
- Nat-20 and nat-1 are flags on `RollResult.dieface`; they do not shift AC bands programmatically
