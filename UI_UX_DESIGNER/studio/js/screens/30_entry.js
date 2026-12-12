/* Entry: SCR-ENT-01 splash, 02 onboarding, 03 stage, 04 create profile, 05 choose profile, 06 guest, 10 ready, 11 legacy import */
(function () {
  const { t, AR, M, frame, btn, chip, progress, companion, ico, icoFill, register } = K;
  const S = (n) => `var(--s${String(n).replace('.', '_')})`;

  document.head.insertAdjacentHTML('beforeend', `<style id="ent-css">
  .ent-av { position: relative; display: block; overflow: hidden; border-radius: 50%; flex: none; background: var(--primaryContainer); }
  .ent-av img { position: absolute; left: 50%; top: -6%; transform: translateX(-50%); width: auto; max-width: none; }
  .ent-word { font-family: "Readex Pro", sans-serif; font-weight: 700; letter-spacing: .05em; direction: ltr; unicode-bidi: isolate; color: var(--onSurface); line-height: 1; }
  .ent-word b { color: var(--secondary); font-weight: 700; }
  .ent-dock { padding: 12px 20px 18px; background: var(--surface); position: relative; z-index: 3; }
  .ent-dock.line { border-top: 1px solid var(--outlineVariant); }
  .btn.ent-dis { background: var(--surfaceContainerHigh); color: var(--onSurfaceVariant); }
  .ent-scene { position: relative; height: 420px; border-radius: 32px; overflow: hidden; background: var(--primaryContainer); }
  .ent-scene .grid-paper { position: absolute; inset: 0; opacity: .55; }
  .ent-float { position: absolute; background: var(--surface); border-radius: 20px; box-shadow: 0 10px 28px rgba(0,0,0,.12), inset 0 0 0 1px var(--outlineVariant); }
  .ent-fsonly { display: none !important; }
  body.fs-large .ent-fsonly { display: flex !important; }
  .ent-stage { position: relative; display: block; border-radius: 24px; padding: 18px 18px 16px; overflow: hidden; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); }
  .ent-stage.on { background: var(--primaryContainer); box-shadow: inset 0 0 0 3px var(--primary); }
  .ent-radio { width: 26px; height: 26px; border-radius: 13px; flex: none; box-shadow: inset 0 0 0 2px var(--outline); display: grid; place-items: center; background: var(--surface); }
  .ent-radio.on { background: var(--primary); box-shadow: none; color: var(--onPrimary); }
  .ent-badge { min-width: 44px; padding: 0 8px; min-height: 44px; border-radius: 14px; display: grid; place-items: center; font: 700 ${S(15)} var(--font-text), sans-serif; color: #fff; flex: none; }
  .ent-pick { flex: 1; min-width: 0; position: relative; border-radius: 22px; padding: 10px 6px 12px; text-align: center; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); overflow: hidden; }
  .ent-pick.on { background: var(--primaryContainer); box-shadow: inset 0 0 0 3px var(--primary); }
  .ent-pick .ent-tick { position: absolute; top: 8px; inset-inline-start: 8px; width: 26px; height: 26px; border-radius: 13px; background: var(--primary); color: var(--onPrimary); display: grid; place-items: center; }
  .ent-pick .ent-stagebg { position: absolute; left: 10px; right: 10px; top: 64px; height: 110px; border-radius: 48px 48px 14px 14px; background: var(--surfaceContainer); }
  .ent-pick.on .ent-stagebg { background: color-mix(in srgb, var(--primary) 14%, var(--surface)); }
  .ent-prof { display: flex; align-items: center; gap: 14px; min-height: 80px; padding: 12px 16px; border-radius: 20px; background: var(--surface); box-shadow: var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
  .ent-meta { display: inline-flex; align-items: center; gap: 4px; font-size: ${S(13)}; font-weight: 600; }
  .ent-meta svg { width: 16px; height: 16px; }
  .ent-check { display: flex; gap: 12px; align-items: flex-start; padding: 10px 0; }
  .ent-check + .ent-check { border-top: 1px dashed var(--outlineVariant); }
  .ent-ic { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; flex: none; background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .ent-ic svg { width: 22px; height: 22px; }
  .ent-legacy { border-radius: 20px; padding: 16px; background: var(--surface); box-shadow: var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
  .ent-opt { display: flex; gap: 12px; align-items: flex-start; padding: 14px 16px; border-radius: 18px; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); }
  .ent-opt.on { background: var(--primaryContainer); box-shadow: inset 0 0 0 2.5px var(--primary); }
  .ent-opt.off { opacity: .5; }
  .ent-caret { display: inline-block; width: 2px; height: 1.2em; background: var(--primary); vertical-align: middle; margin-inline-start: 1px; }
  body.fs-large .ent-stage { padding-bottom: 18px; }
  .ent-note > svg, .ent-meta > svg { flex: none; }
  .ent-fsic svg { width: 34px !important; height: 34px !important; }
  body.theme-dark .ent-scene .grid-paper { opacity: .22; }
  </style>`);

  /* ---------- shared bits ---------- */
  const useStage = (s) => { document.body.classList.remove('stage-g9', 'stage-bac'); document.body.classList.add('stage-' + s); };
  const av = (name, size = 48, bg = '') => `<span class="ent-av" style="width:${size}px;height:${size}px;${bg ? 'background:' + bg : ''}">${companion(name, '', Math.round(size * 2))}</span>`;
  const guestAv = (size = 48) => `<span class="ent-av" style="width:${size}px;height:${size}px;background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant);display:grid;place-items:center">${ico('user', Math.round(size * 0.5))}</span>`;
  const dis = (label, icon = '') => btn(label, 'primary block', icon, 'ent-dis');
  const dock = (inner, line = false) => `<div class="ent-dock ${line ? 'line' : ''}">${inner}</div>`;
  const back = () => `<span class="iconbtn">${ico(AR ? 'chevR' : 'chevL')}</span>`;
  const steps = (n, total = 2) => `<div class="grow row" style="gap:6px;justify-content:center"><span class="t-label muted" style="margin-inline-end:6px">${t('الخطوة', 'Step')} <span class="num">${n}</span> ${t('من', 'of')} <span class="num">${total}</span></span>${Array.from({ length: total }, (_, i) => `<span style="width:${i < n ? 28 : 14}px;height:6px;border-radius:3px;background:${i < n ? 'var(--primary)' : 'var(--surfaceContainerHigh)'}"></span>`).join('')}</div>`;
  const flowTop = (n) => `<div class="row" style="padding:4px 12px 0;gap:4px">${back()}${steps(n)}<span style="width:48px;flex:none"></span></div>`;
  const plainTop = (title = '', trail = '') => `<div class="topbar">${back()}<div class="tb-title">${title}</div>${trail}</div>`;
  const mark = (s = 72) => `<svg width="${s}" height="${s}" viewBox="0 0 72 72" style="display:block;flex:none"><rect width="72" height="72" rx="21" fill="var(--primary)"/>
    <g stroke="var(--onPrimary)" stroke-opacity=".18" stroke-width="1">${[18, 30, 42, 54].map((v) => `<path d="M${v} 9v54M9 ${v}h54"/>`).join('')}</g>
    <path d="M15 49 L28 36 L37 43 L52 25" fill="none" stroke="var(--onPrimary)" stroke-width="6.5" stroke-linecap="round" stroke-linejoin="round"/>
    <circle cx="53" cy="24" r="7.5" fill="var(--tertiary)" stroke="var(--primary)" stroke-width="3"/></svg>`;
  const F = (a, b) => M.m(M.frac(a, b));

  /* ================= SCR-ENT-01 Splash ================= */
  register('SCR-ENT-01', {
    stage: 'g9', group: 'entry', title: 'Splash', variants: ['en'],
    states: {
      default: () => frame(`
        <div class="grid-paper" style="position:absolute;inset:0;opacity:.9;-webkit-mask-image:radial-gradient(120% 70% at 50% 34%, #000 20%, transparent 72%)"></div>
        <div style="position:relative;display:flex;flex-direction:column;align-items:center;text-align:center;padding-top:150px">
          ${mark(104)}
          <div class="ent-word" style="font-size:${S(40)};margin-top:28px">EN<b>.</b>MATH</div>
          <div class="t-title" style="margin-top:16px;font-family:var(--font-display)">${t('افهم الرياضيات، خطوة بخطوة', 'Understand math, one step at a time')}</div>
          <div class="t-body muted" style="margin-top:2px">${t('للصف التاسع والبكالوريا العلمية', 'For Grade 9 and the Scientific Baccalaureate')}</div>
        </div>
        <div class="fs-hide" style="position:absolute;left:0;right:0;bottom:-4px;display:flex;justify-content:center;align-items:flex-end;gap:0">
          ${companion('muadh', 'greeting', 196, 'margin-inline-end:-34px;opacity:.98')}${companion('lama', 'greeting', 224, 'position:relative;z-index:1')}${companion('waseem', 'greeting', 196, 'margin-inline-start:-34px')}
        </div>
        <div style="position:absolute;left:0;right:0;bottom:0;height:70px;background:linear-gradient(transparent, var(--surface));z-index:2"></div>`,
        { flush: true }),
    },
  });

  /* ================= SCR-ENT-02 Onboarding ================= */
  const numberLine = () => {
    const W = 248, x0 = 14, x1 = W - 14, pos = (v) => x0 + (x1 - x0) * v;
    return `<svg width="${W}" height="86" style="display:block;margin:0 auto;direction:ltr">
      <line x1="${x0}" y1="40" x2="${x1}" y2="40" stroke="var(--onSurface)" stroke-width="2.5" stroke-linecap="round"/>
      ${[0, 1, 2, 3].map((i) => `<line x1="${pos(i / 3)}" y1="${i % 3 ? 33 : 28}" x2="${pos(i / 3)}" y2="${i % 3 ? 47 : 52}" stroke="var(--onSurfaceVariant)" stroke-width="2"/>`).join('')}
      <text x="${pos(0)}" y="76" text-anchor="middle" font-family="STIX Text" font-size="18" fill="var(--mathInk)">0</text>
      <text x="${pos(1)}" y="76" text-anchor="middle" font-family="STIX Text" font-size="18" fill="var(--mathInk)">1</text>
      <circle cx="${pos(2 / 3)}" cy="40" r="22" fill="var(--primary)" opacity=".16"/>
      <circle cx="${pos(2 / 3)}" cy="40" r="12" fill="var(--primary)" stroke="var(--surface)" stroke-width="3.5"/>
      <path d="M${pos(2 / 3) - 30} 40 h-14 M${pos(2 / 3) - 38} 34 l-6 6 6 6" stroke="var(--primary)" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round" opacity=".6"/>
    </svg>`;
  };
  const compCorner = (name, pose, h = 176) => `<div style="position:absolute;bottom:-10px;${AR ? 'left' : 'right'}:10px">${companion(name, pose, h)}</div>`;
  const sceneChips = (items) => `<div style="position:absolute;bottom:22px;inset-inline-start:20px;display:flex;flex-direction:column;align-items:flex-start;gap:8px">${items}</div>`;
  const sChip = (icon, label, color = '') => `<span class="chip" style="background:var(--surface);height:38px;padding:0 14px;box-shadow:var(--elev-card)"><span style="display:grid;${color ? 'color:' + color : ''}">${icon}</span>${label}</span>`;
  const scene1 = () => `<div class="ent-scene">
      <div class="grid-paper"></div>
      <div class="ent-float" style="top:22px;left:20px;right:20px;padding:16px 18px 6px">
        <div class="row between"><span class="t-label" style="color:var(--primary);font-weight:700">${t('جرّب أولًا', 'Try first')}</span><span class="t-label muted num">1/3</span></div>
        <div class="t-title" style="margin-top:4px">${t('ضع', 'Place')} ${F('2', '3')} ${t('على مستقيم الأعداد', 'on the number line')}</div>
        ${numberLine()}
      </div>
      ${sceneChips(`<div class="row" style="gap:10px;padding:10px 16px 10px 12px;border-radius:18px;background:var(--correctContainer);box-shadow:var(--elev-float)">
        <span style="width:30px;height:30px;border-radius:15px;background:var(--correct);color:var(--surface);display:grid;place-items:center">${icoFill('check', 18)}</span>
        <span class="t-label-l" style="color:var(--correct)">${t('صحيح! ثلثان من الوحدة', 'Right! Two thirds of one')}</span></div>
        ${sChip(ico('bulb', 16), t('ثم نشرح لماذا', 'Then we explain why'), 'var(--hint)')}`)}
      ${compCorner('lama', 'thinking', 170)}
    </div>`;
  const optMini = (cls, a, b, label, mark) => `<div class="opt ${cls}" style="min-height:56px;padding:6px 14px;border-radius:16px"><div class="grow"><div class="t-label" style="font-weight:600">${label}</div></div><span style="font-size:${S(20)}">${F(a, b)}</span>${mark}</div>`;
  const scene2 = () => `<div class="ent-scene" style="background:var(--secondaryContainer)">
      <div class="grid-paper"></div>
      <div style="position:absolute;top:22px;left:20px;right:20px">
        ${optMini('wrong', '3', '2', t('محاولتك الأولى', 'First try'), `<span style="color:var(--incorrect)">${icoFill('x', 20)}</span>`)}
        <div class="ent-float" style="position:relative;margin:8px 14px 0;padding:10px 14px;border-radius:16px">
          <div class="t-label-l" style="color:var(--incorrect)">${t('ليس بعد: الكسر انقلب', 'Not yet: the fraction flipped')}</div>
          <div class="t-label muted" style="margin-top:3px;line-height:1.45">${t('البسط أصغر من المقام، فالناتج أقل من 1.', 'The top is smaller, so the result is below 1.')}</div>
        </div>
        <div style="margin-top:8px">${optMini('right', '2', '3', t('المحاولة الثانية', 'Second try'), `<span style="color:var(--correct)">${icoFill('check', 20)}</span>`)}</div>
      </div>
      ${sceneChips(`${sChip(icoFill('gem', 16), t('لا تُخصم جواهر', 'No gems taken'), 'var(--gem)')}${sChip(ico('refresh', 16), t('حاول بقدر ما تريد', 'Retry as often as you like'), 'var(--secondary)')}`)}
      ${compCorner('muadh', 'encouragement', 150)}
    </div>`;
  const scene3 = () => `<div class="ent-scene">
      <div class="grid-paper"></div>
      <div class="ent-float" style="top:22px;left:20px;right:20px;padding:14px 16px 6px">
        <div class="row between">
          <span class="row" style="gap:8px"><span style="position:relative;display:grid;color:var(--onSurfaceVariant)">${ico('globe', 22)}<svg width="22" height="22" style="position:absolute;inset:0"><path d="M3 19 19 3" stroke="var(--surface)" stroke-width="5"/><path d="M3 19 19 3" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg></span><span class="t-label-l">${t('دون اتصال', 'Offline')}</span></span>
          <span class="chip ok" style="height:30px">${ico('check', 14)}${t('كل شيء يعمل', 'All good')}</span>
        </div>
        <div style="margin-top:6px">
          ${[['book', t('الدروس والتمارين على جهازك', 'Lessons and exercises on your phone')], ['refresh', t('تقدّمك يُحفظ فورًا', 'Progress saved instantly')], ['shield', t('لا شيء يغادر جهازك', 'Nothing leaves your device')]].map(([i, l]) => `<div class="row" style="gap:10px;padding:8px 0;border-top:1px solid var(--outlineVariant)"><span style="width:30px;height:30px;border-radius:10px;flex:none;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico(i, 18)}</span><span class="t-label" style="font-weight:600">${l}</span></div>`).join('')}
        </div>
      </div>
      ${sceneChips(sChip(ico('bolt', 16), t('في وضع الطيران أيضًا', 'Even in airplane mode'), 'var(--secondary)'))}
      ${compCorner('waseem', 'success', 160)}
    </div>`;
  const onboard = (n, scene, title, body, fsIcon) => frame(`
      <div class="fs-hide">${scene}</div>
      <div class="ent-fsonly" style="margin-top:8px"><span class="ent-ic ent-fsic" style="width:64px;height:64px;border-radius:20px">${ico(fsIcon, 34)}</span></div>
      <div style="margin-top:26px">
        <div class="t-label" style="color:var(--primary);font-weight:700">${t(['', 'لماذا EN.MATH؟', 'بلا عقوبات', 'في أي مكان'][n], ['', 'Why EN.MATH?', 'No penalties', 'Anywhere'][n])}</div>
        <div class="t-headline" style="margin-top:4px">${title}</div>
        <div class="t-body-l muted" style="margin-top:8px">${body}</div>
      </div>`,
    {
      top: `<div class="row between" style="padding:4px 12px 8px 16px">
        <span class="pill" style="height:48px;border-radius:24px;padding:0 16px;gap:6px">${ico('globe', 18)}<span>${t('English', 'العربية')}</span></span>
        ${n < 3 ? btn(t('تخطَّ', 'Skip'), 'text') : '<span style="height:48px"></span>'}</div>`,
      bottom: dock(`<div class="row between fs-col" style="gap:14px">
        <div class="row" style="gap:6px;justify-content:center">${[1, 2, 3].map((i) => `<span class="dot ${i === n ? 'on' : ''}"></span>`).join('')}</div>
        ${btn(n < 3 ? t('التالي', 'Next') : t('لنبدأ', "Let's start"), 'primary', '', 'fs-full').replace('class="btn primary', 'style="min-width:168px" class="btn primary')}</div>`),
    });
  register('SCR-ENT-02', {
    stage: 'g9', group: 'entry', title: 'Onboarding (3 pages)', variants: ['en', 'fs2'],
    states: {
      'page-1-learn': () => onboard(1, scene1(), t('تتعلّم وأنت تجرّب', 'Learn by doing'),
        t('كل درس يبدأ بسؤال صغير تحاوله بنفسك، ثم نشرح لك الفكرة خطوة بخطوة.', 'Every lesson starts with a small question you try yourself. Then we explain the idea step by step.'), 'bulb'),
      'page-2-mistakes': () => onboard(2, scene2(), t('أخطاؤك لا تُحسب عليك', 'Mistakes don’t count against you'),
        t('لا قلوب تنفد ولا جواهر تُخصم. نبيّن لك ما تعنيه إجابتك، ثم تحاول من جديد.', 'No hearts to run out of, no gems taken away. We show what your answer means, then you try again.'), 'refresh'),
      'page-3-offline': () => onboard(3, scene3(), t('يعمل دون إنترنت', 'Works offline'),
        t('الدروس كلها على جهازك، وتقدّمك يُحفظ عليه فقط. لا نرسل بياناتك إلى أي مكان.', 'Every lesson lives on your phone, and your progress is saved only there. Your data goes nowhere.'), 'shield'),
    },
  });

  /* ================= SCR-ENT-03 Choose stage ================= */
  const stageCard = (kind, on, cur) => {
    const g9 = kind === 'g9';
    const accent = g9 ? (cur === 'g9' ? 'var(--primary)' : 'var(--correct)') : (cur === 'bac' ? 'var(--primary)' : 'var(--gem)');
    return `<div class="ent-stage ${on ? 'on' : ''}" style="min-height:218px">
      <div class="fs-hide" style="position:absolute;bottom:-10px;${AR ? 'left' : 'right'}:-2px">${companion(g9 ? 'muadh' : 'waseem', g9 ? 'greeting' : '', 164)}</div>
      <div class="row" style="gap:12px;position:relative">
        <span class="ent-badge" style="background:${accent}">${g9 ? '9' : `<span style="font-size:${S(AR ? 12 : 15)}">${t('بكالوريا', 'Bac')}</span>`}</span>
        <div class="grow"><div class="t-title-l" style="font-size:${S(20)}">${g9 ? t('الصف التاسع', 'Grade 9') : t('البكالوريا العلمية', 'Scientific Bac')}</div>
          <div class="t-label muted">${g9 ? t('مختبر الاكتشاف', 'The discovery lab') : t('غرفة الاستعداد', 'The exam-prep room')}</div></div>
        <span class="ent-radio ${on ? 'on' : ''}">${on ? icoFill('check', 16) : ''}</span>
      </div>
      <div class="fs-full" style="position:relative;max-width:196px;margin-top:12px">
        <div class="t-body" style="line-height:1.5">${g9 ? t('نماذج بصرية ومسار يومي قصير يبني ثقتك بالرموز.', 'Visual models and a short daily path that builds confidence.') : t('النهايات والاشتقاق والتكامل، وامتحانات تجريبية بتوقيت.', 'Limits, derivatives, integrals and timed mock exams.')}</div>
        <div style="display:flex;flex-direction:column;align-items:flex-start;gap:8px;margin-top:10px">
          <span class="chip" style="background:${on ? 'var(--surface)' : 'var(--surfaceContainer)'};height:34px;font-size:${S(14)}">${g9 ? M.m(M.frac('12', '18') + '<span class="op">=</span>' + M.frac('2', '3')) : M.m(M.lim(`${M.v('x')}→0`) + M.frac(`sin ${M.v('x')}`, M.v('x')))}</span>
          <span class="ent-meta muted">${ico('clock')}${g9 ? t('محطات من 4 إلى 8 دقائق', '4 to 8 min stations') : t('محطات من 6 إلى 12 دقيقة', '6 to 12 min stations')}</span>
        </div>
      </div>
    </div>`;
  };
  const stageScreen = (sel) => {
    const cur = sel === 'bac' ? 'bac' : 'g9';
    if (sel === 'bac') useStage('bac');
    return frame(`
      <div class="t-headline" style="margin-top:6px">${t('في أي مرحلة تدرس؟', 'Which stage are you in?')}</div>
      <div class="t-body muted" style="margin-top:4px">${t('نجهّز المنهج والأدوات على مقاسها. لكل ملف مرحلة واحدة ثابتة.', 'We tailor the curriculum and tools to it. Each profile keeps one stage.')}</div>
      <div style="margin-top:18px">${stageCard('g9', sel === 'g9', cur)}</div>
      <div style="margin-top:12px">${stageCard('bac', sel === 'bac', cur)}</div>
      <div class="row ent-note" style="gap:10px;margin-top:16px;align-items:flex-start;color:var(--onSurfaceVariant)">${ico('info', 20)}<span class="t-label" style="line-height:1.5">${sel === 'bac' ? t('هكذا سيبدو تطبيقك: ألوان أعمق وإيقاع أهدأ يناسب سنة الامتحان.', 'This is how your app will look: deeper colours and a calmer pace for exam year.') : t('في البيت طالب في مرحلة أخرى؟ أضف له ملفًا منفصلًا لاحقًا.', 'Someone at home in the other stage? Add a separate profile later.')}</span></div>`,
      { top: flowTop(1), bottom: dock(sel ? btn(t('متابعة', 'Continue'), 'primary block') : dis(t('اختر مرحلة للمتابعة', 'Pick a stage to continue'))) });
  };
  register('SCR-ENT-03', {
    stage: 'g9', group: 'entry', title: 'Choose stage', variants: ['en', 'fs2'],
    states: { default: () => stageScreen(''), 'g9-selected': () => stageScreen('g9'), 'bac-selected': () => stageScreen('bac') },
  });

  /* ================= SCR-ENT-04 Create profile ================= */
  const COMPS = [['lama', t('لمى', 'Lama'), t('ترسم لتفهم', 'Draws to understand')], ['muadh', t('معاذ', 'Muadh'), t('يحب الأشكال', 'Loves shapes')], ['waseem', t('وسيم', 'Waseem'), t('يدوّن كل خطوة', 'Notes every step')]];
  const picker = (sel, poseOn = 'greeting') => `<div class="row" style="gap:10px;align-items:stretch">${COMPS.map(([id, name, tag]) => `
    <div class="ent-pick ${id === sel ? 'on' : ''}">
      <span class="ent-stagebg fs-hide"></span>
      ${id === sel ? `<span class="ent-tick">${icoFill('check', 14)}</span>` : ''}
      <div class="fs-hide" style="position:relative;height:168px;display:flex;justify-content:center">${companion(id, id === sel ? poseOn : '', 168)}</div>
      <div class="ent-fsonly" style="justify-content:center;position:relative">${av(id, 64)}</div>
      <div class="t-label-l" style="position:relative;margin-top:8px">${name}</div>
      <div class="t-label muted fs-hide" style="margin-top:2px;position:relative">${tag}</div>
    </div>`).join('')}</div>`;
  const nameField = (val, state) => `
    <div class="t-label-l" style="margin-bottom:8px">${t('بماذا نناديك؟', 'What should we call you?')}</div>
    <div class="field ${state}" style="font-size:${S(17)}">
      <span class="grow" style="${val ? '' : 'color:var(--onSurfaceVariant)'}">${val || t('اسمك أو لقبك', 'Your name or nickname')}${state === 'focus' ? '<span class="ent-caret"></span>' : ''}</span>
      ${state === 'error' ? `<span style="color:var(--incorrect)">${ico('info', 22)}</span>` : val ? `<span class="muted">${ico('x', 20)}</span>` : ''}
    </div>
    <div class="row between" style="gap:10px;align-items:flex-start">
      <div class="helper ${state === 'error' ? 'error' : ''}" style="flex:1;line-height:1.45">${state === 'error' ? t('يوجد ملف باسم «سامي» على هذا الجهاز. أضف حرفًا أو اسم العائلة.', 'A profile named “Sami” already exists here. Add an initial or a surname.') : t('يبقى على هذا الجهاز. لا بريد ولا كلمة سر.', 'Stays on this device. No email, no password.')}</div>
      <span class="helper num" style="font-weight:500">${val.length}/20</span>
    </div>`;
  const createScreen = (val, state, sel, ok) => frame(`
    <div class="t-headline" style="margin-top:6px">${t('عرّفنا بنفسك', 'Tell us about you')}</div>
    <div style="margin-top:18px">${nameField(val, state)}</div>
    <div class="row between" style="margin-top:24px;align-items:flex-end"><div><div class="t-label-l">${t('اختر رفيقك', 'Pick your companion')}</div><div class="t-label muted" style="margin-top:4px">${t('يرافقك في الدروس، وتغيّره متى شئت.', 'They join every lesson. Change anytime.')}</div></div></div>
    <div style="margin-top:12px">${picker(sel)}</div>
    ${sel && ok ? `<div class="bubble row" style="margin-top:14px;gap:10px;background:var(--primaryContainer);color:var(--onPrimaryContainer);box-shadow:none">${av(sel, 36, 'var(--surface)')}<span class="grow">${t('أهلًا نور! أنا لمى، وسأكون معك في كل محطة.', "Hi Nour! I'm Lama, and I'll be with you at every station.")}</span></div>`
      : !sel ? `<div class="row ent-note" style="gap:8px;margin-top:14px;color:var(--onSurfaceVariant)">${ico('info', 18)}<span class="t-label">${t('اختر رفيقًا لترى كيف يحيّيك.', 'Pick one to see how they greet you.')}</span></div>` : ''}`,
    { top: flowTop(2), bottom: dock(ok ? btn(t('أنشئ ملفي', 'Create my profile'), 'primary block') : dis(t('أنشئ ملفي', 'Create my profile'))) });
  register('SCR-ENT-04', {
    stage: 'g9', group: 'entry', title: 'Create profile (name + companion)', variants: ['en', 'fs2'],
    states: {
      empty: () => createScreen('', 'focus', '', false),
      filled: () => createScreen(t('نور', 'Nour'), '', 'lama', true),
      'name-taken': () => createScreen(t('سامي', 'Sami'), 'error', 'lama', false),
    },
  });

  /* ================= SCR-ENT-05 Choose existing profile ================= */
  const profRow = (avHtml, name, stage, meta, last) => `<div class="ent-prof">
      ${avHtml}
      <div class="grow"><div class="row fs-wrap" style="gap:8px"><span class="t-title">${name}</span></div>
        <div class="t-label muted" style="margin-top:2px">${stage}</div>
        <div class="row fs-wrap" style="gap:12px;margin-top:6px">${meta}${last ? `<span class="t-label muted">${last}</span>` : ''}</div></div>
      <span class="muted">${ico(AR ? 'chevL' : 'chevR', 22)}</span></div>`;
  const metaSG = (s, g) => `<span class="ent-meta" style="color:var(--streak)">${icoFill('flame')}<span class="num">${s}</span></span><span class="ent-meta" style="color:var(--gem)">${icoFill('gem')}<span class="num">${g}</span></span>`;
  const chooseScreen = (legacy) => frame(`
    <div style="display:flex;align-items:center;gap:12px;margin-top:4px">${mark(40)}<span class="ent-word" style="font-size:${S(20)}">EN<b>.</b>MATH</span></div>
    <div class="t-headline" style="margin-top:18px">${t('من سيدرس الآن؟', "Who's studying now?")}</div>
    <div class="t-body muted" style="margin-top:2px">${t('لكل ملف تقدّمه وجواهره الخاصة.', 'Each profile keeps its own progress and gems.')}</div>
    ${legacy ? `<div class="card" style="margin-top:16px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:flex-start;padding:14px 16px">
      <span style="flex:none;margin-top:2px">${ico('folder', 24)}</span>
      <div class="grow"><div class="t-label-l">${t('وجدنا بيانات من إصدار سابق', 'We found data from an earlier version')}</div>
        <div class="t-label" style="margin-top:4px;line-height:1.45;opacity:.9">${t('لم يُحذف منها شيء. راجعها لتقرّر أين تذهب.', 'Nothing in it was deleted. Review it and decide where it goes.')}</div>
        <div style="margin-top:8px">${btn(t('راجعها', 'Review'), 'text').replace('class="btn text"', 'class="btn text" style="padding:0;min-height:48px;color:var(--onSecondaryContainer);text-decoration:underline"')}</div></div></div>` : ''}
    <div class="stack" style="--gap:10px;margin-top:16px">
      ${profRow(av('lama', 56), t('نور', 'Nour'), t('الصف التاسع', 'Grade 9'), metaSG(4, 120), t('درست اليوم', 'Studied today'))}
      ${profRow(av('waseem', 56, 'var(--surfaceContainerHigh)'), t('سامي', 'Sami'), t('البكالوريا العلمية', 'Scientific Bac'), metaSG(3, 85), t('درس أمس', 'Studied yesterday'))}
      ${profRow(guestAv(56), t('زائر', 'Guest'), t('الصف التاسع · بلا اسم', 'Grade 9 · no name yet'), metaSG(2, 35), '')}
      <div class="row" style="gap:14px;min-height:68px;padding:10px 16px;border-radius:20px;border:2px dashed var(--outline);color:var(--primary)">
        <span style="width:56px;height:40px;display:grid;place-items:center">${ico('plus', 26)}</span><span class="t-label-l">${t('ملف جديد', 'New profile')}</span></div>
    </div>`,
    { top: '<div style="height:8px"></div>' });
  register('SCR-ENT-05', {
    stage: 'g9', group: 'entry', title: 'Choose existing profile', variants: ['en', 'fs2'],
    states: { default: () => chooseScreen(false), 'legacy-found': () => chooseScreen(true) },
  });

  /* ================= SCR-ENT-06 Continue as guest ================= */
  const guestRows = () => [['folder', t('تقدّمك محفوظ على هذا الجهاز', 'Your progress is saved on this device'), t('في ملف اسمه «زائر»، كأي ملف آخر.', 'In a profile called “Guest”, like any other.')],
    ['pencil', t('تستطيع تسميته لاحقًا', 'You can name it later'), t('يصبح ملفًا باسمك ويبقى كل ما أنجزته.', 'It becomes your named profile, and everything stays.')],
    ['shield', t('منفصل عن باقي الملفات', 'Kept apart from other profiles'), t('لا ينتقل تقدّمه إلى ملف آخر إلا بطلبك.', 'Its progress never moves to another profile unless you ask.')]]
    .map(([i, a, b]) => `<div class="ent-check"><span class="ent-ic">${ico(i)}</span><div class="grow"><div class="t-label-l">${a}</div><div class="t-label muted" style="margin-top:4px;line-height:1.45">${b}</div></div></div>`).join('');
  const guestBody = () => `
    <div class="card hero fs-hide" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;height:176px;padding:20px;margin-top:4px">
      <div class="grid-paper" style="position:absolute;inset:0;opacity:.5"></div>
      <div style="position:absolute;bottom:-70px;${AR ? 'left' : 'right'}:10px">${companion('muadh', 'greeting', 250)}</div>
      <div style="position:relative;max-width:180px"><div class="t-label" style="font-weight:700;opacity:.8">${t('بلا تسجيل', 'No sign-up')}</div><div class="t-title-l" style="margin-top:4px">${t('جرّب كزائر', 'Try as a guest')}</div><div class="t-label" style="margin-top:6px;opacity:.85;line-height:1.45">${t('ابدأ الآن، وقرّر الاسم لاحقًا.', 'Start now, pick a name later.')}</div></div>
    </div>
    <div class="ent-fsonly t-headline" style="margin-top:4px">${t('جرّب كزائر', 'Try as a guest')}</div>
    <div style="margin-top:12px">${guestRows()}</div>
    <div class="row between" style="margin-top:8px;padding:6px 6px 6px 16px;border-radius:16px;background:var(--surfaceContainer);${AR ? 'padding:6px 16px 6px 6px' : ''}">
      <span class="t-label-l">${t('المرحلة:', 'Stage:')} <span style="font-weight:500">${t('الصف التاسع', 'Grade 9')}</span></span>${btn(t('تغيير', 'Change'), 'text')}</div>`;
  register('SCR-ENT-06', {
    stage: 'g9', group: 'entry', title: 'Continue as guest', variants: ['en', 'fs2'],
    states: {
      default: () => frame(guestBody(), { top: plainTop(), bottom: dock(`<div class="stack" style="--gap:6px">${btn(t('ابدأ كزائر', 'Start as a guest'), 'primary block')}${btn(t('أنشئ ملفًا باسمي بدلًا من ذلك', 'Create a named profile instead'), 'text block')}</div>`) }),
      'name-it-sheet': () => frame(guestBody(), {
        top: plainTop(),
        overlay: `<div class="scrim"></div><div class="sheet">
          <div class="t-title-l">${t('احفظ تقدّمك باسمك', 'Keep your progress under your name')}</div>
          <div class="t-body muted" style="margin-top:4px">${t('ينتقل كل شيء من ملف الزائر كما هو:', 'Everything moves over from the guest profile as is:')}</div>
          <div class="row fs-col" style="gap:8px;margin-top:12px">
            ${[['flag', '3', t('المحطات', 'stations'), 'var(--primary)'], ['gem', '35', t('الجواهر', 'gems'), 'var(--gem)'], ['flame', '2', t('أيام السلسلة', 'day streak'), 'var(--streak)']].map(([i, v, l, c]) => `<div class="card grow" style="padding:10px 12px;display:flex;gap:8px;align-items:center"><span style="color:${c}">${i === 'flag' ? ico(i, 20) : icoFill(i, 20)}</span><span class="num" style="font-size:${S(17)}">${v}</span><span class="t-label muted">${l}</span></div>`).join('')}
          </div>
          <div style="margin-top:16px">${nameField(t('جود', 'Joud'), 'focus')}</div>
          <div class="row ent-note" style="gap:8px;margin-top:10px;align-items:flex-start;color:var(--onSurfaceVariant)">${ico('info', 18)}<span class="t-label" style="line-height:1.45">${t('بعد الحفظ يختفي ملف «زائر»، لأن تقدّمه صار في ملفك الجديد.', 'After saving, the “Guest” profile disappears: its progress now lives in your new profile.')}</span></div>
          <div style="margin-top:16px">${btn(t('احفظ باسمي', 'Save with my name'), 'primary block')}</div>
        </div>`,
      }),
    },
  });

  /* ================= SCR-ENT-10 Profile ready ================= */
  const ready = (bac) => {
    if (bac) useStage('bac');
    const who = bac ? 'waseem' : 'lama', name = bac ? t('سامي', 'Sami') : t('نور', 'Nour');
    return frame(`
      <div style="position:relative;text-align:center">
        <div class="fs-hide" style="position:relative;height:290px;margin:0 -20px;overflow:hidden">
          <div class="grid-paper" style="position:absolute;inset:0;-webkit-mask-image:radial-gradient(60% 70% at 50% 60%, #000 30%, transparent 75%)"></div>
          ${bac ? '' : `<svg width="393" height="250" style="position:absolute;inset:0">${[[70, 60, 'var(--secondary)', 0], [320, 80, 'var(--tertiary)', 1], [110, 170, 'var(--primary)', 1], [300, 190, 'var(--gem)', 0], [190, 26, 'var(--streak)', 1], [40, 130, 'var(--tertiary)', 0], [350, 140, 'var(--secondary)', 1]].map(([x, y, c, r]) => r ? `<rect x="${x}" y="${y}" width="10" height="16" rx="3" fill="${c}" transform="rotate(${x % 50} ${x} ${y})"/>` : `<circle cx="${x}" cy="${y}" r="6" fill="${c}"/>`).join('')}</svg>`}
          <div style="position:absolute;left:0;right:0;bottom:-6px;display:flex;justify-content:center">${companion(who, bac ? 'success' : 'celebration', 286)}</div>
        </div>
        <div class="t-headline" style="margin-top:10px">${t(`ملفك جاهز يا ${bac ? 'سامي' : 'نور'}!`, `You're all set, ${bac ? 'Sami' : 'Nour'}!`)}</div>
        <div class="t-body muted" style="margin-top:2px">${bac ? t('وسيم سيرافقك حتى يوم الامتحان.', 'Waseem will be with you until exam day.') : t('لمى سترافقك في كل محطة.', 'Lama will join you at every station.')}</div>
      </div>
      <div class="card raised" style="margin-top:16px;padding:14px 16px;display:flex;gap:14px;align-items:center">
        ${av(who, 52)}
        <div class="grow"><div class="t-title">${name}</div><div class="t-label muted">${bac ? t('البكالوريا العلمية', 'Scientific Bac') : t('الصف التاسع', 'Grade 9')}</div><div class="ent-meta muted" style="margin-top:4px;font-weight:500">${ico('lock')}${t('محفوظ على هذا الجهاز فقط', 'Saved on this device only')}</div></div>
      </div>
      <div class="card" style="margin-top:10px;padding:14px 16px;display:flex;gap:14px;align-items:center;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">
        <span class="ent-ic" style="background:var(--secondary);color:#fff;width:44px;height:44px">${ico('flag', 22)}</span>
        <div class="grow"><div class="t-label" style="font-weight:600;opacity:.85">${t('أول محطة', 'First station')}</div>
          <div class="t-title">${bac ? t('مدخل إلى النهايات', 'Intro to limits') : t('طبيعة الأعداد', 'Kinds of numbers')}</div>
          <div class="t-label" style="opacity:.85">${bac ? t('شرح قصير وأربعة أسئلة · نحو 10 دقائق', 'Short lesson, four questions · about 10 min') : t('درس قصير وثلاثة أسئلة · نحو 5 دقائق', 'Short lesson, three questions · about 5 min')}</div></div>
      </div>`,
      { top: '<div style="height:12px"></div>', bottom: dock(`<div class="stack" style="--gap:6px">${btn(bac ? t('ابدأ أول محطة', 'Start the first station') : t('ابدأ أول درس', 'Start the first lesson'), 'primary block', 'play')}${btn(t('تجوّل في المسار أولًا', 'Look around the path first'), 'text block')}</div>`) });
  };
  register('SCR-ENT-10', {
    stage: 'g9', group: 'entry', title: 'Your profile is ready', variants: ['en', 'fs2'],
    states: { default: () => ready(false), bac: () => ready(true) },
  });

  /* ================= SCR-ENT-11 Import legacy data ================= */
  const safeNote = (compact) => `<div class="card" style="background:var(--correctContainer);display:flex;gap:12px;align-items:flex-start;padding:14px 16px">
      <span style="color:var(--correct);flex:none">${ico('shield', 24)}</span>
      <div class="grow"><div class="t-label-l" style="color:var(--correct)">${t('لن يُحذف شيء', 'Nothing will be deleted')}</div>
      ${compact ? '' : `<div class="t-label" style="margin-top:4px;line-height:1.5">${t('النسخة القديمة تبقى على الجهاز كما هي حتى بعد الاستيراد، فتستطيع الرجوع إليها دائمًا.', 'The old copy stays on the device untouched, even after importing, so you can always come back to it.')}</div>`}</div></div>`;
  const legacyCard = (name, stage, last, stations, gems, mail) => `<div class="ent-legacy">
      <div class="row" style="gap:12px;align-items:flex-start">
        <span class="ent-ic" style="background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)">${ico('folder')}</span>
        <div class="grow"><div class="t-title">${name}</div><div class="t-label muted" style="margin-top:2px">${stage}${mail ? ` · <span style="direction:ltr;unicode-bidi:isolate">${mail}</span>` : ''}</div></div>
      </div>
      <div class="row fs-wrap" style="gap:14px;margin-top:10px;padding-inline-start:52px">
        <span class="ent-meta">${ico('flag')}${t('المحطات', 'Stations')} <span class="num">${stations}</span></span>
        <span class="ent-meta" style="color:var(--gem)">${icoFill('gem')}<span class="num">${gems}</span></span>
        <span class="t-label muted" style="white-space:nowrap">${last}</span>
      </div>
      <div class="row fs-col" style="gap:8px;margin-top:12px">${btn(t('استورد', 'Import'), 'tonal grow')}${btn(t('ليست لي', 'Not mine'), 'outline grow')}</div>
    </div>`;
  const legacyBody = () => `
    <div class="row" style="gap:14px;margin-top:4px;align-items:flex-start">
      <span class="ent-ic fs-hide" style="width:56px;height:56px;border-radius:18px;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('folder', 30)}</span>
      <div class="grow"><div class="t-title-l">${t('وجدنا بيانات دراسة قديمة', 'We found older study data')}</div>
      <div class="t-body muted" style="margin-top:4px;line-height:1.5">${t('من إصدار سابق للتطبيق. لا نعرف بيقين لمن هي، لذلك نسألك قبل أي خطوة.', "It's from an earlier version. We can't tell for sure whose it is, so we ask before doing anything.")}</div></div>
    </div>
    <div style="margin-top:14px">${safeNote(false)}</div>
    <div class="stack" style="--gap:10px;margin-top:14px">
      ${legacyCard(t('رامي', 'Rami'), t('الصف التاسع', 'Grade 9'), t('آخر استخدام: 3 تشرين الأول', 'Last used: 3 Oct'), 12, 70, '')}
      ${legacyCard(t('ملف بلا اسم', 'Unnamed profile'), t('البكالوريا العلمية', 'Scientific Bac'), t('آخر استخدام: 14 آب', 'Last used: 14 Aug'), 4, 40, '')}
    </div>`;
  const targetOpt = (on, title, sub, rec, off) => `<div class="ent-opt ${on ? 'on' : ''} ${off ? 'off' : ''}"><span class="ent-radio ${on ? 'on' : ''}" style="margin-top:2px">${on ? icoFill('check', 14) : ''}</span>
      <div class="grow"><div class="row fs-wrap" style="gap:8px"><span class="t-label-l">${title}</span>${rec ? `<span class="chip ok" style="height:24px;font-size:${S(12)}">${t('مقترح', 'Suggested')}</span>` : ''}</div><div class="t-label muted" style="margin-top:4px;line-height:1.45">${sub}</div></div></div>`;
  register('SCR-ENT-11', {
    stage: 'g9', group: 'entry', title: 'Import legacy data', variants: ['en', 'fs2'],
    states: {
      found: () => frame(legacyBody(), { top: plainTop(), bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('قرّر لاحقًا', 'Decide later'), 'outline grow')}</div><div class="t-label muted" style="text-align:center;margin-top:8px">${t('«لاحقًا» يترك البيانات القديمة كما هي.', '“Later” leaves the old data exactly as it is.')}</div>`, true) }),
      'choose-target': () => frame(legacyBody(), {
        top: plainTop(),
        overlay: `<div class="scrim"></div><div class="sheet">
          <div class="t-title-l">${t('أين نضع بيانات «رامي»؟', 'Where should Rami’s data go?')}</div>
          <div class="t-body muted" style="margin-top:4px">${t('12 محطة و70 جوهرة من الصف التاسع.', '12 stations and 70 gems from Grade 9.')}</div>
          <div class="stack" style="--gap:10px;margin-top:14px">
            ${targetOpt(true, t('ملف جديد باسم «رامي»', 'A new profile called “Rami”'), t('يبقى منفصلًا عن ملفاتك الحالية.', 'Kept apart from your current profiles.'), true)}
            ${targetOpt(false, t('أضفها إلى ملف «نور»', 'Add it to “Nour”'), t('يُضاف التقدّم والجواهر إلى ما في ملف نور.', "Progress and gems are added to Nour's."))}
            ${targetOpt(false, t('ملف «سامي» غير متاح', '“Sami” is not available'), t('مرحلته البكالوريا، والبيانات من الصف التاسع.', 'It is a Bac profile; this data is Grade 9.'), false, true)}
          </div>
          <div class="row fs-col" style="gap:10px;margin-top:16px">${btn(t('إلغاء', 'Cancel'), 'outline')}${btn(t('استورد', 'Import'), 'primary grow')}</div>
        </div>`,
      }),
      importing: () => frame(`
        <div style="text-align:center;margin-top:56px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'thinking', 170)}</div>
          <div class="t-title-l" style="margin-top:12px">${t('ننقل بيانات «رامي»…', 'Moving Rami’s data…')}</div>
          <div class="t-body muted" style="margin-top:4px">${t('ثوانٍ قليلة. لا تحتاج إلى إنترنت.', 'A few seconds. No internet needed.')}</div>
        </div>
        <div class="card raised" style="margin-top:18px;padding:8px 16px">
          ${[['done', t('قراءة النسخة القديمة', 'Reading the old copy')], ['done', t('نقل التقدّم والإتقان: 12 محطة', 'Moving progress and mastery: 12 stations')], ['now', t('نقل الجواهر: 70', 'Moving gems: 70')], ['wait', t('التحقق من تطابق الأرقام', 'Checking every number matches')]].map(([s, l]) => `<div class="row" style="gap:12px;min-height:48px;padding:4px 0">
            <span style="width:28px;height:28px;border-radius:14px;flex:none;display:grid;place-items:center;${s === 'done' ? 'background:var(--correct);color:var(--surface)' : s === 'now' ? 'box-shadow:inset 0 0 0 3px var(--primary);' : 'box-shadow:inset 0 0 0 2px var(--outline)'}">${s === 'done' ? icoFill('check', 16) : s === 'now' ? '<span style="width:10px;height:10px;border-radius:5px;background:var(--primary)"></span>' : ''}</span>
            <span class="t-label-l" style="${s === 'wait' ? 'color:var(--onSurfaceVariant);font-weight:500' : ''}">${l}</span></div>`).join('')}
          <div style="margin:6px 0 10px">${progress(68, 'thick')}</div>
        </div>
        <div class="row ent-note" style="gap:10px;margin-top:14px;align-items:flex-start;color:var(--onSurfaceVariant)">${ico('shield', 20)}<span class="t-label" style="line-height:1.5">${t('إن أُغلق التطبيق الآن فلن يضيع شيء: نبدأ النقل من جديد، والنسخة القديمة لم تُمسّ.', 'If the app closes now, nothing is lost: we restart the move, and the old copy is untouched.')}</span></div>`,
        { top: '<div style="height:12px"></div>' }),
      done: () => frame(`
        <div style="text-align:center;margin-top:8px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'success', 180)}</div>
          <div class="t-headline" style="margin-top:8px">${t('وصلت بيانات «رامي» كاملة', "All of Rami's data arrived")}</div>
          <div class="t-body muted" style="margin-top:2px">${t('في ملف جديد باسم رامي · الصف التاسع', 'In a new profile, Rami · Grade 9')}</div>
        </div>
        <div class="card raised" style="margin-top:16px;padding:6px 16px">
          <div class="row t-label muted" style="padding:8px 0;border-bottom:1px solid var(--outlineVariant)"><span class="grow"></span><span style="width:64px;text-align:center">${t('القديم', 'Old')}</span><span style="width:64px;text-align:center">${t('الآن', 'Now')}</span><span style="width:24px"></span></div>
          ${[[t('محطات مكتملة', 'Stations done'), 12], [t('جواهر', 'Gems'), 70], [t('أخطاء محفوظة للمراجعة', 'Saved mistakes'), 9], [t('أيام دراسة', 'Study days'), 18]].map(([l, v], i) => `<div class="row" style="min-height:46px;${i < 3 ? 'border-bottom:1px solid var(--outlineVariant)' : ''}"><span class="grow t-label-l" style="font-weight:500">${l}</span><span class="num" style="width:64px;text-align:center">${v}</span><span class="num" style="width:64px;text-align:center">${v}</span><span style="width:24px;color:var(--correct)">${icoFill('check', 18)}</span></div>`).join('')}
        </div>
        <div class="row ent-note" style="gap:10px;margin-top:14px;align-items:flex-start;color:var(--onSurfaceVariant)">${ico('folder', 20)}<span class="t-label" style="line-height:1.5">${t('النسخة القديمة ما زالت محفوظة. بقي ملف واحد بلا اسم لم تقرّر بشأنه بعد.', 'The old copy is still kept. One unnamed profile is still waiting for your decision.')}</span></div>`,
        { top: '<div style="height:12px"></div>', bottom: dock(`<div class="stack" style="--gap:6px">${btn(t('افتح ملف رامي', "Open Rami's profile"), 'primary block')}${btn(t('راجع البيانات المتبقية', 'Review the remaining data'), 'text block')}</div>`) }),
    },
  });
})();
