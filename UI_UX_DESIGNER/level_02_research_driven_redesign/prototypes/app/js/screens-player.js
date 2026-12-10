/* The lesson player: the station loop of EDUCATIONAL_STRATEGY §4, one exercise engine, explanatory feedback.
   why (try first) → concept (hands-on) → fading worked example → guided → independent → fix round (twins of what you missed) → result.
   Exercise types here: try, choice, fracbar, fade, input (keypad), categorize (drag), order (drag), graph (drag a tangent), signtable (tap).
   Rules kept: no hint before the first attempt; hints lower credit, never block; a wrong answer gets "what your answer means" and a second chance;
   only a new version (twin) fixes a mistake. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui;
  const F = (a, b) => M.m(M.frac(a, b)), v = M.v;

  /* ---------- keypad (shared with tools) ---------- */
  function keypad(o = {}) {
    const AL = { del: ['حذف', 'Delete'], slot: ['الخانة التالية', 'Next box'], slot2: ['بدّل الخانة', 'Switch box'], '-': ['سالب', 'Minus'], '.': ['فاصلة عشرية', 'Decimal point'] };
    const k = (lab, act, cls = '') => `<button class="kp-k ${cls}" data-k="${act}" aria-label="${AL[act] ? t(...AL[act]) : act}">${lab}</button>`;
    return `<div class="kp" dir="ltr">${k('7', '7')}${k('8', '8')}${k('9', '9')}${k(icon('back', 20), 'del', 'fn')}
      ${k('4', '4')}${k('5', '5')}${k('6', '6')}${o.frac ? k(`<span class="kfr"><i></i><i class="on"></i></span>`, 'slot', 'fn') : k('x', 'x', 'fn')}
      ${k('1', '1')}${k('2', '2')}${k('3', '3')}${k('−', '-', 'fn')}${k('0', '0', 'wide')}${k('.', '.')}${k(icon('swap', 18), 'slot2', 'fn')}</div>`;
  }
  /* answer model: slots[] of strings; focus index */
  function answerBox(frac) {
    return frac ? `<div class="ans" dir="ltr"><span class="frac big"><span class="slot on" data-s="0">&nbsp;</span><span class="slot" data-s="1">&nbsp;</span></span></div>`
      : `<div class="ans" dir="ltr"><span class="slot on wide" data-s="0">&nbsp;</span></div>`;
  }
  function bindKeypad(root, frac, onChange) {
    const vals = frac ? ['', ''] : ['']; let f = 0;
    const paint = () => root.querySelectorAll('.slot').forEach((s, i) => { s.innerHTML = vals[i] ? vals[i].replace('-', '−') : '&nbsp;'; s.classList.toggle('on', i === f); });
    root.querySelectorAll('.slot').forEach((s) => s.addEventListener('click', () => { f = Number(s.dataset.s); paint(); }));
    root.querySelectorAll('.kp-k').forEach((b) => b.addEventListener('click', () => {
      const a = b.dataset.k; EM.feedback('tap'); EM.anim(b, [{ transform: 'scale(.92)' }, { transform: 'none' }], { duration: 140 });
      if (a === 'del') vals[f] = vals[f].slice(0, -1); else if (a === 'slot' || a === 'slot2') f = (f + 1) % vals.length;
      else if (a === '-') vals[f] = vals[f].startsWith('-') ? vals[f].slice(1) : '-' + vals[f]; else if (vals[f].length < 5) vals[f] += a;
      if (frac && f === 0 && vals[0].length >= 2 && /\d/.test(a) && false) f = 1;
      paint(); onChange && onChange(vals.slice());
    }));
    paint(); return { get: () => vals.slice(), clear() { vals.fill(''); f = 0; paint(); } };
  }
  EM.ui.mark = (ok) => mark(ok);
  EM.ui.keypad = keypad; EM.ui.bindKeypad = bindKeypad; EM.ui.answerBox = answerBox;

  /* ---------- content: one station per stage ---------- */
  const gcd = (a, b) => (b ? gcd(b, a % b) : Math.abs(a));
  const fracCheck = (n, d, reduced = true) => (vals) => {
    const [a, b] = vals.map(Number); if (!vals[0] || !vals[1] || !b) return { ok: false, code: 'EMPTY' };
    const same = a * d === b * n;
    if (same && (!reduced || gcd(a, b) === 1)) return { ok: true };
    if (same) return { ok: false, code: 'NOT_REDUCED', fb: t(`${F(a, b)} تساوي الكسر فعلًا، لكنها ليست مختزلة: ما زال ${a} و${b} يقبلان القسمة على ${gcd(a, b)}.`, `${F(a, b)} is equal, but not reduced: ${a} and ${b} still share ${gcd(a, b)}.`) };
    return { ok: false, code: 'VALUE', fb: t(`إجابتك ${F(a, b)} ≈ ${(a / b).toFixed(2)}، بينما ${F(n, d)} ≈ ${(n / d).toFixed(2)}. الاختزال لا يغيّر القيمة.`, `Your ${F(a, b)} ≈ ${(a / b).toFixed(2)}, but ${F(n, d)} ≈ ${(n / d).toFixed(2)}. Reducing never changes the value.`) };
  };
  const numCheck = (x, wrongFb = {}) => (vals) => { const a = vals[0]; if (a === '') return { ok: false, code: 'EMPTY' }; if (Number(a) === x) return { ok: true };
    return { ok: false, code: 'VALUE', fb: wrongFb[a] ? wrongFb[a]() : t(`إجابتك ${M.m(a.replace('-', '−'))}. لنعد إلى الخطوة الأخيرة.`, `You wrote ${M.m(a.replace('-', '−'))}. Let’s revisit the last step.`) }; };

  const LESSONS = {
    g9: { title: ['الكسور المختزلة', 'Reduced fractions'], skill: ['اختزال الكسور', 'Reducing fractions'], steps: [
      { phase: 0, type: 'try', q: () => t(`قطعتان من الحلوى نفسها: الأولى قُسمت ${F(6, 8)} والثانية ${F(3, 4)}. أيهما أكبر؟`, `Two identical cakes: one cut as ${F(6, 8)}, one as ${F(3, 4)}. Which is more?`),
        opts: () => [[F(6, 8), 0, t('عدد القطع أكبر، لكن كل قطعة أصغر.', 'More pieces, but each one is smaller.')], [F(3, 4), 0, t('القطع أكبر، لكن عددها أقل.', 'Bigger pieces, but fewer.')], [t('متساويان', 'Equal'), 1]],
        after: () => t(`${F(6, 8)} = ${F(3, 4)}: نفس الكمية، بقطع مختلفة. الانتقال من الأولى إلى الثانية هو الاختزال.`, `${F(6, 8)} = ${F(3, 4)}: the same amount, cut differently. Going from one to the other is reducing.`) },
      { phase: 1, type: 'fracbar', n: 12, d: 18 },
      { phase: 2, type: 'fade', lines: () => [t(`نختزل ${F(18, 24)}`, `Reduce ${F(18, 24)}`), t(`القاسم المشترك الأكبر لـ ${M.m('18')} و${M.m('24')} هو ${M.m('6')}`, `gcd(18, 24) = 6`)], ask: () => M.m(`${M.frac('18 ÷ 6', '24 ÷ 6')} =`), frac: true, check: fracCheck(3, 4), answer: () => F(3, 4),
        why: () => t('القسمة على العدد نفسه في البسط والمقام تُبقي القيمة كما هي.', 'Dividing top and bottom by the same number keeps the value.'),
        twin: { lines: () => [t(`نختزل ${F(20, 28)}`, `Reduce ${F(20, 28)}`), t(`القاسم المشترك الأكبر لـ ${M.m('20')} و${M.m('28')} هو ${M.m('4')}`, `gcd(20, 28) = 4`)], ask: () => M.m(`${M.frac('20 ÷ 4', '28 ÷ 4')} =`), check: fracCheck(5, 7), answer: () => F(5, 7) },
        hints: [() => t('اقسم البسط على 6.', 'Divide the numerator by 6.'), () => t('ثم المقام على 6 أيضًا.', 'Then the denominator by 6 too.'), () => `${M.m('18 ÷ 6 = 3')} ${t('و', 'and')} ${M.m('24 ÷ 6 = 4')}`] },
      { phase: 3, type: 'choice', q: () => t(`اختزل ${F(15, 25)}`, `Reduce ${F(15, 25)}`), why: () => t(`القاسم المشترك الأكبر لـ 15 و25 هو 5، فنقسم الحدّين عليه: ${M.m(`${M.frac('15 ÷ 5', '25 ÷ 5')} = ${M.frac(3, 5)}`)}.`, `gcd(15, 25) = 5, so divide both by 5: ${M.m(`${M.frac('15 ÷ 5', '25 ÷ 5')} = ${M.frac(3, 5)}`)}.`),
        opts: () => [[F(3, 5), 1], [F(3, 25), 0, t('قسمتَ البسط وحده على 5. القسمة تكون على البسط والمقام معًا، وإلا تغيّرت القيمة.', 'You divided only the top by 5. Divide top and bottom together, or the value changes.')],
          [F(10, 20), 0, t(`طرحتَ 5 من الحدّين. الاختزال قسمة لا طرح: ${F(10, 20)} = ${F(1, 2)} ≠ ${F(15, 25)}.`, `You subtracted 5 from both. Reducing is division, not subtraction: ${F(10, 20)} = ${F(1, 2)} ≠ ${F(15, 25)}.`)],
          [F(6, 10), 0, t(`${F(6, 10)} تساوي الكسر، لكنها ليست مختزلة بعد (6 و10 زوجيان).`, `${F(6, 10)} is equal but not reduced yet (6 and 10 are both even).`)]],
        twin: { q: () => t(`اختزل ${F(12, 20)}`, `Reduce ${F(12, 20)}`), opts: () => [[F(3, 5), 1], [F(3, 20), 0, t('قسمت البسط وحده.', 'Only the top was divided.')], [F(8, 16), 0, t('الاختزال قسمة لا طرح.', 'Reducing is division, not subtraction.')], [F(6, 10), 0, t('ليست مختزلة بعد.', 'Not reduced yet.')]] },
        hints: [() => t('ابحث عن عدد يقسم 15 و25 معًا.', 'Find a number dividing both 15 and 25.'), () => t('جرّب 5.', 'Try 5.')] },
      { phase: 4, type: 'input', q: () => t(`اكتب ${F(14, 21)} في أبسط صورة`, `Write ${F(14, 21)} in simplest form`), frac: true, check: fracCheck(2, 3), answer: () => `${F(2, 3)} ${t('لأن', 'since')} ${M.m(`${M.frac('14 ÷ 7', '21 ÷ 7')} = ${M.frac(2, 3)}`)}`,
        why: () => t('14 و21 كلاهما من جدول السبعة، و2 و3 لا يشتركان بقاسم غير 1.', '14 and 21 are both in the 7 times table, and 2 and 3 share no divisor but 1.'),
        twin: { q: () => t(`اكتب ${F(10, 15)} في أبسط صورة`, `Write ${F(10, 15)} in simplest form`), check: fracCheck(2, 3), answer: () => `${F(2, 3)} ${t('لأن', 'since')} ${M.m(`${M.frac('10 ÷ 5', '15 ÷ 5')} = ${M.frac(2, 3)}`)}` },
        hints: [() => t('14 و21 كلاهما في جدول ضرب عدد واحد.', '14 and 21 are both in one times table.'), () => t('جدول السبعة.', 'The 7 times table.'), () => `${M.m('14 ÷ 7 = 2')}${t('، ', ', ')}${M.m('21 ÷ 7 = 3')}`] },
      { phase: 4, type: 'categorize', q: () => t('اسحب كل كسر إلى مكانه', 'Drag each fraction to its place'), bins: () => [t('مختزل', 'Reduced'), t('غير مختزل', 'Not reduced')],
        items: [[4, 6, 1], [5, 7, 0], [9, 12, 1], [7, 9, 0]], why: () => t('الكسر مختزل إذا لم يكن لبسطه ومقامه قاسم مشترك غير 1.', 'A fraction is reduced when top and bottom share no divisor but 1.'),
        answer: () => `${t('مختزل', 'Reduced')}: ${F(5, 7)} ${F(7, 9)} · ${t('غير مختزل', 'Not reduced')}: ${F(4, 6)} ${F(9, 12)}` },
    ] },
    bac: { title: ['جدول التغيرات', 'Table of variations'], skill: ['دراسة تغيرات تابع', 'Studying variations'], steps: [
      { phase: 0, type: 'graph', q: () => t(`حرّك النقطة على منحني ${M.m(`f(${v('x')}) = ${v('x')}<sup>3</sup> − 3${v('x')}`)}. أين يصبح المماس أفقيًا؟`, `Drag the point along f(x) = x³ − 3x. Where is the tangent horizontal?`) },
      { phase: 1, type: 'signtable', q: () => t(`${M.m(`f′(${v('x')}) = 3${v('x')}<sup>2</sup> − 3 = 3(${v('x')} − 1)(${v('x')} + 1)`)}. انقر الخانات لتحدد الإشارة.`, `f′(x) = 3(x − 1)(x + 1). Tap the cells to set the sign.`),
        answer: () => M.m('+  0  −  0  +'), why: () => t(`المشتق جداء عاملين يغيّر كلٌّ منهما إشارته عند صفره، فتتناوب الإشارة: ${M.m('+ − +')}.`, 'The derivative is a product of two factors, each changing sign at its zero, so the sign alternates: + − +.') },
      { phase: 2, type: 'fade', lines: () => [M.m(`f(${v('x')}) = ${v('x')}<sup>2</sup> − 4${v('x')}`), M.m(`f′(${v('x')}) = 2${v('x')} − 4`), t(`${M.m(`f′(${v('x')}) = 0`)} ⟺`, 'f′(x) = 0 ⟺')], ask: () => M.m(`${v('x')} =`), check: numCheck(2, { '-2': () => t(`انتبه للإشارة: ${M.m(`2${v('x')} = 4`)}.`, `Watch the sign: ${M.m(`2${v('x')} = 4`)}.`) }), answer: () => M.m(`${v('x')} = 2`),
        why: () => t(`المماس أفقي حيث ينعدم المشتق: ${M.m(`2${v('x')} − 4 = 0`)}.`, `The tangent is horizontal where the derivative is zero: ${M.m(`2${v('x')} − 4 = 0`)}.`),
        twin: { lines: () => [M.m(`f(${v('x')}) = ${v('x')}<sup>2</sup> − 6${v('x')}`), M.m(`f′(${v('x')}) = 2${v('x')} − 6`), t(`${M.m(`f′(${v('x')}) = 0`)} ⟺`, 'f′(x) = 0 ⟺')], ask: () => M.m(`${v('x')} =`), check: numCheck(3), answer: () => M.m(`${v('x')} = 3`) },
        hints: [() => `${t('حلّ المعادلة', 'Solve')} ${M.m(`2${v('x')} − 4 = 0`)}`, () => M.m(`2${v('x')} = 4`)] },
      { phase: 3, type: 'choice', q: () => t(`ما إشارة ${M.m(`f′(${v('x')}) = (${v('x')} − 1)(${v('x')} + 3)`)} على المجال ${M.m(']−3 , 1[')}؟`, `Sign of f′(x) = (x − 1)(x + 3) on ]−3, 1[?`), why: () => t(`عند ${M.m(`${v('x')} = 0`)}: ${M.m('(−1)(3) = −3 < 0')}، والإشارة ثابتة بين الصفرين.`, `At x = 0: (−1)(3) = −3 < 0, and the sign is constant between the zeros.`),
        opts: () => [[t('سالبة', 'Negative'), 1], [t('موجبة', 'Positive'), 0, t(`جرّب ${M.m('x = 0')}: ${M.m('(−1)(3) = −3')}، وهي سالبة.`, 'Try x = 0: (−1)(3) = −3, negative.')], [t('تتغير داخل المجال', 'It changes inside'), 0, t('الصفران −3 و1 هما طرفا المجال، فلا تتغير الإشارة داخله.', 'The zeros −3 and 1 are the endpoints, so the sign can’t change inside.')]],
        twin: { q: () => t(`ما إشارة ${M.m(`(${v('x')} − 2)(${v('x')} + 1)`)} على ${M.m(']−1 , 2[')}؟`, 'Sign of (x − 2)(x + 1) on ]−1, 2[?'), opts: () => [[t('سالبة', 'Negative'), 1], [t('موجبة', 'Positive'), 0, t('جرّب x = 0.', 'Try x = 0.')], [t('تتغير داخل المجال', 'It changes inside'), 0, t('الصفران هما الطرفان.', 'The zeros are the endpoints.')]] },
        hints: [() => t(`خذ قيمة سهلة من المجال، مثل ${M.m('0')}.`, 'Pick an easy value inside, like 0.')] },
      { phase: 4, type: 'input', q: () => t(`${M.m(`f(${v('x')}) = ${v('x')}<sup>3</sup> − 3${v('x')}`)}. احسب القيمة الصغرى المحلية ${M.m('f(1)')}`, 'f(x) = x³ − 3x. Compute the local minimum f(1)'), frac: false,
        answer: () => M.m('f(1) = 1 − 3 = −2'), why: () => t(`عوّض في التابع لا في المشتق: ${M.m('f(1) = 1<sup>3</sup> − 3 × 1 = −2')}.`, `Substitute into f, not f′: ${M.m('f(1) = 1<sup>3</sup> − 3 × 1 = −2')}.`),
        check: numCheck(-2, { '2': () => t(`انتبه للإشارة: ${M.m('1 − 3 = −2')}.`, 'Watch the sign: 1 − 3 = −2.'), '4': () => t(`${M.m('1<sup>3</sup> = 1')} و ${M.m('3 × 1 = 3')}، والعملية طرح.`, '1³ = 1 and 3 × 1 = 3; it’s a subtraction.') }),
        twin: { q: () => t(`احسب القيمة العظمى المحلية ${M.m('f(−1)')} للتابع نفسه`, 'Compute the local maximum f(−1) for the same function'), check: numCheck(2), answer: () => M.m('f(−1) = −1 + 3 = 2') },
        hints: [() => `${t('عوّض', 'Substitute')} ${M.m(`${v('x')} = 1`)}`, () => M.m('1<sup>3</sup> − 3 × 1')] },
      { phase: 4, type: 'order', q: () => t('رتّب خطوات دراسة تابع', 'Order the steps of a function study'),
        items: () => [t('مجموعة التعريف', 'Domain'), t('النهايات عند الأطراف', 'Limits at the ends'), t('حساب المشتق', 'Compute the derivative'), t('إشارة المشتق', 'Sign of the derivative'), t('جدول التغيرات', 'Table of variations')],
        answer: () => t('التعريف ← النهايات ← المشتق ← إشارته ← الجدول (ويصح حساب المشتق وإشارته قبل النهايات)', 'Domain → limits → derivative → its sign → table (the derivative and its sign may also come before the limits)'), why: () => t('كل خطوة تحتاج ما قبلها: لا إشارة بلا مشتق، ولا جدول بلا إشارة.', 'Each step needs the one before: no sign without a derivative, no table without the sign.') },
    ] },
  };
  /* §6.4 ladder for every graded step: nudge, strategy, worked step; the fourth rung (full solution) is built from answer + why.
     Twins get their own ladder so the numbers in a hint always match the question on screen. */
  const v_ = (s) => `<i>${s}</i>`;
  const LAD = {
    g9: [null, null,
      { l: [() => t(`انظر إلى السطر 2: ما العدد الذي يقسم ${M.m('18')} و${M.m('24')} معًا؟`, 'Look at line 2: which number divides both 18 and 24?'), () => t('اقسم البسط على القاسم المشترك الأكبر، ثم المقام على العدد نفسه.', 'Divide the top by the GCD, then the bottom by the same number.'), () => `${M.m('18 ÷ 6 = 3')}${t('، والمقام: ', '; the bottom: ')}${M.m('24 ÷ 6 = ?')}`],
        twin: [() => t(`ما العدد الذي يقسم ${M.m('20')} و${M.m('28')} معًا؟`, 'Which number divides both 20 and 28?'), () => t('اقسم البسط والمقام على القاسم المشترك الأكبر.', 'Divide top and bottom by the GCD.'), () => `${M.m('20 ÷ 4 = 5')}${t('، والمقام: ', '; the bottom: ')}${M.m('28 ÷ 4 = ?')}`] },
      { l: [() => t(`انظر إلى آخر رقم في ${M.m('15')} وفي ${M.m('25')}: أي عدد يقسمهما معًا؟`, 'Look at the last digit of 15 and 25: which number divides both?'), () => t('اقسم البسط والمقام على القاسم المشترك الأكبر، مرة واحدة.', 'Divide top and bottom by the GCD, once.'), () => `${M.m('gcd(15, 25) = 5')}${t('، و', ', and ')}${M.m('15 ÷ 5 = 3')}${t('. بقي المقام.', '. The bottom is left.')}`],
        twin: [() => t(`أي عدد يقسم ${M.m('12')} و${M.m('20')} معًا؟`, 'Which number divides both 12 and 20?'), () => t('اقسم البسط والمقام على القاسم المشترك الأكبر.', 'Divide top and bottom by the GCD.'), () => `${M.m('gcd(12, 20) = 4')}${t('، و', ', and ')}${M.m('12 ÷ 4 = 3')}${t('. بقي المقام.', '. The bottom is left.')}`] },
      { l: [() => t(`هل ${M.m('14')} و${M.m('21')} في جدول ضرب عدد واحد؟`, 'Are 14 and 21 in the same times table?'), () => t('اقسم البسط والمقام على قاسمهما المشترك الأكبر.', 'Divide top and bottom by their GCD.'), () => `${M.m('14 = 2 × 7')}${t('، ', ', ')}${M.m('21 = 3 × 7')}`],
        twin: [() => t(`هل ${M.m('10')} و${M.m('15')} في جدول ضرب عدد واحد؟`, 'Are 10 and 15 in the same times table?'), () => t('اقسم البسط والمقام على قاسمهما المشترك الأكبر.', 'Divide top and bottom by their GCD.'), () => `${M.m('10 = 2 × 5')}${t('، ', ', ')}${M.m('15 = 3 × 5')}`] },
      { l: [() => t('لكل كسر: هل للبسط والمقام قاسم مشترك غير 1؟', 'For each fraction: do top and bottom share a divisor other than 1?'), () => t('جرّب القسمة على 2 ثم على 3: إن قسمت الحدّين معًا فالكسر غير مختزل.', 'Try dividing by 2, then by 3: if both terms divide, it is not reduced.'), () => `${F(4, 6)}${t(': الحدّان زوجيان، فهو غير مختزل. ', ': both even, so not reduced. ')}${F(5, 7)}${t(': لا قاسم مشترك غير 1، فهو مختزل.', ': no common divisor but 1, so reduced.')}`] } ],
    bac: [null,
      { l: [() => t(`أين ينعدم ${M.m(`f′(${v_('x')})`)}؟ هذه حدود المجالات.`, 'Where is f′(x) zero? Those are the interval ends.'), () => t(`خذ قيمة من كل مجال وعوّضها في ${M.m(`3(${v_('x')} − 1)(${v_('x')} + 1)`)}.`, 'Take one value in each interval and substitute it into 3(x − 1)(x + 1).'), () => t(`عند ${M.m(`${v_('x')} = 0`)}: ${M.m('3(−1)(1) = −3 < 0')}، فالإشارة سالبة على ${M.m(']−1 , 1[')}.`, 'At x = 0: 3(−1)(1) = −3 < 0, so the sign is negative on ]−1, 1[.')] },
      { l: [() => t('المماس أفقي حيث ينعدم المشتق.', 'The tangent is horizontal where the derivative is zero.'), () => `${t('حلّ المعادلة', 'Solve')} ${M.m(`2${v_('x')} − 4 = 0`)}`, () => M.m(`2${v_('x')} = 4`)],
        twin: [() => t('المماس أفقي حيث ينعدم المشتق.', 'The tangent is horizontal where the derivative is zero.'), () => `${t('حلّ المعادلة', 'Solve')} ${M.m(`2${v_('x')} − 6 = 0`)}`, () => M.m(`2${v_('x')} = 6`)] },
      { l: [() => t('أين ينعدم كل عامل؟ قارنهما بطرفي المجال.', 'Where is each factor zero? Compare with the interval ends.'), () => t(`خذ قيمة سهلة من المجال، مثل ${M.m('0')}، وعوّضها.`, 'Pick an easy value inside, like 0, and substitute.'), () => t(`عند ${M.m(`${v_('x')} = 0`)}: ${M.m('(0 − 1)(0 + 3) = −3')}`, 'At x = 0: (0 − 1)(0 + 3) = −3')],
        twin: [() => t('أين ينعدم كل عامل؟ قارنهما بطرفي المجال.', 'Where is each factor zero? Compare with the interval ends.'), () => t(`خذ قيمة سهلة من المجال، مثل ${M.m('0')}، وعوّضها.`, 'Pick an easy value inside, like 0, and substitute.'), () => t(`عند ${M.m(`${v_('x')} = 0`)}: ${M.m('(0 − 2)(0 + 1) = −2')}`, 'At x = 0: (0 − 2)(0 + 1) = −2')] },
      { l: [() => t(`القيمة الصغرى قيمةٌ للتابع ${M.m('f')} نفسه، لا لـ ${M.m('f′')}.`, 'The minimum is a value of f itself, not of f′.'), () => `${t('عوّض', 'Substitute')} ${M.m(`${v_('x')} = 1`)} ${t('في', 'into')} ${M.m(`f(${v_('x')}) = ${v_('x')}<sup>3</sup> − 3${v_('x')}`)}`, () => M.m('1<sup>3</sup> − 3 × 1 = 1 − 3')],
        twin: [() => t(`القيمة العظمى قيمةٌ للتابع ${M.m('f')} نفسه.`, 'The maximum is a value of f itself.'), () => `${t('عوّض', 'Substitute')} ${M.m(`${v_('x')} = −1`)} ${t('في', 'into')} ${M.m(`f(${v_('x')})`)}`, () => M.m('(−1)<sup>3</sup> − 3 × (−1) = −1 + 3')] },
      { l: [() => t('ما الذي نحتاجه قبل أي حساب؟', 'What do we need before any computation?'), () => t('كل خطوة تحتاج ما قبلها: لا إشارة بلا مشتق، ولا جدول بلا إشارة.', 'Each step needs the one before: no sign without a derivative, no table without the sign.'), () => t('أولًا مجموعة التعريف، ثم النهايات عند الأطراف.', 'First the domain, then the limits at the ends.')] } ] };
  ['g9', 'bac'].forEach((st) => LESSONS[st].steps.forEach((s, i) => { const d = LAD[st][i]; if (!d) return; s.ladder = d.l; delete s.hints; if (s.twin) s.twin.ladder = d.twin || d.l; }));
  const RUNGS = [['إشارة', 'Nudge'], ['استراتيجية', 'Strategy'], ['خطوة محلولة', 'Worked step'], ['الحل الكامل', 'Full solution']];
  EM._lessons = LESSONS;
  const PHASES = [['لماذا؟', 'Why'], ['المفهوم', 'Idea'], ['مثال', 'Example'], ['موجّه', 'Guided'], ['مستقل', 'Solo'], ['إصلاح', 'Fix']];

  /* ---------- renderers ---------- */
  const R = {};
  R.try = R.choice = (s, x) => `<div class="qtext">${x.q()}</div>${s.type === 'try' ? `<span class="tag">${icon('bulb', 12)} ${t('جرّب أولًا، لا علامات هنا', 'Try first — no marks here')}</span>` : ''}
    <div class="opts">${x.opts().map((o, i) => `<button class="card opt" data-i="${i}"><span class="key">${t('أبجد'[i], 'ABCD'[i])}</span><span class="grow">${o[0]}</span></button>`).join('')}</div>`;
  R.input = (s, x) => `<div class="qtext">${x.q()}</div>${answerBox(s.frac)}`;
  R.fade = (s, x) => `<div class="card ruled fade">${x.lines().map((l, i) => `<div class="fl"><i class="num">${i + 1}</i><span>${l}</span></div>`).join('')}
    <div class="fl ask"><i class="num">${x.lines().length + 1}</i><span>${x.ask()}</span>${answerBox(s.frac)}</div></div><p class="cap muted">${t('أكمل الخطوة الأخيرة. في المرة القادمة نخفي خطوة أخرى.', 'Finish the last step. Next time we hide one more.')}</p>`;
  R.fracbar = (s) => { const g = gcd(s.n, s.d), divs = [1, 2, 3, 4, 6, 8, 9, 12].filter((k) => g % k === 0);
    return `<div class="qtext">${t(`هذا الشريط يمثّل ${F(s.n, s.d)}. اجمع الخانات في مجموعات متساوية:`, `This bar shows ${F(s.n, s.d)}. Group the cells equally:`)}</div>
      <div class="fbar" dir="ltr" data-n="${s.n}" data-d="${s.d}">${Array.from({ length: s.d }, (_, i) => `<i class="${i < s.n ? 'on' : ''}"></i>`).join('')}</div>
      <div class="fbar-read" dir="ltr"></div>
      <div class="row cz-row" style="justify-content:center;margin:8px 0">${divs.map((k) => `<button class="chip ${k === 1 ? 'on' : ''}" data-k="${k}">${t('مجموعات من', 'groups of')} <b class="num">${k}</b></button>`).join('')}</div>
      <div class="rule card" hidden>${icon('sparkle', 18)}<span>${t(`القاعدة: نقسم البسط والمقام على العدد نفسه. أكبر عدد ممكن (هنا ${M.m(g)}) يعطي الكسر المختزل في خطوة واحدة.`, `Rule: divide top and bottom by the same number. The largest one (here ${g}) reduces in one step.`)}</span></div>`; };
  R.categorize = (s, x) => `<div class="qtext">${x.q()}</div><div class="pool" role="group" aria-label="${t('الكسور', 'Fractions')}">${s.items.map(([a, b], i) => `<button type="button" class="chip dz" data-i="${i}" aria-pressed="false" aria-label="${a}/${b}">${F(a, b)}</button>`).join('')}</div>
    <div class="bins">${x.bins().map((b, i) => `<div class="bin card" data-b="${i}"><button type="button" class="bin-t" aria-label="${t('ضع الكسر المختار في', 'Put the chosen fraction in')}: ${b}">${b}</button><div class="bin-in"></div></div>`).join('')}</div><p class="cap muted">${t('اسحب الكسر، أو انقره ثم انقر اسم الصندوق. يعمل بلوحة المفاتيح أيضًا.', 'Drag a fraction, or tap it and then the box name. Works with the keyboard too.')}</p>`;
  R.order = (s, x) => { const it = x.items(); const sh = [2, 0, 4, 1, 3];
    return `<div class="qtext">${x.q()}</div><ol class="ord">${sh.map((k) => `<li class="card" data-k="${k}"><span class="grip" aria-hidden="true">⋮⋮</span><span class="grow">${it[k]}</span><span class="ud"><button data-up aria-label="${t('أعلى', 'Up')}">▲</button><button data-dn aria-label="${t('أسفل', 'Down')}">▼</button></span></li>`).join('')}</ol>`; };
  R.graph = (s, x) => `<div class="qtext">${x.q()}</div><div class="card gbox"><svg class="gsvg" viewBox="0 0 320 230" dir="ltr" role="img" aria-label="${t('منحني التابع والمماس عند النقطة', 'The curve and the tangent at the point')}"></svg></div>
    <label class="g-rl cap muted" dir="ltr"><span>${M.m(v_('x'))}</span><input type="range" class="g-range" min="-2.2" max="2.2" step="0.1" value="-1.8" aria-label="${t('موضع النقطة على محور x', 'Point position on the x-axis')}"></label><div class="gread b2" dir="auto" role="status" aria-live="polite"></div>`;
  R.signtable = (s, x) => `<div class="qtext">${x.q()}</div><div class="card stbl" dir="ltr"><table><tr><th>${v('x')}</th><td>−∞</td><td></td><td>−1</td><td></td><td>1</td><td></td><td>+∞</td></tr>
    <tr><th>f′(${v('x')})</th><td></td>${[']−∞ , −1[', ']−1 , 1[', ']1 , +∞['].map((iv, k) => `<td class="sc" data-c="${k}"><button type="button" class="sc-b" aria-label="${t('إشارة f′ على', 'Sign of f′ on')} ${iv}">?</button></td>${k < 2 ? '<td>0</td>' : ''}`).join('')}<td></td></tr>
    <tr class="frow"><th>f(${v('x')})</th><td></td><td class="ar" data-a="0"></td><td class="fv">2</td><td class="ar" data-a="1"></td><td class="fv">−2</td><td class="ar" data-a="2"></td><td></td></tr></table></div>`;

  /* ---------- feedback visuals per direction ---------- */
  const mark = (ok) => { const d = EM.state.dir;
    if (d === 'A') return ok ? `<span class="stamp fb-stamp">${t('ممتاز', 'Great')}</span>` : `<svg class="fb-ink" width="64" height="44" viewBox="0 0 64 44"><path d="M8 30 C12 8 52 4 56 20 C60 36 20 42 10 30" fill="none" stroke="var(--red)" stroke-width="3" stroke-linecap="round"/></svg>`;
    if (d === 'B') return ok ? `<span class="stamp fb-stamp">✦</span>` : `<span class="fb-tile">${icon('refresh', 22)}</span>`;
    return ok ? `<span class="stamp fb-stamp">${icon('check', 30)}</span>` : `<span class="fb-orb">${icon('refresh', 22)}</span>`; };

  /* ---------- the lesson screen ---------- */
  EM.screen('lesson', { title: 'الدرس (حلقة المحطة)', group: 'player',
    render: () => { const L = LESSONS[EM.state.stage];
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button>
        <div class="pl-prog">${PHASES.map((p, i) => `<span class="pp" data-p="${i}"><i></i><small>${t(p[0], p[1])}</small></span>`).join('')}</div>
        <button class="iconbtn pl-hint" aria-label="${t('تلميح', 'Hint')}" disabled>${icon('hint', 22)}</button></header>
        <div class="body pl-body"><div class="pl-step"></div></div>
        <div class="pl-foot"><div class="pl-fb" hidden role="status" aria-live="polite"></div><div class="pl-kp"></div><div class="pl-act"><div class="pl-comp"></div>${btn(t('تحقّق', 'Check'), { attrs: 'data-check disabled' })}</div></div>`; },
    mount(el, p) {
      const L = LESSONS[EM.state.stage]; const queue = L.steps.map((s) => ({ s, x: s })); let qi = Math.min(Number(p && p.at) || 0, L.steps.length - 1), tries = 0, hintN = 0, done = false;
      const log = []; const stepEl = el.querySelector('.pl-step'), fb = el.querySelector('.pl-fb'), kpEl = el.querySelector('.pl-kp'), checkB = el.querySelector('[data-check]'), hintB = el.querySelector('.pl-hint');
      const comp = EM.companion.mount(el.querySelector('.pl-comp'), { size: 58, bubble: true });
      let getAns = () => null, cleanup = null, checker = null, idleT = 0;

      function progress(phase) { el.querySelectorAll('.pp').forEach((p) => { const k = Number(p.dataset.p); p.classList.toggle('done', k < phase); p.classList.toggle('on', k === phase); }); }
      function setCheck(enabled, label) { checkB.disabled = !enabled; if (label) checkB.querySelector('span').textContent = label; }

      function show() {
        if (cleanup) cleanup(); cleanup = null; fb.hidden = true; fb.className = 'pl-fb'; kpEl.innerHTML = ''; tries = 0; hintN = 0; hintB.disabled = true; hintB.setAttribute('aria-label', t('تلميح', 'Hint')); clearTimeout(idleT);
        const item = queue[qi]; if (!item) return finish();
        /* §6.4.1: no hint before the first attempt, except guided practice after 20 s idle */
        if (item.s.phase === 3 && (item.x.ladder || []).length) idleT = setTimeout(() => { if (queue[qi] === item && tries === 0 && !done) { hintB.disabled = false; comp.say(t('خذ تلميحًا إن أردت.', 'Take a hint if you like.')); } }, 20000);
        const s = item.s, x = item.x; progress(item.fix ? 5 : s.phase);
        stepEl.innerHTML = (item.fix ? `<span class="tag">${icon('wrench', 12)} ${t('نسخة جديدة من سؤال أخطأت فيه', 'A new version of a question you missed')}</span>` : '') + R[s.type](s, x);
        EM.anim(stepEl, [{ opacity: 0, transform: `translateX(${EM.state.lang === 'en' ? 24 : -24}px)` }, { opacity: 1, transform: 'none' }], { duration: 320 });
        setCheck(false, t('تحقّق', 'Check')); checker = null;
        const mountT = MOUNT[s.type]; const r = mountT ? mountT(s, x) : {}; getAns = r.get || (() => null); cleanup = r.cleanup || null; checker = r.check || null;
        if (r.free) setCheck(r.ready === true, r.cta || t('تابع', 'Continue'));
        stepEl.closest('.body').scrollTop = 0;
      }
      const MOUNT = {
        choice: (s, x) => { let sel = null; stepEl.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => { if (done) return; sel = Number(o.dataset.i); stepEl.querySelectorAll('.opt').forEach((p) => p.classList.toggle('sel', p === o)); setCheck(true); EM.feedback('tap'); }));
          return { get: () => sel, check: (a) => { const o = x.opts()[a]; return o[1] ? { ok: true } : { ok: false, fb: o[2], pick: a }; } }; },
        try: (s, x) => MOUNT.choice(s, x),
        input: (s, x) => { kpEl.innerHTML = keypad({ frac: s.frac }); const k = bindKeypad(el, s.frac, (vals) => setCheck(vals.every((q) => q !== ''))); return { get: k.get, check: x.check || s.check, clear: k.clear }; },
        fade: (s, x) => MOUNT.input(s, x),
        fracbar: (s) => { const bar = stepEl.querySelector('.fbar'), read = stepEl.querySelector('.fbar-read'), g = gcd(s.n, s.d); let found = false;
          const set = (k) => { bar.style.setProperty('--k', k); bar.querySelectorAll('i').forEach((c, i) => c.classList.toggle('cut', (i + 1) % k === 0 && i < s.d - 1));
            read.innerHTML = M.m(`${M.frac(s.n, s.d)} = ${M.frac(`${s.n} ÷ ${k}`, `${s.d} ÷ ${k}`)} = ${M.frac(s.n / k, s.d / k)}`);
            if (k === g && !found) { found = true; stepEl.querySelector('.rule').hidden = false; EM.anim(stepEl.querySelector('.rule'), [{ opacity: 0, transform: 'scale(.95)' }, { opacity: 1, transform: 'none' }], { duration: 360 }); EM.feedback('correct'); setCheck(true, t('فهمت، تابع', 'Got it, continue')); } };
          stepEl.querySelectorAll('[data-k]').forEach((b) => b.addEventListener('click', () => { stepEl.querySelectorAll('[data-k]').forEach((x2) => x2.classList.toggle('on', x2 === b)); set(Number(b.dataset.k)); EM.feedback('tap'); }));
          set(1); return { free: true, ready: false, cta: t('جد أكبر مجموعة', 'Find the largest group') }; },
        categorize: (s) => { const place = {}; let picked = null;
          const move = (chip, bin) => { bin.querySelector('.bin-in').appendChild(chip); place[chip.dataset.i] = Number(bin.dataset.b); chip.classList.remove('picked'); chip.setAttribute('aria-pressed', 'false'); picked = null; EM.feedback('tap'); chip.focus({ preventScroll: true });
            setCheck(Object.keys(place).length === s.items.length); EM.anim(chip, [{ transform: 'scale(1.15)' }, { transform: 'none' }], { duration: 220 }); };
          stepEl.querySelectorAll('.dz').forEach((c) => {
            c.addEventListener('click', (e) => { e.stopPropagation(); picked = c; stepEl.querySelectorAll('.dz').forEach((d) => { d.classList.toggle('picked', d === c); d.setAttribute('aria-pressed', String(d === c)); }); });
            c.addEventListener('pointerdown', (e) => { const r0 = c.getBoundingClientRect(), z = document.getElementById('phone').style.zoom || 1; let moved = false; c.setPointerCapture(e.pointerId);
              const mv = (ev) => { const dx = (ev.clientX - e.clientX) / z, dy = (ev.clientY - e.clientY) / z; if (Math.hypot(dx, dy) > 6) moved = true; c.style.transform = `translate(${dx}px,${dy}px) scale(1.08)`; c.classList.add('drag'); };
              const up = (ev) => { c.removeEventListener('pointermove', mv); c.removeEventListener('pointerup', up); c.style.transform = ''; c.classList.remove('drag');
                if (!moved) return; const tgt = [...stepEl.querySelectorAll('.bin')].find((b) => { const r = b.getBoundingClientRect(); return ev.clientX > r.left && ev.clientX < r.right && ev.clientY > r.top && ev.clientY < r.bottom; });
                if (tgt) move(c, tgt); };
              c.addEventListener('pointermove', mv); c.addEventListener('pointerup', up); }); });
          stepEl.querySelectorAll('.bin').forEach((b) => b.addEventListener('click', () => picked && move(picked, b)));
          return { get: () => place, check: (p) => { const bad = s.items.filter(([a, b2, nr], i) => p[i] !== nr); bad.forEach(([a, b2]) => {});
            return bad.length ? { ok: false, fb: t(`راجع: ${bad.map(([a, b2]) => F(a, b2)).join('، ')}. الكسر مختزل إذا لم يكن للبسط والمقام قاسم مشترك غير 1.`, `Check: ${bad.map(([a, b2]) => F(a, b2)).join(', ')}. A fraction is reduced when top and bottom share no divisor but 1.`), bad: bad.map((q) => s.items.indexOf(q)) } : { ok: true }; } }; },
        order: (s) => { const ol = stepEl.querySelector('.ord'); setCheck(true);
          const swap = (li, dir) => { const sib = dir < 0 ? li.previousElementSibling : li.nextElementSibling; if (!sib) return; const first = li.getBoundingClientRect().top;
            dir < 0 ? ol.insertBefore(li, sib) : ol.insertBefore(sib, li); EM.anim(li, [{ transform: `translateY(${(first - li.getBoundingClientRect().top) / (document.getElementById('phone').style.zoom || 1)}px)` }, { transform: 'none' }], { duration: 220 }); EM.feedback('tap'); };
          ol.querySelectorAll('li').forEach((li) => { li.querySelector('[data-up]').onclick = () => swap(li, -1); li.querySelector('[data-dn]').onclick = () => swap(li, 1);
            li.querySelector('.grip').addEventListener('pointerdown', (e) => { li.setPointerCapture(e.pointerId); li.classList.add('drag'); const z = document.getElementById('phone').style.zoom || 1;
              const mv = (ev) => { const others = [...ol.children].filter((o) => o !== li); const y = ev.clientY; const after = others.find((o) => { const r = o.getBoundingClientRect(); return y < r.top + r.height / 2; }); after ? ol.insertBefore(li, after) : ol.appendChild(li); };
              const up = () => { li.classList.remove('drag'); li.removeEventListener('pointermove', mv); li.removeEventListener('pointerup', up); EM.feedback('tap'); };
              li.addEventListener('pointermove', mv); li.addEventListener('pointerup', up); }); });
          return { get: () => [...ol.children].map((li) => Number(li.dataset.k)), check: (a) => { /* any valid study order: the domain first, derivative → sign → table, and the limits before the table (they fill its ends) */
            const at = (k) => a.indexOf(k), valid = at(0) === 0 && at(2) < at(3) && at(3) < at(4) && at(1) < at(4); const wrongAt = valid ? -1 : Math.max(0, a.findIndex((k, i) => k !== i));
            return valid ? { ok: true } : { ok: false, fb: t(`الخطوة ${wrongAt + 1} ليست في مكانها. قبل أن ندرس الإشارة نحتاج المشتق، وقبل كل شيء مجموعة التعريف.`, `Step ${wrongAt + 1} is out of place. Before the sign we need the derivative, and first of all the domain.`) }; } }; },
        graph: () => { const svg = stepEl.querySelector('.gsvg'), read = stepEl.querySelector('.gread'); const f = (x) => x * x * x - 3 * x, df = (x) => 3 * x * x - 3;
          const X = (x) => 160 + x * 62, Y = (y) => 115 - y * 34; let px = -1.8; const found = new Set();
          let curve = ''; for (let x = -2.3; x <= 2.3001; x += .05) curve += (curve ? 'L' : 'M') + X(x).toFixed(1) + ' ' + Y(f(x)).toFixed(1);
          let draw = () => { const y = f(px), m = df(px), h = Math.abs(m) < .25, col = h ? 'var(--star-c,#E8A100)' : m > 0 ? 'var(--ok)' : 'var(--red)';
            const x1 = px - 1.1, x2 = px + 1.1;
            svg.innerHTML = `<g stroke="var(--line)" stroke-width="1">${[-2, -1, 1, 2].map((k) => `<path d="M${X(k)} 8V222"/>`).join('')}${[-2, -1, 1, 2].map((k) => `<path d="M8 ${Y(k)}H312"/>`).join('')}</g>
              <path d="M8 ${Y(0)}H312M${X(0)} 8V222" stroke="var(--ink-2)" stroke-width="1.4"/><path d="${curve}" fill="none" stroke="var(--pri)" stroke-width="3.5" stroke-linecap="round"/>
              ${[...found].map((k) => `<circle cx="${X(k)}" cy="${Y(f(k))}" r="7" fill="var(--star-c,#E8A100)" opacity=".5"/>`).join('')}
              <path d="M${X(x1)} ${Y(y + m * (x1 - px))}L${X(x2)} ${Y(y + m * (x2 - px))}" stroke="${col}" stroke-width="3" stroke-linecap="round"/>
              <circle class="gpt" cx="${X(px)}" cy="${Y(y)}" r="11" fill="${col}" stroke="var(--paper)" stroke-width="3"/>`;
            read.innerHTML = `<span class="pill-s" style="background:color-mix(in srgb, ${col} 18%, transparent)">${M.m(`f′(${px.toFixed(1).replace('-', '−')}) = ${m.toFixed(1).replace('-', '−')}`)} · ${h ? t('مماس أفقي!', 'Horizontal tangent!') : m > 0 ? t('التابع متزايد هنا', 'Increasing here') : t('التابع متناقص هنا', 'Decreasing here')}</span> <span class="cap muted">${t('وجدت', 'Found')} ${found.size}/2</span>`;
            if (h) { const k = Math.round(px); if (!found.has(k)) { found.add(k); EM.feedback('correct'); comp.say(found.size === 2 ? t('اثنتان: عند −1 و1. هناك يتغير الاتجاه.', 'Two: at −1 and 1. That’s where direction changes.') : t('واحدة. هناك أخرى.', 'One. There’s another.')); if (found.size === 2) setCheck(true, t('تابع', 'Continue')); } } };
          const zoom = () => Number(document.getElementById('phone').style.zoom || 1);
          const toX = (ev) => { const r = svg.getBoundingClientRect(); const sx = (ev.clientX - r.left) / r.width * 320; return Math.max(-2.2, Math.min(2.2, (sx - 160) / 62)); };
          let drag = false; svg.addEventListener('pointerdown', (e) => { drag = true; svg.setPointerCapture(e.pointerId); px = toX(e); const near = [-1, 1].find((k) => Math.abs(px - k) < .12); if (near !== undefined) px = near; draw(); });
          svg.addEventListener('pointermove', (e) => { if (!drag) return; px = toX(e); const near = [-1, 1].find((k) => Math.abs(px - k) < .12); if (near !== undefined) px = near; draw(); });
          svg.addEventListener('pointerup', () => { drag = false; });
          /* the keyboard and switch alternative to dragging (WCAG 2.5.7): a slider that moves the same point */
          const rg = stepEl.querySelector('.g-range'); const draw0 = draw; draw = () => { draw0(); rg.value = px.toFixed(1); };
          rg.addEventListener('input', () => { px = Number(rg.value); const near = [-1, 1].find((k) => Math.abs(px - k) < .12); if (near !== undefined) px = near; draw(); });
          draw();
          return { free: true, ready: false, cta: t('جد المماسين الأفقيين', 'Find both horizontal tangents') }; },
        signtable: () => { const st = ['?', '?', '?']; const ans = ['+', '−', '+'];
          stepEl.querySelectorAll('.sc').forEach((c) => c.addEventListener('click', () => { const i = Number(c.dataset.c); st[i] = st[i] === '+' ? '−' : '+'; c.querySelector('.sc-b').textContent = st[i]; c.classList.toggle('pos', st[i] === '+'); c.classList.toggle('neg', st[i] === '−'); EM.feedback('tap');
            stepEl.querySelectorAll('.ar').forEach((a, k) => a.textContent = st[k] === '+' ? '↗' : st[k] === '−' ? '↘' : ''); setCheck(st.every((q) => q !== '?')); }));
          return { get: () => st.slice(), check: (a) => { const bad = a.findIndex((q, i) => q !== ans[i]); return bad < 0 ? { ok: true } : { ok: false, fb: t(`جرّب قيمة من المجال ${bad === 0 ? M.m(']−∞ , −1[') + '، مثل −2' : bad === 1 ? M.m(']−1 , 1[') + '، مثل 0' : M.m(']1 , +∞[') + '، مثل 2'}: ${bad === 0 ? M.m('3(−3)(−1) = 9') : bad === 1 ? M.m('3(−1)(1) = −3') : M.m('3(1)(3) = 9')}.`, `Test a value in that interval (e.g. ${bad === 0 ? '−2' : bad === 1 ? '0' : '2'}).`) }; } }; },
      };

      function verdict(res) {
        const item = queue[qi], s = item.s, x = item.x; tries++;
        if (s.type === 'try') { // discovery: no marks, always explain
          EM.feedback(res.ok ? 'correct' : 'tap'); showFb(res.ok, `${res.ok ? '' : (res.fb ? res.fb + '<br>' : '')}${s.after()}`, true, true); return; }
        if (res.ok) { log.push({ s, ok: true, first: tries === 1 && hintN === 0, fix: item.fix, revealed: !!item.solved }); EM.feedback('correct');
          showFb(true, item.solved ? `<div class="cap">${t('رأيت الحل الكامل، فلا تُحسب هذه صحيحة في الإتقان.', 'You saw the full solution, so this does not count toward mastery.')}</div>` : '', true); return; }
        EM.feedback('wrong');
        if (res.pick !== undefined) stepEl.querySelectorAll('.opt')[res.pick].classList.add('bad');
        if (res.bad) res.bad.forEach((i) => { const c = stepEl.querySelector(`.dz[data-i="${i}"]`); if (c) c.classList.add('bad'); });
        if (tries === 1) { hintB.disabled = false; showFb(false, `<b>${t('هذا ما تعنيه إجابتك:', 'What your answer means:')}</b> ${res.fb || ''}`, false); return; }
        log.push({ s, ok: false, fix: item.fix }); queueTwin(item);
        const right = s.type === 'choice' ? x.opts().find((o) => o[1])[0] : x.answer ? x.answer() : '';
        showFb(false, `${res.fb || ''}${right ? `<div class="sol">${t('الإجابة:', 'Answer:')} ${right}</div>` : ''}${x.why ? whyLine(x, true) : ''}<div class="cap muted">${t('سيعود إليك سؤال مثله بأرقام جديدة في جولة الإصلاح.', 'A similar question with new numbers comes back in the fix round.')}</div>`, true);
      }
      function queueTwin(item) { if (!item.fix && item.s.twin && !item.twinQ) { item.twinQ = true; queue.push({ s: item.s, x: Object.assign({}, item.s, item.s.twin), fix: true }); } }
      function showFb(ok, html, final, neutral) {
        fb.hidden = false; fb.className = `pl-fb ${neutral ? 'neutral' : ok ? 'ok' : 'bad'}`;
        const head = neutral ? t('لاحظ', 'Notice') : ok ? EM.companion.line('correct') : final ? t('لنصلحها لاحقًا', 'We’ll fix it later') : t('ليس بعد', 'Not yet');
        fb.innerHTML = `<div class="row" style="gap:12px;align-items:flex-start">${neutral ? `<span class="fb-orb">${icon('bulb', 22)}</span>` : mark(ok)}<div class="grow"><b class="h2">${head}</b><div class="b2">${html || (ok ? whyLine(queue[qi].x) : '')}</div></div></div>`;
        EM.anim(fb, [{ transform: 'translateY(30px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 300, easing: 'cubic-bezier(.2,1.3,.4,1)' });
        const st = fb.querySelector('.fb-stamp'); if (st) EM.anim(st, [{ transform: 'scale(2.2) rotate(-30deg)', opacity: 0 }, { transform: 'scale(.92) rotate(-12deg)', opacity: 1 }, { transform: 'rotate(-12deg)' }], { duration: 420, easing: 'cubic-bezier(.3,1.4,.5,1)' });
        if (!ok && !final) { const q = stepEl.querySelector('.ans, .opts, .stbl, .bins, .ord'); if (q) EM.anim(q, [{ transform: 'translateX(0)' }, { transform: 'translateX(-8px)' }, { transform: 'translateX(7px)' }, { transform: 'translateX(-4px)' }, { transform: 'none' }], { duration: 360 }); }
        if (final) { setCheck(true, t('تابع', 'Continue')); checkB.dataset.next = '1'; kpEl.innerHTML = ''; hintB.disabled = true; clearTimeout(idleT); }
        else { setCheck(true, t('حاول مرة أخرى', 'Try again')); checkB.dataset.retry = '1'; }
      }
      const whyLine = (x, open) => (x && x.why ? `<details class="why" ${open ? 'open' : ''}><summary>${t('لماذا؟', 'Why?')}</summary>${x.why()}</details>` : '');
      function finish() { done = true; const firstTry = log.filter((l) => !l.fix && l.first).length, graded = log.filter((l) => !l.fix).length;
        EM.replace('result', { correct: firstTry, total: graded, fixed: log.filter((l) => l.fix && l.ok).length, missed: log.filter((l) => !l.ok && !l.fix).length, shown: log.filter((l) => l.revealed && !l.fix).length }, 'up'); }

      checkB.addEventListener('click', () => {
        const item = queue[qi];
        if (checkB.dataset.next) { delete checkB.dataset.next; qi++; show(); return; }
        if (checkB.dataset.retry) { delete checkB.dataset.retry; fb.hidden = true; stepEl.querySelectorAll('.opt').forEach((o) => o.classList.remove('bad', 'sel')); stepEl.querySelectorAll('.dz.bad').forEach((o) => o.classList.remove('bad')); setCheck(!['choice', 'try'].includes(item.s.type), t('تحقّق', 'Check')); return; }
        if (!checker) { qi++; show(); return; } /* free steps */
        verdict(checker(getAns()));
      });
      /* the §6.4 ladder: nudge → strategy → worked step → full solution. The full solution means the item is not counted,
         and its twin is queued for the fix round. */
      hintB.addEventListener('click', () => { if (checkB.dataset.retry) checkB.click(); /* asking for a hint closes the "not yet" panel: the hint is the next attempt's help */
        const item = queue[qi], x = item.x, L = x.ladder || []; if (!L.length || hintN >= 4) return; hintN++; clearTimeout(idleT);
        if (hintN === 4) { item.solved = true; queueTwin(item); }
        const full = () => { const right = item.s.type === 'choice' ? x.opts().find((o) => o[1])[0] : x.answer ? x.answer() : '';
          return `${x.why ? `<div>${x.why()}</div>` : ''}${right ? `<div class="sol">${t('الإجابة:', 'Answer:')} ${right}</div>` : ''}<div class="cap muted">${item.twinQ ? t('بعد الحل الكامل لا يُحسب هذا السؤال صحيحًا، وتأتيك نسخة جديدة منه في جولة الإصلاح آخر المحطة.', 'After the full solution this item is not counted correct; a new version of it comes in the fix round at the end of the station.') : t('بعد الحل الكامل لا يُحسب هذا السؤال صحيحًا، وتعود المهارة في المراجعة.', 'After the full solution this item is not counted correct; the skill comes back in review.')}</div>`; };
        let card = stepEl.querySelector('.hintcard'); if (!card) { stepEl.insertAdjacentHTML('beforeend', `<div class="card hintcard" role="region" aria-label="${t('سلّم التلميحات', 'Hint ladder')}"><div class="row" style="gap:8px">${icon('hint', 18)}<b class="h2 grow">${t('تلميحات', 'Hints')}</b><span class="cap muted hc-n num"></span></div><ol class="ladder"></ol><p class="cap muted hc-note" style="margin:4px 0 0"></p></div>`); card = stepEl.querySelector('.hintcard'); }
        const k = hintN - 1; card.querySelector('ol').insertAdjacentHTML('beforeend', `<li class="b1 ${k === 3 ? 'full' : ''}"><span class="tag">${t(RUNGS[k][0], RUNGS[k][1])}</span> ${k < 3 ? L[k]() : full()}</li>`);
        EM.anim(card.querySelector('ol').lastElementChild, [{ opacity: 0, transform: 'translateY(6px)' }, { opacity: 1, transform: 'none' }], { duration: 260 });
        card.querySelector('.hc-n').textContent = `${hintN}/4`;
        card.querySelector('.hc-note').textContent = hintN < 3 ? t('التلميحات مجانية. الإجابة بعدها لا تُحسب «من أول مرة».', 'Hints are free. An answer after a hint doesn’t count as “first try”.') : hintN === 3 ? t('الدرجة التالية تعرض الحل كاملًا، وعندها لا يُحسب السؤال صحيحًا.', 'The next rung shows the full solution; then the item is not counted correct.') : '';
        hintB.setAttribute('aria-label', hintN < 4 ? t(`التلميح التالي: ${RUNGS[hintN][0]}`, `Next hint: ${RUNGS[hintN][1]}`) : t('لا تلميحات أخرى', 'No more hints')); if (hintN >= 4) hintB.disabled = true;
        setTimeout(() => card.scrollIntoView({ block: 'end', behavior: EM.state.motion === 'reduced' ? 'auto' : 'smooth' }), 60); comp.set('hint'); EM.feedback('tap'); });
      show();
      return () => { clearTimeout(idleT); comp.destroy(); cleanup && cleanup(); };
    } });

  /* ---------- result ---------- */
  EM.screen('result', { title: 'النتيجة', group: 'player',
    render: (p) => { const L = LESSONS[EM.state.stage], c = p.correct ?? 4, n = p.total ?? 5, pct = Math.round((c / n) * 100), dir = EM.state.dir, bac = EM.state.stage === 'bac';
      const fixed = Number(p.fixed || 0), xp = 10 + c * 5 + fixed * 20; /* §10.1: 10 per station, +5 per first-try answer, +20 per fixed mistake. XP measures effort, not mastery */
      /* §7: FAMILIAR needs ≥ 70% right among independent attempts (no hint, no revealed answer). One station is all the evidence we have here */
      const familiar = n > 0 && c / n >= 0.7, lvl = familiar ? 1 : 0;
      const D = EM.data, rNow = bac && D.readiness ? D.readiness() : 0, rGain = bac && D.readinessGain ? D.readinessGain() : 0;
      const hero = dir === 'A' ? `<span class="stamp big-stamp">${t('أُنجزت', 'Done')}<br><small class="num">${c}/${n}</small></span>`
        : dir === 'B' ? `<div class="res-ros">${ui.rosette(Math.min(12, 6 + c), 12, 150)}</div>` : `<svg class="res-sky" width="220" height="150" viewBox="0 0 220 150" style="overflow:visible">${[[30, 110], [70, 60], [110, 85], [150, 30], [190, 70]].map(([x, y], i, a) => `${i ? `<path d="M${a[i - 1][0]} ${a[i - 1][1]}L${x} ${y}" stroke="var(--star-c)" stroke-width="2" style="animation-delay:${i * 180}ms" class="rs-ln"/>` : ''}<g transform="translate(${x} ${y}) scale(${i === 3 ? .34 : .22})"><path d="M0 -46 C6 -8 8 -6 46 0 C8 6 6 8 0 46 C-6 8 -8 6 -46 0 C-8 -6 -6 -8 0 -46Z" fill="var(--star-c)" class="rs-st" style="animation-delay:${i * 180}ms"/></g>`).join('')}</svg>`;
      return `${ui.status()}<div class="body res"><div class="res-hero">${hero}<div class="res-comp"></div></div>
        <h1 class="d1" style="text-align:center;margin:6px 0 2px">${t(L.title[0], L.title[1])}</h1><p class="muted b1" style="text-align:center;margin:0 0 14px">${pct >= 80 ? t('محطة نظيفة.', 'A clean station.') : t('أنهيتها، وبقي ما نصلحه.', 'Done, with a few things to fix.')}</p>
        <div class="res-grid">${[[t('من أول مرة', 'First try'), `${c}/${n}`], ['XP', `+${xp}`], [t('أُصلح', 'Fixed'), fixed]].map(([a, b]) => `<div class="card rg"><b class="d2 num">${b}</b><span class="cap muted">${a}</span></div>`).join('')}</div>
        <div class="card skill"><div class="row"><span class="grow"><small class="cap muted">${t('المهارة', 'Skill')}</small><b class="h2" style="display:block">${t(L.skill[0], L.skill[1])}</b></span>
          <span class="lv" role="img" aria-label="${familiar ? t('مألوفة', 'Familiar') : t('محاولة', 'Attempted')}">${['○', '◔', '◑', '●'].map((s, i) => `<i class="${i === lvl ? 'now' : i < lvl ? 'past' : ''}">${s}</i>`).join('')}</span></div>
          <p class="b2 muted" style="margin:6px 0 0">${familiar ? t(`صارت «مألوفة»: ${c} من ${n} صحيحة من أول مرة، بلا تلميح (70% فأكثر). تصبح «متمكّنة» عند 85% في آخر 6 محاولات مستقلة، مع إجابتين صحيحتين من أول مرة في يومين مختلفين.`, `Now “familiar”: ${c} of ${n} right first time, with no hint (70% or more). It becomes “proficient” at 85% over the last 6 independent attempts, with two first-try answers on two different days.`) : t(`ما زالت «محاولة»: ${c} من ${n} صحيحة من أول مرة. تصبح «مألوفة» عند 70% في المحاولات المستقلة؛ الإجابات بعد تلميح أو بعد رؤية الحل تُسجَّل ولا تُحسب.`, `Still “attempted”: ${c} of ${n} right first time. It becomes “familiar” at 70% of independent attempts; answers after a hint or a shown solution are logged but not counted.`)}</p>${p.shown ? `<p class="cap muted" style="margin:4px 0 0">${(Number(p.shown) === 1 ? t('رأيت الحل الكامل في سؤال واحد، فلم يُحسب، وجاءت نسخته الجديدة في جولة الإصلاح.', 'You saw the full solution in one question, so it was not counted; its new version came in the fix round.') : t(`رأيت الحل الكامل في ${p.shown} أسئلة، فلم تُحسب، وجاءت نسخها الجديدة في جولة الإصلاح.`, `You saw the full solution in ${p.shown} questions, so they were not counted; their new versions came in the fix round.`))}</p>` : ''}${bac ? `<div class="insight b2" style="margin-top:8px;display:flex;gap:8px">${icon('target', 18)}<span>${t(`جاهزيتك الآن ${M.pct(rNow)}. هذه المحطة تضيف ${M.pct(rGain, 1)} حين تصبح المهارة «متمكّنة» (§7)، لا قبل ذلك.`, `Readiness now ${M.pct(rNow)}. This station adds ${M.pct(rGain, 1)} once the skill is proficient (§7), not before.`)}</span></div>` : ''}</div>
        ${p.missed ? `<div class="card row" style="gap:10px;margin-top:10px"><span class="oc-ic">${icon('wrench', 20)}</span><span class="grow b2">${t(`${p.missed} في دفتر الأخطاء. تعود بنسخ جديدة في المراجعة.`, `${p.missed} in your mistakes notebook. They come back as new versions.`)}</span></div>` : ''}</div>
        <div class="foot col" style="gap:8px">${btn(t('تابع المسار', 'Back to the path'), { block: true, attrs: 'data-go="home" data-how="fade"' })}${btn(t('راجع الحلول', 'Review the solutions'), { kind: 'ghost', block: true, attrs: 'data-review' })}</div>`; },
    mount(el, p) { const c = EM.companion.mount(el.querySelector('.res-comp'), { size: 96, bubble: true, react: false });
      /* every graded step with its answer and why, so the student can read the solutions after the station */
      el.querySelector('[data-review]').addEventListener('click', () => { const L = LESSONS[EM.state.stage];
        const rows = L.steps.filter((s) => s.type !== 'try' && s.type !== 'fracbar' && s.type !== 'graph').map((s, i) => { const q = s.q ? s.q() : s.lines ? `${s.lines().slice(-2).join(' · ')} ${s.ask()}` : '';
          const a = s.type === 'choice' ? s.opts().find((o) => o[1])[0] : s.answer ? s.answer() : '';
          return `<li class="card rv-s"><b class="cap muted">${t('السؤال', 'Question')} ${i + 1}</b><div class="b1">${q}</div><div class="sol b2"><b>${t('الإجابة:', 'Answer:')}</b> ${a}</div>${s.why ? `<div class="cap muted">${s.why()}</div>` : ''}</li>`; }).join('');
        ui.sheet(`<b class="h1">${t('الحلول', 'Solutions')}</b><ol class="rv-list">${rows}</ol>${btn(t('إغلاق', 'Close'), { kind: 'ghost', block: true, attrs: 'data-close' })}`); });
      setTimeout(() => { const good = (Number(p.correct ?? 4)) / (Number(p.total ?? 5)) >= .8; c.set(good ? 'streak' : 'wave', good ? t('هذه كانت جيدة فعلًا.', 'That was genuinely good.') : t('أنهيتها. الأخطاء صارت خطة مراجعة.', 'Done. The mistakes are now a review plan.')); EM.feedback('reward'); }, 500);
      el.querySelectorAll('.rg b').forEach((b, i) => EM.anim(b, [{ transform: 'translateY(12px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 420, delay: 300 + i * 120, fill: 'backwards' }));
      return () => c.destroy(); } });

  const css = document.createElement('style');
  css.textContent = `
  .pl-top{display:flex;align-items:center;gap:6px;padding:0 8px 6px;flex:none}.pl-prog{flex:1;display:flex;gap:4px}
  .pp{flex:1;display:flex;flex-direction:column;gap:3px;align-items:center}.pp i{display:block;width:100%;height:8px;border-radius:4px;background:var(--line);transition:background .3s}.pp small{font-size:calc(var(--fs)*10px);color:var(--ink-2);white-space:nowrap}
  .pp.done i{background:var(--ok)}.pp.on i{background:var(--pri)}.pp.on small{color:var(--pri);font-weight:700}body.fs-large .pp small{display:none}
  .pl-hint:disabled{opacity:.35}.pl-body{padding-top:8px}.qtext{font:600 calc(var(--fs)*19px)/1.6 var(--font-display);margin:8px 0 14px}.qtext .math{font-size:1.15em}
  .opts{display:flex;flex-direction:column;gap:10px}.opt{display:flex;align-items:center;gap:12px;min-height:64px;text-align:start;font-size:calc(var(--fs)*18px);transition:transform .12s, box-shadow .2s}
  .opt .key{width:32px;height:32px;flex:none;display:grid;place-items:center;border-radius:10px;font:700 calc(var(--fs)*14px) var(--font-display);box-shadow:inset 0 0 0 1.5px var(--line)}
  .opt.sel{box-shadow:inset 0 0 0 2.5px var(--pri) !important}.opt.sel .key{background:var(--pri);color:var(--on-pri)}.opt.bad{box-shadow:inset 0 0 0 2.5px var(--red) !important;background:var(--bad-bg) !important}
  .pl-comp{flex:none;width:58px;margin-bottom:-4px}.pl-comp .comp-bubble{inset-inline-start:4px;max-width:260px}.pl-comp .comp-bubble::after{inset-inline-start:18px}
  .pl-foot{flex:none;position:relative}.pl-act{padding:8px 18px 24px;display:flex;gap:12px;align-items:flex-end}.pl-act .btn{flex:1}
  .pl-fb{margin:0 12px;padding:14px 16px;border-radius:20px 20px 0 0}.pl-fb.ok{background:var(--ok-bg)}.pl-fb.ok .h2{color:var(--ok)}.pl-fb.bad{background:var(--bad-bg)}.pl-fb.bad .h2{color:var(--red)}.pl-fb.neutral{background:var(--hl-2)}
  .pl-fb .sol{margin-top:6px;font-weight:600}.why summary{cursor:pointer;color:var(--ink);font-weight:700;text-decoration:underline;text-underline-offset:3px}
  .fb-stamp{flex:none}body[data-dir="A"] .fb-stamp{width:64px;height:64px;font-size:13px}body[data-dir="B"] .fb-stamp{width:56px;height:56px;font-size:22px}body[data-dir="C"] .fb-stamp{width:56px;height:56px}
  .fb-tile,.fb-orb{width:48px;height:48px;flex:none;display:grid;place-items:center;color:var(--red);background:var(--paper)}.fb-tile{clip-path:polygon(30% 0,70% 0,100% 30%,100% 70%,70% 100%,30% 100%,0 70%,0 30%)}.fb-orb{border-radius:50%}.pl-fb.neutral .fb-orb{color:var(--pri)}
  .ans{display:flex;justify-content:center;margin:14px 0}.ans .frac.big{font-size:30px;gap:4px}.slot{min-width:64px;min-height:46px;display:grid;place-items:center;border-radius:12px;font:600 28px "STIX Math",serif;background:var(--paper);box-shadow:inset 0 0 0 2px var(--line);padding:0 10px}
  .ans .frac.big>span:first-child{border-bottom:3px solid var(--ink);padding-bottom:6px}.ans .frac.big>span:last-child{padding-top:6px}.slot.on{box-shadow:inset 0 0 0 2.5px var(--pri)}.slot.wide{min-width:140px}
  .kp{display:grid;grid-template-columns:repeat(4,1fr);gap:6px;padding:6px 12px 0}.kp-k{min-height:50px;font:600 22px Inter;border-radius:12px;background:var(--paper);box-shadow:inset 0 0 0 1px var(--line),0 2px 0 var(--line);display:grid;place-items:center}
  .kp-k.fn{background:var(--hl-2);color:var(--ink)}.kp-k.wide{grid-column:span 2}.kfr{display:flex;flex-direction:column;gap:3px}.kfr i{display:block;width:16px;height:9px;border:2px solid currentColor;border-radius:2px}.kfr i.on{background:currentColor}
  body[data-dir="B"] .kp-k{border-radius:0;clip-path:polygon(8px 0,calc(100% - 8px) 0,100% 8px,100% calc(100% - 8px),calc(100% - 8px) 100%,8px 100%,0 calc(100% - 8px),0 8px)}
  body[data-dir="C"] .kp-k{border-radius:18px;backdrop-filter:blur(12px)}body[data-dir="A"] .kp-k{border-radius:6px 9px 7px 8px}
  .fade .fl{display:flex;align-items:center;gap:10px;min-height:46px;font-size:calc(var(--fs)*17px)}.fade .fl i{font-style:normal;font-size:12px;color:var(--ink-2);width:18px}.fade .ask{flex-wrap:wrap}.fade .ask .ans{margin:4px 0}
  .fbar{display:grid;grid-template-columns:repeat(18,1fr);gap:0;height:56px;border:2.5px solid var(--ink);border-radius:8px;overflow:hidden;margin:10px 0}.fbar i{background:var(--paper);border-inline-end:1px solid var(--line);transition:border-color .3s,border-width .3s}.fbar i.on{background:var(--pri)}.fbar i.cut{border-inline-end:3.5px solid var(--ink)}
  .fbar-read{text-align:center;font-size:22px;min-height:52px}.rule{display:flex;gap:10px;align-items:flex-start;margin-top:8px;font-weight:600}.rule .ic{color:var(--pri);margin-top:3px}
  .pool{display:flex;flex-wrap:wrap;gap:8px;justify-content:center;min-height:56px;margin-bottom:12px}.dz{font-size:20px;min-height:52px !important;padding:0 16px !important;touch-action:none;cursor:grab;user-select:none}.dz.picked{outline:3px solid var(--pri);outline-offset:2px}.dz.drag{z-index:20;position:relative;box-shadow:0 10px 24px rgba(0,0,0,.2)}
  .bins{display:grid;grid-template-columns:1fr 1fr;gap:10px}.bin{min-height:150px;display:flex;flex-direction:column;gap:8px}.bin-in{display:flex;flex-wrap:wrap;gap:6px}
  .ord{list-style:none;padding:0;display:flex;flex-direction:column;gap:8px}.ord li{display:flex;align-items:center;gap:10px;min-height:56px;padding:8px 12px !important}.ord li.drag{box-shadow:0 10px 24px rgba(0,0,0,.18),inset 0 0 0 2px var(--pri) !important}.grip{cursor:grab;touch-action:none;color:var(--ink-2);font-weight:700;padding:8px 4px}
  .ud{display:flex;gap:2px}.ud button{width:44px;height:48px;color:var(--ink-2);font-size:14px;border-radius:12px}.ud button:active{background:var(--hl-2)}
  .hintcard{margin-top:14px;box-shadow:inset 0 0 0 2px color-mix(in srgb,var(--hl) 70%,transparent) !important}.hintcard ol{margin:8px 0 0;padding-inline-start:22px;display:flex;flex-direction:column;gap:6px}
  .dz.bad{box-shadow:inset 0 0 0 2px var(--red) !important;color:var(--red)}
  .gbox{padding:6px !important}.gsvg{width:100%;display:block;touch-action:none;cursor:grab}.gread{margin-top:10px;text-align:center}.pill-s{display:inline-block;padding:6px 12px;border-radius:12px;font-weight:600}
  .stbl table{width:100%;border-collapse:collapse;text-align:center;font-family:"STIX Math",serif;font-size:18px}.stbl th{font-weight:400;font-style:italic;padding:8px 6px;border-inline-end:1.5px solid var(--ink)}.stbl td{padding:8px 2px;border-bottom:1px solid var(--line);min-width:24px}
  .stbl .sc{font-weight:700;font-size:22px;color:var(--ink-2);background:var(--hl-2);border-radius:10px}.stbl .sc.pos{color:var(--ok);background:var(--ok-bg)}.stbl .sc.neg{color:var(--red);background:var(--bad-bg)}.stbl .ar{font-size:26px;color:var(--pri)}.stbl .fv{font-size:15px}
  .rv-list{list-style:none;padding:0;margin:8px 0;display:flex;flex-direction:column;gap:8px;max-height:56vh;overflow:auto}.rv-s{display:flex;flex-direction:column;gap:4px;padding:10px 12px !important}
  .bin-t{min-height:48px;width:100%;font:700 calc(var(--fs)*14px) var(--font-display);color:var(--ink);background:var(--hl-2);border-radius:10px}.dz{background:var(--paper)}
  .stbl th{white-space:nowrap}.stbl .sc{padding:2px !important;background:none !important}.stbl .sc-b{min-width:48px;min-height:48px;width:100%;font:700 22px Inter;color:inherit;background:var(--hl-2);border-radius:10px}.stbl .sc.pos .sc-b{background:var(--ok-bg)}.stbl .sc.neg .sc-b{background:var(--bad-bg)}
  .g-rl{display:flex;align-items:center;gap:10px;margin-top:8px}.g-range{flex:1;min-height:48px;margin:0}
  .hintcard{scroll-margin-bottom:130px}.hintcard .ladder{list-style:none;padding:0;margin:8px 0 0;display:flex;flex-direction:column;gap:8px}.hintcard .ladder li.full{border-top:1px dashed var(--line);padding-top:8px}.hintcard .ladder .tag{margin-inline-end:6px}
  .res{display:flex;flex-direction:column}.res-hero{display:flex;justify-content:center;align-items:flex-end;gap:6px;padding:40px 0 4px;min-height:200px}
  .big-stamp{width:150px;height:150px;font-size:26px !important;line-height:1.2}.big-stamp small{font-size:18px}
  .res-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:8px}.rg{display:flex;flex-direction:column;align-items:center;gap:2px;padding:12px 6px !important}body.fs-large .res-grid{grid-template-columns:1fr}
  .skill{margin-top:10px}.lv{display:flex;gap:4px;font-size:22px;color:var(--ink-2)}.lv i{font-style:normal}.lv .now{color:var(--pri);transform:scale(1.25)}.lv .past{color:var(--ok)}
  .rs-ln{stroke-dasharray:80;stroke-dashoffset:80;animation:em-dr .5s forwards}.rs-st{opacity:0;animation:em-ap .4s forwards;transform-box:fill-box;filter:drop-shadow(0 0 6px var(--star-c))}@keyframes em-dr{to{stroke-dashoffset:0}}@keyframes em-ap{to{opacity:1}}
  .res-ros .pt.on{animation:em-ap .4s both}`;
  document.head.appendChild(css);
})();
