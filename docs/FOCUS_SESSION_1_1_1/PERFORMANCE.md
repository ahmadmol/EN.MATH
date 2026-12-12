# Performance notes — Focus Session

## Method

No dedicated before/after frame-time capture was run on an emulator or phone in this delivery. Baseline expectations follow existing companion jank policy (`CompanionJankProbe`).

## Design choices that protect smoothness

- Timer ticks every 250 ms from `elapsedRealtime`, not per Compose frame redraw loops inventing time.
- Companion artwork uses existing cached drawables; no per-frame asset reload.
- Idle breathing is a single `InfiniteTransition` and is disabled under Reduce Motion / non-RESUMED lifecycle.
- Focus route hides bottom navigation (not a sixth tab) and suppresses gem snackbars during the session.
- Journey path layout algorithms were not modified; only sheet/home entry actions were added.

## Recommended follow-up on device

1. Record `CompanionJankProbe` / GPU rendering while: Home → Focus setup → 25 min timer (accelerated) → summary.  
2. Compare against pre-feature Home scroll jank on the same G9 path.  
3. Capture light/dark + font 200% screenshots from the preview matrix or UiAutomation.
