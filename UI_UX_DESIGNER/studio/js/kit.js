/* EN.MATH design studio kit: params, i18n, icons, math, components, registry. */
(function () {
  const q = new URLSearchParams(location.search);
  const P = {
    screen: q.get('s') || 'SCR-HOME-01', state: q.get('st') || 'default', lang: q.get('lang') || 'ar',
    theme: q.get('theme') || 'light', stage: q.get('stage') || '', fs: parseFloat(q.get('fs') || '1'),
    font: q.get('font') || 'readex', catalog: q.get('catalog') === '1',
  };
  const AR = P.lang === 'ar';
  const t = (ar, en) => (AR ? ar : en);
  const SCREENS = {};
  const register = (id, def) => { SCREENS[id] = def; };

  /* ---------- icons: original 24px stroke set ---------- */
  const IP = {
    home: 'M4 11.5 12 5l8 6.5V20a1 1 0 0 1-1 1h-4.5v-5.5h-5V21H5a1 1 0 0 1-1-1z',
    book: 'M5 4.5h5.5a2 2 0 0 1 1.5.7 2 2 0 0 1 1.5-.7H19v14h-5.5a1.5 1.5 0 0 0-1.5 1.5 1.5 1.5 0 0 0-1.5-1.5H5zM12 5.5V20',
    tools: 'M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM16.5 13v7M13 16.5h7',
    user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4.5 20.5c1.2-3.6 4-5.5 7.5-5.5s6.3 1.9 7.5 5.5',
    chart: 'M4 19.5h16M7 16v-5M12 16V7M17 16v-8',
    chevL: 'M14.5 6 8.5 12l6 6', chevR: 'M9.5 6l6 6-6 6', back: 'M9.5 6l6 6-6 6',
    lock: 'M7 10.5V8a5 5 0 0 1 10 0v2.5M5.5 10.5h13v10h-13zM12 14.5v2.5',
    backspace: 'M21 5H9l-6 7 6 7h12zM12 9.5l5 5M17 9.5l-5 5',
    check: 'M5 12.5l4.5 4.5L19 7.5', x: 'M6 6l12 12M18 6 6 18',
    star: 'M12 3.8l2.5 5.2 5.6.7-4.1 3.9 1 5.6L12 16.5l-5 2.7 1-5.6-4.1-3.9 5.6-.7z',
    gem: 'M7 4h10l4 5-9 11L3 9zM3 9h18M9.5 4 8 9l4 11 4-11-1.5-5',
    flame: 'M12 21c-4 0-6.5-2.6-6.5-6.2 0-3.4 2.4-5.2 3.6-8.3.5 1.8 1.6 2.8 2.6 3.2.2-2.6 1.4-4.7 3.4-6.2-.2 2.6 1.1 4.4 2.3 5.8 1.2 1.4 1.6 3 1.6 4.6C19 18.3 16.3 21 12 21z',
    play: 'M8 5.5v13l10.5-6.5z', clock: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7.5V12l3 2',
    search: 'M10.5 17.5a7 7 0 1 0 0-14 7 7 0 0 0 0 14zM15.5 15.5 20.5 20.5',
    bookmark: 'M6.5 4h11v16.5L12 16.5l-5.5 4z', file: 'M6 3.5h8l4.5 4.5v12.5H6zM14 3.5V8h4.5',
    bell: 'M6 16.5V11a6 6 0 0 1 12 0v5.5l1.5 1.5h-15zM10 20.5a2.2 2.2 0 0 0 4 0',
    gear: 'M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM19.4 13.5l1.6 1.2-1.8 3.1-1.9-.6a7.5 7.5 0 0 1-1.7 1l-.4 2H11l-.4-2a7.5 7.5 0 0 1-1.7-1l-1.9.6-1.8-3.1 1.6-1.2a7.6 7.6 0 0 1 0-2l-1.6-1.2 1.8-3.1 1.9.6a7.5 7.5 0 0 1 1.7-1l.4-2h3.6l.4 2a7.5 7.5 0 0 1 1.7 1l1.9-.6 1.8 3.1-1.6 1.2a7.6 7.6 0 0 1 0 2z',
    help: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM9.6 9.3a2.5 2.5 0 1 1 3.4 2.4c-.6.3-1 .8-1 1.5v.6M12 16.8v.2',
    shield: 'M12 3.5 19 6v5.5c0 4.3-2.9 7.7-7 9-4.1-1.3-7-4.7-7-9V6z',
    calc: 'M6 3.5h12v17H6zM8.5 6.5h7v3h-7zM9 13h.01M12 13h.01M15 13h.01M9 16.5h.01M12 16.5h.01M15 16.5h.01',
    graph: 'M3.5 20.5h17M3.5 20.5v-17M6 17c2.5-8 5-10 7-7s4.5 1 6-5',
    timer: 'M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16zM12 9v4.5M9.5 2.5h5',
    info: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v6M12 7.5v.2',
    bulb: 'M9 18h6M10 21h4M12 3a6 6 0 0 0-3.5 10.9c.6.5 1 1.2 1 2V16h5v-.1c0-.8.4-1.5 1-2A6 6 0 0 0 12 3z',
    refresh: 'M19.5 12a7.5 7.5 0 1 1-2.2-5.3M19.5 4.5v4h-4',
    trophy: 'M7.5 4h9v5a4.5 4.5 0 0 1-9 0zM7.5 6H4.5v1.5A3 3 0 0 0 7.6 10.5M16.5 6h3v1.5a3 3 0 0 1-3.1 3M12 13.5V17M8.5 20.5h7M9.5 17h5v3.5h-5z',
    sparkle: 'M12 3.5l1.8 5.2 5.2 1.8-5.2 1.8L12 17.5l-1.8-5.2L5 10.5l5.2-1.8z',
    pencil: 'M4.5 19.5l1-4.5L15.5 5a2.1 2.1 0 0 1 3 3l-10 10zM13.5 7l3 3',
    plus: 'M12 5v14M5 12h14', minus: 'M5 12h14', trash: 'M5 7h14M9.5 7V4.5h5V7M7 7l1 13h8l1-13',
    eye: 'M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12zM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z',
    flag: 'M5.5 21V4M5.5 4.5h11l-2 4 2 4h-11', target: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 16.5a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9zM12 12.5a.5.5 0 1 0 0-1 .5.5 0 0 0 0 1z',
    pause: 'M8 5v14M16 5v14', bolt: 'M13 2.5 5 13.5h6l-1 8 8-11h-6z', layers: 'M12 3.5 21 8.5l-9 5-9-5zM3 12.5l9 5 9-5M3 16.5l9 5 9-5',
    swap: 'M7 7.5h12l-3.5-3.5M17 16.5H5l3.5 3.5', more: 'M12 6h.01M12 12h.01M12 18h.01', globe: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM3.5 12h17M12 3c2.5 2.6 3.7 5.6 3.7 9s-1.2 6.4-3.7 9c-2.5-2.6-3.7-5.6-3.7-9S9.5 5.6 12 3z',
    moon: 'M19.5 14.5A8 8 0 0 1 9.5 4.5a8 8 0 1 0 10 10z', sound: 'M4.5 9.5h4l5-4v13l-5-4h-4zM17 9a4 4 0 0 1 0 6M19.5 6.5a7.5 7.5 0 0 1 0 11',
    logout: 'M14.5 4.5h4.5v15h-4.5M10.5 8 6.5 12l4 4M6.5 12h9', download: 'M12 4v11M7.5 10.5 12 15l4.5-4.5M5 19.5h14',
    folder: 'M3.5 6.5h6l2 2h9v11h-17z', link: 'M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1',
    puzzle: 'M5 8.5h3.5a2 2 0 1 1 4 0H16v3.5a2 2 0 1 1 0 4V19.5H5z', gamepad: 'M7.5 8h9a4 4 0 0 1 3.9 4.9l-.8 3.5a2.4 2.4 0 0 1-4.1 1.1L14 16h-4l-1.5 1.5a2.4 2.4 0 0 1-4.1-1.1l-.8-3.5A4 4 0 0 1 7.5 8zM8 11v3M6.5 12.5h3M15.5 11.5h.01M17.5 13.5h.01',
    exam: 'M6 3.5h12v17H6zM9 8h6M9 11.5h6M9 15h3.5', mic: 'M12 14.5a3 3 0 0 0 3-3v-5a3 3 0 0 0-6 0v5a3 3 0 0 0 3 3zM6.5 11.5a5.5 5.5 0 0 0 11 0M12 17v3.5',
  };
  const ico = (name, size = 24, extra = '') => `<svg class="ic" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" ${extra}><path d="${IP[name] || IP.info}"/></svg>`;
  const LINE = new Set(['check', 'x', 'chevL', 'chevR', 'plus', 'minus']);
  const icoFill = (name, size = 24) => LINE.has(name)
    ? `<svg class="ic" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="${IP[name]}"/></svg>`
    : `<svg class="ic" width="${size}" height="${size}" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="1.2" stroke-linejoin="round"><path d="${IP[name]}"/></svg>`;

  /* ---------- math ---------- */
  const v = (s) => s.replace(/\b([a-zA-Z])\b/g, '<i>$1</i>');
  const SIZES = [12.5, 13, 14, 14.5, 15, 16, 17, 18, 19, 20, 22, 26, 30, 34, 40, 11, 12, 24, 28, 32, 44];
  const M = {
    m: (html, cls = '') => `<span class="math ${cls}">${html}</span>`,
    frac: (a, b) => `<span class="frac"><span>${a}</span><span>${b}</span></span>`,
    sqrt: (a) => `<span class="sqrt"><span>${a}</span></span>`,
    op: (o) => `<span class="op">${o}</span>`,
    /* lim with the approach written beneath, as the Syrian textbook sets it (D-007) */
    lim: (under, fn = 'lim') => `<span class="lim"><span>${fn}</span><span class="under">${under}</span></span>`,
    v,
  };

  /* ---------- components ---------- */
  const statusbar = () => `<div class="statusbar"><span>9:41</span><span class="sb-icons"><i style="width:17px;height:11px;clip-path:polygon(0 100%,100% 0,100% 100%)"></i><i style="width:15px;height:11px;border-radius:50% 50% 0 0/100% 100% 0 0"></i><i style="width:24px;height:12px;border-radius:3px"></i></span></div>`;
  const NAV = [
    ['home', 'home', 'الرئيسية', 'Home'], ['curriculum', 'book', 'المنهج', 'Curriculum'],
    ['tools', 'calc', 'الأدوات', 'Tools'], ['me', 'user', 'أنا', 'Me'],
  ];
  const navbar = (active) => `<nav class="navbar">${NAV.map(([k, i, a, e]) => `<div class="nv ${k === active ? 'on' : ''}"><span class="ind">${ico(i)}</span><span class="lbl">${t(a, e)}</span></div>`).join('')}</nav>`;
  const frame = (body, o = {}) => `<div class="screen">${o.noStatus ? '' : statusbar()}${o.top || ''}<div class="content ${o.flush ? 'flush' : ''}" style="${o.contentStyle || ''}">${body}</div>${o.bottom || ''}${o.nav ? navbar(o.nav) : '<div class="gesture"></div>'}${o.overlay || ''}</div>`;
  const topbar = ({ title = '', back = true, actions = '', lead = '' } = {}) => `<div class="topbar">${back ? `<div class="iconbtn">${ico(AR ? 'chevR' : 'chevL')}</div>` : lead}<div class="tb-title">${title}</div>${actions}</div>`;
  const btn = (label, kind = 'primary', icon = '', extra = '') => `<span class="btn ${kind} ${extra}">${icon ? ico(icon) : ''}${label}</span>`;
  const pill = (icon, val, color) => `<span class="pill" style="color:${color || 'inherit'}">${icoFill(icon, 18)}<span class="num">${val}</span></span>`;
  const chip = (label, kind = '', icon = '') => `<span class="chip ${kind}">${icon ? ico(icon, 16) : ''}${label}</span>`;
  const progress = (pct, cls = '', color = '') => `<div class="progress ${cls}"><i style="width:${pct}%;${color ? 'background:' + color : ''}"></i></div>`;
  const listrow = ({ icon = 'info', title, sub = '', trail = '', iconStyle = '', chev = true }) => `<div class="listrow"><span class="lr-icon" style="${iconStyle}">${ico(icon)}</span><div class="grow"><div class="t-label-l">${title}</div>${sub ? `<div class="t-label muted" style="margin-top:3px">${sub}</div>` : ''}</div>${trail}${chev ? `<span class="chev">${ico(AR ? 'chevL' : 'chevR', 20)}</span>` : ''}</div>`;
  const ring = (pct, size = 56, stroke = 6, color = 'var(--primary)', inner = '') => {
    const r = (size - stroke) / 2, c = 2 * Math.PI * r, off = c * (1 - pct / 100);
    return `<span style="position:relative;width:${size}px;height:${size}px;display:inline-grid;place-items:center;flex:none"><svg width="${size}" height="${size}" style="position:absolute;inset:0;transform:rotate(-90deg)"><circle cx="${size / 2}" cy="${size / 2}" r="${r}" fill="none" stroke="var(--surfaceContainerHigh)" stroke-width="${stroke}"/><circle cx="${size / 2}" cy="${size / 2}" r="${r}" fill="none" stroke="${color}" stroke-width="${stroke}" stroke-linecap="round" stroke-dasharray="${c}" stroke-dashoffset="${off}"/></svg><span style="position:relative">${inner}</span></span>`;
  };
  const COMP = { lama: ['لمى', 'Lama'], waseem: ['وسيم', 'Waseem'], muadh: ['معاذ', 'Muadh'], omar: ['عمر', 'Omar'], sara: ['سارة', 'Sara'] };
  const companion = (name = 'lama', pose = '', h = 140, style = '') => `<img class="comp" src="assets/companions/companion_${name}${pose ? '_' + pose : ''}.png" style="height:${h}px;${style}" alt="">`;
  const compName = (n) => t(COMP[n][0], COMP[n][1]);

  /* L1-29: the Me tab has ONE root: this header and its three tabs (Progress · Plan · Badges).
     The name opens the profile (SCR-PRF-01, a pushed screen with Back); the gear opens settings. */
  const meTop = (tab, { stageLabel = t('الصف التاسع', 'Grade 9'), who = 'lama', name = t('نور', 'Nour') } = {}) => `
    <div class="row" style="gap:12px;padding:6px 16px 6px">
      <span class="row grow" style="gap:12px;min-height:48px" role="button" aria-label="${t('افتح ملفي', 'Open my profile')}">
        <span style="width:44px;height:44px;border-radius:22px;background:var(--primaryContainer);overflow:hidden;display:block;flex:none">${companion(who, '', 88, 'margin:-4px auto 0;width:66px;object-fit:cover;object-position:top')}</span>
        <span class="grow"><span class="t-label muted" style="display:block">${stageLabel}</span><span class="row t-title" style="gap:4px;font-family:var(--font-display)">${name}<span style="color:var(--onSurfaceVariant);display:flex">${ico(AR ? 'chevL' : 'chevR', 18)}</span></span></span></span>
      <span class="iconbtn tonal" aria-label="${t('الإعدادات', 'Settings')}">${ico('gear', 22)}</span>
    </div>
    <div class="segmented me-seg" role="tablist">${[['prog', 'chart', t('التقدّم', 'Progress')], ['plan', 'flag', t('الخطة', 'Plan')], ['ach', 'trophy', t('الإنجازات', 'Badges')]].map(([kk, i, l]) => `<span class="${kk === tab ? 'on' : ''}" role="tab">${kk === tab ? `<span class="fs-hide" style="display:flex">${ico(i, 18)}</span>` : ''}${l}</span>`).join('')}</div>`;
  window.K = { P, AR, t, register, meTop, SCREENS, ico, icoFill, M, frame, topbar, btn, pill, chip, progress, listrow, ring, navbar, companion, compName, statusbar };

  /* ---------- boot ---------- */
  window.addEventListener('DOMContentLoaded', () => {
    const b = document.body;
    if (P.catalog) {
      const out = [];
      Object.entries(SCREENS).forEach(([id, d]) => Object.keys(d.states).forEach((st) => out.push({ id, state: st, stage: d.stage || 'g9', title: d.title || '', group: d.group || '', variants: d.variants || null })));
      b.innerHTML = `<pre id="catalog">${JSON.stringify(out)}</pre>`;
      return;
    }
    const def = SCREENS[P.screen];
    const stage = P.stage || (def && def.stage) || 'g9';
    document.documentElement.lang = P.lang; document.documentElement.dir = 'ltr'; b.dir = AR ? 'rtl' : 'ltr'; // html stays ltr so the 393px body pins to x=0 even when headless Chrome's window is wider
    b.className = `stage-${stage} theme-${P.theme} lang-${P.lang} font-${P.font} ${P.fs > 1.3 ? 'fs-large' : ''}`;
    b.style.setProperty('--fs', P.fs);
    /* Android 14+ scales text non-linearly: big type grows less. At 200% this follows the AOSP
       FontScaleConverter table (fromSp -> toDp); other scales are linear. Every type size in the CSS is var(--sN). */
    const T2 = [[8, 16], [10, 20], [12, 24], [14, 26], [18, 30], [20, 34], [24, 36], [30, 38], [100, 100]];
    const scaled = (sp) => {
      if (Math.abs(P.fs - 2) > 0.01) return sp * P.fs;
      for (let i = 1; i < T2.length; i++) if (sp <= T2[i][0]) { const [a, x] = T2[i - 1], [b, y] = T2[i]; return x + (y - x) * (sp - a) / (b - a); }
      return sp;
    };
    SIZES.forEach((sp) => b.style.setProperty('--s' + String(sp).replace('.', '_'), scaled(sp) + 'px'));
    if (!def || !def.states[P.state]) { b.innerHTML = `<div style="padding:40px;color:red">Missing ${P.screen}/${P.state}</div>`; return; }
    b.innerHTML = def.states[P.state]({ stage, ...P });
    if (new URLSearchParams(location.search).get('audit')) document.fonts.ready.then(() => {
      /* design QA: measured on the rendered DOM, read back by qa.py through --dump-dom */
      const out = { minFont: 99, smallText: [], smallTargets: [], rtlMath: 0, overflowX: [], clipped: [] };
      const vis = (e) => { const r = e.getBoundingClientRect(); return r.width > 0 && r.height > 0 && getComputedStyle(e).visibility !== 'hidden'; };
      b.querySelectorAll('.screen *').forEach((e) => {
        if (!vis(e)) return;
        const own = [...e.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim());
        if (own) {
          const fs = parseFloat(getComputedStyle(e).fontSize);
          if (fs < out.minFont) out.minFont = fs;
          if (fs < 12 - 0.01) out.smallText.push(`${e.textContent.trim().slice(0, 24)} (${fs}px)`);
          const r = e.getBoundingClientRect();
          if (r.right > 394 || r.left < -1) out.overflowX.push(`${e.textContent.trim().slice(0, 24)} [${Math.round(r.left)}..${Math.round(r.right)}]`);
        }
      });
      b.querySelectorAll('.btn, .iconbtn, .keypad .k, .opt, .listrow, .navbar .nv').forEach((e) => {
        if (!vis(e)) return; const r = e.getBoundingClientRect();
        if (r.height < 47.5 || r.width < 47.5) out.smallTargets.push(`${(e.className || '').toString().split(' ')[0]}:${(e.textContent || '').trim().slice(0, 16)} ${Math.round(r.width)}x${Math.round(r.height)}`);
      });
      /* a button or chip wider than its row, or whose label runs past its own edge, reads as clipped */
      b.querySelectorAll('.btn, .chip').forEach((e) => {
        if (!vis(e) || !e.parentElement) return; const r = e.getBoundingClientRect(), p = e.parentElement.getBoundingClientRect();
        if (r.left < p.left - 1 || r.right > p.right + 1 || e.scrollWidth > e.clientWidth + 1) out.clipped.push(`${(e.textContent || '').trim().slice(0, 24)} [${Math.round(r.width)}/${Math.round(p.width)}]`);
      });
      b.querySelectorAll('.math').forEach((e) => { if (getComputedStyle(e).direction !== 'ltr') out.rtlMath++; });
      const pre = document.createElement('pre'); pre.id = 'audit'; pre.textContent = JSON.stringify(out); b.appendChild(pre);
    });
  });
})();
