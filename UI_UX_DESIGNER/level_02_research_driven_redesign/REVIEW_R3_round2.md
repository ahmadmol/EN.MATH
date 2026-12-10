# D02 round 3 · independent review 2 of 3

A fresh full review by an independent agent, run on commit 090e6cc on 2026-12-10. It used the same prompt as review 1 and had no access to earlier reviews or commit messages. The reviewer's report is kept here as evidence, with its content unchanged.

**Total: 76/100. 0 BLOCKER, 7 MAJOR, 19 MINOR.**

The reviewer edited no files and changed no git state; only `checks/A11Y.txt` was rewritten, by a11y.sh. It used no phone or emulator and did not read REVIEW*.md or commit messages.

**Checks run:**
- math_round2.py: 161 pass, 0 fail.
- math_games.py: 199 pass.
- contrast.py: 224 pairs, 0 below minimum.
- selftest.sh: 57/57.
- a11y.sh: 9/9 rules, 0 hits across 183 states × 16 settings.

**Also done:** browser checks through JS, about 40 headless renders to scratch, and a manual maths check of the quiz banks, the lesson loop, the twins, the mock exam (all 5 exercises), the composite problem and G4.

## MAJOR

1. **A test-out can be retaken within 24 h in the same session, and the first attempt's answers are lost.** (`prototypes/app/js/screens-assess.js:68`)
   - **What happens:** the guard `toLeft()>0 && !(S.mode==='testout' && !S.done)` lets an unfinished test-out back in. Re-entering with `fresh` then calls `fresh()`, which wipes the answers and sets att=2. Confirmed in the browser.
   - **Why it matters:** this breaks the §8 rule of one attempt per 24 h, and the student loses work.
   - **Fix:** on re-entry while `S.mode==='testout' && !S.done`, always resume and never call `fresh()`. Only `fresh()` after the lock has expired. Add a selftest case for leave-and-return inside one session.

2. **Re-entering the mock exam restarts it.** (`screens-assess.js:259` `startMock`, called from `:287`)
   - **What happens:** coming back from home shows the intro, and "Start" calls `startMock()`. That resets `start` (timer back to 3:00:00) and clears `ans` and `flag`. Confirmed in the browser.
   - **Why it matters:** this contradicts the exit sheet ("the timer keeps running, come back from the Exam screen") and DECISION_SHEET.md:19 ("the timer is saved and continues after you leave"). The timer can also be gamed.
   - **Fix:** when `S.mock && !S.mock.done`, the intro shows "Continue (time left hh:mm:ss)" and goes straight to `st:'run'`. `startMock` only runs when there is no live attempt or after an explicit "Abandon and restart" confirmation.

3. **Wrong diagnosis shown to a Bac student.** (`screens-assess.js:30`)
   - **What happens:** for f = x³ − 5x and f′(2) = 7, the wrong option "2" is diagnosed "Check (x³)′ = 3x²". But 2 = 12 − 10: the student differentiated x³ correctly and kept −5x underived.
   - **Why it matters:** the remediation points at the wrong rule. (Options 12 and −2 are diagnosed correctly.)
   - **Fix:** change md[1] to "You didn't differentiate −5x: (5x)′ = 5", in both languages.

4. **Navigation never moves focus or announces the new screen.** (`prototypes/app/js/core.js`, screen draw and router)
   - **What happens:** after EM.go, replace or back, focus stays on the departed screen's button, which is now detached or hidden. Confirmed in the browser.
   - **Why it matters:** keyboard and screen-reader users lose their place on every core flow (WCAG 2.4.3 focus order, 4.1.3 status messages). The a11y audit does not test for this, so its 0 hits do not cover it.
   - **Fix:** after each screen mounts, focus its `h1` or title (`tabindex=-1`) and set `document.title`, or use a polite live region. On back, restore focus to the control that opened the screen. Add an audit rule for this.

5. **The mistake count on the path disagrees with the notebook and the fix round.** (`prototypes/app/js/data2.js:169`)
   - **What happens:** `st.count = D.mistakes.g9.length` counts fixed mistakes too. The G9 path and home show "Fix: 6 mistakes", the notebook has 5 open, and the fix round asks 4. The code comment says it counts open ones.
   - **Why it matters:** the core loop shows three different numbers for the same thing.
   - **Fix:** count `D.mistakes.g9.filter(m => !m.fixed)`. If the round is capped at 4, label the card "Fix 4 of 5".

