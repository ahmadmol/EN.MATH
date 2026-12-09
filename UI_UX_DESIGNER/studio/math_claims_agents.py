# Math claims shown in the group screens (read by math_check.py; sp, x, R, eq, reduced are provided).
f_asm = x - 1 + 4 / (x + 1)
g = x**2 - 4 * x + 3
CLAIMS = [
    # ---------- tools ----------
    ("SCR-TOL-02", "sin(π/3) = √3/2 ≈ 0.8660254038", lambda: eq(sp.sin(sp.pi / 3), sp.sqrt(3) / 2) and abs(float(sp.sqrt(3) / 2) - 0.8660254038) < 1e-10),
    ("SCR-TOL-02", "cos(π) = −1", lambda: sp.cos(sp.pi) == -1),
    ("SCR-TOL-02", "√12 = 2√3 ≈ 3.464101615", lambda: eq(sp.sqrt(12), 2 * sp.sqrt(3)) and abs(float(sp.sqrt(12)) - 3.464101615) < 1e-9),
    ("SCR-TOL-02", "1/3 + 1/6 = 1/2 (steps 2/6 + 1/6 = 3/6)", lambda: eq(R(1, 3) + R(1, 6), R(1, 2)) and eq(R(1 * 2, 3 * 2), R(2, 6))),
    ("SCR-TOL-02", "2/3 × 9/4 = 3/2", lambda: eq(R(2, 3) * R(9, 4), R(3, 2))),
    ("SCR-TOL-02", "sin(30°) = 0.5", lambda: eq(sp.sin(sp.pi / 6), R(1, 2))),
    ("SCR-TOL-02", "5 ÷ (3−3) is undefined", lambda: (3 - 3) == 0),
    ("SCR-TOL-05", "2x²−5x+3=0: a=2,b=−5,c=3, Δ=25−24=1, x∈{1, 3/2}", lambda: (-5) ** 2 - 4 * 2 * 3 == 1 and set(sp.solve(2 * x**2 - 5 * x + 3, x)) == {1, R(3, 2)}),
    ("SCR-TOL-05", "check 2(1)²−5(1)+3 = 0", lambda: 2 - 5 + 3 == 0),
    ("SCR-TOL-06", "3(x−2)=2x+5 → 3x−6=2x+5 → x=11; 3(9)=27=2(11)+5", lambda: sp.solve(3 * (x - 2) - (2 * x + 5), x) == [11] and 3 * 9 == 27 == 2 * 11 + 5),
    ("SCR-TOL-06", "first wrong line 3x−2x=5−6 (should be 5+6); x=−1 fails", lambda: sp.solve(x - (5 - 6), x) == [-1] and 3 * (-1 - 2) != 2 * (-1) + 5),
    ("SCR-TOL-07", "x⁵−x−1: f(1)=−1<0, f(2)=29>0, root ≈ 1.167 in [1,2]", lambda: (1 - 1 - 1) == -1 and (32 - 2 - 1) == 29 and abs(float(sp.nsolve(x**5 - x - 1, x, 1.2)) - 1.167) < 1e-3),
    ("SCR-TOL-08", "x²−4x+3: roots 1,3; vertex (2,−1); y-int 3", lambda: set(sp.solve(g, x)) == {1, 3} and g.subs(x, 2) == -1 and g.subs(x, 0) == 3 and sp.solve(sp.diff(g, x), x) == [2]),
    ("SCR-TOL-08", "trace x=3.5: f=1.25, f′=3", lambda: g.subs(x, R(7, 2)) == R(5, 4) and sp.diff(g, x).subs(x, R(7, 2)) == 3),
    ("SCR-TOL-10", "√18+√8 = 5√2", lambda: eq(sp.sqrt(18) + sp.sqrt(8), 5 * sp.sqrt(2))),
    ("SCR-TOL-10", "x²−9=0 → {−3,3}", lambda: set(sp.solve(x**2 - 9, x)) == {-3, 3}),
    # ---------- assessment ----------
    ("SCR-ASM-02", "2/3 + 1/4 = 11/12 (8/12 + 3/12); 3/7 is the add-across error", lambda: eq(R(2, 3) + R(1, 4), R(11, 12)) and not eq(R(3, 7), R(11, 12))),
    ("SCR-ASM-07", "f(x)=x−1+4/(x+1): f′=(x−1)(x+3)/(x+1)²", lambda: eq(sp.diff(f_asm, x), (x - 1) * (x + 3) / (x + 1) ** 2) and eq(sp.diff(f_asm, x), ((x + 1) ** 2 - 4) / (x + 1) ** 2)),
    ("SCR-ASM-07", "f(0)=3, f′(0)=−3, tangent y=−3x+3", lambda: f_asm.subs(x, 0) == 3 and sp.diff(f_asm, x).subs(x, 0) == -3),
    ("SCR-ASM-08", "table on ]−1,+∞[: f′<0 then 0 at 1 then >0; f(1)=2; limits +∞ at −1⁺ and +∞", lambda: f_asm.subs(x, 1) == 2 and sp.diff(f_asm, x).subs(x, 0) < 0 and sp.diff(f_asm, x).subs(x, 2) > 0 and sp.limit(f_asm, x, -1, '+') == sp.oo and sp.limit(f_asm, x, sp.oo) == sp.oo),
    ("SCR-ASM-07", "paper: 4×40 + 4×60 + 2×100 = 600", lambda: 4 * 40 + 4 * 60 + 2 * 100 == 600),
    ("SCR-ASM-08", "summary 20+14+20+12+13 = 79; part 8+4+0 = 12", lambda: 20 + 14 + 20 + 12 + 13 == 79 and 8 + 4 + 0 == 12),
    ("SCR-ASM-04", "per-skill 3+2+1 = 6 of 8; needs-work 2+1+0 = 3 of 8", lambda: 3 + 2 + 1 == 6 and 3 + 3 + 2 == 8 and 2 + 1 + 0 == 3),
    # ---------- games ----------
    ("SCR-GAM-G1", "√2≈1.41, √3≈1.73, 5/3≈1.67 = 1+2/3", lambda: abs(float(sp.sqrt(2)) - 1.41) < 0.005 and abs(float(sp.sqrt(3)) - 1.73) < 0.005 and eq(R(5, 3), 1 + R(2, 3))),
    ("SCR-GAM-G1", "result: placements within 0.05 except 5/3 at 1.50 → 7 of 8", lambda: sum(abs(float(v) - p) <= 0.05 for v, p in [(R(5, 3), 1.50), (sp.sqrt(3), 1.70), (R(-1, 2), -0.52), (R(3, 4), 0.75), (sp.sqrt(5), 2.20), (R(7, 4), 1.78), (-sp.sqrt(2), -1.40), (R(5, 2), 2.50)]) == 7),
    ("SCR-GAM-G2", "2x+2=10, 3x+2=x+10, 2x+3=11 → 4; x+5=12 → 7; 3x=15, 5x−3=2x+12 → 5", lambda: all(sp.solve(e, x) == [v] for e, v in [(2 * x + 2 - 10, 4), (3 * x + 2 - x - 10, 4), (2 * x + 3 - 11, 4), (x + 5 - 12, 7), (3 * x - 15, 5), (5 * x - 3 - 2 * x - 12, 5)])),
    ("SCR-GAM-G2", "removing 2 from one side only breaks balance: 2x ≠ 10 when 2x+2 = 10", lambda: sp.solve(2 * x + 2 - 10, x) != sp.solve(2 * x - 10, x)),
    # ---------- curriculum / review / player flow ----------
    ("SCR-CUR-04", "60/45 = (4×15)/(3×15) = 4/3", lambda: eq(R(60, 45), R(4, 3))),
    ("SCR-CUR-04", "lim x→+∞ (2x+1)/(x−3) = lim 2x/x = 2", lambda: sp.limit((2 * x + 1) / (x - 3), x, sp.oo) == 2),
    ("SCR-CUR-07", "(a±b)² = a² ± 2ab + b²", lambda: (lambda a, b: eq(sp.expand((a + b) ** 2), a**2 + 2 * a * b + b**2) and eq(sp.expand((a - b) ** 2), a**2 - 2 * a * b + b**2))(*sp.symbols('a b'))),
    ("SCR-REV-01", "lim x→+∞ (x²+1)/(2x²−x) = 1/2 (not +∞)", lambda: sp.limit((x**2 + 1) / (2 * x**2 - x), x, sp.oo) == R(1, 2)),
    ("SCR-REV-01", "lim x→0⁺ 1/x = +∞ (not 0)", lambda: sp.limit(1 / x, x, 0, '+') == sp.oo),
    ("SCR-REV-01", "lim x→2 (x²−4)/(x−2) = 4 (0/0 form, exists)", lambda: sp.limit((x**2 - 4) / (x - 2), x, 2) == 4),
    ("SCR-REV-01", "gcd(24,36) = 12 (not 6); 6/9 not lowest terms of 24/36", lambda: sp.gcd(24, 36) == 12 and eq(R(24, 36), R(2, 3)) and not reduced(6, 9)),
    ("SCR-REV-02", "15/25 = 3/5", lambda: eq(R(15, 25), R(3, 5))),
    ("SCR-PLY-02", "f=(2x+1)/(x−3): f(10)=3, f(100)≈2.072, f(1000)≈2.007, limit 2", lambda: (lambda f: f.subs(x, 10) == 3 and abs(float(f.subs(x, 100)) - 2.072) < 5e-4 and abs(float(f.subs(x, 1000)) - 2.007) < 5e-4)((2 * x + 1) / (x - 3))),
    ("SCR-PLY-07", "15/20 = 3/4", lambda: eq(R(15, 20), R(3, 4))),
    ("SCR-ENT-03", "12/18 = 2/3", lambda: eq(R(12, 18), R(2, 3))),
    # ---------- reward / plan numbers ----------
    ("SCR-PRG-07", "gems: lesson 10, 4× practice 5 = 20 → 30/day under cap 40", lambda: 10 + 4 * 5 == 30 <= 40),
    ("SCR-PRG-04", "26+34+18 = 78 minutes; 39/52 = 75%", lambda: 26 + 34 + 18 == 78 and R(39, 52) == R(3, 4)),
    ("SCR-PLN-02", "23 weeks × 5 sessions = 115", lambda: 23 * 5 == 115),
    ("SCR-PLN-06", "session gems lesson 10 + practice 5 = 15", lambda: 10 + 5 == 15),
    # ---------- review fixes: totals derived from the same data the screen draws ----------
    ("SCR-ASM-04", "default dots → reducing 3/3, comparing 2/3, adding 1/2; total 6", lambda: (lambda q, SK: [sum(q[n - 1] == 1 for n in s) for s in SK] == [3, 2, 1] and sum(v == 1 for v in q) == 6)([1, 1, 1, 0, -1, 1, 1, 1], [[1, 3, 6], [2, 5, 7], [4, 8]])),
    ("SCR-ASM-04", "needs-work dots → reducing 2/3, comparing 1/3, adding 0/2; total 3", lambda: (lambda q, SK: [sum(q[n - 1] == 1 for n in s) for s in SK] == [2, 1, 0] and sum(v == 1 for v in q) == 3)([1, 0, 0, 0, 1, 1, -1, 0], [[1, 3, 6], [2, 5, 7], [4, 8]])),
    ("SCR-HOME-02", "Tue 8 Dec 2026 → Thu 20 May 2027 = 163 days (and both weekdays)", lambda: (lambda d: (d.date(2027, 5, 20) - d.date(2026, 12, 8)).days == 163 and d.date(2026, 12, 8).weekday() == 1 and d.date(2027, 5, 20).weekday() == 3)(__import__('datetime'))),
    ("SCR-PRF-01", "Nour 'ثابتة فأعلى' 3 = 1 mastered + 2 proficient (PRG-01)", lambda: 1 + 2 == 3),
    ("SCR-CUR-02", "algebra book 4+3+3+3+2 = 15 sections in 5 units", lambda: 4 + 3 + 3 + 3 + 2 == 15),
    ("SCR-SYS-04", "export 30 Nov is 8 days before Tue 8 Dec", lambda: (__import__('datetime').date(2026, 12, 8) - __import__('datetime').date(2026, 11, 30)).days == 8),
]
