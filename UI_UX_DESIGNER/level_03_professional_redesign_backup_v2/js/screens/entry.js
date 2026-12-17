/* EN.MATH L3 · first run & entry (SCR-ENT-01..12).
   Real flow: splash → onboarding → stage → profile-new → (BAC) exam-date → goal → placement → ready → home.
   A returning device with several profiles opens on profile-pick. No accounts, no sign-in, nothing leaves the device.
   Art: the cast (EMA.char) stands inside an arch "window"; clay illustrations (EMA.ill) float around it. G9 is lively,
   BAC is calmer (fewer pieces, slower motion). Compose: Box { Arch(clip) { Character } ; floating Illustrations }. */
(function () {
  const { t, T, ui, ic, M, MB } = EM;
  const A = (ar, en) => ({ ar, en });

  /* ── art access (safe before art files load) ── */
  const CH = (k, m, o = {}) => (window.EMA && EMA.char ? EMA.char(k, m, o) : '');
  const ILL = (n, o = {}) => (window.EMA && EMA.ill ? EMA.ill(n, o) : '');
  const CAST = (st) => (window.EMA && EMA.CHARS ? Object.keys(EMA.CHARS).filter((k) => EMA.CHARS[k].stage === st) : st === 'bac' ? ['bacm', 'bacf'] : ['g9f', 'g9m']);
  const DEF = (st) => (window.EMA && EMA.CHARS ? CAST(st).find((k) => EMA.CHARS[k].def) : null) || (st === 'bac' ? 'bacm' : 'g9f');
  const CI = (k) => (window.EMA && EMA.CHARS && EMA.CHARS[k]) || { ar: '', en: '', d: { ar: '', en: '' } };
  const mine = () => EM.st.avatar[EM.st.stage] || DEF(EM.st.stage);

  /* ── the brand mark: two squares make the eight-point star, the dot is the student ── */
  ui.brand = (size = 96, o = {}) => `<svg class="en-mark${o.anim ? ' anim' : ''}${o.cls ? ' ' + o.cls : ''}" width="${size}" height="${size}" viewBox="0 0 100 100" role="img" aria-label="EN.MATH"><g fill="${o.fill || 'currentColor'}"><rect x="18" y="18" width="64" height="64" rx="10" class="a"/><rect x="18" y="18" width="64" height="64" rx="10" class="b"/></g><circle cx="50" cy="50" r="12" class="d" fill="${o.dot || 'var(--bg)'}"/></svg>`;
  const PAT = (stroke = '#fff') => `url(&quot;data:image/svg+xml,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 64 64"><g fill="none" stroke="${stroke}" stroke-width="1.1"><rect x="19" y="19" width="26" height="26" rx="3"/><rect x="19" y="19" width="26" height="26" rx="3" transform="rotate(45 32 32)"/></g></svg>`)}&quot;)`;

  /** a scene: an arch window with a character standing in it, and pieces floating around it.
      fx: [html, css position (physical, so pieces never collide with the character's own effects), {fl, d}] */
  const scene = (o) => `<div class="en-scene${o.cls ? ' ' + o.cls : ''}" style="--tone:${o.tone || 'var(--pri)'}${o.h ? `;height:${o.h}px` : ''}${o.cw ? `;--cw:${o.cw}` : ''}"><div class="en-arch"><span class="who">${o.char || ''}</span></div>${(o.fx || []).map(([html, pos, f = {}], i) => `<div class="en-fx" style="${pos};animation-delay:${f.d != null ? f.d : 260 + i * 110}ms"><div class="${f.fl ? 'en-fl' : ''}" style="animation-delay:-${i * 1.7}s">${html}</div></div>`).join('')}</div>`;

  EM.css(`
  .en-mark .b { transform-origin: 50px 50px; transform: rotate(45deg); }
  .en-mark .a, .en-mark .d { transform-origin: 50px 50px; }
  .en-mark.anim .a { animation: en-sq .7s var(--e-spring) both; }
  .en-mark.anim .b { animation: en-rot .95s var(--e-spring) .12s both; }
  .en-mark.anim .d { animation: pop .5s var(--e-spring) .6s both; }
  @keyframes en-sq { from { transform: scale(.3); opacity: 0 } to { transform: none; opacity: 1 } }
  @keyframes en-rot { from { transform: rotate(0deg) scale(.6); opacity: 0 } to { transform: rotate(45deg); opacity: 1 } }
  @keyframes en-popin { from { transform: translateY(10px) scale(.55); opacity: 0 } to { transform: none; opacity: 1 } }
  @keyframes en-up { from { transform: translateY(34%); opacity: 0 } to { transform: none; opacity: 1 } }
  @keyframes en-rise { from { transform: translate(-50%, 16%); opacity: 0 } to { transform: translate(-50%, 0); opacity: 1 } }
  @keyframes en-float { 0%,100% { transform: translateY(0) } 50% { transform: translateY(-5px) } }
  @keyframes en-pop { 0% { transform: scale(.9) } 55% { transform: scale(1.04) } 100% { transform: none } }
  @keyframes en-halo { from { transform: scale(.4); opacity: 0 } to { transform: none; opacity: 1 } }

  /* splash: the mark assembles, maths pieces pop around it, the student rises from the horizon */
  .en-splash { position:absolute; inset:0; background: var(--pri); color: var(--on-pri); display:flex; flex-direction:column; align-items:center; isolation:isolate; overflow:hidden; text-align:center; }
  .en-splash::before { content:''; position:absolute; inset:-40px; z-index:-1; background-image: var(--pat); background-size: 64px 64px; opacity:.1; mask-image: radial-gradient(circle at 50% 30%, transparent 0 18%, #000 62%); -webkit-mask-image: radial-gradient(circle at 50% 30%, transparent 0 18%, #000 62%); animation: fadein 1.2s var(--e-dec) both; }
  .en-splash::after { content:''; position:absolute; inset:0; z-index:-1; background: radial-gradient(55% 32% at 50% 27%, color-mix(in srgb, var(--on-pri) 16%, transparent), transparent 72%); }
  .en-sp-top { position:relative; z-index:2; display:flex; flex-direction:column; align-items:center; padding-top: calc(var(--inset-top) + max(40px, 14vh)); }
  .en-sp-mark { position:relative; width:96px; height:96px; color: var(--on-pri); }
  .en-sp-mark .halo { position:absolute; inset:-20px; border-radius:50%; border:1.5px solid color-mix(in srgb, var(--on-pri) 30%, transparent); box-shadow: 0 0 0 16px color-mix(in srgb, var(--on-pri) 7%, transparent); animation: en-halo .9s var(--e-dec) .12s both; }
  .en-sp-mark .en-mark { position:relative; filter: drop-shadow(0 10px 18px rgb(0 0 0 / .18)); }
  .en-sp-ill { position:absolute; animation: en-popin .6s var(--e-spring2) both; }
  .en-sp-ill .art { filter: drop-shadow(0 10px 14px rgb(0 0 0 / .16)); }
  .en-splash .word { font: 600 2rem/1 var(--f-latin); letter-spacing: .04em; margin-top: var(--s7); direction:ltr; animation: fade-up var(--d-xl) var(--e-dec) .45s both; }
  .en-splash .word i { font-style: normal; opacity:.55; }
  .en-splash .tg { font-size: var(--t-body-s); opacity:.86; margin-top: var(--s2); animation: fade-up var(--d-xl) var(--e-dec) .58s both; }
  .en-splash .foot { margin-top: var(--s5); display:flex; flex-direction:column; align-items:center; gap: var(--s2); font-size: var(--t-micro); opacity:.8; animation: fade-up var(--d-xl) var(--e-dec) .72s both; }
  .en-splash .foot span { display:inline-flex; align-items:center; gap:6px; }
  .en-splash .ld { width: 64px; height: 3px; border-radius: 2px; background: color-mix(in srgb, var(--on-pri) 22%, transparent); overflow:hidden; }
  .en-splash .ld i { display:block; height:100%; width:40%; background: var(--on-pri); border-radius:2px; animation: en-ld 1.1s var(--e-std) infinite; }
  @keyframes en-ld { from { transform: translateX(-120%) } to { transform: translateX(260%) } }
  [dir=rtl] .en-splash .ld i { animation-direction: reverse; }
  .en-sp-hill { position:absolute; inset:auto 0 0; height: 46%; display:flex; justify-content:center; align-items:flex-end; z-index:1; pointer-events:none; }
  .en-sp-hill > i { position:absolute; left:-30%; right:-30%; bottom:-62%; height:118%; border-radius:50%; background: color-mix(in srgb, var(--on-pri) 13%, transparent); box-shadow: 0 0 0 26px color-mix(in srgb, var(--on-pri) 5%, transparent), 0 0 0 56px color-mix(in srgb, var(--on-pri) 3%, transparent); animation: fadein .9s var(--e-dec) .25s both; }
  .en-sp-who { position:relative; width: min(290px, 74%); animation: en-up .8s var(--e-dec) .42s both; }
  .en-sp-who .ch { width:100%; height:auto; }
  .en-splash.calm .en-sp-ill { animation: en-popin .9s var(--e-dec) both; }

  /* onboarding */
  .en-skip { position:absolute; top: calc(var(--inset-top) + 4px); inset-inline-end: var(--s2); z-index:3; min-height:48px; padding: 0 var(--s4); font-weight:600; font-size: var(--t-label-s); color: var(--ink-2); }
  .en-track { display:flex; overflow-x:auto; scroll-snap-type:x mandatory; scrollbar-width:none; flex:1; overscroll-behavior-x: contain; }
  .en-track::-webkit-scrollbar { display:none; }
  .en-page { flex: 0 0 100%; scroll-snap-align: start; display:flex; flex-direction:column; align-items:center; justify-content:center; padding: calc(var(--inset-top) + 40px) var(--s6) var(--s4); text-align:center; gap: var(--s3); overflow:hidden; }
  .en-page h1 { font: 600 var(--t-h1)/1.25 var(--f-display); text-wrap: balance; margin-top: var(--s5); }
  .en-page p { color: var(--ink-2); font-size: var(--t-body); line-height:1.65; max-width: 30ch; text-wrap: pretty; }
  .en-page:not(.in) .en-scene *, .en-page:not(.in) .en-scene { animation: none !important; }
  .en-ob-foot { display:flex; align-items:center; gap: var(--s4); }
  .en-ob-foot .dots { flex:1; justify-content:flex-start; }

  /* the scene: arch window + character + floating pieces */
  .en-scene { position:relative; width:100%; max-width: 320px; height: 268px; margin: 0 auto; flex:none; --cw: 84%; }
  .en-arch { position:absolute; inset: 0 14% 0; border-radius: 999px 999px 30px 30px; overflow:hidden; isolation:isolate; background: radial-gradient(100% 72% at 50% 14%, color-mix(in srgb, var(--tone) 28%, var(--surface)), color-mix(in srgb, var(--tone) 11%, var(--surface)) 78%); box-shadow: var(--hl), 0 14px 30px -18px color-mix(in srgb, var(--tone) 70%, transparent); }
  .en-arch::before { content:''; position:absolute; left:50%; top:20%; width:132%; aspect-ratio:1; transform:translateX(-50%); border-radius:50%; border:1.5px solid color-mix(in srgb, var(--tone) 20%, transparent); box-shadow: 0 0 0 22px color-mix(in srgb, var(--tone) 5%, transparent); z-index:-1; }
  .en-arch::after { content:''; position:absolute; inset:auto 0 0; height:26%; background: linear-gradient(transparent, color-mix(in srgb, var(--tone) 16%, transparent)); z-index:-1; }
  .en-arch .who { position:absolute; left:50%; bottom:0; width: var(--cw); transform: translateX(-50%); animation: en-rise .7s var(--e-dec) .06s both; }
  .en-arch .who .ch { width:100%; height:auto; }
  .en-fx { position:absolute; z-index:2; animation: en-popin .55s var(--e-spring2) both; }
  .en-fl { animation: en-float 5s ease-in-out infinite; }
  .en-scene.calm .en-fx { animation-timing-function: var(--e-dec); animation-duration: .8s; }
  .en-scene.calm .en-fl { animation-duration: 7s; }
  .en-card { background: var(--surface); color: var(--ink); border-radius: 16px; box-shadow: var(--hl), var(--e2); padding: 9px 11px; display:flex; flex-direction:column; gap:6px; align-items:center; font-size: 13px; }
  .en-card .m { font-size: 1.1rem; }
  .en-card .pick { display:flex; gap:6px; }
  .en-card .pick .m { font-size: .88rem; }
  .en-card .pick > span { min-width:44px; min-height:40px; padding: 2px 6px; border-radius:10px; border:1.5px solid var(--line-2); display:grid; place-items:center; background: var(--surface); }
  .en-card .pick > span.ok { border-color: var(--ok); background: var(--ok-cont); box-shadow: inset 0 0 0 1px var(--ok); }
  .en-card .tag .m { font-size: .85rem; }
  .en-chip { display:inline-flex; align-items:center; gap:6px; padding: 7px 12px; border-radius: var(--r-full); font: 600 12px var(--f-body); background: var(--surface); color: var(--ink); box-shadow: var(--hl), var(--e2); white-space:nowrap; }
  .en-chip.ok { background: var(--ok-cont); color: var(--on-ok-cont); }

  .en-sw { padding: var(--s4) var(--gutter) var(--s4); }
  /* headers & steps */
  .en-head { padding: var(--s2) var(--gutter) var(--s5); }
  .en-head .overline { display:block; margin-bottom: var(--s2); }
  .en-head h1 { font: 600 var(--t-h1)/1.25 var(--f-display); text-wrap: balance; }
  .en-head p { color: var(--ink-2); font-size: var(--t-body-s); margin-top: var(--s2); line-height:1.6; }
  .en-head.has-art { display:flex; align-items:center; gap: var(--s3); }
  .en-head.has-art .tx { flex:1; min-width:0; }
  .en-head .hart { flex:none; margin-inline-end: -6px; }
  .en-steps { display:flex; gap:4px; padding: 0 var(--gutter); margin-top: var(--s2); }
  .en-steps i { flex:1; height:4px; border-radius:2px; background: var(--surface-3); overflow:hidden; position:relative; }
  .en-steps i.on { background: var(--pri); }

  /* stage choice: two identity cards */
  .en-stage { display:flex; flex-direction:column; gap: var(--s4); padding: 0 var(--gutter); }
  .en-sc { position:relative; display:flex; flex-direction:column; width:100%; text-align:start; background: var(--surface); color: var(--ink); border: 1.5px solid var(--line); border-radius: var(--r-lg); overflow:hidden; isolation:isolate; box-shadow: var(--hl), var(--e1); transition: border-color var(--d-md), box-shadow var(--d-md), transform var(--d-md) var(--e-spring2); }
  .en-sc:active { transform: scale(.985); transition-duration: 90ms; }
  .en-sc[aria-pressed="true"] { border-color: var(--pri); box-shadow: 0 0 0 4px color-mix(in srgb, var(--pri) 20%, transparent), var(--e2); }
  .en-sc .band { position:relative; display:block; height: 150px; overflow:hidden; background: linear-gradient(155deg, color-mix(in srgb, var(--pri) 26%, var(--surface)), color-mix(in srgb, var(--acc) 18%, var(--surface))); }
  .en-sc.calm .band { background: linear-gradient(170deg, color-mix(in srgb, var(--pri) 20%, var(--surface)), color-mix(in srgb, var(--pri) 6%, var(--surface))); }
  .en-sc .band::before { content:''; position:absolute; inset:0; background-image: var(--pat); background-size: 56px 56px; opacity:.04; }
  .en-sc .band::after { content:''; position:absolute; left:50%; bottom:-78px; width: 320px; height: 150px; transform:translateX(-50%); border-radius:50%; background: color-mix(in srgb, var(--pri) 14%, transparent); }
  .en-sc .duo { position:absolute; inset:auto 0 0; display:flex; justify-content:center; align-items:flex-end; z-index:1; }
  .en-sc .duo .who { width: 128px; margin: 0 -13px; }
  .en-sc .duo .who .ch { width:100%; height:auto; }
  .en-sc[aria-pressed="true"] .duo { animation: en-pop .55s var(--e-spring2); }
  .en-sc .fx { position:absolute; z-index:2; }
  .en-sc .f1 { top: 12px; inset-inline-start: 12px; } .en-sc .f2 { top: 70px; inset-inline-end: 6px; }
  .en-sc.calm .f1 { top: 56px; inset-inline-start: 10px; }
  .en-sc .cdn { position:absolute; top: 12px; inset-inline-start: 12px; z-index:2; display:inline-flex; align-items:baseline; gap:6px; padding: 6px 12px; border-radius: var(--r-full); background: color-mix(in srgb, var(--surface) 82%, transparent); backdrop-filter: blur(6px); -webkit-backdrop-filter: blur(6px); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); box-shadow: var(--hl), var(--e1); }
  .en-sc .cdn b { font: 700 1rem/1 var(--f-latin); color: var(--pri); }
  .en-sc .tick { position:absolute; top: 12px; inset-inline-end: 12px; z-index:3; width:30px; height:30px; border-radius:50%; background: var(--pri); color: var(--on-pri); display:grid; place-items:center; opacity:0; transform: scale(.5); transition: opacity var(--d-sm), transform var(--d-md) var(--e-spring2); box-shadow: 0 4px 10px -3px color-mix(in srgb, var(--pri) 70%, transparent); }
  .en-sc[aria-pressed="true"] .tick { opacity:1; transform:none; }
  .en-sc .body { display:block; padding: var(--s4) var(--s5) var(--s5); }
  .en-sc .nm { display:block; font: 600 1.375rem/1.2 var(--f-display); color: var(--pri); }
  .en-sc .sub { display:block; font-size: var(--t-label-s); color: var(--ink-2); margin-top: 2px; }
  .en-sc .feat { display:flex; flex-wrap:wrap; gap:6px; margin-top: var(--s3); }

  /* character choice */
  .en-chs { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s3); margin-top: var(--s3); }
  .en-ch { position:relative; display:flex; flex-direction:column; align-items:center; gap:2px; padding: 0 0 var(--s3); border-radius: var(--r-lg); border:1.5px solid var(--line); background: var(--surface); color: var(--ink); overflow:hidden; box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), border-color var(--d-sm), box-shadow var(--d-sm); }
  .en-ch:active { transform: scale(.97); transition-duration: 90ms; }
  .en-ch .pv { position:relative; display:block; width:100%; height: 158px; overflow:hidden; margin-bottom: var(--s2); background: radial-gradient(110% 90% at 50% 8%, color-mix(in srgb, var(--pri) 14%, var(--surface)), color-mix(in srgb, var(--pri) 5%, var(--surface))); transition: background var(--d-md); }
  .en-ch .pv::after { content:''; position:absolute; left:50%; bottom:-48px; width: 170px; height: 90px; transform:translateX(-50%); border-radius:50%; background: color-mix(in srgb, var(--pri) 12%, transparent); }
  .en-ch .pv .who { position:absolute; left:50%; bottom:0; width: min(150px, 100%); transform: translateX(-50%); z-index:1; }
  .en-ch .pv .who .ch { width:100%; height:auto; }
  .en-ch b { font: 600 var(--t-h3)/1.3 var(--f-display); }
  .en-ch small { font-size: var(--t-micro); color: var(--ink-2); text-align:center; line-height:1.4; padding: 0 var(--s2); }
  .en-ch .tick { position:absolute; top: 10px; inset-inline-end: 10px; z-index:2; width:26px; height:26px; border-radius:50%; background: var(--pri); color: var(--on-pri); display:grid; place-items:center; opacity:0; transform: scale(.5); transition: opacity var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .en-ch[aria-pressed="true"] { border-color: var(--pri); box-shadow: 0 0 0 3px color-mix(in srgb, var(--pri) 22%, transparent), var(--e2); transform: translateY(-2px); }
  .en-ch[aria-pressed="true"] .pv { background: radial-gradient(110% 90% at 50% 8%, color-mix(in srgb, var(--pri) 30%, var(--surface)), color-mix(in srgb, var(--pri) 12%, var(--surface))); }
  .en-ch[aria-pressed="true"] .tick { opacity:1; transform:none; }
  .en-ch[aria-pressed="true"] .pv .who { animation: en-pop .55s var(--e-spring2); }

  /* profiles on a shared phone */
  .en-brand { display:flex; justify-content:center; padding: var(--s6) 0 var(--s1); color: var(--pri); }
  .en-pgrid { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s3); padding: 0 var(--gutter); }
  .en-pt { position:relative; display:flex; flex-direction:column; align-items:center; text-align:center; gap: 2px; padding: var(--s2) var(--s2) var(--s3); border-radius: var(--r-lg); background: var(--surface); color: var(--ink); border: 1px solid var(--line); box-shadow: var(--hl), var(--e1); transition: transform var(--d-md) var(--e-spring2), box-shadow var(--d-sm); }
  .en-pt:hover { box-shadow: var(--hl), var(--e2); }
  .en-pt:active { transform: scale(.97); transition-duration: 90ms; }
  .en-pt .av { position:relative; display:block; width:100%; height: 112px; border-radius: 18px; overflow:hidden; margin-bottom: var(--s2); background: radial-gradient(110% 95% at 50% 6%, color-mix(in srgb, var(--pri) 26%, var(--surface)), color-mix(in srgb, var(--pri) 9%, var(--surface))); }
  .en-pt .av .who { position:absolute; left:50%; bottom:0; width: 116px; transform: translateX(-50%); }
  .en-pt .av .who .ch { width:100%; height:auto; }
  .en-pt .av .tag { position:absolute; top: 8px; inset-inline-start: 8px; z-index:1; }
  .en-pt b { font: 600 var(--t-body)/1.3 var(--f-display); }
  .en-pt small { font-size: var(--t-micro); color: var(--ink-2); line-height:1.4; }
  .en-pt.add { border: 1.5px dashed var(--line-2); background: transparent; box-shadow:none; }
  .en-pt.add .av { display:grid; place-items:center; background: var(--surface-2); }
  .en-pt.add .plus { width:52px; height:52px; border-radius:50%; display:grid; place-items:center; background: var(--surface); color: var(--pri); box-shadow: var(--hl), var(--e1); }

  /* options */
  .en-opts { display:flex; flex-direction:column; gap: var(--s2); padding: 0 var(--gutter); }
  .en-opt { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4); border-radius: var(--r-md); border:1.5px solid var(--line-2); background: var(--surface); min-height:68px; text-align:start; width:100%; transition: border-color var(--d-sm), background var(--d-sm), box-shadow var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .en-opt:active { transform: scale(.98); transition-duration: 90ms; }
  .en-opt[aria-pressed="true"] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri); }
  .en-opt .v { width:56px; height:52px; border-radius: 14px; background: var(--surface-2); display:flex; flex-direction:column; align-items:center; justify-content:center; flex:none; transition: background var(--d-sm), color var(--d-sm); }
  .en-opt[aria-pressed="true"] .v { background: var(--pri); color: var(--on-pri); }
  .en-opt[aria-pressed="true"] .v small { color: inherit; opacity:.8; }
  .en-opt .v b { display:block; font: 600 1.25rem/1 var(--f-latin); }
  .en-opt .v small { font-size: var(--t-micro); color: var(--ink-3); }
  .en-opt .tx { flex:1; min-width:0; }
  .en-opt .tx b { display:block; font-weight:600; font-size: var(--t-body-s); }
  .en-opt .tx small { color: var(--ink-2); font-size: var(--t-label-s); }
  .en-opt .radio { margin-inline-start:auto; }
  .en-opt[aria-pressed="true"] .radio { border-color: var(--pri); box-shadow: inset 0 0 0 5px var(--pri); }

  /* exam countdown + calendar */
  .en-cd { margin: 0 var(--gutter); border-radius: var(--r-lg); background: linear-gradient(150deg, var(--pri), var(--pri-2)); color: var(--on-pri); padding: var(--s4) var(--s4) var(--s4) var(--s5); display:flex; align-items:center; gap: var(--s3); position:relative; overflow:hidden; isolation:isolate; box-shadow: 0 14px 30px -18px color-mix(in srgb, var(--pri) 80%, transparent); }
  .en-cd::before { content:''; position:absolute; inset:0; z-index:-1; background-image: var(--pat); background-size: 56px 56px; opacity:.1; }
  .en-cd .big { font: 600 2.75rem/1 var(--f-latin); direction:ltr; }
  .en-cd .tx { flex:1; min-width:0; }
  .en-cd small { display:block; opacity:.82; font-size: var(--t-label-s); margin-top:4px; }
  .en-cd .art { margin: -8px -4px -8px 0; }
  .en-cal { margin: var(--s4) var(--gutter) 0; background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3); box-shadow: var(--hl), var(--e1); }
  .en-cal .mh { display:flex; align-items:center; justify-content:space-between; padding-bottom: var(--s2); }
  .en-cal .mh b { font: 600 var(--t-body) var(--f-display); }
  .en-cal .g { display:grid; grid-template-columns: repeat(7, 1fr); gap: 2px; text-align:center; }
  .en-cal .wd { font-size: 11px; color: var(--ink-3); font-weight:600; padding: 4px 0; }
  .en-cal .dy { height: 40px; border-radius: 12px; font: 500 14px var(--f-latin); font-variant-numeric: tabular-nums; display:grid; place-items:center; transition: background var(--d-sm); }
  .en-cal .dy:hover { background: var(--surface-2); }
  .en-cal .dy.sel { background: var(--pri); color: var(--on-pri); font-weight:700; animation: en-pop .4s var(--e-spring2); box-shadow: 0 6px 12px -6px color-mix(in srgb, var(--pri) 80%, transparent); }
  .en-cal .dy.fri { color: var(--ink-3); }

  /* placement */
  .en-q .opt { justify-content:center; }
  .en-res { display:flex; flex-direction:column; gap: var(--s2); }
  .en-res .row { gap: var(--s3); }
  .en-here { border: 2px solid var(--pri); background: var(--pri-soft); }
  .en-meta { display:flex; justify-content:center; flex-wrap:wrap; gap: var(--s2); }
  .en-meta span { display:inline-flex; align-items:center; gap:6px; padding: 6px 12px; border-radius: var(--r-full); background: var(--surface-2); color: var(--ink-2); font-size: var(--t-label-s); font-weight:500; }

  /* ready */
  .en-ready { display:flex; flex-direction:column; align-items:center; text-align:center; padding: var(--s4) var(--s6) var(--s5); gap: var(--s2); }
  .en-ready h1 { font: 600 var(--t-h1)/1.25 var(--f-display); margin-top: var(--s3); }
  .en-sum { margin: 0 var(--gutter); }
  .en-sum .li { min-height: 56px; }
  .en-sum .ico { color: var(--pri); }

  /* legacy import */
  .en-drop { margin: 0 var(--gutter); border: 2px dashed var(--line-2); border-radius: var(--r-lg); padding: var(--s5) var(--s5) var(--s6); display:flex; flex-direction:column; align-items:center; gap: var(--s2); text-align:center; width: calc(100% - 2 * var(--gutter)); background: var(--surface); transition: border-color var(--d-sm), background var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .en-drop:hover { border-color: var(--pri); background: var(--pri-soft); }
  .en-drop:active { transform: scale(.985); }
  .en-drop .art { margin-bottom: var(--s1); }
  .en-file { display:flex; align-items:center; gap: var(--s3); }
  .en-file .ext { width:44px; height:52px; border-radius: 8px 14px 8px 8px; background: var(--pri-cont); color: var(--on-pri-cont); display:grid; place-items:center; font: 700 10px var(--f-latin); letter-spacing:.04em; flex:none; }
  .en-kv { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s2); }
  .en-kv > div { background: var(--surface-2); border-radius: var(--r-sm); padding: var(--s3); }
  .en-kv b { display:block; font: 600 1.25rem/1.1 var(--f-latin); }
  .en-kv small { color: var(--ink-2); font-size: var(--t-label-s); }

  /* migrating */
  .en-mig { display:flex; flex-direction:column; align-items:center; text-align:center; padding: var(--s6) var(--s6) var(--s2); gap: var(--s3); }
  .en-mig-art { position:relative; width:148px; height:148px; display:grid; place-items:center; }
  .en-mig-art::before { content:''; position:absolute; inset:14px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 16%, transparent), transparent); }
  .en-mig-art.bad::before { background: radial-gradient(closest-side, color-mix(in srgb, var(--bad) 16%, transparent), transparent); }
  .en-mig-art > svg.rg { position:absolute; inset:0; width:100%; height:100%; transform: rotate(-90deg); }
  [dir=rtl] .en-mig-art > svg.rg { transform: rotate(-90deg) scaleY(-1); }
  .en-mig-art .rg .trk { fill:none; stroke: var(--surface-3); }
  .en-mig-art .rg .val { fill:none; stroke: var(--pri); stroke-linecap: round; transition: stroke-dasharray .2s linear; }
  .en-mig-art .art { position:relative; }
  .en-mig-art .bdg { position:absolute; bottom: 14px; inset-inline-end: 14px; width:36px; height:36px; border-radius:50%; display:grid; place-items:center; background: var(--bad); color: var(--surface); box-shadow: 0 0 0 4px var(--bg); }
  .en-mig .pc { font: 600 2.25rem/1 var(--f-latin); direction:ltr; font-variant-numeric: tabular-nums; }
  .en-ms { display:flex; flex-direction:column; gap: 2px; margin: var(--s4) var(--gutter) 0; }
  .en-ms .s { display:flex; align-items:center; gap: var(--s3); min-height: 48px; font-size: var(--t-body-s); }
  .en-ms .s .n { width:28px; height:28px; border-radius:50%; display:grid; place-items:center; flex:none; background: var(--surface-2); color: var(--ink-3); font: 700 12px var(--f-latin); }
  .en-ms .s.done .n { background: var(--ok); color: var(--surface); }
  .en-ms .s.now .n { background: var(--pri); color: var(--on-pri); }
  .en-ms .s.now .n .spinner { width:16px; height:16px; border-width:2px; border-color: color-mix(in srgb, var(--on-pri) 35%, transparent); border-top-color: var(--on-pri); }
  .en-ms .s.bad .n { background: var(--bad); color: var(--surface); }
  .en-ms .s.todo { color: var(--ink-3); }
  .en-cel { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding: var(--s5) var(--gutter); }

  /* motion off */
  [data-motion="reduced"] .en-mark *, [data-static] .en-mark *,
  [data-motion="reduced"] .en-splash *, [data-motion="reduced"] .en-splash::before, [data-motion="reduced"] .en-scene *,
  [data-motion="reduced"] .en-sc .duo, [data-motion="reduced"] .en-ch .who, [data-motion="reduced"] .en-cal .dy.sel { animation: none !important; }
  @media (prefers-reduced-motion: reduce) { .en-splash *, .en-scene *, .en-fl { animation: none !important; } }
  `);

  /* ── first-run draft (prototype state) ── */
  const E = (EM.data.entry = EM.data.entry || {
    draft: null, goal: { g9: 10, bac: 25 }, remind: true,
    exam: { m: 4, d: 20, unknown: false }, pl: { i: -1, a: [] }, legacy: 'merge', ob: 0,
  });
  const draft = () => (E.draft && E.draft.stage === EM.st.stage ? E.draft : (E.draft = { stage: EM.st.stage, name: T(EM.me().name), char: mine() }));
  const REF = Date.UTC(2026, 11, 8); // reference day: 163 days before Thu 20 May 2027
  const MONTHS = { ar: ['كانون الثاني', 'شباط', 'آذار', 'نيسان', 'أيار', 'حزيران', 'تموز', 'آب', 'أيلول', 'تشرين الأول', 'تشرين الثاني', 'كانون الأول'], en: ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'] };
  const WD_AR = ['السبت', 'الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة'], WD_EN = ['Saturday', 'Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'];
  const daysTo = (m, d) => Math.round((Date.UTC(2027, m, d) - REF) / 86400000);
  const examLabel = () => { const { m, d } = E.exam; const wd = (new Date(Date.UTC(2027, m, d)).getUTCDay() + 1) % 7; return t(`${WD_AR[wd]} ${d} ${MONTHS.ar[m]} 2027`, `${WD_EN[wd]} ${d} ${MONTHS.en[m]} 2027`); };
  const stepsBar = (k, n) => `<div class="en-steps" aria-label="${t(`الخطوة ${k} من ${n}`, `Step ${k} of ${n}`)}">${Array.from({ length: n }, (_, i) => `<i class="${i < k ? 'on' : ''}"></i>`).join('')}</div>`;
  const flowN = () => (EM.isBac() ? 5 : 4);
  const head = (over, title, sub, art) => `<div class="en-head stagger${art ? ' has-art' : ''}">${art ? '<div class="tx">' : ''}${over ? `<span class="overline">${over}</span>` : ''}<h1>${title}</h1>${sub ? `<p>${sub}</p>` : ''}${art ? `</div><span class="hart">${art}</span>` : ''}</div>`;
  const topBar = (o = {}) => `<header class="top">${o.back === false ? '<span style="width:8px"></span>' : ui.backBtn({})}<h1 class="ttl"></h1><div class="acts">${o.acts || ''}</div></header>`;

  /* ═══════════ splash ═══════════ */
  EM.reg({
    id: 'splash', sec: 'entry', ar: 'شاشة البدء', en: 'Splash', dark: true, spec: 'SCR-ENT-01',
    render() {
      const bac = EM.isBac();
      // two pieces orbit the mark, two float beside the student on the horizon; BAC: three calm pieces
      const orbit = bac ? [['function', 'top:-34px;left:-104px', 80, 300], ['integral', 'top:-22px;right:-100px', 72, 420]] : [['fractions', 'top:-36px;left:-106px', 84, 280], ['geoset', 'top:-26px;right:-106px', 82, 380]];
      const side = bac ? [['derivative', 'top:6%;right:7%', 64, 560]] : [['calculator', 'top:22%;left:7%', 70, 480], ['star', 'top:14%;right:9%', 56, 600]];
      return `<div class="en-splash${bac ? ' calm' : ''}" style="--pat:${PAT()}" data-act="next" role="button" aria-label="${t('ابدأ', 'Start')}">
        <div class="en-sp-top">
          <div class="en-sp-mark"><i class="halo"></i>${ui.brand(96, { anim: true, fill: 'var(--on-pri)', dot: 'var(--pri)' })}${orbit.map(([n, pos, s, d]) => `<span class="en-sp-ill" style="${pos};animation-delay:${d}ms">${ILL(n, { size: s })}</span>`).join('')}</div>
          <div class="word">EN<i>.</i>MATH</div>
          <p class="tg">${t('رياضيات تفهمها، خطوة بخطوة', 'Maths you understand, step by step')}</p>
          <div class="foot"><div class="ld"><i></i></div><span>${ic('offline', 's16')} ${t('يعمل دون إنترنت', 'Works offline')}</span></div>
        </div>
        <div class="en-sp-hill"><i></i>${side.map(([n, pos, sz, d]) => `<span class="en-sp-ill" style="${pos};animation-delay:${d}ms">${ILL(n, { size: sz })}</span>`).join('')}<span class="en-sp-who">${CH(mine(), bac ? 'idle' : 'welcome', { size: 290 })}</span></div></div>`;
    },
    mount() { if (EM.st.static) return; const tm = setTimeout(() => EM.cur().id === 'splash' && EM.go('onboarding', {}, { replace: true, anim: 'tab' }), 2600); return () => clearTimeout(tm); },
    acts: { next: () => EM.go('onboarding', {}, { replace: true, anim: 'tab' }) },
  });

  /* ═══════════ onboarding (3 pages, each a scene) ═══════════ */
  const OB = [
    { t: A('تعلّم بالفعل', 'Learn by doing'), b: A('كل فكرة تبدأ بسؤال تجرّبه بنفسك، ثم يأتي الشرح. دقائق قليلة في اليوم تكفي.', 'Every idea starts with a question you try yourself, then comes the explanation. A few minutes a day is enough.'),
      ill: () => scene({ tone: 'var(--pri)', cls: EM.isBac() ? 'calm' : '', char: CH(mine(), 'study', { size: 210 }), fx: [
        [`<div class="en-card"><span class="t-micro c3">${t('جرّب أولًا', 'Try first')}</span>${M('\\frac{6}{8}=\\,?')}<div class="pick"><span>${M('\\frac{6}{4}')}</span><span class="ok">${M('\\frac{3}{4}')}</span></div></div>`, 'top:4px;left:-6px', { fl: true }],
        [ILL('lightbulb', { size: 66 }), 'top:-4px;right:2px'],
        [`<span class="en-chip ok">${ic('check', 's16')}${EM.sgn(5, ' XP')}</span>`, 'bottom:30px;right:-4px', { fl: true }],
      ] }) },
    { t: A('أخطاؤك مجانية', 'Mistakes are free'), b: A('لا قلوب ولا عقوبات. الخطأ يعود إليك بصيغة جديدة حتى تُتقنه، والتلميحات لا تكلّف شيئًا.', 'No hearts, no penalties. A mistake comes back as a new variant until you master it, and hints never cost anything.'),
      ill: () => scene({ tone: 'var(--acc)', cls: EM.isBac() ? 'calm' : '', cw: '80%', char: CH(mine(), 'retry', { size: 200 }), fx: [
        [`<div class="en-card" style="transform:rotate(5deg)"><span class="t-micro c3">${t('أمس', 'Yesterday')}</span>${M('\\frac{2}{3}+\\frac{1}{4}')}<span class="tag bad">${ic('close')}${M('\\frac{3}{7}')}</span></div>`, 'top:-12px;right:-8px'],
        [`<div class="en-card"><span class="t-micro c3">${t('اليوم · صيغة جديدة', 'Today · new variant')}</span>${M('\\frac{1}{2}+\\frac{1}{3}')}<span class="tag ok">${ic('check')}${M('\\frac{5}{6}')}</span></div>`, 'bottom:8px;left:-8px', { fl: true }],
      ] }) },
    { t: A('يعمل دون إنترنت', 'Works offline'), b: A('كل الدروس والتمارين على جهازك. لا حسابات ولا إعلانات، وبياناتك لا تغادر هاتفك.', 'Every lesson and exercise lives on your phone. No accounts, no ads, and your data never leaves the device.'),
      ill: () => scene({ tone: 'var(--hint)', cls: EM.isBac() ? 'calm' : '', char: CH(mine(), 'rest', { size: 210 }), fx: [
        [ILL('cloud-off', { size: 68 }), 'top:2px;left:-2px'],
        [ILL('shield', { size: 60 }), 'top:10px;right:0'],
        [`<span class="en-chip">${ic('book', 's16 cp')}${t('الدروس', 'Lessons')}</span>`, 'bottom:44px;left:-10px', { fl: true }],
        [`<span class="en-chip">${ic('shieldcheck', 's16 cok')}${t('على جهازك', 'On device')}</span>`, 'bottom:10px;right:-10px', { fl: true }],
      ] }) },
  ];
  EM.reg({
    id: 'onboarding', sec: 'entry', ar: 'التعريف بالتطبيق', en: 'Onboarding', spec: 'SCR-ENT-02',
    render() {
      return `<button class="en-skip" data-act="skip">${t('تخطَّ', 'Skip')}</button>
        <div class="en-track" data-track>${OB.map((o, i) => `<section class="en-page${i === 0 ? ' in' : ''}" data-pg="${i}" aria-label="${i + 1} / 3">${o.ill()}<h1>${T(o.t)}</h1><p>${T(o.b)}</p></section>`).join('')}</div>
        <div class="scr-foot"><div class="en-ob-foot"><div class="dots" data-dots>${OB.map((_, i) => `<i class="${i === 0 ? 'on' : ''}"></i>`).join('')}</div>${ui.btn(t('التالي', 'Next'), { act: 'next', iconEnd: 'chevF', size: 'lg', data: { nx: '' } })}</div></div>`;
    },
    mount(root) {
      const track = root.querySelector('[data-track]'), pages = [...root.querySelectorAll('.en-page')], dots = root.querySelectorAll('[data-dots] i');
      const btn = root.querySelector('[data-nx]');
      const setI = (i) => { E.ob = i; dots.forEach((d, k) => d.classList.toggle('on', k === i)); btn.querySelector('span').textContent = i === OB.length - 1 ? t('لنبدأ', "Let's start") : t('التالي', 'Next'); };
      const io = new IntersectionObserver((es) => es.forEach((e) => e.isIntersecting && setI(+e.target.dataset.pg)), { root: track, threshold: 0.6 });
      // a scene plays its entrance the moment its page starts sliding in
      const io2 = new IntersectionObserver((es) => es.forEach((e) => e.isIntersecting && e.target.classList.add('in')), { root: track, threshold: 0.04 });
      pages.forEach((p) => { io.observe(p); io2.observe(p); });
      root.__ob = (i) => { setI(i); pages[i].scrollIntoView({ behavior: EM.st.static || EM.st.motion === 'reduced' ? 'auto' : 'smooth', inline: 'start', block: 'nearest' }); };
      setI(0);
      return () => { io.disconnect(); io2.disconnect(); };
    },
    acts: {
      next(el) { const root = el.closest('.scr'); if (E.ob >= OB.length - 1) EM.go('stage'); else root.__ob(E.ob + 1); },
      skip: () => EM.go('stage'),
    },
  });

  /* ═══════════ stage choice: each card is its own identity, with its two students ═══════════ */
  const duo = (st, on) => {
    const [a, b] = CAST(st);
    const m = st === 'g9' ? (on ? ['cheer', 'welcome'] : ['idle', 'idle']) : (on ? ['welcome', 'study'] : ['idle', 'study']);
    return `<span class="who">${CH(a, m[0], { size: 128, anim: on })}</span><span class="who">${CH(b, m[1], { size: 128, anim: on })}</span>`;
  };
  EM.reg({
    id: 'stage', sec: 'entry', ar: 'اختيار الصف', en: 'Choose your year', spec: 'SCR-ENT-03',
    render() {
      const th = EM.st.theme;
      const card = (st) => {
        const g9 = st === 'g9', on = EM.st.stage === st;
        const feats = g9 ? [['flame', t('مسار يومي', 'Daily path')], ['game', t('ألعاب', 'Games')], ['spark', t('رفيق يشجعك', 'A cheering companion')]] : [['calendar', t('خطة حتى الامتحان', 'Plan to exam day')], ['timer', t('امتحانات تجريبية', 'Mock exams')], ['trendup', t('جاهزية تقديرية', 'Estimated readiness')]];
        return `<button class="en-sc ${g9 ? 'lively' : 'calm'}" data-stage="${st}" data-theme="${th}" style="--pat:${PAT(th === 'dark' ? '#fff' : '#000')}" data-act="pick" data-v="${st}" aria-pressed="${on}">
          <span class="band">${g9 ? `<span class="fx f1">${ILL('star', { size: 40 })}</span><span class="fx f2">${ILL('gamepad', { size: 46 })}</span>` : `<span class="cdn"><b class="num">163</b>${t('يومًا للامتحان', 'days to the exam')}</span><span class="fx f1">${ILL('calendar', { size: 44 })}</span>`}<span class="duo" data-duo>${duo(st, on)}</span></span>
          <span class="tick">${ic('check', 's18')}</span>
          <span class="body"><span class="nm">${g9 ? t('التاسع', 'Grade 9') : t('البكالوريا', 'Baccalaureate')}</span><span class="sub">${g9 ? t('شهادة التعليم الأساسي', 'Basic education certificate') : t('الفرع العلمي', 'Scientific stream')}</span>
          <span class="feat">${feats.map(([i, l]) => ui.tag(l, 'line', i)).join('')}</span></span>
        </button>`;
      };
      return `${topBar()}<div class="scr-body">${head(t('الخطوة 1', 'Step 1'), t('في أي صف تدرس؟', 'Which year are you in?'), t('نجهّز المنهج والخطة والشكل على مقاسك. يمكنك التغيير لاحقًا من الإعدادات.', 'We tailor the curriculum, plan and look to you. You can change it later in Settings.'))}
        <div class="en-stage stagger">${card('g9')}${card('bac')}</div></div>
        <div class="scr-foot">${ui.btn(t('متابعة', 'Continue'), { block: true, size: 'lg', go: 'profile-new' })}</div>`;
    },
    acts: {
      pick(el) {
        const v = el.dataset.v; if (EM.st.stage === v) return;
        E.draft = null; EM.set({ stage: v }, { redraw: false }); // the app re-themes live; only the cards change
        el.closest('.scr').querySelectorAll('.en-sc').forEach((b) => { const on = b.dataset.v === v; b.setAttribute('aria-pressed', on); b.querySelector('[data-duo]').innerHTML = duo(b.dataset.v, on); });
        EM.buzz(8);
      },
    },
  });

  /* ═══════════ new profile: name + character ═══════════ */
  const chCard = (k, on) => { const C = CI(k); return `<button class="en-ch" data-act="char" data-v="${k}" aria-pressed="${on}"><span class="tick">${ic('check', 's16')}</span><span class="pv"><span class="who">${CH(k, on ? 'welcome' : 'idle', { size: 150, anim: on })}</span></span><b>${T(C)}</b><small>${T(C.d)}</small></button>`; };
  EM.reg({
    id: 'profile-new', sec: 'entry', ar: 'ملف جديد', en: 'New profile', spec: 'SCR-ENT-04', states: ['default', 'invalid-name'],
    render(p, c) {
      const d = draft(); const bad = c.state === 'invalid-name';
      const name = bad ? '@@' : d.name;
      return `${topBar()}<div class="scr-body">${stepsBar(2, flowN())}${head('', t('لنتعارف', "Let's meet"), t('اسمك يظهر داخل التطبيق فقط. لا حساب ولا كلمة مرور.', 'Your name shows inside the app only. No account, no password.'))}
        <div class="pad col gap5">
          <div class="field${bad ? ' err' : ''}" data-fld><label for="en-name">${t('ماذا نناديك؟', 'What should we call you?')}</label><input id="en-name" data-input="name" value="${EM.esc(name)}" maxlength="20" autocomplete="off" aria-invalid="${bad}" aria-describedby="en-name-h"><span class="help" id="en-name-h" data-help>${bad ? t('اكتب اسمًا من حرفين إلى 20 حرفًا، بلا رموز أو أرقام.', 'Use 2–20 letters, no symbols or digits.') : t('يمكنك تغييره متى شئت.', 'You can change it any time.')}</span></div>
          <div><span class="overline">${t('اختر شخصيتك', 'Choose your character')}</span>
            <div class="en-chs" role="radiogroup" aria-label="${t('اختر شخصيتك', 'Choose your character')}">${CAST(EM.st.stage).map((k) => chCard(k, d.char === k)).join('')}</div>
            <p class="t-micro c3 mt3">${t('ترافقك في الدروس وتتغير حالتها مع تقدّمك. تغيّرها متى شئت من «أنا».', 'It joins you in lessons and reacts as you progress. Change it any time in Me.')}</p></div>
        </div></div>
        <div class="scr-foot">${ui.btn(t('متابعة', 'Continue'), { block: true, size: 'lg', act: 'save' })}</div>`;
    },
    acts: {
      name(el) { draft().name = el.value; const f = el.closest('[data-fld]'); if (f.classList.contains('err')) { f.classList.remove('err'); el.setAttribute('aria-invalid', 'false'); f.querySelector('[data-help]').textContent = t('يمكنك تغييره متى شئت.', 'You can change it any time.'); } },
      char(el) {
        const d = draft(); d.char = el.dataset.v; EM.buzz(6);
        el.closest('.scr').querySelectorAll('.en-ch').forEach((b) => { const on = b === el; b.setAttribute('aria-pressed', on); b.querySelector('.who').innerHTML = CH(b.dataset.v, on ? 'welcome' : 'idle', { size: 150, anim: on }); });
      },
      save(el) {
        const s = el.closest('.scr'), inp = s.querySelector('#en-name'), d = draft(); d.name = inp.value.trim();
        if (!/^[\p{L}\s]{2,20}$/u.test(d.name)) { const f = s.querySelector('[data-fld]'); f.classList.add('err'); inp.setAttribute('aria-invalid', 'true'); f.querySelector('[data-help]').textContent = t('اكتب اسمًا من حرفين إلى 20 حرفًا، بلا رموز أو أرقام.', 'Use 2–20 letters, no symbols or digits.'); inp.focus(); return; }
        EM.st.avatar[EM.st.stage] = d.char;
        EM.go(EM.isBac() ? 'exam-date' : 'goal');
      },
    },
  });

  /* ═══════════ profile pick (shared device) ═══════════ */
  const PROFILES = [
    { name: A('نور', 'Nour'), stage: 'g9', own: true, sub: A('التاسع · 5 أيام متتالية', 'Grade 9 · 5-day streak') },
    { name: A('سامي', 'Sami'), stage: 'bac', own: true, sub: A('البكالوريا · 163 يومًا للامتحان', 'Baccalaureate · 163 days to the exam') },
    { name: A('ليان', 'Layan'), stage: 'g9', other: true, sub: A('التاسع · آخر دراسة قبل أسبوع', 'Grade 9 · last studied a week ago') },
  ];
  /* each profile shows the character its student picked: Nour and Sami follow the saved choice, Layan the other G9 character */
  const pchar = (pr) => { const mine = (EM.st.avatar && EM.st.avatar[pr.stage]) || DEF(pr.stage); return pr.other ? CAST(pr.stage).find((k) => k !== mine) || mine : mine; };
  EM.reg({
    id: 'profile-pick', sec: 'entry', ar: 'اختيار الملف', en: 'Choose a profile', spec: 'SCR-ENT-05',
    render() {
      const th = EM.st.theme;
      return `<div class="scr-body"><div class="en-brand">${ui.brand(52)}</div>${head('', t('من يدرس الآن؟', "Who's studying?"), t('الملفات محفوظة على هذا الجهاز فقط، ولكلٍّ تقدّمه وخطته.', 'Profiles live on this device only, each with its own progress and plan.'))}
        <div class="en-pgrid stagger">${PROFILES.map((pr, i) => `<button class="en-pt" data-stage="${pr.stage}" data-theme="${th}" data-act="pick" data-i="${i}"><span class="av">${ui.tag(pr.stage === 'bac' ? t('بكالوريا', 'BAC') : t('تاسع', 'G9'), 'pri')}<span class="who">${CH(pchar(pr), 'idle', { size: 116, anim: false })}</span></span><b>${T(pr.name)}</b><small>${T(pr.sub)}</small></button>`).join('')}
          <button class="en-pt add" data-go="stage"><span class="av"><span class="plus">${ic('userplus', 's24')}</span></span><b>${t('ملف جديد', 'New profile')}</b><small>${t('لأخ أو أخت على الجهاز نفسه', 'For a sibling on the same phone')}</small></button>
        </div>
        <div class="pad mt5">${ui.btn(t('تابع دون ملف', 'Continue without a profile'), { kind: 'txt', block: true, go: 'guest' })}</div></div>`;
    },
    acts: { pick(el) { const pr = PROFILES[+el.dataset.i]; EM.st.avatar[pr.stage] = pchar(pr); EM.set({ stage: pr.stage }, { redraw: false }); EM.reset('home', {}, 'up'); } },
  });

  /* ═══════════ guest ═══════════ */
  EM.reg({
    id: 'guest', sec: 'entry', ar: 'متابعة كضيف', en: 'Continue as guest', spec: 'SCR-ENT-06',
    render() {
      const pts = [['shieldcheck', t('تقدّمك يُحفظ على هذا الجهاز كأي ملف آخر.', 'Your progress is saved on this device like any profile.')], ['userplus', t('أنشئ ملفًا لاحقًا بضغطة، ويُنقل إليه كل ما أنجزته.', 'Create a profile later in one tap; everything you did moves with you.')], ['offline', t('لا شيء يُرسل إلى الإنترنت، لا الآن ولا لاحقًا.', 'Nothing is sent online, now or later.')]];
      return `${topBar()}<div class="scr-body"><div class="en-sw">${scene({ h: 220, cls: EM.isBac() ? 'calm' : '', char: CH(mine(), 'welcome', { size: 200 }), fx: [[ILL('shield', { size: 58 }), 'top:8px;left:4px'], [ILL('sparkle', { size: 34 }), 'top:70px;left:-4px']] })}</div>
        ${head('', t('ابدأ دون ملف', 'Start without a profile'), t('جرّب التطبيق مباشرة، ثم قرّر.', 'Try the app right away, decide later.'))}
        <div class="list stagger">${pts.map(([i, s]) => ui.li({ icon: i, title: s, chev: false })).join('')}</div></div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('ابدأ كضيف', 'Start as guest'), { block: true, size: 'lg', act: 'go' })}${ui.btn(t('أنشئ ملفًا بدلًا من ذلك', 'Create a profile instead'), { kind: 'txt', block: true, go: 'profile-new' })}</div></div>`;
    },
    acts: { go: () => EM.go('goal') },
  });

  /* ═══════════ daily goal ═══════════ */
  EM.reg({
    id: 'goal', sec: 'entry', ar: 'الهدف اليومي', en: 'Daily goal', spec: 'SCR-ENT-07',
    render() {
      const bac = EM.isBac(), cur = E.goal[EM.st.stage];
      const opts = bac
        ? [[5, A('مراجعة سريعة', 'Quick review'), A('بطاقات المراجعة المستحقة', 'Due review cards')], [10, A('محطة ومراجعة', 'A station and review'), A('للأيام المزدحمة', 'For busy days')], [15, A('منتظم', 'Steady'), A('محطتان تقريبًا', 'About two stations')], [25, A('جلسة تركيز كاملة', 'One full focus session'), A('الأنسب لخطة الامتحان', 'Best for the exam plan')]]
        : [[5, A('محطة واحدة', 'One station'), A('خفيف', 'Light')], [10, A('محطتان', 'Two stations'), A('الأكثر اختيارًا', 'Most chosen')], [15, A('3 محطات', '3 stations'), A('جاد', 'Serious')], [25, A('5 محطات', '5 stations'), A('مكثف', 'Intense')]];
      return `${topBar()}<div class="scr-body">${stepsBar(bac ? 4 : 3, flowN())}${head('', bac ? t('كم دقيقة تدرس يوميًا؟', 'How many minutes a day?') : t('كم محطة في اليوم؟', 'How many stations a day?'), bac ? t('هدف صغير ثابت أفضل من جلسة طويلة متقطعة. تُبنى خطتك حتى الامتحان على هذا الرقم.', 'A small steady goal beats long irregular sessions. Your plan to the exam is built on it.') : t('اختر ما يناسبك. السلسلة تُحسب لأي يوم تنجز فيه هدفك.', 'Pick what suits you. Your streak counts any day you meet it.'), ILL(bac ? 'timer' : 'target', { size: 84 }))}
        <div class="en-opts stagger" role="radiogroup">${opts.map(([v, a, b]) => `<button class="en-opt" role="radio" data-act="pick" data-v="${v}" aria-pressed="${v === cur}"><span class="v"><b>${v}</b><small>${t('دقيقة', 'min')}</small></span><span class="tx"><b>${T(a)}</b><small>${T(b)}</small></span><span class="radio"></span></button>`).join('')}</div>
        <div class="list mt5"><div class="li">${ic('bell', 's24 cp')}<span class="tx"><b>${t('تذكير يومي', 'Daily reminder')}</b><small>${E.remind ? t('كل يوم الساعة', 'Every day at') + ' <span class="num">17:30</span>' : t('متوقف', 'Off')}</small></span><span class="end">${ui.sw(E.remind, 'remind', t('تذكير يومي', 'Daily reminder'))}</span></div>
          ${ui.li({ icon: 'info', sm: true, tile: 'mute', title: t('لماذا نطلب إذن الإشعارات؟', 'Why do we ask for notifications?'), go: 'sys-notify' })}</div></div>
        <div class="scr-foot">${ui.btn(t('متابعة', 'Continue'), { block: true, size: 'lg', go: 'placement' })}</div>`;
    },
    acts: {
      pick(el) { E.goal[EM.st.stage] = +el.dataset.v; el.closest('[role=radiogroup]').querySelectorAll('.en-opt').forEach((b) => b.setAttribute('aria-pressed', b === el)); },
      remind() { E.remind = !E.remind; EM.refresh(); },
    },
  });

  /* ═══════════ exam date (BAC) ═══════════ */
  EM.reg({
    id: 'exam-date', sec: 'entry', ar: 'موعد الامتحان', en: 'Exam date', stages: ['bac'], alt: 'goal', spec: 'SCR-ENT-08',
    render() {
      const ex = E.exam, m = ex.m;
      const first = (new Date(Date.UTC(2027, m, 1)).getUTCDay() + 1) % 7; // Saturday-first week
      const nd = new Date(Date.UTC(2027, m + 1, 0)).getUTCDate();
      const wd = EM.st.lang === 'ar' ? ['س', 'ح', 'ن', 'ث', 'ر', 'خ', 'ج'] : ['Sa', 'Su', 'Mo', 'Tu', 'We', 'Th', 'Fr'];
      const cells = Array.from({ length: first }, () => '<span></span>').join('') + Array.from({ length: nd }, (_, i) => { const d = i + 1, w = (first + i) % 7; return `<button class="dy${!ex.unknown && d === ex.d ? ' sel' : ''}${w === 6 ? ' fri' : ''}" data-act="day" data-v="${d}" aria-pressed="${!ex.unknown && d === ex.d}" aria-label="${d} ${MONTHS[EM.st.lang][m]}">${d}</button>`; }).join('');
      const days = daysTo(ex.m, ex.d);
      return `${topBar()}<div class="scr-body">${stepsBar(3, 5)}${head('', t('متى امتحانك؟', 'When is your exam?'), t('نرتّب خطتك بالعكس من هذا اليوم: ما يجب إنهاؤه كل أسبوع حتى الامتحان.', 'We plan backwards from this day: what to finish each week until the exam.'))}
        <div class="en-cd" style="--pat:${PAT()}"><div class="big num">${ex.unknown ? '≈ 160' : days}</div><div class="tx"><b>${t('يومًا متبقيًا', 'days left')}</b><small>${ex.unknown ? t('تقدير من موعد العام الماضي، غيّره حين يُعلَن', "Estimated from last year's date; change it once announced") : examLabel()}</small></div>${ILL('calendar', { size: 68 })}</div>
        <div class="en-cal"><div class="mh">${ui.ibtn('chevB', { act: 'mon', data: { d: '-1' }, label: t('الشهر السابق', 'Previous month'), disabled: m <= 3 })}<b>${MONTHS[EM.st.lang][m]} <span class="num">2027</span></b>${ui.ibtn('chevF', { act: 'mon', data: { d: '1' }, label: t('الشهر التالي', 'Next month'), disabled: m >= 6 })}</div>
          <div class="g">${wd.map((x) => `<span class="wd">${x}</span>`).join('')}${cells}</div></div>
        <div class="pad mt3"><button class="en-opt" data-act="unknown" aria-pressed="${ex.unknown}"><span class="itile sm mute">${ic('help', 's20')}</span><span class="tx"><b>${t('لا أعرف الموعد بعد', "I don't know the date yet")}</b><small>${t('نستخدم تقديرًا ونذكّرك بتحديثه', "We'll use an estimate and remind you to update it")}</small></span><span class="radio"></span></button></div></div>
        <div class="scr-foot">${ui.btn(t('متابعة', 'Continue'), { block: true, size: 'lg', go: 'goal' })}</div>`;
    },
    acts: {
      day(el) { E.exam.d = +el.dataset.v; E.exam.unknown = false; EM.refresh(); },
      mon(el) { E.exam.m = Math.max(3, Math.min(6, E.exam.m + +el.dataset.d)); E.exam.d = Math.min(E.exam.d, new Date(Date.UTC(2027, E.exam.m + 1, 0)).getUTCDate()); EM.refresh(); },
      unknown() { E.exam.unknown = !E.exam.unknown; if (E.exam.unknown) { E.exam.m = 4; E.exam.d = 17; } EM.refresh(); },
    },
  });

  /* ═══════════ placement (optional) ═══════════ */
  const PLQ = {
    g9: [
      { q: A('اختزل الكسر', 'Reduce the fraction'), m: '\\frac{12}{18}', o: ['\\frac{2}{3}', '\\frac{6}{9}', '\\frac{3}{2}'] },
      { q: A('احسب', 'Compute'), m: '\\sqrt{9+16}', o: ['5', '7', '25'] },
      { q: A('انشر', 'Expand'), m: '(x-2)^{2}', o: ['x^{2}-4x+4', 'x^{2}-4', 'x^{2}+4'] },
      { q: A('حلول المعادلة', 'Solutions of'), m: 'x^{2}-7x+12=0', o: ['3,\\ 4', '-3,\\ -4', '7,\\ 12'] },
    ],
    bac: [
      { q: A('احسب النهاية', 'Compute the limit'), m: '\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}', o: ['4', '0', '\\infty'] },
      { q: A('إذا كان f(x) = x³ + 2x فإن', 'If f(x) = x³ + 2x then'), m: "f'(2)=\\,?", o: ['14', '12', '10'] },
      { q: A('احسب التكامل', 'Compute the integral'), m: '\\int_{0}^{2}3x^{2}\\,dx', o: ['8', '12', '6'] },
      { q: A('طويلة العدد العقدي', 'Modulus of'), m: '3+4i', o: ['5', '7', '25'] },
    ],
  };
  EM.reg({
    id: 'placement', sec: 'entry', ar: 'تحديد المستوى', en: 'Placement', spec: 'SCR-ENT-09', states: ['default', 'success'],
    render(p, c) {
      const qs = PLQ[EM.st.stage], pl = E.pl, bac = EM.isBac();
      if (c.state === 'success') {
        const rows = bac
          ? [[4, A('النهايات عند اللانهاية', 'Limits at infinity'), A('متقنة · تجاوزتها', 'Mastered · skipped')], [3, A('العدد المشتق', 'The derivative'), A('ثابتة', 'Proficient')], [2, A('إزالة عدم التعيين 0/0', 'Removing 0/0'), A('تبدأ من هنا', 'You start here'), 1], [0, A('المقارب المائل', 'Oblique asymptote'), A('لاحقًا', 'Later')]]
          : [[4, A('طبيعة الأعداد', 'Kinds of numbers'), A('متقنة · تجاوزتها', 'Mastered · skipped')], [3, A('القواسم المشتركة', 'Common divisors'), A('ثابتة', 'Proficient')], [1, A('كسور مختزلة', 'Reduced fractions'), A('تبدأ من هنا', 'You start here'), 1], [0, A('الجذر التربيعي', 'Square root'), A('لاحقًا', 'Later')]];
        return `${topBar()}<div class="scr-body"><div class="en-sw">${scene({ h: 200, cw: '78%', tone: 'var(--ok)', cls: bac ? 'calm' : '', char: CH(mine(), 'correct', { size: 190 }), fx: [[ILL('skillmap', { size: 56 }), 'top:12px;left:4px']] })}</div>${head(t('النتيجة', 'Result'), bac ? t('تبدأ من: إزالة عدم التعيين', 'You start at: removing 0/0') : t('تبدأ من: كسور مختزلة', 'You start at: reduced fractions'), t('فتحنا لك ما تعرفه، وما زال بإمكانك العودة لأي محطة سابقة.', 'We opened what you already know; you can still revisit any earlier station.'))}
          <div class="pad en-res stagger">${rows.map(([l, a, b, here]) => `<div class="card row${here ? ' en-here' : ''}">${ui.mg(l, 32)}<div class="grow"><b class="t-label">${T(a)}</b><p class="t-micro c2">${T(b)}</p></div>${here ? ui.tag(t('هنا', 'Here'), 'pri', 'pin') : ''}</div>`).join('')}</div>
          <p class="pad t-micro c3 mt4">${t('نتيجة تقريبية من 4 أسئلة، وتتحسن مع كل محطة تحلّها.', 'An estimate from 4 questions; it improves with every station you solve.')}</p></div>
          <div class="scr-foot">${ui.btn(t('متابعة', 'Continue'), { block: true, size: 'lg', go: 'ready' })}</div>`;
      }
      if (pl.i < 0 || pl.i >= qs.length) {
        return `${topBar()}<div class="scr-body">${stepsBar(flowN(), flowN())}<div class="en-sw">${scene({ h: 220, tone: 'var(--hint)', cls: bac ? 'calm' : '', char: CH(mine(), 'think', { size: 200 }), fx: [[ILL('target', { size: 62 }), 'top:6px;left:0'], [ILL('puzzle', { size: 46 }), 'bottom:18px;left:-6px']] })}</div>${head(t('اختياري', 'Optional'), t('هل نبدأ من حيث تقف؟', 'Start where you are?'), t('4 أسئلة قصيرة تحدد أين تبدأ، فلا تعيد ما تعرفه. بلا علامات ولا وقت.', '4 short questions find where to start, so you skip what you know. No marks, no timer.'))}
          <div class="en-meta pad"><span>${ic('clock', 's18')} ${t('دقيقتان تقريبًا', 'About 2 minutes')}</span><span>${ic('help', 's18')} ${t('«لا أعرف» مسموحة', '"I don\'t know" is fine')}</span></div></div>
          <div class="scr-foot"><div class="col gap2">${ui.btn(t('ابدأ الأسئلة', 'Start the questions'), { block: true, size: 'lg', act: 'start' })}${ui.btn(t('تخطَّ وابدأ من أول الوحدة', 'Skip, start at the unit beginning'), { kind: 'txt', block: true, act: 'skip' })}</div></div>`;
      }
      const q = qs[pl.i];
      return `<div class="player-top">${ui.ibtn('close', { act: 'skip', label: t('إنهاء', 'Stop') })}<div class="seg">${qs.map((_, k) => `<i class="${k < pl.i ? 'done' : k === pl.i ? 'now' : ''}"></i>`).join('')}</div><span class="num c3 t-label-s">${pl.i + 1}/${qs.length}</span></div>
        <div class="scr-body"><div class="q-area en-q stagger" key="${pl.i}"><span class="kind-pill t-micro c3">${t('تحديد المستوى · بلا علامات', 'Placement · no marks')}</span><p class="q-text mt2">${T(q.q)}</p><div class="q-math">${MB(q.m)}</div>
          <div class="opts mt4">${q.o.map((o, k) => `<button class="opt" data-act="ans" data-v="${k}">${M(o)}</button>`).join('')}</div></div></div>
        <div class="scr-foot">${ui.btn(t('لا أعرف', "I don't know"), { kind: 'out', block: true, act: 'ans', data: { v: '-1' } })}</div>`;
    },
    acts: {
      start() { E.pl = { i: 0, a: [] }; EM.refresh(); },
      skip() { E.pl = { i: -1, a: [] }; EM.go('ready'); },
      ans(el) {
        el.setAttribute('aria-pressed', 'true');
        const nx = () => { E.pl.a.push(+el.dataset.v); E.pl.i++; if (E.pl.i >= PLQ[EM.st.stage].length) { E.pl.i = -1; EM.st.state = 'success'; } EM.refresh(); };
        EM.st.static ? nx() : setTimeout(nx, 200);
      },
    },
  });

  /* ═══════════ ready ═══════════ */
  EM.reg({
    id: 'ready', sec: 'entry', ar: 'كل شيء جاهز', en: 'All set', spec: 'SCR-ENT-10',
    render() {
      const bac = EM.isBac(), d = draft();
      const rows = [
        ['book', t('الصف', 'Year'), bac ? t('البكالوريا · العلمي', 'Baccalaureate · science') : t('التاسع', 'Grade 9')],
        bac ? ['calendar', t('الامتحان', 'Exam'), E.exam.unknown ? t('تقديري: منتصف أيار', 'Estimate: mid-May') : `${examLabel()} · <span class="num">${daysTo(E.exam.m, E.exam.d)}</span> ${t('يومًا', 'days')}`] : null,
        ['target', t('الهدف اليومي', 'Daily goal'), `<span class="num">${E.goal[EM.st.stage]}</span> ${t('دقيقة', 'min')}`],
        ['bell', t('التذكير', 'Reminder'), E.remind ? '<span class="num">17:30</span>' : t('متوقف', 'Off')],
        ['pin', t('البداية', 'Start'), bac ? t('إزالة عدم التعيين 0/0', 'Removing 0/0') : t('كسور مختزلة', 'Reduced fractions')],
      ].filter(Boolean);
      const fx = bac ? [[ILL('plan', { size: 58 }), 'top:10px;left:2px']] : [[ILL('rocket', { size: 62 }), 'top:4px;left:0'], [ILL('star', { size: 38 }), 'top:22px;right:6px'], [ILL('medal', { size: 46 }), 'bottom:20px;left:-8px']];
      return `<div class="scr-body"><div class="en-ready">${scene({ h: 236, cls: bac ? 'calm' : '', char: CH(d.char || mine(), bac ? 'success' : 'celebrate', { size: 210 }), fx })}
        <h1>${t(`جاهز يا ${EM.esc(d.name)}`, `All set, ${EM.esc(d.name)}`)}</h1><p class="c2 t-body-s" style="max-width:30ch">${bac ? t('خطتك حتى الامتحان جاهزة. نبدأ اليوم بمحطة قصيرة.', 'Your plan to the exam is ready. We start today with a short station.') : t('مسارك جاهز. أول محطة تستغرق 10 دقائق تقريبًا.', 'Your path is ready. The first station takes about 10 minutes.')}</p></div>
        <div class="list en-sum stagger">${rows.map(([i, a, b]) => `<div class="li">${ic(i, 's20')}<span class="tx"><b>${a}</b></span><span class="end" style="color:var(--ink)">${b}</span></div>`).join('')}</div>
        <p class="pad t-micro c3 mt3" style="text-align:center">${t('تغيّر كل هذا لاحقًا من «أنا» ← الإعدادات.', 'Change any of this later in Me → Settings.')}</p></div>
        <div class="scr-foot">${ui.btn(t('إلى الرئيسية', 'Go to Home'), { block: true, size: 'lg', act: 'home', iconEnd: 'chevF' })}</div>`;
    },
    mount() { if (!EM.isBac()) setTimeout(() => ui.confetti(18), 300); },
    acts: { home: () => EM.reset('home', {}, 'up') },
  });

  /* ═══════════ legacy import ═══════════ */
  EM.reg({
    id: 'legacy-import', sec: 'entry', ar: 'استيراد نسخة قديمة', en: 'Import an old backup', spec: 'SCR-ENT-11', states: ['default', 'error'],
    render(p, c) {
      if (c.state === 'error') return ui.page({ title: t('استيراد نسخة', 'Import a backup'), body: ui.empty({ art: `<div class="art art-hero">${ILL('empty-box', { size: 132 })}</div>`, title: t('هذا الملف لا يمكن استيراده', "This file can't be imported"), body: t('الملف تالف أو ليس نسخة احتياطية من EN.MATH. لم يتغير شيء في بياناتك الحالية.', "The file is damaged or isn't an EN.MATH backup. Nothing in your current data changed."), btn: { label: t('اختر ملفًا آخر', 'Choose another file'), act: 'retry', icon: 'folder' }, btn2: { label: t('عودة', 'Go back'), back: true } }) + `<div class="pad"><div class="banner">${ic('info', 's20')}<div class="grow t-label-s">${t('ملفات النسخ تنتهي بـ <span dir="ltr">.enm</span> وتُحفظ عادة في مجلد التنزيلات.', 'Backup files end in <span dir="ltr">.enm</span> and usually sit in Downloads.')}</div></div></div>` });
      if (!p.step) {
        return ui.page({ title: t('استيراد نسخة', 'Import a backup'), body: `${head('', t('انقل تقدّمك من نسخة سابقة', 'Bring your progress from an older version'), t('اختر ملف النسخة الاحتياطية من جهازك. نعرض محتواه قبل أي تغيير.', 'Pick the backup file on your phone. We show what is inside before changing anything.'))}
          <button class="en-drop" data-act="pick">${ILL('backpack', { size: 104 })}<b>${t('اختر ملف النسخة', 'Choose the backup file')}</b><span class="t-micro c3">${t('يفتح منتقي الملفات في النظام · <span dir="ltr">.enm</span>', 'Opens the system file picker · <span dir="ltr">.enm</span>')}</span></button>
          <div class="pad mt5"><div class="banner">${ic('shield', 's20')}<div class="grow t-label-s">${t('الاستيراد يقرأ الملف فقط ولا يرسله إلى أي مكان.', 'Import only reads the file; it never sends it anywhere.')}</div></div></div>` });
      }
      return ui.page({ title: t('معاينة النسخة', 'Backup preview'), body: `<div class="pad col gap4">
          <div class="card en-file"><span class="ext">ENM</span><div class="grow"><b class="t-label" dir="ltr" style="display:block;text-align:start;overflow-wrap:anywhere">enmath-backup-2026-11-30.enm</b><span class="t-micro c2">${t('2.4 ميغابايت · الإصدار 0.7 · 30 تشرين الثاني', '2.4 MB · version 0.7 · 30 November')}</span></div>${ic('check', 's20 cok')}</div>
          <div><span class="overline">${t('ما في داخلها', "What's inside")}</span><div class="en-kv mt2"><div><b class="num">${T(EM.me().name)}</b><small>${EM.isBac() ? t('البكالوريا', 'Baccalaureate') : t('التاسع', 'Grade 9')}</small></div><div><b class="num">214</b><small>${t('إجابة', 'answers')}</small></div><div><b class="num">38</b><small>${t('خطأ في الدفتر', 'notebook mistakes')}</small></div><div><b class="num">6</b><small>${t('مهارات متقنة', 'mastered skills')}</small></div></div></div>
          <div><span class="overline">${t('كيف نضيفها؟', 'How to add it?')}</span><div class="col gap2 mt2" role="radiogroup">${[['merge', t('ادمجها مع بياناتي', 'Merge with my data'), t('نحتفظ بالأحدث لكل مهارة. موصى به.', 'We keep the newest for each skill. Recommended.')], ['replace', t('استبدل بياناتي بها', 'Replace my data'), t('تُحفظ نسخة من بياناتك الحالية أولًا.', 'A copy of your current data is saved first.')]].map(([k, a, b]) => `<button class="en-opt" role="radio" data-act="mode" data-v="${k}" aria-pressed="${E.legacy === k}"><span class="tx"><b>${a}</b><small>${b}</small></span><span class="radio"></span></button>`).join('')}</div></div>
        </div>`, foot: ui.btn(t('استورد', 'Import'), { block: true, size: 'lg', go: 'migrating', icon: 'download' }) });
    },
    acts: {
      pick: () => { EM.toast(t('يفتح منتقي الملفات في النظام…', 'Opening the system file picker…'), { icon: 'folder', ms: 1200 }); setTimeout(() => EM.go('legacy-import', { step: 2 }, { replace: true, anim: 'fwd' }), EM.st.static ? 0 : 700); },
      mode(el) { E.legacy = el.dataset.v; el.parentNode.querySelectorAll('.en-opt').forEach((b) => b.setAttribute('aria-pressed', b === el)); },
      retry: () => { EM.st.state = 'default'; EM.go('legacy-import', {}, { replace: true, anim: 'none' }); },
    },
  });

  /* ═══════════ migrating ═══════════ */
  const MIG = [A('قراءة الملف', 'Reading the file'), A('التحقق من سلامته', 'Checking integrity'), A('نقل التقدّم والمهارات', 'Moving progress & skills'), A('نقل الأخطاء والمراجعات', 'Moving mistakes & reviews'), A('اللمسات الأخيرة', 'Finishing up')];
  const RG = 2 * Math.PI * 68;
  const migSteps = (v, err) => { const at = err ? 2 : Math.min(4, Math.floor(v / 20)); return MIG.map((s, i) => { const cls = i < at ? 'done' : i === at ? (err ? 'bad' : 'now') : 'todo'; return `<div class="s ${cls}"><span class="n">${cls === 'done' ? ic('check', 's16') : cls === 'now' ? '<span class="spinner"></span>' : cls === 'bad' ? ic('close', 's16') : i + 1}</span>${T(s)}</div>`; }).join(''); };
  const migBody = (v, err) => `<div class="en-mig"><div class="en-mig-art${err ? ' bad' : ''}">${err ? '' : `<svg class="rg" viewBox="0 0 148 148" aria-hidden="true"><circle cx="74" cy="74" r="68" class="trk" stroke-width="6"/><circle cx="74" cy="74" r="68" class="val" stroke-width="6" data-rg stroke-dasharray="${(v / 100) * RG} ${RG}"/></svg>`}${ILL(err ? 'shield' : 'update', { size: 96 })}${err ? `<span class="bdg">${ic('alert', 's20')}</span>` : ''}</div>
      ${err ? '' : `<span class="pc" data-pc>${Math.round(v)}%</span>`}<h1 class="t-h1">${err ? t('توقّف النقل', 'The move stopped') : t('ننقل بياناتك', 'Moving your data')}</h1><p class="c2 t-body-s" style="max-width:30ch">${err ? t('توقف عند الخطوة 3. بياناتك القديمة سليمة ولم يتغير شيء.', 'It stopped at step 3. Your old data is intact and nothing changed.') : t('لا تغلق التطبيق. لا يُحذف شيء قبل اكتمال النقل.', "Keep the app open. Nothing is deleted until the move completes.")}</p>
      ${err ? '' : `<div style="width:100%;margin-top:var(--s2)" data-bar>${ui.bar(v / 100)}</div>`}</div>
      <div class="en-ms" data-steps>${migSteps(v, err)}</div>`;
  EM.reg({
    id: 'migrating', sec: 'entry', ar: 'نقل البيانات', en: 'Migrating data', modal: true, spec: 'SCR-ENT-12', states: ['default', 'success', 'error'],
    render(p, c) {
      if (c.state === 'success') return `<div class="scr-body"><div class="en-cel stagger">${scene({ h: 224, tone: 'var(--ok)', cls: EM.isBac() ? 'calm' : '', char: CH(mine(), EM.isBac() ? 'success' : 'celebrate', { size: 200 }), fx: EM.isBac() ? [[ILL('shield', { size: 52 }), 'top:10px;left:2px']] : [[ILL('confetti', { size: 62 }), 'top:0;left:0'], [ILL('star', { size: 40 }), 'top:18px;right:4px']] })}<h1 class="t-h1">${t('انتقل كل شيء', 'Everything moved')}</h1><p class="c2 t-body-s" style="max-width:30ch">${t('تقدّمك وأخطاؤك ومراجعاتك هنا الآن، كما تركتها.', 'Your progress, mistakes and reviews are here now, as you left them.')}</p>${ui.stat3([{ v: '214', l: t('إجابة', 'answers'), icon: 'check', cls: 'cok' }, { v: '38', l: t('خطأ', 'mistakes'), icon: 'wrench', cls: 'cacc' }, { v: '6', l: t('متقنة', 'mastered'), icon: 'star', cls: 'cgold' }])}</div></div><div class="scr-foot">${ui.btn(t('إلى الرئيسية', 'Go to Home'), { block: true, size: 'lg', act: 'home' })}</div>`;
      if (c.state === 'error') return `<div class="scr-body" style="padding-top:var(--inset-top)">${migBody(46, true)}</div><div class="scr-foot"><div class="col gap2">${ui.btn(t('أعد المحاولة', 'Try again'), { block: true, size: 'lg', act: 'again', icon: 'refresh' })}${ui.btn(t('احفظ تقريرًا في ملف', 'Save a report to a file'), { kind: 'txt', block: true, act: 'report' })}</div></div>`;
      return `<div class="scr-body" style="padding-top:var(--inset-top)"><div data-mig>${migBody(EM.st.static ? 58 : 4)}</div></div>`;
    },
    mount(root, p, c) {
      if (c.state !== 'default' || EM.st.static) return;
      let v = 4, at = 0; const box = root.querySelector('[data-mig]');
      const pc = box.querySelector('[data-pc]'), rg = box.querySelector('[data-rg]'), bar = box.querySelector('[data-bar]'), steps = box.querySelector('[data-steps]');
      const iv = setInterval(() => {
        v = Math.min(100, v + 1.6);
        pc.textContent = Math.round(v) + '%'; rg.setAttribute('stroke-dasharray', `${(v / 100) * RG} ${RG}`); bar.innerHTML = ui.bar(v / 100);
        const nat = Math.min(4, Math.floor(v / 20)); if (nat !== at) { at = nat; steps.innerHTML = migSteps(v); }
        if (v >= 100) { clearInterval(iv); setTimeout(() => { if (EM.cur().id === 'migrating') { EM.st.state = 'success'; EM.refresh(); EM.post({ type: 'screen', id: 'migrating', state: 'success' }); } }, 350); }
      }, 70);
      return () => clearInterval(iv);
    },
    acts: {
      home: () => EM.reset('home', {}, 'down'),
      again: () => { EM.st.state = 'default'; EM.refresh(); },
      report: () => EM.toast(t('حُفظ التقرير في التنزيلات', 'Report saved to Downloads'), { icon: 'download' }),
    },
  });
})();
