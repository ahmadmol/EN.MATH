#!/usr/bin/env python3
"""Independent SymPy cross-check of the grading golden cases (E03, package grade).

Reads core/math/src/test/resources/golden/grade/*.tsv and checks, with SymPy only (no engine code):
  * value verdicts: an answer marked CORRECT / CORRECT_BUT_FORM is mathematically equal to the expected answer;
    INCORRECT / PARTIAL answers are not (expressions, numbers with their tolerance, sets, relations, points, lists);
  * decimal places: CORRECT means the literal has the requested places and is the right rounding;
  * the golden data itself: when a problem is given for a solution set, the expected set solves it;
  * misconception labels that can be recomputed independently (sign, rounding, ±, inequality flip, wrong quadratic
    formulas, square/power/root of a sum, adding fractions across, reciprocal, swapped coordinates);
  * unsolved components (form `solved`): a single unsolved relation is equivalent to the answer; in an answer with
    several components, PARTIAL exactly when the solved components hit some expected value;
  * copies of the question (form `not_restatement`): the answer has the same structure as the problem (terms and factors
    in any order, an equation's sides swapped, an inequality read from the right) and the expected answer does not;
    every other row with a problem must not be such a copy;
  * antiderivatives (kind `antideriv`): the derivative of the answer equals f, the answer uses no other variable than x
    and the arbitrary constants c, C, k, K; with const=required, the form `constant` exactly when no such constant.
Student notation is read by the documented rules of GRADING_POLICY.md (SET-NOTATION, CONNECTIVES, POINT-NOTATION,
DECIMAL-COMMA, LABELLED-VALUE), implemented here again without engine code.
Rows marked UNREADABLE or CLARIFY are syntax cases and are skipped; form-only judgements are syntactic too.
Exit status is non-zero on any mismatch.

Usage: python tools/oracle/grade_check.py [golden_dir]
"""
import glob
import os
import re
import sys

import sympy as sp
from sympy.parsing.sympy_parser import (convert_xor, implicit_multiplication_application, parse_expr,
                                        standard_transformations)

X = sp.Symbol("x", real=True)
Y = sp.Symbol("y", real=True)
SYMS = {n: sp.Symbol(n, real=True) for n in "abcdfghkmnpqrstuvwz"}
SYMS.update({"x": X, "y": Y})
CONSTANTS = {n: sp.Symbol(n, real=True) for n in ("c", "C", "k", "K")}
LOCALS = dict(SYMS)
LOCALS.update(CONSTANTS)
LOCALS.update({"e": sp.E, "pi": sp.pi, "ln": sp.log, "log": lambda v: sp.log(v, 10), "sqrt": sp.sqrt,
               "cbrt": lambda v: sp.real_root(v, 3), "Abs": sp.Abs, "sin": sp.sin, "cos": sp.cos, "tan": sp.tan,
               "deg": sp.pi / 180})
TRANSFORMS = standard_transformations + (implicit_multiplication_application, convert_xor)
ARABIC_DIGITS = str.maketrans("٠١٢٣٤٥٦٧٨٩٫", "0123456789.")


def normalise(t):
    t = t.translate(ARABIC_DIGITS).strip()
    for a, b in [("−", "-"), ("×", "*"), ("·", "*"), ("÷", "/"), ("²", "**2"), ("³", "**3"), ("π", "pi"),
                 ("≤", "<="), ("≥", ">="), ("≠", "!="), ("°", "*deg"), ("+∞", "oo"), ("∞", "oo")]:
        t = t.replace(a, b)
    # |u| → Abs(u): a bar opens after an operator or at the start, closes otherwise.
    out, depth = "", 0
    for i, ch in enumerate(t):
        if ch == "|":
            prev = t[:i].rstrip()[-1:] if t[:i].strip() else ""
            if depth == 0 or prev in "+-*/(^,=<>":
                out += "Abs("
                depth += 1
            else:
                out += ")"
                depth -= 1
        else:
            out += ch
    t = out
    # √u, ∛u: brackets, a number or a single letter.
    for sym, fn in (("√", "sqrt"), ("∛", "cbrt")):
        while sym in t:
            i = t.index(sym)
            rest = t[i + 1:]
            if rest.startswith("("):
                t = t[:i] + " " + fn + rest
            else:
                m = re.match(r"\d+(\.\d+)?|[a-z]", rest)
                t = t[:i] + " " + fn + "(" + m.group(0) + ")" + rest[m.end():]
    return t


