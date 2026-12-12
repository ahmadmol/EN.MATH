"""SymPy oracle for the calculator golden files (E03, package calculator).

Reads core/math/src/test/resources/golden/calculator/*.tsv and checks every row independently with SymPy:
- the exact column (SymPy syntax) equals the value of the input;
- the decimal column is the value rounded to 34 significant digits, then half up to `decimals` places, in the
  engine's display rules (plain for 1e-7 <= |x| < 1e15, otherwise `m × 10ⁿ`);
- the shown column (EXACT display) has the same value;
- an error row has no finite real value in SymPy (or a magnitude >= 1e1000 for OVERFLOW; the rule itself for
  0^0, factorial and C(n, k) domains, where SymPy's conventions differ from school mathematics).
The input is translated to SymPy syntax here, independently of the Kotlin parser; the `sympy` column overrides the
translation where the school notation has no simple textual equivalent. Exit status 1 on any mismatch.

Usage: python tools/oracle/calculator_check.py
"""
import pathlib
import re
import sys
from decimal import ROUND_HALF_EVEN, ROUND_HALF_UP, Context, Decimal

import sympy as sp
from sympy.parsing.sympy_parser import (
    convert_xor,
    factorial_notation,
    implicit_multiplication_application,
    parse_expr,
    rationalize,
    standard_transformations,
)

ROOT = pathlib.Path(__file__).resolve().parents[2]
GOLDEN = ROOT / "core" / "math" / "src" / "test" / "resources" / "golden" / "calculator"
TRANSFORMS = standard_transformations + (rationalize, convert_xor, factorial_notation, implicit_multiplication_application)
SUPER = str.maketrans("⁰¹²³⁴⁵⁶⁷⁸⁹⁻", "0123456789-")
OVERFLOW = sp.Integer(10) ** 1000


def local_dict(angle):
    deg = angle == "DEG"
    k = sp.pi / 180 if deg else sp.Integer(1)
    back = 180 / sp.pi if deg else sp.Integer(1)
    return {
        "e": sp.E,
        "pi": sp.pi,
        "ln": sp.log,
        "log": lambda x: sp.log(x, 10),
        "exp": sp.exp,
        "abs": sp.Abs,
        "sqrt": sp.sqrt,
        "root": lambda a, n: sp.real_root(a, n),
        "real_root": sp.real_root,
        "binomial": sp.binomial,
        "ff": sp.ff,
        "sin": lambda a: sp.sin(a * k),
        "cos": lambda a: sp.cos(a * k),
        "tan": lambda a: sp.tan(a * k),
        "cot": lambda a: sp.cot(a * k),
        "asin": lambda a: sp.asin(a) * back,
        "acos": lambda a: sp.acos(a) * back,
        "atan": lambda a: sp.atan(a) * back,
    }


def translate(text, angle):
    t = text.replace("×", "*").replace("·", "*").replace("÷", "/").replace("−", "-").replace("π", "pi")
    t = t.replace("²", "**2").replace("³", "**3")
    t = re.sub(r"√(\d+(?:\.\d+)?)", r"sqrt(\1)", t)
    t = re.sub(r"√(pi|e)\b", r"sqrt(\1)", t)
    t = t.replace("√(", "sqrt(")
    t = t.replace("°", "*pi/180" if angle == "RAD" else "")
    t = re.sub(r"\bC\(", "binomial(", t)
    t = re.sub(r"\bP\(", "ff(", t)
    return t


def value_of(row):
    angle = row["angle"]
    src = row["sympy"] or translate(row["input"], angle)
    return parse_expr(src, local_dict=local_dict(angle), transformations=TRANSFORMS)


def shown_value(text, angle):
    t = text.replace("°", "").replace("−", "-").replace("π", "pi").translate(SUPER)
    t = re.sub(r"(\d+(?:\.\d+)?)", lambda m: f"Rational('{m.group(1)}')", t)
    t = re.sub(r"√(Rational\('[^']*'\)|\([^()]*\)|pi|e)", r"sqrt(\1)", t)
    t = re.sub(r"(pi|e|\))(\d+|Rational\('\d+'\))", r"\1**\2", t)
    t = re.sub(r"e(Rational\('\d+'\))", r"e**\1", t)
    return parse_expr(t, local_dict={"e": sp.E, "pi": sp.pi, "sqrt": sp.sqrt, "Rational": sp.Rational}, transformations=TRANSFORMS)


