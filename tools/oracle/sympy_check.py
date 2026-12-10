"""Random-case SymPy oracle of :core:math (E03, AC-E03-03).

Reads the cases written by the Kotlin generator `RandomOracleExport` (core/math/build/oracle/cases.json) and checks
every Solved case independently with SymPy. Each case carries its input twice: in the app's syntax (what the engine
parsed) and in SymPy syntax (built by the generator from the same random numbers, never through the engine's parser).
Engine answers are in SymPy syntax (ExprPrinter.sympy).

Checks by operation:
  solve      solveset over the reals, intersected with the domain (denominators, logarithms): same set
  system     linsolve: same point, or both none / infinitely many
  same       algebra simplify, Simplifier: equal to the input; rational expressions in lowest terms and excluded
             values = zeros of the denominators written in the input
  expand     equal to the input and already expanded (sympy.expand leaves it unchanged)
  factor     equal to the input; every factor irreducible over Q (or of degree 1), integer factors primitive
  rationalize equal to the input; no radical left in a denominator
  equivalent the engine verdict equals SymPy's (simplify of the difference, then numeric samples on the reals)
  derivative diff(f) equals the engine's f'
  antiderivative diff(F) equals f
  integral   integrate(f, (x, a, b)) (numeric quadrature when SymPy leaves an Integral)
  limit      sympy.limit (one-sided limits compared for a two-sided one)
  seqsum     summation, compared exactly at 10 values of n when the last index contains n
  calc       the value (undefined when a sub-expression is not a finite real) equals the exact form, and the decimal
             text is the value rounded as the calculator displays it (calculator_check.display_decimal)
  study      graph_check.Checker on the variation table, asymptotes, intercepts and inflections
  grade      accepted (CORRECT, CORRECT_BUT_FORM) exactly when the student's answer equals the expected one

Every case is classified: agree / mismatch / engine-unsupported / sympy-timeout / sympy-cannot. An engine crash or
timeout is a mismatch. Unsupported answers are judged where it is cheap (justified / unjustified / unjudged): e.g. a
cubic with an irreducible cubic factor, an antiderivative outside the pattern table, an integral over a pole.
Each case runs in a worker process with a time limit; a case over the limit is killed and counted as sympy-timeout.

Exit status 1 when any case is a mismatch.

Usage: python tools/oracle/sympy_check.py [cases.json] [--jobs N] [--timeout S] [--only PREFIX] [--report out.json]
"""
import argparse
import json
import multiprocessing as mp
import os
import re
import sys
import time
from collections import Counter, defaultdict
from multiprocessing.connection import wait

import sympy as sp
from sympy.calculus.util import continuous_domain
from sympy.parsing.sympy_parser import parse_expr, standard_transformations

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import algebra_check as AC  # noqa: E402
import calculator_check as CC  # noqa: E402
import graph_check as GC  # noqa: E402
import solve_check as SC  # noqa: E402

DEFAULT_CASES = os.path.join(HERE, "..", "..", "core", "math", "build", "oracle", "cases.json")
CLASSES = ["agree", "mismatch", "engine-unsupported", "sympy-timeout", "sympy-cannot"]

X, Y, Z = sp.symbols("x y z", real=True)
N = sp.Symbol("n", integer=True, nonnegative=True)
K = sp.Symbol("k", integer=True)
NS = {
    "x": X, "y": Y, "z": Z, "n": N, "E": sp.E, "pi": sp.pi, "oo": sp.oo, "sqrt": sp.sqrt, "log": sp.log, "exp": sp.exp,
    "Abs": sp.Abs, "sin": sp.sin, "cos": sp.cos, "tan": sp.tan, "factorial": sp.factorial, "binomial": sp.binomial,
    "ff": sp.ff, "FiniteSet": sp.FiniteSet, "Interval": sp.Interval, "Union": sp.Union, "EmptySet": sp.S.EmptySet,
    "Reals": sp.S.Reals, "Rational": sp.Rational, "real_root": sp.real_root,
}
PTS = [sp.Rational(p, q) for p, q in [(3, 10), (17, 10), (-8, 10), (24, 10), (-29, 10), (55, 100), (33, 10), (-145, 100),
                                      (41, 10), (-37, 100), (71, 100), (-53, 10), (9, 10), (-6, 5), (13, 4), (61, 10)]]
