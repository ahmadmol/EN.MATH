"""Independent SymPy cross-check of the calculus and sequence golden files of :core:math (E03).

Usage: python tools/oracle/calculus_check.py [golden-dir]
Exits non-zero when any expected value in the golden files disagrees with SymPy.
Each file has its own check: derivatives (diff), limits (limit), antiderivatives (diff of the primitive),
definite integrals and areas (integrate), sequences (summation, limit, explicit terms).
"""
import os
import sys

import sympy as sp
from sympy.parsing.sympy_parser import (convert_xor, implicit_multiplication_application, parse_expr,
                                        standard_transformations)

x = sp.Symbol("x", real=True)
n = sp.Symbol("n", integer=True, nonnegative=True)
u = sp.Symbol("u", real=True)
LOCALS = {"x": x, "n": n, "u": u, "e": sp.E, "E": sp.E, "ln": sp.log, "log": sp.log, "abs": sp.Abs, "Abs": sp.Abs,
          "pi": sp.pi, "sqrt": sp.sqrt, "oo": sp.oo, "cbrt": sp.cbrt}
TRANSFORMS = standard_transformations + (convert_xor, implicit_multiplication_application)
POINTS = [sp.Rational(3, 10), sp.Rational(17, 10), sp.Rational(-8, 10), sp.Rational(24, 10), sp.Rational(55, 100),
          sp.Rational(33, 10), sp.Rational(52, 10), sp.Rational(9, 10), sp.Rational(-29, 10), sp.Rational(-145, 100),
          sp.Rational(41, 10), sp.Rational(12, 100), sp.Rational(-37, 100), sp.Rational(71, 100), sp.Rational(63, 10),
          sp.Rational(-53, 10), sp.Rational(86, 10)]


def parse(text):
    """Golden input syntax (our parser's ascii) or SymPy output syntax."""
    t = text.strip().replace("−", "-")
    return parse_expr(t, local_dict=LOCALS, transformations=TRANSFORMS)


def numeric_equal(a, b, var=x, points=POINTS, digits=30):
    agree = 0
    for p in points:
        try:
            va = sp.N(a.subs(var, p), digits)
            vb = sp.N(b.subs(var, p), digits)
        except (ZeroDivisionError, TypeError, ValueError):
            continue
        if not (va.is_real and vb.is_real) or va.has(sp.zoo, sp.nan, sp.oo, -sp.oo) or vb.has(sp.zoo, sp.nan, sp.oo, -sp.oo):
            continue
        if abs(va - vb) > sp.Float(10) ** (-20) * max(1, abs(va)):
            return False
        agree += 1
    return agree >= 3


def same(a, b, var=x):
    try:
        if sp.simplify(a - b) == 0:
            return True
    except Exception:  # noqa: BLE001 - SymPy may fail on exotic forms; the numeric check decides then
        pass
    return numeric_equal(a, b, var)


def rows(path):
    with open(path, encoding="utf-8") as f:
        for i, line in enumerate(f, 1):
            line = line.rstrip("\n").rstrip("\r")
            if not line.strip() or line.startswith("#"):
                continue
            yield i, line.split("\t")


def check_derivatives(path):
    bad = 0
    total = 0
    for i, c in rows(path):
        total += 1
        if c[1] == "UNSUPPORTED":
            continue
        f = parse(c[0])
        d = parse(c[2])
        if not same(sp.diff(f, x), d):
            print(f"{os.path.basename(path)}:{i}: d/dx {c[0]} = {sp.diff(f, x)}, golden says {c[2]}")
            bad += 1
    return total, bad


def report(path, i, text):
    print(f"{os.path.basename(path)}:{i}: {text}")