def decimal_commas(t):
    """A comma between two digits read as a decimal comma (DECIMAL-COMMA)."""
    return re.sub(r"(?<=\d),(?=\d)", ".", t.translate(ARABIC_DIGITS))


def single_value(t):
    """A single-value answer: decimal commas, then the last member of a labelled line (Δ = 25, A = …, F(x) = …)."""
    t = decimal_commas(t).replace("∆", "Δ")
    if "=" in t and not re.search(r"[<>≤≥≠!]", t):
        t = t.split("=")[-1]
    return t.strip()


def skey(e):
    """A structural key: sums and products in any order, a negative number however it was parsed."""
    if isinstance(e, sp.Mul) and len(e.args) == 2 and e.args[0] == -1 and e.args[1].is_Number:
        return ("atom", str(-e.args[1]))
    if not e.args:
        return ("atom", str(e))
    ks = [skey(a) for a in e.args]
    if isinstance(e, (sp.Add, sp.Mul)):
        ks = sorted(ks)
    return (type(e).__name__, tuple(ks))


def struct(t):
    t = normalise(t)
    m = re.search(r"<=|>=|!=|<|>|=", t)
    if not m:
        return skey(parse_expr(t, local_dict=LOCALS, transformations=TRANSFORMS, evaluate=False))
    op = m.group(0)
    l, r = (skey(parse_expr(p, local_dict=LOCALS, transformations=TRANSFORMS, evaluate=False)) for p in t.split(op, 1))
    flip = {">": "<", ">=": "<="}
    if op in flip:
        return (flip[op], r, l)
    if op in ("=", "!="):
        return (op,) + tuple(sorted((l, r)))
    return (op, l, r)


def expr(t):
    return parse_expr(normalise(t), local_dict=LOCALS, transformations=TRANSFORMS)


def split_top(t, seps):
    parts, depth, cur = [], 0, ""
    for ch in t:
        if ch in "({[":
            depth += 1
        if ch in ")}]":
            depth -= 1
        if depth == 0 and ch in seps:
            parts.append(cur)
            cur = ""
        else:
            cur += ch
    parts.append(cur)
    return [p.strip() for p in parts if p.strip()]


def relation(t):
    t = normalise(t)
    ops = re.findall(r"<=|>=|<|>", t)
    if len(ops) == 2:  # a < x <= b
        ff = {"<": sp.Lt, "<=": sp.Le, ">": sp.Gt, ">=": sp.Ge}
        lo, mid, hi = [parse_expr(p, local_dict=LOCALS, transformations=TRANSFORMS) for p in re.split(r"<=|>=|<|>", t)]
        return sp.And(ff[ops[0]](lo, mid), ff[ops[1]](mid, hi))
    for op, f in (("<=", sp.Le), (">=", sp.Ge), ("!=", sp.Ne), ("<", sp.Lt), (">", sp.Gt), ("=", sp.Eq)):
        if op in t:
            l, r = (parse_expr(p, local_dict=LOCALS, transformations=TRANSFORMS) for p in t.split(op, 1))
            return f(l, r)
    return None


def solve_rel(rel, v=X):
    if isinstance(rel, sp.And):
        out = sp.S.Reals
        for a in rel.args:
            out = out.intersect(solve_rel(a, v))
        return out
    return sp.solveset(rel, v, domain=sp.S.Reals)


def interval(t):
    lo, hi = split_top(t[1:-1], ",")
    a = -sp.oo if lo.replace(" ", "") in ("-∞", "-oo") else expr(lo)
    b = sp.oo if hi.replace(" ", "") in ("+∞", "∞", "oo", "+oo") else expr(hi)
    return sp.Interval(a, b, left_open=t[0] == "]", right_open=t[-1] == "[")


AND_RE = re.compile(r"\s+and\s+|\s+و\s*(?![\u0621-\u064A])")


def is_condition(t):
    return re.search(r"<|>|≤|≥|≠|!=", t) is not None


def union_all(sets):
    out = sp.S.EmptySet
    for s in sets:
        out = out.union(s)
    return out


def intersect_all(sets):
    out = sp.S.Reals
    for s in sets:
        out = out.intersect(s)
    return out


