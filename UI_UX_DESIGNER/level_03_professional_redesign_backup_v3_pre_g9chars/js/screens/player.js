/* EN.MATH L3 · lesson player (SCR-PLY-01..10) and the exercise-type gallery (PLY-04 × 18 types).
   Station loop (EDU §4): try first → concept → faded example → practice → fix round → summary.
   Rules: hints unlock after the first attempt; 1st wrong explains what the answer means; 2nd wrong reveals and queues a twin;
   a right value in the wrong form is shown in the hint colour; invalid input never costs an attempt.
   Presence: G9 'full' (the character reacts on every feedback sheet and on hints); BAC 'quiet' (the character appears only
   when the answer is finally revealed, and on the summary). */
(function () {
  const { t, T, ui, ic, M, MB, n, pct } = EM;
  const A = (ar, en) => ({ ar, en });
  /** illustration with an icon fallback while art-ill.js is missing */
  const ill = (name, size, o = {}) => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, Object.assign({ size }, o)) : o.fb ? ic(o.fb, o.fbCls || '') : '');
  const pathArt = () => (EM.isBac() ? `u-bac-${EM.data.path.bac.unit.n}` : `u-g9-alg-${EM.data.path.g9.unit.n}`);
  const reduced = () => EM.st.motion === 'reduced' || EM.st.static || (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches);
  /** display maths with \hl{…} marks; the spoken label is taken from the unmarked formula */
  const label = (s) => (M(s.replace(/\\hl/g, '')).match(/aria-label="([^"]*)"/) || [])[1] || '';
  const HB = (s) => MB(s).replace(/aria-label="[^"]*"/, () => `aria-label="${label(s)}"`);
  /** a long formula on a small phone shrinks a little (never below 78%) instead of hiding behind a scroll */
  const fitMath = (scope, sel = '.mb') => scope.querySelectorAll(sel).forEach((mb) => { const m = mb.firstElementChild; if (!m) return; const f0 = parseFloat(getComputedStyle(m).fontSize); let f = f0; for (let i = 0; i < 4 && mb.scrollWidth > mb.clientWidth + 1 && f > f0 * 0.78; i++) { f = Math.max(f0 * 0.78, f * (mb.clientWidth - 2) / mb.scrollWidth); m.style.fontSize = f.toFixed(1) + 'px'; } });

  EM.css(`
  /* the stage fills the body: questions keep the prompt on top and anchor the answer area near the thumb */
  .pl-body { display:flex; flex-direction:column; padding-bottom: var(--s5); transition: padding-bottom var(--d-lg) var(--e-dec); }
  .pl-body > [data-stage] { flex: 1 0 auto; display:flex; flex-direction:column; }
  .pl-body > [data-stage] > .q-area { flex: 1 0 auto; }
  .pl-q { display:flex; flex-direction:column; }
  .pl-cmp { position:absolute; inset-inline-end: var(--gutter); top: calc(var(--inset-top) + 60px); width:64px; z-index:2; pointer-events:none; animation: pl-peek 2.4s var(--e-std) both; }
  .pl-cmp .ch { width:64px; height:64px; filter: drop-shadow(0 6px 10px rgb(0 0 0 / .18)); }
  @keyframes pl-peek { 0% { opacity:0; transform: translateY(10px) scale(.8) } 14% { opacity:1; transform:none } 82% { opacity:1; transform:none } 100% { opacity:0; transform: translateY(-6px) scale(.96) } }
  .pl-foot { display:flex; gap:var(--s2); align-items:center; }
  .scr .btn-hint { width:56px; height:56px; border-radius:50%; display:grid; place-items:center; background:var(--hint-cont); color:var(--on-hint-cont); flex:none; position:relative; box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--hint) 26%, transparent), 0 8px 16px -10px color-mix(in srgb, var(--hint) 70%, transparent); transition: transform var(--d-md) var(--e-spring2), background-color var(--d-sm); }
  .scr .btn-hint:active:not([disabled]) { transform: translateY(1px) scale(.94); transition-duration: 80ms; }
  .scr .btn-hint[disabled] { background:var(--surface-2); color:var(--ink-3); box-shadow:none; }
  .scr .btn-hint .badge { position:absolute; top:-2px; inset-inline-end:-2px; background:var(--hint); box-shadow: 0 0 0 2px var(--bg); }
  .pl-kp[hidden] { display:none; }
  .pl-kp { position:relative; z-index:4; background: var(--surface-2); border-radius: 26px 26px 0 0; box-shadow: 0 -14px 30px -20px rgb(16 20 30 / .4), inset 0 1px 0 var(--line); overflow:hidden; animation: pl-kp-in var(--d-lg) var(--e-dec) both; }
  @keyframes pl-kp-in { from { transform: translateY(24px); opacity:.4 } to { transform:none; opacity:1 } }
  .kp-bar { display:flex; align-items:center; gap: var(--s3); padding: 10px var(--gutter) 4px; background: transparent; }
  .kp-bar .btn-hint { width:44px !important; height:44px !important; }
  .kp-bar .btn-hint[disabled] { background: var(--surface-3); }
  .pl-kp .kp { border-top:0; background: transparent; }
  .pl-kp .key { border-radius: 13px; box-shadow: inset 0 -2px 0 rgb(0 0 0 / .07), 0 1px 1.5px rgb(16 20 30 / .1); }
  [data-theme=dark] .pl-kp .key { box-shadow: inset 0 1px 0 rgb(255 255 255 / .05), inset 0 -2px 0 rgb(0 0 0 / .3); }
  .pl-kp .key:active { box-shadow: inset 0 1px 2px rgb(0 0 0 / .12); }
  .pl-kp .key.ent { background-image: linear-gradient(180deg, rgb(255 255 255 / .16), transparent 60%); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .18), 0 6px 12px -8px color-mix(in srgb, var(--pri) 70%, transparent); }
  .pl-kp .kp-tabs button[aria-pressed="true"] { box-shadow: var(--hl), var(--e1); }

  /* top bar: polished segmented progress, combo flame */
  .scr.player .player-top { gap: var(--s3); padding-inline-end: var(--s4); }
  .scr.player .player-top .seg { gap:5px; }
  .scr.player .player-top .seg i { height:10px; border-radius:6px; background: var(--surface-3); box-shadow: inset 0 1px 2px rgb(0 0 0 / .09); position:relative; overflow:hidden; opacity:1; }
  .scr.player .player-top .seg i.done { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 70%, #fff), var(--pri)); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .scr.player .player-top .seg i.fix { background: linear-gradient(180deg, color-mix(in srgb, var(--acc) 70%, #fff), var(--acc)); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .scr.player .player-top .seg i.now { background: color-mix(in srgb, var(--pri) 34%, var(--surface-3)); }
  .scr.player .player-top .seg i.now::after { content:''; position:absolute; inset:0; background: linear-gradient(90deg, transparent, rgb(255 255 255 / .6), transparent); transform: translateX(-100%); animation: pl-shim 2.6s var(--e-soft) infinite; }
  @keyframes pl-shim { 55%, 100% { transform: translateX(100%) } }
  .scr.player .combo:not(:empty) { background: var(--acc-cont); color: var(--on-acc-cont); border-radius: var(--r-full); height:30px; padding-inline: 2px 10px; gap:2px; animation: pop var(--d-md) var(--e-spring2) both; }
  .scr.player .combo .art { width:24px; height:24px; margin-block:-4px; }

  /* step heads, question card */
  .kind-pill { display:inline-flex; gap:6px; align-items:center; font-size: var(--t-micro); font-weight:600; color: var(--ink-2); background: var(--surface-2); border-radius: var(--r-full); padding: 4px 10px; padding-inline-start: 7px; line-height:1.3; }
  .kind-pill .ico { color: var(--pri); }
  .kind-pill.twin { background: var(--acc-cont); color: var(--on-acc-cont); } .kind-pill.twin .ico { color: var(--acc); }
  .kind-pill.try { background: var(--gold-cont); color: var(--ink); } .kind-pill.try .ico { color: var(--gold); }
  .pl-sh { display:flex; align-items:center; gap: var(--s3); }
  .pl-sh-art { width:56px; height:56px; display:grid; place-items:center; flex:none; border-radius:18px; background: radial-gradient(circle at 40% 30%, var(--surface), var(--pri-soft)); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--pri) 12%, transparent), var(--e1); }
  .pl-sh h2 { margin-top: 6px; }
  .pl-in { animation: fade-up var(--d-lg) var(--e-dec) both; }
  .pl-q .pl-qcard { animation: fade-up var(--d-lg) var(--e-dec) both; }
  .pl-q .pl-ans { animation: fade-up var(--d-lg) var(--e-dec) 70ms both; }
  .pl-qcard { position:relative; background: var(--surface); border:1px solid var(--line); border-radius: 22px; padding: var(--s4) var(--s4) var(--s3); box-shadow: var(--hl), 0 1px 2px rgb(16 20 30 / .05), 0 14px 30px -20px rgb(16 20 30 / .3); overflow:hidden; }
  .pl-qcard::before { content:''; position:absolute; inset: 0 auto 0 0; width:4px; background: linear-gradient(180deg, var(--pri), color-mix(in srgb, var(--pri) 20%, transparent)); opacity:.75; }
  [dir=rtl] .pl-qcard::before { inset: 0 0 0 auto; }
  .pl-qcard.twin::before { background: linear-gradient(180deg, var(--acc), color-mix(in srgb, var(--acc) 20%, transparent)); }
  .pl-qcard .q-text { margin-top: var(--s2); }
  .pl-qcard .q-math { margin: var(--s3) calc(-1 * var(--s4)) 0; padding: var(--s4) var(--s3) var(--s2); border:0; border-top: 1px dashed var(--line-2); border-radius:0; background: transparent; box-shadow:none; }
  .pl-ans { margin-top: auto; padding-top: var(--s5); }
  /* with the keypad up, the question compacts so the field sits right above the keys without scrolling */
  .pl-q.kp { padding-top: var(--s3); }
  .pl-body:has(.pl-q.kp) { padding-bottom: var(--s3); }
  .pl-q.kp .pl-qcard .q-math { padding-block: var(--s3) var(--s1); }
  .pl-q.kp .pl-ans { padding-top: var(--s3); }
  .pl-q.kp .mfield { min-height: 60px; }
  @media (max-height: 700px) {
    .pl-q.kp .pl-qcard { padding-top: var(--s3); }
    .pl-q.kp .pl-qcard .kind-pill { display:none; }
    .pl-q.kp .pl-qcard .q-text { margin-top: 0; }
    .pl-q.kp .pl-qcard .q-math .mb > .m { font-size: 1.4rem; }
    .pl-q.kp .mfield { min-height: 54px; }
    .pl-kp .key { min-height: 42px; }
    .pl-kp .kp-tabs button { min-height: 32px; }
    .pl-kp .kp-bar { padding-top: 6px; }
    .pl-kp .kp-bar .btn-hint { width: 40px !important; height: 40px !important; }
  }
  html[data-stage=bac] .pl-qcard { border-radius: 18px; padding: var(--s3) var(--s4) var(--s2); }
  html[data-stage=bac] .pl-qcard .q-text { font-size: 1.06rem; }
  html[data-stage=bac] .pl-qcard .q-math { margin-top: var(--s2); }
  html[data-stage=bac] .pl-sh-art { width:48px; height:48px; border-radius:15px; }
  .scr.player .q-math { border-radius: 20px; background: radial-gradient(120% 140% at 50% 0%, var(--surface), color-mix(in srgb, var(--surface-2) 55%, var(--surface))); box-shadow: var(--hl), var(--e1); }

  /* try first */
  .pl-ask { display:flex; align-items:flex-start; gap: var(--s2); margin-top: var(--s3); }
  .pl-ask .who { width:64px; height:64px; flex:none; border-radius:50%; overflow:hidden; background: radial-gradient(circle at 40% 30%, var(--surface), var(--pri-soft)); box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--pri) 25%, transparent), var(--e1); }
  .pl-ask .who .ch { width:64px; height:64px; margin-top:4px; }
  .pl-ask .cmp-bubble { flex:1; min-width:0; box-shadow: var(--hl), var(--e1); }
  .pl-ask .q-text { font-size: 1.05rem; }
  .pl-fact { margin-top: var(--s4); background: linear-gradient(180deg, color-mix(in srgb, var(--gold-cont) 60%, var(--surface)), var(--surface) 70%); border:1px solid color-mix(in srgb, var(--gold) 22%, var(--line)); border-radius: 20px; padding: var(--s4); box-shadow: var(--hl), var(--e1); }
  .pl-fact-h { display:flex; gap: var(--s3); align-items:flex-start; }
  .pl-fact-h .art-slot { width:44px; height:44px; flex:none; display:grid; place-items:center; margin-top:-4px; }
  .pl-fact-h p { font-size: var(--t-body-s); line-height:1.75; }
  .reveal { animation: fade-up var(--d-lg) var(--e-dec) both; }
  .two-bars { display:flex; flex-direction:column; gap:10px; direction:ltr; }
  .two-bars .fb2 { display:flex; height:30px; border-radius:10px; overflow:hidden; border:1.5px solid color-mix(in srgb, var(--ink-3) 70%, transparent); background: var(--surface); box-shadow: 0 2px 0 var(--line); }
  .two-bars .fb2 i { flex:1; border-inline-end:1px solid color-mix(in srgb, var(--ink-3) 55%, transparent); transition: background var(--d-md) var(--e-std); }
  .two-bars .fb2 i:last-child { border:0; } .two-bars .fb2 i.on { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 72%, #fff), var(--pri)); }
  .two-bars .row { gap:var(--s3); } .two-bars .m { width:44px; justify-content:center; }

  /* concept + example: crafted, calm */
  .concept-card { background: var(--surface); border:1px solid var(--line); border-radius: 22px; padding: var(--s5) var(--s4) var(--s4); box-shadow: var(--hl), var(--e1); }
  .concept-card .tok { min-width:64px; }
  .rule { border-inline-start: 3px solid var(--pri); padding: var(--s2) var(--s4); background: var(--pri-soft); border-radius: 0 var(--r-sm) var(--r-sm) 0; font-size: var(--t-body-s); line-height:1.65; }
  [dir=rtl] .rule { border-radius: var(--r-sm) 0 0 var(--r-sm); }
  .pl-rule { display:flex; gap: var(--s3); align-items:flex-start; padding: var(--s3) var(--s4); border-radius: 18px; background: var(--pri-soft); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--pri) 14%, transparent); font-size: var(--t-body-s); line-height:1.7; }
  .pl-rule > .ico { color: var(--pri); margin-top:2px; }
  .pl-formula { position:relative; border-radius: 18px; padding: var(--s2) var(--s3); background-color: var(--surface); background-image: linear-gradient(var(--grid) 1px, transparent 1px), linear-gradient(90deg, var(--grid) 1px, transparent 1px); background-size: 18px 18px; background-position: center; border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .pl-formula .mb { position:relative; }
  /* the key idea as one unit: the rule in words, then the same rule in symbols */
  .pl-key { border-radius: 20px; overflow:hidden; background: var(--pri-soft); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--pri) 16%, transparent); }
  .pl-key .pl-rule { background: transparent; box-shadow:none; border-radius:0; }
  .pl-key .pl-formula { border:0; border-radius:0; box-shadow: inset 0 1px 0 color-mix(in srgb, var(--pri) 16%, transparent); }
  .vals { display:grid; grid-template-columns: repeat(4, 1fr); text-align:center; border:1px solid var(--line); border-radius: var(--r-sm); overflow:hidden; direction:ltr; background: var(--surface); }
  .vals div { padding: 8px 4px; border-inline-end:1px solid var(--line); font: 500 .9rem var(--f-latin); font-variant-numeric: tabular-nums; }
  .vals div:nth-child(4n) { border-inline-end:0; } .vals div:nth-child(-n+4) { border-bottom:1px solid var(--line); }
  .vals .h { background: var(--surface-2); font-family: var(--f-math); font-style: italic; }
  .ex-steps { margin-top: var(--s4); }
  .ex-steps::before { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 60%, transparent), var(--line)); }
  .ex-steps .step { background: var(--surface); border:1px solid var(--line); border-radius: 16px; padding: 10px 14px 6px; margin-bottom: 10px; box-shadow: var(--hl), var(--e1); }
  .ex-steps .step .n { top: 12px; box-shadow: 0 0 0 4px var(--bg); }
  .ex-steps .step.pl-old { animation: none; }
  .ex-steps .step.ask { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri), var(--e1); }
  .ex-steps .step .t-body-s { color: var(--ink-2); font-size: var(--t-label-s); font-weight:600; }
  .ex-steps .mb { justify-content: flex-start; padding: 3px 0; }
  [dir=rtl] .ex-steps .mb > .m { margin-left: auto; }
  .ex-steps .mb > .m { font-size: 1.28rem; }
  /* what changed in this line: the accent marks it, a short reason sits under it */
  .ex-steps .m .hl { background: var(--acc-cont); color: var(--on-acc-cont); box-shadow: 0 0 0 2.5px var(--acc-cont); border-radius: 5px; animation: pl-hl 1s var(--e-dec) .25s both; }
  .ex-steps .step.pl-old .m .hl { background: transparent; box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--acc) 55%, transparent); color: inherit; border-radius: 0; animation: none; }
  @keyframes pl-hl { from { background: transparent; box-shadow: 0 0 0 2.5px transparent } }
  .pl-why { display:flex; align-items:baseline; gap: 7px; margin: 2px 0 6px; font-size: var(--t-label-s); line-height: 1.55; color: var(--ink-2); }
  .pl-why::before { content:''; width:6px; height:6px; border-radius:50%; background: var(--acc); flex:none; transform: translateY(-2px); }
  .ex-steps .step.pl-old .pl-why { color: var(--ink-3); }
  .pl-why .m { font-size: 1.04em; color: inherit; }
  .ex-steps .step.pl-ghost { min-height: 42px; padding: 10px 14px; background: transparent; border: 1.5px dashed var(--line-2); box-shadow:none; color: var(--ink-3); font-size: var(--t-label-s); font-weight:600; animation:none; }
  .ex-steps .step.pl-ghost .n { top: 7px; background: var(--bg); border-color: var(--line-2); color: var(--ink-3); }
  html[data-stage=bac] .ex-steps .step { border-radius: 14px; margin-bottom: 8px; }
  .opts.g3 { display:grid; grid-template-columns: repeat(3, minmax(0, 1fr)); }

  /* hints */
  .pl-hint .pl-hint-h { display:flex; align-items:center; gap: var(--s2); margin-bottom: var(--s2); }
  .pl-hint .pl-hint-h .steps { flex:1; margin:0; }
  .pl-hint .pl-hint-h .art, .pl-hint .pl-hint-h .ico { flex:none; }
  .pl-hint { box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--hint) 20%, transparent); border-radius: 18px; }

  /* feedback sheet: the character peeks from behind it */
  .fb.form { background: var(--hint-cont); color: var(--on-hint-cont); }
  .fb.form .mark { background: var(--hint); color: var(--surface); }
  .fb.form .btn-ton { background: var(--hint); color: var(--surface); }
  .fb .cmp { flex:none; }
  .fb .why-tog { font-weight:600; min-height: 40px; color: inherit; display:inline-flex; align-items:center; gap:4px; padding: 0 12px 0 14px; border-radius: var(--r-full); background: color-mix(in srgb, currentColor 9%, transparent); font-size: var(--t-label-s); }
  .fb .why-tog .ico { opacity:.8; }
  .fb .why[data-whyp]:not([hidden]) { animation: fade-up var(--d-md) var(--e-dec) both; }
  /* the right answer, set apart from the explanation */
  .pl-right { display:flex; gap: var(--s2); align-items:flex-start; margin-top: var(--s3); padding: 10px var(--s3); border-radius: 14px; background: color-mix(in srgb, var(--surface) 62%, transparent); color: var(--ink); font-size: var(--t-body-s); line-height: 1.6; }
  [data-theme=dark] .pl-right { background: color-mix(in srgb, var(--surface) 45%, transparent); }
  .pl-right > .ico { flex:none; margin-top: 3px; color: var(--ok); }
  .pl-right b { font-weight:600; }
  .pl-right .m { color: inherit; }
  .pl-fb .pl-note { margin-top: var(--s2); font-size: var(--t-micro); opacity:.85; }
  .fb.pl-fb { background: transparent; box-shadow: none; isolation: isolate; }
  .pl-fb { --fbg: var(--ok-cont); }
  .pl-fb.bad { --fbg: var(--bad-cont); } .pl-fb.form { --fbg: var(--hint-cont); }
  .pl-fb::before { content:''; position:absolute; inset:0; z-index:-1; border-radius: inherit; background: radial-gradient(90% 60% at 50% 0%, rgb(255 255 255 / .35), transparent 70%), var(--fbg); box-shadow: 0 -18px 40px -16px rgb(16 20 30 / .3), inset 0 1px 0 rgb(255 255 255 / .5); }
  [data-theme=dark] .pl-fb::before { background: radial-gradient(90% 60% at 50% 0%, rgb(255 255 255 / .05), transparent 70%), var(--fbg); box-shadow: 0 -18px 40px -16px rgb(0 0 0 / .6), inset 0 1px 0 rgb(255 255 255 / .06); }
  .pl-fb-cmp { position:absolute; z-index:-2; top:-108px; inset-inline-end: 10px; width:128px; height:128px; pointer-events:none; animation: pl-up var(--d-xl) var(--e-spring2) 60ms both; }
  .pl-fb-cmp .ch { width:100%; height:100%; }
  .pl-fb.quiet .pl-fb-cmp { width:96px; height:96px; top:-80px; }
  @keyframes pl-up { from { transform: translateY(46px) } to { transform: none } }
  .pl-fb .fb-h .mark { position:relative; }
  .pl-fb.ok .mark::after { content:''; position:absolute; inset:-5px; border-radius:50%; border:2.5px solid var(--ok); animation: pl-burst .7s var(--e-dec) .2s both; }
  @keyframes pl-burst { from { transform: scale(.7); opacity:.9 } to { transform: scale(1.75); opacity:0 } }
  .pl-fb.bad .fb-h .mark { animation: pop var(--d-lg) var(--e-spring) 80ms both, shake .42s var(--e-std) .38s 1; }
  .pl-fb .xp { background: color-mix(in srgb, var(--ok) 16%, transparent); border-radius: var(--r-full); padding: 3px 10px 3px 4px; animation: pop var(--d-lg) var(--e-spring2) .3s both; }
  .pl-fb .xp .art { width:22px; height:22px; }
  .pl-fb.has-cmp .fb-h { padding-inline-end: 118px; min-height: 40px; }
  .pl-fb.has-cmp.quiet .fb-h { padding-inline-end: 86px; }
  .pl-fb.has-cmp .fb-h .xp { position:absolute; top: calc(-1 * var(--s3)); inset-inline-start: var(--gutter); transform: translateY(-100%); background: var(--surface); box-shadow: var(--e2); color: var(--ink); }
  .inl { margin-top: var(--s3); }

  /* station summary: celebration */
  .pl-sum { position:relative; display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s1); padding: var(--s2) var(--gutter) var(--s4); }
  .pl-sum-stage { position:relative; width:230px; height:196px; display:flex; align-items:flex-end; justify-content:center; }
  .pl-sum-rays { position:absolute; left:50%; top:50%; width:360px; height:360px; margin:-180px 0 0 -180px; border-radius:50%; background: repeating-conic-gradient(from 0deg, color-mix(in srgb, var(--gold) 26%, transparent) 0deg 8deg, transparent 8deg 22.5deg); -webkit-mask: radial-gradient(closest-side, #000 22%, transparent 72%); mask: radial-gradient(closest-side, #000 22%, transparent 72%); animation: spin 60s linear infinite; pointer-events:none; }
  html[data-stage=bac] .pl-sum-rays { opacity:.45; animation-duration: 120s; }
  .pl-sum-stage .ch, .pl-sum-stage > .ill { position:relative; }
  .pl-sum-stage .ch { width:184px; height:184px; animation: pop var(--d-xl) var(--e-spring2) both; }
  .pl-sum-badge { position:absolute; bottom:6px; inset-inline-end:-10px; animation: pop var(--d-xl) var(--e-spring2) .35s both; }
  .pl-sum-badge .ill { filter: drop-shadow(0 8px 10px rgb(0 0 0 / .2)); }
  .pl-sum h1 { margin-top: var(--s3); }
  .pl-rw { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .pl-rw > div { background: var(--surface); border:1px solid var(--line); border-radius: 20px; padding: var(--s3) var(--s1); display:flex; flex-direction:column; align-items:center; gap:2px; box-shadow: var(--hl), var(--e1); animation: pl-tok var(--d-xl) var(--e-spring2) .2s both; min-width:0; }
  .pl-rw > div:nth-child(2) { animation-delay: .32s; } .pl-rw > div:nth-child(3) { animation-delay: .44s; }
  .pl-rw .art-slot { width:50px; height:50px; display:grid; place-items:center; }
  .pl-rw b { font: 600 var(--t-h2)/1.15 var(--f-display); font-variant-numeric: tabular-nums; }
  .pl-rw small { font-size: var(--t-micro); color: var(--ink-2); font-weight:500; }
  @keyframes pl-tok { from { opacity:0; transform: translateY(16px) scale(.9) } to { opacity:1; transform:none } }
  .pl-gain { display:flex; align-items:center; gap: var(--s3); }
  .pl-gain .art-slot { width:48px; height:48px; display:grid; place-items:center; flex:none; }
  [data-fs-large] .pl-rw { grid-template-columns: 1fr; }
  .mchg { display:flex; align-items:center; gap: var(--s2); }
  .sum-medal { position:relative; width:136px; height:136px; display:grid; place-items:center; animation: pop var(--d-xl) var(--e-spring) both; }
  .sum-medal svg.oct { position:absolute; inset:0; width:100%; height:100%; }

  /* resume / fix round / dialogs */
  .pl-res-art { position:relative; width:84px; height:84px; display:grid; place-items:center; flex:none; }
  .pl-res-art .tile { position:absolute; bottom:-4px; inset-inline-start:-4px; }
  .pl-res-art .tile .ico { width:18px; height:18px; }
  .pl-res-art .tile.st-current::after { display:none; }
  .pl-res-seg { display:flex; gap:5px; direction:ltr; }
  [dir=rtl] .pl-res-seg { direction:rtl; }
  .pl-res-seg i { flex:1; height:10px; border-radius:6px; background: var(--surface-3); box-shadow: inset 0 1px 2px rgb(0 0 0 / .08); }
  .pl-res-seg i.done { background: linear-gradient(180deg, color-mix(in srgb, var(--pri) 70%, #fff), var(--pri)); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .pl-res-seg i.now { background: color-mix(in srgb, var(--pri) 34%, var(--surface-3)); box-shadow: 0 0 0 2px color-mix(in srgb, var(--pri) 40%, transparent); }
  .pl-fix-art { position:relative; width:180px; height:150px; display:flex; align-items:flex-end; justify-content:center; }
  .pl-fix-art .ch { width:140px; height:140px; position:relative; }
  .pl-fix-art .tool { position:absolute; bottom:4px; inset-inline-start:-6px; animation: pop var(--d-xl) var(--e-spring2) .2s both; }
  .pl-dlg-art { display:grid; place-items:center; width:96px; height:96px; margin: -8px 0 -4px -6px; }
  [dir=rtl] .pl-dlg-art { margin: -8px -6px -4px 0; }
  .pl-dlg-art .ch { width:96px; height:96px; }
  @media (max-width:359px) { .pl-formula { padding-inline: var(--s2); } .ex-steps .step { padding-inline: 12px; } .pl-fb-cmp { width:108px; height:108px; top:-90px; } .pl-fb.has-cmp .fb-h { padding-inline-end: 92px; } .pl-sum-stage { width:200px; height:176px; } .pl-sum-rays { width:300px; height:300px; margin:-150px 0 0 -150px; } .pl-sum-stage .ch { width:164px; height:164px; } }
  [data-motion=reduced] .pl-sum-rays, [data-motion=reduced] .scr.player .player-top .seg i.now::after, [data-motion=reduced] .ex-steps .m .hl { animation: none; }
  [data-motion=reduced] .pl-body { transition: none; }
  @media (prefers-reduced-motion: reduce) { .pl-sum-rays, .scr.player .player-top .seg i.now::after, .pl-cmp, .pl-fb-cmp, .pl-kp, .pl-rw > div, .ex-steps .m .hl, .ex-steps .step, .fb .why[data-whyp] { animation: none !important; } .pl-body { transition: none; } }
  `);

  /* ═══════════ lessons (content per stage) ═══════════ */
  const LESSONS = {
    g9: {
      title: A('اختزال الكسر', 'Reducing a fraction'),
      steps: [
        { type: 'try', text: A('قبل أي شرح: أيهما أكبر؟', 'Before any explanation: which is bigger?'), opts: [{ m: '\\frac{6}{8}' }, { m: '\\frac{3}{4}' }, { t: A('متساويان', 'They are equal'), ok: true }],
          fact: A('هما متساويان. 6/8 هو 3/4 نفسه مكتوبًا بأجزاء أصغر. الانتقال من 6/8 إلى 3/4 يسمى <b>اختزال الكسر</b>.', 'They are equal. 6/8 is 3/4 written with smaller parts. Going from 6/8 to 3/4 is called <b>reducing</b>.'), fig: 'bars' },
        { type: 'concept' },
        { type: 'example' },
        { q: 'choice' }, { q: 'input' }, { q: 'match' }, { q: 'fraction' },
      ],
    },
    bac: {
      title: A('إزالة عدم التعيين 0/0', 'Removing 0/0'),
      steps: [
        { type: 'try', text: A('عوّض x = 2 مباشرة. ماذا تحصل؟', 'Substitute x = 2 directly. What do you get?'), math: '\\frac{x^{2}-4}{x-2}', opts: [{ m: '0' }, { m: '4' }, { m: '\\frac{0}{0}', ok: true }],
          fact: A('التعويض يعطي 0/0، وهي ليست عددًا بل <b>حالة عدم تعيين</b>. ومع ذلك، القيم القريبة من 2 تقترب من 4:', 'Substitution gives 0/0, not a number but an <b>indeterminate form</b>. Yet values near 2 approach 4:'), fig: 'vals' },
        { type: 'concept' },
        { type: 'example' },
        { q: 'input' }, { q: 'choice' }, { q: 'finderr' }, { q: 'steps' },
      ],
    },
  };

  /** a step head: art tile + kind pill (+ title) */
  const stepHead = (art, pill, title) => `<div class="pl-sh">${art ? `<span class="pl-sh-art" aria-hidden="true">${art}</span>` : ''}<div class="grow">${pill}${title ? `<h2 class="t-h2">${title}</h2>` : ''}</div></div>`;
  const pill = (icon, txt, cls = '') => `<span class="kind-pill${cls ? ' ' + cls : ''}">${ic(icon, 's16')}${txt}</span>`;
  /** prepend art to the dialog EM.dialog just opened (core stays untouched) */
  const dlgArt = (html) => { if (!html) return; const all = EM.root.querySelectorAll('.dlg'); const d = all[all.length - 1]; const box = d && d.firstElementChild; if (box) box.insertAdjacentHTML('afterbegin', `<div class="pl-dlg-art" aria-hidden="true">${html}</div>`); };

  /* ═══════════ player engine ═══════════ */
  function playerRender(o) {
    return `<div class="player-top">${ui.ibtn('close', { act: 'exit', label: t('خروج', 'Exit') })}<div class="seg" data-seg></div><span class="combo" data-combo></span></div>
      <div class="scr-body pl-body"><div data-stage></div></div>
      <div class="scr-foot" data-foot><div class="pl-foot"><button class="btn-hint" data-hint disabled aria-label="${t('تلميح · يُفتح بعد أول محاولة', 'Hint · unlocks after your first try')}">${ic('bulb')}</button><button class="btn btn-pri lg grow" data-main disabled>${t('تحقّق', 'Check')}</button></div></div>
      <div class="pl-kp" data-kpbox hidden></div>`;
  }
  /** steps: [{type:'try'|'concept'|'example'} | {q: itemKey | item}] */
  function playerMount(root, steps, o = {}) {
    const stage = EM.st.stage;
    const S = { i: 0, res: [], combo: 0, att: 0, hints: 0, locked: false, queue: [], first: 0, xp: 0 };
    const segs = steps.map(() => 'todo');
    const $ = (s) => root.querySelector(s);
    const stageEl = $('[data-stage]'), main = $('[data-main]'), hintB = $('[data-hint]'), foot = $('[data-foot]'), kpbox = $('[data-kpbox]');
    let api = null, cur = null, item = null;
    const paintSeg = () => { $('[data-seg]').innerHTML = steps.map((_, k) => `<i class="${k < S.i ? (segs[k] === 'fix' ? 'fix' : 'done') : k === S.i ? 'now' : ''}"></i>`).join(''); const cb = $('[data-combo]'); cb.innerHTML = !EM.isBac() && S.combo >= 2 ? `${ill('flame', 24, { fb: 'flame', fbCls: 's16' })}${S.combo}` : ''; };
    const setMain = (label, on = true, kind = 'pri') => { main.textContent = label; main.disabled = !on; main.className = `btn btn-${kind} lg grow`; };
    const bodyEl = $('.pl-body');
    const closeFb = () => { root.querySelectorAll('.fb').forEach((f) => f.remove()); bodyEl.style.paddingBottom = ''; };
    /** while the sheet is up, lift the anchored answer area above it (and the character's head) so the marked answer stays visible */
    const liftFor = (fb, extra) => { const over = Math.max(0, fb.offsetHeight - (foot.hidden ? 0 : foot.offsetHeight)) + extra; bodyEl.style.paddingBottom = over + 'px'; setTimeout(() => bodyEl.scrollTo({ top: bodyEl.scrollHeight, behavior: reduced() ? 'auto' : 'smooth' }), reduced() ? 0 : 120); };
    const showKp = (on) => { kpbox.hidden = !on; foot.hidden = on; const bar = kpbox.querySelector('.kp-bar'); if (on && bar) bar.prepend(hintB); else foot.querySelector('.pl-foot').prepend(hintB); };
    const full = () => EM.st.presence[stage] === 'full';

    function next() {
      closeFb(); S.att = 0; S.hints = 0; S.locked = false;
      if (S.i >= steps.length) return finish();
      cur = steps[S.i]; paintSeg();
      hintB.disabled = true; hintB.innerHTML = ic('bulb');
      stageEl.innerHTML = ''; stageEl.scrollIntoView && root.querySelector('.scr-body').scrollTo(0, 0);
      if (cur.type === 'try') return drawTry();
      if (cur.type === 'concept') return drawConcept();
      if (cur.type === 'example') return drawExample();
      drawQ();
    }
    function finish() {
      if (o.onDone) return o.onDone(S);
      EM.go('station-summary', { correct: S.res.filter((r) => r === 'ok').length, total: S.res.length, first: S.first, xp: 10 + S.first * 5, fixed: S.queue.length }, { replace: true, anim: 'up' });
    }

    /* — try first (no marks) — */
    function drawTry() {
      showKp(false); hintB.style.display = 'none';
      const p0 = pill('spark', t('جرّب أولًا · بلا علامات', 'Try first · no marks'), 'try');
      const who = full() ? ui.cmp('think', { size: 64, crop: 'bust' }) : '';
      const ask = who
        ? `<div class="pl-ask"><span class="who" aria-hidden="true">${who}</span><div class="cmp-bubble">${p0}<p class="q-text mt2">${T(cur.text)}</p></div></div>`
        : `${stepHead(ill('puzzle', 44), p0)}<p class="q-text mt3">${T(cur.text)}</p>`;
      stageEl.innerHTML = `<div class="q-area stagger">${ask}${cur.math ? `<div class="q-math">${MB(cur.math)}</div>` : ''}<div class="opts mt4">${cur.opts.map((x, k) => `<button class="opt center" data-tr="${k}">${x.m ? M(x.m) : `<b>${T(x.t)}</b>`}</button>`).join('')}</div><div data-rev></div></div>`;
      setMain(t('اختر إجابة', 'Pick an answer'), false);
      stageEl.querySelectorAll('[data-tr]').forEach((b) => (b.onclick = () => {
        if (S.locked) return; S.locked = true;
        stageEl.querySelectorAll('[data-tr]').forEach((x, k) => { x.disabled = true; if (cur.opts[k].ok) x.classList.add('ok'); else if (x === b) x.setAttribute('aria-pressed', 'true'); });
        const fig = cur.fig === 'bars' ? `<div class="two-bars mt3"><div class="row">${M('\\frac{6}{8}')}<div class="fb2 grow">${Array.from({ length: 8 }, (_, k) => `<i class="${k < 6 ? 'on' : ''}"></i>`).join('')}</div></div><div class="row">${M('\\frac{3}{4}')}<div class="fb2 grow">${Array.from({ length: 4 }, (_, k) => `<i class="${k < 3 ? 'on' : ''}"></i>`).join('')}</div></div></div>`
          : `<div class="vals mt3"><div class="h">x</div><div>1.99</div><div>2.01</div><div>2.1</div><div class="h">f(x)</div><div>3.99</div><div>4.01</div><div>4.1</div></div>`;
        const bulb = ill('lightbulb', 44);
        stageEl.querySelector('[data-rev]').innerHTML = `<div class="pl-fact reveal"><div class="pl-fact-h">${bulb ? `<span class="art-slot" aria-hidden="true">${bulb}</span>` : ''}<p>${T(cur.fact)}</p></div>${fig}</div>`;
        setMain(t('تابع', 'Continue'));
      }));
      main.onclick = () => { hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — interactive concept — */
    function drawConcept() {
      showKp(false); hintB.style.display = 'none';
      let first = true;
      const head = (title) => stepHead(ill('lightbulb', 46), pill('book', t('الفكرة', 'The idea')), title);
      if (stage === 'g9') {
        let num = 12, den = 18;
        const draw = () => {
          stageEl.innerHTML = `<div class="q-area${first ? ' pl-in' : ''}">${head(t('نقسم البسط والمقام على العدد نفسه', 'Divide top and bottom by the same number'))}
            <div class="concept-card mt4"><div class="mb l">${M(`\\frac{${num}}{${den}}`)}</div><div class="two-bars"><div class="fb2" style="height:40px">${Array.from({ length: den }, (_, k) => `<i class="${k < num ? 'on' : ''}"></i>`).join('')}</div></div>
            <div class="toks mt4">${[2, 3, 6].map((d) => `<button class="tok" data-dv="${d}" ${num % d || den % d ? 'disabled style="opacity:.35"' : ''}>${M(`\\div ${d}`)}</button>`).join('')}<button class="tok" data-dv="0" aria-label="${t('من جديد', 'Reset')}">${ic('refresh', 's18')}</button></div>
            <p class="t-micro c3 mt3" style="text-align:center">${num === 2 ? t('لا قاسم مشترك بين 2 و3 غير 1: الكسر مختزل.', '2 and 3 share no factor but 1: the fraction is reduced.') : t('اضغط عملية: تُطبَّق على البسط والمقام معًا.', 'Tap an operation: it applies to top and bottom together.')}</p></div>
            <div class="pl-key mt4"><div class="pl-rule">${ic('spark', 's20')}<div>${t('الشريط لا يتغير، فقط عدد الأجزاء. القسمة على <b>القاسم المشترك الأكبر</b> تعطي الكسر المختزل في خطوة واحدة.', 'The bar never changes, only the number of parts. Dividing by the <b>greatest common divisor</b> reduces in one step.')}</div></div>
            <div class="pl-formula"><div class="mb">${M('\\frac{a}{b}=\\frac{a\\div d}{b\\div d}')}</div></div></div></div>`;
          first = false; fitMath(stageEl);
          stageEl.querySelectorAll('[data-dv]').forEach((b) => (b.onclick = () => { const d = +b.dataset.dv; if (!d) { num = 12; den = 18; } else { num /= d; den /= d; } draw(); }));
        };
        draw();
      } else {
        let x = 3;
        const draw = () => {
          const fx = (x * x - 4) / (x - 2);
          stageEl.innerHTML = `<div class="q-area${first ? ' pl-in' : ''}">${head(t('حلّل، اختصر، ثم عوّض', 'Factor, cancel, then substitute'))}
            <div class="graph-wrap mt4">${EMM.plot({ xmin: -1, xmax: 4, ymin: -1, ymax: 6, w: 320, h: 220, fns: [{ f: (z) => z + 2 }], points: [{ x: 2, y: 4, open: true, label: '(2, 4)' }, { x, y: fx, cls: 'acc', r: 5 }], lines: [{ x1: x, y1: 0, x2: x, y2: fx }], alt: 'graph of (x²−4)/(x−2), a line with a hole at (2, 4)' })}</div>
            <div class="sl mt3"><label>x</label><input class="range" type="range" min="1" max="3" step="0.01" value="${x}" data-x style="--v:${((x - 1) / 2) * 100}%" aria-label="x"><span class="v">${x.toFixed(2)}</span></div>
            <div class="mb s">${M(`f(${x.toFixed(2)})=${x === 2 ? '\\text{?}' : fx.toFixed(2)}`)}</div>
            <div class="pl-key mt3"><div class="pl-rule">${ic('spark', 's20')}<div>${t('المنحنى مستقيم فيه ثقب عند x = 2. التابع غير معرّف هناك، لكن نهايته موجودة وتساوي 4.', 'The curve is a line with a hole at x = 2. The function is undefined there, yet its limit exists: 4.')}</div></div>
            <div class="pl-formula"><div class="mb">${M('\\frac{x^{2}-4}{x-2}=\\frac{(x-2)(x+2)}{x-2}=x+2')}</div></div></div></div>`;
          first = false; fitMath(stageEl);
          const r = stageEl.querySelector('[data-x]'); r.oninput = () => { x = +r.value; if (Math.abs(x - 2) < 0.005) x = 2.001; draw(); stageEl.querySelector('[data-x]').focus(); };
        };
        draw();
      }
      setMain(t('فهمت، تابع', 'Got it, continue'));
      main.onclick = () => { hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — faded worked example: the last step is yours — */
    function drawExample() {
      showKp(false); hintB.style.display = 'none';
      // each step: [what we do, line(s) with the changed part in \hl{}, why in one short line]
      const E = stage === 'g9'
        ? { q: '\\frac{30}{45}', steps: [
            [A('حلّل العددين', 'Factor both numbers'), ['30=2\\times\\hl{3\\times 5}', '45=3\\times\\hl{3\\times 5}'], A('نبحث عن العوامل التي تظهر في العددين معًا.', 'Look for the factors that appear in both numbers.')],
            [A('القاسم المشترك الأكبر', 'Greatest common divisor'), ['3\\times 5=\\hl{15}'], A('جداء العوامل المشتركة هو القاسم المشترك الأكبر.', 'The product of the shared factors is the GCD.')],
            [A('اقسم البسط والمقام على 15', 'Divide top and bottom by 15'), ['\\frac{30\\hl{\\div 15}}{45\\hl{\\div 15}}=\\,?'], A('القسمة على العدد نفسه لا تغيّر قيمة الكسر.', 'Dividing both by the same number keeps the value.')]],
          opts: [{ m: '\\frac{2}{3}', ok: true }, { m: '\\frac{6}{9}' }, { m: '\\frac{3}{2}' }] }
        : { q: '\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', steps: [
            [A('التعويض يعطي', 'Substitution gives'), [`\\hl{\\frac{0}{0}}\\ \\text{(${t('عدم تعيين', 'indeterminate')})}`], A(`البسط والمقام ينعدمان معًا عند ${M('x=3')}.`, `Top and bottom both vanish at ${M('x=3')}.`)],
            [A('حلّل البسط', 'Factor the numerator'), ['\\frac{\\hl{(x-3)(x+3)}}{x-3}'], A(`فرق مربعين: ${M('a^{2}-b^{2}=(a-b)(a+b)')}.`, `A difference of squares: ${M('a^{2}-b^{2}=(a-b)(a+b)')}.`)],
            [A('اختصر ثم عوّض', 'Cancel, then substitute'), ['\\lim_{x\\to 3}(\\hl{x+3})=\\,?'], A(`نختصر ${M('(x-3)')} لأن ${M('x\\neq 3')} قرب 3، ثم نعوّض.`, `Cancel ${M('(x-3)')}, since ${M('x\\neq 3')} near 3, then substitute.`)]],
          opts: [{ m: '6', ok: true }, { m: '0' }, { m: '9' }] };
      let shown = 1, first = true;
      /** keep what was just revealed (a line, the result options, the closing note) in view */
      const inView = (el) => { const body = root.querySelector('.scr-body'); if (el && body) setTimeout(() => { const r = el.getBoundingClientRect(), br = body.getBoundingClientRect(); if (r.bottom > br.bottom - 12) body.scrollBy({ top: r.bottom - br.bottom + 20, behavior: reduced() ? 'auto' : 'smooth' }); }, 30); };
      const draw = () => {
        const last = shown >= E.steps.length;
        const step = (s, k) => `<div class="step done${k < shown - 1 ? ' pl-old' : ''}${last && k === shown - 1 ? ' ask' : ''}"><span class="n">${k + 1}</span><span class="t-body-s">${T(s[0])}</span>${s[1].map(HB).join('')}<p class="pl-why"><span>${T(s[2])}</span></p></div>`;
        const ghost = (k) => `<div class="step pl-ghost" aria-hidden="true"><span class="n">${k + 1}</span>${t('الخطوة التالية', 'Next step')}</div>`;
        stageEl.innerHTML = `<div class="q-area${first ? ' pl-in' : ''}">${stepHead(ill('pencil', 44), pill('steps', t('مثال محلول · أكمل الخطوة الأخيرة', 'Worked example · finish the last step')))}<div class="q-math">${MB(E.q)}</div>
          <div class="steps-tl ex-steps" aria-live="polite">${E.steps.slice(0, shown).map(step).join('')}${last ? '' : ghost(shown)}</div>
          ${last ? `<div class="opts g3 mt2">${E.opts.map((x, k) => `<button class="opt center" data-eo="${k}">${M(x.m)}</button>`).join('')}</div>` : ''}<div data-why></div></div>`;
        if (!first) inView(stageEl.querySelector(last ? '.opts.g3' : '.ex-steps .step.done:not(.pl-old)'));
        first = false; fitMath(stageEl);
        if (!last) setMain(t('الخطوة التالية', 'Next step'));
        else {
          setMain(t('اختر الناتج', 'Pick the result'), false);
          stageEl.querySelectorAll('[data-eo]').forEach((b) => (b.onclick = () => {
            const okk = E.opts[+b.dataset.eo].ok; b.classList.add(okk ? 'ok' : 'bad');
            if (okk) { stageEl.querySelectorAll('[data-eo]').forEach((x) => (x.disabled = true)); stageEl.querySelector('[data-why]').innerHTML = `<div class="banner ok mt3 reveal">${ic('check', 's20')}<div>${t('صحيح. لاحظ: كل سطر مكافئ للذي قبله.', 'Right. Notice: every line is equivalent to the one before.')}</div></div>`; setMain(t('تابع إلى التدريب', 'On to practice')); inView(stageEl.querySelector('[data-why] .banner')); }
            else EM.toast(t('راجع السطر الأخير: ما ناتج القسمة؟', 'Check the last line: what does it give?'), { icon: 'bulb' });
          }));
        }
      };
      draw();
      main.onclick = () => { if (shown < E.steps.length) { shown++; draw(); return; } hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — a question — */
    function drawQ(prevState) {
      item = typeof cur.q === 'string' ? EM.items[stage][cur.q] : cur.q;
      const H = EM.QT[item.type];
      const kindTxt = cur.twin ? t('سؤال توأم · جولة الإصلاح', 'Twin question · fix round') : T(item.kind);
      stageEl.innerHTML = `<div class="q-area pl-q${H.keypad ? ' kp' : ''}"><div class="pl-qcard${cur.twin ? ' twin' : ''}">${pill(cur.twin ? 'wrench' : 'edit', kindTxt, cur.twin ? 'twin' : '')}<p class="q-text">${T(item.text)}</p>${item.math ? `<div class="q-math">${MB(item.math)}</div>` : ''}</div><div class="pl-ans" data-ans>${H.render(item)}</div><div data-hintbox></div><div data-inl></div></div>`;
      const ansEl = stageEl.querySelector('[data-ans]');
      api = { ready: (on) => { if (!S.locked) main.disabled = !on; }, locked: () => S.locked, check: () => doCheck(), kp: null };
      if (H.keypad) { foot.querySelector('.pl-foot').prepend(hintB); kpbox.innerHTML = `<div class="kp-bar"><span class="t-micro c3 grow">${t('التلميح يُفتح بعد أول محاولة', 'Hints unlock after your first try')}</span></div>` + ui.keypad({ tabs: item.tabs || ['123'] }); api.kp = kpbox.querySelector('[data-kpwrap]'); showKp(true); } else showKp(false);
      H.mount(ansEl, item, api); fitMath(stageEl, ".pl-qcard .mb");
      if (H.keypad) bodyEl.scrollTop = bodyEl.scrollHeight; // on short phones the field stays in view above the keys
      setMain(t('تحقّق', 'Check'), false);
      hintB.disabled = S.att < 1 && S.hints === 0;
      if (S.hints) drawHints();
      main.onclick = doCheck;
      paintSeg();
    }
    function drawHints() {
      const box = stageEl.querySelector('[data-hintbox]'); if (!box) return;
      box.innerHTML = `<div class="hint-card pl-hint mt4"><div class="pl-hint-h">${ill('lightbulb', 30, { fb: 'bulb', fbCls: 's20' })}<div class="steps">${item.hints.map((_, k) => `<i class="${k < S.hints ? 'on' : ''}"></i>`).join('')}</div></div>${item.hints.slice(0, S.hints).map((h, k) => `<p${k ? ' class="mt2"' : ''}><b>${[t('إشارة', 'Nudge'), t('استراتيجية', 'Strategy'), t('خطوة محلولة', 'Worked step'), t('الحل الكامل', 'Full solution')][k]}:</b> ${T(h)}</p>`).join('')}${S.hints >= 4 ? `<p class="t-micro mt2">${t('هذه الإجابة لن تُحتسب، وسيأتيك سؤال توأم.', 'This answer will not count; a twin question will follow.')}</p>` : ''}</div>`;
      hintB.innerHTML = `${ic('bulb')}${S.hints < 4 ? `<span class="badge">${4 - S.hints}</span>` : ''}`;
      if (S.hints >= 4) hintB.disabled = true;
    }
    hintB.onclick = () => {
      if (!item || S.hints >= 4) return;
      const reveal = () => {
        S.hints++; drawHints(); if (full()) flashCmp('think');
        const hc = stageEl.querySelector('[data-hintbox] > *'); if (!hc) return; // bring the new hint into view
        const r = hc.getBoundingClientRect(), br = bodyEl.getBoundingClientRect(); if (r.bottom > br.bottom - 8) bodyEl.scrollBy({ top: r.bottom - br.bottom + 16, behavior: reduced() ? 'auto' : 'smooth' });
      };
      if (S.hints === 3) {
        const art = ill('lightbulb', 84);
        EM.dialog({ icon: art ? null : 'bulb', tone: 'hint', title: t('أظهر الحل الكامل؟', 'Show the full solution?'), body: t('بعده لن تُحتسب هذه الإجابة، وسيأتيك سؤال توأم في جولة الإصلاح. التلميحات لا تكلّف جواهر أبدًا.', 'After it this answer will not count, and a twin comes in the fix round. Hints never cost gems.'), actions: [{ label: t('سأحاول أولًا', 'I will try first') }, { label: t('أظهر الحل', 'Show solution'), kind: 'ton', act: reveal }] });
        dlgArt(art);
      } else reveal();
    };
    function flashCmp(mood) {
      const old = root.querySelector('.pl-cmp'); old && old.remove();
      const html = ui.cmp(mood, { size: 64, crop: 'bust' }); if (!html) return;
      const c = document.createElement('div'); c.className = 'pl-cmp'; c.innerHTML = html; root.appendChild(c);
      setTimeout(() => c.remove(), 2400);
    }
    function doCheck() {
      if (S.locked || !item) return;
      const H = EM.QT[item.type]; const ansEl = stageEl.querySelector('[data-ans]');
      const v = H.value(ansEl, api); if (v == null) return;
      const res = H.check(item, v);
      const inl = stageEl.querySelector('[data-inl]'); inl.innerHTML = '';
      if (res.v === 'invalid') { inl.innerHTML = `<div class="banner hint inl">${ic('info', 's20')}<div>${T(res.why)}</div></div>`; return; }
      S.locked = true; main.disabled = true;
      const helped = S.hints >= 4;
      if (res.v === 'ok') {
        const first = S.att === 0 && !helped; if (first) { S.first++; S.combo++; } else S.combo = 0;
        S.res.push(helped ? 'help' : 'ok'); segs[S.i] = helped ? 'fix' : 'done';
        H.show(ansEl, item, v, res, false, api);
        if (helped) S.queue.push(cur);
        feedback('ok', res, first);
      } else if (res.v === 'form') {
        H.show(ansEl, item, v, res, false, api);
        feedback('form', res);
      } else {
        S.att++; S.combo = 0;
        const final = S.att >= 2;
        H.show(ansEl, item, v, res, final, api);
        if (final) { S.res.push('bad'); segs[S.i] = 'fix'; S.queue.push(cur); }
        feedback('bad', res, false, final);
      }
      paintSeg();
    }
    function feedback(kind, res, first, final) {
      closeFb(); showKp(false);
      const pres = EM.st.presence[stage];
      // the character's reaction: right → correct · first wrong → retry (try again) · revealed → wrong · right value, other form → think
      const mood = kind === 'ok' ? 'correct' : kind === 'form' ? 'think' : final ? 'wrong' : 'retry';
      const peek = pres === 'full' || (pres === 'quiet' && kind === 'bad' && final);
      const cmpHTML = peek ? ui.cmp(mood, { size: pres === 'full' ? 104 : 80, crop: 'half' }) : '';
      const title = kind === 'ok' ? (first ? [t('ممتاز، من أول مرة', 'Great, first try'), t('صحيح', 'Correct')][EM.isBac() ? 1 : 0] : t('صحيح', 'Correct')) : kind === 'form' ? t('القيمة صحيحة، بصيغة أخرى', 'Right value, another form') : final ? t('لنرَ الحل معًا', "Let's see it together") : t('ليس بعد', 'Not yet');
      const why = kind === 'ok' ? (res.why ? T(res.why) : '') : T(res.why) || T(item.whyBad);
      const okWhy = T(item.okWhy);
      const fb = document.createElement('div'); fb.className = `fb ${kind} pl-fb${cmpHTML ? ' has-cmp' : ''}${pres !== 'full' ? ' quiet' : ''}`; fb.setAttribute('role', 'status'); fb.setAttribute('aria-live', 'polite');
      fb.innerHTML = `${cmpHTML ? `<div class="pl-fb-cmp" aria-hidden="true">${cmpHTML}</div>` : ''}<div class="fb-h"><span class="mark">${ic(kind === 'ok' ? 'check' : kind === 'form' ? 'info' : 'close', 's20')}</span><h3>${title}</h3>${kind === 'ok' && first ? `<span class="xp">${ill('star', 22, { fb: 'star', fbCls: 's16' })}${EM.sgn(5, ' XP')}</span>` : ''}</div>
        ${kind === 'ok' ? `${why ? `<p class="why">${why}</p>` : ''}${okWhy ? `<button class="why-tog mt3" data-whyt aria-expanded="false">${t('لماذا؟', 'Why?')}${ic('chevD', 's16')}</button><p class="why" data-whyp hidden>${okWhy}</p>` : ''}` : `${why ? `<p class="why">${why}</p>` : ''}${final && okWhy ? `<div class="pl-right">${ic('check', 's18')}<div><b>${t('الصواب', 'Right')}:</b> ${okWhy}</div></div>` : ''}${final ? `<p class="pl-note">${t('سيعود هذا السؤال بصيغة جديدة في جولة الإصلاح.', 'This question returns as a new variant in the fix round.')}</p>` : ''}`}
        <div class="acts">${kind === 'ok' || final ? `<button class="btn ${kind === 'ok' ? 'btn-ok' : 'btn-bad'} lg" data-fbn>${t('تابع', 'Continue')}</button>` : `<button class="btn ${kind === 'form' ? 'btn-ton' : 'btn-bad'} lg" data-fbr>${t('حاول مجددًا', 'Try again')}</button>`}</div>`;
      root.appendChild(fb);
      const cmpEl = fb.querySelector('.pl-fb-cmp'); // its head rises above the sheet: clear it (minus the art's transparent headroom)
      const extra = cmpEl ? Math.max(12, -cmpEl.offsetTop - 14) : 12;
      liftFor(fb, extra);
      fb.querySelector('[data-whyt]')?.addEventListener('click', (e) => { e.currentTarget.remove(); fb.querySelector('[data-whyp]').hidden = false; liftFor(fb, extra); });
      fb.querySelector('[data-fbn]')?.addEventListener('click', () => { S.i++; if (S.i >= steps.length && S.queue.length && !o.noFix) { const tw = S.queue.splice(0).map((c) => Object.assign({}, c, { twin: true })); steps.push(...tw); segs.push(...tw.map(() => 'todo')); } next(); });
      fb.querySelector('[data-fbr]')?.addEventListener('click', () => { closeFb(); S.locked = false; drawQ(); hintB.disabled = false; });
      if (kind === 'ok' && first) EM.buzz(12);
      setTimeout(() => (fb.querySelector('[data-fbn]') || fb.querySelector('[data-fbr]'))?.focus({ preventScroll: true }), 60);
    }
    // gallery states: answer automatically to show correct / wrong / hint
    S.auto = (state) => {
      if (!item) return;
      if (state === 'hint') { S.att = 1; S.hints = 2; hintB.disabled = false; drawHints(); return; }
      const H = EM.QT[item.type]; const ansEl = stageEl.querySelector('[data-ans]');
      if (item.type === 'choice' || item.type === 'strategy') { const k = item.opts.findIndex((x) => (state === 'correct' ? x.ok : !x.ok && !x.form)); ansEl.querySelectorAll('.opt')[k].click(); doCheck(); return; }
      if (item.type === 'input') { api.mf.set(state === 'correct' ? (stage === 'g9' ? ['3', 'frac', '8'] : ['4']) : (stage === 'g9' ? ['3', '7', '5', 'frac', '1', '0', '0'] : ['0'])); doCheck(); return; }
      // generic: show the sheet with the item's text
      S.locked = true; feedback(state === 'correct' ? 'ok' : 'bad', { v: state === 'correct' ? 'ok' : 'bad', why: state === 'correct' ? null : item.whyBad || item.whyLine || item.whyTf }, state === 'correct', false);
    };
    root.__player = S;
    next();
    return S;
  }
  EM.player = { render: playerRender, mount: playerMount };
  const exitAct = () => {
    const art = EM.st.presence[EM.st.stage] === 'full' ? ui.cmp('rest', { size: 96, crop: 'half' }) : ill('notebook', 80);
    EM.dialog({ icon: art ? null : 'bookmark', title: t('تخرج من المحطة؟', 'Leave the station?'), body: t('تقدّمك محفوظ على الجهاز، وستكمل من السؤال نفسه.', 'Your progress is saved on this device; you will continue from the same question.'), actions: [{ label: t('اخرج', 'Leave'), act: () => EM.back() }, { label: t('تابع الدراسة', 'Keep studying'), kind: 'pri' }] });
    dlgArt(art);
  };

  /* ═══════════ the station (lesson) ═══════════ */
  EM.reg({
    id: 'lesson', sec: 'player', ar: 'المحطة: الدرس', en: 'Station: lesson', modal: true, spec: 'SCR-PLY-01..08', cls: 'player',
    states: ['default', 'loading', 'error'],
    render(p, c) {
      if (c.state === 'loading') return `<div class="player-top">${ui.ibtn('close', { back: true })}<div class="seg"><i></i><i></i><i></i><i></i><i></i></div></div><div class="scr-body">${ui.skel('player')}</div>`;
      if (c.state === 'error') return ui.page({ close: true, title: '', body: ui.error({ title: t('تعذّر فتح المحطة', 'The station could not open'), body: t('محتوى هذه المحطة لم يُحمَّل كاملًا. تقدّمك السابق محفوظ.', 'This station\'s content did not load fully. Your earlier progress is safe.') }) });
      return playerRender();
    },
    mount(root, p, c) {
      if (c.state !== 'default') return;
      const L = LESSONS[EM.st.stage];
      playerMount(root, L.steps.map((s) => Object.assign({}, s)));
    },
    acts: { exit: exitAct },
  });

  /* ═══════════ exercise-type gallery: one screen per approved type ═══════════ */
  const TYPES = [
    ['choice', 'اختيار من متعدد', 'Multiple choice', 1], ['tf', 'صح أم خطأ مع السبب', 'True/false + reason', 1], ['input', 'إدخال رياضي', 'Math input', 1], ['blanks', 'أكمل الفراغ', 'Fill blanks', 1],
    ['order', 'رتّب الخطوات', 'Order steps', 1], ['match', 'طابق الأزواج', 'Match pairs', 1], ['finderr', 'اكتشف الخطأ', 'Find the error', 1], ['strategy', 'اختر الطريقة', 'Choose strategy', 1],
    ['categorize', 'صنّف', 'Categorize', 2], ['numline', 'مستقيم الأعداد', 'Number line', 2], ['plot', 'عيّن النقاط', 'Plot points', 2], ['graph', 'حرّك المنحنى', 'Manipulate graph', 2],
    ['fraction', 'نموذج الكسر', 'Fraction model', 2], ['balance', 'الميزان', 'Balance', 2], ['steps', 'ابنِ الحل', 'Step builder', 2], ['construct', 'إنشاء هندسي', 'Geometry construct', 3],
    ['table', 'جدول الإشارات', 'Sign table', 3], ['multi', 'مسألة متعددة الأجزاء', 'Multipart', 3],
  ];
  TYPES.forEach(([k, ar, en, wave], idx) => {
    EM.reg({
      id: 'ex-' + k, sec: 'ex', ar: `${idx + 1} · ${ar}`, en: `${idx + 1} · ${en}`, modal: true, cls: 'player', spec: `PLY-04 · type ${idx + 1} · wave ${wave}`,
      states: ['default', 'correct', 'wrong', 'hint'],
      render: () => playerRender(),
      mount(root, p, c) {
        const S = playerMount(root, [{ q: k }], { noFix: true, onDone: () => EM.back() });
        if (c.state !== 'default') setTimeout(() => S.auto(c.state), EM.st.static ? 0 : 60);
      },
      acts: { exit: () => EM.back() },
    });
  });
  EM.EXTYPES = TYPES;

  /* ═══════════ fix round ═══════════ */
  EM.reg({
    id: 'fix-round', sec: 'player', ar: 'جولة الإصلاح', en: 'Fix round', modal: true, cls: 'player', spec: 'SCR-PLY-07',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ close: true, title: t('جولة الإصلاح', 'Fix round'), body: ui.empty({ mood: 'success', title: t('لا أخطاء تنتظر الإصلاح', 'No mistakes waiting'), body: t('كل أخطائك أُصلحت بصيغ جديدة. محطة الإصلاح تظهر وحدها عندما تتجمع 5 أخطاء.', 'Every mistake was fixed on a new variant. A fix station appears on its own when 5 gather.'), btn: { label: t('عودة إلى المسار', 'Back to the path'), back: true } }) });
      if (p.go) return playerRender();
      const mis = EM.data.mistakes[EM.st.stage].filter((m) => !m.fixed);
      const ch = ui.cmp('focus', { size: 128, crop: 'half' }); const tool = ill('magnifier', ch ? 64 : 120);
      return ui.page({ close: true, title: '', body: `<div class="celebrate"><div class="pl-fix-art art-hero" aria-hidden="true">${ch}${tool ? (ch ? `<span class="tool">${tool}</span>` : tool) : ''}</div><h1 class="t-h1">${t('جولة الإصلاح', 'Fix round')}</h1><p class="c2 t-body-s" style="max-width:30ch">${t(`${mis.length} أخطاء تعود بصيغ جديدة. الخطأ يُعدّ مُصلحًا عندما تحل صيغة جديدة منه، لا السؤال نفسه.`, `${mis.length} mistakes return as new variants. A mistake counts as fixed when you solve a new variant, not the same question.`)}</p></div>${ui.sec(t('ما سنصلحه', "What we'll fix"))}${ui.list(mis.map((m) => ui.li({ icon: 'wrench', tile: 'acc', title: T(m.skill), sub: `${t('إجابتك', 'You wrote')} ${M(m.mine)} · ${m.sure ? t('كنت متأكدًا', 'you were sure') : t('كنت تخمّن', 'you guessed')}`, chev: false })))}<p class="pad t-micro c3 mt3">${t('الأخطاء التي كنت متأكدًا منها تأتي أولًا، لأنها الأهم.', 'Mistakes you were sure about come first: they matter most.')}</p>`, foot: ui.btn(t('ابدأ الإصلاح', 'Start fixing'), { block: true, size: 'lg', go: 'fix-round', p: { go: 1 }, icon: 'play' }) });
    },
    mount(root, p, c) {
      if (!p.go || c.state !== 'default') return;
      const keys = EM.isBac() ? ['input', 'tf', 'table'] : ['tf', 'choice', 'blanks'];
      playerMount(root, keys.map((k) => ({ q: k, twin: true })), { noFix: true, onDone: (S) => EM.go('station-summary', { fix: 1, correct: S.res.filter((r) => r === 'ok').length, total: S.res.length, first: S.first, xp: 20 * S.res.filter((r) => r === 'ok').length }, { replace: true, anim: 'up' }) });
    },
    acts: { exit: exitAct },
  });

  /* ═══════════ station summary: the character celebrates, rewards count up ═══════════ */
  const countNum = (v, pre = '') => `<span class="num" dir="ltr">${pre}<span data-count="${v}">${v}</span></span>`;
  EM.reg({
    id: 'station-summary', sec: 'player', ar: 'ملخص المحطة', en: 'Station summary', modal: true, spec: 'SCR-PLY-08',
    render(p) {
      const correct = p.correct ?? 4, total = p.total ?? 5, first = p.first ?? 3, xp = p.xp ?? 25, fix = p.fix;
      const great = correct / total >= 0.8;
      const head = great ? (fix ? t('أصلحت أخطاءك', 'Mistakes fixed') : t('أنهيت المحطة', 'Station complete')) : t('أنهيت المحطة، وبقي ما نراجعه', 'Station done, with a little to review');
      const mood = !great ? 'cheer' : fix ? 'achieve' : EM.isBac() ? 'success' : 'celebrate';
      const ch = ui.cmp(mood, { size: 168, crop: 'half' });
      const badge = ill(fix ? 'medal' : great ? 'trophy' : 'target', ch ? 74 : 132);
      const s = EM.isBac() ? EM.findStation('b5') : EM.findStation('g7');
      const tok = (art, icon, cls, v, l) => `<div><span class="art-slot" aria-hidden="true">${ill(art, 46) || `<span class="${cls}">${ic(icon, 's28')}</span>`}</span><b>${v}</b><small>${l}</small></div>`;
      const arrow = EM.st.lang === 'ar' ? '←' : '→';
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="pl-sum">
          <div class="pl-sum-stage art-hero">${great ? '<div class="pl-sum-rays" aria-hidden="true"></div>' : ''}${ch}${badge ? (ch ? `<span class="pl-sum-badge" aria-hidden="true">${badge}</span>` : badge) : ''}</div>
          <h1 class="t-h1">${head}</h1><p class="c2 t-body-s">${T(s)}</p></div>
        <div class="pl-rw">${tok('target', 'check', 'cok', `<span dir="ltr">${countNum(correct)}<span class="num c3">/${total}</span></span>`, t('صحيحة', 'correct'))}${tok('flame', 'bolt', 'cacc', countNum(first), t('من أول مرة', 'first try'))}${tok('star', 'star', 'cgold', countNum(xp, xp > 0 ? '+' : ''), 'XP')}</div>
        <div class="pad col gap3 mt4">
          <div class="card pl-gain"><span class="art-slot" aria-hidden="true">${ill('gems', 46) || `<span class="itile gem">${ic('gem')}</span>`}</span><div class="grow"><b class="t-label">${countNum(10, '+')} ${t('جواهر', 'gems')}</b><p class="t-micro c2">${t('المجموع اليوم 30 من 40 (الحد اليومي)', 'Today 30 of 40 (daily cap)')}</p></div></div>
          <div class="card row"><div class="mchg">${ui.mg(2, 32)}<span class="c3" style="display:inline-grid;${EM.st.lang === 'ar' ? '' : 'transform:scaleX(-1)'}">${ic('arrow', 's18 noflip')}</span>${ui.mg(3, 32)}</div><div class="grow"><b class="t-label">${t('ارتفع مستوى المهارة', 'Skill level up')}</b><p class="t-micro c2">${T(EM.MASTERY[2])} ${arrow} ${T(EM.MASTERY[3])}</p></div></div>
          ${correct < total ? `<div class="card pl-gain"><span class="art-slot" aria-hidden="true">${ill('hourglass', 44) || `<span class="itile acc">${ic('refresh')}</span>`}</span><div class="grow"><b class="t-label">${t('مهارة للمراجعة', 'A skill to review')}</b><p class="t-micro c2">${EM.isBac() ? t('اختصار العوامل لا الحدود', 'Cancel factors, not terms') : t('الكسر غير المختزل', 'Unreduced fractions')} · ${t('بعد 3 أيام', 'in 3 days')}</p></div></div>` : ''}
          ${EM.isBac() ? `<div class="card pl-gain"><span class="art-slot" aria-hidden="true">${ill('chart', 44) || `<span class="itile">${ic('trendup')}</span>`}</span><div class="grow"><b class="t-label">${t('الجاهزية', 'Readiness')} ${EM.pct(38)} ${arrow} ${EM.pct(40)}</b><p class="t-micro c2">${t('تقديرية', 'Estimated')}</p></div></div>` : ''}
        </div></div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('تابع المسار', 'Continue the path'), { block: true, size: 'lg', act: 'done' })}${correct < total ? ui.btn(t('راجع أخطائي الآن', 'Review my mistakes now'), { kind: 'txt', block: true, go: 'mistakes' }) : ''}</div></div>`;
    },
    mount(root, p) {
      if ((p.correct ?? 4) / (p.total ?? 5) >= 0.8) setTimeout(() => ui.confetti(), 250);
      if (reduced()) return;
      // counters roll up once the reward cards have landed
      root.querySelectorAll('[data-count]').forEach((el, i) => {
        const to = +el.dataset.count; if (!(to > 0)) return;
        const t0 = performance.now() + 260 + i * 120, dur = 820;
        el.textContent = '0';
        const step = (now) => { const k = Math.min(1, Math.max(0, (now - t0) / dur)); el.textContent = String(Math.round(to * (1 - Math.pow(1 - k, 3)))); if (k < 1) requestAnimationFrame(step); };
        requestAnimationFrame(step);
        setTimeout(() => { el.textContent = String(to); }, 1800);
      });
    },
    acts: { done: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ resume a session ═══════════ */
  EM.reg({
    id: 'lesson-resume', sec: 'player', ar: 'استئناف الجلسة', en: 'Resume session', overlay: true, base: 'home', spec: 'SCR-PLY-10',
    render() {
      const s = EM.isBac() ? EM.findStation('b5') : EM.findStation('g7');
      const art = ill(pathArt(), 80);
      return `<div class="row" style="gap:var(--s4)">${art ? `<span class="pl-res-art art-hero">${art}${ui.tile('CURRENT', s.kind, { size: 38 })}</span>` : ui.tile('CURRENT', s.kind, { size: 56 })}<div class="grow"><span class="overline">${t('لم تكتمل', 'Unfinished')}</span><h2>${T(s)}</h2></div></div>
        <p class="t-body-s c2 mt4">${t('توقفت عند السؤال 3 من 7 قبل ساعتين. إجاباتك السابقة محفوظة.', 'You stopped at question 3 of 7 two hours ago. Your earlier answers are saved.')}</p>
        <div class="row mt3" style="gap:var(--s3)"><div class="pl-res-seg grow" role="progressbar" aria-valuemin="0" aria-valuemax="7" aria-valuenow="2">${Array.from({ length: 7 }, (_, k) => `<i class="${k < 2 ? 'done' : k === 2 ? 'now' : ''}"></i>`).join('')}</div><span class="t-label-s c2 num" dir="ltr">3/7</span></div>
        <div class="col gap2 mt6">${ui.btn(t('تابع من السؤال 3', 'Continue from question 3'), { go: 'lesson', p: { sid: s.id }, block: true, size: 'lg', icon: 'play' })}${ui.btn(t('ابدأ المحطة من جديد', 'Restart the station'), { kind: 'txt', block: true, go: 'lesson', p: { sid: s.id } })}</div>`;
    },
  });
  /* the exit confirmation as its own gallery entry */
  EM.reg({
    id: 'lesson-exit', sec: 'player', ar: 'الخروج من المحطة', en: 'Leave station', modal: true, cls: 'player', spec: 'SCR-PLY-09',
    render: () => playerRender(),
    mount(root) { playerMount(root, LESSONS[EM.st.stage].steps.map((s) => Object.assign({}, s))); setTimeout(exitAct, EM.st.static ? 0 : 200); },
    acts: { exit: exitAct },
  });
})();
