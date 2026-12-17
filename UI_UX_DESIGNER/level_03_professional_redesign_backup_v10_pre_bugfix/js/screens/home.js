/* EN.MATH L3 · Home: G9 path ("مختبر الاكتشاف") and BAC readiness ("غرفة الاستعداد"), station sheet, units sheet,
   path as list, daily tasks, the skill mosaic and skill detail. SCR-HOME-01..07, PRG-03.
   Art: the student's own character (ui.cmp) lives in the G9 hero; BAC keeps it small (header avatar) and leads with
   readiness. Unit / object / reward illustrations come from EMA.ill (art-ill.js); every slot degrades to an icon. */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;

  /** illustration with a graceful fallback (icon tile) while the art file is missing */
  const ill = (name, size, o = {}) => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, Object.assign({ size }, o)) : o.fb ? `<span class="itile${o.fbCls ? ' ' + o.fbCls : ''}">${ic(o.fb)}</span>` : '');
  const unitArt = (stage, book, u) => (stage === 'bac' ? `u-bac-${u.n}` : `u-g9-${book.id === 'geo' ? 'geo' : 'alg'}-${u.n}`);
  const KIND_ILL = { LEARN: 'lightbulb', PRACTICE: 'pencil', CHALLENGE: 'rocket', FIX: 'magnifier', REVIEW: 'hourglass', QUIZ: 'quiz', UNIT_TEST: 'exam', GAME: 'gamepad', MILESTONE: 'trophy', MOCK_EXAM: 'exam' };
  const SK_ART = { g9: ['u-g9-alg-1', 'u-g9-alg-2', 'u-g9-alg-3', 'u-g9-geo-1'], bac: ['u-bac-1', 'u-bac-2', 'u-bac-3', 'u-bac-5', 'u-bac-7', 'u-bac-11'] };
  /** the unit shown on Home, with its book and progress (from the curriculum) */
  const pathUnit = (stage) => { const u = D().path[stage].unit; for (const b of D().curriculum[stage]) { const f = b.units.find((x) => x.n === u.n); if (f) return Object.assign({ book: b }, f, { ar: u.ar, en: u.en }); } return Object.assign({ book: { id: 'alg' }, p: 0 }, u); };

  EM.css(`
  .home-head { display:flex; align-items:center; gap:var(--s3); padding: calc(var(--inset-top) + 10px) var(--gutter) var(--s3); }
  .home-head .hi { flex:1; min-width:0; }
  .home-head .hi small { display:block; color:var(--ink-2); font-size:var(--t-label-s); font-weight:500; }
  .home-head .hi b { display:block; font: 600 var(--t-h2)/1.25 var(--f-display); white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
  .unit-pill { display:inline-flex; align-items:center; gap:var(--s2); min-height:44px; padding:0 14px 0 8px; border-radius:var(--r-full); background:var(--surface); border:1px solid var(--line); font-weight:600; font-size:var(--t-label-s); max-width:100%; }
  [dir=rtl] .unit-pill { padding:0 8px 0 14px; }
  .unit-pill .n { width:28px; height:28px; border-radius:50%; background:var(--pri-cont); color:var(--on-pri-cont); display:grid; place-items:center; font:700 12px var(--f-latin); flex:none; }
  .unit-pill span.t { white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
  .loop { display:flex; flex-wrap:wrap; gap:6px; align-items:center; }
  .loop span { font-size:var(--t-micro); font-weight:600; color:var(--ink-2); background:var(--surface-2); border-radius:8px; padding:5px 8px; }
  .loop i { width:10px; height:1.5px; background:var(--line-2); }
  .wk { display:grid; grid-template-columns:repeat(7,1fr); gap:6px; }
  .wk div { display:flex; flex-direction:column; align-items:center; gap:4px; font-size:var(--t-micro); color:var(--ink-3); font-weight:600; }
  .wk i { width:30px; height:30px; border-radius:50%; display:grid; place-items:center; background:var(--surface-2); color:var(--ink-3); }
  .wk i.on { background:var(--acc); color:var(--on-acc); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); } .wk i.today { box-shadow: 0 0 0 2px var(--ink); } .wk i.rest { background:transparent; border:1.5px dashed var(--line-2); }

  /* counters with 3D rewards */
  .hm-cnt { gap:4px; padding-inline: 6px 12px; box-shadow: var(--hl), var(--e1); }
  .hm-cnt .art { width:26px; height:26px; margin-block:-6px; }
  .hm-ava { width:44px; height:44px; border-radius:50%; flex:none; display:grid; place-items:center; overflow:hidden; background: radial-gradient(circle at 35% 30%, var(--surface), var(--pri-soft)); box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--pri) 30%, transparent), var(--e1); }
  .hm-ava .art { width:42px; height:42px; margin-top:4px; }

  /* G9 hero: the character behind a "desk", the unit art on it */
  .hm-hero { position:relative; margin: var(--s2) var(--gutter) 0; border-radius: var(--r-lg); color: var(--on-pri); isolation:isolate; box-shadow: 0 22px 40px -22px color-mix(in srgb, var(--pri) 85%, transparent); animation: fade-up var(--d-xl) var(--e-dec) both; }
  .hm-hero-bg { position:absolute; inset:0; border-radius:inherit; overflow:hidden; z-index:-1;
    background: radial-gradient(70% 90% at 12% 0%, rgb(255 255 255 / .14), transparent 60%), linear-gradient(155deg, color-mix(in srgb, var(--pri) 92%, #fff) 0%, var(--pri) 46%, color-mix(in srgb, var(--pri) 82%, #000) 100%); }
  [dir=rtl] .hm-hero-bg { background: radial-gradient(70% 90% at 88% 0%, rgb(255 255 255 / .14), transparent 60%), linear-gradient(205deg, color-mix(in srgb, var(--pri) 92%, #fff) 0%, var(--pri) 46%, color-mix(in srgb, var(--pri) 82%, #000) 100%); }
  .hm-hero-bg::before { content:''; position:absolute; inset:0; opacity:.09; background-image: var(--pattern); background-size: 56px 56px; }
  .hm-hero-bg::after { content:''; position:absolute; width:220px; height:220px; inset-inline-end:-40px; top:-30px; border-radius:50%; background: radial-gradient(closest-side, rgb(255 255 255 / .28), transparent); }
  .hm-hero-top { position:relative; min-height:150px; padding: var(--s5) var(--s5) var(--s4); padding-inline-end: 132px; }
  .hm-hero-top .overline { color: color-mix(in srgb, var(--on-pri) 78%, transparent); }
  .hm-hero-top h2 { font: 600 var(--t-h1)/1.25 var(--f-display); margin-top: 2px; text-wrap: balance; }
  .hm-hero-top p { color: color-mix(in srgb, var(--on-pri) 84%, transparent); font-size: var(--t-body-s); margin-top: 2px; }
  .hm-meta { display:flex; flex-wrap:wrap; gap:6px; margin-top: var(--s3); }
  .hm-chip { display:inline-flex; align-items:center; gap:4px; height:28px; padding-inline: 6px 10px; border-radius: var(--r-full); background: color-mix(in srgb, var(--on-pri) 15%, transparent); font: 600 var(--t-micro)/1 var(--f-body); white-space:nowrap; }
  .hm-chip .art { width:20px; height:20px; } .hm-chip .ico { width:16px; height:16px; }
  .hm-hero-art { position:absolute; bottom:0; inset-inline-end:-6px; width:150px; pointer-events:none; display:flex; justify-content:center; }
  .hm-hero-art .ch { width:188px; height:188px; flex:none; filter: drop-shadow(0 10px 12px rgb(0 0 0 / .18)); }
  .hm-hero-art .ill { flex:none; margin-bottom: 14px; }
  .hm-desk { position:relative; display:flex; align-items:center; gap: var(--s3); padding: 14px var(--s5) 16px; padding-inline-end: 96px; border-radius: 0 0 var(--r-lg) var(--r-lg); background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 74%, #000), color-mix(in srgb, var(--pri) 66%, #000)); box-shadow: inset 0 1px 0 rgb(255 255 255 / .22), inset 0 3px 0 rgb(0 0 0 / .08); }
  [data-theme=dark] .hm-desk { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 80%, #000), color-mix(in srgb, var(--pri) 72%, #000)); }
  .hm-desk .btn { background: var(--on-pri); color: var(--pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .12), 0 8px 16px -10px rgb(0 0 0 / .5); flex:none; }
  .hm-desk .bar { background: color-mix(in srgb, var(--on-pri) 24%, transparent); height:6px; }
  .hm-desk .bar > i { background: var(--acc); box-shadow: inset 0 1px 0 rgb(255 255 255 / .35); }
  .hm-desk .t-micro { color: color-mix(in srgb, var(--on-pri) 86%, transparent); margin-top:6px; }
  .hm-obj { position:absolute; inset-inline-end: 18px; bottom: 24px; width:72px; height:72px; display:grid; place-items:center; pointer-events:none; }
  .hm-obj .ill { filter: drop-shadow(0 8px 8px rgb(0 0 0 / .22)); }
  @media (max-width:359px) { .hm-hero-top { padding-inline-end: 112px; } .hm-hero-art { width:126px; inset-inline-end:0; } .hm-hero-art .ch { width:154px; height:154px; } .hm-desk { padding-inline-end: 80px; } .hm-obj { width:60px; inset-inline-end:12px; } .hm-obj .ill { width:60px; height:60px; } }

  /* daily quests strip */
  .hm-daily { margin: var(--s4) var(--gutter) 0; display:flex; gap:var(--s3); align-items:center; padding: var(--s3) var(--s3); padding-inline-start: var(--s4); border-radius:var(--r-md); background:var(--surface); border:1px solid var(--line); width:calc(100% - 2*var(--gutter)); text-align:start; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2); }
  .hm-daily:active { transform: scale(.985); }
  .hm-daily .qs { display:flex; gap:6px; margin-top:6px; }
  .hm-daily .qs i { height:6px; flex:1; border-radius:3px; background:var(--surface-3); }
  .hm-daily .qs i.on { background:var(--acc); }
  .hm-daily .gift { width:52px; height:52px; display:grid; place-items:center; flex:none; margin-block:-8px; }

  /* unit header: the gate of the journey (opens the units sheet) */
  .hm-unitrow { display:flex; align-items:center; gap: var(--s2); margin-top: var(--s6); }
  .hm-unit { flex:1; min-width:0; display:flex; align-items:center; gap: var(--s3); padding: 12px; padding-inline-start: 10px; border-radius: 24px; text-align:start; border:1px solid color-mix(in srgb, var(--zc) 22%, var(--line)); box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2);
    background: linear-gradient(120deg, color-mix(in srgb, var(--zc) 13%, var(--surface)) 0%, var(--surface) 62%); }
  [dir=rtl] .hm-unit { background: linear-gradient(240deg, color-mix(in srgb, var(--zc) 13%, var(--surface)) 0%, var(--surface) 62%); }
  .hm-unit:active { transform: scale(.985); }
  .hm-unit .art-slot { width:68px; height:68px; border-radius:20px; display:grid; place-items:center; flex:none; background: radial-gradient(circle at 40% 30%, var(--surface), color-mix(in srgb, var(--zc) 24%, var(--surface))); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--zc) 20%, transparent), 0 8px 16px -12px color-mix(in srgb, var(--zc) 80%, transparent); }
  .hm-unit .tx { flex:1; min-width:0; }
  .hm-unit .tx b { display:block; font: 600 var(--t-body-s)/1.35 var(--f-body); white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
  .hm-unit .pr { display:flex; align-items:center; gap: var(--s2); margin-top: 6px; }
  .hm-unit .pr .bar { flex:1; height:6px; }
  .hm-unit .pr span { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-2); }
  .hm-uc { display:flex; flex-wrap:wrap; gap:6px; margin-top:8px; }
  .hm-uchip { display:inline-flex; align-items:center; gap:4px; height:24px; padding:0 8px; border-radius: var(--r-full); background: color-mix(in srgb, var(--surface-2) 80%, transparent); font: 600 var(--t-micro)/1 var(--f-body); color: var(--ink-2); white-space:nowrap; }
  .hm-uchip .ico { width:14px; height:14px; }
  .hm-uchip.w { background: var(--acc-cont); color: var(--on-acc-cont); }
  .hm-unitrow .ibtn { background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }

  /* ── the journey: one soft ground per lesson, a winding trail (done filled, the rest dashed) ── */
  .hm-path { padding: var(--s1) 0 var(--s8); }
  .hm-zone { position:relative; margin: var(--s3) 8px 0; padding-bottom: var(--s2); border-radius: 28px;
    background: linear-gradient(180deg, color-mix(in srgb, var(--zc) 9%, var(--bg)) 0%, color-mix(in srgb, var(--zc) 3%, var(--bg)) 58%, color-mix(in srgb, var(--zc) 6%, var(--bg)) 100%);
    box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--zc) 14%, transparent); }
  .hm-zone::before { content:''; position:absolute; inset:0; border-radius:inherit; pointer-events:none; background: radial-gradient(80% 42% at 88% 0%, color-mix(in srgb, var(--zc) 14%, transparent), transparent 72%); }
  [dir=rtl] .hm-zone::before { background: radial-gradient(80% 42% at 12% 0%, color-mix(in srgb, var(--zc) 14%, transparent), transparent 72%); }
  .hm-zone.is-locked { background: linear-gradient(180deg, color-mix(in srgb, var(--zc) 6%, var(--bg)), color-mix(in srgb, var(--zc) 2%, var(--bg))); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--zc) 9%, transparent); }
  .hm-zone.is-locked::before { opacity:.45; }
  .is-bac .hm-zone { background: color-mix(in srgb, var(--zc) 5%, var(--bg)); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--zc) 12%, var(--line)); }
  .is-bac .hm-zone::before { display:none; }
  .hm-zh.path-sec { padding: 14px 12px 2px; gap: var(--s2); }
  .hm-zh .bdg { min-width:0; flex:0 1 auto; background: var(--surface); border-color: color-mix(in srgb, var(--zc) 18%, var(--line)); box-shadow: var(--hl), var(--e1); padding: 6px 14px; border-radius: 16px; }
  [dir=rtl] .hm-zh .bdg { padding: 6px 14px; }
  .hm-zh .zt { display:flex; flex-direction:column; min-width:0; }
  .hm-zh .zt .overline { line-height:1.25; }
  .hm-zh .zt b { font: 600 var(--t-label-s)/1.3 var(--f-body); }
  .hm-zh .zp { display:flex; flex-direction:column; align-items:center; gap:5px; flex:none; }
  .hm-zh .zp .mos { display:flex; gap:4px; }
  .hm-zh .zp .mos i { width:8px; height:8px; transform:rotate(45deg); border-radius:2px; background: color-mix(in srgb, var(--ink-3) 22%, transparent); }
  .hm-zh .zp .mos i.on { background: var(--pri); } .hm-zh .zp .mos i.gold { background: var(--gold); }
  .hm-zh .zp > span { font: 600 var(--t-micro)/1 var(--f-latin); color: var(--ink-2); }
  .hm-zh .rw { width:36px; height:36px; display:grid; place-items:center; flex:none; }
  .hm-zh .rw.todo .ill { filter: grayscale(.35); opacity:.75; }

  /* trail */
  .hm-path .path-svg .road { fill:none; stroke: color-mix(in srgb, var(--pri) 9%, transparent); stroke-width: 18; stroke-linecap: round; }
  .hm-path .path-svg .done { fill:none; stroke: var(--pri); stroke-width: 6; stroke-linecap: round; opacity: .92; }
  .hm-path .path-svg .shine { fill:none; stroke: rgb(255 255 255 / .38); stroke-width: 1.6; stroke-linecap: round; transform: translate(-1px, -1.5px); }
  [data-theme=dark] .hm-path .path-svg .shine { stroke: rgb(255 255 255 / .18); }
  .hm-path .path-svg .todo { fill:none; stroke: color-mix(in srgb, var(--ink-3) 46%, transparent); stroke-width: 3.5; stroke-linecap: round; stroke-dasharray: 7 10; }
  .hm-path .path-svg .comet { fill:none; stroke: rgb(255 255 255 / .95); stroke-width: 4; stroke-linecap: round; stroke-dasharray: .16 3; stroke-dashoffset: .16; filter: drop-shadow(0 0 4px var(--pri)); animation: hm-comet 1150ms var(--e-soft) 150ms forwards; }
  .is-bac .path-svg .done { stroke-width: 4; } .is-bac .path-svg .road { stroke-width: 12; } .is-bac .path-svg .shine { display:none; } .is-bac .path-svg .comet { stroke-width: 3; }
  @keyframes hm-comet { 0% { stroke-dashoffset: .16; opacity: 1 } 88% { stroke-dashoffset: -.84; opacity: 1 } 100% { stroke-dashoffset: -.84; opacity: 0 } }

  /* stations */
  .pn { position:relative; height:104px; z-index:2; }
  .pn.cur { height:160px; }
  .pn.sp { height:112px; } .pn.k-milestone { height:136px; }
  .pn-t { position:absolute; top:50%; left:var(--x); transform:translate(-50%,-50%); }
  .pn.cur .pn-t { top: calc(50% + 10px); }
  .hm-bob { position:relative; display:grid; place-items:center; }
  .pn-l { position:absolute; top:50%; transform:translateY(-50%); cursor:pointer; }
  .pn.cur .pn-l { top: calc(50% + 10px); }
  .pn-l.r { left:calc(var(--x) + var(--half) + 14px); right:12px; text-align:left; }
  .pn-l.l { right:calc(100% - var(--x) + var(--half) + 14px); left:12px; text-align:right; }
  .pn-l b { display:block; font:600 var(--t-body-s)/1.35 var(--f-body); }
  .pn-l small { display:block; color:var(--ink-3); font-size:var(--t-micro); font-weight:500; margin-top:2px; }
  .pn-l small em { font-style:normal; font-weight:700; color: var(--pri); }
  .pn.locked .pn-l b { color:var(--ink-2); font-weight:500; }
  .pn.cur .pn-l b { font-size:var(--t-body); }
  .pn .tile { cursor:pointer; }
  .pn button.tile { transition: transform var(--d-md) var(--e-spring2); }
  .pn button.tile:active { transform:scale(.93); transition-duration: 90ms; }
  .pn.is-open .tile, .pn.is-open .hm-sp { transform: translateY(-2px) scale(1.05); }
  .pn-cmp { position:absolute; top: calc(50% + 10px); transform:translateY(-60%); pointer-events:none; }
  .pn-cmp.r { left:calc(var(--x) + var(--half) + 6px); width: min(78px, calc(100% - var(--x) - var(--half) - 10px)); }
  .pn-cmp.l { right:calc(100% - var(--x) + var(--half) + 6px); width: min(78px, calc(var(--x) - var(--half) - 10px)); }
  .pn-cmp .ch { width:100%; height:auto; filter: drop-shadow(0 8px 8px rgb(0 0 0 / .14)); }
  .pn-deco { position:absolute; top:50%; transform:translateY(-50%); width:50px; height:50px; display:grid; place-items:center; pointer-events:none; opacity:.9; }
  .pn-deco.r { left:calc(var(--x) + var(--half) + 12px); } .pn-deco.l { right:calc(100% - var(--x) + var(--half) + 12px); }
  .pn-deco .ill { filter: drop-shadow(0 6px 6px rgb(0 0 0 / .12)); }
  /* the current station is alive: a speech bubble, a gentle bob, a pop when the path arrives */
  .hm-bub { position:absolute; bottom: calc(100% + 18px); left:50%; transform:translateX(-50%); padding: 7px 14px; border-radius: 14px; background: var(--surface); color: var(--pri); font: 700 var(--t-label-s)/1.15 var(--f-body); white-space:nowrap; pointer-events:none;
    box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--pri) 32%, transparent), 0 10px 18px -10px rgb(16 20 30 / .4); }
  .hm-bub::after { content:''; position:absolute; top:100%; left:50%; width:11px; height:11px; margin:-6.5px 0 0 -5.5px; background: var(--surface); transform: rotate(45deg); border-radius: 0 0 3px 0; box-shadow: 1.5px 1.5px 0 0 color-mix(in srgb, var(--pri) 32%, transparent); }
  @keyframes hm-bob { 0%,100% { transform: translateY(0) } 50% { transform: translateY(-5px) } }
  @keyframes hm-pop { 0% { transform: scale(1) } 35% { transform: scale(1.16) } 68% { transform: scale(.97) } 100% { transform: scale(1) } }
  @keyframes hm-burst { 0% { opacity:.75; transform: scale(.75) } 100% { opacity:0; transform: scale(1.55) } }
  .hm-path:not(.is-bac) .pn.cur .hm-bob { animation: hm-bob 2.6s ease-in-out infinite; }
  .hm-path.anim .pn.cur .hm-bob { animation: hm-pop 680ms var(--e-std) 1150ms forwards, hm-bob 2.6s ease-in-out 1.9s infinite; }
  .hm-path.anim.is-bac .pn.cur .hm-bob { animation: hm-pop 560ms var(--e-std) 1100ms forwards; }
  .hm-path.anim .pn.cur .hm-bob::after { content:''; position:absolute; inset:-16px; border-radius:50%; border: 3px solid var(--pri); opacity:0; pointer-events:none; animation: hm-burst 760ms var(--e-dec) 1200ms forwards; }
  .hm-path.anim:not(.go) .path-svg .comet, .hm-path.anim:not(.go) .pn.cur .hm-bob, .hm-path.anim:not(.go) .pn.cur .hm-bob::after { animation-play-state: paused; }
  /* special stations: games, unit tests and the unit trophy are objects on the trail */
  .hm-sp { position:relative; display:grid; place-items:center; width:var(--sz); height:var(--sz); cursor:pointer; transition: transform var(--d-md) var(--e-spring2); }
  .hm-sp:active { transform: translateY(3px) scale(.93); transition-duration: 90ms; }
  .hm-sp .pl { position:absolute; left:4%; right:4%; bottom:-7px; height:20px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 30%, transparent), transparent); }
  .hm-sp.k-milestone .pl { background: radial-gradient(closest-side, color-mix(in srgb, var(--gold) 46%, transparent), transparent); left:-6%; right:-6%; height:24px; }
  .hm-sp.s-available::before, .hm-sp.s-current::before { content:''; position:absolute; inset:-10px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 16%, transparent), transparent); }
  .hm-sp .ill, .hm-sp .itile { position:relative; filter: drop-shadow(0 8px 8px rgb(0 0 0 / .16)); }
  .hm-sp.s-locked .ill { filter: grayscale(.8) opacity(.6); }
  .hm-sp .sb { position:absolute; bottom:-2px; inset-inline-end:-4px; width:26px; height:26px; border-radius:50%; display:grid; place-items:center; background: var(--surface); color: var(--ink-2); box-shadow: var(--e1), inset 0 0 0 1px var(--line-2); }
  .hm-sp.s-completed .sb { background: var(--pri); color: var(--on-pri); box-shadow: var(--e1); }
  .hm-sp.s-mastered .sb { background: var(--gold); color: var(--surface); box-shadow: var(--e1); }
  .hm-sp.s-review .sb { background: var(--acc); color: var(--on-acc); box-shadow: var(--e1); }
  /* anchored popover */
  .hm-pop { position:absolute; z-index:8; padding: 14px; border-radius: 22px; background: var(--surface); border:1px solid var(--line); text-align:start;
    box-shadow: var(--hl), 0 24px 44px -16px rgb(16 20 30 / .38), 0 3px 8px rgb(16 20 30 / .07); transform-origin: var(--ax) -10px; animation: hm-pop-in 360ms var(--e-spring2) both; }
  [data-theme=dark] .hm-pop { box-shadow: var(--hl), 0 24px 48px -12px rgb(0 0 0 / .75); border-color: var(--line-2); }
  .hm-pop.dn { transform-origin: var(--ax) calc(100% + 10px); }
  .hm-pop::before { content:''; position:absolute; top:-8px; left: calc(var(--ax) - 8px); width:15px; height:15px; background: var(--surface); transform: rotate(45deg); border-radius: 4px 0 0 0; box-shadow: -1px -1px 0 0 var(--line); }
  [data-theme=dark] .hm-pop::before { box-shadow: -1px -1px 0 0 var(--line-2); }
  .hm-pop.dn::before { top:auto; bottom:-8px; border-radius: 0 0 4px 0; box-shadow: 1px 1px 0 0 var(--line); }
  [data-theme=dark] .hm-pop.dn::before { box-shadow: 1px 1px 0 0 var(--line-2); }
  .hm-pop.out { animation: hm-pop-out 140ms var(--e-acc) both; }
  @keyframes hm-pop-in { from { opacity:0; transform: translateY(-6px) scale(.88) } to { opacity:1; transform:none } }
  .hm-pop.dn:not(.out) { animation-name: hm-pop-up; }
  @keyframes hm-pop-up { from { opacity:0; transform: translateY(6px) scale(.88) } to { opacity:1; transform:none } }
  @keyframes hm-pop-out { to { opacity:0; transform: scale(.94) } }
  .hm-pop .hd { display:flex; gap:12px; align-items:center; }
  .hm-pop .hd .art-slot { width:54px; height:54px; border-radius:17px; display:grid; place-items:center; flex:none; background: radial-gradient(circle at 40% 30%, var(--surface), color-mix(in srgb, var(--zc) 24%, var(--surface))); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--zc) 18%, transparent); }
  .hm-pop .hd .art-slot.locked .ill { filter: grayscale(.8) opacity(.65); }
  .hm-pop .hd small { display:block; font: 600 var(--t-micro)/1.3 var(--f-body); color: var(--ink-3); }
  .hm-pop .hd b { display:block; font: 600 var(--t-h3)/1.3 var(--f-display); margin-top:1px; }
  .hm-pop .mt { display:flex; flex-wrap:wrap; gap:6px; margin-top:12px; align-items:center; }
  .hm-pop .mt .tag { height:28px; border-radius: var(--r-full); padding: 0 10px; }
  .hm-pop .pm { display:inline-flex; align-items:center; gap:4px; height:28px; padding-inline: 6px 10px; border-radius: var(--r-full); background: var(--surface-2); font: 600 var(--t-micro)/1 var(--f-body); color: var(--ink); white-space:nowrap; }
  .hm-pop .pm .art { width:18px; height:18px; } .hm-pop .pm .ico { color: var(--ink-2); }
  .hm-pop .why { display:flex; gap:8px; align-items:flex-start; margin-top:12px; padding: 10px 12px; border-radius: 14px; background: var(--surface-2); font-size: var(--t-body-s); line-height:1.5; color: var(--ink-2); }
  .hm-pop .why .ico { flex:none; margin-top:2px; }
  .hm-pop .why.acc { background: var(--acc-cont); color: var(--on-acc-cont); } .hm-pop .why.gold { background: var(--gold-cont); color: var(--ink); }
  .hm-pop .pg { margin-top:12px; } .hm-pop .pg .t-micro { margin-top:5px; color: var(--ink-2); }
  .hm-pop .acts { display:flex; flex-wrap:wrap; gap:4px 8px; align-items:center; margin-top:14px; }
  .hm-pop .acts .btn { --h:48px; flex: 1 1 150px; padding: 0 16px; }
  .hm-pop .more { min-height:44px; padding: 0 8px; border-radius: 12px; display:inline-flex; align-items:center; gap:2px; flex:none; font: 600 var(--t-label-s)/1 var(--f-body); color: var(--pri); }
  .hm-pop .more:active { background: var(--pri-soft); }
  /* "go to your station" */
  .jump { position:absolute; left:50%; bottom: calc(var(--inset-bottom) + 84px); z-index:7; height:44px; padding: 0 16px 0 12px; border-radius:22px; background: var(--ink); color: var(--ink-inv); box-shadow: 0 12px 24px -10px rgb(16 20 30 / .5); display:none; align-items:center; gap:6px; font-weight:600; font-size:var(--t-label-s); white-space:nowrap; transform: translateX(-50%); }
  [dir=rtl] .jump { padding: 0 12px 0 16px; }
  .jump.show { display:flex; animation: hm-jump-in var(--d-lg) var(--e-spring2) both; } .jump.show.hold { display:none; }
  .jump .d-up, .jump[data-dir=up] .d-dn { display:none; } .jump[data-dir=up] .d-up { display:grid; } .jump .d-dn { display:grid; }
  @keyframes hm-jump-in { from { opacity:0; transform: translate(-50%, 12px) scale(.9) } to { opacity:1; transform: translate(-50%, 0) } }
  [data-motion=reduced] .hm-path .pn .hm-bob, [data-motion=reduced] .hm-path .pn .hm-bob::after, [data-motion=reduced] .hm-path .path-svg .comet, [data-motion=reduced] .hm-pop { animation:none !important; }
  [data-motion=reduced] .hm-path .path-svg .comet, [data-static] .hm-path .path-svg .comet { display:none; }
  @media (prefers-reduced-motion: reduce) { .hm-path .pn .hm-bob, .hm-path .pn .hm-bob::after, .hm-path .path-svg .comet, .hm-pop { animation:none !important; } .hm-path .path-svg .comet { display:none; } }
  @media (max-width:359px) { .hm-zone { margin-inline: 6px; } .hm-zh.path-sec { padding-inline: 10px; } .pn-l.r { right:8px; } .pn-l.l { left:8px; } }

  /* BAC readiness hero */
  .hm-ready { margin: 0 var(--gutter); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); padding: var(--s4) var(--s5); display:flex; gap: var(--s4); align-items:center; box-shadow: var(--hl), var(--e1); position:relative; overflow:hidden; }
  .hm-ready::before { content:''; position:absolute; width:180px; height:180px; inset-inline-start:-50px; top:-60px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 12%, transparent), transparent); pointer-events:none; }
  .hm-dial { position:relative; width:112px; height:112px; border-radius:50%; display:grid; place-items:center; flex:none; background: radial-gradient(circle at 38% 30%, var(--surface), var(--surface-2) 70%); box-shadow: inset 0 2px 0 rgb(255 255 255 / .6), inset 0 -3px 6px rgb(0 0 0 / .06), 0 10px 22px -14px rgb(16 20 30 / .45); }
  [data-theme=dark] .hm-dial { box-shadow: inset 0 1px 0 rgb(255 255 255 / .06), 0 10px 22px -14px rgb(0 0 0 / .8); }
  .hm-dial .in b { display:block; font: 600 26px/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .hm-dial .in b small { font-size: 13px; }
  .hm-dial .in span { display:block; font-size: var(--t-micro); color: var(--ink-2); font-weight:600; margin-top:3px; }
  .hm-cd { flex:1; min-width:0; position:relative; }
  .hm-cd .big { display:flex; align-items:baseline; gap:6px; margin-top:2px; }
  .hm-cd .big b { font: 600 var(--t-hero)/1 var(--f-display); font-variant-numeric: tabular-nums; letter-spacing:-.01em; }
  .hm-cd .big span { font-size: var(--t-label-s); color: var(--ink-2); font-weight:600; }
  .hm-cd .dt { display:block; font-size: var(--t-micro); color: var(--ink-3); font-weight:500; margin-top:2px; }
  .hm-cd .hg { position:absolute; top:-4px; inset-inline-end:-6px; width:40px; height:40px; opacity:.95; }
  .hm-nb { position:relative; margin: var(--s4) var(--gutter) 0; border-radius: var(--r-lg); color: var(--on-pri); padding: var(--s5); padding-inline-end: 112px; isolation:isolate; overflow:hidden; box-shadow: 0 18px 34px -20px color-mix(in srgb, var(--pri) 90%, transparent); }
  .hm-nb::before { content:''; position:absolute; inset:0; z-index:-1; background: radial-gradient(60% 80% at 100% 0%, rgb(255 255 255 / .16), transparent 60%), linear-gradient(160deg, color-mix(in srgb, var(--pri) 88%, #fff), var(--pri) 50%, color-mix(in srgb, var(--pri) 78%, #000)); }
  [dir=rtl] .hm-nb::before { background: radial-gradient(60% 80% at 0% 0%, rgb(255 255 255 / .16), transparent 60%), linear-gradient(200deg, color-mix(in srgb, var(--pri) 88%, #fff), var(--pri) 50%, color-mix(in srgb, var(--pri) 78%, #000)); }
  .hm-nb::after { content:''; position:absolute; inset:0; z-index:-1; opacity:.09; background-image: var(--pattern); background-size:56px 56px; }
  .hm-nb .overline { color: color-mix(in srgb, var(--on-pri) 76%, transparent); }
  .hm-nb h2 { font: 600 var(--t-h2)/1.3 var(--f-display); margin-top:2px; text-wrap:balance; }
  .hm-nb p { color: color-mix(in srgb, var(--on-pri) 82%, transparent); font-size: var(--t-body-s); margin-top:2px; }
  .hm-nb .btn { background: var(--on-pri); color: var(--pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .12), 0 8px 16px -10px rgb(0 0 0 / .5); }
  .hm-nb .art-slot { position:absolute; top: 18px; inset-inline-end: 12px; width:96px; height:96px; display:grid; place-items:center; }
  .hm-nb .art-slot::before { content:''; position:absolute; inset:6px; border-radius:50%; background: radial-gradient(closest-side, rgb(255 255 255 / .3), transparent); }
  .hm-nb .art-slot .ill { position:relative; filter: drop-shadow(0 10px 10px rgb(0 0 0 / .25)); }
  @media (max-width:359px) { .hm-nb { padding-inline-end: 92px; } .hm-nb .art-slot { width:80px; height:80px; } .hm-nb .art-slot .ill { width:76px; height:76px; } .hm-ready { padding: var(--s4); gap: var(--s3); } .hm-dial { width:96px; height:96px; } }
  .hm-q3 { display:grid; grid-template-columns:repeat(3,1fr); gap:var(--s2); padding:0 var(--gutter); margin-top: var(--s4); }
  .hm-q3 button { background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); padding:var(--s3); display:flex; flex-direction:column; gap:4px; align-items:flex-start; text-align:start; min-height:112px; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2); min-width:0; }
  .hm-q3 button:active { transform:scale(.97); }
  .hm-q3 .art-slot { width:38px; height:38px; display:grid; place-items:center; margin-bottom:2px; }
  .hm-q3 b { font:600 var(--t-h2)/1 var(--f-display); font-variant-numeric:tabular-nums; }
  .hm-q3 small { font-size:var(--t-micro); color:var(--ink-2); font-weight:500; line-height:1.3; }
  .hm-prio { display:flex; gap:var(--s3); align-items:flex-start; }
  .hm-prio .art-slot { width:56px; height:56px; display:grid; place-items:center; flex:none; }

  /* skill map: clay octagon nodes per unit */
  .hm-sk { display:flex; flex-direction:column; gap: var(--s3); }
  .hm-sk-u { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3); box-shadow: var(--hl), var(--e1); }
  .hm-sk-h { display:flex; align-items:center; gap: var(--s2); margin-bottom: var(--s3); }
  .hm-sk-h .art-slot { width:40px; height:40px; border-radius:12px; display:grid; place-items:center; flex:none; background: var(--surface-2); }
  .hm-sk-h b { font: 600 var(--t-label-s)/1.3 var(--f-body); display:block; }
  .hm-sk-h small { display:block; font-size: var(--t-micro); color: var(--ink-3); font-weight:500; }
  .hm-sk-h .cnt { margin-inline-start:auto; font: 600 var(--t-micro) var(--f-latin); color: var(--ink-2); background: var(--surface-2); border-radius: var(--r-full); padding: 4px 8px; flex:none; }
  .hm-sk-g { display:grid; grid-template-columns: repeat(8, minmax(0, 1fr)); gap: 6px; padding-bottom:4px; }
  .hm-skt { position:relative; aspect-ratio: 1; display:grid; place-items:center; color: var(--on-pri); transition: transform var(--d-md) var(--e-spring2); }
  .hm-skt svg { position:absolute; inset:0; width:100%; height:100%; overflow:visible; }
  .hm-skt .b { fill: color-mix(in srgb, var(--pri) 30%, var(--line-2)); }
  .hm-skt .t { fill: var(--surface); stroke: var(--line-2); stroke-width: 3; }
  .hm-skt .s { fill: url(#a-tilesheen); }
  .hm-skt.l0 .b { fill: transparent; } .hm-skt.l0 .t { fill: var(--surface-2); stroke-dasharray: 7 6; } .hm-skt.l0 .s { display:none; }
  .hm-skt.l1 .t { fill: color-mix(in srgb, var(--pri) 20%, var(--surface)); stroke: none; }
  .hm-skt.l2 .t { fill: color-mix(in srgb, var(--pri) 48%, var(--surface)); stroke: none; }
  .hm-skt.l2 .b { fill: color-mix(in srgb, var(--pri) 55%, #000); }
  .hm-skt.l3 .t { fill: var(--pri); stroke: none; } .hm-skt.l3 .b { fill: color-mix(in srgb, var(--pri) 60%, #000); }
  .hm-skt.l4 .t { fill: var(--gold); stroke: none; } .hm-skt.l4 .b { fill: color-mix(in srgb, var(--gold) 58%, #000); }
  .hm-skt .g { position:relative; display:grid; place-items:center; margin-top:-8%; width:46%; height:46%; }
  .hm-skt .g svg { position:static; }
  .hm-skt:active { transform: translateY(2px) scale(.94); }
  .hm-skt.weak::after { content:''; position:absolute; top:-3px; inset-inline-end:-3px; width:10px; height:10px; border-radius:50%; background:var(--bad); border:2px solid var(--surface); }
  .hm-sk .legend { margin-top: var(--s1); }
  .hm-sk .legend i { width:13px; height:13px; border-radius:4px; box-shadow: inset 0 -2px 0 rgb(0 0 0 / .12); }
  .hm-sk-sum .stk { display:flex; height:10px; border-radius:5px; overflow:hidden; background: var(--surface-3); margin-top: var(--s2); box-shadow: inset 0 1px 2px rgb(0 0 0 / .08); }
  .hm-sk-sum .stk i { display:block; height:100%; }
  .hm-sk-sum .kp4 { display:grid; grid-template-columns: repeat(4, 1fr); gap: var(--s2); margin-top: var(--s4); }
  .hm-sk-sum .kp4 div { display:flex; flex-direction:column; align-items:center; gap:2px; text-align:center; }
  .hm-sk-sum .kp4 .hm-skt { width:30px; }
  .hm-sk-sum .kp4 b { font: 600 var(--t-h2)/1.1 var(--f-display); font-variant-numeric: tabular-nums; }
  .hm-sk-sum .kp4 small { font-size: var(--t-micro); color: var(--ink-2); font-weight:500; }
  [data-fs-large] .hm-sk-sum .kp4 { grid-template-columns: 1fr 1fr; }

  /* sheets and lists */
  .hm-sh-head { display:flex; align-items:center; gap: var(--s3); }
  .hm-sh-art { width:72px; height:72px; display:grid; place-items:center; flex:none; }
  .hm-st-art { position:relative; width:88px; height:88px; display:grid; place-items:center; flex:none; }
  .hm-st-art.locked .ill { filter: grayscale(.85) opacity(.6); }
  .hm-st-art .tile { position:absolute; bottom:-4px; inset-inline-start:-4px; }
  .hm-st-art .tile .glyph svg, .hm-st-art .tile .ico { width:18px; height:18px; }
  .hm-st-art .tile.st-current::after { display:none; }
  .hm-st-pos { display:flex; align-items:center; gap:12px; margin-top: var(--s4); padding: 10px 14px; border-radius: 14px; background: color-mix(in srgb, var(--zc) 6%, var(--surface-2)); }
  .hm-st-pos .mos { display:flex; gap:6px; align-items:center; flex:none; }
  .hm-st-pos .mos i { width:10px; height:10px; transform:rotate(45deg); border-radius:2.5px; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--line-2); }
  .hm-st-pos .mos i.on { background: var(--pri); box-shadow:none; } .hm-st-pos .mos i.gold { background: var(--gold); box-shadow:none; }
  .hm-st-pos .mos i.me { width:13px; height:13px; box-shadow: 0 0 0 2px var(--surface), 0 0 0 3.5px var(--pri); }
  .hm-st-pos .t-micro { color: var(--ink-2); font-weight:600; }
  .hm-rw { display:flex; gap: var(--s2); flex-wrap:wrap; margin-top: var(--s4); }
  .hm-rw span { display:inline-flex; align-items:center; gap:5px; height:34px; padding-inline: 8px 12px; border-radius: var(--r-full); background: var(--surface-2); font: 600 var(--t-label-s) var(--f-body); }
  .hm-rw .art { width:22px; height:22px; } .hm-rw .ico { width:18px; height:18px; }
  .hm-loop { display:flex; align-items:flex-start; margin-top: var(--s4); }
  .hm-loop div { flex:1; display:flex; flex-direction:column; align-items:center; gap:6px; position:relative; font-size: var(--t-micro); font-weight:600; color: var(--ink-2); text-align:center; min-width:0; }
  .hm-loop div::before { content:''; position:absolute; top:7px; inset-inline-start:50%; width:100%; height:2px; background: var(--line); z-index:0; }
  .hm-loop div:last-child::before { display:none; }
  .hm-loop i { width:16px; height:16px; border-radius:5px; transform: rotate(45deg); background: var(--surface); border:2px solid var(--pri); position:relative; z-index:1; }
  .hm-loop div:nth-child(-n+2) i { background: var(--pri-cont); }
  .hm-u { display:flex; align-items:center; gap: var(--s3); width:100%; padding: 10px 12px; padding-inline-start: 8px; border-radius: var(--r-md); border:1px solid var(--line); background: var(--surface); text-align:start; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2); }
  .hm-u:active { transform: scale(.985); }
  .hm-u.is-cur { border-color: var(--pri); box-shadow: inset 0 0 0 1px var(--pri), var(--e1); background: var(--pri-soft); }
  .hm-u.is-soon .art-slot { filter: grayscale(.8); opacity:.6; }
  .hm-u .art-slot { width:56px; height:56px; display:grid; place-items:center; flex:none; border-radius:16px; background: radial-gradient(circle at 40% 30%, var(--surface), var(--surface-2)); }
  .hm-u.is-cur .art-slot { background: radial-gradient(circle at 40% 30%, var(--surface), var(--pri-cont)); }
  .hm-u .tx b { display:block; font: 600 var(--t-body-s)/1.35 var(--f-body); }
  .hm-u .tx small { display:block; color: var(--ink-2); font-size: var(--t-micro); margin-top:2px; }
  .hm-u .tx .bar { margin-top:6px; height:5px; }
  .hm-u .pc { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-2); flex:none; }
  .hm-li-art { width:44px; height:44px; display:grid; place-items:center; flex:none; }
  .hm-pl-intro { display:flex; gap: var(--s3); align-items:center; }
  .hm-pl-intro .art-slot { width:64px; height:64px; display:grid; place-items:center; flex:none; }
  .hm-tk { display:flex; align-items:center; gap: var(--s3); }
  .hm-tk .art-slot { width:64px; height:64px; display:grid; place-items:center; flex:none; margin-block:-6px; }
  .hm-cel { position:relative; display:grid; place-items:center; }
  .hm-cel .side { position:absolute; bottom:4px; inset-inline-end:-36px; }
  .hm-info-art { width:84px; height:84px; display:grid; place-items:center; margin-inline-start:-6px; }
  @media (prefers-reduced-motion: reduce) { .hm-hero { animation:none; } }
  [data-motion=reduced] .hm-hero { animation:none; }
  `);

  /* ── shared station logic ── */
  const allStations = (stage) => D().path[stage].sections.flatMap((s, si) => s.stations.map((x) => Object.assign({ sec: s, si }, x)));
  EM.findStation = (id) => { for (const st of ['g9', 'bac']) { const f = allStations(st).find((s) => s.id === id); if (f) return f; } return null; };
  /** where a station leads (screen id + params) */
  EM.stationTarget = (s) => {
    if (s.state === 'LOCKED') return { go: 'station', p: { id: s.id } };
    switch (s.kind) {
      case 'QUIZ': return { go: 'quiz-start', p: { sid: s.id } };
      case 'UNIT_TEST': return { go: 'unit-test', p: { sid: s.id } };
      case 'GAME': return { go: 'game-intro', p: { g: s.game } };
      case 'MILESTONE': return { go: 'reward', p: { kind: 'milestone' } };
      case 'REVIEW': return { go: 'smart-review', p: {} };
      case 'FIX': return { go: 'fix-round', p: { sid: s.id } };
      default: return { go: 'lesson', p: { sid: s.id } };
    }
  };
  const curStation = () => allStations(EM.st.stage).find((s) => s.state === 'CURRENT');
  const greet = () => t('مساء الخير', 'Good evening');
  /** header counter with a 3D reward (falls back to the line icon) */
  const counter = (art, icon, v, o) => `<button class="counter hm-cnt ${o.cls || ''}"${ui.attrs({ go: o.go, label: o.label })}>${ill(art, 26) || ic(icon)}<span class="num">${v}</span></button>`;

  /* ── the path: a journey of lesson zones ── */
  const isDone = (s) => s.state === 'COMPLETED' || s.state === 'MASTERED';
  /** each lesson zone takes a soft ground from the unit art's materials (BAC: calmer inks) */
  const ZONE_MAT = { g9: ['jade', 'saffron', 'coral', 'indigo'], bac: ['indigo', 'slate', 'dusk', 'plum'] };
  const zoneColor = (stage, si) => { const m = ZONE_MAT[stage][si % 4]; return window.EMA && EMA.P && EMA.P[m] ? EMA.P[m][1] : 'var(--pri)'; };
  /** stations that are objects on the trail rather than tiles */
  const SPECIAL = { GAME: { art: 'gamepad', size: 64 }, UNIT_TEST: { art: 'exam', size: 68 }, MILESTONE: { art: 'trophy', size: 86 } };
  const ST_CLS = { LOCKED: 'locked', AVAILABLE: 'available', CURRENT: 'current', IN_PROGRESS: 'current', COMPLETED: 'completed', MASTERED: 'mastered', REVIEW_DUE: 'review' };
  const specialNode = (s, sp, attrs) => {
    const st = ST_CLS[s.state] || 'available';
    const badge = { locked: 'lock', completed: 'check', mastered: 'star', review: 'refresh' }[st];
    return `<button class="hm-sp k-${s.kind.toLowerCase()} s-${st}" style="--sz:${sp.size}px"${attrs}><span class="pl" aria-hidden="true"></span>${ill(sp.art, sp.size, { fb: ui.KIND_IC[s.kind] })}${badge ? `<span class="sb" aria-hidden="true">${ic(badge, 's16')}</span>` : ''}</button>`;
  };
  function pathHTML(stage) {
    const sign = EM.st.lang === 'ar' ? -1 : 1;
    const pres = EM.st.presence[stage], bac = stage === 'bac';
    const DECO = ['books', 'calculator', 'geoset', 'notebook'];
    let i = 0, html = '';
    D().path[stage].sections.forEach((sec, si) => {
      const done = sec.stations.filter(isDone).length, all = sec.stations.length, allDone = done === all;
      const open = sec.stations.some((s) => s.state !== 'LOCKED');
      const mins = sec.stations.reduce((a, s) => a + (s.min || 0), 0);
      const rw = ill(allDone ? 'badge' : 'gift', 34);
      const decoAt = bac ? -1 : sec.stations.findIndex((s, k) => k >= 1 && s.state !== 'CURRENT' && !SPECIAL[s.kind]);
      let zone = `<header class="path-sec hm-zh${allDone ? ' done' : ''}"><span class="bdg"><span class="zt"><span class="overline">${t('بحث', 'Lesson')} ${n(si + 1)}${bac && mins ? ` · ${n(mins)} ${t('د', 'min')}` : ''}</span><b>${T(sec)}</b></span></span><span class="grow"></span><span class="zp" aria-label="${EM.esc(t(`${done} من ${all} مكتملة`, `${done} of ${all} done`))}"><span class="mos" aria-hidden="true">${sec.stations.map((s) => `<i class="${s.state === 'MASTERED' ? 'gold' : s.state === 'COMPLETED' ? 'on' : ''}"></i>`).join('')}</span><span dir="ltr">${done}/${all}</span></span>${rw ? `<span class="rw${allDone ? '' : ' todo'}" title="${allDone ? t('مكافأة البحث: نلتها', 'Lesson reward: earned') : t('مكافأة البحث', 'Lesson reward')}">${rw}</span>` : ''}</header>`;
      sec.stations.forEach((s, k) => {
        const o = Math.sin(i * 0.95 + 0.4) * 0.6; const x = +(50 + sign * o * 30).toFixed(2); const leftHalf = x < 50;
        const cur = s.state === 'CURRENT', sp = SPECIAL[s.kind];
        const half = cur ? 42 : sp ? Math.round(sp.size / 2) : 32;
        const K = T(D().kinds[s.kind]);
        const attrs = ` data-pop="${s.id}" aria-haspopup="dialog" aria-expanded="false" aria-label="${EM.esc(T(s))} · ${EM.esc(K)} · ${EM.esc(T(D().stateNames[s.state]))}"`;
        const node = sp ? specialNode(s, sp, attrs) : ui.tile(s.state, s.kind, { tag: 'button', progress: s.progress, attrs });
        const sub = cur ? `<em>${t('أنت هنا', 'You are here')}</em> · ${K}${s.min ? ` · ${n(s.min)} ${t('د', 'min')}` : ''}${bac && s.gain ? ` · ${EM.sgn(s.gain, '%')} ${t('جاهزية', 'readiness')}` : ''}`
          : s.state === 'LOCKED' ? K : s.score ? `${K} · <span class="num">${s.score}</span>` : s.state === 'REVIEW_DUE' ? t('حان وقت المراجعة', 'Review due') : `${K}${s.min ? ` · ${n(s.min)} ${t('د', 'min')}` : ''}`;
        const bub = cur ? `<span class="hm-bub" aria-hidden="true">${s.progress ? t('تابع', 'Continue') : t('ابدأ', 'Start')}</span>` : '';
        const deco = k === decoAt ? (() => { const a = ill(DECO[si % DECO.length], 46); return a ? `<div class="pn-deco ${leftHalf ? 'l' : 'r'}" aria-hidden="true">${a}</div>` : ''; })() : '';
        zone += `<div class="pn${cur ? ' cur' : ''}${s.state === 'LOCKED' ? ' locked' : ''}${sp ? ` sp k-${s.kind.toLowerCase()}` : ''}" style="--x:${x}%;--half:${half}px" data-sid="${s.id}" data-x="${x}" data-half="${half}">
          <div class="pn-t"><div class="hm-bob">${bub}${node}</div></div>
          <div class="pn-l ${leftHalf ? 'r' : 'l'}"><b>${T(s)}</b><small>${sub}</small></div>
          ${cur && pres === 'full' ? `<div class="pn-cmp ${leftHalf ? 'l' : 'r'}" aria-hidden="true">${ui.cmp('wave', { size: 72 })}</div>` : ''}${deco}
        </div>`;
        i++;
      });
      html += `<section class="hm-zone${open ? '' : ' is-locked'}" style="--zc:${zoneColor(stage, si)}" aria-label="${EM.esc(T(sec))}">${zone}</section>`;
    });
    return `<div class="path hm-path hide-lg${bac ? ' is-bac' : ''}" id="path"><svg class="path-svg" aria-hidden="true"></svg>${html}</div>${pathListHTML(stage, 'show-lg')}`;
  }
  function pathListHTML(stage, cls = '') {
    return `<div class="${cls}">${D().path[stage].sections.map((sec) => { const done = sec.stations.filter(isDone).length; return `<div class="sec-h"><h2>${T(sec)}</h2><span class="c3 t-micro num">${done}/${sec.stations.length}</span></div>${ui.list(sec.stations.map((s) => { const tg = EM.stationTarget(s); return ui.li({ lead: ui.tile(s.state, s.kind, {}), title: T(s), sub: `${T(D().kinds[s.kind])} · ${T(D().stateNames[s.state])}${s.score ? ` · <span class="num">${s.score}</span>` : ''}`, open: s.state === 'CURRENT' ? null : 'station', go: s.state === 'CURRENT' ? tg.go : null, p: s.state === 'CURRENT' ? tg.p : { id: s.id }, cls: 'path-list' }); }), 'path-list')}`; }).join('')}</div>`;
  }
  /** offset of el inside an ancestor, from layout (ignores running transforms) */
  const offIn = (el, anc) => { let x = 0, y = 0; while (el && el !== anc) { x += el.offsetLeft; y += el.offsetTop; el = el.offsetParent; } return [x, y]; };
  const nodeAt = (pn, path) => { const [px, py] = offIn(pn, path); const cur = pn.classList.contains('cur'); return { x: px + (pn.offsetWidth * +pn.dataset.x) / 100, y: py + pn.offsetHeight / 2 + (cur ? 10 : 0), cur, half: +pn.dataset.half }; };
  /** the trail: a soft road under everything, the walked part filled, the rest dashed */
  function drawPath(path, animate) {
    const svg = path.querySelector('.path-svg');
    const pts = [...path.querySelectorAll('.pn')].map((pn) => nodeAt(pn, path));
    if (pts.length < 2) return;
    let end = pts.findIndex((p) => p.cur);
    if (end < 0) end = pts.length - 1;
    const seg = (a, b) => { const dy = (b.y - a.y) / 2; return `C${a.x.toFixed(1)} ${(a.y + dy).toFixed(1)} ${b.x.toFixed(1)} ${(b.y - dy).toFixed(1)} ${b.x.toFixed(1)} ${b.y.toFixed(1)}`; };
    const run = (from, to) => { let d = `M${pts[from].x.toFixed(1)} ${pts[from].y.toFixed(1)}`; for (let k = from + 1; k <= to; k++) d += seg(pts[k - 1], pts[k]); return d; };
    svg.setAttribute('viewBox', `0 0 ${path.offsetWidth} ${path.offsetHeight}`);
    const d = { road: run(0, pts.length - 1), todo: end < pts.length - 1 ? run(end, pts.length - 1) : '', done: end > 0 ? run(0, end) : '' };
    if (svg.firstChild) { svg.querySelectorAll('path').forEach((p) => p.setAttribute('d', d[p.dataset.k] || '')); return; }
    svg.innerHTML = `<path data-k="road" class="road" d="${d.road}"/><path data-k="todo" class="todo" d="${d.todo}"/><path data-k="done" class="done" d="${d.done}"/><path data-k="done" class="shine" d="${d.done}"/>${animate && d.done ? `<path data-k="done" class="comet" pathLength="1" d="${d.done}"/>` : ''}`;
  }

  /* ── the popover anchored to a station ── */
  const VERB = (s) => (s.state === 'CURRENT' || s.state === 'IN_PROGRESS' ? (s.progress ? t('تابع', 'Continue') : t('ابدأ', 'Start'))
    : { PRACTICE: t('تدرّب', 'Practise'), GAME: t('العب', 'Play'), FIX: t('ابدأ الإصلاح', 'Start fixing'), QUIZ: t('ابدأ الاختبار', 'Start the quiz'), UNIT_TEST: t('ابدأ الاختبار', 'Start the test'), MILESTONE: t('افتح المكافأة', 'Open the reward'), REVIEW: t('ابدأ المراجعة', 'Start review') }[s.kind] || t('ابدأ', 'Start'));
  const rewardOf = (s) => ({ xp: s.kind === 'UNIT_TEST' ? 40 : 10, gem: s.kind === 'PRACTICE' ? 5 : 10 });
  function popHTML(s) {
    const st = s.state, locked = st === 'LOCKED', sp = SPECIAL[s.kind], tg = EM.stationTarget(s), rw = rewardOf(s);
    const art = ill(sp ? sp.art : KIND_ILL[s.kind] || 'book', 46, { fb: ui.KIND_IC[s.kind] });
    const tagCls = locked ? '' : st === 'MASTERED' ? 'gold' : st === 'REVIEW_DUE' ? 'acc' : st === 'CURRENT' ? 'pri' : st === 'COMPLETED' ? 'ok' : 'line';
    const tagIc = { LOCKED: 'lock', MASTERED: 'star', COMPLETED: 'check', REVIEW_DUE: 'refresh' }[st];
    const meta = ui.tag(`${T(D().stateNames[st])}${s.score ? ` · <span class="num">${s.score}</span>` : ''}`, tagCls, tagIc)
      + (s.min ? `<span class="pm">${ic('clock', 's16')}${n(s.min)} ${t('د', 'min')}</span>` : '')
      + (s.kind === 'MILESTONE' ? `<span class="pm">${ill('gift', 18) || ic('gift', 's16')}${t('مكافأة الوحدة', 'Unit reward')}</span>`
        : `<span class="pm">${ill('star', 18) || ic('star', 's16')}${EM.sgn(rw.xp, ' XP')}</span><span class="pm">${ill('gem', 18) || ic('gem', 's16')}${EM.sgn(rw.gem)}</span>`);
    let note = '';
    if (locked) note = `<div class="why">${ic('lock', 's16')}<span>${T(s.why) || (s.kind === 'MILESTONE' ? t('تُفتح بعد اختبار الوحدة، وفيها كأس الوحدة.', 'Opens after the unit test, with the unit trophy.') : t('تُفتح عندما تكمل المحطة التي قبلها.', 'Opens when you finish the station before it.'))}</span></div>`;
    else if (st === 'REVIEW_DUE') note = `<div class="why acc">${ic('refresh', 's16')}<span>${t('مرّت 7 أيام على آخر تدريب. مراجعة قصيرة تثبّت المهارة قبل أن تنساها.', '7 days since you practised. A short review locks it in before it fades.')}</span></div>`;
    else if (st === 'MASTERED') note = `<div class="why gold">${ic('star', 's16')}<span>${t('أتقنت هذه المهارة. تظهر مراجعة قصيرة بعد 14 يومًا.', 'Mastered. A short review appears in 14 days.')}</span></div>`;
    else if (s.progress) note = `<div class="pg">${ui.bar(s.progress, 'thin')}<div class="t-micro">${pct(Math.round(s.progress * 100))} ${t('محفوظ. تكمل من حيث توقفت.', 'saved. You continue where you stopped.')}</div></div>`;
    const canTest = ['LEARN', 'PRACTICE', 'CHALLENGE', 'QUIZ'].includes(s.kind);
    let pri;
    if (locked) pri = canTest ? ui.btn(t('اختبر نفسك لتتخطى', 'Test out'), { kind: 'ton', go: 'testout', p: { sid: s.id }, icon: 'bolt' }) : ui.btn(t('حسنًا', 'OK'), { kind: 'ton', data: { hmclose: 1 } });
    else if (st === 'MASTERED') pri = ui.btn(t('تدرّب مرة أخرى', 'Practise again'), { go: 'lesson', p: { sid: s.id }, icon: 'refresh' });
    else if (st === 'COMPLETED') pri = ui.btn(t('أعد المحطة', 'Redo station'), { go: tg.go, p: tg.p, icon: 'refresh' });
    else if (st === 'REVIEW_DUE') pri = ui.btn(t('ابدأ المراجعة', 'Start review'), { go: 'smart-review', icon: 'play' });
    else pri = ui.btn(VERB(s), { go: tg.go, p: tg.p, icon: 'play' });
    const more = `<button class="more"${ui.attrs({ open: 'station', p: { id: s.id } })}>${t('التفاصيل', 'Details')}${ic('chevF', 's18')}</button>`;
    return `<div class="hd"><span class="art-slot${locked ? ' locked' : ''}" aria-hidden="true">${art}</span><div class="grow"><small>${T(D().kinds[s.kind])} · ${t('بحث', 'Lesson')} ${n(s.si + 1)}</small><b>${T(s)}</b></div></div>
      <div class="mt">${meta}</div>${note}<div class="acts">${pri}${more}</div>`;
  }

  let leftAt = 0, landed = false, landNext = false;
  function mountPath(root) {
    const path = root.querySelector('#path'), body = root.querySelector('.scr-body'), jump = root.querySelector('.jump');
    const live = !!(path && path.offsetParent);
    const calm = EM.st.static || EM.st.motion === 'reduced' || !!(window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches);
    const fresh = !leftAt || Date.now() - leftAt > 1500;
    if (live && fresh && !calm) path.classList.add('anim');
    let key = '';
    const draw = () => { if (!path || !path.offsetParent) return; const k = `${path.offsetWidth}x${path.offsetHeight}`; if (k === key) return; drawPath(path, !key && path.classList.contains('anim')); key = k; };
    draw();
    const ro = new ResizeObserver(draw); path && ro.observe(path);
    const cur = live ? path.querySelector('.pn.cur') : null;
    const center = (smooth) => { if (!cur || !body) return; const r = cur.getBoundingClientRect(), b = body.getBoundingClientRect(); body.scrollTo({ top: Math.max(0, body.scrollTop + (r.top - b.top) - (b.height - r.height) / 2), behavior: smooth && !calm ? 'smooth' : 'auto' }); };
    // the trail fill and the station pop play when the current station is actually on screen
    let io = null;
    if (live && path.classList.contains('anim') && body && window.IntersectionObserver) {
      io = new IntersectionObserver((en) => { if (en.some((x) => x.isIntersecting)) { path.classList.add('go'); io.disconnect(); } }, { root: body, threshold: 0.5 });
      io.observe(cur || path);
    } else if (path) path.classList.add('go');
    // "go to your station" when the current station is out of view
    let onScroll = null;
    if (body && cur && jump) {
      // only once the student is inside the journey: at the top the hero already offers the same station
      onScroll = () => { const r = cur.getBoundingClientRect(), b = body.getBoundingClientRect(), pt = path.getBoundingClientRect().top; const above = r.bottom < b.top + 12, below = r.top > b.bottom - 12; jump.classList.toggle('show', (above || below) && pt < b.top + b.height * 0.5); jump.dataset.dir = above ? 'up' : 'down'; };
      body.addEventListener('scroll', onScroll, { passive: true });
      jump.onclick = () => center(true);
    }
    // land on the current station when Home first opens (or when the path view is chosen)
    if (cur && !EM.st.static && (!landed || landNext)) { landed = true; landNext = false; setTimeout(() => { if (root.isConnected) center(true); }, calm ? 0 : 480); }
    else if (onScroll) requestAnimationFrame(onScroll);
    // tap a station: an anchored popover instead of leaving at once
    let pop = null, popBtn = null;
    const closePop = (focusBack) => {
      if (!pop) return; const p = pop, b = popBtn; pop = null; popBtn = null; jump && jump.classList.remove('hold');
      if (b) { b.setAttribute('aria-expanded', 'false'); b.closest('.pn').classList.remove('is-open'); if (focusBack) b.focus({ preventScroll: true }); }
      if (calm) p.remove(); else { p.classList.add('out'); setTimeout(() => p.remove(), 150); }
    };
    const openPop = (btn) => {
      const pn = btn.closest('.pn'), s = EM.findStation(pn.dataset.sid); if (!s) return;
      const el = document.createElement('div'); el.className = 'hm-pop'; el.setAttribute('role', 'dialog'); el.setAttribute('aria-label', T(s));
      const zone = pn.closest('.hm-zone'); el.style.setProperty('--zc', zone ? zone.style.getPropertyValue('--zc') : 'var(--pri)');
      const W = path.offsetWidth, pw = Math.min(320, W - 24); el.style.width = pw + 'px';
      el.innerHTML = popHTML(s); path.appendChild(el);
      const a = nodeAt(pn, path), reach = a.half + (a.cur ? 12 : 6), h = el.offsetHeight;
      const left = Math.max(12, Math.min(W - 12 - pw, a.x - pw / 2));
      const below = a.y + reach + 14 + h <= path.offsetHeight + 24 || a.y - reach - 14 - h < 0;
      el.classList.toggle('dn', !below);
      el.style.left = left + 'px'; el.style.top = (below ? a.y + reach + 14 : a.y - reach - 14 - h) + 'px';
      el.style.setProperty('--ax', Math.max(22, Math.min(pw - 22, a.x - left)) + 'px');
      pop = el; popBtn = btn; btn.setAttribute('aria-expanded', 'true'); pn.classList.add('is-open'); jump && jump.classList.add('hold');
      EM.buzz(6);
      const f = el.querySelector('.btn'); f && f.focus({ preventScroll: true });
      // keep the whole card on screen
      if (body) { const pr = path.getBoundingClientRect(), b = body.getBoundingClientRect(), top = pr.top + parseFloat(el.style.top), bot = top + h; let dy = 0; if (bot > b.bottom - 16) dy = bot - b.bottom + 16; if (top - dy < b.top + 16) dy = top - b.top - 16; if (Math.abs(dy) > 1) body.scrollBy({ top: dy, behavior: calm ? 'auto' : 'smooth' }); }
    };
    const onClick = (e) => {
      const tg = e.target;
      if (tg.closest('.hm-pop')) { if (tg.closest('[data-hmclose]')) closePop(true); else if (tg.closest('[data-go],[data-open]')) setTimeout(() => closePop(false), 0); return; }
      const lab = tg.closest('.pn-l');
      const b = tg.closest('[data-pop]') || (lab && lab.parentNode.querySelector('[data-pop]'));
      if (b && path && path.contains(b)) { const same = b === popBtn; closePop(false); if (!same) openPop(b); return; }
      if (pop) closePop(false);
    };
    root.addEventListener('click', onClick);
    const onKey = (e) => { if (e.key === 'Escape' && pop) { e.stopImmediatePropagation(); closePop(true); } };
    document.addEventListener('keydown', onKey, true);
    return () => { ro.disconnect(); io && io.disconnect(); document.removeEventListener('keydown', onKey, true); if (onScroll) body.removeEventListener('scroll', onScroll); leftAt = Date.now(); };
  }
  /** the unit header above the path: the journey's gate (opens the units sheet) */
  function unitBanner(stage) {
    const u = pathUnit(stage), bac = stage === 'bac';
    const art = ill(unitArt(stage, u.book, u), 62, { fb: 'book' });
    const secs = D().path[stage].sections; const curSi = Math.max(0, secs.findIndex((s) => s.stations.some((x) => x.state === 'CURRENT')));
    const chips = `<span class="hm-uchip">${t('البحث', 'Lesson')} <span class="num">${curSi + 1}</span> ${t('من', 'of')} <span class="num">${secs.length}</span></span>${bac && u.w ? `<span class="hm-uchip w">${ic('balance')}${t('وزن تقديري', 'est. weight')} <span class="num">${u.w}</span></span>` : ''}`;
    return `<div class="pad hm-unitrow"><button class="hm-unit" data-open="units" style="--zc:${zoneColor(stage, 0)}" aria-label="${EM.esc(t('اختيار الوحدة', 'Choose a unit'))} · ${EM.esc(T(u))}"><span class="art-slot">${art}</span><span class="tx"><span class="overline">${t('الوحدة', 'Unit')} ${n(u.n)}${u.book.ar ? ` · ${T(u.book)}` : ''}</span><b>${T(u)}</b><span class="pr">${ui.bar(u.p || 0)}<span dir="ltr">${Math.round((u.p || 0) * 100)}%</span></span><span class="hm-uc">${chips}</span></span>${ic('chevD', 's20 c3')}</button>${ui.ibtn('tasks', { go: 'path-list', label: t('المسار كقائمة', 'Path as a list') })}</div>`;
  }

  /* ════════ HOME ════════ */
  EM.reg({
    id: 'home', sec: 'home', ar: 'الرئيسية', en: 'Home', tab: 'home', nav: true, spec: 'SCR-HOME-01 · HOME-02',
    states: ['default', 'loading', 'error'],
    render(p, c) {
      if (c.state === 'loading') return `<div class="top-space"></div><div class="scr-body">${ui.skel('home')}</div>`;
      if (c.state === 'error') return `<div class="top-space"></div><div class="scr-body">${ui.error({ title: t('تعذّر تحميل مسارك', 'Your path could not load'), body: t('تقدّمك محفوظ على الجهاز ولم يتغير. أعد المحاولة، أو افتح المنهج مباشرة.', 'Your progress is saved on this device. Try again, or open the curriculum directly.'), btn2: { label: t('افتح المنهج', 'Open curriculum'), tab: 'learn' } })}</div>`;
      return EM.isBac() ? homeBac(p) : homeG9(p);
    },
    mount(root) { return mountPath(root); },
    acts: {
      view(el) { EM.st.homeView = el.dataset.v; if (el.dataset.v === 'path') landNext = true; EM.refresh(); },
    },
  });

  function homeG9() {
    const me = EM.me(), s = curStation(), tg = EM.stationTarget(s);
    const q = D().quests.g9; const qd = q.filter((x) => x.done >= x.of).length;
    const u = pathUnit('g9');
    const cmp = EM.st.presence.g9 !== 'hidden' ? ui.cmp('study', { size: 171, crop: 'half' }) : '';
    const uArt = ill(unitArt('g9', u.book, u), cmp ? 70 : 110);
    const gift = ill('gift', 50);
    return `<div class="home-head">
        <div class="hi"><small>${greet()}</small><b>${T(me.name)}</b></div>
        ${counter('flame', 'flame', me.streak, { go: 'streak', label: t('السلسلة: 5 أيام', 'Streak: 5 days'), cls: 'streak' })}
        ${counter('gem', 'gem', EM.st.gems.g9, { go: 'gems', label: t('الجواهر', 'Gems'), cls: 'gem' })}
      </div>
      <div class="scr-body" style="padding-top:0">
        <section class="hm-hero" style="--pattern:${PATTERN}" aria-label="${t('تابع من حيث توقفت', 'Pick up where you left off')}">
          <div class="hm-hero-bg" aria-hidden="true"></div>
          <div class="hm-hero-top">
            <div class="overline">${t('تابع من حيث توقفت', 'Pick up where you left off')}</div>
            <h2>${T(s)}</h2>
            <p>${t('بحث', 'Lesson')}: ${T(s.sec)}</p>
            <div class="hm-meta"><span class="hm-chip">${ic('clock', 's16')}${n(s.min)} ${t('دقائق', 'min')}</span><span class="hm-chip">${ill('star', 20) || ic('star', 's16')}${EM.sgn(10, ' XP')}</span><span class="hm-chip">${ill('gem', 20) || ic('gem', 's16')}${EM.sgn(10)}</span></div>
            <div class="hm-hero-art" aria-hidden="true">${cmp || uArt}</div>
          </div>
          <div class="hm-desk">
            ${ui.btn(t('تابع', 'Continue'), { go: tg.go, p: tg.p, icon: 'play', size: 'lg' })}
            <div class="grow">${ui.bar(s.progress, 'thin')}<div class="t-micro">${pct(Math.round(s.progress * 100))} ${t('من المحطة', 'of the station')}</div></div>
            ${cmp && uArt ? `<span class="hm-obj" aria-hidden="true">${uArt}</span>` : ''}
          </div>
        </section>
        <button class="hm-daily" data-go="tasks">
          ${ui.ring(me.dailyDone / me.dailyGoal, { size: 46, sw: 5, cls: 'acc', inner: `<b class="num" style="font-size:13px">${me.dailyDone}/${me.dailyGoal}</b>` })}
          <span class="grow"><b class="t-label">${t('مهام اليوم', "Today's quests")}</b><span class="t-micro c2" style="display:block">${t(`أنجزت ${qd} من 3 · السلسلة تبقى بمحطة واحدة`, `${qd} of 3 done · one station keeps the streak`)}</span><span class="qs">${q.map((x) => `<i class="${x.done >= x.of ? 'on' : ''}"></i>`).join('')}</span></span>
          ${gift ? `<span class="gift" aria-hidden="true">${gift}</span>` : ic('chevF', 's20 c3')}
        </button>
        ${unitBanner('g9')}
        ${pathHTML('g9')}
      </div>
      ${JUMP()}`;
  }

  function homeBac() {
    const me = EM.me(), s = curStation(), tg = EM.stationTarget(s);
    const view = EM.st.homeView || 'path';
    const u = pathUnit('bac');
    let body = '';
    if (view === 'path') body = pathHTML('bac');
    if (view === 'map') body = `<div class="pad mt4">${prioCard()}</div>${mosaicHTML('bac', true)}<div class="pad mt4">${ui.btn(t('خريطة المهارات كاملة', 'Full skill map'), { kind: 'out', block: true, go: 'skillmap', icon: 'mosaic' })}</div>`;
    if (view === 'plan') body = planMini();
    const ava = EM.st.presence.bac !== 'hidden' ? ui.cmp('idle', { size: 42, crop: 'bust' }) : '';
    const q3 = (go, art, icon, cls, v, label) => `<button data-go="${go}"><span class="art-slot">${ill(art, 38) || `<span class="${cls}">${ic(icon)}</span>`}</span><b>${n(v)}</b><small>${label}</small></button>`;
    return `<div class="home-head">
        ${ava ? `<button class="hm-ava" data-go="profile" aria-label="${t('شخصيتي', 'My character')}">${ava}</button>` : ''}
        <div class="hi"><small>${greet()}</small><b>${T(me.name)}</b></div>
        ${counter('calendar', 'calendar', `${me.rhythm[0]}/${me.rhythm[1]}`, { go: 'streak', label: t('الإيقاع الأسبوعي', 'Weekly rhythm'), cls: 'rhythm' })}
        ${counter('gem', 'gem', EM.st.gems.bac, { go: 'gems', label: t('الجواهر', 'Gems'), cls: 'gem' })}
      </div>
      <div class="scr-body" style="padding-top:0">
        <section class="hm-ready" aria-label="${t('الجاهزية', 'Readiness')}">
          <button class="hm-dial" data-open="readiness-info" aria-label="${t('الجاهزية', 'Readiness')} ${me.readiness}%">${ui.ring(me.readiness / 100, { size: 96, sw: 8, inner: `<b>${me.readiness}<small>%</small></b><span>${t('جاهزية', 'ready')}</span>` })}</button>
          <div class="hm-cd">
            <span class="overline">${t('على الامتحان', 'Until the exam')}</span>
            <div class="big"><b class="num">${me.examDays}</b><span>${t('يومًا', 'days')}</span></div>
            <span class="dt">${T(me.examDate)}</span>
            <div class="row gap2 mt2"><span class="tag ok">${ic('trendup')}${EM.sgn(me.readinessDelta, '%')} ${t('هذا الأسبوع', 'this week')}</span><button class="ibtn" style="width:36px;height:36px" data-open="readiness-info" aria-label="${t('كيف تُحسب الجاهزية؟', 'How is readiness computed?')}">${ic('info', 's18 c3')}</button></div>
            ${ill('hourglass', 40) ? `<span class="hg" aria-hidden="true">${ill('hourglass', 40)}</span>` : ''}
          </div>
        </section>
        <section class="hm-nb" style="--pattern:${PATTERN}">
          <div class="overline">${t('الخطوة التالية', 'Next step')}</div>
          <h2>${T(s)}</h2>
          <p>${T(s.sec)}</p>
          <div class="hm-meta"><span class="hm-chip">${ic('clock', 's16')}${n(s.min)} ${t('دقائق', 'min')}</span><span class="hm-chip">${ic('trendup', 's16')}${EM.sgn(s.gain, '%')} ${t('جاهزية', 'readiness')}</span></div>
          <div class="row mt4">${ui.btn(t('ابدأ', 'Start'), { go: tg.go, p: tg.p, icon: 'play', size: 'lg' })}</div>
          <span class="art-slot" aria-hidden="true">${ill(unitArt('bac', u.book, u), 88, { fb: 'fx', fbCls: 'lg' })}</span>
        </section>
        <div class="hm-q3">
          ${q3('exams', 'exam', 'timer', 'cp', 2, t('امتحانان تجريبيان · آخر علامة 141', '2 mock exams · last 141'))}
          ${q3('smart-review', 'calendar', 'spark', 'cacc', 12, t('مراجعة مستحقة اليوم', 'reviews due today'))}
          ${q3('mistakes', 'notebook', 'notebook', 'cbad', 3, t('أخطاء لم تُصلح', 'unfixed mistakes'))}
        </div>
        <div class="pad mt6">${ui.seg([{ k: 'path', label: t('المسار', 'Path') }, { k: 'map', label: t('الخريطة', 'Map') }, { k: 'plan', label: t('الخطة', 'Plan') }], view, 'view')}</div>
        ${unitBanner('bac')}
        ${body}
      </div>
      ${JUMP()}`;
  }
  /** floating "go to your station" (shown by mountPath when the current station is out of view) */
  const JUMP = () => `<button class="jump" data-dir="down"><span class="d-up" aria-hidden="true">${ic('up', 's18')}</span><span class="d-dn" aria-hidden="true">${ic('down', 's18')}</span>${t('اذهب إلى محطتك', 'Go to your station')}</button>`;
  // subtle eight-point star lattice used on hero surfaces
  const PATTERN = `url(&quot;data:image/svg+xml,${encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="56" height="56" viewBox="0 0 56 56"><g fill="none" stroke="#fff" stroke-width="1.2"><rect x="16" y="16" width="24" height="24" rx="3"/><rect x="16" y="16" width="24" height="24" rx="3" transform="rotate(45 28 28)"/></g></svg>')}&quot;)`;

  function prioCard() {
    return `<div class="card tint hm-prio prio"><span class="art-slot">${ill('target', 54) || `<span class="itile">${ic('target')}</span>`}</span><div class="grow"><b class="t-label">${t('أولوية هذا الأسبوع: الاشتقاق', 'This week: derivatives')}</b><p class="t-body-s c2 mt1">${t('أعلى وزن في الامتحان (18 درجة تقديرية) وما زال 69% منه غير متقن. اللوغاريتم والتكامل بعده لأنهما يعتمدان عليه.', 'The heaviest exam weight (≈18) and 69% not yet mastered. Logarithm and integration come after, because they build on it.')}</p></div></div>`;
  }
  function planMini() {
    const items = [
      { ic: 'book', ar: 'إزالة عدم التعيين 0/0', en: 'Removing 0/0', m: 10, done: false },
      { ic: 'refresh', ar: 'مراجعة: 12 بطاقة مستحقة', en: 'Review: 12 due cards', m: 8, done: false },
      { ic: 'wrench', ar: 'إصلاح: إشارة المشتق', en: 'Fix: sign of the derivative', m: 6, done: true },
    ];
    return `${ui.sec(t('اليوم · 3 مهام · 24 دقيقة', 'Today · 3 tasks · 24 min'), { link: t('الخطة كاملة', 'Full plan'), go: 'plan' })}${ui.list(items.map((x) => ui.li({ icon: x.ic, tile: x.done ? 'ok' : '', title: x.done ? `<s class="c3">${T(x)}</s>` : T(x), sub: `${n(x.m)} ${t('دقائق', 'min')}`, end: x.done ? `<span class="cok">${ic('check')}</span>` : '', chev: !x.done, go: x.done ? null : 'lesson', p: { sid: 'b5' } })))}
    <div class="pad mt4"><div class="card"><div class="row between"><b class="t-label">${t('هذا الأسبوع', 'This week')}</b><span class="t-micro c2">${t('4 من 5 أيام', '4 of 5 days')}</span></div><div class="wk mt3">${D().week.days.map((d, i) => `<div><i class="${i < 3 ? 'on' : ''}${i === 3 ? ' today' : ''}${i === 6 ? ' rest' : ''}">${i < 3 ? ic('check', 's16') : ''}</i>${T(d)}</div>`).join('')}</div></div></div>`;
  }

  /* ════════ Station sheet (every state) ════════ */
  EM.reg({
    id: 'station', sec: 'home', ar: 'تفاصيل المحطة', en: 'Station details', overlay: true, base: 'home', spec: 'SCR-HOME-04',
    states: ['default', 'locked'],
    render(p, c) {
      const id = p.id || (c.state === 'locked' ? (EM.isBac() ? 'b8' : 'g9') : EM.isBac() ? 'b5' : 'g7');
      const s = EM.findStation(id) || curStation();
      const K = T(D().kinds[s.kind]); const tg = EM.stationTarget(Object.assign({}, s, { state: s.state === 'LOCKED' ? 'LOCKED' : s.state }));
      const art = ill(KIND_ILL[s.kind] || 'book', 84);
      const lead = art ? `<span class="hm-st-art art-hero${s.state === 'LOCKED' ? ' locked' : ''}">${art}${ui.tile(s.state, s.kind, { size: 38 })}</span>` : ui.tile(s.state, s.kind, { size: 60 });
      const k = s.sec.stations.findIndex((x) => x.id === s.id), N = s.sec.stations.length;
      const pos = k < 0 ? '' : `<div class="hm-st-pos" style="--zc:${zoneColor(EM.st.stage, s.si || 0)}"><span class="mos" aria-hidden="true">${s.sec.stations.map((x, j) => `<i class="${j === k ? 'me ' : ''}${x.state === 'MASTERED' ? 'gold' : x.state === 'COMPLETED' ? 'on' : ''}"></i>`).join('')}</span><span class="t-micro">${t('المحطة', 'Station')} <span class="num">${k + 1}</span> ${t('من', 'of')} <span class="num">${N}</span> · ${t('بحث', 'Lesson')} <span class="num">${(s.si || 0) + 1}</span></span></div>`;
      const head = `<div class="st-head row" style="gap:var(--s4)">${lead}<div class="grow"><div class="row gap2 wrap">${ui.tag(K, 'pri', ui.KIND_IC[s.kind])}${ui.tag(T(D().stateNames[s.state]), s.state === 'LOCKED' ? '' : s.state === 'MASTERED' ? 'gold' : s.state === 'REVIEW_DUE' ? 'acc' : 'line')}</div><h2 class="mt2">${T(s)}</h2><p class="t-body-s c2">${t('بحث', 'Lesson')}: ${T(s.sec)}</p></div></div>${pos}`;
      let body = '', acts = '';
      const meta = `<div class="hm-rw">${s.min ? `<span>${ic('clock', 's18 c2')}${n(s.min)} ${t('دقائق', 'min')}</span>` : ''}<span>${ill('star', 22) || ic('star', 's18 cgold')}${EM.sgn(s.kind === 'UNIT_TEST' ? 40 : 10, ' XP')}</span><span>${ill('gem', 22) || ic('gem', 's18 cgem')}${EM.sgn(s.kind === 'PRACTICE' ? 5 : 10)}</span></div>`;
      if (s.state === 'LOCKED') {
        body = `<div class="banner mt4">${ic('lock', 's20')}<div>${T(s.why) || t('تُفتح عندما تكمل المحطة التي قبلها.', 'Opens when you finish the station before it.')}</div></div>`;
        const canTest = ['LEARN', 'PRACTICE', 'CHALLENGE', 'QUIZ'].includes(s.kind);
        if (canTest) body += `<div class="card mt3"><div class="row"><span class="hm-li-art">${ill('rocket', 44) || `<span class="itile acc">${ic('bolt')}</span>`}</span><div class="grow"><b class="t-label">${t('تعرف هذا مسبقًا؟', 'Already know this?')}</b><p class="t-body-s c2">${t('اختبار تخطٍّ: 10 أسئلة أصعب، تحتاج 90% لتتخطى. محاولة واحدة كل 24 ساعة.', 'Test-out: 10 harder questions, 90% to skip. One attempt every 24 hours.')}</p></div></div></div>`;
        acts = canTest ? `${ui.btn(t('اختبر نفسك لتتخطى', 'Test out'), { go: 'testout', p: { sid: s.id }, block: true, icon: 'bolt' })}${ui.btn(t('حسنًا', 'OK'), { kind: 'txt', close: true, block: true })}` : ui.btn(t('حسنًا', 'OK'), { kind: 'ton', close: true, block: true });
      } else if (s.state === 'MASTERED') {
        body = `<div class="banner mt4" style="background:var(--gold-cont);align-items:center">${ill('crown', 36) || ic('star', 's20 cgold')}<div>${t('أتقنت هذه المهارة. ستظهر لك مراجعة قصيرة بعد 14 يومًا لتبقى ثابتة.', 'You mastered this skill. A short review appears in 14 days to keep it.')}</div></div>${meta}`;
        acts = ui.btn(t('تدرّب مرة أخرى', 'Practise again'), { kind: 'ton', go: 'lesson', p: { sid: s.id }, block: true, icon: 'refresh' });
      } else if (s.state === 'COMPLETED') {
        body = `<div class="mt4">${ui.stat3([{ v: s.score || '7/8', l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: '5', l: t('من أول مرة', 'first try'), icon: 'bolt', cls: 'cacc' }, { v: '1', l: t('للمراجعة', 'to review'), icon: 'refresh', cls: 'cp' }])}</div>`;
        acts = `${ui.btn(t('أعد المحطة', 'Redo station'), { kind: 'ton', go: tg.go, p: tg.p, block: true, icon: 'refresh' })}`;
      } else if (s.state === 'REVIEW_DUE') {
        body = `<div class="banner acc mt4">${ic('refresh', 's20')}<div>${t('مرّت 7 أيام على آخر تدريب. مراجعة من 4 دقائق تثبّت المهارة قبل أن تنساها.', '7 days since you practised. A 4-minute review locks it in before it fades.')}</div></div>${meta}`;
        acts = ui.btn(t('ابدأ المراجعة', 'Start review'), { go: 'smart-review', block: true, icon: 'play' });
      } else {
        const loop = [t('سياق', 'Context'), t('مفهوم', 'Concept'), t('مثال', 'Example'), t('تدريب', 'Practice'), t('إصلاح', 'Fix'), t('ملخص', 'Summary')];
        const desc = { QUIZ: t('8 أسئلة بلا تلميحات. يمكنك التنقل بينها ووضع علامة «للمراجعة».', '8 questions without hints. Move between them and flag any for review.'), UNIT_TEST: t('15 سؤالًا. 80% أو أكثر تجعل الوحدة متقنة.', '15 questions. 80% or more masters the unit.'), GAME: t('لعبة تُلعب بالرياضيات نفسها: كل حركة عملية.', 'A game played with the maths itself: every move is an operation.'), FIX: t(`${s.count || 5} أخطاء من دفترك تعود بصيغ جديدة. يُصلح الخطأ عندما تحل صيغة جديدة منه.`, `${s.count || 5} mistakes from your notebook return as new variants. A mistake is fixed when you solve a new one.`) }[s.kind];
        body = `${desc ? `<p class="t-body-s c2 mt4">${desc}</p>` : `<div class="hm-loop loop" aria-label="${loop.join(' · ')}">${loop.map((x) => `<div><i></i>${x}</div>`).join('')}</div>`}${meta}${s.progress ? `<div class="mt4">${ui.bar(s.progress)}<div class="t-micro c2 mt1">${pct(Math.round(s.progress * 100))} ${t('محفوظ. تكمل من حيث توقفت.', 'saved. You continue where you stopped.')}</div></div>` : ''}`;
        acts = ui.btn(s.progress ? t('تابع', 'Continue') : t('ابدأ المحطة', 'Start station'), { go: tg.go, p: tg.p, block: true, size: 'lg', icon: 'play' });
      }
      return `${head}${body}<div class="col gap2 mt6">${acts}</div>`;
    },
  });

  /* ════════ Units / sections sheet ════════ */
  EM.reg({
    id: 'units', sec: 'home', ar: 'اختيار الوحدة', en: 'Choose a unit', overlay: true, base: 'home', spec: 'SCR-HOME-03',
    render() {
      const stage = EM.st.stage; const books = D().curriculum[stage]; const curN = EM.isBac() ? 2 : 1;
      const head = ill('books', 68);
      return `<div class="hm-sh-head"><div class="grow"><h2>${t('الوحدات', 'Units')}</h2><p class="t-body-s c2 mt1">${t('اختر وحدة ليظهر مسارها في الرئيسية.', 'Pick a unit to show its path on Home.')}</p></div>${head ? `<span class="hm-sh-art" aria-hidden="true">${head}</span>` : ''}</div>
      ${books.map((b) => `<div class="overline mt6" style="margin-bottom:8px">${T(b)}</div><div class="col gap2">${b.units.map((u) => { const cur = u.n === curN && b === books[0]; const art = ill(unitArt(stage, b, u), 52); return `<button class="hm-u${cur ? ' is-cur' : ''}${u.soon ? ' is-soon' : ''}" ${u.soon ? 'data-go="soon"' : 'data-close'}${cur ? ' aria-current="true"' : ''}><span class="art-slot">${art || ui.ring(u.p, { size: 40, sw: 4, inner: `<b class="num" style="font-size:12px">${u.n}</b>` })}</span><span class="tx grow"><b>${art ? `<span class="num c3">${u.n}</span> · ` : ''}${T(u)}</b><small>${u.soon ? t('قيد الإعداد', 'In preparation') : `${pct(Math.round(u.p * 100))} ${t('مكتمل', 'complete')}${u.w ? ` · ${t('وزن تقديري', 'est. weight')} ${n(u.w)}` : ''}`}</small>${u.soon ? '' : ui.bar(u.p, cur ? '' : 'thin')}</span>${u.soon ? ui.tag(t('قريبًا', 'Soon'), 'line') : cur ? ui.tag(t('الحالية', 'Current'), 'pri') : ''}</button>`; }).join('')}</div>`).join('')}`;
    },
  });

  /* ════════ Path as list ════════ */
  EM.reg({
    id: 'path-list', sec: 'home', ar: 'المسار كقائمة', en: 'Path as a list', tab: 'home', spec: 'SCR-HOME-05',
    render() {
      const stage = EM.st.stage; const u = pathUnit(stage); const art = ill(unitArt(stage, u.book, u), 60);
      return ui.page({ title: t('المسار كقائمة', 'Path as a list'), body: `<div class="pad"><div class="card hm-pl-intro">${art ? `<span class="art-slot" aria-hidden="true">${art}</span>` : ''}<div class="grow"><span class="overline">${t('الوحدة', 'Unit')} ${n(u.n)}</span><b class="t-label" style="display:block">${T(u)}</b><p class="t-body-s c2 mt1">${t('المحطات نفسها بالترتيب نفسه، في قائمة أسهل للقراءة بالخط الكبير وقارئ الشاشة.', 'The same stations in the same order, as a list that reads better at large text and with a screen reader.')}</p></div></div></div>${pathListHTML(stage)}` });
    },
  });

  /* ════════ Daily tasks / quests ════════ */
  const QUEST_ILL = { check: 'target', wrench: 'magnifier', refresh: 'hourglass', focus: 'timer' };
  EM.reg({
    id: 'tasks', sec: 'home', ar: 'مهام اليوم', en: "Today's quests", tab: 'home', spec: 'SCR-HOME-07',
    states: ['default', 'success'],
    render(p, c) {
      const qs = D().quests[EM.st.stage].map((q) => (c.state === 'success' ? Object.assign({}, q, { done: q.of }) : q));
      const all = qs.every((q) => q.done >= q.of);
      const nd = qs.filter((q) => q.done >= q.of).length;
      const gift = ill('gift', 64), gems = ill('gems', 64);
      const head = all
        ? `<div class="celebrate"><div class="hm-cel art-hero">${ui.cmp('celebrate', { size: 112, force: true, crop: 'half' })}${gems ? `<span class="side" aria-hidden="true">${gems}</span>` : ''}</div><h2 class="t-h1">${t('أنجزت مهام اليوم', "Today's quests done")}</h2><p class="c2 t-body-s">${t('+15 جوهرة. عُد غدًا لمهام جديدة.', '+15 gems. New quests tomorrow.')}</p></div>`
        : `<div class="pad"><div class="card tint hm-tk">${ui.ring(nd / 3, { size: 56, sw: 6, cls: 'acc', inner: `<b class="num">${nd}/3</b>` })}<div class="grow"><b class="t-label">${t('أكمل المهام الثلاث', 'Finish all three')}</b><p class="t-body-s c2">${t('مكافأة اليوم +15 جوهرة. الحد اليومي 40 جوهرة.', "Today's reward +15 gems. Daily cap 40.")}</p></div>${gift ? `<span class="art-slot" aria-hidden="true">${gift}</span>` : ''}</div></div>`;
      const lead = (q) => { const a = ill(QUEST_ILL[q.icon] || 'target', 40); return a ? `<span class="hm-li-art">${a}</span>` : `<span class="itile ${q.done >= q.of ? 'ok' : 'acc'}">${ic(q.icon)}</span>`; };
      return ui.page({
        title: t('مهام اليوم', "Today's quests"), acts: [{ icon: 'info', open: 'readiness-info', p: { topic: 'quests' }, label: t('عن المهام', 'About quests') }],
        body: `${head}${ui.sec(t('اليوم', 'Today'))}${ui.list(qs.map((q) => ui.li({ lead: lead(q), title: T(q), sub: `<span class="num">${q.done}/${q.of}</span>`, end: q.done >= q.of ? `<span class="cok">${ic('check')}</span>` : ui.btn(t('ابدأ', 'Go'), { kind: 'ton', size: 'sm', go: q.icon === 'wrench' ? 'mistakes' : q.icon === 'refresh' ? 'smart-review' : q.icon === 'focus' ? 'focus' : 'lesson', p: { sid: EM.isBac() ? 'b5' : 'g7' } }), chev: false })))}
        ${ui.sec(t('مهمة الأسبوع', 'Weekly quest'))}<div class="pad"><div class="card"><div class="row"><span class="hm-li-art">${ill('trophy', 46) || `<span class="itile gold">${ic('trophy')}</span>`}</span><div class="grow"><b class="t-label">${EM.isBac() ? t('أنهِ امتحانًا تجريبيًا', 'Finish a mock exam') : t('أتقن مهارتين جديدتين', 'Master two new skills')}</b><div class="mt2">${ui.bar(EM.isBac() ? 0 : 0.5, 'gold')}</div></div><span class="num t-label-s">${EM.isBac() ? '0/1' : '1/2'}</span></div></div></div>`,
      });
    },
  });

  /* ════════ Skill mosaic (HOME-06): clay octagon nodes, one terrace per unit ════════ */
  const skTile = (l, o = {}) => `<${o.tag || 'span'} class="hm-skt l${l}${o.weak ? ' weak' : ''}"${o.attrs || ''}${o.style ? ` style="${o.style}"` : ''}><svg viewBox="0 0 100 100" aria-hidden="true"><path d="${ui.OCT}" class="b" transform="translate(0 7)"/><path d="${ui.OCT}" class="t"/><path d="${ui.OCT}" class="s"/></svg>${l === 4 ? `<span class="g"><svg viewBox="0 0 28 28" aria-hidden="true"><g fill="currentColor"><rect x="7" y="7" width="14" height="14" rx="2"/><rect x="7" y="7" width="14" height="14" rx="2" transform="rotate(45 14 14)"/></g></svg></span>` : ''}</${o.tag || 'span'}>`;
  const SW = (l) => ['background:var(--surface-2);border:1.5px dashed var(--line-2);box-shadow:none', 'background:color-mix(in srgb,var(--pri) 20%,var(--surface))', 'background:color-mix(in srgb,var(--pri) 48%,var(--surface))', 'background:var(--pri)', 'background:var(--gold)'][l];
  function mosaicHTML(stage, compact) {
    const units = D().skills[stage];
    return `<div class="pad mt4 hm-sk">${units.map((u, ui2) => { const art = ill(SK_ART[stage][ui2], 34); const strong = u.s.filter((l) => l >= 3).length; return `<div class="hm-sk-u"><div class="hm-sk-h">${art ? `<span class="art-slot" aria-hidden="true">${art}</span>` : ''}<div><b>${T(u.u)}</b>${u.w ? `<small>${t('وزن', 'weight')} ${n(u.w)}</small>` : ''}</div><span class="cnt" dir="ltr">${strong}/${u.s.length}</span></div><div class="hm-sk-g">${u.s.map((l, k) => skTile(l, { tag: 'button', weak: u.weak && u.weak.includes(k), attrs: ` data-open="skill" data-p='${JSON.stringify({ u: ui2, k })}' aria-label="${EM.esc(T(u.u))} · ${EM.esc(T(EM.MASTERY[l]))}"` })).join('')}</div></div>`; }).join('')}
    ${compact ? '' : ''}<div class="legend">${[0, 1, 2, 3, 4].map((l) => `<span><i class="m${l}" style="${SW(l)}"></i>${T(EM.MASTERY[l])}</span>`).join('')}<span><i style="background:var(--bad);border-radius:50%"></i>${t('ضعف', 'Weak')}</span></div></div>`;
  }
  EM.mosaicHTML = mosaicHTML;
  EM.reg({
    id: 'skillmap', sec: 'progress', ar: 'خريطة المهارات', en: 'Skill map', tab: 'me', spec: 'SCR-HOME-06 · PRG-02',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ title: t('خريطة المهارات', 'Skill map'), body: ui.empty({ mood: 'wave', art: ill('skillmap', 120) ? `<div class="art art-hero">${ill('skillmap', 120)}</div>` : '', title: t('خريطتك تبدأ مع أول محطة', 'Your map starts with your first station'), body: t('كل مهارة بلاطة. البلاطة تمتلئ كلما ثبتت المهارة، وتصبح ذهبية عند الإتقان.', 'Every skill is a tile. It fills as the skill settles and turns gold when mastered.'), btn: { label: t('ابدأ أول محطة', 'Start your first station'), go: 'lesson', p: {} } }) });
      const sk = EM.me().skills;
      let summary;
      if (EM.isBac()) summary = `<div class="pad">${prioCard()}</div>`;
      else {
        const lv = [['mastered', 4], ['proficient', 3], ['familiar', 2], ['started', 1], ['none', 0]];
        const tot = lv.reduce((a, [k]) => a + (sk[k] || 0), 0) || 1;
        const art = ill('skillmap', 64);
        summary = `<div class="pad"><div class="card hm-sk-sum"><div class="row">${art ? `<span aria-hidden="true">${art}</span>` : ''}<div class="grow"><b class="t-h2"><span class="num">${tot}</span> ${t('مهارة في هذه الوحدات', 'skills in these units')}</b><div class="stk" role="img" aria-label="${lv.map(([k, l]) => `${T(EM.MASTERY[l])} ${sk[k] || 0}`).join(' · ')}">${lv.filter(([k]) => sk[k]).map(([k, l]) => `<i style="width:${((sk[k] / tot) * 100).toFixed(1)}%;${SW(l)};border:0"></i>`).join('')}</div></div></div>
          <div class="kp4">${['mastered', 'proficient', 'familiar', 'started'].map((k, i) => `<div>${skTile(4 - i)}<b class="num">${sk[k]}</b><small>${T(EM.MASTERY[4 - i])}</small></div>`).join('')}</div></div></div>`;
      }
      return ui.page({ title: t('خريطة المهارات', 'Skill map'), large: true, sub: EM.isBac() ? t('كل بلاطة مهارة. الوزن تقديري حتى يُعتمد توزيع العلامات (D-011).', 'Every tile is a skill. Weights are estimates until the mark split is confirmed (D-011).') : t('كل بلاطة مهارة من منهجك، تمتلئ كلما ثبتت.', 'Every tile is a skill from your syllabus; it fills as it settles.'), body: `${summary}${mosaicHTML(EM.st.stage)}` });
    },
  });
  EM.reg({
    id: 'skill', sec: 'progress', ar: 'تفاصيل مهارة', en: 'Skill detail', overlay: true, base: 'skillmap', spec: 'SCR-PRG-03',
    render(p) {
      const u = D().skills[EM.st.stage][p.u || (EM.isBac() ? 2 : 0)]; const k = p.k ?? (EM.isBac() ? 3 : 2); const l = u.s[k] ?? 2;
      const names = EM.isBac() ? [t('قواعد الاشتقاق', 'Derivative rules'), t('اشتقاق المركب', 'Chain rule'), t('معادلة المماس', 'Tangent line'), t('إشارة المشتق', 'Sign of the derivative'), t('جدول التغيرات', 'Variation table'), t('القيم الحدية', 'Extrema'), t('التقعر', 'Concavity'), t('مسائل أمثلة', 'Optimisation')] : [t('الأعداد الطبيعية', 'Natural numbers'), t('القاسم المشترك الأكبر', 'GCD'), t('اختزال الكسر', 'Reducing fractions'), t('مقارنة الكسور', 'Comparing fractions'), t('جمع الكسور', 'Adding fractions'), t('الجذر التربيعي', 'Square root'), t('تبسيط الجذور', 'Simplifying roots'), t('الأعداد الحقيقية', 'Real numbers')];
      const weak = u.weak && u.weak.includes(k);
      return `<div class="row">${skTile(l, { style: 'width:52px;flex:none' })}<div class="grow"><span class="overline">${T(u.u)}</span><h2>${names[k] || names[0]}</h2></div></div>
      <div class="mt4">${ui.stat3([{ v: T(EM.MASTERY[l]), l: t('المستوى', 'Level') }, { v: pct([0, 40, 72, 88, 100][l]), l: t('آخر 6 محاولات', 'Last 6 tries') }, { v: l ? t('بعد 3 أيام', 'In 3 days') : '—', l: t('المراجعة', 'Review') }])}</div>
      ${weak ? `<div class="banner bad mt3">${ic('alert', 's20')}<div>${t('نقطة ضعف: 3 أخطاء في آخر أسبوع، اثنان منها كنت متأكدًا منهما.', 'Weak spot: 3 mistakes this week, two of them when you were sure.')}</div></div>` : ''}
      <p class="t-body-s c2 mt4">${t('ثابتة تعني 85% فأكثر مع إجابتين صحيحتين من أول مرة في يومين مختلفين. المتقنة تحتاج اختبار وحدة أو اختبار تخطٍّ.', 'Proficient means 85%+ with two first-try answers on different days. Mastered needs a unit test or test-out.')}</p>
      <div class="col gap2 mt6">${ui.btn(t('تدرّب الآن · 5 دقائق', 'Practise now · 5 min'), { go: 'lesson', p: { sid: EM.isBac() ? 'b6' : 'g8' }, block: true, icon: 'play' })}${ui.btn(t('افتح مرجع البحث', 'Open lesson reference'), { kind: 'txt', go: 'lesson-ref', block: true })}</div>`;
    },
  });

  /* ════════ Info sheet (readiness, quests) ════════ */
  EM.reg({
    id: 'readiness-info', sec: 'home', ar: 'كيف تُحسب الجاهزية', en: 'How readiness works', overlay: true, base: 'home', stages: ['g9', 'bac'], spec: 'InfoSheet',
    render(p) {
      if (p.topic === 'quests' || !EM.isBac()) { const a = ill('target', 80); return `${a ? `<span class="hm-info-art art-hero" aria-hidden="true">${a}</span>` : `<span class="itile acc">${ic('tasks')}</span>`}<h2 class="mt3">${t('عن مهام اليوم', 'About quests')}</h2><p class="t-body-s c2 mt2">${t('ثلاث مهام قصيرة كل يوم تكافئ التعلّم الحقيقي: إكمال محطة، وإصلاح الأخطاء، والمراجعة في وقتها. لا مهام لفتح التطبيق فقط، ولا خسارة إن فاتتك.', 'Three short quests a day reward real learning: finishing a station, fixing mistakes, reviewing on time. Nothing for just opening the app, and nothing lost if you miss them.')}</p><div class="mt6">${ui.btn(t('فهمت', 'Got it'), { kind: 'ton', close: true, block: true })}</div>`; }
      const a = ill('chart', 80);
      return `${a ? `<span class="hm-info-art art-hero" aria-hidden="true">${a}</span>` : `<span class="itile">${ic('info')}</span>`}<h2 class="mt3">${t('كيف تُحسب جاهزيتك؟', 'How is readiness computed?')}</h2>
      <p class="t-body-s c2 mt2">${t('متوسط إتقانك لكل وحدة، موزونًا بوزنها التقديري في الامتحان. هي تقدير يساعدك على ترتيب دراستك، وليست وعدًا بعلامة.', 'Your mastery of each unit, weighted by its estimated exam weight. It is an estimate to order your study, not a promised mark.')}</p>
      <div class="card flat mt4">${EM.MB(String.raw`\text{${t('الجاهزية', 'Readiness')}} = \frac{\sum w_{i}\cdot m_{i}}{\sum w_{i}}`)}</div>
      <p class="t-micro c3 mt3">${t('الأوزان تُعتمد بعد مراجعة توزيع العلامات في الدورات الأخيرة (القرار D-011).', 'Weights are confirmed after reviewing recent official mark splits (decision D-011).')}</p>
      <div class="mt6">${ui.btn(t('فهمت', 'Got it'), { kind: 'ton', close: true, block: true })}</div>`;
    },
  });
})();
