# D02 round 3 · independent review, pass 1 of up to 3

- **Date:** 2026-12-10
- **Reviewer:** a fresh agent with no access to earlier reviews (REVIEW.md was off limits) or to the author's notes. It got the material, the owner's decisions and the rubric.
- **Commit reviewed:** 69c4274.
- **Method:** desktop renders and the browser pane only. No phone, emulator or adb.
- **Score:** **74/100.** BLOCKER 0, MAJOR 9, MINOR 22.
- **Text:** the reviewer's report as delivered, unedited apart from this header.

---

What I ran: math_round2.py 136/0, math_games.py 199/199, contrast.py 224 pairs 0 below minimum, selftest.sh 50/50, a11y.sh 9/9 with 0 hits across 171 screen states × 16 settings (overwrote checks/A11Y.txt as permitted). Manual: browser pane measurements with phone zoom at 1, shot.sh renders at 393×852 @2x. The green numbers are real, but the scripts do not cover several of the problems below (see M8).

## Findings

### BLOCKER
None. All maths shown to students checks out. Every core flow can be completed by touch. No hard owner rule is broken: no Rive in the prototype, WebGL labelled as a reference, no sessions claimed, D-007 notation respected.

### MAJOR

**M1. The real station loop (#lesson) does not use the 4-rung hint ladder.** `screens-player.js:251-253` uses its own `x.hints || s.hints` list. Hints per step: G9 choice 2, fade 3, input 3; Bac fade 2, input 2, choice 1; categorize, order, signtable and graph none. There is no full-solution rung and nothing marks an item "not counted" after a full solution (§6.4). A twin is queued only after a second wrong answer, never because hints were used. This is the flow students actually use, and the owner asked for the incomplete hint progression to be resolved. DECISION_SHEET says "4 rungs for all sixteen types", which is true only of the #ex engine (`screens-ex2.js:435-446`), and selftest checks only #ex. Fix: route #lesson hints through the same LAD/RUNGS as #ex (nudge, strategy, worked step, full solution), add hints for the four types that have none, mark not counted after rung 4 and queue a twin, extend selftest to LESSONS.

**M2. Three lesson step types cannot be done by keyboard or screen reader.** Categorize chips are `span.chip.dz` and bins `div.bin` (`screens-player.js:112-113`): click handlers, no role, no tabindex. Sign-table `td.sc` cells (`:118`) have no role or tabindex and measure 31×50 px. The Bac graph step (`:192-204`) is a pointer-only SVG drag with no role, no label and no alternative. This fails WCAG 2.1.1, 4.1.2, 2.5.7 and 2.5.8 on core learning screens; the #ex versions of these types are buttons (`screens-ex2.js:179`), so the two engines disagree. Fix: reuse the #ex button-based controls; give the graph step +/− buttons or a slider; make sign cells at least 48 px wide.

**M3. Skills-map nodes do not work from the keyboard.** `g.sm-n` in skills-map (`screens-path2.js` ~149) has role=button and tabindex=0, but the shim in `ui.js:91` calls `el.click()`, which SVG elements do not have. Enter throws "Uncaught TypeError: el.click is not a function" and nothing opens (WCAG 2.1.1). Fix: fall back to `el.dispatchEvent(new MouseEvent('click', {bubbles: true}))`.

**M4. The G9 challenge station sends a G9 student into Bac calculus, and several screens change the app's stage.** `screens-path2.js:24` maps CHALLENGE to 'composite' for both stages, so G9 station a7 "Divisors challenge" resumes into the Bac f = x³ − 3x + 1 problem. composite, mock-exam and exam-report set `EM.state.stage = 'bac'` (`screens-assess.js:156, 214, 235`), as do skills-map and bac-plan (`screens-path2.js:148, 197`), and the `ex` render forces `EM.state.stage = T.stage`. Reproduced: from the G9 home open `#ex?type=tf` and go back: you land on the Bac home ("الاشتقاق"), with stage bac in memory while localStorage says g9. Fix: add a G9 composite or route the G9 challenge to a G9 activity; render stage-specific screens with a local stage, or restore the previous stage on leaving.

**M5. The mock exam cannot actually be taken.** `screens-assess.js:209-227`:
- The answer area shows the same static `f′(x) = 3x² − 3` lines for every exercise, with no keypad, so nothing can be entered.
- Navigator states are hardcoded (answered is `x.n < q || x.n === 4`, flagged is exercise 3), and Flag does not update the navigator.
- The submit sheet always says "exercise 3 flagged; exercise 5 partly blank", while the report shows exercise 3 with the unanswered line.
- `remain()` keeps the start in memory only and fakes 2753 s already elapsed on a deep link; it does not survive a reload or auto-submit at 0, though the rules promise "The timer runs even if you leave the app".
- X leaves without confirmation.

§8 asks for a real timer and real exam conditions; as built this is a static mock-up presented as a working exam. Fix: per-exercise answer state with input or keypad; navigator and submit summary derived from it; start time in localStorage with auto-submit at 0; confirm before leaving a running exam.

**M6. Readiness numbers contradict each other across screens.** Home shows 25% (`data2.js:54`). The lesson result hardcodes Bac "38% → 41%" (`screens-player.js` ~262-272, confirmed in a render). The current-station chip says "+1% readiness" (`screens-home.js:66`) while the station sheet says "+3%" for the same station (`screens-path2.js:28`). `data2.js:3` promises everything derived is computed so screens "can't contradict", and readiness is the main trust signal for a Bac student. Fix: compute the result and the chips from `D.readiness()` and one shared `readinessGain()`.

**M7. The station result screen breaks the §7 mastery rule and the §10.1 XP rule.** `screens-player.js:262` always says the skill is "now familiar" whatever the score, though §7 requires ≥ 70% over the last 6 independent attempts. `:270` computes XP as `10 + c*10 + fixed*5`, but §10.1 says 10 per station, +5 per first-try answer, +20 per fixed mistake. This is wrong feedback about mastery in a core flow. Fix: derive the label from the §7 rule and apply the §10.1 table.

**M8. The accessibility audit has blind spots, so "9/9 in all screens and exercise states" (DECISION_SHEET) is not backed.** In `a11y.js`:
- The control selector excludes clickable span, div and td elements, so M2 is invisible to it.
- Two tap checks match nothing and are skipped silently: `['lesson','[data-hint]']` (the real control is .pl-hint) and `['composite','[data-result]']` (the real attribute is data-res).
- `['mock-exam',{run:1}]` (`a11y.js:74`) audits only the intro, because the screen reads `p.st`.
- The lesson is checked at step 0 only.
- `bgBehind` ignores gradients and images, which matters for the night-sky band.
- Keyboard activation is never tested, so M3 is missed.

This is a documented claim the prototype does not support. Fix: fail when a selector matches nothing; add `[onclick]` and listener-bearing span, div and td elements to the control selector; audit every lesson step and `{st:'run'}`; add a synthetic Enter test; narrow the doc claim until then.

**M9. Main actions are 48 px tall instead of 56 dp.** Measured with phone zoom 1: lesson check 267×48, home Next card button 87×48, #ex check 267×48, quiz-review submit 337×48. Renders match (about 96 device px at @2x). `ENMATH_PROGRAM/DESIGN_SYSTEM.md:111` and `:155` set 56 dp for the primary action, and DESIGN_SYSTEM_DRAFT.md does not state the rule at all. Fix: primary button variant min-height 56; record the rule in the draft.

### MINOR

**Assessments and pedagogy**
1. The test-out lock can be dodged (`screens-assess.js:47`): it is written only on submit, so starting and then abandoning an attempt avoids it. Write the lock when the attempt starts.
2. The locked station still offers "Start the station" on the test-out lock and result path, and it opens the lesson. Offer review or "come back in …h" instead.
3. The G9 Unit 1 test includes off-unit items: powers, scientific notation and percentages (`screens-assess.js` ~27). Keep a unit test inside its unit.
4. Quiz and test items are fixed; only option order is shuffled, so a retake repeats the same items and weakens a 24 h retry. Add template variants.
5. The Bac tangent distractor diagnosis is wrong: y = x − 1 is diagnosed as "used f(1) as the slope", but that mistake gives y = x. math_round2.py checks only the correct answer (line 43). Fix the text and add a check.
6. The G9 rationalising diagnosis is weak: 2√2 is diagnosed as "multiplied by √2 instead of dividing", which does not describe how a student reaches 2√2. The G9 ordering diagnosis md[1] is also worded oddly.
7. No idle hint in guided practice. §6.4 allows a hint after 20 s idle before the first attempt; both engines disable the hint button until the first wrong answer (`screens-ex2.js:435`, `screens-player.js:223`).
8. The PRACTICE sheet promises 8–12 questions (§5.1) but routes to smart-review practice, which has 3.
9. The b7 "Fix: sign of the derivative" count is 5, but only 2 open mistakes are about the derivative's sign (`data2.js`). Compute the count from the notebook.
10. The exam report says "5 mistakes" but 6 lines lost marks, one of them blank. Say "5 mistakes and 1 blank" or count 6.

**Flows and dead ends**
11. "Review the solutions" on the result screen is a placeholder toast, though it is the natural next step after a station; several other data-soon buttons also lead nowhere. Wire at least the review button.
12. The masteryMap fallback in `screens-home.js` hardcodes "After derivatives". It is dead while path2 is loaded but wrong if ever reached.
13. The shop's week cap is hardcoded as "62/150" (`screens-review.js:105`). Compute it like the day cap.

**Accessibility (beyond the MAJOR items)**
14. The only live region is the companion bubble (`comp-bubble`, polite). Make sure right/wrong feedback (`.pl-fb`, the #ex feedback) is announced when the companion is hidden or motion is reduced; otherwise add role=status to the feedback.
15. On the kp2 keypad the delete key shows only a "<" chevron, which in RTL reads as "next". Use ⌫ and keep its aria-label.

**Visual and 200% text**
16. At 200% the Bac dark home is crowded: the floating Next card plus the nav take about 40% of the height and the hero links run under the card. The 168 px bottom padding is enough to scroll past it. Consider a compact card at fs ≥ 1.5.
17. At 200% the composite f(x) wraps badly: "+ 1" falls onto its own line and the "fix this part" buttons break into two lines each. Allow a smaller math size or a horizontal scroll inside the math box.
18. At 200% the mock-exam title wraps to three lines and navigator buttons 1–4 sit lower than 5. At 100%, 1 and 4 sit lower than 2, 3 and 5.
19. The rung-4 hint card pushes the question off-screen (#ex, state hint4). Scroll it into view or collapse the question to one summary line.
20. Bac screens use the G9 Zain hoodie companion (e.g. the lesson sign-table render at stage=bac), though the D-023 identity treats the stages differently. Use a Bac companion or a neutral mark.

**Documentation**
21. DESIGN_SYSTEM_DRAFT.md is out of date: it says "Contrast: 100 pairs across 12 themes" (contrast.py now checks 224), and it names the companions Zain, Lina and Nuqta, while the WebGL companions are Lama and Wassim and the strategy lists Lama, Wassim, Moaz, Omar and Sara.
22. DECISION_SHEET's pre-decision section still says "selftest 42/42" (now 50/50) and quotes an earlier round's review score. Honest, but it should not be read as current evidence.

**Documentation honesty, verified:**
- STUDENT_SESSIONS.md is a plan only, with an empty results table and a consent form.
- The D-017, D-019 and D-023 rows in DECISIONS.md are accurate.
- DECISION_SHEET states that no phone, emulator or teacher review was used, labels SwiftShader frame times as not representative of a phone, and presents the mock exam's 3 h and 100 marks as assumed, pending D-010 and D-011.
- No made-up teacher reviews, student feedback or device benchmarks anywhere.

## Score

| # | Criterion | Max | Score | Main reasons |
|---|---|---|---|---|
| 1 | Maths and pedagogy | 25 | 21 | All maths verified by sympy and by hand: lessons, twins, bank, composite, exam marks, placement, games. Lost for wrong or weak distractor diagnoses, "now familiar" whatever the score, no full-solution / not-counted rule in #lesson, off-unit test items. |
| 2 | Flows complete | 15 | 10 | Path, station, result, notebook, fix round, review, shop, plan, placement and games complete by touch. The mock exam can't be answered; G9 challenge lands in Bac content; stage leaks; review-solutions is a placeholder; practice has 3 items, not 8–12. |
| 3 | Strategy rules §4–§10 | 15 | 11 | Correct: station loop; locks offering test-out; quiz, unit test and test-out lengths and thresholds; gems never buy content; energy only for challenge modes; no hearts; G9 streak with 2 shields; Bac weekly rhythm; calm mode in games. Broken: XP formula, mastery label, 20 s idle hint, test-out lock bypass, simulated mock-exam timer. |
| 4 | Accessibility | 15 | 9 | Good: sheets are real dialogs (inert background, focus trap, Esc), contrast clean on 224 pairs, 48 px targets in most places. But three lesson step types are inaccessible, skills-map Enter throws, primary actions are 48 px not 56, and the audit can't see these. |
| 5 | Visual quality and D-023 identity | 15 | 13 | B's Damascene identity is strong and consistent; the floating Next card and the Bac night-sky band are there as decided. Lost for crowding at 200%, the misaligned exam navigator, the rung-4 hint overflow and the G9 companion on Bac screens. |
| 6 | Assessments and hint ladder | 10 | 6 | Quiz, unit test, test-out, composite and exam report are well built and mathematically correct. The #lesson ladder is incomplete, the mock exam is a mock-up, the test-out lock leaks and items are fixed. |
| 7 | Documentation honesty | 5 | 4 | No fabricated evidence; all limitations stated. Lost for "9/9 in all screens and exercise states", "4 rungs for all 16 types" (#ex only), and outdated figures in the design system draft. |

**Total: 74/100.** BLOCKER 0, MAJOR 9, MINOR 22.

**Verdict.** D02 is a strong, honest prototype. Every maths claim checks out, direction B with the floating Next card and the Bac night sky is applied as the owner decided, and the documents never invent evidence. It is not yet ready to sign off on the three things the owner explicitly asked to resolve:
- **Hint progression:** the full 4-rung ladder exists only in the #ex type gallery. The station loop students use (#lesson) has 0–3 hints per step, no full-solution rung and no "not counted" rule.
- **Accessibility:** the audits pass, but three lesson step types and the skills map are unusable by keyboard or screen reader, and primary actions are 48 px instead of 56. The audit misses these because its selectors and states are too narrow.
- **Assessments:** quiz, unit test and test-out lengths are fixed and correct, but the mock exam can't be answered and its timer is simulated.

Also needed: fix the G9 challenge → Bac composite routing and the stage leakage, and compute readiness the same way on every screen. With M1–M9 fixed, the prototype should score in the high 80s.
