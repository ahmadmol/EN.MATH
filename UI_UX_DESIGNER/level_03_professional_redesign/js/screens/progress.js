/* EN.MATH L3 · Progress & rewards: weekly stats with confidence calibration, coverage by book/unit,
   achievements, streak (G9) / weekly rhythm (BAC), the gem wallet, the cosmetic shop, rewards, energy and the guardian report.
   Gems are cosmetic only (caps 40/day, 120/week); energy gates games only; nothing is uploaded. SCR-PRG-01..10.
   L3.3 art pass: animated charts (bars grow, lines draw, rings fill, numbers count), 3D trophies and medals,
   a cosmetic store made for the human characters (picture frames, room backgrounds, path themes, badges). */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;
  const A = (ar, en) => ({ ar, en });
  const rtl = () => EM.st.lang === 'ar';
  /** an illustration from js/art-ill.js, or a fallback while it is not there */
  const ILL = (name, o = {}, fb = '') => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, o) : fb);
  const still = () => EM.st.motion === 'reduced' || EM.st.static || (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches);

  EM.css(`
  /* stats */
  .pr-kpis { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .pr-kpis > div { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3); box-shadow: var(--hl), var(--e1); min-width:0; }
  .pr-kpis .ik { width: 30px; height: 30px; border-radius: 9px; display:grid; place-items:center; background: var(--pri-soft); color: var(--pri); margin-bottom: 8px; }
  .pr-kpis .ik.acc { background: var(--acc-cont); color: var(--acc); } .pr-kpis .ik.hint { background: var(--hint-cont); color: var(--hint); }
  .pr-kpis b { display:block; font: 600 var(--t-h1)/1.1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pr-kpis small { display:block; font-size: var(--t-micro); color: var(--ink-2); font-weight:500; margin-top:2px; line-height:1.3; }
  .pr-kpis .delta { margin-top: 4px; }
  .pr-chart { padding: var(--s4); }
  .pr-ins { display:flex; flex-wrap:wrap; gap: 6px; margin-bottom: var(--s3); }
  .pr-ins span { display:inline-flex; align-items:center; gap:5px; padding: 5px 10px; border-radius: var(--r-full); background: var(--surface-2); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); }
  .pr-ins span .ico { width: 14px; height: 14px; color: var(--pri); }
  .pr-chart .chart .bar-v { fill: url(#pr-gb); transform-box: fill-box; transform-origin: 50% 100%; animation: pr-grow .75s var(--e-dec) both; animation-delay: calc(var(--i, 0) * 55ms); }
  .pr-chart .chart .bar-v.today { fill: url(#pr-ga); }
  .pr-chart .chart .bar-v.fut { fill: none; stroke: var(--line-2); stroke-dasharray: 3 3; animation: fadein .4s .3s both; }
  .pr-chart .chart .val { animation: fadein .4s .55s both; }
  .pr-chart .chart .goal { stroke: var(--ink-3); stroke-dasharray: 4 4; stroke-width: 1.2; }
  .pr-chart .chart .gl-t { font: 600 10px var(--f-latin); fill: var(--ink-3); }
  @keyframes pr-grow { from { transform: scaleY(0); } }
  .pr-line .ln { stroke-dasharray: 1; animation: draw 1.2s var(--e-std) .1s both; }
  .pr-line .ar { fill: url(#pr-gl); opacity: 1; animation: fadein .6s .7s both; }
  .pr-line .dt { animation: pop .4s var(--e-spring2) both; animation-delay: calc(.25s + var(--i, 0) * 120ms); transform-box: fill-box; transform-origin: center; }
  .pr-cal { display:flex; flex-direction:column; gap: var(--s3); }
  .pr-cal-row { display:grid; grid-template-columns: 92px 1fr 40px; gap: var(--s3); align-items:center; }
  .pr-cal-row .nm { font-size: var(--t-label-s); font-weight:600; }
  .pr-cal-row .nm small { display:block; font-size: var(--t-micro); color: var(--ink-3); font-weight:500; }
  .pr-cal-row .v { font: 600 var(--t-label-s) var(--f-latin); text-align:end; }
  .pr-cal-bar { position:relative; height: 12px; border-radius: 6px; background: var(--surface-2); overflow:visible; }
  .pr-cal-bar i { position:absolute; inset-block:0; inset-inline-start:0; border-radius: 6px; background: var(--pri); animation: pr-wid .9s var(--e-dec) both; }
  .pr-cal-bar i.mid { background: var(--acc); } .pr-cal-bar i.low { background: var(--hint); }
  .pr-cal-bar u { position:absolute; top:-4px; bottom:-4px; width:2px; background: var(--ink); border-radius:1px; }
  @keyframes pr-wid { from { width: 0; } }
  .pr-tip { display:flex; gap: var(--s3); align-items:flex-start; padding: var(--s3); border-radius: var(--r-md); background: var(--hint-cont); color: var(--on-hint-cont); font-size: var(--t-body-s); line-height:1.55; }
  .pr-tip .art, .pr-tip > .ico { flex:none; }
  /* mastery */
  .pr-mhero { display:flex; align-items:center; gap: var(--s4); }
  .pr-mhero .art-hero { flex:none; }
  .pr-bookh { display:flex; align-items:center; gap: var(--s3); padding: var(--s6) var(--gutter) var(--s3); }
  .pr-bookh h2 { font: 600 var(--t-h3, 1.0625rem)/1.3 var(--f-display); flex:1; }
  .pr-bookh .num { font: 600 var(--t-label-s) var(--f-latin); color: var(--ink-2); }
  .pr-books { display:flex; flex-direction:column; gap: var(--s3); padding: 0 var(--gutter); }
  .pr-unit { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) 0; }
  .pr-unit + .pr-unit { border-top:1px solid var(--line); }
  .pr-uth { position:relative; width: 46px; height: 46px; flex:none; display:grid; place-items:center; border-radius: 14px; background: var(--surface-2); }
  .pr-uth .art { width: 44px; height: 44px; }
  .pr-uth .n { width:28px; height:28px; border-radius:50%; background: var(--surface-3); display:grid; place-items:center; font: 700 12px var(--f-latin); color: var(--ink-2); }
  .pr-uth i { position:absolute; bottom: -4px; inset-inline-end: -4px; min-width: 20px; height: 20px; padding: 0 4px; border-radius: 10px; background: var(--surface); border: 1px solid var(--line); font: 700 10px/18px var(--f-latin); text-align:center; color: var(--ink-2); font-style:normal; box-shadow: var(--e1); }
  .pr-uth.dim .art { filter: grayscale(.85); opacity: .55; }
  .pr-unit .gl { display:flex; gap: 6px; margin-top: 6px; flex-wrap: wrap; }
  .pr-unit .gl span { display:inline-flex; align-items:center; gap:3px; font: 600 11px var(--f-latin); color: var(--ink-2); }
  .pr-unit .w { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space: nowrap; text-align:end; }
  .pr-stack { display:flex; height: 10px; border-radius: 5px; overflow:hidden; background: var(--surface-2); }
  .pr-stack i { height:100%; animation: pr-wid .9s var(--e-dec) both; }
  .pr-unit .bar > i { animation: pr-wid .9s var(--e-dec) both; }
  /* achievements */
  .pr-ach-hd { display:flex; align-items:center; gap: var(--s4); margin: 0 var(--gutter); padding: var(--s4) var(--s5); border-radius: var(--r-lg); position:relative; overflow:hidden; background: linear-gradient(150deg, var(--gold-cont), var(--surface) 78%); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pr-ach-hd .art-hero::before { background: radial-gradient(closest-side, color-mix(in srgb, var(--gold) 32%, transparent), transparent); }
  .pr-ach-hd .bar > i { background: var(--gold); animation: pr-wid 1s var(--e-dec) .2s both; }
  .pr-ach { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .pr-tro { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-lg); padding: var(--s4) var(--s3) var(--s3); display:flex; flex-direction:column; align-items:center; text-align:center; gap: 6px; position:relative; overflow:hidden; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-sm); }
  .pr-tro:active { transform: scale(.97); }
  .pr-tro b { font-size: var(--t-label-s); font-weight:600; line-height:1.3; }
  .pr-tro small { font-size: var(--t-micro); color: var(--ink-2); }
  .pr-tro .ped { position:relative; width: 96px; height: 92px; display:grid; place-items:center; }
  .pr-tro .ped::before { content:''; position:absolute; inset: 4px 6px 10px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--gold) 30%, transparent), transparent); }
  .pr-tro .ped::after { content:''; position:absolute; bottom: 4px; width: 70px; height: 12px; border-radius:50%; background: color-mix(in srgb, var(--gold) 26%, var(--surface-2)); box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--gold) 30%, transparent); }
  .pr-tro .ped > * { position:relative; z-index:1; }
  .pr-tro.done { background: linear-gradient(180deg, color-mix(in srgb, var(--gold-cont) 70%, var(--surface)), var(--surface) 62%); }
  .pr-tro.done .ped .aw { animation: pr-bob 4.2s ease-in-out infinite; }
  .pr-tro.lock .ped::before { background: none; } .pr-tro.lock .ped::after { background: var(--surface-2); box-shadow:none; }
  .pr-tro.lock .ped .aw { filter: grayscale(1) contrast(.85); opacity: .45; }
  .pr-tro .lk { position:absolute; z-index:2; top: 6px; inset-inline-end: 8px; width: 26px; height: 26px; border-radius:50%; background: var(--surface); border:1px solid var(--line); display:grid; place-items:center; color: var(--ink-3); box-shadow: var(--e1); }
  .pr-tro .lk .ico { width: 14px; height: 14px; }
  .pr-tro .bar { width: 100%; height: 6px; margin-top: 2px; } .pr-tro .bar > i { background: var(--gold); }
  .pr-tro .new { position:absolute; top: 10px; inset-inline-start: 10px; z-index:2; }
  @keyframes pr-bob { 0%,100% { transform: translateY(0) } 50% { transform: translateY(-3px) } }
  .pr-bdg { width: 76px; height: 76px; position:relative; display:grid; place-items:center; flex:none; }
  .pr-bdg svg { position:absolute; inset:0; width:100%; height:100%; overflow: visible; }
  .pr-bdg .bg { fill: var(--surface-2); }
  .pr-bdg .pg { fill:none; stroke: var(--pri); stroke-width: 5; stroke-linecap: round; }
  .pr-bdg .tr { fill:none; stroke: var(--surface-3); stroke-width: 5; }
  .pr-bdg.done .bg { fill: var(--gold-cont); } .pr-bdg.done .tr { stroke: var(--gold); }
  .pr-bdg .ico { position:relative; color: var(--ink-3); }
  .pr-bdg.done .ico { color: var(--gold); }
  .pr-bdg.lg { width: 112px; height: 112px; }
  .pr-aov { position:relative; width: 220px; height: 190px; margin: 0 auto; display:grid; place-items:center; }
  .pr-aov .rays { position:absolute; inset: -10px; border-radius:50%; background: repeating-conic-gradient(from 0deg, color-mix(in srgb, var(--gold) 34%, transparent) 0 10deg, transparent 10deg 24deg); -webkit-mask: radial-gradient(closest-side, #000 25%, transparent 78%); mask: radial-gradient(closest-side, #000 25%, transparent 78%); animation: spin 26s linear infinite; }
  .pr-aov .glow { position:absolute; width: 150px; height: 150px; border-radius:50%; background: radial-gradient(closest-side, var(--gold-cont), transparent); }
  .pr-aov .aw { position:relative; animation: pr-unlock .8s var(--e-spring2) both; }
  .pr-aov.lock .rays, .pr-aov.lock .glow { display:none; }
  .pr-aov.lock .aw { filter: grayscale(1) contrast(.85); opacity: .5; animation: pop var(--d-xl) var(--e-std) both; }
  .pr-aov .lk { position:absolute; bottom: 18px; inset-inline-end: 44px; width: 34px; height: 34px; border-radius:50%; background: var(--surface); border:1px solid var(--line); display:grid; place-items:center; color: var(--ink-2); box-shadow: var(--e2); }
  .pr-aov .sp { position:absolute; width: 10px; height: 10px; background: var(--gold); clip-path: polygon(50% 0, 62% 38%, 100% 50%, 62% 62%, 50% 100%, 38% 62%, 0 50%, 38% 38%); animation: a-twinkle 1.8s ease-in-out infinite; }
  @keyframes pr-unlock { 0% { transform: scale(.3) rotate(-14deg); opacity: 0 } 60% { transform: scale(1.08) rotate(3deg); opacity: 1 } 100% { transform: none } }
  /* streak / rhythm */
  .pr-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s2); padding: var(--s3) var(--gutter) var(--s5); }
  .pr-hero .big { font: 600 3.5rem/1 var(--f-display); font-variant-numeric: tabular-nums; display:flex; align-items:center; gap: 10px; }
  .pr-hero .big .ico { width: 40px; height: 40px; }
  .pr-flame { position:relative; width: 170px; height: 150px; display:grid; place-items:end center; }
  .pr-flame::before { content:''; position:absolute; inset: 6px 0 -10px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--acc) 30%, transparent), transparent); animation: halo 2.8s var(--e-std) infinite; }
  .pr-flame > * { position:relative; }
  .pr-flame .aw { animation: pr-flick 2.6s ease-in-out infinite; transform-origin: 50% 100%; }
  .pr-flame b { position:absolute; bottom: 10px; left: 50%; transform: translateX(-50%); font: 700 2.4rem/1 var(--f-display); color: #fff; text-shadow: 0 2px 6px rgb(120 40 0 / .45); font-variant-numeric: tabular-nums; }
  @keyframes pr-flick { 0%,100% { transform: scale(1, 1) } 30% { transform: scale(1.02, .98) } 60% { transform: scale(.985, 1.03) } }
  .pr-shields { display:flex; flex:none; }
  .pr-shield { width: 38px; height: 44px; display:grid; place-items:center; border-radius: 12px; background: var(--pri-soft); color: var(--pri); box-shadow: 0 0 0 2px var(--surface); }
  .pr-shield + .pr-shield { margin-inline-start: -10px; }
  .pr-shield.off { background: var(--surface-2); color: var(--ink-3); outline: 1.5px dashed var(--line-2); outline-offset: -1.5px; }
  .pr-shield .art { width: 34px; height: 34px; }
  .pr-shield.off .art { filter: grayscale(1); opacity: .35; }
  .pr-month { display:grid; grid-template-columns: repeat(7, 1fr); gap: 6px; }
  .pr-month .h { font-size: var(--t-micro); color: var(--ink-3); text-align:center; font-weight:600; white-space:nowrap; letter-spacing: -.02em; }
  .pr-month i { aspect-ratio:1; border-radius: 9px; background: var(--surface-2); display:grid; place-items:center; font: 600 11px var(--f-latin); color: var(--ink-3); font-style: normal; }
  .pr-month i.on { background: linear-gradient(160deg, color-mix(in srgb, var(--acc) 78%, #fff), var(--acc)); color: var(--on-acc); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .12); }
  .pr-month i.sh { background: var(--pri-cont); color: var(--on-pri-cont); } .pr-month i.today { box-shadow: 0 0 0 2px var(--surface), 0 0 0 4px var(--ink); } .pr-month i.x { visibility:hidden; }
  [data-stage=bac] .pr-month i.on { background: linear-gradient(160deg, color-mix(in srgb, var(--pri) 78%, #fff), var(--pri)); color: var(--on-pri); }
  .pr-wkc { display:grid; grid-template-columns: repeat(7, 1fr); gap: 4px; }
  .pr-wkc div { display:flex; flex-direction:column; align-items:center; gap: 5px; font-size: var(--t-micro); color: var(--ink-3); font-weight:600; min-width:0; white-space:nowrap; }
  .pr-wkc i { width: 32px; height: 32px; border-radius:50%; display:grid; place-items:center; background: var(--surface-2); color: var(--ink-3); }
  .pr-wkc i.on { background: linear-gradient(160deg, color-mix(in srgb, var(--acc) 78%, #fff), var(--acc)); color: var(--on-acc); animation: pop var(--d-md) var(--e-spring2) both; }
  .pr-wkc div:nth-child(2) i { animation-delay: 60ms } .pr-wkc div:nth-child(3) i { animation-delay: 120ms } .pr-wkc div:nth-child(4) i { animation-delay: 180ms }
  .pr-wkc i.today { box-shadow: 0 0 0 2px var(--surface), 0 0 0 4px var(--ink); }
  /* gems */
  .pr-wallet { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); position:relative; overflow:hidden; background: linear-gradient(150deg, var(--gem-cont), var(--surface) 85%); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pr-wallet .wtop { display:flex; align-items:center; gap: var(--s3); }
  .pr-wallet .wtop .tx { flex:1; min-width:0; }
  .pr-wallet .big { font: 600 3rem/1 var(--f-display); font-variant-numeric: tabular-nums; display:flex; align-items:center; gap: 8px; color: var(--ink); }
  .pr-wallet .big .ico { color: var(--gem); width: 34px; height: 34px; }
  .pr-wallet .pile { margin-block: -10px -14px; margin-inline-end: -8px; flex:none; }
  .pr-wallet .pile .ico { width: 84px; height: 84px; color: var(--gem); opacity: .25; }
  .pr-wallet .caps { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s4); margin-top: var(--s4); }
  .pr-wallet .caps small { font-size: var(--t-micro); color: var(--ink-2); font-weight:600; display:flex; justify-content:space-between; margin-bottom: 6px; }
  .pr-wallet .caps em { display:block; font-style:normal; font-size: var(--t-micro); color: var(--ink-3); margin-top: 6px; line-height:1.35; }
  .pr-wallet .bar { height: 10px; } .pr-wallet .bar i { background: linear-gradient(90deg, color-mix(in srgb, var(--gem) 70%, #fff), var(--gem)); animation: pr-wid 1s var(--e-dec) .2s both; }
  .pr-wallet .why { display:flex; gap: 8px; align-items:flex-start; margin-top: var(--s4); padding-top: var(--s3); border-top: 1px dashed color-mix(in srgb, var(--gem) 30%, var(--line)); font-size: var(--t-micro); color: var(--ink-2); line-height:1.5; }
  .pr-wallet .why .ico { width: 16px; height: 16px; flex:none; color: var(--gem); margin-top: 1px; }
  /* shop */
  .pr-shop-hd { display:flex; align-items:center; gap: var(--s4); margin: 0 var(--gutter); padding: var(--s4); border-radius: var(--r-lg); position:relative; overflow:hidden; background: linear-gradient(150deg, var(--pri-soft), var(--surface) 80%); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pr-shop-hd .tx { flex:1; min-width:0; }
  .pr-shop-hd .eq { display:flex; flex-wrap:wrap; gap: 4px; margin-top: 8px; }
  .pr-port { position:relative; width: var(--sz); height: var(--sz); flex:none; display:block; }
  .pr-port .disc { position:absolute; inset: 0; border-radius:50%; overflow:hidden; background: var(--surface-2); box-shadow: inset 0 -6px 12px rgb(0 0 0 / .06); }
  .pr-port .disc .pr-room { position:absolute; inset:0; width:100%; height:100%; }
  .pr-port .who { position:absolute; inset: auto 0 -6% 0; display:grid; place-items:end center; }
  .pr-port .frm { position:absolute; inset: -9%; width: 118%; height: 118%; overflow: visible; pointer-events:none; }
  .pr-port .pin { position:absolute; bottom: -4%; inset-inline-end: -6%; z-index:2; filter: drop-shadow(0 3px 4px rgb(0 0 0 / .2)); }
  .pr-pinfb { width: var(--s, 30px); height: var(--s, 30px); border-radius:50%; display:grid; place-items:center; background: radial-gradient(circle at 35% 30%, #FFE19A, #E4BA55 60%, #AE8227); color: #5a3d00; }
  .pr-pinfb .ico { width: 60%; height: 60%; }
  .pr-grid { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .shop-item { box-shadow: var(--hl), var(--e1); border-radius: var(--r-lg); transition: transform var(--d-md) var(--e-spring2), border-color var(--d-sm), box-shadow var(--d-sm); }
  .shop-item:active { transform: scale(.97); }
  .shop-item .pv { height: 104px; position:relative; border-radius: calc(var(--r-lg) - 8px); }
  .shop-item .pv .pr-room { position:absolute; inset:0; width:100%; height:100%; }
  .shop-item .pv .who { position:absolute; bottom: -4px; left: 50%; transform: translateX(-50%); }
  .shop-item .pv .bdisc { width: 74px; height: 74px; border-radius:50%; display:grid; place-items:center; background: radial-gradient(closest-side, var(--gold-cont), transparent); }
  .shop-item .nm { font-size: var(--t-label-s); font-weight:600; }
  .shop-item .row2 { display:flex; align-items:center; justify-content:space-between; gap: 6px; }
  .shop-item .state { font-size: var(--t-micro); font-weight:600; color: var(--ink-3); padding:0; display:inline-flex; align-items:center; gap: 3px; }
  .shop-item.equipped .state { color: var(--pri); }
  .shop-item .price { padding: 3px 9px 3px 7px; border-radius: var(--r-full); background: var(--gem-cont); }
  .shop-item .lockb { position:absolute; top: 8px; inset-inline-end: 8px; width: 24px; height: 24px; border-radius:50%; background: color-mix(in srgb, var(--surface) 88%, transparent); display:grid; place-items:center; color: var(--ink-2); box-shadow: var(--e1); }
  .shop-item .lockb .ico { width: 13px; height: 13px; }
  .shop-item.equipped .lockb { background: var(--pri); color: var(--on-pri); }
  .pr-path-pv { position:relative; width:100%; height:100%; }
  .pr-path-pv svg { width:100%; height:100%; }
  /* energy */
  .pr-orb { width: 76px; height: 76px; margin: 0 auto var(--s2); border-radius: 50%; display:grid; place-items:center; color: #fff; background: radial-gradient(circle at 35% 28%, color-mix(in srgb, var(--acc) 55%, #fff), var(--acc) 62%, color-mix(in srgb, var(--acc) 70%, #000)); box-shadow: 0 0 0 8px color-mix(in srgb, var(--acc) 14%, transparent), 0 14px 26px -12px var(--acc); animation: pop var(--d-xl) var(--e-spring2) both; }
  .pr-energy { display:flex; gap: 8px; justify-content:center; }
  .pr-energy i { width: 42px; height: 60px; border-radius: 13px; display:grid; place-items:center; background: var(--surface-2); color: var(--ink-3); border: 1.5px dashed var(--line-2); position:relative; overflow:hidden; }
  .pr-energy i .ico { position:relative; z-index:1; }
  .pr-energy i.on { background: linear-gradient(180deg, color-mix(in srgb, var(--acc) 72%, #fff), var(--acc)); color: #fff; border: 0; box-shadow: inset 0 -3px 0 rgb(0 0 0 / .14), inset 0 1px 0 rgb(255 255 255 / .35); animation: pop var(--d-md) var(--e-spring2) both; }
  .pr-energy i.on:nth-child(2) { animation-delay: 50ms } .pr-energy i.on:nth-child(3) { animation-delay: 100ms } .pr-energy i.on:nth-child(4) { animation-delay: 150ms } .pr-energy i.on:nth-child(5) { animation-delay: 200ms }
  .pr-energy i.fill { border-style: solid; border-color: color-mix(in srgb, var(--acc) 40%, var(--line-2)); color: var(--acc); }
  .pr-energy i.fill::before { content:''; position:absolute; inset: auto 0 0 0; height: 40%; background: color-mix(in srgb, var(--acc) 30%, var(--surface)); animation: pr-charge 2.4s ease-in-out infinite alternate; }
  @keyframes pr-charge { from { height: 34% } to { height: 46% } }
  /* report */
  .pr-rep { margin: 0 var(--gutter); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e2); overflow:hidden; }
  .pr-rep .hd { padding: var(--s4) var(--s5); background: linear-gradient(150deg, var(--pri), color-mix(in srgb, var(--pri) 70%, #000)); color: #fff; display:flex; align-items:center; gap: var(--s3); position:relative; overflow:hidden; }
  [data-theme=dark] .pr-rep .hd { background: linear-gradient(150deg, color-mix(in srgb, var(--pri) 45%, #071210), color-mix(in srgb, var(--pri) 18%, #050a09)); }
  .pr-rep .hd small { display:block; opacity:.85; font-size: var(--t-micro); margin-top: 2px; }
  .pr-rep .hd .av { width: 44px; height: 44px; border-radius:50%; background: rgb(255 255 255 / .16); border: 1.5px solid rgb(255 255 255 / .3); display:grid; place-items:end center; overflow:hidden; flex:none; }
  .pr-rep .bd { padding: var(--s4) var(--s5); display:flex; flex-direction:column; gap: var(--s4); }
  .pr-rep .k3 { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); text-align:center; }
  .pr-rep .k3 > div { padding: var(--s2) 4px; border-radius: var(--r-sm); background: var(--surface-2); }
  .pr-rep .k3 b { display:block; font: 600 var(--t-h2)/1.15 var(--f-display); font-variant-numeric: tabular-nums; }
  .pr-rep .k3 small { font-size: var(--t-micro); color: var(--ink-2); line-height:1.3; display:block; }
  .pr-rep h3 { font-size: var(--t-label-s); font-weight:600; color: var(--ink-2); margin-bottom: 6px; display:flex; align-items:center; gap:6px; }
  .pr-rep h3 .ico { width: 18px; height: 18px; padding: 3px; border-radius: 6px; background: var(--ok-cont); color: var(--ok); }
  .pr-rep h3.hl .ico { background: var(--hint-cont); color: var(--hint); } .pr-rep h3.ex .ico { background: var(--pri-soft); color: var(--pri); }
  .pr-rep li { font-size: var(--t-body-s); line-height:1.6; margin-inline-start: 18px; }
  .pr-rep li::marker { color: var(--ink-3); }
  .pr-rep .ft { padding: var(--s3) var(--s5); border-top:1px dashed var(--line-2); font-size: var(--t-micro); color: var(--ink-3); display:flex; align-items:center; gap:6px; }
  .pr-mini { display:grid; grid-template-columns: repeat(7, 1fr); gap: 6px; align-items:end; height: 64px; }
  .pr-mini i { display:block; border-radius: 5px 5px 2px 2px; background: color-mix(in srgb, var(--pri) 70%, var(--surface)); height: calc(var(--h) * 100%); min-height: 3px; transform-origin: bottom; animation: pr-grow .7s var(--e-dec) both; animation-delay: calc(var(--k) * 50ms); }
  .pr-mini i.z { background: var(--surface-3); }
  .pr-mini-l { display:grid; grid-template-columns: repeat(7, 1fr); gap: 6px; margin-top: 4px; font-size: var(--t-micro); color: var(--ink-3); text-align:center; white-space:nowrap; overflow:hidden; }
  .pr-share { display:grid; grid-template-columns: repeat(4, 1fr); gap: var(--s3); margin-top: var(--s4); }
  .pr-share button { display:flex; flex-direction:column; align-items:center; gap: 6px; font-size: var(--t-micro); font-weight:600; color: var(--ink-2); min-height: 72px; text-align:center; }
  .pr-share .itile { border-radius: 50%; }
  /* reward */
  .pr-rw-stage { position:relative; width: 260px; height: 200px; display:grid; place-items:center; margin: 0 auto; isolation:isolate; }
  .pr-rw-stage .rays { position:absolute; inset: -20px 10px; border-radius:50%; background: repeating-conic-gradient(from 0deg, color-mix(in srgb, var(--rw) 30%, transparent) 0 9deg, transparent 9deg 22deg); -webkit-mask: radial-gradient(closest-side, #000 20%, transparent 75%); mask: radial-gradient(closest-side, #000 20%, transparent 75%); animation: spin 30s linear infinite; z-index:-1; }
  .pr-rw-stage .glow { position:absolute; width: 190px; height: 190px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--rw) 32%, transparent), transparent); animation: halo 3s var(--e-std) infinite; z-index:-1; }
  .pr-rw-stage .aw { animation: pr-unlock .9s var(--e-spring2) .1s both; }
  .pr-rw-stage .who { position:absolute; bottom: -6px; inset-inline-start: -8px; animation: fade-up var(--d-xl) var(--e-dec) .45s both; }
  .pr-rw-stage .sp { position:absolute; width: 12px; height: 12px; background: var(--rw); clip-path: polygon(50% 0, 62% 38%, 100% 50%, 62% 62%, 50% 100%, 38% 62%, 0 50%, 38% 38%); animation: a-twinkle 1.8s ease-in-out infinite; }
  [data-motion=reduced] .pr-chart .bar-v, [data-motion=reduced] .pr-line *, [data-motion=reduced] .pr-cal-bar i, [data-motion=reduced] .pr-stack i, [data-motion=reduced] .pr-unit .bar > i, [data-motion=reduced] .pr-tro .art, [data-motion=reduced] .pr-aov *, [data-motion=reduced] .pr-flame *, [data-motion=reduced] .pr-flame::before, [data-motion=reduced] .pr-wkc i, [data-motion=reduced] .pr-wallet .bar i, [data-motion=reduced] .pr-energy i, [data-motion=reduced] .pr-energy i::before, [data-motion=reduced] .pr-orb, [data-motion=reduced] .pr-mini i, [data-motion=reduced] .pr-rw-stage *, [data-motion=reduced] .pr-ach-hd .bar > i, [data-motion=reduced] .pr-chart .val { animation: none !important; }
  @media (prefers-reduced-motion: reduce) { .pr-chart .bar-v, .pr-line *, .pr-cal-bar i, .pr-stack i, .pr-unit .bar > i, .pr-tro .art, .pr-aov *, .pr-flame *, .pr-flame::before, .pr-wkc i, .pr-wallet .bar i, .pr-energy i, .pr-energy i::before, .pr-orb, .pr-mini i, .pr-rw-stage *, .pr-ach-hd .bar > i { animation: none !important; } }
  `);

  /* ═══════════ helpers ═══════════ */
  /** count numbers up from 0 on mount (skipped under reduced motion) */
  function countUp(root) {
    if (still()) return;
    root.querySelectorAll('[data-count]').forEach((el) => {
      const to = +el.dataset.count; if (!isFinite(to) || to <= 0) return;
      const t0 = performance.now(), dur = 750;
      const step = (now) => { const k = Math.min(1, (now - t0) / dur), e = 1 - Math.pow(1 - k, 3); el.textContent = String(Math.round(to * e)); if (k < 1 && el.isConnected) requestAnimationFrame(step); };
      el.textContent = '0'; requestAnimationFrame(step);
    });
  }
  // time flows with the reading direction: Saturday sits at the right in Arabic
  function barChart(vals, labels, o = {}) {
    const W = 320, H = o.h || 160, top = 18, bot = 24, nB = vals.length, gap = 10;
    const max = Math.max(o.goal || 0, ...vals) * 1.15 || 1;
    const bw = (W - gap * (nB + 1)) / nB;
    const y = (v) => H - bot - (v / max) * (H - top - bot);
    let g = `<defs><linearGradient id="pr-gb" x1="0" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:color-mix(in srgb, var(--pri) 70%, #fff)"/><stop offset="1" style="stop-color:var(--pri)"/></linearGradient><linearGradient id="pr-ga" x1="0" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:color-mix(in srgb, var(--acc) 65%, #fff)"/><stop offset="1" style="stop-color:var(--acc)"/></linearGradient></defs>`;
    let bars = '';
    vals.forEach((v, i) => {
      const k = rtl() ? nB - 1 - i : i; const x = gap + k * (bw + gap);
      const fut = o.today != null && i > o.today, today = i === o.today;
      const hv = fut ? Math.max(14, (o.goal || 0) / max * (H - top - bot)) : Math.max(v ? 3 : 0, H - bot - y(v));
      const yy = fut ? H - bot - hv : y(v);
      bars += `<rect x="${x.toFixed(1)}" y="${yy.toFixed(1)}" width="${bw.toFixed(1)}" height="${hv.toFixed(1)}" rx="6" class="bar-v${today ? ' today' : ''}${fut ? ' fut' : ''}" style="--i:${i}"/>`;
      if (!fut && v) bars += `<text x="${(x + bw / 2).toFixed(1)}" y="${(yy - 5).toFixed(1)}" text-anchor="middle" class="val">${v}</text>`;
      bars += `<text x="${(x + bw / 2).toFixed(1)}" y="${H - 6}" text-anchor="middle" class="lbl"${today ? ' style="fill:var(--ink);font-weight:700"' : ''}>${labels[i]}</text>`;
    });
    if (o.goal) { const gy = y(o.goal); g += `<line x1="0" y1="${gy.toFixed(1)}" x2="${W}" y2="${gy.toFixed(1)}" class="goal"/><text x="${rtl() ? 2 : W - 2}" y="${(gy - 4).toFixed(1)}" text-anchor="${rtl() ? 'start' : 'end'}" class="gl-t">${o.goalLbl || ''}</text>`; }
    return `<svg class="chart" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${EM.esc(o.alt || '')}">${g}${bars}</svg>`;
  }
  function lineChart(vals, labels, o = {}) {
    const W = 320, H = 130, top = 16, bot = 22, side = 14; const min = o.min ?? 0, max = o.max ?? 100;
    const x = (i) => { const k = rtl() ? vals.length - 1 - i : i; return side + (k / (vals.length - 1)) * (W - 2 * side); };
    const y = (v) => H - bot - ((v - min) / (max - min)) * (H - top - bot);
    const pts = vals.map((v, i) => `${x(i).toFixed(1)},${y(v).toFixed(1)}`);
    let g = `<defs><linearGradient id="pr-gl" x1="0" y1="0" x2="0" y2="1"><stop offset="0" style="stop-color:var(--pri);stop-opacity:.28"/><stop offset="1" style="stop-color:var(--pri);stop-opacity:0"/></linearGradient></defs>`;
    g += [25, 50, 75].map((v) => `<line x1="${side}" x2="${W - side}" y1="${y(v)}" y2="${y(v)}" class="gl"/>`).join('');
    g += `<path d="M${pts[0]} L${pts.join(' L')} L${x(vals.length - 1)},${H - bot} L${x(0)},${H - bot} Z" class="ar"/>`;
    g += `<polyline points="${pts.join(' ')}" class="ln" pathLength="1"/>`;
    vals.forEach((v, i) => { g += `<circle cx="${x(i)}" cy="${y(v)}" r="${i === vals.length - 1 ? 5 : 3.5}" class="dt" style="--i:${i}"/>`; g += `<text x="${x(i)}" y="${H - 5}" text-anchor="middle" class="lbl">${labels[i]}</text>`; });
    const li = vals.length - 1; g += `<text x="${x(li)}" y="${y(vals[li]) - 10}" text-anchor="middle" class="val">${vals[li]}%</text>`;
    return `<svg class="chart pr-line" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${EM.esc(o.alt || '')}">${g}</svg>`;
  }
  const badge = (a, lg) => {
    const p = a.done ? 1 : a.p ? a.p[0] / a.p[1] : 0;
    return `<span class="pr-bdg${a.done ? ' done' : ''}${lg ? ' lg' : ''}"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" class="bg"/><path d="${ui.OCT}" class="tr" transform="translate(50 50) scale(.86) translate(-50 -50)"/>${a.done ? '' : `<path d="${ui.OCT}" class="pg" pathLength="1" stroke-dasharray="${p.toFixed(3)} 1" transform="translate(50 50) scale(.86) translate(-50 -50)"/>`}</svg>${ic(a.icon, lg ? 's32' : 's28')}</span>`;
  };
  /* each achievement gets a 3D piece: trophies, medals, badges, the crown */
  const ACH_ART = { wrench: 'badge', star: 'star', flame: 'flame', focus: 'hourglass', crown: 'crown', refresh: 'medal', clipcheck: 'exam', bolt: 'target' };
  const achArt = (a, size, lg) => `<span class="aw">${ILL(ACH_ART[a.icon] || 'trophy', { size }, badge(a, lg))}</span>`;
  const mastC = ['var(--surface-3)', 'color-mix(in srgb,var(--pri) 22%,var(--surface))', 'color-mix(in srgb,var(--pri) 48%,var(--surface))', 'var(--pri)', 'var(--gold)'];
  const sparks = (pts) => pts.map(([x, y, s, d]) => `<i class="sp" style="left:${x}%;top:${y}%;width:${s}px;height:${s}px;animation-delay:${d}s"></i>`).join('');

  /* ═══════════ stats ═══════════ */
  EM.reg({
    id: 'stats', sec: 'progress', ar: 'الإحصاءات', en: 'Statistics', tab: 'me', spec: 'SCR-PRG-01',
    states: ['default', 'loading', 'empty'],
    render(p, c) {
      const title = t('إحصاءاتك', 'Your statistics');
      if (c.state === 'loading') return ui.page({ title, body: ui.skel('cards') });
      if (c.state === 'empty') return ui.page({ title, body: ui.empty({ art: `<div class="art art-hero">${ILL('chart', { size: 128 }, ui.cmp('welcome', { size: 104, force: true }))}</div>`, title: t('لا أرقام بعد', 'No numbers yet'), body: t('بعد أول محطة تظهر هنا دقائقك ودقتك، وكيف تتطابق ثقتك مع إجاباتك.', 'After your first station you will see your minutes, accuracy, and how your confidence matches your answers.'), btn: { label: t('ابدأ محطة', 'Start a station'), go: 'lesson', p: {} } }) });
      const bac = EM.isBac(), wk = D().week, mins = wk.minutes[EM.st.stage], tot = mins.reduce((a, b) => a + b, 0);
      const range = EM.st.statsRange || 'week';
      const month = range === 'month';
      const vals = month ? (bac ? [210, 245, 260, tot] : [62, 80, 74, tot]) : mins;
      const labels = month ? [t('أ1', 'W1'), t('أ2', 'W2'), t('أ3', 'W3'), t('الآن', 'Now')] : wk.days.map((d) => T(d));
      const cal = bac ? [[A('متأكد', 'Sure'), 58, 89], [A('ربما', 'Maybe'), 30, 63], [A('أخمّن', 'Guess'), 12, 35]] : [[A('متأكد', 'Sure'), 52, 91], [A('ربما', 'Maybe'), 33, 68], [A('أخمّن', 'Guess'), 15, 41]];
      const goalMin = EM.st.planGoal?.[EM.st.stage]?.min || (bac ? 45 : 15);
      // readable insights from the same numbers
      const past = mins.slice(0, wk.today + 1), bi = past.indexOf(Math.max(...past)), met = past.filter((v) => v >= goalMin).length;
      const mi = vals.indexOf(Math.max(...vals));
      const ins = month
        ? [['trendup', t(`أقوى أسبوع: ${labels[mi]} · ${vals[mi]} دقيقة`, `Strongest week: ${labels[mi]} · ${vals[mi]} min`)], ['up', t('أكثر من الشهر الماضي بـ 12%', '12% more than last month')]]
        : [['star', t(`أفضل يوم: ${T(wk.days[bi])} · ${past[bi]} دقيقة`, `Best day: ${T(wk.days[bi])} · ${past[bi]} min`)], ['target', t(`بلغت الهدف في ${met} من ${past.length} أيام`, `Goal met on ${met} of ${past.length} days`)]];
      const body = `<div class="pad">${ui.seg([{ k: 'week', label: t('هذا الأسبوع', 'This week') }, { k: 'month', label: t('هذا الشهر', 'This month') }], range, 'range')}</div>
        <div class="pr-kpis mt4 stagger">
          <div><span class="ik">${ic('clock', 's18')}</span><b data-count="${month ? vals.reduce((a, b) => a + b, 0) : tot}">${month ? vals.reduce((a, b) => a + b, 0) : tot}</b><small>${t('دقيقة دراسة', 'study minutes')}</small><span class="delta up">${ic('up', 's16')}${month ? '12%' : '18%'}</span></div>
          <div><span class="ik acc">${ic('target', 's18')}</span><b><span data-count="${bac ? 78 : 82}">${bac ? 78 : 82}</span><span style="font-size:.55em">%</span></b><small>${t('دقة الإجابات', 'accuracy')}</small><span class="delta up">${ic('up', 's16')}4%</span></div>
          <div><span class="ik hint">${ic('bolt', 's18')}</span><b><span data-count="${bac ? 59 : 64}">${bac ? 59 : 64}</span><span style="font-size:.55em">%</span></b><small>${t('من أول محاولة', 'first try')}</small><span class="delta dn">${ic('down', 's16')}2%</span></div>
        </div>
        ${ui.sec(month ? t('الدقائق أسبوعًا بأسبوع', 'Minutes week by week') : t('الدقائق يومًا بيوم', 'Minutes day by day'))}
        <div class="pad"><div class="card pr-chart"><div class="pr-ins">${ins.map(([i, s]) => `<span>${ic(i)}${s}</span>`).join('')}</div>${barChart(vals, labels, { today: month ? null : wk.today, goal: month ? null : goalMin, goalLbl: t('الهدف', 'goal'), alt: t('دقائق الدراسة', 'Study minutes') })}</div></div>
        ${ui.sec(t('هل ثقتك في محلها؟', 'Is your confidence right?'))}
        <div class="pad"><div class="card"><div class="pr-cal">${cal.map((r, i) => `<div class="pr-cal-row"><span class="nm">${T(r[0])}<small>${r[1]}% ${t('من إجاباتك', 'of answers')}</small></span><div class="pr-cal-bar" role="img" aria-label="${EM.esc(T(r[0]))} ${r[2]}%"><i class="${['', 'mid', 'low'][i]}" style="width:${r[2]}%;animation-delay:${i * 120}ms"></i><u style="inset-inline-start:${[85, 60, 33][i]}%"></u></div><span class="v">${r[2]}%</span></div>`).join('')}</div>
          <div class="legend mt3"><span><i style="background:var(--pri)"></i>${t('نسبة الصواب', 'correct')}</span><span><i style="background:var(--ink);width:3px"></i>${t('المتوقع لهذه الثقة', 'expected for this confidence')}</span></div>
          <div class="pr-tip mt3">${ILL('lightbulb', { size: 40 }, ic('bulb', 's20'))}<div>${bac ? t('ثقتك متوازنة تقريبًا. لكن 2 من أخطاء هذا الأسبوع كانت وأنت «متأكد»، في إشارة المشتق. جولة الإصلاح تبدأ بهما.', 'Your confidence is nearly calibrated. Yet 2 of this week\'s mistakes came when you were "sure", on the sign of the derivative. The fix round starts with them.') : t('عندما تقول «متأكد» تصيب 91%. خطآن فقط كانا وأنت متأكد، وهما أول ما تصلحه جولة الإصلاح.', 'When you say "sure" you are right 91% of the time. Only two mistakes came while sure, and the fix round starts with them.')}</div></div></div></div>
        ${ui.sec(t('الدقة عبر الأسابيع', 'Accuracy over the weeks'))}
        <div class="pad"><div class="card pr-chart">${lineChart(bac ? [61, 66, 70, 69, 74, 78] : [70, 72, 76, 74, 79, 82], [t('أ1', 'W1'), t('أ2', 'W2'), t('أ3', 'W3'), t('أ4', 'W4'), t('أ5', 'W5'), t('الآن', 'Now')], { min: 40, max: 100, alt: t('الدقة', 'Accuracy') })}</div></div>
        <div class="list mt6">${ui.li({ icon: 'chart', title: t('تغطية المنهج', 'Syllabus coverage'), sub: bac ? t('حسب وزن كل وحدة', 'By unit weight') : t('حسب الكتاب والوحدة', 'By book and unit'), go: 'mastery' })}${ui.li({ icon: 'mosaic', title: t('خريطة المهارات', 'Skill map'), go: 'skillmap' })}${ui.li({ icon: 'users', title: t('تقرير لولي الأمر', 'Guardian report'), sub: t('ملخص الأسبوع للمشاركة', 'A shareable week summary'), go: 'report' })}</div>`;
      return ui.page({ title, large: true, sub: t('أرقامك على جهازك فقط.', 'Your numbers stay on your device.'), body });
    },
    mount(root) { countUp(root); },
    acts: { range(el) { EM.st.statsRange = el.dataset.v; EM.refresh(); } },
  });

  /* ═══════════ mastery / coverage ═══════════ */
  const uThumb = (key, u) => { const a = ILL(key, { size: 44, anim: false }); return `<span class="pr-uth${u.p ? '' : ' dim'}">${a || `<span class="n">${u.n}</span>`}${a ? `<i>${u.n}</i>` : ''}</span>`; };
  EM.reg({
    id: 'mastery', sec: 'progress', ar: 'تغطية المنهج', en: 'Syllabus coverage', tab: 'me', spec: 'SCR-PRG-04',
    render() {
      const bac = EM.isBac(); const books = D().curriculum[EM.st.stage];
      // split a unit's progress into mastery shares (illustrative, sums to unit progress)
      const shares = (p) => { const m = p * 0.35, pr = p * 0.35, f = p * 0.3; return [m, pr, f]; };
      const glyphs = (u) => { const total = u.lessons.length * 3; const p = u.p; return [4, 3, 2, 1].map((l) => [l, Math.round(total * p * [0.2, 0.3, 0.25, 0.25][4 - l])]); };
      if (bac) {
        const units = books.flatMap((b) => b.units);
        const totalW = units.reduce((a, u) => a + u.w, 0); const ready = units.reduce((a, u) => a + u.w * u.p, 0) / totalW;
        const sorted = units.slice().sort((a, b) => b.w - a.w);
        const body = `<div class="pad"><div class="card pr-mhero">${ui.ring(ready, { size: 88, sw: 8, inner: `<b class="disp" style="font-size:20px">${Math.round(ready * 100)}<small style="font-size:11px">%</small></b>` })}<div class="grow"><b class="t-label">${t('تغطية موزونة بعلامات الامتحان', 'Coverage weighted by exam marks')}</b><p class="t-body-s c2 mt1">${t('وحدة وزنها 18 تؤثر أكثر من وحدة وزنها 4. هذه هي الجاهزية نفسها التي تراها في الرئيسية.', 'A unit weighing 18 counts more than one weighing 4. This is the same readiness you see on Home.')}</p></div></div></div>
          ${ui.sec(t('الوحدات حسب الوزن', 'Units by weight'))}
          <div class="pad"><div class="card" style="padding:0 var(--s4)">${sorted.map((u) => `<div class="pr-unit">${uThumb(`u-bac-${u.n}`, u)}<div class="grow"><b class="t-label-s" style="font-weight:600">${T(u)}</b><div class="row gap2 mt2"><div class="grow">${ui.bar(u.p, u.p < 0.35 && u.w >= 14 ? 'acc' : '')}</div><span class="num t-micro c2">${Math.round(u.p * 100)}%</span></div></div><span class="w">${t('وزن', 'wt')} ${u.w}<br><span class="cp">${EM.sgn(+(u.w * (1 - u.p) / totalW * 100).toFixed(1), '%')}</span></span></div>`).join('')}</div>
          <p class="t-micro c3 mt2">${t('الرقم الأزرق: ما تضيفه الوحدة إلى جاهزيتك إن أتقنتها. الأوزان تقديرية (D-011).', 'Blue figure: what the unit would add to your readiness if mastered. Weights are estimates (D-011).')}</p></div>`;
        return ui.page({ title: t('تغطية المنهج', 'Syllabus coverage'), large: true, sub: t('أين أنت من كل وحدة، ومن الامتحان كله.', 'Where you stand in each unit, and in the whole exam.'), body });
      }
      const all = books.flatMap((b) => b.units); const cov = all.reduce((a, u) => a + u.p, 0) / all.length;
      const bookArt = { alg: 'algebra', geo: 'geometry' };
      const body = `<div class="pad"><div class="card pr-mhero">${ui.ring(cov, { size: 88, sw: 8, inner: `<b class="disp" style="font-size:20px">${Math.round(cov * 100)}<small style="font-size:11px">%</small></b>` })}<div class="grow"><b class="t-label">${t('من منهج التاسع', 'of the Grade 9 syllabus')}</b><div class="legend mt2">${[4, 3, 2, 1].map((l) => `<span>${ui.mg(l, 18)}${T(EM.MASTERY[l])}</span>`).join('')}</div></div></div></div>
        ${books.map((b) => { const bp = b.units.reduce((a, u) => a + u.p, 0) / b.units.length; return `<div class="pr-bookh">${ILL(bookArt[b.id] || 'book', { size: 40, anim: false })}<h2>${T(b)}</h2><span class="num">${Math.round(bp * 100)}%</span></div><div class="pad"><div class="card" style="padding:0 var(--s4)">${b.units.map((u) => { const [m, pr, f] = shares(u.p); return `<div class="pr-unit">${uThumb(`u-g9-${b.id}-${u.n}`, u)}<div class="grow"><b class="t-label-s" style="font-weight:600">${T(u)}</b>${u.soon ? ` <span class="tag">${t('قريبًا', 'Soon')}</span>` : ''}<div class="pr-stack mt2" role="img" aria-label="${Math.round(u.p * 100)}%"><i style="width:${m * 100}%;background:var(--gold)"></i><i style="width:${pr * 100}%;background:var(--pri)"></i><i style="width:${f * 100}%;background:${mastC[2]}"></i></div>${u.p ? `<div class="gl">${glyphs(u).filter((g) => g[1]).map((g) => `<span>${ui.mg(g[0], 16)}${g[1]}</span>`).join('')}</div>` : ''}</div><span class="w">${Math.round(u.p * 100)}%</span></div>`; }).join('')}</div></div>`; }).join('')}`;
      return ui.page({ title: t('تغطية المنهج', 'Syllabus coverage'), large: true, sub: t('كل كتاب ووحدة، ومستوى مهاراتها.', 'Each book and unit, and how settled its skills are.'), body });
    },
  });

  /* ═══════════ achievements ═══════════ */
  const ACH = () => D().achievements.filter((a) => !a.bac || EM.isBac());
  EM.reg({
    id: 'achievements', sec: 'progress', ar: 'الإنجازات', en: 'Achievements', tab: 'me', spec: 'SCR-PRG-05',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ title: t('الإنجازات', 'Achievements'), body: ui.empty({ art: `<div class="art art-hero">${ILL('trophy', { size: 128 }, `<span class="itile lg gold">${ic('trophy', 's28')}</span>`)}</div>`, title: t('أول إنجاز قريب', 'Your first badge is close'), body: t('الإنجازات تُكسب بالتعلم نفسه: إصلاح خطأ، مراجعة في وقتها، إتقان مهارة.', 'Badges come from learning itself: fixing a mistake, reviewing on time, mastering a skill.') }) });
      const list = ACH(); const done = list.filter((a) => a.done);
      const card = (a) => `<button class="pr-tro ${a.done ? 'done' : 'lock'}" data-open="achievement" data-p='{"id":"${a.id}"}'><span class="ped">${achArt(a, 76)}</span>${a.done ? '' : `<span class="lk">${ic('lock')}</span>`}<b>${T(a)}</b>${a.done ? `<small>${T(a.date)}</small>` : `${ui.bar(a.p[0] / a.p[1], 'gold')}<small class="num">${a.p[0]}/${a.p[1]}</small>`}</button>`;
      const body = `<div class="pr-ach-hd"><span class="art-hero">${ILL('trophy', { size: 88 }, `<span class="itile gold lg">${ic('trophy', 's28')}</span>`)}</span><div class="grow"><b class="t-h2">${n(done.length)} <span class="c3 t-label-s">/ ${list.length}</span></b><p class="t-micro c2">${t('إنجازات مكتملة · بلا ترتيب ولا منافسة', 'badges earned · no ranks, no competition')}</p><div class="mt2">${ui.bar(done.length / list.length, 'gold')}</div></div></div>
        ${ui.sec(t('مكتملة', 'Earned'))}<div class="pr-ach stagger">${done.map(card).join('')}</div>
        ${ui.sec(t('في الطريق', 'In progress'))}<div class="pr-ach stagger">${list.filter((a) => !a.done).map(card).join('')}</div>`;
      return ui.page({ title: t('الإنجازات', 'Achievements'), large: true, body });
    },
  });
  EM.reg({
    id: 'achievement', sec: 'progress', ar: 'تفاصيل إنجاز', en: 'Achievement detail', overlay: true, base: 'achievements', spec: 'SCR-PRG-05b',
    render(p) {
      const a = D().achievements.find((x) => x.id === p.id) || D().achievements[0];
      const stage = `<div class="pr-aov ${a.done ? 'done' : 'lock'}"><span class="rays"></span><span class="glow"></span>${achArt(a, 132, true)}${a.done ? sparks([[16, 22, 12, 0], [80, 16, 9, 0.6], [86, 66, 11, 1.1], [10, 70, 8, 0.3]]) : `<span class="lk">${ic('lock', 's18')}</span>`}</div>`;
      return `<div class="col center" style="text-align:center">${stage}<span class="overline mt2">${a.done ? t('مكتمل', 'Earned') : t('في الطريق', 'In progress')}</span><h2 class="t-h1">${T(a)}</h2><p class="t-body-s c2">${T(a.d)}</p></div>
        ${a.done ? `<div class="banner ok mt4">${ic('check', 's20')}<div>${t('كُسب في', 'Earned on')} ${T(a.date)} · ${EM.sgn(15)} ${t('جوهرة', 'gems')}</div></div>` : `<div class="mt4"><div class="row between t-micro c2" style="margin-bottom:6px"><span>${t('التقدّم', 'Progress')}</span><span class="num">${a.p[0]}/${a.p[1]}</span></div>${ui.bar(a.p[0] / a.p[1], 'gold')}</div><p class="t-body-s c2 mt3">${t(`بقي ${a.p[1] - a.p[0]}. يأتي وحده مع الدراسة المعتادة.`, `${a.p[1] - a.p[0]} to go. It comes on its own with regular study.`)}</p>`}
        <div class="mt6">${ui.btn(t('حسنًا', 'OK'), { block: true, close: true, kind: 'ton' })}</div>`;
    },
  });

  /* ═══════════ streak (G9) / rhythm (BAC) ═══════════ */
  EM.reg({
    id: 'streak', sec: 'progress', ar: 'السلسلة والإيقاع', en: 'Streak & rhythm', tab: 'me', spec: 'SCR-PRG-06',
    render() {
      const me = EM.me(), bac = EM.isBac();
      // December: 1st falls on a Tuesday; reference day is Tue 8 Dec
      const days = [];
      for (let i = 0; i < 3; i++) days.push('<i class="x"></i>');
      for (let d = 1; d <= 31; d++) {
        let cls = '';
        if (d < 8) cls = bac ? ([1, 2, 3, 5, 7].includes(d) ? 'on' : '') : (d === 3 ? 'sh' : d >= 4 || d === 1 || d === 2 ? 'on' : '');
        if (d === 8) cls = 'on today';
        days.push(`<i class="${cls}">${d}</i>`);
      }
      const head = D().week.days.map((x) => `<span class="h">${T(x)}</span>`).join('');
      const month = `<div class="card"><div class="row between" style="margin-bottom:var(--s3)"><b class="t-label">${t('كانون الأول', 'December')}</b><div class="legend">${bac ? `<span><i style="background:var(--pri)"></i>${t('يوم دراسة', 'study day')}</span>` : `<span><i style="background:var(--acc)"></i>${t('يوم دراسة', 'study day')}</span><span><i style="background:var(--pri-cont)"></i>${t('حماه درع', 'shielded')}</span>`}</div></div><div class="pr-month" style="direction:${rtl() ? 'rtl' : 'ltr'}">${head}${days.join('')}</div></div>`;
      if (bac) {
        const body = `<div class="pr-hero">${ui.ring(me.rhythm[0] / me.rhythm[1], { size: 124, sw: 10, inner: `<b class="disp" style="font-size:30px">${me.rhythm[0]}<span class="c3" style="font-size:16px">/${me.rhythm[1]}</span></b>` })}<h1 class="t-h1 mt2">${t('إيقاعك هذا الأسبوع', 'Your rhythm this week')}</h1><p class="t-body-s c2" style="max-width:30ch">${t('لا سلاسل تنكسر هنا. نعدّ الأيام التي درست فيها من أصل الأيام التي خططت لها.', 'No streaks to break here. We count the days you studied out of the days you planned.')}</p></div>
          <div class="pad col gap3">${month}
          <div class="card row">${ILL('calendar', { size: 48, anim: false }, `<span class="itile">${ic('trendup')}</span>`)}<div class="grow"><b class="t-label">${t('متوسط آخر 4 أسابيع: 4.5 من 5', 'Last 4 weeks: 4.5 of 5 on average')}</b><p class="t-micro c2">${t('إيقاع ثابت يكفي لإكمال المنهج قبل آذار.', 'A steady rhythm that finishes the syllabus before March.')}</p></div></div>
          ${ui.btn(t('عدّل أيام الدراسة', 'Edit study days'), { kind: 'out', block: true, go: 'goal-edit', icon: 'sliders' })}</div>`;
        return ui.page({ title: t('الإيقاع الأسبوعي', 'Weekly rhythm'), body });
      }
      const flame = ILL('flame', { size: 128 });
      const hero = flame
        ? `<div class="pr-flame"><span class="aw">${flame}</span><b data-count="${me.streak}">${me.streak}</b></div>`
        : `<div class="big"><span class="cacc">${ic('flame')}</span><span data-count="${me.streak}">${me.streak}</span></div>`;
      const shield = (on) => ILL('shield', { size: 40, anim: false }, ic('shield', 's20'));
      const body = `<div class="pr-hero">${hero}<h1 class="t-h1">${t('أيام متتالية', 'days in a row')}</h1><p class="t-body-s c2" style="max-width:30ch">${t('محطة واحدة أو مراجعة واحدة في اليوم تكفي لتستمر السلسلة.', 'One station or one review a day keeps the streak going.')}</p></div>
        <div class="pad col gap3">
          <div class="card"><div class="pr-wkc">${D().week.days.map((d, i) => `<div><i class="${i < 3 ? 'on' : ''}${i === 3 ? ' on today' : ''}">${i <= 3 ? ic('check', 's16') : ''}</i>${T(d)}</div>`).join('')}</div></div>
          <div class="card row"><div class="pr-shields">${[0, 1, 2].map((k) => `<span class="pr-shield${k >= me.shields ? ' off' : ''}">${shield(k < me.shields)}</span>`).join('')}</div><div class="grow"><b class="t-label">${t(`${me.shields} درعان`, `${me.shields} shields`)}</b><p class="t-micro c2">${t('يحمي الدرع تلقائيًا يومًا فاتك. الحد 3.', 'A shield protects a missed day automatically. Up to 3.')}</p></div>${ui.btn(t('المتجر', 'Shop'), { kind: 'ton', size: 'sm', go: 'shop', p: { cat: 'util' } })}</div>
          ${month}
          <div class="grid2"><div class="card"><div class="kpi"><b class="num">12</b><small>${t('أطول سلسلة', 'Longest streak')}</small></div></div><div class="card"><div class="kpi"><b class="num">23</b><small>${t('يوم دراسة هذا الفصل', 'study days this term')}</small></div></div></div>
          <p class="t-micro c3">${t('إن انقطعت السلسلة لا تخسر شيئًا من تقدّمك: المهارات والجواهر تبقى.', 'If the streak breaks you lose nothing of your progress: skills and gems stay.')}</p>
        </div>`;
      return ui.page({ title: t('السلسلة', 'Streak'), body });
    },
    mount(root) { countUp(root); },
  });

  /* ═══════════ gems wallet ═══════════ */
  EM.reg({
    id: 'gems', sec: 'progress', ar: 'الجواهر', en: 'Gems', tab: 'me', spec: 'SCR-PRG-07',
    render() {
      const g = EM.st.gems[EM.st.stage];
      const earn = [['book', A('إنهاء محطة', 'Finish a station'), 10], ['star', A('إتقان مهارة', 'Master a skill'), 20], ['refresh', A('مراجعة في وقتها', 'Review on time'), 5], ['tasks', A('مهام اليوم الثلاث', "All three daily quests"), 15]];
      const body = `<section class="pr-wallet"><div class="wtop"><div class="tx"><span class="overline">${t('رصيدك', 'Your balance')}</span><div class="big mt1">${ic('gem')}<span data-count="${g}">${g}</span></div></div><span class="pile">${ILL('gems', { size: 112 }, ic('gem'))}</span></div>
          <div class="caps"><div><small><span>${t('اليوم', 'Today')}</span><span class="num">30/40</span></small>${ui.bar(0.75)}<em>${t('يمكن كسب 10 أخرى اليوم', '10 more can be earned today')}</em></div><div><small><span>${t('هذا الأسبوع', 'This week')}</span><span class="num">85/120</span></small>${ui.bar(85 / 120)}<em>${t('و35 أخرى هذا الأسبوع', '35 more this week')}</em></div></div>
          <p class="why">${ic('info')}<span>${t('الحد 40 جوهرة في اليوم و120 في الأسبوع، حتى لا تصبح الجواهر هدفًا بحد ذاتها.', 'Capped at 40 a day and 120 a week, so gems never become the goal.')}</span></p></section>
        <div class="pad mt3">${ui.banner('info', t('الجواهر للتزيين فقط: إطارات الصورة وخلفيات الغرفة ومظاهر المسار والشارات. لا تشتري تلميحات ولا محتوى، ولا تُشترى بالمال.', 'Gems are cosmetic only: picture frames, room backgrounds, path looks and badges. They never buy hints or content, and are never sold for money.'), 'hint')}</div>
        <div class="pad mt3">${ui.btn(t('افتح المتجر', 'Open the shop'), { block: true, icon: 'bag', go: 'shop' })}</div>
        ${ui.sec(t('آخر الحركات', 'Recent activity'))}
        <div class="list">${D().ledger.map((x) => ui.li({ icon: x.v > 0 ? 'plus' : 'bag', tile: x.v > 0 ? 'gem' : 'mute', sm: true, title: T(x), sub: T(x.when), end: `<b class="${x.v > 0 ? 'cgem' : 'c2'}" style="font-size:var(--t-label)">${EM.sgn(x.v)}</b>`, chev: false })).join('')}</div>
        ${ui.sec(t('كيف تكسبها', 'How to earn'))}
        <div class="list">${earn.map((x) => ui.li({ icon: x[0], sm: true, title: T(x[1]), end: `<span class="cgem num">${EM.sgn(x[2])}</span>`, chev: false })).join('')}</div>`;
      return ui.page({ title: t('الجواهر', 'Gems'), body });
    },
    mount(root) { countUp(root); },
  });

  /* ═══════════ shop: cosmetics for the human characters ═══════════ */
  const SH = (id, cat, ar, en, price, x = {}) => Object.assign({ id, cat, ar, en, price }, x);
  const LOOKS = [
    SH('fr-none', 'frame', 'إطار بسيط', 'Simple frame', 0),
    SH('fr-jade', 'frame', 'حلقة اليشم', 'Jade ring', 50),
    SH('fr-sky', 'frame', 'نقاط السماء', 'Sky dots', 50),
    SH('fr-octa', 'frame', 'النجمة الثمانية', 'Eight-point star', 90),
    SH('fr-gold', 'frame', 'إكليل ذهبي', 'Gold laurel', 120),
    SH('rm-plain', 'room', 'الاستوديو', 'Studio', 0),
    SH('rm-dawn', 'room', 'فجر الزعفران', 'Saffron dawn', 80),
    SH('rm-board', 'room', 'سبورة الصف', 'Classroom board', 80),
    SH('rm-library', 'room', 'المكتبة', 'Library', 100),
    SH('rm-garden', 'room', 'حديقة الزيتون', 'Olive garden', 100),
    SH('rm-night', 'room', 'ليلة النجوم', 'Starry night', 120),
    SH('pin', 'badge', 'شارة النجمة', 'Star pin', 40, { ill: 'star', icon: 'star' }),
    SH('bd-bulb', 'badge', 'فكرة لامعة', 'Bright idea', 60, { ill: 'lightbulb', icon: 'bulb' }),
    SH('bd-geo', 'badge', 'طقم الهندسة', 'Geometry set', 70, { ill: 'geoset', icon: 'compass' }),
    SH('bd-rocket', 'badge', 'الصاروخ', 'Rocket', 80, { ill: 'rocket', icon: 'trendup' }),
    SH('bd-crown', 'badge', 'التاج', 'Crown', 120, { ill: 'crown', icon: 'crown' }),
  ];
  const SHOP = () => LOOKS.concat(D().shop.filter((it) => it.cat === 'theme' || it.cat === 'util'));
  const CATS = () => [['frame', A('الإطارات', 'Frames')], ['room', A('الغرفة', 'Room')], ['theme', A('المسار', 'Path')], ['badge', A('الشارات', 'Badges')]].concat(EM.isBac() ? [] : [['util', A('أدوات', 'Utility')]]);
  EM.st.pathTheme = EM.st.pathTheme || { g9: 'th-paper', bac: 'th-paper' };
  EM.st.look = EM.st.look || { g9: { frame: 'fr-none', room: 'rm-plain', badge: 'pin' }, bac: { frame: 'fr-none', room: 'rm-plain', badge: null } };
  const look = () => EM.st.look[EM.st.stage];
  const owned = (it) => it.price === 0 || EM.st.owned[EM.st.stage].includes(it.id);
  const equipped = (it) => { const l = look(); return it.cat === 'frame' ? l.frame === it.id : it.cat === 'room' ? l.room === it.id : it.cat === 'badge' ? l.badge === it.id : it.cat === 'theme' ? EM.st.pathTheme[EM.st.stage] === it.id : false; };
  const itName = (it) => T(it);
  const byId = (id) => SHOP().find((x) => x.id === id);

  /** room backgrounds: small clay scenes behind the character */
  function room(id) {
    const P = EMA.P;
    const wrap = (b) => `<svg class="pr-room" viewBox="0 0 160 120" preserveAspectRatio="xMidYMid slice" aria-hidden="true">${b}</svg>`;
    const floor = (c) => `<ellipse cx="80" cy="132" rx="110" ry="38" fill="${c}"/>`;
    if (id === 'rm-dawn') return wrap(`<defs><linearGradient id="pr-rdawn" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${P.saffron[0]}"/><stop offset=".7" stop-color="${P.coral[0]}"/></linearGradient></defs><rect width="160" height="120" fill="url(#pr-rdawn)"/><circle cx="118" cy="44" r="18" fill="${P.saffron[1]}"/><circle cx="118" cy="44" r="26" fill="${P.saffron[0]}" opacity=".45"/><path d="M0 86Q40 62 84 82T160 74V120H0Z" fill="${P.coral[1]}" opacity=".55"/><path d="M0 98Q52 80 104 96T160 92V120H0Z" fill="${P.coral[2]}" opacity=".6"/>${floor(P.camel[1])}`);
    if (id === 'rm-night') return wrap(`<defs><linearGradient id="pr-rnight" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${P.navy[3]}"/><stop offset="1" stop-color="${P.indigo[2]}"/></linearGradient></defs><rect width="160" height="120" fill="url(#pr-rnight)"/>${[[20, 18, 1.4], [44, 34, 1], [70, 14, 1.2], [100, 28, .9], [138, 16, 1.4], [30, 52, .8], [124, 54, 1], [150, 40, .8], [86, 44, .7]].map(([x, y, r]) => `<circle cx="${x}" cy="${y}" r="${r}" fill="#fff" opacity=".85"/>`).join('')}<circle cx="122" cy="30" r="12" fill="${P.brass[0]}"/><circle cx="128" cy="26" r="11" fill="${P.navy[3]}" opacity=".95"/>${floor(P.navy[1])}`);
    if (id === 'rm-board') return wrap(`<rect width="160" height="120" fill="${P.camel[0]}"/><rect x="22" y="14" width="116" height="62" rx="5" fill="${P.camel[2]}"/><rect x="26" y="18" width="108" height="54" rx="3" fill="#24493F"/><g fill="none" stroke="#EAF2EE" stroke-width="1.6" stroke-linecap="round" opacity=".8"><path d="M36 34q4-6 8 0t8 0M58 30v8M54 34h8M68 31h8M68 35h8M82 34q3-5 7 0"/><path d="M38 52l12-10 14 12"/><circle cx="110" cy="44" r="10"/><path d="M110 34v20M100 44h20"/></g><rect x="40" y="72" width="80" height="4" rx="2" fill="${P.camel[3]}"/>${floor(P.camel[1])}`);
    if (id === 'rm-library') return wrap(`<rect width="160" height="120" fill="${P.cream[1]}"/>${[18, 52].map((y) => `<rect x="10" y="${y + 28}" width="140" height="4" rx="2" fill="${P.camel[2]}"/>${[['indigo', 10, 24], ['jade', 18, 20], ['coral', 25, 26], ['saffron', 33, 22], ['plum', 40, 25], ['sky', 104, 23], ['rose', 112, 26], ['navy', 120, 21], ['mint', 127, 24], ['brass', 135, 22]].map(([m, x, h]) => `<rect x="${x + (y === 52 ? 4 : 0)}" y="${y + 28 - h}" width="6.5" height="${h}" rx="1.5" fill="${P[m][1]}"/>`).join('')}`).join('')}${floor(P.camel[1])}`);
    if (id === 'rm-garden') return wrap(`<defs><linearGradient id="pr-rgarden" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${P.sky[0]}"/><stop offset="1" stop-color="${P.mint[0]}"/></linearGradient></defs><rect width="160" height="120" fill="url(#pr-rgarden)"/><path d="M0 84Q50 66 100 80T160 76V120H0Z" fill="${P.green[0]}"/><rect x="128" y="50" width="5" height="36" rx="2" fill="${P.camel[3]}"/><circle cx="130" cy="44" r="15" fill="${P.green[2]}"/><circle cx="121" cy="50" r="10" fill="${P.green[1]}"/><circle cx="140" cy="50" r="10" fill="${P.green[1]}"/>${[[124, 42], [136, 46], [130, 54]].map(([x, y]) => `<ellipse cx="${x}" cy="${y}" rx="2" ry="1.4" fill="${P.plum[2]}"/>`).join('')}<rect x="22" y="58" width="4" height="26" rx="2" fill="${P.camel[3]}"/><circle cx="24" cy="54" r="10" fill="${P.green[2]}"/>${floor(P.green[1])}`);
    return wrap(`<rect width="160" height="120" style="fill:var(--surface-2)"/><circle cx="80" cy="60" r="56" style="fill:color-mix(in srgb, var(--pri) 12%, transparent)"/>${`<ellipse cx="80" cy="132" rx="110" ry="38" style="fill:color-mix(in srgb, var(--pri) 18%, var(--surface))"/>`}`);
  }
  /** picture frames around the round portrait */
  function frame(id) {
    const P = EMA.P;
    const s = (b) => `<svg class="frm" viewBox="-9 -9 118 118" aria-hidden="true">${b}</svg>`;
    if (id === 'fr-jade') return s(`<circle cx="50" cy="50" r="50" fill="none" stroke="${P.jade[2]}" stroke-width="7"/><circle cx="50" cy="50" r="50" fill="none" stroke="url(#ad-jade)" stroke-width="6"/><path d="M14 28A44 44 0 0 1 40 8" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" opacity=".6"/>`);
    if (id === 'fr-sky') return s(`<circle cx="50" cy="50" r="50" fill="none" stroke="${P.sky[1]}" stroke-width="3" opacity=".5"/><circle cx="50" cy="50" r="50" fill="none" stroke="${P.sky[2]}" stroke-width="6" stroke-linecap="round" stroke-dasharray="0 10.47"/>`);
    if (id === 'fr-octa') return s(`<g fill="none" stroke-linejoin="round"><rect x="6" y="6" width="88" height="88" rx="8" stroke="${P.indigo[2]}" stroke-width="4"/><rect x="6" y="6" width="88" height="88" rx="8" transform="rotate(45 50 50)" stroke="${P.indigo[1]}" stroke-width="4"/></g><circle cx="50" cy="50" r="50" fill="none" stroke="${P.indigo[0]}" stroke-width="2.5"/>`);
    if (id === 'fr-gold') { const leaf = (a, side) => { const r = 52, x = 50 + r * Math.cos(a), y = 50 + r * Math.sin(a); return `<ellipse cx="${x.toFixed(1)}" cy="${y.toFixed(1)}" rx="6" ry="2.6" transform="rotate(${((a * 180) / Math.PI + 90 * side + 30 * side).toFixed(0)} ${x.toFixed(1)} ${y.toFixed(1)})" fill="${P.brass[1]}" stroke="${P.brass[2]}" stroke-width=".6"/>`; }; let lv = ''; for (let k = 0; k < 6; k++) { lv += leaf(Math.PI * (0.62 + k * 0.1), 1) + leaf(Math.PI * (0.38 - k * 0.1), -1); } return s(`<circle cx="50" cy="50" r="50" fill="none" stroke="${P.brass[2]}" stroke-width="6"/><circle cx="50" cy="50" r="50" fill="none" stroke="url(#ad-brass)" stroke-width="5"/>${lv}<circle cx="50" cy="104" r="4" fill="${P.brass[1]}" stroke="${P.brass[2]}" stroke-width=".8"/>`); }
    return s(`<circle cx="50" cy="50" r="50" fill="none" stroke="var(--line-2)" stroke-width="2.5"/>`);
  }
  const pinArt = (id, size) => { const it = byId(id); if (!it) return ''; return ILL(it.ill, { size, anim: false }, `<span class="pr-pinfb" style="--s:${size}px">${ic(it.icon)}</span>`); };
  /** the student's character in the chosen room, frame and badge */
  function portrait(l, size, mood = 'welcome', o = {}) {
    const ch = ui.cmp(mood, { size: Math.round(size * 0.94), crop: 'bust', force: true });
    return `<span class="pr-port" style="--sz:${size}px"><span class="disc">${room(l.room)}<span class="who">${ch}</span></span>${frame(l.frame)}${l.badge && !o.noPin ? `<span class="pin">${pinArt(l.badge, Math.round(size * 0.36))}</span>` : ''}</span>`;
  }
  function preview(it) {
    const l = look();
    if (it.cat === 'frame') return portrait({ room: l.room, frame: it.id }, 70, 'idle', { noPin: true });
    if (it.cat === 'room') return `${room(it.id)}<span class="who">${ui.cmp('idle', { size: 76, crop: 'bust', force: true })}</span>`;
    if (it.cat === 'badge') return `<span class="bdisc">${pinArt(it.id, 60)}</span>`;
    if (it.cat === 'theme') return `<div class="pr-path-pv" style="background:${it.sw[0]}"><svg viewBox="0 0 140 92" aria-hidden="true"><path d="M30 80 C 30 55, 110 60, 110 40 S 50 20, 60 6" fill="none" stroke="${it.sw[1]}" stroke-width="3" stroke-dasharray="1 7" stroke-linecap="round" opacity=".6"/>${[[30, 78], [108, 42], [60, 10]].map(([x, y], i) => `<path d="${ui.OCT}" transform="translate(${x - 11} ${y - 11}) scale(.22)" fill="${i === 1 ? it.sw[1] : 'none'}" stroke="${it.sw[1]}" stroke-width="7"/>`).join('')}</svg></div>`;
    return ILL('shield', { size: 72 }, `<span class="itile lg">${ic('shield', 's28')}</span>`);
  }
  EM.reg({
    id: 'shop', sec: 'progress', ar: 'المتجر', en: 'Shop', tab: 'me', spec: 'SCR-PRG-08',
    render(p) {
      const cat = CATS().some(([k]) => k === p.cat) ? p.cat : 'frame'; const g = EM.st.gems[EM.st.stage]; const l = look();
      const C = EMA.CHARS[EM.st.avatar[EM.st.stage]] || {};
      const items = SHOP().filter((it) => it.cat === cat);
      const body = `<div class="pr-shop-hd">${portrait(l, 92)}<div class="tx"><span class="overline">${t('شخصيتك', 'Your character')}</span><b class="t-h2" style="display:block">${EM.st.lang === 'ar' ? C.ar : C.en}</b><p class="t-micro c2 mt1">${t('كل ما هنا للتزيين فقط.', 'Everything here is cosmetic.')}</p><div class="eq">${ui.tag(itName(byId(l.frame)), 'line')}${ui.tag(itName(byId(l.room)), 'line')}</div></div></div>
        <div class="chips mt4" role="tablist">${CATS().map(([k, lb]) => `<button class="chip" data-act="cat" data-v="${k}" aria-pressed="${k === cat}">${T(lb)}</button>`).join('')}</div>
        <div class="pr-grid mt3 stagger">${items.map((it) => { const o = owned(it), e = equipped(it); const shield = it.cat === 'util'; return `<button class="shop-item${o && !shield ? ' owned' : ''}${e ? ' equipped' : ''}" data-act="item" data-v="${it.id}"><div class="pv">${preview(it)}${shield ? '' : e ? `<span class="lockb">${ic('check')}</span>` : o ? '' : `<span class="lockb">${ic('lock')}</span>`}</div><span class="nm">${itName(it)}</span><span class="row2">${shield ? `<span class="price">${ic('gem', 's16')}${it.price}</span><span class="state">${n(EM.me().shields || 0)}/3</span>` : e ? `<span class="state">${ic('check', 's16')} ${t('مستخدم', 'In use')}</span>` : o ? `<span class="state">${t('مملوك', 'Owned')}</span>` : `<span class="price">${ic('gem', 's16')}${it.price}</span>`}</span></button>`; }).join('')}</div>
        <p class="pad t-micro c3 mt4">${t('لا يمكن شراء الجواهر بالمال. تُكسب بالتعلم فقط.', 'Gems cannot be bought with money. They are earned by learning only.')}</p>`;
      return ui.page({ title: t('المتجر', 'Shop'), acts: [ui.counter('gem', g, { go: 'gems', label: t('الجواهر', 'Gems') })], body });
    },
    acts: {
      cat(el) { const cur = EM.cur(); cur.p = Object.assign({}, cur.p, { cat: el.dataset.v }); EM.refresh(); },
      item(el) {
        const it = byId(el.dataset.v); if (!it) return; const st = EM.st.stage; const l = look();
        const equip = () => {
          if (it.cat === 'frame') l.frame = it.id; else if (it.cat === 'room') l.room = it.id; else if (it.cat === 'theme') EM.st.pathTheme[st] = it.id;
          else if (it.cat === 'badge') l.badge = l.badge === it.id ? null : it.id;
          EM.refresh();
        };
        if (it.cat === 'util') {
          const me = EM.me();
          if ((me.shields || 0) >= 3) return EM.toast(t('لديك 3 دروع، وهو الحد.', 'You have 3 shields, the maximum.'), { icon: 'info' });
          if (EM.st.gems[st] < it.price) return lack(it);
          return EM.dialog({ icon: 'shield', title: t('اشترِ درع السلسلة؟', 'Buy a streak shield?'), body: t(`${it.price} جوهرة. يحمي يومًا تفوته تلقائيًا.`, `${it.price} gems. It protects one missed day automatically.`), actions: [{ label: t('ليس الآن', 'Not now') }, { label: t('اشترِ', 'Buy'), kind: 'pri', act: () => { EM.st.gems[st] -= it.price; me.shields = (me.shields || 0) + 1; EM.refresh(); EM.toast(t('أُضيف درع', 'Shield added'), { icon: 'check' }); } }] });
        }
        if (owned(it)) { if (it.cat === 'badge' && equipped(it)) { equip(); EM.toast(t('نُزع', 'Removed'), { icon: 'check' }); } else { equip(); EM.toast(t('يُستخدم الآن', 'Now in use'), { icon: 'check' }); } return; }
        if (EM.st.gems[st] < it.price) return lack(it);
        EM.dialog({ icon: 'gem', tone: 'gem', title: t(`اشترِ «${itName(it)}»؟`, `Buy "${itName(it)}"?`), html: `<div class="shop-item" style="padding:0;border:0;box-shadow:none;background:none;margin:8px 0 4px"><div class="pv" style="height:112px">${preview(it)}</div></div><p>${t(`${it.price} جوهرة · يبقى ${EM.st.gems[st] - it.price}`, `${it.price} gems · ${EM.st.gems[st] - it.price} left`)}</p>`, actions: [{ label: t('ليس الآن', 'Not now') }, { label: t('اشترِ واستخدم', 'Buy & use'), kind: 'pri', act: () => { EM.st.gems[st] -= it.price; EM.st.owned[st].push(it.id); equip(); EM.toast(t('أصبح لك', 'It is yours'), { icon: 'check' }); } }] });
        function lack(x) { EM.dialog({ icon: 'gem', tone: 'gem', title: t('الجواهر لا تكفي بعد', 'Not enough gems yet'), body: t(`تحتاج ${x.price - EM.st.gems[st]} جوهرة أخرى. محطتان أو مراجعتان تكفيان.`, `You need ${x.price - EM.st.gems[st]} more. Two stations or reviews will do.`), actions: [{ label: t('حسنًا', 'OK'), kind: 'pri' }] }); }
      },
    },
  });

  /* ═══════════ reward / mastery / milestone ═══════════ */
  const rwKind = (p, c) => p.kind || (c.state !== 'default' ? c.state : 'reward');
  EM.reg({
    id: 'reward', sec: 'progress', ar: 'مكافأة', en: 'Reward', modal: true, spec: 'SCR-PRG-09',
    states: ['default', 'mastery', 'milestone'],
    render(p, c) {
      const kind = rwKind(p, c); const bac = EM.isBac();
      const K = {
        reward: { fill: 'var(--pri)', on: 'var(--on-pri)', rw: 'var(--gold)', icon: 'trophy', art: 'trophy', mood: 'celebrate', over: t('وحدة مكتملة', 'Unit complete'), h: bac ? t('أنهيت «النهايات والاستمرار»', 'You finished "Limits & continuity"') : t('أنهيت «الأعداد والكسور»', 'You finished "Numbers & fractions"'), sub: t('كل محطاتها مكتملة. اختبار الوحدة يحوّلها إلى متقنة.', 'All its stations are done. The unit test turns it to mastered.'), gems: 20, xp: 40 },
        mastery: { fill: 'var(--gold)', on: 'var(--ink)', rw: 'var(--gold)', icon: null, art: 'star', mood: 'achieve', over: t('مهارة متقنة', 'Skill mastered'), h: bac ? t('أتقنت: معادلة المماس', 'Mastered: tangent line') : t('أتقنت: القاسم المشترك الأكبر', 'Mastered: greatest common divisor'), sub: t('ستعود إليك في مراجعة بعد 3 أسابيع لتبقى ثابتة.', 'It will come back in a review in 3 weeks so it stays.'), gems: 20, xp: 30 },
        milestone: { fill: 'var(--acc)', on: 'var(--on-acc)', rw: 'var(--acc)', icon: 'flag', art: 'gift', mood: 'success', over: t('علامة طريق', 'Milestone'), h: bac ? t('منتصف الجزء الأول', 'Halfway through Part 1') : t('منتصف الوحدة الأولى', 'Halfway through unit 1'), sub: t('فتحت خلفية جديدة لغرفتك: فجر الزعفران.', 'You unlocked a new room background: Saffron dawn.'), gems: 15, xp: 25 },
      }[kind] || {};
      const glyph = K.icon ? `<span style="position:relative;color:${K.on}">${ic(K.icon, 's32')}</span>` : `<svg width="52" height="52" viewBox="0 0 28 28" style="position:relative" aria-hidden="true"><g fill="${K.on}"><rect x="7" y="7" width="14" height="14" rx="2"/><rect x="7" y="7" width="14" height="14" rx="2" transform="rotate(45 14 14)"/></g></svg>`;
      const medal = `<div class="medal" style="width:148px;height:148px"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" fill="${K.fill}"/><path d="${ui.OCT}" fill="none" stroke="${K.on}" stroke-width="1.4" opacity=".35" transform="translate(50 50) scale(.84) translate(-50 -50)"/></svg>${glyph}</div>`;
      // G9: the character celebrates beside the piece; BAC: quieter, a small bust
      const who = bac ? ui.cmp(K.mood, { size: 64, crop: 'bust' }) : ui.cmp(K.mood, { size: 92, crop: 'half' });
      const stage = `<div class="pr-rw-stage" style="--rw:${K.rw}"><span class="rays"></span><span class="glow"></span><span class="aw">${ILL(K.art, { size: 156 }, medal)}</span>${who ? `<span class="who">${who}</span>` : ''}${bac ? '' : sparks([[12, 14, 12, 0], [84, 10, 10, 0.5], [92, 58, 12, 1], [70, 86, 8, 0.2]])}</div>`;
      const extra = kind === 'mastery'
        ? `<div class="card row"><div class="row gap2">${ui.mg(3, 34)}${ic('arrow', 's18 c3')}${ui.mg(4, 34)}</div><div class="grow"><b class="t-label">${T(EM.MASTERY[3])} ← ${T(EM.MASTERY[4])}</b><p class="t-micro c2">${t('اجتزت اختبار الوحدة بـ 85%', 'You passed the unit test with 85%')}</p></div></div>`
        : kind === 'milestone'
          ? `<div class="card row">${portrait({ room: 'rm-dawn', frame: look().frame }, 56, 'correct', { noPin: true })}<div class="grow"><b class="t-label">${t('خلفية فجر الزعفران', 'Saffron dawn room')}</b><p class="t-micro c2">${t('جرّبها الآن من المتجر، مجانًا.', 'Try it now in the shop, free.')}</p></div>${ui.btn(t('جرّبها', 'Try'), { kind: 'ton', size: 'sm', go: 'shop', p: { cat: 'room' } })}</div>`
          : `<div class="card row"><span class="itile">${ic('clipcheck')}</span><div class="grow"><b class="t-label">${t('اختبار الوحدة جاهز', 'Unit test ready')}</b><p class="t-micro c2">${t('12 سؤالًا · 80% لتتقن الوحدة', '12 questions · 80% to master the unit')}</p></div>${ui.btn(t('لاحقًا', 'Later'), { kind: 'txt', size: 'sm', act: 'done' })}</div>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="celebrate" style="isolation:isolate">${stage}<span class="overline">${K.over}</span><h1 class="t-h1" style="max-width:24ch">${K.h}</h1><p class="c2 t-body-s" style="max-width:30ch">${K.sub}</p>
        ${ui.stat3([{ v: EM.sgn(K.gems), l: t('جوهرة', 'gems'), icon: 'gem', cls: 'cgem' }, { v: EM.sgn(K.xp), l: 'XP', icon: 'star', cls: 'cgold' }, { v: kind === 'mastery' ? t('متقنة', 'Mastered') : bac ? EM.sgn(3, '%') : '5/8', l: kind === 'mastery' ? t('المستوى', 'level') : bac ? t('جاهزية', 'readiness') : t('محطات', 'stations'), icon: kind === 'mastery' ? 'crown' : bac ? 'trendup' : 'target', cls: 'cp' }])}</div>
        <div class="pad">${extra}</div></div>
        <div class="scr-foot">${kind === 'reward' ? `<div class="col gap2">${ui.btn(t('ابدأ اختبار الوحدة', 'Start the unit test'), { block: true, size: 'lg', go: 'unit-test' })}${ui.btn(t('تابع المسار', 'Continue the path'), { kind: 'txt', block: true, act: 'done' })}</div>` : ui.btn(t('تابع', 'Continue'), { block: true, size: 'lg', act: 'done' })}</div>`;
    },
    mount(root, p, c) {
      // the milestone unlocks the room for free
      if (rwKind(p, c) === 'milestone' && !EM.st.owned[EM.st.stage].includes('rm-dawn')) EM.st.owned[EM.st.stage].push('rm-dawn');
      setTimeout(() => ui.confetti(EM.isBac() ? 18 : 30), 260);
    },
    acts: { done: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ energy ═══════════ */
  EM.st.energy = EM.st.energy ?? 4;
  EM.reg({
    id: 'energy', sec: 'progress', ar: 'الطاقة', en: 'Energy', overlay: true, base: 'games', spec: 'SCR-PRG-10',
    render() {
      const e = EM.st.energy;
      return `<div class="col center" style="text-align:center"><span class="pr-orb">${ic('bolt', 's32')}</span><span class="overline">${t('طاقة الألعاب', 'Game energy')}</span><h2 class="t-h1">${n(e)} ${t('من 5', 'of 5')}</h2></div>
        <div class="pr-energy mt4">${[0, 1, 2, 3, 4].map((k) => `<i class="${k < e ? 'on' : k === e ? 'fill' : ''}">${ic('bolt', 's20')}</i>`).join('')}</div>
        <p class="t-label-s c2 mt3 row center gap2" style="justify-content:center">${ic('hourglass', 's16')}${e < 5 ? t('الطاقة التالية بعد 18 دقيقة', 'Next energy in 18 minutes') : t('الطاقة ممتلئة', 'Energy is full')}</p>
        <div class="list bare mt4">${ui.li({ icon: 'book', tile: 'ok', sm: true, title: t('التعلّم والمراجعة لا تحتاج طاقة', 'Learning and review never need energy'), sub: t('المحطات والاختبارات والأدوات مفتوحة دائمًا', 'Stations, tests and tools are always open'), chev: false })}${ui.li({ icon: 'clock', tile: 'acc', sm: true, title: t('طاقة كل 30 دقيقة', 'One energy every 30 minutes'), chev: false })}${ui.li({ icon: 'refresh', tile: 'acc', sm: true, title: t('مراجعة في وقتها تملأ طاقة', 'An on-time review refills one'), chev: false })}</div>
        <div class="mt4">${ui.btn(t('حسنًا', 'OK'), { block: true, close: true, kind: 'ton' })}</div>`;
    },
  });

  /* ═══════════ guardian report ═══════════ */
  EM.reg({
    id: 'report', sec: 'progress', ar: 'تقرير ولي الأمر', en: 'Guardian report', tab: 'me', spec: 'SCR-PRG-11',
    render() {
      const me = EM.me(), bac = EM.isBac(), mins = D().week.minutes[EM.st.stage], wk = mins.reduce((a, b) => a + b, 0), mx = Math.max(...mins) || 1;
      const good = bac ? [t('أنهى امتحانًا تجريبيًا ثانيًا وتحسّن 13 علامة (141 من 200).', 'Finished a second mock exam, up 13 marks (141/200).'), t('درس 4 أيام من 5 مخطط لها.', 'Studied 4 of 5 planned days.')] : [t('أتقن مهارة «القاسم المشترك الأكبر».', 'Mastered "greatest common divisor".'), t('درس 5 أيام متتالية، 15 دقيقة في المتوسط.', 'Studied 5 days in a row, 15 minutes on average.')];
      const help = bac ? [t('إشارة المشتق: خطآن وهو متأكد. مراجعة قصيرة معه تكفي.', 'Sign of the derivative: two mistakes while sure. A short review together helps.')] : [t('جمع الكسور: يجمع البسطين والمقامين. اسألوه: لماذا نوحّد المقامات؟', 'Adding fractions: adds tops and bottoms. Ask: why do we use a common denominator?')];
      const av = ui.cmp('welcome', { size: 44, crop: 'bust', force: true });
      const card = `<div class="pr-rep"><div class="hd">${av ? `<span class="av">${av}</span>` : ui.mark(36, { fill: '#fff', dot: 'var(--pri)' })}<div class="grow"><b class="t-label">${t('تقرير الأسبوع', 'Weekly report')} · ${T(me.name)}</b><small>${t('5 – 11 كانون الأول 2026', '5 – 11 Dec 2026')} · ${bac ? t('البكالوريا العلمي', 'Baccalaureate') : t('الصف التاسع', 'Grade 9')}</small></div>${ui.mark(30, { fill: 'rgb(255 255 255 / .9)', dot: 'transparent' })}</div>
        <div class="bd"><div class="k3"><div><b>${wk}</b><small>${t('دقيقة', 'minutes')}</small></div><div><b>${bac ? 9 : 6}</b><small>${t('محطات', 'stations')}</small></div><div><b>${bac ? `${me.readiness}%` : 1}</b><small>${bac ? t('جاهزية تقديرية', 'est. readiness') : t('مهارة متقنة', 'skill mastered')}</small></div></div>
          <div><h3 class="ex">${ic('chart')}${t('دقائق كل يوم', 'Minutes each day')}</h3><div class="pr-mini" role="img" aria-label="${EM.esc(mins.join(', '))}">${mins.map((v, k) => `<i class="${v ? '' : 'z'}" style="--h:${(v / mx).toFixed(2)};--k:${k}"></i>`).join('')}</div><div class="pr-mini-l">${D().week.days.map((d) => `<span>${T(d)}</span>`).join('')}</div></div>
          <div><h3>${ic('check')}${t('ما يسير جيدًا', 'Going well')}</h3><ul>${good.map((x) => `<li>${x}</li>`).join('')}</ul></div>
          <div><h3 class="hl">${ic('bulb')}${t('ما يمكن دعمه', 'Where to help')}</h3><ul>${help.map((x) => `<li>${x}</li>`).join('')}</ul></div>
          ${bac ? `<div><h3 class="ex">${ic('calendar')}${t('الامتحان', 'Exam')}</h3><p class="t-body-s">${t(`بعد ${me.examDays} يومًا. الخطة في المرحلة الأولى: إكمال المنهج.`, `In ${me.examDays} days. The plan is in phase one: covering the syllabus.`)}</p></div>` : ''}</div>
        <div class="ft">${ic('shield', 's16')}${t('أُنشئ على الجهاز. لا حسابات ولا رفع بيانات.', 'Made on the device. No accounts, nothing uploaded.')}</div></div>`;
      return ui.page({ title: t('تقرير ولي الأمر', 'Guardian report'), body: `<div class="pad"><p class="t-body-s c2" style="margin-bottom:var(--s4)">${t('ملخص هادئ للأسبوع يمكنك إرساله لأهلك كصورة. لا يتضمن أخطاءك بالتفصيل.', 'A calm summary of the week to send to your family as an image. It does not list your mistakes in detail.')}</p></div>${card}`, foot: ui.btn(t('شارك التقرير', 'Share the report'), { block: true, size: 'lg', icon: 'upload', act: 'share' }) });
    },
    acts: {
      share() {
        EM.sheet(`<h2>${t('مشاركة التقرير', 'Share the report')}</h2><p class="t-body-s c2 mt1">${t('صورة PNG تُنشأ على جهازك وتُرسل عبر التطبيق الذي تختاره.', 'A PNG made on your device and sent through the app you choose.')}</p>
          <div class="pr-share">${[['download', A('حفظ في الصور', 'Save to photos')], ['link', A('تطبيق مراسلة', 'Messaging app')], ['file', A('ملف PDF', 'PDF file')], ['copy', A('نسخ النص', 'Copy text')]].map((x) => `<button data-act="shared"><span class="itile">${ic(x[0])}</span>${T(x[1])}</button>`).join('')}</div>
          <div class="mt4">${ui.btn(t('إلغاء', 'Cancel'), { kind: 'txt', block: true, close: true })}</div>`, { def: { acts: { shared: () => { EM.closeTop(); EM.toast(t('التقرير جاهز للمشاركة', 'Report ready to share'), { icon: 'check' }); } } } });
      },
    },
  });
})();
