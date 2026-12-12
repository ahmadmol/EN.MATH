# جلسة إنجاز — Focus Session (1.1.1 / 8)

## What shipped

A local, offline focus timer for the current student file:

1. **Setup** — goal (default: مراجعة الكسور المختزلة), 15/25/45 min, optional 5 min break  
2. **Timer** — quiet countdown, pause/resume, companion pose, no gems UI  
3. **Summary** — actual minutes, timed vs early, self-report outcome (not mastery)

## Entry points (no sixth tab)

| Surface | Entry |
| --- | --- |
| Home | «ابدأ جلسة إنجاز» |
| Tools | «مؤقت التركيز» |
| Path lesson sheet | «ذاكر هذا الدرس» |
| Progress | Focus time summary card |
| Plan | Optional focus timer link |

## Hard rules preserved

No gems, streaks, mastery, path auto-complete, practice mutation, energy changes, Firebase, or Release draft bank from focus time or self-report.

## Evidence

- Unit tests: `FocusSessionTest` (9) — PASS  
- QA: [QA_REPORT.md](QA_REPORT.md)  
- Files: [CHANGED_FILES.md](CHANGED_FILES.md)  
- Compose preview matrix: `FocusSessionPreviews.kt` (screenshots/video on emulator still pending)

## Companion constraint

Existing pose drawables + short Compose motion only. No separate focus pose pack yet.
