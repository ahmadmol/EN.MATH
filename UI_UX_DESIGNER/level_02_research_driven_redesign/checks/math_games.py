"""Checks every maths claim in the D02 games (G1 number-line race, G3 fraction ship, G8 error hunter, and the game texts) with sympy.

It reads the DATA JSON straight out of prototypes/app/js/screens-games2.js, so it checks exactly what the screens show:
  - every $...$ maths island in a text that states a relation (=, ≠, ≈, <, >, ≤, ≥, ⇒, a derivative or a limit);
    a chunk written $~...$ is quoted as wrong and must be false;
  - G1: each value, its decimal, its place on the line, the nudge grid, the start position and the trap positions;
  - G3: each target, plank set and the fewest moves (breadth-first search over lay / lift / cut-in-half);
  - G8: each worked solution line by line (every line follows from the one before except the one wrong line),
    the correction, the continuation after it, and that every distractor is really wrong.
Exact reasoning (rationals, simplify, solveset, limit); constants that simplify cannot settle are compared to 50 digits.
Usage: python -I checks/math_games.py   (one line per claim; exit 1 on any failure)
"""
import json
import re
import site
import sys
from pathlib import Path

try:
    import sympy as sp
except ImportError:  # -I hides the user site-packages, where sympy lives on this machine
    sys.path.append(site.getusersitepackages())
    import sympy as sp
from sympy.parsing.sympy_parser import parse_expr, standard_transformations, implicit_multiplication_application, rationalize

HERE = Path(__file__).resolve().parent
JS = Path(sys.argv[1]) if len(sys.argv) > 1 else HERE.parent / 'prototypes' / 'app' / 'js' / 'screens-games2.js'  # optional path: lets a mutated copy prove the checker fails
x = sp.Symbol('x', real=True)
a, b = sp.symbols('a b', positive=True)
n = sp.Symbol('n', integer=True, positive=True)
U = sp.Function('u')(x)
TRANS = standard_transformations + (implicit_multiplication_application, rationalize)
RESULTS = []


def claim(tag, text, ok, note=''):
    RESULTS.append(bool(ok))
    print(f"{'PASS' if ok else 'FAIL'}  {tag:<16} {text}" + (f"   [{note}]" if note else ''))


# ---------- the markup used in the JS ({a/b}, ^{e}, √{x}, |x|, ln, e, ∞, ′) -> sympy ----------
def group(s, i):
    d = 0
    for j in range(i, len(s)):
        if s[j] == '{':
            d += 1
        elif s[j] == '}':
            d -= 1
            if d == 0:
                return s[i + 1:j], j + 1
    raise ValueError('unbalanced braces in ' + s)


def top_slash(g):
    d = 0
    for k, c in enumerate(g):
        if c == '{':
            d += 1
        elif c == '}':
            d -= 1
        elif c == '/' and d == 0:
            return k
    return -1


def to_py(s):
    out, i = [], 0
    while i < len(s):
        c = s[i]
        if c == '^' and s[i + 1:i + 2] == '{':
            g, i = group(s, i + 1)
            out.append('**(' + to_py(g) + ')')
        elif c == '√' and s[i + 1:i + 2] == '{':
            g, i = group(s, i + 1)
            out.append('sqrt(' + to_py(g) + ')')
        elif c == '{':
            g, i = group(s, i)
            k = top_slash(g)
            out.append(f'(({to_py(g[:k])})/({to_py(g[k + 1:])}))' if k >= 0 else '(' + to_py(g) + ')')
        else:
            out.append({'−': '-', '×': '*', '·': '*', '÷': '/', '∞': 'oo', '′': 'P'}.get(c, c))
            i += 1
    r = ''.join(out)
    r = re.sub(r'\|([^|]+)\|', r'Abs(\1)', r)
    r = re.sub(r'\bln\s+([a-z])\b', r'log(\1)', r)
    r = re.sub(r'\bln\(', 'log(', r)
    r = re.sub(r'(?<![A-Za-z])e(?![A-Za-z])', 'E', r)
    return r


def P(s, ctx=None):
    ctx = ctx or {}
    u = ctx.get('u', U)
    loc = {'x': x, 'a': a, 'b': b, 'n': n, 'E': sp.E, 'oo': sp.oo, 'u': u, 'uP': sp.diff(u, x)}
    return parse_expr(to_py(s.strip()), local_dict=loc, transformations=TRANS)


