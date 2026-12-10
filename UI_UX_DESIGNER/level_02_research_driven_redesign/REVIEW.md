# D02 round 1: independent review

**Reviewer:** one fresh agent that hadn't seen the work. It read the 36 hero renders, the extra renders and the prototype code, and checked claims in the live prototype.
**Score:** **66/100, FAIL** (the direction gate is 85). The round was not re-scored after the fixes; each fix was checked with a targeted render or a scripted run in the prototype (lean method).

## What it confirmed
- The three directions differ in **structure**, not only colour.
- The lesson loop is pedagogically serious: try first, misconception-coded distractors, a twin-based fix round.

## Findings and what happened to them
| # | Sev. | Finding | Status |
|---|---|---|---|
| 1 | Blocker | Hints were stripped to plain text in an RTL bubble, so maths read backwards ("3 = 6 ÷ 18") and 1³ became "13" | **Fixed.** A persistent hint card under the question shows HTML hints with LTR maths islands, plus "hints are free; an answer after a hint isn't first-try". The companion only changes face. |
| 2 | Blocker | Misleading feedback: a fraction "why" on every correct answer (Bac too); a companion line about the denominator on every wrong answer; "Correct:" on the try step even when wrong | **Fixed.** "Why" is per step (9 graded steps written). Companion reactions are mood-only, and "check the denominator" was removed. The try step opens with the fact, not a verdict. |
| 3 | Blocker | 200% text: path labels overlap | **Fixed.** At ≥130% text the path renders as a list with the same states, order and taps. This also covers "path as a list" from the D02 script. |
| 4 | Major | Sliders mirrored in RTL (minimum on the right) | **Fixed:** `dir=ltr` on every numeric slider. |
| 5 | Major | Bac data contradicted itself: the insight said Derivatives while the map marked Logarithm and Integration | **Fixed.** Priority = weight × what's missing, **only for units whose prerequisite is ≥ 60%**. Derivatives now tops both, and Log/Integration show "after derivatives". The readiness +3% and 38→41% stay illustrative. |
| 6 | Major | Incentives: fixing earned 4× more XP than first-try; the result always praised; the balance half-move counted as an error; no answer after a second miss on input steps | **Fixed.** XP = 10 + 10 per first-try + 5 per fix. The result line follows the score. The half-move is a neutral step. Every step type now reveals its answer and its "why" after the second miss. |
| 7 | Major | Station/game mismatch ("Derivative maze" opened a parabola game) | **Fixed.** In Bac the game is now the lesson's own x³ − 3x: the student shifts it through its max, inflection and min (0, 2), (1, 0), (2, −2). The G9 station is renamed "Balance game: equations", a grade-8 review. |
| 8 | Major | G9 calculator had no × ÷ ( ), and its tape showed `2^10` | **Fixed:** a G9 function row ( ) x² √ ÷ × and a stage-specific tape. |
| 9 | Major | Touch targets: C stars 36 px, balance units 24 px, order arrows 40×24 | **Fixed.** Hit areas extended to ≥ 48 px (stars, units); arrows are 44×48. Tappable chips are 48 px. |
| 10 | Major | Companion: the three "models" are one rig; doesn't adapt to the direction; can't be muted | **Partly fixed.** A presence setting (full / quiet, faces only / hidden) was added, and the default colour follows the direction. **Kept as a limit:** 2D/3D/live are three renderings of one rig, not three production pipelines. A real Rive or 3D test is a D03 task (see RECOMMENDATION). |
| 11 | Major | Render bugs: C next card over a label; path line through the current label; C result stars clipped; stale map capture | **Fixed.** The next card is more opaque with scroll room below; the current label has a backing; the stars are wrapped in a `<g>` (the CSS animation had overridden their SVG transform); everything was recaptured. |
| 12 | Major | Honesty: "I have an account" on welcome; "type it or scan it" in the solver | **Fixed.** Welcome now offers "Start", "Try as a guest" and a small link "Accounts and sync: coming later". The solver says "type it · scanning later". |
| 13 | Minor | Week strip vs "Thursday", streak with a gap; sign-table feedback numbers; categorize retry not marking chips; STIX spacing; English keypad labels; dead buttons; empty player space | **Fixed,** except the empty player space (deferred to the full-flow round). Dead buttons now say they come in the next round. |
| — | Major | A dark: `.tag` 1.3:1 and invisible icon tiles | **Fixed.** In dark, tags and icon tiles use a tint, not a fill. Token check: 100 pairs, 0 failing. |
| — | Major | C: glass on cards, chips, keys and formulas | **Fixed.** Glass is limited to the nav and the floating next card; everything with content is solid. |

