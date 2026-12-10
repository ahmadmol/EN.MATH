/* Round 2 · paths for both stages (EDUCATIONAL_STRATEGY §5, §7, §11).
   - EM.ui.openStation(st): one station sheet for every kind (§5.1) in every state (§5.2).
   - EM.ui.unitsSheet(): the units of the stage; only units with published content open a path (R-PRD-02).
   - Screens: path-states (catalogue), today (mission), skills-map (Bac), bac-plan (reverse plan, computed), pace, placement-test → placement-result, milestone.
   Everything numeric comes from data2.js so home, map, plan and result agree. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const D = EM.data;
  const MONTHS = ['كانون الثاني', 'شباط', 'آذار', 'نيسان', 'أيار', 'حزيران', 'تموز', 'آب', 'أيلول', 'تشرين الأول', 'تشرين الثاني', 'كانون الأول'];
  const MONTHS_EN = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  const DAYS = ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'], DAYS_EN = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
  const n = (x) => `<bdi dir="ltr" class="num">${x}</bdi>`;
  const date = (d, wd) => t(`${wd ? DAYS[d.getDay()] + ' ' : ''}${d.getDate()} ${MONTHS[d.getMonth()]}`, `${wd ? DAYS_EN[d.getDay()] + ' ' : ''}${d.getDate()} ${MONTHS_EN[d.getMonth()]}`);
  const addDays = (d, k) => new Date(d.getFullYear(), d.getMonth(), d.getDate() + k);
  const stName = (s) => t(...D.stateNames[s]);
  const kindName = (k) => t(D.kinds[k].ar, D.kinds[k].en);
  const allStations = (stage) => D.path[stage || EM.state.stage].sections.flatMap((s) => s.stations);
  EM.ui.fmtDate = date; EM.ui.n = n;

  /* ---------------- station sheet ---------------- */
  const LOOP = [['لماذا يهمني؟', 'Why it matters'], ['المفهوم بيدك', 'The idea, hands-on'], ['مثال محلول يتلاشى', 'Fading worked example'], ['تدريب موجّه', 'Guided practice'], ['تدريب مستقل', 'Independent practice'], ['جولة الإصلاح', 'Fix round'], ['ملخص المحطة', 'Summary']];
  function prevOpen(st) { const all = allStations(); const i = all.findIndex((s) => s.id === st.id); for (let k = i - 1; k >= 0; k--) if (!['COMPLETED', 'MASTERED'].includes(all[k].state)) return all[k]; return null; }
  function target(st) {
    if (st.go) return { go: st.go, params: st.params || {} };
    return { LEARN: { go: 'lesson' }, PRACTICE: { go: 'smart-review', params: { mode: 'practice' } }, CHALLENGE: { go: 'composite' }, FIX: { go: 'fix-round' }, REVIEW: { go: 'smart-review' },
      QUIZ: { go: 'quiz' }, UNIT_TEST: { go: 'quiz', params: { mode: 'unit' } }, GAME: { go: 'game-intro', params: { g: st.game || (EM.state.stage === 'bac' ? 'G4' : 'G2') } }, MILESTONE: { go: 'milestone' } }[st.kind] || { go: 'lesson' };
  }
  const goAttr = (o) => `data-close data-go="${o.go}" data-params='${JSON.stringify(o.params || {})}'`;
  const readinessGain = () => D.readinessGain();
  function stationBody(st) {
    const k = st.kind, s = st.state, tg = target(st), bac = EM.state.stage === 'bac';
    const meta = `<div class="row cap muted ss-meta">${st.minutes ? `<span>${icon('clock', 14)} ${n(st.minutes)} ${t('د', 'min')}</span>` : ''}<span>${icon('star', 14)} +${n(10)} XP</span>${bac && ['LEARN', 'PRACTICE', 'QUIZ', 'UNIT_TEST', 'CHALLENGE', 'FIX'].includes(k) ? `<span>${icon('target', 14)} ${M.pct(readinessGain(), 1)} ${t('جاهزية متوقعة', 'expected readiness')}</span>` : ''}</div>`;
    if (s === 'LOCKED') {
      const p = prevOpen(st);
      const why = st.why ? t(st.why.ar, st.why.en) : p ? t(`أكمل «${p.ar}» أولًا. القفل ليس عقوبة: هذه المحطة تبني عليها.`, `Finish “${p.en}” first. The lock isn't a penalty: this station builds on it.`) : t('تُفتح بعد المحطة السابقة.', 'Opens after the previous station.');
      if (k === 'MILESTONE') return `<div class="banner">${icon('lock', 18)}<span>${t('تنكشف حين تكمل الوحدة: وردة الوحدة تكتمل بتلات بعدد محطاتها.', 'Revealed when you finish the unit: the unit rosette fills one petal per station.')}</span></div><div class="ms-prev">${ui.rewardMark ? ui.rewardMark(0, 8, 120) : ''}</div>`;
      return `<div class="banner">${icon('lock', 18)}<span>${why}</span></div>
        ${['LEARN', 'PRACTICE', 'QUIZ', 'CHALLENGE'].includes(k) ? `<p class="b2 muted">${t('تعرف هذا مسبقًا؟ اختبار تخطٍّ: 8 أسئلة صعبة، والنجاح من 90%، ومحاولة واحدة كل 24 ساعة.', 'Already know this? A test-out: 8 hard questions, pass at 90%, one attempt every 24 h.')}</p>
        ${btn(t('اختبر نفسك لتتخطى', 'Test out to skip'), { kind: 'quiet', block: true, icon: 'bolt', attrs: goAttr({ go: 'quiz', params: { mode: 'testout' } }) })}` : ''}`;
    }
    if (s === 'IN_PROGRESS') return `<div class="ip"><div class="row"><b class="b1 grow">${t('توقفت في منتصف المحطة', 'You stopped halfway')}</b><span class="num cap">${Math.round((st.progress || .5) * 100)}%</span></div><span class="bar"><i style="width:${(st.progress || .5) * 100}%"></i></span>
      <p class="cap muted">${t('محفوظة على الجهاز، حتى لو أُغلق التطبيق. تكمل من السؤال نفسه.', 'Saved on the phone, even if the app was closed. You resume at the same question.')}</p></div>${meta}
      <div class="col" style="gap:8px">${btn(t('تابع من حيث توقفت', 'Resume where you left off'), { block: true, attrs: goAttr(k === 'CHALLENGE' ? { go: 'composite' } : tg) })}${btn(t('ابدأ من جديد', 'Start over'), { kind: 'ghost', block: true, attrs: goAttr(tg) })}</div>`;
    if (s === 'COMPLETED' || s === 'MASTERED') {
      const mast = s === 'MASTERED';
      return `<div class="card done-card"><div class="row" style="gap:12px">${mast ? `<span class="mmark">${ui.masteryMark ? ui.masteryMark(4, 44) : '●'}</span>` : `<span class="oc-ic">${icon('check', 22)}</span>`}
        <div class="grow"><b class="b1">${mast ? t('متقنة: كل مهاراتها في «متقن»', 'Mastered: every skill at “mastered”') : t('مكتملة', 'Completed')}${st.score ? ` · ${n(st.score)}` : ''}</b>
        <div class="cap muted">${mast ? t('المراجعة القادمة بعد 6 أيام. إن تعثرت فيها ينزل المستوى درجة واحدة فقط.', 'Next review in 6 days. Missing it lowers the level by one step only.') : t('تصبح «متقنة» بعد اختبار الوحدة أو اختبار التخطي.', 'Becomes “mastered” after the unit test or a test-out.')}</div></div></div></div>
        <div class="col" style="gap:8px;margin-top:12px">${btn(t('تدرّب مرة أخرى', 'Practise again'), { kind: 'quiet', block: true, attrs: goAttr(tg) })}${btn(t('راجع إجاباتك', 'Review your answers'), { kind: 'ghost', block: true, attrs: goAttr({ go: 'notebook' }) })}</div>
        <p class="cap muted">${t('التدريب الإضافي يكسب XP، لكنه لا يرفع الإتقان إلا بأدلة جديدة مستقلة.', 'Extra practice earns XP; mastery only moves with new independent evidence.')}</p>`;
    }
    /* AVAILABLE · CURRENT · REVIEW_DUE */
    const intro = {
      LEARN: `<ol class="loop">${LOOP.map(([a, e], i) => `<li class="${st.progress && i < 2 ? 'done' : ''}"><i>${i + 1}</i>${t(a, e)}</li>`).join('')}</ol>`,
      PRACTICE: `<p class="b1">${t('8–12 سؤالًا مختلطًا من مهارات هذا البحث، بصعوبة تتكيف معك (هدف نجاح ≈ 80%).', '8–12 mixed questions from this section, adapting to you (≈ 80% success target).')}</p>`,
      CHALLENGE: `<p class="b1">${t('مسألة متعددة الخطوات بمستوى «تحليل». يمكنك تخطيها.', 'A multi-step problem at “analysis” level. You can skip it.')}</p>
        <div class="card energy-mode"><div class="row" style="gap:10px"><span class="oc-ic">${icon('bolt', 20)}</span><div class="grow"><b class="b1">${t('وضع النخبة (اختياري)', 'Elite mode (optional)')}</b><div class="cap muted">${t('أصعب، ويكلّف طاقة واحدة. التعلّم نفسه لا يكلّف طاقة أبدًا.', 'Harder, costs 1 energy. Learning itself never costs energy.')}</div></div><span class="chip">${icon('bolt', 14)} ${n(1)}</span></div></div>`,
      FIX: `<p class="b1">${t(`${n(st.count || 5)} أخطاء حقيقية لك تعود بنسخ جديدة. الخطأ لا يُصلح إلا بإجابة صحيحة على نسخة جديدة.`, `${st.count || 5} of your real mistakes come back as new versions. A mistake is fixed only on a new version.`)}</p>
        <ul class="mini-list">${(D.mistakes[EM.state.stage] || []).filter((m) => m.status === 'open').slice(0, 3).map((m) => `<li>${icon('wrench', 14)} ${t(m.miscAr, m.miscEn)} <span class="cap muted">· ${t(m.skill[0], m.skill[1])}</span></li>`).join('')}</ul>`,
      REVIEW: `<p class="b1">${t('مهارات حان موعدها كي لا تُنسى. ثلاث دقائق الآن توفّر درسًا كاملًا لاحقًا.', 'Skills due so they don’t fade. Three minutes now saves a whole lesson later.')}</p>
        <ul class="mini-list">${D.reviews[EM.state.stage].filter((r) => r[2] <= 0).map((r) => `<li>${icon('refresh', 14)} ${t(r[0], r[1])} <span class="cap muted">· ${t('التذكّر المتوقع', 'predicted recall')} ${M.pct(Math.round(r[3] * 100))}</span></li>`).join('')}</ul>`,
      QUIZ: `<ul class="rules">${[['6–10 أسئلة بلا تلميح', '6–10 questions, no hints'], ['تراجع إجاباتك قبل التسليم', 'Review your answers before submitting'], ['المحاولة نهائية، وتُحفظ كل محاولة', 'Attempts are final and all are kept']].map(([a, e]) => `<li>${icon('check', 14)} ${t(a, e)}</li>`).join('')}</ul>`,
      UNIT_TEST: `<ul class="rules">${[['12–20 سؤالًا من كل الوحدة', '12–20 questions from the whole unit'], ['80% فأكثر تمنح «متقن» لمهاراتها', '80%+ gives “mastered” for its skills'], ['بلا تلميح، والمحاولة نهائية', 'No hints; the attempt is final']].map(([a, e]) => `<li>${icon('check', 14)} ${t(a, e)}</li>`).join('')}</ul>`,
      GAME: `<p class="b1">${t('الرياضيات هي آلية اللعب: كل حركة عملية حقيقية. وضع هادئ بلا مؤقت افتراضيًا، والنجوم للدقة لا للسرعة.', 'The maths is the mechanic: every move is a real operation. Calm mode (no timer) by default; stars for accuracy, not speed.')}</p>`,
      MILESTONE: `<div class="ms-prev">${ui.rewardMark ? ui.rewardMark(8, 8, 120) : ''}</div>`,
    }[k] || '';
    const cta = s === 'REVIEW_DUE' ? t('ابدأ المراجعة', 'Start review') : k === 'GAME' ? t('إلى اللعبة', 'To the game') : k === 'MILESTONE' ? t('اكشف الوردة', 'Reveal the rosette') : st.progress ? t('تابع', 'Continue') : t('ابدأ', 'Start');
    return `${intro}${meta}${btn(cta, { block: true, attrs: goAttr(tg) })}`;
  }
  function openStation(st) {
    const k = D.kinds[st.kind];
    return ui.sheet(`<div class="row" style="gap:12px"><span class="ss-nd">${nodeHTML(st, 52)}</span><div class="grow"><small class="cap muted">${kindName(st.kind)} · ${stName(st.state)}</small><b class="h1" style="display:block">${t(st.ar, st.en)}</b></div></div>
      <div class="ss-body">${stationBody(st)}</div>`);
  }
  EM.ui.openStation = openStation; EM.ui.stationTarget = target;

  /* the same node drawing as the path, usable anywhere (sheet header, catalogue) */
  const KIND_IC = (st) => st.state === 'LOCKED' ? 'lock' : st.state === 'MASTERED' ? 'star' : st.state === 'COMPLETED' ? 'check' : D.kinds[st.kind].icon;
  function nodeHTML(st, s) { const d = EM.state.dir;
    return `<span class="nd nd-${d} s-${st.state} k-${st.kind}" style="position:relative;left:auto;top:auto;width:${s}px;height:${s}px;--p:${st.progress || 0}">${d === 'C' ? ui.starSVG(st.state) : ''}<span class="nd-i">${icon(KIND_IC(st), Math.round(s * .42))}</span></span>`; }
  EM.ui.nodeHTML = nodeHTML;

  /* ---------------- units sheet ---------------- */
  function unitsSheet(onPick) {
    const st = EM.state.stage, cur = D.path[st].unit.n;
    const close = ui.sheet(`<b class="h1">${t('الوحدات', 'Units')}</b><p class="cap muted" style="margin:2px 0 10px">${st === 'bac' ? t('الوزن في الامتحان توضيحي حتى يُحسم D-011.', 'Exam weights are illustrative until D-011.') : t('كتابا الجبر والهندسة للصف التاسع.', 'The grade 9 algebra and geometry books.')}</p>
      ${D.curriculum[st].map((g) => `<h3 class="h2" style="margin:12px 0 6px">${t(g.ar, g.en)}</h3><div class="col" style="gap:6px">${g.units.map((u) => { const has = !!u.path, on = u.n === cur;
        return `<button class="card urow2 ${on ? 'on' : ''} ${has ? '' : 'prep'}" ${has ? `data-unit="${u.path}"` : 'disabled'}><span class="un num">${u.n}</span><span class="grow"><b class="b1">${t(u.ar, u.en)}</b><br><span class="cap muted">${n(u.lessons.length)} ${t('دروس', 'lessons')}${u.weight ? ` · ${t('الوزن', 'weight')} ${M.pct(u.weight)}` : ''}${has ? '' : ` · ${t('قيد الإعداد', 'in preparation')}`}</span></span>
          ${on ? `<span class="tag">${t('الحالية', 'Current')}</span>` : ''}${ui.ring(Math.round(u.progress * 100), 40, `<small class="num" style="font-size:10px">${Math.round(u.progress * 100)}</small>`, 4)}</button>`; }).join('')}</div>`).join('')}
      <p class="cap muted" style="margin-top:12px">${t('الوحدات بلا محتوى منشور لا تظهر في المسار، وتبقى هنا بعلامة «قيد الإعداد».', 'Units without published content never appear on the path; they stay here marked “in preparation”.')}</p>`);
    document.querySelectorAll('.sheet [data-unit]').forEach((b) => b.addEventListener('click', () => { D.unitPath[EM.state.stage] = b.dataset.unit; EM.feedback('tap'); close(); onPick ? onPick() : EM.reset('home', {}, 'fade'); }));
    return close;
  }
  EM.ui.unitsSheet = unitsSheet;

  /* ---------------- catalogue: every kind × every state ---------------- */
  const KINDS = ['LEARN', 'PRACTICE', 'CHALLENGE', 'FIX', 'REVIEW', 'QUIZ', 'UNIT_TEST', 'GAME', 'MILESTONE'];
  const STATES = ['LOCKED', 'AVAILABLE', 'CURRENT', 'IN_PROGRESS', 'COMPLETED', 'MASTERED', 'REVIEW_DUE'];
  EM.screen('path-states', { title: 'كل أنواع المحطات وحالاتها', group: 'path',
    render: () => `${ui.status()}${ui.top({ title: t('أنواع المحطات وحالاتها', 'Station kinds & states'), sub: t('§5.1 × §5.2 · انقر أي محطة لترى ورقتها', '§5.1 × §5.2 · tap any station for its sheet') })}<div class="body">
      <div class="card ps-legend b2">${t('الحالة تُقرأ بالشكل لا باللون وحده: مقفلة = إطار باهت وقفل، متاحة = إطار، الحالية = ممتلئة ونابضة، قيد التقدم = امتلاء جزئي، مكتملة = علامة صح، متقنة = ذهب ونجمة، مراجعة = حلقة برتقالية.', 'State reads by shape, not colour alone: locked = faint + lock, available = outline, current = filled + pulse, in progress = partial fill, completed = check, mastered = gold + star, review = orange ring.')}</div>
      <div class="ps-scroll" role="region" tabindex="0" aria-label="${t('جدول الأنواع والحالات، يُمرَّر أفقيًا', 'Kinds × states table, scrolls sideways')}"><div class="ps-grid" style="--cols:${STATES.length}"><span></span>${STATES.map((s) => `<small class="ps-h">${stName(s)}</small>`).join('')}
      ${KINDS.map((k) => `<small class="ps-k">${kindName(k)}</small>${STATES.map((s) => { const ok = !(k === 'REVIEW' && ['IN_PROGRESS'].includes(s)) && !(k === 'MILESTONE' && ['IN_PROGRESS', 'REVIEW_DUE'].includes(s));
        return ok ? `<button class="ps-c" data-k="${k}" data-s="${s}" aria-label="${kindName(k)} · ${stName(s)}">${nodeHTML({ kind: k, state: s, progress: .5, id: 'x' }, 34)}</button>` : '<span class="ps-na" title="—">·</span>'; }).join('')}`).join('')}</div></div>
      <p class="cap muted">${t('«·» = تركيبة لا تحدث: محطة المراجعة لا تُحفظ في منتصفها (3 دقائق)، والمعلم يُكشف مرة واحدة.', '“·” = a combination that never occurs: a review is too short to pause, and a milestone is revealed once.')}</p>
      <h3 class="h2">${t('الامتحان التجريبي', 'Mock exam')}</h3><p class="b2 muted">${t('ليس على المسار: يُفتح من «الامتحان» في رئيسية البكالوريا (§5.1).', 'Not on the path: it opens from “Exam” on the Bac home (§5.1).')}</p>
      ${btn(t('ورقة المحطة الحالية', 'Current station sheet'), { kind: 'quiet', block: true, attrs: 'data-cur' })}</div>`,
    mount(el) {
      el.querySelectorAll('.ps-c').forEach((b) => b.addEventListener('click', () => { const k = b.dataset.k, s = b.dataset.s;
        const real = allStations().find((x) => x.kind === k && x.state === s);
        openStation(real || { id: 'demo', kind: k, state: s, ar: `${kindName(k)} (مثال)`, en: `${kindName(k)} (example)`, minutes: 6, progress: s === 'IN_PROGRESS' ? .5 : 0, count: 5, score: '8/10' }); }));
      el.querySelector('[data-cur]').addEventListener('click', () => openStation(allStations().find((x) => x.state === 'CURRENT')));
      const p = EM.current().params || {}; if (p.open) setTimeout(() => { const [k, s] = String(p.open).split('.'); const real = allStations().find((x) => x.kind === k && x.state === s); openStation(real || { id: 'demo', kind: k, state: s, ar: kindName(k), en: kindName(k), minutes: 6, progress: .5, count: 5 }); }, 200);
    } });

  /* ---------------- today's mission ---------------- */
  EM.screen('today', { title: 'مهمة اليوم', group: 'path',
    render: () => { const bac = EM.state.stage === 'bac', s = D.students[EM.state.stage], cur = allStations().find((x) => x.state === 'CURRENT');
      const wk = `<div class="week">${['س', 'ح', 'ن', 'ث', 'ر', 'خ', 'ج'].map((d, k) => `<span class="wd ${s.week && s.week[k] ? 'on' : ''} ${k === 5 ? 'today' : ''}"><i></i><small>${t(d, 'SSMTWTF'[k])}</small></span>`).join('')}</div>`;
      const missions = bac ? [['جلسة: ' + cur.ar, 'Session: ' + cur.en, 0, 'learn', 9, D.GEM_MISSION], ['مراجعة: النهايات عند اللانهاية', 'Review: limits at ∞', 1, 'refresh', 4, D.GEM_MISSION], ['أصلح خطأين في إشارة المشتق', 'Fix two sign-of-f′ mistakes', 0, 'wrench', 5, D.GEM_MISSION]]
        : [['أكمل محطة: ' + cur.ar, 'Finish a station: ' + cur.en, 0, 'learn', 6, D.GEM_MISSION], ['راجع مهارة مستحقة', 'Review a due skill', 1, 'refresh', 3, D.GEM_MISSION], ['أصلح خطأين', 'Fix two mistakes', 0, 'wrench', 4, D.GEM_MISSION]];
      const done = missions.filter((m) => m[2]).length;
      return `${ui.status()}${ui.top({ title: bac ? t('خطة اليوم', 'Today’s plan') : t('مهمة اليوم', 'Today’s mission'), sub: date(D.today, true) })}<div class="body">
        <div class="card framed td-hero"><div class="row" style="gap:14px">${ui.rewardMark ? ui.rewardMark(done, 3, 86) : ''}<div class="grow"><b class="h1">${n(done)}/${n(3)} ${t('اليوم', 'today')}</b>
          <div class="cap muted">${bac ? t('مأخوذة من خطتك العكسية لهذا الأسبوع.', 'Taken from your reverse plan for this week.') : t('كل مهمة مرتبطة بالتعلم، لا بفتح التطبيق.', 'Every mission is about learning, never about opening the app.')}</div></div></div></div>
        <ol class="missions">${missions.map(([a, e, d, ic, m, g]) => `<li class="card ${d ? 'done' : ''}"><span class="oc-ic">${icon(d ? 'check' : ic, 20)}</span><span class="grow"><b class="b1">${t(a, e)}</b><br><span class="cap muted">${icon('clock', 12)} ${n(m)} ${t('د', 'min')} · ${icon('gem', 12)} +${n(g)}</span></span>${d ? `<span class="tag">${t('أُنجزت', 'Done')}</span>` : `<button class="chip" data-go="${ic === 'learn' ? 'lesson' : ic === 'refresh' ? 'smart-review' : 'fix-round'}">${t('ابدأ', 'Start')}</button>`}</li>`).join('')}</ol>
        ${bac ? `<div class="card rhythm"><div class="row"><b class="h2 grow">${t('إيقاعك الأسبوعي', 'Weekly rhythm')}</b><b class="num">${n(s.rhythm)}</b></div><p class="cap muted">${t('هدفك 5 جلسات في الأسبوع. لا سلسلة يومية في البكالوريا: ضغط الامتحان يكفي (D-004).', 'Your goal is 5 sessions a week. No daily streak for the Bac: the exam is pressure enough (D-004).')}</p>${wk}</div>`
          : `<div class="card rhythm"><div class="row" style="gap:10px"><span class="oc-ic flame">${icon('flame', 20)}</span><b class="h2 grow">${t(`${s.streak} أيام متتالية`, `${s.streak}-day streak`)}</b><span class="chip">${icon('shield', 14)} ${n(s.shields)}</span></div>
            <p class="cap muted">${t('يوم دراسة = محطة واحدة أو مراجعة واحدة. معك درعان هذا الشهر: إن فاتك يوم يحميان السلسلة تلقائيًا، بلا لوم.', 'A study day = one station or one review. You have two shields this month: miss a day and they protect the streak, no guilt.')}</p>${wk}</div>`}
        <p class="cap muted">${t(`سقف الجواهر اليومي ${n(40)} (حصلت على ${n(s.gemsToday)}) والأسبوعي ${n(150)}. الجواهر للتخصيص فقط، لا تشتري محتوى.`, `Daily gem cap ${40} (you have ${s.gemsToday}); weekly ${150}. Gems are for customisation only, never content.`)}</p></div>${ui.nav('home')}`; } });

  /* ---------------- Bac skills map ---------------- */
  function skillsMapHTML() {
    const U = D.units('bac'), W = 357; const rows = [[1, 2], [4, 3], [5, 7], [6], [8, 11, 13], [9, 12, 14], [10]];
    const pos = {}, lw = {}; rows.forEach((r, ri) => r.forEach((un, ci) => { pos[un] = [r.length === 1 ? W / 2 : W * (ci + 0.5) / r.length, 46 + ri * 96]; lw[un] = r.length === 3 ? 112 : 150; }));
    const H = 46 + rows.length * 96;
    const top = [...U].sort((a, b) => D.priority(b) - D.priority(a)).slice(0, 2).map((u) => u.n);
    const edges = U.flatMap((u) => D.pres(u).map((pn) => { const [x1, y1] = pos[pn], [x2, y2] = pos[u.n]; const ok = D.units('bac').find((q) => q.n === pn).progress >= 0.6;
      return `<path d="M${x1} ${y1} C${x1} ${(y1 + y2) / 2} ${x2} ${(y1 + y2) / 2} ${x2} ${y2}" class="sm-e ${ok ? 'ok' : ''}"/>`; })).join('');
    const nodes = U.map((u) => { const [x, y] = pos[u.n], r = 15 + u.weight * 1.15, hot = top.includes(u.n), ready = D.unitReady(u);
      return `<g class="sm-n ${hot ? 'hot' : ''} ${ready ? '' : 'lock'}" transform="translate(${x} ${y})" data-u="${u.n}" tabindex="0" role="button" aria-label="${t(u.ar, u.en)}">
        <circle r="${r + 7}" class="sm-hit"/><circle r="${r}" class="sm-bg"/><circle r="${r}" class="sm-fg" stroke-dasharray="${(2 * Math.PI * r * u.progress).toFixed(1)} 999" transform="rotate(-90)"/>
        <text y="5" class="sm-p">${Math.round(u.progress * 100)}</text></g>`; }).join('');
    const labels = U.map((u) => { const [x, y] = pos[u.n], r = 15 + u.weight * 1.15; return `<div class="sm-l" style="left:${x - lw[u.n] / 2}px;width:${lw[u.n]}px;top:${y + r + 3}px">${t(u.ar, u.en)}</div>`; }).join('');
    return `<div class="sm" style="height:${H}px"><svg width="${W}" height="${H}" class="sm-svg">${edges}${nodes}</svg>${labels}</div>`;
  }
  EM.ui.skillsMapHTML = skillsMapHTML;
  EM.screen('skills-map', { title: 'خريطة المهارات (بكالوريا)', group: 'path',
    render: () => { EM.forceStage('bac'); const U = D.units('bac'); const top = [...U].sort((a, b) => D.priority(b) - D.priority(a)).slice(0, 3);
      return `${ui.status()}${ui.top({ title: t('خريطة المهارات', 'Skills map'), sub: t(`جاهزيتك ${D.readiness()}%`, `Readiness ${D.readiness()}%`).replace(/(\d+)%/, (m) => M.pct(parseInt(m, 10))) })}<div class="body">
        <p class="b2 muted" style="margin-top:0">${t('حجم الدائرة = وزن الوحدة في الامتحان، والقوس = إتقانك الحقيقي، والسهم = «تحتاج قبلها». المضيئة = أعلى أثر تستطيع البدء به الآن.', 'Circle size = exam weight, arc = your real mastery, arrow = “needs first”. Highlighted = highest impact you can start now.')}</p>
        ${skillsMapHTML()}
        <div class="card"><b class="h2">${t('أعلى أثر الآن', 'Highest impact now')}</b><ol class="prio">${top.map((u) => `<li><b>${t(u.ar, u.en)}</b> <span class="cap muted">${t('الوزن', 'weight')} ${M.pct(u.weight)} · ${t('الإتقان', 'mastery')} ${M.pct(Math.round(u.progress * 100))} · ${t('الأثر', 'impact')} ${n((D.priority(u)).toFixed(1))}</span></li>`).join('')}</ol>
        <p class="cap muted" style="margin:0">${t('الأثر = الوزن × ما ينقصك، فقط للوحدات التي أتقنت متطلبها بنسبة 60% فأكثر. الأوزان توضيحية حتى D-011.', 'Impact = weight × what’s missing, only for units whose prerequisite is ≥ 60%. Weights are illustrative until D-011.')}</p></div></div>${ui.nav('home')}`; },
    mount(el) { el.querySelectorAll('.sm-n').forEach((g) => g.addEventListener('click', () => { const u = D.units('bac').find((q) => q.n === Number(g.dataset.u)); EM.feedback('tap');
      ui.sheet(`<b class="h1">${t(u.ar, u.en)}</b><p class="b2 muted">${n(u.lessons.length)} ${t('دروس', 'lessons')} · ${t('الوزن', 'weight')} ${M.pct(u.weight)} · ${t('الإتقان', 'mastery')} ${M.pct(Math.round(u.progress * 100))}</p>
        <ol class="mini-list num-list">${u.lessons.map((l) => `<li>${l}</li>`).join('')}</ol>${D.unitReady(u) ? '' : ((need) => `<div class="banner">${icon('lock', 18)}<span>${t(`ابدأ بعد أن تبلغ ${need.map((q) => `«${q.ar}»`).join(' و')} 60%.`, `Start once ${need.map((q) => `“${q.en}”`).join(' and ')} reach 60%.`)}</span></div>`)(D.pres(u).map((pn) => D.units('bac').find((q) => q.n === pn)).filter((q) => q.progress < 0.6))}
        ${u.path ? btn(t('افتح مسار الوحدة', 'Open the unit path'), { block: true, attrs: `data-close data-unitgo="${u.path}"` }) : `<p class="cap muted">${t('مسار هذه الوحدة قيد الإعداد في النموذج.', 'This unit’s path is in preparation in the prototype.')}</p>`}`);
      const b = document.querySelector('.sheet [data-unitgo]'); if (b) b.addEventListener('click', () => { D.unitPath.bac = b.dataset.unitgo; EM.reset('home', {}, 'fade'); }); })); } });

  /* ---------------- reverse plan (pure function) ---------------- */
  function compilePlan(perWeek) {
    const U = D.units('bac').map((u) => Object.assign({}, u)); const weeks = Math.floor(D.daysLeft() / 7), finalBlock = 3, learnWeeks = weeks - finalBlock;
    const need = (u) => (u.progress >= 0.85 ? 1 : Math.ceil(u.lessons.length * 1.5 * (1 - u.progress)) + 1); /* sessions ≈ 40 min; +1 = unit test */
    const cap = Math.max(1, perWeek - 1); /* one session a week is kept for spaced review and fixing */
    const shortMocks = [8, 16];
    /* a prerequisite with work left is scheduled before what needs it; only a nearly mastered one (≥ 85%) counts as done */
    const done = new Set(U.filter((u) => u.progress >= 0.85).map((u) => u.n)); const order = []; const left = U.slice();
    while (left.length) { const ready = left.filter((u) => D.pres(u).every((pn) => done.has(pn) || order.some((o) => o.n === pn)));
      ready.sort((a, b) => b.weight * (1 - b.progress) / need(b) - a.weight * (1 - a.progress) / need(a)); /* impact per session */ const pick = ready[0] || left[0]; order.push(pick); left.splice(left.indexOf(pick), 1); }
    let week = 1, used = 0; const rows = [];
    for (const u of order) { let k = need(u), start = null, end = null;
      while (k > 0 && week <= learnWeeks) { const room = cap - (shortMocks.includes(week) ? 1 : 0) - used; if (room <= 0) { week++; used = 0; continue; }
        if (start === null) start = week; const take = Math.min(room, k); k -= take; used += take; end = week; if (used >= cap - (shortMocks.includes(week) ? 1 : 0)) { week++; used = 0; } }
      rows.push({ u, need: need(u), start, end, fits: k === 0, missing: k }); }
    const coveredW = rows.filter((r) => r.fits).reduce((s, r) => s + r.u.weight, 0), total = rows.reduce((s, r) => s + r.u.weight, 0);
    return { weeks, learnWeeks, finalBlock, rows, cap, perWeek, coverage: Math.round(coveredW / total * 100), needTotal: rows.reduce((s, r) => s + r.need, 0), shortMocks };
  }
  EM.ui.compilePlan = compilePlan;
  function planHTML(perWeek) {
    const P = compilePlan(perWeek), W = P.weeks; const wk0 = D.today; const wkDate = (w) => date(addDays(wk0, (w - 1) * 7));
    const cell = 100 / W;
    const bars = P.rows.map((r) => `<div class="gt-r ${r.fits ? '' : 'miss'}"><span class="gt-l">${t(r.u.ar, r.u.en)}</span><span class="gt-t">${r.start ? `<i style="inset-inline-start:${(r.start - 1) * cell}%;width:${(r.end - r.start + 1) * cell}%"></i>` : ''}${r.fits ? '' : `<em>${t('لا تتسع', 'doesn’t fit')}</em>`}</span></div>`).join('');
    const marks = `<div class="gt-r gt-final"><span class="gt-l">${t('امتحانات تجريبية ومراجعة شاملة', 'Mock exams & full review')}</span><span class="gt-t"><i style="inset-inline-start:${(W - P.finalBlock) * cell}%;width:${P.finalBlock * cell}%"></i>${P.shortMocks.map((w) => `<b class="gt-m" style="inset-inline-start:${(w - 1) * cell}%" title="mock"></b>`).join('')}</span></div>`;
    const thisWeek = P.rows.filter((r) => r.start === 1).map((r) => t(r.u.ar, r.u.en));
    const fullAt = [perWeek + 1, perWeek + 2, perWeek + 3, perWeek + 4].find((k) => k <= 7 && compilePlan(k).coverage === 100);
    const warn = P.coverage < 100 ? `<div class="banner warn">${icon('info', 18)}<span>${t(`بهذا الإيقاع تغطي ${M.pct(P.coverage)} من وزن الامتحان قبل حزيران، والخطة تبدأ بالأعلى أثرًا. ${fullAt ? `لتغطية كل الوحدات تحتاج ${n(fullAt)} جلسات في الأسبوع.` : 'حتى 7 جلسات في الأسبوع لا تغطي كل شيء؛ ركّز على الأعلى أثرًا.'}`, `At this pace you cover ${P.coverage}% of the exam weight before June; the plan starts with the highest impact. ${fullAt ? `To cover every unit you need ${fullAt} sessions a week.` : 'Even 7 sessions a week don’t cover everything; focus on the highest impact.'}`)}</span></div>`
      : `<div class="banner ok">${icon('check', 18)}<span>${t(`تتسع كل الوحدات، ويبقى ${n(P.learnWeeks * P.cap - P.needTotal)} جلسة احتياطية.`, `Every unit fits, with ${P.learnWeeks * P.cap - P.needTotal} spare sessions.`)}</span></div>`;
    return `<div class="card plan-head"><div class="row"><div class="grow"><small class="cap muted">${t('الامتحان', 'Exam')}</small><b class="h2" style="display:block">${date(D.examDate, true)} · ${n(D.daysLeft())} ${t('يومًا', 'days')}</b></div><button class="chip" data-go="pace">${icon('gear', 14)} ${t('الإيقاع', 'Pace')}</button></div>
      <div class="pw" role="group" aria-label="${t('جلسات في الأسبوع', 'Sessions per week')}">${[3, 4, 5, 6, 7].map((k) => `<button class="chip ${k === perWeek ? 'on' : ''}" data-pw="${k}">${n(k)}</button>`).join('')}<span class="cap muted">${t('جلسات/أسبوع · 40 د', 'sessions/week · 40 min')}</span></div></div>
      ${warn}
      <div class="card gt"><div class="gt-axis"><span>${wkDate(1)}</span><span>${date(D.examDate)}</span></div>${bars}${marks}<p class="cap muted" style="margin:8px 0 0">${t('◆ امتحان تجريبي قصير. الترتيب: المتطلبات أولًا، ثم الأعلى أثرًا لكل جلسة. جلسة كل أسبوع محجوزة للمراجعة والإصلاح.', '◆ short mock exam. Order: prerequisites first, then highest impact per session. One session a week is kept for review and fixing.')}</p></div>
      <div class="card now"><b class="h2">${t('هذا الأسبوع', 'This week')}</b><div class="row" style="flex-wrap:wrap;gap:6px;margin-top:8px">${thisWeek.map((x) => ui.chip(x)).join('')}${ui.chip(t('مراجعة وإصلاح', 'Review & fix'), { icon: 'refresh' })}</div></div>
      <p class="cap muted">${t('الخطة تُعاد حسابها كل أسبوع من إتقانك الحقيقي: إن أتقنت وحدة أسرع تتقدم البقية، وإن تعثرت تُضاف مراجعة.', 'The plan is recomputed weekly from your real mastery: master a unit faster and the rest move up; stumble and a review is added.')}</p>`;
  }
  EM.ui.planHTML = planHTML;
  EM.screen('bac-plan', { title: 'الخطة العكسية (بكالوريا)', group: 'path',
    render: (p) => { EM.forceStage('bac'); return `${ui.status()}${ui.top({ title: t('خطتك حتى الامتحان', 'Your plan to the exam'), sub: t('خطة عكسية من تاريخ الامتحان', 'A reverse plan from exam day') })}<div class="body plan-body">${planHTML(Number(p.pw) || D.students.bac.sessionsWeek)}</div>${ui.nav('home')}`; },
    mount(el) { const wire = () => el.querySelectorAll('[data-pw]').forEach((b) => b.addEventListener('click', () => { D.students.bac.sessionsWeek = Number(b.dataset.pw); EM.feedback('tap'); const body = el.querySelector('.plan-body'); body.innerHTML = planHTML(D.students.bac.sessionsWeek); ui.bind(body); wire(); }));
      wire(); } });

  /* ---------------- pace ---------------- */
  EM.screen('pace', { title: 'الإيقاع والهدف', group: 'path',
    render: () => { const bac = EM.state.stage === 'bac', s = D.students[EM.state.stage];
      const opt = (key, list, cur) => `<div class="pw" data-key="${key}">${list.map(([v, a, e]) => `<button class="chip ${v === cur ? 'on' : ''}" data-v="${v}">${t(a, e)}</button>`).join('')}</div>`;
      return `${ui.status()}${ui.top({ title: t('إيقاعك', 'Your pace') })}<div class="body pace">
        <p class="b1 muted" style="margin-top:0">${t('تختار الإيقاع، والتطبيق يتكيف: لا يرفع الصعوبة أكثر من درجة في المحطة، ولا ينزل تحت «التدريب الموجّه».', 'You choose the pace; the app adapts: never more than one difficulty step per station, never below guided practice.')}</p>
        ${bac ? `<label class="h2">${t('تاريخ الامتحان', 'Exam date')}</label><div class="card row"><span class="oc-ic">${icon('calendar', 20)}</span><b class="grow b1">${date(D.examDate, true)}</b><span class="cap muted">${t('تقريبي · عدّله حين يُعلن', 'approximate · edit when announced')}</span></div>
          <label class="h2">${t('جلسات في الأسبوع', 'Sessions per week')}</label>${opt('pw', [[3, '3', '3'], [4, '4', '4'], [5, '5', '5'], [6, '6', '6'], [7, '7', '7']], s.sessionsWeek)}
          <label class="h2">${t('مدة الجلسة', 'Session length')}</label>${opt('min', [[25, '25 د', '25 min'], [40, '40 د', '40 min'], [60, '60 د', '60 min']], s.minutes)}
          <div class="pace-out"></div>`
        : `<label class="h2">${t('هدفك اليومي', 'Daily goal')}</label>${opt('goal', [[1, 'محطة واحدة · 6 د', '1 station · 6 min'], [2, 'محطتان · 12 د', '2 stations · 12 min'], [3, '3 محطات · 20 د', '3 stations · 20 min']], s.dailyGoal)}
          <label class="h2">${t('أيام الدراسة', 'Study days')}</label>${opt('days', [[4, '4 من 7', '4 of 7'], [5, '5 من 7', '5 of 7'], [7, 'كل يوم', 'Every day']], 5)}
          ${(() => { const rem = D.path.g9.sections.flatMap((x) => x.stations).filter((x) => !['COMPLETED', 'MASTERED'].includes(x.state)).length, per = (s.dailyGoal || 1) * 5, wk = Math.max(1, Math.ceil(rem / per));
            return `<div class="card"><b class="b1">${t(`بهذا الإيقاع تنهي «الأعداد الحقيقية والكسور» خلال ${wk === 1 ? 'أسبوع' : wk === 2 ? 'أسبوعين' : `${wk} أسابيع`} تقريبًا.`, `At this pace you finish “Real numbers & fractions” in about ${wk} week${wk > 1 ? 's' : ''}.`)}</b><p class="cap muted" style="margin:4px 0 0">${t(`التقدير من عدد المحطات الباقية (${rem})، و${per} محطات في الأسبوع.`, `Estimated from the remaining stations (${rem}) at ${per} stations a week.`)}</p></div>`; })()}`}
        <label class="h2">${t('التذكير', 'Reminder')}</label><div class="card row"><span class="oc-ic">${icon('clock', 20)}</span><b class="grow b1">${t('بعد المدرسة · 5:00 م', 'After school · 5:00 pm')}</b><span class="cap muted">${t('محلي، بلا خادم', 'local, no server')}</span></div></div>
        <div class="foot">${btn(t('احفظ', 'Save'), { block: true, attrs: 'data-back' })}</div>`; },
    mount(el) { const out = el.querySelector('.pace-out'); const paint = () => { if (!out) return; const P = compilePlan(D.students.bac.sessionsWeek);
        out.innerHTML = `<div class="card ${P.coverage < 100 ? 'warnc' : ''}"><b class="b1">${P.coverage < 100 ? t('لا تتسع كل الوحدات', 'Not every unit fits') : t('تتسع كل الوحدات قبل الامتحان', 'Every unit fits before the exam')}</b><p class="cap muted" style="margin:4px 0 0">${t('تغطية وزن الامتحان', 'Exam weight covered')}: ${M.pct(P.coverage)} · ${t('جلسات لازمة', 'sessions needed')} ${n(P.needTotal)} · ${t('متاحة', 'available')} ${n(P.learnWeeks * P.cap)}</p></div>`; };
      el.querySelectorAll('.pw').forEach((r) => r.querySelectorAll('button').forEach((b) => b.addEventListener('click', () => { r.querySelectorAll('button').forEach((x) => x.classList.toggle('on', x === b)); EM.feedback('tap');
        if (r.dataset.key === 'pw') D.students.bac.sessionsWeek = Number(b.dataset.v); if (r.dataset.key === 'min') D.students.bac.minutes = Number(b.dataset.v); if (r.dataset.key === 'goal') D.students.g9.dailyGoal = Number(b.dataset.v); paint(); })));
      paint(); } });

  /* ---------------- adaptive placement (Elo, §6.6) ---------------- */
  const F = (a, b) => M.m(M.frac(a, b)), v = M.v;
  const PLACE = {
    g9: [
      { b: -1.5, skill: ['جمع الكسور', 'Adding fractions'], q: () => `${F(3, 4)} + ${F(1, 4)} = ?`, o: () => [M.m('1'), F(4, 8), F(3, 16)], a: 0 },
      { b: -1, skill: ['الأعداد الصحيحة', 'Integers'], q: () => M.m('−7 + 4 = ?'), o: () => [M.m('−3'), M.m('3'), M.m('−11')], a: 0 },
      { b: -0.5, skill: ['معادلات الصف الثامن', 'Grade 8 equations'], q: () => t(`حلّ ${M.m(`3${v('x')} − 5 = 10`)}`, `Solve ${M.m(`3${v('x')} − 5 = 10`)}`), o: () => [M.m(`${v('x')} = 5`), M.m(`${v('x')} = ${M.frac(5, 3)}`), M.m(`${v('x')} = 15`)], a: 0 },
      { b: 0, skill: ['القاسم المشترك الأكبر', 'GCD'], q: () => t(`القاسم المشترك الأكبر لـ ${M.m('12')} و${M.m('18')}`, `gcd(12, 18)`), o: () => [M.m('6'), M.m('3'), M.m('36')], a: 0 },
      { b: 0.2, skill: ['مقارنة الكسور', 'Comparing fractions'], q: () => t(`أيهما أكبر: ${F(2, 3)} أم ${F(3, 5)}؟`, `Which is larger: ${F(2, 3)} or ${F(3, 5)}?`), o: () => [F(2, 3), F(3, 5), t('متساويان', 'Equal')], a: 0 },
      { b: 0.4, skill: ['الكسر المختزل', 'Reduced fractions'], q: () => t(`اختزل ${F(18, 24)}`, `Reduce ${F(18, 24)}`), o: () => [F(3, 4), F(9, 12), F(6, 8)], a: 0 },
      { b: 0.8, skill: ['الأعداد غير العادية', 'Irrational numbers'], q: () => t('أيّ عدد غير عادي؟', 'Which number is irrational?'), o: () => [M.m('√2'), M.m('√9'), M.m('0.25')], a: 0 },
      { b: 1.5, skill: ['الجذر التربيعي', 'Square roots'], q: () => t(`بسّط ${M.m('√50')}`, `Simplify ${M.m('√50')}`), o: () => [M.m('5√2'), M.m('25√2'), M.m('2√5')], a: 0 },
      { b: 1.8, skill: ['متطابقات شهيرة', 'Identities'], q: () => t(`انشر ${M.m(`(${v('x')} + 3)<sup>2</sup>`)}`, `Expand ${M.m(`(${v('x')} + 3)<sup>2</sup>`)}`), o: () => [M.m(`${v('x')}<sup>2</sup> + 6${v('x')} + 9`), M.m(`${v('x')}<sup>2</sup> + 9`), M.m(`${v('x')}<sup>2</sup> + 3${v('x')} + 9`)], a: 0 } ],
    bac: [
      { b: -1, skill: ['المشتقات المألوفة', 'Usual derivatives'], q: () => M.m(`(${v('x')}<sup>3</sup>)′ = ?`), o: () => [M.m(`3${v('x')}<sup>2</sup>`), M.m(`${v('x')}<sup>2</sup>`), M.m(`3${v('x')}<sup>3</sup>`)], a: 0 },
      { b: -0.5, skill: ['النهايات عند اللانهاية', 'Limits at ∞'], q: () => M.m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`2${v('x')}<sup>2</sup> − ${v('x')}`, `${v('x')}<sup>2</sup> + 1`)}`), o: () => [M.m('2'), M.m('+∞'), M.m('0')], a: 0 },
      { b: 0, skill: ['المتتاليات', 'Sequences'], q: () => t(`متتالية حسابية ${M.m(`u<sub>0</sub> = 3`)} وأساسها ${M.m('2')}. ${M.m(`u<sub>5</sub>`)}؟`, `Arithmetic, u₀ = 3, d = 2. u₅?`), o: () => [M.m('13'), M.m('11'), M.m('96')], a: 0 },
      { b: 0.4, skill: ['إشارة المشتق', 'Sign of f′'], q: () => t(`إشارة ${M.m(`(${v('x')} − 1)(${v('x')} + 3)`)} على ${M.m(']−3 , 1[')}`, `Sign of (x − 1)(x + 3) on ]−3, 1[`), o: () => [t('سالبة', 'Negative'), t('موجبة', 'Positive'), t('تتغير', 'Changes')], a: 0 },
      { b: 0.9, skill: ['الاستمرار', 'Continuity'], q: () => t('شرطا مبرهنة القيم الوسطى على [a, b]', 'The two IVT conditions on [a, b]'), o: () => [t('مستمر، و f(a)·f(b) < 0', 'continuous, and f(a)·f(b) < 0'), t('اشتقاقي فقط', 'differentiable only'), t('f(a) < f(b)', 'f(a) < f(b)')], a: 0 },
      { b: 1.3, skill: ['اللوغاريتم', 'Logarithm'], q: () => M.m(`ln(${v('e')}<sup>2</sup>) + ln 1 = ?`), o: () => [M.m('2'), M.m('1'), M.m(`2${v('e')}`)], a: 0 } ],
  };
  const P = (θ, β) => 1 / (1 + Math.exp(-(θ - β)));
  EM.screen('placement-test', { title: 'فحص تحديد المستوى (متكيف)', group: 'path',
    render: () => `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${t('فحص سريع', 'Quick check')}</b><div class="cap muted pt-n"></div></div><button class="chip pt-skip" data-go="placement-result" data-params='{"theta":0}'>${t('لا أعرف، تخطَّ', 'I don’t know, skip')}</button></header>
      <div class="body"><div class="pt-bar"><i></i></div><div class="pt-q"></div><p class="cap muted pt-note">${t('الأسئلة تتكيف معك: تصعب حين تصيب وتسهل حين تخطئ. لا علامات هنا، فقط نقطة بداية عادلة.', 'Questions adapt: harder when you’re right, easier when you’re not. No marks, just a fair start point.')}</p></div>`,
    mount(el, p) {
      const bank = PLACE[EM.state.stage]; let θ = 0, asked = [], K = 1.2; const N = EM.state.stage === 'bac' ? 5 : 7;
      const next = () => { if (asked.length >= N) return EM.replace('placement-result', { theta: θ.toFixed(2), log: asked.map((a) => `${a.i}:${a.ok ? 1 : 0}`).join(',') }, 'fade');
        const it = bank.map((q, i) => ({ q, i })).filter((x) => !asked.some((a) => a.i === x.i)).sort((a, b) => Math.abs(a.q.b - θ) - Math.abs(b.q.b - θ))[0];
        el.querySelector('.pt-n').innerHTML = `${t('سؤال', 'Question')} ${n(asked.length + 1)} ${t('من', 'of')} ${n(N)} · ${t(it.q.skill[0], it.q.skill[1])}`;
        el.querySelector('.pt-bar i').style.width = (asked.length / N * 100) + '%';
        const order = [0, 1, 2].sort((a, b) => ((it.i * 7 + a * 3) % 5) - ((it.i * 7 + b * 3) % 5));
        el.querySelector('.pt-q').innerHTML = `<div class="qtext">${it.q.q()}</div><div class="opts">${order.map((k, j) => `<button class="card opt" data-k="${k}"><span class="key">${t('أبج'[j], 'ABC'[j])}</span><span class="grow">${it.q.o()[k]}</span></button>`).join('')}</div>`;
        el.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => { const ok = Number(o.dataset.k) === it.q.a; o.classList.add('sel'); EM.feedback('tap');
          θ += K * ((ok ? 1 : 0) - P(θ, it.q.b)); K = Math.max(0.5, K * 0.85); asked.push({ i: it.i, ok }); setTimeout(next, EM.state.motion === 'reduced' ? 0 : 220); })); };
      if (p.pre) { /* review renders: answer the first k items as given ("1101") */ String(p.pre).split('').forEach((c) => { const it = bank.map((q, i) => ({ q, i })).filter((x) => !asked.some((a) => a.i === x.i)).sort((a, b) => Math.abs(a.q.b - θ) - Math.abs(b.q.b - θ))[0]; const ok = c === '1'; θ += K * ((ok ? 1 : 0) - P(θ, it.q.b)); K = Math.max(0.5, K * 0.85); asked.push({ i: it.i, ok }); }); }
      next(); } });
  EM.screen('placement-result', { title: 'نتيجة تحديد المستوى', group: 'path',
    render: (p) => { const θ = Number(p.theta || 0.6), bac = EM.state.stage === 'bac'; const bank = PLACE[EM.state.stage];
      const rows = bank.map((q) => { const pr = P(θ, q.b); return { s: q.skill, pr, lvl: pr >= 0.75 ? 'known' : pr >= 0.4 ? 'start' : 'later' }; });
      const start = bac ? (θ > 0.3 ? D.paths['bac-1-u03'] : D.paths['bac-1-u02']) : D.paths['g9-alg-u01'];
      const startSt = bac ? (θ > 0.3 ? t('الاشتقاق · جدول التغيرات', 'Derivatives · table of variations') : t('النهايات · العمليات على النهايات', 'Limits · operations on limits')) : θ > 0.3 ? t('الكسور المختزلة', 'Reduced fractions') : θ > -0.6 ? t('القواسم المشتركة', 'Common divisors') : t('طبيعة الأعداد', 'Kinds of numbers');
      return `${ui.status()}<div class="body pr"><h1 class="d1" style="margin:24px 0 4px">${t('نقطة بدايتك', 'Your start point')}</h1>
        <p class="b1 muted">${t('لن نعيد عليك ما تعرفه. ما عرفته يُفتح لك، ويبقى بعلامة «مألوف» حتى تثبته المراجعة.', 'We won’t repeat what you know. What you know is unlocked and stays “familiar” until reviews confirm it.')}</p>
        <div class="card framed"><small class="cap muted">${t('نبدأ من', 'We start at')}</small><b class="h1" style="display:block">${startSt}</b><span class="cap muted">${t(start.unit.ar, start.unit.en)}</span></div>
        <div class="col pr-rows">${rows.map((r) => `<div class="pr-r"><span class="grow b2">${t(r.s[0], r.s[1])}</span><span class="pr-bar"><i style="width:${Math.round(r.pr * 100)}%"></i></span><span class="tag pr-${r.lvl}">${r.lvl === 'known' ? t('تعرفها', 'Known') : r.lvl === 'start' ? t('نبدأ هنا', 'Start here') : t('لاحقًا', 'Later')}</span></div>`).join('')}</div>
        <p class="cap muted">${t('تقدير القدرة', 'Ability estimate')} θ = ${n(θ.toFixed(2).replace('-', '−'))} ${t('(نموذج Elo لكل مهارة، §6.6). الشريط = احتمال الإجابة الصحيحة المقدّر الآن.', '(per-skill Elo, §6.6). Bar = estimated chance of a correct answer now.')}</p></div>
        <div class="foot col" style="gap:8px">${btn(t('ابدأ من هنا', 'Start here'), { block: true, attrs: 'data-go="pace"' })}${btn(t('أختار الوحدة بنفسي', 'I’ll pick the unit'), { kind: 'ghost', block: true, attrs: 'data-units' })}</div>`; },
    mount(el) { const b = el.querySelector('[data-units]'); b && b.addEventListener('click', () => unitsSheet(() => EM.go('home', {}, 'fade'))); } });

  /* ---------------- milestone: the reward reveal ---------------- */
  EM.screen('milestone', { title: 'معلم: نهاية الوحدة', group: 'path',
    render: () => { const P0 = D.path[EM.state.stage];
      return `${ui.status()}<div class="body ms"><div class="ms-hero">${ui.rewardMark ? ui.rewardMark(0, 8, 230, true) : ''}</div>
        <h1 class="d1" style="text-align:center;margin:8px 0 2px">${t(`أنهيت الوحدة ${P0.unit.n}`, `Unit ${P0.unit.n} complete`)}</h1><p class="b1 muted" style="text-align:center;margin:0">${t(P0.unit.ar, P0.unit.en)}</p>
        <div class="res-grid" style="margin-top:16px">${[[t('محطات', 'Stations'), allStations().length], [t('مهارات متقنة', 'Mastered skills'), 6], [t('جواهر', 'Gems'), '+25']].map(([a, b]) => `<div class="card rg"><b class="d2 num">${b}</b><span class="cap muted">${a}</span></div>`).join('')}</div>
        <div class="card row ms-comp" style="gap:12px;margin-top:10px"><div class="ms-c"></div><p class="b2 grow" style="margin:0">${t('فصل جديد من قصة رفيقك انفتح في غرفته.', 'A new chapter of your companion’s story opened in their room.')}</p></div></div>
        <div class="foot col" style="gap:8px">${btn(t('الوحدة التالية', 'Next unit'), { block: true, attrs: 'data-go="home" data-how="fade"' })}${btn(t('شارك الإنجاز (صورة فقط، بلا بيانات)', 'Share (image only, no data)'), { kind: 'ghost', block: true, attrs: 'data-soon' })}</div>`; },
    mount(el) { const c = EM.companion.mount(el.querySelector('.ms-c'), { size: 64, react: false }); setTimeout(() => { c.set('streak'); EM.feedback('reward'); }, 900); if (ui.playReward) ui.playReward(el.querySelector('.ms-hero')); return () => c.destroy(); } });

  const css = document.createElement('style');
  css.textContent = `
  .ss-nd{flex:none;display:grid;place-items:center;width:60px;height:60px}.ss-body{margin-top:12px}.ss-meta{gap:14px;margin:10px 0 14px;flex-wrap:wrap}
  .banner{display:flex;gap:10px;align-items:flex-start;padding:12px 14px;border-radius:14px;background:var(--hl-2);margin:8px 0;font-size:calc(var(--fs)*14px)}.banner .ic{flex:none;margin-top:2px;color:var(--pri)}
  .banner.warn{background:color-mix(in srgb,#E08A1E 18%,var(--paper))}.banner.warn .ic{color:#B8650A}.banner.ok{background:var(--ok-bg)}.banner.ok .ic{color:var(--ok)}
  body[data-theme="dark"] .banner.warn .ic{color:#FFB35C}
  .ip .bar,.pt-bar{display:block;height:10px;border-radius:5px;background:var(--line);margin:8px 0;overflow:hidden}.ip .bar i,.pt-bar i{display:block;height:100%;background:var(--pri);border-radius:5px;transition:width .3s}
  .mini-list,.rules{list-style:none;padding:0;margin:8px 0;display:flex;flex-direction:column;gap:6px;font-size:calc(var(--fs)*14px)}.mini-list li,.rules li{display:flex;gap:6px;align-items:center;flex-wrap:wrap}.mini-list .ic,.rules .ic{color:var(--pri);flex:none}
  .num-list{list-style:decimal;padding-inline-start:20px}.num-list li{display:list-item}
  .done-card{margin-top:4px}.mmark{flex:none}.energy-mode{margin-top:10px}.ms-prev{display:flex;justify-content:center;margin:10px 0}
  /* in-progress and kind accents on the path (all directions) */
  body[data-dir="B"] .nd.s-IN_PROGRESS{background:var(--gold)}body[data-dir="B"] .nd.s-IN_PROGRESS::after{background:conic-gradient(color-mix(in srgb,var(--pri) 55%,var(--paper)) calc(var(--p,.5)*360deg),var(--paper) 0)}
  body[data-dir="A"] .nd.s-IN_PROGRESS{background:linear-gradient(to top,color-mix(in srgb,var(--pri) 30%,var(--paper)) calc(var(--p,.5)*100%),var(--paper) 0);border-color:var(--pri)}
  body[data-dir="C"] .nd.s-IN_PROGRESS .star path{fill:color-mix(in srgb,var(--star-c) 45%,transparent);stroke:var(--star-c)}
  body[data-dir="B"] .nd.k-MILESTONE.s-LOCKED,body[data-dir="B"] .nd.k-UNIT_TEST.s-LOCKED{background:color-mix(in srgb,var(--gold) 40%,var(--line))}
  body[data-dir="B"] .nd.s-REVIEW_DUE{background:#D9822B}body[data-dir="B"] .nd.s-REVIEW_DUE{color:#2B1A00}body[data-theme="dark"][data-dir="B"] .nd.s-REVIEW_DUE{color:#2B1A00}
  .ps-legend{margin-bottom:10px}.ps-scroll{overflow-x:auto;margin:0 -18px;padding:0 18px}.ps-grid{display:grid;grid-template-columns:64px repeat(var(--cols),minmax(48px,1fr));min-width:max-content;gap:4px 2px;align-items:center;margin-bottom:10px}
  .ps-h{font-size:calc(var(--fs)*9.5px);text-align:center;color:var(--ink-2);line-height:1.15}.ps-k{font-size:calc(var(--fs)*11px);font-weight:600;line-height:1.2}
  .ps-c{display:grid;place-items:center;min-height:48px}.ps-na{text-align:center;color:var(--ink-2)}
  body.fs-large .ps-grid{grid-template-columns:repeat(4,1fr)}body.fs-large .ps-h,body.fs-large .ps-grid>span:first-child{display:none}body.fs-large .ps-k{grid-column:1/-1;margin-top:8px}
  .urow2{display:flex;align-items:center;gap:12px;width:100%;text-align:start}.urow2.on{box-shadow:inset 0 0 0 2px var(--pri) !important}.urow2.prep{opacity:.62}.urow2[disabled]{cursor:default}
  .td-hero .rosette{flex:none}.missions{list-style:none;padding:0;display:flex;flex-direction:column;gap:8px;margin:12px 0}.missions li{display:flex;align-items:center;gap:10px}.missions li.done b{text-decoration:line-through;text-decoration-color:var(--ok);color:var(--ink-2)}
  .rhythm{margin-bottom:10px}.oc-ic.flame{color:#D4501A}
  .sm{position:relative;width:357px;margin:4px auto 10px}.sm-svg{position:absolute;inset:0;overflow:visible}
  .sm-e{fill:none;stroke:var(--line);stroke-width:2;stroke-dasharray:4 5}.sm-e.ok{stroke:var(--gold,var(--pri));stroke-dasharray:none;opacity:.8}
  .sm-n{cursor:pointer}.sm-hit{fill:transparent}.sm-bg{fill:var(--paper);stroke:var(--line);stroke-width:6}.sm-fg{fill:none;stroke:var(--pri);stroke-width:6;stroke-linecap:round}
  .sm-n.hot .sm-bg{fill:color-mix(in srgb,var(--gold,var(--pri)) 22%,var(--paper));stroke:var(--gold,var(--pri))}.sm-n.lock{opacity:.55}.sm-p{font:700 12px Inter;text-anchor:middle;fill:var(--ink)}
  .sm-l{position:absolute;text-align:center;font-size:calc(var(--fs)*11px);line-height:1.2;font-weight:600;color:var(--ink);text-shadow:0 0 3px var(--bg),0 0 3px var(--bg)}
  .prio{margin:8px 0;padding-inline-start:20px;display:flex;flex-direction:column;gap:6px}
  .plan-head .pw,.pace .pw{display:flex;gap:6px;flex-wrap:wrap;align-items:center;margin-top:10px}.pw .chip{min-width:44px;min-height:44px;justify-content:center}.pace label.h2{display:block;margin:16px 0 6px}.pace .card{margin-top:6px}.warnc{box-shadow:inset 0 0 0 2px #E08A1E !important}
  .gt{margin-top:10px}.gt-axis{display:flex;justify-content:space-between;font-size:calc(var(--fs)*11px);color:var(--ink-2);margin-bottom:6px}
  .gt-r{display:grid;grid-template-columns:118px 1fr;gap:8px;align-items:center;min-height:26px}.gt-l{font-size:calc(var(--fs)*11.5px);line-height:1.2}
  .gt-t{position:relative;height:12px;background:color-mix(in srgb,var(--line) 50%,transparent);border-radius:6px}.gt-t i{position:absolute;top:0;bottom:0;background:var(--pri);border-radius:6px;min-width:6px}
  .gt-r.miss .gt-l{color:var(--red)}.gt-r.miss .gt-t i{background:repeating-linear-gradient(45deg,var(--red) 0 4px,transparent 4px 7px)}.gt-r.miss em{position:absolute;inset-inline-start:4px;top:-4px;font-size:10px;font-style:normal;color:var(--red);font-weight:700}
  .gt-final .gt-t i{background:var(--gold,var(--pri))}.gt-m{position:absolute;top:-3px;width:10px;height:10px;margin-inline-start:-5px;transform:rotate(45deg);background:var(--gold,var(--red))}
  body.fs-large .gt-r{grid-template-columns:1fr}.plan-body .now{margin-top:10px}
  .pr-rows{gap:8px;margin:14px 0}.pr-r{display:flex;align-items:center;gap:8px}.pr-bar{width:80px;height:8px;border-radius:4px;background:var(--line);flex:none}.pr-bar i{display:block;height:100%;border-radius:4px;background:var(--pri)}
  .tag.pr-known{background:var(--ok-bg) !important;color:var(--ok) !important}.tag.pr-later{background:var(--line) !important;color:var(--ink) !important}
  body.fs-large .pr-r{flex-wrap:wrap}
  .pt-q{margin-top:10px}.pt-note{margin-top:16px}
  .ms{display:flex;flex-direction:column}.ms-hero{display:flex;justify-content:center;padding:34px 0 0;min-height:250px}.ms-c{width:64px;flex:none}`;
  document.head.appendChild(css);
})();
