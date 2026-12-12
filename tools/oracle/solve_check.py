"""Independent check of the solver golden cases with SymPy (E03, area `solve`).

Reads every `*.tsv` under the given directory (default: core/math/src/test/resources/golden/solve), columns
`input`, `method`, `expected`. Each input (an equation, an inequality or a system, in the app's syntax) is solved
with SymPy (`solveset` over the reals, `linsolve` for systems) and compared with the expected answer as the app
prints it (`{−1, 3/2}`, `]−∞, 2] ∪ ]3, +∞[`, `ℝ`, `∅`, `(1, 2)`, `∞` for infinitely many solutions of a system).
Rows whose expected answer is `UNSUPPORTED …` are counted, not checked.

Exits with status 1 when any answer differs or SymPy cannot decide. Usage:
    python tools/oracle/solve_check.py [dir]
"""
import os
import re
import sys

import sympy as sp
from sympy.calculus.util import continuous_domain
from sympy.parsing.sympy_parser import (convert_xor, implicit_multiplication_application, parse_expr, rationalize,
                                        standard_transformations)

TRANSFORMS = standard_transformations + (implicit_multiplication_application, convert_xor, rationalize)
X, Y, Z, T, A, B = sp.symbols('x y z t a b', real=True)
LOCALS = {'x': X, 'y': Y, 'z': Z, 't': T, 'a': A, 'b': B, 'e': sp.E, 'E': sp.E, 'ln': sp.log, 'pi': sp.pi, 'sqrt': sp.sqrt,
          'Abs': sp.Abs, 'oo': sp.oo}
SUPERSCRIPTS = {'⁰': '0', '¹': '1', '²': '2', '³': '3', '⁴': '4', '⁵': '5', '⁶': '6', '⁷': '7', '⁸': '8', '⁹': '9'}
TOL = sp.Rational(1, 10**25)


def to_sympy_text(s):
    s = s.replace('−', '-').replace('·', '*').replace('×', '*').replace('π', 'pi')
    s = re.sub(r'\|([^|]+)\|', r'Abs(\1)', s)
    s = re.sub(r'(?<![0-9.])0x', '0*x', s)
    s = re.sub(r'√(\d+)', r'sqrt(\1)', s)
    s = s.replace('√(', 'sqrt(')
    s = re.sub('[⁰¹²³⁴⁵⁶⁷⁸⁹]+', lambda m: '**' + ''.join(SUPERSCRIPTS[c] for c in m.group(0)), s)
    return s


def expr(s):
    return parse_expr(to_sympy_text(s), local_dict=LOCALS, transformations=TRANSFORMS)


def relation(s):
    s = s.replace('≤', '<=').replace('≥', '>=').replace('≠', '!=')
    for op in ['<=', '>=', '!=', '<', '>', '=']:
        if op in s:
            l, r = s.split(op, 1)
            return expr(l), op, expr(r)
    raise ValueError('no relation in ' + s)


def domain(e, v):
    """Where e is defined over the reals (denominators, logarithms); SymPy's solveset does not always apply it."""
    return continuous_domain(e, v, sp.S.Reals)


def written_forbidden(text, v):
    """Zeros of the denominators as written: SymPy cancels (x - 1)/(x - 1) to 1 while parsing, the forbidden value stays."""
    s = text.replace('≤', '<=').replace('≥', '>=').replace('≠', '!=')
    for op in ['<=', '>=', '!=', '<', '>', '=']:
        s = s.replace(op, '|')
    out = sp.S.EmptySet
    for side in s.split('|'):
        try:
            e = parse_expr(to_sympy_text(side), local_dict=LOCALS, transformations=TRANSFORMS, evaluate=False)
        except Exception:
            continue
        for node in sp.preorder_traversal(e):
            if isinstance(node, sp.Pow) and node.exp.is_number and node.exp.is_negative and node.base.has(v):
                zeros = sp.solveset(node.base, v, sp.S.Reals)
                if isinstance(zeros, sp.FiniteSet):
                    out = sp.Union(out, zeros)
    return out


def solve_one(text):
    l, op, r = relation(text)
    syms = sorted(l.free_symbols | r.free_symbols, key=lambda v: v.name)
    if len(syms) > 1:
        raise ValueError('one unknown expected')
    v = syms[0] if syms else X  # `0x = 5`: SymPy has already removed x
    dom = sp.Complement(sp.Intersection(domain(l, v), domain(r, v)), written_forbidden(text, v))
    if op in ('=', '!='):
        if sp.simplify(l - r) == 0:
            eq = dom
        else:
            eq = sp.Intersection(sp.solveset(sp.Eq(l, r), v, sp.S.Reals), dom)
        return eq if op == '=' else sp.Complement(dom, eq)
    rel = {'<': sp.Lt, '<=': sp.Le, '>': sp.Gt, '>=': sp.Ge}[op](l, r)
    return sp.Intersection(sp.solveset(rel, v, sp.S.Reals), dom)


def solve_system(text):
    eqs = []
    for part in text.split(';'):
        l, op, r = relation(part)
        assert op == '='
        eqs.append(sp.Eq(l, r))
    syms = sorted(set().union(*[e.free_symbols for e in eqs]), key=lambda v: v.name)
    sol = sp.linsolve(eqs, syms)
    if sol == sp.S.EmptySet:
        return 'none'
    pts = list(sol)
    if any(any(sp.sympify(c).free_symbols for c in p) for p in pts):
        return 'infinite'
    return [tuple(sp.nsimplify(c) for c in p) for p in pts]


# ---- sets as sorted (lo, hi, lo_closed, hi_closed) pieces with numeric ends ----

