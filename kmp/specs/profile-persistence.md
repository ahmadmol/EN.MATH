# Profile and settings persistence (first data slice)

## Goal
The student's profile and settings survive closing the app. A returning student goes from the splash straight to Home, under the name they typed.

## User stories
- As a new student, I type my name once in onboarding, and Home and Me greet me by it from then on.
- As a returning student, I open the app and land on Home, not on onboarding again.
- As a BAC student, my exam date, daily goal and reminder choice stay as I set them.
- As any student, my theme, language, text size, motion, sound and haptics settings stay as I set them.

## Acceptance criteria
- [ ] After onboarding ends ("Go to Home", or picking a profile), relaunching the app goes splash → Home.
- [ ] The typed name shows on Home, Me and the Ready screen. With no typed name (a demo profile), the demo name shows, as today.
- [ ] Stage, characters, gems, goal, exam date (or "I don't know"), reminder on/off and time, theme, language, text size, motion, sound and haptics are restored.
- [ ] Desktop renders (site comparison) are unchanged: no store on desktop, so nothing is read or written there.
- [ ] Reading and writing never run on the main thread.
- [ ] A rotation or activity recreation does not reload over the live state.
- [ ] Tests: save → load round trip, an empty database gives nothing, a second save replaces the first.

## API / Data
- Endpoints: none. This is local only.
- Storage: SQLDelight 2.4.1 in the new module `:data` (database `L3Db`, file `enmath-l3.db`). There are two tables, `profile` and `settings`, each a single row (`id = 1`).
- Models: `Saved` (in `:core`, next to its consumer `EM`), mapped to and from the rows in `:data`. Screens never see the rows.
- Contract: `interface Store { fun load(): Saved?; fun save(s: Saved) }` lives in `:core`. `SqlStore` in `:data` implements it, and the Android composition root (`MainActivity`) injects it.
- Offline strategy: local-only. There is no sync yet.
- Screens and routes: Splash (where a returning student goes), Ready / profile-pick / migrating (where onboarding ends), Home / Me / Ready / System (the name).

## Out of scope
- Progress, XP, mistakes, review and plan data: they stay demo data until the maths engine and content are wired (items 2–4).
- Several student profiles on one device.
- Backup, export and import (`legacy-import` stays a demo).
