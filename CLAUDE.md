# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Assemble debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug

# Run all tests (all modules)
./gradlew test

# Run tests for a specific module
./gradlew :feature:notes:test
./gradlew :domain:test

# Run a single test class
./gradlew :domain:test --tests "com.example.cleanarch.domain.usecase.UpsertNoteUseCaseTest"

# Lint all modules
./gradlew lint
```

## Module Structure

```
:domain              → pure Kotlin/JVM — no Android, no framework deps
:core:network        → Retrofit, OkHttp, DTOs, NoteRemoteDataSource, NetworkModule
:core:database       → Room DB, mappers, NoteRepositoryImpl (offline-first), Hilt DI
:core:ui             → Compose theme; exports Compose BOM via api()
:feature:notes       → notes list screen + ViewModel
:feature:note-detail → note edit/create screen + ViewModel
:app                 → Application class, MainActivity, AppNavGraph (wiring only)
```

**Dependency rules** — outer layers depend inward, never the reverse:

```
:app → :feature:* → :domain
                  → :core:ui
     → :core:database → :domain
                      → :core:network → :domain
     → :core:network
```

`:domain` has zero knowledge of Android, Room, or Hilt.

## Architecture

### `:domain`
Pure Kotlin library. Contains `model/Note.kt`, `repository/NoteRepository.kt` (interface), and use cases in `usecase/`. Use cases have a single `operator fun invoke()`. Business validation lives here (e.g. blank-title check in `UpsertNoteUseCase`). Depends only on `kotlinx-coroutines-core` and `javax.inject`.

### `:core:network`
Retrofit layer. Package `com.example.cleanarch.core.network`. Contains:
- `dto/NoteDto` — JSON response shape (Gson `@SerializedName`)
- `api/NoteApiService` — Retrofit `suspend` interface
- `datasource/NoteRemoteDataSource` — wraps API calls in `runCatching`, returns `Result<T>`
- `mapper/NoteDtoMapper` — extension functions `NoteDto.toDomain()` / `Note.toDto()`
- `di/NetworkModule` — provides `OkHttpClient`, `Retrofit`, `NoteApiService` (replace `BASE_URL` constant)

`HttpLoggingInterceptor` is set to `BODY` level — scope it to debug builds in production.

### `:core:database`
Implements `NoteRepository` via Room. Package `com.example.cleanarch.core.database`. Contains:
- `entity/NoteEntity` — Room `@Entity`
- `dao/NoteDao` — uses `@Upsert` for insert+update
- `mapper/NoteMapper` — extension functions `NoteEntity.toDomain()` / `Note.toEntity()`
- `repository/NoteRepositoryImpl` — wraps DAO, maps to/from domain
- `di/DatabaseModule` + `di/RepositoryModule` — Hilt `@InstallIn(SingletonComponent::class)`

### `:core:ui`
Exposes the Compose BOM and Material 3 via `api()` so feature modules don't need to re-declare them. Contains `theme/CleanArchTheme`.

### `:feature:notes` / `:feature:note-detail`
Each feature owns its `UiState` (plain `data class`), `ViewModel` (`StateFlow<UiState>`), and `@Composable` screen. ViewModels inject use cases — never repositories. `NoteDetailNavArgs` (the `noteId` key string) lives in `:feature:note-detail` since the ViewModel reads it from `SavedStateHandle`.

### `:app`
Wiring only. `CleanArchApp` (`@HiltAndroidApp`), `MainActivity` (`@AndroidEntryPoint`), and `navigation/AppNavGraph` (single `NavHost` that imports screens from feature modules). No business logic here.

## Key Conventions

- New features → new `:feature:<name>` module. Add it to `settings.gradle.kts` and depend on `:domain` + `:core:ui`.
- Hilt modules for a feature's data concerns belong in `:core:database` (or a future `:core:network`), not in the feature module.
- Nav route strings and arg keys are private to `:app`'s `AppNavGraph`, except the arg *name* constant which lives in the feature module's `NavArgs` object so the ViewModel can reference it via `SavedStateHandle`.
- `id = 0L` signals a new note; `@Upsert` handles both insert and update transparently.
