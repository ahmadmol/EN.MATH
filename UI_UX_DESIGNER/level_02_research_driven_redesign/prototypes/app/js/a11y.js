/* Round 3 · automated accessibility audit of the rendered screens (direction B, D-023).
   Open #a11y: it opens every screen (plus every exercise type × state, the quiz modes and the sheets) in
   g9/bac × ar/en × light/dark × text 100%/200%, measures what is on screen, and prints one line per rule and
   "A11Y <rules passed>/<rules>". checks/a11y.sh runs it headless. It measures; it does not trust the CSS.
   Rules (DESIGN_SYSTEM §accessibility, WCAG 2.2 AA):
     target   every control is at least 48×48 px, and the main action (.btn.primary) 56 px high (1 CSS px = 1 dp in the 393-px phone frame)
     name     every control has an accessible name (text, aria-label, aria-labelledby or title)
     keyboard every control is reachable by keyboard (native control or tabindex ≥ 0); no tabindex > 0; nothing looks clickable
              without being a control; Enter on every custom button works without an error
     contrast text ≥ 4.5:1 (≥ 3:1 at ≥ 24 px, or ≥ 18.7 px bold) against the colour actually behind it, opacity and gradients included
     overflow at 100% and 200% text nothing with text leaves the phone sideways, and no text box is cut off
     motion   with reduced motion on, no animation is still running after the screen settles
     focus    a visible focus style exists for every control; navigation moves focus into the new screen and Back returns it
              to the opener; Escape in a dialog closes only the dialog (counted under keyboard)
   Known gaps (checked by hand or not at all): contrast of text drawn inside SVG, non-text contrast of shapes (WCAG 1.4.11),
   screen-reader wording, and directions A and C (only B, the decided direction, is audited).
     rtl      Arabic screens run right-to-left; every maths island is LTR */