def is_inf(e):
    return e in (sp.oo, -sp.oo, sp.zoo)


def same(p, q):
    """exact equality; constants that simplify cannot settle are compared to 50 digits"""
    p, q = sp.sympify(p), sp.sympify(q)
    if is_inf(p) or is_inf(q):
        return p == q
    d = sp.simplify(p - q)
    if d == 0:
        return True
    if sp.simplify(sp.expand_log(sp.expand(p - q), force=True)) == 0:
        return True
    if not (p - q).free_symbols:
        return abs(sp.N(p - q, 60)) < sp.Float('1e-50')
    return False


def differ(p, q):
    """proof of inequality: a value where they differ (constants: 50 digits)"""
    p, q = sp.sympify(p), sp.sympify(q)
    if is_inf(p) or is_inf(q):
        return p != q
    d = p - q
    if not d.free_symbols:
        return abs(sp.N(d, 60)) > sp.Float('1e-30')
    for x0 in (2, 3, 5, sp.Rational(1, 3), 7):
        v = d.subs(x, x0)
        if v.is_finite and abs(sp.N(v, 30)) > sp.Float('1e-20'):
            return True
    return False


def solset(eq):
    l, r = [P(s) for s in eq.split(' = ')]
    rel = sp.Eq(l, r)
    if rel is sp.true:
        return sp.S.Reals
    if rel is sp.false:
        return sp.S.EmptySet
    return sp.solveset(rel, x, sp.S.Reals)


LIM = re.compile(r'^=?\s*lim_\{x→(.+?)\}\s*(.+?)(?:\s=\s(.+))?$')


def lim_parts(s):
    m = LIM.match(s.strip())
    return P(m.group(1)), P(m.group(2)), (P(m.group(3)) if m.group(3) else None)


# ---------- text chunks: $...$ inside the Arabic and English strings ----------
REL = re.compile(r'\s(=|≠|≈|<|>|≤|≥)\s')
NOTATION = ('f(', 'f′', '⇔', '∈', 'ℝ')
DONE = set()


def decimals(s):
    m = re.search(r'\.(\d+)\s*$', s)
    return len(m.group(1)) if m else 0


def holds(l, op, r, sol=None):
    """one relation, exact. With x free: an identity for all real x, else true at the stated solution."""
    if op == '=':
        if same(l, r):
            return True
        return sol is not None and same(l.subs(x, sol), r.subs(x, sol))
    if op == '≠':
        return differ(l, r)
    rel = {'<': sp.Lt, '>': sp.Gt, '≤': sp.Le, '≥': sp.Ge}[op](l, r)
    if not (l - r).free_symbols:
        return bool(rel)
    return sp.solveset(sp.Not(rel), x, sp.S.Reals) == sp.S.EmptySet


