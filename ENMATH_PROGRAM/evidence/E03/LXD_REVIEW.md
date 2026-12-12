# E03 Math LXD review: LXD_SAMPLE_100.md (103 solutions)

Reviewer: independent Math LXD lens. Read-only; final answers checked with SymPy 1.14.

## Verdict

**Score: 71 / 100. "Steps use Syrian curriculum language": PASS (conditional on B1, B2).**

The Arabic vocabulary is the Syrian one almost everywhere: «المميز Δ»، «الشكل القانوني»، «جملة» / «للجملة حل وحيد»، «طريقة التعويض»، «نجمع المعادلتين طرفًا إلى طرف»، «القيم الممنوعة»، «مجموعة التعريف»، «جدول الإشارات»، «التابع المشتق»، «تابع أصلي»، «حالة عدم تعيين من الشكل 0/0»، «نهاية شهيرة»، «مقارب شاقولي / أفقي / مائل … في جوار +∞»، «اللوغاريتم النيبيري»، «إنطاق المقام»، «متزايد تمامًا»، «الخط البياني C»، «محور الفواصل / محور التراتيب»، «نقطة انعطاف». French intervals and Latin symbols follow D-007. All 103 final answers are mathematically correct. The score is held down by two explanation texts that state wrong mathematics (B1, B2), and by display and pedagogy problems. Most of these come from raw CAS output reaching the student: reversed term order, negative exponents, `xx`, `0x(x − 2)`, an unsimplified f′. Others are steps a Syrian teacher would never write, such as `S` used for a domain, two or three repeated `S = …` rows, and sign tables that are announced but never shown. None of these is a vocabulary problem, so the language question passes. The solutions are not ready to show to students until B1, B2 and the display majors M3 to M6 are fixed.

Counts: **2 blocker, 16 major, 18 minor.**

## Findings

