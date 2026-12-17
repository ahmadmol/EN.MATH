/* EN.MATH L3 · system states (SCR-SYS-01..07): cold start, unexpected error, newer-version data (read-only),
   corrupt data recovery, notification rationale, content update, permission denied.
   Tone: calm, specific, always says what is safe and what the student can do next. Each state is led by one clay
   illustration on a soft glow (tone = what kind of moment it is), never by an alarm icon. */
(function () {
  const { t, T, ui, ic } = EM;
  const brand = (s, o) => (ui.brand ? ui.brand(s, o) : ui.mark(s));
  const ILL = (n, o = {}) => (window.EMA && EMA.ill ? EMA.ill(n, o) : '');
  /** the illustration stage: glow in a tone + optional status badge */
  const art = (html, tone = 'pri', badge = null) => `<div class="sy-art t-${tone}">${html}${badge ? `<span class="bdg ${badge[1] || ''}">${ic(badge[0], 's18')}</span>` : ''}</div>`;
  const la = (html) => `<span class="sy-la">${html}</span>`;

  EM.css(`
  @keyframes sy-pop { from { transform: translateY(12px) scale(.7); opacity: 0 } to { transform: none; opacity: 1 } }
  .sy-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding: var(--s5) var(--s6) var(--s4); }
  .sy-hero h1 { font: 600 var(--t-h1)/1.25 var(--f-display); text-wrap: balance; }
  .sy-hero p { color: var(--ink-2); font-size: var(--t-body-s); line-height:1.65; max-width: 32ch; text-wrap: pretty; }
  .sy-art { position:relative; width: 176px; height: 156px; display:grid; place-items:center; margin-bottom: var(--s1); --tn: var(--pri); }
  .sy-hero.stagger > .sy-art { animation: sy-pop .6s var(--e-spring2) both; }
  .sy-art::before { content:''; position:absolute; inset: 4% 0 0; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--tn) 22%, transparent), color-mix(in srgb, var(--tn) 6%, transparent) 70%, transparent); }
  .sy-art::after { content:''; position:absolute; left:50%; top:50%; width: 150px; height: 150px; transform: translate(-50%, -48%); border-radius:50%; border: 1.5px solid color-mix(in srgb, var(--tn) 16%, transparent); }
  .sy-art > * { position:relative; z-index:1; }
  .sy-art.t-bad { --tn: var(--bad); } .sy-art.t-ok { --tn: var(--ok); } .sy-art.t-acc { --tn: var(--acc); } .sy-art.t-hint { --tn: var(--hint); } .sy-art.t-mute { --tn: var(--ink-3); }
  [data-stage="bac"] .sy-art::before { opacity:.75; }
  .sy-art .bdg { position:absolute; bottom: 10px; inset-inline-end: 22px; z-index:2; width:36px; height:36px; border-radius:50%; display:grid; place-items:center; background: var(--surface); color: var(--ink-2); box-shadow: 0 0 0 4px var(--bg), var(--e2); }
  .sy-art .bdg.ok { background: var(--ok); color: var(--surface); } .sy-art .bdg.bad { background: var(--bad); color: var(--surface); } .sy-art .bdg.mute { background: var(--surface-3); color: var(--ink-2); }
  .sy-art .ch { width: 150px; height:auto; }
  .sy-pt { width:146px; height:146px; border-radius:50%; overflow:hidden; display:flex; align-items:flex-end; justify-content:center; background: radial-gradient(circle at 50% 38%, color-mix(in srgb, var(--tn) 16%, var(--surface)), color-mix(in srgb, var(--tn) 8%, var(--bg)) 72%); box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--tn) 14%, transparent); transform: translateY(4px); }
  .sy-pt .ch, .sy-pt > * { width: 138px !important; height:auto; display:block; margin-bottom:-2px; }
  .sy-art .sy-sm { position:absolute; top: 4px; inset-inline-start: 6px; z-index:2; }
  .sy-la { width:44px; height:44px; flex:none; display:grid; place-items:center; border-radius: 12px; background: var(--surface-2); }
  .sy-la .art { width:40px; height:40px; }

  /* cold start */
  .sy-load { position:absolute; inset:0; display:flex; flex-direction:column; background: var(--bg); }
  .sy-load .br { display:flex; align-items:center; gap: var(--s3); padding: calc(var(--inset-top) + 18px) var(--gutter) var(--s2); color: var(--pri); }
  .sy-load .br b { font: 600 1.1rem var(--f-latin); color: var(--ink); direction:ltr; }
  .sy-load .br .en-mark { animation: breathe 2.4s ease-in-out infinite; }
  .sy-load .sk { flex:1; min-height:0; overflow:hidden; opacity:.75; mask-image: linear-gradient(#000 55%, transparent); -webkit-mask-image: linear-gradient(#000 55%, transparent); }
  .sy-load .msg { margin: 0 var(--gutter) calc(var(--inset-bottom) + 20px); display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4) var(--s3) var(--s3); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e2); color: var(--ink-2); font-size: var(--t-label-s); animation: fade-up var(--d-xl) var(--e-dec) .2s both; }
  .sy-load .msg .grow b { display:block; color: var(--ink); font-size: var(--t-body-s); font-weight:600; }
  .sy-load .msg .spinner { width:22px; height:22px; border-width:2.5px; flex:none; }

  .sy-code { display:flex; align-items:center; gap: var(--s2); background: var(--surface-2); border-radius: var(--r-sm); padding: var(--s2) var(--s3); font: 500 12px var(--f-latin); color: var(--ink-2); direction:ltr; }
  .sy-code span { flex:1; overflow-wrap:anywhere; }
  .sy-det summary { list-style:none; } .sy-det summary::-webkit-details-marker { display:none; }
  .sy-det[open] .chev { transform: rotate(90deg); }
  .sy-det .chev { margin-inline-start:auto; transition: transform var(--d-md) var(--e-std); }

  /* read-only */
  .sy-ro { position:sticky; top:0; z-index:3; margin: 0 var(--gutter); display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4) var(--s3) var(--s3); border-radius: var(--r-md); background: var(--hint-cont); color: var(--on-hint-cont); box-shadow: var(--e1); }
  .sy-ro .art { flex:none; }
  .sy-ro p { font-size: var(--t-label-s); line-height:1.55; }
  .sy-dim { opacity:.55; pointer-events:none; filter: saturate(.6); }

  /* options */
  .sy-opts { display:flex; flex-direction:column; gap: var(--s2); padding: 0 var(--gutter); }
  .sy-opt { display:flex; align-items:flex-start; gap: var(--s3); padding: var(--s4); border-radius: var(--r-md); border:1.5px solid var(--line-2); background: var(--surface); text-align:start; width:100%; transition: border-color var(--d-sm), background var(--d-sm), box-shadow var(--d-sm), transform var(--d-md) var(--e-spring2); }
  .sy-opt:active { transform: scale(.98); transition-duration: 90ms; }
  .sy-opt[aria-pressed="true"] { border-color: var(--pri); background: var(--pri-soft); box-shadow: inset 0 0 0 1px var(--pri); }
  .sy-opt.danger[aria-pressed="true"] { border-color: var(--bad); background: var(--bad-cont); box-shadow: inset 0 0 0 1px var(--bad); }
  .sy-opt .tx { flex:1; }
  .sy-opt .tx b { display:block; font-weight:600; font-size: var(--t-body-s); }
  .sy-opt .tx small { display:block; color: var(--ink-2); font-size: var(--t-label-s); margin-top:2px; line-height:1.5; }
  .sy-opt .radio { margin-top: 2px; }
  .sy-opt[aria-pressed="true"] .radio { border-color: var(--pri); box-shadow: inset 0 0 0 5px var(--pri); }
  .sy-opt.danger[aria-pressed="true"] .radio { border-color: var(--bad); box-shadow: inset 0 0 0 5px var(--bad); }

  /* notification preview */
  .sy-notif { margin: 0 var(--gutter); background: var(--surface); border-radius: 20px; box-shadow: var(--hl), var(--e2); padding: var(--s3) var(--s4); display:flex; gap: var(--s3); align-items:flex-start; animation: fade-up var(--d-xl) var(--e-dec) .25s both; }
  .sy-notif .ap { width:36px; height:36px; border-radius:10px; background: var(--pri); color: var(--on-pri); display:grid; place-items:center; flex:none; }
  .sy-notif .h { display:flex; justify-content:space-between; font-size: var(--t-micro); color: var(--ink-3); }
  .sy-notif b { display:block; font-size: var(--t-label-s); margin-top:2px; }
  .sy-notif p { font-size: var(--t-label-s); color: var(--ink-2); margin-top:2px; }

  .sy-ver { display:flex; align-items:center; justify-content:center; gap: var(--s3); font: 600 var(--t-label) var(--f-latin); direction:ltr; }
  .sy-ver span { padding: 4px 12px; border-radius: var(--r-full); background: var(--surface-2); }
  .sy-ver span.n { background: var(--pri-cont); color: var(--on-pri-cont); }

  /* fix steps */
  .sy-fixc { margin: 0 var(--gutter); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); padding: var(--s3) var(--s4) var(--s4); }
  .sy-fixc .hd { display:flex; align-items:center; gap: var(--s3); padding-bottom: var(--s2); border-bottom: 1px solid var(--line); margin-bottom: var(--s2); }
  .sy-fixc .hd b { font: 600 var(--t-h3)/1.3 var(--f-display); }
  .sy-fix { counter-reset: s; display:flex; flex-direction:column; margin:0; padding:0; }
  .sy-fix li { list-style:none; display:flex; gap: var(--s3); align-items:flex-start; padding: var(--s3) 0; font-size: var(--t-body-s); line-height:1.55; position:relative; }
  .sy-fix li::before { counter-increment: s; content: counter(s); width:26px; height:26px; border-radius:50%; background: var(--pri-soft); color: var(--pri); display:grid; place-items:center; font: 700 12px var(--f-latin); flex:none; position:relative; z-index:1; }
  .sy-fix li:not(:last-child)::after { content:''; position:absolute; inset-inline-start: 12px; top: 40px; bottom: -8px; width:2px; background: var(--line); }
  .sy-fix .path { display:inline-flex; flex-wrap:wrap; gap:4px; align-items:center; margin-top:6px; }
  .sy-fix .path span { background: var(--surface-2); border-radius:6px; padding: 1px 8px; font-size: var(--t-label-s); font-weight:600; }
  .sy-perm { position:absolute; inset:auto var(--s4) calc(var(--inset-bottom) + var(--s4)); z-index:40; background: var(--surface); border-radius: 28px; padding: var(--s5); box-shadow: var(--e3); animation: rise var(--d-lg) var(--e-dec) both; }

  [data-motion="reduced"] .sy-hero.stagger > .sy-art, [data-motion="reduced"] .sy-load .msg, [data-motion="reduced"] .sy-load .br .en-mark, [data-motion="reduced"] .sy-notif { animation: none !important; }
  `);

  /* ═══════════ cold start ═══════════ */
  EM.reg({
    id: 'sys-loading', sec: 'system', ar: 'التحميل الأول', en: 'Cold start', spec: 'SCR-SYS-01',
    render() {
      return `<div class="sy-load" aria-busy="true"><div class="br">${brand(36)}<b>EN.MATH</b></div><div class="sk">${ui.skel('home')}</div>
        <div class="msg">${ILL('books', { size: 48 })}<div class="grow"><b>${t('نجهّز دروسك…', 'Getting your lessons ready…')}</b>${t('كل شيء على جهازك، لا حاجة للإنترنت.', 'Everything is on your phone, no internet needed.')}</div><span class="spinner"></span></div></div>`;
    },
  });

  /* ═══════════ unexpected error ═══════════ */
  EM.reg({
    id: 'sys-error', sec: 'system', ar: 'خطأ غير متوقع', en: 'Unexpected error', spec: 'SCR-SYS-02',
    render() {
      const who = ui.cmp('think', { size: 136 });
      return ui.page({
        close: true, title: '',
        body: `<div class="sy-hero stagger">${art(who ? `<span class="sy-pt">${who}</span><span class="sy-sm">${ILL('settings', { size: 46 })}</span>` : ILL('settings', { size: 128 }), 'bad')}<h1>${t('حدث خطأ غير متوقع', 'Something unexpected happened')}</h1><p>${t('بياناتك محفوظة ولم يُحذف منها شيء. أعد المحاولة، وإن تكرر الأمر احفظ نسخة من بياناتك.', 'Your data is saved and nothing was deleted. Try again; if it repeats, save a copy of your data.')}</p></div>
          <div class="pad col gap3"><details class="card sy-det"><summary class="t-label" style="cursor:pointer;min-height:32px;display:flex;align-items:center;gap:8px">${ic('info', 's18 c3')}${t('تفاصيل تقنية', 'Technical details')}${ic('chevF', 's18 c3 chev')}</summary><div class="sy-code mt3"><span>E-DB-114 · v0.9.3 · player/answer-save</span>${ui.ibtn('copy', { act: 'copy', label: t('انسخ', 'Copy') })}</div><p class="t-micro c3 mt2">${t('لا يُرسل شيء تلقائيًا. يمكنك مشاركة هذا الرمز مع من يساعدك.', 'Nothing is sent automatically. You can share this code with whoever helps you.')}</p></details></div>`,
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
        body: `<div class="sy-ro" role="status">${ILL('lock', { size: 56 })}<p><b>${t('للقراءة فقط', 'Read only')}</b> · ${t('بياناتك من إصدار أحدث (1.4). نعرضها لك، ولن نحفظ أي تغيير حتى تحدّث التطبيق، كي لا تتلف.', 'Your data comes from a newer version (1.4). We show it, but save no change until you update, so nothing gets damaged.')}</p></div>
          <div class="sy-dim mt4" aria-hidden="true"><div class="pad"><h2 class="t-h2">${t('مرحبًا', 'Hi')} ${T(me.name)}</h2></div>
            <div class="pad mt3"><div class="card row">${bac ? ui.ring(0.38, { size: 56, sw: 6, inner: '<b class="num" style="font-size:13px">38%</b>' }) : ui.ring(0.4, { size: 56, sw: 6, inner: '<b class="num" style="font-size:13px">40%</b>' })}<div class="grow"><b class="t-label">${bac ? t('الجاهزية التقديرية', 'Estimated readiness') : t('الوحدة 1 · الأعداد والكسور', 'Unit 1 · Numbers & fractions')}</b><p class="t-micro c2">${t('آخر حفظ: أمس 21:40', 'Last saved: yesterday 21:40')}</p></div></div></div></div>
          ${ui.sec(t('ما يمكنك فعله الآن', 'What you can do now'))}
          ${ui.list([ui.li({ lead: la(ILL('chart', { size: 40 })), title: t('تصفّح تقدّمك وإحصاءاتك', 'Browse your progress and stats'), go: 'stats' }), ui.li({ lead: la(ILL('book', { size: 40 })), title: t('اقرأ بطاقات الدروس', 'Read lesson cards'), go: 'cur' }), ui.li({ lead: la(ILL('shield', { size: 40 })), title: t('احفظ نسخة من بياناتك', 'Save a copy of your data'), go: 'privacy' })])}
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
        body: `<div class="sy-hero stagger">${art(ILL('shield', { size: 128 }), 'acc', ['restore', 'ok'])}<h1>${t('تعذّرت قراءة بعض البيانات', "Some data couldn't be read")}</h1><p>${t('قد يحدث هذا إذا انطفأ الهاتف أثناء الحفظ. لدينا نسخة سليمة تلقائية من أمس.', 'This can happen if the phone switched off while saving. We have an automatic good copy from yesterday.')}</p></div>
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
        body: `<div class="sy-hero stagger" style="padding-bottom:var(--s5)">${art(ILL('bell', { size: 128 }), 'pri')}<h1>${t('تذكير لطيف كل يوم؟', 'A gentle daily reminder?')}</h1><p>${t('مرة واحدة في اليوم، في الوقت الذي تختاره. لا إعلانات ولا رسائل تسويق، وتوقفه متى شئت.', 'Once a day, at the time you choose. No ads, no marketing, and you can turn it off any time.')}</p></div>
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
      if (c.state === 'success') {
        const who = ui.cmp(bac ? 'success' : 'celebrate', { size: 136 });
        return ui.page({ close: true, title: '', body: `<div class="sy-hero stagger">${art(who ? `<span class="sy-pt">${who}</span>` : ILL('sparkle', { size: 120 }), 'ok', who ? null : ['check', 'ok'])}<h1>${t('ثُبّت التحديث', 'Update installed')}</h1><p>${t('المحتوى الجديد جاهز، وتقدّمك كما هو.', 'The new content is ready and your progress is unchanged.')}</p><div class="sy-ver"><span class="n">1.4</span></div></div>`, foot: ui.btn(t('اكتشف الجديد', "See what's new"), { block: true, size: 'lg', tab: 'learn' }) });
      }
      const items = bac
        ? [['u-bac-12', t('وحدة جديدة: تطبيقات العقدية في الهندسة', 'New unit: complex numbers in geometry')], ['exam', t('دورة 2024 كاملة مع سلّم التصحيح', 'The full 2024 session with its mark scheme')], ['pencil', t('تصحيح 3 إجابات في وحدة الاشتقاق', 'Fixes to 3 answers in the derivatives unit')]]
        : [['u-g9-alg-6', t('وحدة جديدة: مبادئ الاحتمال والإحصاء', 'New unit: probability & statistics')], ['gamepad', t('لعبة جديدة: سلسلة الأعداد', 'New game: number chain')], ['pencil', t('تصحيح 3 إجابات في وحدة الكسور', 'Fixes to 3 answers in the fractions unit')]];
      return ui.page({
        close: true, title: '',
        body: `<div class="sy-hero stagger">${art(ILL('update', { size: 128 }), 'pri')}<h1>${t('تحديث محتوى جاهز', 'A content update is ready')}</h1><div class="sy-ver"><span>1.3</span>${ic('chevF', 's18 noflip c3')}<span class="n">1.4</span></div></div>
          ${ui.sec(t('الجديد', "What's new"))}${ui.list(items.map(([a, s]) => ui.li({ lead: la(ILL(a, { size: 40 })), title: s, chev: false })))}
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
        body: `<div class="sy-hero stagger">${art(ILL(notify ? 'bell' : 'lock', { size: 124 }), 'mute', notify ? ['close', 'mute'] : null)}<h1>${notify ? t('التذكير متوقف', 'Reminders are off') : t('لا نستطيع فتح الملف', "We can't open the file")}</h1><p>${notify ? t('رفضتَ إذن الإشعارات، وهذا حقك. التطبيق يعمل كاملًا دونه.', 'You declined notifications, and that is fine. The app works fully without them.') : t('رُفض إذن الوصول إلى الملفات. تحتاجه فقط للنسخ الاحتياطي وتثبيت ملفات المحتوى؛ كل شيء آخر يعمل.', 'File access was denied. You only need it for backups and installing content files; everything else works.')}</p></div>
          <div class="sy-fixc"><div class="hd">${ILL('settings', { size: 44 })}<b>${t('لتفعيله لاحقًا', 'To turn it on later')}</b></div><ol class="sy-fix"><li><div>${t('افتح إعدادات الهاتف واتبع المسار:', 'Open phone settings and follow:')}<div class="path">${path.map((x, i) => `<span>${x}</span>${i < path.length - 1 ? ic('chevF', 's16 c3') : ''}`).join('')}</div></div></li><li>${notify ? t('فعّل «السماح بالإشعارات».', 'Turn on “Allow notifications”.') : t('اختر «السماح» أو «السؤال كل مرة».', 'Choose “Allow” or “Ask every time”.')}</li><li>${t('عُد إلى EN.MATH، وسنكمل من حيث توقفت.', 'Come back to EN.MATH and we continue where you left off.')}</li></ol></div>`,
        foot: `<div class="col gap2">${ui.btn(t('افتح إعدادات النظام', 'Open system settings'), { block: true, size: 'lg', act: 'settings', icon: 'gear' })}${notify ? ui.btn(t('تابع دون تذكير', 'Continue without reminders'), { kind: 'txt', block: true, back: true }) : ui.btn(t('اختر الملف مجددًا', 'Choose the file again'), { kind: 'txt', block: true, act: 'pick' })}</div>`,
      });
    },
    acts: {
      settings: () => EM.toast(t('يفتح إعدادات النظام…', 'Opening system settings…'), { icon: 'gear' }),
      pick: () => EM.toast(t('يفتح منتقي الملفات في النظام…', 'Opening the system file picker…'), { icon: 'folder' }),
    },
  });
})();
