/* EN.MATH L3 · Home: G9 path ("مختبر الاكتشاف") and BAC readiness ("غرفة الاستعداد"), station sheet, units sheet,
   path as list, daily tasks, the skill mosaic and skill detail. SCR-HOME-01..07, PRG-03. */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;

  EM.css(`
  .home-head { display:flex; align-items:center; gap:var(--s3); padding: calc(var(--inset-top) + 10px) var(--gutter) var(--s3); }
  .home-head .hi { flex:1; min-width:0; }
  .home-head .hi small { display:block; color:var(--ink-2); font-size:var(--t-label-s); font-weight:500; }
  .home-head .hi b { display:block; font: 600 var(--t-h2)/1.25 var(--f-display); }
  .unit-pill { display:inline-flex; align-items:center; gap:var(--s2); min-height:44px; padding:0 14px 0 8px; border-radius:var(--r-full); background:var(--surface); border:1px solid var(--line); font-weight:600; font-size:var(--t-label-s); max-width:100%; }
  [dir=rtl] .unit-pill { padding:0 8px 0 14px; }
  .unit-pill .n { width:28px; height:28px; border-radius:50%; background:var(--pri-cont); color:var(--on-pri-cont); display:grid; place-items:center; font:700 12px var(--f-latin); flex:none; }
  .unit-pill span.t { white-space:nowrap; overflow:hidden; text-overflow:ellipsis; }
  .daily { margin: var(--s4) var(--gutter) 0; display:flex; gap:var(--s3); align-items:center; padding: var(--s3) var(--s4); border-radius:var(--r-md); background:var(--surface); border:1px solid var(--line); width:calc(100% - 2*var(--gutter)); text-align:start; }
  .daily .qs { display:flex; gap:6px; margin-top:6px; }
  .daily .qs i { height:6px; flex:1; border-radius:3px; background:var(--surface-3); }
  .daily .qs i.on { background:var(--acc); }
  .pn { position:relative; height:104px; z-index:2; }
  .pn.cur { height:136px; }
  .pn-t { position:absolute; top:50%; left:var(--x); transform:translate(-50%,-50%); }
  .pn-l { position:absolute; top:50%; transform:translateY(-50%); }
  .pn-l.r { left:calc(var(--x) + var(--half) + 14px); right:14px; text-align:left; }
  .pn-l.l { right:calc(100% - var(--x) + var(--half) + 14px); left:14px; text-align:right; }
  .pn-l b { display:block; font:600 var(--t-body-s)/1.35 var(--f-body); }
  .pn-l small { display:block; color:var(--ink-3); font-size:var(--t-micro); font-weight:500; margin-top:2px; }
  .pn.locked .pn-l b { color:var(--ink-2); font-weight:500; }
  .pn.cur .pn-l b { font-size:var(--t-body); }
  .pn-cmp { position:absolute; top:50%; transform:translateY(-62%); width:58px; pointer-events:none; }
  .pn-cmp.r { left:calc(var(--x) + var(--half) + 8px); } .pn-cmp.l { right:calc(100% - var(--x) + var(--half) + 8px); }
  .pn .tile { cursor:pointer; }
  .pn button.tile:active { transform:scale(.93); }
  .pn button.tile { transition: transform var(--d-sm) var(--e-spring); }
  .here { position:absolute; bottom:-6px; left:50%; transform:translateX(-50%); background:var(--ink); color:var(--ink-inv); font:600 11px/1 var(--f-body); padding:5px 8px; border-radius:8px; white-space:nowrap; z-index:3; }
  .jump { position:absolute; inset-inline-start: var(--gutter); bottom: calc(var(--inset-bottom) + 78px); z-index:7; height:44px; padding:0 14px; border-radius:22px; background:var(--surface); border:1px solid var(--line); box-shadow:var(--e2); display:none; align-items:center; gap:6px; font-weight:600; font-size:var(--t-label-s); }
  .jump.show { display:flex; animation: fade-up var(--d-md) var(--e-dec) both; }
  .ready-hero { margin: 0 var(--gutter); border-radius:var(--r-lg); background:var(--surface); border:1px solid var(--line); padding:var(--s5); display:flex; gap:var(--s4); align-items:center; }
  .ready-hero .cd { flex:1; min-width:0; padding-inline-start: var(--s4); border-inline-start:1px solid var(--line); }
  .ready-hero .cd b { display:block; font:600 var(--t-display)/1 var(--f-display); font-variant-numeric:tabular-nums; }
  .next.bac { background: var(--pri); }
  .quick3 { display:grid; grid-template-columns:repeat(3,1fr); gap:var(--s2); padding:0 var(--gutter); }
  .quick3 button { background:var(--surface); border:1px solid var(--line); border-radius:var(--r-md); padding:var(--s3); display:flex; flex-direction:column; gap:6px; align-items:flex-start; text-align:start; min-height:96px; transition: transform var(--d-sm) var(--e-std); }
  .quick3 button:active { transform:scale(.97); }
  .quick3 b { font:600 var(--t-h2)/1 var(--f-display); font-variant-numeric:tabular-nums; }
  .quick3 small { font-size:var(--t-micro); color:var(--ink-2); font-weight:500; line-height:1.3; }
  .loop { display:flex; flex-wrap:wrap; gap:6px; align-items:center; }
  .loop span { font-size:var(--t-micro); font-weight:600; color:var(--ink-2); background:var(--surface-2); border-radius:8px; padding:5px 8px; }
  .loop i { width:10px; height:1.5px; background:var(--line-2); }
  .st-head { display:flex; gap:var(--s4); align-items:center; }
  .mos-unit { display:grid; grid-template-columns: 1fr; gap: var(--s2); }
  .mos-row { display:flex; align-items:center; gap:var(--s3); }
  .mos-row .mosaic { grid-template-columns: repeat(8, 1fr); flex:1; }
  .mos-row .nm { width:92px; font-size:var(--t-label-s); font-weight:600; line-height:1.3; flex:none; }
  [data-fs-large] .mos-row { flex-direction:column; align-items:stretch; } [data-fs-large] .mos-row .nm { width:auto; }
  .wk { display:grid; grid-template-columns:repeat(7,1fr); gap:6px; }
  .wk div { display:flex; flex-direction:column; align-items:center; gap:4px; font-size:var(--t-micro); color:var(--ink-3); font-weight:600; }
  .wk i { width:30px; height:30px; border-radius:50%; display:grid; place-items:center; background:var(--surface-2); color:var(--ink-3); }
  .wk i.on { background:var(--acc); color:var(--on-acc); } .wk i.today { box-shadow: 0 0 0 2px var(--ink); } .wk i.rest { background:transparent; border:1.5px dashed var(--line-2); }
  .prio { display:flex; gap:var(--s3); align-items:flex-start; }
  `);

  /* ── shared station logic ── */
  const allStations = (stage) => D().path[stage].sections.flatMap((s, si) => s.stations.map((x) => Object.assign({ sec: s, si }, x)));
  EM.findStation = (id) => { for (const st of ['g9', 'bac']) { const f = allStations(st).find((s) => s.id === id); if (f) return f; } return null; };
  /** where a station leads (screen id + params) */
  EM.stationTarget = (s) => {
    if (s.state === 'LOCKED') return { go: 'station', p: { id: s.id } };
    switch (s.kind) {
      case 'QUIZ': return { go: 'quiz-start', p: { sid: s.id } };
      case 'UNIT_TEST': return { go: 'unit-test', p: { sid: s.id } };
      case 'GAME': return { go: 'game-intro', p: { g: s.game } };
      case 'MILESTONE': return { go: 'reward', p: { kind: 'milestone' } };
      case 'REVIEW': return { go: 'smart-review', p: {} };
      case 'FIX': return { go: 'fix-round', p: { sid: s.id } };
      default: return { go: 'lesson', p: { sid: s.id } };
    }
  };
  const curStation = () => allStations(EM.st.stage).find((s) => s.state === 'CURRENT');
  const greet = () => t('مساء الخير', 'Good evening');

  /* ── the path ── */
  function pathHTML(stage) {
    const sign = EM.st.lang === 'ar' ? -1 : 1;
    let i = 0; let html = '';
    const pres = EM.st.presence[stage];
    D().path[stage].sections.forEach((sec, si) => {
      const done = sec.stations.filter((s) => ['COMPLETED', 'MASTERED'].includes(s.state)).length;
      const allDone = done === sec.stations.length;
      html += `<div class="path-sec${allDone ? ' done' : ''}"><span class="bdg"><span class="mos">${sec.stations.map((s) => `<i class="${s.state === 'MASTERED' ? 'gold' : ['COMPLETED'].includes(s.state) ? 'on' : ''}"></i>`).join('')}</span><span class="t-label-s" style="font-weight:600">${T(sec)}</span></span><span class="c3 t-micro num">${done}/${sec.stations.length}</span></div>`;
      sec.stations.forEach((s) => {
        const o = Math.sin(i * 0.95 + 0.4) * 0.6; const x = 50 + sign * o * 30; const leftHalf = x < 50;
        const cur = s.state === 'CURRENT';
        const half = cur ? 42 : 32;
        const tgt = EM.stationTarget(s);
        const go = s.state === 'LOCKED' || !cur ? `data-open="station" data-p='${JSON.stringify({ id: s.id })}'` : `data-go="${tgt.go}" data-p='${JSON.stringify(tgt.p)}'`;
        const sub = s.state === 'LOCKED' ? T(D().kinds[s.kind]) : s.score ? `${T(D().kinds[s.kind])} · <span class="num">${s.score}</span>` : s.state === 'REVIEW_DUE' ? t('حان وقت المراجعة', 'Review due') : `${T(D().kinds[s.kind])}${s.min ? ` · ${n(s.min)} ${t('د', 'min')}` : ''}`;
        html += `<div class="pn${cur ? ' cur' : ''}${s.state === 'LOCKED' ? ' locked' : ''}" style="--x:${x}%;--half:${half}px" data-sid="${s.id}">
          <div class="pn-t">${ui.tile(s.state, s.kind, { tag: 'button', progress: s.progress, attrs: ` ${go} aria-label="${EM.esc(T(s))} · ${EM.esc(T(D().stateNames[s.state]))}"` })}${cur ? `<span class="here">${t('أنت هنا', 'You are here')}</span>` : ''}</div>
          <div class="pn-l ${leftHalf ? 'r' : 'l'}"><b>${T(s)}</b><small>${sub}</small></div>
          ${cur && pres === 'full' ? `<div class="pn-cmp ${leftHalf ? 'l' : 'r'}">${ui.cmp('wave', { size: 58 })}</div>` : ''}
        </div>`;
        i++;
      });
    });
    return `<div class="path hide-lg" id="path"><svg class="path-svg" aria-hidden="true"></svg>${html}</div>${pathListHTML(stage, 'show-lg')}`;
  }
  function pathListHTML(stage, cls = '') {
    return `<div class="${cls}">${D().path[stage].sections.map((sec) => `${ui.sec(T(sec))}${ui.list(sec.stations.map((s) => { const tg = EM.stationTarget(s); return ui.li({ lead: ui.tile(s.state, s.kind, {}), title: T(s), sub: `${T(D().kinds[s.kind])} · ${T(D().stateNames[s.state])}${s.score ? ` · <span class="num">${s.score}</span>` : ''}`, open: s.state === 'CURRENT' ? null : 'station', go: s.state === 'CURRENT' ? tg.go : null, p: s.state === 'CURRENT' ? tg.p : { id: s.id }, cls: 'path-list' }); }), 'path-list')}`).join('')}</div>`;
  }
  function drawPath(root) {
    const path = root.querySelector('#path'); if (!path || !path.offsetParent) return;
    const svg = path.querySelector('.path-svg'); const box = path.getBoundingClientRect();
    const pts = [...path.querySelectorAll('.pn')].map((pn) => { const r = pn.querySelector('.tile').getBoundingClientRect(); return { x: r.left + r.width / 2 - box.left, y: r.top + r.height / 2 - box.top, st: pn.classList.contains('cur') ? 'cur' : pn.classList.contains('locked') ? 'lock' : '' }; });
    if (pts.length < 2) return;
    const curI = pts.findIndex((p) => p.st === 'cur');
    const seg = (a, b) => { const dy = (b.y - a.y) / 2; return `C${a.x} ${a.y + dy} ${b.x} ${b.y - dy} ${b.x} ${b.y}`; };
    let d1 = `M${pts[0].x} ${pts[0].y}`, d2 = '';
    pts.forEach((p, k) => { if (!k) return; if (k <= curI) d1 += seg(pts[k - 1], p); else { if (!d2) d2 = `M${pts[k - 1].x} ${pts[k - 1].y}`; d2 += seg(pts[k - 1], p); } });
    svg.setAttribute('viewBox', `0 0 ${box.width} ${box.height}`);
    svg.innerHTML = `<path d="${d2}" class="todo"/><path d="${d1}" class="done"/>`;
  }
  function mountPath(root) {
    const go = () => drawPath(root);
    requestAnimationFrame(go); setTimeout(go, 120); setTimeout(go, 600);
    const ro = new ResizeObserver(go); const p = root.querySelector('#path'); p && ro.observe(p);
    // "back to today" pill when the current station scrolls out of view
    const body = root.querySelector('.scr-body'), cur = root.querySelector('.pn.cur'), jump = root.querySelector('.jump');
    let onScroll = null;
    if (body && cur && jump) {
      onScroll = () => { const r = cur.getBoundingClientRect(), b = body.getBoundingClientRect(); jump.classList.toggle('show', r.bottom < b.top || r.top > b.bottom); };
      body.addEventListener('scroll', onScroll, { passive: true });
      jump.onclick = () => cur.scrollIntoView({ behavior: EM.st.motion === 'reduced' ? 'auto' : 'smooth', block: 'center' });
    }
    return () => ro.disconnect();
  }

  /* ════════ HOME ════════ */
  EM.reg({
    id: 'home', sec: 'home', ar: 'الرئيسية', en: 'Home', tab: 'home', nav: true, spec: 'SCR-HOME-01 · HOME-02',
    states: ['default', 'loading', 'error'],
    render(p, c) {
      if (c.state === 'loading') return `<div class="top-space"></div><div class="scr-body">${ui.skel('home')}</div>`;
      if (c.state === 'error') return `<div class="top-space"></div><div class="scr-body">${ui.error({ title: t('تعذّر تحميل مسارك', 'Your path could not load'), body: t('تقدّمك محفوظ على الجهاز ولم يتغير. أعد المحاولة، أو افتح المنهج مباشرة.', 'Your progress is saved on this device. Try again, or open the curriculum directly.'), btn2: { label: t('افتح المنهج', 'Open curriculum'), tab: 'learn' } })}</div>`;
      return EM.isBac() ? homeBac(p) : homeG9(p);
    },
    mount(root) { return mountPath(root); },
    acts: {
      view(el) { EM.st.homeView = el.dataset.v; EM.refresh(); },
    },
  });

  function homeG9() {
    const me = EM.me(), s = curStation(), tg = EM.stationTarget(s);
    const q = D().quests.g9; const qd = q.filter((x) => x.done >= x.of).length;
    return `<div class="home-head">
        <div class="hi"><small>${greet()}</small><b>${T(me.name)}</b></div>
        ${ui.counter('streak', me.streak, { go: 'streak', label: t('السلسلة: 5 أيام', 'Streak: 5 days') })}
        ${ui.counter('gem', EM.st.gems.g9, { go: 'gems', label: t('الجواهر', 'Gems') })}
      </div>
      <div class="scr-body" style="padding-top:0">
        <div class="pad row" style="margin-bottom:var(--s4)"><button class="unit-pill" data-open="units"><span class="n">1</span><span class="t">${T(D().path.g9.unit)}</span>${ic('chevD', 's18')}</button><span class="grow"></span>${ui.ibtn('tasks', { go: 'path-list', label: t('المسار كقائمة', 'Path as a list') })}</div>
        <section class="next" style="--pattern:${PATTERN}">
          <div class="overline">${t('تابع من حيث توقفت', 'Pick up where you left off')}</div>
          <h2>${T(s)}</h2>
          <p>${t('بحث', 'Lesson')}: ${T(s.sec)}</p>
          <div class="meta"><span>${ic('clock', 's16')}${n(s.min)} ${t('دقائق', 'min')}</span><span>${ic('star', 's16')}${EM.sgn(10, ' XP')}</span><span>${ic('gem', 's16')}${EM.sgn(10)}</span></div>
          <div class="row mt4" style="gap:var(--s3)">${ui.btn(t('تابع', 'Continue'), { go: tg.go, p: tg.p, icon: 'play', size: 'lg' })}<div class="grow">${ui.bar(s.progress, 'thin')}<div class="t-micro mt1" style="opacity:.8">${pct(Math.round(s.progress * 100))} ${t('من المحطة', 'of the station')}</div></div></div>
          ${EM.st.presence.g9 === 'full' ? `<div class="cmp-peek">${ui.cmp('idle', { size: 70 })}</div>` : ''}
        </section>
        <button class="daily" data-go="tasks">
          ${ui.ring(me.dailyDone / me.dailyGoal, { size: 46, sw: 5, cls: 'acc', inner: `<b class="num" style="font-size:13px">${me.dailyDone}/${me.dailyGoal}</b>` })}
          <span class="grow"><b class="t-label">${t('مهام اليوم', "Today's quests")}</b><span class="t-micro c2" style="display:block">${t(`أنجزت ${qd} من 3 · السلسلة تبقى بمحطة واحدة`, `${qd} of 3 done · one station keeps the streak`)}</span><span class="qs">${q.map((x) => `<i class="${x.done >= x.of ? 'on' : ''}"></i>`).join('')}</span></span>
          ${ic('chevF', 's20 c3')}
        </button>
        ${pathHTML('g9')}
      </div>
      <button class="jump" aria-label="${t('عُد إلى محطتك', 'Back to your station')}">${ic('target', 's18')}${t('محطتي', 'My station')}</button>`;
  }

  function homeBac() {
    const me = EM.me(), s = curStation(), tg = EM.stationTarget(s);
    const view = EM.st.homeView || 'path';
    let body = '';
    if (view === 'path') body = pathHTML('bac');
    if (view === 'map') body = `<div class="pad mt4">${prioCard()}</div>${mosaicHTML('bac', true)}<div class="pad mt4">${ui.btn(t('خريطة المهارات كاملة', 'Full skill map'), { kind: 'out', block: true, go: 'skillmap', icon: 'mosaic' })}</div>`;
    if (view === 'plan') body = planMini();
    return `<div class="home-head">
        <div class="hi"><small>${greet()}</small><b>${T(me.name)}</b></div>
        ${ui.counter('rhythm', `${me.rhythm[0]}/${me.rhythm[1]}`, { go: 'streak', label: t('الإيقاع الأسبوعي', 'Weekly rhythm') })}
        ${ui.counter('gem', EM.st.gems.bac, { go: 'gems', label: t('الجواهر', 'Gems') })}
      </div>
      <div class="scr-body" style="padding-top:0">
        <section class="ready-hero" aria-label="${t('الجاهزية', 'Readiness')}">
          <button data-open="readiness-info" style="display:contents">${ui.ring(me.readiness / 100, { size: 92, sw: 8, inner: `<b class="disp" style="font-size:24px">${me.readiness}<small style="font-size:13px">%</small></b>` })}</button>
          <div class="cd">
            <span class="overline">${t('على الامتحان', 'Until the exam')}</span>
            <b>${n(me.examDays)}</b>
            <span class="t-label-s c2">${t('يومًا · ', 'days · ')}${T(me.examDate)}</span>
            <div class="row gap2 mt2"><span class="tag ok">${ic('trendup')}${EM.sgn(me.readinessDelta, '%')} ${t('هذا الأسبوع', 'this week')}</span><button class="ibtn" style="width:36px;height:36px" data-open="readiness-info" aria-label="${t('كيف تُحسب الجاهزية؟', 'How is readiness computed?')}">${ic('info', 's18 c3')}</button></div>
          </div>
        </section>
        <section class="next bac mt4" style="--pattern:${PATTERN}">
          <div class="overline">${t('الخطوة التالية', 'Next step')}</div>
          <h2>${T(s)}</h2>
          <p>${T(s.sec)}</p>
          <div class="meta"><span>${ic('clock', 's16')}${n(s.min)} ${t('دقائق', 'min')}</span><span>${ic('trendup', 's16')}${EM.sgn(s.gain, '%')} ${t('جاهزية', 'readiness')}</span></div>
          <div class="row mt4">${ui.btn(t('ابدأ', 'Start'), { go: tg.go, p: tg.p, icon: 'play', size: 'lg' })}</div>
          ${EM.st.presence.bac !== 'hidden' ? `<div class="cmp-peek" style="width:52px">${ui.cmp('idle', { size: 52, force: EM.st.presence.bac === 'quiet' })}</div>` : ''}
        </section>
        <div class="quick3 mt4">
          <button data-go="exams"><span class="cp">${ic('timer')}</span><b>${n(2)}</b><small>${t('امتحانان تجريبيان · آخر علامة 141', '2 mock exams · last 141')}</small></button>
          <button data-go="smart-review"><span class="cacc">${ic('spark')}</span><b>${n(12)}</b><small>${t('مراجعة مستحقة اليوم', 'reviews due today')}</small></button>
          <button data-go="mistakes"><span class="cbad">${ic('notebook')}</span><b>${n(3)}</b><small>${t('أخطاء لم تُصلح', 'unfixed mistakes')}</small></button>
        </div>
        <div class="pad mt6">${ui.seg([{ k: 'path', label: t('المسار', 'Path') }, { k: 'map', label: t('الخريطة', 'Map') }, { k: 'plan', label: t('الخطة', 'Plan') }], view, 'view')}</div>
        <div class="pad mt3 row"><button class="unit-pill" data-open="units"><span class="n">2</span><span class="t">${T(D().path.bac.unit)}</span>${ic('chevD', 's18')}</button></div>
        ${body}
      </div>
      <button class="jump" aria-label="${t('عُد إلى محطتك', 'Back to your station')}">${ic('target', 's18')}${t('محطتي', 'My station')}</button>`;
  }
  // subtle eight-point star lattice used on hero surfaces
  const PATTERN = `url(&quot;data:image/svg+xml,${encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="56" height="56" viewBox="0 0 56 56"><g fill="none" stroke="#fff" stroke-width="1.2"><rect x="16" y="16" width="24" height="24" rx="3"/><rect x="16" y="16" width="24" height="24" rx="3" transform="rotate(45 28 28)"/></g></svg>')}&quot;)`;

  function prioCard() {
    return `<div class="card tint prio"><span class="itile">${ic('target')}</span><div class="grow"><b class="t-label">${t('أولوية هذا الأسبوع: الاشتقاق', 'This week: derivatives')}</b><p class="t-body-s c2 mt1">${t('أعلى وزن في الامتحان (18 درجة تقديرية) وما زال 69% منه غير متقن. اللوغاريتم والتكامل بعده لأنهما يعتمدان عليه.', 'The heaviest exam weight (≈18) and 69% not yet mastered. Logarithm and integration come after, because they build on it.')}</p></div></div>`;
  }
  function planMini() {
    const items = [
      { ic: 'book', ar: 'إزالة عدم التعيين 0/0', en: 'Removing 0/0', m: 10, done: false },
      { ic: 'refresh', ar: 'مراجعة: 12 بطاقة مستحقة', en: 'Review: 12 due cards', m: 8, done: false },
      { ic: 'wrench', ar: 'إصلاح: إشارة المشتق', en: 'Fix: sign of the derivative', m: 6, done: true },
    ];
    return `${ui.sec(t('اليوم · 3 مهام · 24 دقيقة', 'Today · 3 tasks · 24 min'), { link: t('الخطة كاملة', 'Full plan'), go: 'plan' })}${ui.list(items.map((x) => ui.li({ icon: x.ic, tile: x.done ? 'ok' : '', title: x.done ? `<s class="c3">${T(x)}</s>` : T(x), sub: `${n(x.m)} ${t('دقائق', 'min')}`, end: x.done ? `<span class="cok">${ic('check')}</span>` : '', chev: !x.done, go: x.done ? null : 'lesson', p: { sid: 'b5' } })))}
    <div class="pad mt4"><div class="card"><div class="row between"><b class="t-label">${t('هذا الأسبوع', 'This week')}</b><span class="t-micro c2">${t('4 من 5 أيام', '4 of 5 days')}</span></div><div class="wk mt3">${D().week.days.map((d, i) => `<div><i class="${i < 3 ? 'on' : ''}${i === 3 ? ' today' : ''}${i === 6 ? ' rest' : ''}">${i < 3 ? ic('check', 's16') : ''}</i>${T(d)}</div>`).join('')}</div></div></div>`;
  }

  /* ════════ Station sheet (every state) ════════ */
  EM.reg({
    id: 'station', sec: 'home', ar: 'تفاصيل المحطة', en: 'Station details', overlay: true, base: 'home', spec: 'SCR-HOME-04',
    states: ['default', 'locked'],
    render(p, c) {
      const id = p.id || (c.state === 'locked' ? (EM.isBac() ? 'b8' : 'g9') : EM.isBac() ? 'b5' : 'g7');
      const s = EM.findStation(id) || curStation();
      const K = T(D().kinds[s.kind]); const tg = EM.stationTarget(Object.assign({}, s, { state: s.state === 'LOCKED' ? 'LOCKED' : s.state }));
      const head = `<div class="st-head">${ui.tile(s.state, s.kind, { size: 60 })}<div class="grow"><div class="row gap2 wrap">${ui.tag(K, 'pri', ui.KIND_IC[s.kind])}${ui.tag(T(D().stateNames[s.state]), s.state === 'LOCKED' ? '' : s.state === 'MASTERED' ? 'gold' : s.state === 'REVIEW_DUE' ? 'acc' : 'line')}</div><h2 class="mt2">${T(s)}</h2><p class="t-body-s c2">${t('بحث', 'Lesson')}: ${T(s.sec)}</p></div></div>`;
      let body = '', acts = '';
      const meta = `<div class="row gap4 mt4 t-label-s c2 wrap">${s.min ? `<span class="row gap1">${ic('clock', 's18')}${n(s.min)} ${t('دقائق', 'min')}</span>` : ''}<span class="row gap1">${ic('star', 's18 cgold')}${EM.sgn(s.kind === 'UNIT_TEST' ? 40 : 10, ' XP')}</span><span class="row gap1">${ic('gem', 's18 cgem')}${EM.sgn(s.kind === 'PRACTICE' ? 5 : 10)}</span></div>`;
      if (s.state === 'LOCKED') {
        body = `<div class="banner mt4">${ic('lock', 's20')}<div>${T(s.why) || t('تُفتح عندما تكمل المحطة التي قبلها.', 'Opens when you finish the station before it.')}</div></div>`;
        const canTest = ['LEARN', 'PRACTICE', 'CHALLENGE', 'QUIZ'].includes(s.kind);
        if (canTest) body += `<div class="card mt3"><div class="row"><span class="itile acc">${ic('bolt')}</span><div class="grow"><b class="t-label">${t('تعرف هذا مسبقًا؟', 'Already know this?')}</b><p class="t-body-s c2">${t('اختبار تخطٍّ: 10 أسئلة أصعب، تحتاج 90% لتتخطى. محاولة واحدة كل 24 ساعة.', 'Test-out: 10 harder questions, 90% to skip. One attempt every 24 hours.')}</p></div></div></div>`;
        acts = canTest ? `${ui.btn(t('اختبر نفسك لتتخطى', 'Test out'), { go: 'testout', p: { sid: s.id }, block: true, icon: 'bolt' })}${ui.btn(t('حسنًا', 'OK'), { kind: 'txt', close: true, block: true })}` : ui.btn(t('حسنًا', 'OK'), { kind: 'ton', close: true, block: true });
      } else if (s.state === 'MASTERED') {
        body = `<div class="banner mt4" style="background:var(--gold-cont)">${ic('star', 's20 cgold')}<div>${t('أتقنت هذه المهارة. ستظهر لك مراجعة قصيرة بعد 14 يومًا لتبقى ثابتة.', 'You mastered this skill. A short review appears in 14 days to keep it.')}</div></div>${meta}`;
        acts = ui.btn(t('تدرّب مرة أخرى', 'Practise again'), { kind: 'ton', go: 'lesson', p: { sid: s.id }, block: true, icon: 'refresh' });
      } else if (s.state === 'COMPLETED') {
        body = `<div class="mt4">${ui.stat3([{ v: s.score || '7/8', l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: '5', l: t('من أول مرة', 'first try'), icon: 'bolt', cls: 'cacc' }, { v: '1', l: t('للمراجعة', 'to review'), icon: 'refresh', cls: 'cp' }])}</div>`;
        acts = `${ui.btn(t('أعد المحطة', 'Redo station'), { kind: 'ton', go: tg.go, p: tg.p, block: true, icon: 'refresh' })}`;
      } else if (s.state === 'REVIEW_DUE') {
        body = `<div class="banner acc mt4">${ic('refresh', 's20')}<div>${t('مرّت 7 أيام على آخر تدريب. مراجعة من 4 دقائق تثبّت المهارة قبل أن تنساها.', '7 days since you practised. A 4-minute review locks it in before it fades.')}</div></div>${meta}`;
        acts = ui.btn(t('ابدأ المراجعة', 'Start review'), { go: 'smart-review', block: true, icon: 'play' });
      } else {
        const loop = [t('سياق', 'Context'), t('مفهوم', 'Concept'), t('مثال', 'Example'), t('تدريب', 'Practice'), t('إصلاح', 'Fix'), t('ملخص', 'Summary')];
        const desc = { QUIZ: t('8 أسئلة بلا تلميحات. يمكنك التنقل بينها ووضع علامة «للمراجعة».', '8 questions without hints. Move between them and flag any for review.'), UNIT_TEST: t('15 سؤالًا. 80% أو أكثر تجعل الوحدة متقنة.', '15 questions. 80% or more masters the unit.'), GAME: t('لعبة تُلعب بالرياضيات نفسها: كل حركة عملية.', 'A game played with the maths itself: every move is an operation.'), FIX: t(`${s.count || 5} أخطاء من دفترك تعود بصيغ جديدة. يُصلح الخطأ عندما تحل صيغة جديدة منه.`, `${s.count || 5} mistakes from your notebook return as new variants. A mistake is fixed when you solve a new one.`) }[s.kind];
        body = `${desc ? `<p class="t-body-s c2 mt4">${desc}</p>` : `<div class="loop mt4">${loop.map((x, i) => `${i ? '<i></i>' : ''}<span>${x}</span>`).join('')}</div>`}${meta}${s.progress ? `<div class="mt4">${ui.bar(s.progress)}<div class="t-micro c2 mt1">${pct(Math.round(s.progress * 100))} ${t('محفوظ. تكمل من حيث توقفت.', 'saved. You continue where you stopped.')}</div></div>` : ''}`;
        acts = ui.btn(s.progress ? t('تابع', 'Continue') : t('ابدأ المحطة', 'Start station'), { go: tg.go, p: tg.p, block: true, size: 'lg', icon: 'play' });
      }
      return `${head}${body}<div class="col gap2 mt6">${acts}</div>`;
    },
  });

  /* ════════ Units / sections sheet ════════ */
  EM.reg({
    id: 'units', sec: 'home', ar: 'اختيار الوحدة', en: 'Choose a unit', overlay: true, base: 'home', spec: 'SCR-HOME-03',
    render() {
      const books = D().curriculum[EM.st.stage];
      return `<h2>${t('الوحدات', 'Units')}</h2><p class="t-body-s c2 mt1">${t('اختر وحدة ليظهر مسارها في الرئيسية.', 'Pick a unit to show its path on Home.')}</p>
      ${books.map((b) => `<div class="overline mt6" style="margin-bottom:8px">${T(b)}</div><div class="col gap2">${b.units.map((u) => `<button class="li" style="border:1px solid var(--line);border-radius:var(--r-md);${u.n === (EM.isBac() ? 2 : 1) && b === books[0] ? 'border-color:var(--pri);box-shadow:inset 0 0 0 1px var(--pri)' : ''}" ${u.soon ? 'data-go="soon"' : 'data-close'}>${ui.ring(u.p, { size: 40, sw: 4, inner: `<b class="num" style="font-size:12px">${u.n}</b>` })}<span class="tx"><b>${T(u)}</b><small>${u.soon ? t('قيد الإعداد', 'In preparation') : `${pct(Math.round(u.p * 100))} ${t('مكتمل', 'complete')}${u.w ? ` · ${t('وزن تقديري', 'est. weight')} ${n(u.w)}` : ''}`}</small></span>${u.soon ? ui.tag(t('قريبًا', 'Soon'), 'line') : ''}</button>`).join('')}</div>`).join('')}`;
    },
  });

  /* ════════ Path as list ════════ */
  EM.reg({
    id: 'path-list', sec: 'home', ar: 'المسار كقائمة', en: 'Path as a list', tab: 'home', spec: 'SCR-HOME-05',
    render() {
      return ui.page({ title: t('المسار كقائمة', 'Path as a list'), body: `<div class="pad"><p class="t-body-s c2">${t('المحطات نفسها بالترتيب نفسه، في قائمة أسهل للقراءة بالخط الكبير وقارئ الشاشة.', 'The same stations in the same order, as a list that reads better at large text and with a screen reader.')}</p></div>${pathListHTML(EM.st.stage)}` });
    },
  });

  /* ════════ Daily tasks / quests ════════ */
  EM.reg({
    id: 'tasks', sec: 'home', ar: 'مهام اليوم', en: "Today's quests", tab: 'home', spec: 'SCR-HOME-07',
    states: ['default', 'success'],
    render(p, c) {
      const qs = D().quests[EM.st.stage].map((q) => (c.state === 'success' ? Object.assign({}, q, { done: q.of }) : q));
      const all = qs.every((q) => q.done >= q.of);
      const head = all
        ? `<div class="celebrate">${ui.cmp('streak', { size: 110, force: true })}<h2 class="t-h1">${t('أنجزت مهام اليوم', "Today's quests done")}</h2><p class="c2 t-body-s">${t('+15 جوهرة. عُد غدًا لمهام جديدة.', '+15 gems. New quests tomorrow.')}</p></div>`
        : `<div class="pad"><div class="card tint row">${ui.ring(qs.filter((q) => q.done >= q.of).length / 3, { size: 56, sw: 6, cls: 'acc', inner: `<b class="num">${qs.filter((q) => q.done >= q.of).length}/3</b>` })}<div class="grow"><b class="t-label">${t('أكمل المهام الثلاث', 'Finish all three')}</b><p class="t-body-s c2">${t('مكافأة اليوم +15 جوهرة. الحد اليومي 40 جوهرة.', "Today's reward +15 gems. Daily cap 40.")}</p></div></div></div>`;
      return ui.page({
        title: t('مهام اليوم', "Today's quests"), acts: [{ icon: 'info', open: 'readiness-info', p: { topic: 'quests' }, label: t('عن المهام', 'About quests') }],
        body: `${head}${ui.sec(t('اليوم', 'Today'))}${ui.list(qs.map((q) => ui.li({ icon: q.icon, tile: q.done >= q.of ? 'ok' : 'acc', title: T(q), sub: `<span class="num">${q.done}/${q.of}</span>`, end: q.done >= q.of ? `<span class="cok">${ic('check')}</span>` : ui.btn(t('ابدأ', 'Go'), { kind: 'ton', size: 'sm', go: q.icon === 'wrench' ? 'mistakes' : q.icon === 'refresh' ? 'smart-review' : q.icon === 'focus' ? 'focus' : 'lesson', p: { sid: EM.isBac() ? 'b5' : 'g7' } }), chev: false })))}
        ${ui.sec(t('مهمة الأسبوع', 'Weekly quest'))}<div class="pad"><div class="card"><div class="row"><span class="itile gold">${ic('trophy')}</span><div class="grow"><b class="t-label">${EM.isBac() ? t('أنهِ امتحانًا تجريبيًا', 'Finish a mock exam') : t('أتقن مهارتين جديدتين', 'Master two new skills')}</b><div class="mt2">${ui.bar(EM.isBac() ? 0 : 0.5, 'gold')}</div></div><span class="num t-label-s">${EM.isBac() ? '0/1' : '1/2'}</span></div></div></div>`,
      });
    },
  });

  /* ════════ Skill mosaic (HOME-06) ════════ */
  function mosaicHTML(stage, compact) {
    const units = D().skills[stage];
    return `<div class="pad mt4 mos-unit">${units.map((u, ui2) => `<div class="mos-row"><span class="nm">${T(u.u)}${u.w ? `<span class="c3 t-micro" style="display:block">${t('وزن', 'weight')} ${n(u.w)}</span>` : ''}</span><div class="mosaic">${u.s.map((l, k) => `<button class="m${l}${u.weak && u.weak.includes(k) ? ' weak' : ''}" data-open="skill" data-p='${JSON.stringify({ u: ui2, k })}' aria-label="${EM.esc(T(u.u))} · ${EM.esc(T(EM.MASTERY[l]))}">${l === 4 ? ic('star', 's16') : ''}</button>`).join('')}</div></div>`).join('')}
    ${compact ? '' : ''}<div class="legend mt2">${[0, 1, 2, 3, 4].map((l) => `<span><i class="m${l}" style="${['background:var(--surface-2);border:1.5px dashed var(--line-2)', 'background:color-mix(in srgb,var(--pri) 18%,var(--surface))', 'background:color-mix(in srgb,var(--pri) 42%,var(--surface))', 'background:var(--pri)', 'background:var(--gold)'][l]}"></i>${T(EM.MASTERY[l])}</span>`).join('')}<span><i style="background:var(--bad);border-radius:50%"></i>${t('ضعف', 'Weak')}</span></div></div>`;
  }
  EM.mosaicHTML = mosaicHTML;
  EM.reg({
    id: 'skillmap', sec: 'progress', ar: 'خريطة المهارات', en: 'Skill map', tab: 'me', spec: 'SCR-HOME-06 · PRG-02',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ title: t('خريطة المهارات', 'Skill map'), body: ui.empty({ mood: 'wave', title: t('خريطتك تبدأ مع أول محطة', 'Your map starts with your first station'), body: t('كل مهارة بلاطة. البلاطة تمتلئ كلما ثبتت المهارة، وتصبح ذهبية عند الإتقان.', 'Every skill is a tile. It fills as the skill settles and turns gold when mastered.'), btn: { label: t('ابدأ أول محطة', 'Start your first station'), go: 'lesson', p: {} } }) });
      const sk = EM.me().skills;
      const summary = EM.isBac()
        ? `<div class="pad">${prioCard()}</div>`
        : `<div class="pad"><div class="card row">${['mastered', 'proficient', 'familiar', 'started'].map((k, i) => `<div class="kpi grow" style="align-items:center"><span>${ui.mg(4 - i, 26)}</span><b class="num" style="font-size:20px">${sk[k]}</b><small>${T(EM.MASTERY[4 - i])}</small></div>`).join('')}</div></div>`;
      return ui.page({ title: t('خريطة المهارات', 'Skill map'), large: true, sub: EM.isBac() ? t('كل بلاطة مهارة. الوزن تقديري حتى يُعتمد توزيع العلامات (D-011).', 'Every tile is a skill. Weights are estimates until the mark split is confirmed (D-011).') : t('كل بلاطة مهارة من منهجك، تمتلئ كلما ثبتت.', 'Every tile is a skill from your syllabus; it fills as it settles.'), body: `${summary}${mosaicHTML(EM.st.stage)}` });
    },
  });
  EM.reg({
    id: 'skill', sec: 'progress', ar: 'تفاصيل مهارة', en: 'Skill detail', overlay: true, base: 'skillmap', spec: 'SCR-PRG-03',
    render(p) {
      const u = D().skills[EM.st.stage][p.u || (EM.isBac() ? 2 : 0)]; const k = p.k ?? (EM.isBac() ? 3 : 2); const l = u.s[k] ?? 2;
      const names = EM.isBac() ? [t('قواعد الاشتقاق', 'Derivative rules'), t('اشتقاق المركب', 'Chain rule'), t('معادلة المماس', 'Tangent line'), t('إشارة المشتق', 'Sign of the derivative'), t('جدول التغيرات', 'Variation table'), t('القيم الحدية', 'Extrema'), t('التقعر', 'Concavity'), t('مسائل أمثلة', 'Optimisation')] : [t('الأعداد الطبيعية', 'Natural numbers'), t('القاسم المشترك الأكبر', 'GCD'), t('اختزال الكسر', 'Reducing fractions'), t('مقارنة الكسور', 'Comparing fractions'), t('جمع الكسور', 'Adding fractions'), t('الجذر التربيعي', 'Square root'), t('تبسيط الجذور', 'Simplifying roots'), t('الأعداد الحقيقية', 'Real numbers')];
      const weak = u.weak && u.weak.includes(k);
      return `<div class="row">${ui.mg(l, 44)}<div class="grow"><span class="overline">${T(u.u)}</span><h2>${names[k] || names[0]}</h2></div></div>
      <div class="mt4">${ui.stat3([{ v: T(EM.MASTERY[l]), l: t('المستوى', 'Level') }, { v: pct([0, 40, 72, 88, 100][l]), l: t('آخر 6 محاولات', 'Last 6 tries') }, { v: l ? t('بعد 3 أيام', 'In 3 days') : '—', l: t('المراجعة', 'Review') }])}</div>
      ${weak ? `<div class="banner bad mt3">${ic('alert', 's20')}<div>${t('نقطة ضعف: 3 أخطاء في آخر أسبوع، اثنان منها كنت متأكدًا منهما.', 'Weak spot: 3 mistakes this week, two of them when you were sure.')}</div></div>` : ''}
      <p class="t-body-s c2 mt4">${t('ثابتة تعني 85% فأكثر مع إجابتين صحيحتين من أول مرة في يومين مختلفين. المتقنة تحتاج اختبار وحدة أو اختبار تخطٍّ.', 'Proficient means 85%+ with two first-try answers on different days. Mastered needs a unit test or test-out.')}</p>
      <div class="col gap2 mt6">${ui.btn(t('تدرّب الآن · 5 دقائق', 'Practise now · 5 min'), { go: 'lesson', p: { sid: EM.isBac() ? 'b6' : 'g8' }, block: true, icon: 'play' })}${ui.btn(t('افتح مرجع البحث', 'Open lesson reference'), { kind: 'txt', go: 'lesson-ref', block: true })}</div>`;
    },
  });

  /* ════════ Info sheet (readiness, quests) ════════ */
  EM.reg({
    id: 'readiness-info', sec: 'home', ar: 'كيف تُحسب الجاهزية', en: 'How readiness works', overlay: true, base: 'home', stages: ['g9', 'bac'], spec: 'InfoSheet',
    render(p) {
      if (p.topic === 'quests' || !EM.isBac()) return `<span class="itile acc">${ic('tasks')}</span><h2 class="mt3">${t('عن مهام اليوم', 'About quests')}</h2><p class="t-body-s c2 mt2">${t('ثلاث مهام قصيرة كل يوم تكافئ التعلّم الحقيقي: إكمال محطة، وإصلاح الأخطاء، والمراجعة في وقتها. لا مهام لفتح التطبيق فقط، ولا خسارة إن فاتتك.', 'Three short quests a day reward real learning: finishing a station, fixing mistakes, reviewing on time. Nothing for just opening the app, and nothing lost if you miss them.')}</p><div class="mt6">${ui.btn(t('فهمت', 'Got it'), { kind: 'ton', close: true, block: true })}</div>`;
      return `<span class="itile">${ic('info')}</span><h2 class="mt3">${t('كيف تُحسب جاهزيتك؟', 'How is readiness computed?')}</h2>
      <p class="t-body-s c2 mt2">${t('متوسط إتقانك لكل وحدة، موزونًا بوزنها التقديري في الامتحان. هي تقدير يساعدك على ترتيب دراستك، وليست وعدًا بعلامة.', 'Your mastery of each unit, weighted by its estimated exam weight. It is an estimate to order your study, not a promised mark.')}</p>
      <div class="card flat mt4">${EM.MB(String.raw`\text{${t('الجاهزية', 'Readiness')}} = \frac{\sum w_{i}\cdot m_{i}}{\sum w_{i}}`)}</div>
      <p class="t-micro c3 mt3">${t('الأوزان تُعتمد بعد مراجعة توزيع العلامات في الدورات الأخيرة (القرار D-011).', 'Weights are confirmed after reviewing recent official mark splits (decision D-011).')}</p>
      <div class="mt6">${ui.btn(t('فهمت', 'Got it'), { kind: 'ton', close: true, block: true })}</div>`;
    },
  });
})();
