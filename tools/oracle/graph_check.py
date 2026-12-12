"""SymPy oracle for the function-study golden files (E03, package graph).

Reads core/math/src/test/resources/golden/graph/*.tsv and checks every row independently with SymPy and mpmath:
- domain: equals sympy.calculus.util.continuous_domain (intersected with the study interval), confirmed by sampling;
- table: every value f(a) and every limit (at ±oo, a⁻, a⁺) is recomputed with sympy.limit / subs; f'=0 and
  f'=undef marks are recomputed from one-sided limits of f'; the sign written on each interval is checked on a dense
  grid of f' values (so a missing critical point fails); max / min follow from the signs; `out` intervals are outside
  the domain; the critical points equal solveset(f' = 0) when SymPy returns a finite set;
- asymptotes: vertical at the points where a one-sided limit is infinite, horizontal / oblique from limit(f), limit(f/x)
  and limit(f − a·x) at each infinite end, none when f is itself that line;
- intercepts: f(0), and the zeros of f (solveset when finite, otherwise sign changes of f on a grid);
- inflections: listed points have f'' changing sign with a tangent; every sign change of f'' on a grid is listed;
- status: `exact` rows contain no approximate value (~), `approx` rows contain at least one.
Unsupported rows are checked for their reason (free symbol, factorial, empty domain, periodic without interval).
The input is translated to SymPy syntax here, independently of the Kotlin parser; the `sympy` column overrides it.
Exit status 1 on any mismatch.

Usage: python tools/oracle/graph_check.py
"""
import pathlib
import re
import sys

import mpmath
import sympy as sp
from sympy.calculus.util import continuous_domain
from sympy.parsing.sympy_parser import (
    convert_xor,
    implicit_multiplication_application,
    parse_expr,
    rationalize,
    standard_transformations,
)

ROOT = pathlib.Path(__file__).resolve().parents[2]
GOLDEN = ROOT / "core" / "math" / "src" / "test" / "resources" / "golden" / "graph"
TRANSFORMS = standard_transformations + (rationalize, convert_xor, implicit_multiplication_application)
X = sp.Symbol("x")
LOCAL = {"e": sp.E, "E": sp.E, "pi": sp.pi, "ln": sp.log, "log": sp.log, "sqrt": sp.sqrt, "abs": sp.Abs, "x": X, "oo": sp.oo}
mpmath.mp.dps = 40
TOL = 1e-6


def translate(text):
    t = text.replace("π", "pi").replace("−", "-")
    t = re.sub(r"\|([^|]*)\|", r"Abs(\1)", t)
    t = re.sub(r"(?<![A-Za-z])e(?![A-Za-z])", "E", t)
    return t


def parse(text):
    return parse_expr(translate(text), local_dict=dict(LOCAL), transformations=TRANSFORMS)


def value(sig):
    """A value of a signature: exact SymPy expression, or ('~', float) for an approximate one."""
    sig = sig.strip()
    if sig.startswith("~"):
        return ("~", float(sig[1:]))
    if sig == "+oo":
        return sp.oo
    if sig == "-oo":
        return -sp.oo
    return sp.sympify(sig, locals={"E": sp.E, "pi": sp.pi, "log": sp.log})


def num(v):
    if isinstance(v, tuple):
        return v[1]
    return float(sp.N(v, 30))


def same(a, b):
    """a (signature value) equals b (SymPy value)."""
    if isinstance(a, tuple):
        try:
            return abs(a[1] - float(sp.N(b, 30))) <= TOL * max(1.0, abs(a[1]))
        except (TypeError, ValueError):
            return False
    if a in (sp.oo, -sp.oo) or b in (sp.oo, -sp.oo, sp.zoo, sp.nan):
        return a == b
    try:
        d = sp.N(a - b, 50)
        return d.is_number and abs(complex(d)) < 1e-30
    except (TypeError, ValueError):
        return False


