#!/bin/bash
# D02 round 2 renders: only the screens added or changed in this round -> ../screens/round2/<name>.png
# Usage: ./render_round2.sh [filter-substring]   (needs the static server on :8731; one Chrome at a time)
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
export SHOT_OUT="$HERE/../screens/round2"; export SHOT_PROFILE="${TMPDIR:-/tmp}/em-r2-$$"; rm -rf "$SHOT_PROFILE"
GL="--use-angle=swiftshader --enable-unsafe-swiftshader --ignore-gpu-blocklist"
K='c:.kp-k[data-k="'
FADE="c:.opt:2|c:[data-check]|w:300|c:[data-check]|w:500|c:[data-k=\"6\"]|w:300|c:[data-check]|w:500|${K}3\"]|${K}slot\"]|${K}4\"]|c:[data-check]|w:700"
BWRONG="c:.opt:1|c:[data-check]|w:700"
L=(
# --- A / B / C comparable: path, correct, wrong, reward ---
)
for d in A B C; do for th in light dark; do
  L+=("cmp/$d-$th-1-path-g9@@home?dir=$d&stage=g9&theme=$th" "cmp/$d-$th-2-path-bac@@home?dir=$d&stage=bac&theme=$th"
      "cmp/$d-$th-3-correct@@lesson?dir=$d&stage=g9&theme=$th&auto=$FADE" "cmp/$d-$th-4-wrong@@lesson?dir=$d&stage=bac&theme=$th&at=3&auto=$BWRONG"
      "cmp/$d-$th-5-reward@@milestone?dir=$d&stage=g9&theme=$th@@4500")
done; done
L+=(
# --- paths (B) ---
"path/states-g9@@path-states?dir=B&stage=g9" "path/states-bac-dark@@path-states?dir=B&stage=bac&theme=dark"
"path/sheet-current-learn@@path-states?dir=B&stage=g9&open=LEARN.CURRENT" "path/sheet-locked-testout@@path-states?dir=B&stage=g9&open=PRACTICE.LOCKED"
"path/sheet-inprogress@@path-states?dir=B&stage=bac&open=PRACTICE.IN_PROGRESS" "path/sheet-mastered@@path-states?dir=B&stage=g9&open=QUIZ.MASTERED"
"path/sheet-review-due@@path-states?dir=B&stage=g9&open=REVIEW.REVIEW_DUE" "path/sheet-fix@@path-states?dir=B&stage=g9&open=FIX.AVAILABLE"
"path/sheet-challenge-energy@@path-states?dir=B&stage=bac&open=CHALLENGE.AVAILABLE" "path/sheet-unit-test@@path-states?dir=B&stage=g9&open=UNIT_TEST.LOCKED"
"path/units-sheet-g9@@home?dir=B&stage=g9&auto=c:[data-units]|w:500" "path/units-sheet-bac@@home?dir=B&stage=bac&auto=c:[data-units]|w:500"
"path/list-g9-fs200@@home?dir=B&stage=g9&fs=2" "path/home-bac-map@@home?dir=B&stage=bac&auto=c:[data-view=\"map\"]|w:400" "path/home-bac-plan@@home?dir=B&stage=bac&theme=dark&auto=c:[data-view=\"plan\"]|w:400"
"path/today-g9@@today?dir=B&stage=g9" "path/today-bac@@today?dir=B&stage=bac&theme=dark"
"path/skills-map-bac@@skills-map?dir=B&stage=bac" "path/bac-plan-5@@bac-plan?dir=B&stage=bac" "path/bac-plan-4-dark@@bac-plan?dir=B&stage=bac&theme=dark&pw=4"
"path/pace-bac@@pace?dir=B&stage=bac" "path/pace-g9@@pace?dir=B&stage=g9" "path/placement-entry@@placement?dir=B&stage=g9"
"path/placement-test-g9@@placement-test?dir=B&stage=g9&pre=11" "path/placement-result-g9@@placement-result?dir=B&stage=g9&theta=0.45" "path/placement-result-bac@@placement-result?dir=B&stage=bac&theta=-0.3"
# --- assessment ---
"assess/quiz-q@@quiz?dir=B&stage=g9&mode=quiz&i=2&pre=11" "assess/quiz-review@@quiz-review?dir=B&stage=g9&mode=quiz&pre=110f0" "assess/unit-pass@@quiz-result?dir=B&stage=g9&mode=unit&pre=11111111" "assess/unit-fail-low@@quiz-result?dir=B&stage=g9&mode=unit&pre=10000000" "assess/composite-d-ivt@@composite?dir=B&demo=partial&upto=4"
"assess/testout-fail@@quiz-result?dir=B&stage=bac&mode=testout&pre=11011101" "assess/composite-a@@composite?dir=B" "assess/composite-c-table@@composite?dir=B&demo=full&upto=2"
"assess/composite-d-marked@@composite?dir=B&demo=partial&upto=4" "assess/mock-intro@@mock-exam?dir=B" "assess/mock-run@@mock-exam?dir=B&st=run&q=2" "assess/exam-report@@exam-report?dir=B" "assess/exam-report-dark@@exam-report?dir=B&theme=dark"
# --- review and motivation ---
"review/notebook-g9@@notebook?dir=B&stage=g9" "review/notebook-bac-fixed@@notebook?dir=B&stage=bac&tab=fixed" "review/fix-round-right@@fix-round?dir=B&stage=g9&pre=0" "review/fix-round-wrong@@fix-round?dir=B&stage=bac&pre=1"
"review/fix-round-done@@fix-round?dir=B&stage=g9&i=9&res=1011@@4000" "review/fix-round-none@@fix-round?dir=B&stage=g9&i=9&res=2000" "review/practice-mixed@@smart-review?dir=B&stage=g9&mode=practice&pre=1" "review/smart-review-guess@@smart-review?dir=B&stage=g9&pre=0:guess" "review/smart-review-sure-wrong@@smart-review?dir=B&stage=bac&pre=1:sure"
"review/smart-review-done@@smart-review?dir=B&stage=bac&i=3" "review/shop@@shop?dir=B&stage=g9" "review/energy@@energy?dir=B&stage=g9" "review/me-hub@@me?dir=B&stage=g9"
# --- identity ---
"identity/identity-g9@@identity?dir=B&stage=g9" "identity/identity-bac-night@@identity?dir=B&stage=bac&theme=dark" "identity/rosette-reveal@@identity?dir=B&stage=g9&play=1@@4500"
"identity/icons-A@@identity?dir=A&stage=g9" "identity/icons-C-dark@@identity?dir=C&stage=bac&theme=dark"
# --- exercises: catalogue + every type x state (B) ---
"ex/catalogue@@ex-catalogue?dir=B&stage=g9"
)
for ty in choice tf input blanks order match categorize numline plot graph fraction balance geometry finderr steps strategy; do
  for st in empty entered correct wrong hint form alt; do L+=("ex/$ty-$st@@ex?type=$ty&state=$st&dir=B"); done; done
