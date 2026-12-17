/* EN.MATH L3 · prototype fixture.
   Curriculum outline from core/data/G9CatalogData.kt (2025-26) and BacSourceData.kt (2023-24); items are the project's
   DRAFT items (debug assets, BAC_ORIGINAL_PRACTICE_DRAFTS.json, L1 MATH_CHECK.csv). Illustrative, not published content.
   Reference students per L1-20: نور (G9) and سامي (BAC, exam Thu 20 May 2027, 163 days from the reference day). */
(function () {
  const S = (id, kind, state, ar, en, x = {}) => Object.assign({ id, kind, state, ar, en }, x);
  EM.data = {
    students: {
      g9: { name: { ar: 'نور', en: 'Nour' }, xp: 1240, level: 7, gems: 120, streak: 5, shields: 2, week: [1, 1, 1, 1, 1, 0, 0], dailyGoal: 3, dailyDone: 2, minutes: 15, skills: { mastered: 1, proficient: 2, familiar: 1, started: 2, none: 16 } },
      bac: { name: { ar: 'سامي', en: 'Sami' }, xp: 3980, level: 14, gems: 85, rhythm: [4, 5], examDays: 163, examDate: { ar: 'الخميس 20 أيار 2027', en: 'Thu 20 May 2027' }, readiness: 38, readinessDelta: 6, minutes: 45 },
    },
    curriculum: {
      g9: [
        { id: 'alg', ar: 'الجبر', en: 'Algebra', units: [
          { n: 1, ar: 'الأعداد والكسور', en: 'Numbers & fractions', p: 0.55, lessons: [['طبيعة الأعداد', 'Kinds of numbers', 4], ['القواسم المشتركة لعددين صحيحين', 'Common divisors of two integers', 3], ['كسور مختزلة', 'Reduced fractions', 1], ['الجذر التربيعي لعدد موجب', 'Square root of a positive number', 0]] },
          { n: 2, ar: 'قوى الأعداد العادية والحساب بالرموز', en: 'Powers & symbolic calculation', p: 0.1, lessons: [['قوة عدد عادي', 'Power of a rational number', 1], ['النشر والتحليل', 'Expanding & factoring', 0], ['متطابقات شهيرة', 'Notable identities', 0]] },
          { n: 3, ar: 'معادلات ومتراجحات', en: 'Equations & inequalities', p: 0, lessons: [['معادلات الدرجة الأولى بمجهول واحد', 'Linear equations in one unknown', 0], ['خاصية الجداء الصفري', 'Zero-product property', 0], ['متراجحات الدرجة الأولى', 'Linear inequalities', 0]] },
          { n: 4, ar: 'جمل المعادلات', en: 'Systems of equations', p: 0, lessons: [['جملة معادلتين خطيتين', 'Two linear equations', 0], ['معادلة مستقيم', 'Equation of a line', 0], ['الحل البياني', 'Graphical solution', 0]] },
          { n: 5, ar: 'التابع', en: 'Functions', p: 0, lessons: [['مفهوم التابع', 'The idea of a function', 0], ['طرائق تعريف التابع', 'Ways to define a function', 0]] },
          { n: 6, ar: 'مبادئ الاحتمال والإحصاء', en: 'Probability & statistics', p: 0, soon: true, lessons: [['مفهوم الاحتمال', 'Probability', 0], ['أحداث متنافية ومتعاكسة', 'Exclusive & complementary events', 0], ['تجارب عشوائية مركبة', 'Compound experiments', 0], ['الربيعات', 'Quartiles', 0]] },
        ] },
        { id: 'geo', ar: 'الهندسة', en: 'Geometry', units: [
          { n: 1, ar: 'النسب المثلثية لزاوية حادة', en: 'Trigonometric ratios', p: 0.2, lessons: [['الجيب والتجيب والظل', 'Sine, cosine, tangent', 1], ['علاقات بين النسب', 'Relations between ratios', 0]] },
          { n: 2, ar: 'مبرهنة النسب الثلاث', en: 'Three-ratio theorem', p: 0, lessons: [['المبرهنة', 'The theorem', 0], ['عكس المبرهنة', 'Its converse', 0], ['التشابه', 'Similarity', 0]] },
          { n: 3, ar: 'الزوايا والمضلعات في الدائرة', en: 'Angles & polygons in a circle', p: 0, lessons: [['زوايا محيطية ومركزية', 'Inscribed & central angles', 0], ['الرباعي الدائري', 'Cyclic quadrilateral', 0], ['المضلعات المنتظمة', 'Regular polygons', 0]] },
          { n: 4, ar: 'مجسمات ومقاطع', en: 'Solids & sections', p: 0, soon: true, lessons: [['الكرة', 'The sphere', 0], ['مقاطع مجسمات', 'Sections of solids', 0]] },
        ] },
      ],
      bac: [
        { id: 'p1', ar: 'الجزء الأول: التحليل', en: 'Part 1: Analysis', units: [
          { n: 1, ar: 'المتتاليات والإثبات بالتدريج', en: 'Sequences & induction', p: 0.45, w: 10, lessons: [['الإثبات بالتدريج', 'Proof by induction', 3], ['المتتاليات الحسابية والهندسية', 'Arithmetic & geometric sequences', 2]] },
          { n: 2, ar: 'التوابع: النهايات والاستمرار', en: 'Functions: limits & continuity', p: 0.62, w: 12, lessons: [['نهاية تابع عند اللانهاية', 'Limit at infinity', 4], ['نهاية تابع عند عدد حقيقي', 'Limit at a real number', 2], ['العمليات على النهايات', 'Operations on limits', 1], ['مبرهنات المقارنة', 'Comparison theorems', 1], ['نهاية تابع مركب', 'Limit of a composite', 0], ['المقارب المائل', 'Oblique asymptote', 0], ['الاستمرار', 'Continuity', 0], ['التوابع المستمرة وحل المعادلات', 'Continuous functions & equations', 0]] },
          { n: 3, ar: 'الاشتقاق', en: 'Derivatives', p: 0.31, w: 18, lessons: [['العدد المشتق والمماس', 'Derivative & tangent', 3], ['قواعد الاشتقاق', 'Derivative rules', 2], ['دراسة التغيرات', 'Variations', 1], ['القيم الحدية', 'Extrema', 0]] },
          { n: 4, ar: 'نهاية متتالية', en: 'Limit of a sequence', p: 0.2, w: 8, pre: 1, lessons: [['متتالية متقاربة', 'Convergent sequences', 1], ['مبرهنات التقارب', 'Convergence theorems', 0]] },
          { n: 5, ar: 'التابع اللوغاريتمي النيبري', en: 'Natural logarithm', p: 0.1, w: 14, pre: 3, lessons: [['تعريف ln وخواصه', 'ln and its properties', 1], ['دراسة التابع ln', 'Studying ln', 0]] },
          { n: 6, ar: 'التابع الأسي', en: 'Exponential function', p: 0, w: 12, pre: 5, lessons: [['التابع exp', 'The exp function', 0], ['معادلات تفاضلية بسيطة', 'Simple differential equations', 0]] },
          { n: 7, ar: 'التكامل والتوابع الأصلية', en: 'Integration & antiderivatives', p: 0, w: 14, pre: 3, lessons: [['التوابع الأصلية', 'Antiderivatives', 0], ['التكامل المحدد', 'Definite integral', 0], ['حساب المساحات', 'Areas', 0]] },
        ] },
        { id: 'p2', ar: 'الجزء الثاني: الجبر والهندسة', en: 'Part 2: Algebra & geometry', units: [
          { n: 8, ar: 'الأشعة في الفراغ', en: 'Vectors in space', p: 0.15, w: 6, lessons: [['الأشعة', 'Vectors', 1]] },
          { n: 9, ar: 'الجداء السلمي في الفراغ', en: 'Dot product in space', p: 0, w: 6, lessons: [['الجداء السلمي', 'Dot product', 0]] },
          { n: 10, ar: 'المستقيمات والمستويات', en: 'Lines & planes', p: 0, w: 8, lessons: [['معادلات المستوي', 'Plane equations', 0]] },
          { n: 11, ar: 'الأعداد العقدية', en: 'Complex numbers', p: 0.2, w: 10, lessons: [['الشكل الجبري', 'Algebraic form', 1], ['الطويلة والعمدة', 'Modulus & argument', 0]] },
          { n: 12, ar: 'تطبيقات العقدية في الهندسة', en: 'Complex numbers in geometry', p: 0, w: 6, soon: true, lessons: [['التحويلات', 'Transformations', 0]] },
          { n: 13, ar: 'التحليل التوافقي', en: 'Combinatorics', p: 0.05, w: 4, lessons: [['التباديل والتوافيق', 'Permutations & combinations', 0]] },
          { n: 14, ar: 'الاحتمالات', en: 'Probability', p: 0.05, w: 8, lessons: [['الاحتمال الشرطي', 'Conditional probability', 1], ['المتحولات العشوائية', 'Random variables', 0], ['الحدانية', 'Binomial law', 0]] },
        ] },
      ],
    },
    /* the path around "today": one unit, sections = the unit's lessons (أبحاث) */
    path: {
      g9: { unit: { n: 1, ar: 'الأعداد والكسور', en: 'Numbers & fractions' }, sections: [
        { ar: 'طبيعة الأعداد', en: 'Kinds of numbers', stations: [
          S('g1', 'LEARN', 'MASTERED', 'الأعداد الطبيعية والصحيحة', 'Natural & whole numbers', { min: 5 }),
          S('g2', 'LEARN', 'COMPLETED', 'الأعداد العادية والعشرية', 'Rationals & decimals', { min: 6 }),
          S('g3', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '8/10', min: 6 }) ] },
        { ar: 'القواسم المشتركة', en: 'Common divisors', stations: [
          S('g4', 'LEARN', 'COMPLETED', 'القاسم المشترك الأكبر', 'Greatest common divisor', { min: 7 }),
          S('g5', 'REVIEW', 'REVIEW_DUE', 'مراجعة: القواسم', 'Review: divisors', { min: 4 }),
          S('g6', 'GAME', 'COMPLETED', 'سباق خط الأعداد', 'Number-line race', { min: 5, game: 'g1' }) ] },
        { ar: 'كسور مختزلة', en: 'Reduced fractions', stations: [
          S('g7', 'LEARN', 'CURRENT', 'اختزال الكسر', 'Reducing a fraction', { min: 6, progress: 0.4 }),
          S('g8', 'PRACTICE', 'AVAILABLE', 'مقارنة الكسور وجمعها', 'Comparing & adding fractions', { min: 7 }),
          S('g9', 'GAME', 'LOCKED', 'سفينة الكسور', 'Fraction ship', { min: 5, game: 'g3', why: { ar: 'تُفتح بعد «اختزال الكسر»، لأن اللعبة تبني الجسر بكسور متكافئة.', en: 'Opens after "Reducing a fraction": the game builds bridges from equivalent fractions.' } }),
          S('g10', 'CHALLENGE', 'LOCKED', 'تحدّي الكسور', 'Fractions challenge', { min: 8, why: { ar: 'يُفتح بعد إكمال محطتي التدريب في هذا البحث.', en: 'Opens after both practice stations in this lesson.' } }),
          S('g11', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Lesson quiz', { min: 8 }) ] },
        { ar: 'الجذر التربيعي', en: 'Square roots', stations: [
          S('g12', 'LEARN', 'LOCKED', 'الجذر التربيعي لعدد موجب', 'Square root of a positive number', { min: 7 }),
          S('g13', 'UNIT_TEST', 'LOCKED', 'اختبار الوحدة', 'Unit test', { min: 15 }),
          S('g14', 'MILESTONE', 'LOCKED', 'نهاية الوحدة الأولى', 'End of unit 1') ] } ] },
      bac: { unit: { n: 2, ar: 'التوابع: النهايات والاستمرار', en: 'Limits & continuity' }, sections: [
        { ar: 'نهاية تابع عند اللانهاية', en: 'Limits at infinity', stations: [
          S('b1', 'LEARN', 'MASTERED', 'سلوك التابع عند ±∞', 'Behaviour at ±∞', { min: 8 }),
          S('b2', 'LEARN', 'COMPLETED', 'المقارب الأفقي', 'Horizontal asymptote', { min: 9 }),
          S('b3', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '7/8', min: 8 }) ] },
        { ar: 'نهاية تابع عند عدد حقيقي', en: 'Limits at a real number', stations: [
          S('b4', 'FIX', 'AVAILABLE', 'إصلاح: حالات عدم التعيين', 'Fix: indeterminate forms', { min: 6, count: 5 }),
          S('b5', 'LEARN', 'CURRENT', 'إزالة عدم التعيين 0/0', 'Removing 0/0', { min: 10, progress: 0, gain: 2 }),
          S('b6', 'PRACTICE', 'AVAILABLE', 'تدريب: النهايات من اليمين واليسار', 'Practice: one-sided limits', { min: 9 }),
          S('b7', 'GAME', 'AVAILABLE', 'مطابقة الرسم', 'Graph match', { min: 6, game: 'g9' }) ] },
        { ar: 'العمليات ومبرهنات المقارنة', en: 'Operations & comparison', stations: [
          S('b8', 'LEARN', 'LOCKED', 'العمليات على النهايات', 'Operations on limits', { min: 10, why: { ar: 'يُفتح بعد «إزالة عدم التعيين 0/0». يمكنك تخطيه باختبار التخطي.', en: 'Opens after "Removing 0/0". You can skip ahead with a test-out.' } }),
          S('b9', 'CHALLENGE', 'LOCKED', 'تحدٍّ: مبرهنة الإحاطة', 'Challenge: squeeze theorem', { min: 12 }),
          S('b10', 'UNIT_TEST', 'LOCKED', 'اختبار الوحدة', 'Unit test', { min: 25 }) ] },
        { ar: 'الاستمرار', en: 'Continuity', stations: [
          S('b11', 'LEARN', 'LOCKED', 'التابع المستمر', 'Continuous functions', { min: 10 }),
          S('b12', 'MILESTONE', 'LOCKED', 'نهاية الوحدة', 'End of unit') ] } ] },
    },
    kinds: {
      LEARN: { ar: 'تعلّم', en: 'Learn' }, PRACTICE: { ar: 'تدريب', en: 'Practice' }, CHALLENGE: { ar: 'تحدٍّ', en: 'Challenge' },
      FIX: { ar: 'إصلاح', en: 'Fix' }, REVIEW: { ar: 'مراجعة', en: 'Review' }, QUIZ: { ar: 'اختبار قصير', en: 'Quiz' },
      UNIT_TEST: { ar: 'اختبار الوحدة', en: 'Unit test' }, GAME: { ar: 'لعبة', en: 'Game' }, MILESTONE: { ar: 'معلَم', en: 'Milestone' }, MOCK_EXAM: { ar: 'امتحان تجريبي', en: 'Mock exam' },
    },
    stateNames: { LOCKED: { ar: 'مقفلة', en: 'Locked' }, AVAILABLE: { ar: 'متاحة', en: 'Available' }, CURRENT: { ar: 'الحالية', en: 'Current' }, COMPLETED: { ar: 'مكتملة', en: 'Completed' }, MASTERED: { ar: 'متقنة', en: 'Mastered' }, REVIEW_DUE: { ar: 'مستحقة للمراجعة', en: 'Review due' } },
    quests: {
      g9: [{ ar: 'أكمل محطة', en: 'Finish a station', done: 1, of: 1, icon: 'check' }, { ar: 'أصلح خطأين', en: 'Fix two mistakes', done: 1, of: 2, icon: 'wrench' }, { ar: 'راجع مهارة مستحقة', en: 'Review a due skill', done: 0, of: 1, icon: 'refresh' }],
      bac: [{ ar: 'أكمل محطة', en: 'Finish a station', done: 0, of: 1, icon: 'check' }, { ar: 'أصلح 3 أخطاء', en: 'Fix 3 mistakes', done: 2, of: 3, icon: 'wrench' }, { ar: 'جلسة تركيز 25 دقيقة', en: '25-min focus session', done: 1, of: 1, icon: 'focus' }],
    },
    /* mistakes notebook (unfixed first) */
    mistakes: {
      g9: [
        { id: 'm1', skill: { ar: 'جمع الكسور', en: 'Adding fractions' }, q: '\\frac{2}{3}+\\frac{1}{4}', mine: '\\frac{3}{7}', right: '\\frac{11}{12}', why: { ar: 'جمعتَ البسطين والمقامين معًا. نوحّد المقامات أولًا: 8/12 + 3/12.', en: 'You added tops and bottoms. Use a common denominator first: 8/12 + 3/12.' }, when: { ar: 'أمس', en: 'Yesterday' }, sure: true, fixed: false },
        { id: 'm2', skill: { ar: 'الجذور', en: 'Square roots' }, q: '\\sqrt{9+16}', mine: '7', right: '5', why: { ar: 'الجذر لا يتوزع على الجمع: √25 = 5 بينما 3 + 4 = 7.', en: 'A root does not split over a sum: √25 = 5 while 3 + 4 = 7.' }, when: { ar: 'قبل 3 أيام', en: '3 days ago' }, sure: false, fixed: false },
        { id: 'm3', skill: { ar: 'المتطابقات الشهيرة', en: 'Notable identities' }, q: '(x-2)^{2}', mine: 'x^{2}-4', right: 'x^{2}-4x+4', why: { ar: 'نسيتَ الحد الأوسط −2·2·x.', en: 'The middle term −2·2·x is missing.' }, when: { ar: 'الأسبوع الماضي', en: 'Last week' }, sure: true, fixed: true },
      ],
      bac: [
        { id: 'm4', skill: { ar: 'عدم التعيين 0/0', en: 'Indeterminate 0/0' }, q: '\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}', mine: '0', right: '4', why: { ar: 'التعويض المباشر يعطي 0/0، وهي حالة عدم تعيين وليست صفرًا. نحلّل: (x−2)(x+2)/(x−2) = x+2.', en: 'Direct substitution gives 0/0, an indeterminate form, not zero. Factor: (x−2)(x+2)/(x−2) = x+2.' }, when: { ar: 'اليوم', en: 'Today' }, sure: true, fixed: false },
        { id: 'm5', skill: { ar: 'قواعد الاشتقاق', en: 'Derivative rules' }, q: "f(x)=x^{3}+2x,\\ f'(2)", mine: '10', right: '14', why: { ar: 'f′(x) = 3x² + 2، إذن f′(2) = 12 + 2 = 14. يبدو أنك اشتققت x³ إلى 2x².', en: "f′(x) = 3x² + 2, so f′(2) = 12 + 2 = 14. It looks like x³ became 2x²." }, when: { ar: 'أمس', en: 'Yesterday' }, sure: false, fixed: false },
        { id: 'm6', skill: { ar: 'إشارة المشتق', en: 'Sign of the derivative' }, q: "f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}", mine: '−', right: '+', why: { ar: 'على ]1, +∞[ العاملان موجبان والمقام مربع موجب، فالإشارة +.', en: 'On ]1, +∞[ both factors are positive and the denominator is a square, so the sign is +.' }, when: { ar: 'قبل يومين', en: '2 days ago' }, sure: true, fixed: false },
        { id: 'm7', skill: { ar: 'الاحتمال الشرطي', en: 'Conditional probability' }, q: 'P(A|B),\\ P(A\\cap B)=\\frac{1}{4},\\ P(B)=\\frac{1}{2}', mine: '\\frac{1}{8}', right: '\\frac{1}{2}', why: { ar: 'P(A|B) = P(A∩B) ÷ P(B) وليست جداءهما.', en: 'P(A|B) = P(A∩B) ÷ P(B), not their product.' }, when: { ar: 'الأسبوع الماضي', en: 'Last week' }, sure: false, fixed: true },
      ],
    },
    /* skill mosaic per unit: mastery 0..4 */
    skills: {
      g9: [{ u: { ar: 'الأعداد والكسور', en: 'Numbers & fractions' }, s: [4, 3, 3, 2, 1, 1, 0, 0] }, { u: { ar: 'القوى والحساب بالرموز', en: 'Powers' }, s: [1, 0, 0, 0, 0, 0] }, { u: { ar: 'معادلات ومتراجحات', en: 'Equations' }, s: [0, 0, 0, 0, 0, 0] }, { u: { ar: 'النسب المثلثية', en: 'Trig ratios' }, s: [1, 0, 0, 0] }],
      bac: [{ u: { ar: 'المتتاليات', en: 'Sequences' }, w: 10, s: [3, 3, 2, 1, 0, 0] }, { u: { ar: 'النهايات والاستمرار', en: 'Limits' }, w: 12, s: [4, 3, 3, 2, 2, 1, 0, 0] }, { u: { ar: 'الاشتقاق', en: 'Derivatives' }, w: 18, weak: [3, 4], s: [3, 2, 2, 1, 1, 0, 0, 0] }, { u: { ar: 'اللوغاريتم', en: 'Logarithm' }, w: 14, s: [1, 0, 0, 0, 0, 0] }, { u: { ar: 'التكامل', en: 'Integration' }, w: 14, s: [0, 0, 0, 0, 0, 0] }, { u: { ar: 'العقدية', en: 'Complex numbers' }, w: 10, s: [2, 1, 0, 0, 0] }],
    },
    achievements: [
      { id: 'a1', icon: 'wrench', ar: 'مصلح الأخطاء', en: 'Mistake fixer', d: { ar: 'أصلحت 50 خطأ', en: 'Fixed 50 mistakes' }, p: [34, 50] },
      { id: 'a2', icon: 'star', ar: 'أول إتقان', en: 'First mastery', d: { ar: 'أتقنت مهارة كاملة', en: 'Mastered a whole skill' }, done: true, date: { ar: '2 كانون الأول', en: 'Dec 2' } },
      { id: 'a3', icon: 'flame', ar: 'أسبوع كامل', en: 'Full week', d: { ar: 'سبعة أيام دراسة متتالية', en: 'Seven study days in a row' }, p: [5, 7] },
      { id: 'a4', icon: 'focus', ar: 'ساعة تركيز', en: 'Focus hour', d: { ar: '60 دقيقة تركيز في يوم', en: '60 focus minutes in a day' }, done: true, date: { ar: '28 تشرين الثاني', en: 'Nov 28' } },
      { id: 'a5', icon: 'crown', ar: 'وحدة متقنة', en: 'Unit mastered', d: { ar: 'أتقنت وحدة الكسور', en: 'Mastered the fractions unit' }, p: [1, 8] },
      { id: 'a6', icon: 'refresh', ar: 'ذاكرة طويلة', en: 'Long memory', d: { ar: '20 مراجعة في وقتها', en: '20 reviews on time' }, p: [12, 20] },
      { id: 'a7', icon: 'clipcheck', ar: 'أول امتحان تجريبي', en: 'First mock exam', d: { ar: 'أنهيت امتحانًا تجريبيًا كاملًا', en: 'Finished a full mock exam' }, bac: true, done: true, date: { ar: '5 كانون الأول', en: 'Dec 5' } },
      { id: 'a8', icon: 'bolt', ar: 'من المحاولة الأولى', en: 'First try', d: { ar: '10 إجابات صحيحة متتالية من أول مرة', en: '10 first-try answers in a row' }, p: [6, 10] },
    ],
    shop: [
      { id: 'zawiya', cat: 'cmp', ar: 'زاوية', en: 'Zawiya', price: 0 }, { id: 'najma', cat: 'cmp', ar: 'نجمة', en: 'Najma', price: 0 }, { id: 'nuqta', cat: 'cmp', ar: 'نقطة', en: 'Nuqta', price: 0 },
      { id: 'saffron', cat: 'color', ar: 'زعفران', en: 'Saffron', price: 50 }, { id: 'coral', cat: 'color', ar: 'مرجان', en: 'Coral', price: 50 }, { id: 'rose', cat: 'color', ar: 'ورد', en: 'Rose', price: 50 }, { id: 'sky', cat: 'color', ar: 'سماء', en: 'Sky', price: 50 }, { id: 'mint', cat: 'color', ar: 'نعناع', en: 'Mint', price: 0 }, { id: 'indigo', cat: 'color', ar: 'نيلي', en: 'Indigo', price: 0 },
      { id: 'glasses', cat: 'acc', price: 60 }, { id: 'cap', cat: 'acc', price: 120 }, { id: 'headphones', cat: 'acc', price: 80 }, { id: 'scarf', cat: 'acc', price: 70 }, { id: 'pin', cat: 'acc', price: 40 },
      { id: 'th-paper', cat: 'theme', ar: 'مسار الورق', en: 'Paper path', price: 0, sw: ['#F6F4EE', '#0B7A66'] }, { id: 'th-dusk', cat: 'theme', ar: 'مسار الغسق', en: 'Dusk path', price: 150, sw: ['#2A2140', '#F5B13D'] }, { id: 'th-sea', cat: 'theme', ar: 'مسار البحر', en: 'Sea path', price: 150, sw: ['#E6F3F8', '#1C6E8C'] }, { id: 'th-olive', cat: 'theme', ar: 'مسار الزيتون', en: 'Olive path', price: 150, sw: ['#F1F0E4', '#5C6B2E'] },
      { id: 'shield', cat: 'util', ar: 'درع السلسلة', en: 'Streak shield', price: 60 },
    ],
    ledger: [
      { ar: 'إتقان «الأعداد الطبيعية»', en: 'Mastered "Natural numbers"', v: 20, when: { ar: 'اليوم', en: 'Today' } },
      { ar: 'محطة «الأعداد العادية»', en: 'Station "Rationals"', v: 10, when: { ar: 'اليوم', en: 'Today' } },
      { ar: 'شارة النجمة', en: 'Star pin', v: -40, when: { ar: 'أمس', en: 'Yesterday' } },
      { ar: 'مراجعة الأسبوع', en: 'Weekly review', v: 15, when: { ar: 'السبت', en: 'Sat' } },
      { ar: 'تدريب مختلط', en: 'Mixed practice', v: 5, when: { ar: 'الجمعة', en: 'Fri' } },
    ],
    week: { days: [{ ar: 'سبت', en: 'Sat' }, { ar: 'أحد', en: 'Sun' }, { ar: 'اثنين', en: 'Mon' }, { ar: 'ثلاثاء', en: 'Tue' }, { ar: 'أربعاء', en: 'Wed' }, { ar: 'خميس', en: 'Thu' }, { ar: 'جمعة', en: 'Fri' }], today: 3, minutes: { g9: [18, 25, 12, 15, 0, 0, 0], bac: [52, 40, 65, 38, 0, 0, 0] } },
    exams: [
      { ar: 'امتحان تجريبي 1', en: 'Mock exam 1', score: 128, of: 200, date: { ar: '5 كانون الأول', en: 'Dec 5' } },
      { ar: 'امتحان تجريبي 2', en: 'Mock exam 2', score: 141, of: 200, date: { ar: '11 كانون الأول', en: 'Dec 11' } },
    ],
  };
  EM.data.meDot = false;
})();
