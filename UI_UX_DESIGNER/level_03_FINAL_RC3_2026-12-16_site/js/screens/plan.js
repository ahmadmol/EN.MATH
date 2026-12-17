/* EN.MATH L3 · Plan & focus: weekly plan (G9) / backward plan to the exam (BAC), goal editing,
   and the focus session (setup → running → break → done). SCR-PLN-01..03, FOC-01..04.
   Focus never punishes stopping early; BAC planning counts days studied, not streaks.
   L3.3 art pass: week strip with completion rings, day cards, exam countdown + readiness, calm immersive focus
   (breathing aura, character in focus/rest), gentle completion. All motion is off under reduced motion. */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;
  const A = (ar, en) => ({ ar, en });
  /** an illustration from js/art-ill.js, or a fallback while it is not there */
  const ILL = (name, o = {}, fb = '') => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, o) : fb);
  const fbt = (icon, size = 72, tone = '') => `<span class="pg-fbt ${tone}" style="--sz:${size}px">${ic(icon, size >= 72 ? 's32' : 's28')}</span>`;

  EM.css(`
  .pg-fbt { width: var(--sz); height: var(--sz); border-radius: 30%; display:grid; place-items:center; flex:none; color: var(--pri); background: radial-gradient(120% 120% at 30% 20%, var(--surface) 0%, var(--pri-cont) 70%); box-shadow: var(--hl), 0 10px 22px -12px color-mix(in srgb, var(--pri) 60%, transparent); }
  .pg-fbt.gold { color: var(--gold); background: radial-gradient(120% 120% at 30% 20%, var(--surface) 0%, var(--gold-cont) 70%); }
  /* hero: this week (G9) */
  .pg-hero { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5) var(--s5) 0; display:grid; grid-template-columns: 1fr auto; gap: var(--s3); align-items:end; position:relative; overflow:hidden; border:1px solid var(--line); background: linear-gradient(150deg, var(--pri-soft) 0%, var(--surface) 70%); box-shadow: var(--hl), var(--e1); }
  .pg-hero::after { content:''; position:absolute; width: 180px; height: 180px; border-radius:50%; inset-inline-end: -40px; bottom: -70px; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 22%, transparent), transparent); }
  .pg-hero .tx { padding-bottom: var(--s5); min-width:0; position:relative; z-index:1; }
  .pg-hero .big { display:flex; align-items:baseline; gap: 6px; margin-top: 4px; flex-wrap: wrap; }
  .pg-hero .big b { font: 600 2.4rem/1 var(--f-display); font-variant-numeric: tabular-nums; color: var(--ink); }
  .pg-hero .big span { font: 600 var(--t-label) var(--f-latin); color: var(--ink-3); }
  .pg-hero .bar { margin-top: var(--s3); height: 10px; background: color-mix(in srgb, var(--pri) 12%, var(--surface-3)); }
  .pg-hero .bar > i { background: linear-gradient(90deg, var(--pri), color-mix(in srgb, var(--pri) 60%, var(--gold))); animation: pg-fill 1s var(--e-dec) .15s both; }
  [dir=rtl] .pg-hero .bar > i { background: linear-gradient(270deg, var(--pri), color-mix(in srgb, var(--pri) 60%, var(--gold))); }
  .pg-hero .cmpbox { position:relative; z-index:1; align-self:end; display:grid; place-items:end center; margin-inline-end: -6px; }
  @keyframes pg-fill { from { width: 0 } }
  /* week strip */
  .pg-strip { display:grid; grid-template-columns: repeat(7, 1fr); gap: 4px; padding: 0 var(--gutter); }
  .pg-sd { display:flex; flex-direction:column; align-items:center; gap: 4px; padding: 8px 0 8px; border-radius: 16px; border: 1.5px solid transparent; min-width:0; transition: background var(--d-sm), border-color var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .pg-sd small { font: 600 var(--t-micro)/1 var(--f-body); color: var(--ink-3); white-space: nowrap; }
  .pg-sd .dot { position:relative; width: 38px; height: 38px; display:grid; place-items:center; }
  .pg-sd .dot > svg { position:absolute; inset:0; width:100%; height:100%; }
  [dir=rtl] .pg-sd .dot > svg { transform: scaleX(-1); }
  .pg-sd .trk { fill: var(--surface-2); stroke: var(--surface-3); stroke-width: 3.5; }
  .pg-sd .val { fill: none; stroke: var(--pri); stroke-width: 3.5; stroke-linecap: round; animation: pg-dash .9s var(--e-dec) both; }
  @keyframes pg-dash { from { stroke-dasharray: 0 200; } }
  .pg-sd b { position:relative; font: 700 13px/1 var(--f-latin); color: var(--ink-2); display:grid; place-items:center; }
  .pg-sd em { font: 600 var(--t-micro)/1 var(--f-latin); color: var(--ink-3); font-style: normal; }
  .pg-sd.done .trk { fill: var(--pri-cont); } .pg-sd.done b { color: var(--on-pri-cont); }
  .pg-sd.full .trk { fill: var(--pri); stroke: var(--pri); } .pg-sd.full b { color: var(--on-pri); } .pg-sd.full .val { stroke: var(--pri); }
  .pg-sd.today small { color: var(--pri); }
  .pg-sd.today .trk { fill: var(--surface); }
  .pg-sd.today b { color: var(--ink); }
  .pg-sd.rest .trk { fill: transparent; stroke: var(--line-2); stroke-dasharray: 3 4; } .pg-sd.rest b { color: var(--ok); }
  .pg-sd[aria-selected=true] { background: var(--surface); border-color: var(--line); box-shadow: var(--hl), var(--e1); transform: translateY(-2px); }
  .pg-sd.today[aria-selected=true] { border-color: color-mix(in srgb, var(--pri) 55%, var(--line)); }
  .pg-sd:active { transform: scale(.95); }
  .pg-wkh { display:flex; align-items:baseline; justify-content:space-between; padding: var(--s6) var(--gutter) var(--s3); gap: var(--s3); }
  .pg-wkh h2 { font: 600 var(--t-h3, 1.0625rem)/1.3 var(--f-display); }
  .pg-wkh small { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space:nowrap; }
  /* day card */
  .pg-dcard { margin: var(--s3) var(--gutter) 0; }
  .pg-dcard.swap > .card { animation: pg-swap var(--d-lg) var(--e-dec) both; }
  @keyframes pg-swap { from { opacity: 0; transform: translateY(8px) scale(.99); } }
  .pg-dc-h { display:flex; align-items:flex-start; justify-content:space-between; gap: var(--s3); }
  .pg-dc-h .t-h3 { display:block; font: 600 var(--t-h3, 1.0625rem)/1.3 var(--f-display); margin-top: 2px; }
  .pg-dc-p { display:flex; align-items:center; gap: var(--s2); margin-top: var(--s3); font: 600 var(--t-micro) var(--f-latin); color: var(--ink-2); }
  .pg-dc-p .bar { flex:1; }
  .pg-dc-p .bar > i { animation: pg-fill .8s var(--e-dec) both; }
  .pg-tasks { margin-top: var(--s3); display:flex; flex-direction:column; }
  .pg-it { display:flex; align-items:center; gap: var(--s3); min-height: 52px; padding: 6px 0; font-size: var(--t-body-s); }
  .pg-it + .pg-it { border-top: 1px solid var(--line); }
  .pg-it .itile { width: 36px; height: 36px; border-radius: 11px; }
  .pg-it .tx { flex:1; min-width:0; line-height:1.4; }
  .pg-it .pg-min { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space:nowrap; }
  .pg-it .ck { width: 24px; height: 24px; border-radius:50%; border: 2px solid var(--line-2); display:grid; place-items:center; flex:none; color: transparent; }
  .pg-it.ok .ck { background: var(--ok); border-color: var(--ok); color: #fff; animation: pop var(--d-md) var(--e-spring2) both; }
  .pg-it.ok .tx { color: var(--ink-2); }
  .pg-dc-rest { display:flex; align-items:center; gap: var(--s4); }
  .pg-dc-rest .av { width: 76px; height: 76px; border-radius: 50%; background: var(--ok-cont); display:grid; place-items:end center; overflow:hidden; flex:none; }
  .pg-dcard .card.today { border-color: color-mix(in srgb, var(--pri) 45%, var(--line)); box-shadow: var(--hl), var(--e2); }
  .pg-dcard .card.rest { background: transparent; border-style: dashed; box-shadow:none; }
  /* exam countdown (BAC) */
  .pg-cd { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); color: #fff; position:relative; overflow:hidden; background: linear-gradient(155deg, var(--pri) 0%, color-mix(in srgb, var(--pri) 52%, #070a1f) 100%); box-shadow: 0 18px 36px -18px color-mix(in srgb, var(--pri) 80%, #000), inset 0 1px 0 rgb(255 255 255 / .18); }
  [data-theme=dark] .pg-cd { background: linear-gradient(155deg, color-mix(in srgb, var(--pri) 42%, #0d1130) 0%, color-mix(in srgb, var(--pri) 14%, #060818) 100%); border: 1px solid color-mix(in srgb, var(--pri) 25%, transparent); }
  .pg-cd::before { content:''; position:absolute; width: 260px; height: 260px; border-radius:50%; inset-inline-end: -90px; top: -110px; background: radial-gradient(closest-side, rgb(255 255 255 / .16), transparent); }
  .pg-cd > * { position:relative; }
  .pg-cd .cd-top { display:flex; align-items:flex-start; gap: var(--s3); }
  .pg-cd .cd-top .tx { flex:1; min-width:0; }
  .pg-cd .overline { color: rgb(255 255 255 / .78); }
  .pg-cd .big { font: 600 3.25rem/1 var(--f-display); font-variant-numeric: tabular-nums; letter-spacing: -.01em; }
  .pg-cd small { color: rgb(255 255 255 / .82); font-size: var(--t-label-s); }
  .pg-cd .cd-art { margin-block: -8px -12px; margin-inline-end: -6px; flex:none; filter: drop-shadow(0 10px 16px rgb(0 0 0 / .25)); }
  .pg-cd .ready { width:100%; text-align:start; color: inherit; display:flex; align-items:center; gap: var(--s3); margin-top: var(--s4); padding: var(--s3); border-radius: var(--r-md); background: rgb(255 255 255 / .1); border: 1px solid rgb(255 255 255 / .14); }
  .pg-cd .ready .ring .trk { stroke: rgb(255 255 255 / .2); } .pg-cd .ready .ring .val { stroke: #fff; }
  .pg-cd .ready b { display:block; font-weight:600; font-size: var(--t-label-s); }
  .pg-cd .ready .tag { background: rgb(255 255 255 / .16); color: #fff; margin-top: 4px; }
  .pg-cd .ready .tx { flex:1; min-width:0; }
  .pg-phases { margin-top: var(--s4); display:flex; gap:4px; height: 8px; }
  .pg-phases i { border-radius: 5px; background: rgb(255 255 255 / .22); position:relative; overflow:hidden; }
  .pg-phases i u { position:absolute; inset-block:0; inset-inline-start:0; border-radius: inherit; background: #fff; animation: pg-fill 1.1s var(--e-dec) .2s both; }
  .pg-phl { display:flex; gap:4px; margin-top: 8px; font-size: var(--t-micro); font-weight:600; line-height:1.35; }
  .pg-phl span { opacity:.72; } .pg-phl span.on { opacity:1; }
  /* priorities (BAC) */
  .pg-pri { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4); }
  .pg-pri + .pg-pri { border-top:1px solid var(--line); }
  .pg-pri .k { width:32px; height:32px; border-radius: 10px; background: var(--surface-2); display:grid; place-items:center; font: 700 13px var(--f-latin); flex:none; color: var(--ink-2); }
  .pg-pri:first-child .k { background: linear-gradient(160deg, color-mix(in srgb, var(--pri) 80%, #fff), var(--pri)); color: var(--on-pri); box-shadow: 0 6px 12px -6px var(--pri); }
  .pg-pri .w { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space:nowrap; }
  .pg-pri .wt { font: 700 var(--t-micro) var(--f-latin); padding: 3px 8px; border-radius: var(--r-full); background: var(--pri-soft); color: var(--pri); white-space:nowrap; }
  /* goal edit */
  .pg-ge { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s4) var(--s5); display:flex; align-items:center; gap: var(--s4); background: linear-gradient(150deg, var(--pri-soft), var(--surface) 75%); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pg-ge .art-hero { flex:none; }
  .pg-ge b.v { display:block; font: 600 var(--t-h1)/1.2 var(--f-display); }
  .pg-ge b.v .num { font-variant-numeric: tabular-nums; }
  .pg-mins { display:grid; grid-template-columns: repeat(4, 1fr); gap: var(--s2); }
  .pg-mins button { min-height: 76px; border-radius: var(--r-md); border: 1.5px solid var(--line-2); background: var(--surface); display:flex; flex-direction:column; align-items:center; justify-content:center; gap: 4px; padding: 6px 4px; transition: transform var(--d-md) var(--e-spring2), border-color var(--d-sm), background var(--d-sm); }
  .pg-mins button b { font: 600 1.35rem/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pg-mins button small { font-size: var(--t-micro); color: var(--ink-2); }
  .pg-mins button i { width: 70%; height: 4px; border-radius: 2px; background: var(--surface-3); position:relative; overflow:hidden; }
  .pg-mins button i u { position:absolute; inset-block:0; inset-inline-start:0; border-radius: inherit; background: var(--pri); }
  .pg-mins button[aria-pressed=true] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri); }
  .pg-mins button:active { transform: scale(.95); }
  .pg-dsel { display:grid; grid-template-columns: repeat(7, 1fr); gap: 5px; }
  .pg-dsel button { min-height: 52px; border-radius: 14px; border:1.5px solid var(--line-2); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); display:flex; flex-direction:column; align-items:center; justify-content:center; gap: 3px; padding: 4px 0; transition: background var(--d-sm), border-color var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .pg-dsel button .ico { width: 14px; height: 14px; opacity: 0; }
  .pg-dsel button[aria-pressed=true] { background: var(--pri); border-color: var(--pri); color: var(--on-pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .pg-dsel button[aria-pressed=true] .ico { opacity: 1; }
  .pg-dsel button:active { transform: scale(.94); }
  .pg-time { display:flex; align-items:center; justify-content:center; gap: var(--s4); padding: var(--s3) 0; }
  .pg-time b { font: 600 2.25rem/1 var(--f-display); font-variant-numeric: tabular-nums; direction:ltr; min-width: 120px; text-align:center; }
  /* focus setup */
  .pg-fh { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s4) var(--s5); display:flex; align-items:center; gap: var(--s4); position:relative; overflow:hidden; background: linear-gradient(150deg, var(--pri-soft), var(--surface) 80%); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pg-fh p { flex:1; min-width:0; }
  .pg-dur { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .pg-dur button { border-radius: var(--r-md); border:1.5px solid var(--line-2); background: var(--surface); padding: var(--s3) var(--s2) var(--s3); display:flex; flex-direction:column; align-items:center; gap: 6px; transition: transform var(--d-md) var(--e-spring2), border-color var(--d-sm), background var(--d-sm); box-shadow: var(--hl), var(--e1); }
  .pg-dur button .ring b { font: 600 1.15rem/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pg-dur button small { font-size: var(--t-micro); color: var(--ink-2); font-weight:500; text-align:center; line-height:1.3; }
  .pg-dur button[aria-pressed=true] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri), var(--e1); }
  .pg-dur button:active { transform: scale(.96); }
  /* focus: immersive */
  .scr.pg-imm { --ink:#EEF3F1; --ink-2: rgba(238,243,241,.72); --ink-3: rgba(238,243,241,.5); background: radial-gradient(120% 70% at 50% 38%, var(--imm-2) 0%, var(--imm) 70%); color: var(--ink); overflow:hidden; }
  [data-stage=g9] .scr.pg-imm { --imm:#08110E; --imm-2:#123A31; --imm-acc:#52D1B3; }
  [data-stage=bac] .scr.pg-imm { --imm:#070A15; --imm-2:#1C2357; --imm-acc:#A5AFFF; }
  .pg-imm .ibtn { color: var(--ink); } .pg-imm .ibtn:hover { background: rgba(255,255,255,.08); }
  .pg-run { flex:1; display:flex; flex-direction:column; align-items:center; justify-content:center; gap: var(--s5); padding: 0 var(--gutter); text-align:center; position:relative; z-index:1; }
  .pg-imm .focus-dial .trk { stroke: rgba(255,255,255,.1); fill:none; }
  .pg-imm .focus-dial .val { stroke: var(--imm-acc); fill:none; stroke-linecap:round; transition: stroke-dasharray 1s linear; filter: drop-shadow(0 0 6px color-mix(in srgb, var(--imm-acc) 60%, transparent)); }
  .pg-imm .focus-dial .construct line, .pg-imm .focus-dial .construct circle { stroke: var(--imm-acc); }
  .pg-imm .focus-dial .construct .on { opacity: .32; }
  .pg-imm .focus-dial .knob { fill: var(--imm-acc); filter: drop-shadow(0 0 6px var(--imm-acc)); }
  .pg-aura { position:absolute; inset: 10px; border-radius: 50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--imm-acc) 26%, transparent) 0%, color-mix(in srgb, var(--imm-acc) 8%, transparent) 62%, transparent 100%); animation: pg-aura 8s ease-in-out infinite; }
  @keyframes pg-aura { 0%,100% { transform: scale(.9); opacity: .55 } 45%,55% { transform: scale(1.06); opacity: 1 } }
  .pg-imm.paused .pg-aura { animation-play-state: paused; opacity: .35; }
  .pg-imm.paused .focus-dial .time { animation: pulse 1.6s var(--e-std) infinite; opacity:.7; }
  .pg-imm .topic { display:inline-flex; align-items:center; gap:6px; padding: 6px 12px; border-radius: var(--r-full); background: rgba(255,255,255,.08); border: 1px solid rgba(255,255,255,.1); font-size: var(--t-label-s); font-weight:600; }
  .pg-buddy { display:flex; align-items:center; gap: var(--s3); max-width: 330px; text-align:start; }
  .pg-buddy .av { width: 58px; height: 58px; border-radius: 50%; background: rgba(255,255,255,.07); border: 1px solid rgba(255,255,255,.1); display:grid; place-items:end center; overflow:hidden; flex:none; }
  .pg-buddy p { color: var(--ink-2); font-size: var(--t-body-s); line-height:1.55; }
  .pg-motes { position:absolute; inset:0; pointer-events:none; overflow:hidden; z-index:0; }
  .pg-motes i { position:absolute; bottom: -10px; width: 4px; height: 4px; border-radius:50%; background: var(--imm-acc); opacity: 0; animation: pg-mote 16s linear infinite; }
  .pg-motes i:nth-child(1) { left: 12%; animation-delay: 0s; } .pg-motes i:nth-child(2) { left: 28%; animation-delay: 5s; width:3px; height:3px; } .pg-motes i:nth-child(3) { left: 46%; animation-delay: 9s; }
  .pg-motes i:nth-child(4) { left: 63%; animation-delay: 2.5s; width:3px; height:3px; } .pg-motes i:nth-child(5) { left: 78%; animation-delay: 7s; } .pg-motes i:nth-child(6) { left: 90%; animation-delay: 12s; width:3px; height:3px; }
  @keyframes pg-mote { 0% { transform: translateY(0); opacity: 0 } 12% { opacity: .45 } 80% { opacity: .2 } 100% { transform: translateY(-110vh); opacity: 0 } }
  .pg-imm.paused .pg-motes i { animation-play-state: paused; }
  .pg-ctl { display:flex; align-items:center; justify-content:center; gap: var(--s6); padding-bottom: calc(var(--inset-bottom) + var(--s6)); position:relative; z-index:1; }
  .pg-ctl .main { width: 76px; height: 76px; border-radius: 50%; background: radial-gradient(circle at 35% 30%, color-mix(in srgb, var(--imm-acc) 70%, #fff), var(--imm-acc) 65%); color: #08110E; display:grid; place-items:center; transition: transform var(--d-sm) var(--e-spring); box-shadow: 0 0 0 8px color-mix(in srgb, var(--imm-acc) 14%, transparent), 0 14px 28px -10px color-mix(in srgb, var(--imm-acc) 70%, transparent); }
  .pg-ctl .main:active { transform: scale(.93); }
  .pg-ctl .side { width:56px; height:56px; border-radius:50%; background: rgba(255,255,255,.08); border: 1px solid rgba(255,255,255,.1); display:grid; place-items:center; color: var(--ink); }
  .pg-ctl .lbl { font-size: var(--t-micro); color: var(--ink-2); margin-top: 6px; display:block; }
  .pg-quiet { font-size: var(--t-micro); color: var(--ink-3); display:flex; align-items:center; gap:6px; }
  @media (max-height: 700px) { .pg-imm .focus-dial { width: 212px; height: 212px; } .pg-run { gap: var(--s4); } .pg-ctl { padding-bottom: calc(var(--inset-bottom) + var(--s4)); } }
  /* focus: break */
  .scr.pg-calm { background: radial-gradient(130% 60% at 50% 32%, var(--pri-soft) 0%, var(--bg) 72%); }
  .pg-brk { display:flex; flex-direction:column; justify-content:center; gap: var(--s5); text-align:center; padding-bottom:0; }
  .pg-breath { width: 220px; height: 220px; margin: 0 auto; position:relative; display:grid; place-items:center; }
  .pg-breath i { position:absolute; inset:0; border-radius: 50%; background: radial-gradient(closest-side, var(--pri-cont), var(--pri-soft)); animation: pg-breathe 8s var(--e-std) infinite; }
  .pg-breath i:nth-child(2) { inset: 26px; background: radial-gradient(closest-side, var(--surface), var(--pri-cont)); animation-delay: .4s; }
  .pg-breath .ch-in { position:relative; width: 150px; height: 150px; border-radius: 50%; overflow:hidden; display:grid; place-items:end center; }
  @keyframes pg-breathe { 0%,100% { transform: scale(.82) } 45% { transform: scale(1) } 55% { transform: scale(1) } }
  .pg-bt { display:flex; flex-direction:column; align-items:center; gap: 6px; }
  .pg-bt b { font: 500 2.25rem/1 var(--f-display); font-variant-numeric: tabular-nums; direction:ltr; }
  .pg-cue { position:relative; height: 20px; min-width: 140px; font-size: var(--t-label-s); font-weight:600; color: var(--pri); }
  .pg-cue span { position:absolute; inset:0; animation: pg-cue-in 8s var(--e-std) infinite; }
  .pg-cue span.out { animation-name: pg-cue-out; }
  @keyframes pg-cue-in { 0%,40% { opacity: 1 } 50%,92% { opacity: 0 } 100% { opacity: 1 } }
  @keyframes pg-cue-out { 0%,42% { opacity: 0 } 52%,90% { opacity: 1 } 100% { opacity: 0 } }
  /* focus: done */
  .pg-done { position:relative; width: 200px; height: 170px; display:grid; place-items:end center; margin: 0 auto; }
  .pg-done::before { content:''; position:absolute; inset: 0 10px -6px; border-radius: 50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 24%, transparent), transparent); animation: halo 3.2s var(--e-std) infinite; }
  .pg-done > * { position:relative; }
  .pg-done .badge-art { position:absolute; top: 0; inset-inline-end: 6px; animation: pop var(--d-xl) var(--e-spring2) .25s both; }
  .pg-done .main-art { animation: pop var(--d-xl) var(--e-spring2) both; }
  .pg-done.solo { place-items:center; }
  [data-motion=reduced] .pg-breath i, [data-motion=reduced] .pg-aura, [data-motion=reduced] .pg-motes, [data-motion=reduced] .pg-cue span.out, [data-motion=reduced] .pg-done::before { animation: none !important; }
  [data-motion=reduced] .pg-motes, [data-motion=reduced] .pg-cue span.out { display:none; }
  [data-motion=reduced] .pg-cue span.in { animation: none; }
  @media (prefers-reduced-motion: reduce) { .pg-breath i, .pg-aura, .pg-motes i, .pg-cue span, .pg-done::before, .pg-sd .val, .pg-hero .bar > i, .pg-phases i u { animation: none !important; } .pg-cue span.out { display:none; } }
  `);

  /* ═══════════ plan fixtures ═══════════ */
  const WEEK_G9 = [
    { done: 1, items: [['book', A('الأعداد العادية والعشرية', 'Rationals & decimals'), 12, 1], ['refresh', A('مراجعة 6 بطاقات', 'Review 6 cards'), 6, 1]] },
    { done: 1, items: [['book', A('القاسم المشترك الأكبر', 'Greatest common divisor'), 15, 1], ['clipcheck', A('اختبار قصير', 'Quiz'), 10, 1]] },
    { done: 1, items: [['refresh', A('مراجعة: القواسم', 'Review: divisors'), 12, 1]] },
    { today: 1, items: [['book', A('كسور مختزلة', 'Reduced fractions'), 8, 1], ['wrench', A('إصلاح خطأين', 'Fix two mistakes'), 5, 1], ['game', A('سباق خط الأعداد', 'Number-line race'), 5, 0]] },
    { items: [['book', A('كسور مختزلة: تدريب', 'Reduced fractions: practice'), 10, 0], ['refresh', A('مراجعة مستحقة', 'Due review'), 5, 0]] },
    { items: [['book', A('مقارنة الكسور', 'Comparing fractions'), 10, 0], ['clipcheck', A('اختبار قصير', 'Quiz'), 8, 0]] },
    { rest: 1, items: [] },
  ];
  const WEEK_BAC = [
    { done: 1, items: [['book', A('نهاية تابع عند عدد حقيقي', 'Limit at a real number'), 35, 1], ['refresh', A('مراجعة 14 بطاقة', 'Review 14 cards'), 17, 1]] },
    { done: 1, items: [['wrench', A('إصلاح: إشارة المشتق', 'Fix: sign of the derivative'), 15, 1], ['refresh', A('مراجعة 18 بطاقة', 'Review 18 cards'), 25, 1]] },
    { done: 1, items: [['timer', A('امتحان تجريبي 2 · الجزء الأول', 'Mock exam 2 · part 1'), 65, 1]] },
    { today: 1, items: [['book', A('إزالة عدم التعيين 0/0', 'Removing 0/0'), 20, 1], ['refresh', A('مراجعة 12 بطاقة', 'Review 12 cards'), 18, 1], ['book', A('مبرهنات المقارنة', 'Comparison theorems'), 10, 0]] },
    { rest: 1, items: [] },
    { items: [['book', A('قواعد الاشتقاق', 'Derivative rules'), 30, 0], ['wrench', A('محطة إصلاح', 'Fix station'), 15, 0]] },
    { rest: 1, items: [] },
  ];
  /* the reference week runs Sat 5 – Fri 11 December; today is Tue 8 */
  const DATES = [5, 6, 7, 8, 9, 10, 11];
  const TONE = { book: '', refresh: 'hint', wrench: 'acc', game: 'gem', clipcheck: 'ok', timer: 'gold', notebook: 'mute' };
  EM.st.planGoal = EM.st.planGoal || {
    g9: { min: 15, days: [1, 1, 1, 1, 1, 1, 0], remind: true },
    bac: { min: 45, days: [1, 1, 1, 1, 0, 1, 0], remind: true },
  };
  EM.st.planDay = EM.st.planDay || {};
  const goal = () => EM.st.planGoal[EM.st.stage];
  const weekMin = () => D().week.minutes[EM.st.stage].reduce((a, b) => a + b, 0);
  const WEEK = () => (EM.isBac() ? WEEK_BAC : WEEK_G9);
  const selDay = () => EM.st.planDay[EM.st.stage] ?? D().week.today;
  const STAR_ART = `<svg viewBox="0 0 100 100" width="84" height="84" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="3" opacity=".5"><rect x="20" y="20" width="60" height="60" rx="6"/><rect x="20" y="20" width="60" height="60" rx="6" transform="rotate(45 50 50)"/><circle cx="50" cy="50" r="14"/></g></svg>`;

  /** the week strip: one button per day, with a ring for planned minutes done */
  function strip(W) {
    const sel = selDay(), mins = D().week.minutes[EM.st.stage], days = D().week.days;
    return `<div class="pg-strip" role="tablist" aria-label="${t('أيام الأسبوع', 'The week')}">${W.map((d, i) => {
      const plan = d.items.reduce((a, x) => a + x[2], 0), done = mins[i] || 0;
      const f = d.rest || !plan ? 0 : Math.min(1, done / plan);
      const cls = d.rest ? 'rest' : d.today ? 'today' : d.done ? 'done full' : 'later';
      const r = 17, c = 2 * Math.PI * r;
      const inner = d.rest ? ic('leaf', 's16') : d.done ? ic('check', 's16') : `<span class="num">${DATES[i]}</span>`;
      return `<button class="pg-sd ${cls}" role="tab" data-act="pday" data-v="${i}" aria-selected="${i === sel}" aria-label="${EM.esc(T(days[i]))} ${DATES[i]}"><small>${T(days[i])}</small><span class="dot"><svg viewBox="0 0 38 38" aria-hidden="true"><circle cx="19" cy="19" r="${r}" class="trk"/>${f && !d.done ? `<circle cx="19" cy="19" r="${r}" class="val" stroke-dasharray="${(f * c).toFixed(1)} ${c.toFixed(1)}" transform="rotate(-90 19 19)"/>` : ''}</svg><b>${inner}</b></span><em>${d.rest ? '·' : `${done}′`}</em></button>`;
    }).join('')}</div>`;
  }
  /** the selected day: its tasks, with progress for today */
  function dayCard(i) {
    const W = WEEK(), d = W[i], days = D().week.days;
    const plan = d.items.reduce((a, x) => a + x[2], 0), doneMin = D().week.minutes[EM.st.stage][i] || 0;
    const nDone = d.items.filter((x) => x[3]).length;
    const when = `${T(days[i])} ${DATES[i]} ${t('كانون الأول', 'Dec')}`;
    if (d.rest) {
      const av = ui.cmp('rest', { size: 72, crop: 'bust' });
      return `<div class="card rest"><div class="pg-dc-rest">${av ? `<span class="av">${av}</span>` : fbt('leaf', 64)}<div class="grow"><span class="overline">${when}</span><b class="t-h3" style="display:block;margin-top:2px">${t('يوم راحة', 'Rest day')}</b><p class="t-micro c2 mt1">${t('لا مهام اليوم. الراحة جزء من الخطة.', 'Nothing planned. Rest is part of the plan.')}</p></div></div></div>`;
    }
    const title = d.today ? t('اليوم', 'Today') : d.done ? t('مكتمل', 'Done') : t('مخطط', 'Planned');
    const tag = d.today ? `<span class="tag pri"><span class="num" dir="ltr">${doneMin}/${plan}</span> ${t('دقيقة', 'min')}</span>` : d.done ? `<span class="tag ok">${ic('check')}<span class="num" dir="ltr">${doneMin}</span> ${t('دقيقة', 'min')}</span>` : `<span class="tag"><span class="num" dir="ltr">${plan}</span> ${t('دقيقة', 'min')}</span>`;
    const prog = d.today ? `<div class="pg-dc-p">${ui.bar(Math.min(1, doneMin / plan))}<span>${t(`${nDone} من ${d.items.length} مهام`, `${nDone} of ${d.items.length} tasks`)}</span></div>` : '';
    const items = d.items.map((x) => `<div class="pg-it${x[3] ? ' ok' : ''}"><span class="itile ${TONE[x[0]] || ''}">${ic(x[0], 's18')}</span><span class="tx">${T(x[1])}</span><span class="pg-min" dir="ltr">${x[2]}′</span><span class="ck">${ic('check', 's16')}</span></div>`).join('');
    const cta = d.today ? `<div class="mt3">${ui.btn(t('تابع خطة اليوم', "Continue today's plan"), { block: true, icon: 'play', go: 'lesson', p: { sid: EM.isBac() ? 'b5' : 'g7' } })}</div>` : '';
    return `<div class="card${d.today ? ' today' : ''}"><div class="pg-dc-h"><div><span class="overline">${when}</span><b class="t-h3">${title}</b></div>${tag}</div>${prog}<div class="pg-tasks">${items}</div>${cta}</div>`;
  }
  const weekBlock = (head, link) => `<div class="pg-wkh"><h2>${head}</h2>${link || `<small dir="ltr">5 – 11 ${t('كانون الأول', 'Dec')}</small>`}</div>${strip(WEEK())}<div class="pg-dcard" data-dcard>${dayCard(selDay())}</div>`;

  /* ═══════════ plan ═══════════ */
  EM.reg({
    id: 'plan', sec: 'plan', ar: 'الخطة', en: 'Plan', tab: 'me', spec: 'SCR-PLN-01 · PLN-02',
    states: ['default', 'loading', 'empty'],
    render(p, c) {
      const title = EM.isBac() ? t('خطة الاستعداد', 'Exam plan') : t('خطة الأسبوع', 'This week');
      if (c.state === 'loading') return ui.page({ title, body: ui.skel('cards') });
      if (c.state === 'empty') return ui.page({ title, body: ui.empty({ art: `<div class="art art-hero">${ILL('plan', { size: 132 }, ui.cmp('think', { size: 104, force: true }))}</div>`, title: t('لنضع خطة تناسبك', "Let's make a plan that fits you"), body: t('اختر كم دقيقة في اليوم وأي أيام تدرس فيها. الخطة تتكيف وحدها إن فاتك يوم.', 'Choose your daily minutes and study days. The plan adapts on its own if you miss a day.'), btn: { label: t('ضع خطتي', 'Set my plan'), go: 'goal-edit', icon: 'edit' } }) });
      return EM.isBac() ? planBac(title) : planG9(title);
    },
    acts: {
      pday(el) {
        const i = +el.dataset.v; EM.st.planDay[EM.st.stage] = i;
        const scr = el.closest('.scr'); scr.querySelectorAll('.pg-sd').forEach((b) => b.setAttribute('aria-selected', String(b === el)));
        const box = scr.querySelector('[data-dcard]'); if (!box) return;
        box.innerHTML = dayCard(i); box.classList.remove('swap'); void box.offsetWidth; box.classList.add('swap');
      },
    },
  });

  function planG9(title) {
    const g = goal(), wk = weekMin(), nd = g.days.filter(Boolean).length, target = g.min * nd, left = Math.max(0, target - wk);
    const cmp = ui.cmp(wk >= target ? 'celebrate' : 'study', { size: 96, crop: 'half' });
    const body = `<section class="pg-hero"><div class="tx"><span class="overline">${t('هدف الأسبوع', 'Weekly goal')}</span>
        <div class="big"><b>${wk}</b><span dir="ltr">/ ${target}</span></div>
        <b class="t-label" style="display:block;margin-top:4px">${t(`${wk} من ${target} دقيقة هذا الأسبوع`, `${wk} of ${target} minutes this week`)}</b>
        <p class="t-micro c2 mt1">${t(`${g.min} دقيقة يوميًا · ${nd} أيام دراسة`, `${g.min} min a day · ${nd} study days`)}</p>
        ${ui.bar(Math.min(1, wk / target))}<p class="t-micro mt2 cp" style="font-weight:600">${left ? t(`بقيت ${left} دقيقة لتبلغ هدف الأسبوع`, `${left} minutes to reach this week's goal`) : t('بلغت هدف الأسبوع', "You reached this week's goal")}</p></div>
        ${cmp ? `<div class="cmpbox">${cmp}</div>` : ''}</section>
      <div class="pad mt3 row gap2">${ui.btn(t('جلسة تركيز', 'Focus session'), { kind: 'ton', icon: 'focus', go: 'focus', cls: 'grow' })}${ui.btn(t('عدّل الهدف', 'Edit goal'), { kind: 'out', icon: 'sliders', go: 'goal-edit', cls: 'grow' })}</div>
      ${weekBlock(t('أيام الأسبوع', 'The week'))}
      <div class="pad mt4">${ui.banner('info', t('إن فاتك يوم، تنتقل مهامه إلى الأيام التالية دون أن يتضاعف الحمل. درع السلسلة يحمي يومًا واحدًا.', 'If you miss a day, its tasks move to the next days without piling up. A streak shield protects one day.'), 'hint')}</div>`;
    return ui.page({ title, large: true, sub: t('خطة مقترحة من مسارك، تتغير كلما تقدمت.', 'Suggested from your path; it changes as you progress.'), acts: [{ icon: 'edit', go: 'goal-edit', label: t('عدّل الهدف', 'Edit goal') }], body });
  }

  function planBac(title) {
    const me = EM.me();
    const ph = [[A('إكمال المنهج', 'Cover the syllabus'), 82, A('حتى 28 شباط', 'to 28 Feb')], [A('التثبيت والمراجعة', 'Consolidate'), 56, A('آذار ونيسان', 'Mar – Apr')], [A('امتحانات تجريبية', 'Mock exams'), 25, A('حتى الامتحان', 'to the exam')]];
    const pri = [
      [A('الاشتقاق', 'Derivatives'), 18, 31, A('يفتح اللوغاريتم والتكامل', 'Unlocks logarithm and integration')],
      [A('التابع اللوغاريتمي النيبري', 'Natural logarithm'), 14, 10, A('بعد الاشتقاق', 'After derivatives')],
      [A('التكامل والتوابع الأصلية', 'Integration'), 14, 0, A('بعد الاشتقاق', 'After derivatives')],
      [A('الأعداد العقدية', 'Complex numbers'), 10, 20, A('مستقل · مناسب لأيام التعب', 'Independent · good for tired days')],
    ];
    const body = `<section class="pg-cd">
        <div class="cd-top"><div class="tx"><span class="overline">${t('على امتحان البكالوريا', 'Until the Baccalaureate')}</span>
          <div class="big mt1">${me.examDays}</div><small>${t('يومًا', 'days')} · ${T(me.examDate)}</small></div>
          <span class="cd-art">${ILL('hourglass', { size: 88 }, STAR_ART)}</span></div>
        <button class="ready" data-go="mastery">${ui.ring(me.readiness / 100, { size: 52, sw: 5, inner: `<b class="num" style="font-size:13px">${me.readiness}%</b>` })}<span class="tx"><b>${t('الجاهزية التقديرية', 'Estimated readiness')}</b><span class="tag">${ic('trendup')}${EM.sgn(me.readinessDelta, '%')} ${t('هذا الأسبوع', 'this week')}</span></span>${ic('chevF', 's20')}</button>
        <div class="pg-phases">${ph.map((x, i) => `<i style="flex:${x[1]}">${i === 0 ? '<u style="width:100%"></u>' : ''}</i>`).join('')}</div>
        <div class="pg-phl">${ph.map((x, i) => `<span class="${i === 0 ? 'on' : ''}" style="flex:1">${T(x[0])}<br><span style="font-weight:500">${T(x[2])}</span></span>`).join('')}</div>
      </section>
      <div class="pad mt3 row gap2">${ui.btn(t('عدّل الخطة', 'Edit plan'), { kind: 'out', icon: 'sliders', go: 'goal-edit', cls: 'grow' })}${ui.btn(t('تاريخ الامتحان', 'Exam date'), { kind: 'out', icon: 'calendar', go: 'edit-exam-date', cls: 'grow' })}</div>
      ${ui.sec(t('الأولوية حسب وزن الامتحان', 'Priority by exam weight'), { link: t('الخريطة', 'Map'), go: 'skillmap' })}
      <div class="pad"><div class="card" style="padding:0">${pri.map((x, i) => `<div class="pg-pri"><span class="k">${i + 1}</span><div class="grow"><b class="t-label">${T(x[0])}</b><div class="row gap2 mt1"><div class="grow">${ui.bar(x[2] / 100, 'thin')}</div><span class="w">${x[2]}%</span></div><small class="t-micro c2" style="display:block;margin-top:4px">${T(x[3])}</small></div><span class="wt">${t('وزن', 'wt')} ${x[1]}</span></div>`).join('')}</div>
      <p class="t-micro c3 mt2">${t('الأوزان تقديرية حتى يُعتمد توزيع العلامات (D-011).', 'Weights are estimates until the mark split is confirmed (D-011).')}</p></div>
      ${weekBlock(t('جلسات هذا الأسبوع', "This week's sessions"), `<button class="link" data-go="focus">${t('تركيز', 'Focus')}</button>`)}
      <div class="pad mt4">${ui.banner('info', t('الخطة محسوبة للخلف من تاريخ الامتحان. إن فاتتك جلسة، يُعاد توزيعها على الأسبوع دون عقوبة.', 'The plan is worked backwards from the exam date. A missed session is redistributed across the week, with no penalty.'), 'hint')}</div>`;
    return ui.page({ title, large: true, sub: t(`${me.rhythm[0]} من ${me.rhythm[1]} أيام هذا الأسبوع · ${weekMin()} دقيقة`, `${me.rhythm[0]} of ${me.rhythm[1]} days this week · ${weekMin()} min`), body });
  }

  /* ═══════════ goal-edit ═══════════ */
  let draft = null;
  EM.reg({
    id: 'goal-edit', sec: 'plan', ar: 'تعديل الهدف', en: 'Edit goal', tab: 'me', spec: 'SCR-PLN-03',
    render() {
      if (!draft || draft.stage !== EM.st.stage) draft = Object.assign({ stage: EM.st.stage, time: EM.st.reminder || '17:30' }, JSON.parse(JSON.stringify(goal())));
      const opts = EM.isBac() ? [30, 45, 60, 90] : [10, 15, 20, 30];
      const days = draft.days.filter(Boolean).length;
      const body = `<div class="pg-ge"><span class="art-hero">${ILL('target', { size: 84 }, fbt('target', 72))}</span><div class="grow"><span class="overline">${t('هدفك', 'Your goal')}</span><b class="v"><span class="num">${draft.min}</span> ${t('د', 'min')} × <span class="num">${days}</span> ${t('أيام', 'days')}</b><p class="t-micro c2">${t(`نحو ${days * draft.min} دقيقة في الأسبوع`, `About ${days * draft.min} minutes a week`)}</p></div></div>
        ${ui.sec(t('دقائق في اليوم', 'Minutes a day'))}
        <div class="pad"><div class="pg-mins" role="group">${opts.map((m) => `<button data-act="min" data-v="${m}" aria-pressed="${draft.min === m}"><b>${m}</b><small>${t('دقيقة', 'min')}</small><i><u style="width:${Math.round((m / opts[opts.length - 1]) * 100)}%"></u></i></button>`).join('')}</div>
        <p class="t-micro c2 mt2">${EM.isBac() ? t('45 دقيقة يوميًا تكفي لإكمال المنهج قبل آذار حسب خطتك الحالية.', '45 minutes a day finishes the syllabus before March on your current plan.') : t('15 دقيقة تكفي لمحطة ومراجعة قصيرة.', '15 minutes fits a station and a short review.')}</p></div>
        ${ui.sec(t('أيام الدراسة', 'Study days'))}
        <div class="pad"><div class="pg-dsel">${D().week.days.map((d, i) => `<button data-act="day" data-v="${i}" aria-pressed="${!!draft.days[i]}">${ic('check')}<span>${T(d)}</span></button>`).join('')}</div>
        <p class="t-micro c2 mt2">${t(`${days} أيام · نحو ${days * draft.min} دقيقة في الأسبوع`, `${days} days · about ${days * draft.min} minutes a week`)}</p></div>
        ${ui.sec(t('التذكير', 'Reminder'))}
        <div class="list">${ui.li({ icon: 'bell', title: t('ذكّرني بالدراسة', 'Remind me to study'), sub: t('إشعار واحد في أيام الدراسة فقط', 'One notification, study days only'), end: ui.sw(draft.remind, 'remind', t('التذكير', 'Reminder')), chev: false })}</div>
        ${draft.remind ? `<div class="pad mt2"><div class="card pg-time">${ui.ibtn('minus', { cls: 'filled', act: 'time', data: { d: '-30' }, label: t('أبكر', 'Earlier') })}<b>${draft.time}</b>${ui.ibtn('plus', { cls: 'filled', act: 'time', data: { d: '30' }, label: t('أبعد', 'Later') })}</div></div>` : ''}
        ${EM.isBac() ? `${ui.sec(t('الامتحان', 'Exam'))}<div class="list">${ui.li({ icon: 'calendar', title: t('تاريخ الامتحان', 'Exam date'), sub: T(EM.me().examDate), go: 'edit-exam-date' })}</div>` : ''}
        <p class="pad t-micro c3 mt4">${t('يمكنك تغيير هذا متى شئت. لا يُرسل شيء خارج جهازك.', 'Change this any time. Nothing leaves your device.')}</p>`;
      return ui.page({ title: t('هدف الدراسة', 'Study goal'), body, foot: ui.btn(t('احفظ', 'Save'), { block: true, size: 'lg', act: 'save' }) });
    },
    acts: {
      min(el) { draft.min = +el.dataset.v; EM.refresh(); },
      day(el) { const i = +el.dataset.v; draft.days[i] = draft.days[i] ? 0 : 1; if (!draft.days.some(Boolean)) draft.days[i] = 1; EM.refresh(); },
      remind() { draft.remind = !draft.remind; EM.refresh(); },
      time(el) { const [h, m] = draft.time.split(':').map(Number); let v = h * 60 + m + +el.dataset.d; v = (v + 1440) % 1440; draft.time = `${String(Math.floor(v / 60)).padStart(2, '0')}:${String(v % 60).padStart(2, '0')}`; EM.refresh(); },
      save() { EM.st.planGoal[EM.st.stage] = { min: draft.min, days: draft.days.slice(), remind: draft.remind }; EM.st.reminder = draft.time; draft = null; EM.back(); setTimeout(() => EM.toast(t('حُفظ الهدف. ستتكيف الخطة من الغد.', 'Goal saved. The plan adapts from tomorrow.'), { icon: 'check' }), 120); },
    },
  });

  /* ═══════════ focus: setup ═══════════ */
  const TOPICS = () => EM.isBac()
    ? [['book', A('إزالة عدم التعيين 0/0', 'Removing 0/0'), A('المحطة الحالية', 'Current station')], ['refresh', A('مراجعة 12 بطاقة', 'Review 12 cards'), A('مستحقة اليوم', 'Due today')], ['timer', A('تمرين امتحان', 'Exam exercise'), A('دون أدوات', 'No tools')], ['notebook', A('دراسة حرة', 'Free study'), A('من كتابك أو دفترك', 'From your book or notes')]]
    : [['book', A('كسور مختزلة', 'Reduced fractions'), A('المحطة الحالية', 'Current station')], ['refresh', A('مراجعة مستحقة', 'Due review'), A('5 بطاقات', '5 cards')], ['wrench', A('إصلاح أخطائي', 'Fix my mistakes'), A('خطآن', 'Two mistakes')], ['notebook', A('دراسة حرة', 'Free study'), A('من كتابك أو دفترك', 'From your book or notes')]];
  EM.st.focus = EM.st.focus || { min: 25, topic: 0, quiet: true, chime: true };
  EM.reg({
    id: 'focus', sec: 'plan', ar: 'جلسة تركيز', en: 'Focus session', tab: 'me', spec: 'SCR-FOC-01',
    render() {
      const F = EM.st.focus;
      const body = `<div class="pg-fh"><span class="art-hero">${ILL('hourglass', { size: 84 }, fbt('hourglass', 72))}</span><p class="t-body-s c2">${t('مؤقت هادئ بلا نقاط ولا سباق. تستطيع الإيقاف في أي لحظة، وتُحسب الدقائق التي درستها.', 'A calm timer with no points and no race. Stop any time; the minutes you studied still count.')}</p></div>
        ${ui.sec(t('المدة', 'Length'))}
        <div class="pg-dur">${[[15, A('قصيرة', 'Short')], [25, A('معتادة', 'Classic')], [45, A('عميقة', 'Deep')]].map(([m, l]) => `<button data-act="dur" data-v="${m}" aria-pressed="${F.min === m}">${ui.ring(m / 60, { size: 56, sw: 5, inner: `<b>${m}</b>` })}<small>${t('دقيقة', 'min')} · ${T(l)}</small></button>`).join('')}</div>
        <p class="pad t-micro c3 mt2">${t(`ثم استراحة ${F.min >= 45 ? 10 : 5} دقائق`, `Then a ${F.min >= 45 ? 10 : 5}-minute break`)}</p>
        ${ui.sec(t('ماذا ستدرس؟', 'What will you study?'))}
        <div class="list">${TOPICS().map((x, i) => ui.li({ icon: x[0], tile: i === F.topic ? '' : 'mute', title: T(x[1]), sub: T(x[2]), end: `<span class="radio${i === F.topic ? ' on' : ''}"></span>`, chev: false, act: 'topic', data: { v: i } })).join('')}</div>
        ${ui.sec(t('أثناء الجلسة', 'During the session'))}
        <div class="list">${ui.li({ icon: 'bell', title: t('إخفاء إشعارات التطبيق', 'Hold app notifications'), sub: t('تعود بعد الجلسة', 'They come back after'), end: ui.sw(F.quiet, 'quiet', t('إخفاء الإشعارات', 'Hold notifications')), chev: false })}${ui.li({ icon: 'sound', title: t('نغمة خفيفة عند الانتهاء', 'Soft chime at the end'), end: ui.sw(F.chime, 'chime', t('النغمة', 'Chime')), chev: false })}</div>`;
      return ui.page({ title: t('جلسة تركيز', 'Focus session'), body, foot: ui.btn(t(`ابدأ ${F.min} دقيقة`, `Start ${F.min} minutes`), { block: true, size: 'lg', icon: 'play', go: 'focus-run', p: { min: F.min } }) });
    },
    acts: {
      dur(el) { EM.st.focus.min = +el.dataset.v; EM.refresh(); },
      topic(el) { EM.st.focus.topic = +el.dataset.v; EM.refresh(); },
      quiet() { EM.st.focus.quiet = !EM.st.focus.quiet; EM.refresh(); },
      chime() { EM.st.focus.chime = !EM.st.focus.chime; EM.refresh(); },
    },
  });

  /* ═══════════ focus: running ═══════════ */
  const R = 108, C = 2 * Math.PI * R;
  const fmt = (s) => `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`;
  // the eight-point star is "constructed" one stroke at a time as the session advances (8 strokes + circle)
  const starLines = (() => {
    const sq = (rot) => { const pts = [[-70, -70], [70, -70], [70, 70], [-70, 70]].map(([x, y]) => { const a = (rot * Math.PI) / 180; return [124 + x * Math.cos(a) - y * Math.sin(a), 124 + x * Math.sin(a) + y * Math.cos(a)]; }); return pts.map((p, i) => [p, pts[(i + 1) % 4]]); };
    const a = sq(0), b = sq(45); return [a[0], b[0], a[1], b[1], a[2], b[2], a[3], b[3]];
  })();
  function dial(left, total) {
    const f = 1 - left / total; const on = Math.floor(f * 9 + 1e-6);
    const ang = -Math.PI / 2 + f * 2 * Math.PI; const kx = 124 + R * Math.cos(ang), ky = 124 + R * Math.sin(ang);
    return `<svg viewBox="0 0 248 248" aria-hidden="true"><circle cx="124" cy="124" r="${R}" class="trk" stroke-width="6"/><circle cx="124" cy="124" r="${R}" class="val" stroke-width="6" stroke-dasharray="${(f * C).toFixed(1)} ${C.toFixed(1)}" transform="rotate(-90 124 124)"/>
      <g class="construct">${starLines.map((l, i) => `<line x1="${l[0][0].toFixed(1)}" y1="${l[0][1].toFixed(1)}" x2="${l[1][0].toFixed(1)}" y2="${l[1][1].toFixed(1)}" class="${i < on ? 'on' : ''}"/>`).join('')}<circle cx="124" cy="124" r="99" class="${on >= 9 ? 'on' : ''}"/></g>
      <circle cx="${kx.toFixed(1)}" cy="${ky.toFixed(1)}" r="7" class="knob"/></svg>`;
  }
  EM.reg({
    id: 'focus-run', sec: 'plan', ar: 'جلسة تركيز جارية', en: 'Focus running', modal: true, dark: true, cls: 'pg-imm', spec: 'SCR-FOC-02',
    states: ['running', 'paused'],
    render(p, c) {
      const total = (p.min || EM.st.focus.min || 25) * 60;
      const left = p.left ?? Math.round(total * 0.74);
      const paused = c.state === 'paused';
      const tp = TOPICS()[EM.st.focus.topic || 0];
      const buddy = ui.cmp(paused ? 'rest' : 'focus', { size: 58, crop: 'bust' });
      return `<div class="pg-motes" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i><i></i></div>
        <div class="player-top" style="position:relative;z-index:1">${ui.ibtn('close', { act: 'stop', label: t('إنهاء الجلسة', 'End session') })}<span class="grow"></span>${EM.st.focus.quiet ? `<span class="pg-quiet">${ic('bell', 's16')}${t('الإشعارات مؤجلة', 'Notifications held')}</span>` : ''}<span style="width:12px"></span></div>
        <div class="pg-run">
          <span class="topic">${ic(tp[0], 's16')}${T(tp[1])}</span>
          <div class="focus-dial" data-dial><span class="pg-aura" aria-hidden="true"></span>${dial(left, total)}<div style="position:relative"><div class="time" data-time>${fmt(left)}</div><div class="lbl" data-lbl>${paused ? t('متوقفة مؤقتًا', 'Paused') : t('متبقٍ', 'remaining')}</div></div></div>
          <div class="pg-buddy">${buddy ? `<span class="av">${buddy}</span>` : ''}<p>${paused ? t('خذ نفَسًا. الجلسة تنتظرك.', 'Take a breath. The session will wait.') : t('النجمة تكتمل كلما تقدّمت. اترك الهاتف جانبًا ودوّن في دفترك.', 'The star completes as you go. Put the phone aside and work in your notebook.')}</p></div>
        </div>
        <div class="pg-ctl">
          <div style="text-align:center"><button class="side" data-act="stop" aria-label="${t('إنهاء', 'End')}">${ic('stop')}</button><span class="lbl">${t('إنهاء', 'End')}</span></div>
          <div style="text-align:center"><button class="main" data-act="toggle" aria-label="${paused ? t('استئناف', 'Resume') : t('إيقاف مؤقت', 'Pause')}">${ic(paused ? 'play' : 'pause', 's32')}</button><span class="lbl">${paused ? t('استئناف', 'Resume') : t('إيقاف مؤقت', 'Pause')}</span></div>
          <div style="text-align:center"><button class="side" data-act="skip" aria-label="${t('إلى الاستراحة', 'To the break')}">${ic('leaf')}</button><span class="lbl">${t('استراحة', 'Break')}</span></div>
        </div>`;
    },
    mount(root, p, c) {
      const total = (p.min || EM.st.focus.min || 25) * 60;
      const S = (EM.st.focusRun = { total, left: p.left ?? Math.round(total * 0.74), paused: c.state === 'paused' });
      root.classList.toggle('paused', S.paused);
      const tick = () => {
        if (S.paused) return;
        S.left = Math.max(0, S.left - 1);
        const d = root.querySelector('[data-dial] svg'); if (d) d.outerHTML = dial(S.left, S.total);
        const tm = root.querySelector('[data-time]'); if (tm) tm.textContent = fmt(S.left);
        if (S.left === 0) { clearInterval(iv); EM.go('focus-break', { min: total / 60 }, { replace: true, anim: 'tab' }); }
      };
      const iv = EM.st.static ? null : setInterval(tick, 1000);
      return () => clearInterval(iv);
    },
    acts: {
      toggle() { const S = EM.st.focusRun; S.paused = !S.paused; const cur = EM.cur(); cur.p = Object.assign({}, cur.p, { left: S.left }); EM.st.state = S.paused ? 'paused' : 'running'; EM.refresh(); },
      skip() { const S = EM.st.focusRun; EM.go('focus-break', { min: S.total / 60, done: Math.round((S.total - S.left) / 60) }, { replace: true, anim: 'tab' }); },
      stop() {
        const S = EM.st.focusRun; const done = Math.max(1, Math.round((S.total - S.left) / 60));
        EM.dialog({ icon: 'focus', title: t('تنهي الجلسة الآن؟', 'End the session now?'), body: t(`ستُحسب ${done} دقيقة درستها. لا شيء يضيع.`, `The ${done} minutes you studied will count. Nothing is lost.`), actions: [{ label: t('تابع الجلسة', 'Keep going') }, { label: t('أنهِ', 'End'), kind: 'pri', act: () => EM.go('focus-done', { done }, { replace: true, anim: 'tab' }) }] });
      },
    },
  });

  /* ═══════════ focus: break ═══════════ */
  EM.reg({
    id: 'focus-break', sec: 'plan', ar: 'استراحة قصيرة', en: 'Short break', modal: true, cls: 'pg-calm', spec: 'SCR-FOC-03',
    render(p) {
      const brk = (p.min || 25) >= 45 ? 10 : 5;
      const ch = ui.cmp('rest', { size: 132, crop: 'half' });
      return `<div class="player-top">${ui.ibtn('close', { act: 'end', label: t('إنهاء', 'End') })}</div>
        <div class="scr-body pg-brk">
          <div><span class="overline">${t('استراحة قصيرة', 'Short break')}</span><h1 class="t-h1 mt1">${t('أحسنت. أرِح عينيك', 'Well done. Rest your eyes')}</h1></div>
          <div class="pg-breath"><i></i><i></i><span class="ch-in">${ch || `<span style="align-self:center">${ILL('hourglass', { size: 96 }, fbt('leaf', 80))}</span>`}</span></div>
          <div class="pg-bt"><b data-bt>${fmt(brk * 60)}</b><span class="pg-cue" aria-hidden="true"><span class="in">${t('شهيق', 'Breathe in')}</span><span class="out">${t('زفير', 'Breathe out')}</span></span></div>
          <p class="t-body-s c2 pad" style="max-width:32ch;margin:0 auto">${t('تنفّس مع الدائرة: شهيق حين تكبر، زفير حين تصغر. انظر إلى شيء بعيد 20 ثانية.', 'Breathe with the circle: in as it grows, out as it shrinks. Look at something far away for 20 seconds.')}</p>
        </div>
        <div class="scr-foot" style="background:transparent"><div class="col gap2">${ui.btn(t('جلسة أخرى', 'Another session'), { block: true, size: 'lg', icon: 'play', go: 'focus-run', p: { min: p.min || 25, left: (p.min || 25) * 60 } })}${ui.btn(t('أنهيت لليوم', "I'm done for today"), { kind: 'txt', block: true, act: 'end' })}</div></div>`;
    },
    mount(root, p) {
      let s = ((p.min || 25) >= 45 ? 10 : 5) * 60;
      const iv = EM.st.static ? null : setInterval(() => { s = Math.max(0, s - 1); const b = root.querySelector('[data-bt]'); if (b) b.textContent = fmt(s); }, 1000);
      return () => clearInterval(iv);
    },
    acts: { end: () => { const p = EM.cur().p || {}; EM.go('focus-done', { done: p.done || p.min || 25 }, { replace: true, anim: 'tab' }); } },
  });

  /* ═══════════ focus: done ═══════════ */
  EM.reg({
    id: 'focus-done', sec: 'plan', ar: 'انتهت الجلسة', en: 'Session done', modal: true, cls: 'pg-calm', spec: 'SCR-FOC-04',
    render(p) {
      const done = p.done || 25; const me = EM.me(); const tp = TOPICS()[EM.st.focus.topic || 0]; const bac = EM.isBac();
      const medal = `<div class="medal"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" fill="var(--pri)"/><g fill="none" stroke="var(--on-pri)" stroke-width="1.6" opacity=".5"><rect x="26" y="26" width="48" height="48" rx="4"/><rect x="26" y="26" width="48" height="48" rx="4" transform="rotate(45 50 50)"/></g></svg><span style="position:relative;color:var(--on-pri)">${ic('focus', 's32')}</span></div>`;
      // G9: the character cheers beside an hourglass; BAC: a quiet medal
      const ch = bac ? '' : ui.cmp('success', { size: 128, crop: 'half' });
      const hero = ch
        ? `<div class="pg-done"><span class="main-art">${ch}</span><span class="badge-art">${ILL('hourglass', { size: 64 }, fbt('hourglass', 56))}</span></div>`
        : `<div class="pg-done solo"><span class="main-art">${ILL('medal', { size: 132 }, medal)}</span></div>`;
      const streak = bac
        ? `<div class="card row"><span class="itile">${ic('calendar')}</span><div class="grow"><b class="t-label">${t('الإيقاع الأسبوعي', 'Weekly rhythm')} ${n(`${me.rhythm[0]}/${me.rhythm[1]}`)}</b><p class="t-micro c2">${t('يوم دراسة محسوب. هذا كل ما يهم.', 'A study day counted. That is all that matters.')}</p></div></div>`
        : `<div class="card row"><span class="itile acc">${ic('flame')}</span><div class="grow"><b class="t-label">${t(`السلسلة محفوظة · ${me.streak} أيام`, `Streak kept · ${me.streak} days`)}</b><p class="t-micro c2">${t('الدقائق أُضيفت إلى هدف اليوم.', "Minutes added to today's goal.")}</p></div></div>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 8px)"><div class="celebrate">${hero}<h1 class="t-h1">${t(`${done} دقيقة تركيز`, `${done} focused minutes`)}</h1><p class="c2 t-body-s">${T(tp[1])}</p>
        ${ui.stat3([{ v: String(done), l: t('دقيقة', 'minutes'), icon: 'clock', cls: 'cp' }, { v: String(weekMin() + done), l: t('هذا الأسبوع', 'this week'), icon: 'chart', cls: 'cacc' }, { v: bac ? `${me.rhythm[0]}/${me.rhythm[1]}` : String(me.streak), l: bac ? t('أيام', 'days') : t('السلسلة', 'streak'), icon: bac ? 'calendar' : 'flame', cls: 'cgold' }])}</div>
        <div class="pad col gap3">${streak}<div class="card row"><span class="itile hint">${ic('edit')}</span><div class="grow"><b class="t-label">${t('ماذا أنجزت؟', 'What did you get done?')}</b><p class="t-micro c2">${t('سطر واحد يساعدك غدًا', 'One line helps you tomorrow')}</p></div>${ui.btn(t('دوّن', 'Note'), { kind: 'ton', size: 'sm', act: 'note' })}</div></div></div>
        <div class="scr-foot" style="background:transparent"><div class="col gap2">${ui.btn(t('عودة إلى الرئيسية', 'Back to home'), { block: true, size: 'lg', act: 'home' })}${ui.btn(t('جلسة أخرى', 'Another session'), { kind: 'txt', block: true, go: 'focus' })}</div></div>`;
    },
    mount() { setTimeout(() => ui.confetti(EM.isBac() ? 10 : 18), 200); },
    acts: {
      home: () => EM.reset('home', {}, 'down'),
      note: () => EM.toast(t('حُفظت الملاحظة في دفتر الجلسات', 'Note saved to your session log'), { icon: 'check' }),
    },
  });
})();
