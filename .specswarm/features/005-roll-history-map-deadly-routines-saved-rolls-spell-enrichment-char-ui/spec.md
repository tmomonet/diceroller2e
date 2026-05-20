---
parent_branch: 004-null-safety-manual-modifier-mode
feature_number: "005"
status: In Progress
created_at: 2026-05-13T00:00:00-07:00
---

# Feature: Roll History, MAP, Deadly/Fatal, Routines, Saved Rolls, Spell Enrichment, Character UI

## Overview

Complete the remaining feature surfaces of the PF2e Dice Roller Android app. This feature delivers:
roll history (last 15 rolls, in-memory), multiple attack penalty with agile weapon support,
deadly/fatal weapon traits affecting crit damage, merged attack+damage result display, character
import and detail UI, a routine builder/runner, saved roll library, and spell enrichment via
aonprd.com scraping. Reference spec: docs/pf2e-diceroller-spec.md §9–§13.

## User Scenarios

**US1 — Roll History**: User rolls an attack, navigates to history, sees the last 15 rolls with
labels, totals, and damage. Can clear all history with one tap.

**US2 — Multiple Attack Penalty**: User makes a first strike (full bonus), taps "Strike 2",
rolls at -5 (or -4 agile), taps "Strike 3", rolls at -10 (or -8 agile). Resets between rounds.

**US3 — Deadly/Fatal Crits**: User's weapon has deadly d10. On a nat 20 / crit result, the
app automatically adds the deadly die to crit damage and shows the breakdown.

**US4 — Character Import UI**: User pastes Pathbuilder JSON, sees a preview summary (name,
class, level, weapon count, spell count), confirms, and the character is saved. Tapping the
character header navigates to a read-only detail sheet.

**US5 — Routine Builder/Runner**: User builds a two-step routine (Flurry of Blows: Strikes 1
and 2), taps Run, sees both results simultaneously as AC band cards with a combined damage total.

**US6 — Saved Rolls**: User saves "Fireball 5th level" as a saved roll. From the saved rolls
screen, taps it to roll immediately. Can save global or character-scoped rolls.

**US7 — Spell Enrichment**: User opens a fireball spell entry, taps Enrich, pastes/types the
aonprd.com URL, app fetches and parses damage expression and heighten rules, previews them, and
saves to the matched SpellEntity.

## Functional Requirements

### Roll History
- FR1.1: Maintain an in-memory ring buffer of the last 15 roll results (no Room persistence).
- FR1.2: Each history entry records: timestamp, label, roll type, expression/modifier, dieface, total, optional damage.
- FR1.3: Every successful roll from any roll ViewModel pushes to a shared RollHistoryViewModel.
- FR1.4: RollHistoryFragment shows entries in reverse-chronological order with swipe-to-clear-all.

### Multiple Attack Penalty
- FR2.1: AttackRollViewModel tracks strikeCount (0, 1, 2); penalty is 0 / -5 / -10 standard or 0 / -4 / -8 agile.
- FR2.2: WeaponEntity gains isAgile: Boolean column (Room migration); parsed from Pathbuilder traits JSON.
- FR2.3: UI shows current strike number and penalty; user can increment or reset.
- FR2.4: strikeCount resets when character changes or user taps reset.
- FR2.5: MAP applies to spell attack rolls in SpellRollViewModel.

### Deadly / Fatal Dice
- FR3.1: WeaponEntity gains deadlyDie: String and fatalDie: String (Room migration, default "").
- FR3.2: Parsed from Pathbuilder weapon traits (e.g. "deadly-d10", "fatal-d12").
- FR3.3: On crit with deadly weapon: add 1 × deadlyDie to damage total.
- FR3.4: On crit with fatal weapon: replace weapon die with fatalDie and add 1 extra fatalDie roll.
- FR3.5: Crit damage breakdown shown on attack result card.

### Merged Attack + Damage Display
- FR4.1: AttackRollFragment result card shows d20 face, total attack, AC band table, regular damage, crit damage in one card.
- FR4.2: SpellRollFragment result shows spell attack + damage merged for attack spells.
- FR4.3: Basic save spells always show four-row damage table: Crit Success=0, Success=half, Failure=full, Crit Failure=double.
- FR4.4: DamageRollFragment remains a standalone screen.

