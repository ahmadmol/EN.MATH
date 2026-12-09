/* Progress & motivation (Me tab): SCR-PRG-01 overview, 02 mastery map, 04 weekly stats, 05 achievements,
   06 learning days & shields, 07 gems wallet, 09 mastery moment.
   One shared G9 story keeps every number consistent:
   joined Thu 3 Dec 2026 · studied 3,4,5,7,8 Dec · Sun 6 Dec missed and covered by a shield · today = Tue 8 Dec.
   Week runs Sat 5 – Fri 11 Dec. Gems: lesson +10, practice +5, cap 40/day, 120/week (Sat–Fri).
   Earned: Thu 15, Fri 15 (last week 30) · Sat 20, Sun 0, Mon 40 (cap), Tue 30 → this week 90 → balance 120. */
(function () {
  const { t, AR, topbar, btn, chip, progress, ring, companion, ico, icoFill, register } = K;

  /* ---------- styles (prefixed p75-) ---------- */
  const CSS = `
  .p75-seg.segmented { height: 48px; border-radius: 24px; margin: 2px 16px 10px; box-shadow: inset 0 0 0 1.5px var(--outline); }
  .p75-seg > span { display: flex; align-items: center; justify-content: center; gap: 6px; padding: 0 6px; text-align: center; line-height: 1.2; }
  .p75-seg > span svg { width: 18px; height: 18px; flex: none; }
  .p75-tile { background: var(--surfaceContainer); border-radius: var(--r-md); padding: 12px 12px 12px; min-width: 0; flex: 1 1 0; }
  .p75-kpi { font-family: "Inter", var(--font-text); font-feature-settings: "tnum"; font-weight: 700; font-size: var(--s24); line-height: 1.1; }
  .p75-glyph { display: inline-block; flex: none; vertical-align: middle; }
  .p75-legend { display: flex; flex-wrap: wrap; gap: 8px 14px; }
  .p75-legend > span { display: inline-flex; align-items: center; gap: 6px; font-size: var(--s13); font-weight: 500; white-space: nowrap; }
  .p75-sk { display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 10px 0; }
  .p75-sk + .p75-sk { border-top: 1px solid var(--gridLine); }
  .p75-tiles { display: flex; flex-wrap: wrap; gap: 6px; }
  .p75-cell { width: 34px; height: 34px; border-radius: 12px; display: grid; place-items: center; background: var(--surface); box-shadow: inset 0 0 0 1px var(--outlineVariant); }
  .p75-cell.sel { box-shadow: inset 0 0 0 2px var(--primary); }
  .p75-chart { display: flex; align-items: stretch; }
  .p75-chart > div { flex: 1 1 0; display: flex; flex-direction: column; align-items: center; min-width: 0; }
  .p75-chart .v { height: 22px; font-size: var(--s12_5); font-weight: 600; display: flex; align-items: flex-end; color: var(--onSurfaceVariant); }
  .p75-chart .d { margin-top: 6px; font-size: var(--s13); font-weight: 500; color: var(--onSurfaceVariant); text-align: center; line-height: 1.25; }
  .p75-chart .d.on { color: var(--onSurface); font-weight: 700; }
  .p75-cal { display: grid; grid-template-columns: repeat(7, 1fr); gap: 4px; }
  .p75-cal > span { min-height: 48px; border-radius: 12px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 1px; font-size: var(--s13); font-weight: 600; }
  .p75-cal > span svg { width: 15px; height: 15px; }
  .p75-cal > b { text-align: center; font-size: var(--s12_5); font-weight: 600; color: var(--onSurfaceVariant); padding-bottom: 2px; }
  .p75-hrow { display: flex; align-items: center; gap: 12px; min-height: 56px; padding: 8px 0; }
  .p75-hrow + .p75-hrow { border-top: 1px solid var(--gridLine); }
  .p75 svg { flex-shrink: 0; }
  body.fs-large .p75 .tb-title { white-space: normal; line-height: 1.2; }
  .p75-ltr { direction: ltr; unicode-bidi: isolate; }
  .p75-amt { direction: ltr; unicode-bidi: isolate; font-family: "Inter", var(--font-text); font-feature-settings: "tnum"; font-weight: 700; font-size: var(--s15); white-space: nowrap; }
  .p75-badges { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px 10px; }
  .p75-badge { display: flex; flex-direction: column; align-items: center; text-align: center; min-width: 0; }
  .p75-badge .bt { margin-top: 6px; font-size: var(--s13); font-weight: 600; line-height: 1.3; }
  .p75-badge .bs { margin-top: 2px; font-size: var(--s12); color: var(--onSurfaceVariant); line-height: 1.3; }
  body.fs-large .p75-badges { grid-template-columns: repeat(2, 1fr); }
  .p75-link { display: inline-flex; align-items: center; min-height: 48px; color: var(--primary); font-weight: 600; font-size: var(--s14); gap: 2px; }
  .p75-meter { display: flex; flex-direction: column; gap: 6px; flex: 1 1 0; min-width: 0; }
  /* mastery moment: one-shot motion, disabled for reduce-motion */
  @keyframes p75-pop { 0% { transform: scale(.4) rotate(-20deg); opacity: 0; } 60% { transform: scale(1.08) rotate(3deg); opacity: 1; } 100% { transform: none; opacity: 1; } }
  @keyframes p75-fall { from { transform: translateY(-40px) rotate(-30deg); opacity: 0; } to { transform: none; opacity: 1; } }
  @keyframes p75-rise { from { transform: translateY(16px); opacity: 0; } to { transform: none; opacity: 1; } }
  .p75-cele .p75-medal { animation: p75-pop 700ms cubic-bezier(.2,.9,.3,1.3) both; }
  .p75-cele .p75-conf { animation: p75-fall 900ms ease-out both; }
  .p75-cele .p75-up { animation: p75-rise 320ms ease-out 400ms both; }
  .p75-cele.p75-rm *, .p75-cele.p75-rm { animation: none !important; }
  @media (prefers-reduced-motion: reduce) { .p75-cele * { animation: none !important; } }
  `;
  if (!document.getElementById('p75-css')) { const s = document.createElement('style'); s.id = 'p75-css'; s.textContent = CSS; document.head.appendChild(s); }

  const frame = (...a) => K.frame(...a).replace('class="screen"', 'class="screen p75"');
  const num = (n, style = '') => `<span class="num" style="${style}">${n}</span>`;
  const chevEnd = (s = 20) => `<span style="color:var(--onSurfaceVariant);display:grid;place-items:center;flex:none">${ico(AR ? 'chevL' : 'chevR', s)}</span>`;
  const link = (label) => `<span class="p75-link">${label}${ico(AR ? 'chevL' : 'chevR', 18)}</span>`;
  const secTitle = (title, trail = '') => `<div class="section-title row between fs-wrap" style="margin:22px 0 8px;min-height:48px">${`<span>${title}</span>`}${trail}</div>`;

  /* ---------- mastery levels: shape + color + word ---------- */
  const LV = {
    mas: { ar: 'متقنة', en: 'Mastered', c: 'var(--primary)' },
    pro: { ar: 'ثابتة', en: 'Proficient', c: 'var(--primary)' },
    fam: { ar: 'مألوفة', en: 'Familiar', c: 'var(--secondary)' },
    att: { ar: 'بداية', en: 'Started', c: 'var(--onSurfaceVariant)' },
    none: { ar: 'لم تبدأ', en: 'Not started', c: 'var(--outline)' },
  };
  const ORDER = ['mas', 'pro', 'fam', 'att', 'none'];
  const lvName = (lv) => t(LV[lv].ar, LV[lv].en);
  const glyph = (lv, s = 22) => {
    const c = LV[lv].c, r = 8.5;
    const pie = (f) => { const a = f * 2 * Math.PI, x = 12 + r * Math.sin(a), y = 12 - r * Math.cos(a); return `<path d="M12 12 L12 ${12 - r} A${r} ${r} 0 ${f > 0.5 ? 1 : 0} 1 ${x.toFixed(2)} ${y.toFixed(2)} Z" fill="${c}"/>`; };
    const o = (dash) => `<circle cx="12" cy="12" r="${r}" fill="none" stroke="${c}" stroke-width="2" ${dash ? 'stroke-dasharray="2.7 2.6"' : ''}/>`;
    const inner = {
      none: o(true), att: o() + `<circle cx="12" cy="12" r="2.2" fill="${c}"/>`, fam: o() + pie(0.25), pro: o() + pie(0.5),
      mas: `<circle cx="12" cy="12" r="${r + 1}" fill="${c}"/><path d="M8 12.3l2.7 2.7L16.2 9.4" fill="none" stroke="var(--surface)" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>`,
    }[lv];
    return `<svg class="p75-glyph" width="${s}" height="${s}" viewBox="0 0 24 24" role="img" aria-label="${lvName(lv)}">${inner}</svg>`;
  };
  const legend = (counts) => `<div class="p75-legend">${ORDER.map((k) => `<span>${glyph(k, 22)}${counts ? `<b class="num">${counts[k]}</b>` : ''}${lvName(k)}</span>`).join('')}</div>`;

  /* ---------- the G9 skill map (single source for all counts) ---------- */
  const UNITS = (over = {}) => {
    const u = [
      { id: 'u1', k: t('الوحدة 1 · الجبر', 'Unit 1 · Algebra'), n: t('الأعداد والكسور', 'Numbers & fractions'), short: t('الكسور', 'Fractions'), skills: [
        ['s1', t('تمييز أنواع الأعداد', 'Classify numbers'), 'mas'],
        ['s2', t('إيجاد القواسم المشتركة', 'Find common divisors'), 'pro', 'due'],
        ['s3', t('حساب القاسم المشترك الأكبر', 'Compute the GCD'), 'pro'],
        ['s4', t('اختزال كسر إلى أبسط صورة', 'Reduce a fraction fully'), 'fam'],
        ['s5', t('مقارنة الكسور وترتيبها', 'Compare and order fractions'), 'att'],
        ['s6', t('حساب الجذر التربيعي', 'Find square roots'), 'none']] },
      { id: 'u2', k: t('الوحدة 2 · الجبر', 'Unit 2 · Algebra'), n: t('قوى الأعداد العادية · الحساب بالرموز', 'Powers · symbolic calculation'), short: t('القوى', 'Powers'), skills: [
        ['p1', t('قوى العدد 10', 'Powers of 10'), 'att'], ['p2', t('ضرب القوى', 'Multiplying powers'), 'none'], ['p3', t('قسمة القوى', 'Dividing powers'), 'none'],
        ['p4', t('الأسس السالبة', 'Negative exponents'), 'none'], ['p5', t('الصيغة العلمية', 'Scientific notation'), 'none']] },
      { id: 'u3', k: t('الوحدة 3 · الجبر', 'Unit 3 · Algebra'), n: t('المعادلات والمتراجحات', 'Equations & inequalities'), short: t('المعادلات', 'Equations'), skills: [
        ['e1', t('معادلة من الدرجة الأولى', 'Linear equations'), 'none'], ['e2', t('معادلة الجداء المعدوم', 'Zero-product equations'), 'none'], ['e3', t('حل متراجحة', 'Solve an inequality'), 'none'],
        ['e4', t('تمثيل الحلول على مستقيم', 'Graph solutions on a line'), 'none'], ['e5', t('مسائل تؤول إلى معادلة', 'Word problems'), 'none'], ['e6', t('جملة معادلتين', 'Systems of two equations'), 'none']] },
      { id: 'u4', k: t('الهندسة · الوحدة 2', 'Geometry · Unit 2'), n: t('مبرهنة النسب الثلاث · التشابه', 'Three-ratio theorem · similarity'), short: t('النسب الثلاث', 'Three ratios'), skills: [
        ['g1', t('تطبيق مبرهنة تالس', "Apply Thales' theorem"), 'none'], ['g2', t('عكس مبرهنة تالس', 'Converse of Thales'), 'none'], ['g3', t('حساب أطوال مجهولة', 'Find unknown lengths'), 'none'],
        ['g4', t('التكبير والتصغير', 'Enlargement & reduction'), 'none'], ['g5', t('المثلثات المتشابهة', 'Similar triangles'), 'none']] },
    ];
    u.forEach((x) => x.skills.forEach((s) => { if (over[s[0]]) { s[2] = over[s[0]][0]; s[3] = over[s[0]][1]; } }));
    return u;
  };
  const countLv = (units) => { const c = { mas: 0, pro: 0, fam: 0, att: 0, none: 0 }; units.forEach((u) => u.skills.forEach((s) => c[s[2]]++)); return c; };
  const solid = (sk) => sk.filter((s) => s[2] === 'pro' || s[2] === 'mas').length;   // unit progress = PROFICIENT or above
  const allSkills = (units) => units.reduce((a, u) => a + u.skills.length, 0);

  const stackBar = (c, h = 14) => {
    const total = ORDER.reduce((a, k) => a + c[k], 0), W = 300, gap = 3; let x = 0, segs = '';
    const fill = { mas: 'var(--primary)', pro: 'url(#p75-stripe)', fam: 'var(--secondary)', att: 'var(--onSurfaceVariant)', none: 'var(--surfaceContainerHigh)' };
    ORDER.forEach((k) => { if (!c[k]) return; const w = (W * c[k]) / total, xx = AR ? W - x - w : x; segs += `<rect x="${(xx + gap / 2).toFixed(1)}" y="0" width="${Math.max(w - gap, 3).toFixed(1)}" height="${h}" rx="4" fill="${fill[k]}"/>`; x += w; });
    return `<svg width="100%" height="${h}" viewBox="0 0 ${W} ${h}" preserveAspectRatio="none" style="display:block" role="img" aria-label="${t('توزّع المهارات على المستويات', 'Skills by level')}"><defs><pattern id="p75-stripe" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="6" height="6" fill="color-mix(in srgb, var(--primary) 30%, var(--surface))"/><rect width="3" height="6" fill="var(--primary)"/></pattern></defs>${segs}</svg>`;
  };

  /* ---------- Me tab header (shared look with 78_plan.js) ---------- */
  const meTop = (tab, stageLabel = t('الصف التاسع', 'Grade 9')) => `
    <div class="row" style="gap:12px;padding:6px 16px 6px">
      <span style="width:44px;height:44px;border-radius:22px;background:var(--primaryContainer);overflow:hidden;display:block;flex:none">${companion('lama', '', 88, 'margin:-4px auto 0;width:66px;object-fit:cover;object-position:top')}</span>
      <div class="grow"><div class="t-label muted">${stageLabel}</div><div class="t-title" style="font-family:var(--font-display)">${t('أنا', 'Me')}</div></div>
      <span class="iconbtn tonal" aria-label="${t('الإعدادات', 'Settings')}">${ico('gear', 22)}</span>
    </div>
    <div class="segmented p75-seg" role="tablist">${[['prog', 'chart', t('التقدّم', 'Progress')], ['plan', 'flag', t('الخطة', 'Plan')], ['ach', 'trophy', t('الإنجازات', 'Badges')]].map(([k, i, l]) => `<span class="${k === tab ? 'on' : ''}" role="tab">${k === tab ? `<span class="fs-hide" style="display:flex">${ico(i, 18)}</span>` : ''}${l}</span>`).join('')}</div>`;

  /* ---------- week: Sat 5 – Fri 11 Dec ---------- */
  const DAYS = [['س', 'Sa'], ['ح', 'Su'], ['ن', 'Mo'], ['ث', 'Tu'], ['ر', 'We'], ['خ', 'Th'], ['ج', 'Fr']];

  /* bar chart: minutes per day; bars in SVG, labels in HTML so they reflow at 200% */
  const weekChart = (vals, goal, todayIdx, H = 112) => {
    const max = Math.max(goal * 1.7, ...vals.map((v) => (typeof v === 'number' ? v : 0)));
    const top = 24, gy = top + H - (goal / max) * H;
    return `<div class="p75-chart" role="img" aria-label="${t('دقائق التعلّم في كل يوم', 'Minutes learned per day')}">${DAYS.map(([a, e], i) => {
      const v = vals[i], isNum = typeof v === 'number', h = isNum ? Math.max((v / max) * H, 4) : 0, today = i === todayIdx;
      let bar = '';
      if (isNum && v > 0) bar = `<rect x="-14" y="${top + H - h}" width="28" height="${h}" rx="7" fill="${today ? 'url(#p75-today)' : 'var(--primary)'}"/><text x="0" y="${top + H - h - 7}" text-anchor="middle" style="font: 600 var(--s12_5) Inter, sans-serif" fill="var(--onSurfaceVariant)">${v}</text>`;
      if (v === 'future') bar = `<rect x="-13" y="${top + H - 18}" width="26" height="17" rx="7" fill="none" stroke="var(--outline)" stroke-width="1.5" stroke-dasharray="3 3"/>`;
      if (v === 'shield') bar = `<rect x="-14" y="${top + H - 5}" width="28" height="5" rx="2.5" fill="var(--gem)"/>`;
      if (v === 0 || v === 'rest') bar = `<rect x="-14" y="${top + H - 4}" width="28" height="4" rx="2" fill="var(--outlineVariant)"/>`;
      return `<div>
        <div style="position:relative;width:100%">
        <svg width="100%" height="${top + H}" style="display:block;overflow:visible">
          <defs><pattern id="p75-today" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="7" height="7" fill="var(--primary)"/><rect width="2.5" height="7" fill="color-mix(in srgb, var(--onPrimary) 35%, transparent)"/></pattern></defs>
          <line x1="0" x2="100%" y1="${top + H}" y2="${top + H}" stroke="var(--outlineVariant)" stroke-width="1"/>
          <line x1="0" x2="100%" y1="${gy.toFixed(1)}" y2="${gy.toFixed(1)}" stroke="var(--onSurfaceVariant)" stroke-width="1.5" stroke-dasharray="5 4"/>
          <svg x="50%" overflow="visible">${bar}</svg>
        </svg>
        ${v === 'shield' ? `<span style="position:absolute;left:50%;bottom:10px;transform:translateX(-50%);color:var(--gem);display:flex">${icoFill('shield', 18)}</span>` : ''}</div>
        <div class="d ${today ? 'on' : ''}">${t(a, e)}${today ? `<div style="font-size:var(--s12);font-weight:600;color:var(--primary)">${t('اليوم', 'today')}</div>` : ''}</div></div>`;
    }).join('')}</div>`;
  };
  const chartKey = (goal) => `<div class="row fs-wrap" style="gap:16px;margin-top:12px" >
      <span class="row t-label muted" style="gap:6px"><svg width="22" height="6"><line x1="0" x2="22" y1="3" y2="3" stroke="var(--onSurfaceVariant)" stroke-width="1.5" stroke-dasharray="5 4"/></svg>${t(`هدفك ${goal} د يوميًا`, `Your goal ${goal} min/day`)}</span>
      <span class="row t-label muted" style="gap:6px"><span style="color:var(--gem);display:flex">${icoFill('shield', 16)}</span>${t('يوم غطّاه درع', 'Shield day')}</span>
      <span class="row t-label muted" style="gap:6px"><svg width="16" height="12"><rect x="1" y="1" width="14" height="10" rx="4" fill="none" stroke="var(--outline)" stroke-width="1.5" stroke-dasharray="3 3"/></svg>${t('أيام قادمة', 'Days ahead')}</span>
    </div>`;

  /* =====================================================================
     SCR-PRG-01 · My progress overview
     ===================================================================== */
  const overview = (empty) => {
    const units = empty ? UNITS(Object.fromEntries(['s1', 's2', 's3', 's4', 's5', 'p1'].map((k) => [k, ['none']]))) : UNITS();
    const c = countLv(units), total = allSkills(units), solidAll = c.mas + c.pro;
    const hero = `
      <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:16px 16px 14px">
        <div class="grid-paper" style="position:absolute;inset:0;opacity:.4"></div>
        <div class="fs-hide" style="position:absolute;top:4px;${AR ? 'left' : 'right'}:2px">${companion('lama', empty ? 'greeting' : 'success', 118)}</div>
        <div class="fs-full" style="position:relative;max-width:230px">
          <div class="t-label" style="font-weight:600;opacity:.85">${t('خريطة الإتقان', 'Mastery map')}</div>
          <div class="row" style="gap:8px;align-items:baseline;margin-top:2px">${num(solidAll, 'font-size:var(--s40);font-weight:700;line-height:1.15')}<span class="t-label-l">${t(`من ${total} مهارة`, `of ${total} skills`)}</span></div>
          <div class="t-label" style="opacity:.9">${empty ? t('تمتلئ الخريطة من إجاباتك، لا من الوقت.', 'The map fills from your answers, not time.') : t('ثابتة أو متقنة · تُحسب من إجاباتك المستقلة', 'Proficient or mastered · from your own answers')}</div>
        </div>
        <div style="position:relative;margin-top:14px;background:var(--surface);color:var(--onSurface);border-radius:16px;padding:12px 12px 10px">
          ${stackBar(c)}
          <div style="margin-top:10px">${legend(c)}</div>
        </div>
      </div>`;
    if (empty) {
      return frame(`${hero}
        <div class="card raised" style="margin-top:14px;display:flex;gap:14px;align-items:center">
          <span style="width:48px;height:48px;border-radius:16px;display:grid;place-items:center;background:var(--secondaryContainer);color:var(--onSecondaryContainer);flex:none">${ico('play', 24)}</span>
          <div class="grow"><div class="t-title">${t('أول خطوة: طبيعة الأعداد', 'First step: kinds of numbers')}</div><div class="t-label muted" style="margin-top:2px">${t('درس قصير وثلاثة أسئلة · نحو 6 دقائق', 'A short lesson and 3 questions · about 6 min')}</div></div>
        </div>
        <div style="margin-top:12px">${btn(t('ابدأ أول درس', 'Start the first lesson'), 'primary block', 'play')}</div>
        <div class="row fs-col" style="gap:8px;margin-top:16px;align-items:stretch">
          ${[['flame', 'var(--streak)', '0', t('أيام التعلّم', 'Learning days'), t('يبدأ العدّ من أول درس', 'Counting starts with lesson 1')],
             ['gem', 'var(--gem)', '0', t('جواهر', 'Gems'), t('الدرس الأول يمنح 10', 'Lesson 1 gives 10')],
             ['flag', 'var(--primary)', '0/5', t('أيام هذا الأسبوع', 'Days this week'), t('هدف يمكنك تغييره', 'A goal you can change')]].map(([i, col, v, l, s]) => `<div class="p75-tile"><div class="row" style="gap:6px;color:${col}">${icoFill(i, 20)}<span class="p75-kpi">${v}</span></div><div class="t-label-l" style="margin-top:6px">${l}</div><div class="t-label muted" style="margin-top:2px">${s}</div></div>`).join('')}
        </div>`, { top: meTop('prog'), nav: 'me' });
    }
    return frame(`${hero}
      <div class="card raised" style="margin-top:12px;display:flex;gap:12px;align-items:center;padding:14px">
        <span class="fs-hide" style="display:flex;align-items:center;gap:2px;flex:none" aria-hidden="true">${glyph('fam', 26)}<span style="color:var(--onSurfaceVariant);display:flex">${ico(AR ? 'chevL' : 'chevR', 16)}</span>${glyph('pro', 26)}</span>
        <div class="grow"><div class="t-label muted">${t('أقرب ترقية', 'Closest level-up')}</div>
          <div class="t-label-l" style="margin-top:2px">${t('اختزال كسر إلى أبسط صورة', 'Reduce a fraction fully')}</div>
          <div class="t-label muted" style="margin-top:2px">${t('ينقصها إجابتان صحيحتان من أول مرة في يوم آخر', 'Needs 2 first-try answers on another day')}</div></div>
        ${chevEnd()}
      </div>
      <div class="row fs-col" style="gap:8px;margin-top:12px;align-items:stretch">
        <div class="p75-tile"><div class="row" style="gap:6px;color:var(--streak)">${icoFill('flame', 20)}<span class="p75-kpi">5</span></div><div class="t-label-l" style="margin-top:6px">${t('أيام متتالية', 'Days in a row')}</div><div class="t-label muted" style="margin-top:2px">${t('درع غطّى الأحد', 'A shield covered Sun')}</div></div>
        <div class="p75-tile"><div class="row" style="gap:6px;color:var(--gem)">${icoFill('gem', 20)}<span class="p75-kpi">120</span></div><div class="t-label-l" style="margin-top:6px">${t('جوهرة', 'Gems')}</div><div class="t-label muted" style="margin-top:2px">${t('هذا الأسبوع 90 من 120', 'This week 90 of 120')}</div></div>
        <div class="p75-tile"><div class="row" style="gap:6px;color:var(--primary)">${icoFill('flag', 20)}<span class="p75-kpi">3/5</span></div><div class="t-label-l" style="margin-top:6px">${t('أيام الأسبوع', 'Days this week')}</div><div class="t-label muted" style="margin-top:2px">${t('بقي يومان للهدف', '2 more to your goal')}</div></div>
      </div>
      ${secTitle(t('أسبوعك', 'Your week'), link(t('التفاصيل', 'Details')))}
      <div class="card" style="padding:14px 12px 12px">
        <div class="row between fs-wrap" style="margin-bottom:4px"><span class="t-label-l">${t('78 دقيقة · 52 سؤالًا', '78 min · 52 questions')}</span><span class="t-label muted">${t('5 – 11 كانون الأول', '5 – 11 Dec')}</span></div>
        ${weekChart([18, 'shield', 34, 26, 'future', 'future', 'future'], 20, 3, 70)}
      </div>
      ${secTitle(t('الوحدات', 'Units'), link(t('خريطة الإتقان', 'Mastery map')))}
      <div class="card" style="padding:0 14px">${units.map((u) => {
        const s = solid(u.skills), n = u.skills.length, due = u.skills.filter((x) => x[3] === 'due').length;
        return `<div class="p75-sk">${ring(Math.round((s / n) * 100), 48, 5, 'var(--primary)', `<span class="num" style="font-size:var(--s12)">${s}/${n}</span>`)}
          <div class="grow"><div class="t-label muted">${u.k}</div><div class="t-label-l" style="margin-top:2px">${u.n}</div>
          ${due ? `<div class="row t-label" style="gap:4px;margin-top:4px;color:var(--secondary);font-weight:600">${ico('refresh', 16)}${t('مراجعة مستحقة اليوم', 'Review due today')}</div>` : ''}</div>${chevEnd()}</div>`;
      }).join('')}</div>`, { top: meTop('prog'), nav: 'me' });
  };
  register('SCR-PRG-01', { stage: 'g9', group: 'progress', title: 'My progress · overview', variants: ['en', 'fs2'], states: { default: () => overview(false), empty: () => overview(true) } });

  /* =====================================================================
     SCR-PRG-02 · Mastery map
     ===================================================================== */
  const NEXT = {
    mas: t('مثبتة باختبار التخطي · المراجعة القادمة بعد 9 أيام', 'Proven by a skip test · next review in 9 days'),
    pro: t('للإتقان: اختبار الوحدة <span class="ltr">80%</span> أو أكثر', 'To master: unit test at 80% or more'),
    fam: t('للثبات: إجابتان صحيحتان من أول مرة في يوم آخر', 'To proficient: 2 first-try answers on another day'),
    att: t('للألفة: <span class="ltr">70%</span> صحيحة في آخر 6 محاولات', 'To familiar: 70% right in your last 6 tries'),
    none: t('تُفتح بعد «مقارنة الكسور»', 'Opens after “Compare fractions”'),
  };
  const mapScreen = (decay) => {
    const units = UNITS(decay ? { s2: ['fam', 'dropped'] } : {});
    const u1 = units[0], s = solid(u1.skills);
    const grid = `<div class="card" style="padding:14px">
        <div class="row between fs-wrap"><span class="t-label-l">${t('وحدات هذا الفصل', 'This term’s units')}</span><span class="t-label muted">${t(`${countLv(units).mas + countLv(units).pro} من ${allSkills(units)} ثابتة فأعلى`, `${countLv(units).mas + countLv(units).pro} of ${allSkills(units)} proficient+`)}</span></div>
        ${units.map((u, i) => `<div class="row fs-col" style="gap:10px;margin-top:12px;align-items:center">
          <span class="t-label" style="width:74px;flex:none;font-weight:600;${i === 0 ? 'color:var(--primary)' : ''}">${u.short}</span>
          <div class="p75-tiles grow">${u.skills.map((x) => `<span class="p75-cell ${i === 0 ? 'sel' : ''}">${glyph(x[2], 22)}</span>`).join('')}</div></div>`).join('')}
      </div>`;
    const banner = decay ? `<div class="card" style="margin-top:12px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:flex-start">
        <span style="display:flex;align-items:center;gap:2px;flex:none;margin-top:2px">${glyph('pro', 22)}<span style="display:flex">${ico(AR ? 'chevL' : 'chevR', 14)}</span>${glyph('fam', 22)}</span>
        <div class="grow"><div class="t-label-l">${t('«إيجاد القواسم المشتركة» نزلت درجة واحدة', '“Find common divisors” moved down one level')}</div>
          <div class="t-label" style="margin-top:4px;line-height:1.5">${t('هكذا تعمل الذاكرة؛ لا شيء ضاع. مراجعة من 3 دقائق تعيدها غالبًا.', "That's how memory works; nothing is lost. A 3-minute review usually brings it back.")}</div>
          <div style="margin-top:10px">${btn(t('راجعها الآن', 'Review now'), 'tonal', 'refresh').replace('class="btn tonal', 'style="background:var(--surface);color:var(--onSurface)" class="btn tonal')}</div></div></div>` : '';
    const list = `<div class="row between fs-wrap" style="margin-top:22px">
        <div><div class="t-label muted">${u1.k}</div><div class="t-title" style="font-family:var(--font-display)">${u1.n}</div></div>
        ${ring(Math.round((s / u1.skills.length) * 100), 52, 6, 'var(--primary)', `<span class="num" style="font-size:var(--s13)">${s}/${u1.skills.length}</span>`)}
      </div>
      <div class="t-label muted" style="margin-top:2px">${t('تقدّم الوحدة = المهارات الثابتة أو المتقنة', 'Unit progress = proficient or mastered skills')}</div>
      <div class="card raised" style="margin-top:10px;padding:0 14px">${u1.skills.map((x) => {
        const [, name, lv, flag] = x;
        const tag = flag === 'due' ? `<span class="chip warn" style="height:28px;flex:none">${ico('refresh', 16)}${t('مراجعة اليوم', 'Review today')}</span>`
          : flag === 'dropped' ? `<span class="chip warn" style="height:28px;flex:none">${ico('refresh', 16)}${t('راجعها', 'Review')}</span>` : '';
        return `<div class="p75-sk" style="${lv === 'none' ? 'opacity:.78' : ''}">${glyph(lv, 30)}
          <div class="grow"><div class="t-label-l">${name}</div>
          <div class="t-label" style="margin-top:3px"><b style="color:${lv === 'att' || lv === 'none' ? 'var(--onSurfaceVariant)' : LV[lv].c}">${lvName(lv)}</b><span class="muted"> · ${flag === 'dropped' ? t('كانت ثابتة قبل يومين', 'Was proficient 2 days ago') : NEXT[lv]}</span></div></div>${tag}</div>`;
      }).join('')}</div>`;
    return frame(`
      <div class="card" style="padding:12px 14px;background:var(--surface);box-shadow:inset 0 0 0 1px var(--outlineVariant)">
        <div class="row between"><span class="t-label-l">${t('المستويات', 'Levels')}</span><span class="t-label muted">${t('الشكل يزداد امتلاءً', 'The shape fills up')}</span></div>
        <div style="margin-top:8px">${legend()}</div>
      </div>
      ${banner}
      <div style="margin-top:12px">${grid}</div>
      ${list}`, { top: topbar({ title: t('خريطة الإتقان', 'Mastery map'), actions: `<span class="iconbtn" aria-label="${t('كيف تُحسب', 'How it works')}">${ico('help', 22)}</span>` }), nav: 'me' });
  };
  register('SCR-PRG-02', { stage: 'g9', group: 'progress', title: 'Mastery map', variants: ['en', 'fs2'], states: { default: () => mapScreen(false), 'level-dropped': () => mapScreen(true) } });

  /* =====================================================================
     SCR-PRG-04 · Weekly stats
     ===================================================================== */
  const statCard = (icon, color, val, label, sub) => `<div class="p75-tile" style="padding:14px"><div class="row" style="gap:8px;color:${color}">${ico(icon, 20)}<span class="t-label-l" style="color:var(--onSurface)">${label}</span></div><div class="p75-kpi" style="margin-top:8px">${val}</div><div class="t-label muted" style="margin-top:2px">${sub}</div></div>`;
  const moved = (name, from, to, note) => `<div class="p75-sk"><span style="display:flex;align-items:center;gap:2px;flex:none">${glyph(from, 24)}<span style="color:var(--onSurfaceVariant);display:flex">${ico(AR ? 'chevL' : 'chevR', 14)}</span>${glyph(to, 24)}</span>
    <div class="grow"><div class="t-label-l">${name}</div><div class="t-label muted" style="margin-top:2px">${lvName(from)} ${AR ? '←' : '→'} ${lvName(to)}${note ? ' · ' + note : ''}</div></div></div>`;
  const weekNav = (label, canNext, canPrev = true) => `<div class="row between" style="padding:0 8px 4px">
      <span class="iconbtn" style="${canPrev ? '' : 'opacity:.35'}" aria-label="${t('الأسبوع السابق', 'Previous week')}">${ico(AR ? 'chevR' : 'chevL', 22)}</span>
      <span class="t-label-l">${label}</span>
      <span class="iconbtn" style="${canNext ? '' : 'opacity:.35'}" aria-label="${t('الأسبوع التالي', 'Next week')}">${ico(AR ? 'chevL' : 'chevR', 22)}</span></div>`;
  register('SCR-PRG-04', {
    stage: 'g9', group: 'progress', title: 'Weekly stats', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);display:flex;gap:16px;align-items:center;padding:16px">
          ${ring(60, 72, 8, 'var(--primary)', `<span class="num" style="font-size:var(--s18);font-weight:700">3/5</span>`)}
          <div class="grow"><div class="t-title">${t('3 أيام تعلّم من 5', '3 of 5 learning days')}</div>
            <div class="t-label" style="opacity:.9;margin-top:2px">${t('بقيت 3 أيام في الأسبوع ويكفي يومان منها.', '3 days left in the week; 2 of them will do.')}</div></div>
        </div>
        <div class="card" style="margin-top:12px;padding:14px 12px 12px">
          <div class="row between fs-wrap" style="margin-bottom:2px"><span class="t-label-l">${t('دقائق التعلّم', 'Minutes learning')}</span><span class="t-label muted">${t('المجموع 78 دقيقة', 'Total 78 min')}</span></div>
          ${weekChart([18, 'shield', 34, 26, 'future', 'future', 'future'], 20, 3)}
          ${chartKey(20)}
        </div>
        <div class="row fs-col" style="gap:8px;margin-top:12px;align-items:stretch">
          ${statCard('target', 'var(--correct)', '52', t('سؤالًا', 'Questions'), t('39 صحيحة من أول مرة (<span class="ltr">75%</span>)', '39 right first try (75%)'))}
          ${statCard('pencil', 'var(--secondary)', '5', t('أخطاء أصلحتها', 'Mistakes fixed'), t('من دفتر الأخطاء', 'From your mistake book'))}
        </div>
        <div class="row fs-col" style="gap:8px;margin-top:8px;align-items:stretch">
          ${statCard('refresh', 'var(--primary)', '3/3', t('مراجعات في وقتها', 'Reviews on time'), t('لم تفُت أي مراجعة', 'None missed'))}
          ${statCard('timer', 'var(--hint)', '2', t('جلستا تركيز', 'Focus sessions'), t('45 دقيقة من الـ78', '45 of the 78 min'))}
        </div>
        ${secTitle(t('مهارات تقدّمت هذا الأسبوع', 'Skills that moved this week'))}
        <div class="card raised" style="padding:0 14px">
          ${moved(t('اختزال كسر إلى أبسط صورة', 'Reduce a fraction fully'), 'att', 'fam', t('الثلاثاء', 'Tue'))}
          ${moved(t('حساب القاسم المشترك الأكبر', 'Compute the GCD'), 'fam', 'pro', t('الاثنين', 'Mon'))}
        </div>
        <div class="row between fs-wrap" style="margin-top:12px;padding:12px 16px;border-radius:16px;background:var(--surfaceContainer);min-height:56px">
          <span class="row" style="gap:8px;color:var(--gem)">${icoFill('gem', 20)}<b class="num">90/120</b><span class="t-label" style="color:var(--onSurfaceVariant)">${t('جواهر الأسبوع', 'gems this week')}</span></span>
          <span class="t-label muted">${t('نقارنك بنفسك فقط', 'Compared only with you')}</span>
        </div>`, { top: topbar({ title: t('أسبوعك', 'Your week') }) + weekNav(t('5 – 11 كانون الأول', '5 – 11 Dec'), false), nav: 'me' }),
      'first-week': () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:16px">
          <div class="fs-hide" style="position:absolute;bottom:-6px;${AR ? 'left' : 'right'}:0">${companion('lama', 'encouragement', 120)}</div>
          <div class="fs-full" style="position:relative;max-width:220px">
            ${chip(t('أسبوعك الأول', 'Your first week'), '', 'sparkle').replace('class="chip ', 'style="background:var(--surface)" class="chip ')}
            <div class="t-title" style="margin-top:8px">${t('يومان من يومين منذ انضمامك', '2 of 2 days since you joined')}</div>
            <div class="t-label" style="opacity:.9;margin-top:2px">${t('بدأت الخميس. هدف الأيام الخمسة يبدأ من السبت.', 'You started Thursday. The 5-day goal starts Saturday.')}</div>
          </div>
        </div>
        <div class="card" style="margin-top:12px;padding:14px 12px 12px">
          <div class="row between fs-wrap" style="margin-bottom:2px"><span class="t-label-l">${t('دقائق التعلّم', 'Minutes learning')}</span><span class="t-label muted">${t('المجموع 31 دقيقة', 'Total 31 min')}</span></div>
          ${weekChart(['rest', 'rest', 'rest', 'rest', 'rest', 14, 17], 20, -1)}
          <div class="t-label muted" style="margin-top:10px">${t('الأيام قبل الخميس لم تكن قد انضممت بعد.', 'Days before Thursday were before you joined.')}</div>
        </div>
        <div class="row fs-col" style="gap:8px;margin-top:12px;align-items:stretch">
          ${statCard('target', 'var(--correct)', '18', t('سؤالًا', 'Questions'), t('12 صحيحة من أول مرة', '12 right first try'))}
          ${statCard('pencil', 'var(--secondary)', '2', t('خطآن أصلحتهما', 'Mistakes fixed'), t('أول إصلاحاتك', 'Your first fixes'))}
        </div>
        ${secTitle(t('مهارات تقدّمت', 'Skills that moved'))}
        <div class="card raised" style="padding:0 14px">
          ${moved(t('تمييز أنواع الأعداد', 'Classify numbers'), 'none', 'mas', t('باختبار التخطي', 'via skip test'))}
          ${moved(t('إيجاد القواسم المشتركة', 'Find common divisors'), 'none', 'fam', '')}
        </div>`, { top: topbar({ title: t('أسبوعك', 'Your week') }) + weekNav(t('28 تشرين الثاني – 4 كانون الأول', '28 Nov – 4 Dec'), true, false), nav: 'me' }),
    },
  });

  /* =====================================================================
     SCR-PRG-05 · Achievements (learning milestones only)
     ===================================================================== */
  const starPts = (cx, cy, R) => { const r = R * 0.77; return Array.from({ length: 16 }, (_, k) => { const a = (k * Math.PI) / 8 - Math.PI / 2, rr = k % 2 ? r : R; return `${(cx + rr * Math.cos(a)).toFixed(1)},${(cy + rr * Math.sin(a)).toFixed(1)}`; }).join(' '); };
  const badge = (icon, color, earned, size = 68) => {
    const c = size / 2;
    return `<span style="position:relative;width:${size}px;height:${size}px;display:grid;place-items:center;flex:none">
      <svg width="${size}" height="${size}" style="position:absolute;inset:0" aria-hidden="true">
        ${earned ? `<polygon points="${starPts(c, c, c - 3)}" fill="${color}" stroke="${color}" stroke-width="4" stroke-linejoin="round"/><circle cx="${c}" cy="${c}" r="${c * 0.52}" fill="none" stroke="var(--surface)" stroke-opacity=".55" stroke-width="1.5"/>`
          : `<polygon points="${starPts(c, c, c - 3)}" fill="var(--surfaceContainer)" stroke="var(--outlineVariant)" stroke-width="2" stroke-dasharray="4 3" stroke-linejoin="round"/>`}
      </svg>
      <span style="position:relative;display:flex;color:${earned ? 'var(--surface)' : 'var(--onSurfaceVariant)'}">${earned && ['star', 'trophy', 'bolt', 'flag'].includes(icon) ? icoFill(icon, size * 0.36) : ico(icon, size * 0.36).replace('stroke-width="1.9"', earned ? 'stroke-width="2.6"' : 'stroke-width="1.9"')}</span>
      ${earned ? '' : `<span style="position:absolute;bottom:-2px;inset-inline-end:-2px;width:24px;height:24px;border-radius:12px;display:grid;place-items:center;background:var(--surface);color:var(--onSurfaceVariant);box-shadow:inset 0 0 0 1.5px var(--outlineVariant)">${ico('lock', 14)}</span>`}
    </span>`;
  };
  const ACH = () => [
    { cat: t('الإتقان', 'Mastery'), items: [
      { i: 'star', c: 'var(--primary)', n: t('أول مهارة متقنة', 'First mastered skill'), e: t('4 كانون الأول', '4 Dec') },
      { i: 'layers', c: 'var(--primary)', n: t('وحدة كاملة متقنة', 'A whole unit mastered'), p: [1, 6] },
      { i: 'target', c: 'var(--primary)', n: t('10 مهارات ثابتة', '10 proficient skills'), p: [3, 10] }] },
    { cat: t('التذكّر والمراجعة', 'Remembering'), items: [
      { i: 'refresh', c: 'var(--gem)', n: t('3 مراجعات في وقتها', '3 reviews on time'), e: t('8 كانون الأول', '8 Dec') },
      { i: 'refresh', c: 'var(--gem)', n: t('7 مراجعات في وقتها', '7 reviews on time'), p: [3, 7] },
      { i: 'clock', c: 'var(--gem)', n: t('تذكّرتها بعد شهر', 'Recalled after a month'), p: [0, 1] }] },
    { cat: t('إصلاح الأخطاء', 'Fixing mistakes'), items: [
      { i: 'pencil', c: 'var(--secondary)', n: t('أول خطأ مُصلح', 'First mistake fixed'), e: t('3 كانون الأول', '3 Dec') },
      { i: 'pencil', c: 'var(--secondary)', n: t('5 أخطاء مُصلحة', '5 mistakes fixed'), e: t('7 كانون الأول', '7 Dec') },
      { i: 'pencil', c: 'var(--secondary)', n: t('25 خطأ مُصلحًا', '25 mistakes fixed'), p: [7, 25] }] },
    { cat: t('الإيقاع والتركيز', 'Rhythm & focus'), items: [
      { i: 'timer', c: 'var(--xp)', n: t('أول جلسة تركيز', 'First focus session'), e: t('7 كانون الأول', '7 Dec') },
      { i: 'flag', c: 'var(--xp)', n: t('أسبوع من 5 أيام', 'A 5-day week'), p: [3, 5] },
      { i: 'bolt', c: 'var(--xp)', n: t('10 جلسات تركيز', '10 focus sessions'), p: [2, 10] }] },
  ];
  const achScreen = (sheet) => {
    const cats = ACH(), all = cats.flatMap((c) => c.items), earned = all.filter((x) => x.e).length;
    const body = `
      <div class="card" style="display:flex;gap:14px;align-items:center;padding:14px 16px">
        ${badge('trophy', 'var(--xp)', true, 56)}
        <div class="grow"><div class="t-title">${t(`${earned} من ${all.length} إنجازًا`, `${earned} of ${all.length} badges`)}</div>
          <div class="t-label muted" style="margin-top:2px">${t('تُمنح لتعلّم حقيقي فقط، لا لفتح التطبيق.', 'Given for real learning only, never for opening the app.')}</div></div>
      </div>
      ${cats.map((c) => `<div class="section-title" style="margin:20px 0 12px">${c.cat}</div>
        <div class="p75-badges">${c.items.map((x) => `<div class="p75-badge">${badge(x.i, x.c, !!x.e)}
          <div class="bt">${x.n}</div>
          ${x.e ? `<div class="bs">${x.e}</div>` : `<div style="width:64px;margin-top:6px">${progress(Math.round((x.p[0] / x.p[1]) * 100), '', 'var(--onSurfaceVariant)')}</div><div class="bs num" style="font-weight:600">${x.p[0]}/${x.p[1]}</div>`}
        </div>`).join('')}</div>`).join('')}`;
    const overlay = sheet ? `<div class="scrim"></div><div class="sheet" style="text-align:center">
        <div style="display:flex;justify-content:center">${badge('star', 'var(--primary)', true, 96)}</div>
        <div class="t-title-l" style="margin-top:10px">${t('أول مهارة متقنة', 'First mastered skill')}</div>
        <div class="t-label muted" style="margin-top:2px">${t('الجمعة 4 كانون الأول', 'Friday 4 Dec')}</div>
        <div class="card" style="margin-top:14px;text-align:start;padding:12px 14px">
          <div class="row" style="gap:10px">${glyph('mas', 24)}<div class="grow"><div class="t-label-l">${t('تمييز أنواع الأعداد', 'Classify numbers')}</div><div class="t-label muted" style="margin-top:2px">${t('اختبار التخطي: 9 من 10، بلا تلميحات', 'Skip test: 9 of 10, no hints')}</div></div></div>
        </div>
        <div class="row" style="gap:10px;margin-top:10px;text-align:start;padding:0 4px">${badge('layers', 'var(--primary)', false, 44)}<div class="grow"><div class="t-label muted">${t('التالي في هذا المسار', 'Next on this track')}</div><div class="t-label-l">${t('وحدة كاملة متقنة · 1 من 6', 'A whole unit mastered · 1 of 6')}</div></div></div>
        <div style="margin-top:16px">${btn(t('تم', 'Done'), 'primary block')}</div>
      </div>` : '';
    return frame(body, { top: meTop('ach'), nav: 'me', overlay });
  };
  register('SCR-PRG-05', { stage: 'g9', group: 'progress', title: 'Achievements', variants: ['en', 'fs2'], states: { default: () => achScreen(false), 'badge-detail': () => achScreen(true) } });

  /* =====================================================================
     SCR-PRG-06 · Learning days (G9 daily streak) and shields
     ===================================================================== */
  /* December 2026 starts on a Tuesday; the week starts on Saturday → 3 leading blanks */
  const cal = (marks, today) => {
    const lead = 3, cells = [];
    for (let i = 0; i < lead; i++) cells.push('<span></span>');
    for (let d = 1; d <= 31; d++) {
      const m = marks[d] || (d < (marks.joined || 1) ? 'before' : d > today ? 'future' : 'missed');
      const st = {
        done: ['background:var(--primary);color:var(--onPrimary)', icoFill('check', 15)],
        shield: ['background:color-mix(in srgb, var(--gem) 16%, var(--surface));color:var(--gem);box-shadow:inset 0 0 0 1.5px var(--gem)', icoFill('shield', 15)],
        missed: ['background:var(--surface);color:var(--onSurfaceVariant);box-shadow:inset 0 0 0 1.5px var(--outlineVariant)', ico('minus', 15)],
        before: ['color:var(--onSurfaceVariant);opacity:.55', ''],
        future: ['color:var(--onSurface)', ''],
        open: ['background:var(--surface);color:var(--onSurface);box-shadow:inset 0 0 0 2px var(--primary)', ico('clock', 15)],
      }[m];
      cells.push(`<span style="${st[0]};${d === today && m !== 'open' ? 'outline:2px solid var(--onSurface);outline-offset:2px' : ''}"><span class="num">${d}</span>${st[1]}</span>`);
    }
    return `<div class="p75-cal">${DAYS.map(([a, e]) => `<b>${t(a, e)}</b>`).join('')}${cells.join('')}</div>`;
  };
  const calKey = () => `<div class="row fs-wrap" style="gap:14px;margin-top:12px">
      <span class="row t-label muted" style="gap:6px"><span style="width:20px;height:20px;border-radius:6px;display:grid;place-items:center;background:var(--primary);color:var(--onPrimary)">${icoFill('check', 12)}</span>${t('يوم تعلّم', 'Learning day')}</span>
      <span class="row t-label muted" style="gap:6px"><span style="width:20px;height:20px;border-radius:6px;display:grid;place-items:center;color:var(--gem);box-shadow:inset 0 0 0 1.5px var(--gem)">${icoFill('shield', 12)}</span>${t('غطّاه درع', 'Shield')}</span>
      <span class="row t-label muted" style="gap:6px"><span style="width:20px;height:20px;border-radius:6px;display:grid;place-items:center;color:var(--onSurfaceVariant);box-shadow:inset 0 0 0 1.5px var(--outlineVariant)">${ico('minus', 12)}</span>${t('يوم بلا تعلّم', 'No learning')}</span>
      <span class="row t-label muted" style="gap:6px"><span style="width:20px;height:20px;border-radius:6px;outline:2px solid var(--onSurface);outline-offset:-2px"></span>${t('اليوم', 'Today')}</span>
    </div>`;
  const shieldSlot = (used, label) => `<div class="row grow" style="gap:10px;padding:10px 12px;border-radius:14px;min-height:56px;${used ? 'background:var(--surfaceContainer)' : 'background:color-mix(in srgb, var(--gem) 12%, var(--surface));box-shadow:inset 0 0 0 1.5px var(--gem)'}">
      <span style="color:${used ? 'var(--onSurfaceVariant)' : 'var(--gem)'};display:flex">${used ? ico('shield', 26) : icoFill('shield', 26)}</span>
      <div class="grow"><div class="t-label-l">${used ? t('استُخدم', 'Used') : t('جاهز', 'Ready')}</div><div class="t-label muted">${label}</div></div></div>`;
  const streakScreen = ({ n, best, sub, marks, today, shields, note, noteKind = 'info', cta = '', bigLabel }) => frame(`
      <div class="card hero" style="background:var(--surfaceContainer);display:flex;gap:14px;align-items:center;padding:16px 18px">
        <span style="width:72px;height:72px;border-radius:36px;display:grid;place-items:center;background:color-mix(in srgb, var(--streak) 14%, var(--surface));color:var(--streak);flex:none">${icoFill('flame', 40)}</span>
        <div class="grow"><div class="row" style="gap:8px;align-items:baseline">${num(n, 'font-size:var(--s40);font-weight:700;line-height:1.1')}<span class="t-title">${bigLabel || t('أيام متتالية', 'days in a row')}</span></div>
          <div class="t-label muted" style="margin-top:2px">${sub}</div></div>
      </div>
      ${note ? `<div class="card" style="margin-top:12px;display:flex;gap:12px;align-items:flex-start;background:${noteKind === 'shield' ? 'color-mix(in srgb, var(--gem) 12%, var(--surface))' : 'var(--primaryContainer)'};color:${noteKind === 'shield' ? 'var(--onSurface)' : 'var(--onPrimaryContainer)'}">
        <span style="display:flex;color:${noteKind === 'shield' ? 'var(--gem)' : 'inherit'};flex:none;margin-top:2px">${noteKind === 'shield' ? icoFill('shield', 24) : ico(noteKind, 24)}</span>
        <div class="grow">${note}${cta ? `<div style="margin-top:10px">${cta}</div>` : ''}</div></div>` : ''}
      <div class="card raised" style="margin-top:12px;padding:14px">
        <div class="row between fs-wrap" style="margin-bottom:10px"><span class="t-label-l">${t('كانون الأول 2026', 'December 2026')}</span><span class="t-label muted">${t(`الأطول: ${best}`, `Best: ${best}`)}</span></div>
        ${cal(marks, today)}
        ${calKey()}
      </div>
      ${secTitle(t('دروع هذا الشهر', 'Shields this month'), `<span class="t-label muted">${t('مجانية · تُجدَّد 1 كانون الثاني', 'Free · renew 1 Jan')}</span>`)}
      <div class="row fs-col" style="gap:8px;align-items:stretch">${shields.map((s) => shieldSlot(s[0], s[1])).join('')}</div>
      <div class="t-label muted row" style="gap:8px;margin-top:12px;align-items:flex-start">${ico('info', 18)}<span>${t('يوم التعلّم = محطة واحدة أو مراجعة واحدة. الدرع يغطّي اليوم الفائت تلقائيًا، دون شراء ودون رسائل لوم.', 'A learning day = one station or one review. A shield covers a missed day automatically: no buying, no guilt messages.')}</span></div>`,
    { top: topbar({ title: t('أيام التعلّم', 'Learning days') }), nav: 'me' });
  const DEC = { joined: 3, 3: 'done', 4: 'done', 5: 'done', 6: 'shield', 7: 'done' };
  register('SCR-PRG-06', {
    stage: 'g9', group: 'progress', title: 'Learning days & shields', variants: ['en', 'fs2'],
    states: {
      default: () => streakScreen({ n: 5, best: 5, today: 8, marks: { ...DEC, 8: 'done' }, sub: t('تعلّمت اليوم · أيام التعلّم كلها: 5', 'Learned today · all learning days: 5'),
        shields: [[true, t('الأحد 6 كانون الأول', 'Sun 6 Dec')], [false, t('يغطّي يومًا قادمًا', 'Covers a future day')]] }),
      'today-open': () => streakScreen({ n: 5, best: 5, today: 9, marks: { ...DEC, 8: 'done', 9: 'open' }, sub: t('اليوم لم يُحسب بعد · لا عجلة', "Today isn't counted yet · no rush"),
        note: `<div class="t-label-l">${t('مراجعة واحدة تكفي لليوم', 'One review is enough for today')}</div><div class="t-label" style="margin-top:4px;opacity:.9;line-height:1.5">${t('3 دقائق في «القواسم المشتركة». وإن لم يتّسع اليوم، فالدرع الباقي يغطّيه.', '3 minutes on “Common divisors”. And if today gets full, your spare shield covers it.')}</div>`,
        noteKind: 'clock', cta: btn(t('مراجعة 3 دقائق', '3-minute review'), 'primary', 'refresh'),
        shields: [[true, t('الأحد 6 كانون الأول', 'Sun 6 Dec')], [false, t('يغطّي يومًا قادمًا', 'Covers a future day')]] }),
      'shield-used': () => streakScreen({ n: 3, best: 3, today: 7, marks: { ...DEC, 7: 'open' }, sub: t('محفوظة كما هي · لم يضِع شيء', 'Kept as it was · nothing lost'),
        note: `<div class="t-label-l">${t('غطّى درع يوم الأحد', 'A shield covered Sunday')}</div><div class="t-label" style="margin-top:4px;line-height:1.5">${t('الأيام تتعب أحيانًا. سلسلتك محفوظة، وبقي لك درع لهذا الشهر.', 'Some days get busy. Your run is safe, and you still have one shield this month.')}</div>`,
        noteKind: 'shield', shields: [[true, t('الأحد 6 كانون الأول', 'Sun 6 Dec')], [false, t('يغطّي يومًا قادمًا', 'Covers a future day')]] }),
      'fresh-start': () => streakScreen({ n: 14, best: 13, today: 20, bigLabel: t('يوم تعلّم', 'learning days'),
        marks: { joined: 3, 3: 'done', 4: 'done', 5: 'done', 6: 'shield', 7: 'done', 8: 'done', 9: 'done', 10: 'done', 11: 'done', 12: 'done', 13: 'shield', 14: 'done', 15: 'done', 16: 'done', 17: 'done', 20: 'done' },
        sub: t('كلها محفوظة · السلسلة الجديدة: يومها الأول اليوم', 'All kept · new run: day 1 today'),
        note: `<div class="t-label-l">${t('بداية جديدة، والتعلّم كله باقٍ', 'A fresh start, and all your learning stays')}</div><div class="t-label" style="margin-top:4px;line-height:1.5">${t('فات يومان بعد أن استُخدم الدرعان. إتقانك وجواهرك وإنجازاتك لم تتغير.', 'Two days passed after both shields were used. Your mastery, gems and badges are unchanged.')}</div>`,
        noteKind: 'sparkle', shields: [[true, t('الأحد 6 كانون الأول', 'Sun 6 Dec')], [true, t('الأحد 13 كانون الأول', 'Sun 13 Dec')]] }),
    },
  });

  /* =====================================================================
     SCR-PRG-07 · Gems & wallet
     ===================================================================== */
  const R = { lesson: 10, practice: 5, day: 40, week: 120 };
  const meter = (label, v, cap, sub, full) => `<div class="p75-meter">
      <div class="row between"><span class="t-label-l">${label}</span><span class="num" style="font-size:var(--s14)">${v}/${cap}</span></div>
      ${progress(Math.round((v / cap) * 100), 'thick', full ? 'var(--gem)' : 'var(--gem)')}
      <span class="t-label muted">${sub}</span></div>`;
  const rules = () => `<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
      ${[['book', t('درس مكتمل', 'Lesson completed'), `+${R.lesson}`], ['pencil', t('تدريب مكتمل', 'Practice completed'), `+${R.practice}`],
         ['clock', t('سقف اليوم', 'Daily cap'), `${R.day}`], ['flag', t('سقف الأسبوع · سبت–جمعة', 'Weekly cap · Sat–Fri'), `${R.week}`]].map(([i, l, v], k) =>
        `<div class="p75-tile" style="padding:12px;${k < 2 ? '' : 'background:var(--surface);box-shadow:inset 0 0 0 1px var(--outlineVariant)'}"><div class="row" style="gap:8px;color:${k < 2 ? 'var(--gem)' : 'var(--onSurfaceVariant)'}">${k < 2 ? icoFill('gem', 18) : ico(i, 18)}<span class="p75-amt" style="font-size:var(--s22);color:${k < 2 ? 'var(--gem)' : 'var(--onSurface)'}">${v}</span></div><div class="t-label" style="margin-top:4px">${l}</div></div>`).join('')}
    </div>
    <div class="t-label muted row" style="gap:8px;margin-top:8px;align-items:flex-start">${ico('info', 18)}<span>${t('السقف موجود كي لا تصير الجواهر هي الهدف. التعلّم نفسه بلا سقف، والتلميحات لا تكلّف شيئًا.', 'Caps keep gems from becoming the goal. Learning itself has no cap, and hints never cost anything.')}</span></div>`;
  const hRow = (icon, title, sub, amt, tone = 'gem') => `<div class="p75-hrow">
      <span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:${tone === 'zero' ? 'var(--surfaceContainer)' : 'color-mix(in srgb, var(--gem) 14%, var(--surface))'};color:${tone === 'zero' ? 'var(--onSurfaceVariant)' : 'var(--gem)'};flex:none">${ico(icon, 20)}</span>
      <div class="grow"><div class="t-label-l">${title}</div>${sub ? `<div class="t-label muted" style="margin-top:2px">${sub}</div>` : ''}</div>
      <span class="p75-amt" style="color:${tone === 'zero' ? 'var(--onSurfaceVariant)' : 'var(--gem)'}">${amt}</span></div>`;
  const dayHead = (label, total, bal, capped) => `<div class="row between fs-wrap" style="margin-top:16px;padding-bottom:4px;border-bottom:1px solid var(--outlineVariant)">
      <span class="t-label-l">${label}${capped ? ` <span class="chip" style="height:26px;margin-inline-start:6px;background:color-mix(in srgb, var(--gem) 14%, var(--surface));color:var(--onSurface)">${capped}</span>` : ''}</span>
      <span class="t-label muted"><span class="p75-ltr">${total}</span> · ${t('الرصيد', 'balance')} <b class="num" style="color:var(--onSurface)">${bal}</b></span></div>`;
  const P = (n) => t(`تدريب ×${n}`, `Practice ×${n}`);
  const wallet = (k) => {
    const S = {
      default: { bal: 120, today: 30, week: 90, todaySub: t('يمكنك كسب 10 أخرى اليوم', '10 more possible today'), weekSub: t('يبدأ أسبوع جديد السبت', 'New week starts Saturday') },
      'daily-cap': { bal: 130, today: 40, week: 100, todaySub: t('تتجدد غدًا', 'Resets tomorrow'), weekSub: t('بقيت 20 حتى السبت', '20 left until Saturday') },
      'weekly-cap': { bal: 150, today: 5, week: 120, todaySub: t('توقف الكسب بسقف الأسبوع', 'Paused by the weekly cap'), weekSub: t('اكتملت · تتجدد السبت 12 كانون الأول', 'Complete · renews Sat 12 Dec') },
      empty: { bal: 0, today: 0, week: 0, todaySub: t('أول درس يمنح 10', 'Your first lesson gives 10'), weekSub: t('الأسبوع من السبت إلى الجمعة', 'Weeks run Saturday to Friday') },
    }[k];
    const banner = {
      'daily-cap': [t('اكتملت جواهر اليوم: 40 من 40', "Today's gems are complete: 40 of 40"), t('كل ما تحلّه الآن يُحسب كاملًا لإتقانك وأيام تعلّمك. الجواهر تعود غدًا.', 'Everything you solve now still counts fully for mastery and learning days. Gems return tomorrow.')],
      'weekly-cap': [t('اكتملت جواهر هذا الأسبوع: 120 من 120', "This week's gems are complete: 120 of 120"), t('درس اليوم أعطى 5 بدل 10 لأن الأسبوع بلغ سقفه. التعلّم والإتقان مستمران كالعادة، والعدّ يبدأ من جديد السبت.', "Today's lesson gave 5 instead of 10 because the week hit its cap. Learning and mastery go on as usual; counting restarts Saturday.")],
    }[k];
    const history = {
      default: `${dayHead(t('اليوم · الثلاثاء 8', 'Today · Tue 8'), '+30', 120)}
          ${hRow('book', t('درس · الكسور المختزلة', 'Lesson · Reduced fractions'), t('الدرس 3', 'Lesson 3'), '+10')}
          ${hRow('pencil', P(4), t('الكسور المختزلة، القواسم المشتركة', 'Reduced fractions, Common divisors'), '+20')}
        ${dayHead(t('الاثنين 7', 'Mon 7'), '+40', 90, t('سقف اليوم', 'Daily cap'))}
          ${hRow('book', t('درسان · القواسم المشتركة', '2 lessons · Common divisors'), '', '+20')}
          ${hRow('pencil', P(4), '', '+20')}
          ${hRow('pencil', t('تدريب إضافي', 'Extra practice'), t('بعد سقف اليوم · حُسب لإتقانك', 'After the daily cap · counted for mastery'), '0', 'zero')}
        ${dayHead(t('الأحد 6', 'Sun 6'), t('لا نشاط', 'No activity'), 50)}
          ${hRow('shield', t('يوم غطّاه درع', 'Covered by a shield'), t('لا يُخصم شيء من الجواهر', 'Nothing is taken from your gems'), '0', 'zero')}
        ${dayHead(t('السبت 5', 'Sat 5'), '+20', 50)}
          ${hRow('book', t('درس · القواسم المشتركة', 'Lesson · Common divisors'), '', '+10')}
          ${hRow('pencil', P(2), '', '+10')}`,
      'daily-cap': `${dayHead(t('اليوم · الثلاثاء 8', 'Today · Tue 8'), '+40', 130, t('سقف اليوم', 'Daily cap'))}
          ${hRow('pencil', t('تدريب · مقارنة الكسور', 'Practice · Comparing fractions'), t('بعد سقف اليوم · حُسب لإتقانك', 'After the daily cap · counted for mastery'), '0', 'zero')}
          ${hRow('pencil', P(4), '', '+20')}
          ${hRow('book', t('درسان · الكسور المختزلة', '2 lessons · Reduced fractions'), t('الدرسان 3 و4', 'Lessons 3 and 4'), '+20')}
        ${dayHead(t('الاثنين 7', 'Mon 7'), '+40', 90, t('سقف اليوم', 'Daily cap'))}
          ${hRow('book', t('درسان · القواسم المشتركة', '2 lessons · Common divisors'), '', '+20')}
          ${hRow('pencil', P(4), '', '+20')}`,
      'weekly-cap': `${dayHead(t('اليوم · الخميس 10', 'Today · Thu 10'), '+5', 150, t('سقف الأسبوع', 'Weekly cap'))}
          ${hRow('pencil', t('تدريب · مقارنة الكسور', 'Practice · Comparing fractions'), t('بعد سقف الأسبوع · حُسب لإتقانك', 'After the weekly cap · counted for mastery'), '0', 'zero')}
          ${hRow('book', t('درس · الجذر التربيعي', 'Lesson · Square roots'), t('5 من 10: بقي 5 فقط حتى السقف', '5 of 10: only 5 were left under the cap'), '+5')}
        ${dayHead(t('الأربعاء 9', 'Wed 9'), '+25', 145)}
          ${hRow('book', t('درس · مقارنة الكسور', 'Lesson · Comparing fractions'), '', '+10')}
          ${hRow('pencil', P(3), '', '+15')}
        ${dayHead(t('السبت 5 – الثلاثاء 8', 'Sat 5 – Tue 8'), '+90', 120)}`,
      empty: `<div style="text-align:center;padding:18px 12px 6px">
          <div style="display:flex;justify-content:center;color:var(--gem)">${ico('gem', 40)}</div>
          <div class="t-label-l" style="margin-top:8px">${t('لا حركات بعد', 'No activity yet')}</div>
          <div class="t-label muted" style="margin-top:4px">${t('كل جوهرة تكسبها تظهر هنا مع سببها.', 'Every gem you earn shows up here with its reason.')}</div></div>`,
    }[k];
    return frame(`
      <div class="card hero" style="background:var(--surfaceContainer);padding:16px 18px;position:relative;overflow:hidden">
        <div class="row" style="gap:14px">
          <span style="width:64px;height:64px;border-radius:20px;display:grid;place-items:center;background:color-mix(in srgb, var(--gem) 16%, var(--surface));color:var(--gem);flex:none">${icoFill('gem', 34)}</span>
          <div class="grow"><div class="row" style="gap:8px;align-items:baseline">${num(S.bal, 'font-size:var(--s40);font-weight:700;line-height:1.1')}<span class="t-title">${t('جوهرة', 'gems')}</span></div>
            <div class="t-label muted" style="margin-top:2px">${t('للتخصيص فقط: رفيقك ومسارك. لا تشتري محتوى ولا إجابات.', 'Only for customizing your companion and path. Never content or answers.')}</div></div>
        </div>
        <div class="row fs-col" style="gap:16px;margin-top:16px;align-items:stretch">${meter(t('اليوم', 'Today'), S.today, R.day, S.todaySub)}${meter(t('هذا الأسبوع', 'This week'), S.week, R.week, S.weekSub)}</div>
      </div>
      ${banner ? `<div class="card" style="margin-top:12px;display:flex;gap:12px;align-items:flex-start;background:var(--primaryContainer);color:var(--onPrimaryContainer)">
        <span style="display:flex;flex:none;margin-top:2px">${icoFill('check', 22)}</span>
        <div class="grow"><div class="t-label-l">${banner[0]}</div><div class="t-label" style="margin-top:4px;line-height:1.5">${banner[1]}</div></div></div>` : ''}
      ${(() => { const R1 = `${secTitle(t('كيف تُكسب', 'How gems are earned'))}${rules()}`, H1 = `${secTitle(t('السجل', 'History'), k === 'empty' ? '' : link(t('الكل', 'All')))}<div class="card" style="padding:0 14px 6px">${history}</div>`; return k === 'empty' ? R1 + H1 : H1 + R1; })()}
      ${k === 'empty' ? `<div style="margin-top:12px">${btn(t('ابدأ أول درس', 'Start the first lesson'), 'primary block', 'play')}</div>` : ''}`,
      { top: topbar({ title: t('الجواهر', 'Gems'), actions: `<span class="btn text" style="gap:6px">${ico('sparkle', 18)}${t('التخصيص', 'Customize')}</span>` }), nav: 'me' });
  };
  register('SCR-PRG-07', { stage: 'g9', group: 'progress', title: 'Gems & wallet', variants: ['en', 'fs2'],
    states: { default: () => wallet('default'), 'daily-cap': () => wallet('daily-cap'), 'weekly-cap': () => wallet('weekly-cap'), empty: () => wallet('empty') } });

  /* =====================================================================
     SCR-PRG-09 · Mastery moment (full-screen; static under reduce-motion)
     ===================================================================== */
  const SYM = ['+', '×', '÷', '√', 'π', '=', '∞', '%', '+', '×', 'π', '√', '=', '÷'];
  const CC = ['var(--tertiary)', 'var(--onPrimary)', 'var(--secondaryContainer)', 'var(--primaryContainer)'];
  const confetti = () => SYM.map((s, i) => {
    const x = (i * 53 + 17) % 360 + 8, y = ((i * 37) % 210) + 64, rot = ((i * 47) % 60) - 30;
    return `<span class="p75-conf" style="position:absolute;left:${x}px;top:${y}px;animation-delay:${(i % 5) * 70}ms;font:600 ${18 + (i % 3) * 6}px var(--font-math);color:${CC[i % CC.length]};opacity:.9;transform:rotate(${rot}deg)" aria-hidden="true">${s}</span>`;
  }).join('');
  const rays = () => `<svg width="300" height="300" viewBox="0 0 300 300" style="position:absolute;left:50%;top:50%;margin:-150px 0 0 -150px" aria-hidden="true">${Array.from({ length: 16 }, (_, i) => { const a = (i * Math.PI) / 8; return `<line x1="${150 + 92 * Math.cos(a)}" y1="${150 + 92 * Math.sin(a)}" x2="${150 + (i % 2 ? 100 : 112) * Math.cos(a)}" y2="${150 + (i % 2 ? 100 : 112) * Math.sin(a)}" stroke="var(--onPrimary)" stroke-opacity=".35" stroke-width="3" stroke-linecap="round"/>`; }).join('')}</svg>`;
  const medal = (rm) => `<div style="position:relative;width:240px;height:236px;margin:0 auto">
      ${rm ? '' : rays()}
      <div class="p75-medal" style="position:absolute;left:50%;top:50%;margin:-80px 0 0 -80px;width:160px;height:160px">
        <svg width="160" height="160" style="position:absolute;inset:0"><polygon points="${starPts(80, 80, 74)}" fill="var(--tertiary)" stroke="var(--tertiary)" stroke-width="8" stroke-linejoin="round"/><polygon points="${starPts(80, 80, 60)}" fill="none" stroke="var(--primary)" stroke-opacity=".35" stroke-width="2" stroke-linejoin="round"/><circle cx="80" cy="80" r="40" fill="var(--primary)"/></svg>
        <span style="position:absolute;inset:0;display:grid;place-items:center;color:var(--onPrimary)">${icoFill('check', 44)}</span>
      </div>
    </div>`;
  const moment = (rm) => {
    const ov = `<div class="p75-cele ${rm ? 'p75-rm' : ''}" style="position:absolute;inset:0;z-index:30;background:var(--primary);color:var(--onPrimary);display:flex;flex-direction:column;overflow:hidden">
      ${K.statusbar().replace('class="statusbar"', 'class="statusbar" style="color:var(--onPrimary)"')}
      <div class="grid-paper" style="position:absolute;inset:0;opacity:.08"></div>
      ${rm ? '' : confetti()}
      <div class="row between" style="position:relative;padding:4px 12px"><span class="iconbtn" style="color:var(--onPrimary)" aria-label="${t('إغلاق', 'Close')}">${ico('x', 24)}</span>
        ${rm ? `<span class="chip" style="background:color-mix(in srgb, var(--onPrimary) 16%, transparent);color:var(--onPrimary)">${ico('pause', 16)}${t('حركة مخفّفة', 'Reduced motion')}</span>` : ''}</div>
      <div style="position:relative;flex:1;display:flex;flex-direction:column;padding:0 20px 20px">
        <div style="flex:1"></div>
        <div class="fs-shrink" style="position:relative">${medal(rm)}
          <div class="fs-hide" style="position:absolute;bottom:-8px;${AR ? 'left' : 'right'}:-6px">${companion('lama', 'celebration', 128)}</div></div>
        <div class="p75-up" style="text-align:center;margin-top:6px">
          <div class="t-label" style="opacity:.85;font-weight:600">${t('مهارة متقنة', 'Skill mastered')}</div>
          <div class="t-headline" style="margin-top:2px">${t('حساب القاسم المشترك الأكبر', 'Computing the GCD')}</div>
        </div>
        <div class="p75-up" style="margin-top:14px;background:var(--surface);color:var(--onSurface);border-radius:20px;padding:6px 14px">
          <div class="t-label muted" style="padding-top:8px;font-weight:600">${t('ما الذي أثبتها', 'What proved it')}</div>
          ${[[t('6 من آخر 6 إجابات صحيحة، بلا تلميح', '6 of your last 6 right, no hints')], [t('صحيحة من أول مرة في يومين مختلفين', 'Right first try on 2 different days')], [t('اختبار الوحدة: 13 من 15', 'Unit test: 13 of 15')]].map(([l]) =>
            `<div class="row" style="gap:10px;min-height:40px"><span style="width:24px;height:24px;border-radius:12px;display:grid;place-items:center;background:var(--correctContainer);color:var(--correct);flex:none">${icoFill('check', 14)}</span><span class="t-label-l" style="font-weight:500">${l}</span></div>`).join('')}
          <div class="row" style="gap:10px;padding:10px 0 8px;border-top:1px solid var(--gridLine);margin-top:4px">
            <span style="width:40px;height:40px;flex:none;display:grid;place-items:center"><svg width="40" height="40"><polygon points="${starPts(20, 20, 17)}" fill="none" stroke="var(--xp)" stroke-width="2.5" stroke-linejoin="round"/><polygon points="${starPts(20, 20, 8)}" fill="var(--xp)"/></svg></span>
            <div class="grow"><div class="t-label-l">${t('زخرفة جديدة لمسارك', 'A new ornament for your path')}</div><div class="t-label muted">${t('تظهر عند هذه المحطة', 'Shown at this station')}</div></div>
          </div>
        </div>
        <div style="flex:1"></div>
        <div class="row fs-colr" style="gap:10px;margin-top:14px">
          ${btn(t('خريطة الإتقان', 'Mastery map'), 'outline').replace('class="btn outline', 'style="color:var(--onPrimary);box-shadow:inset 0 0 0 1.5px var(--onPrimary)" class="btn outline')}
          ${btn(t('متابعة', 'Continue'), 'primary grow').replace('class="btn primary grow', 'style="background:var(--onPrimary);color:var(--primary)" class="btn primary grow')}
        </div>
      </div>
      <div class="gesture" style="position:relative;color:var(--onPrimary)"></div>
    </div>`;
    return frame('', { overlay: ov, noStatus: true });
  };
  /* smaller moment: Familiar → Proficient, as a dialog over the station summary context */
  const levelUp = () => frame(mapScreenBody(), {
    top: topbar({ title: t('خريطة الإتقان', 'Mastery map') }), nav: 'me',
    /* the earned moment: a solid scrim, and the new level shown large on the notebook grid that runs through the app */
    overlay: `<div class="scrim" style="background:rgba(8,14,18,.62)"></div><div class="dialog p75-cele" style="text-align:center;padding:0 0 20px;overflow:hidden">
        <div class="p75-medal" style="position:relative;display:flex;justify-content:center;align-items:center;gap:14px;padding:22px 0 18px;background:var(--primaryContainer)">
          <div class="grid-paper" style="position:absolute;inset:0;opacity:.5"></div>
          <span style="position:relative;display:flex;opacity:.75">${glyph('fam', 40)}</span><span style="position:relative;color:var(--onPrimaryContainer);display:flex">${ico(AR ? 'chevL' : 'chevR', 24)}</span>
          <span style="position:relative;width:96px;height:96px;border-radius:50%;display:grid;place-items:center;background:var(--surface);box-shadow:0 0 0 6px color-mix(in srgb, var(--primary) 30%, transparent)">${glyph('pro', 64)}</span></div>
        <div style="padding:0 22px">
        <div class="t-label" style="margin-top:12px;color:var(--primary);font-weight:600">${t('ترقية مستوى', 'Level up')}</div>
        <div class="t-title-l" style="margin-top:2px">${t('«اختزال كسر» صارت ثابتة', '“Reduce a fraction” is now proficient')}</div>
        <div class="t-body muted" style="margin-top:6px">${t('5 من آخر 6 صحيحة، ومن أول مرة في يومين مختلفين.', '5 of your last 6 right, first try on 2 different days.')}</div>
        <div class="t-label" style="margin-top:12px;padding:10px 12px;border-radius:14px;background:var(--surfaceContainer);text-align:start">${t('التالي: اختبار الوحدة يحوّلها إلى «متقنة».', 'Next: the unit test turns it into “mastered”.')}</div>
        <div style="margin-top:16px">${btn(t('رائع، متابعة', 'Great, continue'), 'primary block')}</div>
      </div></div>`,
  });
  function mapScreenBody() {
    const u1 = UNITS({ s4: ['pro'] })[0];
    return `<div class="card raised" style="padding:0 14px;margin-top:8px">${u1.skills.map((x) => `<div class="p75-sk">${glyph(x[2], 30)}<div class="grow"><div class="t-label-l">${x[1]}</div><div class="t-label muted">${lvName(x[2])}</div></div></div>`).join('')}</div>`;
  }
  register('SCR-PRG-09', { stage: 'g9', group: 'progress', title: 'Mastery moment', variants: ['en', 'fs2'],
    states: { mastery: () => moment(false), 'reduced-motion': () => moment(true), 'level-up': levelUp } });
})();
