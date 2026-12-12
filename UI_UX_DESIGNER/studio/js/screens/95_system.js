/* System: SCR-SYS-01 loading, 04 data could not be read + recovery, 05 notification permission in context, 07 access denied (guard) */
(function () {
  const { t, AR, M, frame, btn, progress, companion, ico, icoFill, register } = K;
  const S = (n) => `var(--s${String(n).replace('.', '_')})`;

  document.head.insertAdjacentHTML('beforeend', `<style id="sys-css">
  .sys-av { position: relative; display: block; overflow: hidden; border-radius: 50%; flex: none; background: var(--primaryContainer); }
  .sys-av img { position: absolute; left: 50%; top: -6%; transform: translateX(-50%); width: auto; max-width: none; }
  .sys-word { font-family: "Readex Pro", sans-serif; font-weight: 700; letter-spacing: .05em; direction: ltr; unicode-bidi: isolate; line-height: 1; }
  .sys-word b { color: var(--secondary); }
  .sys-note { display: flex; gap: 10px; align-items: flex-start; }
  .sys-note > svg { flex: none; }
  .sys-opt { display: flex; gap: 14px; align-items: center; min-height: 72px; padding: 12px 16px; border-radius: 18px; background: var(--surface); box-shadow: var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
  .sys-opt .ic { width: 44px; height: 44px; border-radius: 14px; flex: none; display: grid; place-items: center; background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .sys-opt .ic svg { width: 22px; height: 22px; }
  .sys-step { display: flex; gap: 12px; align-items: center; min-height: 48px; }
  .sys-dot { width: 28px; height: 28px; border-radius: 14px; flex: none; display: grid; place-items: center; }
  .sys-bar { position: relative; height: 6px; border-radius: 3px; background: var(--surfaceContainerHigh); overflow: hidden; }
  .sys-bar > i { position: absolute; top: 0; bottom: 0; width: 38%; border-radius: 3px; background: var(--primary); }
  .sys-android { position: absolute; left: 28px; right: 28px; top: 50%; transform: translateY(-50%); z-index: 21; border-radius: 28px; padding: 24px 22px 14px; background: var(--surfaceContainer); font-family: "Inter", "Plex Arabic", sans-serif; }
  .sys-android .abtn { min-height: 52px; border-radius: 26px; display: grid; place-items: center; font-weight: 600; font-size: ${S(15)}; }
  </style>`);

  const av = (name, size = 48, bg = '') => `<span class="sys-av" style="width:${size}px;height:${size}px;${bg ? 'background:' + bg : ''}">${companion(name, '', Math.round(size * 2))}</span>`;
  const note = (icon, text, color = 'var(--onSurfaceVariant)', style = '') => `<div class="sys-note" style="color:${color};${style}">${ico(icon, 20)}<span class="t-label" style="line-height:1.5">${text}</span></div>`;
  const dock = (inner) => `<div style="padding:12px 20px 18px;background:var(--surface);position:relative;z-index:3">${inner}</div>`;
  const back = () => `<span class="iconbtn">${ico(AR ? 'chevR' : 'chevL')}</span>`;
  const mark = (s = 72) => `<svg width="${s}" height="${s}" viewBox="0 0 72 72" style="display:block;flex:none"><rect width="72" height="72" rx="21" fill="var(--primary)"/>
    <g stroke="var(--onPrimary)" stroke-opacity=".18" stroke-width="1">${[18, 30, 42, 54].map((v) => `<path d="M${v} 9v54M9 ${v}h54"/>`).join('')}</g>
    <path d="M15 49 L28 36 L37 43 L52 25" fill="none" stroke="var(--onPrimary)" stroke-width="6.5" stroke-linecap="round" stroke-linejoin="round"/>
    <circle cx="53" cy="24" r="7.5" fill="var(--tertiary)" stroke="var(--primary)" stroke-width="3"/></svg>`;
  const step = (s, label) => `<div class="sys-step">
      <span class="sys-dot" style="${s === 'done' ? 'background:var(--correct);color:var(--surface)' : s === 'now' ? 'box-shadow:inset 0 0 0 3px var(--primary)' : 'box-shadow:inset 0 0 0 2px var(--outline)'}">${s === 'done' ? icoFill('check', 16) : s === 'now' ? '<span style="width:10px;height:10px;border-radius:5px;background:var(--primary)"></span>' : ''}</span>
      <span class="t-label-l" style="${s === 'wait' ? 'color:var(--onSurfaceVariant);font-weight:500' : ''}">${label}</span></div>`;

  /* ================= SCR-SYS-01 Loading ================= */
  const loadingCenter = (title, sub, extra = '') => `
    <div class="grid-paper" style="position:absolute;inset:0;-webkit-mask-image:radial-gradient(110% 60% at 50% 36%, #000 15%, transparent 70%)"></div>
    <div style="position:relative;display:flex;flex-direction:column;align-items:center;text-align:center;padding:0 28px;margin-top:150px">
      ${mark(88)}
      <div class="sys-word" style="font-size:${S(28)};margin-top:22px">EN<b>.</b>MATH</div>
      <div style="width:160px;margin-top:34px" class="sys-bar"><i style="${AR ? 'right' : 'left'}:24%"></i></div>
      <div class="t-title" style="margin-top:22px">${title}</div>
      <div class="t-body muted" style="margin-top:4px;line-height:1.5">${sub}</div>
      ${extra}
    </div>`;
  register('SCR-SYS-01', {
    stage: 'g9', group: 'system', title: 'Loading', variants: ['en', 'fs2'],
    states: {
      default: () => frame(loadingCenter(t('نجهّز ملف نور…', "Getting Nour's profile ready…"), t('لحظة واحدة.', 'Just a moment.')), { flush: true }),
      slow: () => frame(loadingCenter(t('يستغرق الأمر وقتًا أطول من المعتاد', 'This is taking longer than usual'), t('بياناتك بأمان، وما زلنا نقرؤها. لا حاجة إلى إنترنت.', "Your data is safe and we're still reading it. No internet needed."),
        `<div style="margin-top:22px">${btn(t('ما الذي يحدث؟', "What's happening?"), 'text')}</div>`), { flush: true }),
      upgrading: () => frame(`
        <div style="text-align:center;margin-top:28px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'thinking', 168)}</div>
          <div class="t-title-l" style="margin-top:12px">${t('نحدّث طريقة حفظ بياناتك', "We're updating how your data is stored")}</div>
          <div class="t-body muted" style="margin-top:4px;line-height:1.5">${t('مرة واحدة بعد التحديث. كل ما أنجزته ينتقل كما هو.', 'Once, after this update. Everything you did moves over as is.')}</div>
        </div>
        <div class="card raised" style="margin-top:18px;padding:8px 16px 14px">
          ${step('done', t('ملف نور: 9 محطات، 120 جوهرة', 'Nour: 9 stations, 120 gems'))}
          ${step('now', t('ملف سامي: 14 محطة، 85 جوهرة', 'Sami: 14 stations, 85 gems'))}
          ${step('wait', t('ملف زائر: 3 محطات، 35 جوهرة', 'Guest: 3 stations, 35 gems'))}
          <div style="margin-top:8px">${progress(52, 'thick')}</div>
        </div>
        ${note('shield', t('النسخة القديمة تبقى محفوظة على الجهاز. إن انقطع التحديث نعيده من البداية بأمان.', 'The old copy stays on the device. If the update is interrupted, we safely start it again.'), 'var(--onSurfaceVariant)', 'margin-top:14px')}`,
        { top: '<div style="height:8px"></div>' }),
    },
  });

  /* ================= SCR-SYS-04 Data could not be read (Bac profile) ================= */
  const opt = (icon, title, sub, tone = '') => `<div class="sys-opt"><span class="ic" style="${tone}">${ico(icon)}</span><div class="grow"><div class="t-label-l">${title}</div><div class="t-label muted" style="margin-top:3px;line-height:1.4">${sub}</div></div><span class="muted" style="display:grid;flex:none">${ico(AR ? 'chevL' : 'chevR', 20)}</span></div>`;
  const errBody = () => `
    <div class="row" style="gap:14px;margin-top:8px;align-items:flex-start">
      <span style="width:56px;height:56px;border-radius:18px;flex:none;display:grid;place-items:center;background:var(--incorrectContainer);color:var(--incorrect)">${ico('file', 28)}</span>
      <div class="grow"><div class="t-title-l">${t('تعذّرت قراءة بيانات «سامي»', "We couldn't read Sami's data")}</div>
        <div class="t-body muted" style="margin-top:4px;line-height:1.5">${t('ربما تضرّر الملف أثناء انطفاء مفاجئ للهاتف.', 'The file may have been damaged when the phone shut down suddenly.')}</div></div>
    </div>
    <div class="card" style="margin-top:14px;background:var(--correctContainer);padding:12px 14px">${note('shield', `<b style="color:var(--correct)">${t('لم نحذف شيئًا.', 'Nothing was deleted.')}</b> ${t('البيانات كما هي، ولن نكتب فوقها حتى تختار.', "The data is untouched and we won't write over it until you choose.")}`, 'var(--onSurface)')}</div>
    <div class="t-label-l" style="margin:18px 4px 10px">${t('ماذا تريد أن تفعل؟', 'What would you like to do?')}</div>
    <div class="stack" style="--gap:10px">
      ${opt('folder', t('استعد من ملف صدّرته', 'Restore from an exported file'), t('اختر ملف JSON حفظته من قبل', 'Pick a JSON file you saved earlier'))}
      ${opt('user', t('ادرس الآن في ملف زائر', 'Study in a guest profile for now'), t('تبقى بيانات سامي جانبًا لنحاول لاحقًا', "Sami's data is kept aside to try later"), 'background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)')}
      ${opt('file', t('انسخ التفاصيل التقنية', 'Copy technical details'), t('لترسلها إلينا إن احتجت مساعدة', 'To send us if you need help'), 'background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)')}
    </div>`;
  register('SCR-SYS-04', {
    stage: 'bac', group: 'system', title: 'Data could not be read + recovery', variants: ['en', 'fs2'],
    states: {
      default: () => frame(errBody(), { top: '<div style="height:12px"></div>', bottom: dock(btn(t('أعد المحاولة', 'Try again'), 'primary block', 'refresh')) }),
      'restore-confirm': () => frame(errBody(), {
        top: '<div style="height:12px"></div>',
        overlay: `<div class="scrim"></div><div class="sheet">
          <div class="t-title-l">${t('الاستعادة من هذا الملف؟', 'Restore from this file?')}</div>
          <div class="card" style="margin-top:12px;display:flex;gap:12px;align-items:center;padding:12px 14px">
            <span style="width:44px;height:44px;border-radius:14px;flex:none;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('file', 22)}</span>
            <div class="grow" style="min-width:0"><div class="t-label-l fs-brk" style="direction:ltr;text-align:${AR ? 'right' : 'left'};overflow:hidden;text-overflow:ellipsis;white-space:nowrap">enmath-sami-2026-11-30.json</div>
              <div class="t-label muted" style="margin-top:3px">${t('صُدّر قبل 8 أيام · 13 محطة · 75 جوهرة', 'Exported 8 days ago · 13 stations · 75 gems')}</div></div>
          </div>
          <div class="card" style="margin-top:10px;padding:12px 14px;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${note('clock', t('ستعود البيانات إلى يوم 30 تشرين الثاني. ما أنجزته بعده (محطة واحدة و10 جواهر) ليس في هذه النسخة.', 'Your data goes back to 30 November. What you did after (1 station, 10 gems) is not in this copy.'), 'var(--onSecondaryContainer)')}</div>
          ${note('shield', t('نحتفظ بالنسخة المتضررة جانبًا ولا نحذفها.', 'We keep the damaged copy aside; we do not delete it.'), 'var(--onSurfaceVariant)', 'margin-top:12px')}
          <div class="row fs-col" style="gap:10px;margin-top:16px">${btn(t('اختر ملفًا آخر', 'Pick another file'), 'outline')}${btn(t('استعد', 'Restore'), 'primary grow')}</div>
        </div>`,
      }),
      restored: () => frame(`
        <div style="text-align:center;margin-top:24px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('waseem', 'success', 190)}</div>
          <div class="t-headline" style="margin-top:10px">${t('عادت بيانات سامي', "Sami's data is back")}</div>
          <div class="t-body muted" style="margin-top:4px">${t('كما كانت يوم 30 تشرين الثاني', 'As it was on 30 November')}</div>
        </div>
        <div class="row fs-col" style="gap:10px;margin-top:18px;align-items:stretch">
          ${[['flag', '13', t('محطة', 'stations'), 'var(--primary)'], ['gem', '75', t('جوهرة', 'gems'), 'var(--gem)'], ['refresh', '6', t('مراجعات مستحقة', 'reviews due'), 'var(--secondary)']].map(([i, v, l, c]) => `<div class="card grow" style="padding:12px;text-align:center"><div style="color:${c};display:flex;justify-content:center">${i === 'gem' ? icoFill(i, 22) : ico(i, 22)}</div><div class="num" style="font-size:${S(20)};font-weight:700;margin-top:4px">${v}</div><div class="t-label muted">${l}</div></div>`).join('')}
        </div>
        ${note('folder', t('النسخة المتضررة ما زالت محفوظة جانبًا. تستطيع حذفها من «الخصوصية والبيانات».', 'The damaged copy is still kept aside. You can remove it in Privacy & data.'), 'var(--onSurfaceVariant)', 'margin-top:16px')}`,
        { top: '<div style="height:12px"></div>', bottom: dock(btn(t('تابع الدراسة', 'Continue studying'), 'primary block')) }),
    },
  });

  /* ================= SCR-SYS-05 Notification permission, asked in context ================= */
  const stationDone = () => `
    <div style="text-align:center">
      <div class="fs-hide" style="display:flex;justify-content:center;margin-top:4px">${companion('lama', 'celebration', 170)}</div>
      <div class="t-headline" style="margin-top:6px">${t('أنهيت المحطة!', 'Station complete!')}</div>
      <div class="t-body muted">${t('طبيعة الأعداد · الوحدة 1', 'Kinds of numbers · Unit 1')}</div>
    </div>
    <div class="row between" style="margin-top:16px;padding:12px 16px;border-radius:16px;background:var(--surfaceContainer)">
      <span class="row" style="gap:8px;color:var(--gem)">${icoFill('gem', 20)}<b class="num">+10</b><span class="t-label muted">${t('جواهر الدرس', 'lesson gems')}</span></span>
      <span class="row" style="gap:8px;color:var(--streak)">${icoFill('flame', 20)}<b class="num">1</b><span class="t-label muted">${t('يوم', 'day')}</span></span>
    </div>`;
  const askSheet = () => `<div class="scrim"></div><div class="sheet">
    <div class="row" style="gap:12px;align-items:flex-end">
      <div class="fs-hide" style="width:86px;flex:none;height:112px;overflow:hidden">${companion('lama', 'greeting', 128)}</div>
      <div class="grow"><div class="t-title-l">${t('نلتقي غدًا؟', 'See you tomorrow?')}</div>
        <div class="t-body muted" style="margin-top:4px;line-height:1.5">${t('ذكّرني مرة واحدة في اليوم، في الوقت الذي تختاره. ولا شيء غير ذلك.', 'One reminder a day, at a time you pick. Nothing else.')}</div></div>
    </div>
    <div class="card" style="margin-top:14px;display:flex;gap:12px;align-items:center;padding:10px 12px 10px 16px">
      <span style="display:grid;color:var(--primary)">${ico('bell', 22)}</span>
      <div class="grow"><div class="t-label muted">${t('غدًا والأيام التالية', 'Tomorrow and after')}</div><div class="t-label-l num" style="margin-top:2px">${t('6:30 مساءً', '6:30 PM')}</div></div>
      ${btn(t('غيّر', 'Change'), 'text').replace('<span class="btn text ', '<span style="min-width:56px" class="btn text ')}
    </div>
    <div class="t-label muted" style="margin-top:10px;line-height:1.45">${t('سيطلب هاتفك إذنك بعد ذلك. تستطيع إيقافه متى شئت من الإعدادات.', 'Your phone will ask for permission next. Turn it off anytime in Settings.')}</div>
    <div class="row fs-col" style="gap:10px;margin-top:16px">${btn(t('ليس الآن', 'Not now'), 'outline')}${btn(t('نعم، ذكّرني', 'Yes, remind me'), 'primary grow', 'bell')}</div>
  </div>`;
  const remindersScreen = () => `
    <div class="t-label muted" style="margin:6px 4px 8px;font-weight:600">${t('التذكير', 'Reminder')}</div>
    <div style="background:var(--surfaceContainer);border-radius:20px;overflow:hidden">
      <div class="row" style="gap:14px;min-height:72px;padding:10px 16px"><span style="width:40px;height:40px;border-radius:12px;flex:none;display:grid;place-items:center;background:var(--incorrectContainer);color:var(--incorrect)">${ico('bell', 22)}</span>
        <div class="grow"><div class="t-label-l">${t('تذكير يومي بالدراسة', 'Daily study reminder')}</div><div class="t-label" style="margin-top:3px;color:var(--incorrect)">${t('متوقف: الإشعارات مرفوضة في هاتفك', 'Off: notifications are blocked on your phone')}</div></div>
        <span class="switch"></span></div>
    </div>
    <div class="card" style="margin-top:12px;padding:16px;background:var(--surface);box-shadow:var(--elev-card),inset 0 0 0 1px var(--outlineVariant)">
      <div class="t-label-l">${t('لا مشكلة، القرار لك', 'No problem, your call')}</div>
      <div class="t-body muted" style="margin-top:4px;line-height:1.55">${t('لن نسألك مرة أخرى. إن غيّرت رأيك، فعّل الإشعارات لتطبيق EN.MATH من إعدادات الهاتف، ثم شغّل التذكير هنا.', "We won't ask again. If you change your mind, allow notifications for EN.MATH in your phone settings, then switch the reminder on here.")}</div>
      <div style="margin-top:12px">${btn(t('افتح إعدادات الهاتف', 'Open phone settings'), 'tonal', 'gear')}</div>
    </div>
    ${note('info', t('خطتك وسلسلتك تعملان كالمعتاد دون إشعارات.', 'Your plan and streak work as usual without notifications.'), 'var(--onSurfaceVariant)', 'margin-top:14px')}`;
  register('SCR-SYS-05', {
    stage: 'g9', group: 'system', title: 'Notification permission in context', variants: ['en', 'fs2'],
    states: {
      ask: () => frame(stationDone(), { top: `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`, overlay: askSheet() }),
      'system-dialog': () => frame(stationDone(), {
        top: `<div class="row" style="padding:6px 16px"><span class="iconbtn">${ico('x', 24)}</span></div>`,
        overlay: `<div class="scrim" style="background:rgba(8,14,18,.6)"></div><div class="sys-android" style="text-align:center">
          <div style="display:flex;justify-content:center;color:var(--primary)">${ico('bell', 26)}</div>
          <div style="font-size:${S(19)};line-height:1.4;margin-top:14px;font-weight:500">${t('هل تريد السماح لتطبيق <b>EN.MATH</b> بإرسال إشعارات إليك؟', 'Allow <b>EN.MATH</b> to send you notifications?')}</div>
          <div class="stack" style="--gap:6px;margin-top:20px"><div class="abtn" style="background:var(--primary);color:var(--onPrimary)">${t('السماح', 'Allow')}</div><div class="abtn" style="color:var(--primary)">${t('عدم السماح', "Don't allow")}</div></div>
        </div>
        <div class="t-label" style="position:absolute;left:24px;right:24px;bottom:40px;z-index:21;color:#fff;text-align:center;opacity:.9">${t('نافذة نظام أندرويد · تظهر بعد «نعم، ذكّرني» فقط', 'Android system dialog · only after “Yes, remind me”')}</div>`,
      }),
      denied: () => frame(remindersScreen(), { top: `<div class="topbar">${back()}<div class="tb-title">${t('الإعدادات', 'Settings')}</div></div>` }),
    },
  });

  /* ================= SCR-SYS-07 Access denied (guard) ================= */
  const guard = ({ icon, tone, title, body, card, primary, secondary }) => frame(`
    <div style="text-align:center;margin-top:36px">
      <div style="display:flex;justify-content:center"><span style="width:96px;height:96px;border-radius:32px;display:grid;place-items:center;${tone}">${ico(icon, 44)}</span></div>
      <div class="t-headline" style="margin-top:20px">${title}</div>
      <div class="t-body-l muted" style="margin-top:8px;line-height:1.55">${body}</div>
    </div>
    <div style="margin-top:22px">${card}</div>`,
    { top: `<div class="topbar">${back()}</div>`, bottom: dock(`<div class="stack" style="--gap:6px">${btn(primary, 'primary block')}${secondary ? btn(secondary, 'text block') : ''}</div>`) });
  register('SCR-SYS-07', {
    stage: 'g9', group: 'system', title: 'Access denied (guard)', variants: ['en', 'fs2'],
    states: {
      'other-stage': () => guard({
        icon: 'lock', tone: 'background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)',
        title: t('هذا الدرس من منهج البكالوريا', 'This lesson is from the Bac curriculum'),
        body: t('ملف «نور» للصف التاسع، فلا يفتح دروس مرحلة أخرى. هكذا يبقى تقدّم كل ملف مرتّبًا.', "Nour's profile is for Grade 9, so it doesn't open lessons from another stage. That keeps each profile's progress tidy."),
        card: `<div class="card" style="display:flex;gap:14px;align-items:center;padding:14px 16px;opacity:.9">
            <span style="min-width:44px;height:44px;padding:0 8px;border-radius:14px;flex:none;display:grid;place-items:center;background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant);font:700 ${S(12)} var(--font-text)">${t('بكالوريا', 'Bac')}</span>
            <div class="grow"><div class="t-label-l">${t('النهايات عند اللانهاية', 'Limits at infinity')}</div><div class="t-label muted" style="margin-top:2px">${t('البكالوريا العلمية · الوحدة 1', 'Scientific Bac · Unit 1')}</div></div>
            <span class="fs-hide" style="font-size:${S(16)};opacity:.75">${M.m(M.lim(`${M.v('x')}→+∞`) + M.frac(`2${M.v('x')}+1`, `${M.v('x')}−3`))}</span></div>
          ${`<div class="row" style="gap:12px;margin-top:10px;padding:12px 16px;border-radius:16px;box-shadow:inset 0 0 0 1px var(--outlineVariant)">${av('waseem', 40, 'var(--surfaceContainerHigh)')}<div class="grow"><div class="t-label-l">${t('سامي يدرس البكالوريا', 'Sami studies Bac')}</div><div class="t-label muted" style="margin-top:2px">${t('على هذا الجهاز', 'on this device')}</div></div>${btn(t('بدّل إليه', 'Switch'), 'outline').replace('class="btn outline', 'style="padding:0 14px" class="btn outline')}</div>`}`,
        primary: t('عُد إلى مساري', 'Back to my path'),
      }),
      'profile-changed': () => guard({
        icon: 'swap', tone: 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)',
        title: t('تغيّر الملف النشط', 'The active profile changed'),
        body: t('فُتحت هذه الصفحة لملف «سامي»، والملف النشط الآن «نور». أغلقناها حتى لا يُحفظ شيء في الملف الخطأ.', 'This page was opened for Sami, but Nour is active now. We closed it so nothing is saved to the wrong profile.'),
        card: `<div class="card" style="display:flex;gap:12px;align-items:center;padding:14px 16px">${av('lama', 48)}<div class="grow"><div class="t-label muted">${t('الملف النشط', 'Active profile')}</div><div class="t-title">${t('نور · الصف التاسع', 'Nour · Grade 9')}</div></div><span class="chip ok">${ico('check', 14)}${t('محفوظ', 'Saved')}</span></div>
          ${note('shield', t('لم يضِع شيء من تقدّم سامي أو نور.', "Nothing from Sami's or Nour's progress was lost."), 'var(--onSurfaceVariant)', 'margin-top:12px;justify-content:center')}`,
        primary: t('افتح الرئيسية لنور', "Open Nour's home"), secondary: t('بدّل إلى سامي', 'Switch to Sami'),
      }),
    },
  });
})();
