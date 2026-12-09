/* Tools: SCR-TOL-01 hub · 02 scientific calculator · 03 math keyboard · 04 solver input · 05 solution & why
   · 06 check my solution · 07 unsupported · 08 graph lab · 10 history & saved.
   Learning-first: exact answers first, steps before answers, the student's own work checked before any solution is shown. */
(function () {
  const { t, AR, M, frame, topbar, btn, chip, ico, icoFill, register, companion } = K;

  /* ---------- scoped styles (every selector starts with a tl- class) ---------- */
  document.head.insertAdjacentHTML('beforeend', `<style id="tl-style">
  .tl-ltr { direction: ltr; unicode-bidi: isolate; }
  .tl-pw { display: inline-block; white-space: nowrap; }
  .tl-ic { display: inline-grid; place-items: center; flex: none; }
  /* calculator display */
  .tl-cd { height: 100%; display: flex; flex-direction: column; padding: 0 20px 12px; position: relative; border-top: 1px solid var(--outlineVariant); }
  .tl-cd .tl-paper { position: absolute; inset: 0; opacity: .55; -webkit-mask-image: linear-gradient(to bottom, #000, transparent 75%); mask-image: linear-gradient(to bottom, #000, transparent 75%); }
  .tl-cmode { position: relative; display: flex; align-items: center; justify-content: space-between; gap: 8px; }
  .tl-seg { display: inline-flex; padding: 3px; border-radius: 22px; background: var(--surfaceContainer); box-shadow: inset 0 0 0 1px var(--outlineVariant); }
  .tl-seg > span { min-height: 42px; min-width: 48px; padding: 0 14px; border-radius: 19px; display: inline-flex; align-items: center; gap: 6px; font-weight: 600; font-size: var(--s13); color: var(--onSurfaceVariant); white-space: nowrap; }
  .tl-seg > span.on { background: var(--surface); color: var(--onSurface); box-shadow: 0 1px 3px rgba(0,0,0,.12), inset 0 0 0 1px var(--outlineVariant); }
  .tl-seg > span .g { font-family: var(--font-math); font-size: var(--s16); font-weight: 500; color: var(--primary); }
  .tl-ang { direction: ltr; display: inline-flex; align-items: center; gap: 2px; padding: 3px; border-radius: 22px; box-shadow: inset 0 0 0 1px var(--outlineVariant); }
  .tl-ang > span { min-height: 42px; min-width: 48px; display: grid; place-items: center; padding: 0 8px; border-radius: 19px; font: 600 var(--s12_5) Inter; letter-spacing: .06em; color: var(--onSurfaceVariant); }
  .tl-ang > span.on { background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .tl-tape { position: relative; flex: 1; min-height: 0; display: flex; flex-direction: column; justify-content: flex-end; gap: 0; direction: ltr; text-align: right; overflow: hidden; margin-top: 0; -webkit-mask-image: linear-gradient(to bottom, transparent, #000 22px); mask-image: linear-gradient(to bottom, transparent, #000 22px); }
  .tl-tline { display: flex; justify-content: flex-end; align-items: center; gap: 10px; min-height: 48px; font-size: var(--s16); flex: none; }
  .tl-tline .math { color: var(--onSurfaceVariant); }
  .tl-tline .tl-tres { color: var(--onSurface); }
  .tl-expr { position: relative; direction: ltr; text-align: right; font-size: var(--s24); margin-top: 6px; padding-top: 8px; border-top: 1px dashed var(--outlineVariant); min-height: 44px; margin-bottom: 10px; display: flex; justify-content: flex-end; align-items: center; }
  .tl-res { position: relative; direction: ltr; display: flex; justify-content: flex-end; align-items: center; font-size: var(--s40); line-height: 1.1; min-height: 60px; }
  .tl-res .math { font-weight: 500; }
  .tl-res .tl-eqs { color: var(--onSurfaceVariant); font-weight: 400; margin-right: .25em; }
  .tl-meta { position: relative; display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-top: 8px; direction: ltr; }
  .tl-approx { display: inline-flex; align-items: center; gap: 6px; min-height: 36px; padding: 0 12px; border-radius: 18px; background: var(--surfaceContainer); font-size: var(--s16); }
  .tl-approx .lab { font-family: var(--font-text); font-size: var(--s12_5); color: var(--onSurfaceVariant); font-weight: 500; }
  .tl-act { display: inline-flex; align-items: center; gap: 6px; min-height: 48px; padding: 0 14px; border-radius: 24px; font-weight: 600; font-size: var(--s14); background: var(--primaryContainer); color: var(--onPrimaryContainer); white-space: nowrap; }
  .tl-act.ghost { background: transparent; color: var(--primary); box-shadow: inset 0 0 0 1.5px var(--outline); }
  .tl-act svg { width: 20px; height: 20px; }
  .tl-hist { display: inline-flex; align-items: center; gap: 6px; min-height: 36px; padding: 0 14px; border-radius: 18px; background: var(--surface); box-shadow: inset 0 0 0 1px var(--outlineVariant); font-size: var(--s12_5); font-weight: 600; color: var(--onSurfaceVariant); }
  .tl-cur { display: inline-block; width: 2px; height: 1.05em; background: var(--primary); margin-left: 2px; border-radius: 1px; }
  .tl-bad { border-radius: 8px; padding: 0 .12em; background: var(--incorrectContainer); text-decoration: underline wavy var(--incorrect); text-decoration-thickness: 1.5px; text-underline-offset: 6px; }
  .tl-err { position: relative; margin-top: 10px; padding: 14px 16px; border-radius: var(--r-md); background: var(--surfaceContainer); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--incorrect) 35%, transparent); }
  /* keypads (key glyphs keep a fixed size at 200%: a calculator key is a control, not running text) */
  .tl-kp { direction: ltr; background: var(--surfaceContainer); padding: 10px 12px 12px; border-radius: 24px 24px 0 0; }
  .tl-kgrid { display: grid; gap: 6px; }
  .tl-kgrid + .tl-kgrid { margin-top: 10px; }
  .tl-k { height: 48px; border-radius: 14px; background: var(--surface); color: var(--onSurface); display: grid; place-items: center; box-shadow: 0 1px 0 var(--outlineVariant), inset 0 0 0 1px color-mix(in srgb, var(--outlineVariant) 55%, transparent); font: 400 23px var(--font-math); line-height: 1; position: relative; }
  .tl-k.big { height: 54px; }
  .tl-k.fn { background: var(--surfaceContainerHigh); box-shadow: none; font: 400 18px var(--font-math); }
  .tl-k.op { background: color-mix(in srgb, var(--primary) 12%, var(--surface)); color: var(--primary); font-size: 25px; }
  .tl-k.ut { background: var(--surfaceContainerHigh); box-shadow: none; color: var(--onSurface); font: 600 15px Inter; }
  .tl-k.ac { background: var(--secondaryContainer); color: var(--onSecondaryContainer); box-shadow: none; font: 700 15px Inter; }
  .tl-k.eq { background: var(--primary); color: var(--onPrimary); box-shadow: 0 2px 0 color-mix(in srgb, var(--primary) 60%, #000); font-size: 28px; }
  .tl-k.eq.txt { font: 600 15px var(--font-text); display: flex; gap: 6px; flex-direction: column; justify-content: center; }
  .tl-k.dim { opacity: .4; }
  .tl-k.w2 { grid-column: span 2; }
  .tl-k.h2 { grid-row: span 2; height: auto; }
  .tl-k.press { box-shadow: inset 0 0 0 2.5px var(--primary); background: var(--primaryContainer); }
  .tl-k sup { font-size: 13px; vertical-align: 9px; line-height: 0; margin-left: 1px; }
  .tl-k sub { font-size: 13px; vertical-align: -5px; line-height: 0; }
  .tl-k i { font-style: italic; }
  .tl-k .sm { font-size: 16px; }
  .tl-k .in { font: 600 14px Inter; }
  .tl-bx { display: inline-block; width: .5em; height: .62em; border: 1.5px solid currentColor; border-radius: 2px; opacity: .75; vertical-align: middle; }
  .tl-kfrac { display: inline-flex; flex-direction: column; align-items: center; gap: 2px; }
  .tl-kfrac b { display: block; width: 18px; height: 1.5px; background: currentColor; }
  .tl-ksq { display: inline-flex; align-items: flex-start; }
  .tl-ksq .tl-bx { border-top-width: 1.5px; margin-top: 3px; }
  /* math keyboard tabs */
  .tl-kbtabs { display: flex; gap: 4px; padding: 3px; margin-bottom: 8px; border-radius: 16px; background: var(--surfaceContainerHigh); direction: ltr; }
  .tl-kbtabs > span { flex: 1; min-height: 42px; border-radius: 13px; display: flex; align-items: center; justify-content: center; gap: 6px; color: var(--onSurfaceVariant); font-size: var(--s12_5); font-weight: 600; white-space: nowrap; }
  .tl-kbtabs > span .gl { font: 500 17px var(--font-math); color: inherit; }
  .tl-kbtabs > span.on { background: var(--surface); color: var(--onSurface); box-shadow: 0 1px 3px rgba(0,0,0,.12); }
  .tl-kbtabs > span.on .gl { color: var(--primary); }
  /* math editor field */
  .tl-ed { border-radius: var(--r-md); background: var(--surface); box-shadow: inset 0 0 0 2px var(--primary); padding: 14px 16px; }
  .tl-ed.err { box-shadow: inset 0 0 0 2px var(--incorrect); }
  .tl-ed.idle { box-shadow: inset 0 0 0 1.5px var(--outline); }
  .tl-ed .tl-edm { direction: ltr; text-align: left; font-size: var(--s26); min-height: 46px; display: flex; align-items: center; }
  .tl-slot { display: inline-block; min-width: .7em; height: 1em; border-radius: 5px; box-shadow: inset 0 0 0 1.5px var(--outline); vertical-align: middle; }
  .tl-slot.act { box-shadow: inset 0 0 0 2px var(--primary); background: var(--primaryContainer); }
  .tl-slot.bad { box-shadow: inset 0 0 0 2px var(--incorrect); background: var(--incorrectContainer); }
  .tl-pos { display: inline-flex; flex-direction: column; align-items: center; vertical-align: middle; }
  /* steps */
  .tl-steps { padding: 2px 16px; }
  .tl-step { display: flex; gap: 12px; align-items: flex-start; padding: 10px 0; }
  .tl-step + .tl-step { border-top: 1px dashed var(--outlineVariant); }
  .tl-num { width: 30px; height: 30px; border-radius: 15px; display: grid; place-items: center; flex: none; font: 600 var(--s13) Inter; background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .tl-num.cur { background: var(--secondary); color: #fff; }
  .tl-num.lock { background: transparent; color: var(--onSurfaceVariant); box-shadow: inset 0 0 0 1.5px var(--outline); }
  .tl-num.ok { background: var(--correct); color: #fff; }
  .tl-num.bad { background: var(--incorrect); color: #fff; }
  body.theme-dark .tl-num.ok, body.theme-dark .tl-num.bad, body.theme-dark .tl-num.cur { color: var(--surface); }
  .tl-sm { font-size: var(--s19); margin-top: 6px; }
  .tl-why { min-height: 32px; padding: 0 12px; border-radius: 16px; display: inline-flex; align-items: center; gap: 5px; font-weight: 600; font-size: var(--s13); color: var(--hint); background: var(--hintContainer); white-space: nowrap; flex: none; }
  .tl-why svg { width: 16px; height: 16px; }
  .tl-whyp { margin-top: 8px; padding: 10px 12px; border-radius: 14px; background: var(--hintContainer); color: var(--onSurface); font-size: var(--s14); line-height: 1.55; }
  .tl-case { display: flex; align-items: center; gap: 10px; padding: 2px 10px; min-height: 32px; border-radius: 10px; margin-top: 3px; }
  .tl-case.on { background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--hint); font-weight: 600; }
  .tl-case > .math { min-width: 62px; }
  .tl-final { border-radius: var(--r-md); padding: 14px 16px; box-shadow: inset 0 0 0 2.5px var(--primary); background: color-mix(in srgb, var(--primaryContainer) 55%, var(--surface)); }
  .tl-final .tl-boxed { display: inline-flex; padding: 4px 14px; border-radius: 10px; box-shadow: inset 0 0 0 2px var(--mathInk); background: var(--surface); font-size: var(--s22); }
  .tl-lockcard { border-radius: var(--r-md); padding: 14px 16px; box-shadow: inset 0 0 0 1.5px var(--outlineVariant); background: repeating-linear-gradient(135deg, var(--surfaceContainer) 0 10px, var(--surface) 10px 20px); }
  /* hub */
  .tl-tiles { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
  .tl-tile { border-radius: var(--r-md); background: var(--surface); box-shadow: var(--elev-card), inset 0 0 0 1px var(--outlineVariant); padding: 12px 14px; min-height: 0; display: flex; flex-direction: column; gap: 2px; position: relative; overflow: hidden; }
  .tl-tico { width: 40px; height: 40px; flex: none; border-radius: 13px; display: grid; place-items: center; margin-bottom: 8px; }
  .tl-tile .tl-tm { margin-top: auto; padding-top: 4px; font-size: var(--s15); }
  .tl-tile.off { opacity: .5; }
  .tl-lockb { position: absolute; top: 12px; inset-inline-end: 12px; color: var(--onSurfaceVariant); }
  /* check my work */
  .tl-line { display: flex; align-items: center; gap: 12px; min-height: 60px; padding: 8px 12px; border-radius: 14px; background: var(--surface); box-shadow: inset 0 0 0 1px var(--outlineVariant); }
  .tl-line + .tl-line, .tl-whyp + .tl-line { margin-top: 8px; }
  .tl-line.bad { box-shadow: inset 0 0 0 2px var(--incorrect); }
  .tl-line.ok { box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--correct) 55%, transparent); }
  .tl-line.dim { opacity: .55; box-shadow: inset 0 0 0 1px var(--outlineVariant); background: transparent; }
  .tl-line.focus { box-shadow: inset 0 0 0 2px var(--primary); }
  .tl-line .tl-lm { flex: 1; min-width: 0; font-size: var(--s20); direction: ltr; display: flex; }
  body[dir=rtl] .tl-line .tl-lm { justify-content: flex-end; }
  .tl-mark { width: 30px; height: 30px; border-radius: 15px; display: grid; place-items: center; flex: none; }
  .tl-hl { border-radius: 6px; padding: 0 .1em; background: var(--incorrectContainer); box-shadow: 0 2px 0 var(--incorrect); }
  /* graph lab */
  .tl-fnrow { display: flex; align-items: center; gap: 10px; min-height: 56px; padding: 4px 8px 4px 14px; border-radius: var(--r-md); background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); }
  body[dir=rtl] .tl-fnrow { padding: 4px 14px 4px 8px; }
  .tl-swatch { width: 14px; height: 14px; border-radius: 7px; flex: none; }
  .tl-gwrap { position: relative; margin-top: 10px; border-radius: var(--r-md); overflow: hidden; background: var(--surface); box-shadow: inset 0 0 0 1px var(--outlineVariant); }
  .tl-zoom { position: absolute; top: 10px; display: flex; flex-direction: column; gap: 6px; }
  .tl-zoom > span { width: 48px; height: 48px; border-radius: 14px; display: grid; place-items: center; background: var(--surface); box-shadow: var(--elev-float); color: var(--onSurface); }
  .tl-panel { background: var(--surfaceContainer); border-radius: 24px 24px 0 0; padding: 14px 20px 10px; }
  .tl-kv { display: flex; flex-direction: column; gap: 2px; padding: 10px 12px; border-radius: 14px; background: var(--surface); min-width: 0; }
  .tl-kv .k1 { font-size: var(--s12_5); color: var(--onSurfaceVariant); font-weight: 500; }
  .tl-kv .v1 { font-size: var(--s22); }
  .tl-pchip { display: inline-flex; align-items: center; gap: 8px; min-height: 40px; padding: 0 12px; border-radius: 12px; background: var(--surface); font-size: var(--s13); font-weight: 500; white-space: nowrap; }
  .tl-pdot { width: 10px; height: 10px; border-radius: 5px; flex: none; }
  /* history */
  .tl-hrow { display: flex; align-items: center; gap: 12px; min-height: 72px; padding: 10px 4px; }
  .tl-hrow + .tl-hrow { border-top: 1px solid var(--outlineVariant); }
  .tl-hico { width: 42px; height: 42px; border-radius: 13px; display: grid; place-items: center; flex: none; }
  .tl-hm { font-size: var(--s18); display: flex; }
  .tl-group { font-weight: 600; font-size: var(--s13); color: var(--onSurfaceVariant); margin: 16px 4px 2px; }
  .tl-fchips { display: flex; gap: 8px; overflow: hidden; }
  .tl-fchips .chip { height: auto; min-height: 36px; flex: none; }
  body.fs-large .tl-fchips { flex-wrap: wrap; }
  /* misc */
  .tl-dock { padding: 12px 20px 14px; border-top: 1px solid var(--outlineVariant); background: var(--surface); }
  .tl-card { border-radius: var(--r-md); background: var(--surface); box-shadow: var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
  .tl-kick { font-size: var(--s13); font-weight: 600; color: var(--primary); }
  .tl-sec { font-family: var(--font-display); font-weight: 600; font-size: var(--s16); margin: 18px 0 8px; }
  body.fs-large .tl-seg > span { padding: 0 10px; }
  body.fs-large .tl-tiles { grid-template-columns: 1fr; }
  body.fs-large .tl-tile { min-height: 0; }
  body.fs-large .tl-meta { flex-wrap: wrap; }
  body.fs-large .tl-sm .math, body.fs-large .tl-lm .math, body.fs-large .tl-hm .math, body.fs-large .tl-step .math, body.fs-large .tl-whyp .math { flex-wrap: wrap; max-width: 100%; row-gap: 6px; font-size: .84em; }
  body.fs-large .tl-sm, body.fs-large .tl-step .grow { min-width: 0; }
  body.fs-large .tl-seg > span { white-space: normal; text-align: center; line-height: 1.2; padding: 4px 10px; }
  body.fs-large .tl-kv .v1 { font-size: var(--s19); }
  </style>`);

  /* ---------- local icons (kit set + a few tool glyphs) ---------- */
  const XP = {
    copy: 'M8.5 8.5h11v11h-11zM15.5 8.5V4.5h-11v11h4',
    steps: 'M4 6h3M4 12h3M4 18h3M10 6h10M10 12h10M10 18h6',
    table: 'M4 5h16v14H4zM4 10h16M4 14.5h16M10 5v14',
    func: 'M14.5 4.5c-2.5 0-3 1.5-3.5 4l-2 9c-.5 2.5-1 3.5-3.5 3.5M7.5 11h7M15 13l5 5M20 13l-5 5',
    check2: 'M4 6.5h10M4 11.5h7M4 16.5h5M13.5 16l2.5 2.5 4.5-5',
    ruler: 'M3.5 16.5 16.5 3.5l4 4-13 13zM7 13l2 2M10 10l2 2M13 7l2 2',
    zin: 'M12 5v14M5 12h14', zout: 'M5 12h14', home2: 'M4 11.5 12 5l8 6.5M6.5 9.5V20h11V9.5',
    compass: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM15.5 8.5l-2 5-5 2 2-5z',
    send: 'M4.5 12 20 4.5l-3.5 15-4.5-5.5zM12 14l8-9.5',
    keyboard: 'M3.5 6.5h17v11h-17zM7 10h.01M10.5 10h.01M14 10h.01M17.5 10h.01M8 14h8',
  };
  const ic = (n, s = 24) => XP[n] ? `<svg width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="${XP[n]}"/></svg>` : ico(n, s);

  /* ---------- math helpers (Latin notation, LTR islands, D-007) ---------- */
  const I = (s) => `<i>${s}</i>`;
  const x = I('x');
  const o = (s) => M.op(s);
  const F = M.frac, R = M.sqrt;
  /* .math is inline-flex, so a bare <sup> would not rise: keep each base with its script in one inline box */
  const PW = /(<i>[^<]*<\/i>|\([^()]*\)|[0-9A-Za-zΔπ]+)(<su([pb])[^>]*>.*?<\/su\3>)/g;
  const mm = (h, style = '') => `<span class="math" style="${style}">${h.replace(PW, '<span class="tl-pw">$1$2</span>')}</span>`;
  const sq = (b, e = '2') => `${b}<sup>${e}</sup>`;
  const fx = (a = x) => `${I('f')}(${a})`;
  const QUAD = `2${sq(x)}${o('−')}5${x}${o('+')}3${o('=')}0`;
  const LIN = `3(${x}${o('−')}2)${o('=')}2${x}${o('+')}5`;
  const PARAB = `${sq(x)}${o('−')}4${x}${o('+')}3`;
  const ib = (s) => `<span class="iconbtn">${ic(s, 24)}</span>`;
  const dock = (inner) => `<div class="tl-dock">${inner}</div>`;
  /* a screen registers one stage; states that belong to the other stage switch the body palette before rendering */
  const asStage = (st, html) => { document.body.classList.remove('stage-g9', 'stage-bac'); document.body.classList.add(`stage-${st}`); return html; };

  /* ================= SCR-TOL-02 · scientific calculator ================= */
  const box = '<span class="tl-bx"></span>';
  const kFrac = `<span class="tl-kfrac">${box}<b></b>${box}</span>`;
  const kSqrt = `<span class="tl-ksq">√${box}</span>`;
  const calcPad = (press = '') => {
    const k = (lab, cls = '') => `<span class="tl-k ${cls} ${press === lab ? 'press' : ''}"><span>${lab}</span></span>`;
    const fnRows = [
      ['sin', 'cos', 'tan', 'ln', `${I('e')}<sup>${x}</sup>`, 'π'].map((l) => k(l, 'fn')).join(''),
      [kFrac, kSqrt, `${x}<sup>2</sup>`, `${x}<sup>${box}</sup>`, '(', ')'].map((l) => k(l, 'fn')).join(''),
    ].join('');
    const main = [
      k('7', 'big'), k('8', 'big'), k('9', 'big'), k('÷', 'big op'), k(ic('backspace', 24), 'big ut'),
      k('4', 'big'), k('5', 'big'), k('6', 'big'), k('×', 'big op'), k('AC', 'big ac'),
      k('1', 'big'), k('2', 'big'), k('3', 'big'), k('−', 'big op'), k('Ans', 'big ut'),
      k('0', 'big w2'), k('.', 'big'), k('+', 'big op'), k('=', 'big eq'),
    ].join('');
    return `<div class="tl-kp"><div class="tl-kgrid" style="grid-template-columns:repeat(6,1fr)">${fnRows}</div><div class="tl-kgrid" style="grid-template-columns:repeat(5,1fr);gap:8px">${main}</div></div>`;
  };
  /* top bar of the calculator = its mode bar: exact/decimal and the angle unit are always in view */
  const modeBar = (mode, angle) => `<div class="topbar" style="gap:6px;padding:0 12px 0 4px">
      <div class="iconbtn">${ico(AR ? 'chevR' : 'chevL')}</div>
      <span class="tl-seg"><span class="${mode === 'exact' ? 'on' : ''}"><span class="g">√</span><span class="fs-hide">${t('دقيق', 'Exact')}</span></span><span class="${mode === 'dec' ? 'on' : ''}"><span class="g">≈</span><span class="fs-hide">${t('عشري', 'Decimal')}</span></span></span>
      <span class="grow"></span>
      <span class="tl-ang"><span class="${angle === 'DEG' ? 'on' : ''}">DEG</span><span class="${angle === 'RAD' ? 'on' : ''}">RAD</span></span></div>`;
  const tline = (e, r, op = 1) => `<div class="tl-tline" style="opacity:${op}">${mm(`${e}${o('=')}<span class="tl-tres">${r}</span>`)}</div>`;
  const calc = ({ mode = 'exact', angle = 'DEG', tape, expr, res, approx, approxLab, error, overlay = '', press = '' }) => frame(`
    <div class="tl-cd">
      <div class="grid-paper tl-paper"></div>
      <div style="position:relative;z-index:2;display:flex;justify-content:center;margin-top:6px"><span class="tl-hist">${ico('clock', 16)}${t('السجل', 'History')}${ico('chevL', 14).replace('<svg', '<svg style="transform:rotate(90deg)"')}</span></div>
      <div class="tl-tape">${tape.map(([e, r], i) => tline(e, r, i === 0 && tape.length > 2 ? 0.55 : 1)).join('')}</div>
      <div class="tl-expr">${mm(expr)}</div>
      ${error || `<div class="tl-res">${mm(`<span class="tl-eqs">=</span>${res}`)}</div>
      <div class="tl-meta">
        <span class="row" style="gap:6px"><span class="tl-act">${ic('steps', 20)}${t('الخطوات', 'Steps')}</span><span class="iconbtn" style="color:var(--onSurfaceVariant)">${ic('copy', 22)}</span></span>
        <span class="tl-approx">${approxLab ? `<span class="lab">${approxLab}</span>` : ''}${mm(approx)}</span>
      </div>`}
    </div>`, {
    flush: true, overlay,
    top: modeBar(mode, angle),
    bottom: calcPad(press),
  });

  const tapeG9 = [[`sin(30°)`, F('1', '2')], [`${R('12')}`, `2${R('3')}`], [`${F('2', '3')}${o('×')}${F('9', '4')}`, F('3', '2')]];
  const stepsSheet = () => {
    const row = (n, lab, math) => `<div class="tl-step"><span class="tl-num">${n}</span><div class="grow"><div class="t-label muted">${lab}</div><div class="tl-sm">${mm(math)}</div></div></div>`;
    return `<div class="scrim"></div><div class="sheet" style="padding-bottom:22px">
      <div class="row between" style="gap:10px"><div class="t-title" style="font-family:var(--font-display)">${t('كيف وصلنا إلى', 'How we got')} ${mm(F('1', '2'))}${t('؟', '')}</div><span class="iconbtn">${ico('x', 22)}</span></div>
      <div class="tl-steps" style="padding:0">
        ${row(1, t('نوحّد المقامين: المضاعف المشترك الأصغر لـ 3 و6 هو 6', 'Common denominator: the LCM of 3 and 6 is 6'), `${F('1', '3')}${o('=')}${F('1×2', '3×2')}${o('=')}${F('2', '6')}`)}
        ${row(2, t('نجمع البسطين ونُبقي المقام', 'Add the numerators, keep the denominator'), `${F('2', '6')}${o('+')}${F('1', '6')}${o('=')}${F('3', '6')}`)}
        ${row(3, t('نختصر بالقسمة على 3', 'Reduce: divide both by 3'), `${F('3', '6')}${o('=')}${F('3÷3', '6÷3')}${o('=')}${F('1', '2')}`)}
      </div>
      <div class="row fs-col" style="gap:10px;margin-top:10px">${btn(t('افتح في المحلّل', 'Open in solver'), 'outline', 'search')}${btn(t('فهمت', 'Got it'), 'primary grow')}</div>
    </div>`;
  };

  register('SCR-TOL-02', {
    stage: 'g9', group: 'tools', title: 'Scientific calculator (exact / decimal)', variants: ['en', 'en-dark', 'fs2'],
    states: {
      exact: () => calc({ tape: tapeG9, expr: `${F('1', '3')}${o('+')}${F('1', '6')}`, res: F('1', '2'), approx: '0.5', approxLab: t('عشريًا', 'decimal') }),
      decimal: () => calc({ mode: 'dec', tape: [[`sin(30°)`, '0.5'], [`${F('1', '3')}${o('+')}${F('1', '6')}`, '0.5']], expr: R('12'), res: '3.464101615', approx: `2${R('3')}`, approxLab: t('دقيقًا', 'exact') }),
      steps: () => calc({ tape: tapeG9, expr: `${F('1', '3')}${o('+')}${F('1', '6')}`, res: F('1', '2'), approx: '0.5', approxLab: t('عشريًا', 'decimal'), overlay: stepsSheet() }),
      error: () => calc({
        tape: tapeG9.slice(1),
        expr: `5${o('÷')}<span class="tl-bad">(3${o('−')}3)</span>`,
        error: `<div class="tl-err">
          <div class="row" style="gap:10px;align-items:flex-start">
            <span class="tl-ic" style="width:32px;height:32px;border-radius:16px;background:var(--incorrectContainer);color:var(--incorrect)">${ico('info', 20)}</span>
            <div class="grow">
              <div class="t-label-l">${t('لا يمكن القسمة على صفر', "You can't divide by zero")}</div>
              <div class="t-body" style="margin-top:4px;color:var(--onSurfaceVariant)">${t('ما بين القوسين', 'The bracket')} ${mm(`(3${o('−')}3)`)} ${t('يساوي', 'equals')} ${mm('0')}${t('، ولا يوجد عدد إذا ضربناه في 0 أعطى 5.', ', and no number times 0 gives 5.')}</div>
              <div class="row" style="gap:8px;margin-top:10px"><span class="tl-act ghost">${ic('pencil', 18)}${t('عدّل القوس', 'Edit the bracket')}</span></div>
            </div></div></div>`,
      }),
      'bac-rad': () => asStage('bac', calc({
        angle: 'RAD',
        tape: [[`ln(${sq(I('e'), '3')})`, '3'], [`cos(π)`, '−1']],
        expr: `sin${F('π', '3')}`.replace('sin', 'sin<span style="width:.15em;display:inline-block"></span>'),
        res: F(R('3'), '2'), approx: '0.8660254038', approxLab: t('عشريًا', 'decimal'),
      })),
    },
  });

  /* ================= SCR-TOL-03 · math keyboard ================= */
  const sl = '<span class="tl-bx"></span>';
  const KB = {
    num: [
      [x, '(', ')', '=', kFrac], ['7', '8', '9', ['÷', 'op'], kSqrt], ['4', '5', '6', ['×', 'op'], `${sl}<sup>2</sup>`],
      ['1', '2', '3', ['−', 'op'], `${sl}<sup>${sl}</sup>`], ['0', '.', 'π', ['+', 'op'], ','],
    ],
    fn: [
      ['sin', 'cos', 'tan', 'π', '°'], ['ln', `${I('e')}<sup>${x}</sup>`, I('e'), 'log', `|${sl}|`],
      [kSqrt, `<sup style="vertical-align:6px">${I('n')}</sup>${kSqrt}`, `${sl}<sup>2</sup>`, `${sl}<sup>${sl}</sup>`, `${sl}<sup>−1</sup>`],
      [x, '(', ')', '=', kFrac], [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
    rel: [
      [x, I('y'), I('a'), I('b'), I('m')], ['=', '≠', '<', '>', '≤'], ['≥', '∈', 'ℝ', '∅', '∪'],
      [`<span class="sm">]${sl},${sl}[</span>`, `<span class="sm">[${sl},${sl}]</span>`, `<span class="sm">{${sl}}</span>`, '∞', '±'],
      [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
    calc: [
      ['<span class="sm">lim</span>', '→', '+∞', '−∞', `${sl}<sup>+</sup>`],
      [`${I('f')} ′`, `<span class="sm">${F(I('d'), `${I('d')}${x}`).replace('class="frac"', 'class="tl-kfrac" style="font-size:14px"')}</span>`, `<span class="sm"><span style="font-size:24px">∫</span>${sl}${I('d')}${x}</span>`, `<span style="display:inline-flex;align-items:center;gap:1px"><span style="font-size:26px">∫</span><span style="display:inline-flex;flex-direction:column;font-size:12px;line-height:1.25">${I('b')}${I('a')}</span>${sl}</span>`, `${I('u')}<sub>${I('n')}</sub>`],
      [`${I('u')}<sub style="font-size:12px">${I('n')}+1</sub>`, 'ln', `${I('e')}<sup>${x}</sup>`, `|${sl}|`, kSqrt],
      [x, '(', ')', '=', kFrac], [['+', 'op'], ['−', 'op'], ['×', 'op'], ['÷', 'op'], ','],
    ],
  };
  const TABS = [['num', '123', 'أعداد', 'Numbers'], ['fn', `${I('f')}(${x})`, 'توابع', 'Functions'], ['rel', `${x} ≤`, 'علاقات', 'Relations'], ['calc', 'lim', 'تحليل', 'Calculus']];
  const mathKb = (tab = 'num', { enter = t('حلّ', 'Solve'), enterDim = false, press = '' } = {}) => {
    const rows = KB[tab];
    const util = [`<span class="tl-k ut">${ic('backspace', 22)}</span>`, `<span class="tl-k ut">${ico('chevL', 22)}</span>`, `<span class="tl-k ut">${ico('chevR', 22)}</span>`,
      `<span class="tl-k eq txt h2 ${enterDim ? 'dim' : ''}">${ico('check', 22)}<span>${enter}</span></span>`];
    /* tinted = structure/function keys (this tab's own rows, the template column of 123); plain = digits and shared rows */
    const isFn = (i, j) => (tab === 'num' ? j === 4 && i < 4 : i < 3);
    const cell = (c, i, j) => { const [l, cls] = Array.isArray(c) ? c : [c, isFn(i, j) ? 'fn' : '']; return `<span class="tl-k ${cls} ${press && press === l ? 'press' : ''}"><span>${l}</span></span>`; };
    let grid = '';
    rows.forEach((r, i) => { grid += r.map((c, j) => cell(c, i, j)).join('') + (i < 4 ? util[i] : ''); });
    return `<div class="tl-kp">
      <div class="tl-kbtabs">${TABS.map(([k, g, a, e]) => `<span class="${k === tab ? 'on' : ''}"><span class="gl">${g}</span><span class="fs-hide">${t(a, e)}</span></span>`).join('')}</div>
      <div class="tl-kgrid" style="grid-template-columns:repeat(5,1fr) 1.12fr">${grid}</div></div>`;
  };
  const KBINFO = {
    num: [t('لوحة الأعداد', 'Numbers pad'), [t('أرقام وعمليات', 'digits & operations'), t('كسر وجذر وقوة', 'fraction, root, power'), t('المجهول', 'the unknown') + ' ' + mm(x)]],
    fn: [t('لوحة التوابع', 'Functions pad'), [t('مثلثية', 'trigonometric'), mm(`ln, ${I('e')}<sup>${x}</sup>`), t('القيمة المطلقة', 'absolute value'), t('الجذر النوني', 'n-th root')]],
    rel: [t('لوحة العلاقات', 'Relations pad'), [t('متغيرات ووسطاء', 'variables & parameters'), t('مساواة ومتراجحات', 'equalities & inequalities'), t('مجالات ومجموعات', 'intervals & sets')]],
    calc: [t('لوحة التحليل', 'Calculus pad'), [t('نهايات من اليمين واليسار', 'one-sided limits'), t('مشتق', 'derivative') + ' ' + mm(`${I('f')}′`), t('تكامل محدّد', 'definite integral'), t('متتاليات', 'sequences') + ' ' + mm(`${I('u')}<sub>${I('n')}</sub>`)]],
  };
  const kbHost = (label, edm, note, tab, opts) => frame(`
    <div class="tl-kick" style="margin-top:6px">${label}</div>
    <div class="tl-ed fs-mwrap" style="margin-top:8px"><div class="tl-edm">${mm(edm)}</div></div>
    <div class="row t-label muted" style="gap:8px;margin-top:10px;align-items:flex-start">${ic('keyboard', 18)}<span>${note}</span></div>
    <div class="card" style="margin-top:16px;padding:14px">
      <div class="t-label-l">${KBINFO[tab][0]}</div>
      <div class="row" style="gap:6px;flex-wrap:wrap;margin-top:8px">${KBINFO[tab][1].map((c) => `<span class="chip" style="background:var(--surface)">${c}</span>`).join('')}</div>
      <div class="t-label muted" style="margin-top:10px">${t('العمود الأيمن ثابت في كل اللوحات: حذف، تحريك المؤشر، حلّ.', 'The right column never changes: delete, move cursor, solve.')}</div>
    </div>`,
  { top: topbar({ title: t('المحلّل', 'Solver'), actions: ib('clock') }), bottom: mathKb(tab, opts) });

  register('SCR-TOL-03', {
    stage: 'g9', group: 'tools', title: 'Math keyboard · contexts', variants: ['en', 'en-dark', 'fs2'],
    states: {
      numbers: () => kbHost(t('معادلة خطية', 'Linear equation'), `3(${x}${o('−')}2)${o('=')}2${x}${o('+')}5<span class="tl-cur"></span>`,
        t('الأقواس والكسر والجذر قوالب: تكتب داخلها، والأسهم تنقلك بين خاناتها.', 'Brackets, fraction and root are templates: type inside, arrows move between slots.'), 'num'),
      relations: () => kbHost(t('متراجحة', 'Inequality'), `2${x}${o('−')}3${o('≤')}7<span class="tl-cur"></span>`,
        t('المجالات تُكتب كما في كتابك:', 'Intervals are written as in your book:') + ' ' + mm(`]${o('−∞')},${o('')}5]`), 'rel'),
      'functions-bac': () => asStage('bac', kbHost(t('تابع', 'Function'), `${fx()}${o('=')}ln(${x}${o('−')}1)${o('+')}${I('e')}<sup>2${x}</sup><span class="tl-cur"></span>`,
        t('تظهر هنا التوابع التي يفهمها المحلّل فقط؛ لا مفاتيح شكلية.', 'Only functions the solver understands appear; no decorative keys.'), 'fn')),
      'calculus-bac': () => asStage('bac', kbHost(t('نهاية', 'Limit'), `${M.lim(`${x}→+∞`)}${F(`2${x}${o('+')}1`, `${x}${o('−')}<span class="tl-slot act"></span>`)}`,
        t('قالب النهاية يكتب الاقتراب تحتها كما في المنهج.', 'The limit template writes the approach underneath, as in the textbook.'), 'calc')),
    },
  });

  /* ================= SCR-TOL-04 · solver input ================= */
  const solverTop = () => topbar({ title: t('المحلّل', 'Solver'), actions: ib('clock') });
  const readCard = (inner) => `<div class="tl-card" style="margin-top:12px;padding:14px 16px">${inner}</div>`;
  register('SCR-TOL-04', {
    stage: 'bac', group: 'tools', title: 'Solver · input, live preview, parse error', variants: ['en', 'fs2'],
    states: {
      empty: () => frame(`
        <div class="tl-ed idle" style="margin-top:6px"><div class="tl-edm" style="font-family:var(--font-text);font-size:var(--s16);color:var(--onSurfaceVariant)"><span class="tl-cur" style="margin:0 6px 0 0"></span>${t('اكتب معادلة أو نهاية أو تابعًا…', 'Type an equation, a limit or a function…')}</div></div>
        <div class="tl-sec">${t('جرّب مثالًا من منهجك', 'Try one from your course')}</div>
        <div class="row fs-wrap" style="gap:8px;flex-wrap:wrap">
          ${[QUAD, `${M.lim(`${x}→+∞`)}${F(`2${x}${o('+')}1`, `${x}${o('−')}3`)}`, `${fx()}${o('=')}${x}${I('e')}<sup>${x}</sup>`].map((e) => `<span class="chip" style="height:auto;min-height:48px;padding:6px 14px;background:var(--surface);box-shadow:inset 0 0 0 1.5px var(--outline)">${mm(e, 'font-size:var(--s17)')}</span>`).join('')}
        </div>
        <div class="card" style="margin-top:16px">
          <div class="row" style="gap:8px"><span style="color:var(--primary)">${ico('shield', 20)}</span><span class="t-label-l">${t('ما يحلّه المحلّل في البكالوريا', 'What the solver covers for the Bac')}</span></div>
          <div style="margin-top:8px;display:grid;grid-template-columns:1fr 1fr;gap:6px 12px" class="t-label fs-col">
            ${[t('المعادلات التربيعية والجمل', 'Quadratics & systems'), t('النهايات', 'Limits'), t('الاشتقاق', 'Derivatives'), t('الأسي واللوغاريتمي', 'Exp & log'), t('التوابع الأصلية', 'Antiderivatives'), t('المتتاليات', 'Sequences')].map((s) => `<span class="row" style="gap:6px"><span style="color:var(--correct)">${icoFill('check', 16)}</span>${s}</span>`).join('')}
          </div>
          <div class="t-label muted" style="margin-top:10px">${t('لا يخمّن: ما هو خارج هذه القائمة يُقال لك بوضوح.', 'It never guesses: anything outside this list is said plainly.')}</div>
        </div>
        <div class="row" style="gap:12px;margin-top:12px;padding:12px 14px;border-radius:var(--r-md);background:var(--hintContainer)">
          <span style="color:var(--hint)">${ic('check2', 24)}</span>
          <div class="grow"><div class="t-label-l">${t('حللت المسألة بنفسك؟', 'Solved it yourself?')}</div><div class="t-label muted" style="margin-top:2px">${t('اكتب خطواتك ونريك أول خطوة تحتاج مراجعة.', 'Enter your steps; we point to the first one to recheck.')}</div></div>
          <span style="color:var(--hint)">${ico(AR ? 'chevL' : 'chevR', 20)}</span>
        </div>`, { top: solverTop() }),
      typing: () => frame(`
        <div class="tl-ed" style="margin-top:6px"><div class="tl-edm">${mm(`${QUAD}<span class="tl-cur"></span>`)}</div></div>
        ${readCard(`
          <div class="row between fs-wrap"><span class="t-label muted">${t('هكذا فهمها المحلّل', 'How the solver reads it')}</span>${chip(t('مدعومة', 'Supported'), 'ok', 'check')}</div>
          <div class="t-title" style="margin-top:6px">${t('معادلة من الدرجة الثانية', 'Quadratic equation')}</div>
          <div class="row fs-wrap" style="gap:6px;margin-top:8px">${[['a', '2'], ['b', '−5'], ['c', '3']].map(([k, v]) => `<span class="chip" style="background:var(--surfaceContainer)">${mm(`${I(k)}${o('=')}${v}`)}</span>`).join('')}</div>
          <div class="t-label muted" style="margin-top:8px">${t('المجهول', 'Unknown')} ${mm(x)} · ${t('الحل في', 'solving in')} ${mm('ℝ')}</div>`)}
        <div class="row t-label muted" style="gap:8px;margin-top:12px;align-items:flex-start">${ic('steps', 18)}<span>${t('بعد «حلّ» تظهر الخطوات واحدة تلو الأخرى، ويأتي الجواب في النهاية.', 'After Solve, steps appear one at a time; the answer comes last.')}</span></div>`,
      { top: solverTop(), bottom: mathKb('num', { press: '0' }) }),
      'parse-error': () => frame(`
        <div class="tl-ed err" style="margin-top:6px"><div class="tl-edm">${mm(`2${sq(x)}${o('−')}5${x}${o('+')}<span class="tl-slot bad" style="margin:0 .1em"></span>${o('=')}0`)}</div></div>
        <div class="row" style="gap:8px;margin-top:10px;color:var(--incorrect)">${ico('info', 18)}<span class="t-label-l">${t('ينقص حدّ بعد الإشارة', 'A term is missing after')} ${mm('+')}</span></div>
        ${readCard(`
          <div class="t-body">${t('بعد كل إشارة جمع يأتي حدّ. أكمل الخانة المحدّدة (مثلًا', 'Every plus sign needs a term after it. Fill the marked slot (for example')} ${mm('3')}${t(')، أو احذف الإشارة.', '), or delete the sign.')}</div>
          <div class="row fs-wrap" style="gap:8px;margin-top:10px"><span class="tl-act">${ic('pencil', 18)}${t('انتقل إلى الخانة', 'Go to the slot')}</span><span class="tl-act ghost">${ic('backspace', 18)}${t('احذف', 'Delete')} ${mm('+')}</span></div>`)}`,
      { top: solverTop(), bottom: mathKb('num', { enterDim: true }) }),
    },
  });

  /* ================= SCR-TOL-05 · solution, steps, why ================= */
  const step = (n, lab, math, { st = '', why = false, whyOpen = '', inline = false } = {}) => inline
    ? `<div class="tl-step" style="align-items:center"><span class="tl-num ${st}">${n}</span><span class="t-label muted">${lab}</span><div class="grow" style="display:flex;justify-content:flex-end;font-size:var(--s18)">${math}</div></div>`
    : `<div class="tl-step">
      <span class="tl-num ${st}">${n}</span>
      <div class="grow"><div class="row between" style="gap:8px;align-items:flex-start"><span class="t-label muted" style="padding-top:5px">${lab}</span>${why ? `<span class="tl-why">${ico('help', 16)}${t('لماذا؟', 'Why?')}</span>` : ''}</div>
      ${math ? `<div class="tl-sm">${math}</div>` : ''}${whyOpen}</div></div>`;
  const sp = (w = 12) => `<span style="width:${w}px;display:inline-block"></span>`;
  const COEF = mm(`${I('a')}${o('=')}2,${sp()}${I('b')}${o('=')}−5,${sp()}${I('c')}${o('=')}3`);
  const S1 = (inline) => inline ? step(1, t('المعاملات', 'Coefficients'), COEF, { inline })
    : step(1, t('نحدّد المعاملات بالمقارنة مع', 'Read the coefficients from') + ' ' + mm(`${I('a')}${sq(x)}${o('+')}${I('b')}${x}${o('+')}${I('c')}${o('=')}0`), COEF);
  const S2 = (whyOpen = '') => step(2, t('نحسب المميّز', 'Compute the discriminant'),
    `<div>${mm(`Δ${o('=')}${I('b')}<sup>2</sup>${o('−')}4${I('a')}${I('c')}`)}</div><div style="margin-top:2px">${mm(`${o('=')}(−5)<sup>2</sup>${o('−')}4(2)(3)${o('=')}25${o('−')}24${o('=')}1`)}</div>`, { why: true, whyOpen });
  const whyPanel = `<div class="tl-whyp">
      <div class="t-label-l" style="color:var(--hint);line-height:1.4">${t('لماذا؟ إشارة المميّز تحدّد عدد الحلول قبل حسابها', 'Why? The sign of Δ tells how many roots exist')}</div>
      <div class="tl-case on">${mm(`Δ${o('&gt;')}0`)}<span>${t('حلّان مختلفان: حالتنا', 'two different roots: our case')}</span></div>
      <div class="tl-case">${mm(`Δ${o('=')}0`)}<span>${t('حلّ مضاعف واحد', 'one double root')}</span></div>
      <div class="tl-case">${mm(`Δ${o('&lt;')}0`)}<span>${t('لا حلول في', 'no solutions in')} ${mm('ℝ')}</span></div></div>`;
  const S3 = () => step(3, t('حلّان مختلفان', 'Two different roots'), mm(`Δ${o('=')}1${o('&gt;')}0`), { inline: true });
  const S4 = () => step(4, t('نطبّق قانون الحلّين', 'Apply the root formula') + ' ' + mm(`${x}${o('=')}${F(`−${I('b')}${o('±')}${R('Δ')}`, `2${I('a')}`)}`, 'font-size:var(--s15)'),
    `<div class="row fs-wrap" style="gap:4px 22px;flex-wrap:wrap;direction:ltr;justify-content:flex-end;font-size:var(--s17)">${mm(`${x}<sub>1</sub>${o('=')}${F(`5${o('−')}1`, '4')}${o('=')}1`)}${mm(`${x}<sub>2</sub>${o('=')}${F(`5${o('+')}1`, '4')}${o('=')}${F('3', '2')}`)}</div>`);
  const problemHead = () => `<div class="tl-kick" style="margin-top:2px">${t('حلّ في', 'Solve in')} ${mm('ℝ')} · <span style="color:var(--onSurfaceVariant);font-weight:500">${t('معادلة من الدرجة الثانية', 'quadratic equation')}</span></div>
    <div style="font-size:var(--s26);margin-top:2px">${mm(QUAD)}</div>
    <div class="tl-seg" style="margin-top:10px;display:flex"><span class="on" style="flex:1;justify-content:center">${t('بالمميّز', 'Discriminant')} ${mm('Δ')}</span><span style="flex:1;justify-content:center">${t('بالتحليل إلى عوامل', 'By factoring')}</span></div>`;
  register('SCR-TOL-05', {
    stage: 'bac', group: 'tools', title: 'Solver · steps, why, boxed answer', variants: ['en', 'fs2'],
    states: {
      reveal: () => frame(`
        ${problemHead()}
        <div class="tl-card tl-steps" style="margin-top:12px">
          ${S1()}${S2()}
          <div class="tl-step"><span class="tl-num cur">3</span><div class="grow">
            <div class="t-label-l">${t('قبل أن نكمل: كم حلًّا تتوقّع؟', 'Before we go on: how many roots do you expect?')}</div>
            <div class="row fs-wrap" style="gap:8px;margin-top:10px">${[t('حلّان', 'Two'), t('حلّ واحد', 'One'), t('لا حلول', 'None')].map((s) => `<span class="chip" style="min-height:48px;height:auto;padding:0 16px;background:var(--surface);box-shadow:inset 0 0 0 1.5px var(--outline);font-size:var(--s15)">${s}</span>`).join('')}</div></div></div>
          <div class="tl-step" style="opacity:.6"><span class="tl-num lock">4</span><div class="grow t-label muted" style="padding-top:5px">${t('قانون الحلّين', 'Root formula')}</div><span style="color:var(--onSurfaceVariant)">${ico('lock', 18)}</span></div>
        </div>
        <div class="tl-lockcard row" style="gap:10px;margin-top:12px">${ico('lock', 20)}<span class="t-label grow">${t('الجواب النهائي يظهر بعد آخر خطوة.', 'The final answer appears after the last step.')}</span></div>`,
      { top: topbar({ title: t('الحلّ خطوة بخطوة', 'Step by step'), actions: ib('bookmark') }),
        bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('اعرض كل الحل', 'Show all'), 'text')}${btn(t('الخطوة التالية', 'Next step'), 'primary grow')}</div>`) }),
      why: () => frame(`
        <div class="tl-card tl-steps" style="margin-top:4px">
          ${S1(true)}${S2(whyPanel)}${S3()}${S4()}
        </div>
        <div class="tl-final" style="margin-top:10px;padding:12px 14px">
          <div class="row between fs-wrap" style="gap:10px"><span class="t-label-l">${t('مجموعة الحلول', 'Solution set')}</span><span class="tl-boxed">${mm(`${I('S')}${o('=')}{1,<span style="width:6px;display:inline-block"></span>${F('3', '2')}}`)}</span></div>
          <div class="row" style="gap:8px;margin-top:10px;color:var(--correct)">${icoFill('check', 16)}<span class="t-label" style="color:var(--onSurface)">${t('تحقّقنا بالتعويض:', 'Checked by substitution:')}</span>${mm(`2(1)<sup>2</sup>${o('−')}5(1)${o('+')}3${o('=')}0`, 'font-size:var(--s15)')}</div>
        </div>`,
      { top: topbar({ title: mm(QUAD, 'font-size:var(--s19)'), actions: ib('bookmark') }),
        bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('ارسمها', 'Graph it'), 'outline', 'graph')}${btn(t('تمرين مشابه', 'Similar exercise'), 'primary grow', 'refresh')}</div>`) }),
    },
  });

  /* ================= SCR-TOL-06 · check my solution ================= */
  const lineRow = (n, math, kind, note = '') => {
    const mark = { ok: `<span class="tl-mark" style="background:var(--correctContainer);color:var(--correct)">${icoFill('check', 16)}</span>`, bad: `<span class="tl-mark" style="background:var(--incorrect);color:var(--surface)">${icoFill('x', 16)}</span>`, dim: `<span class="tl-mark" style="color:var(--onSurfaceVariant)">${ico('minus', 18)}</span>`, focus: '', none: '' }[kind];
    return `<div class="tl-line ${kind}"><span class="num muted" style="font-size:var(--s13);width:16px;text-align:center">${n}</span><div class="grow"><div class="tl-lm">${mm(math)}</div>${note ? `<div class="t-label" style="margin-top:2px;color:${kind === 'bad' ? 'var(--incorrect)' : 'var(--onSurfaceVariant)'}">${note}</div>` : ''}</div>${mark}</div>`;
  };
  const probCard = `<div class="card" style="margin-top:4px;padding:14px 16px">
      <div class="row between fs-wrap" style="gap:8px"><span class="tl-kick">${t('المعادلة', 'Equation')}</span><span class="t-label muted">${t('معادلات من الدرجة الأولى', 'Linear equations')}</span></div>
      <div style="font-size:var(--s24);margin-top:4px">${mm(LIN)}</div></div>`;
  const L1 = `3${x}${o('−')}6${o('=')}2${x}${o('+')}5`;
  register('SCR-TOL-06', {
    stage: 'g9', group: 'tools', title: 'Check my solution', variants: ['en', 'fs2'],
    states: {
      entering: () => frame(`${probCard}
        <div class="tl-sec">${t('خطواتك، سطرًا سطرًا', 'Your steps, line by line')}</div>
        ${lineRow(1, L1, 'none')}
        ${lineRow(2, `3${x}${o('−')}2${x}${o('=')}5${o('−')}6<span class="tl-cur"></span>`, 'focus')}
        <div class="t-label muted row" style="gap:6px;margin-top:10px">${ico('info', 16)}<span>${t('لن نُظهر الحل. سنفحص كل سطر مقابل السطر الذي قبله.', "We won't show the solution. Each line is checked against the one before it.")}</span></div>`,
      { top: topbar({ title: t('تحقّق من حلّي', 'Check my solution') }), bottom: mathKb('num', { enter: t('سطر', 'Line') }) }),
      'first-wrong': () => frame(`${probCard}
        <div class="tl-sec row between"><span>${t('خطواتك', 'Your steps')}</span><span class="t-label muted" style="font-family:var(--font-text)">${t('سطر صحيح من 3', '1 of 3 correct')}</span></div>
        ${lineRow(1, L1, 'ok', t('صحيح: نشرنا القوس', 'Correct: bracket expanded'))}
        ${lineRow(2, `3${x}${o('−')}2${x}${o('=')}5<span class="tl-hl">${o('−')}6</span>`, 'bad', t('أول خطوة تحتاج مراجعة', 'First step to recheck'))}
        <div class="tl-whyp" style="margin-top:8px">
          <div class="row between"><span class="t-label-l" style="color:var(--hint)">${t('تلميح 1 من 2', 'Hint 1 of 2')}</span><span style="color:var(--hint)">${ico('bulb', 18)}</span></div>
          <div style="margin-top:4px">${t('الحدّ', 'The term')} ${mm('−6')} ${t('انتقل من الطرف الأول إلى الطرف الثاني. ماذا يحدث لإشارته عندما ينتقل؟', 'moved from the left side to the right. What happens to its sign when it moves?')}</div>
        </div>
        ${lineRow(3, `${x}${o('=')}−1`, 'dim', t('لم يُفحص: مبني على السطر 2', 'Not checked: built on line 2'))}
        <div class="row" style="gap:10px;margin-top:12px;align-items:flex-start">
          <span class="tl-ic" style="width:32px;height:32px;border-radius:10px;background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('target', 18)}</span>
          <div class="grow t-label" style="line-height:1.5"><span style="font-weight:600">${t('الدليل:', 'Evidence:')}</span> ${t('عوّض', 'put')} ${mm(`${x}${o('=')}−1`)} ${t('في المعادلة الأصلية؛ الطرف الأول', 'into the original; the left side is')} ${mm(`3(−1${o('−')}2)${o('=')}−9`)} ${t('والطرف الثاني', 'and the right side is')} ${mm(`2(−1)${o('+')}5${o('=')}3`)}.</div>
        </div>`,
      { top: topbar({ title: t('تحقّق من حلّي', 'Check my solution') }),
        bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('تلميح آخر', 'Another hint'), 'outline', 'bulb')}${btn(t('عدّل السطر 2', 'Fix line 2'), 'primary grow', 'pencil')}</div>`) }),
      'all-correct': () => frame(`${probCard}
        <div class="tl-sec">${t('خطواتك', 'Your steps')}</div>
        ${lineRow(1, L1, 'ok')}
        ${lineRow(2, `3${x}${o('−')}2${x}${o('=')}5${o('+')}6`, 'ok')}
        ${lineRow(3, `${x}${o('=')}11`, 'ok')}
        <div class="row" style="gap:12px;margin-top:14px;padding:14px 16px;border-radius:var(--r-md);background:var(--correctContainer);align-items:flex-end;overflow:hidden">
          <div class="grow">
            <div class="t-title" style="color:var(--correct)">${t('كل خطواتك صحيحة', 'Every step is right')}</div>
            <div class="t-label" style="margin-top:6px">${t('وتحقّقنا بالتعويض', 'Checked by substitution')} ${mm(`${x}${o('=')}11`)}:</div>
            <div style="margin-top:4px;font-size:var(--s16)">${mm(`3(11${o('−')}2)${o('=')}27`)}</div>
            <div style="font-size:var(--s16)">${mm(`2(11)${o('+')}5${o('=')}27`)}</div>
          </div>
          <div class="fs-hide" style="width:92px;flex:none;margin:-10px -6px -16px 0">${companion('lama', 'success', 120)}</div>
        </div>`,
      { top: topbar({ title: t('تحقّق من حلّي', 'Check my solution') }),
        bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('احفظ', 'Save'), 'outline', 'bookmark')}${btn(t('تمرين مشابه', 'Similar exercise'), 'primary grow', 'refresh')}</div>`) }),
    },
  });

  /* ================= SCR-TOL-08 · graph lab (and thumbnails) ================= */
  const plot = ({ W = 353, H = 300, xmin = -1.2, xmax = 5.2, ymin = -2, f = (v) => v * v - 4 * v + 3, marks = true, trace = 3.5, small = false } = {}) => {
    const u = W / (xmax - xmin), ymax = ymin + H / u;
    const sx = (v) => (v - xmin) * u, sy = (v) => H - (v - ymin) * u;
    let g = '';
    for (let i = Math.ceil(xmin * 2) / 2; i <= xmax; i += 0.5) g += `<line x1="${sx(i)}" y1="0" x2="${sx(i)}" y2="${H}" stroke="var(${i % 1 ? '--gridLine' : '--outlineVariant'})" stroke-width="1" ${i % 1 ? '' : 'opacity=".7"'}/>`;
    for (let j = Math.ceil(ymin * 2) / 2; j <= ymax; j += 0.5) g += `<line x1="0" y1="${sy(j)}" x2="${W}" y2="${sy(j)}" stroke="var(${j % 1 ? '--gridLine' : '--outlineVariant'})" stroke-width="1" ${j % 1 ? '' : 'opacity=".7"'}/>`;
    g += `<line x1="0" y1="${sy(0)}" x2="${W}" y2="${sy(0)}" stroke="var(--onSurfaceVariant)" stroke-width="1.6"/><line x1="${sx(0)}" y1="0" x2="${sx(0)}" y2="${H}" stroke="var(--onSurfaceVariant)" stroke-width="1.6"/>`;
    if (!small) {
      for (let i = Math.ceil(xmin); i <= xmax; i++) if (i) g += `<text x="${sx(i)}" y="${sy(0) + 17}" text-anchor="middle" font-family="Inter" font-size="12" fill="var(--onSurfaceVariant)">${i < 0 ? '−' + -i : i}</text>`;
      for (let j = Math.ceil(ymin); j <= ymax; j++) if (j) g += `<text x="${sx(0) - 7}" y="${sy(j) + 4}" text-anchor="end" font-family="Inter" font-size="12" fill="var(--onSurfaceVariant)">${j < 0 ? '−' + -j : j}</text>`;
      g += `<text x="${W - 8}" y="${sy(0) - 8}" text-anchor="end" font-family="STIX Text" font-style="italic" font-size="17" fill="var(--mathInk)">x</text><text x="${sx(0) + 8}" y="16" font-family="STIX Text" font-style="italic" font-size="17" fill="var(--mathInk)">y</text>`;
    }
    let d = '', pen = false;
    for (let k = 0; k <= 400; k++) { const v = xmin + (xmax - xmin) * k / 400, y = f(v); if (y > ymax + 1 || y < ymin - 1) { pen = false; continue; } d += `${pen ? 'L' : 'M'}${sx(v).toFixed(1)} ${sy(y).toFixed(1)} `; pen = true; }
    let mk = '';
    const lab = (px, py, s, anchor = 'middle') => `<text x="${px}" y="${py}" text-anchor="${anchor}" font-family="STIX Text" font-size="15" fill="var(--mathInk)" paint-order="stroke" stroke="var(--surface)" stroke-width="5" stroke-linejoin="round">${s}</text>`;
    if (marks) {
      mk += `<line x1="${sx(2)}" y1="0" x2="${sx(2)}" y2="${H}" stroke="var(--onSurfaceVariant)" stroke-width="1.4" stroke-dasharray="5 5" opacity=".8"/>`;
      mk += `<text x="${sx(2) + 6}" y="18" font-family="STIX Text" font-size="14" fill="var(--onSurfaceVariant)" paint-order="stroke" stroke="var(--surface)" stroke-width="4"><tspan font-style="italic">x</tspan> = 2</text>`;
      mk += [1, 3].map((r) => `<circle cx="${sx(r)}" cy="${sy(0)}" r="7" fill="var(--secondary)" stroke="var(--surface)" stroke-width="3"/>`).join('');
      mk += lab(sx(1) - 6, sy(0) - 12, '(1, 0)', 'end') + lab(sx(3) - 10, sy(0) - 12, '(3, 0)', 'end');
      mk += `<circle cx="${sx(2)}" cy="${sy(-1)}" r="7" fill="var(--surface)" stroke="var(--primary)" stroke-width="3.5"/>` + lab(sx(2), sy(-1) + 26, '(2, −1)');
      mk += `<circle cx="${sx(0)}" cy="${sy(3)}" r="5" fill="var(--onSurfaceVariant)" stroke="var(--surface)" stroke-width="2"/>` + lab(sx(0) + 10, sy(3) + 5, '(0, 3)', 'start');
    }
    if (trace != null) {
      const ty = f(trace), m = 2 * trace - 4;
      const ta = trace - 0.4, tb = trace + 0.4;
      mk += `<line x1="${sx(ta)}" y1="${sy(ty + m * (ta - trace))}" x2="${sx(tb)}" y2="${sy(ty + m * (tb - trace))}" stroke="var(--secondary)" stroke-width="2.5" stroke-linecap="round"/>`;
      mk += `<line x1="${sx(trace)}" y1="${sy(ty)}" x2="${sx(trace)}" y2="${sy(0)}" stroke="var(--primary)" stroke-width="1.5" stroke-dasharray="3 4"/><line x1="${sx(trace)}" y1="${sy(ty)}" x2="${sx(0)}" y2="${sy(ty)}" stroke="var(--primary)" stroke-width="1.5" stroke-dasharray="3 4"/>`;
      mk += `<circle cx="${sx(trace)}" cy="${sy(ty)}" r="14" fill="var(--primary)" opacity=".18"/><circle cx="${sx(trace)}" cy="${sy(ty)}" r="8" fill="var(--primary)" stroke="var(--surface)" stroke-width="3"/>`;
      mk += `<rect x="${sx(trace) - 122}" y="${sy(ty) - 44}" width="104" height="28" rx="14" fill="var(--onSurface)"/><text x="${sx(trace) - 70}" y="${sy(ty) - 25}" text-anchor="middle" font-family="STIX Text" font-size="15" fill="var(--surface)">(3.5, 1.25)</text>`;
    }
    return `<svg width="${W}" height="${H}" style="display:block" class="tl-ltr"><g>${g}</g><path d="${d}" fill="none" stroke="var(--primary)" stroke-width="${small ? 2.5 : 3.2}" stroke-linecap="round" stroke-linejoin="round"/>${mk}</svg>`;
  };

  register('SCR-TOL-08', {
    stage: 'bac', group: 'tools', title: 'Graph lab · roots, vertex, trace', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        <div class="tl-fnrow" style="margin-top:2px"><span class="tl-swatch" style="background:var(--primary)"></span><div class="grow" style="font-size:var(--s20)">${mm(`${fx()}${o('=')}${PARAB}`)}</div><span class="iconbtn" style="color:var(--onSurfaceVariant)">${ico('more', 22)}</span></div>
        <div class="tl-gwrap">${plot({ H: 372 })}<div class="tl-zoom" style="right:10px;top:auto;bottom:10px"><span>${ic('home2', 22)}</span></div></div>
        <div class="row fs-wrap" style="gap:8px;margin-top:10px;flex-wrap:wrap">
          <span class="tl-pchip" style="background:var(--surfaceContainer)"><span class="tl-pdot" style="background:var(--secondary)"></span>${t('جذران', 'Roots')} ${mm(`${x}${o('=')}1, 3`)}</span>
          <span class="tl-pchip" style="background:var(--surfaceContainer)"><span class="tl-pdot" style="background:var(--surface);box-shadow:inset 0 0 0 3px var(--primary)"></span>${t('الرأس', 'Vertex')} ${mm('(2, −1)')}</span>
        </div>`,
      { top: topbar({ title: t('مختبر الرسم', 'Graph lab'), actions: `${ib('table')}${ib('plus')}` }),
        bottom: `<div class="tl-panel">
          <div class="row between" style="gap:8px"><span class="t-label-l">${t('تتبّع النقطة', 'Trace')}</span><span class="t-label muted row" style="gap:6px">${ico('eye', 16)}${t('وصف نصي للرسم', 'Text description')}</span></div>
          <div class="row" style="gap:8px;margin-top:10px">
            <div class="tl-kv grow"><span class="k1">${t('الفاصلة', 'Abscissa')} ${mm(x)}</span><span class="v1">${mm('3.5')}</span></div>
            <div class="tl-kv grow"><span class="k1">${t('الصورة', 'Value')} ${mm(fx())}</span><span class="v1">${mm('1.25')}</span></div>
            <div class="tl-kv grow" style="box-shadow:inset 0 0 0 1.5px var(--secondary)"><span class="k1">${t('الميل', 'Slope')} ${mm(`${I('f')}′(${x})`)}</span><span class="v1">${mm('3')}</span></div>
          </div>
          <div class="tl-ltr" style="margin-top:12px;height:28px;position:relative"><div style="position:absolute;left:0;right:0;top:12px;height:4px;border-radius:2px;background:var(--outlineVariant)"></div><div style="position:absolute;left:0;width:73%;top:12px;height:4px;border-radius:2px;background:var(--primary)"></div><div style="position:absolute;left:calc(73% - 12px);top:2px;width:24px;height:24px;border-radius:12px;background:var(--primary);box-shadow:0 0 0 5px color-mix(in srgb,var(--primary) 22%,transparent)"></div></div>
        </div>` }).replace('<div class="gesture"></div>', '<div class="gesture" style="background:var(--surfaceContainer)"></div>'),
    },
  });

  /* ================= SCR-TOL-07 · unsupported ================= */
  register('SCR-TOL-07', {
    stage: 'bac', group: 'tools', title: 'Solver · unsupported, honest alternative', variants: ['en', 'fs2'],
    states: {
      default: () => {
        const f5 = (v) => v ** 5 - v - 1;
        return frame(`
        <div class="tl-ed idle" style="margin-top:6px"><div class="tl-edm">${mm(`${sq(x, '5')}${o('−')}${x}${o('−')}1${o('=')}0`)}</div></div>
        <div class="row" style="gap:12px;margin-top:16px;align-items:flex-start">
          <span class="tl-ic" style="width:44px;height:44px;border-radius:14px;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ic('compass', 24)}</span>
          <div class="grow"><div class="t-title" style="font-family:var(--font-display)">${t('لا نملك خطوات دقيقة لهذه المعادلة', "We can't give exact steps for this one")}</div>
          <div class="t-body muted" style="margin-top:4px">${t('معادلة من الدرجة الخامسة، وليس لها طريقة جبرية عامة في منهجك. لن نخمّن خطوات قد تكون خاطئة.', "It's a degree-5 equation, and your course has no general algebraic method for it. We won't guess steps that might be wrong.")}</div></div>
        </div>
        <div class="tl-sec">${t('أفضل ما يمكنك فعله', 'Best way forward')}</div>
        <div class="tl-card" style="padding:12px;display:flex;gap:12px;align-items:center">
          <div style="border-radius:12px;overflow:hidden;flex:none;box-shadow:inset 0 0 0 1px var(--outlineVariant)" class="fs-hide">${plot({ W: 96, H: 84, xmin: -0.6, xmax: 2, ymin: -1.6, f: f5, marks: false, trace: null, small: true }).replace('</svg>', `<circle cx="${(1.1673 + 0.6) * 96 / 2.6}" cy="${84 - 1.6 * 96 / 2.6}" r="5" fill="var(--secondary)" stroke="var(--surface)" stroke-width="2"/></svg>`)}</div>
          <div class="grow"><div class="t-label-l">${t('قدّر الجذر بالرسم', 'Estimate the root on a graph')}</div><div class="t-label muted" style="margin-top:3px">${t('المنحني يقطع محور الفواصل مرة واحدة قرب', 'The curve crosses the x-axis once near')} ${mm(`${x}${o('≈')}1.167`)}</div></div>
          <span class="muted">${ico(AR ? 'chevL' : 'chevR', 20)}</span>
        </div>
        <div class="tl-card" style="padding:12px;display:flex;gap:12px;align-items:center;margin-top:10px">
          <span class="tl-ic" style="width:44px;height:44px;border-radius:13px;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('book', 22)}</span>
          <div class="grow"><div class="t-label-l">${t('في كتابك: مبرهنة القيم الوسطى', 'In your book: intermediate value theorem')}</div><div class="t-label muted" style="margin-top:3px">${mm(`${fx('1')}${o('=')}−1${o('&lt;')}0`)} ${t('و', 'and')} ${mm(`${fx('2')}${o('=')}29${o('&gt;')}0`)}${t('، إذن يوجد جذر في', ', so a root lies in')} ${mm(']1, 2[')}</div></div>
          <span class="muted">${ico(AR ? 'chevL' : 'chevR', 20)}</span>
        </div>
        <div class="row" style="gap:8px;margin-top:14px;justify-content:center">${btn(t('ما الذي يحلّه المحلّل؟', 'What does the solver cover?'), 'text')}</div>`,
        { top: solverTop(), bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('عدّل المسألة', 'Edit problem'), 'outline', 'pencil')}${btn(t('افتح في مختبر الرسم', 'Open in graph lab'), 'primary grow', 'graph')}</div>`) });
      },
    },
  });

  /* ================= SCR-TOL-10 · history & saved ================= */
  const TYPE = {
    calc: ['calc', 'var(--primaryContainer)', 'var(--onPrimaryContainer)', 'الحاسبة', 'Calculator'],
    solve: ['search', 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 'المحلّل', 'Solver'],
    check: ['check2', 'var(--hintContainer)', 'var(--hint)', 'تحقّق من حلّي', 'Check'],
    graph: ['graph', 'var(--surfaceContainerHigh)', 'var(--onSurface)', 'مختبر الرسم', 'Graph lab'],
  };
  const hrow = (type, math, meta, saved = false, status = '') => { const [i, bg, fg, a, e] = TYPE[type];
    return `<div class="tl-hrow"><span class="tl-hico" style="background:${bg};color:${fg}">${ic(i, 22)}</span>
      <div class="grow" style="min-width:0"><div class="tl-hm">${mm(math)}</div><div class="t-label muted" style="margin-top:3px">${t(a, e)} · ${meta}</div>${status}</div>
      <span class="iconbtn" style="color:${saved ? 'var(--primary)' : 'var(--onSurfaceVariant)'}">${saved ? icoFill('bookmark', 22) : ico('bookmark', 22)}</span></div>`; };
  const histTop = () => topbar({ title: t('السجل والمحفوظات', 'History & saved'), actions: `${ib('search')}${ib('more')}` });
  const histTabs = (on) => `<div class="tl-seg" style="display:flex;margin-top:4px"><span class="${on === 'h' ? 'on' : ''}" style="flex:1;justify-content:center">${t('السجل', 'History')}</span><span class="${on === 's' ? 'on' : ''}" style="flex:1;justify-content:center">${t('المحفوظات', 'Saved')} <span class="num" style="font-size:var(--s12_5)">4</span></span></div>`;
  register('SCR-TOL-10', {
    stage: 'g9', group: 'tools', title: 'History & saved', variants: ['en', 'fs2'],
    states: {
      history: () => frame(`${histTabs('h')}
        <div class="tl-fchips" style="margin-top:12px">${[t('الكل', 'All'), t('الحاسبة', 'Calculator'), t('المحلّل', 'Solver'), t('تحقّق', 'Check'), t('الرسم', 'Graph')].map((s, i) => chip(s, i ? '' : 'sel')).join('')}</div>
        <div class="tl-group">${t('اليوم', 'Today')}</div>
        ${hrow('check', LIN, '10:24', false, `<div class="t-label row" style="gap:4px;margin-top:3px;color:var(--incorrect);font-weight:600">${icoFill('x', 14)}${t('السطر 2 يحتاج مراجعة', 'Line 2 to recheck')}</div>`)}
        ${hrow('solve', `${sq(x)}${o('−')}9${o('=')}0<span style="color:var(--onSurfaceVariant)">${o('→')}</span>{−3, 3}`, '10:12', true)}
        ${hrow('calc', `${R('12')}${o('=')}2${R('3')}`, '09:58', true)}
        <div class="tl-group">${t('أمس', 'Yesterday')}</div>
        ${hrow('graph', `${fx()}${o('=')}2${x}${o('−')}1`, '18:40', true)}
        ${hrow('calc', `${F('1', '3')}${o('+')}${F('1', '6')}${o('=')}${F('1', '2')}`, '18:31')}
        <div class="t-label muted row" style="gap:6px;margin-top:10px">${ico('shield', 16)}<span>${t('السجل محفوظ على هذا الجهاز لملفك فقط.', 'History stays on this device, in your profile only.')}</span></div>`,
      { top: histTop() }),
      saved: () => frame(`${histTabs('s')}
        <div class="t-label muted" style="margin:12px 4px 0">${t('مرتّبة حسب الدرس', 'Grouped by lesson')}</div>
        <div class="tl-group">${t('المعادلات من الدرجة الثانية', 'Quadratic equations')}</div>
        ${hrow('solve', `${sq(x)}${o('−')}9${o('=')}0<span style="color:var(--onSurfaceVariant)">${o('→')}</span>{−3, 3}`, t('ملاحظتي: لا تنسَ الحل السالب', 'My note: keep the negative root'), true)}
        <div class="tl-group">${t('التابع الخطي', 'Linear functions')}</div>
        ${hrow('graph', `${fx()}${o('=')}2${x}${o('−')}1`, t('الميل 2', 'slope 2'), true)}
        <div class="tl-group">${t('الجذر التربيعي · الوحدة 1', 'Square roots · Unit 1')}</div>
        ${hrow('calc', `${R('12')}${o('=')}2${R('3')}`, t('تبسيط جذر', 'simplifying a root'), true)}
        ${hrow('calc', `${R('18')}${o('+')}${R('8')}${o('=')}<span style="display:inline-flex;align-items:center;white-space:nowrap">5${R('2')}</span>`, t('جمع جذور', 'adding roots'), true)}`,
      { top: histTop() }),
      empty: () => frame(`${histTabs('h')}
        <div style="text-align:center;margin-top:36px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'thinking', 150)}</div>
          <div class="t-title-l" style="margin-top:10px">${t('لا شيء هنا بعد', 'Nothing here yet')}</div>
          <div class="t-body muted" style="margin:6px auto 0;max-width:290px" class="fs-full">${t('كل ما تحسبه أو تحلّه أو تتحقّق منه يظهر هنا، لتعود إليه وقت المراجعة.', 'Everything you calculate, solve or check shows up here, ready for revision.')}</div>
          <div class="row fs-col" style="gap:10px;margin-top:20px;justify-content:center;flex-wrap:wrap;max-width:100%">${btn(t('افتح الحاسبة', 'Open calculator'), 'tonal', 'calc')}${btn(t('تحقّق من حلّ', 'Check a solution'), 'outline', 'check')}</div>
        </div>`, { top: histTop() }),
    },
  });

  /* ================= SCR-TOL-01 · tools hub ================= */
  const hubHeader = () => `<div class="row between" style="padding:8px 20px 6px;gap:8px">
      <div><div class="t-headline">${t('الأدوات', 'Tools')}</div><div class="t-label muted" style="margin-top:2px">${t('تساعدك على الفهم، لا على النسخ', 'Built to help you understand, not copy')}</div></div>
      <span class="iconbtn tonal">${ico('clock', 22)}</span></div>`;
  const miniLines = () => `<div class="tl-ltr" style="background:var(--surface);border-radius:12px;padding:8px 10px;box-shadow:var(--elev-float);transform:rotate(${AR ? -3 : 3}deg);width:150px">
      ${[[L1, 'ok'], [`3${x}${o('−')}2${x}${o('=')}5${o('−')}6`, 'bad'], [`${x}${o('=')}−1`, 'dim']].map(([m, k]) => `<div style="display:flex;align-items:center;justify-content:space-between;gap:4px;min-height:26px;${k === 'dim' ? 'opacity:.45' : ''}">${mm(m, 'font-size:var(--s12_5)')}<span style="color:var(--${k === 'ok' ? 'correct' : k === 'bad' ? 'incorrect' : 'onSurfaceVariant'})">${k === 'dim' ? '' : icoFill(k === 'ok' ? 'check' : 'x', 13)}</span></div>`).join('')}</div>`;
  const tiles = (off) => {
    const tile = (icon, bg, fg, title, sub, math) => `<div class="tl-tile ${off ? 'off' : ''}">${off ? `<span class="tl-lockb">${ico('lock', 18)}</span>` : ''}<div class="row" style="gap:10px"><span class="tl-tico" style="background:${bg};color:${fg};margin:0">${ic(icon, 22)}</span><div class="t-label-l grow">${title}</div></div><div class="t-label muted" style="margin-top:6px">${sub}</div><div class="tl-tm">${math}</div></div>`;
    return `<div class="tl-tiles">
      ${tile('calc', 'var(--primaryContainer)', 'var(--onPrimaryContainer)', t('الحاسبة', 'Calculator'), t('كسور وجذور بدقة', 'Exact fractions & roots'), mm(`${R('12')}${o('=')}2${R('3')}`))}
      ${tile('search', 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', t('المحلّل', 'Solver'), t('خطوة بخطوة مع «لماذا»', 'Step by step, with “why”'), mm(`2${x}${o('−')}3${o('=')}7`))}
      ${tile('graph', 'color-mix(in srgb, var(--tertiary) 30%, var(--surface))', 'var(--onSurface)', t('مختبر الرسم', 'Graph lab'), t('جذور ورأس وتتبّع', 'Roots, vertex, trace'), `<span class="fs-hide" style="display:block;margin:-4px 0 -6px">${plot({ W: 130, H: 44, xmin: -0.4, xmax: 4.4, ymin: -1.3, marks: false, trace: null, small: true })}</span>`)}
      ${tile('bookmark', 'var(--surfaceContainerHigh)', 'var(--onSurface)', t('السجل والمحفوظات', 'History & saved'), t('4 محفوظة', '4 saved'), `<span class="t-label muted">${t('آخرها اليوم', 'Latest: today')}</span>`)}
    </div>`;
  };
  register('SCR-TOL-01', {
    stage: 'g9', group: 'tools', title: 'Tools hub', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:16px 18px">
          <div class="grid-paper" style="position:absolute;inset:0;opacity:.45"></div>
          <div class="fs-hide" style="position:absolute;top:18px;${AR ? 'left' : 'right'}:14px">${miniLines()}</div>
          <div class="fs-full" style="position:relative;max-width:178px">
            <div class="t-label" style="font-weight:600;opacity:.85">${t('ابدأ من هنا', 'Start here')}</div>
            <div class="t-title-l" style="margin-top:2px">${t('تحقّق من حلّي', 'Check my solution')}</div>
            <div class="t-body" style="opacity:.9;margin-top:2px;line-height:1.45">${t('اكتب خطواتك، ونريك أول خطوة تحتاج مراجعة.', "Enter your steps; we'll find the first one to recheck.")}</div>
            <div style="margin-top:12px">${btn(t('ابدأ', 'Start'), 'primary', 'pencil')}</div>
          </div>
        </div>
        <div style="margin-top:12px">${tiles(false)}</div>
        <div class="tl-sec">${t('آخر ما فعلته', 'Pick up where you left off')}</div>
        <div class="tl-card" style="padding:0 12px">${hrow('check', LIN, t('أمس', 'Yesterday'), false, `<div class="t-label row" style="gap:4px;margin-top:3px;color:var(--incorrect);font-weight:600">${icoFill('x', 14)}${t('السطر 2 يحتاج مراجعة', 'Line 2 to recheck')}</div>`).replace(/<span class="iconbtn"[^]*?<\/span><\/div>$/, `<span class="muted">${ico(AR ? 'chevL' : 'chevR', 20)}</span></div>`)}</div>`,
      { top: hubHeader(), nav: 'tools' }),
      'exam-lock': () => frame(`
        <div class="card" style="display:flex;gap:12px;align-items:flex-start;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">
          <span class="tl-ic" style="width:44px;height:44px;border-radius:14px;background:var(--surface);color:var(--secondary)">${ico('lock', 22)}</span>
          <div class="grow"><div class="t-title">${t('الأدوات متوقفة أثناء الامتحان', 'Tools are paused during the exam')}</div>
          <div class="t-body" style="margin-top:2px">${t('تعود تلقائيًا بعد تسليم الامتحان التجريبي، ليكون تقديرك لجاهزيتك صادقًا.', 'They come back after you submit the mock exam, so your readiness score stays honest.')}</div>
          <div class="row" style="gap:6px;margin-top:8px">${ico('timer', 18)}<span class="num" style="font-size:var(--s15)">1:12:40</span><span class="t-label">${t('متبقية', 'left')}</span></div></div>
        </div>
        <div style="margin-top:12px">${tiles(true)}</div>
        <div style="margin-top:14px">${btn(t('عُد إلى الامتحان', 'Back to the exam'), 'primary block', 'exam')}</div>`,
      { top: hubHeader(), nav: 'tools' }),
    },
  });
})();
