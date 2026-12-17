/* EN.MATH L3 · lesson player (SCR-PLY-01..10) and the exercise-type gallery (PLY-04 × 18 types).
   Station loop (EDU §4): try first → concept → faded example → practice → fix round → summary.
   Rules: hints unlock after the first attempt; 1st wrong explains what the answer means; 2nd wrong reveals and queues a twin;
   a right value in the wrong form is shown in the hint colour; invalid input never costs an attempt. */
(function () {
  const { t, T, ui, ic, M, MB, n, pct } = EM;
  const A = (ar, en) => ({ ar, en });

  EM.css(`
  .pl-body { padding-bottom: 140px; }
  .pl-cmp { position:absolute; inset-inline-end: var(--gutter); top: calc(var(--inset-top) + 64px); width:52px; z-index:2; pointer-events:none; }
  .pl-foot { display:flex; gap:var(--s2); align-items:center; }
  .pl-foot .btn-hint { width:56px; height:56px; border-radius:50%; display:grid; place-items:center; background:var(--hint-cont); color:var(--on-hint-cont); flex:none; position:relative; }
  .pl-foot .btn-hint[disabled] { background:var(--surface-2); color:var(--ink-3); }
  .pl-foot .btn-hint .badge { position:absolute; top:-2px; inset-inline-end:-2px; background:var(--hint); }
  .pl-kp[hidden] { display:none; }
  .kp-bar { display:flex; align-items:center; gap: var(--s3); padding: 8px var(--gutter); background: var(--surface-2); border-top:1px solid var(--line); }
  .kp-bar .btn-hint { width:44px !important; height:44px !important; }
  .pl-kp .kp { border-top:0; }
  .fb.form { background: var(--hint-cont); color: var(--on-hint-cont); }
  .fb.form .mark { background: var(--hint); color: var(--surface); }
  .fb.form .btn-ton { background: var(--hint); color: var(--surface); }
  .fb .cmp { flex:none; }
  .fb .why-tog { font-weight:600; text-decoration: underline; text-underline-offset: 3px; min-height: 40px; color: inherit; }
  .inl { margin-top: var(--s3); }
  .reveal { animation: fade-up var(--d-lg) var(--e-dec) both; }
  .two-bars { display:flex; flex-direction:column; gap:10px; direction:ltr; }
  .two-bars .fb2 { display:flex; height:30px; border-radius:8px; overflow:hidden; border:1.5px solid var(--ink-3); }
  .two-bars .fb2 i { flex:1; border-inline-end:1px solid var(--ink-3); }
  .two-bars .fb2 i:last-child { border:0; } .two-bars .fb2 i.on { background: var(--pri); }
  .two-bars .row { gap:var(--s3); } .two-bars .m { width:44px; justify-content:center; }
  .concept-card { background: var(--surface); border:1px solid var(--line); border-radius: var(--r-lg); padding: var(--s5); }
  .rule { border-inline-start: 3px solid var(--pri); padding: var(--s2) var(--s4); background: var(--pri-soft); border-radius: 0 var(--r-sm) var(--r-sm) 0; font-size: var(--t-body-s); line-height:1.65; }
  [dir=rtl] .rule { border-radius: var(--r-sm) 0 0 var(--r-sm); }
  .vals { display:grid; grid-template-columns: repeat(4, 1fr); text-align:center; border:1px solid var(--line); border-radius: var(--r-sm); overflow:hidden; direction:ltr; }
  .vals div { padding: 8px 4px; border-inline-end:1px solid var(--line); font: 500 .9rem var(--f-latin); font-variant-numeric: tabular-nums; }
  .vals div:last-child { border:0; } .vals .h { background: var(--surface-2); font-family: var(--f-math); font-style: italic; }
  .ex-steps .step .t-body-s { color: var(--ink-2); }
  [dir=rtl] .ex-steps .mb { justify-content: flex-end; }
  .opts.g3 { display:grid; grid-template-columns: repeat(3, 1fr); }
  .sum-medal { position:relative; width:136px; height:136px; display:grid; place-items:center; animation: pop var(--d-xl) var(--e-spring) both; }
  .sum-medal svg.oct { position:absolute; inset:0; width:100%; height:100%; }
  .mchg { display:flex; align-items:center; gap: var(--s2); }
  .kind-pill { display:inline-flex; gap:6px; align-items:center; font-size: var(--t-micro); font-weight:600; color: var(--ink-3); }
  `);

  /* ═══════════ lessons (content per stage) ═══════════ */
  const LESSONS = {
    g9: {
      title: A('اختزال الكسر', 'Reducing a fraction'),
      steps: [
        { type: 'try', text: A('قبل أي شرح: أيهما أكبر؟', 'Before any explanation: which is bigger?'), opts: [{ m: '\\frac{6}{8}' }, { m: '\\frac{3}{4}' }, { t: A('متساويان', 'They are equal'), ok: true }],
          fact: A('هما متساويان. 6/8 هو 3/4 نفسه مكتوبًا بأجزاء أصغر. الانتقال من 6/8 إلى 3/4 يسمى <b>اختزال الكسر</b>.', 'They are equal. 6/8 is 3/4 written with smaller parts. Going from 6/8 to 3/4 is called <b>reducing</b>.'), fig: 'bars' },
        { type: 'concept' },
        { type: 'example' },
        { q: 'choice' }, { q: 'input' }, { q: 'match' }, { q: 'fraction' },
      ],
    },
    bac: {
      title: A('إزالة عدم التعيين 0/0', 'Removing 0/0'),
      steps: [
        { type: 'try', text: A('عوّض x = 2 مباشرة. ماذا تحصل؟', 'Substitute x = 2 directly. What do you get?'), math: '\\frac{x^{2}-4}{x-2}', opts: [{ m: '0' }, { m: '4' }, { m: '\\frac{0}{0}', ok: true }],
          fact: A('التعويض يعطي 0/0، وهي ليست عددًا بل <b>حالة عدم تعيين</b>. ومع ذلك، القيم القريبة من 2 تقترب من 4:', 'Substitution gives 0/0, not a number but an <b>indeterminate form</b>. Yet values near 2 approach 4:'), fig: 'vals' },
        { type: 'concept' },
        { type: 'example' },
        { q: 'input' }, { q: 'choice' }, { q: 'finderr' }, { q: 'steps' },
      ],
    },
  };

  /* ═══════════ player engine ═══════════ */
  function playerRender(o) {
    return `<div class="player-top">${ui.ibtn('close', { act: 'exit', label: t('خروج', 'Exit') })}<div class="seg" data-seg></div><span class="combo" data-combo></span></div>
      <div class="scr-body pl-body"><div data-stage></div></div>
      <div class="scr-foot" data-foot><div class="pl-foot"><button class="btn-hint" data-hint disabled aria-label="${t('تلميح · يُفتح بعد أول محاولة', 'Hint · unlocks after your first try')}">${ic('bulb')}</button><button class="btn btn-pri lg grow" data-main disabled>${t('تحقّق', 'Check')}</button></div></div>
      <div class="pl-kp" data-kpbox hidden></div>`;
  }
  /** steps: [{type:'try'|'concept'|'example'} | {q: itemKey | item}] */
  function playerMount(root, steps, o = {}) {
    const stage = EM.st.stage;
    const S = { i: 0, res: [], combo: 0, att: 0, hints: 0, locked: false, queue: [], first: 0, xp: 0 };
    const segs = steps.map(() => 'todo');
    const $ = (s) => root.querySelector(s);
    const stageEl = $('[data-stage]'), main = $('[data-main]'), hintB = $('[data-hint]'), foot = $('[data-foot]'), kpbox = $('[data-kpbox]');
    let api = null, cur = null, item = null;
    const paintSeg = () => { $('[data-seg]').innerHTML = steps.map((_, k) => `<i class="${k < S.i ? (segs[k] === 'fix' ? 'fix' : 'done') : k === S.i ? 'now' : ''}"></i>`).join(''); const cb = $('[data-combo]'); cb.innerHTML = !EM.isBac() && S.combo >= 2 ? `${ic('flame', 's16')}${S.combo}` : ''; };
    const setMain = (label, on = true, kind = 'pri') => { main.textContent = label; main.disabled = !on; main.className = `btn btn-${kind} lg grow`; };
    const closeFb = () => root.querySelectorAll('.fb').forEach((f) => f.remove());
    const showKp = (on) => { kpbox.hidden = !on; foot.hidden = on; const bar = kpbox.querySelector('.kp-bar'); if (on && bar) bar.prepend(hintB); else foot.querySelector('.pl-foot').prepend(hintB); };

    function next() {
      closeFb(); S.att = 0; S.hints = 0; S.locked = false;
      if (S.i >= steps.length) return finish();
      cur = steps[S.i]; paintSeg();
      hintB.disabled = true; hintB.innerHTML = ic('bulb');
      stageEl.innerHTML = ''; stageEl.scrollIntoView && root.querySelector('.scr-body').scrollTo(0, 0);
      if (cur.type === 'try') return drawTry();
      if (cur.type === 'concept') return drawConcept();
      if (cur.type === 'example') return drawExample();
      drawQ();
    }
    function finish() {
      if (o.onDone) return o.onDone(S);
      EM.go('station-summary', { correct: S.res.filter((r) => r === 'ok').length, total: S.res.length, first: S.first, xp: 10 + S.first * 5, fixed: S.queue.length }, { replace: true, anim: 'up' });
    }

    /* — try first (no marks) — */
    function drawTry() {
      showKp(false); hintB.style.display = 'none';
      stageEl.innerHTML = `<div class="q-area stagger"><span class="kind-pill">${ic('spark', 's16')}${t('جرّب أولًا · بلا علامات', 'Try first · no marks')}</span><p class="q-text mt2">${T(cur.text)}</p>${cur.math ? `<div class="q-math">${MB(cur.math)}</div>` : ''}<div class="opts mt4">${cur.opts.map((x, k) => `<button class="opt center" data-tr="${k}">${x.m ? M(x.m) : `<b>${T(x.t)}</b>`}</button>`).join('')}</div><div data-rev></div></div>`;
      setMain(t('اختر إجابة', 'Pick an answer'), false);
      stageEl.querySelectorAll('[data-tr]').forEach((b) => (b.onclick = () => {
        if (S.locked) return; S.locked = true;
        stageEl.querySelectorAll('[data-tr]').forEach((x, k) => { x.disabled = true; if (cur.opts[k].ok) x.classList.add('ok'); else if (x === b) x.setAttribute('aria-pressed', 'true'); });
        const fig = cur.fig === 'bars' ? `<div class="two-bars mt3"><div class="row">${M('\\frac{6}{8}')}<div class="fb2 grow">${Array.from({ length: 8 }, (_, k) => `<i class="${k < 6 ? 'on' : ''}"></i>`).join('')}</div></div><div class="row">${M('\\frac{3}{4}')}<div class="fb2 grow">${Array.from({ length: 4 }, (_, k) => `<i class="${k < 3 ? 'on' : ''}"></i>`).join('')}</div></div></div>`
          : `<div class="vals mt3"><div class="h">x</div><div>1.99</div><div>2.01</div><div>2.1</div><div class="h">f(x)</div><div>3.99</div><div>4.01</div><div>4.1</div></div>`;
        stageEl.querySelector('[data-rev]').innerHTML = `<div class="card mt4 reveal"><p class="t-body-s" style="line-height:1.7">${T(cur.fact)}</p>${fig}</div>`;
        setMain(t('تابع', 'Continue'));
      }));
      main.onclick = () => { hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — interactive concept — */
    function drawConcept() {
      showKp(false); hintB.style.display = 'none';
      if (stage === 'g9') {
        let num = 12, den = 18;
        const draw = () => {
          stageEl.innerHTML = `<div class="q-area"><span class="kind-pill">${ic('book', 's16')}${t('الفكرة', 'The idea')}</span><h2 class="t-h2 mt2">${t('نقسم البسط والمقام على العدد نفسه', 'Divide top and bottom by the same number')}</h2>
            <div class="concept-card mt4"><div class="mb l">${M(`\\frac{${num}}{${den}}`)}</div><div class="two-bars"><div class="fb2" style="height:40px">${Array.from({ length: den }, (_, k) => `<i class="${k < num ? 'on' : ''}"></i>`).join('')}</div></div>
            <div class="toks mt4">${[2, 3, 6].map((d) => `<button class="tok" data-dv="${d}" ${num % d || den % d ? 'disabled style="opacity:.35"' : ''}>${M(`\\div ${d}`)}</button>`).join('')}<button class="tok" data-dv="0">${ic('refresh', 's18')}</button></div>
            <p class="t-micro c3 mt2" style="text-align:center">${num === 2 ? t('لا قاسم مشترك بين 2 و3 غير 1: الكسر مختزل.', '2 and 3 share no factor but 1: the fraction is reduced.') : t('اضغط عملية: تُطبَّق على البسط والمقام معًا.', 'Tap an operation: it applies to top and bottom together.')}</p></div>
            <div class="rule mt4">${t('الشريط لا يتغير، فقط عدد الأجزاء. القسمة على <b>القاسم المشترك الأكبر</b> تعطي الكسر المختزل في خطوة واحدة.', 'The bar never changes, only the number of parts. Dividing by the <b>greatest common divisor</b> reduces in one step.')}</div>
            <div class="mb mt2">${M('\\frac{a}{b}=\\frac{a\\div d}{b\\div d}')}</div></div>`;
          stageEl.querySelectorAll('[data-dv]').forEach((b) => (b.onclick = () => { const d = +b.dataset.dv; if (!d) { num = 12; den = 18; } else { num /= d; den /= d; } draw(); }));
        };
        draw();
      } else {
        let x = 3;
        const draw = () => {
          const fx = (x * x - 4) / (x - 2);
          stageEl.innerHTML = `<div class="q-area"><span class="kind-pill">${ic('book', 's16')}${t('الفكرة', 'The idea')}</span><h2 class="t-h2 mt2">${t('حلّل، اختصر، ثم عوّض', 'Factor, cancel, then substitute')}</h2>
            <div class="graph-wrap mt4">${EMM.plot({ xmin: -1, xmax: 4, ymin: -1, ymax: 6, w: 320, h: 220, fns: [{ f: (z) => z + 2 }], points: [{ x: 2, y: 4, open: true, label: '(2, 4)' }, { x, y: fx, cls: 'acc', r: 5 }], lines: [{ x1: x, y1: 0, x2: x, y2: fx }], alt: 'graph of (x²−4)/(x−2), a line with a hole at (2, 4)' })}</div>
            <div class="sl mt3"><label>x</label><input class="range" type="range" min="1" max="3" step="0.01" value="${x}" data-x style="--v:${((x - 1) / 2) * 100}%" aria-label="x"><span class="v">${x.toFixed(2)}</span></div>
            <div class="mb s">${M(`f(${x.toFixed(2)})=${x === 2 ? '\\text{?}' : fx.toFixed(2)}`)}</div>
            <div class="rule mt3">${t('المنحنى مستقيم فيه ثقب عند x = 2. التابع غير معرّف هناك، لكن نهايته موجودة وتساوي 4.', 'The curve is a line with a hole at x = 2. The function is undefined there, yet its limit exists: 4.')}</div>
            <div class="mb mt2">${M('\\frac{x^{2}-4}{x-2}=\\frac{(x-2)(x+2)}{x-2}=x+2')}</div></div>`;
          const r = stageEl.querySelector('[data-x]'); r.oninput = () => { x = +r.value; if (Math.abs(x - 2) < 0.005) x = 2.001; draw(); stageEl.querySelector('[data-x]').focus(); };
        };
        draw();
      }
      setMain(t('فهمت، تابع', 'Got it, continue'));
      main.onclick = () => { hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — faded worked example: the last step is yours — */
    function drawExample() {
      showKp(false); hintB.style.display = 'none';
      const E = stage === 'g9'
        ? { q: '\\frac{30}{45}', steps: [[A('حلّل العددين', 'Factor both numbers'), '30=2\\times 3\\times 5,\\quad 45=3\\times 3\\times 5'], [A('القاسم المشترك الأكبر', 'Greatest common divisor'), '3\\times 5=15'], [A('اقسم البسط والمقام على 15', 'Divide top and bottom by 15'), '\\frac{30\\div 15}{45\\div 15}=\\,?']], opts: [{ m: '\\frac{2}{3}', ok: true }, { m: '\\frac{6}{9}' }, { m: '\\frac{3}{2}' }] }
        : { q: '\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', steps: [[A('التعويض يعطي', 'Substitution gives'), '\\frac{0}{0}\\ \\text{(عدم تعيين)}'], [A('حلّل البسط', 'Factor the numerator'), '\\frac{(x-3)(x+3)}{x-3}'], [A('اختصر ثم عوّض', 'Cancel, then substitute'), '\\lim_{x\\to 3}(x+3)=\\,?']], opts: [{ m: '6', ok: true }, { m: '0' }, { m: '9' }] };
      let shown = 1;
      const draw = () => {
        stageEl.innerHTML = `<div class="q-area"><span class="kind-pill">${ic('steps', 's16')}${t('مثال محلول · أكمل الخطوة الأخيرة', 'Worked example · finish the last step')}</span><div class="q-math">${MB(E.q)}</div>
          <div class="steps-tl ex-steps">${E.steps.slice(0, shown).map((s, k) => `<div class="step done"><span class="n">${k + 1}</span><span class="t-body-s">${T(s[0])}</span>${MB(s[1]).replace('class="mb"', 'class="mb start"')}</div>`).join('')}</div>
          ${shown >= E.steps.length ? `<div class="opts g3 mt2">${E.opts.map((x, k) => `<button class="opt center" data-eo="${k}">${M(x.m)}</button>`).join('')}</div>` : ''}<div data-why></div></div>`;
        if (shown < E.steps.length) setMain(t('الخطوة التالية', 'Next step'));
        else {
          setMain(t('اختر الناتج', 'Pick the result'), false);
          stageEl.querySelectorAll('[data-eo]').forEach((b) => (b.onclick = () => {
            const okk = E.opts[+b.dataset.eo].ok; b.classList.add(okk ? 'ok' : 'bad');
            if (okk) { stageEl.querySelectorAll('[data-eo]').forEach((x) => (x.disabled = true)); stageEl.querySelector('[data-why]').innerHTML = `<div class="banner ok mt3 reveal">${ic('check', 's20')}<div>${t('صحيح. لاحظ: كل سطر مكافئ للذي قبله.', 'Right. Notice: every line is equivalent to the one before.')}</div></div>`; setMain(t('تابع إلى التدريب', 'On to practice')); }
            else EM.toast(t('راجع السطر الأخير: ما ناتج القسمة؟', 'Check the last line: what does it give?'), { icon: 'bulb' });
          }));
        }
      };
      draw();
      main.onclick = () => { if (shown < E.steps.length) { shown++; draw(); return; } hintB.style.display = ''; segs[S.i] = 'done'; S.i++; next(); };
    }
    /* — a question — */
    function drawQ(prevState) {
      item = typeof cur.q === 'string' ? EM.items[stage][cur.q] : cur.q;
      const H = EM.QT[item.type];
      const kindTxt = cur.twin ? t('سؤال توأم · جولة الإصلاح', 'Twin question · fix round') : T(item.kind);
      stageEl.innerHTML = `<div class="q-area"><span class="kind-pill">${ic(cur.twin ? 'wrench' : 'edit', 's16')}${kindTxt}</span><p class="q-text mt2">${T(item.text)}</p>${item.math ? `<div class="q-math">${MB(item.math)}</div>` : '<div class="mt4"></div>'}<div data-ans>${H.render(item)}</div><div data-hintbox></div><div data-inl></div></div>`;
      const ansEl = stageEl.querySelector('[data-ans]');
      api = { ready: (on) => { if (!S.locked) main.disabled = !on; }, locked: () => S.locked, check: () => doCheck(), kp: null };
      if (H.keypad) { foot.querySelector('.pl-foot').prepend(hintB); kpbox.innerHTML = `<div class="kp-bar"><span class="t-micro c3 grow">${t('التلميح يُفتح بعد أول محاولة', 'Hints unlock after your first try')}</span></div>` + ui.keypad({ tabs: item.tabs || ['123'] }); api.kp = kpbox.querySelector('[data-kpwrap]'); showKp(true); } else showKp(false);
      H.mount(ansEl, item, api);
      setMain(t('تحقّق', 'Check'), false);
      hintB.disabled = S.att < 1 && S.hints === 0;
      if (S.hints) drawHints();
      main.onclick = doCheck;
      paintSeg();
    }
    function drawHints() {
      const box = stageEl.querySelector('[data-hintbox]'); if (!box) return;
      box.innerHTML = `<div class="hint-card mt4"><div class="steps">${item.hints.map((_, k) => `<i class="${k < S.hints ? 'on' : ''}"></i>`).join('')}</div>${item.hints.slice(0, S.hints).map((h, k) => `<p${k ? ' class="mt2"' : ''}><b>${[t('إشارة', 'Nudge'), t('استراتيجية', 'Strategy'), t('خطوة محلولة', 'Worked step'), t('الحل الكامل', 'Full solution')][k]}:</b> ${T(h)}</p>`).join('')}${S.hints >= 4 ? `<p class="t-micro mt2">${t('هذه الإجابة لن تُحتسب، وسيأتيك سؤال توأم.', 'This answer will not count; a twin question will follow.')}</p>` : ''}</div>`;
      hintB.innerHTML = `${ic('bulb')}${S.hints < 4 ? `<span class="badge">${4 - S.hints}</span>` : ''}`;
      if (S.hints >= 4) hintB.disabled = true;
    }
    hintB.onclick = () => {
      if (!item || S.hints >= 4) return;
      const reveal = () => { S.hints++; drawHints(); if (EM.st.presence[stage] !== 'hidden') flashCmp('hint'); };
      if (S.hints === 3) EM.dialog({ icon: 'bulb', tone: 'hint', title: t('أظهر الحل الكامل؟', 'Show the full solution?'), body: t('بعده لن تُحتسب هذه الإجابة، وسيأتيك سؤال توأم في جولة الإصلاح. التلميحات لا تكلّف جواهر أبدًا.', 'After it this answer will not count, and a twin comes in the fix round. Hints never cost gems.'), actions: [{ label: t('سأحاول أولًا', 'I will try first') }, { label: t('أظهر الحل', 'Show solution'), kind: 'ton', act: reveal }] });
      else reveal();
    };
    function flashCmp(mood) {
      const old = root.querySelector('.pl-cmp'); old && old.remove();
      const c = document.createElement('div'); c.className = 'pl-cmp'; c.innerHTML = ui.cmp(mood, { size: 52 }); root.appendChild(c);
      setTimeout(() => c.remove(), 2400);
    }
    function doCheck() {
      if (S.locked || !item) return;
      const H = EM.QT[item.type]; const ansEl = stageEl.querySelector('[data-ans]');
      const v = H.value(ansEl, api); if (v == null) return;
      const res = H.check(item, v);
      const inl = stageEl.querySelector('[data-inl]'); inl.innerHTML = '';
      if (res.v === 'invalid') { inl.innerHTML = `<div class="banner hint inl">${ic('info', 's20')}<div>${T(res.why)}</div></div>`; return; }
      S.locked = true; main.disabled = true;
      const helped = S.hints >= 4;
      if (res.v === 'ok') {
        const first = S.att === 0 && !helped; if (first) { S.first++; S.combo++; } else S.combo = 0;
        S.res.push(helped ? 'help' : 'ok'); segs[S.i] = helped ? 'fix' : 'done';
        H.show(ansEl, item, v, res, false, api);
        if (helped) S.queue.push(cur);
        feedback('ok', res, first);
      } else if (res.v === 'form') {
        H.show(ansEl, item, v, res, false, api);
        feedback('form', res);
      } else {
        S.att++; S.combo = 0;
        const final = S.att >= 2;
        H.show(ansEl, item, v, res, final, api);
        if (final) { S.res.push('bad'); segs[S.i] = 'fix'; S.queue.push(cur); }
        feedback('bad', res, false, final);
      }
      paintSeg();
    }
    function feedback(kind, res, first, final) {
      closeFb(); showKp(false);
      const mood = kind === 'ok' ? 'correct' : kind === 'bad' ? 'wrong' : 'hint';
      const pres = EM.st.presence[stage];
      const title = kind === 'ok' ? (first ? [t('ممتاز، من أول مرة', 'Great, first try'), t('صحيح', 'Correct')][EM.isBac() ? 1 : 0] : t('صحيح', 'Correct')) : kind === 'form' ? t('القيمة صحيحة، بصيغة أخرى', 'Right value, another form') : final ? t('لنرَ الحل معًا', "Let's see it together") : t('ليس بعد', 'Not yet');
      const why = kind === 'ok' ? (res.why ? T(res.why) : '') : T(res.why) || T(item.whyBad);
      const okWhy = T(item.okWhy);
      const fb = document.createElement('div'); fb.className = `fb ${kind}`; fb.setAttribute('role', 'status'); fb.setAttribute('aria-live', 'polite');
      fb.innerHTML = `<div class="fb-h">${pres !== 'hidden' ? ui.cmp(mood, { size: 44 }) : `<span class="mark">${ic(kind === 'ok' ? 'check' : kind === 'form' ? 'info' : 'close', 's20')}</span>`}<h3>${title}</h3>${kind === 'ok' && first ? `<span class="xp">${ic('star', 's16')}${EM.sgn(5, ' XP')}</span>` : ''}</div>
        ${kind === 'ok' ? `${why ? `<p class="why">${why}</p>` : ''}${okWhy ? `<button class="why-tog mt2" data-whyt>${t('لماذا؟', 'Why?')}</button><p class="why" data-whyp hidden>${okWhy}</p>` : ''}` : `<p class="why">${kind === 'bad' && !final ? `${why}` : why}${final && okWhy ? `<br><b>${t('الصواب', 'Right')}:</b> ${okWhy}` : ''}</p>${final ? `<p class="t-micro mt2" style="opacity:.85">${t('سيعود هذا السؤال بصيغة جديدة في جولة الإصلاح.', 'This question returns as a new variant in the fix round.')}</p>` : ''}`}
        <div class="acts">${kind === 'ok' || final ? `<button class="btn ${kind === 'ok' ? 'btn-ok' : 'btn-bad'} lg" data-fbn>${t('تابع', 'Continue')}</button>` : `<button class="btn ${kind === 'form' ? 'btn-ton' : 'btn-bad'} lg" data-fbr>${t('حاول مجددًا', 'Try again')}</button>`}</div>`;
      root.appendChild(fb);
      fb.querySelector('[data-whyt]')?.addEventListener('click', (e) => { e.target.remove(); fb.querySelector('[data-whyp]').hidden = false; });
      fb.querySelector('[data-fbn]')?.addEventListener('click', () => { S.i++; if (S.i >= steps.length && S.queue.length && !o.noFix) { const tw = S.queue.splice(0).map((c) => Object.assign({}, c, { twin: true })); steps.push(...tw); segs.push(...tw.map(() => 'todo')); } next(); });
      fb.querySelector('[data-fbr]')?.addEventListener('click', () => { closeFb(); S.locked = false; drawQ(); hintB.disabled = false; });
      if (kind === 'ok' && first) EM.buzz(12);
      setTimeout(() => (fb.querySelector('[data-fbn]') || fb.querySelector('[data-fbr]'))?.focus({ preventScroll: true }), 60);
    }
    // gallery states: answer automatically to show correct / wrong / hint
    S.auto = (state) => {
      if (!item) return;
      if (state === 'hint') { S.att = 1; S.hints = 2; hintB.disabled = false; drawHints(); return; }
      const H = EM.QT[item.type]; const ansEl = stageEl.querySelector('[data-ans]');
      if (item.type === 'choice' || item.type === 'strategy') { const k = item.opts.findIndex((x) => (state === 'correct' ? x.ok : !x.ok && !x.form)); ansEl.querySelectorAll('.opt')[k].click(); doCheck(); return; }
      if (item.type === 'input') { api.mf.set(state === 'correct' ? (stage === 'g9' ? ['3', 'frac', '8'] : ['4']) : (stage === 'g9' ? ['3', '7', '5', 'frac', '1', '0', '0'] : ['0'])); doCheck(); return; }
      // generic: show the sheet with the item's text
      S.locked = true; feedback(state === 'correct' ? 'ok' : 'bad', { v: state === 'correct' ? 'ok' : 'bad', why: state === 'correct' ? null : item.whyBad || item.whyLine || item.whyTf }, state === 'correct', false);
    };
    root.__player = S;
    next();
    return S;
  }
  EM.player = { render: playerRender, mount: playerMount };
  const exitAct = () => EM.dialog({ icon: 'bookmark', title: t('تخرج من المحطة؟', 'Leave the station?'), body: t('تقدّمك محفوظ على الجهاز، وستكمل من السؤال نفسه.', 'Your progress is saved on this device; you will continue from the same question.'), actions: [{ label: t('اخرج', 'Leave'), act: () => EM.back() }, { label: t('تابع الدراسة', 'Keep studying'), kind: 'pri' }] });

  /* ═══════════ the station (lesson) ═══════════ */
  EM.reg({
    id: 'lesson', sec: 'player', ar: 'المحطة: الدرس', en: 'Station: lesson', modal: true, spec: 'SCR-PLY-01..08', cls: 'player',
    states: ['default', 'loading', 'error'],
    render(p, c) {
      if (c.state === 'loading') return `<div class="player-top">${ui.ibtn('close', { back: true })}<div class="seg"><i></i><i></i><i></i><i></i><i></i></div></div><div class="scr-body">${ui.skel('player')}</div>`;
      if (c.state === 'error') return ui.page({ close: true, title: '', body: ui.error({ title: t('تعذّر فتح المحطة', 'The station could not open'), body: t('محتوى هذه المحطة لم يُحمَّل كاملًا. تقدّمك السابق محفوظ.', 'This station\'s content did not load fully. Your earlier progress is safe.') }) });
      return playerRender();
    },
    mount(root, p, c) {
      if (c.state !== 'default') return;
      const L = LESSONS[EM.st.stage];
      playerMount(root, L.steps.map((s) => Object.assign({}, s)));
    },
    acts: { exit: exitAct },
  });

  /* ═══════════ exercise-type gallery: one screen per approved type ═══════════ */
  const TYPES = [
    ['choice', 'اختيار من متعدد', 'Multiple choice', 1], ['tf', 'صح أم خطأ مع السبب', 'True/false + reason', 1], ['input', 'إدخال رياضي', 'Math input', 1], ['blanks', 'أكمل الفراغ', 'Fill blanks', 1],
    ['order', 'رتّب الخطوات', 'Order steps', 1], ['match', 'طابق الأزواج', 'Match pairs', 1], ['finderr', 'اكتشف الخطأ', 'Find the error', 1], ['strategy', 'اختر الطريقة', 'Choose strategy', 1],
    ['categorize', 'صنّف', 'Categorize', 2], ['numline', 'مستقيم الأعداد', 'Number line', 2], ['plot', 'عيّن النقاط', 'Plot points', 2], ['graph', 'حرّك المنحنى', 'Manipulate graph', 2],
    ['fraction', 'نموذج الكسر', 'Fraction model', 2], ['balance', 'الميزان', 'Balance', 2], ['steps', 'ابنِ الحل', 'Step builder', 2], ['construct', 'إنشاء هندسي', 'Geometry construct', 3],
    ['table', 'جدول الإشارات', 'Sign table', 3], ['multi', 'مسألة متعددة الأجزاء', 'Multipart', 3],
  ];
  TYPES.forEach(([k, ar, en, wave], idx) => {
    EM.reg({
      id: 'ex-' + k, sec: 'ex', ar: `${idx + 1} · ${ar}`, en: `${idx + 1} · ${en}`, modal: true, cls: 'player', spec: `PLY-04 · type ${idx + 1} · wave ${wave}`,
      states: ['default', 'correct', 'wrong', 'hint'],
      render: () => playerRender(),
      mount(root, p, c) {
        const S = playerMount(root, [{ q: k }], { noFix: true, onDone: () => EM.back() });
        if (c.state !== 'default') setTimeout(() => S.auto(c.state), EM.st.static ? 0 : 60);
      },
      acts: { exit: () => EM.back() },
    });
  });
  EM.EXTYPES = TYPES;

  /* ═══════════ fix round ═══════════ */
  EM.reg({
    id: 'fix-round', sec: 'player', ar: 'جولة الإصلاح', en: 'Fix round', modal: true, cls: 'player', spec: 'SCR-PLY-07',
    states: ['default', 'empty'],
    render(p, c) {
      if (c.state === 'empty') return ui.page({ close: true, title: t('جولة الإصلاح', 'Fix round'), body: ui.empty({ mood: 'correct', title: t('لا أخطاء تنتظر الإصلاح', 'No mistakes waiting'), body: t('كل أخطائك أُصلحت بصيغ جديدة. محطة الإصلاح تظهر وحدها عندما تتجمع 5 أخطاء.', 'Every mistake was fixed on a new variant. A fix station appears on its own when 5 gather.'), btn: { label: t('عودة إلى المسار', 'Back to the path'), back: true } }) });
      if (p.go) return playerRender();
      const mis = EM.data.mistakes[EM.st.stage].filter((m) => !m.fixed);
      return ui.page({ close: true, title: '', body: `<div class="celebrate">${ui.cmp('think', { size: 100 })}<h1 class="t-h1">${t('جولة الإصلاح', 'Fix round')}</h1><p class="c2 t-body-s" style="max-width:30ch">${t(`${mis.length} أخطاء تعود بصيغ جديدة. الخطأ يُعدّ مُصلحًا عندما تحل صيغة جديدة منه، لا السؤال نفسه.`, `${mis.length} mistakes return as new variants. A mistake counts as fixed when you solve a new variant, not the same question.`)}</p></div>${ui.sec(t('ما سنصلحه', "What we'll fix"))}${ui.list(mis.map((m) => ui.li({ icon: 'wrench', tile: 'acc', title: T(m.skill), sub: `${t('إجابتك', 'You wrote')} ${M(m.mine)} · ${m.sure ? t('كنت متأكدًا', 'you were sure') : t('كنت تخمّن', 'you guessed')}`, chev: false })))}<p class="pad t-micro c3 mt3">${t('الأخطاء التي كنت متأكدًا منها تأتي أولًا، لأنها الأهم.', 'Mistakes you were sure about come first: they matter most.')}</p>`, foot: ui.btn(t('ابدأ الإصلاح', 'Start fixing'), { block: true, size: 'lg', go: 'fix-round', p: { go: 1 }, icon: 'play' }) });
    },
    mount(root, p, c) {
      if (!p.go || c.state !== 'default') return;
      const keys = EM.isBac() ? ['input', 'tf', 'table'] : ['tf', 'choice', 'blanks'];
      playerMount(root, keys.map((k) => ({ q: k, twin: true })), { noFix: true, onDone: (S) => EM.go('station-summary', { fix: 1, correct: S.res.filter((r) => r === 'ok').length, total: S.res.length, first: S.first, xp: 20 * S.res.filter((r) => r === 'ok').length }, { replace: true, anim: 'up' }) });
    },
    acts: { exit: exitAct },
  });

  /* ═══════════ station summary ═══════════ */
  EM.reg({
    id: 'station-summary', sec: 'player', ar: 'ملخص المحطة', en: 'Station summary', modal: true, spec: 'SCR-PLY-08',
    render(p) {
      const correct = p.correct ?? 4, total = p.total ?? 5, first = p.first ?? 3, xp = p.xp ?? 25, fix = p.fix;
      const great = correct / total >= 0.8;
      const head = great ? (fix ? t('أصلحت أخطاءك', 'Mistakes fixed') : t('أنهيت المحطة', 'Station complete')) : t('أنهيت المحطة، وبقي ما نراجعه', 'Station done, with a little to review');
      const medal = `<div class="sum-medal"><svg class="oct" viewBox="0 0 100 100"><path d="${ui.OCT}" fill="${great ? 'var(--pri)' : 'var(--surface-2)'}"/><g fill="none" stroke="${great ? 'var(--on-pri)' : 'var(--line-2)'}" stroke-width="1.2" opacity=".35"><rect x="24" y="24" width="52" height="52" rx="5"/><rect x="24" y="24" width="52" height="52" rx="5" transform="rotate(45 50 50)"/></g></svg><span style="position:relative;color:${great ? 'var(--on-pri)' : 'var(--ink-2)'}">${ic(great ? 'check' : 'refresh', 's32')}</span></div>`;
      const s = EM.isBac() ? EM.findStation('b5') : EM.findStation('g7');
      return `<div class="scr-body" style="padding-top:calc(var(--inset-top) + 16px)"><div class="celebrate">${medal}<h1 class="t-h1">${head}</h1><p class="c2 t-body-s">${T(s)}</p>
        ${ui.stat3([{ v: `${correct}/${total}`, l: t('صحيحة', 'correct'), icon: 'check', cls: 'cok' }, { v: String(first), l: t('من أول مرة', 'first try'), icon: 'bolt', cls: 'cacc' }, { v: EM.sgn(xp), l: 'XP', icon: 'star', cls: 'cgold' }])}</div>
        <div class="pad col gap3">
          <div class="card row"><span class="itile gem">${ic('gem')}</span><div class="grow"><b class="t-label">${EM.sgn(10)} ${t('جواهر', 'gems')}</b><p class="t-micro c2">${t('المجموع اليوم 30 من 40 (الحد اليومي)', 'Today 30 of 40 (daily cap)')}</p></div></div>
          <div class="card row"><div class="mchg">${ui.mg(2, 32)}<span class="c3" style="display:inline-grid;${EM.st.lang === 'ar' ? '' : 'transform:scaleX(-1)'}">${ic('arrow', 's18 noflip')}</span>${ui.mg(3, 32)}</div><div class="grow"><b class="t-label">${t('ارتفع مستوى المهارة', 'Skill level up')}</b><p class="t-micro c2">${T(EM.MASTERY[2])} ${EM.st.lang === 'ar' ? '←' : '→'} ${T(EM.MASTERY[3])}</p></div></div>
          ${correct < total ? `<div class="card row"><span class="itile acc">${ic('refresh')}</span><div class="grow"><b class="t-label">${t('مهارة للمراجعة', 'A skill to review')}</b><p class="t-micro c2">${EM.isBac() ? t('اختصار العوامل لا الحدود', 'Cancel factors, not terms') : t('الكسر غير المختزل', 'Unreduced fractions')} · ${t('بعد 3 أيام', 'in 3 days')}</p></div></div>` : ''}
          ${EM.isBac() ? `<div class="card row"><span class="itile">${ic('trendup')}</span><div class="grow"><b class="t-label">${t('الجاهزية', 'Readiness')} ${EM.pct(38)} ${EM.st.lang === 'ar' ? '←' : '→'} ${EM.pct(40)}</b><p class="t-micro c2">${t('تقديرية', 'Estimated')}</p></div></div>` : ''}
        </div></div>
        <div class="scr-foot"><div class="col gap2">${ui.btn(t('تابع المسار', 'Continue the path'), { block: true, size: 'lg', act: 'done' })}${correct < total ? ui.btn(t('راجع أخطائي الآن', 'Review my mistakes now'), { kind: 'txt', block: true, go: 'mistakes' }) : ''}</div></div>`;
    },
    mount(root, p) { if ((p.correct ?? 4) / (p.total ?? 5) >= 0.8) setTimeout(() => ui.confetti(), 250); },
    acts: { done: () => EM.reset('home', {}, 'down') },
  });

  /* ═══════════ resume a session ═══════════ */
  EM.reg({
    id: 'lesson-resume', sec: 'player', ar: 'استئناف الجلسة', en: 'Resume session', overlay: true, base: 'home', spec: 'SCR-PLY-10',
    render() {
      const s = EM.isBac() ? EM.findStation('b5') : EM.findStation('g7');
      return `<div class="row">${ui.tile('CURRENT', s.kind, { size: 56 })}<div class="grow"><span class="overline">${t('لم تكتمل', 'Unfinished')}</span><h2>${T(s)}</h2></div></div>
        <p class="t-body-s c2 mt4">${t('توقفت عند السؤال 3 من 7 قبل ساعتين. إجاباتك السابقة محفوظة.', 'You stopped at question 3 of 7 two hours ago. Your earlier answers are saved.')}</p>
        <div class="mt3">${ui.bar(3 / 7)}</div>
        <div class="col gap2 mt6">${ui.btn(t('تابع من السؤال 3', 'Continue from question 3'), { go: 'lesson', p: { sid: s.id }, block: true, size: 'lg', icon: 'play' })}${ui.btn(t('ابدأ المحطة من جديد', 'Restart the station'), { kind: 'txt', block: true, go: 'lesson', p: { sid: s.id } })}</div>`;
    },
  });
  /* the exit confirmation as its own gallery entry */
  EM.reg({
    id: 'lesson-exit', sec: 'player', ar: 'الخروج من المحطة', en: 'Leave station', modal: true, cls: 'player', spec: 'SCR-PLY-09',
    render: () => playerRender(),
    mount(root) { playerMount(root, LESSONS[EM.st.stage].steps.map((s) => Object.assign({}, s))); setTimeout(exitAct, EM.st.static ? 0 : 200); },
    acts: { exit: exitAct },
  });
})();
