# L1: known limits

These are deliberate scope limits and open items. None of them is hidden in the images.

1. **Static renders, not motion.** L1 shows states, not transitions. Motion specs (durations from `tokens.json` → `motion`) and reduced-motion behaviour are drawn as end states. Real motion is L2/L3 work.
2. **Companion set is incomplete.**
   - Omar is a realistic adult on an opaque background, and Sara is drawn in an anime style. Neither matches Lama, Muadh and Waseem, so L1 does not use them.
   - This is an L2 art-direction item: either redraw both in the shared style or retire them.
   - The rights record for all companion art is missing from the repository (see `ASSET_LICENSES.csv`).
3. **Content in the images is illustrative.** Questions, unit titles and numbers are realistic and mathematically checked (`MATH_CHECK.csv`). They are not published content. Publishing still goes through DRAFT → AUTO_VERIFIED → PEDAGOGY_REVIEWED → RIGHTS_CLEARED → PUBLISHED (D-010).
4. **Rendering engine is Chrome, not Compose.**
   - Arabic shaping and bidi follow the same Unicode rules (ICU) on both, but kerning and line breaking can differ by a pixel or a word.
   - Two typographic details are deferred to the final visual review (D-018): percent signs in RTL text render as "%65", as Android also does, and Western digits sit inside Arabic text.
5. **Android 14 non-linear font scaling is modelled only at 200%.** It uses the AOSP table; other scales are linear in the studio.
6. **Font choice is still open.** Readex Pro is the display face; IBM Plex Sans Arabic is rendered as the `__plex` alternative for comparison. The decision belongs to G-D1.
7. **Teacher screens (SCR-TCH-\*) are not redesigned** (D-009, debug only).
8. **Not every legacy state is drawn.** The 226-row `SCREEN_INVENTORY.csv` maps each legacy screen to a target ID. L1 draws the states that change the design; states that are pure data variations are covered by the component rules.
9. **The shared student fixture is applied by hand, screen by screen.** L1 corrected every contradiction the independent review found (REVIEW.md), but each screen file still carries its own copy of the data. Two items wait for a single generated fixture in L2: what Nour did "today" across PLN-01, PRG-04 and PRG-07 (REVIEW #11), and the number of progress segments in one lesson (REVIEW #20).
10. **Search results (CUR-06) are illustrative.** The filter counts and percentages are not generated from an index (REVIEW #32).
