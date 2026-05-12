# Feature 002 — Room DB Layer + Hilt Wiring + Pathbuilder Import

## Summary

Implement the complete persistence layer: all 8 Room entities with FK cascade, 8 DAOs, AppDatabase with Converters, 6 repository interfaces + Room implementations bound via Hilt, and the Pathbuilder 2e JSON import pipeline (Moshi DTOs → ImportMapper → @Transaction).

## Acceptance Criteria

- All 8 entities compile with correct FK cascade and @Index on all FK columns
- AppDatabase registers all entities and the shared Converters via @ProvidedTypeConverter
- All DAOs expose suspend functions for mutations and Flow<T> for observed queries
- Hilt modules wire AppDatabase, all DAOs, and all repository bindings as @Singleton
- `ImportMapper.parse(json)` is pure Kotlin: no Android imports, no Room calls
- HP formula produces correct results; striking rune → numDice table is correct
- lores whitespace-trimmed; shieldBonus parsed via toIntOrNull() ?: 0
- `CharacterRepository.importCharacter()` runs in a single database.withTransaction
- ImportMapper JVM unit tests pass with `./gradlew test`

## Scope

**In:** Entities, DAOs, AppDatabase, repository interfaces and Room impls, Hilt modules, Pathbuilder DTOs, ImportMapper, unit tests for ImportMapper, instrumented DAO tests.
**Out:** ViewModels, UI fragments, spell enrichment, routines/saved-rolls UI, buff UI.
