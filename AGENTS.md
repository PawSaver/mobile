# PawSaver Mobile — AI Agent Guardrails (`AGENTS.md`)

> **MANDATORY**: Read and follow every rule in this file before planning, editing, or running commands in this repository.
> All rules here are enforced automatically by **Gradle**, **Detekt**, **Konsist**, **Spotless**, **Git hooks**, and **AI hooks**.

---

## 1. Architecture & Module Dependency Graph (Fail-Closed)

This is a **Kotlin Multiplatform (Android + iOS) Compose Multiplatform** project.
Module dependencies are enforced by `./gradlew verifyModuleDependencies`. **Never** add a dependency outside this table without explicit maintainer approval:

| Module | Allowed `project(...)` Dependencies (main) | Extra Test Deps |
| :--- | :--- | :--- |
| `:androidApp` | `:composeApp` | — |
| `:composeApp` | `:core:common`, `:core:data`, `:core:network`, `:core:ui`, `:feature:auth`, `:feature:adoption`, `:feature:lost`, `:feature:profile`, `:feature:main` | — |
| `:core:common` | *(none — pure leaf module)* | — |
| `:core:data` | `:core:common` | — |
| `:core:network` | `:core:common`, `:core:data` | — |
| `:core:ui` | `:core:common`, `:core:data` | — |
| `:feature:auth` | `:core:common`, `:core:data`, `:core:network`, `:core:ui` | — |
| `:feature:adoption` | `:core:common`, `:core:data`, `:core:network`, `:core:ui` | — |
| `:feature:lost` | `:core:common`, `:core:data`, `:core:network`, `:core:ui` | — |
| `:feature:profile` | `:core:common`, `:core:data`, `:core:network`, `:core:ui` | — |
| `:feature:main` | `:core:common`, `:core:data`, `:core:ui`, `:feature:adoption`, `:feature:lost`, `:feature:profile` | — |

**Hard bans:**
- Sibling features (`auth`, `adoption`, `lost`, `profile`) **MUST NEVER** import each other.
- `:feature:main` **MUST NEVER** import `:feature:auth`.
- Every new Gradle module **MUST** be registered in `gradle/guardrails.gradle.kts`.
- **Never** declare hardcoded dependency versions in `build.gradle.kts` — always use `gradle/libs.versions.toml` (`libs.*`).
- **Never** expose `api(projects.*)` dependencies; use `implementation(...)`.

---

## 2. Clean Architecture & Encapsulation Rules Inside `:feature:*`

Every feature follows strict package, visibility, and MVI boundaries, enforced by Konsist (`ArchitectureGuardrailsTest.kt`):

- **`domain/`** — Pure Kotlin interfaces (`*Repository`, `*UseCase`) and domain models.
  - Every `*Repository` and `*UseCase` interface **MUST** be `internal` and live in `domain/`.
  - **NO** `androidx.compose.*`, `io.ktor.*`, `com.pawsaver.app.network.*`, `com.pawsaver.app.ui.*`, `.ui.*`, `.data.repository.*`, or `.data.usecases.*`.
- **`data/`** — `*RepositoryImpl`, `*UseCaseImpl`, DTO mappers, platform services (e.g., Compass `Geolocator`/`Geocoder`).
  - Every `*RepositoryImpl` and `*UseCaseImpl` **MUST** be `internal` and live in `data/`.
  - **NO** Compose or `.ui.*` imports.
- **`ui/`** — Screens, components, and `*ViewModel`.
  - Every `*ViewModel` **MUST** be `internal`, extend `BaseViewModel<Event, ViewState, Action>`, and define nested `Event`, `ViewState`, and `Action` types.
  - Every `*Screen`, `*ScreenCompact`, and `*ScreenExtended` composable **MUST** be `internal` and accept `viewState` (never a `ViewModel` directly).
  - **NO** imports from `com.pawsaver.app.network.*`, `io.ktor.*`, `.data.repository.*`, or `.data.usecases.*`.
  - **NO** `koinInject()` or `koinViewModel()` inside `ui/` — inject ViewModels exclusively in `navigation/` via `koinViewModel<...>()`.
- **`navigation/`** — `@Serializable` route definitions in `*Routes.kt` / `MainScreenRoute.kt` and `NavGraphBuilder` extensions in `*NavHost.kt`.
  - Every `composable<...>` route in `*NavHost.kt` **MUST** render its view via `AppScreen(...)` and inject its ViewModel via `koinViewModel<...>()`.
- **`di/`** — Koin module binding `internal` implementations to `internal` `domain/` interfaces.

---

## 3. Pre-Existing `:core:ui` Component Catalog (REUSE — DO NOT REINVENT)

Before writing any UI in `:feature:*`, **always reuse** the existing wrappers in `com.pawsaver.app.ui.components` and `com.pawsaver.app.ui.adaptive`. Importing raw Material3 `Button`, `OutlinedButton`, `TextButton`, `OutlinedTextField`, `TextField`, `AlertDialog`, or `Scaffold` inside `feature/*/src/**/ui/**/*.kt` is **blocked** by both `verifyGuardrailHygiene` and Konsist.