EPS = sp.Float("1e-25", 50)


def P(text, evaluate=True):
    text = re.sub(r"\*\*\(\((-?\d+)/(\d+)\)\)", r"**Rational(\1, \2)", text)
    return parse_expr(text, local_dict=dict(NS), transformations=standard_transformations, evaluate=evaluate)


def finite_real(v):
    try:
        v = sp.N(v, 40)
    except Exception:  # noqa: BLE001
        return None
    if v.has(sp.zoo, sp.nan, sp.oo, -sp.oo) or not v.is_number:
        return None
    if v.is_real is not True:
        if abs(sp.im(v)) < EPS:
            return sp.re(v)
        return None
    return v


def numeric_same(a, b, syms):
    """True / False from sampled points where both sides are finite reals; None when fewer than 3 usable points."""
    agree = 0
    for i in range(len(PTS)):
        sub = {s: PTS[(i + 5 * j) % len(PTS)] for j, s in enumerate(syms)}
        try:
            va = finite_real(a.subs(sub))
            vb = finite_real(b.subs(sub))
        except Exception:  # noqa: BLE001
            continue
        if va is None or vb is None:
            continue
        if abs(va - vb) > EPS * max(1, abs(va)):
            return False
        agree += 1
    return True if agree >= 3 else None


def same(a, b):
    """a = b as functions on their common real domain: simplify, then numeric samples (decides a disagreement)."""
    a, b = sp.sympify(a), sp.sympify(b)
    try:
        if sp.simplify(a - b) == 0:
            return True
    except Exception:  # noqa: BLE001
        pass
    syms = sorted(a.free_symbols | b.free_symbols, key=str)
    if not syms:
        return same_number(a, b)
    return numeric_same(a, b, syms)


def same_number(a, b):
    try:
        if sp.simplify(a - b) == 0:
            return True
    except Exception:  # noqa: BLE001
        pass
    va, vb = finite_real(a), finite_real(b)
    if va is None or vb is None:
        return None
    return abs(va - vb) <= EPS * max(1, abs(va))


class Cannot(Exception):
    """SymPy could not decide."""


def verdict(ok, detail):
    if ok is None:
        return "sympy-cannot", detail
    return ("agree" if ok else "mismatch"), detail


# ------------------------------------------------------------------ checks by operation

def side_texts(py):
    for op in ["<=", ">=", "!=", "<", ">", "="]:
        if op in py:
            return py.split(op, 1)
    raise ValueError("no relation in " + py)


def solve_one(py):
    """solve_check.solve_one, minus the zeros of the denominators as written (SymPy cancels (2x − 3)/(2x − 3) on reading)."""
    got = SC.solve_one(py)
    forbidden = set()
    for side in side_texts(py):
        forbidden |= written_denominator_zeros(side)
    return sp.Complement(got, sp.FiniteSet(*forbidden)) if forbidden else got


def check_solve(c):
    got = solve_one(c["sympy"])
    if got.has(sp.ConditionSet) or got.has(sp.ImageSet):
        raise Cannot("SymPy returns %s" % got)
    eng = P(c["output"])
    try:
        ok = SC.equal_sets(got, eng)
    except ValueError as e:
        raise Cannot(str(e))
    return verdict(ok, "engine %s, SymPy %s" % (c["output"], got))


def check_system(c):
    got = SC.solve_system(c["sympy"])
    out = c["output"]
    if out["infinite"]:
        ok = got == "infinite"
    elif not out["points"]:
        ok = got == "none"
    else:
        names = sorted(out["vars"])
        want = {v: P(t) for v, t in zip(out["vars"], out["points"][0])}
        ok = isinstance(got, list) and len(got) == 1 and len(out["points"]) == 1 and \
            all(same_number(got[0][i], want[v]) for i, v in enumerate(names))
    return verdict(ok, "engine %s, SymPy %s" % (out, got))


def written_denominator_zeros(text):
    e = P(text, evaluate=False)
    zeros = set()
    for p in sp.preorder_traversal(e):
        if isinstance(p, sp.Pow) and p.exp.is_negative and p.base.free_symbols:
            s = sp.solveset(sp.expand(p.base), X, sp.S.Reals)
            if not isinstance(s, sp.FiniteSet):
                raise Cannot("denominator zeros: %s" % s)
            zeros |= set(s)
    return zeros