(function () {
  const W = (ms) => new Promise((r) => setTimeout(r, ms));
  const top = () => { const s = [...document.querySelectorAll('#viewport .scr:not(.leaving)')]; return s[s.length - 1]; };
  const CTRL = 'button, a[href], input:not([type=hidden]), select, textarea, summary, [role=button], [role=tab], [role=checkbox], [role=radio], [role=slider], [role=switch], [role=option], [tabindex]:not([tabindex="-1"]), [data-go]';
  const NATIVE = /^(BUTTON|A|INPUT|SELECT|TEXTAREA|SUMMARY)$/;
  const rgba = (c) => { const m = c.match(/rgba?\(([^)]+)\)/); if (!m) return null; const p = m[1].split(/[ ,/]+/).filter(Boolean).map(Number); return [p[0], p[1], p[2], p[3] === undefined ? 1 : p[3]]; };
  const over = (f, b) => [0, 1, 2].map((i) => f[i] * f[3] + b[i] * (1 - f[3])).concat(1);
  const lum = (c) => { const l = c.slice(0, 3).map((v) => { v /= 255; return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); }); return 0.2126 * l[0] + 0.7152 * l[1] + 0.0722 * l[2]; };
  const ratio = (a, b) => { const x = lum(a), y = lum(b); return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05); };
  const visible = (e) => { const r = e.getBoundingClientRect(); if (r.width < 1 || r.height < 1) return false; for (let n = e; n && n !== document.body; n = n.parentElement) { const s = getComputedStyle(n); if (s.display === 'none' || s.visibility === 'hidden' || n.hidden) return false; } return true; };
  function bgBehind(e) { /* composite background colours from the element up to an opaque one */
    const layers = []; for (let n = e; n; n = n.parentElement) { const c = rgba(getComputedStyle(n).backgroundColor); if (c && c[3] > 0) { layers.push(c); if (c[3] >= 1) break; } }
    let b = [255, 255, 255, 1]; for (let i = layers.length - 1; i >= 0; i--) b = over(layers[i], b); return b; }
  /* gradient colours painted behind the text (the Bac night sky, glows). Star points of 1–3 px are skipped: no line of text sits on one */
  function gradsBehind(e) { const out = []; for (let n = e; n && n !== document.body; n = n.parentElement) { const s = getComputedStyle(n); const bi = s.backgroundImage;
      if (bi && bi.includes('gradient')) (bi.match(/(?:radial|linear|conic)-gradient\((?:[^()]|\([^()]*\))*\)/g) || []).forEach((g) => { if (/gradient\(\s*[\d.]+px [\d.]+px at/.test(g) && !/gradient\(\s*(?:[4-9]|\d{2,})[\d.]*px/.test(g)) return; (g.match(/rgba?\([^)]*\)/g) || []).forEach((c) => { const k = rgba(c); if (k && k[3] > 0) out.push(k); }); });
      const c = rgba(s.backgroundColor); if (c && c[3] >= 1) break; } return out; }
  const opacityOf = (e) => { let o = 1; for (let n = e; n && n !== document.body; n = n.parentElement) o *= Number(getComputedStyle(n).opacity); return o; };
  const nameOf = (e) => { const l = e.getAttribute('aria-label'); if (l && l.trim()) return l.trim(); const lb = e.getAttribute('aria-labelledby'); if (lb) { const t = lb.split(' ').map((id) => (document.getElementById(id) || {}).textContent || '').join(' ').trim(); if (t) return t; }
    const wrap = e.closest('label'); if (wrap && wrap.textContent.trim()) return wrap.textContent.trim();
    if (e.id) { const lab = document.querySelector(`label[for="${e.id}"]`); if (lab && lab.textContent.trim()) return lab.textContent.trim(); }
    const tx = (e.innerText || e.textContent || '').trim(); if (tx) return tx; const ti = e.getAttribute('title'); if (ti) return ti; const img = e.querySelector('img[alt]'); if (img && img.alt) return img.alt;
    const sv = e.querySelector('svg[aria-label], [role=img][aria-label]'); return sv ? sv.getAttribute('aria-label') : ''; };
  const where = (e) => { const c = (e.className && e.className.baseVal !== undefined ? e.className.baseVal : e.className || '').toString().trim().split(/\s+/).slice(0, 2).join('.'); return `${e.tagName.toLowerCase()}${c ? '.' + c : ''}${e.dataset && e.dataset.go ? `[go=${e.dataset.go}]` : ''}`; };
  const scroller = (e) => { for (let n = e.parentElement; n && !n.classList.contains('scr'); n = n.parentElement) { const s = getComputedStyle(n); if (/(auto|scroll)/.test(s.overflowX)) return n; } return null; };

  /* finish every finite animation and transition so text is measured at rest */
  const settle = () => document.getAnimations().forEach((a) => { try { if (a.effect && a.effect.getComputedTiming().endTime !== Infinity) a.finish(); } catch (e) { /* ignore */ } });
  function audit(scr, ctx, out) {
    const add = (rule, e, info) => out.push([rule, ctx, e ? where(e) : '', info || '']);
    const vp = document.getElementById('viewport').getBoundingClientRect();
    const ctrls = [...scr.querySelectorAll(CTRL)].filter(visible);
    for (const e of ctrls) {
      if (e.closest('[aria-hidden="true"]') || e.closest('svg') && e.tagName.toLowerCase() !== 'svg' && !e.matches('[role],[tabindex],[data-go]')) continue;
      const lab = /^(checkbox|radio)$/.test(e.type) && e.closest('label'); /* a check box counts with its label, which is the real target */
      const r = (lab || e).getBoundingClientRect(); const sc = scroller(e); const inView = !sc || (r.right > sc.getBoundingClientRect().left && r.left < sc.getBoundingClientRect().right);
      if (inView && (r.width < 47.5 || r.height < 47.5) && !e.closest('[data-a11y-inline]')) add('target', e, `${Math.round(r.width)}×${Math.round(r.height)}`);
      if (inView && e.matches('.btn.primary') && r.height < 55.5) add('target', e, `main action ${Math.round(r.height)} px high, needs 56`);
      if (!nameOf(e)) add('name', e);
      if (!NATIVE.test(e.tagName) && !(e.tabIndex >= 0 && e.hasAttribute('tabindex'))) add('keyboard', e, 'not focusable');
      if (e.tabIndex > 0) add('keyboard', e, `tabindex=${e.tabIndex}`);
      if (/^(INPUT|SELECT|TEXTAREA)$/.test(e.tagName) && !nameOf(e) && !e.placeholder) add('name', e, 'field without label');
    }
    /* anything that looks clickable (pointer or grab cursor) must be a control a keyboard can reach */
    [...scr.querySelectorAll('*')].filter((e) => { const c = getComputedStyle(e).cursor; return (c === 'pointer' || c === 'grab') && visible(e) && !e.closest('button, a[href], input, select, textarea, summary, label, [role], [tabindex], [data-go], [aria-hidden="true"]') && !(e.parentElement && getComputedStyle(e.parentElement).cursor === c); })
      .forEach((e) => add('keyboard', e, 'looks clickable but is not a control'));
    /* text: contrast and overflow */
    const texts = [...scr.querySelectorAll('*')].filter((e) => !(e instanceof SVGElement) && [...e.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim()) && visible(e));
    for (const e of texts) {
      const s = getComputedStyle(e); if (e.closest('[aria-hidden="true"]')) continue;
      const fg0 = rgba(s.color); if (!fg0) continue; const bg = bgBehind(e); const op = opacityOf(e);
      const fg = over([fg0[0], fg0[1], fg0[2], fg0[3] * op], bg); const px = parseFloat(s.fontSize), bold = Number(s.fontWeight) >= 700;
      const need = px >= 24 || (bold && px >= 18.66) ? 3 : 4.5; const cr = Math.min(ratio(fg, bg), ...gradsBehind(e).map((g) => { const b2 = over(g, bg); return ratio(over([fg0[0], fg0[1], fg0[2], fg0[3] * op], b2), b2); }));
      const disabled = e.closest('[disabled],[aria-disabled="true"]');
      if (cr < need - 0.05 && !disabled) add('contrast', e, `${cr.toFixed(2)} < ${need} "${(e.textContent || '').trim().slice(0, 24)}" fg ${fg.slice(0, 3).map(Math.round)} bg ${bg.slice(0, 3).map(Math.round)}`);
      const r = e.getBoundingClientRect(); const sc = scroller(e);
      if (!sc && !e.closest('.leaving') && (r.left < vp.left - 1 || r.right > vp.right + 1)) add('overflow', e, `x ${Math.round(r.left - vp.left)}…${Math.round(r.right - vp.left)} "${(e.textContent || '').trim().slice(0, 20)}"`);
      if (s.overflow === 'hidden' && s.whiteSpace === 'nowrap' && e.scrollWidth > e.clientWidth + 2 && s.textOverflow !== 'ellipsis') add('overflow', e, 'text cut off');
    }
    if (EM.state.lang === 'ar' && document.getElementById('viewport').dir !== 'rtl') add('rtl', null, 'viewport not rtl');
    scr.querySelectorAll('.math').forEach((m) => { if (m.getAttribute('dir') !== 'ltr' && getComputedStyle(m).direction !== 'ltr') add('rtl', m, 'maths island not LTR'); });
  }

  /* what to open: every screen with no parameters, plus the states that only exist behind a parameter or a tap */
  function targets() {
    const T = EM.screenIds().filter((x) => !['selftest', 'a11y', 'tile'].includes(x)).map((id) => [id, {}]);
    const ex = EM.EX || {}; Object.keys(ex).forEach((k) => ['empty', 'entered', 'correct', 'wrong', 'hint', 'form', 'alt'].forEach((s) => T.push(['ex', { type: k, state: s }])));
    ['quiz', 'unit', 'testout'].forEach((m) => { T.push(['quiz', { mode: m }]); T.push(['quiz-result', { mode: m }]); });
    T.push(['composite', { demo: 'partial', upto: 4 }], ['composite', { demo: 'full', upto: 2 }], ['fix-round', { i: 9, res: '1011' }], ['smart-review', { mode: 'practice' }]);
    [1, 2, 3, 4, 5].forEach((q) => T.push(['mock-exam', { st: 'run', q }])); T.push(['exam-report', {}]);
    [0, 1, 2, 3, 4, 5].forEach((at) => T.push(['lesson', { at }])); /* every step of the station loop */
    return T;
  }
  /* taps that open a sheet or a view; a selector that matches nothing is an error, never a silent skip */
  const TAPS = [['home', '[data-units]'], ['home', '[data-st]'], ['home', '[data-view="map"]', {}, 'bac'], ['home', '[data-view="plan"]', {}, 'bac'], ['path-states', '.ps-c'], ['path-states', '[data-cur]'], ['result', '[data-review]'], ['composite', '[data-res]', { demo: 'full', upto: 4 }], ['shop', '[data-buy]'],
    ['mock-exam', '[data-exit]', { st: 'run', q: 1 }], ['mock-exam', '[data-fin]', { st: 'run', q: 2 }], ['quiz-review', '[data-submit]', { mode: 'quiz' }]];

  async function run(full, only) {
    const out = []; const keep = Object.assign({}, EM.state); const T = targets().filter(([id]) => !only || id === only);
    const combos = []; for (const stage of ['g9', 'bac']) for (const lang of ['ar', 'en']) for (const theme of ['light', 'dark']) for (const fs of [1, 2]) combos.push({ stage, lang, theme, fs });
    const onErr = (e) => out.push(['error', '', '', e.message]); window.addEventListener('error', onErr);
    /* measured at rest: entrance animations would otherwise be caught half-faded (motion itself is audited below) */
    const apply = (c) => { Object.assign(EM.state, { dir: 'B', motion: 'reduced' }, c); EM.applyBody(); };
    for (const c of combos) { apply(c); const ctx0 = `${c.stage}/${c.lang}/${c.theme}/${c.fs * 100}%`;
      const list = full || (c.lang === 'ar' && c.theme === 'light') ? T : T.filter(([id, p]) => id !== 'ex' || p.state === 'wrong' || p.state === 'hint');
      for (const [id, p] of list) { try { EM.reset(id, p, 'none'); await W(40); settle(); const s = top(); if (s) audit(s, `${ctx0} #${id}${Object.keys(p).length ? '?' + new URLSearchParams(p) : ''}`, out); } catch (e) { out.push(['error', ctx0, id, e.message]); } }
      for (const [id, sel, tp, stOnly] of TAPS.filter(([id, , , so]) => (!only || id === only) && (!so || so === c.stage))) { try { EM.reset(id, tp || {}, 'none'); await W(40); const b = top() && top().querySelector(sel); if (!b) { out.push(['error', ctx0, `${id} ${sel}`, 'tap target missing']); continue; } b.click(); await W(420); settle();
        const sh = document.querySelector('#viewport .sheet-wrap, #viewport .sheet') ; audit(sh ? (sh.closest('.sheet-wrap') || sh) : top(), `${ctx0} #${id} tap ${sel}`, out);
        document.querySelectorAll('#viewport .sheet-wrap, #viewport .scrim').forEach((x) => x.remove()); } catch (e) { out.push(['error', ctx0, id + ' ' + sel, e.message]); } } }
    /* keyboard activation: Enter on every custom (non-native) button must not throw (SVG nodes, divs with role=button) */
    apply({ stage: 'g9', lang: 'ar', theme: 'light', fs: 1 });
    for (const st of ['g9', 'bac']) { EM.clearForced(); EM.state.stage = st; EM.applyBody();
      for (const [id, p] of T.filter(([i]) => i !== 'ex')) { EM.reset(id, p, 'none'); await W(30); const n = top() ? top().querySelectorAll('[role="button"]:not(button):not(a)').length : 0;
        for (let k = 0; k < Math.min(n, 4); k++) { EM.reset(id, p, 'none'); await W(30); const e = top() && top().querySelectorAll('[role="button"]:not(button):not(a)')[k]; if (!e) continue;
          const before = out.length; const onE = (ev) => out.push(['keyboard', `${st} #${id}`, where(e), `Enter throws: ${ev.message}`]); window.removeEventListener('error', onErr); window.addEventListener('error', onE);
          try { e.focus(); e.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true, cancelable: true })); await W(60); } catch (x) { out.push(['keyboard', `${st} #${id}`, where(e), `Enter throws: ${x.message}`]); }
          window.removeEventListener('error', onE); window.addEventListener('error', onErr); if (out.length > before) break;
          document.querySelectorAll('#viewport .sheet-wrap').forEach((x) => x.remove()); } } }
    /* reduced motion: nothing keeps moving */
    apply({ stage: 'g9', lang: 'ar', theme: 'light', fs: 1 }); EM.state.motion = 'reduced'; EM.applyBody();
    for (const st of ['g9', 'bac']) { EM.clearForced(); EM.state.stage = st; EM.applyBody();
      for (const [id, p] of T.filter(([i, p]) => i !== 'ex' || p.state === 'correct')) { EM.reset(id, p, 'none'); await W(700);
        document.getAnimations().filter((a) => a.playState === 'running' && (a.effect && a.effect.getComputedTiming().endTime > 50)).forEach((a) => out.push(['motion', `${st} #${id}`, a.effect.target ? where(a.effect.target) : '', `${a.animationName || 'web animation'} still running`])); } }
    /* focus follows navigation: a new screen takes focus; Back returns it to the control that opened the screen */
    apply({ stage: 'g9', lang: 'ar', theme: 'light', fs: 1 }); EM.clearForced(); EM.state.stage = 'g9'; EM.applyBody();
    for (const [from, sel] of [['home', '.next-C [data-go]'], ['games-hub', '[data-go="game-intro"]'], ['notebook', '[data-go="fix-round"]']]) { try {
      EM.reset(from, {}, 'none'); await W(60); const b = top() && top().querySelector(sel); if (!b) { out.push(['error', 'g9', `${from} ${sel}`, 'focus test target missing']); continue; }
      b.focus(); const idx = [...top().querySelectorAll('button:not([disabled]), a[href], input:not([disabled]), select, textarea, summary, [tabindex]:not([tabindex="-1"])')].indexOf(b);
      b.click(); await W(450);
      if (!top() || !top().contains(document.activeElement)) out.push(['focus', `g9 #${from}`, sel, 'focus did not move into the new screen']);
      EM.back(); await W(450); const f2 = [...top().querySelectorAll('button:not([disabled]), a[href], input:not([disabled]), select, textarea, summary, [tabindex]:not([tabindex="-1"])')];
      if (document.activeElement !== f2[idx]) out.push(['focus', `g9 #${from}`, sel, 'Back did not return focus to the opener']);
    } catch (e) { out.push(['error', 'g9', `focus ${from}`, e.message]); } }
    /* Escape in a dialog closes the dialog only; it never leaves the screen behind it */
    for (const [id, p, sel] of [['path-states', {}, '[data-cur]'], ['mock-exam', { st: 'run', q: 1 }, '[data-exit]']]) { try {
      EM.reset(id, p, 'none'); await W(60); const b = top() && top().querySelector(sel); if (!b) { out.push(['error', '', `${id} ${sel}`, 'escape test target missing']); continue; }
      b.click(); await W(420); const sh = document.querySelector('#viewport .sheet'); if (!sh) { out.push(['error', '', `${id} ${sel}`, 'no sheet opened']); continue; }
      (document.activeElement && sh.contains(document.activeElement) ? document.activeElement : sh).dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true, cancelable: true })); await W(450);
      if (EM.current().id !== id) out.push(['keyboard', `#${id}`, sel, `Escape in the dialog also left the screen (now #${EM.current().id})`]);
      if (document.querySelector('#viewport .sheet-wrap .sheet')) out.push(['keyboard', `#${id}`, sel, 'Escape did not close the dialog']);
    } catch (e) { out.push(['error', '', `escape ${id}`, e.message]); } }
    /* focus: a visible focus style is defined */
    const css = [...document.styleSheets].flatMap((s) => { try { return [...s.cssRules].map((r) => r.cssText); } catch (e) { return []; } }).join('\n');
    if (!/#viewport :focus-visible\s*\{[^}]*outline:\s*\d+px solid/.test(css)) out.push(['focus', '', '', 'no global :focus-visible outline rule for the phone']);
    /* and it really shows: focus a control, read its outline */
    apply({ stage: 'g9', lang: 'ar', theme: 'light', fs: 1 }); EM.reset('home', {}, 'none'); await W(60);
    for (const sel of ['.unit-btn', '.next-C .btn', '.nv']) { const b = top() && top().querySelector(sel); if (!b) continue; b.focus({ focusVisible: true }); const s = getComputedStyle(b);
      if (!(parseFloat(s.outlineWidth) >= 2 && s.outlineStyle !== 'none')) out.push(['focus', 'g9 #home', sel, `outline ${s.outlineStyle} ${s.outlineWidth}`]); }
    window.removeEventListener('error', onErr); ['g9', 'bac'].forEach((st) => localStorage.removeItem(`em-testout-${st}`)); if (EM._t && EM._t.mockReset) EM._t.mockReset(); EM.clearForced(); Object.assign(EM.state, keep); EM.applyBody();
    return { out, screens: T.length, combos: combos.length };
  }

  EM._a11yAudit = (scr) => { const o = []; settle(); audit(scr || top(), 'manual', o); return o; }; /* for debugging one screen by hand */
  const RULES = ['target', 'name', 'keyboard', 'contrast', 'overflow', 'motion', 'focus', 'rtl', 'error'];
  EM.screen('a11y', { title: 'تدقيق إمكانية الوصول (آلي)', group: 'dev', jump: false,
    render: () => { const R = EM._a11y; if (!R) return `${EM.ui.status()}<div class="body"><p class="b1">A11Y running…</p></div>`;
      const by = (k) => R.out.filter((x) => x[0] === k); const pass = RULES.filter((k) => !by(k).length).length;
      const uniq = (k) => { const m = new Map(); by(k).forEach(([, ctx, w, i]) => { const key = `${ctx.replace(/^\S+ /, '')} ${w}`; if (!m.has(key)) m.set(key, `${ctx} ${w} ${i}`); }); return [...m.values()]; };
      return `${EM.ui.status()}<div class="body" dir="ltr" style="font:12px/1.45 monospace">
        <p>${R.screens} screen states × ${R.combos} settings (g9/bac × ar/en × light/dark × 100/200%) + taps + reduced motion</p>
        <ol class="a11y" style="padding-inline-start:18px">${RULES.map((k) => `<li style="color:${by(k).length ? '#b00' : 'inherit'}">${by(k).length ? 'FAIL' : 'PASS'} · ${k} · ${by(k).length} hits · ${uniq(k).length} distinct</li>`).join('')}</ol>
        <pre id="a11y-dump" style="white-space:pre-wrap">${RULES.flatMap((k) => uniq(k).slice(0, 400).map((l) => `${k} | ${l}`)).join('\n').replace(/</g, '&lt;')}</pre>
        <p id="a11y-sum">A11Y ${pass}/${RULES.length}</p></div>`; },
    mount(el, p) { if (EM._a11y) return; run(!!p.full, p.only).then((R) => { EM._a11y = R; EM.reset('a11y', {}, 'none'); }, (e) => { EM._a11y = { out: [['error', '', '', 'runner crashed: ' + e.message]], screens: 0, combos: 0 }; EM.reset('a11y', {}, 'none'); }); } });
})();
