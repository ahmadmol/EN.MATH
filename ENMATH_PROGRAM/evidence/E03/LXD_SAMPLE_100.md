# E03: 100 worked solutions for the Math LXD review

## 1. simplify: 3 + 4 × (5 − 2)^2

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.sum` | 3 + 4(5 − 2)² → 3 + 4 × 3² | نُجري عمليات الجمع والطرح. | Do the additions and subtractions. |
| 2 | `algebra.power.compute` | 3 + 4 × 3² → 3 + 4 × 9 | نحسب القوى. | Work out the powers. |
| 3 | `algebra.multiply` | 3 + 4 × 9 → 3 + 36 | نُجري عمليات الضرب. | Do the multiplications. |
| 4 | `algebra.sum` | 3 + 36 → 39 | نُجري عمليات الجمع والطرح. | Do the additions and subtractions. |

## 2. simplify: 2/3 + 5/6

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.common_denominator` | 2/3 + 5/6 → 4/6 + 5/6 | نوحّد المقامات: المقام المشترك هو ⁦6⁩. | Use a common denominator: 6. |
| 2 | `algebra.sum` | 4/6 + 5/6 → 9/6 | للكسور المقام نفسه: نجمع البسوط ونُبقي المقام. | The fractions have the same denominator: add the numerators and keep the denominator. |
| 3 | `algebra.reduce` | 9/6 → 3/2 | نختزل الكسر بقسمة البسط والمقام على ⁦3⁩. | Reduce the fraction: divide the numerator and the denominator by 3. |

## 3. simplify: (3/4) ÷ (9/8)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.reciprocal` | (3/4)/(9/8) → 3/4 × 8/9 | القسمة على كسر هي الضرب بمقلوبه. | Dividing by a fraction is multiplying by its reciprocal. |
| 2 | `algebra.multiply` | 3/4 × 8/9 → 24/36 | لضرب الكسور نضرب البسط بالبسط والمقام بالمقام. | To multiply fractions, multiply the numerators and multiply the denominators. |
| 3 | `algebra.reduce` | 24/36 → 2/3 | نختزل الكسر بقسمة البسط والمقام على ⁦12⁩. | Reduce the fraction: divide the numerator and the denominator by 12. |

## 4. simplify: 2^3 × 2^(−5)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.power.negative` | 2³ × 2⁻⁵ → 2³ × 1/2⁵ | نطبّق قاعدة الأس السالب: ⁦a⁻ⁿ = 1/aⁿ⁩. | Use the negative exponent rule: a⁻ⁿ = 1/aⁿ. |
| 2 | `algebra.power.compute` | 2³ × 1/2⁵ → 8 × 1/32 | نحسب القوى. | Work out the powers. |
| 3 | `algebra.multiply` | 8 × 1/32 → 8/32 | لضرب الكسور نضرب البسط بالبسط والمقام بالمقام. | To multiply fractions, multiply the numerators and multiply the denominators. |
| 4 | `algebra.reduce` | 8/32 → 1/4 | نختزل الكسر بقسمة البسط والمقام على ⁦8⁩. | Reduce the fraction: divide the numerator and the denominator by 8. |

## 5. simplify: √12 + √27

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.root.split` | √12 + √27 → √(4 × 3) + √(9 × 3) | نكتب العدد تحت الجذر على شكل جداء أحد عامليه مربع تام. | Write the number under the root as a product with a perfect-square factor. |
| 2 | `algebra.root.extract` | √(4 × 3) + √(9 × 3) → 2√3 + 3√3 | نُخرج المربع التام من تحت الجذر: ⁦√(a²b) = a√b⁩. | Take the perfect square out of the root: √(a²b) = a√b. |
| 3 | `algebra.collect` | 2√3 + 3√3 → 5√3 | نجمع الجذور المتشابهة. | Add the like radicals. |

## 6. simplify: √50 − 3√2

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.root.split` | √50 − 3√2 → √(25 × 2) − 3√2 | نكتب العدد تحت الجذر على شكل جداء أحد عامليه مربع تام. | Write the number under the root as a product with a perfect-square factor. |
| 2 | `algebra.root.extract` | √(25 × 2) − 3√2 → 5√2 − 3√2 | نُخرج المربع التام من تحت الجذر: ⁦√(a²b) = a√b⁩. | Take the perfect square out of the root: √(a²b) = a√b. |
| 3 | `algebra.collect` | 5√2 − 3√2 → 2√2 | نجمع الجذور المتشابهة. | Add the like radicals. |

## 7. simplify: √3 × √15

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.root.product` | √3 × √15 → √45 | جداء جذرين تربيعيين: ⁦√a × √b = √(ab)⁩. | Product of two square roots: √a × √b = √(ab). |
| 2 | `algebra.root.split` | √45 → √(9 × 5) | نكتب العدد تحت الجذر على شكل جداء أحد عامليه مربع تام. | Write the number under the root as a product with a perfect-square factor. |
| 3 | `algebra.root.extract` | √(9 × 5) → 3√5 | نُخرج المربع التام من تحت الجذر: ⁦√(a²b) = a√b⁩. | Take the perfect square out of the root: √(a²b) = a√b. |

## 8. simplify: 5/√5

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.rationalize` | 5/√5 → 5√5/(√5 × √5) | لإنطاق المقام (جعله عددًا عاديًا) نضرب البسط والمقام بـ ⁦√5⁩. | To rationalise the denominator (make it a whole number), multiply the numerator and the denominator by √5. |
| 2 | `algebra.root.product` | 5√5/(√5 × √5) → 5√5/5 | مربع الجذر التربيعي: ⁦(√a)² = a⁩. | Square of a square root: (√a)² = a. |
| 3 | `algebra.reduce` | 5√5/5 → √5 | نختزل الكسر بقسمة البسط والمقام على ⁦5⁩. | Reduce the fraction: divide the numerator and the denominator by 5. |

## 9. simplify: 2/(√3 − 1)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.rationalize` | 2/(√3 − 1) → 2(√3 + 1)/((√3 − 1)(√3 + 1)) | لإنطاق المقام نضرب البسط والمقام بمرافق المقام ⁦√3 + 1⁩. | To rationalise the denominator, multiply the numerator and the denominator by its conjugate √3 + 1. |
| 2 | `algebra.identity.difference_of_squares` | 2(√3 + 1)/((√3 − 1)(√3 + 1)) → 2(√3 + 1)/((√3)² − 1²) | ننشر باستخدام المتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦(a + b)(a − b) = a² − b²⁩. | Expand with the identity "sum times difference": (a + b)(a − b) = a² − b². |
| 3 | `algebra.compute` | 2(√3 + 1)/((√3)² − 1²) → 2(√3 + 1)/(3 − 1) | نحسب الجداءات والقوى. | Work out the products and powers. |
| 4 | `algebra.sum` | 2(√3 + 1)/(3 − 1) → 2(√3 + 1)/2 | نُجري عمليات الجمع والطرح. | Do the additions and subtractions. |
| 5 | `algebra.reduce` | 2(√3 + 1)/2 → √3 + 1 | نختزل الكسر بقسمة البسط والمقام على ⁦2⁩. | Reduce the fraction: divide the numerator and the denominator by 2. |

## 10. simplify: (√5 + 1)/(√5 − 1)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.rationalize` | (√5 + 1)/(√5 − 1) → (√5 + 1)(√5 + 1)/((√5 − 1)(√5 + 1)) | لإنطاق المقام نضرب البسط والمقام بمرافق المقام ⁦√5 + 1⁩. | To rationalise the denominator, multiply the numerator and the denominator by its conjugate √5 + 1. |
| 2 | `algebra.identity.difference_of_squares` | (√5 + 1)(√5 + 1)/((√5 − 1)(√5 + 1)) → (√5 + 1)(√5 + 1)/((√5)² − 1²) | ننشر باستخدام المتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦(a + b)(a − b) = a² − b²⁩. | Expand with the identity "sum times difference": (a + b)(a − b) = a² − b². |
| 3 | `algebra.compute` | (√5 + 1)(√5 + 1)/((√5)² − 1²) → (√5 + 1)(√5 + 1)/(5 − 1) | نحسب الجداءات والقوى. | Work out the products and powers. |
| 4 | `algebra.sum` | (√5 + 1)(√5 + 1)/(5 − 1) → (√5 + 1)(√5 + 1)/4 | نُجري عمليات الجمع والطرح. | Do the additions and subtractions. |
| 5 | `algebra.expand.as_square` | (√5 + 1)(√5 + 1)/4 → (√5 + 1)²/4 | نكتب جداء القوسين المتساويين على شكل مربع. | Write the product of two equal brackets as a square. |
| 6 | `algebra.identity.square_sum` | (√5 + 1)²/4 → ((√5)² + 2√5 × 1 + 1²)/4 | ننشر باستخدام المتطابقة الشهيرة «مربع مجموع حدين»: ⁦(a + b)² = a² + 2ab + b²⁩. | Expand with the identity "square of a sum": (a + b)² = a² + 2ab + b². |
| 7 | `algebra.compute` | ((√5)² + 2√5 × 1 + 1²)/4 → (5 + 2√5 + 1)/4 | نحسب الجداءات والقوى. | Work out the products and powers. |
| 8 | `algebra.collect` | (5 + 2√5 + 1)/4 → (6 + 2√5)/4 | نجمع الحدود المتشابهة. | Collect like terms. |
| 9 | `algebra.reduce_sum` | (6 + 2√5)/4 → (3 + √5)/2 | نقسم كل حد من حدود البسط، والمقام، على ⁦2⁩. | Divide every term of the numerator, and the denominator, by 2. |

## 11. expand: 3(2x − 5)

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.distribute` | 3(2x − 5) → 3 × 2x − 3 × 5 | ننشر: نضرب ⁦3⁩ بكل حد داخل القوسين. | Expand: multiply 3 by each term in the brackets. |
| 2 | `algebra.compute` | 3 × 2x − 3 × 5 → 6x − 15 | نحسب الجداءات والقوى. | Work out the products and powers. |

## 12. expand: (x + 3)(x − 2)

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.distribute.double` | (x + 3)(x − 2) → xx − x × 2 + 3x − 3 × 2 | النشر المضاعف: نضرب كل حد من القوس الأول بكل حد من القوس الثاني. | Double distribution: multiply each term of the first bracket by each term of the second. |
| 2 | `algebra.compute` | xx − x × 2 + 3x − 3 × 2 → x² − 2x + 3x − 6 | نحسب الجداءات والقوى. | Work out the products and powers. |
| 3 | `algebra.collect` | x² − 2x + 3x − 6 → x² + x − 6 | نجمع الحدود المتشابهة. | Collect like terms. |

## 13. expand: (2x + 1)^2

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.identity.square_sum` | (2x + 1)² → (2x)² + 2 × 2x × 1 + 1² | ننشر باستخدام المتطابقة الشهيرة «مربع مجموع حدين»: ⁦(a + b)² = a² + 2ab + b²⁩. | Expand with the identity "square of a sum": (a + b)² = a² + 2ab + b². |
| 2 | `algebra.compute` | (2x)² + 2 × 2x × 1 + 1² → 4x² + 4x + 1 | نحسب الجداءات والقوى. | Work out the products and powers. |

## 14. expand: (x − 4)^2

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.identity.square_difference` | (x − 4)² → x² − 2x × 4 + 4² | ننشر باستخدام المتطابقة الشهيرة «مربع الفرق»: ⁦(a − b)² = a² − 2ab + b²⁩. | Expand with the identity "square of a difference": (a − b)² = a² − 2ab + b². |
| 2 | `algebra.compute` | x² − 2x × 4 + 4² → x² − 8x + 16 | نحسب الجداءات والقوى. | Work out the products and powers. |

