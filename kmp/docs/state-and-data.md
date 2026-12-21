# State and Data

## Rules
- One contract per screen: `XUiState` (data class), `XAction` (sealed interface), `XEffect` only for real one-time UI commands.
- ViewModel exposes `StateFlow<UiState>`; UI collects with `collectAsStateWithLifecycle()`.
- A `Channel` is **not** durable storage and **not** exactly-once:
  - `receiveAsFlow()` delivers each event to one collector — collect once per screen root;
  - buffered events do not survive process death and may be stale;
  - an event can be lost if the collector is cancelled mid-handling.
- Events that must not be lost, duplicated or replayed go into **state + explicit acknowledgment**.
- Guard non-idempotent work before launching it. Choose deliberately: drop duplicates, serialize, cancel previous (search), or allow parallel.
- Decide the offline strategy per feature: network-only, cache-first, offline-first or sync queue. An in-memory list is not "offline-first".
- Give every data screen these states: initial loading, refreshing, paginating, empty, offline/stale, error, loaded.

## Do
- Update `isSubmitting` synchronously before launching work; reset it in `finally`; rethrow `CancellationException`.
- Use a `Mutex` / atomic gate when callbacks can arrive concurrently.
- Disable action controls while loading/submitting.
- Keep repository interfaces near consumers; inject implementations from the composition root.
- Keep API DTOs, domain models and UI models separate.
- Room/SQLDelight entities, DAOs and schema live in the database-owning module.
- DataStore only for preferences, with platform-specific file paths.
- Refresh keeps current items on screen; failed refresh never replaces valid data with an error screen.
- Paging: AndroidX Paging 3.4+ (multiplatform). Use `itemKey` / `itemContentType`, handle refresh/append/prepend `LoadState`, retry, end of list. Load the next page near the end.
- Pagers load data on `settledPage`, not on every page passed during a fling.

## Don't
- Don't create one global UI-event bus.
- Don't rely on `Channel.BUFFERED` for auth, payment or other critical transitions.
- Don't trust a short-lived `job?.isActive` check to guard a whole business operation.
- Don't run I/O, JSON/DB parsing or image decoding on the main thread.
- Don't refetch on every tab change, reload full lists, or key dynamic items by index.
- Don't show skeletons for cache hits.

## Example
```kotlin
data class HomeUiState(
    val isLoading: Boolean = false,
    val items: List<HomeItemUi> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: UiText? = null,
)

sealed interface HomeAction {
    data object Refresh : HomeAction
    data object Submit : HomeAction
    data class ItemSelected(val itemId: String) : HomeAction
}

class HomeViewModel(private val repository: HomeRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Refresh -> refresh()
            HomeAction.Submit -> submitOnce()
            is HomeAction.ItemSelected -> Unit // pure navigation is handled by Root
        }
    }

    private fun submitOnce() {
        if (_state.value.isSubmitting) return
        _state.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                repository.submit()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _state.update { it.copy(errorMessage = error.toUiText()) }
            } finally {
                _state.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun refresh() { /* keep items, show refresh indicator, update state */ }
}
```

```kotlin
// One-time UI commands only (snackbar, optional notification).
@Composable
fun <T> SingleActionEffect(
    flow: Flow<T>,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onEvent: suspend (T) -> Unit,
) {
    val owner = LocalLifecycleOwner.current
    val currentHandler by rememberUpdatedState(onEvent)
    LaunchedEffect(flow, owner, minActiveState) {
        owner.lifecycle.repeatOnLifecycle(minActiveState) {
            flow.collect { event -> currentHandler(event) }
        }
    }
}
```
