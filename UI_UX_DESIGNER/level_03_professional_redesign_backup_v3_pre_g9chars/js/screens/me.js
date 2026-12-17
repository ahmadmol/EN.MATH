/* EN.MATH L3 · Me hub (SCR-ME-*), my character (room + picker), settings, privacy and help.
   One Me tab: segments التقدّم · الخطة · الإنجازات, then the general list. Everything stays on the device (no accounts, no sync). */
(function () {
  const { t, T, ui, ic, M } = EM;

  EM.css(`
  .me-head { margin: 0 var(--gutter); border-radius: var(--r-lg); background: linear-gradient(160deg, var(--pri-soft), var(--surface) 62%); border: 1px solid var(--line); padding: var(--s4) var(--s5) 0; display:flex; gap: var(--s3); align-items:flex-end; position:relative; overflow:hidden; box-shadow: var(--hl), var(--e1); }
  .me-head .room { position:relative; width:118px; height:124px; display:grid; place-items:end center; flex:none; cursor:pointer; }
  .me-head .room::before { content:''; position:absolute; bottom:-30px; width:150px; height:150px; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 26%, transparent), transparent); }
  .me-head .room .cmp { position:relative; }
  .me-head .tx { padding-bottom: var(--s4); }
  .ch-room { position:relative; display:grid; place-items:end center; height: 270px; margin: var(--s2) var(--gutter) 0; border-radius: var(--r-lg); overflow:hidden; background: radial-gradient(120% 80% at 50% 100%, color-mix(in srgb, var(--pri) 22%, var(--surface)) 0%, var(--surface-2) 60%); }
  .ch-room .floor { position:absolute; bottom: -40px; width: 120%; height: 90px; border-radius: 50%; background: color-mix(in srgb, var(--pri) 16%, var(--surface)); }
  .ch-room [data-cmp] { position:relative; cursor:pointer; }
  .ch-room .mood-tag { position:absolute; top: var(--s3); inset-inline-start: var(--s3); }
  .ch-moods { display:flex; gap: var(--s2); overflow-x:auto; padding: var(--s3) var(--gutter) var(--s1); scrollbar-width:none; }
  .ch-moods .chip { flex:none; }
  .ch-pick { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s3); padding: 0 var(--gutter); }
  .ch-card { position:relative; border-radius: var(--r-lg); border: 1.5px solid var(--line); background: var(--surface); padding: var(--s3) var(--s2) var(--s3); display:flex; flex-direction:column; align-items:center; gap: 4px; overflow:hidden; transition: transform var(--d-md) var(--e-spring2), border-color var(--d-sm), box-shadow var(--d-sm); box-shadow: var(--hl), var(--e1); }
  .ch-card::before { content:''; position:absolute; inset: auto -20% -42% -20%; height: 70%; border-radius:50%; background: color-mix(in srgb, var(--pri) 12%, transparent); }
  .ch-card > * { position:relative; }
  .ch-card[aria-pressed="true"] { border-color: var(--pri); box-shadow: 0 0 0 3px color-mix(in srgb, var(--pri) 22%, transparent), var(--e2); transform: translateY(-2px); }
  .ch-card .ok { position:absolute; top: 10px; inset-inline-end: 10px; width: 26px; height: 26px; border-radius: 50%; background: var(--pri); color: var(--on-pri); display:none; place-items:center; }
  .ch-card[aria-pressed="true"] .ok { display:grid; animation: pop var(--d-md) var(--e-spring2); }
  .ch-card b { font: 600 var(--t-h3, 1.05rem)/1.3 var(--f-display); }
  .ch-card small { font-size: var(--t-micro); color: var(--ink-2); text-align:center; line-height:1.4; }
  .me-head .tx { position:relative; flex:1; min-width:0; }
  .me-head h1 { font: 600 var(--t-h1)/1.2 var(--f-display); }
  .me-head .lvl { display:flex; align-items:center; gap: var(--s2); margin-top: 6px; font-size: var(--t-label-s); color: var(--ink-2); }
  .me-head .bar { margin-top: 8px; }
  .me-cnt { display:flex; gap: var(--s2); margin-top: var(--s3); }
  .me-seg { margin: var(--s5) var(--gutter) var(--s4); }
  .me-kpi { display:grid; grid-template-columns: repeat(3,1fr); gap: var(--s2); margin: 0 var(--gutter); }
  .me-kpi .card { padding: var(--s3); text-align:center; }
  .me-kpi b { display:block; font: 600 1.25rem var(--f-latin); font-variant-numeric: tabular-nums; }
  .me-kpi small { font-size: var(--t-micro); color: var(--ink-2); }
  .me-mos { display:grid; grid-template-columns: repeat(11, 1fr); gap: 4px; }
  .me-mos i { aspect-ratio:1; border-radius: 4px; background: var(--surface-3); }
  .me-mos i.l1 { background: color-mix(in srgb, var(--pri) 22%, var(--surface-3)); } .me-mos i.l2 { background: color-mix(in srgb, var(--pri) 45%, var(--surface-3)); } .me-mos i.l3 { background: var(--pri); } .me-mos i.l4 { background: var(--gold); }
  .me-ach { display:grid; grid-template-columns: repeat(3,1fr); gap: var(--s2); margin: 0 var(--gutter); }
  .me-ach .card { padding: var(--s3); text-align:center; display:flex; flex-direction:column; align-items:center; gap:6px; }
  .me-ach .card small { font-size: var(--t-micro); color: var(--ink-2); line-height:1.35; }
  .me-ach .card .itile { width:44px; height:44px; }
  .cr-stage { display:grid; place-items:center; padding: var(--s6) 0 var(--s4); position:relative; }
  .cr-stage .floor { position:absolute; bottom: 18px; width: 180px; height: 22px; border-radius: 50%; background: var(--surface-3); filter: blur(1px); }
  .cr-stage .cmp { position:relative; cursor:pointer; }
  .cr-grid { display:grid; grid-template-columns: repeat(3,1fr); gap: var(--s2); }
  .cr-grid .opt { flex-direction:column; justify-content:center; gap: 4px; min-height: 108px; padding: var(--s2); }
  .cr-sw { display:grid; grid-template-columns: repeat(4,1fr); gap: var(--s3); }
  .cr-sw button { aspect-ratio:1; border-radius: 50%; position:relative; border: 3px solid transparent; box-shadow: inset 0 0 0 1px rgba(0,0,0,.08); }
  .cr-sw button[aria-pressed=true] { border-color: var(--ink); }
  .cr-sw button .lk { position:absolute; inset:auto -4px -4px auto; width:22px; height:22px; border-radius:50%; background: var(--surface); display:grid; place-items:center; box-shadow: var(--e1); color: var(--ink-2); }
  .cr-sw button .lk .ico { width:13px; height:13px; }
  .set-sec { margin: var(--s5) var(--gutter) var(--s2); font: 600 var(--t-label-s) var(--f-body); color: var(--ink-2); }
  .set-row { display:flex; align-items:center; gap: var(--s3); min-height: 64px; padding: var(--s3) var(--s4); }
  .set-row + .set-row { border-top: 1px solid var(--line); }
  .set-row .tx { flex:1; min-width:0; } .set-row .tx b { display:block; font-weight:600; font-size: var(--t-body-s); } .set-row .tx small { display:block; color: var(--ink-2); font-size: var(--t-label-s); margin-top:2px; line-height:1.45; }
  .set-row .segc { flex:none; }
  .set-row .stepper { display:flex; align-items:center; gap: 6px; }
  .set-row .stepper .v { min-width: 48px; text-align:center; font: 600 var(--t-label) var(--f-latin); }
  .fs-prev { margin: var(--s2) var(--gutter) 0; padding: var(--s3) var(--s4); border-radius: var(--r-md); background: var(--surface-2); font-size: var(--t-body-s); line-height:1.6; }
  .faq details { border-bottom: 1px solid var(--line); }
  .faq details:last-child { border-bottom: 0; }
  .faq summary { list-style:none; display:flex; align-items:center; gap: var(--s3); min-height: 60px; padding: var(--s3) var(--s4); font-weight:600; font-size: var(--t-body-s); cursor:pointer; }
  .faq summary::-webkit-details-marker { display:none; }
  .faq summary .ico { margin-inline-start:auto; transition: transform var(--d-md) var(--e-std); color: var(--ink-3); }
  .faq details[open] summary .ico { transform: rotate(180deg); }
  .faq details p { padding: 0 var(--s4) var(--s4); color: var(--ink-2); font-size: var(--t-body-s); line-height: 1.7; animation: fade-up var(--d-md) var(--e-dec) both; }
  .lic { font-size: var(--t-label-s); color: var(--ink-2); line-height:1.6; }
  .lic b { color: var(--ink); font-weight:600; }
  .prof { display:flex; align-items:center; gap: var(--s3); }
  .prof .av { width:56px; height:56px; border-radius: 18px; background: var(--surface-2); display:grid; place-items:center; flex:none; overflow:hidden; }
  .date-pk { display:grid; grid-template-columns: 1fr 1.4fr 1fr; gap: var(--s2); }
  .date-pk .col { align-items:center; background: var(--surface-2); border-radius: var(--r-md); padding: var(--s2); gap: 2px; }
  .date-pk .col b { font: 600 1.25rem var(--f-latin); min-height: 36px; display:grid; place-items:center; }
  .date-pk .col small { font-size: var(--t-micro); color: var(--ink-2); }
  .cd-prev { text-align:center; padding: var(--s4); border-radius: var(--r-md); background: var(--pri-soft); }
  .cd-prev b { font: 600 2rem var(--f-latin); color: var(--pri); display:block; }
  .del-field { width:100%; min-height: 52px; border-radius: var(--r-sm); border: 1.5px solid var(--line-2); background: var(--surface); padding: 0 var(--s3); font: inherit; color: var(--ink); margin-top: var(--s3); }
  `);

  const S = () => EM.data.students[EM.st.stage];
  const name = () => T(S().name);
  const room = (mood = 'welcome', size = 112) => `<div class="room" data-go="profile" role="button" aria-label="${t('شخصيتي', 'My character')}">${ui.cmp(mood, { size, force: true, crop: 'half' })}</div>`;
  const CH = () => EMA.CHARS[EM.st.avatar[EM.st.stage]];

  /* ═══════════ Me hub ═══════════ */
  EM.reg({
    id: 'me', sec: 'me', ar: 'أنا', en: 'Me', tab: 'me', nav: true, spec: 'SCR-ME-01', states: ['default', 'loading'],
    render(p, c) {
      if (c.state === 'loading') return `<div class="scr-body top-space">${ui.skel('home')}</div>`;
      const s = S(), bac = EM.isBac();
      const seg = EM.st.meSeg || 'progress';
      const xpTo = bac ? 4500 : 1500;
      const head = `<div class="me-head stagger">${room('welcome')}<div class="tx"><h1>${name()}</h1><div class="lvl">${ui.tag(`${t('المستوى', 'Level')} ${EM.n(s.level)}`, 'pri')}<span class="num">${s.xp} / ${xpTo} XP</span></div>${ui.bar(s.xp / xpTo, 'thin')}<div class="me-cnt">${bac ? ui.counter('rhythm', `${s.rhythm[0]}/${s.rhythm[1]}`, { go: 'streak', label: t('الإيقاع', 'Rhythm') }) : ui.counter('streak', s.streak, { go: 'streak', label: t('السلسلة', 'Streak') })}${ui.counter('gem', EM.st.gems[EM.st.stage], { go: 'gems', label: t('الجواهر', 'Gems') })}</div></div></div>`;
      const segs = ui.seg([{ k: 'progress', label: t('التقدّم', 'Progress') }, { k: 'plan', label: t('الخطة', 'Plan') }, { k: 'ach', label: t('الإنجازات', 'Achievements') }], seg, 'seg', 'me-seg');
      let body = '';
      if (seg === 'progress') {
        const lv = bac ? [4, 3, 3, 1, 1, 2, 2, 0, 0, 0, 0, 3, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0] : [4, 3, 3, 2, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0];
        const mins = EM.data.week.minutes[EM.st.stage].reduce((a, b) => a + b, 0);
        body = `<div class="me-kpi stagger"><div class="card"><b>${mins}</b><small>${t('دقيقة هذا الأسبوع', 'min this week')}</small></div><div class="card"><b>${EM.pct(bac ? 71 : 82)}</b><small>${t('دقة الإجابات', 'accuracy')}</small></div><div class="card"><b>${EM.pct(bac ? 58 : 64)}</b><small>${t('من أول مرة', 'first try')}</small></div></div>
          <button class="card tap mt3" style="margin-inline:var(--gutter);width:calc(100% - 2 * var(--gutter))" data-go="skillmap"><div class="row between"><b class="t-label">${t('خريطة المهارات', 'Skill map')}</b>${ic('chevF', 's20 c3')}</div><div class="me-mos mt3">${lv.map((l) => `<i class="l${l}"></i>`).join('')}</div><p class="t-micro c2 mt2">${bac ? t('المشتقات تحتاج دعمًا: وزنها في الامتحان كبير.', 'Derivatives need support: they weigh a lot in the exam.') : t('مهارة متقنة واحدة و2 ثابتتان. التالية: الكسور المختزلة.', '1 mastered and 2 proficient. Next: reduced fractions.')}</p></button>
          ${ui.sec(t('التفاصيل', 'Details'))}${ui.list([
            ui.li({ icon: 'chart', title: t('الإحصاءات', 'Statistics'), sub: t('الوقت، الدقة، ومعايرة الثقة', 'Time, accuracy and confidence'), go: 'stats' }),
            ui.li({ icon: 'mosaic', title: t('الإتقان حسب الكتاب', 'Mastery by book'), sub: bac ? t('مرتّب حسب وزن الامتحان', 'Ordered by exam weight') : t('الجبر والهندسة', 'Algebra and geometry'), go: 'mastery' }),
            ui.li({ icon: bac ? 'calendar' : 'flame', tile: bac ? '' : 'acc', title: bac ? t('إيقاع الدراسة', 'Study rhythm') : t('السلسلة', 'Streak'), sub: bac ? t(`${s.rhythm[0]} من ${s.rhythm[1]} أيام هذا الأسبوع`, `${s.rhythm[0]} of ${s.rhythm[1]} days this week`) : t(`${s.streak} أيام · ${s.shields} درع`, `${s.streak} days · ${s.shields} shields`), go: 'streak' }),
            bac ? ui.li({ icon: 'history', title: t('سجل الامتحانات التجريبية', 'Mock exam history'), sub: t('آخر نتيجة 141/200 (تقديرية)', 'Last 141/200 (estimate)'), go: 'exam-history' }) : '',
            ui.li({ icon: 'file', title: t('تقرير لولي الأمر', 'Guardian report'), sub: t('ملخص هادئ للأسبوع، يُشارك من جهازك', 'A calm weekly summary, shared from your device'), go: 'report' }),
          ])}`;
      } else if (seg === 'plan') {
        body = `<button class="card tap stagger" style="margin-inline:var(--gutter);width:calc(100% - 2 * var(--gutter))" data-go="plan"><span class="overline">${t('خطة اليوم', "Today's plan")}</span><h2 class="t-h2 mt1">${bac ? t('45 دقيقة: النهايات ثم مراجعة المشتقات', '45 min: limits, then derivatives review') : t('3 محطات: الكسور المختزلة', '3 stations: reduced fractions')}</h2><div class="mt3">${ui.bar(bac ? 0.4 : 2 / 3)}</div><p class="t-micro c2 mt2">${bac ? t('18 من 45 دقيقة', '18 of 45 min') : t('2 من 3 محطات', '2 of 3 stations')}</p></button>
          ${ui.sec(t('أدوات الخطة', 'Plan tools'))}${ui.list([
            ui.li({ icon: 'focus', tile: 'hint', title: t('جلسة تركيز', 'Focus session'), sub: t('25 دقيقة بلا مقاطعة', '25 minutes, no interruptions'), go: 'focus' }),
            ui.li({ icon: 'target', title: t('الهدف اليومي', 'Daily goal'), sub: bac ? t('45 دقيقة · 5 أيام في الأسبوع', '45 min · 5 days a week') : t('15 دقيقة يوميًا', '15 minutes a day'), go: 'goal-edit' }),
            bac ? ui.li({ icon: 'calendar', tile: 'acc', title: t('موعد الامتحان', 'Exam date'), sub: `${T(s.examDate)} · ${EM.n(s.examDays)} ${t('يومًا', 'days')}`, open: 'edit-exam-date' }) : '',
            ui.li({ icon: 'bell', title: t('التذكير اليومي', 'Daily reminder'), sub: `${t('الساعة', 'At')} ${EM.n(EM.st.reminder)}`, go: 'settings' }),
          ])}`;
      } else {
        const ach = EM.data.achievements.filter((a) => !a.bac || bac).slice(0, 6);
        body = `<div class="me-ach stagger">${ach.map((a) => `<button class="card tap" data-go="achievements"><span class="itile ${a.done ? 'gold' : 'mute'}">${ic(a.icon)}</span><b class="t-label-s">${T(a)}</b><small>${a.done ? T(a.date) : `${EM.n(a.p[0])}/${EM.n(a.p[1])}`}</small></button>`).join('')}</div>
          ${ui.sec(t('الجواهر والمتجر', 'Gems and shop'))}${ui.list([
            ui.li({ icon: 'gem', tile: 'gem', title: t('محفظة الجواهر', 'Gem wallet'), sub: t('للتجميل فقط، لا تُشترى بالمال', 'Cosmetic only, never bought with money'), end: `<b class="num cgem">${EM.st.gems[EM.st.stage]}</b>`, go: 'gems' }),
            ui.li({ icon: 'bag', tile: 'acc', title: t('المتجر', 'Shop'), sub: t('مرافق، ألوان، إكسسوارات، وثيمات للمسار', 'Companions, colours, accessories and path themes'), go: 'shop' }),
            ui.li({ icon: 'trophy', tile: 'gold', title: t('كل الإنجازات', 'All achievements'), go: 'achievements' }),
          ])}`;
      }
      const general = `${ui.sec(t('عام', 'General'))}${ui.list([
        ui.li({ icon: 'palette', title: t('شخصيتي', 'My character'), sub: T(CH()), go: 'profile' }),
        ui.li({ icon: 'gear', title: t('الإعدادات', 'Settings'), go: 'settings' }),
        ui.li({ icon: 'shield', title: t('الخصوصية والبيانات', 'Privacy and data'), sub: t('كل شيء على جهازك', 'Everything stays on your device'), go: 'privacy' }),
        ui.li({ icon: 'users', title: t('تبديل الملف', 'Switch profile'), go: 'switch-profile' }),
        ui.li({ icon: 'help', title: t('المساعدة', 'Help'), go: 'help' }),
        ui.li({ icon: 'info', title: t('حول EN.MATH', 'About EN.MATH'), go: 'about' }),
      ])}`;
      return `<div class="scr-body top-space"><div class="row between pad" style="padding-top:var(--s3);padding-bottom:var(--s3)"><h1 class="t-h1">${t('أنا', 'Me')}</h1>${ui.ibtn('gear', { go: 'settings', label: t('الإعدادات', 'Settings') })}</div>${head}${segs}<div class="enter-tab" style="animation-duration:var(--d-md)">${body}</div>${general}</div>`;
    },
    acts: { seg: (el) => { EM.st.meSeg = el.dataset.v; EM.refresh(); } },
  });

  /* ═══════════ my character (room) ═══════════ */
  const moodChips = (cur) => `<div class="ch-moods" role="tablist">${EMA.MOODS.map((m) => `<button class="chip" role="tab" data-act="mood" data-v="${m.id}" aria-pressed="${m.id === cur}">${T(m)}</button>`).join('')}</div>`;
  const PRES = () => ({ full: t('حاضرة دائمًا', 'Always present'), quiet: t('هادئة أثناء الأسئلة', 'Quiet during questions'), hidden: t('مخفية أثناء الدراسة', 'Hidden while studying') });
  EM.reg({
    id: 'profile', sec: 'me', ar: 'شخصيتي', en: 'My character', tab: 'me', spec: 'SCR-ME-02',
    render() {
      const C = CH(), mood = EM.st.chMood || 'welcome', m = EMA.MOODS.find((x) => x.id === mood) || EMA.MOODS[0];
      return ui.page({ title: t('شخصيتي', 'My character'), acts: [{ icon: 'edit', go: 'companion', label: t('تغيير', 'Change') }],
        body: `<div class="ch-room"><div class="floor"></div><span class="tag pri mood-tag" data-mt>${T(m)}</span><div data-cmp>${ui.cmp(mood, { size: 240, force: true, crop: 'half' })}</div></div>
          <div class="center col gap1 mt4"><h1 class="t-h1">${T(C)}</h1><p class="c2 t-body-s">${T(C.d)}</p><p class="t-micro c3">${t('اضغط الشخصية أو اختر حالة لترى تعابيرها', 'Tap the character or pick a state to see it')}</p></div>
          ${moodChips(mood)}
          ${ui.sec(t('أثناء الدراسة', 'While studying'))}<div class="pad"><div class="card flat row"><span class="itile sm">${ic('eye', 's20')}</span><div class="grow"><b class="t-label">${PRES()[EM.st.presence[EM.st.stage]]}</b><p class="t-micro c2">${t('غيّرها من صفحة الاختيار', 'Change it on the picker page')}</p></div></div></div>`,
        foot: ui.btn(t('اختر شخصية أخرى', 'Pick another character'), { block: true, size: 'lg', go: 'companion', icon: 'users' }) });
    },
    mount(root) {
      const box = root.querySelector('[data-cmp]');
      box.onclick = () => { const L = EMA.MOODS; const i = (L.findIndex((x) => x.id === (EM.st.chMood || 'welcome')) + 1) % L.length; EM.st.chMood = L[i].id; EM.refresh(); };
    },
    acts: { mood: (el) => { EM.st.chMood = el.dataset.v; EM.refresh(); } },
  });

  /* ═══════════ pick a character ═══════════ */
  EM.reg({
    id: 'companion', sec: 'me', ar: 'اختيار الشخصية', en: 'Choose a character', tab: 'me', spec: 'SCR-ME-03',
    render() {
      const st = EM.st.stage, pres = EM.st.presence[st], cur = EM.st.avatar[st];
      const list = Object.keys(EMA.CHARS).filter((k) => EMA.CHARS[k].stage === st);
      return ui.page({ title: t('اختر شخصيتك', 'Choose your character'),
        body: `<p class="pad c2 t-body-s" style="margin-top:var(--s2);line-height:1.7">${EM.isBac() ? t('ترافقك في الخطة والامتحانات بهدوء، وتظهر في اللحظات المهمة.', 'It joins your plan and exams calmly and shows up at the moments that matter.') : t('ترافقك في المسار، تشجّعك عند الصواب وتساعدك عند الخطأ.', 'It walks the path with you, cheers right answers and helps after mistakes.')}</p>
          <div class="ch-pick stagger mt3">${list.map((k) => { const C = EMA.CHARS[k]; return `<button class="ch-card" data-act="pick" data-v="${k}" aria-pressed="${k === cur}"><span class="ok">${ic('check', 's16')}</span>${EMA.char(k, k === cur ? 'welcome' : 'idle', { size: 140 })}<b>${T(C)}</b><small>${T(C.d)}</small></button>`; }).join('')}</div>
          ${ui.sec(t('حالاتها', 'Its states'))}<div class="ch-moods">${['correct', 'think', 'retry', 'celebrate', 'rest'].map((m) => `<div class="col center gap1" style="flex:none;width:84px">${EMA.char(cur, m, { size: 76, anim: false })}<small class="t-micro c2">${T(EMA.MOODS.find((x) => x.id === m))}</small></div>`).join('')}</div>
          ${ui.sec(t('الحضور أثناء الدراسة', 'Presence while studying'))}<div class="pad">${ui.seg([{ k: 'full', label: t('حاضرة', 'Present') }, { k: 'quiet', label: t('هادئة', 'Quiet') }, { k: 'hidden', label: t('مخفية', 'Hidden') }], pres, 'pres')}
          <p class="t-micro c2 mt2" style="line-height:1.6">${{ full: t('تظهر في المسار وتتفاعل مع إجاباتك.', 'Shows on the path and reacts to your answers.'), quiet: t('تظهر في لحظات قليلة فقط، وتهدأ أثناء الأسئلة. مناسب للبكالوريا.', 'Shows only at a few moments and stays calm during questions. Suits the Baccalaureate.'), hidden: t('لا تظهر أثناء الدراسة. تجدها في صفحة «شخصيتي» فقط.', 'Never shows while studying. You find it only on "My character".') }[pres]}</p></div>`,
        foot: ui.btn(t('تم', 'Done'), { block: true, size: 'lg', back: true }) });
    },
    acts: {
      pick: (el) => { EM.st.avatar[EM.st.stage] = el.dataset.v; EM.refresh(); EM.toast(t(`اخترت ${EMA.CHARS[el.dataset.v].ar}`, `You picked ${EMA.CHARS[el.dataset.v].en}`), { icon: 'check' }); },
      pres: (el) => { EM.st.presence[EM.st.stage] = el.dataset.v; EM.refresh(); },
    },
  });

  /* ═══════════ settings ═══════════ */
  const row = (icon, title, sub, end) => `<div class="set-row"><span class="itile sm mute">${ic(icon, 's20')}</span><div class="tx"><b>${title}</b>${sub ? `<small>${sub}</small>` : ''}</div>${end}</div>`;
  EM.reg({
    id: 'settings', sec: 'me', ar: 'الإعدادات', en: 'Settings', tab: 'me', spec: 'SCR-SET-01',
    render() {
      const s = EM.st;
      return ui.page({ title: t('الإعدادات', 'Settings'), large: true,
        body: `<div class="set-sec">${t('العرض', 'Display')}</div><div class="list">
          ${row('globe', t('اللغة', 'Language'), t('تتغيّر الواجهة فورًا', 'The interface switches at once'), ui.seg([{ k: 'ar', label: 'العربية' }, { k: 'en', label: 'English' }], s.lang, 'lang'))}
          ${row(s.theme === 'dark' ? 'moon' : 'sun', t('المظهر', 'Appearance'), '', ui.seg([{ k: 'light', label: t('فاتح', 'Light') }, { k: 'dark', label: t('داكن', 'Dark') }], s.theme, 'theme'))}
          ${row('textsize', t('حجم النص', 'Text size'), t('يكبر النص والرياضيات معًا', 'Text and maths scale together'), `<div class="stepper">${ui.ibtn('minus', { cls: 'ton', act: 'fs', data: { d: '-1' }, label: t('أصغر', 'Smaller') })}<span class="v">${Math.round(s.fs * 100)}%</span>${ui.ibtn('plus', { cls: 'ton', act: 'fs', data: { d: '1' }, label: t('أكبر', 'Larger') })}</div>`)}
          ${row('motion', t('تقليل الحركة', 'Reduce motion'), t('انتقالات أقصر بلا ارتداد', 'Shorter transitions, no bounce'), ui.sw(s.motion === 'reduced', 'motion', t('تقليل الحركة', 'Reduce motion')))}
          </div><div class="fs-prev">${t('مثال:', 'Example:')} ${M('\\frac{12}{18}=\\frac{2}{3}')} ${t('— هكذا يظهر النص والرياضيات بالحجم المختار.', '— this is how text and maths look at this size.')}</div>
          <div class="set-sec">${t('الدراسة', 'Study')}</div><div class="list">
          ${row('palette', t('حضور المرافق', 'Companion presence'), { full: t('حاضر', 'Present'), quiet: t('هادئ', 'Quiet'), hidden: t('مخفي', 'Hidden') }[s.presence[s.stage]], `<button class="btn btn-txt sm" data-go="companion">${t('تغيير', 'Change')}</button>`)}
          ${row('bell', t('التذكير اليومي', 'Daily reminder'), `${t('الساعة', 'At')} ${EM.n(s.reminder)}`, ui.sw(s.remindOn !== false, 'remind', t('التذكير', 'Reminder')))}
          ${row('sigma', t('الأرقام والرموز', 'Numerals and symbols'), t('أرقام 0–9 ورموز لاتينية داخل الرياضيات كما في كتب الوزارة', 'Digits 0–9 and Latin symbols in maths, as in the ministry books'), `<button class="ibtn" data-act="numInfo" aria-label="info">${ic('info')}</button>`)}
          </div>
          <div class="set-sec">${t('الصوت واللمس', 'Sound and touch')}</div><div class="list">
          ${row('sound', t('الأصوات', 'Sounds'), t('أصوات خفيفة عند الإجابة', 'Soft sounds on answers'), ui.sw(s.sound, 'sound', t('الأصوات', 'Sounds')))}
          ${row('vibrate', t('الاهتزاز', 'Haptics'), t('اهتزاز قصير عند لوحة المفاتيح والإجابة الصحيحة', 'A short tick on keys and correct answers'), ui.sw(s.haptics, 'haptics', t('الاهتزاز', 'Haptics')))}
          </div>
          <div class="set-sec">${t('الحساب والبيانات', 'Profile and data')}</div>${ui.list([
            ui.li({ icon: 'swap', title: t('المرحلة الدراسية', 'School stage'), sub: EM.isBac() ? t('البكالوريا', 'Baccalaureate') : t('التاسع', 'Grade 9'), act: 'stage' }),
            ui.li({ icon: 'shield', title: t('الخصوصية والبيانات', 'Privacy and data'), go: 'privacy' }),
            ui.li({ icon: 'info', title: t('حول التطبيق', 'About'), go: 'about' }),
          ])}<p class="pad t-micro c3 mt4">EN.MATH · ${t('الإصدار', 'Version')} <span class="num">0.9.0</span></p>`,
      });
    },
    acts: {
      lang: (el) => EM.set({ lang: el.dataset.v }),
      theme: (el) => EM.set({ theme: el.dataset.v }),
      fs: (el) => EM.set({ fs: Math.max(1, Math.min(1.6, +(EM.st.fs + +el.dataset.d * 0.15).toFixed(2))) }),
      motion: () => EM.set({ motion: EM.st.motion === 'reduced' ? 'full' : 'reduced' }),
      sound: () => EM.set({ sound: !EM.st.sound }),
      haptics: () => EM.set({ haptics: !EM.st.haptics }),
      remind: () => { const on = EM.st.remindOn === false; EM.set({ remindOn: on }); if (on) EM.go('sys-notify'); },
      numInfo: () => EM.dialog({ icon: 'sigma', title: t('الأرقام في EN.MATH', 'Numerals in EN.MATH'), body: t('نكتب الأرقام 0–9 والرموز x وy وf كما في كتب الرياضيات السورية، والتعابير الرياضية تُقرأ من اليسار إلى اليمين داخل النص العربي.', 'Digits 0–9 and symbols x, y, f follow the Syrian maths books; expressions read left to right inside Arabic text.'), html: `<div class="mb s mt3">${M("f(x)=3x^{2}+2\\quad f'(2)=14")}</div>` }),
      stage: () => EM.dialog({ icon: 'swap', title: t('تغيير المرحلة؟', 'Change stage?'), body: t('لكل مرحلة ملف مستقل بتقدّمه. يمكنك التبديل بين الملفين متى شئت.', 'Each stage has its own profile and progress. You can switch any time.'), actions: [{ label: t('إلغاء', 'Cancel') }, { label: EM.isBac() ? t('إلى التاسع', 'To Grade 9') : t('إلى البكالوريا', 'To Baccalaureate'), kind: 'pri', act: () => { EM.set({ stage: EM.isBac() ? 'g9' : 'bac' }, { redraw: false }); EM.reset('home'); } }] }),
    },
  });

  /* ═══════════ privacy & data ═══════════ */
  EM.reg({
    id: 'privacy', sec: 'me', ar: 'الخصوصية والبيانات', en: 'Privacy and data', tab: 'me', spec: 'SCR-SET-02', states: ['default', 'success'],
    render(p, c) {
      return ui.page({ title: t('الخصوصية والبيانات', 'Privacy and data'),
        body: `<div class="pad"><div class="card tint row">${ui.cmp('idle', { size: 64, force: true })}<div class="grow"><b class="t-label">${t('كل شيء على هذا الجهاز', 'Everything stays on this device')}</b><p class="t-micro c2 mt1" style="line-height:1.6">${t('لا حسابات، لا مزامنة، لا إعلانات، ولا تتبّع. لا يغادر شيء جهازك إلا إذا صدّرته بنفسك.', 'No accounts, no sync, no ads and no tracking. Nothing leaves your device unless you export it yourself.')}</p></div></div></div>
          ${c.state === 'success' ? `<div class="pad mt3">${ui.banner('check', t('حُفظت النسخة في «التنزيلات/EN.MATH».', 'Backup saved to "Downloads/EN.MATH".'), 'ok')}</div>` : ''}
          ${ui.sec(t('النسخ الاحتياطي', 'Backup'))}${ui.list([
            ui.li({ icon: 'download', title: t('تصدير نسخة احتياطية', 'Export a backup'), sub: t('ملف واحد فيه تقدّمك وأخطاؤك وإعداداتك', 'One file with your progress, mistakes and settings'), act: 'export' }),
            ui.li({ icon: 'upload', title: t('استيراد نسخة', 'Import a backup'), sub: t('من ملف على جهازك أو من إصدار أقدم', 'From a file on your device or an older version'), go: 'legacy-import' }),
          ])}
          ${ui.sec(t('ما الذي يُحفظ؟', 'What is stored?'))}<div class="pad"><div class="card"><ul class="t-body-s c2" style="line-height:1.9;padding-inline-start:1.2em">
            <li>${t('تقدّمك في المحطات والمهارات', 'Your progress in stations and skills')}</li><li>${t('دفتر الأخطاء وجدول المراجعة', 'The mistakes notebook and review schedule')}</li><li>${t('الجواهر والمتجر والمرافق', 'Gems, shop and companion')}</li><li>${t('إعداداتك', 'Your settings')}</li></ul></div></div>
          ${ui.sec(t('منطقة الخطر', 'Danger zone'))}${ui.list([ui.li({ icon: 'trash', tile: 'bad', title: `<span class="cbad">${t('حذف كل البيانات', 'Delete all data')}</span>`, sub: t('لا يمكن التراجع، صدّر نسخة أولًا', 'Cannot be undone; export first'), act: 'del' })])}`,
      });
    },
    acts: {
      export: () => EM.sheet(`<div class="center col gap2"><span class="itile lg">${ic('download', 's28')}</span><h2>${t('تصدير نسخة احتياطية', 'Export a backup')}</h2><p class="t-body-s c2" style="text-align:center">${t('سيُفتح منتقي الملفات في النظام لتختار مكان الحفظ.', 'The system file picker opens so you choose where to save.')}</p></div><div class="card flat row mt4"><span class="itile sm">${ic('file', 's20')}</span><div class="grow"><b class="t-label-s num">enmath-backup-2026-12-13.json</b><p class="t-micro c2 num">148 KB</p></div></div><div class="col gap2 mt5">${ui.btn(t('اختر المكان واحفظ', 'Choose a place and save'), { block: true, size: 'lg', act: 'saved' })}${ui.btn(t('إلغاء', 'Cancel'), { kind: 'txt', block: true, close: true })}</div>`, { def: { acts: { saved: () => { EM.closeTop(); EM.st.state = 'success'; EM.refresh(); } } } }),
      del: () => EM.dialog({ icon: 'trash', tone: 'bad', title: t('حذف كل البيانات؟', 'Delete all data?'), body: t('سيُحذف تقدّمك وأخطاؤك وجواهرك من هذا الجهاز نهائيًا. لا يمكن استعادتها إلا من نسخة احتياطية.', 'Your progress, mistakes and gems will be removed from this device for good. Only a backup can bring them back.'), actions: [{ label: t('إلغاء', 'Cancel') }, { label: t('متابعة', 'Continue'), kind: 'danger', act: () => {
        EM.dialog({ icon: 'alert', tone: 'bad', modal: true, title: t('تأكيد أخير', 'Final confirmation'), body: t('اكتب «حذف» للتأكيد.', 'Type "delete" to confirm.'), html: `<input class="del-field" data-delf aria-label="${t('تأكيد', 'confirm')}">`, actions: [{ label: t('إلغاء', 'Cancel') }, { label: t('احذف نهائيًا', 'Delete for good'), kind: 'danger', act: () => EM.toast(t('في النموذج: لم يُحذف شيء.', 'Prototype: nothing was deleted.'), { icon: 'info' }) }] });
      } }] }),
    },
  });

  /* ═══════════ profiles on this device ═══════════ */
  EM.reg({
    id: 'switch-profile', sec: 'me', ar: 'تبديل الملف', en: 'Switch profile', overlay: true, base: 'me', spec: 'SCR-ME-04',
    render() {
      const P = [{ st: 'g9', n: EM.data.students.g9.name, sub: t('التاسع · المستوى 7', 'Grade 9 · level 7'), c: EM.st.companion.g9 }, { st: 'bac', n: EM.data.students.bac.name, sub: t('البكالوريا · المستوى 14', 'Baccalaureate · level 14'), c: EM.st.companion.bac }];
      return `<h2>${t('من يدرس الآن؟', 'Who is studying now?')}</h2><p class="t-body-s c2 mt1">${t('ملفات محفوظة على هذا الجهاز فقط.', 'Profiles saved on this device only.')}</p>
        <div class="col gap2 mt4">${P.map((x) => `<button class="opt" data-act="pick" data-v="${x.st}" aria-pressed="${EM.st.stage === x.st}"><span class="prof grow"><span class="av">${EMA.char(EM.st.avatar[x.st], 'idle', { size: 56, crop: 'bust', anim: false })}</span><span><b style="display:block;font-weight:600">${T(x.n)}</b><small class="c2 t-label-s">${x.sub}</small></span></span>${EM.st.stage === x.st ? ic('check', 's20 cp') : ''}</button>`).join('')}
        <button class="opt" data-go="profile-new"><span class="itile sm mute">${ic('userplus', 's20')}</span><b class="grow" style="font-weight:600">${t('ملف جديد', 'New profile')}</b></button></div>`;
    },
    acts: { pick: (el) => { EM.closeTop(); EM.set({ stage: el.dataset.v }, { redraw: false }); setTimeout(() => EM.reset('home'), 60); } },
  });

  /* ═══════════ help ═══════════ */
  EM.reg({
    id: 'help', sec: 'me', ar: 'المساعدة', en: 'Help', tab: 'me', spec: 'SCR-ME-05',
    render() {
      const Q = [
        [t('متى تظهر التلميحات؟', 'When do hints appear?'), t('بعد محاولتك الأولى. أربع درجات: إشارة، استراتيجية، خطوة محلولة، ثم الحل الكامل. التلميحات لا تكلّف جواهر أبدًا.', 'After your first try. Four rungs: nudge, strategy, worked step, full solution. Hints never cost gems.')],
        [t('ماذا يحدث عندما أخطئ؟', 'What happens when I get it wrong?'), t('نشرح ما تعنيه إجابتك ونعطيك محاولة ثانية. الخطأ يذهب إلى دفترك ويعود بصيغة جديدة في جولة الإصلاح. لا قلوب ولا عقوبات.', 'We explain what your answer means and give you a second try. The mistake goes to your notebook and returns as a new variant in the fix round. No hearts, no penalties.')],
        [t('ما فائدة الجواهر؟', 'What are gems for?'), t('للتجميل فقط: ألوان وإكسسوارات وثيمات. تُكسب بالدراسة، ولا تُشترى بالمال، ولا تفتح أي درس.', 'Cosmetics only: colours, accessories and themes. Earned by studying, never bought with money, and they never unlock a lesson.')],
        [t('هل يعمل التطبيق دون إنترنت؟', 'Does it work offline?'), t('نعم، بالكامل. المحتوى والحل والمراجعة كلها على جهازك.', 'Yes, fully. Content, solving and review all run on your device.')],
        [t('كيف تُحسب الجاهزية؟', 'How is readiness computed?'), t('متوسط إتقانك للوحدات موزونًا بوزن كل وحدة في الامتحان. إنها تقدير يساعدك على الترتيب، لا علامة رسمية.', "Your mastery averaged by each unit's exam weight. It is an estimate to guide you, not an official mark.")],
      ];
      return ui.page({ title: t('المساعدة', 'Help'), large: true,
        body: `<div class="list faq">${Q.map(([q, a], i) => `<details${i === 0 ? ' open' : ''}><summary>${q}${ic('chevD', 's20')}</summary><p>${a}</p></details>`).join('')}</div>
          ${ui.sec(t('المزيد', 'More'))}${ui.list([
            ui.li({ icon: 'play', title: t('أعد عرض المقدمة', 'Replay the introduction'), go: 'onboarding' }),
            ui.li({ icon: 'keypad', title: t('كيف أستخدم لوحة الرياضيات؟', 'How do I use the maths keypad?'), go: 'keypad' }),
            ui.li({ icon: 'refresh', title: t('كيف تعمل المراجعة؟', 'How does review work?'), go: 'review-method' }),
          ])}`,
      });
    },
  });

  /* ═══════════ about ═══════════ */
  EM.reg({
    id: 'about', sec: 'me', ar: 'حول التطبيق', en: 'About', tab: 'me', spec: 'SCR-ME-06',
    render() {
      return ui.page({ title: t('حول EN.MATH', 'About EN.MATH'),
        body: `<div class="celebrate" style="padding-top:var(--s4)"><span class="cp">${ui.mark(72, { dot: 'var(--bg)' })}</span><h1 class="t-h1" style="font-family:var(--f-latin);letter-spacing:.02em">EN.MATH</h1><p class="c2 t-body-s">${t('رياضيات التاسع والبكالوريا، تتعلّمها بالفعل.', 'Grade 9 and Baccalaureate maths, learned by doing.')}</p><span class="tag num">0.9.0 · 2026-12</span></div>
          ${ui.sec(t('مبادئنا', 'Our principles'))}<div class="pad"><div class="card"><ul class="t-body-s c2" style="line-height:1.9;padding-inline-start:1.2em"><li>${t('يعمل دون إنترنت بالكامل', 'Works fully offline')}</li><li>${t('لا إعلانات، لا تتبّع، لا مدفوعات', 'No ads, no tracking, no payments')}</li><li>${t('الأخطاء جزء من التعلّم، لا عقوبات', 'Mistakes are part of learning, no penalties')}</li></ul></div></div>
          ${ui.sec(t('مصادر المحتوى', 'Content sources'))}<div class="pad"><div class="card lic">${t('مبني على منهاج الرياضيات السوري: <b>التاسع</b> (2025–2026) و<b>البكالوريا العلمية</b> (2023–2024). الأسئلة مكتوبة للتطبيق ومراجَعة مقابل الكتب.', 'Built on the Syrian maths curriculum: <b>Grade 9</b> (2025–26) and <b>Scientific Baccalaureate</b> (2023–24). Questions are written for the app and checked against the books.')}</div></div>
          ${ui.sec(t('التراخيص', 'Licences'))}<div class="pad"><div class="card lic"><p><b>Readex Pro</b> · SIL Open Font License 1.1</p><p class="mt2"><b>IBM Plex Sans Arabic</b> · SIL Open Font License 1.1</p><p class="mt2"><b>Inter</b> · SIL Open Font License 1.1</p><p class="mt2"><b>STIX Two Math</b> · SIL Open Font License 1.1</p><p class="mt2">${t('الأيقونات والمرافقون والرسوم مصممة خصيصًا لـ EN.MATH.', 'Icons, companions and illustrations are drawn for EN.MATH.')}</p></div></div>`,
      });
    },
  });

  /* ═══════════ exam date (BAC) ═══════════ */
  const MONTHS = [['كانون الثاني', 'Jan'], ['شباط', 'Feb'], ['آذار', 'Mar'], ['نيسان', 'Apr'], ['أيار', 'May'], ['حزيران', 'Jun'], ['تموز', 'Jul'], ['آب', 'Aug'], ['أيلول', 'Sep'], ['تشرين الأول', 'Oct'], ['تشرين الثاني', 'Nov'], ['كانون الأول', 'Dec']];
  EM.reg({
    id: 'edit-exam-date', sec: 'me', ar: 'موعد الامتحان', en: 'Exam date', overlay: true, base: 'me', stages: ['bac'], alt: 'goal-edit', spec: 'SCR-ME-07',
    render(p) {
      const d = p.d || { day: 20, m: 4, y: 2027 };
      const dt = new Date(d.y, d.m, d.day), ref = new Date(2026, 11, 8);
      const days = Math.round((dt - ref) / 864e5);
      const col = (k, v, lbl) => `<div class="col">${ui.ibtn('chevU', { act: 'dt', data: { k, d: '1' }, label: '+' })}<b>${v}</b>${ui.ibtn('chevD', { act: 'dt', data: { k, d: '-1' }, label: '−' })}<small>${lbl}</small></div>`;
      return `<h2>${t('موعد امتحان البكالوريا', 'Baccalaureate exam date')}</h2><p class="t-body-s c2 mt1">${t('تُبنى خطتك العكسية من هذا الموعد.', 'Your backward plan is built from this date.')}</p>
        <div class="date-pk mt4" data-pk>${col('day', `<span class="num">${d.day}</span>`, t('اليوم', 'Day'))}${col('m', t(MONTHS[d.m][0], MONTHS[d.m][1]), t('الشهر', 'Month'))}${col('y', `<span class="num">${d.y}</span>`, t('السنة', 'Year'))}</div>
        <div class="cd-prev mt4"><b>${days}</b><span class="t-label-s c2">${t('يومًا حتى الامتحان', 'days until the exam')}</span></div>
        <div class="col gap2 mt5">${ui.btn(t('احفظ الموعد', 'Save date'), { block: true, size: 'lg', act: 'saveDate' })}${ui.btn(t('لا أعرف بعد', "I don't know yet"), { kind: 'txt', block: true, act: 'unknown' })}</div>`;
    },
    mount(sh, p) { sh.__d = Object.assign({ day: 20, m: 4, y: 2027 }, p.d); },
    acts: {
      dt: (el) => { const sh = el.closest('.sheet'); const d = sh.__d; const k = el.dataset.k, v = +el.dataset.d; if (k === 'day') d.day = ((d.day - 1 + v + 31) % 31) + 1; if (k === 'm') d.m = (d.m + v + 12) % 12; if (k === 'y') d.y = Math.max(2026, Math.min(2028, d.y + v)); const def = EM.screens['edit-exam-date']; const tmp = document.createElement('div'); tmp.innerHTML = def.render({ d }); sh.querySelectorAll(':scope > :not(.grab)').forEach((n) => n.remove()); sh.append(...tmp.childNodes); },
      saveDate: () => { EM.closeTop(); EM.toast(t('حُدّث الموعد وأُعيد بناء الخطة.', 'Date updated and the plan rebuilt.'), { icon: 'check' }); },
      unknown: () => { EM.closeTop(); EM.toast(t('سنفترض منتصف أيار حتى تحدده.', 'We will assume mid-May until you set it.'), { icon: 'info' }); },
    },
  });
})();