## 15. expand: (3x − 2)(3x + 2)

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.identity.difference_of_squares` | (3x − 2)(3x + 2) → (3x)² − 2² | ننشر باستخدام المتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦(a + b)(a − b) = a² − b²⁩. | Expand with the identity "sum times difference": (a + b)(a − b) = a² − b². |
| 2 | `algebra.compute` | (3x)² − 2² → 9x² − 4 | نحسب الجداءات والقوى. | Work out the products and powers. |

## 16. expand: (x + 1)(x^2 − x + 1)

method: `algebra.expand`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.distribute.double` | (x + 1)(x² − x + 1) → xx² − xx + x + x² − x + 1 | النشر المضاعف: نضرب كل حد من القوس الأول بكل حد من القوس الثاني. | Double distribution: multiply each term of the first bracket by each term of the second. |
| 2 | `algebra.monomial` | xx² − xx + x + x² − x + 1 → x³ − x² + x + x² − x + 1 | عند ضرب قوى لها الأساس نفسه نجمع الأسس: ⁦aᵐ × aⁿ = aᵐ⁺ⁿ⁩. | To multiply powers of the same base, add the exponents: aᵐ × aⁿ = aᵐ⁺ⁿ. |
| 3 | `algebra.collect` | x³ − x² + x + x² − x + 1 → x³ + 1 | نجمع الحدود المتشابهة. | Collect like terms. |

## 17. factor: 6x^2 − 9x

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.common` | 6x² − 9x → 3x(2x − 3) | نُخرج العامل المشترك ⁦3x⁩. | Take out the common factor 3x. |

## 18. factor: x^2 − 16

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.as_squares` | x² − 16 → x² − 4² | نكتب العبارة على شكل فرق مربعين. | Write the expression as a difference of two squares. |
| 2 | `algebra.factor.difference_of_squares` | x² − 4² → (x − 4)(x + 4) | نحلّل فرق المربعين بالمتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦a² − b² = (a − b)(a + b)⁩. | Factor the difference of two squares with the identity "sum times difference": a² − b² = (a − b)(a + b). |

## 19. factor: 4x^2 + 12x + 9

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.show_square` | 4x² + 12x + 9 → (2x)² + 2 × 2x × 3 + 3² | الحد الأوسط يساوي ضعف جداء الحدين، فنكتب العبارة على الشكل ⁦a² ± 2ab + b²⁩. | The middle term is twice the product of the two terms, so write the expression as a² ± 2ab + b². |
| 2 | `algebra.factor.square_sum` | (2x)² + 2 × 2x × 3 + 3² → (2x + 3)² | نحلّل بالمتطابقة الشهيرة «مربع مجموع حدين»: ⁦a² + 2ab + b² = (a + b)²⁩. | Factor with the identity "square of a sum": a² + 2ab + b² = (a + b)². |

## 20. factor: x^2 − 5x + 6

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.sum_product` | x² − 5x + 6 → (x − 2)(x − 3) | نبحث عن عددين مجموعهما ⁦−5⁩ وجداؤهما ⁦6⁩: هما ⁦−2⁩ و⁦−3⁩. | Find two numbers with sum −5 and product 6: −2 and −3. |

## 21. factor: 2x^2 + 7x + 3

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.split_middle` | 2x² + 7x + 3 → 2x² + x + 6x + 3 | نجزّئ الحد الأوسط: عددان مجموعهما ⁦7⁩ وجداؤهما ⁦6⁩ هما ⁦1⁩ و⁦6⁩. | Split the middle term: the two numbers with sum 7 and product 6 are 1 and 6. |
| 2 | `algebra.factor.grouping` | 2x² + x + 6x + 3 → x(2x + 1) + 3(2x + 1) | نجمّع الحدود مثنى مثنى ونُخرج من كل مجموعة عاملها المشترك. | Group the terms in pairs and take out the common factor of each pair. |
| 3 | `algebra.factor.common_bracket` | x(2x + 1) + 3(2x + 1) → (2x + 1)(x + 3) | نُخرج العامل المشترك ⁦(2x + 1)⁩. | Take out the common factor (2x + 1). |

## 22. factor: x^3 + 2x^2 − x − 2

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.grouping` | x³ + 2x² − x − 2 → x²(x + 2) − (x + 2) | نجمّع الحدود مثنى مثنى ونُخرج من كل مجموعة عاملها المشترك. | Group the terms in pairs and take out the common factor of each pair. |
| 2 | `algebra.factor.common_bracket` | x²(x + 2) − (x + 2) → (x + 2)(x² − 1) | نُخرج العامل المشترك ⁦(x + 2)⁩. | Take out the common factor (x + 2). |
| 3 | `algebra.factor.as_squares` | (x + 2)(x² − 1) → (x + 2)(x² − 1²) | نكتب العبارة على شكل فرق مربعين. | Write the expression as a difference of two squares. |
| 4 | `algebra.factor.difference_of_squares` | (x + 2)(x² − 1²) → (x + 2)(x − 1)(x + 1) | نحلّل فرق المربعين بالمتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦a² − b² = (a − b)(a + b)⁩. | Factor the difference of two squares with the identity "sum times difference": a² − b² = (a − b)(a + b). |

## 23. factor: x^2 − 12

method: `algebra.factor`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.factor.as_squares` | x² − 12 → x² − (2√3)² | نكتب العبارة على شكل فرق مربعين. | Write the expression as a difference of two squares. |
| 2 | `algebra.factor.difference_of_squares` | x² − (2√3)² → (x − 2√3)(x + 2√3) | نحلّل فرق المربعين بالمتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦a² − b² = (a − b)(a + b)⁩. | Factor the difference of two squares with the identity "sum times difference": a² − b² = (a − b)(a + b). |

## 24. simplify: (x^2 − 4)/(x^2 + 4x + 4)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.rational.excluded` | x² + 4x + 4 = 0 → S = {−2} | تكون العبارة معرّفة عندما لا ينعدم المقام، لذلك نشترط: ⁦x ≠ −2⁩. | The expression is defined where the denominator is not zero, so: x ≠ −2. |
| 2 | `algebra.factor.as_squares` | (x² − 4)/(x² + 4x + 4) → (x² − 2²)/(x² + 4x + 4) | نكتب العبارة على شكل فرق مربعين. | Write the expression as a difference of two squares. |
| 3 | `algebra.factor.difference_of_squares` | (x² − 2²)/(x² + 4x + 4) → (x − 2)(x + 2)/(x² + 4x + 4) | نحلّل فرق المربعين بالمتطابقة الشهيرة «جداء مجموع حدين بفرقهما»: ⁦a² − b² = (a − b)(a + b)⁩. | Factor the difference of two squares with the identity "sum times difference": a² − b² = (a − b)(a + b). |
| 4 | `algebra.factor.show_square` | (x − 2)(x + 2)/(x² + 4x + 4) → (x − 2)(x + 2)/(x² + 2x × 2 + 2²) | الحد الأوسط يساوي ضعف جداء الحدين، فنكتب العبارة على الشكل ⁦a² ± 2ab + b²⁩. | The middle term is twice the product of the two terms, so write the expression as a² ± 2ab + b². |
| 5 | `algebra.factor.square_sum` | (x − 2)(x + 2)/(x² + 2x × 2 + 2²) → (x − 2)(x + 2)/(x + 2)² | نحلّل بالمتطابقة الشهيرة «مربع مجموع حدين»: ⁦a² + 2ab + b² = (a + b)²⁩. | Factor with the identity "square of a sum": a² + 2ab + b² = (a + b)². |
| 6 | `algebra.rational.cancel` | (x − 2)(x + 2)/(x + 2)² → (x − 2)/(x + 2) | نختزل العامل المشترك ⁦(x + 2)⁩ من البسط والمقام. | Cancel the common factor (x + 2) from the numerator and the denominator. |

## 25. simplify: 1/(x − 1) − 1/(x + 1)

method: `algebra.simplify`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `algebra.rational.excluded` | (x − 1)(x + 1) = 0 → S = {−1, 1} | تكون العبارة معرّفة عندما لا ينعدم المقام، لذلك نشترط: ⁦x ≠ −1, x ≠ 1⁩. | The expression is defined where the denominator is not zero, so: x ≠ −1, x ≠ 1. |
| 2 | `algebra.rational.common_denominator` | 1/(x − 1) − 1/(x + 1) → (x + 1)/((x − 1)(x + 1)) − (x − 1)/((x − 1)(x + 1)) | نوحّد المقامات: المقام المشترك هو ⁦(x − 1)(x + 1)⁩. | Use a common denominator: (x − 1)(x + 1). |
| 3 | `algebra.rational.combine` | (x + 1)/((x − 1)(x + 1)) − (x − 1)/((x − 1)(x + 1)) → (x + 1 − (x − 1))/((x − 1)(x + 1)) | نجمع البسوط فوق المقام المشترك. | Add the numerators over the common denominator. |
| 4 | `algebra.bracket.minus` | (x + 1 − (x − 1))/((x − 1)(x + 1)) → (x + 1 − x + 1)/((x − 1)(x + 1)) | نحذف القوسين المسبوقين بإشارة − فتتغيّر إشارة كل حد داخلهما. | Remove the brackets after a − sign: every sign inside changes. |
| 5 | `algebra.collect` | (x + 1 − x + 1)/((x − 1)(x + 1)) → 2/((x − 1)(x + 1)) | نجمع الحدود المتشابهة. | Collect like terms. |

## 26. solve: 3x − 7 = 2x + 5

