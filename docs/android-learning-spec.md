# Android Handbook — Incremental Specification

> **Status:** Phase 1 implemented (next: Phase 2)  
> **Target module:** `:sample:handbook` (sibling of `:sample:dnd`)  
> **Platforms:** Android + Desktop (JVM), Compose Multiplatform-ready (iOS / Web later without rewriting shared code)

---

## 1. Vision & Goals

Build a white-label-compliant, Compose Multiplatform **Android Developer Learning App** as a new sample module inside **Compose White Label**. Learners can study structured Android/Kotlin/Compose tracks, read lessons with code examples, track mastery and notes, test themselves with quizzes and spaced-repetition flashcards, and experiment with interactive Compose & Coroutines labs — all offline-first and running identically on Android and Desktop.

### Non-Negotiable Constraints (from `CLAUDE.md`)

1. **Brand-agnostic:** Zero hardcoded brand names, hex colors, font sizes, URLs, or feature branches in feature code. Everything flows through `BrandConfig`, `BrandTheme` (`MaterialTheme`), and Compose resources (`Res.*`).
2. **Compose Multiplatform-ready:** All feature code lives in `commonMain` (`src/main/kotlin/`). No `android.*`, `java.*`, or non-KMP `androidx.*` imports in shared code. Any platform capability (storage paths, file export/import, etc.) goes behind a `commonMain` interface with `android` and `jvm` implementations.
3. **Architecture & layering:**
   - Per feature package: `<feature>/presentation`, `<feature>/domain` (pure Kotlin `*Model`, `*Repository`, `usecase/*UseCase`), `<feature>/data` (`*Response` with explicit `@SerialName`, `*Mapper`, `*RepositoryImpl`), and `<feature>/<Feature>Module.kt`.
   - ViewModels talk to domain **use cases** (`UseCase` / `FlowUseCase` from `:core:common`), never repositories directly.
   - Operations that can fail return `DataResult<T, DataError>` instead of throwing.
   - Unidirectional data flow: one immutable `StateFlow<UiState>` + sealed `Action` / intent handler.
   - Stateless screens (`XxxScreen(state, onAction, modifier)`) separated from ViewModel-bound routes (`XxxRoute`).
4. **Previews & quality gates:**
   - Every stateless screen includes `private` `@PreviewLightDark` previews (`<Screen><State>Preview`) covering every meaningful `UiState` (loading, content, empty, error).
   - Every phase ends with passing `make test` and `make lint` (ktlint + Compose rules + detekt with strict `NamedArguments` type resolution).
   - Mock data lives in `sample/<chosen-name>/mocks/` packaged via `whitelabel.network` only when `USE_MOCK_NETWORK=true`. Release builds must never contain mock code or files.

---

## 2. Module Structure & Core Integration

### Source Layout

Follows the repository's renamed multiplatform source folders:

```text
sample/handbook/
├── build.gradle.kts
├── mocks/                         # JSON fixtures for USE_MOCK_NETWORK=true
├── schemas/                       # Exported Room KMP schemas (from Phase 1)
├── licenses/                      # Font licenses (when custom fonts are added)
└── src/
    ├── main/
    │   ├── composeResources/      # strings.xml, drawables, fonts
    │   └── kotlin/com/bernardo/whitelabel/sample/handbook/
    │       ├── App.kt
    │       ├── AppViewModel.kt
    │       ├── HandbookApp.kt
    │       ├── HandbookDestination.kt
    │       ├── HandbookModule.kt
    │       ├── di/
    │       ├── theme/
    │       ├── common/            # storage/db, cache, remote, domain, presentation components
    │       ├── catalog/           # Tracks & lessons browser + reader
    │       ├── progress/          # Bookmarks, notes, mastery tracking
    │       ├── quiz/              # Interactive quizzes & knowledge checks
    │       ├── flashcards/        # Spaced-repetition decks & review
    │       ├── playground/        # Interactive Compose / Coroutines labs
    │       ├── roadmap/           # Guided paths, streaks & daily goals
    │       ├── challenges/        # Parsons / bug-hunt / fill-in-the-blank coding exercises
    │       └── settings/          # Theme mode, study goal, cache, export/import
    ├── android/kotlin/...         # Android Room DB builder & DataStore path
    ├── jvm/kotlin/...             # Desktop Room DB builder & DataStore path
    ├── test/kotlin/...            # Common unit tests (domain, mappers, ViewModels)
    └── jvmTest/kotlin/...         # JVM tests (in-memory Room DAOs, Koin graph, mock E2E)
```

