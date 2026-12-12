/* Tools + the exercise ladder.
   - Tools hub: calculator, step solver ("solve with me" by default: you propose each step, then it shows its own),
     graph lab (Desmos-style: every parameter is a slider; derivative overlay for Bac), and the shared keypad.
   - Exercise ladder: the 8-rung progression (discovery → easy → choice → fill-in → drag → manipulate → composite → full exam),
     each rung linked to a working demo in the lesson player. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const v = M.v;

  EM.screen('tools', { title: 'الأدوات', group: 'tools',
    render: () => { const bac = EM.state.stage === 'bac';
      const T = [['solver', 'sparkle', 'المحلّل بالخطوات', 'Step solver', 'حلّ معي، خطوة خطوة، مع «لماذا؟»', 'Solve with me, step by step, with “why?”'],
        ['graphlab', 'graph', 'مختبر الدوال', 'Graph lab', bac ? 'منزلقات، مشتق، مماس، جدول قيم' : 'منزلقات وجدول قيم', bac ? 'Sliders, derivative, tangent, table' : 'Sliders and a table of values'],
        ['calc', 'calc', bac ? 'الحاسبة العلمية' : 'الحاسبة', bac ? 'Scientific calculator' : 'Calculator', 'مع شريط عمليات تعود إليه', 'With a tape you can go back to'],
        ['exercises', 'learn', 'سلّم التمارين', 'Exercise ladder', 'من الاكتشاف إلى الامتحان الكامل', 'From discovery to the full exam']];
      return `${ui.status()}${ui.top({ title: t('الأدوات', 'Tools'), back: false })}<div class="body"><div class="tools">${T.map(([id, ic, a, e, d1, d2], i) => `<button class="card tl ${i === 0 ? 'wide' : ''}" data-go="${id}"><span class="oc-ic">${icon(ic, 22)}</span><b class="h2">${t(a, e)}</b><span class="cap muted">${t(d1, d2)}</span></button>`).join('')}</div>
        <div class="card row" style="gap:10px;margin-top:12px"><span class="oc-ic">${icon('info', 20)}</span><span class="b2 muted grow">${t('الأدوات تعمل دون اتصال. في الاختبارات تُقفل، لأن الامتحان الرسمي بلا آلة.', 'Tools work offline. They lock during tests, like the real exam.')}</span></div></div>${ui.nav('tools')}`; } });

  /* ---------- step solver ---------- */
  const PROBS = {
    g9: { eq: () => M.m(`2${v('x')} + 6 = 14`), steps: [
      { show: () => M.m(`2${v('x')} <span class="mv">+ 6</span> = 14`), op: ['اطرح 6 من الطرفين', 'Subtract 6 from both sides'], why: ['نريد أن يبقى الحد الذي فيه x وحده. ما نطرحه من طرف نطرحه من الآخر فتبقى المساواة.', 'We want the x-term alone. Subtracting the same from both sides keeps the equality.'], res: () => M.m(`2${v('x')} = 8`),
        choices: [['اطرح 6 من الطرفين', 'Subtract 6 from both sides', 1], ['اقسم على 2 أولًا', 'Divide by 2 first', 1, 'ممكن أيضًا! ستحصل على x + 3 = 7. سنكمل بالطريقة الأقصر.'], ['اطرح 6 من الطرف الأيسر فقط', 'Subtract 6 from the left only', 0, 'هذا يكسر المساواة: 2x = 14 لم تعد صحيحة.']] },
      { show: () => M.m(`<span class="mv">2</span>${v('x')} = 8`), op: ['اقسم الطرفين على 2', 'Divide both sides by 2'], why: ['2x تعني 2 × x. عكس الضرب القسمة.', '2x means 2 × x. The inverse of multiplying is dividing.'], res: () => M.m(`${v('x')} = 4`),
        choices: [['اقسم الطرفين على 2', 'Divide both sides by 2', 1], ['اطرح 2 من الطرفين', 'Subtract 2 from both sides', 0, '2x ليست 2 + x. الطرح يعطي 2x − 2 = 6، ولا يعزل x.']] },
    ], check: () => M.m(`2 × 4 + 6 = 14 ✓`) },
    bac: { eq: () => M.m(`f(${v('x')}) = ${v('x')}<sup>2</sup> e<sup>${v('x')}</sup>  →  f′(${v('x')}) = ?`), steps: [
      { show: () => M.m(`(<span class="mv">${v('u')}</span>·<span class="mv">${v('v')}</span>)′`), op: ['قاعدة مشتق الجداء', 'Product rule'], why: ['التابع جداء تابعين: u = x² و v = eˣ.', 'It’s a product: u = x², v = eˣ.'], res: () => M.m(`u′v + uv′`),
        choices: [['مشتق الجداء', 'Product rule', 1], ['مشتق التركيب', 'Chain rule', 0, 'لا يوجد تابع داخل تابع هنا، بل جداء تابعين.']] },
      { show: () => M.m(`2${v('x')}·e<sup>${v('x')}</sup> + ${v('x')}<sup>2</sup>·e<sup>${v('x')}</sup>`), op: ['عوّض المشتقات', 'Substitute the derivatives'], why: ['(x²)′ = 2x و (eˣ)′ = eˣ.', '(x²)′ = 2x and (eˣ)′ = eˣ.'], res: () => M.m(`${v('x')}e<sup>${v('x')}</sup>(${v('x')} + 2)`),
        choices: [['عوّض ثم أخرج عاملًا مشتركًا', 'Substitute, then factor', 1], ['اضرب المشتقين فقط', 'Multiply the two derivatives', 0, '(uv)′ ≠ u′v′. هذا خطأ شائع جدًا.']] },
    ], check: () => t(`الإشارة: ${M.m(`${v('x')}e<sup>${v('x')}</sup>(${v('x')} + 2)`)} تنعدم عند ${M.m('0')} و ${M.m('−2')}`, 'Sign: zero at 0 and −2') },
  };
  EM.screen('solver', { title: 'المحلّل بالخطوات', group: 'tools',
    render: () => { const P = PROBS[EM.state.stage];
      return `${ui.status()}${ui.top({ title: t('المحلّل بالخطوات', 'Step solver') })}<div class="body">
        <div class="card sv-in"><small class="cap muted">${t('المسألة', 'Problem')}</small><div class="sv-eq" dir="ltr">${P.eq()}</div><div class="row cap muted" style="gap:8px">${icon('pencil', 14)} ${t('اكتبها بلوحة الرياضيات · التصوير لاحقًا', 'Type it with the maths keypad · scanning later')}</div></div>
        <div class="segmented"><button class="sg on" data-mode="with">${t('حلّ معي', 'Solve with me')}</button><button class="sg" data-mode="all">${t('اعرض الحل كاملًا', 'Show full solution')}</button></div>
        <ol class="sv-steps"></ol></div>`; },
    mount(el) {
      const P = PROBS[EM.state.stage], ol = el.querySelector('.sv-steps'); let mode = 'with', k = 0;
      const stepHTML = (s, i) => `<li class="card sv-st"><div class="row"><i class="num sv-n">${i + 1}</i><div class="grow"><div class="sv-show" dir="ltr">${s.show()}</div><b class="b1">${t(...s.op)}</b>
        <details class="why"><summary>${t('لماذا؟', 'Why?')}</summary>${t(...s.why)}</details></div></div><div class="sv-res" dir="ltr">${icon('back', 16)} ${s.res()}</div></li>`;
      const ask = (s) => `<li class="card sv-ask"><b class="b1">${t('ما الخطوة التالية برأيك؟', 'What’s the next step?')}</b><div class="col" style="gap:8px;margin-top:10px">${s.choices.map((c, j) => `<button class="card opt sv-c" data-j="${j}"><span class="grow">${t(c[0], c[1])}</span></button>`).join('')}</div><div class="sv-fb b2"></div></li>`;
      const done = () => `<li class="card sv-done">${icon('check', 20)}<span><b>${t('تحقّق', 'Check')}:</b> <span dir="ltr">${P.check()}</span></span></li>`;
      function render() {
        if (mode === 'all') { ol.innerHTML = P.steps.map(stepHTML).join('') + done(); return; }
        ol.innerHTML = P.steps.slice(0, k).map(stepHTML).join('') + (k < P.steps.length ? ask(P.steps[k]) : done());
        ol.querySelectorAll('.sv-c').forEach((b) => b.addEventListener('click', () => { const c = P.steps[k].choices[Number(b.dataset.j)], fb = ol.querySelector('.sv-fb');
          if (c[2]) { EM.feedback('correct'); if (c[3]) { fb.innerHTML = c[3]; } setTimeout(() => { k++; render(); const last = ol.querySelectorAll('.sv-st'); const li = last[last.length - 1]; if (li) { EM.anim(li, [{ opacity: 0, transform: 'translateY(10px)' }, { opacity: 1, transform: 'none' }], { duration: 320 }); const mv = li.querySelectorAll('.mv'); mv.forEach((m) => EM.anim(m, [{ transform: 'none', color: 'inherit' }, { transform: 'translateY(-10px)', color: 'var(--red)' }, { transform: 'translateY(-10px) translateX(40px)', opacity: .2 }, { transform: 'none', opacity: 1 }], { duration: 900 })); } }, c[3] ? 1200 : 250); }
          else { EM.feedback('wrong'); b.classList.add('bad'); fb.innerHTML = `<span style="color:var(--red)">${c[3]}</span>`; } }));
      }
      el.querySelectorAll('[data-mode]').forEach((b) => b.addEventListener('click', () => { mode = b.dataset.mode; el.querySelectorAll('[data-mode]').forEach((x) => x.classList.toggle('on', x === b)); render(); }));
      render();
    } });

  /* ---------- graph lab ---------- */
  EM.screen('graphlab', { title: 'مختبر الدوال', group: 'tools',
    render: () => { const bac = EM.state.stage === 'bac';
      return `${ui.status()}${ui.top({ title: t('مختبر الدوال', 'Graph lab'), actions: `<button class="iconbtn" aria-label="${t('جدول', 'Table')}" data-tbl>${icon('chart', 22)}</button>` })}
        <div class="body gl"><div class="card gbox"><svg class="gl-svg" viewBox="0 0 320 240" dir="ltr"></svg></div>
        <div class="gl-ex card"><div class="row"><i class="dot" style="background:var(--pri)"></i><span dir="ltr" class="gl-f grow"></span></div>
          ${bac ? `<label class="row cap" style="gap:8px;margin-top:6px"><input type="checkbox" data-d checked> ${t('أظهر المشتق والمماس', 'Show derivative and tangent')}</label>` : ''}</div>
        ${[['a', -3, 3, .1], ['b', -3, 3, .1], ['c', -3, 3, .1]].map(([k, lo, hi, s]) => `<label class="sl"><span class="sl-n" dir="ltr">${v(k)}</span><input type="range" dir="ltr" min="${lo}" max="${hi}" step="${s}" data-p="${k}"><span class="sl-v num" dir="ltr"></span><button class="chip sl-play" data-play="${k}" aria-label="play">${icon('play', 14)}</button></label>`).join('')}
        <div class="gl-tbl" hidden></div></div>`; },
    mount(el) {
      const bac = EM.state.stage === 'bac'; const P = bac ? { a: 1, b: 0, c: -3 } : { a: 2, b: -1, c: 0 };
      const f = bac ? (x) => P.a * x ** 3 + P.b * x * x + P.c * x : (x) => P.a * x + P.b;
      const df = (x) => 3 * P.a * x * x + 2 * P.b * x + P.c; let px = 1.2, playing = null;
      const X = (x) => 160 + x * 36, Y = (y) => 120 - y * 26, svg = el.querySelector('.gl-svg');
      const fmt = (n) => String(Math.round(n * 10) / 10).replace('-', '−');
      /* a readable polynomial: no 1·x, no 0 terms, signs folded */
      const poly = (terms) => { let s = ''; terms.forEach(([c, p]) => { const r = Math.round(c * 10) / 10; if (!r) return; const mag = Math.abs(r), xs = p === 0 ? '' : p === 1 ? v('x') : `${v('x')}<sup>${p}</sup>`;
        const body = (mag === 1 && p > 0 ? '' : String(mag)) + xs; s += s ? ` ${r < 0 ? '−' : '+'} ${body}` : `${r < 0 ? '−' : ''}${body}`; }); return s || '0'; };
      function draw() {
        let d = ''; for (let x = -4.4; x <= 4.4; x += .05) { const y = f(x); if (Math.abs(y) > 5) { d += ' '; continue; } d += (d && !d.endsWith(' ') ? 'L' : 'M') + X(x).toFixed(1) + ' ' + Y(y).toFixed(1); }
        let dd = ''; if (bac) for (let x = -4.4; x <= 4.4; x += .05) { const y = df(x); if (Math.abs(y) > 5) { dd += ' '; continue; } dd += (dd && !dd.endsWith(' ') ? 'L' : 'M') + X(x).toFixed(1) + ' ' + Y(y).toFixed(1); }
        const showD = bac && el.querySelector('[data-d]')?.checked; const m = df(px), y0 = f(px);
        svg.innerHTML = `<g stroke="var(--line)">${[-4, -3, -2, -1, 1, 2, 3, 4].map((k) => `<path d="M${X(k)} 0V240"/><path d="M0 ${Y(k)}H320"/>`).join('')}</g><path d="M0 ${Y(0)}H320M${X(0)} 0V240" stroke="var(--ink-2)"/>
          ${[-4, -2, 2, 4].map((k) => `<text x="${X(k)}" y="${Y(0) + 14}" font-size="10" fill="var(--ink-2)" text-anchor="middle" font-family="Inter">${String(k).replace('-', '−')}</text>`).join('')}
          ${showD ? `<path d="${dd.replace(/ M/g, 'M')}" fill="none" stroke="var(--red)" stroke-width="2" stroke-dasharray="5 4"/>` : ''}
          <path d="${d.replace(/ M/g, 'M')}" fill="none" stroke="var(--pri)" stroke-width="3.2" stroke-linecap="round"/>
          ${showD ? `<path d="M${X(px - 1.4)} ${Y(y0 - 1.4 * m)}L${X(px + 1.4)} ${Y(y0 + 1.4 * m)}" stroke="var(--ok)" stroke-width="2.5"/>` : ''}
          <circle class="gpt" cx="${X(px)}" cy="${Y(y0)}" r="9" fill="var(--pri)" stroke="var(--paper)" stroke-width="3"/>
          <g transform="translate(${Math.min(250, X(px) + 12)} ${Math.max(16, Y(y0) - 14)})"><rect x="-4" y="-13" width="${showD ? 86 : 64}" height="${showD ? 34 : 19}" rx="6" fill="var(--paper)" stroke="var(--line)"/><text font-size="11" font-family="Inter" fill="var(--ink)">(${fmt(px)}, ${fmt(y0)})</text>${showD ? `<text y="15" font-size="11" font-family="Inter" fill="var(--ok)">m = ${fmt(m)}</text>` : ''}</g>`;
        el.querySelector('.gl-f').innerHTML = M.m(`f(${v('x')}) = ${poly(bac ? [[P.a, 3], [P.b, 2], [P.c, 1]] : [[P.a, 1], [P.b, 0]])}`);
        el.querySelectorAll('[data-p]').forEach((s) => { s.value = P[s.dataset.p]; s.parentElement.querySelector('.sl-v').textContent = fmt(P[s.dataset.p]); });
        const tb = el.querySelector('.gl-tbl'); if (!tb.hidden) tb.innerHTML = `<table dir="ltr"><tr><th>${v('x')}</th>${[-2, -1, 0, 1, 2].map((k) => `<td>${fmt(k)}</td>`).join('')}</tr><tr><th>f(${v('x')})</th>${[-2, -1, 0, 1, 2].map((k) => `<td>${fmt(f(k))}</td>`).join('')}</tr></table>`;
      }
      if (!bac) el.querySelectorAll('.sl')[2].style.display = 'none';
      el.querySelectorAll('[data-p]').forEach((s) => s.addEventListener('input', () => { P[s.dataset.p] = Number(s.value); draw(); }));
      el.querySelectorAll('[data-play]').forEach((b) => b.addEventListener('click', () => { if (playing) { clearInterval(playing); playing = null; return; } const k = b.dataset.play; let dir = 1;
        playing = setInterval(() => { P[k] = Math.round((P[k] + dir * .1) * 10) / 10; if (Math.abs(P[k]) >= 3) dir = -dir; draw(); }, 60); }));
      const dEl = el.querySelector('[data-d]'); if (dEl) dEl.addEventListener('change', draw);
      el.querySelector('[data-tbl]').addEventListener('click', () => { const tb = el.querySelector('.gl-tbl'); tb.hidden = !tb.hidden; draw(); });
      let drag = false; const toX = (e) => { const r = svg.getBoundingClientRect(); return Math.max(-4, Math.min(4, ((e.clientX - r.left) / r.width * 320 - 160) / 36)); };
      svg.addEventListener('pointerdown', (e) => { drag = true; svg.setPointerCapture(e.pointerId); px = toX(e); draw(); }); svg.addEventListener('pointermove', (e) => { if (drag) { px = toX(e); draw(); } }); svg.addEventListener('pointerup', () => { drag = false; });
      draw(); return () => playing && clearInterval(playing);
    } });

  /* ---------- calculator ---------- */
  EM.screen('calc', { title: 'الحاسبة', group: 'tools',
    render: () => { const sci = [['sin', 'sin('], ['cos', 'cos('], ['tan', 'tan('], ['ln', 'ln('], ['√', '√('], ['x²', '^2'], ['π', 'π'], ['e', 'e'], ['(', '('], [')', ')'], ['÷', '/'], ['×', '*']];
      return `${ui.status()}${ui.top({ title: t('الحاسبة', 'Calculator') })}<div class="body calc"><ol class="tape" dir="ltr">${EM.state.stage === 'bac' ? '<li><span>e^2</span><b>7.3890561</b></li><li><span>√(144) + 3</span><b>15</b></li>' : '<li><span>12 × 15</span><b>180</b></li><li><span>(3 + 5) ÷ 4</span><b>2</b></li>'}</ol>
        <div class="card cdisp" dir="ltr"><div class="cexpr"></div><div class="cres num"></div></div>
        <div class="sci" dir="ltr">${(EM.state.stage === 'bac' ? sci : [['(', '('], [')', ')'], ['x²', '^2'], ['√', '√('], ['÷', '/'], ['×', '*']]).map(([a, b]) => `<button class="kp-k fn" data-in="${b}">${a}</button>`).join('')}</div>
        <div class="kp" dir="ltr">${['7', '8', '9', 'del', '4', '5', '6', '-', '1', '2', '3', '+', '0', '.', 'AC', '='].map((k) => `<button class="kp-k ${'del-+AC='.includes(k) ? 'fn' : ''} ${k === '=' ? 'eqk' : ''}" data-in="${k}"${k === 'del' ? ` aria-label="${t('حذف', 'Delete')}"` : ''}>${k === 'del' ? icon('back', 20) : k === '-' ? '−' : k}</button>`).join('')}</div></div>`; },
    mount(el) { let ex = ''; const de = el.querySelector('.cexpr'), dr = el.querySelector('.cres');
      const ev = (s) => { try { const js = s.replace(/π/g, 'Math.PI').replace(/(?<![a-z])e(?![a-z])/g, 'Math.E').replace(/√\(/g, 'Math.sqrt(').replace(/sin\(/g, 'Math.sin(').replace(/cos\(/g, 'Math.cos(').replace(/tan\(/g, 'Math.tan(').replace(/ln\(/g, 'Math.log(').replace(/\^/g, '**');
        if (!/^[\d+\-*/().\sMathPIEsqrtincoalg*]*$/.test(js)) return ''; const r = Function('"use strict";return (' + js + ')')(); return Number.isFinite(r) ? String(Math.round(r * 1e8) / 1e8) : ''; } catch (e) { return ''; } };
      const paint = () => { de.textContent = ex.replace(/\*/g, '×').replace(/\//g, '÷').replace(/-/g, '−') || ' '; dr.textContent = ex ? (ev(ex) ? '= ' + ev(ex).replace('-', '−') : '') : '0'; };
      el.querySelectorAll('[data-in]').forEach((b) => b.addEventListener('click', () => { const k = b.dataset.in; EM.feedback('tap');
        if (k === 'del') ex = ex.slice(0, -1); else if (k === 'AC') ex = ''; else if (k === '=') { const r = ev(ex); if (r) { el.querySelector('.tape').insertAdjacentHTML('beforeend', `<li><span>${de.textContent}</span><b>${r}</b></li>`); ex = r; } } else ex += k; paint(); }));
      paint(); } });

  /* ---------- exercise ladder ---------- */
  const LADDER = [['bulb', 'اكتشاف', 'Discovery', 'جرّب أولًا، بلا علامات', 'Try first, no marks', 0, 'try'], ['check', 'سؤال سهل', 'Easy check', 'خطوة واحدة بثقة', 'One confident step', 2, 'fade'],
    ['learn', 'اختيار من متعدد', 'Multiple choice', 'المشتّتات أخطاء شائعة حقيقية', 'Distractors are real misconceptions', 3, 'choice'], ['pencil', 'إدخال وإكمال', 'Fill-in', 'لوحة رياضية، وتكافؤ لا تطابق حرفي', 'Math keypad; equivalence, not string match', 4, 'input'],
    ['swap', 'سحب وترتيب', 'Drag & order', 'تصنيف، ترتيب خطوات، توصيل', 'Sort, order steps, match', 5, 'drag'], ['graph', 'تحريك الأشكال والرسوم', 'Manipulate', 'منزلقات، مماس، إنشاء هندسي', 'Sliders, tangents, constructions', 1, 'concept'],
    ['bolt', 'مسألة مركّبة', 'Composite problem', 'أجزاء متتابعة بسلّم علامات', 'Linked parts with a mark scheme', -1, 'multi'], ['flag', 'امتحان كامل', 'Full exam', 'مؤقت حقيقي وتقرير «أين خسرت العلامات»', 'Real timer and a “where you lost marks” report', -1, 'exam']];
  EM.screen('exercises', { title: 'سلّم التمارين', group: 'exercises',
    render: () => `${ui.status()}${ui.top({ title: t('سلّم التمارين', 'Exercise ladder'), sub: t('كل وحدة تصعد هذا السلّم', 'Every unit climbs this ladder') })}<div class="body">
      <ol class="ladder">${LADDER.map(([ic, a, e, d1, d2, at], i) => `<li class="card ld"><span class="ld-n num">${i + 1}</span><span class="oc-ic">${icon(ic, 20)}</span><span class="grow"><b class="b1">${t(a, e)}</b><br><span class="cap muted">${t(d1, d2)}</span></span>
        ${at >= 0 ? `<button class="chip" data-go="lesson" data-params='{"at":${at}}'>${t('جرّب', 'Try')}</button>` : `<button class="chip" data-go="${i === 6 ? 'composite' : 'mock-exam'}">${t('جرّب', 'Try')}</button>`}</li>`).join('')}</ol>
      ${btn(t('كل أنواع التفاعل وحالاتها (16 × 7)', 'All interaction types and states (16 × 7)'), { kind: 'quiet', block: true, icon: 'learn', attrs: 'data-go="ex-catalogue"' })}<p class="cap muted">${t('الصعوبة تتكيف داخل كل درجة (هدف نجاح ≈ 80%)، والطالب لا يقفز أكثر من درجة في المحطة الواحدة.', 'Difficulty adapts inside each rung (≈ 80% success target); a student never jumps more than one level per station.')}</p></div>` });

  const css = document.createElement('style');
  css.textContent = `
  .tools{display:grid;grid-template-columns:1fr 1fr;gap:10px}.tl{display:flex;flex-direction:column;align-items:flex-start;gap:8px;text-align:start;min-height:140px}.tl.wide{grid-column:span 2;min-height:110px}body.fs-large .tools{grid-template-columns:1fr}body.fs-large .tl.wide{grid-column:auto}
  .sv-in{margin-bottom:10px}.sv-eq{font-size:26px;text-align:center;padding:10px 0}.sv-steps{list-style:none;padding:0;display:flex;flex-direction:column;gap:10px}
  .sv-st .sv-n{width:26px;height:26px;border-radius:50%;display:grid;place-items:center;background:var(--pri);color:var(--on-pri);font-style:normal;font-size:13px;flex:none;align-self:flex-start;margin-top:4px}
  .sv-show{font-size:22px;margin-bottom:4px}.sv-res{margin-top:8px;padding-top:8px;border-top:1px dashed var(--line);font-size:22px;display:flex;align-items:center;gap:8px;color:var(--pri)}
  .mv{display:inline-block;color:var(--red);font-weight:700}.sv-ask{box-shadow:inset 0 0 0 2px var(--pri) !important}.sv-c{min-height:52px;font-size:calc(var(--fs)*15px)}.sv-fb{margin-top:8px;min-height:20px}
  .sv-done{display:flex;gap:10px;align-items:center;color:var(--ok);font-weight:600}
  .gl{display:flex;flex-direction:column;gap:8px}.gl-svg{width:100%;display:block;touch-action:none}.gl-ex{padding:10px 14px !important}.gl-f{font-size:20px}.dot{width:12px;height:12px;border-radius:50%;display:inline-block}
  .sl-play{min-height:36px;padding:0 10px}.gl .sl{grid-template-columns:32px 1fr 44px 48px}.gl-tbl table{width:100%;border-collapse:collapse;text-align:center;font-family:Inter}.gl-tbl td,.gl-tbl th{border:1px solid var(--line);padding:6px}
  .calc{display:flex;flex-direction:column;gap:8px}.tape{list-style:none;padding:0;margin:0;display:flex;flex-direction:column;gap:4px;color:var(--ink-2);font-family:Inter}.tape li{display:flex;justify-content:space-between}.tape b{color:var(--ink)}
  .cdisp{text-align:right;padding:14px !important}.cexpr{font:500 24px Inter;min-height:32px;word-break:break-all}.cres{font:700 30px Inter;color:var(--pri);min-height:40px}
  .sci{display:grid;grid-template-columns:repeat(6,1fr);gap:6px}.sci .kp-k{min-height:42px;font-size:15px}.calc .kp{padding:0}.eqk{background:var(--pri) !important;color:var(--on-pri) !important}
  .ladder{list-style:none;padding:0;display:flex;flex-direction:column;gap:8px;position:relative}.ld{display:flex;align-items:center;gap:10px}.ld-n{font-weight:700;color:var(--ink-2);width:18px}`;
  document.head.appendChild(css);
})();
