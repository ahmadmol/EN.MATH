/* Player: SCR-PLY-03 faded example, 04 question (choice / math input / number line), 05 feedback, 06 hint ladder, 08 station summary */
(function () {
  const { t, AR, M, frame, btn, chip, progress, ring, companion, ico, icoFill, register } = K;
  const F = (a, b) => M.m(M.frac(a, b));

  /* top: close · segmented progress · hint */
  const pTop = (done, total = 5, extra = '') => `
    <div class="row" style="gap:12px;padding:6px 16px 6px">
      <span class="iconbtn">${ico('x', 24)}</span>
      <div class="grow row" style="gap:5px">${Array.from({ length: total }, (_, i) => `<span style="flex:1;height:10px;border-radius:5px;background:${i < done ? 'var(--primary)' : i === done ? 'color-mix(in srgb, var(--primary) 35%, var(--surfaceContainerHigh))' : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>
      ${extra || `<span class="iconbtn tonal" style="color:var(--hint)">${ico('bulb', 22)}</span>`}
    </div>`;
  const qHead = (kicker, text) => `<div class="t-label" style="color:var(--primary);font-weight:600;margin-top:6px">${kicker}</div><div class="t-title-l" style="margin-top:4px">${text}</div>`;
  const dock = (inner, style = '') => `<div style="padding:12px 20px 20px;border-top:1px solid var(--gridLine);background:var(--surface);${style}">${inner}</div>`;

  const options = (sel, mark = {}) => [['أ', 'A', '2', '3'], ['ب', 'B', '6', '9'], ['ج', 'C', '3', '2'], ['د', 'D', '4', '6']].map(([ka, ke, a, b], i) => {
    const cls = mark[i] || (sel === i ? 'sel' : '');
    const trail = mark[i] === 'right' ? `<span style="color:var(--correct)">${icoFill('check', 22)}</span>` : mark[i] === 'wrong' ? `<span style="color:var(--incorrect)">${icoFill('x', 22)}</span>` : mark[i] === 'form' ? `<span style="color:var(--hint)">${ico('info', 22)}</span>` : '';
    return `<div class="opt ${cls}" style="${mark[i] === 'form' ? 'box-shadow:inset 0 0 0 2.5px var(--hint);background:var(--hintContainer)' : ''}"><span class="key">${t(ka, ke)}</span><div class="grow" style="font-size:var(--s22)">${F(a, b)}</div>${trail}</div>`;
  }).join('<div style="height:10px"></div>');

  const mcqBody = (sel, mark) => `
    ${qHead(t('اختر الإجابة', 'Choose the answer'), `${t('ما الشكل المختزل للكسر', 'What is the reduced form of')} ${F('12', '18')}${t('؟', '?')}`)}
    <div style="margin-top:22px">${options(sel, mark)}</div>`;

  /* feedback sheet (PLY-05) docked at the bottom */
  const fbSheet = (kind, title, body, actions) => {
    const color = { ok: 'var(--correct)', bad: 'var(--incorrect)', form: 'var(--hint)' }[kind];
    const bg = { ok: 'var(--correctContainer)', bad: 'var(--incorrectContainer)', form: 'var(--hintContainer)' }[kind];
    const icon = { ok: icoFill('check', 22), bad: icoFill('x', 22), form: ico('info', 22) }[kind];
    return `<div style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:${bg};border-radius:24px 24px 0 0;padding:20px 20px 22px;box-shadow:0 -8px 24px rgba(0,0,0,.08)">
      <div class="row" style="gap:10px;color:${color}"><span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;background:${color};color:var(--surface)">${icon}</span><span class="t-title-l" style="font-size:var(--s20);font-weight:700">${title}</span></div>
      <div class="t-body-l" style="margin-top:10px;color:var(--onSurface)">${body}</div>
      <div class="row fs-col" style="gap:10px;margin-top:16px">${actions}</div></div>`;
  };

  register('SCR-PLY-04', {
    stage: 'g9', group: 'player', title: 'Question · interaction types', variants: ['en', 'fs2'],
    states: {
      'choice-empty': () => frame(mcqBody(-1), { top: pTop(2), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block', '', 'disabled').replace('class="btn', 'style="opacity:.45" class="btn')) }),
      'choice-selected': () => frame(mcqBody(0), { top: pTop(2), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block')) }),
      'math-input': () => frame(`
        ${qHead(t('اكتب الإجابة', 'Type the answer'), `${t('اختصر', 'Reduce')} ${F('24', '36')} ${t('إلى أبسط صورة.', 'to lowest terms.')}`)}
        <div style="display:flex;justify-content:center;margin-top:28px">
          <div style="display:inline-flex;flex-direction:column;align-items:center;gap:8px;direction:ltr">
            <span style="min-width:76px;height:60px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 2px var(--outline);font:400 var(--s30) var(--font-math);color:var(--mathInk)">2</span>
            <span style="width:96px;height:3px;border-radius:2px;background:var(--mathInk)"></span>
            <span style="min-width:76px;height:60px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 2.5px var(--primary);background:var(--primaryContainer)"><span style="width:2px;height:32px;background:var(--primary)"></span></span>
          </div>
        </div>
        <div class="t-label muted" style="text-align:center;margin-top:14px">${t('اكتب البسط ثم المقام. الكسر يُحفظ كما تكتبه.', 'Numerator, then denominator. Saved exactly as typed.')}</div>`,
        { top: pTop(3), flush: false, bottom: `<div class="keypad" style="direction:ltr">
          ${['7', '8', '9'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">${M.m(M.frac('▫', '▫'))}</span><span class="k fn">${ico('backspace', 22)}</span>
          ${['4', '5', '6'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">−</span><span class="k fn">${ico('chevL', 20)}</span>
          ${['1', '2', '3'].map((k) => `<span class="k">${k}</span>`).join('')}<span class="k fn">√</span><span class="k fn">${ico('chevR', 20)}</span>
          <span class="k wide">0</span><span class="k">.</span><span class="k eq wide" style="font:600 var(--s16) var(--font-text)">${t('تحقّق', 'Check')}</span>
        </div>` }),
      'number-line': () => {
        const W = 330, x0 = 16, x1 = W - 16, pos = (v) => x0 + (x1 - x0) * v;
        const ticks = Array.from({ length: 7 }, (_, i) => `<line x1="${pos(i / 6)}" y1="${i % 6 ? 48 : 42}" x2="${pos(i / 6)}" y2="${i % 6 ? 64 : 70}" stroke="var(--onSurfaceVariant)" stroke-width="2"/>`).join('');
        return frame(`
          ${qHead(t('اسحب النقطة', 'Drag the point'), `${t('ضع', 'Place')} ${F('2', '3')} ${t('على مستقيم الأعداد.', 'on the number line.')}`)}
          <div class="card raised" style="margin-top:26px;padding:22px 12px 14px;direction:ltr">
            <svg width="${W}" height="120" style="display:block;margin:0 auto">
              <line x1="${x0}" y1="56" x2="${x1}" y2="56" stroke="var(--onSurface)" stroke-width="2.5" stroke-linecap="round"/>${ticks}
              <text x="${pos(0)}" y="96" text-anchor="middle" font-family="STIX Text" font-size="20" fill="var(--mathInk)">0</text>
              <text x="${pos(1)}" y="96" text-anchor="middle" font-family="STIX Text" font-size="20" fill="var(--mathInk)">1</text>
              <line x1="${pos(4 / 6)}" y1="24" x2="${pos(4 / 6)}" y2="56" stroke="var(--primary)" stroke-width="2" stroke-dasharray="3 4"/>
              <circle cx="${pos(4 / 6)}" cy="56" r="15" fill="var(--primary)" stroke="var(--surface)" stroke-width="4"/>
              <rect x="${pos(4 / 6) - 30}" y="0" width="60" height="24" rx="12" fill="var(--primaryContainer)"/><text x="${pos(4 / 6)}" y="17" text-anchor="middle" font-family="Inter" font-weight="600" font-size="13" fill="var(--onPrimaryContainer)">4 / 6</text>
            </svg>
            <svg width="${W}" height="54" style="display:block;margin:6px auto 0">${[0, 1, 2].map((i) => `<rect x="${pos(i / 3) + 2}" y="6" width="${(x1 - x0) / 3 - 4}" height="34" rx="8" fill="${i < 2 ? 'color-mix(in srgb, var(--primary) 26%, transparent)' : 'transparent'}" stroke="var(--primary)" stroke-width="2"/>`).join('')}</svg>
            <div class="t-label muted" style="text-align:center;margin-top:2px">${t('النموذج: الوحدة مقسومة أجزاءً متساوية', 'Model: one whole in equal parts')} · <span style="color:var(--primary);font-weight:600">${t('إخفاء', 'Hide')}</span></div>
            <div class="row between t-label muted" style="margin-top:12px;padding:0 8px"><span>${t('الخطوة', 'Step')} ${M.m(M.frac('1', '6'))}</span><span>${t('يمكنك استخدام الأسهم أيضًا', 'Arrow keys work too')}</span></div>
          </div>`,
          { top: pTop(4), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block')) });
      },
      invalid: () => frame(`
        ${qHead(t('اكتب الإجابة', 'Type the answer'), `${t('اختصر', 'Reduce')} ${F('24', '36')} ${t('إلى أبسط صورة.', 'to lowest terms.')}`)}
        <div style="display:flex;justify-content:center;margin-top:28px;direction:ltr">
          <div style="display:inline-flex;flex-direction:column;align-items:center;gap:8px">
            <span style="min-width:76px;height:60px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 2px var(--outline);font:400 var(--s30) var(--font-math);color:var(--mathInk)">2</span>
            <span style="width:96px;height:3px;border-radius:2px;background:var(--mathInk)"></span>
            <span style="min-width:76px;height:60px;border-radius:12px;display:grid;place-items:center;box-shadow:inset 0 0 0 2.5px var(--incorrect);font:400 var(--s30) var(--font-math);color:var(--mathInk)">0</span>
          </div>
        </div>
        <div class="row" style="gap:8px;justify-content:center;margin-top:14px;color:var(--incorrect)">${ico('info', 18)}<span class="t-label-l">${t('المقام لا يكون صفرًا. لم تُحسب محاولة.', 'A denominator cannot be zero. No attempt was used.')}</span></div>`,
        { top: pTop(3), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block')) }),
    },
  });

  register('SCR-PLY-05', {
    stage: 'g9', group: 'player', title: 'Feedback sheet', variants: ['en', 'fs2', 'plex', 'plex-fs2', 'plex-dark'],
    states: {
      correct: () => frame(mcqBody(0, { 0: 'right', 1: 'dim', 2: 'dim', 3: 'dim' }), {
        top: pTop(3), overlay: fbSheet('ok', t('صحيح، أحسنت!', 'Correct, well done!'),
          `${t('قسمنا البسط والمقام على', 'We divided both by')} <b class="num">6</b>${t('، أكبر قاسم مشترك:', ', the greatest common divisor:')} ${M.m(`${M.frac('12', '18')}<span class="op">=</span>${M.frac('12÷6', '18÷6')}<span class="op">=</span>${M.frac('2', '3')}`)}`,
          `${btn(t('متابعة', 'Continue'), 'primary grow', '', '').replace('class="btn primary grow', 'style="background:var(--correct);color:var(--surface)" class="btn primary grow')}`) }),
      'not-required-form': () => frame(mcqBody(1, { 1: 'form', 0: 'dim', 2: 'dim', 3: 'dim' }), {
        top: pTop(2), overlay: fbSheet('form', t('القيمة صحيحة، والشكل غير مختزل', 'Right value, not reduced yet'),
          `${F('6', '9')} ${t('يساوي', 'equals')} ${F('12', '18')} ${t('فعلًا. لكن', 'indeed. But')} <b class="num">6</b> ${t('و', 'and')} <b class="num">9</b> ${t('ما زالا يقبلان القسمة على', 'still share the factor')} <b class="num">3</b>.`,
          `${btn(t('أكمل الاختصار', 'Finish reducing'), 'primary grow').replace('class="btn primary grow', 'style="background:var(--hint);color:var(--surface)" class="btn primary grow')}`) }),
      wrong: () => frame(mcqBody(2, { 2: 'wrong', 0: 'dim', 1: 'dim', 3: 'dim' }), {
        top: pTop(2), overlay: fbSheet('bad', t('ليس بعد، الكسر انقلب', 'Not yet, the fraction flipped'),
          `${t('البسط', 'The numerator')} <b class="num">12</b> ${t('أصغر من المقام', 'is smaller than')} <b class="num">18</b>${t('، فالناتج أصغر من 1. أمّا', ', so the result is below 1. But')} ${F('3', '2')} ${t('فأكبر من 1.', 'is greater than 1.')}`,
          `${btn(t('حاول مجددًا', 'Try again'), 'primary grow').replace('class="btn primary grow', 'style="background:var(--incorrect);color:var(--surface)" class="btn primary grow')}${btn(t('أرني الحل', 'Show me'), 'outline')}`) }),
    },
  });

  /* hint ladder (PLY-06): companion speaks, rungs show where you are; hints never cost gems */
  const rungs = (n) => `<div class="row" style="gap:6px">${[1, 2, 3].map((i) => `<span style="width:${i <= n ? 26 : 10}px;height:8px;border-radius:4px;background:${i <= n ? 'var(--hint)' : 'var(--outline)'}"></span>`).join('')}</div>`;
  const hintSheet = (n, body, cta) => `<div class="scrim" style="background:rgba(8,14,18,.28)"></div>
    <div class="sheet" style="padding-top:12px">
      <div class="row" style="gap:12px;align-items:flex-end">
        <div class="fs-hide" style="width:84px;flex:none">${companion('lama', 'thinking', 118)}</div>
        <div class="grow">
          <div class="row between"><span class="t-label-l" style="color:var(--hint)">${t('تلميح', 'Hint')} ${n} ${t('من', 'of')} 3</span>${rungs(n)}</div>
          <div class="bubble" style="margin-top:8px;background:var(--hintContainer);box-shadow:none">${body}</div>
        </div>
      </div>
      <div class="t-label muted row" style="gap:6px;margin-top:14px">${ico('info', 16)}<span>${t('التلميحات لا تُنقص جواهرك؛ تُسجَّل فقط على أنها «حلّ بمساعدة».', 'Hints never cost gems; the answer is logged as “with help”.')}</span></div>
      <div class="row fs-col" style="gap:10px;margin-top:14px">${btn(t('عُد للسؤال', 'Back to question'), 'primary grow')}${cta ? btn(cta, 'outline') : ''}</div>
    </div>`;
  register('SCR-PLY-06', {
    stage: 'g9', group: 'player', title: 'Hint ladder', variants: ['en', 'fs2'],
    states: {
      'hint-1': () => frame(mcqBody(-1), { top: pTop(2), overlay: hintSheet(1, t('ما أكبر عدد يقسم 12 و18 معًا دون باقٍ؟', 'What is the largest number that divides both 12 and 18?'), t('تلميح آخر', 'Another hint')) }),
      'hint-3': () => frame(mcqBody(-1), { top: pTop(2), overlay: hintSheet(3, `${t('أكبر قاسم مشترك هو', 'The GCD is')} <b class="num">6</b>${t('. أكمل:', '. Finish it:')}<div style="margin-top:8px;text-align:center">${M.m(`${M.frac('12÷6', '18÷6')}<span class="op">=</span>${M.frac('<span style="display:inline-block;width:26px;height:1.05em;border-radius:6px;box-shadow:inset 0 0 0 2px var(--hint)"></span>', '<span style="display:inline-block;width:26px;height:1.05em;border-radius:6px;box-shadow:inset 0 0 0 2px var(--hint)"></span>')}`, 'display').replace('math display', 'math')}</div>`, '') }),
    },
  });

  /* faded worked example (PLY-03): first steps shown, the learner completes the last one */
  register('SCR-PLY-03', {
    stage: 'g9', group: 'player', title: 'Faded worked example', variants: ['en'],
    states: {
      default: () => {
        const step = (n, label, math, state) => `<div class="row" style="gap:12px;align-items:flex-start;padding:12px 0;${n > 1 ? 'border-top:1px dashed var(--gridLine)' : ''}">
          <span style="width:30px;height:30px;border-radius:15px;display:grid;place-items:center;flex:none;font:600 14px Inter;${state === 'you' ? 'background:var(--secondary);color:#fff' : 'background:var(--primaryContainer);color:var(--onPrimaryContainer)'}">${n}</span>
          <div class="grow"><div class="row between"><span class="t-label muted">${label}</span>${state === 'why' ? `<span class="chip" style="height:28px;color:var(--primary)">${ico('help', 16)}${t('لماذا؟', 'Why?')}</span>` : ''}</div><div style="margin-top:6px;font-size:var(--s19)">${math}</div></div></div>`;
        return frame(`
          ${qHead(t('مثال محلول · أكمل الخطوة الأخيرة', 'Worked example · finish the last step'), `${t('اختصر', 'Reduce')} ${F('30', '45')}`)}
          <div class="card raised" style="margin-top:18px;padding:6px 16px">
            ${step(1, t('نحلّل إلى عوامل أولية', 'Factor into primes'), `<span style="display:flex;flex-wrap:wrap;gap:4px 22px;direction:ltr;justify-content:flex-end">${M.m(`30<span class="op">=</span>2<span class="op">×</span>3<span class="op">×</span>5`)}${M.m(`45<span class="op">=</span>3<span class="op">×</span>3<span class="op">×</span>5`)}</span>`, 'why')}
            ${step(2, t('العوامل المشتركة', 'Shared factors'), M.m(`3<span class="op">×</span>5<span class="op">=</span>15`), '')}
            ${step(3, t('دورك: اقسم على 15', 'Your turn: divide by 15'), M.m(`${M.frac('30', '45')}<span class="op">=</span>${M.frac('<span style="display:inline-grid;place-items:center;min-width:38px;height:1.3em;margin-bottom:3px;border-radius:7px;box-shadow:inset 0 0 0 2px var(--outline)">2</span>', '<span style="display:inline-grid;place-items:center;min-width:38px;height:1.3em;margin-top:3px;border-radius:7px;box-shadow:inset 0 0 0 2.5px var(--primary);background:var(--primaryContainer)"><span style="width:2px;height:.9em;background:var(--primary)"></span></span>')}`), 'you')}
          </div>
          <div class="row" style="gap:8px;margin-top:14px">${chip(t('المثال التالي يُخفي خطوتين', 'Next example hides two steps'), '', 'layers')}</div>`,
          { top: pTop(1, 5, `<span class="iconbtn tonal">${ico('sound', 22)}</span>`), bottom: dock(btn(t('تحقّق', 'Check'), 'primary block')) });
      },
    },
  });

  /* station summary (PLY-08) */
  register('SCR-PLY-08', {
    stage: 'g9', group: 'player', title: 'Station summary', variants: ['en', 'fs2', 'plex', 'plex-fs2', 'plex-dark'],
    states: {
      default: () => frame(`
        <div style="text-align:center;position:relative">
          <div class="fs-hide" style="display:flex;justify-content:center;margin-top:4px">${companion('lama', 'celebration', 170)}</div>
          <div class="t-headline" style="margin-top:6px">${t('أنهيت المحطة!', 'Station complete!')}</div>
          <div class="t-body muted">${t('الكسور المختزلة · الوحدة 1', 'Reduced fractions · Unit 1')}</div>
        </div>
        <div class="card raised" style="margin-top:18px;display:flex;align-items:center;gap:16px">
          ${ring(65, 76, 8, 'var(--primary)', `<span class="num" style="font-weight:700;font-size:var(--s15)">65%</span>`)}
          <div class="grow"><div class="t-label muted">${t('إتقان المهارة', 'Skill mastery')}</div>
            <div class="t-title">${t('ارتفع من <span class="ltr">40%</span> إلى <span class="ltr">65%</span>', 'Up from 40% to 65%')}</div>
            <div class="t-label muted" style="margin-top:2px">${t('سؤالان آخران في المراجعة يثبّتانها.', 'Two more review items will lock it in.')}</div></div>
        </div>
        <div class="row" style="gap:10px;margin-top:12px;align-items:stretch">
          ${[[t('الدقة', 'Accuracy'), '4/5', 'target', 'var(--correct)'], [t('من أول محاولة', 'First try'), '3', 'bolt', 'var(--xp)'], [t('الوقت', 'Time'), '6:12', 'clock', 'var(--primary)']].map(([l, v, i, c]) => `<div class="card grow" style="padding:12px;text-align:center"><div style="color:${c};display:flex;justify-content:center">${ico(i, 22)}</div><div class="num" style="font-weight:700;font-size:var(--s20);margin-top:4px">${v}</div><div class="t-label muted">${l}</div></div>`).join('')}
        </div>
        <div class="row between fs-col" style="margin-top:12px;padding:12px 16px;gap:10px;border-radius:16px;background:var(--surfaceContainer)">
          <span class="row" style="gap:8px;color:var(--gem)">${icoFill('gem', 20)}<b class="num">+10</b><span class="t-label muted" style="color:var(--onSurfaceVariant)">${t('جواهر الدرس', 'lesson gems')}</span></span>
          <span class="row" style="gap:8px;color:var(--streak)">${icoFill('flame', 20)}<b class="num">5</b><span class="t-label muted" style="color:var(--onSurfaceVariant)">${t('أيام متتالية', 'day streak')}</span></span>
        </div>`,
        { top: `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`,
          bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('راجع إجابتين', 'Review two answers'), 'outline')}${btn(t('المحطة التالية', 'Next station'), 'primary grow')}</div>`) }),
    },
  });
})();
