/* Round 2 · exercise engine: interaction types of waves 1–2 (EDUCATIONAL_STRATEGY §6.1 types 1–12 and 14–16) plus geometry
   manipulation (type 13, wave 3, asked for by the owner), each in every review state:
     empty · entered · correct · wrong (with "what your answer means") · hint · unwanted form (policy §6.3) · accessible alternative.
   One contract per type: { n, id, wave, stage, ar, en, q(), ui(a, o), wire(root, A), check(a) -> {r:'ok'|'bad'|'form'|'na', fb},
   pre:{entered, correct, wrong, form}, hints[], answer(), why() }. Answers are plain data, so any state can be drawn from a preset.
   Equivalence here is a prototype stand-in (numeric sampling + explicit forms); production checking is E03 :core:math. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const v = M.v; const F = (a, b) => M.m(M.frac(a, b));
  const gcd = (a, b) => (b ? gcd(b, a % b) : Math.abs(a));
  const STATES = [['empty', 'فارغ', 'Empty'], ['entered', 'مُدخل', 'Entered'], ['correct', 'صواب', 'Correct'], ['wrong', 'خطأ + تفسير', 'Wrong + why'], ['hint', 'تلميح', 'Hint'], ['form', 'شكل غير مطلوب', 'Unwanted form'], ['alt', 'بديل الوصول', 'Accessible alt']];
  const AR_D = '٠١٢٣٤٥٦٧٨٩';
  const dg = (s) => (EM.state.digits === 'arabic' ? String(s).replace(/\d/g, (d) => AR_D[d]) : String(s)); /* display only: storage and checking stay 0–9 (D-007) */

  /* ---------- linear maths → HTML (fractions, powers, roots, |x|) ---------- */
  function pp(s) {
    if (!s) return ''; let i = 0; const OPS = { '+': '+', '-': '−', '−': '−', '*': '×', '×': '×', '÷': '÷', '=': '=', '≤': '≤', '≥': '≥', '≠': '≠', ',': ',' };
    const atom = () => {
      const c = s[i];
      if (c === undefined) return { h: '<span class="ph">□</span>' };
      if (c === '(') { i++; const inner = seq(')'); if (s[i] === ')') i++; return { h: `(${inner})`, inner }; }
      if (c === '|') { i++; const inner = seq('|'); if (s[i] === '|') i++; return { h: `|${inner}|` }; }
      if (c === '√') { i++; const a = atom(); return { h: `<span class="sqrt">√<span>${a.inner !== undefined ? a.inner : a.h}</span></span>` }; }
      if (OPS[c]) { i++; return { h: `<span class="op">${OPS[c]}</span>`, op: true }; }
      const m = s.slice(i).match(/^(sin|cos|tan|ln|lim|\d+(\.\d*)?|[a-zA-Zπ∞]|.)/); i += m[0].length;
      const w = m[0]; return { h: /^[a-z]$/.test(w) ? `<i>${w}</i>` : /^\d/.test(w) ? dg(w) : w === 'ln' || w === 'sin' || w === 'cos' || w === 'tan' || w === 'lim' ? `${w} ` : w };
    };
    const seq = (stop) => { let out = '';
      while (i < s.length && s[i] !== stop) { let a = atom(); if (a.op) { out += a.h; continue; }
        while (s[i] === '^') { i++; const e = atom(); a = { h: `${a.h}<sup>${e.inner !== undefined ? e.inner : e.h}</sup>` }; }
        if (s[i] === '/') { i++; let b = atom(); while (s[i] === '^') { i++; const e = atom(); b = { h: `${b.h}<sup>${e.inner !== undefined ? e.inner : e.h}</sup>` }; } a = { h: M.frac(a.inner !== undefined ? a.inner : a.h, b.inner !== undefined ? b.inner : b.h) }; }
        out += a.h; }
      return out; };
    return seq(null);
  }
  /* numeric value of a linear expression at x (NaN if it can't be read) */
  function ev(s, x = 0.7) {
    try { let j = s.replace(/−/g, '-').replace(/×/g, '*').replace(/÷/g, '/').replace(/π/g, '(π)');
      j = j.replace(/(\d|\)|x)(?=[x(√π]|ln)/g, '$1*').replace(/(\d|\))(?=x)/g, '$1*');
      j = j.replace(/√(\d+(\.\d+)?|x)/g, 'Math.sqrt($1)').replace(/√\(/g, 'Math.sqrt(').replace(/\^/g, '**').replace(/\(π\)/g, '(Math.PI)').replace(/ln\(/g, 'Math.log(');
      if (!/^[\d+\-*/().x\sMathsqrtPIlog,]*$/.test(j)) return NaN; const f = Function('x', '"use strict";return (' + j + ')'); const r = f(x); return typeof r === 'number' ? r : NaN; } catch (e) { return NaN; } }
  const same = (a, b) => [0.7, 1.9, -1.3, 3.1].every((x) => { const p = ev(a, x), q = ev(b, x); return Number.isFinite(p) && Number.isFinite(q) && Math.abs(p - q) < 1e-9 * Math.max(1, Math.abs(q)); });
  EM.math = { pp, ev, same, dg };

  /* ---------- keypad with template tabs (shared; tools reuse it) ---------- */
  const TABS = {
    num: ['123', '123', ['7', '8', '9', '÷', '4', '5', '6', '×', '1', '2', '3', '−', '0', '.', '=', '+']],
    var: ['x y', 'x y', ['x', 'y', 'a', 'b', '(', ')', '^2', '^', ',', '=', '<', '>']],
    tpl: ['▭⁄▭ √', '▭⁄▭ √', ['/', '√(', '^', '|', '^2', '^3', '(', ')']],
    fn: ['f(x)', 'f(x)', ['ln(', 'e^', 'sin(', 'cos(', 'π', '∞', '(', ')']],
    rel: ['≤ ≥', '≤ ≥', ['≤', '≥', '≠', '<', '>', '=', '∈', '∪']] };
  const KLAB = { '/': '<span class="kt-fr"><i></i><b></b><i></i></span>', '√(': '√▭', '^': 'x<sup>▭</sup>', '^2': 'x<sup>2</sup>', '^3': 'x<sup>3</sup>', '|': '|▭|', 'e^': 'e<sup>▭</sup>', 'ln(': 'ln', 'sin(': 'sin', 'cos(': 'cos' };
  const KAR = { '/': ['كسر', 'Fraction'], '√(': ['جذر', 'Square root'], '^': ['قوة', 'Power'], '|': ['قيمة مطلقة', 'Absolute value'], '−': ['ناقص', 'Minus'], '÷': ['قسمة', 'Divide'], '×': ['ضرب', 'Times'] };
  function kp2(o = {}) {
    const tabs = o.tabs || (EM.state.stage === 'bac' ? ['num', 'var', 'tpl', 'fn'] : ['num', 'var', 'tpl', 'rel']); const on = o.tab || tabs[0];
    return `<div class="kp2" data-tab="${on}"><div class="kp2-tabs" role="tablist" dir="ltr">${tabs.map((k) => `<button role="tab" class="kp2-t ${k === on ? 'on' : ''}" data-tab="${k}" aria-selected="${k === on}">${TABS[k][EM.state.lang === 'en' ? 1 : 0]}</button>`).join('')}
      <button class="kp2-t dig" data-digits aria-label="${t('شكل الأرقام', 'Digit style')}">${EM.state.digits === 'arabic' ? '٣ ← 3' : '3 ← ٣'}</button></div>
      <div class="kp2-keys" dir="ltr">${TABS[on][2].map((k) => `<button class="kp-k ${/^\d$/.test(k) ? '' : 'fn'}" data-k="${k}" aria-label="${KAR[k] ? t(...KAR[k]) : k}">${KLAB[k] || (/^\d$/.test(k) ? dg(k) : k)}</button>`).join('')}
      <button class="kp-k fn" data-k="del" aria-label="${t('حذف', 'Delete')}"><span dir="ltr" aria-hidden="true" style="font:600 22px Inter">⌫</span></button>${o.slots > 1 ? `<button class="kp-k fn" data-k="next" aria-label="${t('الخانة التالية', 'Next box')}">⇥</button>` : ''}</div></div>`;
  }
  function bindKp2(host, o) { /* o.onKey(k) */
    const draw = (tab) => { host.innerHTML = kp2(Object.assign({}, o, { tab })); wire(); };
    const wire = () => { host.querySelectorAll('.kp2-t[data-tab]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); draw(b.dataset.tab); }));
      host.querySelector('[data-digits]').addEventListener('click', () => { EM.state.digits = EM.state.digits === 'arabic' ? 'latin' : 'arabic'; EM.save(); EM.feedback('tap'); draw(host.querySelector('.kp2').dataset.tab); o.onKey && o.onKey('redraw'); });
      host.querySelectorAll('.kp-k').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); EM.anim(b, [{ transform: 'scale(.92)' }, { transform: 'none' }], { duration: 140 }); o.onKey && o.onKey(b.dataset.k); })); };
    draw(o.tab); }
  EM.ui.kp2 = kp2; EM.ui.bindKp2 = bindKp2;
  const typeKey = (cur, k) => (k === 'del' ? cur.slice(0, -1) : k === '^2' || k === '^3' ? cur + k : k === 'e^' ? cur + 'e^' : cur + k);

  /* ---------- small shared UIs ---------- */
  const perm = (n, seed) => { let x = seed | 0; const r = () => { x = (x + 0x6D2B79F5) | 0; let q = Math.imul(x ^ (x >>> 15), 1 | x); q = (q + Math.imul(q ^ (q >>> 7), 61 | q)) ^ q; return ((q ^ (q >>> 14)) >>> 0) / 4294967296; }; /* mulberry32 */ const o = [...Array(n).keys()]; for (let i = n - 1; i > 0; i--) { const j = Math.floor(r() * (i + 1)); [o[i], o[j]] = [o[j], o[i]]; } return o; };
  const optsUI = (list, sel, o = {}) => `<div class="opts">${(o.seed ? perm(list.length, o.seed) : list.map((_, i) => i)).map((i, d) => { const x = list[i]; return `<button class="card opt ${sel === i || (Array.isArray(sel) && sel.includes(i)) ? 'sel' : ''} ${o.mark && o.mark[i] ? o.mark[i] : ''}" data-i="${i}"><span class="key">${t('أبجد'[d], 'ABCD'[d])}</span><span class="grow">${x}</span></button>`; }).join('')}</div>`;
  const box = (val, on, label) => `<button class="slot2 ${on ? 'on' : ''}" data-slot aria-label="${label || t('خانة الإجابة', 'Answer box')}"><span class="math" dir="ltr">${val ? pp(val) : '<span class="ph">▭</span>'}</span></button>`;
  const svgPt = (svg, ev, W, H) => { const r = svg.getBoundingClientRect(); return [(ev.clientX - r.left) / r.width * W, (ev.clientY - r.top) / r.height * H]; };
  function drag(el, move, end) { el.addEventListener('pointerdown', (e) => { e.preventDefault(); el.setPointerCapture(e.pointerId); const mv = (ev) => move(ev); const up = (ev) => { el.removeEventListener('pointermove', mv); el.removeEventListener('pointerup', up); end && end(ev); }; el.addEventListener('pointermove', mv); el.addEventListener('pointerup', up); move(e); }); }
  const sliderRow = (id, label, val, min, max, step) => `<label class="sl2"><span class="b2">${label}</span><input type="range" dir="ltr" data-sl="${id}" min="${min}" max="${max}" step="${step}" value="${val}"><input type="number" dir="ltr" class="nin" data-nin="${id}" min="${min}" max="${max}" step="${step}" value="${val}"></label>`;

  /* ================= the types ================= */
  const X = {};

  /* 1 · choice */
  X.choice = { n: 1, id: 'choice', wave: 1, stage: 'g9', ar: 'اختيار من متعدد', en: 'Multiple choice',
    q: () => t(`اكتب ${F(15, 25)} في أبسط صورة`, `Write ${F(15, 25)} in simplest form`),
    list: () => [F(3, 5), F(3, 25), F(10, 20), F(6, 10)],
    ui(a) { return optsUI(this.list(), a, { mark: this._mark, seed: 7 }); },
    wire(root, A) { root.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => A.set(Number(o.dataset.i)))); },
    check(a) { return [{ r: 'ok' }, { r: 'bad', fb: t(`${F(3, 25)} يعني أنك قسمت البسط وحده على 5. القسمة تكون على البسط والمقام معًا، وإلا تغيّرت القيمة: ${F(3, 25)} = ${M.m('0.12')} بينما ${F(15, 25)} = ${M.m('0.6')}.`, `${F(3, 25)} means only the top was divided by 5. Divide top and bottom together, or the value changes: 0.12 vs 0.6.`) },
      { r: 'bad', fb: t(`طرحتَ 5 من الحدّين. الاختزال قسمة لا طرح: ${F(10, 20)} = ${F(1, 2)} ≠ ${F(15, 25)}.`, `You subtracted 5 from both. Reducing is division: ${F(10, 20)} = ${F(1, 2)} ≠ ${F(15, 25)}.`) },
      { r: 'form', fb: t(`${F(6, 10)} تساوي ${F(15, 25)} فعلًا، لكن السؤال يطلب أبسط صورة: 6 و10 ما زالا يقبلان القسمة على 2.`, `${F(6, 10)} is equal, but the question asks for simplest form: 6 and 10 still share 2.`) }][a] || { r: 'none' }; },
    pre: { entered: 0, correct: 0, wrong: 1, form: 3 }, hints: [() => t('ابحث عن عدد يقسم 15 و25 معًا.', 'Find a number that divides 15 and 25.'), () => t('جرّب 5، واقسم الحدّين عليه.', 'Try 5 and divide both.')],
    answer: () => F(3, 5), why: () => t(`${M.m(`${M.frac('15 ÷ 5', '25 ÷ 5')} = ${M.frac(3, 5)}`)}، و3 و5 لا يشتركان بقاسم غير 1.`, '15 ÷ 5 = 3, 25 ÷ 5 = 5; 3 and 5 share no divisor but 1.'),
    alt: () => t('بديل الوصول أصلي: كل خيار زر يُقرأ «الخيار أ، ثلاثة على خمسة».', 'Native: each option is a button read as “option A, three fifths”.') };

  /* 2 · true / false with a reason (Bac) */
  X.tf = { n: 2, id: 'true_false_reason', wave: 1, stage: 'bac', ar: 'صح/خطأ مع تعليل', en: 'True/false + reason', noForm: true,
    formNote: () => t('لا «شكل» هنا: الحكم والتعليل يُختاران من أزرار. التعليل غير المناسب خطأ، لا مسألة شكل.', 'No “form” here: verdict and reason are buttons. An unfitting reason is wrong, not a form issue.'),
    q: () => t(`صح أم خطأ؟ من أجل كل ${M.m(`${v('x')} > 0`)}: ${M.m(`ln(2${v('x')}) = 2 ln ${v('x')}`)}`, `True or false? For every x > 0: ln(2x) = 2 ln x`),
    reasons: () => [M.m(`ln(2${v('x')}) = ln 2 + ln ${v('x')}`), t(`التابع ${M.m('ln')} متزايد تمامًا`, 'ln is strictly increasing'), M.m(`ln(2${v('x')}) = ln 2 × ln ${v('x')}`)],
    ui(a) { a = a || {}; return `<div class="tf">${[[1, t('صح', 'True')], [0, t('خطأ', 'False')]].map(([k, l]) => `<button class="card tfb ${a.v === k ? 'sel' : ''}" data-v="${k}">${l}</button>`).join('')}</div>
      ${a.v === 0 ? `<b class="h2 tf-why">${t('لماذا؟ اختر التعليل', 'Why? Pick the reason')}</b>${optsUI(this.reasons(), a.r, { seed: 8 })}` : ''}`; },
    wire(root, A) { root.querySelectorAll('.tfb').forEach((b) => b.addEventListener('click', () => A.set({ v: Number(b.dataset.v) }))); root.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => A.set(Object.assign({}, A.get(), { r: Number(o.dataset.i) })))); },
    ready: (a) => a && (a.v === 1 || a.r !== undefined),
    check(a) { if (a.v === 1) return { r: 'bad', fb: t(`«صح» يعني ${M.m(`ln(2${v('x')}) = ln(${v('x')}<sup>2</sup>)`)}، أي ${M.m(`2${v('x')} = ${v('x')}<sup>2</sup>`)}، وهذا لا يصح إلا عند ${M.m(`${v('x')} = 2`)}. جرّب ${M.m(`${v('x')} = 1`)}: ${M.m('ln 2 ≠ 0')}.`, 'True would mean ln(2x) = ln(x²), i.e. 2x = x², only at x = 2. Try x = 1: ln 2 ≠ 0.') };
      if (a.r === 0) return { r: 'ok' }; if (a.r === 1) return { r: 'bad', fb: t('الحكم صحيح، لكن التعليل لا يبرّره: الاطّراد صحيح ولا علاقة له بهذه المساواة. السؤال يُصحَّح بالحكم والتعليل معًا.', 'Right verdict, but that reason doesn’t justify it: monotonicity is true and irrelevant here. Verdict and reason are marked together.') };
      return { r: 'bad', fb: t(`اللوغاريتم يحوّل الجداء إلى مجموع لا إلى جداء: ${M.m(`ln(ab) = ln a + ln b`)}.`, 'The logarithm turns a product into a sum, not a product: ln(ab) = ln a + ln b.') }; },
    pre: { entered: { v: 0, r: 0 }, correct: { v: 0, r: 0 }, wrong: { v: 0, r: 1 }, form: null }, hints: [() => t(`جرّب قيمة سهلة: ${M.m(`${v('x')} = 1`)}.`, 'Try an easy value: x = 1.'), () => M.m('ln(ab) = ln a + ln b')],
    answer: () => t(`خطأ، لأن ${M.m(`ln(2${v('x')}) = ln 2 + ln ${v('x')}`)}`, 'False, since ln(2x) = ln 2 + ln x'), why: () => M.m(`2 ln ${v('x')} = ln(${v('x')}<sup>2</sup>) ≠ ln(2${v('x')})`),
    alt: () => t('أصلي: زرّان «صح/خطأ» ثم قائمة تعليلات، كلها أزرار تُقرأ بالترتيب.', 'Native: two buttons, then a list of reasons, all read in order.') };

  /* 3 · math input with the template keypad */
  X.input = { n: 3, id: 'math_input', wave: 1, stage: 'g9', ar: 'إدخال رياضي', en: 'Math input', kp: true,
    q: () => t(`اكتب ${F(18, 24)} في أبسط صورة`, `Write ${F(18, 24)} in simplest form`),
    ui(a, o) { return `<div class="ans2">${box(a, true)}</div>${o.alt ? `<label class="alt-in"><span class="cap muted">${t('أو اكتب بلوحة الهاتف (يقرؤها TalkBack: «3 على 4»)', 'Or type with the phone keyboard (TalkBack reads “3 over 4”)')}</span><input dir="ltr" inputmode="text" value="${a || ''}" data-alt aria-label="${t('الإجابة', 'Answer')}"></label>` : ''}`; },
    wire(root, A) { const i = root.querySelector('[data-alt]'); i && i.addEventListener('change', () => A.set(i.value.trim())); },
    key(a, k) { return typeKey(a || '', k); },
    check(a) { const m = (a || '').match(/^(-?\d+)\/(\d+)$/);
      if (!same(a, '18/24')) { const val = ev(a); const base = t(`إجابتك ${M.m(pp(a))} ≈ ${M.m(dg(val.toFixed(3)))}، بينما ${F(18, 24)} = ${M.m(dg('0.75'))}. `, `Your ${pp(a)} ≈ ${val.toFixed(3)}, but 18/24 = 0.75. `);
        if (same(a, '24/18')) return { r: 'bad', fb: base + t('قلبت الكسر: البسط يبقى في الأعلى.', 'You flipped the fraction: the top stays on top.') };
        if (m && +m[1] > 0 && 18 % +m[1] === 0 && 24 % +m[2] === 0 && 18 / +m[1] !== 24 / +m[2]) return { r: 'bad', fb: base + t(`قسمت 18 على ${M.m(dg(18 / +m[1]))} و24 على ${M.m(dg(24 / +m[2]))}: الاختزال يقسم الاثنين على العدد نفسه.`, `You divided 18 by ${18 / +m[1]} and 24 by ${24 / +m[2]}: reducing divides both by the same number.`) };
        return { r: 'bad', fb: base + t('اقسم البسط والمقام على العدد نفسه.', 'Divide top and bottom by the same number.') }; }
      if (m && gcd(+m[1], +m[2]) === 1) return { r: 'ok' };
      if (m) return { r: 'form', fb: t(`${M.m(pp(a))} تساوي ${F(18, 24)}، لكنها ليست مختزلة: ${M.m(dg(m[1]))} و${M.m(dg(m[2]))} يقبلان القسمة على ${M.m(dg(gcd(+m[1], +m[2])))}. أكمل الاختزال.`, `${pp(a)} is equal but not reduced: ${m[1]} and ${m[2]} share ${gcd(+m[1], +m[2])}.`) };
      return { r: 'form', fb: /\./.test(a) ? t(`${M.m(pp(a))} هي القيمة الصحيحة، لكن السؤال يطلب كسرًا مختزلًا لا عددًا عشريًا (سياسة الشكل: كسر مختزل).`, `${pp(a)} is the right value, but the question asks for a reduced fraction, not a decimal (form policy: reduced fraction).`) : t(`${M.m(pp(a))} تساوي ${F(18, 24)}، لكن السؤال يطلب أبسط صورة: ${F(3, 4)}.`, `${pp(a)} equals 18/24, but the question asks for the simplest form: 3/4.`) }; },
    pre: { entered: '3/4', correct: '3/4', wrong: '3/8', form: '9/12' }, hints: [() => t('ما أكبر عدد يقسم 18 و24 معًا؟', 'What is the largest number dividing 18 and 24?'), () => t(`القاسم المشترك الأكبر هو ${M.m('6')}.`, 'The GCD is 6.'), () => M.m(`${M.frac('18 ÷ 6', '24 ÷ 6')}`)],
    answer: () => F(3, 4), why: () => t(`${M.m('gcd(18, 24) = 6')}، فنقسم الحدّين على 6 مرة واحدة.`, 'gcd(18, 24) = 6, so divide both by 6 once.') };

  /* 4 · fill the blanks */
  X.blanks = { n: 4, id: 'fill_blanks', wave: 1, stage: 'g9', ar: 'ملء الفراغات', en: 'Fill the blanks', kp: true, slots: 2,
    q: () => t('أكمل المتطابقة الشهيرة', 'Complete the identity'),
    ui(a, o) { a = a || { s: ['', ''], f: 0 }; return `<div class="card blank-eq" dir="ltr"><span class="math">(${v('x')} + 3)<sup>2</sup> = ${v('x')}<sup>2</sup> + </span>${box(a.s[0], a.f === 0, t('الخانة الأولى', 'First box'))}<span class="math">${v('x')} + </span>${box(a.s[1], a.f === 1, t('الخانة الثانية', 'Second box'))}</div>
      ${o.alt ? `<div class="alt-row">${[0, 1].map((k) => `<label class="alt-in"><span class="cap muted">${t(`الخانة ${k + 1}`, `Box ${k + 1}`)}</span><input dir="ltr" value="${a.s[k]}" data-alt="${k}"></label>`).join('')}</div>` : ''}`; },
    wire(root, A) { root.querySelectorAll('[data-slot]').forEach((b, k) => b.addEventListener('click', () => { const a = A.get() || { s: ['', ''], f: 0 }; A.set({ s: a.s, f: k }); }));
      root.querySelectorAll('[data-alt]').forEach((i) => i.addEventListener('change', () => { const a = A.get() || { s: ['', ''], f: 0 }; a.s[Number(i.dataset.alt)] = i.value.trim(); A.set({ s: a.s.slice(), f: a.f }); })); },
    key(a, k) { a = a || { s: ['', ''], f: 0 }; const s = a.s.slice(); if (k === 'next') return { s, f: (a.f + 1) % 2 }; s[a.f] = typeKey(s[a.f], k); return { s, f: a.f }; },
    ready: (a) => a && a.s.every((x) => x !== ''),
    check(a) { const [p, q] = a.s; const vp = ev(p), vq = ev(q);
      if (vp === 6 && vq === 9) return /^\d+$/.test(p) && /^\d+$/.test(q) ? { r: 'ok' } : { r: 'form', fb: t(`القيمتان صحيحتان، لكن اكتب كل خانة عددًا واحدًا: ${M.m(pp(p))} = ${M.m(dg(6))}.`, `Both values are right, but write each box as one number: ${pp(p)} = 6.`) };
      const tip = [vp !== 6 ? t(`الحد الأوسط هو ${M.m(`2 × 3 × ${v('x')} = 6${v('x')}`)}.`, 'The middle term is 2 × 3 × x = 6x.') : '', vq !== 9 ? t(`والحد الأخير ${M.m('3<sup>2</sup> = 9')}.`, 'The last term is 3² = 9.') : ''].join(' ');
      return { r: 'bad', fb: t(`إجابتك تعني ${M.m(`${v('x')}<sup>2</sup> + ${dg(p)}${v('x')} + ${dg(q)}`)}. تحقق عند ${M.m(`${v('x')} = 1`)}: ${M.m(`(1 + 3)<sup>2</sup> = ${dg(16)}`)} بينما ${M.m(`1 + ${dg(p)} + ${dg(q)} = ${dg(1 + vp + vq)}`)}. `, `Yours means x² + ${p}x + ${q}. Check x = 1: (1 + 3)² = 16 but 1 + ${p} + ${q} = ${1 + vp + vq}. `) + tip }; },
    pre: { entered: { s: ['6', ''], f: 1 }, correct: { s: ['6', '9'], f: 1 }, wrong: { s: ['3', '9'], f: 1 }, form: { s: ['2×3', '9'], f: 1 } }, hints: [() => M.m(`(a + b)<sup>2</sup> = a<sup>2</sup> + 2ab + b<sup>2</sup>`), () => t(`هنا ${M.m(`a = ${v('x')}`)} و${M.m('b = 3')}.`, 'Here a = x and b = 3.')],
    answer: () => M.m(`${v('x')}<sup>2</sup> + 6${v('x')} + 9`), why: () => M.m(`2 × ${v('x')} × 3 = 6${v('x')}, 3<sup>2</sup> = 9`) };

  /* 5 · order the steps (two valid orders) */
  const OSTEPS = [['أضف x إلى الطرفين', 'Add x to both sides', `4${'x'} + 5 = 11`], ['اطرح 5 من الطرفين', 'Subtract 5 from both sides', ''], ['اقسم الطرفين على 4', 'Divide both sides by 4', ''], ['بسّط الكسر', 'Simplify the fraction', '']];
  X.order = { n: 5, id: 'order_steps', wave: 1, stage: 'g9', ar: 'ترتيب خطوات الحل', en: 'Order the steps',
    q: () => t(`رتّب خطوات حل ${M.m(`3${v('x')} + 5 = 11 − ${v('x')}`)}`, `Order the steps to solve ${M.m(`3${v('x')} + 5 = 11 − ${v('x')}`)}`),
    ui(a, o) { a = a || [2, 0, 3, 1]; return `<ol class="ord">${a.map((k, i) => `<li class="card" data-k="${k}"><span class="grip" aria-hidden="true">⋮⋮</span><span class="grow">${t(OSTEPS[k][0], OSTEPS[k][1]).replace('x', `<i class="math">x</i>`)}</span><span class="ud"><button data-up="${i}" aria-label="${t('أعلى', 'Up')}">▲</button><button data-dn="${i}" aria-label="${t('أسفل', 'Down')}">▼</button></span></li>`).join('')}</ol>${o.alt ? `<p class="cap muted">${t('بديل السحب: زرّا «أعلى/أسفل» لكل خطوة، ويعلن TalkBack «الخطوة 2 من 4».', 'Drag alternative: up/down buttons per step; TalkBack announces “step 2 of 4”.')}</p>` : ''}`; },
    wire(root, A) { const mv = (i, d) => { const a = (A.get() || [2, 0, 3, 1]).slice(); const j = i + d; if (j < 0 || j >= a.length) return; [a[i], a[j]] = [a[j], a[i]]; A.set(a); };
      root.querySelectorAll('[data-up]').forEach((b) => b.addEventListener('click', () => mv(Number(b.dataset.up), -1))); root.querySelectorAll('[data-dn]').forEach((b) => b.addEventListener('click', () => mv(Number(b.dataset.dn), 1))); },
    ready: () => true,
    check(a) { const k = a.join(''); if (k === '0123') return { r: 'ok' }; if (k === '1023') return { r: 'form', accept: true, fb: t(`ترتيب آخر صحيح: الطرح أولًا ثم الإضافة يعطي ${M.m(`3${v('x')} = 6 − ${v('x')}`)} ثم ${M.m(`4${v('x')} = 6`)}. مقبول، فالسؤال يقبل الترتيبين.`, 'Another valid order: subtracting first gives 3x = 6 − x, then 4x = 6. Accepted: both orders are valid.') };
      return { r: 'bad', fb: t(`القسمة على 4 تأتي بعد أن يجتمع ${M.m(v('x'))} في طرف والأعداد في الآخر: عندها فقط نصل إلى ${M.m(`4${v('x')} = 6`)}. والتبسيط آخر خطوة.`, 'Dividing by 4 comes after x is on one side and numbers on the other: only then is it 4x = 6. Simplifying is last.') }; },
    pre: { entered: [0, 2, 1, 3], correct: [0, 1, 2, 3], wrong: [2, 0, 1, 3], form: [1, 0, 2, 3] }, hints: [() => t(`اجمع ${M.m(v('x'))} في طرف واحد أولًا.`, 'Gather x on one side first.')],
    answer: () => M.m(`4${v('x')} + 5 = 11 → 4${v('x')} = 6 → ${v('x')} = ${M.frac(6, 4)} = ${M.frac(3, 2)}`), why: () => t('كل خطوة تبقي المعادلة مكافئة؛ القسمة تحتاج معاملًا واحدًا لـ x.', 'Each step keeps the equation equivalent; dividing needs a single coefficient of x.') };

  /* 6 · match pairs (Bac) */
  const PAIRS = [[`${v('x')}<sup>3</sup>`, `3${v('x')}<sup>2</sup>`], [`ln ${v('x')}`, M.frac(1, v('x'))], [`${v('e')}<sup>${v('x')}</sup>`, `${v('e')}<sup>${v('x')}</sup>`], [M.frac(1, v('x')), `−${M.frac(1, `${v('x')}<sup>2</sup>`)}`], [`√${v('x')}`, M.frac(1, `2√${v('x')}`)]];
  const RORD = [3, 0, 4, 2, 1];
  X.match = { n: 6, id: 'match_pairs', wave: 1, stage: 'bac', ar: 'توصيل المتطابقات', en: 'Match pairs', noForm: true,
    q: () => t('صِل كل تابع بمشتقه', 'Match each function with its derivative'),
    ui(a, o) { a = a || { m: {}, p: null }; const used = Object.values(a.m);
      return `<div class="mp"><div class="col mp-l">${PAIRS.map((p, i) => `<button class="card mpc ${a.p === i ? 'sel' : ''} ${a.m[i] !== undefined ? 'done' : ''} ${(this._bad || []).includes(i) ? 'bad' : ''}" data-l="${i}"><span class="math" dir="ltr">${p[0]}</span>${a.m[i] !== undefined ? `<span class="mp-n num">${'①②③④⑤'[RORD.indexOf(a.m[i])]}</span>` : ''}</button>`).join('')}</div>
        <div class="col mp-r">${RORD.map((r, j) => `<button class="card mpc ${used.includes(r) ? 'done' : ''}" data-r="${r}"><span class="mp-n num">${'①②③④⑤'[j]}</span><span class="math" dir="ltr">${PAIRS[r][1]}</span></button>`).join('')}</div></div>
        <p class="cap muted">${o.alt ? t('بديل الوصول: قائمتان؛ اختر من الأولى ثم من الثانية، ويعلن TalkBack «وُصل ln x بـ ①».', 'Accessible: two lists; pick left then right; TalkBack announces “ln x matched with ①”.') : t('انقر تابعًا ثم مشتقه.', 'Tap a function, then its derivative.')}</p>`; },
    wire(root, A) { root.querySelectorAll('[data-l]').forEach((b) => b.addEventListener('click', () => { const a = A.get() || { m: {}, p: null }; A.set({ m: a.m, p: Number(b.dataset.l) }); }));
      root.querySelectorAll('[data-r]').forEach((b) => b.addEventListener('click', () => { const a = A.get() || { m: {}, p: null }; if (a.p === null) return; const m = Object.assign({}, a.m); Object.keys(m).forEach((k) => { if (m[k] === Number(b.dataset.r)) delete m[k]; }); m[a.p] = Number(b.dataset.r); A.set({ m, p: null }); })); },
    ready: (a) => a && Object.keys(a.m).length === PAIRS.length,
    check(a) { const bad = PAIRS.map((_, i) => i).filter((i) => a.m[i] !== i); this._bad = bad; if (!bad.length) return { r: 'ok' };
      return { r: 'bad', fb: a.m[1] === 3 && a.m[3] === 1 ? t(`بدّلت بين ${M.m(`ln ${v('x')}`)} و${F(1, v('x'))}: ${M.m(`(ln ${v('x')})′ = ${M.frac(1, v('x'))}`)}، أما ${M.m(`(${M.frac(1, v('x'))})′ = −${M.frac(1, `${v('x')}<sup>2</sup>`)}`)}. التابع لا يكون مشتق نفسه إلا ${M.m(`${v('e')}<sup>${v('x')}</sup>`)}.`, 'You swapped ln x and 1/x: (ln x)′ = 1/x, while (1/x)′ = −1/x². Only eˣ is its own derivative.')
        : t(`راجع ${bad.length} توصيلًا. تذكّر: ${M.m(`(${v('x')}<sup>n</sup>)′ = n${v('x')}<sup>n−1</sup>`)}.`, `Check ${bad.length} matches. Remember (xⁿ)′ = n·xⁿ⁻¹.`) }; },
    pre: { entered: { m: { 0: 0, 1: 1, 2: 2 }, p: 3 }, correct: { m: { 0: 0, 1: 1, 2: 2, 3: 3, 4: 4 }, p: null }, wrong: { m: { 0: 0, 1: 3, 2: 2, 3: 1, 4: 4 }, p: null }, form: null },
    hints: [() => M.m(`(${v('x')}<sup>n</sup>)′ = n${v('x')}<sup>n−1</sup>`), () => t(`${F(1, v('x'))} = ${M.m(`${v('x')}<sup>−1</sup>`)}`, '1/x = x⁻¹')],
    answer: () => t('①↔x³ … كما في الجدول', 'see the table'), why: () => t('مشتقات مألوفة من الدرس الثاني في الوحدة.', 'Usual derivatives from lesson 2 of the unit.'),
    formNote: () => t('لا «شكل» هنا: البطاقات ثابتة، والتصحيح تطابق أزواج. أي مكافئ يظهر بطاقةً واحدة.', 'No “form” here: the cards are fixed and checking is pair equality. Equivalents appear as a single card.') };

  /* 7 · categorise */
  const CITEMS = [['√2', 1], ['0.25', 0], ['−3', 0], ['π', 1], ['√9', 0], ['1/3', 0], ['√5', 1]];
  X.categorize = { n: 7, id: 'categorize', wave: 2, stage: 'g9', ar: 'تصنيف (سحب إلى فئات)', en: 'Categorise', noForm: true,
    q: () => t('ضع كل عدد في فئته', 'Put each number in its set'), bins: () => [t('عادي ℚ', 'Rational ℚ'), t('غير عادي', 'Irrational')],
    ui(a, o) { a = a || {}; const chip = (i) => `<button class="chip dz2 ${(this._bad || []).includes(i) ? 'bad' : ''} ${a._p === i ? 'picked' : ''}" data-i="${i}"><span class="math" dir="ltr">${pp(CITEMS[i][0])}</span></button>`;
      if (o.alt) return `<div class="col" style="gap:6px">${CITEMS.map((c, i) => `<div class="card row alt-cat"><span class="math grow" dir="ltr">${pp(c[0])}</span>${this.bins().map((b, k) => `<button class="chip ${a[i] === k ? 'on' : ''}" data-set="${i}:${k}">${b}</button>`).join('')}</div>`).join('')}</div>`;
      return `<div class="pool">${CITEMS.map((_, i) => (a[i] === undefined ? chip(i) : '')).join('')}</div><div class="bins">${this.bins().map((b, k) => `<div class="bin card" data-b="${k}"><b class="cap">${b}</b><div class="bin-in">${CITEMS.map((_, i) => (a[i] === k ? chip(i) : '')).join('')}</div></div>`).join('')}</div><p class="cap muted">${t('اسحب، أو انقر العدد ثم الفئة.', 'Drag, or tap a number then a set.')}</p>`; },
    wire(root, A) { const g = () => Object.assign({}, A.get() || {});
      root.querySelectorAll('[data-set]').forEach((b) => b.addEventListener('click', () => { const [i, k] = b.dataset.set.split(':').map(Number); const a = g(); a[i] = k; A.set(a); }));
      root.querySelectorAll('.dz2').forEach((c) => c.addEventListener('click', () => { const a = g(); a._p = Number(c.dataset.i); A.set(a, true); }));
      root.querySelectorAll('.bin').forEach((b) => b.addEventListener('click', () => { const a = g(); if (a._p === undefined) return; a[a._p] = Number(b.dataset.b); delete a._p; A.set(a); })); },
    ready: (a) => a && CITEMS.every((_, i) => a[i] !== undefined),
    check(a) { const bad = CITEMS.map((c, i) => (a[i] !== c[1] ? i : -1)).filter((i) => i >= 0); this._bad = bad; if (!bad.length) return { r: 'ok' };
      return { r: 'bad', fb: bad.includes(4) ? t(`${M.m('√9 = 3')}، عدد صحيح، فهو عادي. الجذر غير عادي فقط حين لا يكون ما تحته مربعًا كاملًا.`, '√9 = 3, a whole number, so rational. A root is irrational only when what’s under it isn’t a perfect square.')
        : t(`راجع: ${bad.map((i) => M.m(pp(CITEMS[i][0]))).join('، ')}. العادي يُكتب على شكل ${F('a', 'b')} بعددين صحيحين.`, `Check: ${bad.map((i) => pp(CITEMS[i][0])).join(', ')}. A rational is a/b with whole numbers.`) }; },
    pre: { entered: { 0: 1, 1: 0, 2: 0 }, correct: { 0: 1, 1: 0, 2: 0, 3: 1, 4: 0, 5: 0, 6: 1 }, wrong: { 0: 1, 1: 0, 2: 0, 3: 1, 4: 1, 5: 0, 6: 1 }, form: null }, hints: [() => t(`هل ${M.m('√9')} عدد صحيح؟`, 'Is √9 a whole number?')],
    answer: () => t(`غير عادي: ${M.m('√2, π, √5')}`, 'Irrational: √2, π, √5'), why: () => t('العدد العادي نسبة عددين صحيحين.', 'A rational number is a ratio of two integers.'),
    formNote: () => t('لا «شكل» هنا: كل عنصر بطاقة ثابتة، والتصحيح تطابق مجموعات.', 'No “form” here: each item is a fixed card; checking is set equality.') };

  /* 8 · number line */
  const NL = { W: 330, lo: -2, hi: 2, x: (u) => 15 + (u + 2) / 4 * 300 };
  X.numline = { n: 8, id: 'number_line', wave: 2, stage: 'g9', ar: 'خط الأعداد', en: 'Number line',
    q: () => t(`ضع ${M.m(`−${M.frac(3, 4)}`)} على خط الأعداد`, `Place ${M.m(`−${M.frac(3, 4)}`)} on the number line`),
    ui(a, o) { const u = a ? a.u : null;
      const ticks = []; for (let k = -4; k <= 4; k++) { const val = k / 2, X0 = NL.x(val); ticks.push(`<path d="M${X0} ${k % 2 ? 52 : 46}V${k % 2 ? 68 : 74}" stroke="var(--ink)" stroke-width="${k % 2 ? 1.5 : 2.5}"/>${k % 2 ? '' : `<text x="${X0}" y="96" text-anchor="middle" class="nl-t">${dg(String(val).replace('-', '−'))}</text>`}`); }
      const fb = this._fbu !== undefined ? `<path d="M${NL.x(-0.75)} 30V60" stroke="var(--ok)" stroke-width="3" stroke-dasharray="4 3"/>` : '';
      return `<div class="card nl"><svg viewBox="0 0 ${NL.W} 110" class="nl-svg" dir="ltr"><path d="M8 60H${NL.W - 8}" stroke="var(--ink)" stroke-width="2.5"/><path d="M${NL.W - 14} 54L${NL.W - 6} 60L${NL.W - 14} 66" fill="none" stroke="var(--ink)" stroke-width="2.5"/>${ticks.join('')}${fb}
        ${u !== null ? `<g class="nl-car" transform="translate(${NL.x(u)} 60)"><circle r="22" fill="transparent"/><path d="M-13 -10h26l4 8v8h-34v-8z" fill="var(--pri)"/><circle cx="-8" cy="-2" r="4" fill="var(--ink)"/><circle cx="8" cy="-2" r="4" fill="var(--ink)"/><path d="M0 -10V-30" stroke="var(--pri)" stroke-width="2"/><path d="M0 -30h12l-3 4 3 4H0" fill="var(--gold,var(--pri))"/></g>` : `<text x="${NL.W / 2}" y="22" text-anchor="middle" class="nl-hint">${t('اسحب السيارة إلى مكانها', 'Drag the car to its spot')}</text>`}</svg>
        <div class="nl-read cap" dir="ltr">${u !== null ? `${t('موضعها', 'At')} ≈ ${dg(u.toFixed(2).replace('-', '−'))}` : ''}</div></div>
        ${o.alt ? `<label class="alt-in"><span class="cap muted">${t('بديل السحب: اكتب العدد (كسرًا أو عشريًا)، أو حرّك بـ ± بخطوة ربع', 'Drag alternative: type the number (fraction or decimal) or nudge by quarters')}</span><span class="row" style="gap:6px"><button class="chip" data-nudge="-0.25">−¼</button><input dir="ltr" data-alt value="${a && a.typed ? a.typed : ''}" aria-label="${t('العدد', 'The number')}"><button class="chip" data-nudge="0.25">+¼</button></span></label>` : ''}`; },
    wire(root, A) { const svg = root.querySelector('.nl-svg'); drag(svg, (e) => { const [x] = svgPt(svg, e, NL.W, 110); const u = Math.max(-2, Math.min(2, (x - 15) / 300 * 4 - 2)); A.set({ u }, true); }, () => A.set(A.get()));
      root.querySelectorAll('[data-nudge]').forEach((b) => b.addEventListener('click', () => { const u = ((A.get() || { u: 0 }).u || 0) + Number(b.dataset.nudge); A.set({ u: Math.max(-2, Math.min(2, Math.round(u * 4) / 4)) }); }));
      const i = root.querySelector('[data-alt]'); i && i.addEventListener('change', () => { const val = ev(i.value.trim()); if (Number.isFinite(val)) A.set({ u: val, typed: i.value.trim() }); }); },
    check(a) { this._fbu = a.u; const d = Math.abs(a.u + 0.75);
      if (d <= 0.06) return a.typed && /\./.test(a.typed) ? { r: 'form', fb: t(`كتبت ${M.m(dg(a.typed.replace('-', '−')))} وهي تساوي ${M.m(`−${M.frac(3, 4)}`)}. مقبولة: سياسة هذا السؤال «أي صيغة مكافئة».`, `You typed ${a.typed}, equal to −3/4. Accepted: this question's policy is “any equivalent form”.`), accept: true } : { r: 'ok' };
      if (Math.abs(a.u - 0.75) <= 0.06) return { r: 'bad', fb: t(`وضعتها عند ${M.m(`+${M.frac(3, 4)}`)}: الإشارة السالبة تعني يسار الصفر. ${M.m(`−${M.frac(3, 4)}`)} صورة ${M.m(`${M.frac(3, 4)}`)} في المرآة، بين ${M.m('−1')} و${M.m(`−${M.frac(1, 2)}`)}.`, 'You placed +3/4: the minus sign means left of zero. −3/4 mirrors 3/4, between −1 and −1/2.') };
      return { r: 'bad', fb: t(`موضعك ≈ ${M.m(dg(a.u.toFixed(2).replace('-', '−')))}. ${M.m(`−${M.frac(3, 4)}`)} = ${M.m('−0.75')}: منتصف المسافة بين ${M.m('−1')} و${M.m(`−${M.frac(1, 2)}`)}.`, `You're at ≈ ${a.u.toFixed(2)}. −3/4 = −0.75: halfway between −1 and −1/2.`) }; },
    pre: { entered: { u: -0.74 }, correct: { u: -0.75 }, wrong: { u: 0.75 }, form: { u: -0.75, typed: '-0.75' } }, hints: [() => t('الإشارة السالبة: يسار الصفر.', 'Minus: left of zero.'), () => t(`${M.m(`${M.frac(3, 4)}`)} بين ${M.m(`${M.frac(1, 2)}`)} و${M.m('1')}، في المنتصف.`, '3/4 is halfway between 1/2 and 1.')],
    answer: () => M.m('−0.75'), why: () => t('هامش السماح ± 0.06 من طول الوحدة.', 'Tolerance ± 0.06 of a unit.') };

  /* 9 · plot points */
  const G = { W: 300, H: 260, ox: 150, oy: 130, s: 30 };
  const gx = (x) => G.ox + x * G.s, gy = (y) => G.oy - y * G.s;
  const grid = () => { let g = ''; for (let k = -4; k <= 4; k++) g += `<path d="M${gx(k)} 10V${G.H - 10}M10 ${gy(k)}H${G.W - 10}" stroke="var(--line)" stroke-width="1"/>`;
    return g + `<path d="M10 ${G.oy}H${G.W - 10}M${G.ox} 10V${G.H - 10}" stroke="var(--ink-2)" stroke-width="1.6"/>${[-4, -2, 2, 4].map((k) => `<text x="${gx(k)}" y="${G.oy + 16}" class="ax-t" text-anchor="middle">${dg(String(k).replace('-', '−'))}</text><text x="${G.ox - 8}" y="${gy(k) + 4}" class="ax-t" text-anchor="end">${dg(String(k).replace('-', '−'))}</text>`).join('')}`; };
  X.plot = { n: 9, id: 'plot_points', wave: 2, stage: 'g9', ar: 'نقاط على المستوي الإحداثي', en: 'Plot points',
    q: () => t(`عيّن النقطتين ${M.m('A(2, −1)')} و${M.m('B(−1, 3)')}`, 'Plot A(2, −1) and B(−1, 3)'),
    ui(a, o) { a = a || { A: null, B: null, on: 'A' }; const P = (k, p) => (p ? `<g transform="translate(${gx(p[0])} ${gy(p[1])})"><circle r="9" fill="${k === 'A' ? 'var(--pri)' : 'var(--gold,var(--red))'}" stroke="var(--paper)" stroke-width="3"/><text x="12" y="-10" class="pt-l">${k}</text></g>` : '');
      return `<div class="row" style="gap:6px;margin-bottom:8px">${['A', 'B'].map((k) => `<button class="chip ${a.on === k ? 'on' : ''}" data-on="${k}">${t('النقطة', 'Point')} ${k}</button>`).join('')}</div>
        <div class="card gbox"><svg viewBox="0 0 ${G.W} ${G.H}" class="pp-svg" dir="ltr">${grid()}${P('A', a.A)}${P('B', a.B)}</svg></div>
        ${o.alt ? `<div class="alt-row">${['A', 'B'].map((k) => `<label class="alt-in"><span class="cap muted">${k} (x, y)</span><input dir="ltr" data-alt="${k}" value="${a[k] ? a[k].join(', ') : ''}" placeholder="x, y"></label>`).join('')}</div>` : ''}`; },
    wire(root, A) { const g = () => Object.assign({ A: null, B: null, on: 'A' }, A.get() || {}); const svg = root.querySelector('.pp-svg');
      root.querySelectorAll('[data-on]').forEach((b) => b.addEventListener('click', () => { const a = g(); a.on = b.dataset.on; A.set(a); }));
      drag(svg, (e) => { const [x, y] = svgPt(svg, e, G.W, G.H); const a = g(); a[a.on] = [Math.round((x - G.ox) / G.s * 10) / 10, Math.round((G.oy - y) / G.s * 10) / 10]; A.set(a, true); }, () => { const a = g(); if (a.on === 'A' && !a.B) a.on = 'B'; A.set(a); });
      root.querySelectorAll('[data-alt]').forEach((i) => i.addEventListener('change', () => { const p = i.value.split(',').map((q) => ev(q.trim())); if (p.length === 2 && p.every(Number.isFinite)) { const a = g(); a[i.dataset.alt] = p; A.set(a); } })); },
    ready: (a) => a && a.A && a.B,
    check(a) { const near = (p, q) => Math.hypot(p[0] - q[0], p[1] - q[1]) <= 0.25, exact = (p, q) => p[0] === q[0] && p[1] === q[1];
      if (near(a.A, [2, -1]) && near(a.B, [-1, 3])) return exact(a.A, [2, -1]) && exact(a.B, [-1, 3]) ? { r: 'ok' } : { r: 'form', fb: t('النقطتان داخل هامش السماح (± 0.25)، فثُبّتتا على تقاطع الشبكة. مقبولة.', 'Both points are within tolerance (± 0.25), so they snap to the grid. Accepted.'), accept: true };
      const sw = near(a.A, [-1, 2]) ? ['A', a.A, '(2, −1)'] : near(a.B, [3, -1]) ? ['B', a.B, '(−1, 3)'] : null; const fm = (q) => `(${q.map((z) => String(z).replace('-', '−')).join(', ')})`;
      if (sw) return { r: 'bad', fb: t(`بدّلت إحداثيي ${M.m(sw[0])}: عيّنت ${M.m(fm(sw[1]))} بدل ${M.m(sw[2])}. الإحداثي الأول ${M.m('x')} أفقي (يمين/يسار)، والثاني ${M.m('y')} عمودي.`, `You swapped ${sw[0]}’s coordinates: ${fm(sw[1])} instead of ${sw[2]}. The first, x, is horizontal; the second, y, vertical.`) };
      return { r: 'bad', fb: t(`${M.m('A(2, −1)')}: سر 2 يمينًا ثم 1 نزولًا.`, 'A(2, −1): 2 right, then 1 down.') }; },
    pre: { entered: { A: [2, -1], B: null, on: 'B' }, correct: { A: [2, -1], B: [-1, 3], on: 'B' }, wrong: { A: [-1, 2], B: [-1, 3], on: 'B' }, form: { A: [2.1, -0.9], B: [-1, 3.1], on: 'B' } }, hints: [() => t('الأول أفقي، والثاني عمودي.', 'First horizontal, then vertical.')],
    answer: () => M.m('A(2, −1), B(−1, 3)'), why: () => t('الزوج المرتب: (x, y).', 'An ordered pair: (x, y).') };

  /* 10 · graph manipulation */
  X.graph = { n: 10, id: 'graph_manipulate', wave: 2, stage: 'g9', ar: 'رسم مستقيم بالسحب', en: 'Drag a line',
    q: () => t(`حرّك المستقيم ${M.m(`y = m${v('x')} + p`)} ليمر بالنقطتين ${M.m('(0, 1)')} و${M.m('(2, 5)')}`, 'Move the line y = mx + p through (0, 1) and (2, 5)'),
    ui(a, o) { a = a || { m: 0.5, p: -1 }; const y = (x) => a.m * x + a.p;
      return `<div class="card gbox"><svg viewBox="0 0 ${G.W} ${G.H}" class="gm-svg" dir="ltr">${grid()}<circle cx="${gx(0)}" cy="${gy(1)}" r="6" fill="none" stroke="var(--ok)" stroke-width="2.5"/><circle cx="${gx(2)}" cy="${gy(5) < 10 ? 10 : gy(5)}" r="6" fill="none" stroke="var(--ok)" stroke-width="2.5"/>
        <path d="M${gx(-5)} ${gy(y(-5))}L${gx(5)} ${gy(y(5))}" stroke="var(--pri)" stroke-width="3.5"/><circle class="h-p" cx="${gx(0)}" cy="${gy(a.p)}" r="11" fill="var(--pri)" stroke="var(--paper)" stroke-width="3"/><circle class="h-m" cx="${gx(1)}" cy="${gy(y(1))}" r="11" fill="var(--paper)" stroke="var(--pri)" stroke-width="3"/></svg>
        <div class="gm-read" dir="ltr"><span class="math">y = ${dg((Math.round(a.m * 100) / 100).toString().replace('-', '−'))}<i>x</i> ${a.p < 0 ? '−' : '+'} ${dg(Math.abs(Math.round(a.p * 100) / 100))}</span></div></div>
        ${o.alt ? `<div class="sl2s">${sliderRow('m', t('الميل m', 'Slope m'), a.m, -4, 4, 0.5)}${sliderRow('p', t('الترتيب p', 'Intercept p'), a.p, -4, 4, 0.5)}</div>` : `<p class="cap muted">${t('النقطة الممتلئة تحرّك الترتيب، والمفرغة تغيّر الميل.', 'The filled handle moves the intercept, the hollow one the slope.')}</p>`}`; },
    wire(root, A) { const svg = root.querySelector('.gm-svg'); const g = () => Object.assign({ m: 0.5, p: -1 }, A.get() || {});
      const hp = root.querySelector('.h-p'), hm = root.querySelector('.h-m');
      hp && drag(hp, (e) => { const [, yy] = svgPt(svg, e, G.W, G.H); const a = g(); a.p = Math.round((G.oy - yy) / G.s * 20) / 20; A.set(a, true); }, () => A.set(g()));
      hm && drag(hm, (e) => { const [, yy] = svgPt(svg, e, G.W, G.H); const a = g(); a.m = Math.round(((G.oy - yy) / G.s - a.p) * 20) / 20; A.set(a, true); }, () => A.set(g()));
      root.querySelectorAll('[data-sl],[data-nin]').forEach((i) => i.addEventListener('input', () => { const a = g(); a[i.dataset.sl || i.dataset.nin] = Number(i.value); A.set(a); })); },
    ready: () => true,
    check(a) { const ok = Math.abs(a.m - 2) <= 0.1 && Math.abs(a.p - 1) <= 0.1;
      if (ok) return a.m === 2 && a.p === 1 ? { r: 'ok' } : { r: 'form', fb: t(`${M.m(`y = ${a.m}x + ${a.p}`)} داخل هامش السماح (± 0.1)، فيُقرأ ${M.m('y = 2x + 1')}. مقبولة.`, `y = ${a.m}x + ${a.p} is within tolerance (± 0.1), read as y = 2x + 1. Accepted.`), accept: true };
      if (Math.abs(a.p - 1) <= 0.1 && Math.abs(a.m - 0.5) <= 0.1) return { r: 'bad', fb: t(`مستقيمك يمر بـ ${M.m('(0, 1)')}، لكنه عند ${M.m('x = 2')} يعطي ${M.m('y = 2')} لا 5. الميل = الصعود ÷ الجريان = ${M.m(`${M.frac('5 − 1', '2 − 0')} = 2`)}: يبدو أنك قسمت بالعكس.`, 'Yours passes (0, 1) but gives y = 2 at x = 2, not 5. Slope = rise ÷ run = (5 − 1)/(2 − 0) = 2: you divided the other way.') };
      return { r: 'bad', fb: t(`عند ${M.m('x = 0')} يجب أن يكون ${M.m('y = 1')}، فـ ${M.m('p = 1')}. ثم الميل ${M.m(`${M.frac('5 − 1', '2')} = 2`)}.`, 'At x = 0, y = 1, so p = 1. Then slope (5 − 1)/2 = 2.') }; },
    pre: { entered: { m: 1.5, p: 1 }, correct: { m: 2, p: 1 }, wrong: { m: 0.5, p: 1 }, form: { m: 2.05, p: 1 } }, hints: [() => t(`ابدأ بالترتيب: أين يقطع المستقيم محور ${M.m('y')}؟`, 'Start with the intercept: where does it cross the y-axis?'), () => M.m(`m = ${M.frac('Δy', 'Δx')}`)],
    answer: () => M.m('y = 2x + 1'), why: () => t('نقطة على المحور تعطي p، ونقطتان تعطيان الميل.', 'A point on the axis gives p; two points give the slope.') };

  /* 11 · fraction model */
  X.fraction = { n: 11, id: 'fraction_model', wave: 2, stage: 'g9', ar: 'نموذج الكسور', en: 'Fraction model',
    q: () => t(`لوّن ${F(3, 4)} من الشريط بأقل عدد ممكن من الأجزاء`, `Shade ${F(3, 4)} of the bar using the fewest parts`),
    ui(a, o) { a = a || { d: 2, s: [] }; return `<div class="row fm-ctl" style="gap:8px;justify-content:center"><button class="chip" data-d="-1" aria-label="${t('أجزاء أقل', 'Fewer parts')}">−</button><b class="b1">${dg(a.d)} ${t('أجزاء', 'parts')}</b><button class="chip" data-d="1" aria-label="${t('أجزاء أكثر', 'More parts')}">+</button></div>
      <div class="fbar2" dir="ltr" style="grid-template-columns:repeat(${a.d},1fr)">${Array.from({ length: a.d }, (_, i) => `<button class="${a.s.includes(i) ? 'on' : ''}" data-c="${i}" aria-label="${t('جزء', 'Part')} ${i + 1}${a.s.includes(i) ? ' ' + t('ملوّن', 'shaded') : ''}"></button>`).join('')}</div>
      <div class="fbar-read" dir="ltr">${a.s.length ? M.m(M.frac(dg(a.s.length), dg(a.d))) : ''}</div>${o.alt ? `<div class="row" style="gap:8px;justify-content:center"><span class="b2">${t('ملوّن', 'Shaded')}</span><button class="chip" data-s="-1">−</button><b class="num">${dg(a.s.length)}</b><button class="chip" data-s="1">+</button></div><p class="cap muted" style="text-align:center">${t('بديل اللمس: أزرار ± للأجزاء والمُلوّن، ويعلن TalkBack «ثلاثة أرباع».', 'Touch alternative: ± for parts and shaded; TalkBack says “three quarters”.')}</p>` : ''}`; },
    wire(root, A) { const g = () => { const a = A.get() || { d: 2, s: [] }; return { d: a.d, s: a.s.slice() }; };
      root.querySelectorAll('[data-d]').forEach((b) => b.addEventListener('click', () => { const a = g(); a.d = Math.max(1, Math.min(12, a.d + Number(b.dataset.d))); a.s = a.s.filter((i) => i < a.d); A.set(a); }));
      root.querySelectorAll('[data-c]').forEach((b) => b.addEventListener('click', () => { const a = g(), i = Number(b.dataset.c); a.s = a.s.includes(i) ? a.s.filter((x) => x !== i) : a.s.concat(i); A.set(a); }));
      root.querySelectorAll('[data-s]').forEach((b) => b.addEventListener('click', () => { const a = g(); const k = Math.max(0, Math.min(a.d, a.s.length + Number(b.dataset.s))); a.s = Array.from({ length: k }, (_, i) => i); A.set(a); })); },
    ready: (a) => a && a.s.length > 0,
    check(a) { const k = a.s.length, d = a.d; if (k * 4 !== d * 3) return { r: 'bad', fb: t(`لوّنت ${F(dg(k), dg(d))} ≈ ${M.m(dg((k / d).toFixed(2)))}، و${F(3, 4)} = ${M.m(dg('0.75'))}. ${k * 4 < d * 3 ? t('ينقصك تلوين.', 'Shade more.') : t('لوّنت أكثر من اللازم.', 'Too much is shaded.')}`, `You shaded ${k}/${d} ≈ ${(k / d).toFixed(2)}; 3/4 = 0.75.`) };
      return d === 4 ? { r: 'ok' } : { r: 'form', fb: t(`${F(dg(k), dg(d))} = ${F(3, 4)} فعلًا، لكن السؤال يطلب أقل عدد من الأجزاء: 4 أجزاء تكفي.`, `${k}/${d} = 3/4 indeed, but the question asks for the fewest parts: 4 are enough.`) }; },
    pre: { entered: { d: 4, s: [0, 1] }, correct: { d: 4, s: [0, 1, 2] }, wrong: { d: 8, s: [0, 1, 2] }, form: { d: 8, s: [0, 1, 2, 3, 4, 5] } }, hints: [() => t('المقام = عدد الأجزاء المتساوية.', 'The denominator = the number of equal parts.')],
    answer: () => t(`4 أجزاء، 3 منها ملوّنة`, '4 parts, 3 shaded'), why: () => t(`${F(6, 8)} = ${F(3, 4)}؛ أقل عدد أجزاء = المقام في أبسط صورة.`, '6/8 = 3/4; the fewest parts = the denominator in simplest form.') };

  /* 12 · equation balance */
  const BOPS = [['−3', 'اطرح 3 من الكفتين', 'Take 3 off both pans'], ['÷2', 'اقسم الكفتين على 2', 'Halve both pans'], ['−3L', 'اطرح 3 من اليسرى فقط', 'Take 3 off the left only'], ['+3', 'أضف 3 للكفتين', 'Add 3 to both pans']];
  const balState = (ops) => { let L = { a: 2, b: 3 }, R = 11, tilt = 0; for (const o of ops) { if (o === '−3') { L.b -= 3; R -= 3; } if (o === '+3') { L.b += 3; R += 3; } if (o === '÷2') { L = { a: L.a / 2, b: L.b / 2 }; R /= 2; } if (o === '−3L') { L.b -= 3; tilt = 1; } } return { L, R, tilt }; };
  X.balance = { n: 12, id: 'balance', wave: 2, stage: 'g9', ar: 'ميزان المعادلة', en: 'Equation balance',
    q: () => t(`اعزل ${M.m(v('x'))} في ${M.m(`2${v('x')} + 3 = 11`)}، والميزان يبقى متوازنًا`, `Isolate x in 2x + 3 = 11, keeping the scale balanced`),
    ui(a, o) { a = a || []; const s = balState(a); const eq = `${s.L.a === 1 ? '' : dg(s.L.a)}<i>x</i>${s.L.b ? ` + ${dg(s.L.b)}` : ''} ${s.tilt ? '≠' : '='} ${dg(s.R)}`;
      const box = (n2, k) => Array.from({ length: n2 }, (_, i) => `<rect x="${k + (i % 4) * 15}" y="${-14 - Math.floor(i / 4) * 15}" width="13" height="13" rx="2" fill="var(--gold,var(--pri))"/>`).join('');
      const xs = (n2) => Array.from({ length: n2 }, (_, i) => `<g transform="translate(${-58 + i * 26} -24)"><rect width="22" height="22" rx="4" fill="var(--pri)"/><text x="11" y="16" text-anchor="middle" class="bx-t">x</text></g>`).join('');
      const ang = s.tilt ? 9 : 0; /* the lighter left pan rises */
      return `<div class="card bal"><svg viewBox="-150 -110 300 150" class="bal-svg" dir="ltr"><path d="M0 30L-18 40H18Z" fill="var(--ink-2)"/><path d="M0 -60V30" stroke="var(--ink-2)" stroke-width="4"/>
        <g transform="rotate(${ang} 0 -60)"><path d="M-120 -60H120" stroke="var(--ink)" stroke-width="4" stroke-linecap="round"/>
          <g transform="translate(-90 -10)"><path d="M-40 0H40" stroke="var(--ink)" stroke-width="3"/>${xs(Number.isInteger(s.L.a) ? s.L.a : 1)}<g transform="translate(-58 -30)">${Number.isInteger(s.L.b) && s.L.b > 0 ? box(s.L.b, 50) : ''}</g></g>
          <g transform="translate(90 -10)"><path d="M-40 0H40" stroke="var(--ink)" stroke-width="3"/><g transform="translate(-30 0)">${box(Math.min(16, Math.round(s.R)), 0)}</g></g></g></svg>
        <div class="bal-eq" dir="ltr"><span class="math">${eq}</span></div></div>
        <div class="ops ${o.alt ? 'alt' : ''}">${BOPS.map(([k, ar, en]) => `<button class="chip" data-op="${k}">${t(ar, en)}</button>`).join('')}<button class="chip" data-op="undo">${icon('back', 14)} ${t('تراجع', 'Undo')}</button></div>
        <p class="cap muted">${o.alt ? t('بديل السحب: قائمة العمليات أعلاه، والمعادلة تُقرأ بعد كل عملية.', 'Drag alternative: the operation list above; the equation is read after each step.') : t(`الحركات: ${a.length} · الأفضل: 2`, `Moves: ${a.length} · best: 2`)}</p>`; },
    wire(root, A) { root.querySelectorAll('[data-op]').forEach((b) => b.addEventListener('click', () => { const a = (A.get() || []).slice(); if (b.dataset.op === 'undo') a.pop(); else a.push(b.dataset.op); A.set(a); })); },
    ready: (a) => a && a.length,
    check(a) { const s = balState(a); if (s.tilt) return { r: 'bad', fb: t(`أزلت 3 من كفة واحدة فمال الميزان: صار ${M.m(`2${v('x')} ≠ 11`)}. ما تفعله بكفة تفعله بالأخرى.`, 'You took 3 off one pan only and the scale tipped: 2x ≠ 11. Whatever you do to one pan, do to the other.') };
      if (s.L.a === 1 && s.L.b === 0) return { r: 'ok' };
      if (s.L.b === 0 && s.L.a !== 1) return { r: 'form', fb: t(`${M.m(`${s.L.a}${v('x')} = ${s.R}`)} صحيحة، لكن ${M.m(v('x'))} لم يُعزل بعد: الهدف ${M.m(`${v('x')} = …`)}.`, `${s.L.a}x = ${s.R} is true, but x isn’t isolated yet.`) };
      return { r: 'bad', fb: t('ما زال في كفة x عدد. أزله من الكفتين معًا.', 'There’s still a number on x’s pan. Remove it from both pans.') }; },
    pre: { entered: ['−3'], correct: ['−3', '÷2'], wrong: ['−3L'], form: ['−3'] }, hints: [() => t('أزل الـ 3 من الكفتين أولًا.', 'Remove the 3 from both pans first.')],
    answer: () => M.m('x = 4'), why: () => M.m('2x + 3 = 11 → 2x = 8 → x = 4') };

  /* 13 · geometry manipulation (wave 3, built now for G9 geometry) */
  X.geometry = { n: 13, id: 'geometry_construct', wave: 3, stage: 'g9', ar: 'تحريك شكل هندسي', en: 'Move a shape',
    q: () => t(`مثلث قائم في ${M.m('B')} و${M.m('AB = 4')}. اسحب ${M.m('C')} حتى يصبح ${M.m(`tan Â = ${M.frac(3, 4)}`)}`, 'Right angle at B, AB = 4. Drag C until tan Â = 3/4'),
    ui(a, o) { const h = a ? a.h : 2; const s = 40, Ax = 40, By = 210, Bx = Ax + 4 * s, Cy = By - h * s; const hyp = Math.hypot(4, h);
      return `<div class="card geo"><svg viewBox="0 0 300 240" class="geo-svg" dir="ltr"><path d="M${Ax} ${By}L${Bx} ${By}L${Bx} ${Cy}Z" fill="color-mix(in srgb,var(--pri) 14%,transparent)" stroke="var(--pri)" stroke-width="3" stroke-linejoin="round"/>
        <path d="M${Bx - 14} ${By}V${By - 14}H${Bx}" fill="none" stroke="var(--ink)" stroke-width="1.5"/><path d="M${Ax + 26} ${By}A26 26 0 0 0 ${Ax + 26 * Math.cos(Math.atan(h / 4))} ${By - 26 * Math.sin(Math.atan(h / 4))}" fill="none" stroke="var(--gold,var(--pri))" stroke-width="2.5"/>
        <text x="${Ax - 14}" y="${By + 6}" class="pt-l">A</text><text x="${Bx + 8}" y="${By + 6}" class="pt-l">B</text><text x="${Bx + 10}" y="${Cy + 4}" class="pt-l">C</text>
        <text x="${(Ax + Bx) / 2}" y="${By + 22}" text-anchor="middle" class="ax-t">${dg(4)}</text><text x="${Bx + 10}" y="${(By + Cy) / 2 + 4}" class="ax-t">${dg(h.toFixed(2))}</text>
        <circle class="h-c" cx="${Bx}" cy="${Cy}" r="13" fill="var(--pri)" stroke="var(--paper)" stroke-width="3"/></svg>
        <div class="geo-read" dir="ltr"><span class="math">tan Â = ${M.frac('BC', 'AB')} = ${M.frac(dg(h.toFixed(2)), dg(4))} ≈ ${dg((h / 4).toFixed(2))}</span><span class="math muted">sin Â ≈ ${dg((h / hyp).toFixed(2))} · cos Â ≈ ${dg((4 / hyp).toFixed(2))}</span></div></div>
        ${o.alt ? `<label class="alt-in"><span class="cap muted">${t('بديل السحب: اكتب الطول BC', 'Drag alternative: type the length BC')}</span><input dir="ltr" data-alt value="${a ? a.h : ''}"></label>` : ''}`; },
    wire(root, A) { const svg = root.querySelector('.geo-svg'), hc = root.querySelector('.h-c'); drag(hc, (e) => { const [, y] = svgPt(svg, e, 300, 240); A.set({ h: Math.max(0.5, Math.min(4.6, Math.round((210 - y) / 40 * 100) / 100)) }, true); }, () => A.set(A.get()));
      const i = root.querySelector('[data-alt]'); i && i.addEventListener('change', () => { const val = ev(i.value); if (Number.isFinite(val)) A.set({ h: val }); }); },
    ready: () => true,
    check(a) { if (Math.abs(a.h - 3) <= 0.05) return a.h === 3 ? { r: 'ok' } : { r: 'form', fb: t(`${M.m(`BC = ${a.h}`)} داخل هامش السماح (± 0.05) فثُبّت على ${M.m('3')}. مقبول.`, `BC = ${a.h} is within tolerance (± 0.05), snapped to 3. Accepted.`), accept: true };
      if (Math.abs(a.h - 4) <= 0.05) return { r: 'bad', fb: t(`${M.m('BC = AB = 4')} يعطي ${M.m('tan Â = 1')} وزاوية ${M.m('45°')}. يبدو أنك جعلت الضلعين متساويين؛ نريد ${M.m(`${M.frac('BC', '4')} = ${M.frac(3, 4)}`)}.`, 'BC = AB = 4 gives tan Â = 1 (45°). We need BC/4 = 3/4.') };
      return { r: 'bad', fb: t(`${M.m(`tan Â = ${M.frac('BC', '4')}`)} ولتساوي ${F(3, 4)} يجب أن يكون ${M.m('BC = 3')}.`, 'tan Â = BC/4, so for 3/4, BC = 3.') }; },
    pre: { entered: { h: 2.5 }, correct: { h: 3 }, wrong: { h: 4 }, form: { h: 3.04 } }, hints: [() => t('الظل = المقابل ÷ المجاور.', 'tan = opposite ÷ adjacent.'), () => M.m(`${M.frac('BC', '4')} = ${M.frac(3, 4)}`)],
    answer: () => M.m('BC = 3, AC = 5'), why: () => t(`${M.m('AC = √(4² + 3²) = 5')}، فـ ${M.m(`sin Â = ${M.frac(3, 5)}`)} و${M.m(`cos Â = ${M.frac(4, 5)}`)}.`, 'AC = 5, so sin Â = 3/5 and cos Â = 4/5.') };

  /* 14 · find the error (Bac) */
  const FE = [[`f(${v('x')}) = (2${v('x')} + 1)<sup>3</sup>`, ''], [`f′(${v('x')}) = 3(2${v('x')} + 1)<sup>2</sup>`, 'err'], [`f′(${v('x')}) = 3(4${v('x')}<sup>2</sup> + 4${v('x')} + 1)`, ''], [`f′(${v('x')}) = 12${v('x')}<sup>2</sup> + 12${v('x')} + 3`, '']];
  X.finderr = { n: 14, id: 'find_error', wave: 1, stage: 'bac', ar: 'اكتشف الخطأ وصحّحه', en: 'Find the error', kp: true,
    q: () => t('في أي سطر الخطأ؟ ثم اكتب السطر الصحيح (بصيغة محلّلة)', 'Which line is wrong? Then write it correctly (factored form)'),
    ui(a, o) { a = a || {}; return `<ol class="fe">${FE.map((l, i) => `<li><button class="card fe-l ${a.line === i ? 'sel' : ''} ${this._badLine === i ? 'bad' : ''}" data-line="${i}"><span class="num fe-n">${dg(i + 1)}</span><span class="math" dir="ltr">${l[0]}</span></button></li>`).join('')}</ol>
      ${a.line !== undefined ? `<div class="fe-fix"><b class="h2">${t('السطر الصحيح', 'Corrected line')}</b><div class="ans2" dir="ltr"><span class="math">f′(<i>x</i>) = </span>${box(a.fix, true)}</div>${o.alt ? `<label class="alt-in"><span class="cap muted">${t('أو اكتب بلوحة الهاتف', 'Or type with the phone keyboard')}</span><input dir="ltr" data-alt value="${a.fix || ''}"></label>` : ''}</div>` : ''}`; },
    wire(root, A) { root.querySelectorAll('[data-line]').forEach((b) => b.addEventListener('click', () => A.set({ line: Number(b.dataset.line), fix: (A.get() || {}).fix || '' })));
      const i = root.querySelector('[data-alt]'); i && i.addEventListener('change', () => A.set(Object.assign({}, A.get(), { fix: i.value.trim() }))); },
    key(a, k) { a = a || {}; return Object.assign({}, a, { fix: typeKey(a.fix || '', k) }); }, kpWhen: (a) => a && a.line !== undefined,
    ready: (a) => a && a.line !== undefined && (a.line !== 1 || a.fix),
    check(a) { this._badLine = undefined; if (a.line !== 1) { this._badLine = a.line; return { r: 'bad', fb: a.line === 3 ? t(`السطر 4 نشرٌ صحيح للسطر 3: ${M.m('3(4x² + 4x + 1) = 12x² + 12x + 3')}. الخطأ قبله، فالخطأ ينتقل إلى ما بعده.`, 'Line 4 correctly expands line 3. The error is earlier and carries forward.') : t('هذا السطر صحيح بذاته. ابحث عن أول سطر يتغير فيه المعنى.', 'This line is right in itself. Find the first line where the meaning changes.') }; }
      if (!same(a.fix, '6(2x+1)^2')) return { r: 'bad', fb: t(`المشتق ${M.m(pp(a.fix))} لا يساوي مشتق ${M.m(`(2${v('x')} + 1)<sup>3</sup>`)}. قاعدة السلسلة: ${M.m(`(u<sup>3</sup>)′ = 3u<sup>2</sup> · u′`)} و${M.m(`u′ = 2`)}.`, 'Not the derivative. Chain rule: (u³)′ = 3u²·u′ with u′ = 2.') };
      return /^(6\(2x\+1\)\^2|\(2x\+1\)\^2\*?6|6\(1\+2x\)\^2|\(1\+2x\)\^2\*?6)$/.test(a.fix.replace(/\s/g, '').replace(/−/g, '-')) ? { r: 'ok' } : { r: 'form', fb: t(`${M.m(pp(a.fix))} تساوي ${M.m(`6(2${v('x')} + 1)<sup>2</sup>`)}، لكن السؤال يطلب الصيغة المحلّلة: تُظهر عامل السلسلة 2 وتسهّل دراسة الإشارة.`, `${pp(a.fix)} is equal, but the question wants the factored form: it shows the chain factor and makes the sign easy.`) }; },
    pre: { entered: { line: 1, fix: '6(2x+1)^' }, correct: { line: 1, fix: '6(2x+1)^2' }, wrong: { line: 3, fix: '' }, form: { line: 1, fix: '24x^2+24x+6' } }, hints: [() => t('تابع مركب: ما مشتق ما داخل القوس؟', 'A composite: what is the derivative of the inside?'), () => M.m(`(u<sup>n</sup>)′ = n·u<sup>n−1</sup>·u′`)],
    answer: () => M.m(`f′(${v('x')}) = 6(2${v('x')} + 1)<sup>2</sup>`), why: () => t('نسي السطر 2 ضرب المشتق الداخلي 2.', 'Line 2 forgot the inner derivative 2.') };

  /* 15 · step builder (Bac): every step is checked for equivalence and progress */
  const SB = { goal: 'x=3', steps: { 'ln(x(x-2))=ln3': 1, 'x(x-2)=3': 2, 'x^2-2x-3=0': 3, '(x-3)(x+1)=0': 4, 'x=3': 6, 'x=-1': 5 }, misc: { 'ln(2x-2)=ln3': 'sum', '2x-2=3': 'sum', '2x^2-4x-6=0': 'noprog' } };
  const norm = (s) => s.replace(/\s/g, '').replace(/−/g, '-').replace(/ln3/g, 'ln3').replace(/ln\(3\)/g, 'ln3');
  X.steps = { n: 15, id: 'step_builder', wave: 2, stage: 'bac', ar: 'بناء الحل خطوة بخطوة', en: 'Step builder', kp: true,
    q: () => t(`حلّ في ${M.m(']2 , +∞[')}: ${M.m(`ln ${v('x')} + ln(${v('x')} − 2) = ln 3`)}`, 'Solve on ]2, +∞[: ln x + ln(x − 2) = ln 3'),
    ui(a, o) { a = a || { done: [], cur: '' }; return `<ol class="sb">${a.done.map((s, i) => `<li class="card sb-ok"><span class="num">${dg(i + 1)}</span><span class="math grow" dir="ltr">${pp(s)}</span>${icon('check', 18)}</li>`).join('')}
      <li class="card sb-cur ${this._st ? 'sb-' + this._st : ''}"><span class="num">${dg(a.done.length + 1)}</span><span class="grow">${box(a.cur, true, t('الخطوة التالية', 'Next step'))}</span></li></ol>
      ${o.alt ? `<label class="alt-in"><span class="cap muted">${t('أو اكتب الخطوة بلوحة الهاتف', 'Or type the step with the phone keyboard')}</span><input dir="ltr" data-alt value="${a.cur}"></label>` : ''}
      <p class="cap muted">${t('كل خطوة يفحصها المحرك: هل تكافئ ما قبلها؟ وهل تقرّبك من الهدف؟', 'The engine checks every step: equivalent to the last? Closer to the goal?')}</p>`; },
    wire(root, A) { const i = root.querySelector('[data-alt]'); i && i.addEventListener('change', () => A.set(Object.assign({}, A.get() || { done: [] }, { cur: i.value.trim() }))); },
    key(a, k) { a = a || { done: [], cur: '' }; return { done: a.done, cur: typeKey(a.cur, k) }; },
    ready: (a) => a && a.cur, checkLabel: t('افحص الخطوة', 'Check step'),
    check(a) { const s = norm(a.cur), lvl = SB.steps[s];
      if (lvl) { if (s === 'x=-1') return { r: 'bad', fb: t(`${M.m('x = −1')} حل للمعادلة الجبرية، لكنه خارج المجال ${M.m(']2 , +∞[')}: ${M.m('ln(−1)')} غير معرّف. يُرفض.`, 'x = −1 solves the algebra but lies outside ]2, +∞[: ln(−1) is undefined. Rejected.') };
        if (s === 'x=3' && a.done.length < 3) return { r: 'form', head: t('النتيجة وحدها لا تكفي', 'The result alone isn’t enough'), fb: t('هذا التمرين يطلب الحل خطوة بخطوة: اكتب أول خطوة تكافئ المعادلة.', 'This exercise asks for the steps: write the first step that is equivalent to the equation.') };
        a.done = a.done.concat(a.cur); a.cur = ''; return s === 'x=3' ? { r: 'ok' } : { r: 'step', fb: t('خطوة مكافئة وتقرّبك من الهدف. تابع.', 'Equivalent and closer to the goal. Keep going.') }; }
      if (SB.misc[s] === 'sum') return { r: 'bad', fb: t(`هذه الخطوة لا تكافئ السابقة: ${M.m('ln a + ln b = ln(ab)')} لا ${M.m('ln(a + b)')}. إجابتك تعني ${M.m('ln(2x − 2)')}، وعند ${M.m('x = 3')} تعطي ${M.m('ln 4 ≠ ln 3')}.`, 'Not equivalent: ln a + ln b = ln(ab), not ln(a + b). At x = 3 yours gives ln 4 ≠ ln 3.') };
      if (SB.misc[s] === 'noprog') return { r: 'form', head: t('مكافئة، لكنها لا تتقدّم', 'Equivalent, but no progress'), fb: t('خطوة مكافئة فعلًا (ضربت في 2)، لكنها لا تقرّبك من الهدف. جرّب التحليل إلى جداء.', 'Equivalent (you multiplied by 2), but no closer to the goal. Try factoring.') };
      return { r: 'bad', fb: t('لم يستطع المحرك ربط هذه الخطوة بالسابقة. تحقق منها بتعويض قيمة.', 'The engine couldn’t link this step to the previous one. Check it by substituting a value.') }; },
    pre: { entered: { done: ['ln(x(x-2))=ln3', 'x(x-2)=3'], cur: 'x^2-2x-3=0' }, correct: { done: ['ln(x(x-2))=ln3', 'x(x-2)=3', 'x^2-2x-3=0', '(x-3)(x+1)=0'], cur: 'x=3' }, wrong: { done: [], cur: 'ln(2x-2)=ln3' }, form: { done: ['ln(x(x-2))=ln3', 'x(x-2)=3', 'x^2-2x-3=0'], cur: '2x^2-4x-6=0' } },
    hints: [() => M.m('ln a + ln b = ln(ab)'), () => t('ثم: لوغاريتمان متساويان ⟺ ما داخلهما متساوٍ.', 'Then: equal logs ⟺ equal insides.'), () => M.m('x² − 2x − 3 = (x − 3)(x + 1)')],
    answer: () => M.m('x = 3'), why: () => t(`${M.m('x = −1')} يُرفض لأنه خارج مجموعة التعريف. تحقق: ${M.m('ln 3 + ln 1 = ln 3')}.`, 'x = −1 is rejected (outside the domain). Check: ln 3 + ln 1 = ln 3.') };

  /* 16 · choose the method */
  X.strategy = { n: 16, id: 'choose_strategy', wave: 1, stage: 'g9', ar: 'اختر الطريقة', en: 'Choose the method',
    q: () => t(`حلّ ${M.m(`(${v('x')} − 2)(${v('x')} + 5) = 0`)}. أي طريقة تختار؟`, 'Solve (x − 2)(x + 5) = 0. Which method?'),
    list: () => [t('خاصية الجداء الصفري: كل عامل = 0', 'Zero-product property: each factor = 0'), t(`النشر ثم الحل: ${M.m(`${v('x')}<sup>2</sup> + 3${v('x')} − 10 = 0`)}`, 'Expand, then solve x² + 3x − 10 = 0'), t(`القسمة على ${M.m(`(${v('x')} − 2)`)}`, 'Divide by (x − 2)')],
    ui(a) { a = a || {}; return `${optsUI(this.list(), a.m, { seed: 3 })}${a.m === 0 ? `<div class="card ruled fade st-cont"><div class="fl"><span>${M.m(`${v('x')} − 2 = 0`)} ${t('أو', 'or')} ${M.m(`${v('x')} + 5 = 0`)}</span></div><div class="fl"><span>${M.m(`${v('x')} = 2`)} ${t('أو', 'or')} ${M.m(`${v('x')} = −5`)}</span></div></div>` : ''}`; },
    wire(root, A) { root.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => A.set({ m: Number(o.dataset.i) }))); },
    ready: (a) => a && a.m !== undefined,
    check(a) { return [{ r: 'ok' }, { r: 'form', fb: t('طريقة صحيحة لكنها أطول: الجداء جاهز، والنشر يضيّع هديته. تُقبل، ونقترح الأقصر.', 'Valid but longer: the product is ready-made, and expanding throws that away. Accepted; we suggest the shorter one.'), accept: true },
      { r: 'bad', fb: t(`القسمة على ${M.m('(x − 2)')} تفترض ${M.m('x ≠ 2')}، فتضيع الحل ${M.m('x = 2')}. لا نقسم على عبارة قد تساوي صفرًا.`, 'Dividing by (x − 2) assumes x ≠ 2, losing the solution x = 2. Never divide by something that may be zero.') }][a.m]; },
    pre: { entered: { m: 0 }, correct: { m: 0 }, wrong: { m: 2 }, form: { m: 1 } }, hints: [() => t('جداء يساوي صفرًا: متى يحدث ذلك؟', 'A product equals zero: when does that happen?')],
    answer: () => M.m('x = 2 or x = −5'), why: () => t('الجداء معدوم ⟺ أحد عوامله معدوم.', 'A product is zero ⟺ one factor is zero.') };

  EM.EX = X;
  /* Round 3 · the full hint ladder of EDUCATIONAL_STRATEGY §6.4 for every type:
     1 nudge · 2 strategy · 3 worked step · 4 full solution (why + answer). Reaching rung 4 means the item is not counted
     correct and a twin follows. Rungs 1–3 are written per item below; rung 4 comes from the item's why() and answer(). */
  const xx = v('x');
  const LAD = {
    choice: [() => t('انظر إلى آخر رقم في 15 وفي 25. ماذا تلاحظ؟', 'Look at the last digit of 15 and 25. What do you notice?'), () => t('ابحث عن القاسم المشترك الأكبر للعددين، ثم اقسم البسط والمقام عليه.', 'Find the GCD of the two numbers, then divide top and bottom by it.'), () => t(`${M.m('15 = 3 × 5')} و${M.m('25 = 5 × 5')}، إذن القاسم المشترك الأكبر ${M.m('5')}.`, '15 = 3 × 5 and 25 = 5 × 5, so the GCD is 5.')],
    tf: [() => t(`جرّب قيمة سهلة: ${M.m(`${xx} = 1`)}. هل الطرفان متساويان؟`, 'Try an easy value: x = 1. Are both sides equal?'), () => t(`قارن مع خاصية الجداء ${M.m('ln(ab) = ln a + ln b')}.`, 'Compare with the product rule ln(ab) = ln a + ln b.'), () => t(`عند ${M.m(`${xx} = 1`)}: ${M.m('ln 2 ≈ 0.69')}، بينما ${M.m('2 ln 1 = 0')}. إذن المساواة لا تتحقق دائمًا.`, 'At x = 1: ln 2 ≈ 0.69, while 2 ln 1 = 0. So it does not always hold.')],
    input: [() => t('ما أكبر عدد يقسم 18 و24 معًا؟', 'What is the largest number dividing 18 and 24?'), () => t('اقسم البسط والمقام على القاسم المشترك الأكبر مرة واحدة.', 'Divide top and bottom by the GCD, once.'), () => t(`${M.m('gcd(18, 24) = 6')}، و${M.m('18 ÷ 6 = 3')}. بقي المقام.`, 'gcd(18, 24) = 6, and 18 ÷ 6 = 3. Now the bottom.')],
    blanks: [() => M.m('(a + b)<sup>2</sup> = a<sup>2</sup> + 2ab + b<sup>2</sup>'), () => t(`هنا ${M.m(`a = ${xx}`)} و${M.m('b = 3')}. عوّض في كل حد.`, 'Here a = x and b = 3. Substitute in each term.'), () => M.m(`2ab = 2 × ${xx} × 3 = 6${xx}`)],
    order: [() => t(`اجمع ${M.m(xx)} في طرف واحد أولًا.`, 'Gather x on one side first.'), () => t(`أضف ${M.m(xx)} إلى الطرفين، ثم اطرح 5 من الطرفين، ثم اقسم على معامل ${M.m(xx)}.`, 'Add x to both sides, then subtract 5, then divide by the coefficient of x.'), () => M.m(`3${xx} + 5 + ${xx} = 11 − ${xx} + ${xx} → 4${xx} + 5 = 11`)],
    match: [() => M.m(`(${xx}<sup>n</sup>)′ = n${xx}<sup>n−1</sup>`), () => t(`اكتب ${F(1, xx)} بالشكل ${M.m(`${xx}<sup>−1</sup>`)} وطبّق القاعدة نفسها، وتذكّر أن ${M.m(`(ln ${xx})′ = ${M.frac(1, xx)}`)}.`, 'Write 1/x as x⁻¹ and use the same rule; remember (ln x)′ = 1/x.'), () => M.m(`(${M.frac(1, xx)})′ = (${xx}<sup>−1</sup>)′ = −${xx}<sup>−2</sup> = −${M.frac(1, `${xx}<sup>2</sup>`)}`)],
    categorize: [() => t(`هل ${M.m('√9')} عدد صحيح؟`, 'Is √9 a whole number?'), () => t('العدد العادي يُكتب نسبة عددين صحيحين. الجذر التربيعي لعدد صحيح ليس مربعًا تامًا ليس عاديًا.', 'A rational number is a ratio of two integers. The square root of a whole number that is not a perfect square is irrational.'), () => t(`${M.m('√9 = 3 = 3/1')} عادي، أما ${M.m('√2')} و${M.m('√5')} فلا يساويان أي كسر.`, '√9 = 3 = 3/1 is rational; √2 and √5 equal no fraction.')],
    numline: [() => t('الإشارة السالبة: يسار الصفر.', 'Minus: left of zero.'), () => t(`قسّم المسافة بين ${M.m('0')} و${M.m('−1')} إلى أربعة أجزاء متساوية.`, 'Split the gap between 0 and −1 into four equal parts.'), () => t(`${M.m(`−${M.frac(3, 4)} = −0.75`)}: ثلاثة أجزاء من أربعة على الطريق من ${M.m('0')} إلى ${M.m('−1')}.`, '−3/4 = −0.75: three parts out of four on the way from 0 to −1.')],
    plot: [() => t('الإحداثي الأول أفقي، والثاني عمودي.', 'The first coordinate is horizontal, the second vertical.'), () => t(`من المبدأ: تحرّك على محور ${M.m(xx)} بمقدار الإحداثي الأول، ثم على محور ${M.m('y')} بمقدار الثاني.`, 'From the origin: move along x by the first coordinate, then along y by the second.'), () => t(`${M.m('A(2, −1)')}: خطوتان يمينًا، ثم خطوة إلى الأسفل.`, 'A(2, −1): two steps right, then one step down.')],
    graph: [() => t(`أين يقطع المستقيم محور ${M.m('y')}؟`, 'Where does the line cross the y-axis?'), () => t(`${M.m('p')} هي قيمة ${M.m('y')} عند ${M.m(`${xx} = 0`)}، و${M.m(`m = ${M.frac('Δy', 'Δx')}`)}.`, 'p is y at x = 0, and m = Δy/Δx.'), () => M.m(`p = 1, m = ${M.frac('5 − 1', '2 − 0')} = 2`)],
    fraction: [() => t('المقام = عدد الأجزاء المتساوية.', 'The denominator = the number of equal parts.'), () => t('اكتب الكسر في أبسط صورة أولًا؛ مقامه هو أقل عدد ممكن من الأجزاء.', 'Write the fraction in simplest form first; its denominator is the fewest parts.'), () => t(`${F(3, 4)} في أبسط صورة، فالشريط ${M.m('4')} أجزاء.`, '3/4 is already simplest, so the bar has 4 parts.')],
    balance: [() => t('أزل الـ 3 من الكفتين أولًا.', 'Remove the 3 from both pans first.'), () => t('ما تفعله بكفة تفعله بالأخرى: اطرح أولًا، ثم اقسم.', 'Whatever you do to one pan, do to the other: subtract first, then divide.'), () => M.m(`2${xx} + 3 − 3 = 11 − 3 → 2${xx} = 8`)],
    geometry: [() => t('الظل = المقابل ÷ المجاور.', 'tan = opposite ÷ adjacent.'), () => t(`المقابل للزاوية ${M.m('Â')} هو ${M.m('BC')}، والمجاور ${M.m('AB = 4')}.`, 'Opposite Â is BC; adjacent is AB = 4.'), () => M.m(`${M.frac('BC', '4')} = ${M.frac(3, 4)} → BC = 3`)],
    finderr: [() => t('تابع مركب: ما مشتق ما داخل القوس؟', 'A composite: what is the derivative of the inside?'), () => t(`${M.m('(u<sup>n</sup>)′ = n·u<sup>n−1</sup>·u′')} مع ${M.m(`u = 2${xx} + 1`)}.`, '(uⁿ)′ = n·uⁿ⁻¹·u′ with u = 2x + 1.'), () => M.m(`u′ = 2, (u<sup>3</sup>)′ = 3u<sup>2</sup> · 2`)],
    steps: [() => M.m('ln a + ln b = ln(ab)'), () => t('لوغاريتمان متساويان ⟺ ما داخلهما متساوٍ، ثم تحقّق من مجموعة التعريف.', 'Equal logs ⟺ equal insides; then check the domain.'), () => M.m(`${xx}(${xx} − 2) = 3 → ${xx}<sup>2</sup> − 2${xx} − 3 = 0 → (${xx} − 3)(${xx} + 1) = 0`)],
    strategy: [() => t('جداء يساوي صفرًا: متى يحدث ذلك؟', 'A product equals zero: when does that happen?'), () => t('لا حاجة إلى النشر: الجداء معدوم إذا انعدم أحد عوامله.', 'No need to expand: a product is zero when one factor is zero.'), () => M.m(`${xx} − 2 = 0 or ${xx} + 5 = 0`)],
  };
  Object.keys(LAD).forEach((k) => { if (X[k]) X[k].ladder = LAD[k]; });
  X.match.answer = () => `<span class="col" style="gap:2px">${PAIRS.map((pp) => M.m(`${pp[0]} → ${pp[1]}`)).join('')}</span>`;
  const RUNGS = [['إشارة', 'Nudge'], ['استراتيجية', 'Strategy'], ['خطوة محلولة', 'Worked step'], ['الحل الكامل', 'Full solution']];
  EM.EX_RUNGS = RUNGS;

  const ORDER = ['choice', 'tf', 'input', 'blanks', 'order', 'match', 'categorize', 'numline', 'plot', 'graph', 'fraction', 'balance', 'geometry', 'finderr', 'steps', 'strategy'];

  /* ================= the screen ================= */
  EM.screen('ex', { title: 'تمرين (أي نوع، أي حالة)', group: 'exercises', jump: false,
    render: (p) => { const T = X[p.type] || X.input; EM.forceStage(T.stage);
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button>
        <div class="grow"><b class="h2">${t(T.ar, T.en)}</b><div class="cap muted">${t(`النوع ${T.n} · الموجة ${T.wave}`, `Type ${T.n} · wave ${T.wave}`)} · <span dir="ltr">${T.id}</span></div></div>
        <button class="iconbtn ex-alt ${p.state === 'alt' ? 'on' : ''}" aria-pressed="${p.state === 'alt'}" aria-label="${t('وضع الوصول', 'Accessible mode')}">${icon('access', 22)}</button><button class="iconbtn pl-hint" aria-label="${t('تلميح', 'Hint')}" disabled>${icon('hint', 22)}</button></header>
        <div class="body pl-body"><div class="qtext">${T.q()}</div><div class="ex-area"></div><div class="ex-hints"></div></div>
        <div class="pl-foot"><div class="pl-fb" hidden role="status" aria-live="polite"></div><div class="pl-kp"></div><div class="pl-act"><div class="pl-comp"></div>${btn(t('تحقّق', 'Check'), { attrs: 'data-check disabled' })}</div></div>`; },
    mount(el, p) {
      const T = X[p.type] || X.input; const st = p.state || 'empty'; let alt = st === 'alt', a = null, tries = 0, hintN = 0, phase = 'answer', solved = false;
      T._mark = null; T._bad = []; T._badLine = undefined; T._fbu = undefined; T._st = null;
      const area = el.querySelector('.ex-area'), fb = el.querySelector('.pl-fb'), kpEl = el.querySelector('.pl-kp'), check = el.querySelector('[data-check]'), hintB = el.querySelector('.pl-hint'), hints = el.querySelector('.ex-hints');
      const comp = EM.companion.mount(el.querySelector('.pl-comp'), { size: 58, bubble: true });
      const ready = () => (T.ready ? !!T.ready(a) : a !== null && a !== undefined && a !== '');
      const setCheck = (on, label) => { check.disabled = !on; check.querySelector('span').textContent = label || T.checkLabel || t('تحقّق', 'Check'); };
      const A = { get: () => a, set(nv, quiet) { if (phase === 'done') return; a = nv; if (!quiet || !area.querySelector('svg')) draw(); else draw(true); if (fb.dataset.k === 'bad' || fb.dataset.k === 'form') { fb.hidden = true; fb.dataset.k = ''; } setCheck(ready()); } };
      function draw(soft) { area.innerHTML = T.ui(a, { alt }); T.wire(area, A); if (!soft) EM.ui.bind(area);
        const showKp = T.kp && (!T.kpWhen || T.kpWhen(a)) && phase !== 'done';
        if (showKp && !kpEl.querySelector('.kp2')) EM.ui.bindKp2(kpEl, { slots: T.slots, onKey: (k) => { if (k === 'redraw') return draw(); A.set(T.key(a, k)); } });
        if (!showKp) kpEl.innerHTML = ''; }
      function feedback(kind, html, head2) {
        fb.hidden = false; fb.dataset.k = kind; fb.className = `pl-fb ${kind === 'ok' ? 'ok' : kind === 'form' ? 'form' : kind === 'na' ? 'neutral' : kind === 'step' ? 'ok' : 'bad'}`;
        const head = { ok: EM.companion.line('correct'), bad: tries > 1 ? t('لنصلحها لاحقًا', 'We’ll fix it later') : t('ليس بعد', 'Not yet'), form: t('القيمة صحيحة، والشكل لا', 'Right value, not the asked form'), na: t('لا ينطبق هنا', 'Not applicable here'), step: t('خطوة صحيحة', 'Valid step') }[kind]; const hd = head2 || head;
        fb.innerHTML = `<div class="row" style="gap:12px;align-items:flex-start">${kind === 'form' || kind === 'na' ? `<span class="fb-orb">${icon(kind === 'na' ? 'info' : 'pencil', 22)}</span>` : EM.ui.mark(kind === 'ok' || kind === 'step')}<div class="grow"><b class="h2">${hd}</b><div class="b2">${html}</div></div></div>`;
        EM.anim(fb, [{ transform: 'translateY(30px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 300, easing: 'cubic-bezier(.2,1.3,.4,1)' });
      }
      const whyLine = () => (T.why ? `<details class="why"><summary>${t('لماذا؟', 'Why?')}</summary>${T.why()}</details>` : '');
      function verdict() {
        const r = T.check(a); draw();
        if (r.r === 'ok' || (r.r === 'form' && r.accept)) { phase = 'done'; EM.feedback('correct'); feedback('ok', (r.fb ? `<div>${r.fb}</div>` : '') + (solved ? `<div class="cap muted">${t('رأيت الحل الكامل، فلا تُحسب هذه صحيحة في الإتقان. تعود المهارة لاحقًا بسؤال توأم بأرقام جديدة.', 'You saw the full solution, so this does not count toward mastery. The skill comes back later as a twin with new numbers.')}</div>` : '') + whyLine()); setCheck(true, t('تابع', 'Continue')); check.dataset.next = 1; kpEl.innerHTML = ''; return; }
        if (r.r === 'step') { EM.feedback('correct'); feedback('step', r.fb); setCheck(false); return; }
        if (r.r === 'form') { EM.feedback('tap'); feedback('form', r.fb + `<div class="cap muted">${t('لا تُحسب خطأ؛ أعد كتابتها بالشكل المطلوب.', 'Not counted as a mistake; rewrite it in the asked form.')}</div>`, r.head);
          setCheck(true, t('أعد الكتابة', 'Rewrite')); check.dataset.retry = 1; return; }
        tries++; EM.feedback('wrong'); hintB.disabled = false;
        if (tries === 1) { feedback('bad', `<b>${t('هذا ما تعنيه إجابتك:', 'What your answer means:')}</b> ${r.fb || ''}`); setCheck(true, t('حاول مرة أخرى', 'Try again')); check.dataset.retry = 1; }
        else { phase = 'done'; feedback('bad', `${r.fb || ''}<div class="sol">${t('الإجابة:', 'Answer:')} ${T.answer()}</div>${whyLine()}<div class="cap muted">${t('يعود إليك سؤال مثله بأرقام جديدة في جولة الإصلاح.', 'A similar question with new numbers returns in the fix round.')}</div>`); setCheck(true, t('تابع', 'Continue')); check.dataset.next = 1; }
      }
      function hint() { if (check.dataset.retry) { delete check.dataset.retry; fb.hidden = true; setCheck(ready()); }
        const L = T.ladder || (T.hints || []).slice(0, 3); if (!L.length) return; hintN = Math.min(hintN + 1, 4); if (hintN === 4) solved = true;
        const body = (k) => k < 3 ? (L[k] ? L[k]() : '') : `${T.why ? `<div>${T.why()}</div>` : ''}<div class="sol">${t('الإجابة:', 'Answer:')} ${T.answer()}</div><div class="cap muted">${t('بعد الحل الكامل لا يُحسب هذا السؤال صحيحًا، وتعود المهارة إليك لاحقًا بسؤال توأم بأرقام جديدة في المراجعة.', 'After the full solution this item is not counted correct; the skill comes back later as a twin with new numbers in review.')}</div>`;
        hints.innerHTML = `<div class="card hintcard" role="region" aria-label="${t('سلّم التلميحات', 'Hint ladder')}"><div class="row" style="gap:8px">${icon('hint', 18)}<b class="h2 grow">${t('تلميحات', 'Hints')}</b><span class="cap muted num">${dg(hintN)}/${dg(4)}</span></div>
          <ol class="ladder">${RUNGS.slice(0, hintN).map(([ra, re], k) => `<li class="b1 ${k === 3 ? 'full' : ''}"><span class="tag">${t(ra, re)}</span> ${body(k)}</li>`).join('')}</ol>
          <p class="cap muted" style="margin:4px 0 0">${hintN < 3 ? t('التلميحات مجانية. الإجابة بعدها لا تُحسب «من أول مرة».', 'Hints are free. An answer after a hint doesn’t count as “first try”.') : hintN === 3 ? t('الدرجة التالية تعرض الحل كاملًا، وعندها لا يُحسب السؤال صحيحًا.', 'The next rung shows the full solution; then the item is not counted correct.') : ''}</p></div>`;
        hintB.setAttribute('aria-label', hintN < 4 ? t(`التلميح التالي: ${RUNGS[hintN][0]}`, `Next hint: ${RUNGS[hintN][1]}`) : t('لا تلميحات أخرى', 'No more hints'));
        if (hintN >= 4) hintB.disabled = true; comp.set('hint');
        /* the newest rung is the one to read: bring it above the keypad */
        const last = hints.querySelector('.ladder li:last-child'); if (last) setTimeout(() => { const card = hints.querySelector('.hintcard'); (card || last).scrollIntoView({ block: 'end', behavior: EM.state.motion === 'reduced' ? 'auto' : 'smooth' }); }, 80); }
      check.addEventListener('click', () => { if (check.dataset.next) { delete check.dataset.next; EM.back(); return; }
        if (check.dataset.retry) { delete check.dataset.retry; fb.hidden = true; T._mark = null; T._bad = []; T._badLine = undefined; T._fbu = undefined; draw(); setCheck(ready()); return; } verdict(); });
      hintB.addEventListener('click', () => { EM.feedback('tap'); hint(); });
      el.querySelector('.ex-alt').addEventListener('click', (e) => { alt = !alt; e.currentTarget.classList.toggle('on', alt); e.currentTarget.setAttribute('aria-pressed', alt); EM.feedback('tap'); draw(); });
      /* review states */
      const preset = (k) => (T.pre && T.pre[k] !== undefined && T.pre[k] !== null ? JSON.parse(JSON.stringify(T.pre[k])) : null);
      if (st === 'form' && T.noForm) { draw(); feedback('na', T.formNote ? T.formNote() : ''); setCheck(false); }
      else if (st === 'entered' || st === 'alt') { a = preset('entered'); draw(); setCheck(ready()); }
      else if (st === 'correct' || st === 'wrong' || st === 'form') { a = preset(st); draw(); verdict(); }
      else if (st === 'hint') { a = preset('wrong'); draw(); verdict(); for (let k = 0; k < Math.min(4, Number(p.rungs) || 3); k++) hint(); }
      else { draw(); setCheck(false); }
      return () => comp.destroy();
    } });

  /* ================= catalogue ================= */
  EM.screen('ex-catalogue', { title: 'كتالوج التفاعلات (16 نوعًا × 7 حالات)', group: 'exercises',
    render: () => `${ui.status()}${ui.top({ title: t('أنواع التفاعل', 'Interaction types'), sub: t('الموجتان 1–2 (§6.1) وتحريك الأشكال · كل نوع بحالاته السبع', 'Waves 1–2 (§6.1) and shape moving · every type in its 7 states') })}<div class="body">
      <div class="card b2 cat-note">${t('افتح أي حالة مباشرة. داخل التمرين: زر الوصول يبدّل البديل، و«تحقّق» يمر بالحالات طبيعيًا. الأرقام المشرقية للعرض فقط (D-007).', 'Open any state directly. Inside: the accessibility button switches to the alternative, and Check walks the states naturally. Eastern digits are display-only (D-007).')}</div>
      <div class="col" style="gap:8px">${ORDER.map((k) => { const T = X[k]; return `<div class="card cat-row"><div class="row"><span class="un num">${T.n}</span><span class="grow"><b class="b1">${t(T.ar, T.en)}</b><br><span class="cap muted">${t('الموجة', 'Wave')} ${T.wave} · ${T.stage === 'bac' ? t('بكالوريا', 'Bac') : t('التاسع', 'G9')} · <span dir="ltr">${T.id}</span></span></span></div>
        <div class="cat-st">${STATES.map(([s, a2, e]) => `<button class="chip" data-go="ex" data-params='{"type":"${k}","state":"${s}"}'>${t(a2, e)}</button>`).join('')}</div></div>`; }).join('')}</div></div>`, });

  const css = document.createElement('style');
  css.textContent = `
  .mpc.bad::after,.dz2.bad::after{content:'✗';margin-inline-start:6px;color:var(--red);font-weight:700}
  .kp2{padding:4px 12px 0}.kp2-tabs{display:flex;gap:4px;margin-bottom:6px;overflow-x:auto;scrollbar-width:none}.kp2-t{flex:none;min-height:44px;padding:0 12px;border-radius:12px;font:600 calc(var(--fs)*13px) Inter;color:var(--ink-2);background:var(--paper);box-shadow:inset 0 0 0 1px var(--line)}
  .kp2-t.on{background:var(--pri);color:var(--on-pri)}.kp2-t.dig{margin-inline-start:auto;font-family:"Plex Arabic",Inter}
  .kp2-keys{display:grid;grid-template-columns:repeat(4,1fr);gap:6px}.kp2-keys .kp-k{min-height:46px;font-size:calc(var(--fs)*20px)}.kp2-keys .kp-k sup{font-size:.6em}
  .kt-fr{display:flex;flex-direction:column;align-items:center;gap:2px}.kt-fr i{width:14px;height:10px;border:2px solid currentColor;border-radius:2px;display:block}.kt-fr b{width:20px;height:2px;background:currentColor;display:block}
  .ans2{display:flex;justify-content:center;align-items:center;gap:6px;margin:14px 0;flex-wrap:wrap}.slot2{min-width:120px;min-height:56px;padding:4px 14px;border-radius:14px;background:var(--paper);box-shadow:inset 0 0 0 2px var(--line);font-size:calc(var(--fs)*26px);display:inline-grid;place-items:center}
  .slot2.on{box-shadow:inset 0 0 0 2.5px var(--pri)}.slot2 .math{font-size:1em}.ph{color:var(--ink-2)}.blank-eq{display:flex;align-items:center;justify-content:center;flex-wrap:wrap;gap:6px;font-size:calc(var(--fs)*22px)}.blank-eq .slot2{min-width:64px;font-size:calc(var(--fs)*22px)}
  .alt-in{display:flex;flex-direction:column;gap:4px;margin-top:10px;min-width:0}.alt-in input{width:100%;box-sizing:border-box}.alt-in input,.nin{min-height:48px;border-radius:12px;border:2px solid var(--line);background:var(--paper);color:var(--ink);font:600 calc(var(--fs)*18px) Inter;padding:0 12px}
  .alt-row{display:grid;grid-template-columns:1fr 1fr;gap:8px}.alt-cat{gap:6px}.alt-cat .chip{min-height:44px}
  .tf{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px}.tfb{min-height:64px;font:700 calc(var(--fs)*18px) var(--font-display)}.tfb.sel{box-shadow:inset 0 0 0 2.5px var(--pri) !important}.tf-why{display:block;margin:6px 0}
  .mp{display:grid;grid-template-columns:1fr 1fr;gap:10px}.mpc{min-height:56px;width:100%;display:flex;align-items:center;justify-content:center;gap:8px;font-size:calc(var(--fs)*20px);position:relative}.mpc.sel{box-shadow:inset 0 0 0 2.5px var(--pri) !important}.mpc.done{opacity:.85;background:color-mix(in srgb,var(--pri) 10%,var(--paper)) !important}.mpc.bad{box-shadow:inset 0 0 0 2.5px var(--red) !important}.mp-n{font-size:calc(var(--fs)*15px);color:var(--ink);font-weight:700}
  .dz2{font-size:calc(var(--fs)*19px);min-height:48px}.dz2.picked{outline:3px solid var(--pri);outline-offset:2px}.dz2.bad{box-shadow:inset 0 0 0 2px var(--red) !important;color:var(--red)}
  .ladder{padding-inline-start:0;list-style:none;display:flex;flex-direction:column;gap:8px;margin:8px 0}.ladder .tag{margin-inline-end:6px}.ladder li.full{border-top:1px dashed var(--line);padding-top:8px}.nl{padding:8px !important}.nl-svg{width:100%;display:block;touch-action:none}.nl-t{font:600 13px Inter;fill:var(--ink)}.nl-hint{font:600 12px "Plex Arabic";fill:var(--ink-2)}.nl-read{text-align:center;min-height:18px}
  .pp-svg,.gm-svg,.geo-svg{width:100%;display:block;touch-action:none}.ax-t{font:500 11px Inter;fill:var(--ink-2)}.pt-l{font:700 14px Inter;fill:var(--ink)}
  .gm-read,.geo-read{display:flex;flex-direction:column;align-items:center;gap:2px;font-size:calc(var(--fs)*20px);padding:6px 0}.geo-read .muted{font-size:calc(var(--fs)*15px)}
  .sl2s{display:flex;flex-direction:column;gap:8px;margin-top:10px}.sl2{display:grid;grid-template-columns:90px 1fr 76px;gap:8px;align-items:center}.sl2 input[type=range]{width:100%;accent-color:var(--pri);height:32px}
  .fbar2{display:grid;height:64px;border:2.5px solid var(--ink);border-radius:10px;overflow:hidden;margin:12px 0}.fbar2 button{border-inline-end:1.5px solid var(--ink);background:var(--paper);min-height:48px}.fbar2 button:last-child{border-inline-end:0}.fbar2 button.on{background:var(--pri)}
  .fm-ctl .chip{min-width:48px;justify-content:center}
  .bal{padding:6px !important}.bal-svg{width:100%;display:block}.bx-t{font:700 14px Inter;fill:var(--on-pri);font-style:italic}.bal-eq{text-align:center;font-size:calc(var(--fs)*24px)}.ops{display:flex;flex-wrap:wrap;gap:6px;margin-top:10px}.ops.alt{flex-direction:column}.ops.alt .chip{justify-content:flex-start}
  .fe{list-style:none;padding:0;display:flex;flex-direction:column;gap:8px}.fe-l{width:100%;display:flex;align-items:center;gap:10px;min-height:56px;font-size:calc(var(--fs)*19px);text-align:start}.fe-l.sel{box-shadow:inset 0 0 0 2.5px var(--pri) !important}.fe-l.bad{box-shadow:inset 0 0 0 2.5px var(--red) !important;background:var(--bad-bg) !important}.fe-n{color:var(--ink-2);font-size:calc(var(--fs)*13px);width:16px}.fe-fix{margin-top:12px}
  .sb{list-style:none;padding:0;display:flex;flex-direction:column;gap:8px}.sb li{display:flex;align-items:center;gap:10px;font-size:calc(var(--fs)*20px)}.sb .num{font-size:calc(var(--fs)*13px);color:var(--ink-2)}.sb-ok .ic{color:var(--ok)}.sb-cur .slot2{width:100%;min-height:52px;font-size:calc(var(--fs)*21px)}
  .st-cont{margin-top:10px}.pl-fb.form{background:color-mix(in srgb,#E08A1E 16%,var(--paper))}.pl-fb.form .h2{color:#9A5A08}body[data-theme="dark"] .pl-fb.form .h2{color:#FFC27A}.pl-fb.form .fb-orb{color:#B8650A}body[data-theme="dark"] .pl-fb.form .fb-orb{color:#FFC27A}
  .ex-alt.on{background:var(--pri);color:var(--on-pri)}
  .cat-row .cat-st{display:flex;flex-wrap:wrap;gap:4px;margin-top:8px}.cat-row .chip{min-height:40px;padding:0 10px;font-size:calc(var(--fs)*12px)}.cat-note{margin-bottom:10px}
  body.fs-large .mp{grid-template-columns:1fr}body.fs-large .alt-row{grid-template-columns:1fr}body.fs-large .sl2{grid-template-columns:1fr 76px}body.fs-large .sl2 span{grid-column:1/-1}`;
  document.head.appendChild(css);
})();
