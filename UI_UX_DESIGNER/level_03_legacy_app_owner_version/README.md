# Legacy app: the owner's version of 9 files (8 conflicting + 1 dependent)

When `program/d02-level2` (commit 51391e1) was merged into `main` on 2026-12-17, these 8 files in the
legacy `app/` conflicted with `main`'s later restructuring (StudentStores, gems, game entry points).
A 9th file, InteractiveLimitsScreen.kt, merged without a text conflict but depends on the
branch's LessonPresentation.kt. Taking the branch's version broke the legacy build (compile errors), so, by the owner's decision,
`main` keeps its own version and the branch's version is preserved here, nothing lost:

- `legacy_app_owner_version_vs_bf978b5.patch`: the branch's changes, against their base bf978b5 (`git apply` on bf978b5).
- `legacy_app_owner_version_vs_main.patch`: the difference from `main`'s version to the branch's version.
- The full files are also in history: `git show 51391e1:<path>` (51391e1 is the merge's second parent).

Files:
- `app/src/main/java/com/ahmadmol/enmath/core/design/Components.kt`
- `app/src/main/java/com/ahmadmol/enmath/core/design/Theme.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/courses/interactive/LessonPresentation.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/practice/PracticeScreens.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/student/AlgebraRaceGame.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/student/FractionShipGame.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/student/ModernJourneyHome.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/student/ModernStudentScreens.kt`
- `app/src/main/java/com/ahmadmol/enmath/features/courses/interactive/InteractiveLimitsScreen.kt`
