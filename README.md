# Compose White Label

A white-label baseline for apps: Compose Multiplatform (Android and Desktop today, iOS and Web later), Material 3 Expressive, Koin, Ktor and kotlinx.serialization. Future projects are forked from it. See `CLAUDE.md` for the rules every change must follow.

## Modules

| Module | Purpose |
|---|---|
| `:app` | Android entry point (application class, manifest, release mock guard, per-sample launcher icons and names in `app/src/samples/`). Selects the active sample via `whitelabel.sample` in `gradle.properties` (`handbook` or `dnd`). |
| `:desktopApp` | Desktop (JVM) entry point. Selects the active sample via `whitelabel.sample` (`handbook` or `dnd`). |
| `:sample:handbook` | **Android Handbook** learning sample app: `HandbookBrand` theme and `ic_handbook_logo`, Koin startup (`initKoin`), adaptive shell (`Learn`, `Practice`, `Labs`, `Saved`), Settings (DataStore Preferences; Android: app storage, Desktop: `~/.android-handbook/`), and mock fixtures (`sample/handbook/mocks/`). Built incrementally per `docs/android-learning-spec.md`. |
| `:sample:dnd` | Root composable (`App()`), Koin startup (`initKoin`), the project's mock JSON files (`sample/dnd/mocks/`), the sample brand and its theme (`theme` package: `SampleBrand` colors and `sampleBrandFonts()`; font licenses in `sample/dnd/licenses/`) and the sample app: a D&D 5e companion on the free D&D 5e API (bestiary, spellbook, reference for classes, races, equipment, conditions and rules, a level 1 character builder, an encounter builder that works out XP and difficulty, a combat tracker (initiative, hit points, conditions, saved between launches), favorites, settings). Each feature is a package with `presentation`, `domain` and `data` folders. Favorites, saved characters and a response cache are stored with Room, settings with DataStore (Android: app storage; Desktop: `~/.white-label-sample/`). Images load with Coil. In mock builds nothing is cached. |
| `:core:brand` | `BrandConfig`: app name, API base URL and color tokens. Pure Kotlin; each sample extends it with its own typed feature flags (`DndFeatures`, `HandbookFeatures`). |
| `:core:ui` | `BrandTheme` (Material 3 Expressive from the brand tokens), the adaptive app shell (bottom bar on phones, navigation rail on wider windows) and shared state components. |
| `:core:common` | Small shared utilities (logging abstraction). |
| `:core:network` | Network library: contract, Ktor implementation, Koin module. See `core/network/README.md`. |
| `:core:network-mock` | Mock engine, used only by `:core:network` and only in mock builds. |
| `core/network/gradle-plugin` | Included build with the `whitelabel.network` Gradle plugin: packages the project's mock files and keeps them out of release builds. Part of the network library. |
| `core/buildSrc` | Included build with shared build logic for the `build.gradle.kts` files: `BuildVersion` (compile/target/min SDK) and extensions such as `kotlin { androidLibraryTarget(namespace = "...") }`. Declared once in the root build file (`whitelabel.build-src`, `apply false`), so every module can import it. |

## Source folders

The multiplatform modules drop the `Main` suffix from their source folders. Source sets keep their Gradle names (the mapping is in the root `build.gradle.kts`).

| Source set | Folder |
|---|---|
| `commonMain` | `src/main/` |
| `commonTest` | `src/test/` |
| `androidMain` | `src/android/` |
| `jvmMain` | `src/jvm/` |
| `jvmTest` | `src/jvmTest/` |

A module with Compose resources also registers `src/main/composeResources` in its build file (see `sample/dnd/build.gradle.kts`).

## Versions

Compose Multiplatform and Material 3 are on `1.13.0-rc01` (public Expressive APIs), which needs Android SDK platform **37.1** installed (`compileSdk`). `minSdk` is 30.

## Commands

```
make run desktop handbook   # run Android Handbook on Desktop
make run desktop dnd        # run the D&D sample on Desktop
make run android handbook   # install and launch Android Handbook on a device or emulator
make run android dnd        # install and launch the D&D sample on a device or emulator
make test                   # all unit tests (JVM, Android host and the network Gradle plugin)
make lint                   # ktlint + detekt (with and without type resolution) on every module
make format                 # fix ktlint formatting in place
```

## Static analysis

- **ktlint** (formatting, plus the Compose rules from `io.nlopez.compose.rules`): rules in `.editorconfig`.
- **detekt** (code smells): overrides of the default rules in `config/detekt/detekt.yml`.

`NamedArguments` (a call with more than one argument must name all of them, even when the variable has the same name as the parameter) is on in strict mode. It needs type resolution, so it only runs in the `detekt<Main|Test><Target>` tasks (for example `detektMainJvm`), which `make lint` includes; the plain `detekt` task skips it.

Both are applied to every module from the root `build.gradle.kts`; versions are in `gradle/libs.versions.toml`. Reports are written to each module's `build/reports/`.

Use `gradlew.bat` instead of `./gradlew` on Windows. The `make` targets already pick the right one.

## Mock network

By default the app calls the real API configured in the brand (`SampleBrand.apiBaseUrl`, the D&D 5e API).

To answer requests from the JSON files in `sample/dnd/mocks/` instead, set `USE_MOCK_NETWORK=true` before Gradle or Android Studio starts:

```
USE_MOCK_NETWORK=true make run desktop handbook
```

On Windows PowerShell: `$env:USE_MOCK_NETWORK="true"`, then `make run desktop`. After changing the variable, stop running daemons with `./gradlew --stop` and restart Android Studio.

Release builds never accept the flag: with it set, `assembleRelease` fails on purpose, and `verifyNoMockFiles` checks that no mock file or mock class is packaged.

The mock file format is documented in `core/network/README.md`.

## Using this project as a fork

1. Replace `HandbookBrand` / `SampleBrand` with your brand (name, API base URL, colors, and your own feature flags), and its fonts (`composeResources/font/`).
2. Replace the sample `mocks/` files with mocks for your API.
3. Replace the `:sample:*` modules with your own feature modules, each screen with `@PreviewLightDark` previews (see `CLAUDE.md`). Carry over the startup code (`App()`, the `di` and `theme` packages and the `whitelabel.network` plugin line in `build.gradle.kts`) and point `:app` and `:desktopApp` at the module that holds it.
