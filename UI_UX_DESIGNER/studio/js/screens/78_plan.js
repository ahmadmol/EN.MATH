/* Plan & focus (Me tab): SCR-PLN-01 G9 weekly plan, 02 Bac reverse plan, 03 goal editor, 04 focus timer,
   05 break, 06 session result, 07 mini timer.
   Shares the G9 story of 75_progress.js: today = Tue 8 Dec 2026, week Sat 5 – Fri 11 Dec, goal 5 learning days,
   Sun 6 covered by a shield. Today's focus session = 2nd of the week (20 + 25 = 45 focus min).
   Bac: exam (estimated) Thu 20 May 2027 = 163 days from today, Tue 8 Dec 2026 (matches SCR-HOME-02). Runway origin is the week start, Mon 7 Dec. */
(function () {
  const { t, AR, M, topbar, btn, chip, progress, ring, companion, ico, icoFill, register } = K;

  const CSS = `
  .p78-seg.segmented { height: 48px; border-radius: 24px; margin: 2px 16px 10px; box-shadow: inset 0 0 0 1.5px var(--outline); }
  .p78-seg > span { display: flex; align-items: center; justify-content: center; gap: 6px; padding: 0 6px; text-align: center; line-height: 1.2; }
  .p78-seg > span svg { width: 18px; height: 18px; flex: none; }
  .p78-days { display: flex; gap: 4px; }
  .p78-days > div { flex: 1 1 0; min-width: 0; display: flex; flex-direction: column; align-items: center; gap: 6px; }
  .p78-day { width: 100%; max-width: 46px; height: 52px; border-radius: 16px; display: grid; place-items: center; }
  .p78-day svg { width: 18px; height: 18px; }
  .p78-dl { font-size: var(--s13); font-weight: 500; color: var(--onSurfaceVariant); text-align: center; line-height: 1.2; }
  .p78-task { display: flex; align-items: center; gap: 12px; min-height: 64px; padding: 10px 0; }
  .p78-task + .p78-task { border-top: 1px solid var(--gridLine); }
  .p78-check { width: 28px; height: 28px; border-radius: 14px; flex: none; display: grid; place-items: center; box-shadow: inset 0 0 0 2px var(--outline); }
  .p78-check.on { background: var(--primary); color: var(--onPrimary); box-shadow: none; }
  .p78-ticon { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; flex: none; }
  .p78-opt { display: flex; align-items: center; gap: 12px; min-height: 64px; padding: 10px 14px; border-radius: 18px; box-shadow: inset 0 0 0 1.5px var(--outline); background: var(--surface); }
  .p78-opt.sel { box-shadow: inset 0 0 0 2.5px var(--primary); background: var(--primaryContainer); color: var(--onPrimaryContainer); }
  .p78-radio { width: 22px; height: 22px; border-radius: 11px; flex: none; box-shadow: inset 0 0 0 2px var(--outline); }
  .p78-opt.sel .p78-radio { box-shadow: inset 0 0 0 2px var(--primary), inset 0 0 0 6px var(--primaryContainer); background: var(--primary); }
  .p78-lbl { font-size: var(--s14); font-weight: 600; margin: 18px 0 8px; }
  .p78-chips { display: flex; flex-wrap: wrap; gap: 8px; }
  .p78-chips .chip { height: 48px; padding: 0 16px; border-radius: 14px; font-size: var(--s14); box-shadow: inset 0 0 0 1.5px var(--outline); background: var(--surface); }
  .p78-chips .chip.sel { background: var(--primary); color: var(--onPrimary); box-shadow: none; }
  .p78-tl { position: relative; }
  .p78-ph { display: flex; gap: 12px; position: relative; padding-bottom: 14px; }
  .p78-ph .rail { width: 28px; flex: none; display: flex; flex-direction: column; align-items: center; }
  .p78-ph .rail i { flex: 1; width: 3px; border-radius: 2px; background: var(--outlineVariant); margin-top: 4px; }
  .p78-ph .dotb { width: 28px; height: 28px; border-radius: 14px; display: grid; place-items: center; flex: none; }
  .p78-timer { font-family: "Inter", var(--font-text); font-feature-settings: "tnum"; font-weight: 600; font-size: calc(var(--s44) * 1.3); line-height: 1; letter-spacing: -.02em; direction: ltr; }
  .p78-pill { position: absolute; left: 12px; right: 12px; bottom: 92px; z-index: 12; min-height: 64px; border-radius: 32px; display: flex; align-items: center; gap: 10px; padding: 8px 8px; box-shadow: var(--elev-float), 0 8px 24px rgba(0,0,0,.18); }
  .p78-pill .iconbtn { color: inherit; }
  body.fs-large .p78-dl small { display: none; }
  .p78 svg { flex-shrink: 0; }
  .p78-fsonly { display: none !important; }
  body.fs-large .p78-fsonly { display: flex !important; }
  body.fs-large .p78 .tb-title { white-space: normal; line-height: 1.2; }
  .p78-sub { max-width: 210px; line-height: 1.35; }
  `;
  if (!document.getElementById('p78-css')) { const s = document.createElement('style'); s.id = 'p78-css'; s.textContent = CSS; document.head.appendChild(s); }

  const frame = (...a) => K.frame(...a).replace('class="screen"', 'class="screen p78"');
  const num = (n, style = '') => `<span class="num" style="${style}">${n}</span>`;
  const chevEnd = (s = 20) => `<span style="color:var(--onSurfaceVariant);display:grid;place-items:center;flex:none">${ico(AR ? 'chevL' : 'chevR', s)}</span>`;
  const secTitle = (title, trail = '') => `<div class="section-title row between fs-wrap" style="margin:20px 0 8px;min-height:40px"><span>${title}</span>${trail}</div>`;
  const textLink = (label, icon = '') => `<span class="btn text" style="padding:0 8px;gap:4px">${icon ? ico(icon, 18) : ''}${label}</span>`;
  const dock = (inner, bare) => `<div style="padding:12px 20px 16px;${bare ? '' : 'border-top:1px solid var(--gridLine);background:var(--surface)'}">${inner}</div>`;

  const meTop = (tab, stageLabel = t('الصف التاسع', 'Grade 9'), who = 'lama') => `
    <div class="row" style="gap:12px;padding:6px 16px 6px">
      <span style="width:44px;height:44px;border-radius:22px;background:var(--primaryContainer);overflow:hidden;display:block;flex:none">${companion(who, '', 88, 'margin:-4px auto 0;width:66px;object-fit:cover;object-position:top')}</span>
      <div class="grow"><div class="t-label muted">${stageLabel}</div><div class="t-title" style="font-family:var(--font-display)">${t('أنا', 'Me')}</div></div>
      <span class="iconbtn tonal" aria-label="${t('الإعدادات', 'Settings')}">${ico('gear', 22)}</span>
    </div>
    <div class="segmented p78-seg" role="tablist">${[['prog', 'chart', t('التقدّم', 'Progress')], ['plan', 'flag', t('الخطة', 'Plan')], ['ach', 'trophy', t('الإنجازات', 'Badges')]].map(([k, i, l]) => `<span class="${k === tab ? 'on' : ''}" role="tab">${k === tab ? `<span class="fs-hide" style="display:flex">${ico(i, 18)}</span>` : ''}${l}</span>`).join('')}</div>`;

  const DAYS = [['س', 'Sa', '5'], ['ح', 'Su', '6'], ['ن', 'Mo', '7'], ['ث', 'Tu', '8'], ['ر', 'We', '9'], ['خ', 'Th', '10'], ['ج', 'Fr', '11']];
  /* day kinds: done, shield, today (partial), plan, rest, moved, missed */
  const dayStrip = (kinds, todayIdx) => `<div class="p78-days">${DAYS.map(([a, e, d], i) => {
    const k = kinds[i];
    const st = {
      done: ['background:var(--primary);color:var(--onPrimary)', icoFill('check', 18)],
      shield: ['background:color-mix(in srgb, var(--gem) 14%, var(--surface));color:var(--gem);box-shadow:inset 0 0 0 1.5px var(--gem)', icoFill('shield', 18)],
      today: ['background:var(--primaryContainer);color:var(--onPrimaryContainer);box-shadow:inset 0 0 0 2.5px var(--primary)', ico('clock', 18)],
      plan: ['background:var(--surface);color:var(--primary);box-shadow:inset 0 0 0 1.5px var(--outline)', ico('book', 18)],
      moved: ['background:var(--secondaryContainer);color:var(--onSecondaryContainer)', ico('book', 18)],
      rest: ['background:var(--surfaceContainer);color:var(--onSurfaceVariant)', ico('moon', 18)],
      missed: ['background:var(--surface);color:var(--onSurfaceVariant);box-shadow:inset 0 0 0 1.5px var(--outlineVariant)', ico('minus', 18)],
    }[k];
    return `<div><span class="p78-dl" style="${i === todayIdx ? 'color:var(--onSurface);font-weight:700' : ''}">${t(a, e)}</span><span class="p78-day" style="${st[0]}">${st[1]}</span><span class="p78-dl num" style="font-weight:500">${d}</span></div>`;
  }).join('')}</div>`;
  const dayKey = (items) => `<div class="row fs-wrap" style="gap:12px;margin-top:12px">${items.map(([i, fill, col, l]) => `<span class="row t-label muted" style="gap:6px"><span style="display:flex;color:${col}">${fill ? icoFill(i, 16) : ico(i, 16)}</span>${l}</span>`).join('')}</div>`;

  const task = (done, icon, tone, title, sub, trail = '') => `<div class="p78-task">
      <span class="p78-check ${done ? 'on' : ''}" role="checkbox" aria-checked="${done}">${done ? icoFill('check', 14) : ''}</span>
      <span class="p78-ticon" style="${tone}">${ico(icon, 20)}</span>
      <div class="grow"><div class="t-label-l" style="${done ? 'color:var(--onSurfaceVariant)' : ''}">${title}</div><div class="t-label muted" style="margin-top:3px">${done ? `<b style="color:var(--primary);font-weight:600">${t('تم', 'Done')}</b> · ` : ''}${sub}</div></div>${trail}</div>`;
  const TONE = { lesson: 'background:var(--primaryContainer);color:var(--onPrimaryContainer)', review: 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)', practice: 'background:color-mix(in srgb, var(--gem) 14%, var(--surface));color:var(--gem)', quiz: 'background:var(--hintContainer);color:var(--hint)' };

  /* =====================================================================
     SCR-PLN-01 · G9 weekly plan
     ===================================================================== */
  const goalRow = (icon, title, sub, pct, trail) => `<div class="p78-task"><span class="p78-ticon" style="${TONE.lesson}">${ico(icon, 20)}</span>
      <div class="grow"><div class="t-label-l">${title}</div><div class="t-label muted" style="margin-top:3px">${sub}</div><div style="margin-top:8px">${progress(pct)}</div></div>${trail || chevEnd()}</div>`;
  const weekHead = (sub) => `<div class="row between fs-wrap" style="gap:8px">
      <div><div class="t-label muted">${t('5 – 11 كانون الأول', '5 – 11 Dec')}</div><div class="t-title" style="font-family:var(--font-display)">${t('5 أيام تعلّم · نحو 20 دقيقة يوميًا', '5 learning days · about 20 min a day')}</div></div>
      <span class="iconbtn tonal" aria-label="${t('تعديل الإيقاع', 'Edit rhythm')}">${ico('pencil', 20)}</span></div>
      <div class="t-label muted" style="margin-top:4px">${sub}</div>`;
  const KEY = [['clock', false, 'var(--primary)', t('اليوم: <span class="ltr">2/3</span>', 'Today: 2/3')], ['check', true, 'var(--primary)', t('تم', 'Done')], ['book', false, 'var(--primary)', t('مخطط', 'Planned')], ['moon', false, 'var(--onSurfaceVariant)', t('راحة', 'Rest')], ['shield', true, 'var(--gem)', t('درع', 'Shield')]];
  register('SCR-PLN-01', {
    stage: 'g9', group: 'plan', title: 'G9 weekly plan', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        <div class="card fs-hide" style="padding:14px 14px 12px">
          ${weekHead(t('3 من 5 أيام · اليوم حُسب بعد المراجعة', '3 of 5 days · today counted after your review'))}
          <div style="margin-top:12px">${dayStrip(['done', 'shield', 'done', 'today', 'plan', 'plan', 'rest'], 3)}</div>
          ${dayKey(KEY)}
        </div>
        <div class="card fs-show" style="padding:12px 14px">
          <div class="row" style="gap:12px;min-height:48px"><span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;flex:none;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('flag', 22)}</span>
            <div class="grow"><div class="t-title">${t('هذا الأسبوع: <span class="ltr">3/5</span> أيام', 'This week: 3/5 days')}</div><div class="t-label muted">${t('اليوم: <span class="ltr">2/3</span>', 'Today: 2/3')}</div></div>
            <span class="iconbtn tonal" aria-label="${t('عرض الأسبوع', 'Show the week')}">${ico('chevL', 20).replace('<svg', '<svg style="transform:rotate(-90deg)"')}</span></div>
        </div>
        ${secTitle(t('اليوم · الثلاثاء', 'Today · Tuesday'), `<span class="t-label muted">${t('16 دقيقة', '16 min')}</span>`)}
        <div class="card raised" style="padding:0 14px">
          ${task(true, 'refresh', TONE.review, t('مراجعة · القواسم المشتركة', 'Review · Common divisors'), t('3 دقائق · كانت مستحقة اليوم', '3 min · due today'))}
          ${task(true, 'book', TONE.lesson, t('درس · الكسور المختزلة 3', 'Lesson · Reduced fractions 3'), t('8 دقائق', '8 min'))}
          ${task(false, 'pencil', TONE.practice, t('تدريب · مقارنة الكسور', 'Practice · Comparing fractions'), t('5 دقائق · 5 أسئلة', '5 min · 5 questions'), `<span class="iconbtn tonal" style="color:var(--primary)" aria-label="${t('ابدأ', 'Start')}">${icoFill('play', 20)}</span>`)}
        </div>
        <div class="row fs-col" style="gap:10px;margin-top:12px">${btn(t('جلسة تركيز 25 د', 'Focus 25 min'), 'primary grow', 'timer')}${btn(t('عنصر', 'Item'), 'outline', 'plus')}</div>
        ${secTitle(t('أهدافي', 'My goals'), textLink(t('هدف جديد', 'New goal'), 'plus'))}
        <div class="card" style="padding:0 14px">
          ${goalRow('target', t('الوحدة 1 كلها «ثابتة»', 'All of Unit 1 “proficient”'), t('3 من 6 مهارات · حتى 24 كانون الأول', '3 of 6 skills · by 24 Dec'), 50)}
          ${goalRow('timer', t('جلستا تركيز أسبوعيًا', 'Two focus sessions a week'), t('1 من 2 هذا الأسبوع', '1 of 2 this week'), 50)}
        </div>
        ${secTitle(t('بقية الأسبوع', 'Rest of the week'))}
        <div class="card" style="padding:0 14px">
          ${task(false, 'book', TONE.lesson, t('الأربعاء · الكسور المختزلة 4', 'Wed · Reduced fractions 4'), t('8 دقائق + تدريب 5 دقائق', '8 min + 5 min practice'))}
          ${task(false, 'exam', TONE.quiz, t('الخميس · اختبار قصير للوحدة 1', 'Thu · Unit 1 quiz'), t('8 أسئلة · 12 دقيقة', '8 questions · 12 min'))}
        </div>`, { top: meTop('plan'), nav: 'me' }),
      empty: () => frame(`
        <div class="card hero" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);position:relative;overflow:hidden;padding:18px">
          <div class="grid-paper" style="position:absolute;inset:0;opacity:.4"></div>
          <div class="fs-hide" style="position:absolute;bottom:-8px;${AR ? 'left' : 'right'}:-4px">${companion('lama', 'thinking', 132)}</div>
          <div class="fs-full" style="position:relative;max-width:220px">
            <div class="t-title-l">${t('لنرتّب أسبوعك', "Let's shape your week")}</div>
            <div class="t-body" style="opacity:.9;margin-top:4px">${t('خطوتان، ونقترح عليك الدروس والمراجعات بحسب إتقانك.', 'Two choices, then we suggest lessons and reviews from your mastery.')}</div>
          </div>
        </div>
        <div class="p78-lbl">${t('1. أي أيام تناسبك؟', '1. Which days suit you?')}</div>
        <div class="p78-chips">${DAYS.map(([a, e], i) => `<span class="chip ${[0, 2, 3, 4, 5].includes(i) ? 'sel' : ''}" style="min-width:48px;justify-content:center;padding:0 10px">${[0, 2, 3, 4, 5].includes(i) ? icoFill('check', 14) : ''}${t(['السبت', 'الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة'][i], ['Sat', 'Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri'][i])}</span>`).join('')}</div>
        <div class="t-label muted" style="margin-top:8px">${t('5 أيام مختارة. يمكن البدء بثلاثة أيضًا.', '5 days chosen. Starting with 3 is fine too.')}</div>
        <div class="p78-lbl">${t('2. كم دقيقة في اليوم؟', '2. Minutes per day?')}</div>
        <div class="p78-chips">${['10', '20', '30', '45'].map((m) => `<span class="chip ${m === '20' ? 'sel' : ''}" style="min-width:72px;justify-content:center">${t(`${m} د`, `${m} min`)}</span>`).join('')}</div>
        <div class="card" style="margin-top:18px;display:flex;gap:12px;align-items:center">
          <span style="color:var(--primary);display:flex">${ico('sparkle', 24)}</span>
          <div class="grow t-label" style="line-height:1.5">${t('بهذا الإيقاع تنهي الوحدة 1 في نحو أسبوعين، مع مراجعة كل مهارة في موعدها.', 'At this pace you finish Unit 1 in about two weeks, with each skill reviewed on time.')}</div>
        </div>`, { top: meTop('plan'), nav: 'me', bottom: dock(btn(t('اصنع خطتي', 'Build my plan'), 'primary block')) }),
      replanned: () => frame(`
        <div class="card" style="padding:14px 14px 12px">
          ${weekHead(t('الخميس اليوم · 3 من 5', 'Today is Thursday · 3 of 5'))}
          <div style="margin-top:12px">${dayStrip(['done', 'shield', 'done', 'done', 'shield', 'moved', 'moved'], 5)}</div>
          ${dayKey([['clock', false, 'var(--primary)', t('اليوم: <span class="ltr">2/3</span>', 'Today: 2/3')], ['check', true, 'var(--primary)', t('تم', 'Done')], ['shield', true, 'var(--gem)', t('غطّاه درع', 'Shield')], ['book', false, 'var(--onSecondaryContainer)', t('نُقل إليه', 'Moved here')]])}
        </div>
        <div class="card" style="margin-top:12px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:flex-start">
          <span style="display:flex;flex:none;margin-top:2px">${ico('refresh', 24)}</span>
          <div class="grow"><div class="t-label-l">${t('رتّبنا الأسبوع من جديد', 'We reshuffled your week')}</div>
            <div class="t-label" style="margin-top:4px;line-height:1.5">${t('لم يتسع الأربعاء، وهذا يحدث؛ غطّاه درعك. نقلنا درسه إلى اليوم، والاختبار القصير إلى الجمعة. لا يزيد اليوم على 20 دقيقة.', "Wednesday didn't fit, and that happens; your shield covered it. Its lesson moved to today, the quiz to Friday. Today stays under 20 min.")}</div>
            <div class="row fs-wrap" style="gap:8px;margin-top:10px">${btn(t('حسنًا', 'OK'), 'tonal').replace('class="btn tonal', 'style="background:var(--surface);color:var(--onSurface)" class="btn tonal')}${btn(t('تراجع', 'Undo'), 'text').replace('class="btn text', 'style="color:var(--onSecondaryContainer)" class="btn text')}</div></div>
        </div>
        ${secTitle(t('اليوم · الخميس', 'Today · Thursday'), `<span class="t-label muted">${t('18 دقيقة', '18 min')}</span>`)}
        <div class="card raised" style="padding:0 14px">
          ${task(false, 'book', TONE.lesson, t('درس · الكسور المختزلة 4', 'Lesson · Reduced fractions 4'), t('8 دقائق · نُقل من الأربعاء', '8 min · moved from Wednesday'), `<span class="chip warn" style="height:28px">${t('منقول', 'Moved')}</span>`)}
          ${task(false, 'pencil', TONE.practice, t('تدريب · مقارنة الكسور', 'Practice · Comparing fractions'), t('5 دقائق', '5 min'))}
          ${task(false, 'refresh', TONE.review, t('مراجعة · القاسم المشترك الأكبر', 'Review · The GCD'), t('5 دقائق · مستحقة اليوم', '5 min · due today'))}
        </div>`, { top: meTop('plan'), nav: 'me' }),
    },
  });

  /* =====================================================================
     SCR-PLN-02 · Bac reverse plan from the exam date
     ===================================================================== */
  const PH = (adj) => adj ? [
    ['now', t('النهايات والاستمرار', 'Limits & continuity'), t('7 كانون الأول – 10 كانون الثاني · 5 أسابيع', '7 Dec – 10 Jan · 5 weeks'), 46],
    ['next', t('الاشتقاق ودراسة التوابع', 'Derivatives & function study'), t('11 كانون الثاني – 7 شباط · 4 أسابيع', '11 Jan – 7 Feb · 4 weeks')],
    ['next', t('التوابع اللوغاريتمية والأسية', 'Log & exponential functions'), t('8 شباط – 7 آذار · 4 أسابيع', '8 Feb – 7 Mar · 4 weeks')],
    ['next', t('التكامل والمتتاليات', 'Integrals & sequences'), t('8 آذار – 11 نيسان · 5 أسابيع', '8 Mar – 11 Apr · 5 weeks')],
    ['next', t('الأعداد العقدية والاحتمالات', 'Complex numbers & probability'), t('12 نيسان – 2 أيار · 3 أسابيع', '12 Apr – 2 May · 3 weeks')],
    ['review', t('مراجعة شاملة و4 امتحانات تجريبية', 'Full review & 4 mock exams'), t('3 – 19 أيار', '3 – 19 May')],
  ] : [
    ['now', t('النهايات والاستمرار', 'Limits & continuity'), t('7 كانون الأول – 3 كانون الثاني · 4 أسابيع', '7 Dec – 3 Jan · 4 weeks'), 46],
    ['next', t('الاشتقاق ودراسة التوابع', 'Derivatives & function study'), t('4 – 31 كانون الثاني · 4 أسابيع', '4 – 31 Jan · 4 weeks')],
    ['next', t('التوابع اللوغاريتمية والأسية', 'Log & exponential functions'), t('1 – 28 شباط · 4 أسابيع', '1 – 28 Feb · 4 weeks')],
    ['next', t('التكامل والمتتاليات', 'Integrals & sequences'), t('1 آذار – 4 نيسان · 5 أسابيع', '1 Mar – 4 Apr · 5 weeks')],
    ['next', t('الأعداد العقدية والاحتمالات', 'Complex numbers & probability'), t('5 – 25 نيسان · 3 أسابيع', '5 – 25 Apr · 3 weeks')],
    ['buffer', t('أسبوع احتياط', 'Buffer week'), t('26 نيسان – 2 أيار · لما يتأخر', '26 Apr – 2 May · for whatever slips')],
    ['review', t('مراجعة شاملة و4 امتحانات تجريبية', 'Full review & 4 mock exams'), t('3 – 19 أيار', '3 – 19 May')],
  ];
  /* runway: day offsets from the week start, Mon 7 Dec (0), to the exam (164); today is day 1 */
  const runway = (adj) => {
    const segs = adj ? [[0, 35, 'now'], [35, 63, 'a'], [63, 91, 'b'], [91, 126, 'a'], [126, 147, 'b'], [147, 164, 'r']]
      : [[0, 28, 'now'], [28, 56, 'a'], [56, 84, 'b'], [84, 119, 'a'], [119, 140, 'b'], [140, 147, 'buf'], [147, 164, 'r']];
    const W = 320, X = (d) => (AR ? W - (d / 164) * W : (d / 164) * W);
    const fill = { now: 'var(--onPrimary)', a: 'color-mix(in srgb, var(--onPrimary) 55%, transparent)', b: 'color-mix(in srgb, var(--onPrimary) 38%, transparent)', buf: 'url(#p78-buf)', r: 'var(--tertiary)' };
    const months = [[0, t('كانون 1', 'Dec')], [25, t('كانون 2', 'Jan')], [56, t('شباط', 'Feb')], [84, t('آذار', 'Mar')], [115, t('نيسان', 'Apr')], [145, t('أيار', 'May')]];
    return `<svg width="100%" height="44" viewBox="0 0 ${W} 44" preserveAspectRatio="none" style="display:block;overflow:visible" role="img" aria-label="${t('توزيع الوحدات حتى الامتحان', 'Units laid out until the exam')}">
      <defs><pattern id="p78-buf" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="6" height="6" fill="transparent"/><rect width="2.5" height="6" fill="var(--onPrimary)" fill-opacity=".7"/></pattern></defs>
      ${segs.map(([a, b, k]) => { const x1 = Math.min(X(a), X(b)), w = Math.abs(X(b) - X(a)); return `<rect x="${(x1 + 1.5).toFixed(1)}" y="12" width="${(w - 3).toFixed(1)}" height="14" rx="5" fill="${fill[k]}"/>`; }).join('')}
      <line x1="${X(1)}" x2="${X(1)}" y1="4" y2="34" stroke="var(--onPrimary)" stroke-width="2.5"/>
      ${months.map(([d]) => `<line x1="${X(d)}" x2="${X(d)}" y1="30" y2="36" stroke="var(--onPrimary)" stroke-opacity=".6" stroke-width="1.5"/>`).join('')}
    </svg>
    <div style="position:relative;height:calc(var(--s12) * 1.7);margin-top:2px">${months.map(([d, l], i) => `<span class="${i % 2 ? 'fs-hide' : ''}" style="position:absolute;${AR ? 'right' : 'left'}:${((d / 164) * 100).toFixed(1)}%;font-size:var(--s12);opacity:.85;white-space:nowrap">${l}</span>`).join('')}</div>`;
  };
  const examHero = (adj) => `
    <div class="card hero" style="background:var(--primary);color:var(--onPrimary);position:relative;overflow:hidden;padding:16px 16px 12px">
      <div class="row between fs-wrap" style="position:relative;gap:10px;align-items:flex-start">
        <div><div class="row t-label" style="gap:6px;opacity:.85">${ico('flag', 16)}${t('امتحان البكالوريا · موعد تقديري', 'Bac exam · estimated date')}</div>
          <div class="t-title-l" style="margin-top:2px">${t('الخميس 20 أيار 2027', 'Thursday 20 May 2027')}</div></div>
        <div style="text-align:center">${num('163', 'font-size:var(--s30);font-weight:700;line-height:1')}<div class="t-label" style="opacity:.85">${t('يومًا', 'days')}</div></div>
      </div>
      <div style="position:relative;margin-top:14px">${runway(adj)}</div>
      <div class="row fs-wrap t-label" style="position:relative;gap:12px;margin-top:4px;opacity:.92">
        <span class="row" style="gap:6px"><span style="width:3px;height:14px;background:var(--onPrimary);border-radius:2px"></span>${t('أنت هنا', 'You are here')}</span>
        ${adj ? '' : `<span class="row" style="gap:6px"><svg width="16" height="10"><rect width="16" height="10" rx="3" fill="url(#p78-buf)" stroke="var(--onPrimary)" stroke-opacity=".6"/></svg>${t('احتياط', 'Buffer')}</span>`}
        <span class="row" style="gap:6px"><span style="width:16px;height:10px;border-radius:3px;background:var(--tertiary)"></span>${t('مراجعة وامتحانات', 'Review & mocks')}</span>
      </div>
    </div>`;
  const phases = (adj) => `<div class="p78-tl">${PH(adj).map(([k, n, d, pct], i, arr) => {
    const dot = { now: `<span class="dotb" style="background:var(--primary);color:var(--onPrimary)">${icoFill('play', 14)}</span>`, next: `<span class="dotb" style="box-shadow:inset 0 0 0 2px var(--outline);color:var(--onSurfaceVariant)"><span class="num" style="font-size:var(--s12)">${i + 1}</span></span>`,
      buffer: `<span class="dotb" style="background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant)">${ico('shield', 16)}</span>`, review: `<span class="dotb" style="background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('exam', 16)}</span>` }[k];
    return `<div class="p78-ph"><div class="rail">${dot}${i < arr.length - 1 ? '<i></i>' : ''}</div>
      <div class="grow" style="${k === 'now' ? 'background:var(--surfaceContainer);border-radius:16px;padding:10px 12px;margin-top:-4px' : 'padding-top:2px'}">
        <div class="row between" style="gap:8px"><span class="t-label-l">${n}</span>${k === 'now' ? `<span class="chip" style="height:26px;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${t('الآن', 'Now')}</span>` : ''}</div>
        <div class="t-label muted" style="margin-top:2px">${d}</div>
        ${k === 'now' ? `<div class="row" style="gap:10px;margin-top:8px"><div class="grow">${progress(pct)}</div><span class="num" style="font-size:var(--s13)">${pct}%</span></div><div class="t-label muted" style="margin-top:4px">${t('إتقان الوحدة · 6 من 13 مهارة ثابتة فأعلى', 'Unit mastery · 6 of 13 skills proficient+')}</div>` : ''}
      </div></div>`;
  }).join('')}</div>`;
  register('SCR-PLN-02', {
    stage: 'bac', group: 'plan', title: 'Bac reverse plan', variants: ['en', 'fs2'],
    states: {
      default: () => frame(`
        ${examHero(false)}
        <div class="row fs-col" style="gap:8px;margin-top:12px;align-items:stretch">
          <div class="card grow" style="padding:12px 14px"><div class="t-label muted">${t('هذا الأسبوع', 'This week')}</div><div class="row" style="gap:6px;align-items:baseline;margin-top:2px">${num('2/5', 'font-size:var(--s22);font-weight:700')}<span class="t-label">${t('جلسات', 'sessions')}</span></div><div class="t-label muted">${t('40 دقيقة لكل جلسة', '40 min each')}</div></div>
          <div class="card grow" style="padding:12px 14px"><div class="t-label muted">${t('على المسار', 'On track')}</div><div class="row" style="gap:6px;align-items:baseline;margin-top:2px;color:var(--correct)">${icoFill('check', 18)}<span class="t-label-l">${t('في الموعد', 'On time')}</span></div><div class="t-label muted">${t('أسبوع احتياط محفوظ', '1 buffer week kept')}</div></div>
        </div>
        ${secTitle(t('من الآن حتى الامتحان', 'From now to the exam'), `<span class="t-label muted">${t('23 أسبوعًا', '23 weeks')}</span>`)}
        ${phases(false)}
        <div class="t-label muted row" style="gap:8px;margin-top:4px;align-items:flex-start">${ico('info', 18)}<span>${t('تُبنى الخطة عكسيًا من الموعد، وتتكيّف مع إتقانك كل أسبوع. عدّل الموعد عند صدور البرنامج الرسمي.', 'Built backwards from the date and adjusted to your mastery each week. Update the date when the official timetable is out.')}</span></div>`,
        { top: topbar({ title: t('الخطة حتى الامتحان', 'Plan to the exam'), actions: `<span class="iconbtn" aria-label="${t('تعديل', 'Edit')}">${ico('pencil', 22)}</span>` }), nav: 'me' }),
      setup: () => frame(`
        <div class="t-body muted">${t('نبدأ من يوم الامتحان ونعود إلى اليوم، فنوزّع الوحدات على الأسابيع المتاحة.', 'We start at exam day and work back to today, spreading units over the weeks you have.')}</div>
        <div class="p78-lbl">${t('موعد الامتحان', 'Exam date')}</div>
        <div class="field focus" style="justify-content:space-between"><span class="row" style="gap:10px">${ico('flag', 20)}<span class="t-label-l">${t('الخميس 20 أيار 2027', 'Thursday 20 May 2027')}</span></span><span style="color:var(--primary);display:flex">${ico('pencil', 20)}</span></div>
        <div class="helper">${t('تقديري حتى يصدر البرنامج الرسمي · 163 يومًا', 'Estimated until the official timetable · 163 days')}</div>
        <div class="p78-lbl">${t('جلسات في الأسبوع', 'Sessions per week')}</div>
        <div class="p78-chips">${['3', '4', '5', '6'].map((m) => `<span class="chip ${m === '5' ? 'sel' : ''}" style="min-width:64px;justify-content:center">${m}</span>`).join('')}</div>
        <div class="p78-lbl">${t('مدة الجلسة', 'Session length')}</div>
        <div class="p78-chips">${['25', '40', '60'].map((m) => `<span class="chip ${m === '40' ? 'sel' : ''}" style="min-width:88px;justify-content:center">${t(`${m} دقيقة`, `${m} min`)}</span>`).join('')}</div>
        <div class="card" style="margin-top:18px;background:var(--correctContainer);display:flex;gap:12px;align-items:flex-start">
          <span style="color:var(--correct);display:flex;flex:none;margin-top:2px">${icoFill('check', 22)}</span>
          <div class="grow"><div class="t-label-l">${t('خطة ممكنة ومريحة', 'A doable, calm plan')}</div>
            <div class="t-label" style="margin-top:4px;line-height:1.5">${t('23 أسبوعًا × 5 جلسات = 115 جلسة. تكفي المنهج مع أسبوع احتياط و4 امتحانات تجريبية.', '23 weeks × 5 sessions = 115 sessions. Enough for the syllabus, a buffer week and 4 mock exams.')}</div></div>
        </div>`, { top: topbar({ title: t('إعداد الخطة', 'Set up the plan') }), bottom: dock(btn(t('اعرض خطتي', 'Show my plan'), 'primary block')) }),
      adjusted: () => frame(`
        ${examHero(true)}
        <div class="card" style="margin-top:12px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:flex-start">
          <span style="display:flex;flex:none;margin-top:2px">${ico('shield', 24)}</span>
          <div class="grow"><div class="t-label-l">${t('النهايات تحتاج أسبوعًا إضافيًا', 'Limits need one more week')}</div>
            <div class="t-label" style="margin-top:4px;line-height:1.5">${t('استخدمنا أسبوع الاحتياط، فبقي موعد المراجعة كما هو ولم يزد حمل أي يوم.', 'We used the buffer week, so the review dates hold and no day got heavier.')}</div>
            <div class="row fs-wrap" style="gap:8px;margin-top:10px">${btn(t('حسنًا', 'OK'), 'tonal').replace('class="btn tonal', 'style="background:var(--surface);color:var(--onSurface)" class="btn tonal')}${btn(t('أضف جلسة أسبوعية', 'Add a weekly session'), 'text').replace('class="btn text', 'style="color:var(--onSecondaryContainer)" class="btn text')}</div></div>
        </div>
        ${secTitle(t('الخطة بعد التعديل', 'Adjusted plan'), `<span class="t-label muted">${t('لا احتياط متبقٍ', 'No buffer left')}</span>`)}
        ${phases(true)}`,
        { top: topbar({ title: t('الخطة حتى الامتحان', 'Plan to the exam'), actions: `<span class="iconbtn" aria-label="${t('تعديل', 'Edit')}">${ico('pencil', 22)}</span>` }), nav: 'me' }),
    },
  });

  /* =====================================================================
     SCR-PLN-03 · Add / edit a goal
     ===================================================================== */
  const lvGlyph = (f, s = 20) => { const r = 8.5, c = 'currentColor';
    const pie = (x) => { const a = x * 2 * Math.PI; return `<path d="M12 12 L12 ${12 - r} A${r} ${r} 0 ${x > 0.5 ? 1 : 0} 1 ${(12 + r * Math.sin(a)).toFixed(2)} ${(12 - r * Math.cos(a)).toFixed(2)} Z" fill="${c}"/>`; };
    return `<svg width="${s}" height="${s}" viewBox="0 0 24 24" aria-hidden="true">${f === 1 ? `<circle cx="12" cy="12" r="9.5" fill="${c}"/><path d="M8 12.3l2.7 2.7L16.2 9.4" fill="none" stroke="var(--surface)" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>` : `<circle cx="12" cy="12" r="${r}" fill="none" stroke="${c}" stroke-width="2"/>${pie(f)}`}</svg>`; };
  const goalForm = ({ edit, tight }) => `
    <div class="p78-lbl" style="margin-top:6px">${t('نوع الهدف', 'Goal type')}</div>
    <div class="stack" style="--gap:8px">
      ${[['target', t('إتقان وحدة أو مهارة', 'Master a unit or skill'), t('يُقاس بإجاباتك، لا بالوقت', 'Measured by your answers, not time'), true],
         ['clock', t('إيقاع أسبوعي', 'Weekly rhythm'), t('عدد أيام التعلّم في الأسبوع', 'Learning days per week')],
         ['timer', t('جلسات تركيز', 'Focus sessions'), t('عدد الجلسات في الأسبوع', 'Sessions per week')]].map(([i, l, s, sel]) => `<div class="p78-opt ${sel ? 'sel' : ''}"><span class="p78-radio"></span><span style="display:flex;color:${sel ? 'inherit' : 'var(--primary)'}">${ico(i, 22)}</span><div class="grow"><div class="t-label-l">${l}</div><div class="t-label" style="margin-top:2px;opacity:.8">${s}</div></div></div>`).join('')}
    </div>
    <div class="p78-lbl">${t('المحتوى', 'Content')}</div>
    <div class="p78-opt"><span class="p78-ticon" style="${TONE.lesson}">${ico('layers', 20)}</span><div class="grow"><div class="t-label muted">${t('الوحدة 1 · الجبر', 'Unit 1 · Algebra')}</div><div class="t-label-l">${t('الأعداد والكسور · 6 مهارات', 'Numbers & fractions · 6 skills')}</div></div>${chevEnd()}</div>
    <div class="p78-lbl">${t('المستوى المطلوب', 'Target level')}</div>
    <div class="p78-chips">${[[0.25, t('مألوفة', 'Familiar')], [0.5, t('ثابتة', 'Proficient'), true], [1, t('متقنة', 'Mastered')]].map(([f, l, sel]) => `<span class="chip ${sel ? 'sel' : ''}" style="gap:8px">${lvGlyph(f)}${l}</span>`).join('')}</div>
    <div class="p78-lbl">${t('الموعد', 'By when')}</div>
    <div class="field ${tight ? 'error' : ''}" style="justify-content:space-between"><span class="row" style="gap:10px">${ico('clock', 20)}<span class="t-label-l">${tight ? t('الخميس 10 كانون الأول', 'Thursday 10 Dec') : t('الخميس 24 كانون الأول', 'Thursday 24 Dec')}</span></span><span class="t-label muted">${tight ? t('بعد يومين', 'in 2 days') : t('بعد 16 يومًا', 'in 16 days')}</span></div>
    ${tight ? `<div class="card" style="margin-top:10px;background:var(--secondaryContainer);color:var(--onSecondaryContainer);display:flex;gap:12px;align-items:flex-start">
        <span style="display:flex;flex:none;margin-top:2px">${ico('info', 22)}</span>
        <div class="grow"><div class="t-label-l">${t('الموعد ضيّق قليلًا', 'That date is a bit tight')}</div>
          <div class="t-label" style="margin-top:4px;line-height:1.5">${t('بقيت 3 مهارات، والثبات يحتاج إجابات في يومين مختلفين على الأقل. نقترح 24 كانون الأول.', '3 skills remain, and proficiency needs answers on at least 2 different days. We suggest 24 Dec.')}</div>
          <div style="margin-top:10px">${btn(t('استخدم 24 كانون الأول', 'Use 24 Dec'), 'tonal').replace('class="btn tonal', 'style="background:var(--surface);color:var(--onSurface)" class="btn tonal')}</div></div></div>`
      : `<div class="card" style="margin-top:10px;display:flex;gap:12px;align-items:center;padding:12px 14px">
        <span style="color:var(--correct);display:flex">${icoFill('check', 20)}</span>
        <div class="grow t-label" style="line-height:1.5">${t('واقعي: بقيت 3 مهارات · نحو 6 جلسات قصيرة في 16 يومًا.', 'Realistic: 3 skills left · about 6 short sessions in 16 days.')}</div></div>`}
    <div class="row" style="gap:12px;margin-top:18px;min-height:56px">
      <span style="display:flex;color:var(--primary)">${ico('bell', 22)}</span>
      <div class="grow"><div class="t-label-l">${t('تذكير لطيف', 'Gentle reminder')}</div><div class="t-label muted">${t('الساعة 5 مساءً في أيام خطتك فقط', '5 pm, on your plan days only')}</div></div>
      <span class="switch on" role="switch" aria-checked="true"></span>
    </div>
    ${edit ? `<div style="margin-top:12px;display:flex;justify-content:center">${btn(t('حذف الهدف', 'Delete goal'), 'text', 'trash').replace('class="btn text', 'style="color:var(--incorrect)" class="btn text')}</div>` : ''}`;
  const goalTop = (edit) => `<div class="topbar"><span class="iconbtn" aria-label="${t('إغلاق', 'Close')}">${ico('x', 24)}</span><div class="tb-title">${edit ? t('تعديل الهدف', 'Edit goal') : t('هدف جديد', 'New goal')}</div></div>`;
  register('SCR-PLN-03', {
    stage: 'g9', group: 'plan', title: 'Add / edit goal', variants: ['en', 'fs2'],
    states: {
      create: () => frame(goalForm({}), { top: goalTop(false), bottom: dock(btn(t('حفظ الهدف', 'Save goal'), 'primary block')) }),
      edit: () => frame(goalForm({ edit: true }), { top: goalTop(true), bottom: dock(btn(t('حفظ التغييرات', 'Save changes'), 'primary block')) }),
      // The warning stays visible next to the decision: the safer date is the main action, saving as-is is explicit.
      'too-tight': () => frame(goalForm({ tight: true }), { top: goalTop(false), bottom: dock(`<div class="row t-label" style="gap:8px;color:var(--onSecondaryContainer);background:var(--secondaryContainer);border-radius:12px;padding:8px 12px;margin-bottom:10px">${ico('info', 18)}<span class="grow">${t('الموعد ضيّق · نقترح 24 كانون الأول', 'Tight date · we suggest 24 Dec')}</span></div>
        <div class="row fs-col" style="gap:10px">${btn(t('احفظ على أي حال', 'Save anyway'), 'outline')}${btn(t('استخدم 24 كانون الأول', 'Use 24 Dec'), 'primary grow')}</div>`) }),
      'delete-confirm': () => frame(goalForm({ edit: true }), { top: goalTop(true), bottom: dock(btn(t('حفظ التغييرات', 'Save changes'), 'primary block')),
        overlay: `<div class="scrim"></div><div class="dialog">
          <div style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;background:var(--incorrectContainer);color:var(--incorrect)">${ico('trash', 24)}</div>
          <div class="t-title-l" style="margin-top:14px">${t('حذف هذا الهدف؟', 'Delete this goal?')}</div>
          <div class="t-body muted" style="margin-top:6px">${t('يُزال الهدف وحده. إتقانك وتقدّمك في الوحدة 1 يبقيان كما هما، ويمكنك التراجع لثوانٍ بعد الحذف.', 'Only the goal is removed. Your Unit 1 mastery and progress stay as they are, and you can undo for a few seconds.')}</div>
          <div class="row fs-col" style="gap:8px;margin-top:20px;justify-content:flex-end">${btn(t('إبقاء الهدف', 'Keep goal'), 'text')}${btn(t('حذف', 'Delete'), 'danger')}</div>
        </div>` }),
    },
  });

  /* =====================================================================
     SCR-PLN-04 · Focus timer
     ===================================================================== */
  const bigRing = (pct, size, color, inner, track = 'var(--surfaceContainerHigh)', dashed = false) => {
    const sw = 14, r = (size - sw) / 2, c = 2 * Math.PI * r, off = c * (1 - pct / 100);
    const ticks = Array.from({ length: 60 }, (_, i) => { const a = (i / 60) * 2 * Math.PI, r1 = r - sw / 2 - 8, r2 = r1 - (i % 5 ? 4 : 8); return `<line x1="${size / 2 + r1 * Math.sin(a)}" y1="${size / 2 - r1 * Math.cos(a)}" x2="${size / 2 + r2 * Math.sin(a)}" y2="${size / 2 - r2 * Math.cos(a)}" stroke="var(--outlineVariant)" stroke-width="${i % 5 ? 1.5 : 2.5}" stroke-linecap="round"/>`; }).join('');
    return `<div style="position:relative;width:${size}px;height:${size}px;margin:0 auto">
      <svg width="${size}" height="${size}" style="position:absolute;inset:0" aria-hidden="true">${ticks}
        <circle cx="${size / 2}" cy="${size / 2}" r="${r}" fill="none" stroke="${track}" stroke-width="${sw}"/>
        <circle cx="${size / 2}" cy="${size / 2}" r="${r}" fill="none" stroke="${color}" stroke-width="${sw}" stroke-linecap="round" stroke-dasharray="${dashed ? '2 10' : `${c} ${c}`}" stroke-dashoffset="${dashed ? 0 : off}" transform="rotate(-90 ${size / 2} ${size / 2})${AR ? '' : ''}"/>
      </svg>
      <div style="position:absolute;inset:0;display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center">${inner}</div></div>`;
  };
  const rounds = (cur) => `<div class="row" style="gap:6px;justify-content:center" aria-label="${t('جولة تركيز ثم استراحة', 'Focus round, then a break')}">
      ${[['f', 1], ['b', 1]].map(([k, n], i) => { const done = i < cur, on = i === cur; return `<span style="height:10px;border-radius:5px;width:${k === 'f' ? 44 : 18}px;background:${done ? 'var(--primary)' : on ? (k === 'b' ? 'var(--secondary)' : 'color-mix(in srgb, var(--primary) 45%, var(--surfaceContainerHigh))') : 'var(--surfaceContainerHigh)'}"></span>`; }).join('')}
    </div>`;
  const focusTop = (label) => `<div class="row" style="gap:8px;padding:4px 12px">
      <span class="iconbtn" aria-label="${t('تصغير', 'Minimize')}">${ico('chevL', 24).replace('<path', '<path transform="rotate(-90 12 12)"')}</span>
      <div class="grow" style="text-align:center"><div class="t-label-l">${label}</div></div>
      <span class="iconbtn" aria-label="${t('المزيد', 'More')}">${ico('more', 24)}</span></div>`;
  const linkedTask = () => `<div class="row" style="justify-content:center;margin-top:4px"><span class="chip" style="height:40px;padding:0 14px;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('book', 18)}${t('الكسور المختزلة · الدرس 3', 'Reduced fractions · Lesson 3')}</span></div>`;
  const timerFace = (time, sub, paused) => `<div class="p78-timer" style="${paused ? 'color:var(--onSurfaceVariant)' : ''}">${time}</div><div class="t-label muted p78-sub" style="margin-top:8px">${sub}</div>`;
  const controls = (paused) => `<div class="row" style="justify-content:center;gap:28px;margin-top:20px">
      <div style="display:flex;flex-direction:column;align-items:center;gap:6px"><span class="iconbtn tonal" style="width:56px;height:56px;border-radius:28px" aria-label="${t('إنهاء', 'End')}">${ico('x', 24)}</span><span class="t-label muted">${t('إنهاء', 'End')}</span></div>
      <div style="display:flex;flex-direction:column;align-items:center;gap:6px"><span style="width:80px;height:80px;border-radius:40px;display:grid;place-items:center;background:var(--primary);color:var(--onPrimary);box-shadow:var(--elev-float)">${paused ? icoFill('play', 32) : icoFill('pause', 30).replace('fill="currentColor"', 'fill="none"').replace('stroke-width="1.2"', 'stroke-width="3.4"')}</span><span class="t-label-l">${paused ? t('متابعة', 'Resume') : t('إيقاف مؤقت', 'Pause')}</span></div>
      <div style="display:flex;flex-direction:column;align-items:center;gap:6px"><span class="iconbtn tonal" style="width:56px;height:56px;border-radius:28px" aria-label="${t('5 دقائق إضافية', '5 more minutes')}"><span class="num" style="font-size:var(--s14);direction:ltr;unicode-bidi:isolate">+5</span></span><span class="t-label muted">${t('دقائق', 'min')}</span></div>
    </div>`;
  const focusRun = (paused, time = '18:24', pct = 73.6) => frame(`
      ${linkedTask()}
      <div style="margin-top:28px">${bigRing(pct, 292, paused ? 'var(--outline)' : 'var(--primary)', timerFace(time, paused ? t('متوقفة مؤقتًا · من 25:00', 'Paused · of 25:00') : t('من 25:00 · ثم استراحة 5 د', 'of 25:00 · then a 5-min break'), paused))}</div>
      <div style="margin-top:18px">${rounds(0)}</div>
      ${controls(paused)}
      <div class="row t-label muted" style="gap:8px;justify-content:center;margin-top:22px">${ico('bell', 18)}<span>${paused ? t('الإيقاف لا يُحسب عليك، والوقت المنجز محفوظ.', "Pausing doesn't count against you; time done is saved.") : t('الإشعارات صامتة حتى نهاية الجولة', 'Notifications are silent until the round ends')}</span></div>`,
    { top: focusTop(paused ? t('الجلسة متوقفة', 'Session paused') : t('جلسة تركيز', 'Focus session')),
      bottom: dock(btn(t('افتح الدرس والمؤقت يعمل', 'Open the lesson, timer keeps going'), 'tonal block', 'book')) });
  register('SCR-PLN-04', {
    stage: 'g9', group: 'plan', title: 'Focus timer', variants: ['en', 'fs2'],
    states: {
      setup: () => frame(`
        <div style="text-align:center;margin-top:4px">
          <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', 'thinking', 120)}</div>
          <div class="t-title-l" style="margin-top:6px">${t('جلسة تركيز', 'Focus session')}</div>
          <div class="t-body muted">${t('وقت محدد لعمل واحد، ثم استراحة.', 'A set time for one thing, then a break.')}</div>
        </div>
        <div class="p78-lbl">${t('مدة الجولة', 'Round length')}</div>
        <div class="p78-chips">${['15', '25', '40'].map((m) => `<span class="chip ${m === '25' ? 'sel' : ''}" style="flex:1;justify-content:center">${t(`${m} دقيقة`, `${m} min`)}</span>`).join('')}</div>
        <div class="row between" style="margin-top:12px;min-height:48px"><span class="t-label-l">${t('الجولات', 'Rounds')}</span>
          <span class="row" style="gap:4px"><span class="iconbtn tonal" style="opacity:.45">${ico('minus', 20)}</span><span class="num" style="font-size:var(--s18);min-width:28px;text-align:center">1</span><span class="iconbtn tonal">${ico('plus', 20)}</span></span></div>
        <div class="t-label muted">${t('ثم استراحة 5 دقائق · المجموع 30 دقيقة', 'Then a 5-min break · 30 min total')}</div>
        <div class="p78-lbl">${t('على ماذا ستركّز؟', 'What will you focus on?')}</div>
        <div class="stack" style="--gap:8px">
          <div class="p78-opt sel"><span class="p78-radio"></span><span class="p78-ticon" style="${TONE.lesson}">${ico('book', 20)}</span><div class="grow"><div class="t-label-l">${t('درس · الكسور المختزلة 3', 'Lesson · Reduced fractions 3')}</div><div class="t-label" style="opacity:.8">${t('من خطة اليوم', "From today's plan")}</div></div></div>
          <div class="p78-opt"><span class="p78-radio"></span><span class="p78-ticon" style="${TONE.practice}">${ico('pencil', 20)}</span><div class="grow"><div class="t-label-l">${t('تدريب · مقارنة الكسور', 'Practice · Comparing fractions')}</div></div></div>
        </div>`, { top: topbar({ title: '' }), bottom: dock(btn(t('ابدأ الجولة الأولى', 'Start round 1'), 'primary block', 'play')) }),
      running: () => focusRun(false),
      paused: () => focusRun(true),
      'end-early': () => {
        const base = focusRun(false, '13:00', 52);
        return base.replace(/<\/div>$/, `<div class="scrim"></div><div class="dialog">
          <div class="t-title-l">${t('إنهاء الجلسة الآن؟', 'End the session now?')}</div>
          <div class="t-body muted" style="margin-top:8px">${t('ستُحفظ 12 دقيقة تركيز، وما حللته محفوظ كله. الجلسات القصيرة تُحسب أيضًا.', 'Your 12 focus minutes and everything you solved are saved. Short sessions count too.')}</div>
          <div class="row fs-col" style="gap:8px;margin-top:20px;justify-content:flex-end">${btn(t('إنهاء وحفظ', 'End and save'), 'outline')}${btn(t('متابعة التركيز', 'Keep focusing'), 'primary')}</div>
        </div></div>`);
      },
    },
  });

  /* =====================================================================
     SCR-PLN-05 · Break
     ===================================================================== */
  const idea = (icon, title, sub) => `<div class="row" style="gap:12px;min-height:56px;padding:8px 0"><span class="p78-ticon" style="background:var(--surface);color:var(--secondary)">${ico(icon, 20)}</span><div class="grow"><div class="t-label-l">${title}</div><div class="t-label muted">${sub}</div></div></div>`;
  const breakScreen = (over) => `<div style="position:absolute;inset:0;z-index:1;background:color-mix(in srgb, var(--secondaryContainer) 45%, var(--surface));display:flex;flex-direction:column">
      ${K.statusbar()}${focusTop(t('استراحة', 'Break'))}
      <div class="content">
        <div style="margin-top:6px">${bigRing(over ? 0 : 64, 248, 'var(--secondary)', over ? `<span style="color:var(--secondary);display:flex">${icoFill('check', 40)}</span><div class="t-title" style="margin-top:6px">${t('انتهت الاستراحة', 'Break is over')}</div>` : timerFace('3:12', t('من 5:00', 'of 5:00')), 'color-mix(in srgb, var(--secondary) 18%, var(--surface))')}</div>
        <div style="margin-top:16px">${rounds(over ? 2 : 1)}</div>
        ${over ? `<div class="t-body" style="text-align:center;margin-top:16px;padding:0 8px">${t('25 دقيقة تركيز اليوم. لا شيء يبدأ وحده؛ جولة أخرى اختيارية تمامًا.', "25 focus minutes today. Nothing starts on its own; another round is entirely optional.")}</div><div class="fs-hide" style="display:flex;justify-content:center;margin-top:10px">${companion('lama', 'greeting', 150)}</div>`
          : `<div class="card" style="margin-top:18px;padding:6px 14px;background:var(--surface)">
            ${idea('refresh', t('قف وتمدّد', 'Stand up and stretch'), t('دقيقة واحدة تكفي', 'One minute is plenty'))}
            ${idea('eye', t('انظر إلى شيء بعيد', 'Look at something far away'), t('20 ثانية تريح العينين', '20 seconds rests your eyes'))}
            ${idea('moon', t('اشرب ماءً', 'Drink some water'), t('ولا تفتح الرسائل الآن', 'And leave messages for later'))}
          </div>`}
      </div>
      ${dock(`<div class="row fs-col" style="gap:10px">${over ? btn(t('جولة أخرى', 'Another round'), 'outline', 'play') + btn(t('إنهاء وعرض النتيجة', 'Finish and see result'), 'primary grow') : btn(t('تخطَّ الاستراحة', 'Skip break'), 'outline grow')}</div>`, true)}
      <div class="gesture"></div></div>`;
  register('SCR-PLN-05', {
    stage: 'g9', group: 'plan', title: 'Break', variants: ['en', 'fs2'],
    states: { default: () => frame('', { overlay: breakScreen(false), noStatus: true }), 'break-over': () => frame('', { overlay: breakScreen(true), noStatus: true }) },
  });

  /* =====================================================================
     SCR-PLN-06 · Session result
     ===================================================================== */
  const gl = (f) => `<span style="display:flex;color:${f === 0.25 ? 'var(--secondary)' : f === 0 ? 'var(--onSurfaceVariant)' : 'var(--primary)'}">${f === 0 ? '<svg width="24" height="24" viewBox="0 0 24 24"><circle cx="12" cy="12" r="8.5" fill="none" stroke="currentColor" stroke-width="2"/><circle cx="12" cy="12" r="2.2" fill="currentColor"/></svg>' : lvGlyph(f, 24)}</span>`;
  const result = (short) => frame(`
      <div style="text-align:center">
        <div class="fs-hide" style="display:flex;justify-content:center">${companion('lama', short ? 'encouragement' : 'success', 150)}</div>
        <div class="t-headline" style="margin-top:4px">${short ? t('12 دقيقة تُحسب', '12 minutes count') : t('جلسة مكتملة', 'Session complete')}</div>
        <div class="t-body muted">${short ? t('الجلسات القصيرة جلسات حقيقية.', 'Short sessions are real sessions.') : t('الكسور المختزلة · الدرس 3', 'Reduced fractions · Lesson 3')}</div>
      </div>
      <div class="card raised" style="margin-top:16px;display:flex;align-items:center;gap:16px">
        ${ring(short ? 48 : 100, 76, 8, 'var(--primary)', `<span class="num" style="font-weight:700;font-size:var(--s18)">${short ? 12 : 25}</span>`)}
        <div class="grow"><div class="t-label muted">${t('دقائق تركيز', 'Focus minutes')}</div>
          <div class="t-title">${short ? t('12 من 25 مخططة', '12 of 25 planned') : t('25 من 25 مخططة', '25 of 25 planned')}</div>
          <div class="t-label muted" style="margin-top:2px">${short ? t('تركيز هذا الأسبوع: 32 دقيقة في جلستين', 'Focus this week: 32 min in 2 sessions') : t('تركيز هذا الأسبوع: 45 دقيقة في جلستين', 'Focus this week: 45 min in 2 sessions')}</div></div>
      </div>
      <div class="row" style="gap:8px;margin-top:10px">
        ${(short ? [[t('أسئلة', 'Questions'), '6', 'target', 'var(--correct)'], [t('من أول مرة', 'First try'), '4', 'bolt', 'var(--xp)'], [t('جواهر', 'Gems'), '+5', 'gem', 'var(--gem)']]
          : [[t('الأسئلة', 'Questions'), '14', 'target', 'var(--correct)'], [t('من أول مرة', 'First try'), '11', 'bolt', 'var(--xp)'], [t('الجواهر', 'Gems'), '+15', 'gem', 'var(--gem)']]).map(([l, v, i, c]) => `<div class="card grow" style="padding:12px;text-align:center"><div style="color:${c};display:flex;justify-content:center">${ico(i, 22)}</div><div class="num" style="font-weight:700;font-size:var(--s20);margin-top:4px;direction:ltr;unicode-bidi:isolate">${v}</div><div class="t-label muted">${l}</div></div>`).join('')}
      </div>
      <div class="card" style="margin-top:10px;padding:12px 14px">
        ${short ? `<div class="row" style="gap:12px">${gl(0.25)}<div class="grow"><div class="t-label-l">${t('لم تتغير المستويات هذه المرة', 'No level changed this time')}</div><div class="t-label muted" style="margin-top:2px">${t('الثبات يحتاج إجابات في يوم آخر. هذا طبيعي.', 'Proficiency needs answers on another day. That\'s normal.')}</div></div></div>`
          : `<div class="row" style="gap:12px"><span class="row" style="gap:2px">${gl(0)}<span style="color:var(--onSurfaceVariant);display:flex">${ico(AR ? 'chevL' : 'chevR', 14)}</span>${gl(0.25)}</span><div class="grow"><div class="t-label-l">${t('اختزال كسر: بداية ← مألوفة', 'Reduce a fraction: Started → Familiar').replace('←', AR ? '←' : '→')}</div><div class="t-label muted" style="margin-top:2px">${t('من إجاباتك، لا من الدقائق', 'From your answers, not the minutes')}</div></div></div>`}
      </div>
      <div class="t-label muted row" style="gap:8px;margin-top:12px;align-items:flex-start">${ico('info', 18)}<span>${short ? t('جواهر الجلسة من تدريب مكتمل (<span class="ltr">+5</span>). جواهر اليوم: 20 من 40.', 'Session gems come from a completed practice (+5). Today: 20 of 40.') : t('جواهر الجلسة من درس (<span class="ltr">+10</span>) وتدريب (<span class="ltr">+5</span>)، لا من الوقت. جواهر اليوم: 30 من 40.', 'Session gems come from a lesson (+10) and a practice (+5), not time. Today: 30 of 40.')}</span></div>`,
    { top: `<div class="row" style="padding:4px 12px"><span class="iconbtn" aria-label="${t('إغلاق', 'Close')}">${ico('x', 24)}</span></div>`,
      bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('عرض أسبوعي', 'See my week'), 'outline')}${btn(t('تم', 'Done'), 'primary grow')}</div>`) });
  register('SCR-PLN-06', { stage: 'g9', group: 'plan', title: 'Session result', variants: ['en', 'fs2'], states: { default: () => result(false), 'ended-early': () => result(true) } });

  /* =====================================================================
     SCR-PLN-07 · Mini timer pill over the curriculum
     ===================================================================== */
  const curriculum = () => `
    <div class="field" style="margin-top:4px;box-shadow:none;background:var(--surfaceContainer);border-radius:28px">${ico('search', 20)}<span class="muted">${t('ابحث في المنهج', 'Search the curriculum')}</span></div>
    <div class="section-title">${t('الجبر', 'Algebra')}</div>
    ${[[t('الوحدة 1', 'Unit 1'), t('الأعداد والكسور', 'Numbers & fractions'), 50, t('3 من 6 مهارات · الدرس 3 الآن', '3 of 6 skills · on lesson 3')],
       [t('الوحدة 2', 'Unit 2'), t('القوى والصيغة العلمية', 'Powers & scientific notation'), 0, t('5 مهارات · بعد الوحدة 1', '5 skills · after Unit 1')],
       [t('الوحدة 3', 'Unit 3'), t('المعادلات والمتراجحات', 'Equations & inequalities'), 0, t('6 مهارات', '6 skills')]].map(([k, n, p, s], i) => `
      <div class="card ${i === 0 ? 'raised' : ''}" style="margin-top:10px;display:flex;gap:14px;align-items:center">
        ${ring(p, 52, 6, 'var(--primary)', `<span class="num" style="font-size:var(--s13)">${p}%</span>`)}
        <div class="grow"><div class="t-label muted">${k}</div><div class="t-label-l">${n}</div><div class="t-label muted" style="margin-top:2px">${s}</div></div>${chevEnd()}</div>`).join('')}
    <div class="section-title">${t('الهندسة', 'Geometry')}</div>
    <div class="card" style="display:flex;gap:14px;align-items:center">${ring(0, 52, 6, 'var(--primary)', `<span class="num" style="font-size:var(--s13)">0%</span>`)}<div class="grow"><div class="t-label muted">${t('الهندسة · الوحدة 2', 'Geometry · Unit 2')}</div><div class="t-label-l">${t('مبرهنة النسب الثلاث · التشابه', 'Three-ratio theorem · similarity')}</div></div>${chevEnd()}</div>`;
  const pill = (mode) => {
    const S = {
      running: { bg: 'var(--onSurface)', fg: 'var(--surface)', col: 'var(--primaryContainer)', pct: 73.6, time: '18:24', label: t('تركيز · الكسور المختزلة', 'Focus · Reduced fractions'), act: ['pause', t('إيقاف مؤقت', 'Pause')] },
      paused: { bg: 'var(--surfaceContainerHigh)', fg: 'var(--onSurface)', col: 'var(--outline)', pct: 73.6, time: '18:24', label: t('متوقفة مؤقتًا', 'Paused'), act: ['play', t('متابعة', 'Resume')] },
      break: { bg: 'var(--secondaryContainer)', fg: 'var(--onSecondaryContainer)', col: 'var(--secondary)', pct: 36, time: '3:12', label: t('استراحة قصيرة', 'Short break'), act: ['x', t('إنهاء الاستراحة', 'End break')] },
    }[mode];
    const r = 17, c = 2 * Math.PI * r;
    const actIcon = S.act[0] === 'x' ? ico('x', 22) : S.act[0] === 'pause' ? `<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.2" stroke-linecap="round"><path d="M8 5v14M16 5v14"/></svg>` : icoFill('play', 22);
    return `<div class="p78-pill" style="background:${S.bg};color:${S.fg}" role="timer">
      <span style="position:relative;width:44px;height:44px;flex:none;display:grid;place-items:center">
        <svg width="44" height="44" style="position:absolute;inset:0;transform:rotate(-90deg)"><circle cx="22" cy="22" r="${r}" fill="none" stroke="currentColor" stroke-opacity=".2" stroke-width="4"/><circle cx="22" cy="22" r="${r}" fill="none" stroke="${S.col}" stroke-width="4" stroke-linecap="round" stroke-dasharray="${c}" stroke-dashoffset="${c * (1 - S.pct / 100)}"/></svg>
        <span style="display:flex">${mode === 'break' ? ico('moon', 18) : ico('timer', 18)}</span></span>
      <div class="grow" style="min-width:0"><div class="num" style="font-size:var(--s18);font-weight:700;line-height:1.1;direction:ltr;text-align:${AR ? 'right' : 'left'}">${S.time}</div><div style="font-size:var(--s13);font-weight:500;opacity:.85;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${S.label}</div></div>
      <span class="iconbtn" style="background:color-mix(in srgb, currentColor 14%, transparent)" aria-label="${S.act[1]}">${actIcon}</span>
      <span class="iconbtn" aria-label="${t('فتح المؤقت', 'Open timer')}">${ico('chevL', 22).replace('<path', '<path transform="rotate(90 12 12)"')}</span>
    </div>`;
  };
  register('SCR-PLN-07', {
    stage: 'g9', group: 'plan', title: 'Mini focus timer', variants: ['en', 'fs2'],
    states: {
      running: () => frame(curriculum(), { top: topbar({ title: t('المنهج', 'Curriculum'), back: false, lead: '<span style="width:8px"></span>' }), nav: 'curriculum', overlay: pill('running') }),
      paused: () => frame(curriculum(), { top: topbar({ title: t('المنهج', 'Curriculum'), back: false, lead: '<span style="width:8px"></span>' }), nav: 'curriculum', overlay: pill('paused') }),
      break: () => frame(curriculum(), { top: topbar({ title: t('المنهج', 'Curriculum'), back: false, lead: '<span style="width:8px"></span>' }), nav: 'curriculum', overlay: pill('break') }),
    },
  });
})();