| id | sev | solutions | what is wrong | suggested fix |
|---|---|---|---|---|
| B1 | blocker | 88 | Step 5 concludes «فليس للتابع 1/(x − 2) نهاية عند 2⁺». This is false: the limit at 2⁺ is +∞. What has no limit is f at **2**. Steps 1 and 3 also say «التابع معرّف ومستمر عند 2⁺: بالتعويض المباشر … هي 0⁺». "Continuous at 2⁺" is meaningless, and substitution gives 0, not 0⁺. | Step 5: «النهاية من اليمين (+∞) تختلف عن النهاية من اليسار (−∞)، فليس للتابع نهاية عند 2، والمستقيم x = 2 مقارب شاقولي.» Steps 1 and 3: «عندما x → 2⁺ يكون x − 2 > 0، فنهاية x − 2 هي 0⁺» (mirror it for 2⁻). |
| B2 | blocker | 79 (template `limit.factor`) | «x − 1 جذر للبسط والمقام معًا». This confuses root and factor; the English has the same error. | «العدد 1 جذر للبسط والمقام معًا، فكلاهما يقبل القسمة على x − 1، فنحلل إلى عوامل:» |
| M1 | major | 24, 25, 54, 55, 57, 59, 56, 57, 60, 61 | `S` is used for things that are not the solution set: the forbidden values (`x² + 4x + 4 = 0 → S = {−2}`), the domain (`x > 0 → S = ]0, +∞[`, "مجموعة تعريف المسألة"), the auxiliary roots (`S = {1, 2}` for t), a branch (`x² = −3 → S = ∅`), and an unintersected set (59 step 5 `S = ]−∞, 2[`). A student reads each of these as the answer. | Domain: `D = ]0, +∞[` «مجموعة التعريف». Forbidden values: `x ≠ −2` «القيمة الممنوعة: −2». For t: `t₁ = 1 ، t₂ = 2`. For a branch: «x² = −3 مستحيلة». Reserve `S` for the final row. |
| M2 | major | 37, 38, 43, 44, 52–61 | Two or three consecutive rows restate the same `S = …` (`linear.solution`, then `check_*`, then `*.solution`). This is noise. | Keep the check row as text («لا يوجد جذر من القيم الممنوعة») and emit one final `S` row. |
| M3 | major | 69–100 (nearly all calculus) | Raw CAS form is shown: reversed term order (`2 + x³ − 3x² → −6x + 3x²`, `(1 + x)/(−1 + x)`, `−1 + e`, `x + x³ − 2x²`) and negative powers where the book writes a fraction (`−2(−1 + x)⁻²`, `(1 + 2x)^(−1/2)`, `(1 + x)(−1 + x)x⁻²`, `(√(1 + x) + 1)⁻¹`, `(5 + 2x)⁻¹`, `x⁻¹`). The explanation column then shows the textbook form, so the two columns disagree (for example 71, 72, 74). | Apply the textbook term order and fraction printing (already done for algebra in 7c74bd6) to the calculus before/after strings: `f′(x) = −2/(x − 1)²`, `1/√(2x + 1)`, `e − 1`. |
| M4 | major | 12, 16, 44, 57, 77, 78, 83, 84 | Products are printed with no sign between the factors, and some forms are ambiguous: `xx − x × 2`, `xx² − xx + x`, `2xx`, `xln(x)`, `0x(x − 2)` (reads as "0x"), `3sin(3x)x/(3xx)`, `ln(x)²` (reads as ln(x²)). | Print `x × x` (or `x²` directly), `x·ln x`, `= 0` (do not multiply 0 by the denominator), `(ln x)²`. |
| M5 | major | 48–51 | The sign-table step has before = after (`x² − 3x − 4 > 0 → x² − 3x − 4 > 0`). The roots are not derived and the table is never shown; the next step says "read the last row". For 50, −3 is not identified as a forbidden value. | Steps: roots via Δ or factoring («جذرا ثلاثي الحدود −1 و 4»), then the rendered «جدول الإشارات» (with ‖ at −3 in 50), then `S`. If the UI renders the table separately, the step must point to it and show the roots. |
| M6 | major | 102, 103 (101 partly) | f′ is left raw: `−(x² − 1)/(x − 2)² + 2x/(x − 2)` and `−xe^(−x) + e^(−x)`. There is no sign study of f′ and no «جدول التغيرات», so the monotonicity lines have no justification. | `f′(x) = (x² − 4x + 1)/(x − 2)²`, «إشارة f′ من إشارة البسط لأن (x − 2)² > 0». `f′(x) = (1 − x)e^(−x)`, «إشارة f′ من إشارة 1 − x لأن e^(−x) > 0». `f′(x) = 3(x − 1)(x + 1)`. Then the table of variations. |
| M7 | major | 85, 86, 87 | The indeterminate form is not named (∞ × 0, ∞/∞, 0 × (−∞)). The informal «التابع الأسي يتغلب على قوى x» stands in for a reference limit. 87 does not say that x → 0⁺ because D = ]0, +∞[. | «حالة عدم تعيين من الشكل ∞ × 0. نكتب xe^(−x) = x/eˣ ونعلم أن lim eˣ/x = +∞، إذن …». 87: «بما أن D = ]0, +∞[ ندرس النهاية عندما x → 0⁺». |
| M8 | major | 83, 84 | The "bring out the famous limit" rewrite is garbled (`3sin(3x)x/(3xx)`) or pointless (`(e^x − 1)x/(xx)` in 84, where the form is already the famous limit). The final multiplication 3 × 1 is not shown. | 83: `sin(3x)/x = 3 × sin(3x)/(3x)`, then `→ 3 × 1 = 3`. 84: drop the rewrite step. |
| M9 | major | 95 | The explanation gives the rule «uⁿ⁺¹/(n + 1)», which yields (x² + 1)⁴/4, but the answer is /8. The missing ½ step makes the shown rule disagree with the result. | «نكتب x(x² + 1)³ = ½ · 2x(x² + 1)³ = ½ u′u³، فتابع أصلي هو ½ · u⁴/4 = (x² + 1)⁴/8.» |
| M10 | major | 59 | Step 3 solves an inequality but its explanation is the equality rule «ln u = 0 ⇔ u = e^0». | «ln(x − 1) < 0 ⇔ ln(x − 1) < ln 1 ⇔ x − 1 < 1 (التابع ln متزايد تمامًا)». |
| M11 | major | 76 | Step 3 says «نُخرج العامل المشترك» but only reorders the terms. The explanation is false and the step is noise. | Drop the step, or keep `f′(x) = 2cos(2x)cos x − sin(2x)sin x` as the final row. |
| M12 | major | 97–100 | No integral notation: rows read `1 + 2x → 6`, `e^x → −1 + e`. There is no `∫₀² (2x + 1) dx = [x² + x]₀² = F(2) − F(0)`. | Before strings: `∫₀² (2x + 1) dx`, middle: `[x² + x]₀² = (4 + 2) − 0`, result `= 6`. |
| M13 | major | 39, 42 | Two operations are merged under one explanation. In 42, «نُخرج العامل المشترك» produces `(x + 2)x(x − 2)`; in 39, 3(x² − 4) is skipped. The factor order is odd. | 42: `x(x² − 4) = 0` (common factor), then `x(x − 2)(x + 2) = 0` (difference of squares). 39: `3(x² − 4) = 0`, then the identity. |
| M14 | major | 47 (and 46) | 3×3 elimination hides the row operations: `x − y + z = 2` becomes `y = 2` with no `E₂ − E₁` and no `−2y = −4`. «التعويض التراجعي» is opaque. In 46, substitution with fractions is chosen where elimination is the natural choice (×3 and ×2). | Show «نطرح المعادلة الأولى من الثانية: −2y = −4»، «نطرح ضعف الأولى من الثالثة …»، «نعوّض y = 2 و z = 3 في المعادلة الأولى فنجد x = 1». Prefer elimination when no coefficient is ±1. |
| M15 | major | 29 (and 28) | The first row shows a rewritten problem `(x + 1)/4 − (x/6 − 1/3) = 1` instead of the student's `(x − 2)/6`, then jumps straight to `x + 7 = 12`. | Keep the original form: `3(x + 1) − 2(x − 2) = 12` → `3x + 3 − 2x + 4 = 12` → `x + 7 = 12`. |
| M16 | major | 30 | `0x = 3 → S = ∅` comes with only «مجموعة حلول المعادلة». The key reasoning is missing. | «لا يوجد عدد x يحقق 0x = 3، فالمعادلة مستحيلة الحل: S = ∅.» |
| m1 | minor | 1 | `(5 − 2) → 3` is explained as «نُجري عمليات الجمع والطرح». | «نحسب ما بين القوسين أولًا.» |
| m2 | minor | 4 | Goes through 1/2⁵ and `8 × 1/32` rather than the exponent law. | `2³ × 2⁻⁵ = 2⁻² = 1/2² = 1/4` («aᵐ × aⁿ = aᵐ⁺ⁿ»). |
| m3 | minor | 8 | The English says "make it a whole number"; the Arabic «عددًا عاديًا» means rational. | EN: "a rational number". |
| m4 | minor | 13, 14, 19, 24 | Identity names are inconsistent («مربع مجموع حدين» vs «مربع الفرق»), and the 2ab order varies (`2 × 2x × 3` vs `2x × 2`). | «مربع فرق حدين». Always print `2 × a × b`. |
| m5 | minor | 26, 28, 31 | `3x − 7 = 2x + 5 → x = 12` skips `3x − 2x = 5 + 7`. | Show the transposition row for Grade 9. |
| m6 | minor | 34–36, 56, 57, 60, 61, 65 | The root formula is never stated; 36 skips `√20 = 2√5`. | «x₁ = (−b − √Δ)/(2a)، x₂ = (−b + √Δ)/(2a)»; «جذران حقيقيان مختلفان»; show `√20 = 2√5`. |
| m7 | minor | 37 | Δ = 0 / «جذر مضاعف» is never exercised in the sample. | Add a Δ = 0 case: «للمعادلة جذر مضاعف x₁ = x₂ = −b/(2a)». |
| m8 | minor | 34–68 | The English column contains the Arabic «أو» and «،»; also "The forbidden values are 1". | Use "or" / "," in EN; "The forbidden value is 1". |
| m9 | minor | 45, 46, 66 | `x = −y + 5`, `y = −3x/2 + 7/2`; the final answer is a bare `(2, 3)`. | `x = 5 − y`, `y = (7 − 3x)/2`; `S = {(2, 3)}`. |
| m10 | minor | 53–58 | `ln(5)`, `e^2` / `e²` / `e^−1` are mixed. | `ln 5`, `e²`, `e⁻¹ = 1/e`. |
| m11 | minor | 56, 61 | The t-roots are not checked against t > 0 / t ≥ 0. | «t = −3 مرفوض لأن t ≥ 0»; «الجذران موجبان فنقبلهما». |
| m12 | minor | 62–64 | «نحل كل علاقة من الدرجة الأولى». 63 splits into `x + 1 > −4 ، x + 1 < 4`, but the book writes a double inequality. In 64 the rule is stated with `>` for a `≥` problem. | «كل معادلة / متراجحة من الدرجة الأولى»; `−4 < x + 1 < 4 ⇔ −5 < x < 3`; «A ≥ c ⇔ …». |
| m13 | minor | 67 | β is given without computation; capital X is not introduced. | «β = f(α) = f(−2) = −5»; «نضع X = x + 2». |
| m14 | minor | 68, 20 | The trinomial is factored with no shown search (68). | «عددان مجموعهما −5 وجداؤهما 6: −2 و −3» (as in 20). |
| m15 | minor | 82 | Steps 4–5 recompute limits already found in 1–2; √ is called «نهاية قوة». | Drop the duplicate rows; «نهاية تابع مركب (جذر تربيعي)». |
| m16 | minor | 72, 78, 73, 98, 99 | The noise clause «ونحلل البسط إن كان له جذر عادي»; the u′ sub-step has no `u′ =` label (73, 78); a tautology «فللتابع e^x نأخذ e^x» (98); `ln(|e|) − ln(|1|)` (99). | Drop the clause; label `u′ = 2x`; drop the tautology; `ln e − ln 1 = 1 − 0`. |
| m17 | minor | 88 | `→ ∄` symbol. | Text «غير موجودة». |
| m18 | minor | 101–103 | The export prints an empty step-table header above the bullet list; there is no table of variations. | Fix the exporter, and see M6. |

## Terminology

| used | recommended | confidence |
|---|---|---|
| `S = …` for the domain, «مجموعة تعريف المسألة» | «مجموعة التعريف D = …» | high |
| «نحل كل علاقة من الدرجة الأولى» | «معادلة / متراجحة من الدرجة الأولى» | high |
| «x − 1 جذر» | «1 جذر … يقبل القسمة على x − 1» | high |
| «مربع الفرق» | «مربع فرق حدين» (matching «مربع مجموع حدين») | medium |
| «جذران مختلفان» | «جذران حقيقيان مختلفان» | medium |
| «القيم الحرجة» (sign tables) | «جذور البسط والمقام» / «القيم التي تعدم العوامل» | medium-low |
| «نهاية قوة» for √u | «نهاية تابع مركب» | medium |
| «مقارنة سرعة النمو … يتغلب» | cite the reference limit by name (e.g. «نعلم أن lim eˣ/x = +∞») | low on the exact book label, unsure |
| «التعويض التراجعي» | «نعوّض … في المعادلة الأولى» | medium |
| «المبرهنة الأساسية» (integrals) | unsure; the book writes `∫ₐᵇ f(x)dx = [F(x)]ₐᵇ = F(b) − F(a)` | low |
| «النشر المضاعف»، «نجزّئ الحد الأوسط» | unsure; keep, and check against the Grade 8/9 book | low |
| «المتطابقة الشهيرة» | keep (likely Syrian) | medium |
| «عددًا عاديًا» (rational) | keep (Syrian ℚ = «الأعداد العادية»); fix the EN | medium |

## What is good

- All 103 final answers are correct, and so are the asymptote side, extrema and inflection points in 101–103.
- The core Syrian vocabulary is right and consistent; see the verdict for the list. Interval and symbol conventions follow D-007.
- Good textbook moves: forbidden values first, then «نقبل جميع الجذور» (43, 44); the domain of ln before solving and the intersection at the end (55, 59); «نضع t = eˣ حيث t > 0»; «تنعكس جهة المتراجحة» with the sign of the divisor; «نجمع المعادلتين طرفًا إلى طرف» (66); the canonical form with α = −b/(2a) (67); the rationalising steps 8–10 at the right granularity.
- Algebra and factoring (1–25) are close to how a teacher writes them, apart from the `xx` display.