def check_same(c):
    inp, out = P(c["sympy"]), P(c["output"])
    ok = same(inp, out)
    if ok is not True or not c["args"].get("rational"):
        return verdict(ok, "engine %s" % c["output"])
    n, d = sp.fraction(sp.together(out))
    if d.free_symbols and sp.gcd(sp.expand(n), sp.expand(d)).free_symbols:
        return "mismatch", "not in lowest terms: %s" % c["output"]
    want = written_denominator_zeros(c["sympy"])
    got = [P(t) for t in c["extra"].get("excluded", [])]
    if len(got) != len(want) or not all(any(same_number(g, w) for w in want) for g in got):
        return "mismatch", "excluded values %s, SymPy %s" % (c["extra"].get("excluded"), sorted(want, key=float))
    return "agree", ""


def check_expand(c):
    inp, out = P(c["sympy"]), P(c["output"])
    ok = same(inp, out)
    if ok and sp.expand(out) != out:
        return "mismatch", "not expanded: %s" % c["output"]
    return verdict(ok, "engine %s" % c["output"])


def has_radical(e):
    return any(isinstance(p, sp.Pow) and p.exp.is_Rational and not p.exp.is_integer for p in sp.preorder_traversal(e))


def factor_problem(text):
    """None when every factor is irreducible over Q (or of degree 1); otherwise what is wrong."""
    def flat(e):
        if isinstance(e, sp.Mul):
            for a in e.args:
                yield from flat(a)
        else:
            yield e

    for f in flat(P(text, evaluate=False)):
        base = f
        if isinstance(f, sp.Pow) and f.exp.is_Integer and f.exp > 0:
            base = f.base
        if not base.free_symbols:
            continue
        b = sp.expand(base)
        syms = sorted(b.free_symbols, key=str)
        if has_radical(b):
            if sp.Poly(b, *syms).total_degree() > 1:
                return "factor with radicals of degree > 1: %s" % base
            continue
        p = sp.Poly(b, *syms)
        if p.total_degree() <= 1:
            if p.domain.is_ZZ and p.content() not in (1, -1):
                return "common factor %s left in %s" % (p.content(), base)
            continue
        _, fl = sp.factor_list(b)
        if len(fl) > 1 or fl[0][1] > 1:
            return "reducible factor %s" % base
        if p.domain.is_ZZ and p.content() not in (1, -1):
            return "common factor %s left in %s" % (p.content(), base)
    return None


def check_factor(c):
    inp, out = P(c["sympy"]), P(c["output"])
    ok = same(inp, out)
    if ok is True:
        problem = factor_problem(c["output"])
        if problem:
            return "mismatch", "not fully factored (%s): %s" % (problem, c["output"])
    return verdict(ok, "engine %s" % c["output"])


def check_rationalize(c):
    inp, out = P(c["sympy"]), P(c["output"])
    ok = same(inp, out)
    if ok and AC.has_radical_denominator(P(c["output"], evaluate=False)):
        return "mismatch", "radical left in a denominator: %s" % c["output"]
    return verdict(ok, "engine %s" % c["output"])


def check_equivalent(c):
    a, b = P(c["args"]["a"]), P(c["args"]["b"])
    if c["output"] == "UNKNOWN":
        return "engine-unsupported", "verdict UNKNOWN (%s)" % c["method"]
    truth = same(a, b)
    if truth is None:
        raise Cannot("cannot decide %s = %s" % (a, b))
    return verdict(truth == (c["output"] == "EQUIVALENT"), "engine %s, SymPy equivalent=%s" % (c["output"], truth))


def check_derivative(c):
    f, out = P(c["sympy"]), P(c["output"])
    d = sp.diff(f, X)
    return verdict(same(d, out), "engine %s, SymPy %s" % (c["output"], d))


def check_antiderivative(c):
    f, out = P(c["sympy"]), P(c["output"])
    d = sp.diff(out, X)
    return verdict(same(d, f), "engine F = %s, F' = %s" % (c["output"], d))