6. **Escape inside a sheet closes it and also leaves the screen.** (`prototypes/app/js/ui.js` sheet keydown; `prototypes/app/js/boot.js` global Escape → `EM.back()`)
   - **What happens:** the sheet calls preventDefault but not stopPropagation. Confirmed: Escape on a station sheet in path-states returns to home.
   - **Why it matters:** on the mock exam's exit-confirmation sheet, Escape leaves the exam without the confirmation. Combined with finding 2, that wipes the exam. This is an unexpected change of context (WCAG 3.2) and contradicts DECISION_SHEET.md:16 ("sheets are real dialogs … Esc").
   - **Fix:** call `e.stopPropagation()` in the sheet handler, and make boot.js ignore Escape when `e.defaultPrevented` is set or a `[role=dialog]` is open.

7. **The decision sheet claims things the prototype does not do.** (`DECISION_SHEET.md:16`, `:18`, `:19`)
   - **What it claims:** a 24 h test-out lock "counted from the start of the attempt" (broken by finding 1); a mock timer that is "saved and continues after leaving" (broken by finding 2); Esc behaving as a proper dialog (broken by finding 6); and an audit that "covers all screens" (it misses route focus, Escape, drag-only interactions, SVG text contrast and non-text contrast).
   - **Why it matters:** under the rubric, a doc claim the prototype does not back is MAJOR.
   - **Fix:** fix findings 1, 2 and 6, or reword the claims. List the audit's blind spots in the same row.

## MINOR

8. **The B floating Next card always opens `lesson` and ignores `st.go`.** (`prototypes/app/js/screens-home.js`, `nextCardC()`; also `:115` and `:146`) When the current station has `go: ex …` (g9-geo g2), the wrong screen opens. Fix: route through the same `target(st)` used by the path sheet.
9. **Bac b7 is a FIX station with only 2 mistakes.** (data2.js, Bac b7) §5.1 says FIX appears at 5 or more. Fix: show it only at 5 or more, or justify the lower threshold for Bac in the doc.
10. **The G9 pace screen hard-codes "remaining stations (12)".** (`prototypes/app/js/screens-path2.js`, pace) The data has 15. Fix: compute it from the path.
11. **The Bac today screen contradicts itself.** (`screens-path2.js:118` and `:126`; `prototypes/app/js/data.js:9`)
    - "Session: table of variations" is shown done (struck through) while that station's progress is 0.
    - The rhythm reads "3/5", but all seven day circles are empty, because the Bac profile has no `week` array.
    - Fix: derive both from the same state and add `week` to the Bac fixture.
12. **The gem reward differs between screens.** The shop says a daily mission gives +5 gems; today shows +10 per mission. Fix: use one constant (§10).
13. **The energy screen offers the "Divisor challenge · elite" (G9 content) to Bac.** Fix: filter by stage.
14. **The composite problem's factored-form check misses equivalent forms.** It rejects (3x+3)(x−1) and (x+1)(3x−3) while accepting (x−1)(3x+3). Part d also awards the mark when the wrong reason "differentiable only" is ticked alongside the right one. Fix: normalise by expanding before comparing, and give no mark when a false reason is selected.
15. **The mock exam and G9 challenge give away the answer.** In every part, the full-mark option is the only one that carries a justification. A student can pick the longest option without doing the maths. Fix: give the distractors plausible but flawed justifications.
16. **The Bac lesson "order the study steps" step accepts only one order.** (`prototypes/app/js/screens-player.js`) Swapping limits and the derivative is also valid. Fix: accept any order that respects domain first and sign before table.
17. **Notebook Arabic grammar is wrong.** (`prototypes/app/js/screens-review.js`) It shows "قبل 1 يوم" and "قبل 2 أيام". Fix: use "قبل يوم" and "قبل يومين", and dual/plural rules for 3–10.
18. **exam-report prints the real `new Date()`** instead of the fixture date D.today, which is inconsistent with the rest of the prototype. Fix: use D.today.
19. **The "data-soon" toast is stale.** (`prototypes/app/js/ui.js`) It says "comes in the next round, after the direction is chosen", but the direction was chosen on 2026-12-10. It still fires on the Me settings gear (screens-home.js:197) and milestone Share (screens-path2.js:279). Fix: build these, or reword to "not in the prototype".
20. **G4 ring state is shown by colour alone.** (`prototypes/app/js/screens-games.js`, `draw()`) Red, amber and green mean target, near and hit. Untouched targets are drawn in `--red`, which reads as "wrong" (WCAG 1.4.1). Fix: use a neutral stroke for targets, and a fill or tick for hits.
21. **The a11y audit has blind spots that are not documented.** (`prototypes/app/js/a11y.js`) It does not check:
    - focus on route change and focus order;
    - Escape handling;
    - live announcements;
    - drag-only paths;
    - contrast of SVG text;
    - non-text contrast (1.4.11) of station and ring shapes;
    - a 2.2.1 accommodation for the mock exam timer;
    - B only, not A or C.

    Fix: add rules for these, or list them as known gaps.
