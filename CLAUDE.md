# Project: MyCardholder (`my.passman`)

## Architecture

- Single Activity design pattern
- MVVM with unidirectional data flow (UI State + Events)
- Jetpack Compose for the UI (migration from Fragments, XML layouts and View Binding in progress)
- Hilt for dependency injection
- Navigation Compose with type-safe routes (migration from Navigation Component + SafeArgs in progress)

## Compose migration

- New screens and dialogs are written in Compose only, no new XML layouts
- Migrate one screen per change; until the migration ends, a screen's fragment hosts it in a ComposeView
- Keep navigation in the XML nav graph with SafeArgs until all screens are migrated, then replace it with Navigation Compose in one change and remove the fragments
- Home screen widgets stay on RemoteViews

## Conventions

- ViewModels expose StateFlow<UiState>, never mutable state directly
- All screen ViewModels inherit from BaseViewModel
- ViewModels read screen arguments with `requireArgument`/`argument` by route property, not `toRoute`, which needs android.os.Bundle in unit tests
- All fragments inherit from BaseComposeFragment or BaseComposeDialogFragment (until fragments are removed)
- Screen composables take UiState and event lambdas and keep no state of their own; only the screen's entry point touches the ViewModel
- Collect state with collectAsStateWithLifecycle
- Every screen composable has a @Preview

## Testing

- ViewModels: JUnit5 + Turbine for Flow testing + MockK
- Minimum 80% coverage on ViewModel and Repository layers
