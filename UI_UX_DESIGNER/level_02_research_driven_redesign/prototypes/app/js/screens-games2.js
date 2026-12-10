/* Games, round 2: one shared shell for every game, plus G1, G3 and G8 (EDUCATIONAL_STRATEGY §9, R-PRD-12).
   Shell: games-hub → game-intro {g} → the game (pause sheet, saved state, calm mode) → game-result {g, stars, acc, moves, best}.
     EM.games.pauseBtn()                      the header button that opens the pause sheet
     EM.games.shell(el, g, {p, progress, onPause, onResume, onCalm}) -> { elapsed(), paused, destroy() }
     EM.games.finish(g, {acc, moves, best, recap, from})   → game-result (stars by accuracy and economy, never time)
   G1 · Number-line race (G9): the car stops exactly where you place it. Exact = boost, close = slower, far = stall + why.
   G3 · Fraction ship (G9): lay unit-fraction planks (cut them in halves) so the gangway reaches the ship exactly.
   G8 · Error hunter (G9 and Bac): a worked solution appears line by line; tap the wrong line and pick its correction, or call "no error".
   Every number, plank, target and solution line is in DATA below (pure JSON between the markers).
   ../../checks/math_games.py parses it and checks each claim with sympy. Change DATA, then run the checker. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui;

  /* ===================== DATA (JSON; checked by checks/math_games.py) =====================
     Maths markup: {a/b} fraction · ^{e} power · _{s} subscript · √{x} root · |x| absolute value · $…$ = a maths island in text.
     A chunk that starts with ~ is quoted as wrong (the checker expects it to be false). */
  const DATA = /*JSON-BEGIN*/{
    "tol": { "exact": 0.015, "near": 0.06, "nudge": 0.05 },
    "games": {
      "G1": {
        "name": { "ar": "سباق خط الأعداد", "en": "Number-line race" },
        "maths": { "ar": "لكل عدد حقيقي مكان واحد على خط الأعداد، والكسر والجذر والقيمة المطلقة أعداد مثل غيرها. السيارة تقف عند العدد نفسه، لا عند شكله.", "en": "Every real number has exactly one spot on the line, and fractions, roots and absolute values are numbers like any other. The car stops at the number, not at how it is written." },
        "steps": [
          { "ar": "اقرأ العدد المطلوب، مثل $√{2}$ أو $−{3/4}$.", "en": "Read the target, like $√{2}$ or $−{3/4}$." },
          { "ar": "اسحب السيارة إلى مكانه، أو حرّكها بـ $−$ و$+$، أو اكتب قيمته العشرية.", "en": "Drag the car there, nudge it with $−$ and $+$, or type its decimal value." },
          { "ar": "اضغط «قف هنا». الدقة تعطيك دفعة، والتقريب يبطئك قليلًا.", "en": "Tap Stop here. Exact gives a boost; close slows you a little." }
        ],
        "skills": [{ "ar": "الترتيب والمقارنة", "en": "Ordering and comparing" }, { "ar": "التقريب العشري", "en": "Decimal approximation" }, { "ar": "الجذور والقيمة المطلقة", "en": "Roots and absolute value" }]
      },
      "G2": {
        "name": { "ar": "ميزان المعادلات", "en": "Equation balance" }, "sol": 3,
        "maths": { "ar": "المعادلة ميزان: ما تفعله بكفة تفعله بالأخرى، فتبقى المساواة. هكذا تعزل $x$ في $3x + 2 = 11$.", "en": "An equation is a balance: whatever you do to one pan you do to the other, and equality holds. That is how you isolate $x$ in $3x + 2 = 11$." },
        "steps": [
          { "ar": "خذ وزنًا من إحدى الكفتين، فيميل الميزان.", "en": "Take a weight off one pan and the beam tips." },
          { "ar": "خذ الشيء نفسه من الكفة الأخرى ليعود التوازن.", "en": "Take the same from the other pan to rebalance." },
          { "ar": "اترك $x$ وحده بأقل عدد من الحركات.", "en": "Leave $x$ alone in as few moves as you can." }
        ],
        "skills": [{ "ar": "حل المعادلات الخطية", "en": "Solving linear equations" }, { "ar": "خصائص المساواة", "en": "Properties of equality" }]
      },
      "G3": {
        "name": { "ar": "سفينة الكسور", "en": "Fraction ship" },
        "maths": { "ar": "الكسور المتكافئة تجعل الجمع ممكنًا: ${1/2} = {2/4}$، لذلك ${1/2} + {1/4} = {3/4}$. وقصّ اللوح نصفين لا يغيّر طوله الكلي.", "en": "Equivalent fractions make adding possible: ${1/2} = {2/4}$, so ${1/2} + {1/4} = {3/4}$. Cutting a plank in half never changes its total length." },
        "steps": [
          { "ar": "السفينة راسية على بُعد كسر من الفجوة، مثل ${3/4}$.", "en": "The ship is moored a fraction of the gap away, like ${3/4}$." },
          { "ar": "اضغط الألواح لتضعها، أو قصّ لوحًا نصفين: ${1/4} = {1/8} + {1/8}$.", "en": "Tap planks to lay them, or cut one in half: ${1/4} = {1/8} + {1/8}$." },
          { "ar": "اختبر الممرّ. السفينة تُحمَّل فقط إذا كان طوله مضبوطًا تمامًا.", "en": "Test the gangway. The ship loads only if its length is exact." }
        ],
        "skills": [{ "ar": "الكسور المتكافئة", "en": "Equivalent fractions" }, { "ar": "جمع الكسور", "en": "Adding fractions" }, { "ar": "مقارنة الكسور", "en": "Comparing fractions" }]
      },
      "G4": {
        "name": { "ar": "مطاردة المنحنيات", "en": "Curve chase" },
        "maths": { "ar": "المعاملات تحرّك المنحني: $a$ يمدّه أو يقلبه، و$h$ يزيحه أفقيًا، و$k$ رأسيًا. في التاسع $f(x) = a(x − h)^{2} + k$، وفي البكالوريا تزيح $x^{3} − 3x$ ليمرّ بقيمتيه الحدّيتين.", "en": "Parameters move the curve: $a$ stretches or flips it, $h$ shifts it sideways, $k$ up or down. Grade 9 uses $f(x) = a(x − h)^{2} + k$; the Bac shifts $x^{3} − 3x$ through its extrema." },
        "steps": [
          { "ar": "انظر إلى الحلقات الثلاث على المستوي.", "en": "Look at the three rings on the plane." },
          { "ar": "حرّك $a$ و$h$ و$k$، والمنحني المتقطع يتبعك.", "en": "Move $a$, $h$ and $k$; the dashed curve follows." },
          { "ar": "أطلق الطائرة. كل إطلاق حركة، والهدف الحلقات الثلاث.", "en": "Launch. Each launch is a move; all three rings is the goal." }
        ],
        "skills": [{ "ar": "تحويلات الدوال", "en": "Function transformations" }, { "ar": "الدوال التربيعية والتكعيبية", "en": "Quadratic and cubic functions" }]
      },
      "G8": {
        "name": { "ar": "صيّاد الأخطاء", "en": "Error hunter" },
        "maths": { "ar": "كل سطر في الحل يجب أن ينتج عمّا قبله. اقرأ السطر مقابل سابقه، وجد السطر الذي يكسر قاعدة. وأحيانًا لا خطأ أبدًا.", "en": "Every line of a solution must follow from the one before. Read each line against the previous one and find the one that breaks a rule. Sometimes there is no error at all." },
        "steps": [
          { "ar": "الحل يظهر سطرًا سطرًا.", "en": "The solution appears line by line." },
          { "ar": "اضغط السطر الخطأ، أو «لا خطأ هنا» إن كان الحل سليمًا.", "en": "Tap the wrong line, or No error here if the solution is sound." },
          { "ar": "اختر التصحيح، وشاهد أين كان سيصل الحل.", "en": "Pick the correction and see where the solution really goes." }
        ],
        "skills": {
          "g9": [{ "ar": "الكسور", "en": "Fractions" }, { "ar": "المعادلات", "en": "Equations" }, { "ar": "القوى والمتطابقات", "en": "Powers and identities" }],
          "bac": [{ "ar": "الاشتقاق", "en": "Derivatives" }, { "ar": "اللوغاريتم", "en": "Logarithms" }, { "ar": "النهايات", "en": "Limits" }]
        }
      }
    },
    "g1": {
      "rounds": [
        { "v": "{1/2}", "x": 0.5, "lo": 0, "hi": 2, "major": 1, "minor": 0.25, "start": 1.5, "tut": true,
          "why": { "ar": "${1/2} = 0.5$: في منتصف المسافة بين $0$ و$1$.", "en": "${1/2} = 0.5$: halfway between $0$ and $1$." },
          "traps": [{ "at": 2, "why": { "ar": "وضعتها عند $2$، وهو المقام. ${1/2}$ نصف واحد، أي $0 < {1/2} < 1$.", "en": "You put it at $2$, the denominator. ${1/2}$ is half of one: $0 < {1/2} < 1$." } }] },
        { "v": "−{3/4}", "x": -0.75, "lo": -2, "hi": 1, "major": 1, "minor": 0.25, "start": 0.5,
          "why": { "ar": "$−{3/4} = −0.75$: ثلاثة أرباع الطريق من $0$ نحو $−1$.", "en": "$−{3/4} = −0.75$: three quarters of the way from $0$ towards $−1$." },
          "traps": [{ "at": 0.75, "why": { "ar": "وضعتها عند $0.75 = {3/4}$ الموجب. الإشارة السالبة تعكسه إلى يسار الصفر: $−{3/4} = −0.75$.", "en": "You put it at $0.75 = {3/4}$, the positive one. The minus sign mirrors it to the left of zero: $−{3/4} = −0.75$." } }] },
        { "v": "√{2}", "x": 1.4142135623730951, "lo": 0, "hi": 3, "major": 1, "minor": 0.1, "start": 2.6, "between": [1.4, 1.5],
          "why": { "ar": "$√{2} ≈ 1.41$، لأن $1.4^{2} = 1.96 < 2 < 2.25 = 1.5^{2}$: إذن بين $1.4$ و$1.5$.", "en": "$√{2} ≈ 1.41$, because $1.4^{2} = 1.96 < 2 < 2.25 = 1.5^{2}$: so it sits between $1.4$ and $1.5$." },
          "traps": [
            { "at": 2, "why": { "ar": "وضعتها عند $2$، وهو ما تحت الجذر. $√{2}$ هو العدد الذي مربّعه $2$، و$2^{2} = 4$ أكبر بكثير.", "en": "You put it at $2$, the number under the root. $√{2}$ is the number whose square is $2$, and $2^{2} = 4$ is far too big." } },
            { "at": 1, "why": { "ar": "وضعتها عند $1$، لكن $1^{2} = 1 < 2$: الجذر أكبر من $1$. وبما أن $1.4^{2} = 1.96$ فهو قرب $1.41$.", "en": "You put it at $1$, but $1^{2} = 1 < 2$: the root is bigger than $1$. Since $1.4^{2} = 1.96$, it is near $1.41$." } }
          ] },
        { "v": "|−1.5|", "x": 1.5, "lo": -2, "hi": 2, "major": 1, "minor": 0.5, "start": 0,
          "why": { "ar": "القيمة المطلقة بُعدٌ عن الصفر، والبُعد لا يكون سالبًا: $|−1.5| = 1.5$.", "en": "Absolute value is distance from zero, and distance is never negative: $|−1.5| = 1.5$." },
          "traps": [{ "at": -1.5, "why": { "ar": "وضعتها عند $−1.5$ نفسه. $|−1.5|$ هو بُعد $−1.5$ عن الصفر: $|−1.5| = 1.5$، على الجهة الموجبة.", "en": "You put it at $−1.5$ itself. $|−1.5|$ is how far $−1.5$ is from zero: $|−1.5| = 1.5$, on the positive side." } }] },
        { "v": "{5/3}", "x": 1.6666666666666667, "lo": 0, "hi": 3, "major": 1, "minor": 0.5, "start": 0.4, "between": [1.5, 2],
          "why": { "ar": "${5/3} = 1 + {2/3} ≈ 1.67$: بعد $1$ بثلثي الطريق إلى $2$.", "en": "${5/3} = 1 + {2/3} ≈ 1.67$: two thirds of the way from $1$ to $2$." },
          "traps": [{ "at": 0.6, "why": { "ar": "وضعتها عند $0.6 = {3/5}$: انقلب الكسر. في ${5/3}$ البسط أكبر من المقام، فهو أكبر من $1$: ${5/3} = 1 + {2/3} ≈ 1.67$.", "en": "You put it at $0.6 = {3/5}$: the fraction flipped. In ${5/3}$ the top is bigger than the bottom, so it is more than $1$: ${5/3} = 1 + {2/3} ≈ 1.67$." } }] },
        { "v": "−√{3}", "x": -1.7320508075688772, "lo": -3, "hi": 0, "major": 1, "minor": 0.1, "start": -0.4, "between": [-1.8, -1.7],
          "why": { "ar": "$√{3} ≈ 1.73$ لأن $1.7^{2} = 2.89 < 3 < 3.24 = 1.8^{2}$، إذن $−√{3} ≈ −1.73$: بين $−1.8$ و$−1.7$.", "en": "$√{3} ≈ 1.73$ since $1.7^{2} = 2.89 < 3 < 3.24 = 1.8^{2}$, so $−√{3} ≈ −1.73$: between $−1.8$ and $−1.7$." },
          "traps": [{ "at": -3, "why": { "ar": "وضعتها عند $−3$: ضاع الجذر. $(−√{3})^{2} = 3$، لكن $−√{3}$ نفسه قرب $−1.73$.", "en": "You put it at $−3$: the root got lost. $(−√{3})^{2} = 3$, but $−√{3}$ itself is near $−1.73$." } }] }
      ]
    },
    "g3": {
      "maxDen": 12,
      "levels": [
        { "target": [3, 4], "tray": [2, 4], "best": 2, "tut": true, "eq": "{1/2} + {1/4} = {3/4}",
          "after": { "ar": "${1/2} = {2/4}$، إذن ${1/2} + {1/4} = {2/4} + {1/4} = {3/4}$.", "en": "${1/2} = {2/4}$, so ${1/2} + {1/4} = {2/4} + {1/4} = {3/4}$." } },
        { "target": [5, 8], "tray": [2, 4], "best": 3, "eq": "{1/2} + {1/8} = {5/8}",
          "after": { "ar": "قصّ الربع لم يغيّر طوله: ${1/8} + {1/8} = {2/8} = {1/4}$. ثم ${1/2} + {1/8} = {4/8} + {1/8} = {5/8}$.", "en": "Cutting the quarter kept its length: ${1/8} + {1/8} = {2/8} = {1/4}$. Then ${1/2} + {1/8} = {4/8} + {1/8} = {5/8}$." } },
        { "target": [5, 6], "tray": [2, 3, 4], "best": 2, "eq": "{1/2} + {1/3} = {5/6}",
          "after": { "ar": "${1/2} + {1/3} = {3/6} + {2/6} = {5/6}$. أما لوح الربع فلا يكفي: ${1/2} + {1/4} = {3/4} < {5/6}$.", "en": "${1/2} + {1/3} = {3/6} + {2/6} = {5/6}$. The quarter plank falls short: ${1/2} + {1/4} = {3/4} < {5/6}$." } },
        { "target": [1, 2], "tray": [3, 3], "best": 3, "eq": "{1/3} + {1/6} = {1/2}",
          "after": { "ar": "${1/3} + {1/6} = {2/6} + {1/6} = {3/6} = {1/2}$. واللوحان معًا أطول من اللازم: ${1/3} + {1/3} = {2/3} > {1/2}$.", "en": "${1/3} + {1/6} = {2/6} + {1/6} = {3/6} = {1/2}$. Both thirds together are too long: ${1/3} + {1/3} = {2/3} > {1/2}$." } },
        { "target": [7, 8], "tray": [2, 4, 4], "best": 4, "eq": "{1/2} + {1/4} + {1/8} = {7/8}",
          "after": { "ar": "${1/2} + {1/4} + {1/8} = {4/8} + {2/8} + {1/8} = {7/8}$. والربعان معًا يتجاوزان: ${1/2} + {1/4} + {1/4} = 1 > {7/8}$.", "en": "${1/2} + {1/4} + {1/8} = {4/8} + {2/8} + {1/8} = {7/8}$. Both quarters overshoot: ${1/2} + {1/4} + {1/4} = 1 > {7/8}$." } }
      ]
    },
    "g8": {
      "g9": [
        { "id": "frac", "tut": true,
          "q": { "ar": "احسب: ${6/8} + {1/4}$", "en": "Work out: ${6/8} + {1/4}$" },
          "lines": [{ "k": "e", "d": "{6/8} + {1/4}" }, { "k": "e", "d": "= {3/8} + {1/4}" }, { "k": "e", "d": "= {3/8} + {2/8}" }, { "k": "e", "d": "= {5/8}" }],
          "bad": 1,
          "opts": [
            { "d": "= {6/4} + {1/4}", "why": { "ar": "هنا قُسم المقام وحده: ${6/4} ≠ {6/8}$. الاختزال يقسم البسط والمقام معًا.", "en": "Here only the bottom was divided: ${6/4} ≠ {6/8}$. Reducing divides top and bottom together." } },
            { "d": "= {3/4} + {1/4}", "ok": true },
            { "d": "= {7/12}", "why": { "ar": "هذا جمع البسطين والمقامين: ${6/8} + {1/4} ≠ {7/12}$. وحّد المقامات أولًا.", "en": "That adds tops and bottoms: ${6/8} + {1/4} ≠ {7/12}$. Use a common denominator first." } }
          ],
          "after": [{ "k": "e", "d": "= {4/4}" }, { "k": "e", "d": "= 1" }],
          "why": { "ar": "السطر 2 قسم البسط وحده على $2$. الاختزال يقسم الاثنين: ${6/8} = {3/4}$، أما ${3/8} = {1/2} × {6/8}$ فنصف القيمة.", "en": "Line 2 divided only the top by $2$. Reducing divides both: ${6/8} = {3/4}$, while ${3/8} = {1/2} × {6/8}$ is half the value." } },
        { "id": "sign", "sol": 12,
          "q": { "ar": "حل المعادلة: $3x − 7 = 2x + 5$", "en": "Solve: $3x − 7 = 2x + 5$" },
          "lines": [{ "k": "q", "d": "3x − 7 = 2x + 5" }, { "k": "q", "d": "3x − 2x = 5 − 7" }, { "k": "q", "d": "x = −2" }],
          "bad": 1,
          "opts": [
            { "d": "3x + 2x = 5 + 7", "why": { "ar": "انتقل $2x$ دون أن تتغيّر إشارته، فصار $5x$ بدل $x$.", "en": "$2x$ moved without changing sign, so you get $5x$ instead of $x$." } },
            { "d": "3x − 2x = −5 − 7", "why": { "ar": "تغيّرت إشارة $5$ أيضًا مع أنه لم ينتقل. فقط ما ينتقل تتغيّر إشارته.", "en": "The $5$ changed sign too, though it never moved. Only what moves changes sign." } },
            { "d": "3x − 2x = 5 + 7", "ok": true }
          ],
          "after": [{ "k": "q", "d": "x = 12" }],
          "why": { "ar": "نقل $−7$ إلى الطرف الآخر يعني إضافة $7$ إلى الطرفين، فيصير $+7$. تحقق: $3(12) − 7 = 29 = 2(12) + 5$.", "en": "Moving $−7$ across means adding $7$ to both sides: it becomes $+7$. Check: $3(12) − 7 = 29 = 2(12) + 5$." } },
        { "id": "trap-pow",
          "q": { "ar": "بسّط: $2^{3} × 2^{4} ÷ 2^{5}$", "en": "Simplify: $2^{3} × 2^{4} ÷ 2^{5}$" },
          "lines": [{ "k": "e", "d": "2^{3} × 2^{4} ÷ 2^{5}" }, { "k": "e", "d": "= 2^{7} ÷ 2^{5}" }, { "k": "e", "d": "= 2^{2}" }, { "k": "e", "d": "= 4" }],
          "bad": -1,
          "why": { "ar": "كل الأسطر صحيحة: الضرب يجمع الأسس $3 + 4 = 7$، والقسمة تطرحها $7 − 5 = 2$، و$2^{2} = 4$.", "en": "Every line holds: multiplying adds exponents, $3 + 4 = 7$; dividing subtracts them, $7 − 5 = 2$; and $2^{2} = 4$." } },
        { "id": "square", "sol": 1,
          "q": { "ar": "حل المعادلة: $(x + 3)^{2} = x^{2} + 15$", "en": "Solve: $(x + 3)^{2} = x^{2} + 15$" },
          "lines": [{ "k": "q", "d": "(x + 3)^{2} = x^{2} + 15" }, { "k": "q", "d": "x^{2} + 9 = x^{2} + 15" }, { "k": "q", "d": "9 = 15" }, { "k": "n", "d": { "ar": "إذن لا حل", "en": "So there is no solution" } }],
          "bad": 1,
          "opts": [
            { "d": "x^{2} + 6x + 9 = x^{2} + 15", "ok": true },
            { "d": "x^{2} + 3x + 9 = x^{2} + 15", "why": { "ar": "الحد الأوسط هو $2 × 3 × x = 6x$، لا $3x$.", "en": "The middle term is $2 × 3 × x = 6x$, not $3x$." } },
            { "d": "2x + 6 = x^{2} + 15", "why": { "ar": "التربيع ضرب العدد في نفسه: $(x + 3)^{2} = (x + 3)(x + 3)$، لا $2(x + 3)$.", "en": "Squaring multiplies by itself: $(x + 3)^{2} = (x + 3)(x + 3)$, not $2(x + 3)$." } }
          ],
          "after": [{ "k": "q", "d": "6x + 9 = 15" }, { "k": "q", "d": "6x = 6" }, { "k": "q", "d": "x = 1" }],
          "why": { "ar": "$(x + 3)^{2} = x^{2} + 6x + 9$: السطر 2 أسقط الحد الأوسط $6x$. تحقق: $(1 + 3)^{2} = 16 = 1^{2} + 15$.", "en": "$(x + 3)^{2} = x^{2} + 6x + 9$: line 2 dropped the middle term $6x$. Check: $(1 + 3)^{2} = 16 = 1^{2} + 15$." } },
        { "id": "power",
          "q": { "ar": "بسّط: $(2x^{2})^{3}$", "en": "Simplify: $(2x^{2})^{3}$" },
          "lines": [{ "k": "e", "d": "(2x^{2})^{3}" }, { "k": "e", "d": "= 2^{3} · (x^{2})^{3}" }, { "k": "e", "d": "= 8x^{5}" }],
          "bad": 2,
          "opts": [
            { "d": "= 6x^{6}", "why": { "ar": "$2^{3}$ تعني $2 × 2 × 2 = 8$، لا $2 × 3 = 6$.", "en": "$2^{3}$ means $2 × 2 × 2 = 8$, not $2 × 3 = 6$." } },
            { "d": "= 8x^{6}", "ok": true },
            { "d": "= 8x^{8}", "why": { "ar": "قوة القوة تضرب الأسس: $2 × 3 = 6$، لا $2^{3} = 8$.", "en": "A power of a power multiplies exponents: $2 × 3 = 6$, not $2^{3} = 8$." } }
          ],
          "after": [],
          "why": { "ar": "$(x^{2})^{3} = x^{2} · x^{2} · x^{2} = x^{6}$: قوة القوة تضرب الأسس ولا تجمعها.", "en": "$(x^{2})^{3} = x^{2} · x^{2} · x^{2} = x^{6}$: a power of a power multiplies exponents, it doesn't add them." } }
      ],
      "bac": [
        { "id": "chain", "tut": true,
          "q": { "ar": "$f(x) = (2x + 1)^{3}$. احسب $f′(0)$.", "en": "$f(x) = (2x + 1)^{3}$. Find $f′(0)$." },
          "lines": [{ "k": "d", "d": "f(x) = (2x + 1)^{3}" }, { "k": "p", "d": "f′(x) = 3(2x + 1)^{2}" }, { "k": "c", "d": "f′(0) = 3(1)^{2} = 3", "py": "D.subs(x, 0) == 3" }],
          "bad": 1,
          "opts": [
            { "d": "f′(x) = 2(2x + 1)^{3}", "why": { "ar": "ضربت في مشتق ما في الداخل، لكن الأس لم ينزل: $(u^{3})′ = 3u^{2} · u′$.", "en": "You multiplied by the inside's derivative, but the power didn't come down: $(u^{3})′ = 3u^{2} · u′$." } },
            { "d": "f′(x) = 6(2x + 1)^{2}", "ok": true },
            { "d": "f′(x) = 3(2x + 1)^{2} + 2", "why": { "ar": "مشتق ما في الداخل يُضرب ولا يُجمع.", "en": "The inside's derivative multiplies; it isn't added." } }
          ],
          "after": [{ "k": "c", "d": "f′(0) = 6(1)^{2} = 6", "py": "D.subs(x, 0) == 6" }],
          "why": { "ar": "$(u^{n})′ = n · u′ · u^{n − 1}$، وهنا $u = 2x + 1$ و$u′ = 2$: السطر 2 نسي الضرب في $2$.", "en": "$(u^{n})′ = n · u′ · u^{n − 1}$, here with $u = 2x + 1$ and $u′ = 2$: line 2 forgot to multiply by $2$." } },
        { "id": "lnsum",
          "q": { "ar": "احسب: $ln(e^{2} + e^{3})$", "en": "Work out: $ln(e^{2} + e^{3})$" },
          "lines": [{ "k": "e", "d": "ln(e^{2} + e^{3})" }, { "k": "e", "d": "= ln(e^{2}) + ln(e^{3})" }, { "k": "e", "d": "= 2 + 3" }, { "k": "e", "d": "= 5" }],
          "bad": 1,
          "opts": [
            { "d": "= ln(e^{5})", "why": { "ar": "$e^{5} = e^{2} × e^{3}$، وهذا جداء لا مجموع.", "en": "$e^{5} = e^{2} × e^{3}$: that's a product, not a sum." } },
            { "d": "= ln(e^{2}) × ln(e^{3})", "why": { "ar": "لا قاعدة تحوّل لوغاريتم المجموع إلى جداء. حلّل أولًا: $e^{2} + e^{3} = e^{2}(1 + e)$.", "en": "No rule turns the log of a sum into a product. Factor first: $e^{2} + e^{3} = e^{2}(1 + e)$." } },
            { "d": "= ln(e^{2}(1 + e))", "ok": true }
          ],
          "after": [{ "k": "e", "d": "= ln(e^{2}) + ln(1 + e)" }, { "k": "e", "d": "= 2 + ln(1 + e)" }, { "k": "a", "d": "≈ 3.31" }],
          "why": { "ar": "$ln(ab) = ln a + ln b$ للجداء فقط، ولا قاعدة لـ $ln(a + b)$: السطر 2 عامل المجموع كأنه جداء.", "en": "$ln(ab) = ln a + ln b$ holds for products only; there is no rule for $ln(a + b)$: line 2 treated a sum like a product." } },
        { "id": "trap-ln",
          "q": { "ar": "$f(x) = x − ln x$ على $]0 , +∞[$. جد قيمته الحدية.", "en": "$f(x) = x − ln x$ on $]0 , +∞[$. Find its extremum." },
          "lines": [{ "k": "d", "d": "f(x) = x − ln x" }, { "k": "p", "d": "f′(x) = 1 − {1/x}" }, { "k": "p", "d": "f′(x) = {x − 1/x}" },
            { "k": "c", "d": "f′(x) = 0 ⇔ x = 1", "py": "solveset(D, x, Interval.open(0, oo)) == FiniteSet(1)" },
            { "k": "c", "d": { "ar": "$f(1) = 1$ قيمة صغرى", "en": "$f(1) = 1$ is the minimum" }, "py": "F.subs(x, 1) == 1 and solveset(D < 0, x, Interval.open(0, oo)) == Interval.open(0, 1) and solveset(D > 0, x, Interval.open(0, oo)) == Interval.open(1, oo)" }],
          "bad": -1,
          "why": { "ar": "كل الأسطر صحيحة: $(ln x)′ = {1/x}$، و$f′$ سالب قبل $1$ وموجب بعده، فالقيمة عند $1$ صغرى.", "en": "Every line holds: $(ln x)′ = {1/x}$, and $f′$ is negative before $1$ and positive after, so the value at $1$ is the minimum." } },
        { "id": "lnchain",
          "q": { "ar": "$f(x) = ln(x^{2} + 1)$. ادرس إشارة $f′$.", "en": "$f(x) = ln(x^{2} + 1)$. Study the sign of $f′$." },
          "lines": [{ "k": "d", "d": "f(x) = ln(x^{2} + 1)" }, { "k": "p", "d": "f′(x) = {1/x^{2} + 1}" },
            { "k": "c", "d": "f′(x) > 0 , x ∈ ℝ", "py": "solveset(D <= 0, x, S.Reals) == S.EmptySet" },
            { "k": "c", "d": { "ar": "إذن $f$ متزايد تمامًا على $ℝ$", "en": "So $f$ is strictly increasing on $ℝ$" }, "py": "solveset(D <= 0, x, S.Reals) == S.EmptySet" }],
          "bad": 1,
          "opts": [
            { "d": "f′(x) = {2x/x^{2} + 1}", "ok": true },
            { "d": "f′(x) = {1/2x}", "why": { "ar": "هذا مقلوب مشتق ما في الداخل فقط. القاعدة: $(ln u)′ = {u′/u}$.", "en": "That's just one over the inside's derivative. The rule: $(ln u)′ = {u′/u}$." } },
            { "d": "f′(x) = 2x · ln(x^{2} + 1)", "why": { "ar": "اشتقاق $ln$ لا يُبقي $ln$: $(ln u)′ = {u′/u}$.", "en": "Differentiating $ln$ doesn't keep the $ln$: $(ln u)′ = {u′/u}$." } }
          ],
          "after": [
            { "k": "c", "d": { "ar": "إشارة $f′(x)$ هي إشارة $x$، لأن $x^{2} + 1 > 0$", "en": "$f′(x)$ has the sign of $x$, since $x^{2} + 1 > 0$" }, "py": "solveset(D > 0, x, S.Reals) == Interval.open(0, oo) and solveset(D < 0, x, S.Reals) == Interval.open(-oo, 0)" },
            { "k": "c", "d": { "ar": "$f$ متناقص على $]−∞ , 0]$ ومتزايد على $[0 , +∞[$", "en": "$f$ decreases on $]−∞ , 0]$ and increases on $[0 , +∞[$" }, "py": "is_decreasing(F, Interval(-oo, 0)) and is_increasing(F, Interval(0, oo))" },
            { "k": "c", "d": { "ar": "$f(0) = 0$ قيمة صغرى", "en": "$f(0) = 0$ is the minimum" }, "py": "F.subs(x, 0) == 0" }
          ],
          "why": { "ar": "$(ln u)′ = {u′/u}$، وهنا $u = x^{2} + 1$ و$u′ = 2x$. السطر 2 نسي $u′$، فبدا التابع متزايدًا دائمًا.", "en": "$(ln u)′ = {u′/u}$, here with $u = x^{2} + 1$ and $u′ = 2x$. Line 2 dropped $u′$, so the function looked always increasing." } },
        { "id": "limit",
          "q": { "ar": "احسب: $lim_{x→−∞} (x^{3} − 2x)$", "en": "Find: $lim_{x→−∞} (x^{3} − 2x)$" },
          "lines": [{ "k": "l", "d": "lim_{x→−∞} (x^{3} − 2x)" }, { "k": "l", "d": "= lim_{x→−∞} x^{3}(1 − {2/x^{2}})" }, { "k": "v", "d": "lim_{x→−∞} (1 − {2/x^{2}}) = 1" }, { "k": "v", "d": "lim_{x→−∞} x^{3} = +∞" },
            { "k": "c", "d": "lim_{x→−∞} (x^{3} − 2x) = +∞", "py": "V[0] * V[1] == oo" }],
          "bad": 3,
          "opts": [
            { "d": "lim_{x→−∞} x^{3} = 0", "why": { "ar": "$x^{3}$ لا يقترب من الصفر: $(−10)^{3} = −1000$ و$(−100)^{3} = −1000000$.", "en": "$x^{3}$ doesn't shrink to zero: $(−10)^{3} = −1000$ and $(−100)^{3} = −1000000$." } },
            { "d": "lim_{x→−∞} x^{3} = 1", "why": { "ar": "العامل الآخر هو الذي نهايته $1$، لا $x^{3}$.", "en": "It's the other factor whose limit is $1$, not $x^{3}$." } },
            { "d": "lim_{x→−∞} x^{3} = −∞", "ok": true }
          ],
          "after": [{ "k": "v", "d": "lim_{x→−∞} (x^{3} − 2x) = −∞" }],
          "why": { "ar": "الأس الفردي يحفظ الإشارة: $x < 0 ⇒ x^{3} < 0$. لذلك $lim_{x→−∞} x^{3} = −∞$، والنهاية $−∞ × 1 = −∞$.", "en": "An odd power keeps the sign: $x < 0 ⇒ x^{3} < 0$. So $lim_{x→−∞} x^{3} = −∞$, and the limit is $−∞ × 1 = −∞$." } }
      ]
    }
  }/*JSON-END*/;

  /* ---------- maths markup → HTML (D-007: maths is always an LTR island) ---------- */
  const UP = new Set(['ln', 'lim', 'log', 'e', 'f']);
  const slash = (g) => { let d = 0; for (let k = 0; k < g.length; k++) { const c = g[k]; if (c === '{') d++; else if (c === '}') d--; else if (c === '/' && !d) return k; } return -1; };
  function fm(src) {
    let out = '', i = 0;
    const grp = () => { let d = 0; const st = i + 1; for (; i < src.length; i++) { if (src[i] === '{') d++; else if (src[i] === '}' && --d === 0) { i++; return src.slice(st, i - 1); } } return src.slice(st); };
    while (i < src.length) {
      const c = src[i];
      if ((c === '^' || c === '_') && src[i + 1] === '{') { i++; const tag = c === '^' ? 'sup' : 'sub'; out += `<${tag}>${fm(grp())}</${tag}>`; }
      else if (c === '√' && src[i + 1] === '{') { i++; out += M.sqrt(fm(grp())); }
      else if (c === '{') { const g = grp(), k = slash(g); out += k < 0 ? fm(g) : M.frac(fm(g.slice(0, k).trim()), fm(g.slice(k + 1).trim())); }
      else if (/[A-Za-z]/.test(c)) { let j = i; while (j < src.length && /[A-Za-z]/.test(src[j])) j++; const w = src.slice(i, j); out += UP.has(w) ? w : w.split('').map((ch) => `<i>${ch}</i>`).join(''); i = j; }
      else { out += c === '<' ? '&lt;' : c === '>' ? '&gt;' : c === '&' ? '&amp;' : c; i++; }
    }
    return out;
  }
  const tx = (s) => s.split('$').map((seg, i) => (i % 2 ? M.m(fm(seg.replace(/^~/, ''))) : seg)).join('');
  const L = (o) => tx(t(o.ar, o.en));
  const mx = (d) => (typeof d === 'string' ? M.m(fm(d)) : L(d));

  /* ---------- helpers ---------- */
  const minus = (s) => String(s).replace(/-/g, '−');
  const fmtN = (v, d = 2) => minus((Math.abs(v) < 0.005 ? 0 : v).toFixed(d));
  const gcd = (a, b) => (b ? gcd(b, a % b) : Math.abs(a)); const lcm = (a, b) => (a / gcd(a, b)) * b;
  const F = (n, d) => M.frac(n, d), Fm = (n, d) => M.m(M.frac(n, d));
  const exactDec = (x) => Math.abs(x * 100 - Math.round(x * 100)) < 1e-9;
  const SHOT = /[?&]shot/.test(location.search);
  const store = (() => { let s = {}; try { if (!SHOT) s = JSON.parse(localStorage.getItem('em-d02-games') || '{}'); } catch (e) { s = {}; }
    const put = () => { try { localStorage.setItem('em-d02-games', JSON.stringify(s)); } catch (e) { /* storage off: progress lives for this session only */ } };
    return { get: (k) => s[k], set(k, v) { s[k] = v; put(); }, del(k) { delete s[k]; put(); } }; })();
  const PAUSE_IC = '<svg class="ic" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" aria-hidden="true"><path d="M9 5.5v13M15 5.5v13"/></svg>';
  const CUT_IC = '<svg class="ic" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><circle cx="6" cy="6.5" r="2.6"/><circle cx="6" cy="17.5" r="2.6"/><path d="M8.2 8.1L20 18M8.2 15.9L20 6"/></svg>';
  const ORDER = ['G1', 'G2', 'G3', 'G4', 'G8'];
  const g8best = (st) => DATA.g8[st].reduce((a, s) => a + (s.bad < 0 ? 1 : 2), 0);
  const META = {
    G1: { screen: 'game-g1', stages: ['g9'], best: () => DATA.g1.rounds.length },
    G2: { screen: 'game-balance', stages: ['g9'], best: () => 3 },
    G3: { screen: 'game-g3', stages: ['g9'], best: () => DATA.g3.levels.reduce((a, l) => a + l.best, 0) },
    G4: { screen: 'game-chase', stages: ['bac'], best: () => 1 },
    G8: { screen: 'game-g8', stages: ['g9', 'bac'], best: () => g8best(EM.state.stage === 'bac' ? 'bac' : 'g9') },
  };
  const skillsOf = (g) => { const s = DATA.games[g].skills; return Array.isArray(s) ? s : s[EM.state.stage === 'bac' ? 'bac' : 'g9']; };
  const skey = (g) => (g === 'G8' ? 'G8-' + (EM.state.stage === 'bac' ? 'bac' : 'g9') : g);
  const stageName = (g) => { const s = META[g].stages; return s.length > 1 ? t('التاسع والبكالوريا', 'Grade 9 and Bac') : s[0] === 'bac' ? t('البكالوريا', 'Bac') : t('الصف التاسع', 'Grade 9'); };

  /* stars: accuracy first, economy second, time never. 0–3. */
  const starsFor = (acc, moves, best) => { const a = acc >= 90 ? 3 : acc >= 70 ? 2 : acc >= 40 ? 1 : 0; const over = moves > Math.ceil(best * 1.5); return { s: over ? Math.max(0, a - 1) : a, a, over }; };
  const starPath = () => { if (EM.state.dir !== 'B') return 'M12 2.5l2.9 6 6.6.9-4.8 4.6 1.2 6.5L12 17.4l-5.9 3.1 1.2-6.5-4.8-4.6 6.6-.9z';
    return 'M' + Array.from({ length: 16 }, (_, k) => { const a = ((-90 + k * 22.5) * Math.PI) / 180, r = k % 2 ? 5 : 10.8; return `${(12 + r * Math.cos(a)).toFixed(2)} ${(12 + r * Math.sin(a)).toFixed(2)}`; }).join('L') + 'Z'; };
  const starIc = (on, cls = 'gr-star') => `<svg class="${cls}${on ? ' on' : ''}" viewBox="0 0 24 24" aria-hidden="true"><path class="${on ? 's-on' : 's-off'}" d="${starPath()}"/></svg>`;

  /* ---------- illustrations (one per game; colours from the direction's variables) ---------- */
  const MINI_CAR = '<path class="ic-car" d="M-27 87V76c0-4 3-7 8-8l8-10c1.5-2 3.5-3 6-3h12c2.5 0 4.5 1 6 3l7 10c5 1 8 4 8 8v11z"/><path class="ic-win" d="M-9 67l5-8h7v8zM7 67v-8h6l5 8z"/><circle class="ic-wh" cx="-15" cy="88" r="6"/><circle class="ic-wh" cx="15" cy="88" r="6"/><path class="ic-car" d="M-5 95h10l-5 9z"/>';
  const ILL = {
    G1: () => `<svg class="g-ill" viewBox="0 0 300 120" aria-hidden="true"><path d="M12 96H288" class="i-ax"/>${[-1, 0, 1, 2].map((v) => { const x = 80 + v * 70; return `<path d="M${x} 88V104" class="i-ax"/><text x="${x}" y="118" class="i-tx">${minus(v)}</text>`; }).join('')}
      ${[0.5, 1.5].map((v) => `<path d="M${80 + v * 70} 92V100" class="i-tk"/>`).join('')}<path d="M179 96V16" class="i-pole"/><path d="M179 16h22l-6 7 6 7h-22z" class="i-okf"/><text x="208" y="28" class="i-tx i-l">√2 ≈ 1.41</text>
      <g transform="translate(179 12.8) scale(.8)">${MINI_CAR}</g></svg>`,
    G2: () => `<svg class="g-ill" viewBox="0 0 300 120" aria-hidden="true"><path d="M150 30V108M128 110h44" class="i-ln"/><path d="M46 28H254" class="i-bm"/><circle cx="150" cy="28" r="7" class="i-ink"/>
      <path d="M78 28V62M222 28V62" class="i-ln2"/><path d="M34 64h88q-8 14-44 14t-44-14z" class="i-pan"/><path d="M178 64h88q-8 14-44 14t-44-14z" class="i-pan"/>
      ${[44, 66, 88].map((x) => `<rect x="${x}" y="42" width="20" height="20" rx="3" class="i-pri"/><text x="${x + 10}" y="57" class="i-x">x</text>`).join('')}<circle cx="114" cy="54" r="7" class="i-coin"/>
      ${[0, 1, 2, 3, 4].map((k) => `<circle cx="${194 + k * 14}" cy="56" r="7" class="i-coin"/>`).join('')}${[0, 1, 2, 3].map((k) => `<circle cx="${201 + k * 14}" cy="43" r="7" class="i-coin"/>`).join('')}</svg>`,
    G3: () => `<svg class="g-ill" viewBox="0 0 300 120" aria-hidden="true"><rect x="0" y="78" width="300" height="42" class="g3-water"/><path d="M0 70H18V120H0z" class="g3-land"/>
      <rect x="18" y="60" width="108" height="10" class="g3-pk"/><rect x="126" y="60" width="54" height="10" class="g3-pk alt"/><text x="72" y="54" class="g3-pl">1/2</text><text x="153" y="54" class="g3-pl">1/4</text>
      <g transform="translate(180 0)"><path d="M0 70H96L84 100H8Z" class="g3-hull"/><path d="M22 70V52H58V70" class="g3-cab"/><path d="M72 70V20" class="g3-mast"/><path d="M72 20l16 6-16 6z" class="g3-flg"/></g>
      <path d="M18 12H180M18 7V17M180 7V17" class="g3-dim t"/><rect x="84" y="3" width="30" height="16" class="g3-dbg"/><text x="99" y="15.5" class="g3-dl t">3/4</text></svg>`,
    G4: () => `<svg class="g-ill" viewBox="0 0 300 120" aria-hidden="true"><g class="i-grid">${[40, 80, 120, 160, 200, 240].map((x) => `<path d="M${x} 6V114"/>`).join('')}${[30, 60, 90].map((y) => `<path d="M10 ${y}H290"/>`).join('')}</g>
      <path d="M150 6V114M10 60H290" class="i-ax2"/><path d="M62 10Q150 190 238 10" class="i-curve"/>${[[84, 42], [150, 98], [216, 42]].map(([x, y]) => `<ellipse cx="${x}" cy="${y}" rx="7" ry="13" class="i-ring"/>`).join('')}</svg>`,
    G8: () => `<svg class="g-ill" viewBox="0 0 300 120" aria-hidden="true"><rect x="40" y="8" width="220" height="104" rx="10" class="i-card"/>
      ${[[24, 0], [56, 1], [88, 0]].map(([y, bad]) => `<circle cx="62" cy="${y}" r="9" class="${bad ? 'i-badn' : 'i-n'}"/><rect x="80" y="${y - 5}" width="${bad ? 120 : 150}" height="10" rx="5" class="${bad ? 'i-badl' : 'i-l'}"/>`).join('')}
      <path d="M76 66H208" class="i-uline"/><circle cx="226" cy="52" r="15" class="i-lens"/><path d="M237 63L250 76" class="i-lens"/></svg>`,
  };

  /* ---------- the shell ---------- */
  const G = (EM.games = EM.games || {});
  G.calm = store.get('calm') !== false;
  G.data = DATA;
  G.setCalm = (v) => { G.calm = !!v; store.set('calm', G.calm); };
  G.pauseBtn = () => `<button class="iconbtn g-pause" data-gpause aria-label="${t('إيقاف مؤقت', 'Pause')}">${PAUSE_IC}</button>`;
  const modeText = () => (G.calm ? t('وضع هادئ', 'calm mode') : t('مع ساعة', 'with a clock'));
  const calmSwitch = () => `<button class="g-sw" role="switch" aria-checked="${G.calm}" data-calm><span class="grow"><b class="h2">${t('الوضع الهادئ', 'Calm mode')}</b>
    <small class="cap muted">${t('بلا ساعة ولا منافس. والنجوم لا تتأثر بالوقت في الحالتين.', 'No clock, no rival. Stars never depend on time either way.')}</small></span><span class="sw"><i></i></span></button>`;
  const bindCalm = (root, cb) => root.querySelectorAll('[data-calm]').forEach((b) => b.addEventListener('click', () => {
    G.setCalm(!G.calm); b.setAttribute('aria-checked', G.calm); EM.feedback('tap'); cb && cb(G.calm); }));
  /* header shared by G1, G3, G8: pause, title, round + mode, chips */
  const gTop = (g, chips = '') => `<header class="pl-top g-top">${G.pauseBtn()}<div class="grow"><b class="h2">${L(DATA.games[g].name)}</b>
    <div class="cap muted"><span class="g-prog"></span> · <span class="g-mode">${modeText()}</span></div></div><span class="g-chips">${chips}</span></header>`;

  G.shell = function (el, g, o = {}) {
    const p = o.p || {}; let start = Date.now(), off = 0, pausedAt = 0, closeSheet = null, alive = true;
    if (p.calm === 0) G.setCalm(false);
    const top = el.querySelector('.pl-top');
    if (top && !top.querySelector('.g-clock')) (top.querySelector('.g-chips') || top).insertAdjacentHTML('beforeend', `<span class="chip g-clock" hidden>${icon('clock', 14)}<b class="num">0:00</b></span>`);
    const clock = el.querySelector('.g-clock');
    const elapsed = () => (pausedAt || Date.now()) - start - off;
    const fmt = (ms) => { const s = Math.floor(ms / 1000); return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`; };
    const paint = () => { if (clock) { clock.hidden = G.calm; clock.querySelector('b').textContent = fmt(elapsed()); } el.querySelectorAll('.g-mode').forEach((m) => (m.textContent = modeText())); };
    const timer = setInterval(() => { if (alive && !pausedAt) paint(); }, 1000); paint();
    const quit = () => { if (p.from === 'intro') EM.back(); else EM.replace('game-intro', { g }, 'fade'); };
    function open() {
      if (closeSheet || !alive) return; pausedAt = Date.now(); o.onPause && o.onPause(); EM.feedback('tap');
      closeSheet = ui.sheet(`<div class="g-pz"><h2 class="d2" style="margin:0">${t('متوقّف مؤقتًا', 'Paused')}</h2>
        <p class="b2 muted" style="margin:4px 0 16px">${o.progress ? o.progress() + ' · ' : ''}${t('تقدّمك محفوظ.', 'Your progress is saved.')}</p>
        <div class="col" style="gap:10px">${btn(t('تابع اللعب', 'Resume'), { block: true, icon: 'play', attrs: 'data-close' })}
        ${btn(t('ابدأ من جديد', 'Restart'), { kind: 'quiet', block: true, icon: 'refresh', attrs: 'data-restart' })}
        <div class="card g-pzc">${calmSwitch()}</div>
        ${btn(t('اخرج إلى التعليمات', 'Quit to the instructions'), { kind: 'ghost', block: true, attrs: 'data-quit' })}</div></div>`,
      { onClose: () => { closeSheet = null; if (pausedAt) { off += Date.now() - pausedAt; pausedAt = 0; } paint(); o.onResume && o.onResume(); } });
      const w = [...document.querySelectorAll('#viewport > .sheet-wrap')].pop();
      bindCalm(w, () => { paint(); o.onCalm && o.onCalm(G.calm); });
      w.querySelector('[data-restart]').addEventListener('click', () => { const c = closeSheet; c && c(); store.del(skey(g)); EM.replace(META[g].screen, { from: p.from, fresh: 1 }, 'fade'); });
      w.querySelector('[data-quit]').addEventListener('click', () => { const c = closeSheet; c && c(); quit(); });
    }
    const pb = el.querySelector('[data-gpause]'); pb && pb.addEventListener('click', open);
    return { elapsed, open, get paused() { return !!pausedAt; }, destroy() { alive = false; clearInterval(timer); if (closeSheet) closeSheet(); } };
  };
  G.finish = function (g, r) {
    const acc = Math.max(0, Math.min(100, Math.round(r.acc))), best = r.best || META[g].best(), { s } = starsFor(acc, r.moves, best);
    store.del(skey(g)); if (s > (store.get('best-' + g) || 0)) store.set('best-' + g, s);
    EM.replace('game-result', { g, stars: s, acc, moves: r.moves, best, recap: r.recap || '', from: r.from }, 'up');
  };
  G.save = (g, v) => store.set(skey(g), v);
  G.load = (g) => store.get(skey(g));

  /* ---------- feedback panel used by every game ---------- */
  const say = (msg, kind, html) => { msg.hidden = false; msg.className = `g-msg b2 ${kind}`; msg.innerHTML = html;
    EM.anim(msg, [{ opacity: 0, transform: 'translateY(8px)' }, { opacity: 1, transform: 'none' }], { duration: 260 }); };

  /* =================== hub =================== */
  EM.screen('games-hub', { title: 'الألعاب', group: 'games',
    render() {
      const st = EM.state.stage === 'bac' ? 'bac' : 'g9', mine = ORDER.filter((g) => META[g].stages.includes(st)), others = ORDER.filter((g) => !META[g].stages.includes(st));
      const card = (g, other) => { const D = DATA.games[g], sv = store.get(skey(g)), b = store.get('best-' + g) || 0;
        return `<button class="card gh-c ${other ? 'other' : ''}" data-go="game-intro" data-params='{"g":"${g}"}'><span class="gh-ill">${ILL[g]()}</span>
          <span class="grow gh-tx"><b class="h2">${L(D.name)}</b><span class="cap muted">${skillsOf(g).map(L).join(' · ')}</span>
          <span class="gh-meta">${other ? `<span class="g-tag">${META[g].stages[0] === 'bac' ? t('للبكالوريا', 'For the Bac') : t('للصف التاسع', 'For Grade 9')}</span>` : `<span class="gh-st" aria-label="${t(`أفضل نتيجة ${b} من 3 نجوم`, `Best: ${b} of 3 stars`)}">${[0, 1, 2].map((k) => starIc(k < b, 'gh-s')).join('')}</span>`}
          ${sv ? `<span class="g-tag ok">${t('لعبة محفوظة', 'Saved game')}</span>` : ''}</span></span></button>`; };
      return `${ui.status()}${ui.top({ title: t('الألعاب', 'Games'), sub: t('الرياضيات هي اللعبة', 'The maths is the game') })}
        <div class="body gh"><p class="b2 muted gh-lead">${t('كل لعبة تدرّب مهارة محددة، بوضع هادئ بلا ساعة. النتائج تُحسب ممارسة.', 'Each game trains a specific skill, in calm mode with no clock. Results count as practice.')}</p>
          <h3 class="gi-h cap">${st === 'bac' ? t('للبكالوريا', 'For the Bac') : t('للصف التاسع', 'For Grade 9')}</h3>${mine.map((g) => card(g)).join('')}
          <h3 class="gi-h cap">${t('للمرحلة الأخرى', 'For the other stage')}</h3>${others.map((g) => card(g, true)).join('')}</div>`;
    } });

  /* =================== intro (one per game) =================== */
  EM.screen('game-intro', { title: 'تعليمات اللعبة', group: 'games',
    render(p) {
      const g = DATA.games[p.g] ? p.g : 'G1', D = DATA.games[g], other = !META[g].stages.includes(EM.state.stage === 'bac' ? 'bac' : 'g9'), sv = store.get(skey(g));
      const total = g === 'G1' ? DATA.g1.rounds.length : g === 'G3' ? DATA.g3.levels.length : g === 'G8' ? DATA.g8[EM.state.stage === 'bac' ? 'bac' : 'g9'].length : 0;
      return `${ui.status()}${ui.top({ title: L(D.name), sub: `${t('لعبة', 'Game')} · ${stageName(g)}` })}
        <div class="body gi"><div class="card framed gi-ill">${ILL[g]()}</div>
          ${other ? `<p class="gi-other b2">${icon('info', 18)}<span>${META[g].stages[0] === 'bac' ? t('هذه اللعبة مصمّمة للبكالوريا. يمكنك تجربتها.', 'This game is built for the Bac. You can still try it.') : t('هذه اللعبة مصمّمة للصف التاسع. يمكنك تجربتها.', 'This game is built for Grade 9. You can still try it.')}</span></p>` : ''}
          <h3 class="gi-h cap">${t('الرياضيات هنا', 'The maths')}</h3><p class="b1 gi-p">${L(D.maths)}</p>
          <h3 class="gi-h cap">${t('كيف تلعب', 'How to play')}</h3>
          <ol class="gi-steps">${D.steps.map((s, i) => `<li><span class="gi-n num">${i + 1}</span><span class="b2">${L(s)}</span></li>`).join('')}</ol>
          <h3 class="gi-h cap">${t('تدرّب على', 'Trains')}</h3><div class="gi-sk">${skillsOf(g).map((s) => ui.chip(L(s))).join('')}</div>
          <div class="card gi-calm">${calmSwitch()}</div>
          <p class="cap muted gi-note">${icon('info', 16)}<span>${t('أول جولة تعليمية قصيرة. النجوم للدقة وقلة الحركات، لا للسرعة، والنتيجة تُحسب ممارسة لا إتقانًا.', 'The first round is a short tutorial. Stars reward accuracy and few moves, never speed, and results count as practice, not mastery.')}</span></p></div>
        <div class="col g-ifoot">${sv && total ? `${btn(t(`أكمل من الجولة ${Math.min(total, sv.at + 1)} من ${total}`, `Continue from round ${Math.min(total, sv.at + 1)} of ${total}`), { block: true, icon: 'play', attrs: 'data-play="resume"' })}${btn(t('ابدأ من جديد', 'Start over'), { kind: 'ghost', block: true, attrs: 'data-play="new"' })}`
          : btn(t('العب', 'Play'), { block: true, icon: 'play', attrs: 'data-play="new"' })}</div>`;
    },
    mount(el, p) {
      const g = DATA.games[p.g] ? p.g : 'G1'; bindCalm(el);
      el.querySelectorAll('[data-play]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); const resume = b.dataset.play === 'resume'; if (!resume) store.del(skey(g));
        EM.go(META[g].screen, { from: 'intro', resume: resume ? 1 : 0 }); }));
      EM.anim(el.querySelector('.gi-ill svg'), [{ opacity: 0, transform: 'translateY(8px)' }, { opacity: 1, transform: 'none' }], { duration: 420 });
    } });

  /* =================== result =================== */
  EM.screen('game-result', { title: 'نتيجة اللعبة', group: 'games',
    render(p) {
      const g = DATA.games[p.g] ? p.g : 'G1', D = DATA.games[g], acc = p.acc ?? 83, moves = p.moves ?? 8, best = p.best ?? META[g].best(), r = starsFor(acc, moves, best), s = p.stars ?? r.s;
      const verdict = [t('أنهيتها. الجولة القادمة أوضح.', 'Done. The next run will be clearer.'), t('أنهيتها. الدقة تأتي بالتكرار.', 'Done. Accuracy comes with repetition.'), t('جيدة. بقي القليل.', 'Good. Not much left.'), t('نظيفة ودقيقة.', 'Clean and exact.')][s];
      return `${ui.status()}<header class="top g-rtop"><span class="grow"></span><button class="iconbtn" data-go="games-hub" data-how="fade" aria-label="${t('كل الألعاب', 'All games')}">${icon('x', 22)}</button></header>
        <div class="body gr"><div class="gr-hero"><div class="gr-stars" role="img" aria-label="${t(`${s} من 3 نجوم`, `${s} of 3 stars`)}">${[0, 1, 2].map((k) => starIc(k < s)).join('')}</div><div class="gr-comp"></div></div>
          <h1 class="d1 gr-t">${L(D.name)}</h1><p class="b1 muted gr-v">${verdict}</p>
          <div class="gr-grid"><div class="card gr-c"><b class="d2">${M.pct(acc)}</b><span class="cap muted">${t('الدقة', 'Accuracy')}</span></div>
            <div class="card gr-c"><b class="d2 num">${moves}</b><span class="cap muted">${t(`حركة · الأفضل ${best}`, `moves · best ${best}`)}</span></div>
            <div class="card gr-c"><b class="d2 num">${s}/3</b><span class="cap muted">${t('نجوم', 'stars')}</span></div></div>
          <div class="card gr-how b2"><div class="gr-rule"><span>${t('الدقة', 'Accuracy')} ${M.pct(acc)}</span><b class="gr-mini">${[0, 1, 2].map((k) => starIc(k < r.a, 'gh-s')).join('')}</b></div>
            <div class="gr-rule"><span>${t(`الحركات ${moves}، والأفضل ${best}`, `Moves ${moves}, best ${best}`)}</span><b>${r.over ? t('نجمة أقل', 'one star less') : t('بلا خصم', 'no penalty')}</b></div>
            <p class="cap muted" style="margin:4px 0 0">${t('الوقت لا يدخل في النجوم أبدًا.', 'Time never counts towards stars.')}</p></div>
          ${p.recap ? `<div class="card gr-recap"><b class="h2">${t('ما مرّ بك', 'What you worked with')}</b><div class="b2 gr-rc">${p.recap}</div></div>` : ''}
          <div class="card gr-sk"><b class="h2">${t('غذّت هذه المهارات', 'Skills it fed')}</b><div class="gr-chips">${skillsOf(g).map((k) => `<span class="chip">${icon('plus', 14)}${L(k)}</span>`).join('')}</div>
            <p class="b2 gr-prac">${icon('info', 18)}<span>${t('تُحسب ممارسة لا إتقانًا: ترفع تقدير مستواك في هذه المهارات، لكنها لا تجعل مهارة «متقنة» وحدها. الإتقان يأتي من المحطات والمراجعة.', 'Counts as practice, not mastery: it raises your estimated level in these skills, but never marks a skill Mastered on its own. Mastery comes from stations and reviews.')}</span></p></div></div>
        <div class="col g-ifoot">${btn(t('العب مرة أخرى', 'Play again'), { block: true, icon: 'refresh', attrs: 'data-replay' })}${btn(t('إلى المسار', 'Back to the path'), { kind: 'ghost', block: true, attrs: 'data-go="home" data-how="fade"' })}</div>`;
    },
    mount(el, p) {
      const g = DATA.games[p.g] ? p.g : 'G1', s = Number(p.stars ?? starsFor(p.acc ?? 83, p.moves ?? 8, p.best ?? META[g].best()).s);
      el.querySelector('[data-replay]').addEventListener('click', () => { EM.feedback('tap'); EM.replace(META[g].screen, { from: p.from, fresh: 1 }, 'fade'); });
      const c = EM.companion.mount(el.querySelector('.gr-comp'), { size: 84, bubble: true, react: false });
      el.querySelectorAll('.gr-stars .gr-star').forEach((st, i) => EM.anim(st, [{ transform: 'scale(.2) rotate(-40deg)', opacity: 0 }, { transform: 'scale(1.15)', opacity: 1, offset: 0.7 }, { transform: 'none', opacity: 1 }], { duration: 480, delay: 200 + i * 160, fill: 'backwards' }));
      setTimeout(() => { c.set(s >= 2 ? 'streak' : 'wave', s === 3 ? t('ولا نجمة ضائعة.', 'Not a star dropped.') : s === 2 ? t('قريبة من الكاملة.', 'Close to perfect.') : t('المهم أنك جرّبت كل جولة.', 'You played every round. That counts.')); if (s) EM.feedback('reward'); }, 700);
      return () => c.destroy();
    } });

  /* =================== G1 · Number-line race =================== */
  const CAR = `<g class="g1-carb">${MINI_CAR.replace(/ic-car/g, 'g1-body').replace(/ic-win/g, 'g1-win').replace(/ic-wh/g, 'g1-wh')}</g><text class="g1-val" y="46" text-anchor="middle"></text>`;
  const ROAD_CAR = (cls) => `<g class="${cls}"><g transform="translate(0 1) scale(.36)">${MINI_CAR}</g></g>`;
  EM.screen('game-g1', { title: 'لعبة: سباق خط الأعداد', group: 'games',
    render: () => `${ui.status()}${gTop('G1', `<span class="chip g-chip">${icon('flag', 14)}<b class="num g1-leg" dir="ltr">0/${DATA.g1.rounds.length}</b></span>`)}
      <div class="body g1"><svg class="g1-road" viewBox="0 0 340 44" aria-hidden="true"></svg>
        <div class="g1-ask"><span class="b2 muted">${t('أوقف السيارة عند', 'Stop the car at')}</span><b class="g1-v"></b><span class="g-tag g1-tut" hidden>${t('جولة تعليمية', 'Tutorial')}</span></div>
        <div class="card g1-box"><svg class="g1-svg" viewBox="0 0 340 146" role="slider" tabindex="0" aria-label="${t('موقع السيارة على خط الأعداد', 'Car position on the number line')}"></svg><p class="cap muted g1-scale"></p></div>
        <div class="g1-ctl" dir="ltr"><button class="iconbtn g1-nb" data-nudge="-1" aria-label="${t('حرّك نحو اليسار', 'Nudge left')}">${icon('minus', 22)}</button>
          <label class="g1-inl"><span class="sr">${t('اكتب موقع السيارة بالعشري', 'Type the car position as a decimal')}</span><input class="g1-in num" inputmode="decimal" autocomplete="off" spellcheck="false" aria-label="${EM.t('القيمة', 'Value')}"></label>
          <button class="iconbtn g1-nb" data-nudge="1" aria-label="${t('حرّك نحو اليمين', 'Nudge right')}">${icon('plus', 22)}</button></div>
        <div class="g-msg b2" aria-live="polite" hidden></div></div>
      <div class="g-foot"><div class="g-comp"></div>${btn(t('قف هنا', 'Stop here'), { attrs: 'data-commit' })}</div>`,
    mount(el, p) {
      const R = DATA.g1.rounds, T = DATA.tol, N = R.length;
      const saved = p.resume ? G.load('G1') : null; const S = saved || { at: 0, sc: [], moves: 0 };
      if (!saved && p.at) S.at = Math.max(0, Math.min(N - 1, p.at - 1));
      let pos = 0, tries = 0, phase = 'place', leg = S.at, drag = false, alive = true;
      const svg = el.querySelector('.g1-svg'), road = el.querySelector('.g1-road'), inp = el.querySelector('.g1-in'), msg = el.querySelector('.g-msg'), cta = el.querySelector('[data-commit]');
      const prog = () => t(`الجولة ${S.at + 1} من ${N}`, `Round ${S.at + 1} of ${N}`);
      const sh = G.shell(el, 'G1', { p, progress: prog, onCalm: () => drawRoad() });
      const comp = EM.companion.mount(el.querySelector('.g-comp'), { size: 56, bubble: true });
      const r = () => R[S.at], span = () => r().hi - r().lo, X = (v) => 20 + ((v - r().lo) / span()) * 300;
      const RX = (k) => 18 + (k * 296) / N;
      const ghostLeg = () => Math.min(N, sh.elapsed() / 18000); /* the rival: one leg every 18 s, only outside calm mode */
      const label = (s) => { cta.querySelector('span').textContent = s; };
      function drawRoad() {
        road.innerHTML = `<path d="M10 34H330" class="g1-rd"/><path d="M14 34H326" class="g1-rdl"/>${Array.from({ length: N }, (_, k) => `<circle cx="${RX(k)}" cy="34" r="3" class="g1-cp ${k < leg ? 'on' : ''}"/>`).join('')}
          <g transform="translate(${RX(N)} 34)"><path d="M0 4V-26" class="g1-pole"/><path d="M0 -26h7v5h-7zM7 -21h7v5h-7z" class="g1-chk"/><path d="M7 -26h7v5h-7zM0 -21h7v5h-7z" class="g1-chk2"/></g>
          ${G.calm ? '' : ROAD_CAR('g1-ghost')}${ROAD_CAR('g1-me')}`;
        road.querySelector('.g1-me').style.transform = `translateX(${RX(leg)}px)`;
        const gh = road.querySelector('.g1-ghost'); if (gh) gh.style.transform = `translateX(${RX(ghostLeg())}px)`;
        el.querySelector('.g1-leg').textContent = `${leg}/${N}`;
      }
      const ghostT = setInterval(() => { const gh = road.querySelector('.g1-ghost'); if (gh && !sh.paused) gh.style.transform = `translateX(${RX(ghostLeg())}px)`; }, 500);
      function drawLine(anim) {
        const { lo, hi, major, minor } = r(); let g = ''; const n = Math.round((hi - lo) / minor);
        for (let k = 0; k <= n; k++) { const v = lo + k * minor, x = X(v), maj = Math.abs(v / major - Math.round(v / major)) < 1e-6;
          g += maj ? `<path d="M${x} 92V112" class="g1-mj"/><text x="${x}" y="134" class="g1-lb">${minus(Math.round(v))}</text>` : `<path d="M${x} 97V107" class="g1-mn"/>`; }
        svg.innerHTML = `<g class="g1-ticks"><path d="M8 102H332" class="g1-ax"/>${g}</g><g class="g1-flag"></g><g class="g1-car">${CAR}</g>`;
        if (anim) EM.anim(svg.querySelector('.g1-ticks'), [{ opacity: 0, transform: 'scaleX(.55)' }, { opacity: 1, transform: 'none' }], { duration: 460 });
      }
      function setPos(v) {
        pos = Math.max(r().lo, Math.min(r().hi, Math.round(v * 100) / 100));
        svg.querySelector('.g1-car').setAttribute('transform', `translate(${X(pos).toFixed(1)} -2)`); svg.querySelector('.g1-val').textContent = fmtN(pos);
        if (document.activeElement !== inp) inp.value = fmtN(pos);
        svg.setAttribute('aria-valuemin', r().lo); svg.setAttribute('aria-valuemax', r().hi); svg.setAttribute('aria-valuenow', pos); svg.setAttribute('aria-valuetext', fmtN(pos));
      }
      function flag(kind) { const x = X(r().x), flip = x > 300 ? -1 : 1, lab = `${exactDec(r().x) ? '' : '≈ '}${fmtN(r().x)}`;
        const f = svg.querySelector('.g1-flag'); f.innerHTML = `<path d="M${x} 102V24" class="g1-pole"/><path d="M${x} 24h${22 * flip}l${-6 * flip} 7 ${6 * flip} 7h${-22 * flip}z" class="g1-pen ${kind}"/><text x="${x + 26 * flip}" y="36" text-anchor="${flip > 0 ? 'start' : 'end'}" class="g1-fl">${lab}</text>`;
        if (Math.abs(X(pos) - x) < 70) svg.querySelector('.g1-val').style.opacity = 0; /* the flag's label replaces the car's when they would overlap */
        EM.anim(f, [{ opacity: 0, transform: 'translateY(-14px)' }, { opacity: 1, transform: 'none' }], { duration: 320 }); }
      function drive(kind) { const me = road.querySelector('.g1-me'), a = RX(leg), b = RX(leg + 1); leg++;
        me.style.transform = `translateX(${b}px)`;
        EM.anim(me, [{ transform: `translateX(${a}px)` }, { transform: `translateX(${b}px)` }], { duration: kind === 'boost' ? 520 : 1500, easing: kind === 'boost' ? 'cubic-bezier(.2,.9,.2,1)' : 'ease-in-out' });
        if (kind === 'boost') { road.insertAdjacentHTML('beforeend', `<g class="g1-boost" style="transform:translateX(${b}px)"><path d="M-14 26h-14M-16 31h-20M-14 36h-12"/></g>`); const bl = road.lastElementChild;
          EM.anim(bl, [{ opacity: 1 }, { opacity: 0 }], { duration: 700, delay: 400, fill: 'forwards' }).finished.then(() => bl.remove()); }
        road.querySelectorAll('.g1-cp').forEach((c, k) => c.classList.toggle('on', k < leg)); el.querySelector('.g1-leg').textContent = `${leg}/${N}`; }
      function stall() { const me = road.querySelector('.g1-me'), a = RX(leg);
        EM.anim(me, [0, 3, -3, 2, 0].map((d) => ({ transform: `translateX(${a + d}px)` })), { duration: 420 }); }
      function startRound(anim) {
        const q = r(); tries = 0; phase = 'place';
        el.querySelector('.g1-v').innerHTML = M.m(fm(q.v)); el.querySelector('.g1-tut').hidden = !q.tut; el.querySelector('.g-prog').textContent = prog();
        el.querySelector('.g1-scale').innerHTML = `${t('الخط من', 'Line from')} ${M.m(minus(q.lo))} ${t('إلى', 'to')} ${M.m(minus(q.hi))}${anim ? ' · ' + t('المقياس تغيّر', 'new scale') : ''}`;
        drawLine(anim); setPos(q.start); label(t('قف هنا', 'Stop here'));
        if (q.tut) say(msg, 'info', t('اسحب السيارة على الخط، أو حرّكها بالزرّين، أو اكتب قيمتها العشرية. ثم اضغط «قف هنا».', 'Drag the car along the line, nudge it with the buttons, or type its decimal value. Then tap Stop here.')); else msg.hidden = true;
        if (anim) EM.anim(el.querySelector('.g1-v'), [{ transform: 'scale(.6)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 320 });
      }
      function commit() {
        if (sh.paused) return; if (phase === 'done') { next(); return; }
        const q = r(), err = Math.abs(pos - q.x), sp = span(); S.moves++; tries++; const first = tries === 1;
        const kind = err <= T.exact * sp + 1e-9 ? 'exact' : err <= T.near * sp + 1e-9 ? 'near' : 'far';
        if (first) S.sc[S.at] = kind === 'exact' ? 1 : kind === 'near' ? 0.5 : 0;
        const trap = (q.traps || []).find((tr) => Math.abs(pos - tr.at) <= T.near * sp);
        if (kind === 'far' && first) { phase = 'retry'; EM.feedback('wrong'); stall();
          say(msg, 'bad', `<b>${t('توقفت السيارة.', 'The car stalled.')}</b> ${L(trap ? trap.why : q.why)} <b class="g-again">${t('ضعها من جديد.', 'Place it again.')}</b>`); return; }
        phase = 'done'; flag(kind);
        if (kind === 'exact') { EM.feedback('correct'); drive('boost'); say(msg, 'ok', `<b>${t('دقيق. دفعة سرعة!', 'Exact. Speed boost!')}</b> ${L(q.why)}`); }
        else if (kind === 'near') { comp.set('think', t('قريب. الدقيق أسرع.', 'Close. Exact is faster.')); drive('slow'); say(msg, 'near', `<b>${t('قريب، الفرق', 'Close, off by')} ${M.m(fmtN(err))}.</b> ${L(q.why)}`); }
        else { drive('slow'); say(msg, 'bad', `<b>${t('العلم يُظهر مكانه.', 'The flag shows where it is.')}</b> ${L(q.why)}`); }
        label(S.at === N - 1 ? t('النتيجة', 'See the result') : t('الجولة التالية', 'Next round'));
        if (S.at < N - 1) G.save('G1', { at: S.at + 1, sc: S.sc, moves: S.moves });
      }
      function next() {
        if (S.at >= N - 1) { const acc = (R.reduce((a, _, i) => a + (S.sc[i] || 0), 0) / N) * 100;
          const recap = R.map((q) => `<span class="g-rc1">${M.m(`${fm(q.v)} ${exactDec(q.x) ? '=' : '≈'} ${fmtN(q.x)}`)}</span>`).join('');
          G.finish('G1', { acc, moves: S.moves, best: N, recap, from: p.from }); return; }
        S.at++; startRound(true);
      }
      const toV = (ev) => { const b = svg.getBoundingClientRect(); return r().lo + ((((ev.clientX - b.left) / b.width) * 340 - 20) / 300) * span(); };
      svg.addEventListener('pointerdown', (e) => { if (phase === 'done' || sh.paused) return; drag = true; svg.setPointerCapture(e.pointerId); svg.classList.add('drag'); setPos(toV(e)); });
      svg.addEventListener('pointermove', (e) => { if (drag) setPos(toV(e)); });
      const up = () => { if (!drag) return; drag = false; svg.classList.remove('drag'); EM.feedback('tap'); };
      svg.addEventListener('pointerup', up); svg.addEventListener('pointercancel', up);
      const nudge = (k) => { if (phase === 'done' || sh.paused) return; setPos(Math.round((pos + k * T.nudge) / T.nudge) * T.nudge); EM.feedback('tap'); };
      svg.addEventListener('keydown', (e) => { const k = { ArrowLeft: -1, ArrowDown: -1, ArrowRight: 1, ArrowUp: 1 }[e.key]; if (k) { e.preventDefault(); nudge(k); } else if (e.key === 'Enter') commit(); });
      el.querySelectorAll('[data-nudge]').forEach((b) => b.addEventListener('click', () => nudge(Number(b.dataset.nudge))));
      inp.addEventListener('change', () => { if (phase === 'done') { inp.value = fmtN(pos); return; }
        const s = inp.value.trim().replace(/−/g, '-').replace(/,/g, '.').replace(/\s/g, ''), v = Number(s);
        if (!s || !isFinite(v)) { say(msg, 'info', t(`اكتب عددًا عشريًا، مثل ${M.m('1.41')} أو ${M.m('−0.75')}.`, `Type a decimal, like ${M.m('1.41')} or ${M.m('−0.75')}.`)); inp.value = fmtN(pos); return; }
        if (v < r().lo || v > r().hi) say(msg, 'info', t(`هذا الخط من ${M.m(minus(r().lo))} إلى ${M.m(minus(r().hi))}.`, `This line runs from ${M.m(minus(r().lo))} to ${M.m(minus(r().hi))}.`));
        setPos(v); });
      inp.addEventListener('keydown', (e) => { if (e.key === 'Enter') inp.blur(); });
      cta.addEventListener('click', commit);
      drawRoad(); startRound(false);
      setTimeout(() => alive && comp.say(t('ضعها بالضبط. الدقة أسرع من التسرّع.', 'Place it exactly. Accuracy beats rushing.')), 700);
      return () => { alive = false; clearInterval(ghostT); comp.destroy(); sh.destroy(); };
    } });

  /* =================== G3 · Fraction ship =================== */
  EM.screen('game-g3', { title: 'لعبة: سفينة الكسور', group: 'games',
    render: () => `${ui.status()}${gTop('G3', `<span class="chip g-chip">${icon('refresh', 14)}<b class="num g-mv">0</b> ${t('حركة', 'moves')}</span>`)}
      <div class="body g3"><div class="g3-goal"><span class="b2 muted">${t('السفينة على بُعد', 'The ship sits at')}</span><b class="g3-tg"></b><span class="b2 muted">${t('من الفجوة. ابنِ ممرًّا بهذا الطول تمامًا.', 'of the gap. Build a gangway exactly that long.')}</span><span class="g-tag g3-tut" hidden>${t('جولة تعليمية', 'Tutorial')}</span></div>
        <div class="card g3-box"><svg class="g3-svg" viewBox="0 0 340 160"></svg></div>
        <div class="g3-eq" dir="ltr" aria-live="polite"></div>
        <div class="g-msg b2" aria-live="polite" hidden></div>
        <div class="row g3-th"><b class="h2 grow">${t('الألواح', 'Planks')}</b><button class="btn ghost g3-undo" data-undo>${icon('back', 18)}<span>${t('ارفع الأخير', 'Lift the last')}</span></button></div>
        <div class="g3-tray" dir="ltr"></div></div>
      <div class="g-foot"><div class="g-comp"></div>${btn(t('اختبر الممرّ', 'Test the gangway'), { attrs: 'data-test' })}</div>`,
    mount(el, p) {
      const LV = DATA.g3.levels, MAXD = DATA.g3.maxDen, N = LV.length;
      const saved = p.resume ? G.load('G3') : null; const S = saved || { at: 0, tests: 0, moves: 0 };
      if (!saved && p.at) S.at = Math.max(0, Math.min(N - 1, p.at - 1));
      let tray = [], placed = [], uid = 0, phase = 'build';
      const svg = el.querySelector('.g3-svg'), msg = el.querySelector('.g-msg'), cta = el.querySelector('[data-test]'), trayEl = el.querySelector('.g3-tray');
      const prog = () => t(`المستوى ${S.at + 1} من ${N}`, `Level ${S.at + 1} of ${N}`);
      const sh = G.shell(el, 'G3', { p, progress: prog });
      const comp = EM.companion.mount(el.querySelector('.g-comp'), { size: 56, bubble: true });
      const lv = () => LV[S.at], W = 262, X0 = 16, XS = () => X0 + (lv().target[0] / lv().target[1]) * W;
      const label = (s) => { cta.querySelector('span').textContent = s; };
      const mv = () => { el.querySelector('.g-mv').textContent = S.moves; };
      const total = () => { const ds = placed.map((q) => q.d), D = ds.reduce(lcm, 1), n = ds.reduce((a, d) => a + D / d, 0), g = gcd(n, D) || 1; return { ds, D, n, rn: n / g, rd: D / g }; };
      function scene(state) {
        const xs = XS(), [tn, td] = lv().target; let cx = X0, pk = '';
        placed.forEach((q, i) => { const w = W / q.d, over = cx + w > xs + 0.5;
          pk += `<g class="g3-p" data-rm="${q.id}" role="button" tabindex="0" aria-label="${t(`ارفع اللوح 1/${q.d}`, `Lift the 1/${q.d} plank`)}"><rect x="${cx}" y="62" width="${w}" height="44" class="g3-hit"/><rect x="${cx}" y="82" width="${w}" height="12" class="g3-pk ${i % 2 ? 'alt' : ''} ${over ? 'over' : ''}"/>${w >= 24 ? `<text x="${cx + w / 2}" y="77" class="g3-pl">1/${q.d}</text>` : ''}</g>`; cx += w; });
        const waves = Array.from({ length: 12 }, (_, k) => `<path d="M${k * 30 - 4} ${118 + (k % 2) * 16}q7.5-5 15 0t15 0" class="g3-wave"/>`).join('');
        svg.innerHTML = `<rect x="0" y="100" width="340" height="60" class="g3-water"/>${waves}<path d="M0 94H${X0}V160H0z" class="g3-land"/><path d="M0 94H${X0}" class="g3-grass"/>
          <path d="M${X0} 14H${X0 + W}M${X0} 9V19M${X0 + W} 9V19" class="g3-dim"/><rect x="${X0 + W / 2 - 34}" y="6" width="68" height="16" class="g3-dbg"/><text x="${X0 + W / 2}" y="18" class="g3-dl">${t('الفجوة = 1', 'gap = 1')}</text>
          <path d="M${X0} 38H${xs}M${X0} 33V43M${xs} 33V43" class="g3-dim t"/><rect x="${(X0 + xs) / 2 - 18}" y="30" width="36" height="16" class="g3-dbg"/><text x="${(X0 + xs) / 2}" y="42.5" class="g3-dl t">${tn}/${td}</text>
          <g transform="translate(${xs} 0)"><g class="g3-ship"><path d="M0 94H104L90 128H8Z" class="g3-hull"/><path d="M0 94H104" class="g3-rail"/><path d="M26 94V74H66V94" class="g3-cab"/><circle cx="38" cy="84" r="3.5" class="g3-port"/><circle cx="54" cy="84" r="3.5" class="g3-port"/><path d="M80 94V52" class="g3-mast"/><path d="M80 52l18 7-18 7z" class="g3-flg"/>${state === 'ok' ? '<rect x="8" y="82" width="12" height="12" class="g3-crate"/>' : ''}</g></g>
          ${pk}${state === 'gap' ? `<path d="M${cx} 112V100M${xs} 112V100M${cx} 108H${xs}" class="g3-gap"/>` : ''}${state === 'over' ? `<path d="M${xs} 70V108" class="g3-gap"/>` : ''}`;
        svg.querySelectorAll('[data-rm]').forEach((g) => { const id = Number(g.dataset.rm); g.addEventListener('click', () => lift(id)); g.addEventListener('keydown', (e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); lift(id); } }); });
      }
      function eq() { const box = el.querySelector('.g3-eq');
        if (!placed.length) { box.innerHTML = `<span class="cap muted" dir="${EM.state.lang === 'en' ? 'ltr' : 'rtl'}">${t('الممرّ فارغ. اضغط لوحًا لتضعه.', 'The gangway is empty. Tap a plank to lay it.')}</span>`; return; }
        const { ds, D, n, rn, rd } = total(), parts = [ds.map((d) => F(1, d)).join(' + ')];
        if (ds.length > 1 && !ds.every((d) => d === D)) parts.push(ds.map((d) => F(D / d, D)).join(' + '));
        if (ds.length > 1) parts.push(F(n, D)); if (rd !== D) parts.push(rd === 1 ? String(rn) : F(rn, rd));
        box.innerHTML = parts.map((s, i) => M.m(`${i ? '= ' : ''}${s}`)).join(''); }
      function trayDraw() {
        const sorted = tray.slice().sort((a, b) => a.d - b.d || a.id - b.id);
        trayEl.innerHTML = sorted.length ? sorted.map((q) => `<div class="g3-row"><div class="g3-trk"><button class="g3-pb" data-add="${q.id}" style="--f:${1 / q.d}" aria-label="${t(`ضع لوح 1/${q.d}`, `Lay the 1/${q.d} plank`)}">${Fm(1, q.d)}</button></div>
          <button class="iconbtn g3-cut" data-cut="${q.id}" ${2 * q.d > MAXD ? 'disabled' : ''} aria-label="${t(`قصّ لوح 1/${q.d} نصفين`, `Cut the 1/${q.d} plank in half`)}">${CUT_IC}</button></div>`).join('')
          : `<p class="cap muted g3-empty">${t('كل الألواح على الممرّ.', 'Every plank is on the gangway.')}</p>`;
        trayEl.querySelectorAll('[data-add]').forEach((b) => b.addEventListener('click', () => lay(Number(b.dataset.add))));
        trayEl.querySelectorAll('[data-cut]').forEach((b) => b.addEventListener('click', () => cut(Number(b.dataset.cut))));
      }
      const redraw = (state) => { scene(state); eq(); trayDraw(); mv(); el.querySelector('[data-undo]').disabled = !placed.length || phase === 'done'; cta.disabled = !placed.length; };
      const busy = () => phase !== 'build' || sh.paused;
      function lay(id) { if (busy()) return; const i = tray.findIndex((q) => q.id === id); if (i < 0) return; placed.push(tray.splice(i, 1)[0]); S.moves++; EM.feedback('tap'); msg.hidden = true; redraw();
        const g = svg.querySelector(`[data-rm="${id}"]`); g && EM.anim(g, [{ transform: 'translateY(-26px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 280 }); }
      function lift(id) { if (busy()) return; const i = placed.findIndex((q) => q.id === id); if (i < 0) return; tray.push(placed.splice(i, 1)[0]); S.moves++; EM.feedback('tap'); msg.hidden = true; redraw(); }
      function cut(id) { if (busy()) return; const i = tray.findIndex((q) => q.id === id); if (i < 0 || 2 * tray[i].d > MAXD) return; const d = tray[i].d * 2;
        tray.splice(i, 1, { id: ++uid, d }, { id: ++uid, d }); S.moves++; EM.feedback('tap'); redraw();
        [uid - 1, uid].forEach((k) => { const b = trayEl.querySelector(`[data-add="${k}"]`); b && EM.anim(b, [{ transform: 'scaleX(1.6)', opacity: 0.4 }, { transform: 'none', opacity: 1 }], { duration: 300 }); });
        say(msg, 'info', t(`قصصت ${Fm(1, d / 2)} نصفين: ${Fm(1, d / 2)} ${M.m('=')} ${Fm(1, d)} ${M.m('+')} ${Fm(1, d)}. الطول لم يتغيّر.`, `You cut ${Fm(1, d / 2)} in half: ${Fm(1, d / 2)} ${M.m('=')} ${Fm(1, d)} ${M.m('+')} ${Fm(1, d)}. Same length.`)); }
      el.querySelector('[data-undo]').addEventListener('click', () => placed.length && lift(placed[placed.length - 1].id));
      function test() {
        if (sh.paused) return; if (phase === 'done') { next(); return; } if (!placed.length) return; S.tests++;
        const { rn, rd } = total(), [tn, td] = lv().target, c = Math.sign(rn * td - tn * rd), Lc = lcm(rd, td);
        if (c === 0) { phase = 'done'; EM.feedback('correct'); redraw('ok'); sail(); label(S.at === N - 1 ? t('النتيجة', 'See the result') : t('المستوى التالي', 'Next level'));
          say(msg, 'ok', `<b>${t('مضبوط تمامًا: الحمولة على السفينة.', 'Exactly right: the cargo is aboard.')}</b> ${L(lv().after)}`); if (S.at < N - 1) G.save('G3', { at: S.at + 1, tests: S.tests, moves: S.moves }); return; }
        EM.feedback('wrong'); redraw(c < 0 ? 'gap' : 'over'); const dn = Math.abs(rn * (Lc / rd) - tn * (Lc / td)), g = gcd(dn, Lc);
        const eqv = (n, d) => (d === Lc ? F(n, d) : `${F(n, d)} = ${F((n * Lc) / d, Lc)}`);
        const cmp = `${M.m(eqv(rn, rd))} ${t('و', 'and')} ${M.m(eqv(tn, td))}`;
        say(msg, 'bad', c < 0 ? `<b>${t('ينقص', 'Short by')} ${Fm(dn / g, Lc / g)}.</b> ${cmp}: ${t('بين الممرّ والسفينة فراغ.', 'there is a gap before the ship.')}`
          : `<b>${t('زائد', 'Too long by')} ${Fm(dn / g, Lc / g)}.</b> ${cmp}: ${t('الممرّ يصطدم بالسفينة. ارفع لوحًا أو قصّه.', 'the gangway hits the ship. Lift a plank or cut one.')}`);
        comp.set('think');
      }
      function sail() { const s = svg.querySelector('.g3-ship'); EM.anim(s, [{ transform: 'translateX(0)' }, { transform: 'translateX(-3px)', offset: 0.2 }, { transform: 'translateX(150px)' }], { duration: 1800, delay: 350, easing: 'ease-in', fill: 'forwards' }); }
      function startLevel(anim) {
        const l = lv(); tray = l.tray.map((d) => ({ id: ++uid, d })); placed = []; phase = 'build'; label(t('اختبر الممرّ', 'Test the gangway'));
        el.querySelector('.g3-tg').innerHTML = Fm(l.target[0], l.target[1]); el.querySelector('.g3-tut').hidden = !l.tut; el.querySelector('.g-prog').textContent = prog();
        redraw(); if (l.tut) say(msg, 'info', t('اضغط لوحًا ليوضع على الممرّ، واضغط لوحًا على الممرّ لترفعه. المقص يقسم اللوح نصفين.', 'Tap a plank to lay it; tap a laid plank to lift it. The scissors cut a plank in half.')); else msg.hidden = true;
        if (anim) EM.anim(svg.querySelector('.g3-ship'), [{ transform: 'translateX(150px)' }, { transform: 'none' }], { duration: 900, easing: 'cubic-bezier(.2,.8,.2,1)' });
      }
      function next() { if (S.at >= N - 1) { G.finish('G3', { acc: (N / S.tests) * 100, moves: S.moves, best: META.G3.best(), recap: LV.map((l) => `<span class="g-rc1">${M.m(fm(l.eq))}</span>`).join(''), from: p.from }); return; }
        S.at++; startLevel(true); }
      cta.addEventListener('click', test);
      startLevel(false); setTimeout(() => comp.say(t('الطول المضبوط فقط يكفي.', 'Only the exact length works.')), 700);
      return () => { comp.destroy(); sh.destroy(); };
    } });

  /* =================== G8 · Error hunter =================== */
  EM.screen('game-g8', { title: 'لعبة: صيّاد الأخطاء', group: 'games',
    render: () => `${ui.status()}${gTop('G8', `<span class="chip g-chip">${icon('target', 14)}<b class="num g-mv">0</b> ${t('حركة', 'moves')}</span>`)}
      <div class="body g8"><div class="g8-q"></div><ol class="card g8-sol"></ol><p class="g8-help cap muted"></p><div class="g8-opts"></div><div class="g-msg b2" aria-live="polite" hidden></div></div>
      <div class="g-foot"><div class="g-comp"></div>${btn(t('لا خطأ هنا', 'No error here'), { kind: 'quiet', attrs: 'data-act disabled' })}</div>`,
    mount(el, p) {
      const st = EM.state.stage === 'bac' ? 'bac' : 'g9', SOL = DATA.g8[st], N = SOL.length;
      const saved = p.resume ? G.load('G8') : null; const S = saved || { at: 0, sc: [], moves: 0 };
      if (!saved && p.at) S.at = Math.max(0, Math.min(N - 1, p.at - 1));
      let phase = 'show', slips = 0, nones = 0, token = 0, alive = true;
      const ol = el.querySelector('.g8-sol'), help = el.querySelector('.g8-help'), opts = el.querySelector('.g8-opts'), msg = el.querySelector('.g-msg'), act = el.querySelector('[data-act]');
      const prog = () => t(`الحل ${S.at + 1} من ${N}`, `Solution ${S.at + 1} of ${N}`);
      const sh = G.shell(el, 'G8', { p, progress: prog });
      const comp = EM.companion.mount(el.querySelector('.g-comp'), { size: 56, bubble: true });
      const s = () => SOL[S.at], mv = () => { el.querySelector('.g-mv').textContent = S.moves; };
      const setAct = (mode) => { const nx = mode === 'next'; act.classList.toggle('quiet', !nx); act.classList.toggle('primary', nx);
        act.querySelector('span').textContent = nx ? (S.at === N - 1 ? t('النتيجة', 'See the result') : t('الحل التالي', 'Next solution')) : t('لا خطأ هنا', 'No error here'); act.disabled = mode === 'off'; };
      const li = (ln, j, cls = '') => `<li class="${cls}"><button class="g8-ln" data-l="${j}" aria-label="${t(`السطر ${j + 1}`, `Line ${j + 1}`)}"><span class="g8-n num">${j + 1}</span><span class="g8-m">${mx(ln.d)}</span></button></li>`;
      async function load() {
        const my = ++token, X = s(); phase = 'show'; slips = 0; nones = 0;
        el.querySelector('.g-prog').textContent = prog(); mv();
        el.querySelector('.g8-q').innerHTML = `${X.tut ? `<span class="g-tag">${t('جولة تعليمية', 'Tutorial')}</span>` : ''}<b class="h2">${L(X.q)}</b>`;
        ol.innerHTML = ''; opts.innerHTML = ''; msg.hidden = true; setAct('off');
        help.textContent = X.tut ? t('قارن كل سطر بالذي قبله. اضغط السطر الذي يكسر قاعدة، أو «لا خطأ هنا».', 'Compare each line with the one before. Tap the line that breaks a rule, or No error here.') : t('الحل يظهر سطرًا سطرًا. أوقفه عند الخطأ.', 'The solution appears line by line. Stop it at the error.');
        for (let j = 0; j < X.lines.length; j++) {
          while (alive && my === token && sh.paused) await EM.wait(200);
          if (!alive || my !== token || !['show', 'hunt'].includes(phase)) return;
          ol.insertAdjacentHTML('beforeend', li(X.lines[j], j)); const it = ol.lastElementChild; it.querySelector('button').addEventListener('click', () => tap(j));
          EM.anim(it, [{ opacity: 0, transform: 'translateY(10px)' }, { opacity: 1, transform: 'none' }], { duration: 300 });
          await EM.wait(G.calm ? 800 : 520);
        }
        if (alive && my === token && phase === 'show') { phase = 'hunt'; setAct('none'); }
      }
      function tap(j) {
        if (sh.paused || !['show', 'hunt'].includes(phase)) return; const X = s(), it = ol.children[j]; S.moves++; mv();
        if (j === X.bad) { phase = 'fix'; it.classList.add('hit'); EM.feedback('correct'); comp.set('correct', t('وجدته. الآن صحّحه.', 'Found it. Now fix it.')); msg.hidden = true; offer(); return; }
        slips++; EM.feedback('wrong'); it.classList.add('okline');
        say(msg, 'bad', j === 0 ? t('السطر 1 هو نص المسألة نفسه. الخطأ، إن وُجد، في خطوة بعده.', 'Line 1 is the problem itself. An error, if any, is in a later step.')
          : X.bad < 0 ? t(`السطر ${j + 1} صحيح: يتبع ممّا قبله. انتبه، قد يكون هذا الحل سليمًا كله.`, `Line ${j + 1} is right: it follows from the one before. Careful, this whole solution may be sound.`)
            : t(`السطر ${j + 1} صحيح: يتبع ممّا قبله. ابحث في سطر آخر.`, `Line ${j + 1} is right: it follows from the one before. Look at another line.`));
      }
      function none() {
        if (sh.paused) return; if (phase === 'done') { next(); return; } if (phase !== 'hunt') return; const X = s(); S.moves++; mv();
        if (X.bad < 0) { phase = 'done'; S.sc[S.at] = slips ? 0.5 : 1; EM.feedback('correct'); ol.querySelectorAll('li').forEach((x) => x.classList.add('okline'));
          say(msg, 'ok', `<b>${t('صحيح: لا خطأ هنا.', 'Right: no error here.')}</b> ${L(X.why)}`); done(); return; }
        slips++; nones++; EM.feedback('wrong');
        if (nones === 1) { say(msg, 'bad', t('في هذا الحل خطأ واحد. قارن كل سطر بالذي قبله.', 'There is one error here. Compare each line with the one before.')); return; }
        phase = 'fix'; ol.children[X.bad].classList.add('hit'); say(msg, 'info', t(`الخطأ في السطر ${X.bad + 1}. اختر تصحيحه.`, `The error is in line ${X.bad + 1}. Pick its correction.`)); offer();
      }
      function offer() { const X = s(); setAct('off'); help.textContent = '';
        opts.innerHTML = `<p class="cap muted g8-oh">${t(`السطر ${X.bad + 1} يجب أن يكون:`, `Line ${X.bad + 1} should read:`)}</p>${X.opts.map((o, k) => `<button class="card g8-opt" data-o="${k}">${M.m(fm(o.d))}</button>`).join('')}`;
        opts.querySelectorAll('[data-o]').forEach((b) => b.addEventListener('click', () => pick(Number(b.dataset.o), b)));
        EM.anim(opts, [{ opacity: 0, transform: 'translateY(12px)' }, { opacity: 1, transform: 'none' }], { duration: 300 });
        setTimeout(() => alive && opts.scrollIntoView({ block: 'nearest', behavior: EM.state.motion === 'reduced' ? 'auto' : 'smooth' }), 60); }
      function pick(k, b) {
        if (phase !== 'fix' || sh.paused) return; const X = s(), o = X.opts[k]; S.moves++; mv();
        if (!o.ok) { slips++; EM.feedback('wrong'); b.classList.add('wrong'); b.disabled = true; say(msg, 'bad', L(o.why)); return; }
        phase = 'done'; S.sc[S.at] = slips === 0 ? 1 : slips === 1 ? 0.5 : 0; EM.feedback('correct');
        [...ol.children].forEach((x, j) => { if (j >= X.bad) x.classList.add('struck'); });
        ol.insertAdjacentHTML('beforeend', [{ d: o.d }, ...X.after].map((ln, i) => `<li class="fixed"><span class="g8-ln"><span class="g8-n num">${X.bad + 1 + i}</span><span class="g8-m">${mx(ln.d)}</span></span></li>`).join(''));
        [...ol.querySelectorAll('li.fixed')].forEach((x, i) => EM.anim(x, [{ opacity: 0, transform: 'translateY(8px)' }, { opacity: 1, transform: 'none' }], { duration: 300, delay: i * 140, fill: 'backwards' }));
        opts.innerHTML = ''; say(msg, 'ok', `<b>${t('أُصلح.', 'Fixed.')}</b> ${L(X.why)}`); done();
      }
      function done() { setAct('next'); help.textContent = ''; if (S.at < N - 1) G.save('G8', { at: S.at + 1, sc: S.sc, moves: S.moves }); }
      function next() { if (S.at >= N - 1) { const acc = (SOL.reduce((a, _, i) => a + (S.sc[i] || 0), 0) / N) * 100; G.finish('G8', { acc, moves: S.moves, best: g8best(st), from: p.from }); return; }
        S.at++; load(); el.querySelector('.body').scrollTop = 0; }
      act.addEventListener('click', none);
      load(); setTimeout(() => alive && comp.say(t('سطر واحد يكسر قاعدة. أو لا شيء.', 'One line breaks a rule. Or none does.')), 900);
      return () => { alive = false; token++; comp.destroy(); sh.destroy(); };
    } });

  /* ---------- styles (geometry shared; colours from each direction's variables) ---------- */
  const css = document.createElement('style');
  css.textContent = `
  .g-top .h2{display:block;line-height:1.3}.g-chips{display:flex;gap:6px;align-items:center;flex-wrap:wrap;justify-content:flex-end;max-width:46%}.g-clock[hidden]{display:none !important}.g-chip,.g-clock{min-height:36px;padding:0 10px;gap:5px}
  .g-pause{flex:none}
  .g-msg{padding:12px 14px;border-radius:16px;line-height:1.65}.g-msg b{font-weight:700}.g-msg.ok{background:var(--ok-bg)}.g-msg.ok>b:first-child{color:var(--ok)}
  .g-msg.bad{background:var(--bad-bg)}.g-msg.bad>b:first-child{color:var(--red)}.g-msg.near{background:color-mix(in srgb,var(--hl) 60%,transparent)}.g-msg.info{background:var(--hl-2)}.g-again{color:var(--ink)}
  .g-msg .math{font-size:1.08em}
  .g-foot{flex:none;display:flex;align-items:flex-end;gap:12px;padding:8px 18px 24px}.g-foot .btn{flex:1}.g-comp{width:56px;flex:none}.g-foot .comp-bubble{max-width:250px}
  .g-tag{display:inline-flex;align-items:center;min-height:24px;padding:2px 9px;border-radius:8px;font-size:calc(var(--fs)*11.5px);font-weight:700;background:var(--hl);color:var(--ink);white-space:nowrap}
  .g-tag.ok{background:var(--ok-bg);color:var(--ok)}.g-tag[hidden]{display:none}body[data-theme="dark"] .g-tag{background:color-mix(in srgb,var(--hl) 60%,transparent)}
  .g-sw{display:flex;align-items:center;gap:12px;width:100%;min-height:56px;text-align:start;padding:6px 0}.g-sw small{display:block;line-height:1.45;margin-top:2px}
  .sw{width:52px;height:32px;border-radius:16px;background:var(--line);box-shadow:inset 0 0 0 1.5px var(--ink-2);position:relative;flex:none;transition:background .2s}
  .sw i{position:absolute;top:4px;inset-inline-start:4px;width:24px;height:24px;border-radius:50%;background:var(--paper);box-shadow:0 1px 3px rgba(0,0,0,.3);transition:inset-inline-start .2s}
  .g-sw[aria-checked="true"] .sw{background:var(--pri);box-shadow:none}.g-sw[aria-checked="true"] .sw i{inset-inline-start:24px;background:var(--on-pri)}
  .g-pzc{padding:4px 16px !important}.g-ifoot{flex:none;padding:10px 18px 26px;gap:8px}.g-rc1{display:inline-block;margin:3px 0;margin-inline-end:14px}
  /* hub + intro */
  .gh,.gi{display:flex;flex-direction:column;gap:8px}.gh-lead{margin:0 0 4px}.gi-h{margin:12px 0 2px;color:var(--ink-2);font-weight:700}
  .gh-c{display:flex;align-items:center;gap:12px;width:100%;min-height:88px;text-align:start}.gh-c.other{opacity:1}.gh-ill{width:96px;flex:none;border-radius:10px;background:var(--bg);padding:4px}
  .gh-ill svg{width:100%;height:auto;display:block}.gh-tx{display:flex;flex-direction:column;gap:2px}.gh-meta{display:flex;flex-wrap:wrap;gap:6px;align-items:center;margin-top:2px}
  .gh-st{display:inline-flex;gap:2px}.gh-s{width:16px;height:16px}.gh-s .s-on{fill:var(--gold,#E8A100)}.gh-s .s-off{fill:none;stroke:var(--ink-2);stroke-width:1.6;opacity:.6}
  .gi-ill{padding:8px !important}.g-ill{width:100%;height:auto;display:block}.gi-p{margin:0}.gi-other{display:flex;gap:8px;align-items:flex-start;margin:4px 0 0;padding:10px 12px;border-radius:12px;background:var(--hl-2)}
  .gi-steps{list-style:none;margin:0;padding:0;display:flex;flex-direction:column;gap:10px}.gi-steps li{display:flex;gap:10px;align-items:flex-start}
  .gi-n{width:28px;height:28px;flex:none;display:grid;place-items:center;border-radius:50%;background:var(--pri);color:var(--on-pri);font-weight:700;font-size:14px}
  .gi-sk{display:flex;flex-wrap:wrap;gap:6px}.gi-calm{margin-top:12px;padding:4px 16px !important}.gi-note{display:flex;gap:8px;align-items:flex-start;margin:8px 0 0;line-height:1.55}.gi-note .ic,.gi-other .ic{margin-top:2px;flex:none}
  body[data-dir="B"] .gi-n{border-radius:0;clip-path:polygon(30% 0,70% 0,100% 30%,100% 70%,70% 100%,30% 100%,0 70%,0 30%)}
  .i-ax{stroke:var(--ink);stroke-width:2.2;fill:none;stroke-linecap:round}.i-tk{stroke:var(--ink-2);stroke-width:1.5}.i-tx{fill:var(--ink-2);font:600 13px Inter;text-anchor:middle}.i-tx.i-l{text-anchor:start;fill:var(--ok);font-weight:700}
  .i-pole{stroke:var(--ink-2);stroke-width:2}.i-okf{fill:var(--ok)}.ic-car{fill:var(--pri)}.ic-win{fill:var(--paper)}.ic-wh{fill:var(--ink);stroke:var(--paper);stroke-width:2}
  .i-ln{stroke:var(--ink-2);stroke-width:4;stroke-linecap:round}.i-ln2{stroke:var(--ink-2);stroke-width:1.5}.i-bm{stroke:var(--gold,var(--ink));stroke-width:6;stroke-linecap:round}.i-ink{fill:var(--ink)}
  .i-pan{fill:var(--ink-2)}.i-pri{fill:var(--pri)}.i-x{fill:var(--on-pri);font:italic 700 14px "STIX Math",serif;text-anchor:middle}.i-coin{fill:var(--hl);stroke:color-mix(in srgb,var(--ink) 25%,transparent)}
  body[data-theme="dark"] .i-coin{fill:#E3C46B}
  .i-grid path{stroke:var(--line)}.i-ax2{stroke:var(--ink-2);stroke-width:1.4}.i-curve{fill:none;stroke:var(--pri);stroke-width:3;stroke-dasharray:7 6;stroke-linecap:round}.i-ring{fill:none;stroke:var(--ok);stroke-width:4}
  .i-card{fill:var(--paper);stroke:var(--line);stroke-width:1.5}.i-n{fill:var(--hl-2)}.i-badn{fill:var(--red)}.i-l{fill:var(--line)}.i-badl{fill:color-mix(in srgb,var(--red) 40%,transparent)}
  .i-uline{stroke:var(--red);stroke-width:2.5;stroke-dasharray:4 4}.i-lens{fill:none;stroke:var(--ink);stroke-width:3.5;stroke-linecap:round}
  /* result */
  .g-rtop{min-height:44px}.gr{display:flex;flex-direction:column;gap:10px}.gr-hero{display:flex;align-items:flex-end;justify-content:center;gap:2px;min-height:118px}
  .gr-stars{display:flex;gap:4px;align-items:flex-end}.gr-star{width:58px;height:58px}.gr-star:nth-child(2){width:76px;height:76px;margin-bottom:12px}
  .gr-star .s-on{fill:var(--gold,#F5B400)}.gr-star.on{overflow:visible;filter:drop-shadow(0 2px 6px color-mix(in srgb,var(--gold,#F5B400) 45%,transparent))}.gr-star .s-off{fill:none;stroke:var(--ink-2);stroke-width:1.6;opacity:.55}
  body[data-dir="C"] .gr-star .s-on,body[data-dir="C"] .gh-s .s-on{fill:var(--star-c)}.gr-comp{width:84px;flex:none;margin-inline-start:6px}
  .gr-t{text-align:center;margin:0}.gr-v{text-align:center;margin:0}.gr-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:8px}
  .gr-c{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;padding:12px 6px !important;text-align:center}body.fs-large .gr-grid{grid-template-columns:1fr}
  .gr-rule{display:flex;justify-content:space-between;align-items:center;gap:10px;padding:3px 0;flex-wrap:wrap}.gr-mini{display:inline-flex;gap:2px}
  .gr-chips{display:flex;flex-wrap:wrap;gap:6px;margin:8px 0 4px}.gr-prac{display:flex;gap:8px;align-items:flex-start;margin:6px 0 0;line-height:1.6}.gr-prac .ic{color:var(--pri);margin-top:3px}
  .gr-rc{line-height:2.1;margin-top:4px}
  /* G1 */
  .g1>*,.g3>*,.g8>*{flex-shrink:0}/* the body scrolls at 200% text instead of squeezing the scene */
  .g1{display:flex;flex-direction:column;gap:10px}.g1-road{width:100%;height:auto;display:block;margin-top:2px}
  .g1-rd{stroke:color-mix(in srgb,var(--ink) 14%,transparent);stroke-width:12;stroke-linecap:round}.g1-rdl{stroke:var(--paper);stroke-width:1.5;stroke-dasharray:6 6}
  .g1-cp{fill:var(--ink-2)}.g1-cp.on{fill:var(--ok)}.g1-pole{stroke:var(--ink-2);stroke-width:2}.g1-chk{fill:var(--ink)}.g1-chk2{fill:var(--paper)}
  .g1-me .ic-car{fill:var(--pri)}.g1-ghost{opacity:.55;transition:transform .5s linear}.g1-ghost .ic-car{fill:var(--ink-2)}.g1-ghost .ic-win{fill:var(--bg)}
  .g1-boost path{stroke:var(--gold,var(--pri));stroke-width:2.5;stroke-linecap:round}
  .g1-ask{display:flex;align-items:center;justify-content:center;gap:10px;flex-wrap:wrap;text-align:center;min-height:56px}.g1-v{font-size:calc(var(--fs)*30px);line-height:1.1}
  .g1-box{padding:6px 6px 8px !important}.g1-svg{width:100%;display:block;touch-action:none;cursor:grab;outline:none}.g1-svg.drag{cursor:grabbing}.g1-svg:focus-visible{outline:3px solid var(--pri);outline-offset:2px}
  .g1-ax{stroke:var(--ink);stroke-width:2.2;fill:none;stroke-linecap:round}.g1-mj{stroke:var(--ink);stroke-width:2}.g1-mn{stroke:var(--ink-2);stroke-width:1.2}.g1-lb{fill:var(--ink);font:600 14px Inter;text-anchor:middle}
  .g1-body{fill:var(--pri)}.g1-win{fill:var(--paper);opacity:.92}.g1-wh{fill:var(--ink);stroke:var(--paper);stroke-width:2}.g1-val{fill:var(--pri);font:700 13px Inter}
  .g1-ticks{transform-box:fill-box;transform-origin:center}.g1-pen{fill:var(--ok)}.g1-pen.near{fill:var(--gold,#D89A00)}.g1-pen.far{fill:var(--red)}.g1-fl{fill:var(--ink);font:700 12px Inter}
  .g1-scale{margin:2px 0 0;text-align:center}.g1-ctl{display:flex;align-items:center;justify-content:center;gap:10px}
  .g1-nb{width:56px !important;height:52px !important;box-shadow:inset 0 0 0 1.5px var(--line)}.g1-inl{flex:0 1 150px}
  .g1-in{width:100%;min-height:52px;border:0;border-radius:14px;background:var(--paper);color:var(--ink);box-shadow:inset 0 0 0 2px var(--line);font:600 calc(var(--fs)*20px) Inter;text-align:center;direction:ltr}
  .g1-in:focus{outline:none;box-shadow:inset 0 0 0 2.5px var(--pri)}body[data-dir="B"] .g1-in{border-radius:0;clip-path:polygon(10px 0,calc(100% - 10px) 0,100% 10px,100% calc(100% - 10px),calc(100% - 10px) 100%,10px 100%,0 calc(100% - 10px),0 10px)}
  body[data-dir="C"] .g1-in{border-radius:999px;background:var(--solid)}
  /* G3 */
  .g3{display:flex;flex-direction:column;gap:10px}.g3-goal{display:flex;flex-wrap:wrap;align-items:center;justify-content:center;gap:4px 8px;text-align:center}.g3-tg{font-size:calc(var(--fs)*24px)}
  .g3-box{padding:4px !important;overflow:hidden}.g3-svg{width:100%;display:block}
  .g3-land{fill:color-mix(in srgb,var(--ok) 40%,var(--paper))}.g3-grass{stroke:var(--ok);stroke-width:3}.g3-water{fill:color-mix(in srgb,var(--pri) 15%,var(--paper))}
  .g3-wave{stroke:color-mix(in srgb,var(--pri) 40%,transparent);fill:none;stroke-width:1.5;stroke-linecap:round}
  .g3-hull{fill:var(--ink)}.g3-rail{stroke:var(--gold,var(--pri));stroke-width:2}.g3-cab{fill:var(--paper);stroke:var(--ink);stroke-width:2}.g3-port{fill:var(--pri)}.g3-mast{stroke:var(--ink);stroke-width:2.5}.g3-flg{fill:var(--red)}
  .g3-dim{stroke:var(--ink-2);stroke-width:1.5;fill:none}.g3-dim.t{stroke:var(--pri);stroke-width:2.2}.g3-dl{font:700 11.5px Inter;fill:var(--ink-2);text-anchor:middle}.g3-dl.t{fill:var(--pri);font-size:13px}.g3-dbg{fill:var(--solid,var(--paper))}
  .g3-pk{fill:#D9AE62;stroke:#7A5420;stroke-width:1}.g3-pk.alt{fill:#C9963F}.g3-pk.over{fill:var(--red);stroke:var(--red)}.g3-pl{font:700 11px Inter;fill:var(--ink);text-anchor:middle}
  .g3-p{cursor:pointer;outline:none}.g3-p:focus-visible .g3-pk{stroke:var(--pri);stroke-width:3}.g3-hit{fill:transparent}.g3-gap{stroke:var(--red);stroke-width:2.2;stroke-dasharray:4 3;fill:none}.g3-crate{fill:#D9AE62;stroke:#7A5420;stroke-width:1.5}
  .g3-eq{display:flex;flex-wrap:wrap;justify-content:center;align-items:center;gap:4px 10px;min-height:52px;font-size:calc(var(--fs)*20px)}
  .g3-th{margin-top:2px}.g3-undo{min-height:48px;padding:0 10px;font-size:calc(var(--fs)*14px);gap:4px}
  .g3-tray{display:flex;flex-direction:column;gap:8px}.g3-row{display:flex;align-items:center;gap:8px}.g3-trk{flex:1;min-width:0}
  .g3-pb{display:flex;align-items:center;justify-content:center;height:52px;width:calc(var(--f)*100%);min-width:64px;border-radius:6px;color:#2A1E0C;font-size:calc(var(--fs)*16px);
    background:#D9AE62 repeating-linear-gradient(90deg,transparent 0 26px,rgba(90,60,20,.18) 26px 28px);box-shadow:inset 0 -4px 0 rgba(90,60,20,.25),inset 0 0 0 1px rgba(90,60,20,.35)}
  .g3-pb .math{color:#2A1E0C}.g3-pb:active{transform:scale(.97)}.g3-cut{box-shadow:inset 0 0 0 1.5px var(--line)}.g3-cut[disabled]{opacity:.3}.g3-empty{margin:4px 0;text-align:center}
  /* G8 */
  .g8{display:flex;flex-direction:column;gap:10px}.g8-q{display:flex;flex-direction:column;align-items:flex-start;gap:4px;padding-top:4px}.g8-q .h2{font-size:calc(var(--fs)*17px);line-height:1.7}
  .g8-sol{list-style:none;margin:0;padding:6px 8px !important;display:flex;flex-direction:column;min-height:64px}.g8-sol li{border-bottom:1px dashed var(--line)}.g8-sol li:last-child{border-bottom:0}
  .g8-ln{display:flex;align-items:center;gap:10px;width:100%;min-height:54px;padding:4px 6px;text-align:start;border-radius:10px;font-size:calc(var(--fs)*18px)}button.g8-ln:active{background:var(--hl-2)}
  .g8-n{width:26px;height:26px;flex:none;display:grid;place-items:center;border-radius:50%;font-size:12px;font-weight:700;background:var(--hl-2);color:var(--pri)}
  .g8-m{flex:1;min-width:0;overflow-x:auto;scrollbar-width:none;position:relative;padding:2px 0}.g8-m::-webkit-scrollbar{display:none}
  li.hit .g8-ln{background:var(--bad-bg);box-shadow:inset 0 0 0 2px var(--red)}li.hit .g8-n{background:var(--red);color:var(--paper)}li.okline .g8-n{background:var(--ok-bg);color:var(--ok)}
  li.struck .g8-m{opacity:.42}li.struck.hit .g8-m{opacity:.6}li.struck.hit .g8-m .math{position:relative}li.struck.hit .g8-m .math::after{content:"";position:absolute;left:-6px;right:-6px;top:50%;border-top:2.5px solid var(--red);transform:rotate(-5deg)}li.struck .g8-ln{box-shadow:none;background:none}
  li.fixed{border-bottom-style:solid}li.fixed .g8-ln{background:var(--ok-bg)}li.fixed .g8-n{background:var(--ok);color:var(--paper)}
  .g8-help{margin:0;min-height:18px}.g8-opts{display:flex;flex-direction:column;gap:8px}.g8-oh{margin:0}
  .g8-opt{min-height:56px;display:flex;align-items:center;justify-content:center;font-size:calc(var(--fs)*18px);width:100%}
  .g8-opt.wrong{box-shadow:inset 0 0 0 2px var(--red) !important;background:var(--bad-bg) !important;opacity:.85}.g8-opt[disabled]{pointer-events:none}
  body.fs-large .g-chips{max-width:40%}body.fs-large .g8-ln .math{white-space:normal}`;
  document.head.appendChild(css);
})();
