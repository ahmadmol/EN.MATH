/* EN.MATH L3 · system states (SCR-SYS-01..07): cold start, unexpected error, newer-version data (read-only),
   corrupt data recovery, notification rationale, content update, permission denied.
   Tone: calm, specific, always says what is safe and what the student can do next. */
(function () {
  const { t, T, ui, ic } = EM;
  const oct = (size, fill, inner, cls = '') => `<span class="sy-oct ${cls}" style="width:${size}px;height:${size}px"><svg viewBox="0 0 100 100" aria-hidden="true"><path d="${ui.OCT}" fill="${fill}"/></svg><span>${inner}</span></span>`;
  const brand = (s, o) => (ui.brand ? ui.brand(s, o) : ui.mark(s));

  EM.css(`
  .sy-oct { position:relative; display:grid; place-items:center; flex:none; }
  .sy-oct > svg { position:absolute; inset:0; width:100%; height:100%; }
  .sy-oct > span { position:relative; display:grid; place-items:center; }
  .sy-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding: var(--s6) var(--s6) var(--s4); }
  .sy-hero h1 { font: 600 var(--t-h1)/1.25 var(--f-display); text-wrap: balance; }
  .sy-hero p { color: var(--ink-2); font-size: var(--t-body-s); line-height:1.65; max-width: 32ch; text-wrap: pretty; }
  .sy-load { position:absolute; inset:0; display:flex; flex-direction:column; background: var(--bg); }
  .sy-load .br { display:flex; align-items:center; gap: var(--s3); padding: calc(var(--inset-top) + 18px) var(--gutter) var(--s2); color: var(--pri); }
  .sy-load .br b { font: 600 1.1rem var(--f-latin); color: var(--ink); direction:ltr; }
  .sy-load .br .en-mark { animation: breathe 2.4s ease-in-out infinite; }
  .sy-load .msg { margin-top:auto; padding: var(--s4) var(--gutter) calc(var(--inset-bottom) + 24px); display:flex; align-items:center; justify-content:center; gap: var(--s2); color: var(--ink-2); font-size: var(--t-label-s); }
  .sy-code { display:flex; align-items:center; gap: var(--s2); background: var(--surface-2); border-radius: var(--r-sm); padding: var(--s2) var(--s3); font: 500 12px var(--f-latin); color: var(--ink-2); direction:ltr; }
  .sy-code span { flex:1; }
  .sy-ro { position:sticky; top:0; z-index:3; margin: 0 var(--gutter); }
  .sy-dim { opacity:.6; pointer-events:none; filter: saturate(.6); }
  .sy-opts { display:flex; flex-direction:column; gap: var(--s2); padding: 0 var(--gutter); }
  .sy-opt { display:flex; align-items:flex-start; gap: var(--s3); padding: var(--s4); border-radius: var(--r-md); border:1.5px solid var(--line-2); background: var(--surface); text-align:start; width:100%; transition: all var(--d-sm); }
  .sy-opt[aria-pressed="true"] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri); }
  .sy-opt.danger[aria-pressed="true"] { border-color: var(--bad); background: var(--bad-cont); box-shadow: inset 0 0 0 1px var(--bad); }
  .sy-opt .tx { flex:1; }
  .sy-opt .tx b { display:block; font-weight:600; font-size: var(--t-body-s); }
  .sy-opt .tx small { display:block; color: var(--ink-2); font-size: var(--t-label-s); margin-top:2px; line-height:1.5; }
  .sy-opt .radio { margin-top: 2px; }
  .sy-opt[aria-pressed="true"] .radio { border-color: var(--pri); box-shadow: inset 0 0 0 5px var(--pri); }
  .sy-opt.danger[aria-pressed="true"] .radio { border-color: var(--bad); box-shadow: inset 0 0 0 5px var(--bad); }
  .sy-notif { margin: 0 var(--gutter); background: var(--surface); border-radius: 20px; box-shadow: var(--e2); padding: var(--s3) var(--s4); display:flex; gap: var(--s3); align-items:flex-start; animation: fade-up var(--d-xl) var(--e-dec) .2s both; }
  .sy-notif .ap { width:36px; height:36px; border-radius:10px; background: var(--pri); color: var(--on-pri); display:grid; place-items:center; flex:none; }
  .sy-notif .h { display:flex; justify-content:space-between; font-size: var(--t-micro); color: var(--ink-3); }
  .sy-notif b { display:block; font-size: var(--t-label-s); margin-top:2px; }
  .sy-notif p { font-size: var(--t-label-s); color: var(--ink-2); margin-top:2px; }
  .sy-new { display:flex; flex-direction:column; gap: var(--s2); }
  .sy-ver { display:flex; align-items:center; justify-content:center; gap: var(--s3); font: 600 var(--t-label) var(--f-latin); direction:ltr; }
  .sy-ver span { padding: 4px 10px; border-radius: var(--r-full); background: var(--surface-2); }
  .sy-ver span.n { background: var(--pri-cont); color: var(--on-pri-cont); }
  .sy-fix { counter-reset: s; display:flex; flex-direction:column; gap: var(--s2); padding: 0 var(--gutter); }
  .sy-fix li { list-style:none; display:flex; gap: var(--s3); align-items:flex-start; background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3) var(--s4); font-size: var(--t-body-s); line-height:1.55; }
  .sy-fix li::before { counter-increment: s; content: counter(s); width:26px; height:26px; border-radius:50%; background: var(--pri-soft); color: var(--pri); display:grid; place-items:center; font: 700 12px var(--f-latin); flex:none; }
  .sy-fix .path { display:inline-flex; flex-wrap:wrap; gap:4px; align-items:center; margin-top:4px; }
  .sy-fix .path span { background: var(--surface-2); border-radius:6px; padding: 1px 8px; font-size: var(--t-label-s); font-weight:600; }
  .sy-perm { position:absolute; inset:auto var(--s4) calc(var(--inset-bottom) + var(--s4)); z-index:40; background: var(--surface); border-radius: 28px; padding: var(--s5); box-shadow: var(--e3); animation: rise var(--d-lg) var(--e-dec) both; }
  `);

  /* ═══════════ cold start ═══════════ */
  EM.reg({
    id: 'sys-loading', sec: 'system', ar: 'التحميل الأول', en: 'Cold start', spec: 'SCR-SYS-01',
    render() {
      return `<div class="sy-load" aria-busy="true"><div class="br">${brand(36)}<b>EN.MATH</b></div>${ui.skel('home')}<div class="msg"><span class="spinner"></span>${t('نجهّز دروسك…', 'Getting your lessons ready…')}</div></div>`;
    },
  });

  /* ═══════════ unexpected error ═══════════ */
  EM.reg({
    id: 'sys-error', sec: 'system', ar: 'خطأ غير متوقع', en: 'Unexpected error', spec: 'SCR-SYS-02',
    render() {
      return ui.page({
        close: true, title: '',
        body: `<div class="sy-hero stagger">${oct(112, 'var(--bad-cont)', ic('alert', 's32 cbad'))}<h1>${t('حدث خطأ غير متوقع', 'Something unexpected happened')}</h1><p>${t('بياناتك محفوظة ولم يُحذف منها شيء. أعد المحاولة، وإن تكرر الأمر احفظ نسخة من بياناتك.', 'Your data is saved and nothing was deleted. Try again; if it repeats, save a copy of your data.')}</p></div>
          <div class="pad col gap3"><details class="card"><summary class="t-label" style="cursor:pointer;min-height:32px;display:flex;align-items:center;gap:8px">${ic('info', 's18 c3')}${t('تفاصيل تقنية', 'Technical details')}</summary><div class="sy-code mt3"><span>E-DB-114 · v0.9.3 · player/answer-save</span>${ui.ibtn('copy', { act: 'copy', label: t('انسخ', 'Copy') })}</div><p class="t-micro c3 mt2">${t('لا يُرسل شيء تلقائيًا. يمكنك مشاركة هذا الرمز مع من يساعدك.', 'Nothing is sent automatically. You can share this code with whoever helps you.')}</p></details></div>`,
        foot: `<div class="col gap2">${ui.btn(t('أعد المحاولة', 'Try again'), { block: true, size: 'lg', act: 'again', icon: 'refresh' })}${ui.btn(t('احفظ نسخة من بياناتي', 'Save a copy of my data'), { kind: 'txt', block: true, go: 'privacy' })}</div>`,
      });
    },
    acts: { copy: () => EM.toast(t('نُسخ رمز الخطأ', 'Error code copied'), { icon: 'copy' }), again: () => EM.reset('home', {}, 'tab') },
  });

  /* ═══════════ data from a newer version → read-only ═══════════ */
  EM.reg({
    id: 'sys-newer', sec: 'system', ar: 'بيانات من إصدار أحدث', en: 'Data from a newer version', spec: 'SCR-SYS-03',
    render() {
      const me = EM.me(), bac = EM.isBac();
      return ui.page({
        title: t('وضع القراءة فقط', 'Read-only mode'), back: false, acts: [{ icon: 'help', act: 'how', label: t('كيف أحدّث؟', 'How to update?') }],
        body: `<div class="sy-ro">${ui.banner('eye', `<b>${t('للقراءة فقط', 'Read only')}</b> · ${t('بياناتك من إصدار أحدث (1.4). نعرضها لك، ولن نحفظ أي تغيير حتى تحدّث التطبيق، كي لا تتلف.', 'Your data comes from a newer version (1.4). We show it, but save no change until you update, so nothing gets damaged.')}`, 'hint')}</div>
          <div class="sy-dim mt4" aria-hidden="true"><div class="pad"><h2 class="t-h2">${t('مرحبًا', 'Hi')} ${T(me.name)}</h2></div>
            <div class="pad mt3"><div class="card row">${bac ? ui.ring(0.38, { size: 56, sw: 6, inner: '<b class="num" style="font-size:13px">38%</b>' }) : ui.ring(0.4, { size: 56, sw: 6, inner: '<b class="num" style="font-size:13px">40%</b>' })}<div class="grow"><b class="t-label">${bac ? t('الجاهزية التقديرية', 'Estimated readiness') : t('الوحدة 1 · الأعداد والكسور', 'Unit 1 · Numbers & fractions')}</b><p class="t-micro c2">${t('آخر حفظ: أمس 21:40', 'Last saved: yesterday 21:40')}</p></div></div></div>
            ${ui.sec(t('ما يمكنك فعله الآن', 'What you can do now'))}</div>
          ${ui.list([ui.li({ icon: 'chart', title: t('تصفّح تقدّمك وإحصاءاتك', 'Browse your progress and stats'), go: 'stats' }), ui.li({ icon: 'book', title: t('اقرأ بطاقات الدروس', 'Read lesson cards'), go: 'cur' }), ui.li({ icon: 'download', title: t('احفظ نسخة من بياناتك', 'Save a copy of your data'), go: 'privacy' })])}
          <p class="pad t-micro c3 mt4">${t('حدث هذا لأن ملف النسخة جاء من هاتف عليه إصدار أحدث من EN.MATH.', 'This happened because the backup came from a phone with a newer EN.MATH.')}</p>`,
        foot: `<div class="col gap2">${ui.btn(t('كيف أحدّث التطبيق؟', 'How do I update the app?'), { block: true, size: 'lg', act: 'how', icon: 'download' })}${ui.btn(t('تابع للقراءة فقط', 'Continue read-only'), { kind: 'txt', block: true, act: 'ro' })}</div>`,
      });
    },
    acts: {
      how: () => EM.dialog({ icon: 'download', title: t('تحديث التطبيق', 'Updating the app'), body: t('ثبّت الإصدار 1.4 أو أحدث من المصدر نفسه الذي حصلت منه على التطبيق. بياناتك تبقى على الجهاز وتفتح كاملة بعد التحديث.', 'Install version 1.4 or newer from the same source you got the app from. Your data stays on the device and opens fully after updating.'), actions: [{ label: t('فهمت', 'Got it'), kind: 'pri' }] }),
      ro: () => { EM.reset('home', {}, 'tab'); EM.toast(t('وضع القراءة فقط: لن تُحفظ التغييرات', 'Read-only: changes are not saved'), { icon: 'eye', ms: 3200 }); },
    },
  });

  /* ═══════════ corrupt data → recovery ═══════════ */
  EM.st.syRec = EM.st.syRec || 'restore';
  EM.reg({
    id: 'sys-corrupt', sec: 'system', ar: 'استعادة البيانات', en: 'Data recovery', spec: 'SCR-SYS-04',
    render() {
      const sel = EM.st.syRec;
      const opts = [
        ['restore', 'restore', t('استعد آخر نسخة سليمة', 'Restore the last good copy'), t('من أمس 21:40. تفقد تقدّم اليوم فقط (3 إجابات). موصى به.', 'From yesterday 21:40. You lose only today (3 answers). Recommended.'), ''],
        ['export', 'download', t('احفظ الملف التالف أولًا', 'Save the damaged file first'), t('نسخة للاحتفاظ بها أو لمن يساعدك، ثم تختار.', 'A copy to keep or share with whoever helps, then choose.'), ''],
        ['reset', 'trash', t('ابدأ من جديد', 'Start over'), t('يحذف كل التقدّم على هذا الجهاز. لا يمكن التراجع.', 'Deletes all progress on this device. Cannot be undone.'), 'danger'],
      ];
      return ui.page({
        back: false, title: '',
        body: `<div class="sy-hero stagger">${oct(112, 'var(--acc-cont)', ic('shield', 's32 cacc'))}<h1>${t('تعذّرت قراءة بعض البيانات', "Some data couldn't be read")}</h1><p>${t('قد يحدث هذا إذا انطفأ الهاتف أثناء الحفظ. لدينا نسخة سليمة تلقائية من أمس.', 'This can happen if the phone switched off while saving. We have an automatic good copy from yesterday.')}</p></div>
          <div class="sy-opts" role="radiogroup">${opts.map(([k, i, a, b, cls]) => `<button class="sy-opt ${cls}" role="radio" data-act="pick" data-v="${k}" aria-pressed="${sel === k}"><span class="itile sm ${cls ? 'bad' : k === 'restore' ? 'ok' : 'mute'}">${ic(i, 's20')}</span><span class="tx"><b>${a}</b><small>${b}</small></span><span class="radio"></span></button>`).join('')}</div>`,
        foot: ui.btn(sel === 'reset' ? t('احذف وابدأ من جديد', 'Delete and start over') : sel === 'export' ? t('احفظ نسخة', 'Save a copy') : t('استعد النسخة', 'Restore the copy'), { block: true, size: 'lg', act: 'go', kind: sel === 'reset' ? 'danger' : 'pri', icon: sel === 'reset' ? 'trash' : sel === 'export' ? 'download' : 'restore' }),
      });
    },
    acts: {
      pick(el) { EM.st.syRec = el.dataset.v; EM.refresh(); },
      go() {
        const s = EM.st.syRec;
        if (s === 'restore') { EM.toast(t('استُعيدت نسخة أمس 21:40', 'Restored yesterday’s 21:40 copy'), { icon: 'restore' }); EM.reset('home', {}, 'up'); return; }
        if (s === 'export') { EM.toast(t('حُفظ الملف في التنزيلات', 'File saved to Downloads'), { icon: 'download' }); EM.st.syRec = 'restore'; EM.refresh(); return; }
        EM.dialog({ icon: 'trash', tone: 'bad', title: t('حذف كل التقدّم؟', 'Delete all progress?'), body: t('سيُحذف تقدّم هذا الملف وأخطاؤه وخطته من الجهاز. لا يمكن التراجع.', "This profile's progress, mistakes and plan will be deleted from the device. This can't be undone."), actions: [{ label: t('إلغاء', 'Cancel') }, { label: t('متابعة', 'Continue'), kind: 'danger', act: () => EM.dialog({ icon: 'alert', tone: 'bad', modal: true, title: t('تأكيد أخير', 'Final confirmation'), body: t('لا توجد نسخة أخرى إن لم تحفظ واحدة. هل أنت متأكد؟', 'There is no other copy unless you saved one. Are you sure?'), actions: [{ label: t('لا، عودة', 'No, go back'), kind: 'ton' }, { label: t('نعم، احذف كل شيء', 'Yes, delete everything'), kind: 'danger', act: () => EM.reset('stage', {}, 'up') }] }) }] });
      },
    },
  });

  /* ═══════════ notification rationale (before the OS prompt) ═══════════ */
  EM.st.syTime = EM.st.syTime || '17:30';
  EM.reg({
    id: 'sys-notify', sec: 'system', ar: 'إذن الإشعارات', en: 'Notification permission', spec: 'SCR-SYS-05',
    render() {
      const bac = EM.isBac(), tm = EM.st.syTime;
      return ui.page({
        close: true, title: '',
        body: `<div class="sy-hero stagger" style="padding-bottom:var(--s5)">${oct(120, 'var(--pri-soft)', `<span style="color:var(--pri)">${ic('bell', 's32')}</span>`)}<h1>${t('تذكير لطيف كل يوم؟', 'A gentle daily reminder?')}</h1><p>${t('مرة واحدة في اليوم، في الوقت الذي تختاره. لا إعلانات ولا رسائل تسويق، وتوقفه متى شئت.', 'Once a day, at the time you choose. No ads, no marketing, and you can turn it off any time.')}</p></div>
          <div class="sy-notif"><span class="ap">${brand(22, { fill: 'var(--on-pri)', dot: 'var(--pri)' })}</span><div class="grow"><div class="h"><span>EN.MATH</span><span class="num">${tm}</span></div><b>${bac ? t('باقي 163 يومًا', '163 days to go') : t('محطتك التالية تنتظرك', 'Your next station is waiting')}</b><p>${bac ? t('جلسة تركيز 25 دقيقة اليوم؟ الأولوية: الاشتقاق.', 'A 25-minute focus session today? Priority: derivatives.') : t('كسور مختزلة · 10 دقائق. سلسلتك 5 أيام.', 'Reduced fractions · 10 minutes. Your streak is 5 days.')}</p></div></div>
          ${ui.sec(t('متى نذكّرك؟', 'When should we remind you?'))}${ui.chips(['16:00', '17:30', '20:00', '21:30'].map((k) => ({ k, label: `<span class="num">${k}</span>` })), tm, 'time')}`,
        foot: `<div class="col gap2">${ui.btn(t('اسمح بالتذكير', 'Allow the reminder'), { block: true, size: 'lg', act: 'allow', icon: 'bell' })}${ui.btn(t('ليس الآن', 'Not now'), { kind: 'txt', block: true, back: true })}</div>`,
      });
    },
    acts: {
      time(el) { EM.st.syTime = el.dataset.v; EM.refresh(); },
      allow(el) {
        const scr = el.closest('.scr'); if (scr.querySelector('.sy-perm')) return;
        const box = document.createElement('div'); box.className = 'sy-perm'; box.setAttribute('role', 'dialog');
        box.innerHTML = `<div class="col" style="align-items:center;text-align:center;gap:var(--s3)">${ic('bell', 's24 cp')}<b class="t-body">${t('هل تسمح لـ EN.MATH بإرسال الإشعارات؟', 'Allow EN.MATH to send you notifications?')}</b><span class="t-micro c3">${t('نافذة النظام', 'System dialog')}</span></div><div class="col gap2 mt4"><button class="btn btn-ton block" data-pm="1">${t('السماح', 'Allow')}</button><button class="btn btn-txt block" data-pm="0">${t('عدم السماح', "Don't allow")}</button></div>`;
        scr.appendChild(box);
        box.addEventListener('click', (e) => { const b = e.target.closest('[data-pm]'); if (!b) return; box.remove(); if (b.dataset.pm === '1') { EM.back(); setTimeout(() => EM.toast(t(`سيصلك التذكير يوميًا ${EM.st.syTime}`, `Reminder set daily at ${EM.st.syTime}`), { icon: 'bell' }), 60); } else EM.go('sys-denied', { kind: 'notify' }, { replace: true }); });
      },
    },
  });

  /* ═══════════ content update ready ═══════════ */
  EM.reg({
    id: 'sys-update', sec: 'system', ar: 'تحديث المحتوى', en: 'Content update', modal: true, spec: 'SCR-SYS-06', states: ['default', 'success'],
    render(p, c) {
      const bac = EM.isBac();
      if (c.state === 'success') return ui.page({ close: true, title: '', body: `<div class="sy-hero stagger">${oct(112, 'var(--ok-cont)', ic('check', 's32 cok'))}<h1>${t('ثُبّت التحديث', 'Update installed')}</h1><p>${t('المحتوى الجديد جاهز، وتقدّمك كما هو.', 'The new content is ready and your progress is unchanged.')}</p><div class="sy-ver"><span class="n">1.4</span></div></div>`, foot: ui.btn(t('اكتشف الجديد', "See what's new"), { block: true, size: 'lg', tab: 'learn' }) });
      const items = bac
        ? [['book', t('وحدة جديدة: تطبيقات العقدية في الهندسة', 'New unit: complex numbers in geometry')], ['timer', t('دورة 2024 كاملة مع سلّم التصحيح', 'The full 2024 session with its mark scheme')], ['wrench', t('تصحيح 3 إجابات في وحدة الاشتقاق', 'Fixes to 3 answers in the derivatives unit')]]
        : [['book', t('وحدة جديدة: مبادئ الاحتمال والإحصاء', 'New unit: probability & statistics')], ['game', t('لعبة جديدة: سلسلة الأعداد', 'New game: number chain')], ['wrench', t('تصحيح 3 إجابات في وحدة الكسور', 'Fixes to 3 answers in the fractions unit')]];
      return ui.page({
        close: true, title: '',
        body: `<div class="sy-hero stagger">${oct(112, 'var(--pri-soft)', `<span style="color:var(--pri)">${ic('gift', 's32')}</span>`)}<h1>${t('تحديث محتوى جاهز', 'A content update is ready')}</h1><div class="sy-ver"><span>1.3</span>${ic('chevF', 's18 noflip c3')}<span class="n">1.4</span></div></div>
          ${ui.sec(t('الجديد', "What's new"))}${ui.list(items.map(([i, s]) => ui.li({ icon: i, sm: true, title: s, chev: false })))}
          <div class="pad mt4 col gap2">${ui.banner('shieldcheck', t('تقدّمك وأخطاؤك وخطتك لن تتأثر.', 'Your progress, mistakes and plan stay untouched.'), 'ok')}<p class="t-micro c3">${t('الحجم 12 MB · يُثبّت من الملف الذي اخترته، دون إنترنت.', 'Size 12 MB · installs from the file you picked, offline.')}</p></div>`,
        foot: `<div class="col gap2" data-upd>${ui.btn(t('ثبّت الآن', 'Install now'), { block: true, size: 'lg', act: 'install', icon: 'download' })}${ui.btn(t('لاحقًا', 'Later'), { kind: 'txt', block: true, back: true })}</div>`,
      });
    },
    acts: {
      install(el) {
        const box = el.closest('[data-upd]'); let v = 0;
        box.innerHTML = `<div class="col gap2"><div class="row between t-label-s"><span>${t('يثبّت…', 'Installing…')}</span><span class="num" data-v>0%</span></div><div data-b>${ui.bar(0)}</div></div>`;
        const done = () => { EM.st.state = 'success'; EM.refresh(); EM.post({ type: 'screen', id: 'sys-update', state: 'success' }); };
        if (EM.st.static) return done();
        const iv = setInterval(() => { v = Math.min(100, v + 4); const n = box.querySelector('[data-v]'); if (!n) return clearInterval(iv); n.textContent = v + '%'; box.querySelector('[data-b]').innerHTML = ui.bar(v / 100); if (v >= 100) { clearInterval(iv); setTimeout(done, 250); } }, 60);
      },
    },
  });

  /* ═══════════ permission denied ═══════════ */
  EM.reg({
    id: 'sys-denied', sec: 'system', ar: 'إذن مرفوض', en: 'Permission denied', spec: 'SCR-SYS-07',
    render(p) {
      const notify = p.kind === 'notify';
      const path = notify ? [t('الإعدادات', 'Settings'), t('التطبيقات', 'Apps'), 'EN.MATH', t('الإشعارات', 'Notifications')] : [t('الإعدادات', 'Settings'), t('التطبيقات', 'Apps'), 'EN.MATH', t('الأذونات', 'Permissions'), t('الملفات', 'Files')];
      return ui.page({
        title: '',
        body: `<div class="sy-hero stagger">${oct(112, 'var(--surface-2)', ic(notify ? 'bell' : 'folder', 's32 c2'))}<h1>${notify ? t('التذكير متوقف', 'Reminders are off') : t('لا نستطيع فتح الملف', "We can't open the file")}</h1><p>${notify ? t('رفضتَ إذن الإشعارات، وهذا حقك. التطبيق يعمل كاملًا دونه.', 'You declined notifications, and that is fine. The app works fully without them.') : t('رُفض إذن الوصول إلى الملفات. تحتاجه فقط للنسخ الاحتياطي وتثبيت ملفات المحتوى؛ كل شيء آخر يعمل.', 'File access was denied. You only need it for backups and installing content files; everything else works.')}</p></div>
          ${ui.sec(t('لتفعيله لاحقًا', 'To turn it on later'))}<ol class="sy-fix"><li><div>${t('افتح إعدادات الهاتف واتبع المسار:', 'Open phone settings and follow:')}<div class="path">${path.map((x, i) => `<span>${x}</span>${i < path.length - 1 ? ic('chevF', 's16 c3') : ''}`).join('')}</div></div></li><li>${notify ? t('فعّل «السماح بالإشعارات».', 'Turn on “Allow notifications”.') : t('اختر «السماح» أو «السؤال كل مرة».', 'Choose “Allow” or “Ask every time”.')}</li><li>${t('عُد إلى EN.MATH، وسنكمل من حيث توقفت.', 'Come back to EN.MATH and we continue where you left off.')}</li></ol>`,
        foot: `<div class="col gap2">${ui.btn(t('افتح إعدادات النظام', 'Open system settings'), { block: true, size: 'lg', act: 'settings', icon: 'gear' })}${notify ? ui.btn(t('تابع دون تذكير', 'Continue without reminders'), { kind: 'txt', block: true, back: true }) : ui.btn(t('اختر الملف مجددًا', 'Choose the file again'), { kind: 'txt', block: true, act: 'pick' })}</div>`,
      });
    },
    acts: {
      settings: () => EM.toast(t('يفتح إعدادات النظام…', 'Opening system settings…'), { icon: 'gear' }),
      pick: () => EM.toast(t('يفتح منتقي الملفات في النظام…', 'Opening the system file picker…'), { icon: 'folder' }),
    },
  });
})();
