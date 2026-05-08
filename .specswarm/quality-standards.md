# Quality Standards — diceroller2e
<!-- Created by /specswarm:init — 2026-05-08 -->

## Quality Level: Standard

| Metric | Threshold | Enforced by |
|---|---|---|
| Minimum quality score | 80 / 100 | `/specswarm:ship` |
| Minimum test coverage | 80% | `/specswarm:ship` |
| Block merge on failure | Yes | CI / `/specswarm:ship` |

---

## Test Coverage Requirements

### Must-Have Unit Tests
The following modules are **pure Kotlin** (no Android dependency) and require full coverage:

| Module | Minimum Coverage | Rationale |
|---|---|---|
| Dice expression engine (parser + roller) | 95% | Core product; math bugs corrupt every roll |
| PF2e formulas (proficiency, ability mod, buff stacking) | 95% | Rules compliance |
| `ImportMapper` (Pathbuilder JSON → domain) | 90% | Data integrity on import |
| `HeightenResolver` (spell cast level logic) | 90% | Complex branching |
| AC band classifier (crit/hit/miss/crit-miss) | 90% | Roll display correctness |

### Integration Tests
- Room DAO round-trips (write entity → read back → assert equality)
- Repository `importCharacter` transaction (full import, FK cascade)

### UI / Instrumented (Smoke)
- Navigation graph: happy-path flows (import → roll → display result)
- Not required for every screen; focus on user-visible correctness

---

## Code Quality Gates

### Complexity
| Metric | Limit |
|---|---|
| Cyclomatic complexity per function | ≤ 10 |
| Lines per file | ≤ 300 |
| Lines per function | ≤ 50 |
| Parameters per function | ≤ 5 |

### Architecture Compliance
- No Fragment contains business logic (verified by code review)
- No ViewModel directly references a DAO
- No `!!` assertions outside provably-safe contexts
- All coroutines launched in structured scopes

### Kotlin Style
- Ktlint or equivalent formatter applied before commit
- No unused imports or variables
- No suppressed warnings without a documented reason

---

## Performance Budgets (Android)

| Metric | Budget |
|---|---|
| Cold start to interactive | ≤ 2 s on mid-range device (API 28) |
| Roll result display (tap → result shown) | ≤ 100 ms |
| Pathbuilder JSON import (full parse + DB write) | ≤ 1 s |
| Spell enrichment fetch + parse (network excluded) | ≤ 500 ms |
| APK size (debug) | ≤ 25 MB |

---

## Review Requirements

- Minimum 1 reviewer before merge
- PF2e math changes require a second reviewer or test-suite proof
- Architecture violations are blocking — no exceptions without constitution update

---

## CI/CD Gates

- All unit tests pass
- Coverage thresholds met (80%)
- No lint errors
- Build succeeds (`assembleDebug`)
- Block merge on any failure

---

## Exemptions

*No exemptions currently granted. Request via explicit team discussion and constitution update.*

---

## Notes

- Quality level: Standard (80/80)
- Created by `/specswarm:init`
- Enforced by `/specswarm:ship` before merge
- PF2e math modules hold higher bars (95%) because correctness is the core product value
