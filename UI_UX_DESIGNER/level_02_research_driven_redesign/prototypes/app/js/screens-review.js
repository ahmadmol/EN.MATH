/* Round 2 · review and motivation (EDUCATIONAL_STRATEGY §6.5, §7, §10).
   notebook (mistakes) · fix-round (new versions of real mistakes) · smart-review (spaced, with confidence) · shop (cosmetic only, capped gems) · energy (challenge modes only).
   Twin items are checked by checks/math_round2.py. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const D = EM.data; const F = (a, b) => M.m(M.frac(a, b)); const m = M.m; const v = M.v;
  const pp = (s) => (/[a-zA-Z√∞/^]/.test(s) && !/[؀-ۿ]/.test(s) ? `<span class="math" dir="ltr">${EM.math.pp(s.replace(/ on .*/, '').replace(/, x → \+∞/, ''))}</span>` : `<bdi>${s}</bdi>`);
  const qText = (q) => /[؀-ۿ]/.test(q) ? q : `<span dir="ltr" class="math">${q}</span>`;

  /* twins: a new version of each open mistake (same misconception, new numbers) */
  const TWIN = {
    m1: { q: () => t(`اختزل ${F(21, 35)}`, `Reduce ${F(21, 35)}`), o: () => [F(3, 5), F(3, 35), F(7, 5)], a: 0, why: () => m(`${M.frac('21 ÷ 7', '35 ÷ 7')} = ${M.frac(3, 5)}`) },
    m2: { q: () => t(`اختزل ${F(16, 24)}`, `Reduce ${F(16, 24)}`), o: () => [F(2, 3), F(8, 16), F(12, 20)], a: 0, why: () => t('الاختزال قسمة على القاسم المشترك 8، لا طرح.', 'Reduce by dividing by 8, not subtracting.') },
    m3: { q: () => m('gcd(20, 30) = ?'), o: () => [m('10'), m('5'), m('2')], a: 0, why: () => t('5 و2 قاسمان مشتركان، والأكبر 10.', '5 and 2 are common divisors; the greatest is 10.') },
    m4: { q: () => t(`هل ${m('√49')} عدد غير عادي؟`, `Is ${m('√49')} irrational?`), o: () => [t('لا، إنه 7', 'No, it is 7'), t('نعم، لأنه جذر', 'Yes, it is a root')], a: 0, why: () => m('√49 = 7 = 7/1') },
    m5: { q: () => t(`اختزل ${F(18, 27)} حتى النهاية`, `Reduce ${F(18, 27)} fully`), o: () => [F(2, 3), F(6, 9), F(9, 27)], a: 0, why: () => m('gcd(18, 27) = 9') },
    n1: { q: () => t(`إشارة ${m(`(${v('x')} − 2)(${v('x')} + 1)`)} على ${m(']−1 , 2[')}`, 'Sign of (x − 2)(x + 1) on ]−1, 2['), o: () => [t('سالبة', 'Negative'), t('موجبة', 'Positive')], a: 0, why: () => t('عامل سالب × عامل موجب = سالب.', 'Negative × positive = negative.') },
    n2: { q: () => t(`${m(`f(${v('x')}) = ${v('x')}<sup>3</sup> − 3${v('x')}`)}. احسب ${m('f(−1)')}`, 'f(x) = x³ − 3x. Find f(−1)'), o: () => [m('2'), m('−2'), m('−4')], a: 0, why: () => m('(−1)<sup>3</sup> − 3(−1) = −1 + 3 = 2') },
    n3: { q: () => m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`3${v('x')} + 1`, `${v('x')} − 2`)}`), o: () => [m('3'), m('+∞'), m(`−${M.frac(1, 2)}`)], a: 0, why: () => t('الحدّان المسيطران: 3x ÷ x = 3.', 'Leading terms: 3x ÷ x = 3.') },
    n4: { q: () => t(`إشارة ${m(`3${v('x')}<sup>2</sup> − 12`)} على ${m(']−2 , 2[')}`, 'Sign of 3x² − 12 on ]−2, 2['), o: () => [t('سالبة', 'Negative'), t('موجبة', 'Positive')], a: 0, why: () => m(`3${v('x')}<sup>2</sup> − 12 = 3(${v('x')} − 2)(${v('x')} + 2)`) },
    n5: { q: () => m(`(ln ${v('x')})′ = ?`), o: () => [F(1, v('x')), m(`${v('x')} ln ${v('x')} − ${v('x')}`), m(`−${M.frac(1, `${v('x')}<sup>2</sup>`)}`)], a: 0, why: () => t(`${m(`${v('x')} ln ${v('x')} − ${v('x')}`)} أصلي لـ ${m(`ln ${v('x')}`)}، لا مشتقه.`, 'x ln x − x is an antiderivative of ln x, not its derivative.') } };

  /* ---------------- mistakes notebook ---------------- */
  EM.screen('notebook', { title: 'دفتر الأخطاء', group: 'review',
    render: (p) => { const L = D.mistakes[EM.state.stage]; const tab = p.tab || 'open'; const open = L.filter((x) => x.status === 'open'), fixed = L.filter((x) => x.status === 'fixed');
      const bySkill = {}; open.forEach((x) => { const k = t(x.skill[0], x.skill[1]); bySkill[k] = (bySkill[k] || 0) + 1; });
      const list = (tab === 'open' ? open : fixed).sort((a, b) => (b.sure ? 1 : 0) - (a.sure ? 1 : 0));
      return `${ui.status()}${ui.top({ title: t('دفتر الأخطاء', 'Mistakes notebook'), sub: t('كل خطأ فرصة محفوظة، لا علامة سوداء', 'Every mistake is a saved chance, not a black mark') })}<div class="body nb">
        <div class="seg" role="tablist">${[['open', t(`مفتوحة · ${open.length}`, `Open · ${open.length}`)], ['fixed', t(`أُصلحت · ${fixed.length}`, `Fixed · ${fixed.length}`)]].map(([k, l]) => `<button role="tab" class="${k === tab ? 'on' : ''}" aria-selected="${k === tab}" data-go="notebook" data-params='{"tab":"${k}"}' data-how="none">${l}</button>`).join('')}</div>
        ${tab === 'open' ? `<div class="card nb-sum"><b class="h2">${t('أين تتكرر أخطاؤك', 'Where your mistakes repeat')}</b>${Object.entries(bySkill).sort((a, b) => b[1] - a[1]).map(([k, n]) => `<div class="row nb-bar"><span class="b2 grow">${k}</span><span class="bar"><i style="width:${n / open.length * 100}%"></i></span><b class="num">${n}</b></div>`).join('')}</div>` : ''}
        <div class="col" style="gap:8px">${list.map((x) => `<div class="card nb-i ${x.sure ? 'sure' : ''}"><div class="row" style="gap:8px"><b class="b1 grow">${t(x.skill[0], x.skill[1])}</b>${x.sure ? `<span class="tag warnt">${icon('bolt', 12)} ${t('كنت واثقًا', 'You were sure')}</span>` : ''}<span class="cap muted">${t(`قبل ${x.when} ${x.when === 1 ? 'يوم' : 'أيام'}`, `${x.when}d ago`)}</span></div>
          <div class="nb-q">${qText(x.q)}</div><div class="row nb-ans"><span class="nb-y">${icon('x', 14)} ${pp(x.yours)}</span><span class="nb-r">${icon('check', 14)} ${pp(x.right)}</span></div>
          <div class="cap nb-m">${icon('info', 12)} ${t(x.miscAr, x.miscEn)} <span class="muted" dir="ltr">· ${x.misc}</span></div>
          ${x.status === 'open' ? `<button class="chip" data-go="fix-round" data-params='{"only":"${x.id}"}'>${icon('wrench', 14)} ${t('أصلحه الآن', 'Fix it now')}</button>` : `<span class="cap okt">${icon('check', 12)} ${t('أُصلح بإجابة صحيحة على نسخة جديدة', 'Fixed on a new version')}</span>`}</div>`).join('')}</div>
        <p class="cap muted">${t('«كنت واثقًا» = أخطأت وأنت متأكد: هذه أولى بالإصلاح، لأنها فهم خاطئ لا سهو. لا يراها أحد غيرك.', '“You were sure” = wrong while confident: these come first, since they are misconceptions, not slips. Only you see them.')}</p></div>
        ${tab === 'open' ? `<div class="foot">${btn(t(`جولة إصلاح · ${Math.min(open.length, 4)} أسئلة`, `Fix round · ${Math.min(open.length, 4)} questions`), { block: true, attrs: 'data-go="fix-round"' })}</div>` : ui.nav('me')}`; } });

  /* ---------------- fix round ---------------- */
  EM.screen('fix-round', { title: 'جولة الإصلاح', group: 'review',
    render: (p) => { const L = D.mistakes[EM.state.stage].filter((x) => x.status === 'open' && TWIN[x.id] && (!p.only || x.id === p.only)).slice(0, 4); const i = Number(p.i || 0);
      if (i >= L.length) return `${ui.status()}<div class="body fx-end"><div class="fx-hero">${ui.rewardMark ? ui.rewardMark(L.length, L.length, 150) : ''}</div><h1 class="d2" style="text-align:center">${t(`أصلحت ${L.length} أخطاء`, `${L.length} mistakes fixed`)}</h1>
        <p class="b1 muted" style="text-align:center">${t('انتقلت إلى «أُصلحت». تعود في المراجعة بعد أيام كي لا تُنسى.', 'They moved to “fixed”. They return in a review in a few days so they stick.')}</p></div><div class="foot">${btn(t('إلى المسار', 'To the path'), { block: true, attrs: 'data-go="home" data-how="fade"' })}</div>`;
      const x = L[i], T = TWIN[x.id];
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${t('جولة الإصلاح', 'Fix round')}</b><div class="cap muted">${i + 1}/${L.length} · ${t(x.skill[0], x.skill[1])}</div></div></header>
        <div class="body"><div class="card fx-was"><span class="cap muted">${t('أخطأت سابقًا هنا:', 'Last time:')}</span> ${qText(x.q)} → <s>${pp(x.yours)}</s><div class="cap">${icon('info', 12)} ${t(x.miscAr, x.miscEn)}</div></div>
          <p class="cap muted">${t('نسخة جديدة بأرقام أخرى. الإجابة الصحيحة هنا تُغلق الخطأ.', 'A new version with other numbers. A right answer here closes the mistake.')}</p>
          <div class="qtext">${T.q()}</div><div class="opts">${T.o().map((o, k) => `<button class="card opt" data-k="${k}"><span class="key">${t('أبج'[k], 'ABC'[k])}</span><span class="grow">${o}</span></button>`).join('')}</div><div class="fx-fb"></div></div>
        <div class="pl-foot"><div class="pl-act" style="padding:8px 16px 16px">${btn(t('تابع', 'Continue'), { block: true, attrs: `data-next disabled` })}</div></div>`; },
    mount(el, p) { const L = D.mistakes[EM.state.stage].filter((x) => x.status === 'open' && TWIN[x.id] && (!p.only || x.id === p.only)).slice(0, 4); const i = Number(p.i || 0); if (i >= L.length) { EM.feedback('reward'); const h = el.querySelector('.fx-hero'); h && ui.playReward && ui.playReward(h); return; }
      const x = L[i], T = TWIN[x.id], nx = el.querySelector('[data-next]'); let ok = null;
      const pick = (k) => { ok = k === T.a; el.querySelectorAll('.opt').forEach((o) => { o.disabled = true; const kk = Number(o.dataset.k); o.classList.toggle('right', kk === T.a); o.classList.toggle('wrong', kk === k && !ok); });
        EM.feedback(ok ? 'correct' : 'wrong'); el.querySelector('.fx-fb').innerHTML = `<div class="pl-fb ${ok ? 'ok' : 'bad'}" style="position:static;margin-top:10px"><div class="row" style="gap:10px">${ui.mark(ok)}<div class="grow"><b class="h2">${ok ? t('أُغلق الخطأ', 'Mistake closed') : t('يبقى مفتوحًا، لا بأس', 'Still open, that’s fine')}</b><div class="b2">${T.why()}</div></div></div></div>`; nx.disabled = false; };
      el.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => pick(Number(o.dataset.k))));
      nx.addEventListener('click', () => EM.replace('fix-round', Object.assign({}, p, { i: i + 1 }), 'push'));
      if (p.pre !== undefined) pick(Number(p.pre)); } });

  /* ---------------- smart review with confidence ---------------- */
  const RV = { g9: [
      { s: ['القاسم المشترك الأكبر', 'GCD'], q: () => m('gcd(16, 40) = ?'), o: () => [m('8'), m('4'), m('80')], a: 0 },
      { s: ['الأعداد غير العادية', 'Irrational numbers'], q: () => t(`${m('√49')}: عادي أم غير عادي؟`, '√49: rational or irrational?'), o: () => [t('عادي', 'Rational'), t('غير عادي', 'Irrational')], a: 0 },
      { s: ['قواسم عدد صحيح', 'Divisors'], q: () => t(`كم قاسمًا موجبًا للعدد ${m('18')}؟`, 'How many positive divisors has 18?'), o: () => [m('6'), m('4'), m('5')], a: 0 } ],
    bac: [
      { s: ['النهايات عند اللانهاية', 'Limits at ∞'], q: () => m(`lim<sub>${v('x')}→+∞</sub> ${M.frac(`3${v('x')} + 1`, `${v('x')} − 2`)}`), o: () => [m('3'), m('+∞'), m('1')], a: 0 },
      { s: ['المقارب المائل', 'Oblique asymptote'], q: () => t(`مقارب ${m(`f(${v('x')}) = ${v('x')} + 1 + ${M.frac(1, v('x'))}`)} عند ${m('+∞')}`, 'Asymptote of f(x) = x + 1 + 1/x at +∞'), o: () => [m(`y = ${v('x')} + 1`), m(`y = ${v('x')}`), m('y = 1')], a: 0 },
      { s: ['مشتقات التوابع المألوفة', 'Usual derivatives'], q: () => m(`(${v('x')}<sup>4</sup>)′ = ?`), o: () => [m(`4${v('x')}<sup>3</sup>`), m(`${v('x')}<sup>3</sup>`), m(`4${v('x')}<sup>4</sup>`)], a: 0 } ] };
  const CONF = [['sure', 'متأكد', 'Sure'], ['think', 'أظن', 'I think so'], ['guess', 'خمّنت', 'Guessed']];
  const nextDays = (ok, c) => (!ok ? 1 : c === 'sure' ? 6 : c === 'think' ? 3 : 1);
  EM.screen('smart-review', { title: 'المراجعة الذكية (مع الثقة)', group: 'review',
    render: (p) => { const R = RV[EM.state.stage], i = Number(p.i || 0); const due = D.reviews[EM.state.stage].filter((r) => r[2] <= 0);
      if (i >= R.length) { const log = EM._rv || []; return `${ui.status()}${ui.top({ title: t('انتهت المراجعة', 'Review done') })}<div class="body"><div class="card framed"><b class="h1">${t(`${log.filter((x) => x.ok).length} من ${R.length} صحيحة`, `${log.filter((x) => x.ok).length} of ${R.length} right`)}</b><p class="cap muted" style="margin:4px 0 0">${t('الموعد القادم لكل مهارة يحسبه نموذج التذكّر من صوابك وثقتك.', 'The next date per skill comes from the recall model: your answer and your confidence.')}</p></div>
        <ol class="qr-list">${R.map((it, k) => { const l = log[k] || { ok: true, c: 'sure' }; const d = nextDays(l.ok, l.c); return `<li class="card row qr-i"><span class="oc-ic ${l.ok ? 'okc' : 'badc'}">${icon(l.ok ? 'check' : 'x', 18)}</span><span class="grow"><b class="b2">${t(it.s[0], it.s[1])}</b><br><span class="cap muted">${t(CONF.find((c) => c[0] === l.c)[1], CONF.find((c) => c[0] === l.c)[2])}</span></span><span class="tag">${icon('calendar', 12)} ${d === 1 ? t('غدًا', 'tomorrow') : t(`بعد ${d} أيام`, `in ${d} days`)}</span></li>`; }).join('')}</ol>
        <p class="cap muted">${t('خطأ في مراجعة ينزل الإتقان درجة واحدة فقط، ويعود السؤال غدًا. لا يُحذف شيء ولا تُخصم جواهر.', 'A miss in a review lowers mastery by one step only and returns tomorrow. Nothing is deleted, no gems are taken.')}</p></div>
        <div class="foot">${btn(t('تم', 'Done'), { block: true, attrs: 'data-go="home" data-how="fade"' })}</div>`; }
      if (i === 0) EM._rv = [];
      const it = R[i];
      return `${ui.status()}<header class="pl-top"><button class="iconbtn" data-back aria-label="${t('إغلاق', 'Close')}">${icon('x', 22)}</button><div class="grow"><b class="h2">${p.mode === 'practice' ? t('تدريب مختلط', 'Mixed practice') : t('مراجعة ذكية', 'Smart review')}</b><div class="cap muted">${i + 1}/${R.length} · ${t(`${due.length} مهارات مستحقة اليوم`, `${due.length} skills due today`)}</div></div></header>
        <div class="body"><div class="cap muted rv-skill">${icon('refresh', 14)} ${t(it.s[0], it.s[1])}</div><div class="qtext">${it.q()}</div><div class="opts">${it.o().map((o, k) => `<button class="card opt" data-k="${k}"><span class="key">${t('أبج'[k], 'ABC'[k])}</span><span class="grow">${o}</span></button>`).join('')}</div>
          <div class="rv-conf" hidden><b class="h2">${t('قبل أن نصحح: ما مدى ثقتك؟', 'Before we check: how sure are you?')}</b><div class="row" style="gap:6px;margin-top:8px">${CONF.map(([k, a, e]) => `<button class="chip" data-c="${k}">${t(a, e)}</button>`).join('')}</div><p class="cap muted" style="margin:6px 0 0">${t('الثقة لا تغيّر العلامة؛ تغيّر موعد المراجعة القادمة فقط.', 'Confidence never changes the mark; it only changes the next review date.')}</p></div><div class="rv-fb"></div></div>
        <div class="pl-foot"><div class="pl-act" style="padding:8px 16px 16px">${btn(t('تابع', 'Continue'), { block: true, attrs: 'data-next disabled' })}</div></div>`; },
    mount(el, p) { const R = RV[EM.state.stage], i = Number(p.i || 0); if (i >= R.length) return; const it = R[i]; let k = null; const nx = el.querySelector('[data-next]');
      const choose = (kk) => { k = kk; el.querySelectorAll('.opt').forEach((o) => o.classList.toggle('sel', Number(o.dataset.k) === k)); el.querySelector('.rv-conf').hidden = false; EM.feedback('tap'); };
      const conf = (c) => { const ok = k === it.a; EM._rv[i] = { ok, c }; el.querySelectorAll('.opt,[data-c]').forEach((o) => { o.disabled = true; }); el.querySelectorAll('[data-c]').forEach((b) => b.classList.toggle('on', b.dataset.c === c));
        el.querySelectorAll('.opt').forEach((o) => { const kk = Number(o.dataset.k); o.classList.toggle('right', kk === it.a); o.classList.toggle('wrong', kk === k && !ok); }); EM.feedback(ok ? 'correct' : 'wrong');
        const d = nextDays(ok, c); el.querySelector('.rv-fb').innerHTML = `<div class="card rv-next ${ok && c === 'guess' ? 'warnc' : ''}">${icon('calendar', 18)} <span class="b2">${ok ? (c === 'guess' ? t('صحيحة، لكنك خمّنت: تعود غدًا لنتأكد.', 'Right, but a guess: back tomorrow to make sure.') : t(`صحيحة. المراجعة القادمة ${d === 6 ? 'بعد 6 أيام' : 'بعد 3 أيام'}.`, `Right. Next review in ${d} days.`)) : c === 'sure' ? t('أخطأت وأنت متأكد: أُضيفت إلى دفتر الأخطاء بعلامة «كنت واثقًا»، وتعود غدًا.', 'Wrong while sure: added to the notebook as “you were sure”; back tomorrow.') : t('تعود غدًا، ونزل الإتقان درجة واحدة.', 'Back tomorrow; mastery down one step.')}</span></div>`; nx.disabled = false; };
      el.querySelectorAll('.opt').forEach((o) => o.addEventListener('click', () => choose(Number(o.dataset.k))));
      el.querySelectorAll('[data-c]').forEach((b) => b.addEventListener('click', () => conf(b.dataset.c)));
      nx.addEventListener('click', () => EM.replace('smart-review', Object.assign({}, p, { i: i + 1 }), 'push'));
      if (p.pre) { const [kk, c] = String(p.pre).split(':'); choose(Number(kk)); if (c) conf(c); } } });

  /* ---------------- shop: cosmetic only ---------------- */
  const SHOP = [['outfit', 'زي «كشّاف»', 'Scout outfit', 40, 'me'], ['outfit', 'وشاح دمشقي', 'Damascene scarf', 60, 'me'], ['theme', 'سماء المسار: غروب', 'Path sky: sunset', 80, 'map'], ['theme', 'نمط النجوم الذهبي', 'Gold star pattern', 120, 'star'], ['icon', 'أيقونة التطبيق: ليلية', 'App icon: night', 50, 'sparkle'], ['frame', 'إطار الوردة الفضي', 'Silver rosette frame', 90, 'trophy']];
  EM.screen('shop', { title: 'المتجر (تجميلي فقط)', group: 'review',
    render: () => { const s = D.students[EM.state.stage]; const owned = [0, 4];
      return `${ui.status()}${ui.top({ title: t('المتجر', 'Shop'), sub: t('للتخصيص فقط', 'Customisation only') })}<div class="body shop">
        <div class="card framed row" style="gap:12px"><span class="oc-ic gemc">${icon('gem', 24)}</span><div class="grow"><b class="d2 num">${s.gems}</b><div class="cap muted">${t(`اليوم ${s.gemsToday}/40 · الأسبوع 62/150`, `Today ${s.gemsToday}/40 · week 62/150`)}</div></div></div>
        <div class="banner">${icon('shield', 18)}<span>${t('الجواهر لا تشتري محتوى، ولا تلميحات، ولا تخطّي محطات، ولا طاقة. كل التعلم مجاني ومفتوح بالتعلم وحده. ولا مال حقيقي هنا.', 'Gems never buy content, hints, station skips or energy. All learning is free and unlocked by learning alone. No real money here.')}</span></div>
        <div class="shop-g">${SHOP.map(([k, a, e, price, ic], i) => `<div class="card shop-i"><span class="shop-ic">${icon(ic, 30)}</span><b class="b2">${t(a, e)}</b>${owned.includes(i) ? `<span class="tag pass">${icon('check', 12)} ${t('لديك', 'Owned')}</span>` : `<button class="chip ${price > s.gems ? 'dis' : ''}" ${price > s.gems ? 'disabled' : ''} data-buy="${i}">${icon('gem', 14)} ${price}</button>`}</div>`).join('')}</div>
        <h3 class="h2">${t('كيف تُكسب الجواهر', 'How gems are earned')}</h3><ul class="rules">${[['محطة مكتملة: +5', 'Finished station: +5'], ['خطأ أُصلح: +3', 'Mistake fixed: +3'], ['مراجعة في موعدها: +2', 'Review on time: +2'], ['لا جواهر على السرعة أو فتح التطبيق', 'None for speed or for opening the app']].map(([a, e]) => `<li>${icon('check', 14)} ${t(a, e)}</li>`).join('')}</ul></div>${ui.nav('me')}`; },
    mount(el) { el.querySelectorAll('[data-buy]').forEach((b) => b.addEventListener('click', () => { const it = SHOP[Number(b.dataset.buy)];
      ui.sheet(`<b class="h1">${t(it[1], it[2])}</b><p class="b1 muted">${t(`تدفع ${it[3]} جوهرة. يمكنك إرجاعه خلال 24 ساعة.`, `Costs ${it[3]} gems. You can return it within 24 h.`)}</p><div class="col" style="gap:8px">${btn(t('اشترِ', 'Buy'), { block: true, attrs: 'data-close data-soon' })}${btn(t('إلغاء', 'Cancel'), { kind: 'ghost', block: true, attrs: 'data-close' })}</div>`); })); } });

  /* ---------------- challenge energy ---------------- */
  EM.screen('energy', { title: 'طاقة التحدي', group: 'review',
    render: () => { const s = D.students[EM.state.stage], max = 5;
      return `${ui.status()}${ui.top({ title: t('طاقة التحدي', 'Challenge energy') })}<div class="body en">
        <div class="card framed en-hero"><div class="en-cells" dir="ltr">${Array.from({ length: max }, (_, k) => `<i class="${k < s.energy ? 'on' : ''}">${icon('bolt', 22)}</i>`).join('')}</div><b class="h1 num" style="text-align:center;display:block">${s.energy}/${max}</b><p class="cap muted" style="text-align:center;margin:2px 0 0">${t('تمتلئ وحدة كل 3 ساعات، أو فورًا حين تُكمل مراجعة.', 'One refills every 3 h, or at once when you finish a review.')}</p></div>
        <div class="col" style="gap:8px">${[['check', 'التعلم لا يكلّف طاقة أبدًا', 'Learning never costs energy', 'الدروس، التدريب، الإصلاح، المراجعة، الاختبارات، الألعاب العادية: كلها مفتوحة دائمًا.', 'Lessons, practice, fixing, review, tests, normal games: always open.'],
          ['bolt', 'الطاقة لأوضاع التحدي فقط', 'Energy is for challenge modes only', 'وضع النخبة في التحديات، وسباق الوقت في الألعاب، والتحدي الأسبوعي.', 'Elite mode in challenges, time trials in games, the weekly challenge.'],
          ['shield', 'بلا قلوب ولا عقوبات', 'No hearts, no penalties', 'الخطأ لا يستهلك طاقة. ولا تُشترى الطاقة بالجواهر أو بالمال.', 'Mistakes don’t cost energy. Energy is never sold for gems or money.']].map(([ic, a, e, d1, d2]) => `<div class="card row" style="gap:12px;align-items:flex-start"><span class="oc-ic">${icon(ic, 20)}</span><div class="grow"><b class="b1">${t(a, e)}</b><div class="cap muted">${t(d1, d2)}</div></div></div>`).join('')}</div>
        <h3 class="h2">${t('ماذا يكلّف طاقة؟', 'What costs energy?')}</h3>
        <div class="col" style="gap:6px">${[['تحدي القواسم · وضع النخبة', 'Divisor challenge · elite', 1], ['سباق الكسور · ضد الساعة', 'Fraction race · time trial', 1], ['التحدي الأسبوعي', 'Weekly challenge', 2]].map(([a, e, c]) => `<div class="card row" style="gap:10px"><span class="grow b2">${t(a, e)}</span><span class="chip">${icon('bolt', 14)} ${c}</span></div>`).join('')}</div></div>${ui.nav('me')}`; } });

  const css = document.createElement('style');
  css.textContent = `
  .seg{display:grid;grid-template-columns:1fr 1fr;gap:4px;padding:4px;border-radius:14px;background:color-mix(in srgb,var(--line) 60%,transparent);margin-bottom:12px}.seg button{min-height:44px;border-radius:11px;font-weight:600;color:var(--ink-2)}.seg button.on{background:var(--paper);color:var(--ink);box-shadow:0 1px 3px rgba(0,0,0,.1)}
  .nb-sum{margin-bottom:10px}.nb-bar{gap:8px;margin-top:8px}.nb-bar .bar{width:90px;height:8px;border-radius:4px;background:var(--line);overflow:hidden;flex:none}.nb-bar .bar i{display:block;height:100%;background:var(--red)}
  .nb-i{display:flex;flex-direction:column;gap:8px}.nb-i.sure{box-shadow:inset 3px 0 0 #E08A1E !important}.nb-q{font-size:18px}.nb-ans{gap:14px;flex-wrap:wrap}.nb-y{color:var(--red);display:inline-flex;gap:4px;align-items:center}.nb-y .math,.nb-y bdi{text-decoration:line-through}.nb-r{color:var(--ok);display:inline-flex;gap:4px;align-items:center;font-weight:600}
  .nb-m{display:flex;gap:4px;align-items:center;flex-wrap:wrap}.nb-i .chip{align-self:flex-start}.okt{color:var(--ok);display:inline-flex;gap:4px;align-items:center}.tag.warnt{background:color-mix(in srgb,#E08A1E 20%,var(--paper)) !important;color:#8A4C05 !important}body[data-theme="dark"] .tag.warnt{color:#FFC27A !important}
  .fx-was{margin-bottom:8px;font-size:calc(var(--fs)*14px)}.fx-was s{color:var(--red)}.fx-hero{display:flex;justify-content:center;padding-top:40px}.opt.right{box-shadow:inset 0 0 0 2.5px var(--ok) !important;background:var(--ok-bg) !important}.opt.wrong{box-shadow:inset 0 0 0 2.5px var(--red) !important;background:var(--bad-bg) !important}
  .rv-skill{display:flex;gap:4px;align-items:center}.rv-conf{margin-top:14px}.rv-conf .chip{min-height:44px;flex:1;justify-content:center}.rv-next{display:flex;gap:8px;align-items:center;margin-top:12px}
  .shop .banner{margin:10px 0}.shop-g{display:grid;grid-template-columns:1fr 1fr;gap:8px}.shop-i{display:flex;flex-direction:column;align-items:flex-start;gap:8px;min-height:132px}.shop-ic{width:52px;height:52px;border-radius:14px;display:grid;place-items:center;background:var(--hl-2);color:var(--pri)}.gemc{color:#2A8FBD}.chip.dis{opacity:.5}
  .shop h3{margin:16px 0 6px}.en-hero{padding:18px !important}.en-cells{display:flex;justify-content:center;gap:8px;margin-bottom:8px}.en-cells i{width:44px;height:52px;border-radius:12px;display:grid;place-items:center;background:var(--line);color:var(--ink-2)}.en-cells i.on{background:var(--gold,#E0A400);color:var(--paper)}
  .en .col{margin-top:10px}.en h3{margin:16px 0 6px}body.fs-large .shop-g{grid-template-columns:1fr}`;
  document.head.appendChild(css);
})();
