/* EN.MATH L3 · question types (EDUCATIONAL_STRATEGY §6, 18 types).
   Each handler: render(q) → html · mount(el, q, api) · value(el) · check(q, v) → {v:'ok'|'bad'|'form'|'invalid', why} · show(el, q, v, res, final).
   api.ready(bool) enables "Check"; drags always have a tap alternative; maths stays in LTR islands. */
(function () {
  const { t, T, ic, M, MB, ui } = EM;
  const L = 'ABCDEFGH';
  const tx = (o) => (o == null ? '' : o.m != null ? M(o.m) : T(o.t || o));
  const sameArr = (a, b) => a.length === b.length && a.every((x, i) => x === b[i]);
  const gcd = (a, b) => (b ? gcd(b, a % b) : Math.abs(a));

  EM.css(`
  .q-fig { margin: var(--s3) 0; }
  .opt.form { border-color: var(--hint); background: var(--hint-cont); box-shadow: inset 0 0 0 1px var(--hint); }
  .opt.form .k { background: var(--hint); border-color: var(--hint); color: var(--surface); }
  .tf2 { display:grid; grid-template-columns:1fr 1fr; gap:var(--s2); }
  .tf2 .opt { justify-content:center; font-weight:600; min-height:56px; }
  .reasons { margin-top: var(--s4); }
  .reasons .overline { margin-bottom: var(--s2); display:block; }
  .eq-line { display:flex; flex-wrap:wrap; align-items:center; justify-content:center; gap:6px; direction:ltr; font-family:var(--f-math); font-size:1.5rem; padding:var(--s4) 0; }
  .ord { display:flex; flex-direction:column; gap:var(--s2); }
  .ord-row { display:flex; align-items:center; gap:var(--s2); background:var(--surface); border:1.5px solid var(--line-2); border-radius:var(--r-md); padding:6px 6px 6px 12px; transition: transform var(--d-md) var(--e-spring), border-color var(--d-sm); }
  [dir=rtl] .ord-row { padding:6px 12px 6px 6px; }
  .ord-row .n { width:26px; height:26px; border-radius:50%; background:var(--surface-2); display:grid; place-items:center; font:700 12px var(--f-latin); color:var(--ink-2); flex:none; }
  .ord-row .c { flex:1; min-width:0; font-size:var(--t-body-s); }
  .ord-row .ar { display:flex; flex-direction:column; }
  .ord-row .ar button { width:44px; height:28px; display:grid; place-items:center; color:var(--ink-2); border-radius:8px; }
  .ord-row .ar button:active { background:var(--surface-2); }
  .ord-row.ok { border-color:var(--ok); background:var(--ok-cont); } .ord-row.bad { border-color:var(--bad); background:var(--bad-cont); }
  .match { display:grid; grid-template-columns:1fr 1fr; gap:var(--s2) var(--s4); }
  .match .col { gap:var(--s2); }
  .match .opt { min-height:56px; justify-content:center; padding:var(--s2); }
  .match .opt.pair0 { border-color:var(--pri); background:var(--pri-soft); } .match .opt.pair1 { border-color:var(--acc); background:var(--acc-cont); } .match .opt.pair2 { border-color:var(--hint); background:var(--hint-cont); } .match .opt.pair3 { border-color:var(--gem); background:var(--gem-cont); }
  .lines { display:flex; flex-direction:column; gap:var(--s2); }
  .lines .opt { justify-content:space-between; }
  .lines .opt .m { font-size:1.15rem; }
  .bucket2 { display:grid; grid-template-columns:1fr 1fr; gap:var(--s2); margin-top:var(--s4); }
  .bucket { min-height:132px; border-radius:var(--r-md); border:2px dashed var(--line-2); padding:var(--s3); display:flex; flex-direction:column; gap:var(--s2); align-items:center; text-align:center; transition: border-color var(--d-sm), background var(--d-sm); }
  .bucket.armed { border-color:var(--pri); background:var(--pri-soft); }
  .bucket b { font-size:var(--t-label-s); }
  .bucket .toks { gap:6px; }
  .bucket .tok { min-height:40px; padding:0 10px; box-shadow:none; }
  .pts-grid { position:relative; }
  .stepper-row { display:flex; justify-content:center; gap:var(--s6); margin-top:var(--s3); direction:ltr; }
  .stepper-row .stepper { flex-direction:column; gap:2px; align-items:center; }
  .stepper-row label { font: italic 600 15px var(--f-math); color:var(--ink-2); }
  .stepper-row .v { font-size:1.25rem; }
  .stepper-row .ibtn { width:42px; height:42px; } .stepper-row .v { min-width:36px; }
  @media (max-width:340px) { .stepper-row { gap:var(--s4); } .stepper-row .ibtn { width:38px; height:38px; } }
  .sl { display:flex; align-items:center; gap:var(--s2); direction:ltr; }
  .sl label { font: italic 600 1.05rem var(--f-math); width:22px; text-align:center; color:var(--ink-2); }
  .sl .v { font: 600 1rem var(--f-latin); width:40px; text-align:center; font-variant-numeric:tabular-nums; }
  .fbar { display:flex; height:64px; border-radius:var(--r-sm); overflow:hidden; border:2px solid var(--ink-2); direction:ltr; }
  .fbar button { flex:1; border-inline-end:1.5px solid var(--ink-3); transition: background var(--d-sm); }
  .fbar button:last-child { border-inline-end:0; }
  .fbar button.on { background:var(--pri); }
  .fbar.ok { border-color:var(--ok); } .fbar.ok button.on { background:var(--ok); } .fbar.bad { border-color:var(--bad); }
  .bal { width:100%; height:auto; overflow:visible; }
  .bal .beam { transition: transform var(--d-xl) var(--e-spring); transform-origin: 160px 64px; }
  .bal .pan { fill: var(--surface-2); stroke: var(--line-2); stroke-width:1.5; }
  .bal text { font: italic 600 22px var(--f-math); fill: var(--math-ink); }
  .bal .post { fill: var(--ink-3); }
  .ops { display:grid; grid-template-columns:1fr 1fr; gap:var(--s2); }
  .ops .tok { justify-content:center; direction:ltr; font-family:var(--f-math); font-size:1.1rem; }
  .moves { display:flex; flex-direction:column; gap:4px; margin-top:var(--s3); align-items:center; }
  .moves .m { font-size:1.1rem; color:var(--ink-2); }
  .build { display:flex; flex-direction:column; gap:var(--s2); }
  .build .bl { display:flex; align-items:center; gap:var(--s3); padding:var(--s2) var(--s3); border-radius:var(--r-sm); background:var(--surface); border:1px solid var(--line); animation: fade-up var(--d-md) var(--e-dec) both; }
  .build .bl .m { font-size:1.2rem; } .build .bl .n { font:700 12px var(--f-latin); color:var(--ink-3); width:18px; }
  .geo { width:100%; height:auto; overflow:visible; }
  .geo .seg { stroke: var(--math-ink); stroke-width:2.5; } .geo .pt { fill: var(--math-ink); } .geo text { font: italic 600 16px var(--f-math); fill: var(--math-ink); }
  .geo .arc { fill:none; stroke: var(--pri); stroke-width:1.8; stroke-dasharray: 1; animation: draw .7s var(--e-std) both; }
  .geo .ln { stroke: var(--acc); stroke-width:2.2; stroke-dasharray: 1; animation: draw .7s var(--e-std) both; }
  .tools3 { display:grid; grid-template-columns:repeat(3,1fr); gap:var(--s2); }
  .tools3 .tok { flex-direction:column; min-height:72px; gap:4px; font-size:var(--t-label-s); }
  .parts { display:flex; gap:6px; margin-bottom:var(--s3); }
  .parts button { flex:1; min-height:40px; border-radius:10px; border:1.5px solid var(--line-2); font-weight:600; font-size:var(--t-label-s); display:flex; align-items:center; justify-content:center; gap:4px; }
  .parts button[aria-pressed=true] { border-color:var(--pri); background:var(--pri-soft); }
  .parts button.done { color:var(--ok); }

  /* ═══ premium skin (L3.3): soft clay surfaces, tactile presses, calm maths. Scoped to question areas. ═══ */
  /* options: choice, strategy, tf, finderr fixes, multipart, step candidates, try-first */
  .q-area .opts { gap:10px; }
  .q-area .opt { min-height:58px; border-radius:18px; border:1.5px solid var(--line-2); background:var(--surface); padding: var(--s3) var(--s4); box-shadow: var(--hl), 0 2px 0 color-mix(in srgb, var(--line-2) 85%, transparent), 0 10px 18px -16px rgb(16 20 30 / .4); }
  [data-theme=dark] .q-area .opt { box-shadow: var(--hl), 0 2px 0 rgb(0 0 0 / .35); }
  .q-area .opt:hover:not([disabled]) { border-color: color-mix(in srgb, var(--pri) 45%, var(--line-2)); }
  .q-area .opt .k { width:30px; height:30px; border-radius:10px; border:0; background: var(--surface-2); color: var(--ink-2); box-shadow: inset 0 -1.5px 0 rgb(0 0 0 / .08); transition: background-color var(--d-sm), color var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .q-area .opt[aria-pressed="true"] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri), 0 2px 0 color-mix(in srgb, var(--pri) 50%, transparent), 0 12px 20px -16px color-mix(in srgb, var(--pri) 90%, transparent); }
  .q-area .opt[aria-pressed="true"] .k { background: var(--pri); color: var(--on-pri); transform: scale(1.08); }
  .q-area .opt.ok { border-color: var(--ok); background: var(--ok-cont); box-shadow: inset 0 0 0 1px var(--ok), 0 2px 0 color-mix(in srgb, var(--ok) 55%, transparent); }
  .q-area .opt.ok .k { background: var(--ok); color: var(--surface); }
  .q-area .opt.bad { border-color: var(--bad); background: var(--bad-cont); box-shadow: inset 0 0 0 1px var(--bad), 0 2px 0 color-mix(in srgb, var(--bad) 55%, transparent); }
  .q-area .opt.bad .k { background: var(--bad); color: var(--surface); }
  .q-area .opt.form { border-color: var(--hint); background: var(--hint-cont); box-shadow: inset 0 0 0 1px var(--hint), 0 2px 0 color-mix(in srgb, var(--hint) 55%, transparent); }
  .q-area .opt.form .k { background: var(--hint); color: var(--surface); }
  .q-area .opt.dim { opacity:.5; box-shadow:none; }
  .q-area .opt.ok, .q-area .opt.bad, .q-area .opt.form { animation: qt-settle var(--d-lg) var(--e-spring2); }
  @keyframes qt-settle { 0% { transform: scale(.97) } 60% { transform: scale(1.015) } 100% { transform: none } }
  .q-area .opts.g2 .opt { min-height:64px; }
  .q-area .opts.g2 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  [data-fs-large] .q-area .opts.g2 { grid-template-columns: 1fr; }
  .q-area .opt { min-width:0; }
  /* find the error: candidate fixes are whole lines, so they stack instead of squeezing into two columns */
  .q-area .lines + .reasons .opts.g2 { grid-template-columns: 1fr; }
  .q-area .lines + .reasons .opt { min-height:54px; }
  .q-area .opt .itile.sm { box-shadow: inset 0 -1.5px 0 rgb(0 0 0 / .06); }
  .reasons:not([hidden]) { animation: fade-up var(--d-lg) var(--e-dec) both; }

  /* true / false: two big tactile cards */
  .q-area .tf2 { gap:10px; }
  .q-area .tf2 .opt { min-height:68px; gap: var(--s2); font-size:1rem; }
  .qt-tfi { width:34px; height:34px; border-radius:50%; display:grid; place-items:center; flex:none; transition: background-color var(--d-sm), color var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .tf2 [data-tf="1"] .qt-tfi { background: var(--ok-cont); color: var(--ok); } .tf2 [data-tf="0"] .qt-tfi { background: var(--bad-cont); color: var(--bad); }
  .tf2 .opt[aria-pressed="true"] .qt-tfi { background: var(--pri); color: var(--on-pri); transform: scale(1.08); }
  .tf2 .opt.ok .qt-tfi { background: var(--ok); color: var(--surface); } .tf2 .opt.bad .qt-tfi { background: var(--bad); color: var(--surface); }

  /* fill blanks: a formula plate with wells, keycap tokens */
  .q-area .eq-line { background: var(--surface); border:1px solid var(--line); border-radius: 20px; padding: var(--s5) var(--s3); margin-bottom: var(--s4); row-gap:10px; box-shadow: var(--hl), var(--e1); }
  .q-area .slot { min-width:58px; min-height:52px; border-radius:14px; border:2px dashed color-mix(in srgb, var(--pri) 40%, var(--line-2)); background: var(--surface-2); box-shadow: inset 0 2px 4px rgb(0 0 0 / .07); transition: border-color var(--d-sm), background-color var(--d-sm), box-shadow var(--d-sm); }
  .q-area .slot.filled { border-style: solid; border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri), 0 3px 0 color-mix(in srgb, var(--pri) 45%, transparent); animation: qt-drop var(--d-md) var(--e-spring2); }
  .q-area .slot.ok { border-style: solid; border-color: var(--ok); background: var(--ok-cont); box-shadow: inset 0 0 0 1px var(--ok); }
  .q-area .slot.bad { border-style: solid; border-color: var(--bad); background: var(--bad-cont); box-shadow: inset 0 0 0 1px var(--bad); }
  @keyframes qt-drop { from { transform: scale(.82) translateY(-4px) } to { transform: none } }
  .q-area .toks { gap:10px; }
  .q-area .tok { min-height:50px; border-radius:14px; border:1.5px solid var(--line-2); background: var(--surface); box-shadow: var(--hl), 0 3px 0 var(--line-2); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-sm), opacity var(--d-sm), background-color var(--d-sm); }
  .q-area .tok:active:not([disabled]) { transform: translateY(3px); box-shadow: 0 0 0 var(--line-2); transition-duration:80ms; }
  .q-area .tok.used { opacity:.28; transform: scale(.92); box-shadow:none; }
  .q-area .tok.sel { border-color: var(--pri); background: var(--pri-soft); box-shadow: 0 3px 0 color-mix(in srgb, var(--pri) 55%, transparent); transform: translateY(-2px); }
  .q-area .tok.ok { border-color: var(--ok); background: var(--ok-cont); box-shadow: 0 3px 0 color-mix(in srgb, var(--ok) 50%, transparent); }
  .q-area .tok.bad { border-color: var(--bad); background: var(--bad-cont); box-shadow: 0 3px 0 color-mix(in srgb, var(--bad) 50%, transparent); }

  /* order steps */
  .q-area .ord { gap:10px; }
  .q-area .ord-row { min-height:62px; border-radius:18px; box-shadow: var(--hl), 0 2px 0 color-mix(in srgb, var(--line-2) 85%, transparent); }
  .q-area .ord-row .n { width:30px; height:30px; border-radius:10px; background: var(--pri-soft); color: var(--pri); box-shadow: inset 0 -1.5px 0 color-mix(in srgb, var(--pri) 25%, transparent); }
  .q-area .ord-row .ar { gap:3px; }
  .q-area .ord-row .ar button { background: var(--surface-2); border-radius:9px; transition: transform var(--d-sm) var(--e-spring2), background-color var(--d-sm); }
  .q-area .ord-row .ar button:active { background: var(--surface-3); transform: scale(.92); }
  .q-area .ord-row.ok { box-shadow: inset 0 0 0 1px var(--ok); } .q-area .ord-row.bad { box-shadow: inset 0 0 0 1px var(--bad); }
  .q-area .ord-row.ok .n { background: var(--ok); color: var(--surface); } .q-area .ord-row.bad .n { background: var(--bad); color: var(--surface); }

  /* match pairs: coloured pair dots */
  .q-area .match { gap:10px 14px; }
  .q-area .match .opt { min-height:62px; }
  .match .opt[class*="pair"]::after { content:''; position:absolute; top:7px; inset-inline-end:7px; width:9px; height:9px; border-radius:50%; box-shadow: 0 0 0 2px var(--surface); }
  .match .opt.pair0::after { background: var(--pri); } .match .opt.pair1::after { background: var(--acc); } .match .opt.pair2::after { background: var(--hint); } .match .opt.pair3::after { background: var(--gem); }
  .q-area .match .opt.pair0 { box-shadow: inset 0 0 0 1px var(--pri); } .q-area .match .opt.pair1 { box-shadow: inset 0 0 0 1px var(--acc); } .q-area .match .opt.pair2 { box-shadow: inset 0 0 0 1px var(--hint); } .q-area .match .opt.pair3 { box-shadow: inset 0 0 0 1px var(--gem); }

  /* find the error: a ruled solution sheet */
  .q-area .lines { gap:0; border-radius:18px; overflow:hidden; border:1px solid var(--line); background: var(--surface); box-shadow: var(--hl), var(--e1); }
  .q-area .lines .opt { border-radius:0; border:0; border-bottom:1px solid var(--line); box-shadow:none; min-height:58px; background: transparent; }
  .q-area .lines .opt:last-child { border-bottom:0; }
  .q-area .lines .opt .num { width:26px; height:26px; border-radius:8px; background: var(--surface-2); display:grid; place-items:center; flex:none; }
  .q-area .lines .opt[aria-pressed="true"] { background: var(--pri-soft); box-shadow: inset 0 0 0 2px var(--pri); }
  .q-area .lines .opt.ok { background: var(--ok-cont); box-shadow: inset 0 0 0 2px var(--ok); }
  .q-area .lines .opt.bad { background: var(--bad-cont); box-shadow: inset 0 0 0 2px var(--bad); }

  /* categorize: a tray of chips, two bins */
  .qt-pool { background: var(--surface-2); border-radius:18px; padding: var(--s3); min-height:76px; align-content:center; box-shadow: inset 0 2px 5px rgb(0 0 0 / .06); }
  .q-area .bucket2 { gap:10px; }
  .q-area .bucket { border-radius:18px; background: var(--surface); padding: 0 var(--s2) var(--s3); overflow:hidden; box-shadow: var(--hl), var(--e1); transition: border-color var(--d-sm), background-color var(--d-sm), box-shadow var(--d-md), transform var(--d-md) var(--e-spring2); }
  .q-area .bucket b { align-self:stretch; margin: 0 calc(-1 * var(--s2)); padding: 9px 8px; background: var(--surface-2); border-bottom:1px solid var(--line); }
  .q-area .bucket.armed { border-style: solid; border-color: var(--pri); background: var(--pri-soft); box-shadow: 0 0 0 4px color-mix(in srgb, var(--pri) 14%, transparent); transform: translateY(-2px); }
  .q-area .bucket.armed b { background: color-mix(in srgb, var(--pri) 14%, var(--surface)); }
  .q-area .bucket .tok { min-height:40px; box-shadow: 0 2px 0 var(--line-2); }

  /* graphs, number line, plot, construct: plotted on a soft card */
  .q-area .graph-wrap { border-radius:20px; padding:10px; box-shadow: var(--hl), var(--e1); }
  .q-area .stepper .ibtn.filled, .q-area .sl .ibtn.filled { background: var(--surface); border:1px solid var(--line-2); box-shadow: var(--hl), 0 2px 0 var(--line-2); transition: transform var(--d-sm) var(--e-spring2), box-shadow var(--d-sm); }
  .q-area .stepper .ibtn.filled:active, .q-area .sl .ibtn.filled:active { transform: translateY(2px); box-shadow: 0 0 0 var(--line-2); }
  .q-area .stepper-row .v, .q-area .stepper .v { font-variant-numeric: tabular-nums; }
  .q-area .stepper-row { gap: var(--s5); }
  .q-area .stepper-row .kpi b { min-height:36px; display:inline-flex; align-items:center; }
  .q-area [data-eq] { margin-top: var(--s2); }

  /* fraction model: clay segments */
  .q-area .fbar { height:68px; border-radius:16px; border:2px solid color-mix(in srgb, var(--ink-2) 70%, transparent); background: var(--surface); box-shadow: var(--hl), 0 3px 0 var(--line-2); }
  .q-area .fbar button { border-inline-end:1.5px solid color-mix(in srgb, var(--ink-3) 60%, transparent); transition: background-color var(--d-sm), box-shadow var(--d-sm); }
  .q-area .fbar button:hover:not(.on) { background: var(--pri-soft); }
  .q-area .fbar button.on { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 68%, #fff), var(--pri)); box-shadow: inset 0 -3px 0 rgb(0 0 0 / .14); }
  .q-area .fbar.ok button.on { background: linear-gradient(180deg, color-mix(in srgb, var(--ok) 68%, #fff), var(--ok)); }
  .q-area .fbar.bad { animation: shake .32s var(--e-std); }
  .q-area [data-show] > .m { font-size: 1.6rem; }

  /* balance: brass scale on a shadow */
  .bal .post { fill: url(#av-brass); }
  .bal .qt-sh { fill: url(#a-shadow); }
  [data-theme=light] .bal .pan { fill: url(#av-paper); }
  .q-area .ops { gap:10px; }
  .q-area .moves .m { background: var(--surface-2); border-radius:10px; padding: 4px 10px; animation: fade-up var(--d-md) var(--e-dec) both; }

  /* step builder: notebook lines */
  .q-area .build { gap:8px; }
  .q-area .build .bl { min-height:52px; border-radius:14px; box-shadow: var(--hl), var(--e1); }
  .q-area .build .bl:first-child { background: var(--surface-2); box-shadow:none; }
  .q-area .build .bl .n { width:24px; height:24px; border-radius:8px; background: var(--pri-soft); color: var(--pri); display:grid; place-items:center; flex:none; }

  /* construct tools */
  .q-area .tools3 .tok { min-height:80px; border-radius:16px; }
  .q-area .tools3 .tok .ico { color: var(--pri); }

  /* sign table */
  .q-area .q-fig .tt { border-radius:16px; box-shadow: var(--hl), var(--e1); }
  .q-area .tt-in { border-radius:12px; box-shadow: 0 2px 0 color-mix(in srgb, var(--pri) 35%, transparent); transition: transform var(--d-sm) var(--e-spring2); }
  .q-area .tt-in:active:not([disabled]) { transform: translateY(2px); box-shadow:none; }
  .q-area .tt-in.set-pos { animation: qt-flip-a var(--d-md) var(--e-spring2); box-shadow: 0 2px 0 color-mix(in srgb, var(--ok) 40%, transparent); }
  .q-area .tt-in.set-neg { animation: qt-flip-b var(--d-md) var(--e-spring2); box-shadow: 0 2px 0 color-mix(in srgb, var(--bad) 40%, transparent); }
  @keyframes qt-flip-a { from { transform: rotateX(70deg) } to { transform: none } }
  @keyframes qt-flip-b { from { transform: rotateX(70deg) } to { transform: none } }

  /* math input field */
  .q-area .mfield { border-radius:18px; min-height:68px; box-shadow: 0 0 0 5px var(--pri-soft), inset 0 2px 4px rgb(0 0 0 / .05); }
  .q-area .mfield.ok { border-color: var(--ok); box-shadow: 0 0 0 5px var(--ok-cont); }
  .q-area .mfield.bad { border-color: var(--bad); box-shadow: 0 0 0 5px var(--bad-cont); }
  .q-area .answer-box { box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--ok) 35%, transparent); animation: fade-up var(--d-lg) var(--e-dec) both; }

  /* multipart: segmented part tabs */
  .q-area .parts { background: var(--surface-2); padding:4px; border-radius:16px; gap:4px; }
  .q-area .parts button { border-color: transparent; border-radius:12px; min-height:42px; color: var(--ink-2); transition: background-color var(--d-sm), box-shadow var(--d-sm); }
  .q-area .parts button[aria-pressed=true] { background: var(--surface); color: var(--ink); box-shadow: var(--hl), var(--e1); }
  .q-area .parts button.done::before { content:''; width:7px; height:7px; border-radius:50%; background: var(--ok); }

  /* right / wrong never by colour alone: options without a letter key get a small check or cross badge */
  .q-area .opt.ok:not(:has(.k, .qt-tfi))::after, .q-area .opt.bad:not(:has(.k, .qt-tfi))::after { content:''; position:absolute; top:50%; inset-inline-end:10px; width:20px; height:20px; margin-top:-10px; background: var(--ok); -webkit-mask: var(--qt-mk) center / contain no-repeat; mask: var(--qt-mk) center / contain no-repeat; animation: qt-mark var(--d-md) var(--e-spring2) both; pointer-events:none; }
  .q-area .opt.ok { --qt-mk: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 20 20'%3E%3Cmask id='m'%3E%3Ccircle cx='10' cy='10' r='10' fill='%23fff'/%3E%3Cpath d='M5.8 10.4l2.8 2.8 5.6-5.8' fill='none' stroke='%23000' stroke-width='2.3' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/mask%3E%3Ccircle cx='10' cy='10' r='10' mask='url(%23m)'/%3E%3C/svg%3E"); }
  .q-area .opt.bad { --qt-mk: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 20 20'%3E%3Cmask id='m'%3E%3Ccircle cx='10' cy='10' r='10' fill='%23fff'/%3E%3Cpath d='M6.8 6.8l6.4 6.4M13.2 6.8l-6.4 6.4' fill='none' stroke='%23000' stroke-width='2.3' stroke-linecap='round'/%3E%3C/mask%3E%3Ccircle cx='10' cy='10' r='10' mask='url(%23m)'/%3E%3C/svg%3E"); }
  .q-area .opt.bad:not(:has(.k, .qt-tfi))::after { background: var(--bad); }
  .q-area .lines .opt.ok::after, .q-area .lines .opt.bad::after { inset-inline-end: 12px; }
  .q-area .match .opt.ok::after, .q-area .match .opt.bad::after, .q-area .opts.g2 .opt.ok::after, .q-area .opts.g2 .opt.bad::after, .q-area .opts.g3 .opt.ok::after, .q-area .opts.g3 .opt.bad::after { top: 8px; margin-top:0; width:16px; height:16px; inset-inline-end: 8px; }
  @keyframes qt-mark { from { transform: scale(.3); opacity:0 } to { transform:none; opacity:1 } }
  .q-area .tok.ok, .q-area .tok.bad { position:relative; }

  /* BAC: calmer and a touch denser; G9 keeps the bouncier, roomier defaults */
  html[data-stage=bac] .q-area .opts { gap:8px; }
  html[data-stage=bac] .q-area .opt { min-height:52px; border-radius:14px; padding: var(--s2) var(--s4); }
  html[data-stage=bac] .q-area .opts.g2 .opt { min-height:58px; }
  html[data-stage=bac] .q-area .opt .k { width:26px; height:26px; border-radius:8px; }
  html[data-stage=bac] .q-area .opt.ok, html[data-stage=bac] .q-area .opt.bad, html[data-stage=bac] .q-area .opt.form { animation-duration: var(--d-md); animation-timing-function: var(--e-std); }
  html[data-stage=bac] .q-area .tf2 .opt { min-height:58px; }
  html[data-stage=bac] .q-area .ord-row { min-height:54px; border-radius:14px; }
  html[data-stage=bac] .q-area .lines, html[data-stage=bac] .q-area .match .opt, html[data-stage=bac] .q-area .bucket, html[data-stage=bac] .qt-pool { border-radius:14px; }
  html[data-stage=bac] .q-area .build .bl { min-height:46px; border-radius:12px; }

  [data-motion=reduced] .q-area .opt, [data-motion=reduced] .q-area .slot.filled, [data-motion=reduced] .q-area .tt-in, [data-motion=reduced] .q-area .opt::after { animation:none !important; }
  @media (prefers-reduced-motion: reduce) { .q-area .opt, .q-area .opt::after, .q-area .slot.filled, .q-area .tt-in, .q-area .moves .m, .reasons, .q-area .build .bl { animation:none !important; } }
  `);

  const QT = (EM.QT = {});

  /* 1 · choice (single) — distractors are misconceptions; a right value in the wrong form is "form", not wrong */
  QT.choice = {
    render: (q) => `<div class="opts${q.grid ? ' g2' : ''}" role="radiogroup">${q.opts.map((o, i) => `<button class="opt${o.m != null && q.grid ? ' center' : ''}" data-i="${i}" role="radio" aria-pressed="false"><span class="k">${L[i]}</span><span class="grow">${tx(o)}</span></button>`).join('')}</div>`,
    mount(el, q, api) { el.querySelectorAll('.opt').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('.opt').forEach((x) => { x.setAttribute('aria-pressed', x === b); x.classList.remove('bad', 'dim'); }); api.ready(true); })); },
    value: (el) => { const b = el.querySelector('.opt[aria-pressed="true"]'); return b ? +b.dataset.i : null; },
    check: (q, v) => { const o = q.opts[v]; return { v: o.ok ? 'ok' : o.form ? 'form' : 'bad', why: o.why }; },
    show(el, q, v, res, final) {
      const bs = el.querySelectorAll('.opt'); const b = bs[v];
      b.classList.add(res.v === 'ok' ? 'ok' : res.v === 'form' ? 'form' : 'bad');
      if (res.v === 'ok' || final) bs.forEach((x, i) => { if (q.opts[i].ok) x.classList.add('ok'); else if (i !== v) x.classList.add('dim'); x.disabled = true; });
      if (res.v !== 'form') el.querySelector('.opts').classList.add(res.v === 'ok' ? 'answer-correct' : 'answer-wrong');
    },
  };
  /* 16 · choose strategy: a choice whose options are methods */
  QT.strategy = Object.assign({}, QT.choice, {
    render: (q) => `<div class="opts">${q.opts.map((o, i) => `<button class="opt" data-i="${i}" aria-pressed="false"><span class="itile sm ${['', 'acc', 'hint', 'mute'][i]}">${ic(o.icon || 'steps', 's20')}</span><span class="grow"><b style="display:block;font-weight:600">${T(o.t)}</b>${o.d ? `<small class="c2 t-label-s">${T(o.d)}</small>` : ''}</span></button>`).join('')}</div>`,
  });

  /* 2 · true / false + reason */
  QT.tf = {
    render: (q) => `<div class="tf2"><button class="opt" data-tf="1" aria-pressed="false"><span class="qt-tfi">${ic('check', 's20')}</span>${t('صح', 'True')}</button><button class="opt" data-tf="0" aria-pressed="false"><span class="qt-tfi">${ic('close', 's20')}</span>${t('خطأ', 'False')}</button></div>
      <div class="reasons" hidden><span class="overline">${t('لماذا؟ اختر السبب', 'Why? Pick the reason')}</span><div class="opts">${q.reasons.map((r, i) => `<button class="opt" data-r="${i}" aria-pressed="false"><span class="k">${L[i]}</span><span class="grow">${tx(r)}</span></button>`).join('')}</div></div>`,
    mount(el, q, api) {
      const upd = () => api.ready(!!el.querySelector('[data-tf][aria-pressed="true"]') && !!el.querySelector('[data-r][aria-pressed="true"]'));
      el.querySelectorAll('[data-tf]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-tf]').forEach((x) => x.setAttribute('aria-pressed', x === b)); el.querySelector('.reasons').hidden = false; upd(); }));
      el.querySelectorAll('[data-r]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-r]').forEach((x) => { x.setAttribute('aria-pressed', x === b); x.classList.remove('bad'); }); upd(); }));
    },
    value: (el) => { const a = el.querySelector('[data-tf][aria-pressed="true"]'), r = el.querySelector('[data-r][aria-pressed="true"]'); return a && r ? [+a.dataset.tf, +r.dataset.r] : null; },
    check: (q, v) => (v[0] === (q.answer ? 1 : 0) && q.reasons[v[1]].ok ? { v: 'ok' } : { v: 'bad', why: v[0] !== (q.answer ? 1 : 0) ? q.whyTf : q.reasons[v[1]].why || q.whyReason }),
    show(el, q, v, res, final) {
      const a = el.querySelector(`[data-tf="${v[0]}"]`), r = el.querySelector(`[data-r="${v[1]}"]`);
      const tfOk = v[0] === (q.answer ? 1 : 0);
      a.classList.add(tfOk ? 'ok' : 'bad'); r.classList.add(res.v === 'ok' ? 'ok' : q.reasons[v[1]].ok ? 'ok' : 'bad');
      if (final) { el.querySelector(`[data-tf="${q.answer ? 1 : 0}"]`).classList.add('ok'); el.querySelectorAll('[data-r]').forEach((b, i) => q.reasons[i].ok && b.classList.add('ok')); }
    },
  };

  /* 3 · math input (the one keypad) */
  QT.input = {
    keypad: true,
    render: (q) => `<div class="mfield" data-mf role="textbox" aria-label="${t('حقل الإجابة', 'Answer field')}"></div>${q.unit ? `<p class="t-micro c3 mt2" style="text-align:center">${T(q.unit)}</p>` : ''}`,
    mount(el, q, api) {
      api.mf = EM.mfield(el.querySelector('[data-mf]'), api.kp, { tabs: q.tabs || ['123'], onChange: (f) => api.ready(!f.empty()), onEnter: () => api.check(), ph: q.ph && T(q.ph) });
      if (q.prefill) api.mf.set(q.prefill);
    },
    value: (el, api) => (api.mf.empty() ? null : api.mf.lin()),
    check(q, v) {
      const val = EM.evalLin(v, 1.37);
      if (!isFinite(val)) return { v: 'invalid', why: { ar: 'اكتب عددًا أو كسرًا أو تعبيرًا كاملًا. هذه المحاولة لا تُحتسب.', en: 'Type a number, fraction or complete expression. This try does not count.' } };
      const ok = q.accept.some((a) => EM.equiv(v, a));
      if (ok && q.form === 'reduced') { const m = v.match(/^\((\d+)\)\/\((\d+)\)$/); if (m && gcd(+m[1], +m[2]) !== 1) return { v: 'form', why: q.whyForm }; }
      if (ok) return { v: 'ok' };
      const mis = (q.mis || []).find((m) => EM.equiv(v, m.v));
      return { v: 'bad', why: mis ? mis.why : q.whyBad };
    },
    show(el, q, v, res, final, api) { api.mf.mark(res.v === 'ok'); if (final && res.v !== 'ok') el.insertAdjacentHTML('beforeend', `<div class="answer-box mt3">${ic('check')}<span>${t('الإجابة', 'Answer')}: ${M(q.show)}</span></div>`); },
  };

  /* 4 · fill blanks: tap a token, tap a slot (tap a filled slot to clear it) */
  QT.blanks = {
    render: (q) => `<div class="eq-line">${q.parts.map((p, i) => (p === '_' ? `<button class="slot" data-slot="${i}" aria-label="${t('فراغ', 'blank')}"></button>` : M(p))).join('')}</div><div class="toks">${q.tokens.map((k, i) => `<button class="tok" data-tok="${i}">${M(k)}</button>`).join('')}</div>`,
    mount(el, q, api) {
      let sel = null; const slots = [...el.querySelectorAll('.slot')];
      const upd = () => api.ready(slots.every((s) => s.dataset.v != null));
      el.querySelectorAll('.tok').forEach((tk) => (tk.onclick = () => { if (api.locked()) return; const empty = slots.find((s) => s.dataset.v == null); if (!empty) return; empty.dataset.v = tk.dataset.tok; empty.innerHTML = M(q.tokens[+tk.dataset.tok]); empty.classList.add('filled'); tk.classList.add('used'); upd(); }));
      slots.forEach((s) => (s.onclick = () => { if (api.locked() || s.dataset.v == null) return; el.querySelector(`[data-tok="${s.dataset.v}"]`).classList.remove('used'); delete s.dataset.v; s.innerHTML = ''; s.classList.remove('filled', 'bad'); upd(); }));
    },
    value: (el) => [...el.querySelectorAll('.slot')].map((s) => (s.dataset.v == null ? null : +s.dataset.v)),
    check: (q, v) => (sameArr(v, q.answer) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final) { el.querySelectorAll('.slot').forEach((s, i) => { const ok = v[i] === q.answer[i]; s.classList.add(ok ? 'ok' : 'bad'); if (final && !ok) { s.innerHTML = M(q.tokens[q.answer[i]]); s.classList.replace('bad', 'ok'); } }); },
  };

  /* 5 · order steps: up/down buttons (the accessible alternative is the main input) */
  QT.order = {
    render: (q) => `<div class="ord">${q.shuffle.map((k, i) => `<div class="ord-row" data-k="${k}"><span class="n">${i + 1}</span><span class="c">${tx(q.items[k])}</span><span class="ar"><button data-mv="-1" aria-label="${t('أعلى', 'Up')}">${ic('chevU', 's18')}</button><button data-mv="1" aria-label="${t('أسفل', 'Down')}">${ic('chevD', 's18')}</button></span></div>`).join('')}</div>`,
    mount(el, q, api) {
      api.ready(true);
      el.querySelector('.ord').addEventListener('click', (e) => {
        const b = e.target.closest('[data-mv]'); if (!b || api.locked()) return;
        const row = b.closest('.ord-row'), dir = +b.dataset.mv, box = row.parentNode;
        const sib = dir < 0 ? row.previousElementSibling : row.nextElementSibling; if (!sib) return;
        dir < 0 ? box.insertBefore(row, sib) : box.insertBefore(sib, row);
        box.querySelectorAll('.n').forEach((nn, i) => (nn.textContent = i + 1));
      });
    },
    value: (el) => [...el.querySelectorAll('.ord-row')].map((r) => +r.dataset.k),
    check: (q, v) => (sameArr(v, q.items.map((_, i) => i)) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final) {
      const box = el.querySelector('.ord');
      if (final && res.v !== 'ok') q.items.forEach((_, i) => box.appendChild(box.querySelector(`[data-k="${i}"]`)));
      box.querySelectorAll('.ord-row').forEach((r, i) => { r.classList.add(+r.dataset.k === i ? 'ok' : 'bad'); r.querySelector('.n').textContent = i + 1; });
    },
  };

  /* 6 · match pairs: tap one on each side */
  QT.match = {
    render: (q) => `<div class="match"><div class="col">${q.left.map((x, i) => `<button class="opt" data-l="${i}">${tx(x)}</button>`).join('')}</div><div class="col">${q.rightOrder.map((k) => `<button class="opt" data-r="${k}">${tx(q.right[k])}</button>`).join('')}</div></div>`,
    mount(el, q, api) {
      const pairs = {}; let selL = null; api.pairs = pairs;
      const paint = () => { el.querySelectorAll('.opt').forEach((b) => b.className = 'opt'); Object.entries(pairs).forEach(([l, r], k) => { el.querySelector(`[data-l="${l}"]`).classList.add('pair' + (k % 4)); el.querySelector(`[data-r="${r}"]`).classList.add('pair' + (k % 4)); }); if (selL != null) el.querySelector(`[data-l="${selL}"]`).setAttribute('aria-pressed', 'true'); api.ready(Object.keys(pairs).length === q.left.length); };
      el.querySelectorAll('[data-l]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-l]').forEach((x) => x.setAttribute('aria-pressed', 'false')); selL = +b.dataset.l; delete pairs[selL]; paint(); }));
      el.querySelectorAll('[data-r]').forEach((b) => (b.onclick = () => { if (api.locked() || selL == null) return; const r = +b.dataset.r; for (const k in pairs) if (pairs[k] === r) delete pairs[k]; pairs[selL] = r; selL = null; el.querySelectorAll('[data-l]').forEach((x) => x.setAttribute('aria-pressed', 'false')); paint(); }));
    },
    value: (el, api) => Object.assign({}, api.pairs),
    check: (q, v) => (q.left.every((_, i) => v[i] === i) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final) { q.left.forEach((_, i) => { const ok = v[i] === i; el.querySelector(`[data-l="${i}"]`).className = 'opt ' + (ok || final ? 'ok' : 'bad'); }); el.querySelectorAll('[data-r]').forEach((b) => { const r = +b.dataset.r; const ok = v[r] === r; b.className = 'opt ' + (ok || final ? 'ok' : 'bad'); }); },
  };

  /* 14 · find the error: tap the wrong line, then pick its fix */
  QT.finderr = {
    render: (q) => `<div class="lines">${q.lines.map((l, i) => `<button class="opt" data-ln="${i}" aria-pressed="false"><span class="num c3" style="font-size:12px">${i + 1}</span><span class="grow" style="display:flex;justify-content:center">${M(l)}</span></button>`).join('')}</div>
      <div class="reasons" hidden><span class="overline">${t('ما الصواب في هذا السطر؟', 'What should this line be?')}</span><div class="opts g2">${q.fixes.map((f, i) => `<button class="opt center" data-fx="${i}" aria-pressed="false">${M(f.m)}</button>`).join('')}</div></div>`,
    mount(el, q, api) {
      const upd = () => api.ready(!!el.querySelector('[data-ln][aria-pressed="true"]') && !!el.querySelector('[data-fx][aria-pressed="true"]'));
      el.querySelectorAll('[data-ln]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-ln]').forEach((x) => { x.setAttribute('aria-pressed', x === b); x.classList.remove('bad'); }); el.querySelector('.reasons').hidden = false; upd(); }));
      el.querySelectorAll('[data-fx]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-fx]').forEach((x) => { x.setAttribute('aria-pressed', x === b); x.classList.remove('bad'); }); upd(); }));
    },
    value: (el) => { const a = el.querySelector('[data-ln][aria-pressed="true"]'), b = el.querySelector('[data-fx][aria-pressed="true"]'); return a && b ? [+a.dataset.ln, +b.dataset.fx] : null; },
    check: (q, v) => (v[0] === q.wrong && q.fixes[v[1]].ok ? { v: 'ok' } : { v: 'bad', why: v[0] !== q.wrong ? q.whyLine : q.whyFix }),
    show(el, q, v, res, final) { el.querySelector(`[data-ln="${v[0]}"]`).classList.add(v[0] === q.wrong ? 'ok' : 'bad'); el.querySelector(`[data-fx="${v[1]}"]`).classList.add(q.fixes[v[1]].ok ? 'ok' : 'bad'); if (final) { el.querySelector(`[data-ln="${q.wrong}"]`).classList.add('ok'); el.querySelectorAll('[data-fx]').forEach((b, i) => q.fixes[i].ok && b.classList.add('ok')); } },
  };

  /* 7 · categorize: tap a chip, then a bucket */
  QT.categorize = {
    render: (q) => `<div class="toks qt-pool">${q.items.map((it, i) => `<button class="tok" data-it="${i}">${tx(it)}</button>`).join('')}</div><div class="bucket2">${q.buckets.map((b, k) => `<button class="bucket" data-b="${k}"><b>${T(b)}</b><span class="toks"></span></button>`).join('')}</div>`,
    mount(el, q, api) {
      let sel = null; api.put = {};
      const upd = () => { el.querySelectorAll('.bucket').forEach((bk) => bk.classList.toggle('armed', sel != null)); api.ready(Object.keys(api.put).length === q.items.length); };
      el.querySelectorAll('[data-it]').forEach((b) => (b.onclick = () => { if (api.locked()) return; el.querySelectorAll('[data-it]').forEach((x) => x.classList.remove('sel')); if (b.closest('.bucket')) { delete api.put[b.dataset.it]; el.querySelector('.toks').appendChild(b); sel = null; } else { sel = +b.dataset.it; b.classList.add('sel'); } upd(); }));
      el.querySelectorAll('.bucket').forEach((bk) => bk.addEventListener('click', (e) => { if (api.locked() || sel == null || e.target.closest('[data-it]')) return; const chip = el.querySelector(`[data-it="${sel}"]`); chip.classList.remove('sel'); bk.querySelector('.toks').appendChild(chip); api.put[sel] = +bk.dataset.b; sel = null; upd(); }));
    },
    value: (el, api) => Object.assign({}, api.put),
    check: (q, v) => (q.items.every((it, i) => v[i] === it.b) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final) { q.items.forEach((it, i) => { const c = el.querySelector(`[data-it="${i}"]`); const ok = v[i] === it.b; c.classList.add(ok ? 'ok' : 'bad'); if (final && !ok) { el.querySelectorAll('.bucket')[it.b].querySelector('.toks').appendChild(c); c.classList.replace('bad', 'ok'); } }); },
  };

  /* 8 · number line: drag the point, or step it with ± (tap alternative) */
  QT.numline = {
    render: (q) => `<div class="graph-wrap" data-nl></div><div class="stepper-row"><div class="stepper">${ui.ibtn('minus', { cls: 'filled', label: '−', data: { st: '-1' } })}</div><div class="kpi" style="align-items:center"><b data-val class="m" style="font-size:1.6rem"></b><small>${t('موقع النقطة', 'Point position')}</small></div><div class="stepper">${ui.ibtn('plus', { cls: 'filled', label: '+', data: { st: '1' } })}</div></div>`,
    mount(el, q, api) {
      api.x = q.start; const step = q.step;
      const fmt = (x) => { const d = Math.round(1 / step); const nn = Math.round(x * d); const g = gcd(nn, d); return d / g === 1 ? String(nn / g).replace('-', '−') : `${nn < 0 ? '-' : ''}\\frac{${Math.abs(nn / g)}}{${d / g}}`; };
      const draw = () => { el.querySelector('[data-nl]').innerHTML = EMM.numberLine({ min: q.min, max: q.max, step: q.tick || 1, points: [{ x: api.x, cls: 'drag' + (api.mark ? ' ' + api.mark : '') }], alt: 'number line' }); el.querySelector('[data-val]').innerHTML = M(fmt(api.x)); };
      draw();
      el.querySelectorAll('[data-st]').forEach((b) => (b.onclick = () => { if (api.locked()) return; api.x = Math.max(q.min, Math.min(q.max, +(api.x + (+b.dataset.st) * step).toFixed(6))); api.ready(true); draw(); }));
      const box = el.querySelector('[data-nl]'); let drag = false;
      const mv = (e) => { if (!drag || api.locked()) return; const svg = box.querySelector('svg'); const r = svg.getBoundingClientRect(); const px = ((e.clientX - r.left) / r.width) * 320; const m = EMM.numberLine.map({ min: q.min, max: q.max }); let x = Math.round(m.ix(px) / step) * step; api.x = Math.max(q.min, Math.min(q.max, +x.toFixed(6))); api.ready(true); draw(); };
      box.addEventListener('pointerdown', (e) => { drag = true; box.setPointerCapture(e.pointerId); mv(e); });
      box.addEventListener('pointermove', mv); box.addEventListener('pointerup', () => (drag = false));
      api.redraw = draw;
    },
    value: (el, api) => api.x,
    check: (q, v) => (Math.abs(v - q.answer) < 1e-6 ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final, api) { api.mark = res.v === 'ok' ? 'ok' : 'bad'; if (final && res.v !== 'ok') { api.x = q.answer; api.mark = 'ok'; } api.redraw(); },
  };

  /* 9 · plot points: tap the grid; steppers set (x, y) */
  QT.plot = {
    render: (q) => `<div class="graph-wrap pts-grid" data-g></div><div class="stepper-row">${['x', 'y'].map((a) => `<div class="stepper"><label>${a}</label><div class="row gap1">${ui.ibtn('minus', { cls: 'filled', data: { ax: a, d: '-1' }, label: a + ' −' })}<span class="v num" data-v="${a}">0</span>${ui.ibtn('plus', { cls: 'filled', data: { ax: a, d: '1' }, label: a + ' +' })}</div></div>`).join('')}</div>`,
    mount(el, q, api) {
      api.p = null; const o = { xmin: -5, xmax: 5, ymin: -4, ymax: 4, w: 320, h: 260 };
      const draw = () => { const pts = (q.given || []).map((g) => ({ x: g[0], y: g[1], cls: 'solid', label: g[2] })); if (api.p) pts.push({ x: api.p[0], y: api.p[1], cls: 'drag', label: `(${api.p[0]}, ${api.p[1]})` }); if (api.reveal) pts.push({ x: q.answer[0], y: q.answer[1], cls: 'acc', label: q.label || '' }); el.querySelector('[data-g]').innerHTML = EMM.plot(Object.assign({ points: pts, fns: q.fns || [], alt: 'grid' }, o)); el.querySelector('[data-v="x"]').textContent = api.p ? api.p[0] : '–'; el.querySelector('[data-v="y"]').textContent = api.p ? api.p[1] : '–'; };
      draw(); api.redraw = draw;
      el.querySelector('[data-g]').addEventListener('click', (e) => { if (api.locked()) return; const svg = el.querySelector('svg'); const r = svg.getBoundingClientRect(); const m = EMM.plot.map(o); const x = Math.round(m.ix(((e.clientX - r.left) / r.width) * 320)); const pad = 22, H = 260; const y = Math.round(o.ymin + ((H - pad - ((e.clientY - r.top) / r.height) * H) / (H - 2 * pad)) * (o.ymax - o.ymin)); api.p = [Math.max(-5, Math.min(5, x)), Math.max(-4, Math.min(4, y))]; api.ready(true); draw(); });
      el.querySelectorAll('[data-ax]').forEach((b) => (b.onclick = () => { if (api.locked()) return; api.p = api.p || [0, 0]; const i = b.dataset.ax === 'x' ? 0 : 1; api.p[i] = Math.max(i ? -4 : -5, Math.min(i ? 4 : 5, api.p[i] + +b.dataset.d)); api.ready(true); draw(); }));
    },
    value: (el, api) => api.p && api.p.slice(),
    check: (q, v) => (v[0] === q.answer[0] && v[1] === q.answer[1] ? { v: 'ok' } : { v: 'bad', why: v[0] === q.answer[1] && v[1] === q.answer[0] ? { ar: 'بدّلتَ الإحداثيين: الفاصلة x أولًا ثم الترتيب y.', en: 'You swapped the coordinates: x comes first, then y.' } : q.whyBad }),
    show(el, q, v, res, final, api) { if (final || res.v === 'ok') api.reveal = res.v !== 'ok'; api.redraw(); },
  };

  /* 10 · graph manipulate: sliders (dir=ltr) with ± steppers */
  QT.graph = {
    render: (q) => `<div class="graph-wrap" data-g></div><div class="col gap2 mt3">${q.params.map((p) => `<div class="sl">${ui.ibtn('minus', { cls: 'filled', data: { pm: p.k, d: '-1' }, label: p.k + ' −' })}<label>${p.k}</label><input class="range" type="range" min="${p.min}" max="${p.max}" step="${p.step}" value="${p.v}" data-pr="${p.k}" aria-label="${p.k}"><span class="v" data-pv="${p.k}"></span>${ui.ibtn('plus', { cls: 'filled', data: { pm: p.k, d: '1' }, label: p.k + ' +' })}</div>`).join('')}</div><div class="mb s mt2" data-eq></div>`,
    mount(el, q, api) {
      api.v = {}; q.params.forEach((p) => (api.v[p.k] = p.v));
      const draw = () => {
        const f = (x) => q.f(x, api.v);
        el.querySelector('[data-g]').innerHTML = EMM.plot({ xmin: -4, xmax: 4, ymin: -4, ymax: 4, w: 320, h: 230, fns: [{ f }], points: q.targets.map((p) => ({ x: p[0], y: p[1], r: 7, cls: Math.abs(f(p[0]) - p[1]) < 1e-6 ? 'solid' : '' })), alt: 'graph' });
        q.params.forEach((p) => { const inp = el.querySelector(`[data-pr="${p.k}"]`); inp.value = api.v[p.k]; inp.style.setProperty('--v', ((api.v[p.k] - p.min) / (p.max - p.min)) * 100 + '%'); el.querySelector(`[data-pv="${p.k}"]`).textContent = String(api.v[p.k]).replace('-', '−'); });
        el.querySelector('[data-eq]').innerHTML = M(q.eq(api.v));
      };
      draw(); api.ready(true); api.redraw = draw;
      el.querySelectorAll('[data-pr]').forEach((inp) => inp.addEventListener('input', () => { if (api.locked()) return; api.v[inp.dataset.pr] = +inp.value; draw(); }));
      el.querySelectorAll('[data-pm]').forEach((b) => (b.onclick = () => { if (api.locked()) return; const p = q.params.find((x) => x.k === b.dataset.pm); api.v[p.k] = Math.max(p.min, Math.min(p.max, +(api.v[p.k] + +b.dataset.d * p.step).toFixed(2))); draw(); }));
    },
    value: (el, api) => Object.assign({}, api.v),
    check: (q, v) => (q.targets.every((p) => Math.abs(q.f(p[0], v) - p[1]) < 1e-6) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final, api) { if (final && res.v !== 'ok') { Object.assign(api.v, q.answer); api.redraw(); } },
  };

  /* 11 · fraction model: shade parts; ± changes how many parts */
  QT.fraction = {
    render: (q) => `<div class="row center gap4" style="margin-bottom:var(--s3)"><div class="stepper">${ui.ibtn('minus', { cls: 'filled', data: { pd: '-1' }, label: t('أجزاء أقل', 'Fewer parts') })}<span class="v num" data-n></span>${ui.ibtn('plus', { cls: 'filled', data: { pd: '1' }, label: t('أجزاء أكثر', 'More parts') })}</div><span class="t-label-s c2">${t('عدد الأجزاء', 'Parts')}</span></div><div class="fbar" data-bar></div><div class="mb mt3" data-show></div>`,
    mount(el, q, api) {
      api.n = q.n0; api.on = new Set();
      const draw = () => { el.querySelector('[data-n]').textContent = api.n; el.querySelector('[data-bar]').innerHTML = Array.from({ length: api.n }, (_, i) => `<button class="${api.on.has(i) ? 'on' : ''}" data-pt="${i}" aria-label="${i + 1}" aria-pressed="${api.on.has(i)}"></button>`).join(''); el.querySelector('[data-show]').innerHTML = M(`\\frac{${api.on.size}}{${api.n}}`); };
      draw(); api.redraw = draw;
      el.querySelector('[data-bar]').addEventListener('click', (e) => { const b = e.target.closest('[data-pt]'); if (!b || api.locked()) return; const i = +b.dataset.pt; api.on.has(i) ? api.on.delete(i) : api.on.add(i); api.ready(api.on.size > 0); draw(); });
      el.querySelectorAll('[data-pd]').forEach((b) => (b.onclick = () => { if (api.locked()) return; api.n = Math.max(2, Math.min(12, api.n + +b.dataset.pd)); api.on = new Set([...api.on].filter((i) => i < api.n)); draw(); }));
    },
    value: (el, api) => [api.on.size, api.n],
    check: (q, v) => (v[0] * q.answer[1] === v[1] * q.answer[0] ? (v[1] === q.need ? { v: 'ok' } : { v: 'form', why: q.whyForm }) : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res) { if (res.v !== 'form') el.querySelector('[data-bar]').classList.add(res.v === 'ok' ? 'ok' : 'bad'); },
  };

  /* 12 · balance: every move IS the operation, applied to both pans */
  QT.balance = {
    render: (q) => `<svg class="bal" viewBox="0 0 320 170" dir="ltr" role="img" aria-label="${t('ميزان', 'balance')}"><ellipse cx="160" cy="163" rx="78" ry="7" class="qt-sh"/><rect x="156" y="64" width="8" height="92" rx="3" class="post"/><rect x="110" y="152" width="100" height="10" rx="5" class="post"/><g class="beam"><rect x="30" y="60" width="260" height="8" rx="4" class="post"/><path d="M40 68 L20 110 H120 L100 68" class="pan" fill-opacity=".001"/><rect x="18" y="108" width="104" height="8" rx="4" class="pan"/><rect x="198" y="108" width="104" height="8" rx="4" class="pan"/><text x="70" y="100" text-anchor="middle" data-lhs></text><text x="250" y="100" text-anchor="middle" data-rhs></text></g></svg>
      <div class="ops mt3">${q.ops.map((o, i) => `<button class="tok" data-op="${i}">${M(o.m)}</button>`).join('')}</div><div class="moves" data-moves></div>`,
    mount(el, q, api) {
      api.s = { a: q.a, b: q.b, c: q.c }; api.moves = 0; // a·x + b = c
      const eqTex = (s) => `${s.a === 1 ? '' : s.a}x${s.b ? (s.b > 0 ? '+' + s.b : '-' + -s.b) : ''}`;
      const draw = (tilt = 0) => { el.querySelector('[data-lhs]').textContent = eqTex(api.s).replace('-', '−'); el.querySelector('[data-rhs]').textContent = String(api.s.c).replace('-', '−'); el.querySelector('.beam').style.transform = `rotate(${tilt}deg)`; };
      draw(); api.redraw = draw;
      el.querySelectorAll('[data-op]').forEach((b) => (b.onclick = () => {
        if (api.locked()) return; const o = q.ops[+b.dataset.op]; const s = api.s; let ok = true;
        if (o.k === 'sub') { s.b -= o.v; s.c -= o.v; } if (o.k === 'add') { s.b += o.v; s.c += o.v; }
        if (o.k === 'div') { if (s.b !== 0 && s.b % o.v) ok = false; if (s.c % o.v || s.a % o.v) ok = false; if (ok) { s.a /= o.v; s.b /= o.v; s.c /= o.v; } }
        if (!ok) { EM.toast(t('القسمة الآن تعطي كسورًا. اطرح أولًا لتعزل الحد الذي فيه x.', 'Dividing now gives fractions. Subtract first to isolate the x term.'), { icon: 'info' }); return; }
        api.moves++; el.querySelector('[data-moves]').insertAdjacentHTML('beforeend', `<span class="m">${M(`${eqTex(s)}=${s.c}`)}</span>`);
        draw(api.moves % 2 ? -3 : 3); setTimeout(() => draw(0), 380); api.ready(true);
      }));
    },
    value: (el, api) => Object.assign({}, api.s, { moves: api.moves }),
    check: (q, v) => (v.a === 1 && v.b === 0 && v.c === q.answer ? { v: 'ok', why: v.moves > 2 ? { ar: `عزلتَ x في ${v.moves} حركات. يمكن بحركتين: اطرح ثم اقسم.`, en: `You isolated x in ${v.moves} moves. Two are enough: subtract, then divide.` } : null } : { v: 'bad', why: q.whyBad }),
    show() { },
  };

  /* 15 · step builder: pick each next line; the engine accepts any equivalent line closer to the goal */
  QT.steps = {
    render: (q) => `<div class="build" data-build><div class="bl"><span class="n">0</span>${M(q.start)}</div></div><span class="overline mt4" style="display:block;margin-bottom:8px">${t('اختر السطر التالي', 'Pick the next line')}</span><div class="opts" data-cands></div>`,
    mount(el, q, api) {
      api.k = 0; api.errs = 0;
      const cands = () => { const s = q.stages[api.k]; el.querySelector('[data-cands]').innerHTML = s ? s.c.map((c, i) => `<button class="opt center" data-c="${i}">${M(c.m)}</button>`).join('') : ''; };
      cands();
      el.querySelector('[data-cands]').addEventListener('click', (e) => {
        const b = e.target.closest('[data-c]'); if (!b || api.locked()) return; const c = q.stages[api.k].c[+b.dataset.c];
        if (!c.ok) { b.classList.add('bad'); api.errs++; EM.toast(T(c.why) || t('هذا السطر لا يكافئ السابق.', 'This line is not equivalent to the last one.'), { icon: 'alert' }); return; }
        api.k++; el.querySelector('[data-build]').insertAdjacentHTML('beforeend', `<div class="bl"><span class="n">${api.k}</span>${M(c.m)}${c.rule ? `<span class="tag hint" style="margin-inline-start:auto">${T(c.rule)}</span>` : ''}</div>`);
        cands(); if (api.k >= q.stages.length) api.ready(true);
      });
    },
    value: (el, api) => ({ errs: api.errs }),
    check: (q, v) => ({ v: 'ok', why: v.errs ? { ar: `وصلتَ إلى الحل بعد ${v.errs} سطر غير مكافئ. السطر الخاطئ عاد إلى دفترك.`, en: `You reached the answer after ${v.errs} non-equivalent line(s). They went to your notebook.` } : null }),
    show() { },
  };

  /* 13 · geometry construct (perpendicular bisector with compass + straightedge) */
  QT.construct = {
    render: (q) => `<div class="graph-wrap"><svg class="geo" viewBox="0 0 320 200" dir="ltr" role="img" aria-label="${t('إنشاء هندسي', 'construction')}"><line x1="90" y1="120" x2="230" y2="120" class="seg"/><circle cx="90" cy="120" r="4" class="pt"/><circle cx="230" cy="120" r="4" class="pt"/><text x="80" y="145">A</text><text x="228" y="145">B</text><g data-draw></g></svg></div>
      <div class="tools3 mt3"><button class="tok" data-tool="A">${ic('compass', 's20')}${t('فرجار من A', 'Compass at A')}</button><button class="tok" data-tool="B">${ic('compass', 's20')}${t('فرجار من B', 'Compass at B')}</button><button class="tok" data-tool="L">${ic('ruler', 's20')}${t('مستقيم', 'Straight line')}</button></div><p class="t-micro c3 mt2" data-n style="text-align:center"></p>`,
    mount(el, q, api) {
      api.seq = [];
      const g = el.querySelector('[data-draw]');
      el.querySelectorAll('[data-tool]').forEach((b) => (b.onclick = () => {
        if (api.locked()) return; const k = b.dataset.tool;
        if (k === 'L' && !(api.seq.includes('A') && api.seq.includes('B'))) { EM.toast(t('تحتاج نقطتي تقاطع أولًا: ارسم قوسين متساويين من A ومن B.', 'You need two crossing points first: draw equal arcs from A and B.'), { icon: 'info' }); api.seq.push('L!'); return; }
        api.seq.push(k);
        if (k === 'A') g.insertAdjacentHTML('beforeend', '<path class="arc" pathLength="1" d="M160 26 A100 100 0 0 1 160 214"/>');
        if (k === 'B') g.insertAdjacentHTML('beforeend', '<path class="arc" pathLength="1" d="M160 26 A100 100 0 0 0 160 214"/>');
        if (k === 'L') g.insertAdjacentHTML('beforeend', '<line class="ln" pathLength="1" x1="160" y1="12" x2="160" y2="196"/><circle cx="160" cy="120" r="4" fill="var(--acc)"/><text x="166" y="112" style="fill:var(--acc)">M</text>');
        el.querySelector('[data-n]').textContent = t(`عدد الحركات: ${api.seq.filter((x) => x !== 'L!').length}`, `Moves: ${api.seq.filter((x) => x !== 'L!').length}`);
        if (k === 'L') api.ready(true);
      }));
    },
    value: (el, api) => api.seq.slice(),
    check: (q, v) => ({ v: 'ok', why: v.includes('L!') ? { ar: 'المستقيم يحتاج نقطتين تحددانه. هذا ما يعطيه القوسان.', en: 'A line needs two points to fix it; the two arcs give them.' } : null }),
    show() { },
  };

  /* 17 · table fill (sign table): tap a "?" to cycle + / − */
  QT.table = {
    render: (q) => `<div class="q-fig">${EMM.signTable(q.table)}</div>`,
    mount(el, q, api) {
      api.v = {};
      el.querySelectorAll('.tt-in').forEach((b) => (b.onclick = () => {
        if (api.locked()) return; const k = b.dataset.r + ':' + b.dataset.c; const cur = api.v[k]; const nx = cur === '+' ? '-' : '+';
        api.v[k] = nx; b.textContent = nx === '-' ? '−' : '+'; b.className = 'tt-in set-' + (nx === '+' ? 'pos' : 'neg');
        api.ready(Object.keys(api.v).length === el.querySelectorAll('.tt-in').length);
      }));
    },
    value: (el, api) => Object.assign({}, api.v),
    check: (q, v) => (Object.entries(q.answer).every(([k, s]) => v[k] === s) ? { v: 'ok' } : { v: 'bad', why: q.whyBad }),
    show(el, q, v, res, final) { el.querySelectorAll('.tt-in').forEach((b) => { const k = b.dataset.r + ':' + b.dataset.c; const ok = v[k] === q.answer[k]; if (!ok) { b.classList.add('wrong'); if (final) { b.textContent = q.answer[k] === '-' ? '−' : '+'; b.className = 'tt-in set-' + (q.answer[k] === '+' ? 'pos' : 'neg'); } } b.disabled = true; }); },
  };

  /* 18 · multipart (BAC): parts with their own marks */
  QT.multi = {
    render: (q) => `<div class="parts" role="tablist">${q.parts.map((p, i) => `<button data-pt="${i}" aria-pressed="${i === 0}">${T(p.k)} <span class="num c3">/${p.marks}</span></button>`).join('')}</div><div data-pbody></div>`,
    mount(el, q, api) {
      api.ans = {}; let cur = 0;
      const draw = () => {
        const p = q.parts[cur];
        el.querySelector('[data-pbody]').innerHTML = `<p class="t-body-s" style="margin-bottom:var(--s3)">${T(p.q)}</p><div class="opts">${p.opts.map((o, i) => `<button class="opt" data-o="${i}" aria-pressed="${api.ans[cur] === i}"><span class="k">${L[i]}</span><span class="grow">${tx(o)}</span></button>`).join('')}</div>`;
        el.querySelectorAll('[data-pt]').forEach((b, i) => { b.setAttribute('aria-pressed', i === cur); b.classList.toggle('done', api.ans[i] != null); });
      };
      draw(); api.redraw = draw;
      el.addEventListener('click', (e) => {
        const tb = e.target.closest('[data-pt]'); if (tb) { cur = +tb.dataset.pt; draw(); return; }
        const o = e.target.closest('[data-o]'); if (!o || api.locked()) return; api.ans[cur] = +o.dataset.o; if (cur < q.parts.length - 1) { setTimeout(() => { cur++; draw(); }, 220); } draw(); api.ready(Object.keys(api.ans).length === q.parts.length);
      });
      api.goPart = (i) => { cur = i; draw(); };
    },
    value: (el, api) => Object.assign({}, api.ans),
    check(q, v) { let got = 0, tot = 0; q.parts.forEach((p, i) => { tot += p.marks; if (p.opts[v[i]] && p.opts[v[i]].ok) got += p.marks; }); return got === tot ? { v: 'ok', why: { ar: `${got}/${tot} علامات.`, en: `${got}/${tot} marks.` } } : { v: 'bad', why: { ar: `${got}/${tot} علامات. الأجزاء الخاطئة معلّمة بالأحمر، وتعود في جولة الإصلاح.`, en: `${got}/${tot} marks. Wrong parts are marked and return in the fix round.` } }; },
    show(el, q, v) { el.querySelectorAll('[data-pt]').forEach((b, i) => { b.style.borderColor = q.parts[i].opts[v[i]] && q.parts[i].opts[v[i]].ok ? 'var(--ok)' : 'var(--bad)'; }); },
  };

  /* ═══════════ Item bank (DRAFT items from the project) ═══════════ */
  const A = (ar, en) => ({ ar, en });
  EM.items = {
    g9: {
      choice: { type: 'choice', kind: A('اختيار من متعدد', 'Multiple choice'), text: A('اختزل الكسر إلى أبسط صورة.', 'Reduce the fraction to lowest terms.'), math: '\\frac{12}{18}', grid: true,
        opts: [{ m: '\\frac{2}{3}', ok: true }, { m: '\\frac{6}{9}', form: true, why: A('القيمة صحيحة، لكن 6 و9 ما زال بينهما قاسم مشترك هو 3. المطلوب أبسط صورة.', 'Right value, but 6 and 9 still share the factor 3. Lowest terms is required.') }, { m: '\\frac{4}{6}', form: true, why: A('القيمة صحيحة، لكن الكسر ليس مختزلًا بعد: 4 و6 يقبلان القسمة على 2.', 'Right value, not reduced yet: 4 and 6 both divide by 2.') }, { m: '\\frac{3}{2}', why: A('هذا ما تعنيه إجابتك: 3/2 أكبر من 1، بينما 12/18 أصغر من 1. يبدو أنك قلبت الكسر.', 'Your answer means 3/2, which is more than 1, while 12/18 is less than 1. The fraction looks flipped.') }],
        okWhy: A('القاسم المشترك الأكبر لـ 12 و18 هو 6: 12 ÷ 6 = 2 و18 ÷ 6 = 3.', 'The GCD of 12 and 18 is 6: 12 ÷ 6 = 2 and 18 ÷ 6 = 3.'),
        hints: [A('ابحث عن عدد يقسم 12 و18 معًا.', 'Look for a number dividing both 12 and 18.'), A('القسمة على القاسم المشترك الأكبر تختزل مرة واحدة.', 'Dividing by the GCD reduces in one go.'), A('القواسم المشتركة: 1، 2، 3، 6. أكبرها 6.', 'Common divisors: 1, 2, 3, 6. The greatest is 6.'), A('12 ÷ 6 = 2 و18 ÷ 6 = 3، فالجواب 2/3.', '12 ÷ 6 = 2 and 18 ÷ 6 = 3, so 2/3.')] },
      input: { type: 'input', kind: A('إدخال رياضي', 'Math input'), text: A('اكتب 0.375 في صورة كسر مختزل.', 'Write 0.375 as a reduced fraction.'), math: '0.375', accept: ['3/8'], form: 'reduced', show: '\\frac{3}{8}',
        whyForm: A('القيمة صحيحة. اختزله حتى لا يبقى قاسم مشترك بين البسط والمقام.', 'Right value. Reduce it until top and bottom share no factor.'), whyBad: A('0.375 تعني 375 من ألف. اكتبها 375/1000 ثم اختزل.', '0.375 means 375 thousandths. Write 375/1000, then reduce.'),
        mis: [{ v: '375/100', why: A('هذا ما تعنيه إجابتك: 3.75 وليس 0.375. ثلاث خانات عشرية تعني «من ألف».', 'Your answer means 3.75, not 0.375. Three decimal places mean thousandths.') }],
        okWhy: A('375/1000، والقاسم المشترك الأكبر 125، فيصبح 3/8.', '375/1000 with GCD 125 gives 3/8.'),
        hints: [A('كم خانة بعد الفاصلة؟', 'How many decimal places?'), A('ثلاث خانات: اكتبها كسرًا مقامه 1000.', 'Three places: a fraction over 1000.'), A('375/1000. القاسم المشترك الأكبر 125.', '375/1000. The GCD is 125.'), A('375 ÷ 125 = 3 و1000 ÷ 125 = 8، فالجواب 3/8.', '375 ÷ 125 = 3, 1000 ÷ 125 = 8: 3/8.')] },
      tf: { type: 'tf', kind: A('صح أم خطأ مع السبب', 'True / false with reason'), text: A('صح أم خطأ؟', 'True or false?'), math: '\\sqrt{9+16}=\\sqrt{9}+\\sqrt{16}', answer: false,
        reasons: [{ t: A('خطأ، لأن √25 = 5 بينما 3 + 4 = 7.', 'False: √25 = 5 while 3 + 4 = 7.'), ok: true }, { t: A('صح، لأن الجذر يتوزع على الجمع.', 'True: a root splits over a sum.'), why: A('الجذر يتوزع على الضرب فقط: √(9×16) = √9 × √16.', 'A root splits over products only: √(9×16) = √9 × √16.') }, { t: A('خطأ، لأن الجذر لا يُحسب لمجموع.', 'False: you cannot take the root of a sum.'), why: A('يمكن حساب جذر المجموع: √25 = 5. المشكلة في التوزيع وحده.', 'You can: √25 = 5. Only the splitting is wrong.') }],
        whyTf: A('جرّب الحساب: الطرف الأيسر √25 = 5، والأيمن 3 + 4 = 7.', 'Compute: the left side is √25 = 5, the right is 3 + 4 = 7.'), okWhy: A('جذر المجموع ليس مجموع الجذرين.', 'The root of a sum is not the sum of roots.'),
        hints: [A('احسب كل طرف وحده.', 'Compute each side on its own.'), A('9 + 16 = 25.', '9 + 16 = 25.'), A('الأيسر 5 والأيمن 7.', 'Left is 5, right is 7.'), A('5 ≠ 7، فالعبارة خطأ.', '5 ≠ 7, so it is false.')] },
      blanks: { type: 'blanks', kind: A('أكمل الفراغ', 'Fill the blanks'), text: A('أكمل المتطابقة الشهيرة.', 'Complete the identity.'), parts: ['(x+3)^{2}=x^{2}+', '_', 'x+', '_'], tokens: ['3', '6', '9', '12'], answer: [1, 2],
        whyBad: A('الحد الأوسط 2 × 3 × x = 6x، والأخير 3² = 9.', 'Middle term 2 × 3 × x = 6x; last term 3² = 9.'), okWhy: A('(a + b)² = a² + 2ab + b².', '(a + b)² = a² + 2ab + b².'),
        hints: [A('تذكّر (a + b)².', 'Recall (a + b)².'), A('الحد الأوسط ضعف الجداء.', 'The middle term is twice the product.'), A('2 × 3 = 6.', '2 × 3 = 6.'), A('6x و9.', '6x and 9.')] },
      order: { type: 'order', kind: A('رتّب الخطوات', 'Order the steps'), text: A('رتّب خطوات حل المعادلة.', 'Order the steps to solve the equation.'), math: '3(x-2)=2x+5',
        items: [{ m: '3x-6=2x+5' }, { m: '3x-2x=5+6' }, { m: 'x=11' }], shuffle: [1, 2, 0], whyBad: A('ننشر القوسين أولًا، ثم نجمع حدود x في طرف والأعداد في الطرف الآخر.', 'Expand first, then gather x terms on one side and numbers on the other.'), okWhy: A('نشر، ثم نقل الحدود، ثم الحل.', 'Expand, move terms, solve.'),
        hints: [A('ماذا تفعل بالقوسين أولًا؟', 'What do you do with the brackets first?'), A('النشر يأتي قبل نقل الحدود.', 'Expanding comes before moving terms.'), A('3(x − 2) = 3x − 6.', '3(x − 2) = 3x − 6.'), A('3x − 6 = 2x + 5 ثم 3x − 2x = 5 + 6 ثم x = 11.', '3x − 6 = 2x + 5, then 3x − 2x = 5 + 6, then x = 11.')] },
      match: { type: 'match', kind: A('طابق الأزواج', 'Match pairs'), text: A('طابق كل كسر بشكله المختزل.', 'Match each fraction with its reduced form.'), left: [{ m: '\\frac{12}{18}' }, { m: '\\frac{15}{25}' }, { m: '\\frac{14}{21}' }, { m: '\\frac{9}{12}' }], right: [{ m: '\\frac{2}{3}' }, { m: '\\frac{3}{5}' }, { m: '\\frac{2}{3}\\,' }, { m: '\\frac{3}{4}' }], rightOrder: [3, 1, 0, 2],
        whyBad: A('اختزل كل كسر بقاسمه المشترك الأكبر ثم قارن.', 'Reduce each by its GCD, then compare.'), okWhy: A('كسران مختلفان قد يتساويان بعد الاختزال: 12/18 و14/21 كلاهما 2/3.', 'Different fractions can be equal: 12/18 and 14/21 are both 2/3.'), hints: [A('ابدأ بالأسهل.', 'Start with the easiest.'), A('15/25: القاسم 5.', '15/25: divide by 5.'), A('9/12: القاسم 3.', '9/12: divide by 3.'), A('12/18 → 2/3، 15/25 → 3/5، 14/21 → 2/3، 9/12 → 3/4.', '12/18 → 2/3, 15/25 → 3/5, 14/21 → 2/3, 9/12 → 3/4.')] },
      finderr: { type: 'finderr', kind: A('اكتشف الخطأ', 'Find the error'), text: A('في هذا الحل سطر خاطئ. اضغطه ثم اختر تصحيحه.', 'One line is wrong. Tap it, then pick its fix.'), lines: ['3(x-2)=2x+5', '3x-6=2x+5', '3x-2x=5-6', 'x=-1'], wrong: 2,
        fixes: [{ m: '3x-2x=5+6', ok: true }, { m: '3x+2x=5-6' }, { m: '3x-2x=-5-6' }, { m: '3x=2x-1' }], whyLine: A('السطر الثاني صحيح: 3 × 2 = 6. انظر إلى ما حدث للعدد −6 عند نقله.', 'Line 2 is right: 3 × 2 = 6. Look at what happened to −6 when it moved.'), whyFix: A('عند نقل −6 إلى الطرف الآخر تصبح +6.', 'Moving −6 to the other side makes it +6.'), okWhy: A('نقل حد إلى الطرف الآخر يغيّر إشارته: x = 11.', 'Moving a term changes its sign: x = 11.'), hints: [A('افحص الإشارات سطرًا سطرًا.', 'Check signs line by line.'), A('الخطأ في نقل حد.', 'The error is in moving a term.'), A('−6 انتقلت إلى اليمين.', '−6 moved to the right side.'), A('يجب أن تصبح +6: 3x − 2x = 5 + 6.', 'It must become +6: 3x − 2x = 5 + 6.')] },
      strategy: { type: 'strategy', kind: A('اختر الطريقة', 'Choose a strategy'), text: A('ما أنسب طريقة لحل هذه المعادلة؟', 'Which method fits this equation best?'), math: 'x^{2}-7x+12=0',
        opts: [{ t: A('التحليل إلى جداء', 'Factoring'), d: A('عددان جداؤهما 12 ومجموعهما 7', 'two numbers with product 12, sum 7'), icon: 'split', ok: true }, { t: A('نقل الحدود وعزل x', 'Isolate x'), d: A('كما في المعادلات الخطية', 'as with linear equations'), icon: 'balance', why: A('الحد x² يمنع عزل x مباشرة.', 'The x² term stops you isolating x directly.') }, { t: A('الحل البياني فقط', 'Graph only'), d: A('رسم المنحنى وقراءة التقاطعات', 'plot and read crossings'), icon: 'graph', why: A('ممكن، لكنه تقريبي. هنا يوجد حل دقيق أسرع.', 'Possible but approximate; an exact, faster way exists.') }],
        okWhy: A('(x − 3)(x − 4) = 0 ثم خاصية الجداء الصفري: x = 3 أو x = 4.', '(x − 3)(x − 4) = 0, then the zero-product property: x = 3 or x = 4.'), hints: [A('هل يظهر x²؟', 'Is there an x²?'), A('ابحث عن عددين جداؤهما 12.', 'Find two numbers with product 12.'), A('3 و4.', '3 and 4.'), A('(x − 3)(x − 4) = 0.', '(x − 3)(x − 4) = 0.')] },
      categorize: { type: 'categorize', kind: A('صنّف', 'Categorize'), text: A('صنّف الأعداد: عادية أم غير عادية؟', 'Sort the numbers: rational or irrational?'), buckets: [A('عدد عادي', 'Rational'), A('غير عادي', 'Irrational')],
        items: [{ m: '0.75', b: 0 }, { m: '\\sqrt{2}', b: 1 }, { m: '\\pi', b: 1 }, { m: '\\frac{22}{7}', b: 0 }, { m: '\\sqrt{9}', b: 0 }, { m: '-3', b: 0 }], whyBad: A('العدد العادي يُكتب كسرًا a/b. √9 = 3 عادي، أما √2 وπ فلا.', 'A rational number is a fraction a/b. √9 = 3 is rational; √2 and π are not.'), okWhy: A('22/7 تقريب لـ π لكنه عدد عادي.', '22/7 approximates π but is rational.'), hints: [A('هل يُكتب كسرًا؟', 'Can it be a fraction?'), A('احسب √9.', 'Work out √9.'), A('√9 = 3.', '√9 = 3.'), A('عادية: 0.75، 22/7، √9، −3.', 'Rational: 0.75, 22/7, √9, −3.')] },
      numline: { type: 'numline', kind: A('مستقيم الأعداد', 'Number line'), text: A('ضع النقطة عند العدد', 'Place the point at'), math: '\\frac{3}{4}', min: -2, max: 2, step: 0.25, start: 0, tick: 1, answer: 0.75,
        whyBad: A('قسّم المسافة بين 0 و1 إلى أربعة أجزاء متساوية، وعدّ ثلاثة منها.', 'Split 0 to 1 into four equal parts and count three.'), okWhy: A('3/4 بين 0 و1، أقرب إلى 1.', '3/4 is between 0 and 1, nearer 1.'), hints: [A('هل 3/4 أكبر من 1؟', 'Is 3/4 more than 1?'), A('بين 0 و1.', 'Between 0 and 1.'), A('كل خطوة ربع.', 'Each step is a quarter.'), A('ثلاث خطوات من 0.', 'Three steps from 0.')] },
      plot: { type: 'plot', kind: A('عيّن النقطة', 'Plot a point'), text: A('عيّن النقطة A على المستوي.', 'Plot point A on the plane.'), math: 'A(2,\\,3)', answer: [2, 3], label: 'A', whyBad: A('تحرك 2 أفقيًا على محور x ثم 3 عموديًا.', 'Move 2 along x, then 3 up.'), okWhy: A('الفاصلة أولًا ثم الترتيب.', 'x first, then y.'), hints: [A('أي محور أولًا؟', 'Which axis first?'), A('الفاصلة x = 2.', 'x = 2.'), A('ثم y = 3.', 'Then y = 3.'), A('النقطة (2, 3).', 'The point (2, 3).')] },
      graph: { type: 'graph', kind: A('حرّك المنحنى', 'Manipulate a graph'), text: A('اضبط m وp ليمر المستقيم بالنقطتين.', 'Set m and p so the line passes through both points.'), targets: [[0, -1], [2, 3]], params: [{ k: 'm', min: -3, max: 3, step: 0.5, v: 1 }, { k: 'p', min: -3, max: 3, step: 0.5, v: 0 }],
        f: (x, v) => v.m * x + v.p, eq: (v) => `y=${v.m}x${v.p < 0 ? '-' + -v.p : '+' + v.p}`, answer: { m: 2, p: -1 }, whyBad: A('p هو الترتيب عند x = 0، وm تغيّر y عندما تزيد x واحدًا.', 'p is y at x = 0; m is how much y changes per step in x.'), okWhy: A('الميل (3 − (−1)) ÷ 2 = 2، والترتيب عند المبدأ −1.', 'Slope (3 − (−1)) ÷ 2 = 2; intercept −1.'), hints: [A('ابدأ بالنقطة على محور y.', 'Start with the point on the y-axis.'), A('p = −1.', 'p = −1.'), A('y تزيد 4 عندما تزيد x اثنين.', 'y rises 4 as x rises 2.'), A('m = 2 وp = −1.', 'm = 2, p = −1.')] },
      fraction: { type: 'fraction', kind: A('نموذج الكسر', 'Fraction model'), text: A('لوّن ما يساوي 3/4 من الشريط، مقسومًا إلى 8 أجزاء.', 'Shade 3/4 of the bar, split into 8 parts.'), n0: 4, need: 8, answer: [3, 4], whyForm: A('لوّنتَ 3/4 فعلًا. المطلوب الشريط مقسومًا إلى 8 أجزاء.', 'You did shade 3/4. The bar should have 8 parts.'), whyBad: A('3/4 = 6/8: لوّن 6 من 8.', '3/4 = 6/8: shade 6 of 8.'), okWhy: A('3/4 = 6/8: الكسران متكافئان.', '3/4 = 6/8: equivalent fractions.'), hints: [A('كم جزءًا تحتاج؟', 'How many parts do you need?'), A('اجعلها 8 أجزاء.', 'Make 8 parts.'), A('3/4 = ?/8.', '3/4 = ?/8.'), A('6 من 8.', '6 of 8.')] },
      balance: { type: 'balance', kind: A('الميزان', 'Balance'), text: A('اعزل x بأقل عدد من الحركات. كل حركة تُطبَّق على الكفتين.', 'Isolate x in as few moves as possible. Each move applies to both pans.'), a: 3, b: 2, c: 11, answer: 3, ops: [{ k: 'sub', v: 2, m: '-2' }, { k: 'div', v: 3, m: '\\div 3' }, { k: 'add', v: 2, m: '+2' }, { k: 'sub', v: 1, m: '-1' }],
        whyBad: A('لم تُعزل x بعد. الهدف كفّة فيها x وحدها.', 'x is not alone yet. The goal is a pan with x alone.'), okWhy: A('3x + 2 = 11 ← 3x = 9 ← x = 3.', '3x + 2 = 11 → 3x = 9 → x = 3.'), hints: [A('ما الذي يرافق 3x؟', 'What sits with 3x?'), A('أزل +2 أولًا.', 'Remove +2 first.'), A('3x = 9.', '3x = 9.'), A('اقسم على 3: x = 3.', 'Divide by 3: x = 3.')] },
      steps: { type: 'steps', kind: A('ابنِ الحل', 'Step builder'), text: A('ابنِ حل المعادلة سطرًا سطرًا.', 'Build the solution line by line.'), start: '2x-5=7',
        stages: [{ c: [{ m: '2x=12', ok: true, rule: A('نقل −5', 'move −5') }, { m: '2x=2', why: A('عند نقل −5 تصبح +5: 7 + 5 = 12.', 'Moving −5 makes it +5: 7 + 5 = 12.') }, { m: 'x-5=\\frac{7}{2}', why: A('قسمتَ حدًّا واحدًا فقط. القسمة تشمل كل الحدود.', 'You divided one term only. Divide every term.') }] }, { c: [{ m: 'x=10', why: A('12 ÷ 2 = 6 وليس 10.', '12 ÷ 2 = 6, not 10.') }, { m: 'x=6', ok: true, rule: A('قسمة على 2', 'divide by 2') }, { m: 'x=24', why: A('ضربتَ بدل أن تقسم.', 'You multiplied instead of dividing.') }] }],
        okWhy: A('كل سطر مكافئ للذي قبله وأقرب إلى عزل x.', 'Each line is equivalent and closer to isolating x.'), hints: [A('ابدأ بالعدد المرافق لـ 2x.', 'Start with the number next to 2x.'), A('انقل −5.', 'Move −5.'), A('2x = 12.', '2x = 12.'), A('x = 6.', 'x = 6.')] },
      construct: { type: 'construct', kind: A('إنشاء هندسي', 'Geometry construction'), text: A('أنشئ محور القطعة [AB] بالفرجار والمسطرة.', 'Construct the perpendicular bisector of [AB] with compass and straightedge.'), okWhy: A('كل نقطة على المحور تبعد البعد نفسه عن A وB.', 'Every point on it is equidistant from A and B.'), hints: [A('محور القطعة يمر بنقاط متساوية البعد عن طرفيها.', 'The bisector passes through points equidistant from both ends.'), A('ارسم قوسين بنصف القطر نفسه.', 'Draw two arcs with the same radius.'), A('قوس من A وقوس من B.', 'One arc from A, one from B.'), A('صل نقطتي التقاطع.', 'Join the two crossings.')] },
      table: { type: 'table', kind: A('أكمل جدول الإشارات', 'Fill the sign table'), text: A('أكمل إشارة', 'Complete the sign of'), math: '2x-6', table: { xs: ['-\\infty', '3', '+\\infty'], rows: [{ label: '2x-6', cells: ['', '?', '0', '?', ''] }] }, answer: { '0:1': '-', '0:3': '+' },
        whyBad: A('2x − 6 ينعدم عند x = 3. قبلها جرّب x = 0: −6 سالب.', '2x − 6 is zero at x = 3. Before it, try x = 0: −6 is negative.'), okWhy: A('معامل x موجب، فالإشارة − ثم +.', 'The x coefficient is positive: − then +.'), hints: [A('أين ينعدم التعبير؟', 'Where is it zero?'), A('عند x = 3.', 'At x = 3.'), A('جرّب x = 0 ثم x = 4.', 'Try x = 0, then x = 4.'), A('− قبل 3 و+ بعدها.', '− before 3, + after.')] },
    },
    bac: {
      input: { type: 'input', kind: A('إدخال رياضي', 'Math input'), text: A('احسب النهاية.', 'Compute the limit.'), math: '\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}', accept: ['4'], show: '4', tabs: ['123', 'fx', 'lim'],
        whyBad: A('عوّض بعد إزالة عدم التعيين: حلّل البسط (x − 2)(x + 2) واختصر.', 'Substitute after removing the indeterminate form: factor (x − 2)(x + 2) and cancel.'), mis: [{ v: '0', why: A('هذا ما تعنيه إجابتك: اعتبرت 0/0 صفرًا. إنها حالة عدم تعيين تحتاج تحويلًا.', 'Your answer treats 0/0 as zero. It is an indeterminate form that needs work.') }],
        okWhy: A('(x² − 4)/(x − 2) = x + 2 عندما x ≠ 2، والنهاية 2 + 2 = 4.', '(x² − 4)/(x − 2) = x + 2 for x ≠ 2, so the limit is 4.'), hints: [A('ماذا يعطي التعويض المباشر؟', 'What does direct substitution give?'), A('0/0: عدم تعيين. حلّل البسط.', '0/0: indeterminate. Factor the numerator.'), A('x² − 4 = (x − 2)(x + 2).', 'x² − 4 = (x − 2)(x + 2).'), A('النهاية x + 2 عند 2، أي 4.', 'The limit of x + 2 at 2: 4.')] },
      choice: { type: 'choice', kind: A('اختيار من متعدد', 'Multiple choice'), text: A('احسب النهاية.', 'Compute the limit.'), math: '\\lim_{x\\to 1}\\frac{x^{2}-1}{x^{2}+x-2}', grid: true,
        opts: [{ m: '\\frac{2}{3}', ok: true }, { m: '0', why: A('هذا ما تعنيه إجابتك: 0/0 = 0. إنها حالة عدم تعيين.', 'Your answer treats 0/0 as 0. It is indeterminate.') }, { m: '1', why: A('اختصرتَ x² مع x² مباشرة. الاختصار يكون للعوامل لا للحدود.', 'You cancelled x² with x². Cancel factors, not terms.') }, { t: A('غير موجودة', 'Does not exist'), why: A('عدم التعيين لا يعني أن النهاية غير موجودة. حلّل البسط والمقام.', 'Indeterminate does not mean no limit. Factor top and bottom.') }],
        okWhy: A('(x − 1)(x + 1) / ((x − 1)(x + 2)) = (x + 1)/(x + 2) → 2/3.', '(x − 1)(x + 1) / ((x − 1)(x + 2)) = (x + 1)/(x + 2) → 2/3.'), hints: [A('عوّض أولًا.', 'Substitute first.'), A('0/0: حلّل البسط والمقام.', '0/0: factor top and bottom.'), A('x² + x − 2 = (x − 1)(x + 2).', 'x² + x − 2 = (x − 1)(x + 2).'), A('(x + 1)/(x + 2) عند 1 = 2/3.', '(x + 1)/(x + 2) at 1 = 2/3.')] },
      tf: { type: 'tf', kind: A('صح أم خطأ مع السبب', 'True / false with reason'), text: A('صح أم خطأ؟ إذا كان f(x) = x³ + 2x فإن:', 'True or false? If f(x) = x³ + 2x then:'), math: "f'(2)=14", answer: true,
        reasons: [{ t: A('صح: f′(x) = 3x² + 2 ومنه f′(2) = 14.', 'True: f′(x) = 3x² + 2 so f′(2) = 14.'), ok: true }, { t: A('خطأ: f′(2) = 10.', 'False: f′(2) = 10.'), why: A('مشتق x³ هو 3x² وليس 2x².', 'The derivative of x³ is 3x², not 2x².') }, { t: A('خطأ: f′(2) = f(2) = 12.', 'False: f′(2) = f(2) = 12.'), why: A('f(2) قيمة التابع، أما f′(2) فميل المماس.', 'f(2) is the value; f′(2) is the tangent slope.') }],
        whyTf: A('احسب f′(x) أولًا ثم عوّض.', 'Find f′(x) first, then substitute.'), okWhy: A('3 × 4 + 2 = 14.', '3 × 4 + 2 = 14.'), hints: [A('اشتق حدًّا حدًّا.', 'Differentiate term by term.'), A('(xⁿ)′ = n·xⁿ⁻¹.', '(xⁿ)′ = n·xⁿ⁻¹.'), A('f′(x) = 3x² + 2.', 'f′(x) = 3x² + 2.'), A('f′(2) = 14، فالعبارة صحيحة.', 'f′(2) = 14: true.')] },
      finderr: { type: 'finderr', kind: A('اكتشف الخطأ', 'Find the error'), text: A('في هذا الحل سطر خاطئ. اضغطه ثم اختر تصحيحه.', 'One line is wrong. Tap it, then pick its fix.'), lines: ['\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', '=\\lim_{x\\to 3}\\frac{(x-3)(x+3)}{x-3}', '=\\lim_{x\\to 3}(x-3)', '=0'], wrong: 2,
        fixes: [{ m: '=\\lim_{x\\to 3}(x+3)', ok: true }, { m: '=\\lim_{x\\to 3}(x^{2}-3)' }, { m: '=\\lim_{x\\to 3}\\frac{x+3}{x}' }, { m: '=\\frac{0}{0}' }], whyLine: A('التحليل في السطر الثاني صحيح. ماذا بقي بعد الاختصار؟', 'The factoring in line 2 is right. What remains after cancelling?'), whyFix: A('بعد اختصار (x − 3) يبقى (x + 3).', 'After cancelling (x − 3), (x + 3) remains.'), okWhy: A('النهاية 3 + 3 = 6.', 'The limit is 3 + 3 = 6.'), hints: [A('افحص الاختصار.', 'Check the cancelling.'), A('أي عامل اختُصر؟', 'Which factor cancelled?'), A('(x − 3) اختُصر.', '(x − 3) cancelled.'), A('يبقى x + 3، والنهاية 6.', 'x + 3 remains; the limit is 6.')] },
      order: { type: 'order', kind: A('رتّب الخطوات', 'Order the steps'), text: A('رتّب خطوات دراسة تغيرات تابع.', 'Order the steps of a function study.'), items: [{ t: A('مجموعة التعريف', 'Domain') }, { t: A('النهايات عند أطراف المجال', 'Limits at the ends') }, { t: A('حساب المشتق f′(x)', 'Compute f′(x)') }, { t: A('إشارة f′ وجدول التغيرات', 'Sign of f′ and variation table') }, { t: A('رسم المنحنى', 'Sketch the curve') }], shuffle: [2, 0, 4, 3, 1],
        whyBad: A('لا يمكن حساب النهايات قبل معرفة أطراف مجموعة التعريف، ولا رسم المنحنى قبل الجدول.', 'Limits need the domain ends first; the sketch needs the table.'), okWhy: A('هذا ترتيب كتاب البكالوريا: التعريف ← النهايات ← المشتق ← الجدول ← الرسم.', 'The textbook order: domain → limits → derivative → table → sketch.'), hints: [A('ماذا تحتاج قبل كل شيء؟', 'What do you need before anything?'), A('مجموعة التعريف أولًا.', 'Domain first.'), A('الرسم آخرًا.', 'The sketch last.'), A('التعريف، النهايات، المشتق، الجدول، الرسم.', 'Domain, limits, derivative, table, sketch.')] },
      match: { type: 'match', kind: A('طابق الأزواج', 'Match pairs'), text: A('طابق كل تابع بمشتقه.', 'Match each function with its derivative.'), left: [{ m: 'x^{3}' }, { m: '\\ln x' }, { m: 'e^{2x}' }, { m: '\\frac{1}{x}' }], right: [{ m: '3x^{2}' }, { m: '\\frac{1}{x}' }, { m: '2e^{2x}' }, { m: '-\\frac{1}{x^{2}}' }], rightOrder: [2, 0, 3, 1],
        whyBad: A('راجع (eᵘ)′ = u′eᵘ و(1/x)′ = −1/x².', 'Recall (eᵘ)′ = u′eᵘ and (1/x)′ = −1/x².'), okWhy: A('مشتق ln x هو 1/x، أما مشتق 1/x فهو −1/x².', 'ln x differentiates to 1/x; 1/x differentiates to −1/x².'), hints: [A('ابدأ بـ x³.', 'Start with x³.'), A('(ln x)′ = 1/x.', '(ln x)′ = 1/x.'), A('(e²ˣ)′ = 2e²ˣ.', '(e²ˣ)′ = 2e²ˣ.'), A('(1/x)′ = −1/x².', '(1/x)′ = −1/x².')] },
      strategy: { type: 'strategy', kind: A('اختر الطريقة', 'Choose a strategy'), text: A('ما أنسب طريقة لحساب هذه النهاية؟', 'Which method suits this limit best?'), math: '\\lim_{x\\to+\\infty}\\left(\\sqrt{x^{2}+1}-x\\right)',
        opts: [{ t: A('الضرب بالمرافق', 'Multiply by the conjugate'), d: A('يحوّل ∞ − ∞ إلى كسر', 'turns ∞ − ∞ into a fraction'), icon: 'swap', ok: true }, { t: A('التعويض المباشر', 'Direct substitution'), d: A('عوّض x = +∞', 'plug in +∞'), icon: 'steps', why: A('يعطي ∞ − ∞، وهي حالة عدم تعيين.', 'It gives ∞ − ∞, an indeterminate form.') }, { t: A('التحليل إلى عوامل', 'Factoring'), d: A('إخراج x²', 'factor out x²'), icon: 'split', why: A('ممكن لكنه أطول هنا، ويحتاج حذرًا مع الجذر.', 'Possible but longer here, and needs care with the root.') }],
        okWhy: A('النتيجة 1/(√(x²+1) + x) → 0.', 'It becomes 1/(√(x²+1) + x) → 0.'), hints: [A('ما شكل عدم التعيين؟', 'Which indeterminate form?'), A('∞ − ∞ مع جذر.', '∞ − ∞ with a root.'), A('المرافق يزيل الجذر من البسط.', 'The conjugate clears the root.'), A('الضرب بالمرافق.', 'Multiply by the conjugate.')] },
      categorize: { type: 'categorize', kind: A('صنّف', 'Categorize'), text: A('صنّف كل نهاية: معيّنة أم حالة عدم تعيين؟', 'Sort each form: determinate or indeterminate?'), buckets: [A('معيّنة', 'Determinate'), A('عدم تعيين', 'Indeterminate')],
        items: [{ m: '\\frac{0}{0}', b: 1 }, { m: '\\infty-\\infty', b: 1 }, { m: '\\frac{1}{\\infty}', b: 0 }, { m: '0\\times\\infty', b: 1 }, { m: '\\infty+\\infty', b: 0 }, { m: '\\frac{\\infty}{\\infty}', b: 1 }], whyBad: A('الحالات الأربع لعدم التعيين: 0/0، ∞/∞، ∞ − ∞، 0 × ∞.', 'The four indeterminate forms: 0/0, ∞/∞, ∞ − ∞, 0 × ∞.'), okWhy: A('1/∞ = 0 و∞ + ∞ = ∞ نتيجتان معيّنتان.', '1/∞ = 0 and ∞ + ∞ = ∞ are determinate.'), hints: [A('أيها تعطي نتيجة واحدة دائمًا؟', 'Which always give one result?'), A('1/∞ = 0.', '1/∞ = 0.'), A('∞ + ∞ = +∞.', '∞ + ∞ = +∞.'), A('الأربع الباقية عدم تعيين.', 'The other four are indeterminate.')] },
      numline: { type: 'numline', kind: A('مستقيم الأعداد', 'Number line'), text: A('ضع النقطة عند جذر المعادلة', 'Place the point at the root of'), math: 'e^{x}=1', min: -3, max: 3, step: 0.5, start: 1.5, tick: 1, answer: 0, whyBad: A('e⁰ = 1، فالجذر x = 0.', 'e⁰ = 1, so the root is x = 0.'), okWhy: A('ln 1 = 0.', 'ln 1 = 0.'), hints: [A('أي أس يجعل الناتج 1؟', 'Which power gives 1?'), A('x = ln 1.', 'x = ln 1.'), A('ln 1 = 0.', 'ln 1 = 0.'), A('x = 0.', 'x = 0.')] },
      plot: { type: 'plot', kind: A('عيّن النقطة', 'Plot a point'), text: A('عيّن القيمة الصغرى المحلية للتابع.', 'Plot the local minimum of the function.'), math: 'f(x)=x^{3}-3x', fns: [{ f: (x) => x * x * x - 3 * x, cls: 'ghost' }], answer: [1, -2], label: 'min', whyBad: A('f′(x) = 3x² − 3 ينعدم عند ±1. الصغرى عند x = 1: f(1) = −2.', 'f′(x) = 3x² − 3 vanishes at ±1. The minimum is at x = 1: f(1) = −2.'), okWhy: A('f′ تتغير من − إلى + عند 1.', 'f′ changes from − to + at 1.'), hints: [A('أين ينعدم المشتق؟', 'Where does f′ vanish?'), A('x = ±1.', 'x = ±1.'), A('الصغرى عند x = 1.', 'Minimum at x = 1.'), A('(1, −2).', '(1, −2).')] },
      graph: { type: 'graph', kind: A('حرّك المنحنى', 'Manipulate a graph'), text: A('اضبط a وk ليمر المنحنى y = a(x − 1)² + k بالحلقتين.', 'Set a and k so y = a(x − 1)² + k passes through both rings.'), targets: [[1, -2], [3, 2]], params: [{ k: 'a', min: -2, max: 2, step: 0.5, v: 0.5 }, { k: 'k', min: -3, max: 3, step: 0.5, v: 0 }],
        f: (x, v) => v.a * (x - 1) ** 2 + v.k, eq: (v) => `y=${v.a}(x-1)^{2}${v.k < 0 ? '-' + -v.k : '+' + v.k}`, answer: { a: 1, k: -2 }, whyBad: A('الرأس عند (1, k)، فـ k = −2. ثم من (3, 2): 4a − 2 = 2.', 'The vertex is (1, k), so k = −2. Then (3, 2): 4a − 2 = 2.'), okWhy: A('a = 1 وk = −2.', 'a = 1, k = −2.'), hints: [A('أي حلقة هي الرأس؟', 'Which ring is the vertex?'), A('k = −2.', 'k = −2.'), A('4a − 2 = 2.', '4a − 2 = 2.'), A('a = 1.', 'a = 1.')] },
      steps: { type: 'steps', kind: A('ابنِ الحل', 'Step builder'), text: A('ابنِ حساب النهاية سطرًا سطرًا.', 'Build the limit computation line by line.'), start: '\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}',
        stages: [{ c: [{ m: '=\\lim_{x\\to 3}\\frac{(x-3)(x+3)}{x-3}', ok: true, rule: A('تحليل', 'factor') }, { m: '=\\frac{0}{0}=0', why: A('0/0 ليست صفرًا.', '0/0 is not zero.') }, { m: '=\\lim_{x\\to 3}\\frac{x^{2}}{x}-3', why: A('لا يجوز توزيع المقام بهذا الشكل.', 'You cannot split the denominator like that.') }] }, { c: [{ m: '=\\lim_{x\\to 3}(x+3)', ok: true, rule: A('اختصار', 'cancel') }, { m: '=\\lim_{x\\to 3}(x-3)', why: A('اختُصر (x − 3) لا (x + 3).', '(x − 3) cancels, not (x + 3).') }] }, { c: [{ m: '=6', ok: true, rule: A('تعويض', 'substitute') }, { m: '=9', why: A('3 + 3 = 6.', '3 + 3 = 6.') }] }],
        okWhy: A('تحليل ← اختصار ← تعويض.', 'Factor → cancel → substitute.'), hints: [A('عوّض أولًا لتعرف الحالة.', 'Substitute first to see the form.'), A('0/0: حلّل.', '0/0: factor.'), A('x² − 9 = (x − 3)(x + 3).', 'x² − 9 = (x − 3)(x + 3).'), A('النهاية 6.', 'The limit is 6.')] },
      table: { type: 'table', kind: A('أكمل جدول الإشارات', 'Fill the sign table'), text: A('أكمل إشارة المشتق', 'Complete the sign of the derivative'), math: "f'(x)=\\frac{(x-1)(x+3)}{(x+1)^{2}}", table: { xs: ['-\\infty', '-3', '-1', '1', '+\\infty'], rows: [{ label: "f'(x)", cells: ['', '?', '0', '?', '||', '?', '0', '?', ''] }] }, answer: { '0:1': '+', '0:3': '-', '0:5': '-', '0:7': '+' },
        whyBad: A('المقام مربع موجب، فالإشارة إشارة (x − 1)(x + 3): موجبة خارج الجذرين وسالبة بينهما.', 'The denominator is a positive square; the sign is that of (x − 1)(x + 3): positive outside the roots, negative between.'), okWhy: A('+ ثم − ثم − ثم +، مع قيمة ممنوعة عند −1.', '+, −, −, + with a forbidden value at −1.'), hints: [A('ما إشارة المقام؟', 'Sign of the denominator?'), A('موجب دائمًا.', 'Always positive.'), A('ادرس (x − 1)(x + 3).', 'Study (x − 1)(x + 3).'), A('+ − − +.', '+ − − +.')] },
      multi: { type: 'multi', kind: A('مسألة متعددة الأجزاء', 'Multipart problem'), text: A('ليكن f(x) = x − 1 + 4/(x + 1).', 'Let f(x) = x − 1 + 4/(x + 1).'), math: 'f(x)=x-1+\\frac{4}{x+1}',
        parts: [{ k: A('أ', 'a'), marks: 2, q: A('مجموعة تعريف f:', 'The domain of f:'), opts: [{ m: '\\mathbb{R}\\setminus\\{-1\\}', ok: true }, { m: '\\mathbb{R}' }, { m: ']-1,+\\infty[' }] }, { k: A('ب', 'b'), marks: 3, q: A('المشتق f′(x) يساوي:', 'f′(x) equals:'), opts: [{ m: '\\frac{(x-1)(x+3)}{(x+1)^{2}}', ok: true }, { m: '1-\\frac{4}{x+1}' }, { m: '\\frac{4}{(x+1)^{2}}' }] }, { k: A('ج', 'c'), marks: 3, q: A('القيمة الصغرى المحلية:', 'The local minimum:'), opts: [{ m: 'f(1)=2', ok: true }, { m: 'f(-3)=-6' }, { m: 'f(0)=3' }] }],
        okWhy: A('f′(x) = 1 − 4/(x + 1)² = (x − 1)(x + 3)/(x + 1)²، وتتغير إشارته من − إلى + عند 1.', 'f′(x) = 1 − 4/(x + 1)² = (x − 1)(x + 3)/(x + 1)², changing − to + at 1.'), hints: [A('القسمة على صفر ممنوعة.', 'No division by zero.'), A('اشتق 4/(x + 1).', 'Differentiate 4/(x + 1).'), A('وحّد المقامات.', 'Use a common denominator.'), A('الصغرى f(1) = 2.', 'Minimum f(1) = 2.')] },
    },
  };
  // types that exist in one stage only borrow from the other in the exercise gallery
  ['blanks', 'fraction', 'balance', 'construct'].forEach((k) => (EM.items.bac[k] = EM.items.g9[k]));
  EM.items.g9.multi = EM.items.bac.multi;
  EM.items.ar = A;
})();
