/* Round 2 data: the real Syrian curriculum index (docs/curriculum/g9|bac/LESSON_COVERAGE.csv) and full paths for both stages.
   Replaces round 1's illustrative outline. Progress values are a fixture for one student per stage; exam weights are
   ILLUSTRATIVE until D-011 (official mark distribution) is settled. Everything derived (readiness, priority, plan) is computed,
   never typed, so the screens can't contradict each other. Fixed clock for the prototype: 2026-12-10. */
(function () {
  const { t } = EM; const D = EM.data;
  const S = (id, kind, state, ar, en, extra = {}) => Object.assign({ id, kind, state, ar, en }, extra);
  const L = (ar) => ({ ar });
  D.today = new Date(2026, 11, 10);

  /* ---------- curriculum (unit → lessons). n = order inside the stage, id = curriculum id ---------- */
  D.curriculum = {
    g9: [
      { id: 'alg', ar: 'الجبر', en: 'Algebra', units: [
        { n: 1, id: 'G9-ALG-U01', ar: 'الأعداد الحقيقية والكسور', en: 'Real numbers & fractions', progress: 0.45, path: 'g9-alg-u01',
          lessons: ['طبيعة الأعداد', 'القواسم المشتركة لعددين صحيحين', 'كسور مختزلة', 'الجذر التربيعي لعدد موجب'] },
        { n: 2, id: 'G9-ALG-U02', ar: 'قوى الأعداد العادية والحساب بالرموز', en: 'Powers & symbolic calculation', progress: 0, lessons: ['قوة عدد عادي', 'النشر والتحليل', 'متطابقات شهيرة'] },
        { n: 3, id: 'G9-ALG-U03', ar: 'معادلات ومتراجحات', en: 'Equations & inequalities', progress: 0, lessons: ['معادلات الدرجة الأولى بمجهول واحد', 'خاصية الجداء الصفري', 'متراجحات الدرجة الأولى بمجهول واحد'] },
        { n: 4, id: 'G9-ALG-U04', ar: 'جمل المعادلات', en: 'Systems of equations', progress: 0, lessons: ['جملة معادلتين خطيتين بمجهولين', 'معادلة مستقيم', 'حل جملة معادلتين بيانيًا'] },
        { n: 5, id: 'G9-ALG-U05', ar: 'التابع', en: 'Functions', progress: 0, lessons: ['مفهوم التابع', 'طرائق تعريف التابع'] },
        { n: 6, id: 'G9-ALG-U06', ar: 'مبادئ الاحتمال والإحصاء', en: 'Probability & statistics', progress: 0, lessons: ['مفهوم الاحتمال', 'أحداث متنافية وأحداث متعاكسة', 'تجارب عشوائية مركبة', 'الربيعات'] } ] },
      { id: 'geo', ar: 'الهندسة', en: 'Geometry', units: [
        { n: 7, id: 'G9-GEO-U01', ar: 'النسب المثلثية لزاوية حادة', en: 'Trig ratios of an acute angle', progress: 0.1, path: 'g9-geo-u01',
          lessons: ['بعض خواص التناسب', 'النسب المثلثية لزاوية حادة', 'علاقتان مهمتان بين النسب المثلثية', 'نسب زوايا شهيرة'] },
        { n: 8, id: 'G9-GEO-U02', ar: 'مبرهنة النسب الثلاث', en: 'The three-ratio theorem', progress: 0, lessons: ['مبرهنة النسب الثلاث', 'عكس مبرهنة النسب الثلاث', 'التشابه'] },
        { n: 9, id: 'G9-GEO-U03', ar: 'الزوايا والمضلعات في الدائرة', en: 'Angles & polygons in a circle', progress: 0, lessons: ['زوايا محيطية وزوايا مركزية', 'الرباعي الدائري', 'المضلعات المنتظمة'] },
        { n: 10, id: 'G9-GEO-U04', ar: 'مجسمات ومقاطع', en: 'Solids & sections', progress: 0, lessons: ['تذكرة بالمجسمات', 'الكرة', 'مقاطع مجسمات'] } ] },
    ],
    bac: [
      { id: 'ana', ar: 'الجزء الأول: التحليل', en: 'Part 1: Analysis', units: [
        { n: 1, id: 'bac-1-u01', ar: 'المتتاليات والإثبات بالتدريج', en: 'Sequences & induction', progress: 0.7, weight: 5, lessons: ['عموميات عن المتتاليات', 'البرهان بالتدريج'] },
        { n: 2, id: 'bac-1-u02', ar: 'النهايات والاستمرار', en: 'Limits & continuity', progress: 0.62, weight: 12, path: 'bac-1-u02',
          lessons: ['نهاية تابع عند اللانهاية', 'نهاية تابع عند عدد حقيقي', 'العمليات على النهايات', 'مبرهنات المقارنة', 'نهاية تابع مركب', 'المقارب المائل', 'الاستمرار', 'التوابع المستمرة وحل المعادلات'] },
        { n: 3, id: 'bac-1-u03', ar: 'الاشتقاق', en: 'Derivatives', progress: 0.31, weight: 18, pre: 2, path: 'bac-1-u03',
          lessons: ['تعاريف (تذكرة)', 'مشتقات التوابع المألوفة (تذكرة)', 'تطبيقات الاشتقاق', 'اشتقاق تابع مركب', 'المشتقات من مراتب عليا'] },
        { n: 4, id: 'bac-1-u04', ar: 'نهاية متتالية', en: 'Limit of a sequence', progress: 0.45, weight: 6, pre: 1, lessons: ['نهاية متتالية: تذكرة', 'مبرهنات تخص النهايات', 'تقارب المتتاليات المطردة', 'متتاليات متجاورة'] },
        { n: 5, id: 'bac-1-u05', ar: 'التابع اللوغاريتمي النيبري', en: 'Natural logarithm', progress: 0.1, weight: 9, pre: 3, lessons: ['التابع اللوغاريتمي النيبري', 'لوغاريتم جداء', 'دراسة التابع ln', 'مشتق ln∘u', 'نهايات مهمة'] },
        { n: 6, id: 'bac-1-u06', ar: 'التابع الأسي', en: 'Exponential function', progress: 0.05, weight: 9, pre: 5, lessons: ['التابع الأسي النيبري', 'خواص التابع الأسي', 'دراسة التابع الأسي', 'نهايات مهمة', 'توابع من النمط aˣ', 'معادلات تفاضلية بسيطة'] },
        { n: 7, id: 'bac-1-u07', ar: 'التكامل والتوابع الأصلية', en: 'Integration & antiderivatives', progress: 0, weight: 10, pre: [5, 6], lessons: ['التوابع الأصلية', 'قواعد حساب التوابع الأصلية', 'التكامل المحدد وخواصه', 'التكامل وحساب المساحة'] } ] },
      { id: 'geo', ar: 'الجزء الثاني: الهندسة والجبر', en: 'Part 2: Geometry & algebra', units: [
        { n: 8, id: 'bac-2-u01', ar: 'الأشعة في الفراغ', en: 'Vectors in space', progress: 0.2, weight: 4, lessons: ['عموميات', 'الارتباط الخطي لثلاثة أشعة', 'المعلم في الفراغ', 'المسافة في الفراغ', 'مركز الأبعاد المتناسبة'] },
        { n: 9, id: 'bac-2-u02', ar: 'الجداء السلمي في الفراغ', en: 'Dot product in space', progress: 0.1, weight: 4, pre: 8, lessons: ['الجداء السلمي في المستوي (تذكرة)', 'الجداء السلمي في الفراغ', 'التعامد في الفراغ', 'المعادلة الديكارتية لمستوٍ'] },
        { n: 10, id: 'bac-2-u03', ar: 'المستقيمات والمستويات في الفراغ', en: 'Lines & planes in space', progress: 0, weight: 4, pre: 9, lessons: ['مراكز الأبعاد المتناسبة', 'التمثيلات الوسيطية', 'تقاطع مستقيمات ومستويات', 'تقاطع ثلاثة مستويات'] },
        { n: 11, id: 'bac-2-u04', ar: 'الأعداد العقدية', en: 'Complex numbers', progress: 0.2, weight: 8, lessons: ['مجموعة الأعداد العقدية', 'مرافق عدد عقدي', 'الشكل المثلثي', 'الطويلة والزاوية', 'الشكل الأسي', 'معادلات الدرجة الثانية'] },
        { n: 12, id: 'bac-2-u05', ar: 'تطبيقات العقدية في الهندسة', en: 'Complex numbers in geometry', progress: 0, weight: 3, pre: 11, lessons: ['تمثيل الأشعة بأعداد عقدية', 'استعمال العدد العقدي الممثل لشعاع', 'الكتابة العقدية للتحويلات'] },
        { n: 13, id: 'bac-2-u06', ar: 'التحليل التوافقي', en: 'Combinatorics', progress: 0.3, weight: 3, lessons: ['إنشاء قوائم', 'التوافيق', 'خواص التوافيق ومنشور ذي الحدين'] },
        { n: 14, id: 'bac-2-u07', ar: 'الاحتمالات', en: 'Probability', progress: 0.05, weight: 5, pre: 13, lessons: ['الاحتمالات المشروطة', 'المتحولات العشوائية', 'الاستقلال الاحتمالي', 'المتحولات الحدانية'] } ] },
    ],
  };
  const units = (stage) => D.curriculum[stage].flatMap((g) => g.units);
  D.units = units;

  /* ---------- derived Bac numbers (one source for home, map, plan and result) ---------- */
  D.readiness = () => Math.round(units('bac').reduce((s, u) => s + u.weight * u.progress, 0));
  /* what one finished station of the current unit adds, shown the same on every screen (review r3 M6) */
  D.readinessGain = () => { const u = units('bac').find((q) => q.n === D.path.bac.unit.n); return u ? Math.max(1, Math.round(u.weight * 0.05)) : 1; };
  D.pres = (u) => [].concat(u.pre || []); /* a unit may need several units first */
  D.unitReady = (u) => D.pres(u).every((n) => units('bac').find((q) => q.n === n).progress >= 0.6); /* every prerequisite at least 60% */
  D.priority = (u) => (D.unitReady(u) ? u.weight * (1 - u.progress) : 0);
  D.examDate = new Date(2027, 5, 5); /* the student sets it; prefilled with an approximate June date */
  D.daysLeft = () => Math.round((D.examDate - D.today) / 864e5);

  /* ---------- paths: stations by section (a section = one textbook lesson) ---------- */
  D.paths = {
    'g9-alg-u01': { unit: { n: 1, ar: 'الأعداد الحقيقية والكسور', en: 'Real numbers & fractions' }, sections: [
      { ar: 'طبيعة الأعداد', en: 'Kinds of numbers', ref: 'G9-ALG-U01-L01', stations: [
        S('a1', 'LEARN', 'MASTERED', 'الأعداد الطبيعية والصحيحة والعادية', 'Natural, whole & rational numbers'),
        S('a2', 'LEARN', 'MASTERED', 'الأعداد الحقيقية والأعداد غير العادية', 'Real & irrational numbers'),
        S('a3', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '9/10' }) ] },
      { ar: 'القواسم المشتركة لعددين صحيحين', en: 'Common divisors', ref: 'G9-ALG-U01-L02', stations: [
        S('a4', 'LEARN', 'COMPLETED', 'قواسم عدد صحيح', 'Divisors of an integer'),
        S('a5', 'LEARN', 'COMPLETED', 'القاسم المشترك الأكبر', 'Greatest common divisor'),
        S('a6', 'PRACTICE', 'COMPLETED', 'تدريب مختلط', 'Mixed practice'),
        S('a7', 'CHALLENGE', 'IN_PROGRESS', 'تحدّي القواسم', 'Divisors challenge', { progress: 0.5, minutes: 7 }),
        S('a8', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '8/10' }) ] },
      { ar: 'كسور مختزلة', en: 'Reduced fractions', ref: 'G9-ALG-U01-L03', stations: [
        S('a9', 'REVIEW', 'REVIEW_DUE', 'مراجعة: القاسم المشترك الأكبر', 'Review: GCD', { minutes: 3 }),
        S('a10', 'FIX', 'AVAILABLE', 'إصلاح: 5 أخطاء', 'Fix: 5 mistakes', { count: 5, minutes: 4 }),
        S('a11', 'LEARN', 'CURRENT', 'الكسر المختزل', 'The reduced fraction', { minutes: 6, progress: 0.4, go: 'lesson' }),
        S('a12', 'LEARN', 'AVAILABLE', 'الاختزال بخطوة واحدة', 'Reducing in one step', { minutes: 5 }),
        S('a13', 'GAME', 'LOCKED', 'سفينة الكسور', 'Fraction ship', { game: 'G3', why: { ar: 'تُفتح حين تصبح «الكسر المختزل» مألوفة لك.', en: 'Opens once “the reduced fraction” is familiar.' } }),
        S('a14', 'PRACTICE', 'LOCKED', 'تدريب: اختزال ومقارنة', 'Practice: reduce & compare'),
        S('a15', 'CHALLENGE', 'LOCKED', 'تحدّي الكسور', 'Fractions challenge'),
        S('a16', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Section quiz') ] },
      { ar: 'الجذر التربيعي لعدد موجب', en: 'Square root of a positive number', ref: 'G9-ALG-U01-L04', stations: [
        S('a17', 'LEARN', 'LOCKED', 'الجذر التربيعي', 'Square roots'),
        S('a18', 'LEARN', 'LOCKED', 'خواص الجذور', 'Properties of roots'),
        S('a19', 'GAME', 'LOCKED', 'سباق خط الأعداد', 'Number-line race', { game: 'G1' }),
        S('a20', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Section quiz'),
        S('a21', 'UNIT_TEST', 'LOCKED', 'اختبار الوحدة', 'Unit test'),
        S('a22', 'MILESTONE', 'LOCKED', 'نهاية الوحدة 1', 'End of unit 1') ] } ] },
    'g9-geo-u01': { unit: { n: 7, ar: 'النسب المثلثية لزاوية حادة', en: 'Trig ratios of an acute angle' }, sections: [
      { ar: 'بعض خواص التناسب', en: 'Properties of proportion', ref: 'G9-GEO-U01-L01', stations: [
        S('g1', 'LEARN', 'COMPLETED', 'التناسب في المثلث', 'Proportion in a triangle'),
        S('g2', 'LEARN', 'CURRENT', 'تكبير الشكل وتصغيره', 'Scaling a shape', { minutes: 6, go: 'ex', params: { type: 'geometry' } }),
        S('g3', 'PRACTICE', 'AVAILABLE', 'تدريب', 'Practice') ] },
      { ar: 'النسب المثلثية لزاوية حادة', en: 'Trig ratios', ref: 'G9-GEO-U01-L02', stations: [
        S('g4', 'LEARN', 'LOCKED', 'الجيب وجيب التمام والظل', 'Sine, cosine & tangent'),
        S('g5', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Section quiz') ] } ] },
    'bac-1-u03': { unit: { n: 3, ar: 'الاشتقاق', en: 'Derivatives' }, sections: [
      { ar: 'تعاريف ومشتقات مألوفة (تذكرة)', en: 'Definitions & usual derivatives', ref: 'bac-1-u03-l01/02', stations: [
        S('b1', 'LEARN', 'MASTERED', 'العدد المشتق والمماس', 'Derivative & tangent'),
        S('b2', 'LEARN', 'MASTERED', 'مشتقات التوابع المألوفة', 'Usual derivatives'),
        S('b3', 'PRACTICE', 'IN_PROGRESS', 'تدريب مختلط', 'Mixed practice', { progress: 0.6, minutes: 6 }),
        S('b4', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '7/8' }) ] },
      { ar: 'تطبيقات الاشتقاق', en: 'Applications of the derivative', ref: 'bac-1-u03-l03', stations: [
        S('b5', 'LEARN', 'COMPLETED', 'إشارة المشتق واطّراد التابع', 'Sign of f′ & monotonicity'),
        S('b6', 'REVIEW', 'REVIEW_DUE', 'مراجعة: النهايات عند اللانهاية', 'Review: limits at infinity', { minutes: 4 }),
        S('b7', 'FIX', 'AVAILABLE', 'إصلاح: إشارة المشتق', 'Fix: sign of the derivative', { count: 5, minutes: 5 }),
        S('b8', 'LEARN', 'CURRENT', 'جدول التغيرات', 'Table of variations', { minutes: 9, progress: 0, go: 'lesson' }),
        S('b9', 'LEARN', 'AVAILABLE', 'القيم الحدية المحلية', 'Local extrema', { minutes: 8 }),
        S('b10', 'GAME', 'AVAILABLE', 'مطاردة المنحنيات', 'Curve chase', { game: 'G4' }),
        S('b11', 'CHALLENGE', 'LOCKED', 'دراسة تابع كاملة', 'Full function study', { go: 'composite' }),
        S('b12', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Section quiz') ] },
      { ar: 'اشتقاق تابع مركب', en: 'Chain rule', ref: 'bac-1-u03-l04', stations: [
        S('b13', 'LEARN', 'LOCKED', 'مشتق التابع المركب', 'Derivative of a composite'),
        S('b14', 'PRACTICE', 'LOCKED', 'تدريب', 'Practice') ] },
      { ar: 'المشتقات من مراتب عليا', en: 'Higher-order derivatives', ref: 'bac-1-u03-l05', stations: [
        S('b15', 'LEARN', 'LOCKED', 'المشتق الثاني', 'Second derivative'),
        S('b16', 'UNIT_TEST', 'LOCKED', 'اختبار الوحدة', 'Unit test'),
        S('b17', 'MILESTONE', 'LOCKED', 'نهاية الوحدة 3', 'End of unit 3') ] } ] },
    'bac-1-u02': { unit: { n: 2, ar: 'النهايات والاستمرار', en: 'Limits & continuity' }, sections: [
      { ar: 'النهايات', en: 'Limits', ref: 'bac-1-u02-l01..06', stations: [
        S('c1', 'LEARN', 'MASTERED', 'نهاية تابع عند اللانهاية', 'Limit at infinity'),
        S('c2', 'LEARN', 'COMPLETED', 'العمليات على النهايات', 'Operations on limits'),
        S('c3', 'LEARN', 'COMPLETED', 'المقارب المائل', 'Oblique asymptote'),
        S('c4', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '6/8' }) ] },
      { ar: 'الاستمرار وحل المعادلات', en: 'Continuity & equations', ref: 'bac-1-u02-l07/08', stations: [
        S('c5', 'LEARN', 'COMPLETED', 'الاستمرار', 'Continuity'),
        S('c6', 'LEARN', 'AVAILABLE', 'مبرهنة القيم الوسطى', 'Intermediate value theorem'),
        S('c7', 'UNIT_TEST', 'AVAILABLE', 'اختبار الوحدة', 'Unit test') ] } ] },
  };
  D.unitPath = { g9: 'g9-alg-u01', bac: 'bac-1-u03' };
  /* round-1 screens read D.path[stage]; keep that pointing at the selected unit */
  D.path = { get g9() { return D.paths[D.unitPath.g9]; }, get bac() { return D.paths[D.unitPath.bac]; } };

  D.kinds.MOCK_EXAM = { ar: 'امتحان تجريبي', en: 'Mock exam', icon: 'flag' };
  D.stateNames = { LOCKED: ['مقفلة', 'Locked'], AVAILABLE: ['متاحة', 'Available'], CURRENT: ['التالية لك', 'Up next'], IN_PROGRESS: ['قيد التقدم', 'In progress'],
    COMPLETED: ['مكتملة', 'Completed'], MASTERED: ['متقنة', 'Mastered'], REVIEW_DUE: ['حان موعد مراجعتها', 'Review due'] };

  /* ---------- students ---------- */
  Object.assign(D.students.g9, { streak: 5, shields: 2, gems: 120, gemsToday: 15, xp: 1240, energy: 4 });
  Object.assign(D.students.bac, { rhythm: '3/5', gems: 85, gemsToday: 10, energy: 3, sessionsWeek: 5, minutes: 40 });
  Object.defineProperty(D.students.bac, 'readiness', { get: () => D.readiness() });
  Object.defineProperty(D.students.bac, 'examDays', { get: () => D.daysLeft() });
  D.students.bac.readinessDelta = 2;

  /* ---------- mistakes (the notebook and the FIX station share this list) ---------- */
  D.mistakes = {
    g9: [
      { id: 'm1', skill: ['اختزال الكسور', 'Reducing fractions'], q: '15/25', yours: '3/25', right: '3/5', misc: 'MISC-FRAC-01', miscAr: 'قسمة البسط وحده', miscEn: 'Divided only the top', status: 'open', when: 2 },
      { id: 'm2', skill: ['اختزال الكسور', 'Reducing fractions'], q: '12/20', yours: '8/16', right: '3/5', misc: 'MISC-FRAC-02', miscAr: 'طرح بدل القسمة', miscEn: 'Subtracted instead of dividing', status: 'open', when: 2 },
      { id: 'm3', skill: ['القاسم المشترك الأكبر', 'GCD'], q: 'gcd(18, 24)', yours: '3', right: '6', misc: 'MISC-GCD-01', miscAr: 'قاسم مشترك لا الأكبر', miscEn: 'A common divisor, not the greatest', status: 'open', when: 3, sure: true },
      { id: 'm4', skill: ['الأعداد الحقيقية', 'Real numbers'], q: '√2 ∈ ℚ ?', yours: ['صح', 'True'], right: ['خطأ', 'False'], misc: 'MISC-REAL-01', miscAr: 'كل جذر عدد عادي', miscEn: 'Every root is rational', status: 'open', when: 5 },
      { id: 'm5', skill: ['اختزال الكسور', 'Reducing fractions'], q: '14/21', yours: '7/21', right: '2/3', misc: 'MISC-FRAC-01', miscAr: 'قسمة البسط وحده', miscEn: 'Divided only the top', status: 'open', when: 1 },
      { id: 'm6', skill: ['قواسم عدد صحيح', 'Divisors'], q: [['t', 'قواسم', 'divisors of'], ['m', '12']], yours: '2, 3, 4, 6', right: '1, 2, 3, 4, 6, 12', misc: 'MISC-DIV-01', miscAr: 'نسيان 1 والعدد نفسه', miscEn: 'Forgot 1 and the number itself', status: 'fixed', when: 6 } ],
    bac: [
      { id: 'n1', skill: ['إشارة المشتق', 'Sign of f′'], q: [['t', 'إشارة', 'sign of'], ['m', 'f′(x) = (x − 1)(x + 3)'], ['t', 'على', 'on'], ['m', ']−3 , 1[']], yours: '+', right: '−', misc: 'MISC-SIGN-01', miscAr: 'أخذ إشارة عامل واحد (x + 3 > 0)', miscEn: 'Used one factor’s sign only (x + 3 > 0)', status: 'open', when: 1, sure: true },
      { id: 'n2', skill: ['القيم الحدية', 'Extrema'], q: [['m', 'f(x) = x³ − 3x'], ['t', '، احسب', '; find'], ['m', 'f(1)']], yours: '2', right: '−2', misc: 'MISC-SUB-01', miscAr: 'خطأ إشارة في التعويض', miscEn: 'Sign slip when substituting', status: 'open', when: 2 },
      { id: 'n3', skill: ['النهايات عند اللانهاية', 'Limits at ∞'], q: [['m', 'lim (2x² − x)/(x² + 1)'], ['t', 'عندما', 'as'], ['m', 'x → +∞']], yours: '+∞', right: '2', misc: 'MISC-LIM-01', miscAr: 'حذف المقام', miscEn: 'Ignored the denominator', status: 'open', when: 4 },
      { id: 'n4', skill: ['إشارة المشتق', 'Sign of f′'], q: [['t', 'إشارة', 'sign of'], ['m', 'f′(x) = 3x² − 3'], ['t', 'على', 'on'], ['m', ']−1 , 1[']], yours: '+', right: '−', misc: 'MISC-SIGN-02', miscAr: '3x² موجب دائمًا، فالكل موجب', miscEn: '3x² ≥ 0 so the whole is positive', status: 'open', when: 2 },
      { id: 'n5', skill: ['مشتقات مألوفة', 'Usual derivatives'], q: '(1/x)′', yours: 'ln x', right: '−1/x²', misc: 'MISC-DER-01', miscAr: 'خلط المشتق بالأصلي', miscEn: 'Mixed derivative and antiderivative', status: 'open', when: 6 },
      { id: 'n6', skill: ['الاستمرار', 'Continuity'], q: [['t', 'شروط مبرهنة القيم الوسطى', 'IVT conditions']], yours: 'f(a)·f(b) < 0', right: ['مستمر، و f(a)·f(b) < 0', 'continuous, and f(a)·f(b) < 0'], misc: 'MISC-IVT-01', miscAr: 'نسيان شرط الاستمرار', miscEn: 'Forgot continuity', status: 'fixed', when: 8 } ],
  };

  /* a FIX station's count is the open mistakes it fixes, read from the notebook, never typed by hand (review r3 minor 9) */
  Object.values(D.paths).forEach((P) => (P.sections || []).forEach((sec) => (sec.stations || []).forEach((st) => {
    /* §5.1: a FIX station appears at 5 or more open mistakes; it fixes all of them */
    const fx = (stg) => D.mistakes[stg].filter((k) => k.status === 'open').length;
    if (st.id === 'b7' || st.id === 'a10') { const n = fx(st.id === 'b7' ? 'bac' : 'g9'); st.count = n; st.ar = `إصلاح: ${n} أخطاء`; st.en = `Fix: ${n} mistakes`; if (n < 5) st.state = 'LOCKED'; } })));
  D.students.g9.gemsWeek = 62; D.students.bac.gemsWeek = 48;
  D.GEM_MISSION = 5; /* one daily mission = +5 gems (§10; the shop shows the same rule) */
  if (!D.students.bac.week) D.students.bac.week = [1, 1, 0, 1, 0, 0, 0]; /* three sessions so far, matching the 3/5 rhythm */
  /* ---------- spaced review (FSRS-like due list; days from today; retention = predicted recall now) ---------- */
  D.reviews = {
    g9: [['القاسم المشترك الأكبر', 'GCD', 0, 0.78], ['الأعداد غير العادية', 'Irrational numbers', 0, 0.83], ['قواسم عدد صحيح', 'Divisors', -2, 0.71], ['الأعداد الطبيعية والصحيحة', 'Whole numbers', 3, 0.93], ['الكسر المختزل', 'Reduced fractions', 6, 0.95]],
    bac: [['النهايات عند اللانهاية', 'Limits at ∞', 0, 0.74], ['المقارب المائل', 'Oblique asymptote', -1, 0.69], ['مشتقات التوابع المألوفة', 'Usual derivatives', 0, 0.81], ['الاستمرار', 'Continuity', 2, 0.9], ['البرهان بالتدريج', 'Induction', 5, 0.93]],
  };
})();
