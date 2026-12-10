#!/bin/bash
# Runs the in-app self-test (#selftest) in headless Chrome with a fresh profile and prints one line per check.
# It exercises the real graders, plan, shuffles and review flows of the prototype (not copies of the numbers).
# Needs the static server on :8731 serving UI_UX_DESIGNER/. Exit 1 if any check fails.
CH="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"; P="${TMPDIR:-/tmp}/em-selftest-$$"; rm -rf "$P"
URL="http://localhost:8731/level_02_research_driven_redesign/prototypes/app/index.html?shot#selftest"
OUT=$("$CH" --headless=new --disable-gpu --window-size=393,852 --virtual-time-budget=20000 --user-data-dir="$P" --dump-dom "$URL" 2>/dev/null); rm -rf "$P"
echo "$OUT" | grep -o '<li[^>]*>[^<]*' | sed 's/<li[^>]*>//; s/&amp;/\&/g; s/&lt;/</g; s/&gt;/>/g'
SUM=$(echo "$OUT" | grep -o 'SELFTEST [0-9]*/[0-9]*'); echo "${SUM:-SELFTEST did not finish}"
[ -n "$SUM" ] && ! echo "$OUT" | grep -q '>FAIL'