### Character Import UI
- FR5.1: CharacterImportFragment accepts pasted JSON via clipboard or manual text input.
- FR5.2: Shows scrollable preview: name, class, level, weapon count, spell caster count.
- FR5.3: Confirm button triggers existing ImportMapper pipeline and saves to Room.
- FR5.4: CharacterDetailFragment shows read-only: ability scores, saves (Fortitude/Reflex/Will totals), all skills with total modifiers, AC, HP, speed, perception.
- FR5.5: HomeFragment character header is tappable → CharacterDetailFragment.
- FR5.6: HomeFragment Import button → CharacterImportFragment.

### Routines
- FR6.1: Room tables: RoutineEntity (id, name, description), RoutineStepEntity (id, routineId, position, label, hasAttackRoll, mapStep Int, weaponId Long?, damageExpression, critDamageExpression).
- FR6.2: RoutineBuilderFragment: add/reorder/delete steps; weapon picker for attack steps; expression fields for damage.
- FR6.3: RoutineListFragment: list with run/edit/delete actions.
- FR6.4: RoutineRunFragment: rolls all steps in parallel, shows each as an AC band card, combined damage total at bottom.

### Saved Rolls
- FR7.1: Room table: SavedRollEntity (id, name, description, rollType, expression, characterId Long?).
- FR7.2: SavedRollsFragment: Global and Character-scoped sections; tap to roll, long-press to edit/delete.
- FR7.3: Add/edit bottom sheet: name, description, rollType picker, expression with live DiceParser validation.

### Spell Enrichment
- FR8.1: SpellEnrichmentFragment: URL input, Fetch button, loading state, parsed preview, Save button.
- FR8.2: OkHttp fetch on Dispatchers.IO; Jsoup parse for name, traits, saving throw, isBasicSave, baseDamageExpression, heightenRulesJson.
- FR8.3: Heightened (+N) → PER_LEVEL; Heightened (Nth) → SPECIFIC type.
- FR8.4: Matched to SpellEntity by name (case-insensitive); stored standalone if no match.
- FR8.5: Errors shown as Snackbar.

## Success Criteria

- SC1: A roll made on any screen appears in history within 1 second and persists until cleared or 15th entry is pushed out.
- SC2: MAP penalties apply correctly for standard and agile weapons; strike counter is visible and resettable.
- SC3: Crit damage for deadly/fatal weapons matches PF2e rules and is shown in the result card.
- SC4: Pasting a valid Pathbuilder JSON in CharacterImportFragment saves the character without errors.
- SC5: A routine with 2 steps rolls both simultaneously and shows combined damage.
- SC6: A saved roll can be created, rolled, edited, and deleted without app restart.
- SC7: Fetching an aonprd.com spell page populates the damage expression and saves correctly.
- SC8: All 282 existing JVM tests continue to pass; new engine tests added for deadly/fatal.

## Key Entities

- RollHistoryEntry (in-memory data class)
- WeaponEntity (+ isAgile, deadlyDie, fatalDie columns via migration)
- RoutineEntity, RoutineStepEntity (new Room tables)
- SavedRollEntity (new Room table)
- SpellEntity (existing, enriched via scraper)

## Assumptions

- OkHttp is not yet a dependency; will be added alongside Jsoup in build.gradle.kts.
- Room database version will increment twice (weapon migration, then routine/saved-roll tables).
- The existing AppModule provides the Room database; new DAOs will be bound there.
- aonprd.com HTML structure is stable enough for CSS-selector-based Jsoup parsing.
- Agile trait is stored as a JSON string array in Pathbuilder export; parsed with existing simple-array parser.
- No new Hilt modules needed; extend existing AppModule bindings.
- Manual mode continues to work on all screens without modification.
- DiceParser subtraction support (negative flat terms) is out of scope; negative damage bonuses remain caught by try/catch and shown as errors.