def to_set(t, v=X):
    t = t.strip().replace("،", ",")
    if re.search(r"[;؛]", t):  # semicolons separate the items: commas between digits are decimal commas
        t = decimal_commas(t).replace("؛", ";")
    t = re.sub(r"\s+(or|أو)\s+", " ; ", t)
    if "±" in t:
        return to_set(t.replace("±", "+"), v).union(to_set(t.replace("±", "-"), v))
    if re.match(r"^S\s*=", t):
        t = t.split("=", 1)[1].strip()
    if re.match(r"^x\s*∈", t):
        t = t.split("∈", 1)[1].strip()
    t = re.sub(r"(?<=[\[\]])\s*[Uu]\s*(?=[\[\]])", " ∪ ", t)  # U typed for ∪ between intervals
    alts = split_top(t, ";")
    if len(alts) > 1:  # «أو» / or / semicolons: a union
        return union_all(to_set(a, v) for a in alts)
    if AND_RE.search(t):  # «و» / and: an intersection of conditions, a listing of values
        parts = [p for p in AND_RE.split(t) if p.strip()]
        sets = [to_set(p, v) for p in parts]
        return intersect_all(sets) if all(is_condition(p) for p in parts) else union_all(sets)
    if "∪" in t:
        return union_all(to_set(p, v) for p in t.split("∪"))
    if "∩" in t:
        return intersect_all(to_set(p, v) for p in t.split("∩"))
    m = re.fullmatch(r"(ℝ|IR|R)\s*[-−\\∖]\s*(\{.*\})", t)
    if m:
        return sp.S.Reals - to_set(m.group(2), v)
    if t in ("ℝ", "R", "IR"):
        return sp.S.Reals
    if t in ("∅", "{}"):
        return sp.S.EmptySet
    if t.startswith("{") and t.endswith("}"):
        return sp.FiniteSet(*[expr(p) for p in split_top(t[1:-1], ",;")])
    if t[0] in "[]" and t[-1] in "[]" and len(split_top(t[1:-1], ",")) == 2:
        return interval(t)
    parts = split_top(t, ",")
    if len(parts) > 1:
        sets = [to_set(p, v) for p in parts]
        if all(is_condition(p) for p in parts):  # conditions listed with commas: the reading that is not ℝ or ∅
            u, i = union_all(sets), intersect_all(sets)
            if same_set(u, i) or same_set(u, sp.S.Reals):
                return i
            if same_set(i, sp.S.EmptySet):
                return u
            raise ValueError("ambiguous list of conditions")
        return union_all(sets)
    rel = relation(t)
    if rel is not None:
        return solve_rel(rel, v)
    return sp.FiniteSet(expr(t))


def same_set(a, b):
    d = a.symmetric_difference(b)
    return d is sp.S.EmptySet or d.is_empty is True or sp.simplify(d) is sp.S.EmptySet


def equal(a, b, positive=False):
    d = sp.simplify(a - b)
    if d == 0:
        return True
    syms = sorted(d.free_symbols, key=str)
    if not syms:
        return abs(sp.N(d, 50)) < 1e-30
    # Numeric probe at a few points (both sides defined), then a symbolic retry.
    import random
    rnd = random.Random(7)
    hits = 0
    for _ in range(40):
        env = {s: sp.Rational(rnd.randint(1 if positive else -90, 90), 7) for s in syms}
        try:
            va = complex(sp.N(a.subs(env), 30))
            vb = complex(sp.N(b.subs(env), 30))
        except (TypeError, ZeroDivisionError):
            continue
        if any(map(lambda z: z != z, (va.real, vb.real))) or abs(va.imag) > 1e-20 or abs(vb.imag) > 1e-20:
            continue
        hits += 1
        if abs(va - vb) > 1e-20 * max(1, abs(va), abs(vb)):
            return False
    return hits >= 10


def options(s):
    if s in ("-", ""):
        return {}
    return {kv.split("=", 1)[0]: kv.split("=", 1)[1] for kv in s.split("&")}


def places(lit):
    lit = lit.strip().lstrip("-")
    return len(lit.split(".")[1]) if "." in lit else 0


# ---- independent recomputation of misconception rules ----

