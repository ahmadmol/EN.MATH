# Solver on the maths engine

## Goal
The step-by-step solver shows real, verified steps from the maths engine instead of the site's simulated solution.

## User stories
- As a Grade 9 student, I see the methods of my book (factoring, the zero-product property), never the discriminant.
- As a Baccalaureate student, I see the discriminant method.

## Acceptance criteria
- `:engine` (the legacy `:core:math`, unchanged) builds for Android and desktop; its tests pass (`:engine:desktopTest`).
- The engine's message files are in the APK.
- The solution screen uses `MathEngine.solve(lin, stage)`; each engine step becomes a step card (rule tag, the result in TeX, the engine's explanation under "Why").
- The answer card shows the engine's exact set (fractions stay fractions).
- The engine runs off the main thread when the student taps "Solve".
- When the engine declines the equation for the stage, or its answer is not a finite set of real roots, the screen keeps the site's solution (no regression).
- Tests: `EngineSolveTest`.

## Out of scope
- Calculus, inequalities and systems in the solver UI (the keypad's `analyse()` still admits only linear and quadratic equations).
- "Check my solution", the calculator and the graph lab on the engine.

## Owner decision (2026-12-21)
- The engine declines `2x² − 5x + 3 = 0` for Grade 9 (not a method of the Grade 9 book). The Grade 9 default equation is now `x² − 7x + 12 = 0` (solver, loading state, solution default, Tools hero card). The Baccalaureate keeps `2x² − 5x + 3 = 0`. This differs from the site on purpose.
