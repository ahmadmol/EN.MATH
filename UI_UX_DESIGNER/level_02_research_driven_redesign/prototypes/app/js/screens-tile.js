/* Style tile: one screen per direction, built from the live CSS, so the tile can never drift from the screens. */
(function () {
  const { t, ui, M } = EM; const { icon } = ui;
  const IDEA = {
    A: ['الدفتر الحي', 'Living notebook', 'ورق مربعات، حبر أزرق، قلم تحديد. المسار هامش يتعرّج، والتقدّم ختم.', 'Grid paper, ballpoint blue, highlighter. The path winds down the margin; progress is a stamp.'],
    B: ['هندسة دمشقية', 'Damascene geometry', 'نجمة ثمانية، زوايا مشطوفة، ذهب وفيروزي. المسار محور، وكل قسم وردة تكتمل.', 'Eight-point star, chamfered corners, teal and gold. The path is an axis; each section is a rosette that fills.'],
    C: ['كوكبة المهارات', 'Skill constellation', 'سماء الفجر أو الليل، زجاج مقروء، نجوم تضيء. كل قسم كوكبة ترسمها بنفسك.', 'Dawn or night sky, legible glass, stars that light up. Each section is a constellation you draw.'],
  };
  const STATES = [['LOCKED', 'مقفلة', 'Locked', 'lock'], ['AVAILABLE', 'متاحة', 'Available', 'learn'], ['CURRENT', 'الحالية', 'Current', 'learn'], ['COMPLETED', 'منجزة', 'Done', 'check'], ['MASTERED', 'متقنة', 'Mastered', 'sparkle'], ['REVIEW_DUE', 'مراجعة', 'Review', 'refresh']];
  EM.screen('tile', { title: 'لوحة الأسلوب', group: 'lab',
    render: () => { const d = EM.state.dir, I = IDEA[d];
      return `${ui.status()}${ui.top({ title: t(I[0], I[1]), sub: t('لوحة الأسلوب · ' + d, 'Style tile · ' + d) })}<div class="body tile">
        <p class="b2 muted" style="margin:0 0 10px">${t(I[2], I[3])}</p>
        <div class="sw-row"></div>
        <div class="card ty"><div class="d2">${t('الكسور المختزلة', 'Reduced fractions')}</div><div class="h2">${t('عنوان قسم', 'Section title')}</div>
          <p class="b1" style="margin:4px 0">${t('نص الدرس يُقرأ بسهولة، والرياضيات دائمًا من اليسار:', 'Lesson text reads easily, and maths always runs left-to-right:')} ${M.m(`${M.frac(12, 18)} = ${M.frac(2, 3)}`)}</p>
          <span class="cap muted">Readex Pro · IBM Plex Sans Arabic · STIX Two Math · Inter</span></div>
        <div class="row cmp" style="gap:8px;flex-wrap:wrap"><button class="btn primary">${t('تابع', 'Continue')}</button><button class="btn quiet">${t('تلميح', 'Hint')}</button><span class="chip">${icon('bolt', 14)} 5</span><span class="tag">${M.pct(3, 1)}</span><button class="iconbtn" aria-label="x">${icon('x', 20)}</button></div>
        <h3 class="h2" style="margin:14px 0 6px">${t('حالات المحطة', 'Station states')}</h3>
        <div class="sts">${STATES.map(([s, a, e, ic]) => `<div class="stc"><span class="nd nd-${d} s-${s}" style="position:relative;width:${s === 'CURRENT' ? 64 : 54}px;height:${s === 'CURRENT' ? 64 : 54}px">${d === 'C' ? ui.starSVG(s) : ''}<span class="nd-i">${icon(ic, 22)}</span></span><small class="cap">${t(a, e)}</small></div>`).join('')}</div>
        <h3 class="h2" style="margin:14px 0 6px">${t('لحظة الصواب والخطأ', 'Right and wrong moments')}</h3>
        <div class="row rw" style="gap:14px;align-items:center"><div class="rwc ok">${ui.mark(true)}<small class="cap">${t('صواب', 'Right')}</small></div><div class="rwc">${ui.mark(false)}<small class="cap">${t('ليس بعد', 'Not yet')}</small></div>
          ${d === 'B' ? `<div class="rwc">${ui.rosette(5, 8, 64)}<small class="cap">${t('وردة القسم', 'Section rosette')}</small></div>` : ''}<div class="rwc tcomp"></div></div></div>`; },
    mount(el) {
      const cs = getComputedStyle(document.body), names = ['--bg', '--paper', '--ink', '--pri', '--pri-2', '--hl', '--red', '--ok'].concat(EM.state.dir === 'B' ? ['--gold'] : EM.state.dir === 'C' ? ['--star-c'] : []);
      el.querySelector('.sw-row').innerHTML = names.map((n) => `<div class="tsw"><i style="background:var(${n})"></i><small dir="ltr">${n.slice(2)}</small></div>`).join('');
      const c = EM.companion.mount(el.querySelector('.tcomp'), { size: 74, mood: 'correct' }); return () => c.destroy();
    } });
  const css = document.createElement('style');
  css.textContent = `.tile .sw-row{display:grid;grid-template-columns:repeat(5,1fr);gap:12px 8px;margin-bottom:12px;align-items:start}.tsw i{display:block;height:40px;border-radius:10px;box-shadow:inset 0 0 0 1px rgba(0,0,0,.12)}.tsw small{font:500 10px/1.3 Inter;color:var(--ink-2);display:block;margin-top:3px}
  .tile .ty{margin-bottom:10px}.sts{display:grid;grid-template-columns:repeat(3,1fr);gap:12px 6px}.stc{display:flex;flex-direction:column;align-items:center;gap:14px;min-height:100px;justify-content:flex-end}.tile .sts{gap:18px 6px}
  .rwc{display:flex;flex-direction:column;align-items:center;gap:6px}.tcomp{width:74px;height:86px;margin-inline-start:auto}`;
  document.head.appendChild(css);
})();