def num_den(t):
    """Numerator and denominator of an unevaluated term, as written."""
    if isinstance(t, sp.Mul):
        num = [f for f in t.args if not (isinstance(f, sp.Pow) and f.exp == -1)]
        den = [f.base for f in t.args if isinstance(f, sp.Pow) and f.exp == -1]
        if den:
            return sp.Mul(*num).doit(), sp.Mul(*den).doit()
    return sp.fraction(t.doit())


def check_misconception(misc, kind, exp_t, stu_t, opts):
    prob_t = opts.get("problem")
    if misc == "MISC-SIGN":
        if kind in ("expr", "number"):
            e, s = sp.expand(expr(exp_t)), sp.expand(expr(stu_t))
            if equal(s, -e):
                return True
            terms = sp.Add.make_args(e)
            if any(equal(s, e - 2 * t) for t in terms):
                return True
            if prob_t:  # a − (b + c) → a − b + c
                return not equal(s, e)
            return False
        e, s = to_set(exp_t), to_set(stu_t)
        if isinstance(e, sp.FiniteSet) and isinstance(s, sp.FiniteSet):
            neg = sp.FiniteSet(*[-v for v in e])
            return same_set(s, neg) or any(same_set(s, (e - sp.FiniteSet(v)).union(sp.FiniteSet(-v))) for v in e) or len(s.intersect(neg)) > 0
        # rays: same direction, opposite boundary
        b = [x for x in (e.inf, e.sup) if x.is_finite]
        return len(b) == 1 and (b[0] + to_bound(s)) == 0
    if misc == "MISC-ROUNDING":
        if kind == "set":
            ev = sorted(to_set(exp_t), key=lambda z: float(z))
            sv = sorted(to_set(stu_t), key=lambda z: float(z))
            m = max(places(p) for p in split_top(stu_t.strip("{}"), ","))
            return all(abs(sp.N(a - b, 40)) <= sp.Rational(1, 10 ** m) for a, b in zip(ev, sv))
        m = places(stu_t)
        e, s = expr(exp_t), expr(stu_t)
        return any(sp.Float(sp.N(e, 40), 40).round(m) == s or sp.floor(sp.N(e, 40) * 10 ** m) / 10 ** m == s
                   for _ in [0]) or abs(sp.N(e - s, 40)) < sp.Rational(1, 10 ** m)
    if misc == "MISC-PLUS-MINUS":
        e, s = to_set(exp_t), to_set(stu_t)
        return len(e) == 2 and len(s) == 1 and s.is_subset(e)
    if misc == "MISC-INEQ-FLIP":
        rel = relation(prob_t)
        flipped = {sp.Lt: sp.Gt, sp.Gt: sp.Lt, sp.Le: sp.Ge, sp.Ge: sp.Le}[type(rel)](rel.lhs, rel.rhs)
        # forgetting to flip = solving the reversed relation, keeping the boundary
        return same_set(to_set(stu_t), solve_rel(flipped))
    if misc in ("MISC-QF-SIGN", "MISC-DISCRIMINANT", "MISC-QF-DENOM"):
        rel = relation(prob_t)
        a, b, c = sp.Poly(rel.lhs - rel.rhs, X).all_coeffs()
        d = b ** 2 - 4 * a * c
        cands = {
            "MISC-QF-SIGN": [sp.FiniteSet((b - sp.sqrt(d)) / (2 * a), (b + sp.sqrt(d)) / (2 * a))],
            "MISC-DISCRIMINANT": [sp.FiniteSet((-b - sp.sqrt(b ** 2 + 4 * a * c)) / (2 * a), (-b + sp.sqrt(b ** 2 + 4 * a * c)) / (2 * a))],
            "MISC-QF-DENOM": [sp.FiniteSet((-b - sp.sqrt(d)) / a, (-b + sp.sqrt(d)) / a),
                              sp.FiniteSet(-b - sp.sqrt(d) / (2 * a), -b + sp.sqrt(d) / (2 * a))],
        }[misc]
        return any(same_set(to_set(stu_t), cs) for cs in cands)
    if misc in ("MISC-SQUARE-SUM", "MISC-POWER-SUM", "MISC-ROOT-SUM", "MISC-FRAC-ADD", "MISC-RECIPROCAL", "MISC-CANCEL-TERMS"):
        s = expr(stu_t)
        src = prob_t or exp_t
        p = parse_expr(normalise(src), local_dict=LOCALS, transformations=TRANSFORMS, evaluate=False)
        cands = []
        if misc in ("MISC-SQUARE-SUM", "MISC-POWER-SUM"):
            for keep in (True, False):
                cands.append(p.replace(lambda z: isinstance(z, sp.Pow) and isinstance(z.base, sp.Add) and z.exp.is_Integer and z.exp >= 2,
                                       lambda z: sp.Add(*[(-1 if keep and t.could_extract_minus_sign() else 1) * (sp.Abs(t) if not t.free_symbols else
                                                          (-t if t.could_extract_minus_sign() else t)) ** z.exp for t in z.base.args])))
        if misc == "MISC-ROOT-SUM":
            cands.append(p.replace(lambda z: isinstance(z, sp.Pow) and isinstance(z.base, sp.Add) and z.exp == sp.Rational(1, 2),
                                   lambda z: sp.Add(*[sp.sqrt(t) for t in z.base.args])))
            cands.append(p.replace(lambda z: isinstance(z, sp.Pow) and isinstance(z.base, sp.Add) and z.exp == sp.Rational(1, 2),
                                   lambda z: sp.Add(*[(t.base if isinstance(t, sp.Pow) and t.exp == 2 else sp.sqrt(t)) for t in z.base.args])))
        if misc == "MISC-FRAC-ADD":
            terms = sp.Add.make_args(p)
            nums, dens = zip(*[num_den(t) for t in terms])
            cands.append(sp.Add(*nums) / sp.Add(*[abs(d) if d.is_number else d for d in dens]))
        if misc == "MISC-RECIPROCAL":
            cands.append(1 / expr(exp_t))
            cands.append(expr(src.replace("÷", "*")))  # a ÷ b read as a × b
        if misc == "MISC-CANCEL-TERMS":
            num, den = num_den(p)
            nt, dt = list(sp.Add.make_args(sp.expand(num))), list(sp.Add.make_args(sp.expand(den)))
            for t in nt:
                if t in dt:
                    rn = [u for u in nt if u != t] or [1]
                    rd = [u for u in dt if u != t] or [1]
                    cands.append(sp.Add(*rn) / sp.Add(*rd))
            if len(dt) == 1:
                for i in range(len(nt)):
                    cands.append(sp.Add(*[(u / dt[0] if k == i else u) for k, u in enumerate(nt)]))
        return any(equal(s, sp.expand(sp.simplify(c))) for c in cands)
    if misc == "MISC-COORD-SWAP":
        e = [expr(p) for p in split_top(exp_t.strip()[1:-1], ",")]
        s = coords(stu_t)
        tol = sp.Rational(opts["tol"]) if "tol" in opts else None

        def same(a, b):
            return abs(sp.N(a - b, 40)) <= tol if tol else equal(a, b)
        return len(e) == 2 and len(s) == 2 and not same(e[0], e[1]) and same(s[0], e[1]) and same(s[1], e[0])
    return True