def num(v):
    if v in (sp.oo, -sp.oo):
        return v
    return sp.N(v, 50)


def parts(s):
    if s == sp.S.EmptySet:
        return []
    if s == sp.S.Reals:
        return [(-sp.oo, sp.oo, False, False)]
    if isinstance(s, sp.FiniteSet):
        return [(num(p), num(p), True, True) for p in s]
    if isinstance(s, sp.Interval):
        return [(num(s.start), num(s.end), not s.left_open, not s.right_open)]
    if isinstance(s, sp.Union):
        out = []
        for a in s.args:
            out += parts(a)
        return out
    if isinstance(s, sp.Complement) and isinstance(s.args[1], sp.FiniteSet):
        out = parts(s.args[0])
        for p in s.args[1]:
            pv = num(p)
            nxt = []
            for lo, hi, lc, hc in out:
                if lo < pv < hi:
                    nxt += [(lo, pv, lc, False), (pv, hi, False, hc)]
                elif abs(lo - pv) < TOL and lc and lo != hi:
                    nxt.append((lo, hi, False, hc))
                elif abs(hi - pv) < TOL and hc and lo != hi:
                    nxt.append((lo, hi, lc, False))
                elif lo == hi and abs(lo - pv) < TOL:
                    continue
                else:
                    nxt.append((lo, hi, lc, hc))
            out = nxt
        return out
    raise ValueError('cannot read the set ' + str(s))


def same(a, b):
    if a in (sp.oo, -sp.oo) or b in (sp.oo, -sp.oo):
        return a == b
    return abs(a - b) < TOL


def normalize(ps):
    ps = sorted(ps, key=lambda p: (float(p[0]) if p[0] not in (sp.oo, -sp.oo) else (-1e308 if p[0] == -sp.oo else 1e308), not p[2]))
    out = []
    for p in ps:
        if out:
            lo, hi, lc, hc = out[-1]
            touches = hi == sp.oo or (p[0] != -sp.oo and (p[0] < hi and not same(p[0], hi) or same(p[0], hi) and (hc or p[2])))
            if touches:
                if p[1] == sp.oo or (hi != sp.oo and p[1] > hi and not same(p[1], hi)):
                    out[-1] = (lo, p[1], lc, p[3])
                elif same(p[1], hi):
                    out[-1] = (lo, hi, lc, hc or p[3])
                continue
        out.append(p)
    return out


def equal_sets(a, b):
    pa, pb = normalize(parts(a)), normalize(parts(b))
    if len(pa) != len(pb):
        return False
    return all(same(x[0], y[0]) and same(x[1], y[1]) and x[2] == y[2] and x[3] == y[3] for x, y in zip(pa, pb))


def split_top(s, sep):
    out, depth, cur, i = [], 0, '', 0
    while i < len(s):
        if s.startswith(sep, i) and depth == 0:
            out.append(cur)
            cur = ''
            i += len(sep)
            continue
        c = s[i]
        if c in '({':
            depth += 1
        elif c in ')}':
            depth -= 1
        cur += c
        i += 1
    out.append(cur)
    return out


def bound(t):
    t = t.strip()
    if t in ('−∞', '-∞'):
        return -sp.oo
    if t in ('+∞', '∞'):
        return sp.oo
    return expr(t)


def expected_set(text):
    text = text.strip()
    if text == '∅':
        return sp.S.EmptySet
    if text == 'ℝ':
        return sp.S.Reals
    pieces = []
    for piece in split_top(text, ' ∪ '):
        piece = piece.strip()
        if piece.startswith('{'):
            pieces.append(sp.FiniteSet(*[expr(e) for e in split_top(piece[1:-1], ', ')]))
        else:
            lo, hi = split_top(piece[1:-1], ', ')
            pieces.append(sp.Interval(bound(lo), bound(hi), piece[0] == ']', piece[-1] == '['))
    return sp.Union(*pieces)


def check_row(inp, expected):
    if ';' in inp:
        got = solve_system(inp)
        if expected == '∞':
            return got == 'infinite', got
        if expected == '∅':
            return got == 'none', got
        want = tuple(expr(e) for e in split_top(expected.strip()[1:-1], ', '))
        return isinstance(got, list) and len(got) == 1 and all(sp.simplify(a - b) == 0 for a, b in zip(got[0], want)), got
    got = solve_one(inp)
    if isinstance(got, sp.ConditionSet):
        return False, got
    return equal_sets(got, expected_set(expected)), got


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join('core', 'math', 'src', 'test', 'resources', 'golden', 'solve')
    total = checked = unsupported = 0
    failures = []
    for name in sorted(os.listdir(root)):
        if not name.endswith('.tsv'):
            continue
        with open(os.path.join(root, name), encoding='utf-8') as f:
            for n, line in enumerate(f, 1):
                line = line.rstrip('\n')
                if not line or line.startswith('#'):
                    continue
                inp, method, expected = line.split('\t')
                total += 1
                if expected.startswith('UNSUPPORTED'):
                    unsupported += 1
                    continue
                try:
                    ok, got = check_row(inp, expected)
                except Exception as e:  # noqa: BLE001 - any failure of the oracle is a mismatch to look at
                    ok, got = False, 'error: %r' % e
                checked += 1
                if not ok:
                    failures.append('%s:%d %s [%s]: expected %s, SymPy %s' % (name, n, inp, method, expected, got))
    for f in failures:
        print('MISMATCH', f)
    print('solve oracle: %d cases, %d checked with SymPy %s, %d declared unsupported, %d mismatches'
          % (total, checked, sp.__version__, unsupported, len(failures)))
    return 1 if failures else 0


if __name__ == '__main__':
    sys.exit(main())
