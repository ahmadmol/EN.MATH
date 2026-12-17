/* EN.MATH L3 · Curriculum (SCR-CUR-01..07): one root for both books (G9) or both exam parts (BAC),
   unit detail, lesson reference card, search, saved, and offline content files. Books say «التابع», never «الدالة».
   Every unit has its own clay illustration (u-g9-alg-n, u-g9-geo-n, u-bac-n); progress is a per-lesson segmented bar
   (one segment per lesson, filled by mastery). Compose: Row { UnitArt ; Column { … ; SegmentedProgress } }. */
(function () {
  const { t, T, ui, ic, M, MB } = EM;
  const A = (ar, en) => ({ ar, en });
  const D = () => EM.data.curriculum[EM.st.stage];
  const ILL = (n, o = {}) => (window.EMA && EMA.ill ? EMA.ill(n, o) : '');
  const uArtName = (b, u) => (b && (b.id === 'alg' || b.id === 'geo') ? `u-g9-${b.id}-${u.n}` : `u-bac-${u.n}`);
  const uArt = (b, u, size, cls) => ILL(uArtName(b, u), { size, cls });
  const la = (html, cls = '') => `<span class="lr-la${cls ? ' ' + cls : ''}">${html}</span>`; // list-lead art box
  const lessonsOf = (u) => u.lessons.map(([ar, en, l]) => ({ ar, en, l }));
  const mastered = (u) => u.lessons.filter((l) => l[2] >= 4).length;
  const totalW = () => EM.data.curriculum.bac.reduce((s, b) => s + b.units.reduce((a, u) => a + u.w, 0), 0);
  const share = (w) => Math.round((w / totalW()) * 100);
  const isCurrent = (bi, ui_) => bi === 0 && ui_ === (EM.isBac() ? 1 : 0);
  const findUnit = (p = {}) => { const books = D(); const bi = p.b != null ? +p.b : 0; const b = books[bi] || books[0]; const k = p.u != null ? +p.u : EM.isBac() ? 1 : 0; return { b, bi, u: b.units[k] || b.units[0], ui: b.units[k] ? k : 0 }; };
  const priority = (u) => !u.soon && u.p < 0.35 && u.w >= 12;
  const preNote = (u) => { if (!u.pre) return ''; const pu = EM.data.curriculum.bac[0].units.find((x) => x.n === u.pre); return pu && pu.p < 0.3 ? t(`يُنصح بعد الوحدة ${u.pre}`, `Best after unit ${u.pre}`) : ''; };
  /** one segment per lesson, coloured by mastery 0–4 */
  const segs = (u) => `<span class="lr-seg" aria-hidden="true">${u.lessons.map((l) => `<i class="l${l[2]}"></i>`).join('')}</span>`;
  const weight = (u) => `<span class="lr-w" style="--w:${Math.min(100, share(u.w) * 6)}%"><i></i>${t('وزن', 'weight')} <span class="num">${share(u.w)}%</span></span>`;

  EM.css(`
  @keyframes lr-pop { from { transform: scale(.7) translateY(8px); opacity: 0 } to { transform: none; opacity: 1 } }
  @keyframes lr-glow { 0%,100% { opacity: .75 } 50% { opacity: 1 } }

  /* list-lead art and small art boxes */
  .lr-la { width:48px; height:48px; flex:none; display:grid; place-items:center; border-radius: 14px; background: var(--surface-2); }
  .lr-la.plain { background: transparent; }
  .lr-la .art { width:42px; height:42px; }
  .lr-la.dim .art { filter: grayscale(.65); opacity:.6; }

  /* summary hero (book / coverage) */
  .lr-sum { margin: 0 var(--gutter); display:flex; align-items:center; gap: var(--s3); padding: var(--s4); overflow:hidden; isolation:isolate; }
  .lr-sum::before { content:''; position:absolute; inset: -40% auto -40% -18%; width: 62%; border-radius:50%; background: radial-gradient(closest-side, color-mix(in srgb, var(--pri) 14%, transparent), transparent); z-index:-1; }
  [dir=rtl] .lr-sum::before { inset: -40% -18% -40% auto; }
  .lr-sum .art-wrap { flex:none; margin: -6px 0; display:block; }
  .lr-sum .tx { flex:1; min-width:0; }
  .lr-sum .tx b { font: 600 var(--t-h3)/1.3 var(--f-display); display:block; }
  .lr-sum .tx small { color: var(--ink-2); font-size: var(--t-label-s); display:block; margin-top:2px; line-height:1.45; }
  .lr-pc { display:flex; align-items:center; gap: var(--s2); margin-top: var(--s2); }
  .lr-pc b { font: 700 1.25rem/1 var(--f-latin) !important; color: var(--pri); display:inline !important; flex:none; }
  .lr-pc .bar { flex:1; }
  .lr-dist { display:flex; gap: var(--s3); margin-top: var(--s2); flex-wrap: wrap; }
  .lr-dist span { display:inline-flex; align-items:center; gap:4px; font: 600 12px var(--f-latin); color: var(--ink-2); }

  /* quick actions */
  .lr-quick { display:grid; grid-template-columns: 1fr 1fr; gap: var(--s2); padding: 0 var(--gutter); }
  .lr-quick button { display:flex; align-items:center; gap: var(--s2); padding: var(--s2) var(--s3) var(--s2) var(--s2); border-radius: var(--r-md); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); text-align:start; min-height:60px; font-size: var(--t-label-s); font-weight:600; line-height:1.3; transition: transform var(--d-md) var(--e-spring2); }
  .lr-quick button:active { transform: scale(.97); transition-duration: 90ms; }
  .lr-quick .art { flex:none; }

  /* unit cards */
  .lr-units { display:flex; flex-direction:column; gap: var(--s3); padding: 0 var(--gutter); }
  .lr-unit { display:flex; gap: var(--s3); align-items:center; padding: var(--s3) var(--s3) var(--s3) var(--s3); border-radius: var(--r-md); background: var(--surface); border:1px solid var(--line); text-align:start; width:100%; position:relative; box-shadow: var(--hl), var(--e1); transition: border-color var(--d-sm), transform var(--d-md) var(--e-spring2), box-shadow var(--d-md); }
  .lr-unit:hover { border-color: var(--line-2); box-shadow: var(--hl), var(--e2); }
  .lr-unit:active { transform: scale(.985); transition-duration: 90ms; }
  .lr-unit .lr-art { position:relative; width:72px; height:72px; flex:none; display:grid; place-items:center; border-radius: 20px; background: radial-gradient(100% 100% at 30% 20%, color-mix(in srgb, var(--pri) 12%, var(--surface)), var(--surface-2)); }
  .lr-unit .lr-art .art { width:66px; height:66px; }
  .lr-unit .lr-art .ok, .lr-unit .lr-art .hg { position:absolute; bottom:-4px; inset-inline-end:-4px; width:24px; height:24px; border-radius:50%; display:grid; place-items:center; box-shadow: 0 0 0 3px var(--surface); }
  .lr-unit .lr-art .ok { background: var(--gold); color: var(--surface); }
  .lr-unit .lr-art .hg { background: var(--surface-3); color: var(--ink-2); }
  .lr-unit .tx { flex:1; min-width:0; }
  .lr-unit .tx .ov { font-size: var(--t-micro); color: var(--ink-3); font-weight:600; display:flex; align-items:center; gap:6px; flex-wrap:wrap; }
  .lr-unit .tx b { display:block; font-weight:600; font-size: var(--t-body-s); line-height:1.4; margin-top:2px; }
  .lr-unit .meta { display:flex; align-items:center; gap: var(--s2); margin-top: var(--s2); }
  .lr-unit .meta small { font-size: var(--t-micro); color: var(--ink-2); white-space:nowrap; }
  .lr-unit .tags { display:flex; flex-wrap:wrap; gap:6px; margin-top: var(--s2); }
  .lr-unit .chev { color: var(--ink-3); align-self:center; flex:none; }
  .lr-unit.cur { border-color: color-mix(in srgb, var(--pri) 55%, var(--line)); background: linear-gradient(160deg, color-mix(in srgb, var(--pri) 9%, var(--surface)), var(--surface) 70%); box-shadow: 0 0 0 1px color-mix(in srgb, var(--pri) 35%, transparent), var(--e2); padding: var(--s4) var(--s3) var(--s4) var(--s4); }
  .lr-unit.cur .lr-art { width:88px; height:88px; background: radial-gradient(100% 100% at 30% 20%, color-mix(in srgb, var(--pri) 24%, var(--surface)), color-mix(in srgb, var(--pri) 10%, var(--surface))); }
  .lr-unit.cur .lr-art .art { width:82px; height:82px; }
  .lr-unit.cur .tx b { font: 600 var(--t-h3)/1.35 var(--f-display); }
  .lr-unit.soon { background: transparent; border-style: dashed; box-shadow:none; }
  .lr-unit.soon .lr-art { background: var(--surface-2); }
  .lr-unit.soon .lr-art .art { filter: grayscale(.7); opacity:.55; }
  .lr-seg { flex:1; display:flex; gap:3px; direction:ltr; }
  [dir=rtl] .lr-seg { direction: rtl; }
  .lr-seg i { flex:1; height:6px; border-radius:3px; background: var(--surface-3); }
  .lr-seg i.l1 { background: color-mix(in srgb, var(--pri) 35%, var(--surface-3)); }
  .lr-seg i.l2 { background: color-mix(in srgb, var(--pri) 65%, var(--surface-3)); }
  .lr-seg i.l3 { background: var(--pri); }
  .lr-seg i.l4 { background: var(--gold); }
  .lr-w { display:inline-flex; align-items:center; gap:6px; font: 600 12px var(--f-latin); color: var(--ink-2); }
  .lr-w i { width: 30px; height:6px; border-radius:3px; background: var(--surface-3); overflow:hidden; display:block; direction:ltr; }
  .lr-w i::after { content:''; display:block; height:100%; width: var(--w); background: var(--acc); border-radius:3px; }

  /* unit detail hero */
  .lr-hero { margin: 0 var(--gutter); border-radius: var(--r-lg); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); position:relative; }
  .lr-band { position:relative; height: 176px; border-radius: calc(var(--r-lg) - 1px) calc(var(--r-lg) - 1px) 0 0; display:grid; place-items:center; overflow:hidden; isolation:isolate; background: radial-gradient(70% 90% at 50% 30%, color-mix(in srgb, var(--pri) 24%, var(--surface)), color-mix(in srgb, var(--pri) 8%, var(--surface)) 80%); }
  .lr-band::before { content:''; position:absolute; left:50%; top:50%; width:250px; height:250px; transform: translate(-50%, -46%); border-radius:50%; border: 1.5px solid color-mix(in srgb, var(--pri) 18%, transparent); box-shadow: 0 0 0 24px color-mix(in srgb, var(--pri) 5%, transparent); z-index:-1; }
  .lr-band .art { animation: lr-pop .6s var(--e-spring2) both; }
  .lr-ringb { position:absolute; top: 139px; inset-inline-end: var(--s4); z-index:2; border-radius:50%; background: var(--surface); padding:5px; box-shadow: var(--e2); }
  .lr-hbody { padding: var(--s4) var(--s5) var(--s5); }
  .lr-hbody h2 { font: 600 var(--t-h2)/1.3 var(--f-display); margin-top: 2px; padding-inline-end: 72px; text-wrap: balance; }
  .lr-stats { display:grid; grid-template-columns: repeat(3,1fr); gap: var(--s2); margin-top: var(--s4); text-align:center; }
  .lr-stats div { background: var(--surface-2); border-radius: var(--r-sm); padding: var(--s2); }
  .lr-stats b { display:block; font: 600 1.15rem/1.2 var(--f-latin); }
  .lr-stats small { font-size: var(--t-micro); color: var(--ink-2); }
  .lr-li .tx b { font-weight:600; }

  /* lesson reference */
  .lr-refhd { display:flex; align-items:center; gap: var(--s3); padding: 0 var(--gutter) var(--s4); }
  .lr-refhd .tx { flex:1; min-width:0; }
  .lr-refhd .art { flex:none; }
  .lr-rule { margin: 0 var(--gutter); border-radius: var(--r-lg); padding: var(--s5); background: linear-gradient(150deg, var(--pri), var(--pri-2)); color: var(--on-pri); position:relative; overflow:hidden; isolation:isolate; box-shadow: 0 14px 30px -18px color-mix(in srgb, var(--pri) 80%, transparent); }
  .lr-rule .overline { color: color-mix(in srgb, var(--on-pri) 75%, transparent); }
  .lr-rule p { font-size: var(--t-body); line-height:1.7; margin-top: var(--s2); }
  .lr-rule .mb { color: var(--on-pri); margin-top: var(--s3); background: color-mix(in srgb, var(--on-pri) 10%, transparent); border-radius: var(--r-sm); padding: var(--s3); overflow-x:auto; }
  .lr-rule .mb .m { color: inherit; }
  .lr-rule .mb { justify-content:flex-start; }
  .lr-rule .mb > .m { margin: 0 auto; font-size: clamp(1.1rem, 5.6vw, var(--t-math)); }
  .lr-rule::after { content:''; position:absolute; width:180px; height:180px; inset-inline-end:-50px; top:-60px; z-index:-1; background: color-mix(in srgb, var(--on-pri) 8%, transparent); clip-path: polygon(29% 0, 71% 0, 100% 29%, 100% 71%, 71% 100%, 29% 100%, 0 71%, 0 29%); }
  .lr-ex .step .mb { justify-content:flex-start; overflow-x:auto; }
  [dir=rtl] .lr-ex .step .mb { justify-content:flex-end; }
  .lr-mis { display:flex; flex-direction:column; gap: var(--s2); padding: 0 var(--gutter); }
  .lr-mis .card { display:flex; gap: var(--s3); align-items:flex-start; }
  .lr-mis .x { display:flex; align-items:center; gap: var(--s2); flex-wrap:wrap; margin-top: 6px; }
  .lr-mis .x .m { font-size: 1.1rem; }
  .lr-mis s { text-decoration-color: var(--bad); text-decoration-thickness: 2px; }
  .lr-tip { margin: var(--s4) var(--gutter) 0; display:flex; align-items:center; gap: var(--s3); padding: var(--s3) var(--s4) var(--s3) var(--s3); border-radius: var(--r-md); background: var(--hint-cont); color: var(--on-hint-cont); }
  .lr-tip .art { flex:none; }
  .lr-tip p { font-size: var(--t-body-s); line-height:1.6; }

  /* search */
  .lr-search { display:flex; align-items:center; gap: var(--s2); flex:1; min-width:0; min-height:48px; border-radius: var(--r-full); background: var(--surface-2); padding: 0 var(--s4); margin-inline-end: var(--s2); transition: box-shadow var(--d-sm), background var(--d-sm); }
  .lr-search input { flex:1; min-width:0; width:100%; background:none; border:0; font: inherit; font-size: var(--t-body-s); color: var(--ink); height:48px; outline:none; }
  .lr-search:focus-within { box-shadow: 0 0 0 2px var(--pri); background: var(--surface); }
  .lr-res mark { background: var(--acc-cont); color: inherit; border-radius:3px; padding: 0 1px; }
  .lr-recent { display:flex; flex-wrap:wrap; gap: var(--s2); padding: 0 var(--gutter); }
  .lr-shint { display:flex; align-items:center; gap: var(--s3); margin: var(--s3) var(--gutter) 0; padding: var(--s3) var(--s4); border-radius: var(--r-md); background: var(--surface); border:1px solid var(--line); box-shadow: var(--hl), var(--e1); }
  .lr-shint p { font-size: var(--t-label-s); color: var(--ink-2); line-height:1.5; }

  /* states with art */
  .lr-state .art { position:relative; }
  .lr-state .art .bdg { position:absolute; bottom: 6px; inset-inline-end: 6px; width:36px; height:36px; border-radius:50%; display:grid; place-items:center; background: var(--surface); color: var(--ink-2); box-shadow: var(--e2); }
  .lr-state .art .bdg.bad { background: var(--bad); color: var(--surface); }
  .lr-dim { filter: grayscale(.7); opacity:.6; }

  /* files */
  .lr-fin { display:flex; align-items:center; gap: var(--s3); padding: 0 var(--gutter); }
  .lr-fin .art { flex:none; }
  .lr-fin p { flex:1; font-size: var(--t-body-s); color: var(--ink-2); line-height:1.6; }
  .lr-store { margin: 0 var(--gutter); }
  .lr-store .seg3 { display:flex; height:10px; border-radius:5px; overflow:hidden; background: var(--surface-3); margin: var(--s2) 0; direction:ltr; gap:2px; }
  .lr-store .seg3 i { display:block; height:100%; }
  .lr-la { position:relative; }
  .lr-xb { position:absolute; bottom:-5px; inset-inline-end:-6px; font: 700 9px/1.4 var(--f-latin); font-style:normal; letter-spacing:.04em; padding: 1px 5px; border-radius:6px; background: var(--surface); color: var(--ink-2); box-shadow: var(--e1), 0 0 0 1px var(--line); direction:ltr; }
  .lr-la.dim .lr-xb { opacity:.7; }
  .lr-sv .m { font-size: 1.1rem; }
  .lr-tool { padding: 0 var(--s4); flex: none; }
  .lr-soon { display:flex; flex-direction:column; align-items:center; text-align:center; gap: var(--s3); padding-top: var(--s2); }
  .lr-soon .art-hero { width: 150px; height: 136px; }
  .lr-soon .bdg { position:absolute; bottom: 4px; inset-inline-end: 8px; }

  @media (max-width: 359px) { .lr-unit .lr-art { width:62px; height:62px; border-radius:18px; } .lr-unit .lr-art .art { width:58px; height:58px; } .lr-unit.cur .lr-art { width:72px; height:72px; } .lr-unit.cur .lr-art .art { width:68px; height:68px; } .lr-unit .tx .ov { column-gap:4px; } }
  [data-motion="reduced"] .lr-band .art { animation: none; }
  `);

  /* ═══════════ Curriculum root (tab) ═══════════ */
  EM.st.curBook = EM.st.curBook || 'alg';
  EM.st.curFilter = EM.st.curFilter || 'all';
  function unitCard(u, bi, k) {
    const bac = EM.isBac(), cur = isCurrent(bi, k), b = D()[bi];
    const L = lessonsOf(u), nDone = u.lessons.filter((l) => l[2] >= 3).length;
    const tags = [];
    if (cur) tags.push(ui.tag(t('الحالية', 'Current'), 'pri', 'pin'));
    if (bac && priority(u)) tags.push(ui.tag(t('أولوية: وزن عالٍ', 'Priority: high weight'), 'acc', 'target'));
    const pn = bac ? preNote(u) : ''; if (pn) tags.push(ui.tag(pn, 'line', 'info'));
    const ov = `<span class="ov">${t('الوحدة', 'Unit')} <span class="num">${u.n}</span>${bac ? ` · ${weight(u)}` : ''}</span>`;
    if (u.soon) return `<button class="lr-unit soon" data-go="soon" data-p='${JSON.stringify({ n: u.n })}'><span class="lr-art">${uArt(b, u, 66)}<span class="hg">${ic('hourglass', 's16')}</span></span><span class="tx">${ov}<b>${T(u)}</b><span class="tags">${ui.tag(t('في تحديث قادم', 'In a coming update'), 'line', 'hourglass')}</span></span>${ic('chevF', 's20 chev')}</button>`;
    return `<button class="lr-unit${cur ? ' cur' : ''}" data-go="unit" data-p='${JSON.stringify({ b: bi, u: k })}'><span class="lr-art">${uArt(b, u, cur ? 82 : 66)}${u.p >= 0.99 ? `<span class="ok">${ic('check', 's16')}</span>` : ''}</span><span class="tx">${ov}<b>${T(u)}</b>
      <span class="meta">${segs(u)}<small><span class="num">${nDone}/${L.length}</span> ${t('دروس', 'lessons')}</small></span>${tags.length ? `<span class="tags">${tags.join('')}</span>` : ''}</span>${ic('chevF', 's20 chev')}</button>`;
  }
  EM.reg({
    id: 'cur', sec: 'learn', ar: 'المنهج', en: 'Curriculum', tab: 'learn', nav: true, spec: 'SCR-CUR-01', states: ['default', 'loading', 'empty', 'error'],
    render(p, c) {
      const acts = [{ icon: 'search', go: 'search', label: t('بحث', 'Search') }, { icon: 'bookmark', go: 'saved', label: t('المحفوظات', 'Saved') }];
      const bac = EM.isBac();
      const page = (body) => ui.page({ title: t('المنهج', 'Curriculum'), sub: bac ? t('منهج البكالوريا العلمي 2023–2024', 'Scientific BAC curriculum 2023–24') : t('منهج التاسع 2025–2026', 'Grade 9 curriculum 2025–26'), large: true, back: false, acts, body });
      if (c.state === 'loading') return page(ui.skel('cards'));
      if (c.state === 'error') return page(ui.error({ art: `<div class="art art-hero">${ILL('books', { size: 120 })}</div>`, title: t('تعذّر فتح المنهج', "The curriculum couldn't open"), body: t('ملف المحتوى لم يُقرأ. تقدّمك محفوظ ولم يتأثر.', "The content file wasn't read. Your progress is safe.") }));
      if (c.state === 'empty') return page(ui.empty({ art: `<div class="art art-hero">${ILL('empty-box', { size: 132 })}</div>`, title: t('لا محتوى مثبتًا بعد', 'No content installed yet'), body: t('ثبّت ملف المنهج من جهازك لتظهر الوحدات هنا.', 'Install the curriculum file from your phone to see units here.'), btn: { label: t('ملفات المحتوى', 'Content files'), go: 'files', icon: 'folder' } }));
      if (!bac) {
        const books = D(), bi = books.findIndex((b) => b.id === EM.st.curBook) < 0 ? 0 : books.findIndex((b) => b.id === EM.st.curBook), b = books[bi];
        const all = b.units.flatMap((u) => u.lessons), avg = b.units.reduce((s, u) => s + u.p, 0) / b.units.length;
        const cnt = [4, 3, 2, 1].map((l) => all.filter((x) => x[2] === l).length);
        return page(`<div class="pad" style="margin-bottom:var(--s4)">${ui.seg(books.map((x) => ({ k: x.id, label: T(x) })), b.id, 'book')}</div>
          <div class="card lr-sum stagger"><span class="art-wrap">${ILL(b.id === 'geo' ? 'geometry' : 'algebra', { size: 92 })}</span><div class="tx"><b>${T(b)}</b><small><span class="num">${b.units.length}</span> ${t('وحدات', 'units')} · <span class="num">${all.length}</span> ${t('درسًا', 'lessons')}</small>
            <div class="lr-pc"><b class="num" dir="ltr">${Math.round(avg * 100)}%</b>${ui.bar(avg)}</div><div class="lr-dist">${cnt.map((n, i) => `<span>${ui.mg(4 - i, 16)}${n}</span>`).join('')}</div></div></div>
          <div class="lr-quick mt3"><button data-go="skillmap">${ILL('skillmap', { size: 40 })}${t('خريطة المهارات', 'Skill map')}</button><button data-go="lesson-ref">${ILL('book', { size: 40 })}${t('آخر درس فتحته', 'Last lesson opened')}</button></div>
          ${ui.sec(t('الوحدات', 'Units'))}<div class="lr-units stagger">${b.units.map((u, k) => unitCard(u, bi, k)).join('')}</div>`);
      }
      const books = D(), f = EM.st.curFilter;
      const allU = books.flatMap((b, bi) => b.units.map((u, k) => ({ u, bi, k })));
      const sel = allU.filter(({ u, bi }) => f === 'all' || (f === 'p1' && bi === 0) || (f === 'p2' && bi === 1) || (f === 'weak' && priority(u)));
      if (f === 'weight') sel.sort((a, b) => b.u.w - a.u.w);
      const cov = allU.reduce((s, x) => s + x.u.p * x.u.w, 0) / totalW();
      const groups = f === 'weight' || f === 'weak' ? [[null, sel]] : books.map((b, bi) => [b, sel.filter((x) => x.bi === bi)]).filter((g) => g[1].length);
      return page(`<div class="card lr-sum stagger"><span class="art-wrap">${ILL('chart', { size: 88 })}</span><div class="tx"><b>${t('تغطية المنهج', 'Curriculum coverage')}</b><small>${t('مرجّحة بوزن كل وحدة في الامتحان · تقديرية', 'Weighted by each unit’s exam weight · estimate')}</small>
          <div class="lr-pc"><b class="num" dir="ltr">${Math.round(cov * 100)}%</b>${ui.bar(cov)}</div><button class="link t-label-s cp" style="min-height:40px;font-weight:600" data-open="readiness-info">${t('كيف تُحسب؟', 'How is it computed?')}</button></div></div>
        <div class="lr-quick mt3"><button data-go="exams">${ILL('exam', { size: 40 })}${t('أسئلة الدورات', 'Past papers')}</button><button data-go="fn-study">${ILL('function', { size: 40 })}${t('دراسة تابع', 'Function study')}</button></div>
        <div style="margin-top:var(--s4)">${ui.chips([{ k: 'all', label: t('الكل', 'All') }, { k: 'p1', label: t('الجزء الأول', 'Part 1') }, { k: 'p2', label: t('الجزء الثاني', 'Part 2') }, { k: 'weak', label: t('الأولويات', 'Priorities'), icon: 'target', count: allU.filter((x) => priority(x.u)).length }, { k: 'weight', label: t('الأعلى وزنًا', 'Highest weight') }], f, 'filter')}</div>
        ${groups.map(([b, list]) => `${ui.sec(b ? T(b) : f === 'weak' ? t('وحدات ضعيفة ووزنها عالٍ', 'Weak, high-weight units') : t('حسب الوزن في الامتحان', 'By exam weight'))}<div class="lr-units stagger">${list.map(({ u, bi, k }) => unitCard(u, bi, k)).join('')}</div>`).join('')}
        <p class="pad t-micro c3 mt4">${t('الأوزان تقديرية من توزيع علامات دورات 2019–2024، وليست رسمية.', 'Weights are estimates from the 2019–2024 sessions, not official.')}</p>`);
    },
    acts: {
      book(el) { EM.st.curBook = el.dataset.v; EM.refresh(); },
      filter(el) { EM.st.curFilter = el.dataset.v; EM.refresh(); },
    },
  });

  /* ═══════════ Unit detail ═══════════ */
  EM.reg({
    id: 'unit', sec: 'learn', ar: 'تفاصيل الوحدة', en: 'Unit detail', tab: 'learn', spec: 'SCR-CUR-02',
    render(p) {
      const { b, bi, u, ui: k } = findUnit(p), bac = EM.isBac(), cur = isCurrent(bi, k);
      const L = lessonsOf(u), mins = L.length * (bac ? 45 : 30);
      const next = cur ? EM.stationTarget(EM.findStation(bac ? 'b5' : 'g7')) : { go: 'lesson', p: {} };
      const nextName = cur ? T(EM.findStation(bac ? 'b5' : 'g7')) : T(L.find((l) => l.l < 3) || L[0]);
      const lessonLi = (l, i) => ui.li({ lead: `<span style="width:44px;display:grid;place-items:center">${ui.mg(l.l, 30)}</span>`, title: T(l), sub: `${T(EM.MASTERY[l.l])}${cur && i === 2 ? ` · <b class="cp">${t('أنت هنا', 'You are here')}</b>` : ''}`, go: 'lesson-ref', p: { b: bi, u: k, l: i } });
      if (u.soon) return ui.page({ title: `${t('الوحدة', 'Unit')} ${u.n}`, body: `<div class="lr-state">${ui.empty({ art: `<div class="art art-hero">${uArt(b, u, 132, 'lr-dim')}<span class="bdg">${ic('hourglass', 's20')}</span></div>`, title: T(u), body: t('هذه الوحدة تصل في تحديث محتوى قادم.', 'This unit arrives in a coming content update.'), btn: { label: t('ملفات المحتوى', 'Content files'), go: 'files', kind: 'ton' } })}</div>` });
      return ui.page({
        title: `${t('الوحدة', 'Unit')} ${u.n}`, acts: [{ icon: 'bookmark', act: 'save', label: t('احفظ', 'Save') }],
        body: `<div class="lr-hero"><div class="lr-band">${uArt(b, u, 150)}</div><span class="lr-ringb">${ui.ring(u.p, { size: 64, sw: 6, inner: `<b class="num" style="font-size:15px">${Math.round(u.p * 100)}%</b>` })}</span>
            <div class="lr-hbody stagger"><span class="overline">${T(b)}</span><h2>${T(u)}</h2>
            <div class="lr-stats"><div><b class="num">${L.length}</b><small>${t('دروس', 'lessons')}</small></div><div><b class="num">${mastered(u)}</b><small>${t('متقنة', 'mastered')}</small></div><div><b class="num" dir="ltr">≈${Math.round(mins / 60)}</b><small>${t('ساعات', 'hours')}</small></div></div>
            ${bac ? `<div class="banner mt3">${ic('target', 's20')}<div class="grow t-label-s">${t('وزن الوحدة في الامتحان', 'Exam weight of this unit')} <b class="num">${share(u.w)}%</b> ${t('تقريبًا', 'approx.')}${priority(u) ? ` · <b>${t('من أولوياتك', 'one of your priorities')}</b>` : ''}</div></div>` : ''}
            <div class="mt4">${ui.btn(t('تابع:', 'Continue:') + ' ' + nextName, Object.assign({ block: true, icon: 'play', cls: 'lr-cont' }, next))}</div></div></div>
          ${ui.sec(t('الدروس', 'Lessons'))}${ui.list(L.map(lessonLi))}
          ${ui.sec(t('اختبارات الوحدة', 'Unit tests'))}${ui.list([
            ui.li({ lead: la(ILL('exam', { size: 42 })), title: t('اختبار الوحدة', 'Unit test'), sub: t('12–20 سؤالًا · 80% للإتقان', '12–20 questions · 80% to master'), go: 'unit-test', p: { b: bi, u: k } }),
            ui.li({ lead: la(ILL('target', { size: 42 })), title: t('أثبت أنك تعرفها', 'Test out'), sub: t('8–12 سؤالًا صعبًا · 90% · مرة كل 24 ساعة', '8–12 hard questions · 90% · once every 24 h'), go: 'testout', p: { b: bi, u: k } }),
            bac ? ui.li({ lead: la(ILL('quiz', { size: 42 })), title: t('أسئلة الدورات من هذه الوحدة', 'Past-paper questions from this unit'), sub: t('مع سلّم التصحيح', 'With the mark scheme'), go: 'exams' }) : '',
          ].filter(Boolean))}
          <p class="pad t-micro c3 mt4">${t('الاختبارات تقيس، لا تعاقب: الخطأ يعود إليك في جولة إصلاح.', 'Tests measure, they never punish: mistakes return in a fix round.')}</p>`,
      });
    },
    acts: { save: () => EM.toast(t('حُفظت الوحدة في المحفوظات', 'Unit saved'), { icon: 'bookmark', action: { label: t('عرض', 'View'), fn: () => EM.go('saved') } }) },
  });

  /* ═══════════ Lesson reference card ═══════════ */
  const REF = {
    g9: {
      title: A('كسور مختزلة', 'Reduced fractions'), unit: A('الوحدة 1 · الأعداد والكسور', 'Unit 1 · Numbers & fractions'), art: 'fractions',
      rule: A('لاختزال كسر نقسم بسطه ومقامه على <b>قاسمهما المشترك الأكبر</b>. الكسر المختزل لا قاسم مشترك بين حدّيه إلا 1.', 'To reduce a fraction, divide top and bottom by their <b>greatest common divisor</b>. A reduced fraction has no common factor but 1.'),
      f: '\\frac{a}{b}=\\frac{a\\div d}{b\\div d},\\quad d=\\gcd(a,b)',
      ex: { q: '\\frac{12}{18}', steps: [[A('قواسم 12', 'Divisors of 12'), '1,\\ 2,\\ 3,\\ 4,\\ 6,\\ 12'], [A('قواسم 18', 'Divisors of 18'), '1,\\ 2,\\ 3,\\ 6,\\ 9,\\ 18'], [A('القاسم المشترك الأكبر 6', 'The GCD is 6'), '\\frac{12\\div 6}{18\\div 6}=\\frac{2}{3}']] },
      mis: [
        { bad: '\\frac{12}{18}=\\frac{6}{9}', good: '\\frac{2}{3}', why: A('القيمة صحيحة لكنه ليس مختزلًا: 6 و9 يقبلان القسمة على 3.', 'Right value, not reduced: 6 and 9 both divide by 3.') },
        { bad: '\\frac{12-6}{18-6}=\\frac{6}{12}', good: '\\frac{2}{3}', why: A('الاختزال قسمة لا طرح. الطرح يغيّر قيمة الكسر.', 'Reducing is dividing, not subtracting. Subtracting changes the value.') },
        { bad: '\\frac{12}{18}=\\frac{3}{2}', good: '\\frac{2}{3}', why: A('الكسر انقلب: 12/18 أصغر من 1.', 'The fraction flipped: 12/18 is less than 1.') },
      ],
      tip: A('اختبر سريعًا: إذا كان البسط والمقام زوجيين، فالكسر غير مختزل.', 'Quick test: if top and bottom are both even, it is not reduced.'),
      rel: [A('القاسم المشترك الأكبر', 'Greatest common divisor'), A('جمع الكسور', 'Adding fractions'), A('الأعداد العادية', 'Rational numbers')],
    },
    bac: {
      title: A('إزالة عدم التعيين 0/0', 'Removing 0/0'), unit: A('الوحدة 2 · التوابع: النهايات والاستمرار', 'Unit 2 · Functions: limits & continuity'), art: 'limit',
      rule: A(`إذا أعطى التعويض المباشر <b dir="ltr" class="num">0/0</b> فهي حالة عدم تعيين. نحلّل البسط والمقام، نختصر العامل المشترك ${M('(x-a)')}، ثم نعوّض.`, `If direct substitution gives <b dir="ltr" class="num">0/0</b>, it is indeterminate. Factor top and bottom, cancel the common factor ${M('(x-a)')}, then substitute.`),
      f: '\\lim_{x\\to a}\\frac{(x-a)\\,g(x)}{(x-a)\\,h(x)}=\\frac{g(a)}{h(a)}',
      ex: { q: '\\lim_{x\\to 3}\\frac{x^{2}-9}{x-3}', steps: [[A('التعويض يعطي حالة عدم تعيين', 'Substitution gives an indeterminate form'), '\\frac{0}{0}'], [A('نحلّل البسط', 'Factor the numerator'), '\\frac{(x-3)(x+3)}{x-3}=x+3,\\ x\\ne 3'], [A('نعوّض', 'Substitute'), '\\lim_{x\\to 3}(x+3)=6']] },
      ex2: { q: '\\lim_{x\\to 3}\\frac{\\sqrt{x+1}-2}{x-3}', a: '\\frac{1}{4}', how: A('مع الجذر: نضرب بالمرافق √(x+1) + 2.', 'With a root: multiply by the conjugate √(x+1) + 2.') },
      mis: [
        { bad: '\\frac{0}{0}=0', goodT: A('عدم تعيين', 'indeterminate'), why: A('0/0 ليست عددًا. هي إشارة إلى أن العمل لم ينتهِ.', '0/0 is not a number; it says the work is not done.') },
        { bad: '\\frac{x^{2}-9}{x-3}=\\frac{x^{2}}{x}-3', good: 'x+3', why: A('نختصر العوامل لا الحدود.', 'Cancel factors, not terms.') },
        { bad: '\\frac{(x-3)(x+3)}{x-3}=x-3', good: 'x+3', why: A('العامل الذي يُختصر هو (x − 3)، فيبقى (x + 3).', '(x − 3) cancels, so (x + 3) remains.') },
      ],
      tip: A('في الامتحان: اكتب «حالة عدم تعيين» صراحة قبل التحليل، فالمصحح يبحث عنها.', 'In the exam, write “indeterminate form” before factoring; markers look for it.'),
      rel: [A('النهاية عند عدد حقيقي', 'Limit at a real number'), A('الاستمرار', 'Continuity'), A('المقارب المائل', 'Oblique asymptote')],
    },
  };
  EM.reg({
    id: 'lesson-ref', sec: 'learn', ar: 'بطاقة الدرس', en: 'Lesson reference', tab: 'learn', spec: 'SCR-CUR-03',
    render() {
      const R = REF[EM.st.stage];
      return ui.page({
        title: T(R.title), acts: [{ icon: 'bookmark', act: 'save', label: t('احفظ', 'Save') }],
        body: `<div class="lr-refhd stagger"><div class="tx"><span class="overline">${T(R.unit)}</span><h1 class="t-h1">${T(R.title)}</h1></div>${ILL(R.art, { size: 88 })}</div>
          <div class="lr-rule stagger"><span class="overline">${t('القاعدة', 'The rule')}</span><p>${T(R.rule)}</p>${MB(R.f)}</div>
          ${ui.sec(t('مثال محلول', 'Worked example'))}<div class="pad"><div class="card"><div class="mb">${M(R.ex.q)}</div>
            <div class="steps-tl lr-ex">${R.ex.steps.map((s, i) => `<div class="step done"><span class="n">${i + 1}</span><span class="t-body-s c2">${T(s[0])}</span>${MB(s[1])}</div>`).join('')}</div>
            ${R.ex2 ? `<div class="hr" style="margin:var(--s3) 0"></div><div class="row between"><div><span class="overline">${t('حالة ثانية', 'Second case')}</span><p class="t-label-s c2 mt1">${T(R.ex2.how)}</p></div></div><div class="mb s mt2">${M(R.ex2.q + '=' + R.ex2.a)}</div>` : ''}</div></div>
          ${ui.sec(t('أخطاء شائعة', 'Common mistakes'))}<div class="lr-mis">${R.mis.map((x) => `<div class="card"><span class="itile sm bad">${ic('close', 's18')}</span><div class="grow"><div class="x"><s>${M(x.bad)}</s>${ic('chevF', 's16 c3')}<span class="cok">${x.goodT ? `<b>${T(x.goodT)}</b>` : M(x.good)}</span></div><p class="t-label-s c2 mt1">${T(x.why)}</p></div></div>`).join('')}</div>
          <div class="lr-tip">${ILL('lightbulb', { size: 56 })}<p><b>${t('نصيحة', 'Tip')}:</b> ${T(R.tip)}</p></div>
          ${ui.sec(t('مهارات مرتبطة', 'Related skills'))}<div class="chips">${R.rel.map((r) => `<button class="chip" data-go="skillmap">${ic('mosaic')}${T(r)}</button>`).join('')}</div>`,
        foot: `<div class="row gap2">${ui.btn('', { kind: 'ton', icon: 'calc', go: EM.isBac() ? 'solver' : 'calc', label: t('أداة', 'Tool'), cls: 'lr-tool' })}${ui.btn(t('تدرّب على هذا الدرس', 'Practise this lesson'), { block: true, size: 'lg', go: 'lesson', icon: 'play', cls: 'grow' })}</div>`, footSep: true,
      });
    },
    acts: { save: () => EM.toast(t('حُفظ الدرس في المحفوظات', 'Lesson saved'), { icon: 'bookmark', action: { label: t('عرض', 'View'), fn: () => EM.go('saved') } }) },
  });

  /* ═══════════ Coming soon (sheet) ═══════════ */
  EM.reg({
    id: 'soon', sec: 'learn', ar: 'وحدة قادمة', en: 'Coming soon', overlay: true, base: 'cur', spec: 'SCR-CUR-04',
    render(p) {
      let u = null, b = null;
      if (p.n) D().forEach((bk) => bk.units.forEach((x) => { if (!u && x.n === p.n) { u = x; b = bk; } }));
      return `<div class="lr-soon lr-state"><div class="art art-hero">${u ? `${uArt(b, u, 128, 'lr-dim')}<span class="bdg">${ic('hourglass', 's20')}</span>` : ILL('hourglass', { size: 120 })}</div>
        <h2>${u ? T(u) : t('هذه الوحدة قادمة', 'This unit is coming')}</h2><p class="t-body-s c2" style="max-width:32ch">${t('تصل في تحديث محتوى قادم، مجانًا وعبر ملف تثبّته دون إنترنت. لا شيء هنا يُفتح بالجواهر.', 'It arrives in a coming content update, free, via a file you install offline. Nothing here unlocks with gems.')}</p></div>
        <div class="col gap2 mt6">${ui.btn(t('حسنًا', 'OK'), { block: true, close: true })}${ui.btn(t('ملفات المحتوى', 'Content files'), { kind: 'txt', block: true, go: 'files' })}</div>`;
    },
  });

  /* ═══════════ Search ═══════════ */
  const TOOLS = [
    { id: 'calc', i: 'calc', a: 'calculator', ar: 'الحاسبة', en: 'Calculator', k: 'حاسبة حساب كسر calculator fraction' },
    { id: 'solver', i: 'steps', a: 'algebra', ar: 'الحلّال خطوة بخطوة', en: 'Step-by-step solver', k: 'حل معادلة حلال solve equation' },
    { id: 'graph-lab', i: 'graph', a: 'function', ar: 'مختبر الرسم', en: 'Graph lab', k: 'رسم منحنى تابع graph curve function' },
    { id: 'fn-study', i: 'fx', a: 'derivative', ar: 'دراسة تابع', en: 'Function study', k: 'دراسة تابع تغيرات نهاية مشتق function study limit derivative', bac: true },
  ];
  const norm = (s) => s.toLowerCase().replace(/[ًٌٍَُِّْ]/g, '').replace(/[أإآ]/g, 'ا').replace(/ة/g, 'ه').replace(/ى/g, 'ي');
  const hl = (txt, q) => { if (!q) return txt; const i = norm(txt).indexOf(norm(q)); return i < 0 ? txt : `${txt.slice(0, i)}<mark>${txt.slice(i, i + q.length)}</mark>${txt.slice(i + q.length)}`; };
  function searchResults(q) {
    const nq = norm(q.trim()); if (!nq) return null;
    const units = [], lessons = [], tools = [];
    D().forEach((b, bi) => b.units.forEach((u, k) => {
      if (norm(u.ar + ' ' + u.en).includes(nq)) units.push(ui.li({ lead: la(uArt(b, u, 42), u.soon ? 'dim' : ''), title: hl(T(u), q), sub: T(b), go: u.soon ? 'soon' : 'unit', p: u.soon ? { n: u.n } : { b: bi, u: k } }));
      u.lessons.forEach((l, i) => { if (norm(l[0] + ' ' + l[1]).includes(nq)) lessons.push(ui.li({ lead: `<span style="width:48px;display:grid;place-items:center">${ui.mg(l[2], 26)}</span>`, title: hl(EM.st.lang === 'ar' ? l[0] : l[1], q), sub: `${t('الوحدة', 'Unit')} <span class="num">${u.n}</span> · ${T(u)}`, go: 'lesson-ref', p: { b: bi, u: k, l: i } })); });
    }));
    TOOLS.filter((x) => (!x.bac || EM.isBac()) && norm(x.ar + ' ' + x.en + ' ' + x.k).includes(nq)).forEach((x) => tools.push(ui.li({ lead: la(ILL(x.a, { size: 42 })), title: hl(T(x), q), go: x.id })));
    return { units, lessons, tools, n: units.length + lessons.length + tools.length };
  }
  const resultsHTML = (q) => {
    const r = searchResults(q);
    if (!r) return `${ui.sec(t('عمليات بحث سابقة', 'Recent searches'))}<div class="lr-recent">${(EM.isBac() ? (EM.st.lang === 'ar' ? ['نهاية', 'المشتق', 'لوغاريتم'] : ['limit', 'derivative', 'logarithm']) : (EM.st.lang === 'ar' ? ['كسر', 'الجذر', 'متطابقات'] : ['fraction', 'root', 'identities'])).map((s) => `<button class="chip" data-act="q" data-v="${s}">${ic('history')}${s}</button>`).join('')}</div>
      ${ui.sec(t('اقتراحات', 'Suggestions'))}${ui.list((EM.isBac() ? [['function', t('دراسة تابع كاملة', 'A full function study'), 'fn-study'], ['exam', t('دورة 2024 · الجلسة الأولى', '2024 session · first sitting'), 'exams'], ['limit', t('إزالة عدم التعيين', 'Removing 0/0'), 'lesson-ref']] : [['fractions', t('كسور مختزلة', 'Reduced fractions'), 'lesson-ref'], ['calculator', t('الحاسبة', 'Calculator'), 'calc'], ['skillmap', t('خريطة المهارات', 'Skill map'), 'skillmap']]).map(([a, l, g]) => ui.li({ lead: la(ILL(a, { size: 42 })), title: l, go: g })))}
      <div class="lr-shint">${ILL('magnifier', { size: 44 })}<p>${t('ابحث باسم الدرس كما في الكتاب، أو باسم أداة.', 'Search by the lesson name as in the book, or by a tool name.')}</p></div>`;
    if (!r.n) {
      const why = norm(q).includes(norm('مصفوف')) || norm(q).includes('matri') ? t('المصفوفات ليست في منهج البكالوريا السوري.', 'Matrices are not in the Syrian BAC curriculum.') : (norm(q).includes(norm('تكامل')) || norm(q).includes('integ')) && !EM.isBac() ? t('التكامل من منهج البكالوريا، لا التاسع.', 'Integration is BAC material, not Grade 9.') : t('جرّب كلمة أقصر، أو ابحث باسم الدرس كما في الكتاب.', 'Try a shorter word, or the lesson name as in the book.');
      return ui.empty({ art: `<div class="art art-hero">${ILL('empty-search', { size: 136 })}</div>`, title: t(`لا نتائج لـ «${EM.esc(q)}»`, `No results for “${EM.esc(q)}”`), body: why, btn: { label: t('امسح البحث', 'Clear search'), act: 'q', data: { v: '' }, kind: 'ton' } });
    }
    return `<div class="lr-res">${r.units.length ? ui.sec(t('الوحدات', 'Units')) + ui.list(r.units) : ''}${r.lessons.length ? ui.sec(t('الدروس', 'Lessons')) + ui.list(r.lessons) : ''}${r.tools.length ? ui.sec(t('الأدوات', 'Tools')) + ui.list(r.tools) : ''}</div>`;
  };
  EM.reg({
    id: 'search', sec: 'learn', ar: 'البحث', en: 'Search', tab: 'learn', spec: 'SCR-CUR-05', states: ['default', 'empty'],
    render(p, c) {
      const q = c.state === 'empty' ? (EM.isBac() ? t('مصفوفة', 'matrix') : t('تكامل', 'integral')) : p.q != null ? p.q : (EM.st.searchQ || '');
      return `<header class="top">${ui.backBtn({})}<label class="lr-search">${ic('search', 's20 c3')}<input type="search" data-input="type" value="${EM.esc(q)}" placeholder="${t('ابحث عن درس أو وحدة أو أداة', 'Search lessons, units or tools')}" aria-label="${t('بحث', 'Search')}" enterkeyhint="search"></label></header>
        <div class="scr-body" data-res>${resultsHTML(q)}</div>`;
    },
    mount(root) { const i = root.querySelector('input'); if (!EM.st.static && !EM.st.embed) setTimeout(() => i && i.focus({ preventScroll: true }), 350); },
    acts: {
      type(el) { EM.st.searchQ = el.value; el.closest('.scr').querySelector('[data-res]').innerHTML = resultsHTML(el.value); },
      q(el) { const s = el.closest('.scr'), i = s.querySelector('input'); i.value = el.dataset.v; EM.st.searchQ = i.value; s.querySelector('[data-res]').innerHTML = resultsHTML(i.value); i.focus({ preventScroll: true }); },
    },
  });

  /* ═══════════ Saved ═══════════ */
  const KIND_ART = { lesson: 'book', example: 'notebook', mistake: 'pencil', exam: 'exam' };
  const SAVED = {
    g9: [
      { k: 'lesson', icon: 'book', title: A('كسور مختزلة', 'Reduced fractions'), sub: A('بطاقة درس · الوحدة 1', 'Lesson card · Unit 1'), go: 'lesson-ref' },
      { k: 'example', icon: 'steps', title: A('مثال: اختزال 30/45', 'Example: reducing 30/45'), m: '\\frac{30}{45}=\\frac{2}{3}', go: 'lesson-ref' },
      { k: 'mistake', icon: 'wrench', title: A('جمع الكسور', 'Adding fractions'), m: '\\frac{2}{3}+\\frac{1}{4}=\\frac{11}{12}', go: 'mistakes' },
      { k: 'lesson', icon: 'book', title: A('الجذر التربيعي لعدد موجب', 'Square root of a positive number'), sub: A('بطاقة درس · الوحدة 1', 'Lesson card · Unit 1'), go: 'lesson-ref' },
    ],
    bac: [
      { k: 'lesson', icon: 'book', title: A('إزالة عدم التعيين 0/0', 'Removing 0/0'), sub: A('بطاقة درس · الوحدة 2', 'Lesson card · Unit 2'), go: 'lesson-ref' },
      { k: 'example', icon: 'steps', title: A('مثال: الضرب بالمرافق', 'Example: the conjugate'), m: '\\lim_{x\\to 3}\\frac{\\sqrt{x+1}-2}{x-3}=\\frac{1}{4}', go: 'lesson-ref' },
      { k: 'mistake', icon: 'wrench', title: A('عدم التعيين 0/0', 'Indeterminate 0/0'), m: '\\lim_{x\\to 2}\\frac{x^{2}-4}{x-2}=4', go: 'mistakes' },
      { k: 'exam', icon: 'timer', title: A('دورة 2023 · المسألة الثانية', '2023 session · problem 2'), sub: A('دراسة تابع كسري · 60 علامة', 'Rational function study · 60 marks'), go: 'exams' },
    ],
  };
  EM.st.savedF = EM.st.savedF || 'all';
  EM.reg({
    id: 'saved', sec: 'learn', ar: 'المحفوظات', en: 'Saved', tab: 'learn', spec: 'SCR-CUR-06', states: ['default', 'empty'],
    render(p, c) {
      const items = c.state === 'empty' ? [] : SAVED[EM.st.stage].filter((x) => !x.gone), f = EM.st.savedF;
      if (!items.length) return ui.page({ title: t('المحفوظات', 'Saved'), body: ui.empty({ art: `<div class="art art-hero">${ILL('empty-notebook', { size: 136 })}</div>`, title: t('لا شيء محفوظ بعد', 'Nothing saved yet'), body: t('اضغط رمز الحفظ في أي درس أو مثال أو خطأ لتجده هنا.', 'Tap the save icon on any lesson, example or mistake to find it here.'), btn: { label: t('تصفّح المنهج', 'Browse the curriculum'), tab: 'learn', kind: 'ton' } }) });
      const kinds = [['all', t('الكل', 'All')], ['lesson', t('دروس', 'Lessons')], ['example', t('أمثلة', 'Examples')], ['mistake', t('أخطاء', 'Mistakes')]].concat(EM.isBac() ? [['exam', t('دورات', 'Papers')]] : []);
      const list = items.filter((x) => f === 'all' || x.k === f);
      return ui.page({
        title: t('المحفوظات', 'Saved'),
        body: `${ui.chips(kinds.map(([k, l]) => ({ k, label: l, count: k === 'all' ? items.length : items.filter((x) => x.k === k).length })), f, 'f')}
          <div class="list lr-sv mt3 stagger">${list.map((x) => `<div class="li"><button class="row grow" style="gap:var(--s3);text-align:start;min-height:48px" data-go="${x.go}">${la(ILL(KIND_ART[x.k], { size: 42 }))}<span class="tx"><b>${T(x.title)}</b>${x.m ? `<small>${M(x.m)}</small>` : `<small>${T(x.sub)}</small>`}</span></button>${ui.ibtn('bookmark', { act: 'rm', data: { id: SAVED[EM.st.stage].indexOf(x) }, label: t('أزل من المحفوظات', 'Remove from saved'), cls: 'cp' })}</div>`).join('') || `<div class="li"><span class="tx"><small>${t('لا عناصر من هذا النوع.', 'No items of this kind.')}</small></span></div>`}</div>`,
      });
    },
    acts: {
      f(el) { EM.st.savedF = el.dataset.v; EM.refresh(); },
      rm(el) { const x = SAVED[EM.st.stage][+el.dataset.id]; x.gone = true; EM.refresh(); EM.toast(t('أُزيل من المحفوظات', 'Removed from saved'), { icon: 'bookmark', action: { label: t('تراجع', 'Undo'), fn: () => { x.gone = false; EM.refresh(); } } }); },
    },
  });

  /* ═══════════ Offline content files ═══════════ */
  const PACKS = () => (EM.isBac()
    ? [{ ext: 'BAC', a: 'books', n: A('منهج البكالوريا العلمي 2023–2024', 'Scientific BAC curriculum 2023–24'), v: '1.3', mb: 24, ok: true }, { ext: 'EXM', a: 'exam', n: A('أسئلة الدورات 2019–2024', 'Past papers 2019–2024'), v: '1.1', mb: 42, ok: true }, { ext: 'FIG', a: 'geoset', n: A('الرسوم والأشكال', 'Figures & graphs'), v: '1.0', mb: 6, ok: true }]
    : [{ ext: 'G9', a: 'books', n: A('منهج التاسع 2025–2026', 'Grade 9 curriculum 2025–26'), v: '1.3', mb: 18, ok: true }, { ext: 'GAM', a: 'gamepad', n: A('ألعاب التاسع', 'Grade 9 games'), v: '1.0', mb: 9, ok: true }, { ext: 'FIG', a: 'geoset', n: A('الرسوم والأشكال', 'Figures & graphs'), v: '1.0', mb: 6, ok: true }]);
  EM.reg({
    id: 'files', sec: 'learn', ar: 'ملفات المحتوى', en: 'Content files', tab: 'learn', spec: 'SCR-CUR-07 · SAF', states: ['default', 'empty', 'error', 'offline'],
    render(p, c) {
      const intro = `<div class="lr-fin">${ILL('backpack', { size: 76 })}<p>${t('المحتوى يصل في ملفات تثبّتها من جهازك، من صديق أو من المدرسة، دون أي تنزيل من الإنترنت.', 'Content comes as files you install from your phone, from a friend or school, with no download from the internet.')}</p></div>`;
      const pick = ui.btn(t('ثبّت ملف محتوى', 'Install a content file'), { block: true, size: 'lg', act: 'pick', icon: 'folder' });
      if (c.state === 'empty') return ui.page({ title: t('ملفات المحتوى', 'Content files'), body: intro + ui.empty({ art: `<div class="art art-hero">${ILL('empty-box', { size: 128 })}</div>`, title: t('لا توجد ملفات محتوى', 'No content files'), body: t('اختر ملفًا ينتهي بـ <span dir="ltr">.enpack</span> لتثبيته.', 'Choose a file ending in <span dir="ltr">.enpack</span> to install it.') }), foot: pick });
      if (c.state === 'error') return ui.page({ title: t('ملفات المحتوى', 'Content files'), body: `<div class="lr-state">${ui.empty({ art: `<div class="art art-hero">${ILL('shield', { size: 128 })}<span class="bdg bad">${ic('close', 's20')}</span></div>`, title: t('تعذّر تثبيت الملف', "The file couldn't be installed"), body: t('توقيع الملف غير صالح أو أنه ناقص. المحتوى المثبّت سابقًا لم يتأثر.', "The file's signature is invalid or it is incomplete. Installed content is unaffected."), btn: { label: t('اختر ملفًا آخر', 'Choose another file'), act: 'pick', icon: 'folder' }, btn2: { label: t('عودة', 'Back'), act: 'retry' } })}</div>` });
      if (c.state === 'offline') return ui.page({ title: t('ملفات المحتوى', 'Content files'), body: `<div class="lr-state">${ui.empty({ art: `<div class="art art-hero">${ILL('empty-search', { size: 120 })}</div>`, title: t('لم نجد ملفات المحتوى', 'Content files not found'), body: t('ربما نُقلت أو أُزيلت بطاقة الذاكرة. الدروس المثبّتة داخل التطبيق ما زالت تعمل.', 'They may have moved, or the memory card was removed. Lessons installed inside the app still work.') })}</div>${ui.sec(t('ملفات مفقودة', 'Missing files'))}${ui.list(PACKS().slice(1).map((x) => ui.li({ lead: la(ILL(x.a, { size: 42 }) + `<em class="lr-xb">${x.ext}</em>`, 'dim'), title: T(x.n), sub: t('غير موجود في مكانه', 'Not in its place'), end: ic('alert', 's20 cbad'), chev: false })))}`, foot: `<div class="col gap2">${ui.btn(t('حدّد مكان الملفات', 'Locate the files'), { block: true, size: 'lg', act: 'pick', icon: 'folder' })}${ui.btn(t('تجاهل الآن', 'Ignore for now'), { kind: 'txt', block: true, back: true })}</div>` });
      const packs = PACKS(), used = packs.reduce((s, x) => s + x.mb, 0);
      return ui.page({
        title: t('ملفات المحتوى', 'Content files'), acts: [{ icon: 'refresh', act: 'check', label: t('افحص الملفات', 'Check files') }],
        body: `${intro}<div class="card lr-store mt4"><div class="row between"><b class="t-label">${t('المساحة على الجهاز', 'Space on device')}</b><span class="t-label-s c2"><span class="num">${used}</span> MB / <span class="num">3.2</span> GB ${t('متاحة', 'free')}</span></div>
            <div class="seg3">${packs.map((x, i) => `<i style="width:${(x.mb / used) * 100}%;background:var(${['--pri', '--acc', '--hint'][i]})"></i>`).join('')}</div>
            <div class="row gap3 t-micro c2" style="flex-wrap:wrap">${packs.map((x, i) => `<span class="row gap1"><i style="width:8px;height:8px;border-radius:2px;background:var(${['--pri', '--acc', '--hint'][i]})"></i>${x.ext} <span class="num">${x.mb}</span> MB</span>`).join('')}</div></div>
          ${ui.sec(t('مثبّت على الجهاز', 'Installed on this device'))}${ui.list(packs.map((x) => ui.li({ lead: la(ILL(x.a, { size: 42 }) + `<em class="lr-xb">${x.ext}</em>`), title: T(x.n), sub: `${t('الإصدار', 'Version')} <span class="num">${x.v}</span> · <span class="num">${x.mb}</span> MB`, end: `<span class="tag ok">${ic('check')}${t('سليم', 'OK')}</span>`, chev: false })))}
          <div class="pad mt4">${ui.banner('info', t('تحديث جديد؟ ثبّت الملف الأحدث فوق القديم، ويبقى تقدّمك كما هو.', 'A new update? Install the newer file over the old one; your progress stays.'))}</div>`,
        foot: pick,
      });
    },
    acts: {
      pick: () => EM.toast(t('يفتح منتقي الملفات في النظام…', 'Opening the system file picker…'), { icon: 'folder' }),
      check: () => EM.toast(t('فُحصت 3 ملفات: كلها سليمة', 'Checked 3 files: all OK'), { icon: 'shieldcheck' }),
    },
  });
})();
