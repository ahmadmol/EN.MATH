# Architecture

## Rules
- Pick the smallest layout that fits the app. Lean MVP by default; grow modules only when real features justify them.
- Dependency direction: `androidApp` / `iosApp` → `shared` → `feature` + `data` + `core`. `feature` → `core` contracts + needed data interfaces. The composition root (`shared`) wires implementations.
- Features never depend on other feature implementations or on `shared`. Cross-feature contracts go in `core:navigation` or a `feature:x:api` module only when a concrete need exists.
- The iOS umbrella framework is built from `shared`. Export other modules only when Swift actually needs them.
- Each feature owns its contract, ViewModel, Root, stateless Screen, private components and resources.
- Navigation is centralized: features get callbacks or a narrow navigator interface, never the mutable back stack.
- Duplicate-tap protection lives at the navigation boundary, not in `Channel` / `SharedFlow` / `Effect`.

## Do
- Lean MVP layout:
  ```text
  androidApp/  iosApp/  shared/{commonMain,androidMain,iosMain,commonTest}
  core/designsystem/  core/data/  feature/home/  feature/<required>/
  gradle/libs.versions.toml  docs/PROJECT_FOUNDATION.md
  ```
- Medium/large apps add only what is needed: `core/{common,navigation,ui,network,database,datastore,testing}`, `data/<domain>/`, `build-logic/convention/`, `docs/ARCHITECTURE_DECISIONS.md`.
- Feature layout:
  ```text
  feature/home/src/commonMain/kotlin/.../home/
  ├── presentation/
  │   ├── HomeContract.kt     # UiState, Action, Effect (Effect only if needed)
  │   ├── HomeViewModel.kt
  │   ├── HomeRoot.kt         # VM + effects + navigation callbacks
  │   ├── HomeScreen.kt       # stateless content + previews
  │   └── components/
  ├── domain/                 # ONLY when rules are nontrivial
  ├── data/                   # ONLY feature-exclusive data
  └── di/HomeModule.kt
  ```
- Choose the simplest navigation path:
  - **Pure tap:** screen calls `onItemClick(id)` → Root → navigator. No ViewModel round-trip.
  - **Needs validation / API / permission:** action → ViewModel → state (or a feature-local effect) → Root → navigator.
  - **Auth, payment and other critical flows:** derive from persistent state / server truth, not from an ephemeral effect.
- **Navigation 3 (preferred for new apps):** `@Serializable` keys implementing `NavKey`; app-owned back stack via `rememberNavBackStack` + `NavDisplay`; polymorphic serializers in `SavedStateConfiguration` for iOS.
- Navigator push policy: reject while a transition is pending → check the active destination → skip if the same key is on top → mutate the stack once. Release the guard when the destination is `RESUMED` or the transition finishes, including cancel/error paths.
- Make the policy per action: `IgnoreWhileTransitioning`, `SingleTop`, `ReplaceTop`, `AllowMultiple`.
- **Navigation 2 (existing apps only):** use `navigateSafe` / `popBackStackSafe` (below) and `dropUnlessResumed { }` at click sites.
- Platform entry points: Android calls shared `App()`; iOS uses `fun MainViewController() = ComposeUIViewController { App() }` with the **real** generated Swift symbol. Initialize DI exactly once.
- Write `docs/PROJECT_FOUNDATION.md` (scope, feature map, assumptions, architecture choice, build commands) for a new project.

## Don't
- Don't create empty Gradle modules, one-file use cases, or `state/` `action/` `effect/` folders.
- Don't keep a second theme in `shared`.
- Don't put a central DB schema in a module that depends on feature implementations.
- Don't force every tap through ViewModel + Effect when it is pure navigation.
- Don't navigate from inside reusable cards or buttons.
- Don't copy Nav2 `NavController` extensions into Navigation 3 code.
- Don't rely on `launchSingleTop` alone: two different destinations can still enqueue in one transition.
- Don't use Android `Context` or Android-only `NavController` in `commonMain`.

## Example
```kotlin
// Navigation 2 only — a layer of protection, not a full guarantee.
fun <T : Any> NavController.navigateSafe(route: T, builder: NavOptionsBuilder.() -> Unit = {}) {
    if (currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) return
    navigate(route) {
        launchSingleTop = true
        builder()
    }
}

fun NavController.popBackStackSafe(): Boolean {
    if (currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) return false
    return popBackStack()
}
```

```kotlin
@Composable
fun HomeRoot(
    viewModel: HomeViewModel,
    onOpenProfile: () -> Unit,
    onOpenItem: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SingleActionEffect(viewModel.effects) { effect ->
        when (effect) {
            is HomeEffect.OpenValidatedItem -> onOpenItem(effect.itemId)
            is HomeEffect.ShowTransientError -> snackbarHostState.showSnackbar(effect.message.resolve())
        }
    }

    HomeScreen(state = state, onAction = viewModel::onAction, onProfileClick = onOpenProfile)
}
// UiText.resolve() is a project-specific helper, not a library API.
```
