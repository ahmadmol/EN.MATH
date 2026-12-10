# DESIGN_SYSTEM draft (D02 → D03)

A draft update to `DESIGN_SYSTEM.md` §2. The owner decided D-023 on 2026-12-10: direction B, with the floating Next card and the Bac night sky from C. This draft is the input to D03, where it is merged into `DESIGN_SYSTEM.md`. The prototype CSS (`prototypes/app/css/`) is the reference: every value below was read back from it.

## 1. Shared core (all directions)
- **Base system:** Material 3 Expressive (shape morphing, springy motion, emphasised type). Glass appears only on chrome (nav, the floating next card), **never behind a formula, an answer or a keypad**.
- **Fonts (OFL, bundled):** Readex Pro for display, IBM Plex Sans Arabic for body, STIX Two Math for maths, Inter for Latin numerals in the UI.
- **Type scale (× `--fs`, 1–2):** d1 32/1.15 · d2 24/1.25 · h1 19/1.35 · h2 16/1.4 · b1 15/1.5 · b2 13.5 · cap 12.
- **Maths:** always an LTR isolate (`.math`, `dir=ltr`). Signed numbers and percentages go through `M.pct` / `bdi`, and fractions are stacked. SVG text is `direction:ltr`.
- **Touch:** ≥ 48 px for buttons, tappable chips, keypad keys, check boxes (with their label) and nav; the main action of a screen (`.btn.primary`) is 56 px high. Every drag has a tap alternative and a keyboard alternative (buttons, or a slider for the graph point). The audit (`checks/a11y.sh`) measures both rules on the rendered screens.
- **Motion:** push/pop/sheet 380 ms and fade 260 ms, on `cubic-bezier(.2,.8,.2,1)`; feedback mark 420 ms with overshoot; companion reaction 2.4 s then settle. Reduced motion means instant, and nothing is lost.
- **Semantic tokens:** `--bg --paper --ink --ink-2 --line --pri --on-pri --pri-2 --hl --hl-2 --red --ok --ok-bg --bad-bg`. B adds `--gold`; C adds `--star-c --glow`.
- **Contrast:** 224 token pairs across the themes (`checks/contrast.py`), 0 failing; the rendered-screen audit also checks text over the Bac night-sky gradients (`ink`, `ink-2`, `red`, `ok` on paper and bg ≥ 4.5; `pri`/`gold` on paper ≥ 3).
- **Station states:** LOCKED · AVAILABLE · CURRENT · COMPLETED · MASTERED · REVIEW_DUE. Each state differs in **shape or stroke**, never only colour.

## 2. Direction tokens (light / dark, G9 · Bac)
| Token | A notebook | B Damascene | C constellation |
|---|---|---|---|
| bg | #FBF8F1 / #1E2926 · #1A2230 | #F5EFE3 / #0D1A21 · #0E1230 | #EEF0FF / #0A0F26 |
| paper | #FFFDF8 / #26332F · #222C3D | #FFFCF5 / #13252E · #161B40 | solid #FAFAFF / #161B36; glass (white 72% / 7.5%) only on nav and next card |
| ink | #1D2742 / #EEF0E6 | #1C2830 / #F2EADA | #141A3A / #EEF1FF |
| pri G9 | #2350D0 / #9CC2FF | #0D5C63 / #4DBDB3 | #4A4FE0 / #7DE3FF |
| pri Bac | #183A86 / #A9C4FF | #25306E / #8FA0FF | #5B3FD9 / #B49BFF |
| accent | hl #FFE36B (highlighter) | gold #A87B22 / #E3C46B | star #FFB547 / #FFC56B |
| red · ok | #C93A28 · #17805A | #B4502A · #0D7A5A | #BE3350 · #0F7A5E (light) |
| shape | wobbly radii, tape, stamps | chamfered octagon clip, 8-point star | pills, glass, glow |
| path | winding margin, today page | central axis, rosettes, cartouches | constellations, floating next card |
| reward | red-ink stamp «ممتاز» | gold star + rosette petal | glowing orb + constellation draw |

## 3. Companion
One parametric SVG rig (viewBox 200×236), three placeholder kinds in the prototype code (Zain, Lina, Nuqta; the WebGL reference characters are Lama and Wassim, and the final cast and names wait on the art direction under D-017), eight moods (idle, think, correct, wrong, streak, sleep, wave, hint). Eye whites with a moving pupil, lids per mood, and one gesturing arm (humans). Three renderings from the same rig: **2D** (ink outline), **3D** (gradients, specular, soft shadow) and **live** (flat, breathing, gaze-follow, doze at 20 s). Customisable: colour (6), skin (4), outfit (3), accessory (5; some for gems). D03 target: one Rive file with the same 8 states as state-machine inputs, plus Lottie for one-shots.

## 4. Open for D03
Compose mapping of the tokens, Rive production rig, haptics table, the full component inventory in the chosen direction, and a 200% audit on every final screen.