22. **There is no 2.2.1 accommodation for the 3 h mock timer** (extend, or untimed practice mode). Fix: add an "untimed practice" toggle, clearly marked as not exam-like.
23. **DESIGN_SYSTEM_DRAFT.md is stale.**
    - Line 3 says it "becomes binding only after the owner decides D-023"; D-023 has been decided.
    - §3 names the companions "Zain, Lina, Nuqta" while the prototype and decision sheet use Lama and Waseem.
    - Fix: update both.
24. **DECISION_SHEET.md:7 overstates the night sky.** It says the night sky appears in the Bac "in both themes". In light theme it is only a band on home; line 15 says this correctly. Fix: align line 7 with line 15.
25. **Mock exam option rows show stray vertical rules at both edges.** (render `mock-exam?st=run&q=2&stage=bac&theme=dark`) They read as broken borders. Fix: clean up the option border styling.
26. **The B today card's `rosette(5,12,74)` has no clear meaning or label.** A reward mark that does not map to visible progress weakens the D-023 claim that "the decoration means something". Fix: label it, or tie it to section stations.
27. **Mock Ex5 part b has a reversed diagnosis in its data** (lines option). It is not displayed today, but it will be once diagnoses are surfaced. Fix: correct it now.

## Scores

| Criterion | Max | Score | Main reasons |
|---|---|---|---|
| Maths and pedagogy | 25 | 20 | All automated maths passes, and the mock, composite, lesson, twins and G4 check by hand. Lost marks for the wrong diagnosis (3), the justification cue (15), equivalent-form gaps (14) and the rigid order step (16). |
| Flows complete and working | 15 | 11 | Every core flow completes. Lost marks for the test-out restart (1), the mock reset (2), the Next card ignoring `st.go` (8) and stale "soon" toasts (19). |
| Strategy rules §4–§10 | 15 | 12 | Assessment lengths, gems, energy, streak and rhythm are mostly right. Lost marks for the breakable 24 h rule, FIX at 2 (9), the gem inconsistency (12) and G9 content in Bac energy (13). |
| Accessibility | 15 | 10 | Solid floor: 48/56 targets, focus ring, contrast 224/224, reduced motion, LTR maths, slider alternative to drag. Lost marks for no focus management on navigation (4), Escape double action (6), colour-only states (20), no timer accommodation (22) and audit blind spots (21). |
| Visual quality and D-023 identity | 15 | 12 | B is coherent across stages and themes; the floating Next card and Bac night sky are in. Lost marks for the light-theme night sky being only a home band, the mock option borders (25), the unclear rosette (26) and the rhythm display (11). |
| Assessments and hint ladder | 10 | 7 | The 4-rung ladder meets §6.4 in all 16 types and the lesson loop. After a full solution the item is not counted and a twin is queued. Lengths are within §8. Lost marks for the integrity bugs (1, 2) and the misdiagnosis (3). |
| Honesty of documentation | 5 | 4 | No fabrication: STUDENT_SESSIONS.md has no sessions; Rive and device work are marked pending; WebGL timings are labelled as SwiftShader. Lost a mark for claims the code does not back (7) and stale drafts (23, 24). |
| **Total** | **100** | **76** | |

**Verdict:** D02 is a broad, maths-correct, honestly documented prototype. Direction B and the decided C elements (floating Next card, Bac night sky) are applied consistently. The hint ladder and assessment lengths now meet the strategy. Nothing reaches BLOCKER. The remaining weaknesses are about integrity and state rather than surface:
- a test-out can be retaken inside its 24 h lock;
- a mock exam silently restarts and loses its answers;
- one wrong-answer diagnosis teaches the wrong fix;
- navigation does not manage focus;
- Escape in a dialog also leaves the screen;
- the path's mistake count disagrees with the notebook.

Three of these contradict claims in DECISION_SHEET.md. They are small, local fixes; after them and a selftest case for each, the prototype is a sound base for D03 and for the D-019 sessions. Task T6 of the session plan (leave the mock exam and come back) would hit finding 2, so fix that before any session is run.
