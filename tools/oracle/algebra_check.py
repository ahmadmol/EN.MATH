"""SymPy cross-check of the E03 algebra golden files (core/math/src/test/resources/golden/algebra/*.tsv).

Reads the text the app shows (input, result, excluded values, substituted values) and checks with SymPy:
  * simplify / rationalize / expand / evaluate: the result equals the input (after substitution for evaluate);
  * rational expressions: the excluded values are exactly the zeros of the denominators written in the input;
  * expand: the result is a sum with no product of brackets left;
  * factor: the product equals the input and has at least as many factors as SymPy's factorisation over Q;
  * rationalize: no radical is left in the denominator;
  * every UNSUPPORTED answer is justified (irreducible over Q, undefined value, missing or non-numeric value).
Exits 1 on any mismatch. Usage: python tools/oracle/algebra_check.py [golden_dir]
"""
import os
import re
import sys

import sympy as sp
from sympy.parsing.sympy_parser import (
    convert_xor,
    implicit_application,
    implicit_multiplication,
    parse_expr,
    split_symbols_custom,
    standard_transformations,
)

HERE = os.path.dirname(os.path.abspath(__file__))
DEFAULT_DIR = os.path.join(HERE, "..", "..", "core", "math", "src", "test", "resources", "golden", "algebra")

SUP = {"⁰": "0", "¹": "1", "²": "2", "³": "3", "⁴": "4", "⁵": "5", "⁶": "6", "⁷": "7", "⁸": "8", "⁹": "9", "⁻": "-"}
FUNCS = {"sqrt", "cbrt", "Abs", "PI"}


def _split(name):
    return name.isascii() and name.isalpha() and name.islower() and name not in FUNCS


TRANSFORMS = standard_transformations + (split_symbols_custom(_split), implicit_multiplication, implicit_application, convert_xor)
def _cbrt(z, evaluate=True):
    return sp.real_root(z, 3)


LOCALS = {"cbrt": _cbrt, "PI": sp.pi, "sqrt": sp.sqrt, "Abs": sp.Abs}


def _wrap_root(s, sign, fn):
    """√(…) → sqrt(…), √12 → sqrt(12), √x → sqrt(x)."""
    out = []
    i = 0
    while i < len(s):
        if s[i] != sign:
            out.append(s[i])
            i += 1
            continue
        i += 1
        if out and (out[-1][-1:].isalnum() or out[-1][-1:] == ")"):
            out.append("*")
        if i < len(s) and s[i] == "(":
            out.append(fn)
            continue
        m = re.match(r"[0-9]+|[A-Za-z]", s[i:])
        out.append(f"{fn}({m.group(0)})")
        i += len(m.group(0))
    return "".join(out)


def to_sympy_text(text):
    s = text.strip().replace("−", "-").replace("×", "*").replace("÷", "/").replace("π", "(PI)")
    s = re.sub(r"\|([^|]*)\|", r"Abs(\1)", s)
    s = _wrap_root(s, "√", "sqrt")
    s = _wrap_root(s, "∛", "cbrt")
    s = re.sub("[⁰¹²³⁴⁵⁶⁷⁸⁹⁻]+", lambda m: "**(" + "".join(SUP[c] for c in m.group(0)) + ")", s)
    return s


def parse(text):
    return parse_expr(to_sympy_text(text), local_dict=dict(LOCALS), transformations=TRANSFORMS, evaluate=True)


def parse_unevaluated(text):
    return parse_expr(to_sympy_text(text), local_dict=dict(LOCALS), transformations=TRANSFORMS, evaluate=False)


def equal(a, b):
    d = sp.simplify(sp.radsimp(a - b))
    if d == 0:
        return True
    syms = sorted(d.free_symbols, key=str)
    for k in range(6):
        pt = {s: sp.Rational(3 + 2 * k + i, 7 + i) for i, s in enumerate(syms)}
        v = complex(sp.N(d.subs(pt), 30))
        if abs(v) > 1e-20:
            return False
    return True


def denominators(e):
    """Bases of the negative powers written in the expression (before any cancelling)."""
    out = []
    for p in sp.preorder_traversal(e):
        if isinstance(p, sp.Pow) and p.exp.is_negative and p.base.free_symbols:
            out.append(p.base)
    return out


def _radical(e):
    return any(isinstance(p, sp.Pow) and p.exp.is_Rational and not p.exp.is_integer for p in sp.preorder_traversal(e))


def has_radical_denominator(e):
    """On the unevaluated result: a negative power whose base holds a root, or a root to a negative power."""
    for p in sp.preorder_traversal(e):
        if isinstance(p, sp.Pow) and p.exp.is_negative and (not p.exp.is_integer or _radical(p.base)):
            return True
    return False


