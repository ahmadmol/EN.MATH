# L1 — design decisions

Level 1 refines the current app's information architecture into a coherent system. It is not bound by the current screens (owner instruction for D01). Every image here is rendered from code (`UI_UX_DESIGNER/studio`), so tokens, type and components are identical across all screens and can be ported 1:1 to Compose in I-scripts after G-D3.

| # | Decision | Why | Evidence / where |
|---|---|---|---|
| L1-01 | **Four tabs: Home · Curriculum · Tools · Me.** Progress, plan and profile live under "Me". | The legacy app had 5–6 entry points with overlapping progress/profile pages. Four tabs keep each icon labelled at 100% and hide labels cleanly at 200%. | `kit.js` NAV; every screen with `nav` |
| L1-02 | **The G9 home is the path, headed by one "today's mission" card.** | One unambiguous next action; the path shows where it sits. The current station is always visible above the nav bar on a 393×852 screen. | SCR-HOME-01 |
| L1-03 | **The Bac home is readiness + one most important next step**, not a path. | Bac students plan backwards from an exam date. Readiness is labelled as an *estimate from real mastery*, never a promise. | SCR-HOME-02 |
| L1-04 | **Review-due stations appear on the path** (orange refresh badge + "راجعها اليوم"). | Spaced review is visible where the student already looks, not hidden in a separate tab. | SCR-HOME-01 |
| L1-05 | **Station states differ by shape and icon, not colour alone**: done = check, mastered = star badge, current = large ring + play, locked = lock, soon = dashed. | WCAG 1.4.1; colour-blind students. | `.node.*` in studio.css |
| L1-06 | **Three-way answer feedback**: correct (green) · *right value, not the required form* (hint colour, not red) · misconception (red, names the specific error). | A student who writes 6/9 for 12/18 is not wrong about the value. Marking them red teaches the wrong lesson. | SCR-PLY-05 |
| L1-07 | **Invalid input never costs an attempt** (e.g. denominator 0). | Separates syntax from mathematics. | SCR-PLY-04 `invalid` |
| L1-08 | **Hints never cost gems.** They are logged as "with help" and slow mastery slightly; the sheet says so. | Honest incentives; no punishment for asking. | SCR-PLY-06 |
| L1-09 | **Faded worked examples** (steps shown, the last one left to the student; the next example hides two). | Worked-example fading is a strong evidence base for novices. | SCR-PLY-03 |
| L1-10 | **Dual representation on number-line items** (a fraction bar on the same 0–1 scale, which can be hidden). | Links the symbolic, linear and area models of a fraction. | SCR-PLY-04 `number-line` |
| L1-11 | **Real reward values only**: lesson 10 gems, practice 5, daily cap 40, weekly cap 120 (from the current gems policy). | No invented economy in the designs. | SCR-PLY-08, PRG-07 |
| L1-12 | **Math notation follows the Syrian textbook (D-007)**: Latin letters, `lim` with the approach written beneath, 0–9 digits, math always LTR inside Arabic text. | Matches what students see in the book and the exam. | `M.lim`, `.math` |
| L1-13 | **g9-light `secondary` #F08A24 → #C2610C → #B45A0B.** | The original failed 4.5:1 for text on the surface; #C2610C still measured 4.01. #B45A0B passes at 4.56. | `qa.py` contrast table |
| L1-14 | **`outline` split M3-style**: `outline` is now a ≥3:1 control boundary (options, fields, switches, outline buttons); the new `outlineVariant` keeps the soft value for decorative edges. | WCAG 1.4.11: answer options are recognised by their border only, and it measured 1.55–1.97:1. | tokens.json, studio.css |
| L1-15 | **`correct` and `incorrect` darkened in light schemes** (#1E8E4E→#1A7B44, #C2412D→#B83E2B). | The feedback titles on their containers were 3.58:1 and 4.19:1. | `qa.py` |
| L1-16 | **Large text follows Android 14's non-linear scaling.** At 200%, body text doubles but headlines grow ≈1.5× (AOSP FontScaleConverter table). Layouts reflow: decoration hides, rows wrap, buttons stack. | Linear 2× made headlines break word-by-word; this matches what the phone actually does. | `kit.js` T2 table, `fs-*` classes |
| L1-17 | **Touch targets ≥48dp everywhere**, including icon buttons (44→48) and nav items at 200% (the label hides; the target stays 56dp). | Found by the DOM audit, not by eye. | `qa.py` DOM audit |
| L1-18 | **Companions: Lama (G9), Waseem (Bac) by default; Muadh is available.** Omar and Sara are not used in L1. | Omar is a realistic adult on an opaque background and Sara is in a different (anime) style; neither matches the set. See LIMITS. | `assets/companions` |
| L1-19 | **Display font: Readex Pro; text font: IBM Plex Sans Arabic; math: STIX Two.** Plex as a display alternative is rendered as `__plex` for comparison. | Readex has a rounder, friendlier display voice at large sizes. The final choice is part of the G-D1 review. | `fonts/SOURCES.md` |
| L1-20 | **One reference day and one reference student per stage.** Today is Tue 8 Dec 2026. Nour (G9) joined Thu 3 Dec: streak 5, 120 gems, 22 skills = 1 mastered · 2 proficient · 1 familiar · 2 started · 16 not started. Sami (Bac) sits his exam on Thu 20 May 2027 (estimated), 163 days away. | The independent review found the same student shown differently across screens. Every screen now draws from these facts, and the derived numbers are in `MATH_CHECK.csv`. | REVIEW.md #9–14, #38 |
| L1-21 | **One mastery scale everywhere:** لم تبدأ · بداية · مألوفة · ثابتة · متقنة (Not started · Started · Familiar · Proficient · Mastered), mapping 1:1 to NOT_STARTED…MASTERED in EDUCATIONAL_STRATEGY. The feminine forms agree with «مهارة». | Three competing vocabularies (متمكّن / تقترب / ثابتة) for the same state. | REVIEW.md #8 |
| L1-22 | **Stat tiles carry category labels, not counted nouns** (الأسئلة 14 · الجواهر +15 · أيام السلسلة 2). Counts inside sentences follow Arabic number agreement. | Avoids number–noun agreement errors that change with every value (2 أيام, 14 أسئلة, 4 محطة). | REVIEW.md #23 |
| L1-23 | **Signed numbers are always LTR-isolated** (`.num`, `.ltr`), so +10 never renders as 10+. | In a math app, "10+" reads as "10 or more". | REVIEW.md #17 |
| L1-24 | **Navigation labels never disappear at 200%.** They stay on one line and shrink to fit (Compose `TextAutoSize`, minimum 16sp); the bar grows taller. | Hiding text exactly for students who enlarge it removed the only non-icon cue. | Independent score review (2026-12-09) |
| L1-25 | **One percent convention: `N%`, LTR-isolated like L1-23** (38%, 20%), never `%20` inside Arabic text. D-018 can still change the glyph style at the final visual review, but not the order. | The same screen showed both orders. | Independent score review |
| L1-26 | **Every gesture has a tap alternative, and every math input has digits.** Sliders get −/+ steppers that move to the next meaningful value; the exam keypad gets a «123» digits key and + − × = √ eˣ. | Drag-only control fails TalkBack and motor access; an exam keypad without digits forces a system-keyboard switch mid-line. | Independent score review |

## L1-27: One math keypad for the whole app
The lesson player, the exam and the solver use the same component (`K.mathKb`, studio/js/screens/05_keypad.js): the same 5-column grid and a fixed side column (delete, ←, →, action key). A context chooses only which tabs show (player: 123; exam: 123 · f(x) · lim; solver: all four) and what the action key says (Check / New line / Solve). While writing, the screen scrolls so the active line sits right above the keypad. The calculator keeps its own keypad because it is a different tool.

## L1-28: Exploration is not spoiled in advance
In an exploration (PLY-02), every option stays tappable. The explanation ("4 doesn't divide 18") appears only after the student tries it. Reason: greying out the wrong option gives away the discovery the card exists for.

## L1-29: One Me hub and one Curriculum root
The Me tab has one root: a header (picture and name, which opens the profile, plus the gear for settings) and the Progress · Plan · Badges tabs (`K.meTop`). The profile (PRF-01) is a pushed screen with Back. The Curriculum tab has one root (CUR-01); the focus-timer pill (PLN-07) floats over it rather than over a copy.
