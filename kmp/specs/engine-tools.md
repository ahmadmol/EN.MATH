# The maths engine in the student's hands

Requirements ENG-1 to ENG-5 of `product-requirements.md`. The equation solver itself is in `engine-solver.md`.

## Goal
A Baccalaureate student types a derivative, a limit, an integral or an equation, or any function to study, and gets verified steps, one at a time.

## Who sees it
A real Baccalaureate student (`EM.progress != null`). Renders and Grade 9 keep the site's screens; a render asks for the new ones with `op` (solver) or `ask` / `view` (study).

## Step-by-step solver: eight kinds
| `op` | What it takes | Limits (the screen says why it declines) |
|---|---|---|
| `eq` | the site's screen, linear and quadratic | `engine-solver.md` |
| `der` | a function | |
| `lim` | a function, a number or ±∞, one side or both | |
| `prim`, `int` | a function, bounds for `int` | by parts: polynomial (degree ≤ 4) × e^(ax+b), sin, cos; polynomial or power × ln(ax+b). Not `e^x·sin x`, `sin² x`, partial fractions |
| `log` | equation or inequality with e or ln, sums of logarithms included | irrational coefficients after joining (`ln x + ln(x+1) = 1`) |
| `trig` | equation in sin, cos, tan | linear arguments, values of the remarkable angles only; no inequality, no `tan = tan` |
| `cpx` | quadratic equation with real coefficients | roots only: no modulus, argument or operations on complex numbers |

- Steps, rules and "Why" come from the engine (`Calculus.kt`, `EngineSolve.kt`). Every engine step is verified before it is shown.
- Steps open one at a time (ENG-4). "Similar problem" draws another problem of the same family that the engine can solve.
- The answer card puts one alternative on each line and shrinks a formula that is wider than the card.

## Function study and graph lab
- `StudyEngine.kt` turns `MathEngine.study` into the site's study screen: domain, limits and asymptotes, derivative, variation table, curve. What the engine could not verify is left out.
- The graph lab draws any function the engine reads.

## Tests
`CalculusTest` (tools); `ByPartsTest`, `TrigTest` and the golden files (`:engine`); `RenderEquations` writes the new screens to `build/renders/equations`. The new golden integrals were checked with SymPy.

## Android
The calculus and equation functions and the study were run on a phone (Android 15) outside the screens, on 44 problems, without a crash. Android refuses an unescaped `}` in a regular expression, which the desktop accepts; `AndroidRegexTest` (`:core`) checks the sources for it. After that fix a trigonometric equation, a similar one, the study of a quadratic and the graph lab were tried on the phone (2026-12-24).

## Open
- ENG-6: no teacher has read the steps. New wording is listed in the engine's `review_needed.tsv`.
- The tools' history list still shows demo data.
- Vectors in space and probability are not in the engine.