def check_integral(c):
    f, out = P(c["sympy"]), P(c["output"])
    a, b = P(c["args"]["a"]), P(c["args"]["b"])
    v = sp.integrate(f, (X, a, b))
    if v.has(sp.Integral) or v.has(sp.nan) or v.has(sp.zoo):
        v = sp.Integral(f, (X, a, b)).evalf(30)
        ok = same_number(v, out)
    else:
        ok = same_number(v, out)
        if ok is False:
            q = sp.Integral(f, (X, a, b)).evalf(30)  # second opinion when SymPy's closed form disagrees
            ok = same_number(q, out) if same_number(q, v) is False else ok
    return verdict(ok, "engine %s, SymPy %s" % (c["output"], v))


def limit_value(f, pt, side):
    if side == "BOTH" and pt.is_finite:
        lp, lm = sp.limit(f, X, pt, "+"), sp.limit(f, X, pt, "-")
        if lp.has(sp.Limit) or lm.has(sp.Limit):
            raise Cannot("SymPy cannot compute the limit")
        return lp if lp == lm or same_number(lp, lm) else "dne"
    d = {"RIGHT": "+", "LEFT": "-"}.get(side, "+")
    v = sp.limit(f, X, pt, d) if pt.is_finite else sp.limit(f, X, pt)
    if v.has(sp.Limit):
        raise Cannot("SymPy cannot compute the limit")
    return v


def check_limit(c):
    f = P(c["sympy"])
    pt = P(c["args"]["point"])
    v = limit_value(f, pt, c["args"]["side"])
    if isinstance(v, sp.AccumBounds):
        v = "dne"
    out = c["output"]
    if out in ("dne", "oo", "-oo") or v == "dne" or v in (sp.oo, -sp.oo, sp.zoo):
        want = "dne" if v in ("dne", sp.zoo) else ("oo" if v == sp.oo else ("-oo" if v == -sp.oo else str(v)))
        return verdict(out == want, "engine %s, SymPy %s" % (out, v))
    return verdict(same_number(v, P(out)), "engine %s, SymPy %s" % (out, v))


def check_seqsum(c):
    u = P(c["sympy"])
    frm = int(c["args"]["from"])
    to = P(c["args"]["to"])
    out = P(c["output"])
    s = sp.summation(u.subs(N, K), (K, frm, to))
    if to.free_symbols:
        values = [v for v in range(frm, frm + 40) if to.subs(N, v) >= frm][:10]
        bad = [v for v in values if not same_number(s.subs(N, v), out.subs(N, v))]
        return verdict(not bad, "engine %s, SymPy %s (differ at n = %s)" % (c["output"], sp.simplify(s), bad[:3]))
    return verdict(same_number(s, out), "engine %s, SymPy %s" % (c["output"], s))


def real_defined(text):
    """Every sub-expression of the unevaluated input is a finite real (school arithmetic: no complex detours)."""
    e = P(text, evaluate=False)
    for node in sp.postorder_traversal(e):
        if node.is_Atom or not node.is_number:
            continue
        v = node.doit()
        if v.has(sp.zoo, sp.nan, sp.oo, -sp.oo) or finite_real(v) is None:
            return False
    return finite_real(e.doit()) is not None


def check_calc(c):
    out = c["output"]
    defined = real_defined(c["sympy"])
    if "error" in out:
        return verdict(not defined, "engine %s, SymPy %s" % (out["error"], sp.N(P(c["sympy"]), 20) if defined else "undefined"))
    if not defined:
        return "mismatch", "engine %s, SymPy undefined" % out["decimal"]
    v = P(c["sympy"])
    if out.get("exact") is not None:
        ok = same_number(v, P(out["exact"]))
        if ok is not True:
            return verdict(ok, "exact: engine %s, SymPy %s" % (out["exact"], v))
    want = CC.display_decimal(v, int(c["args"]["decimals"]))
    return verdict(want == out["decimal"], "decimal: engine %s, SymPy %s" % (out["decimal"], want))


def check_study(c):
    cells = dict(c["output"])
    cells.update({"function": c["input"], "on": "-", "sympy": c["sympy"]})
    errors = GC.Checker(GC.Row("random", 0, cells)).run()
    return verdict(not errors, "; ".join(errors))