def check_chunk(tag, chunk, sol=None, ctx=None):
    raw = chunk.strip()
    neg = raw.startswith('~')
    c = raw.lstrip('~').strip()
    ctx = ctx if ctx is not None else {}
    key = (tag.split()[0], c, sol, tuple(sorted(ctx.items(), key=str)))
    if re.match(r'^[a-wyz]\s=\s', c):  # u = E: a definition for the rest of this string (both languages state it)
        name, r = c.split(' = ', 1)
        ctx[name] = P(r, ctx)
        if key not in DONE:
            DONE.add(key)
            print(f"DEF   {tag:<16} {c}")
        return
    if key in DONE:
        return
    try:
        if '⇒' in c:  # implication between two conditions on x
            A, B = [s.strip() for s in c.split('⇒')]

            def cond(s):
                l, op, r = REL.split(s)
                return {'<': sp.Lt, '>': sp.Gt, '≤': sp.Le, '≥': sp.Ge, '=': sp.Eq}[op](P(l), P(r))
            ok = sp.solveset(cond(A), x, sp.S.Reals).is_subset(sp.solveset(cond(B), x, sp.S.Reals))
        elif c.startswith('lim_'):
            pt, e, v = lim_parts(c)
            if v is None:
                return
            ok = sp.limit(e, x, pt) == v
        elif re.match(r'^\(.+\)′\s=\s', c):  # (E)′ = R
            l, r = c.split('′ = ', 1)
            ok = same(sp.diff(P(l[1:-1], ctx), x), P(r, ctx))
        elif re.match(r'^[a-wyz]′\s=\s', c):  # u′ = R, with u defined earlier in the same text
            name, r = c.split('′ = ', 1)
            if name not in ctx:
                claim(tag, c, False, f'{name} used before it is defined')
                return
            ok = same(sp.diff(ctx[name], x), P(r, ctx))
        elif any(s in c for s in NOTATION):
            return  # notation such as f(x) = …, f′, x ∈ ℝ: the solution's own lines carry and check these claims
        else:
            parts = REL.split(c)
            if len(parts) < 3:
                return  # a value or a symbol, not a claim
            sides, ops = parts[0::2], parts[1::2]
            vals = [P(s, ctx) for s in sides]
            res, at_sol = [], False
            for i, op in enumerate(ops):
                if op == '≈':
                    d = decimals(sides[i + 1])
                    res.append(abs(sp.N(vals[i], 50) - sp.N(vals[i + 1], 50)) <= sp.Float(0.5 * 10 ** -d) + sp.Float('1e-40'))
                else:
                    res.append(bool(holds(vals[i], op, vals[i + 1], sol)))
                    at_sol = at_sol or (op == '=' and res[-1] and not same(vals[i], vals[i + 1]))
            ok = all(res)
    except Exception as err:  # a chunk the checker cannot read is a failure, not a pass
        claim(tag, c, False, f'unreadable: {type(err).__name__}: {err}')
        return
    DONE.add(key)
    claim(tag, ('quoted wrong: ' if neg else '') + c, (not ok) if neg else ok, f'an equation: true at its solution x = {sol}' if locals().get('at_sol') else '')


def check_text(tag, obj, sol=None):
    """both languages; definitions (u = …) carry to the following chunks of the same string"""
    for lang in ('ar', 'en'):
        ctx = {}
        for ch in re.findall(r'\$([^$]+)\$', obj[lang]):
            check_chunk(tag, ch, sol, ctx)


def walk_texts(tag, node, sol=None):
    if isinstance(node, dict):
        sol = node.get('sol', sol) if isinstance(node.get('sol'), (int, float)) else sol
        if 'ar' in node and 'en' in node and isinstance(node['ar'], str):
            check_text(tag, node, sol)
            return
        for k, v in node.items():
            if k not in ('lines', 'after', 'opts', 'eq', 'v'):
                walk_texts(tag, v, sol)
    elif isinstance(node, list):
        for v in node:
            walk_texts(tag, v, sol)


