#!/bin/bash
# usage: shot.sh name 'screen?dir=A&stage=g9&theme=light[&auto=...]' [wait_ms]
# Renders one phone screen (393x852 @2x) to ../screens/<name>.png with headless Chrome.
# Env: SHOT_OUT (output dir), SHOT_PROFILE (Chrome profile; one per parallel worker), SHOT_FLAGS (extra Chrome flags, e.g. WebGL), SHOT_W/SHOT_H.
# Needs the static server on :8731 serving UI_UX_DESIGNER/. Run shots one at a time (shared Chrome profile).
HERE="$(cd "$(dirname "$0")" && pwd)"
CH="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"
OUT="${SHOT_OUT:-$HERE/../screens}"; mkdir -p "$OUT/$(dirname "$1")"
PROFILE="${SHOT_PROFILE:-${TMPDIR:-/tmp}/em-d02-shot-chrome}"
URL="http://localhost:8731/level_02_research_driven_redesign/prototypes/app/index.html?shot#$2"
"$CH" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=2 --window-size=${SHOT_W:-393},${SHOT_H:-852} $SHOT_FLAGS --virtual-time-budget=${3:-4000} --user-data-dir="$PROFILE" --screenshot="$(cygpath -m "$OUT/$1.png" 2>/dev/null || echo "$OUT/$1.png")" "$URL" 2>/dev/null
echo "$OUT/$1.png"
