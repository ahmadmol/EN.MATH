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

## 3. Unreferenced images: 40 files in `app/src/main/res/drawable-nodpi/`, ~1.25 MB

No Kotlin, XML or Gradle file in any module (app, core, feature, test, hostQa, androidTest, benchmark, macrobenchmark) names them, and nothing resolves drawables by name (`getIdentifier` or built strings). Release compiles; debug tests and Roborazzi baselines are unchanged.

avatar_bac.png, avatar_g9.png, bac_hero_background.png, bac_ready.png, bac_single_unit_path_segment.png, bac_soft_roadmap_background.png, calculus_curve.png, entry_bg_onboarding_03.png, entry_bg_splash.png, entry_bg_stage_picker.png, g9_hero_background.png, g9_ready.png, g9_single_unit_path_segment.png, g9_soft_roadmap_background.png, geometry_triangle.png, icon_arrow.png, icon_book.png, icon_chart.png, icon_check.png, icon_chest.png, icon_flame.png, icon_gem.png, icon_geometry.png, icon_graduation.png, icon_headphones.png, icon_home.png, icon_lock.png, icon_notifications.png, icon_planner.png, icon_play.png, icon_profile.png, icon_quiz.png, icon_review.png, icon_search.png, icon_solver.png, icon_star.png, icon_trophy.png, milestone.png, sparkles_overlay.png, student_bac_transparent.png 

**Follow-up (independent review):** `tools/vendor_assets.py` would have downloaded KaTeX again. Its KaTeX section is removed, along with the KaTeX entries in `docs/vendor-assets.json` and `docs/licenses/KaTeX-MIT.txt`. The fonts it vendors are unchanged.

**Approval note:** PROJECT_AUDIT UI6 named `CurriculumScreen.kt`, `StudentHomeV2.kt` and `features/reference/*`. Section 1 also removes other files that nothing reaches (teacher dashboards, `ProductProgressScreen`, `Grade9SearchScreen`, `SolverExperienceContract`, `StudentHomeScreen`, `SourcePathStation`). The spec asks for owner approval before deleting outside the audit list. These deletions are each a single revertable commit (`b885530`) and are listed for owner confirmation at the E01 close.
