"""sympy check of the mathematical values shown in D02 round 2 (exercises, quizzes, composite, mock exam, fix-round twins,
smart review, placement). The values are typed here from the screens; this script checks that the maths is true, not that a
screen shows it or grades it. What the screens do (graders, keypad input, shuffles, plan order, misconception labels) is
tested by the in-app self-test: checks/selftest.sh. Usage: PYTHONIOENCODING=utf-8 python checks/math_round2.py (sympy from the user site)  -> exit 1 on any failure."""
import sys
from sympy import (Rational as R, sqrt, gcd, symbols, diff, limit, oo, log, exp, simplify, expand, factor, solve, Eq, I, Abs, arg, pi,
                   binomial, Interval, nsimplify, sympify, S, Poly)
from sympy import Rational
x, n = symbols('x n', real=True)
ok = fail = 0
def check(name, cond):
    global ok, fail
    if bool(cond): ok += 1
    else: fail += 1; print('FAIL', name)

# ---------- exercise engine (screens-ex2.js) ----------
check('ex1 15/25 = 3/5', R(15, 25) == R(3, 5)); check('ex1 distractor 3/25 = 0.12', R(3, 25) == R(12, 100)); check('ex1 10/20 = 1/2', R(10, 20) == R(1, 2)); check('ex1 6/10 equal not reduced', R(6, 10) == R(15, 25) and gcd(6, 10) == 2)
check('ex2 ln(2x) != 2 ln x except x=2', solve(Eq(log(2 * x), 2 * log(x)), x) == [2]); check('ex2 x=1 ln2 != 0', log(2) != 0)
check('ex3 18/24 = 3/4', R(18, 24) == R(3, 4) and gcd(18, 24) == 6); check('ex3 9/12 equal, gcd 3', R(9, 12) == R(3, 4) and gcd(9, 12) == 3); check('ex3 3/8 != 3/4', R(3, 8) != R(3, 4))
check('ex4 (x+3)^2', expand((x + 3) ** 2) == x ** 2 + 6 * x + 9); check('ex4 wrong check at x=1: 16 vs 1+3+9=13', (1 + 3) ** 2 == 16 and 1 + 3 + 9 == 13)
check('ex5 3x+5=11-x -> 4x+5=11', simplify((3 * x + 5 + x) - (11 - x + x)) == 4 * x + 5 - 11)
check('ex5 x = 3/2', solve(Eq(3 * x + 5, 11 - x), x) == [R(3, 2)]); check('ex5 alt order 3x = 6 - x', solve(Eq(3 * x, 6 - x), x) == [R(3, 2)])
for f_, d_ in [(x ** 3, 3 * x ** 2), (log(x), 1 / x), (exp(x), exp(x)), (1 / x, -1 / x ** 2), (sqrt(x), 1 / (2 * sqrt(x)))]: check(f'ex6 d/dx {f_}', simplify(diff(f_, x) - d_) == 0)
for v_, rat in [(sqrt(2), False), (R(1, 4), True), (-3, True), (pi, False), (sqrt(9), True), (R(1, 3), True), (sqrt(5), False)]: check(f'ex7 {v_} rational={rat}', S(v_).is_rational == rat)
check('ex8 -3/4 = -0.75 between -1 and -1/2', R(-3, 4) == R(-75, 100) and -1 < R(-3, 4) < R(-1, 2))
check('ex10 line through (0,1),(2,5): y=2x+1', (5 - 1) / (2 - 0) == 2); check('ex10 wrong m=1/2 gives y=2 at x=2', R(1, 2) * 2 + 1 == 2)
check('ex11 6/8 = 3/4', R(6, 8) == R(3, 4)); check('ex11 3/8 != 3/4', R(3, 8) != R(3, 4))
check('ex12 2x+3=11 -> x=4', solve(Eq(2 * x + 3, 11), x) == [4])
check('ex13 tanA=3/4 with AB=4 -> BC=3, AC=5', R(3, 4) * 4 == 3 and sqrt(4 ** 2 + 3 ** 2) == 5); check('ex13 sin=3/5 cos=4/5', R(3, 5) ** 2 + R(4, 5) ** 2 == 1); check('ex13 flipped 16/3 gives 4/3', R(16, 3) / 4 == R(4, 3))
f14 = (2 * x + 1) ** 3
check('ex14 derivative 6(2x+1)^2', simplify(diff(f14, x) - 6 * (2 * x + 1) ** 2) == 0); check('ex14 line 2 wrong', simplify(diff(f14, x) - 3 * (2 * x + 1) ** 2) != 0)
check('ex14 line 4 = expansion of line 3', expand(3 * (4 * x ** 2 + 4 * x + 1)) == 12 * x ** 2 + 12 * x + 3); check('ex14 form 24x^2+24x+6 equal', expand(6 * (2 * x + 1) ** 2) == 24 * x ** 2 + 24 * x + 6)
xp = symbols('xp', positive=True)
sol = [s for s in solve(Eq(log(x) + log(x - 2), log(3)), x)]
check('ex15 ln x + ln(x-2) = ln 3 -> x = 3 only', sol == [3]); check('ex15 x^2-2x-3 = (x-3)(x+1)', expand((x - 3) * (x + 1)) == x ** 2 - 2 * x - 3); check('ex15 misc ln(2x-2) at 3 = ln 4', log(2 * 3 - 2) == log(4))
check('ex16 (x-2)(x+5)=0', set(solve((x - 2) * (x + 5), x)) == {2, -5}); check('ex16 expansion', expand((x - 2) * (x + 5)) == x ** 2 + 3 * x - 10)

