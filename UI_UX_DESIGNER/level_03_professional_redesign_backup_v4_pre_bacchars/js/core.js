/* EN.MATH L3 · app runtime: state, i18n, registry, router (per-tab stacks, direction-aware transitions),
   overlays (sheet, dialog, toast), the shared UI kit and the one math keypad.
   Screens register with EM.reg({...}) and return HTML strings; behaviour hangs on data-* attributes. */
(function () {
  const q = new URLSearchParams(location.search);
  const ic = (...a) => window.EMI(...a);

  const EM = (window.EM = {
    st: {
      stage: q.get('stage') === 'bac' ? 'bac' : 'g9',
      theme: q.get('theme') === 'dark' ? 'dark' : 'light',
      lang: q.get('lang') === 'en' ? 'en' : 'ar',
      fs: +(q.get('fs') || 1),
      motion: q.get('motion') === 'reduced' ? 'reduced' : 'full',
      state: q.get('state') || 'default',
      embed: q.has('embed'), static: q.has('static'),
      presence: { g9: 'full', bac: 'quiet' },
      companion: { g9: { kind: 'nuqta', color: 'mint', acc: [] }, bac: { kind: 'najma', color: 'indigo', acc: ['glasses'] } },
      avatar: { g9: ['g9f', 'g9m'].includes(q.get('avatar')) ? q.get('avatar') : 'g9f', bac: ['bacm', 'bacf'].includes(q.get('avatar')) ? q.get('avatar') : 'bacm' },
      gems: { g9: 120, bac: 85 },
      owned: { g9: ['nuqta', 'zawiya', 'najma', 'mint', 'indigo', 'pin'], bac: ['nuqta', 'zawiya', 'najma', 'mint', 'indigo', 'glasses'] },
      sound: true, haptics: true, reminder: '17:30',
    },
    screens: {}, order: [], acts: {}, data: {},
    SEC: {
      entry: ['البداية', 'Entry'], home: ['الرئيسية', 'Home'], learn: ['المنهج', 'Curriculum'], player: ['المحطة', 'Lesson player'],
      ex: ['أنواع التمارين', 'Exercise types'], tools: ['الأدوات', 'Tools'], assess: ['الاختبارات', 'Assessment'],
      review: ['المراجعة', 'Review'], plan: ['الخطة والتركيز', 'Plan & focus'], progress: ['التقدم والمكافآت', 'Progress & rewards'],
      games: ['الألعاب', 'Games'], me: ['أنا والإعدادات', 'Me & settings'], system: ['حالات النظام', 'System states'],
    },
    STATES: { default: ['افتراضي', 'Default'], loading: ['تحميل', 'Loading'], empty: ['فارغ', 'Empty'], error: ['خطأ', 'Error'], success: ['نجاح', 'Success'], locked: ['مقفل', 'Locked'], disabled: ['معطّل', 'Disabled'], offline: ['بلا ملفات', 'Offline'], correct: ['إجابة صحيحة', 'Correct'], wrong: ['إجابة خاطئة', 'Wrong'], hint: ['تلميح', 'Hint'], warn: ['تحذير الوقت', 'Time warning'], expired: ['انتهى الوقت', 'Time up'], restored: ['استعادة', 'Restored'], running: ['يعمل', 'Running'], paused: ['متوقف مؤقتًا', 'Paused'], invalid: ['إدخال غير صالح', 'Invalid'], partial: ['جزئي', 'Partial'], denied: ['مرفوض', 'Denied'] },
    TABS: { home: 'home', learn: 'cur', tools: 'tools', me: 'me' },
  });

  /* ── i18n & formatting ── */
  EM.t = (ar, en) => (EM.st.lang === 'ar' ? ar : en ?? ar);
  EM.T = (o) => (o == null ? '' : typeof o === 'string' ? o : EM.st.lang === 'ar' ? o.ar : o.en ?? o.ar);
  EM.isBac = () => EM.st.stage === 'bac';
  EM.by = (g9, bac) => (EM.st.stage === 'bac' ? bac : g9);
  EM.n = (v) => `<span class="num">${v}</span>`; /* D-007(a): Western digits everywhere */
  EM.pct = (v) => `<span class="num" dir="ltr">${v}%</span>`;
  EM.sgn = (v, unit = '') => `<span class="num" dir="ltr">${v > 0 ? '+' : v < 0 ? '−' : ''}${Math.abs(v)}${unit}</span>`;
  EM.me = () => EM.data.students[EM.st.stage];
  EM.esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  EM.M = (...a) => window.EMM.M(...a);
  EM.MB = (...a) => window.EMM.MB(...a);
  EM.ic = ic;

  /** screen-group styles live next to their screens (tokens only, no raw colours) */
  EM.buzz = (ms) => { try { if (EM.st.haptics && navigator.vibrate && navigator.userActivation && navigator.userActivation.isActive) navigator.vibrate(ms); } catch (e) { } };
  EM.css = (s) => { const el = document.createElement('style'); el.textContent = s; document.head.appendChild(el); };

  /* ── registry ── */
  EM.reg = (def) => {
    def.stages = def.stages || ['g9', 'bac'];
    def.states = def.states || ['default'];
    EM.screens[def.id] = def; EM.order.push(def.id);
  };
  EM.def = (id) => EM.screens[id];

  /* ═══════════ UI kit ═══════════ */
  const attrs = (o = {}) => {
    let a = '';
    if (o.go) a += ` data-go="${o.go}"`;
    if (o.open) a += ` data-open="${o.open}"`;
    if (o.p) a += ` data-p='${JSON.stringify(o.p).replace(/'/g, '&#39;')}'`;
    if (o.act) a += ` data-act="${o.act}"`;
    if (o.back) a += ' data-back';
    if (o.close) a += ' data-close';
    if (o.tab) a += ` data-tab="${o.tab}"`;
    if (o.label) a += ` aria-label="${EM.esc(o.label)}"`;
    if (o.disabled) a += ' disabled aria-disabled="true"';
    if (o.pressed !== undefined) a += ` aria-pressed="${!!o.pressed}"`;
    if (o.id) a += ` id="${o.id}"`;
    if (o.data) for (const k in o.data) a += ` data-${k}="${EM.esc(o.data[k])}"`;
    return a;
  };
  const ui = (EM.ui = { attrs });
  ui.btn = (label, o = {}) => `<button class="btn btn-${o.kind || 'pri'}${o.block ? ' block' : ''}${o.size ? ' ' + o.size : ''}${o.cls ? ' ' + o.cls : ''}"${attrs(o)}>${o.icon ? ic(o.icon, 's20') : ''}${label ? `<span>${label}</span>` : ''}${o.iconEnd ? ic(o.iconEnd, 's20') : ''}</button>`;
  ui.ibtn = (icon, o = {}) => `<button class="ibtn${o.cls ? ' ' + o.cls : ''}"${attrs(o)}>${ic(icon)}${o.badge ? `<span class="badge">${o.badge}</span>` : ''}</button>`;
  ui.backBtn = (o = {}) => ui.ibtn(o.close ? 'close' : 'arrow', { back: !o.act && !o.go, act: o.act, go: o.go, label: o.close ? EM.t('إغلاق', 'Close') : EM.t('رجوع', 'Back') });
  /** the standard page: top bar + scroll body + optional foot */
  ui.page = (o) => {
    const lead = o.back === false ? '<span style="width:8px"></span>' : ui.backBtn({ close: o.close, act: o.backAct, go: o.backGo });
    const acts = (o.acts || []).map((a) => (typeof a === 'string' ? a : ui.ibtn(a.icon, a))).join('');
    const top = o.noTop ? '' : `<header class="top${o.topCls ? ' ' + o.topCls : ''}">${lead}<h1 class="ttl">${o.large ? '' : o.title || ''}</h1><div class="acts">${acts}</div></header>`;
    const big = o.large ? `<div class="big-title"><h1 class="t-h1">${o.title}</h1>${o.sub ? `<p class="c2 t-body-s">${o.sub}</p>` : ''}</div>` : '';
    return `${top}<div class="scr-body${o.bodyCls ? ' ' + o.bodyCls : ''}">${big}${o.body || ''}</div>${o.foot ? `<div class="scr-foot${o.footSep ? ' sep' : ''}">${o.foot}</div>` : ''}`;
  };
  ui.sec = (title, o = {}) => `<div class="sec-h"><h2>${title}</h2>${o.link ? `<button class="link"${attrs(o)}>${o.link}</button>` : ''}</div>`;
  ui.li = (o) => {
    const lead = o.lead || (o.icon ? `<span class="itile${o.tile ? ' ' + o.tile : ''}${o.sm ? ' sm' : ''}">${ic(o.icon, o.sm ? 's20' : '')}</span>` : '');
    const end = (o.end || '') + (o.chev === false || o.locked ? '' : ic('chevF', 's20'));
    const tag = o.go || o.act || o.open || o.back ? 'button' : 'div';
    return `<${tag} class="li${o.locked ? ' locked' : ''}${o.cls ? ' ' + o.cls : ''}"${attrs(o)}>${lead}<span class="tx"><b>${o.title}</b>${o.sub ? `<small>${o.sub}</small>` : ''}</span><span class="end">${o.locked ? ic('lock', 's18') : ''}${end}</span></${tag}>`;
  };
  ui.list = (items, cls = '') => `<div class="list ${cls}">${items.join('')}</div>`;
  ui.ring = (pct, o = {}) => {
    const s = o.size || 48, w = o.sw || 5, r = (s - w) / 2, c = 2 * Math.PI * r, v = Math.max(0, Math.min(1, pct)) * c;
    return `<div class="ring ${o.cls || ''}" style="width:${s}px;height:${s}px"><svg viewBox="0 0 ${s} ${s}"><circle cx="${s / 2}" cy="${s / 2}" r="${r}" class="trk" stroke-width="${w}"/><circle cx="${s / 2}" cy="${s / 2}" r="${r}" class="val" stroke-width="${w}" stroke-dasharray="${v} ${c}" style="--len:${v}"/></svg><div class="in">${o.inner || ''}</div></div>`;
  };
  ui.bar = (pct, cls = '') => `<div class="bar ${cls}" role="progressbar" aria-valuenow="${Math.round(pct * 100)}" aria-valuemin="0" aria-valuemax="100"><i style="width:${Math.round(pct * 100)}%"></i></div>`;
  ui.seg = (items, active, act, cls = '') => `<div class="segc ${cls}" role="group">${items.map((it) => `<button data-act="${act}" data-v="${it.k}" aria-pressed="${it.k === active}">${it.label}</button>`).join('')}</div>`;
  ui.chips = (items, active, act) => `<div class="chips">${items.map((it) => `<button class="chip" data-act="${act}" data-v="${it.k}" aria-pressed="${it.k === active}">${it.icon ? ic(it.icon) : ''}${it.label}${it.count != null ? ` <span class="num c3">${it.count}</span>` : ''}</button>`).join('')}</div>`;
  ui.sw = (on, act, label = '') => `<button class="switch" role="switch" aria-checked="${!!on}" data-act="${act}" aria-label="${EM.esc(label)}"></button>`;
  ui.counter = (kind, v, o = {}) => `<button class="counter ${kind}"${attrs(o)} aria-label="${EM.esc(o.label || '')}">${ic({ streak: 'flame', gem: 'gem', xp: 'star', rhythm: 'calendar', energy: 'energy' }[kind])}<span class="num">${v}</span></button>`;
  ui.tag = (txt, cls = '', icon) => `<span class="tag ${cls}">${icon ? ic(icon) : ''}${txt}</span>`;
  ui.stat3 = (items) => `<div class="stat3">${items.map((s) => `<div>${s.icon ? `<span class="${s.cls || 'cp'}">${ic(s.icon, 's20')}</span>` : ''}<b>${s.v}</b><small>${s.l}</small></div>`).join('')}</div>`;
  ui.banner = (icon, html, cls = '') => `<div class="banner ${cls}">${ic(icon, 's20')}<div class="grow">${html}</div></div>`;

  /* rounded octagon "tile": the identity shape (stations, medals, the mark) */
  const octPts = (s = 100, cut = 0.29) => { const c = s * cut; return [[c, 0], [s - c, 0], [s, c], [s, s - c], [s - c, s], [c, s], [0, s - c], [0, c]]; };
  ui.roundPoly = (pts, r) => {
    let d = '';
    for (let i = 0; i < pts.length; i++) {
      const p0 = pts[(i - 1 + pts.length) % pts.length], p1 = pts[i], p2 = pts[(i + 1) % pts.length];
      const v1 = [p0[0] - p1[0], p0[1] - p1[1]], v2 = [p2[0] - p1[0], p2[1] - p1[1]];
      const l1 = Math.hypot(...v1), l2 = Math.hypot(...v2);
      const a = [p1[0] + (v1[0] / l1) * r, p1[1] + (v1[1] / l1) * r], b = [p1[0] + (v2[0] / l2) * r, p1[1] + (v2[1] / l2) * r];
      d += `${i ? 'L' : 'M'}${a[0].toFixed(1)} ${a[1].toFixed(1)} Q${p1[0]} ${p1[1]} ${b[0].toFixed(1)} ${b[1].toFixed(1)} `;
    }
    return d + 'Z';
  };
  ui.OCT = ui.roundPoly(octPts(100), 9);
  ui.STAR = `<rect x="22" y="22" width="56" height="56" rx="6" class="star"/><rect x="22" y="22" width="56" height="56" rx="6" class="star" transform="rotate(45 50 50)"/>`;
  const KIND_IC = { LEARN: 'book', PRACTICE: 'edit', CHALLENGE: 'bolt', FIX: 'wrench', REVIEW: 'refresh', QUIZ: 'clipcheck', UNIT_TEST: 'flag', GAME: 'game', MILESTONE: 'crown', MOCK_EXAM: 'timer' };
  ui.KIND_IC = KIND_IC;
  /** station tile. state: LOCKED AVAILABLE CURRENT IN_PROGRESS COMPLETED MASTERED REVIEW_DUE */
  ui.tile = (state, kind, o = {}) => {
    const st = { LOCKED: 'locked', AVAILABLE: 'available', CURRENT: 'current', IN_PROGRESS: 'current', COMPLETED: 'completed', MASTERED: 'mastered', REVIEW_DUE: 'review' }[state] || 'available';
    const glyph = st === 'locked' ? 'lock' : st === 'completed' ? 'check' : st === 'mastered' ? 'star' : st === 'review' ? 'refresh' : KIND_IC[kind] || 'book';
    const prog = st === 'current' && o.progress != null ? (() => { const r = 46, c = 2 * Math.PI * r; return `<svg class="prog" viewBox="0 0 100 100"><circle cx="50" cy="50" r="${r}" class="trk"/><circle cx="50" cy="50" r="${r}" class="val" stroke-dasharray="${o.progress * c} ${c}" transform="rotate(-90 50 50)"/></svg>`; })() : '';
    const tag = o.tag || 'div';
    const sz = o.size ? `--sz:${o.size}px;` : '';
    return `<${tag} class="tile st-${st}" style="${sz}"${o.attrs || ''}>${prog}<svg class="shape" viewBox="0 0 100 100"><path d="${ui.OCT}" class="base" transform="translate(0 6)"/><g class="top"><path d="${ui.OCT}" class="bg"/><path d="${ui.OCT}" class="sheen"/><ellipse cx="34" cy="26" rx="14" ry="7" class="spec" transform="rotate(-24 34 26)"/></g></svg><span class="glyph">${st === 'mastered' ? '<svg width="30" height="30" viewBox="0 0 28 28" aria-hidden="true"><g fill="currentColor"><rect x="7" y="7" width="14" height="14" rx="2"/><rect x="7" y="7" width="14" height="14" rx="2" transform="rotate(45 14 14)"/></g></svg>' : ic(glyph, st === 'current' ? 's32' : 's28')}</span></${tag}>`;
  };
  /** mastery glyph: 0 not started · 1 attempted · 2 familiar · 3 proficient · 4 mastered */
  ui.mg = (l, size = 28) => `<svg class="mg l${l}" viewBox="0 0 28 28" style="width:${size}px;height:${size}px" role="img" aria-label="${EM.T(EM.MASTERY[l])}"><rect x="7" y="7" width="14" height="14" rx="2.2" class="a"/><rect x="7" y="7" width="14" height="14" rx="2.2" class="b" transform="rotate(45 14 14)"/></svg>`;
  EM.MASTERY = [{ ar: 'لم تبدأ', en: 'Not started' }, { ar: 'بداية', en: 'Attempted' }, { ar: 'مألوفة', en: 'Familiar' }, { ar: 'ثابتة', en: 'Proficient' }, { ar: 'متقنة', en: 'Mastered' }];
  /** the student's companion, honouring presence (full / quiet / hidden) */
  ui.cmp = (mood = 'idle', o = {}) => {
    const pres = EM.st.presence[EM.st.stage];
    if (pres === 'hidden' && !o.force) return '';
    if (window.EMA && EMA.char && !o.geo) {
      const size = o.size || 96, crop = o.crop || (size < 72 ? 'bust' : 'half');
      return EMA.char(o.char || EM.st.avatar[EM.st.stage], mood, { size: crop === 'bust' ? size : Math.round(size * 1.1), crop, cls: 'cmp ' + (o.cls || ''), label: o.label });
    }
    const c = EM.st.companion[EM.st.stage];
    const m = pres === 'quiet' && !o.force && !['idle', 'sleep'].includes(mood) ? mood : mood;
    return window.EMC({ kind: o.kind || c.kind, color: o.color || c.color, acc: o.acc || c.acc, mood: m, size: o.size || 96, cls: o.cls, label: o.label });
  };
  ui.mark = (size = 40, o = {}) => `<svg width="${size}" height="${size}" viewBox="0 0 100 100" aria-hidden="true" class="${o.cls || ''}"><g fill="${o.fill || 'currentColor'}"><rect x="18" y="18" width="64" height="64" rx="10"/><rect x="18" y="18" width="64" height="64" rx="10" transform="rotate(45 50 50)"/></g><circle cx="50" cy="50" r="12" fill="${o.dot || 'var(--bg)'}"/></svg>`;
  ui.empty = (o) => `<div class="state">${o.art || `<div class="art">${o.cmp === false ? `<span class="itile lg ${o.tile || 'mute'}">${ic(o.icon || 'inbox', 's28')}</span>` : ui.cmp(o.mood || 'idle', { size: 104, force: true })}</div>`}<h2>${o.title}</h2>${o.body ? `<p>${o.body}</p>` : ''}${o.btn ? ui.btn(o.btn.label, o.btn) : ''}${o.btn2 ? ui.btn(o.btn2.label, Object.assign({ kind: 'txt' }, o.btn2)) : ''}</div>`;
  ui.error = (o = {}) => ui.empty(Object.assign({ cmp: false, icon: 'alert', tile: 'bad', title: EM.t('تعذّر فتح هذه الصفحة', 'This page could not open'), body: EM.t('لم يُحذف شيء من تقدّمك. أعد المحاولة، وإن تكرر الأمر صدّر نسخة من بياناتك من الإعدادات.', 'Nothing of your progress was lost. Try again; if it repeats, export a copy of your data from Settings.'), btn: { label: EM.t('أعد المحاولة', 'Try again'), act: 'retry', icon: 'refresh' }, btn2: { label: EM.t('عودة', 'Go back'), back: true } }, o));
  ui.skel = (kind = 'list') => {
    const L = (w, h = 14, extra = '') => `<div class="skel" style="width:${w};height:${h}px;${extra}"></div>`;
    if (kind === 'home') return `<div class="pad col gap4" aria-busy="true" style="padding-top:12px">${L('55%', 22)}${L('100%', 168, 'border-radius:24px')}${L('40%', 18)}${[0, 1, 2].map(() => `<div class="row">${L('64px', 64, 'border-radius:20px')}<div class="col grow gap2">${L('70%')}${L('40%', 12)}</div></div>`).join('')}</div>`;
    if (kind === 'cards') return `<div class="pad col gap3" aria-busy="true">${[0, 1, 2, 3].map(() => L('100%', 96, 'border-radius:16px')).join('')}</div>`;
    if (kind === 'player') return `<div class="pad col gap4" aria-busy="true" style="padding-top:24px">${L('30%', 12)}${L('90%', 20)}${L('100%', 120, 'border-radius:16px')}${[0, 1, 2, 3].map(() => L('100%', 58, 'border-radius:16px')).join('')}</div>`;
    return `<div class="pad col gap3" aria-busy="true" style="padding-top:8px">${[0, 1, 2, 3, 4, 5].map(() => `<div class="row">${L('44px', 44, 'border-radius:12px')}<div class="col grow gap2">${L('65%')}${L('35%', 12)}</div></div>`).join('')}</div>`;
  };
  ui.nav = (active) => {
    const items = [['home', 'home', 'الرئيسية', 'Home'], ['learn', 'book', 'المنهج', 'Curriculum'], ['tools', 'tools', 'الأدوات', 'Tools'], ['me', 'me', 'أنا', 'Me']];
    return `<nav class="nav" aria-label="${EM.t('التنقل الرئيسي', 'Main navigation')}">${items.map(([k, i, ar, en]) => `<button data-tab="${k}"${k === active ? ' aria-current="page"' : ''}><span class="pill">${ic(i)}${k === 'me' && EM.data.meDot ? '<span class="dot"></span>' : ''}</span><span class="lbl">${EM.t(ar, en)}</span></button>`).join('')}</nav>`;
  };
  ui.confetti = (n = 26) => {
    if (EM.st.motion === 'reduced' || EM.st.static) return;
    const box = document.createElement('div'); box.className = 'confetti';
    const cols = ['var(--pri)', 'var(--gold)', 'var(--acc)', 'var(--gem)', 'var(--ok)'];
    for (let i = 0; i < n; i++) {
      const s = document.createElement('i'); const ang = Math.random() * Math.PI * 2, dist = 90 + Math.random() * 140;
      s.style.cssText = `--cx:${Math.cos(ang) * dist}px;--cy:${Math.sin(ang) * dist + 120}px;--cr:${Math.random() * 720 - 360}deg;background:${cols[i % cols.length]};animation-delay:${Math.random() * 120}ms;${i % 3 ? 'border-radius:50%;' : 'transform:rotate(45deg)'}`;
      box.appendChild(s);
    }
    EM.root.appendChild(box); setTimeout(() => box.remove(), 1600);
  };

  /* ═══════════ Overlays ═══════════ */
  const overlays = [];
  EM.sheet = (html, o = {}) => {
    const scrim = document.createElement('div'); scrim.className = 'scrim'; scrim.dataset.close = '';
    const sh = document.createElement('div'); sh.className = 'sheet' + (o.cls ? ' ' + o.cls : ''); sh.setAttribute('role', 'dialog'); sh.setAttribute('aria-modal', 'true');
    sh.innerHTML = `<div class="grab" aria-hidden="true"></div>${html}`;
    EM.root.append(scrim, sh);
    const ov = { el: sh, scrim, def: o.def, p: o.p, onClose: o.onClose };
    overlays.push(ov);
    if (o.def && o.def.mount) o.def.mount(sh, o.p || {}, ctx());
    setTimeout(() => { const f = sh.querySelector('button, [tabindex]'); f && f.focus({ preventScroll: true }); }, 50);
    EM.post({ type: 'overlay', id: o.def ? o.def.id : null });
    return () => EM.closeTop(ov);
  };
  EM.dialog = (o) => {
    const scrim = document.createElement('div'); scrim.className = 'scrim'; if (!o.modal) scrim.dataset.close = '';
    const d = document.createElement('div'); d.className = 'dlg'; d.setAttribute('role', 'alertdialog'); d.setAttribute('aria-modal', 'true');
    const acts = (o.actions || [{ label: EM.t('حسنًا', 'OK'), kind: 'pri' }]).map((a, i) => `<button class="btn btn-${a.kind || 'txt'} ${a.kind && a.kind !== 'txt' ? '' : 'sm'}" data-dlg="${i}">${a.label}</button>`).join('');
    d.innerHTML = `<div>${o.icon ? `<span class="itile ${o.tone || ''}">${ic(o.icon)}</span>` : ''}<h2>${o.title}</h2>${o.body ? `<p>${o.body}</p>` : ''}${o.html || ''}<div class="acts">${acts}</div></div>`;
    EM.root.append(scrim, d);
    const ov = { el: d, scrim, dialog: true };
    overlays.push(ov);
    d.addEventListener('click', (e) => {
      const b = e.target.closest('[data-dlg]'); if (!b) return;
      const a = (o.actions || [{}])[+b.dataset.dlg] || {};
      EM.closeTop(ov);
      if (typeof a.act === 'function') setTimeout(a.act, 10);
      if (a.go) setTimeout(() => EM.go(a.go, a.p), 10);
    });
    setTimeout(() => d.querySelector('[data-dlg]')?.focus({ preventScroll: true }), 50);
    return () => EM.closeTop(ov);
  };
  EM.closeTop = (ov) => {
    ov = ov || overlays[overlays.length - 1]; if (!ov) return false;
    overlays.splice(overlays.indexOf(ov), 1);
    const kill = () => { ov.el.remove(); ov.scrim.remove(); };
    if (EM.st.static) kill(); else { ov.el.classList.add('out'); ov.scrim.classList.add('out'); setTimeout(kill, 230); }
    ov.onClose && ov.onClose();
    EM.post({ type: 'overlay', id: null });
    return true;
  };
  EM.closeAll = () => { while (overlays.length) { const ov = overlays.pop(); ov.el.remove(); ov.scrim.remove(); } };
  EM.toast = (msg, o = {}) => {
    EM.root.querySelectorAll('.toast').forEach((t) => t.remove());
    const t = document.createElement('div'); t.className = 'toast'; t.setAttribute('role', 'status');
    t.innerHTML = `${o.icon ? ic(o.icon, 's20') : ''}<span>${msg}</span>${o.action ? `<button>${o.action.label}</button>` : ''}`;
    if (o.action) t.querySelector('button').onclick = () => { t.remove(); o.action.fn(); };
    EM.root.appendChild(t);
    setTimeout(() => { t.classList.add('out'); setTimeout(() => t.remove(), 200); }, o.ms || 2600);
  };
  /** open a registered overlay screen (sheet) on top of the current screen */
  EM.open = (id, p = {}) => {
    const def = EM.screens[id]; if (!def) return;
    EM.sheet(def.render(p, ctx()), { def, p, cls: def.sheetCls });
  };

  /* ═══════════ Router ═══════════ */
  let stack = []; let curEl = null; let cleanup = null;
  const ctx = () => ({ state: EM.st.state, stage: EM.st.stage, t: EM.t, bac: EM.isBac() });
  EM.ctx = ctx;
  EM.cur = () => stack[stack.length - 1];
  const rootFor = (def) => (def.tab && EM.TABS[def.tab] === def.id ? [] : def.tab ? [{ id: EM.TABS[def.tab], p: {} }] : []);
  /* L3.3 motion: the first blocks of a new screen settle in one after another (Compose: staggered enter, 36 ms apart).
     Separate translate/opacity via WAAPI, so it never fights a block's own CSS animation. */
  function cascade(el, a) {
    if (a === 'back' || a === 'down' || EM.st.motion === 'reduced' || !el.animate || matchMedia('(prefers-reduced-motion: reduce)').matches) return;
    let body = el.querySelector('.scr-body'); if (!body) return;
    for (let k = 0; k < 3 && body.children.length === 1; k++) body = body.children[0];
    const top0 = el.getBoundingClientRect().top, h = el.clientHeight || innerHeight;
    [...body.children].filter(c => c.offsetParent !== null && !c.classList.contains('no-casc')).slice(0, 7).forEach((c, i) => {
      if (c.getBoundingClientRect().top - top0 > h) return;
      c.animate([{ opacity: 0, translate: '0 14px' }, { opacity: 1, translate: '0 0' }], { duration: 420, delay: 60 + i * 36, easing: 'cubic-bezier(.2,.8,.2,1)', fill: 'backwards' });
    });
  }
  function draw(anim) {
    const top = EM.cur(); let def = EM.screens[top.id];
    if (!def || !def.stages.includes(EM.st.stage)) { def = EM.screens[def && def.alt && EM.screens[def.alt] ? def.alt : 'home']; top.id = def.id; }
    if (def.overlay) { // a sheet asked as a page: draw its base, then open it
      stack[stack.length - 1] = { id: def.base || 'home', p: {} };
      draw('none'); EM.sheet(def.render(top.p || {}, ctx()), { def, p: top.p, cls: def.sheetCls });
      EM.post({ type: 'screen', id: def.id, state: EM.st.state });
      return;
    }
    const c = ctx(); if (!def.states.includes(c.state)) c.state = 'default';
    let html;
    try { html = def.render(top.p || {}, c); } catch (e) { console.error(def.id, e); html = ui.page({ title: def.id, body: ui.error() }); }
    if (!html && c.state === 'loading') html = ui.page({ title: EM.T(def), body: ui.skel() });
    if (!html && c.state === 'error') html = ui.page({ title: EM.T(def), body: ui.error() });
    const el = document.createElement('section');
    el.className = 'scr' + (def.nav ? ' has-nav' : '') + (def.cls ? ' ' + def.cls : '');
    el.dataset.id = def.id;
    el.innerHTML = html + (def.nav ? ui.nav(def.tab) : '');
    const old = curEl; curEl = el;
    if (cleanup) { try { cleanup(); } catch (e) { } cleanup = null; }
    EM.closeAll();
    EM.root.appendChild(el);
    EM.root.classList.toggle('on-dark', !!(typeof def.dark === 'function' ? def.dark() : def.dark));
    const a = EM.st.static ? 'none' : anim;
    if (old) {
      if (a && a !== 'none') {
        const pair = { fwd: ['enter-fwd', 'leave-fwd'], back: ['enter-back', 'leave-back'], tab: ['enter-tab', 'leave-tab'], up: ['enter-up', 'leave-tab'], down: ['enter-tab', 'leave-down'] }[a] || ['enter-tab', 'leave-tab'];
        el.classList.add(pair[0]); old.classList.add(pair[1]);
        if (a === 'down') old.style.zIndex = 5;
        setTimeout(() => { old.remove(); el.classList.remove(pair[0]); }, 380);
        cascade(el, a);
      } else old.remove();
    }
    const body = el.querySelector('.scr-body'), tb = el.querySelector('.top');
    if (body && tb) body.addEventListener('scroll', () => tb.classList.toggle('scrolled', body.scrollTop > 4), { passive: true });
    if (def.mount) { try { cleanup = def.mount(el, top.p || {}, c) || null; } catch (e) { console.error('mount', def.id, e); } }
    EM.post({ type: 'screen', id: def.id, state: c.state, depth: stack.length });
  }
  EM.go = (id, p = {}, o = {}) => {
    const def = EM.screens[id]; if (!def) { console.warn('no screen', id); return; }
    if (def.overlay && curEl && !o.page) { EM.open(id, p); return; }
    EM.st.state = 'default';
    if (o.replace) stack[stack.length - 1] = { id, p }; else stack.push({ id, p });
    draw(o.anim || (def.modal ? 'up' : 'fwd'));
  };
  EM.back = () => {
    if (EM.closeTop()) return;
    if (stack.length <= 1) { if (EM.cur().id !== 'home' && EM.screens.home) { stack = [{ id: 'home', p: {} }]; draw('tab'); } return; }
    const leaving = EM.screens[EM.cur().id];
    stack.pop(); EM.st.state = 'default';
    draw(leaving && leaving.modal ? 'down' : 'back');
  };
  EM.tab = (k) => { EM.st.state = 'default'; stack = [{ id: EM.TABS[k], p: {} }]; draw('tab'); };
  EM.reset = (id, p = {}, anim = 'tab') => { const def = EM.screens[id]; stack = def ? [...rootFor(def), { id, p }] : [{ id: 'home', p: {} }]; draw(anim); };
  EM.refresh = () => { const sc = curEl && curEl.querySelector('.scr-body'); const y = sc ? sc.scrollTop : 0; draw('none'); const n = curEl.querySelector('.scr-body'); if (n) n.scrollTop = y; };
  EM.stack = () => stack.slice();

  /* ── apply state to the document ── */
  EM.apply = () => {
    const h = document.documentElement, s = EM.st;
    h.lang = s.lang; h.dir = s.lang === 'ar' ? 'rtl' : 'ltr';
    if (h.dataset.theme && h.dataset.theme !== s.theme && !s.static && s.motion !== 'reduced') { h.classList.add('theme-anim'); clearTimeout(EM._ta); EM._ta = setTimeout(() => h.classList.remove('theme-anim'), 460); }
    h.dataset.stage = s.stage; h.dataset.theme = s.theme; h.dataset.motion = s.motion;
    h.style.setProperty('--fs', s.fs); h.style.setProperty('--dirx', s.lang === 'ar' ? -1 : 1);
    if (s.fs >= 1.3) h.setAttribute('data-fs-large', ''); else h.removeAttribute('data-fs-large');
    if (s.static) h.setAttribute('data-static', '');
    document.querySelector('meta[name=theme-color]')?.setAttribute('content', getComputedStyle(h).getPropertyValue('--bg'));
  };
  EM.set = (patch, o = {}) => { Object.assign(EM.st, patch); EM.apply(); if (!o.silent) EM.post({ type: 'st', st: pub() }); if (o.redraw !== false) EM.refresh(); };
  const pub = () => { const { stage, theme, lang, fs, motion } = EM.st; return { stage, theme, lang, fs, motion }; };
  EM.post = (m) => { if (window.parent !== window) window.parent.postMessage(Object.assign({ src: 'enmath' }, m), '*'); };

  /* ── events ── */
  function onClick(e) {
    const el = e.target.closest('[data-go],[data-back],[data-tab],[data-act],[data-open],[data-close]');
    if (!el || el.disabled || el.getAttribute('aria-disabled') === 'true') return;
    const p = el.dataset.p ? JSON.parse(el.dataset.p) : {};
    if (el.dataset.act) {
      const name = el.dataset.act; const top = overlays[overlays.length - 1];
      const scopes = [top && top.def && top.def.acts, EM.screens[EM.cur().id]?.acts, EM.acts];
      for (const s of scopes) if (s && s[name]) { s[name](el, e, p); return; }
      console.warn('no act', name); return;
    }
    if ('close' in el.dataset) { EM.closeTop(); return; }
    if ('back' in el.dataset) { EM.back(); return; }
    if (el.dataset.tab) { EM.tab(el.dataset.tab); return; }
    if (el.dataset.open) { EM.open(el.dataset.open, p); return; }
    if (el.dataset.go) { if (overlays.length) { EM.closeAll(); } EM.go(el.dataset.go, p); }
  }
  function onInput(e) {
    const el = e.target.closest('[data-input]'); if (!el) return;
    const top = overlays[overlays.length - 1];
    const fn = (top && top.def && top.def.acts && top.def.acts[el.dataset.input]) || EM.screens[EM.cur().id]?.acts?.[el.dataset.input] || EM.acts[el.dataset.input];
    fn && fn(el, e);
  }
  EM.acts.retry = () => { EM.st.state = 'default'; EM.refresh(); EM.post({ type: 'screen', id: EM.cur().id, state: 'default' }); };
  EM.acts.soon = (el) => EM.toast(el.dataset.msg || EM.t('هذه الميزة في الإصدار التالي', 'Comes in the next version'), { icon: 'info' });

  /* ═══════════ The one math keypad + structured math field ═══════════ */
  const KP = {
    '123': [['7', '8', '9', '÷'], ['4', '5', '6', '×'], ['1', '2', '3', '−'], ['0', '.', 'x', '+']],
    'fx': [['sin', 'cos', 'tan', 'π'], ['ln', 'eˣ', 'xⁿ', 'e'], ['|x|', '√', '(', ')'], ['y', ',', '<', '>']],
    'lim': [['lim', '∞', '→', '∫'], ['f′', 'dx', 'Δ', '≤'], ['(', ')', '≥', '≠'], ['n', 'i', 'uₙ', '=']],
  };
  const KEYMAP = { '÷': { op: '\\div ', lin: '/' }, '×': { op: '\\times ', lin: '*' }, '−': { op: '-', lin: '-' }, '+': { op: '+', lin: '+' }, 'π': { op: '\\pi ', lin: 'pi' }, '∞': { op: '\\infty ', lin: 'inf' }, '→': { op: '\\to ', lin: '->' }, '≤': { op: '\\le ', lin: '<=' }, '≥': { op: '\\ge ', lin: '>=' }, '≠': { op: '\\ne ', lin: '!=' }, 'Δ': { op: '\\Delta ', lin: 'D' } };
  ui.keypad = (o = {}) => {
    const tabs = o.tabs || ['123'];
    const tabLbl = { '123': '123', fx: 'f(x)', lim: 'lim ∫' };
    const tmpl = `<div class="kp-grid" style="margin-bottom:6px">${['frac', 'pow', 'sqrt', 'par', 'x'].map((k) => `<button class="key fn" data-kp="${k}" aria-label="${k}">${{ frac: EM.M('\\frac{\\box}{\\box}'), pow: EM.M('x^{\\box}'), sqrt: EM.M('\\sqrt{\\box}'), par: EM.M('(\\box)'), x: EM.M('x') }[k]}</button>`).join('')}</div>`;
    return `<div class="kp" data-kpwrap>${tabs.length > 1 ? `<div class="kp-tabs">${tabs.map((t, i) => `<button data-kptab="${t}" aria-pressed="${i === 0}">${tabLbl[t]}</button>`).join('')}</div>` : ''}${tmpl}<div class="kp-body"></div></div>`;
  };
  function kpBody(tab, action) {
    const rows = KP[tab];
    const side = [['del', '⌫'], ['left', '←'], ['right', '→'], ['ent', action || EM.t('تحقّق', 'Check')]];
    return `<div class="kp-grid">${rows.map((r, i) => r.map((k) => `<button class="key${/[÷×−+=<>≤≥≠]/.test(k) ? ' op' : /[a-zα-ω]{2,}|ˣ|ⁿ|√|∫|′/.test(k) ? ' fn' : ''}" data-k="${k}">${k}</button>`).join('') + `<button class="key ${side[i][0] === 'ent' ? 'ent' : 'fn del'}" data-kp="${side[i][0]}" aria-label="${side[i][0]}">${side[i][0] === 'del' ? ic('backspace', 's20 noflip') : side[i][0] === 'left' ? ic('arrow', 's20 noflip') : side[i][0] === 'right' ? `<span style="transform:scaleX(-1);display:grid">${ic('arrow', 's20 noflip')}</span>` : side[i][1]}</button>`).join('')}</div>`;
  }
  /** structured field: nodes = char | {t:'frac',a,b} | {t:'sqrt',a} | {t:'pow',a} | {t:'par',a} */
  EM.mfield = (fieldEl, kpEl, o = {}) => {
    const root = []; let cur = { arr: root, i: 0 }; const path = [];
    const toTex = (arr, withCaret) => {
      let s = '';
      const caretHere = (a, i) => withCaret && cur.arr === a && cur.i === i ? '\\caret ' : '';
      arr.forEach((n, i) => {
        s += caretHere(arr, i);
        if (typeof n === 'string') s += (KEYMAP[n] && KEYMAP[n].op) || ({ 'eˣ': 'e^{x}', 'xⁿ': 'x^{n}', '|x|': '|x|', 'f′': "f'", 'uₙ': 'u_{n}', 'lim': '\\lim ', 'ln': '\\ln ', 'sin': '\\sin ', 'cos': '\\cos ', 'tan': '\\tan ', '∫': '\\int ', 'dx': '\\,dx' }[n] || n);
        else if (n.t === 'frac') s += `\\frac{${toTex(n.a, withCaret) || (withCaret && cur.arr === n.a ? '' : '\\box')}}{${toTex(n.b, withCaret) || (withCaret && cur.arr === n.b ? '' : '\\box')}}`;
        else if (n.t === 'sqrt') s += `\\sqrt{${toTex(n.a, withCaret) || '\\box'}}`;
        else if (n.t === 'pow') s += `^{${toTex(n.a, withCaret) || '\\box'}}`;
        else if (n.t === 'par') s += `\\left(${toTex(n.a, withCaret) || '\\box'}\\right)`;
      });
      s += caretHere(arr, arr.length);
      return s;
    };
    const lin = (arr) => arr.map((n) => typeof n === 'string' ? ((KEYMAP[n] && KEYMAP[n].lin) || n) : n.t === 'frac' ? `(${lin(n.a)})/(${lin(n.b)})` : n.t === 'sqrt' ? `sqrt(${lin(n.a)})` : n.t === 'pow' ? `^(${lin(n.a)})` : `(${lin(n.a)})`).join('');
    const render = () => {
      const tex = toTex(root, true);
      fieldEl.innerHTML = root.length ? EM.M(tex) : `<span class="caret"></span><span class="ph">${o.ph || EM.t('اكتب إجابتك', 'Type your answer')}</span>`;
      fieldEl.classList.remove('ok', 'bad');
      o.onChange && o.onChange(api);
    };
    const enter = (node, slot) => { path.push({ arr: cur.arr, i: cur.i, node }); cur = { arr: node[slot], i: node[slot].length }; };
    const exit = () => { const p = path.pop(); if (!p) return false; cur = { arr: p.arr, i: p.arr.indexOf(p.node) + 1 }; return true; };
    const press = (k) => {
      if (k === 'frac') { const n = { t: 'frac', a: [], b: [] }; // pull the previous number into the numerator
        while (cur.i > 0 && typeof cur.arr[cur.i - 1] === 'string' && /[0-9.x]/.test(cur.arr[cur.i - 1])) { n.a.unshift(cur.arr.splice(cur.i - 1, 1)[0]); cur.i--; }
        cur.arr.splice(cur.i, 0, n); cur.i++; path.push({ arr: cur.arr, i: cur.i, node: n }); cur = n.a.length ? { arr: n.b, i: 0 } : { arr: n.a, i: 0 }; }
      else if (k === 'sqrt' || k === 'pow' || k === 'par' || k === '√') { const n = { t: k === '√' ? 'sqrt' : k, a: [] }; cur.arr.splice(cur.i, 0, n); cur.i++; path.push({ arr: cur.arr, i: cur.i, node: n }); cur = { arr: n.a, i: 0 }; }
      else if (k === 'del') {
        if (cur.i > 0) { cur.arr.splice(cur.i - 1, 1); cur.i--; }
        else if (path.length) { const p = path[path.length - 1]; const node = p.node; if (node.t === 'frac' && cur.arr === node.b) { cur = { arr: node.a, i: node.a.length }; } else { exit(); } }
      } else if (k === 'right') {
        const p = path[path.length - 1];
        if (cur.i < cur.arr.length) { const n = cur.arr[cur.i]; if (typeof n === 'object') { path.push({ arr: cur.arr, i: cur.i + 1, node: n }); cur = { arr: n.a, i: 0 }; } else cur.i++; }
        else if (p && p.node.t === 'frac' && cur.arr === p.node.a) cur = { arr: p.node.b, i: 0 };
        else exit();
      } else if (k === 'left') { if (cur.i > 0) cur.i--; else if (path.length) { const p = path.pop(); cur = { arr: p.arr, i: p.arr.indexOf(p.node) }; } }
      else if (k === 'ent') { o.onEnter && o.onEnter(api); return; }
      else if (k === '(' || k === ')') { cur.arr.splice(cur.i, 0, k); cur.i++; }
      else { cur.arr.splice(cur.i, 0, k); cur.i++; }
      render();
    };
    const api = {
      tex: () => toTex(root, false), lin: () => lin(root), empty: () => !root.length,
      clear: () => { root.length = 0; path.length = 0; cur = { arr: root, i: 0 }; render(); },
      set: (keys) => { api.clear(); keys.forEach(press); },
      mark: (ok) => { fieldEl.classList.remove('ok', 'bad'); void fieldEl.offsetWidth; fieldEl.classList.add(ok ? 'ok' : 'bad'); fieldEl.innerHTML = EM.M(toTex(root, false)); },
      press,
    };
    if (kpEl) {
      const body = kpEl.querySelector('.kp-body');
      const setTab = (t) => { body.innerHTML = kpBody(t, o.action); kpEl.querySelectorAll('[data-kptab]').forEach((b) => b.setAttribute('aria-pressed', b.dataset.kptab === t)); };
      setTab((o.tabs || ['123'])[0]);
      kpEl.addEventListener('click', (e) => {
        const tb = e.target.closest('[data-kptab]'); if (tb) { setTab(tb.dataset.kptab); return; }
        const b = e.target.closest('[data-k],[data-kp]'); if (!b) return;
        EM.buzz(4);
        press(b.dataset.kp || b.dataset.k);
      });
    }
    render();
    return api;
  };
  /** numeric evaluation for equivalence checks (the engine's random-points idea, prototype-sized) */
  EM.evalLin = (s, x = 0) => {
    try {
      const js = s.replace(/sqrt/g, 'Math.sqrt').replace(/pi/g, 'Math.PI').replace(/\^/g, '**').replace(/(\d)(x|\()/g, '$1*$2').replace(/\)(\(|x|\d)/g, ')*$1').replace(/x(\d|\()/g, 'x*$1');
      // eslint-disable-next-line no-new-func
      return Function('x', `return (${js})`)(x);
    } catch (e) { return NaN; }
  };
  EM.equiv = (a, b, xs = [-2.3, -1.1, 0.7, 1.9, 3.4]) => xs.every((x) => { const u = EM.evalLin(a, x), v = EM.evalLin(b, x); return isFinite(u) && isFinite(v) && Math.abs(u - v) < 1e-9 * Math.max(1, Math.abs(v)); });

  /* ═══════════ Bidi guard (D-007a) ═══════════
     In Arabic, a plain run like «12 ÷ 6 = 2» or «x = 2» is reordered by the bidi algorithm and reads backwards.
     Every text node added to the app is scanned and math-like Latin runs are isolated as LTR islands. */
  const BIDI_RUN = /[0-9A-Za-z√π∞(|−-][0-9A-Za-z√π∞²³ⁿ′'.,+−×÷=≠<>≤≥/()|^ -]*[0-9A-Za-z√π∞²³′)|]/g;
  const BIDI_OP = /[=+−×÷<>≤≥≠/()|^-]|\d\s+\d/;
  EM.bidi = (root) => {
    if (EM.st.lang !== 'ar' || !root) return;
    if (root.nodeType === 3) root = root.parentNode;
    if (!root || root.nodeType !== 1 || root.closest('.m, .bdi, svg, script, style, [dir="ltr"]')) return;
    const w = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, { acceptNode: (n) => { const p = n.parentElement; return !p || p.closest('.m, .bdi, svg, input, textarea, script, style, [dir="ltr"]') || !BIDI_OP.test(n.data) || !/[0-9A-Za-z]/.test(n.data) ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_ACCEPT; } });
    const list = []; while (w.nextNode()) list.push(w.currentNode);
    list.forEach((n) => {
      const str = n.data; let m, last = 0, frag = null; BIDI_RUN.lastIndex = 0;
      while ((m = BIDI_RUN.exec(str))) {
        const run = m[0]; if (run.length < 3 || !BIDI_OP.test(run)) continue;
        frag = frag || document.createDocumentFragment();
        frag.append(str.slice(last, m.index));
        const sp = document.createElement('span'); sp.className = 'bdi'; sp.dir = 'ltr'; sp.textContent = run; frag.append(sp);
        last = m.index + run.length;
      }
      if (frag) { frag.append(str.slice(last)); n.replaceWith(frag); }
    });
  };

  /* ═══════════ Boot ═══════════ */
  EM.boot = () => {
    EM.apply();
    EM.root = document.getElementById('app');
    EM.root.innerHTML = `<div class="sys-status" aria-hidden="true"><span>9:41</span><span class="ic"><svg viewBox="0 0 16 16"><path d="M1 13h2v-2H1zM5 13h2V9H5zM9 13h2V6H9zM13 13h2V3h-2z" fill="currentColor"/></svg><svg viewBox="0 0 16 16"><path d="M8 13.5 1.2 6.3a9.6 9.6 0 0 1 13.6 0z" fill="currentColor"/></svg><svg viewBox="0 0 24 16"><rect x="1" y="3" width="19" height="10" rx="2.5" fill="none" stroke="currentColor" stroke-width="1.4"/><rect x="3" y="5" width="13" height="6" rx="1.2" fill="currentColor"/><rect x="21" y="6" width="2" height="4" rx="1" fill="currentColor"/></svg></span></div><div class="sys-gesture" aria-hidden="true"><i></i></div>`;
    EM.root.addEventListener('click', onClick);
    new MutationObserver((recs) => recs.forEach((r) => r.addedNodes.forEach((nd) => EM.bidi(nd)))).observe(EM.root, { childList: true, subtree: true });
    EM.root.addEventListener('input', onInput);
    EM.root.addEventListener('change', onInput);
    document.addEventListener('keydown', (e) => { if (e.key === 'Escape') EM.back(); });
    window.addEventListener('message', (e) => {
      const m = e.data || {}; if (m.src !== 'studio') return;
      if (m.type === 'set') { const redraw = m.st.stage && m.st.stage !== EM.st.stage; Object.assign(EM.st, m.st); EM.apply(); if (redraw && !EM.screens[EM.cur().id].stages.includes(EM.st.stage)) EM.reset('home'); else EM.refresh(); }
      if (m.type === 'go') { if (m.state) EM.st.state = m.state; const keep = EM.st.state; EM.reset(m.id, m.p || {}, m.anim || 'tab'); EM.st.state = keep; }
      if (m.type === 'state') { EM.st.state = m.state; EM.refresh(); EM.post({ type: 'screen', id: EM.cur().id, state: m.state }); }
    });
    const start = q.get('screen') || 'splash';
    const def = EM.screens[start];
    const s0 = EM.st.state;
    stack = def ? [...rootFor(def), { id: start, p: q.get('p') ? JSON.parse(q.get('p')) : {} }] : [{ id: 'home', p: {} }];
    EM.st.state = s0;
    draw('none');
    EM.post({ type: 'ready' });
  };
})();