def check_grade(c):
    verdict_name = c["output"]
    if verdict_name in ("UNREADABLE", "CLARIFY", "UNDECIDED"):
        return "engine-unsupported", "verdict %s" % verdict_name
    kind = c["args"]["kind"]
    e, s = P(c["args"]["expected"]), P(c["args"]["student"])
    if kind == "set":
        truth = SC.equal_sets(e, s)
    elif kind == "number":
        truth = sp.simplify(e - s) == 0
    else:
        truth = same(e, s)
    if truth is None:
        raise Cannot("cannot decide equality")
    accepted = verdict_name in ("CORRECT", "CORRECT_BUT_FORM")
    return verdict(accepted == truth, "engine %s, SymPy equal=%s" % (verdict_name, truth))


CHECKS = {
    "solve": check_solve, "system": check_system, "same": check_same, "expand": check_expand, "factor": check_factor,
    "rationalize": check_rationalize, "equivalent": check_equivalent, "derivative": check_derivative,
    "antiderivative": check_antiderivative, "integral": check_integral, "limit": check_limit, "seqsum": check_seqsum,
    "calc": check_calc, "study": check_study, "grade": check_grade,
}

# ------------------------------------------------------------------ is an Unsupported answer justified?

ANTIDERIVATIVE_OUT_OF_SCOPE = {"x*exp(x)", "log(x)", "1/(x**2 - 1)", "x*sin(x)", "exp(x**2)", "tan(x)"}


def irreducible_cubic_or_more(e):
    n, _ = sp.fraction(sp.together(e))
    _, fl = sp.factor_list(sp.expand(n), X)
    return any(sp.degree(f, X) >= 3 and sp.real_roots(sp.Poly(f, X)) for f, _ in fl)


def justify(c):
    fam, reason, py = c["family"], c["reason"] or "", c["sympy"]
    if reason == "unsupported.verification_failed":
        return "unjustified", "the engine could not verify its own answer"
    if c["op"] == "system" and reason == "solve.unsupported.system_size":
        eqs = c["sympy"].split(";")
        unknowns = set().union(*[P(e.split("=")[0]).free_symbols | P(e.split("=")[1]).free_symbols for e in eqs])
        ok = len(unknowns) != len(eqs)
        return ("justified", "%d equations, %d unknowns" % (len(eqs), len(unknowns))) if ok else ("unjustified", "")
    if fam.startswith("solve.") and c["op"] == "solve":
        lhs, op, rhs = SC.relation(py)
        diff = lhs - rhs
        if reason == "solve.unsupported.not_factorable":
            a, b, k = [sp.Poly(diff, X).coeff_monomial(X ** i) for i in (2, 1, 0)]
            disc = b * b - 4 * a * k
            rational_roots = disc >= 0 and sp.sqrt(disc).is_rational
            return ("justified", "irrational or no roots") if b != 0 and not rational_roots else ("unjustified", "rational roots")
        if reason == "solve.unsupported.degree":
            ok = irreducible_cubic_or_more(diff)
            return ("justified", "irreducible factor of degree >= 3") if ok else ("unjustified", "factors into degrees <= 2 over Q")
        if fam == "solve.abs" and reason == "solve.unsupported.form":
            outside = diff.replace(sp.Abs, lambda a: sp.Integer(0)).has(X)
            return ("justified", "x outside |…| (out of the declared scope)") if outside else ("unjustified", "")
        if fam == "solve.exp_log" and reason == "solve.unsupported.form":
            logs = [a for a in (lhs.atoms(sp.log) | rhs.atoms(sp.log)) if a.has(X)]
            if len(lhs.atoms(sp.log)) > 1 or len(rhs.atoms(sp.log)) > 1 or (logs and (lhs.has(sp.exp) or rhs.has(sp.exp))):
                return "justified", "two logarithms on one side (out of the declared scope)"
        if reason == "solve.unsupported.form" and not sp.cancel(sp.together(diff)).has(X):
            return "justified", "degenerate: no unknown left after cancelling"
        return "unjustified", ""
    if fam == "calculus.limit" and reason == "calc.unsupported.limit_technique" and P(py).has(sp.Abs):
        return "justified", "|u| in an indeterminate form (sqrt(x**2) reads |x|): not a declared limit technique"
    if fam == "calculus.antiderivative":
        return ("justified", "outside the pattern table") if py in ANTIDERIVATIVE_OUT_OF_SCOPE else ("unjustified", "")
    if fam == "calculus.integral" and reason == "calc.unsupported.integral_not_continuous":
        a, b = P(c["args"]["a"]), P(c["args"]["b"])
        lo, hi = (a, b) if a <= b else (b, a)
        dom = continuous_domain(P(py), X, sp.Interval(lo, hi))
        return ("justified", "pole in [a, b]") if dom != sp.Interval(lo, hi) else ("unjustified", "continuous on [a, b]")
    if fam == "sequence.sum":
        u = P(py)
        arith = not sp.simplify(u.subs(N, N + 1) - u).has(N)
        geom = not sp.simplify(u.subs(N, N + 1) / u).has(N)
        return ("unjustified", "arithmetic or geometric") if arith or geom else ("justified", "neither arithmetic nor geometric")
    if fam == "algebra.factor" and reason == "algebra.factor.irreducible":
        _, fl = sp.factor_list(P(py))
        return ("justified", "irreducible over Q") if len(fl) == 1 and fl[0][1] == 1 else ("unjustified", "reducible over Q")
    if fam == "graph.study":
        row = GC.Row("random", 0, {"function": c["input"], "on": "-", "sympy": py, "status": "UNSUPPORTED:" + reason})
        checker = GC.Checker(row)
        checker.check_unsupported(reason)
        if reason == "graph.unsupported.domain":
            return "unjudged", ""
        return ("unjustified", "; ".join(checker.errors)) if checker.errors else ("justified", reason)
    return "unjustified", ""


