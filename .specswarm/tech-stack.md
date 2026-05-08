# Tech Stack — diceroller2e
<!-- Created by /specswarm:init — 2026-05-08 -->

## Platform

| Dimension | Technology | Version |
|---|---|---|
| Language | Kotlin | 1.9+ |
| Platform | Android | minSdk 26 / targetSdk 34 |
| Build | Gradle (Kotlin DSL) | 8.x |
| IDE target | Android Studio | Jellyfish+ |

---

## Core Android Libraries

### UI
- **XML Layouts + ViewBinding** — no Jetpack Compose
  - Reason: Spec explicitly defines XML-based layout layer
  - ViewBinding only — no `findViewById`, no synthetic imports
- **Navigation Component** (`androidx.navigation:navigation-fragment-ktx:2.7.7`)
  - Single `NavHost` in `MainActivity`
  - All screen transitions via nav graph actions

### Architecture
- **AndroidX ViewModel** — `@HiltViewModel` annotated
- **Kotlin Coroutines + StateFlow** (`kotlinx-coroutines-android:1.8.0`)
  - StateFlow for all UI state; no LiveData

### Dependency Injection
- **Hilt** (`com.google.dagger:hilt-android:2.51` + `hilt-compiler:2.51`)
  - All injection via Hilt — no Koin, no Dagger bare modules

### Database
- **Room** (`androidx.room:room-runtime:2.6.1` + `room-ktx` + `room-compiler`)
  - Single `@Database` class with all entities registered
  - `@ProvidedTypeConverter` pattern for shared `Converters` class
  - All queries `suspend` or `Flow`

### Network
- **OkHttp** (`com.squareup.okhttp3:okhttp:4.12.0`)
  - Used exclusively for spell enrichment (aonprd.com HTML fetch)
  - No Retrofit — raw OkHttp calls, responses passed to Jsoup

### Parsing
- **Jsoup** (`org.jsoup:jsoup:1.17.2`) — HTML parsing for aonprd.com spell pages
- **Moshi** (`com.squareup.moshi:moshi-kotlin:1.15.1` + `moshi-kotlin-codegen`)
  - Pathbuilder JSON import and all JSON blob columns in Room
  - Codegen via kapt — no reflection adapter

---

## Approved Patterns

### Kotlin
- Data classes for domain models and DTOs
- Sealed classes for result types (e.g., `ImportResult`)
- Extension functions for utility logic (prefer to companion object helpers)
- `@JvmInline value class` for type-safe wrappers where appropriate

### Room
- Entities are flat data classes — no nested objects in DB layer
- JSON blob columns (`modsJson`, `loreSkillsJson`, etc.) serialized via Moshi
- DAOs return `Flow<T>` for observed queries, `suspend T` for one-shots

### Coroutines
- `viewModelScope.launch` in ViewModels
- `withContext(Dispatchers.IO)` for blocking I/O in Repositories
- `flow { }` builders in Repository implementations

---

## Prohibited Patterns

### UI
- ❌ Jetpack Compose — spec mandates XML layouts
- ❌ `findViewById` — use ViewBinding
- ❌ Kotlin synthetics (deprecated)
- ❌ Data Binding (two-way) — ViewBinding only

### Architecture
- ❌ LiveData — use StateFlow
- ❌ Business logic in Fragment/Activity classes
- ❌ Direct DAO calls from ViewModels — must go through Repository
- ❌ `GlobalScope` — use `viewModelScope` or structured scopes

### Dependency Injection
- ❌ Koin, Dagger without Hilt, manual `new` for injectable types

### Network/Parsing
- ❌ Retrofit — OkHttp directly for the single network use case
- ❌ Gson — Moshi only
- ❌ Moshi reflection adapter — codegen only (kapt)

### Kotlin
- ❌ `!!` non-null assertion unless absolutely provably safe (prefer `?:` or `?.let`)
- ❌ Mutable public state on ViewModels — expose `StateFlow`, back with `MutableStateFlow` privately

---

## Testing Stack

| Level | Framework |
|---|---|
| Unit | JUnit 5 (`junit-bom:5.10.0`) |
| Mocking | MockK |
| Android unit | Robolectric (for context-dependent code) |
| Instrumented | Espresso (navigation + UI smoke) |
| Coroutines | `kotlinx-coroutines-test` |

- PF2e math (dice engine, buff stacking, proficiency formulas) must have unit tests
- Mapper/parser code is pure Kotlin — no Android framework dependency — full unit test coverage expected

---

## Notes

- Created by `/specswarm:init`
- Versions pinned as of 2026-05-08; update via `/specswarm:upgrade`
- The `build.gradle.kts` currently uses the plain `java` plugin — must be migrated to `com.android.application` + `kotlin-android` + `kotlin-kapt` before any source code can be built
