# EN.MATH Level 03 (kmp/): project rules

These rules come first. The general KMP / CMP rules below come from the team kit
[SWB-development/general-project-structure › KMP/kmp-ai-kit](https://github.com/SWB-development/general-project-structure/tree/main/KMP/kmp-ai-kit),
copied with `docs/` and `specs/_template.md` on 2026-12-21. Where the two disagree, this section wins.

## Site parity
- The app must look and behave like the owner-approved L3 site (`kmp/PORTING.md`). The site is the reference for layout, content, flows and motion.
- If a kit rule would change something the site does (a transition, a tab behaviour, a layout direction), do not change it on your own: raise it with the owner.
- `absolutePadding` / `AbsoluteAlignment` often port the site's physical CSS `left`/`right` on purpose. Check the site before switching one to `Start`/`End`.

## Where the code stands (known gaps, see the gap list in the owner's doc)
- There are no ViewModels yet. The state lives in `EM.st`; screens navigate with `EM.go(id, p)`, `EM.back()`, `EM.tab(k)`.
- Persistence: the profile and settings are saved with SQLDelight in `:data` (`specs/profile-persistence.md`). `:core` declares `Store` and `Saved`; `MainActivity` injects `androidStore(context)`. A new saved field goes in `Saved`, `EM.saved()` / `EM.restore()`, a `.sq` column, a `.sqm` migration and `SqlStore`, with a test. A small choice (study days, energy, look, theme) needs no column: put it in `EM.st.prefs`.
- Progress: every finished activity calls `EM.finish(kind, ...)`, which logs a `Session` with its `Try` list. XP, level, streak, mastery, path and mistakes are computed from that log (`core/Progress.kt`, `specs/progress-persistence.md`); never store or hard-code them. Purchases go through `EM.buy`, the week's plan is `EM.week()` (`core/Plan.kt`), reviews are `EM.progress.due`, energy is `core/Energy.kt`. `D[...]` returns the student's numbers once `EM.startProgress` ran, and `EM.progress` is null in renders, where the demo numbers stay. The spec lists what is still demo data.
- Path rules: stars and pass marks are the owner's decision (`Progress.passMark`, `starsOf`, `OPTIONAL`); do not change them alone. An open quiz or exam is kept in `prefs` (`Open` in `sec/assess/Runner.kt`, answers through `ex/Keep.kt`): a new question type used in a test needs its case in `Keep`.
- Phone services go through `EM.device` (`core/Device.kt`, null in renders): reminders (`specs/reminders.md`) and backup files (`specs/backup.md`).
- Maths engine: `:engine` is the legacy `:core:math` from `main`, moved here and extended since (integration by parts, sums of logarithms, `solve/Trig.kt`; package `com.ahmadmol.enmath.core.math`, entry `MathEngine`). It is JVM Kotlin (`java.math`), which works because both targets are JVM; an iOS target would need it ported first. Its tests run with `:engine:desktopTest`. Do not edit its maths here without the same test discipline as on `main`.
- The solver (`sec/tools/EngineSolve.kt`) takes its steps from `MathEngine.solve` with the student's stage, off the main thread. When the engine declines an equation for the stage, the screen keeps the site's own solution. The calculator (`calcOut` in `Calc.kt`, `MathEngine.calculate`) and «Check my work» (`followsLine`, the engine's `FindError.locate`) use the engine too.
- Engine tools (`specs/engine-tools.md`): a real Baccalaureate student also gets derivatives, limits, integrals, exponential/log, trigonometric and complex-root equations (`Calculus.kt`, `CalcScreen.kt`) and the study and graph of any function (`StudyEngine.kt`). A new engine rule needs its name in `CALC_RULES` or `RULES`; new Arabic wording needs a line in `review_needed.tsv`.
- Question bank (`specs/content-bank.md`): templates in `ex/Bank*.kt`, checked by the engine, read through the content database (`EM.content`, `Content.sq`). A new template needs a line in `ContentReview.kt`. Only a teacher's approval changes a line, and `checkContentApproved` stops a release build while one is a draft.
- Games (`specs/games.md`): a real student plays the hands-on rounds (`Hands.kt`, `HandsData.kt`); renders keep the site's. The points are provisional until the owner decides.
- Content: the curriculum structure in `DataJson.kt` already follows the books' index. The only lesson content on `main` is a Grade 9 draft bank (192 questions, 6 per lesson, "DRAFT, NOT READY FOR STUDENT PUBLICATION", rights pending) and a 6-question pilot; the Baccalaureate has metadata only. The owner decided (2026-12-21) to add it as a draft for test builds only: `specs/g9-draft-bank.md` (`EM.drafts`, `ex/Drafts.kt`, `tools/import_g9_draft.py`). Never show it in a release build.
- Strings are inline, in both languages, through `EM.t(ar, en)`. There is no iOS target: Android plus `desktop` (JVM), used only for renders.
- New code follows the kit. Existing screens move to a contract + ViewModel one at a time, when they get real data. Never rewrite them all at once.

## Navigation and motion in this app
- `EM.go` and `EM.open` ignore a second request for the screen or sheet already on top. `ScreenStack` blocks taps on the screen that is leaving. Do not add per-button debounce on top of this.
- Timings come from `Mo` (`core/Theme.kt`): `Mo.xs … Mo.xl`, or `Mo.d(full, reduced)` for a custom duration. Decorative loops check `Mo.still`. Functional motion (countdowns, loading spinners) keeps running.
- Reduced motion follows the in-app switch (Me › Settings) and Android's "Remove animations" (`MainActivity.syncMotion`).
- `EM.refresh()` rebuilds the whole screen (`key(EM.tick)`) and replays its entrance. Prefer snapshot state (`mutableStateOf`, `mutableStateMapOf`) so only what changed recomposes.

## Build and checks
- Use the commands in `kmp/PORTING.md`: JDK 21, `--offline`, the build lock, never `--stop`. Render with `:sec:<m>:desktopTest -Pl3only=<ids>`, one module per gradle call, then run `python tools/compare.py <id>__`.
- Debug APK for the owner's phone only when the owner asks: `:androidApp:assembleDebug`, then `adb install -r`. Release / R8 builds only after the owner approves the Debug build.

---

# KMP / CMP Rules

Kotlin Multiplatform + Compose Multiplatform apps for **Android and iOS**.
Topic details live in `docs/`. Read the doc for the area you touch before editing it.

## Before writing code
- Read the task's spec in `specs/` (create one from `specs/_template.md` for a new feature).
- Inspect the repo first: `gradle/libs.versions.toml`, modules, Kotlin, CMP, Material 3, Lifecycle, Navigation (2 or 3) versions. See `docs/libraries.md`.
- Find the existing patterns (theme, `AppMotion`, navigation, DI, `UiText`) and reuse them. Never recreate working code.
- Check which APIs exist in `commonMain` vs `androidMain` / `iosMain` before using them.
- Run `./gradlew tasks` before naming any Gradle task in commands or reports.

## Workflow
- **New app or module:** `docs/architecture.md` → scaffold → wire one real vertical slice → validate → report (skill `kmp-new-project`).
- **New feature / screen:** spec → contract (`UiState` / `Action` / `Effect`) → ViewModel → stateless screen + previews → tests (skill `kmp-new-feature`).
- **Everyday UI change:** Tier A fast path in `docs/testing.md`.
- **App-wide motion pass:** one screen at a time; finish, test and record a screen before starting the next (skill `kmp-motion-pass`).
- **Redesign one screen:** strictly screen-local, with real screenshots and two visual passes (skill `cmp-screen-redesign`).
- **Release:** Tier B benchmark gate on release builds (skill `kmp-release-check`).

## Must
- Build real, compiling code — not plans or empty folder trees.
- Keep shared logic, ViewModels, UI state and Compose screens in `commonMain`; platform code only in platform source sets.
- Use unidirectional data flow: state down, actions up. One contract per screen.
- Keep `AppTheme` and design tokens only in `core:designsystem`; timings only in `AppMotion` / `MaterialTheme.motionScheme`.
- Protect navigation against rapid double taps at the navigation boundary, and guard non-idempotent ViewModel work.
- Read per-frame animation values only in `graphicsLayer {}`, `offset {}`, `layout {}` or `draw* {}`.
- Support Arabic RTL and English LTR with `Start`/`End`, never `Left`/`Right`.
- Respect Reduced Motion, insets, keyboard, font scaling and 48 dp / 44 pt touch targets.
- Report every check honestly as PASS / FAIL / NOT RUN / BLOCKED (reason).

## Never
- Never invent endpoints, credentials, permissions, business rules or APIs that you have not verified.
- Never commit secrets or store tokens in plain preferences.
- Never upgrade dependencies just to add motion, or add Lottie / Rive / blur / animation libraries without need and measurement.
- Never use deprecated APIs in new code (list in `docs/libraries.md`).
- Never scale the previous screen (~70%) in back or predictive-back transitions, and never break predictive back or iOS swipe-back.
- Never replay entrance animations on recomposition, rotation or back-stack return; never block taps during an animation.
- Never let features import other features or `shared`; never navigate from inside reusable cards/buttons.
- Never claim FPS, "zero jank", iOS builds or passing tests without real evidence.

## Definition of Done
- Code compiles for every target that can run on this machine; tests for the change exist and pass.
- Loading, empty, error, success (and offline where relevant) states are handled.
- RTL + LTR, Reduced Motion, large font and touch targets checked.
- No regression in existing behavior, business rules or other screens.
- Final report lists: changed files, decisions, commands run with results, and what is unverified.