### Required `:core:brand` & App-Shell Adjustments (Phase 0)

Currently, `BrandFeatures` in `:core:brand` defines D&D-specific flags (`bestiary`, `spellbook`, `reference`, `characters`, `encounters`, `favorites`, `settings`), and `:app` / `:desktopApp` depend directly on `:sample:dnd`.

To add a second sample cleanly without breaking white-label rules or `:sample:dnd`:

1. **Decouple sample-specific feature flags:** Keep `:core:brand` free of domain-specific flags (either move D&D feature flags into `:sample:dnd` and learning feature flags into `:sample:<chosen-name>`, or represent enabled features generically via typed keys / feature map in `BrandConfig`).
2. **Sample selector in `:app` and `:desktopApp`:** Support selecting which sample to build/run via a Gradle property (e.g., `-Psample=dnd` default vs `-Psample=<chosen-name>`, or matching `Makefile` convenience targets) so both samples compile, test, and lint in CI and locally.

---

## 3. Incremental Delivery Plan

Each phase is shippable on Android and Desktop, builds cleanly on the previous phase, and includes tests, previews, and mock fixtures.

---

### Phase 0 — Scaffolding, Brand Theme & Adaptive Shell *(Completed)*

**Goal:** A compilable, runnable, tested skeleton module integrated with `:core:*`, `:app`, and `:desktopApp`.

- **Build & Wiring**
  - Registered `:sample:handbook` in `settings.gradle.kts`.
  - Configured `sample/handbook/build.gradle.kts` with KMP (`androidLibraryTarget` + `jvm`), Compose Multiplatform, Material 3, Koin, DataStore Preferences, Coil 3, `kotlinx.serialization`, and `whitelabel.network`.
  - Decoupled sample-specific feature flags out of `:core:brand` (`DndBrandConfig` / `DndFeatures` in `:sample:dnd`, `HandbookBrandConfig` / `HandbookFeatures` in `:sample:handbook`) and wired `whitelabel.sample` (`handbook` or `dnd`) selection in `:app`, `:desktopApp`, and `Makefile`.
- **Brand, Icon & Theme**
  - Created adaptive launcher icon (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`) in `app/src/samples/handbook/res/` and Compose Multiplatform logo (`ic_handbook_logo.xml`) used in-app and for the Desktop window icon.
  - Defined `HandbookBrand` implementing `HandbookBrandConfig`: Material 3 Expressive emerald-teal + Kotlin-violet light/dark color tokens, typography (`handbookBrandFonts()`), and `HandbookFeatures`.
- **Navigation Shell & Settings**
  - Top-level destinations using `:core:ui` `AppNavigationScaffold` (`Learn`, `Practice`, `Labs`, `Saved`, plus `Settings` as an overlay from the top bar or its own tab when `learn` is disabled).
  - Implemented **Settings** feature: Theme Mode (System / Light / Dark) persisted with DataStore Preferences + About section with brand emblem and app name.
- **Tests & Exit Criteria**
  - `InitKoinTest`, `AppViewModelTest`, `SettingsViewModelTest`, `SettingsRepositoryImplTest`.
  - `@PreviewLightDark` previews for `HandbookShell`, `PlaceholderTabScreen`, and `SettingsScreen`.
  - `make test`, `make lint`, Android & Desktop build checks verified.

---

### Phase 1 — Curriculum Catalog & Lesson Reader *(Completed)*

**Goal:** Users can browse Android learning tracks, filter/search topics, and read rich structured lessons offline-first.

- **Tracks & Content Model**
  - Initial curriculum tracks (extensible via JSON):
    1. *Kotlin for Android* (null safety, coroutines basics, sealed types, DSLs)
    2. *Jetpack Compose* (state, modifiers, layouts, side effects, Material 3)
    3. *Architecture & DI* (UDF, Clean Architecture, ViewModel, Koin)
    4. *Coroutines & Flow* (structured concurrency, `StateFlow`, `SharedFlow`, testing)
    5. *Data & Networking* (Ktor, `kotlinx.serialization`, Room KMP, DataStore)
    6. *Testing & Quality* (unit testing, Turbine, Compose UI testing, ktlint/detekt)
    7. *Compose Multiplatform* (expect/actual, shared resources, adaptive UI)
  - Domain models: `TrackModel`, `LessonSummaryModel`, `LessonModel`, `LessonSectionModel` (prose, callout/tip, warning/pitfall, Kotlin code block with optional caption, external reference link), `DifficultyLevel` (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`).