# ------------------------------------------------------------------ one case, workers, summary

def run_case(c):
    """(class, detail, justification) of one case."""
    if c["outcome"] in ("Crash", "Timeout"):
        return "mismatch", "engine %s: %s" % (c["outcome"].lower(), c.get("log")), None
    if c["outcome"] == "Unsupported":
        try:
            just, note = justify(c)
        except Exception as e:  # noqa: BLE001
            just, note = "unjudged", "oracle error: %s: %s" % (type(e).__name__, e)
        return "engine-unsupported", "%s %s" % (c["reason"], note), just
    try:
        cls, detail = CHECKS[c["op"]](c)
    except Cannot as e:
        cls, detail = "sympy-cannot", str(e)
    except Exception as e:  # noqa: BLE001 - an oracle failure is reported, never counted as agreement
        cls, detail = "sympy-cannot", "oracle error: %s: %s" % (type(e).__name__, str(e)[:200])
    return cls, detail, None


def worker(conn):
    while True:
        c = conn.recv()
        if c is None:
            return
        conn.send(run_case(c))


class Pool:
    """Worker processes with a time limit per case: a case over the limit kills its worker (counted sympy-timeout)."""

    def __init__(self, jobs, timeout):
        self.jobs, self.timeout = jobs, timeout
        self.slots = [self.spawn() for _ in range(jobs)]

    @staticmethod
    def spawn():
        parent, child = mp.Pipe()
        p = mp.Process(target=worker, args=(child,), daemon=True)
        p.start()
        return {"proc": p, "conn": parent, "case": None, "t0": 0.0}

    def run(self, cases, on_result):
        todo = list(range(len(cases)))
        todo.reverse()
        busy = 0
        while todo or busy:
            for s in self.slots:
                if s["case"] is None and todo:
                    i = todo.pop()
                    s["case"], s["t0"] = i, time.time()
                    s["conn"].send(cases[i])
                    busy += 1
            ready = wait([s["conn"] for s in self.slots if s["case"] is not None], timeout=0.5)
            for s in self.slots:
                if s["case"] is not None and s["conn"] in ready:
                    try:
                        res = s["conn"].recv()
                    except EOFError:
                        res = ("sympy-cannot", "worker died", None)
                        self.restart(s)
                    on_result(s["case"], res, time.time() - s["t0"])
                    s["case"] = None
                    busy -= 1
            now = time.time()
            for s in self.slots:
                if s["case"] is not None and now - s["t0"] > self.timeout:
                    on_result(s["case"], ("sympy-timeout", "over %ss" % self.timeout, None), now - s["t0"])
                    s["case"] = None
                    busy -= 1
                    self.restart(s)

    def restart(self, s):
        s["proc"].kill()
        s["proc"].join()
        s.update(self.spawn())

    def close(self):
        for s in self.slots:
            try:
                s["conn"].send(None)
            except (BrokenPipeError, OSError):
                pass
            s["proc"].join(timeout=5)
            if s["proc"].is_alive():
                s["proc"].kill()


