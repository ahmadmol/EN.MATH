# EN.MATH · Level 3 professional redesign

An interactive HTML/CSS/JS prototype of the whole app in a new identity. No Kotlin code, engine or database was touched.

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

## Structure

- `css/tokens.css` four themes, type, spacing, motion tokens · `css/app.css` component library
- `js/core.js` state, router, overlays, UI kit, the one maths keypad · `js/math.js` TeX-subset renderer, graphs, sign tables
- `js/icons.js` custom icon set · `js/companion.js` the companion family (Nuqta, Zawiya, Najma)
- `js/exercises.js` the 18 question types and their items · `js/data.js` reference students (Nour, Sami) and curriculum outline
- `js/screens/*.js` screens by group: entry, home, learn, player, tools, assess, review, plan, progress, games, me, system

Fonts: Readex Pro, IBM Plex Sans Arabic, Inter, STIX Two Math (SIL OFL 1.1, see `assets/fonts`).
