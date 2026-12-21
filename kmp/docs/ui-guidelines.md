# UI Guidelines

## Rules
Hard rules — never broken:
1. **Performance beats decoration.** Drop or simplify any animation that regresses frame timing or input latency.
2. **Read animation state only in** `graphicsLayer {}`, `offset { IntOffset(...) }`, `layout {}` or `draw* {}` — never in a composable body.
3. **Pass lambdas (`() -> Float`)**, not animated values, down the tree.
4. **Springs for movement and selection; tweens for opacity and color** (they must never overshoot).
5. **One timeline per screen, 3–6 visual groups.** No per-card / per-row coroutines or infinite animations.
6. **Never break native feel:** predictive back, iOS swipe-back, RTL, IME, focus, hit targets.
7. **Never fabricate metrics** ("60/120 FPS", "zero jank") — see `docs/testing.md`.
8. **Respect Reduced Motion** and never block taps while content enters.

Design system:
- `AppTheme`, colors, typography, spacing, shapes live only in `core:designsystem`. Screens use tokens, never raw values.
- Motion tokens live in `AppMotion` (derived from `MaterialTheme.motionScheme` when available). Screens never hard-code timings.

## Do
- Starting motion tokens (tune once in `AppMotion`, then keep consistent):

  | Purpose | Timing | Notes |
  |---|---:|---|
  | Press / toggle / selection | 90–200 ms or fast spatial spring | Interruptible |
  | Element entrance / fade | 150–250 ms | 8–16 dp rise |
  | Screen content arrival | 260–380 ms | Fade + small translation |
  | Page / back transition | 250–350 ms | Slide + fade, **no scale** |
  | Stagger step | 25–50 ms | Max ~6 groups, whole sequence ≤ ~400 ms |
  | Loading → content | 160–240 ms | Crossfade |
  | Reduced motion | ≤ 150 ms crossfade | No travel, stagger, parallax or shimmer |

- Render the screen shell immediately, then reveal header → filters → content → secondary actions in reading order.
- Play the entrance once per back-stack entry (`rememberSaveable` flag). Use `PageSurface` for an opaque background + entrance.
- Navigation host forward transitions are `None` (the screen draws its own entrance); pop and predictive pop use the **same non-scaling** functions.
- Nav2: set all six transition slots. Nav3: set `transitionSpec`, `popTransitionSpec` and `predictivePopTransitionSpec`.
- Use the right API: `graphicsLayer` (alpha/translate/scale), `offset {}` (position), `animateContentSize` / `animateBounds` (size), `updateTransition` (multi-property), `AnimatedVisibility` / `AnimatedContent` (presence/state), `Modifier.animateItem()` (lazy lists), `drawWithCache` (brushes/paths).
- Tabs/chips for sibling pages → lazy `HorizontalPager` synced both ways; indicator follows `currentPage + currentPageOffsetFraction`.
- Layout-matched skeletons only if loading takes > ~150–300 ms; one shared shimmer per screen; stop it offscreen and under reduced motion.
- `PullToRefreshBox` for refreshable lists; keep items visible during refresh.
- Every tappable control gives instant feedback. Selected items get +1–3 dp lift and a clearer border/fill.
- Use stable Material 3 Expressive components when they match the brand.
- Touch targets ≥ 48 dp (Android) / 44 pt (iOS); handle insets, keyboard (`imePadding`), cutouts, tablets, dark mode.

## Don't
- Don't use `scaleIn` / `scaleOut` or the ~70% previous-screen scale in back transitions, or omit predictive slots.
- Don't trigger entrances with `LaunchedEffect(Unit)` without a saveable guard.
- Don't read animated values in composition: `Modifier.alpha(animated)`, `background(animatedColor)`, `padding(animatedDp)`, `size(animatedDp)`.
- Don't animate whole lazy lists, offscreen items or hundreds of rows; don't introduce `LazyColumn` just to animate 2–5 cards.
- Don't animate font size per frame, or animate blur / large shadows on many items.
- Don't stack a second animation on dialogs, sheets or popups.
- Don't animate inside `AndroidView` / `UIKitView`; animate the surrounding Compose chrome.
- Don't add motion on high-frequency utility screens (fast data entry, search-first) when it slows the user.

## Example
```kotlin
@Composable
fun rememberEntranceProgress(entryKey: Any, motionEnabled: Boolean, durationMillis: Int = 340): () -> Float {
    var hasPlayed by rememberSaveable(entryKey) { mutableStateOf(!motionEnabled) }
    val timeline = remember(entryKey) { Animatable(if (hasPlayed || !motionEnabled) 1f else 0f) }

    LaunchedEffect(entryKey, motionEnabled) {
        when {
            !motionEnabled -> { timeline.snapTo(1f); hasPlayed = true }
            !hasPlayed -> {
                timeline.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
                hasPlayed = true
            }
        }
    }
    return remember(timeline) { { timeline.value } }
}

fun Modifier.revealGroup(progressProvider: () -> Float, groupIndex: Int, maxGroups: Int = 6, offsetDp: Dp = 12.dp) =
    graphicsLayer {
        val raw = progressProvider()
        if (raw >= 1f) { alpha = 1f; translationY = 0f; return@graphicsLayer }
        val stagger = groupIndex.coerceIn(0, (maxGroups - 1).coerceAtLeast(0)) * 0.075f
        val progress = ((raw - stagger) / (1f - stagger)).coerceIn(0f, 1f)
        alpha = progress
        translationY = (1f - progress) * offsetDp.toPx()
    }
```

```kotlin
// Non-scaling back transitions (Start/End keep RTL correct).
fun AnimatedContentTransitionScope<*>.pagePopEnter(): EnterTransition =
    slideIntoContainer(SlideDirection.End, tween(AppMotion.PAGE_MS, easing = AppMotion.EnterEasing)) { it / 5 } +
        fadeIn(tween(AppMotion.PAGE_MS))

fun AnimatedContentTransitionScope<*>.pagePopExit(): ExitTransition =
    slideOutOfContainer(SlideDirection.End, tween(AppMotion.PAGE_MS, easing = AppMotion.ExitEasing)) { it / 5 } +
        fadeOut(tween(AppMotion.PAGE_MS))

NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider = entryProvider { entry<SomeRoute> { PageSurface { SomeScreen() } } },
    transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
    popTransitionSpec = { pagePopEnter() togetherWith pagePopExit() },
    predictivePopTransitionSpec = { _ -> pagePopEnter() togetherWith pagePopExit() },
)
```
