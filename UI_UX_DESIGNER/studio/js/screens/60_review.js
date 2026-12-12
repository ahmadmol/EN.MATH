/* Review: SCR-REV-01 mistakes notebook, SCR-REV-02 mistake detail, SCR-REV-04 choose how to review */
(function () {
  const { t, AR, M, frame, topbar, btn, chip, progress, companion, ico, icoFill, register } = K;
  const F = (a, b) => M.m(M.frac(a, b));
  const v = M.v;
  const bac = (html) => { document.body.classList.remove('stage-g9'); document.body.classList.add('stage-bac'); return html; };
  const chev = () => `<span style="color:var(--onSurfaceVariant);flex:none">${ico(AR ? 'chevL' : 'chevR', 20)}</span>`;

  document.head.insertAdjacentHTML('beforeend', `<style id="rv-css">
    .rv-wrap .btn svg { flex:none; }
    body.fs-large .rv-wrap .btn { white-space:normal; text-align:center; padding-top:10px; padding-bottom:10px; flex-shrink:1; }
    .rv-card { background:var(--surface); border-radius:20px; padding:14px 16px; box-shadow:var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
    .rv-card + .rv-card { margin-top:10px; }
    .rv-tag { display:inline-flex; align-items:center; gap:5px; min-height:28px; padding:2px 10px; border-radius:14px; font-size:var(--s12_5); font-weight:600; }
    .rv-tag svg { width:14px; height:14px; flex:none; }
    .rv-stat { flex:1; text-align:center; padding:4px 2px; }
    .rv-stat + .rv-stat { border-inline-start:1px solid color-mix(in srgb, currentColor 18%, transparent); }
    .rv-chips { display:flex; gap:8px; overflow:hidden; }
    .rv-chips .chip { height:40px; border-radius:20px; padding:0 14px; flex:none; }
    .rv-chips .chip:not(.sel) { background:var(--surface); box-shadow:inset 0 0 0 1px var(--outline); }
    body.fs-large .rv-chips { flex-wrap:wrap; }
    .rv-ans { flex:1; border-radius:16px; padding:12px 14px; display:flex; flex-direction:column; gap:6px; }
    .rv-opt { flex:1; min-height:72px; border-radius:16px; display:grid; place-items:center; background:var(--surface); box-shadow:inset 0 0 0 1.5px var(--outline); font-size:var(--s22); position:relative; }
    .rv-opt.sel { box-shadow:inset 0 0 0 2.5px var(--primary); background:var(--primaryContainer); }
    .rv-opt.right { box-shadow:inset 0 0 0 2.5px var(--correct); background:var(--correctContainer); }
    .rv-opt.dim { opacity:.5; }
    .rv-radio { display:flex; gap:14px; align-items:center; padding:14px 16px; border-radius:18px; background:var(--surface); box-shadow:inset 0 0 0 1.5px var(--outline); min-height:72px; }
    .rv-radio + .rv-radio { margin-top:10px; }
    .rv-radio.on { box-shadow:inset 0 0 0 2.5px var(--primary); background:var(--primaryContainer); color:var(--onPrimaryContainer); }
    .rv-radio .ri { width:44px; height:44px; border-radius:14px; display:grid; place-items:center; flex:none; background:var(--surfaceContainer); color:var(--onSurfaceVariant); }
    .rv-radio.on .ri { background:var(--primary); color:var(--onPrimary); }
    .rv-radio .r { width:22px; height:22px; border-radius:11px; flex:none; box-shadow:inset 0 0 0 2px var(--outline); }
    .rv-radio.on .r { background:var(--primary); box-shadow:inset 0 0 0 6px var(--primaryContainer), 0 0 0 2px var(--primary); }
    .rv-radio.off { opacity:.55; }
    .rv-meter { display:inline-flex; gap:3px; flex:none; }
    .rv-meter i { width:12px; height:8px; border-radius:3px; background:var(--surfaceContainerHigh); }
    .rv-meter i.on { background:var(--primary); }
    .rv-seg { display:flex; gap:8px; }
    .rv-seg > span { flex:1; min-height:48px; border-radius:14px; display:grid; place-items:center; font-weight:600; font-size:var(--s15); background:var(--surface); box-shadow:inset 0 0 0 1.5px var(--outline); }
    .rv-seg > span.on { background:var(--primary); color:var(--onPrimary); box-shadow:none; }
  </style>`);

  /* ---------- SCR-REV-01 mistakes notebook ---------- */
  const misTag = (name) => `<span class="rv-tag" style="background:var(--hintContainer);color:var(--hint)">${ico('bulb', 14)}${name}</span>`;
  const dueTag = (txt, now) => `<span class="rv-tag" style="${now ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:var(--surfaceContainer);color:var(--onSurfaceVariant)'}">${ico(now ? 'refresh' : 'clock', 14)}${txt}</span>`;
  const mistake = (q, yours, tag, due) => `<div class="rv-card">
      <div class="row" style="gap:12px;align-items:flex-start"><div class="grow t-body" style="font-weight:500">${q}</div>${chev()}</div>
      <div class="row fs-wrap" style="gap:8px;margin-top:10px;flex-wrap:wrap">
        <span class="rv-tag" style="background:var(--incorrectContainer);color:var(--incorrect)">${icoFill('x', 14)}${t('إجابتك', 'You')}&nbsp;<span style="color:var(--onSurface)">${yours}</span></span>
        ${misTag(tag)}${due}</div></div>`;
  const group = (name, n) => `<div class="row between" style="margin:18px 0 8px"><span class="t-label-l" style="color:var(--primary)">${name}</span><span class="t-label muted num">${n}</span></div>`;
  const notebookHero = (open, due, fixed) => `
    <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);padding:14px 12px 16px">
      <div class="row" style="align-items:flex-start">${[[open, t('مفتوحة', 'open')], [due, t('مستحقة اليوم', 'due today')], [fixed, t('أصلحتها', 'fixed')]].map(([n, l]) => `<div class="rv-stat"><div class="num" style="font-size:var(--s26);font-weight:700;line-height:1.2">${n}</div><div class="t-label" style="opacity:.85">${l}</div></div>`).join('')}</div>
      <div style="margin-top:12px;padding:0 6px" class="rv-wrap">${btn(t(`راجع الأخطاء المستحقة (${due})`, `Review due mistakes (${due})`), 'primary block', 'refresh')}</div>
    </div>`;
  const filters = (items) => `<div class="rv-chips" style="margin-top:14px">${items.map(([l, on]) => `<span class="chip ${on ? 'sel' : ''}">${l}</span>`).join('')}</div>`;
  const notebookTop = () => topbar({ title: t('دفتر الأخطاء', 'Mistakes notebook'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` });
  register('SCR-REV-01', {
    stage: 'g9', group: 'review', title: 'Mistakes notebook', variants: ['en', 'fs2', 'en-dark'],
    states: {
      default: () => frame(`
        ${notebookHero(8, 3, 5)}
        ${filters([[t('الكل · 8', 'All · 8'), 1], [t('مستحقة · 3', 'Due · 3')], [t('حسب المهارة', 'By skill')], [t('أُصلحت', 'Fixed')]])}
        ${group(t('كسور مختزلة', 'Reduced fractions'), 3)}
        ${mistake(`${t('ما الشكل المختزل للكسر', 'Reduced form of')} ${F('12', '18')}${t('؟', '?')}`, F('3', '2'), t('قلب الكسر', 'Flipped fraction'), dueTag(t('اليوم', 'Today'), true))}
        ${mistake(`${t('اختصر', 'Reduce')} ${F('24', '36')} ${t('إلى أبسط صورة', 'fully')}`, F('6', '9'), t('اختزال غير مكتمل', 'Stopped reducing early'), dueTag(t('اليوم', 'Today'), true))}
        ${mistake(`${t('أيهما أكبر:', 'Which is larger:')} ${F('2', '3')} ${t('أم', 'or')} ${F('4', '6')}${t('؟', '?')}`, F('4', '6'), t('الأعداد الأكبر لا تعني كسرًا أكبر', 'Bigger numbers ≠ bigger fraction'), dueTag(t('اليوم', 'Today'), true))}
        ${group(t('القواسم المشتركة', 'Common divisors'), 2)}
        ${mistake(`${t('القاسم المشترك الأكبر للعددين', 'GCD of')} ${M.m('24')} ${t('و', 'and')} ${M.m('36')}`, M.m('6'), t('قاسم مشترك لا الأكبر', 'A common divisor, not the greatest'), dueTag(t('بعد يومين', 'In 2 days')))}`,
        { top: notebookTop() }),
      empty: () => frame(`
        <div style="text-align:center;padding:30px 8px 0">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'success', 170)}</div>
          <div class="t-title-l" style="margin-top:12px">${t('لا أخطاء مفتوحة الآن', 'No open mistakes right now')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('عندما تخطئ في سؤال نحفظه هنا مع اسم الخطأ، ثم نعيده عليك بصيغة جديدة حتى يثبت الصواب.', 'When you miss a question we keep it here with the name of the mistake, then bring it back reframed until it sticks.')}</div>
        </div>
        <div class="rv-card row" style="gap:12px;margin-top:22px;min-height:64px"><span style="width:40px;height:40px;border-radius:20px;display:grid;place-items:center;background:var(--correctContainer);color:var(--correct);flex:none">${icoFill('check', 20)}</span><div class="grow"><div class="t-label-l">${t('أخطاء أصلحتها', 'Mistakes you fixed')}</div><div class="t-label muted">${t('12 خطأً · آخرها أمس', '12 · the latest yesterday')}</div></div>${chev()}</div>
        <div class="rv-card row" style="gap:12px;min-height:64px"><span style="width:40px;height:40px;border-radius:20px;display:grid;place-items:center;background:var(--surfaceContainer);color:var(--onSurfaceVariant);flex:none">${ico('clock', 20)}</span><div class="grow"><div class="t-label-l">${t('تحقق لاحق', 'Check-backs')}</div><div class="t-label muted">${t('سؤالان للتأكد بعد 3 أيام', '2 questions in 3 days, to be sure')}</div></div></div>`,
        { top: notebookTop() }),
      bac: () => bac(frame(`
        ${notebookHero(6, 2, 4)}
        ${filters([[t('الكل · 6', 'All · 6'), 1], [t('مستحقة · 2', 'Due · 2')], [t('حسب المهارة', 'By skill')], [t('أُصلحت', 'Fixed')]])}
        ${group(t('النهايات والاستمرار', 'Limits & continuity'), 3)}
        ${mistake(M.m(`${M.lim(`${v('x')}→+∞`)}${M.frac(`${v('x')}²+1`, `2${v('x')}²−${v('x')}`)}`), M.m('+∞'), t('تجاهل درجة المقام', 'Ignored the denominator’s degree'), dueTag(t('اليوم', 'Today'), true))}
        ${mistake(M.m(`${M.lim(`${v('x')}→0⁺`)}${M.frac('1', v('x'))}`), M.m('0'), t('الخلط بين 0 واللانهاية', 'Mixed up 0 and infinity'), dueTag(t('اليوم', 'Today'), true))}
        ${mistake(M.m(`${M.lim(`${v('x')}→2`)}${M.frac(`${v('x')}²−4`, `${v('x')}−2`)}`), t('غير موجودة', 'does not exist'), t('اعتبار 0/0 جوابًا', 'Took 0/0 as the answer'), dueTag(t('بعد 3 أيام', 'In 3 days')))}`,
        { top: notebookTop() })),
    },
  });

  /* ---------- SCR-REV-02 mistake detail ---------- */
  const detail = (solved) => frame(`
    <div class="t-label" style="color:var(--primary);font-weight:600">${t('كسور مختزلة · 3 كانون الأول', 'Reduced fractions · 3 December')}</div>
    <div class="t-title-l" style="margin-top:4px">${t('ما الشكل المختزل للكسر', 'What is the reduced form of')} ${F('12', '18')}${t('؟', '?')}</div>
    <div class="row" style="gap:10px;margin-top:14px;align-items:stretch">
      <div class="rv-ans" style="background:var(--incorrectContainer)"><span class="row t-label" style="gap:6px;color:var(--incorrect);font-weight:700">${icoFill('x', 16)}${t('إجابتك', 'Your answer')}</span><span style="font-size:var(--s22);text-align:center">${F('3', '2')}</span></div>
      <div class="rv-ans" style="background:var(--correctContainer)"><span class="row t-label" style="gap:6px;color:var(--correct);font-weight:700">${icoFill('check', 16)}${t('الصحيحة', 'Correct')}</span><span style="font-size:var(--s22);text-align:center">${F('2', '3')}</span></div>
    </div>
    <div class="card" style="margin-top:12px;background:var(--hintContainer)">
      <div class="row between fs-wrap" style="gap:8px"><span class="row t-label" style="gap:6px;color:var(--hint);font-weight:700">${ico('bulb', 16)}${t('اسم الخطأ', 'The misconception')}</span><span class="t-label muted">${t('تكرر مرتين', 'Seen twice')}</span></div>
      <div class="t-title" style="margin-top:4px">${t('قلب الكسر', 'Flipped fraction')}</div>
      <div class="t-body" style="margin-top:4px">${t('البسط', 'The numerator')} <b class="num">12</b> ${t('أصغر من المقام', 'is less than')} <b class="num">18</b>${t('، فالكسر أصغر من 1. أما', ', so the fraction is below 1. But')} ${F('3', '2')} ${t('فأكبر من 1.', 'is above 1.')}</div>
      <div class="t-label" style="margin-top:8px;font-weight:600">${t('قبل أن تختار: قارن البسط بالمقام.', 'Before choosing: compare top and bottom.')}</div>
    </div>
    <div class="row between" style="margin-top:16px"><span class="t-label-l">${t('سؤال جديد مشابه', 'A fresh, similar question')}</span>${solved ? `<span class="rv-tag" style="background:var(--correctContainer);color:var(--correct)">${icoFill('check', 14)}${t('صحيح', 'Correct')}</span>` : ''}</div>
    <div class="t-body" style="margin-top:4px">${t('اختزل', 'Reduce')} ${F('15', '25')}</div>
    <div class="row" style="gap:10px;margin-top:10px">${[['5', '3'], ['3', '5'], ['1', '5']].map(([a, b], i) => `<span class="rv-opt ${solved ? (i === 1 ? 'right' : 'dim') : i === 1 ? 'sel' : ''}">${F(a, b)}</span>`).join('')}</div>`,
    { top: topbar({ title: t('تفاصيل الخطأ', 'Mistake detail'), actions: `<span class="iconbtn">${ico('bookmark', 22)}</span>` }),
      bottom: solved
        ? `<div class="rv-wrap" style="padding:16px 20px 16px;background:var(--correctContainer);border-radius:24px 24px 0 0">
            <div class="row" style="gap:10px;color:var(--correct)"><span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;background:var(--correct);color:var(--surface);flex:none">${icoFill('check', 20)}</span><span class="t-title" style="font-weight:700">${t('أصلحت هذا الخطأ!', 'Mistake repaired!')}</span></div>
            <div class="t-body" style="margin-top:6px">${t('سنعيد سؤالًا مشابهًا بعد 4 أيام لنتأكد أنه ثبت.', 'We’ll check back with a similar one in 4 days.')}</div>
            <div style="margin-top:12px">${btn(t('الخطأ التالي', 'Next mistake'), 'primary block').replace('class="btn primary', 'style="background:var(--correct);color:var(--surface)" class="btn primary')}</div></div>`
        : `<div class="rv-wrap" style="padding:12px 20px 16px;border-top:1px solid var(--outlineVariant)">${btn(t('تحقّق', 'Check'), 'primary block')}</div>` });
  register('SCR-REV-02', {
    stage: 'g9', group: 'review', title: 'Mistake detail', variants: ['en', 'fs2', 'en-dark'],
    states: { default: () => detail(false), solved: () => detail(true) },
  });

  /* ---------- SCR-REV-04 choose how to review ---------- */
  const radio = (on, icon, title, sub, extra = '', cls = '') => `<div class="rv-radio ${on ? 'on' : ''} ${cls}"><span class="ri">${ico(icon, 22)}</span><div class="grow"><div class="row fs-wrap" style="gap:8px"><span class="t-label-l">${title}</span>${extra}</div><div class="t-label" style="margin-top:3px;${on ? 'opacity:.85' : 'color:var(--onSurfaceVariant)'}">${sub}</div></div><span class="r"></span></div>`;
  const suggested = () => `<span class="rv-tag" style="background:var(--primary);color:var(--onPrimary)">${t('مقترح', 'Suggested')}</span>`;
  const gemsToday = (earned, note) => `<div class="card" style="margin-top:16px;padding:12px 14px">
    <div class="row between"><span class="row t-label-l" style="gap:8px"><span style="color:var(--gem)">${icoFill('gem', 18)}</span>${t('جواهر اليوم', 'Gems today')}</span><span class="t-label num" style="direction:ltr;unicode-bidi:isolate">${earned} / 40</span></div>
    <div style="margin-top:8px">${progress(earned / 40 * 100, '', 'var(--gem)')}</div>
    <div class="t-label muted" style="margin-top:6px;line-height:1.5">${note}</div></div>`;
  const reviewTop = () => topbar({ title: t('المراجعة', 'Review') });
  register('SCR-REV-04', {
    stage: 'g9', group: 'review', title: 'Choose how to review', variants: ['en', 'fs2', 'en-dark'],
    states: {
      default: () => frame(`
        <div class="t-headline" style="margin-top:2px">${t('كيف تريد أن تراجع اليوم؟', 'How do you want to review today?')}</div>
        <div style="margin-top:14px">
          ${radio(true, 'refresh', t('المستحق اليوم', 'Due today'), t('6 أسئلة من مهارات بدأت تُنسى', '6 items from fading skills'), suggested())}
          ${radio(false, 'flag', t('أخطائي فقط', 'My mistakes only'), t('8 أخطاء مفتوحة، بصيغ جديدة', '8 open mistakes, reframed'))}
          ${radio(false, 'target', t('مهارة أختارها', 'A skill I choose'), t('من 9 مهارات تعلّمتها', 'From 9 skills you’ve learned'))}
          ${radio(false, 'layers', t('خليط سريع', 'Quick mix'), t('من كل ما تعلّمته حتى الآن', 'From everything so far'))}
        </div>
        <div class="t-label-l" style="margin-top:18px">${t('عدد الأسئلة', 'Questions')}</div>
        <div class="rv-seg" style="margin-top:8px"><span>5</span><span class="on">10</span><span>15</span></div>
        ${gemsToday(25, t('<span style="direction:ltr;unicode-bidi:isolate">+5</span> جواهر لكل جلسة تدريب. الحد اليومي 40 والأسبوعي 120.', '<span style="direction:ltr;unicode-bidi:isolate">+5</span> gems per practice session. Daily cap 40, weekly 120.'))}`,
        { top: reviewTop(), bottom: `<div class="rv-wrap" style="padding:12px 20px 16px;border-top:1px solid var(--outlineVariant)">${btn(t('ابدأ · نحو 8 دقائق', 'Start · about 8 min'), 'primary block', 'play')}</div>` }),
      'pick-skill': () => {
        const sk = (title, unit, n, due, on) => `<div class="rv-radio ${on ? 'on' : ''}" style="min-height:64px"><div class="grow"><div class="t-label-l">${title}</div><div class="row fs-wrap" style="gap:8px;margin-top:4px"><span class="t-label" style="${on ? 'opacity:.85' : 'color:var(--onSurfaceVariant)'}">${unit}</span>${due ? dueTag(t('مستحقة', 'Due'), true) : ''}</div></div><span class="rv-meter">${[1, 2, 3, 4].map((i) => `<i class="${i <= n ? 'on' : ''}"></i>`).join('')}</span><span class="r"></span></div>`;
        return frame(`
          <div class="t-headline" style="margin-top:2px">${t('اختر مهارة', 'Pick a skill')}</div>
          <div class="t-body muted" style="margin-top:2px">${t('الأشرطة تبيّن إتقانك الحالي.', 'Bars show your current mastery.')}</div>
          <div style="margin-top:14px">
            ${sk(t('القاسم المشترك الأكبر', 'Greatest common divisor'), t('الأعداد والكسور', 'Numbers & fractions'), 3, true, true)}
            ${sk(t('اختزال كسر حتى النهاية', 'Reduce a fraction fully'), t('الأعداد والكسور', 'Numbers & fractions'), 2, false)}
            ${sk(t('الكتابة العشرية الدورية', 'Repeating decimals'), t('الأعداد والكسور', 'Numbers & fractions'), 4, false)}
            ${sk(t('تمييز العدد العادي', 'Spotting rational numbers'), t('الأعداد والكسور', 'Numbers & fractions'), 4, false)}
            ${sk(t('تمييز كسر مختزل', 'Spot a reduced fraction'), t('الأعداد والكسور', 'Numbers & fractions'), 1, false)}
          </div>`,
          { top: reviewTop(), bottom: `<div class="rv-wrap" style="padding:12px 20px 16px;border-top:1px solid var(--outlineVariant)">${btn(t('راجع القاسم المشترك الأكبر', 'Review the GCD'), 'primary block', 'play')}</div>` });
      },
      'caught-up': () => frame(`
        <div class="card hero row" style="gap:14px;background:var(--correctContainer);padding:16px;align-items:center">
          <span style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;background:var(--correct);color:var(--surface);flex:none">${icoFill('check', 24)}</span>
          <div class="grow"><div class="t-title">${t('لا شيء مستحق اليوم', 'Nothing due today')}</div><div class="t-label" style="margin-top:2px">${t('ذاكرتك بخير. أقرب مراجعة بعد يومين.', 'Your memory is in good shape. Next review in 2 days.')}</div></div>
        </div>
        <div class="t-label-l" style="margin-top:18px">${t('ما زال بإمكانك', 'You can still')}</div>
        <div style="margin-top:10px">
          ${radio(false, 'refresh', t('المستحق اليوم', 'Due today'), t('لا أسئلة مستحقة', 'No items due'), '', 'off')}
          ${radio(true, 'flag', t('أخطائي فقط', 'My mistakes only'), t('8 أخطاء مفتوحة، بصيغ جديدة', '8 open mistakes, reframed'))}
          ${radio(false, 'layers', t('خليط سريع', 'Quick mix'), t('من كل ما تعلّمته حتى الآن', 'From everything so far'))}
        </div>
        ${gemsToday(40, t('بلغت حد جواهر اليوم. التدريب متاح ومفيد، لكن دون جواهر إضافية حتى الغد.', 'You reached today’s gem cap. Practice is still open and useful, with no extra gems until tomorrow.'))}`,
        { top: reviewTop(), bottom: `<div class="rv-wrap" style="padding:12px 20px 16px;border-top:1px solid var(--outlineVariant)">${btn(t('ابدأ', 'Start'), 'primary block', 'play')}</div>` }),
    },
  });
})();
