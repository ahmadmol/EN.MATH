/* Profile: SCR-PRF-01 my profile (companion room), 02 change companion, 03 settings, 04 privacy & data, 05 switch profile, 06 help & FAQ */
(function () {
  const { t, AR, M, frame, btn, chip, companion, ico, icoFill, register } = K;
  const S = (n) => `var(--s${String(n).replace('.', '_')})`;

  document.head.insertAdjacentHTML('beforeend', `<style id="prf-css">
  .prf-av { position: relative; display: block; overflow: hidden; border-radius: 50%; flex: none; background: var(--primaryContainer); }
  .prf-av img { position: absolute; left: 50%; top: -6%; transform: translateX(-50%); width: auto; max-width: none; }
  .prf-room { position: relative; height: 262px; border-radius: 28px; overflow: hidden; background: var(--surfaceContainer); }
  .prf-room svg.bg { position: absolute; inset: 0; }
  .prf-group { background: var(--surfaceContainer); border-radius: 20px; overflow: hidden; }
  .prf-row { display: flex; align-items: center; gap: 14px; min-height: 64px; padding: 10px 16px; }
  .prf-row + .prf-row { border-top: 1px solid var(--outlineVariant); }
  .prf-row .prf-ic { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; flex: none; background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .prf-row .prf-ic svg { width: 22px; height: 22px; }
  .prf-row > svg, .prf-note > svg, .prf-meta > svg { flex: none; }
  .prf-sec { font-family: var(--font-display); font-weight: 600; font-size: ${S(14)}; color: var(--onSurfaceVariant); margin: 20px 4px 8px; }
  .prf-stat { flex: 1; min-width: 0; border-radius: 18px; padding: 12px 12px; background: var(--surfaceContainer); }
  .prf-meta { display: inline-flex; align-items: center; gap: 4px; font-size: ${S(13)}; font-weight: 600; }
  .prf-meta svg { width: 16px; height: 16px; }
  .prf-seg { display: flex; gap: 4px; padding: 4px; border-radius: 16px; background: var(--surfaceContainerHigh); }
  .prf-seg > span { flex: 1; min-height: 44px; border-radius: 12px; display: grid; place-items: center; font-weight: 600; font-size: ${S(14)}; color: var(--onSurfaceVariant); padding: 0 6px; text-align: center; }
  .prf-seg > span.on { background: var(--surface); color: var(--onSurface); box-shadow: var(--elev-card); }
  .prf-font { flex: 1; min-width: 0; border-radius: 16px; padding: 12px; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); }
  .prf-font.on { box-shadow: inset 0 0 0 2.5px var(--primary); background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .prf-day { width: 40px; height: 40px; border-radius: 20px; display: grid; place-items: center; font-weight: 600; font-size: ${S(14)}; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); flex: none; }
  .prf-day.on { background: var(--primary); color: var(--onPrimary); box-shadow: none; }
  .prf-item { border-radius: 18px; padding: 12px 8px 10px; text-align: center; background: var(--surfaceContainer); position: relative; }
  .prf-item.on { box-shadow: inset 0 0 0 2.5px var(--primary); background: var(--primaryContainer); }
  .prf-item .art { width: 52px; height: 52px; border-radius: 16px; margin: 0 auto; display: grid; place-items: center; background: var(--surface); }
  .prf-item .art svg { width: 28px; height: 28px; }
  .prf-faq { padding: 14px 16px; }
  .prf-faq + .prf-faq { border-top: 1px solid var(--outlineVariant); }
  .prf-x { display: flex; gap: 10px; align-items: flex-start; padding: 6px 0; }
  .prf-x > span:first-child { width: 22px; height: 22px; border-radius: 11px; flex: none; display: grid; place-items: center; margin-top: 1px; }
  .prf-x svg { width: 14px; height: 14px; }
  mark.prf-hl { background: color-mix(in srgb, var(--tertiary) 45%, transparent); color: inherit; border-radius: 4px; padding: 0 2px; }
  body.fs-large .prf-room { height: 200px; }
  body.fs-large .prf-grid { grid-template-columns: repeat(2, 1fr) !important; }
  </style>`);

  /* ---------- shared bits ---------- */
  const av = (name, size = 48, bg = '') => `<span class="prf-av" style="width:${size}px;height:${size}px;${bg ? 'background:' + bg : ''}">${companion(name, '', Math.round(size * 2))}</span>`;
  const guestAv = (size = 48) => `<span class="prf-av" style="width:${size}px;height:${size}px;background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant);display:grid;place-items:center">${ico('user', Math.round(size * 0.5))}</span>`;
  const back = () => `<span class="iconbtn">${ico(AR ? 'chevR' : 'chevL')}</span>`;
  const top = (title, trail = '') => `<div class="topbar">${back()}<div class="tb-title">${title}</div>${trail}</div>`;
  const chev = () => `<span class="muted" style="display:grid;flex:none">${ico(AR ? 'chevL' : 'chevR', 20)}</span>`;
  const row = ({ icon, title, sub = '', trail = '', tone = '', chevron = true }) => `<div class="prf-row">
      ${icon ? `<span class="prf-ic" style="${tone}">${icon === 'TXT' ? `<span style="font-family:var(--font-display);font-weight:700;font-size:var(--s16)">${t('أب', 'Aa')}</span>` : ico(icon)}</span>` : ''}
      <div class="grow"><div class="t-label-l">${title}</div>${sub ? `<div class="t-label muted" style="margin-top:3px;line-height:1.4">${sub}</div>` : ''}</div>
      ${trail}${chevron ? chev() : ''}</div>`;
  const sw = (on) => `<span class="switch ${on ? 'on' : ''}"></span>`;
  const note = (icon, text, color = 'var(--onSurfaceVariant)', style = '') => `<div class="row prf-note" style="gap:10px;align-items:flex-start;color:${color};${style}">${ico(icon, 20)}<span class="t-label" style="line-height:1.5">${text}</span></div>`;
  const dock = (inner) => `<div style="padding:12px 20px 18px;background:var(--surface);border-top:1px solid var(--outlineVariant);position:relative;z-index:3">${inner}</div>`;

  /* ---------- the companion's room (pure token colours) ---------- */
  const room = (who, pose = 'greeting', extra = '') => {
    const W = 353, H = 262, floor = 196;
    return `<div class="prf-room">
      <svg class="bg" width="${W}" height="${H}">
        <rect x="0" y="${floor}" width="${W}" height="${H - floor}" fill="var(--surfaceContainerHigh)"/>
        <line x1="0" y1="${floor}" x2="${W}" y2="${floor}" stroke="var(--outlineVariant)" stroke-width="2"/>
        ${Array.from({ length: 7 }, (_, i) => `<line x1="${i * 60 - 20}" y1="${H}" x2="${i * 60 + 10}" y2="${floor}" stroke="var(--outlineVariant)" stroke-width="1.5"/>`).join('')}
        <g transform="translate(${AR ? 30 : W - 130} 28)">
          <rect width="100" height="84" rx="10" fill="var(--primaryContainer)" stroke="var(--outline)" stroke-width="3"/>
          <line x1="50" y1="0" x2="50" y2="84" stroke="var(--outline)" stroke-width="3"/><line x1="0" y1="42" x2="100" y2="42" stroke="var(--outline)" stroke-width="3"/>
          <circle cx="76" cy="22" r="10" fill="var(--tertiary)"/>
          <path d="M8 74 q12 -14 24 -4 q10 -12 22 0" fill="none" stroke="var(--primary)" stroke-width="2.5" opacity=".5"/>
        </g>
        <g transform="translate(${AR ? W - 112 : 12} 66)">
          <rect x="0" y="44" width="100" height="6" rx="3" fill="var(--outline)"/>
          <rect x="6" y="14" width="12" height="30" rx="2" fill="var(--primary)"/><rect x="20" y="8" width="10" height="36" rx="2" fill="var(--secondary)"/>
          <rect x="32" y="18" width="14" height="26" rx="2" fill="var(--gem)"/><rect x="48" y="12" width="9" height="32" rx="2" fill="var(--hint)"/>
          <path d="M66 44 l12 -26 12 26z" fill="none" stroke="var(--secondary)" stroke-width="3" stroke-linejoin="round"/>
          <rect x="0" y="96" width="100" height="6" rx="3" fill="var(--outline)"/>
          <rect x="8" y="64" width="40" height="32" rx="4" fill="var(--surface)" stroke="var(--outline)" stroke-width="2"/>
          <text x="28" y="86" text-anchor="middle" font-family="STIX Text" font-style="italic" font-size="17" fill="var(--mathInk)">π</text>
          <circle cx="76" cy="84" r="12" fill="var(--tertiary)"/><rect x="72" y="72" width="8" height="6" rx="2" fill="var(--secondary)"/>
        </g>
        <g transform="translate(${AR ? 34 : W - 84} ${floor - 58})">
          <path d="M8 44 h34 l-5 28 h-24z" fill="var(--secondary)"/>
          <path d="M25 44 C 10 30, 4 14, 14 4 C 22 16, 26 28, 25 44 M25 44 C 32 26, 42 16, 50 14 C 48 28, 38 40, 25 44" fill="var(--correct)" opacity=".85"/>
        </g>
        <ellipse cx="${W / 2}" cy="${floor + 40}" rx="104" ry="20" fill="var(--primaryContainer)" opacity=".9"/>
      </svg>
      <div style="position:absolute;left:0;right:0;bottom:12px;display:flex;justify-content:center">${companion(who, pose, 226)}</div>
      ${extra}
    </div>`;
  };
  const profileBody = ({ who = 'lama', name, stage, since, streak, gems, mastered, guest = false }) => `
    ${guest ? `<div class="card" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:center;padding:12px 14px;margin-bottom:12px">
      <span style="flex:none;display:grid">${ico('pencil', 22)}</span>
      <div class="grow"><div class="t-label-l">${t('أنت تدرس كزائر', "You're studying as a guest")}</div><div class="t-label" style="margin-top:2px;opacity:.9;line-height:1.4">${t('تقدّمك محفوظ. سمِّ ملفك ليسهل العثور عليه وتصديره.', 'Your progress is saved. Name it to find and export it easily.')}</div></div>
      ${btn(t('سمِّه', 'Name it'), 'primary').replace('class="btn primary', 'style="height:48px;min-height:48px;font-size:var(--s14);padding:0 16px;background:var(--secondary);color:#fff" class="btn primary')}</div>` : ''}
    <div class="fs-hide">${room(who, 'greeting', `<span class="chip" style="position:absolute;top:14px;inset-inline-start:14px;height:40px;padding:0 14px;background:var(--surface);box-shadow:var(--elev-float);color:var(--primary);font-weight:600">${ico('sparkle', 18)}${t('زيّن الغرفة', 'Decorate')}</span>`)}</div>
    <div class="row between fs-wrap" style="margin-top:14px;gap:10px">
      <div class="row" style="gap:12px">${guest ? guestAv(52) : av(who, 52)}<div><div class="t-headline" style="font-size:${S(24)};line-height:1.2">${name}</div><div class="t-label muted" style="margin-top:2px">${stage} · ${since}</div></div></div>
      <span class="iconbtn tonal" style="width:48px;height:48px">${ico('pencil', 20)}</span>
    </div>
    <div class="row fs-col" style="gap:8px;margin-top:14px;align-items:stretch">
      ${[['flame', streak, t('أيام السلسلة', 'day streak'), 'var(--streak)'], ['gem', gems, t('جوهرة', 'gems'), 'var(--gem)'], ['star', mastered, t('ثابتة فأعلى', 'proficient or better'), 'var(--xp)']].map(([i, v, l, c]) => `<div class="prf-stat"><div class="row" style="gap:6px;color:${c}">${icoFill(i, 20)}<span class="num" style="font-size:${S(20)};font-weight:700">${v}</span></div><div class="t-label muted" style="margin-top:2px">${l}</div></div>`).join('')}
    </div>
    <div class="prf-group" style="margin-top:14px">
      ${row({ icon: 'user', title: t('رفيقك', 'Your companion'), sub: guest ? t('معاذ', 'Muadh') : who === 'waseem' ? t('وسيم · غيّره متى شئت', 'Waseem · change anytime') : t('لمى · غيّره متى شئت', 'Lama · change anytime') })}
      ${row({ icon: 'gear', title: t('الإعدادات', 'Settings'), sub: t('اللغة، المظهر، الصوت، التذكير', 'Language, theme, sound, reminder') })}
      ${row({ icon: 'shield', title: t('الخصوصية والبيانات', 'Privacy & data'), sub: t('تصدير ملفك أو حذفه', 'Export or delete your profile') })}
      ${row({ icon: 'swap', title: t('تبديل الملف', 'Switch profile'), sub: t('3 ملفات على هذا الجهاز', '3 profiles on this device') })}
      ${row({ icon: 'help', title: t('المساعدة والأسئلة الشائعة', 'Help & FAQ') })}
    </div>`;
  const nour = { who: 'lama', name: t('نور', 'Nour'), stage: t('الصف التاسع', 'Grade 9'), since: t('منذ 3 كانون الأول', 'since 3 Dec'), streak: 5, gems: 120, mastered: 3 };
  const sami = { who: 'waseem', name: t('سامي', 'Sami'), stage: t('البكالوريا العلمية', 'Scientific Bac'), since: t('منذ 15 أيلول', 'since 15 Sep'), streak: 3, gems: 85, mastered: 5 };
  const profTop = () => `<div class="topbar" style="padding-block:0;padding-inline:20px 8px"><div class="tb-title" style="font-size:${S(22)}">${t('ملفي', 'Me')}</div><span class="iconbtn">${ico('gear')}</span></div>`;

  /* decorate sheet: gems only buy looks (R-PRD-06) */
  const ITEMS = [['book', t('مكتبة صغيرة', 'Bookshelf'), 'own', 'var(--primary)'], ['star', t('أضواء نجوم', 'Star lights'), 60, 'var(--tertiary)'], ['globe', t('مجسّم الأرض', 'Globe'), 90, 'var(--gem)'],
    ['bulb', t('مصباح مكتب', 'Desk lamp'), 40, 'var(--secondary)'], ['trophy', t('رفّ الكؤوس', 'Trophy shelf'), 'badge', 'var(--xp)'], ['puzzle', t('سجادة هندسية', 'Geometry rug'), 120, 'var(--hint)']];
  const decorate = () => `<div class="scrim"></div><div class="sheet" style="padding-bottom:20px">
    <div class="row between"><div class="t-title-l">${t('زيّن غرفة لمى', "Decorate Lama's room")}</div><span class="pill" style="color:var(--gem)">${icoFill('gem', 18)}<span class="num">120</span></span></div>
    <div class="row fs-wrap" style="gap:8px;margin-top:12px">${chip(t('الكل', 'All'), 'sel')}${chip(t('أثاث', 'Furniture'))}${chip(t('جدران', 'Walls'))}${chip(t('ملابس لمى', "Lama's outfits"))}</div>
    <div class="prf-grid" style="display:grid;grid-template-columns:repeat(3,1fr);gap:10px;margin-top:14px">
      ${ITEMS.map(([i, n, p, c], k) => `<div class="prf-item ${k === 1 ? 'on' : ''}">
        <div class="art" style="color:${c}">${i === 'star' || i === 'trophy' ? icoFill(i, 28) : ico(i, 28)}</div>
        <div class="t-label" style="font-weight:600;margin-top:8px;line-height:1.3">${n}</div>
        <div class="prf-meta" style="margin-top:6px;justify-content:center;${p === 'own' ? 'color:var(--correct)' : p === 'badge' ? 'color:var(--onSurfaceVariant)' : 'color:var(--gem)'}">${p === 'own' ? `${ico('check')}${t('في غرفتك', 'In your room')}` : p === 'badge' ? `${ico('lock')}${t('بإتقان وحدة', 'Master a unit')}` : `${icoFill('gem')}<span class="num">${p}</span>`}</div>
      </div>`).join('')}
    </div>
    ${note('info', t('الجواهر للتخصيص فقط، ولا تشتري دروسًا أو تلميحات.', 'Gems only buy looks. Never lessons or hints.'), 'var(--onSurfaceVariant)', 'margin-top:14px')}
    <div style="margin-top:14px">${btn(`${t('اشترِ أضواء النجوم', 'Buy star lights')} · <span class="num">60</span>`, 'primary block', 'gem')}</div>
    <div class="t-label muted" style="text-align:center;margin-top:8px">${t('يبقى لديك 60 جوهرة', "You'll have 60 gems left")}</div>
  </div>`;

  register('SCR-PRF-01', {
    stage: 'g9', group: 'profile', title: 'My profile · companion room', variants: ['en', 'fs2'],
    states: {
      default: () => frame(profileBody(nour), { top: profTop(), nav: 'me' }),
      guest: () => frame(profileBody({ who: 'muadh', name: t('زائر', 'Guest'), stage: t('الصف التاسع', 'Grade 9'), since: t('منذ 3 أيام', 'for 3 days'), streak: 2, gems: 35, mastered: 0, guest: true }), { top: profTop(), nav: 'me' }),
      'decorate-sheet': () => frame(profileBody(nour), { top: profTop(), nav: 'me', overlay: decorate() }),
    },
  });

  /* ================= SCR-PRF-02 Change companion ================= */
  const COMPS = [['lama', t('لمى', 'Lama')], ['muadh', t('معاذ', 'Muadh')], ['waseem', t('وسيم', 'Waseem')]];
  const POSES = [['greeting', t('يحيّيك', 'Greets')], ['thinking', t('يفكّر معك', 'Thinks')], ['encouragement', t('يشجّعك', 'Cheers')], ['celebration', t('يحتفل', 'Celebrates')]];
  const changeBody = (sel) => {
    const nm = COMPS.find((c) => c[0] === sel)[1];
    return `
    <div class="card hero" style="position:relative;overflow:hidden;height:300px;padding:16px;background:var(--primaryContainer);color:var(--onPrimaryContainer)">
      <div class="grid-paper" style="position:absolute;inset:0;opacity:.5"></div>
      <svg width="353" height="300" style="position:absolute;inset:0"><ellipse cx="176" cy="276" rx="110" ry="18" fill="var(--primary)" opacity=".16"/></svg>
      <div style="position:absolute;left:0;right:0;bottom:16px;display:flex;justify-content:center">${companion(sel, 'greeting', 262)}</div>
      <div style="position:relative"><div class="t-title-l">${nm}</div>
        ${sel === 'lama' ? `<span class="chip" style="margin-top:6px;background:var(--surface);color:var(--primary)">${icoFill('check', 14)}${t('رفيقك الحالي', 'Current companion')}</span>` : `<span class="chip" style="margin-top:6px;background:var(--surface)">${t('معاينة', 'Preview')}</span>`}</div>
    </div>
    <div class="t-label-l" style="margin-top:16px">${t('هكذا يرافقك', 'How they join you')}</div>
    <div class="row fs-wrap" style="gap:8px;margin-top:8px">${POSES.map(([p, l]) => `<div style="flex:1;min-width:0;text-align:center"><div class="fs-hide" style="height:76px;border-radius:16px;background:var(--surfaceContainer);overflow:hidden;display:flex;justify-content:center;align-items:flex-end">${companion(sel, p, 84, 'margin-bottom:-12px')}</div><div class="t-label muted" style="margin-top:4px">${l}</div></div>`).join('')}</div>
    <div class="t-label-l" style="margin-top:16px">${t('اختر رفيقًا', 'Choose a companion')}</div>
    <div class="row" style="gap:10px;margin-top:8px">${COMPS.map(([id, n]) => `<div style="flex:1;min-width:0;display:flex;flex-direction:column;align-items:center;gap:6px;padding:10px 4px;border-radius:18px;${id === sel ? 'background:var(--primaryContainer);box-shadow:inset 0 0 0 2.5px var(--primary)' : 'background:var(--surface);box-shadow:inset 0 0 0 1.5px var(--outline)'}">${av(id, 56, id === sel ? 'var(--surface)' : '')}<span class="t-label-l">${n}</span></div>`).join('')}</div>`;
  };
  register('SCR-PRF-02', {
    stage: 'g9', group: 'profile', title: 'Change companion', variants: ['en', 'fs2'],
    states: {
      default: () => frame(changeBody('lama'), { top: top(t('رفيقك', 'Your companion')), bottom: dock(btn(t('هذا رفيقك الحالي', 'This is your companion'), 'primary block').replace('class="btn primary block', 'style="background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)" class="btn primary block')) }),
      changed: () => frame(changeBody('muadh'), { top: top(t('رفيقك', 'Your companion')), bottom: dock(`${note('info', t('لا يتغيّر تقدّمك، ولا رفيق أي ملف آخر.', "Your progress stays, and other profiles keep theirs."), 'var(--onSurfaceVariant)', 'margin-bottom:10px')}${btn(t('اجعل معاذ رفيقي', 'Make Muadh my companion'), 'primary block')}`) }),
      'save-failed': () => frame(changeBody('muadh'), {
        top: top(t('رفيقك', 'Your companion')), bottom: dock(btn(t('اجعل معاذ رفيقي', 'Make Muadh my companion'), 'primary block')),
        overlay: `<div class="toast" style="bottom:104px;background:var(--incorrectContainer);color:var(--onSurface);box-shadow:var(--elev-float);align-items:flex-start">
          <span style="color:var(--incorrect);display:grid;flex:none">${ico('info', 22)}</span>
          <div class="grow"><div class="t-label-l">${t('تعذّر الحفظ', "Couldn't save")}</div><div class="t-label" style="margin-top:2px;line-height:1.4">${t('ما زالت لمى رفيقتك. لم يتغيّر شيء.', 'Lama is still your companion. Nothing changed.')}</div></div>
          ${btn(t('أعد المحاولة', 'Retry'), 'text').replace('class="btn text"', 'class="btn text" style="color:var(--incorrect);padding:0 8px"')}</div>`,
      }),
    },
  });

  /* ================= SCR-PRF-03 Settings (Bac profile) ================= */
  const settingsBody = () => `
    <div class="prf-sec" style="margin-top:4px">${t('اللغة والمظهر', 'Language & look')}</div>
    <div class="prf-group" style="padding:14px 16px">
      <div class="row" style="gap:10px"><span style="display:grid;color:var(--onSurfaceVariant)">${ico('globe', 20)}</span><span class="t-label-l">${t('لغة الواجهة', 'App language')}</span></div>
      <div class="prf-seg" style="margin-top:10px"><span class="${AR ? 'on' : ''}">العربية</span><span class="${AR ? '' : 'on'}">English</span></div>
      <div class="t-label muted" style="margin-top:6px">${t('الرموز الرياضية تبقى لاتينية في اللغتين.', 'Math symbols stay Latin in both languages.')}</div>
      <div class="row" style="gap:10px;margin-top:16px"><span style="display:grid;color:var(--onSurfaceVariant)">${ico('moon', 20)}</span><span class="t-label-l">${t('المظهر', 'Theme')}</span></div>
      <div class="prf-seg" style="margin-top:10px"><span class="on">${t('حسب الهاتف', 'System')}</span><span>${t('فاتح', 'Light')}</span><span>${t('داكن', 'Dark')}</span></div>
      <div class="row" style="gap:10px;margin-top:16px"><span style="display:grid;color:var(--onSurfaceVariant)">${ico('pencil', 20)}</span><span class="t-label-l">${t('خط العناوين', 'Heading font')}</span></div>
      <div class="row fs-col" style="gap:10px;margin-top:10px;align-items:stretch">
        <div class="prf-font on"><div style="font-family:'Readex Pro';font-weight:600;font-size:${S(20)}">${t('النهايات', 'Limits')} 2</div><div class="t-label" style="margin-top:2px;opacity:.85">${t('ريدكس · عصري', 'Readex · modern')}</div></div>
        <div class="prf-font"><div style="font-family:'Plex Arabic';font-weight:600;font-size:${S(20)}">${t('النهايات', 'Limits')} 2</div><div class="t-label muted" style="margin-top:2px">${t('بلكس · هادئ', 'Plex · calm')}</div></div>
      </div>
    </div>
    <div class="prf-group" style="margin-top:10px">${row({ icon: 'TXT', title: t('حجم النص', 'Text size'), sub: t('يتبع إعدادات هاتفك، حتى <span class="ltr">200%</span>', 'Follows your phone, up to 200%'), trail: `<span class="t-label muted num">100%</span>` })}</div>
    <div class="prf-sec">${t('الحركة والصوت', 'Motion & sound')}</div>
    <div class="prf-group">
      ${row({ icon: 'layers', title: t('تقليل الحركة', 'Reduce motion'), sub: t('يوقف الاحتفالات المتحركة وانتقالات الشاشات', 'Stops animated celebrations and screen transitions'), trail: sw(false), chevron: false })}
      ${row({ icon: 'sound', title: t('المؤثرات الصوتية', 'Sound effects'), sub: t('عند الإجابة وإنهاء المحطة', 'On answers and finished stations'), trail: sw(true), chevron: false })}
      ${row({ icon: 'bolt', title: t('الاهتزاز', 'Haptics'), sub: t('نقرة خفيفة عند التحقق', 'A light tap when you check'), trail: sw(true), chevron: false })}
    </div>
    <div class="prf-sec">${t('التذكير', 'Reminder')}</div>
    <div class="prf-group">
      ${row({ icon: 'bell', title: t('تذكير يومي بالدراسة', 'Daily study reminder'), sub: t('مرة واحدة في اليوم، ولا يصل إن درست قبله', "Once a day, skipped if you've already studied"), trail: sw(true), chevron: false })}
      ${row({ icon: 'clock', title: t('الوقت', 'Time'), trail: `<span class="t-label-l num" style="color:var(--primary)">${t('6:30 م', '6:30 PM')}</span>` })}
    </div>`;
  const timeSheet = () => `<div class="scrim"></div><div class="sheet">
    <div class="t-title-l">${t('متى نذكّرك؟', 'When should we remind you?')}</div>
    <div class="t-body muted" style="margin-top:2px">${t('اختر وقتًا تكون فيه عادةً متفرغًا.', "Pick a time you're usually free.")}</div>
    <div class="row" style="justify-content:center;gap:14px;margin-top:18px;direction:ltr">
      ${[['5', '6', '7'], ['15', '30', '45']].map((col) => `<div style="width:92px;border-radius:18px;background:var(--surfaceContainer);padding:6px 0;text-align:center">${col.map((v, i) => `<div class="num" style="height:48px;display:grid;place-items:center;font-size:${i === 1 ? S(30) : S(20)};${i === 1 ? 'color:var(--onPrimaryContainer);background:var(--primaryContainer);margin:0 6px;border-radius:12px' : 'color:var(--onSurfaceVariant)'}">${v}</div>`).join('')}</div>`).join('<span class="num" style="font-size:var(--s30)">:</span>')}
      <div class="prf-seg" style="flex-direction:column;width:72px"><span>${t('ص', 'AM')}</span><span class="on">${t('م', 'PM')}</span></div>
    </div>
    <div class="row fs-wrap" style="gap:8px;margin-top:18px;justify-content:center">${[[t('بعد المدرسة', 'After school'), t('4:00 م', '4:00 PM')], [t('مساءً', 'Evening'), t('6:30 م', '6:30 PM')], [t('قبل النوم', 'Before bed'), t('9:00 م', '9:00 PM')]].map(([a, b], i) => `<span class="chip ${i === 1 ? 'sel' : ''}" style="height:auto;min-height:48px;border-radius:14px;flex-direction:column;gap:0;justify-content:center;padding:6px 14px;text-align:center"><span style="font-weight:600">${a}</span><span class="num" style="font-size:var(--s12);opacity:.85">${b}</span></span>`).join('')}</div>
    <div class="row fs-col" style="gap:10px;margin-top:18px">${btn(t('إلغاء', 'Cancel'), 'outline')}${btn(t('احفظ الوقت', 'Save time'), 'primary grow')}</div>
  </div>`;
  register('SCR-PRF-03', {
    stage: 'bac', group: 'profile', title: 'Settings', variants: ['en', 'fs2'],
    states: {
      default: () => frame(settingsBody(), { top: top(t('الإعدادات', 'Settings')) }),
      'scrolled-reminder': () => frame(`<div style="margin-top:-440px">${settingsBody()}</div><div style="height:24px"></div>`, { top: top(t('الإعدادات', 'Settings')) }),
      'reminder-time': () => frame(settingsBody(), { top: top(t('الإعدادات', 'Settings')), overlay: timeSheet() }),
    },
  });

  /* ================= SCR-PRF-04 Privacy & data ================= */
  const privacyBody = () => `
    <div class="card hero" style="background:var(--correctContainer);display:flex;gap:14px;align-items:flex-start;margin-top:4px">
      <span style="width:48px;height:48px;border-radius:16px;flex:none;display:grid;place-items:center;background:var(--correct);color:var(--surface)">${icoFill('shield', 24)}</span>
      <div class="grow"><div class="t-title" style="color:var(--correct)">${t('بياناتك على جهازك فقط', 'Your data stays on your phone')}</div>
        <div class="t-body" style="margin-top:4px;line-height:1.5">${t('لا حساب على الإنترنت ولا إعلانات ولا تتبّع. لا يغادر هاتفك إلا ملف تصدّره أنت.', 'No online account, no ads, no tracking. Nothing leaves your phone except a file you export.')}</div></div>
    </div>
    <div class="prf-sec">${t('ما نحفظه في ملف «نور»', 'What we keep in “Nour”')}</div>
    <div class="prf-group" style="padding:6px 16px">
      ${[['chart', t('التقدّم والإتقان', 'Progress and mastery')], ['pencil', t('الإجابات والأخطاء للمراجعة', 'Answers and mistakes for review')], ['gem', t('الجواهر والسلسلة', 'Gems and streak')], ['clock', t('الخطة والتذكير', 'Plan and reminder')], ['user', t('الاسم والرفيق والإعدادات', 'Name, companion and settings')]].map(([i, l]) => `<div class="row" style="gap:12px;min-height:44px"><span style="display:grid;color:var(--onSurfaceVariant)">${ico(i, 20)}</span><span class="t-label-l" style="font-weight:500">${l}</span></div>`).join('')}
    </div>
    <div class="prf-sec">${t('التحكم في بياناتك', 'Your controls')}</div>
    <div class="prf-group">
      ${row({ icon: 'download', title: t('صدّر بياناتي', 'Export my data'), sub: t('ملف JSON مقروء تختار أين تحفظه', 'A readable JSON file, saved where you choose') })}
      ${row({ icon: 'trash', title: `<span style="color:var(--incorrect)">${t('احذف ملف «نور»', 'Delete “Nour”')}</span>`, sub: t('من هذا الجهاز نهائيًا', 'From this device, for good'), tone: 'background:var(--incorrectContainer);color:var(--incorrect)' })}
    </div>`;
  const delSheet = () => `<div class="scrim"></div><div class="sheet">
    <div class="row" style="gap:12px"><span style="width:44px;height:44px;border-radius:14px;flex:none;display:grid;place-items:center;background:var(--incorrectContainer);color:var(--incorrect)">${ico('trash', 22)}</span><div class="t-title-l">${t('حذف ملف «نور»؟', 'Delete “Nour”?')}</div></div>
    <div class="t-label-l" style="margin-top:14px">${t('يُحذف من هذا الجهاز نهائيًا:', 'Permanently removed from this device:')}</div>
    <div style="margin-top:4px">${[t('كل التقدّم والإتقان في المنهج', 'All curriculum progress and mastery'), t('كل الإجابات والأخطاء المحفوظة', 'Every saved answer and mistake'), t('الجواهر (120) والسلسلة (4 أيام) والغرفة', 'Gems (120), streak (4 days) and the room'), t('الخطة والتذكير والاسم والرفيق', 'Plan, reminder, name and companion')].map((l) => `<div class="prf-x"><span style="background:var(--incorrectContainer);color:var(--incorrect)">${icoFill('x', 14)}</span><span class="t-label" style="font-weight:500;line-height:1.45">${l}</span></div>`).join('')}</div>
    <div class="t-label-l" style="margin-top:10px">${t('لا يُحذف:', 'Not affected:')}</div>
    <div style="margin-top:4px">${[t('الملفات الأخرى على الجهاز (سامي، زائر)', 'Other profiles on this device (Sami, Guest)'), t('أي ملف صدّرته من قبل', 'Any file you exported before')].map((l) => `<div class="prf-x"><span style="background:var(--correctContainer);color:var(--correct)">${icoFill('check', 14)}</span><span class="t-label" style="font-weight:500;line-height:1.45">${l}</span></div>`).join('')}</div>
    <div class="card" style="margin-top:12px;padding:12px 14px;background:var(--incorrectContainer)">${note('info', `<b>${t('لا يمكن التراجع.', 'This cannot be undone.')}</b> ${t('لا نحتفظ بأي نسخة في مكان آخر.', 'We keep no copy anywhere else.')}`, 'var(--onSurface)')}</div>
    <div class="row fs-col" style="gap:10px;margin-top:14px">${btn(t('صدّر نسخة أولًا', 'Export a copy first'), 'tonal grow', 'download')}${btn(t('متابعة', 'Continue'), 'outline').replace('class="btn outline', 'style="color:var(--incorrect)" class="btn outline')}</div>
  </div>`;
  const delDialog = () => `<div class="scrim"></div><div class="dialog">
    <div class="t-title-l">${t('تأكيد أخير', 'One last check')}</div>
    <div class="t-body" style="margin-top:6px;line-height:1.5">${t('اكتب اسم الملف «نور» لحذفه وكل ما فيه من هذا الجهاز.', 'Type the profile name “Nour” to delete it and everything in it from this device.')}</div>
    <div class="field focus" style="margin-top:14px;font-size:${S(17)}"><span class="grow">${t('نور', 'Nour')}<span style="display:inline-block;width:2px;height:1.2em;background:var(--primary);vertical-align:middle"></span></span><span style="color:var(--correct);display:grid">${icoFill('check', 18)}</span></div>
    <div class="helper">${t('الاسم مطابق.', 'Name matches.')}</div>
    <div class="row fs-col" style="gap:10px;margin-top:18px">${btn(t('إلغاء', 'Cancel'), 'outline grow')}${btn(t('احذف نهائيًا', 'Delete for good'), 'danger grow', 'trash').replace('class="btn danger', 'style="color:var(--surface)" class="btn danger')}</div>
  </div>`;
  register('SCR-PRF-04', {
    stage: 'g9', group: 'profile', title: 'Privacy & data', variants: ['en', 'fs2'],
    states: {
      default: () => frame(privacyBody(), { top: top(t('الخصوصية والبيانات', 'Privacy & data')) }),
      exported: () => frame(privacyBody(), {
        top: top(t('الخصوصية والبيانات', 'Privacy & data')),
        overlay: `<div class="toast" style="bottom:28px;align-items:flex-start"><span style="color:var(--surface);display:grid;flex:none;margin-top:2px">${icoFill('check', 20)}</span>
          <div class="grow"><div class="t-label-l">${t('حُفظ الملف في «التنزيلات»', 'Saved to Downloads')}</div><div class="t-label" style="margin-top:3px;opacity:.85;direction:ltr;text-align:${AR ? 'right' : 'left'}">enmath-nour-2026-12-08.json · 48 KB</div></div>
          <span class="t-label-l" style="color:var(--primaryContainer);align-self:center;min-height:48px;display:grid;place-items:center;padding:0 4px">${t('مشاركة', 'Share')}</span></div>`,
      }),
      'delete-step-1': () => frame(privacyBody(), { top: top(t('الخصوصية والبيانات', 'Privacy & data')), overlay: delSheet() }),
      'delete-step-2': () => frame(privacyBody(), { top: top(t('الخصوصية والبيانات', 'Privacy & data')), overlay: delDialog() }),
    },
  });

  /* ================= SCR-PRF-05 Switch profile (from a Bac profile) ================= */
  const pRow = (avHtml, name, sub, cur) => `<div class="row" style="gap:14px;min-height:72px;padding:10px 14px;border-radius:18px;${cur ? 'background:var(--primaryContainer);color:var(--onPrimaryContainer)' : ''}">${avHtml}<div class="grow"><div class="t-label-l" style="font-size:${S(16)}">${name}</div><div class="t-label ${cur ? '' : 'muted'}" style="margin-top:3px;${cur ? 'opacity:.85' : ''}">${sub}</div></div>${cur ? `<span style="width:28px;height:28px;border-radius:14px;flex:none;display:grid;place-items:center;background:var(--primary);color:var(--onPrimary)">${icoFill('check', 16)}</span>` : chev()}</div>`;
  register('SCR-PRF-05', {
    stage: 'bac', group: 'profile', title: 'Switch profile', variants: ['en', 'fs2'],
    states: {
      sheet: () => frame(profileBody(sami), {
        top: profTop(), nav: 'me',
        overlay: `<div class="scrim"></div><div class="sheet">
          <div class="t-title-l">${t('من يدرس الآن؟', "Who's studying now?")}</div>
          <div class="stack" style="--gap:4px;margin-top:12px">
            ${pRow(av('waseem', 48, 'var(--surface)'), t('سامي', 'Sami'), t('البكالوريا العلمية · نشط الآن', 'Scientific Bac · active now'), true)}
            ${pRow(av('lama', 48, 'var(--surfaceContainerHigh)'), t('نور', 'Nour'), t('الصف التاسع · درست اليوم', 'Grade 9 · studied today'))}
            ${pRow(guestAv(48), t('زائر', 'Guest'), t('الصف التاسع · منذ 3 أيام', 'Grade 9 · 3 days ago'))}
            <div class="row" style="gap:14px;min-height:64px;padding:8px 14px;color:var(--primary)"><span style="width:48px;height:48px;border-radius:24px;flex:none;display:grid;place-items:center;border:2px dashed var(--outline)">${ico('plus', 22)}</span><span class="t-label-l">${t('أضف ملفًا', 'Add a profile')}</span></div>
          </div>
          ${note('shield', t('كل ملف مستقل: التقدّم والجواهر لا تنتقل بين الملفات.', "Each profile is separate: progress and gems don't move between them."), 'var(--onSurfaceVariant)', 'margin-top:8px')}
        </div>`,
      }),
      confirm: () => frame(profileBody(sami), {
        top: profTop(), nav: 'me',
        overlay: `<div class="scrim"></div><div class="dialog" style="text-align:center">
          <div style="display:flex;justify-content:center;align-items:center;gap:8px">${av('waseem', 56, 'var(--surfaceContainerHigh)')}<span class="muted">${ico(AR ? 'chevL' : 'chevR', 22)}</span>${av('lama', 56)}</div>
          <div class="t-title-l" style="margin-top:14px">${t('التبديل إلى «نور»؟', 'Switch to “Nour”?')}</div>
          <div class="t-body muted" style="margin-top:6px;line-height:1.5">${t('تقدّم سامي محفوظ كما هو. ستفتح الرئيسية على مسار نور في الصف التاسع.', "Sami's progress is saved as is. Home will open on Nour's Grade 9 path.")}</div>
          <div class="row fs-col" style="gap:10px;margin-top:18px">${btn(t('إلغاء', 'Cancel'), 'outline grow')}${btn(t('بدّل', 'Switch'), 'primary grow')}</div>
        </div>`,
      }),
    },
  });

  /* ================= SCR-PRF-06 Help & FAQ ================= */
  const FAQ = [
    [t('هل أخسر جواهر إذا أخطأت؟', 'Do I lose gems when I make a mistake?'), t('لا، أبدًا. الأخطاء والتلميحات لا تُنقص جواهرك. تكسب 10 جواهر عند إكمال درس و5 عند إكمال تدريب، بحدٍّ أقصى 40 في اليوم و120 في الأسبوع.', 'Never. Mistakes and hints cost no gems. You earn 10 for a lesson and 5 for a practice, up to 40 a day and 120 a week.')],
    [t('هل يعمل التطبيق دون إنترنت؟', 'Does it work offline?'), ''],
    [t('كيف أنقل بياناتي إلى هاتف جديد؟', 'How do I move my data to a new phone?'), ''],
    [t('لماذا قيل إن إجابتي «غير مختزلة»؟', 'Why was my answer “not reduced”?'), ''],
    [t('هل يستطيع أكثر من طالب استخدام الهاتف نفسه؟', 'Can more than one student share a phone?'), ''],
  ];
  const faqItem = ([q, a], open, hl = '') => `<div class="prf-faq">
    <div class="row" style="gap:12px;min-height:28px"><span class="t-label-l grow" style="line-height:1.45">${hl ? q.replace(hl, `<mark class="prf-hl">${hl}</mark>`) : q}</span><span class="muted" style="display:grid;flex:none;transform:rotate(${open ? '-90deg' : '90deg'})">${ico('chevR', 20)}</span></div>
    ${open ? `<div class="t-body" style="margin-top:8px;color:var(--onSurfaceVariant);line-height:1.6">${hl ? a.replace(AR ? hl + ' ' : hl, `<mark class="prf-hl">${hl}</mark>${AR ? ' ' : ''}`) : a}</div>
      <div class="row" style="gap:8px;margin-top:10px"><span class="t-label muted">${t('هل أفادك؟', 'Helpful?')}</span>${chip(t('نعم', 'Yes'), '', 'check')}${chip(t('لا', 'No'), '', 'x')}</div>` : ''}
  </div>`;
  const searchField = (q) => `<div class="field ${q ? 'focus' : ''}" style="border-radius:28px;background:var(--surfaceContainer);box-shadow:${q ? 'inset 0 0 0 2.5px var(--primary)' : 'none'}"><span class="muted" style="display:grid">${ico('search', 22)}</span><span class="grow ${q ? '' : 'muted'}">${q || t('ابحث في الأسئلة', 'Search questions')}</span>${q ? `<span class="muted" style="display:grid">${ico('x', 20)}</span>` : ''}</div>`;
  const contact = () => `<div class="card" style="margin-top:14px;display:flex;gap:14px;align-items:center;padding:14px 16px">
      <span style="width:44px;height:44px;border-radius:14px;flex:none;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('mic', 22).replace(/<path d="[^"]*"/, '<path d="M4 6.5h16v11H4zM4.5 7l7.5 6 7.5-6"')}</span>
      <div class="grow"><div class="t-label-l">${t('لم تجد جوابك؟ راسلنا', "Didn't find it? Email us")}</div><div class="t-label muted" style="margin-top:3px;line-height:1.4">${t('يفتح تطبيق البريد في هاتفك. لا نرفق بياناتك تلقائيًا.', 'Opens your mail app. We never attach your data automatically.')}</div></div>${chev()}</div>`;
  register('SCR-PRF-06', {
    stage: 'bac', group: 'profile', title: 'Help & FAQ', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        ${searchField('')}
        <div class="row fs-wrap" style="gap:8px;margin-top:12px">${[t('الكل', 'All'), t('الجواهر', 'Gems'), t('التقدّم', 'Progress'), t('البيانات', 'Data'), t('الإجابات', 'Answers')].map((c, i) => chip(c, i === 0 ? 'sel' : '')).join('')}</div>
        <div class="prf-group" style="margin-top:14px">${FAQ.map((f, i) => faqItem(f, i === 0)).join('')}</div>
        ${contact()}`, { top: top(t('المساعدة', 'Help')) }),
      search: () => frame(`
        ${searchField(t('جواهر', 'gems'))}
        <div class="t-label muted" style="margin:14px 4px 8px">${t('3 نتائج', '3 results')}</div>
        <div class="prf-group">
          ${faqItem(FAQ[0], true, t('جواهر', 'gems'))}
          ${faqItem([t('علامَ أصرف الجواهر؟', 'What can I spend gems on?'), ''], false)}
          ${faqItem([t('لماذا لم تزد جواهري اليوم؟', "Why didn't my gems go up today?"), ''], false)}
        </div>`, { top: top(t('المساعدة', 'Help')) }),
      'no-results': () => frame(`
        ${searchField(t('امتحان دورة 2019', '2019 exam session'))}
        <div style="text-align:center;margin-top:28px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('waseem', 'thinking', 170)}</div>
          <div class="t-title" style="margin-top:10px">${t('لا نتائج لهذا البحث', 'No results for that')}</div>
          <div class="t-body muted" style="margin-top:4px;line-height:1.5">${t('جرّب كلمة أقصر مثل «امتحان»، أو تصفّح المواضيع.', 'Try a shorter word like “exam”, or browse topics.')}</div>
          <div class="row" style="gap:8px;justify-content:center;margin-top:14px;flex-wrap:wrap">${[t('الامتحانات التجريبية', 'Mock exams'), t('الجواهر', 'Gems'), t('البيانات', 'Data')].map((c) => chip(c)).join('')}</div>
        </div>
        ${contact()}`, { top: top(t('المساعدة', 'Help')) }),
    },
  });
})();
