# Feature 003 — Roll Engine, ViewModels & Roll UI

## Summary

Wire the existing dice engine and PF2e formulas to Room entities via a pure-Kotlin RollEngine,
then expose each roll type through a @HiltViewModel + Fragment pair. Wire navigation via a single
NavHost in MainActivity. Implement the buff system UI (add / toggle / delete).

## In scope

- BonusCalculator — filters BuffEntity list by AppliesTo scope → List<Pair<BonusType, Int>>
- RollEngine — pure Kotlin, uses DiceRoller + Pf2eFormulas; one method per roll type
- HeightenResolver — resolves spell damage expression for a given cast level
- DamageExpressionBuilder — builds weapon damage expression string from WeaponEntity
- CharacterViewModel (shared, @HiltViewModel) — single character + weapons + casters StateFlow
- AttackRollViewModel / Fragment — weapon picker, d20+bonus, AC band table
- SkillRollViewModel / Fragment — skill+lore+perception picker, full skill formula
- SaveRollViewModel / Fragment — Fortitude/Reflex/Will picker
- DamageRollViewModel / Fragment — weapon source or custom expression, regular + crit display
- SpellRollViewModel / Fragment — spell picker, cast level, heightened damage expression
- BuffViewModel / BuffsFragment — add/toggle/delete buffs per character
- HomeFragment — character header + quick-action chips navigating to each roll type
- RollHubFragment — grid of roll-type entry points
- NavHost wiring in MainActivity with BottomNavigationView
- Unit tests: BonusCalculator, RollEngine, HeightenResolver

## Out of scope (future phases)

- CharacterImportFragment / CharacterDetailFragment (Phase 4)
- Routines, SavedRolls, SpellEnrichment (Phase 5)