# ---------- quiz banks (screens-assess.js) ----------
check('g9 q1', R(18, 24) == R(3, 4)); check('g9 q2 gcd(24,36)=12', gcd(24, 36) == 12); check('g9 q3 2/3+1/4=11/12', R(2, 3) + R(1, 4) == R(11, 12))
check('g9 q4 sqrt50=5sqrt2', sqrt(50) == 5 * sqrt(2)); check('g9 q5 sqrt8 irrational, sqrt16 rational', sqrt(8).is_rational is False and sqrt(16).is_rational)
check('g9 q6 3/4 / 9/8 = 2/3', R(3, 4) / R(9, 8) == R(2, 3)); check('g9 q7 0.125 = 1/8', nsimplify('0.125') == R(1, 8)); check('g9 q8 1/sqrt2 = sqrt2/2', simplify(1 / sqrt(2) - sqrt(2) / 2) == 0)
check('bac q1 f=x^3-5x f\'(2)=7', diff(x ** 3 - 5 * x, x).subs(x, 2) == 7)
check('bac q2 ((2x+1)/(x-1))\' = -3/(x-1)^2', simplify(diff((2 * x + 1) / (x - 1), x) + 3 / (x - 1) ** 2) == 0)
check('bac q3 tangent y=2x-1', diff(x ** 2, x).subs(x, 1) == 2 and 1 == 2 * 1 - 1)
fp = 3 * (x - 1) * (x + 1); check('bac q4 f\' < 0 on ]-1,1[', all(fp.subs(x, t_) < 0 for t_ in [R(-9, 10), 0, R(9, 10)]) and fp.subs(x, 2) > 0)
check('bac q5 (e^2x)\'', simplify(diff(exp(2 * x), x) - 2 * exp(2 * x)) == 0); check('bac q6 min of x^2-4x+1 at 2', solve(diff(x ** 2 - 4 * x + 1, x), x) == [2])
check('bac q7 sqrt\'(4) = 1/4', diff(sqrt(x), x).subs(x, 4) == R(1, 4)); check('bac q8 ln(x^2+1)\'', simplify(diff(log(x ** 2 + 1), x) - 2 * x / (x ** 2 + 1)) == 0)