L+=("ex/input-arabic-digits@@ex?type=input&state=entered&dir=B&digits=arabic" "ex/finderr-fn-tab@@ex?type=steps&state=empty&dir=B&auto=c:.kp2-t[data-tab=\"fn\"]|w:200"
    "ex/input-dark@@ex?type=input&state=wrong&dir=B&theme=dark" "ex/geometry-bac-fs130@@ex?type=geometry&state=alt&dir=B&fs=1.3")
# --- games (G1 G2 G3 G4 G8 + hub) and the 3D companion ---
L+=("games/hub@@games-hub?dir=B&stage=g9")
for g in G1 G2 G3 G4 G8; do st=g9; [ "$g" = G4 ] || [ "$g" = G8 ] && st=bac
  L+=("games/$g-intro@@game-intro?dir=B&stage=$st&g=$g" "games/$g-result@@game-result?dir=B&stage=$st&g=$g"); done
L+=("games/G1-play@@game-g1?dir=B&stage=g9" "games/G1-race@@game-g1?dir=B&stage=g9&calm=0" "games/G3-play@@game-g3?dir=B&stage=g9" "games/G8-play@@game-g8?dir=B&stage=bac&theme=dark"
    "games/G2-play@@game-balance?dir=B&stage=g9" "games/G4-play@@game-chase?dir=B&stage=bac")
for x in "${L[@]}"; do name="${x%%@@*}"; rest="${x#*@@}"; url="${rest%%@@*}"; ms=3500; [ "$rest" != "$url" ] && ms="${rest#*@@}"
  [ -n "$1" ] && [[ "$name" != *"$1"* ]] && continue; ./shot.sh "$name" "$url" "$ms" >/dev/null; done
# WebGL companion: needs SwiftShader flags
if [ -z "$1" ] || [[ "companion" == *"$1"* ]]; then export SHOT_FLAGS="$GL"
  for c in "gl-lab-waseem@@companion-3d?dir=B&stage=g9&compStyle=gl&kind=waseem" "gl-moods-lama-dark@@companion-3d?dir=B&stage=bac&theme=dark&compStyle=gl&sheet=1&kind=lama"            "gl-moods-waseem@@companion-3d?dir=B&stage=g9&compStyle=gl&sheet=1&kind=waseem" "gl-in-lesson@@lesson?dir=B&stage=g9&compStyle=gl"            "gl-reduced@@companion-3d?dir=B&stage=bac&theme=dark&compStyle=gl&motion=reduced&kind=lama"; do
    ./shot.sh "companion/${c%%@@*}" "${c#*@@}" 8000 >/dev/null; done; fi
rm -rf "$SHOT_PROFILE"; echo done
