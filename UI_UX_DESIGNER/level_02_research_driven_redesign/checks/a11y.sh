#!/bin/bash
# Runs the in-app accessibility audit (#a11y) in headless Chrome with a fresh profile.
# Prints one line per rule (target, name, keyboard, contrast, overflow, motion, focus, rtl, error), then every distinct hit,
# then "A11Y <rules passed>/<rules>". Writes the full output to checks/A11Y.txt. Exit 1 if any rule fails.
# Needs the static server on :8731 serving UI_UX_DESIGNER/. Pass "full=1" to audit every exercise state in every setting, or "only=<screen>" for one screen.
HERE="$(cd "$(dirname "$0")" && pwd)"
CH="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"; P="${TMPDIR:-/tmp}/em-a11y-$$"; rm -rf "$P"
URL="http://localhost:8731/level_02_research_driven_redesign/prototypes/app/index.html?shot#a11y${1:+?$1}"
OUT=$("$CH" --headless=new --disable-gpu --window-size=393,852 --virtual-time-budget=900000 --user-data-dir="$P" --dump-dom "$URL" 2>/dev/null); rm -rf "$P"
dec() { sed 's/&amp;/\&/g; s/&lt;/</g; s/&gt;/>/g; s/&quot;/"/g'; }
{ echo "run $(date -u +%Y-%m-%dT%H:%MZ) · mode ${1:-default} · $(echo "$OUT" | grep -o '[0-9]* screen states × [0-9]* settings[^<]*' | head -1)"
  echo "$OUT" | grep -o '<li[^>]*>[^<]*' | sed 's/<li[^>]*>//' | dec
  echo "$OUT" | tr '\n' '\001' | grep -o '<pre id="a11y-dump"[^>]*>[^<]*' | sed 's/<pre[^>]*>//' | tr '\001' '\n' | dec
  SUM=$(echo "$OUT" | grep -o 'A11Y [0-9]*/[0-9]*'); echo "${SUM:-A11Y did not finish}"; } > "$HERE/A11Y.txt"
grep -v '|' "$HERE/A11Y.txt"; echo "(details: checks/A11Y.txt)"
grep -q 'A11Y \([0-9]*\)/\1$' "$HERE/A11Y.txt"