def check_antiderivatives(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[1] == "UNSUPPORTED":
            continue
        f, big = parse(c[0]), parse(c[2])
        if not same(sp.diff(big, x), f):
            report(path, i, f"d/dx {c[2]} = {sp.diff(big, x)}, not {c[0]}")
            bad += 1
    return total, bad


def check_antiderivative_values(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[3] == "UNSUPPORTED":
            continue
        f, x0, y0, g = parse(c[0]), parse(c[1]), parse(c[2]), parse(c[4])
        if not same(sp.diff(g, x), f) or sp.simplify(g.subs(x, x0) - y0) != 0:
            report(path, i, f"{c[4]} is not the antiderivative of {c[0]} worth {c[2]} at {c[1]}")
            bad += 1
    return total, bad


def continuous_on(f, a, b):
    lo, hi = (a, b) if a <= b else (b, a)
    dom = sp.calculus.util.continuous_domain(f, x, sp.Interval(lo, hi))
    return dom == sp.Interval(lo, hi)


def check_definite_integrals(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        f, a, b = parse(c[0]), parse(c[1]), parse(c[2])
        if c[3] == "UNSUPPORTED":
            if c[4].endswith("integral_not_continuous") and continuous_on(f, a, b):
                report(path, i, f"{c[0]} is continuous on [{c[1]}, {c[2]}], yet refused as not continuous")
                bad += 1
            continue
        want = sp.integrate(f, (x, a, b))
        if sp.N(want - parse(c[4]), 40) != 0 and abs(sp.N(want - parse(c[4]), 40)) > 1e-30:
            report(path, i, f"integral of {c[0]} on [{c[1]}, {c[2]}] is {want}, golden says {c[4]}")
            bad += 1
    return total, bad


def check_areas(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[3] == "UNSUPPORTED":
            continue
        f, a, b = parse(c[0]), parse(c[1]), parse(c[2])
        # Exact: split [a, b] at the roots of f and add the absolute values of the pieces.
        roots = sp.solveset(f, x, sp.Interval.open(a, b))
        if roots is sp.EmptySet:
            roots = []
        elif not isinstance(roots, sp.FiniteSet):
            report(path, i, f"SymPy cannot find the roots of {c[0]} on [{c[1]}, {c[2]}]")
            bad += 1
            continue
        cuts = [a] + sorted(roots, key=lambda r: float(r)) + [b]
        want = sum(sp.Abs(sp.integrate(f, (x, p, q))) for p, q in zip(cuts, cuts[1:]))
        want, got = sp.N(want, 40), sp.N(parse(c[4]), 40)
        if abs(want - got) > 1e-20 * max(1, abs(want)):
            report(path, i, f"area of {c[0]} on [{c[1]}, {c[2]}] is {want}, golden says {c[4]}")
            bad += 1
    return total, bad


def finite(v):
    return v.is_finite and v.is_real


def sympy_limit(f, p, side):
    """oo, -oo, a finite value, 'dne', or None when SymPy cannot decide."""
    def one(d):
        try:
            v = sp.limit(f, x, p, dir=d)
        except (NotImplementedError, ValueError):
            return None
        if v in (sp.oo, -sp.oo) or finite(v):
            return v
        return None
    if p in (sp.oo, -sp.oo):
        return one("-" if p == sp.oo else "+")
    if side == "right":
        return one("+")
    if side == "left":
        return one("-")
    r, l = one("+"), one("-")
    # Defined on one side only (sqrt(-x) at 0): the limit is that side's.
    if f.subs(x, p + sp.Rational(1, 10**6)).is_real is False:
        return l
    if f.subs(x, p - sp.Rational(1, 10**6)).is_real is False:
        return r
    if r is None or l is None:
        return None
    if r == l:
        return r
    return r if finite(r) and finite(l) and sp.simplify(r - l) == 0 else "dne"


def check_limits(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[3] == "UNSUPPORTED":
            continue
        f, side = parse(c[0]), c[2]
        p = {"+oo": sp.oo, "-oo": -sp.oo}.get(c[1]) or parse(c[1])
        want = sympy_limit(f, p, side)
        got = "dne" if c[4] == "dne" else parse(c[4])
        ok = want is not None and (want == got if "dne" in (want, got) else sp.simplify(want - got) == 0 if finite(got) else want == got)
        if not ok:
            report(path, i, f"lim {c[0]} at {c[1]} ({side}) is {want}, golden says {c[4]}")
            bad += 1
    return total, bad


k = sp.Symbol("k", integer=True, nonnegative=True)


def check_seq_terms(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[2] == "UNSUPPORTED":
            continue
        want = parse(c[0]).subs(n, int(c[1]))
        if sp.simplify(want - parse(c[3])) != 0:
            report(path, i, f"u({c[1]}) of {c[0]} is {want}, golden says {c[3]}")
            bad += 1
    return total, bad


def check_seq_recursive(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[4] == "UNSUPPORTED":
            continue
        f, t, first, last = parse(c[0]), parse(c[1]), int(c[2]), int(c[3])
        terms = [t]
        for m in range(first, last):
            terms.append(sp.nsimplify(sp.simplify(f.subs({u: terms[-1], n: m}))))
        got = [parse(s) for s in c[4].split(";")]
        if len(got) != len(terms) or any(sp.simplify(a - b) != 0 for a, b in zip(terms, got)):
            report(path, i, f"terms of u(n+1) = {c[0]} are {terms}, golden says {c[4]}")
            bad += 1
    return total, bad


def kind_of(general, first):
    """'arithmetic', 'geometric' or 'neither' with the difference or ratio, from n ≥ first."""
    d = sp.simplify(general.subs(n, n + 1) - general)
    if not d.has(n):
        return "arithmetic", d
    if general.subs(n, first) != 0:
        q = sp.simplify(general.subs(n, n + 1) / general)
        if not q.has(n):
            return "geometric", q
    return "neither", None


def check_seq_kinds(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[2] == "UNSUPPORTED":
            continue
        g = parse(c[0])
        kind, r = kind_of(g, int(c[1]))
        ok = kind == c[2] and (kind == "neither" or (sp.simplify(r - parse(c[3])) == 0 and sp.simplify(parse(c[4]) - g) == 0))
        if not ok:
            report(path, i, f"{c[0]} is {kind} ({r}), golden says {c[2]} {c[3]}")
            bad += 1
    return total, bad


def check_seq_from_terms(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[2] == "UNSUPPORTED":
            continue
        ts = [parse(s) for s in c[0].split(";")]
        p = int(c[1])
        diffs = {sp.simplify(b - a) for a, b in zip(ts, ts[1:])}
        ratios = {sp.simplify(b / a) for a, b in zip(ts, ts[1:])} if all(t != 0 for t in ts) else set()
        if len(diffs) == 1:
            kind, r = "arithmetic", diffs.pop()
        elif len(ratios) == 1:
            kind, r = "geometric", ratios.pop()
        else:
            kind, r = "neither", None
        ok = kind == c[2]
        if ok and kind != "neither":
            g = parse(c[4])
            ok = sp.simplify(r - parse(c[3])) == 0 and all(sp.simplify(g.subs(n, p + j) - t) == 0 for j, t in enumerate(ts))
        if not ok:
            report(path, i, f"terms {c[0]} are {kind} ({r}), golden says {c[2]} {c[3]} {c[4] if len(c) > 4 else ''}")
            bad += 1
    return total, bad


def check_seq_sums(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[3] == "UNSUPPORTED":
            continue
        want = sp.summation(parse(c[0]).subs(n, k), (k, int(c[1]), parse(c[2])))
        got = parse(c[4])
        if sp.simplify(want - got) != 0 and not all(sp.simplify((want - got).subs(n, m)) == 0 for m in range(1, 25)):
            report(path, i, f"sum of {c[0]} from {c[1]} to {c[2]} is {want}, golden says {c[4]}")
            bad += 1
    return total, bad


def check_seq_limits(path):
    bad = total = 0
    m = sp.Symbol("m", integer=True, positive=True)
    for i, c in rows(path):
        total += 1
        if c[1] == "UNSUPPORTED":
            continue
        g = parse(c[0])
        even, odd = sp.limit(g.subs(n, 2 * m), m, sp.oo), sp.limit(g.subs(n, 2 * m + 1), m, sp.oo)
        def good(v):
            return v in (sp.oo, -sp.oo) or finite(v)
        want = even if good(even) and good(odd) and (even == odd if not finite(even) else sp.simplify(even - odd) == 0) else "dne"
        got = "dne" if c[2] == "dne" else parse(c[2])
        ok = want == got if "dne" in (want, got) else (sp.simplify(want - got) == 0 if finite(got) else want == got)
        if not ok:
            report(path, i, f"lim {c[0]} is {want}, golden says {c[2]}")
            bad += 1
    return total, bad


def check_seq_monotonicity(path):
    bad = total = 0
    for i, c in rows(path):
        total += 1
        if c[2] == "UNSUPPORTED":
            continue
        g = parse(c[0])
        d = sp.simplify(g.subs(n, n + 1) - g)
        signs = {sp.sign(d.subs(n, m)) for m in list(range(int(c[1]), int(c[1]) + 200)) + [10**4, 10**6]}
        kind = {frozenset({1}): "increasing", frozenset({-1}): "decreasing", frozenset({0}): "constant"}.get(frozenset(signs), "mixed")
        if kind != c[2]:
            report(path, i, f"{c[0]} from n = {c[1]} is {kind}, golden says {c[2]}")
            bad += 1
    return total, bad


CHECKS = {
    "derivatives.tsv": check_derivatives,
    "antiderivatives.tsv": check_antiderivatives,
    "antiderivative_values.tsv": check_antiderivative_values,
    "definite_integrals.tsv": check_definite_integrals,
    "areas.tsv": check_areas,
    "limits.tsv": check_limits,
    "seq_terms.tsv": check_seq_terms,
    "seq_recursive.tsv": check_seq_recursive,
    "seq_kinds.tsv": check_seq_kinds,
    "seq_from_terms.tsv": check_seq_from_terms,
    "seq_sums.tsv": check_seq_sums,
    "seq_limits.tsv": check_seq_limits,
    "seq_monotonicity.tsv": check_seq_monotonicity,
}


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "..", "core", "math", "src",
                                                               "test", "resources", "golden", "calculus")
    bad_total = 0
    for name, check in CHECKS.items():
        path = os.path.join(root, name)
        if not os.path.exists(path):
            print(f"missing {name}")
            bad_total += 1
            continue
        total, bad = check(path)
        print(f"{name}: {total} cases, {bad} disagree with SymPy")
        bad_total += bad
    sys.exit(1 if bad_total else 0)


if __name__ == "__main__":
    main()