method: `linear`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear.collect` | 3x − 7 = 2x + 5 → x = 12 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 2 | `linear.solution` | 3x − 7 = 2x + 5 → S = {12} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 27. solve: 2(x − 3) + 4 = 5x − 8

method: `linear`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear.expand` | 2(x − 3) + 4 = 5x − 8 → 2x − 2 = 5x − 8 | ننشر الأقواس ونختصر الحدود المتشابهة في كل طرف. | Expand the brackets and collect like terms on each side. |
| 2 | `linear.collect` | 2x − 2 = 5x − 8 → −3x = −6 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 3 | `linear.divide` | −3x = −6 → x = 2 | نقسم الطرفين على −3. | Divide both sides by −3. |
| 4 | `linear.solution` | 2(x − 3) + 4 = 5x − 8 → S = {2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 28. solve: x/2 + x/3 = 10

method: `linear`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear.lcd` | x/2 + x/3 = 10 → 5x = 60 | نضرب طرفي المعادلة بالعدد 6، وهو المضاعف المشترك الأصغر للمقامات. | Multiply both sides by 6, the least common multiple of the denominators. |
| 2 | `linear.divide` | 5x = 60 → x = 12 | نقسم الطرفين على 5. | Divide both sides by 5. |
| 3 | `linear.solution` | x/2 + x/3 = 10 → S = {12} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 29. solve: (x + 1)/4 − (x − 2)/6 = 1

method: `linear`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear.lcd` | (x + 1)/4 − (x/6 − 1/3) = 1 → x + 7 = 12 | نضرب طرفي المعادلة بالعدد 12، وهو المضاعف المشترك الأصغر للمقامات. | Multiply both sides by 12, the least common multiple of the denominators. |
| 2 | `linear.collect` | x + 7 = 12 → x = 5 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 3 | `linear.solution` | (x + 1)/4 − (x/6 − 1/3) = 1 → S = {5} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 30. solve: 4x − 2 = 4x + 1

method: `linear`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear.collect` | 4x − 2 = 4x + 1 → 0x = 3 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 2 | `linear.solution` | 4x − 2 = 4x + 1 → S = ∅ | مجموعة حلول المعادلة. | The solution set of the equation. |

## 31. solve: 2x − 5 < 3x + 1

method: `linear_inequality`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear_inequality.collect` | 2x − 5 < 3x + 1 → −x < 6 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 2 | `linear_inequality.divide_negative` | −x < 6 → x > −6 | نقسم الطرفين على العدد السالب −1، فتنعكس جهة المتراجحة. | Divide both sides by the negative number −1: the inequality is reversed. |
| 3 | `linear_inequality.solution` | 2x − 5 < 3x + 1 → S = ]−6, +∞[ | مجموعة حلول المتراجحة على شكل مجال. | The solution set of the inequality, as an interval. |

## 32. solve: −3x + 6 ≥ 0

method: `linear_inequality`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear_inequality.collect` | −3x + 6 ≥ 0 → −3x ≥ −6 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 2 | `linear_inequality.divide_negative` | −3x ≥ −6 → x ≤ 2 | نقسم الطرفين على العدد السالب −3، فتنعكس جهة المتراجحة. | Divide both sides by the negative number −3: the inequality is reversed. |
| 3 | `linear_inequality.solution` | −3x + 6 ≥ 0 → S = ]−∞, 2] | مجموعة حلول المتراجحة على شكل مجال. | The solution set of the inequality, as an interval. |

## 33. solve: x/3 − 1 ≤ (x + 2)/2

method: `linear_inequality`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `linear_inequality.lcd` | x/3 − 1 ≤ (x + 2)/2 → 2x − 6 ≤ 3x + 6 | نضرب طرفي المتراجحة بالعدد الموجب 6 (المضاعف المشترك الأصغر للمقامات)، فلا تتغير جهة المتراجحة. | Multiply both sides by 6, the least common multiple of the denominators (a positive number: the inequality keeps its direction). |
| 2 | `linear_inequality.collect` | 2x − 6 ≤ 3x + 6 → −x ≤ 12 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 3 | `linear_inequality.divide_negative` | −x ≤ 12 → x ≥ −12 | نقسم الطرفين على العدد السالب −1، فتنعكس جهة المتراجحة. | Divide both sides by the negative number −1: the inequality is reversed. |
| 4 | `linear_inequality.solution` | x/3 − 1 ≤ (x + 2)/2 → S = [−12, +∞[ | مجموعة حلول المتراجحة على شكل مجال. | The solution set of the inequality, as an interval. |

## 34. solve: x^2 − 5x + 6 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.delta` | x² − 5x + 6 = 0 → Δ = 1 | نحسب المميز حيث a = 1 و b = −5 و c = 6: Δ = b² − 4ac = (−5)² − 4·1·6 = 1. | Compute the discriminant with a = 1, b = −5, c = 6: Δ = b² − 4ac = (−5)² − 4·1·6 = 1. |
| 2 | `quadratic.two_roots` | x² − 5x + 6 = 0 → x = 2 أو x = 3 | Δ > 0، فللمعادلة جذران مختلفان: x₁ = (5 − 1)/2 = 2 و x₂ = (5 + 1)/2 = 3. | Δ > 0: two distinct roots x₁ = (5 − 1)/2 = 2 and x₂ = (5 + 1)/2 = 3. |
| 3 | `poly.solution` | x² − 5x + 6 = 0 → S = {2, 3} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 35. solve: 2x^2 + 3x − 2 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.delta` | 2x² + 3x − 2 = 0 → Δ = 25 | نحسب المميز حيث a = 2 و b = 3 و c = −2: Δ = b² − 4ac = 3² − 4·2·(−2) = 25. | Compute the discriminant with a = 2, b = 3, c = −2: Δ = b² − 4ac = 3² − 4·2·(−2) = 25. |
| 2 | `quadratic.two_roots` | 2x² + 3x − 2 = 0 → x = −2 أو x = 1/2 | Δ > 0، فللمعادلة جذران مختلفان: x₁ = (−3 − 5)/4 = −2 و x₂ = (−3 + 5)/4 = 1/2. | Δ > 0: two distinct roots x₁ = (−3 − 5)/4 = −2 and x₂ = (−3 + 5)/4 = 1/2. |
| 3 | `poly.solution` | 2x² + 3x − 2 = 0 → S = {−2, 1/2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 36. solve: x^2 + 4x − 1 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.delta` | x² + 4x − 1 = 0 → Δ = 20 | نحسب المميز حيث a = 1 و b = 4 و c = −1: Δ = b² − 4ac = 4² − 4·1·(−1) = 20. | Compute the discriminant with a = 1, b = 4, c = −1: Δ = b² − 4ac = 4² − 4·1·(−1) = 20. |
| 2 | `quadratic.two_roots` | x² + 4x − 1 = 0 → x = −2 − √5 أو x = −2 + √5 | Δ > 0، فللمعادلة جذران مختلفان: x₁ = (−4 − √20)/2 = −2 − √5 و x₂ = (−4 + √20)/2 = −2 + √5. | Δ > 0: two distinct roots x₁ = (−4 − √20)/2 = −2 − √5 and x₂ = (−4 + √20)/2 = −2 + √5. |
| 3 | `poly.solution` | x² + 4x − 1 = 0 → S = {−2 − √5, −2 + √5} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 37. solve: x^2 − 6x + 9 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.factor_square` | x² − 6x + 9 = 0 → (x − 3)² = 0 | نحلل باستخدام المتطابقة الشهيرة a² ± 2ab + b² = (a ± b)²: (x − 3)². | Factor with the identity a² ± 2ab + b² = (a ± b)²: (x − 3)². |
| 2 | `poly.power_zero` | (x − 3)² = 0 → S = {3} | تنعدم القوة إذا وفقط إذا انعدم أساسها x − 3. | A power is zero exactly when its base x − 3 is zero. |
| 3 | `poly.solution` | x² − 6x + 9 = 0 → S = {3} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 38. solve: x^2 + x + 1 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.delta` | x² + x + 1 = 0 → Δ = −3 | نحسب المميز حيث a = 1 و b = 1 و c = 1: Δ = b² − 4ac = 1² − 4·1·1 = −3. | Compute the discriminant with a = 1, b = 1, c = 1: Δ = b² − 4ac = 1² − 4·1·1 = −3. |
| 2 | `quadratic.no_root` | x² + x + 1 = 0 → S = ∅ | Δ = −3 < 0، فليس للمعادلة جذور حقيقية. | Δ = −3 < 0: the equation has no real root. |
| 3 | `poly.solution` | x² + x + 1 = 0 → S = ∅ | مجموعة حلول المعادلة. | The solution set of the equation. |

## 39. solve: 3x^2 − 12 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.factor_difference_squares` | 3x² − 12 = 0 → 3(x + 2)(x − 2) = 0 | نحلل باستخدام المتطابقة الشهيرة a² − b² = (a − b)(a + b): 3(x + 2)(x − 2). | Factor with the identity a² − b² = (a − b)(a + b): 3(x + 2)(x − 2). |
| 2 | `poly.zero_product` | 3(x + 2)(x − 2) = 0 → x + 2 = 0 أو x − 2 = 0 | يكون الجداء معدومًا إذا وفقط إذا انعدم أحد عوامله. | A product is zero exactly when one of its factors is zero. |
| 3 | `poly.solve_each` | x + 2 = 0 أو x − 2 = 0 → x = −2 أو x = 2 | نحل كل معادلة. | Solve each equation. |
| 4 | `poly.solution` | 3x² − 12 = 0 → S = {−2, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 40. solve: x^2 − 7x = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.factor_common` | x² − 7x = 0 → x(x − 7) = 0 | نُخرج العامل المشترك: x(x − 7). | Take out the common factor: x(x − 7). |
| 2 | `poly.zero_product` | x(x − 7) = 0 → x = 0 أو x − 7 = 0 | يكون الجداء معدومًا إذا وفقط إذا انعدم أحد عوامله. | A product is zero exactly when one of its factors is zero. |
| 3 | `poly.solve_each` | x = 0 أو x − 7 = 0 → x = 0 أو x = 7 | نحل كل معادلة. | Solve each equation. |
| 4 | `poly.solution` | x² − 7x = 0 → S = {0, 7} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 41. solve: (2x − 1)(x + 3) = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.zero_product` | (2x − 1)(x + 3) = 0 → 2x − 1 = 0 أو x + 3 = 0 | يكون الجداء معدومًا إذا وفقط إذا انعدم أحد عوامله. | A product is zero exactly when one of its factors is zero. |
| 2 | `poly.solve_each` | 2x − 1 = 0 أو x + 3 = 0 → x = 1/2 أو x = −3 | نحل كل معادلة. | Solve each equation. |
| 3 | `poly.solution` | (2x − 1)(x + 3) = 0 → S = {−3, 1/2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 42. solve: x^3 − 4x = 0

method: `polynomial`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.factor_common` | x³ − 4x = 0 → (x + 2)x(x − 2) = 0 | نُخرج العامل المشترك: (x + 2)x(x − 2). | Take out the common factor: (x + 2)x(x − 2). |
| 2 | `poly.zero_product` | (x + 2)x(x − 2) = 0 → x + 2 = 0 أو x = 0 أو x − 2 = 0 | يكون الجداء معدومًا إذا وفقط إذا انعدم أحد عوامله. | A product is zero exactly when one of its factors is zero. |
| 3 | `poly.solve_each` | x + 2 = 0 أو x = 0 أو x − 2 = 0 → x = −2 أو x = 0 أو x = 2 | نحل كل معادلة. | Solve each equation. |
| 4 | `poly.solution` | x³ − 4x = 0 → S = {−2, 0, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 43. solve: (x + 2)/(x − 1) = 3

method: `rational`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `rational.domain` | (x + 2)/(x − 1) = 3 → x ≠ 1 | يجب ألا تنعدم المقامات: x − 1 ≠ 0. القيم الممنوعة: 1. | The denominators must not be zero: x − 1 ≠ 0. The forbidden values are 1. |
| 2 | `rational.multiply` | (x + 2)/(x − 1) = 3 → x + 2 = 3(x − 1) | نضرب طرفي المعادلة بالمقام المشترك x − 1، وهو لا ينعدم من أجل القيم المسموحة. | Multiply both sides by the common denominator x − 1 (not zero for the allowed values). |
| 3 | `linear.expand` | x + 2 = 3(x − 1) → x + 2 = 3x − 3 | ننشر الأقواس ونختصر الحدود المتشابهة في كل طرف. | Expand the brackets and collect like terms on each side. |
| 4 | `linear.collect` | x + 2 = 3x − 3 → −2x = −5 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 5 | `linear.divide` | −2x = −5 → x = 5/2 | نقسم الطرفين على −2. | Divide both sides by −2. |
| 6 | `linear.solution` | x + 2 = 3(x − 1) → S = {5/2} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 7 | `rational.check_accept` | x + 2 = 3(x − 1) ، x ≠ 1 → S = {5/2} | لا يوجد جذر من القيم الممنوعة، فنقبل جميع الجذور. | No root is a forbidden value: all are accepted. |
| 8 | `rational.solution` | (x + 2)/(x − 1) = 3 → S = {5/2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 44. solve: 1/x + 1/(x − 2) = 0

method: `rational`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `rational.domain` | 1/x + 1/(x − 2) = 0 → x ≠ 0 ، x ≠ 2 | يجب ألا تنعدم المقامات: x ≠ 0 ، x − 2 ≠ 0. القيم الممنوعة: 0 ، 2. | The denominators must not be zero: x ≠ 0 ، x − 2 ≠ 0. The forbidden values are 0 ، 2. |
| 2 | `rational.multiply` | 1/x + 1/(x − 2) = 0 → (x − 2) + x = 0x(x − 2) | نضرب طرفي المعادلة بالمقام المشترك x(x − 2)، وهو لا ينعدم من أجل القيم المسموحة. | Multiply both sides by the common denominator x(x − 2) (not zero for the allowed values). |
| 3 | `linear.expand` | (x − 2) + x = 0x(x − 2) → 2x − 2 = 0 | ننشر الأقواس ونختصر الحدود المتشابهة في كل طرف. | Expand the brackets and collect like terms on each side. |
| 4 | `linear.collect` | 2x − 2 = 0 → 2x = 2 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 5 | `linear.divide` | 2x = 2 → x = 1 | نقسم الطرفين على 2. | Divide both sides by 2. |
| 6 | `linear.solution` | (x − 2) + x = 0x(x − 2) → S = {1} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 7 | `rational.check_accept` | (x − 2) + x = 0x(x − 2) ، x ≠ 0 ، x ≠ 2 → S = {1} | لا يوجد جذر من القيم الممنوعة، فنقبل جميع الجذور. | No root is a forbidden value: all are accepted. |
| 8 | `rational.solution` | 1/x + 1/(x − 2) = 0 → S = {1} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 45. solve: x + y = 5; 2x − y = 1

method: `system`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `system.isolate` | x + y = 5 ، 2x − y = 1 → x = −y + 5 ، 2x − y = 1 | طريقة التعويض: نستخرج x من المعادلة 1. | Substitution method: express x from equation 1. |
| 2 | `system.substitute` | x = −y + 5 ، 2x − y = 1 → x = −y + 5 ، 2(−y + 5) − y = 1 | نعوض عبارة x في المعادلة الأخرى. | Substitute this expression of x into the other equation. |
| 3 | `system.solve_one` | x = −y + 5 ، 2(−y + 5) − y = 1 → x = −y + 5 ، −3y + 10 = 1 | ننشر الأقواس ونختصر الحدود المتشابهة في كل طرف. | Expand the brackets and collect like terms on each side. |
| 4 | `system.solve_one` | x = −y + 5 ، −3y + 10 = 1 → x = −y + 5 ، −3y = −9 | ننقل الحدود التي تحوي y إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with y to the left side and the numbers to the right side. |
| 5 | `system.solve_one` | x = −y + 5 ، −3y = −9 → x = −y + 5 ، y = 3 | نقسم الطرفين على −3. | Divide both sides by −3. |
| 6 | `system.back_substitute` | x = −y + 5 ، y = 3 → x = 2 ، y = 3 | نعوض y = 3 فنجد x. | Put y = 3 back to find x. |
| 7 | `system.solution` | x + y = 5 ، 2x − y = 1 → (2, 3) | للجملة حل وحيد. | The system has exactly one solution. |

## 46. solve: 3x + 2y = 7; 5x − 3y = −1

method: `system`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `system.isolate` | 3x + 2y = 7 ، 5x − 3y = −1 → y = −3x/2 + 7/2 ، 5x − 3y = −1 | طريقة التعويض: نستخرج y من المعادلة 1. | Substitution method: express y from equation 1. |
| 2 | `system.substitute` | y = −3x/2 + 7/2 ، 5x − 3y = −1 → y = −3x/2 + 7/2 ، 5x − (−9x/2 + 21/2) = −1 | نعوض عبارة y في المعادلة الأخرى. | Substitute this expression of y into the other equation. |
| 3 | `system.solve_one` | y = −3x/2 + 7/2 ، 5x − (−9x/2 + 21/2) = −1 → y = −3x/2 + 7/2 ، 19x − 21 = −2 | نضرب طرفي المعادلة بالعدد 2، وهو المضاعف المشترك الأصغر للمقامات. | Multiply both sides by 2, the least common multiple of the denominators. |
| 4 | `system.solve_one` | y = −3x/2 + 7/2 ، 19x − 21 = −2 → y = −3x/2 + 7/2 ، 19x = 19 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 5 | `system.solve_one` | y = −3x/2 + 7/2 ، 19x = 19 → y = −3x/2 + 7/2 ، x = 1 | نقسم الطرفين على 19. | Divide both sides by 19. |
| 6 | `system.back_substitute` | y = −3x/2 + 7/2 ، x = 1 → x = 1 ، y = 2 | نعوض x = 1 فنجد y. | Put x = 1 back to find y. |
| 7 | `system.solution` | 3x + 2y = 7 ، 5x − 3y = −1 → (1, 2) | للجملة حل وحيد. | The system has exactly one solution. |

## 47. solve: x + y + z = 6; x − y + z = 2; 2x + y − z = 1

method: `system`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `system.eliminate` | x + y + z = 6 ، x − y + z = 2 ، 2x + y − z = 1 → x + y + z = 6 ، y = 2 ، y + 3z = 11 | نحذف x من المعادلات التي تلي المعادلة 1. | Eliminate x from the equations below equation 1. |
| 2 | `system.eliminate` | x + y + z = 6 ، y = 2 ، y + 3z = 11 → x + y + z = 6 ، y = 2 ، z = 3 | نحذف y من المعادلات التي تلي المعادلة 2. | Eliminate y from the equations below equation 2. |
| 3 | `system.back_substitute3` | x + y + z = 6 ، y = 2 ، z = 3 → x = 1 ، y = 2 ، z = 3 | بالتعويض التراجعي: x = 1. | Back substitution: x = 1. |
| 4 | `system.solution` | x + y + z = 6 ، x − y + z = 2 ، 2x + y − z = 1 → (1, 2, 3) | للجملة حل وحيد. | The system has exactly one solution. |

## 48. solve: x^2 − 3x − 4 > 0

method: `sign_table`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `inequality.sign_table` | x² − 3x − 4 > 0 → x² − 3x − 4 > 0 | ندرس إشارة الطرف الأول في جدول الإشارات (القيم الحرجة: −1 ، 4). | Study the sign of the left side in a sign table (critical values: −1 ، 4). |
| 2 | `inequality.solution` | x² − 3x − 4 > 0 → S = ]−∞, −1[ ∪ ]4, +∞[ | نقرأ مجموعة الحلول من السطر الأخير في جدول الإشارات. | Read the solution set from the last row of the sign table. |

## 49. solve: (x − 1)(x + 2) ≤ 0

method: `sign_table`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `inequality.sign_table` | (x − 1)(x + 2) ≤ 0 → (x − 1)(x + 2) ≤ 0 | ندرس إشارة الطرف الأول في جدول الإشارات (القيم الحرجة: −2 ، 1). | Study the sign of the left side in a sign table (critical values: −2 ، 1). |
| 2 | `inequality.solution` | (x − 1)(x + 2) ≤ 0 → S = [−2, 1] | نقرأ مجموعة الحلول من السطر الأخير في جدول الإشارات. | Read the solution set from the last row of the sign table. |

## 50. solve: (2x − 1)/(x + 3) ≥ 0

method: `sign_table`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `inequality.sign_table` | (2x − 1)/(x + 3) ≥ 0 → (2x − 1)/(x + 3) ≥ 0 | ندرس إشارة الطرف الأول في جدول الإشارات (القيم الحرجة: −3 ، 1/2). | Study the sign of the left side in a sign table (critical values: −3 ، 1/2). |
| 2 | `inequality.solution` | (2x − 1)/(x + 3) ≥ 0 → S = ]−∞, −3[ ∪ [1/2, +∞[ | نقرأ مجموعة الحلول من السطر الأخير في جدول الإشارات. | Read the solution set from the last row of the sign table. |

## 51. solve: −x^2 + 4 < 0

method: `sign_table`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `inequality.sign_table` | −x² + 4 < 0 → −x² + 4 < 0 | ندرس إشارة الطرف الأول في جدول الإشارات (القيم الحرجة: −2 ، 2). | Study the sign of the left side in a sign table (critical values: −2 ، 2). |
| 2 | `inequality.solution` | −x² + 4 < 0 → S = ]−∞, −2[ ∪ ]2, +∞[ | نقرأ مجموعة الحلول من السطر الأخير في جدول الإشارات. | Read the solution set from the last row of the sign table. |

## 52. solve: e^(2x − 1) = e^(x + 3)

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `exp.equal` | e^(2x − 1) = e^(x + 3) → 2x − 1 = x + 3 | التابع الأسي متزايد تمامًا على ℝ: e^a = e^b ⇔ a = b (و e^a < e^b ⇔ a < b). | The exponential function is strictly increasing: e^a = e^b ⇔ a = b (and e^a < e^b ⇔ a < b). |
| 2 | `linear.collect` | 2x − 1 = x + 3 → x = 4 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 3 | `linear.solution` | 2x − 1 = x + 3 → S = {4} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 4 | `exp.solution` | e^(2x − 1) = e^(x + 3) → S = {4} | مجموعة الحلول. | The solution set. |

## 53. solve: e^x = 5

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `exp.take_ln` | e^x = 5 → x = ln(5) | 5 > 0، فنأخذ اللوغاريتم النيبيري ln لطرفي العلاقة (التابع ln متزايد تمامًا). | 5 > 0: take the natural logarithm of both sides (ln is strictly increasing). |
| 2 | `linear.solution` | x = ln(5) → S = {ln(5)} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 3 | `exp.solution` | e^x = 5 → S = {ln(5)} | مجموعة الحلول. | The solution set. |

## 54. solve: ln(x) = 2

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `log.domain` | ln(x) = 2 → x > 0 | شرط وجود اللوغاريتم النيبيري أن يكون ما بداخله موجبًا تمامًا: x > 0. | The logarithm needs positive arguments: x > 0. |
| 2 | `log.domain_set` | x > 0 → S = ]0, +∞[ | مجموعة تعريف المسألة. | The domain of the problem. |
| 3 | `log.take_exp` | ln(x) = 2 → x = e² | ln u = 2 ⇔ u = e^2. | ln u = 2 ⇔ u = e^2 (exponentiate both sides). |
| 4 | `linear.solution` | x = e² → S = {e²} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 5 | `log.check_domain` | x = e² ، x > 0 → S = {e²} | نحتفظ فقط بالقيم التي تنتمي إلى مجموعة التعريف. | Keep only the values that lie in the domain. |
| 6 | `log.solution` | ln(x) = 2 → S = {e²} | مجموعة الحلول. | The solution set. |

## 55. solve: ln(2x − 1) = ln(x + 3)

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `log.domain` | ln(2x − 1) = ln(x + 3) → 2x − 1 > 0 ، x + 3 > 0 | شرط وجود اللوغاريتم النيبيري أن يكون ما بداخله موجبًا تمامًا: 2x − 1 > 0 ، x + 3 > 0. | The logarithm needs positive arguments: 2x − 1 > 0 ، x + 3 > 0. |
| 2 | `log.domain_set` | 2x − 1 > 0 ، x + 3 > 0 → S = ]1/2, +∞[ | مجموعة تعريف المسألة. | The domain of the problem. |
| 3 | `log.equal` | ln(2x − 1) = ln(x + 3) → 2x − 1 = x + 3 | التابع ln متزايد تمامًا على ]0, +∞[: ln a = ln b ⇔ a = b (و ln a < ln b ⇔ a < b) حيث a > 0 و b > 0. | ln is strictly increasing on ]0, +∞[: ln a = ln b ⇔ a = b (and ln a < ln b ⇔ a < b) for a, b > 0. |
| 4 | `linear.collect` | 2x − 1 = x + 3 → x = 4 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 5 | `linear.solution` | 2x − 1 = x + 3 → S = {4} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 6 | `log.check_domain` | 2x − 1 = x + 3 ، 2x − 1 > 0 ، x + 3 > 0 → S = {4} | نحتفظ فقط بالقيم التي تنتمي إلى مجموعة التعريف. | Keep only the values that lie in the domain. |
| 7 | `log.solution` | ln(2x − 1) = ln(x + 3) → S = {4} | مجموعة الحلول. | The solution set. |

## 56. solve: e^(2x) − 3e^x + 2 = 0

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `exp.substitute` | e^(2x) − 3e^x + 2 = 0 → t² − 3t + 2 = 0 | نضع t = e^x حيث t > 0، فنحصل على معادلة من الدرجة الثانية في t. | Put t = e^x (with t > 0) to get an equation of the second degree in t. |
| 2 | `quadratic.delta` | t² − 3t + 2 = 0 → Δ = 1 | نحسب المميز حيث a = 1 و b = −3 و c = 2: Δ = b² − 4ac = (−3)² − 4·1·2 = 1. | Compute the discriminant with a = 1, b = −3, c = 2: Δ = b² − 4ac = (−3)² − 4·1·2 = 1. |
| 3 | `quadratic.two_roots` | t² − 3t + 2 = 0 → t = 1 أو t = 2 | Δ > 0، فللمعادلة جذران مختلفان: t₁ = (3 − 1)/2 = 1 و t₂ = (3 + 1)/2 = 2. | Δ > 0: two distinct roots t₁ = (3 − 1)/2 = 1 and t₂ = (3 + 1)/2 = 2. |
| 4 | `poly.solution` | t² − 3t + 2 = 0 → S = {1, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 5 | `exp.back` | e^(2x) − 3e^x + 2 = 0 → e^x = 1 أو e^x = 2 | نعود إلى المجهول: e^x يساوي كل جذر وجدناه لـ t. | Go back to the unknown: e^x equals each root found for t. |
| 6 | `exp.take_ln` | e^x = 1 → x = 0 | 1 > 0، فنأخذ اللوغاريتم النيبيري ln لطرفي العلاقة (التابع ln متزايد تمامًا). | 1 > 0: take the natural logarithm of both sides (ln is strictly increasing). |
| 7 | `exp.take_ln` | e^x = 2 → x = ln(2) | 2 > 0، فنأخذ اللوغاريتم النيبيري ln لطرفي العلاقة (التابع ln متزايد تمامًا). | 2 > 0: take the natural logarithm of both sides (ln is strictly increasing). |
| 8 | `exp.solution` | e^(2x) − 3e^x + 2 = 0 → S = {0, ln(2)} | مجموعة الحلول. | The solution set. |

## 57. solve: ln(x)^2 − ln(x) − 2 = 0

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `log.domain` | ln(x)² − ln(x) − 2 = 0 → x > 0 | شرط وجود اللوغاريتم النيبيري أن يكون ما بداخله موجبًا تمامًا: x > 0. | The logarithm needs positive arguments: x > 0. |
| 2 | `log.domain_set` | x > 0 → S = ]0, +∞[ | مجموعة تعريف المسألة. | The domain of the problem. |
| 3 | `log.substitute` | ln(x)² − ln(x) − 2 = 0 → t² − t − 2 = 0 | نضع t = ln(x)، فنحصل على معادلة من الدرجة الثانية في t. | Put t = ln(x) to get an equation of the second degree in t. |
| 4 | `quadratic.delta` | t² − t − 2 = 0 → Δ = 9 | نحسب المميز حيث a = 1 و b = −1 و c = −2: Δ = b² − 4ac = (−1)² − 4·1·(−2) = 9. | Compute the discriminant with a = 1, b = −1, c = −2: Δ = b² − 4ac = (−1)² − 4·1·(−2) = 9. |
| 5 | `quadratic.two_roots` | t² − t − 2 = 0 → t = −1 أو t = 2 | Δ > 0، فللمعادلة جذران مختلفان: t₁ = (1 − 3)/2 = −1 و t₂ = (1 + 3)/2 = 2. | Δ > 0: two distinct roots t₁ = (1 − 3)/2 = −1 and t₂ = (1 + 3)/2 = 2. |
| 6 | `poly.solution` | t² − t − 2 = 0 → S = {−1, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 7 | `log.back` | ln(x)² − ln(x) − 2 = 0 → ln(x) = −1 أو ln(x) = 2 | نعود إلى المجهول: ln(x) يساوي كل جذر وجدناه لـ t. | Go back to the unknown: ln(x) equals each root found for t. |
| 8 | `log.take_exp` | ln(x) = −1 → x = 1/e | ln u = −1 ⇔ u = e^−1. | ln u = −1 ⇔ u = e^−1 (exponentiate both sides). |
| 9 | `log.take_exp` | ln(x) = 2 → x = e² | ln u = 2 ⇔ u = e^2. | ln u = 2 ⇔ u = e^2 (exponentiate both sides). |
| 10 | `log.solution` | ln(x)² − ln(x) − 2 = 0 → S = {1/e, e²} | مجموعة الحلول. | The solution set. |

## 58. solve: e^x > 2

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `exp.take_ln` | e^x > 2 → x > ln(2) | 2 > 0، فنأخذ اللوغاريتم النيبيري ln لطرفي العلاقة (التابع ln متزايد تمامًا). | 2 > 0: take the natural logarithm of both sides (ln is strictly increasing). |
| 2 | `linear_inequality.solution` | x > ln(2) → S = ]ln(2), +∞[ | مجموعة حلول المتراجحة على شكل مجال. | The solution set of the inequality, as an interval. |
| 3 | `exp.solution` | e^x > 2 → S = ]ln(2), +∞[ | مجموعة الحلول. | The solution set. |

## 59. solve: ln(x − 1) < 0

method: `exp_log`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `log.domain` | ln(x − 1) < 0 → x − 1 > 0 | شرط وجود اللوغاريتم النيبيري أن يكون ما بداخله موجبًا تمامًا: x − 1 > 0. | The logarithm needs positive arguments: x − 1 > 0. |
| 2 | `log.domain_set` | x − 1 > 0 → S = ]1, +∞[ | مجموعة تعريف المسألة. | The domain of the problem. |
| 3 | `log.take_exp` | ln(x − 1) < 0 → x − 1 < 1 | ln u = 0 ⇔ u = e^0. | ln u = 0 ⇔ u = e^0 (exponentiate both sides). |
| 4 | `linear_inequality.collect` | x − 1 < 1 → x < 2 | ننقل الحدود التي تحوي x إلى الطرف الأول والأعداد إلى الطرف الثاني. | Move the terms with x to the left side and the numbers to the right side. |
| 5 | `linear_inequality.solution` | x − 1 < 1 → S = ]−∞, 2[ | مجموعة حلول المتراجحة على شكل مجال. | The solution set of the inequality, as an interval. |
| 6 | `log.check_domain` | x − 1 < 1 ، x − 1 > 0 → S = ]1, 2[ | نحتفظ فقط بالقيم التي تنتمي إلى مجموعة التعريف. | Keep only the values that lie in the domain. |
| 7 | `log.solution` | ln(x − 1) < 0 → S = ]1, 2[ | مجموعة الحلول. | The solution set. |

## 60. solve: x^4 − 5x^2 + 4 = 0

method: `biquadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `biquadratic.substitute` | x⁴ − 5x² + 4 = 0 → t² − 5t + 4 = 0 | تحوي المعادلة قوى زوجية فقط: نضع t = x² حيث t ≥ 0 فنحصل على معادلة من الدرجة الثانية. | Only even powers appear: put t = x² (t ≥ 0) to get an equation of the second degree. |
| 2 | `quadratic.delta` | t² − 5t + 4 = 0 → Δ = 9 | نحسب المميز حيث a = 1 و b = −5 و c = 4: Δ = b² − 4ac = (−5)² − 4·1·4 = 9. | Compute the discriminant with a = 1, b = −5, c = 4: Δ = b² − 4ac = (−5)² − 4·1·4 = 9. |
| 3 | `quadratic.two_roots` | t² − 5t + 4 = 0 → t = 1 أو t = 4 | Δ > 0، فللمعادلة جذران مختلفان: t₁ = (5 − 3)/2 = 1 و t₂ = (5 + 3)/2 = 4. | Δ > 0: two distinct roots t₁ = (5 − 3)/2 = 1 and t₂ = (5 + 3)/2 = 4. |
| 4 | `poly.solution` | t² − 5t + 4 = 0 → S = {1, 4} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 5 | `biquadratic.back` | x⁴ − 5x² + 4 = 0 → x² = 1 أو x² = 4 | نعود إلى المجهول: x² يساوي كل جذر وجدناه لـ t. | Go back to the unknown: x² equals each root found for t. |
| 6 | `quadratic.square_root` | x² = 1 → x = −1 أو x = 1 | x² = 1 حيث 1 > 0 تعني x = −1 أو x = 1. | x² = 1 with 1 > 0 gives x = −1 or x = 1. |
| 7 | `quadratic.square_root` | x² = 4 → x = −2 أو x = 2 | x² = 4 حيث 4 > 0 تعني x = −2 أو x = 2. | x² = 4 with 4 > 0 gives x = −2 or x = 2. |
| 8 | `poly.solution` | x⁴ − 5x² + 4 = 0 → S = {−2, −1, 1, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 61. solve: x^4 − x^2 − 12 = 0

method: `biquadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `biquadratic.substitute` | x⁴ − x² − 12 = 0 → t² − t − 12 = 0 | تحوي المعادلة قوى زوجية فقط: نضع t = x² حيث t ≥ 0 فنحصل على معادلة من الدرجة الثانية. | Only even powers appear: put t = x² (t ≥ 0) to get an equation of the second degree. |
| 2 | `quadratic.delta` | t² − t − 12 = 0 → Δ = 49 | نحسب المميز حيث a = 1 و b = −1 و c = −12: Δ = b² − 4ac = (−1)² − 4·1·(−12) = 49. | Compute the discriminant with a = 1, b = −1, c = −12: Δ = b² − 4ac = (−1)² − 4·1·(−12) = 49. |
| 3 | `quadratic.two_roots` | t² − t − 12 = 0 → t = −3 أو t = 4 | Δ > 0، فللمعادلة جذران مختلفان: t₁ = (1 − 7)/2 = −3 و t₂ = (1 + 7)/2 = 4. | Δ > 0: two distinct roots t₁ = (1 − 7)/2 = −3 and t₂ = (1 + 7)/2 = 4. |
| 4 | `poly.solution` | t² − t − 12 = 0 → S = {−3, 4} | مجموعة حلول المعادلة. | The solution set of the equation. |
| 5 | `biquadratic.back` | x⁴ − x² − 12 = 0 → x² = −3 أو x² = 4 | نعود إلى المجهول: x² يساوي كل جذر وجدناه لـ t. | Go back to the unknown: x² equals each root found for t. |
| 6 | `biquadratic.negative` | x² = −3 → S = ∅ | لا يمكن أن يساوي المربع العدد السالب −3، فلا حلول هنا. | A square cannot equal the negative number −3: no solution here. |
| 7 | `quadratic.square_root` | x² = 4 → x = −2 أو x = 2 | x² = 4 حيث 4 > 0 تعني x = −2 أو x = 2. | x² = 4 with 4 > 0 gives x = −2 or x = 2. |
| 8 | `poly.solution` | x⁴ − x² − 12 = 0 → S = {−2, 2} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 62. solve: |2x − 3| = 5

method: `abs`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `abs.split_equation` | \|2x − 3\| = 5 → 2x − 3 = 5 أو 2x − 3 = −5 | \|A\| = c حيث c = 5 > 0 تعني A = c أو A = −c. | \|A\| = c with c = 5 > 0 means A = c or A = −c. |
| 2 | `abs.solve_each` | 2x − 3 = 5 أو 2x − 3 = −5 → x = 4 أو x = −1 | نحل كل علاقة من الدرجة الأولى. | Solve each first-degree relation. |
| 3 | `abs.solution` | \|2x − 3\| = 5 → S = {−1, 4} | مجموعة الحلول. | The solution set. |

## 63. solve: |x + 1| < 4

method: `abs`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `abs.split_less` | \|x + 1\| < 4 → x + 1 > −4 ، x + 1 < 4 | \|A\| < c حيث c = 4 > 0 تعني −c < A < c. | \|A\| < c with c = 4 > 0 means −c < A < c. |
| 2 | `abs.solve_each` | x + 1 > −4 ، x + 1 < 4 → x > −5 ، x < 3 | نحل كل علاقة من الدرجة الأولى. | Solve each first-degree relation. |
| 3 | `abs.solution` | \|x + 1\| < 4 → S = ]−5, 3[ | مجموعة الحلول. | The solution set. |

## 64. solve: |3x − 6| ≥ 3

method: `abs`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `abs.split_greater` | \|3x − 6\| ≥ 3 → 3x − 6 ≤ −3 أو 3x − 6 ≥ 3 | \|A\| > c حيث c = 3 > 0 تعني A < −c أو A > c. | \|A\| > c with c = 3 > 0 means A < −c or A > c. |
| 2 | `abs.solve_each` | 3x − 6 ≤ −3 أو 3x − 6 ≥ 3 → x ≤ 1 أو x ≥ 3 | نحل كل علاقة من الدرجة الأولى. | Solve each first-degree relation. |
| 3 | `abs.solution` | \|3x − 6\| ≥ 3 → S = ]−∞, 1] ∪ [3, +∞[ | مجموعة الحلول. | The solution set. |

## 65. solve: x^2 − 2x − 8 = 0

method: `quadratic`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.delta` | x² − 2x − 8 = 0 → Δ = 36 | نحسب المميز حيث a = 1 و b = −2 و c = −8: Δ = b² − 4ac = (−2)² − 4·1·(−8) = 36. | Compute the discriminant with a = 1, b = −2, c = −8: Δ = b² − 4ac = (−2)² − 4·1·(−8) = 36. |
| 2 | `quadratic.two_roots` | x² − 2x − 8 = 0 → x = −2 أو x = 4 | Δ > 0، فللمعادلة جذران مختلفان: x₁ = (2 − 6)/2 = −2 و x₂ = (2 + 6)/2 = 4. | Δ > 0: two distinct roots x₁ = (2 − 6)/2 = −2 and x₂ = (2 + 6)/2 = 4. |
| 3 | `poly.solution` | x² − 2x − 8 = 0 → S = {−2, 4} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 66. solve [elimination]: x + y = 5; 2x − y = 1

method: `system.elimination`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `system.add` | x + y = 5 ، 2x − y = 1 → x + y = 5 ، 3x = 6 | نجمع المعادلتين طرفًا إلى طرف فيُحذف y. | Add the two equations side by side: y is eliminated. |
| 2 | `system.solve_one` | x + y = 5 ، 3x = 6 → x + y = 5 ، x = 2 | نقسم الطرفين على 3. | Divide both sides by 3. |
| 3 | `system.back_substitute` | x + y = 5 ، x = 2 → x = 2 ، y = 3 | نعوض x = 2 فنجد y. | Put x = 2 back to find y. |
| 4 | `system.solution` | x + y = 5 ، 2x − y = 1 → (2, 3) | للجملة حل وحيد. | The system has exactly one solution. |

## 67. solve [canonical_form]: x^2 + 4x − 1 = 0

method: `quadratic.canonical_form`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `quadratic.canonical_form` | x² + 4x − 1 = 0 → (x + 2)² − 5 = 0 | نكتب ثلاثي الحدود بالشكل القانوني a(x − α)² + β حيث a = 1 و α = −b/(2a) = −2 و β = −5. | Write the trinomial in canonical form a(x − α)² + β with a = 1, α = −b/(2a) = −2, β = −5. |
| 2 | `quadratic.canonical_move` | (x + 2)² − 5 = 0 → (x + 2)² = 5 | ننقل β إلى الطرف الثاني. | Move β to the right side. |
| 3 | `quadratic.canonical_root` | (x + 2)² = 5 → x + 2 = −√5 أو x + 2 = √5 | X² = 5 حيث 5 > 0 تعني X = −√5 أو X = √5. | X² = 5 with 5 > 0 gives X = −√5 or X = √5. |
| 4 | `poly.solve_each` | x + 2 = −√5 أو x + 2 = √5 → x = −2 − √5 أو x = −2 + √5 | نحل كل معادلة. | Solve each equation. |
| 5 | `poly.solution` | x² + 4x − 1 = 0 → S = {−2 − √5, −2 + √5} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 68. solve [factoring]: x^2 − 5x + 6 = 0

method: `quadratic.factoring`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `poly.factor_trinomial` | x² − 5x + 6 = 0 → (x − 2)(x − 3) = 0 | نحلل ثلاثي الحدود إلى جداء عاملين: (x − 2)(x − 3). | Factor the trinomial into a product of two factors: (x − 2)(x − 3). |
| 2 | `poly.zero_product` | (x − 2)(x − 3) = 0 → x − 2 = 0 أو x − 3 = 0 | يكون الجداء معدومًا إذا وفقط إذا انعدم أحد عوامله. | A product is zero exactly when one of its factors is zero. |
| 3 | `poly.solve_each` | x − 2 = 0 أو x − 3 = 0 → x = 2 أو x = 3 | نحل كل معادلة. | Solve each equation. |
| 4 | `poly.solution` | x² − 5x + 6 = 0 → S = {2, 3} | مجموعة حلول المعادلة. | The solution set of the equation. |

## 69. derivative: x^3 − 3x^2 + 2

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.polynomial` | 2 + x³ − 3x² → −6x + 3x² | نشتق كثير الحدود حدًّا حدًّا مستخدمين (xⁿ)′ = n·xⁿ⁻¹: (x³ − 3x² + 2)′ = 3x² − 6x. | Differentiate the polynomial term by term with (xⁿ)′ = n·xⁿ⁻¹: (x³ − 3x² + 2)′ = 3x² − 6x. |

## 70. derivative: (2x + 1)^3

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.power_chain` | (1 + 2x)³ → 6(1 + 2x)² | مشتق تابع مركب: (uⁿ)′ = n·uⁿ⁻¹·u′ حيث u = 2x + 1 و n = 3، ومنه u′ = 2. | Derivative of a composite function: (uⁿ)′ = n·uⁿ⁻¹·u′ with u = 2x + 1, n = 3, u′ = 2. |

## 71. derivative: x e^x

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.product` | xe^x → e^x + xe^x | مشتق الجداء: (u·v)′ = u′·v + u·v′ حيث u = x و v = e^x، ومنه u′ = 1 و v′ = e^x. | Derivative of a product: (u·v)′ = u′·v + u·v′ with u = x, v = e^x, u′ = 1, v′ = e^x. |
| 2 | `derivative.simplify` | e^x + xe^x → (1 + x)e^x | نُخرج العامل المشترك: f′(x) = (x + 1)e^x. | We take out the common factor: f′(x) = (x + 1)e^x. |

## 72. derivative: (x + 1)/(x − 1)

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.quotient` | (1 + x)/(−1 + x) → (−1 + x − (1 + x))/(−1 + x)² | مشتق القسمة: (u/v)′ = (u′·v − u·v′)/v² حيث u = x + 1 و v = x − 1، ومنه u′ = 1 و v′ = 1. | Derivative of a quotient: (u/v)′ = (u′·v − u·v′)/v² with u = x + 1, v = x − 1, u′ = 1, v′ = 1. |
| 2 | `derivative.simplify` | (−1 + x − (1 + x))/(−1 + x)² → −2(−1 + x)⁻² | نكتب الناتج كسرًا واحدًا ونحلل البسط إن كان له جذر عادي: f′(x) = −2/(x − 1)². | We write the result as one fraction and factor the numerator when it has a rational root: f′(x) = −2/(x − 1)². |

## 73. derivative: ln(x^2 + 1)

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.polynomial` | 1 + x² → 2x | نشتق كثير الحدود حدًّا حدًّا مستخدمين (xⁿ)′ = n·xⁿ⁻¹: (x² + 1)′ = 2x. | Differentiate the polynomial term by term with (xⁿ)′ = n·xⁿ⁻¹: (x² + 1)′ = 2x. |
| 2 | `derivative.ln` | ln(1 + x²) → 2x/(1 + x²) | مشتق تابع مركب: (ln u)′ = u′/u حيث u = x² + 1، ومنه u′ = 2x. | Derivative of a composite function: (ln u)′ = u′/u with u = x² + 1, u′ = 2x. |

## 74. derivative: √(2x + 1)

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.sqrt` | √(1 + 2x) → 2/(2√(1 + 2x)) | مشتق تابع مركب: (√u)′ = u′/(2√u) حيث u = 2x + 1، ومنه u′ = 2. | Derivative of a composite function: (√u)′ = u′/(2√u) with u = 2x + 1, u′ = 2. |
| 2 | `derivative.simplify` | 2/(2√(1 + 2x)) → (1 + 2x)^(−1/2) | نبسّط فنجد التابع المشتق: f′(x) = 1/√(2x + 1). | We simplify: f′(x) = 1/√(2x + 1). |

## 75. derivative: e^(−x^2)

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.exp` | e^(−x²) → −2xe^(−x²) | مشتق تابع مركب: (e^u)′ = u′·e^u حيث u = −x²، ومنه u′ = −2x. | Derivative of a composite function: (e^u)′ = u′·e^u with u = −x², u′ = −2x. |

## 76. derivative: sin(2x) cos x

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.sin` | sin(2x) → 2cos(2x) | مشتق تابع مركب: (sin u)′ = u′·cos u حيث u = 2x، ومنه u′ = 2. | Derivative of a composite function: (sin u)′ = u′·cos u with u = 2x, u′ = 2. |
| 2 | `derivative.product` | sin(2x)cos(x) → 2cos(2x)cos(x) − sin(2x)sin(x) | مشتق الجداء: (u·v)′ = u′·v + u·v′ حيث u = sin(2x) و v = cos(x)، ومنه u′ = 2cos(2x) و v′ = −sin(x). | Derivative of a product: (u·v)′ = u′·v + u·v′ with u = sin(2x), v = cos(x), u′ = 2cos(2x), v′ = −sin(x). |
| 3 | `derivative.simplify` | 2cos(2x)cos(x) − sin(2x)sin(x) → −sin(x)sin(2x) + 2cos(x)cos(2x) | نُخرج العامل المشترك: f′(x) = −sin(x)sin(2x) + 2cos(x)cos(2x). | We take out the common factor: f′(x) = −sin(x)sin(2x) + 2cos(x)cos(2x). |

## 77. derivative: x ln x − x

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.product` | xln(x) → ln(x) + x/x | مشتق الجداء: (u·v)′ = u′·v + u·v′ حيث u = x و v = ln(x)، ومنه u′ = 1 و v′ = 1/x. | Derivative of a product: (u·v)′ = u′·v + u·v′ with u = x, v = ln(x), u′ = 1, v′ = 1/x. |
| 2 | `derivative.sum` | xln(x) − x → 1 + ln(x) − 1 | مشتق مجموع توابع يساوي مجموع مشتقاتها: (x·ln(x) − x)′ = ln(x) + 1 − 1. | The derivative of a sum is the sum of the derivatives: (x·ln(x) − x)′ = ln(x) + 1 − 1. |
| 3 | `derivative.simplify` | 1 + ln(x) − 1 → ln(x) | نبسّط فنجد التابع المشتق: f′(x) = ln(x). | We simplify: f′(x) = ln(x). |

## 78. derivative: (x^2 + 1)/x

method: `derivative.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `derivative.polynomial` | 1 + x² → 2x | نشتق كثير الحدود حدًّا حدًّا مستخدمين (xⁿ)′ = n·xⁿ⁻¹: (x² + 1)′ = 2x. | Differentiate the polynomial term by term with (xⁿ)′ = n·xⁿ⁻¹: (x² + 1)′ = 2x. |
| 2 | `derivative.quotient` | (1 + x²)/x → (2xx − (1 + x²))/x² | مشتق القسمة: (u/v)′ = (u′·v − u·v′)/v² حيث u = x² + 1 و v = x، ومنه u′ = 2x و v′ = 1. | Derivative of a quotient: (u/v)′ = (u′·v − u·v′)/v² with u = x² + 1, v = x, u′ = 2x, v′ = 1. |
| 3 | `derivative.simplify` | (2xx − (1 + x²))/x² → (1 + x)(−1 + x)x⁻² | نكتب الناتج كسرًا واحدًا ونحلل البسط إن كان له جذر عادي: f′(x) = (x + 1)(x − 1)/x². | We write the result as one fraction and factor the numerator when it has a rational root: f′(x) = (x + 1)(x − 1)/x². |

## 79. limit: (x^2 − 1)/(x − 1), x → 1

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.substitution` | −1 + x² → 0 | التابع معرّف ومستمر عند 1: بالتعويض المباشر نهاية x² − 1 هي 0. | The function is defined and continuous at 1: by direct substitution the limit of x² − 1 is 0. |
| 2 | `limit.substitution` | −1 + x → 0 | التابع معرّف ومستمر عند 1: بالتعويض المباشر نهاية x − 1 هي 0. | The function is defined and continuous at 1: by direct substitution the limit of x − 1 is 0. |
| 3 | `limit.factor` | (−1 + x²)/(−1 + x) → (−1 + x)(1 + x)/(−1 + x) | حالة عدم تعيين من الشكل 0/0: x − 1 جذر للبسط والمقام معًا، فنحلل إلى عوامل: (x − 1)(x + 1)/(x − 1). | Indeterminate form 0/0: x − 1 is a root of the numerator and of the denominator, so we factor by x − 1: (x − 1)(x + 1)/(x − 1). |
| 4 | `limit.cancel` | (−1 + x)(1 + x)/(−1 + x) → 1 + x | نختصر العامل المشترك x − 1 (وهو غير معدوم عندما x ≠ 1): x + 1. | We simplify by the common factor x − 1 (it is not zero for x ≠ 1): x + 1. |
| 5 | `limit.substitution` | 1 + x → 2 | التابع معرّف ومستمر عند 1: بالتعويض المباشر نهاية x + 1 هي 2. | The function is defined and continuous at 1: by direct substitution the limit of x + 1 is 2. |
| 6 | `limit.result` | (−1 + x²)/(−1 + x) → 2 | إذن نهاية (x² − 1)/(x − 1) عندما x → 1 هي 2. | Therefore the limit of (x² − 1)/(x − 1) as x → 1 is 2. |

## 80. limit: (√(x + 1) − 1)/x, x → 0

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.substitution` | −1 + √(1 + x) → 0 | التابع معرّف ومستمر عند 0: بالتعويض المباشر نهاية √(x + 1) − 1 هي 0. | The function is defined and continuous at 0: by direct substitution the limit of √(x + 1) − 1 is 0. |
| 2 | `limit.conjugate` | (−1 + √(1 + x))/x → x/(x(√(1 + x) + 1)) | حالة عدم تعيين من الشكل 0/0: نضرب ونقسم على المرافق: x/(x(√(x + 1) + 1)). | Indeterminate form 0/0: we multiply and divide by the conjugate expression: x/(x(√(x + 1) + 1)). |
| 3 | `limit.cancel` | x/(x(√(1 + x) + 1)) → (√(1 + x) + 1)⁻¹ | نختصر العامل المشترك x (وهو غير معدوم عندما x ≠ 0): 1/(√(x + 1) + 1). | We simplify by the common factor x (it is not zero for x ≠ 0): 1/(√(x + 1) + 1). |
| 4 | `limit.substitution` | (1 + √(1 + x))⁻¹ → 1/2 | التابع معرّف ومستمر عند 0: بالتعويض المباشر نهاية 1/(√(x + 1) + 1) هي 1/2. | The function is defined and continuous at 0: by direct substitution the limit of 1/(√(x + 1) + 1) is 1/2. |
| 5 | `limit.result` | (−1 + √(1 + x))/x → 1/2 | إذن نهاية (√(x + 1) − 1)/x عندما x → 0 هي 1/2. | Therefore the limit of (√(x + 1) − 1)/x as x → 0 is 1/2. |

## 81. limit: (2x^2 + 3)/(x^2 − 1), x → +oo

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.sum` | 3 + 2x² → +∞ | نهاية مجموع عندما x → +∞: نهاية 2x² + 3 هي +∞. | Limit of a sum as x → +∞: the limit of 2x² + 3 is +∞. |
| 2 | `limit.sum` | −1 + x² → +∞ | نهاية مجموع عندما x → +∞: نهاية x² − 1 هي +∞. | Limit of a sum as x → +∞: the limit of x² − 1 is +∞. |
| 3 | `limit.dominant_quotient` | (3 + 2x²)/(−1 + x²) → 2x²/x² | حالة عدم تعيين من الشكل ∞/∞: نهاية التابع الكسري عند +∞ هي نهاية قسمة الحدين الأعلى درجة، فالتابع (2x² + 3)/(x² − 1) يسلك سلوك 2x²/x². | Indeterminate form ∞/∞: at +∞ a rational function has the limit of the quotient of the highest-degree terms, so (2x² + 3)/(x² − 1) behaves like 2x²/x². |
| 4 | `limit.simplify` | 2x²/x² → 2 | نبسّط: 2. | We simplify: 2. |
| 5 | `limit.result` | (3 + 2x²)/(−1 + x²) → 2 | إذن نهاية (2x² + 3)/(x² − 1) عندما x → +∞ هي 2. | Therefore the limit of (2x² + 3)/(x² − 1) as x → +∞ is 2. |

## 82. limit: √(x^2 + 1) − x, x → +oo

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.sum` | 1 + x² → +∞ | نهاية مجموع عندما x → +∞: نهاية x² + 1 هي +∞. | Limit of a sum as x → +∞: the limit of x² + 1 is +∞. |
| 2 | `limit.power` | √(1 + x²) → +∞ | نهاية قوة عندما x → +∞: u = x² + 1 يسعى إلى +∞، فالتابع √(x² + 1) يسعى إلى +∞. | Limit of a power as x → +∞: u = x² + 1 tends to +∞, so √(x² + 1) tends to +∞. |
| 3 | `limit.conjugate` | √(1 + x²) − x → (√(1 + x²) + x)⁻¹ | حالة عدم تعيين من الشكل ∞ − ∞: نضرب ونقسم على المرافق: 1/(√(x² + 1) + x). | Indeterminate form ∞ − ∞: we multiply and divide by the conjugate expression: 1/(√(x² + 1) + x). |
| 4 | `limit.sum` | 1 + x² → +∞ | نهاية مجموع عندما x → +∞: نهاية x² + 1 هي +∞. | Limit of a sum as x → +∞: the limit of x² + 1 is +∞. |
| 5 | `limit.power` | √(1 + x²) → +∞ | نهاية قوة عندما x → +∞: u = x² + 1 يسعى إلى +∞، فالتابع √(x² + 1) يسعى إلى +∞. | Limit of a power as x → +∞: u = x² + 1 tends to +∞, so √(x² + 1) tends to +∞. |
| 6 | `limit.sum` | x + √(1 + x²) → +∞ | نهاية مجموع عندما x → +∞: نهاية x + √(x² + 1) هي +∞. | Limit of a sum as x → +∞: the limit of x + √(x² + 1) is +∞. |
| 7 | `limit.quotient` | (x + √(1 + x²))⁻¹ → 0 | نهاية قسمة عندما x → +∞: نهاية 1/(x + √(x² + 1)) هي 0. | Limit of a quotient as x → +∞: the limit of 1/(x + √(x² + 1)) is 0. |
| 8 | `limit.result` | √(1 + x²) − x → 0 | إذن نهاية √(x² + 1) − x عندما x → +∞ هي 0. | Therefore the limit of √(x² + 1) − x as x → +∞ is 0. |

## 83. limit: sin(3x)/x, x → 0

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.substitution` | sin(3x) → 0 | التابع معرّف ومستمر عند 0: بالتعويض المباشر نهاية sin(3x) هي 0. | The function is defined and continuous at 0: by direct substitution the limit of sin(3x) is 0. |
| 2 | `limit.famous_rewrite` | sin(3x)/x → 3sin(3x)x/(3xx) | نُظهر نهاية شهيرة حيث u = 3x يسعى إلى 0: 3sin(3x)x/(3xx). | We bring out a famous limit with u = 3x, which tends to 0: 3sin(3x)x/(3xx). |
| 3 | `limit.famous_sin` | sin(3x)/(3x) → 1 | نهاية شهيرة: sin u/u → 1 عندما u → 0؛ هنا u = 3x، فالتابع sin(3x)/(3x) يسعى إلى 1. | Famous limit: sin u/u → 1 when u → 0; here u = 3x, so sin(3x)/(3x) tends to 1. |
| 4 | `limit.result` | sin(3x)/x → 3 | إذن نهاية sin(3x)/x عندما x → 0 هي 3. | Therefore the limit of sin(3x)/x as x → 0 is 3. |

## 84. limit: (e^x − 1)/x, x → 0

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.substitution` | −1 + e^x → 0 | التابع معرّف ومستمر عند 0: بالتعويض المباشر نهاية e^x − 1 هي 0. | The function is defined and continuous at 0: by direct substitution the limit of e^x − 1 is 0. |
| 2 | `limit.famous_rewrite` | (−1 + e^x)/x → (−1 + e^x)x/(xx) | نُظهر نهاية شهيرة حيث u = x يسعى إلى 0: (e^x − 1)x/(xx). | We bring out a famous limit with u = x, which tends to 0: (e^x − 1)x/(xx). |
| 3 | `limit.famous_exp` | (−1 + e^x)/x → 1 | نهاية شهيرة: (e^u − 1)/u → 1 عندما u → 0؛ هنا u = x، فالتابع (e^x − 1)/x يسعى إلى 1. | Famous limit: (e^u − 1)/u → 1 when u → 0; here u = x, so (e^x − 1)/x tends to 1. |
| 4 | `limit.result` | (−1 + e^x)/x → 1 | إذن نهاية (e^x − 1)/x عندما x → 0 هي 1. | Therefore the limit of (e^x − 1)/x as x → 0 is 1. |

## 85. limit: x e^(−x), x → +oo

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.exp` | e^(−x) → 0 | نهاية تابع مركب عندما x → +∞: u = −x يسعى إلى −∞، فالتابع e^(−x) يسعى إلى 0. | Limit of a composite function as x → +∞: u = −x tends to −∞, so e^(−x) tends to 0. |
| 2 | `limit.growth` | xe^(−x) → 0 | مقارنة سرعة النمو عندما x → +∞: التابع الأسي يتغلب على قوى x، فنهاية xe^(−x) هي 0. | Comparison of growth as x → +∞: the exponential function wins over the powers of x, so the limit of xe^(−x) is 0. |

## 86. limit: ln(x)/x, x → +oo

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.composite` | ln(x) → +∞ | نهاية تابع مركب عندما x → +∞: u = x يسعى إلى +∞، فالتابع ln(x) يسعى إلى +∞. | Limit of a composite function as x → +∞: u = x tends to +∞, so ln(x) tends to +∞. |
| 2 | `limit.growth` | ln(x)/x → 0 | مقارنة سرعة النمو عندما x → +∞: قوى x تتغلب على ln x، فنهاية ln(x)/x هي 0. | Comparison of growth as x → +∞: the powers of x win over ln x, so the limit of ln(x)/x is 0. |

## 87. limit: x ln x, x → 0

method: `limit.rules`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.composite` | ln(x) → −∞ | نهاية تابع مركب عندما x → 0⁺: u = x يسعى إلى 0⁺، فالتابع ln(x) يسعى إلى −∞. | Limit of a composite function as x → 0⁺: u = x tends to 0⁺, so ln(x) tends to −∞. |
| 2 | `limit.growth` | xln(x) → 0 | مقارنة سرعة النمو عندما x → 0⁺: قوى x تتغلب على ln x، فنهاية x·ln(x) هي 0. | Comparison of growth as x → 0⁺: the powers of x win over ln x, so the limit of x·ln(x) is 0. |

## 88. limit: 1/(x − 2), x → 2

method: `limit.one_sided`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `limit.substitution` | −2 + x → 0⁺ | التابع معرّف ومستمر عند 2⁺: بالتعويض المباشر نهاية x − 2 هي 0⁺. | The function is defined and continuous at 2⁺: by direct substitution the limit of x − 2 is 0⁺. |
| 2 | `limit.over_zero` | (−2 + x)⁻¹ → +∞ | عندما x → 2⁺ نهاية البسط 1 غير معدومة والمقام 0⁺ يسعى إلى 0 بإشارة ثابتة: نهاية 1/(x − 2) هي +∞. | As x → 2⁺ the numerator 1 has a non-zero limit and the denominator 0⁺ tends to 0 with a constant sign: the limit of 1/(x − 2) is +∞. |
| 3 | `limit.substitution` | −2 + x → 0⁻ | التابع معرّف ومستمر عند 2⁻: بالتعويض المباشر نهاية x − 2 هي 0⁻. | The function is defined and continuous at 2⁻: by direct substitution the limit of x − 2 is 0⁻. |
| 4 | `limit.over_zero` | (−2 + x)⁻¹ → −∞ | عندما x → 2⁻ نهاية البسط 1 غير معدومة والمقام 0⁻ يسعى إلى 0 بإشارة ثابتة: نهاية 1/(x − 2) هي −∞. | As x → 2⁻ the numerator 1 has a non-zero limit and the denominator 0⁻ tends to 0 with a constant sign: the limit of 1/(x − 2) is −∞. |
| 5 | `limit.both_sides` | (−2 + x)⁻¹ → ∄ | النهاية من اليمين (+∞) تختلف عن النهاية من اليسار (−∞) عند 2⁺، فليس للتابع 1/(x − 2) نهاية عند 2⁺. | The limit from the right (+∞) and the limit from the left (−∞) at 2⁺ differ, so 1/(x − 2) has no limit at 2⁺. |

## 89. antiderivative: 3x^2 − 4x + 1

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.polynomial` | 1 − 4x + 3x² → x + x³ − 2x² | تابع أصلي لكثير حدود نجده حدًّا حدًّا مستخدمين xⁿ → xⁿ⁺¹/(n + 1): F(x) = x³ − 2x² + x. | An antiderivative of a polynomial, term by term with xⁿ → xⁿ⁺¹/(n + 1): F(x) = x³ − 2x² + x. |

## 90. antiderivative: (2x + 1)^4

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.affine_power` | (1 + 2x)⁴ → (1 + 2x)⁵/10 | نضع u = 2x + 1 (u′ = 2): تابع أصلي للتابع (ax + b)ⁿ هو (ax + b)ⁿ⁺¹/(a(n + 1))، فللتابع (2x + 1)⁴ نأخذ (2x + 1)⁵/10. | With u = 2x + 1 (u′ = 2): an antiderivative of (ax + b)ⁿ is (ax + b)ⁿ⁺¹/(a(n + 1)), so of (2x + 1)⁴ we take (2x + 1)⁵/10. |

## 91. antiderivative: 2x/(x^2 + 1)

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.u_prime_over_u` | 2x/(1 + x²) → ln(1 + x²) | الشكل u′/u حيث u = x² + 1 و u′ = 2x: تابع أصلي هو ln\|u\|، فللتابع 2x/(x² + 1) نأخذ ln(x² + 1). | The form u′/u with u = x² + 1, u′ = 2x: an antiderivative is ln\|u\|, so of 2x/(x² + 1) we take ln(x² + 1). |

## 92. antiderivative: e^(3x − 1)

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.affine_exp` | e^(−1 + 3x) → e^(−1 + 3x)/3 | نضع u = 3x − 1 (u′ = 3): تابع أصلي للتابع e^(ax + b) هو e^(ax + b)/a، فللتابع e^(3x − 1) نأخذ e^(3x − 1)/3. | With u = 3x − 1 (u′ = 3): an antiderivative of e^(ax + b) is e^(ax + b)/a, so of e^(3x − 1) we take e^(3x − 1)/3. |

## 93. antiderivative: cos(2x)

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.affine_cos` | cos(2x) → sin(2x)/2 | نضع u = 2x (u′ = 2): تابع أصلي للتابع cos(ax + b) هو sin(ax + b)/a، فللتابع cos(2x) نأخذ sin(2x)/2. | With u = 2x (u′ = 2): an antiderivative of cos(ax + b) is sin(ax + b)/a, so of cos(2x) we take sin(2x)/2. |

## 94. antiderivative: 1/(2x + 5)

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.affine_ln` | (5 + 2x)⁻¹ → ln(\|5 + 2x\|)/2 | نضع u = 2x + 5 (u′ = 2): تابع أصلي للتابع 1/(ax + b) هو ln\|ax + b\|/a، فللتابع 1/(2x + 5) نأخذ ln(\|2x + 5\|)/2. | With u = 2x + 5 (u′ = 2): an antiderivative of 1/(ax + b) is ln\|ax + b\|/a, so of 1/(2x + 5) we take ln(\|2x + 5\|)/2. |

## 95. antiderivative: x(x^2 + 1)^3

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.u_prime_u_n` | x(1 + x²)³ → (1 + x²)⁴/8 | الشكل u′·uⁿ حيث u = x² + 1 و u′ = 2x و n = 3: تابع أصلي هو uⁿ⁺¹/(n + 1)، فللتابع x(x² + 1)³ نأخذ (x² + 1)⁴/8. | The form u′·uⁿ with u = x² + 1, u′ = 2x, n = 3: an antiderivative is uⁿ⁺¹/(n + 1), so of x(x² + 1)³ we take (x² + 1)⁴/8. |

## 96. antiderivative: 1/√(x + 1)

method: `antiderivative.patterns`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.affine_power` | (1 + x)^(−1/2) → 2√(1 + x) | نضع u = x + 1 (u′ = 1): تابع أصلي للتابع (ax + b)ⁿ هو (ax + b)ⁿ⁺¹/(a(n + 1))، فللتابع 1/√(x + 1) نأخذ 2√(x + 1). | With u = x + 1 (u′ = 1): an antiderivative of (ax + b)ⁿ is (ax + b)ⁿ⁺¹/(a(n + 1)), so of 1/√(x + 1) we take 2√(x + 1). |

## 97. integral: 2x + 1 from 0 to 2

method: `integral.fundamental_theorem`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.polynomial` | 1 + 2x → x + x² | تابع أصلي لكثير حدود نجده حدًّا حدًّا مستخدمين xⁿ → xⁿ⁺¹/(n + 1): F(x) = x² + x. | An antiderivative of a polynomial, term by term with xⁿ → xⁿ⁺¹/(n + 1): F(x) = x² + x. |
| 2 | `integral.fundamental` | 2 + 2² − (0 + 0²) → 6 | حسب المبرهنة الأساسية: التكامل من 0 إلى 2 يساوي F(2) − F(0) = 6. | By the fundamental theorem: ∫ from 0 to 2 = F(2) − F(0) = 6. |
| 3 | `integral.result` | 1 + 2x → 6 | التكامل المحدد من 0 إلى 2 يساوي 6. | The definite integral from 0 to 2 equals 6. |

## 98. integral: e^x from 0 to 1

method: `integral.fundamental_theorem`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.table_exp` | e^x → e^x | من جدول التوابع الأصلية: تابع أصلي للتابع e^x هو e^x، فللتابع e^x نأخذ e^x. | From the table: an antiderivative of e^x is e^x, so of e^x we take e^x. |
| 2 | `integral.fundamental` | e¹ − e⁰ → −1 + e | حسب المبرهنة الأساسية: التكامل من 0 إلى 1 يساوي F(1) − F(0) = e − 1. | By the fundamental theorem: ∫ from 0 to 1 = F(1) − F(0) = e − 1. |
| 3 | `integral.result` | e^x → −1 + e | التكامل المحدد من 0 إلى 1 يساوي e − 1. | The definite integral from 0 to 1 equals e − 1. |

## 99. integral: 1/x from 1 to e

method: `integral.fundamental_theorem`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.table_ln` | x⁻¹ → ln(\|x\|) | من جدول التوابع الأصلية: تابع أصلي للتابع 1/x هو ln\|x\|، فللتابع 1/x نأخذ ln(\|x\|). | From the table: an antiderivative of 1/x is ln\|x\|, so of 1/x we take ln(\|x\|). |
| 2 | `integral.fundamental` | ln(\|e\|) − ln(\|1\|) → 1 | حسب المبرهنة الأساسية: التكامل من 1 إلى e يساوي F(e) − F(1) = 1. | By the fundamental theorem: ∫ from 1 to e = F(e) − F(1) = 1. |
| 3 | `integral.result` | x⁻¹ → 1 | التكامل المحدد من 1 إلى e يساوي 1. | The definite integral from 1 to e equals 1. |

## 100. integral: sin x from 0 to π

method: `integral.fundamental_theorem`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
| 1 | `antiderivative.table_sin` | sin(x) → −cos(x) | من جدول التوابع الأصلية: تابع أصلي للتابع sin x هو −cos x، فللتابع sin(x) نأخذ −cos(x). | From the table: an antiderivative of sin x is −cos x, so of sin(x) we take −cos(x). |
| 2 | `integral.fundamental` | −cos(π) + cos(0) → 2 | حسب المبرهنة الأساسية: التكامل من 0 إلى π يساوي F(π) − F(0) = 2. | By the fundamental theorem: ∫ from 0 to π = F(π) − F(0) = 2. |
| 3 | `integral.result` | sin(x) → 2 | التكامل المحدد من 0 إلى π يساوي 2. | The definite integral from 0 to π equals 2. |

## 101. study: x^3 − 3x

method: `graph.study`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
- مجموعة تعريف التابع f هي D = ℝ
- نهاية f(x) عندما x → −∞ هي −∞
- نهاية f(x) عندما x → +∞ هي +∞
- التابع المشتق: f′(x) = 3x² − 3
- ينعدم f′(x) عند x = −1
- ينعدم f′(x) عند x = 1
- التابع f متزايد تمامًا على المجال ]−∞, −1]
- التابع f متناقص تمامًا على المجال [−1, 1]
- التابع f متزايد تمامًا على المجال [1, +∞[
- للتابع f قيمة حدية عظمى محلية هي f(−1) = 2
- للتابع f قيمة حدية صغرى محلية هي f(1) = −2
- يقطع الخط البياني C محور التراتيب في النقطة (0, 0)
- يقطع الخط البياني C محور الفواصل في النقطة (−√3, 0)
- يقطع الخط البياني C محور الفواصل في النقطة (0, 0)
- يقطع الخط البياني C محور الفواصل في النقطة (√3, 0)
- النقطة (0, 0) نقطة انعطاف للخط البياني C.

## 102. study: (x^2 − 1)/(x − 2)

method: `graph.study`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
- مجموعة تعريف التابع f هي D = ]−∞, 2[ ∪ ]2, +∞[
- نهاية f(x) عندما x → −∞ هي −∞
- نهاية f(x) عندما x → 2⁻ هي −∞
- نهاية f(x) عندما x → 2⁺ هي +∞
- نهاية f(x) عندما x → +∞ هي +∞
- المستقيم الذي معادلته x = 2 مقارب شاقولي للخط البياني C.
- المستقيم الذي معادلته y = x + 2 مقارب مائل للخط البياني C في جوار −∞.
- في جوار −∞ يقع الخط البياني C تحت هذا المقارب.
- المستقيم الذي معادلته y = x + 2 مقارب مائل للخط البياني C في جوار +∞.
- في جوار +∞ يقع الخط البياني C فوق هذا المقارب.
- التابع المشتق: f′(x) = −(x² − 1)/(x − 2)² + 2x/(x − 2)
- ينعدم f′(x) عند x = 2 − √3
- ينعدم f′(x) عند x = 2 + √3
- التابع f متزايد تمامًا على المجال ]−∞, 2 − √3]
- التابع f متناقص تمامًا على المجال [2 − √3, 2[
- التابع f متناقص تمامًا على المجال ]2, 2 + √3]
- التابع f متزايد تمامًا على المجال [2 + √3, +∞[
- للتابع f قيمة حدية عظمى محلية هي f(2 − √3) = 4 − 2√3
- للتابع f قيمة حدية صغرى محلية هي f(2 + √3) = 4 + 2√3
- يقطع الخط البياني C محور التراتيب في النقطة (0, 1/2)
- يقطع الخط البياني C محور الفواصل في النقطة (−1, 0)
- يقطع الخط البياني C محور الفواصل في النقطة (1, 0)

## 103. study: x e^(−x)

method: `graph.study`

| # | rule | before → after | شرح | explanation |
|---|---|---|---|---|
- مجموعة تعريف التابع f هي D = ℝ
- نهاية f(x) عندما x → −∞ هي −∞
- نهاية f(x) عندما x → +∞ هي 0
- المستقيم الذي معادلته y = 0 مقارب أفقي للخط البياني C في جوار +∞.
- في جوار +∞ يقع الخط البياني C فوق هذا المقارب.
- التابع المشتق: f′(x) = −xe^(−x) + e^(−x)
- ينعدم f′(x) عند x = 1
- التابع f متزايد تمامًا على المجال ]−∞, 1]
- التابع f متناقص تمامًا على المجال [1, +∞[
- للتابع f قيمة حدية عظمى محلية هي f(1) = 1/e
- يقطع الخط البياني C محور التراتيب في النقطة (0, 0)
- يقطع الخط البياني C محور الفواصل في النقطة (0, 0)
- النقطة (2, 2/e²) نقطة انعطاف للخط البياني C.

