# G-D1: Level 1 approval package

**Gallery:** open `UI_UX_DESIGNER/gallery/index.html`. It holds 874 renders: Arabic and English, light and dark, 100% and 200% text, and Readex/Plex.

**Score:** pending a new fresh re-score after round 3. Fresh reviewers so far: 80 and 79.5 (FAIL). The first reviewer's 85 is superseded. See `REVIEW.md`.

**Automated checks:**
- Contrast: 68 pairs, 0 failing.
- DOM audit: 406 renders, 0 FAIL and 0 WARN.
- Math check: 63 sympy claims, 0 failing.

## Top 10 improvements
1. **One reference student and day** (L1-20): every screen tells the same story.
2. **One mastery scale everywhere** (L1-21): لم تبدأ · بداية · مألوفة · ثابتة · متقنة.
3. **Real 200% layouts on every screen:** titles wrap, nothing collides, navigation labels stay (L1-24).
4. **Math is always LTR and never breaks inside a term.** Signed numbers and percentages are isolated (L1-23, L1-25).
5. **Instructive feedback** names the misconception and the fix (player, calculator checker, games).
6. **A full exam workspace:** line-by-line working, a digits keypad, and a mark scheme per step.
7. **Every gesture has a tap alternative** (L1-26), and every touch target is ≥48px.
8. **Grade 9 and Bac look different** (teal/cream vs indigo) inside one system.
9. **Honest empty, error and permission states:** recovery is always one tap away.
10. **Fair gems** (10 per lesson, 5 per practice, caps of 40/day and 120/week), shown as earned rather than as a goal.

## Top 10 limits (detail in `LIMITS.md`)
1. These are static renders; motion is L2/L3.
2. Two companions (Omar, Sara) don't match the art style, and the companion art has no rights record yet.
3. The content is illustrative, though checked by sympy; it is not published content.
4. The renders come from Chrome, not Compose, so kerning and line breaks may differ by a word.
5. Android's non-linear font scaling is modelled only at 200%.
6. **The font choice needs your decision:** Readex Pro for display or IBM Plex Sans Arabic (rendered as `__plex`).
7. Teacher screens are not redesigned (D-009).
8. Not every legacy state is drawn; the 226-row inventory maps each one.
9. The shared student data is applied per screen by hand.
10. Delight has no big peak yet, and the home path still resembles a familiar app; both are L2 work.

## Decisions for you
- **Approve L1** (G-D1) so L2 can start.
- **Choose the font:** Readex Pro display (recommended) or Plex.
- **Streak rule:** should rest days that were planned not use up shields? Recommended: yes (REVIEW #12).