- **Data & Offline Cache**
  - Remote API contract (`LearningApi` over `:core:network` `NetworkClient`) with full JSON fixtures under `mocks/` so the app works completely in `USE_MOCK_NETWORK=true` mode (and optionally ships bundled baseline curriculum JSON so live mode works even without a hosted backend).
  - Room `CachedResponseEntity` / `CachedResponseDao` + `OfflineTracker` (skipped when `NetworkMode.USE_MOCK_NETWORK` is true) + `OfflineBanner`.
- **UI & Adaptive Layout**
  - `CatalogScreen`: Track cards / filter chips (Track, Difficulty), search bar, lesson rows showing difficulty badge and estimated minutes.
  - `LessonDetailScreen` inside `:core:ui` `ListDetailLayout` (side-by-side on Desktop/tablets, push navigation with `SystemBackHandler` on phones).
  - Formatted code block component using monospace typography + one-tap **Copy** action (`LocalClipboard`) with confirmation snackbar.
  - External doc link launcher (`LocalUriHandler`).
- **Tests & Previews**
  - Mapper tests, `CurriculumRepositoryImplTest` (live + cache fallback + offline error), `CatalogViewModelTest`, `LessonDetailViewModelTest`, `MockNetworkEndToEndTest`.
  - `@PreviewLightDark` for `CatalogScreen` (loading, content, empty search, error) and `LessonDetailScreen` (loading, content, error).

---

### Phase 2 — Progress Tracking, Bookmarks & Personal Notes

**Goal:** Turn passive reading into tracked personal learning with persistent state in Room.

- **Domain & Storage (Room KMP)**
  - `LessonProgressEntity` (`lessonId`, `status`: `NOT_STARTED` / `IN_PROGRESS` / `COMPLETED`, `lastOpenedEpochMillis`, `completedEpochMillis`).
  - `BookmarkEntity` (`itemId`, `itemType`: `LESSON` / `CONCEPT`, `title`, `trackId`, `createdEpochMillis`).
  - `LessonNoteEntity` (`lessonId`, `content`, `updatedEpochMillis`).
  - Use cases: `ObserveTrackProgressUseCase`, `UpdateLessonStatusUseCase`, `ToggleBookmarkUseCase`, `ObserveBookmarksUseCase`, `ObserveLessonNoteUseCase`, `SaveLessonNoteUseCase`.
- **UI**
  - Lesson reader actions: bookmark toggle, "Mark as Complete" CTA at the end of a lesson, and a collapsible/bottom-sheet **My Notes** editor.
  - Track progress bars (`3 / 8 lessons completed`) and a **"Continue Learning"** banner at the top of the Learn screen.
  - **Saved** tab (`BookmarksScreen`): filterable list of bookmarked lessons and lessons with notes, jumping directly into the lesson detail.
- **Tests & Previews**
  - In-memory Room DAO tests for progress, bookmarks, and notes; repository & ViewModel tests.
  - `@PreviewLightDark` for `BookmarksScreen` (populated, empty) and updated `CatalogScreen` / `LessonDetailScreen` states.

---

### Phase 3 — Interactive Quizzes & Knowledge Checks

**Goal:** Reinforce every lesson and track with interactive quizzes and immediate explanations.

- **Domain Models & Rules (Pure Kotlin)**
  - `QuizModel`, `QuestionModel` supporting:
    - Single-choice conceptual question
    - Code-snippet output prediction ("What does this Composable / Coroutine print?")
    - "Spot the Bug" question
  - `QuizScoringRules` (pure domain): score calculation, pass threshold (e.g., >= 80%), missed-question extraction for targeted retry.
  - Room `QuizAttemptEntity` (`id`, `quizId`, `trackId`, `correctCount`, `totalCount`, `completedEpochMillis`).
