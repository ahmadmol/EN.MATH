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
