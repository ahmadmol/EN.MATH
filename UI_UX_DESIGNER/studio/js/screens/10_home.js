/* Home: SCR-HOME-01 (Grade 9 path), SCR-HOME-02 (Baccalaureate home), SCR-HOME-03 units sheet, SCR-HOME-04 station sheet */
(function () {
  const { t, AR, M, frame, btn, pill, chip, progress, ring, companion, ico, icoFill, register } = K;

  const header = (streak, gems, stageLabel, who = 'lama') => `
    <div class="row between fs-wrap" style="padding:6px 16px 10px">
      <div class="row" style="gap:10px">
        <span style="width:44px;height:44px;border-radius:22px;background:var(--primaryContainer);overflow:hidden;display:block;flex:none">${companion(who, '', 88, 'margin:-4px auto 0;width:66px;object-fit:cover;object-position:top')}</span>
        <div><div class="t-label muted">${stageLabel}</div><div class="t-title" style="font-family:var(--font-display)">${t('أهلًا بك من جديد', 'Welcome back')}</div></div>
      </div>
      <div class="row" style="gap:6px">${pill('flame', streak, 'var(--streak)')}${pill('gem', gems, 'var(--gem)')}</div>
    </div>`;

  /* zig-zag path of stations, positions in px inside a 353px column */
  const path = (nodes, top = 0) => {
    const xs = [176, 252, 176, 100, 176, 252].map((x) => (AR ? x : 353 - x)); // zig-zag starts on the reading side
    const big = K.P.fs > 1.3; // fs-large: taller labels need taller steps
    let y = top, svg = '', html = '';
    const pts = [];
    nodes.forEach((n, i) => {
      if (n.unit) {
        html += `<div style="position:absolute;top:${y}px;left:0;right:0" class="row between">
          <div class="row" style="gap:10px">${ring(n.pct, 52, 5, 'var(--primary)', `<span class="num fs-hide" style="font-size:var(--s12)">${n.done}/${n.total}</span>`)}<span class="num fs-show" style="font-size:var(--s12)">${n.done}/${n.total}</span>
          <div><div class="t-label muted">${n.kicker}</div><div class="t-title" style="font-family:var(--font-display)">${n.unit}</div></div></div>
          <span class="iconbtn tonal">${ico('layers', 20)}</span></div>`;
        y += big ? 150 : 84; return;
      }
      const x = xs[i % xs.length];
      const size = n.state === 'current' ? 84 : 72;
      pts.push([x, y + size / 2]);
      const icon = { done: icoFill('check', 30), current: icoFill(n.icon || 'play', 30), ready: ico(n.icon || 'book', 30), locked: ico('lock', 28), soon: ico('clock', 26) }[n.state];
      html += `<div style="position:absolute;top:${y}px;left:${x - 80}px;width:160px;z-index:${n.state === 'current' ? 2 : 1};display:flex;flex-direction:column;align-items:center">
        ${n.state === 'current' ? (() => { const side = x <= 176 ? 'left' : 'right', away = side === 'left' ? 'right' : 'left';
          return `<div class="bubble t-label-l" style="position:absolute;top:${size / 2 - 21}px;${side}:calc(50% + ${size / 2 + 16}px);white-space:nowrap;background:var(--surface);color:var(--secondary);box-shadow:inset 0 0 0 1.5px var(--secondary);font-weight:600;padding:6px 12px;z-index:2">${t('أنت هنا', 'You are here')}<span style="position:absolute;top:50%;margin-top:-7px;${side}:-6px;border:7px solid transparent;border-${side}:0;border-${away}-color:var(--secondary)"></span></div>`; })() : ''}
        <div class="node ${n.state}">${icon}${n.badge ? `<span class="badge" style="${n.due ? 'background:var(--secondary);color:#fff;box-shadow:none' : ''}">${ico(n.badge)}</span>` : ''}</div>
        <div class="node-label" style="${n.state === 'locked' || n.state === 'soon' ? 'color:var(--onSurfaceVariant)' : ''}">${n.label}</div>
        ${n.sub ? `<div class="node-sub" style="${n.due ? 'color:var(--secondary);font-weight:600' : ''}">${n.sub}</div>` : ''}</div>`;
      y += size + (big ? (n.sub ? 128 : 92) : (n.sub ? 62 : 50));
    });
    for (let i = 1; i < pts.length; i++) {
      const [x1, y1] = pts[i - 1], [x2, y2] = pts[i];
      svg += `<path d="M${x1} ${y1} C ${x1} ${(y1 + y2) / 2}, ${x2} ${(y1 + y2) / 2}, ${x2} ${y2}" stroke="var(--outlineVariant)" stroke-width="5" stroke-linecap="round" stroke-dasharray="1 12" fill="none"/>`;
    }
    return `<div style="position:relative;height:${y}px"><svg width="353" height="${y}" style="position:absolute;inset:0">${svg}</svg>${html}</div>`;
  };

  const missionG9 = () => `
    <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:16px 18px">
      <div class="grid-paper" style="position:absolute;inset:0;opacity:.45"></div>
      <div class="fs-hide" style="position:absolute;bottom:-10px;${AR ? 'left' : 'right'}:2px">${companion('lama', 'greeting', 128)}</div>
      <div class="fs-full" style="position:relative;max-width:236px">
        <div class="row between"><span class="t-label" style="font-weight:600;opacity:.8">${t('مهمة اليوم · الدرس 3 من 4', "Today's mission · lesson 3 of 4")}</span></div>
        <div class="t-title-l" style="margin-top:4px">${t('الكسور المختزلة', 'Reduced fractions')}</div>
        <div class="t-body" style="opacity:.85;margin-top:2px">${t('اختصر', 'Simplify')} ${M.m(M.frac('12', '18'))} ${t('حتى لا يبقى قاسم مشترك.', 'fully.')}</div>
        <div class="row fs-wrap" style="margin-top:12px;gap:12px">${btn(t('تابع', 'Continue'), 'primary', 'play')}<span class="t-label" style="opacity:.8;white-space:nowrap">${t('6 دقائق · 3/5 أسئلة', '6 min · 3/5 done')}</span></div>
      </div>
    </div>`;

  const g9Nodes = () => [
    { unit: t('الأعداد والكسور', 'Numbers & fractions'), kicker: t('الوحدة 1 · الجبر', 'Unit 1 · Algebra'), pct: 50, done: 2, total: 4 },
    { state: 'done', label: t('طبيعة الأعداد', 'Kinds of numbers'), sub: t('أتقنتها', 'Mastered'), badge: 'star' },
    { state: 'done', label: t('القواسم المشتركة', 'Common divisors'), sub: t('راجعها اليوم', 'Review due today'), badge: 'refresh', due: true },
    { state: 'current', label: t('الكسور المختزلة', 'Reduced fractions'), cta: t('تابع هنا', 'Continue'), icon: 'play' },
    { state: 'locked', label: t('الجذر التربيعي', 'Square roots'), sub: t('بعد الكسور', 'After fractions') },
  ];

  register('SCR-HOME-01', {
    stage: 'g9', group: 'home', title: 'Grade 9 home · path', variants: ['en', 'fs2', 'plex', 'plex-fs2', 'plex-dark'],
    states: {
      default: () => frame(`
        ${missionG9()}
        <div style="margin-top:18px">${path(g9Nodes())}</div>`,
        { top: header(5, 120, t('الصف التاسع', 'Grade 9')), nav: 'home' }),
      'first-day': () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;min-height:228px">
          <div class="grid-paper" style="position:absolute;inset:0;opacity:.45"></div>
          <div class="fs-hide" style="position:absolute;bottom:-8px;${AR ? 'left' : 'right'}:-6px">${companion('lama', 'greeting', 170)}</div>
          <div class="fs-full" style="position:relative;max-width:200px">
            ${chip(t('البداية', 'Start here'), '', 'sparkle')}
            <div class="t-title-l" style="margin-top:10px">${t('أول خطوة: طبيعة الأعداد', 'First step: kinds of numbers')}</div>
            <div class="t-body" style="opacity:.85;margin-top:4px">${t('درس قصير، ثم ثلاثة أسئلة. الخطأ مسموح هنا.', 'A short lesson, then three questions. Mistakes are welcome.')}</div>
            <div style="margin-top:14px">${btn(t('ابدأ', 'Start'), 'primary', 'play')}</div>
          </div>
        </div>
        <div style="margin-top:22px">${path([
          { unit: t('الأعداد والكسور', 'Numbers & fractions'), kicker: t('الوحدة 1 · الجبر', 'Unit 1 · Algebra'), pct: 0, done: 0, total: 4 },
          { state: 'current', label: t('طبيعة الأعداد', 'Kinds of numbers'), cta: t('ابدأ هنا', 'Start here'), icon: 'play' },
          { state: 'locked', label: t('القواسم المشتركة', 'Common divisors') },
          { state: 'locked', label: t('الكسور المختزلة', 'Reduced fractions') },
        ])}</div>`,
        { top: header(0, 0, t('الصف التاسع', 'Grade 9')), nav: 'home' }),
    },
  });

  /* ---------- Baccalaureate home: readiness + next step + week ---------- */
  const bacHome = () => {
    const days = [['س', 'Sa', 1], ['ح', 'Su', 1], ['ن', 'Mo', 1], ['ث', 'Tu', 0.5], ['ر', 'We', 0], ['خ', 'Th', 0], ['ج', 'Fr', 0]];
    return frame(`
      <div class="card hero" style="background:var(--primary);color:var(--onPrimary);position:relative;overflow:hidden">
        <svg width="353" height="170" style="position:absolute;inset:0;opacity:.18">${Array.from({ length: 26 }, (_, i) => `<circle cx="${(i * 67) % 353}" cy="${(i * 41) % 170}" r="${1 + (i % 3)}" fill="#fff"/>`).join('')}<path d="M10 150 C 90 140, 140 60, 340 30" stroke="#fff" stroke-width="1.5" fill="none" stroke-dasharray="4 6"/></svg>
        <div class="row between fs-wrap" style="position:relative">
          <div><div class="t-label" style="opacity:.8">${t('جاهزيتك للامتحان', 'Exam readiness')}</div>
            <div class="row" style="gap:8px;align-items:baseline"><span class="num" style="font-size:var(--s44);line-height:1.1;font-weight:700">38%</span><span class="t-label" style="opacity:.8">${t('<span class="ltr">+6</span> هذا الأسبوع', '+6 this week')}</span></div>
            <div class="t-label fs-hide" style="opacity:.85;margin-top:2px">${t('تقدير من إتقانك الفعلي للمهارات', 'Estimated from real skill mastery')}</div></div>
          <div style="text-align:center"><div class="num" style="font-size:var(--s30);font-weight:700;line-height:1">163</div><div class="t-label" style="opacity:.8">${t('يومًا للامتحان', 'days to exam')}</div></div>
        </div>
        <div style="position:relative;margin-top:14px">${progress(38, 'thick', 'var(--onPrimary)').replace('class="progress thick"', 'class="progress thick" style="background:rgba(255,255,255,.22)"')}</div>
      </div>
      <div class="section-title">${t('الخطوة الأهم الآن', 'Most important next step')}</div>
      <div class="card raised" style="display:flex;gap:14px;align-items:center">
        <span class="lr-icon fs-hide" style="width:52px;height:52px;border-radius:16px;display:grid;place-items:center;background:var(--secondaryContainer);color:var(--onSecondaryContainer);flex:none">${ico('target', 26)}</span>
        <div class="grow"><div class="t-title">${t('العمليات على النهايات', 'Operations on limits')}</div>
          <div class="t-label muted" style="margin-top:2px">${t('وزنها عالٍ في الامتحان · إتقانك <span class="ltr">20%</span>', 'High exam weight · your mastery 20%')}</div>
          <div class="t-body" style="margin-top:6px">${M.m(`${M.lim(`${M.v('x')}→+∞`)}${M.frac(`2${M.v('x')}+1`, `${M.v('x')}−3`)}`)}</div></div>
      </div>
      <div style="margin-top:12px">${btn(t('ابدأ جلسة 20 دقيقة', 'Start a 20-min session'), 'primary block', 'play')}</div>
      <div class="section-title row between"><span>${t('إيقاع الأسبوع', 'This week')}</span><span class="t-label muted">${t('3 من 5 أيام', '3 of 5 days')}</span></div>
      <div class="row between" style="padding:0 4px">${days.map(([a, e, f]) => `<div style="display:flex;flex-direction:column;align-items:center;gap:6px"><span style="width:38px;height:38px;border-radius:19px;display:grid;place-items:center;background:${f === 1 ? 'var(--primary)' : f ? 'var(--primaryContainer)' : 'var(--surfaceContainer)'};color:${f === 1 ? 'var(--onPrimary)' : 'var(--onSurfaceVariant)'}">${f === 1 ? icoFill('check', 18) : f ? ico('clock', 18) : ''}</span><span class="t-label muted">${t(a, e)}</span></div>`).join('')}</div>
      <div class="row fs-col" style="gap:12px;margin-top:22px;align-items:stretch">
        <div class="card grow" style="padding:14px"><div class="row" style="gap:8px;color:var(--secondary)">${ico('refresh', 20)}<span class="t-label-l">${t('مراجعة مستحقة', 'Review due')}</span></div><div class="num" style="font-size:var(--s26);font-weight:700;margin-top:6px">6</div><div class="t-label muted">${t('أسئلة من مهارات بدأت تُنسى', 'items from fading skills')}</div></div>
        <div class="card grow" style="padding:14px"><div class="row" style="gap:8px;color:var(--primary)">${ico('exam', 20)}<span class="t-label-l">${t('امتحان تجريبي', 'Mock exam')}</span></div><div class="t-title" style="margin-top:6px">${t('الجمعة', 'Friday')}</div><div class="t-label muted">${t('التجريبي 3 · 3 ساعات', 'Mock 3 · 3 h')}</div></div>
      </div>`,
      { top: header(3, 85, t('البكالوريا العلمية', 'Scientific Bac'), 'waseem'), nav: 'home' });
  };
  register('SCR-HOME-02', { stage: 'bac', group: 'home', title: 'Bac home', variants: ['en', 'fs2', 'plex', 'plex-fs2', 'plex-dark'], states: { default: bacHome } });
})();
