/* EN.MATH L3 · studio: live preview with controls, screen gallery, 4-way compare, design system and inventory.
   The app runs in iframes (app.html) and is driven by postMessage {src:'studio', type:'set'|'go'|'state'}; it answers {src:'enmath', type:'ready'|'screen'|'st'}. */
(function () {
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const KEY = 'enmath-l3-studio';
  const DEVS = [{ k: '320', w: 320, h: 640 }, { k: '360', w: 360, h: 780 }, { k: '393', w: 393, h: 852 }, { k: '430', w: 430, h: 932 }];
  const S = Object.assign({ stage: 'g9', theme: 'light', lang: 'ar', fs: 1, motion: 'full', dev: '393', tab: 'preview', screen: 'splash', state: 'default', closed: {}, gsec: 'all', cmp: 'home', cstate: 'default' }, (() => { try { return JSON.parse(localStorage.getItem(KEY) || '{}'); } catch (e) { return {}; } })());
  const save = () => { try { localStorage.setItem(KEY, JSON.stringify(S)); } catch (e) { } };
  const dev = () => DEVS.find((d) => d.k === S.dev) || DEVS[2];

  const L = {
    ar: { studio: 'استوديو التصميم · المستوى 3', tPreview: 'المعاينة', tGallery: 'معرض الشاشات', tCompare: 'مقارنة رباعية', tSystem: 'نظام التصميم', tArt: 'الشخصيات والرسومات', tInventory: 'جرد الشاشات', cStage: 'المرحلة', g9: 'التاسع', bac: 'البكالوريا', cTheme: 'المظهر', light: 'فاتح', dark: 'داكن', cDevice: 'الجهاز', cText: 'النص', cMotion: 'الحركة', mFull: 'كاملة', mReduced: 'مخففة', search: 'ابحث عن شاشة…', iScreen: 'الشاشة الحالية', iSec: 'القسم', iSpec: 'المرجع', iStages: 'المراحل', iStates: 'الحالات', aBack: 'رجوع', aHome: 'الرئيسية', aReload: 'إعادة', aAlone: 'افتح وحدها', iFlows: 'جولات جاهزة', fPrev: 'السابق', fNext: 'التالي', iKeys: 'اختصارات', keys: '[ و ] للشاشة السابقة والتالية · Esc للرجوع داخل التطبيق', cScreen: 'الشاشة', cState: 'الحالة', cSync: 'مزامنة التنقل بين الأربع', csv: 'تصدير CSV', all: 'الكل', screens: 'شاشة', stateLbl: 'الحالة', kScreens: 'شاشة', kSecs: 'قسمًا', kStates: 'حالة مصممة', kTypes: 'نوع تمرين', kOnly: 'خاصة بمرحلة', thSec: 'القسم', thId: 'المعرّف', thName: 'الاسم', thStages: 'المراحل', thStates: 'الحالات', thSpec: 'المرجع', sheet: 'نافذة' },
    en: { studio: 'Design studio · Level 3', tPreview: 'Preview', tGallery: 'Screen gallery', tCompare: '4-way compare', tSystem: 'Design system', tArt: 'Characters & art', tInventory: 'Inventory', cStage: 'Stage', g9: 'Grade 9', bac: 'Baccalaureate', cTheme: 'Theme', light: 'Light', dark: 'Dark', cDevice: 'Device', cText: 'Text', cMotion: 'Motion', mFull: 'Full', mReduced: 'Reduced', search: 'Search screens…', iScreen: 'Current screen', iSec: 'Section', iSpec: 'Spec', iStages: 'Stages', iStates: 'States', aBack: 'Back', aHome: 'Home', aReload: 'Reload', aAlone: 'Open alone', iFlows: 'Guided flows', fPrev: 'Previous', fNext: 'Next', iKeys: 'Shortcuts', keys: '[ and ] for previous / next screen · Esc goes back inside the app', cScreen: 'Screen', cState: 'State', cSync: 'Sync navigation across all four', csv: 'Export CSV', all: 'All', screens: 'screens', stateLbl: 'State', kScreens: 'screens', kSecs: 'sections', kStates: 'designed states', kTypes: 'exercise types', kOnly: 'stage-only', thSec: 'Section', thId: 'Id', thName: 'Name', thStages: 'Stages', thStates: 'States', thSpec: 'Spec', sheet: 'sheet' },
  };
  const tr = (k) => L[S.lang][k] || k;
  const T = (o) => (o ? (S.lang === 'ar' ? o.ar : o.en || o.ar) : '');

  const FLOWS = [
    { ar: 'أول تشغيل', en: 'First run', steps: [['splash'], ['onboarding'], ['stage'], ['profile-new'], ['goal'], ['placement'], ['ready'], ['home']] },
    { ar: 'محطة كاملة', en: 'A full station', steps: [['home'], ['station', null, { id: 'g7' }], ['lesson'], ['station-summary']] },
    { ar: 'من الخطأ إلى الإصلاح', en: 'From mistake to fix', steps: [['ex-input', 'wrong'], ['mistakes'], ['mistake'], ['fix-round']] },
    { ar: 'امتحان البكالوريا', en: 'Baccalaureate exam', stage: 'bac', steps: [['home'], ['exams'], ['exam-intro'], ['exam'], ['exam', 'warn'], ['exam-report']] },
    { ar: 'الأدوات والحل', en: 'Tools and solving', steps: [['tools'], ['calc'], ['solver'], ['solution'], ['check-work']] },
    { ar: 'دراسة تابع', en: 'Function study', stage: 'bac', steps: [['graph-lab'], ['fn-study']] },
    { ar: 'الخطة والتركيز', en: 'Plan and focus', steps: [['plan'], ['focus'], ['focus-run'], ['focus-done']] },
    { ar: 'المكافآت', en: 'Rewards', steps: [['me'], ['achievements'], ['gems'], ['shop'], ['reward']] },
  ];

  /* ── frames ── */
  const frame = $('[data-frame]');
  const fw = () => frame.contentWindow;
  let REG = null; // { order, screens, SEC, STATES }
  const q = (o) => new URLSearchParams(Object.assign({ stage: S.stage, theme: S.theme, lang: S.lang, fs: S.fs, motion: S.motion }, o)).toString();
  const appUrl = (o) => 'app.html?' + q(o);
  const post = (w, m) => w && w.postMessage(Object.assign({ src: 'studio' }, m), '*');
  const avail = (id, st = S.stage) => REG && REG.screens[id] && REG.screens[id].stages.includes(st);

  function loadPreview() { frame.src = appUrl({ screen: S.screen, state: S.state, embed: '' }); }
  function go(id, state = 'default', p) {
    if (!REG || !REG.screens[id]) return;
    const def = REG.screens[id];
    if (!def.stages.includes(S.stage)) { S.stage = def.stages[0]; syncCtl(); post(fw(), { type: 'set', st: { stage: S.stage } }); }
    S.screen = id; S.state = state; save();
    post(fw(), { type: 'go', id, state, p, anim: 'tab' });
  }

  /* ── controls ── */
  function syncCtl() {
    document.documentElement.lang = S.lang; document.documentElement.dir = S.lang === 'ar' ? 'rtl' : 'ltr';
    document.documentElement.dataset.stStage = S.stage;
    $$('[data-ctl]').forEach((b) => b.setAttribute('aria-pressed', String(S[b.dataset.ctl]) === b.dataset.v));
    $$('[data-i18n]').forEach((el) => (el.textContent = tr(el.dataset.i18n)));
    $$('[data-i18n-ph]').forEach((el) => (el.placeholder = tr(el.dataset.i18nPh)));
    document.title = 'EN.MATH · ' + tr('studio');
  }
  $('[data-devs]').innerHTML = DEVS.map((d) => `<button data-ctl="dev" data-v="${d.k}" title="${d.w}×${d.h}">${d.w}</button>`).join('');
  document.addEventListener('click', (e) => {
    const b = e.target.closest('[data-ctl]'); if (!b) return;
    const k = b.dataset.ctl; let v = b.dataset.v; if (k === 'fs') v = +v;
    if (S[k] === v) return;
    S[k] = v; save(); syncCtl();
    if (k === 'dev') { fit(); fitCompare(); return; }
    const st = {}; st[k] = v;
    post(fw(), { type: 'set', st });
    if (k === 'lang') { buildList(); info(); buildFlows(); buildStates(); buildInventory(); buildCompareSel(); }
    if (k === 'stage') { buildList(); buildFlows(); }
    galleryDirty = true; if (S.tab === 'gallery') buildGallery();
    if (S.tab === 'compare') loadCompare();
    if (S.tab === 'system') postSys();
    if (S.tab === 'art') postArt();
  });

  /* ── phone fit ── */
  const area = $('[data-area]'), phone = $('[data-phone]');
  function fit() {
    const d = dev(); frame.style.width = d.w + 'px'; frame.style.height = d.h + 'px';
    const aw = area.clientWidth - 24, ah = area.clientHeight - 16;
    const s = Math.min(1, aw / (d.w + 22), ah / (d.h + 22));
    phone.style.transform = `translate(-50%, -50%) scale(${s})`;
    $('[data-nowsub]').textContent = `${S.screen} · ${d.w}×${d.h}${s < 1 ? ' · ' + Math.round(s * 100) + '%' : ''}`;
  }
  new ResizeObserver(fit).observe(area);

  /* ── screen list ── */
  function secs() { const out = {}; REG.order.forEach((id) => { const d = REG.screens[id]; (out[d.sec] = out[d.sec] || []).push(d); }); return out; }
  function buildList() {
    if (!REG) return;
    const qv = ($('[data-q]').value || '').trim().toLowerCase();
    const g = secs();
    $('[data-list]').innerHTML = Object.keys(REG.SEC).filter((k) => g[k]).map((k) => {
      const items = g[k].filter((d) => !qv || d.id.includes(qv) || (d.ar || '').includes(qv) || (d.en || '').toLowerCase().includes(qv));
      if (!items.length) return '';
      return `<div class="sc-sec${S.closed[k] && !qv ? ' closed' : ''}" data-sec="${k}"><button data-tog="${k}"><svg viewBox="0 0 24 24"><path d="M6 9l6 6 6-6"/></svg>${S.lang === 'ar' ? REG.SEC[k][0] : REG.SEC[k][1]}<span class="n">${items.length}</span></button><div class="sc-items">${items.map((d) => `<button class="sc-item" data-sc="${d.id}"${d.id === S.screen ? ' aria-current="true"' : ''}><span class="t">${T(d)}</span>${d.stages.length === 1 ? `<span class="b only">${d.stages[0] === 'bac' ? 'BAC' : 'G9'}</span>` : ''}${d.overlay ? `<span class="b">${tr('sheet')}</span>` : ''}</button>`).join('')}</div></div>`;
    }).join('');
  }
  $('[data-q]').addEventListener('input', buildList);
  $('[data-list]').addEventListener('click', (e) => {
    const tg = e.target.closest('[data-tog]'); if (tg) { S.closed[tg.dataset.tog] = !S.closed[tg.dataset.tog]; save(); buildList(); return; }
    const it = e.target.closest('[data-sc]'); if (it) { go(it.dataset.sc); $('[data-side]').classList.remove('open'); }
  });
  function seq() { return REG.order.filter((id) => avail(id)); }
  function step(dir) { const s = seq(); const i = s.indexOf(S.screen); go(s[(i + dir + s.length) % s.length]); }

  /* ── info + states ── */
  function info() {
    if (!REG) return; const d = REG.screens[S.screen]; if (!d) return;
    $('[data-now]').textContent = T(d);
    $('[data-iname]').textContent = T(d);
    $('[data-iid]').textContent = d.id;
    $('[data-isec]').textContent = S.lang === 'ar' ? REG.SEC[d.sec][0] : REG.SEC[d.sec][1];
    $('[data-ispec]').textContent = d.spec || '—';
    $('[data-istages]').textContent = d.stages.map((s) => tr(s)).join(' · ');
    $('[data-istatesn]').textContent = d.states.length;
    $('[data-alone]').href = 'peek.html?' + q({ screen: d.id, state: S.state, w: dev().w, h: dev().h });
    fit();
    $$('.sc-item').forEach((b) => b.toggleAttribute('aria-current', b.dataset.sc === S.screen));
    const cur = $('.sc-item[aria-current]'); cur && cur.scrollIntoView({ block: 'nearest' });
  }
  function buildStates() {
    if (!REG) return; const d = REG.screens[S.screen]; const box = $('[data-states]');
    if (!d || d.states.length < 2) { box.innerHTML = ''; return; }
    box.innerHTML = `<span class="lbl">${tr('stateLbl')}</span>` + d.states.map((s) => `<button data-st="${s}" aria-pressed="${s === S.state}">${(REG.STATES[s] || [s, s])[S.lang === 'ar' ? 0 : 1]}</button>`).join('');
  }
  $('[data-states]').addEventListener('click', (e) => { const b = e.target.closest('[data-st]'); if (!b) return; S.state = b.dataset.st; save(); post(fw(), { type: 'state', state: S.state }); buildStates(); });

  /* ── flows ── */
  let flow = null, fpos = 0;
  function buildFlows() {
    $('[data-flows]').innerHTML = FLOWS.map((f, i) => `<button data-flow="${i}" aria-pressed="${flow === i}"><span class="n">${f.steps.length}</span><span><b>${T(f)}</b><small>${f.steps.map((s) => s[0]).slice(0, 4).join(' → ')}${f.steps.length > 4 ? ' …' : ''}</small></span></button>`).join('');
  }
  function runFlow() {
    const f = FLOWS[flow]; const [id, state, p] = f.steps[fpos];
    if (f.stage && S.stage !== f.stage) { S.stage = f.stage; syncCtl(); post(fw(), { type: 'set', st: { stage: S.stage } }); buildList(); }
    go(id, state || 'default', p);
    $('[data-flowstep]').hidden = false; $('[data-flowpos]').textContent = `${fpos + 1} / ${f.steps.length}`;
    buildFlows();
  }
  $('[data-flows]').addEventListener('click', (e) => { const b = e.target.closest('[data-flow]'); if (!b) return; flow = +b.dataset.flow; fpos = 0; runFlow(); });

  /* ── actions ── */
  document.addEventListener('click', (e) => {
    const b = e.target.closest('[data-act]'); if (!b || b.closest('iframe')) return;
    const a = b.dataset.act;
    if (a === 'prev') step(-1);
    if (a === 'next') step(1);
    if (a === 'back') { try { fw().EM.back(); } catch (x) { } }
    if (a === 'home') go('home');
    if (a === 'reload') loadPreview();
    if (a === 'side') $('[data-side]').classList.toggle('open');
    if (a === 'fnext' && flow != null) { fpos = Math.min(FLOWS[flow].steps.length - 1, fpos + 1); runFlow(); }
    if (a === 'fprev' && flow != null) { fpos = Math.max(0, fpos - 1); runFlow(); }
    if (a === 'csv') exportCsv();
  });
  document.addEventListener('keydown', (e) => {
    if (e.target.matches('input, select')) return;
    if (e.key === '[') step(-1); if (e.key === ']') step(1);
    if (e.key === 'Escape') { try { fw().EM.back(); } catch (x) { } }
  });

  /* ── messages from frames ── */
  window.addEventListener('message', (e) => {
    const m = e.data || {}; if (m.src !== 'enmath') return;
    if (e.source === fw()) {
      if (m.type === 'ready' && !REG) {
        const EM = fw().EM; REG = { order: EM.order.slice(), screens: EM.screens, SEC: EM.SEC, STATES: EM.STATES };
        buildList(); buildFlows(); buildCompareSel(); buildInventory(); info(); buildStates(); if (S.tab === 'gallery') buildGallery(); if (S.tab === 'compare') loadCompare();
      }
      if (m.type === 'screen' && m.id) { S.screen = m.id; S.state = m.state || 'default'; save(); info(); buildStates(); }
      if (m.type === 'st' && m.st) { let ch = false; ['stage', 'theme', 'lang', 'fs', 'motion'].forEach((k) => { if (m.st[k] != null && S[k] !== m.st[k]) { S[k] = m.st[k]; ch = true; } }); if (ch) { save(); syncCtl(); buildList(); info(); buildFlows(); galleryDirty = true; } }
      return;
    }
    const ci = cFrames.findIndex((f) => f.contentWindow === e.source);
    if (ci >= 0 && m.type === 'screen' && $('[data-csync]').checked && m.id && m.id !== S.cmp) {
      S.cmp = m.id; S.cstate = m.state || 'default'; save(); $('[data-csel]').value = S.cmp; buildCstate();
      cFrames.forEach((f, i) => { if (i !== ci) post(f.contentWindow, { type: 'go', id: S.cmp, state: S.cstate, anim: 'none' }); });
    }
  });

  /* ── tabs ── */
  function setTab(k) {
    S.tab = k; save();
    $$('.tabs [data-tab]').forEach((b) => b.setAttribute('aria-selected', b.dataset.tab === k));
    $$('[data-view]').forEach((v) => (v.hidden = v.dataset.view !== k));
    if (k === 'preview') fit();
    if (k === 'gallery' && (galleryDirty || !$('[data-gallery]').children.length)) buildGallery();
    if (k === 'compare') loadCompare();
    if (k === 'system') { const sf = $('[data-sysframe]'); if (!sf.src) sf.src = 'system.html?' + q({}); else postSys(); }
    if (k === 'art') { const af = $('[data-artframe]'); if (!af.src) af.src = 'art.html?' + q({}); else postArt(); }
  }
  $('.tabs').addEventListener('click', (e) => { const b = e.target.closest('[data-tab]'); if (b) setTab(b.dataset.tab); });
  const postSys = () => post($('[data-sysframe]').contentWindow, { type: 'set', st: { stage: S.stage, theme: S.theme, lang: S.lang } });
  const postArt = () => post($('[data-artframe]').contentWindow, { type: 'set', st: { stage: S.stage, theme: S.theme, lang: S.lang } });

  /* ── gallery (lazy live thumbnails) ── */
  let galleryDirty = true, io = null, queue = [], loading = 0;
  function pump() {
    while (loading < 4 && queue.length) {
      const th = queue.shift(); if (th.dataset.loaded) continue; th.dataset.loaded = '1'; loading++;
      const f = document.createElement('iframe'); f.loading = 'eager'; f.tabIndex = -1; f.setAttribute('aria-hidden', 'true');
      f.src = appUrl({ screen: th.dataset.id, embed: '', static: '' }); f.style.transform = `scale(${th.clientWidth / 393})`;
      f.onload = () => { loading--; setTimeout(() => th.querySelector('.ph')?.remove(), 150); pump(); };
      th.appendChild(f);
    }
  }
  function buildGallery() {
    if (!REG) return; galleryDirty = false;
    const g = secs(); const keys = Object.keys(REG.SEC).filter((k) => g[k]);
    $('[data-gchips]').innerHTML = [`<button data-gs="all" aria-pressed="${S.gsec === 'all'}">${tr('all')}</button>`, ...keys.map((k) => `<button data-gs="${k}" aria-pressed="${S.gsec === k}">${S.lang === 'ar' ? REG.SEC[k][0] : REG.SEC[k][1]}</button>`)].join('');
    let n = 0;
    $('[data-gallery]').innerHTML = keys.filter((k) => S.gsec === 'all' || S.gsec === k).map((k) => {
      const items = g[k].filter((d) => d.stages.includes(S.stage)); n += items.length; if (!items.length) return '';
      return `<section class="g-sec"><h3>${S.lang === 'ar' ? REG.SEC[k][0] : REG.SEC[k][1]}<small>${items.length}</small></h3><div class="g-grid">${items.map((d) => `<button class="g-card" data-gid="${d.id}"><span class="g-thumb" data-id="${d.id}"><span class="ph">${d.id}</span></span><b>${T(d)}</b><small><span>${d.id}</span>${d.states.length > 1 ? `<span>· ${d.states.length} ${S.lang === 'ar' ? 'حالات' : 'states'}</span>` : ''}</small></button>`).join('')}</div></section>`;
    }).join('');
    $('[data-gcount]').textContent = `${n} ${tr('screens')}`;
    queue = []; loading = 0; io && io.disconnect();
    io = new IntersectionObserver((ents) => { ents.forEach((en) => { if (en.isIntersecting) { queue.push(en.target); io.unobserve(en.target); } }); pump(); }, { root: $('[data-gallery]'), rootMargin: '300px' });
    $$('.g-thumb').forEach((th) => io.observe(th));
  }
  $('[data-gchips]').addEventListener('click', (e) => { const b = e.target.closest('[data-gs]'); if (!b) return; S.gsec = b.dataset.gs; save(); buildGallery(); });
  $('[data-gallery]').addEventListener('click', (e) => { const c = e.target.closest('[data-gid]'); if (!c) return; setTab('preview'); go(c.dataset.gid); });
  new ResizeObserver(() => $$('.g-thumb iframe').forEach((f) => (f.style.transform = `scale(${f.parentNode.clientWidth / 393})`))).observe($('[data-gallery]'));

  /* ── compare ── */
  const VARS = [{ stage: 'g9', theme: 'light', c: '#0B7A66' }, { stage: 'g9', theme: 'dark', c: '#52D1B3' }, { stage: 'bac', theme: 'light', c: '#3443A6' }, { stage: 'bac', theme: 'dark', c: '#A5AFFF' }];
  let cFrames = [];
  function buildCompareSel() {
    if (!REG) return;
    const g = secs();
    $('[data-csel]').innerHTML = Object.keys(REG.SEC).filter((k) => g[k]).map((k) => `<optgroup label="${S.lang === 'ar' ? REG.SEC[k][0] : REG.SEC[k][1]}">${g[k].map((d) => `<option value="${d.id}"${d.id === S.cmp ? ' selected' : ''}>${T(d)}</option>`).join('')}</optgroup>`).join('');
    buildCstate();
  }
  function buildCstate() { const d = REG && REG.screens[S.cmp]; if (!d) return; if (!d.states.includes(S.cstate)) S.cstate = 'default'; $('[data-cstate]').innerHTML = d.states.map((s) => `<option value="${s}"${s === S.cstate ? ' selected' : ''}>${(REG.STATES[s] || [s, s])[S.lang === 'ar' ? 0 : 1]}</option>`).join(''); }
  function loadCompare() {
    if (!REG) return; const d = dev();
    $('[data-cgrid]').innerHTML = VARS.map((v, i) => `<div class="c-cell"><div class="lab"><i style="background:${v.c}"></i>${tr(v.stage)} · ${tr(v.theme)}</div><div class="fr"><div><iframe data-ci="${i}" title="${v.stage} ${v.theme}" style="width:${d.w}px;height:${d.h}px"></iframe></div></div></div>`).join('');
    cFrames = $$('[data-ci]');
    cFrames.forEach((f, i) => (f.src = 'app.html?' + new URLSearchParams({ stage: VARS[i].stage, theme: VARS[i].theme, lang: S.lang, fs: S.fs, motion: S.motion, screen: S.cmp, state: S.cstate, embed: '' })));
    fitCompare();
  }
  function fitCompare() {
    const d = dev();
    $$('.c-cell .fr').forEach((fr) => { const box = fr.firstElementChild; if (!box) return; box.firstElementChild.style.width = d.w + 'px'; box.firstElementChild.style.height = d.h + 'px'; const s = Math.min(fr.clientWidth / d.w, fr.clientHeight / d.h, 1); box.style.transform = `translateX(-50%) scale(${s})`; });
  }
  new ResizeObserver(fitCompare).observe($('[data-cgrid]'));
  $('[data-csel]').addEventListener('change', (e) => { S.cmp = e.target.value; S.cstate = 'default'; save(); buildCstate(); loadCompare(); });
  $('[data-cstate]').addEventListener('change', (e) => { S.cstate = e.target.value; save(); cFrames.forEach((f) => post(f.contentWindow, { type: 'go', id: S.cmp, state: S.cstate, anim: 'none' })); });

  /* ── inventory ── */
  function rows() { return REG.order.map((id, i) => { const d = REG.screens[id]; return { n: i + 1, sec: REG.SEC[d.sec], id, ar: d.ar, en: d.en, stages: d.stages, states: d.states, spec: d.spec || '' }; }); }
  function buildInventory() {
    if (!REG) return;
    const R = rows();
    const combos = R.reduce((a, r) => a + r.states.length * r.stages.length, 0);
    $('[data-kpis]').innerHTML = [[R.length, tr('kScreens')], [Object.keys(secs()).length, tr('kSecs')], [combos, tr('kStates')], [R.filter((r) => r.stages.length === 1).length, tr('kOnly')], [18, tr('kTypes')]].map(([v, l]) => `<div><b>${v}</b><small>${l}</small></div>`).join('');
    $('[data-inv]').innerHTML = `<thead><tr><th>#</th><th>${tr('thSec')}</th><th>${tr('thId')}</th><th>${tr('thName')}</th><th>${tr('thStages')}</th><th>${tr('thStates')}</th><th>${tr('thSpec')}</th></tr></thead><tbody>${R.map((r) => `<tr data-row="${r.id}"><td>${r.n}</td><td>${S.lang === 'ar' ? r.sec[0] : r.sec[1]}</td><td class="id">${r.id}</td><td>${S.lang === 'ar' ? r.ar : r.en}</td><td>${r.stages.map((s) => `<span class="tg">${s === 'bac' ? 'BAC' : 'G9'}</span>`).join('')}</td><td>${r.states.map((s) => `<span class="tg">${s}</span>`).join('')}</td><td class="id">${r.spec}</td></tr>`).join('')}</tbody>`;
  }
  $('[data-inv]').addEventListener('click', (e) => { const r = e.target.closest('[data-row]'); if (!r) return; setTab('preview'); go(r.dataset.row); });
  function exportCsv() {
    const esc = (v) => `"${String(v).replace(/"/g, '""')}"`;
    const lines = [['#', 'section', 'id', 'name_ar', 'name_en', 'stages', 'states', 'spec'].join(',')].concat(rows().map((r) => [r.n, r.sec[1], r.id, r.ar, r.en, r.stages.join(' '), r.states.join(' '), r.spec].map(esc).join(',')));
    const blob = new Blob(['﻿' + lines.join('\n')], { type: 'text/csv;charset=utf-8' });
    const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'enmath-l3-screens.csv'; a.click(); setTimeout(() => URL.revokeObjectURL(a.href), 1000);
  }

  /* ── boot ── */
  syncCtl(); loadPreview(); setTab(S.tab);
})();
