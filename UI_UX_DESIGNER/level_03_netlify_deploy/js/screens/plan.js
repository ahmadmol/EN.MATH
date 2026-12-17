/* EN.MATH L3 · Plan & focus: weekly plan (G9) / backward plan to the exam (BAC), goal editing,
   and the focus session (setup → running → break → done). SCR-PLN-01..03, FOC-01..04.
   Focus never punishes stopping early; BAC planning counts days studied, not streaks. */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;
  const A = (ar, en) => ({ ar, en });

  EM.css(`
  .pg-goal { display:flex; align-items:center; gap:var(--s4); }
  .pg-days { padding: 0 var(--gutter); display:flex; flex-direction:column; gap: var(--s2); }
  .pg-day { display:flex; gap: var(--s3); align-items:stretch; }
  .pg-day .d { width:52px; flex:none; display:flex; flex-direction:column; align-items:center; padding-top: 12px; gap:2px; }
  .pg-day .d b { font: 600 var(--t-label-s) var(--f-body); color: var(--ink-2); }
  .pg-day .d i { width:10px; height:10px; border-radius:50%; background: var(--surface-3); margin-top:4px; }
  .pg-day.done .d i { background: var(--ok); } .pg-day.today .d i { background: var(--pri); box-shadow: 0 0 0 4px var(--pri-soft); }
  .pg-day .c { flex:1; min-width:0; border-radius: var(--r-md); border:1px solid var(--line); background: var(--surface); padding: var(--s3) var(--s4); }
  .pg-day.today .c { border-color: var(--pri); box-shadow: inset 0 0 0 1px var(--pri); }
  .pg-day.rest .c { background: transparent; border-style: dashed; }
  .pg-day.later .c { background: var(--surface-2); border-color: transparent; }
  .pg-it { display:flex; align-items:center; gap: var(--s2); min-height: 32px; font-size: var(--t-body-s); }
  .pg-it .ico { color: var(--ink-3); }
  .pg-it.ok { color: var(--ink-2); } .pg-it.ok .ico { color: var(--ok); }
  .pg-it .pg-min { margin-inline-start:auto; font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); }
  .pg-today-h { display:flex; align-items:center; justify-content:space-between; margin-bottom: 4px; }
  .pg-cd { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); background: var(--pri); color: var(--on-pri); position:relative; overflow:hidden; }
  .pg-cd .big { font: 600 3rem/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pg-cd small { opacity:.85; font-size: var(--t-label-s); }
  .pg-cd .art { position:absolute; inset-inline-end:-26px; top:-26px; width:150px; opacity:.16; }
  .pg-phases { margin-top: var(--s4); display:flex; gap:4px; height: 10px; direction: inherit; }
  .pg-phases i { border-radius: 5px; background: color-mix(in srgb, var(--on-pri) 30%, transparent); position:relative; }
  .pg-phases i.on { background: var(--on-pri); }
  .pg-phl { display:flex; gap:4px; margin-top: 8px; font-size: var(--t-micro); font-weight:600; }
  .pg-phl span { opacity:.8; } .pg-phl span.on { opacity:1; }
  .pg-pri { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4); }
  .pg-pri + .pg-pri { border-top:1px solid var(--line); }
  .pg-pri .k { width:28px; height:28px; border-radius:50%; background: var(--surface-2); display:grid; place-items:center; font: 700 12px var(--f-latin); flex:none; }
  .pg-pri:first-child .k { background: var(--pri); color: var(--on-pri); }
  .pg-pri .w { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space:nowrap; }
  .pg-dsel { display:grid; grid-template-columns: repeat(7, 1fr); gap: 6px; }
  .pg-dsel button { min-height: 48px; border-radius: var(--r-sm); border:1.5px solid var(--line-2); font-size: var(--t-micro); font-weight:600; color: var(--ink-2); transition: all var(--d-sm) var(--e-std); }
  .pg-dsel button[aria-pressed=true] { background: var(--pri); border-color: var(--pri); color: var(--on-pri); }
  .pg-time { display:flex; align-items:center; justify-content:center; gap: var(--s4); padding: var(--s3) 0; }
  .pg-time b { font: 600 2.25rem/1 var(--f-display); font-variant-numeric: tabular-nums; direction:ltr; min-width: 120px; text-align:center; }
  .pg-dur { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .pg-dur button { border-radius: var(--r-md); border:1.5px solid var(--line-2); background: var(--surface); padding: var(--s4) var(--s2); display:flex; flex-direction:column; align-items:center; gap:2px; transition: all var(--d-sm) var(--e-std); }
  .pg-dur button b { font: 600 var(--t-h1)/1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pg-dur button small { font-size: var(--t-micro); color: var(--ink-2); font-weight:500; }
  .pg-dur button[aria-pressed=true] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri); }
  .pg-dur button:active { transform: scale(.97); }
  .scr.pg-imm { --ink:#EEF3F1; --ink-2: rgba(238,243,241,.72); --ink-3: rgba(238,243,241,.5); background: radial-gradient(120% 70% at 50% 38%, var(--imm-2) 0%, var(--imm) 70%); color: var(--ink); }
  [data-stage=g9] .scr.pg-imm { --imm:#08110E; --imm-2:#11302A; --imm-acc:#52D1B3; }
  [data-stage=bac] .scr.pg-imm { --imm:#070A15; --imm-2:#1A2050; --imm-acc:#A5AFFF; }
  .pg-imm .ibtn { color: var(--ink); } .pg-imm .ibtn:hover { background: rgba(255,255,255,.08); }
  .pg-run { flex:1; display:flex; flex-direction:column; align-items:center; justify-content:center; gap: var(--s5); padding: 0 var(--gutter); text-align:center; }
  .pg-imm .focus-dial .trk { stroke: rgba(255,255,255,.1); fill:none; }
  .pg-imm .focus-dial .val { stroke: var(--imm-acc); fill:none; stroke-linecap:round; transition: stroke-dasharray 1s linear; }
  .pg-imm .focus-dial .construct line, .pg-imm .focus-dial .construct circle { stroke: var(--imm-acc); }
  .pg-imm .focus-dial .construct .on { opacity: .32; }
  .pg-imm .focus-dial .knob { fill: var(--imm-acc); }
  .pg-imm.paused .focus-dial .time { animation: pulse 1.6s var(--e-std) infinite; opacity:.7; }
  .pg-imm .topic { display:inline-flex; align-items:center; gap:6px; padding: 6px 12px; border-radius: var(--r-full); background: rgba(255,255,255,.08); font-size: var(--t-label-s); font-weight:600; }
  .pg-ctl { display:flex; align-items:center; justify-content:center; gap: var(--s6); padding-bottom: calc(var(--inset-bottom) + var(--s6)); }
  .pg-ctl .main { width: 76px; height: 76px; border-radius: 50%; background: var(--imm-acc); color: #08110E; display:grid; place-items:center; transition: transform var(--d-sm) var(--e-spring); }
  .pg-ctl .main:active { transform: scale(.93); }
  .pg-ctl .side { width:56px; height:56px; border-radius:50%; background: rgba(255,255,255,.08); display:grid; place-items:center; color: var(--ink); }
  .pg-ctl .lbl { font-size: var(--t-micro); color: var(--ink-2); margin-top: 6px; display:block; }
  .pg-quiet { font-size: var(--t-micro); color: var(--ink-3); display:flex; align-items:center; gap:6px; }
  .pg-breath { width: 200px; height: 200px; margin: 0 auto; position:relative; display:grid; place-items:center; }
  .pg-breath i { position:absolute; inset:0; border-radius: 50%; background: var(--pri-soft); animation: pg-breathe 8s var(--e-std) infinite; }
  .pg-breath i:nth-child(2) { inset: 26px; background: var(--pri-cont); animation-delay: .4s; }
  .pg-breath b { position:relative; font: 500 2.5rem/1 var(--f-display); font-variant-numeric: tabular-nums; direction:ltr; }
  @keyframes pg-breathe { 0%,100% { transform: scale(.82) } 45% { transform: scale(1) } 55% { transform: scale(1) } }
  [data-motion=reduced] .pg-breath i { animation: none; }
  `);

  /* ═══════════ plan fixtures ═══════════ */
  const WEEK_G9 = [
    { done: 1, items: [['book', A('الأعداد العادية والعشرية', 'Rationals & decimals'), 12, 1], ['refresh', A('مراجعة 6 بطاقات', 'Review 6 cards'), 6, 1]] },
    { done: 1, items: [['book', A('القاسم المشترك الأكبر', 'Greatest common divisor'), 15, 1], ['clipcheck', A('اختبار قصير', 'Quiz'), 10, 1]] },
    { done: 1, items: [['refresh', A('مراجعة: القواسم', 'Review: divisors'), 12, 1]] },
    { today: 1, items: [['book', A('كسور مختزلة', 'Reduced fractions'), 8, 1], ['wrench', A('إصلاح خطأين', 'Fix two mistakes'), 5, 1], ['game', A('سباق خط الأعداد', 'Number-line race'), 5, 0]] },
    { items: [['book', A('كسور مختزلة: تدريب', 'Reduced fractions: practice'), 10, 0], ['refresh', A('مراجعة مستحقة', 'Due review'), 5, 0]] },
    { items: [['book', A('مقارنة الكسور', 'Comparing fractions'), 10, 0], ['clipcheck', A('اختبار قصير', 'Quiz'), 8, 0]] },
    { rest: 1, items: [] },
  ];
  const WEEK_BAC = [
    { done: 1, items: [['book', A('نهاية تابع عند عدد حقيقي', 'Limit at a real number'), 35, 1], ['refresh', A('مراجعة 14 بطاقة', 'Review 14 cards'), 17, 1]] },
    { done: 1, items: [['wrench', A('إصلاح: إشارة المشتق', 'Fix: sign of the derivative'), 15, 1], ['refresh', A('مراجعة 18 بطاقة', 'Review 18 cards'), 25, 1]] },
    { done: 1, items: [['timer', A('امتحان تجريبي 2 · الجزء الأول', 'Mock exam 2 · part 1'), 65, 1]] },
    { today: 1, items: [['book', A('إزالة عدم التعيين 0/0', 'Removing 0/0'), 20, 1], ['refresh', A('مراجعة 12 بطاقة', 'Review 12 cards'), 18, 1], ['book', A('مبرهنات المقارنة', 'Comparison theorems'), 10, 0]] },
    { rest: 1, items: [] },
    { items: [['book', A('قواعد الاشتقاق', 'Derivative rules'), 30, 0], ['wrench', A('محطة إصلاح', 'Fix station'), 15, 0]] },
    { rest: 1, items: [] },
  ];
  EM.st.planGoal = EM.st.planGoal || {
    g9: { min: 15, days: [1, 1, 1, 1, 1, 1, 0], remind: true },
    bac: { min: 45, days: [1, 1, 1, 1, 0, 1, 0], remind: true },
  };
  const goal = () => EM.st.planGoal[EM.st.stage];
  const weekMin = () => D().week.minutes[EM.st.stage].reduce((a, b) => a + b, 0);
  const STAR_ART = `<svg viewBox="0 0 100 100" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="3"><rect x="20" y="20" width="60" height="60" rx="6"/><rect x="20" y="20" width="60" height="60" rx="6" transform="rotate(45 50 50)"/><circle cx="50" cy="50" r="14"/></g></svg>`;

  function dayRow(d, i) {
    const cls = d.rest ? 'rest' : d.done ? 'done' : d.today ? 'today' : 'later';
    const mins = d.items.reduce((a, x) => a + x[2], 0);
    const doneMin = D().week.minutes[EM.st.stage][i];
    const body = d.rest
      ? `<div class="pg-it c3">${ic('leaf', 's18')}<span>${t('يوم راحة', 'Rest day')}</span></div>`
      : `${d.today ? `<div class="pg-today-h"><b class="t-label">${t('اليوم', 'Today')}</b><span class="tag pri"><span class="num" dir="ltr">${doneMin}/${mins}</span> ${t('دقيقة', 'min')}</span></div>` : ''}${d.items.map((x) => `<div class="pg-it${x[3] ? ' ok' : ''}">${ic(x[3] ? 'check' : x[0], 's18')}<span>${T(x[1])}</span><span class="pg-min" dir="ltr">${x[2]}′</span></div>`).join('')}${d.today ? `<div class="mt2">${ui.btn(t('تابع خطة اليوم', "Continue today's plan"), { size: 'sm', icon: 'play', go: 'lesson', p: { sid: EM.isBac() ? 'b5' : 'g7' } })}</div>` : ''}`;
    return `<div class="pg-day ${cls}"><div class="d"><b>${T(D().week.days[i])}</b><i></i></div><div class="c">${body}</div></div>`;
  }

  /* ═══════════ plan ═══════════ */
  EM.reg({
    id: 'plan', sec: 'plan', ar: 'الخطة', en: 'Plan', tab: 'me', spec: 'SCR-PLN-01 · PLN-02',
    states: ['default', 'loading', 'empty'],
    render(p, c) {
      const title = EM.isBac() ? t('خطة الاستعداد', 'Exam plan') : t('خطة الأسبوع', 'This week');
      if (c.state === 'loading') return ui.page({ title, body: ui.skel('cards') });
      if (c.state === 'empty') return ui.page({ title, body: ui.empty({ mood: 'think', title: t('لنضع خطة تناسبك', "Let's make a plan that fits you"), body: t('اختر كم دقيقة في اليوم وأي أيام تدرس فيها. الخطة تتكيف وحدها إن فاتك يوم.', 'Choose your daily minutes and study days. The plan adapts on its own if you miss a day.'), btn: { label: t('ضع خطتي', 'Set my plan'), go: 'goal-edit', icon: 'edit' } }) });
      return EM.isBac() ? planBac(title) : planG9(title);
    },
  });

  function planG9(title) {
    const g = goal(), wk = weekMin(), target = g.min * g.days.filter(Boolean).length;
    const body = `<div class="pad"><div class="card pg-goal">${ui.ring(Math.min(1, wk / target), { size: 72, sw: 7, inner: `<b class="num" style="font-size:16px">${wk}</b><small class="c3" style="display:block;font-size:10px">${t('دقيقة', 'min')}</small>` })}
        <div class="grow"><b class="t-label">${t(`${wk} من ${target} دقيقة هذا الأسبوع`, `${wk} of ${target} minutes this week`)}</b><p class="t-body-s c2 mt1">${t(`${g.min} دقيقة يوميًا · ${g.days.filter(Boolean).length} أيام دراسة`, `${g.min} min a day · ${g.days.filter(Boolean).length} study days`)}</p></div></div></div>
      <div class="pad mt3 row gap2">${ui.btn(t('جلسة تركيز', 'Focus session'), { kind: 'ton', icon: 'focus', go: 'focus', cls: 'grow' })}${ui.btn(t('عدّل الهدف', 'Edit goal'), { kind: 'out', icon: 'sliders', go: 'goal-edit', cls: 'grow' })}</div>
      ${ui.sec(t('أيام الأسبوع', 'The week'))}
      <div class="pg-days stagger">${WEEK_G9.map(dayRow).join('')}</div>
      <div class="pad mt4">${ui.banner('info', t('إن فاتك يوم، تنتقل مهامه إلى الأيام التالية دون أن يتضاعف الحمل. درع السلسلة يحمي يومًا واحدًا.', 'If you miss a day, its tasks move to the next days without piling up. A streak shield protects one day.'), 'hint')}</div>`;
    return ui.page({ title, large: true, sub: t('خطة مقترحة من مسارك، تتغير كلما تقدمت.', 'Suggested from your path; it changes as you progress.'), acts: [{ icon: 'edit', go: 'goal-edit', label: t('عدّل الهدف', 'Edit goal') }], body });
  }

  function planBac(title) {
    const me = EM.me();
    const ph = [[A('إكمال المنهج', 'Cover the syllabus'), 82, A('حتى 28 شباط', 'to 28 Feb')], [A('التثبيت والمراجعة', 'Consolidate'), 56, A('آذار ونيسان', 'Mar – Apr')], [A('امتحانات تجريبية', 'Mock exams'), 25, A('حتى الامتحان', 'to the exam')]];
    const pri = [
      [A('الاشتقاق', 'Derivatives'), 18, 31, A('يفتح اللوغاريتم والتكامل', 'Unlocks logarithm and integration')],
      [A('التابع اللوغاريتمي النيبري', 'Natural logarithm'), 14, 10, A('بعد الاشتقاق', 'After derivatives')],
      [A('التكامل والتوابع الأصلية', 'Integration'), 14, 0, A('بعد الاشتقاق', 'After derivatives')],
      [A('الأعداد العقدية', 'Complex numbers'), 10, 20, A('مستقل · مناسب لأيام التعب', 'Independent · good for tired days')],
    ];
    const body = `<section class="pg-cd"><span class="art">${STAR_ART}</span>
        <span class="overline" style="color:inherit;opacity:.8">${t('على امتحان البكالوريا', 'Until the Baccalaureate')}</span>
        <div class="row mt1" style="align-items:baseline;gap:8px"><span class="big">${me.examDays}</span><small>${t('يومًا', 'days')} · ${T(me.examDate)}</small></div>
        <div class="pg-phases">${ph.map((x, i) => `<i class="${i === 0 ? 'on' : ''}" style="flex:${x[1]}"></i>`).join('')}</div>
        <div class="pg-phl">${ph.map((x, i) => `<span class="${i === 0 ? 'on' : ''}" style="flex:1">${T(x[0])}<br><span style="font-weight:500">${T(x[2])}</span></span>`).join('')}</div>
      </section>
      <div class="pad mt3 row gap2">${ui.btn(t('عدّل الخطة', 'Edit plan'), { kind: 'out', icon: 'sliders', go: 'goal-edit', cls: 'grow' })}${ui.btn(t('تاريخ الامتحان', 'Exam date'), { kind: 'out', icon: 'calendar', go: 'edit-exam-date', cls: 'grow' })}</div>
      ${ui.sec(t('الأولوية حسب وزن الامتحان', 'Priority by exam weight'), { link: t('الخريطة', 'Map'), go: 'skillmap' })}
      <div class="pad"><div class="card" style="padding:0">${pri.map((x, i) => `<div class="pg-pri"><span class="k">${i + 1}</span><div class="grow"><b class="t-label">${T(x[0])}</b><div class="row gap2 mt1"><div class="grow">${ui.bar(x[2] / 100, 'thin')}</div><span class="w">${x[2]}%</span></div><small class="t-micro c2" style="display:block;margin-top:4px">${T(x[3])}</small></div><span class="w">${t('وزن', 'wt')} ${x[1]}</span></div>`).join('')}</div>
      <p class="t-micro c3 mt2">${t('الأوزان تقديرية حتى يُعتمد توزيع العلامات (D-011).', 'Weights are estimates until the mark split is confirmed (D-011).')}</p></div>
      ${ui.sec(t('جلسات هذا الأسبوع', "This week's sessions"), { link: t('تركيز', 'Focus'), go: 'focus' })}
      <div class="pg-days stagger">${WEEK_BAC.map(dayRow).join('')}</div>
      <div class="pad mt4">${ui.banner('info', t('الخطة محسوبة للخلف من تاريخ الامتحان. إن فاتتك جلسة، يُعاد توزيعها على الأسبوع دون عقوبة.', 'The plan is worked backwards from the exam date. A missed session is redistributed across the week, with no penalty.'), 'hint')}</div>`;
    return ui.page({ title, large: true, sub: t(`${me.rhythm[0]} من ${me.rhythm[1]} أيام هذا الأسبوع · ${weekMin()} دقيقة`, `${me.rhythm[0]} of ${me.rhythm[1]} days this week · ${weekMin()} min`), body });
  }

  /* ═══════════ goal-edit ═══════════ */
  let draft = null;
  EM.reg({
    id: 'goal-edit', sec: 'plan', ar: 'تعديل الهدف', en: 'Edit goal', tab: 'me', spec: 'SCR-PLN-03',
    render() {
      if (!draft || draft.stage !== EM.st.stage) draft = Object.assign({ stage: EM.st.stage, time: EM.st.reminder || '17:30' }, JSON.parse(JSON.stringify(goal())));
      const opts = EM.isBac() ? [30, 45, 60, 90] : [10, 15, 20, 30];
      const days = draft.days.filter(Boolean).length;
      const body = `${ui.sec(t('دقائق في اليوم', 'Minutes a day'))}
        <div class="pad">${ui.seg(opts.map((m) => ({ k: String(m), label: `${m} ${t('د', 'min')}` })), String(draft.min), 'min')}
        <p class="t-micro c2 mt2">${EM.isBac() ? t('45 دقيقة يوميًا تكفي لإكمال المنهج قبل آذار حسب خطتك الحالية.', '45 minutes a day finishes the syllabus before March on your current plan.') : t('15 دقيقة تكفي لمحطة ومراجعة قصيرة.', '15 minutes fits a station and a short review.')}</p></div>
        ${ui.sec(t('أيام الدراسة', 'Study days'))}
        <div class="pad"><div class="pg-dsel">${D().week.days.map((d, i) => `<button data-act="day" data-v="${i}" aria-pressed="${!!draft.days[i]}">${T(d)}</button>`).join('')}</div>
        <p class="t-micro c2 mt2">${t(`${days} أيام · نحو ${days * draft.min} دقيقة في الأسبوع`, `${days} days · about ${days * draft.min} minutes a week`)}</p></div>
        ${ui.sec(t('التذكير', 'Reminder'))}
        <div class="list">${ui.li({ icon: 'bell', title: t('ذكّرني بالدراسة', 'Remind me to study'), sub: t('إشعار واحد في أيام الدراسة فقط', 'One notification, study days only'), end: ui.sw(draft.remind, 'remind', t('التذكير', 'Reminder')), chev: false })}</div>
        ${draft.remind ? `<div class="pad mt2"><div class="card pg-time">${ui.ibtn('minus', { cls: 'filled', act: 'time', data: { d: '-30' }, label: t('أبكر', 'Earlier') })}<b>${draft.time}</b>${ui.ibtn('plus', { cls: 'filled', act: 'time', data: { d: '30' }, label: t('أبعد', 'Later') })}</div></div>` : ''}
        ${EM.isBac() ? `${ui.sec(t('الامتحان', 'Exam'))}<div class="list">${ui.li({ icon: 'calendar', title: t('تاريخ الامتحان', 'Exam date'), sub: T(EM.me().examDate), go: 'edit-exam-date' })}</div>` : ''}
        <p class="pad t-micro c3 mt4">${t('يمكنك تغيير هذا متى شئت. لا يُرسل شيء خارج جهازك.', 'Change this any time. Nothing leaves your device.')}</p>`;
      return ui.page({ title: t('هدف الدراسة', 'Study goal'), body, foot: ui.btn(t('احفظ', 'Save'), { block: true, size: 'lg', act: 'save' }) });
    },
    acts: {
      min(el) { draft.min = +el.dataset.v; EM.refresh(); },
      day(el) { const i = +el.dataset.v; draft.days[i] = draft.days[i] ? 0 : 1; if (!draft.days.some(Boolean)) draft.days[i] = 1; EM.refresh(); },
      remind() { draft.remind = !draft.remind; EM.refresh(); },
      time(el) { const [h, m] = draft.time.split(':').map(Number); let v = h * 60 + m + +el.dataset.d; v = (v + 1440) % 1440; draft.time = `${String(Math.floor(v / 60)).padStart(2, '0')}:${String(v % 60).padStart(2, '0')}`; EM.refresh(); },
      save() { EM.st.planGoal[EM.st.stage] = { min: draft.min, days: draft.days.slice(), remind: draft.remind }; EM.st.reminder = draft.time; draft = null; EM.back(); setTimeout(() => EM.toast(t('حُفظ الهدف. ستتكيف الخطة من الغد.', 'Goal saved. The plan adapts from tomorrow.'), { icon: 'check' }), 120); },
    },
  });

  /* ═══════════ focus: setup ═══════════ */
  const TOPICS = () => EM.isBac()
    ? [['book', A('إزالة عدم التعيين 0/0', 'Removing 0/0'), A('المحطة الحالية', 'Current station')], ['refresh', A('مراجعة 12 بطاقة', 'Review 12 cards'), A('مستحقة اليوم', 'Due today')], ['timer', A('تمرين امتحان', 'Exam exercise'), A('دون أدوات', 'No tools')], ['notebook', A('دراسة حرة', 'Free study'), A('من كتابك أو دفترك', 'From your book or notes')]]
    : [['book', A('كسور مختزلة', 'Reduced fractions'), A('المحطة الحالية', 'Current station')], ['refresh', A('مراجعة مستحقة', 'Due review'), A('5 بطاقات', '5 cards')], ['wrench', A('إصلاح أخطائي', 'Fix my mistakes'), A('خطآن', 'Two mistakes')], ['notebook', A('دراسة حرة', 'Free study'), A('من كتابك أو دفترك', 'From your book or notes')]];
  EM.st.focus = EM.st.focus || { min: 25, topic: 0, quiet: true, chime: true };
  EM.reg({
    id: 'focus', sec: 'plan', ar: 'جلسة تركيز', en: 'Focus session', tab: 'me', spec: 'SCR-FOC-01',
    render() {
      const F = EM.st.focus;
      const body = `<div class="pad"><p class="t-body-s c2">${t('مؤقت هادئ بلا نقاط ولا سباق. تستطيع الإيقاف في أي لحظة، وتُحسب الدقائق التي درستها.', 'A calm timer with no points and no race. Stop any time; the minutes you studied still count.')}</p></div>
        ${ui.sec(t('المدة', 'Length'))}
        <div class="pg-dur">${[[15, A('قصيرة', 'Short')], [25, A('معتادة', 'Classic')], [45, A('عميقة', 'Deep')]].map(([m, l]) => `<button data-act="dur" data-v="${m}" aria-pressed="${F.min === m}"><b>${m}</b><small>${t('دقيقة', 'min')} · ${T(l)}</small></button>`).join('')}</div>
        <p class="pad t-micro c3 mt2">${t(`ثم استراحة ${F.min >= 45 ? 10 : 5} دقائق`, `Then a ${F.min >= 45 ? 10 : 5}-minute break`)}</p>
        ${ui.sec(t('ماذا ستدرس؟', 'What will you study?'))}
        <div class="list">${TOPICS().map((x, i) => ui.li({ icon: x[0], tile: i === F.topic ? '' : 'mute', title: T(x[1]), sub: T(x[2]), end: `<span class="radio${i === F.topic ? ' on' : ''}"></span>`, chev: false, act: 'topic', data: { v: i } })).join('')}</div>
        ${ui.sec(t('أثناء الجلسة', 'During the session'))}
        <div class="list">${ui.li({ icon: 'bell', title: t('إخفاء إشعارات التطبيق', 'Hold app notifications'), sub: t('تعود بعد الجلسة', 'They come back after'), end: ui.sw(F.quiet, 'quiet', t('إخفاء الإشعارات', 'Hold notifications')), chev: false })}${ui.li({ icon: 'sound', title: t('نغمة خفيفة عند الانتهاء', 'Soft chime at the end'), end: ui.sw(F.chime, 'chime', t('النغمة', 'Chime')), chev: false })}</div>`;
      return ui.page({ title: t('جلسة تركيز', 'Focus session'), body, foot: ui.btn(t(`ابدأ ${F.min} دقيقة`, `Start ${F.min} minutes`), { block: true, size: 'lg', icon: 'play', go: 'focus-run', p: { min: F.min } }) });
    },
    acts: {
      dur(el) { EM.st.focus.min = +el.dataset.v; EM.refresh(); },
      topic(el) { EM.st.focus.topic = +el.dataset.v; EM.refresh(); },
      quiet() { EM.st.focus.quiet = !EM.st.focus.quiet; EM.refresh(); },
      chime() { EM.st.focus.chime = !EM.st.focus.chime; EM.refresh(); },
    },
  });

  /* ═══════════ focus: running ═══════════ */
  const R = 108, C = 2 * Math.PI * R;
  const fmt = (s) => `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`;
  // the eight-point star is "constructed" one stroke at a time as the session advances (8 strokes + circle)
  const starLines = (() => {
    const sq = (rot) => { const pts = [[-70, -70], [70, -70], [70, 70], [-70, 70]].map(([x, y]) => { const a = (rot * Math.PI) / 180; return [124 + x * Math.cos(a) - y * Math.sin(a), 124 + x * Math.sin(a) + y * Math.cos(a)]; }); return pts.map((p, i) => [p, pts[(i + 1) % 4]]); };
    const a = sq(0), b = sq(45); return [a[0], b[0], a[1], b[1], a[2], b[2], a[3], b[3]];
  })();
  function dial(left, total) {
    const f = 1 - left / total; const on = Math.floor(f * 9 + 1e-6);
    const ang = -Math.PI / 2 + f * 2 * Math.PI; const kx = 124 + R * Math.cos(ang), ky = 124 + R * Math.sin(ang);
    return `<svg viewBox="0 0 248 248" aria-hidden="true"><circle cx="124" cy="124" r="${R}" class="trk" stroke-width="6"/><circle cx="124" cy="124" r="${R}" class="val" stroke-width="6" stroke-dasharray="${(f * C).toFixed(1)} ${C.toFixed(1)}" transform="rotate(-90 124 124)"/>
      <g class="construct">${starLines.map((l, i) => `<line x1="${l[0][0].toFixed(1)}" y1="${l[0][1].toFixed(1)}" x2="${l[1][0].toFixed(1)}" y2="${l[1][1].toFixed(1)}" class="${i < on ? 'on' : ''}"/>`).join('')}<circle cx="124" cy="124" r="99" class="${on >= 9 ? 'on' : ''}"/></g>
      <circle cx="${kx.toFixed(1)}" cy="${ky.toFixed(1)}" r="7" class="knob"/></svg>`;
  }
  EM.reg({
    id: 'focus-run', sec: 'plan', ar: 'جلسة تركيز جارية', en: 'Focus running', modal: true, dark: true, cls: 'pg-imm', spec: 'SCR-FOC-02',
    states: ['running', 'paused'],
    render(p, c) {
      const total = (p.min || EM.st.focus.min || 25) * 60;
      const left = p.left ?? Math.round(total * 0.74);
      const paused = c.state === 'paused';
      const tp = TOPICS()[EM.st.focus.topic || 0];
      return `<div class="player-top">${ui.ibtn('close', { act: 'stop', label: t('إنهاء الجلسة', 'End session') })}<span class="grow"></span>${EM.st.focus.quiet ? `<span class="pg-quiet">${ic('bell', 's16')}${t('الإشعارات مؤجلة', 'Notifications held')}</span>` : ''}<span style="width:12px"></span></div>
        <div class="pg-run">
          <span class="topic">${ic(tp[0], 's16')}${T(tp[1])}</span>
          <div class="focus-dial" data-dial>${dial(left, total)}<div style="position:relative"><div class="time" data-time>${fmt(left)}</div><div class="lbl" data-lbl>${paused ? t('متوقفة مؤقتًا', 'Paused') : t('متبقٍ', 'remaining')}</div></div></div>
          <p class="t-body-s" style="color:var(--ink-2);max-width:28ch">${paused ? t('خذ نفَسًا. الجلسة تنتظرك.', 'Take a breath. The session will wait.') : t('النجمة تكتمل كلما تقدّمت. اترك الهاتف جانبًا ودوّن في دفترك.', 'The star completes as you go. Put the phone aside and work in your notebook.')}</p>
        </div>
        <div class="pg-ctl">
          <div style="text-align:center"><button class="side" data-act="stop" aria-label="${t('إنهاء', 'End')}">${ic('stop')}</button><span class="lbl">${t('إنهاء', 'End')}</span></div>
          <div style="text-align:center"><button class="main" data-act="toggle" aria-label="${paused ? t('استئناف', 'Resume') : t('إيقاف مؤقت', 'Pause')}">${ic(paused ? 'play' : 'pause', 's32')}</button><span class="lbl">${paused ? t('استئناف', 'Resume') : t('إيقاف مؤقت', 'Pause')}</span></div>
          <div style="text-align:center"><button class="side" data-act="skip" aria-label="${t('إلى الاستراحة', 'To the break')}">${ic('leaf')}</button><span class="lbl">${t('استراحة', 'Break')}</span></div>
        </div>`;
    },
    mount(root, p, c) {
      const total = (p.min || EM.st.focus.min || 25) * 60;
      const S = (EM.st.focusRun = { total, left: p.left ?? Math.round(total * 0.74), paused: c.state === 'paused' });
      root.classList.toggle('paused', S.paused);
      const tick = () => {
        if (S.paused) return;
        S.left = Math.max(0, S.left - 1);
        const d = root.querySelector('[data-dial] svg'); if (d) d.outerHTML = dial(S.left, S.total);
        const tm = root.querySelector('[data-time]'); if (tm) tm.textContent = fmt(S.left);
        if (S.left === 0) { clearInterval(iv); EM.go('focus-break', { min: total / 60 }, { replace: true, anim: 'tab' }); }
      };
      const iv = EM.st.static ? null : setInterval(tick, 1000);
      return () => clearInterval(iv);
    },
    acts: {
      toggle() { const S = EM.st.focusRun; S.paused = !S.paused; const cur = EM.cur(); cur.p = Object.assign({}, cur.p, { left: S.left }); EM.st.state = S.paused ? 'paused' : 'running'; EM.refresh(); },
      skip() { const S = EM.st.focusRun; EM.go('focus-break', { min: S.total / 60, done: Math.round((S.total - S.left) / 60) }, { replace: true, anim: 'tab' }); },
      stop() {
        const S = EM.st.focusRun; const done = Math.max(1, Math.round((S.total - S.left) / 60));
        EM.dialog({ icon: 'focus', title: t('تنهي الجلسة الآن؟', 'End the session now?'), body: t(`ستُحسب ${done} دقيقة درستها. لا شيء يضيع.`, `The ${done} minutes you studied will count. Nothing is lost.`), actions: [{ label: t('تابع الجلسة', 'Keep going') }, { label: t('أنهِ', 'End'), kind: 'pri', act: () => EM.go('focus-done', { done }, { replace: true, anim: 'tab' }) }] });
      },
    },
  });

  /* ═══════════ focus: break ═══════════ */
  EM.reg({
    id: 'focus-break', sec: 'plan', ar: 'استراحة قصيرة', en: 'Short break', modal: true, spec: 'SCR-FOC-03',
    render(p) {
      const brk = (p.min || 25) >= 45 ? 10 : 5;
      return `<div class="player-top">${ui.ibtn('close', { act: 'end', label: t('إنهاء', 'End') })}</div>
        <div class="scr-body" style="display:flex;flex-direction:column;justify-content:center;gap:var(--s6);text-align:center;padding-bottom:0">
          <div><span class="overline">${t('استراحة قصيرة', 'Short break')}</span><h1 class="t-h1 mt1">${t('أحسنت. أرِح عينيك', 'Well done. Rest your eyes')}</h1></div>
          <div class="pg-breath"><i></i><i></i><b data-bt>${fmt(brk * 60)}</b></div>
          <p class="t-body-s c2 pad" style="max-width:32ch;margin:0 auto">${t('تنفّس مع الدائرة: شهيق حين تكبر، زفير حين تصغر. انظر إلى شيء بعيد 20 ثانية.', 'Breathe with the circle: in as it grows, out as it shrinks. Look at something far away for 20 seconds.')}</p>
        </div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('جلسة أخرى', 'Another session'), { block: true, size: 'lg', icon: 'play', go: 'focus-run', p: { min: p.min || 25, left: (p.min || 25) * 60 } })}${ui.btn(t('أنهيت لليوم', "I'm done for today"), { kind: 'txt', block: true, act: 'end' })}</div></div>`;
    },
    mount(root, p) {
      let s = ((p.min || 25) >= 45 ? 10 : 5) * 60;
      const iv = EM.st.static ? null : setInterval(() => { s = Math.max(0, s - 1); const b = root.querySelector('[data-bt]'); if (b) b.textContent = fmt(s); }, 1000);
      return () => clearInterval(iv);
    },
    acts: { end: () => { const p = EM.cur().p || {}; EM.go('focus-done', { done: p.done || p.min || 25 }, { replace: true, anim: 'tab' }); } },
  });

  /* ═══════════ focus: done ═══════════ */
  EM.reg({
    id: 'focus-done', sec: 'plan', ar: 'انتهت الجلسة', en: 'Session done', modal: true, spec: 'SCR-FOC-04',
    render(p) {
      const done = p.done || 25; const me = EM.me(); const tp = TOPICS()[EM.st.focus.topic || 0];
      const medal = `<div class="medal"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" fill="var(--pri)"/><g fill="none" stroke="var(--on-pri)" stroke-width="1.6" opacity=".5"><rect x="26" y="26" width="48" height="48" rx="4"/><rect x="26" y="26" width="48" height="48" rx="4" transform="rotate(45 50 50)"/></g></svg><span style="position:relative;color:var(--on-pri)">${ic('focus', 's32')}</span></div>`;
      const streak = EM.isBac()
        ? `<div class="card row"><span class="itile">${ic('calendar')}</span><div class="grow"><b class="t-label">${t('الإيقاع الأسبوعي', 'Weekly rhythm')} ${n(`${me.rhythm[0]}/${me.rhythm[1]}`)}</b><p class="t-micro c2">${t('يوم دراسة محسوب. هذا كل ما يهم.', 'A study day counted. That is all that matters.')}</p></div></div>`
        : `<div class="card row"><span class="itile acc">${ic('flame')}</span><div class="grow"><b class="t-label">${t(`السلسلة محفوظة · ${me.streak} أيام`, `Streak kept · ${me.streak} days`)}</b><p class="t-micro c2">${t('الدقائق أُضيفت إلى هدف اليوم.', "Minutes added to today's goal.")}</p></div></div>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 16px)"><div class="celebrate">${medal}<h1 class="t-h1">${t(`${done} دقيقة تركيز`, `${done} focused minutes`)}</h1><p class="c2 t-body-s">${T(tp[1])}</p>
        ${ui.stat3([{ v: String(done), l: t('دقيقة', 'minutes'), icon: 'clock', cls: 'cp' }, { v: String(weekMin() + done), l: t('هذا الأسبوع', 'this week'), icon: 'chart', cls: 'cacc' }, { v: EM.isBac() ? `${me.rhythm[0]}/${me.rhythm[1]}` : String(me.streak), l: EM.isBac() ? t('أيام', 'days') : t('السلسلة', 'streak'), icon: EM.isBac() ? 'calendar' : 'flame', cls: 'cgold' }])}</div>
        <div class="pad col gap3">${streak}<div class="card row"><span class="itile hint">${ic('edit')}</span><div class="grow"><b class="t-label">${t('ماذا أنجزت؟', 'What did you get done?')}</b><p class="t-micro c2">${t('سطر واحد يساعدك غدًا', 'One line helps you tomorrow')}</p></div>${ui.btn(t('دوّن', 'Note'), { kind: 'ton', size: 'sm', act: 'note' })}</div></div></div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('عودة إلى الرئيسية', 'Back to home'), { block: true, size: 'lg', act: 'home' })}${ui.btn(t('جلسة أخرى', 'Another session'), { kind: 'txt', block: true, go: 'focus' })}</div></div>`;
    },
    mount() { setTimeout(() => ui.confetti(18), 200); },
    acts: {
      home: () => EM.reset('home', {}, 'down'),
      note: () => EM.toast(t('حُفظت الملاحظة في دفتر الجلسات', 'Note saved to your session log'), { icon: 'check' }),
    },
  });
})();
