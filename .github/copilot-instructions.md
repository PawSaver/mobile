# PawSaver — GitHub Copilot Instructions

Follow `AGENTS.md` as the single source of truth for all changes in this repository.

## Mandatory Rules
- Respect the fail-closed Gradle module dependency graph (`gradle/guardrails.gradle.kts`).
- Keep `feature/*/domain` pure; keep `feature/*/ui` free of `data.repository`, `data.usecases`, `network`, `io.ktor`, `koinInject`, and `koinViewModel`.
- Always reuse `:core:ui` wrappers (`AppButton`, `AppOutlinedButton`, `AppTextButton`, `AppTextInput`, `AppPasswordInput`, `AppDialog`, `AppScaffold`, `AppEmptyState`, `AppErrorState`, `AppPetImage`, `AppStatusBadge`, `AdoptionPetCard`, `LostPetCard`, `PetDetailsSection`, `PetImagePicker`, `ContactInfoBottomSheet`).
- Declare every feature `*UseCase`, `*UseCaseImpl`, `*Repository`, `*RepositoryImpl`, `*ViewModel`, and `*Screen*` composable `internal`.
- ViewModels must extend `BaseViewModel` and define nested `Event`, `ViewState`, and `Action`.
- Every `composable<...>` route in `*NavHost.kt` must render its view via `AppScreen(...)` and inject its ViewModel via `koinViewModel<...>()`. Screen composables accept `viewState`, never a `ViewModel`.
- Write no comments, or at most a single one-line `//` comment. Multi-line `/* ... */` blocks and consecutive `//` comment lines are blocked.
- Never introduce magic numbers, hardcoded `Color(0x...)`, hardcoded secrets, inline Gradle dependency versions, `GlobalScope`, `runBlocking`, `println`, or wildcard imports.
- Maintain exact key parity between `values/strings.xml` and `values-hy/strings.xml`.
- Never bypass guardrails with `@Suppress`, `// detekt:`, `// ktlint-disable`, `// spotless:off`, `detektBaseline`, or `--no-verify`.
- Do not edit protected guardrail files listed in `AGENTS.md` without maintainer approval.
- Verify every change with `./gradlew guardrailsCheck`.
