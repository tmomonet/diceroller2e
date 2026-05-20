# Tasks: Feature 005

## Phase 1 — DB Migration + WeaponEntity

- [X] T001: WeaponEntity.kt — add isAgile: Boolean, deadlyDie: String, fatalDie: String fields (defaults false/"")
- [X] T002: AppDatabase.kt — bump version 1→2; add MIGRATION_1_2 object (ALTER TABLE weapon ADD COLUMN for each new field)
- [ ] T003: PathbuilderDto.kt — add traits: List<String> = emptyList() to WeaponDto
- [ ] T004: ImportMapper.kt — parse traits list to populate isAgile, deadlyDie, fatalDie on WeaponEntity

## Phase 2 — Roll History (US1)

- [ ] T005: RollHistoryEntry.kt — data class (timestamp, label, rollType, expression, dieface, total, damage?)
- [ ] T006: RollHistoryViewModel.kt — ArrayDeque<RollHistoryEntry> cap 15, push()/clear(), StateFlow<List<>>
- [ ] T007: item_roll_history.xml — single-row layout (timestamp, label, total)
- [ ] T008: RollHistoryAdapter.kt — RecyclerView adapter
- [ ] T009: fragment_roll_history.xml — RecyclerView + clear-all button
- [ ] T010: RollHistoryFragment.kt — collects list, wire clear button
- [ ] T011: AttackRollViewModel.kt — push RollHistoryEntry after successful roll (activityViewModels via SavedStateHandle? — pass as constructor dep? No: use shared-VM pattern via fragment, pass historyVm in roll call)

## Phase 3 — Multiple Attack Penalty (US2)

- [ ] T012: AttackRollViewModel.kt — strikeCount StateFlow<Int>, mapPenalty computed val, resetStrikeCount(), incrementStrike(); update roll() to apply MAP; reset on selectWeapon
- [ ] T013: AttackRollFragment.kt — add strike counter row (Strike 1/2/3 chip group or +/- buttons + reset)
- [ ] T014: SpellRollViewModel.kt — strikeCount + MAP for spell attack rolls

## Phase 4 — Deadly / Fatal Dice (US3)

- [ ] T015: AttackRollViewModel.kt — replace critDamage = regular×2 with computeCritDamage(weapon, regular) that accounts for deadlyDie/fatalDie
- [ ] T016: RollEngine.kt — add rollDie(dieFace: Int): Int helper; add computeDeadlyCrit / computeFatalCrit functions
- [ ] T017: AttackRollFragment.kt — show crit damage breakdown line on result card (deadly/fatal annotation)

## Phase 5 — Character Import + Detail (US4)

- [ ] T018: CharacterImportViewModel.kt — parseJson(json): preview StateFlow; confirmImport(): calls ImportMapper + CharacterRepository.save
- [ ] T019: fragment_character_import.xml — multiline TextInputEditText (paste JSON), preview card, confirm/cancel buttons
- [ ] T020: CharacterImportFragment.kt — clipboard paste helper, observe preview/error, confirm navigates back
- [ ] T021: CharacterDetailViewModel.kt — expose character + computed save totals + skill list from CharacterViewModel
- [ ] T022: fragment_character_detail.xml — scrollable sheet: ability scores, saves, AC/HP/speed/perception, skills list
- [ ] T023: CharacterDetailFragment.kt — collects from CharacterDetailViewModel, read-only display
- [ ] T024: HomeFragment.kt — characterCard click → CharacterDetailFragment; btnImportPathbuilder → CharacterImportFragment; add history FAB + routines chip
- [ ] T025: fragment_home.xml — add history FAB + routines chip

## Phase 6 — Routines (US5)

- [ ] T026: RoutineListViewModel.kt — collect routines list from RoutineRepository; deleteRoutine()
- [ ] T027: item_routine_list.xml
- [ ] T028: RoutineListAdapter.kt — run/edit/delete callbacks
- [ ] T029: fragment_routine_list.xml — RecyclerView + add FAB
- [ ] T030: RoutineListFragment.kt — nav to builder (add/edit), nav to run
- [ ] T031: RoutineBuilderViewModel.kt — draft RoutineEntity + list<RoutineStepEntity>; addStep/removeStep/reorder; save()
- [ ] T032: item_routine_step_builder.xml — step row (label, hasAttack toggle, weapon spinner, damage expr)
- [ ] T033: RoutineStepBuilderAdapter.kt
- [ ] T034: fragment_routine_builder.xml — name/desc fields + step RecyclerView + add-step button + save button
- [ ] T035: RoutineBuilderFragment.kt — receives optional routineId arg for edit mode
- [ ] T036: RoutineRunViewModel.kt — launch all steps async, collect StepResult list + combinedDamage StateFlow
- [ ] T037: item_step_result.xml — AC band card layout for one step result
- [ ] T038: fragment_routine_run.xml — RecyclerView of step results + combined damage footer
- [ ] T039: RoutineRunFragment.kt — receives routineId, observe results

## Phase 7 — Saved Rolls (US6)

- [ ] T040: SavedRollsViewModel.kt — global + character flows from SavedRollDao; roll(entry); upsert/delete
- [ ] T041: item_saved_roll.xml
- [ ] T042: SavedRollsAdapter.kt — tap→roll, long-press→edit/delete
- [ ] T043: fragment_saved_rolls.xml — two-section list (Global / Character)
- [ ] T044: SavedRollsFragment.kt — bottom sheet for add/edit; observe results

## Phase 8 — Spell Enrichment (US7)

- [ ] T045: AonprdScraper.kt — OkHttp fetch + Jsoup parse: name, traits, savingThrow, isBasicSave, baseDamageExpression, heightenRulesJson
- [ ] T046: SpellEnrichmentViewModel.kt — url StateFlow, fetch(), loading/error/preview states; save() calls SpellRepository
- [ ] T047: fragment_spell_enrichment.xml — URL input, Fetch button, loading indicator, preview card, Save button
- [ ] T048: SpellEnrichmentFragment.kt — observe states, show Snackbar on error

## Phase 9 — Navigation + HomeFragment wiring

- [ ] T049: nav_graph.xml — add 8 new fragment destinations with actions
- [ ] T050: HomeFragment.kt — wire all new nav actions (import, history, routines chip)

## Phase 10 — Basic save spell display + SpellRollFragment MAP

- [ ] T051: SpellRollFragment.kt — show basic save damage table (Crit Success=0, Success=half, Fail=full, Crit Fail=double) when isBasicSave=true

## Phase 11 — String resources

- [ ] T052: strings.xml — add all new string resources

## Dependencies

- T003 must complete before T004
- T001, T002 must complete before any run (compile dependency)
- T005, T006 must complete before T010, T011 (roll history push)
- T012 must complete before T013 (MAP ViewModel before Fragment)
- T015, T016 must complete before T017
- T018 before T020; T021 before T023; T024 after T020, T023
- T026-T030 before T031-T035; T036-T039 after T031-T035
- T049 before T050
- T052 can run any time but must be complete before compile

## Notes

- All coroutine calls to OkHttp/Jsoup must use withContext(Dispatchers.IO)
- No `?attr/colorOutline` anywhere — use `@color/divider` or standard MD2 attributes
- activityViewModels() for RollHistoryViewModel; fragment-local viewModels() for all others
- All ViewModel push-to-history: call historyVm.push(entry) after successful roll result assignment
- RoutineRunFragment passes historyVm to RoutineRunViewModel through the roll call
