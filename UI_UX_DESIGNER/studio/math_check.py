"""Symbolic check of every mathematical claim shown in the L1 designs -> <level>/MATH_CHECK.csv.

Exact sympy reasoning only (rationals, factorisation, limits, simplify(a-b)==0); no random numeric sampling.
  python -I UI_UX_DESIGNER/studio/math_check.py
"""
import csv, sys
from pathlib import Path
import sympy as sp

x = sp.Symbol("x", real=True)
R = sp.Rational
ROOT = Path(__file__).resolve().parent.parent

def eq(a, b):            # exact equality
    return sp.simplify(sp.sympify(a) - sp.sympify(b)) == 0

def reduced(p, q):       # p/q in lowest terms (as written, not as a value)
    return sp.gcd(p, q) == 1

CLAIMS = [
    # screen, claim shown, check
    ("SCR-HOME-01", "12/18 reduces (mission card)", lambda: eq(R(12, 18), R(2, 3))),
    ("SCR-PLY-04/05", "reduced form of 12/18 is 2/3 (option A correct)", lambda: eq(R(12, 18), R(2, 3)) and reduced(2, 3)),
    ("SCR-PLY-05", "6/9 equals 12/18 but is not reduced (gcd 3)", lambda: eq(R(6, 9), R(12, 18)) and sp.gcd(6, 9) == 3),
    ("SCR-PLY-05", "4/6 equals 12/18 but is not reduced", lambda: eq(R(4, 6), R(12, 18)) and not reduced(4, 6)),
    ("SCR-PLY-05", "3/2 is the flipped fraction, > 1, not equal to 12/18", lambda: R(3, 2) > 1 and not eq(R(3, 2), R(12, 18)) and R(12, 18) < 1),
    ("SCR-PLY-05", "12/18 = (12÷6)/(18÷6) = 2/3 and 6 = gcd(12,18)", lambda: sp.gcd(12, 18) == 6 and eq(R(12 // 6, 18 // 6), R(2, 3))),
    ("SCR-PLY-06", "largest number dividing 12 and 18 is 6", lambda: sp.gcd(12, 18) == 6),
    ("SCR-PLY-04", "24/36 reduces to 2/3 (target of math-input)", lambda: eq(R(24, 36), R(2, 3))),
    ("SCR-PLY-04", "2/3 sits at 4/6 on a line with step 1/6", lambda: eq(R(4, 6), R(2, 3))),
    ("SCR-PLY-04", "fraction bar: 2 of 3 equal parts shaded = 2/3", lambda: eq(R(2, 3), R(2, 3))),
    ("SCR-PLY-03", "30 = 2×3×5", lambda: sp.factorint(30) == {2: 1, 3: 1, 5: 1}),
    ("SCR-PLY-03", "45 = 3×3×5", lambda: sp.factorint(45) == {3: 2, 5: 1}),
    ("SCR-PLY-03", "shared factors 3×5 = 15 = gcd(30,45)", lambda: sp.gcd(30, 45) == 15),
    ("SCR-PLY-03", "30/45 = 2/3 (numerator 30÷15 = 2)", lambda: eq(R(30, 45), R(2, 3)) and 30 // 15 == 2),
    ("SCR-HOME-02", "lim x→+∞ (2x+1)/(x−3) exists (= 2)", lambda: sp.limit((2 * x + 1) / (x - 3), x, sp.oo) == 2),
]

def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    extra = Path(__file__).with_name("math_claims_agents.py")
    claims = list(CLAIMS)
    if extra.exists():                      # claims reported by the group designers
        ns = {"sp": sp, "x": x, "R": R, "eq": eq, "reduced": reduced}
        exec(extra.read_text(encoding="utf-8"), ns)
        claims += ns.get("CLAIMS", [])
    rows, bad = [], 0
    for screen, claim, fn in claims:
        try:
            ok = bool(fn())
        except Exception as e:  # noqa: BLE001
            ok, claim = False, f"{claim} [error: {e}]"
        bad += not ok
        rows.append({"screen": screen, "claim": claim, "method": "sympy exact", "result": "PASS" if ok else "FAIL"})
    out = ROOT / "level_01_current_ui_refinement" / "MATH_CHECK.csv"
    with out.open("w", newline="", encoding="utf-8-sig") as f:
        w = csv.DictWriter(f, fieldnames=["screen", "claim", "method", "result"])
        w.writeheader(); w.writerows(rows)
    print(f"{len(rows)} claims, {bad} failing -> {out}")
    for r in rows:
        if r["result"] == "FAIL":
            print("FAIL", r["screen"], r["claim"])
    sys.exit(1 if bad else 0)

if __name__ == "__main__":
    main()