# ---------- G8: one worked solution ----------
def run_lines(tag, lines, bad, label, only=None):
    """walks the lines in order and prints one claim per line (only one line when `only` is set: the others give context)"""
    F = D = prev = prevset = prevlim = None
    V = []

    def claim(t, text, ok, note=''):
        if only is None or i == only:
            globals()['claim'](t, text, ok, note)

    def print(*args):
        if only is None:
            __builtins__.print(*args) if hasattr(__builtins__, 'print') else __builtins__['print'](*args)
    for i, ln in enumerate(lines):
        k, d = ln['k'], ln['d']
        shown = d if isinstance(d, str) else d['en']
        want = i != bad
        note = 'the wrong line: must NOT follow' if not want else ''
        if k == 'd':
            F = P(d.split(' = ', 1)[1])
            print(f"DEF   {tag:<16} {label} line {i + 1}: {shown}")
            continue
        if k == 'e':
            body = d.lstrip('=').strip()
            val = P(body)
            if d.startswith('='):
                claim(tag, f'{label} line {i + 1}: {shown}', same(prev, val) == want and (want or differ(prev, val)), note)
            else:
                print(f"GIVEN {tag:<16} {label} line {i + 1}: {shown}")
            prev = val
        elif k == 'q':
            ss = solset(d)
            if prevset is None:
                print(f"GIVEN {tag:<16} {label} line {i + 1}: {shown}   (solutions {ss})")
            else:
                claim(tag, f'{label} line {i + 1}: {shown}', (ss == prevset) == want, note or f'solutions {ss}')
            prevset = ss
        elif k == 'n':
            claim(tag, f'{label} line {i + 1}: {shown}', (prevset == sp.S.EmptySet) == want, note)
        elif k == 'p':
            D = P(d.split(' = ', 1)[1])
            claim(tag, f'{label} line {i + 1}: {shown}', same(D, sp.diff(F, x)) == want and (want or differ(D, sp.diff(F, x))), note or f'd/dx = {sp.simplify(sp.diff(F, x))}')
        elif k == 'l':
            pt, e, _ = lim_parts(d)
            if prevlim is None:
                print(f"GIVEN {tag:<16} {label} line {i + 1}: {shown}   (limit {sp.limit(e, x, pt)})")
            else:
                ok = same(e, prevlim[1]) and pt == prevlim[0]
                claim(tag, f'{label} line {i + 1}: {shown}', ok == want, note)
            prevlim = (pt, e)
        elif k == 'v':
            pt, e, v = lim_parts(d)
            V.append(v)
            claim(tag, f'{label} line {i + 1}: {shown}', (sp.limit(e, x, pt) == v) == want, note or f'limit = {sp.limit(e, x, pt)}')
        elif k == 'a':
            dec = decimals(d)
            ok = abs(sp.N(prev, 50) - sp.N(P(d.replace('≈', '')), 50)) <= sp.Float(0.5 * 10 ** -dec)
            claim(tag, f'{label} line {i + 1}: {shown}', ok == want, f'{sp.N(prev, 8)}')
        elif k == 'c':
            ns = {'x': x, 'F': F, 'D': D, 'V': V, 'oo': sp.oo, 'S': sp.S, 'solveset': sp.solveset, 'Interval': sp.Interval,
                  'FiniteSet': sp.FiniteSet, 'is_increasing': sp.is_increasing, 'is_decreasing': sp.is_decreasing}
            ok = bool(eval(ln['py'], {'__builtins__': {}}, ns))
            claim(tag, f'{label} line {i + 1}: {shown}', ok == want, ('follows from the line(s) above: ' if i > bad >= 0 else '') + ln['py'])
        else:
            claim(tag, f'{label} line {i + 1}: unknown kind {k}', False)


def check_solution(stage, s):
    tag = f'G8 {stage} {s["id"]}'
    bad, lines = s['bad'], s['lines']
    walk_texts(tag, {k: v for k, v in s.items() if k in ('q', 'why', 'sol')}, s.get('sol'))
    for o in s.get('opts', []):
        if 'why' in o:
            check_text(tag, o['why'], s.get('sol'))
    if bad < 0:
        claim(tag, 'trap: no wrong line, "no error" is the answer', 'opts' not in s or not s['opts'])
        run_lines(tag, lines, -1, 'as shown')
        return
    oks = [o for o in s['opts'] if o.get('ok')]
    claim(tag, f'exactly one correct option among {len(s["opts"])}', len(oks) == 1)
    run_lines(tag, lines, bad, 'as shown')
    k = lines[bad]['k']
    run_lines(tag, lines[:bad] + [dict(oks[0], k=k)] + s['after'], -1, 'corrected')
    for o in s['opts']:
        if not o.get('ok'):  # only the replaced line is claimed; the lines above give its context
            run_lines(tag, lines[:bad] + [dict(o, k=k)], bad, 'distractor', only=bad)


# ---------- G3: the fewest moves (lay, lift, cut a tray plank in half) ----------
def fewest_moves(target, tray, max_den):
    start = (tuple(sorted(tray)), ())
    seen, frontier, depth = {start}, [start], 0
    while frontier and depth <= 12:
        nxt = []
        for tr, pl in frontier:
            if pl and sum(sp.Rational(1, d) for d in pl) == target:
                return depth, pl
            for d in set(tr):
                t2 = list(tr)
                t2.remove(d)
                moves = [(tuple(sorted(t2)), tuple(sorted(pl + (d,))))]
                if 2 * d <= max_den:
                    moves.append((tuple(sorted(t2 + [2 * d, 2 * d])), pl))
                for m in moves:
                    if m not in seen:
                        seen.add(m)
                        nxt.append(m)
            for d in set(pl):
                p2 = list(pl)
                p2.remove(d)
                m = (tuple(sorted(tr + (d,))), tuple(sorted(p2)))
                if m not in seen:
                    seen.add(m)
                    nxt.append(m)
        frontier, depth = nxt, depth + 1
    return None, None


