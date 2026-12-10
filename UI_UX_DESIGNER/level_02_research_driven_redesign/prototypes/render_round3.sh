#!/bin/bash
# Round 3 evidence: the D-023 look, the four-rung hint ladder, full-length tests, the exam timer, modal sheets, 200% text.
# Writes ../screens/round3/*.png (393x852 @2x). Needs the static server on :8731 serving UI_UX_DESIGNER/.
HERE="$(cd "$(dirname "$0")" && pwd)"; export SHOT_OUT="$HERE/../screens/round3"; export SHOT_PROFILE="${TMPDIR:-/tmp}/em-d02-r3-$$"
S() { "$HERE/shot.sh" "$@" >/dev/null; echo "$1"; }
S home-g9-light 'home?dir=B&stage=g9&theme=light' 3000
S home-bac-light-nightsky 'home?dir=B&stage=bac&theme=light' 3000
S home-bac-dark 'home?dir=B&stage=bac&theme=dark' 3000
S home-g9-dark 'home?dir=B&stage=g9&theme=dark' 3000
S home-bac-en 'home?dir=B&stage=bac&lang=en' 3000
S home-g9-fs200 'home?dir=B&stage=g9&fs=2' 3000
S hint-input-rung3 'ex?type=input&state=hint&dir=B&stage=g9' 3000
S hint-input-rung4-solution 'ex?type=input&state=hint&rungs=4&dir=B&stage=g9' 3000
S hint-numline-rung4 'ex?type=numline&state=hint&rungs=4&dir=B&stage=g9' 3000
S hint-geometry-rung4-bac 'ex?type=geometry&state=hint&rungs=4&dir=B&stage=bac' 3000
S hint-steps-rung3-en 'ex?type=steps&state=hint&dir=B&stage=bac&lang=en' 3000
S ex-empty-no-hint 'ex?type=input&state=empty&dir=B&stage=g9' 3000
S quiz-unit-g9-q1of15 'quiz?mode=unit&dir=B&stage=g9' 3000
S quiz-unit-bac-q12of12 'quiz?mode=unit&i=11&dir=B&stage=bac' 3000
S quiz-testout-g9 'quiz?mode=testout&dir=B&stage=g9' 3000
S quiz-result-unit-g9 'quiz-result?mode=unit&pre=111111111111011&dir=B&stage=g9' 3000
S mock-exam-intro 'mock-exam?dir=B&stage=bac' 3000
S mock-exam-run 'mock-exam?st=run&q=2&dir=B&stage=bac' 3000
S shop-sheet 'shop?dir=B&stage=g9&auto=w:300|c:[data-buy="1"]|w:700' 4000
S path-states 'path-states?dir=B&stage=g9' 3000
S identity-en-fs200 'identity?dir=B&stage=g9&lang=en&fs=2' 3000
S pace-g9 'pace?dir=B&stage=g9' 3000
rm -rf "$SHOT_PROFILE"
