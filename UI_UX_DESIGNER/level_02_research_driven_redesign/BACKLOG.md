# D02 deferred backlog (2026-12-10, review loop stopped by the owner)

Last independent review: round 2, 76/100, 7 majors (`REVIEW_R3_round2.md`). All 7 majors were fixed in 0342e2b but have not been re-reviewed independently. No known open blocker in maths, data integrity, crashes or core flows.

- P1 · Device checks on a real phone, pending the owner's go-ahead: performance, memory, APK size, offline use, reduced motion (D-017 Rive PoC), touch targets and readability.
- P1 · Teacher review of all mathematical content: none has taken place.
- P1 · Usability tests, 3–5 students per stage (D-019): plan only; needs parental consent; no results exist.
- P2 · Back from the lesson does not return focus to the home "Next" button (`checks/A11Y.txt`, focus rule, 1 hit).
- P2 · Re-run the full accessibility audit (`checks/a11y.sh full=1`) after the round-3 fixes; it was last run before them.
- P2 · An independent re-review of the round-2 fixes, if the owner wants a score for them.
- P3 · Audit blind spots: text inside SVG, non-text contrast (WCAG 1.4.11), screen-reader wording, directions A and C.
- P3 · Remaining wording and visual nits in `REVIEW_R3_round2.md` that are not fixed.