# ---------- composite problem and mock exam ----------
f = x ** 3 - 3 * x + 1
check('comp a limits', limit(f, x, -oo) == -oo and limit(f, x, oo) == oo); check('comp b f\' factored', expand(diff(f, x) - 3 * (x - 1) * (x + 1)) == 0 and diff(f, x) == 3 * x ** 2 - 3)
check('comp c f(-1)=3 f(1)=-1', f.subs(x, -1) == 3 and f.subs(x, 1) == -1)
check('comp d f(1)=-1 f(2)=3', f.subs(x, 1) == -1 and f.subs(x, 2) == 3); check('comp d f(1.5)=-0.125', f.subs(x, R(3, 2)) == R(-1, 8)); check('comp d f(1.6)=0.296', f.subs(x, R(8, 5)) == R(296, 1000))
check('comp d f increasing on ]1,2[', all(diff(f, x).subs(x, t_) > 0 for t_ in [R(11, 10), R(3, 2), R(19, 10)]))
roots = [r for r in Poly(f, x).nroots() if 1 < r < 2]; check('comp d unique root in ]1,2[ and in ]1.5,1.6[', len(roots) == 1 and 1.5 < roots[0] < 1.6)
check('comp marks 2+2+3+3=10', 2 + 2 + 3 + 3 == 10); check('exam ex2 marks 4+5+8+8=25', 4 + 5 + 8 + 8 == 25)
check('exam1 lim (2x^2-x)/(x^2+1) = 2', limit((2 * x ** 2 - x) / (x ** 2 + 1), x, oo) == 2); check('exam1 lim (e^x-1)/x = 1', limit((exp(x) - 1) / x, x, 0) == 1); check('exam1 lim ln x / x = 0', limit(log(x) / x, x, oo) == 0)
u = [R(2)]
for k in range(6): u.append(u[-1] / 2 + 3)
check('exam3 v_n = u_n - 6 geometric ratio 1/2', all((u[k + 1] - 6) == (u[k] - 6) / 2 for k in range(6))); check('exam3 u_n = 6 - 4(1/2)^n', all(u[k] == 6 - 4 * R(1, 2) ** k for k in range(7)))
check('exam3 lim u_n = 6', limit(6 - 4 * R(1, 2) ** n, n, oo) == 6)
z = 1 + I; check('exam4 |1+i|=sqrt2', Abs(z) == sqrt(2)); check('exam4 arg = pi/4', arg(z) == pi / 4); check('exam4 z^2 = 2i', expand(z ** 2) == 2 * I); check('exam4 z^4 = -4', expand(z ** 4) == -4)
tot = binomial(5, 2); check('exam5 P(two red)=3/10', R(binomial(3, 2), tot) == R(3, 10)); check('exam5 P(one each)=3/5', R(3 * 2, tot) == R(3, 5))
check('exam5 E(X)=6/5', 0 * R(binomial(2, 2), tot) + 1 * R(6, tot) + 2 * R(3, tot) == R(6, 5)); check('exam5 probabilities sum to 1', R(1, 10) + R(6, 10) + R(3, 10) == 1)
check('exam marks 15+25+20+20+20=100', 15 + 25 + 20 + 20 + 20 == 100)
earned = [5 + 5 + 2, 4 + 5 + 5 + 3, 8 + 6 + 0, 5 + 5 + 5 + 0, 6 + 3 + 8]; check('exam report total 75', sum(earned) == 75)

