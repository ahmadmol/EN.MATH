# Changed / added files — Focus Session

## Added

- `app/src/main/java/com/ahmadmol/enmath/core/data/FocusSessionModels.kt`
- `app/src/main/java/com/ahmadmol/enmath/core/data/FocusSessionRepository.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/focus/FocusSessionViewModel.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/focus/FocusSessionScreens.kt`
- `app/src/test/java/com/ahmadmol/enmath/FocusSessionTest.kt`
- `app/src/androidTest/java/com/ahmadmol/enmath/FocusSessionUiTest.kt`
- `app/src/screenshotTest/kotlin/com/ahmadmol/enmath/FocusSessionPreviews.kt`
- `docs/FOCUS_SESSION_1_1_1/QA_REPORT.md`
- `docs/FOCUS_SESSION_1_1_1/CHANGED_FILES.md`
- `docs/FOCUS_SESSION_1_1_1/PERFORMANCE.md`
- `docs/FOCUS_SESSION_1_1_1/README.md`

## Modified

- `app/src/main/java/com/ahmadmol/enmath/core/data/LocalDemoRepository.kt` — wires `focusSessions`
- `app/src/main/java/com/ahmadmol/enmath/core/navigation/Routes.kt` — `Focus` / `FocusLesson`, tab mapping, focus list
- `app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt` — composable destinations
- `app/src/main/java/com/ahmadmol/enmath/core/navigation/ENMathApp.kt` — titles; suppress gem snackbar on focus
- `app/src/main/java/com/ahmadmol/enmath/features/student/ModernStudentScreens.kt` — Tools + Progress entries
- `app/src/main/java/com/ahmadmol/enmath/features/student/ModernJourneyHome.kt` — Home CTA + path “ذاكر هذا الدرس”
- `app/src/main/java/com/ahmadmol/enmath/features/planner/PlannerScreen.kt` — optional focus link
- `app/src/test/java/com/ahmadmol/enmath/StudentLearningCycleTest.kt` — no sixth tab assertion for Focus

## Storage key

`enmath_focus_v1_{studentUuid}` — additive local document only.