| Component | Package | Replaces / Purpose |
| :--- | :--- | :--- |
| `AppScreen` | `com.pawsaver.app.ui.components` | MVI container connecting `BaseViewModel`, `eventsHandler`, and compact/extended layouts |
| `AppScaffold` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `Scaffold` |
| `AppButton` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `Button` (loading spinner, icon, standard height/shape) |
| `AppOutlinedButton` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `OutlinedButton` |
| `AppTextButton` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `TextButton` |
| `AppTextInput` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `OutlinedTextField` / `TextField` |
| `AppPasswordInput` | `com.pawsaver.app.ui.components` | Password input with visibility toggle |
| `AppDropdownField` | `com.pawsaver.app.ui.components` | Exposed dropdown menu field |
| `AppCard` | `com.pawsaver.app.ui.components` | Elevated/outlined card surface with standard padding & radius |
| `AppDialog` / `AppInfoDialog` / `AppErrorDialog` | `com.pawsaver.app.ui.components` | Replaces raw Material3 `AlertDialog` |
| `AppBlockingLoader` / `AppCircularLoader` | `com.pawsaver.app.ui.components` | Blocking overlay and inline circular loading indicators |
| `AppEmptyState` | `com.pawsaver.app.ui.components` | Polished empty state with icon emblem, title, subtitle, and optional CTA |
| `AppErrorState` | `com.pawsaver.app.ui.components` | Error state with retry action |
| `AppPetImage` | `com.pawsaver.app.ui.components` | Coil3 pet photo with rounded media shape & graceful placeholder |
| `AppStatusBadge` | `com.pawsaver.app.ui.components` | Compact status/metadata pill badge |
| `AdoptionPetCard` / `LostPetCard` | `com.pawsaver.app.ui.components` | Canonical pet feed cards |
| `PetDetailsSection` | `com.pawsaver.app.ui.components` | Shared detail hero, metadata grid, vaccinated badge, and description |
| `PetImagePicker` | `com.pawsaver.app.ui.components` | FileKit photo picker box with preview and remove button |
| `ContactInfoBottomSheet` | `com.pawsaver.app.ui.components` | Shelter/owner contact sheet modal |
| `LocationVisualizer` / `LocationMapPicker` | `com.pawsaver.app.ui.components` | Expect/actual map preview & coordinate picker (Android Google Maps / iOS fallback) |
| `TwoPaneLayout` | `com.pawsaver.app.ui.adaptive` | Adaptive two-pane container for expanded windows |
| `ComponentPreview` | `com.pawsaver.app.ui.utils` | Preview wrapper applying `PawSaverTheme` |

---

## 4. Design Tokens & Localization

- **Design tokens (`core/ui/.../theme/Dimens.kt`)** — No magic numbers:
  - `AppSpacing`: `none`, `xxs`, `xs`, `sm`, `md`, `lg`, `xl`, `xxl`, `xxxl`
  - `AppLayout`: `MaxFormWidth`, `MaxContentWidth`, `SidebarWidth`, `HingeGutter`, `HingeGutterWide`, `ButtonHeight`, `InputHeight`, `CardImageHeight`, `LostCardImageHeight`, `HeroImageHeight`, `MapPreviewHeight`, `AvatarSize`, `HairlineBorder`, `ProgressStroke`, `TWO_PANE_SPLIT_*`, `GRID_MIN_CELL_DP`
  - `AppIconSize`: `xs`, `sm`, `md`, `lg`, `xl`, `emptyEmblem`, `brandEmblem`
  - `AppMotion`: `TAB_FADE_DURATION_MS`, `SCREEN_TRANSITION_MS`
- **Colors**: Always use `MaterialTheme.colorScheme.*` or tokens in `core/ui/.../theme/Colors.kt` (warm sanctuary light + dark palette). **Zero hardcoded `Color(0x...)`** outside `theme/`, `icons/`, `vectors/`, `*Logo.kt`, tests, or `@Preview` functions.
- **Shapes & typography**: Use `MaterialTheme.shapes.*` and `MaterialTheme.typography.*` (Nunito family).
- **Localization parity**: Every string added to `composeResources/values/strings.xml` **MUST** also be added to `composeResources/values-hy/strings.xml` with the exact same key.

---

## 5. Zero-Tolerance Bans

1. **No giant comments** — Write self-documenting code with **no comments**, or at most a **single one-line `//` comment**. Multi-line `/* ... */` / KDoc blocks and consecutive `//` comment lines (`>= 2` in a row) are blocked by both AI hooks and `verifyGuardrailHygiene`.
2. **No magic numbers** — Detekt `MagicNumber` is active (only `-1`, `0`, `1`, `2` ignored; use named `val` / `const val` tokens in `Dimens.kt` or file-level constants).
3. **No hardcoded secrets** — Never commit API keys, tokens, credentials, or private keys (`sk_live_`, `sk_test_`, `AIza...`, `ghp_`, `github_pat_`, `AKIA...`, `PRIVATE KEY`, `Bearer ...`).
4. **No dangerous APIs** — No `GlobalScope`, `runBlocking`, `println(`, `print(`, `android.util.Log`, or wildcard imports (`.*`).
5. **No guardrail bypasses** — Never add `@Suppress("MagicNumber")` (or any banned rule name), `// detekt:`, `// ktlint-disable`, or `// spotless:off`. Never run `detektBaseline` or create a baseline file.
6. **No git hook / history bypasses** — Never use `--no-verify`, `git push --force`, or `git reset --hard`. Pushing is blocked when any linter or guardrail fails (via `.githooks/pre-push` and AI PreToolUse hooks).

---

## 6. Protected Files (Human Approval Required)

AI agents **MUST NOT** modify or delete these files without explicit human approval:
- `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`
- `.agents/`, `.claude/`, `.cursor/`, `.githooks/`
- `config/detekt/detekt.yml`
- `gradle/guardrails.gradle.kts`
- `composeApp/src/androidHostTest/kotlin/com/pawsaver/app/ArchitectureGuardrailsTest.kt`

---

## 7. Mandatory Verification Protocol

Before declaring any code task complete, run:

```bash
./gradlew guardrailsCheck
```

For fast inner-loop checks while editing:

```bash
./gradlew verifyModuleDependencies verifyGuardrailHygiene spotlessCheck
```

Fix the root cause of every failure. Do **not** suppress warnings, add a Detekt baseline, or weaken tests.
