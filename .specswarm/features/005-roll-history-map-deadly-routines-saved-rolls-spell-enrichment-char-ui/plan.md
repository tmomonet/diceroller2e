# Plan: Feature 005 — Roll History, MAP, Deadly/Fatal, Routines, Saved Rolls, Spell Enrichment, Character UI

## Technical Context

**Language**: Kotlin 1.9.24  
**Platform**: Android (minSdk 26, targetSdk 35), AGP 8.13.2  
**DI**: Hilt 2.51 — extend existing AppModule/DatabaseModule/RepositoryModule; no new modules  
**DB**: Room 2.6.1 — current version 1; single migration to version 2 (WeaponEntity columns only — Routine/RoutineStep/SavedRoll/SpellEntity already exist at version 1)  
**Networking**: OkHttp 4.12.0 (already in build.gradle.kts)  
**HTML parsing**: Jsoup 1.17.2 (already in build.gradle.kts)  
**JSON**: Moshi (already used by ImportMapper)  
**Navigation**: Navigation Component 2.7.7 (nav_graph.xml)  
**UI**: Material Components 2 (`Theme.MaterialComponents.DayNight.NoActionBar`) — do NOT use MD3 attributes like `?attr/colorOutline`  
**Testing**: JUnit 5 via `useJUnitPlatform()` — 282 existing JVM tests must continue to pass  

## Key Architectural Decisions

### DB migration strategy
Room is at version 1 with all existing entities (CharacterEntity, WeaponEntity, SpellEntity, SpellCasterEntity, RoutineEntity, RoutineStepEntity, SavedRollEntity, BuffEntity). The **only** schema change needed is adding three columns to the `weapon` table:
- `isAgile INTEGER NOT NULL DEFAULT 0`
- `deadlyDie TEXT NOT NULL DEFAULT ''`
- `fatalDie TEXT NOT NULL DEFAULT ''`

Bump AppDatabase to version 2 with one `Migration(1, 2)` object.

### RollHistoryViewModel — activity-scoped
`RollHistoryViewModel` lives at Activity scope (`activityViewModels()`) so all roll fragments share one instance. It holds an in-memory `ArrayDeque<RollHistoryEntry>` capped at 15. No Room persistence.

### MAP state
`strikeCount: MutableStateFlow<Int>` in `AttackRollViewModel` (0/1/2). Penalty: `[0, -5, -10]` standard, `[0, -4, -8]` agile. MAP also applied in `SpellRollViewModel` for spell attack rolls. Both VMs get a `resetStrikeCount()` function and reset on character change.

### Deadly/Fatal crit damage
`AttackRollViewModel.roll()` computes crit damage via dedicated helper logic:
- No deadly/fatal: crit = regular × 2
- deadlyDie set: crit = (regular × 2) + roll of 1 deadly die (or numDice-1 at +2/+3 potency)
- fatalDie set: crit = re-roll weapon dice at fatal die size × numDice + 1 extra fatal die

### Spell enrichment
`AonprdScraper` is a plain class (no Hilt) that takes an OkHttp `OkHttpClient` and a Jsoup parser strategy. Called from `SpellEnrichmentViewModel` on `Dispatchers.IO`.

### Character import + detail
`CharacterImportViewModel` wraps existing `ImportMapper.parse()` + `CharacterRepository.save()`. `CharacterDetailFragment` reads from `CharacterViewModel` (already activity-scoped).

### RoutineRunViewModel
Rolls all steps in parallel using `async/await` within `viewModelScope`. Each step result is a `StepResult` data class; combined damage summed after all parallel jobs complete.

## File Structure — New Files

```
ui/viewmodel/
  RollHistoryViewModel.kt
  CharacterImportViewModel.kt
  CharacterDetailViewModel.kt
  RoutineListViewModel.kt
  RoutineBuilderViewModel.kt
  RoutineRunViewModel.kt
  SavedRollsViewModel.kt
  SpellEnrichmentViewModel.kt

ui/fragment/
  RollHistoryFragment.kt
  CharacterImportFragment.kt
  CharacterDetailFragment.kt
  RoutineListFragment.kt
  RoutineBuilderFragment.kt
  RoutineRunFragment.kt
  SavedRollsFragment.kt
  SpellEnrichmentFragment.kt

ui/adapter/
  RollHistoryAdapter.kt
  RoutineListAdapter.kt
  RoutineStepBuilderAdapter.kt
  SavedRollsAdapter.kt

domain/model/
  RollHistoryEntry.kt

data/
  AonprdScraper.kt

res/layout/
  fragment_roll_history.xml
  fragment_character_import.xml
  fragment_character_detail.xml
  fragment_routine_list.xml
  fragment_routine_builder.xml
  fragment_routine_run.xml
  fragment_saved_rolls.xml
  fragment_spell_enrichment.xml
  item_roll_history.xml
  item_routine_list.xml
  item_routine_step_builder.xml
  item_saved_roll.xml
  item_step_result.xml
```

## Files Modified

```
domain/db/entity/WeaponEntity.kt          — add isAgile, deadlyDie, fatalDie
domain/db/AppDatabase.kt                  — version 1→2 + Migration object
data/pathbuilder/PathbuilderDto.kt        — add traits field to WeaponDto
data/pathbuilder/ImportMapper.kt          — parse traits for isAgile/deadlyDie/fatalDie
ui/viewmodel/AttackRollViewModel.kt       — MAP strikeCount + deadly/fatal crit + push history
ui/viewmodel/SpellRollViewModel.kt        — MAP for spell attacks + push history + basic save display
ui/viewmodel/DamageRollViewModel.kt       — push to history
ui/viewmodel/SkillRollViewModel.kt        — push to history
ui/viewmodel/SaveRollViewModel.kt         — push to history
ui/fragment/AttackRollFragment.kt         — MAP controls + crit breakdown
ui/fragment/SpellRollFragment.kt          — basic save table
ui/fragment/HomeFragment.kt               — import button → CharacterImportFragment, history FAB, routines chip, character card tap
res/navigation/nav_graph.xml              — 8 new fragment destinations
res/layout/fragment_home.xml              — add history FAB, routines chip
res/values/strings.xml                    — new strings
```