def main():
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("cases", nargs="?", default=DEFAULT_CASES)
    ap.add_argument("--jobs", type=int, default=max(1, (os.cpu_count() or 2) - 1))
    ap.add_argument("--timeout", type=float, default=60.0, help="seconds per case")
    ap.add_argument("--only", default=None, help="family prefix")
    ap.add_argument("--report", default=None, help="write every case's class to this JSON file")
    a = ap.parse_args()
    with open(a.cases, encoding="utf-8") as f:
        data = json.load(f)
    cases = [c for c in data["cases"] if not a.only or c["family"].startswith(a.only)]
    t0 = time.time()
    results = [None] * len(cases)
    done = [0]

    def on_result(i, res, secs):
        results[i] = (res[0], res[1], res[2], round(secs, 2))
        done[0] += 1
        if done[0] % 500 == 0:
            print("  %d / %d cases (%.0f s)" % (done[0], len(cases), time.time() - t0), flush=True)

    pool = Pool(a.jobs, a.timeout)
    try:
        pool.run(cases, on_result)
    finally:
        pool.close()
    elapsed = time.time() - t0

    by_family = defaultdict(Counter)
    just_by_family = defaultdict(Counter)
    for c, r in zip(cases, results):
        by_family[c["family"]][r[0]] += 1
        if r[2]:
            just_by_family[c["family"]][r[2]] += 1
    head = "%-24s %6s %6s %8s %6s %7s %6s  %-9s %s" % ("family", "cases", "agree", "mismatch", "unsup", "timeout", "cannot",
                                                     "unsup %", "unsupported: justified/unjustified/unjudged")
    print(head)
    print("-" * len(head))
    total = Counter()
    jtotal = Counter()
    for fam in sorted(by_family):
        k = by_family[fam]
        n = sum(k.values())
        total.update(k)
        j = just_by_family[fam]
        jtotal.update(j)
        print("%-24s %6d %6d %8d %6d %7d %6d  %7.1f%%  %d/%d/%d" % (
            fam, n, k["agree"], k["mismatch"], k["engine-unsupported"], k["sympy-timeout"], k["sympy-cannot"],
            100.0 * k["engine-unsupported"] / n, j["justified"], j["unjustified"], j["unjudged"]))
    n = sum(total.values())
    print("-" * len(head))
    print("%-24s %6d %6d %8d %6d %7d %6d  %7.1f%%  %d/%d/%d" % (
        "TOTAL", n, total["agree"], total["mismatch"], total["engine-unsupported"], total["sympy-timeout"],
        total["sympy-cannot"], 100.0 * total["engine-unsupported"] / max(1, n), jtotal["justified"], jtotal["unjustified"],
        jtotal["unjudged"]))

    def listing(title, pick):
        rows = [(c, r) for c, r in zip(cases, results) if pick(c, r)]
        if rows:
            print("\n%s (%d)" % (title, len(rows)))
            for c, r in rows:
                print("  %s  %s  [%s]\n      -> %s" % (c["id"], c["input"], c["args"], r[1]))

    listing("MISMATCHES", lambda c, r: r[0] == "mismatch")
    listing("UNJUSTIFIED UNSUPPORTED", lambda c, r: r[2] == "unjustified")
    listing("SYMPY CANNOT DECIDE", lambda c, r: r[0] == "sympy-cannot")
    listing("SYMPY TIMEOUTS", lambda c, r: r[0] == "sympy-timeout")
    print("\nrandom oracle: %d cases (seed %s), SymPy %s, %d jobs, %.0f s; %d mismatches"
          % (n, data.get("seed"), sp.__version__, a.jobs, elapsed, total["mismatch"]))
    if a.report:
        with open(a.report, "w", encoding="utf-8") as f:
            json.dump([{"id": c["id"], "class": r[0], "detail": r[1], "justified": r[2], "seconds": r[3]}
                       for c, r in zip(cases, results)], f, ensure_ascii=False, indent=0)
    return 1 if total["mismatch"] else 0


if __name__ == "__main__":
    sys.exit(main())