def main():
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')
    src = JS.read_text(encoding='utf-8')
    m = re.search(r'/\*JSON-BEGIN\*/(.*?)/\*JSON-END\*/', src, re.S)
    data = json.loads(m.group(1))
    tol = data['tol']
    claim('tol', f'exact tolerance {tol["exact"]} < close tolerance {tol["near"]}', tol['exact'] < tol['near'])

    # game texts (intro screens)
    for g, gd in data['games'].items():
        walk_texts(f'{g} text', gd, gd.get('sol'))

    # G1
    nudge = sp.Rational(str(tol['nudge']))
    for i, r in enumerate(data['g1']['rounds'], 1):
        tag = f'G1 round {i}'
        val, lo, hi = P(r['v']), sp.Rational(str(r['lo'])), sp.Rational(str(r['hi']))
        span = hi - lo
        claim(tag, f'{r["v"]} = {sp.nsimplify(val)} and the game uses x = {r["x"]}', abs(sp.N(val, 40) - sp.Float(repr(r['x']), 40)) < sp.Float('1e-12'))
        claim(tag, f'{r["v"]} lies inside the line [{lo}, {hi}]', lo < val < hi)
        mi, ma = sp.Rational(str(r['minor'])), sp.Rational(str(r['major']))
        claim(tag, f'ticks: {mi} divides the span {span} and the major step {ma}', (span / mi).is_integer and (ma / mi).is_integer)
        grid = [k * nudge for k in range(int(sp.ceiling(lo / nudge)), int(sp.floor(hi / nudge)) + 1)]
        err = min(abs(g - val) for g in grid)
        claim(tag, f'exact is reachable with ± {nudge} nudges (best error {sp.N(err, 3)} ≤ {sp.N(tol["exact"] * span, 3)})', err <= sp.Rational(str(tol['exact'])) * span)
        st = sp.Rational(str(r['start']))
        claim(tag, f'the car starts at {st}, not already close', abs(st - val) > sp.Rational(str(tol['near'])) * span and lo <= st <= hi)
        if 'between' in r:
            lb, ub = [sp.Rational(str(v)) for v in r['between']]
            claim(tag, f'{lb} < {r["v"]} < {ub}', lb < val < ub)
        for tr in r.get('traps', []):
            at = sp.Rational(str(tr['at']))
            claim(tag, f'trap {at} (misconception) is on the line and outside the close zone', lo <= at <= hi and abs(at - val) > sp.Rational(str(tol['near'])) * span)
            check_text(tag, tr['why'])
        check_text(tag, r['why'])

    # G3
    md = data['g3']['maxDen']
    for i, lv in enumerate(data['g3']['levels'], 1):
        tag = f'G3 level {i}'
        tg = sp.Rational(*lv['target'])
        claim(tag, f'target {tg} is a fraction of the gap (0 < t ≤ 1)', 0 < tg <= 1)
        best, pieces = fewest_moves(tg, tuple(lv['tray']), md)
        claim(tag, f'tray {["1/%d" % d for d in lv["tray"]]}: fewest moves = {lv["best"]}', best == lv['best'], f'search found {best}: {["1/%d" % d for d in pieces or ()]}')
        lhs, rhs = lv['eq'].split(' = ')
        claim(tag, f'shown solution {lv["eq"]}', same(P(lhs), P(rhs)) and same(P(rhs), tg))
        check_text(tag, lv['after'])

    # G8
    for stage in ('g9', 'bac'):
        sols = data['g8'][stage]
        claim(f'G8 {stage}', f'{len(sols)} solutions (≥ 4), {sum(s["bad"] < 0 for s in sols)} trap(s) with no error', len(sols) >= 4 and any(s['bad'] < 0 for s in sols))
        for s in sols:
            check_solution(stage, s)

    bad = RESULTS.count(False)
    print(f'\n{len(RESULTS)} claims checked: {len(RESULTS) - bad} pass, {bad} fail.')
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
