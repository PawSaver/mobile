# PawSaver

**Cross-platform mobile app for pet adoption and lost pet recovery.**

Built with **Kotlin Multiplatform** and **Compose Multiplatform** for Android and iOS, PawSaver connects pet adopters, owners, and animal shelters through a single codebase with strict modular architecture, adaptive layouts, and automated quality guardrails.

![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-Light%20%26%20Dark-006874)
![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS-2E7D52)

---

## Screenshots

<table>
  <tr>
    <td align="center"><b>Adoption Feed (Light)</b><br><img src="docs/screenshots/adoption-feed-light.png" width="200" alt="Adoption Feed Light"></td>
    <td align="center"><b>Adoption Feed (Dark)</b><br><img src="docs/screenshots/adoption-feed-dark.png" width="200" alt="Adoption Feed Dark"></td>
    <td align="center"><b>Pet Details</b><br><img src="docs/screenshots/pet-details.png" width="200" alt="Pet Details"></td>
    <td align="center"><b>Shelter Contact Sheet</b><br><img src="docs/screenshots/contact-sheet.png" width="200" alt="Shelter Contact Sheet"></td>
  </tr>
  <tr>
    <td align="center"><b>Lost Pets Feed</b><br><img src="docs/screenshots/lost-feed.png" width="200" alt="Lost Pets Feed"></td>
    <td align="center"><b>Lost Pet & Map Fallback</b><br><img src="docs/screenshots/lost-details.png" width="200" alt="Lost Pet Details"></td>
    <td align="center"><b>Sign In</b><br><img src="docs/screenshots/signin-light.png" width="200" alt="Sign In"></td>
    <td align="center"><b>Profile</b><br><img src="docs/screenshots/profile.png" width="200" alt="Profile"></td>
  </tr>
</table>

---

## Features

- **Adoption Discovery**: Browse pets with debounced search, type/gender/weight/age filters, pull-to-refresh, infinite pagination, and actionable empty/error states.
- **Lost Pet Recovery**: Geolocation-ranked lost pet feed powered by Compass, interactive map coordinate picker, last-seen date selection, and a graceful coordinate fallback card with one-tap **Open in Maps**.
- **Accounts & Guest Mode**: Browse immediately as a guest or register as an individual or animal shelter, complete with email verification and password reset flows.
- **Actionable Contact Sheets**: One-tap email (`mailto:`), phone (`tel:`), and website links directly from pet detail screens.
- **Listing Management & Bookmarks**: Publish adoption or lost pet listings with multipart photo upload (`FileKit`), native Material 3 date pickers (blocking future dates), saved pet bookmarks with snackbar feedback, and **My Ads** management.
- **Adaptive, Accessible & Localized UI**:
  - Warm sanctuary light and dark Material 3 themes with the **Nunito** typeface and centralized design tokens (`AppSpacing`, `AppLayout`, `AppIconSize`, `AppMotion`).
  - Adaptive compact/expanded layouts using `NavigationBar`, `NavigationRail`, and `TwoPaneLayout` for phones, tablets, and foldables.
  - English (`values/`) and Armenian (`values-hy/`) localization with CI-enforced exact key parity.
  - Reduce Motion preference support (Android `ANIMATOR_DURATION_SCALE` / iOS `UIAccessibilityIsReduceMotionEnabled`), IME keyboard chaining, grouped accessible checkbox targets, and lifecycle-guarded `safeNavigateUp()` back navigation.

---

## Architecture

PawSaver uses a **multi-module Clean Architecture + MVI** layout shared across Android and iOS. Module dependencies are fail-closed and strictly enforced by Gradle:

```mermaid
flowchart TD
    androidApp[":androidApp"] --> composeApp[":composeApp"]
    composeApp --> featureMain[":feature:main"]
    composeApp --> featureAuth[":feature:auth"]
    composeApp --> featureAdoption[":feature:adoption"]
    composeApp --> featureLost[":feature:lost"]
    composeApp --> featureProfile[":feature:profile"]
    featureMain --> featureAdoption
    featureMain --> featureLost
    featureMain --> featureProfile
    featureAuth --> coreNetwork[":core:network"]
    featureAdoption --> coreNetwork
    featureLost --> coreNetwork
    featureProfile --> coreNetwork
    featureMain --> coreUi[":core:ui"]
    featureAuth --> coreUi
    featureAdoption --> coreUi
    featureLost --> coreUi
    featureProfile --> coreUi
    coreNetwork --> coreData[":core:data"]
    coreUi --> coreData
    coreUi --> coreCommon[":core:common"]
    coreData --> coreCommon
```

