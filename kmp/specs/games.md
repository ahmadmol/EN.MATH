# Hands-on games

Requirements EX-2 to EX-7 of `product-requirements.md`.

## Goal
In the games the movement is the way to solve: no option can be tapped to win. The exception is g8.

## The games
| Id | The student moves | Wins when |
|---|---|---|
| g1 Number-line race | the car | it is close enough to the number; closer is worth more. It starts at the left end and must be moved first |
| g2 Equation balance | an operation, onto one pan and then the other | x is alone; the same operation must go on both pans |
| g3 Fraction ship | three of six planks | all three equal the fraction on the sign |
| g4 Function chase | the curve (as on the site) | unchanged |
| g5 Angles | the arm of the angle | the arm is fixed at the deduced angle |
| g6 Mental sprint | digits | the digits build the result |
| g7 Derivative maze | the ball, through the corridors | it enters the door of the right derivative |
| g8 Error hunter | nothing: it opens the site's error-hunter tool, where the student taps the wrong line | unchanged |
| g9 Curve match | formulas | each formula is on its curve |
| g10 Chain | two missing links | both hang in place |

## Rules
- New numbers in every game, easier rounds first (`HandsData.kt`).
- A miss gives a hint and costs points, never the game. After two misses the answer can be shown, for 0 points.
- Games never block the path (`OPTIONAL`), so their mistakes cannot fail the student.
- A calm mode without the timer. Only g6 has a time bonus.
- Renders and the demo keep the site's rounds. A real student gets the hands-on ones, and a fixed entry on the Learn tab (EX-7).

## Points: provisional, waiting for the owner
- A won round: 10, less 3 for each miss, never under 2.
- g1: 10, 7 or 4 by distance (2%, 4.5%, 8% of the line).
- g2: 10 with the fewest operations, 8 with one more, 6 after that.
- g6: 5 extra inside 15 seconds; in calm mode, for no miss.

## Tests
`HandsTest`: every round of each game has a right answer, only dragging wins, and mistakes never end the game.

## Open
- Tried on one phone (2026-12-23 and 24): the first round of every game but g8. Later rounds and the end of a game were not all tried there.
- Pieces that are dropped on a place offer the places as screen-reader actions; the car (g1), the arm (g5) and the ball (g7) have no such alternative yet.
