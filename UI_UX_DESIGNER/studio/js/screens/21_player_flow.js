/* Player flow: SCR-PLY-01 context + try first, 02 interactive concept card, 07 repair round, 09 leave confirmation, 10 resume session */
(function () {
  const { t, AR, M, frame, btn, chip, progress, ring, companion, ico, icoFill, register } = K;
  const F = (a, b) => M.m(M.frac(a, b));
  const v = M.v;
  const bac = (html) => { document.body.classList.remove('stage-g9'); document.body.classList.add('stage-bac'); return html; };

  document.head.insertAdjacentHTML('beforeend', `<style id="pf-css">
    .pf-ltr { direction:ltr; unicode-bidi:isolate; }
    .pf-wrap .btn svg { flex:none; }
    body.fs-large .pf-wrap .btn { white-space:normal; text-align:center; padding-top:10px; padding-bottom:10px; flex-shrink:1; }
    .pf-tag { display:inline-flex; align-items:center; gap:6px; height:30px; padding:0 12px; border-radius:15px; font-size:var(--s13); font-weight:600; }
    .pf-tag svg { width:16px; height:16px; }
    .pf-box { border-radius:18px; padding:14px 16px; background:var(--surfaceContainer); }
    .pf-cell { fill:var(--surface); stroke:var(--outline); stroke-width:1.5; }
    .pf-cell.on { fill:color-mix(in srgb, var(--primary) 70%, var(--surface)); stroke:var(--primary); }
    .pf-gchip { min-width:56px; height:48px; border-radius:14px; display:inline-grid; place-items:center; font:600 var(--s17) Inter; background:var(--surface); box-shadow:inset 0 0 0 1.5px var(--outline); }
    .pf-gchip.on { background:var(--primary); color:var(--onPrimary); box-shadow:none; }
    .pf-gchip.off { color:var(--onSurfaceVariant); opacity:.55; text-decoration:line-through; }
    .pf-mis { display:flex; gap:12px; align-items:flex-start; padding:14px 16px; border-radius:18px; background:var(--surface); box-shadow:var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
    .pf-mis + .pf-mis { margin-top:10px; }
    .pf-mis .ix { width:36px; height:36px; border-radius:18px; display:grid; place-items:center; flex:none; }
    .pf-radio { display:flex; gap:12px; align-items:flex-start; padding:14px 16px; border-radius:18px; background:var(--surface); box-shadow:inset 0 0 0 1.5px var(--outline); }
    .pf-radio.on { box-shadow:inset 0 0 0 2.5px var(--primary); background:var(--primaryContainer); color:var(--onPrimaryContainer); }
    .pf-radio .r { width:22px; height:22px; border-radius:11px; flex:none; margin-top:2px; box-shadow:inset 0 0 0 2px var(--outline); }
    .pf-radio.on .r { box-shadow:inset 0 0 0 2px var(--primary), inset 0 0 0 6px var(--primaryContainer); background:var(--primary); }
    .pf-tbl { width:100%; border-collapse:separate; border-spacing:0; direction:ltr; font-family:var(--font-math); color:var(--mathInk); font-size:var(--s16); }
    .pf-tbl td { text-align:center; padding:6px 4px; border-top:1px solid var(--outlineVariant); }
    .pf-tbl tr:first-child td { border-top:0; }
    .pf-tbl td:first-child { font-family:var(--font-text); color:var(--onSurfaceVariant); font-size:var(--s13); text-align:start; }
  </style>`);

  /* ---------- shared player chrome (pattern from 20_player.js) ---------- */
  const pTop = (done, total = 5, extra = '', color = 'var(--primary)') => `
    <div class="row" style="gap:12px;padding:6px 16px 6px">
      <span class="iconbtn">${ico('x', 24)}</span>
      <div class="grow row" style="gap:5px">${Array.from({ length: total }, (_, i) => `<span style="flex:1;height:10px;border-radius:5px;background:${i < done ? color : i === done ? `color-mix(in srgb, ${color} 35%, var(--surfaceContainerHigh))` : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>
      ${extra || `<span class="iconbtn tonal" style="color:var(--hint)">${ico('bulb', 22)}</span>`}
    </div>`;
  const dock = (inner, style = '') => `<div class="pf-wrap" style="padding:12px 20px 16px;border-top:1px solid var(--outlineVariant);background:var(--surface);${style}">${inner}</div>`;
  const qHead = (kicker, text, kc = 'var(--primary)') => `<div class="t-label" style="color:${kc};font-weight:600;margin-top:6px">${kicker}</div><div class="t-title-l" style="margin-top:4px">${text}</div>`;
  const fbSheet = (kind, title, body, actions) => {
    const color = { ok: 'var(--correct)', bad: 'var(--incorrect)', form: 'var(--hint)' }[kind];
    const bg = { ok: 'var(--correctContainer)', bad: 'var(--incorrectContainer)', form: 'var(--hintContainer)' }[kind];
    const icon = { ok: icoFill('check', 22), bad: icoFill('x', 22), form: ico('sparkle', 22) }[kind];
    return `<div class="pf-wrap" style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:${bg};border-radius:24px 24px 0 0;padding:20px 20px 22px;box-shadow:0 -8px 24px rgba(0,0,0,.08)">
      <div class="row" style="gap:10px;color:${color}"><span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;background:${color};color:var(--surface);flex:none">${icon}</span><span class="t-title-l" style="font-size:var(--s20);font-weight:700">${title}</span></div>
      <div class="t-body-l" style="margin-top:10px;color:var(--onSurface)">${body}</div>
      <div class="row fs-col" style="gap:10px;margin-top:16px">${actions}</div></div>`;
  };
  const filled = (b, color) => b.replace('class="btn primary', `style="background:${color};color:var(--surface)" class="btn primary`);

  /* dot model: 18 learners, 12 shaded */
  const dots = (on = 12, total = 18, cols = 6, size = 30) => `<svg width="${cols * (size + 8)}" height="${Math.ceil(total / cols) * (size + 8)}" style="display:block;margin:0 auto">${Array.from({ length: total }, (_, i) => {
    const c = AR ? cols - 1 - (i % cols) : i % cols, r = Math.floor(i / cols);
    return `<circle cx="${c * (size + 8) + size / 2 + 4}" cy="${r * (size + 8) + size / 2 + 4}" r="${size / 2}" fill="${i < on ? 'var(--primary)' : 'var(--surface)'}" stroke="${i < on ? 'var(--primary)' : 'var(--outline)'}" stroke-width="2"/>`;
  }).join('')}</svg>`;

  /* ---------- SCR-PLY-01 context + try first ---------- */
  const fracInput = (num, den, focus) => `<div style="display:inline-flex;flex-direction:column;align-items:center;gap:8px;direction:ltr">
    <span style="min-width:72px;height:58px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 2px var(--outline);font:400 var(--s30) var(--font-math);color:var(--mathInk)">${num}</span>
    <span style="width:92px;height:3px;border-radius:2px;background:var(--mathInk)"></span>
    <span style="min-width:72px;height:58px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 ${focus ? '2.5px var(--primary)' : '2px var(--outline)'};${focus ? 'background:var(--primaryContainer)' : ''};font:400 var(--s30) var(--font-math);color:var(--mathInk)"><span style="display:inline-flex;align-items:center;gap:3px">${den}${focus ? '<span style="width:2px;height:30px;background:var(--primary)"></span>' : ''}</span></span></div>`;
  const tryBody = () => `
    <span class="pf-tag" style="background:var(--hintContainer);color:var(--hint);margin-top:6px">${ico('sparkle', 16)}${t('جرّب قبل الشرح', 'Try before the explanation')}</span>
    <div class="t-title-l" style="margin-top:10px">${t('اكتب كسرًا يساوي', 'Write a fraction equal to')} ${F('12', '18')} ${t('بأعداد أصغر.', 'with smaller numbers.')}</div>
    <div class="t-label muted" style="margin-top:4px">${t('لم نشرح بعد. خمّن بذكاء؛ هذه المحاولة لا تُحسب عليك.', 'We haven’t explained yet. Make a smart guess; this attempt never counts against you.')}</div>
    <div class="row fs-col" style="gap:18px;margin-top:22px;justify-content:center;align-items:center">
      <div class="fs-hide" style="padding:10px;border-radius:16px;background:var(--surfaceContainer)">${dots(12, 18, 6, 16)}</div>
      <span class="fs-hide" style="width:8px"></span>
      ${fracInput('6', '9', true)}
    </div>`;
  const keypad = () => `<div class="keypad" style="direction:ltr">
    ${['7', '8', '9'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">${ico('chevL', 20)}</span><span class="k fn">${ico('backspace', 22)}</span>
    ${['4', '5', '6'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">${ico('chevR', 20)}</span><span class="k fn">−</span>
    ${['1', '2', '3'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">${M.m(M.frac('▫', '▫'))}</span><span class="k">.</span>
    <span class="k wide">0</span><span class="k" style="font:600 var(--s14) var(--font-text);color:var(--primary);background:var(--surfaceContainer);white-space:normal;line-height:1.1;text-align:center;padding:0 4px">${t('لا أعرف', 'Not sure')}</span><span class="k eq wide" style="font:600 var(--s16) var(--font-text)">${t('تحقّق', 'Check')}</span></div>`;
  register('SCR-PLY-01', {
    stage: 'g9', group: 'player', title: 'Context card + try first', variants: ['en', 'fs2'],
    states: {
      context: () => frame(`
        <div class="t-label" style="color:var(--primary);font-weight:600;margin-top:4px">${t('كسور مختزلة · الدرس 3 من 4', 'Reduced fractions · lesson 3 of 4')}</div>
        <div class="t-headline" style="margin-top:2px">${t('18 طالبًا، اختار 12 منهم الرياضيات', '18 students, 12 picked maths')}</div>
        <div class="card hero" style="margin-top:14px;padding:16px 12px;background:var(--surfaceContainer)">
          ${dots()}
          <div class="row between fs-wrap" style="margin-top:12px;padding:0 8px;gap:8px"><span class="t-label muted">${t('الحصة', 'The share')}</span><span style="font-size:var(--s20)">${F('12', '18')}</span></div>
        </div>
        <div class="row" style="gap:10px;margin-top:14px;align-items:flex-end">
          <div class="fs-hide" style="width:74px;flex:none">${companion('lama', 'thinking', 108)}</div>
          <div class="bubble grow">${t('هل نستطيع التعبير عن الحصة نفسها بأعداد أصغر؟ جرّب أنت أولًا، ثم أريك الفكرة.', 'Can we say the same share with smaller numbers? You try first, then I’ll show you.')}</div>
        </div>
        <div class="row fs-wrap" style="gap:8px;margin-top:16px">${[['sparkle', t('جرّب', 'Try')], ['puzzle', t('استكشف', 'Explore')], ['target', t('5 أسئلة', '5 questions')]].map(([i, l], n) => `<span class="chip" style="${n === 0 ? 'background:var(--hintContainer);color:var(--hint)' : ''}">${ico(i, 16)}${l}</span>`).join(`<span style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 16)}</span>`)}</div>`,
        { top: pTop(0, 7, `<span class="iconbtn tonal">${ico('sound', 22)}</span>`), bottom: dock(`<div class="row fs-col" style="gap:12px">${btn(t('جرّب أولًا', 'Try first'), 'primary grow', 'sparkle')}<span class="t-label muted" style="white-space:nowrap">${t('6 دقائق · <span class="pf-ltr">+10</span>', '6 min · <span class="pf-ltr">+10</span>')} <span style="color:var(--gem)">${icoFill('gem', 14)}</span></span></div>`) }),
      'try-first': () => frame(tryBody(), { top: pTop(1, 7, `<span class="iconbtn tonal">${ico('book', 22)}</span>`, 'var(--hint)'), bottom: keypad() }),
      'try-feedback': () => frame(tryBody(), {
        top: pTop(1, 7, `<span class="iconbtn tonal">${ico('book', 22)}</span>`, 'var(--hint)'),
        overlay: fbSheet('form', t('فكرة ذكية!', 'Smart move!'),
          `${F('6', '9')} ${t('يساوي', 'equals')} ${F('12', '18')} ${t('فعلًا؛ قسمت على', 'indeed; you divided by')} <b class="num">2</b>. ${t('لكن', 'But')} <b class="num">6</b> ${t('و', 'and')} <b class="num">9</b> ${t('ما زالا يقبلان القسمة على', 'still share')} <b class="num">3</b>. ${t('لنكتشف كيف نصل إلى أبسط صورة بخطوة واحدة.', 'Let’s find the simplest form in one step.')}`,
          filled(btn(t('أرني الفكرة', 'Show me the idea'), 'primary grow', 'puzzle'), 'var(--hint)')),
      }),
    },
  });

  /* ---------- SCR-PLY-02 interactive concept card (area / bar model) ---------- */
  const W = 313;
  const bar = (n, on, y, h, grouped = 1, faint = false) => {
    const cw = W / n, order = (i) => (AR ? n - 1 - i : i);
    let s = '';
    for (let i = 0; i < n; i++) s += `<rect class="pf-cell ${i < on ? 'on' : ''}" x="${order(i) * cw + 1}" y="${y}" width="${cw - 2}" height="${h}" rx="3" ${faint ? 'opacity=".45"' : ''}/>`;
    if (grouped > 1) for (let g = 0; g < n / grouped; g++) {
      const x = AR ? W - (g + 1) * grouped * cw : g * grouped * cw;
      s += `<rect x="${x + 1}" y="${y - 3}" width="${grouped * cw - 2}" height="${h + 6}" rx="7" fill="none" stroke="var(--onSurface)" stroke-width="2.5"/>`;
    }
    return s;
  };
  const conceptCard = (g) => {
    const cut = AR ? W - W * 2 / 3 : W * 2 / 3;
    return `<div class="card raised" style="margin-top:16px;padding:18px 20px 14px">
      <svg width="${W}" height="${g > 1 ? 132 : 66}" style="display:block;overflow:visible">
        ${bar(18, 12, 6, 48, 1, g > 1)}
        ${g > 1 ? bar(3, 2, 76, 48, 1) + `<line x1="${cut}" y1="0" x2="${cut}" y2="130" stroke="var(--secondary)" stroke-width="2.5" stroke-dasharray="5 5"/>` : ''}
      </svg>
      <div class="row between fs-wrap" style="margin-top:12px;gap:8px">
        <span class="t-label muted">${g > 1 ? t('الطول المظلّل لم يتغيّر', 'Shaded length unchanged') : t('12 قطعة مظللة من 18', '12 of 18 pieces shaded')}</span>
        <span style="font-size:var(--s22)">${g > 1 ? M.m(`${M.frac('12', '18')}<span class="op">=</span><b style="color:var(--primary);font-weight:600">${M.frac('2', '3')}</b>`) : F('12', '18')}</span>
      </div>
    </div>`;
  };
  const groupPicker = (sel) => `<div class="t-label-l" style="margin-top:18px">${t('اجمع القطع في مجموعات من', 'Group the pieces in sets of')}</div>
    <div class="row fs-wrap" style="gap:10px;margin-top:10px">${[2, 3, 4, 6].map((n) => `<span class="pf-gchip ${n === sel ? 'on' : n === 4 ? 'off' : ''}">${n}</span>`).join('')}</div>
    <div class="t-label muted row" style="gap:6px;margin-top:8px">${ico('info', 16)}<span>${t('4 لا تصلح: لا تقسم 18 دون باقٍ.', '4 won’t work: it doesn’t divide 18.')}</span></div>`;
  /* limit explorer (Bac): f(x) = (2x+1)/(x−3) = 2 + 7/(x−3) */
  const limitGraph = () => {
    const w = 313, h = 170, X = (x) => 24 + (x / 40) * (w - 34), Y = (y) => h - 22 - (y / 5) * (h - 34);
    let d = '';
    for (let x = 5.4; x <= 40; x += 0.4) d += `${d ? 'L' : 'M'}${X(x).toFixed(1)} ${Y(2 + 7 / (x - 3)).toFixed(1)}`;
    const px = 20, py = 41 / 17;
    return `<svg width="${w}" height="${h}" style="display:block;direction:ltr">
      ${[1, 2, 3, 4].map((k) => `<line x1="24" x2="${w - 10}" y1="${Y(k)}" y2="${Y(k)}" stroke="var(--outlineVariant)" stroke-width="1"/>`).join('')}
      <line x1="24" y1="${Y(0)}" x2="${w - 6}" y2="${Y(0)}" stroke="var(--onSurfaceVariant)" stroke-width="1.5"/><line x1="24" y1="${Y(0)}" x2="24" y2="6" stroke="var(--onSurfaceVariant)" stroke-width="1.5"/>
      <line x1="24" y1="${Y(2)}" x2="${w - 10}" y2="${Y(2)}" stroke="var(--secondary)" stroke-width="2" stroke-dasharray="6 5"/>
      <text x="${X(34)}" y="${Y(2) + 22}" text-anchor="middle" font-family="STIX Text" font-style="italic" font-size="16" fill="var(--secondary)">y = 2</text>
      <path d="${d}" fill="none" stroke="var(--primary)" stroke-width="3" stroke-linecap="round"/>
      <line x1="${X(px)}" y1="${Y(0)}" x2="${X(px)}" y2="${Y(py)}" stroke="var(--primary)" stroke-width="1.5" stroke-dasharray="3 4"/>
      <circle cx="${X(px)}" cy="${Y(py)}" r="8" fill="var(--primary)" stroke="var(--surface)" stroke-width="3"/>
      ${[0, 10, 20, 30, 40].map((k) => `<text x="${X(k)}" y="${h - 4}" text-anchor="middle" font-family="Inter" font-size="12" fill="var(--onSurfaceVariant)">${k}</text>`).join('')}
      ${[2, 4].map((k) => `<text x="16" y="${Y(k) + 4}" text-anchor="end" font-family="Inter" font-size="12" fill="var(--onSurfaceVariant)">${k}</text>`).join('')}
    </svg>`;
  };
  register('SCR-PLY-02', {
    stage: 'g9', group: 'player', title: 'Interactive concept card', variants: ['en', 'en-dark'],
    states: {
      explore: () => frame(`${qHead(t('استكشف · حرّك وراقب', 'Explore · move and watch'), t('الحصة نفسها بقطع أكبر', 'The same share, bigger pieces'))}
        ${conceptCard(1)}${groupPicker(0)}`,
        { top: pTop(2, 7, `<span class="iconbtn tonal">${ico('sound', 22)}</span>`), bottom: dock(btn(t('اختر حجم مجموعة', 'Pick a group size'), 'primary block').replace('class="btn', 'style="opacity:.45" class="btn')) }),
      grouped: () => frame(`${qHead(t('استكشف · حرّك وراقب', 'Explore · move and watch'), t('الحصة نفسها بقطع أكبر', 'The same share, bigger pieces'))}
        ${conceptCard(6)}${groupPicker(6)}
        <div class="pf-box row" style="gap:12px;margin-top:14px;background:var(--primaryContainer);color:var(--onPrimaryContainer);align-items:flex-start">${ico('bulb', 22)}<span class="t-body grow">${t('6 أكبر عدد يقسم 12 و18 معًا، لذا صارت القطع أكبر ما يمكن. هذا هو القاسم المشترك الأكبر.', '6 is the largest number dividing both 12 and 18, so the pieces are as big as they can be: the GCD.')}</span></div>`,
        { top: pTop(2, 7, `<span class="iconbtn tonal">${ico('sound', 22)}</span>`), bottom: dock(btn(t('فهمت، تابع', 'Got it, continue'), 'primary block')) }),
      'bac-limit': () => bac(frame(`${qHead(t('استكشف · اسحب x أو استخدم الزرّين', 'Explore · drag x or use the buttons'), `${t('إلامَ تقترب', 'What does')} ${M.m(`${v('f')}(${v('x')})<span class="op">=</span>${M.frac(`2${v('x')}+1`, `${v('x')}−3`)}`)}${t('؟', ' approach?')}`)}
        <div class="card raised" style="margin-top:14px;padding:14px 10px 10px">${limitGraph()}
          <div class="row" style="gap:8px;margin:8px 4px 0;direction:ltr"><span class="iconbtn tonal" style="width:48px;height:48px;flex:none" aria-label="${t('أنقص x', 'Decrease x')}">${ico('minus', 20)}</span><div class="grow" style="position:relative;height:28px;display:flex;align-items:center"><div style="height:6px;border-radius:3px;background:var(--surfaceContainerHigh);width:100%"></div><div style="position:absolute;left:0;width:50%;height:6px;border-radius:3px;background:var(--primary)"></div><span style="position:absolute;left:calc(50% - 14px);width:28px;height:28px;border-radius:14px;background:var(--primary);box-shadow:0 0 0 6px color-mix(in srgb, var(--primary) 20%, transparent)"></span></div><span class="iconbtn tonal" style="width:48px;height:48px;flex:none" aria-label="${t('زد x', 'Increase x')}">${ico('plus', 20)}</span><span class="num t-label-l" style="white-space:nowrap">x = 20</span></div>
        </div>
        <div class="card" style="margin-top:12px;padding:8px 14px"><table class="pf-tbl"><tr><td>${t('x', 'x')}</td><td>10</td><td>100</td><td>1000</td></tr><tr><td>${M.m(`${v('f')}(${v('x')})`)}</td><td>3</td><td>≈ 2.072</td><td>≈ 2.007</td></tr></table></div>
        <div class="pf-box row" style="gap:12px;margin-top:12px;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('bulb', 22)}<span class="t-body grow">${t('كلما كبرت', 'As')} ${M.m(v('x'))} ${t('اقتربت القيم من', 'grows, values approach')} ${M.m('2')}: ${M.m(`${M.lim(`${v('x')}→+∞`)}${v('f')}(${v('x')})<span class="op">=</span>2`)}</span></div>`,
        { top: pTop(2, 6, `<span class="iconbtn tonal">${ico('sound', 22)}</span>`), bottom: dock(btn(t('فهمت، تابع', 'Got it, continue'), 'primary block')) })),
    },
  });

  /* ---------- SCR-PLY-07 repair round ---------- */
  const mis = (n, name, what, math, unfinished) => `<div class="pf-mis"><span class="ix" style="${unfinished ? 'background:var(--tertiaryContainer);color:var(--onTertiaryContainer)' : 'background:var(--incorrectContainer);color:var(--incorrect)'};font:700 var(--s15) Inter">${n}</span><div class="grow"><div class="t-label-l">${name}</div><div class="t-label muted" style="margin-top:3px;line-height:1.5">${what}</div></div><span style="font-size:var(--s18)">${math}</span></div>`;
  register('SCR-PLY-07', {
    stage: 'g9', group: 'player', title: 'Repair round', variants: ['en', 'fs2'],
    states: {
      intro: () => frame(`
        <div class="row" style="gap:12px;align-items:flex-end;margin-top:4px">
          <div class="grow"><span class="pf-tag" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('refresh', 16)}${t('جولة إصلاح', 'Repair round')}</span>
            <div class="t-headline" style="margin-top:10px">${t('لنراجع إجابتين الآن', 'Let’s revisit two answers')}</div>
            <div class="t-body muted" style="margin-top:4px">${t('سنعيدهما بصيغة جديدة وأرقام أخرى، لا بالأسئلة نفسها.', 'Reframed, with new numbers: not the same questions again.')}</div></div>
          <div class="fs-hide" style="width:96px;flex:none">${companion('lama', 'encouragement', 150)}</div>
        </div>
        <div style="margin-top:18px">
          ${mis(1, t('قلب الكسر', 'Flipped fraction'), t('اخترت 3/2، والصحيح أصغر من 1', 'You chose 3/2; the answer is below 1'), F('3', '2'))}
          ${mis(2, t('اختزال غير مكتمل', 'Stopped reducing early'), t('كتبت 6/9: قيمة صحيحة، وما زال يقبل القسمة على 3', 'You wrote 6/9: right value, still divides by 3'), F('6', '9'), true)}
        </div>
        <div class="row fs-wrap" style="gap:8px;margin-top:16px">${chip(t('سؤالان', '2 questions'), '', 'target')}${chip(t('دقيقتان', '2 min'), '', 'clock')}<span class="chip" style="color:var(--gem)">${icoFill('gem', 16)}<span class="pf-ltr">+5</span></span></div>`,
        { top: `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`,
          bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('ابدأ الإصلاح', 'Start repair'), 'primary grow', 'refresh')}${btn(t('لاحقًا', 'Later'), 'text')}</div><div class="t-label muted" style="text-align:center;margin-top:6px">${t('إن أجّلت، يبقيان في دفتر الأخطاء.', 'If you skip, they wait in your mistakes notebook.')}</div>`) }),
      question: () => frame(`
        <div class="row fs-wrap" style="gap:8px;margin-top:6px"><span class="pf-tag" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('refresh', 16)}${t('إصلاح 1 من 2', 'Repair 1 of 2')}</span><span class="t-label muted">${t('كان: قلب الكسر', 'Was: flipped fraction')}</span></div>
        <div class="t-title-l" style="margin-top:10px">${t('خزان سعته 20 لترًا، فيه 15 لترًا. ما الكسر المختزل للجزء الممتلئ؟', 'A 20-litre tank holds 15 litres. What reduced fraction of it is full?')}</div>
        <div class="pf-box" style="margin-top:14px">
          <div class="t-label-l">${t('قبل الحل: الجزء الممتلئ…', 'Before solving: the full part is…')}</div>
          <div class="segmented" style="height:48px;margin-top:10px;background:var(--surface)"><span class="on" style="gap:6px;display:flex;align-items:center;justify-content:center">${icoFill('check', 16)}${t('أصغر من 1', 'less than 1')}</span><span>${t('أكبر من 1', 'more than 1')}</span></div>
        </div>
        <div style="margin-top:14px">${[[t('أ', 'A'), '4', '3', ''], [t('ب', 'B'), '3', '4', 'sel'], [t('ج', 'C'), '15', '20', '']].map(([k, a, b, c]) => `<div class="opt ${c}"><span class="key">${k}</span><div class="grow" style="font-size:var(--s22)">${F(a, b)}</div></div>`).join('<div style="height:10px"></div>')}</div>`,
        { top: pTop(0, 2, `<span class="iconbtn tonal" style="color:var(--hint)">${ico('bulb', 22)}</span>`, 'var(--secondary)'), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block')) }),
      done: () => frame(`
        <div style="text-align:center">
          <div class="fs-hide" style="display:flex;justify-content:center;margin-top:4px">${companion('lama', 'success', 160)}</div>
          <div class="t-headline" style="margin-top:6px">${t('أتممت المراجعة!', 'All done!')}</div>
          <div class="t-body muted">${t('صرت تقدّر الناتج قبل أن تختار.', 'You now estimate before you choose.')}</div>
        </div>
        <div style="margin-top:18px">
          ${[[t('قلب الكسر', 'Flipped fraction'), F('3', '4')], [t('اختزال غير مكتمل', 'Stopped reducing early'), F('2', '3')]].map(([n, m]) => `<div class="pf-mis"><span class="ix" style="background:var(--correct);color:var(--surface)">${icoFill('check', 18)}</span><div class="grow"><div class="t-label-l">${n}</div><div class="t-label" style="color:var(--correct);margin-top:3px;font-weight:600">${t('أُصلح', 'Repaired')}</div></div><span style="font-size:var(--s18)">${m}</span></div>`).join('')}
        </div>
        <div class="pf-box row" style="gap:12px;margin-top:12px">${ico('clock', 22)}<span class="t-label grow" style="line-height:1.5">${t('سنعرض عليك سؤالًا مشابهًا بعد 3 أيام لنتأكد أن الفكرة ثبتت.', 'We’ll show a similar question in 3 days to make sure it stuck.')}</span></div>
        <div class="row between" style="margin-top:12px;padding:12px 16px;border-radius:16px;background:var(--surfaceContainer)"><span class="row" style="gap:8px;color:var(--gem)">${icoFill('gem', 20)}<b class="num"><span class="pf-ltr">+5</span></b><span class="t-label" style="color:var(--onSurfaceVariant)">${t('جواهر التدريب', 'practice gems')}</span></span></div>`,
        { top: `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`, bottom: dock(btn(t('أنهِ الدرس', 'Finish lesson'), 'primary block')) }),
    },
  });

  /* ---------- SCR-PLY-09 leave confirmation ---------- */
  const mcqBg = () => `${qHead(t('اختر الإجابة', 'Choose the answer'), `${t('ما الشكل المختزل للكسر', 'What is the reduced form of')} ${F('24', '36')}${t('؟', '?')}`)}
    <div style="margin-top:22px">${[[t('أ', 'A'), '2', '3'], [t('ب', 'B'), '4', '6'], [t('ج', 'C'), '3', '2']].map(([k, a, b]) => `<div class="opt"><span class="key">${k}</span><div class="grow" style="font-size:var(--s22)">${F(a, b)}</div></div>`).join('<div style="height:10px"></div>')}</div>`;
  const inputBg = () => `${qHead(t('اكتب الإجابة', 'Type the answer'), `${t('اختصر', 'Reduce')} ${F('24', '36')} ${t('إلى أبسط صورة.', 'to lowest terms.')}`)}<div style="display:flex;justify-content:center;margin-top:28px">${fracInput('2', '', true)}</div>`;
  const leaveSheet = (typed) => `<div class="scrim"></div><div class="sheet pf-wrap" style="padding-bottom:22px">
    <div class="t-title-l">${t('تريد المغادرة الآن؟', 'Leave for now?')}</div>
    <div class="t-body muted" style="margin-top:4px">${t('لا بأس. حفظنا تقدّمك، وستعود إلى السؤال 4 مباشرة.', 'That’s fine. Your progress is saved; you’ll come back to question 4.')}</div>
    <div class="pf-box" style="margin-top:14px">
      <div class="row between"><span class="t-label-l">${t('أجبت عن 3 من 5', '3 of 5 answered')}</span><span style="color:var(--correct)" class="row t-label">${icoFill('check', 16)}&nbsp;${t('محفوظ', 'Saved')}</span></div>
      <div class="row" style="gap:5px;margin-top:10px">${[1, 1, 1, 0, 0].map((d) => `<span style="flex:1;height:8px;border-radius:4px;background:${d ? 'var(--primary)' : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>
    </div>
    ${typed ? `<div class="row" style="gap:10px;margin-top:10px;padding:12px 14px;border-radius:16px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);align-items:flex-start">${ico('pencil', 20)}<span class="t-label grow" style="line-height:1.5">${t('إجابتك المكتوبة لم تُرسل بعد. ستجدها في مكانها عند عودتك، ولن تُحسب محاولة.', 'Your typed answer wasn’t submitted. It will be waiting in place, and no attempt is used.')}</span></div>` : ''}
    <div class="row t-label muted" style="gap:8px;margin-top:12px">${icoFill('gem', 16).replace('<svg', '<svg style="color:var(--gem);flex:none"')}<span>${t('جواهر الدرس (<span class="pf-ltr">+10</span>) تُمنح عند إنهائه، متى عدت.', 'Lesson gems (<span class="pf-ltr">+10</span>) arrive when you finish, whenever you return.')}</span></div>
    <div class="row fs-col" style="gap:10px;margin-top:18px">${btn(t('أكمل الدرس', 'Keep going'), 'primary grow')}${btn(t('احفظ وغادر', 'Save & leave'), 'outline')}</div></div>`;
  register('SCR-PLY-09', {
    stage: 'g9', group: 'player', title: 'Leave session confirmation', variants: ['en', 'fs2', 'en-dark'],
    states: {
      default: () => frame(mcqBg(), { top: pTop(3), overlay: leaveSheet(false) }),
      'typed-answer': () => frame(inputBg(), { top: pTop(3), overlay: leaveSheet(true) }),
    },
  });

  /* ---------- SCR-PLY-10 resume session ---------- */
  const resumeHead = (title, sub) => `<div class="row" style="gap:12px;align-items:flex-end;margin-top:4px">
    <div class="grow"><div class="t-label" style="color:var(--primary);font-weight:600">${t('كسور مختزلة · الدرس 3 من 4', 'Reduced fractions · lesson 3 of 4')}</div><div class="t-headline" style="margin-top:4px">${title}</div><div class="t-body muted" style="margin-top:4px">${sub}</div></div>
    <div class="fs-hide" style="width:92px;flex:none">${companion('lama', 'greeting', 140)}</div></div>`;
  const resumeProgress = (when) => `<div class="card raised" style="margin-top:16px">
    <div class="row between"><span class="t-label-l">${t('توقفت عند السؤال 4', 'You stopped at question 4')}</span><span class="t-label muted num">3/5</span></div>
    <div class="row" style="gap:5px;margin-top:10px">${[1, 1, 1, 0, 0].map((d, i) => `<span style="flex:1;height:10px;border-radius:5px;background:${d ? 'var(--primary)' : i === 3 ? 'color-mix(in srgb, var(--primary) 35%, var(--surfaceContainerHigh))' : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>
    <div class="t-label muted row" style="gap:6px;margin-top:10px">${ico('clock', 16)}${when}</div></div>`;
  const recap = () => `<div class="pf-box" style="margin-top:12px">
    <div class="t-label" style="color:var(--hint);font-weight:700">${t('تذكير في 10 ثوانٍ', '10-second recap')}</div>
    <div class="t-body" style="margin-top:4px">${t('نقسم البسط والمقام على القاسم المشترك الأكبر:', 'Divide top and bottom by the GCD:')}</div>
    <div style="text-align:center;margin-top:6px;font-size:var(--s19)">${M.m(`${M.frac('12', '18')}<span class="op">=</span>${M.frac('12÷6', '18÷6')}<span class="op">=</span>${M.frac('2', '3')}`)}</div></div>`;
  const closeTop = `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`;
  register('SCR-PLY-10', {
    stage: 'g9', group: 'player', title: 'Resume session', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`${resumeHead(t('أهلًا بعودتك!', 'Welcome back!'), t('نكمل من حيث توقفت.', 'Let’s pick up where you left off.'))}
        ${resumeProgress(t('أمس، 8:40 م · إجاباتك محفوظة', 'Yesterday, 8:40 pm · answers saved'))}${recap()}`,
        { top: closeTop, bottom: dock(`${btn(t('تابع من السؤال 4', 'Continue at question 4'), 'primary block', 'play')}<div style="text-align:center;margin-top:6px">${btn(t('ابدأ الدرس من أوله', 'Restart the lesson'), 'text')}</div>`) }),
      'long-gap': () => frame(`${resumeHead(t('مرّ 12 يومًا', 'It’s been 12 days'), t('نقترح إحماءً قصيرًا لتعود الفكرة إلى ذهنك.', 'A short warm-up will bring the idea back.'))}
        ${resumeProgress(t('قبل 12 يومًا · إجاباتك محفوظة', '12 days ago · answers saved'))}
        <div class="t-label-l" style="margin-top:18px">${t('كيف تريد أن تكمل؟', 'How do you want to continue?')}</div>
        <div class="pf-radio on" style="margin-top:10px"><span class="r"></span><div class="grow"><div class="row fs-wrap" style="gap:8px"><span class="t-label-l">${t('إحماء بسؤالين، ثم المتابعة', 'Two warm-up questions, then continue')}</span><span class="pf-tag" style="height:26px;background:var(--primary);color:var(--onPrimary);font-size:var(--s12)">${t('مقترح', 'Suggested')}</span></div><div class="t-label" style="margin-top:4px;opacity:.85">${t('دقيقة واحدة تقريبًا', 'About one minute')}</div></div></div>
        <div class="pf-radio" style="margin-top:10px"><span class="r"></span><div class="grow"><div class="t-label-l">${t('تابع مباشرة من السؤال 4', 'Go straight to question 4')}</div></div></div>`,
        { top: closeTop, bottom: dock(btn(t('ابدأ', 'Start'), 'primary block', 'play')) }),
      updated: () => frame(`${resumeHead(t('أهلًا بعودتك!', 'Welcome back!'), t('تغيّر شيء صغير منذ زيارتك الأخيرة.', 'Something small changed since your last visit.'))}
        <div class="pf-box" style="margin-top:16px;background:var(--hintContainer)">
          <div class="row" style="gap:10px;color:var(--hint)">${ico('shield', 22)}<span class="t-label-l">${t('حدّثنا هذا الدرس بعد مراجعة مدرّس', 'This lesson was updated after teacher review')}</span></div>
          <div class="t-body" style="margin-top:6px;color:var(--onSurface)">${t('أعدنا صياغة السؤال 4 ليكون أوضح، وأضفنا مثالًا محلولًا قبله.', 'Question 4 is reworded for clarity, with a worked example before it.')}</div>
        </div>
        ${resumeProgress(t('إجاباتك الثلاث محفوظة كما هي', 'Your 3 answers are kept as they were'))}`,
        { top: closeTop, bottom: dock(`${btn(t('تابع مع المثال الجديد', 'Continue with the new example'), 'primary block', 'play')}<div style="text-align:center;margin-top:6px">${btn(t('ما الذي تغيّر؟', 'What changed?'), 'text')}</div>`) }),
    },
  });
})();