- **UI**
  - Entry points: "Take Quiz" button at the end of a lesson + dedicated **Practice** tab listing track quizzes with best scores.
  - `QuizScreen`: progress indicator, question card (with code block when applicable), selectable answer options, **Check Answer** step revealing correct/wrong state + explanation callout, and **Next** button.
  - `QuizResultScreen`: score ring/summary, pass/fail feedback, "Review Missed Questions", and "Retake Quiz".
- **Tests & Previews**
  - `QuizScoringRulesTest`, `QuizRepositoryImplTest`, `QuizViewModelTest` (answering, locking selection after check, completion, retry-missed).
  - `@PreviewLightDark` for `QuizScreen` (unanswered, answered correct, answered wrong) and `QuizResultScreen` (passed, needs review).

---

### Phase 4 — Spaced-Repetition Flashcards (Recall & Interview Prep)

**Goal:** Long-term retention of Android & Kotlin fundamentals using an SM-2 spaced-repetition scheduler.

- **Domain Rules (Pure Kotlin)**
  - `FlashcardModel` (`id`, `trackId`, `front`, `back`, `codeExample`, `isCustom`) and `ReviewScheduleModel` (`intervalDays`, `easeFactor`, `repetitions`, `nextReviewEpochDay`).
  - `SpacedRepetitionScheduler` implementing SM-2 with ratings (`AGAIN`, `HARD`, `GOOD`, `EASY`).
  - Inject a pure Kotlin `ClockProvider` (or `kotlinx-datetime` `Clock`) so scheduling is 100% deterministic in tests.
- **Storage**
  - Built-in decks loaded from curriculum/mocks + Room `FlashcardEntity` & `FlashcardReviewEntity` supporting custom user-created cards.
- **UI**
  - **Decks overview** inside the Practice tab showing total cards and **Due Today** count per track.
  - `FlashcardReviewScreen`: animated flip card (question front -> answer + optional code back), 4 rating buttons showing the next computed interval (e.g., `1d`, `3d`, `6d`), session completion summary.
  - `FlashcardEditorDialog` / screen to create, edit, or delete custom flashcards.
- **Tests & Previews**
  - Exhaustive `SpacedRepetitionSchedulerTest` covering all ratings, lapses (`AGAIN`), ease factor floor, and interval progression.
  - `FlashcardRepositoryImplTest`, `FlashcardReviewViewModelTest`.
  - `@PreviewLightDark` for front state, flipped state, empty/all-caught-up state, and custom card editor.

---

### Phase 5 — Interactive Compose & Coroutines Playground (Labs)

**Goal:** Let learners *feel* how Compose and Coroutines work by tweaking live parameters and inspecting real behavior inside the app.

- **Pure KMP Labs (100% shared Compose Multiplatform)**
  1. **Layout & Modifier Lab:** Toggle `Row` / `Column` / `Box`, `Arrangement`, `Alignment`, and swap `Modifier.padding().background()` vs `Modifier.background().padding()` — shows live preview + dynamically generated Kotlin code snippet.
  2. **State & Recomposition Lab:** Interactive counters with live recomposition counter badges comparing unstable vs hoisted state and `remember` vs `derivedStateOf`.
  3. **Coroutines & Flow Lab:** Interactive marble/timeline stream simulator where users tap to emit events and toggle operators (`map`, `filter`, `debounce`, `conflate`, `flatMapLatest`) to observe output events in real time.
  4. **Animation Lab:** Interactive spring physics (`dampingRatio`, `stiffness`) and `AnimatedContent` transition explorer with live animated target.
- **Architecture**
  - Each lab has an immutable `*LabUiState`, a pure domain/reducer or ViewModel, and a stateless `*LabScreen` composable.
  - Code-snippet generator is pure Kotlin and unit-tested.
- **Tests & Previews**
  - Unit tests for snippet generation, Flow operator simulation logic, and lab ViewModels.
  - `@PreviewLightDark` for the Labs hub and each individual lab screen.

---

### Phase 6 — Learning Roadmaps, Study Streaks & Daily Goals

**Goal:** Give learners structured paths from start to mastery and motivate consistent daily practice.

- **Domain Models**
  - `RoadmapModel`: curated ordered milestones (e.g., *Android Fundamentals*, *Modern Jetpack Compose*, *Production Architecture & Testing*, *Android to Compose Multiplatform*) referencing existing lessons, quizzes, and labs.
  - `StreakRules` (pure Kotlin): compute current streak, longest streak, and daily goal progress from `StudyActivityEntity` (`epochDay`, `completedUnits`) stored in Room.
  - Daily study goal setting (e.g., 1 / 3 / 5 completed items per day) in DataStore Preferences.
