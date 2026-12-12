/* Home = the path. One data model, three structurally different renderings:
   A  notebook margin: a pencil line winding down the page, hand-drawn stations, washi-tape section tabs, a "today" page on top.
   B  geometric strip: one straight axis of eight-point stars, cartouche labels alternating sides, a unit rosette whose petals fill.
   C  night sky: stations are stars joined into constellations, lines light up as you go, a floating glass "next step" card.
   Bac keeps the path as the hero and adds readiness, the mastery map and the reverse plan as three views of the same data. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const D = EM.data;
  const W = 357; const expanded = new Set();
  const isDone = (s) => ['COMPLETED', 'MASTERED'].includes(s.state);
  const KIND_IC = (st) => st.state === 'LOCKED' ? 'lock' : st.state === 'MASTERED' ? 'star' : st.state === 'COMPLETED' ? 'check' : D.kinds[st.kind].icon;
  const stateText = (s) => t(...{ MASTERED: ['متقنة', 'Mastered'], COMPLETED: ['مكتملة', 'Completed'], CURRENT: ['التالية لك', 'Up next'], AVAILABLE: ['متاحة', 'Available'], IN_PROGRESS: ['قيد التقدم', 'In progress'], REVIEW_DUE: ['حان موعد مراجعتها', 'Review due'], LOCKED: ['مقفلة', 'Locked'] }[s]);

  /* ---------- layout ---------- */
  function layout(sections, dir) {
    let y = dir === 'C' ? 24 : 16, i = 0; const items = [], segs = [];
    sections.forEach((sec, si) => {
      const folded = sec.stations.every(isDone) && !expanded.has(si);
      items.push({ type: 'sec', y, sec, si, folded });
      if (folded) { if (dir === 'B') segs.push([[W / 2, y + 20, { state: 'COMPLETED' }]]); y += dir === 'B' ? 64 : 58; return; }
      y += dir === 'B' ? 94 : dir === 'C' ? 56 : 64;
      const seg = [];
      sec.stations.forEach((st) => {
        const cur = st.state === 'CURRENT';
        const s = dir === 'A' ? (cur ? 82 : 62) : dir === 'B' ? (cur ? 88 : 66) : (cur ? 56 : 36);
        const x = dir === 'A' ? W / 2 + 76 * Math.sin(i * 1.05) : dir === 'B' ? W / 2 : W / 2 + 108 * Math.sin(i * .9 + .5);
        const cy = y + s / 2; items.push({ type: 'st', x, y: cy, s, st, i }); seg.push([x, cy, st]);
        y += s + (cur ? 78 : dir === 'C' ? 46 : 38); i++;
      });
      segs.push(seg); y += dir === 'B' ? 10 : 14;
    });
    return { items, segs, H: y + 30 };
  }
  const curve = (pts) => pts.map((p, k) => k === 0 ? `M${p[0]} ${p[1]}` : `C${pts[k - 1][0]} ${(pts[k - 1][1] + p[1]) / 2} ${p[0]} ${(pts[k - 1][1] + p[1]) / 2} ${p[0]} ${p[1]}`).join(' ');
  const doneUntil = (pts) => { const k = pts.findIndex((p) => ['CURRENT', 'AVAILABLE', 'LOCKED'].includes(p[2].state)); return k < 0 ? pts : pts.slice(0, k + 1); };

  /* the path as a list: used at large text (≥130%), where a drawn path can't hold its labels. Same states, same order, same taps. */
  function pathListHTML() {
    const dir = EM.state.dir, P = D.path[EM.state.stage];
    return `<div class="plist plist-${dir}">${P.sections.map((sec) => { const done = sec.stations.filter(isDone).length;
      return `<div class="pl-sec"><b class="h1">${t(sec.ar, sec.en)}</b><span class="cap muted num">${done}/${sec.stations.length}</span></div>` + sec.stations.map((st) => { const cur = st.state === 'CURRENT', s = cur ? 64 : 52;
        return `<button class="pl-row ${cur ? 'cur' : ''}" data-st="${st.id}"><span class="nd nd-${dir} s-${st.state}" style="position:relative;left:auto;top:auto;width:${s}px;height:${s}px;flex:none">${dir === 'C' ? starSVG(st.state) : ''}<span class="nd-i">${icon(KIND_IC(st), 22)}</span></span>
          <span class="grow"><b class="h2" style="display:block">${t(st.ar, st.en)}</b><small class="cap muted">${t(D.kinds[st.kind].ar, D.kinds[st.kind].en)} · ${stateText(st.state)}${st.minutes ? ` · ${st.minutes} ${t('د', 'min')}` : ''}</small></span></button>`; }).join(''); }).join('')}</div>`;
  }
  function pathHTML() {
    if (EM.state.fs > 1.3) return pathListHTML();
    const dir = EM.state.dir, stage = EM.state.stage, P = D.path[stage];
    const L = layout(P.sections, dir);
    const all = L.segs.flat();
    let lines = '';
    if (dir === 'C') L.segs.forEach((sg) => { lines += `<path d="M${sg.map((p) => p[0] + ' ' + p[1]).join(' L')}" class="ln-base"/>`; const d = doneUntil(sg); if (d.length > 1) lines += `<path d="M${d.map((p) => p[0] + ' ' + p[1]).join(' L')}" class="ln-done"/>`; });
    else { lines = `<path d="${curve(all)}" class="ln-base"/>`; const d = doneUntil(all); if (d.length > 1) lines += `<path d="${curve(d)}" class="ln-done"/>`; }
    if (dir === 'B') lines = `<path d="M${W / 2} 0 V${L.H}" class="ln-axis"/>` + lines;
    const html = L.items.map((it) => {
      if (it.type === 'sec') {
        const done = it.sec.stations.filter((s) => ['COMPLETED', 'MASTERED'].includes(s.state)).length, n = it.sec.stations.length;
        const fold = it.folded ? `<span class="fold">${icon('check', 14)} ${t('مكتمل · اعرض', 'Done · show')}</span>` : '';
        const attrs = `data-si="${it.si}" role="button" tabindex="0" aria-expanded="${!it.folded}"`;
        if (dir === 'B') return `<div class="sec sec-B ${it.folded ? 'folded' : ''}" ${attrs} style="top:${it.y}px">${it.folded ? '' : rosette(done, n, 68)}<div class="cartouche"><b>${t(it.sec.ar, it.sec.en)}</b><span class="cap num">${done}/${n}</span>${fold}</div></div>`;
        if (dir === 'C') return `<div class="sec sec-C ${it.folded ? 'folded' : ''}" ${attrs} style="top:${it.y}px"><span class="chip">${icon('sparkle', 14)} ${t('كوكبة', 'Constellation')} · ${t(it.sec.ar, it.sec.en)} <span class="num">${done}/${n}</span>${fold}</span></div>`;
        return `<div class="sec sec-A ${it.folded ? 'folded' : ''}" ${attrs} style="top:${it.y}px"><span class="tab">${t(it.sec.ar, it.sec.en)}</span><span class="cap muted num">${done}/${n}</span>${fold}</div>`;
      }
      const { x, y, s, st } = it, cur = st.state === 'CURRENT';
      const side = dir === 'B' ? (it.i % 2 ? 'L' : 'R') : (x < W / 2 ? 'R' : 'L');
      const lab = cur ? '' : `<div class="lab lab-${side} st-${st.state}" style="top:${y - 22}px;${side === 'R' ? `left:${x + s / 2 + 10}px;width:${W - x - s / 2 - 10}px` : `left:0;width:${x - s / 2 - 10}px`}">
          <b>${t(st.ar, st.en)}</b><small>${t(D.kinds[st.kind].ar, D.kinds[st.kind].en)}${st.score ? ' · ' + st.score : ''}${st.count ? ' · ' + st.count + t(' أخطاء', ' mistakes') : ''}</small></div>`;
      const bacChip = stage === 'bac' && cur ? `<span class="tag">${M.pct(D.readinessGain ? D.readinessGain() : 1, 1)} ${t('جاهزية', 'readiness')}</span>` : '';
      const curLab = cur ? `<div class="curlab" style="top:${y + s / 2 + 8}px;left:${x - 110}px"><b class="h2">${t(st.ar, st.en)}</b><span class="cap muted">${t(D.kinds[st.kind].ar, D.kinds[st.kind].en)} · ${st.minutes} ${t('د', 'min')}</span>${bacChip}</div>` : '';
      return `<button class="nd nd-${dir} s-${st.state}" data-st="${st.id}" style="left:${x - s / 2}px;top:${y - s / 2}px;width:${s}px;height:${s}px" aria-label="${t(st.ar, st.en)} · ${stateText(st.state)}">
        ${dir === 'C' ? starSVG(st.state) : ''}<span class="nd-i">${icon(KIND_IC(st), cur ? 30 : 24)}</span>${cur ? `<span class="nd-ring"></span>` : ''}</button>${lab}${curLab}`;
    }).join('');
    const curItem = L.items.find((it) => it.type === 'st' && it.st.state === 'CURRENT');
    const compPos = curItem ? `top:${curItem.y - 70}px;left:${curItem.x < W / 2 ? curItem.x + curItem.s / 2 + 8 : curItem.x - curItem.s / 2 - 100}px` : '';
    const compSide = curItem && curItem.x < W / 2 ? 'cR' : 'cL';
    return `<div class="path path-${dir}" style="height:${L.H}px"><svg class="path-ln" width="${W}" height="${L.H}">${lines}</svg>${html}<div class="path-comp ${compSide}" style="${compPos}"></div></div>`;
  }
  const starSVG = (state) => { const lit = ['COMPLETED', 'MASTERED', 'CURRENT'].includes(state);
    if (state === 'REVIEW_DUE') return `<svg class="star" viewBox="-50 -50 100 100"><circle r="40" fill="none" stroke="#FF9F43" stroke-width="3" stroke-dasharray="6 7" class="orbit"/><path d="M0 -46 C6 -8 8 -6 46 0 C8 6 6 8 0 46 C-6 8 -8 6 -46 0 C-8 -6 -6 -8 0 -46Z" transform="scale(.7)" fill="color-mix(in srgb,var(--star-c) 35%,transparent)" stroke="#FF9F43" stroke-width="4"/></svg>`;
    return `<svg class="star" viewBox="-50 -50 100 100"><path d="M0 -46 C6 -8 8 -6 46 0 C8 6 6 8 0 46 C-6 8 -8 6 -46 0 C-8 -6 -6 -8 0 -46Z" fill="${lit ? 'var(--star-c)' : 'none'}" stroke="${lit ? 'none' : 'var(--ink-2)'}" stroke-width="3" opacity="${state === 'LOCKED' ? .45 : 1}"/>${state === 'MASTERED' ? '<circle r="9" fill="#fff"/>' : ''}</svg>`; };
  function rosette(done, n, size) {
    const petals = Array.from({ length: n }, (_, k) => { const a = (k / n) * 360; return `<path d="M0 -6 C8 -18 8 -34 0 -44 C-8 -34 -8 -18 0 -6Z" transform="rotate(${a})" class="${k < done ? 'pt on' : 'pt'}"/>`; }).join('');
    return `<svg class="rosette" width="${size}" height="${size}" viewBox="-50 -50 100 100"><circle r="47" class="ro-ring"/>${petals}<path d="M0 -12 L4 -4 12 0 4 4 0 12 -4 4 -12 0 -4 -4Z" class="ro-c"/></svg>`;
  }
  EM.ui.rosette = rosette; EM.ui.starSVG = starSVG; EM.ui.pathListHTML = () => pathListHTML();

  /* ---------- top blocks ---------- */
  const stats = () => { const s = D.students[EM.state.stage];
    return `<div class="row stats">${EM.state.stage === 'g9' ? `<span class="chip st-streak">${icon('flame', 16)}<b class="num">${s.streak}</b></span>` : `<span class="chip">${icon('calendar', 16)}<b class="num">${s.rhythm}</b></span>`}<span class="chip">${icon('gem', 16)}<b class="num">${s.gems}</b></span></div>`; };
  function headerHTML() {
    const s = D.students[EM.state.stage], P = D.path[EM.state.stage];
    return `<header class="home-top"><button class="grow unit-btn" data-units aria-label="${t('اختر الوحدة', 'Choose unit')}"><small class="cap muted">${t(`الوحدة ${P.unit.n}`, `Unit ${P.unit.n}`)} ▾</small><b class="h1">${t(P.unit.ar, P.unit.en)}</b></button>${stats()}</header>`;
  }
  function g9Hero() {
    const s = D.students.g9, dir = EM.state.dir;
    const missions = [['أكمل محطة', 'Finish a station', 0], ['راجع مهارة مستحقة', 'Review a due skill', 1], ['أصلح خطأين', 'Fix two mistakes', 0]]; /* same state as the today screen */
    const week = `<div class="week">${['س', 'ح', 'ن', 'ث', 'ر', 'خ', 'ج'].map((d, k) => `<span class="wd ${s.week[k] ? 'on' : ''} ${k === 5 ? 'today' : ''}"><i></i><small>${t(d, 'SSMTWTF'[k])}</small></span>`).join('')}</div>`;
    if (dir === 'A') return `<div class="card taped today" data-go="today" role="button"><div class="row"><b class="h2 grow">${t('صفحة اليوم', 'Today’s page')}</b><span class="cap muted">${t('الخميس', 'Thu')}</span></div>
      <ul class="todo">${missions.map(([a, e, d]) => `<li class="${d ? 'done' : ''}"><span class="box">${d ? icon('check', 16) : ''}</span>${t(a, e)}</li>`).join('')}</ul>${week}</div>`;
    if (dir === 'B') return `<div class="card framed today-B" data-go="today" role="button"><div class="row" style="gap:14px">${(() => { const all = D.path[EM.state.stage].sections.flatMap((x) => x.stations), dn = all.filter((x) => ['COMPLETED', 'MASTERED'].includes(x.state)).length;
      /* the rosette means something: one petal per station of the unit, filled when the station is done */
      return `<span class="col" style="align-items:center;gap:2px" role="img" aria-label="${t(`${dn} من ${all.length} محطات الوحدة مكتملة`, `${dn} of ${all.length} unit stations done`)}">${rosette(all.length > 12 ? Math.round(dn * 12 / all.length) : dn, Math.min(all.length, 12), 74)}<small class="cap muted num">${dn}/${all.length}</small></span>`; })()}<div class="grow"><b class="h2">${t('مهام اليوم', 'Today')}</b>
      <div class="cap muted">${missions.map(([a, e, d]) => `<span class="mi ${d ? 'done' : ''}">${d ? '✦' : '◇'} ${t(a, e)}</span>`).join('')}</div></div></div>${week}</div>`;
    return '';
  }
  function bacHero() {
    const s = D.students.bac;
    return `<div class="card ${EM.state.dir === 'A' ? 'taped' : 'framed'} ready">
      <div class="row" style="gap:14px">${ui.ring(s.readiness, 86, `<b class="num" style="font-size:20px">${s.readiness}%</b>`, 8)}
      <div class="grow"><small class="cap muted">${t('جاهزيتك للامتحان', 'Exam readiness')}</small><div class="h1"><span class="hl num">${s.examDays}</span> ${t('يومًا', 'days left')}</div>
      <div class="cap" style="color:var(--ok);font-weight:700">▲ ${M.pct(s.readinessDelta)} ${t('هذا الأسبوع', 'this week')}</div></div></div>
      ${(() => { const u = D.units ? [...D.units('bac')].sort((a, b) => D.priority(b) - D.priority(a))[0] : { ar: 'الاشتقاق', en: 'Derivatives', weight: 18, progress: .31 }; return `<div class="insight b2">${icon('target', 18)}<span>${t(`أعلى أثر الآن: «${u.ar}» تزن ${M.pct(u.weight)} من العلامة وإتقانك فيها ${M.pct(Math.round(u.progress * 100))}.`, `Biggest gain now: ${u.en} weighs ${u.weight}% of the mark; you’re at ${Math.round(u.progress * 100)}%.`)}</span></div>`; })()}
      <div class="row hero-links"><button class="chip" data-go="today">${icon('calendar', 14)} ${t('خطة اليوم', 'Today')}</button><button class="chip" data-go="mock-exam">${icon('flag', 14)} ${t('امتحان تجريبي', 'Mock exam')}</button><button class="chip" data-go="notebook">${icon('wrench', 14)} ${t('الأخطاء', 'Mistakes')}</button></div></div>
      <div class="segmented" role="tablist">${[['path', 'المسار', 'Path'], ['map', 'خريطة الإتقان', 'Mastery map'], ['plan', 'الخطة', 'Plan']].map(([k, a, e], i) => `<button class="sg ${i === 0 ? 'on' : ''}" data-view="${k}" role="tab">${t(a, e)}</button>`).join('')}</div>`;
  }
  function nextCardC() {
    const st = D.path[EM.state.stage].sections.flatMap((s) => s.stations).find((s) => s.state === 'CURRENT');
    return `<div class="card next-C" role="region" aria-label="${t('خطوتك التالية', 'Your next step')}"><div class="row"><div class="grow"><small class="cap muted">${t('خطوتك التالية', 'Your next step')}</small><b class="h2" style="display:block">${t(st.ar, st.en)}</b><span class="cap muted">${st.minutes} ${t('دقائق', 'min')}</span></div>
      ${(() => { const tg = EM.ui.stationTarget ? EM.ui.stationTarget(st) : { go: 'lesson' }; return btn(t('ابدأ', 'Start'), { attrs: `data-go="${tg.go}" data-params='${JSON.stringify(tg.params || {})}'` }); })()}</div></div>`;
  }

  /* ---------- Bac: the other two views ---------- */
  function masteryMap() {
    const dir = EM.state.dir;
    const units = D.curriculum.bac.flatMap((g) => g.units);
    const vis = (p) => dir === 'A' ? `<span class="hlbar"><i style="width:${Math.max(4, p * 100)}%"></i></span>`
      : dir === 'B' ? `<span class="tiles">${Array.from({ length: 8 }, (_, k) => `<i class="${k < Math.round(p * 8) ? 'on' : ''}"></i>`).join('')}</span>`
      : `<span class="stars">${Array.from({ length: 5 }, (_, k) => `<i style="opacity:${k < Math.round(p * 5) ? 1 : .18}">✦</i>`).join('')}</span>`;
    /* gain = exam weight × what is still missing, but only for units whose prerequisite is at least 60% mastered */
    const ready = (u) => EM.data.unitReady(u);
    const pr = (u) => ready(u) ? (u.weight / 100) * (1 - u.progress) : 0;
    const top = [...units].sort((a, b) => pr(b) - pr(a)).slice(0, 2).map((u) => u.n);
    return `<p class="b2 muted">${t('كل وحدة بحسب وزنها في الامتحان وإتقانك الحقيقي. المميَّز = أعلى أثر تستطيع البدء به الآن.', 'Each unit by its exam weight and your real mastery. Marked = highest impact you can start now.')}</p>
      <div class="col" style="gap:8px">${units.map((u) => `<button class="card mrow ${top.includes(u.n) ? 'hot' : ''}" data-go="lesson"><div class="row"><span class="grow"><b class="b1">${t(u.ar, u.en)}</b><br><span class="cap muted">${t('الوزن', 'Weight')} <b>${M.pct(u.weight)}</b> · ${t('الإتقان', 'Mastery')} <b>${M.pct(Math.round(u.progress * 100))}</b></span></span>${top.includes(u.n) ? `<span class="tag">${t('أولوية', 'Priority')}</span>` : !ready(u) ? `<span class="cap muted">${icon('lock', 12)} ${t('بعد', 'After')} ${EM.data.pres(u).map((k) => EM.data.units('bac').find((q) => q.n === k)).filter((q) => q && q.progress < 0.6).map((q) => t(q.ar, q.en)).join(t('، ', ', '))}</span>` : ''}</div>${vis(u.progress)}</button>`).join('')}</div>`;
  }
  function plan() {
    const weeks = [['هذا الأسبوع', 'This week', ['الاشتقاق: جدول التغيرات', 'إصلاح: إشارة المشتق', 'مراجعة: النهايات'], ['Derivatives: variations', 'Fix: derivative sign', 'Review: limits'], 3, 5],
      ['الأسبوع 2', 'Week 2', ['الاشتقاق: دراسة تابع كاملة', 'امتحان تجريبي قصير'], ['Derivatives: full study', 'Short mock exam'], 0, 5],
      ['الأسبوع 3', 'Week 3', ['اللوغاريتم: الخواص', 'مراجعة: المتتاليات'], ['Logarithm: properties', 'Review: sequences'], 0, 5],
      ['…حتى حزيران', '…to June', ['23 أسبوعًا · 4 امتحانات تجريبية'], ['23 weeks · 4 mock exams'], 0, 0]];
    return `<p class="b2 muted">${t('خطة عكسية من تاريخ الامتحان، تتعدّل وحدها حين يتغير إتقانك.', 'A reverse plan from exam day; it adjusts as your mastery changes.')}</p>
      <ol class="plan">${weeks.map(([a, e, la, le, d, n], i) => `<li class="card ${i === 0 ? 'now' : ''}"><div class="row"><b class="h2 grow">${t(a, e)}</b>${n ? `<span class="cap num">${d}/${n} ${t('جلسات', 'sessions')}</span>` : ''}</div>
        <div class="row" style="flex-wrap:wrap;gap:6px;margin-top:8px">${(EM.state.lang === 'en' ? le : la).map((x) => ui.chip(x)).join('')}</div></li>`).join('')}</ol>
      ${btn(t('عدّل الإيقاع', 'Adjust pace'), { kind: 'quiet', block: true, attrs: 'data-go="pace"' })}`;
  }

  /* ---------- station sheet ---------- */
  function openStation(st) {
    const k = D.kinds[st.kind], locked = st.state === 'LOCKED';
    const go = st.kind === 'GAME' ? (EM.state.stage === 'bac' ? 'game-chase' : 'game-balance') : 'lesson';
    const loop = [['لماذا يهمني؟', 'Why it matters'], ['المفهوم بيدك', 'The idea, hands-on'], ['مثال محلول يتلاشى', 'Fading worked example'], ['تدريب موجّه', 'Guided practice'], ['تدريب مستقل', 'Independent practice'], ['جولة الإصلاح', 'Fix round']];
    const close = ui.sheet(`<div class="row" style="gap:12px"><span class="oc-ic">${icon(k.icon, 22)}</span><div class="grow"><small class="cap muted">${t(k.ar, k.en)} · ${stateText(st.state)}</small><b class="h1" style="display:block">${t(st.ar, st.en)}</b></div></div>
      ${locked ? `<div class="banner" style="margin-top:14px">${icon('lock', 18)}<span>${st.why ? t(st.why.ar, st.why.en) : t('تُفتح بعد المحطة السابقة.', 'Opens after the previous station.')}</span></div>
        ${btn(t('اختبر نفسك لتتخطى', 'Test out to skip'), { kind: 'quiet', block: true, icon: 'bolt', attrs: `data-close data-go="quiz" data-params='{"mode":"testout"}'` })}`
      : `${st.kind === 'LEARN' ? `<ol class="loop">${loop.map(([a, e], i) => `<li class="${st.progress && i < 2 ? 'done' : ''}"><i>${i + 1}</i>${t(a, e)}</li>`).join('')}</ol>` : `<p class="b1 muted">${st.kind === 'GAME' ? t('الرياضيات هي آلية اللعب: كل حركة عملية حقيقية.', 'The maths is the mechanic: every move is a real operation.') : st.kind === 'FIX' ? t('أخطاؤك الحقيقية تعود بنسخ جديدة. الخطأ لا يُصلح إلا بإجابة صحيحة على نسخة جديدة.', 'Your real mistakes come back as new versions. A mistake is fixed only on a new version.') : t('أسئلة مختلطة من هذا البحث.', 'Mixed questions from this section.')}</p>`}
        <div class="row cap muted" style="gap:14px;margin:10px 0 14px">${st.minutes ? `<span>${icon('clock', 14)} ${st.minutes} ${t('د', 'min')}</span>` : ''}<span>${icon('star', 14)} +10 XP</span>${EM.state.stage === 'bac' ? `<span>${icon('target', 14)} ${M.pct(EM.data.readinessGain ? EM.data.readinessGain() : 1, 1)} ${t('جاهزية', 'readiness')}</span>` : ''}</div>
        ${btn(st.progress ? t('تابع', 'Continue') : t('ابدأ', 'Start'), { block: true, attrs: `data-close data-go="${go}"` })}`}`);
  }

  /* ---------- the home screen ---------- */
  EM.screen('home', { title: 'المسار (الرئيسية)', group: 'home',
    render: () => {
      const dir = EM.state.dir, bac = EM.state.stage === 'bac';
      /* D-023: B carries C's floating "next step" card in both stages, and Bac sits under C's night sky (a sky band in light, the whole screen in dark) */
      return `${ui.status()}${headerHTML()}<div class="body home-body">${bac ? (() => { const h = bacHero(), k = h.indexOf('<div class="segmented"'); return `<div class="sky-band">${h.slice(0, k)}</div>${h.slice(k)}`; })() : g9Hero()}<div class="view">${pathHTML()}</div></div>
        ${(dir === 'C' && !bac) || dir === 'B' ? nextCardC() : ''}${ui.nav('home')}`;
    },
    mount(el) {
      const body = el.querySelector('.home-body'); let comp = null;
      const wire = () => {
        const v = el.querySelector('.view');
        v.querySelectorAll('[data-st]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); const st = D.path[EM.state.stage].sections.flatMap((s) => s.stations).find((s) => s.id === b.dataset.st); (EM.ui.openStation || openStation)(st); }));
        const ch = v.querySelector('.path-comp'); if (ch) { comp && comp.destroy(); comp = EM.companion.mount(ch, { size: 92, bubble: true }); setTimeout(() => comp && comp.say(EM.state.stage === 'bac' ? t('جدول التغيرات يرفع جاهزيتك أكثر من غيره الآن.', 'Variations tables raise your readiness most right now.') : t('اختزال الكسور: 6 دقائق. نبدأ؟', 'Reduced fractions: 6 minutes. Shall we?'), 3400), 700); }
        const cur = v.querySelector('.s-CURRENT'); if (cur && EM.state.stage === 'g9') body.scrollTop = Math.max(0, cur.offsetTop + v.offsetTop - body.clientHeight * .62);
        v.querySelectorAll('.sec[data-si]').forEach((h) => h.addEventListener('click', () => { const si = Number(h.dataset.si); expanded.has(si) ? expanded.delete(si) : expanded.add(si); EM.feedback('tap');
          const keep = body.scrollTop; v.innerHTML = pathHTML(); wire(); body.scrollTop = keep; }));
        ui.bind(v);
      };
      wire();
      const ub = el.querySelector('[data-units]'); ub && ub.addEventListener('click', () => { EM.feedback('tap'); EM.ui.unitsSheet && EM.ui.unitsSheet(); });
      el.querySelectorAll('[data-view]').forEach((b) => b.addEventListener('click', () => {
        el.querySelectorAll('[data-view]').forEach((x) => x.classList.toggle('on', x === b)); EM.feedback('tap');
        const v = el.querySelector('.view'), k = b.dataset.view;
        v.innerHTML = k === 'path' ? pathHTML() : k === 'map' ? (EM.ui.skillsMapHTML ? `<p class="b2 muted">${t('حجم الدائرة = الوزن، والقوس = إتقانك. انقر وحدة.', 'Circle = weight, arc = mastery. Tap a unit.')}</p>${EM.ui.skillsMapHTML()}${btn(t('الخريطة كاملة', 'Full map'), { kind: 'quiet', block: true, attrs: 'data-go="skills-map"' })}` : masteryMap()) : (EM.ui.planHTML ? EM.ui.planHTML(D.students.bac.sessionsWeek || 5) : plan());
        EM.anim(v, [{ opacity: 0, transform: 'translateY(8px)' }, { opacity: 1, transform: 'none' }], { duration: 260 });
        if (k === 'path') wire(); else { comp && comp.destroy(); comp = null; ui.bind(v); v.querySelectorAll('[data-pw]').forEach((b) => b.addEventListener('click', () => { D.students.bac.sessionsWeek = Number(b.dataset.pw); el.querySelector('[data-view="plan"]').click(); })); v.querySelectorAll('.sm-n').forEach((g) => g.addEventListener('click', () => EM.go('skills-map'))); }
      }));
      return () => comp && comp.destroy();
    } });

  /* ---------- curriculum (the index of everything, path-independent) ---------- */
  EM.screen('curriculum', { title: 'المنهج', group: 'home',
    render: () => { const C = D.curriculum[EM.state.stage];
      return `${ui.status()}${ui.top({ title: t('المنهج', 'Curriculum'), back: false, sub: EM.state.stage === 'bac' ? t('البكالوريا العلمية', 'Scientific Bac') : t('الصف التاسع', 'Grade 9') })}
        <div class="body">${C.map((g) => `<h2 class="h2" style="margin:14px 0 8px">${t(g.ar, g.en)}</h2><div class="col" style="gap:8px">${g.units.map((u) => `<button class="card urow" data-go="home" data-how="none"><span class="un num">${u.n}</span><span class="grow"><b class="b1">${t(u.ar, u.en)}</b>${u.weight ? `<br><span class="cap muted">${t('وزنها في الامتحان', 'Exam weight')} ${M.pct(u.weight)}</span>` : ''}</span>${ui.ring(Math.round(u.progress * 100), 40, `<small class="num" style="font-size:10px">${Math.round(u.progress * 100)}</small>`, 4)}</button>`).join('')}</div>`).join('')}
        <h2 class="h2 muted" style="margin:18px 0 8px">${t('قيد الإعداد', 'In preparation')}</h2><p class="b2 muted">${t('وحدات بلا محتوى منشور بعد تظهر هنا فقط، لا في المسار.', 'Units without published content appear only here, never on the path.')}</p></div>${ui.nav('learn')}`; } });

  /* ---------- me ---------- */
  EM.screen('me', { title: 'أنا', group: 'home',
    render: () => { const s = D.students[EM.state.stage];
      return `${ui.status()}${ui.top({ title: t('أنا', 'Me'), back: false, actions: `<button class="iconbtn" data-soon aria-label="${t('الإعدادات', 'Settings')}">${icon('gear', 22)}</button>` })}<div class="body">
        <div class="card me-hero"><div class="me-c"></div><div class="grow"><b class="h1">${s.name()}</b><div class="cap muted">${EM.state.stage === 'bac' ? t('البكالوريا العلمية', 'Scientific Bac') : t('الصف التاسع', 'Grade 9')}</div>
          <div class="row" style="gap:6px;margin-top:8px">${stats().replace('class="row stats"', 'class="row"')}</div></div></div>
        <div class="me-grid">${[['chart', 'خريطة المهارات', 'Skills map', EM.state.stage === 'bac' ? 'skills-map' : 'path-states'], ['calendar', EM.state.stage === 'bac' ? 'خطتي' : 'مهمة اليوم', EM.state.stage === 'bac' ? 'My plan' : 'Today', EM.state.stage === 'bac' ? 'bac-plan' : 'today'], ['wrench', 'دفتر الأخطاء', 'Mistakes', 'notebook'], ['refresh', 'مراجعة ذكية', 'Smart review', 'smart-review'], ['shop', 'المتجر', 'Shop', 'shop'], ['bolt', 'طاقة التحدي', 'Energy', 'energy'], ['game', 'الألعاب', 'Games', 'games-hub'], ['sparkle', 'الهوية', 'Identity', 'identity']].map(([ic, a, e, go]) => `<button class="card mg" data-go="${go}"><span class="oc-ic">${icon(ic, 20)}</span><b class="b1">${t(a, e)}</b></button>`).join('')}</div>
        <button class="card row room" data-go="companion-lab"><span class="grow"><b class="h2">${t('غرفة رفيقك', 'Your companion’s room')}</b><br><span class="cap muted">${t('خصّصه بالجواهر: لون، لباس، إكسسوار', 'Customise with gems: colour, outfit, accessory')}</span></span>${icon(EM.state.lang === 'en' ? 'fwd' : 'back', 20)}</button></div>${ui.nav('me')}`; },
    mount(el) { const c = EM.companion.mount(el.querySelector('.me-c'), { size: 84 }); return () => c.destroy(); } });

  const css = document.createElement('style');
  css.textContent = `
  .home-top{display:flex;align-items:center;gap:10px;padding:4px 18px 10px;flex:none}.unit-btn{text-align:start;min-height:48px}.hero-links{gap:6px;flex-wrap:wrap;margin-top:10px}.hero-links .chip{min-height:40px}.home-top .h1{display:block;line-height:1.25}.stats{gap:6px}.stats .chip{min-height:34px;padding:0 10px}.st-streak .ic{color:#F06A2B}
  .home-body{position:relative;padding-top:4px}
  .path{position:relative;width:${W}px;margin:6px auto 0}.path-ln{position:absolute;inset:0;overflow:visible}
  .nd{position:absolute;display:grid;place-items:center;z-index:2;transition:transform .15s}.nd:active{transform:scale(.94)}.nd-i{position:relative;z-index:1;display:grid}
  .lab{position:absolute;display:flex;flex-direction:column;justify-content:center;min-height:44px;line-height:1.3}.lab b{font-size:calc(var(--fs)*13.5px);font-weight:600}.lab small{font-size:calc(var(--fs)*11.5px);color:var(--ink-2)}
  .lab-L{text-align:right;align-items:flex-end}.lab-R{text-align:left;align-items:flex-start}[dir="rtl"] .lab-R{text-align:right}[dir="rtl"] .lab-L{text-align:left}
  .lab.st-LOCKED b{color:var(--ink-2)}
  .curlab{position:absolute;width:220px;display:flex;flex-direction:column;align-items:center;text-align:center;gap:2px;z-index:3}.curlab>*{background:color-mix(in srgb,var(--bg) 88%,transparent);border-radius:8px;padding:0 8px}
  body[data-dir="C"] .next-C{background:var(--solid) !important;backdrop-filter:none !important;box-shadow:0 10px 30px rgba(20,20,60,.18),inset 0 0 0 1px var(--line) !important}body[data-dir="C"][data-stage="g9"] .home-body{padding-bottom:150px}
  .sec{cursor:pointer;z-index:3}.fold{display:inline-flex;align-items:center;gap:4px;font-size:calc(var(--fs)*12px);font-weight:600;color:var(--ok);margin-inline-start:8px}
  .path-comp{position:absolute;z-index:4;width:92px}.path-comp .comp-bubble{inset-inline-start:auto;max-width:180px}.path-comp.cR .comp-bubble{left:-6px;right:auto}.path-comp.cL .comp-bubble{right:-6px;left:auto}.path-comp.cR .comp-bubble::after{left:30px;right:auto;inset-inline-start:auto}.path-comp.cL .comp-bubble::after{right:30px;left:auto;inset-inline-start:auto}
  .nd-ring{position:absolute;inset:-9px;border-radius:50%;border:3px solid var(--pri);animation:em-pulse 1.8s ease-out infinite}
  @keyframes em-pulse{0%{transform:scale(.92);opacity:.9}100%{transform:scale(1.25);opacity:0}}
  .segmented{position:sticky;top:-4px;z-index:6;display:flex;gap:4px;padding:4px;margin:12px 0 6px;border-radius:16px;background:var(--paper);box-shadow:inset 0 0 0 1px var(--line);backdrop-filter:blur(16px)}
  .sg{flex:1;min-height:44px;border-radius:12px;font-weight:600;font-size:calc(var(--fs)*13.5px);color:var(--ink-2)}.sg.on{background:var(--pri);color:var(--on-pri)}
  .ready .insight{display:flex;gap:8px;align-items:flex-start;margin-top:12px;padding-top:12px;border-top:1px dashed var(--line)}.ready .insight .ic{color:var(--pri);margin-top:2px}
  .week{display:flex;justify-content:space-between;margin-top:12px}.wd{display:flex;flex-direction:column;align-items:center;gap:3px;font-size:calc(var(--fs)*11px);color:var(--ink-2)}.wd i{width:26px;height:26px;border-radius:50%;box-shadow:inset 0 0 0 2px var(--line)}.wd.on i{background:#F06A2B;box-shadow:none}.wd.today i{outline:2px solid var(--pri);outline-offset:2px}
  .todo{list-style:none;padding:0;margin:10px 0 0;display:flex;flex-direction:column;gap:6px}.todo li{display:flex;align-items:center;gap:10px}.todo li.done{color:var(--ink-2);text-decoration:line-through;text-decoration-color:var(--red)}.box{width:22px;height:22px;border:2px solid var(--ink);border-radius:5px 7px 6px 4px;display:grid;place-items:center;color:var(--red)}
  .mi{display:block}.mi.done{color:var(--ok)}
  .next-C{position:absolute;z-index:8;inset-inline:18px;bottom:104px;padding:14px 16px !important}
  /* at 200% text the floating card is compact: one line of title and the button, so the path stays visible (review r3 minor 16) */
  body.fs-large .next-C{padding:8px 12px !important}body.fs-large .next-C small,body.fs-large .next-C .cap{display:none}body.fs-large .next-C .h2{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
  .loop{list-style:none;padding:0;margin:14px 0 4px;display:flex;flex-direction:column;gap:6px}.loop li{display:flex;align-items:center;gap:10px;font-size:calc(var(--fs)*14px)}.loop i{font:700 12px Inter;font-style:normal;width:24px;height:24px;border-radius:50%;display:grid;place-items:center;box-shadow:inset 0 0 0 1.5px var(--line)}.loop li.done{color:var(--ink-2)}.loop li.done i{background:var(--ok);color:var(--paper);box-shadow:none}
  .mrow{text-align:start;display:block;width:100%}.mrow.hot{box-shadow:inset 0 0 0 2px var(--pri) !important}
  .hlbar{display:block;height:12px;margin-top:8px;background:var(--line);border-radius:6px}.hlbar i{display:block;height:100%;background:var(--hl);border-radius:6px 9px 5px 8px}
  .tiles{display:flex;gap:4px;margin-top:8px}.tiles i{flex:1;height:12px;background:var(--line);clip-path:polygon(20% 0,80% 0,100% 50%,80% 100%,20% 100%,0 50%)}.tiles i.on{background:var(--gold)}
  .stars{display:flex;gap:6px;margin-top:6px;color:var(--star-c);font-style:normal;font-size:16px;text-shadow:0 0 10px var(--star-c)}.stars i{font-style:normal}
  .plan{list-style:none;padding:0;display:flex;flex-direction:column;gap:10px}.plan li.now{box-shadow:inset 0 0 0 2px var(--pri) !important}
  .urow{display:flex;align-items:center;gap:12px;text-align:start;width:100%}.un{width:34px;height:34px;border-radius:10px;display:grid;place-items:center;background:var(--hl-2);color:var(--pri);font-weight:700}
  .me-hero{display:flex;align-items:center;gap:14px}.me-grid{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin:12px 0}.mg{display:flex;flex-direction:column;align-items:flex-start;gap:10px;text-align:start}.room{width:100%;text-align:start}
  body.fs-large .me-grid{grid-template-columns:1fr}
  .plist{display:flex;flex-direction:column;gap:4px;padding-bottom:20px}.pl-sec{display:flex;align-items:baseline;gap:10px;flex-wrap:wrap;margin:16px 0 6px}
  .pl-row{display:flex;align-items:center;gap:14px;width:100%;text-align:start;padding:8px 6px;position:relative;min-height:72px;border-radius:18px;color:inherit}
  .pl-row::before{content:"";position:absolute;inset-inline-start:calc(6px + 26px - 1.5px);top:50%;height:100%;border-inline-start:3px dotted var(--line);z-index:0}.pl-row:last-child::before{display:none}
  .pl-row.cur{background:color-mix(in srgb,var(--hl) 35%,transparent)}.pl-row.cur::before{inset-inline-start:calc(6px + 32px - 1.5px)}.pl-row .nd{z-index:1}

  /* ---- A: notebook ---- */
  body[data-dir="A"] .ln-base{fill:none;stroke:var(--ink-2);stroke-width:2.5;stroke-dasharray:2 9;stroke-linecap:round;opacity:.6}
  body[data-dir="A"] .ln-done{fill:none;stroke:var(--pri);stroke-width:4;stroke-linecap:round}
  body[data-dir="A"] .nd{background:var(--paper);border:3px solid var(--ink);border-radius:47% 53% 50% 50%/52% 48% 52% 48%;color:var(--ink);box-shadow:3px 4px 0 var(--line)}
  body[data-dir="A"] .nd.s-COMPLETED{color:var(--red)}body[data-dir="A"] .nd.s-MASTERED{background:var(--hl);color:#1D2742}
  body[data-dir="A"] .nd.s-CURRENT{background:var(--pri);border-color:var(--pri-2);color:var(--on-pri);box-shadow:0 5px 0 var(--pri-2),0 0 0 14px color-mix(in srgb,var(--hl) 75%,transparent)}
  body[data-dir="A"] .nd.s-LOCKED{border-style:dashed;color:var(--ink-2);box-shadow:none;opacity:.7}
  body[data-dir="A"] .nd.s-REVIEW_DUE{border-color:#E07A1F;color:#E07A1F}
  body[data-dir="A"] .sec-A{position:absolute;inset-inline:0;display:flex;align-items:center;gap:10px}
  body[data-dir="A"] .tab{font:600 calc(var(--fs)*14px) var(--font-display);padding:6px 14px;background:var(--tape);color:#1D2742;transform:rotate(-1.5deg);clip-path:polygon(2% 0,100% 4%,98% 100%,0 96%)}
  body[data-dir="A"] .today .h2{font-family:var(--font-display)}
  /* ---- B: geometric strip ---- */
  body[data-dir="B"] .ln-axis{stroke:var(--line);stroke-width:12}
  body[data-dir="B"] .ln-base{fill:none;stroke:var(--gold);stroke-width:1.2;opacity:.5}body[data-dir="B"] .ln-done{fill:none;stroke:var(--gold);stroke-width:4}
  body[data-dir="B"] .nd{background:var(--paper);color:var(--pri);clip-path:polygon(50% 0,63% 19%,85% 15%,81% 37%,100% 50%,81% 63%,85% 85%,63% 81%,50% 100%,37% 81%,15% 85%,19% 63%,0 50%,19% 37%,15% 15%,37% 19%)}
  body[data-dir="B"] .nd::after{content:"";position:absolute;inset:3px;clip-path:inherit;background:var(--paper);z-index:0}
  body[data-dir="B"] .nd{background:var(--gold)}
  body[data-dir="B"] .nd.s-COMPLETED::after{background:color-mix(in srgb,var(--pri) 20%,var(--paper))}body[data-dir="B"] .nd.s-MASTERED{background:var(--gold)}body[data-dir="B"] .nd.s-MASTERED::after{background:var(--gold-2)}body[data-dir="B"] .nd.s-MASTERED{color:#3A2A00}
  body[data-dir="B"] .nd.s-CURRENT{background:var(--gold)}body[data-dir="B"] .nd.s-CURRENT::after{background:var(--pri)}body[data-dir="B"] .nd.s-CURRENT{color:var(--on-pri)}
  body[data-dir="B"] .nd.s-LOCKED{background:var(--line);color:var(--ink-2)}
  body[data-dir="B"] .nd-ring{display:none}body[data-dir="B"] .nd.s-CURRENT{animation:em-beat 2.2s ease-in-out infinite}@keyframes em-beat{50%{transform:scale(1.07)}}
  body[data-dir="B"] .sec-B{position:absolute;inset-inline:0;display:flex;flex-direction:column;align-items:center;gap:4px}
  body[data-dir="B"] .cartouche{display:flex;gap:8px;align-items:baseline;padding:4px 16px;background:var(--paper);box-shadow:inset 0 0 0 1px var(--gold);clip-path:polygon(8px 0,calc(100% - 8px) 0,100% 50%,calc(100% - 8px) 100%,8px 100%,0 50%)}
  body[data-dir="B"] .lab{padding:6px 10px;background:color-mix(in srgb,var(--paper) 85%,transparent);border-block:1px solid var(--line)}
  .rosette .ro-ring{fill:var(--paper);stroke:var(--gold);stroke-width:1.2}.rosette .pt{fill:none;stroke:var(--gold);stroke-width:1.2}.rosette .pt.on{fill:var(--gold);fill-opacity:.85}.rosette .ro-c{fill:var(--pri)}
  .today-B .mi{margin-top:2px}
  /* ---- C: constellation ---- */
  body[data-dir="C"] .ln-base{fill:none;stroke:var(--ink-2);stroke-width:1.2;stroke-dasharray:3 6;opacity:.5}
  body[data-dir="C"] .ln-done{fill:none;stroke:var(--star-c);stroke-width:2;filter:drop-shadow(0 0 4px var(--star-c))}
  body[data-dir="C"] .nd{color:transparent}body[data-dir="C"] .nd .nd-i{display:none}
  body[data-dir="C"] .nd .star{position:absolute;inset:0;width:100%;height:100%;overflow:visible}
  body[data-dir="C"] .nd.s-COMPLETED .star,body[data-dir="C"] .nd.s-MASTERED .star{filter:drop-shadow(0 0 6px var(--star-c))}
  body[data-dir="C"] .nd.s-CURRENT .star{filter:drop-shadow(0 0 14px var(--star-c));animation:em-tw2 2.4s ease-in-out infinite}
  body[data-dir="C"] .nd.s-CURRENT .nd-i{display:grid;color:#3A2200;margin-top:2px}body[data-dir="C"] .nd.s-CURRENT .nd-i .ic{width:18px;height:18px}
  @keyframes em-tw2{50%{transform:scale(1.08) rotate(8deg)}}
  body[data-dir="C"] .nd.s-REVIEW_DUE .orbit{animation:em-spin 9s linear infinite;transform-box:fill-box;transform-origin:center}@keyframes em-spin{to{transform:rotate(360deg)}}
  body[data-dir="C"] .nd-ring{border-color:var(--star-c);inset:-16px}
  body[data-dir="C"] .sec-C{position:absolute;inset-inline:0;display:flex;justify-content:center}
  body[data-dir="C"] .path-comp .comp-art{animation:em-float 4s ease-in-out infinite}@keyframes em-float{50%{transform:translateY(-6px)}}
  body[data-dir="C"] .home-body{padding-bottom:110px}`;
  document.head.appendChild(css);
})();
