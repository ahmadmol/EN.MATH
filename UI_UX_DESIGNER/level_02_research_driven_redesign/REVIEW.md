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