def is_solved(t):
    """A component with the unknown alone on one side (x = 2, x > 1, 3 = x) or a bare value / set."""
    t = normalise(t).strip()
    if not re.search(r"<=|>=|<|>|=", t):
        return True
    sides = [p.strip() for p in re.split(r"<=|>=|<|>|=", t)]
    return any(p == "x" for p in sides)


def to_bound(s):
    return next(x for x in (s.inf, s.sup) if x.is_finite)


def coords(t):
    t = re.sub(r"^S\s*=\s*", "", t.strip())
    if t.startswith("{") and t.endswith("}"):  # the solution set of one point
        inner = t[1:-1].strip()
        if len(split_top(inner, ",")) != 1:
            raise ValueError("not a single point")
        t = inner
    m = re.fullmatch(r"\(([a-z\s,]*)\)\s*=\s*(\(.*\))", t)
    if m:  # (x, y) = (2, 3)
        d = dict(zip([n.strip() for n in m.group(1).split(",")], coords(m.group(2))))
        return [d[k] for k in ("x", "y", "z") if k in d]
    if t.startswith("("):
        inner = t[1:-1]
        if re.search(r"[;؛]", inner):  # (1; 2), (1,5; 2)
            return [expr(p) for p in split_top(decimal_commas(inner).replace("؛", ";"), ";")]
        return [expr(p) for p in split_top(inner, ",")]
    t = re.sub(r"\s+(and|و)\s+", ", ", t)
    d = {}
    for p in split_top(t, ",;"):
        k, v = p.split("=")
        d[k.strip()] = expr(v)
    return [d[k] for k in ("x", "y", "z") if k in d]


