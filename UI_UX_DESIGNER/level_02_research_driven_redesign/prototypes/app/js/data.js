/* One fixture for the whole prototype: the curriculum outline (Syrian programme, illustrative) and one student per stage.
   Station kinds and states follow EDUCATIONAL_STRATEGY §5.1–5.2. */
(function () {
  const { t } = EM;
  const S = (id, kind, state, ar, en, extra = {}) => Object.assign({ id, kind, state, ar, en }, extra);

  EM.data = {
    students: {
      g9: { name: () => t('نور', 'Nour'), xp: 1240, gems: 120, streak: 5, week: [0, 1, 1, 1, 1, 1, 0], dailyGoal: 3, dailyDone: 2 },
      bac: { name: () => t('سامي', 'Sami'), xp: 3980, gems: 85, rhythm: '3/5', examDays: 163, readiness: 38, readinessDelta: 6 },
    },
    curriculum: {
      g9: [
        { id: 'alg', ar: 'الجبر', en: 'Algebra', units: [
          { n: 1, ar: 'الأعداد الحقيقية والكسور', en: 'Real numbers & fractions', progress: 0.5 },
          { n: 2, ar: 'القوى والحساب بالرموز', en: 'Powers & symbolic calculation', progress: 0 },
          { n: 3, ar: 'المعادلات والمتراجحات', en: 'Equations & inequalities', progress: 0 },
          { n: 4, ar: 'التابع الخطي والتآلفي', en: 'Linear & affine functions', progress: 0 },
          { n: 5, ar: 'الإحصاء', en: 'Statistics', progress: 0 } ] },
        { id: 'geo', ar: 'الهندسة', en: 'Geometry', units: [
          { n: 1, ar: 'النسب المثلثية في المثلث القائم', en: 'Trigonometric ratios', progress: 0 },
          { n: 2, ar: 'مبرهنة النسب الثلاث والتشابه', en: 'Three-ratio theorem & similarity', progress: 0 },
          { n: 3, ar: 'الزوايا والمضلعات في الدائرة', en: 'Angles & polygons in a circle', progress: 0 },
          { n: 4, ar: 'المجسمات والمقاطع', en: 'Solids & sections', progress: 0 } ] },
      ],
      bac: [
        { id: 'ana', ar: 'التحليل', en: 'Analysis', units: [
          { n: 1, ar: 'النهايات والاستمرار', en: 'Limits & continuity', progress: 0.62, weight: 12 },
          { n: 2, ar: 'الاشتقاق ودراسة التوابع', en: 'Derivatives & function study', progress: 0.31, weight: 18 },
          { n: 3, ar: 'التابعان اللوغاريتمي والأسي', en: 'Logarithm & exponential', progress: 0.1, weight: 16, pre: 2 },
          { n: 4, ar: 'التكامل', en: 'Integration', progress: 0, weight: 14, pre: 2 },
          { n: 5, ar: 'المتتاليات', en: 'Sequences', progress: 0.45, weight: 10 } ] },
        { id: 'alg', ar: 'الجبر والهندسة', en: 'Algebra & geometry', units: [
          { n: 6, ar: 'الأعداد العقدية', en: 'Complex numbers', progress: 0.2, weight: 14 },
          { n: 7, ar: 'الهندسة في الفراغ', en: 'Geometry in space', progress: 0, weight: 8 },
          { n: 8, ar: 'الاحتمالات', en: 'Probability', progress: 0.05, weight: 8 } ] },
      ],
    },
    /* the path around "today": one unit (sections) for each stage */
    path: {
      g9: { unit: { n: 1, ar: 'الأعداد الحقيقية والكسور', en: 'Real numbers & fractions' }, sections: [
        { ar: 'طبيعة الأعداد', en: 'Kinds of numbers', stations: [
          S('g9-1', 'LEARN', 'MASTERED', 'الأعداد الطبيعية والصحيحة', 'Natural & whole numbers'),
          S('g9-2', 'LEARN', 'COMPLETED', 'الأعداد العادية', 'Rational numbers'),
          S('g9-3', 'PRACTICE', 'COMPLETED', 'تدريب مختلط', 'Mixed practice'),
          S('g9-4', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '8/10' }) ] },
        { ar: 'الكسور', en: 'Fractions', stations: [
          S('g9-5', 'REVIEW', 'REVIEW_DUE', 'مراجعة: القواسم المشتركة', 'Review: common divisors'),
          S('g9-6', 'LEARN', 'CURRENT', 'الكسور المختزلة', 'Reduced fractions', { minutes: 6, progress: 0.4 }),
          S('g9-7', 'LEARN', 'AVAILABLE', 'مقارنة الكسور', 'Comparing fractions'),
          S('g9-8', 'GAME', 'LOCKED', 'لعبة الميزان: معادلات', 'Balance game: equations', { why: { ar: 'مراجعة ممتعة لمعادلات الصف الثامن. تُفتح بعد هذا القسم', en: 'A fun review of grade-8 equations. Opens after this section' } }),
          S('g9-9', 'CHALLENGE', 'LOCKED', 'تحدّي الكسور', 'Fractions challenge'),
          S('g9-10', 'QUIZ', 'LOCKED', 'اختبار البحث', 'Section quiz') ] },
        { ar: 'الجذور', en: 'Roots', stations: [
          S('g9-11', 'LEARN', 'LOCKED', 'الجذر التربيعي', 'Square roots'),
          S('g9-12', 'MILESTONE', 'LOCKED', 'نهاية الوحدة', 'End of unit') ] } ] },
      bac: { unit: { n: 2, ar: 'الاشتقاق ودراسة التوابع', en: 'Derivatives & function study' }, sections: [
        { ar: 'العدد المشتق', en: 'The derivative', stations: [
          S('b-1', 'LEARN', 'MASTERED', 'معدل التغير والمماس', 'Rate of change & tangent'),
          S('b-2', 'LEARN', 'COMPLETED', 'قواعد الاشتقاق', 'Derivative rules'),
          S('b-3', 'QUIZ', 'COMPLETED', 'اختبار قصير', 'Quiz', { score: '7/8' }) ] },
        { ar: 'دراسة التغيرات', en: 'Variations', stations: [
          S('b-4', 'FIX', 'AVAILABLE', 'إصلاح: إشارة المشتق', 'Fix: sign of the derivative', { count: 5 }),
          S('b-5', 'LEARN', 'CURRENT', 'جدول التغيرات', 'Table of variations', { minutes: 9, progress: 0 }),
          S('b-6', 'GAME', 'AVAILABLE', 'مطاردة المنحنيات', 'Curve chase'),
          S('b-7', 'CHALLENGE', 'LOCKED', 'دراسة تابع كاملة', 'Full function study'),
          S('b-8', 'UNIT_TEST', 'LOCKED', 'اختبار الوحدة', 'Unit test') ] } ] },
    },
    kinds: {
      LEARN: { ar: 'تعلّم', en: 'Learn', icon: 'book' },
      PRACTICE: { ar: 'تدريب', en: 'Practice', icon: 'pencil' },
      CHALLENGE: { ar: 'تحدٍّ', en: 'Challenge', icon: 'bolt' },
      FIX: { ar: 'إصلاح', en: 'Fix', icon: 'wrench' },
      REVIEW: { ar: 'مراجعة', en: 'Review', icon: 'refresh' },
      QUIZ: { ar: 'اختبار قصير', en: 'Quiz', icon: 'check' },
      UNIT_TEST: { ar: 'اختبار الوحدة', en: 'Unit test', icon: 'flag' },
      GAME: { ar: 'لعبة', en: 'Game', icon: 'game' },
      MILESTONE: { ar: 'معلم', en: 'Milestone', icon: 'star' },
    },
  };
})();
