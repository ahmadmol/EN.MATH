# E01 — Safe deletions

**Method:** a file is dead only if none of its top-level declarations is referenced from any other main source, test source (`test`, `hostQa`, `androidTest`, `uiFixtures`, `qaProbe`), the manifest, XML, Gradle or ProGuard files. The check repeats until nothing changes. Every deletion is its own commit. After each one: both variants compile, debug tests pass, and the Roborazzi baselines are unchanged.

Kept on purpose:
- `EntryPreviews.kt`: Android Studio `@Preview`s.
- The empty `feature/*` placeholders: the E01 module skeleton.

## 1. Unreachable screens and helpers: 14 files, 2,567 lines

| File (`app/src/main/java/com/ahmadmol/enmath/`) | Lines |
|---|---:|
| `features/progress/ProductProgressScreen.kt` | 587 |
| `features/reference/ReferenceSolver.kt` | 400 |
| `features/student/StudentHomeBeforeApproved.kt` | 323 |
| `features/teacher/TeacherReferenceDashboard.kt` | 323 |
| `features/reference/ReferenceGraph.kt` | 228 |
| `features/reference/ReferenceProfile.kt` | 212 |
| `features/teacher/TeacherWorkspace.kt` | 160 |
| `features/home/StudentHomeScreen.kt` | 103 |
| `features/teacher/TeacherDashboard.kt` | 74 |
| `features/reference/SessionExit.kt` | 45 |
| `features/search/Grade9SearchScreen.kt` | 33 |
| `features/student/SourcePathStation.kt` | 32 |
| `features/reference/DemoRoleSwitch.kt` | 28 |
| `features/solver/SolverExperienceContract.kt` | 12 |

**Not covered here:** dead functions inside live files. The S00 estimate (B-11) of about 6.8k lines counts them too. Removing them means editing live files, so that goes with E02's refactor of each file. This commit removes only whole files with nothing pointing at them.

## 2. Unused KaTeX bundle: `app/src/main/assets/katex/`, 22 files, ~600 KB

`katex.min.js`, `katex.min.css` and 20 fonts. No Kotlin, XML, HTML, JS, Gradle or ProGuard file outside the folder names it; math renders natively in Compose. Debug tests and Roborazzi baselines are unchanged.
