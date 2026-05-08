# Project Constitution — diceroller2e
<!-- Created by /specswarm:init — 2026-05-08 -->

## Project Identity

**Name:** diceroller2e  
**Domain:** Android application for Pathfinder 2e players  
**Scope:** Single-character dice roller with Pathbuilder 2e JSON import, PF2e roll rules, buff tracking, spell enrichment, and named routines

---

## Governing Principles

### 1. Single Responsibility
Every class, function, and module does one thing. ViewModels expose state; Repositories handle data; the dice engine handles math. Never let layers bleed into each other.

### 2. DRY (Don't Repeat Yourself)
Shared logic lives in one place. PF2e formulas (proficiency bonus, ability modifier, buff stacking) are defined once and referenced everywhere — never copy-pasted into fragments or ViewModels.

### 3. SOLID Architecture
- **S** — One class, one job.
- **O** — Extend via new classes, not edits to existing ones.
- **L** — Subtypes are substitutable (use interfaces for Repository layer).
- **I** — Prefer narrow interfaces over fat ones.
- **D** — Depend on abstractions; inject via Hilt, not direct instantiation.

### 4. Type Safety Over Convenience
Prefer strongly-typed enums (`ProficiencyRank`, `BonusType`, `RollType`) over raw strings or magic numbers. Room TypeConverters handle persistence; the domain layer never sees raw DB values.

### 5. Explicit Over Implicit
PF2e rules are subtle — make every formula visible and testable. No hidden logic in data classes. Buff stacking, crit doubling, and heighten resolution are functions with clear inputs and outputs.

---

## Architectural Decisions

### Layering (strict — no cross-layer shortcuts)
```
UI (Fragments + ViewBinding)
    ↕  ViewModels (AndroidX ViewModel + StateFlow)
    ↕  Repositories (interfaces — Room impls)
    ↕  Room Database / OkHttp / Moshi
```

### State Management
- UI state flows **down** through `StateFlow` exposed from ViewModels
- User events flow **up** via function calls on the ViewModel
- No LiveData — StateFlow only
- No global mutable state; everything is scoped to a ViewModel

### Dependency Injection
- Hilt throughout — no manual injection, no service locators
- All Repositories bound via `@Binds` in Hilt modules
- ViewModels injected via `@HiltViewModel`

### Async
- All I/O and DB operations: `suspend` functions or `Flow` in Repositories
- ViewModels launch coroutines in `viewModelScope`
- No `GlobalScope`, no raw threads

### Data Persistence
- Single source of truth: Room
- `rawJson` stored on `CharacterEntity` for re-parsing if schema changes
- All enum columns via shared `Converters` class registered at `@Database`

---

## Non-Negotiable Rules

- **No business logic in Fragments** — fragments bind UI; ViewModels own logic
- **No direct Room calls from ViewModels** — go through Repository interface
- **No coroutine launched outside `viewModelScope` from a ViewModel**
- **All PF2e math must be unit-tested** — formulas are the product; tests prove correctness
- **Parser/mapper code is pure Kotlin** — no Android imports; testable without a device

---

## Governance

- Constitution updates require explicit team discussion
- Deviations must be documented with a reason in the relevant file
- Run `/specswarm:analyze-quality` before merging any feature branch