## Not fixed in this round, by design (D02 script: full flows come after the stop-and-ask)
- **Item 4:** one lesson per stage; no geometry yet.
- **Item 5:** ladder rungs 7–8 (composite problem, full exam) and shape manipulation are not built.
- **Item 6:** two games only.
- **Item 7:** no keypad template tabs and no Eastern-Arabic digit toggle.
- **Item 9:** placement and pace are not adaptive yet.
- **Item 8:** no M3E shape-morph motion; the wordmark is plain.

These are the first tasks of the full-flow round, in the direction the owner picks.

---

# D02 round 2: independent review

**Reviewer:** one fresh agent that hadn't seen the work. It ran the three checks, drove the prototype in the browser, called the graders directly and read a sample of renders.
**Score:** **74/100** (round 1: 66). It confirmed full flows, sound games maths (G1, G3, G8 checked by hand), a mock-exam scheme that adds up, and the strategy rules held: no hints in tests, no hearts, gems never buy content, every lock offers a test-out, and the G9 streak has 2 shields.
**After the fixes:** each blocker and major was re-checked by a new in-app self-test that runs the real graders and flows (`checks/selftest.sh`: **42/42**), plus sympy (125/125), the games check (199/199) and contrast (224 pairs, 0 failing). The round was not re-scored.

## Findings and what happened to them
| # | Sev. | Finding | Status |
|---|---|---|---|
| 1 | Blocker | The keypad's minus (U+2212) cost a mark on a correct `3(x−1)(x+1)` in the composite | **Fixed.** Input is normalised before grading; self-test covers keypad-typed answers. |
| 2 | Blocker | Every right answer was option A (quiz, unit test, test-out, twins, review, exercises) | **Fixed.** Options are shuffled per attempt with a mixed generator; always picking one letter now scores ≤ 50% (self-test). |
| 3 | Major | `2/16` was accepted as "reduced" | **Fixed:** gcd = 1 is required. |
| 4–6 | Major | The amber "form" card was used for accepted answers, wrong reasons and an extraneous root; several diagnoses named the wrong misconception (input, plot, match, blanks, −3/−4) | **Fixed.** Accepted alternatives and tolerance snaps show as correct. A wrong reason (true/false) and x = −1 outside the domain are wrong. The step builder has its own headings for "no progress" and "show the steps". Each diagnosis is keyed to the actual value. |
| 7–8 | Major | The quiz result gave one fixed misconception for any wrong option; m5 and n1 labels were wrong | **Fixed.** Each distractor carries its own diagnosis; m5 is "divided the top only", n1 is "used one factor's sign (x + 3 > 0)". |
| 9–10 | Major | Twin m4 tested the opposite misconception; the fix round always said "fixed N" and changed nothing | **Fixed.** The twin asks about √5. Only right answers close a mistake; zero right shows "nothing closed this time", with no rosette. |
| 11–12 | Major | The plan put Integration before ln/exp, and Limits late; the banner said "one more session covers the rest", which was false | **Fixed.** Units can have several prerequisites (Integration needs 5 and 6), and any prerequisite with work left is scheduled first. The banner names the pace that really reaches 100% (6/week from 3, 4 or 5), checked by the self-test. |
| 13–14 | Major | The mock exam relied on teacher-marked reasoning (§6.3 forbids it); the IVT part showed the values it marks | **Fixed.** Justification is chosen or ordered and machine-marked; the student sets each sign of f in the IVT table. |
| 15 | Major | A submitted test could be reopened and resubmitted | **Fixed.** Submitting replaces the stack and freezes the attempt (the self-test caught a crash in the locked screen, also fixed). |
| 16 | Major | Calm mode still showed the clock in G1, G3 and G8 | **Fixed:** `[hidden]` now wins over `display:flex`. |
| 17–18 | Major | "You're close" at 0/8; mastery claims ignored the PROFICIENT precondition (§7) | **Fixed.** Below 60% it says "not yet"; only skills already proficient become mastered. |
| 19 | Major | Maths stayed at fixed px at 200% text | **Fixed** in exercises, keypad, composite, table and notebook (`calc(var(--fs)*…)`). |
| 20 | Major | The OS reduced-motion setting was ignored | **Fixed:** the motion setting starts from `prefers-reduced-motion`. |
| 21 | Major | A quiz station used the same ✓ as a completed one | **Fixed:** a new quiz icon. |
| 22 | Major | English question text in the Arabic notebook | **Fixed:** questions are Arabic words plus LTR maths islands (D-007). |
| 23 | Major | Some renders did not show what their names said; three files had garbage names; no companion renders | **Fixed.** `pre` is read as a string; the separators are fixed; the bad files were removed; everything was re-rendered, including 5 WebGL companion shots. |
| 24 | Major | `math_round2.py` claimed to check the screens but re-typed the values | **Fixed.** Its header now says it checks the maths only; the screens are checked by `selftest.sh` (real graders, plan, shuffles, flows, and all 50 screens in g9/bac × ar/en). |
| 39 | Minor | The contrast check skipped hard-coded colours | **Fixed.** 100 more pairs measured; 21 failed and were corrected (dark ink on amber and gold, darker flame, dark-theme form icon). |
| 25–36 | Minor | Touch targets, ✗ on wrong matches, geometry clamp, "Result" and "Flag" buttons, practice showing review dates, missions mismatch, gem earning and caps, energy refill, identity English text, commuted factors, a bare x = 3 in the step builder | **Fixed**, except some touch targets: keypad tabs and pace chips are 44 px now, but categorise chips, home hero chips, the placement "skip" chip and the exam-report summary are still 40–41 px. |

