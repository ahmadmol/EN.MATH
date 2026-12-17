/* EN.MATH L3 · review (SCR-REV-*): mistakes notebook, one mistake, smart review, how review works, G8 error hunter.
   Rules: a mistake is fixed only by solving a NEW variant; "sure but wrong" comes first; spacing 1 → 3 → 7 → 21 days;
   games never punish (no hearts, the timer only removes a speed bonus). */
(function () {
  const { t, T, ui, ic, M, MB } = EM;
  const A = (ar, en) => ({ ar, en });
  /** 3D art from js/art-ill.js, with a fallback while it is absent */
  const hasArt = (n) => !!(window.EMA && EMA.I && EMA.I[n]);
  const ART = (name, size, fb, tile = '') => (hasArt(name) ? EMA.ill(name, { size }) : fb ? `<span class="itile ${tile} rv-fb" style="width:${Math.round(size * 0.62)}px;height:${Math.round(size * 0.62)}px">${ic(fb, size >= 80 ? 's32' : 's24')}</span>` : '');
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
  const stats = (items) => `<div class="rv-stats stat3">${items.map((s) => `<div><span class="${s.cls}">${ic(s.icon, 's20')}</span><b>${s.v}</b><small>${s.l}</small></div>`).join('')}</div>`;

  EM.css(`
  .rv-sum { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .rv-sum > div { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3); display:flex; flex-direction:column; gap:2px; }
  .rv-sum b { font: 600 var(--t-h2)/1.1 var(--f-display); font-variant-numeric: tabular-nums; }
  .rv-sum small { font-size: var(--t-micro); color: var(--ink-2); font-weight: 500; }
  .rv-sum .bad b { color: var(--bad); } .rv-sum .ok b { color: var(--ok); } .rv-sum .acc b { color: var(--acc); }
  .rv-card { display:flex; flex-direction:column; gap: var(--s3); animation: fade-up var(--d-md) var(--e-dec) both; }
  .rv-card.fixed { opacity: .82; }
  .rv-head { display:flex; align-items:center; gap: var(--s2); flex-wrap: wrap; }
  .rv-head .t-micro { margin-inline-start: auto; }
  .rv-q { background: var(--surface-2); border-radius: var(--r-sm); }
  .rv-ans { display:grid; grid-template-columns: 1fr auto 1fr; gap: var(--s2); align-items: stretch; }
  .rv-ans > div { border-radius: var(--r-sm); padding: var(--s2) var(--s3); display:flex; flex-direction:column; gap:4px; align-items:center; text-align:center; }
  .rv-ans small { font-size: var(--t-micro); font-weight: 600; }
  .rv-ans .m { font-size: 1.25rem; }
  .rv-mine { background: var(--bad-cont); color: var(--on-bad-cont); }
  .rv-mine .m { color: inherit; text-decoration: line-through; text-decoration-thickness: 1.5px; text-decoration-color: color-mix(in srgb, var(--bad) 60%, transparent); }
  .rv-right { background: var(--ok-cont); color: var(--on-ok-cont); }
  .rv-right .m { color: inherit; }
  .rv-ans .arr { display:grid; place-items:center; color: var(--ink-3); }
  .rv-why { font-size: var(--t-body-s); line-height: 1.65; color: var(--ink-2); }
  .rv-sure { display:inline-flex; align-items:center; gap:4px; }
  .rv-sec { padding: 0 var(--gutter); }
  .rv-sec + .rv-sec { margin-top: var(--s5); }
  .rv-sec h3 { font: 600 var(--t-h3)/1.4 var(--f-body); margin-bottom: var(--s2); display:flex; align-items:center; gap: var(--s2); }
  .rv-twin .opts { margin-top: var(--s3); }
  .rv-due .li .end { font-size: var(--t-micro); }
  .rv-curve { width:100%; height:auto; overflow: visible; }
  .rv-curve .c { fill:none; stroke: var(--pri); stroke-width: 2.5; stroke-linejoin: round; stroke-linecap: round; stroke-dasharray: 1; animation: draw 1.4s var(--e-std) both; }
  .rv-curve .base { fill:none; stroke: var(--ink-3); stroke-width: 1.5; stroke-dasharray: 4 4; opacity: .7; }
  .rv-curve .ax { stroke: var(--line-2); stroke-width: 1; }
  .rv-curve .dot { fill: var(--acc); stroke: var(--surface); stroke-width: 2; }
  .rv-curve .lb { font: 600 11px var(--f-latin); fill: var(--ink-2); }
  .rv-curve .cap { font: 500 10.5px var(--f-body); fill: var(--ink-3); }
  .rv-mx { display:grid; grid-template-columns: 56px repeat(3, 1fr); gap: 6px; padding: 0 var(--gutter); }
  .rv-mx > div { border-radius: 12px; padding: 8px 6px; font-size: var(--t-micro); line-height: 1.4; text-align:center; display:flex; flex-direction:column; justify-content:center; gap:2px; }
  .rv-mx .h { font-weight: 700; color: var(--ink-2); background: none; padding: 4px; }
  .rv-mx .c { background: var(--surface); border: 1px solid var(--line); min-height: 64px; }
  .rv-mx .c b { font-size: var(--t-label-s); font-weight: 600; }
  .rv-mx .c.top { background: var(--bad-cont); color: var(--on-bad-cont); border-color: transparent; }
  .rv-mx .c.good { background: var(--ok-cont); color: var(--on-ok-cont); border-color: transparent; }
  .rv-conf { display:flex; gap: var(--s2); padding: 0 var(--gutter); }
  .rv-conf span { flex:1; min-height: 44px; border-radius: var(--r-full); border: 1.5px solid var(--line-2); display:flex; align-items:center; justify-content:center; gap:6px; font-size: var(--t-label-s); font-weight: 600; background: var(--surface); }
  .rv-conf span.on { border-color: var(--pri); background: var(--pri-soft); color: var(--pri); }
  .eh-time { height: 4px; border-radius: 2px; background: var(--surface-3); overflow: hidden; margin: var(--s2) var(--gutter) 0; }
  .eh-time i { display:block; height:100%; background: var(--acc); border-radius: inherit; transition: width 1s linear; }
  .eh-time.out i { background: var(--ink-3); }
  .eh-lines { display:flex; flex-direction:column; gap: var(--s2); margin-top: var(--s4); }
  .eh-lines .opt { justify-content: space-between; min-height: 64px; }
  .eh-lines .opt .n { width: 26px; height: 26px; border-radius: 50%; background: var(--surface-2); display:grid; place-items:center; font: 700 12px var(--f-latin); color: var(--ink-2); flex: none; }
  .eh-lines .opt .m { font-size: 1.2rem; }
  .eh-lines .opt.bad { animation: shake .32s; }
  .eh-round { font: 700 var(--t-label-s) var(--f-latin); color: var(--ink-2); min-width: 40px; text-align: center; }
  `);

  /* ── L3.3 premium layer: notebook by unit, progress to fixed, art-led review ── */
  EM.css(`
  .rv-fb { border-radius:30%; }
  .rv-hero { display:flex; align-items:center; gap:var(--s3); margin:0 var(--gutter) var(--s3); padding:var(--s3) var(--s4); border-radius:var(--r-lg); background: radial-gradient(120% 120% at 100% 0%, color-mix(in srgb, var(--ok) 14%, transparent), transparent 60%), var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  [dir=rtl] .rv-hero { background: radial-gradient(120% 120% at 0% 0%, color-mix(in srgb, var(--ok) 14%, transparent), transparent 60%), var(--surface); }
  .rv-hero .art, .rv-hero .rv-fb { flex:none; filter: drop-shadow(0 10px 12px rgb(0 0 0 / .14)); }
  .rv-hero .grow { min-width:0; }
  .rv-hnum { display:flex; align-items:baseline; gap:6px; margin:2px 0 var(--s2); }
  .rv-hnum b { font: 600 var(--t-display)/1.1 var(--f-display); color:var(--ok); font-variant-numeric: tabular-nums; }
  .rv-hnum small { font-size:var(--t-label-s); color:var(--ink-2); }
  .rv-hero .bar { height:8px; }
  .rv-anim .bar > i { animation: rv-grow 1s var(--e-std) .25s both; transform-origin:left; }
  [dir=rtl] .rv-anim .bar > i { transform-origin:right; }
  .rv-sum > div { box-shadow: var(--hl), var(--e1); }
  .rv-entry { display:grid; grid-template-columns:1fr 1fr; gap:var(--s3); padding:0 var(--gutter); margin-top:var(--s3); }
  .rv-et { display:flex; align-items:center; gap:var(--s2); min-height:64px; padding:var(--s2) var(--s3); border-radius:var(--r-md); background:var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); text-align:start; transition: transform var(--d-md) var(--e-spring2); }
  .rv-et:active { transform: scale(.97); }
  .rv-et .art, .rv-et .rv-fb { flex:none; }
  .rv-et b { display:block; font-weight:600; font-size:var(--t-label-s); line-height:1.3; }
  .rv-et small { display:block; font-size:var(--t-micro); color:var(--ink-2); line-height:1.35; margin-top:1px; }
  .rv-gh { display:flex; align-items:center; gap:var(--s3); padding:var(--s5) var(--gutter) var(--s2); }
  .rv-gh .art, .rv-gh .rv-fb { flex:none; }
  .rv-gh b { display:block; font: 600 var(--t-h3)/1.35 var(--f-display); }
  .rv-gh small { display:block; font-size:var(--t-micro); color:var(--ink-3); margin-top:1px; }
  .rv-gh .bar { width:64px; flex:none; height:6px; }
  .rv-card { overflow:hidden; padding-inline-start: calc(var(--s4) + 3px); }
  .rv-card::before { content:''; position:absolute; inset-block:14px; inset-inline-start:0; width:4px; border-radius:0 4px 4px 0; background:var(--bad); opacity:.85; }
  [dir=rtl] .rv-card::before { border-radius:4px 0 0 4px; }
  .rv-card.fixed::before { background:var(--ok); }
  .rv-card .rv-q { padding:var(--s2) var(--s3); }
  .rv-ans > div { border:1px solid transparent; }
  .rv-mine { border-color: color-mix(in srgb, var(--bad) 20%, transparent) !important; }
  .rv-right { border-color: color-mix(in srgb, var(--ok) 22%, transparent) !important; }
  .rv-sec h3 .art, .rv-sec h3 .rv-fb { flex:none; margin-block:-6px; }
  .rv-won { display:flex; align-items:center; gap:var(--s2); }
  .rv-won .banner { flex:1; }
  .rv-won .ch { flex:none; }
  .rv-shero { position:relative; display:inline-grid; place-items:center; }
  .rv-shero .art { filter: drop-shadow(0 14px 16px rgb(0 0 0 / .14)); animation: rv-pop .6s var(--e-spring2) both; }
  .rv-cbadge { position:absolute; top:4px; inset-inline-end:-6px; min-width:40px; height:40px; padding:0 10px; border-radius:var(--r-full); background:var(--acc); color:var(--on-acc); font:700 1.15rem/40px var(--f-latin); text-align:center; box-shadow: 0 0 0 4px var(--bg), 0 8px 16px -8px color-mix(in srgb, var(--acc) 80%, transparent); animation: rv-pop .5s var(--e-spring2) .35s both; }
  .rv-due .li .tag { background: var(--pri-soft); color: var(--pri); }
  .rv-rvis { position:relative; display:flex; align-items:flex-end; justify-content:center; padding-top:var(--s2); }
  .rv-rvis::before { content:''; position:absolute; inset:0 -8% -8%; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 18%, transparent), transparent); }
  .rv-rvis > * { position:relative; }
  .rv-rvis .ch { margin-inline-end:-16px; z-index:1; }
  .rv-rvis > .art:not(.ch) { filter: drop-shadow(0 14px 16px rgb(0 0 0 / .16)); animation: rv-pop .7s var(--e-spring2) .1s both; }
  .rv-stats { width:100%; }
  .rv-stats > div { box-shadow: var(--hl), var(--e1); animation: rv-rise var(--d-lg) var(--e-dec) .25s both; }
  .rv-stats > div:nth-child(2) { animation-delay:.33s; } .rv-stats > div:nth-child(3) { animation-delay:.41s; }
  .rv-iv .step .n { width:30px; height:30px; inset-inline-start:-37px; line-height:26px; box-shadow: 0 0 0 4px var(--bg); }
  .rv-iv .step { padding-bottom:var(--s3); }
  .rv-curve .ar { fill: color-mix(in srgb, var(--pri) 10%, transparent); stroke:none; animation: rv-fade 1s var(--e-std) .5s both; }
  .rv-curve .dot { transform-box: fill-box; transform-origin:center; animation: rv-pop .4s var(--e-spring2) both; animation-delay: calc(var(--i) * 140ms + .5s); }
  .rv-mx .c { box-shadow: var(--hl); }
  .rv-cal { display:flex; align-items:center; gap:var(--s3); }
  .rv-cal .art, .rv-cal .rv-fb { flex:none; }
  .eh-lines .opt { border-radius:var(--r-md); box-shadow: var(--hl), var(--e1); border-color:var(--line); }
  .eh-lines .opt .n { background:var(--pri-soft); color:var(--pri); }
  .eh-lines .opt.ok .n { background:var(--ok); color:var(--surface); }
  .eh-time { height:5px; border-radius:3px; }
  @keyframes rv-pop { 0% { transform: scale(.5); opacity:0 } 100% { transform:none; opacity:1 } }
  @keyframes rv-rise { from { opacity:0; transform: translateY(12px) } }
  @keyframes rv-grow { from { transform: scaleX(0) } }
  @keyframes rv-fade { from { opacity:0 } }
  [data-stage=bac] .rv-shero .art, [data-stage=bac] .rv-rvis > .art, [data-stage=bac] .rv-cbadge { animation-timing-function: var(--e-dec); }
  [data-motion=reduced] .rv-anim .bar > i, [data-motion=reduced] .rv-shero .art, [data-motion=reduced] .rv-cbadge, [data-motion=reduced] .rv-rvis > .art, [data-motion=reduced] .rv-stats > div, [data-motion=reduced] .rv-curve .ar, [data-motion=reduced] .rv-curve .dot { animation:none !important; }
  @media (prefers-reduced-motion: reduce) { .rv-anim .bar > i, .rv-shero .art, .rv-cbadge, .rv-rvis > .art, .rv-stats > div, .rv-curve .ar, .rv-curve .dot { animation:none !important; } }
  @media (max-width: 359px) { .rv-et small { display:none; } .rv-hero { padding:var(--s3); } .rv-gh .bar { width:44px; } }
  `);

  /* ═══════════ fixtures ═══════════ */
  const TWINS = {
    m1: { q: '\\frac{1}{2}+\\frac{1}{3}', opts: [{ m: '\\frac{5}{6}', ok: true }, { m: '\\frac{2}{5}', why: A(`هذا الخطأ نفسه: جمعتَ البسطين والمقامين. وحّد المقامات: ${M('\\frac{3}{6}+\\frac{2}{6}')}`, `The same slip: tops and bottoms added. Use ${M('\\frac{3}{6}+\\frac{2}{6}')}`) }, { m: '\\frac{1}{6}', why: A('ضربتَ الكسرين بدل جمعهما.', 'You multiplied instead of adding.') }] },
    m2: { q: '\\sqrt{36+64}', opts: [{ m: '10', ok: true }, { m: '14', why: A(`الجذر لا يتوزع على الجمع: ${M('\\sqrt{100}=10')}`, `A root does not split over a sum: ${M('\\sqrt{100}=10')}`) }, { m: '100', why: A('100 هو ما تحت الجذر. خذ جذره.', '100 is what is under the root. Take its root.') }] },
    m3: { q: '(x-3)^{2}', opts: [{ m: 'x^{2}-6x+9', ok: true }, { m: 'x^{2}-9', why: A(`الحد الأوسط ${M('-6x')} ناقص.`, `The middle term ${M('-6x')} is missing.`) }, { m: 'x^{2}+9', why: A('ينقص الحد الأوسط، والإشارة تبقى + للمربع.', 'The middle term is missing.') }] },
    m4: { q: '\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', opts: [{ m: '6', ok: true }, { m: '0', why: A(`${M('\\frac{0}{0}')} ليست صفرًا. حلّل: ${M('\\frac{(x-3)(x+3)}{x-3}')}`, `${M('\\frac{0}{0}')} is not zero. Factor: ${M('\\frac{(x-3)(x+3)}{x-3}')}`) }, { m: '9', why: A(`بعد الاختصار يبقى ${M('x+3')}، وعند ${M('x=3')} يساوي 6.`, `After cancelling, ${M('x+3')} remains: 6 at ${M('x=3')}.`) }] },
    m5: { q: "g(x)=x^{3}-x,\\ g'(1)", opts: [{ m: '2', ok: true }, { m: '1', why: A(`مشتق ${M('x^{3}')} هو ${M('3x^{2}')}، فالناتج ${M('3-1=2')}.`, `${M('x^{3}')} differentiates to ${M('3x^{2}')}: ${M('3-1=2')}.`) }, { m: '0', why: A(`هذه قيمة ${M('g(1)')} لا ${M("g'(1)")}.`, `That is ${M('g(1)')}, not ${M("g'(1)")}.`) }] },
    m6: { q: "f'(x)=\\frac{(x-2)(x+1)}{x^{2}+1},\\ x>2", opts: [{ m: '+', ok: true }, { m: '-', why: A(`على ${M('x>2')} العاملان موجبان والمقام موجب دائمًا.`, `For ${M('x>2')} both factors are positive and the denominator always is.`) }, { m: '0', why: A('ينعدم عند 2 فقط، لا على المجال كله.', 'It vanishes only at 2, not on the whole interval.') }] },
    m7: { q: 'P(A\\cap B)=\\frac{1}{6},\\ P(B)=\\frac{1}{3},\\ P(A|B)', opts: [{ m: '\\frac{1}{2}', ok: true }, { m: '\\frac{1}{18}', why: A(`ضربتَ بدل أن تقسم: ${M('P(A|B)=\\frac{P(A\\cap B)}{P(B)}')}`, `You multiplied instead of dividing: ${M('P(A|B)=\\frac{P(A\\cap B)}{P(B)}')}`) }, { m: '\\frac{1}{3}', why: A(`هذه ${M('P(B)')} نفسها.`, `That is ${M('P(B)')} itself.`) }] },
  };
  const DUE = {
    g9: [[A('القاسم المشترك الأكبر', 'Greatest common divisor'), 3, A('اليوم', 'today')], [A('الأعداد العادية والعشرية', 'Rationals & decimals'), 2, A('منذ يومين', '2 days ago')], [A('الأعداد الطبيعية والصحيحة', 'Natural & whole numbers'), 4, A('منذ 3 أيام', '3 days ago')], [A('المتطابقات الشهيرة', 'Notable identities'), 2, A('اليوم', 'today')]],
    bac: [[A('عدم التعيين 0/0', 'Indeterminate 0/0'), 2, A('اليوم', 'today')], [A('قواعد الاشتقاق', 'Derivative rules'), 2, A('منذ يومين', '2 days ago')], [A('المقارب الأفقي', 'Horizontal asymptote'), 3, A('اليوم', 'today')], [A('سلوك التابع عند ±∞', 'Behaviour at ±∞'), 4, A('منذ 4 أيام', '4 days ago')], [A('الإثبات بالتدريج', 'Proof by induction'), 3, A('أمس', 'yesterday')]],
  };
  const dueCount = () => (EM.isBac() ? 12 : 4);
  const HUNT = {
    g9: [
      { lines: ['2(x+3)=10', '2x+3=10', '2x=7', 'x=3.5'], wrong: 1, why: A(`العدد 2 يُضرب في الحدين: ${M('2x+6=10')}، ومنه ${M('x=2')}.`, `2 multiplies both terms: ${M('2x+6=10')}, so ${M('x=2')}.`) },
      { lines: ['\\frac{2}{3}+\\frac{1}{4}', '=\\frac{2+1}{3+4}', '=\\frac{3}{7}'], wrong: 1, why: A(`لا نجمع المقامات بل نوحّدها: ${M('\\frac{8}{12}+\\frac{3}{12}=\\frac{11}{12}')}`, `Denominators are not added: ${M('\\frac{8}{12}+\\frac{3}{12}=\\frac{11}{12}')}`) },
      { lines: ['(x-2)^{2}', '=x^{2}-2^{2}', '=x^{2}-4'], wrong: 1, why: A(`نسي الحد الأوسط: ${M('(x-2)^{2}=x^{2}-4x+4')}`, `The middle term is missing: ${M('(x-2)^{2}=x^{2}-4x+4')}`) },
      { lines: ['\\sqrt{9+16}', '=\\sqrt{9}+\\sqrt{16}', '=7'], wrong: 1, why: A(`الجذر لا يتوزع على الجمع: ${M('\\sqrt{25}=5')}`, `A root does not split over a sum: ${M('\\sqrt{25}=5')}`) },
      { lines: ['x^{2}-7x+12=0', '(x-3)(x-4)=0', 'x=-3,\\ x=-4'], wrong: 2, why: A(`من ${M('x-3=0')} نجد ${M('x=3')} لا ${M('-3')}.`, `${M('x-3=0')} gives ${M('x=3')}, not ${M('-3')}.`) },
    ],
    bac: [
      { lines: ['\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', '=\\lim_{x\\to 3}\\frac{(x-3)(x+3)}{x-3}', '=\\lim_{x\\to 3}(x-3)=0'], wrong: 2, why: A(`بعد الاختصار يبقى ${M('x+3')}، والنهاية 6.`, `After cancelling, ${M('x+3')} remains: the limit is 6.`) },
      { lines: ['f(x)=x^{3}+2x', "f'(x)=3x^{2}+2x", "f'(2)=16"], wrong: 1, why: A(`مشتق ${M('2x')} هو 2: ${M("f'(x)=3x^{2}+2")}`, `The derivative of ${M('2x')} is 2: ${M("f'(x)=3x^{2}+2")}`) },
      { lines: ['f(x)=e^{2x}', "f'(x)=e^{2x}", "f'(0)=1"], wrong: 1, why: A(`${M("(e^{u})'=u'e^{u}")}، أي ${M("f'(x)=2e^{2x}")}`, `${M("(e^{u})'=u'e^{u}")}, so ${M("f'(x)=2e^{2x}")}`) },
      { lines: ['\\ln 6', '=\\ln 2+\\ln 3', '=\\ln 2\\times\\ln 3'], wrong: 2, why: A(`${M('\\ln(ab)=\\ln a+\\ln b')}، لا جداءهما.`, `${M('\\ln(ab)=\\ln a+\\ln b')}, not their product.`) },
      { lines: ['P(A|B)=\\frac{P(A\\cap B)}{P(B)}', '=\\frac{1}{4}\\times\\frac{1}{2}', '=\\frac{1}{8}'], wrong: 1, why: A(`نقسم على ${M('P(B)')} لا نضرب: ${M('\\frac{1}{4}\\div\\frac{1}{2}=\\frac{1}{2}')}`, `Divide by ${M('P(B)')}, do not multiply: ${M('\\frac{1}{4}\\div\\frac{1}{2}=\\frac{1}{2}')}`) },
    ],
  };
  /* which unit each fixture mistake belongs to, with the unit's 3D object */
  const UNIT = { m1: ['fractions', A('الأعداد والكسور', 'Numbers & fractions')], m2: ['fractions', A('الأعداد والكسور', 'Numbers & fractions')], m3: ['algebra', A('القوى والحساب بالرموز', 'Powers & algebra')], m4: ['limit', A('النهايات والاستمرار', 'Limits & continuity')], m5: ['derivative', A('الاشتقاق', 'Derivatives')], m6: ['derivative', A('الاشتقاق', 'Derivatives')], m7: ['probability', A('الاحتمالات', 'Probability')] };
  const unitOf = (m) => UNIT[m.id] || ['symbols', m.skill];
  const fixedSet = () => (EM.st.rvFixed = EM.st.rvFixed || new Set());
  const allMistakes = () => EM.data.mistakes[EM.st.stage].map((m) => Object.assign({}, m, { fixed: m.fixed || fixedSet().has(m.id) }));

  /* ═══════════ mistakes notebook ═══════════ */
  const card = (m) => `<article class="card rv-card${m.fixed ? ' fixed' : ''}">
      <div class="rv-head">${ui.tag(T(m.skill), m.fixed ? 'ok' : 'bad', m.fixed ? 'check' : 'wrench')}${m.sure && !m.fixed ? ui.tag(t('كنت متأكدًا', 'You were sure'), 'acc', 'target') : ''}<span class="t-micro c3">${T(m.when)}</span></div>
      <div class="mb s rv-q">${M(m.q)}</div>
      <div class="rv-ans"><div class="rv-mine"><small>${t('إجابتك', 'You wrote')}</small>${M(m.mine)}</div><span class="arr">${ic('chevF', 's20')}</span><div class="rv-right"><small>${t('الصواب', 'Right')}</small>${M(m.right)}</div></div>
      <p class="rv-why">${T(m.why)}</p>
      <div class="row">${m.fixed ? `<span class="t-label-s cok row gap1">${ic('shieldcheck', 's18')}${t('أُصلح بصيغة جديدة', 'Fixed on a new variant')}</span>` : ui.btn(t('أصلحه بصيغة جديدة', 'Fix it on a new variant'), { kind: 'ton', size: 'sm', go: 'mistake', p: { id: m.id }, icon: 'wrench' })}<span class="grow"></span>${ui.ibtn('chevF', { go: 'mistake', p: { id: m.id }, label: t('التفاصيل', 'Details') })}</div>
    </article>`;
  let rvCalm = false; // a filter change redraws without replaying the entrance motion
  EM.reg({
    id: 'mistakes', sec: 'review', ar: 'دفتر الأخطاء', en: 'Mistakes notebook', spec: 'SCR-REV-01',
    states: ['default', 'empty', 'loading'],
    render(p, c) {
      if (c.state === 'loading') return ui.page({ title: t('دفتر الأخطاء', 'Mistakes notebook'), large: true, body: ui.skel('cards') });
      const all = allMistakes(); const open = all.filter((m) => !m.fixed);
      if (c.state === 'empty') return ui.page({ title: t('دفتر الأخطاء', 'Mistakes notebook'), body: ui.empty({ mood: 'correct', art: hasArt('empty-notebook') ? `<div class="art art-hero">${EMA.ill('empty-notebook', { size: 150 })}</div>` : undefined, title: t('دفترك نظيف', 'Your notebook is clear'), body: t('كل خطأ يظهر هنا مع ما تعنيه إجابتك، ويعود بصيغة جديدة حتى يُصلح. الخطأ جزء من التعلّم، لا علامة عليك.', 'Every mistake appears here with what your answer meant, and returns as a new variant until fixed. Mistakes are part of learning, not a mark against you.'), btn: { label: t('عودة إلى المسار', 'Back to the path'), tab: 'home' } }) });
      const f = EM.st.rvF || 'open';
      const list = all.filter((m) => (f === 'open' ? !m.fixed : f === 'fixed' ? m.fixed : f === 'sure' ? m.sure && !m.fixed : true)).sort((a, b) => (a.fixed - b.fixed) || (b.sure - a.sure));
      const sure = open.filter((m) => m.sure).length;
      const fixedN = all.length - open.length + 34, totalN = fixedN + open.length;
      /* group the filtered list by unit, keeping the priority order inside each group */
      const groups = [];
      list.forEach((m) => { const [art, name] = unitOf(m); const key = T(name); let g = groups.find((x) => x.key === key); if (!g) { g = { key, art, items: [] }; groups.push(g); } g.items.push(m); });
      const gHead = (g) => { const inUnit = all.filter((m) => T(unitOf(m)[1]) === g.key); const fx = inUnit.filter((m) => m.fixed).length; return `<div class="rv-gh">${ART(g.art, 44, 'book')}<div class="grow"><b>${g.key}</b><small>${t(`${fx} من ${inUnit.length} مُصلحة`, `${fx} of ${inUnit.length} fixed`)}</small></div>${ui.bar(inUnit.length ? fx / inUnit.length : 0, 'ok')}</div>`; };
      return ui.page({ title: t('دفتر الأخطاء', 'Mistakes notebook'), large: true, sub: t('أخطاؤك مجانية: كل واحد منها درس صغير.', 'Your mistakes are free: each one is a small lesson.'), acts: [{ icon: 'help', go: 'review-method', label: t('كيف تعمل المراجعة', 'How review works') }], bodyCls: rvCalm ? '' : 'rv-anim', body: `
        <div class="rv-hero">${ART('notebook', 88, 'notebook')}<div class="grow"><span class="overline">${t('التقدّم نحو «مُصلح»', 'Progress to fixed')}</span><div class="rv-hnum"><b>${cnt(fixedN)}</b><small>${t(`من ${totalN} خطأ`, `of ${totalN} mistakes`)}</small></div>${ui.bar(fixedN / totalN, 'ok')}</div></div>
        <div class="rv-sum"><div class="bad"><b>${open.length}</b><small>${t('تنتظر الإصلاح', 'waiting')}</small></div><div class="acc"><b>${sure}</b><small>${t('كنت متأكدًا', 'you were sure')}</small></div><div class="ok"><b>${fixedN}</b><small>${t('أُصلحت حتى الآن', 'fixed so far')}</small></div></div>
        <div class="rv-entry"><button class="rv-et" data-go="smart-review">${ART('calendar', 44, 'refresh', 'acc')}<span class="grow"><b>${t('المراجعة الذكية', 'Smart review')}</b><small>${t(`${dueCount()} مهارات مستحقة`, `${dueCount()} skills due`)}</small></span></button><button class="rv-et" data-go="error-hunter">${ART('magnifier', 44, 'search', 'hint')}<span class="grow"><b>${t('صيّاد الأخطاء', 'Error hunter')}</b><small>${t('أين السطر الخاطئ؟', 'Which line is wrong?')}</small></span></button></div>
        <div class="mt4">${ui.chips([{ k: 'open', label: t('غير مُصلحة', 'To fix'), count: open.length }, { k: 'sure', label: t('كنت متأكدًا', 'Sure but wrong'), icon: 'target', count: sure }, { k: 'fixed', label: t('مُصلحة', 'Fixed') }, { k: 'all', label: t('الكل', 'All') }], f, 'rvf')}</div>
        ${list.length ? groups.map((g) => `${gHead(g)}<div class="cards">${g.items.map(card).join('')}</div>`).join('') : `<div class="cards mt3"><div class="card flat row">${ic('check', 's20 cok')}<span class="t-body-s c2">${t('لا شيء في هذا التصنيف.', 'Nothing in this filter.')}</span></div></div>`}
        ${sure ? `<p class="pad t-micro c3 mt4">${t('الأخطاء التي كنت متأكدًا منها تأتي أولًا: هي أكثر ما يستحق الإصلاح.', 'Mistakes you were sure about come first: they matter most.')}</p>` : ''}`,
        foot: open.length ? ui.btn(t(`أصلحها كلها (${open.length})`, `Fix them all (${open.length})`), { block: true, size: 'lg', go: 'fix-round', icon: 'wrench' }) : '' });
    },
    mount(root) { if (!rvCalm) countUp(root); rvCalm = false; },
    acts: { rvf: (el) => { EM.st.rvF = el.dataset.v; rvCalm = true; EM.refresh(); } },
  });

  /* ═══════════ one mistake ═══════════ */
  const h3art = (name, fb, tile) => (hasArt(name) ? EMA.ill(name, { size: 40 }) : `<span class="itile sm ${tile}">${ic(fb, 's18')}</span>`);
  EM.reg({
    id: 'mistake', sec: 'review', ar: 'خطأ واحد', en: 'One mistake', spec: 'SCR-REV-02',
    states: ['default', 'success'],
    render(p, c) {
      const all = allMistakes(); const m = all.find((x) => x.id === p.id) || all.find((x) => !x.fixed) || all[0];
      const tw = TWINS[m.id]; const done = c.state === 'success' || fixedSet().has(m.id);
      return ui.page({ title: T(m.skill), body: `
        <div class="rv-sec"><span class="overline">${T(m.when)}${m.sure ? ' · ' + t('كنت متأكدًا', 'you were sure') : ' · ' + t('كنت تخمّن', 'you guessed')}</span><div class="q-math mt2">${MB(m.q)}</div>
          <div class="rv-ans"><div class="rv-mine"><small>${t('إجابتك', 'You wrote')}</small>${M(m.mine)}</div><span class="arr">${ic('chevF', 's20')}</span><div class="rv-right"><small>${t('الصواب', 'Right')}</small>${M(m.right)}</div></div></div>
        <div class="rv-sec"><h3>${h3art('magnifier', 'quote', 'bad')}${t('ما تعنيه إجابتك', 'What your answer means')}</h3><p class="rv-why">${T(m.why)}</p></div>
        <div class="rv-sec rv-twin"><h3>${h3art('puzzle', 'refresh', 'acc')}${t('صيغة جديدة لتصلحه', 'A new variant to fix it')}</h3>
          <p class="t-body-s c2">${t('الخطأ يُعدّ مُصلحًا عندما تحل صيغة جديدة منه، لا السؤال نفسه.', 'It counts as fixed when you solve a new variant, not the same question.')}</p>
          <div class="q-math">${MB(tw.q)}</div>
          <div class="opts g3" style="display:grid;grid-template-columns:repeat(3,1fr)">${tw.opts.map((o, i) => `<button class="opt center${done && o.ok ? ' ok' : ''}" data-act="twin" data-v="${i}" ${done ? 'disabled' : ''}>${M(o.m)}</button>`).join('')}</div>
          <div data-tw class="mt3">${done ? `<div class="rv-won">${ART('shield', 56)}` + ui.banner('shieldcheck', t('أُصلح. سيعود في المراجعة بعد 3 أيام لنتأكد أنه ثبت.', 'Fixed. It returns in review in 3 days to check it stuck.'), 'ok') + '</div>' : ''}</div></div>
        <div class="rv-sec"><h3>${h3art('book', 'book', '')}${t('ارجع إلى الفكرة', 'Back to the idea')}</h3>${ui.list([ui.li({ icon: 'book', sm: true, title: t('ملخص الدرس', 'Lesson summary'), sub: T(m.skill), go: 'lesson-ref' }), ui.li({ icon: 'play', sm: true, tile: 'acc', title: t('تدريب قصير على المهارة', 'A short practice on the skill'), sub: t('3 أسئلة · نحو 4 دقائق', '3 questions · about 4 min'), go: 'smart-review', p: { go: 1 } })], 'bare')}</div>` });
    },
    acts: {
      twin(el) {
        const all = allMistakes(); const id = (EM.cur().p || {}).id; const m = all.find((x) => x.id === id) || all.find((x) => !x.fixed) || all[0];
        const o = TWINS[m.id].opts[+el.dataset.v]; const box = [...EM.root.querySelectorAll('[data-tw]')].pop();
        if (o.ok) {
          fixedSet().add(m.id); el.classList.add('ok'); el.parentNode.querySelectorAll('.opt').forEach((b) => (b.disabled = true));
          box.innerHTML = `<div class="reveal rv-won">${ui.cmp('correct', { size: 60 })}${ui.banner('shieldcheck', t('أحسنت، أُصلح الخطأ. سيعود في المراجعة بعد 3 أيام لنتأكد أنه ثبت.', 'Well done, the mistake is fixed. It returns in review in 3 days to check it stuck.'), 'ok')}</div>`;
          EM.buzz && EM.buzz(12);
        } else { el.classList.add('bad'); box.innerHTML = `<div class="reveal">${ui.banner('bulb', T(o.why), 'hint')}</div>`; }
      },
    },
  });

  /* ═══════════ smart review ═══════════ */
  EM.reg({
    id: 'smart-review', sec: 'review', ar: 'المراجعة الذكية', en: 'Smart review', modal: true, spec: 'SCR-REV-03 · spaced 1/3/7/21',
    states: ['default', 'success', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ close: true, title: t('المراجعة الذكية', 'Smart review'), body: ui.empty({ mood: 'sleep', title: t('لا مراجعة مستحقة اليوم', 'Nothing due today'), body: t('المهارات تعود في وقتها: بعد يوم، ثم 3، ثم 7، ثم 21 يومًا. أقرب مراجعة غدًا.', 'Skills return on time: after 1, 3, 7, then 21 days. The next one is tomorrow.'), btn: { label: t('كيف تعمل المراجعة', 'How review works'), go: 'review-method', kind: 'ton' } }) });
      if (p.go && c.state !== 'success') return EM.player.render();
      const due = DUE[EM.st.stage];
      if (p.done || c.state === 'success') {
        const ok = p.ok ?? 3, total = p.total ?? 3;
        return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="celebrate"><div class="rv-rvis">${ui.cmp(EM.by('celebrate', 'success'), { size: 104, force: true })}${ART('star', 84)}</div><h1 class="t-h1">${t('ثبّتّ ما تعلّمته', 'You locked it in')}</h1><p class="c2 t-body-s" style="max-width:30ch">${t('المهارات التي راجعتها تعود الآن بفواصل أطول.', 'The skills you reviewed now come back at longer intervals.')}</p>
          ${stats([{ v: `${cnt(ok)}/${total}`, l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: cnt(Math.min(due.length, 3)), l: t('مهارات', 'skills'), icon: 'refresh', cls: 'cp' }, { v: `+${cnt(ok * 5)}`, l: 'XP', icon: 'star', cls: 'cgold' }])}</div>
          ${ui.sec(t('المراجعة القادمة', 'Next review'))}<div class="rv-due">${ui.list(due.slice(0, 3).map(([n, l], i) => ui.li({ lead: ui.mg(Math.min(4, l + (i < ok ? 1 : 0)), 30), title: T(n), sub: i < ok ? `${T(EM.MASTERY[l])} ← ${T(EM.MASTERY[Math.min(4, l + 1)])}` : T(EM.MASTERY[l]), end: `<span class="tag">${[t('بعد 7 أيام', 'in 7 days'), t('بعد 3 أيام', 'in 3 days'), t('بعد 21 يومًا', 'in 21 days')][i]}</span>`, chev: false })))}</div></div>
          <div class="scr-foot"><div class="col gap2">${ui.btn(t('تم', 'Done'), { block: true, size: 'lg', act: 'home' })}${dueCount() > 3 ? ui.btn(t(`راجع ${dueCount() - 3} مهارات أخرى`, `Review ${dueCount() - 3} more skills`), { kind: 'txt', block: true, go: 'smart-review', p: { go: 1 } }) : ''}</div></div>`;
      }
      return ui.page({ close: true, title: '', body: `<div class="celebrate" style="padding-bottom:var(--s2)">${hasArt('calendar') ? `<div class="rv-shero art-hero">${EMA.ill('calendar', { size: 124 })}<span class="rv-cbadge num">${dueCount()}</span></div>` : ui.ring(1, { size: 104, sw: 8, cls: 'acc', inner: `<b class="num t-h1">${dueCount()}</b>` })}<span class="overline">${t('المراجعة الذكية', 'Smart review')}</span><h1 class="t-h1">${t(`${dueCount()} مهارات حان وقت مراجعتها`, `${dueCount()} skills are due`)}</h1><p class="c2 t-body-s" style="max-width:31ch">${t('المراجعة قبل أن تنسى تثبّت المهارة أكثر من إعادة الدرس كله.', 'Reviewing just before you forget fixes a skill better than redoing the lesson.')}</p><div class="as-meta" style="display:flex;gap:8px">${ui.tag(t('نحو 8 دقائق', 'about 8 min'), '', 'clock')}${ui.tag(t('أسئلة بصيغ جديدة', 'new variants'), '', 'refresh')}</div></div>
        ${ui.sec(t('المستحقة', 'Due'))}<div class="rv-due">${ui.list(due.map(([n, l, w]) => ui.li({ lead: ui.mg(l, 30), title: T(n), sub: T(EM.MASTERY[l]), end: `<span>${T(w)}</span>`, chev: false })))}</div>${dueCount() > due.length ? `<p class="pad t-micro c3 mt2">${t(`و${dueCount() - due.length} مهارات أخرى في الجلسات التالية.`, `And ${dueCount() - due.length} more in the next sessions.`)}</p>` : ''}
        <div class="pad mt4"><button class="card flat tap row" data-go="review-method">${ic('help', 's20 cp')}<span class="grow t-label-s">${t('لماذا هذه المهارات الآن؟', 'Why these skills now?')}</span>${ic('chevF', 's18 c3')}</button></div>`, foot: ui.btn(t('ابدأ المراجعة', 'Start reviewing'), { block: true, size: 'lg', go: 'smart-review', p: { go: 1 }, icon: 'play' }) });
    },
    mount(root, p, c) {
      if (!p.go || c.state !== 'default' || p.done) { countUp(root); return; }
      root.classList.add('player');
      const keys = EM.isBac() ? ['tf', 'input', 'categorize'] : ['tf', 'choice', 'numline'];
      EM.player.mount(root, keys.map((k) => ({ q: k })), { noFix: true, onDone: (S) => EM.go('smart-review', { done: 1, ok: S.res.filter((r) => r === 'ok').length, total: S.res.length }, { replace: true, anim: 'up' }) });
    },
    acts: {
      home: () => EM.reset('home', {}, 'down'),
      exit: () => EM.dialog({ icon: 'bookmark', title: t('توقف المراجعة؟', 'Stop reviewing?'), body: t('ما راجعته محفوظ، والباقي يبقى مستحقًا.', 'What you reviewed is saved; the rest stays due.'), actions: [{ label: t('توقف', 'Stop'), act: () => EM.back() }, { label: t('تابع', 'Keep going'), kind: 'pri' }] }),
    },
  });

  /* ═══════════ how review works ═══════════ */
  function curveSVG() {
    const W = 320, H = 150, pad = 24, days = 24, reviews = [1, 3, 7, 21], S = [0.7, 1.8, 4.2, 10, 30];
    const sx = (d) => pad + (d / days) * (W - 2 * pad), sy = (r) => H - pad - r * (H - 2 * pad - 8);
    let d = '', t0 = 0;
    [...reviews, days].forEach((tEnd, k) => { for (let x = t0; x <= tEnd + 1e-9; x += 0.25) { const r = 0.25 + 0.75 * Math.exp(-(x - t0) / S[k]); d += `${d ? 'L' : 'M'}${sx(x).toFixed(1)} ${sy(r).toFixed(1)}`; } if (k < reviews.length) d += `L${sx(tEnd).toFixed(1)} ${sy(1).toFixed(1)}`; t0 = tEnd; });
    let base = ''; for (let x = 0; x <= days; x += 0.25) base += `${base ? 'L' : 'M'}${sx(x).toFixed(1)} ${sy(0.08 + 0.92 * Math.exp(-x / 0.9)).toFixed(1)}`;
    return `<svg class="rv-curve" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${t('منحنى التذكر مع المراجعات', 'Memory curve with reviews')}"><line class="ax" x1="${pad}" y1="${H - pad}" x2="${W - pad}" y2="${H - pad}"/><line class="ax" x1="${pad}" y1="${pad - 6}" x2="${pad}" y2="${H - pad}"/><path class="base" d="${base}"/><path class="ar" d="${d}L${sx(days).toFixed(1)} ${sy(0).toFixed(1)}L${sx(0).toFixed(1)} ${sy(0).toFixed(1)}Z"/><path class="c" pathLength="1" d="${d}"/>${reviews.map((r, i) => `<circle class="dot" style="--i:${i}" cx="${sx(r)}" cy="${sy(1)}" r="5"/><text class="lb" x="${sx(r)}" y="${H - 8}" text-anchor="middle">${r}</text>`).join('')}<text class="cap" x="${W - pad}" y="${pad - 10}" text-anchor="end">${t('ما تتذكره', 'what you remember')}</text></svg>`;
  }
  EM.reg({
    id: 'review-method', sec: 'review', ar: 'كيف تعمل المراجعة', en: 'How review works', spec: 'SCR-REV-04',
    render() {
      const cell = (cls, b, s) => `<div class="c ${cls}"><b>${b}</b><span>${s}</span></div>`;
      return ui.page({ title: t('كيف تعمل المراجعة', 'How review works'), large: true, sub: t('ننسى بسرعة، والمراجعة في وقتها تبطئ النسيان.', 'We forget fast; well-timed review slows it down.'), body: `
        <div class="pad"><div class="card">${curveSVG()}<div class="row t-micro c2 mt2" style="justify-content:center;gap:16px"><span class="row gap1"><svg width="18" height="4"><line x1="0" y1="2" x2="18" y2="2" stroke="var(--pri)" stroke-width="3"/></svg>${t('مع المراجعة', 'with review')}</span><span class="row gap1"><svg width="18" height="4"><line x1="0" y1="2" x2="18" y2="2" stroke="var(--ink-3)" stroke-width="2" stroke-dasharray="4 3"/></svg>${t('بلا مراجعة', 'without')}</span></div></div></div>
        ${ui.sec(t('الفواصل', 'The intervals'))}<div class="pad rv-iv"><div class="steps-tl">${[[A('بعد يوم', 'After 1 day'), A('أول عودة سريعة، قبل أن تبهت الفكرة.', 'A quick first return before the idea fades.')], [A('بعد 3 أيام', 'After 3 days'), A('إن أجبت صحيحًا يطول الفاصل.', 'Answer right and the gap grows.')], [A('بعد 7 أيام', 'After 7 days'), A('المهارة صارت «ثابتة».', 'The skill becomes Proficient.')], [A('بعد 21 يومًا', 'After 21 days'), A('مراجعة الإتقان، ثم فواصل أطول.', 'A mastery check, then longer gaps.')]].map(([h, s], i) => `<div class="step done"><span class="n">${[1, 3, 7, 21][i]}</span><b class="t-label">${T(h)}</b><p class="t-body-s c2 mt1">${T(s)}</p></div>`).join('')}</div><p class="t-micro c3">${t('إن أخطأت يعود الفاصل إلى البداية، دون أن تخسر شيئًا آخر.', 'A miss resets the gap to the start, and nothing else is lost.')}</p></div>
        ${ui.sec(t('ثقتك تغيّر الخطة', 'Your confidence shapes the plan'))}<p class="pad t-body-s c2" style="margin-bottom:var(--s3)">${t('بعد بعض الأسئلة نسألك: هل أنت متأكد؟', 'After some questions we ask: how sure are you?')}</p>
        <div class="rv-conf"><span class="on">${ic('target', 's18')}${t('متأكد', 'Sure')}</span><span>${t('ربما', 'Maybe')}</span><span>${t('أخمّن', 'Guessing')}</span></div>
        <div class="rv-mx mt4"><div class="h"></div><div class="h">${t('متأكد', 'Sure')}</div><div class="h">${t('ربما', 'Maybe')}</div><div class="h">${t('أخمّن', 'Guess')}</div>
          <div class="h">${t('صح', 'Right')}</div>${cell('good', t('ثابتة', 'Solid'), t('فاصل أطول', 'longer gap'))}${cell('', t('تثبيت', 'Firming'), t('مراجعة قريبة', 'review soon'))}${cell('', t('حظ', 'Lucky'), t('تعود قريبًا', 'returns soon'))}
          <div class="h">${t('خطأ', 'Wrong')}</div>${cell('top', t('الأهم', 'Top priority'), t('أول الإصلاح', 'fixed first'))}${cell('', t('إصلاح', 'Fix'), t('صيغة جديدة', 'new variant'))}${cell('', t('متوقع', 'Expected'), t('نعيد الشرح', 'we re-teach'))}</div>
        <div class="pad mt4 rv-anim"><div class="card rv-cal">${ART('target', 56, 'target', 'ok')}<div class="grow"><b class="t-label">${t('دقة ثقتك', 'Your calibration')}</b><p class="t-micro c2 mt1">${t('حين تقول «متأكد» تصيب في 86% من المرات', 'When you say “sure” you are right 86% of the time')}</p><div class="mt2">${ui.bar(0.86, 'ok')}</div></div></div></div>`,
        foot: ui.btn(t(`راجع ${dueCount()} مهارات الآن`, `Review ${dueCount()} skills now`), { block: true, size: 'lg', go: 'smart-review', icon: 'refresh' }) });
    },
  });

  /* ═══════════ G8 error hunter ═══════════ */
  const ROUND_S = 40;
  EM.reg({
    id: 'error-hunter', sec: 'review', ar: 'صيّاد الأخطاء (G8)', en: 'Error hunter (G8)', modal: true, cls: 'player', spec: 'G8 · find the wrong line · gentle timer',
    states: ['default', 'success'],
    render(p, c) {
      if (c.state === 'success' || p.done) {
        const found = p.found ?? 5, quick = p.quick ?? 4;
        return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="celebrate"><div class="rv-rvis">${ui.cmp(EM.by('celebrate', 'success'), { size: 104, force: true })}${ART(quick >= 4 ? 'trophy' : 'medal', 92)}</div><span class="overline">${t('صيّاد الأخطاء', 'Error hunter')}</span><h1 class="t-h1">${quick >= 4 ? t('عين المصحح', 'A marker’s eye') : t('صيد موفق', 'Good hunting')}</h1><p class="c2 t-body-s" style="max-width:30ch">${t('اكتشاف أخطاء غيرك يدرّبك على اكتشاف أخطائك قبل المصحح.', 'Spotting others’ mistakes trains you to catch your own before the marker does.')}</p>
          ${stats([{ v: `${cnt(found)}/5`, l: t('أخطاء وجدتها', 'found'), icon: 'search', cls: 'cok' }, { v: cnt(quick), l: t('من أول نظرة', 'at first look'), icon: 'bolt', cls: 'cacc' }, { v: `+${cnt(found * 4 + quick * 2)}`, l: 'XP', icon: 'star', cls: 'cgold' }])}</div>
          <div class="pad"><div class="card row">${ART('gem', 48, 'gem', 'gem')}<div class="grow"><b class="t-label">${EM.sgn(5)} ${t('جواهر', 'gems')}</b><p class="t-micro c2">${t('للتجميل فقط', 'Cosmetic only')}</p></div></div></div></div>
          <div class="scr-foot"><div class="col gap2">${ui.btn(t('العب مجددًا', 'Play again'), { block: true, size: 'lg', go: 'error-hunter', p: {}, icon: 'refresh' })}${ui.btn(t('تم', 'Done'), { kind: 'txt', block: true, back: true })}</div></div>`;
      }
      return `<div class="player-top">${ui.ibtn('close', { act: 'exit', label: t('خروج', 'Exit') })}<div class="seg" data-seg></div><span class="eh-round" data-rd></span></div><div class="eh-time" data-time><i style="width:100%"></i></div>
        <div class="scr-body"><div class="q-area"><span class="kind-pill">${ic('search', 's16')}${t('صيّاد الأخطاء', 'Error hunter')}</span><h2 class="t-h2 mt2">${t('أين السطر الخاطئ؟', 'Which line is wrong?')}</h2><div class="eh-lines" data-lines></div><div data-why class="mt4"></div></div></div>
        <div class="scr-foot"><button class="btn btn-pri lg block" data-nx disabled>${t('اضغط السطر الخاطئ', 'Tap the wrong line')}</button></div>`;
    },
    mount(root, p, c) {
      if (c.state === 'success' || p.done) { countUp(root); return; }
      const R = HUNT[EM.st.stage]; let k = 0, found = 0, quick = 0, tries = 0, left = ROUND_S, timer = null, solved = false;
      const $ = (s) => root.querySelector(s);
      const draw = () => {
        const r = R[k]; tries = 0; solved = false; left = ROUND_S;
        $('[data-seg]').innerHTML = R.map((_, i) => `<i class="${i < k ? 'done' : i === k ? 'now' : ''}"></i>`).join('');
        $('[data-rd]').textContent = `${k + 1}/${R.length}`;
        $('[data-lines]').innerHTML = r.lines.map((l, i) => `<button class="opt" data-ln="${i}"><span class="n">${i + 1}</span><span class="grow" style="display:flex;justify-content:center">${M(l)}</span></button>`).join('');
        $('[data-why]').innerHTML = ''; const nx = $('[data-nx]'); nx.disabled = true; nx.textContent = t('اضغط السطر الخاطئ', 'Tap the wrong line');
        const tm = $('[data-time]'); tm.classList.remove('out'); tm.firstElementChild.style.transition = 'none'; tm.firstElementChild.style.width = '100%';
        clearInterval(timer); timer = setInterval(() => { if (solved) return; left--; tm.firstElementChild.style.transition = ''; tm.firstElementChild.style.width = `${Math.max(0, left / ROUND_S) * 100}%`; if (left <= 0) { clearInterval(timer); tm.classList.add('out'); EM.toast(t('انتهت مكافأة السرعة. خذ وقتك، لا شيء يضيع.', 'The speed bonus ended. Take your time; nothing is lost.'), { icon: 'clock' }); } }, 1000);
        root.querySelector('.scr-body').scrollTo(0, 0);
      };
      $('[data-lines]').addEventListener('click', (e) => {
        const b = e.target.closest('[data-ln]'); if (!b || solved) return; const r = R[k]; const i = +b.dataset.ln;
        if (i === r.wrong) {
          solved = true; found++; if (tries === 0 && left > 0) quick++;
          b.classList.add('ok'); root.querySelectorAll('[data-ln]').forEach((x) => { if (x !== b) x.classList.add('dim'); x.disabled = true; });
          $('[data-why]').innerHTML = `<div class="reveal">${ui.banner('check', `<b>${tries === 0 ? t('من أول نظرة.', 'At first look.') : t('وجدته.', 'Found it.')}</b> ${T(r.why)}`, 'ok')}</div>`;
          const nx = $('[data-nx]'); nx.disabled = false; nx.textContent = k === R.length - 1 ? t('النتيجة', 'See result') : t('الجولة التالية', 'Next round');
          EM.buzz && EM.buzz(12);
        } else { tries++; b.classList.remove('bad'); void b.offsetWidth; b.classList.add('bad'); setTimeout(() => b.classList.remove('bad'), 700); EM.toast(t('هذا السطر صحيح. تتبّع الانتقال من سطر إلى الذي يليه.', 'That line is right. Follow how each line leads to the next.'), { icon: 'search', ms: 2000 }); }
      });
      $('[data-nx]').addEventListener('click', () => { if (!solved) return; k++; if (k >= R.length) { clearInterval(timer); EM.go('error-hunter', { done: 1, found, quick }, { replace: true, anim: 'up' }); } else draw(); });
      draw();
      return () => clearInterval(timer);
    },
    acts: { exit: () => EM.dialog({ icon: 'game', title: t('تنهي اللعبة؟', 'End the game?'), body: t('لا شيء يُخصم منك. تُحفظ الجولات التي أنهيتها.', 'Nothing is taken from you. Finished rounds are kept.'), actions: [{ label: t('أنهِ', 'End'), act: () => EM.back() }, { label: t('تابع', 'Keep playing'), kind: 'pri' }] }) },
  });
})();
