/* Home sheets: SCR-HOME-03 units & sections sheet, SCR-HOME-04 station detail sheet (every state), SCR-HOME-05 path as an accessible list */
(function () {
  const { t, AR, M, frame, btn, pill, chip, progress, ring, companion, ico, icoFill, register } = K;
  const F = (a, b) => M.m(M.frac(a, b));

  /* scoped styles (prefix .hs) */
  document.head.insertAdjacentHTML('beforeend', `<style id="hs-css">
    .hs-sheet { position:absolute; left:0; right:0; bottom:0; z-index:21; background:var(--surface); border-radius:28px 28px 0 0; padding:10px 20px 18px; box-shadow:0 -10px 30px rgba(0,0,0,.16); }
    .hs-sheet::before { content:""; display:block; width:36px; height:4px; border-radius:2px; background:var(--outlineVariant); margin:0 auto 14px; }
    .hs-scrim { position:absolute; inset:0; z-index:20; background:rgba(8,14,18,.46); }
    .hs-mini { width:56px; height:56px; border-radius:28px; display:grid; place-items:center; flex:none; }
    .hs-mini svg { width:26px; height:26px; }
    .hs-mini.done { background:var(--primary); color:var(--onPrimary); box-shadow:0 4px 0 color-mix(in srgb, var(--primary) 62%, #000); }
    .hs-mini.current { background:var(--secondaryContainer); color:var(--onSecondaryContainer); box-shadow:0 4px 0 color-mix(in srgb, var(--secondary) 70%, #000); }
    .hs-mini.ready { background:var(--surface); color:var(--primary); box-shadow:inset 0 0 0 3px var(--primary), 0 4px 0 var(--outlineVariant); }
    .hs-mini.locked { background:var(--surfaceContainerHigh); color:var(--onSurfaceVariant); box-shadow:0 4px 0 var(--outlineVariant); }
    .hs-mini.soon { color:var(--onSurfaceVariant); outline:2px dashed var(--outline); outline-offset:-2px; }
    .hs-state { display:inline-flex; align-items:center; gap:6px; height:30px; padding:0 12px; border-radius:15px; font-weight:600; font-size:var(--s13); }
    .hs-state svg { width:16px; height:16px; }
    .hs-meta { display:flex; flex-wrap:wrap; gap:8px; }
    .hs-meta > span { display:inline-flex; align-items:center; gap:6px; height:32px; padding:0 10px; border-radius:10px; background:var(--surfaceContainer); font-size:var(--s13); font-weight:500; color:var(--onSurfaceVariant); }
    .hs-meta svg { width:16px; height:16px; }
    .hs-box { border-radius:16px; padding:12px 14px; background:var(--surfaceContainer); }
    .hs-skill { display:flex; align-items:center; gap:10px; min-height:30px; font-size:var(--s14); }
    .hs-skill .tick { width:22px; height:22px; border-radius:11px; display:grid; place-items:center; flex:none; }
    .hs-skill .tick svg { width:14px; height:14px; }
    .hs-unit { display:flex; align-items:center; gap:12px; min-height:68px; padding:10px 14px; border-radius:18px; }
    .hs-unit + .hs-unit { margin-top:8px; }
    .hs-unit .no { width:40px; height:40px; border-radius:12px; display:grid; place-items:center; flex:none; font:700 var(--s16) Inter; }
    .hs-sec { display:flex; align-items:center; gap:12px; min-height:48px; padding:4px 0; }
    .hs-sec .dot { width:28px; height:28px; border-radius:14px; display:grid; place-items:center; flex:none; }
    .hs-sec .dot svg { width:15px; height:15px; }
    .hs-row { display:flex; align-items:center; gap:14px; min-height:72px; padding:10px 0; }
    .hs-row + .hs-row { border-top:1px solid var(--outlineVariant); }
    .hs-row .lead { width:44px; height:44px; border-radius:22px; display:grid; place-items:center; flex:none; }
    .hs-row .lead svg { width:22px; height:22px; }
    .hs-steps { display:flex; flex-direction:column; gap:0; }
    .hs-steps > div { display:flex; gap:12px; align-items:flex-start; min-height:38px; position:relative; }
    .hs-steps > div:not(:last-child)::after { content:""; position:absolute; top:24px; bottom:-2px; inset-inline-start:11px; width:2px; background:var(--outlineVariant); }
    .hs-steps .b { width:24px; height:24px; border-radius:12px; display:grid; place-items:center; flex:none; position:relative; z-index:1; }
    .hs-steps .b svg { width:14px; height:14px; }
    .hs-sheet .btn svg, .hs-wrap .btn svg { flex:none; }
    .segmented.hs-seg > span { display:flex; align-items:center; justify-content:center; gap:6px; }
    .hs-pct { direction:ltr; unicode-bidi:isolate; }
  </style>`);

  /* ---------- path background (copied pattern from 10_home.js) ---------- */
  const header = () => `
    <div class="row between fs-wrap" style="padding:6px 16px 10px">
      <div class="row" style="gap:10px">
        <span style="width:44px;height:44px;border-radius:22px;background:var(--primaryContainer);overflow:hidden;display:block;flex:none">${companion('lama', '', 88, 'margin:-4px auto 0;width:66px;object-fit:cover;object-position:top')}</span>
        <div><div class="t-label muted">${t('الصف التاسع', 'Grade 9')}</div><div class="t-title" style="font-family:var(--font-display)">${t('أهلًا بك من جديد', 'Welcome back')}</div></div>
      </div>
      <div class="row" style="gap:6px">${pill('flame', 4, 'var(--streak)')}${pill('gem', 120, 'var(--gem)')}</div>
    </div>`;
  const path = (nodes) => {
    const xs = [176, 252, 176, 100, 176, 252].map((x) => (AR ? x : 353 - x));
    let y = 0, svg = '', html = '';
    const pts = [];
    nodes.forEach((n, i) => {
      if (n.unit) {
        html += `<div style="position:absolute;top:${y}px;left:0;right:0" class="row between">
          <div class="row" style="gap:10px">${ring(n.pct, 48, 5, 'var(--primary)', `<span class="num fs-hide" style="font-size:var(--s12)">${n.done}/${n.total}</span>`)}<span class="num fs-show" style="font-size:var(--s12)">${n.done}/${n.total}</span>
          <div><div class="t-label muted">${n.kicker}</div><div class="t-title" style="font-family:var(--font-display)">${n.unit}</div></div></div>
          <span class="iconbtn tonal">${ico('layers', 20)}</span></div>`;
        y += 84; return;
      }
      const x = xs[i % xs.length], size = n.state === 'current' ? 84 : 72;
      pts.push([x, y + size / 2]);
      const icon = { done: icoFill('check', 30), current: icoFill('play', 30), ready: ico('book', 30), locked: ico('lock', 28), soon: ico('clock', 26) }[n.state];
      html += `<div style="position:absolute;top:${y}px;left:${x - 80}px;width:160px;display:flex;flex-direction:column;align-items:center">
        <div class="node ${n.state}" style="${n.focus ? 'outline:4px solid var(--tertiary);outline-offset:6px' : ''}">${icon}${n.badge ? `<span class="badge" style="${n.due ? 'background:var(--secondary);color:var(--surface);box-shadow:none' : ''}">${ico(n.badge)}</span>` : ''}</div>
        <div class="node-label">${n.label}</div>${n.sub ? `<div class="node-sub">${n.sub}</div>` : ''}</div>`;
      y += size + (n.sub ? 62 : 50);
    });
    for (let i = 1; i < pts.length; i++) {
      const [x1, y1] = pts[i - 1], [x2, y2] = pts[i];
      svg += `<path d="M${x1} ${y1} C ${x1} ${(y1 + y2) / 2}, ${x2} ${(y1 + y2) / 2}, ${x2} ${y2}" stroke="var(--outlineVariant)" stroke-width="5" stroke-linecap="round" stroke-dasharray="1 12" fill="none"/>`;
    }
    return `<div style="position:relative;height:${y}px"><svg width="353" height="${y}" style="position:absolute;inset:0">${svg}</svg>${html}</div>`;
  };
  const nodes = (focus) => [
    { unit: t('الأعداد والكسور', 'Numbers & fractions'), kicker: t('الوحدة 1 · الجبر', 'Unit 1 · Algebra'), pct: 50, done: 2, total: 4 },
    { state: 'done', label: t('طبيعة الأعداد', 'Kinds of numbers'), sub: t('أتقنتها', 'Mastered'), badge: 'star', focus: focus === 0 },
    { state: 'done', label: t('القواسم المشتركة', 'Common divisors'), sub: t('راجعها اليوم', 'Review due today'), badge: 'refresh', due: true, focus: focus === 1 },
    { state: 'current', label: t('الكسور المختزلة', 'Reduced fractions'), focus: focus === 2 },
    { state: 'locked', label: t('الجذر التربيعي', 'Square roots'), focus: focus === 3 },
  ];
  const pathBg = (focus) => `<div style="margin-top:4px">${path(nodes(focus))}</div>`;
  const overSheet = (sheet, focus) => frame(pathBg(focus), { top: header(), nav: 'home', overlay: `<div class="hs-scrim"></div><div class="hs-sheet">${sheet}</div>` });

  /* ---------- SCR-HOME-04 station detail ---------- */
  const ST = {
    done: { cls: 'done', icon: icoFill('check', 26), chip: ['var(--correctContainer)', 'var(--correct)', 'star', t('أتقنتها', 'Mastered')] },
    due: { cls: 'done', icon: icoFill('check', 26), chip: ['var(--secondaryContainer)', 'var(--onSecondaryContainer)', 'refresh', t('مراجعة مستحقة اليوم', 'Review due today')] },
    current: { cls: 'current', icon: icoFill('play', 26), chip: ['var(--secondaryContainer)', 'var(--onSecondaryContainer)', 'play', t('قيد التقدّم', 'In progress')] },
    ready: { cls: 'ready', icon: ico('book', 26), chip: ['var(--primaryContainer)', 'var(--onPrimaryContainer)', 'sparkle', t('جاهزة لك', 'Ready for you')] },
    locked: { cls: 'locked', icon: ico('lock', 24), chip: ['var(--surfaceContainerHigh)', 'var(--onSurfaceVariant)', 'lock', t('مقفلة الآن', 'Locked for now')] },
    soon: { cls: 'soon', icon: ico('clock', 24), chip: ['var(--surfaceContainer)', 'var(--onSurfaceVariant)', 'clock', t('قيد الإعداد', 'In preparation')] },
  };
  const stHead = (s, kicker, title) => {
    const c = ST[s].chip;
    return `<div class="row" style="gap:14px;align-items:flex-start">
      <span class="hs-mini fs-hide ${ST[s].cls}">${ST[s].icon}</span>
      <div class="grow"><div class="t-label muted">${kicker}</div><div class="t-title-l" style="margin-top:2px">${title}</div>
        <div style="margin-top:8px"><span class="hs-state" style="background:${c[0]};color:${c[1]}">${ico(c[2], 16)}${c[3]}</span></div></div>
      <span class="iconbtn" style="margin:-6px -10px 0 -10px">${ico('x', 22)}</span></div>`;
  };
  const meta = (items) => `<div class="hs-meta" style="margin-top:14px">${items.map(([i, l, c]) => `<span style="${c ? 'color:' + c : ''}">${i === 'gem' ? icoFill('gem', 16) : ico(i, 16)}<span>${l}</span></span>`).join('')}</div>`;
  const skills = (list) => `<div style="margin-top:14px"><div class="t-label-l" style="margin-bottom:6px">${t('المهارات في هذه المحطة', 'Skills in this station')}</div>${list.map(([l, st]) => `<div class="hs-skill"><span class="tick" style="${st === 'ok' ? 'background:var(--correct);color:var(--surface)' : st ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'box-shadow:inset 0 0 0 2px var(--outline);color:var(--onSurfaceVariant)'}">${st === 'ok' ? icoFill('check', 14) : st ? ico('clock', 14) : ''}</span><span class="grow">${l}</span>${st === 'ok' ? `<span class="t-label" style="color:var(--correct)">${t('متقنة', 'mastered')}</span>` : st ? `<span class="t-label" style="color:var(--onSurfaceVariant)">${{ pro: t('ثابتة', 'proficient'), fam: t('مألوفة', 'familiar'), mid: t('بداية', 'started') }[st]}</span>` : ''}</div>`).join('')}</div>`;
  const actions = (a) => `<div class="row fs-col" style="gap:10px;margin-top:18px">${a}</div>`;
  const ref = (p) => `${t('الكتاب', 'Book')} ${t('ص', 'p.')} ${p}`;

  const stationStates = {
    mastered: () => overSheet(`
      ${stHead('done', t('الوحدة 1 · المحطة 1 من 4', 'Unit 1 · station 1 of 4'), t('طبيعة الأعداد', 'Kinds of numbers'))}
      <div class="hs-box row" style="gap:14px;margin-top:16px">
        <span class="fs-hide">${ring(92, 56, 6, 'var(--correct)', `<span class="num hs-pct" style="font-size:var(--s13);font-weight:700">92%</span>`)}</span>
        <div class="grow"><div class="t-label-l">${`${t('إتقانك ثابت', 'Solid mastery')} · <span class="hs-pct">92%</span>`}</div><div class="t-label muted" style="margin-top:3px">${t('آخر مراجعة قبل 3 أيام · التالية بعد 9 أيام', 'Reviewed 3 days ago · next in 9 days')}</div></div>
      </div>
      ${skills([[t('تمييز العدد العادي من غير العادي', 'Tell rational from irrational'), 'ok'], [t('الكتابة العشرية الدورية', 'Repeating decimals'), 'ok'], [t('الأعداد العشرية', 'Decimal numbers'), 'ok']])}
      ${meta([['clock', t('5 دقائق', '5 min')], ['gem', t('<span class="hs-pct">+5</span> للتدريب', '<span class="hs-pct">+5</span> practice'), 'var(--gem)'], ['book', ref('5–7')]])}
      ${actions(`${btn(t('تدرّب للتثبيت', 'Practice to keep it'), 'tonal grow', 'refresh')}${btn(t('المرجع', 'Reference'), 'outline', 'book')}`)}`, 0),

    'review-due': () => overSheet(`
      ${stHead('due', t('الوحدة 1 · المحطة 2 من 4', 'Unit 1 · station 2 of 4'), t('القواسم المشتركة لعددين صحيحين', 'Common divisors of two integers'))}
      <div class="hs-box" style="margin-top:16px;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">
        <div class="row between"><span class="t-label-l">${t('قوة التذكّر', 'Memory strength')}</span><span class="num hs-pct" style="font-size:var(--s14)">58%</span></div>
        <div style="margin-top:8px">${progress(58, '', 'var(--secondary)').replace('class="progress "', 'class="progress " style="background:var(--surface)"')}</div>
        <div class="t-label" style="margin-top:8px;opacity:.9">${t('مرّت 6 أيام منذ آخر تدريب. مراجعة قصيرة الآن تعيدها إلى الذاكرة الطويلة.', "6 days since you practiced. A short review now moves it back into long-term memory.")}</div>
      </div>
      <div class="hs-box" style="margin-top:10px">
        <div class="t-label muted">${t('مثال مما ستراجعه', 'A taste of the review')}</div>
        <div class="t-body" style="margin-top:4px">${t('القاسم المشترك الأكبر للعددين', 'The GCD of')} ${M.m('24')} ${t('و', 'and')} ${M.m('36')} ${t('هو', 'is')} ${M.m('12')}</div>
      </div>
      ${meta([['clock', t('3 دقائق', '3 min')], ['target', t('4 أسئلة', '4 questions')], ['gem', t('<span class="hs-pct">+5</span>', '<span class="hs-pct">+5</span>'), 'var(--gem)']])}
      ${actions(`${btn(t('ابدأ المراجعة', 'Start review'), 'primary grow', 'refresh')}${btn(t('لاحقًا', 'Later'), 'text')}`)}`, 1),

    current: () => overSheet(`
      ${stHead('current', t('الوحدة 1 · المحطة 3 من 4', 'Unit 1 · station 3 of 4'), t('كسور مختزلة', 'Reduced fractions'))}
      <div class="hs-box" style="margin-top:16px">
        <div class="row between"><span class="t-label-l">${t('توقفت عند السؤال 4', 'You stopped at question 4')}</span><span class="t-label muted num">3/5</span></div>
        <div class="row" style="gap:5px;margin-top:10px">${[1, 1, 1, 0, 0].map((d, i) => `<span style="flex:1;height:10px;border-radius:5px;background:${d ? 'var(--primary)' : i === 3 ? 'color-mix(in srgb, var(--primary) 35%, var(--surfaceContainerHigh))' : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>
        <div class="t-label muted" style="margin-top:8px">${t('حُفظ تقدّمك أمس، 8:40 م', 'Progress saved yesterday, 8:40 pm')}</div>
      </div>
      ${skills([[t('إيجاد القاسم المشترك الأكبر', 'Find the GCD'), 'pro'], [t('اختزال كسر حتى النهاية', 'Reduce a fraction fully'), 'fam'], [t('تمييز كسر مختزل', 'Spot a reduced fraction'), 'mid']])}
      ${meta([['clock', t('بقي 3 دقائق', '3 min left')], ['gem', t('<span class="hs-pct">+10</span> عند الإنهاء', '<span class="hs-pct">+10</span> on finish'), 'var(--gem)'], ['book', ref('14–15')]])}
      ${actions(`${btn(t('تابع من السؤال 4', 'Continue at question 4'), 'primary grow', 'play')}`)}`, 2),

    ready: () => overSheet(`
      ${stHead('ready', t('الوحدة 2 · المحطة 1 من 3', 'Unit 2 · station 1 of 3'), t('قوة عدد عادي', 'Powers of a rational number'))}
      <div class="t-body" style="margin-top:14px">${t('تتعلّم كيف تكتب ضربًا متكررًا بصيغة قصيرة، مثل', 'Learn to write repeated multiplication briefly, like')} ${M.m(`<span>2<sup>3</sup><span class="op">=</span>2<span class="op">×</span>2<span class="op">×</span>2<span class="op">=</span>8</span>`)}</div>
      ${skills([[t('قوة عدد عادي بأس طبيعي', 'Natural-number exponents'), ''], [t('قواعد الضرب والقسمة على القوى', 'Product and quotient rules'), ''], [t('القوى ذات الأس السالب', 'Negative exponents'), '']])}
      ${meta([['clock', t('8 دقائق', '8 min')], ['target', t('سؤال تجربة + 5', 'Try-first + 5')], ['gem', t('<span class="hs-pct">+10</span>', '<span class="hs-pct">+10</span>'), 'var(--gem)'], ['book', ref('29–31')]])}
      ${actions(`${btn(t('ابدأ الدرس', 'Start lesson'), 'primary grow', 'play')}`)}`, -1),

    locked: () => overSheet(`
      ${stHead('locked', t('الوحدة 1 · المحطة 4 من 4', 'Unit 1 · station 4 of 4'), t('الجذر التربيعي لعدد موجب', 'Square root of a positive number'))}
      <div class="t-body" style="margin-top:14px">${t('تُفتح بعد إنهاء محطة «كسور مختزلة»، لأن تبسيط الجذور يعتمد على تحليل الأعداد واختزالها.', 'Opens after “Reduced fractions”, because simplifying roots builds on factoring and reducing.')}</div>
      <div class="hs-box row" style="gap:12px;margin-top:12px;box-shadow:inset 0 0 0 1.5px var(--outlineVariant);background:var(--surface)">
        <span class="hs-mini current" style="width:44px;height:44px">${icoFill('play', 20)}</span>
        <div class="grow"><div class="t-label muted">${t('تحتاج أولًا', 'First you need')}</div><div class="t-label-l">${t('كسور مختزلة', 'Reduced fractions')}</div>
          <div class="row" style="gap:8px;margin-top:6px"><div class="grow">${progress(60)}</div><span class="t-label muted num">3/5</span></div></div>
      </div>
      <div class="hs-box row" style="gap:10px;margin-top:10px">${ico('book', 20)}<span class="t-label grow">${t('صفحات الكتاب متاحة للقراءة الآن، دون انتظار.', 'The textbook pages are open to read now.')}</span></div>
      ${actions(`${btn(t('اذهب إلى المحطة السابقة', 'Go to the earlier station'), 'primary grow', 'play')}${btn(t('اقرأ ص 16', 'Read p. 16'), 'outline', 'book')}`)}`, 3),

    'coming-soon': () => overSheet(`
      ${stHead('soon', t('الوحدة 3 · المحطة 1 من 3', 'Unit 3 · station 1 of 3'), t('معادلات الدرجة الأولى بمجهول واحد', 'First-degree equations in one unknown'))}
      <div class="t-body" style="margin-top:14px">${t('نكتب هذه المحطة ونراجعها مع مدرّس رياضيات. لن نعرضها عليك قبل التحقق منها، ولا نعد بموعد لا نضمنه.', "We are writing this station and a maths teacher reviews it. You won't see it before it's verified, and we won't promise a date we can't keep.")}</div>
      <div class="hs-steps" style="margin-top:14px">
        ${[['done', t('مطابقة صفحات الكتاب', 'Matched to the textbook')], ['now', t('كتابة الأسئلة والشرح', 'Writing questions and explanations')], ['', t('مراجعة مدرّس', 'Teacher review')], ['', t('النشر في مسارك', 'Published to your path')]].map(([s, l]) => `<div><span class="b" style="${s === 'done' ? 'background:var(--correct);color:var(--surface)' : s === 'now' ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:var(--surface);box-shadow:inset 0 0 0 2px var(--outline)'}">${s === 'done' ? icoFill('check', 14) : s === 'now' ? ico('pencil', 14) : ''}</span><span class="t-label-l" style="font-weight:${s === 'now' ? 700 : 500};${s ? '' : 'color:var(--onSurfaceVariant)'}">${l}</span></div>`).join('')}
      </div>
      <div class="row between" style="margin-top:10px;min-height:48px;gap:12px"><span class="row t-label-l" style="gap:10px">${ico('bell', 20)}${t('أعلمني عند النشر', 'Tell me when it’s published')}</span><span class="switch on"></span></div>
      ${actions(`${btn(t('اقرأ الدرس في الكتاب · ص 44', 'Read it in the book · p. 44'), 'outline grow', 'book')}`)}`, -1),
  };
  register('SCR-HOME-04', { stage: 'g9', group: 'home', title: 'Station detail sheet', variants: ['en', 'fs2', 'en-dark'], states: stationStates });

  /* ---------- SCR-HOME-03 units & sections sheet ---------- */
  const unitRow = (no, title, sub, state, pct) => {
    const bg = state === 'now' ? 'var(--primaryContainer)' : 'var(--surfaceContainer)';
    const trail = state === 'now' || state === 'open' ? '<span class="fs-hide">' + ring(pct, 40, 4, 'var(--primary)', `<span class="num hs-pct" style="font-size:var(--s12)">${pct}%</span>`) + '</span>'
      : `<span class="hs-state" style="background:var(--surface);color:var(--onSurfaceVariant);box-shadow:inset 0 0 0 1.5px var(--outlineVariant);height:28px">${ico('clock', 14)}${t('قيد الإعداد', 'Preparing')}</span>`;
    return `<div class="hs-unit fs-wrap" style="background:${bg};${state === 'now' ? 'color:var(--onPrimaryContainer)' : ''}">
      <span class="no" style="${state === 'now' ? 'background:var(--primary);color:var(--onPrimary)' : state === 'open' ? 'background:var(--surface);color:var(--primary);box-shadow:inset 0 0 0 2px var(--primary)' : 'background:var(--surface);color:var(--onSurfaceVariant)'}">${no}</span>
      <div class="grow" style="min-width:150px"><div class="t-label-l">${title}</div><div class="t-label ${state === 'now' ? '' : 'muted'}" style="margin-top:3px;${state === 'now' ? 'opacity:.85' : ''}">${sub}</div></div>${trail}</div>`;
  };
  const secRow = (st, title, note) => {
    const d = { done: ['var(--primary)', 'var(--onPrimary)', icoFill('check', 15)], current: ['var(--secondaryContainer)', 'var(--onSecondaryContainer)', icoFill('play', 13)], locked: ['var(--surfaceContainerHigh)', 'var(--onSurfaceVariant)', ico('lock', 14)] }[st];
    return `<div class="hs-sec"><span class="dot" style="background:${d[0]};color:${d[1]}">${d[2]}</span><span class="grow t-label-l" style="font-weight:${st === 'current' ? 700 : 500}">${title}</span><span class="t-label" style="opacity:.8">${note}</span></div>`;
  };
  const unitsSheet = (book) => {
    const alg = book === 'alg';
    const list = alg ? `
      <div class="hs-unit" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);flex-direction:column;align-items:stretch;gap:6px;padding-bottom:12px">
        <div class="row fs-wrap" style="gap:12px"><span class="no" style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--primary);color:var(--onPrimary);font:700 var(--s16) Inter;flex:none">1</span>
          <div class="grow" style="min-width:150px"><div class="t-label-l">${t('الأعداد والكسور', 'Numbers & fractions')}</div><div class="t-label" style="margin-top:3px;opacity:.85">${t('أنت هنا · 2 من 4 محطات · ص 4–28', 'You are here · 2 of 4 · pp. 4–28')}</div></div>
          ${ring(50, 40, 4, 'var(--primary)', `<span class="num fs-hide" style="font-size:var(--s12)">2/4</span>`)}<span class="num fs-show" style="font-size:var(--s12)">2/4</span></div>
        <div style="border-top:1px solid color-mix(in srgb, var(--onPrimaryContainer) 14%, transparent);margin-top:4px;padding-top:4px">
          ${secRow('done', t('طبيعة الأعداد', 'Kinds of numbers'), t('ص 5', 'p. 5'))}
          ${secRow('done', t('القواسم المشتركة', 'Common divisors'), t('ص 8', 'p. 8'))}
          ${secRow('current', t('كسور مختزلة', 'Reduced fractions'), t('ص 14', 'p. 14'))}
          ${secRow('locked', t('الجذر التربيعي لعدد موجب', 'Square root of a positive number'), t('ص 16', 'p. 16'))}
        </div>
      </div>
      <div style="height:8px"></div>
      ${unitRow(2, t('قوى الأعداد العادية · الحساب بالرموز', 'Powers · symbolic calculation'), t('3 محطات · جاهزة بعد الوحدة 1', '3 stations · opens after unit 1'), 'open', 0)}
      ${unitRow(3, t('معادلات ومتراجحات', 'Equations & inequalities'), t('3 محطات · ص 44–62', '3 stations · pp. 44–62'), 'soon')}
      ${unitRow(4, t('جمل المعادلات', 'Systems of equations'), t('3 محطات · ص 63–78', '3 stations · pp. 63–78'), 'soon')}
      ${unitRow(5, t('التابع', 'Functions'), t('محطتان · ص 79–95', '2 stations · pp. 79–95'), 'soon')}`
      : `
      ${unitRow(1, t('النسب المثلثية لزاوية حادّة', 'Trigonometric ratios of an acute angle'), t('3 محطات · ص 2–19', '3 stations · pp. 2–19'), 'open', 0)}
      ${unitRow(2, t('مبرهنة النسب الثلاث · التشابه', 'Three-ratio theorem · similarity'), t('3 محطات · ص 20–38', '3 stations · pp. 20–38'), 'soon')}
      ${unitRow(3, t('الزوايا والمضلّعات في الدائرة', 'Angles and polygons in a circle'), t('3 محطات · ص 39–59', '3 stations · pp. 39–59'), 'soon')}
      ${unitRow(4, t('مجسّمات ومقاطع', 'Solids and cross-sections'), t('3 محطات · ص 60–84', '3 stations · pp. 60–84'), 'soon')}
      <div class="row t-label muted" style="gap:8px;margin-top:12px">${ico('info', 18)}<span>${t('الوحدات قيد الإعداد تبقى صفحاتها متاحة في تبويب المنهج.', 'Units in preparation keep their pages open in the Curriculum tab.')}</span></div>`;
    return `
      <div class="row between"><div><div class="t-title-l">${t('الوحدات والأقسام', 'Units & sections')}</div><div class="t-label muted" style="margin-top:2px">${alg ? t('الجبر · 5 وحدات · وحدتان متاحتان', 'Algebra · 5 units · 2 available') : t('الهندسة · 4 وحدات · وحدة متاحة', 'Geometry · 4 units · 1 available')}</div></div><span class="iconbtn" style="margin-inline-end:-10px">${ico('x', 22)}</span></div>
      <div class="segmented hs-seg" style="margin:14px 0 14px;height:44px"><span class="${alg ? 'on' : ''}">${alg ? icoFill('check', 16) : ''}${t('الجبر', 'Algebra')}</span><span class="${alg ? '' : 'on'}">${alg ? '' : icoFill('check', 16)}${t('الهندسة', 'Geometry')}</span></div>
      ${list}`;
  };
  register('SCR-HOME-03', {
    stage: 'g9', group: 'home', title: 'Units & sections sheet', variants: ['en', 'fs2'],
    states: {
      algebra: () => frame(pathBg(-1), { top: header(), nav: 'home', overlay: `<div class="hs-scrim"></div><div class="hs-sheet" style="top:96px">${unitsSheet('alg')}</div>` }),
      geometry: () => frame(pathBg(-1), { top: header(), nav: 'home', overlay: `<div class="hs-scrim"></div><div class="hs-sheet" style="top:250px">${unitsSheet('geo')}</div>` }),
    },
  });

  /* ---------- SCR-HOME-05 path as accessible list ---------- */
  const lead = (s) => ({
    done: `<span class="lead" style="background:var(--primary);color:var(--onPrimary)">${icoFill('check', 22)}</span>`,
    due: `<span class="lead" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('refresh', 22)}</span>`,
    current: `<span class="lead" style="background:var(--secondary);color:var(--surface)">${icoFill('play', 20)}</span>`,
    ready: `<span class="lead" style="box-shadow:inset 0 0 0 2.5px var(--primary);color:var(--primary)">${ico('book', 22)}</span>`,
    locked: `<span class="lead" style="background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)">${ico('lock', 20)}</span>`,
    soon: `<span class="lead" style="outline:2px dashed var(--outline);outline-offset:-2px;color:var(--onSurfaceVariant)">${ico('clock', 20)}</span>`,
  }[s]);
  const lrow = (s, n, title, status, statusColor, trail = '') => `<div class="hs-row">${lead(s)}<div class="grow"><div class="t-label muted">${t('المحطة', 'Station')} ${n}</div><div class="t-label-l" style="font-size:var(--s16);margin-top:2px">${title}</div><div class="t-label" style="margin-top:4px;color:${statusColor || 'var(--onSurfaceVariant)'};font-weight:600">${status}</div></div>${trail || `<span style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 20)}</span>`}</div>`;
  const uHead = (n, title, sub) => `<div class="row between fs-wrap" style="margin:18px 0 2px;gap:8px"><div><div class="t-label" style="color:var(--primary);font-weight:700">${t('الوحدة', 'Unit')} ${n}</div><div class="t-title" style="font-family:var(--font-display)">${title}</div></div><span class="t-label muted">${sub}</span></div>`;
  register('SCR-HOME-05', {
    stage: 'g9', group: 'home', title: 'Path as an accessible list', variants: ['en', 'fs2', 'en-dark'],
    states: {
      default: () => frame(`
        <div class="segmented hs-seg" style="height:48px;margin-top:2px"><span>${ico('graph', 18)}${t('المسار', 'Path')}</span><span class="on">${icoFill('check', 16)}${t('قائمة', 'List')}</span></div>
        <div class="hs-box row" style="gap:10px;margin-top:12px">${ico('info', 20)}<span class="t-label grow">${t('البيانات نفسها كما في المسار، مرتبة لقارئ الشاشة والخط الكبير.', 'Same data as the path, ordered for screen readers and large text.')}</span></div>
        ${uHead(1, t('الأعداد والكسور', 'Numbers & fractions'), t('2 من 4 مكتملة', '2 of 4 done'))}
        ${lrow('done', 1, t('طبيعة الأعداد', 'Kinds of numbers'), `${t('أتقنتها', 'Mastered')} · <span class="hs-pct">92%</span>`, 'var(--correct)')}
        ${lrow('due', 2, t('القواسم المشتركة', 'Common divisors'), t('مراجعة مستحقة اليوم', 'Review due today'), 'var(--secondary)')}
        ${lrow('current', 3, t('كسور مختزلة', 'Reduced fractions'), t('التالية لك · السؤال 4 من 5', 'Up next · question 4 of 5'), 'var(--onSurface)', `<span class="btn primary" style="height:48px;padding:0 16px;font-size:var(--s14)">${t('تابع', 'Continue')}</span>`)}
        ${lrow('locked', 4, t('الجذر التربيعي لعدد موجب', 'Square root of a positive number'), t('مقفلة · بعد كسور مختزلة', 'Locked · after reduced fractions'))}
        ${uHead(2, t('قوى الأعداد · الحساب بالرموز', 'Powers · symbolic calculation'), t('0 من 3', '0 of 3'))}
        ${lrow('ready', 1, t('قوة عدد عادي', 'Powers of a rational number'), t('جاهزة بعد الوحدة 1', 'Ready after unit 1'))}
        ${uHead(3, t('معادلات ومتراجحات', 'Equations & inequalities'), t('قيد الإعداد', 'In preparation'))}
        ${lrow('soon', 1, t('معادلات الدرجة الأولى', 'First-degree equations'), t('قيد الإعداد · لم تُنشر بعد', 'In preparation · not published yet'))}`,
        { top: K.topbar({ title: t('مسار الجبر', 'Algebra path'), actions: `<span class="iconbtn">${ico('layers', 22)}</span>` }), nav: 'home' }),
    },
  });
})();
