# Project: MyCardholder (`my.passman`)

## Architecture

- Single Activity design pattern
- MVVM with unidirectional data flow (UI State + Events)
- Jetpack Compose for the UI
- Hilt for dependency injection
- Navigation Compose with type-safe routes

## UI and navigation

- Screens and dialogs are written in Compose only, no XML layouts
- Every screen or sheet has a route in `ui/navigation/Routes.kt` and a destination in `AppNavHost`; bottom sheets are `bottomSheet` destinations, shown by `BottomSheetHost`
- Screen changes are instant, except tab switches and the card screen over the card list (fades); screens share elements by `Modifier.shared` from `ui/navigation/SharedElements.kt`
- A text field opened with a screen takes focus with `FocusWhenShownEffect`, so the keyboard does not stop the transition
- Home screen widgets stay on RemoteViews

## Conventions

- ViewModels expose StateFlow<UiState>, never mutable state directly
- All screen ViewModels inherit from BaseViewModel
- ViewModels read screen arguments with `requireArgument`/`argument` by route property, not `toRoute`, which needs android.os.Bundle in unit tests
- A destination's ViewModel comes from hiltViewModel, and BaseEventsEffect handles its BaseEvents
- Screen composables take UiState and event lambdas and keep no state of their own; only the screen's entry point touches the ViewModel
- Collect state with collectAsStateWithLifecycle
- Every screen composable has a @Preview

## Testing

- ViewModels: JUnit5 + Turbine for Flow testing + MockK
- Minimum 80% coverage on ViewModel and Repository layers
