/* Curriculum tab: SCR-CUR-01 books, 02 units, 03 sections & skills, 04 section reference, 05 in preparation, 06 search, 07 saved, 08 my files.
   Both stages: states prefixed "bac" switch the body to the Baccalaureate palette (G9: Algebra + Geometry; Bac: Mathematics part 1 + part 2). */
(function () {
  const { t, AR, M, frame, topbar, btn, chip, progress, ring, companion, ico, icoFill, register } = K;
  const F = (a, b) => M.m(M.frac(a, b));
  const MS = (html) => M.m(`<span>${html}</span>`);   /* scripts need an inline box: flex items ignore vertical-align */
  const v = M.v;
  const SRC = '../../../curriculum-source-cache/';   /* real textbook page images, never invented */
  const bac = (html) => { document.body.classList.remove('stage-g9'); document.body.classList.add('stage-bac'); return html; };
  const pct = (n) => `<span class="cu-ltr">${n}%</span>`;
  const chev = () => `<span style="color:var(--onSurfaceVariant);flex:none">${ico(AR ? 'chevL' : 'chevR', 20)}</span>`;

  document.head.insertAdjacentHTML('beforeend', `<style id="cu-css">
    .cu-ltr { direction:ltr; unicode-bidi:isolate; }
    .cu-card { background:var(--surface); border-radius:20px; box-shadow:var(--elev-card), inset 0 0 0 1px var(--outlineVariant); }
    .cu-cover { position:relative; flex:none; border-radius:6px 12px 12px 6px; overflow:hidden; display:flex; flex-direction:column; justify-content:space-between; padding:10px 10px 9px; box-shadow:0 2px 6px rgba(0,0,0,.18); }
    body[dir=rtl] .cu-cover { border-radius:12px 6px 6px 12px; }
    .cu-cover::before { content:""; position:absolute; inset:0; background-image:linear-gradient(rgba(255,255,255,.13) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,.13) 1px, transparent 1px); background-size:12px 12px; }
    .cu-cover::after { content:""; position:absolute; top:0; bottom:0; inset-inline-start:0; width:6px; background:rgba(0,0,0,.16); }
    .cu-cover > * { position:relative; }
    .cu-cover .glyph { font-family:var(--font-math); font-style:italic; line-height:1; direction:ltr; }
    .cu-cover .nm { font-family:var(--font-display); font-weight:700; line-height:1.15; }
    .cu-stat { display:flex; flex-direction:column; gap:2px; }
    .cu-unit { display:flex; align-items:center; gap:14px; min-height:76px; padding:12px 16px; }
    .cu-unit + .cu-unit { border-top:1px solid var(--outlineVariant); }
    .cu-unit .no { width:44px; height:44px; border-radius:14px; display:grid; place-items:center; flex:none; font:700 var(--s17) Inter; }
    .cu-tag { display:inline-flex; align-items:center; gap:5px; height:26px; padding:0 10px; border-radius:13px; font-size:var(--s12); font-weight:600; white-space:nowrap; }
    .cu-tag svg { width:14px; height:14px; flex:none; }
    body.fs-large .cu-tag { white-space:normal; height:auto; min-height:26px; padding:4px 10px; }
    .cu-meter { display:inline-flex; gap:3px; direction:ltr; flex:none; }
    body[dir=rtl] .cu-meter { direction:rtl; }
    .cu-meter i { width:14px; height:8px; border-radius:3px; background:var(--surfaceContainerHigh); }
    .cu-meter i.on { background:var(--primary); }
    .cu-meter.ok i.on { background:var(--correct); }
    .cu-skill { display:flex; align-items:center; gap:10px; min-height:44px; padding:6px 0; }
    .cu-skill + .cu-skill { border-top:1px dashed var(--outlineVariant); }
    .cu-chips { display:flex; gap:8px; overflow:hidden; }
    .cu-chips .chip { height:40px; flex:none; border-radius:20px; padding:0 14px; }
    .cu-chips .chip:not(.sel) { background:var(--surface); box-shadow:inset 0 0 0 1px var(--outline); }
    .cu-hl { background:color-mix(in srgb, var(--tertiary) 45%, transparent); border-radius:4px; padding:0 2px; color:var(--onSurface); }
    .cu-res { display:flex; gap:12px; align-items:flex-start; padding:12px 0; min-height:60px; }
    .cu-res + .cu-res { border-top:1px solid var(--outlineVariant); }
    .cu-res .ri { width:40px; height:40px; border-radius:12px; display:grid; place-items:center; flex:none; background:var(--surfaceContainer); color:var(--onSurfaceVariant); }
    .cu-res .ri svg { width:20px; height:20px; }
    .cu-thumb { position:relative; flex:1; height:150px; border-radius:12px; overflow:hidden; background:var(--surfaceContainerHigh); box-shadow:inset 0 0 0 1px var(--outlineVariant); }
    .cu-thumb img { width:100%; height:100%; object-fit:cover; display:block; }
    .cu-thumb .pg { position:absolute; bottom:8px; inset-inline-start:8px; height:28px; padding:0 10px; border-radius:14px; background:var(--onSurface); color:var(--surface); font-size:var(--s12); font-weight:600; display:inline-flex; align-items:center; }
    body.theme-dark .cu-thumb img { filter:brightness(.82); }
    .cu-key { border-radius:16px; padding:14px 16px; background:var(--primaryContainer); color:var(--onPrimaryContainer); }
    .cu-step { display:flex; gap:12px; align-items:flex-start; padding:6px 0; }
    .cu-step .n { width:26px; height:26px; border-radius:13px; display:grid; place-items:center; flex:none; font:700 var(--s13) Inter; background:var(--surfaceContainerHigh); }
    .cu-tl > div { display:flex; gap:12px; align-items:flex-start; position:relative; padding-bottom:14px; }
    .cu-tl > div:not(:last-child)::after { content:""; position:absolute; top:26px; bottom:0; inset-inline-start:12px; width:2px; background:var(--outlineVariant); }
    .cu-tl .b { width:26px; height:26px; border-radius:13px; display:grid; place-items:center; flex:none; position:relative; z-index:1; }
    .cu-tl .b svg { width:15px; height:15px; }
    .cu-file { display:flex; align-items:center; gap:14px; min-height:72px; padding:10px 0; }
    .cu-file + .cu-file { border-top:1px solid var(--outlineVariant); }
    .cu-file .ft { width:44px; height:52px; border-radius:8px; display:grid; place-items:end center; padding-bottom:6px; flex:none; font:700 var(--s12) Inter; position:relative; }
    .cu-file .ft svg { position:absolute; top:7px; width:20px; height:20px; }
    .cu-fab { position:absolute; bottom:96px; inset-inline-end:20px; z-index:3; box-shadow:var(--elev-float); border-radius:18px !important; }
    .cu-wrap .btn svg { flex:none; }
    body.fs-large .cu-wrap .btn { white-space:normal; text-align:center; padding-top:10px; padding-bottom:10px; flex-shrink:1; }
    body.fs-large .cu-chips { flex-wrap:wrap; }
  </style>`);

  /* ---------- book covers (drawn from tokens, no images) ---------- */
  const COVERS = {
    alg: { bg: 'var(--primary)', fg: 'var(--onPrimary)', name: ['الجبر', 'Algebra'], glyph: `x<sup style="font-size:.55em">2</sup>`, art: `<svg width="60" height="34" viewBox="0 0 60 34" fill="none" stroke="currentColor" stroke-width="2" opacity=".75"><path d="M2 30 Q30 -18 58 30"/></svg>` },
    geo: { bg: 'var(--secondary)', fg: 'var(--surface)', name: ['الهندسة', 'Geometry'], glyph: '△', art: `<svg width="60" height="34" viewBox="0 0 60 34" fill="none" stroke="currentColor" stroke-width="2" opacity=".75"><circle cx="30" cy="17" r="14"/><path d="M18 25 30 4 43 25z"/></svg>` },
    p1: { bg: 'var(--primary)', fg: 'var(--onPrimary)', name: ['الرياضيات · الجزء 1', 'Mathematics · part 1'], glyph: 'ƒ′', art: `<svg width="60" height="34" viewBox="0 0 60 34" fill="none" stroke="currentColor" stroke-width="2" opacity=".75"><path d="M2 6c10 0 12 26 26 26M28 32c14 0 16-8 30-8" /><path d="M2 24h56" stroke-dasharray="3 4"/></svg>` },
    p2: { bg: 'var(--secondary)', fg: 'var(--surface)', name: ['الرياضيات · الجزء 2', 'Mathematics · part 2'], glyph: 'z', art: `<svg width="60" height="34" viewBox="0 0 60 34" fill="none" stroke="currentColor" stroke-width="2" opacity=".75"><path d="M6 30 34 8M34 8l-9 1M34 8l-2 9M6 30h48M6 30V2"/></svg>` },
  };
  const cover = (k, w = 84, h = 112) => {
    const c = COVERS[k];
    return `<div class="cu-cover" style="width:${w}px;height:${h}px;background:${c.bg};color:${c.fg}" aria-hidden="true">
      <span class="glyph" style="font-size:${Math.round(w * 0.36)}px">${c.glyph}</span>
      ${h > 90 ? `<span style="display:flex;justify-content:center">${c.art}</span>` : ''}</div>`;
  };

  /* ---------- SCR-CUR-01 books ---------- */
  const bookCard = (k, title, sub, avail, mastery, note) => `
    <div class="cu-card row fs-col" style="gap:16px;padding:14px;align-items:center">
      <span class="fs-hide">${cover(k)}</span>
      <div class="grow" style="width:100%">
        <div class="row between"><div class="t-title" style="font-family:var(--font-display)">${title}</div>${chev()}</div>
        <div class="t-label muted" style="margin-top:2px">${sub}</div>
        <div class="row" style="gap:8px;margin-top:10px"><div class="grow">${progress(mastery)}</div><span class="t-label num">${pct(mastery)}</span></div>
        <div class="t-label muted" style="margin-top:4px">${t('إتقانك للمهارات المنشورة', 'Mastery of published skills')}</div>
        <div style="margin-top:10px"><span class="cu-tag" style="background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('check', 14)}${avail}</span>${note ? ` <span class="cu-tag" style="background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('clock', 14)}${note}</span>` : ''}</div>
      </div>
    </div>`;
  const curTop = (stageLabel) => `<div class="row between" style="padding:8px 20px 6px;min-height:60px"><div><div class="t-label muted">${stageLabel}</div><div class="t-headline">${t('المنهج', 'Curriculum')}</div></div><span class="iconbtn tonal">${ico('bookmark', 22)}</span></div>`;
  const searchField = (ph) => `<div class="field" style="border-radius:28px;background:var(--surfaceContainer);box-shadow:none;color:var(--onSurfaceVariant)">${ico('search', 22)}<span class="t-body">${ph}</span></div>`;
  const tiles = (items) => `<div class="row fs-col" style="gap:12px;margin-top:12px;align-items:stretch">${items.map(([i, l, n, c]) => `<div class="card grow row" style="gap:12px;padding:14px;min-height:64px"><span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--surface);color:${c};flex:none">${ico(i, 22)}</span><div class="grow"><div class="t-label-l">${l}</div><div class="t-label muted num">${n}</div></div></div>`).join('')}</div>`;
  const continueRow = (title, sub) => `<div class="cu-card row" style="gap:12px;padding:12px 14px;margin-top:12px;min-height:64px"><span style="width:40px;height:40px;border-radius:20px;display:grid;place-items:center;background:var(--secondaryContainer);color:var(--onSecondaryContainer);flex:none">${ico('book', 20)}</span><div class="grow"><div class="t-label muted">${t('تابع القراءة', 'Keep reading')}</div><div class="t-label-l">${title}</div><div class="t-label muted">${sub}</div></div>${chev()}</div>`;

  register('SCR-CUR-01', {
    stage: 'g9', group: 'curriculum', title: 'Books', variants: ['en', 'fs2', 'en-dark'],
    states: {
      g9: () => frame(`<div class="cu-wrap">
        ${searchField(t('ابحث عن درس أو قانون أو صفحة', 'Search a lesson, rule or page'))}
        <div class="section-title">${t('كتبك · 2025–2026', 'Your books · 2025–2026')}</div>
        ${bookCard('alg', t('الجبر', 'Algebra'), t('كتاب الطالب · 5 وحدات · 15 قسمًا', "Student's book · 5 units · 15 sections"), t('وحدتان متاحتان', '2 units live'), 34, t('4 قيد الإعداد', '4 preparing'))}
        <div style="height:12px"></div>
        ${bookCard('geo', t('الهندسة', 'Geometry'), t('كتاب الطالب · 4 وحدات', "Student's book · 4 units"), t('وحدة متاحة', '1 unit live'), 0, t('3 قيد الإعداد', '3 preparing'))}
        ${continueRow(t('كسور مختزلة', 'Reduced fractions'), t('الجبر · ص 14', 'Algebra · p. 14'))}
        ${tiles([['bookmark', t('المحفوظات', 'Saved'), '7', 'var(--primary)'], ['folder', t('ملفاتي', 'My files'), '3', 'var(--gem)']])}</div>`,
        { top: curTop(t('الصف التاسع', 'Grade 9')), nav: 'curriculum' }),
      bac: () => bac(frame(`<div class="cu-wrap">
        ${searchField(t('ابحث عن درس أو قانون أو صفحة', 'Search a lesson, rule or page'))}
        <div class="section-title">${t('كتبك · 2025–2026', 'Your books · 2025–2026')}</div>
        ${bookCard('p1', t('الرياضيات · الجزء الأول', 'Mathematics · part 1'), t('التحليل · 7 وحدات', 'Analysis · 7 units'), t('3 وحدات متاحة', '3 units live'), 41, t('4 قيد الإعداد', '4 preparing'))}
        <div style="height:12px"></div>
        ${bookCard('p2', t('الرياضيات · الجزء الثاني', 'Mathematics · part 2'), t('الهندسة والاحتمالات · 7 وحدات', 'Geometry & probability · 7 units'), t('وحدتان متاحتان', '2 units live'), 12, t('5 قيد الإعداد', '5 preparing'))}
        ${continueRow(t('نهاية تابع عند اللانهاية', 'Limit of a function at infinity'), t('الجزء الأول · ص 31', 'Part 1 · p. 31'))}
        ${tiles([['bookmark', t('المحفوظات', 'Saved'), '12', 'var(--primary)'], ['folder', t('ملفاتي', 'My files'), '5', 'var(--gem)']])}</div>`,
        { top: curTop(t('البكالوريا العلمية', 'Scientific Bac')), nav: 'curriculum' })),
    },
  });

  /* ---------- SCR-CUR-02 units ---------- */
  const unit = (no, title, sub, st, m) => {
    const noStyle = st === 'live' ? 'background:var(--primaryContainer);color:var(--onPrimaryContainer)' : 'background:var(--surfaceContainer);color:var(--onSurfaceVariant)';
    const tail = st === 'live'
      ? `<div style="margin-top:8px" class="row"><div class="grow" style="max-width:150px">${progress(m)}</div><span class="t-label muted num" style="margin-inline-start:8px">${pct(m)}</span></div>`
      : `<div style="margin-top:6px"><span class="cu-tag" style="background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('clock', 14)}${t('التمارين قيد الإعداد · الصفحات متاحة', 'Practice in preparation · pages open')}</span></div>`;
    return `<div class="cu-unit"><span class="no">${no}</span><div class="grow"><div class="t-label-l" style="font-size:var(--s16)">${title}</div><div class="t-label muted" style="margin-top:3px">${sub}</div>${tail}</div>${chev()}</div>`.replace('<span class="no">', `<span class="no" style="${noStyle}">`);
  };
  const bookHead = (k, kicker, title, stats) => `
    <div class="row" style="gap:16px;align-items:center;margin-top:4px">
      <span class="fs-hide">${cover(k, 64, 86)}</span>
      <div class="grow"><div class="t-label muted">${kicker}</div><div class="t-title-l">${title}</div>
        <div class="row fs-wrap" style="gap:16px;margin-top:8px">${stats.map(([n, l]) => `<div class="cu-stat"><span class="num" style="font-size:var(--s18);font-weight:700">${n}</span><span class="t-label muted">${l}</span></div>`).join('')}</div></div>
    </div>`;
  const filters = (items) => `<div class="cu-chips" style="margin:16px 0 8px">${items.map(([l, on]) => `<span class="chip ${on ? 'sel' : ''}">${on ? ico('check', 16) : ''}${l}</span>`).join('')}</div>`;
  register('SCR-CUR-02', {
    stage: 'g9', group: 'curriculum', title: 'Units of a book', variants: ['en', 'fs2'],
    states: {
      'g9-algebra': () => frame(`
        ${bookHead('alg', t('كتاب الطالب · الصف التاسع', "Student's book · Grade 9"), t('الجبر', 'Algebra'), [['5', t('وحدات', 'units')], ['15', t('قسمًا', 'sections')], ['2', t('متاحة للتدريب', 'live for practice')]])}
        ${filters([[t('الكل', 'All'), 1], [t('متاحة', 'Live')], [t('قيد الإعداد', 'Preparing')]])}
        <div class="cu-card" style="padding:0">
          ${unit(1, t('الأعداد والكسور', 'Numbers & fractions'), t('4 أقسام · ص 4–28', '4 sections · pp. 4–28'), 'live', 58)}
          ${unit(2, t('قوى الأعداد العادية · الحساب بالرموز', 'Powers · symbolic calculation'), t('3 أقسام · ص 29–43', '3 sections · pp. 29–43'), 'live', 0)}
          ${unit(3, t('معادلات ومتراجحات', 'Equations & inequalities'), t('3 أقسام · ص 44–62', '3 sections · pp. 44–62'), 'prep')}
          ${unit(4, t('جمل المعادلات', 'Systems of equations'), t('3 أقسام · ص 63–78', '3 sections · pp. 63–78'), 'prep')}
          ${unit(5, t('التابع', 'Functions'), t('قسمان · ص 79–95', '2 sections · pp. 79–95'), 'prep')}
        </div>`,
        { top: topbar({ title: t('الجبر', 'Algebra'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` }), nav: 'curriculum' }),
      'bac-part1': () => bac(frame(`
        ${bookHead('p1', t('البكالوريا العلمية · كتاب الطالب', 'Scientific Bac · student’s book'), t('الرياضيات · الجزء الأول', 'Mathematics · part 1'), [['7', t('وحدات', 'units')], ['3', t('متاحة للتدريب', 'live for practice')]])}
        ${filters([[t('الكل', 'All'), 1], [t('متاحة', 'Live')], [t('قيد الإعداد', 'Preparing')]])}
        <div class="cu-card" style="padding:0">
          ${unit(1, t('تذكرة بالمتتاليات والإثبات بالتدريج', 'Sequences review · induction'), t('قسمان · ص 13–26', '2 sections · pp. 13–26'), 'live', 64)}
          ${unit(2, t('التوابع: النهايات والاستمرار', 'Functions: limits & continuity'), t('8 أقسام · ص 27–76', '8 sections · pp. 27–76'), 'live', 31)}
          ${unit(3, t('التوابع: الاشتقاق', 'Functions: differentiation'), t('5 أقسام · ص 77–108', '5 sections · pp. 77–108'), 'live', 0)}
          ${unit(4, t('نهاية متتالية', 'Limit of a sequence'), t('الوحدة 4', 'Unit 4'), 'prep')}
          ${unit(5, t('التابع اللوغاريتمي النيبري', 'The natural logarithm'), t('الوحدة 5', 'Unit 5'), 'prep')}
        </div>`,
        { top: topbar({ title: t('الجزء الأول', 'Part 1'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` }), nav: 'curriculum' })),
    },
  });

  /* ---------- SCR-CUR-03 sections & skills with mastery ---------- */
  const LV = [t('لم تبدأ', 'Not started'), t('بداية', 'Started'), t('مألوفة', 'Familiar'), t('ثابتة', 'Proficient'), t('متقنة', 'Mastered')];
  const meter = (n) => `<span class="cu-meter ${n === 4 ? 'ok' : ''}">${[1, 2, 3, 4].map((i) => `<i class="${i <= n ? 'on' : ''}"></i>`).join('')}</span>`;
  const skill = (label, n) => `<div class="cu-skill fs-wrap"><span class="grow t-body" style="min-width:150px">${label}</span>${meter(n)}<span class="t-label" style="width:66px;text-align:end;color:${n === 4 ? 'var(--correct)' : 'var(--onSurfaceVariant)'};font-weight:600">${LV[n]}</span></div>`;
  const section = ({ no, title, pages, n, tag, open, skills: sk = [], lock }) => `
    <div class="cu-card" style="padding:14px 16px;margin-top:10px;${open ? 'box-shadow:var(--elev-card), inset 0 0 0 2px var(--primary)' : ''}">
      <div class="row" style="gap:12px">
        <span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;flex:none;font:700 var(--s14) Inter;${lock ? 'background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)' : n === 4 ? 'background:var(--correct);color:var(--surface)' : 'background:var(--primaryContainer);color:var(--onPrimaryContainer)'}">${lock ? ico('lock', 16) : n === 4 ? icoFill('check', 16) : no}</span>
        <div class="grow"><div class="t-label-l" style="font-size:var(--s16)">${title}</div>
          <div class="row fs-wrap" style="gap:8px;margin-top:4px"><span class="t-label muted">${pages}</span>${tag || ''}</div></div>
        ${open ? `<span style="color:var(--onSurfaceVariant);transform:rotate(90deg)">${ico(AR ? 'chevL' : 'chevR', 20)}</span>` : `<span class="fs-hide">${meter(n)}</span>`}
      </div>
      ${open ? `<div style="margin-top:8px;padding-top:4px;border-top:1px solid var(--outlineVariant)">${sk.join('')}</div>
        <div class="row fs-col" style="gap:10px;margin-top:10px">${btn(t('تدرّب على هذا القسم', 'Practise this section'), 'primary grow', 'play')}${btn(t('المرجع', 'Reference'), 'outline', 'book')}</div>` : ''}
    </div>`;
  const legend = () => `<div class="row" style="flex-wrap:wrap;gap:8px 14px;margin-top:12px">${[1, 2, 3, 4].map((n) => [n, LV[n]]).map(([n, l]) => `<span class="row t-label muted" style="gap:6px">${meter(n)}${l}</span>`).join('')}</div>`;
  const unitHero = (kicker, title, done, total, m) => `
    <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);padding:16px 18px">
      <div class="row" style="gap:14px">
        <span class="fs-hide">${ring(m, 64, 7, 'var(--primary)', `<span class="num cu-ltr" style="font-size:var(--s14);font-weight:700">${m}%</span>`)}</span>
        <div class="grow"><div class="t-label" style="opacity:.85;font-weight:600">${kicker}</div><div class="t-title-l">${title}</div>
          <div class="t-label" style="margin-top:4px;opacity:.9">${t(`أتقنت ${done} من ${total} أقسام`, `${done} of ${total} sections mastered`)} · ${t('الإتقان', 'mastery')} ${pct(m)}</div></div>
      </div>
    </div>`;
  const tagDue = () => `<span class="cu-tag" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('refresh', 14)}${t('مراجعة اليوم', 'Review today')}</span>`;
  const tagPrep = () => `<span class="cu-tag" style="background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('clock', 14)}${t('التمارين قيد الإعداد', 'Practice preparing')}</span>`;
  register('SCR-CUR-03', {
    stage: 'g9', group: 'curriculum', title: 'Sections & skills with mastery', variants: ['en', 'fs2', 'en-dark'],
    states: {
      g9: () => frame(`
        ${unitHero(t('الجبر · الوحدة 1', 'Algebra · unit 1'), t('الأعداد والكسور', 'Numbers & fractions'), 2, 4, 58)}
        ${legend()}
        ${section({ no: 1, title: t('طبيعة الأعداد', 'Kinds of numbers'), pages: t('ص 5–7', 'pp. 5–7'), n: 4 })}
        ${section({ no: 2, title: t('القواسم المشتركة لعددين صحيحين', 'Common divisors of two integers'), pages: t('ص 8–13', 'pp. 8–13'), n: 4, tag: tagDue() })}
        ${section({ no: 3, title: t('كسور مختزلة', 'Reduced fractions'), pages: t('ص 14–15', 'pp. 14–15'), n: 2, open: true, skills: [
          skill(t('إيجاد القاسم المشترك الأكبر', 'Find the GCD'), 3), skill(t('اختزال كسر حتى النهاية', 'Reduce a fraction fully'), 2), skill(t('تمييز كسر مختزل', 'Spot a reduced fraction'), 1)] })}
        ${section({ no: 4, title: t('الجذر التربيعي لعدد موجب', 'Square root of a positive number'), pages: t('ص 16–28', 'pp. 16–28'), n: 0, lock: true })}`,
        { top: topbar({ title: t('الأعداد والكسور', 'Numbers & fractions') }), nav: 'curriculum' }),
      bac: () => bac(frame(`
        ${unitHero(t('الجزء الأول · الوحدة 2', 'Part 1 · unit 2'), t('التوابع: النهايات والاستمرار', 'Functions: limits & continuity'), 1, 8, 31)}
        ${legend()}
        ${section({ no: 1, title: t('نهاية تابع عند اللانهاية', 'Limit at infinity'), pages: t('ص 31–34', 'pp. 31–34'), n: 4 })}
        ${section({ no: 2, title: t('نهاية تابع عند عدد حقيقي', 'Limit at a real number'), pages: t('ص 35–38', 'pp. 35–38'), n: 3 })}
        ${section({ no: 3, title: t('العمليات على النهايات', 'Operations on limits'), pages: t('ص 39–42', 'pp. 39–42'), n: 1, open: true, skills: [
          skill(t('نهاية مجموع وجداء', 'Limit of a sum and product'), 3), skill(`${t('حالات عدم التعيين', 'Indeterminate forms')} ${M.m('∞−∞')}`, 1), skill(t('نهاية تابع كسري عند اللانهاية', 'Rational function at infinity'), 0)] })}
        ${section({ no: 6, title: t('المقارب المائل', 'Oblique asymptote'), pages: t('ص 50–51', 'pp. 50–51'), n: 0, tag: tagPrep() })}`,
        { top: topbar({ title: t('النهايات والاستمرار', 'Limits & continuity') }), nav: 'curriculum' })),
    },
  });

  /* ---------- SCR-CUR-04 section reference ---------- */
  const thumbs = (pages) => `<div class="row" style="gap:10px">${pages.map(([src, p, pos]) => `<div class="cu-thumb"><img src="${SRC}${src}" style="object-position:${pos}" alt="${t('صفحة الكتاب', 'Textbook page')} ${p}"><span class="pg">${t('ص', 'p.')} ${p}</span></div>`).join('')}</div>`;
  const refTop = (title) => topbar({ title, actions: `<span class="iconbtn" style="color:var(--primary)">${icoFill('bookmark', 22)}</span><span class="iconbtn">${ico('more', 22)}</span>` });
  const tabs = () => `<div class="segmented" style="height:48px;margin:12px 0 14px"><span class="on">${t('الملخص', 'Summary')}</span><span>${t('صفحات الكتاب', 'Textbook pages')}</span></div>`;
  const verified = (txt) => `<div class="row t-label" style="gap:8px;margin-top:14px;color:var(--correct);font-weight:600">${ico('shield', 18)}<span>${txt}</span></div>`;
  const refDock = (cta) => `<div class="cu-wrap" style="padding:12px 20px 14px;border-top:1px solid var(--outlineVariant);background:var(--surface)"><div class="row fs-col" style="gap:10px">${btn(cta, 'primary grow', 'play')}</div></div>`;
  register('SCR-CUR-04', {
    stage: 'g9', group: 'curriculum', title: 'Section reference', variants: ['en', 'fs2', 'en-dark'],
    states: {
      g9: () => frame(`
        <div class="t-label" style="color:var(--primary);font-weight:600">${t('الجبر · الوحدة 1 · القسم 3', 'Algebra · unit 1 · section 3')}</div>
        ${tabs()}
        <div class="fs-hide">${thumbs([['G9-ALG/page-014.png', 14, '50% 38%'], ['G9-ALG/page-015.png', 15, '50% 22%']])}</div>
        <div class="cu-key" style="margin-top:14px">
          <div class="t-label" style="font-weight:700;opacity:.85">${t('الفكرة في سطر', 'The idea in one line')}</div>
          <div class="t-body-l" style="margin-top:4px">${t('يكون الكسر', 'A fraction')} ${F(v('a'), v('b'))} ${t('مختزلًا إذا كان القاسم المشترك الأكبر للعددين', 'is reduced when the greatest common divisor of')} ${M.m(v('a'))} ${t('و', 'and')} ${M.m(v('b'))} ${t('يساوي', 'equals')} ${M.m('1')}.</div>
        </div>
        <div class="t-label-l" style="margin-top:14px">${t('الطريقة', 'Method')}</div>
        <div class="cu-step"><span class="n">1</span><span class="t-body">${t('أوجد القاسم المشترك الأكبر للبسط والمقام.', 'Find the GCD of the numerator and denominator.')}</span></div>
        <div class="cu-step"><span class="n">2</span><span class="t-body">${t('اقسم كلًّا منهما عليه.', 'Divide both by it.')}</span></div>
        <div class="card" style="margin-top:8px;padding:12px 14px">
          <div class="t-label muted">${t('مثال الكتاب · ص 15', 'Book example · p. 15')}</div>
          <div style="margin-top:6px;font-size:var(--s19);text-align:center">${M.m(`${M.frac('60', '45')}<span class="op">=</span>${M.frac('4<span class="op">×</span>15', '3<span class="op">×</span>15')}<span class="op">=</span>${M.frac('4', '3')}`)}</div>
        </div>
        ${verified(t('راجعه مدرّس ويطابق الكتاب ص 14–15', 'Teacher-reviewed · matches the book pp. 14–15'))}`,
        { top: refTop(t('كسور مختزلة', 'Reduced fractions')), bottom: refDock(t('تدرّب على هذا القسم', 'Practise this section')) }),
      bac: () => bac(frame(`
        <div class="t-label" style="color:var(--primary);font-weight:600">${t('الجزء الأول · الوحدة 2 · القسم 1', 'Part 1 · unit 2 · section 1')}</div>
        ${tabs()}
        <div class="fs-hide">${thumbs([['bac_sci_math_part1/page-032.png', 31, '50% 52%'], ['bac_sci_math_part1/page-033.png', 32, '50% 30%']])}</div>
        <div class="cu-key" style="margin-top:14px">
          <div class="t-label" style="font-weight:700;opacity:.85">${t('التعريف', 'Definition')}</div>
          <div class="t-body" style="margin-top:4px">${t('نقول إن نهاية', 'We say the limit of')} ${M.m(v('f'))} ${t('عند', 'at')} ${M.m('+∞')} ${t('هي', 'is')} ${M.m('ℓ')} ${t('إذا اقتربت قيم', 'if the values')} ${M.m(`${v('f')}(${v('x')})`)} ${t('من', 'get close to')} ${M.m('ℓ')} ${t('كلما كبرت', 'as')} ${M.m(v('x'))}${t('.', ' grows.')}</div>
          <div style="margin-top:8px;text-align:center;font-size:var(--s18)">${M.m(`${M.lim(`${v('x')}→+∞`)}${v('f')}(${v('x')})<span class="op">=</span>ℓ`)}</div>
        </div>
        <div class="t-label-l" style="margin-top:14px">${t('مثال محلول', 'Worked example')}</div>
        <div class="card" style="margin-top:8px;padding:12px 14px">
          <div class="fs-mwrap" style="font-size:var(--s18);text-align:center">${M.m(`${M.lim(`${v('x')}→+∞`)}${M.frac(`2${v('x')}+1`, `${v('x')}−3`)}<span class="op">=</span>${M.lim(`${v('x')}→+∞`)}${M.frac(`2${v('x')}`, v('x'))}<span class="op">=</span>2`)}</div>
          <div class="t-label muted" style="margin-top:8px">${t('إذن المستقيم', 'So the line')} ${M.m(`${v('y')}<span class="op">=</span>2`)} ${t('مقارب أفقي للخط البياني عند', 'is a horizontal asymptote at')} ${M.m('+∞')}.</div>
        </div>
        ${verified(t('راجعه مدرّس ويطابق الكتاب ص 31–34', 'Teacher-reviewed · matches the book pp. 31–34'))}`,
        { top: refTop(t('نهاية تابع عند اللانهاية', 'Limit at infinity')), bottom: refDock(t('تدرّب على هذا القسم', 'Practise this section')) })),
    },
  });

  /* ---------- SCR-CUR-05 in preparation (honest) ---------- */
  const tl = (items) => `<div class="cu-tl" style="margin-top:12px">${items.map(([s, l, sub]) => `<div><span class="b" style="${s === 'done' ? 'background:var(--correct);color:var(--surface)' : s === 'now' ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:var(--surface);box-shadow:inset 0 0 0 2px var(--outline)'}">${s === 'done' ? icoFill('check', 15) : s === 'now' ? ico('pencil', 15) : ''}</span><div class="grow"><div class="t-label-l" style="${s ? '' : 'color:var(--onSurfaceVariant);font-weight:500'}">${l}</div>${sub ? `<div class="t-label muted" style="margin-top:2px">${sub}</div>` : ''}</div></div>`).join('')}</div>`;
  const prep = (o) => frame(`<div class="cu-wrap">
    <div class="card hero row" style="gap:12px;padding:16px 16px 0;align-items:flex-end;background:var(--surfaceContainer);overflow:hidden">
      <div class="grow" style="padding-bottom:16px">
        <span class="cu-tag" style="background:var(--surface);color:var(--onSurfaceVariant)">${ico('clock', 14)}${t('قيد الإعداد', 'In preparation')}</span>
        <div class="t-title-l" style="margin-top:8px">${t('التمارين لم تُنشر بعد', 'Practice isn’t published yet')}</div>
        <div class="t-body muted" style="margin-top:4px">${t('لن نعرض سؤالًا قبل أن يتحقق منه مدرّس. ولا نعد بموعد لا نضمنه.', 'No question goes live before a teacher checks it. No dates we can’t keep.')}</div>
      </div>
      <div class="fs-hide" style="width:96px;flex:none">${companion(o.who, 'thinking', 150)}</div>
    </div>
    <div class="section-title" style="margin-top:18px">${t('أين وصلنا', 'Where we are')}</div>
    ${tl(o.steps)}
    <div class="section-title" style="margin-top:4px">${t('متاح لك الآن', 'Open to you now')}</div>
    <div class="cu-card" style="padding:0 16px">
      <div class="cu-file">${`<span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer);flex:none">${ico('book', 20)}</span>`}<div class="grow"><div class="t-label-l">${o.pages}</div><div class="t-label muted">${t('اقرأ الدرس في الكتاب', 'Read the lesson in the book')}</div></div>${chev()}</div>
      <div class="cu-file"><span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--surfaceContainer);color:var(--onSurfaceVariant);flex:none">${ico('bell', 20)}</span><div class="grow"><div class="t-label-l">${t('أعلمني عند النشر', 'Tell me when it’s live')}</div><div class="t-label muted">${t('إشعار واحد فقط', 'One notification only')}</div></div><span class="switch on"></span></div>
    </div></div>`, { top: topbar({ title: o.title }), nav: 'curriculum' });
  register('SCR-CUR-05', {
    stage: 'g9', group: 'curriculum', title: 'In preparation', variants: ['en', 'fs2', 'en-dark'],
    states: {
      g9: () => prep({ who: 'muadh', title: t('معادلات الدرجة الأولى', 'First-degree equations'), pages: t('الجبر · ص 44–47', 'Algebra · pp. 44–47'),
        steps: [['done', t('مطابقة صفحات الكتاب', 'Matched to the textbook'), t('ص 44–47', 'pp. 44–47')], ['now', t('كتابة الأسئلة والشرح', 'Writing questions & explanations'), t('12 من 20 سؤالًا مكتوبة', '12 of 20 questions drafted')], ['', t('مراجعة مدرّس رياضيات', 'Maths teacher review')], ['', t('النشر', 'Published')]] }),
      bac: () => bac(prep({ who: 'waseem', title: t('التابع اللوغاريتمي النيبري', 'The natural logarithm'), pages: t('الجزء الأول · الوحدة 5', 'Part 1 · unit 5'),
        steps: [['done', t('مطابقة صفحات الكتاب', 'Matched to the textbook')], ['done', t('كتابة الأسئلة والشرح', 'Questions & explanations written')], ['now', t('مراجعة مدرّس رياضيات', 'Maths teacher review'), t('نصحّح ما يجده المدرّس قبل النشر', 'We fix what the teacher finds first')], ['', t('النشر', 'Published')]] })),
    },
  });

  /* ---------- SCR-CUR-06 search ---------- */
  const searchTop = (q, focus = true) => `<div class="row" style="gap:4px;padding:6px 12px 6px 8px;min-height:64px">
    <span class="iconbtn">${ico(AR ? 'chevR' : 'chevL', 24)}</span>
    <div class="field grow ${focus ? 'focus' : ''}" style="border-radius:28px;min-height:52px">${ico('search', 20)}<span class="t-body grow" style="font-weight:500">${q}</span><span class="iconbtn" style="margin-inline-end:-12px">${ico('x', 20)}</span></div></div>`;
  const hl = (s, q) => s.replace(q, `<mark class="cu-hl">${q}</mark>`);
  const res = (icon, title, sub, tag = '', c = '') => `<div class="cu-res"><span class="ri" style="${c}">${ico(icon, 20)}</span><div class="grow"><div class="t-label-l">${title}</div><div class="t-label muted" style="margin-top:3px">${sub}</div>${tag ? `<div style="margin-top:6px">${tag}</div>` : ''}</div>${chev()}</div>`;
  const grp = (l, n) => `<div class="row between" style="margin:14px 0 2px"><span class="t-label" style="font-weight:700;color:var(--primary)">${l}</span><span class="t-label muted num">${n}</span></div>`;
  register('SCR-CUR-06', {
    stage: 'g9', group: 'curriculum', title: 'Search', variants: ['en', 'fs2'],
    states: {
      results: () => {
        const q = t('مختزل', 'reduced');
        return frame(`<div class="cu-chips">${[[t('الكل · 9', 'All · 9'), 1], [t('أقسام · 2', 'Sections · 2')], [t('مهارات · 3', 'Skills · 3')], [t('صفحات · 4', 'Pages · 4')]].map(([l, on]) => `<span class="chip ${on ? 'sel' : ''}">${l}</span>`).join('')}</div>
          ${grp(t('أقسام', 'Sections'), 2)}
          ${res('layers', hl(t('كسور مختزلة', 'Reduced fractions'), t('مختزلة', 'Reduced')), t('الجبر · الوحدة 1 · ص 14–15', 'Algebra · unit 1 · pp. 14–15'), `<span class="cu-tag" style="background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('check', 14)}${t('متاح للتدريب', 'Live')}</span>`, 'background:var(--primaryContainer);color:var(--onPrimaryContainer)')}
          ${res('layers', t('القواسم المشتركة لعددين صحيحين', 'Common divisors of two integers'), t('الجبر · الوحدة 1 · ص 8 · يرد فيه «الكسر المختزل»', 'Algebra · unit 1 · p. 8 · mentions “reduced fraction”'))}
          ${grp(t('مهارات', 'Skills'), 3)}
          ${res('target', hl(t('اختزال كسر حتى النهاية', 'Reduce a fraction fully'), t('اختزال', 'Reduce')), `${t('إتقانك', 'Your mastery')} ${pct(45)}`)}
          ${res('target', hl(t('تمييز كسر مختزل', 'Spot a reduced fraction'), t('مختزل', 'reduced')), `${t('إتقانك', 'Your mastery')} ${pct(20)}`)}
          ${grp(t('في صفحات الكتاب', 'In the textbook'), 4)}
          ${res('file', `${t('ص 15', 'p. 15')} · ${t('اكتساب معارف', 'Building knowledge')}`, `«…${t('هو الكسر', 'is the')} ${hl(t('المختزل', 'reduced'), t('المختزل', 'reduced'))} ${t('المساوي للكسر', 'fraction equal to')} ${F('60', '45')}»`)}
          ${res('file', `${t('ص 14', 'p. 14')} · ${t('نشاط', 'Activity')}`, t('يرد فيه «كسر مختزل» 3 مرات', 'Mentions “reduced fraction” 3 times'))}`,
          { top: searchTop(t('مختزل', 'reduced')), nav: 'curriculum' });
      },
      'no-results': () => frame(`
        <div style="text-align:center;padding:26px 8px 0">
          <span style="width:88px;height:88px;border-radius:44px;display:inline-grid;place-items:center;background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('search', 40)}</span>
          <div class="t-title-l" style="margin-top:14px">${t('لا نتائج لـ«مصفوفة»', 'No results for “matrix”')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('بحثنا في كتابي الجبر والهندسة للصف التاسع. المصفوفات ليست من منهج هذا الصف.', 'We searched both Grade 9 books. Matrices are not in this grade’s curriculum.')}</div>
        </div>
        <div class="section-title">${t('جرّب', 'Try')}</div>
        <div class="row fs-wrap" style="gap:8px;flex-wrap:wrap">${[t('كسر', 'fraction'), t('معادلة', 'equation'), t('تابع', 'function'), t('مثلث قائم', 'right triangle')].map((s) => `<span class="chip" style="height:40px;border-radius:20px;background:var(--surface);box-shadow:inset 0 0 0 1px var(--outline)">${ico('search', 16)}${s}</span>`).join('')}</div>
        <div class="card row" style="gap:12px;margin-top:18px;padding:14px">${ico('bulb', 22)}<span class="t-label grow" style="line-height:1.5">${t('يمكنك البحث برقم الصفحة أيضًا، مثل: ص 14', 'You can search by page too, like: p. 14')}</span></div>
        <div class="section-title">${t('بحثت مؤخرًا', 'Recent searches')}</div>
        ${[t('كسور مختزلة', 'reduced fractions'), t('القاسم المشترك الأكبر', 'greatest common divisor')].map((s) => `<div class="row" style="gap:14px;min-height:52px;color:var(--onSurfaceVariant)">${ico('clock', 20)}<span class="t-body grow" style="color:var(--onSurface)">${s}</span>${ico(AR ? 'chevL' : 'chevR', 18)}</div>`).join('')}`,
        { top: searchTop(t('مصفوفة', 'matrix')), nav: 'curriculum' }),
      'bac-results': () => bac(frame(`<div class="cu-chips">${[[t('الكل · 6', 'All · 6'), 1], [t('أقسام · 2', 'Sections · 2')], [t('صفحات · 4', 'Pages · 4')]].map(([l, on]) => `<span class="chip ${on ? 'sel' : ''}">${l}</span>`).join('')}</div>
          ${grp(t('أقسام', 'Sections'), 2)}
          ${res('layers', hl(t('المقارب المائل', 'Oblique asymptote'), t('المقارب', 'asymptote')), t('الجزء الأول · الوحدة 2 · ص 50', 'Part 1 · unit 2 · p. 50'), tagPrep())}
          ${res('layers', t('نهاية تابع عند اللانهاية', 'Limit at infinity'), `${t('ص 31 · ', 'p. 31 · ')}${hl(t('المقارب الأفقي', 'horizontal asymptote'), t('المقارب', 'asymptote'))}`, `<span class="cu-tag" style="background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('check', 14)}${t('متاح للتدريب', 'Live')}</span>`, 'background:var(--primaryContainer);color:var(--onPrimaryContainer)')}
          ${grp(t('في صفحات الكتاب', 'In the textbook'), 4)}
          ${res('file', t('ص 31', 'p. 31'), `«${t('نقول إنّ المستقيم', 'We say the line')} ${M.m(`${v('y')}<span class="op">=</span>ℓ`)} ${hl(t('مقارب', 'asymptote'), t('مقارب', 'asymptote'))} ${t('أفقي…', 'is horizontal…')}»`)}
          ${res('file', t('ص 50', 'p. 50'), `«${t('المستقيم', 'The line')} ${M.m(`${v('y')}<span class="op">=</span>${v('a')}${v('x')}<span class="op">+</span>${v('b')}`)} ${hl(t('مقارب', 'asymptote'), t('مقارب', 'asymptote'))} ${t('مائل…', 'oblique…')}»`)}`,
          { top: searchTop(t('مقارب', 'asymptote')), nav: 'curriculum' })),
    },
  });

  /* ---------- SCR-CUR-07 saved ---------- */
  const savedItem = (kind, title, body, src) => {
    const k = { sec: ['layers', t('قسم', 'Section'), 'var(--primaryContainer)', 'var(--onPrimaryContainer)'], q: ['help', t('سؤال', 'Question'), 'var(--secondaryContainer)', 'var(--onSecondaryContainer)'], rule: ['sparkle', t('قانون', 'Rule'), 'var(--hintContainer)', 'var(--hint)'] }[kind];
    return `<div class="cu-card" style="padding:14px 16px;margin-top:10px">
      <div class="row between"><span class="cu-tag" style="background:${k[2]};color:${k[3]}">${ico(k[0], 14)}${k[1]}</span><span class="iconbtn" style="color:var(--primary);margin:-10px -12px -10px -10px">${icoFill('bookmark', 20)}</span></div>
      <div class="t-label-l" style="font-size:var(--s16);margin-top:6px">${title}</div>
      ${body ? `<div style="margin-top:6px">${body}</div>` : ''}
      <div class="t-label muted" style="margin-top:6px">${src}</div></div>`;
  };
  register('SCR-CUR-07', {
    stage: 'g9', group: 'curriculum', title: 'Saved items', variants: ['en', 'en-dark', 'fs2'],
    states: {
      filled: () => frame(`
        <div class="cu-chips" style="margin-top:2px">${[[t('الكل · 7', 'All · 7'), 1], [t('أقسام · 2', 'Sections · 2')], [t('أسئلة · 3', 'Questions · 3')], [t('قوانين · 2', 'Rules · 2')]].map(([l, on]) => `<span class="chip ${on ? 'sel' : ''}">${l}</span>`).join('')}</div>
        ${savedItem('rule', t('مربع مجموع', 'Square of a sum'), `<div style="text-align:center;font-size:var(--s19)">${MS(`(${v('a')}<span class="op">+</span>${v('b')})<sup>2</sup><span class="op">=</span>${v('a')}<sup>2</sup><span class="op">+</span>2${v('a')}${v('b')}<span class="op">+</span>${v('b')}<sup>2</sup>`)}</div>`, t('الجبر · مطابقات شهيرة · ص 34', 'Algebra · notable identities · p. 34'))}
        ${savedItem('rule', t('مربع فرق', 'Square of a difference'), `<div style="text-align:center;font-size:var(--s19)">${MS(`(${v('a')}<span class="op">−</span>${v('b')})<sup>2</sup><span class="op">=</span>${v('a')}<sup>2</sup><span class="op">−</span>2${v('a')}${v('b')}<span class="op">+</span>${v('b')}<sup>2</sup>`)}</div>`, t('الجبر · مطابقات شهيرة · ص 34', 'Algebra · notable identities · p. 34'))}
        ${savedItem('q', t('سؤال أخطأت فيه مرة', 'A question you once missed'), `<div class="t-body">${t('ما الشكل المختزل للكسر', 'What is the reduced form of')} ${F('12', '18')}${t('؟', '?')}</div>`, t('كسور مختزلة · حُفظ أمس', 'Reduced fractions · saved yesterday'))}
        ${savedItem('sec', t('كسور مختزلة', 'Reduced fractions'), '', t('الجبر · الوحدة 1 · ص 14–15 · حُفظ قبل 3 أيام', 'Algebra · unit 1 · pp. 14–15 · saved 3 days ago'))}`,
        { top: topbar({ title: t('المحفوظات', 'Saved'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` }), nav: 'curriculum' }),
      empty: () => frame(`
        <div style="text-align:center;padding:70px 12px 0">
          <span style="width:112px;height:112px;border-radius:56px;display:inline-grid;place-items:center;background:var(--primaryContainer);color:var(--primary)">${ico('bookmark', 52)}</span>
          <div class="t-title-l" style="margin-top:18px">${t('لم تحفظ شيئًا بعد', 'Nothing saved yet')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('اضغط على علامة الحفظ في أي قسم أو سؤال أو قانون، وستجده هنا متى احتجته.', 'Tap the bookmark on any section, question or rule and it will wait for you here.')}</div>
          <div class="row" style="justify-content:center;gap:16px;margin-top:20px">${[['layers', t('أقسام', 'Sections')], ['help', t('أسئلة', 'Questions')], ['sparkle', t('قوانين', 'Rules')]].map(([i, l]) => `<div style="display:flex;flex-direction:column;align-items:center;gap:6px;color:var(--onSurfaceVariant)"><span style="width:48px;height:48px;border-radius:16px;display:grid;place-items:center;background:var(--surfaceContainer)">${ico(i, 22)}</span><span class="t-label">${l}</span></div>`).join('')}</div>
          <div class="cu-wrap" style="margin-top:26px">${btn(t('تصفّح المنهج', 'Browse the curriculum'), 'tonal', 'book')}</div>
        </div>`,
        { top: topbar({ title: t('المحفوظات', 'Saved') }), nav: 'curriculum' }),
    },
  });

  /* ---------- SCR-CUR-08 my files (Android storage-access picker) ---------- */
  const privacy = () => `<div class="row t-label" style="gap:10px;padding:12px 14px;border-radius:14px;background:var(--surfaceContainer);color:var(--onSurfaceVariant);line-height:1.5">${ico('shield', 20)}<span class="grow">${t('تبقى ملفاتك على جهازك. نحفظ رابطًا إليها فقط ولا نرفعها إلى أي خادم.', 'Your files stay on your phone. We keep a link only and never upload them.')}</span></div>`;
  const fileRow = (type, name, meta, err) => {
    const c = type === 'PDF' ? ['var(--incorrectContainer)', 'var(--incorrect)', 'file'] : ['color-mix(in srgb, var(--gem) 16%, var(--surface))', 'var(--gem)', 'eye'];
    return `<div class="cu-file" style="${err ? 'opacity:.6' : ''}"><span class="ft" style="background:${c[0]};color:${c[1]}">${ico(c[2], 20)}${type}</span><div class="grow" style="min-width:0"><div class="t-label-l" style="overflow-wrap:anywhere">${name}</div><div class="t-label muted" style="margin-top:3px">${meta}</div></div><span class="iconbtn" style="margin-inline-end:-12px">${ico('more', 22)}</span></div>`;
  };
  const filesList = (lost) => `
    ${privacy()}
    <div class="row between" style="margin:16px 0 0"><span class="t-label" style="font-weight:700;color:var(--primary)">${t('مرتبطة بدروس', 'Linked to lessons')}</span><span class="t-label muted num">2</span></div>
    ${fileRow('PDF', t('ملخص الكسور', 'Fractions summary'), `<span class="cu-ltr">1.2 MB</span> · ${t('كسور مختزلة', 'Reduced fractions')}`)}
    ${lost ? `<div class="card" style="background:var(--incorrectContainer);padding:12px 14px;margin:4px 0 6px">
        <div class="row" style="gap:10px;align-items:flex-start;color:var(--incorrect)">${ico('info', 20)}<div class="grow"><div class="t-label-l">${t('تعذّر فتح «أوراق عمل الوحدة 1»', 'Can’t open “Unit 1 worksheets”')}</div><div class="t-label" style="color:var(--onSurface);margin-top:3px;line-height:1.5">${t('ربما نُقل الملف أو حُذف، أو سُحب إذن الوصول إليه.', 'It may have moved, been deleted, or access was revoked.')}</div></div></div>
        <div class="row fs-col cu-wrap" style="gap:8px;margin-top:10px">${btn(t('اختره من جديد', 'Pick it again'), 'primary grow', 'folder').replace('class="btn primary grow', 'style="min-height:48px;font-size:var(--s15)" class="btn primary grow')}${btn(t('إزالة الرابط', 'Remove link'), 'outline')}</div></div>`
      : fileRow('PDF', t('أوراق عمل الوحدة 1', 'Unit 1 worksheets'), `<span class="cu-ltr">860 KB</span> · ${t('الأعداد والكسور', 'Numbers & fractions')}`)}
    <div class="row between" style="margin:14px 0 0"><span class="t-label" style="font-weight:700;color:var(--onSurfaceVariant)">${t('غير مرتبطة', 'Not linked')}</span><span class="t-label muted num">1</span></div>
    ${fileRow('JPG', t('صورة السبورة · 3 كانون الأول', 'Whiteboard · 3 December'), `<span class="cu-ltr">2.4 MB</span> · ${t('اربطه بدرس', 'Link to a lesson')}`)}`;
  const fab = () => `<span class="btn tonal cu-fab" style="min-height:56px">${ico('plus', 22)}${t('أضف ملفًا', 'Add file')}</span>`;
  register('SCR-CUR-08', {
    stage: 'g9', group: 'curriculum', title: 'My files', variants: ['en', 'fs2'],
    states: {
      empty: () => frame(`<div class="cu-wrap">
        <div style="text-align:center;padding:22px 8px 0">
          <span style="width:104px;height:104px;border-radius:52px;display:inline-grid;place-items:center;background:color-mix(in srgb, var(--gem) 14%, var(--surface));color:var(--gem)">${ico('folder', 48)}</span>
          <div class="t-title-l" style="margin-top:14px">${t('ضع ملخصاتك بجانب دروسك', 'Keep your notes next to your lessons')}</div>
          <div class="t-body muted" style="margin-top:4px">${t('ملف PDF أو صورة من جهازك، تفتحه من هنا متى شئت.', 'A PDF or photo from your phone, one tap away.')}</div>
        </div>
        <div style="margin-top:16px">${[['folder', t('اختر ملفًا من منتقي ملفات أندرويد', 'Pick a file in the Android file picker')], ['link', t('اربطه بدرس إن أردت', 'Link it to a lesson if you like')], ['eye', t('افتحه من هنا دون إنترنت', 'Open it here, even offline')]].map(([i, l], n) => `<div class="cu-step" style="align-items:center;min-height:44px"><span class="n" style="background:var(--surfaceContainer)">${n + 1}</span><span class="t-body grow">${l}</span><span style="color:var(--onSurfaceVariant)">${ico(i, 20)}</span></div>`).join('')}</div>
        <div style="margin-top:14px">${btn(t('اختر ملفًا', 'Choose a file'), 'primary block', 'folder')}</div>
        <div style="margin-top:12px">${privacy()}</div></div>`,
        { top: topbar({ title: t('ملفاتي', 'My files') }), nav: 'curriculum' }),
      filled: () => frame(filesList(false), { top: topbar({ title: t('ملفاتي', 'My files'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` }), nav: 'curriculum', overlay: fab() }),
      'permission-lost': () => frame(filesList(true), { top: topbar({ title: t('ملفاتي', 'My files'), actions: `<span class="iconbtn">${ico('search', 22)}</span>` }), nav: 'curriculum' }),
      'remove-confirm': () => frame(filesList(false), { top: topbar({ title: t('ملفاتي', 'My files') }), nav: 'curriculum', overlay: `<div class="scrim"></div>
        <div class="dialog cu-wrap"><span style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;background:var(--surfaceContainer);color:var(--onSurfaceVariant)">${ico('link', 24)}</span>
          <div class="t-title-l" style="margin-top:14px">${t('إزالة الرابط؟', 'Remove the link?')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('سيختفي «ملخص الكسور» من هذه القائمة فقط. يبقى الملف كما هو على جهازك.', '“Fractions summary” leaves this list only. The file stays on your phone.')}</div>
          <div class="row fs-col" style="gap:8px;margin-top:20px;justify-content:flex-end">${btn(t('إلغاء', 'Cancel'), 'text')}${btn(t('إزالة الرابط', 'Remove link'), 'tonal')}</div></div>` }),
    },
  });
})();