def parse_domain(sig):
    if sig == "R":
        return sp.S.Reals
    if sig == "EMPTY":
        return sp.S.EmptySet
    parts = []
    for p in sig.split(" U "):
        if p.startswith("{"):
            parts.append(sp.FiniteSet(*[value(v) for v in p[1:-1].split(";")]))
            continue
        lo_open = p[0] == "]"
        hi_open = p[-1] == "["
        lo, hi = p[1:-1].split(",")
        parts.append(sp.Interval(value(lo), value(hi), lo_open, hi_open))
    return sp.Union(*parts)


class Row:
    def __init__(self, file, line, cells):
        self.file, self.line, self.cells = file, line, cells

    def __getitem__(self, k):
        return self.cells.get(k, "")


def rows():
    for path in sorted(GOLDEN.glob("*.tsv")):
        header = None
        for n, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if not line.strip() or line.startswith("#"):
                continue
            cells = line.split("\t")
            if header is None:
                header = cells
                continue
            yield Row(path.name, n, dict(zip(header, cells + [""] * (len(header) - len(cells)))))


class Checker:
    def __init__(self, row):
        self.row = row
        self.errors = []
        self.f = parse(row["sympy"] or row["function"]) if not row["sympy"].startswith("check:") else None
        self.smooth = self.f.replace(sp.Abs, lambda a: sp.sqrt(a**2))
        self.d1 = sp.diff(self.smooth, X)
        self.d2 = sp.diff(self.d1, X)
        self.fn = sp.lambdify(X, self.f, "mpmath")
        self.d1n = sp.lambdify(X, self.d1, "mpmath")
        self.d2n = sp.lambdify(X, self.d2, "mpmath")
        on = row["on"]
        self.window = None
        if on and on != "-":
            a, b = on.split(",")
            self.window = (parse(a), parse(b))

    def fail(self, what):
        self.errors.append(what)

    @staticmethod
    def real(fun, x):
        try:
            y = fun(mpmath.mpf(x))
        except (ZeroDivisionError, ValueError, OverflowError, TypeError):
            return None
        if isinstance(y, mpmath.mpc):
            if abs(y.imag) > 1e-30 * max(1, abs(y.real)):
                return None
            y = y.real
        if not mpmath.isfinite(y):
            return None
        return y

    def in_domain(self, x):
        if self.window and not (num(self.window[0]) - 1e-12 <= x <= num(self.window[1]) + 1e-12):
            return False
        return self.real(self.fn, x) is not None

    def limit(self, expr, at, direction=None):
        try:
            if direction:
                return sp.limit(expr, X, at, direction)
            return sp.limit(expr, X, at)
        except (NotImplementedError, ValueError, TypeError):
            return None

    # ---- domain
    def check_domain(self, dom):
        base = sp.S.Reals if not self.window else sp.Interval(*self.window)
        try:
            expected = continuous_domain(self.f, X, base)
        except (NotImplementedError, ValueError, TypeError):
            expected = None
        if expected is not None and not isinstance(expected, sp.ConditionSet):
            if sp.simplify(sp.Complement(expected, dom)) != sp.S.EmptySet or sp.simplify(sp.Complement(dom, expected)) != sp.S.EmptySet:
                self.fail(f"domain {dom} but SymPy gives {expected}")
        lo, hi = (-50.0, 50.0) if not self.window else (num(self.window[0]), num(self.window[1]))
        for i in range(1, 1000):
            x = lo + (hi - lo) * i / 1000 + 1e-7
            if self.in_domain(x) != bool(dom.contains(sp.Float(x, 30))):
                self.fail(f"domain {dom} disagrees with sampling at x = {x}")
                return

    # ---- table
    def check_table(self, sig, dom):
        parts = sig.split(" | ")
        cols, ints = parts[0::2], parts[1::2]
        parsed = []
        for c in cols:
            head, _, rest = c.partition(": ")
            xv = value(head[2:])
            items = {}
            for it in re.split(r" (?=f=|f'=|lim[-+]?=|max\b|min\b)", rest):
                k, _, v = it.partition("=")
                items[k] = v
            parsed.append((xv, items))
        xs = [num(xv) if xv not in (sp.oo, -sp.oo) else (float("inf") if xv == sp.oo else float("-inf")) for xv, _ in parsed]
        if xs != sorted(xs):
            self.fail("table columns are not in increasing order")
        for (xv, items) in parsed:
            if xv in (sp.oo, -sp.oo):
                lim = self.limit(self.f, xv)
                if "lim" not in items or lim is None or not same(value(items["lim"]), lim):
                    self.fail(f"limit at {xv}: table {items.get('lim')} SymPy {lim}")
                continue
            exact_x = xv if not isinstance(xv, tuple) else None
            if "f" in items:
                if not self.in_domain(num(xv)):
                    self.fail(f"f({xv}) given but x is outside the domain")
                y = self.f.subs(X, exact_x) if exact_x is not None else sp.Float(self.real(self.fn, xv[1]), 30)
                if not same(value(items["f"]), y):
                    self.fail(f"f({xv}) = {items['f']} but SymPy {sp.simplify(y)}")
                self.check_mark(xv, exact_x, items.get("f'"), dom)
            for side, key in (("-", "lim-"), ("+", "lim+")):
                if key in items:
                    if exact_x is None:
                        self.fail(f"one-sided limit at approximate x {xv}")
                        continue
                    lim = self.limit(self.f, exact_x, side)
                    if lim is None or not same(value(items[key]), lim):
                        self.fail(f"limit at {xv}{side}: table {items[key]} SymPy {lim}")
        for i, s in enumerate(ints):
            self.check_interval(xs[i], xs[i + 1], s)
        for i, (xv, items) in enumerate(parsed):
            if xv in (sp.oo, -sp.oo) or "f" not in items:
                continue
            left = ints[i - 1] if i > 0 else None
            right = ints[i] if i < len(ints) else None
            want = "max" if (left, right) == ("+", "-") else "min" if (left, right) == ("-", "+") else None
            have = "max" if "max" in items else "min" if "min" in items else None
            if want != have:
                self.fail(f"extremum at {xv}: table {have}, signs give {want}")
        # Critical points against solveset when SymPy returns a finite set.
        zeros = [num(xv) for xv, it in parsed if it.get("f'") == "0" and xv not in (sp.oo, -sp.oo)]
        try:
            sol = sp.solveset(self.d1, X, dom)
        except (NotImplementedError, ValueError, TypeError):
            sol = None
        if isinstance(sol, sp.FiniteSet):
            # Zeros of f' strictly inside the domain (end points carry their own mark).
            inside = [float(sp.N(s, 30)) for s in sol if s.is_real and self.interior(float(sp.N(s, 30)), dom)]
            listed = [z for z in zeros if self.interior(z, dom)]
            if not match(inside, listed):
                self.fail(f"critical points {listed} but solveset gives {inside}")

    def interior(self, x, dom):
        eps = 1e-9 * max(1.0, abs(x))
        return bool(dom.contains(sp.Float(x - eps, 30))) and bool(dom.contains(sp.Float(x + eps, 30)))

    def derivative_at(self, exact_x, xv):
        """f'(a) from one-sided limits of f' where f is defined on that side; None if not differentiable."""
        a = exact_x if exact_x is not None else sp.Float(xv[1], 30)
        x0 = num(xv) if isinstance(xv, tuple) else float(sp.N(a, 30))
        eps = 1e-7 * max(1.0, abs(x0))
        values = []
        for side, probe in (("-", x0 - eps), ("+", x0 + eps)):
            if not self.in_domain(probe):
                continue
            if exact_x is None:
                d = self.real(self.d1n, probe)
                values.append(sp.Float(d, 30) if d is not None else sp.oo)
                continue
            lim = self.limit(self.d1, a, side)
            values.append(lim if lim is not None else sp.nan)
        if not values or any(v in (sp.oo, -sp.oo, sp.zoo, sp.nan) or v is None for v in values):
            return None
        if len(values) == 2:
            if exact_x is None:
                if abs(num(values[0]) - num(values[1])) > 1e-4 * max(1.0, abs(num(values[0]))):
                    return None
            elif not same(values[0], values[1]):
                return None
        return values[0]

    def check_mark(self, xv, exact_x, mark, dom):
        d = self.derivative_at(exact_x, xv)
        if mark == "undef":
            if d is not None:
                self.fail(f"f'({xv}) marked undefined but SymPy gives {d}")
        elif mark == "0":
            if d is None or not (same(sp.Integer(0), d) if exact_x is not None else abs(num(d)) < 1e-6):
                self.fail(f"f'({xv}) marked 0 but SymPy gives {d}")
        else:
            if d is None:
                self.fail(f"f'({xv}) has no mark but f is not differentiable there")
            elif exact_x is not None and same(sp.Integer(0), d):
                self.fail(f"f'({xv}) = 0 is not marked")

    def grid(self, lo, hi, n=600):
        a = max(lo, -1e4)
        b = min(hi, 1e4)
        pts = []
        if lo == float("-inf"):
            pts += [-1e4, -3e3, -1e3, -300.0]
            a = max(a, -200.0)
        if hi == float("inf"):
            pts += [300.0, 1e3, 3e3, 1e4]
            b = min(b, 200.0)
        if a < b:
            pts += [a + (b - a) * (i + 0.5) / n for i in range(n)]
        return [p for p in pts if lo < p < hi]

    def check_interval(self, lo, hi, s):
        pts = self.grid(lo, hi)
        if s == "out":
            if any(self.in_domain(p) for p in pts):
                self.fail(f"interval ({lo}, {hi}) marked out of the domain but f is defined there")
            return
        want = {"+": 1, "-": -1, "0": 0}[s]
        for p in pts:
            if not self.in_domain(p):
                self.fail(f"interval ({lo}, {hi}) contains x = {p} outside the domain")
                return
            d = self.real(self.d1n, p)
            if d is None:
                continue
            scale = max(1, abs(self.real(self.fn, p) or 1))
            sign = 0 if abs(d) < 1e-25 * scale else (1 if d > 0 else -1)
            if want == 0 and abs(d) > 1e-20 * scale or want != 0 and sign == -want:
                self.fail(f"f'({p}) = {mpmath.nstr(d, 8)} on an interval marked {s} ({lo}, {hi})")
                return

    # ---- asymptotes
    def check_asymptotes(self, sig, dom):
        listed = set() if sig == "-" else set(a.strip() for a in sig.split(";"))
        expected = set()
        boundary = sorted(set(b for b in dom.boundary if b.is_finite), key=lambda b: float(sp.N(b))) if dom != sp.S.Reals else []
        for a in boundary:
            for side in ("-", "+"):
                probe = float(sp.N(a)) + (1e-9 if side == "+" else -1e-9) * max(1, abs(float(sp.N(a))))
                if not self.in_domain(probe):
                    continue
                lim = self.limit(self.f, a, side)
                if lim in (sp.oo, -sp.oo):
                    expected.add(("V", a))
        lo_inf = dom.inf == -sp.oo
        hi_inf = dom.sup == sp.oo
        for at, name, ok in ((-sp.oo, "-", lo_inf), (sp.oo, "+", hi_inf)):
            if not ok:
                continue
            lim = self.limit(self.f, at)
            if lim is not None and lim.is_finite:
                if sp.simplify(self.f - lim) != 0:
                    expected.add(("H" + name, lim))
            elif lim in (sp.oo, -sp.oo):
                a = self.limit(self.f / X, at)
                if a is not None and a.is_finite and a != 0:
                    b = self.limit(self.f - a * X, at)
                    gap = self.f - a * X - b
                    # |x| lies on y = x for x > 0: a line the curve coincides with near infinity is not an asymptote.
                    sgn = 1 if name == "+" else -1
                    on_line = all(sp.simplify(gap.subs(X, sgn * 10**k)) == 0 for k in range(3, 9))
                    if b is not None and b.is_finite and sp.simplify(gap) != 0 and not on_line:
                        expected.add(("O" + name, (a, b)))
        got = set()
        for item in listed:
            kind, _, rest = item.partition(":")
            if kind == "V":
                got.add(("V", value(rest)))
            elif kind.startswith("H"):
                got.add((kind, value(rest)))
            else:
                a, b = rest.split(",")
                got.add((kind, (value(a), value(b))))

        def key(t):
            kind, v = t
            if isinstance(v, tuple):
                return (kind, round(num(v[0]), 9), round(num(v[1]), 9))
            return (kind, round(num(v), 9))

        if set(map(key, expected)) != set(map(key, got)):
            self.fail(f"asymptotes {sorted(map(key, got))} but SymPy gives {sorted(map(key, expected))}")
        for kind, v in got:
            ref = next((e for e in expected if key(e) == key((kind, v))), None)
            if ref is not None and not isinstance(v, tuple) and not same(v, ref[1]):
                self.fail(f"asymptote {kind} value {v} is not exactly {ref[1]}")

    # ---- intercepts
    def check_intercepts(self, sig, dom):
        y_part, x_part = [p.strip() for p in sig.split(";")]
        y_sig = y_part[2:]
        if bool(dom.contains(0)):
            if y_sig == "-" or not same(value(y_sig), self.f.subs(X, 0)):
                self.fail(f"y-intercept {y_sig} but f(0) = {sp.simplify(self.f.subs(X, 0))}")
        elif y_sig != "-":
            self.fail(f"y-intercept {y_sig} but 0 is outside the domain")
        xs = [] if x_part[2:] == "-" else [value(v) for v in x_part[2:].split("|")]
        for v in xs:
            y = self.f.subs(X, v) if not isinstance(v, tuple) else sp.Float(self.real(self.fn, v[1]) or 1, 30)
            if not same(sp.Integer(0), y) and not (isinstance(v, tuple) and abs(num(y)) < 1e-6):
                self.fail(f"x-intercept {v} but f there is {y}")
        try:
            sol = sp.solveset(self.f, X, dom)
        except (NotImplementedError, ValueError, TypeError):
            sol = None
        if isinstance(sol, sp.FiniteSet):
            expected = [float(sp.N(s, 30)) for s in sol if s.is_real and bool(dom.contains(s))]
        else:
            expected = [z for z in self.scan_zeros(self.fn, dom) if bool(dom.contains(sp.Float(z, 30)))]
        if not match(expected, [num(v) for v in xs]):
            self.fail(f"x-intercepts {[num(v) for v in xs]} but SymPy gives {expected}")

    def scan_zeros(self, fun, dom):
        lo, hi = (-100.0, 100.0) if not self.window else (num(self.window[0]), num(self.window[1]))
        n = 20000
        out = []
        prev = None
        for i in range(n + 1):
            x = lo + (hi - lo) * i / n
            y = self.real(fun, x) if self.in_domain(x) else None
            if y is not None and y == 0:
                out.append(x)
            elif y is not None and prev is not None and prev[1] != 0 and (prev[1] < 0) != (y < 0):
                a, b = prev[0], x
                for _ in range(80):
                    m = (a + b) / 2
                    ym = self.real(fun, m)
                    if ym is None:
                        break
                    if (ym < 0) == (prev[1] < 0):
                        a = m
                    else:
                        b = m
                r = (a + b) / 2
                if abs(self.real(fun, r) or 1) < 1e-8:
                    out.append(r)
            prev = (x, y) if y is not None else None
        return out

    # ---- inflections
    def check_inflections(self, sig, dom, table_sig):
        listed = [] if sig == "-" else [tuple(value(v) for v in p.split(",")) for p in sig.split("|")]
        for xv, yv in listed:
            x0 = num(xv)
            if not self.in_domain(x0):
                self.fail(f"inflection {xv} outside the domain")
                continue
            y = self.f.subs(X, xv) if not isinstance(xv, tuple) else sp.Float(self.real(self.fn, x0), 30)
            if not same(yv, y):
                self.fail(f"inflection ({xv}, {yv}) but f = {y}")
            h = 1e-4 * max(1.0, abs(x0))
            a, b = self.real(self.d2n, x0 - h), self.real(self.d2n, x0 + h)
            if a is None or b is None or a * b >= 0:
                self.fail(f"inflection {xv}: f'' does not change sign")
            if self.derivative_at(xv if not isinstance(xv, tuple) else None, xv) is None:
                self.fail(f"inflection {xv}: no tangent")
        # Every sign change of f'' with a tangent is listed.
        listed_x = [num(xv) for xv, _ in listed]
        ends = [float(sp.N(b)) for b in dom.boundary if b.is_finite] if dom != sp.S.Reals else []
        undefined = [num(value(c.split(": ")[0][2:])) for c in table_sig.split(" | ")[0::2] if "f'=undef" in c]
        for r in self.scan_sign_changes(self.d2n, dom):
            if any(abs(r - u) < 1e-6 * max(1, abs(u)) for u in undefined + ends):
                continue
            if not any(abs(r - l) < 1e-6 * max(1, abs(l)) for l in listed_x):
                self.fail(f"f'' changes sign at x ~ {r:.9g}, not listed as an inflection point")

    def scan_sign_changes(self, fun, dom):
        lo, hi = (-100.0, 100.0) if not self.window else (num(self.window[0]), num(self.window[1]))
        n = 8000
        out = []
        prev = None
        for i in range(n + 1):
            x = lo + (hi - lo) * i / n
            y = self.real(fun, x) if self.in_domain(x) else None
            if y is not None and abs(y) > 1e-25 and prev is not None and (prev[1] < 0) != (y < 0):
                a, b = prev[0], x
                ok = True
                for _ in range(80):
                    m = (a + b) / 2
                    if not self.in_domain(m):
                        ok = False
                        break
                    ym = self.real(fun, m)
                    if ym is None:
                        ok = False
                        break
                    if (ym < 0) == (prev[1] < 0):
                        a = m
                    else:
                        b = m
                if ok and self.in_domain((a + b) / 2):
                    out.append((a + b) / 2)
            prev = (x, y) if y is not None and abs(y) > 1e-25 else (prev if y is not None else None)
        return out

    def check_status(self):
        status = self.row["status"]
        text = "\t".join(self.row[c] for c in ("domain", "table", "asymptotes", "intercepts", "inflections"))
        if status == "exact" and "~" in text:
            self.fail("status exact but the row has approximate values")
        if status == "approx" and "~" not in text:
            self.fail("status approx but every value is exact")

    def run(self):
        status = self.row["status"]
        if status.startswith("UNSUPPORTED:"):
            self.check_unsupported(status.split(":", 1)[1])
            return self.errors
        self.check_status()
        dom = parse_domain(self.row["domain"])
        self.check_domain(dom)
        self.check_table(self.row["table"], dom)
        self.check_asymptotes(self.row["asymptotes"], dom)
        self.check_intercepts(self.row["intercepts"], dom)
        self.check_inflections(self.row["inflections"], dom, self.row["table"])
        return self.errors

    def check_unsupported(self, key):
        f = self.f
        if key == "graph.unsupported.parameters":
            if not (f.free_symbols - {X}):
                self.fail("unsupported for parameters, but the function has only x")
        elif key == "graph.unsupported.function":
            if not f.atoms(sp.factorial):
                self.fail("unsupported function, but no factorial in the input")
        elif key == "graph.unsupported.empty_domain":
            if continuous_domain(f, X, sp.S.Reals) != sp.S.EmptySet:
                self.fail("empty domain, but SymPy finds real points")
        elif key == "graph.unsupported.periodic_needs_interval":
            if sp.periodicity(f, X) is None:
                self.fail("periodic, but SymPy finds no period")
        # graph.unsupported.domain: out of scope by design (cubic under ln without rational roots); nothing to check.


def match(a, b):
    a = sorted(a)
    b = sorted(b)
    return len(a) == len(b) and all(abs(p - q) <= 1e-6 * max(1.0, abs(p)) for p, q in zip(a, b))


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    total = 0
    bad = 0
    for row in rows():
        total += 1
        try:
            errors = Checker(row).run()
        except Exception as e:  # noqa: BLE001 - an oracle crash is a mismatch to look at
            errors = [f"oracle error: {type(e).__name__}: {e}"]
        if errors:
            bad += 1
            print(f"{row.file}:{row.line} {row['function']} ({row['on'] or '-'})")
            for e in errors:
                print("   ", e)
    print(f"graph oracle: {total} rows, {bad} mismatches")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
