# Libraries

## Rules
- **Version preflight first.** Read the installed Kotlin, Compose compiler, CMP (or Compose BOM), Material 3, Navigation (2/3), `navigationevent`, Lifecycle, Paging, AGP, `compileSdk`/`targetSdk`, iOS deployment target.
- Map each CMP artifact to its Jetpack basis using the CMP release notes. CMP Navigation / Adaptive / `navigationevent` can trail Android.
- Use an API only if it exists in the installed version; otherwise use the documented fallback.
- **Don't upgrade dependencies** unless the user asks. Never upgrade just for motion.
- All versions live in `gradle/libs.versions.toml`. Add convention plugins only when they remove real duplication.
- Add a library only when it fills a real gap and supports both Android and iOS.

## Do
- Reference baseline (Dec 2026, orientation only): Kotlin 2.5.0 · Compose Multiplatform 1.13.0 · Material 3 1.5.0 · Navigation 3 1.2.x · `navigationevent` 1.2.0 · Lifecycle 2.11 · Paging 3.5.x.
- Default stack: Koin (or manual DI for tiny apps) · Ktor client · kotlinx.serialization · Coroutines · Room KMP or SQLDelight · DataStore (preferences only) · Compose resources · Material 3.
- Gradle with AGP 9+:
  - `androidApp` uses `com.android.application`.
  - KMP library modules use `com.android.kotlin.multiplatform.library` with `kotlin { android { … } }`.
  - Never combine an Android app/library plugin with KMP in the same module.
- Targets: `android`, `iosArm64`, `iosSimulatorArm64`. Add desktop/web only when requested.
- Share design-system resources with `publicResClass = true` and a unique `packageOfResClass`; keep feature resources internal.
- Enable `androidResources { enable = true }` only in modules that need it.
- Enable `androidHostTest` / `androidDeviceTest` compilations explicitly when needed.
- Navigation 2 is in maintenance mode: keep it in existing apps, choose Navigation 3 for new ones. Don't migrate just for motion.

## Don't
Never use these in new code:

| Deprecated / removed | Use instead |
|---|---|
| `Modifier.onFirstVisible` | `Modifier.onVisibilityChanged` |
| `Modifier.onFocusedBoundsChanged` | removed (no-op in Compose 1.13) |
| `animateItemPlacement` | `Modifier.animateItem()` |
| ConstraintLayout / MotionLayout for Compose | native layouts, `SharedTransitionLayout`, animation APIs |
| `FlowRow` / `FlowColumn` (new layouts) | `FlexBox` / `Grid` (Compose 1.13) |
| value-based `BasicTextField`, `VisualTransformation` | `TextFieldState` + `InputTransformation` / `OutputTransformation` |
| Compose Material 2 | Material 3 |
| v1 Compose UI test APIs | v2 (`runComposeUiTest`) |
| `WebElementView` | `HtmlElementView` |
| `Key.Home` | `Key.MoveHome` / `Key.SystemHome` |
| `PointerIcon.Companion.fromKeyword` | `PointerIcon(...)` |

- Don't assume Skottie is bundled (CMP 1.13+): declare `org.jetbrains.skiko:skiko-skottie` explicitly.
- Don't add Lottie, Rive, physics engines, blur filters or animation libraries unless the artwork needs them and profiling proves the cost is fine.
- Don't paste examples from incompatible AGP/KGP versions (`androidLibrary { }` vs `android { }`).

## Example
```text
Version preflight
Kotlin 2.5.0 · CMP 1.13.0 · Material3 1.5.0 · Navigation 3 1.2.2 · Lifecycle 2.11.0
AGP 9.x · compileSdk 37 · iOS 16.0
Missing APIs → fallback: predictivePopTransitionSpec → popTransitionSpec (non-scaling)
Upgrades: none
```