# ---------- round 3: full-length unit tests (G9 15, Bac 12) ----------
check('g9 q9 2^3*2^4 = 2^7; distractors 2^12, 4^7, 4^12 differ', 2**3 * 2**4 == 2**7 and len({2**7, 2**12, 4**7, 4**12}) == 4)
check('g9 q10 10/3 is the largest of 10/3, 3.2, sqrt10, pi', R(10, 3) > R(32, 10) and R(10, 3) > sqrt(10) and R(10, 3) > pi and sqrt(10) < R(32, 10) and pi < sqrt(10))
check('g9 q11 |-7|-|3| = 4; -7-3 = -10; 7+3 = 10; -7+3 = -4', Abs(-7) - Abs(3) == 4 and -7 - 3 == -10 and -7 + 3 == -4)
check('g9 q12 0.00052 = 5.2e-4, not 5.2e4 / 5.2e-3 / 52e-4', nsimplify('0.00052') == R(52, 10) * R(1, 10**4) and R(52, 1) * R(1, 10**4) == nsimplify('0.0052') and R(52, 10) * R(1, 1000) != nsimplify('0.00052'))
check('g9 q13 3/5 of 40 = 24; 40/5 = 8; 40*3 = 120; 40*5/3 = 200/3', R(3, 5) * 40 == 24 and R(40, 5) == 8 and 40 * R(5, 3) == R(200, 3))
check('g9 q14 3/8 = 37.5%', R(3, 8) * 100 == R(75, 2))
check('g9 q15 sqrt(16/25) = 4/5; 16/5, 4/25, 2/5 differ', sqrt(R(16, 25)) == R(4, 5) and len({R(4, 5), R(16, 5), R(4, 25), R(2, 5)}) == 4)
check('bac q9 (x e^x) prime = (x+1)e^x', simplify(diff(x * exp(x), x) - (x + 1) * exp(x)) == 0)
check('bac q10 slope of ln x at e = 1/e', diff(log(x), x).subs(x, exp(1)) == exp(-1))
check('bac q11 (sin 3x) prime = 3cos 3x', simplify(diff(sympify('sin(3*x)', locals={'x': x}), x) - 3 * sympify('cos(3*x)', locals={'x': x})) == 0)
fq = x ** 3 - 3 * x ** 2
check('bac q12 f2=0 at x=1; 0 and 2 are roots of f1; 3 is a root of f', solve(diff(fq, x, 2), x) == [1] and set(solve(diff(fq, x), x)) == {0, 2} and fq.subs(x, 3) == 0)

