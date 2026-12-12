/* Entry journey: splash → welcome → stage → profile (name + companion + pace) or guest → path.
   Plus: a separate, clearly-marked FUTURE accounts journey (nothing here claims a server exists), and the companion lab. */
(function () {
  const { t, ui } = EM; const { icon, btn } = ui;
  EM.ui.status = () => `<div class="status"><span>9:41</span><span style="display:flex;gap:6px;align-items:center"><svg width="18" height="12" viewBox="0 0 18 12"><path d="M1 11h2V8H1zM5 11h2V6H5zM9 11h2V3H9zM13 11h2V1h-2z" fill="currentColor"/></svg><svg width="26" height="12" viewBox="0 0 26 12"><rect x=".5" y=".5" width="22" height="11" rx="3" fill="none" stroke="currentColor" opacity=".5"/><rect x="2" y="2" width="16" height="8" rx="1.5" fill="currentColor"/></svg></span></div>`;
  const S = EM.ui.status;

  /* each direction has its own mark */
  const logo = (size = 120) => {
    const d = EM.state.dir;
    if (d === 'A') return `<svg class="logo" width="${size}" height="${size}" viewBox="0 0 120 120"><rect x="10" y="10" width="100" height="100" rx="18" fill="var(--paper)" stroke="var(--pri)" stroke-width="3"/>
      <g stroke="var(--line)" stroke-width="1.4">${[30, 50, 70, 90].map((v) => `<path d="M10 ${v}H110M${v} 10V110"/>`).join('')}</g>
      <path class="draw" d="M36 78 L54 42 L66 66 L84 34" fill="none" stroke="var(--pri)" stroke-width="7" stroke-linecap="round" stroke-linejoin="round" pathLength="1"/>
      <circle cx="84" cy="34" r="7" fill="var(--hl)" stroke="var(--pri)" stroke-width="3"/><path d="M28 92 H92" stroke="var(--red)" stroke-width="3" stroke-linecap="round" opacity=".7"/></svg>`;
    if (d === 'B') return `<svg class="logo" width="${size}" height="${size}" viewBox="0 0 120 120"><g transform="translate(60 60)">
      <path class="draw" d="M0 -52 L15 -15 L52 0 L15 15 L0 52 L-15 15 L-52 0 L-15 -15Z" fill="none" stroke="var(--gold)" stroke-width="3" pathLength="1"/>
      <path class="draw d2" d="M-37 -37 L0 -21 L37 -37 L21 0 L37 37 L0 21 L-37 37 L-21 0Z" fill="none" stroke="var(--pri)" stroke-width="3" pathLength="1"/>
      <circle r="12" fill="var(--pri)"/><path d="M-5 4 L0 -6 L5 4" stroke="var(--on-pri)" stroke-width="3" fill="none" stroke-linecap="round"/></g></svg>`;
    const pts = [[22, 80], [44, 50], [62, 66], [86, 30], [100, 52]];
    return `<svg class="logo" width="${size}" height="${size}" viewBox="0 0 120 120"><circle cx="60" cy="60" r="56" fill="none" stroke="var(--line)"/>
      <path class="draw" d="M${pts.map((p) => p.join(' ')).join(' L')}" fill="none" stroke="var(--pri)" stroke-width="2.5" pathLength="1"/>
      ${pts.map(([x, y], i) => `<circle class="tw" style="animation-delay:${i * 120}ms" cx="${x}" cy="${y}" r="${i === 3 ? 7 : 4.5}" fill="${i === 3 ? 'var(--star-c)' : 'var(--pri)'}"/>`).join('')}</svg>`;
  };
  EM.ui.logo = logo;
  const word = () => `<div class="wordmark"><b>EN</b><span>.</span><b>MATH</b></div>`;

  /* ---------- splash ---------- */
  EM.screen('splash', { title: 'شاشة البداية', group: 'entry',
    render: () => `<div class="splash">${S()}<div class="sp-c">${logo(132)}${word()}<p class="muted b2">${t('رياضيات تفهمها، لا تحفظها', 'Maths you understand, not memorise')}</p></div>
      <div class="sp-f muted cap">${t('التاسع · البكالوريا العلمية', 'Grade 9 · Scientific Bac')}</div></div>`,
    mount(el) { const tm = setTimeout(() => { if (EM.current() && EM.current().id === 'splash') EM.replace('welcome', {}, 'fade'); }, 2100); return () => clearTimeout(tm); } });

  /* ---------- welcome: three cards, companion waves ---------- */
  const CARDS = [
    ['map', 'مسار واحد، خطوة واضحة', 'One path, one clear next step', 'كل يوم تعرف ماذا تتعلم بعد ذلك، ولماذا.', 'Every day you know what to learn next, and why.'],
    ['pencil', 'تتعلم بيدك', 'Learn with your hands', 'تحرّك الرسوم، توازن المعادلات، وتبني الحل بنفسك.', 'Move graphs, balance equations, build the solution yourself.'],
    ['target', 'جاهز للامتحان', 'Ready for the exam', 'جاهزيتك محسوبة من إتقانك الحقيقي، لا من الوقت.', 'Your readiness comes from real mastery, not time spent.'],
  ];
  EM.screen('welcome', { title: 'الترحيب', group: 'entry',
    render: () => `${S()}<div class="body wel"><div class="wel-top"><div class="wel-comp"></div></div>
      <div class="wel-cards" tabindex="0">${CARDS.map(([ic, a, e, d1, d2], i) => `<div class="card wel-card ${i === 0 ? 'taped framed' : ''}"><span class="wel-ic">${icon(ic, 26)}</span><h2 class="d2">${t(a, e)}</h2><p class="b1 muted">${t(d1, d2)}</p></div>`).join('')}</div>
      <div class="dots">${CARDS.map((_, i) => `<i class="${i === 0 ? 'on' : ''}"></i>`).join('')}</div></div>
      <div class="foot col" style="gap:10px">${btn(t('ابدأ', 'Get started'), { block: true, attrs: 'data-go="stage"' })}
      ${btn(t('جرّب كضيف', 'Try as a guest'), { kind: 'quiet', block: true, attrs: 'data-go="guest"' })}<button class="cap muted acc-link" data-go="accounts-future" data-how="up">${t('الحسابات والمزامنة: لاحقًا', 'Accounts and sync: coming later')}</button></div>`,
    mount(el) {
      const c = EM.companion.mount(el.querySelector('.wel-comp'), { size: 150, bubble: true, greet: t('أهلًا! أنا رفيقك في الرياضيات.', 'Hi! I’m your maths companion.') });
      const sc = el.querySelector('.wel-cards'), dots = el.querySelectorAll('.dots i');
      /* scrollLeft is 0 at the first card and grows negative in RTL (positive in LTR): the card pitch is scrollWidth / n */
      sc.addEventListener('scroll', () => { const n = dots.length, i = Math.min(n - 1, Math.round(Math.abs(sc.scrollLeft) / (sc.scrollWidth / n)));
        dots.forEach((d, k) => d.classList.toggle('on', k === i)); }, { passive: true });
      return () => c.destroy(); } });

  /* ---------- stage choice ---------- */
  EM.screen('stage', { title: 'اختيار المرحلة', group: 'entry',
    render: () => `${S()}${ui.top({ title: '' })}<div class="body"><h1 class="d1">${t('أين أنت هذا العام؟', 'Where are you this year?')}</h1>
      <p class="muted b1">${t('نبني لك المسار المناسب. يمكنك التغيير لاحقًا من «أنا».', 'We build the right path for you. You can change it later in Me.')}</p>
      <div class="col" style="gap:14px;margin-top:18px">
      ${[['g9', 'الصف التاسع', 'Grade 9', 'مختبر الاكتشاف: نماذج بصرية، ألعاب، ثقة.', 'Discovery lab: visual models, games, confidence.', '4–8'], ['bac', 'البكالوريا العلمية', 'Scientific Bac', 'غرفة الاستعداد: إتقان، امتحانات تجريبية، خطة حتى حزيران.', 'Readiness room: mastery, mock exams, a plan to June.', '6–12']]
        .map(([k, a, e, d1, d2, m]) => `<button class="card stage-card ${EM.state.stage === k ? 'on' : ''}" data-stage="${k}"><div class="row"><div class="grow"><b class="h1">${t(a, e)}</b><p class="b2 muted" style="margin:4px 0 0">${t(d1, d2)}</p></div>
          <span class="stage-mini">${k === 'g9' ? `<svg width="70" height="56" viewBox="0 0 70 56"><path d="M10 48 C30 48 20 28 40 28 S50 8 62 8" fill="none" stroke="var(--pri)" stroke-width="3" stroke-dasharray="2 7" stroke-linecap="round"/><circle cx="10" cy="48" r="6" fill="var(--pri)"/><circle cx="40" cy="28" r="6" fill="var(--hl)" stroke="var(--pri)" stroke-width="2"/><circle cx="62" cy="8" r="5" fill="var(--line)"/></svg>`
            : `<svg width="70" height="56" viewBox="0 0 70 56"><circle cx="28" cy="28" r="22" fill="none" stroke="var(--line)" stroke-width="6"/><circle cx="28" cy="28" r="22" fill="none" stroke="var(--pri)" stroke-width="6" stroke-dasharray="52 140" transform="rotate(-90 28 28)" stroke-linecap="round"/><text x="28" y="33" text-anchor="middle" font-family="Inter" font-weight="700" font-size="13" fill="currentColor">38%</text><path d="M56 44V24M64 44V14" stroke="var(--pri)" stroke-width="4" stroke-linecap="round"/></svg>`}</span></div>
          <div class="cap muted" style="margin-top:8px">${icon('clock', 14)} ${t(`محطة واحدة = ${m} دقائق`, `One station = ${m} min`)}</div></button>`).join('')}</div></div>
      <div class="foot">${btn(t('متابعة', 'Continue'), { block: true, attrs: 'data-go="placement"' })}</div>`,
    mount(el) { el.querySelectorAll('[data-stage]').forEach((b) => b.addEventListener('click', () => { EM.state.stage = b.dataset.stage; EM.save(); EM.applyBody(); el.querySelectorAll('[data-stage]').forEach((x) => x.classList.toggle('on', x === b)); EM.feedback('tap'); })); } });

  /* ---------- placement: start point, framed as respect for what you know ---------- */
  EM.screen('placement', { title: 'نقطة البداية', group: 'entry',
    render: () => `${S()}${ui.top({ title: '' })}<div class="body"><h1 class="d1">${t('من أين نبدأ؟', 'Where do we start?')}</h1>
      <p class="muted b1">${t('لن نضيّع وقتك في ما تعرفه.', 'We won’t waste your time on what you already know.')}</p>
      <div class="col" style="gap:12px;margin-top:16px">
        ${[['bolt', 'فحص سريع · دقيقتان', '2-minute check', '8 أسئلة تتكيف معك، ثم نفتح لك ما أتقنته.', '8 adaptive questions; we unlock what you already master.', true],
           ['flag', 'من بداية المنهج', 'From the start', 'مناسب إن كانت السنة في أولها.', 'Best at the start of the year.'],
           ['map', 'أختار الوحدة بنفسي', 'I’ll pick the unit', 'مثلًا: ما يدرسه صفك الآن.', 'For example, what your class is on now.']]
          .map(([ic, a, e, d1, d2, rec]) => `<button class="card opt-card ${rec ? 'on' : ''}"><span class="oc-ic">${icon(ic, 22)}</span><span class="grow"><b class="h2">${t(a, e)}</b>${rec ? ` <span class="tag">${t('مقترح', 'Suggested')}</span>` : ''}<br><span class="b2 muted">${t(d1, d2)}</span></span></button>`).join('')}</div></div>
      <div class="foot">${btn(t('متابعة', 'Continue'), { block: true, attrs: 'data-go="profile"' })}</div>`,
    mount(el) { const cs = el.querySelectorAll('.opt-card'), go = el.querySelector('.foot [data-go]'); const set = (i) => { if (!go) return; go.dataset.go = i === 0 ? 'placement-test' : 'profile'; };
      set(0); cs.forEach((c, i) => c.addEventListener('click', () => { cs.forEach((x) => x.classList.toggle('on', x === c)); set(i); EM.feedback('tap'); })); } });

  /* ---------- the customiser (shared by profile and the lab) ---------- */
  function customiser(o = {}) {
    const C = EM.companion, c = EM.state.comp;
    const seg = (key, list) => `<div class="cz-row" data-k="${key}">${list.map(([v, a, e]) => `<button class="chip ${String(c[key]) === String(v) ? 'on' : ''}" data-v="${v}">${t(a, e)}</button>`).join('')}</div>`;
    return `<div class="cz">
      <label class="cap muted">${t('الرفيق', 'Companion')}</label>${seg('kind', C.KINDS)}
      <label class="cap muted">${t('اللون', 'Colour')}</label><div class="cz-row" data-k="hue">${C.HUES.map((h, i) => `<button class="sw ${C.hueIndex(c) === i ? 'on' : ''}" data-v="${i}" style="background:${h}" aria-label="${i + 1}"></button>`).join('')}</div>
      ${c.kind === 'nuqta' ? '' : `<label class="cap muted">${t('البشرة', 'Skin')}</label><div class="cz-row" data-k="skin">${C.SKINS.map((h, i) => `<button class="sw ${c.skin == i ? 'on' : ''}" data-v="${i}" style="background:${h}" aria-label="${i + 1}"></button>`).join('')}</div>`}
      <label class="cap muted">${t('اللباس', 'Outfit')}</label>${seg('outfit', C.OUTFITS)}
      <label class="cap muted">${t('إكسسوار', 'Accessory')} ${o.gems ? `<span class="tag">${icon('gem', 12)} ${t('بعضها بالجواهر', 'some cost gems')}</span>` : ''}</label>${seg('accessory', C.ACCESSORIES)}
      <label class="cap muted">${t('الحضور', 'Presence')}</label><div class="cz-row" data-k="mode">${[['full', 'كامل', 'Full'], ['quiet', 'هادئ: تعابير بلا كلام', 'Quiet: faces, no talk'], ['hidden', 'مخفي', 'Hidden']].map(([v, a, e]) => `<button class="chip ${(EM.state.compMode || 'full') === v ? 'on' : ''}" data-v="${v}">${t(a, e)}</button>`).join('')}</div>
    </div>`;
  }
  function bindCustomiser(root, onChange) {
    root.querySelectorAll('.cz-row').forEach((r) => r.querySelectorAll('button').forEach((b) => b.addEventListener('click', () => {
      const k = r.dataset.k; let v = b.dataset.v; if (k === 'hue' || k === 'skin') v = Number(v);
      if (k === 'mode') EM.state.compMode = v; else EM.state.comp[k] = v; EM.save(); r.querySelectorAll('button').forEach((x) => x.classList.toggle('on', x === b)); EM.feedback('tap'); onChange && onChange(k);
    })));
  }
  EM.ui.customiser = customiser; EM.ui.bindCustomiser = bindCustomiser;

  /* ---------- profile ---------- */
  EM.screen('profile', { title: 'إنشاء الملف', group: 'entry',
    render: () => `${S()}${ui.top({ title: t('ملفك', 'Your profile'), sub: t('يُحفظ على هذا الجهاز', 'Saved on this device') })}
      <div class="body"><div class="pf-hero"><div class="pf-comp"></div></div>
      <label class="fld"><span class="cap muted">${t('اسمك', 'Your name')}</span><input class="inp" value="${EM.data.students[EM.state.stage].name()}" maxlength="20" aria-label="${EM.t('اسمك', 'Your name')}"></label>
      ${customiser()}
      <label class="cap muted" style="display:block;margin-top:14px">${t('إيقاعك', 'Your pace')}</label>
      <div class="pace-pick">${[['steady', 'هادئ', 'Steady', '10 د/يوم', '10 min/day'], ['std', 'عادي', 'Standard', '20 د/يوم', '20 min/day'], ['sprint', 'مكثّف', 'Sprint', '35 د/يوم', '35 min/day']]
        .map(([k, a, e, d1, d2], i) => `<button class="card pace-b ${i === 1 ? 'on' : ''}"><b>${t(a, e)}</b><span class="cap muted">${t(d1, d2)}</span></button>`).join('')}</div>
      <p class="cap muted">${t('الإيقاع يغيّر طول الخطة لا صعوبة الرياضيات.', 'Pace changes the plan’s length, not the maths difficulty.')}</p></div>
      <div class="foot col" style="gap:8px">${btn(t('لننطلق', 'Let’s go'), { block: true, attrs: 'data-go="home" data-how="fade"' })}${btn(t('ادخل كضيف', 'Continue as guest'), { kind: 'ghost', block: true, attrs: 'data-go="guest"' })}</div>`,
    mount(el) {
      const host = el.querySelector('.pf-comp'); let c = EM.companion.mount(host, { size: 132, bubble: true, always: true });
      bindCustomiser(el, (k) => { if (k === 'kind') { EM.replace('profile', {}, 'none'); return; } c.set('wave', true); });
      const ps = el.querySelectorAll('.pace-b'); ps.forEach((p) => p.addEventListener('click', () => { ps.forEach((x) => x.classList.toggle('on', x === p)); EM.feedback('tap'); }));
      return () => c.destroy(); } });

  /* ---------- guest ---------- */
  EM.screen('guest', { title: 'دخول ضيف', group: 'entry',
    render: () => `${S()}${ui.top({ title: '' })}<div class="body"><div class="guest-ic">${icon('user', 40)}</div><h1 class="d2">${t('جرّب بلا ملف', 'Try it without a profile')}</h1>
      <ul class="ticks b1">${[['تبدأ فورًا بأول محطة.', 'Start the first station right away.'], ['تقدمك يبقى على هذا الجهاز فقط.', 'Progress stays on this device only.'], ['تحوّله إلى ملف متى شئت، دون أن تخسر شيئًا.', 'Turn it into a profile any time, losing nothing.']].map(([a, e]) => `<li>${icon('check', 18)}<span>${t(a, e)}</span></li>`).join('')}</ul></div>
      <div class="foot">${btn(t('ابدأ كضيف', 'Start as guest'), { block: true, attrs: 'data-go="home" data-how="fade"' })}</div>` });

  /* ---------- FUTURE accounts journey (not built; nothing is claimed) ---------- */
  EM.screen('accounts-future', { title: 'الحسابات (مستقبلي)', group: 'entry',
    render: () => `${S()}${ui.top({ title: t('الحسابات · تصوّر مستقبلي', 'Accounts · future concept') })}<div class="body">
      <div class="banner">${icon('info', 18)}<span>${t('هذه الرحلة غير مفعّلة. التطبيق اليوم يعمل على الجهاز فقط، بلا خادم ولا مزامنة.', 'Not active. Today the app works on-device only, with no server and no sync.')}</span></div>
      <ol class="future">${[['cloud', 'تسجيل الدخول', 'Sign in', 'حين يتوفر خادم: حساب لكل طالب، ودخول بالبريد أو برمز من المدرسة.', 'When a server exists: one account per student, email or a school code.'],
        ['swap', 'ربط الملف المحلي', 'Link the local profile', 'يُرفع تقدمك المحلي إلى الحساب مرة واحدة، بموافقتك، ولا يُحذف شيء من الجهاز.', 'Your local progress is uploaded once, with consent; nothing is deleted on the device.'],
        ['shield', 'الخصوصية والأهل', 'Privacy & parents', 'لمن هم دون 18: موافقة وليّ الأمر، وبيانات قليلة، وحذف كامل عند الطلب.', 'Under 18: guardian consent, minimal data, full deletion on request.'],
        ['refresh', 'المزامنة', 'Sync', 'يعمل دون اتصال أولًا، ويزامن عند توفر الشبكة.', 'Offline-first, syncs when online.']]
        .map(([ic, a, e, d1, d2]) => `<li class="card"><span class="oc-ic">${icon(ic, 20)}</span><div><b class="h2">${t(a, e)}</b><p class="b2 muted" style="margin:2px 0 0">${t(d1, d2)}</p></div></li>`).join('')}</ol></div>
      <div class="foot">${btn(t('رجوع', 'Back'), { kind: 'quiet', block: true, attrs: 'data-back' })}</div>` });

  /* ---------- companion lab: compare the three models ---------- */
  EM.screen('companion-lab', { title: 'مختبر الرفيق', group: 'lab',
    render: () => `${S()}${ui.top({ title: t('مختبر الرفيق', 'Companion lab'), sub: t('ثلاثة نماذج، رِغ واحد', 'Three models, one rig') })}<div class="body">
      <div class="lab3">${[['2d', '2D معبّر', 'Expressive 2D'], ['3d', '3D مُنمّط', 'Stylised 3D'], ['live', 'متحرك (حالات)', 'Animated (states)']].map(([k, a, e]) => `<div class="lab-cell"><div class="lab-c" data-style="${k}"></div><span class="cap"><b>${t(a, e)}</b></span></div>`).join('')}</div>
      <div class="cz-row moods">${EM.companion.MOODS.map((m) => `<button class="chip" data-m="${m}">${t({ idle: 'هادئ', think: 'يفكر', correct: 'صواب', wrong: 'خطأ', streak: 'سلسلة', sleep: 'نائم', wave: 'يحيّي', hint: 'تلميح' }[m], m)}</button>`).join('')}</div>
      <p class="cap muted">${t('في «المتحرك»: حرّك المؤشر فتتبعه العينان، انقر عليه، أو اتركه 20 ثانية فينعس.', 'In “Animated”: move the pointer and the eyes follow, tap it, or leave it 20 s and it dozes.')}</p>
      ${customiser({ gems: true })}</div>`,
    mount(el) {
      const cells = [...el.querySelectorAll('.lab-c')]; let mood = 'idle';
      const draw = (hop) => cells.forEach((h) => { const s = h.dataset.style; h.innerHTML = `<div class="comp-art deco" aria-hidden="true">${EM.companion.svg({ mood, style: s })}</div>`;
        if (s === 'live') { h.classList.add('force-live'); const r = h.querySelector('.rig'); r.style.transformOrigin = '100px 220px'; r.style.transformBox = 'view-box';
          if (hop) EM.anim(r, [{ transform: 'none' }, { transform: 'translateY(-10px) scale(.97,1.03)' }, { transform: 'scale(1.03,.97)' }, { transform: 'none' }], { duration: 560, easing: 'cubic-bezier(.3,1.5,.5,1)' }); } });
      draw();
      const live = () => el.querySelector('.lab-c[data-style="live"]');
      const gaze = (ev) => { const h = live(); if (!h) return; const b = h.getBoundingClientRect(); const dx = ev.clientX - (b.left + b.width / 2), dy = ev.clientY - (b.top + b.height * .4), d = Math.hypot(dx, dy) || 1, k = Math.min(3.2, d / 40);
        h.querySelectorAll('.pupil').forEach((g) => g.setAttribute('transform', `translate(${(dx / d * k).toFixed(1)} ${(dy / d * k).toFixed(1)})`)); };
      const vp = document.getElementById('viewport'); vp.addEventListener('pointermove', gaze);
      const bl = setInterval(() => el.querySelectorAll('.eye').forEach((g) => { g.style.transformBox = 'fill-box'; g.style.transformOrigin = 'center'; EM.anim(g, [{ transform: 'scaleY(1)' }, { transform: 'scaleY(.1)' }, { transform: 'scaleY(1)' }], { duration: 160 }); }), 3200);
      el.querySelectorAll('[data-m]').forEach((b) => b.addEventListener('click', () => { mood = b.dataset.m; draw(true); el.querySelectorAll('[data-m]').forEach((x) => x.classList.toggle('on', x === b)); }));
      bindCustomiser(el, (k) => { if (k === 'kind') { EM.replace('companion-lab', {}, 'none'); return; } draw(true); });
      return () => { clearInterval(bl); vp.removeEventListener('pointermove', gaze); }; } });

  const css = document.createElement('style');
  css.textContent = `
  .foot{flex:none;padding:10px 18px 26px}
  .acc-link{display:block;width:100%;min-height:48px;text-align:center;text-decoration:underline;text-underline-offset:3px}
  .splash{position:absolute;inset:0;display:flex;flex-direction:column}.sp-c{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:14px}.sp-f{text-align:center;padding-bottom:36px}
  .wordmark{font:700 34px/1 "Inter";letter-spacing:.02em;direction:ltr;display:flex;align-items:baseline}.wordmark span{color:var(--pri);font-size:42px;margin:0 1px}
  .logo .draw{stroke-dasharray:1;stroke-dashoffset:1;animation:em-draw 1.1s .15s cubic-bezier(.6,.1,.2,1) forwards}.logo .d2{animation-delay:.5s}
  .logo .tw{animation:em-tw .6s both}@keyframes em-draw{to{stroke-dashoffset:0}}@keyframes em-tw{from{opacity:0;transform:scale(0);transform-box:fill-box;transform-origin:center}to{opacity:1}}
  .wel{display:flex;flex-direction:column;padding:0 0 10px}.wel-top{display:flex;justify-content:center;padding:44px 0 6px}.wel-comp .comp-bubble{bottom:auto;top:-30px;inset-inline-start:62%}
  .wel-cards{display:flex;overflow-x:auto;scroll-snap-type:x mandatory;gap:0;scrollbar-width:none;flex:none}.wel-cards::-webkit-scrollbar{display:none}
  .wel-card{flex:0 0 calc(100% - 36px);margin:14px 18px 8px;scroll-snap-align:center}.wel-card h2{margin:10px 0 6px}.wel-ic{width:48px;height:48px;display:grid;place-items:center;border-radius:14px;background:var(--hl-2);color:var(--pri)}
  .dots{display:flex;justify-content:center;gap:6px;margin-top:6px}.dots i{width:8px;height:8px;border-radius:4px;background:var(--line);transition:width .25s}.dots i.on{width:22px;background:var(--pri)}
  .stage-card,.opt-card{text-align:start;width:100%;display:block}.stage-card.on,.opt-card.on,.pace-b.on{outline:2.5px solid var(--pri);outline-offset:2px}
  .opt-card{display:flex;gap:12px;align-items:flex-start}.oc-ic{width:40px;height:40px;flex:none;display:grid;place-items:center;border-radius:12px;background:var(--hl-2);color:var(--pri)}
  .tag{display:inline-flex;align-items:center;gap:3px;font-size:calc(var(--fs)*11px);font-weight:700;padding:2px 8px;border-radius:8px;background:var(--hl);color:#1D2742;vertical-align:middle}body[data-theme="dark"] .tag,body[data-theme="dark"] .banner,body[data-theme="dark"][data-dir="A"] .tab{color:var(--ink)}
  .pf-hero{display:flex;justify-content:center;padding:26px 0 4px}.fld{display:block;margin:6px 0 12px}.inp{width:100%;min-height:52px;border-radius:14px;border:1.5px solid var(--line);background:var(--paper);color:var(--ink);font:600 calc(var(--fs)*17px) var(--font-body);padding:0 14px}
  .cz label{display:block;margin:12px 0 6px}.cz-row{display:flex;flex-wrap:wrap;gap:6px}.cz-row .chip{cursor:pointer}.sw{width:40px;height:40px;border-radius:50%;box-shadow:inset 0 0 0 2px rgba(0,0,0,.08)}.sw.on{outline:3px solid var(--pri);outline-offset:2px}
  .pace-pick{display:flex;gap:8px}.pace-b{flex:1;display:flex;flex-direction:column;align-items:center;gap:2px;padding:12px 6px !important;min-height:64px}
  .guest-ic{width:76px;height:76px;border-radius:24px;display:grid;place-items:center;background:var(--hl-2);color:var(--pri);margin:22px 0 14px}
  .ticks{list-style:none;padding:0;display:flex;flex-direction:column;gap:12px}.ticks li{display:flex;gap:10px;align-items:flex-start}.ticks .ic{color:var(--ok);margin-top:3px}
  .banner{display:flex;gap:10px;align-items:flex-start;padding:12px 14px;border-radius:14px;background:var(--hl);color:#1D2742;font-weight:600;font-size:calc(var(--fs)*13.5px);margin-bottom:14px}
  .future{list-style:none;padding:0;display:flex;flex-direction:column;gap:10px}.future li{display:flex;gap:12px}
  .lab3{display:grid;grid-template-columns:repeat(3,1fr);gap:6px;margin:6px 0 12px}.lab-c{width:100%}.lab-cell{display:flex;flex-direction:column;align-items:center;gap:4px;text-align:center}.moods{margin-bottom:8px}
  .lab-c.force-live .comp .breath{animation:em-breath 3.2s ease-in-out infinite;transform-origin:100px 220px;transform-box:view-box}
  body.fs-large .lab3{grid-template-columns:1fr 1fr}`;
  document.head.appendChild(css);
})();