## Still open (listed for the owner, not blocking)
- Hint ladders stop at 1–3 levels and don't end in a worked step (§6.4.2).
- In the step builder, the feedback card can cover the step it judges.
- Equality chains split across two maths islands in one geometry feedback line.
- Test lengths are shortened in the prototype (8 items), and the 24-hour test-out limit is shown as text only.
- The shop "Buy" button is not wired.
- Round-2 screens were rendered in direction B only, apart from the A/B/C comparison set. The self-test opens all 50 screens in A, but that is not a visual check.

# Round 3 (2026-12-10): owner decisions D-023, D-017, D-019, then independent reviews

Reports kept as evidence: `REVIEW_R3_round1.md` (74/100, 9 majors), `REVIEW_R3_round2.md` (76/100, 7 majors). The 90/100 target was not reached. On 2026-12-10 the owner stopped the review-and-fix loop: no third review round was run, so there is no independent score for the code after the round-2 fixes.

## Round-2 findings fixed after review 2 (not independently re-reviewed)
- Test-out: leaving and coming back resumes the same attempt with its answers; it no longer starts a new one.
- Mock exam: coming back shows "Continue (time left)" with the same clock and answers; restarting needs an explicit confirmation. A clearly labelled untimed practice mode exists (WCAG 2.2.1).
- Escape in a dialog closes only the dialog (sheets are removed even when their close animation is cancelled).
- Focus moves to the new screen's title on navigation, and Back restores it (with one gap, below).
- FIX station count = open mistakes; the fix round covers all of them; FIX only at 5 or more.
- Marking: any factored form equal to f′ gets 2/2; ticking a false reason costs the continuity mark; the f′(2) "2" diagnosis is correct (12 − 10); Ex5b diagnosis direction is correct (3 × 2 over 5 × 4 = 3/10).
- Options in the mock exam and the G9 challenge carry justifications, so the longest option no longer gives the answer away.
- Bac order step accepts every valid order (derivative and sign before the limits).
- Smaller fixes: energy screen offers content for the student's stage; notebook Arabic day grammar; exam report uses the app's date; "soon" toast reworded; G4 rings show state by shape, not colour alone; today rosette labelled; mock option borders; DESIGN_SYSTEM_DRAFT and DECISION_SHEET wording.

## Check results at the commit (actual runs)
- In-app self-test: 64/64. Maths: `math_round2.py` 166/166, `math_games.py` 199/199. Contrast: 224/224.
- Accessibility audit (default, 9 rules): 8/9. One focus hit, listed below. The full 16-setting audit was not re-run after the last fixes.
- Renders: `screens/round3/` (39 shots, `MANIFEST.csv`). Physical-device checks stay pending until the owner authorises them.

## Remaining critical blockers
None known in mathematical correctness, data integrity, crashes or core flows. This is our own assessment; no independent review confirmed it.

## Deferred backlog (by priority)
1. Back from the lesson does not return focus to the home "Next" button (a11y audit, focus rule).
2. Re-run the full accessibility audit (`checks/a11y.sh full=1`) after the round-3 fixes.
3. Audit blind spots: text drawn inside SVG, non-text contrast (WCAG 1.4.11), screen-reader wording, directions A and C.
4. Device-only checks: performance, memory, APK size and offline behaviour (D-017 Rive PoC); touch targets and readability on a real phone.
5. Usability tests with 3–5 students per stage (D-019): plan only; needs parental consent; no results exist.
6. Teacher review of all mathematical content: none has taken place.
7. Polish left from review 2: wording and visual nits listed in `REVIEW_R3_round2.md` that are not in the list above.
