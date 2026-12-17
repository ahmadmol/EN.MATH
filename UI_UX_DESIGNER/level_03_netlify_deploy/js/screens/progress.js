/* EN.MATH L3 · Progress & rewards: weekly stats with confidence calibration, coverage by book/unit,
   achievements, streak (G9) / weekly rhythm (BAC), the gem wallet, the cosmetic shop, rewards, energy and the guardian report.
   Gems are cosmetic only (caps 40/day, 120/week); energy gates games only; nothing is uploaded. SCR-PRG-01..10. */
(function () {
  const { t, T, ui, ic, M, n, pct } = EM;
  const D = () => EM.data;
  const A = (ar, en) => ({ ar, en });
  const rtl = () => EM.st.lang === 'ar';

  EM.css(`
  .pr-kpis { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); padding: 0 var(--gutter); }
  .pr-kpis > div { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s3); }
  .pr-kpis b { display:block; font: 600 var(--t-h1)/1.1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pr-kpis small { display:block; font-size: var(--t-micro); color: var(--ink-2); font-weight:500; margin-top:2px; }
  .pr-kpis .delta { margin-top: 4px; }
  .pr-chart { padding: var(--s4); }
  .pr-chart .chart .bar-v.today { fill: var(--acc); }
  .pr-chart .chart .bar-v.fut { fill: none; stroke: var(--line-2); stroke-dasharray: 3 3; }
  .pr-chart .chart .goal { stroke: var(--ink-3); stroke-dasharray: 4 4; stroke-width: 1.2; }
  .pr-chart .chart .gl-t { font: 600 10px var(--f-latin); fill: var(--ink-3); }
  .pr-cal { display:flex; flex-direction:column; gap: var(--s3); }
  .pr-cal-row { display:grid; grid-template-columns: 92px 1fr 40px; gap: var(--s3); align-items:center; }
  .pr-cal-row .nm { font-size: var(--t-label-s); font-weight:600; }
  .pr-cal-row .nm small { display:block; font-size: var(--t-micro); color: var(--ink-3); font-weight:500; }
  .pr-cal-row .v { font: 600 var(--t-label-s) var(--f-latin); text-align:end; }
  .pr-cal-bar { position:relative; height: 12px; border-radius: 6px; background: var(--surface-2); overflow:visible; }
  .pr-cal-bar i { position:absolute; inset-block:0; inset-inline-start:0; border-radius: 6px; background: var(--pri); }
  .pr-cal-bar i.mid { background: var(--acc); } .pr-cal-bar i.low { background: var(--hint); }
  .pr-cal-bar u { position:absolute; top:-4px; bottom:-4px; width:2px; background: var(--ink); border-radius:1px; }
  .pr-books { display:flex; flex-direction:column; gap: var(--s3); padding: 0 var(--gutter); }
  .pr-unit { display:flex; align-items:center; gap: var(--s3); padding: var(--s3) 0; }
  .pr-unit + .pr-unit { border-top:1px solid var(--line); }
  .pr-unit .n { width:28px; height:28px; border-radius:50%; background: var(--surface-2); display:grid; place-items:center; font: 700 12px var(--f-latin); flex:none; color: var(--ink-2); }
  .pr-unit .gl { display:flex; gap: 6px; margin-top: 6px; flex-wrap: wrap; }
  .pr-unit .gl span { display:inline-flex; align-items:center; gap:3px; font: 600 11px var(--f-latin); color: var(--ink-2); }
  .pr-unit .w { font: 600 var(--t-micro) var(--f-latin); color: var(--ink-3); white-space: nowrap; text-align:end; }
  .pr-stack { display:flex; height: 10px; border-radius: 5px; overflow:hidden; background: var(--surface-2); }
  .pr-stack i { height:100%; }
  .pr-ach { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .pr-badge { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-md); padding: var(--s4) var(--s3); display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s2); transition: transform var(--d-sm) var(--e-std); }
  .pr-badge:active { transform: scale(.97); }
  .pr-badge b { font-size: var(--t-label-s); font-weight:600; line-height:1.3; }
  .pr-badge small { font-size: var(--t-micro); color: var(--ink-2); }
  .pr-bdg { width: 76px; height: 76px; position:relative; display:grid; place-items:center; flex:none; }
  .pr-bdg svg { position:absolute; inset:0; width:100%; height:100%; overflow: visible; }
  .pr-bdg .bg { fill: var(--surface-2); }
  .pr-bdg .pg { fill:none; stroke: var(--pri); stroke-width: 5; stroke-linecap: round; }
  .pr-bdg .tr { fill:none; stroke: var(--surface-3); stroke-width: 5; }
  .pr-bdg.done .bg { fill: var(--gold-cont); } .pr-bdg.done .tr { stroke: var(--gold); }
  .pr-bdg .ico { position:relative; color: var(--ink-3); }
  .pr-bdg.done .ico { color: var(--gold); }
  .pr-bdg.lg { width: 112px; height: 112px; }
  .pr-hero { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s2); padding: var(--s3) var(--gutter) var(--s5); }
  .pr-hero .big { font: 600 3.5rem/1 var(--f-display); font-variant-numeric: tabular-nums; display:flex; align-items:center; gap: 10px; }
  .pr-hero .big .ico { width: 40px; height: 40px; }
  .pr-shields { display:flex; gap: var(--s2); }
  .pr-shield { width: 44px; height: 50px; display:grid; place-items:center; border-radius: 12px; background: var(--pri-soft); color: var(--pri); }
  .pr-shield.off { background: var(--surface-2); color: var(--ink-3); border: 1.5px dashed var(--line-2); }
  .pr-month { display:grid; grid-template-columns: repeat(7, 1fr); gap: 6px; }
  .pr-month .h { font-size: 10px; color: var(--ink-3); text-align:center; font-weight:600; }
  .pr-month i { aspect-ratio:1; border-radius: 8px; background: var(--surface-2); display:grid; place-items:center; font: 600 10px var(--f-latin); color: var(--ink-3); font-style: normal; }
  .pr-month i.on { background: var(--acc); color: var(--on-acc); } .pr-month i.sh { background: var(--pri-cont); color: var(--on-pri-cont); } .pr-month i.today { box-shadow: 0 0 0 2px var(--ink); } .pr-month i.x { visibility:hidden; }
  [data-stage=bac] .pr-month i.on { background: var(--pri); color: var(--on-pri); }
  .pr-wallet { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); background: var(--gem-cont); position:relative; overflow:hidden; }
  .pr-wallet .big { font: 600 3rem/1 var(--f-display); font-variant-numeric: tabular-nums; display:flex; align-items:center; gap: 8px; color: var(--ink); }
  .pr-wallet .big .ico { color: var(--gem); width: 34px; height: 34px; }
  .pr-wallet .caps { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s4); margin-top: var(--s4); }
  .pr-wallet .caps small { font-size: var(--t-micro); color: var(--ink-2); font-weight:600; display:flex; justify-content:space-between; margin-bottom: 6px; }
  .pr-wallet .bar i { background: var(--gem); }
  .pr-wallet .art { position:absolute; inset-inline-end: -24px; bottom: -30px; width: 140px; color: var(--gem); opacity: .12; }
  .pr-shop-hd { display:flex; align-items:center; gap: var(--s4); margin: 0 var(--gutter); padding: var(--s4); border-radius: var(--r-lg); background: var(--surface-2); }
  .pr-shop-hd .cmpbox { width: 96px; flex:none; display:grid; place-items:center; }
  .pr-grid { display:grid; grid-template-columns: repeat(2, 1fr); gap: var(--s3); padding: 0 var(--gutter); }
  .shop-item .nm { font-size: var(--t-label-s); font-weight:600; }
  .shop-item .row2 { display:flex; align-items:center; justify-content:space-between; gap: 6px; }
  .shop-item .state { font-size: var(--t-micro); font-weight:600; color: var(--ink-3); padding:0; display:inline; }
  .shop-item.equipped .state { color: var(--pri); }
  .shop-item .pv .mini { display:flex; gap: 6px; align-items:center; position:absolute; }
  .pr-path-pv { position:relative; width:100%; height:100%; }
  .pr-path-pv svg { width:100%; height:100%; }
  .pr-energy { display:flex; gap: 6px; justify-content:center; }
  .pr-energy i { width: 40px; height: 56px; border-radius: 12px; display:grid; place-items:center; background: var(--surface-2); color: var(--ink-3); border: 1.5px dashed var(--line-2); }
  .pr-energy i.on { background: var(--acc-cont); color: var(--acc); border: 0; }
  .pr-energy i.fill { background: linear-gradient(to top, var(--acc-cont) 55%, var(--surface-2) 55%); color: var(--acc); border: 0; }
  .pr-rep { margin: 0 var(--gutter); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); box-shadow: var(--e2); overflow:hidden; }
  .pr-rep .hd { padding: var(--s4) var(--s5); background: var(--pri); color: var(--on-pri); display:flex; align-items:center; gap: var(--s3); }
  .pr-rep .hd small { display:block; opacity:.8; font-size: var(--t-micro); }
  .pr-rep .bd { padding: var(--s4) var(--s5); display:flex; flex-direction:column; gap: var(--s4); }
  .pr-rep .k3 { display:grid; grid-template-columns: repeat(3, 1fr); gap: var(--s2); text-align:center; }
  .pr-rep .k3 b { display:block; font: 600 var(--t-h1)/1.1 var(--f-display); font-variant-numeric: tabular-nums; }
  .pr-rep .k3 small { font-size: var(--t-micro); color: var(--ink-2); }
  .pr-rep h3 { font-size: var(--t-label-s); font-weight:600; color: var(--ink-2); margin-bottom: 6px; display:flex; align-items:center; gap:6px; }
  .pr-rep li { font-size: var(--t-body-s); line-height:1.6; margin-inline-start: 18px; }
  .pr-rep .ft { padding: var(--s3) var(--s5); border-top:1px dashed var(--line-2); font-size: var(--t-micro); color: var(--ink-3); display:flex; align-items:center; gap:6px; }
  .pr-share { display:grid; grid-template-columns: repeat(4, 1fr); gap: var(--s3); margin-top: var(--s4); }
  .pr-share button { display:flex; flex-direction:column; align-items:center; gap: 6px; font-size: var(--t-micro); font-weight:600; color: var(--ink-2); min-height: 72px; }
  .pr-share .itile { border-radius: 50%; }
  .pr-rw-glow { position:absolute; width: 220px; height: 220px; border-radius: 50%; background: radial-gradient(circle, var(--gold-cont) 0%, transparent 70%); top: 0; left: 50%; transform: translateX(-50%); z-index:-1; animation: halo 3s var(--e-std) infinite; }
  `);

  /* ═══════════ helpers ═══════════ */
  // time flows with the reading direction: Saturday sits at the right in Arabic
  function barChart(vals, labels, o = {}) {
    const W = 320, H = o.h || 160, top = 18, bot = 24, nB = vals.length, gap = 10;
    const max = Math.max(o.goal || 0, ...vals) * 1.15 || 1;
    const bw = (W - gap * (nB + 1)) / nB;
    const y = (v) => H - bot - (v / max) * (H - top - bot);
    let g = '';
    vals.forEach((v, i) => {
      const k = rtl() ? nB - 1 - i : i; const x = gap + k * (bw + gap);
      const fut = o.today != null && i > o.today, today = i === o.today;
      const hv = fut ? Math.max(14, (o.goal || 0) / max * (H - top - bot)) : Math.max(v ? 3 : 0, H - bot - y(v));
      const yy = fut ? H - bot - hv : y(v);
      g += `<rect x="${x.toFixed(1)}" y="${yy.toFixed(1)}" width="${bw.toFixed(1)}" height="${hv.toFixed(1)}" rx="5" class="bar-v${today ? ' today' : ''}${fut ? ' fut' : ''}"/>`;
      if (!fut && v) g += `<text x="${(x + bw / 2).toFixed(1)}" y="${(yy - 5).toFixed(1)}" text-anchor="middle" class="val">${v}</text>`;
      g += `<text x="${(x + bw / 2).toFixed(1)}" y="${H - 6}" text-anchor="middle" class="lbl"${today ? ' style="fill:var(--ink);font-weight:700"' : ''}>${labels[i]}</text>`;
    });
    if (o.goal) { const gy = y(o.goal); g = `<line x1="0" y1="${gy.toFixed(1)}" x2="${W}" y2="${gy.toFixed(1)}" class="goal"/><text x="${rtl() ? 2 : W - 2}" y="${(gy - 4).toFixed(1)}" text-anchor="${rtl() ? 'start' : 'end'}" class="gl-t">${o.goalLbl || ''}</text>` + g; }
    return `<svg class="chart" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${EM.esc(o.alt || '')}">${g}</svg>`;
  }
  function lineChart(vals, labels, o = {}) {
    const W = 320, H = 130, top = 16, bot = 22, side = 14; const min = o.min ?? 0, max = o.max ?? 100;
    const x = (i) => { const k = rtl() ? vals.length - 1 - i : i; return side + (k / (vals.length - 1)) * (W - 2 * side); };
    const y = (v) => H - bot - ((v - min) / (max - min)) * (H - top - bot);
    const pts = vals.map((v, i) => `${x(i).toFixed(1)},${y(v).toFixed(1)}`);
    let g = [25, 50, 75].map((v) => `<line x1="${side}" x2="${W - side}" y1="${y(v)}" y2="${y(v)}" class="gl"/>`).join('');
    g += `<path d="M${pts[0]} L${pts.join(' L')} L${x(vals.length - 1)},${H - bot} L${x(0)},${H - bot} Z" class="ar"/>`;
    g += `<polyline points="${pts.join(' ')}" class="ln"/>`;
    vals.forEach((v, i) => { g += `<circle cx="${x(i)}" cy="${y(v)}" r="${i === vals.length - 1 ? 5 : 3.5}" class="dt"/>`; g += `<text x="${x(i)}" y="${H - 5}" text-anchor="middle" class="lbl">${labels[i]}</text>`; });
    const li = vals.length - 1; g += `<text x="${x(li)}" y="${y(vals[li]) - 10}" text-anchor="middle" class="val">${vals[li]}%</text>`;
    return `<svg class="chart" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${EM.esc(o.alt || '')}">${g}</svg>`;
  }
  const badge = (a, lg) => {
    const p = a.done ? 1 : a.p ? a.p[0] / a.p[1] : 0;
    return `<span class="pr-bdg${a.done ? ' done' : ''}${lg ? ' lg' : ''}"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" class="bg"/><path d="${ui.OCT}" class="tr" transform="translate(50 50) scale(.86) translate(-50 -50)"/>${a.done ? '' : `<path d="${ui.OCT}" class="pg" pathLength="1" stroke-dasharray="${p.toFixed(3)} 1" transform="translate(50 50) scale(.86) translate(-50 -50)"/>`}</svg>${ic(a.icon, lg ? 's32' : 's28')}</span>`;
  };
  const mastC = ['var(--surface-3)', 'color-mix(in srgb,var(--pri) 22%,var(--surface))', 'color-mix(in srgb,var(--pri) 48%,var(--surface))', 'var(--pri)', 'var(--gold)'];

  /* ═══════════ stats ═══════════ */
  EM.reg({
    id: 'stats', sec: 'progress', ar: 'الإحصاءات', en: 'Statistics', tab: 'me', spec: 'SCR-PRG-01',
    states: ['default', 'loading', 'empty'],
    render(p, c) {
      const title = t('إحصاءاتك', 'Your statistics');
      if (c.state === 'loading') return ui.page({ title, body: ui.skel('cards') });
      if (c.state === 'empty') return ui.page({ title, body: ui.empty({ mood: 'wave', title: t('لا أرقام بعد', 'No numbers yet'), body: t('بعد أول محطة تظهر هنا دقائقك ودقتك، وكيف تتطابق ثقتك مع إجاباتك.', 'After your first station you will see your minutes, accuracy, and how your confidence matches your answers.'), btn: { label: t('ابدأ محطة', 'Start a station'), go: 'lesson', p: {} } }) });
      const bac = EM.isBac(), wk = D().week, mins = wk.minutes[EM.st.stage], tot = mins.reduce((a, b) => a + b, 0);
      const range = EM.st.statsRange || 'week';
      const month = range === 'month';
      const vals = month ? (bac ? [210, 245, 260, tot] : [62, 80, 74, tot]) : mins;
      const labels = month ? [t('أ1', 'W1'), t('أ2', 'W2'), t('أ3', 'W3'), t('الآن', 'Now')] : wk.days.map((d) => T(d));
      const cal = bac ? [[A('متأكد', 'Sure'), 58, 89], [A('ربما', 'Maybe'), 30, 63], [A('أخمّن', 'Guess'), 12, 35]] : [[A('متأكد', 'Sure'), 52, 91], [A('ربما', 'Maybe'), 33, 68], [A('أخمّن', 'Guess'), 15, 41]];
      const body = `<div class="pad">${ui.seg([{ k: 'week', label: t('هذا الأسبوع', 'This week') }, { k: 'month', label: t('هذا الشهر', 'This month') }], range, 'range')}</div>
        <div class="pr-kpis mt4 stagger">
          <div><b>${month ? vals.reduce((a, b) => a + b, 0) : tot}</b><small>${t('دقيقة دراسة', 'study minutes')}</small><span class="delta up">${ic('up', 's16')}${month ? '12%' : '18%'}</span></div>
          <div><b>${bac ? 78 : 82}<span style="font-size:.55em">%</span></b><small>${t('دقة الإجابات', 'accuracy')}</small><span class="delta up">${ic('up', 's16')}4%</span></div>
          <div><b>${bac ? 59 : 64}<span style="font-size:.55em">%</span></b><small>${t('من أول محاولة', 'first try')}</small><span class="delta dn">${ic('down', 's16')}2%</span></div>
        </div>
        ${ui.sec(month ? t('الدقائق أسبوعًا بأسبوع', 'Minutes week by week') : t('الدقائق يومًا بيوم', 'Minutes day by day'))}
        <div class="pad"><div class="card pr-chart">${barChart(vals, labels, { today: month ? null : wk.today, goal: month ? null : EM.st.planGoal?.[EM.st.stage]?.min || (bac ? 45 : 15), goalLbl: t('الهدف', 'goal'), alt: t('دقائق الدراسة', 'Study minutes') })}</div></div>
        ${ui.sec(t('هل ثقتك في محلها؟', 'Is your confidence right?'))}
        <div class="pad"><div class="card"><div class="pr-cal">${cal.map((r, i) => `<div class="pr-cal-row"><span class="nm">${T(r[0])}<small>${r[1]}% ${t('من إجاباتك', 'of answers')}</small></span><div class="pr-cal-bar" role="img" aria-label="${EM.esc(T(r[0]))} ${r[2]}%"><i class="${['', 'mid', 'low'][i]}" style="width:${r[2]}%"></i><u style="inset-inline-start:${[85, 60, 33][i]}%"></u></div><span class="v">${r[2]}%</span></div>`).join('')}</div>
          <div class="legend mt3"><span><i style="background:var(--pri)"></i>${t('نسبة الصواب', 'correct')}</span><span><i style="background:var(--ink);width:3px"></i>${t('المتوقع لهذه الثقة', 'expected for this confidence')}</span></div>
          <div class="banner hint mt3">${ic('bulb', 's20')}<div>${bac ? t('ثقتك متوازنة تقريبًا. لكن 2 من أخطاء هذا الأسبوع كانت وأنت «متأكد»، في إشارة المشتق. جولة الإصلاح تبدأ بهما.', 'Your confidence is nearly calibrated. Yet 2 of this week\'s mistakes came when you were "sure", on the sign of the derivative. The fix round starts with them.') : t('عندما تقول «متأكد» تصيب 91%. خطآن فقط كانا وأنت متأكد، وهما أول ما تصلحه جولة الإصلاح.', 'When you say "sure" you are right 91% of the time. Only two mistakes came while sure, and the fix round starts with them.')}</div></div></div></div>
        ${ui.sec(t('الدقة عبر الأسابيع', 'Accuracy over the weeks'))}
        <div class="pad"><div class="card pr-chart">${lineChart(bac ? [61, 66, 70, 69, 74, 78] : [70, 72, 76, 74, 79, 82], [t('أ1', 'W1'), t('أ2', 'W2'), t('أ3', 'W3'), t('أ4', 'W4'), t('أ5', 'W5'), t('الآن', 'Now')], { min: 40, max: 100, alt: t('الدقة', 'Accuracy') })}</div></div>
        <div class="list mt6">${ui.li({ icon: 'chart', title: t('تغطية المنهج', 'Syllabus coverage'), sub: bac ? t('حسب وزن كل وحدة', 'By unit weight') : t('حسب الكتاب والوحدة', 'By book and unit'), go: 'mastery' })}${ui.li({ icon: 'mosaic', title: t('خريطة المهارات', 'Skill map'), go: 'skillmap' })}${ui.li({ icon: 'users', title: t('تقرير لولي الأمر', 'Guardian report'), sub: t('ملخص الأسبوع للمشاركة', 'A shareable week summary'), go: 'report' })}</div>`;
      return ui.page({ title, large: true, sub: t('أرقامك على جهازك فقط.', 'Your numbers stay on your device.'), body });
    },
    acts: { range(el) { EM.st.statsRange = el.dataset.v; EM.refresh(); } },
  });

  /* ═══════════ mastery / coverage ═══════════ */
  EM.reg({
    id: 'mastery', sec: 'progress', ar: 'تغطية المنهج', en: 'Syllabus coverage', tab: 'me', spec: 'SCR-PRG-04',
    render() {
      const bac = EM.isBac(); const books = D().curriculum[EM.st.stage];
      // split a unit's progress into mastery shares (illustrative, sums to unit progress)
      const shares = (p) => { const m = p * 0.35, pr = p * 0.35, f = p * 0.3; return [m, pr, f]; };
      const glyphs = (u) => { const total = u.lessons.length * 3; const p = u.p; return [4, 3, 2, 1].map((l) => [l, Math.round(total * p * [0.2, 0.3, 0.25, 0.25][4 - l])]); };
      if (bac) {
        const units = books.flatMap((b) => b.units);
        const totalW = units.reduce((a, u) => a + u.w, 0); const ready = units.reduce((a, u) => a + u.w * u.p, 0) / totalW;
        const sorted = units.slice().sort((a, b) => b.w - a.w);
        const body = `<div class="pad"><div class="card row">${ui.ring(ready, { size: 84, sw: 8, inner: `<b class="disp" style="font-size:20px">${Math.round(ready * 100)}<small style="font-size:11px">%</small></b>` })}<div class="grow"><b class="t-label">${t('تغطية موزونة بعلامات الامتحان', 'Coverage weighted by exam marks')}</b><p class="t-body-s c2 mt1">${t('وحدة وزنها 18 تؤثر أكثر من وحدة وزنها 4. هذه هي الجاهزية نفسها التي تراها في الرئيسية.', 'A unit weighing 18 counts more than one weighing 4. This is the same readiness you see on Home.')}</p></div></div></div>
          ${ui.sec(t('الوحدات حسب الوزن', 'Units by weight'))}
          <div class="pad"><div class="card" style="padding:0 var(--s4)">${sorted.map((u) => `<div class="pr-unit"><span class="n">${u.n}</span><div class="grow"><b class="t-label-s" style="font-weight:600">${T(u)}</b><div class="row gap2 mt2"><div class="grow">${ui.bar(u.p, u.p < 0.35 && u.w >= 14 ? 'acc' : '')}</div><span class="num t-micro c2">${Math.round(u.p * 100)}%</span></div></div><span class="w">${t('وزن', 'wt')} ${u.w}<br><span class="cp">${EM.sgn(+(u.w * (1 - u.p) / totalW * 100).toFixed(1), '%')}</span></span></div>`).join('')}</div>
          <p class="t-micro c3 mt2">${t('الرقم الأزرق: ما تضيفه الوحدة إلى جاهزيتك إن أتقنتها. الأوزان تقديرية (D-011).', 'Blue figure: what the unit would add to your readiness if mastered. Weights are estimates (D-011).')}</p></div>`;
        return ui.page({ title: t('تغطية المنهج', 'Syllabus coverage'), large: true, sub: t('أين أنت من كل وحدة، ومن الامتحان كله.', 'Where you stand in each unit, and in the whole exam.'), body });
      }
      const all = books.flatMap((b) => b.units); const cov = all.reduce((a, u) => a + u.p, 0) / all.length;
      const body = `<div class="pad"><div class="card row">${ui.ring(cov, { size: 84, sw: 8, inner: `<b class="disp" style="font-size:20px">${Math.round(cov * 100)}<small style="font-size:11px">%</small></b>` })}<div class="grow"><b class="t-label">${t('من منهج التاسع', 'of the Grade 9 syllabus')}</b><div class="legend mt2">${[4, 3, 2, 1].map((l) => `<span>${ui.mg(l, 18)}${T(EM.MASTERY[l])}</span>`).join('')}</div></div></div></div>
        ${books.map((b) => `${ui.sec(T(b))}<div class="pad"><div class="card" style="padding:0 var(--s4)">${b.units.map((u) => { const [m, pr, f] = shares(u.p); return `<div class="pr-unit"><span class="n">${u.n}</span><div class="grow"><b class="t-label-s" style="font-weight:600">${T(u)}</b>${u.soon ? ` <span class="tag">${t('قريبًا', 'Soon')}</span>` : ''}<div class="pr-stack mt2" role="img" aria-label="${Math.round(u.p * 100)}%"><i style="width:${m * 100}%;background:var(--gold)"></i><i style="width:${pr * 100}%;background:var(--pri)"></i><i style="width:${f * 100}%;background:${mastC[2]}"></i></div>${u.p ? `<div class="gl">${glyphs(u).filter((g) => g[1]).map((g) => `<span>${ui.mg(g[0], 16)}${g[1]}</span>`).join('')}</div>` : ''}</div><span class="w">${Math.round(u.p * 100)}%</span></div>`; }).join('')}</div></div>`).join('')}`;
      return ui.page({ title: t('تغطية المنهج', 'Syllabus coverage'), large: true, sub: t('كل كتاب ووحدة، ومستوى مهاراتها.', 'Each book and unit, and how settled its skills are.'), body });
    },
  });

  /* ═══════════ achievements ═══════════ */
  const ACH = () => D().achievements.filter((a) => !a.bac || EM.isBac());
  EM.reg({
    id: 'achievements', sec: 'progress', ar: 'الإنجازات', en: 'Achievements', tab: 'me', spec: 'SCR-PRG-05',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ title: t('الإنجازات', 'Achievements'), body: ui.empty({ cmp: false, icon: 'trophy', tile: 'gold', title: t('أول إنجاز قريب', 'Your first badge is close'), body: t('الإنجازات تُكسب بالتعلم نفسه: إصلاح خطأ، مراجعة في وقتها، إتقان مهارة.', 'Badges come from learning itself: fixing a mistake, reviewing on time, mastering a skill.') }) });
      const list = ACH(); const done = list.filter((a) => a.done);
      const body = `<div class="pad"><div class="card row"><span class="itile gold lg">${ic('trophy', 's28')}</span><div class="grow"><b class="t-h2">${n(done.length)} <span class="c3 t-label-s">/ ${list.length}</span></b><p class="t-micro c2">${t('إنجازات مكتملة · بلا ترتيب ولا منافسة', 'badges earned · no ranks, no competition')}</p></div></div></div>
        ${ui.sec(t('مكتملة', 'Earned'))}<div class="pr-ach stagger">${done.map((a) => `<button class="pr-badge" data-open="achievement" data-p='{"id":"${a.id}"}'>${badge(a)}<b>${T(a)}</b><small>${T(a.date)}</small></button>`).join('')}</div>
        ${ui.sec(t('في الطريق', 'In progress'))}<div class="pr-ach stagger">${list.filter((a) => !a.done).map((a) => `<button class="pr-badge" data-open="achievement" data-p='{"id":"${a.id}"}'>${badge(a)}<b>${T(a)}</b><small class="num">${a.p[0]}/${a.p[1]}</small></button>`).join('')}</div>`;
      return ui.page({ title: t('الإنجازات', 'Achievements'), large: true, body });
    },
  });
  EM.reg({
    id: 'achievement', sec: 'progress', ar: 'تفاصيل إنجاز', en: 'Achievement detail', overlay: true, base: 'achievements', spec: 'SCR-PRG-05b',
    render(p) {
      const a = D().achievements.find((x) => x.id === p.id) || D().achievements[0];
      return `<div class="col center" style="text-align:center">${badge(a, true)}<span class="overline mt2">${a.done ? t('مكتمل', 'Earned') : t('في الطريق', 'In progress')}</span><h2 class="t-h1">${T(a)}</h2><p class="t-body-s c2">${T(a.d)}</p></div>
        ${a.done ? `<div class="banner ok mt4">${ic('check', 's20')}<div>${t('كُسب في', 'Earned on')} ${T(a.date)} · ${EM.sgn(15)} ${t('جوهرة', 'gems')}</div></div>` : `<div class="mt4"><div class="row between t-micro c2" style="margin-bottom:6px"><span>${t('التقدّم', 'Progress')}</span><span class="num">${a.p[0]}/${a.p[1]}</span></div>${ui.bar(a.p[0] / a.p[1], 'gold')}</div><p class="t-body-s c2 mt3">${t(`بقي ${a.p[1] - a.p[0]}. يأتي وحده مع الدراسة المعتادة.`, `${a.p[1] - a.p[0]} to go. It comes on its own with regular study.`)}</p>`}
        <div class="mt6">${ui.btn(t('حسنًا', 'OK'), { block: true, close: true, kind: 'ton' })}</div>`;
    },
  });

  /* ═══════════ streak (G9) / rhythm (BAC) ═══════════ */
  EM.reg({
    id: 'streak', sec: 'progress', ar: 'السلسلة والإيقاع', en: 'Streak & rhythm', tab: 'me', spec: 'SCR-PRG-06',
    render() {
      const me = EM.me(), bac = EM.isBac();
      // December: 1st falls on a Tuesday; reference day is Tue 8 Dec
      const days = [];
      for (let i = 0; i < 3; i++) days.push('<i class="x"></i>');
      for (let d = 1; d <= 31; d++) {
        let cls = '';
        if (d < 8) cls = bac ? ([1, 2, 3, 5, 7].includes(d) ? 'on' : '') : (d === 3 ? 'sh' : d >= 4 || d === 1 || d === 2 ? 'on' : '');
        if (d === 8) cls = 'on today';
        days.push(`<i class="${cls}">${d}</i>`);
      }
      const head = D().week.days.map((x) => `<span class="h">${T(x)}</span>`).join('');
      const month = `<div class="card"><div class="row between" style="margin-bottom:var(--s3)"><b class="t-label">${t('كانون الأول', 'December')}</b><div class="legend">${bac ? `<span><i style="background:var(--pri)"></i>${t('يوم دراسة', 'study day')}</span>` : `<span><i style="background:var(--acc)"></i>${t('يوم دراسة', 'study day')}</span><span><i style="background:var(--pri-cont)"></i>${t('حماه درع', 'shielded')}</span>`}</div></div><div class="pr-month" style="direction:${rtl() ? 'rtl' : 'ltr'}">${head}${days.join('')}</div></div>`;
      if (bac) {
        const body = `<div class="pr-hero">${ui.ring(me.rhythm[0] / me.rhythm[1], { size: 120, sw: 10, inner: `<b class="disp" style="font-size:30px">${me.rhythm[0]}<span class="c3" style="font-size:16px">/${me.rhythm[1]}</span></b>` })}<h1 class="t-h1 mt2">${t('إيقاعك هذا الأسبوع', 'Your rhythm this week')}</h1><p class="t-body-s c2" style="max-width:30ch">${t('لا سلاسل تنكسر هنا. نعدّ الأيام التي درست فيها من أصل الأيام التي خططت لها.', 'No streaks to break here. We count the days you studied out of the days you planned.')}</p></div>
          <div class="pad col gap3">${month}
          <div class="card row"><span class="itile">${ic('trendup')}</span><div class="grow"><b class="t-label">${t('متوسط آخر 4 أسابيع: 4.5 من 5', 'Last 4 weeks: 4.5 of 5 on average')}</b><p class="t-micro c2">${t('إيقاع ثابت يكفي لإكمال المنهج قبل آذار.', 'A steady rhythm that finishes the syllabus before March.')}</p></div></div>
          ${ui.btn(t('عدّل أيام الدراسة', 'Edit study days'), { kind: 'out', block: true, go: 'goal-edit', icon: 'sliders' })}</div>`;
        return ui.page({ title: t('الإيقاع الأسبوعي', 'Weekly rhythm'), body });
      }
      const body = `<div class="pr-hero"><div class="big"><span class="cacc">${ic('flame')}</span>${me.streak}</div><h1 class="t-h1">${t('أيام متتالية', 'days in a row')}</h1><p class="t-body-s c2" style="max-width:30ch">${t('محطة واحدة أو مراجعة واحدة في اليوم تكفي لتستمر السلسلة.', 'One station or one review a day keeps the streak going.')}</p></div>
        <div class="pad col gap3">
          <div class="card"><div class="wk">${D().week.days.map((d, i) => `<div><i class="${i < 3 ? 'on' : ''}${i === 3 ? ' on today' : ''}">${i <= 3 ? ic('check', 's16') : ''}</i>${T(d)}</div>`).join('')}</div></div>
          <div class="card row"><div class="pr-shields">${[0, 1, 2].map((k) => `<span class="pr-shield${k >= me.shields ? ' off' : ''}">${ic('shield', 's20')}</span>`).join('')}</div><div class="grow"><b class="t-label">${t(`${me.shields} درعان`, `${me.shields} shields`)}</b><p class="t-micro c2">${t('يحمي الدرع تلقائيًا يومًا فاتك. الحد 3.', 'A shield protects a missed day automatically. Up to 3.')}</p></div>${ui.btn(t('المتجر', 'Shop'), { kind: 'ton', size: 'sm', go: 'shop', p: { cat: 'util' } })}</div>
          ${month}
          <div class="grid2"><div class="card"><div class="kpi"><b class="num">12</b><small>${t('أطول سلسلة', 'Longest streak')}</small></div></div><div class="card"><div class="kpi"><b class="num">23</b><small>${t('يوم دراسة هذا الفصل', 'study days this term')}</small></div></div></div>
          <p class="t-micro c3">${t('إن انقطعت السلسلة لا تخسر شيئًا من تقدّمك: المهارات والجواهر تبقى.', 'If the streak breaks you lose nothing of your progress: skills and gems stay.')}</p>
        </div>`;
      return ui.page({ title: t('السلسلة', 'Streak'), body });
    },
  });

  /* ═══════════ gems wallet ═══════════ */
  EM.reg({
    id: 'gems', sec: 'progress', ar: 'الجواهر', en: 'Gems', tab: 'me', spec: 'SCR-PRG-07',
    render() {
      const g = EM.st.gems[EM.st.stage];
      const earn = [['book', A('إنهاء محطة', 'Finish a station'), 10], ['star', A('إتقان مهارة', 'Master a skill'), 20], ['refresh', A('مراجعة في وقتها', 'Review on time'), 5], ['tasks', A('مهام اليوم الثلاث', "All three daily quests"), 15]];
      const body = `<section class="pr-wallet"><span class="art">${ic('gem')}</span><span class="overline">${t('رصيدك', 'Your balance')}</span><div class="big mt1">${ic('gem')}${g}</div>
          <div class="caps"><div><small><span>${t('اليوم', 'Today')}</span><span class="num">30/40</span></small>${ui.bar(0.75)}</div><div><small><span>${t('هذا الأسبوع', 'This week')}</span><span class="num">85/120</span></small>${ui.bar(85 / 120)}</div></div></section>
        <div class="pad mt3">${ui.banner('info', t('الجواهر للتزيين فقط: ألوان الرفيق وإكسسواراته ومظاهر المسار. لا تشتري تلميحات ولا محتوى، ولا تُشترى بالمال.', 'Gems are cosmetic only: companion colours, accessories and path looks. They never buy hints or content, and are never sold for money.'), 'hint')}</div>
        <div class="pad mt3">${ui.btn(t('افتح المتجر', 'Open the shop'), { block: true, icon: 'bag', go: 'shop' })}</div>
        ${ui.sec(t('آخر الحركات', 'Recent activity'))}
        <div class="list">${D().ledger.map((x) => ui.li({ icon: x.v > 0 ? 'plus' : 'bag', tile: x.v > 0 ? 'gem' : 'mute', sm: true, title: T(x), sub: T(x.when), end: `<b class="${x.v > 0 ? 'cgem' : 'c2'}" style="font-size:var(--t-label)">${EM.sgn(x.v)}</b>`, chev: false })).join('')}</div>
        ${ui.sec(t('كيف تكسبها', 'How to earn'))}
        <div class="list">${earn.map((x) => ui.li({ icon: x[0], sm: true, title: T(x[1]), end: `<span class="cgem num">${EM.sgn(x[2])}</span>`, chev: false })).join('')}</div>
        <p class="pad t-micro c3 mt3">${t('الحد 40 جوهرة في اليوم و120 في الأسبوع، حتى لا تصبح الجواهر هدفًا بحد ذاتها.', 'Capped at 40 a day and 120 a week, so gems never become the goal.')}</p>`;
      return ui.page({ title: t('الجواهر', 'Gems'), body });
    },
  });

  /* ═══════════ shop ═══════════ */
  const CATS = () => [['cmp', A('الرفيق', 'Companion')], ['color', A('الألوان', 'Colours')], ['acc', A('إكسسوارات', 'Accessories')], ['theme', A('المسار', 'Path')]].concat(EM.isBac() ? [] : [['util', A('أدوات', 'Utility')]]);
  EM.st.pathTheme = EM.st.pathTheme || { g9: 'th-paper', bac: 'th-paper' };
  const owned = (it) => it.price === 0 || EM.st.owned[EM.st.stage].includes(it.id);
  const equipped = (it) => { const c = EM.st.companion[EM.st.stage]; return it.cat === 'cmp' ? c.kind === it.id : it.cat === 'color' ? c.color === it.id : it.cat === 'acc' ? c.acc.includes(it.id) : it.cat === 'theme' ? EM.st.pathTheme[EM.st.stage] === it.id : false; };
  const itName = (it) => (it.cat === 'acc' ? T(EMC.ACC[it.id]) : T(it));
  function preview(it) {
    const c = EM.st.companion[EM.st.stage];
    if (it.cat === 'cmp') return EMC({ kind: it.id, color: c.color, acc: [], size: 70 });
    if (it.cat === 'color') return EMC({ kind: c.kind, color: it.id, acc: [], size: 70 });
    if (it.cat === 'acc') return EMC({ kind: c.kind, color: c.color, acc: [it.id], size: 70 });
    if (it.cat === 'theme') return `<div class="pr-path-pv" style="background:${it.sw[0]}"><svg viewBox="0 0 140 92" aria-hidden="true"><path d="M30 80 C 30 55, 110 60, 110 40 S 50 20, 60 6" fill="none" stroke="${it.sw[1]}" stroke-width="3" stroke-dasharray="1 7" stroke-linecap="round" opacity=".6"/>${[[30, 78], [108, 42], [60, 10]].map(([x, y], i) => `<path d="${ui.OCT}" transform="translate(${x - 11} ${y - 11}) scale(.22)" fill="${i === 1 ? it.sw[1] : 'none'}" stroke="${it.sw[1]}" stroke-width="7"/>`).join('')}</svg></div>`;
    return `<span class="itile lg">${ic('shield', 's28')}</span>`;
  }
  EM.reg({
    id: 'shop', sec: 'progress', ar: 'المتجر', en: 'Shop', tab: 'me', spec: 'SCR-PRG-08',
    render(p) {
      const cat = p.cat || 'cmp'; const g = EM.st.gems[EM.st.stage]; const c = EM.st.companion[EM.st.stage];
      const items = D().shop.filter((it) => it.cat === cat);
      const body = `<div class="pr-shop-hd"><div class="cmpbox">${EMC({ kind: c.kind, color: c.color, acc: c.acc, size: 92, mood: 'wave' })}</div><div class="grow"><span class="overline">${t('رفيقك', 'Your companion')}</span><b class="t-h2" style="display:block">${T(EMC.KINDS[c.kind])}</b><p class="t-micro c2 mt1">${t('كل ما هنا للتزيين فقط.', 'Everything here is cosmetic.')}</p></div></div>
        <div class="chips mt4" role="tablist">${CATS().map(([k, l]) => `<button class="chip" data-act="cat" data-v="${k}" aria-pressed="${k === cat}">${T(l)}</button>`).join('')}</div>
        <div class="pr-grid mt3 stagger">${items.map((it) => { const o = owned(it), e = equipped(it); const shield = it.cat === 'util'; return `<button class="shop-item${o && !shield ? ' owned' : ''}${e ? ' equipped' : ''}" data-act="item" data-v="${it.id}"><div class="pv">${preview(it)}</div><span class="nm">${itName(it)}</span><span class="row2">${shield ? `<span class="price">${ic('gem', 's16')}${it.price}</span><span class="state">${n(EM.me().shields || 0)}/3</span>` : e ? `<span class="state">${ic('check', 's16')} ${t('مستخدم', 'In use')}</span>` : o ? `<span class="state">${t('مملوك', 'Owned')}</span>` : `<span class="price">${ic('gem', 's16')}${it.price}</span>`}</span></button>`; }).join('')}</div>
        <p class="pad t-micro c3 mt4">${t('لا يمكن شراء الجواهر بالمال. تُكسب بالتعلم فقط.', 'Gems cannot be bought with money. They are earned by learning only.')}</p>`;
      return ui.page({ title: t('المتجر', 'Shop'), acts: [ui.counter('gem', g, { go: 'gems', label: t('الجواهر', 'Gems') })], body });
    },
    acts: {
      cat(el) { const cur = EM.cur(); cur.p = Object.assign({}, cur.p, { cat: el.dataset.v }); EM.refresh(); },
      item(el) {
        const it = D().shop.find((x) => x.id === el.dataset.v); const st = EM.st.stage; const c = EM.st.companion[st];
        const equip = () => {
          if (it.cat === 'cmp') c.kind = it.id; else if (it.cat === 'color') c.color = it.id; else if (it.cat === 'theme') EM.st.pathTheme[st] = it.id;
          else if (it.cat === 'acc') { const i = c.acc.indexOf(it.id); if (i >= 0) c.acc.splice(i, 1); else c.acc.push(it.id); }
          EM.refresh();
        };
        if (it.cat === 'util') {
          const me = EM.me();
          if ((me.shields || 0) >= 3) return EM.toast(t('لديك 3 دروع، وهو الحد.', 'You have 3 shields, the maximum.'), { icon: 'info' });
          if (EM.st.gems[st] < it.price) return lack(it);
          return EM.dialog({ icon: 'shield', title: t('اشترِ درع السلسلة؟', 'Buy a streak shield?'), body: t(`${it.price} جوهرة. يحمي يومًا تفوته تلقائيًا.`, `${it.price} gems. It protects one missed day automatically.`), actions: [{ label: t('ليس الآن', 'Not now') }, { label: t('اشترِ', 'Buy'), kind: 'pri', act: () => { EM.st.gems[st] -= it.price; me.shields = (me.shields || 0) + 1; EM.refresh(); EM.toast(t('أُضيف درع', 'Shield added'), { icon: 'check' }); } }] });
        }
        if (owned(it)) { if (it.cat === 'acc' && equipped(it)) { equip(); EM.toast(t('نُزع', 'Removed'), { icon: 'check' }); } else { equip(); EM.toast(t('يُستخدم الآن', 'Now in use'), { icon: 'check' }); } return; }
        if (EM.st.gems[st] < it.price) return lack(it);
        EM.dialog({ icon: 'gem', tone: 'gem', title: t(`اشترِ «${itName(it)}»؟`, `Buy "${itName(it)}"?`), html: `<div style="display:grid;place-items:center;margin:8px 0 4px;height:96px;border-radius:16px;background:var(--surface-2);overflow:hidden">${preview(it)}</div><p>${t(`${it.price} جوهرة · يبقى ${EM.st.gems[st] - it.price}`, `${it.price} gems · ${EM.st.gems[st] - it.price} left`)}</p>`, actions: [{ label: t('ليس الآن', 'Not now') }, { label: t('اشترِ واستخدم', 'Buy & use'), kind: 'pri', act: () => { EM.st.gems[st] -= it.price; EM.st.owned[st].push(it.id); equip(); EM.toast(t('أصبح لك', 'It is yours'), { icon: 'check' }); } }] });
        function lack(x) { EM.dialog({ icon: 'gem', tone: 'gem', title: t('الجواهر لا تكفي بعد', 'Not enough gems yet'), body: t(`تحتاج ${x.price - EM.st.gems[st]} جوهرة أخرى. محطتان أو مراجعتان تكفيان.`, `You need ${x.price - EM.st.gems[st]} more. Two stations or reviews will do.`), actions: [{ label: t('حسنًا', 'OK'), kind: 'pri' }] }); }
      },
    },
  });

  /* ═══════════ reward / mastery / milestone ═══════════ */
  EM.reg({
    id: 'reward', sec: 'progress', ar: 'مكافأة', en: 'Reward', modal: true, spec: 'SCR-PRG-09',
    states: ['default', 'mastery', 'milestone'],
    render(p, c) {
      const kind = p.kind || (c.state !== 'default' ? c.state : 'reward'); const bac = EM.isBac();
      const K = {
        reward: { fill: 'var(--pri)', on: 'var(--on-pri)', icon: 'trophy', over: t('وحدة مكتملة', 'Unit complete'), h: bac ? t('أنهيت «النهايات والاستمرار»', 'You finished "Limits & continuity"') : t('أنهيت «الأعداد والكسور»', 'You finished "Numbers & fractions"'), sub: t('كل محطاتها مكتملة. اختبار الوحدة يحوّلها إلى متقنة.', 'All its stations are done. The unit test turns it to mastered.'), gems: 20, xp: 40 },
        mastery: { fill: 'var(--gold)', on: 'var(--ink)', icon: null, over: t('مهارة متقنة', 'Skill mastered'), h: bac ? t('أتقنت: معادلة المماس', 'Mastered: tangent line') : t('أتقنت: القاسم المشترك الأكبر', 'Mastered: greatest common divisor'), sub: t('ستعود إليك في مراجعة بعد 3 أسابيع لتبقى ثابتة.', 'It will come back in a review in 3 weeks so it stays.'), gems: 20, xp: 30 },
        milestone: { fill: 'var(--acc)', on: 'var(--on-acc)', icon: 'flag', over: t('علامة طريق', 'Milestone'), h: bac ? t('منتصف الجزء الأول', 'Halfway through Part 1') : t('منتصف الوحدة الأولى', 'Halfway through unit 1'), sub: t('فتحت لونًا جديدًا لرفيقك: الزعفران.', 'You unlocked a new companion colour: Saffron.'), gems: 15, xp: 25 },
      }[kind] || {};
      const glyph = K.icon ? `<span style="position:relative;color:${K.on}">${ic(K.icon, 's32')}</span>` : `<svg width="52" height="52" viewBox="0 0 28 28" style="position:relative" aria-hidden="true"><g fill="${K.on}"><rect x="7" y="7" width="14" height="14" rx="2"/><rect x="7" y="7" width="14" height="14" rx="2" transform="rotate(45 14 14)"/></g></svg>`;
      const medal = `<div class="medal" style="width:148px;height:148px"><svg viewBox="0 0 100 100"><path d="${ui.OCT}" fill="${K.fill}"/><path d="${ui.OCT}" fill="none" stroke="${K.on}" stroke-width="1.4" opacity=".35" transform="translate(50 50) scale(.84) translate(-50 -50)"/></svg>${glyph}</div>`;
      const extra = kind === 'mastery'
        ? `<div class="card row"><div class="row gap2">${ui.mg(3, 34)}${ic('arrow', 's18 c3')}${ui.mg(4, 34)}</div><div class="grow"><b class="t-label">${T(EM.MASTERY[3])} ← ${T(EM.MASTERY[4])}</b><p class="t-micro c2">${t('اجتزت اختبار الوحدة بـ 85%', 'You passed the unit test with 85%')}</p></div></div>`
        : kind === 'milestone'
          ? `<div class="card row"><div style="width:56px;display:grid;place-items:center">${EMC({ kind: EM.st.companion[EM.st.stage].kind, color: 'saffron', acc: EM.st.companion[EM.st.stage].acc, size: 52, mood: 'correct' })}</div><div class="grow"><b class="t-label">${t('لون الزعفران', 'Saffron colour')}</b><p class="t-micro c2">${t('جرّبه الآن من المتجر، مجانًا.', 'Try it now in the shop, free.')}</p></div>${ui.btn(t('جرّبه', 'Try'), { kind: 'ton', size: 'sm', go: 'shop', p: { cat: 'color' } })}</div>`
          : `<div class="card row"><span class="itile">${ic('clipcheck')}</span><div class="grow"><b class="t-label">${t('اختبار الوحدة جاهز', 'Unit test ready')}</b><p class="t-micro c2">${t('12 سؤالًا · 80% لتتقن الوحدة', '12 questions · 80% to master the unit')}</p></div>${ui.btn(t('لاحقًا', 'Later'), { kind: 'txt', size: 'sm', act: 'done' })}</div>`;
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 20px)"><div class="celebrate" style="isolation:isolate"><span class="pr-rw-glow"></span>${medal}<span class="overline">${K.over}</span><h1 class="t-h1" style="max-width:24ch">${K.h}</h1><p class="c2 t-body-s" style="max-width:30ch">${K.sub}</p>
        ${ui.stat3([{ v: EM.sgn(K.gems), l: t('جوهرة', 'gems'), icon: 'gem', cls: 'cgem' }, { v: EM.sgn(K.xp), l: 'XP', icon: 'star', cls: 'cgold' }, { v: kind === 'mastery' ? t('متقنة', 'Mastered') : bac ? EM.sgn(3, '%') : '5/8', l: kind === 'mastery' ? t('المستوى', 'level') : bac ? t('جاهزية', 'readiness') : t('محطات', 'stations'), icon: kind === 'mastery' ? 'crown' : bac ? 'trendup' : 'target', cls: 'cp' }])}</div>
        <div class="pad">${extra}</div></div>
        <div class="scr-foot">${kind === 'reward' ? `<div class="col gap2">${ui.btn(t('ابدأ اختبار الوحدة', 'Start the unit test'), { block: true, size: 'lg', go: 'unit-test' })}${ui.btn(t('تابع المسار', 'Continue the path'), { kind: 'txt', block: true, act: 'done' })}</div>` : ui.btn(t('تابع', 'Continue'), { block: true, size: 'lg', act: 'done' })}</div>`;
    },
    mount() { setTimeout(() => ui.confetti(30), 260); },
    acts: { done: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ energy ═══════════ */
  EM.st.energy = EM.st.energy ?? 4;
  EM.reg({
    id: 'energy', sec: 'progress', ar: 'الطاقة', en: 'Energy', overlay: true, base: 'games', spec: 'SCR-PRG-10',
    render() {
      const e = EM.st.energy;
      return `<div class="col center" style="text-align:center"><span class="overline">${t('طاقة الألعاب', 'Game energy')}</span><h2 class="t-h1">${n(e)} ${t('من 5', 'of 5')}</h2></div>
        <div class="pr-energy mt4">${[0, 1, 2, 3, 4].map((k) => `<i class="${k < e ? 'on' : k === e ? 'fill' : ''}">${ic('bolt', 's20')}</i>`).join('')}</div>
        <p class="t-label-s c2 mt3" style="text-align:center">${e < 5 ? t('الطاقة التالية بعد 18 دقيقة', 'Next energy in 18 minutes') : t('الطاقة ممتلئة', 'Energy is full')}</p>
        <div class="list bare mt4">${ui.li({ icon: 'book', tile: 'ok', sm: true, title: t('التعلّم والمراجعة لا تحتاج طاقة', 'Learning and review never need energy'), sub: t('المحطات والاختبارات والأدوات مفتوحة دائمًا', 'Stations, tests and tools are always open'), chev: false })}${ui.li({ icon: 'clock', tile: 'acc', sm: true, title: t('طاقة كل 30 دقيقة', 'One energy every 30 minutes'), chev: false })}${ui.li({ icon: 'refresh', tile: 'acc', sm: true, title: t('مراجعة في وقتها تملأ طاقة', 'An on-time review refills one'), chev: false })}</div>
        <div class="mt4">${ui.btn(t('حسنًا', 'OK'), { block: true, close: true, kind: 'ton' })}</div>`;
    },
  });

  /* ═══════════ guardian report ═══════════ */
  EM.reg({
    id: 'report', sec: 'progress', ar: 'تقرير ولي الأمر', en: 'Guardian report', tab: 'me', spec: 'SCR-PRG-11',
    render() {
      const me = EM.me(), bac = EM.isBac(), wk = D().week.minutes[EM.st.stage].reduce((a, b) => a + b, 0);
      const good = bac ? [t('أنهى امتحانًا تجريبيًا ثانيًا وتحسّن 13 علامة (141 من 200).', 'Finished a second mock exam, up 13 marks (141/200).'), t('درس 4 أيام من 5 مخطط لها.', 'Studied 4 of 5 planned days.')] : [t('أتقن مهارة «القاسم المشترك الأكبر».', 'Mastered "greatest common divisor".'), t('درس 5 أيام متتالية، 15 دقيقة في المتوسط.', 'Studied 5 days in a row, 15 minutes on average.')];
      const help = bac ? [t('إشارة المشتق: خطآن وهو متأكد. مراجعة قصيرة معه تكفي.', 'Sign of the derivative: two mistakes while sure. A short review together helps.')] : [t('جمع الكسور: يجمع البسطين والمقامين. اسألوه: لماذا نوحّد المقامات؟', 'Adding fractions: adds tops and bottoms. Ask: why do we use a common denominator?')];
      const card = `<div class="pr-rep"><div class="hd">${ui.mark(36, { fill: 'var(--on-pri)', dot: 'var(--pri)' })}<div class="grow"><b class="t-label">${t('تقرير الأسبوع', 'Weekly report')} · ${T(me.name)}</b><small>${t('5 – 11 كانون الأول 2026', '5 – 11 Dec 2026')} · ${bac ? t('البكالوريا العلمي', 'Baccalaureate') : t('الصف التاسع', 'Grade 9')}</small></div></div>
        <div class="bd"><div class="k3"><div><b>${wk}</b><small>${t('دقيقة', 'minutes')}</small></div><div><b>${bac ? 9 : 6}</b><small>${t('محطات', 'stations')}</small></div><div><b>${bac ? `${me.readiness}%` : 1}</b><small>${bac ? t('جاهزية تقديرية', 'est. readiness') : t('مهارة متقنة', 'skill mastered')}</small></div></div>
          <div><h3>${ic('check', 's16')}${t('ما يسير جيدًا', 'Going well')}</h3><ul>${good.map((x) => `<li>${x}</li>`).join('')}</ul></div>
          <div><h3>${ic('bulb', 's16')}${t('ما يمكن دعمه', 'Where to help')}</h3><ul>${help.map((x) => `<li>${x}</li>`).join('')}</ul></div>
          ${bac ? `<div><h3>${ic('calendar', 's16')}${t('الامتحان', 'Exam')}</h3><p class="t-body-s">${t(`بعد ${me.examDays} يومًا. الخطة في المرحلة الأولى: إكمال المنهج.`, `In ${me.examDays} days. The plan is in phase one: covering the syllabus.`)}</p></div>` : ''}</div>
        <div class="ft">${ic('shield', 's16')}${t('أُنشئ على الجهاز. لا حسابات ولا رفع بيانات.', 'Made on the device. No accounts, nothing uploaded.')}</div></div>`;
      return ui.page({ title: t('تقرير ولي الأمر', 'Guardian report'), body: `<div class="pad"><p class="t-body-s c2" style="margin-bottom:var(--s4)">${t('ملخص هادئ للأسبوع يمكنك إرساله لأهلك كصورة. لا يتضمن أخطاءك بالتفصيل.', 'A calm summary of the week to send to your family as an image. It does not list your mistakes in detail.')}</p></div>${card}`, foot: ui.btn(t('شارك التقرير', 'Share the report'), { block: true, size: 'lg', icon: 'upload', act: 'share' }) });
    },
    acts: {
      share() {
        EM.sheet(`<h2>${t('مشاركة التقرير', 'Share the report')}</h2><p class="t-body-s c2 mt1">${t('صورة PNG تُنشأ على جهازك وتُرسل عبر التطبيق الذي تختاره.', 'A PNG made on your device and sent through the app you choose.')}</p>
          <div class="pr-share">${[['download', A('حفظ في الصور', 'Save to photos')], ['link', A('تطبيق مراسلة', 'Messaging app')], ['file', A('ملف PDF', 'PDF file')], ['copy', A('نسخ النص', 'Copy text')]].map((x) => `<button data-act="shared"><span class="itile">${ic(x[0])}</span>${T(x[1])}</button>`).join('')}</div>
          <div class="mt4">${ui.btn(t('إلغاء', 'Cancel'), { kind: 'txt', block: true, close: true })}</div>`, { def: { acts: { shared: () => { EM.closeTop(); EM.toast(t('التقرير جاهز للمشاركة', 'Report ready to share'), { icon: 'check' }); } } } });
      },
    },
  });
})();