# ---------- per-option diagnoses in the quiz bank (screens-assess.js md) ----------
check('q1 9/12 and 6/8 equal 18/24 but reducible; 2/3 is 18/9 over 24/8', R(9, 12) == R(18, 24) and gcd(9, 12) == 3 and gcd(6, 8) == 2 and (18 // 9, 24 // 8) == (2, 3))
check('q2 72 = lcm(24,36)', 72 == 24 * 36 // gcd(24, 36)); check('q3 (2+1)/12 = 3/12; 8/12 = 2/3', R(2, 3) == R(8, 12))
check('q4 10*sqrt5 = sqrt500', 10 * sqrt(5) == sqrt(500)); check('q6 4/3*9/8 = 3/2', R(4, 3) * R(9, 8) == R(3, 2))
check('q8 1/sqrt2 times sqrt2 on top only = sqrt2; bottom only: sqrt2*sqrt2 = 2', sqrt(2) * sqrt(2) == 2)
check('bac q1 f(2) = -2, (x^3)′ without -5 = 12', (x ** 3 - 5 * x).subs(x, 2) == -2 and diff(x ** 3, x).subs(x, 2) == 12)
check('bac q2 (u′v + uv′) numerator 4x-1', expand(2 * (x - 1) + (2 * x + 1)) == 4 * x - 1)
check('bac q6 f′ = 2x - 4 = 0 at x = 2', solve(diff(x ** 2 - 4 * x + 1, x), x) == [2])
check('n1 on ]-3,1[: x-1 < 0 and x+3 > 0, product negative', all(((x - 1)).subs(x, t_) < 0 and (x + 3).subs(x, t_) > 0 for t_ in [R(-5, 2), 0, R(1, 2)]))
check('m5 14/21 -> 7/21 divides the top only (7/21 = 1/3)', R(7, 21) == R(1, 3) and R(7, 21) != R(14, 21))
# ---------- fix-round twins and smart review (screens-review.js) ----------
check('twin m1 21/35=3/5', R(21, 35) == R(3, 5)); check('twin m2 16/24=2/3', R(16, 24) == R(2, 3)); check('twin m3 gcd(20,30)=10', gcd(20, 30) == 10); check('twin m4 sqrt5 irrational (5 not a square)', not sqrt(5).is_rational and sqrt(49) == 7)
check('twin m5 10/25=2/5; top-only 2/25 differs', R(10, 25) == R(2, 5) and R(2, 25) != R(10, 25))
check('twin n1 (x-2)(x+1)<0 on ]-1,2[', all(((x - 2) * (x + 1)).subs(x, t_) < 0 for t_ in [R(-1, 2), 0, 1, R(19, 10)]))
check('twin n2 f(-1)=2 for x^3-3x', (x ** 3 - 3 * x).subs(x, -1) == 2); check('twin n3 lim (3x+1)/(x-2)=3', limit((3 * x + 1) / (x - 2), x, oo) == 3)
check('twin n4 3x^2-12<0 on ]-2,2[', all((3 * x ** 2 - 12).subs(x, t_) < 0 for t_ in [R(-19, 10), 0, R(19, 10)]) and expand(3 * (x - 2) * (x + 2)) == 3 * x ** 2 - 12)
check('twin n5 (ln x)\'=1/x and x ln x - x is antiderivative', diff(log(x), x) == 1 / x and simplify(diff(x * log(x) - x, x) - log(x)) == 0)
check('notebook n2 f(1) for x^3-3x = -2', (x ** 3 - 3 * x).subs(x, 1) == -2); check('notebook n1 (x-1)(x+3)<0 on ]-3,1[', ((x - 1) * (x + 3)).subs(x, 0) < 0)
check('review gcd(16,40)=8', gcd(16, 40) == 8); check('review 18 has 6 divisors', len([d for d in range(1, 19) if 18 % d == 0]) == 6)
check('review oblique asymptote y=x+1', limit((x + 1 + 1 / x) - (x + 1), x, oo) == 0); check('review (x^4)\'=4x^3', diff(x ** 4, x) == 4 * x ** 3)

# ---------- placement items (screens-path2.js) ----------
check('pl 3/4+1/4=1', R(3, 4) + R(1, 4) == 1); check('pl -7+4=-3', -7 + 4 == -3); check('pl 3x-5=10 -> 5', solve(Eq(3 * x - 5, 10), x) == [5]); check('pl gcd(12,18)=6', gcd(12, 18) == 6)
check('pl 2/3 > 3/5', R(2, 3) > R(3, 5)); check('pl 18/24=3/4', R(18, 24) == R(3, 4)); check('pl sqrt50=5sqrt2', sqrt(50) == 5 * sqrt(2)); check('pl (x+3)^2', expand((x + 3) ** 2) == x ** 2 + 6 * x + 9)
check('pl lim (2x^2-x)/(x^2+1)=2', limit((2 * x ** 2 - x) / (x ** 2 + 1), x, oo) == 2); check('pl u5 = 3 + 5*2 = 13', 3 + 5 * 2 == 13)
check('pl (x-1)(x+3) < 0 on ]-3,1[', ((x - 1) * (x + 3)).subs(x, -1) < 0); check('pl ln(e^2)+ln1=2', simplify(log(exp(2)) + log(1)) == 2)

# ---------- round 3, review 1 fixes ----------
# Bac tangent: the "used f(1) as the slope" distractor is y = x (not y = x - 1)
f_t = x ** 2; tan_ok = f_t.subs(x, 1) + diff(f_t, x).subs(x, 1) * (x - 1)
check('bac tangent y=2x-1; f(1)=1 as slope gives y=x; y-1=2x gives 2x+1', expand(tan_ok) == 2 * x - 1 and expand(1 + 1 * (x - 1)) == x and expand(1 + 2 * x) == 2 * x + 1)
check('g9 compare: 2/3 > 5/8 > 3/5 > 7/12; 5/8=15/24, 2/3=16/24, 3/5=9/15, 2/3=10/15', R(2, 3) > R(5, 8) > R(3, 5) > R(7, 12) and R(5, 8) == R(15, 24) and R(2, 3) == R(16, 24) and R(3, 5) == R(9, 15) and R(2, 3) == R(10, 15) and R(2, 3) == R(8, 12))
check('g9 ordering: 3.2 < 10/3 and sqrt10, pi below 10/3', Rational(32, 10) < R(10, 3) and sqrt(10) < R(10, 3) and pi < R(10, 3))
check('g9 rationalise 1/sqrt2 = sqrt2/2, not 2*sqrt2', simplify(1 / sqrt(2) - sqrt(2) / 2) == 0 and simplify(2 * sqrt(2) - sqrt(2) / 2) != 0)
# G9 challenge: 84 roses, 126 tulips
check('challenge gcd(84,126)=42; 14 and 6 common, 252 = lcm', gcd(84, 126) == 42 and 84 % 14 == 0 and 126 % 14 == 0 and 84 % 6 == 0 and 126 % 6 == 0 and 84 * 126 // gcd(84, 126) == 252)
check('challenge 126 = 84*1 + 42, 84 = 42*2', 126 == 84 * 1 + 42 and 84 == 42 * 2)
check('challenge 42 bouquets of 2 roses + 3 tulips; 84+126=210; 4 and 6 is 21 bouquets', (84 // 42, 126 // 42) == (2, 3) and 84 + 126 == 210 and (84 // 21, 126 // 21) == (4, 6))
check('challenge 84/126 = 2/3, gcd(2,3)=1; 4/6 still reduces', R(84, 126) == R(2, 3) and gcd(2, 3) == 1 and gcd(4, 6) == 2)
# station loop ladders (screens-player.js)
check('ladder g9 18/24: gcd 6, 18/6=3, 24/6=4; twin 20/28: gcd 4, 20/4=5', gcd(18, 24) == 6 and 18 // 6 == 3 and 24 // 6 == 4 and gcd(20, 28) == 4 and 20 // 4 == 5)
check('ladder g9 15/25 gcd 5 -> 3/5; twin 12/20 gcd 4 -> 3/5', gcd(15, 25) == 5 and R(15, 25) == R(3, 5) and gcd(12, 20) == 4 and R(12, 20) == R(3, 5))
check('ladder g9 14=2*7, 21=3*7; twin 10=2*5, 15=3*5', 14 == 2 * 7 and 21 == 3 * 7 and 10 == 2 * 5 and 15 == 3 * 5 and R(14, 21) == R(2, 3) and R(10, 15) == R(2, 3))
check('ladder g9 categorize: 4/6 reducible, 5/7 reduced', gcd(4, 6) > 1 and gcd(5, 7) == 1)
check('ladder bac sign: 3(0-1)(0+1) = -3', 3 * (0 - 1) * (0 + 1) == -3)
check('ladder bac fade 2x-4=0 -> 2; twin 2x-6=0 -> 3', solve(2 * x - 4, x) == [2] and solve(2 * x - 6, x) == [3])
check('ladder bac choice (0-1)(0+3) = -3; twin (0-2)(0+1) = -2', (0 - 1) * (0 + 3) == -3 and (0 - 2) * (0 + 1) == -2)
check('ladder bac f(1) = 1 - 3 = -2; twin f(-1) = -1 + 3 = 2', (x ** 3 - 3 * x).subs(x, 1) == -2 and (x ** 3 - 3 * x).subs(x, -1) == 2)
# mock exam options (screens-assess.js EXAM_OPTS)
check('mock ex1 limits 2, 1, 0', limit((2 * x ** 2 - x) / (x ** 2 + 1), x, oo) == 2 and limit((exp(x) - 1) / x, x, 0) == 1 and limit(log(x) / x, x, oo) == 0)
fm = x ** 3 - 3 * x + 1
check('mock ex2 f = x^3-3x+1: limits, f\' = 3(x-1)(x+1), f(-1)=3, f(1)=-1', limit(fm, x, -oo) == -oo and limit(fm, x, oo) == oo and expand(3 * (x - 1) * (x + 1) - diff(fm, x)) == 0 and fm.subs(x, -1) == 3 and fm.subs(x, 1) == -1)
check('mock ex2 3x^2-3x is the "-3x not differentiated" slip', expand(3 * x ** 2 - 3 * x) != diff(fm, x))
check('mock ex2d f(1)<0<f(2), f(1.5) = -0.125 < 0 < f(1.6): root in ]1.5,1.6[', fm.subs(x, 1) < 0 < fm.subs(x, 2) and fm.subs(x, Rational(3, 2)) == Rational(-1, 8) and fm.subs(x, Rational(8, 5)) > 0)
n_ = symbols('n', integer=True, nonnegative=True); un = 6 - 4 * Rational(1, 2) ** n_
check('mock ex3 u_n = 6 - 4(1/2)^n: u0=2, u_{n+1} = u_n/2 + 3, limit 6; 6+4(1/2)^n fails u0', un.subs(n_, 0) == 2 and simplify(un.subs(n_, n_ + 1) - (un / 2 + 3)) == 0 and limit(un, n_, oo) == 6 and (6 + 4 * Rational(1, 2) ** n_).subs(n_, 0) != 2)
check('mock ex3 v_n = u_n - 6 geometric with ratio 1/2, v0 = -4', simplify((un.subs(n_, n_ + 1) - 6) / (un - 6)) == Rational(1, 2) and un.subs(n_, 0) - 6 == -4)
z_ = 1 + I
check('mock ex4 |1+i| = sqrt2, arg = pi/4, z^2 = 2i, z^4 = -4', Abs(z_) == sqrt(2) and arg(z_) == pi / 4 and expand(z_ ** 2) == 2 * I and expand(z_ ** 4) == -4)
from math import comb
check('mock ex5 3 red 2 blue, 2 drawn: P(RR)=3/10, P(mixed)=3/5, mixed-count slip 3/10, with replacement 9/25 and 12/25', R(comb(3, 2), comb(5, 2)) == R(3, 10) and R(3 * 2, comb(5, 2)) == R(3, 5) and R(3 * 2, 5 * 4) == R(3, 10) and R(3, 5) ** 2 == R(9, 25) and 2 * R(3, 5) * R(2, 5) == R(12, 25))
pX = {0: R(comb(2, 2), comb(5, 2)), 1: R(3 * 2, comb(5, 2)), 2: R(comb(3, 2), comb(5, 2))}
check('mock ex5c X = number of red: E(X) = 6/5; forgetting the 2 gives 9/10', sum(pX.values()) == 1 and sum(k * v for k, v in pX.items()) == R(6, 5) and pX[1] + pX[2] == R(9, 10))

# ---------- round 3, review 2 fixes ----------
check('bac f(x)=x^3-5x: derivative at 2 is 7; keeping -5x underived gives 12-10=2; dropping -5 gives 12; f(2)=-2', diff(x**3 - 5*x, x).subs(x, 2) == 7 and 3*4 - 5*2 == 2 and 3*4 == 12 and (x**3 - 5*x).subs(x, 2) == -2)
check('challenge reasons: 126=84+42, 84=2*42, 84=6*14, 126=9*14, 252=3*84=2*126, 84/21=4, 126/42=3', 126 == 84 + 42 and 84 == 2*42 and 84 == 6*14 and 126 == 9*14 and 252 == 3*84 == 2*126 and 84 // 21 == 4 and 126 // 42 == 3)
check('challenge 21 divides both but is not the gcd; 126/84 = 3/2', 84 % 21 == 0 and 126 % 21 == 0 and gcd(84, 126) != 21 and R(126, 84) == R(3, 2))
check('composite b factored forms equal 3x^2-3', all(expand(e - (3*x**2 - 3)) == 0 for e in [(3*x + 3)*(x - 1), (x + 1)*(3*x - 3), (x - 1)*(3*x + 3), 3*(x - 1)*(x + 1)]))
check('mock ex5b slip: unordered top 3*2 over ordered bottom 5*4 = 3/10', R(3*2, 5*4) == R(3, 10))

print(f'{ok} checks passed, {fail} failed'); sys.exit(1 if fail else 0)
