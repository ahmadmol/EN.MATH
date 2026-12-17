/* EN.MATH L3 · assessment (SCR-ASM-*): quiz, unit test, test-out, BAC mock exams, mark-scheme report, self-marking.
   Rules: no feedback until the end, no hints during tests, tools locked, mock-exam score is an ESTIMATE (D-011),
   unit test ≥ 80% → MASTERED, test-out ≥ 90% once per 24 h. No hearts, no leaderboards. */
(function () {
  const { t, T, ui, ic, M, MB } = EM;
  const A = (ar, en) => ({ ar, en });
  /** 3D art from js/art-ill.js, with a fallback while it is absent */
  const hasArt = (n) => !!(window.EMA && EMA.I && EMA.I[n]);
  const ART = (name, size, fb, tile = '') => (hasArt(name) ? EMA.ill(name, { size }) : fb ? `<span class="itile ${tile} as-fb" style="width:${Math.round(size * 0.62)}px;height:${Math.round(size * 0.62)}px">${ic(fb, size >= 80 ? 's32' : 's24')}</span>` : '');
  /** counters on result screens count up once; off under reduced motion */
  const countUp = (root) => {
    if (EM.st.motion === 'reduced' || EM.st.static) return;
    root.querySelectorAll('[data-count]').forEach((el) => {
      const to = +el.dataset.count, t0 = performance.now() + 180, dur = 900;
      if (!isFinite(to) || !to) return;
      el.textContent = '0';
      const step = (now) => { const k = Math.min(1, Math.max(0, (now - t0) / dur)); el.textContent = String(Math.round(to * (1 - Math.pow(1 - k, 3)))); if (k < 1 && el.isConnected) requestAnimationFrame(step); };
      requestAnimationFrame(step);
    });
  };
  const cnt = (v) => `<span class="num" data-count="${v}">${v}</span>`;
  EMI.add('grid', '<rect x="4" y="4" width="7" height="7" rx="2"/><rect x="13" y="4" width="7" height="7" rx="2"/><rect x="4" y="13" width="7" height="7" rx="2"/><rect x="13" y="13" width="7" height="7" rx="2"/>');
  EMI.add('paper', EMI.P('M7 3.5h7l4 4V20a.5.5 0 0 1-.5.5h-10A.5.5 0 0 1 6 20V4a.5.5 0 0 1 .5-.5zM14 3.5V8h4M9 12h6M9 15.5h6'));

  EM.css(`
  .as-pg { display:flex; flex-direction:column; gap:6px; padding: 0 var(--s2); }
  .as-pg b { font-size: var(--t-label-s); white-space: nowrap; }
  .as-lockn { display:inline-flex; align-items:center; gap:4px; font-size: var(--t-micro); font-weight:600; color: var(--ink-3); }
  .as-rt .ibtn[aria-pressed="true"] { background: var(--acc-cont); color: var(--on-acc-cont); }
  .as-pane { padding-bottom: var(--s6); animation: fade-up var(--d-md) var(--e-dec) both; }
  .as-rf .row { gap: var(--s2); }
  .as-rf .as-prev { width: 56px; padding: 0; flex: none; }
  .as-kpbar { display:flex; align-items:center; gap: var(--s3); padding: 4px var(--s2) 4px var(--gutter); background: var(--surface-2); border-top: 1px solid var(--line); }
  .as-kpbox .kp { border-top: 0; }
  .as-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding: var(--s3) var(--gutter) var(--s2); }
  .as-hero h1 { font: 600 var(--t-h1)/1.3 var(--f-display); text-wrap: balance; }
  .as-meta { display:flex; gap: var(--s2); flex-wrap: wrap; justify-content: center; }
  .as-rules { display:flex; flex-direction:column; gap: var(--s4); padding: 0 var(--gutter); }
  .as-rule { display:flex; gap: var(--s3); align-items:flex-start; }
  .as-rule b { display:block; font-weight:600; font-size: var(--t-body-s); line-height:1.4; }
  .as-rule small { display:block; color: var(--ink-2); font-size: var(--t-label-s); line-height:1.5; margin-top:2px; }
  .as-strip { padding: var(--s2) var(--gutter) var(--s1); }
  .as-strip.qpal button { aspect-ratio: auto; height: 40px; min-height: 40px; }
  .as-strip.qpal button.cur { background: var(--pri); color: var(--on-pri); border-color: var(--pri); }
  .as-part { margin-top: var(--s5); padding-top: var(--s4); border-top: 1px dashed var(--line-2); }
  .as-ph { display:flex; gap: var(--s3); align-items:flex-start; margin-bottom: var(--s3); }
  .as-pk { width:30px; height:30px; border-radius:9px; background: var(--pri-soft); color: var(--pri); display:grid; place-items:center; font-weight:700; flex:none; font-size: var(--t-label-s); }
  .as-ph .tag { flex: none; }
  .as-top-banner { margin: var(--s2) var(--gutter) 0; }
  .as-legend { display:flex; gap: var(--s4); flex-wrap: wrap; font-size: var(--t-micro); color: var(--ink-2); margin-top: var(--s3); }
  .as-legend i { display:inline-block; width:14px; height:14px; border-radius:4px; border:1.5px solid var(--line-2); vertical-align:-3px; margin-inline-end:6px; }
  .as-legend i.ans { background: var(--pri-cont); border-color: transparent; }
  .as-legend i.flag { background: var(--acc); border-color: transparent; border-radius: 50%; width:10px; height:10px; vertical-align:-1px; }
  .as-sheet .qpal { margin-top: var(--s4); }
  .as-score { display:flex; flex-direction:column; align-items:center; }
  .as-score b { font: 600 1.75rem/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .as-score small { font-size: var(--t-micro); color: var(--ink-2); margin-top: 4px; }
  .as-qrow .li { min-height: 56px; }
  .as-mbar { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4); }
  .as-mbar + .as-mbar { border-top: 1px solid var(--line); }
  .as-mbar .tx { width: 42%; min-width: 0; font-size: var(--t-label-s); font-weight: 600; line-height: 1.35; }
  .as-mbar .tx small { display:block; font-weight: 500; color: var(--ink-3); font-size: var(--t-micro); }
  .as-mbar .bar { flex: 1; }
  .as-mbar .num { width: 50px; text-align: end; font-size: var(--t-label-s); font-weight: 600; }
  .as-lost { display:flex; gap: var(--s3); align-items:flex-start; }
  .as-lost .tag { flex:none; }
  .as-lost p { font-size: var(--t-body-s); line-height:1.6; }
  .as-lost .m { font-size: 1.05em; }
  .as-est { display:inline-flex; align-items:center; gap:4px; font-size: var(--t-micro); font-weight:600; color: var(--ink-2); background: var(--surface-2); border-radius: var(--r-full); padding: 3px 10px; }
  .next .as-est { background: color-mix(in srgb, var(--on-pri) 16%, transparent); color: var(--on-pri); }
  .as-trend { width:100%; height:auto; overflow: visible; }
  .as-trend .ln { fill:none; stroke: var(--pri); stroke-width: 2.5; stroke-linecap: round; stroke-linejoin: round; stroke-dasharray: 1; animation: draw .9s var(--e-std) both; }
  .as-trend .gl { stroke: var(--line); stroke-dasharray: 2 4; }
  .as-trend .dt { fill: var(--surface); stroke: var(--pri); stroke-width: 2.5; }
  .as-trend .v { font: 600 11px var(--f-latin); fill: var(--ink-2); }
  .as-trend .l { font: 500 10.5px var(--f-body); fill: var(--ink-3); }
  .as-scheme .li { cursor: pointer; }
  .as-scheme .li .check { margin-inline-start: 2px; }
  .as-scheme .li .tag { flex:none; }
  .as-tot { display:flex; align-items:center; gap: var(--s3); }
  .as-tot .as-big { font: 600 2rem/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .as-cd { font: 600 2.25rem/1 var(--f-latin); font-variant-numeric: tabular-nums; letter-spacing: .02em; direction: ltr; }
  .as-hcard { display:block; width:100%; text-align:start; }
  `);

  /* ── L3.3 premium layer: art-led intros, calm runners, animated results ── */
  EM.css(`
  .as-fb { border-radius:30%; }
  .as-hart { position:relative; display:flex; align-items:flex-end; justify-content:center; min-height:112px; padding-top:var(--s2); }
  .as-hart::before { content:''; position:absolute; inset:10% 8% -4%; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 20%, transparent), transparent); }
  .as-hart > * { position:relative; }
  .as-hart > .art:not(.ch) { filter: drop-shadow(0 14px 16px rgb(0 0 0 / .14)); animation: as-pop .6s var(--e-spring2) both; }
  .as-hart > .ch { margin-inline-end:-18px; }
  .as-meta .tag { height:30px; padding:0 12px; border-radius:var(--r-full); background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl); font-size:var(--t-label-s); color:var(--ink-2); }
  .as-rules { margin:0 var(--gutter); padding:var(--s4); gap:var(--s3); background:var(--surface); border:1px solid var(--line); border-radius:var(--r-lg); box-shadow: var(--hl), var(--e1); }
  .as-rule + .as-rule { padding-top:var(--s3); border-top:1px solid var(--line); }
  .as-covers { margin:0 var(--gutter); padding:var(--s3) var(--s4); background:var(--surface); border:1px solid var(--line); border-radius:var(--r-lg); box-shadow: var(--hl), var(--e1); }
  .as-cd { font-size:2.6rem; margin-top:var(--s1); padding:var(--s2) var(--s5); border-radius:var(--r-lg); background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  /* runners: calm, minimal chrome, a clear timer */
  .as-pg .bar { height:6px; border-radius:6px; }
  .as-pg .bar > i { background: linear-gradient(90deg, color-mix(in srgb, var(--pri) 75%, var(--surface)), var(--pri)); }
  [dir=rtl] .as-pg .bar > i { background: linear-gradient(270deg, color-mix(in srgb, var(--pri) 75%, var(--surface)), var(--pri)); }
  .as-rt .timer { height:40px; padding:0 14px; font-size:1rem; background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); letter-spacing:.02em; }
  .as-rt .timer.warn { background:var(--acc-cont); border-color:transparent; animation: as-beat 1.6s var(--e-soft) 2; }
  .as-tbar { height:3px; margin:var(--s2) var(--gutter) 0; border-radius:2px; background:var(--surface-3); overflow:hidden; }
  .as-tbar i { display:block; height:100%; border-radius:inherit; background: color-mix(in srgb, var(--pri) 70%, transparent); transition: width 1s linear; }
  .as-tbar.warn i { background:var(--acc); }
  .as-strip.qpal button { border-radius:10px; transition: background var(--d-sm), border-color var(--d-sm); }
  .player .as-pane .q-math { box-shadow: var(--hl), var(--e1); border-radius:var(--r-lg); }
  .as-part { border-top-style:solid; border-top-color:var(--line); }
  /* results */
  .as-rhero { display:flex; flex-direction:column; align-items:center; text-align:center; gap:var(--s3); padding:var(--s3) var(--gutter) var(--s2); }
  .as-rhero h1 { animation: as-rise var(--d-lg) var(--e-dec) .12s both; text-wrap:balance; }
  .as-rhero > p { animation: as-rise var(--d-lg) var(--e-dec) .2s both; }
  .as-rvis { position:relative; display:flex; align-items:flex-end; justify-content:center; padding-top:var(--s2); }
  .as-rvis::before { content:''; position:absolute; inset:0 -6% -8%; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 18%, transparent), transparent); }
  .as-rvis > * { position:relative; }
  .as-rvis .ch { margin-inline-end:-14px; z-index:1; }
  .as-rvis .ch:only-child { margin-inline-end:0; }
  .as-rvis .ring .val { filter: drop-shadow(0 0 5px color-mix(in srgb, var(--pri) 45%, transparent)); }
  .as-rvis .ring.ok .val { filter: drop-shadow(0 0 5px color-mix(in srgb, var(--ok) 45%, transparent)); }
  .as-rvis .ring .trk { stroke: color-mix(in srgb, var(--pri) 12%, var(--surface-3)); }
  .as-rvis .medal-art { filter: drop-shadow(0 16px 18px rgb(0 0 0 / .16)); animation: as-pop .7s var(--e-spring2) .1s both; }
  .as-badge { position:absolute; top:-8px; inset-inline-end:-18px; filter: drop-shadow(0 8px 10px rgb(0 0 0 / .18)); animation: as-pop .6s var(--e-spring2) .55s both; }
  .as-dots { display:flex; gap:6px; justify-content:center; flex-wrap:wrap; max-width:280px; }
  .as-dots i { width:22px; height:8px; border-radius:4px; background:var(--surface-3); animation: as-pop .35s var(--e-spring2) both; animation-delay: calc(var(--i) * 55ms + 300ms); }
  .as-dots i.ok { background:var(--ok); } .as-dots i.bad, .as-dots i.form { background:var(--bad); opacity:.75; } .as-dots i.none { background:var(--line-2); }
  .as-stats > div { box-shadow: var(--hl), var(--e1); animation: as-rise var(--d-lg) var(--e-dec) .25s both; }
  .as-stats > div:nth-child(2) { animation-delay:.33s; } .as-stats > div:nth-child(3) { animation-delay:.41s; }
  .as-anim .bar > i { animation: as-grow 1s var(--e-std) .25s both; transform-origin: left; }
  [dir=rtl] .as-anim .bar > i { transform-origin: right; }
  .as-pass { position:relative; width:100%; max-width:300px; }
  .as-pass .bar { height:10px; border-radius:10px; }
  .as-pass .as-mk { position:absolute; top:-4px; width:2px; height:18px; border-radius:1px; background:var(--ink-2); inset-inline-start: var(--at); }
  .as-lead { width:44px; height:44px; display:grid; place-items:center; flex:none; }
  .as-hcard { width: calc(100% - 2 * var(--gutter)); padding-inline-end: var(--s5); }
  .as-hcard .as-hart2 { position:absolute; top:6px; inset-inline-end:2px; pointer-events:none; z-index:-1; filter: drop-shadow(0 12px 14px rgb(0 0 0 / .22)); }
  .as-hcard h2, .as-hcard p { max-width: calc(100% - 96px); }
  .as-trend .ar { stroke:none; fill: color-mix(in srgb, var(--pri) 12%, transparent); animation: as-fade .9s var(--e-std) .35s both; }
  .as-trend .dt { transform-box: fill-box; transform-origin:center; animation: as-pop .4s var(--e-spring2) both; animation-delay: calc(var(--i) * 110ms + .45s); }
  .as-trend .dt.last { fill:var(--pri); stroke:var(--surface); stroke-width:3; }
  .as-parts { display:grid; grid-template-columns: repeat(3, 1fr); gap:var(--s2); padding:0 var(--gutter); }
  .as-pt { display:flex; flex-direction:column; align-items:center; gap:6px; padding:var(--s3) var(--s2); border-radius:var(--r-md); background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); text-align:center; min-width:0; }
  .as-pt b { font-size:var(--t-micro); font-weight:700; color:var(--ink-2); }
  .as-pt small { font-size:var(--t-micro); color:var(--ink-3); line-height:1.35; display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden; }
  .as-sw { display:grid; grid-template-columns: 1fr 1fr; gap:var(--s2); padding:0 var(--gutter); }
  .as-sw > div { border-radius:var(--r-md); padding:var(--s3); display:flex; flex-direction:column; gap:var(--s2); min-width:0; }
  .as-sw .s { background:var(--ok-cont); color:var(--on-ok-cont); } .as-sw .w { background:var(--acc-cont); color:var(--on-acc-cont); }
  .as-sw h3 { display:flex; align-items:center; gap:6px; font-size:var(--t-label-s); font-weight:700; }
  .as-sw ul { list-style:none; display:flex; flex-direction:column; gap:6px; margin:0; padding:0; }
  .as-sw li { display:flex; align-items:center; justify-content:space-between; gap:6px; font-size:var(--t-label-s); line-height:1.35; }
  .as-sw li .num { font-weight:700; flex:none; }
  .as-tip { display:flex; align-items:center; gap:var(--s3); margin:var(--s3) var(--gutter) 0; padding:var(--s3) var(--s4); border-radius:var(--r-md); background:var(--pri-soft); }
  .as-tip b { display:block; font-weight:600; font-size:var(--t-body-s); }
  .as-tip small { display:block; color:var(--ink-2); font-size:var(--t-label-s); margin-top:2px; }
  .as-tip .art, .as-tip .as-fb { flex:none; }
  .as-mbar .bar { height:8px; }
  .as-msh { display:flex; align-items:center; gap:var(--s3); }
  .as-msh .art, .as-msh .as-fb { flex:none; }
  .as-tot .bar { margin-top:var(--s2); height:6px; }
  @keyframes as-pop { 0% { transform: scale(.5); opacity:0 } 100% { transform:none; opacity:1 } }
  @keyframes as-rise { from { opacity:0; transform: translateY(12px) } }
  @keyframes as-grow { from { transform: scaleX(0) } }
  @keyframes as-fade { from { opacity:0 } }
  @keyframes as-beat { 0%,100% { transform:none } 50% { transform: scale(1.05) } }
  [data-stage=bac] .as-badge, [data-stage=bac] .as-rvis .medal-art, [data-stage=bac] .as-hart > .art { animation-timing-function: var(--e-dec); }
  [data-motion=reduced] .as-hart > .art, [data-motion=reduced] .as-rhero h1, [data-motion=reduced] .as-rhero > p, [data-motion=reduced] .as-rvis .medal-art, [data-motion=reduced] .as-badge, [data-motion=reduced] .as-dots i, [data-motion=reduced] .as-stats > div, [data-motion=reduced] .as-anim .bar > i, [data-motion=reduced] .as-trend .ar, [data-motion=reduced] .as-trend .dt, [data-motion=reduced] .as-rt .timer.warn { animation:none !important; }
  @media (prefers-reduced-motion: reduce) { .as-hart > .art, .as-rhero h1, .as-rhero > p, .as-rvis .medal-art, .as-badge, .as-dots i, .as-stats > div, .as-anim .bar > i, .as-trend .ar, .as-trend .dt, .as-rt .timer.warn { animation:none !important; } }
  @media (max-width: 359px) { .as-hcard h2, .as-hcard p { max-width: calc(100% - 72px); } .as-parts { gap:6px; } .as-sw { grid-template-columns: 1fr; } }
  `);

  /* ═══════════ fixtures ═══════════ */
  const SKILL = {
    g9: { choice: A('اختزال الكسور', 'Reducing fractions'), input: A('الكسور العشرية', 'Decimals as fractions'), tf: A('الجذر التربيعي', 'Square roots'), blanks: A('المتطابقات الشهيرة', 'Notable identities'), order: A('حل المعادلات', 'Solving equations'), match: A('الكسور المتكافئة', 'Equivalent fractions'), finderr: A('نقل الحدود', 'Moving terms'), strategy: A('معادلات الدرجة الثانية', 'Quadratic equations'), categorize: A('الأعداد العادية', 'Rational numbers'), numline: A('الكسور على المستقيم', 'Fractions on a line'), plot: A('الإحداثيات', 'Coordinates'), graph: A('معادلة مستقيم', 'Equation of a line'), fraction: A('نموذج الكسر', 'Fraction models'), balance: A('المعادلات الخطية', 'Linear equations'), steps: A('خطوات الحل', 'Solution steps'), construct: A('محور قطعة مستقيمة', 'Perpendicular bisector'), table: A('جدول الإشارات', 'Sign tables'), multi: A('دراسة تابع', 'Function study') },
    bac: { input: A('عدم التعيين 0/0', 'Indeterminate 0/0'), choice: A('تحليل البسط والمقام', 'Factoring limits'), tf: A('قواعد الاشتقاق', 'Derivative rules'), finderr: A('الاختصار', 'Cancelling'), order: A('خطوات دراسة التابع', 'Function-study steps'), match: A('مشتقات التوابع المألوفة', 'Standard derivatives'), strategy: A('الضرب بالمرافق', 'Conjugates'), categorize: A('حالات عدم التعيين', 'Indeterminate forms'), numline: A('التابع الأسي', 'Exponential function'), plot: A('القيم الحدية', 'Extreme values'), graph: A('التوابع التربيعية', 'Quadratic functions'), steps: A('حساب النهايات', 'Computing limits'), table: A('إشارة المشتق', 'Sign of the derivative'), multi: A('دراسة تابع', 'Function study') },
  };
  const skillOf = (k) => SKILL[EM.st.stage][k] || SKILL.g9[k] || A(k, k);
  const SETS = {
    quiz: { g9: ['choice', 'input', 'tf', 'match', 'numline', 'categorize', 'order', 'blanks'], bac: ['input', 'choice', 'tf', 'finderr', 'categorize', 'strategy', 'table'] },
    unit: { g9: ['choice', 'input', 'tf', 'blanks', 'order', 'match', 'finderr', 'strategy', 'categorize', 'numline', 'plot', 'table'], bac: ['input', 'choice', 'tf', 'finderr', 'order', 'match', 'strategy', 'categorize', 'numline', 'plot', 'table', 'multi'] },
    testout: { g9: ['input', 'finderr', 'strategy', 'blanks', 'table', 'plot', 'match', 'categorize'], bac: ['multi', 'table', 'finderr', 'strategy', 'steps', 'match', 'input', 'plot'] },
  };
  const titleOf = (sid, fb) => { const s = sid && EM.findStation ? EM.findStation(sid) : null; return s ? T(s) : T(fb); };

  /* BAC mock exam: 6 questions, 200 marks (Syrian scientific-stream shape), DRAFT items */
  const EXAM = [
    { n: 1, topic: A('النهايات', 'Limits'), marks: 30, text: A('احسب النهايتين الآتيتين.', 'Compute the two limits.'), parts: [
      { k: A('أ', 'a'), marks: 15, prompt: A('', ''), item: { type: 'input', math: '\\lim_{x\\to+\\infty}\\frac{2x^{2}-3x}{x^{2}+1}', accept: ['2'], show: '2', tabs: ['123', 'fx', 'lim'] }, lose: A(`عند اللانهاية نأخذ الحدين الأعلى درجة: ${M('\\frac{2x^{2}}{x^{2}}=2')}`, `At infinity keep the leading terms: ${M('\\frac{2x^{2}}{x^{2}}=2')}`) },
      { k: A('ب', 'b'), marks: 15, prompt: A('', ''), item: { type: 'input', math: '\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}', accept: ['4'], show: '4', tabs: ['123', 'fx', 'lim'] }, lose: A(`${M('\\frac{0}{0}')} حالة عدم تعيين: حلّل البسط ثم اختصر.`, `${M('\\frac{0}{0}')} is indeterminate: factor, then cancel.`) } ] },
    { n: 2, topic: A('المتتاليات', 'Sequences'), marks: 30, text: A('لتكن المتتالية المعرفة بـ', 'Let the sequence be defined by'), math: 'u_{0}=2,\\quad u_{n+1}=\\frac{1}{2}u_{n}+3', parts: [
      { k: A('أ', 'a'), marks: 10, prompt: A(`احسب ${M('u_{1}')}.`, `Compute ${M('u_{1}')}.`), item: { type: 'input', accept: ['4'], show: '4', tabs: ['123', 'fx', 'lim'] }, lose: A(`${M('u_{1}=\\frac{1}{2}\\times 2+3=4')}`, `${M('u_{1}=\\frac{1}{2}\\times 2+3=4')}`) },
      { k: A('ب', 'b'), marks: 10, prompt: A('إذا كانت متقاربة، فما نهايتها؟', 'If it converges, what is its limit?'), item: { type: 'input', accept: ['6'], show: '6', tabs: ['123', 'fx', 'lim'] }, lose: A(`النهاية تحقق ${M('l=\\frac{1}{2}l+3')}، أي ${M('l=6')}.`, `The limit satisfies ${M('l=\\frac{1}{2}l+3')}, so ${M('l=6')}.`) },
      { k: A('ج', 'c'), marks: 10, prompt: A(`المتتالية ${M('v_{n}=u_{n}-6')}:`, `The sequence ${M('v_{n}=u_{n}-6')} is:`), item: { type: 'choice', opts: [{ t: A('هندسية أساسها ½', 'geometric, ratio ½'), ok: true }, { t: A('حسابية أساسها 3', 'arithmetic, difference 3') }, { t: A('ثابتة', 'constant') }] }, lose: A(`${M('v_{n+1}=\\frac{1}{2}v_{n}')}، فهي هندسية لا حسابية.`, `${M('v_{n+1}=\\frac{1}{2}v_{n}')}: geometric, not arithmetic.`) } ] },
    { n: 3, topic: A('الاشتقاق', 'Derivatives'), marks: 30, text: A('ليكن التابع', 'Let'), math: 'f(x)=x^{3}+2x', parts: [
      { k: A('أ', 'a'), marks: 15, prompt: A(`احسب ${M("f'(2)")}.`, `Compute ${M("f'(2)")}.`), item: { type: 'input', accept: ['14'], show: '14', tabs: ['123', 'fx', 'lim'] }, lose: A(`${M("f'(x)=3x^{2}+2")}، ومنه ${M("f'(2)=14")}.`, `${M("f'(x)=3x^{2}+2")}, so ${M("f'(2)=14")}.`) },
      { k: A('ب', 'b'), marks: 15, prompt: A(`معادلة المماس عند ${M('x=0')}:`, `The tangent at ${M('x=0')}:`), item: { type: 'choice', opts: [{ m: 'y=2x', ok: true }, { m: 'y=2x+1' }, { m: 'y=x' }] }, lose: A(`المماس ${M("y=f'(0)\\,x+f(0)=2x")}، لا ${M('y=2x+1')}.`, `The tangent is ${M("y=f'(0)\\,x+f(0)=2x")}, not ${M('y=2x+1')}.`) } ] },
    { n: 4, topic: A('الأعداد العقدية', 'Complex numbers'), marks: 30, text: A('ليكن العدد العقدي', 'Let the complex number be'), math: 'z=3+4i', parts: [
      { k: A('أ', 'a'), marks: 15, prompt: A(`احسب ${M('|z|')}.`, `Compute ${M('|z|')}.`), item: { type: 'input', accept: ['5'], show: '5', tabs: ['123', 'fx', 'lim'] }, lose: A(`${M('|z|=\\sqrt{3^{2}+4^{2}}=5')}`, `${M('|z|=\\sqrt{3^{2}+4^{2}}=5')}`) },
      { k: A('ب', 'b'), marks: 15, prompt: A(`مرافق ${M('z')} هو:`, `The conjugate of ${M('z')} is:`), item: { type: 'choice', grid: true, opts: [{ m: '3-4i', ok: true }, { m: '-3+4i' }, { m: '-3-4i' }, { m: '4+3i' }] }, lose: A('المرافق يغيّر إشارة الجزء التخيلي فقط.', 'The conjugate flips the imaginary part only.') } ] },
    { n: 5, topic: A('الاحتمالات', 'Probability'), marks: 30, text: A('حادثتان A وB حيث', 'A and B are events with'), math: 'P(A)=\\frac{1}{3},\\ P(B)=\\frac{1}{2},\\ P(A\\cap B)=\\frac{1}{4}', parts: [
      { k: A('أ', 'a'), marks: 15, prompt: A(`احسب ${M('P(A|B)')}.`, `Compute ${M('P(A|B)')}.`), item: { type: 'input', accept: ['1/2'], show: '\\frac{1}{2}', tabs: ['123', 'fx', 'lim'] }, lose: A(`${M('P(A|B)=\\frac{P(A\\cap B)}{P(B)}=\\frac{1}{2}')}`, `${M('P(A|B)=\\frac{P(A\\cap B)}{P(B)}=\\frac{1}{2}')}`) },
      { k: A('ب', 'b'), marks: 15, prompt: A(`احسب ${M('P(A\\cup B)')}.`, `Compute ${M('P(A\\cup B)')}.`), item: { type: 'input', accept: ['7/12'], show: '\\frac{7}{12}', tabs: ['123', 'fx', 'lim'] }, lose: A(`نسيت طرح ${M('P(A\\cap B)')}: ${M('\\frac{1}{3}+\\frac{1}{2}-\\frac{1}{4}=\\frac{7}{12}')}`, `${M('P(A\\cap B)')} must be subtracted: ${M('\\frac{1}{3}+\\frac{1}{2}-\\frac{1}{4}=\\frac{7}{12}')}`) } ] },
    { n: 6, topic: A('مسألة: دراسة تابع', 'Problem: function study'), marks: 50, text: A('ليكن التابع f المعرّف بالعلاقة', 'Let f be defined by'), math: 'f(x)=x-1+\\frac{4}{x+1}', parts: [
      { k: A('أ', 'a'), marks: 5, prompt: A('مجموعة التعريف:', 'The domain:'), item: { type: 'choice', opts: [{ m: '\\mathbb{R}\\setminus\\{-1\\}', ok: true }, { m: '\\mathbb{R}' }, { m: ']-1,+\\infty[' }] }, lose: A(`المقام ينعدم عند ${M('x=-1')}.`, `The denominator vanishes at ${M('x=-1')}.`) },
      { k: A('ب', 'b'), marks: 10, prompt: A(`المشتق ${M("f'(x)")}:`, `${M("f'(x)")} equals:`), item: { type: 'choice', opts: [{ m: '\\frac{(x-1)(x+3)}{(x+1)^{2}}', ok: true }, { m: '1-\\frac{4}{x+1}' }, { m: '\\frac{4}{(x+1)^{2}}' }] }, lose: A(`${M("f'(x)=1-\\frac{4}{(x+1)^{2}}=\\frac{(x-1)(x+3)}{(x+1)^{2}}")}`, `${M("f'(x)=1-\\frac{4}{(x+1)^{2}}=\\frac{(x-1)(x+3)}{(x+1)^{2}}")}`) },
      { k: A('ج', 'c'), marks: 15, prompt: A(`أكمل إشارة ${M("f'(x)")}:`, `Complete the sign of ${M("f'(x)")}:`), item: { type: 'table', table: { xs: ['-\\infty', '-3', '-1', '1', '+\\infty'], rows: [{ label: "f'(x)", cells: ['', '?', '0', '?', '||', '?', '0', '?', ''] }] }, answer: { '0:1': '+', '0:3': '-', '0:5': '-', '0:7': '+' } }, lose: A(`نسيت القيمة الممنوعة ${M('-1')} في جدول الإشارات.`, `The forbidden value ${M('-1')} is missing from the table.`) },
      { k: A('د', 'd'), marks: 10, prompt: A(`معادلة المماس عند ${M('x=0')}:`, `The tangent at ${M('x=0')}:`), item: { type: 'choice', opts: [{ m: 'y=-3x+3', ok: true }, { m: 'y=3x-3' }, { m: 'y=-3x' }] }, lose: A(`${M('f(0)=3')} و${M("f'(0)=-3")}، فالمماس ${M('y=-3x+3')}.`, `${M('f(0)=3')} and ${M("f'(0)=-3")}, so ${M('y=-3x+3')}.`) },
      { k: A('هـ', 'e'), marks: 10, prompt: A('المقارب المائل للخط البياني:', 'The oblique asymptote:'), item: { type: 'choice', opts: [{ m: 'y=x-1', ok: true }, { m: 'y=x+1' }, { m: 'x=-1' }] }, lose: A(`لم تبرهن أن ${M('f(x)-(x-1)=\\frac{4}{x+1}\\to 0')}.`, `You did not show ${M('f(x)-(x-1)=\\frac{4}{x+1}\\to 0')}.`) } ] },
  ];
  // the demo attempt behind "141/200" (Mock exam 2): what was lost, part by part
  const DEMO_LOST = { '2:2': 10, '3:1': 15, '5:1': 15, '6:2': 15, '6:4': 4 };
  const PARTS = [
    { k: 1, ar: 'التحليل: النهايات والمتتاليات', en: 'Analysis: limits & sequences', qs: [1, 2], min: 50 },
    { k: 2, ar: 'الاشتقاق والعقديات والاحتمال', en: 'Derivatives, complex numbers, probability', qs: [3, 4, 5], min: 70 },
    { k: 3, ar: 'المسألة: دراسة تابع', en: 'The problem: function study', qs: [6], min: 60 },
  ];
  let LAST = null, LASTEXAM = null, RUN = null;

  /* ═══════════ the test runner (quiz · unit test · test-out · exam) ═══════════ */
  function runnerHTML(o = {}) {
    const exam = o.mode === 'exam';
    return `<div class="player-top as-rt">${ui.ibtn('close', { label: t('خروج', 'Exit'), data: { r: 'exit' } })}
      ${exam ? `<div class="grow"><b class="t-label-s" style="display:block">${T(o.title)}</b><span class="t-micro c3" data-pos></span></div><span class="timer" data-timer>${ic('timer', 's18')}<span data-tt>—</span></span>`
        : `<div class="as-pg grow"><b data-pos></b><div class="bar thin" data-bar><i style="width:0"></i></div></div>`}
      ${ui.ibtn('flag', { label: t('علّم للمراجعة', 'Flag for review'), data: { r: 'flag' }, pressed: false })}${exam ? '' : ui.ibtn('grid', { label: t('كل الأسئلة', 'All questions'), data: { r: 'pal' } })}</div>
      ${exam ? `<div class="as-tbar" data-tbar aria-hidden="true"><i style="width:100%"></i></div><div class="as-strip qpal" data-strip></div><div data-banner></div>` : ''}
      <div class="scr-body"><div data-panes></div></div>
      <div class="scr-foot as-rf" data-foot><div class="row"><button class="btn btn-out as-prev" data-r="prev" aria-label="${t('السابق', 'Previous')}">${ic('chevB', 's20')}</button><button class="btn btn-pri lg grow" data-r="next">${t('التالي', 'Next')}</button></div></div>
      <div class="as-kpbox" data-kpbox></div>`;
  }
  function startRunner(root, cfg) {
    const stage = EM.st.stage, exam = cfg.mode === 'exam';
    const $ = (s) => root.querySelector(s);
    const panesEl = $('[data-panes]'), foot = $('[data-foot]'), kpbox = $('[data-kpbox]');
    const R = { i: 0, n: cfg.qs.length, flags: new Set(), parts: [], locked: false, timer: null, left: cfg.secs || 0, warned: false, pre: new Set(cfg.pre || []) };
    function answered(i) { return R.pre.has(i) || (!!R.parts[i] && R.parts[i].length > 0 && R.parts[i].every((P) => P.ready && P.touched)); }
    function someAnswered(i) { return !!R.parts[i] && R.parts[i].some((P) => P.ready && P.touched); }
    let mounted = false;
    cfg.qs.forEach((q, i) => {
      const pane = document.createElement('div'); pane.className = 'as-pane'; pane.hidden = true;
      if (!exam) {
        const it = q.parts[0].item;
        pane.innerHTML = `<div class="q-area"><div class="row between"><span class="kind-pill">${ic('edit', 's16')}${T(it.kind)}</span><span class="as-lockn">${ic('lock', 's16')}${t('بلا تلميحات', 'No hints')}</span></div><p class="q-text mt2">${T(it.text)}</p>${it.math ? `<div class="q-math">${MB(it.math)}</div>` : '<div class="mt4"></div>'}<div data-ans="0">${EM.QT[it.type].render(it)}</div></div>`;
      } else {
        pane.innerHTML = `<div class="q-area"><span class="kind-pill">${ic('paper', 's16')}${t('السؤال', 'Question')} ${EM.n(q.n)} · ${T(q.topic)} · ${EM.n(q.marks)} ${t('علامة', 'marks')}</span><p class="q-text mt2">${T(q.text)}</p>${q.math ? `<div class="q-math">${MB(q.math)}</div>` : ''}
          ${q.parts.map((pt, j) => `<div class="as-part"><div class="as-ph"><span class="as-pk">${T(pt.k)}</span><div class="grow">${T(pt.prompt) ? `<p class="t-body-s">${T(pt.prompt)}</p>` : ''}${pt.item.math ? `<div class="mb s start">${M(pt.item.math)}</div>` : ''}</div><span class="tag">${EM.n(pt.marks)}</span></div><div data-ans="${j}">${EM.QT[pt.item.type].render(pt.item)}</div></div>`).join('')}</div>`;
      }
      panesEl.appendChild(pane);
      R.parts[i] = q.parts.map((pt, j) => {
        const P = { pt, ready: false, touched: false, kpw: null, el: pane.querySelector(`[data-ans="${j}"]`) };
        const H = EM.QT[pt.item.type];
        P.api = { ready: (on) => { P.ready = on; paint(); }, locked: () => R.locked, check: () => (exam ? hideKp() : go(R.i + 1)), kp: null };
        if (H.keypad) {
          const kw = document.createElement('div'); kw.hidden = true;
          kw.innerHTML = `${exam ? `<div class="as-kpbar"><span class="t-micro c3 grow">${t('السؤال', 'Question')} ${q.n} · ${T(pt.k)}</span><button class="btn btn-txt sm" data-r="kpdone">${t('تم', 'Done')}</button></div>` : ''}${ui.keypad({ tabs: pt.item.tabs || ['123'] })}`;
          kpbox.appendChild(kw); P.kpw = kw; P.api.kp = kw.querySelector('[data-kpwrap]');
          const relabel = () => kw.querySelectorAll('[data-kp="ent"]').forEach((b) => { if (b.dataset.lbl) return; b.dataset.lbl = 1; b.textContent = exam ? t('تم', 'Done') : t('التالي', 'Next'); });
          new MutationObserver(relabel).observe(kw, { childList: true, subtree: true });
          kw.addEventListener('pointerdown', () => { P.touched = true; }, true);
        }
        P.el.addEventListener('pointerdown', () => { P.touched = true; if (P.kpw) showKp(P); }, true);
        try { H.mount(P.el, pt.item, P.api); } catch (e) { console.error('runner mount', pt.item.type, e); }
        if (P.kpw) P.kpw.querySelectorAll('[data-kp="ent"]').forEach((b) => { b.dataset.lbl = 1; b.textContent = exam ? t('تم', 'Done') : t('التالي', 'Next'); });
        return P;
      });
    });
    function showKp(P) { R.parts.flat().forEach((x) => x.kpw && (x.kpw.hidden = x !== P)); foot.hidden = true; }
    function hideKp() { R.parts.flat().forEach((x) => x.kpw && (x.kpw.hidden = true)); foot.hidden = false; }
    function paint() {
      if (!mounted) return;
      const pos = $('[data-pos]'); if (pos) pos.innerHTML = exam ? `${t('السؤال', 'Question')} ${EM.n(R.i + 1)} ${t('من', 'of')} ${EM.n(R.n)} · ${EM.n([...Array(R.n).keys()].filter(answered).length)} ${t('مُجاب', 'answered')}` : `${t('السؤال', 'Question')} ${EM.n(R.i + 1)} ${t('من', 'of')} ${EM.n(R.n)}`;
      const bar = $('[data-bar] i'); if (bar) bar.style.width = `${((R.i + 1) / R.n) * 100}%`;
      $('[data-r="flag"]').setAttribute('aria-pressed', R.flags.has(R.i));
      const strip = $('[data-strip]');
      if (strip) strip.innerHTML = cfg.qs.map((q, k) => `<button data-jump="${k}" class="${answered(k) ? 'ans' : ''}${R.flags.has(k) ? ' flag' : ''}${k === R.i ? ' cur' : ''}" aria-label="${t('السؤال', 'Question')} ${q.n}">${q.n}</button>`).join('');
      const nx = $('[data-r="next"]'); nx.textContent = R.i === R.n - 1 ? (exam ? t('سلّم الامتحان', 'Submit exam') : t('راجع وسلّم', 'Review & submit')) : t('التالي', 'Next');
      $('[data-r="prev"]').disabled = R.i === 0;
    }
    function go(i) {
      if (i >= R.n) return exam ? confirmSubmit() : EM.open('quiz-review');
      R.i = Math.max(0, i); hideKp();
      [...panesEl.children].forEach((p, k) => (p.hidden = k !== R.i));
      root.querySelector('.scr-body').scrollTo(0, 0);
      const P = R.parts[R.i][0]; if (!exam && P.kpw) { P.kpw.hidden = false; foot.hidden = true; }
      paint();
    }
    function confirmSubmit() {
      const done = [...Array(R.n).keys()].filter(answered).length;
      EM.dialog({ icon: 'paper', title: t('سلّم الامتحان؟', 'Submit the exam?'), body: t(`أجبت عن ${done} من ${R.n} أسئلة، و${R.flags.size} معلّمة للمراجعة. بعد التسليم ترى تقريرًا بعلامة تقديرية.`, `You answered ${done} of ${R.n}, with ${R.flags.size} flagged. After submitting you get a report with an estimated mark.`), actions: [{ label: t('عودة إلى الأسئلة', 'Back to questions') }, { label: t('سلّم', 'Submit'), kind: 'pri', act: submit }] });
    }
    function submit() {
      R.locked = true; clearInterval(R.timer);
      const results = cfg.qs.map((q, i) => q.parts.map((P0, j) => {
        const P = R.parts[i][j]; const H = EM.QT[P.pt.item.type];
        if (!(P.ready && P.touched)) return { v: 'none' };
        try { const v = H.value(P.el, P.api); return v == null ? { v: 'none' } : H.check(P.pt.item, v); } catch (e) { return { v: 'bad' }; }
      }));
      cfg.onSubmit(results);
    }
    function tick() {
      const tt = $('[data-tt]'); if (!tt) return;
      const s = Math.max(0, R.left), h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60), x = s % 60;
      tt.textContent = `${h}:${String(m).padStart(2, '0')}:${String(x).padStart(2, '0')}`;
      const warn = s <= 600; $('[data-timer]').classList.toggle('warn', warn);
      const tb = $('[data-tbar]'); if (tb && cfg.total) { tb.classList.toggle('warn', warn); tb.firstElementChild.style.width = `${Math.max(0, Math.min(1, s / cfg.total)) * 100}%`; }
      if (warn && !R.warned && s > 0) { R.warned = true; if (cfg.state !== 'expired') EM.toast(t('بقيت 10 دقائق. راجع الأسئلة المعلّمة.', '10 minutes left. Check your flagged questions.'), { icon: 'timer', ms: 3600 }); }
      if (s <= 0 && !R.locked) { R.locked = true; clearInterval(R.timer); EM.dialog({ modal: true, icon: 'hourglass', tone: 'acc', title: t('انتهى الوقت', 'Time is up'), body: t('سُلّمت إجاباتك تلقائيًا كما هي. التقرير يعطيك علامة تقديرية وأين خسرت العلامات.', 'Your answers were submitted as they are. The report gives an estimated mark and where marks were lost.'), actions: [{ label: t('افتح التقرير', 'Open the report'), kind: 'pri', act: () => { R.locked = false; submit(); } }] }); }
      R.left--;
    }
    root.addEventListener('click', (e) => {
      const b = e.target.closest('[data-r],[data-jump]'); if (!b || b.disabled) return;
      if (b.dataset.jump != null) return go(+b.dataset.jump);
      const r = b.dataset.r;
      if (r === 'next') go(R.i + 1); else if (r === 'prev') go(R.i - 1);
      else if (r === 'flag') { R.flags.has(R.i) ? R.flags.delete(R.i) : R.flags.add(R.i); paint(); if (R.flags.has(R.i)) EM.toast(t('علّمته لتعود إليه قبل التسليم', 'Flagged to revisit before submitting'), { icon: 'flag', ms: 1800 }); }
      else if (r === 'pal') EM.open('quiz-review');
      else if (r === 'kpdone') hideKp();
      else if (r === 'exit') EM.dialog({ icon: exam ? 'pause' : 'bookmark', title: exam ? t('توقف مؤقتًا وتخرج؟', 'Pause and leave?') : t('تخرج من الاختبار؟', 'Leave the test?'), body: exam ? t('يتوقف المؤقت وتُحفظ إجاباتك، وتكمل من السؤال نفسه. لك إيقاف مؤقت واحد في كل امتحان.', 'The timer stops and your answers are saved; you continue from the same question. One pause per exam.') : t('تُحفظ إجاباتك على الجهاز ويمكنك المتابعة لاحقًا من السؤال نفسه.', 'Your answers stay on this device; continue later from the same question.'), actions: [{ label: t('اخرج', 'Leave'), act: () => EM.back() }, { label: t('تابع', 'Keep going'), kind: 'pri' }] });
    });
    mounted = true;
    R.answered = answered; R.someAnswered = someAnswered; R.go = go; R.submit = submit; R.cfg = cfg;
    RUN = R;
    if (exam) {
      tick(); R.timer = setInterval(tick, 1000);
      if (cfg.state === 'restored') $('[data-banner]').innerHTML = `<div class="banner hint as-top-banner">${ic('restore', 's20')}<div class="grow">${t('عدتَ إلى امتحانك. حفظنا إجاباتك والوقت المتبقي كما تركته.', 'Welcome back. Your answers and remaining time were kept as you left them.')}</div></div>`;
      if (cfg.state === 'warn') $('[data-banner]').innerHTML = `<div class="banner as-top-banner" style="background:var(--acc-cont);color:var(--on-acc-cont)">${ic('timer', 's20')}<div class="grow">${t('بقيت أقل من 10 دقائق. راجع ما علّمته ثم سلّم.', 'Under 10 minutes left. Check what you flagged, then submit.')}</div></div>`;
    }
    go(cfg.start || 0);
    return () => { clearInterval(R.timer); if (RUN === R) RUN = null; };
  }
  const quizQs = (keys) => keys.map((k) => ({ key: k, parts: [{ item: EM.items[EM.st.stage][k] || EM.items.g9[k] }] }));
  const runKind = (kind, root, p) => startRunner(root, {
    mode: 'quiz', qs: quizQs(SETS[kind][EM.st.stage]),
    onSubmit(results) {
      const keys = SETS[kind][EM.st.stage]; const ok = results.filter((r) => r[0].v === 'ok').length;
      LAST = { kind, keys, results: results.map((r) => r[0].v), sid: p.sid };
      if (kind === 'quiz') EM.go('quiz-result', { sid: p.sid }, { replace: true, anim: 'up' });
      else EM.go('unit-result', { kind, score: ok, total: keys.length, sid: p.sid }, { replace: true, anim: 'up' });
    },
  });

  /* ═══════════ intro pieces ═══════════ */
  const rule = (icon, b, s, tile = '') => `<div class="as-rule"><span class="itile sm ${tile}">${ic(icon, 's20')}</span><div class="grow"><b>${b}</b>${s ? `<small>${s}</small>` : ''}</div></div>`;
  const INTRO_ART = { QUIZ: 'quiz', UNIT_TEST: 'target', CHALLENGE: 'rocket' };
  /* G9 gets its character beside the art; BAC keeps the art alone (calm) */
  const introArt = (kind) => { const n = INTRO_ART[kind]; const art = hasArt(n) ? EMA.ill(n, { size: 128 }) : ui.tile('CURRENT', kind, { size: 76 }); return `<div class="as-hart">${EM.isBac() || EM.st.presence.g9 !== 'full' ? '' : ui.cmp('focus', { size: 84 })}${art}</div>`; };
  const introHero = (kind, title, metas, sub) => `<div class="as-hero">${introArt(kind)}<span class="overline">${{ QUIZ: t('اختبار قصير', 'Quiz'), UNIT_TEST: t('اختبار الوحدة', 'Unit test'), CHALLENGE: t('تجاوز بالاختبار', 'Test out') }[kind]}</span><h1>${title}</h1>${sub ? `<p class="c2 t-body-s" style="max-width:32ch">${sub}</p>` : ''}<div class="as-meta">${metas.map((m) => ui.tag(m[1], '', m[0])).join('')}</div></div>`;
  const covers = (keys) => `${ui.sec(t('ما يغطيه', 'What it covers'))}<div class="as-covers col gap2">${[...new Set(keys.map((k) => T(skillOf(k))))].slice(0, 6).map((s, i) => `<div class="row">${ui.mg([3, 2, 3, 1, 2, 2][i % 6], 26)}<span class="t-body-s grow">${s}</span></div>`).join('')}</div>`;

  /* ═══════════ QUIZ ═══════════ */
  EM.reg({
    id: 'quiz-start', sec: 'assess', ar: 'بداية الاختبار القصير', en: 'Quiz start', modal: true, spec: 'SCR-ASM-01 · QUIZ 6–10',
    render(p) {
      const keys = SETS.quiz[EM.st.stage];
      return ui.page({ close: true, title: '', body: `${introHero('QUIZ', titleOf(p.sid, EM.by(A('اختبار: الكسور', 'Quiz: fractions'), A('اختبار: النهايات', 'Quiz: limits'))), [['edit', `${keys.length} ${t('أسئلة', 'questions')}`], ['clock', t(`نحو ${keys.length + 2} دقائق`, `about ${keys.length + 2} min`)]])}
        ${ui.sec(t('قبل أن تبدأ', 'Before you start'))}<div class="as-rules">${rule('bulb', t('بلا تلميحات أثناء الاختبار', 'No hints during the quiz'), t('هو قياس لما تعرفه الآن، والتعلّم يأتي بعده.', 'It measures what you know now; learning comes after.'), 'hint')}${rule('lock', t('الأدوات مقفلة حتى التسليم', 'Tools locked until you submit'), t('الحاسبة والمحلل يعودان بعد النهاية.', 'Calculator and solver return at the end.'), 'mute')}${rule('flag', t('علّم ما تريد العودة إليه', 'Flag what you want to revisit'), t('ترى كل الأسئلة قبل أن تسلّم.', 'You see every question before submitting.'), 'acc')}${rule('notebook', t('أخطاؤك تذهب إلى دفترك', 'Mistakes go to your notebook'), t('وتعود بصيغ جديدة في جولة الإصلاح.', 'They return as new variants in the fix round.'), 'ok')}</div>${covers(keys)}`, foot: ui.btn(t('ابدأ الاختبار', 'Start the quiz'), { block: true, size: 'lg', go: 'quiz', p: { sid: p.sid }, icon: 'play' }) });
    },
  });
  EM.reg({
    id: 'quiz', sec: 'assess', ar: 'الاختبار القصير', en: 'Quiz', modal: true, cls: 'player', spec: 'SCR-ASM-02 · no feedback until the end',
    states: ['default', 'loading'],
    render(p, c) { if (c.state === 'loading') return `<div class="player-top">${ui.ibtn('close', { back: true })}<div class="as-pg grow"><div class="skel" style="width:40%;height:12px"></div><div class="bar thin"><i style="width:0"></i></div></div></div><div class="scr-body">${ui.skel('player')}</div>`; return runnerHTML(); },
    mount(root, p, c) { if (c.state === 'default') return runKind('quiz', root, p); },
    acts: { ttin: () => {} },
  });
  EM.reg({
    id: 'quiz-review', sec: 'assess', ar: 'مراجعة قبل التسليم', en: 'Review before submitting', overlay: true, base: 'quiz', sheetCls: 'as-sheet', spec: 'SCR-ASM-03',
    render() {
      const R = RUN; if (!R) return `<h2>${t('مراجعة قبل التسليم', 'Review before submitting')}</h2>`;
      const n = R.n, ans = [...Array(n).keys()].filter(R.answered), un = n - ans.length;
      return `<h2>${t('مراجعة قبل التسليم', 'Review before submitting')}</h2>
        <p class="t-body-s c2 mt2">${un ? t(`${un} بلا إجابة و${R.flags.size} معلّمة. اضغط رقمًا لتعود إليه.`, `${un} unanswered and ${R.flags.size} flagged. Tap a number to go back.`) : t('أجبت عن كل الأسئلة. يمكنك مراجعة المعلّمة قبل التسليم.', 'Every question is answered. Check the flagged ones before submitting.')}</p>
        <div class="qpal">${[...Array(n).keys()].map((k) => `<button data-act="jump" data-v="${k}" class="${R.answered(k) ? 'ans' : ''}${R.flags.has(k) ? ' flag' : ''}${k === R.i ? ' cur' : ''}">${k + 1}</button>`).join('')}</div>
        <div class="as-legend"><span><i class="ans"></i>${t('مُجاب', 'Answered')}</span><span><i></i>${t('بلا إجابة', 'Unanswered')}</span><span><i class="flag"></i>${t('معلّم', 'Flagged')}</span></div>
        ${un ? `<div class="banner mt4">${ic('info', 's20')}<div class="grow t-label-s">${t('السؤال بلا إجابة يُحسب خطأً، ويعود إليك في جولة الإصلاح.', 'An unanswered question counts as wrong and returns in the fix round.')}</div></div>` : ''}
        <div class="col gap2 mt6">${ui.btn(t('سلّم الإجابات', 'Submit answers'), { block: true, size: 'lg', act: 'submit' })}${ui.btn(t('عودة إلى الأسئلة', 'Back to questions'), { kind: 'txt', block: true, close: true })}</div>`;
    },
    acts: { submit: () => { EM.closeTop(); setTimeout(() => RUN && RUN.submit(), 60); }, jump: (el) => { EM.closeTop(); RUN && RUN.go(+el.dataset.v); } },
  });
  function resultData() {
    if (LAST && LAST.kind === 'quiz') return LAST;
    const keys = SETS.quiz[EM.st.stage];
    return { kind: 'quiz', keys, results: keys.map((_, i) => (i === 2 || i === 5 ? 'bad' : i === 4 && keys.length > 7 ? 'none' : 'ok')) };
  }
  EM.reg({
    id: 'quiz-result', sec: 'assess', ar: 'نتيجة الاختبار', en: 'Quiz result', modal: true, spec: 'SCR-ASM-04',
    render(p) {
      const D = resultData(); const n = D.keys.length, ok = D.results.filter((r) => r === 'ok').length, wrong = n - ok, r = ok / n;
      const head = r >= 0.8 ? t('عمل متقن', 'Solid work') : r >= 0.5 ? t('نتيجة جيدة، وبقي القليل', 'Good, with a little left') : t('بداية، ونصلح الباقي معًا', "A start; we'll fix the rest together");
      const mood = r >= 0.8 ? EM.by('celebrate', 'success') : r >= 0.5 ? 'success' : 'retry';
      const badge = r >= 0.8 ? `<span class="as-badge">${ART(EM.by('trophy', 'medal'), 60)}</span>` : '';
      return `<div class="scr-body as-anim" style="padding-top:calc(var(--inset-top) + 12px)"><div class="as-rhero"><div class="as-rvis">${ui.cmp(mood, { size: EM.by(100, 88) })}<div style="position:relative">${ui.ring(r, { size: 136, sw: 10, cls: r >= 0.8 ? 'ok' : '', inner: `<div class="as-score"><b>${cnt(ok)}/${n}</b><small>${t('صحيحة', 'correct')}</small></div>` })}${badge}</div></div><h1 class="t-h1">${head}</h1><p class="c2 t-body-s">${titleOf(p.sid || D.sid, EM.by(A('اختبار: الكسور', 'Quiz: fractions'), A('اختبار: النهايات', 'Quiz: limits')))}</p>
        <div class="as-dots" aria-hidden="true">${D.results.map((v, i) => `<i class="${v}" style="--i:${i}"></i>`).join('')}</div>
        <div class="as-stats stat3" style="width:100%">${[{ v: cnt(ok), l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: cnt(wrong), l: t('للإصلاح', 'to fix'), icon: 'wrench', cls: 'cacc' }, { v: `+${cnt(ok * 3)}`, l: 'XP', icon: 'star', cls: 'cgold' }].map((s) => `<div><span class="${s.cls}">${ic(s.icon, 's20')}</span><b>${s.v}</b><small>${s.l}</small></div>`).join('')}</div></div>
        ${ui.sec(t('سؤالًا سؤالًا', 'Question by question'))}<div class="as-qrow">${ui.list(D.keys.map((k, i) => { const v = D.results[i]; const it = EM.items[EM.st.stage][k] || EM.items.g9[k]; return ui.li({ icon: v === 'ok' ? 'check' : v === 'none' ? 'minus' : 'close', tile: v === 'ok' ? 'ok' : v === 'none' ? 'mute' : 'bad', sm: true, title: T(skillOf(k)), sub: `${t('السؤال', 'Question')} ${EM.n(i + 1)} · ${T(it.kind)}${v === 'none' ? ' · ' + t('بلا إجابة', 'unanswered') : v === 'form' ? ' · ' + t('قيمة صحيحة بصيغة أخرى', 'right value, another form') : ''}`, chev: false }); }))}</div>
        ${wrong ? `<div class="pad mt4">${ui.banner('notebook', t(`أُضيف ${wrong} ${wrong > 2 ? 'أخطاء' : 'خطأ'} إلى دفترك. تعود بصيغ جديدة في جولة الإصلاح، والخطأ يُعدّ مُصلحًا عندما تحل صيغته الجديدة.`, `${wrong} added to your notebook. They return as new variants in the fix round; a mistake is fixed when you solve its new variant.`), 'hint')}</div>` : ''}</div>
        <div class="scr-foot"><div class="col gap2">${wrong ? ui.btn(t('ابدأ جولة الإصلاح', 'Start the fix round'), { block: true, size: 'lg', go: 'fix-round', icon: 'wrench' }) : ui.btn(t('تابع المسار', 'Continue the path'), { block: true, size: 'lg', act: 'home' })}${ui.btn(wrong ? t('لاحقًا', 'Later') : t('راجع دفتر الأخطاء', 'Open the notebook'), { kind: 'txt', block: true, ...(wrong ? { act: 'home' } : { go: 'mistakes' }) })}</div></div>`;
    },
    mount(root) { countUp(root); const D = resultData(); if (D.results.filter((r) => r === 'ok').length / D.keys.length >= 0.8) setTimeout(() => ui.confetti(), 250); },
    acts: { home: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ UNIT TEST ═══════════ */
  EM.reg({
    id: 'unit-test', sec: 'assess', ar: 'اختبار الوحدة', en: 'Unit test', modal: true, spec: 'SCR-ASM-05 · UNIT_TEST 12–20 · ≥ 80% → MASTERED',
    cls: '',
    render(p) {
      if (p.go) return runnerHTML();
      const keys = SETS.unit[EM.st.stage];
      return ui.page({ close: true, title: '', body: `${introHero('UNIT_TEST', EM.by(t('اختبار الوحدة الأولى: الأعداد والكسور', 'Unit 1 test: numbers & fractions'), t('اختبار الوحدة: النهايات والاستمرار', 'Unit test: limits & continuity')), [['edit', `${keys.length} ${t('سؤالًا', 'questions')}`], ['clock', t('نحو 20 دقيقة', 'about 20 min')], ['target', t('النجاح 80%', 'Pass 80%')]], t('إذا حصلت على 80% أو أكثر تصبح كل مهارات الوحدة «متقنة».', 'Score 80% or more and every skill in the unit becomes Mastered.'))}
        ${ui.sec(t('القواعد', 'The rules'))}<div class="as-rules">${rule('bulb', t('بلا تلميحات، والأدوات مقفلة', 'No hints, tools locked'), '', 'hint')}${rule('flag', t('علّم وراجع قبل التسليم', 'Flag and review before submitting'), '', 'acc')}${rule('refresh', t('إن لم تصل إلى 80%', 'If you score under 80%'), t('نريك ما تراجعه، وتعيد الاختبار بعد مراجعته. لا شيء يضيع من تقدّمك.', 'We show what to review, and you retake it after. Nothing of your progress is lost.'), 'ok')}</div>${covers(keys)}`, foot: ui.btn(t('ابدأ اختبار الوحدة', 'Start the unit test'), { block: true, size: 'lg', go: 'unit-test', p: { go: 1, sid: p.sid }, icon: 'play' }) });
    },
    mount(root, p) { if (p.go) { root.classList.add('player'); return runKind('unit', root, p); } },
    acts: { ttin: () => {} },
  });
  EM.reg({
    id: 'unit-result', sec: 'assess', ar: 'نتيجة اختبار الوحدة', en: 'Unit test result', modal: true, spec: 'SCR-ASM-06',
    states: ['default', 'partial'],
    render(p, c) {
      const kind = p.kind || 'unit', need = kind === 'testout' ? 0.9 : 0.8;
      const total = p.total || SETS[kind][EM.st.stage].length;
      const score = p.score != null ? p.score : c.state === 'partial' ? Math.floor(total * 0.66) : Math.ceil(total * 0.92);
      const r = score / total, pass = r >= need;
      if (pass) {
        const mArt = kind === 'testout' ? 'rocket' : 'medal';
        const medal = hasArt(mArt) ? EMA.ill(mArt, { size: 132, cls: 'medal-art' }) : `<div class="medal"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" fill="var(--gold)"/><g fill="none" stroke="var(--surface)" stroke-width="1.2" opacity=".45"><rect x="24" y="24" width="52" height="52" rx="5"/><rect x="24" y="24" width="52" height="52" rx="5" transform="rotate(45 50 50)"/></g></svg><span style="position:relative">${ui.mg(4, 56)}</span></div>`;
        return `<div class="scr-body as-anim" style="padding-top:calc(var(--inset-top) + 12px)"><div class="as-rhero"><div class="as-rvis">${ui.cmp(EM.by('celebrate', 'success'), { size: EM.by(100, 88) })}${medal}</div><span class="overline">${kind === 'testout' ? t('تجاوزت بالاختبار', 'Tested out') : t('اختبار الوحدة', 'Unit test')}</span><h1 class="t-h1">${kind === 'testout' ? t('هذه المحطات صارت متقنة', 'These stations are now mastered') : t('أتقنت الوحدة', 'Unit mastered')}</h1><p class="c2 t-body-s" style="max-width:30ch">${kind === 'testout' ? t('تخطيت ما تعرفه، ووقتك الآن لما هو جديد.', 'You skipped what you already know; your time goes to what is new.') : t('كل مهارات الوحدة انتقلت إلى «متقنة»، وتعود في المراجعة الذكية بفواصل أطول.', 'Every skill moved to Mastered and returns in smart review at longer intervals.')}</p>
          <div class="as-stats stat3" style="width:100%">${[{ v: `${cnt(score)}/${total}`, l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: `<span class="num" dir="ltr"><span data-count="${Math.round(r * 100)}">${Math.round(r * 100)}</span>%</span>`, l: t('النتيجة', 'score'), icon: 'target', cls: 'cp' }, { v: `+${cnt(50)}`, l: 'XP', icon: 'star', cls: 'cgold' }].map((s) => `<div><span class="${s.cls}">${ic(s.icon, 's20')}</span><b>${s.v}</b><small>${s.l}</small></div>`).join('')}</div></div>
          <div class="pad col gap3"><div class="card row">${ART('gems', 48, 'gem', 'gem')}<div class="grow"><b class="t-label">${EM.sgn(15)} ${t('جواهر', 'gems')}</b><p class="t-micro c2">${t('للتجميل فقط، ضمن الحد اليومي 40', 'Cosmetic only, within the daily cap of 40')}</p></div></div>
          ${EM.isBac() ? `<div class="card"><div class="row">${ART('chart', 48, 'trendup')}<div class="grow"><b class="t-label">${t('الجاهزية', 'Readiness')} ${EM.pct(38)} ← ${EM.pct(43)}</b><p class="t-micro c2">${t('تقديرية، بحسب وزن الوحدة في الامتحان', 'Estimated, by the unit’s exam weight')}</p></div></div><div class="mt3">${ui.bar(0.43)}</div></div>` : ''}</div></div>
          <div class="scr-foot">${ui.btn(t('تابع المسار', 'Continue the path'), { block: true, size: 'lg', act: 'home' })}</div>`;
      }
      const weak = (EM.isBac() ? ['table', 'finderr', 'strategy'] : ['finderr', 'numline', 'table']).map((k) => skillOf(k));
      return `<div class="scr-body as-anim" style="padding-top:calc(var(--inset-top) + 12px)"><div class="as-rhero"><div class="as-rvis">${ui.cmp('retry', { size: 100, force: true })}</div><span class="overline">${kind === 'testout' ? t('تجاوز بالاختبار', 'Test out') : t('اختبار الوحدة', 'Unit test')}</span><h1 class="t-h1">${t('ليس بعد، وأنت قريب', 'Not yet, and you are close')}</h1><p class="c2 t-body-s" style="max-width:31ch">${t(`حصلت على ${score} من ${total}. المطلوب ${Math.round(need * 100)}%. تقدّمك في المحطات محفوظ كما هو.`, `You scored ${score} of ${total}. ${Math.round(need * 100)}% is needed. Your station progress stays as it is.`)}</p>
        <div class="as-pass" style="--at:${Math.round(need * 100)}%">${ui.bar(r, 'acc')}<span class="as-mk" aria-hidden="true"></span><div class="row between t-micro c3 mt2"><span>${EM.pct(Math.round(r * 100))}</span><span>${t('النجاح', 'pass')} ${EM.pct(Math.round(need * 100))}</span></div></div></div>
        ${ui.sec(t('ما تراجعه أولًا', 'Review these first'))}${ui.list(weak.map((s, i) => ui.li({ lead: ui.mg(i ? 2 : 1, 30), title: T(s), sub: t(`${2 - Math.min(i, 1)} أسئلة خاطئة · نحو 6 دقائق`, `${2 - Math.min(i, 1)} wrong · about 6 min`), go: 'smart-review' })))}
        <div class="pad mt4">${ui.banner('clock', kind === 'testout' ? t('يمكنك محاولة التجاوز مرة كل 24 ساعة. حتى ذلك الحين، المحطات مفتوحة لك كالعادة.', 'You can test out once every 24 hours. Meanwhile the stations are open as usual.') : t('أعد الاختبار بعد مراجعة هذه المهارات. الأسئلة ستكون صيغًا جديدة.', 'Retake the test after reviewing these skills; the questions will be new variants.'))}</div></div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('راجع هذه المهارات', 'Review these skills'), { block: true, size: 'lg', go: 'smart-review', icon: 'refresh' })}${ui.btn(t('عودة إلى المسار', 'Back to the path'), { kind: 'txt', block: true, act: 'home' })}</div></div>`;
    },
    mount(root, p, c) { countUp(root); const kind = p.kind || 'unit'; const total = p.total || 12; const sc = p.score != null ? p.score : c.state === 'partial' ? 0 : total; if (sc / total >= (kind === 'testout' ? 0.9 : 0.8)) setTimeout(() => ui.confetti(34), 250); },
    acts: { home: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ TEST-OUT ═══════════ */
  EM.reg({
    id: 'testout', sec: 'assess', ar: 'التجاوز بالاختبار', en: 'Test out', modal: true, spec: 'SCR-ASM-07 · 8–12 hard · ≥ 90% · once / 24 h',
    states: ['default', 'locked'],
    render(p, c) {
      if (p.go) return runnerHTML();
      const keys = SETS.testout[EM.st.stage];
      const s = p.sid && EM.findStation ? EM.findStation(p.sid) : null;
      const what = s ? T(s) : EM.by(t('محطات «الكسور المختزلة»', 'the “Reduced fractions” stations'), t('محطات «العمليات على النهايات»', 'the “Operations on limits” stations'));
      if (c.state === 'locked') return ui.page({ close: true, title: '', body: `<div class="as-hero"><div class="as-hart">${ART('hourglass', 120, 'hourglass', 'mute')}</div><span class="overline">${t('تجاوز بالاختبار', 'Test out')}</span><h1>${t('المحاولة التالية بعد', 'Next attempt in')}</h1><div class="as-cd" data-cd>14:32:10</div><p class="c2 t-body-s" style="max-width:31ch">${t('حاولت التجاوز قبل أقل من 24 ساعة. القاعدة تحميك من التخمين المتكرر، والمحطات مفتوحة لك الآن كالعادة.', 'You tried less than 24 hours ago. The rule guards against repeated guessing; the stations are open to you as usual.')}</p></div>
        <div class="pad">${ui.list([ui.li({ icon: 'target', tile: 'acc', title: t('آخر محاولة', 'Last attempt'), sub: t('7 من 8 · المطلوب 90%', '7 of 8 · 90% needed'), chev: false }), ui.li({ icon: 'book', title: t('ادرس المحطة الأولى', 'Study the first station'), sub: what, go: 'lesson' })], 'bare')}</div>`, foot: ui.btn(t('عودة إلى المسار', 'Back to the path'), { block: true, size: 'lg', kind: 'ton', back: true }) });
      return ui.page({ close: true, title: '', body: `${introHero('CHALLENGE', t('تعرف هذا مسبقًا؟', 'Already know this?'), [['edit', `${keys.length} ${t('أسئلة صعبة', 'hard questions')}`], ['target', t('النجاح 90%', 'Pass 90%')], ['clock', t('مرة كل 24 ساعة', 'once per 24 h')]], t(`أثبت أنك تتقن ${what} وتجاوزها دفعة واحدة.`, `Show you master ${what} and skip them in one go.`))}
        ${ui.sec(t('كيف يعمل', 'How it works'))}<div class="as-rules">${rule('target', t('90% أو أكثر', '90% or more'), t('تصبح المحطات متقنة وتُفتح التي بعدها.', 'The stations become mastered and the next ones open.'), 'ok')}${rule('refresh', t('أقل من ذلك', 'Below that'), t('لا يتغير شيء من تقدّمك، وتتابع المحطات كالعادة.', 'Nothing changes in your progress; continue the stations as usual.'), 'mute')}${rule('hourglass', t('محاولة واحدة كل 24 ساعة', 'One attempt per 24 hours'), t('حتى لا يصير التجاوز تخمينًا.', 'So testing out never becomes guessing.'), 'acc')}${rule('lock', t('بلا تلميحات، والأدوات مقفلة', 'No hints, tools locked'), '', 'hint')}</div>`, foot: ui.btn(t('ابدأ التجاوز', 'Start the test-out'), { block: true, size: 'lg', go: 'testout', p: { go: 1, sid: p.sid }, icon: 'bolt' }) });
    },
    mount(root, p, c) {
      if (p.go) { root.classList.add('player'); return runKind('testout', root, p); }
      if (c.state === 'locked') { let s = 14 * 3600 + 32 * 60 + 10; const el = root.querySelector('[data-cd]'); const id = setInterval(() => { s--; const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60), x = s % 60; if (el) el.textContent = `${h}:${String(m).padStart(2, '0')}:${String(x).padStart(2, '0')}`; }, 1000); return () => clearInterval(id); }
    },
    acts: { ttin: () => {} },
  });

  /* ═══════════ BAC MOCK EXAMS ═══════════ */
  const trendSVG = (pts, o = {}) => {
    const W = 320, H = o.h || 120, pad = 22, max = 200;
    const sx = (i) => pad + (i / Math.max(1, pts.length - 1)) * (W - 2 * pad), sy = (v) => H - pad - (v / max) * (H - 2 * pad - 6);
    const d = pts.map((p, i) => `${i ? 'L' : 'M'}${sx(i).toFixed(1)} ${sy(p.v).toFixed(1)}`).join(' ');
    const area = `${d} L${sx(pts.length - 1).toFixed(1)} ${sy(0).toFixed(1)} L${sx(0).toFixed(1)} ${sy(0).toFixed(1)} Z`;
    return `<svg class="as-trend" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${t('تطور العلامة التقديرية', 'Estimated mark over time')}">${[0, 100, 200].map((g) => `<line class="gl" x1="${pad}" x2="${W - pad}" y1="${sy(g)}" y2="${sy(g)}"/>`).join('')}<path class="ar" d="${area}"/><path class="ln" pathLength="1" d="${d}"/>${pts.map((p, i) => `<circle class="dt${i === pts.length - 1 ? ' last' : ''}" style="--i:${i}" cx="${sx(i)}" cy="${sy(p.v)}" r="${i === pts.length - 1 ? 6 : 4.5}"/><text class="v" x="${sx(i)}" y="${sy(p.v) - 10}" text-anchor="middle">${p.v}</text><text class="l" x="${sx(i)}" y="${H - 4}" text-anchor="middle">${p.l}</text>`).join('')}</svg>`;
  };
  const history = () => { const h = EM.data.exams.map((e) => ({ v: e.score, l: T(e.date), name: T(e) })); if (LASTEXAM) h.push({ v: LASTEXAM.got, l: t('اليوم', 'Today'), name: t('امتحان تجريبي 3', 'Mock exam 3') }); return h; };
  const estimate = () => `<span class="as-est">${ic('info', 's16')}${t('تقديرية', 'Estimate')}</span>`;

  EM.reg({
    id: 'exams', sec: 'assess', ar: 'الامتحانات التجريبية', en: 'Mock exams', stages: ['bac'], alt: 'quiz-start', spec: 'SCR-ASM-08 · BAC',
    states: ['default', 'loading'],
    render(p, c) {
      if (c.state === 'loading') return ui.page({ title: t('الامتحانات التجريبية', 'Mock exams'), large: true, body: ui.skel('cards') });
      const h = history(), last = h[h.length - 1];
      return ui.page({ title: t('الامتحانات التجريبية', 'Mock exams'), large: true, sub: t(`${EM.data.students.bac.examDays} يومًا حتى امتحان البكالوريا`, `${EM.data.students.bac.examDays} days to the BAC exam`), body: `
        <button class="next as-hcard" data-go="exam-intro"><span class="as-hart2">${ART('exam', 100)}</span><span class="overline">${t('امتحان كامل', 'Full exam')}</span><h2>${t('امتحان تجريبي 3', 'Mock exam 3')}</h2><p>${t('6 أسئلة بشكل امتحان البكالوريا، يُصحَّح بسلّم مشابه للرسمي.', '6 questions shaped like the BAC, marked with an official-style scheme.')}</p><div class="meta"><span>${ic('timer', 's16')}${t('3 ساعات', '3 hours')}</span><span>${ic('paper', 's16')}${EM.n(200)} ${t('علامة', 'marks')}</span>${estimate()}</div></button>
        <div class="mt4">${ui.list([ui.li({ lead: `<span class="as-lead">${ART('timer', 44, 'split', 'acc')}</span>`, title: t('جزء واحد', 'One part'), sub: t('50 إلى 70 دقيقة، حين لا يتسع وقتك لامتحان كامل', '50–70 minutes, when a full exam does not fit'), go: 'exam-part' }), ui.li({ lead: `<span class="as-lead">${ART('pencil', 44, 'clipcheck', 'hint')}</span>`, title: t('محاكاة التصحيح', 'Marking simulation'), sub: t('صحّح حلك بنفسك بسلّم التصحيح', 'Mark your own solution with the scheme'), go: 'marking-sim' }), ui.li({ lead: `<span class="as-lead">${ART('chart', 44, 'chart', 'ok')}</span>`, title: t('تقرير آخر امتحان', 'Last exam report'), sub: t('أين خسرت العلامات', 'Where the marks were lost'), go: 'exam-report' })])}</div>
        ${ui.sec(t('علاماتك التقديرية', 'Your estimated marks'), { link: t('الكل', 'All'), go: 'exam-history' })}<div class="pad"><div class="card"><div class="row between"><div class="kpi"><b class="num">${last.v}<span class="c3 t-label-s">/200</span></b><small>${last.name}</small></div><span class="tag ok">${ic('trendup')}${EM.sgn(last.v - h[h.length - 2].v)}</span></div><div class="mt3">${trendSVG(h)}</div></div></div>
        <div class="pad mt4">${ui.banner('info', t('العلامة هنا تقدير مبني على سلّم تصحيح مشابه للرسمي، وليست علامة رسمية ولا توقعًا مضمونًا.', 'The mark is an estimate from an official-style scheme, not an official mark or a guaranteed prediction.'))}</div>` });
    },
  });
  EM.reg({
    id: 'exam-intro', sec: 'assess', ar: 'قبل الامتحان', en: 'Before the exam', stages: ['bac'], alt: 'quiz-start', modal: true, spec: 'SCR-ASM-09',
    render(p) {
      const part = p.part && PARTS.find((x) => x.k === p.part);
      return ui.page({ close: true, title: '', body: `<div class="as-hero"><div class="as-hart">${ART(part ? 'hourglass' : 'exam', 128, 'paper')}</div><span class="overline">${part ? t('جزء من امتحان', 'One exam part') : t('امتحان كامل', 'Full exam')}</span><h1>${part ? T(part) : t('امتحان تجريبي 3', 'Mock exam 3')}</h1><div class="as-meta">${ui.tag(part ? t(`${part.min} دقيقة`, `${part.min} min`) : t('3 ساعات', '3 hours'), '', 'timer')}${ui.tag(part ? t(`${part.qs.length} أسئلة`, `${part.qs.length} questions`) : t('6 أسئلة · 200 علامة', '6 questions · 200 marks'), '', 'paper')}</div></div>
        ${ui.sec(t('قواعد الامتحان', 'Exam rules'))}<div class="as-rules">${rule('timer', t('مؤقت يعدّ تنازليًا', 'A countdown timer'), t('ننبهك قبل النهاية بعشر دقائق، وعند انتهاء الوقت تُسلَّم إجاباتك كما هي.', 'You are warned 10 minutes before the end; at zero your answers are submitted as they are.'), 'acc')}${rule('lock', t('الأدوات والتلميحات مقفلة', 'Tools and hints locked'), t('كما في قاعة الامتحان.', 'As in the exam hall.'), 'mute')}${rule('pause', t('إيقاف مؤقت واحد', 'One pause'), t('حتى 10 دقائق. إن أُغلق التطبيق نحفظ إجاباتك والوقت المتبقي.', 'Up to 10 minutes. If the app closes, your answers and remaining time are kept.'), 'hint')}${rule('paper', t('جهّز ورقة للمسودة', 'Keep paper for drafts'), t('اكتب الحل على الورق وأدخل النتائج هنا.', 'Work on paper and enter the results here.'), '')}${rule('info', t('العلامة تقديرية', 'The mark is an estimate'), t('تقرير بعد التسليم يريك أين خسرت العلامات.', 'A report after submitting shows where marks were lost.'), 'ok')}</div>`, foot: ui.btn(t('ابدأ الامتحان', 'Start the exam'), { block: true, size: 'lg', go: 'exam', p: { part: p.part }, icon: 'play' }) });
    },
  });
  EM.reg({
    id: 'exam', sec: 'assess', ar: 'الامتحان', en: 'Exam', stages: ['bac'], alt: 'quiz', modal: true, cls: 'player', spec: 'SCR-ASM-10 · timer, palette, multipart',
    states: ['default', 'warn', 'expired', 'restored'],
    render(p) { const part = p.part && PARTS.find((x) => x.k === p.part); return runnerHTML({ mode: 'exam', title: part ? T(part) : t('امتحان تجريبي 3', 'Mock exam 3') }); },
    mount(root, p, c) {
      const part = p.part && PARTS.find((x) => x.k === p.part);
      const qs = part ? EXAM.filter((q) => part.qs.includes(q.n)) : EXAM;
      const secs = { default: part ? part.min * 60 - 754 : 2 * 3600 + 14 * 60 + 37, warn: 599, expired: 2, restored: 3600 + 47 * 60 + 20 }[c.state] || 10800;
      return startRunner(root, {
        mode: 'exam', qs, secs, total: part ? part.min * 60 : 10800, state: c.state, start: c.state === 'restored' ? 2 : 0, pre: c.state === 'restored' || c.state === 'warn' ? [0, 1] : [],
        onSubmit(results) {
          let got = 0, total = 0;
          const per = qs.map((q, i) => { let g = 0; q.parts.forEach((pt, j) => { total += pt.marks; if (results[i][j].v === 'ok') g += pt.marks; }); got += g; return g; });
          LASTEXAM = { qs, results, per, got, total, part: p.part };
          EM.go('exam-report', {}, { replace: true, anim: 'up' });
        },
      });
    },
    acts: { ttin: () => {} },
  });
  function reportData() {
    if (LASTEXAM) {
      const lost = []; LASTEXAM.qs.forEach((q, i) => q.parts.forEach((pt, j) => { if (LASTEXAM.results[i][j].v !== 'ok') lost.push({ q, pt, m: pt.marks, none: LASTEXAM.results[i][j].v === 'none' }); }));
      return { qs: LASTEXAM.qs, per: LASTEXAM.per, got: LASTEXAM.got, total: LASTEXAM.total, lost };
    }
    const lost = []; const per = EXAM.map((q) => { let g = q.marks; q.parts.forEach((pt, j) => { const L = DEMO_LOST[`${q.n}:${j}`]; if (L) { g -= L; lost.push({ q, pt, m: L }); } }); return g; });
    return { qs: EXAM, per, got: per.reduce((a, b) => a + b, 0), total: 200, lost };
  }
  EM.reg({
    id: 'exam-report', sec: 'assess', ar: 'تقرير الامتحان', en: 'Exam report', stages: ['bac'], alt: 'quiz-result', modal: true, spec: 'SCR-ASM-11 · mark scheme',
    render() {
      const D = reportData(); const r = D.got / D.total; const lostSum = D.lost.reduce((a, l) => a + l.m, 0);
      /* performance by part and by unit (topic); every figure here is part of the estimate */
      const share = (i) => D.per[i] / D.qs[i].marks;
      const parts = PARTS.map((pt) => { const ix = D.qs.map((q, i) => (pt.qs.includes(q.n) ? i : -1)).filter((i) => i >= 0); if (!ix.length) return null; const g = ix.reduce((a, i) => a + D.per[i], 0), m = ix.reduce((a, i) => a + D.qs[i].marks, 0); return { pt, v: g / m }; }).filter(Boolean);
      const units = D.qs.map((q, i) => ({ name: T(q.topic), v: share(i) }));
      const strong = units.filter((u) => u.v >= 0.8), weak = units.filter((u) => u.v < 0.8).sort((a, b) => a.v - b.v);
      const pc = (v) => EM.pct(Math.round(v * 100));
      return ui.page({ close: true, title: t('تقرير الامتحان', 'Exam report'), bodyCls: 'as-anim', body: `
        <div class="as-rhero" style="padding-top:var(--s2)"><div class="as-rvis">${ui.ring(r, { size: 140, sw: 10, inner: `<div class="as-score"><b>${cnt(D.got)}</b><small>${t('من', 'of')} ${D.total}</small></div>` })}</div>${estimate()}<p class="c2 t-body-s" style="max-width:32ch">${t('علامة تقديرية بسلّم تصحيح مشابه للرسمي. ليست علامة رسمية.', 'An estimate from an official-style scheme; not an official mark.')}</p></div>
        ${parts.length > 1 ? `${ui.sec(t('بحسب الجزء', 'By part'))}<div class="as-parts">${parts.map((x) => `<div class="as-pt">${ui.ring(x.v, { size: 58, sw: 6, cls: x.v >= 0.8 ? 'ok' : x.v < 0.65 ? 'acc' : '', inner: `<b class="num t-micro">${Math.round(x.v * 100)}%</b>` })}<b>${t('الجزء', 'Part')} ${EM.n(x.pt.k)}</b><small>${T(x.pt)}</small></div>`).join('')}</div>` : ''}
        ${ui.sec(t('القوة والضعف بحسب الوحدة', 'Strengths and weaknesses by unit'))}<div class="as-sw"><div class="s"><h3>${ic('trendup', 's18')}${t('نقاط قوتك', 'Your strengths')}</h3><ul>${strong.length ? strong.map((u) => `<li><span>${u.name}</span>${pc(u.v)}</li>`).join('') : `<li>${t('لا شيء بعد فوق 80%', 'Nothing above 80% yet')}</li>`}</ul></div><div class="w"><h3>${ic('target', 's18')}${t('تحتاج عملًا', 'Needs work')}</h3><ul>${weak.length ? weak.map((u) => `<li><span>${u.name}</span>${pc(u.v)}</li>`).join('') : `<li>${t('كل الوحدات فوق 80%', 'Every unit is above 80%')}</li>`}</ul></div></div>
        ${weak.length ? `<div class="as-tip">${ART('target', 52, 'target', 'acc')}<div class="grow"><b>${t('ابدأ المراجعة من', 'Start reviewing with')} ${weak[0].name}</b><small>${t('أكبر فرق بين ما حصلت عليه وما يمكنك حصده.', 'The biggest gap between what you got and what you can earn.')}</small></div></div>` : ''}
        ${ui.sec(t('سؤالًا سؤالًا', 'Question by question'))}<div class="list">${D.qs.map((q, i) => `<div class="as-mbar"><div class="tx">${t('السؤال', 'Question')} ${EM.n(q.n)}<small>${T(q.topic)}</small></div>${ui.bar(D.per[i] / q.marks, D.per[i] === q.marks ? 'ok' : D.per[i] / q.marks < 0.6 ? 'acc' : '')}<span class="num">${D.per[i]}/${q.marks}</span></div>`).join('')}</div>
        ${ui.sec(t('أين خسرت العلامات', 'Where the marks were lost'))}<div class="cards">${D.lost.length ? D.lost.map((l) => `<div class="card as-lost"><span class="tag bad">${EM.sgn(-l.m)}</span><div class="grow"><b class="t-label">${t('السؤال', 'Question')} ${l.q.n} · ${T(l.pt.k)}</b><p class="c2 mt1">${l.none ? t('بلا إجابة. ', 'Unanswered. ') : ''}${T(l.pt.lose)}</p></div></div>`).join('') : `<div class="card row">${ic('check', 's20 cok')}<span class="t-body-s">${t('لم تخسر أي علامة. أحسنت.', 'No marks lost. Well done.')}</span></div>`}</div>
        ${D.lost.length ? `<p class="pad t-micro c3 mt3">${t(`خسرت ${lostSum} علامة. هذه المهارات أُضيفت إلى خطتك ومراجعتك الذكية.`, `${lostSum} marks lost. These skills were added to your plan and smart review.`)}</p>` : ''}
        ${ui.sec(t('الجاهزية', 'Readiness'))}<div class="pad"><div class="card row">${ui.ring(0.4, { size: 56, sw: 6, inner: `<b class="num t-label-s">40%</b>` })}<div class="grow"><b class="t-label">${EM.pct(38)} ← ${EM.pct(40)}</b><p class="t-micro c2 mt1">${t('تقديرية، محسوبة من الإتقان بحسب وزن كل وحدة في الامتحان.', 'Estimated from mastery weighted by each unit’s exam weight.')}</p></div></div></div>`,
        foot: `<div class="col gap2">${ui.btn(t('صحّح حلّك بنفسك', 'Mark your own solution'), { block: true, size: 'lg', go: 'marking-sim', icon: 'clipcheck' })}${ui.btn(t('أصلح هذه الأخطاء', 'Fix these mistakes'), { kind: 'txt', block: true, go: 'mistakes' })}</div>` });
    },
    mount(root) { countUp(root); },
  });
  EM.reg({
    id: 'exam-part', sec: 'assess', ar: 'جزء من امتحان', en: 'One exam part', stages: ['bac'], alt: 'quiz-start', spec: 'SCR-ASM-12',
    render() {
      return ui.page({ title: t('جزء واحد', 'One part'), large: true, sub: t('اختر جزءًا يناسب وقتك. يُصحَّح بالسلّم نفسه.', 'Pick a part that fits your time; it is marked with the same scheme.'), body: `<div class="cards">${PARTS.map((pt, i) => `<button class="card tap" data-go="exam-intro" data-p='{"part":${pt.k}}'><div class="row"><span class="as-lead" style="width:56px;height:56px">${ART(['limit', 'derivative', 'function'][i], 56, ['fx', 'calc', 'graph'][i], ['', 'acc', 'hint'][i])}</span><div class="grow"><b class="t-label" style="display:block">${T(pt)}</b><span class="t-micro c2">${t('الأسئلة', 'Questions')} ${pt.qs.map((n) => EM.n(n)).join('، ')} · ${t(`${pt.min} دقيقة`, `${pt.min} min`)} · ${EM.n(EXAM.filter((q) => pt.qs.includes(q.n)).reduce((a, q) => a + q.marks, 0))} ${t('علامة', 'marks')}</span></div>${ic('chevF', 's20 c3')}</div></button>`).join('')}</div>
        <div class="pad mt4">${ui.banner('info', t('أجزاء متفرقة لا تعطي علامة كاملة من 200، لكنها تحدّث إتقانك وجاهزيتك التقديرية.', 'Single parts do not give a mark out of 200, but they update your mastery and estimated readiness.'))}</div>` });
    },
  });

  /* self-marking with an official-style scheme (Q6-c, the variation table) */
  const SCHEME = [
    { m: 2, s: A(`حساب ${M("f'(x)")} وكتابته بالشكل المحلَّل`, `Computing ${M("f'(x)")} in factored form`), tex: "f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}" },
    { m: 2, s: A(`دراسة إشارة ${M("f'")} على كل مجال`, `Sign of ${M("f'")} on each interval`) },
    { m: 1, s: A(`القيمة الممنوعة ${M('-1')} مكتوبة في الجدول`, `The forbidden value ${M('-1')} shown in the table`) },
    { m: 2, s: A(`النهايات عند الأطراف وعند ${M('-1')} من الجهتين`, `Limits at the ends and at ${M('-1')} from each side`) },
    { m: 1, s: A('القيمتان الحديتان', 'The two extreme values'), tex: 'f(-3)=-6,\\ f(1)=2' },
  ];
  EM.reg({
    id: 'marking-sim', sec: 'assess', ar: 'محاكاة التصحيح', en: 'Marking simulation', stages: ['bac'], alt: 'quiz-result', spec: 'SCR-ASM-13',
    render(p) {
      const on = EM.st.asTicks || [true, true, false, true, true];
      const mine = SCHEME.reduce((a, s, i) => a + (on[i] ? s.m : 0), 0);
      const graded = p.graded;
      return ui.page({ title: t('محاكاة التصحيح', 'Marking simulation'), body: `
        <div class="pad"><div class="as-msh">${ART('pencil', 56, 'clipcheck', 'hint')}<div class="grow"><span class="overline">${t('السؤال 6 · ج · 8 علامات', 'Question 6 · c · 8 marks')}</span><p class="t-body-s mt1">${t('ادرس تغيرات التابع ونظّم جدولًا بها:', 'Study the variations of f and make its table:')}</p></div></div><div class="mb s">${M('f(x)=x-1+\\frac{4}{x+1}')}</div>
        <div class="card mt3"><span class="overline">${t('الحل المرجعي', 'Reference solution')}</span><div class="mt2" style="overflow-x:auto">${EMM.signTable({ xs: ['-\\infty', '-3', '-1', '1', '+\\infty'], rows: [{ label: "f'(x)", cells: ['', '+', '0', '-', '||', '-', '0', '+', ''] }, { label: 'f(x)', kind: 'var', cells: [{ v: '-\\infty', pos: 'bot' }, 'up', { v: '-6', pos: 'top' }, 'down', '||', 'down', { v: '2', pos: 'bot' }, 'up', { v: '+\\infty', pos: 'top' }] }] })}</div><div class="mb s">${M('\\lim_{x\\to -1^{-}}f(x)=-\\infty,\\quad \\lim_{x\\to -1^{+}}f(x)=+\\infty')}</div></div></div>
        ${ui.sec(t('ضع إشارة على ما كتبته فعلًا', 'Tick what you actually wrote'))}<div class="list as-scheme">${SCHEME.map((s, i) => `<button class="li" data-act="tick" data-v="${i}" aria-pressed="${!!on[i]}"><span class="check${on[i] ? ' on' : ''}">${on[i] ? ic('check', 's16') : ''}</span><span class="tx"><b>${T(s.s)}</b>${s.tex ? `<small>${M(s.tex)}</small>` : ''}</span><span class="tag ${on[i] ? 'pri' : ''}">${EM.n(s.m)}</span></button>`).join('')}</div>
        <div class="pad mt4 as-anim"><div class="card as-tot"><div class="grow"><span class="overline">${t('تقديرك لحلّك', 'Your marking')}</span><div class="as-big mt1">${mine}<span class="c3 t-label">/8</span></div>${ui.bar(mine / 8)}</div>${graded ? `<div class="grow" style="text-align:end"><span class="overline">${t('تقدير المصحح', 'Marker’s estimate')}</span><div class="as-big mt1 cacc">5<span class="c3 t-label">/8</span></div>${ui.bar(5 / 8, 'acc')}</div>` : ''}</div></div>
        ${graded ? `<div class="pad mt3">${ui.banner('clipcheck', t('المصحح لا يعطي «القيمة الممنوعة» إن لم تظهر في الجدول، ولا «النهايات» إن نقصت النهاية عند −1 من اليمين. هاتان أكثر ما يخسره الطلاب في هذا السؤال.', 'A marker gives no credit for “the forbidden value” unless it is in the table, nor “the limits” if the limit at −1 from the right is missing. These are the most common losses here.'), 'hint')}</div>` : `<p class="pad t-micro c3 mt3">${t('التصحيح الذاتي يدرّبك على قراءة السلّم كما يقرؤه المصحح.', 'Self-marking trains you to read the scheme the way a marker does.')}</p>`}`,
        foot: graded ? ui.btn(t('تدرّب على هذا السؤال', 'Practise this question'), { block: true, size: 'lg', go: 'ex-table', icon: 'play' }) : ui.btn(t('قارن بتقدير المصحح', 'Compare with the marker'), { block: true, size: 'lg', go: 'marking-sim', p: { graded: 1 }, icon: 'clipcheck' }) });
    },
    acts: { tick: (el) => { const on = EM.st.asTicks || [true, true, false, true, true]; on[+el.dataset.v] = !on[+el.dataset.v]; EM.st.asTicks = on.slice(); EM.refresh(); } },
  });
  EM.reg({
    id: 'exam-history', sec: 'assess', ar: 'سجل الامتحانات', en: 'Exam history', stages: ['bac'], alt: 'quiz-result', spec: 'SCR-ASM-14',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ title: t('سجل الامتحانات', 'Exam history'), body: ui.empty({ art: `<div class="art art-hero">${ART('exam', 140, 'paper', 'mute')}</div>`, title: t('لا امتحانات بعد', 'No exams yet'), body: t('أول امتحان تجريبي يعطيك علامة تقديرية وخريطة بما تراجعه. جزء واحد يكفي للبداية.', 'Your first mock exam gives an estimated mark and a map of what to review. One part is enough to start.'), btn: { label: t('ابدأ بجزء واحد', 'Start with one part'), go: 'exam-part', icon: 'play' } }) });
      const h = history();
      return ui.page({ title: t('سجل الامتحانات', 'Exam history'), large: true, sub: t('كل العلامات تقديرية', 'All marks are estimates'), body: `<div class="pad"><div class="card">${trendSVG(h, { h: 150 })}</div></div>
        ${ui.sec(t('المحاولات', 'Attempts'))}${ui.list(h.slice().reverse().map((e, i, arr) => { const prev = arr[i + 1]; return ui.li({ icon: 'paper', tile: i ? 'mute' : '', title: e.name, sub: `${e.l} · ${t('امتحان كامل', 'Full exam')}`, end: `<span class="num t-label" style="color:var(--ink)">${e.v}/200</span>${prev ? `<span class="delta ${e.v >= prev.v ? 'up' : 'dn'}">${EM.sgn(e.v - prev.v)}</span>` : ''}`, go: 'exam-report' }); }))}` });
    },
  });
})();
