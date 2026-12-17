/* EN.MATH L3 · tools (SCR-TLS-01..11): the Tools tab, calculator, the one keypad, step-by-step solver and its
   solution, check my work, unsupported input, graph lab, BAC function study, number & fraction models (G9), history.
   Everything runs on the device. Tools lock during quizzes, unit tests and mock exams. */
(function () {
  const { t, T, ui, ic, M, MB } = EM;
  const A = (ar, en) => ({ ar, en });
  /** a 3D illustration from js/art-ill.js, or a plain icon tile while that file is absent */
  /** maths with \hl{…} marks (the changed term); the spoken label comes from the unmarked formula */
  const label = (s) => (M(s.replace(/\\hl/g, '')).match(/aria-label="([^"]*)"/) || [])[1] || '';
  const HM = (s) => M(s).replace(/aria-label="[^"]*"/, () => `aria-label="${label(s)}"`);
  const HB = (s) => MB(s).replace(/aria-label="[^"]*"/, () => `aria-label="${label(s)}"`);
  /** a long line on a small phone shrinks a little (never below 78%) instead of hiding behind a scroll */
  const fitMath = (scope, sel) => scope.querySelectorAll(sel).forEach((mb) => { const m = mb.firstElementChild; if (!m) return; const f0 = parseFloat(getComputedStyle(m).fontSize); let f = f0; for (let i = 0; i < 4 && mb.scrollWidth > mb.clientWidth + 1 && f > f0 * 0.78; i++) { f = Math.max(f0 * 0.78, f * (mb.clientWidth - 2) / mb.scrollWidth); m.style.fontSize = f.toFixed(1) + 'px'; } });
  const ART = (name, size, fb, tile = '') => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, { size }) : fb ? `<span class="itile ${tile} tl-fb" style="width:${Math.round(size * 0.62)}px;height:${Math.round(size * 0.62)}px">${ic(fb, size >= 80 ? 's32' : 's24')}</span>` : '');

  EMI.add('zoomin', EMI.P('M10.5 4a6.5 6.5 0 1 1 0 13 6.5 6.5 0 0 1 0-13zM15.3 15.3 20 20M10.5 7.8v5.4M7.8 10.5h5.4'));
  EMI.add('zoomout', EMI.P('M10.5 4a6.5 6.5 0 1 1 0 13 6.5 6.5 0 0 1 0-13zM15.3 15.3 20 20M7.8 10.5h5.4'));
  EMI.add('fracbar', EMI.P('M5 12h14') + EMI.dot(12, 6.5, 1.7) + EMI.dot(12, 17.5, 1.7));

  /* ═══════════ number helpers (exact forms) ═══════════ */
  const gcd = (a, b) => (b ? gcd(b, a % b) : Math.abs(a));
  const toFrac = (v, maxD = 1000) => {
    if (!isFinite(v)) return null;
    for (let d = 1; d <= maxD; d++) { const n = Math.round(v * d); if (Math.abs(n / d - v) < 1e-9 * Math.max(1, Math.abs(v))) { const g = gcd(n, d) || 1; return [n / g, d / g]; } }
    return null;
  };
  const dec = (v) => { if (!isFinite(v)) return '—'; if (Math.abs(v) < 1e-12) return '0'; const a = Math.abs(v); const s = a >= 1e12 || a < 1e-6 ? v.toPrecision(6) : String(+v.toPrecision(10)); return s.replace('-', '−'); };
  /** rational → TeX (falls back to a short decimal) */
  const fr = (v) => { const f = toFrac(v); if (!f) return String(+v.toFixed(3)); const [n, d] = f; return d === 1 ? String(n) : `${n < 0 ? '-' : ''}\\frac{${Math.abs(n)}}{${d}}`; };
  const par = (v) => (v < 0 ? `\\left(${fr(v)}\\right)` : fr(v));
  const sqFree = (n) => { for (let k = 2; k * k <= n; k++) if (n % (k * k) === 0) return false; return true; };
  const simpRad = (n) => { let k = 1; for (let i = 2; i * i <= n; i++) while (n % (i * i) === 0) { n /= i * i; k *= i; } return [k, n]; };
  /** the calculator's exact form: integer, fraction, k√n, multiple of π */
  function exactTex(v) {
    if (!isFinite(v)) return null;
    if (Math.abs(v - Math.round(v)) < 1e-10) return String(Math.round(v));
    const f = toFrac(v, 1000); if (f) return fr(v);
    for (let n = 2; n <= 300; n++) {
      if (!sqFree(n)) continue; const q = toFrac(v / Math.sqrt(n), 60); if (!q) continue;
      const [p, d] = q, s = p < 0 ? '-' : '', ap = Math.abs(p);
      const top = `${ap === 1 ? '' : ap}\\sqrt{${n}}`;
      return d === 1 ? s + top : `${s}\\frac{${top}}{${d}}`;
    }
    const pq = toFrac(v / Math.PI, 24);
    if (pq) { const [p, d] = pq, s = p < 0 ? '-' : '', ap = Math.abs(p); const top = `${ap === 1 ? '' : ap}\\pi`; return d === 1 ? s + top : `${s}\\frac{${top}}{${d}}`; }
    return null;
  }
  const term = (k, v, first) => { if (Math.abs(k) < 1e-12) return ''; const s = k < 0 ? '-' : first ? '' : '+'; const ak = Math.abs(k); return s + (v && Math.abs(ak - 1) < 1e-12 ? '' : fr(ak)) + v; };
  const polyL = (a, b, c) => { let s = term(a, 'x^{2}', true); s += term(b, 'x', !s); s += term(c, '', !s); return s || '0'; };
  const polyTex = (a, b, c) => `${polyL(a, b, c)}=0`;
  const rand = (n) => Math.floor(Math.random() * n);

  /* ═══════════ the solver's reading of an equation (prototype-sized engine) ═══════════ */
  function analyse(lin) {
    if (!lin) return { k: 'empty' };
    const parts = lin.split('=');
    if (parts.length !== 2 || !parts[0] || !parts[1]) return { k: 'noeq' };
    if (/[^0-9x+\-*/^().]/.test(lin.replace(/sqrt|pi/g, '').replace('=', ''))) return { k: 'unsup' };
    const g = (x) => EM.evalLin(parts[0], x) - EM.evalLin(parts[1], x);
    const c = g(0), p1 = g(1), m1 = g(-1);
    if (![c, p1, m1].every(isFinite)) return { k: 'unsup' };
    const a = (p1 + m1) / 2 - c, b = (p1 - m1) / 2;
    const fit = [2, 3, -2.5, 0.7].every((x) => { const v = g(x); return isFinite(v) && Math.abs(v - (a * x * x + b * x + c)) < 1e-7 * Math.max(1, Math.abs(v)); });
    if (!fit) return { k: 'unsup' };
    const r = (v) => (Math.abs(v) < 1e-10 ? 0 : +v.toFixed(10));
    if (r(a) === 0 && r(b) === 0) return { k: 'novar' };
    return { k: r(a) ? 'quad' : 'lin', a: r(a), b: r(b), c: r(c) };
  }
  const rootsOf = (r) => {
    if (!r || (r.k !== 'quad' && r.k !== 'lin')) return null;
    if (r.k === 'lin') return [-r.c / r.b];
    const D = r.b * r.b - 4 * r.a * r.c;
    if (D < -1e-12) return []; if (Math.abs(D) < 1e-12) return [-r.b / (2 * r.a)];
    const s = Math.sqrt(D); return [(-r.b - s) / (2 * r.a), (-r.b + s) / (2 * r.a)].sort((u, v) => u - v);
  };
  const sameSet = (u, v) => u && v && u.length === v.length && u.every((x, i) => Math.abs(x - v[i]) < 1e-9);
  const setTex = (rs) => (rs.length ? `S=\\{${rs.map(fr).join(',\\ ')}\\}` : 'S=\\emptyset');
  const KIND_TXT = { quad: A('معادلة من الدرجة الثانية', 'Quadratic equation'), lin: A('معادلة من الدرجة الأولى', 'Linear equation'), noeq: A('أكمل المعادلة: ينقصها الطرف الآخر بعد =', 'Finish the equation: it needs "=" and a right side'), unsup: A('خارج ما يحلّه المحلّل الآن', 'Outside what the solver handles now'), novar: A('لا يوجد مجهول x', 'There is no unknown x'), empty: A('اكتب معادلة', 'Type an equation') };

  /* ═══════════ fixtures ═══════════ */
  EM.data.tools = {
    cleared: { g9: false, bac: false },
    history: {
      g9: [
        { id: 'h1', kind: 'calc', day: 0, time: '16:40', tex: '\\frac{2}{3}+\\frac{1}{4}', res: '\\frac{11}{12}', go: 'calc', p: { expr: ['2', '/', '3', '+', '1', '/', '4'] } },
        { id: 'h2', kind: 'solve', day: 0, time: '16:12', tex: 'x^{2}-7x+12=0', res: 'x=3,\\ x=4', go: 'solution', p: { a: 1, b: -7, c: 12 } },
        { id: 'h3', kind: 'check', day: 1, time: '19:05', tex: '3(x-2)=2x+5', res: A('خطأ في السطر 2', 'Error on line 2'), go: 'check-work' },
        { id: 'h4', kind: 'graph', day: 1, time: '18:30', tex: 'y=2x-1', res: A('مستقيم يمر بالنقطة (0, −1)', 'A line through (0, −1)'), go: 'graph-lab' },
        { id: 'h5', kind: 'calc', day: 3, time: '17:20', tex: '\\sqrt{8}', res: '2\\sqrt{2}', go: 'calc', p: { expr: ['sqrt(', '8'] } },
      ],
      bac: [
        { id: 'b1', kind: 'study', day: 0, time: '21:10', tex: 'f(x)=x-1+\\frac{4}{x+1}', res: A('دراسة كاملة · 6 خطوات', 'Full study · 6 steps'), go: 'fn-study' },
        { id: 'b2', kind: 'solve', day: 0, time: '20:45', tex: '2x^{2}-5x+3=0', res: 'S=\\{1,\\ \\frac{3}{2}\\}', go: 'solution', p: { a: 2, b: -5, c: 3 } },
        { id: 'b3', kind: 'calc', day: 1, time: '22:02', tex: '\\ln e^{2}', res: '2', go: 'calc', p: { expr: ['ln(', 'e', '^2', ')'] } },
        { id: 'b4', kind: 'graph', day: 1, time: '21:30', tex: 'g(x)=e^{x}', res: A('مع f على المحاور نفسها', 'With f on the same axes'), go: 'graph-lab' },
        { id: 'b5', kind: 'calc', day: 4, time: '18:15', tex: '\\sqrt{12}', res: '2\\sqrt{3}', go: 'calc', p: { expr: ['sqrt(', '1', '2'] } },
      ],
    },
  };
  const H_IC = { calc: ['calc', ''], solve: ['steps', 'acc'], check: ['clipcheck', 'hint'], graph: ['graph', 'ok'], study: ['fx', 'gold'] };
  const dayTxt = (d) => (d === 0 ? t('اليوم', 'Today') : d === 1 ? t('أمس', 'Yesterday') : t('هذا الأسبوع', 'This week'));
  const histLi = (h) => ui.li({ icon: H_IC[h.kind][0], tile: H_IC[h.kind][1], sm: true, title: M(h.tex), sub: typeof h.res === 'string' ? `${t('الناتج', 'Result')} ${M(h.res)}` : T(h.res), end: `<span class="num">${h.time}</span>`, go: h.go, p: h.p });

  EM.css(`
  .tl-hero { display:block; width:calc(100% - 2 * var(--gutter)); margin:0 var(--gutter); text-align:start; border-radius:var(--r-lg); padding:var(--s5); background:var(--pri); color:var(--on-pri); position:relative; overflow:hidden; transition: transform var(--d-sm) var(--e-std); }
  .tl-hero:active { transform: scale(.985); }
  .tl-hero .overline { color:inherit; opacity:.78; display:flex; align-items:center; gap:6px; }
  .tl-hero h2 { font:600 var(--t-h2)/1.35 var(--f-display); margin-top:6px; max-width:24ch; position:relative; }
  .tl-hero .tl-eq { margin-top:var(--s4); background:color-mix(in srgb, var(--on-pri) 13%, transparent); border-radius:var(--r-sm); padding:var(--s3); display:flex; justify-content:center; position:relative; }
  .tl-hero .tl-eq .m { color:inherit; font-size:1.4rem; }
  .tl-hero .tl-go { margin-top:var(--s4); display:inline-flex; align-items:center; gap:8px; background:var(--on-pri); color:var(--pri); border-radius:var(--r-full); min-height:44px; padding:0 var(--s4); font-weight:600; font-size:var(--t-label-s); position:relative; }
  .tl-hero .tl-deco { position:absolute; width:180px; height:180px; inset-inline-end:-46px; top:-52px; opacity:.13; animation: spin 60s linear infinite; }
  [data-motion=reduced] .tl-hero .tl-deco { animation:none; }
  .tl-grid { display:grid; grid-template-columns:1fr 1fr; gap:var(--s3); padding:0 var(--gutter); }
  [data-fs-large] .tl-grid { grid-template-columns:1fr; }
  .tl-tool { background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); padding:var(--s4); display:flex; flex-direction:column; align-items:flex-start; gap:var(--s3); text-align:start; min-height:148px; position:relative; transition: transform var(--d-sm) var(--e-std), border-color var(--d-sm); }
  .tl-tool:hover { border-color:var(--line-2); } .tl-tool:active:not([disabled]) { transform:scale(.97); }
  .tl-tool b { font-weight:600; font-size:var(--t-body-s); line-height:1.35; display:block; }
  .tl-tool small { color:var(--ink-2); font-size:var(--t-micro); line-height:1.45; display:block; margin-top:2px; }
  .tl-tool .tl-pv { margin-top:auto; color:var(--ink-2); font-size:.95rem; direction:ltr; }
  .tl-tool .tl-pv .m { font-size:1rem; color:var(--ink-2); }
  .tl-tool[disabled], .tl-hero[disabled] { opacity:.5; cursor:not-allowed; }
  .tl-tool .tl-lk { position:absolute; top:var(--s3); inset-inline-end:var(--s3); color:var(--ink-3); }
  .tl-lockbar { margin:0 var(--gutter) var(--s4); border-radius:var(--r-md); padding:var(--s4); background:var(--acc-cont); color:var(--on-acc-cont); display:flex; gap:var(--s3); align-items:flex-start; animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-lockbar b { display:block; font-weight:600; }
  .tl-lockbar p { font-size:var(--t-label-s); line-height:1.5; margin-top:2px; }
  .tl-lockbar .btn { margin-top:var(--s3); }
  .tl-calc-body { display:flex; flex-direction:column; padding-bottom:var(--s2); }
  .tl-calc-modes { display:flex; align-items:center; justify-content:space-between; gap:var(--s2); padding:0 var(--gutter) var(--s2); }
  .tl-calc-modes .segc { width:184px; }
  .tl-deg { min-height:40px; padding:0 12px; border-radius:var(--r-full); border:1px solid var(--line-2); font:600 12px var(--f-latin); color:var(--ink-2); letter-spacing:.04em; }
  .tl-tape { padding:0 var(--gutter); margin-top:auto; direction:ltr; display:flex; flex-direction:column; align-items:flex-end; }
  .tl-tape button { min-height:40px; display:flex; align-items:center; gap:8px; font:400 1rem var(--f-math); color:var(--ink-3); border-radius:8px; padding:0 6px; animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-tape button:hover { background:var(--surface-2); }
  .tl-tape .m { font-size:1rem; color:var(--ink-3); }
  .tl-res-row { display:flex; align-items:center; gap:var(--s2); width:100%; justify-content:space-between; min-height:64px; }
  .calc-disp .res .m { font-size:2.3rem; color:var(--ink); }
  .calc-disp .res.tl-new { animation: pop var(--d-md) var(--e-spring) both; }
  .calc-disp .res.tl-err { font:500 var(--t-body-s) var(--f-body); color:var(--bad); }
  .calc-disp .res.tl-prev { color:var(--ink-3); font-size:1.75rem; }
  .calc-disp .res.tl-prev .m { color:var(--ink-3); font-size:1.75rem; }
  .tl-ghost { color:var(--ink-3); opacity:.6; }
  .tl-alt { min-height:28px; font:500 var(--t-label-s) var(--f-latin); color:var(--ink-3); display:flex; align-items:center; gap:6px; }
  .tl-alt .m { font-size:1.05rem; color:var(--ink-2); }
  .tl-shake { animation: shake .32s; }
  .tl-pad { background:var(--surface-2); border-radius:var(--r-lg) var(--r-lg) 0 0; flex:none; box-shadow: 0 -1px 0 var(--line); }
  .tl-fnrow { display:flex; gap:6px; overflow-x:auto; padding:var(--s3) var(--s3) 0; direction:ltr; scrollbar-width:none; }
  .tl-fnrow::-webkit-scrollbar { display:none; }
  .tl-fnrow button { flex:none; min-height:40px; min-width:48px; padding:0 12px; border-radius:10px; background:var(--surface-3); font:400 1.02rem var(--f-math); color:var(--ink); }
  .tl-fnrow button:active { transform: scale(.96); }
  .tl-pad .calc-keys { background:transparent; border-radius:0; }
  .calc-keys .key.tl-sd { font:600 .82rem var(--f-latin); color:var(--pri); }
  .key.ent.tl-busy { color:transparent; position:relative; pointer-events:none; }
  .key.ent.tl-busy::after { content:''; position:absolute; inset:0; margin:auto; width:20px; height:20px; border-radius:50%; border:2.5px solid var(--on-pri); border-top-color:transparent; animation: spin .8s linear infinite; }
  .tl-dock { flex:none; background:var(--surface-2); border-top:1px solid var(--line); }
  .tl-dock .kp { border-top:0; }
  .tl-kbar { display:flex; align-items:center; gap:6px; padding:8px 10px 0; direction:ltr; }
  .tl-kbar .tl-qk { min-width:48px; min-height:40px; border-radius:10px; background:var(--surface); box-shadow:0 1px 0 var(--line-2); font:400 1.15rem var(--f-math); color:var(--ink); padding:0 10px; }
  .tl-kbar .tl-qk:active { transform: translateY(1px); box-shadow:none; }
  .tl-kbar span { flex:1; text-align:right; font-size:var(--t-micro); color:var(--ink-3); direction:rtl; }
  [dir=ltr] .tl-kbar span { direction:ltr; }
  .tl-field { padding:0 var(--gutter); }
  .tl-field > .overline { display:block; margin-bottom:var(--s2); }
  .tl-type { display:flex; align-items:center; gap:var(--s2); margin-top:var(--s3); font-size:var(--t-label-s); color:var(--ink-2); min-height:24px; }
  .tl-type i { width:8px; height:8px; border-radius:50%; background:var(--ok); flex:none; transition: background var(--d-sm); }
  .tl-type.warn i { background:var(--hint); } .tl-type.idle i { background:var(--line-2); }
  .tl-ex { margin-top:var(--s5); }
  .tl-ex .chips { padding:4px 0; flex-wrap:wrap; overflow:visible; }
  .tl-ex .chip { min-height:40px; }
  .tl-ex .chip .m { font-size:.98rem; }
  .tl-inl { margin-top:var(--s4); animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-inl .btn { margin-top:var(--s2); }
  .tl-working { display:flex; flex-direction:column; align-items:center; gap:var(--s3); padding:var(--s7) var(--gutter); text-align:center; }
  .tl-working .spinner { width:36px; height:36px; }
  .tl-prob { margin:0 var(--gutter); }
  .tl-prob .overline { display:flex; align-items:center; justify-content:space-between; gap:var(--s2); }
  .tl-steps { padding:var(--s5) var(--gutter) 0; }
  .tl-steps .step .rule { margin-bottom:2px; }
  .tl-steps .step .mb { padding:2px 0; }
  .tl-steps .step.locked .n { border-color:var(--line-2); color:var(--ink-3); }
  .tl-steps .step.locked p { font-size:var(--t-label-s); color:var(--ink-3); padding-top:4px; }
  [dir=rtl] .tl-steps .step .mb > .m, [dir=rtl] .tl-fs .tl-line .mb > .m { margin-left:auto; }
  .tl-steps .step .mb, .tl-fs .tl-line .mb { justify-content:flex-start; }
  .tl-whyb { font-size:var(--t-label-s); font-weight:600; color:var(--pri); min-height:40px; display:inline-flex; align-items:center; gap:4px; }
  .tl-whyb .ico { transition: transform var(--d-sm) var(--e-std); }
  .tl-whyb[aria-expanded=true] .ico { transform: rotate(180deg); }
  .tl-why { font-size:var(--t-body-s); color:var(--ink-2); line-height:1.65; background:var(--surface-2); border-radius:var(--r-sm); padding:var(--s3); animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-why[hidden] { display:none; }
  .tl-final { margin:var(--s2) var(--gutter) 0; animation: pop var(--d-lg) var(--e-spring) both; }
  .tl-final .grow { display:flex; flex-direction:column; gap:2px; }
  .tl-final small { font-size:var(--t-micro); opacity:.85; }
  .tl-gcard svg.graph, .tl-gwrap svg.graph, .tl-fs svg.graph { overflow:hidden; }
  .tl-gcard { margin:var(--s4) var(--gutter) 0; animation: fade-up var(--d-lg) var(--e-dec) both; }
  .tl-gcard p { font-size:var(--t-label-s); color:var(--ink-2); margin-top:var(--s2); text-align:center; }
  .tl-note { margin:0 var(--gutter); background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); overflow:hidden; }
  .tl-ln { display:flex; align-items:center; gap:var(--s3); min-height:58px; padding:var(--s2) var(--s4); position:relative; }
  .tl-ln + .tl-ln { border-top:1px dashed var(--line); }
  .tl-ln .n { font:600 12px var(--f-latin); color:var(--ink-3); width:16px; flex:none; text-align:center; }
  .tl-ln .tl-mx { flex:1; display:flex; justify-content:center; min-width:0; overflow-x:auto; }
  .tl-ln .m { font-size:1.22rem; }
  .tl-ln .st { flex:none; width:28px; height:28px; border-radius:50%; display:grid; place-items:center; }
  .tl-ln .st.ok { background:var(--ok-cont); color:var(--ok); } .tl-ln .st.bad { background:var(--bad); color:var(--surface); } .tl-ln .st.hint { background:var(--hint-cont); color:var(--hint); }
  .tl-ln.bad { background:var(--bad-cont); animation: shake .42s .5s both; }
  .tl-ln.bad::before { content:''; position:absolute; inset-block:0; inset-inline-start:0; width:4px; background:var(--bad); }
  .tl-ln.after { opacity:.5; }
  .tl-ln .tl-del { margin-inline-start:-8px; }
  .tl-callout { padding:var(--s3) var(--s4) var(--s4); background:var(--bad-cont); color:var(--on-bad-cont); font-size:var(--t-body-s); line-height:1.6; border-top:1px solid color-mix(in srgb, var(--bad) 25%, transparent); }
  .tl-callout .m { color:inherit; }
  .tl-gwrap { margin:0 var(--gutter); position:relative; }
  .tl-gwrap .graph { touch-action:none; cursor:crosshair; display:block; }
  .tl-zoom { position:absolute; top:10px; right:10px; display:flex; flex-direction:column; gap:6px; }
  .tl-zoom .ibtn { width:40px; height:40px; background:var(--surface); box-shadow:var(--e1); border:1px solid var(--line); }
  .tl-zoom .ibtn::after { content:''; position:absolute; inset:-4px; }
  .graph .g-line.tl-guide { stroke:var(--ink-3); stroke-dasharray:3 4; stroke-width:1.2; }
  .tl-read { display:grid; grid-template-columns:repeat(3, 1fr); gap:var(--s2); margin:var(--s3) var(--gutter) 0; }
  .tl-read > div { background:var(--surface-2); border-radius:var(--r-sm); padding:var(--s2) var(--s3); min-width:0; }
  .tl-read small { display:block; color:var(--ink-3); font-size:var(--t-micro); }
  .tl-read b { display:block; font:600 .98rem var(--f-latin); font-variant-numeric:tabular-nums; direction:ltr; text-align:start; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
  .tl-read .tl-tan { grid-column: 1 / -1; display:flex; align-items:center; justify-content:space-between; gap:var(--s2); background:var(--acc-cont); color:var(--on-acc-cont); }
  .tl-read .tl-tan .m { font-size:1.05rem; color:inherit; }
  .tl-ctl { display:flex; gap:var(--s2); padding:var(--s3) var(--gutter) 0; flex-wrap:wrap; }
  .tl-ctl .chip { min-height:40px; }
  .tl-fn { display:flex; align-items:center; gap:var(--s3); min-height:56px; padding:0 var(--s2) 0 var(--s4); }
  [dir=rtl] .tl-fn { padding:0 var(--s4) 0 var(--s2); }
  .tl-fn + .tl-fn { border-top:1px solid var(--line); }
  .tl-fn .sw { width:20px; height:4px; border-radius:2px; flex:none; }
  .tl-fn .tl-mx { flex:1; min-width:0; overflow-x:auto; display:flex; }
  .tl-fn .m { font-size:1.08rem; }
  .tl-fn.off .tl-mx, .tl-fn.off .sw { opacity:.35; }
  .tl-add { display:flex; align-items:center; justify-content:center; gap:var(--s2); width:100%; min-height:52px; border-top:1px solid var(--line); color:var(--pri); font-weight:600; font-size:var(--t-label-s); }
  .tl-add[disabled] { color:var(--ink-3); }
  .tl-sl { display:flex; align-items:center; gap:var(--s3); direction:ltr; padding:0 var(--gutter); min-height:52px; }
  .tl-sl label { font:italic 600 1.08rem var(--f-math); width:26px; text-align:center; color:var(--ink-2); }
  .tl-sl .v { font:600 .95rem var(--f-latin); width:44px; text-align:center; font-variant-numeric:tabular-nums; }
  .tl-fs-pin { margin:0 var(--gutter); padding:var(--s1) var(--s3); border-radius:var(--r-md); background:var(--pri-soft); }
  .tl-fs-pin .mb > .m { font-size:1.35rem; }
  .tl-fs-nav { display:flex; gap:6px; padding:var(--s3) var(--gutter) 0; }
  .tl-fs-nav button { flex:1; min-width:0; min-height:54px; border-radius:12px; border:1.5px solid var(--line-2); display:flex; flex-direction:column; align-items:center; justify-content:center; gap:2px; color:var(--ink-3); transition: all var(--d-md) var(--e-std); }
  .tl-fs-nav button b { font:700 12px var(--f-latin); }
  .tl-fs-nav button small { font-size:10.5px; font-weight:600; line-height:1.2; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; max-width:100%; padding:0 2px; }
  .tl-fs-nav button.on { border-color:var(--pri); color:var(--pri); background:var(--pri-soft); }
  .tl-fs-nav button.done { border-color:transparent; background:var(--pri-cont); color:var(--on-pri-cont); }
  .tl-fs-nav button[disabled] { opacity:.55; }
  .tl-fs { padding:var(--s5) var(--gutter) 0; animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-fs .t-h2 + p { margin-top:4px; }
  .tl-pred { margin-top:var(--s4); }
  .tl-pred .overline { display:block; margin-bottom:var(--s2); }
  .tl-pred .opts { display:grid; grid-template-columns:repeat(3, 1fr); }
  .tl-pred .opt { justify-content:center; min-height:56px; }
  .tl-lines { margin-top:var(--s4); display:flex; flex-direction:column; gap:var(--s2); }
  .tl-line { background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); padding:var(--s2) var(--s4); animation: fade-up var(--d-md) var(--e-dec) both; }
  .tl-line .tag { margin-top:var(--s2); }
  .tl-line .mb > .m { font-size:1.25rem; }
  .tl-dbl { position:relative; }
  .tl-dbl { z-index:3; }
  .tl-dbl > span { position:absolute; width:max-content; white-space:nowrap; z-index:3; background:var(--surface); padding:0 2px; border-radius:4px; }
  .tl-dbl > .l { right:calc(50% + 4px); bottom:6px; } .tl-dbl > .r { left:calc(50% + 4px); top:6px; }
  .tl-legend { display:flex; gap:var(--s4); flex-wrap:wrap; justify-content:center; margin-top:var(--s3); font-size:var(--t-micro); color:var(--ink-2); }
  .tl-legend i { display:inline-block; width:18px; height:3px; border-radius:2px; vertical-align:middle; margin-inline-end:6px; }
  .tl-legend i.d { background:repeating-linear-gradient(90deg, var(--bad) 0 4px, transparent 4px 7px) !important; }
  .tl-mdl { padding:0 var(--gutter); }
  .tl-fin { display:flex; align-items:center; justify-content:center; gap:var(--s5); }
  .tl-fin .stepper { flex-direction:column; gap:4px; }
  .tl-fin .stepper small { font-size:var(--t-micro); color:var(--ink-3); }
  .tl-fin .tl-big .m { font-size:2.6rem; }
  .tl-bars { display:flex; flex-direction:column; gap:6px; direction:ltr; }
  .tl-bar { display:flex; height:40px; border-radius:var(--r-xs); overflow:hidden; border:2px solid var(--ink-2); }
  .tl-bar i { flex:1; border-inline-end:1.5px solid var(--ink-3); transition: background var(--d-md) var(--e-std); }
  .tl-bar i:last-child { border-inline-end:0; } .tl-bar i.on { background:var(--pri); }
  .tl-nl { width:100%; height:auto; overflow:visible; }
  .tl-nl .ax { stroke:var(--ink-2); stroke-width:1.6; } .tl-nl .tk { stroke:var(--ink-3); stroke-width:1.2; } .tl-nl .tk.big { stroke:var(--ink-2); stroke-width:1.8; }
  .tl-nl text { font:500 11px var(--f-latin); fill:var(--ink-2); }
  .tl-nl .pt { fill:var(--pri); stroke:var(--surface); stroke-width:3; transition: cx var(--d-lg) var(--e-spring); }
  .tl-facts { display:grid; grid-template-columns:1fr 1fr; gap:var(--s2); margin-top:var(--s4); }
  .tl-facts > div { background:var(--surface-2); border-radius:var(--r-sm); padding:var(--s3); }
  .tl-facts small { display:block; font-size:var(--t-micro); color:var(--ink-3); }
  .tl-facts b { display:block; margin-top:2px; font:600 1rem var(--f-latin); direction:ltr; text-align:start; }
  .tl-facts .m { font-size:1.1rem; }
  .tl-hist-day { padding:var(--s5) var(--gutter) var(--s2); font-size:var(--t-label-s); font-weight:600; color:var(--ink-3); }
  `);

  /* ── L3.3 premium layer for tools: 3D art, bento hub, tactile keys, timeline solutions ── */
  EM.css(`
  .tl-fb { border-radius:30%; }
  .tl-hero { background: radial-gradient(120% 90% at 0% 0%, color-mix(in srgb, var(--on-pri) 16%, transparent), transparent 55%), linear-gradient(150deg, var(--pri), var(--pri-2)); box-shadow: inset 0 1px 0 rgb(255 255 255 / .2), 0 18px 34px -18px color-mix(in srgb, var(--pri) 85%, transparent); isolation:isolate; }
  .tl-hero .tl-hart { position:absolute; top:4px; inset-inline-end:2px; pointer-events:none; z-index:-1; filter: drop-shadow(0 12px 14px rgb(0 0 0 / .2)); }
  .tl-hero .overline, .tl-hero h2 { max-width: calc(100% - 100px); }
  .tl-hero .tl-eq { border:1px solid color-mix(in srgb, var(--on-pri) 18%, transparent); backdrop-filter: blur(6px); -webkit-backdrop-filter: blur(6px); }
  .tl-hero .tl-go { box-shadow: 0 8px 16px -10px rgb(0 0 0 / .45); }
  .tl-hero:hover { transform: translateY(-1px); }
  .tl-tool { --tl-c: var(--pri); border-radius:var(--r-lg); padding:var(--s3) var(--s4) var(--s4); gap:var(--s2); min-height:0; overflow:hidden; isolation:isolate; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-md) var(--e-std), border-color var(--d-sm); }
  .tl-tool::before { content:''; position:absolute; z-index:-1; width:150px; height:150px; border-radius:50%; top:-56px; inset-inline-start:-40px; background: radial-gradient(closest-side, color-mix(in srgb, var(--tl-c) 20%, transparent), transparent); }
  .tl-tool.t-acc { --tl-c: var(--acc); } .tl-tool.t-hint { --tl-c: var(--hint); } .tl-tool.t-ok { --tl-c: var(--ok); } .tl-tool.t-gold { --tl-c: var(--gold); }
  .tl-tool:hover { transform: translateY(-2px); box-shadow: var(--hl), var(--e2); }
  .tl-tool:active:not([disabled]) { transform: scale(.97); transition-duration: 90ms; }
  .tl-tool .tl-art { display:grid; place-items:center; width:76px; height:76px; margin-inline-start:-6px; }
  .tl-tool .tl-art .art { filter: drop-shadow(0 8px 10px rgb(0 0 0 / .14)); }
  .tl-tool .tl-bd { display:flex; flex-direction:column; gap:var(--s2); flex:1; width:100%; }
  .tl-tool .tl-pv { margin-top:auto; padding:4px 10px; border-radius:var(--r-full); background: color-mix(in srgb, var(--tl-c) 9%, var(--surface-2)); text-align:center; overflow:hidden; white-space:nowrap; }
  .tl-tool .tl-pv svg { display:inline-block; vertical-align:middle; }
  .tl-tool.wide { grid-column: 1 / -1; flex-direction:row; align-items:center; gap:var(--s3); padding:var(--s3) var(--s4); }
  .tl-tool.wide .tl-art { order:2; width:92px; height:92px; margin:0 -6px 0 0; }
  .tl-tool.wide .tl-pv { align-self:flex-start; }
  .tl-util { display:grid; grid-template-columns:1fr 1fr; gap:var(--s3); padding:0 var(--gutter); margin-top:var(--s3); }
  .tl-ut { display:flex; align-items:center; gap:var(--s2); padding:var(--s2) var(--s3); border-radius:var(--r-md); background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); text-align:start; min-height:64px; transition: transform var(--d-md) var(--e-spring2); }
  .tl-ut:active:not([disabled]) { transform: scale(.97); }
  .tl-ut[disabled] { opacity:.5; }
  .tl-ut .tl-ua { width:44px; height:44px; display:grid; place-items:center; flex:none; }
  .tl-ut b { display:block; font-weight:600; font-size:var(--t-label-s); line-height:1.3; }
  .tl-ut small { display:block; color:var(--ink-2); font-size:var(--t-micro); line-height:1.35; margin-top:1px; }
  .tl-safe { display:flex; gap:var(--s3); align-items:center; margin:var(--s5) var(--gutter) 0; padding:var(--s3) var(--s4); border-radius:var(--r-md); background:var(--surface-2); }
  .tl-safe b { display:block; font-weight:600; font-size:var(--t-body-s); }
  .tl-safe span { display:block; color:var(--ink-2); font-size:var(--t-label-s); line-height:1.5; margin-top:2px; }
  .tl-safe .art, .tl-safe .tl-fb { flex:none; }
  @media (max-width: 359px) { .tl-ut small { display:none; } .tl-tool.wide .tl-art { width:76px; height:76px; } }
  /* calculator */
  .tl-calc-modes { padding-top:var(--s1); }
  .tl-screen { margin:auto var(--gutter) var(--s3); border-radius:var(--r-lg); background: linear-gradient(180deg, var(--surface), color-mix(in srgb, var(--surface-2) 55%, var(--surface))); border:1px solid var(--line); box-shadow: var(--hl), var(--e1), inset 0 -16px 28px -24px color-mix(in srgb, var(--pri) 60%, transparent); overflow:hidden; }
  .tl-screen .tl-tape { margin-top:0; padding:var(--s1) var(--s3) var(--s1); border-bottom:1px dashed var(--line); }
  .tl-screen .tl-tape:empty { display:none; }
  .tl-screen .tl-tape button { min-height:34px; }
  .tl-screen .calc-disp { padding:var(--s2) var(--s4) var(--s3); }
  .tl-screen .tl-res-row { min-height:58px; }
  @media (max-height: 800px) { .tl-tape button:first-child:nth-last-child(3) { display:none; } }
  /* short phones: the result must stay in view above the keys; the tape lives behind the History button */
  @media (max-height: 720px) { .tl-screen .tl-tape { display:none; } .tl-screen .calc-disp { gap:2px; padding:var(--s2) var(--s3); } .tl-screen .calc-disp .expr { font-size:1.2rem; } .tl-screen .tl-res-row { min-height:44px; } .calc-disp .res .m { font-size:1.9rem; } .tl-alt { min-height:20px; } .tl-calc-modes { padding-bottom:var(--s1); } .tl-calc-modes .segc button { min-height:36px; } .tl-deg { min-height:36px; } }
  .tl-pad { background: linear-gradient(180deg, var(--surface-2), color-mix(in srgb, var(--surface-3) 50%, var(--surface-2))); box-shadow: 0 -1px 0 var(--line), 0 -14px 30px -22px rgb(0 0 0 / .3); }
  .tl-fnrow button { background:var(--surface); box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--ink) 7%, transparent), var(--hl); border-radius:12px; transition: transform 70ms var(--e-std); }
  .tl-pad .calc-keys { gap:9px; }
  .tl-pad .calc-keys .key { min-height:54px; border-radius:16px; font:500 1.35rem/1 var(--f-latin); background:var(--surface); color:var(--ink); box-shadow: inset 0 -3px 0 color-mix(in srgb, var(--ink) 8%, transparent), 0 1px 2px rgb(0 0 0 / .06), var(--hl); transition: transform 70ms var(--e-std), box-shadow 70ms var(--e-std), background var(--d-sm); }
  .tl-pad .calc-keys .key:active { transform: translateY(2px) scale(.97); box-shadow: inset 0 -1px 0 color-mix(in srgb, var(--ink) 8%, transparent); }
  .tl-pad .calc-keys .key.op { background:var(--pri-soft); color:var(--pri); font-size:1.5rem; }
  .tl-pad .calc-keys .key.fn { background:var(--surface-3); color:var(--ink-2); font-size:1.12rem; }
  .tl-pad .calc-keys .key.clr { background:var(--bad-cont); color:var(--bad); font:700 1rem var(--f-latin); }
  .tl-pad .calc-keys .key.tl-sd { color:var(--pri); font:700 .82rem var(--f-latin); }
  .tl-pad .calc-keys .key.eq { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 80%, #fff), var(--pri)); color:var(--on-pri); font-size:1.6rem; box-shadow: inset 0 -3px 0 rgb(0 0 0 / .18), 0 10px 18px -10px color-mix(in srgb, var(--pri) 85%, transparent); }
  @media (max-width: 359px), (max-height: 700px) { .tl-pad .calc-keys { gap:7px; } .tl-pad .calc-keys .key { min-height:46px; border-radius:14px; } }
  /* the keypad dock (solver, check my work, keypad) */
  .tl-dock { background: linear-gradient(180deg, var(--surface-2), color-mix(in srgb, var(--surface-3) 45%, var(--surface-2))); box-shadow: 0 -14px 30px -22px rgb(0 0 0 / .3); }
  .tl-dock .kp { background:transparent; }
  .tl-dock .key { border-radius:13px; box-shadow: inset 0 -2.5px 0 color-mix(in srgb, var(--ink) 8%, transparent), 0 1px 2px rgb(0 0 0 / .05); transition: transform 70ms var(--e-std), box-shadow 70ms var(--e-std); }
  .tl-dock .key:active { transform: translateY(2px) scale(.97); box-shadow: inset 0 -1px 0 color-mix(in srgb, var(--ink) 8%, transparent); }
  .tl-dock .key.ent { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 80%, #fff), var(--pri)); box-shadow: inset 0 -2.5px 0 rgb(0 0 0 / .18), 0 8px 14px -9px color-mix(in srgb, var(--pri) 85%, transparent); }
  .tl-kbar .tl-qk { box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--ink) 8%, transparent), var(--hl); }
  .tl-fhd { display:flex; align-items:center; justify-content:space-between; gap:var(--s2); margin-bottom:var(--s1); }
  .tl-fhd .overline { margin:0; }
  .tl-fhd .art, .tl-fhd .tl-fb { margin-block:-10px -4px; }
  /* solution: a timeline of equation cards */
  .tl-prob { background: linear-gradient(135deg, var(--pri-soft), var(--surface) 72%); border-color: color-mix(in srgb, var(--pri) 18%, var(--line)); }
  .tl-hasart { padding-inline-end:92px; }
  .tl-hasart .tl-part { position:absolute; inset-inline-end:10px; top:50%; transform:translateY(-50%); }
  .tl-steps .steps-tl::before { width:2.5px; border-radius:2px; background: linear-gradient(var(--pri), color-mix(in srgb, var(--pri) 20%, var(--line))); }
  .tl-steps .step { padding:0; margin-bottom:var(--s3); }
  .tl-steps .step.done { background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); padding:var(--s3) var(--s4) var(--s1); box-shadow: var(--hl), var(--e1); }
  .tl-steps .step.done .n { top:12px; box-shadow: 0 0 0 4px var(--bg), 0 4px 10px -4px color-mix(in srgb, var(--pri) 80%, transparent); }
  .tl-steps .step.done > .mb { background:var(--surface-2); border-radius:10px; padding:6px 12px; margin:6px 0; }
  .tl-steps .step.done .mb > .m { font-size:1.22rem; }
  /* one step = one transformation: rule name and «why» on one row, the lines on one slate, the changed term in the accent */
  .tl-steps .step.tl-old, .tl-steps .step.tl-old .tl-why { animation:none; }
  .tl-steps .step.done.tl-cur { border-color: color-mix(in srgb, var(--pri) 34%, var(--line)); }
  .tl-sh { display:flex; align-items:center; justify-content:space-between; gap:var(--s2); min-height:28px; }
  .tl-sh .tl-whyb { min-height:40px; margin-block:-6px; margin-inline-end:-8px; padding-inline:8px; border-radius:var(--r-full); }
  .tl-slate { display:flex; flex-direction:column; gap:2px; margin:var(--s2) 0 var(--s2); padding:6px 12px; border-radius:12px; background:var(--surface-2); }
  .tl-slate .mb { padding:3px 0; }
  .tl-slate .mb + .mb { border-top:1px dashed color-mix(in srgb, var(--ink-3) 28%, transparent); }
  .tl-steps .m .hl, .tl-note .m .hl { background:var(--acc-cont); color:var(--on-acc-cont); box-shadow:0 0 0 3px var(--acc-cont); border-radius:6px; }
  .tl-steps .step.tl-cur .m .hl { animation: tl-hl 1s var(--e-dec) .3s both; }
  /* a marked signed term («−6», «+6») keeps the spacing a binary operator would have */
  .tl-steps .m .hl:has(> .mo.u:first-child), .tl-note .m .hl:has(> .mo.u:first-child) { margin-left: .26em; padding-right: .06em; }
  @keyframes tl-hl { from { background:transparent; box-shadow:0 0 0 3px transparent } }
  .tl-steps .step .tl-why { margin:0 0 var(--s2); }
  .tl-steps .step > p.t-label-s { margin:0 0 var(--s1); }
  html[data-stage=bac] .tl-steps .step { margin-bottom:var(--s2); }
  html[data-stage=bac] .tl-steps .step.done { border-radius:14px; padding:var(--s2) var(--s4) var(--s1); }
  /* check my work: point at the exact term that broke the line, and show the line as it should be */
  .tl-ln.bad .m .hl { background: color-mix(in srgb, var(--bad) 16%, transparent); color:var(--bad); box-shadow: 0 0 0 3px color-mix(in srgb, var(--bad) 16%, transparent), inset 0 -2px 0 var(--bad); border-radius:5px; }
  .tl-fixline { display:flex; align-items:center; justify-content:space-between; gap:var(--s3); margin-top:var(--s3); padding:var(--s2) var(--s3); border-radius:12px; background: color-mix(in srgb, var(--surface) 70%, transparent); color:var(--ink); }
  .tl-fixline > span:first-child { display:inline-flex; align-items:center; gap:6px; font-size:var(--t-label-s); font-weight:600; color:var(--ok); white-space:nowrap; }
  .tl-fixline .m { font-size:1.15rem; color:var(--math-ink); }
  .tl-fixline .m .hl { background:var(--ok-cont); color:var(--on-ok-cont); box-shadow:0 0 0 3px var(--ok-cont); border-radius:5px; }
  /* short phones: the docked keypad compacts and the solver's examples stay on one scrollable row above it */
  @media (max-height: 700px) {
    .tl-dock .key { min-height: 42px; }
    .tl-dock .kp-tabs button { min-height: 32px; }
    .tl-kbar .tl-qk { min-height: 36px; }
    .tl-field .tl-fhd .art, .tl-field .tl-fhd .tl-fb { display:none; }
    .tl-ex { margin-top: var(--s3); }
    .tl-ex .chips { flex-wrap: nowrap; overflow-x: auto; }
    .tl-ex .chip { flex: none; }
  }
  @media (max-width: 359px) {
    .tl-steps { padding-inline: 12px; }
    .tl-steps .steps-tl { padding-inline-start: 30px; }
    .tl-steps .steps-tl::before { inset-inline-start: 11px; }
    .tl-steps .step .n { inset-inline-start: -30px; width:24px; height:24px; line-height:20px; font-size:11px; }
    .tl-steps .step.done { padding: var(--s2) var(--s3) 2px; }
    .tl-slate { padding: 4px 8px; }
    .tl-steps .step.done .mb > .m { font-size:1.06rem; }
  }
  .tl-steps .step.locked { border:1.5px dashed var(--line-2); border-radius:var(--r-md); padding:var(--s3) var(--s4); opacity:.75; }
  .tl-steps .step.locked .n { top:10px; box-shadow: 0 0 0 4px var(--bg); }
  .tl-steps .step.locked p { padding-top:0; }
  .tl-final.answer-box { position:relative; overflow:hidden; border-radius:var(--r-lg); padding:var(--s4); background: linear-gradient(135deg, var(--ok-cont), color-mix(in srgb, var(--ok-cont) 55%, var(--surface))); border:1px solid color-mix(in srgb, var(--ok) 28%, transparent); box-shadow: 0 16px 30px -20px color-mix(in srgb, var(--ok) 80%, transparent); }
  .tl-final .tl-chk { width:44px; height:44px; border-radius:50%; background:var(--ok); color:var(--surface); display:grid; place-items:center; flex:none; box-shadow: 0 0 0 6px color-mix(in srgb, var(--ok) 18%, transparent); animation: tl-pop .55s var(--e-spring2) .15s both; }
  .tl-final .m { font-size:1.55rem; }
  .tl-final .grow { min-width:0; overflow-x:auto; }
  .tl-final .tl-fart { flex:none; margin-block:-8px; }
  .tl-gcard.graph-wrap { border-radius:var(--r-lg); box-shadow: var(--hl), var(--e1); }
  @keyframes tl-pop { 0% { transform: scale(.4); opacity:0 } 100% { transform:none; opacity:1 } }
  @media (max-width: 359px) { .tl-final .tl-fart { display:none; } .tl-hasart { padding-inline-end:var(--s4); } .tl-hasart .tl-part { display:none; } }
  /* check my work: a notebook page */
  .tl-note { border-radius:var(--r-lg); box-shadow: var(--hl), var(--e1); background-image: linear-gradient(90deg, transparent 43px, color-mix(in srgb, var(--bad) 24%, transparent) 43px 44.5px, transparent 44.5px); }
  [dir=rtl] .tl-note { background-image: linear-gradient(270deg, transparent 43px, color-mix(in srgb, var(--bad) 24%, transparent) 43px 44.5px, transparent 44.5px); }
  .tl-ln .st.ok { box-shadow: 0 0 0 4px color-mix(in srgb, var(--ok) 12%, transparent); }
  .tl-ln .st.bad { animation: tl-pop .4s var(--e-spring2) .4s both; }
  .tl-intro { display:flex; gap:var(--s3); align-items:center; }
  .tl-intro p { flex:1; }
  /* unsupported: the best next step first */
  .tl-rec { display:flex; align-items:center; gap:var(--s3); width:calc(100% - 2 * var(--gutter)); margin:0 var(--gutter); padding:var(--s3) var(--s4); border-radius:var(--r-lg); text-align:start; background: linear-gradient(135deg, var(--ok-cont), var(--surface) 82%); border:1px solid color-mix(in srgb, var(--ok) 28%, var(--line)); box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2); }
  .tl-rec:active { transform: scale(.98); }
  .tl-rec .grow { display:flex; flex-direction:column; gap:3px; align-items:flex-start; }
  .tl-rec b { font-weight:600; font-size:var(--t-body-s); line-height:1.4; }
  .tl-rec small { color:var(--ink-2); font-size:var(--t-label-s); line-height:1.45; }
  .tl-rec .art, .tl-rec .tl-fb { flex:none; }
  .tl-rest { margin-top:var(--s3); }
  /* graph lab */
  .tl-gwrap.graph-wrap { border-radius:var(--r-lg); box-shadow: var(--hl), var(--e1); overflow:hidden; }
  .tl-zoom .ibtn { background: color-mix(in srgb, var(--surface) 82%, transparent); backdrop-filter: blur(8px); -webkit-backdrop-filter: blur(8px); }
  .tl-read > div { border:1px solid var(--line); background:var(--surface); box-shadow: var(--hl); }
  .tl-read .tl-tan { border-color:transparent; }
  .tl-read .tl-rempty { display:flex; align-items:center; gap:var(--s2); grid-column: 1 / -1; }
  .tl-fn .sw { width:14px; height:14px; border-radius:50%; box-shadow: 0 0 0 3px var(--surface), 0 0 0 4.5px var(--line); }
  /* function study */
  .tl-fs-pin { display:flex; align-items:center; gap:var(--s2); border-radius:var(--r-lg); background: linear-gradient(135deg, var(--pri-soft), var(--surface) 75%); border:1px solid color-mix(in srgb, var(--pri) 18%, var(--line)); padding:var(--s1) var(--s3) var(--s1) var(--s4); }
  .tl-fs-pin .mb { flex:1; min-width:0; }
  .tl-fs-pin .art, .tl-fs-pin .tl-fb { flex:none; margin-block:-6px; }
  .tl-fs-nav button { border-radius:14px; background:var(--surface); }
  .tl-fs-nav button.on { background:var(--pri); color:var(--on-pri); border-color:var(--pri); box-shadow: 0 10px 18px -12px color-mix(in srgb, var(--pri) 90%, transparent); transform: translateY(-1px); }
  .tl-fs-nav button b .ico { width:14px; height:14px; }
  .tl-line { border-inline-start:3px solid var(--pri); box-shadow: var(--hl), var(--e1); }
  .tl-done { display:flex; gap:var(--s3); align-items:center; padding:var(--s3) var(--s4); border-radius:var(--r-lg); background: linear-gradient(135deg, var(--ok-cont), color-mix(in srgb, var(--ok-cont) 50%, var(--surface))); color:var(--on-ok-cont); animation: fade-up var(--d-lg) var(--e-dec) both; }
  .tl-done b { display:block; font-weight:600; }
  .tl-done span { display:block; font-size:var(--t-label-s); line-height:1.5; margin-top:2px; }
  .tl-done .art, .tl-done .tl-fb { flex:none; }
  /* models (G9) */
  .tl-bar { border:0; border-radius:12px; background:var(--surface); box-shadow: inset 0 0 0 1.5px var(--line-2); }
  .tl-bar i { border-inline-end-color: var(--line-2); }
  .tl-bar i.on { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 78%, #fff), var(--pri)); border-inline-end-color: color-mix(in srgb, var(--pri) 60%, #000); }
  .tl-nl .pt { filter: drop-shadow(0 3px 6px color-mix(in srgb, var(--pri) 60%, transparent)); }
  .tl-fin .tl-big { min-width:72px; text-align:center; }
  /* history */
  .tl-hist-day { display:flex; align-items:center; gap:var(--s2); }
  .tl-hist-day::after { content:''; flex:1; height:1px; background:var(--line); }
  [data-motion=reduced] .tl-final .tl-chk, [data-motion=reduced] .tl-ln .st.bad, [data-motion=reduced] .tl-done, [data-motion=reduced] .tl-steps .step, [data-motion=reduced] .tl-steps .m .hl, [data-motion=reduced] .tl-final, [data-motion=reduced] .tl-gcard, [data-motion=reduced] .tl-ln.bad { animation:none; }
  @media (prefers-reduced-motion: reduce) { .tl-final .tl-chk, .tl-ln .st.bad, .tl-ln.bad, .tl-steps .step, .tl-steps .m .hl, .tl-final, .tl-gcard, .tl-why, .tl-inl { animation:none !important; } }
  `);

  const lockedTarget = () => (EM.isBac() ? 'exam' : 'quiz');

  /* ═══════════ 1 · the Tools tab ═══════════ */
  EM.reg({
    id: 'tools', sec: 'tools', ar: 'الأدوات', en: 'Tools', tab: 'tools', nav: true, spec: 'SCR-TLS-01',
    states: ['default', 'disabled'],
    render(p, c) {
      const locked = c.state === 'disabled';
      const bac = EM.isBac();
      const L = locked ? { disabled: true } : {};
      const hero = bac
        ? { go: 'fn-study', icon: 'fx', art: 'derivative', fb: 'fx', ov: t('دراسة تابع', 'Function study'), h: t('ادرس أي تابع بالترتيب الذي يطلبه الامتحان', 'Study a function in the order the exam expects'), tex: 'f(x)=x-1+\\frac{4}{x+1}', cta: t('ابدأ الدراسة', 'Start the study') }
        : { go: 'solver', icon: 'steps', art: 'lightbulb', fb: 'bulb', ov: t('حل خطوة بخطوة', 'Step-by-step solver'), h: t('اكتب معادلتك وافهم سبب كل خطوة', 'Type your equation and see why each step works'), tex: '2x^{2}-5x+3=0', cta: t('افتح المحلّل', 'Open the solver') };
      /* a bento of tools: wide · two · wide, each with its own 3D object */
      const card = (go, art, fb, tile, title, sub, pv, wide) => `<button class="tl-tool${wide ? ' wide' : ''}${tile ? ' t-' + tile : ''}"${ui.attrs(Object.assign({ go }, L))}><span class="tl-art">${ART(art, wide ? 92 : 76, fb, tile)}</span>${locked ? `<span class="tl-lk">${ic('lock', 's18')}</span>` : ''}<span class="tl-bd"><span><b>${title}</b><small>${sub}</small></span><span class="tl-pv">${pv}</span></span></button>`;
      const spark = (d) => `<svg viewBox="0 0 80 24" width="80" height="24" aria-hidden="true"><path d="${d}" fill="none" stroke="var(--curve)" stroke-width="2.2" stroke-linecap="round"/></svg>`;
      const cards = [
        bac ? card('solver', 'magnifier', 'steps', 'acc', t('حل خطوة بخطوة', 'Step-by-step solver'), t('مع سبب كل خطوة', 'With the reason for each step'), M('2x^{2}-5x+3=0'), true) : card('calc', 'calculator', 'calc', '', t('الآلة الحاسبة', 'Calculator'), t('ناتج دقيق أو عشري', 'Exact or decimal result'), M('\\frac{3}{8}=0.375'), true),
        bac ? card('calc', 'calculator', 'calc', '', t('الآلة الحاسبة', 'Calculator'), t('ناتج دقيق أو عشري', 'Exact or decimal result'), M('\\sqrt{8}=2\\sqrt{2}')) : card('check-work', 'notebook', 'clipcheck', 'hint', t('تحقّق من حلّي', 'Check my work'), t('أجد السطر الذي تغيّر فيه الحل', 'I find the line where it went wrong'), M('3x-2x=5-6')),
        bac ? card('check-work', 'notebook', 'clipcheck', 'hint', t('تحقّق من حلّي', 'Check my work'), t('أجد السطر الذي تغيّر فيه الحل', 'I find the line where it went wrong'), M('3x-2x=5-6')) : card('graph-lab', 'function', 'graph', 'ok', t('مختبر الرسم', 'Graph lab'), t('حتى 3 توابع معًا', 'Up to 3 functions at once'), spark('M2 20 L78 4')),
        bac ? card('graph-lab', 'function', 'graph', 'ok', t('مختبر الرسم', 'Graph lab'), t('مقاربات ومماسات', 'Asymptotes and tangents'), spark('M2 4 C18 22 30 22 38 14 S60 2 78 6'), true) : card('models', 'fractions', 'fracbar', 'gold', t('الكسور ومستقيم الأعداد', 'Fractions & number line'), t('شاهد الكسر قبل أن تحسبه', 'See a fraction before you compute it'), M('\\frac{3}{4}=\\frac{6}{8}'), true),
      ].join('');
      const util = (go, art, fb, title, sub, extra = {}) => `<button class="tl-ut"${ui.attrs(Object.assign({ go }, extra))}><span class="tl-ua">${ART(art, 44, fb, 'mute')}</span><span class="grow"><b>${title}</b><small>${sub}</small></span></button>`;
      const hist = EM.data.tools.cleared[EM.st.stage] ? [] : EM.data.tools.history[EM.st.stage].slice(0, 2);
      return `<div class="scr-body">
        <div class="big-title"><h1 class="t-h1">${t('الأدوات', 'Tools')}</h1><p class="c2 t-body-s">${t('تعمل كلها على جهازك، دون إنترنت.', 'All of them run on your device, offline.')}</p></div>
        ${locked ? `<div class="tl-lockbar" role="status">${ic('lock', 's24')}<div class="grow"><b>${bac ? t('امتحان تجريبي جارٍ', 'A mock exam is running') : t('اختبار الوحدة جارٍ', 'A unit test is running')}</b><p>${t('الأدوات مقفلة حتى تسلّم، لتعكس النتيجة ما تعرفه أنت. تُفتح وحدها بعد التسليم.', 'Tools stay locked until you submit, so the result shows what you know. They unlock on their own afterwards.')}</p>${ui.btn(bac ? t('عودة إلى الامتحان', 'Back to the exam') : t('عودة إلى الاختبار', 'Back to the test'), { size: 'sm', kind: 'ink', go: lockedTarget(), icon: 'arrow' })}</div></div>` : ''}
        <button class="tl-hero"${ui.attrs(Object.assign({ go: hero.go }, L))}><span class="tl-hart">${ART(hero.art, 108, hero.fb)}</span><span class="overline">${ic(hero.icon, 's16')}${hero.ov}</span><h2>${hero.h}</h2><div class="tl-eq">${M(hero.tex)}</div><span class="tl-go">${locked ? ic('lock', 's18') : ''}${hero.cta}${locked ? '' : ic('chevF', 's18')}</span></button>
        ${ui.sec(t('كل الأدوات', 'All tools'))}
        <div class="tl-grid stagger">${cards}</div>
        <div class="tl-util">${util('keypad', 'symbols', 'keypad', t('لوحة المفاتيح الرياضية', 'The math keypad'), t('لوحة واحدة في كل التطبيق', 'One keypad across the app'), L)}${util('tool-history', 'chart', 'history', t('السجل', 'History'), t('حساباتك ومعادلاتك الأخيرة', 'Your recent calculations and equations'))}</div>
        ${hist.length ? `${ui.sec(t('آخر ما استخدمته', 'Recently used'), { link: t('الكل', 'All'), go: 'tool-history' })}${ui.list(hist.map(histLi))}` : ''}
        <div class="tl-safe">${ART('shield', 52, 'shield', 'mute')}<div class="grow"><b>${t('أثناء الاختبارات تُقفل الأدوات', 'Tools lock during tests')}</b><span>${t('في الاختبارات القصيرة واختبارات الوحدة والامتحانات التجريبية، لتبقى النتيجة صادقة.', 'In quizzes, unit tests and mock exams, so results stay honest.')}</span></div></div>
      </div>`;
    },
  });

  /* ═══════════ 2 · calculator ═══════════ */
  const CALC = { tokens: ['3', '/', '8'], done: true, exact: true, deg: true, tape: [{ tokens: ['sqrt(', '8', ')'] }, { tokens: ['2', '/', '3', '+', '1', '/', '4'] }] };
  const CK = [['(', ')', '√', 'π', 'AC'], ['7', '8', '9', '÷', '⌫'], ['4', '5', '6', '×', 'xʸ'], ['1', '2', '3', '−', 'S⇔D'], ['0', '.', '%', '+', '=']];
  const CMAP = { '√': 'sqrt(', 'π': 'pi', '÷': '/', '×': '*', '−': '-', 'xʸ': '^' };
  const FNKEYS = [['sin', 'sin('], ['cos', 'cos('], ['tan', 'tan('], ['ln', 'ln('], ['e', 'e'], ['x²', '^2'], ['x⁻¹', '^(-1)'], ['√', 'sqrt(']];
  const PRETTY = { 'sqrt(': '√(', pi: 'π', '*': '×', '/': '÷', '-': '−', '^2': '²', '^(-1)': '⁻¹', '^': '^' };
  const isNum = (x) => /^[\d.]$/.test(x);
  const openCount = (toks) => toks.reduce((n, x) => n + (x.match(/\(/g) || []).length - (x.match(/\)/g) || []).length, 0);
  function calcEval(toks, deg) {
    if (!toks.length) return NaN;
    const all = toks.concat(Array(Math.max(0, openCount(toks))).fill(')'));
    const ends = (x) => isNum(x) || x === ')' || x === 'pi' || x === 'e' || x === '%' || x === '^2' || x === '^(-1)';
    const starts = (x) => isNum(x) || x === '(' || x === 'pi' || x === 'e' || /\($/.test(x);
    let js = '', prev = null;
    for (const x of all) {
      if (prev != null && ends(prev) && starts(x) && !(isNum(prev) && isNum(x))) js += '*';
      if (x === '-' && (prev == null || /[(+\-*/^]$/.test(prev) || /\($/.test(prev))) js += '(-1)*';
      else js += { 'sqrt(': 'Math.sqrt(', 'sin(': 'SIN(', 'cos(': 'COS(', 'tan(': 'TAN(', 'ln(': 'Math.log(', pi: 'Math.PI', e: 'Math.E', '^': '**', '^2': '**2', '^(-1)': '**(-1)', '%': '/100' }[x] ?? x;
      prev = x;
    }
    const k = deg ? Math.PI / 180 : 1;
    try {
      // eslint-disable-next-line no-new-func
      const v = Function('SIN', 'COS', 'TAN', `return (${js})`)((x) => Math.sin(x * k), (x) => Math.cos(x * k), (x) => Math.tan(x * k));
      return typeof v === 'number' ? (Math.abs(v) < 1e-12 ? 0 : Math.abs(v) > 1e15 && deg ? Infinity : v) : NaN;
    } catch (e) { return NaN; }
  }
  const prettyToks = (toks) => toks.map((x) => PRETTY[x] ?? x).join('');
  const closedToks = (toks) => prettyToks(toks) + ')'.repeat(Math.max(0, openCount(toks)));
  const resHTML = (v, exact) => { const ex = exact ? exactTex(v) : null; return ex ? M(ex) : `<span class="num">${dec(v)}</span>`; };

  EM.reg({
    id: 'calc', sec: 'tools', ar: 'الآلة الحاسبة', en: 'Calculator', tab: 'tools', spec: 'SCR-TLS-02',
    render() {
      return ui.page({
        title: t('الآلة الحاسبة', 'Calculator'),
        acts: [{ icon: 'history', go: 'tool-history', label: t('السجل', 'History') }],
        bodyCls: 'tl-calc-body',
        body: `<div class="tl-calc-modes"><div class="segc" role="group">${[['ex', t('دقيق', 'Exact')], ['dec', t('عشري', 'Decimal')]].map(([k, l]) => `<button data-c="mode" data-v="${k}" aria-pressed="${(k === 'ex') === CALC.exact}">${l}</button>`).join('')}</div><button class="tl-deg" data-c="deg" aria-label="${t('وحدة الزوايا', 'Angle unit')}">${CALC.deg ? 'DEG' : 'RAD'}</button></div>
          <div class="tl-screen"><div class="tl-tape" data-tape></div>
          <div class="calc-disp" aria-live="polite"><div class="expr" data-expr></div><div class="tl-res-row">${ui.ibtn('copy', { label: t('انسخ الناتج', 'Copy result'), data: { c: 'copy' } })}<div class="res" data-res></div></div><div class="tl-alt" data-alt></div></div></div>`,
      }) + `<div class="tl-pad"><div class="tl-fnrow">${FNKEYS.map(([l, v]) => `<button data-c="tok" data-v="${v}">${l}</button>`).join('')}</div>
        <div class="calc-keys">${CK.flat().map((k) => `<button class="key${/[÷×−+%]/.test(k) || k === 'xʸ' ? ' op' : ''}${k === '=' ? ' eq' : ''}${k === 'AC' ? ' clr' : ''}${k === '⌫' ? ' fn' : ''}${k === 'S⇔D' ? ' fn tl-sd' : ''}${/[()√π]/.test(k) ? ' fn' : ''}" data-c="key" data-v="${k}" aria-label="${k === '⌫' ? t('حذف', 'Delete') : k === 'S⇔D' ? t('دقيق أو عشري', 'Exact or decimal') : k}">${k === '⌫' ? ic('backspace', 's20 noflip') : k}</button>`).join('')}</div></div>`;
    },
    mount(root, p) {
      if (p.expr && !p._used) { CALC.tokens = p.expr.slice(); CALC.done = true; p._used = true; }
      const ex = root.querySelector('[data-expr]'), rs = root.querySelector('[data-res]'), tp = root.querySelector('[data-tape]'), alt = root.querySelector('[data-alt]');
      const drawTape = () => { tp.innerHTML = CALC.tape.slice(-3).map((e, i, arr) => { const v = calcEval(e.tokens, CALC.deg); return `<button data-c="tape" data-i="${CALC.tape.length - arr.length + i}">${EM.esc(closedToks(e.tokens))} = ${resHTML(v, CALC.exact)}</button>`; }).join(''); };
      const draw = (pop) => {
        const open = openCount(CALC.tokens);
        ex.innerHTML = CALC.tokens.length ? `${EM.esc(prettyToks(CALC.tokens))}<span class="tl-ghost">${')'.repeat(Math.max(0, open))}</span>${CALC.done ? ' =' : ''}` : '';
        const v = calcEval(CALC.tokens, CALC.deg);
        rs.className = 'res';
        if (!CALC.tokens.length) rs.innerHTML = '<span class="num">0</span>';
        else if (v === Infinity || v === -Infinity) { rs.classList.add('tl-err'); rs.textContent = t('غير معرّف: القسمة على صفر', 'Undefined: division by zero'); }
        else if (!isFinite(v)) { if (CALC.done) { rs.classList.add('tl-err'); rs.textContent = t('التعبير غير مكتمل', 'The expression is incomplete'); } else { rs.classList.add('tl-prev'); rs.innerHTML = '…'; } }
        else { rs.innerHTML = resHTML(v, CALC.exact); if (!CALC.done) rs.classList.add('tl-prev'); if (pop) { void rs.offsetWidth; rs.classList.add('tl-new'); } }
        const exT = isFinite(v) && CALC.tokens.length ? exactTex(v) : null;
        alt.innerHTML = !exT || exT === dec(v).replace('−', '-') ? '' : CALC.exact ? `≈ <span class="num">${dec(v)}</span>` : `= ${M(exT)}`;
        root.querySelectorAll('[data-c="mode"]').forEach((b) => b.setAttribute('aria-pressed', (b.dataset.v === 'ex') === CALC.exact));
        root.querySelector('[data-c="deg"]').textContent = CALC.deg ? 'DEG' : 'RAD';
      };
      const commit = () => {
        const v = calcEval(CALC.tokens, CALC.deg);
        if (!isFinite(v)) { const d = root.querySelector('.calc-disp'); d.classList.remove('tl-shake'); void d.offsetWidth; d.classList.add('tl-shake'); CALC.done = true; draw(); CALC.done = false; return; }
        CALC.tape.push({ tokens: CALC.tokens.slice() }); CALC.done = true; drawTape(); draw(true);
      };
      const push = (v) => {
        if (CALC.done) { const op = /^[+\-*/^%]$|^\^/.test(v); if (op) CALC.tokens = (() => { const r = calcEval(CALC.tokens, CALC.deg); return isFinite(r) ? String(+r.toPrecision(12)).split('') : []; })(); else CALC.tokens = []; CALC.done = false; }
        CALC.tokens.push(v); draw();
      };
      root.addEventListener('click', (e) => {
        const b = e.target.closest('[data-c]'); if (!b) return;
        EM.buzz && EM.buzz(4);
        const c = b.dataset.c, v = b.dataset.v;
        if (c === 'mode') { CALC.exact = v === 'ex'; drawTape(); draw(true); return; }
        if (c === 'deg') { CALC.deg = !CALC.deg; drawTape(); draw(); return; }
        if (c === 'copy') { const r = calcEval(CALC.tokens, CALC.deg); const txt = CALC.exact && exactTex(r) ? EMM.speak(exactTex(r)) : dec(r).replace('−', '-'); navigator.clipboard?.writeText(txt).catch(() => {}); EM.toast(t('نُسخ الناتج', 'Result copied'), { icon: 'copy' }); return; }
        if (c === 'tape') { CALC.tokens = CALC.tape[+b.dataset.i].tokens.slice(); CALC.done = true; draw(true); return; }
        if (c === 'tok') { push(v); return; }
        if (v === 'AC') { CALC.tokens = []; CALC.done = false; draw(); return; }
        if (v === '⌫') { if (CALC.done) CALC.done = false; CALC.tokens.pop(); draw(); return; }
        if (v === 'S⇔D') { CALC.exact = !CALC.exact; drawTape(); draw(true); return; }
        if (v === '=') { commit(); return; }
        push(CMAP[v] || v);
      });
      drawTape(); draw();
    },
  });

  /* ═══════════ shared: field + keypad dock ═══════════ */
  const dock = (hint, keys = ['=', 'x²', '(', ')']) => `<div class="tl-dock"><div class="tl-kbar">${keys.map((k) => `<button class="tl-qk" data-qk="${k}" aria-label="${k}">${k}</button>`).join('')}<span>${hint || ''}</span></div><div data-kp></div></div>`;
  function mountDock(root, fieldEl, o) {
    const box = root.querySelector('[data-kp]');
    box.innerHTML = ui.keypad({ tabs: o.tabs });
    const mf = EM.mfield(fieldEl, box.querySelector('[data-kpwrap]'), o);
    root.querySelector('.tl-kbar')?.addEventListener('click', (e) => {
      const b = e.target.closest('[data-qk]'); if (!b) return;
      const k = b.dataset.qk;
      if (k === 'x²') { mf.press('x'); mf.press('pow'); mf.press('2'); mf.press('right'); }
      else mf.press(k);
    });
    return mf;
  }

  /* ═══════════ 3 · the one keypad (showcase) ═══════════ */
  const KP_MODES = {
    player: { tabs: ['123'], action: A('تحقّق', 'Check'), title: A('داخل الدرس', 'In a lesson'), sub: A('123 وزر «تحقّق»', '123 and “Check”'), icon: 'book' },
    exam: { tabs: ['123', 'fx', 'lim'], action: A('احفظ', 'Save'), title: A('في الامتحان', 'In an exam'), sub: A('123 · f(x) · lim ∫', '123 · f(x) · lim ∫'), icon: 'timer' },
    solver: { tabs: ['123', 'fx', 'lim'], action: A('حل', 'Solve'), title: A('في المحلّل', 'In the solver'), sub: A('كل الألواح وزر «حل»', 'All tabs and “Solve”'), icon: 'steps' },
  };
  let kpMode = 'player';
  EM.reg({
    id: 'keypad', sec: 'tools', ar: 'لوحة المفاتيح الرياضية', en: 'Math keypad', tab: 'tools', spec: 'SCR-TLS-03 · KP-01',
    render() {
      return ui.page({
        title: t('لوحة المفاتيح الرياضية', 'The math keypad'),
        body: `<div class="pad"><div class="tl-intro">${ART('symbols', 56)}<p class="c2 t-body-s">${t('لوحة واحدة في كل التطبيق: الأزرار في أماكنها نفسها دائمًا، ويتغير اللوح وزر الإجراء بحسب المكان.', 'One keypad across the app: keys never move; only the tabs and the action key change with the place.')}</p></div>
          <div class="mfield mt4" data-mf role="textbox" aria-label="${t('حقل تجربة', 'Try-out field')}"></div>
          <p class="t-micro c3 mt2" style="text-align:center">${t('جرّب الكسر والقوة والجذر. السهمان ينقلانك بين الخانات.', 'Try fraction, power and root. The arrows move between slots.')}</p></div>
          ${ui.sec(t('أين تظهر؟', 'Where does it appear?'))}
          <div class="pad"><div class="opts" data-modes>${Object.entries(KP_MODES).map(([k, m]) => `<button class="opt" data-km="${k}" aria-pressed="${k === kpMode}"><span class="itile sm">${ic(m.icon, 's20')}</span><span class="grow"><b style="display:block;font-weight:600">${T(m.title)}</b><small class="c2 t-label-s" dir="auto">${T(m.sub)}</small></span></button>`).join('')}</div></div>`,
      }) + dock(t('مفاتيح سريعة', 'Quick keys'));
    },
    mount(root) {
      const field = root.querySelector('[data-mf]');
      const build = () => {
        const m = KP_MODES[kpMode];
        const mf = mountDock(root, field, { tabs: m.tabs, action: T(m.action), onEnter: () => EM.toast(t(`زر «${T(m.action)}» يرسل الإجابة في هذا المكان`, `“${T(m.action)}” submits the answer here`), { icon: 'check' }) });
        mf.set(['x', 'pow', '2', 'right', '+', 'frac', '1', 'right', '2']);
      };
      build();
      root.querySelector('[data-modes]').addEventListener('click', (e) => {
        const b = e.target.closest('[data-km]'); if (!b) return;
        kpMode = b.dataset.km; root.querySelectorAll('[data-km]').forEach((x) => x.setAttribute('aria-pressed', x === b)); build();
      });
    },
  });

  /* ═══════════ 4 · solver ═══════════ */
  const EXAMPLES = {
    g9: [['x^{2}-7x+12=0', ['x', 'pow', '2', 'right', '−', '7', 'x', '+', '1', '2', '=', '0']], ['3(x-2)=2x+5', ['3', 'par', 'x', '−', '2', 'right', '=', '2', 'x', '+', '5']], ['\\frac{x}{2}+1=4', ['frac', 'x', 'right', '2', 'right', '+', '1', '=', '4']]],
    bac: [['x^{2}-2x-3=0', ['x', 'pow', '2', 'right', '−', '2', 'x', '−', '3', '=', '0']], ['4x^{2}+4x+1=0', ['4', 'x', 'pow', '2', 'right', '+', '4', 'x', '+', '1', '=', '0']], ['x^{2}+x+1=0', ['x', 'pow', '2', 'right', '+', 'x', '+', '1', '=', '0']]],
  };
  const DEFAULT_EQ = ['2', 'x', 'pow', '2', 'right', '−', '5', 'x', '+', '3', '=', '0'];
  const UNSUP_EQ = ['sin', 'x', '=', 'frac', 'x', 'right', '2'];
  EM.reg({
    id: 'solver', sec: 'tools', ar: 'المحلّل: حل خطوة بخطوة', en: 'Solver: step by step', tab: 'tools', spec: 'SCR-TLS-04',
    states: ['default', 'loading', 'unsupported'],
    render(p, c) {
      const head = ui.page({ title: t('حل خطوة بخطوة', 'Step-by-step solver'), acts: [{ icon: 'history', go: 'tool-history', label: t('السجل', 'History') }], body: '' }).replace(/<div class="scr-body"><\/div>$/, '');
      if (c.state === 'loading') {
        return `${head}<div class="scr-body"><div class="tl-field"><span class="overline">${t('المعادلة', 'Equation')}</span><div class="mfield">${M('2x^{2}-5x+3=0')}</div></div>
          <div class="tl-working" role="status"><div class="spinner"></div><b class="t-label">${t('أحلّ المعادلة على جهازك…', 'Solving on your device…')}</b><p class="c2 t-label-s">${t('أقرأ المعاملات، ثم أختار الطريقة الأنسب.', 'Reading the coefficients, then choosing the best method.')}</p></div>
          <div class="pad col gap3">${ui.skel('cards')}</div></div>`;
      }
      return `${head}<div class="scr-body"><div class="tl-field"><div class="tl-fhd"><span class="overline">${t('المعادلة', 'Equation')}</span>${ART(EM.isBac() ? 'magnifier' : 'lightbulb', 48)}</div><div class="mfield" data-mf role="textbox" aria-label="${t('المعادلة', 'Equation')}"></div>
        <div class="tl-type" data-type><i></i><span></span></div><div data-inl></div>
        <div class="tl-ex"><span class="overline">${t('أمثلة', 'Examples')}</span><div class="chips">${EXAMPLES[EM.st.stage].map(([tx], i) => `<button class="chip" data-exi="${i}">${M(tx)}</button>`).join('')}</div></div></div></div>
        ${dock(t('ثم «حل»', 'then “Solve”'))}`;
    },
    mount(root, p, c) {
      if (c.state === 'loading') return;
      const field = root.querySelector('[data-mf]'), type = root.querySelector('[data-type]'), inl = root.querySelector('[data-inl]');
      let busy = false;
      const showType = (r) => { type.className = 'tl-type' + (r.k === 'quad' || r.k === 'lin' ? '' : r.k === 'empty' ? ' idle' : ' warn'); type.querySelector('span').textContent = T(KIND_TXT[r.k]); };
      const unsupported = (tex) => {
        mf.mark(false);
        inl.innerHTML = `<div class="tl-inl">${ui.banner('compass', `<b>${t('هذه المعادلة خارج ما يحلّه المحلّل الآن', 'This equation is outside what the solver handles now')}</b><br><span class="t-label-s">${t('يمكنك رسم طرفيها وقراءة نقطة التقاطع، أو تعديلها.', 'You can graph both sides and read where they meet, or edit it.')}</span><br>${ui.btn(t('لماذا؟ وما البدائل', 'Why, and what else'), { kind: 'txt', size: 'sm', go: 'unsupported', p: { src: tex }, iconEnd: 'chevF' })}`, 'hint')}</div>`;
      };
      const solve = () => {
        if (busy) return;
        const r = analyse(mf.lin());
        if (r.k === 'empty' || r.k === 'noeq' || r.k === 'novar') { mf.mark(false); showType(r); return; }
        if (r.k === 'unsup') { unsupported(mf.tex()); return; }
        busy = true;
        const ent = root.querySelector('.key.ent'); ent && ent.classList.add('tl-busy');
        type.innerHTML = `<span class="spinner" style="width:16px;height:16px;border-width:2px"></span><span>${t('أحلّ…', 'Solving…')}</span>`;
        setTimeout(() => EM.go('solution', { a: r.a, b: r.b, c: r.c, src: mf.tex() }), EM.st.static ? 0 : 650);
      };
      const mf = mountDock(root, field, { tabs: ['123', 'fx', 'lim'], action: t('حل', 'Solve'), onChange: (f) => { inl.innerHTML = ''; showType(analyse(f.lin())); }, onEnter: solve });
      mf.set(c.state === 'unsupported' ? UNSUP_EQ : p.keys || DEFAULT_EQ);
      if (c.state === 'unsupported') unsupported(mf.tex());
      root.querySelector('.tl-ex').addEventListener('click', (e) => { const b = e.target.closest('[data-exi]'); if (!b) return; mf.set(EXAMPLES[EM.st.stage][+b.dataset.exi][1]); });
    },
  });

  /* ═══════════ 5 · solution ═══════════ */
  function buildSolution(a, b, c, src) {
    const S = [], eq = polyTex(a, b, c);
    const norm = (s) => (s || '').replace(/\s|\\left|\\right/g, '');
    if (src && norm(src) !== norm(eq)) S.push({ rule: A('ترتيب المعادلة', 'Rearrange'), tex: [src, `\\Leftrightarrow\\ ${polyL(a, b, c)}=\\hl{0}`], why: A('ننشر الأقواس ونجمع كل الحدود في طرف واحد، فيبقى صفر في الطرف الآخر. الآن نعرف نوع المعادلة.', 'Expand brackets and gather every term on one side, leaving zero on the other. Now the type is clear.') });
    const subLine = (x) => { const parts = []; if (a) parts.push([a, `${par(x)}^{2}`, a * x * x]); if (b) parts.push([b, par(x), b * x]); if (c) parts.push([c, '', c]); const first = parts.map(([k, body], i) => `${k < 0 ? '-' : i ? '+' : ''}${body ? (Math.abs(k) === 1 ? '' : `${fr(Math.abs(k))}\\times `) + body : fr(Math.abs(k))}`).join(''); const second = parts.map(([, , v], i) => `${v < 0 ? '-' : i ? '+' : ''}${fr(Math.abs(v))}`).join(''); return [first, `=${second}=\\hl{0}`]; };
    if (Math.abs(a) < 1e-12) {
      const x = -c / b;
      S.push({ rule: A('نقل الحد الثابت', 'Move the constant'), tex: [`${term(b, 'x', true)}=\\hl{${fr(-c)}}`], why: A('ننقل العدد إلى الطرف الآخر بالإشارة المعاكسة، فيبقى الحد الذي فيه x وحده.', 'Move the number across with the opposite sign, leaving the x term alone.') });
      if (Math.abs(b - 1) > 1e-12) S.push({ rule: A('القسمة على معامل x', 'Divide by the coefficient of x'), tex: [`x=\\frac{${fr(-c)}}{${fr(b)}}=\\hl{${fr(x)}}`], why: A('نقسم الطرفين على العدد نفسه، فتبقى المساواة صحيحة.', 'Dividing both sides by the same number keeps the equality true.') });
      S.push({ rule: A('التحقق', 'Check'), tex: subLine(x), why: A('نعوّض الحل في المعادلة الأصلية. إن أعطى صفرًا فالحل صحيح.', 'Substitute the answer back. If it gives zero, the answer is right.') });
      return { steps: S, roots: [x], kind: 'lin' };
    }
    const D = b * b - 4 * a * c;
    S.push({ rule: A('الصورة العامة', 'Standard form'), tex: ['ax^{2}+bx+c=0', `a=\\hl{${fr(a)}},\\quad b=\\hl{${fr(b)}},\\quad c=\\hl{${fr(c)}}`], why: A(`نقارن المعادلة بالصورة ${M('ax^{2}+bx+c=0')} ونقرأ كل معامل مع إشارته. الخطأ في الإشارة هنا يغيّر كل ما بعده.`, `Compare with ${M('ax^{2}+bx+c=0')} and read each coefficient with its sign. A sign slip here changes everything after.`) });
    S.push({ rule: A('المميّز', 'Discriminant'), tex: ['\\Delta=b^{2}-4ac', `\\Delta=${par(b)}^{2}-4\\times ${par(a)}\\times ${par(c)}`, `\\Delta=${fr(b * b)}${4 * a * c < 0 ? '+' : '-'}${fr(Math.abs(4 * a * c))}=\\hl{${fr(D)}}`], why: A('إشارة المميّز تخبرنا بعدد الحلول قبل أي حساب آخر.', 'The sign of Δ tells how many solutions there are before anything else.') });
    const cnt = D > 1e-12 ? A('حلّان مختلفان', 'two distinct solutions') : Math.abs(D) < 1e-12 ? A('حل مضاعف واحد', 'one double solution') : A('لا حلول حقيقية', 'no real solutions');
    S.push({ rule: A('عدد الحلول', 'Number of solutions'), tex: [D > 1e-12 ? `\\Delta=${fr(D)}\\hl{>0}` : Math.abs(D) < 1e-12 ? '\\Delta=\\hl{0}' : `\\Delta=${fr(D)}\\hl{<0}`], note: cnt, why: A(`إذا كان ${M('\\Delta>0')} فهناك حلّان، وإذا كان ${M('\\Delta=0')} فحل مضاعف، وإذا كان ${M('\\Delta<0')} فلا حلول في ${M('\\mathbb{R}')}.`, `${M('\\Delta>0')}: two solutions. ${M('\\Delta=0')}: a double solution. ${M('\\Delta<0')}: none in ${M('\\mathbb{R}')}.`) });
    let roots = [];
    if (D > 1e-12) {
      const sq = Math.sqrt(D), sqR = toFrac(sq, 200);
      if (sqR) {
        const x1 = (-b - sq) / (2 * a), x2 = (-b + sq) / (2 * a); roots = [x1, x2].sort((u, v) => u - v);
        S.push({ rule: A('قانون الحلين', 'Quadratic formula'), tex: ['x=\\frac{-b\\pm\\sqrt{\\Delta}}{2a}', `x_{1}=\\frac{${fr(-b)}-${fr(sq)}}{${fr(2 * a)}}=\\hl{${fr(x1)}}`, `x_{2}=\\frac{${fr(-b)}+${fr(sq)}}{${fr(2 * a)}}=\\hl{${fr(x2)}}`], why: A(`نطرح الجذر التربيعي للمميّز ثم نجمعه، ونقسم في الحالتين على ${M('2a')}.`, `Subtract and then add ${M('\\sqrt{\\Delta}')}, dividing by ${M('2a')} each time.`) });
      } else {
        const Di = Math.round(D); const [k, m] = Number.isInteger(D) ? simpRad(Di) : [1, D];
        const rad = `${k === 1 ? '' : k}\\sqrt{${fr(m)}}`;
        roots = [(-b - sq) / (2 * a), (-b + sq) / (2 * a)].sort((u, v) => u - v);
        S.push({ rule: A('قانون الحلين', 'Quadratic formula'), tex: ['x=\\frac{-b\\pm\\sqrt{\\Delta}}{2a}', `x=\\frac{${fr(-b)}\\pm \\hl{${rad}}}{${fr(2 * a)}}`, `x_{1}\\approx ${+roots[0].toFixed(3)},\\quad x_{2}\\approx ${+roots[1].toFixed(3)}`], why: A('المميّز ليس مربعًا تامًا، فنترك الجذر في الحل الدقيق ونكتب القيم التقريبية للتحقق.', 'Δ is not a perfect square, so we keep the root in the exact answer and give approximations to check.') });
      }
    } else if (Math.abs(D) < 1e-12) {
      const x0 = -b / (2 * a); roots = [x0];
      S.push({ rule: A('الحل المضاعف', 'Double solution'), tex: ['x_{0}=\\frac{-b}{2a}', `x_{0}=\\frac{${fr(-b)}}{${fr(2 * a)}}=\\hl{${fr(x0)}}`], why: A('عندما ينعدم المميّز يلتقي الحلّان في قيمة واحدة: رأس القطع المكافئ يمس محور الفواصل.', 'When the discriminant is zero both solutions meet: the parabola touches the x-axis at its vertex.') });
    } else {
      S.push({ rule: A('النتيجة', 'Result'), tex: ['S=\\hl{\\emptyset}'], why: A('لا يوجد عدد حقيقي مربعه سالب، والقطع المكافئ لا يقطع محور x.', 'No real number has a negative square; the parabola never meets the x-axis.') });
    }
    if (roots.length) S.push({ rule: A('التحقق', 'Check'), tex: subLine(roots[0]), note: roots.length > 1 ? A('وبالطريقة نفسها للحل الآخر.', 'The same works for the other solution.') : null, why: A('نعوّض في المعادلة الأصلية. هذه الخطوة تكشف أي خطأ حسابي قبل أن يكلّفك علامة.', 'Substitute into the original equation. This catches any slip before it costs a mark.') });
    return { steps: S, roots, kind: 'quad' };
  }
  let curSol = null, curFs = null;
  const similar = () => { const a = [1, 1, 2, 3][rand(4)]; let r1, q; do { r1 = rand(9) - 4; q = rand(11) - 5; } while (!r1 || !q || r1 * a === q); return { a, b: -(a * r1 + q), c: r1 * q }; };

  EM.reg({
    id: 'solution', sec: 'tools', ar: 'الحل خطوة بخطوة', en: 'Step-by-step solution', tab: 'tools', spec: 'SCR-TLS-05',
    render(p) {
      const a = p.a ?? 2, b = p.b ?? -5, c = p.c ?? 3;
      return ui.page({
        title: t('الحل', 'Solution'),
        acts: [{ icon: 'bookmark', act: 'tlSave', label: t('احفظ في دفتري', 'Save to my notebook') }],
        body: `<div class="tl-prob card"><span class="overline"><span>${t('المسألة', 'Problem')}</span>${ui.tag(T(KIND_TXT[Math.abs(a) < 1e-12 ? 'lin' : 'quad']), 'pri')}</span>${MB(p.src || polyTex(a, b, c))}</div>
          <div class="tl-steps"><div class="steps-tl" data-steps></div></div><div data-final></div>`,
        foot: '<div class="row gap2" data-foot></div>', footSep: true,
      });
    },
    mount(root, p) {
      const a = p.a ?? 2, b = p.b ?? -5, c = p.c ?? 3;
      const sol = buildSolution(a, b, c, p.src);
      let shown = 1, before = 0; const open = new Set();
      const box = root.querySelector('[data-steps]'), fin = root.querySelector('[data-final]'), foot = root.querySelector('[data-foot]');
      // only the steps just revealed animate; earlier ones stay still and keep an open «why»
      const stepHTML = (s, i) => `<div class="step done${i < before ? ' tl-old' : ''}${i >= before && i === shown - 1 ? ' tl-cur' : ''}"><span class="n">${i + 1}</span><div class="tl-sh">${ui.tag(T(s.rule), 'pri')}<button class="tl-whyb" data-why="${i}" aria-expanded="${open.has(i)}">${t('لماذا؟', 'Why?')}${ic('chevD', 's16')}</button></div><div class="tl-slate">${s.tex.map(HB).join('')}</div>${s.note ? `<p class="t-label-s c2">${T(s.note)}</p>` : ''}<p class="tl-why" data-whyp="${i}"${open.has(i) ? '' : ' hidden'}>${T(s.why)}</p></div>`;
      const lockedHTML = (i) => `<div class="step locked" aria-hidden="true"><span class="n">${i + 1}</span><p>${t('الخطوة التالية', 'Next step')}</p></div>`;
      const draw = (fresh) => {
        const all = shown >= sol.steps.length;
        box.innerHTML = sol.steps.slice(0, shown).map(stepHTML).join('') + (all ? '' : lockedHTML(shown));
        before = shown; fitMath(box, '.tl-slate .mb');
        if (all) {
          const f = (x) => a * x * x + b * x + c;
          let g = '';
          if (sol.kind === 'quad') {
            const xv = -b / (2 * a), yv = f(xv);
            const xmin = Math.floor(xv - 3.2), xmax = Math.ceil(xv + 3.2);
            let ymin, ymax; if (a > 0) { ymin = Math.floor(Math.min(yv, 0) - 1); ymax = ymin + 8; } else { ymax = Math.ceil(Math.max(yv, 0) + 1); ymin = ymax - 8; }
            g = EMM.plot({ xmin, xmax, ymin, ymax, w: 320, h: 220, fns: [{ f }], points: sol.roots.map((r, i) => ({ x: r, y: 0, cls: 'solid', label: dec(+r.toFixed(3)), dx: sol.roots.length > 1 && i === 0 ? -14 : 6, dy: sol.roots.length > 1 && i === 0 ? 16 : -10 })), draw: !EM.st.static, alt: 'parabola' });
          } else {
            const x0 = sol.roots[0]; g = EMM.plot({ xmin: Math.floor(x0 - 5), xmax: Math.ceil(x0 + 5), ymin: -4, ymax: 4, w: 320, h: 200, fns: [{ f }], points: [{ x: x0, y: 0, cls: 'solid', label: `x = ${dec(+x0.toFixed(3))}` }], draw: !EM.st.static, alt: 'line' });
          }
          fin.innerHTML = `<div class="tl-final answer-box"><span class="tl-chk">${ic('check', 's24')}</span><div class="grow"><small>${t('الحل', 'Answer')}</small>${M(setTex(sol.roots))}</div><span class="tl-fart">${ART('target', 56)}</span></div>
            <div class="tl-gcard graph-wrap">${g}<p>${sol.roots.length ? t('الحلول هي نقاط تقاطع المنحنى مع محور الفواصل.', 'The solutions are where the curve meets the x-axis.') : t('المنحنى لا يقطع محور الفواصل: لا حلول حقيقية.', 'The curve never meets the x-axis: no real solutions.')}</p></div>`;
          foot.innerHTML = ui.btn(t('مسألة مشابهة', 'A similar one'), { kind: 'ton', act: 'tlSimilar', icon: 'refresh', cls: 'grow' }) + ui.btn(t('احفظ', 'Save'), { kind: 'out', act: 'tlSave', icon: 'bookmark' });
        } else {
          fin.innerHTML = '';
          foot.innerHTML = ui.btn(t('الخطوة التالية', 'Next step'), { act: 'tlNext', cls: 'grow', size: 'lg', icon: 'chevD' }) + ui.btn(t('اعرض الكل', 'Show all'), { kind: 'txt', act: 'tlAll' });
        }
        if (fresh) { // bring the step just revealed (or the answer card) into view
          const body = root.querySelector('.scr-body'); const dn = box.querySelectorAll('.step.done'); const tgt = all ? fin.firstElementChild : dn[dn.length - 1];
          setTimeout(() => { if (!tgt) return; const r = tgt.getBoundingClientRect(), br = body.getBoundingClientRect(); const dy = r.bottom > br.bottom - 16 ? Math.min(r.bottom - br.bottom + 24, r.top - br.top - 16) : 0; if (dy > 0) body.scrollBy({ top: dy, behavior: EM.st.motion === 'reduced' ? 'auto' : 'smooth' }); }, 30);
        }
      };
      root.addEventListener('click', (e) => {
        const w = e.target.closest('[data-why]'); if (!w) return;
        const pp = root.querySelector(`[data-whyp="${w.dataset.why}"]`); pp.hidden = !pp.hidden; w.setAttribute('aria-expanded', !pp.hidden);
        if (pp.hidden) open.delete(+w.dataset.why); else open.add(+w.dataset.why);
      });
      curSol = { next: () => { shown = Math.min(sol.steps.length, shown + 1); draw(true); }, all: () => { shown = sol.steps.length; draw(true); } };
      draw(false);
    },
    acts: {
      tlNext() { curSol && curSol.next(); },
      tlAll() { curSol && curSol.all(); },
      tlSimilar() { EM.go('solution', similar(), { replace: true, anim: 'fwd' }); },
      tlSave() { EM.toast(t('حُفظ الحل في دفتري', 'Saved to my notebook'), { icon: 'bookmark' }); },
    },
  });

  /* ═══════════ 6 · check my work ═══════════ */
  // the broken line marks the exact term that diverged (\hl), and «fix» is that line as it should read
  const SAMPLE = { problem: '3(x-2)=2x+5', lines: [{ m: '3x-6=2x+5', s: 'ok' }, { m: '3x-2x=5\\hl{-6}', fix: '3x-2x=5\\hl{+6}', s: 'bad' }, { m: 'x=-1', s: 'after' }] };
  EM.reg({
    id: 'check-work', sec: 'tools', ar: 'تحقّق من حلّي', en: 'Check my work', tab: 'tools', spec: 'SCR-TLS-06',
    render(p) {
      if (p.mode === 'new') {
        return ui.page({
          title: t('تحقّق من حلّي', 'Check my work'),
          body: `<div class="pad tl-intro">${ART('pencil', 56)}<p class="c2 t-body-s">${t('اكتب المسألة في السطر الأول، ثم سطور حلك واحدًا واحدًا. أفحص كل سطر لحظة إضافته.', 'Type the problem on the first line, then your working one line at a time. Each line is checked as you add it.')}</p></div>
            <div class="tl-note mt4" data-lines></div>
            <div class="pad mt3"><div class="mfield" data-mf role="textbox" aria-label="${t('السطر التالي', 'Next line')}"></div></div><div class="pad" data-done></div>`,
        }) + dock(t('«أضف» يفحص السطر', '“Add” checks it'));
      }
      const ln = (l, i) => `<div class="tl-ln ${l.s}"><span class="n">${i + 1}</span><span class="tl-mx">${HM(l.m)}</span>${l.s === 'ok' ? `<span class="st ok">${ic('check', 's16')}</span>` : l.s === 'bad' ? `<span class="st bad">${ic('alert', 's16')}</span>` : '<span class="st"></span>'}</div>${l.s === 'bad' ? `<div class="tl-callout"><b>${t('هنا تغيّر الحل.', 'This is where it changed.')}</b> ${t(`عند نقل ${M('-6')} إلى الطرف الآخر يجب أن تصبح ${M('+6')}.`, `Moving ${M('-6')} to the other side should make it ${M('+6')}.`)}${l.fix ? `<div class="tl-fixline"><span>${ic('check', 's16')}${t('الصواب', 'Correct')}</span>${HM(l.fix)}</div>` : ''}</div>` : ''}`;
      return ui.page({
        title: t('تحقّق من حلّي', 'Check my work'),
        body: `<div class="tl-prob card tl-hasart"><span class="overline"><span>${t('المسألة', 'Problem')}</span>${ui.tag(t('3 أسطر', '3 lines'), 'line')}</span>${MB(SAMPLE.problem)}<span class="tl-part">${ART('notebook', 68, 'clipcheck', 'hint')}</span></div>
          ${ui.sec(t('حلّك', 'Your working'))}
          <div class="tl-note">${SAMPLE.lines.map(ln).join('')}</div>
          <p class="pad t-micro c3 mt2">${t('السطر 3 مبني على السطر 2، لذلك لم أفحصه.', 'Line 3 builds on line 2, so it was not checked.')}</p>
          ${ui.sec(t('التصحيح من السطر 2', 'Corrected from line 2'))}
          <div class="pad tl-steps" style="padding-top:0"><div class="steps-tl">
            <div class="step done"><span class="n">2</span>${ui.tag(t('نقل الحدود', 'Moving terms'), 'pri')}<div class="tl-slate">${HB('3x-2x=5\\hl{+6}')}</div></div>
            <div class="step done"><span class="n">3</span>${ui.tag(t('تبسيط', 'Simplify'), 'pri')}<div class="tl-slate">${HB('x=\\hl{11}')}</div></div>
            <div class="step done"><span class="n">${ic('check', 's16')}</span>${ui.tag(t('التحقق', 'Check'), 'ok')}<div class="tl-slate">${MB('3(11-2)=27')}${MB('2\\times 11+5=27')}</div></div>
          </div></div>
          <div class="pad">${ui.list([ui.li({ icon: 'book', tile: 'acc', sm: true, title: t('تدرّب على نقل الحدود', 'Practise moving terms'), sub: t('محطة قصيرة من 4 أسئلة', 'A short 4-question station'), go: 'lesson' })], 'bare')}</div>`,
        foot: `<div class="row gap2">${ui.btn(t('تحقّق من حل آخر', 'Check another solution'), { cls: 'grow', go: 'check-work', p: { mode: 'new' }, icon: 'plus' })}${ui.btn('', { kind: 'out', act: 'tlNb', icon: 'bookmark', label: t('أضف إلى دفتر الأخطاء', 'Add to the mistakes notebook') })}</div>`, footSep: true,
      });
    },
    mount(root, p) {
      if (p.mode !== 'new') return;
      const lines = []; const box = root.querySelector('[data-lines]'), done = root.querySelector('[data-done]');
      const draw = () => {
        if (!lines.length) { box.innerHTML = `<div class="tl-ln"><span class="n">1</span><span class="tl-mx c3 t-label-s">${t('المسألة تظهر هنا', 'The problem appears here')}</span></div>`; done.innerHTML = ''; return; }
        let broken = false; const base = rootsOf(lines[0].r);
        box.innerHTML = lines.map((l, i) => {
          let st = '', cls = '', msg = '';
          if (i === 0) st = ui.tag(t('المسألة', 'Problem'), 'line');
          else if (broken) cls = 'after';
          else if (!rootsOf(l.r) || !base) { st = `<span class="st hint">${ic('info', 's16')}</span>`; msg = `<div class="tl-callout" style="background:var(--hint-cont);color:var(--on-hint-cont)">${t('لا أستطيع فحص هذا السطر بعد. أكمل، وسأفحص الأسطر التالية.', 'I cannot check this line yet. Carry on and I will check the next ones.')}</div>`; }
          else if (sameSet(rootsOf(l.r), base)) st = `<span class="st ok">${ic('check', 's16')}</span>`;
          else { broken = true; cls = 'bad'; st = `<span class="st bad">${ic('alert', 's16')}</span>`; const rr = rootsOf(l.r); msg = `<div class="tl-callout"><b>${t('هذا السطر غيّر الحل.', 'This line changed the answer.')}</b> ${t('حل المسألة', 'The problem gives')} ${M(setTex(base))} ${t('أما هذا السطر فيعطي', 'but this line gives')} ${M(setTex(rr))}.</div>`; }
          return `<div class="tl-ln ${cls}"><span class="n">${i + 1}</span><span class="tl-mx">${M(l.tex)}</span>${st}${ui.ibtn('trash', { cls: 'tl-del', label: t('احذف السطر', 'Delete line'), data: { del: i } })}</div>${msg}`;
        }).join('');
        const last = lines[lines.length - 1];
        done.innerHTML = lines.length > 1 && !broken && last.r.k === 'lin' && Math.abs(last.r.b - 1) < 1e-12 && sameSet(rootsOf(last.r), base) ? `<div class="tl-inl">${ui.banner('check', `<b>${t('وصلتَ إلى الحل، وكل الأسطر مكافئة.', 'You reached the answer, and every line holds.')}</b>`, 'ok')}</div>` : '';
      };
      const mf = mountDock(root, root.querySelector('[data-mf]'), {
        tabs: ['123', 'fx', 'lim'], action: t('أضف', 'Add'), ph: t('اكتب السطر', 'Type the line'),
        onEnter: (f) => { if (f.empty()) return; const r = analyse(f.lin()); if (r.k === 'noeq' || r.k === 'empty') { f.mark(false); EM.toast(t('السطر يحتاج علامة = وطرفين', 'The line needs “=” and two sides'), { icon: 'info' }); return; } lines.push({ tex: f.tex(), r }); f.clear(); draw(); },
      });
      box.addEventListener('click', (e) => { const b = e.target.closest('[data-del]'); if (!b) return; lines.splice(+b.dataset.del, 1); draw(); });
      draw();
      mf.set(['3', 'par', 'x', '−', '2', 'right', '=', '2', 'x', '+', '5']);
    },
    acts: { tlNb() { EM.toast(t('أُضيف إلى دفتر الأخطاء، وسيعود بصيغة جديدة', 'Added to the notebook; it returns as a new variant'), { icon: 'bookmark' }); } },
  });

  /* ═══════════ 7 · unsupported input ═══════════ */
  EM.reg({
    id: 'unsupported', sec: 'tools', ar: 'مسألة خارج قدرة المحلّل', en: 'Unsupported input', tab: 'tools', spec: 'SCR-TLS-07',
    render(p) {
      const src = p.src || '\\sin x=\\frac{x}{2}';
      const can = EM.isBac()
        ? [A('معادلات ومتراجحات من الدرجة الأولى', 'First-degree equations and inequalities'), A('معادلات من الدرجة الثانية', 'Quadratic equations'), A('نهايات التوابع الكسرية', 'Limits of rational functions'), A('مشتقات كثيرات الحدود والتوابع الكسرية', 'Derivatives of polynomials and rational functions')]
        : [A('معادلات من الدرجة الأولى', 'First-degree equations'), A('معادلات من الدرجة الثانية', 'Quadratic equations'), A('تبسيط الكسور والجذور', 'Simplifying fractions and roots'), A('المتطابقات الشهيرة', 'Notable identities')];
      return ui.page({
        title: '',
        body: `<div class="state" style="padding-top:var(--s3);padding-bottom:var(--s4)"><div class="art art-hero">${ART('puzzle', 128, 'compass', 'hint')}</div><h2>${t('هذه المسألة خارج ما يحلّه المحلّل الآن', 'This one is outside what the solver handles now')}</h2><p>${t('المحلّل يعمل على جهازك دون إنترنت، ويحل أنواعًا محددة بدقة. هذا لا يعني أن مسألتك بلا حل.', 'The solver runs on your device, offline, and solves specific types exactly. It does not mean your problem has no answer.')}</p></div>
          <div class="tl-prob card"><span class="overline"><span>${t('ما كتبتَه', 'What you typed')}</span></span>${MB(src)}<p class="t-label-s c2">${t('تجمع المعادلة تابعًا مثلثيًا مع حد جبري، وحلها يحتاج طريقة تقريبية لا جبرية.', 'It mixes a trigonometric function with an algebraic term; solving it needs an approximate method, not algebra.')}</p></div>
          ${ui.sec(t('جرّب بدلًا من ذلك', 'Try this instead'))}
          <button class="tl-rec" data-go="graph-lab">${ART('function', 64, 'graph', 'ok')}<span class="grow">${ui.tag(t('الخطوة الأنسب', 'Best next step'), 'ok', 'check')}<b>${t('ارسم الطرفين في مختبر الرسم', 'Graph both sides in the graph lab')}</b><small>${t('نقطة التقاطع هي الحل التقريبي', 'Where they meet is the approximate solution')}</small></span>${ic('chevF', 's20 c3')}</button>
          <div class="tl-rest">${ui.list([
            ui.li({ icon: 'edit', tile: '', title: t('عدّل المسألة', 'Edit the problem'), sub: t('ربما ينقصها قوس أو إشارة', 'Maybe a bracket or a sign is missing'), back: true }),
            ui.li({ icon: 'book', tile: 'acc', title: t('ابحث عن الدرس المناسب', 'Find the matching lesson'), sub: t('في المنهج', 'In the curriculum'), go: 'cur' }),
          ])}</div>
          ${ui.sec(t('ما يحلّه المحلّل الآن', 'What the solver handles now'))}
          ${ui.list(can.map((x) => ui.li({ icon: 'check', tile: 'ok', sm: true, title: T(x), chev: false })))}`,
        foot: `<div class="row gap2">${ui.btn(t('عدّل المسألة', 'Edit the problem'), { back: true, cls: 'grow', icon: 'edit' })}${ui.btn(t('ارسمها', 'Graph it'), { kind: 'ton', go: 'graph-lab', icon: 'graph' })}</div>`, footSep: true,
      });
    },
  });

  /* ═══════════ 8 · graph lab ═══════════ */
  const COLORS = ['var(--curve)', 'var(--curve-2)', 'var(--acc)'];
  const coefX = (m) => (Math.abs(m) < 1e-12 ? '' : `${m < 0 ? '-' : ''}${Math.abs(m) === 1 ? '' : fr(Math.abs(m))}x`);
  const FN = {
    g9: {
      main: { tex: (P) => { const x = coefX(P.m); const k = Math.abs(P.p) < 1e-12 ? (x ? '' : '0') : `${P.p < 0 ? '-' : x ? '+' : ''}${fr(Math.abs(P.p))}`; return `y=${x}${k}`; }, f: (x, P) => P.m * x + P.p, params: [{ k: 'm', min: -3, max: 3, step: 0.5 }, { k: 'p', min: -4, max: 4, step: 0.5 }] },
      half: { tex: () => 'y=-\\frac{1}{2}x+3', f: (x) => -x / 2 + 3 },
      sq: { tex: () => 'y=x^{2}', f: (x) => x * x },
    },
    bac: {
      main: { tex: (P) => `f(x)=x-1+\\frac{${P.a}}{x+1}`, f: (x, P) => x - 1 + P.a / (x + 1), params: [{ k: 'a', min: -4, max: 8, step: 1 }] },
      exp: { tex: () => 'g(x)=e^{x}', f: (x) => Math.exp(x) },
      ln: { tex: () => 'h(x)=\\ln x', f: (x) => (x > 0 ? Math.log(x) : NaN) },
    },
  };
  const ZOOM = [3, 5, 8, 12];
  const GL = {};
  const glState = () => {
    const s = EM.st.stage;
    if (!GL[s]) GL[s] = s === 'bac' ? { z: 2, tx: 0, tan: true, asym: true, P: { a: 4 }, fns: [{ k: 'main', on: true }] } : { z: 1, tx: 2, tan: false, asym: false, P: { m: 2, p: -1 }, fns: [{ k: 'main', on: true }, { k: 'half', on: true }] };
    return GL[s];
  };
  EM.reg({
    id: 'graph-lab', sec: 'tools', ar: 'مختبر الرسم', en: 'Graph lab', tab: 'tools', spec: 'SCR-TLS-08',
    render() {
      const bac = EM.isBac();
      return ui.page({
        title: t('مختبر الرسم', 'Graph lab'),
        acts: [{ icon: 'restore', act: 'tlReset', label: t('إعادة الضبط', 'Reset') }],
        body: `<div class="tl-gwrap graph-wrap"><div data-g></div><div class="tl-zoom">${ui.ibtn('zoomin', { data: { gl: 'zin' }, label: t('تكبير', 'Zoom in') })}${ui.ibtn('zoomout', { data: { gl: 'zout' }, label: t('تصغير', 'Zoom out') })}</div></div>
          <div class="tl-sl mt2"><label>x</label><input class="range" type="range" step="0.1" data-gls="tx" aria-label="${t('موضع التتبع', 'Trace position')}"><span class="v" data-glv="tx"></span></div>
          <div class="tl-read" data-read></div>
          <div class="tl-ctl"><button class="chip" data-gl="tan">${ic('graph')}${t('المماس', 'Tangent')}</button>${bac ? `<button class="chip" data-gl="asym">${ic('split')}${t('المقاربات', 'Asymptotes')}</button>` : ''}</div>
          ${ui.sec(t('التوابع', 'Functions'))}
          <div class="list" data-fns></div>
          ${ui.sec(t('المعاملات', 'Parameters'))}<div data-params></div>
          <p class="pad t-micro c3 mt3">${t('المس الرسم لتحريك نقطة التتبع.', 'Touch the graph to move the trace point.')}</p>`,
      });
    },
    mount(root) {
      const S = glState(); const st = EM.st.stage; const D = FN[st];
      const win = () => { const h = ZOOM[S.z], yh = Math.round(h * 0.8); return { xmin: -h, xmax: h, ymin: -yh - (st === 'bac' ? 1 : 0), ymax: yh - (st === 'bac' ? 1 : 0), w: 320, h: 260 }; };
      const fOf = (f) => (x) => D[f.k].f(x, S.P);
      const draw = () => {
        const o = win(); S.tx = Math.max(o.xmin, Math.min(o.xmax, S.tx));
        const vis = S.fns.filter((f) => f.on);
        const fns = vis.map((f) => ({ f: fOf(f), color: COLORS[S.fns.indexOf(f)] }));
        const asym = []; const extra = [];
        const mainOn = S.fns[0].on && S.fns[0].k === 'main';
        if (st === 'bac' && S.asym && mainOn && S.P.a !== 0) { asym.push({ x: -1 }); extra.push({ f: (x) => x - 1, color: 'var(--bad)', dash: true }); }
        const lead = vis[0]; const lines = []; const points = [];
        let y = NaN, slope = NaN;
        if (lead) {
          const f = fOf(lead); y = f(S.tx); const h = 1e-4; slope = (f(S.tx + h) - f(S.tx - h)) / (2 * h);
          if (isFinite(y) && y >= o.ymin - 0.5 && y <= o.ymax + 0.5) {
            lines.push({ x1: S.tx, y1: 0, x2: S.tx, y2: y, cls: 'tl-guide' });
            if (S.tan && isFinite(slope)) {
              let x1 = o.xmin, x2 = o.xmax;
              if (Math.abs(slope) > 1e-9) { const xa = S.tx + (o.ymin - y) / slope, xb = S.tx + (o.ymax - y) / slope; x1 = Math.max(o.xmin, Math.min(xa, xb)); x2 = Math.min(o.xmax, Math.max(xa, xb)); }
              lines.push({ x1, y1: y + slope * (x1 - S.tx), x2, y2: y + slope * (x2 - S.tx), cls: 'tan' });
            }
            points.push({ x: S.tx, y, r: 6, cls: 'drag' });
          }
        }
        root.querySelector('[data-g]').innerHTML = EMM.plot(Object.assign({ fns: extra.concat(fns), asym, lines, points, stepX: ZOOM[S.z] > 8 ? 4 : ZOOM[S.z] > 5 ? 2 : 1, stepY: ZOOM[S.z] > 8 ? 4 : ZOOM[S.z] > 5 ? 2 : 1, alt: t('رسم التوابع', 'graph of the functions') }, o));
        const r = root.querySelector('[data-gls="tx"]'); r.min = o.xmin; r.max = o.xmax; r.value = S.tx; r.style.setProperty('--v', ((S.tx - o.xmin) / (o.xmax - o.xmin)) * 100 + '%');
        root.querySelector('[data-glv="tx"]').textContent = dec(+S.tx.toFixed(1));
        const fname = lead ? (st === 'bac' ? (lead.k === 'main' ? 'f' : lead.k === 'exp' ? 'g' : 'h') : 'y') : '';
        const tanTex = isFinite(slope) && isFinite(y) ? (() => { const m = +slope.toFixed(2), k = +(y - slope * S.tx).toFixed(2); return `y=${coefX(m) || ''}${Math.abs(k) < 1e-9 ? (coefX(m) ? '' : '0') : `${k < 0 ? '-' : coefX(m) ? '+' : ''}${fr(Math.abs(k))}`}`; })() : '';
        root.querySelector('[data-read]').innerHTML = lead ? `<div><small>x</small><b>${dec(+S.tx.toFixed(2))}</b></div><div><small>${fname === 'y' ? 'y' : fname + '(x)'}</small><b>${isFinite(y) ? dec(+y.toFixed(3)) : t('غير معرّف', 'undefined')}</b></div><div><small>${t('الميل', 'Slope')}</small><b>${isFinite(slope) ? dec(+slope.toFixed(3)) : '—'}</b></div>${S.tan && tanTex ? `<div class="tl-tan"><small style="color:inherit">${t('المماس', 'Tangent')}</small>${M(tanTex)}</div>` : ''}` : `<div class="tl-rempty">${ART('function', 40, 'graph', 'mute')}<small>${t('أظهر تابعًا لتتبعه', 'Show a function to trace it')}</small></div>`;
        root.querySelector('[data-gl="tan"]').setAttribute('aria-pressed', S.tan);
        root.querySelector('[data-gl="asym"]')?.setAttribute('aria-pressed', S.asym);
        root.querySelector('[data-gl="zin"]').disabled = S.z === 0; root.querySelector('[data-gl="zout"]').disabled = S.z === ZOOM.length - 1;
      };
      const drawFns = () => {
        const presets = Object.keys(D).filter((k) => k !== 'main' && !S.fns.some((f) => f.k === k));
        root.querySelector('[data-fns]').innerHTML = S.fns.map((f, i) => `<div class="tl-fn${f.on ? '' : ' off'}"><i class="sw" style="background:${COLORS[i]}"></i><span class="tl-mx">${M(D[f.k].tex(S.P))}</span>${ui.ibtn(f.on ? 'eye' : 'eyeoff', { data: { gl: 'vis', i }, label: f.on ? t('إخفاء', 'Hide') : t('إظهار', 'Show') })}${f.k !== 'main' ? ui.ibtn('close', { data: { gl: 'rm', i }, label: t('إزالة', 'Remove') }) : ''}</div>`).join('') + `<button class="tl-add" data-gl="add"${S.fns.length >= 3 || !presets.length ? ' disabled' : ''}>${ic('plus', 's20')}${S.fns.length >= 3 ? t('وصلتَ إلى 3 توابع', 'Three functions at most') : t('أضف تابعًا', 'Add a function')}</button>`;
        root.querySelector('[data-params]').innerHTML = (D.main.params || []).map((pr) => `<div class="tl-sl"><label>${pr.k}</label><input class="range" type="range" min="${pr.min}" max="${pr.max}" step="${pr.step}" value="${S.P[pr.k]}" data-gls="${pr.k}" style="--v:${((S.P[pr.k] - pr.min) / (pr.max - pr.min)) * 100}%" aria-label="${pr.k}"><span class="v" data-glv="${pr.k}">${dec(S.P[pr.k])}</span></div>`).join('');
      };
      root.addEventListener('click', (e) => {
        const b = e.target.closest('[data-gl]'); if (!b || b.disabled) return;
        const k = b.dataset.gl, i = +b.dataset.i;
        if (k === 'zin') S.z = Math.max(0, S.z - 1);
        if (k === 'zout') S.z = Math.min(ZOOM.length - 1, S.z + 1);
        if (k === 'tan') S.tan = !S.tan;
        if (k === 'asym') S.asym = !S.asym;
        if (k === 'vis') { S.fns[i].on = !S.fns[i].on; drawFns(); }
        if (k === 'rm') { S.fns.splice(i, 1); drawFns(); }
        if (k === 'add') { const next = Object.keys(D).find((x) => x !== 'main' && !S.fns.some((f) => f.k === x)); if (next && S.fns.length < 3) S.fns.push({ k: next, on: true }); drawFns(); }
        draw();
      });
      root.addEventListener('input', (e) => {
        const r = e.target.closest('[data-gls]'); if (!r) return;
        const k = r.dataset.gls;
        if (k === 'tx') S.tx = +r.value; else { S.P[k] = +r.value; root.querySelector(`[data-glv="${k}"]`).textContent = dec(+r.value); const pr = D.main.params.find((x) => x.k === k); r.style.setProperty('--v', ((S.P[k] - pr.min) / (pr.max - pr.min)) * 100 + '%'); root.querySelector('[data-fns] .tl-fn .tl-mx').innerHTML = M(D.main.tex(S.P)); }
        draw();
      });
      const g = root.querySelector('[data-g]'); let drag = false;
      const move = (e) => { const svg = g.querySelector('svg'); if (!svg) return; const rc = svg.getBoundingClientRect(); const o = win(); const x = EMM.plot.map(o).ix(((e.clientX - rc.left) / rc.width) * 320); S.tx = Math.round(Math.max(o.xmin, Math.min(o.xmax, x)) * 10) / 10; draw(); };
      g.addEventListener('pointerdown', (e) => { drag = true; g.setPointerCapture(e.pointerId); move(e); });
      g.addEventListener('pointermove', (e) => drag && move(e));
      g.addEventListener('pointerup', () => (drag = false));
      drawFns(); draw();
    },
    acts: { tlReset() { delete GL[EM.st.stage]; EM.refresh(); EM.toast(t('عاد الرسم إلى وضعه الأول', 'The graph is back to its start'), { icon: 'restore' }); } },
  });

  /* ═══════════ 9 · BAC function study (guided) ═══════════ */
  const fsF = (x) => x - 1 + 4 / (x + 1);
  const FS = [
    { k: 'dom', n: A('التعريف', 'Domain'), title: A('مجموعة التعريف', 'The domain'), task: A('التابع كسري: نبحث أين ينعدم المقام.', 'It is a rational function: find where the denominator is zero.'),
      pred: { q: A('أي قيمة تُستبعد من مجموعة التعريف؟', 'Which value is excluded from the domain?'), opts: ['-1', '1', '0'], ok: 0 },
      lines: [['x+1=0\\ \\Rightarrow\\ x=-1', null], ['D_{f}=\\mathbb{R}\\setminus\\{-1\\}', A('النتيجة', 'Result')]],
      why: A('القسمة على صفر غير معرّفة، فنستبعد فقط القيمة التي تعدم المقام. كل عدد حقيقي آخر مقبول.', 'Division by zero is undefined, so we exclude only the value that zeroes the denominator. Every other real number is fine.') },
    { k: 'lim', n: A('النهايات', 'Limits'), title: A('النهايات عند أطراف المجال', 'Limits at the ends'), task: A(`أطراف المجال: ${M('-\\infty')} و${M('+\\infty')}، والعدد ${M('-1')} من اليسار ومن اليمين.`, `The ends: ${M('-\\infty')} and ${M('+\\infty')}, and ${M('-1')} from the left and from the right.`),
      pred: { q: A(`عندما يقترب ${M('x')} من ${M('-1')} من اليمين، إلى أين يذهب ${M('f(x)')}؟`, `As ${M('x')} approaches ${M('-1')} from the right, where does ${M('f(x)')} go?`), opts: ['+\\infty', '-\\infty', '0'], ok: 0 },
      lines: [['\\lim_{x\\to+\\infty}f(x)=+\\infty', null], ['\\lim_{x\\to-\\infty}f(x)=-\\infty', null], ['\\lim_{x\\to -1^{+}}f(x)=+\\infty', A('المقام صغير موجب', 'A tiny positive denominator')], ['\\lim_{x\\to -1^{-}}f(x)=-\\infty', A('المقام صغير سالب', 'A tiny negative denominator')]],
      why: A(`عندما يقترب ${M('x')} من ${M('-1')} يقترب المقام ${M('x+1')} من الصفر، فيكبر الكسر ${M('\\frac{4}{x+1}')} بلا حدود، وإشارة المقام تحدد الاتجاه.`, `As ${M('x')} nears ${M('-1')} the denominator ${M('x+1')} nears zero, so ${M('\\frac{4}{x+1}')} grows without bound; the sign of the denominator sets the direction.`) },
    { k: 'der', n: A('المشتق', 'Derivative'), title: A('حساب المشتق', 'The derivative'), task: A(`نشتق حدًّا حدًّا، ثم نكتب ${M("f'(x)")} جداءً لنقرأ إشارته بسهولة.`, `Differentiate term by term, then write ${M("f'(x)")} as a product to read its sign.`),
      lines: [["f'(x)=1-\\frac{4}{(x+1)^{2}}", A('مشتق المجموع', 'Sum rule')], ["f'(x)=\\frac{(x+1)^{2}-4}{(x+1)^{2}}", A('توحيد المقامات', 'Common denominator')], ["f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}", A('فرق مربعين', 'Difference of squares')]],
      why: A(`المقام ${M('(x+1)^{2}')} موجب دائمًا على مجموعة التعريف، فإشارة ${M("f'")} هي إشارة البسط ${M('(x-1)(x+3)')} فقط.`, `The denominator ${M('(x+1)^{2}')} is always positive on the domain, so the sign of ${M("f'")} is the sign of ${M('(x-1)(x+3)')} alone.`) },
    { k: 'tab', n: A('الجدول', 'Table'), title: A('إشارة المشتق وجدول التغيرات', 'Sign of f′ and variations'), task: A(`${M("f'")} ينعدم عند ${M('-3')} و${M('1')}، وغير معرّف عند ${M('-1')}.`, `${M("f'")} is zero at ${M('-3')} and ${M('1')}, and undefined at ${M('-1')}.`),
      lines: [['f(-3)=-6', A('قيمة كبرى محلية', 'Local maximum')], ['f(1)=2', A('قيمة صغرى محلية', 'Local minimum')]], table: true,
      why: A(`حيث ${M("f'>0")} يتزايد التابع، وحيث ${M("f'<0")} يتناقص. تغيّر الإشارة عند ${M('-3')} من + إلى − يعطي قيمة كبرى، وعند ${M('1')} من − إلى + قيمة صغرى.`, `Where ${M("f'>0")} the function increases; where ${M("f'<0")} it decreases. The switch from + to − at ${M('-3')} gives a maximum, and from − to + at ${M('1')} a minimum.`) },
    { k: 'asy', n: A('المقاربات', 'Asymptotes'), title: A('المقاربات', 'Asymptotes'), task: A(`مقارب شاقولي عند القيمة المستبعدة، ونختبر المستقيم ${M('y=x-1')}.`, `A vertical asymptote at the excluded value; we test the line ${M('y=x-1')}.`),
      lines: [['x=-1', A('مقارب شاقولي', 'Vertical asymptote')], ['\\lim_{x\\to\\pm\\infty}\\left(f(x)-(x-1)\\right)=\\lim_{x\\to\\pm\\infty}\\frac{4}{x+1}=0', null], ['y=x-1', A('مقارب مائل', 'Oblique asymptote')]],
      why: A(`الفرق ${M('f(x)-(x-1)=\\frac{4}{x+1}')} يقترب من الصفر عند ${M('\\pm\\infty')}. وهو موجب عندما ${M('x>-1')}، فالمنحنى فوق المقارب هناك، وتحته عندما ${M('x<-1')}.`, `The gap ${M('f(x)-(x-1)=\\frac{4}{x+1}')} tends to zero at ${M('\\pm\\infty')}. It is positive for ${M('x>-1')}, so the curve lies above the asymptote there, and below it for ${M('x<-1')}.`) },
    { k: 'graph', n: A('الرسم', 'Graph'), title: A('رسم المنحنى', 'Sketch the curve'), task: A(`نرسم المقاربين أولًا، ثم النقطتين الحديتين، ثم المماس عند ${M('x=0')}.`, `Draw the asymptotes first, then the two turning points, then the tangent at ${M('x=0')}.`),
      lines: [["y=f'(0)(x-0)+f(0)=-3x+3", A('معادلة المماس', 'Equation of the tangent')]], graph: true,
      why: A(`${M("f'(0)=1-4=-3")} و${M('f(0)=3')}، فالمماس يمر بالنقطة ${M('(0,\\,3)')} بميل ${M('-3')}.`, `${M("f'(0)=1-4=-3")} and ${M('f(0)=3')}, so the tangent passes through ${M('(0,\\,3)')} with slope ${M('-3')}.`) },
  ];
  function fsTable() {
    let h = EMM.signTable({ xs: ['-\\infty', '-3', '-1', '1', '+\\infty'], rows: [{ label: "f'(x)", cells: ['', '+', '0', '-', '||', '-', '0', '+', ''] }, { label: 'f(x)', kind: 'var', cells: [{ v: '-\\infty', pos: 'bot' }, 'up', { v: '-6', pos: 'top' }, 'down', '||', 'down', { v: '2', pos: 'bot' }, 'up', { v: '+\\infty', pos: 'top' }] }], alt: 'variation table of f' });
    h = h.replace('<div class="tt-v dbl" style="grid-column:6"></div>', `<div class="tt-v dbl tl-dbl" style="grid-column:6"><span class="l">${M('-\\infty')}</span><span class="r">${M('+\\infty')}</span></div>`);
    return h;
  }
  function fsGraph() {
    const o = { xmin: -7, xmax: 5, ymin: -10, ymax: 8, w: 320, h: 300 };
    return EMM.plot(Object.assign({ fns: [{ f: (x) => x - 1, color: 'var(--bad)', dash: true }, { f: fsF }], asym: [{ x: -1 }], lines: [{ x1: -5 / 3, y1: 8, x2: 13 / 3, y2: -10, cls: 'tan' }], points: [{ x: 1, y: 2, cls: 'solid', label: '(1, 2)', dx: -12, dy: -12 }, { x: -3, y: -6, cls: 'solid', label: '(−3, −6)', dx: -54, dy: -10 }, { x: 0, y: 3, cls: 'acc', label: '(0, 3)', dx: -42, dy: -6 }], stepY: 2, draw: !EM.st.static, alt: 'graph of f with its asymptotes and tangent' }, o));
  }
  EM.reg({
    id: 'fn-study', sec: 'tools', ar: 'دراسة تابع', en: 'Function study', tab: 'tools', stages: ['bac'], alt: 'graph-lab', spec: 'SCR-TLS-09',
    render() {
      return ui.page({
        title: t('دراسة تابع', 'Function study'),
        acts: [{ icon: 'graph', go: 'graph-lab', label: t('افتح في مختبر الرسم', 'Open in the graph lab') }],
        body: `<div class="tl-fs-pin">${MB('f(x)=x-1+\\frac{4}{x+1}')}${ART('derivative', 56, 'fx')}</div><div class="tl-fs-nav" data-nav role="tablist"></div><div data-fsb></div>`,
        foot: '<div class="row gap2" data-fsf></div>', footSep: true,
      });
    },
    mount(root, p) {
      let k = Math.min(FS.length - 1, p.step || 0), seen = k; const ans = {};
      const body = root.querySelector('[data-fsb]'), nav = root.querySelector('[data-nav]'), foot = root.querySelector('[data-fsf]');
      const draw = () => {
        const s = FS[k]; seen = Math.max(seen, k);
        nav.innerHTML = FS.map((x, i) => `<button role="tab" data-fsn="${i}" class="${i === k ? 'on' : i <= seen ? 'done' : ''}" aria-selected="${i === k}"${i > seen ? ' disabled' : ''}><b>${i !== k && i <= seen ? ic('check', 's16') : i + 1}</b><small>${T(x.n)}</small></button>`).join('');
        const predDone = !s.pred || ans[k] != null;
        const pred = s.pred ? `<div class="tl-pred"><span class="overline">${t('توقّع أولًا', 'Predict first')} · ${T(s.pred.q)}</span><div class="opts">${s.pred.opts.map((o, i) => `<button class="opt${ans[k] != null ? (i === s.pred.ok ? ' ok' : i === ans[k] ? ' bad' : ' dim') : ''}" data-fsp="${i}"${ans[k] != null ? ' disabled' : ''}>${M(o)}</button>`).join('')}</div>${ans[k] == null ? `<button class="btn btn-txt sm mt2" data-fsp="skip">${t('اكشف دون توقّع', 'Reveal without predicting')}</button>` : ans[k] === s.pred.ok ? `<p class="t-label-s cok mt2">${t('توقّع صحيح.', 'Correct prediction.')}</p>` : ans[k] >= 0 ? `<p class="t-label-s c2 mt2">${t('لا بأس، انظر لماذا:', 'No problem, here is why:')}</p>` : ''}</div>` : '';
        const lines = predDone ? `<div class="tl-lines">${s.lines.map(([x, r]) => `<div class="tl-line">${MB(x)}${r ? ui.tag(T(r), 'pri') : ''}</div>`).join('')}</div>
          ${s.table ? `<div class="mt4">${fsTable()}</div>` : ''}
          ${s.graph ? `<div class="graph-wrap mt4">${fsGraph()}<div class="tl-legend"><span><i style="background:var(--curve)"></i>${M('f')}</span><span><i class="d"></i>${t('المقاربات', 'Asymptotes')}</span><span><i style="background:var(--acc)"></i>${t('المماس', 'Tangent')}</span></div></div>` : ''}
          <button class="tl-whyb mt2" data-fsw aria-expanded="false">${t('لماذا؟', 'Why?')}${ic('chevD', 's16')}</button><p class="tl-why" data-fswp hidden>${T(s.why)}</p>` : '';
        body.innerHTML = `<div class="tl-fs"><span class="overline">${t(`الخطوة ${k + 1} من ${FS.length}`, `Step ${k + 1} of ${FS.length}`)}</span><h2 class="t-h2 mt1">${T(s.title)}</h2><p class="c2 t-body-s">${T(s.task)}</p>${pred}${lines}
          ${k === FS.length - 1 && predDone ? `<div class="mt5 tl-done" role="status">${ART('trophy', 68, 'check', 'ok')}<div class="grow"><b>${t('اكتملت الدراسة', 'The study is complete')}</b><span>${t('هذا الترتيب نفسه يكسبك علامات كل جزء في ورقة الامتحان.', 'This same order earns the marks of each part in the exam.')}</span></div></div>` : ''}</div>`;
        const last = k === FS.length - 1;
        foot.innerHTML = ui.btn('', { kind: 'out', icon: 'chevB', label: t('السابق', 'Previous'), act: 'tlFsPrev', disabled: k === 0, cls: 'lg' }) +
          (last ? ui.btn(t('تدرّب على مسألة مشابهة', 'Practise a similar one'), { go: 'lesson', cls: 'grow', size: 'lg' }) : ui.btn(`${t('التالي', 'Next')}: ${T(FS[k + 1].n)}`, { act: 'tlFsNext', cls: 'grow', size: 'lg', disabled: !predDone, iconEnd: 'chevF' }));
        root.querySelector('.scr-body').scrollTo({ top: 0 });
      };
      root.addEventListener('click', (e) => {
        const n = e.target.closest('[data-fsn]'); if (n && !n.disabled) { k = +n.dataset.fsn; draw(); return; }
        const pp = e.target.closest('[data-fsp]'); if (pp) { ans[k] = pp.dataset.fsp === 'skip' ? -1 : +pp.dataset.fsp; draw(); return; }
        const w = e.target.closest('[data-fsw]'); if (w) { const q = root.querySelector('[data-fswp]'); q.hidden = !q.hidden; w.setAttribute('aria-expanded', !q.hidden); }
      });
      curFs = { next: () => { if (k < FS.length - 1) { k++; draw(); } }, prev: () => { if (k > 0) { k--; draw(); } } };
      draw();
    },
    acts: {
      tlFsNext() { curFs && curFs.next(); },
      tlFsPrev() { curFs && curFs.prev(); },
    },
  });

  /* ═══════════ 10 · number & fraction models (G9) ═══════════ */
  const MD = { n: 3, d: 4 };
  EM.reg({
    id: 'models', sec: 'tools', ar: 'الكسور ومستقيم الأعداد', en: 'Fractions & number line', tab: 'tools', stages: ['g9'], alt: 'tools', spec: 'SCR-TLS-11',
    render() {
      return ui.page({
        title: t('الكسور ومستقيم الأعداد', 'Fractions & number line'),
        body: `<div class="tl-mdl"><div class="tl-intro">${ART('fractions', 64)}<p class="c2 t-body-s">${t('غيّر البسط والمقام، وشاهد الكسر على الشريط وعلى مستقيم الأعداد معًا.', 'Change the top and bottom and watch the fraction on the bar and the number line together.')}</p></div>
          <div class="card mt4"><div class="tl-fin">
            <div class="stepper"><small>${t('البسط', 'Numerator')}</small>${ui.ibtn('plus', { cls: 'filled', data: { md: 'n', d: 1 }, label: t('زِد البسط', 'Numerator up') })}${ui.ibtn('minus', { cls: 'filled', data: { md: 'n', d: -1 }, label: t('أنقص البسط', 'Numerator down') })}</div>
            <div class="tl-big" data-mdf></div>
            <div class="stepper"><small>${t('المقام', 'Denominator')}</small>${ui.ibtn('plus', { cls: 'filled', data: { md: 'd', d: 1 }, label: t('زِد المقام', 'Denominator up') })}${ui.ibtn('minus', { cls: 'filled', data: { md: 'd', d: -1 }, label: t('أنقص المقام', 'Denominator down') })}</div>
          </div></div>
          ${ui.sec(t('على الشريط', 'On the bar'))}<div class="tl-bars" data-mdb></div>
          ${ui.sec(t('على مستقيم الأعداد', 'On the number line'))}<div class="graph-wrap"><div data-mdl></div></div>
          <div class="tl-facts" data-mdx></div></div>`,
      });
    },
    mount(root) {
      const draw = () => {
        const { n, d } = MD, v = n / d, g = gcd(n, d) || 1;
        root.querySelector('[data-mdf]').innerHTML = M(`\\frac{${n}}{${d}}`);
        const bars = Math.max(1, Math.ceil(n / d));
        root.querySelector('[data-mdb]').innerHTML = Array.from({ length: bars }, (_, b) => `<div class="tl-bar">${Array.from({ length: d }, (_, i) => `<i class="${b * d + i < n ? 'on' : ''}"></i>`).join('')}</div>`).join('');
        const max = Math.max(1, Math.ceil(v)), W = 320, pad = 20, sx = (x) => pad + (x / max) * (W - 2 * pad);
        let s = `<line x1="${pad - 8}" y1="34" x2="${W - pad + 8}" y2="34" class="ax"/>`;
        for (let i = 0; i <= max * d; i++) { const big = i % d === 0; s += `<line x1="${sx(i / d)}" y1="${big ? 26 : 29}" x2="${sx(i / d)}" y2="${big ? 42 : 39}" class="tk${big ? ' big' : ''}"/>`; if (big) s += `<text x="${sx(i / d)}" y="60" text-anchor="middle">${i / d}</text>`; }
        s += `<circle cx="${sx(v)}" cy="34" r="8" class="pt"/>`;
        root.querySelector('[data-mdl]').innerHTML = `<svg class="tl-nl" viewBox="0 0 ${W} 68" dir="ltr" role="img" aria-label="${n}/${d}">${s}</svg>`;
        root.querySelector('[data-mdx]').innerHTML = `<div><small>${t('عشري', 'Decimal')}</small><b>${dec(v)}</b></div><div><small>${t('مختزل', 'Reduced')}</small><b>${M(g === 1 ? `\\frac{${n}}{${d}}` : (d / g === 1 ? String(n / g) : `\\frac{${n / g}}{${d / g}}`))}</b></div><div><small>${t('كسور مكافئة', 'Equivalent')}</small><b>${M(`\\frac{${2 * n}}{${2 * d}}=\\frac{${3 * n}}{${3 * d}}`)}</b></div><div><small>${t('نسبة مئوية', 'Percent')}</small><b>${dec(+(v * 100).toFixed(2))}%</b></div>`;
        root.querySelectorAll('[data-md="d"][data-d="-1"]').forEach((b) => (b.disabled = d <= 1));
        root.querySelectorAll('[data-md="n"][data-d="-1"]').forEach((b) => (b.disabled = n <= 0));
      };
      root.addEventListener('click', (e) => { const b = e.target.closest('[data-md]'); if (!b || b.disabled) return; const k = b.dataset.md; MD[k] = Math.max(k === 'd' ? 1 : 0, Math.min(k === 'd' ? 12 : 24, MD[k] + +b.dataset.d)); draw(); });
      draw();
    },
  });

  /* ═══════════ 11 · history ═══════════ */
  let histFilter = 'all';
  EM.reg({
    id: 'tool-history', sec: 'tools', ar: 'سجل الأدوات', en: 'Tools history', tab: 'tools', spec: 'SCR-TLS-10',
    states: ['default', 'empty'],
    render(p, c) {
      const empty = c.state === 'empty' || EM.data.tools.cleared[EM.st.stage];
      if (empty) return ui.page({ title: t('السجل', 'History'), body: ui.empty({ art: `<div class="art art-hero">${ART('empty-box', 140, 'history', 'mute')}</div>`, title: t('لا شيء في السجل بعد', 'Nothing in the history yet'), body: t('حساباتك ومعادلاتك ورسومك تظهر هنا، وتبقى على جهازك فقط.', 'Your calculations, equations and graphs appear here, and stay on your device only.'), btn: { label: t('افتح الآلة الحاسبة', 'Open the calculator'), go: 'calc', icon: 'calc' }, btn2: { label: t('حل معادلة', 'Solve an equation'), go: 'solver' } }) });
      const F = { all: null, calc: ['calc'], solve: ['solve', 'check', 'study'], graph: ['graph'] };
      const items = EM.data.tools.history[EM.st.stage].filter((h) => !F[histFilter] || F[histFilter].includes(h.kind));
      const days = [...new Set(items.map((h) => h.day))];
      return ui.page({
        title: t('السجل', 'History'),
        acts: [{ icon: 'trash', act: 'tlClear', label: t('امسح السجل', 'Clear history') }],
        body: `${ui.chips([{ k: 'all', label: t('الكل', 'All') }, { k: 'calc', label: t('حسابات', 'Calculations'), icon: 'calc' }, { k: 'solve', label: t('معادلات', 'Equations'), icon: 'steps' }, { k: 'graph', label: t('رسوم', 'Graphs'), icon: 'graph' }], histFilter, 'tlFilter')}
          ${days.length ? days.map((d) => `<div class="tl-hist-day">${dayTxt(d)}</div>${ui.list(items.filter((h) => h.day === d).map(histLi))}`).join('') : `<div class="pad mt5">${ui.banner('info', t('لا عناصر من هذا النوع.', 'No items of this kind.'))}</div>`}
          <p class="pad t-micro c3 mt4" style="display:flex;gap:6px;align-items:center">${ic('shield', 's16')}${t('السجل محفوظ على جهازك فقط.', 'The history stays on your device only.')}</p>`,
      });
    },
    acts: {
      tlFilter(el) { histFilter = el.dataset.v; EM.refresh(); },
      tlClear() { EM.dialog({ icon: 'trash', tone: 'bad', title: t('امسح السجل؟', 'Clear the history?'), body: t('يُحذف السجل من هذا الجهاز ولا يمكن التراجع. تقدّمك في الدروس لا يتأثر.', 'The history is deleted from this device and cannot be undone. Your lesson progress is not affected.'), actions: [{ label: t('إلغاء', 'Cancel') }, { label: t('امسح', 'Clear'), kind: 'danger', act: () => { EM.data.tools.cleared[EM.st.stage] = true; EM.refresh(); EM.toast(t('مُسح السجل', 'History cleared'), { icon: 'check' }); } }] }); },
    },
  });
})();
