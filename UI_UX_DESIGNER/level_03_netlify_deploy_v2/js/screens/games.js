/* EN.MATH L3 · Games: hub, intro, nine short playable rounds and the result screen. EDU §9 games table.
   G9 stage: G1 G2 G3 G5 G6 G10 · BAC: G4 G7 G9 (+ G8 صيّاد الأخطاء = error-hunter in review.js).
   Forgiving by design: every round teaches (wrong picks show why), no harsh timers, no hearts, no leaderboards;
   energy is spent only when a round is finished, and learning itself never needs energy. */
(function () {
  const { t, T, ui, ic, M, MB, n } = EM;
  const A = (ar, en) => ({ ar, en });
  const L = 'ABCD';

  EMI.add('gm-ship', EMI.P('M3 15.5h18l-2.6 4.5H5.6z M12 15.5V3.5 M12 4.5l6.5 9H12'));
  EMI.add('gm-maze', '<rect x="3.5" y="3.5" width="17" height="17" rx="3"/>' + EMI.P('M8.5 3.5v8h4 M15.5 20.5v-8h-3 M3.5 16h5 M20.5 8h-5'));
  EMI.add('gm-chain', EMI.P('M9.5 14.5l5-5 M8 11.5l-2 2a3 3 0 0 0 4.2 4.3l2-2 M16 12.5l2-2A3 3 0 0 0 13.8 6.2l-2 2'));

  EM.css(`
  /* each game has its own colour (--gc light/base/shade/deep from the art palette) and illustration */
  .gm-feat { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); color: #fff; display:flex; gap: var(--s3); align-items:center; position:relative; overflow:hidden; background: linear-gradient(150deg, var(--gcd, var(--pri)) 0%, var(--gcx, var(--pri-2)) 100%); box-shadow: 0 18px 34px -18px var(--gcx, var(--pri)), inset 0 1px 0 rgb(255 255 255 / .22); }
  .gm-feat::before { content:''; position:absolute; width: 240px; height: 240px; border-radius:50%; inset-inline-end: -70px; top: -90px; background: radial-gradient(closest-side, color-mix(in srgb, var(--gc, #fff) 70%, transparent), transparent); opacity:.7; }
  .gm-feat > * { position:relative; }
  .gm-feat .tx { flex:1; min-width:0; }
  .gm-feat .overline { color: rgb(255 255 255 / .8); }
  .gm-feat h2 { font: 600 var(--t-h1)/1.25 var(--f-display); margin-top: 2px; }
  .gm-feat p { font-size: var(--t-label-s); opacity:.9; margin-top: 2px; }
  .gm-feat .btn { background: #fff; color: var(--gcx, var(--pri)); margin-top: var(--s3); box-shadow: 0 8px 16px -8px rgb(0 0 0 / .4); }
  .gm-feat .aw { flex:none; margin-block: -14px; margin-inline: -4px -8px; filter: drop-shadow(0 12px 14px rgb(0 0 0 / .28)); }
  .gm-art { width: 64px; height: 64px; position:relative; display:grid; place-items:center; flex:none; }
  .gm-art svg.o { position:absolute; inset:0; width:100%; height:100%; }
  .gm-art .ico { position:relative; }
  .gm-feat .gm-art { width: 92px; height: 92px; }
  .gm-grid { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .gm-card { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-lg); padding: 0; overflow:hidden; display:flex; flex-direction:column; align-items:stretch; text-align:start; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-sm); }
  .gm-card:hover { box-shadow: var(--hl), var(--e2); }
  .gm-card:active { transform: scale(.97); }
  .gm-card .stg { height: 108px; position:relative; display:grid; place-items:center; overflow:hidden; background: radial-gradient(120% 100% at 30% 0%, color-mix(in srgb, var(--gcl) 80%, #fff) 0%, var(--gc) 100%); }
  .gm-card .stg::before { content:''; position:absolute; inset:0; background-image: radial-gradient(circle, rgb(255 255 255 / .35) 1.2px, transparent 1.6px); background-size: 14px 14px; opacity:.5; }
  .gm-card .stg::after { content:''; position:absolute; bottom: 10px; width: 70px; height: 10px; border-radius:50%; background: radial-gradient(closest-side, rgb(0 0 0 / .22), transparent); }
  [data-theme=dark] .gm-card .stg { background: radial-gradient(120% 100% at 30% 0%, color-mix(in srgb, var(--gc) 52%, var(--surface)) 0%, color-mix(in srgb, var(--gcd) 46%, var(--surface)) 100%); }
  [data-stage=bac] .gm-card .stg { background: linear-gradient(165deg, color-mix(in srgb, var(--gc) 26%, var(--surface)) 0%, color-mix(in srgb, var(--gc) 10%, var(--surface)) 100%); }
  [data-stage=bac] .gm-card .stg::before { opacity: .0; }
  .gm-card .stg > * { position:relative; z-index:1; transition: transform var(--d-md) var(--e-spring2); }
  .gm-card:active .stg > * { transform: scale(.93) translateY(2px); }
  .gm-card .tx { padding: var(--s3); display:flex; flex-direction:column; gap: 4px; flex:1; }
  .gm-card b { font-size: var(--t-label); font-weight:600; line-height:1.3; }
  .gm-card small { font-size: var(--t-micro); color: var(--ink-2); line-height:1.4; }
  .gm-card .best { margin-top:auto; padding-top: 4px; display:inline-flex; align-items:center; gap:4px; font: 600 var(--t-micro) var(--f-latin); color: color-mix(in srgb, var(--gcd) 75%, var(--ink)); }
  [data-theme=dark] .gm-card .best { color: color-mix(in srgb, var(--gcl) 70%, var(--ink)); }
  .gm-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s1); padding: var(--s4) var(--gutter) var(--s2); }
  .gm-ih { margin: var(--s2) var(--gutter) 0; border-radius: var(--r-xl); height: 196px; position:relative; overflow:hidden; display:grid; place-items:center; background: radial-gradient(120% 110% at 28% 0%, var(--gcl) 0%, var(--gc) 52%, var(--gcd) 100%); box-shadow: 0 20px 36px -20px var(--gcx), inset 0 1px 0 rgb(255 255 255 / .3); }
  [data-stage=bac] .gm-ih { background: radial-gradient(120% 110% at 28% 0%, color-mix(in srgb, var(--gcl) 60%, var(--surface)) 0%, color-mix(in srgb, var(--gc) 38%, var(--surface)) 100%); box-shadow: var(--hl), var(--e1); border: 1px solid var(--line); }
  .gm-ih::before { content:''; position:absolute; inset:0; background-image: radial-gradient(circle, rgb(255 255 255 / .3) 1.3px, transparent 1.8px); background-size: 16px 16px; -webkit-mask: radial-gradient(closest-side, transparent 30%, #000 90%); mask: radial-gradient(closest-side, transparent 30%, #000 90%); }
  .gm-ih::after { content:''; position:absolute; bottom: 20px; width: 110px; height: 16px; border-radius:50%; background: radial-gradient(closest-side, rgb(0 0 0 / .25), transparent); }
  .gm-ih > .aw { position:relative; z-index:1; animation: pop var(--d-xl) var(--e-spring2) both; }
  .gm-ih .gm-art { width: 120px; height: 120px; }
  .gm-rules { counter-reset: r; display:flex; flex-direction:column; gap: var(--s3); }
  .gm-rules li { list-style:none; display:flex; gap: var(--s3); align-items:flex-start; font-size: var(--t-body-s); line-height:1.55; }
  .gm-rules li::before { counter-increment: r; content: counter(r); width:28px; height:28px; border-radius: 9px; background: linear-gradient(160deg, var(--gc, var(--pri)), var(--gcd, var(--pri))); color: #fff; display:grid; place-items:center; font: 700 12px var(--f-latin); flex:none; box-shadow: 0 6px 12px -6px var(--gcd, var(--pri)); }
  [data-stage=bac] .gm-rules li::before { background: color-mix(in srgb, var(--gc, var(--pri)) 18%, var(--surface)); color: color-mix(in srgb, var(--gcx, var(--pri)) 80%, var(--ink)); box-shadow:none; }
  [data-theme=dark][data-stage=bac] .gm-rules li::before { color: var(--gcl); }
  .gm-play .btn-pri:not(.btn-ink) { background-color: var(--gcd, var(--pri)); color: #fff; box-shadow: inset 0 -2px 0 rgb(0 0 0 / .16), 0 8px 18px -10px var(--gcd, var(--pri)); }
  [data-stage=bac] .gm-play .btn-pri { background-color: var(--pri); color: var(--on-pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .scr.gm-play { background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 13%, var(--bg)) 0px, var(--bg) 280px); }
  [data-stage=bac] .scr.gm-play { background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 6%, var(--bg)) 0px, var(--bg) 220px); }
  .scr.gm-play .scr-foot { background: transparent; }
  .gm-id { display:flex; align-items:center; justify-content:center; gap: 6px; margin: 0 auto; width: max-content; max-width: 100%; padding: 4px 12px 4px 6px; border-radius: var(--r-full); background: color-mix(in srgb, var(--gc, var(--pri)) 14%, var(--surface)); border: 1px solid color-mix(in srgb, var(--gc, var(--pri)) 26%, var(--line)); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); }
  .gm-id .art, .gm-id .ico { flex:none; }
  .gm-top .gm-dots { display:flex; gap: 6px; flex:1; justify-content:center; }
  [dir=rtl] .gm-top .gm-dots { direction: rtl; }
  .gm-dots i { width: 10px; height: 10px; border-radius: 50%; background: var(--surface-3); transition: all var(--d-md) var(--e-spring); }
  .gm-dots i.now { background: var(--gc, var(--pri)); transform: scale(1.3); box-shadow: 0 0 0 3px color-mix(in srgb, var(--gc, var(--pri)) 25%, transparent); } .gm-dots i.ok { background: var(--ok); } .gm-dots i.bad { background: var(--acc); }
  .gm-score { min-width: 64px; height: 36px; border-radius: var(--r-full); background: var(--surface); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); display:inline-flex; align-items:center; justify-content:center; gap:4px; font: 700 var(--t-label-s) var(--f-latin); padding: 0 10px; }
  .gm-score .ico { color: var(--gold); }
  .gm-score.pop { animation: pulse var(--d-lg) var(--e-spring); }
  .gm-body { padding: var(--s3) var(--gutter) 150px; }
  .gm-prompt { font: 600 var(--t-h2)/1.4 var(--f-display); text-align:center; margin: var(--s3) 0 var(--s3); text-wrap: balance; }
  .gm-vis { margin-bottom: var(--s4); animation: fade-up var(--d-md) var(--e-dec) both; }
  .gm-vis .nline .g-pl { font: 700 13px var(--f-latin); fill: var(--ink); }
  .gm-vis .nline .nl-pt.gm-c { fill: var(--surface); stroke: var(--ink-2); stroke-width: 2.2; }
  .gm-vis .nline .nl-pt.ok { stroke: var(--ok); } .gm-vis .nline .nl-pt.bad { stroke: var(--bad); }
  .gm-opts { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s2); }
  .gm-opts.one { grid-template-columns: 1fr; }
  .gm-opts.four { grid-template-columns: repeat(4, 1fr); }
  .gm-opts.three { grid-template-columns: repeat(3, 1fr); }
  .gm-opt { min-height: 64px; border-radius: var(--r-md); border: 1.5px solid var(--line-2); background: var(--surface); display:flex; align-items:center; justify-content:center; gap: var(--s2); padding: var(--s2); font-weight:600; box-shadow: 0 3px 0 var(--line-2); transition: transform var(--d-sm) var(--e-spring), background var(--d-sm), border-color var(--d-sm), box-shadow var(--d-sm); }
  .gm-opt:hover:not([disabled]) { border-color: color-mix(in srgb, var(--gc, var(--pri)) 60%, var(--line-2)); }
  .gm-opt:active:not([disabled]) { transform: translateY(2px); box-shadow: 0 1px 0 var(--line-2); }
  .gm-opt .m { font-size: 1.35rem; }
  .gm-opt.ok { border-color: var(--ok); background: var(--ok-cont); box-shadow: 0 3px 0 var(--ok); animation: pop var(--d-md) var(--e-spring); }
  .gm-opt.bad { border-color: var(--bad); background: var(--bad-cont); box-shadow: 0 3px 0 var(--bad); animation: shake .32s; }
  .gm-opt.dim { opacity: .45; }
  .gm-opt[disabled] { cursor: default; }
  .gm-opt .door { width: 40px; height: 48px; border-radius: 20px 20px 4px 4px; border: 2px solid currentColor; display:grid; place-items:center; color: var(--ink-3); flex:none; background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 12%, transparent), transparent); }
  .gm-doors .gm-opt { justify-content:flex-start; padding-inline: var(--s3); min-height: 72px; }
  .gm-doors .gm-opt .m { margin-inline-start: auto; margin-inline-end: auto; }
  .gm-doors .gm-opt.ok .door { color: var(--ok); }
  .gm-plots .gm-opt { padding: 6px; min-height: 0; }
  .gm-plots .gm-opt { overflow:hidden; } .gm-plots .gm-opt svg { pointer-events:none; overflow:hidden; width:100%; height:auto; display:block; }
  .gm-gates .gm-opt { min-height: 96px; flex-direction:column; }
  .gm-gates .gm-opt:nth-child(3) { grid-column: 1 / -1; min-height: 52px; flex-direction:row; }
  .gm-gates .gm-opt .post { width: 70%; height: 6px; border-radius: 3px; background: color-mix(in srgb, var(--gc, var(--pri)) 40%, var(--surface-2)); }
  .gm-lane { position:relative; height: 96px; border-radius: var(--r-md); background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 14%, var(--surface)), color-mix(in srgb, var(--gc, var(--pri)) 30%, var(--surface))); overflow:hidden; }
  .gm-lane::before { content:''; position:absolute; inset: 0; background-image: repeating-linear-gradient(90deg, transparent 0 22px, color-mix(in srgb, var(--surface) 55%, transparent) 22px 34px); background-size: 34px 6px; background-repeat: repeat-x; background-position: 0 30%; opacity:.7; animation: gm-flow 2.4s linear infinite; }
  .gm-lane::after { content:''; position:absolute; inset: 0; background-image: repeating-linear-gradient(90deg, transparent 0 30px, color-mix(in srgb, var(--surface) 45%, transparent) 30px 40px); background-size: 40px 4px; background-repeat: repeat-x; background-position: 0 72%; opacity:.6; animation: gm-flow 3.2s linear infinite reverse; }
  @keyframes gm-flow { to { background-position-x: 68px; } }
  .gm-boat { position:absolute; left: 50%; bottom: 10px; width: 64px; margin-left: -32px; transition: transform var(--d-xl) var(--e-dec); z-index: 1; animation: breathe 2.6s var(--e-std) infinite; }
  .gm-bal { width: 100%; height: auto; overflow: visible; }
  .gm-bal .beam { transition: transform var(--d-xl) var(--e-spring); transform-origin: 160px 58px; transform-box: view-box; }
  .gm-bal .post { fill: var(--ink-3); } .gm-bal .pan { fill: var(--surface-2); stroke: var(--line-2); stroke-width: 1.5; }
  .gm-bal .pan.ok { fill: var(--ok-cont); stroke: var(--ok); }
  .gm-bal text { font: italic 600 21px var(--f-math); fill: var(--math-ink); }
  .gm-bal text.v { font: 600 15px var(--f-latin); font-style: normal; fill: var(--ink-2); }
  .gm-geo { width: 100%; height: auto; max-height: 200px; overflow: visible; }
  .gm-geo .s { fill: none; stroke: var(--math-ink); stroke-width: 2.4; stroke-linejoin: round; }
  .gm-geo .f { fill: color-mix(in srgb, var(--gc, var(--pri)) 14%, transparent); }
  .gm-geo .a { fill: none; stroke: var(--pri); stroke-width: 1.8; }
  .gm-geo .q { fill: none; stroke: var(--acc); stroke-width: 2.2; }
  .gm-geo text { font: 600 15px var(--f-latin); fill: var(--math-ink); }
  .gm-geo text.qt { fill: var(--acc); font-weight: 700; }
  .gm-geo .tk { stroke: var(--math-ink); stroke-width: 2; }
  .gm-geo .pt { fill: var(--math-ink); }
  .gm-seq { display:flex; flex-wrap:wrap; justify-content:center; gap: var(--s2); direction: ltr; }
  .gm-seq span { min-width: 56px; height: 56px; border-radius: var(--r-sm); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); display:grid; place-items:center; padding: 0 8px; animation: fade-up var(--d-md) var(--e-dec) both; }
  .gm-seq span:nth-child(2) { animation-delay: 60ms } .gm-seq span:nth-child(3) { animation-delay: 120ms } .gm-seq span:nth-child(4) { animation-delay: 180ms } .gm-seq span:nth-child(5) { animation-delay: 240ms } .gm-seq span:nth-child(6) { animation-delay: 300ms }
  .gm-seq span .m { font-size: 1.3rem; }
  .gm-seq span.q { background: var(--acc-cont); border: 2px dashed var(--acc); color: var(--on-acc-cont); font: 700 1.3rem var(--f-latin); box-shadow:none; }
  .gm-seq span.q.ok { background: var(--ok-cont); border: 2px solid var(--ok); }
  .gm-soft { height: 6px; border-radius: 3px; background: var(--surface-2); overflow:hidden; margin-top: var(--s3); }
  .gm-soft i { display:block; height:100%; background: var(--gold); border-radius: 3px; transform-origin: left; animation: gm-shrink 6s linear forwards; }
  [dir=rtl] .gm-soft i { transform-origin: right; }
  @keyframes gm-shrink { to { transform: scaleX(0); } }
  .gm-soft-l { display:flex; justify-content:space-between; font-size: var(--t-micro); color: var(--ink-3); margin-top: 4px; font-weight:600; }
  .gm-rooms { display:flex; align-items:center; justify-content:center; gap: 4px; direction: inherit; margin-bottom: var(--s3); }
  .gm-rooms svg { width: 34px; height: 34px; flex:none; }
  .gm-rooms .r { fill: var(--surface-2); stroke: var(--line-2); stroke-width: 6; }
  .gm-rooms .r.done { fill: var(--ok-cont); stroke: var(--ok); } .gm-rooms .r.miss { fill: var(--acc-cont); stroke: var(--acc); } .gm-rooms .r.now { fill: var(--gc, var(--pri)); stroke: var(--gc, var(--pri)); }
  .gm-rooms i { width: 10px; height: 2px; background: var(--line-2); flex:none; }
  .gm-chase-ctl { display:flex; align-items:center; justify-content:center; gap: var(--s4); margin-top: var(--s3); direction: ltr; }
  .gm-vis[data-g] svg { overflow: hidden; }
  .gm-chase-ctl .xv { min-width: 110px; text-align:center; }
  .gm-chase-ctl .xv b { display:block; font: 600 1.4rem var(--f-math); font-style: italic; direction: ltr; }
  .gm-chase-ctl .xv small { font-size: var(--t-micro); color: var(--ink-3); }
  .gm-chase-ctl .ibtn { width: 56px; height: 56px; }
  .gm-fb { position:absolute; inset: auto 0 0 0; z-index: 30; padding: var(--s4) var(--gutter) calc(var(--inset-bottom) + var(--s4)); border-radius: var(--r-lg) var(--r-lg) 0 0; animation: rise var(--d-lg) var(--e-dec) both; box-shadow: var(--e3); }
  .gm-fb.ok { background: var(--ok-cont); color: var(--on-ok-cont); } .gm-fb.bad { background: var(--acc-cont); color: var(--on-acc-cont); }
  .gm-fb .h { display:flex; align-items:center; gap: var(--s3); }
  .gm-fb .h b { font: 600 var(--t-h2)/1.3 var(--f-display); flex:1; }
  .gm-fb .h .pts { font: 700 var(--t-label-s) var(--f-latin); display:inline-flex; align-items:center; gap:4px; }
  .gm-fb .who { width: 46px; height: 46px; border-radius: 50%; background: rgb(255 255 255 / .55); display:grid; place-items:end center; overflow:hidden; flex:none; animation: pop var(--d-md) var(--e-spring2) both; }
  [data-theme=dark] .gm-fb .who { background: rgb(255 255 255 / .08); }
  .gm-fb p { font-size: var(--t-body-s); line-height: 1.6; margin-top: var(--s2); }
  .gm-fb p .m { color: inherit; }
  .gm-fb .btn { margin-top: var(--s3); }
  /* result */
  .gm-rs { position:relative; width: 250px; height: 176px; display:grid; place-items:end center; margin: 0 auto; isolation:isolate; }
  .gm-rs .rays { position:absolute; inset: -16px 0 -10px; border-radius:50%; background: repeating-conic-gradient(from 0deg, color-mix(in srgb, var(--gc) 26%, transparent) 0 9deg, transparent 9deg 22deg); -webkit-mask: radial-gradient(closest-side, #000 22%, transparent 76%); mask: radial-gradient(closest-side, #000 22%, transparent 76%); animation: spin 32s linear infinite; z-index:-1; }
  .gm-rs .glow { position:absolute; width: 180px; height: 180px; border-radius:50%; bottom: -10px; background: radial-gradient(closest-side, color-mix(in srgb, var(--gc) 30%, transparent), transparent); z-index:-1; }
  .gm-rs .who { animation: fade-up var(--d-xl) var(--e-dec) both; }
  .gm-rs .piece { position:absolute; top: 0; inset-inline-end: 4px; animation: gm-in .8s var(--e-spring2) .25s both; filter: drop-shadow(0 8px 12px rgb(0 0 0 / .18)); }
  @keyframes gm-in { 0% { transform: scale(.3) rotate(-18deg); opacity: 0 } 60% { transform: scale(1.1) rotate(4deg); opacity: 1 } 100% { transform: none } }
  .gm-stars { display:flex; gap: 6px; justify-content:center; }
  .gm-stars svg { width: 34px; height: 34px; animation: gm-in .6s var(--e-spring2) both; }
  .gm-stars svg:nth-child(2) { animation-delay: .5s; width: 40px; height: 40px; margin-top: -6px; } .gm-stars svg:nth-child(3) { animation-delay: .65s; }
  .gm-stars svg:nth-child(1) { animation-delay: .35s; }
  .gm-stars .on { fill: var(--gold); } .gm-stars .off { fill: var(--surface-3); }
  .gm-sc { display:flex; align-items:center; gap: var(--s4); width: 100%; text-align:start; }
  .gm-sc .ring .in b { font: 600 1.6rem/1 var(--f-display); }
  .gm-sc .ls { flex:1; min-width:0; display:flex; flex-direction:column; gap: 8px; }
  .gm-sc .ls div { display:flex; align-items:center; gap: 8px; font-size: var(--t-label-s); color: var(--ink-2); }
  .gm-sc .ls b { font: 600 var(--t-h3, 1.0625rem)/1 var(--f-display); color: var(--ink); font-variant-numeric: tabular-nums; min-width: 2.2em; }
  .gm-sc .ls .ico { width: 20px; height: 20px; }
  [data-motion=reduced] .gm-rs *, [data-motion=reduced] .gm-stars svg, [data-motion=reduced] .gm-ih > .aw, [data-motion=reduced] .gm-fb .who, [data-motion=reduced] .gm-lane::before, [data-motion=reduced] .gm-lane::after { animation: none !important; }
  @media (prefers-reduced-motion: reduce) { .gm-rs *, .gm-stars svg, .gm-ih > .aw, .gm-lane::before, .gm-lane::after { animation: none !important; } }
  `);

  /* ═══════════ catalogue ═══════════ */
  const GAMES = {
    g1: { stage: 'g9', icon: 'numline', tint: 'pri', ar: 'سباق خط الأعداد', en: 'Number-line race', skill: A('موقع الأعداد على المستقيم', 'Placing numbers on the line'), best: 50, rules: [A('يظهر عدد: كسر أو عشري أو جذر.', 'A number appears: a fraction, decimal or root.'), A('اختر النقطة التي تمثّله على المستقيم.', 'Pick the point that shows it on the line.'), A('ست جولات. الخطأ يشرح نفسه ولا يُنهي اللعبة.', 'Six rounds. A wrong pick explains itself and never ends the game.')] },
    g2: { stage: 'g9', icon: 'balance', tint: 'acc', ar: 'ميزان المعادلات', en: 'Equation balance', skill: A('حل معادلات الدرجة الأولى', 'Solving linear equations'), best: 40, rules: [A('على كل كفة طرف من المعادلة.', 'Each pan holds one side of the equation.'), A('اختر قيمة x التي توازن الكفتين.', 'Pick the value of x that balances the pans.'), A('راقب الميزان: يميل نحو الطرف الأثقل.', 'Watch the beam: it tips toward the heavier side.')] },
    g3: { stage: 'g9', icon: 'gm-ship', tint: 'hint', ar: 'سفينة الكسور', en: 'Fraction ship', skill: A('مقارنة الكسور', 'Comparing fractions'), best: 60, rules: [A('أمام السفينة بوابتان، على كل منهما كسر.', 'Two gates ahead, each with a fraction.'), A('قُد السفينة نحو الكسر الأكبر، أو اختر «متساويان».', 'Steer toward the larger fraction, or pick "equal".'), A('الضرب التبادلي أسرع طريقة للمقارنة.', 'Cross-multiplying is the quickest check.')] },
    g5: { stage: 'g9', icon: 'compass', tint: 'gold', ar: 'ألغاز الإنشاء', en: 'Construction puzzles', skill: A('الزوايا في المثلث والدائرة', 'Angles in triangles and circles'), best: 40, rules: [A('شكل هندسي فيه زاوية مجهولة.', 'A figure with one unknown angle.'), A('استنتجها من خواص الشكل، لا بالقياس.', 'Deduce it from the figure, not by measuring.'), A('خمسة ألغاز تزداد صعوبة.', 'Five puzzles, each a little harder.')] },
    g6: { stage: 'g9', icon: 'bolt', tint: 'gem', ar: 'سباق الحساب الذهني', en: 'Mental maths sprint', skill: A('الحساب بالكسور والقوى والجذور', 'Fractions, powers and roots'), best: 95, rules: [A('ثماني عمليات قصيرة تُحسب ذهنيًا.', 'Eight short calculations, done in your head.'), A('الشريط الذهبي يمنح نقاطًا إضافية للسرعة فقط.', 'The gold bar only adds bonus points for speed.'), A('لا شيء يُخصم إذا تأخرت.', 'Nothing is taken away if you are slow.')] },
    g10: { stage: 'g9', icon: 'gm-chain', tint: 'ok', ar: 'سلسلة الأعداد', en: 'Number chain', skill: A('اكتشاف القاعدة في متتالية', 'Spotting a sequence rule'), best: 50, rules: [A('سلسلة أعداد تتبع قاعدة.', 'A chain of numbers follows a rule.'), A('اكتشف القاعدة واختر الحلقة التالية.', 'Find the rule and pick the next link.'), A('القاعدة قد تكون جمعًا أو ضربًا أو مربعات.', 'The rule may add, multiply or square.')] },
    g4: { stage: 'bac', icon: 'target', tint: 'acc', ar: 'مطاردة التوابع', en: 'Function chase', skill: A('حل f(x) = k بيانيًا وجبريًا', 'Solving f(x) = k graphically and algebraically'), best: 40, rules: [A('نقطة تتحرك على منحنى التابع.', 'A point moves along the curve.'), A('حرّكها حتى تلتقط الخط الأفقي y = k.', 'Move it until it catches the line y = k.'), A('محاولتان لكل جولة، ثم يظهر الحل.', 'Two tries per round, then the answer shows.')] },
    g7: { stage: 'bac', icon: 'gm-maze', tint: 'hint', ar: 'متاهة المشتقات', en: 'Derivative maze', skill: A('قواعد الاشتقاق', 'Derivative rules'), best: 50, rules: [A('في كل غرفة تابع وثلاثة أبواب.', 'Each room has a function and three doors.'), A('افتح باب المشتق الصحيح لتتقدم.', 'Open the door with the right derivative to move on.'), A('الباب الخطأ يريك القاعدة، ثم تتابع.', 'A wrong door shows you the rule, then you carry on.')] },
    g9: { stage: 'bac', icon: 'graph', tint: 'pri', ar: 'مطابقة الرسم', en: 'Graph match', skill: A('قراءة منحنيات التوابع المرجعية', 'Reading reference curves'), best: 40, rules: [A('يظهر تابع بصيغته.', 'A function appears by its formula.'), A('اختر منحناه من ثلاثة منحنيات.', 'Pick its curve from three.'), A('انتبه للنهايات والتقاطع مع المحورين.', 'Watch the limits and where it crosses the axes.')] },
    g8: { stage: 'bac', icon: 'search', tint: 'bad', ar: 'صيّاد الأخطاء', en: 'Error hunter', skill: A('اكتشاف الخطأ في حل مكتوب', 'Finding the error in a written solution'), best: 0, go: 'error-hunter', rules: [] },
  };
  EM.GAMES = GAMES;
  const stageGames = () => Object.keys(GAMES).filter((k) => GAMES[k].stage === EM.st.stage);
  EM.st.gameBest = EM.st.gameBest || {};
  const best = (g) => EM.st.gameBest[g] ?? GAMES[g].best;
  const tintVar = (k) => ({ pri: ['var(--pri)', 'var(--on-pri)'], acc: ['var(--acc)', 'var(--on-acc)'], hint: ['var(--hint)', '#fff'], gold: ['var(--gold)', 'var(--ink)'], gem: ['var(--gem)', '#fff'], ok: ['var(--ok)', '#fff'], bad: ['var(--bad)', '#fff'] }[k] || ['var(--pri)', 'var(--on-pri)']);
  const art = (g, size = 's28', inv) => { const [bg, fg] = tintVar(GAMES[g].tint); return `<span class="gm-art"><svg class="o" viewBox="0 0 100 100" aria-hidden="true"><path d="${ui.OCT}" fill="${inv ? 'var(--on-pri)' : bg}" opacity="${inv ? 0.16 : 1}"/><g fill="none" stroke="${inv ? 'var(--on-pri)' : fg}" stroke-width="1.4" opacity=".3"><rect x="27" y="27" width="46" height="46" rx="4"/><rect x="27" y="27" width="46" height="46" rx="4" transform="rotate(45 50 50)"/></g></svg><span style="color:${inv ? 'var(--on-pri)' : fg};display:grid">${ic(GAMES[g].icon, size)}</span></span>`; };
  /** Arabic UI: isolate Latin/maths runs inside plain-text explanations so they read LTR. */
  const iso = (s) => (EM.st.lang !== 'ar' || /</.test(s) ? s : s.replace(/[^\u0600-\u06FF،:]+/g, (run) => { const m = run.match(/^(\s*)(.*?)([\s.]*)$/); return m && /[0-9A-Za-z]/.test(m[2]) ? `${m[1]}<span dir="ltr" style="unicode-bidi:isolate">${m[2]}</span>${m[3]}` : run; }));
  const goFor = (g) => (GAMES[g].go ? { go: GAMES[g].go } : { go: 'game-intro', p: { g } });
  /* visual identity: one art-palette material and one illustration per game */
  const GC = { g1: 'sky', g2: 'coral', g3: 'indigo', g5: 'saffron', g6: 'rose', g10: 'jade', g4: 'coral', g7: 'plum', g9: 'sky', g8: 'indigo' };
  const GILL = { g1: 'rocket', g2: 'algebra', g3: 'fractions', g5: 'geoset', g6: 'lightbulb', g10: 'sequence', g4: 'target', g7: 'derivative', g9: 'function', g8: 'magnifier' };
  const gv = (g) => { const p = (window.EMA && EMA.P[GC[g]]) || ['#B5E2FF', '#5BB4F0', '#2E7FC0', '#1D5A8C']; return `--gc:${p[1]};--gcl:${p[0]};--gcd:${p[2]};--gcx:${p[3]}`; };
  const ILL = (name, o = {}, fb = '') => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, o) : fb);
  const gart = (g, size, fbSize = 's32', inv) => ILL(GILL[g], { size }, art(g, fbSize, inv));
  const tint = (root, g) => { if (root && g) root.style.cssText += ';' + gv(g); };

  /* ═══════════ hub ═══════════ */
  EM.reg({
    id: 'games', sec: 'games', ar: 'الألعاب', en: 'Games', tab: 'home', spec: 'SCR-GAM-01',
    render() {
      const list = stageGames(); const feat = EM.isBac() ? 'g9' : 'g1'; const e = EM.st.energy ?? 4;
      const body = `<section class="gm-feat" style="${gv(feat)}"><div class="tx"><span class="overline">${t('لعبة اليوم · من مسارك', "Today's game · from your path")}</span><h2>${T(GAMES[feat])}</h2><p>${T(GAMES[feat].skill)}</p>${ui.btn(t('العب', 'Play'), Object.assign({ icon: 'play', size: 'sm' }, goFor(feat)))}</div><span class="aw">${gart(feat, 112, 's32', true)}</span></section>
        ${ui.sec(t('كل الألعاب', 'All games'))}
        <div class="gm-grid stagger">${list.map((g) => `<button class="gm-card" style="${gv(g)}"${ui.attrs(goFor(g))}><span class="stg">${gart(g, 84, 's28')}</span><span class="tx"><b>${T(GAMES[g])}</b><small>${T(GAMES[g].skill)}</small>${GAMES[g].go ? `<span class="best">${ic('notebook', 's16')}${t('من دفتر أخطائك', 'From your mistakes')}</span>` : `<span class="best">${ic('star', 's16')}${t('أفضل', 'Best')} ${best(g)}</span>`}</span></button>`).join('')}</div>
        <div class="pad mt4">${ui.banner('info', t('الألعاب تدريب ممتع على مهارات درستها. لا ترتيب ولا منافسة، والطاقة تُصرف عند إنهاء الجولة فقط.', 'Games are playful practice on skills you studied. No ranks, no competition; energy is spent only when you finish a round.'), 'hint')}</div>`;
      return ui.page({ title: t('الألعاب', 'Games'), large: true, sub: EM.isBac() ? t('تدريب قصير على التوابع والاشتقاق.', 'Short practice on functions and derivatives.') : t('جولات قصيرة من خمس دقائق.', 'Short five-minute rounds.'), acts: [ui.counter('energy', `${e}/5`, { open: 'energy', label: t('الطاقة', 'Energy') })], body });
    },
  });

  /* ═══════════ intro ═══════════ */
  EM.reg({
    id: 'game-intro', sec: 'games', ar: 'تعريف اللعبة', en: 'Game intro', tab: 'home', modal: true, cls: 'gm-play', spec: 'SCR-GAM-02',
    states: ['default', 'locked'],
    render(p, c) {
      const g = introG(p);
      const G = GAMES[g]; const e = c.state === 'locked' ? 0 : (EM.st.energy ?? 4);
      const body = `<div class="gm-ih"><span class="aw">${gart(g, 148, 's32')}</span></div><div class="gm-hero"><span class="overline mt2">${T(G.skill)}</span><h1 class="t-h1">${T(G)}</h1></div>
        <div class="pad mt2"><ol class="gm-rules">${G.rules.map((r) => `<li>${T(r)}</li>`).join('')}</ol></div>
        <div class="pad mt6 grid2"><div class="card"><div class="kpi"><b class="num">${best(g)}</b><small>${t('أفضل نتيجة لك', 'Your best')}</small></div></div><button class="card tap" data-open="energy"><div class="kpi"><b class="num">${e}<span class="c3" style="font-size:.5em">/5</span></b><small>${ic('bolt', 's16 cacc')} ${t('طاقة · تُصرف عند الإنهاء', 'energy · spent on finish')}</small></div></button></div>
        ${e === 0 ? `<div class="pad mt3">${ui.banner('energy', t('نفدت طاقة الألعاب، وتعود واحدة بعد 18 دقيقة. التعلم والمراجعة لا يحتاجان طاقة أبدًا.', 'Game energy is out; one comes back in 18 minutes. Learning and review never need energy.'), 'acc')}</div>` : ''}`;
      const foot = e === 0
        ? `<div class="col gap2">${ui.btn(t('تابع التعلّم', 'Keep learning'), { block: true, size: 'lg', icon: 'book', go: 'lesson', p: {} })}${ui.btn(t('مراجعة ذكية', 'Smart review'), { kind: 'txt', block: true, go: 'smart-review' })}</div>`
        : ui.btn(t('العب', 'Play'), { block: true, size: 'lg', icon: 'play', go: 'game-' + g, p: {} });
      return ui.page({ close: true, title: '', body, foot });
    },
    mount(root, p) { tint(root, introG(p)); },
  });
  function introG(p) {
    let g = p.g && GAMES[p.g] ? p.g : (EM.isBac() ? 'g9' : 'g1');
    if (GAMES[g].stage !== EM.st.stage || GAMES[g].go) g = EM.isBac() ? 'g9' : 'g1';
    return g;
  }

  /* ═══════════ round engine ═══════════ */
  const rng = (seed) => () => ((seed = (seed * 16807) % 2147483647) - 1) / 2147483646;
  const shuffle = (arr, r) => arr.map((v) => [r(), v]).sort((a, b) => a[0] - b[0]).map((x) => x[1]);
  const shell = (g) => `<div class="player-top gm-top">${ui.ibtn('close', { act: 'exit', label: t('خروج', 'Exit') })}<div class="gm-dots" data-dots></div><span class="gm-score" data-score>${ic('star', 's16')}<span>0</span></span></div><div class="scr-body gm-body">${g ? `<div class="gm-id">${ILL(GILL[g], { size: 26, anim: false }, ic(GAMES[g].icon, 's16'))}<span>${T(GAMES[g])}</span></div>` : ''}<div data-stage></div></div>`;
  /** G9: the character reacts in the feedback panel; BAC stays quiet */
  const fbWho = (ok) => { if (EM.isBac()) return ''; const c = ui.cmp(ok ? 'correct' : 'cheer', { size: 46, crop: 'bust' }); return c ? `<span class="who">${c}</span>` : ''; };
  const exitAct = () => EM.dialog({ icon: 'game', title: t('تخرج من اللعبة؟', 'Leave the game?'), body: t('لن تخسر شيئًا، والطاقة لا تُصرف إلا عند إنهاء الجولة.', 'You lose nothing; energy is only spent when a round is finished.'), actions: [{ label: t('اخرج', 'Leave'), act: () => EM.back() }, { label: t('تابع اللعب', 'Keep playing'), kind: 'pri' }] });
  function finish(g, ok, total, pts) {
    EM.st.energy = Math.max(0, (EM.st.energy ?? 4) - 1);
    EM.go('game-result', { g, ok, total, pts, prev: best(g) }, { replace: true, anim: 'up' });
  }
  /** rounds: [{prompt, vis, opts:[{h, ok}], cls, why, onPick(vis, k, ok, opts)}] */
  function runRounds(root, g, rounds, o = {}) {
    const S = { i: 0, pts: 0, ok: 0, res: [], t0: 0 };
    const $ = (s) => root.querySelector(s);
    const paint = () => { $('[data-dots]').innerHTML = rounds.map((_, k) => `<i class="${k < S.i ? (S.res[k] ? 'ok' : 'bad') : k === S.i ? 'now' : ''}"></i>`).join(''); $('[data-score] span').textContent = S.pts; };
    function draw() {
      root.querySelectorAll('.gm-fb').forEach((x) => x.remove());
      const r = rounds[S.i]; paint();
      $('[data-stage]').innerHTML = `<p class="gm-prompt">${r.prompt}</p>${r.vis ? `<div class="gm-vis" data-vis>${r.vis}</div>` : ''}<div class="gm-opts ${r.cls || ''}" role="group">${r.opts.map((x, k) => `<button class="gm-opt" data-o="${k}">${x.h}</button>`).join('')}</div>`;
      root.querySelector('.scr-body').scrollTo(0, 0);
      S.t0 = performance.now(); S.locked = false;
      $('[data-stage] .gm-opts').onclick = (e) => {
        const b = e.target.closest('[data-o]'); if (!b || S.locked) return; S.locked = true;
        const k = +b.dataset.o; const ok = !!r.opts[k].ok;
        const bs = [...root.querySelectorAll('[data-o]')];
        bs.forEach((x, j) => { x.disabled = true; if (r.opts[j].ok) x.classList.add('ok'); else if (j === k) x.classList.add('bad'); else x.classList.add('dim'); });
        let gain = 0, fast = false;
        if (ok) { gain = 10; if (o.bonus && performance.now() - S.t0 < 6000) { gain += 5; fast = true; } S.pts += gain; S.ok++; }
        S.res[S.i] = ok;
        r.onPick && r.onPick(root.querySelector('[data-vis]'), k, ok, b);
        const sc = $('[data-score]'); sc.classList.remove('pop'); void sc.offsetWidth; if (ok) sc.classList.add('pop');
        paint();
        feedback(ok, r.why, gain, fast);
      };
    }
    function feedback(ok, why, gain, fast) {
      const last = S.i >= rounds.length - 1;
      const fb = document.createElement('div'); fb.className = `gm-fb ${ok ? 'ok' : 'bad'}`; fb.setAttribute('role', 'status');
      fb.innerHTML = `<div class="h">${fbWho(ok)}<b>${ok ? (fast ? t('صحيح، وسريع', 'Right, and quick') : t('صحيح', 'Right')) : t('ليست هذه', 'Not this one')}</b>${ok ? `<span class="pts">${ic('star', 's16')}${EM.sgn(gain)}</span>` : ''}</div>${why ? `<p>${iso(why)}</p>` : ''}${ui.btn(last ? t('النتيجة', 'See result') : t('التالي', 'Next'), { block: true, size: 'lg', kind: ok ? 'ok' : 'ink', data: { gnext: 1 } })}`;
      root.appendChild(fb);
      fb.querySelector('[data-gnext]').onclick = () => { if (last) return finish(g, S.ok, rounds.length, S.pts); S.i++; draw(); };
      setTimeout(() => fb.querySelector('[data-gnext]')?.focus({ preventScroll: true }), 60);
    }
    draw();
  }

  /* ═══════════ round content ═══════════ */
  const mk = (r, rounds) => rounds.map((x) => { const opts = shuffle(x.opts, r); return Object.assign({}, x, { opts }); });

  // G1 · number line
  function g1(r) {
    const R = [
      ['\\frac{3}{4}', 0.75, [1.5, -0.75, 0.25], A('3/4 بين 0 و1، أقرب إلى 1.', '3/4 sits between 0 and 1, nearer 1.')],
      ['-\\frac{3}{2}', -1.5, [1.5, -0.5, -1.25], A('−3/2 = −1.5، في منتصف المسافة بين −1 و−2.', '−3/2 = −1.5, halfway between −1 and −2.')],
      ['\\sqrt{2}', 1.41, [0.71, 1.9, -1.41], A('√2 ≈ 1.41 لأن 1.4² = 1.96.', '√2 ≈ 1.41 because 1.4² = 1.96.')],
      ['-0.5', -0.5, [0.5, -1.5, -1], A('−0.5 على يسار الصفر بنصف وحدة.', '−0.5 is half a unit left of zero.')],
      ['\\frac{5}{4}', 1.25, [0.8, 1.75, -1.25], A('5/4 = 1 + 1/4.', '5/4 = 1 + 1/4.')],
      ['\\pi-3', 0.14, [1.14, -0.14, 0.86], A('π ≈ 3.14، فـ π − 3 ≈ 0.14: قريب جدًا من الصفر.', 'π ≈ 3.14, so π − 3 ≈ 0.14: very close to zero.')],
    ];
    return R.map(([tex, v, wrong, why]) => {
      const xs = [v, ...wrong].sort((a, b) => a - b);
      const line = (mark) => EMM.numberLine({ min: -2, max: 2, step: 1, points: xs.map((x, i) => ({ x, label: L[i], cls: mark && mark[i] ? mark[i] : 'gm-c' })), alt: 'number line' });
      return { prompt: `${t('أين يقع', 'Where is')} ${M(tex)}${t('؟', '?')}`, vis: `<div class="graph-wrap">${line()}</div>`, cls: 'four', opts: xs.map((x, i) => ({ h: `<b class="num" style="font-size:1.2rem">${L[i]}</b>`, ok: x === v })), why: T(why), noShuffle: true,
        onPick(vis, k, ok, btn) { const i = +btn.textContent.trim().charCodeAt(0) - 65; const mark = xs.map((x, j) => (x === v ? 'ok' : j === i ? 'bad' : '')); vis.innerHTML = `<div class="graph-wrap">${line(mark)}</div>`; } };
    });
  }
  // G2 · balance
  function g2() {
    const R = [
      ['2x+3=11', '2x + 3', '11', (x) => 2 * x + 3, () => 11, 4, [3, 5, 7], A('2x = 8 ومنه x = 4.', '2x = 8, so x = 4.')],
      ['3x-2=10', '3x − 2', '10', (x) => 3 * x - 2, () => 10, 4, [3, 6, 2], A('3x = 12 ومنه x = 4.', '3x = 12, so x = 4.')],
      ['5x+1=16', '5x + 1', '16', (x) => 5 * x + 1, () => 16, 3, [2, 4, 5], A('5x = 15 ومنه x = 3.', '5x = 15, so x = 3.')],
      ['\\frac{x}{2}+3=7', 'x ÷ 2 + 3', '7', (x) => x / 2 + 3, () => 7, 8, [2, 4, 10], A('x/2 = 4 ومنه x = 8.', 'x/2 = 4, so x = 8.')],
      ['4x-7=x+5', '4x − 7', 'x + 5', (x) => 4 * x - 7, (x) => x + 5, 4, [2, 3, 6], A('3x = 12 ومنه x = 4. حدود x تجتمع في طرف واحد.', '3x = 12, so x = 4. Gather the x terms on one side.')],
      ['2(x+1)=14', '2(x + 1)', '14', (x) => 2 * (x + 1), () => 14, 6, [7, 5, 12], A('x + 1 = 7 ومنه x = 6.', 'x + 1 = 7, so x = 6.')],
    ];
    const svg = (l, rr, tilt = 0, lv = '', rv = '', ok) => `<svg class="gm-bal" viewBox="0 0 320 176" dir="ltr" role="img" aria-label="balance"><rect x="156" y="58" width="8" height="98" rx="3" class="post"/><rect x="110" y="152" width="100" height="10" rx="5" class="post"/><circle cx="160" cy="58" r="7" class="post"/>
      <g class="beam" style="transform:rotate(${tilt}deg)"><rect x="24" y="54" width="272" height="8" rx="4" class="post"/><path d="M14 104h104l-10 14H24z" class="pan${ok ? ' ok' : ''}"/><path d="M202 104h104l-10 14H212z" class="pan${ok ? ' ok' : ''}"/><path d="M66 62L20 104M66 62l46 42M254 62l-46 42M254 62l46 42" stroke="var(--ink-3)" stroke-width="1.5" fill="none"/>
      <text x="66" y="96" text-anchor="middle">${l}</text><text x="254" y="96" text-anchor="middle">${rr}</text>${lv !== '' ? `<text x="66" y="138" text-anchor="middle" class="v">= ${lv}</text><text x="254" y="138" text-anchor="middle" class="v">= ${rv}</text>` : ''}</g></svg>`;
    return R.map(([tex, l, rr, fl, fr, ans, wrong, why]) => ({
      prompt: `${t('أي قيمة لـ', 'Which value of')} ${M('x')} ${t('توازن الميزان؟', 'balances the scale?')}`, vis: `<div class="graph-wrap">${svg(l, rr)}</div>${MB(tex).replace('class="mb"', 'class="mb s"')}`, cls: '',
      opts: [ans, ...wrong].map((v) => ({ h: M(`x=${v}`), ok: v === ans, v })), why: T(why),
      onPick(vis, k, ok, btn) { const v = +btn.textContent.replace(/[^0-9.]/g, ''); const a = fl(v), b = fr(v); const tilt = ok ? 0 : Math.max(-14, Math.min(14, (b - a) * 2.4)); const w = vis.querySelector('.graph-wrap'); w.innerHTML = svg(l, rr, 0, a, b, ok); requestAnimationFrame(() => requestAnimationFrame(() => { const beam = w.querySelector('.beam'); if (beam) beam.style.transform = `rotate(${tilt}deg)`; })); },
    }));
  }
  // G3 · fraction ship
  function g3() {
    const R = [[[2, 3], [3, 5], 0], [[5, 8], [3, 4], 1], [[4, 6], [2, 3], 2], [[7, 10], [2, 3], 0], [[3, 7], [4, 9], 1], [[5, 12], [1, 2], 1]];
    const boat = `<svg class="gm-boat" viewBox="0 0 64 56" aria-hidden="true"><path d="M30 6v32" stroke="var(--ink-2)" stroke-width="2.4" stroke-linecap="round"/><path d="M32 8l16 24H32z" fill="var(--surface)" stroke="var(--ink-2)" stroke-width="2" stroke-linejoin="round"/><path d="M29 12L16 32h13z" fill="var(--acc)"/><path d="M6 38h52l-7 12H13z" fill="var(--pri)"/></svg>`;
    return R.map(([a, b, ans]) => {
      const why = `${M(`${a[0]}\\times ${b[1]}=${a[0] * b[1]}`)} ${t('و', 'and')} ${M(`${b[0]}\\times ${a[1]}=${b[0] * a[1]}`)}${ans === 2 ? t('، فهما متساويان.', ', so they are equal.') : t('، فالأكبر ', ', so the larger is ') + M(`\\frac{${(ans ? b : a)[0]}}{${(ans ? b : a)[1]}}`) + '.'}`;
      return { prompt: t('قُد السفينة نحو الكسر الأكبر', 'Steer toward the larger fraction'), vis: `<div class="gm-lane">${boat}</div>`, cls: 'gm-gates', noShuffle: true,
        opts: [{ h: `<span class="post"></span>${M(`\\frac{${a[0]}}{${a[1]}}`)}`, ok: ans === 0 }, { h: `<span class="post"></span>${M(`\\frac{${b[0]}}{${b[1]}}`)}`, ok: ans === 1 }, { h: `${ic('swap', 's20')}${t('متساويان', 'Equal')}`, ok: ans === 2 }], why,
        onPick(vis, k, ok, btn) { const bt = vis.querySelector('.gm-boat'); const lane = vis.getBoundingClientRect(); const br = btn.getBoundingClientRect(); const dx = btn.dataset.o === '2' ? 0 : (br.left + br.width / 2) - (lane.left + lane.width / 2); bt.style.transform = `translate(${dx * 0.8}px, -30px) rotate(${dx > 0 ? 8 : dx < 0 ? -8 : 0}deg)`; } };
    });
  }
  // G5 · angle puzzles
  function g5() {
    const tri = `<svg class="gm-geo" viewBox="0 0 320 190" dir="ltr" role="img" aria-label="triangle"><path d="M40 165 L280 165 L175 35 Z" class="s f"/><path d="M78 165 A38 38 0 0 0 69 141" class="a"/><path d="M246 165 A34 34 0 0 1 259 139" class="a"/><path d="M160 52 A22 22 0 0 0 190 52" class="q"/><text x="88" y="156">50°</text><text x="206" y="156">60°</text><text x="166" y="82" class="qt">?</text></svg>`;
    const line = `<svg class="gm-geo" viewBox="0 0 320 170" dir="ltr" role="img" aria-label="straight line and ray"><path d="M24 140 H296" class="s"/><path d="M160 140 L96 46" class="s"/><path d="M200 140 A40 40 0 0 0 137 106" class="a"/><path d="M128 140 A32 32 0 0 1 142 114" class="q"/><text x="196" y="112">125°</text><text x="104" y="128" class="qt">?</text><circle cx="160" cy="140" r="3.5" class="pt"/></svg>`;
    const iso = `<svg class="gm-geo" viewBox="0 0 320 190" dir="ltr" role="img" aria-label="isosceles triangle"><path d="M60 165 L260 165 L160 30 Z" class="s f"/><path d="M106 91 l14 6 M200 97 l14 -6" class="tk"/><path d="M146 50 A24 24 0 0 0 174 50" class="a"/><path d="M96 165 A36 36 0 0 0 82 136" class="q"/><text x="150" y="80">40°</text><text x="100" y="155" class="qt">?</text></svg>`;
    const cx = 160, cy = 96, rr = 72, P = (deg) => [cx + rr * Math.cos((deg * Math.PI) / 180), cy - rr * Math.sin((deg * Math.PI) / 180)];
    const [ax, ay] = P(220), [bx, by] = P(320), [qx, qy] = P(90);
    const circ = `<svg class="gm-geo" viewBox="0 0 320 190" dir="ltr" role="img" aria-label="circle with central and inscribed angles"><circle cx="${cx}" cy="${cy}" r="${rr}" class="s"/><path d="M${ax} ${ay} L${cx} ${cy} L${bx} ${by}" class="s" style="stroke:var(--pri)"/><path d="M${ax} ${ay} L${qx} ${qy} L${bx} ${by}" class="s"/><circle cx="${cx}" cy="${cy}" r="3.5" class="pt"/><text x="${cx - 18}" y="${cy + 30}" style="fill:var(--pri)">100°</text><text x="${qx - 5}" y="${qy + 34}" class="qt">?</text><text x="${cx + 6}" y="${cy - 6}">O</text></svg>`;
    const hex = `<svg class="gm-geo" viewBox="0 0 320 190" dir="ltr" role="img" aria-label="regular hexagon"><path d="${[0, 1, 2, 3, 4, 5].map((k) => { const a = (k * 60 * Math.PI) / 180; return `${k ? 'L' : 'M'}${(160 + 78 * Math.cos(a)).toFixed(1)} ${(96 + 78 * Math.sin(a)).toFixed(1)}`; }).join(' ')} Z" class="s f"/><path d="M224 96 A16 16 0 0 0 230 82" class="q"/><text x="206" y="90" class="qt">?</text></svg>`;
    const R = [
      [t('ما الزاوية المجهولة في المثلث؟', 'What is the missing angle?'), tri, 70, [80, 60, 110], A('مجموع زوايا المثلث 180°: 180 − 50 − 60 = 70°.', 'Angles in a triangle sum to 180°: 180 − 50 − 60 = 70°.')],
      [t('ما الزاوية المجاورة على المستقيم؟', 'What is the adjacent angle on the line?'), line, 55, [65, 45, 125], A('زاويتان على مستقيم واحد مجموعهما 180°: 180 − 125 = 55°.', 'Angles on a straight line sum to 180°: 180 − 125 = 55°.')],
      [t('المثلث متساوي الساقين. ما زاوية القاعدة؟', 'Isosceles triangle. What is a base angle?'), iso, 70, [40, 140, 50], A('زاويتا القاعدة متساويتان: (180 − 40) ÷ 2 = 70°.', 'Base angles are equal: (180 − 40) ÷ 2 = 70°.')],
      [t('ما الزاوية المحيطية؟', 'What is the inscribed angle?'), circ, 50, [100, 200, 80], A('المحيطية نصف المركزية التي تحصر القوس نفسه: 100 ÷ 2 = 50°.', 'An inscribed angle is half the central angle on the same arc: 100 ÷ 2 = 50°.')],
      [t('ما قياس زاوية السداسي المنتظم؟', 'What is the interior angle of a regular hexagon?'), hex, 120, [108, 135, 60], A('مجموع زوايا السداسي (6 − 2) × 180 = 720°، وكل زاوية 720 ÷ 6 = 120°.', 'A hexagon\'s angles sum to (6 − 2) × 180 = 720°; each is 720 ÷ 6 = 120°.')],
    ];
    return R.map(([q, vis, ans, wrong, why]) => ({ prompt: q, vis: `<div class="graph-wrap">${vis}</div>`, opts: [ans, ...wrong].map((v) => ({ h: `<span class="num" style="font-size:1.25rem" dir="ltr">${v}°</span>`, ok: v === ans })), why: T(why) }));
  }
  // G6 · mental maths
  function g6() {
    const R = [['\\frac{2}{3}+\\frac{1}{3}', '1', ['\\frac{3}{6}', '\\frac{2}{9}', '3'], A('المقام واحد: 2/3 + 1/3 = 3/3 = 1.', 'Same denominator: 3/3 = 1.')],
      ['0.5\\times 0.4', '0.2', ['2', '0.02', '0.9'], A('نصف 0.4 هو 0.2.', 'Half of 0.4 is 0.2.')],
      ['\\sqrt{81}', '9', ['8', '40.5', '18'], A('9 × 9 = 81.', '9 × 9 = 81.')],
      ['2^{5}', '32', ['10', '25', '16'], A('2 × 2 × 2 × 2 × 2 = 32.', '2 × 2 × 2 × 2 × 2 = 32.')],
      [`15\\%\\ \\text{${t('من', 'of')}}\\ 60`, '9', ['6', '15', '12'], A('10% من 60 = 6، و5% = 3، فالمجموع 9.', '10% of 60 is 6 and 5% is 3: 9.')],
      ['(-4)^{2}', '16', ['-16', '-8', '8'], A('سالب × سالب = موجب: (−4)(−4) = 16.', 'Negative × negative is positive: 16.')],
      ['\\frac{1}{2}\\div\\frac{1}{4}', '2', ['\\frac{1}{8}', '\\frac{1}{2}', '4'], A('القسمة على 1/4 ضرب في 4: 1/2 × 4 = 2.', 'Dividing by 1/4 is multiplying by 4: 2.')],
      ['\\frac{3}{4}-\\frac{1}{2}', '\\frac{1}{4}', ['\\frac{2}{2}', '\\frac{1}{2}', '1'], A('3/4 − 2/4 = 1/4.', '3/4 − 2/4 = 1/4.')],
    ];
    return R.map(([q, ans, wrong, why]) => ({ prompt: t('احسب ذهنيًا', 'Work it out in your head'), vis: `<div class="card" style="padding:var(--s5) var(--s4)">${MB(q).replace('class="mb"', 'class="mb l"')}<div class="gm-soft"><i></i></div><div class="gm-soft-l"><span>${t('مكافأة السرعة', 'Speed bonus')}</span><span class="num">+5</span></div></div>`, opts: [ans, ...wrong].map((v) => ({ h: M(v), ok: v === ans })), why: T(why) }));
  }
  // G10 · number chain
  function g10() {
    const R = [[['2', '6', '18', '54'], '162', ['108', '72', '160'], A('كل حلقة × 3: 54 × 3 = 162.', 'Each link × 3: 54 × 3 = 162.')],
      [['1', '4', '9', '16'], '25', ['20', '23', '32'], A('مربعات: 1²، 2²، 3²، 4²، ثم 5² = 25.', 'Squares: 1², 2², 3², 4², then 5² = 25.')],
      [['3', '7', '11', '15'], '19', ['18', '21', '30'], A('نضيف 4 كل مرة: 15 + 4 = 19.', 'Add 4 each time: 15 + 4 = 19.')],
      [['1', '1', '2', '3', '5'], '8', ['7', '6', '10'], A('كل حلقة مجموع الحلقتين قبلها: 3 + 5 = 8.', 'Each link is the sum of the two before: 3 + 5 = 8.')],
      [['2', '-4', '8', '-16'], '32', ['-32', '24', '-24'], A('نضرب في −2: (−16) × (−2) = 32.', 'Multiply by −2: (−16) × (−2) = 32.')],
      [['\\frac{1}{2}', '\\frac{1}{4}', '\\frac{1}{8}'], '\\frac{1}{16}', ['\\frac{1}{10}', '\\frac{1}{12}', '\\frac{2}{16}'], A('كل حلقة نصف التي قبلها.', 'Each link is half the one before.')],
    ];
    return R.map(([seq, ans, wrong, why]) => ({ prompt: t('ما الحلقة التالية؟', 'What is the next link?'), vis: `<div class="gm-seq">${seq.map((s) => `<span>${M(s)}</span>`).join('')}<span class="q" data-q>?</span></div>`, opts: [ans, ...wrong].map((v) => ({ h: M(v), ok: v === ans })), why: T(why),
      onPick(vis, k, ok) { const q = vis.querySelector('[data-q]'); q.innerHTML = M(ans); q.classList.add('ok'); } }));
  }
  // G7 · derivative maze
  function g7() {
    const R = [['x^{3}', '3x^{2}', ['x^{2}', '3x^{3}'], A('(xⁿ)′ = n·xⁿ⁻¹.', '(xⁿ)′ = n·xⁿ⁻¹.')],
      ['5x^{2}-3x', '10x-3', ['10x', '5x-3'], A('نشتق حدًّا حدًّا: 10x − 3.', 'Term by term: 10x − 3.')],
      ['\\sqrt{x}', '\\frac{1}{2\\sqrt{x}}', ['\\frac{1}{\\sqrt{x}}', '2\\sqrt{x}'], A('(√x)′ = 1/(2√x).', '(√x)′ = 1/(2√x).')],
      ['\\ln x', '\\frac{1}{x}', ['\\ln x', 'e^{x}'], A('(ln x)′ = 1/x على ]0, +∞[.', '(ln x)′ = 1/x on ]0, +∞[.')],
      ['e^{2x}', '2e^{2x}', ['e^{2x}', '2xe^{2x-1}'], A('(eᵘ)′ = u′eᵘ، و u = 2x.', '(eᵘ)′ = u′eᵘ with u = 2x.')],
      ['\\frac{1}{x}', '-\\frac{1}{x^{2}}', ['\\frac{1}{x^{2}}', '\\ln x'], A('(1/x)′ = −1/x².', '(1/x)′ = −1/x².')],
    ];
    const rooms = (i, res) => `<div class="gm-rooms" aria-hidden="true">${R.map((_, k) => `${k ? '<i></i>' : ''}<svg viewBox="0 0 100 100"><path d="${ui.OCT}" class="r ${k < i ? (res[k] ? 'done' : 'miss') : k === i ? 'now' : ''}"/></svg>`).join('')}</div>`;
    const res = [];
    return R.map(([f, ans, wrong, why], i) => ({ prompt: t('افتح باب المشتق الصحيح', 'Open the door with the right derivative'), vis: `${rooms(i, res)}${MB(`f(x)=${f}`)}`, cls: 'one gm-doors',
      opts: [ans, ...wrong].map((v, k) => ({ h: `<span class="door">${ic('lock', 's18')}</span>${M(`f'(x)=${v}`)}`, ok: v === ans })), why: T(why),
      onPick(vis, k, ok) { res[i] = ok; } }));
  }
  // G9 · graph match
  function g9() {
    const P = (f, extra = {}) => EMM.plot(Object.assign({ xmin: -5, xmax: 5, ymin: -2.17, ymax: 2.17, w: 300, h: 130, labels: false, fns: [{ f }], alt: 'curve' }, extra));
    const R = [['x^{2}-1', [(x) => x * x - 1, (x) => (x - 1) ** 2, (x) => -x * x + 1], A('قطع مكافئ مفتوح للأعلى، رأسه (0, −1).', 'An upward parabola with vertex (0, −1).')],
      ['\\frac{1}{x}', [(x) => 1 / x, (x) => -1 / x, (x) => 1 / (x * x)], A('موجب لـ x > 0 وسالب لـ x < 0، ومقارباه المحوران.', 'Positive for x > 0, negative for x < 0; the axes are its asymptotes.')],
      ['e^{x}', [(x) => Math.exp(x), (x) => Math.log(x), (x) => Math.exp(-x)], A('متزايد تمامًا، يمر بـ (0, 1)، ونهايته 0 عند −∞.', 'Strictly increasing, through (0, 1), tending to 0 at −∞.')],
      ['\\ln x', [(x) => Math.log(x), (x) => Math.exp(x), (x) => -Math.log(x)], A('معرّف على ]0, +∞[، متزايد، ويمر بـ (1, 0).', 'Defined on ]0, +∞[, increasing, through (1, 0).')],
      ['x^{3}-3x', [(x) => x ** 3 - 3 * x, (x) => -(x ** 3) + 3 * x, (x) => x ** 3], A('عظمى محلية عند −1 وصغرى عند 1، ونهايته +∞ عند +∞.', 'Local max at −1, local min at 1, tending to +∞ at +∞.')],
    ];
    return R.map(([f, fs, why]) => ({ prompt: `${t('أي منحنى يمثّل', 'Which curve shows')} ${M(`f(x)=${f}`)}${t('؟', '?')}`, cls: 'one gm-plots', opts: fs.map((fn, k) => ({ h: P(fn), ok: k === 0 })), why: T(why) }));
  }

  const ROUNDS = { g1, g2, g3, g5, g6, g10, g7, g9 };
  ['g1', 'g2', 'g3', 'g5', 'g6', 'g10', 'g7', 'g9'].forEach((g) => {
    EM.reg({
      id: 'game-' + g, sec: 'games', ar: `${g.toUpperCase()} · ${GAMES[g].ar}`, en: `${g.toUpperCase()} · ${GAMES[g].en}`, modal: true, cls: 'gm-play', stages: [GAMES[g].stage], alt: 'games', spec: 'SCR-GAM-03 · ' + g.toUpperCase(),
      render: () => shell(g),
      mount(root) {
        tint(root, g);
        const r = rng(EM.st.static ? 7 : (Date.now() % 100000) + 1);
        const rounds = ROUNDS[g](r).map((x) => (x.noShuffle ? x : Object.assign({}, x, { opts: shuffle(x.opts, r) })));
        runRounds(root, g, rounds, { bonus: g === 'g6' });
      },
      acts: { exit: exitAct },
    });
  });

  /* ═══════════ G4 · function chase (custom mechanic) ═══════════ */
  EM.reg({
    id: 'game-g4', sec: 'games', ar: `G4 · ${GAMES.g4.ar}`, en: `G4 · ${GAMES.g4.en}`, modal: true, cls: 'gm-play', stages: ['bac'], alt: 'games', spec: 'SCR-GAM-03 · G4',
    render: () => shell('g4'),
    mount(root) {
      tint(root, 'g4');
      const R = [
        { f: (x) => x * x - 2 * x, tex: 'x^{2}-2x', k: 3, sol: [3, -1], why: A('x² − 2x − 3 = 0 أي (x − 3)(x + 1) = 0: الحلان 3 و−1.', 'x² − 2x − 3 = 0, i.e. (x − 3)(x + 1) = 0: solutions 3 and −1.') },
        { f: (x) => 2 * x - 1, tex: '2x-1', k: 3, sol: [2], why: A('2x − 1 = 3 ومنه x = 2.', '2x − 1 = 3 gives x = 2.') },
        { f: (x) => x ** 3 - 3 * x, tex: 'x^{3}-3x', k: 2, sol: [2, -1], why: A('x³ − 3x − 2 = (x − 2)(x + 1)²: الحلان 2 و−1 (مضاعف).', 'x³ − 3x − 2 = (x − 2)(x + 1)²: solutions 2 and −1 (double).') },
        { f: (x) => x - 1 + 4 / (x + 1), tex: 'x-1+\\frac{4}{x+1}', k: 2, sol: [1], why: A('y = 2 هي القيمة الصغرى المحلية f(1) = 2، فالمماس أفقي هناك.', 'y = 2 is the local minimum f(1) = 2: the tangent is horizontal there.') },
        { f: (x) => 4 - x * x, tex: '4-x^{2}', k: 0, sol: [2, -2], why: A('4 − x² = 0 ومنه x = 2 أو x = −2.', '4 − x² = 0 gives x = 2 or x = −2.') },
      ];
      const S = { i: 0, x: 0, miss: 0, pts: 0, ok: 0, res: [] };
      const $ = (s) => root.querySelector(s);
      const o = { xmin: -4, xmax: 4, ymin: -4, ymax: 6, w: 320, h: 250 };
      const fmt = (v) => (Math.abs(v) < 1e-9 ? '0' : (Math.round(v * 100) / 100).toString().replace('-', '−'));
      function drawGraph(state) {
        const r = R[S.i]; const y = r.f(S.x); const pts = [{ x: S.x, y: isFinite(y) ? Math.max(o.ymin, Math.min(o.ymax, y)) : 0, cls: state === 'ok' ? 'solid' : 'drag', r: 8, label: `(${fmt(S.x)}, ${isFinite(y) ? fmt(y) : '—'})` }];
        if (state === 'reveal') r.sol.forEach((s) => pts.push({ x: s, y: r.k, cls: 'acc', r: 6 }));
        return EMM.plot(Object.assign({ fns: [{ f: r.f, a: r.tex.includes('x+1') ? -0.85 : undefined }, ...(r.tex.includes('x+1') ? [{ f: r.f, b: -1.15 }] : [])], lines: [{ x1: o.xmin, y1: r.k, x2: o.xmax, y2: r.k, cls: '' }], asym: r.tex.includes('x+1') ? [{ x: -1 }] : [], points: pts, alt: 'curve' }, o));
      }
      function paint() { $('[data-dots]').innerHTML = R.map((_, k) => `<i class="${k < S.i ? (S.res[k] ? 'ok' : 'bad') : k === S.i ? 'now' : ''}"></i>`).join(''); $('[data-score] span').textContent = S.pts; }
      function draw() {
        root.querySelectorAll('.gm-fb').forEach((x) => x.remove());
        const r = R[S.i]; S.x = 0; S.miss = 0; S.locked = false; paint();
        $('[data-stage]').innerHTML = `<p class="gm-prompt">${t('التقط النقطة حيث', 'Catch the point where')} ${M(`f(x)=${r.k}`)}</p>${MB(`f(x)=${r.tex}`).replace('class="mb"', 'class="mb s"')}
          <div class="graph-wrap gm-vis" data-g>${drawGraph()}</div>
          <div class="gm-chase-ctl">${ui.ibtn('minus', { cls: 'filled', act: 'mv', data: { d: '-0.5' }, label: 'x −' })}<div class="xv"><b data-xv>x = ${fmt(S.x)}</b><small>${t('خطوة 0.5', 'step 0.5')}</small></div>${ui.ibtn('plus', { cls: 'filled', act: 'mv', data: { d: '0.5' }, label: 'x +' })}</div>
          <div class="mt4">${ui.btn(t('التقط', 'Catch'), { block: true, size: 'lg', icon: 'target', data: { catch: 1 } })}</div>`;
        root.querySelectorAll('[data-act="mv"]').forEach((b) => { b.removeAttribute('data-act'); b.onclick = () => { if (S.locked) return; S.x = Math.max(o.xmin, Math.min(o.xmax, S.x + +b.dataset.d)); if (Math.abs(S.x + 1) < 1e-9 && r.tex.includes('x+1')) S.x += +b.dataset.d; $('[data-g]').innerHTML = drawGraph(); $('[data-xv]').textContent = `x = ${fmt(S.x)}`; }; });
        $('[data-catch]').onclick = check;
      }
      function check() {
        if (S.locked) return; const r = R[S.i]; const y = r.f(S.x); const ok = Math.abs(y - r.k) < 1e-9;
        if (ok || S.miss >= 1) {
          S.locked = true; S.res[S.i] = ok; if (ok) { S.ok++; S.pts += S.miss ? 5 : 10; }
          $('[data-g]').innerHTML = drawGraph(ok ? 'ok' : 'reveal'); paint();
          const last = S.i >= R.length - 1;
          const fb = document.createElement('div'); fb.className = `gm-fb ${ok ? 'ok' : 'bad'}`;
          fb.innerHTML = `<div class="h">${fbWho(ok)}<b>${ok ? t('التقطتها', 'Caught it') : t('الحل هنا', 'Here is the answer')}</b>${ok ? `<span class="pts">${ic('star', 's16')}${EM.sgn(S.miss ? 5 : 10)}</span>` : ''}</div><p>${iso(T(r.why))}</p>${ui.btn(last ? t('النتيجة', 'See result') : t('التالي', 'Next'), { block: true, size: 'lg', kind: ok ? 'ok' : 'ink', data: { gnext: 1 } })}`;
          root.appendChild(fb);
          fb.querySelector('[data-gnext]').onclick = () => { if (last) return finish('g4', S.ok, R.length, S.pts); S.i++; draw(); };
        } else {
          S.miss++;
          EM.toast(iso(t(`f(${fmt(S.x)}) = ${isFinite(y) ? fmt(y) : '—'}، والمطلوب ${r.k}. ${y > r.k ? 'انزل' : 'اصعد'} على المنحنى.`, `f(${fmt(S.x)}) = ${isFinite(y) ? fmt(y) : '—'}, target ${r.k}. Move ${y > r.k ? 'down' : 'up'} the curve.`)), { icon: 'info' });
        }
      }
      draw();
    },
    acts: { exit: exitAct },
  });

  /* ═══════════ result ═══════════ */
  const resG = (p) => (p.g && GAMES[p.g] && !GAMES[p.g].go ? p.g : (EM.isBac() ? 'g9' : 'g1'));
  EM.reg({
    id: 'game-result', sec: 'games', ar: 'نتيجة اللعبة', en: 'Game result', modal: true, cls: 'gm-play', spec: 'SCR-GAM-04',
    render(p) {
      const g = resG(p);
      const ok = p.ok ?? 5, total = p.total ?? 6, pts = p.pts ?? ok * 10, prev = p.prev ?? GAMES[g].best;
      const rec = pts > prev; if (rec && p.pts != null) EM.st.gameBest[g] = pts;
      const e = EM.st.energy ?? 3;
      const head = ok === total ? t('جولة كاملة', 'A perfect round') : ok >= total / 2 ? t('أحسنت', 'Nicely done') : t('جولة مفيدة', 'A useful round');
      // a medal for a perfect round, a star for a good one, a badge for a useful one; the character reacts (smaller for BAC)
      const bac = EM.isBac(), r = ok / total, tier = ok === total ? 3 : r >= 0.5 ? 2 : 1;
      const piece = ILL(['badge', 'star', 'medal'][tier - 1], { size: bac ? 72 : 88 }, art(g, 's28'));
      const who = ui.cmp(tier === 3 ? (bac ? 'success' : 'celebrate') : tier === 2 ? (bac ? 'success' : 'correct') : 'cheer', { size: bac ? 104 : 128, crop: 'half' });
      const star = (on) => `<svg viewBox="0 0 24 24" aria-hidden="true"><path class="${on ? 'on' : 'off'}" d="M12 2.6l2.7 5.8 6.3.7-4.7 4.3 1.3 6.2L12 16.5l-5.6 3.1 1.3-6.2L3 9.1l6.3-.7z"/></svg>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="celebrate"><div class="gm-rs"><span class="rays"></span><span class="glow"></span>${who ? `<span class="who">${who}</span>` : ''}<span class="piece">${piece}</span></div><span class="overline">${T(GAMES[g])}</span><h1 class="t-h1">${head}</h1>
        ${bac ? '' : `<div class="gm-stars" role="img" aria-label="${tier}/3">${[1, 2, 3].map((k) => star(k <= tier)).join('')}</div>`}
        ${rec ? `<span class="tag gold">${ic('crown')}${t('أفضل نتيجة جديدة', 'New personal best')}</span>` : ''}
        <div class="card gm-sc">${ui.ring(ok / total, { size: 96, sw: 9, cls: ok === total ? 'gold' : '', inner: `<b class="disp">${ok}<span class="c3" style="font-size:.5em">/${total}</span></b><small class="c2" style="display:block;font-size:11px;margin-top:4px">${t('صحيحة', 'correct')}</small>` })}
          <div class="ls"><div><span class="cgold">${ic('star')}</span><b class="num">${pts}</b>${t('نقطة', 'points')}</div><div><span class="cp">${ic('trophy')}</span><b class="num">${Math.max(prev, pts)}</b>${t('الأفضل', 'best')}</div><div><span class="cgem">${ic('gem')}</span><b>${EM.sgn(5)}</b>${t('جواهر', 'gems')}</div></div></div></div>
        <div class="pad col gap3"><div class="card row"><span class="itile">${ic('target')}</span><div class="grow"><b class="t-label">${T(GAMES[g].skill)}</b><p class="t-micro c2">${ok === total ? t('تدريب ثابت. المهارة تقترب من «ثابتة».', 'Solid practice. The skill is nearing "proficient".') : t('ما أخطأت فيه أُضيف إلى مراجعتك القادمة.', 'What you missed was added to your next review.')}</p></div></div>
        <div class="card row"><span class="itile acc">${ic('bolt')}</span><div class="grow"><b class="t-label">${t(`بقيت ${e} طاقة`, `${e} energy left`)}</b><p class="t-micro c2">${t('تعود واحدة كل 30 دقيقة. التعلّم لا يحتاجها.', 'One returns every 30 minutes. Learning never needs it.')}</p></div></div></div></div>
        <div class="scr-foot"><div class="col gap2">${e > 0 ? ui.btn(t('العب مرة أخرى', 'Play again'), { block: true, size: 'lg', icon: 'refresh', act: 'again', data: { g } }) : ui.btn(t('تابع التعلّم', 'Keep learning'), { block: true, size: 'lg', icon: 'book', go: 'lesson', p: {} })}${ui.btn(t('كل الألعاب', 'All games'), { kind: 'txt', block: true, act: 'hub' })}</div></div>`;
    },
    mount(root, p) { tint(root, resG(p)); if ((p.ok ?? 5) / (p.total ?? 6) >= 0.8) setTimeout(() => ui.confetti(EM.isBac() ? 14 : 24), 240); },
    acts: {
      again(el) { EM.go('game-' + el.dataset.g, {}, { replace: true, anim: 'up' }); },
      hub() { EM.reset('games', {}, 'down'); },
    },
  });
})();
