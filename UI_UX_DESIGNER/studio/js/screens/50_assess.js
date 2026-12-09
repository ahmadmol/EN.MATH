/* Assessment: SCR-ASM-01 quiz start, 02 in quiz (+flag), 03 review before submit, 04 result by skill,
   07 Bac mock exam (setup, running timer, calm 10-min state), 08 mark-scheme report. */
(function () {
  const { t, AR, M, frame, topbar, btn, chip, ring, companion, ico, icoFill, register } = K;

  /* ---------- local style (prefix .asm-) ---------- */
  if (!document.getElementById('asm-style')) {
    const s = document.createElement('style'); s.id = 'asm-style';
    s.textContent = `
      .asm-dock { padding: 12px 20px 18px; border-top: 1px solid var(--outlineVariant); background: var(--surface); }
      .asm-sec { font-family: var(--font-display); font-weight: 600; font-size: var(--s16); margin: 18px 0 8px; display: flex; align-items: center; justify-content: space-between; gap: 8px; }
      .asm-stat { flex: 1; min-width: 0; border-radius: 16px; padding: 10px 6px 8px; text-align: center; background: color-mix(in srgb, var(--surface) 72%, transparent); }
      .asm-stat .num { font-size: var(--s22); font-weight: 700; line-height: 1.2; display: block; }
      .asm-rule { display: flex; gap: 12px; align-items: center; padding: 7px 0; font-size: var(--s14); line-height: 1.45; }
      .asm-rule .ri { width: 34px; height: 34px; border-radius: 11px; display: grid; place-items: center; background: var(--surfaceContainer); color: var(--primary); flex: none; }
      .asm-rule .ri svg { width: 19px; height: 19px; }
      .asm-seg { flex: 1; height: 8px; border-radius: 4px; background: var(--surfaceContainerHigh); position: relative; }
      .asm-tile { height: 56px; border-radius: 14px; display: flex; align-items: center; justify-content: center; gap: 6px; font-family: Inter; font-weight: 600; font-size: var(--s17); }
      .asm-paper { background: var(--surface); border-radius: 16px; box-shadow: inset 0 0 0 1px var(--outlineVariant); padding: 12px 16px; }
      .asm-pl { display: inline-flex; align-items: center; gap: 3px; direction: ltr; font-family: var(--font-math); color: var(--mathInk); font-size: var(--s17); }
      .asm-pl .c { min-width: 1.6em; height: 1.6em; padding: 0 .2em; box-sizing: border-box; border-radius: .8em; display: inline-grid; place-items: center; box-shadow: inset 0 0 0 1.6px currentColor; font-family: Inter; font-weight: 600; font-size: var(--s12_5); font-style: normal; }
      .asm-pl i { font-style: italic; }
      .asm-pl.inh { color: inherit; }
      .asm-mk { display: inline-flex; align-items: center; height: 26px; padding: 0 9px; border-radius: 8px; background: var(--surfaceContainer); color: var(--onSurfaceVariant); font-weight: 600; font-size: var(--s12_5); white-space: nowrap; }
      .asm-line { display: flex; gap: 10px; align-items: center; min-height: 50px; padding: 4px 12px; border-radius: 12px; direction: ltr; }
      .asm-line .ln { width: 22px; flex: none; font-family: Inter; font-size: var(--s12); color: var(--onSurfaceVariant); text-align: center; }
      .asm-line + .asm-line { margin-top: 4px; }
      .asm-caret { display: inline-block; width: 2px; height: 1.1em; background: var(--primary); margin-inline-start: 2px; vertical-align: middle; }
      .asm-timer { display: inline-flex; align-items: center; gap: 6px; height: 48px; padding: 0 12px 0 14px; border-radius: 24px; background: var(--surfaceContainer); color: var(--onSurface); direction: ltr; flex: none; }
      .asm-timer .num { font-size: var(--s16); }
      /* 200%: each part row becomes label on top, bar and score on their own line */
      body.fs-large .asm-sum { flex-wrap: wrap; padding: 8px 0; row-gap: 6px; }
      body.fs-large .asm-sum > .grow { flex: 1 1 calc(100% - 70px); }
      body.fs-large .asm-sum > span:first-child + .grow ~ span:not(.num) { flex: 1 1 auto !important; width: auto !important; min-width: 120px; }
      .asm-keys { display: grid; grid-template-columns: repeat(7, 1fr); gap: 5px; direction: ltr; }
      body.fs-large .asm-keys > span { font-size: min(var(--s19), 28px); }
      .asm-keys > span { height: 48px; border-radius: 12px; background: var(--surfaceContainer); display: grid; place-items: center; font-family: var(--font-math); font-size: var(--s19); color: var(--onSurface); }
      .asm-pchip { display: inline-flex; flex-direction: column; align-items: center; justify-content: center; gap: 1px; min-width: 58px; height: 52px; border-radius: 14px; background: var(--surfaceContainer); flex: 1; }
      .asm-pchip .mk { font-size: var(--s12); color: var(--onSurfaceVariant); font-weight: 500; line-height: 1; }
      .asm-pchip.on { background: var(--primaryContainer); box-shadow: inset 0 0 0 2px var(--primary); }
      .asm-pchip.done .asm-pl { color: var(--primary); }
      .asm-pchip.todo { background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); }
      .asm-qdot { width: 22px; height: 22px; border-radius: 7px; display: inline-grid; place-items: center; flex: none; }
      .asm-qdot svg { width: 14px; height: 14px; }
      .asm-miss { border-radius: 14px; padding: 10px 12px; background: var(--surfaceContainer); border-inline-start: 4px solid var(--secondary); font-size: var(--s14); line-height: 1.55; }
      body.fs-large .asm-stat { flex-basis: 40%; }
      body.fs-large .asm-pchip { flex: 1 1 0; min-width: 0; height: auto; min-height: 52px; padding: 6px 2px; }
      body.fs-large .asm-prow { flex-wrap: nowrap !important; }
    `;
    document.head.appendChild(s);
  }

  /* ---------- math helpers (D-007: Latin, LTR) ---------- */
  const vv = (s) => s.replace(/(^|[^a-zA-Z<\/])([a-zA-Z])(?![a-zA-Z>])/g, '$1<i>$2</i>');
  const op = (o) => `<span class="op">${o}</span>`;
  const F = (a, b) => M.m(M.frac(a, b));
  const dock = (inner) => `<div class="asm-dock">${inner}</div>`;
  const pl = (n, l = '', cls = '') => `<span class="asm-pl ${cls}"><span class="c">${n}</span>${l ? `<i>${l}</i>` : ''}</span>`;

  /* mastery glyphs (EDUCATIONAL_STRATEGY §7): attempted ○, familiar ◔, proficient ◑, mastered ● */
  const LV = [[t('بداية', 'Started'), 0], [t('مألوفة', 'Familiar'), 0.25], [t('ثابتة', 'Proficient'), 0.5], [t('متقنة', 'Mastered'), 1]];
  const pie = (lvl, size = 22, color = 'var(--primary)') => {
    const f = LV[lvl][1], r = size / 2 - 2, c = size / 2;
    let fill = '';
    if (f >= 1) fill = `<circle cx="${c}" cy="${c}" r="${r}" fill="${color}"/>`;
    else if (f > 0) { const a = f * 2 * Math.PI, x = c + r * Math.sin(a), y = c - r * Math.cos(a); fill = `<path d="M${c} ${c}L${c} ${c - r}A${r} ${r} 0 ${f > 0.5 ? 1 : 0} 1 ${x.toFixed(2)} ${y.toFixed(2)}Z" fill="${color}"/>`; }
    return `<svg width="${size}" height="${size}" style="flex:none"><circle cx="${c}" cy="${c}" r="${r}" fill="none" stroke="${color}" stroke-width="1.8"/>${fill}</svg>`;
  };

  /* =====================================================================
     G9 quiz: "operations on fractions", 8 items over 3 skills
     ===================================================================== */
  const QUIZ_T = t('اختبار: العمليات على الكسور', 'Quiz: operations on fractions');
  const SK = [
    { n: t('اختزال الكسور', 'Reducing fractions'), q: [1, 3, 6], lvl: 1 },
    { n: t('مقارنة الكسور وترتيبها', 'Comparing & ordering'), q: [2, 5, 7], lvl: 1 },
    { n: t('جمع الكسور وطرحها', 'Adding & subtracting'), q: [4, 8], lvl: 1 },
  ];

  register('SCR-ASM-01', {
    stage: 'g9', group: 'assess', title: 'Quiz start', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:18px 18px 16px">
          <div class="grid-paper" style="position:absolute;inset:0;opacity:.4"></div>
          <div class="fs-hide" style="position:absolute;top:6px;${AR ? 'left' : 'right'}:4px">${companion('lama', 'thinking', 112)}</div>
          <div class="fs-full" style="position:relative;max-width:228px">
            <div class="t-label" style="font-weight:600;opacity:.8">${t('نهاية البحث 2 · الوحدة 1', 'End of topic 2 · Unit 1')}</div>
            <div class="t-title-l" style="margin-top:4px">${QUIZ_T}</div>
            <div class="t-body" style="opacity:.85;margin-top:2px">${t('يقيس ما تستطيع فعله الآن دون مساعدة.', 'Measures what you can do now, unaided.')}</div>
          </div>
          <div class="row fs-wrap" style="position:relative;gap:8px;margin-top:14px">
            <div class="asm-stat"><span class="num">8</span><span class="t-label">${t('أسئلة', 'questions')}</span></div>
            <div class="asm-stat"><span class="num" style="direction:ltr">~10</span><span class="t-label">${t('دقائق، بلا مؤقت', 'min, untimed')}</span></div>
            <div class="asm-stat"><span class="num">0</span><span class="t-label">${t('خصم للتخطّي', 'skip penalty')}</span></div>
          </div>
        </div>
        <div class="asm-sec"><span>${t('ما يشمله الاختبار', 'What it covers')}</span><span class="t-label muted" style="font-family:var(--font-text)">${t('مستواك الآن', 'Your level now')}</span></div>
        <div class="card raised" style="padding:2px 14px">
          ${SK.map((s, i) => `<div class="row fs-wrap" style="gap:12px;min-height:52px;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}">
            <span class="grow t-label-l" style="font-weight:600">${s.n}</span>
            <span class="t-label muted" style="white-space:nowrap"><span class="num">${s.q.length}</span> ${t('أسئلة', 'items')}</span>
            <span class="row" style="gap:6px;min-width:78px;justify-content:flex-end">${pie(i === 0 ? 2 : 1)}<span class="t-label">${LV[i === 0 ? 2 : 1][0]}</span></span></div>`).join('')}
        </div>
        <div class="asm-sec"><span>${t('كيف يعمل', 'How it works')}</span></div>
        <div>
          ${[['bulb', t('لا تلميحات هنا، فهو يقيس ما تعرفه الآن.', 'No hints here: it measures what you know now.')],
            ['swap', t('تخطَّ أي سؤال وعد إليه. السؤال المتروك لا يُخصم منه شيء.', 'Skip any question and come back. Skipping costs nothing extra.')],
            ['flag', t('علّم ما تشكّ فيه، وراجعه قبل التسليم.', 'Flag anything you doubt and review it before submitting.')],
            ['chart', t('بعد التسليم: نتيجتك لكل مهارة، وخطوتك التالية.', 'After submitting: a result per skill and your next step.')]]
            .map(([i, s]) => `<div class="asm-rule"><span class="ri">${ico(i)}</span><span>${s}</span></div>`).join('')}
        </div>`,
        { top: topbar({ title: t('اختبار قصير', 'Short quiz') }),
          bottom: dock(`${btn(t('ابدأ الاختبار', 'Start the quiz'), 'primary block', 'play')}<div class="t-label muted" style="text-align:center;margin-top:8px">${t('تُحفظ إجاباتك تلقائيًا إن خرجت وعدت.', 'Answers are saved if you leave and come back.')}</div>`) }),
    },
  });

  /* quiz top: close · "question n of 8" · status segments · flag */
  const STC = { a: 'var(--primary)', f: 'var(--secondary)', u: 'var(--surfaceContainerHigh)', '': 'var(--surfaceContainerHigh)' };
  const qTop = (cur, st, flagged) => `
    <div class="row" style="gap:6px;padding:6px 12px 4px">
      <span class="iconbtn">${ico('x', 24)}</span>
      <div class="grow">
        <div class="row between"><span class="t-label-l">${t('السؤال', 'Question')} <span class="num">${cur}</span> ${t('من', 'of')} <span class="num">8</span></span>
          <span class="t-label muted row" style="gap:4px">${ico('bulb', 15)}${t('بلا تلميحات', 'No hints')}</span></div>
        <div class="row" style="gap:4px;margin-top:7px">${st.map((s, i) => `<span class="asm-seg" style="background:${i + 1 === cur ? 'transparent' : STC[s]};${i + 1 === cur ? `box-shadow:inset 0 0 0 2px ${flagged ? 'var(--secondary)' : 'var(--primary)'}` : ''}">${s === 'f' || (i + 1 === cur && flagged) ? `<i style="position:absolute;top:-5px;inset-inline-start:50%;width:6px;height:6px;border-radius:3px;background:var(--secondary)"></i>` : ''}</span>`).join('')}</div>
      </div>
      <span class="iconbtn" style="${flagged ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:var(--surfaceContainer)'};width:48px;height:48px">${flagged ? icoFill('flag', 22) : ico('flag', 22)}</span>
    </div>`;
  const OPTS = [['أ', 'A', '3', '7'], ['ب', 'B', '11', '12'], ['ج', 'C', '1', '6'], ['د', 'D', '5', '12']];
  const q4 = (flagged) => `
    <div class="row between" style="margin-top:8px"><span class="t-label" style="color:var(--primary);font-weight:600">${t('احسب، واختر الناتج في أبسط صورة', 'Compute and pick the simplest form')}</span>
      ${flagged ? chip(t('معلَّم للمراجعة', 'Flagged'), 'warn', 'flag') : ''}</div>
    <div class="card" style="margin-top:12px;padding:18px;display:flex;justify-content:center">${M.m(`${M.frac('2', '3')}${op('+')}${M.frac('1', '4')}${op('=')}<span style="display:inline-block;width:34px;height:1.15em;border-radius:8px;box-shadow:inset 0 0 0 2px var(--outline);vertical-align:middle"></span>`, 'display')}</div>
    <div style="margin-top:16px">${OPTS.map(([ka, ke, a, b], i) => `<div class="opt ${i === 0 ? 'sel' : ''}" style="min-height:60px"><span class="key">${t(ka, ke)}</span><div class="grow" style="font-size:var(--s20)">${F(a, b)}</div><span style="width:22px;height:22px;border-radius:11px;flex:none;box-shadow:inset 0 0 0 2px ${i === 0 ? 'var(--primary)' : 'var(--outline)'};display:grid;place-items:center">${i === 0 ? '<i style="width:10px;height:10px;border-radius:5px;background:var(--primary)"></i>' : ''}</span></div>`).join('<div style="height:8px"></div>')}</div>
    <div class="t-label muted" style="text-align:center;margin-top:12px">${t('لن تعرف الصواب الآن؛ النتيجة كاملة بعد التسليم.', 'No right/wrong yet: everything is shown after you submit.')}</div>`;
  const qDock = (answered = true) => dock(`<div class="row" style="gap:10px">
    <span class="iconbtn tonal" style="width:48px;height:48px">${ico('layers', 22)}</span>
    ${btn(t('السابق', 'Back'), 'outline', AR ? 'chevR' : 'chevL')}
    ${btn(answered ? t('التالي', 'Next') : t('تخطَّ الآن', 'Skip for now'), 'primary grow')}</div>`);

  register('SCR-ASM-02', {
    stage: 'g9', group: 'assess', title: 'Quiz in progress', variants: ['en', 'fs2'],
    states: {
      default: () => frame(q4(false), { top: qTop(4, ['a', 'a', 'f', '', '', '', '', ''], false), bottom: qDock() }),
      flagged: () => frame(q4(true), {
        top: qTop(4, ['a', 'a', 'f', '', '', '', '', ''], true), bottom: qDock(),
        overlay: `<div class="toast" style="bottom:104px">${ico('flag', 20)}<span class="grow">${t('علّمناه. ستجده في صفحة المراجعة قبل التسليم.', 'Flagged. You will see it on the review page before submitting.')}</span><span style="color:var(--primaryContainer);font-weight:700">${t('تراجع', 'Undo')}</span></div>` }),
    },
  });

  /* ---------- review before submit ---------- */
  const RV = ['a', 'a', 'f', 'f', 'u', 'a', 'a', 'a'];
  const tile = (s, i) => {
    const st = { a: 'background:var(--primaryContainer);color:var(--onPrimaryContainer)', f: 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)', u: 'background:var(--surface);color:var(--onSurfaceVariant);border:2px dashed var(--outline)' }[s];
    const ic = { a: icoFill('check', 16), f: icoFill('flag', 16), u: '' }[s];
    return `<div class="asm-tile" style="${st}"><span>${i + 1}</span>${ic}</div>`;
  };
  const reviewRow = (n, kind, prompt, ans, cta) => `<div class="card raised" style="padding:12px 14px;display:flex;gap:12px;align-items:center">
    <span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;flex:none;font:700 var(--s16) Inter;${kind === 'u' ? 'background:var(--surfaceContainer);color:var(--onSurfaceVariant)' : 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)'}">${n}</span>
    <div class="grow t-label-l" style="font-weight:500;font-size:var(--s15)">${prompt}</div>
    ${ans ? `<div style="text-align:center;flex:none;padding:4px 10px;border-radius:12px;background:var(--surfaceContainer)"><div class="t-label muted" style="font-size:var(--s12)">${t('إجابتك', 'Yours')}</div><div style="font-size:var(--s16)">${ans}</div></div>` : ''}
    ${cta}</div>`;
  const reviewBody = () => `
    <div class="row" style="gap:8px">
      ${[['5', t('مُجاب', 'Answered'), 'var(--primary)', 'check'], ['2', t('معلَّم', 'Flagged'), 'var(--secondary)', 'flag'], ['1', t('بلا إجابة', 'Blank'), 'var(--onSurfaceVariant)', 'help']].map(([n, l, c, i]) => `<div class="card grow" style="padding:10px 8px;text-align:center"><div class="row" style="gap:6px;justify-content:center;color:${c}">${ico(i, 18)}<span class="num" style="font-size:var(--s22);font-weight:700">${n}</span></div><div class="t-label muted">${l}</div></div>`).join('')}
    </div>
    <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:8px;margin-top:12px;direction:${AR ? 'rtl' : 'ltr'}">${RV.map(tile).join('')}</div>
    <div class="asm-sec"><span>${t('بلا إجابة', 'Not answered')}</span></div>
    ${reviewRow(5, 'u', `${t('قارن', 'Compare')} ${M.m(`${M.frac('7', '9')}<span style="display:inline-block;width:24px;height:1.1em;margin:0 .3em;border-radius:7px;box-shadow:inset 0 0 0 2px var(--outline);vertical-align:middle"></span>${M.frac('4', '5')}`)}`, '', `<span class="btn tonal" style="padding:0 18px">${t('أجب', 'Answer')}</span>`)}
    <div class="asm-sec"><span>${t('علّمتَها للمراجعة', 'You flagged these')}</span></div>
    ${reviewRow(3, 'f', `${t('اختزل', 'Reduce')} ${F('18', '24')}`, F('3', '4'), `<span class="chev" style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 22)}</span>`)}
    <div style="height:8px"></div>
    ${reviewRow(4, 'f', `${t('احسب', 'Compute')} ${M.m(`${M.frac('2', '3')}${op('+')}${M.frac('1', '4')}`)}`, F('3', '7'), `<span class="chev" style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 22)}</span>`)}`;
  const reviewDock = () => dock(`<div class="row t-label muted" style="gap:8px;margin-bottom:10px;align-items:flex-start">${ico('info', 18)}<span>${t('التسليم نهائي. السؤال المتروك يُحسب غير صحيح فقط، بلا خصم إضافي.', 'Submitting is final. A blank counts as not correct, nothing more.')}</span></div>${btn(t('سلّم الاختبار', 'Submit quiz'), 'primary block')}`);

  register('SCR-ASM-03', {
    stage: 'g9', group: 'assess', title: 'Review before submit', variants: ['en', 'fs2'],
    states: {
      default: () => frame(reviewBody(), { top: topbar({ title: t('راجع قبل التسليم', 'Review before submitting') }), bottom: reviewDock() }),
      confirm: () => frame(reviewBody(), {
        top: topbar({ title: t('راجع قبل التسليم', 'Review before submitting') }), bottom: reviewDock(),
        overlay: `<div class="scrim"></div><div class="dialog">
          <span style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('help', 26)}</span>
          <div class="t-title-l" style="margin-top:14px">${t('سؤال واحد بلا إجابة', 'One question is blank')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('السؤال 5 ما زال فارغًا وسيُحسب غير صحيح. بعد التسليم لا يمكن تغيير الإجابات.', 'Question 5 is still blank and will count as not correct. Answers can’t be changed after submitting.')}</div>
          <div class="t-label row" style="gap:6px;margin-top:10px;color:var(--primary)">${ico('clock', 16)}${t('لا عجلة؛ لا مؤقت في هذا الاختبار.', 'No rush: this quiz is untimed.')}</div>
          <div style="margin-top:18px">${btn(t('أجب عن السؤال 5', 'Answer question 5'), 'primary block')}</div>
          <div style="margin-top:8px">${btn(t('سلّم كما هو', 'Submit as is'), 'outline block')}</div>
        </div>` }),
    },
  });

  /* ---------- result: per skill, misconception, next step ---------- */
  const qd = (r) => `<span class="asm-qdot" style="${r === 1 ? 'background:var(--correctContainer);color:var(--correct)' : r === 0 ? 'background:var(--incorrectContainer);color:var(--incorrect)' : 'background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)'}">${r === 1 ? icoFill('check', 14) : r === 0 ? icoFill('x', 14) : icoFill('minus', 14)}</span>`;
  const result = (o) => frame(`
    <div class="row" style="gap:14px;align-items:center;margin-top:2px">
      <div class="fs-hide" style="width:92px;flex:none">${companion('lama', o.pose, 128)}</div>
      <div class="grow">
        <div class="t-label muted">${QUIZ_T}</div>
        <div class="row" style="gap:8px;align-items:baseline;margin-top:2px"><span class="num" style="font-size:var(--s40);font-weight:700;line-height:1.1">${o.score}</span><span class="t-title muted">${t('من 8', 'of 8')}</span></div>
        <div class="row" style="gap:4px;margin-top:6px">${o.q.map(qd).join('')}</div>
        <div class="t-label muted" style="margin-top:6px">${o.lead}</div>
      </div>
    </div>
    <div class="asm-sec"><span>${t('نتيجتك لكل مهارة', 'Result by skill')}</span></div>
    <div class="card raised" style="padding:4px 14px">
      ${o.sk.map((s, i) => `<div style="padding:11px 0;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}">
        <div class="row between fs-wrap" style="gap:8px"><span class="t-label-l">${SK[i].n}</span><span class="num" style="font-size:var(--s16)">${SK[i].q.filter((n) => o.q[n - 1] === 1).length}/${SK[i].q.length}</span></div>
        <div class="row between fs-wrap" style="gap:8px;margin-top:6px">
          <span class="row" style="gap:4px">${SK[i].q.map((n) => qd(o.q[n - 1])).join('')}</span>
          <span class="row t-label" style="gap:6px;color:${s.tone}">${pie(s.from, 18, s.tone)}${s.to !== s.from ? `${ico(AR ? 'chevL' : 'chevR', 14)}${pie(s.to, 18, s.tone)}` : ''}<span style="font-weight:600">${s.label}</span></span>
        </div>
        ${s.note ? `<div class="asm-miss" style="margin-top:8px">${s.note}</div>` : ''}
      </div>`).join('')}
    </div>
    ${o.calib ? `<div class="row t-label" style="gap:8px;margin-top:10px;color:var(--onSurfaceVariant);align-items:flex-start">${ico('flag', 17)}<span>${o.calib}</span></div>` : ''}
    <div style="height:6px"></div>`,
    { top: `<div class="row between" style="padding:6px 12px"><span class="iconbtn">${ico('x', 24)}</span><span class="t-label muted row" style="gap:6px;padding-inline-end:8px">${ico('shield', 16)}${t('النتيجة محفوظة ونهائية', 'Result saved and final')}</span></div>`,
      bottom: dock(`<div class="row" style="gap:12px;margin-bottom:10px"><span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;flex:none;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('target', 22)}</span>
        <div class="grow"><div class="t-label" style="color:var(--primary);font-weight:600">${t('خطوتك التالية', 'Your next step')}</div><div class="t-label-l">${o.next}</div><div class="t-label muted">${o.nextSub}</div></div></div>
        <div class="row fs-col" style="gap:10px">${btn(t('راجع إجاباتك', 'Review answers'), 'outline')}${btn(o.nextCta, 'primary grow', 'play')}</div>`) });

  const misc = `<div style="font-weight:600">${t('السؤال 4: جمعتَ البسطين معًا والمقامين معًا', 'Q4: you added the tops and the bottoms')}</div>
    <div style="display:grid;grid-template-columns:auto 1fr;gap:4px 10px;align-items:center;margin-top:6px">
      <span class="row" style="gap:4px;color:var(--incorrect)">${icoFill('x', 14)}${t('إجابتك', 'Yours')}</span><span>${M.m(`${M.frac('2', '3')}${op('+')}${M.frac('1', '4')}${op('≠')}${M.frac('2+1', '3+4')}`)}</span>
      <span class="row" style="gap:4px;color:var(--correct)">${icoFill('check', 14)}${t('وحّد المقام', 'Common base')}</span><span>${M.m(`${M.frac('8', '12')}${op('+')}${M.frac('3', '12')}${op('=')}${M.frac('11', '12')}`)}</span>
    </div>`;
  register('SCR-ASM-04', {
    stage: 'g9', group: 'assess', title: 'Quiz result by skill', variants: ['en', 'fs2'],
    states: {
      default: () => result({
        pose: 'success', score: 6, q: [1, 1, 1, 0, -1, 1, 1, 1],
        lead: t('الاختزال صار نقطة قوة. الجمع يحتاج تثبيتًا.', 'Reducing is now a strength. Adding needs work.'),
        sk: [
          { got: 3, from: 1, to: 2, label: t('صارت «ثابتة»', 'Now proficient'), tone: 'var(--correct)' },
          { got: 2, from: 1, to: 1, label: t('«مألوفة» كما هي', 'Still familiar'), tone: 'var(--primary)' },
          { got: 1, from: 1, to: 1, label: t('يحتاج تثبيتًا', 'Needs practice'), tone: 'var(--secondary)', note: misc },
        ],
        calib: t('علّمتَ سؤالين: الأول كان صحيحًا، والثاني كان فيه الخطأ. حدسك في محلّه.', 'You flagged two: one was right, the other held the mistake. Good instinct.'),
        next: t('جولة إصلاح: جمع الكسور بمقامات مختلفة', 'Fix round: adding unlike fractions'),
        nextSub: t('4 أسئلة جديدة · نحو 4 دقائق · التلميحات متاحة', '4 new items · about 4 min · hints on'),
        nextCta: t('ابدأ الإصلاح', 'Start the fix round'),
      }),
      'needs-work': () => result({
        pose: 'encouragement', score: 3, q: [1, 0, 0, 0, 1, 1, -1, 0],
        lead: t('صار واضحًا من أين تبدأ، وهذا مفيد.', 'Now it’s clear where to start, which is useful.'),
        sk: [
          { got: 2, from: 1, to: 1, label: t('«مألوفة» كما هي', 'Still familiar'), tone: 'var(--primary)' },
          { got: 1, from: 1, to: 1, label: t('يحتاج تثبيتًا', 'Needs practice'), tone: 'var(--secondary)' },
          { got: 0, from: 1, to: 0, label: t('نعود إليه بمثال', 'Back to an example'), tone: 'var(--secondary)', note: misc },
        ],
        calib: '',
        next: t('مثال محلول: جمع كسرين بمقامين مختلفين', 'Worked example: adding unlike fractions'),
        nextSub: t('5 دقائق · ثم 3 أسئلة موجّهة', '5 min · then 3 guided items'),
        nextCta: t('ابدأ المثال', 'Start the example'),
      }),
    },
  });

  /* =====================================================================
     Bac mock exam: f(x) = x − 1 + 4/(x+1) on ]−1, +∞[
     ===================================================================== */
  const FX = () => `${vv('f(x)')}${op('=')}${vv('x')}${op('−')}1${op('+')}${M.frac('4', vv('x') + '+1')}`;
  const DOM = `]−1,${'&#8239;'}+∞[`;
  const stem = (compact) => compact
    ? `<div class="asm-paper row fs-col" style="gap:10px;padding:8px 14px"><span class="t-label muted">${t('التابع', 'Function')}</span><span class="grow" style="font-size:var(--s15)">${M.m(FX())}</span><span class="t-label muted" style="white-space:nowrap">${M.m(DOM)}</span><span style="color:var(--onSurfaceVariant);display:inline-flex;transform:rotate(90deg)">${ico('chevR', 18)}</span></div>`
    : `<div class="asm-paper">
        <div class="t-body">${t('ليكن', 'Let')} ${M.m(vv('f'))} ${t('التابع المعرّف على المجال', 'be the function defined on')} ${M.m(DOM)} ${t('وفق:', 'by:')}</div>
        <div style="text-align:center;margin:6px 0 4px;font-size:var(--s20)">${M.m(FX())}</div>
        <div class="t-body">${t('وليكن', 'and let')} ${M.m(vv('C'))} ${t('خطّه البياني في معلم متجانس.', 'be its graph in an orthonormal frame.')}</div>
      </div>`;
  const PARTS = [[1, 'a'], [1, 'b'], [2, 'a'], [2, 'b'], [3, '']];
  const partChips = (st) => `<div class="row asm-prow" style="gap:4px;margin:4px 0 12px">${PARTS.map(([n, l], i) => {
    const s = st[i];
    return `<div class="asm-pchip ${s === 'c' ? 'on' : s === 'd' ? 'done' : 'todo'}" style="position:relative">${pl(n, l)}<span class="mk">${s === 'd' ? `<span style="color:var(--primary)">${icoFill('check', 12)}</span>` : '20'}</span>${s === 'w' ? '<i style="position:absolute;top:6px;inset-inline-end:6px;width:8px;height:8px;border-radius:4px;background:var(--secondary)"></i>' : ''}</div>`;
  }).join('')}</div>`;
  const timer = (time, calm) => `<span class="asm-timer" style="${calm ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : ''}">${ico('clock', 18)}<span class="num">${time}</span><span style="opacity:.7;display:inline-flex">${ico('eye', 18)}</span></span>`;
  const exTop = (time, calm) => `<div class="row" style="gap:6px;padding:6px 12px 4px">
    <span class="iconbtn">${ico('x', 24)}</span>
    <div class="grow"><div class="fs-hide"><div class="t-label muted">${t('المسألة الأولى', 'Problem 1')}</div><div class="t-label-l">${t('100 درجة', '100 marks')}</div></div></div>
    ${timer(time, calm)}<span class="iconbtn tonal" style="width:48px;height:48px">${ico('layers', 22)}</span></div>`;
  const line = (n, html, active) => `<div class="asm-line" style="${active ? 'background:var(--primaryContainer);box-shadow:inset 0 0 0 2px var(--primary)' : 'background:var(--surfaceContainer)'}"><span class="ln">${n}</span><span style="font-size:var(--s18)">${M.m(html)}</span>${active ? '<span class="asm-caret"></span>' : ''}</div>`;
  // Two rows: structure keys, then a «123» digits layer and the operators (review: the exam keypad had no digits).
  const keys = () => `<div class="asm-keys">${[vv('x'), M.m('□<sup>2</sup>'), '(', ')', M.m(M.frac('□', '□')).replace('class="math', 'style="font-size:.7em" class="math'), '′', ico('backspace', 22)].map((k) => `<span>${k}</span>`).join('')}
    ${[`<b style="font-family:var(--font-body);font-size:var(--s15)">123</b>`, '+', '−', '×', '=', M.m('√□'), M.m('e<sup>□</sup>')].map((k, i) => `<span${i === 0 ? ' style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)"' : ''}>${k}</span>`).join('')}</div>`;
  const partHead = (n, l, text) => `<div class="row" style="gap:10px;align-items:flex-start;margin-top:14px">${pl(n, l)}<div class="grow t-body-l" style="font-size:var(--s16)">${text}</div><span class="asm-mk">${t('20 درجة', '20 marks')}</span></div>`;

  register('SCR-ASM-07', {
    stage: 'bac', group: 'assess', title: 'Bac mock exam', variants: ['en', 'fs2'],
    states: {
      setup: () => frame(`
        <div class="card hero" style="background:var(--primary);color:var(--onPrimary);position:relative;overflow:hidden;padding:18px">
          <svg width="353" height="200" style="position:absolute;inset:0;opacity:.16"><path d="M0 170 C 80 165, 120 40, 190 60 S 300 150, 353 20" stroke="#fff" stroke-width="1.6" fill="none"/><path d="M0 120 L353 30" stroke="#fff" stroke-width="1" stroke-dasharray="4 6"/></svg>
          <div style="position:relative">
            <div class="t-label" style="opacity:.85">${t('ورقة أصلية بنمط الامتحان الرسمي', 'Original paper in the official style')}</div>
            <div class="t-title-l" style="margin-top:2px">${t('الامتحان التجريبي 3', 'Mock exam 3')}</div>
            <div class="row fs-wrap" style="gap:8px;margin-top:12px">
              ${[['3', t('ساعات', 'hours')], ['600', t('درجة', 'marks')], ['10', t('أسئلة ومسائل', 'questions')]].map(([n, l]) => `<div class="grow" style="border-radius:14px;padding:8px 6px;text-align:center;background:rgba(255,255,255,.14)"><div class="num" style="font-size:var(--s22);font-weight:700;line-height:1.2">${n}</div><div class="t-label" style="opacity:.85">${l}</div></div>`).join('')}
            </div>
          </div>
        </div>
        <div class="asm-sec"><span>${t('المدة', 'Length')}</span></div>
        <div class="segmented" style="height:48px"><span class="on">${t('الورقة كاملة · 3 ساعات', 'Full paper · 3 h')}</span><span>${t('مسألة واحدة · 45 د', 'One problem · 45 min')}</span></div>
        <div class="asm-sec"><span>${t('بنية الورقة', 'Paper structure')}</span><span class="t-label muted" style="font-family:var(--font-text)">${t('الدرجات', 'Marks')}</span></div>
        <div class="card raised" style="padding:2px 14px">
          ${[[t('أولًا: أربعة أسئلة قصيرة', 'I. Four short questions'), '4 × 40', '160'], [t('ثانيًا: أربعة تمارين', 'II. Four exercises'), '4 × 60', '240'], [t('ثالثًا: مسألتان', 'III. Two problems'), '2 × 100', '200']]
            .map(([a, b, c], i) => `<div class="row" style="gap:10px;min-height:48px;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}"><span class="grow t-label-l" style="font-weight:500">${a}</span><span class="t-label muted num" style="direction:ltr;font-weight:500">${b}</span><span class="num" style="width:40px;text-align:end">${c}</span></div>`).join('')}
        </div>
        <div style="margin-top:12px">
          ${[['timer', t('مؤقت حقيقي، وتستطيع إخفاءه متى شئت.', 'A real timer that you can hide any time.')],
            ['refresh', t('حفظ تلقائي، حتى لو أُغلق التطبيق.', 'Autosaves, even if the app closes.')],
            ['pencil', t('جهّز ورقة وقلمًا للمسودة، كما في القاعة.', 'Keep paper and pen for scratch work, as in the hall.')],
            ['exam', t('تصحيح بسلّم علامات لكل خطوة، كما يصحّح المصحّحون.', 'Marked step by step against a mark scheme.')]]
            .map(([i, s]) => `<div class="asm-rule"><span class="ri">${ico(i)}</span><span>${s}</span></div>`).join('')}
        </div>`,
        { top: topbar({ title: t('امتحان تجريبي', 'Mock exam') }),
          bottom: dock(`${btn(t('ابدأ الامتحان', 'Start the exam'), 'primary block', 'play')}<div class="t-label muted" style="text-align:center;margin-top:8px">${t('يبدأ المؤقت عند الضغط. اختر وقتًا مريحًا لثلاث ساعات.', 'The timer starts on tap. Pick a calm 3-hour slot.')}</div>`) }),

      running: () => frame(`
        ${partChips(['d', 'd', 'c', '', ''])}
        <div class="fs-hide">${stem(false)}</div><div class="fs-show"><span class="chip" style="min-height:48px">${ico('file', 18)}${t('نص المسألة', 'Problem text')}${ico('chevL', 16).replace('<svg', '<svg style="transform:rotate(-90deg)"')}</span></div>
        <div class="fs-hide">${partHead(2, 'a', `${t('أثبت أنّ', 'Show that')} ${M.m(`${vv('f′(x)')}${op('=')}${M.frac(vv('(x−1)(x+3)'), vv('(x+1)') + '<sup>2</sup>')}`)} ${t('أيًّا كان', 'for every')} ${M.m(vv('x'))} ${t('من المجال.', 'in the domain.')}`)}</div>
        <div class="fs-show" style="margin-top:10px"><span class="chip" style="min-height:48px">${pl(2, 'a')}${t('نص الجزء', 'Part text')}${ico('chevL', 16).replace('<svg', '<svg style="transform:rotate(-90deg)"')}</span></div>
        <div class="row between" style="margin:14px 0 8px"><span class="t-label-l">${t('حلّك', 'Your working')}</span><span class="t-label muted">${t('يُحفظ كل سطر تلقائيًا', 'Each line autosaves')}</span></div>
        <div class="fs-hide">${line(1, `${vv('f′(x)')}${op('=')}1${op('−')}${M.frac('4', vv('(x+1)') + '<sup>2</sup>')}`)}
        ${line(2, `${op('=')}${M.frac(vv('(x+1)') + '<sup>2</sup>' + op('−') + '4', vv('(x+1)') + '<sup>2</sup>')}`)}</div>
        <div class="fs-show t-label muted" style="margin-bottom:6px">${t('سطران محفوظان فوق', '2 saved lines above')}</div>
        ${line(3, `${op('=')}${M.frac(vv('(x+1−2)(x+1+2)'), vv('(x+1)') + '<sup>2</sup>')}`, true)}`,
        { top: exTop('2:14:36'),
          bottom: dock(`${keys()}<div class="row" style="gap:10px;margin-top:10px">${btn(t('سطر جديد', 'New line'), 'outline', 'plus')}${btn(t('التالي:', 'Next:') + ' ' + pl(2, 'b', 'inh'), 'primary grow')}</div>`) }),

      'ten-left': () => frame(`
        ${partChips(['d', 'd', 'd', 'w', 'c'])}
        <div class="fs-show row t-label-l" style="gap:8px;min-height:48px;padding:6px 12px;border-radius:14px;margin-bottom:8px;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('clock', 20)}<span class="grow">${t('بقيت 10 دقائق', '10 min left')} · ${pl(2, 'b')} ${t('فارغ', 'empty')}</span></div>
        <div class="card fs-hide" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer);padding:12px 14px;margin-bottom:10px">
          <div class="row" style="gap:10px">${ico('clock', 22)}<span class="t-label-l grow">${t('بقيت 10 دقائق', '10 minutes left')}</span><span class="row" style="gap:4px;height:40px;padding:0 12px;border-radius:20px;background:var(--surface);font-weight:600;font-size:var(--s13)">${t('انتقل إلى', 'Go to')} ${pl(2, 'b', 'inh')}</span></div>
          <div class="t-label" style="margin-top:6px;line-height:1.5;opacity:.9">${t('الجزء', 'Part')} ${pl(2, 'b')} ${t('ما زال فارغًا. الحل الجزئي يأخذ درجاته، فاكتب ما تعرفه.', 'is still empty. Partial work earns marks, so write what you know.')}</div>
        </div>
        <div class="fs-hide">${stem(true)}</div>
        <div class="fs-show row" style="gap:8px;flex-wrap:wrap"><span class="chip" style="min-height:48px">${ico('file', 18)}${t('نص المسألة', 'Problem text')}${ico('chevL', 16).replace('<svg', '<svg style="transform:rotate(-90deg)"')}</span><span class="chip" style="min-height:48px">${pl(3, '')}${t('نص الجزء', 'Part text')}${ico('chevL', 16).replace('<svg', '<svg style="transform:rotate(-90deg)"')}</span></div>
        <div class="fs-hide">${partHead(3, '', `${t('اكتب معادلة المماس', 'Write the equation of the tangent')} ${M.m(vv('T'))} ${t('للخط', 'to')} ${M.m(vv('C'))} ${t('في النقطة التي فاصلتها', 'at the point with abscissa')} ${M.m('0')}.`)}</div>
        <div class="row between" style="margin:14px 0 8px"><span class="t-label-l">${t('حلّك', 'Your working')}</span><span class="t-label muted">${t('يُحفظ كل سطر تلقائيًا', 'Each line autosaves')}</span></div>
        <div class="fs-hide">${line(1, `${vv('f(0)')}${op('=')}3`)}
        ${line(2, `${vv('f′(0)')}${op('=')}−3`)}</div>
        <div class="fs-show t-label muted" style="margin-bottom:6px">${t('سطران محفوظان فوق', '2 saved lines above')}</div>
        ${line(3, `${vv('y')}${op('=')}${vv('f′(0)')}${vv('(x−0)')}${op('+')}${vv('f(0)')}`)}
        ${line(4, `${vv('y')}${op('=')}−3${vv('x')}`, true)}`,
        { top: exTop('0:09:52', true),
          bottom: dock(`${keys()}<div class="row" style="gap:10px;margin-top:10px">${btn(t('سطر جديد', 'New line'), 'outline', 'plus')}${btn(t('راجع وسلّم', 'Review & submit'), 'primary grow')}</div>`) }),
    },
  });

  /* ---------- mark-scheme report ---------- */
  const PR = [
    { p: [1, 'a'], d: t('النهايتان والمقارب الشاقولي', 'Limits and vertical asymptote'), got: 20 },
    { p: [1, 'b'], d: t('المقارب المائل والوضع النسبي', 'Oblique asymptote, relative position'), got: 14 },
    { p: [2, 'a'], d: t('حساب المشتق وتحليله', 'Derivative and factorising'), got: 20 },
    { p: [2, 'b'], d: t('جدول التغيّرات', 'Table of variations'), got: 12 },
    { p: [3, ''], d: t('معادلة المماس', 'Tangent equation'), got: 13 },
  ];
  const bar = (got, max = 20) => `<span style="display:block;width:64px;height:8px;border-radius:4px;background:var(--surfaceContainerHigh);overflow:hidden;flex:none"><i style="display:block;height:100%;width:${(got / max) * 100}%;background:${got === max ? 'var(--correct)' : 'var(--secondary)'};border-radius:4px"></i></span>`;

  /* variation table, Syrian textbook layout (LTR), with cells the learner missed outlined */
  const varTable = (missed) => {
    const W = 321, c0 = 58, xs = [c0 + 18, c0 + 130, W - 22];
    const T = (x, y, s, o = {}) => `<text x="${x}" y="${y}" text-anchor="${o.a || 'middle'}" font-family="STIX Text" font-size="${o.fs || 18}" font-style="${o.i ? 'italic' : 'normal'}" fill="${o.c || 'var(--mathInk)'}">${s}</text>`;
    const miss = (x, y, w = 40, h = 28) => missed ? `<rect x="${x - w / 2}" y="${y - h / 2 - 6}" width="${w}" height="${h}" rx="8" fill="none" stroke="var(--secondary)" stroke-width="2" stroke-dasharray="4 3"/>` : '';
    return `<svg width="${W}" height="166" style="display:block;margin:0 auto;direction:ltr">
      <rect x="0.5" y="0.5" width="${W - 1}" height="165" rx="12" fill="var(--surface)" stroke="var(--outlineVariant)"/>
      <line x1="${c0}" y1="0" x2="${c0}" y2="166" stroke="var(--outlineVariant)"/><line x1="0" y1="38" x2="${W}" y2="38" stroke="var(--outlineVariant)"/><line x1="0" y1="74" x2="${W}" y2="74" stroke="var(--outlineVariant)"/>
      ${T(c0 / 2, 25, 'x', { i: 1 })}${T(c0 / 2, 61, "f ′(x)", { i: 1, fs: 16 })}${T(c0 / 2, 126, 'f', { i: 1 })}
      ${T(xs[0], 25, '−1')}${T(xs[1], 25, '1')}${T(xs[2], 25, '+∞')}
      <line x1="${xs[0] - 3}" y1="38" x2="${xs[0] - 3}" y2="166" stroke="var(--mathInk)" stroke-width="1.4"/><line x1="${xs[0] + 1}" y1="38" x2="${xs[0] + 1}" y2="166" stroke="var(--mathInk)" stroke-width="1.4"/>
      ${T((xs[0] + xs[1]) / 2, 62, '−')}${T(xs[1], 62, '0')}${T((xs[1] + xs[2]) / 2, 62, '+')}
      ${T(xs[0] + 20, 100, '+∞')}${miss(xs[0] + 20, 100)}
      ${T(xs[1], 156, '2')}${miss(xs[1], 156, 30)}
      ${T(xs[2] - 4, 100, '+∞')}${miss(xs[2] - 4, 100)}
      <path d="M${xs[0] + 40} 98 L${xs[1] - 16} 138" stroke="var(--mathInk)" stroke-width="1.6" fill="none" marker-end="url(#ah)"/>
      <path d="M${xs[1] + 16} 138 L${xs[2] - 26} 98" stroke="var(--mathInk)" stroke-width="1.6" fill="none" marker-end="url(#ah)"/>
      <defs><marker id="ah" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0 L10 5 L0 10 z" fill="var(--mathInk)"/></marker></defs>
    </svg>`;
  };

  register('SCR-ASM-08', {
    stage: 'bac', group: 'assess', title: 'Mark-scheme report', variants: ['en', 'fs2'],
    states: {
      summary: () => frame(`
        <div class="card hero" style="background:var(--primary);color:var(--onPrimary);padding:16px 18px">
          <div class="row between fs-wrap" style="gap:12px">
            <div><div class="t-label" style="opacity:.85">${t('المسألة الأولى · دراسة تابع', 'Problem 1 · function study')}</div>
              <div class="row" style="gap:6px;align-items:baseline;direction:ltr;justify-content:${AR ? 'flex-end' : 'flex-start'}"><span class="num" style="font-size:var(--s44);font-weight:700;line-height:1.1">79</span><span class="num" style="font-size:var(--s20);opacity:.8">/ 100</span></div></div>
            <div class="t-label fs-full" style="opacity:.9;max-width:150px">${t('خسرت 21 درجة في 3 مواضع، وكلها قابلة للاسترداد.', 'You lost 21 marks in 3 places, all recoverable.')}</div>
          </div>
          <div class="row" style="gap:3px;margin-top:12px" aria-hidden="true">${PR.map((r) => `<span style="flex:1;height:10px;border-radius:5px;background:rgba(255,255,255,.22);overflow:hidden"><i style="display:block;height:100%;width:${r.got * 5}%;background:var(--onPrimary)"></i></span>`).join('')}</div>
        </div>
        <div class="asm-sec"><span>${t('الدرجات حسب الأجزاء', 'Marks by part')}</span></div>
        <div class="card raised" style="padding:0 14px">
          ${PR.map((r, i) => `<div class="row asm-sum" style="gap:10px;min-height:52px;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}">${pl(...r.p)}<span class="grow t-label" style="font-size:var(--s14)">${r.d}</span>${bar(r.got)}<span class="num" style="min-width:44px;text-align:end;direction:ltr;${r.got < 20 ? 'color:var(--secondary)' : ''}">${r.got}/20</span></div>`).join('')}
        </div>
        <div class="asm-sec"><span>${t('أين خسرت الدرجات', 'Where the marks went')}</span></div>
        ${[[[1, 'b'], '−6', `${t('ذكرتَ أن', 'You stated')} ${M.m(vv('C'))} ${t('فوق', 'is above')} ${M.m('Δ')} ${t('دون دراسة إشارة', 'without studying the sign of')} ${M.m(`${vv('f(x)')}${op('−')}${vv('(x−1)')}${op('=')}${M.frac('4', vv('x') + '+1')}`)}`],
           [[2, 'b'], '−8', `${t('الجدول بلا نهايتي الطرفين، ولم تذكر القيمة الصغرى', 'Table missing end limits; minimum not stated:')} ${M.m(`${vv('f(1)')}${op('=')}2`)}`],
           [[3, ''], '−7', `${t('خطأ إشارة في الناتج، وحُفظت لك درجات الطريقة. كتبتَ', 'Sign slip; method marks kept. You wrote')} ${M.m(`${vv('y')}${op('=')}−3${vv('x')}${op('−')}3`)} ${t('والصحيح', 'but it is')} ${M.m(`${vv('y')}${op('=')}−3${vv('x')}${op('+')}3`)}`]]
          .map(([p, m, s]) => `<div class="row" style="gap:12px;align-items:flex-start;padding:10px 0;border-bottom:1px solid var(--outlineVariant)">${pl(...p)}<span class="grow t-body" style="font-size:var(--s14);line-height:1.6">${s}</span><span class="num" style="color:var(--secondary);direction:ltr">${m}</span></div>`).join('')}
        <div class="t-label muted row" style="gap:6px;margin-top:10px;align-items:flex-start">${ico('info', 16)}<span>${t('صُحّحت آليًا بسلّم علامات بنمط التصحيح الرسمي؛ قد يختلف تقدير مصحّح عن آخر قليلًا.', 'Auto-marked with an official-style scheme; human markers may differ slightly.')}</span></div>`,
        { top: topbar({ title: t('تقرير التصحيح', 'Marking report') }),
          bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('الحل النموذجي', 'Model solution'), 'outline')}${btn(t('تدرّب على جدول التغيّرات', 'Practise variation tables'), 'primary grow')}</div>`) }),

      'part-detail': () => frame(`
        <div class="row" style="gap:12px;align-items:center">
          ${ring(60, 64, 7, 'var(--secondary)', `<span class="num" style="font-size:var(--s16);font-weight:700;direction:ltr;display:block;line-height:1">12<span style="font-size:var(--s12);opacity:.7">/20</span></span>`)}
          <div class="grow"><div class="row" style="gap:8px">${pl(2, 'b')}<span class="t-title">${t('نظّم جدولًا بتغيّرات', 'Tabulate the variations of')} ${M.m(vv('f'))}</span></div>
            <div class="t-label muted" style="margin-top:2px">${t('12 من 20 درجة · 3 بنود في سلّم العلامات', '12 of 20 marks · 3 scheme items')}</div></div>
        </div>
        <div class="asm-sec"><span>${t('سلّم العلامات', 'Mark scheme')}</span><span class="t-label muted" style="font-family:var(--font-text)">${t('حصلت / الكاملة', 'got / max')}</span></div>
        <div class="card raised" style="padding:2px 14px">
          ${[['ok', `${t('إشارة', 'Sign of')} ${M.m(vv('f′(x)'))}: ${t('سالبة على', 'negative on')} ${M.m(']−1,&#8239;1[')} ${t('وموجبة على', 'positive on')} ${M.m(']1,&#8239;+∞[')}`, 8, 8, ''],
             ['part', t('الجدول: اتجاه التغيّر والنهايتان عند الطرفين', 'Table: directions and both end limits'), 4, 8, t('الأسهم صحيحة، والنهايتان', 'Arrows right; the limits') + ' ' + M.m('+∞') + ' ' + t('غائبتان.', 'are missing.')],
             ['no', `${t('القيمة الصغرى المحلية', 'Local minimum')} ${M.m(`${vv('f(1)')}${op('=')}2`)}`, 0, 4, t('لم تُذكر في الجدول ولا في النص.', 'Not stated in the table or text.')]]
            .map(([k, d, g, m, n], i) => `<div class="row" style="gap:12px;align-items:flex-start;padding:12px 0;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}">
              <span class="asm-qdot" style="width:26px;height:26px;border-radius:13px;margin-top:2px;${k === 'ok' ? 'background:var(--correctContainer);color:var(--correct)' : k === 'part' ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:var(--incorrectContainer);color:var(--incorrect)'}">${k === 'ok' ? icoFill('check', 14) : k === 'part' ? icoFill('minus', 14) : icoFill('x', 14)}</span>
              <div class="grow"><div class="t-body" style="font-size:var(--s14_5);line-height:1.55">${d}</div>${n ? `<div class="t-label muted" style="margin-top:3px">${n}</div>` : ''}</div>
              <span class="num" style="direction:ltr;white-space:nowrap;${g < m ? 'color:var(--secondary)' : 'color:var(--correct)'}">${g}/${m}</span></div>`).join('')}
        </div>
        <div class="asm-sec"><span>${t('الجدول المطلوب', 'The expected table')}</span><span class="row t-label" style="gap:6px;color:var(--secondary);font-family:var(--font-text)"><span style="width:16px;height:12px;border-radius:4px;border:2px dashed var(--secondary)"></span>${t('ما فاتك', 'What you missed')}</span></div>
        ${varTable(true)}`,
        { top: topbar({ title: t('تفصيل الجزء', 'Part detail') }),
          bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('اكتب الجدول من جديد', 'Redo the table'), 'outline')}${btn(t('مسألة مشابهة', 'Similar problem'), 'primary grow')}</div>`) }),
    },
  });
})();
