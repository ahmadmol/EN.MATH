/* Shared building blocks. Each direction restyles them in css/dir-*.css; screens never hard-code a direction's look.
   EM.ui.icon(name, size)            line icons (24 grid, 2px, round caps), currentColor
   EM.ui.btn(label, {kind:'primary'|'quiet'|'ghost'|'danger', icon, attrs, block})
   EM.ui.top({title, back:true, actions, sub})
   EM.ui.nav(active)                 'home' | 'learn' | 'tools' | 'me'
   EM.ui.chip(label, {on, icon})
   EM.ui.ring(pct, size, inner)      progress ring
   EM.ui.sheet(html, {onClose}) -> close()   modal bottom sheet over the current screen
   EM.ui.toast(text)
   EM.ui.bind(root)                  wires [data-go], [data-back], [data-set="key:value"] inside root */
(function () {
  const P = {
    access: 'M12 4.5a1.5 1.5 0 1 0 0-.01M5 8.5l7 1.5 7-1.5M12 10v4.5M12 14.5l-3 6M12 14.5l3 6',
    trophy: 'M8 4h8v5a4 4 0 0 1-8 0zM8 6H5a3 3 0 0 0 3 4M16 6h3a3 3 0 0 1-3 4M12 13v4M8.5 20h7M10 17h4',
    quiz: 'M8 4h8v3H8zM6 5H5v16h14V5h-1M10 12a2 2 0 1 1 2.6 1.9c-.4.1-.6.5-.6.9V15M12 18h.01',
    timer: 'M12 8v5l3 2M9 2h6M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16z',
    shop: 'M4 9h16l-1.5 11h-13zM8 9V7a4 4 0 0 1 8 0v2',
    eye: 'M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12zM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z',
    back: 'M15 5l-7 7 7 7', fwd: 'M9 5l7 7-7 7', x: 'M6 6l12 12M18 6L6 18', check: 'M5 12.5l4.5 4.5L19 7.5',
    home: 'M4 11l8-6.5 8 6.5V20h-5.5v-5h-5v5H4z', book: 'M5 5.5c2.5-1 5-1 7 .5 2-1.5 4.5-1.5 7-.5V19c-2.5-1-5-1-7 .5-2-1.5-4.5-1.5-7-.5zM12 6v13.5',
    pencil: 'M15.5 4.5l4 4L9 19H5v-4zM13.5 6.5l4 4', bolt: 'M13 3L5 13.5h6L10 21l8-10.5h-6z', wrench: 'M14.5 4.5a4 4 0 0 0 4.9 4.9l-9.9 9.9a2.1 2.1 0 0 1-3-3l9.9-9.9a4 4 0 0 0-1.9-1.9z',
    refresh: 'M19 8a7.5 7.5 0 1 0 .5 6M19 3.5V8h-4.5', flag: 'M6 21V4m0 1h11l-2 4 2 4H6', game: 'M7 9h10a4 4 0 0 1 4 4v1.5a2.5 2.5 0 0 1-4.6 1.4L15 14H9l-1.4 1.9A2.5 2.5 0 0 1 3 14.5V13a4 4 0 0 1 4-4zM8 11.5v2.5M6.75 12.75h2.5M16 12h.01M17.5 13.5h.01',
    star: 'M12 3.5l2.6 5.4 5.9.8-4.3 4.1 1 5.8L12 16.9l-5.2 2.7 1-5.8L3.5 9.7l5.9-.8z', lock: 'M7 11V8a5 5 0 0 1 10 0v3M5.5 11h13v9.5h-13z',
    tools: 'M4 5h7v7H4zM13 5h7v7h-7zM4 14h7v6H4zM16.5 14v6M13.5 17h6', me: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4.5 20.5c1.5-4 4.3-5.5 7.5-5.5s6 1.5 7.5 5.5',
    learn: 'M3 9l9-4.5L21 9l-9 4.5zM7 11v4.5c3 2 7 2 10 0V11', gem: 'M7 4h10l4 5-9 11L3 9zM3 9h18M9.5 4L8 9l4 11 4-11-1.5-5',
    flame: 'M12 21c-4 0-6.5-2.8-6.5-6.3 0-3.7 3-5.4 3.7-9.2 2.6 1.6 4 3.9 4 6 1-.6 1.6-1.8 1.8-3 2.3 1.8 3.5 4 3.5 6.3C18.5 18.2 16 21 12 21z',
    play: 'M8 5.5v13l10-6.5z', bulb: 'M9 17.5h6M10 20.5h4M12 3.5a6 6 0 0 0-3.6 10.8c.6.5 1 1.3 1 2.2h5.2c0-.9.4-1.7 1-2.2A6 6 0 0 0 12 3.5z',
    sound: 'M4 9.5h3.5L12 5.5v13l-4.5-4H4zM16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11', clock: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7.5V12l3 2',
    target: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 16.5a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9zM12 12h.01', chart: 'M4 20h16M7 16.5v-5M12 16.5V7M17 16.5v-8',
    map: 'M9 4.5l6 2.5 5.5-2.5v15L15 22l-6-2.5L3.5 22V7zM9 4.5v15M15 7v15', plus: 'M12 5v14M5 12h14', minus: 'M5 12h14', gear: 'M12 15.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM19.4 13.5l1.6 1.2-1.8 3.1-1.9-.6a7.6 7.6 0 0 1-1.7 1l-.4 2H11l-.4-2a7.6 7.6 0 0 1-1.7-1l-1.9.6-1.8-3.1 1.6-1.2a7.7 7.7 0 0 1 0-2L5.2 10.3 7 7.2l1.9.6a7.6 7.6 0 0 1 1.7-1l.4-2h3.6l.4 2a7.6 7.6 0 0 1 1.7 1l1.9-.6 1.8 3.1-1.6 1.2a7.7 7.7 0 0 1 0 2z',
    sparkle: 'M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8zM18.5 16l.8 2.2 2.2.8-2.2.8-.8 2.2-.8-2.2-2.2-.8 2.2-.8z', calendar: 'M4.5 6.5h15v14h-15zM4.5 10.5h15M8.5 4v4M15.5 4v4',
    graph: 'M4 4v16h16M7 16c2.5-7 5-9 7-5s3.5 1 5-4', calc: 'M6 3.5h12v17H6zM8.5 6.5h7v3h-7zM9 13h.01M12 13h.01M15 13h.01M9 16.5h.01M12 16.5h.01M15 16.5h.01',
    search: 'M10.5 17.5a7 7 0 1 0 0-14 7 7 0 0 0 0 14zM20.5 20.5l-5-5', user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4.5 20.5c1.5-4 4.3-5.5 7.5-5.5s6 1.5 7.5 5.5',
    cloud: 'M7 18.5h10.5a4 4 0 0 0 .5-8 6 6 0 0 0-11.6 1.5A3.3 3.3 0 0 0 7 18.5z', shield: 'M12 3.5l7.5 3v5.5c0 4.5-3.2 7.8-7.5 9-4.3-1.2-7.5-4.5-7.5-9V6.5z',
    swap: 'M7 7.5h12l-3-3M17 16.5H5l3 3', info: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v5.5M12 7.5h.01', hint: 'M9 17.5h6M10 20.5h4M12 3.5a6 6 0 0 0-3.6 10.8c.6.5 1 1.3 1 2.2h5.2c0-.9.4-1.7 1-2.2A6 6 0 0 0 12 3.5z',
  };
  const icon = (n, s = 24) => `<svg class="ic" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="${P[n] || P.info}"/></svg>`;
  const { t } = EM;
  const btn = (label, o = {}) => `<button class="btn ${o.kind || 'primary'} ${o.block ? 'block' : ''}" ${o.attrs || ''}>${o.icon ? icon(o.icon, 20) : ''}<span>${label}</span></button>`;
  const backIcon = () => icon(EM.state.lang === 'en' ? 'back' : 'fwd', 24);
  const top = (o = {}) => `<header class="top">${o.back !== false ? `<button class="iconbtn" data-back aria-label="${t('رجوع', 'Back')}">${backIcon()}</button>` : ''}
    <div class="top-t">${o.sub ? `<small>${o.sub}</small>` : ''}<b>${o.title || ''}</b></div>${o.actions || ''}</header>`;
  const NAV = [['home', 'home', 'المسار', 'Path'], ['learn', 'learn', 'المنهج', 'Learn'], ['tools', 'tools', 'الأدوات', 'Tools'], ['me', 'me', 'أنا', 'Me']];
  const nav = (active) => `<nav class="nav">${NAV.map(([k, i, a, e]) => `<button class="nv ${k === active ? 'on' : ''}" data-go="${{ home: 'home', learn: 'curriculum', tools: 'tools', me: 'me' }[k]}" data-how="none"><span class="nv-i">${icon(i, 22)}</span><span class="nv-l">${t(a, e)}</span></button>`).join('')}</nav>`;
  const chip = (label, o = {}) => `<span class="chip ${o.on ? 'on' : ''}">${o.icon ? icon(o.icon, 16) : ''}${label}</span>`;
  const ring = (pct, s = 56, inner = '', w = 6) => { const r = (s - w) / 2, c = 2 * Math.PI * r;
    return `<span class="ring" style="width:${s}px;height:${s}px"><svg width="${s}" height="${s}"><circle cx="${s / 2}" cy="${s / 2}" r="${r}" stroke-width="${w}" class="ring-bg"/><circle cx="${s / 2}" cy="${s / 2}" r="${r}" stroke-width="${w}" class="ring-fg" stroke-dasharray="${c}" stroke-dashoffset="${c * (1 - pct / 100)}" transform="rotate(-90 ${s / 2} ${s / 2})"/></svg><span class="ring-in">${inner}</span></span>`; };

  function sheet(html, o = {}) {
    const vp = document.getElementById('viewport');
    const wrap = document.createElement('div'); wrap.className = 'sheet-wrap';
    const sid = `sh${Date.now() % 1e6}`;
    wrap.innerHTML = `<div class="scrim" aria-hidden="true"></div><div class="sheet" role="dialog" aria-modal="true" tabindex="-1"><div class="grab"></div>${html}</div>`;
    vp.appendChild(wrap); bind(wrap);
    const sh = wrap.querySelector('.sheet'), sc = wrap.querySelector('.scrim');
    /* a real modal: named by its heading, the rest of the screen inert, focus kept inside, Esc closes, focus returns (WCAG 2.4.3, 4.1.2) */
    const hd = sh.querySelector('.h1, .h2, h1, h2, h3'); if (hd) { hd.id = hd.id || sid; sh.setAttribute('aria-labelledby', hd.id); }
    const back = document.activeElement; const others = [...vp.children].filter((c) => c !== wrap && !c.inert); others.forEach((c) => { c.inert = true; });
    const focusables = () => [...sh.querySelectorAll('button:not([disabled]), [href], input, select, textarea, [tabindex]:not([tabindex="-1"])')];
    setTimeout(() => { (focusables()[0] || sh).focus({ preventScroll: true }); }, 0);
    wrap.addEventListener('keydown', (e) => { if (e.key === 'Escape') { e.preventDefault(); e.stopPropagation(); close(); return; } if (e.key !== 'Tab') return; const f = focusables(); if (!f.length) return; const a = f[0], z = f[f.length - 1];
      if (e.shiftKey && document.activeElement === a) { e.preventDefault(); z.focus(); } else if (!e.shiftKey && document.activeElement === z) { e.preventDefault(); a.focus(); } });
    EM.anim(sh, [{ transform: 'translateY(100%)' }, { transform: 'translateY(0)' }], { duration: 380 });
    EM.anim(sc, [{ opacity: 0 }, { opacity: 1 }], { duration: 240 });
    let shut = false; const close = () => { if (shut) return; shut = true; others.forEach((c) => { c.inert = false; }); if (back && back.isConnected) back.focus({ preventScroll: true }); const gone = () => wrap.isConnected && wrap.remove(); EM.anim(sh, [{ transform: 'translateY(0)' }, { transform: 'translateY(100%)' }], { duration: 260 }).finished.then(gone, gone); setTimeout(gone, 450); /* removed even if the animation is cancelled */
      EM.anim(sc, [{ opacity: 1 }, { opacity: 0 }], { duration: 260 }); o.onClose && o.onClose(); };
    sc.addEventListener('click', close); wrap.querySelectorAll('[data-close]').forEach((b) => b.addEventListener('click', close));
    return close;
  }
  function toast(text) {
    const vp = document.getElementById('viewport'); const d = document.createElement('div'); d.className = 'toast'; d.innerHTML = text; vp.appendChild(d);
    EM.anim(d, [{ transform: 'translateY(20px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 260 });
    setTimeout(() => EM.anim(d, [{ opacity: 1 }, { opacity: 0 }], { duration: 300 }).finished.then(() => d.remove()), 2200);
  }
  function bind(root) {
    root.querySelectorAll('[data-go]').forEach((b) => b.addEventListener('click', (e) => { e.stopPropagation(); EM.feedback('tap');
      let p = {}; try { p = b.dataset.params ? JSON.parse(b.dataset.params) : {}; } catch (_) {} EM.go(b.dataset.go, p, b.dataset.how || 'push'); }));
    root.querySelectorAll('[data-back]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); EM.back(); }));
    /* screens designed for the next round answer honestly instead of doing nothing */
    root.querySelectorAll('[data-soon]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); toast(EM.t('ليست في هذا النموذج: تُصمَّم في D03.', 'Not in this prototype: designed in D03.')); }));
    root.querySelectorAll('[data-set]').forEach((b) => b.addEventListener('click', () => { const [k, v] = b.dataset.set.split(':'); EM.set(k, v); }));
  }
  EM.ui = { icon, btn, top, nav, chip, ring, sheet, toast, bind };
  /* Round 3 · keyboard and screen-reader floor for anything clickable that is not a native control:
     it gets role=button and tabindex=0, and Enter or Space activates it. Applied to every node that enters the phone. */
  const CLICKY = '[data-go]:not(button):not(a):not(svg *), [role="button"]:not(button):not(a):not(svg *), [data-st]:not(button):not(svg *), .sec[data-si]';
  const kb = (root) => { if (!root.querySelectorAll) return; const all = root.matches && root.matches(CLICKY) ? [root, ...root.querySelectorAll(CLICKY)] : [...root.querySelectorAll(CLICKY)];
    all.forEach((e) => { if (!e.hasAttribute('role')) e.setAttribute('role', 'button'); if (!e.hasAttribute('tabindex')) e.tabIndex = 0; }); };
  const vpo = document.getElementById('viewport');
  if (vpo) { new MutationObserver((ms) => ms.forEach((m) => m.addedNodes.forEach((n) => n.nodeType === 1 && kb(n)))).observe(vpo, { childList: true, subtree: true });
    vpo.addEventListener('keydown', (e) => { const el = e.target; if ((e.key === 'Enter' || e.key === ' ') && el.getAttribute && el.getAttribute('role') === 'button' && !/^(BUTTON|A|INPUT|TEXTAREA|SELECT|SUMMARY)$/.test(el.tagName)) { e.preventDefault(); if (typeof el.click === 'function') el.click(); else el.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true })); /* SVG nodes have no click() */ } }); }
  /* every screen gets its links wired after mount */
  EM.on('screen', () => { const s = document.querySelector('#viewport .scr:not(.leaving)'); if (s) bind(s); });
})();
