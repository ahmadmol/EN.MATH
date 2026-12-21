# Testing

## Rules
- Every change ships with tests for what it changes. Compiling is not passing; looking good is not passing.
- Report each check as **PASS / FAIL / NOT RUN / BLOCKED (reason)**. A missing tool or device is BLOCKED, never PASS.
- On non-macOS machines the iOS build is **NOT RUN** — say so.
- Performance claims need release-build measurements on a physical device. The simulator and debug builds are never performance proof.
- Turn off diagnostic tracing (recomposition tracing, `LookaheadAnimationVisualDebugging`) before measuring.

## Do
- Baseline tests:
  - **ViewModel:** loading, success, failure, cancellation, repeated actions.
  - **Navigation bursts:** 5 taps on the same card, 2 different cards, 5 back taps, reselect the active tab, navigate during a running transition.
  - **Effects:** screen briefly inactive, collector restarted, stale command, no double collectors.
  - **Data:** DTO mapping, repository errors.
  - **UI smoke:** first render, basic clicks, empty/error states, RTL/LTR.
- Compose UI tests in `commonTest` with v2 `runComposeUiTest`. It uses `StandardTestDispatcher`, so advance clocks explicitly (`waitForIdle()`, `mainClock.advanceTimeBy(...)`).
- Step through animations with `mainClock.autoAdvance = false`.
- Use stable `testTag`s and semantics assertions for selected/progress state.
- **Tier A (daily UI edits):** check no replay on revisit, Reduced Motion, RTL offsets, back gestures; run unit/UI tests; give a Tier A summary.
- **Tier B (new screen classes, heavy lists, sheets, shared elements, release):** Tier A + Android Macrobenchmark `FrameTimingMetric` (P50/P90/P95/P99) on a mid-range device with a release-based `benchmark` build + iOS Instruments (Animation Hitches) on a real iPhone. Decide **KEEP / SIMPLIFY / REMOVE**.
- Frame budgets: 60 Hz ≈ 16.67 ms, 90 Hz ≈ 11.11 ms, 120 Hz ≈ 8.33 ms.

## Don't
- Don't modify business logic to make UI tests pass.
- Don't cite debug-build or simulator numbers as performance results.
- Don't assert process-death restoration for `Channel` events.
- Don't add Macrobenchmark/Instruments setup only to tick a box; use it when available and useful.

## Example
```kotlin
@Test
fun entrance_doesNotReplay_onReturn() = runComposeUiTest {
    mainClock.autoAdvance = false
    setContent { AppTheme { HomeScreen(state = sampleState, onAction = {}, onProfileClick = {}) } }
    mainClock.advanceTimeBy(400)
    onNodeWithTag("home_header").assertIsDisplayed()
}
```

```text
Screen / component (Tier A or Tier B):
Motion plan & ownership (screen / section / child):
APIs & phase safety (Draw / Layout / Composition):
Android: device, build, before -> after P50/P95/P99  | NOT RUN (Tier A)
iOS: device, build, before -> after hitches          | BLOCKED (no device)
Accessibility + Reduced Motion + RTL/LTR + back gesture:
Tests run & results:
Unverified items:
Decision: KEEP / SIMPLIFY / REMOVE
```
