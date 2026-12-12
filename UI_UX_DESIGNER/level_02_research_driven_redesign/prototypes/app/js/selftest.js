/* Round 2 · self-test of what the screens actually do (not copies of the numbers).
   Open #selftest: it runs the real graders, the plan, the shuffles and the review flows, then shows
   one line per check and a last line "SELFTEST <pass>/<total>". checks/selftest.sh runs it headless. */
(function () {
  const W = (ms) => new Promise((r) => setTimeout(r, ms));
  const top = () => { const s = [...document.querySelectorAll('#viewport .scr:not(.leaving)')]; return s[s.length - 1] || document.querySelector('#viewport'); }; /* the live screen, not one still animating out */

  async function run() {
    const R = []; const ok = (name, cond, info) => R.push([name, !!cond, info === undefined ? '' : String(info)]);
    const T = EM._t, X = EM.EX, D = EM.data; const lang = EM.state.lang; EM.state.lang = 'ar'; EM.clearForced(); EM.state.stage = 'g9';

    /* composite part b: what the keypad types (U+2212) must score like ASCII */
    const B = T.PARTS[1];
    ok('composite b: keypad 3(x−1)(x+1) = 2/2', T.grade(B, '3(x−1)(x+1)')[0] === 2);
    ok('composite b: 3(x+1)(x−1) = 2/2', T.grade(B, '3(x+1)(x−1)')[0] === 2);
    ok('composite b: 3x^2−3 = 1/2 (not factored)', T.grade(B, '3x^2−3')[0] === 1);
    ok('composite b: 3x^2−2 = 0/2', T.grade(B, '3x^2−2')[0] === 0);
    const Dp = T.PARTS[3];
    ok('composite d: signs given by the student are marked', T.grade(Dp, { c: [0, 1], i: 1, sg: ['−', '−', '+', '+'] })[0] === 3 && T.grade(Dp, { c: [0, 1], i: 1, sg: ['−', '+', '+', '+'] })[0] === 2);

    /* quiz: reduced form, keypad minus, diagnosis per option */
    const q7 = T.BANK.g9[6];
    ok('quiz: 1/8 right', T.isRight(q7, '1/8')); ok('quiz: 2/16 not reduced → wrong', !T.isRight(q7, '2/16')); ok('quiz: 0.125 not a fraction → wrong', !T.isRight(q7, '0.125'));
    ok('quiz bac: keypad −2 at f′ = 0 is wrong, 2 right', !T.isRight(T.BANK.bac[5], '−2') && T.isRight(T.BANK.bac[5], '2'));
    ok('quiz: gcd → 72 is diagnosed as the LCM', /المضاعف/.test(T.whyWrong(T.BANK.g9[1], 3)[0]));
    ok('quiz: every distractor has its own diagnosis', ['g9', 'bac'].every((st) => T.BANK[st].every((it) => it.input || [1, 2, 3].every((k) => it.md && it.md[k]))));
    for (const st of ['g9', 'bac']) { const pos = T.BANK[st].map((it, i) => (it.o ? T.perm(it.o().length, 7919 + 4 + i * 31).indexOf(it.a) : -1)).filter((x) => x >= 0);
      const always = Math.max(...[0, 1, 2, 3].map((k) => pos.filter((x) => x === k).length));
      ok(`quiz ${st}: options shuffled (always-the-same-letter scores ≤ 50%)`, always <= pos.length / 2, pos.join('')); }

    /* exercise graders */
    const C = (ty, a) => X[ty].check(a);
    ok('input: 4/3 → “flipped the fraction”', /قلبت/.test(C('input', '4/3').fb)); ok('input: −3/−4 is not called a decimal', !/عشري/.test(C('input', '-3/-4').fb || ''));
    ok('blanks: 6, 6 → middle term not blamed', !/الحد الأوسط/.test(C('blanks', { s: ['6', '6'], f: 1 }).fb));
    ok('order: the second valid order is accepted', (C('order', [1, 0, 2, 3]).r === 'form' && C('order', [1, 0, 2, 3]).accept) || C('order', [1, 0, 2, 3]).r === 'ok');
    ok('true/false: a wrong reason is wrong', C('tf', { v: 0, r: 1 }).r === 'bad');
    ok('steps: x = −1 (outside the domain) is wrong', C('steps', { done: ['ln(x(x-2))=ln3', 'x(x-2)=3', 'x^2-2x-3=0', '(x-3)(x+1)=0'], cur: 'x=-1' }).r === 'bad');
    ok('steps: a bare x = 3 asks for the steps', C('steps', { done: [], cur: 'x=3' }).r === 'form');
    ok('plot: swapped B is named B', /B/.test(C('plot', { A: [2, -1], B: [3, -1] }).fb) && !/\(2, -1\)/.test(C('plot', { A: [2, -1], B: [3, -1] }).fb));
    ok('match: the ln x / 1/x swap is diagnosed cleanly', /بدّلت/.test(C('match', { m: { 0: 0, 1: 3, 2: 2, 3: 1, 4: 4 }, p: null }).fb));
    ok('find the error: 6(1+2x)^2 is factored', C('finderr', { line: 1, fix: '6(1+2x)^2' }).r === 'ok');
    ok('geometry: the wrong preset is reachable by drag (≤ 4.6)', X.geometry.pre.wrong.h <= 4.6);

    /* reverse plan: prerequisites first; the banner names a pace that really covers everything */
    for (const k of [3, 4, 5, 6, 7]) { const P = EM.ui.compilePlan(k); const idx = (n) => P.rows.findIndex((r) => r.u.n === n);
      const bad = P.rows.filter((r) => D.pres(r.u).some((pn) => { const pu = D.units('bac').find((u) => u.n === pn); return pu.progress < 0.85 && idx(pn) > idx(r.u.n); }));
      ok(`plan ${k}/week: every prerequisite with work left comes first`, !bad.length, bad.map((r) => r.u.n).join(','));
      if (P.coverage < 100) { const full = [k + 1, k + 2, k + 3, k + 4].find((q) => q <= 7 && EM.ui.compilePlan(q).coverage === 100); ok(`plan ${k}/week: banner pace ${full || 'none'} covers 100%`, !full || EM.ui.compilePlan(full).coverage === 100, `${P.coverage}%`); } }
    ok('plan: integration needs ln and exp', JSON.stringify(D.pres(D.units('bac').find((u) => u.n === 7))) === '[5,6]');

    /* review data */
    ok('fix-round twin m4 tests the same misconception (a non-square root)', /√5/.test(T.TWIN.m4.q()));
    ok('notebook: no English question text in Arabic', D.mistakes.bac.every((x) => Array.isArray(x.q) || !/[a-z]{3,}/.test(String(x.q).replace(/lim|ln|sin|cos|tan|gcd/g, ''))) && D.mistakes.g9.every((x) => Array.isArray(x.q) || !/[a-z]{3,}/.test(String(x.q).replace(/gcd/g, ''))));

    /* flows (rendered through the router) */
    const keep = D.mistakes.g9.map((x) => x.status);
    EM.reset('fix-round', {}, 'none'); await W(80); EM.reset('fix-round', { i: 9, res: '10000' }, 'none'); await W(80);
    ok('fix round: only right answers close a mistake', D.mistakes.g9.filter((x, i) => x.status === 'fixed' && keep[i] === 'open').length === 1 && /1 من 5/.test(top().innerText), top().innerText.slice(0, 60));
    D.mistakes.g9.forEach((x, i) => { x.status = keep[i]; });
    EM.reset('fix-round', {}, 'none'); await W(80); EM.reset('fix-round', { i: 9, res: '2000' }, 'none'); await W(80);
    ok('fix round: zero right → no “fixed” claim', /لم يُغلق/.test(top().innerText)); D.mistakes.g9.forEach((x, i) => { x.status = keep[i]; });
    EM.reset('quiz', { mode: 'unit' }, 'none'); await W(60); EM.assess.done = true; EM.reset('quiz-review', { mode: 'unit' }, 'none'); await W(60);
    ok('quiz: a submitted attempt cannot be reopened', /سُلّمت/.test(top().innerText)); EM.assess.done = false;
    EM.reset('quiz-result', { mode: 'unit', pre: '10000000' }, 'none'); await W(60);
    ok('unit test 1/8: no “you’re close”', !/اقتربت/.test(top().innerText) && /لم تنجح بعد/.test(top().innerText));
    /* round 3: assessment lengths (§8) and the 24-hour test-out rule */
    { const st0 = EM.state.stage; const L = {}; for (const st of ['g9', 'bac']) { EM.clearForced(); EM.state.stage = st; L[st] = ['quiz', 'unit', 'testout'].map((m) => T.items(m).length); }
      ok('lengths: quiz 6–10, unit 12–20 (G9 15), test-out 8–12', L.g9[0] >= 6 && L.g9[0] <= 10 && L.bac[0] >= 6 && L.bac[0] <= 10 && L.g9[1] === 15 && L.bac[1] >= 12 && L.bac[1] <= 20 && L.g9[2] >= 8 && L.g9[2] <= 12 && L.bac[2] >= 8 && L.bac[2] <= 12, JSON.stringify(L));
      EM.clearForced(); EM.state.stage = 'g9'; ok('test-out uses hard items only', T.items('testout').every((it) => it.h));
      const k = 'em-testout-g9'; localStorage.setItem(k, String(Date.now())); EM.assess.mode = null; EM.reset('quiz', { mode: 'testout' }, 'none'); await W(60);
      ok('test-out: a second attempt within 24 h is blocked', /24/.test(top().innerText) && !top().querySelector('.opt'), top().innerText.slice(0, 80));
      localStorage.setItem(k, String(Date.now() - 25 * 3600 * 1000)); EM.reset('quiz', { mode: 'testout' }, 'none'); await W(60);
      ok('test-out: open again after 24 h', !!top().querySelector('.opt')); localStorage.removeItem(k); EM.clearForced(); EM.state.stage = st0; }
    ok('mock exam: duration comes from one profile, flagged unverified', T.EXAM_PROFILE && T.EXAM_PROFILE.minutes > 0 && T.EXAM_PROFILE.verified === false);
    /* round 3: the hint ladder has four rungs for every type, the last one is the full solution and is not counted */
    ok('hints: every exercise type has three written rungs', Object.keys(EM.EX).every((k) => EM.EX[k].ladder && EM.EX[k].ladder.length === 3 && EM.EX[k].ladder.every((f) => typeof f === 'function' && f().length > 10)), Object.keys(EM.EX).filter((k) => !(EM.EX[k].ladder && EM.EX[k].ladder.length === 3)).join(','));
    EM.reset('ex', { type: 'input', state: 'empty' }, 'none'); await W(80);
    ok('hints: no hint before the first attempt', top().querySelector('.pl-hint') && top().querySelector('.pl-hint').disabled);
    EM.reset('ex', { type: 'input', state: 'hint', rungs: 4 }, 'none'); await W(80);
    { const li = top().querySelectorAll('.ladder li'); ok('hints: four rungs, the last is the full solution with the not-counted note', li.length === 4 && li[3].classList.contains('full') && /الإجابة/.test(li[3].innerText) && /لا يُحسب/.test(li[3].innerText) && top().querySelector('.pl-hint').disabled, li.length); }
    /* the station loop (#lesson) has the same §6.4 ladder; a twin's hints use the twin's own numbers */
    { const LS = EM._lessons, bad = [];
      ['g9', 'bac'].forEach((st) => LS[st].steps.forEach((x, i) => { if (['try', 'fracbar', 'graph'].includes(x.type)) return; if (!x.ladder || x.ladder.length !== 3) bad.push(`${st}${i} ladder`);
        if (x.twin && (!x.twin.ladder || x.twin.ladder.length !== 3 || x.twin.ladder[0]() + x.twin.ladder[2]() === x.ladder[0]() + x.ladder[2]())) bad.push(`${st}${i} twin ladder`); }));
      ok('lesson: every graded step and twin has its own three-rung ladder', !bad.length, bad.join(', ')); }
    EM.clearForced(); EM.state.stage = 'g9'; EM.reset('lesson', { at: 3 }, 'none'); await W(80);
    { const sc = [...document.querySelectorAll('#viewport .scr:not(.leaving)')].pop(), hb = sc.querySelector('.pl-hint'), x = EM._lessons.g9.steps[3]; const hint0 = hb.disabled;
      const wrong = [...sc.querySelectorAll('.opt')].find((o) => !x.opts()[Number(o.dataset.i)][1]); wrong.click(); sc.querySelector('[data-check]').click(); await W(40);
      for (let k = 0; k < 4; k++) { hb.click(); await W(30); }
      const li = sc.querySelectorAll('.ladder li');
      ok('lesson: no hint before the first attempt, then four rungs ending in the full solution', hint0 && li.length === 4 && li[3].classList.contains('full') && /جولة الإصلاح/.test(li[3].innerText) && hb.disabled, `${hint0} ${li.length}`); }
    /* G9 CHALLENGE is a G9 problem, marked by its own scheme */
    { const P = EM._t.PARTS_G9, g = EM._t.grade; EM.clearForced(); EM.state.stage = 'g9'; EM.reset('composite', {}, 'none'); await W(40);
      ok('challenge: a G9 student gets a G9 problem, not Bac calculus', EM.state.stage === 'g9' && /84/.test(top().innerText) && !/f′/.test(top().innerText));
      ok('challenge G9: full marks 10, each wrong option earns less', P.reduce((a, q) => a + q.marks, 0) === 10 && P.every((q) => g(q, 0)[0] === q.marks && q.opts.slice(1).every((o, k) => g(q, k + 1)[0] < q.marks))); }
    /* the mock exam is marked from the answers given */
    { const T2 = EM._t, R0 = T2.markExam({}), Rs = T2.markExam(T2.SAMPLE), all = {}; T2.EXAM_OPTS.forEach((ex, q) => ex.forEach((_, i) => { all[`${q + 1}-${i}`] = 0; }));
      const sum = (R) => R.reduce((s2, r) => s2 + r.parts.reduce((a, q) => a + q.got, 0), 0);
      ok('mock exam: mark scheme lines match the exercise marks (total 100)', T2.EXAM.every((x) => x.lines.length === T2.EXAM_OPTS[x.n - 1].length && x.lines.every((l, i) => l[1] === T2.EXAM_OPTS[x.n - 1][i][0][1]) && x.lines.reduce((a, l) => a + l[1], 0) === x.marks) && T2.EXAM.reduce((a, x) => a + x.marks, 0) === 100);
      ok('mock exam: blank 0, all right 100, the sample 75', sum(R0) === 0 && sum(T2.markExam(all)) === 100 && sum(Rs) === 75, `${sum(R0)} ${sum(T2.markExam(all))} ${sum(Rs)}`);
      ok('mock exam: every wrong option scores below full marks and says why', T2.EXAM_OPTS.every((ex) => ex.every((o) => o.slice(1).every((w) => w[1] < o[0][1] && w[2] && w[3])))); }
    /* review r3-2: integrity of attempts, marking equivalences, consistent counts */
    { const B2 = T.PARTS[1], D2 = T.PARTS[3];
      ok('composite b: any factored form equal to f′ scores 2/2', ['(3x+3)(x−1)', '(x+1)(3x−3)', '(x−1)(3x+3)'].every((f) => T.grade(B2, f)[0] === 2));
      ok('composite d: a false reason ticked costs the continuity mark', T.grade(D2, { c: [0, 1, 2], i: 1, sg: ['−', '−', '+', '+'] })[1][0] === 0); }
    { EM.clearForced(); EM.state.stage = 'g9'; localStorage.removeItem('em-testout-g9'); EM.assess.mode = null; EM.reset('quiz', { mode: 'testout' }, 'none'); await W(60);
      const o = top().querySelector('.opt'); o && o.click(); await W(40); const att = EM.assess.att, ans = JSON.stringify(EM.assess.ans);
      EM.reset('home', {}, 'none'); await W(40); EM.go('quiz', { mode: 'testout' }); await W(60);
      ok('test-out: leaving and coming back resumes the same attempt (answers kept)', EM.assess.att === att && JSON.stringify(EM.assess.ans) === ans && !!top().querySelector('.opt'), `${att}/${EM.assess.att}`);
      EM.assess.done = true; EM.assess.mode = null; localStorage.removeItem('em-testout-g9'); }
    { T.mockReset(); EM.reset('mock-exam', {}, 'none'); await W(60); top().querySelector('[data-start]').click(); await W(450);
      const k0 = JSON.parse(localStorage.getItem('em-mock')); k0.start -= 600000; k0.ans['1-0'] = 0; localStorage.setItem('em-mock', JSON.stringify(k0)); EM.assess.mock = null;
      EM.reset('home', {}, 'none'); await W(40); EM.go('mock-exam', {}); await W(60);
      const cont = top().querySelector('[data-cont]'), noStart = !top().querySelector('[data-start]'); cont && cont.click(); await W(450); const k1 = JSON.parse(localStorage.getItem('em-mock'));
      ok('mock exam: coming back offers Continue, keeps the clock and the answers', !!cont && noStart && k1.start === k0.start && k1.ans['1-0'] === 0);
      const ex = top().querySelector('[data-exit]'); ex.click(); await W(420); const sh = document.querySelector('#viewport .sheet');
      sh && sh.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true, cancelable: true })); await W(600);
      ok('mock exam: Escape on the exit dialog closes it and stays in the exam', sh && EM.current().id === 'mock-exam' && !document.querySelector('#viewport .sheet-wrap .sheet'), `${!!sh} ${EM.current().id} ${document.querySelectorAll('#viewport .sheet-wrap').length}`);
      T.mockReset(); }
    { const fixSt = (stg) => D.path[stg].sections.flatMap((x) => x.stations).find((x) => x.kind === 'FIX'), open = (stg) => D.mistakes[stg].filter((x) => x.status === 'open').length;
      ok('FIX station count = open mistakes in the notebook, and FIX only at 5 or more', ['g9', 'bac'].every((stg) => { const f = fixSt(stg); return !f || (f.count === open(stg) && (f.count >= 5 || f.state === 'LOCKED')); })); }
    { EM.clearForced(); EM.state.stage = 'bac'; EM.reset('lesson', { at: 5 }, 'none'); await W(80); const sc = top(), ol = sc.querySelector('.ord');
      [0, 2, 3, 1, 4].forEach((k) => ol.appendChild(ol.querySelector(`li[data-k="${k}"]`))); sc.querySelector('[data-check]').click(); await W(80);
      ok('lesson order step: domain → derivative → sign → limits → table is accepted', /ok/.test(sc.querySelector('.pl-fb').className)); EM.clearForced(); EM.state.stage = 'g9'; }
    EM.reset('game-g1', {}, 'none'); await W(200); const ck = top().querySelector('.g-clock');
    ok('games: calm mode hides the clock', !ck || getComputedStyle(ck).display === 'none');
    EM.reset('smart-review', { mode: 'practice' }, 'none'); await W(60);
    ok('practice: no confidence prompt or review dates', !top().querySelector('.rv-conf:not([hidden])') && !/موعد/.test(top().querySelector('.body') ? top().querySelector('.body').innerText.replace(/مستحقة/g, '') : ''));
    /* every screen renders and mounts in both stages, both languages, without throwing */
    const thrown = []; const onErr = (e) => thrown.push(e.message); window.addEventListener('error', onErr);
    for (const st of ['g9', 'bac']) for (const lg of ['ar', 'en']) { EM.clearForced(); EM.state.stage = st; EM.state.lang = lg;
      for (const id of EM.screenIds().filter((x) => x !== 'selftest' && x !== 'a11y')) { try { EM.reset(id, {}, 'none'); await W(15); } catch (e) { thrown.push(`${st}/${lg} ${id}: ${e.message}`); } } }
    window.removeEventListener('error', onErr); EM.clearForced(); EM.state.stage = 'g9';
    ok(`all ${EM.screenIds().length - 2} screens render in g9/bac × ar/en with no error`, !thrown.length, thrown.slice(0, 3).join(' | '));
    EM.state.lang = lang; return R;
  }

  EM.screen('selftest', { title: 'اختبار ذاتي للمصحِّحات', group: 'dev',
    render: () => { const R = EM._st; if (!R) return `${EM.ui.status()}<div class="body"><p class="b1" id="st-run">SELFTEST running…</p></div>`;
      const pass = R.filter((r) => r[1]).length;
      return `${EM.ui.status()}<div class="body"><ol class="st" dir="ltr" style="font:13px/1.5 monospace;padding-inline-start:18px">${R.map(([n, o, i]) => `<li style="color:${o ? 'inherit' : '#b00'}">${o ? 'PASS' : 'FAIL'} · ${n}${i ? ` <small>[${i}]</small>` : ''}</li>`).join('')}</ol><p class="b1" id="st-sum" dir="ltr">SELFTEST ${pass}/${R.length}</p></div>`; },
    mount() { if (EM._st) return; run().then((R) => { EM._st = R; EM.reset('selftest', {}, 'none'); }, (e) => { EM._st = [['runner crashed: ' + e.message, false, '']]; EM.reset('selftest', {}, 'none'); }); } });
})();