def same(a, b):
    try:
        if sp.simplify(a - b) == 0:
            return True
    except Exception:
        pass
    d = sp.N(a - b, 60)
    return d.is_number and abs(d) < sp.Float("1e-40", 60)


def superscript(n):
    return ("⁻" if n < 0 else "") + "".join("⁰¹²³⁴⁵⁶⁷⁸⁹"[int(c)] for c in str(abs(n)))


def plain(d):
    s = format(d.normalize(), "f")
    return s


def display_decimal(value, decimals):
    x = Context(prec=34, rounding=ROUND_HALF_EVEN).plus(Decimal(str(sp.N(value, 60))))
    if x == 0:
        return "0"
    sign = "−" if x < 0 else ""
    exp = x.adjusted()
    q = Decimal(1).scaleb(-decimals)
    if -7 <= exp < 15:
        r = x.quantize(q, rounding=ROUND_HALF_UP)
        if r != 0:
            return sign + plain(abs(r))
    m = abs(x).scaleb(-exp).quantize(q, rounding=ROUND_HALF_UP)
    if m >= 10:
        exp += 1
        m = abs(x).scaleb(-exp).quantize(q, rounding=ROUND_HALF_UP)
    return sign + plain(m) + " × 10" + superscript(exp)


def finite_real(v):
    if not isinstance(v, sp.Basic) or not getattr(v, "is_number", False):
        return False
    if v.has(sp.zoo, sp.oo, -sp.oo, sp.nan):
        return False
    n = sp.N(v, 30)
    return n.is_real is True and n.is_finite is True


def check_error(row):
    code = row["error"].split("@")[0]
    angle = row["angle"]
    if code == "ZERO_POWER_ZERO":
        e = parse_expr(translate(row["input"], angle), transformations=TRANSFORMS, evaluate=False)
        return any(p.base == 0 and p.exp == 0 for p in e.atoms(sp.Pow)) or "0^0" in row["input"].replace(" ", "")
    if code in ("FACTORIAL_DOMAIN", "COMBINATION_DOMAIN") and row["sympy"].startswith("check:"):
        return bool(sp.sympify(row["sympy"][len("check:"):]))
    try:
        v = value_of(row)
    except Exception:
        return code in ("SYNTAX", "NOT_A_NUMBER")
    if code == "OVERFLOW":
        return finite_real(v) and abs(v) >= OVERFLOW
    if code in ("SYNTAX", "NOT_A_NUMBER", "UNKNOWN_VARIABLE"):
        return not (isinstance(v, sp.Basic) and v.is_number)
    return not finite_real(v)


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    rows = 0
    failures = []
    for path in sorted(GOLDEN.glob("*.tsv")):
        lines = [l for l in path.read_text(encoding="utf-8").splitlines() if l.strip() and not l.startswith("#")]
        header = lines[0].split("\t")
        for n, line in enumerate(lines[1:], start=2):
            cells = line.split("\t")
            row = {h: (cells[i].strip() if i < len(cells) else "") for i, h in enumerate(header)}
            rows += 1
            where = f"{path.name}:{row['input']}"
            try:
                if row["error"] != "-":
                    if not check_error(row):
                        failures.append(f"{where}: SymPy has a value but the engine reports {row['error']}")
                    continue
                v = value_of(row)
                if not finite_real(v):
                    failures.append(f"{where}: SymPy finds no finite real value ({v})")
                    continue
                if row["exact"] != "-" and not same(sp.sympify(row["exact"]), v):
                    failures.append(f"{where}: exact {row['exact']} != {v}")
                want = display_decimal(v, int(row["decimals"]))
                if row["decimal"] != want:
                    failures.append(f"{where}: decimal {row['decimal']} != SymPy {want}")
                shown = row["shown"]
                if row["exact"] == "-":
                    if shown.rstrip("°") != row["decimal"]:
                        failures.append(f"{where}: shown {shown} is not the decimal {row['decimal']}")
                elif not same(shown_value(shown, row["angle"]), v):
                    failures.append(f"{where}: shown {shown} != {v}")
            except Exception as ex:  # noqa: BLE001 - report and continue
                failures.append(f"{where}: oracle error {type(ex).__name__}: {ex}")
    print(f"calculator oracle: {rows} rows, {len(failures)} mismatches")
    for f in failures:
        print("  " + f)
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
