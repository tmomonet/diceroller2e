# Implementation Plan — Feature 001

## Architecture

```
app/
  src/
    main/
      java/edu/cnm/deepdive/diceroller/
        domain/
          enums/          ← ProficiencyRank, BonusType, AppliesTo, MagicTradition, CastingType, RollType, HeightenType
          db/
            Converters.kt ← @ProvidedTypeConverter, all TypeConverter methods
          engine/
            model/        ← TermResult, RollResult
            DiceParser.kt ← recursive-descent parser for spec §5.1 grammar
            DiceRoller.kt ← rolls parsed expression, returns RollResult
            AcBandClassifier.kt ← band + nat20/nat1 detection
          formula/
            Pf2eFormulas.kt ← abilityMod, proficiencyBonus, buffStack, skillTotal
    test/
      java/edu/cnm/deepdive/diceroller/
        engine/
          DiceParserTest.kt
          DiceRollerTest.kt
          AcBandClassifierTest.kt
        formula/
          Pf2eFormulasTest.kt
```

## Implementation Order

1. **Gradle migration** — prerequisite for everything; must compile before any Kotlin is written
2. **Enums** — no dependencies; foundational types
3. **Converters** — depends on enums
4. **Domain model classes** — `TermResult`, `RollResult` (pure data, no deps)
5. **DiceParser** — depends on domain models
6. **DiceRoller** — depends on parser + domain models
7. **AcBandClassifier** — depends on `RollType` enum only
8. **Pf2eFormulas** — depends on `ProficiencyRank`, `BonusType`, `BuffEntity` shape
9. **Unit tests** — depend on all of the above

## Key Decisions

- **Parser strategy:** Recursive-descent (hand-written, no ANTLR). Grammar is simple enough and avoids runtime library overhead.
- **Roller randomness:** `DiceRoller` accepts a `Random` parameter (default `Random.Default`) for deterministic testing.
- **Buff stacking:** `buffStack` takes `List<Pair<BonusType, Int>>` — caller filters by scope; function handles stacking rules.
- **No subtraction in expressions:** Grammar uses only `+`; negative flat terms (e.g., penalties) encoded as negative Int values passed from caller.
