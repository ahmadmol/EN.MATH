# EN.MATH · Level 3 professional redesign

An interactive HTML/CSS/JS prototype of the whole app in a new identity. No Kotlin code, engine or database was touched.
Version 2 adds human 3D-style characters (chosen per stage under Me › My character), an illustration library and a premium motion layer; version 1 is kept in `level_03_professional_redesign_backup_v1/`.
All art is original SVG drawn in code, so it maps to VectorDrawable / Lottie in Compose; motion is CSS keyframes with Compose-friendly springs and honours reduced motion.

## Run

```
python serve.py
```

Open http://127.0.0.1:8733/index.html (works offline; fonts are bundled).

## What is inside

| Page | Purpose |
|---|---|
| `index.html` | Studio: live phone preview with controls (stage, theme, language, device, text size, motion, screen state), screen list, guided flows, gallery of every screen, 4-way compare (G9/BAC × light/dark), inventory with CSV export |
| `system.html` | Design system rendered from the real tokens and components |
| `app.html` | The app itself; `?screen=<id>&stage=g9\|bac&theme=light\|dark&lang=ar\|en&state=<state>` |
| `peek.html` | One screen at phone size, scaled to fit |
| `art.html` | The 4 characters × 12 states (3D renders) and the illustration library (also a studio tab) |

## Structure

- `css/tokens.css` four themes, type, spacing, motion tokens · `css/app.css` component library
- `js/core.js` state, router, overlays, UI kit, the one maths keypad · `js/math.js` TeX-subset renderer, graphs, sign tables
- `js/icons.js` custom icon set · `js/companion.js` the earlier geometric companions (kept as a fallback)
- `js/art.js` soft-clay 3D SVG engine (materials, shadows, motion) · `js/art-char.js` characters: Leen and Yazan (G9), Karim and Salma (BAC), 12 states, shown as real 3D renders `assets/chars/<kind>-<mood>.webp` (720 px, transparent; the vector version stays as `EMA.charSVG`)
- `tools/char3d.html` dev-only renderer that made those images (WebGL2 ray-marched models, real light and soft shadows; `R3.all()` re-renders all 52); `tools/save_server.py` writes them to disk. Neither ships. · `js/art-ill.js` 80 illustrations (objects, maths, rewards, study tools, empty states, one per curriculum unit)
- `js/exercises.js` the 18 question types and their items · `js/data.js` reference students (Nour, Sami) and curriculum outline
- `js/screens/*.js` screens by group: entry, home, learn, player, tools, assess, review, plan, progress, games, me, system

Fonts: Readex Pro, IBM Plex Sans Arabic, Inter, STIX Two Math (SIL OFL 1.1, see `assets/fonts`).