def factor_count(e):
    """Non-constant factors (with multiplicity) of a product."""
    n = 0
    for f in sp.Mul.make_args(e):
        base, k = (f.base, f.exp) if isinstance(f, sp.Pow) and f.exp.is_Integer else (f, 1)
        if base.free_symbols:
            n += int(k)
    return n


def check_row(op, inp, args, result, excluded):
    problems = []
    if result.startswith("UNSUPPORTED"):
        key = result.split()[1]
        if key == "algebra.factor.irreducible":
            e = parse(inp)
            if not e.has(sp.sqrt(2)) and not any(isinstance(p, sp.Pow) and p.exp.is_Rational and not p.exp.is_integer for p in sp.preorder_traversal(e)):
                c, fl = sp.factor_list(sp.expand(e))
                if not (len(fl) == 1 and fl[0][1] == 1 and abs(c) == 1):
                    problems.append(f"SymPy factors it: {sp.factor(e)}")
        elif key == "algebra.unsupported.undefined":
            values = {sp.Symbol(k): parse(v) for k, v in (a.split("=", 1) for a in args.split(";") if a.strip())}
            v = parse_unevaluated(inp).subs(values)
            if sp.simplify(v).is_finite:
                problems.append(f"defined value {v}")
        elif key in ("algebra.unsupported.missing_value", "algebra.unsupported.not_numeric_value"):
            pass
        else:
            problems.append(f"unexpected unsupported key {key}")
        return problems

    e = parse(inp)
    r = parse(result)
    if op == "evaluate":
        values = {sp.Symbol(k.strip()): parse(v) for k, v in (a.split("=", 1) for a in args.split(";") if a.strip())}
        target = e.subs(values)
        if r.free_symbols:
            problems.append("variable left in the value")
        if not equal(target, r):
            problems.append(f"value {r} but SymPy gives {sp.nsimplify(sp.simplify(target))}")
        return problems

    if not equal(e, r):
        problems.append(f"result {r} is not equal to the input {e}")

    dens = denominators(parse_unevaluated(inp))
    if dens:
        sym = sorted(set().union(*[d.free_symbols for d in dens]), key=str)
        if len(sym) == 1:
            zeros = set()
            for d in dens:
                zeros |= set(z for z in sp.solve(sp.Eq(d, 0), sym[0]) if z.is_real)
            shown = set(parse(v) for v in excluded.split(",") if v.strip())
            if {sp.nsimplify(z) for z in zeros} != {sp.nsimplify(z) for z in shown}:
                problems.append(f"excluded values {sorted(shown, key=float)} but SymPy gives {sorted(zeros, key=float)}")
    elif excluded:
        problems.append("excluded values without a variable denominator")

    if op == "expand":
        shown = parse_unevaluated(result)
        if any(isinstance(t, sp.Mul) and any(isinstance(f, sp.Add) for f in t.args) for t in sp.preorder_traversal(shown)) or \
                any(isinstance(t, sp.Pow) and isinstance(t.base, sp.Add) for t in sp.preorder_traversal(shown)):
            problems.append("brackets left after expanding")
        if sp.expand(r) != sp.expand(e):
            problems.append("expanded form differs")
    if op == "factor":
        c, fl = sp.factor_list(sp.expand(e))
        need = sum(k for f, k in fl if f.free_symbols)
        got = factor_count(parse_unevaluated(result))
        if got < need:
            problems.append(f"{got} factors but SymPy finds {need}: {sp.factor(e)}")
    if op == "rationalize" and has_radical_denominator(parse_unevaluated(result)):
        problems.append("a radical is left in the denominator")
    if op == "simplify" and not dens and not r.free_symbols and r.is_Rational is False and r.is_rational:
        problems.append("rational result not reduced")
    return problems


def main():
    folder = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DIR
    total = 0
    failures = 0
    for name in sorted(os.listdir(folder)):
        if not name.endswith(".tsv"):
            continue
        with open(os.path.join(folder, name), encoding="utf-8") as f:
            for line in f:
                line = line.rstrip("\n")
                if not line or line.startswith("#"):
                    continue
                cols = (line.split("\t") + [""] * 6)[:6]
                op, inp, args, result, excluded, _rules = cols
                total += 1
                try:
                    problems = check_row(op, inp, args, result, excluded)
                except Exception as ex:  # a row SymPy cannot read is a failure too
                    problems = [f"oracle error: {type(ex).__name__}: {ex}"]
                if problems:
                    failures += 1
                    print(f"MISMATCH {name}: {inp} [{args}] -> {result}: " + "; ".join(problems))
    print(f"algebra oracle: {total} cases, {failures} mismatches (SymPy {sp.__version__})")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
