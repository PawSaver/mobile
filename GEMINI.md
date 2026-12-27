# PawSaver — Gemini / Antigravity Instructions

Read and strictly follow [AGENTS.md](./AGENTS.md) as the single source of truth for this repository.

## Non-Negotiable Summary
1. Respect the fail-closed module dependency graph in `gradle/guardrails.gradle.kts`.
2. Keep `feature/*/domain` pure, `feature/*/ui` free of `data.repository`/`data.usecases`/`network`/`io.ktor`/`koinInject`/`koinViewModel`.
3. Reuse `:core:ui` wrappers (`AppButton`, `AppOutlinedButton`, `AppTextButton`, `AppTextInput`, `AppPasswordInput`, `AppDropdownField`, `AppCard`, `AppDialog`, `AppScaffold`, `AppEmptyState`, `AppErrorState`, `AppPetImage`, `AppStatusBadge`, `AdoptionPetCard`, `LostPetCard`, `PetDetailsSection`, `PetImagePicker`, `ContactInfoBottomSheet`, `LocationVisualizer`, `LocationMapPicker`). Never import raw Material3 `Button`/`OutlinedButton`/`TextButton`/`OutlinedTextField`/`TextField`/`AlertDialog`/`Scaffold` in `feature/*/ui/`.
4. Declare every feature `*UseCase`, `*UseCaseImpl`, `*Repository`, `*RepositoryImpl`, `*ViewModel`, and `*Screen*` composable `internal`. Every ViewModel extends `BaseViewModel` with nested `Event`, `ViewState`, and `Action`.
5. Every `composable<...>` route in `*NavHost.kt` must render its view via `AppScreen(...)` and inject its ViewModel via `koinViewModel<...>()`. Screens receive `viewState`, never a `ViewModel`.
6. No giant comments: write self-documenting code with no comments or at most a single one-line `//` comment (multi-line `/* ... */` blocks and consecutive `//` lines are blocked).
7. Use design tokens (`AppSpacing`, `AppLayout`, `AppIconSize`, `AppMotion`, `MaterialTheme.colorScheme.*`). Keep `values/strings.xml` and `values-hy/strings.xml` in exact key parity.
8. Never commit secrets, add `@Suppress` guardrail bypasses, modify protected guardrail files, or run `detektBaseline` / `--no-verify`.
9. Run `./gradlew guardrailsCheck` before finishing any code change.
