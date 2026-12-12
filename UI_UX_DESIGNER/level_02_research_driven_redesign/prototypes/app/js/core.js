/* EN.MATH D02 prototype core.
   Every screen file registers screens with EM.screen(id, def) and draws with plain HTML strings.

   API (stable; other files depend on it):
     EM.state                 { dir:'A'|'B'|'C', stage:'g9'|'bac', theme, lang, fs, compStyle:'2d'|'3d'|'live', motion:'full'|'reduced', comp:{...} }
     EM.set(key, value)       change a setting; re-renders the current screen
     EM.t(ar, en)             pick the string for the current language
     EM.screen(id, def)       def = { title:'…', group:'entry'|'home'|'player'|'exercises'|'games'|'tools', jump:true,
                                      render(params) -> html, mount?(rootEl, params) -> cleanup?, chrome?:{ nav:'home'|'path'|… } }
     EM.go(id, params?, how?) how = 'push' (default) | 'pop' | 'up' (sheet-like) | 'fade' | 'none'
     EM.back()                pop the history
     EM.on(evt, fn) / EM.emit(evt, data)   events: 'answer' {correct}, 'reward', 'settings', 'screen'
     EM.feedback(kind)        'tap' | 'correct' | 'wrong' | 'reward' → haptic + event (companions listen)
     EM.M                     math helpers returning LTR-isolated HTML: M.m(html), M.frac(a,b), M.sup(b,e), M.sqrt(x), M.v(name)
     EM.anim(el, keyframes, opts) Web Animations wrapper that respects reduced motion
     EM.wait(ms)              promise
   Screens must not touch the panel; they only draw inside the viewport they are given. */
