# Progress persistence (second data slice)

## Goal
What the student does is recorded on the device, and Home, Curriculum, Me, the mistakes notebook and the summaries show their own numbers, not the demo student's. Everything is still there after closing the app.

## User stories
- As a student, I finish a station and see my XP, level, streak, minutes and path move, today and after reopening the app.
- As a student, a question I got wrong goes into my notebook with the answer I gave, and leaves the open list once I solve it in the fix round.
- As a tester, I can try this on the Grade 9 draft questions in a test build.

## Rules and where they come from
Every number is computed from the log of finished activities (`Session` with its `Try` list). Purchases are sessions too (`buy`, negative gems). Nothing else is stored, so a rule can change without a migration. Choices that are not progress (study days, energy, the character's look, the path theme) are in `EM.st.prefs`, a key/value table.

| Number | Rule | Source |
|---|---|---|
| XP | station 10 + 5 per first-try answer; fix 20 per mistake fixed; quiz 3 per right answer; unit test 50 when passed; smart review 5 per right answer; error hunter 4 + 2 | EDU §10.1, and what each result screen of the site shows |
| Gems | station 10 (practice 5), unit test 15, game and error hunter 5; at most 40 a day and 120 a week, per stage | the site's screens (gems page: 40 / 120) |
| Level | step n → n+1 costs 90 + 30n XP, that is 15(n−1)(n+6) XP in total to reach level n | **provisional**: no document sets it. Chosen so both demo students keep their level (1240 → 7, 3980 → 14) |
| Study day | at least one finished station, quiz, test, review or fix round | EDU §10.1 |
| Streak (G9) | study days in a row, ending today or yesterday | EDU §10.1 |
| Rhythm (BAC) | study days this week (Saturday first) of 5 | the site |
| Lesson mastery | *attempted*: any try. *familiar*: the last 6 independent tries are ≥ 70% right. *proficient*: ≥ 85%, with first-try rights on two different days. An independent try has no hint | EDU §7 |
| Unit progress | share of its lessons at *proficient* or above | EDU §7 |
| BAC readiness | unit progress weighted by exam weight | EDU §7 (weights D-011 are estimates) |
| Path | finished stations are complete, the first unfinished one is current, the next is open, the rest are locked. A fix station with no open mistakes is passed over | the site's lock text, "opens when you finish the station before it" |
| Mistakes | a question that ended wrong, or with the full solution shown; fixed when solved as a twin or in the fix round | EDU §4 |

| Resume | a station closed before its end opens again at the first question not answered; its mistakes still come back as twins, and its XP is not counted twice. Closing on the last answer finishes it | the site's exit dialog, "you go on from the same question" |
| Due reviews | a lesson returns 1, 3, 7, then 21 days after its last review; right (≥ 70% that day) moves to the next gap, a miss starts over, practice before the date changes nothing. One review = one question for up to 3 due lessons. After 21 days: 42, **provisional** (the site says "longer gaps") | the site's «How review works» |
| Shield | bought in the shop, at most 3; covers one missed day of the streak by itself | the site's streak page |
| Energy | 5 at most; a finished game spends one, one returns every 30 minutes, a review on time fills one | the site's energy sheet |
| Achievements | counted from the log; no gems are given for them (no document sets an amount the log can check) | the site's list |
| Week plan | behind: what was done. Today: what was done, the current station, due reviews, open mistakes. Ahead: one station on each study day | **provisional**: the site shows a sample only |
| BAC phases | the last 25 days are mock exams, the 56 before them consolidation, the syllabus until then | the site's sample dates, counted back from the student's exam date |
| BAC priorities | the units with the most exam weight × what is left of them | **provisional** |
| Mock exam | the mark and each part's result are logged; its answers count neither for mastery nor as mistakes | the site: marks are estimates |

A new student starts from zero. The gem balance already saved in the profile is kept.

## Acceptance criteria
- [x] Finish a station → Home and Me show the new XP, streak, minutes and path; the same after killing and reopening the app.
- [x] A wrong answer appears in the notebook with the student's answer and the right one; the fix round plays those questions and marks them fixed.
- [x] A device with the previous database (profile + settings only) keeps its profile after the update.
- [x] Desktop renders are unchanged: no store, so the demo data stays.
- [x] Reading and writing never run on the main thread.
- [x] The two stages have separate progress.
- [x] With no mistakes, the notebook and the fix round show their empty states.
- [x] Leaving a station keeps the answered questions but does not complete it.
- [x] Tests: rules, store round trip, migrations from versions 1 and 2.
- [x] A station closed half way goes on from the same question.
- [x] Achievements, due reviews, the plan, the guardian report, exam history, game best scores, energy and purchases come from the log.
- [x] «Delete all data» deletes the profile and the log once the word is typed, and opens the onboarding.

Checked on the desktop on 2026-12-22: tests, `RenderLive`, and the 402 renders of the screen modules and `RenderAll`, identical to the ones of the commit before (9061c11).

On the phone (Redmi Note 13, the same day): the updates over the version 1 and version 2 databases kept everything, and a station, a fix round and a draft practice survived closing the app and reinstalling over it. NOT RUN on the phone yet: resuming a station, quiz and unit test, games, smart review, plan, report, purchases, mock exam, delete all data.

## API / Data
- Storage: tables `session` and `attempt` in `L3Db`, schema version 3 (`1.sqm`, `2.sqm`: `session.item`, `session.score`, table `pref`).
- `:core`: `Session`, `Try`, `Progress` (pure rules), `liveData` (the demo tree with the student's numbers put in). `D[...]` returns the live tree once `EM.startProgress(...)` was called, so screens keep reading `D` and `EM.me()`.
- `EM.finish(kind, ...)` records an activity and returns it, or null without a store. The host writes the queue off the main thread.
- Draft questions (`kind = "draft"`) count in test builds only: they are ignored when `EM.drafts` is off, so a release build never shows them.

- Saved wrong answers hold no text (`opt:<index>`, `tex:<maths>`, `ex/Answers.kt`), so the notebook follows the app's language.

## Out of scope: still demo data
- *Mastered*: it needs a real unit test. Until then lessons stop at *proficient*, so «First mastery» and «Unit mastered» cannot be earned.
- The lessons' own content: every station still plays the site's sample questions, and a mistake or a review returns as the same question, because there are no written variants yet.
- Backup export and import: the screens are there, but no file is written or read.
- The daily reminder: the time is saved, but no notification is scheduled.
