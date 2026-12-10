/* Round 2 · assessment (EDUCATIONAL_STRATEGY §8).
   quiz (mode quiz | unit | testout) → quiz-review (before submit) → quiz-result
   composite: a Bac multi-part problem with a mark scheme and partial credit
   mock-exam → exam-report ("where you lost marks").
   Every number here is checked by checks/math_round2.py (sympy). Exam mark totals are a practice split, not the official one (D-011/D-012). */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const v = M.v; const F = (a, b) => M.m(M.frac(a, b)); const m = M.m;
  const sup = (b, e) => `${b}<sup>${e}</sup>`;

  /* ---------------- item banks (choice: a = index of the right option; input: ans = linear string) ---------------- */
  const BANK = {
    g9: [
      { s: ['الكسر المختزل', 'Reduced fractions'], q: () => t(`اختزل ${F(18, 24)}`, `Reduce ${F(18, 24)}`), o: () => [F(3, 4), F(9, 12), F(6, 8), F(2, 3)], a: 0, mis: ['اختزال ناقص', 'Partial reduction'] },
      { s: ['القاسم المشترك الأكبر', 'GCD'], q: () => m('gcd(24, 36) = ?'), o: () => [m('12'), m('6'), m('4'), m('72')], a: 0, mis: ['قاسم مشترك لا الأكبر', 'A common divisor, not the greatest'] },
      { s: ['جمع الكسور', 'Adding fractions'], q: () => m(`${M.frac(2, 3)} + ${M.frac(1, 4)} = ?`), o: () => [F(11, 12), F(3, 7), F(3, 12), F(8, 12)], a: 0, mis: ['جمع البسطين والمقامين', 'Added tops and bottoms'] },
      { s: ['الجذر التربيعي', 'Square roots'], q: () => t(`بسّط ${m('√50')}`, `Simplify ${m('√50')}`), o: () => [m('5√2'), m('25√2'), m('2√5'), m('10√5')], a: 0, mis: ['أخرج 25 لا 5', 'Took out 25 instead of 5'] },
      { s: ['الأعداد غير العادية', 'Irrational numbers'], q: () => t('أيّ عدد غير عادي؟', 'Which number is irrational?'), o: () => [m('√8'), m('√16'), m('0.5'), F(2, 7)], a: 0, mis: ['الجذر ليس دائمًا غير عادي', 'A root isn’t always irrational'] },
      { s: ['قسمة الكسور', 'Dividing fractions'], q: () => m(`${M.frac(3, 4)} ÷ ${M.frac(9, 8)} = ?`), o: () => [F(2, 3), F(27, 32), F(3, 2), F(6, 8)], a: 0, mis: ['ضرب بدل القسمة', 'Multiplied instead of dividing'] },
      { s: ['الكسر العشري', 'Decimals'], q: () => t(`اكتب ${m('0.125')} كسرًا مختزلًا`, `Write ${m('0.125')} as a reduced fraction`), input: '1/8', form: 'reduced', mis: ['لم يُختزل', 'Not reduced'] },
      { s: ['إنطاق المقام', 'Rationalising'], q: () => t(`اكتب ${F(1, '√2')} بمقام عادي`, `Write ${F(1, '√2')} with a rational denominator`), o: () => [F('√2', 2), m('√2'), m('2√2'), F(1, 2)], a: 0, mis: ['ضرب البسط وحده', 'Multiplied the top only'] } ],
    bac: [
      { s: ['المشتقات المألوفة', 'Usual derivatives'], q: () => t(`${m(`f(${v('x')}) = ${sup(v('x'), 3)} − 5${v('x')}`)}. احسب ${m("f′(2)")}`, `f(x) = x³ − 5x. Find f′(2)`), o: () => [m('7'), m('2'), m('12'), m('−2')], a: 0, mis: ['عوّض في f لا f′', 'Substituted in f, not f′'] },
      { s: ['مشتق ناتج القسمة', 'Quotient rule'], q: () => t(`مشتق ${m(`${M.frac(`2${v('x')} + 1`, `${v('x')} − 1`)}`)}`, 'Derivative of (2x + 1)/(x − 1)'), o: () => [m(`${M.frac('−3', sup(`(${v('x')} − 1)`, 2))}`), m(`${M.frac('3', sup(`(${v('x')} − 1)`, 2))}`), m('2'), m(`${M.frac(`4${v('x')} − 1`, sup(`(${v('x')} − 1)`, 2))}`)], a: 0, mis: ['عكس ترتيب حدّي البسط', 'Swapped the order in the numerator'] },
      { s: ['المماس', 'Tangent line'], q: () => t(`معادلة المماس لـ ${m(`y = ${sup(v('x'), 2)}`)} عند ${m(`${v('x')} = 1`)}`, 'Tangent to y = x² at x = 1'), o: () => [m(`y = 2${v('x')} − 1`), m(`y = 2${v('x')} + 1`), m(`y = ${v('x')} − 1`), m(`y = 2${v('x')}`)], a: 0, mis: ['نسي النقطة (1, 1)', 'Forgot the point (1, 1)'] },
      { s: ['إشارة المشتق', 'Sign of f′'], q: () => t(`${m(`f′(${v('x')}) = 3(${v('x')} − 1)(${v('x')} + 1)`)}. على أي مجال ${m('f')} متناقص؟`, 'f′(x) = 3(x − 1)(x + 1). Where is f decreasing?'), o: () => [m(']−1 , 1['), m(']1 , +∞['), m('ℝ'), m(']−∞ , −1[')], a: 0, mis: ['خلط إشارة الجداء', 'Mixed up the product’s sign'] },
      { s: ['مشتق الأسي', 'Exponential'], q: () => m(`(${sup(v('e'), `2${v('x')}`)})′ = ?`), o: () => [m(`2${sup(v('e'), `2${v('x')}`)}`), m(sup(v('e'), `2${v('x')}`)), m(`2${v('x')}${sup(v('e'), `2${v('x')} − 1`)}`), m(sup(v('e'), 2))], a: 0, mis: ['نسي مشتق الأس', 'Forgot the inner derivative'] },
      { s: ['القيم الحدية', 'Extrema'], q: () => t(`${m(`f(${v('x')}) = ${sup(v('x'), 2)} − 4${v('x')} + 1`)}. عند أي ${m(v('x'))} تبلغ ${m('f')} أصغر قيمة؟`, 'f(x) = x² − 4x + 1. At which x is f smallest?'), input: '2', mis: ['حلّ f = 0 بدل f′ = 0', 'Solved f = 0 instead of f′ = 0'] },
      { s: ['مشتق الجذر', 'Square root'], q: () => t(`${m(`f(${v('x')}) = √${v('x')}`)}. احسب ${m("f′(4)")}`, 'f(x) = √x. Find f′(4)'), o: () => [F(1, 4), F(1, 2), m('2'), F(1, 16)], a: 0, mis: ['نسي 2 في المقام', 'Forgot the 2 in the denominator'] },
      { s: ['مشتق ln∘u', 'ln∘u'], q: () => m(`(ln(${sup(v('x'), 2)} + 1))′ = ?`), o: () => [m(M.frac(`2${v('x')}`, `${sup(v('x'), 2)} + 1`)), m(M.frac(1, `${sup(v('x'), 2)} + 1`)), m(`ln(2${v('x')})`), m(M.frac(`2${v('x')}`, `ln(${sup(v('x'), 2)} + 1)`))], a: 0, mis: ['نسي u′', 'Forgot u′'] } ] };
  const MODES = { quiz: { n: 6, pass: null, ar: 'اختبار قصير', en: 'Quiz' }, unit: { n: 8, pass: 80, ar: 'اختبار الوحدة', en: 'Unit test' }, testout: { n: 8, pass: 90, ar: 'اختبار التخطي', en: 'Test-out' } };
  const items = (mode) => BANK[EM.state.stage].slice(0, MODES[mode].n);
  const isRight = (it, a) => (a === undefined || a === null || a === '' ? false : it.input ? EM.math.same(String(a), it.input) && (!it.form || /^\d+\/\d+$/.test(a)) : a === it.a);
  /* a session (kept on EM so review/result agree) */
  const S = (EM.assess = EM.assess || {});
  const fresh = (mode, auto) => { S.mode = mode; S.ans = {}; S.flag = {}; S.stage = EM.state.stage;
    if (auto) items(mode).forEach((it, i) => { const c = auto[i]; if (c === '1') S.ans[i] = it.input || it.a; else if (c === '0') S.ans[i] = it.input ? (it.input === '2' ? '-2' : '2/16') : (it.a + 1) % 4; else if (c === 'f') { S.ans[i] = it.input || it.a; S.flag[i] = 1; } }); };

  EM.screen('quiz', { title: 'اختبار قصير / اختبار وحدة / تخطٍّ', group: 'assess',
    render: (p) => { const mode = p.mode || 'quiz', Mo = MODES[mode]; if (!S.mode || S.mode !== mode || p.fresh !== 0 || S.stage !== EM.state.stage) fresh(mode, p.pre); const I = items(mode), i = Number(p.i || 0), it = I[i];
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${t(Mo.ar, Mo.en)}</b><div class="cap muted">${t('سؤال', 'Question')} ${i + 1} ${t('من', 'of')} ${I.length}${mode === 'unit' ? t(' · النموذج يعرض 8 من 14', ' · prototype shows 8 of 14') : ''}</div></div>
        <button class="iconbtn qz-flag ${S.flag[i] ? 'on' : ''}" aria-pressed="${!!S.flag[i]}" aria-label="${t('علّم للمراجعة', 'Flag for review')}">${icon('flag', 22)}</button></header>
        <div class="body"><div class="qz-dots" dir="ltr">${I.map((_, k) => `<i class="${k === i ? 'cur' : ''} ${S.ans[k] !== undefined ? 'ans' : ''} ${S.flag[k] ? 'fl' : ''}"></i>`).join('')}</div>
          <p class="cap muted qz-rule">${icon('lock', 14)} ${t('بلا تلميحات ولا أدوات في الاختبار. يمكنك تغيير أي إجابة قبل التسليم.', 'No hints or tools in tests. You can change any answer before submitting.')}</p>
          <div class="qtext">${it.q()}</div><div class="qz-a">${it.input ? `<div class="ans2"><button class="slot2 on" data-slot><span class="math" dir="ltr">${S.ans[i] ? EM.math.pp(String(S.ans[i])) : '<span class="ph">▭</span>'}</span></button></div>` : `<div class="opts">${it.o().map((o, k) => `<button class="card opt ${S.ans[i] === k ? 'sel' : ''}" data-k="${k}"><span class="key">${t('أبجد'[k], 'ABCD'[k])}</span><span class="grow">${o}</span></button>`).join('')}</div>`}</div></div>
        <div class="pl-foot">${it.input ? '<div class="pl-kp"></div>' : ''}<div class="row qz-nav" style="gap:8px;padding:8px 16px 16px">${i > 0 ? btn(t('السابق', 'Previous'), { kind: 'ghost', attrs: `data-to="${i - 1}"` }) : ''}<span class="grow"></span>${i < I.length - 1 ? btn(t('التالي', 'Next'), { attrs: `data-to="${i + 1}"` }) : btn(t('راجع قبل التسليم', 'Review before submitting'), { attrs: 'data-review' })}</div></div>`; },
    mount(el, p) { const mode = p.mode || 'quiz', I = items(mode), i = Number(p.i || 0), it = I[i];
      el.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => { S.ans[i] = Number(o.dataset.k); EM.feedback('tap'); el.querySelectorAll('.opt').forEach((x) => x.classList.toggle('sel', x === o)); el.querySelectorAll('.qz-dots i')[i].classList.add('ans'); }));
      const kp = el.querySelector('.pl-kp'); if (kp) EM.ui.bindKp2(kp, { tabs: ['num', 'tpl'], onKey: (k) => { if (k === 'redraw') return; const cur = String(S.ans[i] || ''); S.ans[i] = k === 'del' ? cur.slice(0, -1) : cur + k; el.querySelector('[data-slot] .math').innerHTML = S.ans[i] ? EM.math.pp(S.ans[i]) : '<span class="ph">▭</span>'; } });
      el.querySelector('.qz-flag').addEventListener('click', (e) => { S.flag[i] = S.flag[i] ? 0 : 1; e.currentTarget.classList.toggle('on', !!S.flag[i]); EM.feedback('tap'); });
      el.querySelectorAll('[data-to]').forEach((b) => b.addEventListener('click', () => EM.replace('quiz', { mode, i: Number(b.dataset.to), fresh: 0 }, Number(b.dataset.to) > i ? 'push' : 'pop')));
      const r = el.querySelector('[data-review]'); r && r.addEventListener('click', () => EM.go('quiz-review', { mode })); } });

  EM.screen('quiz-review', { title: 'مراجعة قبل التسليم', group: 'assess',
    render: (p) => { const mode = p.mode || S.mode || 'quiz'; if (!S.mode) fresh(mode, p.pre); const I = items(mode); const blank = I.filter((_, k) => S.ans[k] === undefined || S.ans[k] === '').length, fl = I.filter((_, k) => S.flag[k]).length;
      return `${ui.status()}${ui.top({ title: t('راجع قبل التسليم', 'Review before submitting'), sub: t(MODES[mode].ar, MODES[mode].en) })}<div class="body">
        <div class="row qr-sum">${[[I.length - blank, t('مُجاب', 'Answered'), 'check'], [blank, t('فارغ', 'Blank'), 'x'], [fl, t('معلَّم', 'Flagged'), 'flag']].map(([n, l, ic]) => `<div class="card rg"><span class="oc-ic">${icon(ic, 18)}</span><b class="d2 num">${n}</b><span class="cap muted">${l}</span></div>`).join('')}</div>
        ${blank ? `<div class="banner warn">${icon('info', 18)}<span>${t(`${blank} سؤال بلا إجابة. السؤال الفارغ يُحسب خطأ.`, `${blank} unanswered. A blank counts as wrong.`)}</span></div>` : ''}
        <ol class="qr-list">${I.map((it, k) => `<li><button class="card row qr-i" data-i="${k}"><span class="num qr-n">${k + 1}</span><span class="grow b2">${t(it.s[0], it.s[1])}</span>${S.flag[k] ? `<span class="tag">${icon('flag', 12)} ${t('معلَّم', 'Flagged')}</span>` : ''}<span class="tag ${S.ans[k] === undefined || S.ans[k] === '' ? 'fail' : ''}">${S.ans[k] === undefined || S.ans[k] === '' ? t('فارغ', 'Blank') : t('مُجاب', 'Answered')}</span></button></li>`).join('')}</ol>
        <p class="cap muted">${t('لا ترى الصواب والخطأ قبل التسليم: هذا اختبار لا تدريب. بعد التسليم تُحفظ المحاولة نهائيًا.', 'You don’t see right/wrong before submitting: this is a test, not practice. After submitting the attempt is final.')}</p></div>
        <div class="foot">${btn(t('سلّم الإجابات', 'Submit answers'), { block: true, attrs: 'data-submit' })}</div>`; },
    mount(el, p) { const mode = p.mode || S.mode || 'quiz';
      el.querySelectorAll('[data-i]').forEach((b) => b.addEventListener('click', () => EM.go('quiz', { mode, i: Number(b.dataset.i), fresh: 0 })));
      el.querySelector('[data-submit]').addEventListener('click', () => ui.sheet(`<b class="h1">${t('تسليم نهائي؟', 'Submit for good?')}</b><p class="b1 muted">${t('لن تستطيع تغيير الإجابات بعدها.', 'You won’t be able to change answers after this.')}</p>
        <div class="col" style="gap:8px">${btn(t('نعم، سلّم', 'Yes, submit'), { block: true, attrs: `data-close data-go="quiz-result" data-params='{"mode":"${mode}"}'` })}${btn(t('ليس بعد', 'Not yet'), { kind: 'ghost', block: true, attrs: 'data-close' })}</div>`)); } });

  EM.screen('quiz-result', { title: 'نتيجة الاختبار', group: 'assess',
    render: (p) => { const mode = p.mode || S.mode || 'quiz'; if (!S.mode || p.pre) fresh(mode, p.pre); const I = items(mode), Mo = MODES[mode];
      const ok = I.map((it, k) => isRight(it, S.ans[k])); const n = ok.filter(Boolean).length, pct = Math.round(n / I.length * 100); const pass = Mo.pass ? pct >= Mo.pass : null;
      const head = mode === 'testout' ? (pass ? t('تخطيت المحطة', 'Station skipped') : t('لم تتخطَّ هذه المرة', 'Not skipped this time')) : mode === 'unit' ? (pass ? t('الوحدة متقنة', 'Unit mastered') : t('اقتربت', 'Close')) : t('أنهيت الاختبار', 'Quiz done');
      const next = mode === 'testout' ? (pass ? t('فُتحت المحطات التالية، ومهاراتها «متقنة».', 'The next stations are open and their skills are “mastered”.') : t('لا بأس: نكمل المحطة عاديًا. محاولة تخطٍّ جديدة بعد 24 ساعة.', 'No problem: continue the station normally. Another test-out in 24 h.'))
        : mode === 'unit' ? (pass ? t('كل مهارة أجبت عنها صحيحًا صارت «متقنة»، والمراجعة تحفظها.', 'Every skill you answered right is now “mastered”; reviews keep it.') : t(`تحتاج ${Mo.pass}%. أخطاؤك ذهبت إلى دفتر الأخطاء؛ أصلحها ثم أعد الاختبار.`, `You need ${Mo.pass}%. Your mistakes went to the notebook; fix them, then retake.`)) : t('الأخطاء ذهبت إلى دفتر الأخطاء، وتعود بنسخ جديدة في جولة الإصلاح.', 'Mistakes went to the notebook and return as new versions in the fix round.');
      return `${ui.status()}<div class="body qres"><div class="qres-hero">${ui.ring(pct, 132, `<b class="d1 num">${n}/${I.length}</b>`, 10)}</div>
        <h1 class="d2" style="text-align:center;margin:8px 0 2px">${head}</h1><p class="b1 muted" style="text-align:center;margin:0 0 6px">${M.pct(pct)}${Mo.pass ? ` · ${t('النجاح من', 'pass at')} ${M.pct(Mo.pass)}` : ''}</p>
        <p class="b2" style="text-align:center">${next}</p>
        <ol class="qr-list">${I.map((it, k) => `<li class="card row qr-i ${ok[k] ? '' : 'bad'}"><span class="oc-ic ${ok[k] ? 'okc' : 'badc'}">${icon(ok[k] ? 'check' : 'x', 18)}</span><span class="grow"><b class="b2">${t(it.s[0], it.s[1])}</b>${ok[k] ? '' : `<br><span class="cap muted">${t(it.mis[0], it.mis[1])} → ${t('في دفتر الأخطاء', 'in the notebook')}</span>`}</span></li>`).join('')}</ol></div>
        <div class="foot col" style="gap:8px">${btn(pass === false || (mode === 'quiz' && n < I.length) ? t('أصلح أخطائي الآن', 'Fix my mistakes now') : t('تابع المسار', 'Back to the path'), { block: true, attrs: pass === false || (mode === 'quiz' && n < I.length) ? 'data-go="fix-round"' : 'data-go="home" data-how="fade"' })}${btn(t('راجع الإجابات خطوة بخطوة', 'Walk through the answers'), { kind: 'ghost', block: true, attrs: 'data-go="notebook"' })}</div>`; },
    mount(el, p) { const mode = p.mode || S.mode; if (MODES[mode] && MODES[mode].pass) { const I = items(mode); const pct = I.filter((it, k) => isRight(it, S.ans[k])).length / I.length * 100; if (pct >= MODES[mode].pass) EM.feedback('reward'); } } });

  /* ---------------- composite problem (Bac): f(x) = x³ − 3x + 1 ---------------- */
  const fx = `f(${v('x')}) = ${sup(v('x'), 3)} − 3${v('x')} + 1`;
  const PARTS = [
    { k: 'a', marks: 2, ar: 'النهايتان عند ±∞', en: 'Limits at ±∞', kind: 'pair',
      q: () => t(`احسب ${m(`lim<sub>${v('x')}→−∞</sub> f(${v('x')})`)} و${m(`lim<sub>${v('x')}→+∞</sub> f(${v('x')})`)}`, 'Find the limits of f at −∞ and +∞'),
      opts: [m('−∞'), m('+∞'), m('0'), m('1')], right: [0, 1],
      scheme: [[t('النهاية عند −∞ = −∞ (الحد المسيطر x³)', 'Limit at −∞ = −∞ (leading term x³)'), 1], [t('النهاية عند +∞ = +∞', 'Limit at +∞ = +∞'), 1]] },
    { k: 'b', marks: 2, ar: 'المشتق محللًا', en: 'Factored derivative', kind: 'input',
      q: () => t(`احسب ${m(`f′(${v('x')})`)} واكتبه بصيغة محللة`, 'Find f′(x) and write it factored'), ans: '3(x-1)(x+1)',
      scheme: [[t(`${m(`f′(${v('x')}) = 3${sup(v('x'), 2)} − 3`)}`, 'f′(x) = 3x² − 3'), 1], [t(`التحليل ${m(`3(${v('x')} − 1)(${v('x')} + 1)`)}`, 'Factoring 3(x − 1)(x + 1)'), 1]] },
    { k: 'c', marks: 3, ar: 'جدول التغيرات', en: 'Table of variations', kind: 'table',
      q: () => t('أكمل إشارة المشتق واتجاه التغير، ثم القيمتين الحديتين', 'Fill the sign of f′, the direction, then the two extreme values'),
      right: { s: ['+', '−', '+'], d: ['↗', '↘', '↗'], v: [3, -1] },
      scheme: [[t('إشارة f′ على المجالات الثلاثة', 'Sign of f′ on the three intervals'), 1], [t('اتجاه التغير الموافق', 'Matching directions'), 1], [t(`${m('f(−1) = 3')} و${m('f(1) = −1')}`, 'f(−1) = 3 and f(1) = −1'), 1]] },
    { k: 'd', marks: 3, ar: 'مبرهنة القيم الوسطى', en: 'Intermediate value theorem', kind: 'ivt',
      q: () => t(`بيّن أن للمعادلة ${m(`f(${v('x')}) = 0`)} حلًا وحيدًا ${m('α')} في ${m(']1 , 2[')}، ثم عيّن مجالًا طوله ${m('0.1')} يحويه`, 'Show f(x) = 0 has a unique root α in ]1, 2[, then find an interval of length 0.1 containing it'),
      scheme: [[t(`${m('f')} مستمر ومتزايد تمامًا على ${m('[1 , 2]')}`, 'f continuous and strictly increasing on [1, 2]'), 1], [t(`${m('f(1) = −1 < 0')} و${m('f(2) = 3 > 0')}`, 'f(1) = −1 < 0 and f(2) = 3 > 0'), 1], [t(`${m('f(1.5) = −0.125')} و${m('f(1.6) = 0.296')} ⇒ ${m('α ∈ ]1.5 , 1.6[')}`, 'f(1.5) = −0.125, f(1.6) = 0.296 ⇒ α ∈ ]1.5, 1.6['), 1]] } ];
  const CS = (EM.comp2 = EM.comp2 || { p: 0, got: {}, a: {} });
  const partUI = (P, a) => {
    if (P.kind === 'pair') return `<div class="cp-pair">${[t('عند −∞', 'At −∞'), t('عند +∞', 'At +∞')].map((l, j) => `<div><b class="cap">${l}</b><div class="row" style="gap:6px;flex-wrap:wrap">${P.opts.map((o, k) => `<button class="chip ${a && a[j] === k ? 'on' : ''}" data-pj="${j}" data-k="${k}">${o}</button>`).join('')}</div></div>`).join('')}</div>`;
    if (P.kind === 'input') return `<div class="ans2" dir="ltr"><span class="math">f′(<i>x</i>) = </span><button class="slot2 on" data-slot><span class="math">${a ? EM.math.pp(a) : '<span class="ph">▭</span>'}</span></button></div>`;
    if (P.kind === 'table') { a = a || { s: ['', '', ''], d: ['', '', ''], v: ['', ''] };
      return `<div class="vt card" dir="ltr"><div class="vt-r"><span class="vt-h"><i>x</i></span><span>−∞</span><span></span><span>−1</span><span></span><span>1</span><span></span><span>+∞</span></div>
        <div class="vt-r"><span class="vt-h">f′(<i>x</i>)</span><span></span>${[0, 1, 2].map((j) => `<button class="vt-c" data-s="${j}">${a.s[j] || '?'}</button>${j < 2 ? '<span class="vt-z">0</span>' : ''}`).join('')}<span></span></div>
        <div class="vt-r vt-f"><span class="vt-h">f(<i>x</i>)</span><span class="cap">−∞</span>${[0, 1, 2].map((j) => `<button class="vt-c" data-d="${j}">${a.d[j] || '?'}</button>${j < 2 ? `<button class="vt-c vt-v" data-v="${j}">${a.v[j] === '' ? '?' : String(a.v[j]).replace('-', '−')}</button>` : ''}`).join('')}<span class="cap">+∞</span></div></div>
        <p class="cap muted">${t('انقر الخانة لتبديل الإشارة أو الاتجاه؛ القيم من قائمة.', 'Tap a cell to cycle the sign or arrow; values from a list.')}</p>`; }
    a = a || {}; const rows = [[1, -1], [1.5, -0.125], [1.6, 0.296], [2, 3]];
    return `<div class="card ivt"><table class="ivt-t" dir="ltr"><tr><th><i>x</i></th>${rows.map((r) => `<td>${r[0]}</td>`).join('')}</tr><tr><th>f(<i>x</i>)</th>${rows.map((r) => `<td class="${r[1] < 0 ? 'neg' : 'pos'}">${String(r[1]).replace('-', '−')}</td>`).join('')}</tr></table></div>
      <b class="h2">${t('اختر ما يثبت الوجود والوحدانية', 'Pick what proves existence and uniqueness')}</b>
      <div class="col" style="gap:6px;margin:6px 0 10px">${[t('f مستمر ومتزايد تمامًا على [1 , 2]', 'f continuous and strictly increasing on [1, 2]'), t('f(1) و f(2) مختلفان بالإشارة', 'f(1) and f(2) have opposite signs'), t('f اشتقاقي فقط', 'f is differentiable, nothing more')].map((l, k) => `<button class="card opt ${a.c && a.c.includes(k) ? 'sel' : ''}" data-c="${k}"><span class="key">${a.c && a.c.includes(k) ? '✓' : ''}</span><span class="grow">${l}</span></button>`).join('')}</div>
      <b class="h2">${t('المجال الذي طوله 0.1', 'The interval of length 0.1')}</b><div class="row" style="gap:6px;flex-wrap:wrap;margin-top:6px">${[']1.4 , 1.5[', ']1.5 , 1.6[', ']1.6 , 1.7['].map((l, k) => `<button class="chip ${a.i === k ? 'on' : ''}" data-ii="${k}">${m(l)}</button>`).join('')}</div>`;
  };
  const grade = (P, a) => { if (!a) return [0, []];
    if (P.kind === 'pair') { const g = [a[0] === 0 ? 1 : 0, a[1] === 1 ? 1 : 0]; return [g[0] + g[1], g]; }
    if (P.kind === 'input') { const s = String(a).replace(/\s/g, ''); const eq = EM.math.same(s, '3x^2-3'); const fact = /^3\(x-1\)\(x\+1\)$|^3\(x\+1\)\(x-1\)$/.test(s); return [eq ? (fact ? 2 : 1) : 0, [eq ? 1 : 0, fact ? 1 : 0]]; }
    if (P.kind === 'table') { const R = P.right; const g = [a.s.join() === R.s.join() ? 1 : 0, a.d.join() === R.d.join() ? 1 : 0, Number(a.v[0]) === 3 && Number(a.v[1]) === -1 ? 1 : 0]; return [g[0] + g[1] + g[2], g]; }
    const g = [a.c && a.c.includes(0) ? 1 : 0, a.c && a.c.includes(1) && !a.c.includes(2) ? 1 : 0, a.i === 1 ? 1 : 0]; return [g[0] + g[1] + g[2], g]; };
  const PRESET = { a: [0, 1], b: '3(x-1)(x+1)', c: { s: ['+', '−', '+'], d: ['↗', '↘', '↗'], v: [3, -1] }, d: { c: [0, 1], i: 1 } };
  const PRESET_W = { a: [0, 1], b: '3x^2-3', c: { s: ['+', '−', '+'], d: ['↗', '↘', '↗'], v: [-1, 3] }, d: { c: [1], i: 1 } };
  EM.screen('composite', { title: 'مسألة مركّبة بسلّم علامات (بكالوريا)', group: 'assess',
    render: (p) => { EM.state.stage = 'bac'; EM.applyBody();
      if (p.demo) { CS.a = JSON.parse(JSON.stringify(p.demo === 'partial' ? PRESET_W : PRESET)); CS.got = {}; PARTS.forEach((P, i) => { if (i < Number(p.upto || 4)) CS.got[P.k] = grade(P, CS.a[P.k]); }); CS.p = Math.min(Number(p.upto || 4), 3); }
      else if (p.fresh !== 0) { CS.p = 0; CS.got = {}; CS.a = {}; }
      const P = PARTS[CS.p], total = PARTS.reduce((s, q) => s + q.marks, 0), got = Object.values(CS.got).reduce((s, g) => s + g[0], 0); const done = CS.got[P.k];
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${t('مسألة: دراسة تابع', 'Problem: studying a function')}</b><div class="cap muted">${t('علاماتك', 'Your marks')} <b class="num">${got}/${total}</b></div></div></header>
        <div class="body cp"><div class="card framed cp-stem"><span class="math" dir="ltr">${fx}</span><span class="cap muted">${t(`على ${m('ℝ')}`, 'on ℝ')}</span></div>
          <div class="cp-tabs">${PARTS.map((q, i) => `<button class="cp-t ${i === CS.p ? 'on' : ''} ${CS.got[q.k] ? 'done' : ''}" data-p="${i}"><b>${q.k}</b><small class="num" dir="ltr">${CS.got[q.k] ? CS.got[q.k][0] : '–'}/${q.marks}</small></button>`).join('')}</div>
          <div class="qtext cp-q">${P.q()}</div><div class="cp-a">${partUI(P, CS.a[P.k])}</div>
          ${done ? `<div class="card cp-sch"><b class="h2">${t('سلّم العلامات', 'Mark scheme')}</b><ul>${P.scheme.map(([l, mk], j) => `<li class="${done[1][j] ? 'ok' : 'no'}">${icon(done[1][j] ? 'check' : 'x', 14)}<span class="grow">${l}</span><b class="num">${done[1][j] ? mk : 0}/${mk}</b></li>`).join('')}</ul>
            ${done[0] < P.marks ? `<p class="cap muted" style="margin:6px 0 0">${t('العلامة الجزئية محفوظة. ما ينقصك ذهب إلى دفتر الأخطاء بنوعه: منهج، حساب، تعليل.', 'Partial marks are kept. What’s missing went to the notebook by type: method, calculation, justification.')}</p>` : ''}</div>` : ''}</div>
        <div class="pl-foot">${P.kind === 'input' && !done ? '<div class="pl-kp"></div>' : ''}<div class="row" style="gap:8px;padding:8px 16px 16px">${!done ? btn(t('تخطَّ هذا الجزء', 'Skip this part'), { kind: 'ghost', attrs: 'data-skip' }) : ''}<span class="grow"></span>${done ? (CS.p < PARTS.length - 1 ? btn(t('الجزء التالي', 'Next part'), { attrs: 'data-next' }) : btn(t('النتيجة', 'Result'), { attrs: 'data-go="home" data-how="fade"' })) : btn(t('صحّح هذا الجزء', 'Mark this part'), { attrs: 'data-mark' })}</div></div>`; },
    mount(el) { const P = PARTS[CS.p]; const redraw = () => EM.replace('composite', { fresh: 0 }, 'none'); const A = CS.a;
      if (CS.got[P.k]) return;
      el.querySelectorAll('[data-pj]').forEach((b) => b.addEventListener('click', () => { const x = (A.a || [null, null]).slice(); x[Number(b.dataset.pj)] = Number(b.dataset.k); A.a = x; redraw(); }));
      const kp = el.querySelector('.pl-kp'); if (kp) EM.ui.bindKp2(kp, { tabs: ['num', 'var', 'tpl'], tab: 'var', onKey: (k) => { if (k === 'redraw') return; const c = A.b || ''; A.b = k === 'del' ? c.slice(0, -1) : c + k; el.querySelector('[data-slot] .math').innerHTML = A.b ? EM.math.pp(A.b) : '<span class="ph">▭</span>'; } });
      const T = () => (A.c = A.c || { s: ['', '', ''], d: ['', '', ''], v: ['', ''] });
      el.querySelectorAll('[data-s]').forEach((b) => b.addEventListener('click', () => { const x = T(), j = Number(b.dataset.s); x.s[j] = x.s[j] === '+' ? '−' : '+'; redraw(); }));
      el.querySelectorAll('[data-d]').forEach((b) => b.addEventListener('click', () => { const x = T(), j = Number(b.dataset.d); x.d[j] = x.d[j] === '↗' ? '↘' : '↗'; redraw(); }));
      el.querySelectorAll('[data-v]').forEach((b) => b.addEventListener('click', () => { const x = T(), j = Number(b.dataset.v); const L = [3, -1, 1, -3]; x.v[j] = L[(L.indexOf(Number(x.v[j])) + 1) % L.length]; redraw(); }));
      el.querySelectorAll('[data-c]').forEach((b) => b.addEventListener('click', () => { const x = (A.d = A.d || { c: [] }), k = Number(b.dataset.c); x.c = x.c.includes(k) ? x.c.filter((q) => q !== k) : x.c.concat(k); redraw(); }));
      el.querySelectorAll('[data-ii]').forEach((b) => b.addEventListener('click', () => { const x = (A.d = A.d || { c: [] }); x.i = Number(b.dataset.ii); redraw(); }));
      el.querySelectorAll('[data-p]').forEach((b) => b.addEventListener('click', () => { CS.p = Number(b.dataset.p); redraw(); }));
      const mk = el.querySelector('[data-mark]'); mk && mk.addEventListener('click', () => { CS.got[P.k] = grade(P, A[P.k]); EM.feedback(CS.got[P.k][0] === P.marks ? 'correct' : 'tap'); redraw(); });
      const sk = el.querySelector('[data-skip]'); sk && sk.addEventListener('click', () => { CS.got[P.k] = [0, P.scheme.map(() => 0)]; redraw(); });
      const nx = el.querySelector('[data-next]'); nx && nx.addEventListener('click', () => { CS.p++; redraw(); }); } });

  /* ---------------- mock exam ---------------- */
  const EXAM = [
    { n: 1, ar: 'النهايات', en: 'Limits', unit: 2, marks: 15, paper: () => [m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`2${sup(v('x'), 2)} − ${v('x')}`, `${sup(v('x'), 2)} + 1`)}`), m(`lim<sub>${v('x')}→0</sub> ${M.frac(`${sup(v('e'), v('x'))} − 1`, v('x'))}`), m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`ln ${v('x')}`, v('x'))}`)], lines: [
      [`${m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`2${sup(v('x'), 2)} − ${v('x')}`, `${sup(v('x'), 2)} + 1`)} = 2`)}`, 5, 5, ''],
      [`${m(`lim<sub>${v('x')}→0</sub> ${M.frac(`${sup(v('e'), v('x'))} − 1`, v('x'))} = 1`)}`, 5, 5, ''],
      [`${m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`ln ${v('x')}`, v('x'))} = 0`)}`, 5, 2, 'just', ['كتب النتيجة دون ذكر النهاية الشهيرة', 'Stated the result without citing the standard limit']] ] },
    { n: 2, ar: 'دراسة تابع', en: 'Function study', unit: 3, marks: 25, lines: [
      [t('النهايتان عند ±∞', 'Limits at ±∞'), 4, 4, ''], [m(`f′(${v('x')}) = 3(${v('x')} − 1)(${v('x')} + 1)`), 5, 5, ''],
      [t('جدول التغيرات مع f(−1) = 3 و f(1) = −1', 'Table with f(−1) = 3, f(1) = −1'), 8, 5, 'calc', ['حسب f(1) = 1 بدل −1', 'Computed f(1) = 1 instead of −1']],
      [t('وحدانية α في ]1 , 2[ وحصرها في ]1.5 , 1.6[', 'Unique α in ]1, 2[, bracketed in ]1.5, 1.6['), 8, 3, 'just', ['لم يذكر الاطّراد التام، فلم تثبت الوحدانية', 'Didn’t state strict monotonicity, so uniqueness wasn’t shown']] ] },
    { n: 3, ar: 'المتتاليات', en: 'Sequences', unit: 1, marks: 20, stem: () => t(`المتتالية ${m(`u<sub>0</sub> = 2`)} و${m(`u<sub>n+1</sub> = ${M.frac(1, 2)}u<sub>n</sub> + 3`)}`, 'u₀ = 2 and uₙ₊₁ = ½uₙ + 3'),
      paper: () => [t(`بيّن أن ${m(`v<sub>n</sub> = u<sub>n</sub> − 6`)} هندسية وعيّن أساسها`, 'Show vₙ = uₙ − 6 is geometric; give its ratio'), t(`اكتب ${m(`u<sub>n</sub>`)} بدلالة ${m('n')}`, 'Write uₙ in terms of n'), t(`احسب ${m(`lim u<sub>n</sub>`)}`, 'Find lim uₙ')], lines: [
      [t(`${m(`v<sub>n</sub> = u<sub>n</sub> − 6`)} هندسية أساسها ${F(1, 2)}`, 'vₙ = uₙ − 6 is geometric with ratio 1/2'), 8, 8, ''],
      [m(`u<sub>n</sub> = 6 − 4${sup(`(${M.frac(1, 2)})`, 'n')}`), 6, 6, ''], [m(`lim u<sub>n</sub> = 6`), 6, 0, 'skip', ['لم يُجب', 'Not answered']] ] },
    { n: 4, ar: 'الأعداد العقدية', en: 'Complex numbers', unit: 11, marks: 20, stem: () => t(`ليكن ${m(`z = 1 + ${v('i')}`)}`, 'Let z = 1 + i'),
      paper: () => [t('احسب طويلته', 'Find its modulus'), t('عيّن زاويته', 'Find its argument'), t(`احسب ${m(sup('z', 2))}`, 'Compute z²'), t(`استنتج ${m(sup('z', 4))}`, 'Deduce z⁴')], lines: [
      [m(`|1 + ${v('i')}| = √2`), 5, 5, ''], [m(`arg(1 + ${v('i')}) = ${M.frac('π', 4)}`), 5, 5, ''], [m(`${sup(`(1 + ${v('i')})`, 2)} = 2${v('i')}`), 5, 5, ''], [m(`${sup(`(1 + ${v('i')})`, 4)} = −4`), 5, 0, 'calc', ['كتب 4 بدل −4 (نسي أن i² = −1)', 'Wrote 4 instead of −4 (forgot i² = −1)']] ] },
    { n: 5, ar: 'الاحتمالات', en: 'Probability', unit: 14, marks: 20, stem: () => t(`كيس فيه 3 كرات حمراء و2 زرقاء. نسحب كرتين معًا، و${m('X')} عدد الحمراء المسحوبة.`, 'A bag has 3 red and 2 blue balls. Draw two together; X = number of red.'),
      paper: () => [t('احتمال سحب كرتين حمراوين', 'P(two red)'), t('احتمال سحب لونين مختلفين', 'P(one of each colour)'), t(`التوقع ${m('E(X)')}`, 'The expectation E(X)')], lines: [
      [t(`كيس فيه 3 حمراء و2 زرقاء، نسحب كرتين معًا: ${m(`P(حمراوان) = ${M.frac(3, 10)}`)}`, `3 red, 2 blue, draw 2: P(two red) = 3/10`), 6, 6, ''],
      [m(`P(${t('لونان مختلفان', 'one of each')}) = ${M.frac(3, 5)}`), 6, 3, 'method', ['عدّ السحب مرتبًا في البسط ولم يرتّب في المقام', 'Counted ordered draws on top, unordered below']],
      [m(`E(X) = ${M.frac(6, 5)}`), 8, 8, ''] ] } ];
  const TYPES = { calc: ['حساب', 'Calculation', 'calc'], just: ['تعليل', 'Justification', 'pencil'], method: ['منهج', 'Method', 'map'], skip: ['لم يُجب', 'Not answered', 'clock'] };
  EM.screen('mock-exam', { title: 'امتحان تجريبي كامل (بكالوريا)', group: 'assess',
    render: (p) => { EM.state.stage = 'bac'; EM.applyBody(); const st = p.st || 'intro';
      if (st === 'intro') return `${ui.status()}${ui.top({ title: t('امتحان تجريبي', 'Mock exam'), sub: t('بشروط الامتحان الحقيقي', 'Under real exam conditions') })}<div class="body">
        <div class="card framed"><div class="row" style="gap:12px"><span class="oc-ic">${icon('timer', 24)}</span><div class="grow"><b class="h1">${t('3 ساعات · 5 تمارين · 100 علامة', '3 hours · 5 exercises · 100 marks')}</b><div class="cap muted">${t('توزيع تدريبي؛ التوزيع الرسمي ينتظر القرارين D-011 وD-012.', 'Practice split; the official one awaits D-011 and D-012.')}</div></div></div></div>
        <ul class="rules">${[['المؤقت يعمل حتى لو خرجت من التطبيق', 'The timer runs even if you leave the app'], ['لا تلميحات، ولا آلة حاسبة، ولا رفيق', 'No hints, no calculator, no companion'], ['تتنقل بين التمارين بحرية وتعلّم ما تريد مراجعته', 'Move freely between exercises and flag any for review'], ['التصحيح بسلّم علامات، مع تقرير «أين خسرت العلامات»', 'Marked by scheme, with a “where you lost marks” report']].map(([a, e]) => `<li>${icon('check', 14)} ${t(a, e)}</li>`).join('')}</ul>
        <div class="col" style="gap:6px">${EXAM.map((x) => `<div class="card row" style="gap:10px"><span class="un num">${x.n}</span><b class="grow b1">${t(x.ar, x.en)}</b><span class="tag num">${x.marks}</span></div>`).join('')}</div></div>
        <div class="foot">${btn(t('ابدأ الامتحان', 'Start the exam'), { block: true, attrs: `data-go="mock-exam" data-params='{"st":"run","q":2}'` })}</div>`;
      const q = Number(p.q || 1), X = EXAM[q - 1];
      return `${ui.status()}<header class="pl-top ex-top"><button class="iconbtn" data-back aria-label="${t('خروج', 'Exit')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${t(`التمرين ${q}: ${X.ar}`, `Exercise ${q}: ${X.en}`)}</b><div class="cap muted">${X.marks} ${t('علامة', 'marks')}</div></div><span class="ex-timer num" dir="ltr">${icon('timer', 16)} <b>2:14:07</b></span></header>
        <div class="body"><div class="ex-navg" dir="ltr">${EXAM.map((x) => `<button class="ex-n ${x.n === q ? 'cur' : ''} ${x.n < q || x.n === 4 ? 'ans' : ''} ${x.n === 3 ? 'fl' : ''}" data-q="${x.n}" aria-label="${t('التمرين', 'Exercise')} ${x.n}">${x.n}</button>`).join('')}</div>
          <div class="card ex-paper">${q === 2 ? `<p class="b1">${t('ليكن التابع', 'Let')} <span class="math" dir="ltr">${fx}</span>.</p><ol class="ex-parts">${PARTS.map((P, i) => `<li><b>${P.k})</b> ${P.q()} <span class="tag num">${X.lines[i][1]}</span></li>`).join('')}</ol>` : `${X.stem ? `<p class="b1">${X.stem()}</p>` : ''}<ol class="ex-parts">${X.paper().map((l, i) => `<li><b>${'abcd'[i]})</b> ${l} <span class="tag num">${X.lines[i][1]}</span></li>`).join('')}</ol>`}</div>
          <div class="card ex-ans"><b class="h2">${t('إجابتك', 'Your answer')}</b><p class="cap muted" style="margin:2px 0 8px">${t('تكتب الحل بالخطوات بلوحة الرياضيات أو تصوّر ورقتك؛ التصحيح الآلي للنتائج والمعلّم يصحح التعليل (خيار مستقبلي).', 'Write the steps with the math keypad or photograph your sheet; results are auto-marked, a teacher marks reasoning (future option).')}</p>
            <div class="ex-lines">${['f′(x) = 3x^2 - 3', '= 3(x - 1)(x + 1)'].map((l) => `<div class="math" dir="ltr">${EM.math.pp(l)}</div>`).join('')}<div class="ex-cur"><span class="ph">▭</span></div></div></div></div>
        <div class="pl-foot"><div class="row" style="gap:8px;padding:8px 16px 16px">${btn(t('علّم للمراجعة', 'Flag'), { kind: 'ghost', icon: 'flag' })}<span class="grow"></span>${btn(t('أنهِ وسلّم', 'Finish & submit'), { attrs: 'data-fin' })}</div></div>`; },
    mount(el, p) { if (p.st !== 'run') return; el.querySelectorAll('[data-q]').forEach((b) => b.addEventListener('click', () => EM.replace('mock-exam', { st: 'run', q: Number(b.dataset.q) }, 'none')));
      let s = 2 * 3600 + 14 * 60 + 7; const tm = el.querySelector('.ex-timer b'); const iv = setInterval(() => { s--; tm.textContent = `${Math.floor(s / 3600)}:${String(Math.floor(s / 60) % 60).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`; }, 1000);
      el.querySelector('[data-fin]').addEventListener('click', () => ui.sheet(`<b class="h1">${t('تسليم الامتحان؟', 'Submit the exam?')}</b><p class="b1 muted">${t('بقي ساعتان و14 دقيقة. التمرين 3 معلَّم، والتمرين 5 فارغ جزئيًا.', '2 h 14 min left. Exercise 3 is flagged; exercise 5 is partly blank.')}</p><div class="col" style="gap:8px">${btn(t('سلّم', 'Submit'), { block: true, attrs: 'data-close data-go="exam-report"' })}${btn(t('ارجع للامتحان', 'Back to the exam'), { kind: 'ghost', block: true, attrs: 'data-close' })}</div>`));
      return () => clearInterval(iv); } });

  EM.screen('exam-report', { title: 'تقرير الامتحان: أين خسرت العلامات', group: 'assess',
    render: () => { EM.state.stage = 'bac'; EM.applyBody(); const total = EXAM.reduce((s, x) => s + x.marks, 0), got = EXAM.reduce((s, x) => s + x.lines.reduce((a, l) => a + l[2], 0), 0);
      const lost = {}; EXAM.forEach((x) => x.lines.forEach((l) => { if (l[3]) lost[l[3]] = (lost[l[3]] || 0) + (l[1] - l[2]); }));
      const lostAll = total - got; const kinds = Object.entries(lost).sort((a, b) => b[1] - a[1]);
      return `${ui.status()}${ui.top({ title: t('تقرير الامتحان', 'Exam report'), sub: t('امتحان تجريبي · 10 كانون الأول', 'Mock exam · 10 Dec') })}<div class="body er">
        <div class="card framed er-head"><div class="row" style="gap:14px">${ui.ring(got, 104, `<b class="d2 num">${got}</b><small class="cap muted">/${total}</small>`, 9)}<div class="grow"><b class="h1">${t(`خسرت ${lostAll} علامة`, `You lost ${lostAll} marks`)}</b><div class="b2 muted">${t(`${lost.just || 0} منها تعليل ناقص و${lost.calc || 0} حساب: يُستعادان أسرع من تعلّم درس جديد.`, `${lost.just || 0} were missing justification and ${lost.calc || 0} calculation: faster to win back than a new lesson.`)}</div></div></div></div>
        <h3 class="h2">${t('أين خسرت العلامات', 'Where you lost marks')}</h3>
        <div class="er-bars">${kinds.map(([k, n]) => `<div class="er-b"><span class="row" style="gap:6px">${icon(TYPES[k][2], 16)}<b class="b2 grow">${t(TYPES[k][0], TYPES[k][1])}</b><b class="num" dir="ltr">−${n}</b></span><span class="bar"><i style="width:${n / lostAll * 100}%"></i></span></div>`).join('')}</div>
        <h3 class="h2">${t('سطرًا سطرًا حسب سلّم العلامات', 'Line by line, by the mark scheme')}</h3>
        ${EXAM.map((x) => { const g = x.lines.reduce((a, l) => a + l[2], 0); return `<details class="card er-x" ${g < x.marks ? 'open' : ''}><summary class="row"><span class="un num">${x.n}</span><b class="grow b1">${t(x.ar, x.en)}</b><b class="num ${g < x.marks ? 'neg' : ''}">${g}/${x.marks}</b></summary>
          <ul>${x.lines.map((l) => `<li class="${l[2] < l[1] ? 'no' : 'ok'}"><span class="grow">${l[0]}${l[4] ? `<br><span class="cap er-why">${icon(TYPES[l[3]][2], 12)} ${t(l[4][0], l[4][1])}</span>` : ''}</span><b class="num">${l[2]}/${l[1]}</b></li>`).join('')}</ul></details>`; }).join('')}
        <div class="card"><b class="h2">${t('الخطة تتغير بناءً على هذا', 'Your plan adapts to this')}</b><ul class="mini-list"><li>${icon('wrench', 14)} ${t('5 أخطاء أُضيفت إلى دفتر الأخطاء بنوعها', '5 mistakes added to the notebook by type')}</li><li>${icon('refresh', 14)} ${t('تمرين «تعليل الوحدانية» يعود في مراجعة الأسبوع', '“Justifying uniqueness” returns in this week’s review')}</li><li>${icon('target', 14)} ${t('الجاهزية لا تتغير بامتحان واحد: تتغير بالإتقان الذي يثبت', 'Readiness doesn’t jump on one exam; it moves with mastery that sticks')}</li></ul></div></div>
        <div class="foot col" style="gap:8px">${btn(t('أصلح الأخطاء الخمسة', 'Fix the five mistakes'), { block: true, attrs: 'data-go="fix-round"' })}${btn(t('إلى الخطة', 'To the plan'), { kind: 'ghost', block: true, attrs: 'data-go="bac-plan"' })}</div>`; } });

  const css = document.createElement('style');
  css.textContent = `
  .qz-dots{display:flex;gap:6px;justify-content:center;margin:2px 0 8px}.qz-dots i{width:22px;height:6px;border-radius:3px;background:var(--line)}.qz-dots i.ans{background:color-mix(in srgb,var(--pri) 55%,var(--paper))}.qz-dots i.cur{background:var(--pri)}.qz-dots i.fl{box-shadow:0 0 0 2px var(--gold,#E08A1E)}
  .qz-rule{display:flex;gap:6px;align-items:center;margin:0 0 10px}.qz-flag.on{background:var(--gold,#E08A1E);color:var(--paper)}
  .qr-sum{gap:8px}.qr-sum .rg{flex:1;display:flex;flex-direction:column;align-items:center;gap:2px}.qr-list{list-style:none;padding:0;display:flex;flex-direction:column;gap:6px;margin:12px 0}.qr-i{gap:10px;width:100%;text-align:start}.qr-n{width:22px;color:var(--ink-2)}
  .qr-i.bad{box-shadow:inset 3px 0 0 var(--red) !important}.okc{color:var(--ok)}.badc{color:var(--red)}.qres-hero{display:flex;justify-content:center;padding-top:20px}
  .cp-stem{display:flex;flex-direction:column;align-items:center;gap:2px;font-size:22px;padding:12px !important}.cp-tabs{display:grid;grid-template-columns:repeat(4,1fr);gap:6px;margin:12px 0}
  .cp-t{min-height:52px;border-radius:12px;background:var(--paper);box-shadow:inset 0 0 0 1px var(--line);display:flex;flex-direction:column;align-items:center;justify-content:center;font-family:Inter}.cp-t b{font-size:17px}.cp-t small{font-size:11px;color:var(--ink-2)}
  .cp-t.on{box-shadow:inset 0 0 0 2.5px var(--pri)}.cp-t.done{background:color-mix(in srgb,var(--pri) 10%,var(--paper))}
  .chip.on .math,.chip.on .math *{color:inherit !important}.cp-pair{display:flex;flex-direction:column;gap:12px}.cp-pair .chip{min-width:56px;justify-content:center;font-size:18px}
  .vt{padding:8px !important;overflow-x:auto}.vt-r{display:grid;grid-template-columns:54px 26px 1fr 44px 1fr 44px 1fr 26px;gap:2px;align-items:center;min-height:44px;border-bottom:1px solid var(--line);font-family:"Noto Serif",Georgia,serif;font-size:16px;text-align:center}.vt-r:last-child{border:0}
  .vt-r.vt-f{grid-template-columns:54px 26px 1fr 44px 1fr 44px 1fr 26px;min-height:56px}.vt-h{font-size:15px}.vt-c{min-height:44px;min-width:0;border-radius:10px;background:color-mix(in srgb,var(--pri) 9%,var(--paper));box-shadow:inset 0 0 0 1px var(--line);font:700 19px Inter}.vt-v{font-size:15px}.vt-z{font-size:14px;color:var(--ink-2)}
  .ivt{padding:8px !important}.ivt-t{width:100%;border-collapse:collapse;text-align:center;font-family:Inter}.ivt-t td,.ivt-t th{border:1px solid var(--line);padding:6px 2px}.ivt-t .neg{color:var(--red)}.ivt-t .pos{color:var(--ok)}
  .cp-sch ul{list-style:none;padding:0;margin:8px 0 0;display:flex;flex-direction:column;gap:6px}.cp-sch li{display:flex;gap:8px;align-items:flex-start;font-size:calc(var(--fs)*14px)}.cp-sch li.ok .ic{color:var(--ok)}.cp-sch li.no .ic{color:var(--red)}.cp-sch li .ic{flex:none;margin-top:4px}
  .ex-timer{display:inline-flex;align-items:center;gap:4px;padding:6px 10px;border-radius:12px;background:var(--hl-2);font:700 15px Inter}
  .ex-navg{display:flex;gap:6px;justify-content:center;margin:0 0 10px}.ex-n{width:44px;height:44px;border-radius:12px;font:700 16px Inter;background:var(--paper);box-shadow:inset 0 0 0 1px var(--line)}.ex-n.ans{background:color-mix(in srgb,var(--pri) 16%,var(--paper))}.ex-n.cur{box-shadow:inset 0 0 0 2.5px var(--pri)}.ex-n.fl{box-shadow:inset 0 0 0 2px var(--gold,#E08A1E)}
  .ex-paper{font-size:calc(var(--fs)*15px)}.ex-parts{padding-inline-start:4px;list-style:none;display:flex;flex-direction:column;gap:10px;margin:8px 0 0}.ex-ans{margin-top:10px}.ex-lines{display:flex;flex-direction:column;gap:6px;font-size:20px}.ex-cur{min-height:44px;border-radius:10px;box-shadow:inset 0 0 0 2px var(--pri);display:grid;place-items:center}
  .er-head{padding:14px !important}.er-bars{display:flex;flex-direction:column;gap:10px;margin-bottom:6px}.er-b .bar{display:block;height:10px;border-radius:5px;background:var(--line);margin-top:4px;overflow:hidden}.er-b .bar i{display:block;height:100%;background:var(--red);border-radius:5px}
  .er-x{margin-bottom:8px}.er-x summary{gap:10px;list-style:none;cursor:pointer;min-height:40px}.er-x summary::-webkit-details-marker{display:none}.er-x ul{list-style:none;padding:0;margin:8px 0 0;display:flex;flex-direction:column;gap:8px}
  .er-x li{display:flex;gap:10px;align-items:flex-start;padding:8px;border-radius:10px;font-size:calc(var(--fs)*14px)}.er-x li.no{background:var(--bad-bg)}.er-why{color:var(--red)}.num.neg{color:var(--red)}
  .er h3{margin:16px 0 8px}body.fs-large .cp-tabs{grid-template-columns:repeat(2,1fr)}`;
  document.head.appendChild(css);
})();
