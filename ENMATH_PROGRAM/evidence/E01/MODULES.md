# E01 — Module skeleton and first moves

**Date:** 2026-12-09 · **Branch:** `program/e01-foundation` · **Rule:** strangler (AD-10): screens stay in `:app` until G-D3.

## Modules in the build

`settings.gradle.kts` includes 23 new modules next to `:app`:

- **core:** common, content, data, designsystem, gamification, learning, math, model, navigation, testing, ui
- **feature:** assessment, curriculum, entry, games, home, planner, player, profile, progress, review, teacher, tools

`enmath.module-boundaries` (root build) fails the build if any `feature` depends on another `feature`, or `core` on `feature`; it reported 27 modules checked.

## What moved (package names unchanged, `git mv`, byte-identical at the move: `R100`)

The later commit `8e71afe` reformatted three moved files (`LocalGemsPolicy.kt`, `LocalGemCatalog.kt`, `G9CatalogModels.kt`) with ktlint. Only whitespace, wrapping and trailing commas changed, plus one scoped suppression; the independent review compared them token by token. That commit is listed in `.git-blame-ignore-revs`.

| From `:app` | To | Why it can move now |
|---|---|---|
| `core/model/{Models,ProductModels,G9CatalogModels,DemoRolePolicy}.kt` | `:core:model` | Plain Kotlin data and enums, no Android imports |
| `core/data/{G9AnswerPolicy,MathInput}.kt` | `:core:math` | Exact BigInteger arithmetic, depends only on the model |
| `core/localgems/{LocalGemsPolicy,LocalGemCatalog}.kt` | `:core:gamification` | Gem rules (10 / 5, caps 40/day and 120/week), no Android imports |
| `app/src/test/resources/fixtures/legacy-v1/` (22 files) | `:core:testing` resources | Backlog B-04; `FixtureIntegrityTest` checks every SHA-256 |

Each new module has a test of its own: `DemoRolePolicyTest`, `G9AnswerPolicyTest` (exact fraction equivalence) and `LocalGemsPolicyTest` (the 40-gem daily cap).

## Deliberately not moved

- **`LearningRules`:** it is declared inside `ProductRepository.kt` and reads `StudentCatalog`, `SharedPreferences` and `org.json`. It moves with the catalog in E02, once `:core:content` owns the catalog.
- **All screens:** these stay in `:app` until the G-D3 design approval; the feature modules are empty shells until then.

## Side effects handled

- **Smart casts:** Kotlin refuses smart casts on properties declared in another module. There were three call sites:
  - `AppViewModel.kt:68`
  - `ProductProfileScreens.kt:265`
  - `WorkspaceScreens.kt:1217`

  Each now holds a local `val` or a `requireNotNull` that sits inside the existing null check. The logic is unchanged.
- **Compose runtime:** `enmath.compose` now adds `androidx.compose.runtime`. Without it, the Compose compiler fails on library modules that have no Compose dependency yet.
- **Fixture loading:** `:app` tests take the fixtures through `testImplementation(project(":core:testing"))`. They are still loaded from the classpath under `fixtures/legacy-v1`, so the characterization tests are unchanged. `.gitattributes` keeps `-text` on the new path.

## Test classes renamed from stage names to behaviour (no test removed)

Historical docs and the past-delivery scripts in `tools/` keep the old names.

| Old | New |
|---|---|
| `Grade9Phase10LearningUnitTest` | `Grade9NatureLessonLearningTest` |
| `Grade9Phase3RegressionTest` | `PracticeAutosaveAndResumeTest` |
| `Grade9Phase5RegressionTest` | `SourceDocumentFilterAndIsolationTest` |
| `Grade9Phase6RegressionTest` | `PracticeSkipAndMistakeTrackingTest` |
| `Grade9Phase7RegressionTest` | `StudyGoalPinningTest` |
| `Grade9Phase9JourneyTest` | `Grade9SubjectSelectionJourneyTest` |
| `Phase1ArchitectureFixesTest` | `ActiveStudentIdentityTest` |
| `S00UrgentFixesTest` | `JankProbeAndTitleRepairTest` |
| `StudentFirstFixBatchTest` | `AssignmentTabAndWeeklyGemsRulesTest` |
| `StudentPolishRegressionTest` | `MathInputAndStorageFailureTest` |
| `StudentPolishHostTest` | `BacStudyAndFailureStateHostTest` |
| `Grade9Phase3AccessibilityTest` | `MathInputAccessibilityTest` |
| `StudentHomeV2Test` | `StudentHomeResponsiveLayoutTest` |
| `W1UxCriticalUiTest` | `ProfileWalletAndHomeRewardsUiTest` |
| `FinalStudentRegressionTest` | `StudentAliasIsolationAndSearchTest` |
| `G9FourHourInspectionTest` | `Grade9NumberClassesAndAnswerPolicyTest` |
| `NaturePracticeFinalVerificationTest` | `NaturePracticePersistenceAndPresentationTest` |
| `StudentFinalRepairRegressionTest` | `IndependentGraphAndSolverHistoryTest` |
| `W1AuthBoundaryTest` | `DemoAuthBoundaryTest` |
| `W1CompletionIdentityTest` | `LocalProfileIdentityTest` |
| `W1IdentityIsolationTest` | `GuestAndAccountIsolationTest` |
| `W1ProductRecoveryTest` | `CorruptStorageRecoveryTest` |

The source-text checks were replaced: `StudentNavigationHostTest` covers history back, item routing and tab restoration, and `NaturePracticeHostRuntimeTest` covers the practice back stack. Both run on the real graph.

## Repository lifetime (composition root)

**Before E01:** one repository per Activity, held by a ViewModel.

**Now:** one per process, owned by `ENMathApplication.graph()`.

**Consequence:** `LocalDemoRepository` init runs once per process, not on every Activity relaunch. That init covers `resumeMigrations` and the corrupt-profile fallback.

**Covered by `AppGraphLifetimeTest`:**
- The graph is built once and reused.
- A failed build is never cached, so the recovery screen and the next attempt behave as before.

**Why the in-memory state stays correct:**
- Every write goes through this repository.
- `allowBackup=false`.
- No other process writes the stores.