(function () {
  const saved = /[?&]shot/.test(location.search) ? {} : JSON.parse(localStorage.getItem('em-d02') || '{}');
  const state = Object.assign({ dir: 'B', /* D-023 (2026-12-10): B is the approved direction; A and C stay for comparison only */ stage: 'g9', theme: 'light', lang: 'ar', fs: 1, compStyle: '2d', motion: (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches) ? 'reduced' : 'full',
    compMode: 'full', comp: { kind: 'zain', hue: null, skin: 1, outfit: 'hoodie', accessory: 'none', name: '' } }, saved);
  const screens = {}; const stack = []; const handlers = {};
  let cleanup = null;

  const t = (ar, en) => (state.lang === 'en' && en !== undefined ? en : ar);
  const on = (e, f) => { (handlers[e] = handlers[e] || []).push(f); return () => { handlers[e] = handlers[e].filter((x) => x !== f); }; };
  const emit = (e, d) => (handlers[e] || []).slice().forEach((f) => { try { f(d); } catch (err) { console.error(err); } });
  const wait = (ms) => new Promise((r) => setTimeout(r, state.motion === 'reduced' ? Math.min(ms, 60) : ms));
  const anim = (el, kf, opts = {}) => {
    if (!el || !el.animate) return { finished: Promise.resolve() };
    if (state.motion === 'reduced') { const last = Array.isArray(kf) ? kf[kf.length - 1] : kf; return el.animate([last, last], { duration: 1, fill: opts.fill || 'none' }); }
    const o = Object.assign({ duration: 320, easing: 'cubic-bezier(.2,.8,.2,1)' }, opts); const a = el.animate(kf, o);
    /* safety: if the page's animation clock stalls (hidden tab, headless), still land on the end state */
    if (!o.iterations || o.iterations === 1) setTimeout(() => { try { if (a.playState === 'running' || a.playState === 'pending') a.finish(); } catch (e) { /* ignore */ } }, o.duration + (o.delay || 0) + 150);
    return a;
  };

  /* math: always an LTR island inside Arabic text */
  const M = {
    m: (h) => `<span class="math" dir="ltr">${h}</span>`,
    v: (s) => `<i>${s}</i>`,
    frac: (a, b) => `<span class="frac"><span>${a}</span><span>${b}</span></span>`,
    sup: (b, e) => `${b}<sup>${e}</sup>`,
    sub: (b, e) => `${b}<sub>${e}</sub>`,
    sqrt: (x) => `<span class="sqrt">√<span>${x}</span></span>`,
    op: (s) => `<span class="op">${s}</span>`,
    pct: (n, plus) => `<bdi dir="ltr" class="num">${plus && n > 0 ? '+' : ''}${n}%</bdi>`, /* percentages stay LTR inside Arabic */
  };

  function applyBody() {
    const b = document.body;
    b.dataset.dir = state.dir; b.dataset.stage = state.stage; b.dataset.theme = state.theme;
    b.dataset.motion = state.motion; b.dataset.comp = state.compStyle; b.classList.toggle('fs-large', state.fs > 1.3);
    document.documentElement.lang = state.lang;
    const vp = document.getElementById('viewport');
    if (vp) { vp.dir = state.lang === 'en' ? 'ltr' : 'rtl'; vp.style.setProperty('--fs', state.fs); }
  }
  function save() { localStorage.setItem('em-d02', JSON.stringify(state)); }

  /* a screen that belongs to one stage (mock exam, Bac plan, a type preview) borrows the stage while it is shown;
     the next screen gets the student's own stage back, so nothing leaks (review r3 M4) */
  let forced = null;
  function forceStage(st) { if (state.stage === st) return; if (!forced) forced = { from: state.stage, to: st }; else forced.to = st; state.stage = st; applyBody(); }
  /* focus on navigation (WCAG 2.4.3): a new screen focuses its title; going back returns focus to the control that opened
     the screen; an in-place redraw ("none") keeps focus on the same control. The leaving screen is inert at once. */
  const FOC = 'button:not([disabled]), a[href], input:not([disabled]), select, textarea, summary, [tabindex]:not([tabindex="-1"])';
  const focIndex = (scr) => { const a = document.activeElement; if (!scr || !a || !scr.contains(a)) return -1; return [...scr.querySelectorAll(FOC)].indexOf(a); };
  function draw(id, params, how, restore) {
    const def = screens[id]; if (!def) { console.warn('no screen', id); return; }
    const vp0 = document.getElementById('viewport'), old0 = vp0 && vp0.querySelector('.scr:not(.leaving)');
    const act = document.activeElement, managed = !act || act === document.body || (vp0 && vp0.contains(act));
    const keepIdx = how === 'none' && old0 && old0.dataset.screen === id ? focIndex(old0) : -1;
    if (forced) { if (state.stage === forced.to) { state.stage = forced.from; applyBody(); } forced = null; }
    const vp = document.getElementById('viewport');
    const old = vp.querySelector('.scr:not(.leaving)');
    const el = document.createElement('section');
    el.className = 'scr'; el.dataset.screen = id;
    el.innerHTML = def.render(params || {});
    vp.appendChild(el);
    if (cleanup) { try { cleanup(); } catch (e) { console.error(e); } cleanup = null; }
    if (def.mount) { const c = def.mount(el, params || {}); if (typeof c === 'function') cleanup = c; }
    if (old) old.inert = true;
    document.title = `${def.title || id} · EN.MATH D02`;
    if (managed && !el.querySelector('.sheet-wrap')) { const f = [...el.querySelectorAll(FOC)];
      const target = keepIdx >= 0 && f[keepIdx] ? f[keepIdx] : restore >= 0 && f[restore] ? f[restore] : null;
      if (target) target.focus({ preventScroll: true });
      else { const h = el.querySelector('.top h1, .top b, header b, h1, .h1, .d2, .d1'); const ft = h || el; /* no visible heading (the lesson player): the screen itself, named by its title */ if (!h) { el.setAttribute('role', 'region'); el.setAttribute('aria-label', def.title || id); } ft.setAttribute('tabindex', '-1'); ft.classList.add('scr-title'); ft.focus({ preventScroll: true }); } }
    const rtl = vp.dir === 'rtl', dx = rtl ? -1 : 1; // pushing moves toward the reading direction
    const run = (n, kf, o) => anim(n, kf, o);
    if (old) {
      old.classList.add('leaving');
      const kfOld = { push: [{ transform: 'translateX(0)', opacity: 1 }, { transform: `translateX(${-dx * 22}%)`, opacity: 0.4 }],
        pop: [{ transform: 'translateX(0)' }, { transform: `translateX(${dx * 100}%)` }],
        up: [{ opacity: 1 }, { opacity: 0.6 }], fade: [{ opacity: 1 }, { opacity: 0 }], none: [{ opacity: 1 }, { opacity: 0 }] }[how] || [{ opacity: 1 }, { opacity: 0 }];
      const kfNew = { push: [{ transform: `translateX(${dx * 100}%)` }, { transform: 'translateX(0)' }],
        pop: [{ transform: `translateX(${-dx * 22}%)`, opacity: 0.4 }, { transform: 'translateX(0)', opacity: 1 }],
        up: [{ transform: 'translateY(100%)' }, { transform: 'translateY(0)' }], fade: [{ opacity: 0 }, { opacity: 1 }], none: [{ opacity: 1 }, { opacity: 1 }] }[how] || [{ opacity: 0 }, { opacity: 1 }];
      const dur = how === 'none' ? 1 : how === 'fade' ? 260 : 380;
      if (how === 'pop') { el.style.zIndex = 1; old.style.zIndex = 2; }
      run(el, kfNew, { duration: dur });
      run(old, kfOld, { duration: dur }).finished.then(() => old.remove());
    }
    emit('screen', { id, params });
    const j = document.getElementById('jump'); if (j) j.querySelectorAll('button').forEach((b) => b.classList.toggle('on', b.dataset.id === id));
  }

  const EM = {
    state, t, on, emit, wait, anim, M, screens,
    screen(id, def) { screens[id] = def; },
    screenIds() { return Object.keys(screens); },
    set(k, v) { state[k] = v; save(); applyBody(); emit('settings', { k, v }); const cur = stack[stack.length - 1]; if (cur) draw(cur.id, cur.params, 'none'); },
    go(id, params, how = 'push') { const cur = stack[stack.length - 1]; if (cur) cur.foc = focIndex(document.querySelector('#viewport .scr:not(.leaving)')); stack.push({ id, params }); if (stack.length > 40) stack.shift(); draw(id, params, how); },
    replace(id, params, how = 'fade') { stack.pop(); stack.push({ id, params }); draw(id, params, how); },
    back() { if (stack.length < 2) return; stack.pop(); const p = stack[stack.length - 1]; draw(p.id, p.params, 'pop', p.foc === undefined ? -1 : p.foc); },
    reset(id, params, how = 'fade') { stack.length = 0; EM.go(id, params, how); },
    current() { return stack[stack.length - 1]; },
    feedback(kind) {
      if (navigator.vibrate && state.motion !== 'reduced') navigator.vibrate({ tap: 8, correct: [12, 40, 18], wrong: [30, 50, 30], reward: [10, 30, 10, 30, 40] }[kind] || 0);
      emit('feedback', { kind });
    },
    applyBody, save, forceStage, clearForced: () => { forced = null; },
  };
  window.EM = EM;
})();
