/* EN.MATH L3 · Games: hub, intro, nine short playable rounds and the result screen. EDU §9 games table.
   G9 stage: G1 G2 G3 G5 G6 G10 · BAC: G4 G7 G9 (+ G8 صيّاد الأخطاء = error-hunter in review.js).
   Forgiving by design: every round teaches (wrong picks show why), no harsh timers, no hearts, no leaderboards;
   energy is spent only when a round is finished, and learning itself never needs energy.
   Identity: every game wears one art material (--gc light/base/shade/deep + an accent --gc2), a background motif
   (.gm-mo-<g>), a composed clay cover (COVER), a title lockup (octagon emblem + name + signature stroke), its own HUD
   shapes and its own correct/wrong micro-motion. Shared chrome (top bar, buttons, sheets) stays the app's.
   BAC wears the same identities, calmer: tinted covers, quiet motifs, no floating art. */
(function () {
  const { t, T, ui, ic, M, MB, n } = EM;
  const A = (ar, en) => ({ ar, en });
  const L = 'ABCD';

  EMI.add('gm-ship', EMI.P('M3 15.5h18l-2.6 4.5H5.6z M12 15.5V3.5 M12 4.5l6.5 9H12'));
  EMI.add('gm-maze', '<rect x="3.5" y="3.5" width="17" height="17" rx="3"/>' + EMI.P('M8.5 3.5v8h4 M15.5 20.5v-8h-3 M3.5 16h5 M20.5 8h-5'));
  EMI.add('gm-chain', EMI.P('M9.5 14.5l5-5 M8 11.5l-2 2a3 3 0 0 0 4.2 4.3l2-2 M16 12.5l2-2A3 3 0 0 0 13.8 6.2l-2 2'));

  /* background motifs, one per game, drawn in currentColor so each context picks its own ink */
  const PAT = {
    g1: ['conic-gradient(from 270deg at 2px 9px, currentColor 0 25%, transparent 0) 0 14px / 18px 40px', 'linear-gradient(currentColor 0 2px, transparent 2px) 0 14px / 18px 40px'],
    g2: ['radial-gradient(circle, currentColor 0 1.8px, transparent 2.3px) 0 0 / 16px 16px'],
    g3: ['radial-gradient(circle at 50% 100%, transparent 0 7px, currentColor 7.5px 9px, transparent 9.5px) 0 0 / 22px 11px'],
    g5: ['linear-gradient(currentColor 1px, transparent 1px) 0 0 / 14px 14px', 'linear-gradient(90deg, currentColor 1px, transparent 1px) 0 0 / 14px 14px', 'linear-gradient(currentColor 1.5px, transparent 1.5px) 0 0 / 56px 56px', 'linear-gradient(90deg, currentColor 1.5px, transparent 1.5px) 0 0 / 56px 56px'],
    g6: ['repeating-linear-gradient(-62deg, transparent 0 16px, currentColor 16px 18px, transparent 18px 24px, currentColor 24px 25px, transparent 25px 44px)'],
    g10: ['radial-gradient(circle, transparent 0 4.5px, currentColor 5px 6.5px, transparent 7px) 0 0 / 22px 22px', 'radial-gradient(circle, transparent 0 4.5px, currentColor 5px 6.5px, transparent 7px) 11px 0 / 22px 22px'],
    g4: ['repeating-radial-gradient(circle at 78% 30%, transparent 0 15px, currentColor 15px 16.5px, transparent 17px 30px)'],
    g7: ['conic-gradient(from 270deg at 2px 15px, currentColor 0 25%, transparent 0) 0 0 / 28px 28px', 'conic-gradient(from 270deg at 15px 2px, currentColor 0 25%, transparent 0) 14px 14px / 28px 28px'],
    g9: ['linear-gradient(currentColor 1px, transparent 1px) 0 0 / 12px 12px', 'linear-gradient(90deg, currentColor 1px, transparent 1px) 0 0 / 12px 12px'],
    g8: ['radial-gradient(currentColor 0 1.3px, transparent 1.8px) 0 0 / 12px 12px'],
  };

  EM.css(`
  /* ── identity: cover surface (material gradient + motif + spotlight); BAC is a calm tint ── */
  .gm-cv { position:relative; overflow:hidden; isolation:isolate; background: radial-gradient(130% 105% at 20% 0%, color-mix(in srgb, var(--gcl) 85%, #fff) 0%, var(--gc) 56%, var(--gcd) 100%); }
  .gm-cv::after { content:''; position:absolute; inset:0; z-index:-1; pointer-events:none; background: radial-gradient(52% 60% at 50% 66%, rgb(255 255 255 / .34), transparent 72%); }
  [data-theme=dark] .gm-cv { background: radial-gradient(130% 105% at 20% 0%, color-mix(in srgb, var(--gc) 50%, var(--surface)) 0%, color-mix(in srgb, var(--gcd) 46%, var(--surface)) 62%, color-mix(in srgb, var(--gcx) 50%, var(--bg)) 100%); }
  [data-theme=dark] .gm-cv::after { background: radial-gradient(52% 60% at 50% 66%, rgb(255 255 255 / .12), transparent 72%); }
  [data-stage=bac] .gm-cv { background: linear-gradient(165deg, color-mix(in srgb, var(--gcl) 40%, var(--surface)) 0%, color-mix(in srgb, var(--gc) 18%, var(--surface)) 100%); }
  [data-stage=bac] .gm-cv::after { background: radial-gradient(52% 60% at 50% 66%, rgb(255 255 255 / .5), transparent 72%); }
  [data-theme=dark][data-stage=bac] .gm-cv { background: linear-gradient(165deg, color-mix(in srgb, var(--gc) 22%, var(--surface)) 0%, color-mix(in srgb, var(--gcd) 16%, var(--surface)) 100%); }
  [data-theme=dark][data-stage=bac] .gm-cv::after { background: radial-gradient(52% 60% at 50% 66%, rgb(255 255 255 / .05), transparent 72%); }
  .gm-mo { position:absolute; inset:0; z-index:-1; pointer-events:none; color: rgb(255 255 255 / .3); }
  [data-theme=dark] .gm-mo { color: rgb(255 255 255 / .09); }
  [data-stage=bac] .gm-mo { color: color-mix(in srgb, var(--gcd) 15%, transparent); }
  [data-theme=dark][data-stage=bac] .gm-mo { color: rgb(255 255 255 / .05); }
  .gm-scene { position:relative; display:block; width:100%; height:auto; }
  .gm-art { width: 64px; height: 64px; position:relative; display:grid; place-items:center; flex:none; }
  .gm-art svg.o { position:absolute; inset:0; width:100%; height:100%; }
  .gm-art .ico { position:relative; }

  /* ── title lockup: octagon emblem + name + the game's signature stroke ── */
  .gm-emb { position:relative; width: 40px; height: 40px; display:grid; place-items:center; flex:none; color:#fff; }
  .gm-emb svg { position:absolute; inset:0; width:100%; height:100%; overflow:visible; }
  .gm-emb .d { fill: var(--gcx); } .gm-emb .s { fill:#fff; opacity:.3; }
  .gm-emb .ico { position:relative; width: 20px; height: 20px; margin-top: -2px; }
  [data-stage=bac] .gm-emb { color: var(--gcd); }
  [data-stage=bac] .gm-emb .f { fill: color-mix(in srgb, var(--gc) 20%, var(--surface)); }
  [data-stage=bac] .gm-emb .d { fill: color-mix(in srgb, var(--gc) 34%, var(--line)); }
  [data-stage=bac] .gm-emb .s { opacity: .55; }
  [data-theme=dark][data-stage=bac] .gm-emb { color: var(--gcl); } [data-theme=dark][data-stage=bac] .gm-emb .s { opacity:.06; }
  .gm-lock { display:flex; align-items:center; gap: var(--s3); min-width:0; }
  .gm-lt { min-width:0; display:flex; flex-direction:column; align-items:flex-start; gap: 2px; }
  .gm-ttl { font: 600 var(--t-h1)/1.22 var(--f-display); text-wrap: balance; }
  .gm-sub { font-size: var(--t-label-s); color: var(--ink-2); margin-top: 2px; }
  .gm-lt .overline { text-transform: none; }
  .gm-sig { width: 64px; height: 9px; color: var(--gc); overflow: visible; margin-top: 4px; flex:none; }
  .gm-sig path { fill:none; stroke: currentColor; stroke-width: 2; stroke-linecap: round; stroke-linejoin: round; }
  [data-stage=bac] .gm-sig { color: var(--gcd); } [data-theme=dark][data-stage=bac] .gm-sig { color: var(--gc); }
  .gm-lock.c { flex-direction: column; gap: var(--s2); text-align:center; } .gm-lock.c .gm-lt { align-items:center; }
  .gm-lock.c .gm-emb { width: 48px; height: 48px; } .gm-lock.c .gm-emb .ico { width: 24px; height: 24px; }
  .gm-ov { position:absolute; top: 10px; inset-inline-start: 10px; z-index:2; max-width: calc(100% - 70px); padding: 4px 10px; border-radius: var(--r-full); background: rgb(255 255 255 / .86); color: var(--gcx); font: 600 var(--t-micro)/1.4 var(--f-body); white-space:nowrap; overflow:hidden; text-overflow:ellipsis; box-shadow: 0 4px 10px -6px rgb(0 0 0 / .3); }
  [data-theme=dark] .gm-ov { background: rgb(0 0 0 / .36); color:#fff; box-shadow:none; }
  [data-stage=bac] .gm-ov { background: color-mix(in srgb, var(--surface) 86%, transparent); color: var(--ink-2); box-shadow: none; }
  .gm-md { position:absolute; top: 8px; inset-inline-end: 8px; z-index:2; filter: drop-shadow(0 4px 6px rgb(0 0 0 / .2)); }
  .gm-pr { display:block; flex:1; min-width: 24px; height: 5px; border-radius: 3px; overflow:hidden; background: color-mix(in srgb, var(--gc) 16%, var(--surface-2)); }
  .gm-pr i { display:block; height:100%; border-radius: inherit; background: linear-gradient(90deg, var(--gc), var(--gcd)); }

  /* ── hub: one featured cartridge + a shelf of covers ── */
  .gm-feat { margin: 0 var(--gutter); padding: 6px; border-radius: var(--r-lg); position:relative; overflow:hidden; color:#fff; background: linear-gradient(160deg, var(--gcd) 0%, var(--gcx) 100%); box-shadow: 0 22px 40px -24px var(--gcx), inset 0 1px 0 rgb(255 255 255 / .2); }
  .gm-feat .cv { height: 172px; border-radius: calc(var(--r-lg) - 6px); display:grid; place-items:end center; padding: 0 var(--s3); box-shadow: inset 0 1px 0 rgb(255 255 255 / .35); }
  .gm-feat .cv .gm-scene { width: min(100%, 300px); }
  .gm-feat .tx { padding: var(--s3) var(--s3) var(--s2); display:flex; flex-direction:column; gap: var(--s3); }
  .gm-feat .tx > .overline { color: rgb(255 255 255 / .78); margin-bottom: calc(var(--s2) * -1); }
  [data-stage=bac] .gm-feat .tx > .overline { color: var(--ink-3); }
  .gm-fr > .art, .gm-cf > .art { flex:none; filter: drop-shadow(0 2px 3px rgb(0 0 0 / .18)); }
  .gm-cf > .art { margin-block: -6px -2px; }
  .gm-feat .gm-ttl { font-size: var(--t-h1); color:#fff; }
  .gm-feat .gm-sig { color: color-mix(in srgb, var(--gcl) 70%, #fff); }
  .gm-feat .gm-sub { color: rgb(255 255 255 / .86); }
  .gm-feat .gm-emb .d { fill: rgb(0 0 0 / .28); }
  .gm-fr { display:flex; align-items:center; gap: var(--s3); }
  .gm-fr .btn { margin-inline-start:auto; background: #fff; color: var(--gcx); box-shadow: 0 8px 16px -8px rgb(0 0 0 / .45); }
  .gm-bc { display:inline-flex; align-items:center; gap: 6px; flex: 1; min-width:0; max-width: 150px; font: 600 var(--t-micro) var(--f-latin); white-space:nowrap; }
  .gm-feat .gm-bc { color: rgb(255 255 255 / .92); }
  .gm-feat .gm-pr { background: rgb(255 255 255 / .22); } .gm-feat .gm-pr i { background: #fff; }
  [data-stage=bac] .gm-feat { background: var(--surface); color: var(--ink); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  [data-stage=bac] .gm-feat .gm-ttl { color: var(--ink); } [data-stage=bac] .gm-feat .gm-sub { color: var(--ink-2); }
  [data-stage=bac] .gm-feat .gm-sig { color: var(--gcd); } [data-theme=dark][data-stage=bac] .gm-feat .gm-sig { color: var(--gc); }
  [data-stage=bac] .gm-feat .gm-emb .d { fill: color-mix(in srgb, var(--gc) 34%, var(--line)); }
  [data-stage=bac] .gm-feat .gm-bc { color: var(--ink-2); }
  [data-stage=bac] .gm-feat .gm-pr { background: color-mix(in srgb, var(--gc) 16%, var(--surface-2)); } [data-stage=bac] .gm-feat .gm-pr i { background: linear-gradient(90deg, var(--gc), var(--gcd)); }
  [data-stage=bac] .gm-fr .btn { background: var(--pri); color: var(--on-pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .gm-grid { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .gm-card { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-lg); padding: 0; overflow:hidden; display:flex; flex-direction:column; align-items:stretch; text-align:start; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-sm); }
  .gm-card:hover { box-shadow: var(--hl), var(--e2); }
  .gm-card:active { transform: scale(.97); }
  .gm-card .stg { height: 112px; margin: 5px 5px 0; padding: 0 6px; border-radius: calc(var(--r-lg) - 5px); display:grid; place-items:end center; box-shadow: inset 0 1px 0 rgb(255 255 255 / .3); }
  .gm-card .stg .gm-scene { max-width: 178px; transition: transform var(--d-md) var(--e-spring2); }
  .gm-card:hover .stg .gm-scene { transform: translateY(-2px) scale(1.02); }
  .gm-card:active .stg .gm-scene { transform: scale(.95) translateY(2px); }
  .gm-card .gm-md { top: 6px; inset-inline-end: 6px; }
  .gm-card .tx { padding: var(--s3); display:flex; flex-direction:column; gap: 4px; flex:1; min-width:0; }
  .gm-card .tx > b { font: 600 var(--t-label)/1.3 var(--f-display); }
  .gm-card small { font-size: var(--t-micro); color: var(--ink-2); line-height:1.4; }
  .gm-cf { margin-top:auto; padding-top: 6px; display:flex; align-items:center; gap: 8px; }
  .gm-card .best { display:inline-flex; align-items:center; gap:4px; font: 600 var(--t-micro) var(--f-latin); color: color-mix(in srgb, var(--gcd) 78%, var(--ink)); white-space:nowrap; }
  .gm-card .tx > .best { margin-top:auto; padding-top: 6px; }
  [data-theme=dark] .gm-card .best { color: color-mix(in srgb, var(--gcl) 72%, var(--ink)); }

  /* ── intro: cover hero, lockup, three illustrated steps ── */
  .gm-ih { margin: var(--s2) var(--gutter) 0; height: 204px; border-radius: var(--r-xl); display:grid; place-items:end center; padding: 0 var(--s3) 2px; box-shadow: 0 22px 40px -24px var(--gcx), inset 0 1px 0 rgb(255 255 255 / .3); }
  [data-stage=bac] .gm-ih { height: 184px; box-shadow: var(--hl), var(--e1); border: 1px solid var(--line); }
  .gm-ih .aw { width: min(100%, 330px); animation: gm-rise var(--d-xl) var(--e-spring2) both; }
  .gm-ih .gm-md { top: 10px; inset-inline-end: 12px; }
  .gm-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding: var(--s4) var(--gutter) var(--s1); }
  .gm-tg { display:inline-flex; align-items:center; gap: 6px; height: 28px; padding: 0 12px; border-radius: var(--r-full); font: 600 var(--t-micro) var(--f-body); color: color-mix(in srgb, var(--gcx) 80%, var(--ink)); background: color-mix(in srgb, var(--gc) 14%, var(--surface)); border: 1px solid color-mix(in srgb, var(--gc) 24%, var(--line)); }
  [data-theme=dark] .gm-tg { color: var(--gcl); }
  .gm-tg .ico { width: 15px; height: 15px; }
  .gm-h { display:flex; align-items:center; gap: 8px; font: 600 var(--t-h3, 1.0625rem)/1.4 var(--f-display); margin-bottom: var(--s3); }
  .gm-h::before { content:''; width: 18px; height: 4px; border-radius: 2px; background: var(--gc); }
  .gm-rules { display:flex; flex-direction:column; gap: var(--s2); margin:0; padding:0; }
  .gm-rules li { list-style:none; display:flex; gap: var(--s3); align-items:center; padding: var(--s2) var(--s3) var(--s2) var(--s2); border-radius: var(--r-md); background: var(--surface); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); font-size: var(--t-body-s); line-height:1.55; }
  [dir=rtl] .gm-rules li { padding: var(--s2) var(--s2) var(--s2) var(--s3); }
  .gm-rules .tx { flex:1; min-width:0; }
  .gm-dg { position:relative; width: 76px; height: 56px; flex:none; border-radius: 14px; display:grid; place-items:center; color: var(--ink-2); background: color-mix(in srgb, var(--gc) 12%, var(--surface)); }
  .gm-dg svg { width: 64px; height: 44px; }
  .gm-dg b { position:absolute; top: -6px; inset-inline-start: -6px; width: 22px; height: 22px; border-radius:50%; display:grid; place-items:center; background: linear-gradient(160deg, var(--gc), var(--gcd)); color:#fff; font: 700 11px/1 var(--f-latin); box-shadow: 0 4px 8px -4px var(--gcd), 0 0 0 2px var(--surface); }
  [data-stage=bac] .gm-dg b { background: color-mix(in srgb, var(--gc) 22%, var(--surface)); color: color-mix(in srgb, var(--gcx) 80%, var(--ink)); box-shadow: 0 0 0 2px var(--surface); }
  [data-theme=dark][data-stage=bac] .gm-dg b { color: var(--gcl); }
  .gm-kb { display:flex; align-items:center; justify-content:space-between; gap: var(--s2); }
  .gm-kb .art { margin-inline-end: -4px; }
  .gm-play .btn-pri:not(.btn-ink) { background-color: var(--gcd, var(--pri)); color: #fff; box-shadow: inset 0 -2px 0 rgb(0 0 0 / .16), 0 8px 18px -10px var(--gcd, var(--pri)); }
  [data-stage=bac] .gm-play .btn-pri { background-color: var(--pri); color: var(--on-pri); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  .scr.gm-play { background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 13%, var(--bg)) 0px, var(--bg) 300px); }
  [data-stage=bac] .scr.gm-play { background: linear-gradient(180deg, color-mix(in srgb, var(--gc, var(--pri)) 6%, var(--bg)) 0px, var(--bg) 220px); }
  .scr.gm-play .scr-foot, .scr.gm-play > .top { background: transparent; }

  /* ── in-game: motif behind the HUD, HUD shapes per game ── */
  .gm-mo.gm-bgm { inset: 0 0 auto 0; height: 340px; color: color-mix(in srgb, var(--gc) 15%, transparent); -webkit-mask: linear-gradient(#000, rgb(0 0 0 / .5) 45%, transparent); mask: linear-gradient(#000, rgb(0 0 0 / .5) 45%, transparent); }
  [data-theme=dark] .gm-mo.gm-bgm { color: color-mix(in srgb, var(--gc) 10%, transparent); }
  [data-stage=bac] .gm-mo.gm-bgm { color: color-mix(in srgb, var(--gc) 11%, transparent); }
  [data-theme=dark][data-stage=bac] .gm-mo.gm-bgm { color: color-mix(in srgb, var(--gc) 8%, transparent); }
  .gm-id { display:flex; align-items:center; justify-content:center; gap: 8px; margin: 0 auto; width: max-content; max-width: 100%; padding-block: 3px; padding-inline: 3px 14px; border-radius: var(--r-full); background: color-mix(in srgb, var(--gc, var(--pri)) 12%, var(--surface)); border: 1px solid color-mix(in srgb, var(--gc, var(--pri)) 24%, var(--line)); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); }
  .gm-id .gm-emb { width: 26px; height: 26px; } .gm-id .gm-emb .ico { width: 14px; height: 14px; margin-top: -1px; }
  .gm-id .gm-sig { width: 30px; height: 6px; margin: 0; }
  .gm-top .gm-dots { display:flex; gap: 6px; flex:1; justify-content:center; align-items:center; }
  [dir=rtl] .gm-top .gm-dots { direction: rtl; }
  .gm-dots i { width: 10px; height: 10px; border-radius: 50%; flex:none; background: var(--surface-3); transition: all var(--d-md) var(--e-spring); }
  .gm-dots i.now { background: var(--gc, var(--pri)); transform: scale(1.3); box-shadow: 0 0 0 3px color-mix(in srgb, var(--gc, var(--pri)) 25%, transparent); } .gm-dots i.ok { background: var(--ok); } .gm-dots i.bad { background: var(--acc); }
  [data-gm=g1] .gm-dots { gap: 3px; } [data-gm=g1] .gm-dots i { width: 16px; height: 6px; border-radius: 3px; } [data-gm=g1] .gm-dots i.now { width: 26px; transform: none; }
  [data-gm=g2] .gm-dots i { width: 11px; height: 10px; border-radius: 4px 4px 2px 2px; } [data-gm=g2] .gm-dots i.now { transform: scale(1.25); }
  [data-gm=g3] .gm-dots i { width: 11px; height: 12px; border-radius: 0; clip-path: polygon(50% 0, 100% 100%, 0 100%); } [data-gm=g3] .gm-dots i.now { box-shadow:none; }
  [data-gm=g5] .gm-dots { gap: 8px; } [data-gm=g5] .gm-dots i { width: 9px; height: 9px; border-radius: 2px; transform: rotate(45deg); } [data-gm=g5] .gm-dots i.now { transform: rotate(45deg) scale(1.35); }
  [data-gm=g6] .gm-dots { gap: 3px; } [data-gm=g6] .gm-dots i { width: 13px; height: 6px; border-radius: 2px; transform: skewX(-24deg); } [data-gm=g6] .gm-dots i.now { width: 20px; transform: skewX(-24deg); }
  [data-gm=g10] .gm-dots { gap: 0; } [data-gm=g10] .gm-dots i { width: 16px; height: 11px; border-radius: 6px; margin-inline: -1.5px; background: transparent; border: 2.5px solid var(--surface-3); }
  [data-gm=g10] .gm-dots i.ok { background: transparent; border-color: var(--ok); } [data-gm=g10] .gm-dots i.bad { background: transparent; border-color: var(--acc); } [data-gm=g10] .gm-dots i.now { background: transparent; border-color: var(--gc); transform: scale(1.2); box-shadow:none; }
  [data-gm=g4] .gm-dots i { background: transparent; border: 2px solid var(--surface-3); }
  [data-gm=g4] .gm-dots i.ok { border-color: var(--ok); background: radial-gradient(circle, var(--ok) 0 2px, transparent 2.5px); } [data-gm=g4] .gm-dots i.bad { border-color: var(--acc); background: radial-gradient(circle, var(--acc) 0 2px, transparent 2.5px); } [data-gm=g4] .gm-dots i.now { border-color: var(--gc); background: radial-gradient(circle, var(--gc) 0 2px, transparent 2.5px); }
  [data-gm=g7] .gm-dots i { border-radius: 0; clip-path: polygon(30% 0, 70% 0, 100% 30%, 100% 70%, 70% 100%, 30% 100%, 0 70%, 0 30%); } [data-gm=g7] .gm-dots i.now { box-shadow:none; }
  [data-gm=g9] .gm-dots i { border-radius: 3px; }
  .gm-score { min-width: 64px; height: 36px; border-radius: var(--r-full); display:inline-flex; align-items:center; justify-content:center; gap: 5px; padding-inline: 5px 12px; font: 700 var(--t-label-s) var(--f-latin); color:#fff; background: linear-gradient(160deg, var(--gc, var(--pri)), var(--gcd, var(--pri-2))); box-shadow: inset 0 1px 0 rgb(255 255 255 / .3), inset 0 -2px 0 rgb(0 0 0 / .14), 0 6px 14px -8px var(--gcd, var(--pri)); }
  .gm-score > span { font-variant-numeric: tabular-nums; min-width: 1.3em; text-align:center; }
  .gm-score .gm-sg { order:-1; display:grid; place-items:center; width: 26px; height: 26px; border-radius: 50%; background: rgb(255 255 255 / .22); }
  .gm-score .gm-sg .ico, .gm-fb .pts .ico { width: 15px; height: 15px; fill: currentColor; stroke: none; }
  [data-gm=g2] .gm-score, [data-gm=g5] .gm-score { border-radius: 11px; } [data-gm=g2] .gm-score .gm-sg, [data-gm=g5] .gm-score .gm-sg { border-radius: 8px; }
  [data-gm=g6] .gm-score { border-radius: 8px 18px 8px 18px; }
  [data-gm=g7] .gm-score { border-radius: 12px; } [data-gm=g7] .gm-score .gm-sg { border-radius: 8px; }
  [data-stage=bac] .gm-score { color: var(--ink); background: var(--surface); border: 1px solid color-mix(in srgb, var(--gc) 32%, var(--line)); box-shadow: var(--hl), var(--e1); }
  [data-stage=bac] .gm-score .gm-sg { background: color-mix(in srgb, var(--gc) 16%, var(--surface)); color: var(--gcd); }
  [data-theme=dark][data-stage=bac] .gm-score .gm-sg { color: var(--gcl); }
  .gm-score.pop { animation: gm-pts var(--d-lg) var(--e-spring2); }
  [data-gm=g1] .gm-score.pop { animation-name: gm-hop; } [data-gm=g2] .gm-score.pop { animation-name: gm-thud; } [data-gm=g3] .gm-score.pop { animation-name: gm-bob; }
  [data-gm=g5] .gm-score.pop { animation-name: gm-snap; } [data-gm=g6] .gm-score.pop { animation-name: gm-dash; } [data-gm=g10] .gm-score.pop { animation-name: gm-link; }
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
  .gm-opt { position:relative; min-height: 64px; border-radius: var(--r-md); border: 1.5px solid var(--line-2); background: var(--surface); display:flex; align-items:center; justify-content:center; gap: var(--s2); padding: var(--s2); font-weight:600; box-shadow: 0 3px 0 var(--line-2); transition: transform var(--d-sm) var(--e-spring), background var(--d-sm), border-color var(--d-sm), box-shadow var(--d-sm); }
  .gm-opt:hover:not([disabled]) { border-color: color-mix(in srgb, var(--gc, var(--pri)) 60%, var(--line-2)); }
  .gm-opt:active:not([disabled]) { transform: translateY(2px); box-shadow: 0 1px 0 var(--line-2); }
  .gm-opt .m { font-size: 1.35rem; }
  .gm-opt.ok { border-color: var(--ok); background: var(--ok-cont); box-shadow: 0 3px 0 var(--ok); animation: pop var(--d-md) var(--e-spring); }
  .gm-opt.bad { border-color: var(--bad); background: var(--bad-cont); box-shadow: 0 3px 0 var(--bad); animation: shake .32s; }
  .gm-opt.dim { opacity: .45; }
  .gm-opt[disabled] { cursor: default; }

  /* G1 · number-line race: a measured track, lane keys, the right point drops in like a pin */
  [data-gm=g1] .gm-vis .graph-wrap { padding: var(--s3) var(--s2) var(--s5); border-color: color-mix(in srgb, var(--gc) 30%, var(--line)); background: linear-gradient(180deg, var(--surface), color-mix(in srgb, var(--gc) 8%, var(--surface))); box-shadow: var(--hl), 0 12px 24px -18px var(--gcd); }
  [data-gm=g1] .gm-vis .graph-wrap::after { content:''; position:absolute; inset: auto 16px 9px; height: 7px; color: color-mix(in srgb, var(--gc) 42%, transparent); background: conic-gradient(from 270deg at 2px 7px, currentColor 0 25%, transparent 0) 0 0 / 12px 7px, linear-gradient(currentColor 0 2px, transparent 2px) 0 0 / 100% 7px no-repeat; }
  [data-gm=g1] .gm-vis .nline .nl-pt.gm-c { stroke: var(--gcd); } [data-gm=g1] .gm-vis .nline .g-pl { fill: var(--gcd); }
  [data-theme=dark] [data-gm=g1] .gm-vis .nline .nl-pt.gm-c { stroke: var(--gc); } [data-theme=dark] [data-gm=g1] .gm-vis .nline .g-pl { fill: var(--gcl); }
  [data-gm=g1] .gm-vis .nline .nl-pt.ok, [data-gm=g1] .gm-vis .nline .nl-pt.bad { transform-box: fill-box; transform-origin: 50% 100%; }
  [data-gm=g1] .gm-vis .nline .nl-pt.ok { animation: gm-drop .6s var(--e-spring2) both; } [data-gm=g1] .gm-vis .nline .nl-pt.bad { animation: gm-wob .4s ease both; }
  [data-gm=g1] .gm-opt { min-height: 66px; border-radius: 18px; }
  [data-gm=g1] .gm-opt b { width: 38px; height: 38px; border-radius: 50%; display:grid; place-items:center; background: color-mix(in srgb, var(--gc) 14%, var(--surface)); color: var(--gcx); box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--gc) 28%, transparent); }
  [data-theme=dark] [data-gm=g1] .gm-opt b { color: var(--gcl); }
  [data-gm=g1] .gm-opt.ok b { background: var(--ok); color:#fff; } [data-gm=g1] .gm-opt.bad b { background: var(--bad); color:#fff; }
  [data-gm=g1] .gm-opt.ok { animation: gm-hop .5s var(--e-spring2); } [data-gm=g1] .gm-opt.bad { animation: gm-slide .4s ease; }
  /* G2 · equation balance: a workshop pegboard, brass scale, options are weights with handles */
  [data-gm=g2] .gm-vis .graph-wrap { overflow:hidden; padding-bottom: 0; border-color: color-mix(in srgb, var(--gc) 26%, var(--line)); background-color: var(--surface); background-image: radial-gradient(circle, color-mix(in srgb, var(--gc) 16%, transparent) 0 1.4px, transparent 1.9px); background-size: 14px 14px; }
  [data-gm=g2] .gm-vis .graph-wrap::after { content:''; position:absolute; inset: auto 0 0; height: 11px; background: linear-gradient(180deg, color-mix(in srgb, var(--gcd) 20%, var(--surface-2)), color-mix(in srgb, var(--gcd) 34%, var(--surface-2))); }
  .gm-bal { position:relative; z-index:1; width: 100%; height: auto; overflow: visible; }
  .gm-bal .beam { transition: transform var(--d-xl) var(--e-spring); transform-origin: 160px 58px; transform-box: view-box; }
  .gm-bal .post { fill: url(#ah-slate); } .gm-bal .foot, .gm-bal .bm { fill: url(#av-brass); } .gm-bal .piv { fill: url(#ar-brass); }
  .gm-bal .str { stroke: var(--ink-3); }
  .gm-bal .pan { fill: url(#av-brass); } .gm-bal .pan.ok { fill: var(--ok-cont); stroke: var(--ok); stroke-width: 1.5; }
  .gm-bal text { font: italic 600 21px var(--f-math); fill: var(--math-ink); }
  .gm-bal text.v { font: 600 15px var(--f-latin); font-style: normal; fill: var(--ink-2); }
  [data-gm=g2] .gm-opts { row-gap: var(--s4); padding-top: 8px; }
  [data-gm=g2] .gm-opt { border-radius: 12px 12px 16px 16px; background: linear-gradient(180deg, var(--surface), color-mix(in srgb, var(--gc) 7%, var(--surface))); }
  [data-gm=g2] .gm-opt::before { content:''; position:absolute; top: -9px; left: 50%; width: 26px; height: 12px; margin-left: -13px; border: 3px solid var(--line-2); border-bottom: 0; border-radius: 12px 12px 0 0; }
  [data-gm=g2] .gm-opt.ok::before { border-color: var(--ok); } [data-gm=g2] .gm-opt.bad::before { border-color: var(--bad); }
  [data-gm=g2] .gm-opt.ok { animation: gm-thud .5s var(--e-spring2); } [data-gm=g2] .gm-opt.bad { animation: gm-tip .5s ease; }
  /* G3 · fraction ship: a rolling sea, a clay boat, gates on striped buoy ropes */
  .gm-lane { position:relative; height: 104px; border-radius: var(--r-md); overflow:hidden; background: linear-gradient(180deg, color-mix(in srgb, var(--gcl, var(--pri)) 34%, var(--surface)) 0%, color-mix(in srgb, var(--gc, var(--pri)) 34%, var(--surface)) 100%); box-shadow: inset 0 -12px 20px -14px var(--gcd, var(--pri)); }
  .gm-lane::before, .gm-lane::after { content:''; position:absolute; inset: 44% 0 0; color: color-mix(in srgb, var(--surface) 62%, transparent); background: radial-gradient(circle at 50% 100%, transparent 0 7px, currentColor 7.5px 9px, transparent 9.5px) 0 0 / 22px 11px; animation: gm-flow 3s linear infinite; opacity: .8; }
  .gm-lane::after { inset: 72% 0 0; background-size: 30px 14px; opacity: .6; animation: gm-flow2 4s linear infinite reverse; }
  @keyframes gm-flow { to { background-position-x: 66px; } } @keyframes gm-flow2 { to { background-position-x: 60px; } }
  .gm-boat { position:absolute; left: 50%; bottom: 10px; width: 66px; margin-left: -33px; transition: transform var(--d-xl) var(--e-dec); z-index: 1; animation: breathe 2.6s var(--e-std) infinite; }
  .gm-gates .gm-opt { min-height: 96px; flex-direction:column; }
  .gm-gates .gm-opt:nth-child(3) { grid-column: 1 / -1; min-height: 52px; flex-direction:row; }
  .gm-gates .gm-opt .post { width: 72%; height: 8px; border-radius: 4px; background: repeating-linear-gradient(90deg, var(--gc2, var(--acc)) 0 9px, var(--surface-2) 9px 14px); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .12); }
  [data-gm=g3] .gm-opt.ok { animation: gm-bob .7s ease; } [data-gm=g3] .gm-opt.bad { animation: gm-rock .5s ease; }
  /* G5 · construction puzzles: drafting paper, protractor tags, the asked arc draws itself in */
  [data-gm=g5] .gm-vis .graph-wrap { border-color: color-mix(in srgb, var(--gc) 34%, var(--line)); background-color: color-mix(in srgb, var(--gcl) 12%, var(--surface)); background-image: linear-gradient(color-mix(in srgb, var(--gcd) 9%, transparent) 1px, transparent 1px), linear-gradient(90deg, color-mix(in srgb, var(--gcd) 9%, transparent) 1px, transparent 1px); background-size: 14px 14px; }
  [data-theme=dark] [data-gm=g5] .gm-vis .graph-wrap { background-color: color-mix(in srgb, var(--gc) 6%, var(--surface)); }
  .gm-geo { width: 100%; height: auto; max-height: 200px; overflow: visible; }
  .gm-geo .s { fill: none; stroke: var(--math-ink); stroke-width: 2.4; stroke-linejoin: round; }
  .gm-geo .f { fill: color-mix(in srgb, var(--gc, var(--pri)) 16%, transparent); }
  .gm-geo .a { fill: none; stroke: var(--gcd, var(--pri)); stroke-width: 1.8; }
  [data-theme=dark] .gm-geo .a { stroke: var(--gc, var(--pri)); }
  .gm-geo .q { fill: none; stroke: var(--acc); stroke-width: 2.2; }
  .gm-geo text { font: 600 15px var(--f-latin); fill: var(--math-ink); }
  .gm-geo text.qt { fill: var(--acc); font-weight: 700; }
  .gm-geo .tk { stroke: var(--math-ink); stroke-width: 2; }
  .gm-geo .pt { fill: var(--math-ink); }
  [data-gmr=ok] .gm-geo .q { stroke: var(--ok); stroke-width: 3; animation: gm-arc .7s var(--e-dec) both; } [data-gmr=ok] .gm-geo text.qt { fill: var(--ok); }
  [data-gmr=bad] .gm-geo .q { animation: gm-blink .5s ease 2; }
  [data-gm=g5] .gm-opt::before { content:''; flex:none; width: 16px; height: 8px; margin-top: 4px; border: 2px solid color-mix(in srgb, var(--gc) 70%, var(--ink-3)); border-bottom: 0; border-radius: 8px 8px 0 0; }
  [data-gm=g5] .gm-opt.ok::before { border-color: var(--ok); } [data-gm=g5] .gm-opt.bad::before { border-color: var(--bad); }
  [data-gm=g5] .gm-opt.ok { animation: gm-snap .5s var(--e-spring2); }
  /* G6 · mental sprint: a scoreboard, a gold lane that freezes when you answer, slanted speed keys */
  [data-gm=g6] .gm-vis .card { overflow:hidden; border-color: color-mix(in srgb, var(--gc) 26%, var(--line)); background-color: var(--surface); background-image: repeating-linear-gradient(-62deg, transparent 0 12px, color-mix(in srgb, var(--gc) 10%, transparent) 12px 14px); background-size: 36% 100%; background-repeat: no-repeat; background-position: 100% 0; }
  [dir=rtl] [data-gm=g6] .gm-vis .card { background-position: 0 0; }
  [data-gm=g6] .gm-vis .card::before { content:''; position:absolute; inset: 0 0 auto; height: 4px; background: linear-gradient(90deg, var(--gc), var(--gc2)); }
  .gm-soft { height: 10px; border-radius: 5px; overflow:hidden; margin-top: var(--s3); background: repeating-linear-gradient(90deg, var(--surface-2) 0 14px, var(--surface-3) 14px 16px); box-shadow: inset 0 1px 2px rgb(0 0 0 / .08); }
  .gm-soft i { display:block; height:100%; border-radius: 5px; background: linear-gradient(90deg, color-mix(in srgb, var(--gold) 70%, #fff), var(--gold)); box-shadow: 0 0 10px color-mix(in srgb, var(--gold) 45%, transparent); transform-origin: left; animation: gm-shrink 6s linear forwards; }
  [dir=rtl] .gm-soft i { transform-origin: right; background: linear-gradient(270deg, color-mix(in srgb, var(--gold) 70%, #fff), var(--gold)); }
  [data-gmr] .gm-soft i { animation-play-state: paused; }
  @keyframes gm-shrink { to { transform: scaleX(0); } }
  .gm-soft-l { display:flex; justify-content:space-between; font-size: var(--t-micro); color: var(--ink-3); margin-top: 4px; font-weight:600; }
  [data-gm=g6] .gm-opt { overflow:hidden; border-radius: 18px 7px 18px 7px; }
  [data-gm=g6] .gm-opt::before { content:''; position:absolute; inset-block: 14px; inset-inline-start: 9px; width: 11px; border-radius: 2px; background: repeating-linear-gradient(-62deg, transparent 0 3px, color-mix(in srgb, var(--gc) 38%, transparent) 3px 5px); }
  [data-gm=g6] .gm-opt.ok { animation: gm-dash .45s var(--e-dec); } [data-gm=g6] .gm-opt.bad { animation: gm-stut .36s linear; }
  /* G10 · number chain: links joined by rings, the missing link snaps in */
  .gm-seq { display:flex; flex-wrap:wrap; justify-content:center; align-items:center; gap: 6px; direction: ltr; }
  .gm-seq > span { position:relative; min-width: 42px; height: 46px; border-radius: 23px; padding: 0 8px; display:grid; place-items:center; background: var(--surface); border: 3px solid color-mix(in srgb, var(--gc, var(--pri)) 55%, var(--line)); box-shadow: inset 0 -3px 0 color-mix(in srgb, var(--gc, var(--pri)) 14%, transparent), 0 6px 12px -8px var(--gcd, var(--pri)); animation: fade-up var(--d-md) var(--e-dec) both; }
  .gm-seq > span + span::before { content:''; position:absolute; right: 100%; top: 50%; width: 14px; height: 8px; margin: -4px -4px 0 0; border: 2.5px solid color-mix(in srgb, var(--gc, var(--pri)) 55%, var(--line)); border-radius: 5px; }
  .gm-seq > span:nth-child(2) { animation-delay: 60ms } .gm-seq > span:nth-child(3) { animation-delay: 120ms } .gm-seq > span:nth-child(4) { animation-delay: 180ms } .gm-seq > span:nth-child(5) { animation-delay: 240ms } .gm-seq > span:nth-child(6) { animation-delay: 300ms }
  .gm-seq > span .m { font-size: 1.25rem; }
  .gm-seq > span.q { background: var(--acc-cont); border: 3px dashed var(--acc); color: var(--on-acc-cont); font: 700 1.25rem var(--f-latin); box-shadow:none; }
  .gm-seq > span.q::before { border-color: var(--acc); }
  .gm-seq > span.q.ok { background: var(--ok-cont); border: 3px solid var(--ok); animation: gm-link .55s var(--e-spring2) both; }
  .gm-seq > span.q.ok::before { border-color: var(--ok); }
  [data-gm=g10] .gm-opt { border-radius: 999px; }
  [data-gm=g10] .gm-opt.ok { animation: gm-link .55s var(--e-spring2); } [data-gm=g10] .gm-opt.bad { animation: gm-jig .45s ease; }
  /* G7 · derivative maze: rooms on a corridor, plum doors that swing open onto light */
  .gm-rooms { display:flex; align-items:center; justify-content:center; gap: 0; direction: inherit; margin-bottom: var(--s3); }
  .gm-rooms svg { width: 32px; height: 32px; flex:none; }
  .gm-rooms .r { fill: var(--surface-2); stroke: var(--line-2); stroke-width: 6; }
  .gm-rooms .r.done { fill: var(--ok-cont); stroke: var(--ok); } .gm-rooms .r.miss { fill: var(--acc-cont); stroke: var(--acc); } .gm-rooms .r.now { fill: var(--gc, var(--pri)); stroke: var(--gc, var(--pri)); }
  .gm-rooms i { width: 12px; height: 4px; border-radius: 2px; background: var(--line-2); flex:none; }
  [data-gm=g7] .gm-vis > .mb { background: var(--surface); border: 1px solid color-mix(in srgb, var(--gc) 26%, var(--line)); border-radius: var(--r-md); box-shadow: var(--hl), var(--e1); padding: var(--s3); }
  .gm-opt .door { position:relative; width: 40px; height: 50px; flex:none; display:grid; place-items:center; border-radius: 20px 20px 5px 5px; color: #fff; background: radial-gradient(circle at 50% 76%, color-mix(in srgb, var(--gold) 30%, #fff), var(--gold)); box-shadow: inset 0 0 0 3px color-mix(in srgb, var(--gcx, var(--ink)) 75%, transparent); perspective: 140px; }
  .gm-opt .door::after { content:''; position:absolute; inset: 3px; border-radius: 17px 17px 3px 3px; background: linear-gradient(170deg, var(--gc, var(--pri)), var(--gcd, var(--pri-2))); box-shadow: inset 0 -3px 0 rgb(0 0 0 / .18), inset 0 1px 0 rgb(255 255 255 / .25); transform-origin: 0 50%; transition: transform .6s var(--e-dec); }
  .gm-opt .door .ico { position:relative; z-index:1; transition: opacity var(--d-sm); }
  .gm-opt.ok .door::after { transform: rotateY(-72deg); } .gm-opt.ok .door .ico { opacity: 0; }
  .gm-opt.bad .door { animation: gm-rattle .3s linear 2; }
  .gm-doors .gm-opt { justify-content:flex-start; padding-inline: var(--s3); min-height: 72px; }
  .gm-doors .gm-opt .m { margin-inline-start: auto; margin-inline-end: auto; }
  /* G9 · graph match: graph-paper cards, the matching card lifts with a check */
  .gm-plots .gm-opt { padding: 6px; min-height: 0; overflow:hidden; background-color: var(--surface); background-image: linear-gradient(color-mix(in srgb, var(--gc, var(--pri)) 7%, transparent) 1px, transparent 1px), linear-gradient(90deg, color-mix(in srgb, var(--gc, var(--pri)) 7%, transparent) 1px, transparent 1px); background-size: 12px 12px; }
  .gm-plots .gm-opt svg { pointer-events:none; overflow:hidden; width:100%; height:auto; display:block; }
  [data-gm=g9] .gm-plots .g-curve { stroke: var(--gcd); } [data-theme=dark] [data-gm=g9] .gm-plots .g-curve { stroke: var(--gc); }
  .gm-plots .gm-opt.ok::after { content:''; position:absolute; top: 8px; inset-inline-end: 8px; width: 24px; height: 24px; border-radius: 50%; background: var(--ok); box-shadow: 0 4px 8px -4px var(--ok); }
  .gm-plots .gm-opt.ok::before { content:''; position:absolute; z-index:1; top: 15px; inset-inline-end: 15px; width: 9px; height: 5px; border: solid #fff; border-width: 0 0 2.4px 2.4px; transform: rotate(-45deg); }
  [data-gm=g9] .gm-opt.ok { animation: gm-lift .55s var(--e-spring2); }
  /* G4 · function chase: a radar card, a pinging target point, a dashed y = k line */
  [data-gm=g4] .gm-vis.graph-wrap { border-color: color-mix(in srgb, var(--gc) 26%, var(--line)); background-image: repeating-radial-gradient(circle at 50% 46%, transparent 0 26px, color-mix(in srgb, var(--gc) 7%, transparent) 26px 27px); }
  [data-gm=g4] .graph .g-line { stroke: var(--gc2); stroke-width: 2; stroke-dasharray: 6 5; }
  [data-gm=g4] .graph .g-pt.drag { fill: var(--gc); stroke: var(--gc); stroke-opacity: .5; animation: gm-ping 1.8s ease-out infinite; }
  [data-gm=g4] .graph .g-pt.solid { fill: var(--ok); stroke: var(--ok); animation: gm-caught .6s var(--e-spring2) both; }
  [data-gm=g4] .graph .g-pt.acc { fill: var(--gc2); stroke: var(--gc2); }
  .gm-chase-ctl { display:flex; align-items:center; justify-content:center; gap: var(--s4); margin-top: var(--s3); direction: ltr; }
  .gm-vis[data-g] svg { overflow: hidden; }
  .gm-chase-ctl .xv { min-width: 110px; text-align:center; padding: 6px 12px; border-radius: 16px; background: var(--surface); border: 1px solid color-mix(in srgb, var(--gc, var(--pri)) 26%, var(--line)); box-shadow: var(--hl), var(--e1); }
  .gm-chase-ctl .xv b { display:block; font: 600 1.4rem var(--f-math); font-style: italic; direction: ltr; }
  .gm-chase-ctl .xv small { font-size: var(--t-micro); color: var(--ink-3); }
  .gm-chase-ctl .ibtn { width: 56px; height: 56px; }
  [data-gm=g4] .gm-chase-ctl .ibtn.filled { background: color-mix(in srgb, var(--gc) 14%, var(--surface)); color: var(--gcd); box-shadow: inset 0 -2px 0 color-mix(in srgb, var(--gc) 24%, transparent); }
  [data-theme=dark] [data-gm=g4] .gm-chase-ctl .ibtn.filled { color: var(--gcl); }
  /* feedback sheet: the app's ok/retry colours, rimmed in the game's material */
  .gm-fb { position:absolute; inset: auto 0 0 0; z-index: 30; padding: var(--s4) var(--gutter) calc(var(--inset-bottom) + var(--s4)); border-radius: var(--r-lg) var(--r-lg) 0 0; animation: rise var(--d-lg) var(--e-dec) both; box-shadow: var(--e3); border-top: 3px solid var(--gc, transparent); }
  .gm-fb.ok { background: var(--ok-cont); color: var(--on-ok-cont); } .gm-fb.bad { background: var(--acc-cont); color: var(--on-acc-cont); }
  .gm-fb .h { display:flex; align-items:center; gap: var(--s3); }
  .gm-fb .h b { font: 600 var(--t-h2)/1.3 var(--f-display); flex:1; }
  .gm-fb .h .pts { font: 700 var(--t-label-s) var(--f-latin); display:inline-flex; align-items:center; gap:4px; padding: 3px 10px 3px 8px; border-radius: var(--r-full); color:#fff; background: linear-gradient(160deg, var(--gc, var(--ok)), var(--gcd, var(--ok))); box-shadow: inset 0 -2px 0 rgb(0 0 0 / .14); }
  [data-stage=bac] .gm-fb .h .pts { color: inherit; background: color-mix(in srgb, var(--gc) 18%, var(--surface)); box-shadow:none; }
  .gm-fb .who { width: 46px; height: 46px; border-radius: 50%; background: rgb(255 255 255 / .55); display:grid; place-items:end center; overflow:hidden; flex:none; animation: pop var(--d-md) var(--e-spring2) both; }
  [data-theme=dark] .gm-fb .who { background: rgb(255 255 255 / .08); }
  .gm-fb .gm-emb { width: 34px; height: 34px; } .gm-fb .gm-emb .ico { width: 17px; height: 17px; }
  .gm-fb p { font-size: var(--t-body-s); line-height: 1.6; margin-top: var(--s2); }
  .gm-fb p .m { color: inherit; }
  .gm-fb .btn { margin-top: var(--s3); }

  /* ── result: the game's cover as a stage, the character, a medal by score, counters that count ── */
  .gm-rs { width: 100%; max-width: 360px; height: 196px; margin: 0 auto; border-radius: var(--r-xl); display:grid; place-items:end center; box-shadow: 0 22px 40px -26px var(--gcx), inset 0 1px 0 rgb(255 255 255 / .3); }
  [data-stage=bac] .gm-rs { height: 168px; border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .gm-rs .rays { position:absolute; left: 50%; top: 58%; width: 380px; height: 380px; margin: -190px 0 0 -190px; border-radius:50%; z-index:-1; background: repeating-conic-gradient(from 0deg, rgb(255 255 255 / .2) 0 9deg, transparent 9deg 22deg); -webkit-mask: radial-gradient(closest-side, #000 18%, transparent 72%); mask: radial-gradient(closest-side, #000 18%, transparent 72%); animation: spin 40s linear infinite; }
  [data-theme=dark] .gm-rs .rays { background: repeating-conic-gradient(from 0deg, rgb(255 255 255 / .07) 0 9deg, transparent 9deg 22deg); }
  [data-stage=bac] .gm-rs .rays { background: repeating-conic-gradient(from 0deg, color-mix(in srgb, var(--gc) 12%, transparent) 0 9deg, transparent 9deg 22deg); animation: none; }
  .gm-rs .who { position:relative; display:block; animation: fade-up var(--d-xl) var(--e-dec) both; }
  .gm-rs .piece { position:absolute; top: 10px; inset-inline-end: 14px; z-index:2; animation: gm-in .8s var(--e-spring2) .25s both; filter: drop-shadow(0 8px 12px rgb(0 0 0 / .2)); }
  @keyframes gm-in { 0% { transform: scale(.3) rotate(-18deg); opacity: 0 } 60% { transform: scale(1.1) rotate(4deg); opacity: 1 } 100% { transform: none } }
  .gm-stars { display:flex; gap: 6px; justify-content:center; }
  .gm-stars svg { width: 34px; height: 34px; animation: gm-in .6s var(--e-spring2) both; }
  .gm-stars svg:nth-child(2) { animation-delay: .5s; width: 40px; height: 40px; margin-top: -6px; } .gm-stars svg:nth-child(3) { animation-delay: .65s; }
  .gm-stars svg:nth-child(1) { animation-delay: .35s; }
  .gm-stars .on { fill: var(--gold); } .gm-stars .off { fill: var(--surface-3); }
  .gm-sc { display:flex; align-items:center; gap: var(--s4); width: 100%; text-align:start; }
  .gm-sc .ring:not(.gold) .val { stroke: var(--gc); }
  .gm-sc .ring .in b { font: 600 1.6rem/1 var(--f-display); }
  .gm-sc .ls { flex:1; min-width:0; display:flex; flex-direction:column; gap: 8px; }
  .gm-sc .ls div { display:flex; align-items:center; gap: 8px; font-size: var(--t-label-s); color: var(--ink-2); }
  .gm-sc .ls b { font: 600 var(--t-h3, 1.0625rem)/1 var(--f-display); color: var(--ink); font-variant-numeric: tabular-nums; min-width: 2.2em; }
  .gm-sc .ls .ico { width: 20px; height: 20px; }

  /* ── micro-motion vocabulary: each game answers in its own physics ── */
  @keyframes gm-rise { from { transform: translateY(14px) scale(.96); opacity: 0 } to { transform: none; opacity: 1 } }
  @keyframes gm-pts { 0% { transform: scale(1) } 40% { transform: scale(1.12) } 100% { transform: scale(1) } }
  @keyframes gm-hop { 0% { transform: none } 35% { transform: translateY(-7px) } 65% { transform: translateY(1px) } 100% { transform: none } }
  @keyframes gm-slide { 0%, 100% { transform: none } 25% { transform: translateX(-7px) } 50% { transform: translateX(5px) } 75% { transform: translateX(-2px) } }
  @keyframes gm-thud { 0% { transform: translateY(-6px) } 45% { transform: translateY(1px) scale(1.04, .92) } 75% { transform: scale(.98, 1.03) } 100% { transform: none } }
  @keyframes gm-tip { 0%, 100% { transform: none } 30% { transform: rotate(-3deg) } 65% { transform: rotate(2deg) } }
  @keyframes gm-bob { 0%, 100% { transform: none } 30% { transform: translateY(-5px) rotate(-1deg) } 65% { transform: translateY(2px) rotate(1deg) } }
  @keyframes gm-rock { 0%, 100% { transform: none } 25% { transform: rotate(-3.5deg) } 60% { transform: rotate(3deg) } 85% { transform: rotate(-1deg) } }
  @keyframes gm-snap { 0% { transform: rotate(-8deg) scale(.94) } 60% { transform: rotate(2deg) scale(1.03) } 100% { transform: none } }
  @keyframes gm-dash { 0% { transform: none } 30% { transform: translateX(10px) skewX(-8deg) } 60% { transform: translateX(-3px) } 100% { transform: none } }
  @keyframes gm-stut { 0%, 100% { transform: none } 25% { transform: translateX(-4px) } 50% { transform: translateX(4px) } 75% { transform: translateX(-2px) } }
  @keyframes gm-link { 0% { transform: scale(1.22, .82) } 55% { transform: scale(.95, 1.06) } 100% { transform: none } }
  @keyframes gm-jig { 0%, 100% { transform: none } 25% { transform: rotate(-4deg) } 50% { transform: rotate(4deg) } 75% { transform: rotate(-2deg) } }
  @keyframes gm-rattle { 0%, 100% { transform: none } 25% { transform: translateX(-2px) rotate(-2deg) } 75% { transform: translateX(2px) rotate(2deg) } }
  @keyframes gm-lift { 0%, 100% { transform: none } 40% { transform: translateY(-6px) } }
  @keyframes gm-drop { 0% { transform: translateY(-18px) scale(.6); opacity: 0 } 60% { transform: translateY(2px) scale(1.15); opacity: 1 } 100% { transform: none } }
  @keyframes gm-wob { 0%, 100% { transform: none } 30% { transform: translateX(-3px) } 60% { transform: translateX(3px) } }
  @keyframes gm-arc { from { stroke-dasharray: 0 240 } to { stroke-dasharray: 240 0 } }
  @keyframes gm-blink { 0%, 100% { opacity: 1 } 50% { opacity: .3 } }
  @keyframes gm-ping { 0% { stroke-width: 3; stroke-opacity: .6 } 100% { stroke-width: 18; stroke-opacity: 0 } }
  @keyframes gm-caught { 0% { stroke-width: 18; stroke-opacity: .4 } 100% { stroke-width: 2.4; stroke-opacity: 1 } }
  [data-motion=reduced] .gm-play *, [data-motion=reduced] .gm-play *::before, [data-motion=reduced] .gm-play *::after, [data-motion=reduced] .gm-feat *, [data-motion=reduced] .gm-card * { animation: none !important; transition-duration: 0s !important; }
  [data-motion=reduced] .gm-play .gm-soft i { animation: gm-shrink 6s linear forwards !important; }
  [data-motion=reduced] .gm-play[data-gmr] .gm-soft i { animation-play-state: paused !important; }
  @media (prefers-reduced-motion: reduce) {
    .gm-play *, .gm-play *::before, .gm-play *::after, .gm-feat *, .gm-card * { animation: none !important; transition-duration: 0s !important; }
    .gm-play .gm-soft i { animation: gm-shrink 6s linear forwards !important; } .gm-play[data-gmr] .gm-soft i { animation-play-state: paused !important; }
  }
  ` + Object.keys(PAT).map((g) => `.gm-mo-${g} { background: ${PAT[g].join(', ')}; }`).join('\n'));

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
  const iso = (s) => (EM.st.lang !== 'ar' || /</.test(s) ? s : s.replace(/[^؀-ۿ،:]+/g, (run) => { const m = run.match(/^(\s*)(.*?)([\s.]*)$/); return m && /[0-9A-Za-z]/.test(m[2]) ? `${m[1]}<span dir="ltr" style="unicode-bidi:isolate">${m[2]}</span>${m[3]}` : run; }));
  const goFor = (g) => (GAMES[g].go ? { go: GAMES[g].go } : { go: 'game-intro', p: { g } });

  /* ═══════════ identity ═══════════ */
  // material (art palette) + an accent material per game; illustrations stay as a fallback when the art engine is absent
  const GC = { g1: 'sky', g2: 'coral', g3: 'indigo', g5: 'saffron', g6: 'rose', g10: 'jade', g4: 'coral', g7: 'plum', g9: 'sky', g8: 'indigo' };
  const GC2 = { g1: 'coral', g2: 'jade', g3: 'saffron', g5: 'indigo', g6: 'saffron', g10: 'saffron', g4: 'saffron', g7: 'saffron', g9: 'coral', g8: 'coral' };
  const GILL = { g1: 'rocket', g2: 'algebra', g3: 'fractions', g5: 'geoset', g6: 'lightbulb', g10: 'sequence', g4: 'target', g7: 'derivative', g9: 'function', g8: 'magnifier' };
  const ROUNDS_N = { g1: 6, g2: 6, g3: 6, g5: 5, g6: 8, g10: 6, g4: 5, g7: 6, g9: 5 };
  const MAXP = (g) => ROUNDS_N[g] * (g === 'g6' ? 15 : 10);
  const medalTier = (g) => { const b = best(g); if (GAMES[g].go || !ROUNDS_N[g] || !b) return 0; const r = b / MAXP(g); return r >= 0.9 ? 3 : r >= 0.7 ? 2 : 1; };
  const MEDAL = [A('ميدالية برونزية', 'Bronze medal'), A('ميدالية فضية', 'Silver medal'), A('ميدالية ذهبية', 'Gold medal')];
  const gv = (g) => { const PP = (window.EMA && EMA.P) || {}; const p = PP[GC[g]] || ['#B5E2FF', '#5BB4F0', '#2E7FC0', '#1D5A8C'], q = PP[GC2[g]] || p; return `--gc:${p[1]};--gcl:${p[0]};--gcd:${p[2]};--gcx:${p[3]};--gc2:${q[1]};--gc2d:${q[2]}`; };
  const ILL = (name, o = {}, fb = '') => (window.EMA && EMA.I && EMA.I[name] ? EMA.ill(name, o) : fb);
  const gart = (g, size, fbSize = 's32', inv) => ILL(GILL[g], { size }, art(g, fbSize, inv));
  const tint = (root, g) => { if (root && g) { root.style.cssText += ';' + gv(g); root.dataset.gm = g; } };
  const mo = (g) => `<i class="gm-mo gm-mo-${g}" aria-hidden="true"></i>`;

  /* ═══════════ art kit (the art.js school: key light top-left, deep-tone extrusion, contact shadows, no outlines) ═══════════ */
  const HAS = () => !!(window.EMA && EMA.P && EMA.svg && EMA.f && EMA.shadow);
  const q1 = (v) => Math.round(v * 10) / 10;
  const pc = (m, i) => EMA.P[m][i];
  const fl = (m, k) => EMA.f(m, k);
  const INK = '#2A323A', WH = '#fff', CUR = 'currentColor';
  const MF = `font-family="'STIX Math','STIX Two Math','Cambria Math',serif"`;
  const IT = ' font-style="italic"';
  const op = (o) => ` opacity="${o}"`;
  const dash = (a) => ` stroke-dasharray="${a}"`;
  const R = (x, y, w, h, r, f, ex = '') => `<rect x="${q1(x)}" y="${q1(y)}" width="${q1(w)}" height="${q1(h)}" rx="${q1(r)}" fill="${f}"${ex}/>`;
  const C = (x, y, r, f, ex = '') => `<circle cx="${q1(x)}" cy="${q1(y)}" r="${q1(r)}" fill="${f}"${ex}/>`;
  const E = (x, y, rx, ry, f, ex = '') => `<ellipse cx="${q1(x)}" cy="${q1(y)}" rx="${q1(rx)}" ry="${q1(ry)}" fill="${f}"${ex}/>`;
  const Pa = (d, f, ex = '') => `<path d="${d}" fill="${f}"${ex}/>`;
  const Ln = (d, s, w = 2, ex = '') => `<path d="${d}" fill="none" stroke="${s}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"${ex}/>`;
  const Tx = (x, y, s, f, fs, ex = '') => `<text x="${q1(x)}" y="${q1(y)}" ${MF} font-size="${q1(fs)}" fill="${f}" text-anchor="middle"${ex}>${s}</text>`;
  const Gc = (cls, b) => `<g class="${cls}">${b}</g>`;
  const rot = (a, x, y, b) => `<g transform="rotate(${q1(a)} ${q1(x)} ${q1(y)})">${b}</g>`;
  const mv = (x, y, b) => `<g transform="translate(${q1(x)} ${q1(y)})">${b}</g>`;
  const sh = (x, y, rx, ry, k = 1) => EMA.shadow(x, y, rx, ry, k);
  const hiE = (x, y, rx, ry, a = -35, o = 0.5) => E(x, y, rx, ry, WH, ` transform="rotate(${a} ${q1(x)} ${q1(y)})"` + op(o));
  const hiC = (x, y, w, h, o = 0.45) => R(x, y, w, h, h / 2, WH, op(o));
  const ball = (x, y, r, m, o = 0.55) => C(x, y, r, fl(m)) + hiE(x - r * 0.34, y - r * 0.42, r * 0.34, r * 0.19, -35, o);
  const slab = (x, y, w, h, m, d = 4, r = 7, k = 'd') => R(x + d * 0.7, y + d, w, h, r, pc(m, 3)) + R(x, y, w, h, r, fl(m, k));
  const tile = (x, y, s, m, inner = '') => slab(x, y, s, s, m, s * 0.13, s * 0.27) + hiC(x + s * 0.2, y + s * 0.1, s * 0.38, s * 0.1) + inner;
  const tileT = (x, y, s, m, tx, col = WH, fs = s * 0.55, ex = '') => tile(x, y, s, m, Tx(x + s / 2, y + s / 2 + fs * 0.34, tx, col, fs, ex));
  const fracT = (x, y, s, m, a, b, col = WH) => { const fs = s * 0.36; return tile(x, y, s, m, Tx(x + s / 2, y + s * 0.44, a, col, fs) + R(x + s * 0.3, y + s * 0.5, s * 0.4, Math.max(1.2, s * 0.05), 0.6, col) + Tx(x + s / 2, y + s * 0.87, b, col, fs)); };
  const spk = (x, y, s, f, cls = 'tw') => { const q = s * 0.17; return `<path class="${cls}" d="M${q1(x)} ${q1(y - s)}Q${q1(x + q)} ${q1(y - q)} ${q1(x + s)} ${q1(y)}Q${q1(x + q)} ${q1(y + q)} ${q1(x)} ${q1(y + s)}Q${q1(x - q)} ${q1(y + q)} ${q1(x - s)} ${q1(y)}Q${q1(x - q)} ${q1(y - q)} ${q1(x)} ${q1(y - s)}Z" fill="${f}"/>`; };
  const crv = (d, m, w = 3.4) => Ln(d, pc(m, 3), w, ' transform="translate(.8 1.3)"') + Ln(d, pc(m, 1), w);
  const head = (x, y, ang, s, f, ex = '') => { const a = (ang * Math.PI) / 180, ux = Math.cos(a), uy = Math.sin(a), bx = x - ux * s, by = y - uy * s, w = s * 0.58; return Pa(`M${q1(x)} ${q1(y)}L${q1(bx - uy * w)} ${q1(by + ux * w)}L${q1(bx + uy * w)} ${q1(by - ux * w)}Z`, f, ex); };
  const check = (x, y, s, col = WH, w = 2) => Ln(`M${q1(x - s)} ${q1(y)}l${q1(s * 0.7)} ${q1(s * 0.7)} ${q1(s * 1.3)} ${q1(-s * 1.4)}`, col, w);
  const starD = (x, y, r1, r2) => 'M' + Array.from({ length: 10 }, (_, i) => { const r = i % 2 ? r2 : r1, a = ((-90 + i * 36) * Math.PI) / 180; return `${q1(x + r * Math.cos(a))} ${q1(y + r * Math.sin(a))}`; }).join('L') + 'Z';
  const gear = (x, y, ro, k, sw, m) => { const rm = ro - sw / 2, per = (2 * Math.PI * rm) / k; return C(x + 1.5, y + 2, ro - sw + 1.5, pc(m, 3)) + C(x, y, ro - sw + 1.5, fl(m)) + `<circle cx="${x}" cy="${y}" r="${q1(rm)}" fill="none" stroke="${pc(m, 1)}" stroke-width="${sw}" stroke-dasharray="${q1(per * 0.36)} ${q1(per * 0.64)}"/>` + C(x, y, ro * 0.28, pc(m, 3)); };
  const pin = (x, tip, r, m) => { const cy = tip - r * 2, d = `M${q1(x)} ${q1(tip)}C${q1(x - r * 0.45)} ${q1(tip - r * 0.8)} ${q1(x - r)} ${q1(cy + r * 0.8)} ${q1(x - r)} ${q1(cy)}A${r} ${r} 0 1 1 ${q1(x + r)} ${q1(cy)}C${q1(x + r)} ${q1(cy + r * 0.8)} ${q1(x + r * 0.45)} ${q1(tip - r * 0.8)} ${q1(x)} ${q1(tip)}Z`; return Pa(d, pc(m, 3), ' transform="translate(1.6 2)"') + Pa(d, fl(m)) + C(x, cy, r * 0.4, fl('cream')) + hiE(x - r * 0.48, cy - r * 0.45, r * 0.32, r * 0.17, -40, 0.55); };
  const coin = (x, y, r, m, face, tx, tc, fs) => C(x + r * 0.13, y + r * 0.18, r, pc(m, 3)) + C(x, y, r, fl(m)) + C(x, y, r * 0.72, pc(m, 3), op(0.35)) + C(x + r * 0.03, y + r * 0.04, r * 0.68, fl(face)) + hiE(x - r * 0.45, y - r * 0.52, r * 0.3, r * 0.13, -38, 0.6) + Tx(x, y + fs * 0.34, tx, tc, fs);
  const link = (x1, y1, x2, y2, m, h = 9, w = 3.2) => { const cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, len = Math.hypot(x2 - x1, y2 - y1), a = (Math.atan2(y2 - y1, x2 - x1) * 180) / Math.PI, rc = (s, ex) => `<rect x="${q1(cx - len / 2)}" y="${q1(cy - h / 2)}" width="${q1(len)}" height="${h}" rx="${h / 2}" fill="none" stroke="${s}" stroke-width="${w}"${ex}/>`; return rot(a, cx, cy, rc(pc(m, 3), ' transform="translate(.6 1)"') + rc(pc(m, 1), '')); };

  /* ═══════════ covers: one composed clay scene per game (viewBox 200 × 120, islands, no full-bleed planes) ═══════════ */
  const COVER = {
    g1: () => { // a number line with tick posts, a pin landing at 3/4, a finish flag
      const xs = [28, 60, 92, 124, 156], lab = ['−2', '−1', '0', '1', '2'];
      let flag = R(185, 23, 13.8, 12.6, 1.6, fl('cream', 'v'));
      for (let r = 0; r < 3; r++) for (let c = 0; c < 3; c++) if ((r + c) % 2 === 0) flag += R(185 + c * 4.6, 23 + r * 4.2, 4.6, 4.2, 0.6, INK);
      return sh(94, 103, 86, 5)
        + R(16.5, 80, 158, 18, 9, pc('sky', 3)) + R(14, 76, 158, 18, 9, fl('cream', 'v')) + hiC(24, 77.8, 56, 2.8, 0.6)
        + xs.map((x, i) => R(x - 1.7, 66, 3.4, 14, 1.7, i === 2 ? INK : pc('slate', 2)) + Tx(x, 89.5, lab[i], INK, 9.5)).join('')
        + Ln('M72 42h18M66 50h22M74 58h14', WH, 3.2, op(0.75))
        + sh(116, 77.5, 9, 2.2, 0.9) + Gc('fl', pin(116, 72, 11, 'coral'))
        + sh(183, 84, 8, 2, 0.8) + R(181.5, 22, 3.4, 61, 1.7, fl('slate', 'h')) + flag + ball(183.2, 20.5, 3.2, 'brass')
        + Gc('fl2', fracT(16, 12, 32, 'saffron', '3', '4', INK))
        + spk(150, 30, 5, pc('saffron', 0)) + spk(60, 22, 3.5, WH);
    },
    g2: () => { // a brass balance on a workbench: x-tiles against weights, "=" above the pivot
      const pan = (x) => Pa(`M${x - 19} 72h38a19 9.5 0 0 1-38 0z`, fl('brass', 'v')) + E(x, 72, 19, 2.6, pc('brass', 0));
      return sh(100, 108, 86, 5)
        + slab(16, 95, 168, 10, 'camel', 3, 5, 'v') + hiC(26, 96.4, 60, 2.2, 0.45)
        + slab(80, 86, 40, 9, 'brass', 2.4, 4.5, 'v')
        + R(96, 40, 8, 47, 4, fl('slate', 'h'))
        + Ln('M44 40L26 72M44 40L62 72M156 40L138 72M156 40L174 72', pc('slate', 2), 1.3)
        + R(30.7, 37.4, 140, 7, 3.5, pc('brass', 3)) + R(30, 35, 140, 7, 3.5, fl('brass', 'v')) + hiC(40, 36, 40, 1.8, 0.5)
        + pan(44) + pan(156)
        + tileT(26, 50, 20, 'jade', 'x', WH, 14, IT) + tileT(48, 56, 14, 'coral', '3', WH, 9)
        + tileT(144, 45, 24, 'saffron', '11', INK, 11)
        + ball(100, 38, 6.5, 'brass')
        + Gc('fl', tileT(87, 2, 26, 'cream', '=', pc('coral', 2), 18))
        + Gc('spin', gear(180, 20, 12, 9, 4.2, 'slate')) + spk(24, 22, 4, pc('saffron', 0));
    },
    g3: () => { // a sailboat whose sail is three quarters full, two fraction gates on buoys
      const ex = (y) => q1(76 + ((y - 24) / 56) * 32);
      const bands = [[24, 37], [38.5, 51.5], [53, 66], [67.5, 80]].map(([a, b], i) => Pa(`M76 ${a}H${ex(a)}L${ex(b)} ${b}H76Z`, i ? pc('saffron', i === 1 ? 0 : 1) : fl('cream', 'v'))).join('');
      return sh(104, 110, 90, 4, 0.6)
        + E(104, 98, 92, 13, fl('sky', 'v')) + E(104, 96.5, 84, 9.5, pc('sky', 0), op(0.55))
        + [[150, '2', '3'], [180, '3', '5']].map(([x, a, b]) => R(x - 1.3, 58, 2.6, 34, 1.3, fl('slate', 'h')) + ball(x, 94, 6, 'coral') + R(x - 6, 92.5, 12, 2.4, 1.2, WH, op(0.85)) + Gc('fl2', fracT(x - 12, 32, 24, 'cream', a, b, pc('indigo', 2)))).join('')
        + R(72, 20, 4, 64, 2, fl('camel', 'h')) + Pa('M77 20l11 3.4L77 27z', pc('coral', 1))
        + bands + Pa('M70 30V80H46Z', fl('cream', 'd'))
        + Pa('M36 85H114L102 101H48Z', pc('coral', 3), ' transform="translate(2.5 3)"') + Pa('M36 85H114L102 101H48Z', fl('coral', 'd')) + hiC(46, 86.6, 34, 2.6, 0.5)
        + Pa('M12 98A92 13 0 0 0 196 98Z', fl('sky', 'v'), op(0.96))
        + Ln('M18 101q8-3.5 16 0M28 106q8-3.5 16 0M122 105q8-3.5 16 0', WH, 1.8, op(0.7))
        + spk(30, 26, 4.5, WH) + spk(126, 16, 3.5, pc('saffron', 0));
    },
    g5: () => { // drafting paper: a triangle with an asked angle, a compass drawing an arc, a ruler
      let grid = '';
      for (let y = 36; y <= 92; y += 12) grid += `M30 ${y}H162`;
      for (let x = 42; x <= 156; x += 12) grid += `M${x} 30V98`;
      const legs = 'M150 16L125 85M150 16L168 76';
      return sh(98, 108, 84, 5)
        + rot(-4, 96, 64, slab(22, 24, 148, 78, 'paper', 4, 9) + Ln(grid, pc('sky', 0), 0.8)
          + Pa('M44 90L124 90L104 42Z', pc('indigo', 0), op(0.35)) + Ln('M44 90L124 90L104 42Z', pc('indigo', 1), 2.4)
          + Ln('M60 90A16 16 0 0 0 56.5 80', pc('saffron', 2), 2.2) + Ln('M112 90A12 12 0 0 1 119.4 78.9', pc('saffron', 2), 2.2)
          + Ln('M93.9 50.1A13 13 0 0 0 109 54', pc('coral', 1), 2.4) + Tx(103, 72, '?', pc('coral', 2), 14, ' font-weight="700"')
          + Ln('M168.6 80.5A46 46 0 0 0 146 48', pc('coral', 1), 1.6, dash('3 3.5'))
          + Ln(legs, pc('slate', 3), 4.6, ' transform="translate(.8 1.2)"') + Ln(legs, pc('slate', 1), 4.6) + Ln(legs, pc('slate', 0), 1.3, ' transform="translate(-1 -.6)"' + op(0.7))
          + Ln('M125 85L124 90', INK, 1.6) + Pa('M165.4 74.6l5.4 1.5-2.6 5z', pc('saffron', 1))
          + R(147, 2, 6, 12, 3, fl('brass', 'v')) + ball(150, 16, 5.6, 'brass'))
        + rot(-4, 96, 106, R(42.7, 101.4, 108, 11, 3, pc('saffron', 3)) + R(40, 98, 108, 11, 3, fl('saffron', 'v')) + Ln('M46 99.6H142', pc('saffron', 3), 3.4, dash('0.8 5.2')) + Ln('M46 100.6H142', pc('saffron', 3), 5.4, dash('0.8 23.2')) + hiC(48, 104.6, 44, 2, 0.45))
        + spk(28, 16, 4.5, WH) + spk(186, 36, 3.5, pc('saffron', 0));
    },
    g6: () => { // a stopwatch on a running track, speed streaks, a lightning bolt
      const cx = 100, cy = 54, ha = (125 * Math.PI) / 180;
      let tk = '';
      for (let i = 0; i < 12; i++) { const a = (i * Math.PI) / 6, r2 = i % 3 ? 20.5 : 22; tk += Ln(`M${q1(cx + Math.sin(a) * 18.5)} ${q1(cy - Math.cos(a) * 18.5)}L${q1(cx + Math.sin(a) * r2)} ${q1(cy - Math.cos(a) * r2)}`, pc('slate', 2), i % 3 ? 1.1 : 1.9); }
      const bolt = 'M156 14L142 42h11l-6 24 21-31h-12l7-21z';
      return sh(100, 110, 90, 5, 0.7)
        + E(100, 100, 88, 14, fl('rose', 'v')) + E(100, 99.4, 76, 10.6, 'none', ` stroke="${WH}" stroke-width="1.2"` + dash('5 4') + op(0.75)) + E(100, 99, 62, 7.4, fl('jade', 'v')) + hiE(80, 96.6, 16, 1.6, 0, 0.3)
        + Ln('M22 40h26M14 52h30M24 64h20', WH, 3.4, op(0.75))
        + sh(100, 91, 26, 4)
        + rot(40, cx, cy, R(cx - 3.5, cy - 37, 7, 8, 2.5, fl('slate', 'v')))
        + R(94, 15, 12, 9, 3, fl('slate', 'v')) + R(96.5, 9, 7, 8, 2.5, fl('coral', 'v'))
        + C(cx + 2.5, cy + 3, 30, pc('rose', 3)) + C(cx, cy, 30, fl('rose')) + C(cx, cy, 24, fl('cream')) + hiE(cx - 16, cy - 20, 6, 2.4, -40, 0.6)
        + Pa(`M${cx} ${cy}V${cy - 21}A21 21 0 0 1 ${q1(cx + 21 * Math.sin(ha))} ${q1(cy - 21 * Math.cos(ha))}Z`, pc('saffron', 0), op(0.85))
        + tk + Ln(`M${cx} ${cy}L${q1(cx + 16 * Math.sin(ha))} ${q1(cy - 16 * Math.cos(ha))}`, INK, 2.6) + C(cx, cy, 2.8, INK)
        + Pa(bolt, pc('saffron', 3), ' transform="translate(2 2.6)"') + Pa(bolt, fl('saffron', 'd')) + hiE(150, 27, 3.5, 1.4, -62, 0.5)
        + spk(178, 58, 4.5, WH) + spk(40, 22, 3.5, pc('saffron', 0));
    },
    g10: () => { // a chain of number coins 2 · 6 · 18 and a glowing missing link
      const P = [[32, 74, '2'], [72, 56, '6'], [114, 72, '18'], [158, 52, '?']];
      let s = sh(98, 106, 84, 4.5, 0.8);
      for (let i = 0; i < 3; i++) s += link(P[i][0], P[i][1], P[i + 1][0], P[i + 1][1], i === 2 ? 'saffron' : 'jade', 10, 3.4);
      P.forEach(([x, y, v], i) => { s += i === 3 ? C(x, y, 30, 'url(#a-gold-glow)', op(0.8)) + Gc('fl2', coin(x, y, 18, 'saffron', 'cream', v, pc('saffron', 3), 17)) : coin(x, y, 17, 'jade', 'cream', v, INK, v.length > 1 ? 13 : 15); });
      return s + spk(184, 26, 5, WH) + spk(134, 28, 3.5, pc('saffron', 0)) + spk(22, 40, 3.5, WH);
    },
    g4: () => { // a curve on a card, the line y = k, a target ring on the caught point
      return sh(100, 110, 74, 4.5, 0.8)
        + slab(34, 8, 132, 98, 'paper', 4, 11)
        + Ln('M42 84H158M70 100V16', pc('slate', 1), 1.4) + Ln('M155 81l3 3-3 3M67 19l3-3 3 3', pc('slate', 1), 1.4)
        + Ln('M42 60H158', pc('saffron', 2), 2, dash('4 4'))
        + crv('M46 30Q100 140 154 30', 'indigo', 3.6)
        + C(63.5, 60, 5, 'none', ` stroke="${pc('coral', 1)}" stroke-width="2"` + op(0.55))
        + C(136.5, 60, 15, 'none', ` stroke="${pc('coral', 1)}" stroke-width="1.4"` + op(0.35)) + C(136.5, 60, 10, 'none', ` stroke="${pc('coral', 1)}" stroke-width="1.6"` + op(0.6))
        + ball(136.5, 60, 6, 'coral', 0.6)
        + tileT(160, 48, 24, 'saffron', 'k', INK, 15, IT)
        + spk(22, 22, 4, pc('saffron', 0));
    },
    g7: () => { // a clay maze, a ball halfway along the path, the lit exit door, an f′ tile
      const walls = 'M30 34H170M30 98H170M30 34V56M30 76V98M170 34V48M170 66V98M64 50V98M98 34V80M132 50V98M132 72H152';
      return sh(100, 110, 82, 5)
        + slab(22, 26, 156, 80, 'cream', 4, 10)
        + Ln('M18 66H47V42H81V89H115V42H150V57H186', pc('saffron', 1), 2.4, dash('1 5.5'))
        + Ln(walls, pc('plum', 3), 7, ' transform="translate(1.6 2.4)"') + Ln(walls, pc('plum', 1), 7) + Ln(walls, pc('plum', 0), 1.6, ' transform="translate(-1 -1.2)"' + op(0.55))
        + sh(81, 75, 7, 1.8) + ball(81, 69, 6.5, 'coral')
        + C(186, 57, 14, 'url(#a-gold-glow)', op(0.85)) + Pa('M178 70V56a8 8 0 0 1 16 0v14z', pc('saffron', 3), ' transform="translate(1.5 1.5)"') + Pa('M178 70V56a8 8 0 0 1 16 0v14z', fl('saffron', 'd')) + C(190, 63, 1.3, pc('saffron', 3))
        + Gc('fl', tileT(6, 2, 26, 'plum', 'f′', WH, 15, IT)) + spk(160, 16, 4, pc('saffron', 0));
    },
    g9: () => { // three curve cards fanned, the matching one raised with a check
      const cd = (cx, cy, a, d, m) => rot(a, cx, cy, mv(cx - 28, cy - 34, slab(0, 0, 56, 68, 'paper', 3.5, 9) + Ln('M7 48H49M17 60V8', pc('slate', 0), 1.3) + crv(d, m, 3)));
      return sh(100, 110, 78, 5)
        + cd(56, 68, -12, 'M8 12Q28 86 48 12', 'coral')
        + cd(144, 68, 12, 'M7 34C13 14 21 14 28 34S42 54 49 32', 'plum')
        + cd(100, 58, 0, 'M6 56C26 55 34 46 40 30S46 12 48 7', 'indigo')
        + ball(126, 26, 8.5, 'jade', 0.45) + check(126, 26.5, 3.6, WH, 2.4)
        + Gc('fl', tileT(8, 8, 30, 'sky', 'f', WH, 19, IT)) + spk(186, 20, 4.5, pc('saffron', 0)) + spk(178, 104, 3, WH);
    },
    g8: () => { // a written solution, one coral line, a magnifier over it
      const x = 126, y = 58, r = 24;
      return sh(96, 108, 76, 5)
        + slab(30, 12, 112, 90, 'paper', 4, 10)
        + R(44, 26, 70, 6, 3, pc('slate', 0)) + R(44, 40, 52, 6, 3, pc('slate', 0)) + R(44, 54, 40, 6, 3, pc('slate', 0)) + R(88, 54, 30, 6, 3, pc('coral', 1)) + R(44, 68, 74, 6, 3, pc('slate', 0)) + R(44, 82, 46, 6, 3, pc('slate', 0))
        + rot(45, x, y, R(x + r * 0.86, y - r * 0.27, r * 1.25, r * 0.54, r * 0.27, fl('coral', 'v')) + R(x + r * 0.78, y - r * 0.33, r * 0.34, r * 0.66, 3, fl('brass', 'v')))
        + C(x + 2.5, y + 3.5, r, pc('indigo', 3)) + C(x, y, r, fl('indigo')) + C(x, y, r * 0.76, pc('indigo', 3)) + C(x + 0.6, y + 0.8, r * 0.72, fl('sky'), op(0.92))
        + R(x - 15, y - 4.5, 30, 9, 4.5, pc('coral', 1)) + Ln(`M${x - 14} ${y + 10}q3.5-3 7 0t7 0 7 0 7 0`, pc('coral', 2), 1.8)
        + hiE(x - r * 0.3, y - r * 0.32, r * 0.3, r * 0.13, -40, 0.7) + spk(28, 16, 4.5, pc('saffron', 0));
    },
  };
  const cover = (g, size = 200) => (HAS() && COVER[g] ? EMA.svg('0 0 200 120', COVER[g](), { size, cls: `gm-scene ill${EM.isBac() ? '' : ' anim'}` }) : gart(g, Math.round(size * 0.45), 's32'));

  /* tiny how-to diagrams: three per game, viewBox 64 × 44; neutral ink is currentColor so it themes */
  const AX = Ln('M4 38H60M14 42V4', CUR, 1, op(0.32));
  const MC = 'M6 36Q32 -8 58 36';
  const miniBal = (tilt, a, b, o = {}) => {
    const pan = (x) => Ln(`M${x} 14L${x - 7} 25M${x} 14L${x + 7} 25`, pc('slate', 2), 0.8) + Pa(`M${x - 8} 25h16a8 4 0 0 1-16 0z`, fl('brass', 'v'));
    return sh(32, 41, 15, 2) + R(24, 36, 16, 4, 2, fl('brass', 'v')) + R(30.5, 14, 3, 23, 1.5, fl('slate', 'h'))
      + rot(tilt, 32, 14, R(8, 12, 48, 3.6, 1.8, fl('brass', 'v')) + pan(13) + pan(51) + tileT(7.5, 13, 11, 'jade', a, WH, 8, IT) + tileT(45.5, 13, 11, 'coral', b, WH, 7))
      + ball(32, 13.8, 2.8, 'brass')
      + (o.ok ? ball(56, 6, 5, 'jade', 0.4) + check(56, 6.3, 2.2, WH, 1.5) : '')
      + (o.down ? Ln('M60 26v8', pc('coral', 1), 1.6) + head(60, 38, 90, 3.6, pc('coral', 1)) : '');
  };
  const miniBoat = (x, y) => Pa(`M${x} ${y + 12}h24l-4 6.5H${x + 4}z`, fl('coral', 'd')) + R(x + 11, y, 1.8, 12.5, 0.9, pc('camel', 2)) + Pa(`M${x + 13.4} ${y + 1}l8 11h-8z`, fl('cream', 'd')) + Pa(`M${x + 10.4} ${y + 3}l-6.5 9h6.5z`, pc('saffron', 1));
  const doorD = (x, y, w, h) => `M${x} ${y + h}V${y + w / 2}a${w / 2} ${w / 2} 0 0 1 ${w} 0V${y + h}z`;
  const door = (x, y, w, h, m) => Pa(doorD(x, y, w, h), pc(m, 3), ' transform="translate(1 1.2)"') + Pa(doorD(x, y, w, h), fl(m, 'v')) + C(x + w * 0.74, y + h * 0.62, 0.9, pc('saffron', 0));
  const card9 = (x, y, d, m, sel) => mv(x, y, (sel ? R(-2, -2, 22, 30, 5, 'none', ` stroke="${pc('jade', 1)}" stroke-width="1.6"`) : '') + slab(0, 0, 18, 26, 'paper', 1.8, 4) + crv(d, m, 1.6));
  const STEPS = {
    g1: [
      () => fracT(4, 8, 24, 'saffron', '3', '4', INK) + tileT(32, 12, 15, 'sky', '√2', WH, 7) + tileT(50, 8, 12, 'coral', '.5', WH, 6),
      () => R(5, 31, 54, 7, 3.5, pc('slate', 0)) + R(4, 29, 54, 7, 3.5, fl('cream', 'v')) + [10, 24, 52].map((x) => C(x, 32.5, 2.4, pc('slate', 2))).join('') + sh(38, 30, 5, 1.2) + pin(38, 30, 7.5, 'coral'),
      () => ['jade', 'jade', 'coral', 'jade', '', 'slate'].map((m, i) => { const x = 8 + i * 9.6; return m ? ball(x, 30, 3.6, m, 0.5) : C(x, 30, 3.8, 'none', ` stroke="${pc('sky', 1)}" stroke-width="2"`); }).join('') + C(27.2, 13, 5.2, fl('saffron')) + R(25, 17.6, 4.4, 3.4, 1.2, pc('slate', 2)) + Ln('M27.2 4.4v-1.8M20.4 8.6l-1.5-1M34 8.6l1.5-1', pc('saffron', 2), 1.2),
    ],
    g2: [() => miniBal(0, 'x', '5'), () => miniBal(0, 'x', '5', { ok: 1 }), () => miniBal(9, 'x', '9', { down: 1 })],
    g3: [
      () => E(32, 40, 28, 3, pc('sky', 0)) + [[18, '2', '3'], [46, '3', '5']].map(([x, a, b]) => R(x - 1, 20, 2, 20, 1, pc('slate', 2)) + fracT(x - 10, 2, 20, 'cream', a, b, pc('indigo', 2))).join(''),
      () => E(32, 40, 28, 3, pc('sky', 0)) + miniBoat(4, 20) + R(54, 14, 2, 26, 1, pc('slate', 2)) + Pa('M56 14l7 3-7 3z', pc('coral', 1)) + Ln('M32 19Q41 9 48 12.5', pc('coral', 1), 1.6, dash('2 2.6')) + head(51.6, 14.6, 32, 4, pc('coral', 1)),
      () => Tx(18, 16, '2', CUR, 11) + R(13, 19.5, 10, 1.4, 0.7, CUR) + Tx(18, 33, '3', CUR, 11) + Tx(46, 16, '3', CUR, 11) + R(41, 19.5, 10, 1.4, 0.7, CUR) + Tx(46, 33, '5', CUR, 11) + Ln('M24 11L40 30M24 30L40 11', pc('coral', 1), 1.6, op(0.85)),
    ],
    g5: [
      () => Pa('M8 38L56 38L38 7Z', pc('indigo', 0), op(0.45)) + Ln('M8 38L56 38L38 7Z', pc('indigo', 1), 2) + Ln('M32.4 12.8A8 8 0 0 0 42 13.9', pc('coral', 1), 1.8) + Tx(38, 28, '?', pc('coral', 2), 10, ' font-weight="700"'),
      () => Pa('M6 38L42 38L28 10Z', pc('indigo', 0), op(0.45)) + Ln('M6 38L42 38L28 10Z', pc('indigo', 1), 1.8) + Ln('M13 38A7 7 0 0 0 10.3 32.5M35 38A7 7 0 0 1 38.9 31.7', pc('saffron', 2), 1.6) + Tx(28, 31, '?', pc('coral', 2), 8, ' font-weight="700"') + slab(44, 14, 18, 12, 'cream', 1.6, 3.5) + Tx(53, 22.6, '180°', INK, 6.4),
      () => [0, 1, 2, 3, 4].map((i) => slab(5 + i * 11, 36 - (8 + i * 6), 8, 8 + i * 6, i === 4 ? 'saffron' : 'brass', 1.6, 2.4, 'v')).join('') + spk(60, 4, 2.6, pc('saffron', 1)),
    ],
    g6: [
      () => [0, 1, 2, 3, 4, 5, 6, 7].map((i) => slab(7 + (i % 4) * 13, 8 + Math.floor(i / 4) * 15, 9, 10, i < 2 ? 'jade' : 'rose', 1.6, 3, 'v')).join(''),
      () => R(4, 27, 56, 8, 4, CUR, op(0.14)) + R(4, 27, 36, 8, 4, fl('saffron', 'v')) + hiC(7, 28, 18, 2, 0.5) + tileT(42, 4, 18, 'saffron', '+5', INK, 7.5),
      () => C(25.5, 26, 13, pc('rose', 3)) + C(24, 24, 13, fl('rose')) + C(24, 24, 10, fl('cream')) + Ln('M24 24V16.5M24 24l4.2 2.8', INK, 1.6) + R(21.5, 7, 5, 4.4, 1.5, fl('slate', 'v')) + ball(49, 30, 7, 'jade', 0.4) + check(49, 30.5, 3, WH, 1.8),
    ],
    g10: [
      () => link(12, 24, 32, 21, 'jade', 6, 2.2) + link(32, 21, 52, 24, 'jade', 6, 2.2) + coin(12, 24, 8.5, 'jade', 'cream', '2', INK, 8) + coin(32, 21, 8.5, 'jade', 'cream', '6', INK, 8) + coin(52, 24, 8.5, 'jade', 'cream', '18', INK, 7),
      () => link(12, 24, 32, 21, 'jade', 6, 2.2) + link(32, 21, 52, 24, 'saffron', 6, 2.2) + coin(12, 24, 8.5, 'jade', 'cream', '6', INK, 8) + coin(32, 21, 8.5, 'jade', 'cream', '18', INK, 7) + C(52, 24, 14, 'url(#a-gold-glow)', op(0.9)) + coin(52, 24, 9, 'saffron', 'cream', '?', pc('saffron', 3), 9),
      () => tileT(4, 13, 17, 'jade', '+', WH, 12) + tileT(23.5, 13, 17, 'indigo', '×', WH, 12) + tileT(43, 13, 17, 'saffron', 'x²', INK, 9, IT),
    ],
    g4: [
      () => AX + crv(MC, 'indigo', 2.2) + ball(19, 19.5, 3.8, 'coral') + Ln('M24 12.6Q28 9.4 32.5 8.6', pc('coral', 1), 1.3, dash('1.6 2')) + head(36, 8.4, -4, 3.4, pc('coral', 1)),
      () => AX + Ln('M4 24H60', pc('saffron', 2), 1.4, dash('3 2.4')) + crv(MC, 'indigo', 2.2) + C(49.5, 24, 7.5, 'none', ` stroke="${pc('coral', 1)}" stroke-width="1.1"` + op(0.55)) + ball(49.5, 24, 3.8, 'coral'),
      () => C(10, 22, 4.6, 'none', ` stroke="${pc('coral', 1)}" stroke-width="1.8"`) + ball(23, 22, 4.8, 'coral') + Ln('M32 22H40', CUR, 1.6, op(0.5)) + head(44, 22, 0, 4, CUR, op(0.5)) + ball(54, 22, 6.5, 'jade', 0.4) + check(54, 22.4, 2.8, WH, 1.7),
    ],
    g7: [
      () => slab(4, 5, 56, 35, 'cream', 2, 6) + [10, 26.5, 43].map((x) => door(x, 17, 11, 22, 'plum')).join(''),
      () => slab(4, 5, 56, 35, 'cream', 2, 6) + door(10, 17, 11, 22, 'plum') + door(43, 17, 11, 22, 'plum') + C(32, 28, 10, 'url(#a-gold-glow)', op(0.9)) + Pa(doorD(26.5, 17, 11, 22), fl('saffron', 'v')) + Pa('M26.5 39V22.5L22.5 24.5V40.5Z', pc('plum', 1)) + ball(32, 9.5, 3.6, 'jade', 0.4),
      () => slab(4, 5, 56, 35, 'cream', 2, 6) + door(10, 17, 11, 22, 'coral') + tileT(25, 11, 14, 'plum', 'f′', WH, 8, IT) + Ln('M43 28H52', pc('saffron', 2), 1.8) + head(56, 28, 0, 4, pc('saffron', 2)),
    ],
    g9: [
      () => slab(10, 9, 44, 26, 'indigo', 3, 8) + hiC(15, 10.6, 16, 2, 0.45) + Tx(32, 26.5, 'f(x)', WH, 12, IT),
      () => card9(4, 10, 'M3 21Q9 -3 15 21', 'coral') + card9(42, 10, 'M3 7C6 18 9 22 15 22', 'plum') + card9(23, 7, 'M3 22C8 21 11 16 12 10S14 4 15 3', 'indigo', 1),
      () => AX + crv('M16 43C17 32 22 22 58 14', 'indigo', 2) + ball(16.8, 38, 2.8, 'coral') + head(60.5, 13.6, -12, 4, pc('indigo', 1)),
    ],
  };
  const step = (g, k) => (HAS() && STEPS[g] && STEPS[g][k] ? EMA.svg('0 0 64 44', STEPS[g][k](), { w: 64, h: 44, cls: 'gm-stp' }) : ic(GAMES[g].icon, 's28'));

  /* medal by tier: ribbon in the game's two materials, a bronze / silver / gold disc with an embossed star */
  const medal = (tier, g, size) => {
    if (!HAS()) return ILL(['badge', 'star', 'medal'][tier - 1], { size }, '');
    const met = ['camel', 'slate', 'brass'][tier - 1], a = GC[g] || 'indigo', b = GC2[g] || 'saffron', st = starD(30, 51, 9, 4);
    return EMA.svg('0 0 60 76', sh(30, 73, 15, 2.4, 0.7)
      + Pa('M16 2h11l8 30H24z', fl(a, 'v')) + Pa('M44 2H33l-8 30h11z', fl(b, 'v')) + Pa('M27 2h6l-3 9z', pc(a, 3), op(0.45))
      + C(32.2, 53, 19, pc(met, 3)) + C(30, 50.5, 19, fl(met)) + C(30, 50.5, 14, pc(met, 2), op(0.6)) + C(30.5, 51.2, 13, fl(met))
      + Pa(st, pc(met, 3), ' transform="translate(.7 1)"' + op(0.45)) + Pa(st, pc(met, 0))
      + hiE(22.5, 40, 6, 2.6, -35, 0.6), { size, cls: 'gm-medal', label: T(MEDAL[tier - 1]) });
  };
  /* lockup pieces */
  const SIG = {
    g1: 'M2 5H70M2 1.5v7M19 3v4M36 1.5v7M53 3v4M70 1.5v7', g2: 'M8 3.5H64M36 3.5V9M30 9h12M2 8.5l6-5 6 5M58 8.5l6-5 6 5',
    g3: 'M2 6q5.7-5 11.3 0t11.3 0 11.3 0 11.3 0 11.3 0 11.3 0', g5: 'M4 9Q36 -3 68 9M36 9V3', g6: 'M2 3h34M14 7h42M44 3h26',
    g10: [8, 19, 30, 41, 52, 63].map((x) => `M${x - 6} 5a6 3.4 0 1 0 12 0a6 3.4 0 1 0-12 0`).join(''), g4: 'M2 5h50M56 5a4 4 0 1 0 8 0a4 4 0 1 0-8 0',
    g7: 'M2 8V2h13v6h13V2h13v6h13V2h14', g9: 'M2 9C20 9 26 1 36 5S54 1 70 1', g8: 'M2 6q3-4 6 0t6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0 6 0',
  };
  const sig = (g) => `<svg class="gm-sig" viewBox="0 0 72 10" aria-hidden="true"><path d="${SIG[g] || SIG.g1}"/></svg>`;
  const emb = (g, cls = '') => `<span class="gm-emb ${cls}" aria-hidden="true"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" class="d" transform="translate(4 6)"/><path d="${ui.OCT}" class="f" fill="${HAS() ? `url(#ad-${GC[g]})` : 'var(--gc)'}"/><path d="${ui.OCT}" class="s" transform="translate(14 7) scale(.72 .3)"/></svg>${ic(GAMES[g].icon, 's20')}</span>`;
  const lockup = (g, o = {}) => { const H = o.h || 'h2'; return `<div class="gm-lock${o.c ? ' c' : ''}">${emb(g)}<div class="gm-lt">${o.kick ? `<span class="overline">${o.kick}</span>` : ''}<${H} class="gm-ttl">${T(GAMES[g])}</${H}>${sig(g)}${o.sub ? `<p class="gm-sub">${o.sub}</p>` : ''}</div></div>`; };
  const pct = (g) => Math.max(0, Math.min(100, Math.round((best(g) / MAXP(g)) * 100)));

  /* ═══════════ hub ═══════════ */
  const hubCard = (g) => {
    const G = GAMES[g], md = medalTier(g);
    const foot = G.go ? `<span class="best">${ic('notebook', 's16')}${t('من دفتر أخطائك', 'From your mistakes')}</span>`
      : `<span class="gm-cf"><span class="best">${ic('star', 's16')}${t('أفضل', 'Best')} ${best(g)}</span><span class="gm-pr" aria-hidden="true"><i style="width:${pct(g)}%"></i></span>${md ? medal(md, g, 18) : ''}</span>`;
    return `<button class="gm-card" data-gm="${g}" style="${gv(g)}"${ui.attrs(goFor(g))}><span class="stg gm-cv">${mo(g)}${cover(g, 178)}</span><span class="tx"><b>${T(G)}</b><small>${T(G.skill)}</small>${foot}</span></button>`;
  };
  EM.reg({
    id: 'games', sec: 'games', ar: 'الألعاب', en: 'Games', tab: 'home', spec: 'SCR-GAM-01',
    render() {
      const list = stageGames(); const feat = EM.isBac() ? 'g9' : 'g1'; const e = EM.st.energy ?? 4; const fm = medalTier(feat);
      const body = `<section class="gm-feat" data-gm="${feat}" style="${gv(feat)}"><div class="cv gm-cv">${mo(feat)}${cover(feat, 300)}</div>
          <div class="tx"><span class="overline">${t('لعبة اليوم · من مسارك', "Today's game · from your path")}</span>${lockup(feat, { h: 'h2', sub: T(GAMES[feat].skill) })}<div class="gm-fr">${fm ? medal(fm, feat, 26) : ''}<span class="gm-bc">${ic('star', 's16')}<span>${t('أفضل', 'Best')} ${best(feat)}</span><span class="gm-pr" aria-hidden="true"><i style="width:${pct(feat)}%"></i></span></span>${ui.btn(t('العب', 'Play'), Object.assign({ icon: 'play', size: 'sm' }, goFor(feat)))}</div></div></section>
        ${ui.sec(t('كل الألعاب', 'All games'))}
        <div class="gm-grid stagger">${list.map(hubCard).join('')}</div>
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
      const G = GAMES[g]; const e = c.state === 'locked' ? 0 : (EM.st.energy ?? 4); const md = medalTier(g);
      const body = `<div class="gm-ih gm-cv">${mo(g)}<span class="aw">${cover(g, 330)}</span></div>
        <div class="gm-hero">${lockup(g, { h: 'h1', kick: T(G.skill), c: true })}<span class="gm-tg">${ic('flag', 's16')}${n(ROUNDS_N[g])} ${t('جولات', 'rounds')}</span></div>
        <div class="pad mt3"><h2 class="gm-h">${t('طريقة اللعب', 'How to play')}</h2><ol class="gm-rules">${G.rules.map((r, k) => `<li><span class="gm-dg">${step(g, k)}<b>${k + 1}</b></span><span class="tx">${T(r)}</span></li>`).join('')}</ol></div>
        <div class="pad mt6 grid2"><div class="card gm-kb"><div class="kpi"><b class="num">${best(g)}</b><small>${t('أفضل نتيجة لك', 'Your best')}</small></div>${md ? medal(md, g, 30) : ''}</div><button class="card tap" data-open="energy"><div class="kpi"><b class="num">${e}<span class="c3" style="font-size:.5em">/5</span></b><small>${ic('bolt', 's16 cacc')} ${t('طاقة · تُصرف عند الإنهاء', 'energy · spent on finish')}</small></div></button></div>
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
  // the score chip keeps its number in the first <span> (the engine writes to it); the glyph is an <i>
  const shell = (g) => `<i class="gm-mo gm-mo-${g} gm-bgm" aria-hidden="true"></i><div class="player-top gm-top">${ui.ibtn('close', { act: 'exit', label: t('خروج', 'Exit') })}<div class="gm-dots" data-dots></div><span class="gm-score" data-score><span>0</span><i class="gm-sg">${ic('star', 's16')}</i></span></div><div class="scr-body gm-body">${g ? `<div class="gm-id">${emb(g)}<span>${T(GAMES[g])}</span>${sig(g)}</div>` : ''}<div data-stage></div></div>`;
  /** G9: the character reacts in the feedback panel; BAC stays quiet and shows the game's emblem */
  const fbWho = (ok, g) => { if (EM.isBac()) return g ? emb(g) : ''; const c = ui.cmp(ok ? 'correct' : 'cheer', { size: 46, crop: 'bust' }); return c ? `<span class="who">${c}</span>` : ''; };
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
      delete root.dataset.gmr;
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
        root.dataset.gmr = ok ? 'ok' : 'bad'; // visual reaction state only (stage art and HUD read it)
        r.onPick && r.onPick(root.querySelector('[data-vis]'), k, ok, b);
        const sc = $('[data-score]'); sc.classList.remove('pop'); void sc.offsetWidth; if (ok) sc.classList.add('pop');
        paint();
        feedback(ok, r.why, gain, fast);
      };
    }
    function feedback(ok, why, gain, fast) {
      const last = S.i >= rounds.length - 1;
      const fb = document.createElement('div'); fb.className = `gm-fb ${ok ? 'ok' : 'bad'}`; fb.setAttribute('role', 'status');
      fb.innerHTML = `<div class="h">${fbWho(ok, g)}<b>${ok ? (fast ? t('صحيح، وسريع', 'Right, and quick') : t('صحيح', 'Right')) : t('ليست هذه', 'Not this one')}</b>${ok ? `<span class="pts">${ic('star', 's16')}${EM.sgn(gain)}</span>` : ''}</div>${why ? `<p>${iso(why)}</p>` : ''}${ui.btn(last ? t('النتيجة', 'See result') : t('التالي', 'Next'), { block: true, size: 'lg', kind: ok ? 'ok' : 'ink', data: { gnext: 1 } })}`;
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
  // G2 · balance (brass beam on a slate post; the beam still tips by the same rule)
  function g2() {
    const R = [
      ['2x+3=11', '2x + 3', '11', (x) => 2 * x + 3, () => 11, 4, [3, 5, 7], A('2x = 8 ومنه x = 4.', '2x = 8, so x = 4.')],
      ['3x-2=10', '3x − 2', '10', (x) => 3 * x - 2, () => 10, 4, [3, 6, 2], A('3x = 12 ومنه x = 4.', '3x = 12, so x = 4.')],
      ['5x+1=16', '5x + 1', '16', (x) => 5 * x + 1, () => 16, 3, [2, 4, 5], A('5x = 15 ومنه x = 3.', '5x = 15, so x = 3.')],
      ['\\frac{x}{2}+3=7', 'x ÷ 2 + 3', '7', (x) => x / 2 + 3, () => 7, 8, [2, 4, 10], A('x/2 = 4 ومنه x = 8.', 'x/2 = 4, so x = 8.')],
      ['4x-7=x+5', '4x − 7', 'x + 5', (x) => 4 * x - 7, (x) => x + 5, 4, [2, 3, 6], A('3x = 12 ومنه x = 4. حدود x تجتمع في طرف واحد.', '3x = 12, so x = 4. Gather the x terms on one side.')],
      ['2(x+1)=14', '2(x + 1)', '14', (x) => 2 * (x + 1), () => 14, 6, [7, 5, 12], A('x + 1 = 7 ومنه x = 6.', 'x + 1 = 7, so x = 6.')],
    ];
    const svg = (l, rr, tilt = 0, lv = '', rv = '', ok) => `<svg class="gm-bal" viewBox="0 0 320 176" dir="ltr" role="img" aria-label="balance"><ellipse cx="160" cy="161" rx="74" ry="5" fill="url(#a-shadow)"/><rect x="156" y="58" width="8" height="96" rx="4" class="post"/><rect x="112" y="150" width="96" height="11" rx="5.5" class="foot"/>
      <g class="beam" style="transform:rotate(${tilt}deg)"><path d="M66 62L20 104M66 62l46 42M254 62l-46 42M254 62l46 42" class="str" stroke-width="1.5" fill="none"/><rect x="24" y="53" width="272" height="9" rx="4.5" class="bm"/><rect x="34" y="54.6" width="90" height="2.2" rx="1.1" fill="#fff" opacity=".45"/><path d="M14 104h104l-10 14H24z" class="pan${ok ? ' ok' : ''}"/><path d="M202 104h104l-10 14H212z" class="pan${ok ? ' ok' : ''}"/>
      <text x="66" y="96" text-anchor="middle">${l}</text><text x="254" y="96" text-anchor="middle">${rr}</text>${lv !== '' ? `<text x="66" y="138" text-anchor="middle" class="v">= ${lv}</text><text x="254" y="138" text-anchor="middle" class="v">= ${rv}</text>` : ''}</g><circle cx="160" cy="58" r="8" class="piv"/></svg>`;
    return R.map(([tex, l, rr, fl2, fr, ans, wrong, why]) => ({
      prompt: `${t('أي قيمة لـ', 'Which value of')} ${M('x')} ${t('توازن الميزان؟', 'balances the scale?')}`, vis: `<div class="graph-wrap">${svg(l, rr)}</div>${MB(tex).replace('class="mb"', 'class="mb s"')}`, cls: '',
      opts: [ans, ...wrong].map((v) => ({ h: M(`x=${v}`), ok: v === ans, v })), why: T(why),
      onPick(vis, k, ok, btn) { const v = +btn.textContent.replace(/[^0-9.]/g, ''); const a = fl2(v), b = fr(v); const tilt = ok ? 0 : Math.max(-14, Math.min(14, (b - a) * 2.4)); const w = vis.querySelector('.graph-wrap'); w.innerHTML = svg(l, rr, 0, a, b, ok); requestAnimationFrame(() => requestAnimationFrame(() => { const beam = w.querySelector('.beam'); if (beam) beam.style.transform = `rotate(${tilt}deg)`; })); },
    }));
  }
  // G3 · fraction ship (clay sailboat; its sail is part-filled like a fraction)
  function g3() {
    const R = [[[2, 3], [3, 5], 0], [[5, 8], [3, 4], 1], [[4, 6], [2, 3], 2], [[7, 10], [2, 3], 0], [[3, 7], [4, 9], 1], [[5, 12], [1, 2], 1]];
    const boat = `<svg class="gm-boat" viewBox="0 0 64 56" aria-hidden="true"><ellipse cx="33" cy="51.5" rx="25" ry="3.4" fill="url(#a-shadow)"/><rect x="29.4" y="5" width="3.2" height="36" rx="1.6" fill="url(#ah-camel)"/><path d="M33 8l17 30H33z" fill="url(#ad-cream)"/><path d="M33 23.5h8.8l4.2 7.5H33zM33 32.5h13.9l3.1 5.5H33z" fill="#F6AE2D"/><path d="M28 12L15 38h13z" fill="url(#ad-cream)"/><path d="M31.6 5l9 2.8-9 2.8z" fill="#F47657"/><path d="M8 41.5h52l-7.5 12H15.5z" fill="#8E3120"/><path d="M6 39h52l-7.5 12H13.5z" fill="url(#ad-coral)"/><rect x="12" y="40.6" width="22" height="2.2" rx="1.1" fill="#fff" opacity=".5"/></svg>`;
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
        delete root.dataset.gmr;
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
          root.dataset.gmr = ok ? 'ok' : 'bad';
          $('[data-g]').innerHTML = drawGraph(ok ? 'ok' : 'reveal'); paint();
          if (ok) { const sc = $('[data-score]'); sc.classList.remove('pop'); void sc.offsetWidth; sc.classList.add('pop'); }
          const last = S.i >= R.length - 1;
          const fb = document.createElement('div'); fb.className = `gm-fb ${ok ? 'ok' : 'bad'}`;
          fb.innerHTML = `<div class="h">${fbWho(ok, 'g4')}<b>${ok ? t('التقطتها', 'Caught it') : t('الحل هنا', 'Here is the answer')}</b>${ok ? `<span class="pts">${ic('star', 's16')}${EM.sgn(S.miss ? 5 : 10)}</span>` : ''}</div><p>${iso(T(r.why))}</p>${ui.btn(last ? t('النتيجة', 'See result') : t('التالي', 'Next'), { block: true, size: 'lg', kind: ok ? 'ok' : 'ink', data: { gnext: 1 } })}`;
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
  /** counters count up once (skipped under reduced motion and in static mode; the final value is already in the HTML) */
  function countUp(root) {
    if (EM.st.motion === 'reduced' || EM.st.static) return;
    root.querySelectorAll('[data-gmn]').forEach((el, i) => {
      const to = +el.dataset.gmn; if (!to) return;
      const d = 900, delay = 260 + i * 140; let t0 = 0;
      el.textContent = '0';
      const tick = (now) => { if (!t0) t0 = now; const k = Math.max(0, Math.min(1, (now - t0 - delay) / d)); el.textContent = Math.round(to * (1 - Math.pow(1 - k, 3))); if (k < 1 && el.isConnected) requestAnimationFrame(tick); };
      requestAnimationFrame(tick);
    });
  }
  EM.reg({
    id: 'game-result', sec: 'games', ar: 'نتيجة اللعبة', en: 'Game result', modal: true, cls: 'gm-play', spec: 'SCR-GAM-04',
    render(p) {
      const g = resG(p);
      const ok = p.ok ?? 5, total = p.total ?? 6, pts = p.pts ?? ok * 10, prev = p.prev ?? GAMES[g].best;
      const rec = pts > prev; if (rec && p.pts != null) EM.st.gameBest[g] = pts;
      const e = EM.st.energy ?? 3;
      const head = ok === total ? t('جولة كاملة', 'A perfect round') : ok >= total / 2 ? t('أحسنت', 'Nicely done') : t('جولة مفيدة', 'A useful round');
      // a gold medal for a perfect round, silver for a good one, bronze for a useful one; the character celebrates, is pleased or tries again (smaller for BAC)
      const bac = EM.isBac(), r = ok / total, tier = ok === total ? 3 : r >= 0.5 ? 2 : 1;
      const piece = medal(tier, g, bac ? 62 : 76) || art(g, 's28');
      const who = ui.cmp(tier === 3 ? (bac ? 'success' : 'celebrate') : tier === 2 ? 'success' : 'retry', { size: bac ? 104 : 128, crop: 'half' });
      const star = (on) => `<svg viewBox="0 0 24 24" aria-hidden="true"><path class="${on ? 'on' : 'off'}" d="M12 2.6l2.7 5.8 6.3.7-4.7 4.3 1.3 6.2L12 16.5l-5.6 3.1 1.3-6.2L3 9.1l6.3-.7z"/></svg>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 12px)"><div class="celebrate"><div class="gm-rs gm-cv">${mo(g)}<span class="rays"></span>${who ? `<span class="who">${who}</span>` : ''}<span class="piece">${piece}</span></div><span class="overline">${T(GAMES[g])}</span><h1 class="t-h1">${head}</h1>
        ${bac ? '' : `<div class="gm-stars" role="img" aria-label="${tier}/3">${[1, 2, 3].map((k) => star(k <= tier)).join('')}</div>`}
        ${rec ? `<span class="tag gold">${ic('crown')}${t('أفضل نتيجة جديدة', 'New personal best')}</span>` : ''}
        <div class="card gm-sc">${ui.ring(ok / total, { size: 96, sw: 9, cls: ok === total ? 'gold' : '', inner: `<b class="disp"><span data-gmn="${ok}">${ok}</span><span class="c3" style="font-size:.5em">/${total}</span></b><small class="c2" style="display:block;font-size:11px;margin-top:4px">${t('صحيحة', 'correct')}</small>` })}
          <div class="ls"><div><span class="cgold">${ic('star')}</span><b class="num" data-gmn="${pts}">${pts}</b>${t('نقطة', 'points')}</div><div><span class="cp">${ic('trophy')}</span><b class="num" data-gmn="${Math.max(prev, pts)}">${Math.max(prev, pts)}</b>${t('الأفضل', 'best')}</div><div><span class="cgem">${ic('gem')}</span><b>${EM.sgn(5)}</b>${t('جواهر', 'gems')}</div></div></div></div>
        <div class="pad col gap3"><div class="card row"><span class="itile">${ic('target')}</span><div class="grow"><b class="t-label">${T(GAMES[g].skill)}</b><p class="t-micro c2">${ok === total ? t('تدريب ثابت. المهارة تقترب من «ثابتة».', 'Solid practice. The skill is nearing "proficient".') : t('ما أخطأت فيه أُضيف إلى مراجعتك القادمة.', 'What you missed was added to your next review.')}</p></div></div>
        <div class="card row"><span class="itile acc">${ic('bolt')}</span><div class="grow"><b class="t-label">${t(`بقيت ${e} طاقة`, `${e} energy left`)}</b><p class="t-micro c2">${t('تعود واحدة كل 30 دقيقة. التعلّم لا يحتاجها.', 'One returns every 30 minutes. Learning never needs it.')}</p></div></div></div></div>
        <div class="scr-foot"><div class="col gap2">${e > 0 ? ui.btn(t('العب مرة أخرى', 'Play again'), { block: true, size: 'lg', icon: 'refresh', act: 'again', data: { g } }) : ui.btn(t('تابع التعلّم', 'Keep learning'), { block: true, size: 'lg', icon: 'book', go: 'lesson', p: {} })}${ui.btn(t('كل الألعاب', 'All games'), { kind: 'txt', block: true, act: 'hub' })}</div></div>`;
    },
    mount(root, p) { tint(root, resG(p)); countUp(root); if ((p.ok ?? 5) / (p.total ?? 6) >= 0.8) setTimeout(() => ui.confetti(EM.isBac() ? 14 : 24), 240); },
    acts: {
      again(el) { EM.go('game-' + el.dataset.g, {}, { replace: true, anim: 'up' }); },
      hub() { EM.reset('games', {}, 'down'); },
    },
  });
})();