- **UI**
  - `RoadmapScreen` (accessible from Learn hub): visual milestone stepper with locked/active/completed indicators and "Start Next Step" CTA.
  - **Progress Dashboard**: streak counter, daily goal ring, 12-week contribution/activity heatmap rendered with Compose `Canvas`, and per-track mastery breakdown bars.
- **Tests & Previews**
  - `StreakRulesTest` (consecutive days, missed day reset, today not yet completed grace period, longest streak).
  - `RoadmapViewModelTest`, `ProgressDashboardViewModelTest`.
  - `@PreviewLightDark` for roadmap list/detail and dashboard states (new user, active streak, goal reached).

---

### Phase 7 — Hands-On Code Challenges (Offline Exercises)

**Goal:** Go beyond multiple-choice quizzes with active code-construction exercises that run completely offline without needing a remote compiler.

- **Challenge Types (Pure Kotlin Verification)**
  1. **Parsons Problems (Reorder Lines):** Drag/move scrambled lines of a Composable, ViewModel, or Coroutine block into the valid order with indentation awareness.
  2. **Fill-in-the-Blank:** Select or type missing Kotlin/Compose tokens (e.g., `rememberSaveable`, `collectAsStateWithLifecycle`, `SupervisorJob`).
  3. **Lifecycle / Architecture Matching:** Match scenarios to the right API or lifecycle callback.
- **Features**
  - Progressive hint system (Hint 1 -> Hint 2 -> Show Solution).
  - Pure domain `ChallengeEvaluator` validating submissions and reporting line-level feedback.
  - Solved challenge status persisted in Room and counted toward daily goals & roadmaps.
- **Tests & Previews**
  - `ChallengeEvaluatorTest` covering every challenge type and edge case (whitespace/ordering).
  - `ChallengeViewModelTest` and `@PreviewLightDark` for in-progress, hint-revealed, incorrect, and solved states.

---

### Phase 8 — Global Search, Backup (Export/Import) & Polish

**Goal:** Production-grade finishing touches across mobile and desktop.

- **Global Search**
  - Unified search across lessons, flashcards, notes, challenges, and labs with categorized results and recent searches.
- **Progress Export & Import**
  - Serialize user progress, bookmarks, notes, custom flashcards, and study history into a versioned JSON backup (`LearningBackupPayload` with `@SerialName`).
  - Expose a `BackupFileGateway` interface in `commonMain` with platform implementations in `android` (Storage Access Framework) and `jvm` (AWT/Swing file chooser).
- **Accessibility, Adaptive & Release Verification**
  - Audit content descriptions, semantic headings, minimum 48dp touch targets, font scaling, and mouse-drag/keyboard scrolling (`AppLazyColumn`, `AppScrollColumn` from `:core:ui`).
  - Verify `make test`, `make lint`, `:app:assembleRelease` (confirming `verifyNoMockFiles` passes), and `:desktopApp:jvmJar`.
  - Update root `README.md` with the new module documentation and run commands.

---

## 4. Per-Phase Definition of Done Checklist

Before marking any phase complete:

- [ ] All code lives in `commonMain` (`src/main/`) except thin platform bindings in `src/android/` and `src/jvm/`.
- [ ] Zero hardcoded colors, font sizes, brand names, or user-facing strings (everything via `MaterialTheme` and `Res.string.*`).
- [ ] All ViewModels depend on `UseCase` / `FlowUseCase` interfaces, never repositories directly.
- [ ] All network DTOs use `*Response` naming with explicit `@SerialName`; domain models use `*Model`.
- [ ] Every screen has `private` `@PreviewLightDark` previews for all meaningful `UiState` variants.
- [ ] Mock JSON fixtures added under `mocks/` and covered by end-to-end mock tests where applicable.
- [ ] Unit tests written for domain rules, mappers, repositories, DAOs, and ViewModels.
- [ ] `make test` passes with zero failures.
- [ ] `make lint` passes with zero ktlint or detekt (including `NamedArguments`) errors.
- [ ] Verified visually on Android and/or Desktop.