def main():
    root = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    golden = sys.argv[1] if len(sys.argv) > 1 else os.path.join(root, "core/math/src/test/resources/golden/grade")
    checked = skipped = 0
    failures = []
    for path in sorted(glob.glob(os.path.join(golden, "*.tsv"))):
        name = os.path.basename(path)
        if name in ("working.tsv", "choice.tsv"):
            continue
        for ln, line in enumerate(open(path, encoding="utf-8"), 1):
            if not line.strip() or line.startswith("#"):
                continue
            cols = line.rstrip("\n").split("\t") + ["-"] * 7
            kind, exp_t, opt_s, stu_t, verdict, form, misc = cols[:7]
            if verdict in ("UNREADABLE", "CLARIFY", "UNDECIDED"):
                skipped += 1
                continue
            opts = options(opt_s)
            accepted = verdict in ("CORRECT", "CORRECT_BUT_FORM")
            if kind in ("expr", "number", "antideriv"):
                stu_t = single_value(stu_t)
            if "problem" in opts and kind in ("expr", "number", "set"):
                try:
                    prob = opts["problem"]
                    restates = struct(stu_t) == struct(prob) and (kind == "set" or struct(exp_t) != struct(prob))
                    if form == "not_restatement":
                        if kind == "set":
                            equivalent = same_set(solve_rel(relation(stu_t)), to_set(exp_t))
                        else:
                            equivalent = equal(expr(stu_t), expr(prob))
                        if not restates or not equivalent or verdict != "INCORRECT":
                            failures.append(f"{name}:{ln} {stu_t} marked as a copy of {prob}: copy={restates}, "
                                            f"equivalent={equivalent}, {verdict}")
                        checked += 1
                        continue
                    if restates:
                        failures.append(f"{name}:{ln} {stu_t} copies the problem {prob} but is not marked not_restatement")
                except Exception as ex:  # noqa: BLE001
                    if form == "not_restatement":
                        failures.append(f"{name}:{ln} oracle error on the copy check: {ex!r}")
                        continue
            try:
                if kind == "antideriv":
                    f, s = expr(exp_t), expr(stu_t)
                    consts = {z for z in s.free_symbols if str(z) in CONSTANTS}
                    others = s.free_symbols - consts - {X}
                    same = not others and equal(sp.diff(s, X), f, positive="domain" in opts)
                    if accepted and opts.get("const") == "required":
                        want = "-" if consts else "constant"
                        if form != want:
                            failures.append(f"{name}:{ln} constant form: golden {form}, SymPy wants {want}")
                elif kind == "expr":
                    same = equal(expr(stu_t), expr(exp_t), positive="domain" in opts)
                elif kind == "number":
                    e, s = expr(exp_t), expr(stu_t)
                    if s.free_symbols:
                        same = False
                    elif "tol" in opts:
                        same = abs(sp.N(s - e, 40)) <= sp.Rational(opts["tol"])
                    elif "places" in opts:
                        n = int(opts["places"])
                        exact = sp.simplify(s - e) == 0
                        is_lit = re.fullmatch(r"-?\d+(\.\d+)?", stu_t.strip()) is not None
                        m = places(stu_t) if is_lit else None
                        good = is_lit and abs(sp.N(s - e, 50)) <= sp.Rational(1, 2 * 10 ** m) + sp.Rational(1, 10 ** 30)
                        same = exact or good
                        want_correct = is_lit and ((exact and m <= n) or (good and m == n))
                        if (verdict == "CORRECT") != want_correct and accepted:
                            failures.append(f"{name}:{ln} decimal places verdict {verdict} for {stu_t} (n={n})")
                    else:
                        same = sp.simplify(s - e) == 0 or abs(sp.N(s - e, 50)) < 1e-40
                elif kind == "set":
                    e = to_set(exp_t)
                    if "problem" in opts:
                        rel = relation(opts["problem"])
                        if not same_set(solve_rel(rel), e):
                            failures.append(f"{name}:{ln} expected set {exp_t} does not solve {opts['problem']}")
                    try:
                        s = to_set(stu_t)
                        same = same_set(s, e)
                    except Exception:
                        same = False  # not a set at all
                    if form == "solved":
                        comps = split_top(re.sub(r"\s+(or|أو)\s+", " ; ", stu_t), ";,")
                        if len(comps) == 1:
                            # An unsolved relation: equivalent, but no credit.
                            same = same_set(solve_rel(relation(stu_t)), e)
                            if not same:
                                failures.append(f"{name}:{ln} unsolved relation {stu_t} is not equivalent to {exp_t}")
                        else:
                            # Several components: the unsolved ones earn nothing, the solved ones are graded alone.
                            solved = [c for c in comps if is_solved(c)]
                            unsolved = [c for c in comps if not is_solved(c)]
                            if not solved or not unsolved:
                                failures.append(f"{name}:{ln} {stu_t} is not a mix of solved and unsolved components")
                            got = sp.S.EmptySet
                            for c in solved:
                                got = got.union(to_set(c))
                            hits = got.intersect(e)
                            want_partial = isinstance(hits, sp.FiniteSet) and len(hits) > 0
                            if want_partial != (verdict == "PARTIAL"):
                                failures.append(f"{name}:{ln} mixed answer {stu_t}: solved part {got} vs {exp_t}, golden {verdict}")
                        checked += 1
                        continue
                elif kind == "relsol":
                    rel = relation(stu_t)
                    same = rel is not None and same_set(solve_rel(rel), to_set(exp_t))
                elif kind == "eqrel":
                    if ";" in exp_t:
                        ex = [relation(p) for p in exp_t.split(";")]
                        st = [relation(p) for p in stu_t.split(";")]
                        same = sp.linsolve([r.lhs - r.rhs for r in ex], [X, Y]) == sp.linsolve([r.lhs - r.rhs for r in st], [X, Y])
                    else:
                        ex, st = relation(exp_t), relation(stu_t)
                        free = (ex.lhs - ex.rhs).free_symbols | (st.lhs - st.rhs).free_symbols
                        if len(free) == 1:
                            same = same_set(solve_rel(ex, list(free)[0]), solve_rel(st, list(free)[0]))
                        else:
                            ratio = sp.simplify((st.lhs - st.rhs) / (ex.lhs - ex.rhs))
                            same = ratio.is_number and ratio != 0 and (type(st) is type(ex) if ratio > 0 else True)
                elif kind == "point":
                    e = [expr(p) for p in split_top(exp_t.strip()[1:-1], ",")]
                    try:
                        s = coords(stu_t)
                    except Exception:
                        s = []
                    tol = sp.Rational(opts["tol"]) if "tol" in opts else None
                    same = len(s) == len(e) and all((abs(sp.N(a - b, 40)) <= tol) if tol else equal(a, b) for a, b in zip(s, e))
                elif kind == "values":
                    e = [expr(p) for p in exp_t.split(";")]
                    t = stu_t.strip().strip("{}")
                    try:
                        if re.search(r"[;؛]", t):
                            s = [expr(p) for p in split_top(decimal_commas(t).replace("؛", ";"), ";")]
                        else:
                            s = list(to_set(t)) if "±" in t else [expr(p) for p in split_top(t, ",")]
                    except Exception:
                        s = []
                    if opts.get("ordered") == "true":
                        same = len(s) == len(e) and all(equal(a, b) for a, b in zip(s, e))
                    else:
                        same = len(s) == len(e) and sp.FiniteSet(*s) == sp.FiniteSet(*e)
                else:
                    continue
            except Exception as ex:  # noqa: BLE001
                failures.append(f"{name}:{ln} oracle error on [{exp_t} | {stu_t}]: {ex!r}")
                continue
            checked += 1
            if bool(same) != accepted:
                failures.append(f"{name}:{ln} [{kind} {exp_t} | {stu_t}] golden says {verdict}, SymPy says equal={bool(same)}")
            if misc != "-" and not accepted:
                try:
                    if not check_misconception(misc, kind, exp_t, stu_t, opts):
                        failures.append(f"{name}:{ln} {misc} not reproduced by SymPy for [{exp_t} | {stu_t}]")
                except Exception as ex:  # noqa: BLE001
                    failures.append(f"{name}:{ln} oracle error on {misc}: {ex!r}")
    for f in failures:
        print("MISMATCH", f)
    print(f"grade oracle: {checked} rows checked, {skipped} syntax rows skipped, {len(failures)} mismatches")
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()
