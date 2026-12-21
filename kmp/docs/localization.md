# Localization

## Rules
- Support **Arabic (RTL)** and **English (LTR)** when the project is multilingual. Both are first-class.
- All user-facing text comes from Compose Multiplatform `composeResources` (`values/strings.xml`, `values-ar/strings.xml`). No hardcoded strings in UI.
- ViewModels expose `UiText` (resource id + args, or dynamic string), never resolved strings and never Android `Context`.
- Layout uses logical directions: `start` / `end`, `Alignment.Start`, `Arrangement.Start`. Never `left` / `right` for content.
- Horizontal motion and offsets derive from `LocalLayoutDirection`.
- Shared design resources live in `core:designsystem`; feature-only strings stay internal to the feature.

## Do
- Mirror directional icons (back, forward, chevrons, progress direction); keep non-directional icons (play, check, logos) unmirrored.
- Format numbers, dates and currency with the locale; decide once whether Arabic uses Arabic-Indic or Latin digits.
- Wrap mixed Arabic/English content correctly; test long Arabic and long English labels.
- Use `LineHeightStyle.Mode.PerLine` (Compose 1.13+) for mixed scripts so tall glyphs don't clip.
- Keep tabs, chips and step indicators in reading order; pagers swipe in the natural direction.
- Step transitions slide toward **Start** going forward and **End** going back.
- Test RTL + LTR with large font scale and screen readers.

## Don't
- Don't concatenate translated strings; use placeholders (`%1$s`).
- Don't mirror images or icons that have no direction.
- Don't use fixed widths that clip Arabic text, or tiny fonts to fit content.
- Don't put locale logic in `commonMain` that depends on Android APIs.

## Example
```kotlin
sealed interface UiText {
    data class Res(val id: StringResource, val args: List<Any> = emptyList()) : UiText
    data class Dynamic(val value: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Res -> stringResource(id, *args.toTypedArray())
    is UiText.Dynamic -> value
}

// Direction-aware horizontal offset
@Composable
fun Modifier.slideFromStart(progress: () -> Float, distance: Dp = 16.dp): Modifier {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    return graphicsLayer { translationX = sign * (1f - progress()) * distance.toPx() }
}
```
