# Content database, question templates and stations

Requirements CONT-3 to CONT-5 and PATH-4 to PATH-6 of `product-requirements.md`.

## Goal
Each station asks about its own lesson, from easy to hard, with new numbers every time, and no unread question reaches the public.

## Templates (`:ex`, `Bank.kt`, `BankG9.kt`, `BankBac.kt`)
- 77 templates: 37 for Grade 9 (numbers, GCD, fractions, roots) and 40 for the Baccalaureate (limits at infinity, limits at a number, operations, continuity), about 10 per lesson over 3 levels and at least 3 question types, one of them hands-on.
- A template draws its numbers from a seed and states facts about them; the maths engine confirms each fact, or the draw is thrown away.
- The key `t:<template>:<seed>` always gives the same question, so the log, the fix round, the reviews and an open test find it again. A mistake comes back with other numbers.
- The questions are original. None is copied from the schoolbook.

## Order of difficulty
A station starts at level 1. Three right in a row raise the level by one; two wrong in a row lower it by one. An answer that was right later, or with help, resets the count. (Provisional numbers, from PATH-5.)

## Database (`:data`, `Content.sq`)
- `content.db` is separate from the student's data and read-only for the app: `course`, `unit`, `lesson`, `station`, `item`, `item_step`, `item_hint`, `item_mistake`, `assessment`.
- It is filled from the bundled content (`catalogue()` in `ContentSeed.kt`) after every install or update. If that fails, the content comes from memory.
- `course.subject` is there so that a second subject is a new row.

## Review before release (CONT-5)
- `ContentReview.kt` has one line per template: `id|status|reviewer|date`. Only a teacher's approval changes a line.
- Test builds show drafts. A release build shows approved lines only, and **`checkContentApproved` stops the release build while any line is a draft.** Today all 77 are drafts, so a release build fails on purpose.
- The older Grade 9 draft bank (192 questions, `g9-draft-bank.md`) stays in test builds only.

## Tests
`BankTest` (`:ex`), `ContentStoreTest` (`:data`), `StationsTest` (`:sec:player`), `OpenTest` (`:sec:assess`).

## Open
- Only Grade 9 unit 1 and 4 of the 8 lessons of Baccalaureate unit 2 have templates. Other stations keep the site's sample questions (PATH-6 is partial).
- A teacher for each grade, and a source for the Baccalaureate exercises (owner decisions 3 and 7).