Inside every `:feature:*` module:
- **`domain/`**: Pure Kotlin `internal` `*Repository` and `*UseCase` interfaces and models (no Compose, Ktor, network, or UI imports).
- **`data/`**: `internal` `*RepositoryImpl`, `*UseCaseImpl`, DTO mappers, and platform geolocation/geocoding services.
- **`ui/`**: `internal` `BaseViewModel<Event, ViewState, Action>` classes and stateless `internal` `*Screen*` composables accepting `viewState`.
- **`navigation/`**: `@Serializable` route definitions (`*Routes.kt`) and `NavGraphBuilder` extensions (`*NavHost.kt`) wired via `AppScreen(...)` and `koinViewModel<...>()`.
- **`di/`**: Koin modules binding `internal` implementations to `domain/` interfaces.

---

## Automated Quality Guardrails

Every change is verified by a single Gradle task with **zero Detekt baseline** and **zero legacy debt exceptions**:

```bash
./gradlew guardrailsCheck
```

| Layer | Enforcement |
| :--- | :--- |
| **Module Graph** | `verifyModuleDependencies` enforces the fail-closed 13-module allowlist and forbids hardcoded versions and `api(projects.*)` leaks |
| **Architecture** | 13 **Konsist** tests (`ArchitectureGuardrailsTest.kt`) enforce layer purity, feature isolation, MVI structure, `internal` visibility, `AppScreen`/DI rules, and `:core:ui` component reuse |
| **Hygiene & Parity** | `verifyGuardrailHygiene` checks EN/HY `strings.xml` key parity, secrets, suppression bans, hardcoded `Color(0x...)`, comment limits, and blocks raw Material 3 primitives in feature UI |
| **Static Analysis** | **Detekt 2.0** (`failOnSeverity = Warning`) with zero baseline |
| **Formatting** | **Spotless** (`ktlint`) across Kotlin and Gradle DSL files |
| **Git & AI Hooks** | `.githooks/{pre-commit,pre-push}` plus `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, Cursor rules, Copilot instructions, and PreToolUse/Stop hooks |

---

## Tech Stack

| Category | Libraries / Tools |
| :--- | :--- |
| **Core & UI** | Kotlin Multiplatform `2.5.0`, Compose Multiplatform `1.13.0`, Material 3, Adaptive Layout & Navigation `1.3.0`, Navigation Compose `2.10.0` |
| **DI & Async** | Koin `4.2.2`, Kotlinx Coroutines `1.11.0`, Kotlinx DateTime `0.9.1`, Kotlinx Serialization `1.13.0` |
| **Networking & Media** | Ktor Client `3.6.3` (Android & Darwin engines, Content Negotiation, Logging), Coil 3 `3.7.0`, FileKit `0.17.1` |
| **Location & Maps** | Compass `4.0.2` (Geolocation & Geocoder), Google Maps Compose `10.1.0` (Android), Apple MapKit (`UIKitView`, iOS) |
| **Storage & Config** | Multiplatform Settings `1.3.0`, BuildKonfig `0.25.0`, Kermit `2.2.1` |
| **Quality** | Gradle `9.8.1`, AGP `9.5.3`, Detekt `2.0.0-alpha.8`, Konsist `1.0.0-beta.1`, Spotless `8.9.0` |

---

## Getting Started

### Prerequisites
- JDK 17+
- Android Studio (with Android SDK 37.1)
- Xcode (for building the iOS target on macOS)

### Configuration
Create `local.properties` in the repository root with your API endpoint and Google Maps key:

```properties
sdk.dir=/path/to/Android/sdk
API_URL=https://your-backend.example.com/api
API_KEY=your_google_maps_api_key
```

> Never commit `local.properties` or real API keys.

### Build & Verify

```bash
# Install repository git hooks
./gradlew installGitHooks

# Run all architecture, hygiene, formatting, and static analysis checks
./gradlew guardrailsCheck

# Build Android debug APK
./gradlew :androidApp:assembleDebug

# Compile iOS Simulator target (macOS)
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```

### Related Repository
- Backend API (Django + MySQL + Docker): [PawSaver/backend](https://github.com/PawSaver/backend)
