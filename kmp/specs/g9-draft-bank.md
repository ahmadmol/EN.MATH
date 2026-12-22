# Grade 9 draft question bank (test builds only)

## Goal
Let the owner, testers and teachers see and try the Grade 9 draft question bank from `main` inside the app, without any student seeing it.

## Source
`main:app/src/qaContent/assets/content/g9_original_draft_v1.json`: 10 units, 32 lessons, 192 questions (6 per lesson).
Status "DRAFT, NOT READY FOR STUDENT PUBLICATION": every question awaits teacher review; rights pending.
Imported by `tools/import_g9_draft.py` into `ex/.../DraftJson.kt` (generated). Re-run the script when the bank changes.

## Owner decision
2026-12-21: «أضفها كمسودة»: add the bank as a draft, visible in test builds only.

## Behaviour
- `EM.drafts` is true only in a debuggable build (`MainActivity`, `FLAG_DEBUGGABLE`). Release builds and desktop renders keep it false.
- Grade 9 unit screen (`unit`): a section «أسئلة مسودة · للمراجعة» lists the unit's draft lessons. Hidden when `EM.drafts` is false or the stage is BAC.
- `draft-lesson`: a draft banner, the lesson goal, and every question with its type, its model answer, its explanation, and a tag:
  «يُصحَّح آليًا», «يحتاج معلّمًا», «خيارات معطوبة», «ينقصه رسم».
- `draft-practice`: the lesson's auto-graded questions in the real player (no fix round). The result is a toast; nothing is counted.

## Grading
- Auto-graded (85): single choice (31), true/false as a two-option choice (32), short input with a plain numeric answer (22).
  A fraction answer to a «اختزل / مختزل» question also checks the reduced form.
- With a teacher (107): fill the blank, correct the mistake, worked problems, and short inputs whose answer is text, a pair, a set or an expression.
- Broken in the source (1): `G9-A-U05-L02-Q01`, its options are merged into one string. Shown, not played.

## Tests
`:ex:desktopTest --tests "*DraftsTest"`: the bank's counts, every curriculum unit has its draft lessons, only gradable questions play,
and for each of the 85 the right answer is graded right and a wrong one wrong. Renders: `:sec:learn:desktopTest --tests "*RenderDrafts"`.

## Known limits
- The section is hidden in a release build, but the bank's data is still compiled into it.
- The bank is Arabic only: English shows the Arabic text.
