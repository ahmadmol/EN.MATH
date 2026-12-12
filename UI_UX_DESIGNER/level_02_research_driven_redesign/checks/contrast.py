"""WCAG 2.x contrast for every direction x theme x stage, read straight from the prototype CSS.
Usage: python -I checks/contrast.py   (writes checks/CONTRAST.csv, prints failures; exit 1 if a required pair fails)
Surface = --solid when a direction defines it (C's opaque card), else --paper; translucent colours are composited over --bg."""
import csv, re, sys
from pathlib import Path
HERE = Path(__file__).resolve().parent
CSS = HERE.parent / 'prototypes' / 'app' / 'css'
PAIRS = [  # fg, bg, minimum, use
    ('--ink', '--bg', 4.5, 'text on background'), ('--ink', 'SURF', 4.5, 'text on card'), ('--ink-2', 'SURF', 4.5, 'secondary text on card'),
    ('--ink-2', '--bg', 4.5, 'secondary text on background'), ('--on-pri', '--pri', 4.5, 'primary button label'), ('--pri', 'SURF', 3.0, 'active icon / outline (non-text)'),
    ('--pri', 'SURF', 4.5, 'primary-coloured text (links, chips)'), ('--ok', '--ok-bg', 4.5, 'correct feedback text'), ('--red', '--bad-bg', 4.5, 'wrong feedback text'),
    ('--gold', 'SURF', 3.0, 'mastery gold (graphic)'), ('--math-ink', 'SURF', 4.5, 'maths on card')]

def blocks(text):
    for sel, body in re.findall(r'([^{}]+)\{([^{}]*)\}', text):
        if '#viewport' not in sel: continue
        for one in sel.split(','):
            if '#viewport' not in one: continue
            d = re.search(r'data-dir="(\w)"', one); th = re.search(r'data-theme="(\w+)"', one); st = re.search(r'data-stage="(\w+)"', one)
            vs = dict(re.findall(r'(--[\w-]+)\s*:\s*([^;]+)', body))
            yield (d.group(1) if d else None, th.group(1) if th else None, st.group(1) if st else None, vs)

def rgba(s):
    s = s.strip()
    m = re.fullmatch(r'#([0-9a-fA-F]{3,8})', s)
    if m:
        h = m.group(1)
        if len(h) in (3, 4): h = ''.join(c * 2 for c in h)
        a = int(h[6:8], 16) / 255 if len(h) == 8 else 1.0
        return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
    m = re.fullmatch(r'rgba?\(([^)]+)\)', s)
    if m:
        p = [float(x) for x in re.split(r'[\s,/]+', m.group(1).strip()) if x]
        return (p[0], p[1], p[2], p[3] if len(p) > 3 else 1.0)
    return None

def over(f, b): a = f[3]; return (f[0] * a + b[0] * (1 - a), f[1] * a + b[1] * (1 - a), f[2] * a + b[2] * (1 - a), 1.0)
def lum(c):
    ch = lambda v: (v / 255) / 12.92 if v / 255 <= 0.03928 else ((v / 255 + 0.055) / 1.055) ** 2.4
    return 0.2126 * ch(c[0]) + 0.7152 * ch(c[1]) + 0.0722 * ch(c[2])
def ratio(a, b): x, y = lum(a), lum(b); return (max(x, y) + 0.05) / (min(x, y) + 0.05)

# hard-coded colours used by round-2 screens (fg light, fg dark, background, minimum, use, directions); '@--x' = a token, else a literal
LIT = [('#9A5A08', '#FFC27A', ('mix', '#E08A1E', .16), 4.5, 'form card heading (amber)', 'ABC'),
       ('#B8650A', '#FFC27A', ('mix', '#E08A1E', .16), 3.0, 'form card icon', 'ABC'),
       ('#B8650A', '#FFB35C', ('mix', '#E08A1E', .18), 3.0, 'warning banner icon', 'ABC'),
       ('#8A4C05', '#FFC27A', ('mix', '#E08A1E', .20), 4.5, '"you were sure" tag text', 'ABC'),
       ('#2B1A00', '#2B1A00', ('lit', '#D9822B'), 3.0, 'review-due node icon (B)', 'B'),
       ('#2B1A00', '#2B1A00', ('tok', '--gold', '#E08A1E'), 3.0, 'flag on / gold chip icon', 'ABC'),
       ('#2B1A00', '#2B1A00', ('tok', '--gold', '#E0A400'), 3.0, 'energy cell icon', 'ABC'),
       ('#2A8FBD', '#2A8FBD', ('surf',), 3.0, 'gem icon', 'ABC'), ('#D4501A', '#D4501A', ('surf',), 3.0, 'streak flame icon', 'ABC')]

def main():
    B = []
    for f in sorted(CSS.glob('dir-*.css')): B += list(blocks(f.read_text(encoding='utf-8')))
    rows, fails = [], 0
    for d in 'ABC':
        for th in ('light', 'dark'):
            for st in ('g9', 'bac'):
                V = {}
                for (bd, bt, bs, vs) in B:  # cascade in source order; later + more specific blocks win (same as the CSS)
                    if bd == d and bt in (None, th if th == 'dark' else None) and bs in (None, st): V.update(vs)
                bg = rgba(V.get('--bg', '#fff'))
                if bg is None: continue
                bg = over(bg, (255, 255, 255, 1))
                surf_key = '--solid' if '--solid' in V else '--paper'
                for fg, bk, need, use in PAIRS:
                    bk2 = surf_key if bk == 'SURF' else bk
                    if fg not in V or bk2 not in V: continue
                    b = rgba(V[bk2]); f_ = rgba(V[fg])
                    if b is None or f_ is None: continue
                    b = over(b, over(rgba(V[surf_key]) or bg, bg) if bk2 in ('--ok-bg', '--bad-bg') else bg)
                    r = ratio(over(f_, b), b); ok = r >= need
                    fails += 0 if ok else 1
                    rows.append([d, th, st, fg, bk2, f'{r:.2f}', need, 'PASS' if ok else 'FAIL', use])
                surf = over(rgba(V[surf_key]), bg)
                for fl, fd, bs, need, use, dirs in LIT:
                    if d not in dirs: continue
                    fs = fd if th == 'dark' else fl
                    f_ = rgba(V[fs[1:]]) if fs.startswith('@') else rgba(fs)
                    if bs[0] == 'mix': c = rgba(bs[1]); b = tuple(c[k] * bs[2] + surf[k] * (1 - bs[2]) for k in range(3)) + (1.0,)
                    elif bs[0] == 'lit': b = rgba(bs[1])
                    elif bs[0] == 'tok': b = over(rgba(V.get(bs[1], bs[2])), surf)
                    else: b = surf
                    r = ratio(over(f_, b), b); ok = r >= need; fails += 0 if ok else 1
                    rows.append([d, th, st, fs, str(bs), f'{r:.2f}', need, 'PASS' if ok else 'FAIL', use])
    out = HERE / 'CONTRAST.csv'
    with out.open('w', newline='', encoding='utf-8') as fh:
        w = csv.writer(fh); w.writerow(['direction', 'theme', 'stage', 'fg', 'bg', 'ratio', 'min', 'result', 'use']); w.writerows(rows)
    for r in rows:
        if r[7] == 'FAIL': print('FAIL', *r[:7], r[8])
    print(f'{len(rows)} pairs, {fails} below minimum -> {out.name}')
    return 1 if fails else 0

if __name__ == '__main__': sys.exit(main())
