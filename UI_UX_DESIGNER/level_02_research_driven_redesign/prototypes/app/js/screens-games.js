/* Games where the maths IS the mechanic (R-PRD-12). Calm mode by default (no timer); stars for accuracy and economy, never speed.
   G2 · Equation balance (G9): take a weight off one pan and the beam tips — you must do the same to the other pan. The equation below rewrites itself.
   G4 · Function chase (Bac): tune a, h, k of f(x) = a(x − h)² + k so the flight path threads the rings, then launch. */
(function () {
  const { t, ui, M } = EM; const { icon, btn } = ui; const v = M.v;

  /* ---------- G2 balance ---------- */
  EM.screen('game-balance', { title: 'لعبة: ميزان المعادلات', group: 'games',
    render: () => `${ui.status()}<header class="pl-top">${EM.games.pauseBtn()}
      <div class="grow"><b class="h2">${t('ميزان المعادلات', 'Equation balance')}</b><div class="cap muted">${t('المستوى 2 من 12', 'Level 2 of 12')} · <span class="g-mode"></span></div></div>
      <span class="chip gm-moves">${icon('refresh', 14)} <b class="num">0</b> ${t('حركات', 'moves')}</span></header>
      <div class="body gm">
        <div class="gm-goal card"><span class="cap muted">${t('الهدف', 'Goal')}</span> <b>${t('اجعل الصندوق وحده في كفة', 'Leave the box alone on one pan')}</b> <span class="cap muted">· ${t('3 حركات = ★★★', '3 moves = ★★★')}</span></div>
        <div class="scale"><svg class="beam-svg" viewBox="0 0 340 250" dir="ltr"><path d="M170 240 L150 250 H190Z M166 70 H174 V240 H166Z" fill="var(--ink-2)"/><circle cx="170" cy="66" r="9" fill="var(--ink)"/></svg>
          <div class="beam"><i class="bar"></i><div class="pan pan-L" data-side="L"><div class="pan-in"></div><i class="dish"></i></div><div class="pan pan-R" data-side="R"><div class="pan-in"></div><i class="dish"></i></div></div></div>
        <div class="eq" dir="ltr"></div>
        <div class="gm-keys" dir="ltr" role="group" aria-label="${t('خذ وزنًا من كفة (بديل اللمس الدقيق)', 'Take a weight from a pan (alternative to tapping weights)')}">${[['L', 'x', 'اليسرى', 'left'], ['L', 'u', 'اليسرى', 'left'], ['R', 'x', 'اليمنى', 'right'], ['R', 'u', 'اليمنى', 'right']].map(([k, ty, a, e]) => `<button class="chip" data-take="${k}${ty}" aria-label="${t(`خذ ${ty === 'x' ? 'صندوق x' : 'وزن 1'} من الكفة ${a}`, `Take ${ty === 'x' ? 'an x box' : 'a 1 weight'} from the ${e} pan`)}">${k === 'L' ? '◀' : ''} − ${ty === 'x' ? v('x') : '1'} ${k === 'R' ? '▶' : ''}</button>`).join('')}</div>
        <div class="gm-msg b2"></div>
        <div class="gm-ops"></div>
      </div><div class="gm-comp"></div>`,
    mount(el, p) {
      const S = { L: { x: 3, u: 2 }, R: { x: 0, u: 11 }, moves: 0, errs: 0, pending: null, groups: 1 };
      const sh = EM.games.shell(el, 'G2', { p, progress: () => t('المستوى 2 من 12', 'Level 2 of 12') });
      const comp = EM.companion.mount(el.querySelector('.gm-comp'), { size: 72, bubble: true });
      const beam = el.querySelector('.beam'), eq = el.querySelector('.eq'), msg = el.querySelector('.gm-msg'), ops = el.querySelector('.gm-ops');
      const val = (p) => p.x * 3 + p.u; // the hidden truth: x = 3
      const side = (p) => `${p.x ? `${p.x > 1 ? p.x : ''}${v('x')}` : ''}${p.x && p.u ? ' + ' : ''}${p.u || (!p.x ? '0' : '')}`;
      function draw(anim) {
        ['L', 'R'].forEach((k) => { const p = S[k], box = el.querySelector(`.pan-${k} .pan-in`);
          box.innerHTML = Array.from({ length: p.x }, (_, i) => `<span class="wx" aria-hidden="true" data-t="x" data-i="${i}">${v('x')}</span>`).join('') + Array.from({ length: p.u }, (_, i) => `<span class="wu" aria-hidden="true" data-t="u" data-i="${i}">1</span>`).join('');
          box.querySelectorAll('[data-t]').forEach((w) => w.addEventListener('click', () => take(k, w.dataset.t, w))); });
        const tilt = Math.max(-14, Math.min(14, (val(S.R) - val(S.L)) * 6));
        beam.style.transform = `rotate(${tilt}deg)`; beam.querySelectorAll('.pan').forEach((p) => p.style.transform = `rotate(${-tilt}deg)`);
        const bal = tilt === 0;
        eq.innerHTML = M.m(`${side(S.L)} <span class="op">${bal ? '=' : '≠'}</span> ${side(S.R)}`); eq.classList.toggle('off', !bal);
        el.querySelector('.gm-moves b').textContent = S.moves;
        ops.innerHTML = bal && S.L.u === 0 && S.L.x > 1 && S.R.x === 0 && S.R.u % S.L.x === 0 ? btn(t(`وزّع الكفتين على ${S.L.x} مجموعات`, `Split both pans into ${S.L.x} groups`), { kind: 'quiet', block: true, attrs: 'data-split', icon: 'swap' }) : '';
        const sp = ops.querySelector('[data-split]'); if (sp) sp.addEventListener('click', split);
        if (anim) EM.anim(eq, [{ transform: 'scale(1.08)' }, { transform: 'none' }], { duration: 260 });
        if (bal && S.L.x === 1 && S.L.u === 0 && S.R.x === 0) win();
      }
      el.querySelectorAll('[data-take]').forEach((b) => b.addEventListener('click', () => { const k = b.dataset.take[0], ty = b.dataset.take[1]; const w = el.querySelector(`.pan-${k} [data-t="${ty}"]`);
        if (w) take(k, ty, w); else msg.innerHTML = t('لا يوجد من هذا النوع في هذه الكفة.', 'None of that kind on this pan.'); }));
      function take(k, type, w) {
        const other = k === 'L' ? 'R' : 'L';
        if (S.pending) { // completing a pair
          if (S.pending.k === k) { msg.innerHTML = t('خذ من الكفة الأخرى.', 'Take from the other pan.'); return; }
          if (S.pending.type !== type) { msg.innerHTML = t(`يجب أن تأخذ ${type === 'u' ? v('x') : '1'} مثل الذي أخذته.`, 'Take the same kind you took.'); S.errs++; EM.feedback('wrong'); return; }
          S[k][type === 'x' ? 'x' : 'u']--; S.pending = null; S.moves++; EM.feedback('correct'); fly(w);
          msg.innerHTML = `<span class="ok-t">${icon('check', 16)} ${t('توازن من جديد. لاحظ المعادلة: طرحنا من الطرفين.', 'Balanced again. Notice the equation: we subtracted from both sides.')}</span>`; draw(true); return;
        }
        if (S[other][type === 'x' ? 'x' : 'u'] === 0) { msg.innerHTML = t(`لا يوجد ${type === 'x' ? v('x') : '1'} في الكفة الأخرى لنأخذه. جرّب شيئًا آخر.`, 'Nothing of that kind on the other pan. Try something else.'); S.errs++; EM.feedback('wrong'); comp.set('think', true); return; }
        S[k][type === 'x' ? 'x' : 'u']--; S.pending = { k, type }; fly(w); EM.feedback('tap');
        msg.innerHTML = `<span class="half-t">${icon('swap', 16)} ${t('نصف الحركة: مال الميزان. أكملها بأخذ الشيء نفسه من الكفة الأخرى.', 'Half a move: the beam tipped. Finish it by taking the same from the other pan.')}</span>`;
        comp.set('think', t('أعِد التوازن من الكفة الثانية.', 'Rebalance from the other pan.'));
        draw(); el.querySelectorAll(`.pan-${other} [data-t="${type}"]`).forEach((x) => x.classList.add('glow'));
      }
      function fly(w) { const c = w.cloneNode(true); const r = w.getBoundingClientRect(), vr = document.getElementById('viewport').getBoundingClientRect(), z = Number(document.getElementById('phone').style.zoom || 1);
        c.style.cssText = `position:absolute;left:${(r.left - vr.left) / z}px;top:${(r.top - vr.top) / z}px;z-index:30;pointer-events:none`; document.getElementById('viewport').appendChild(c);
        EM.anim(c, [{ transform: 'none', opacity: 1 }, { transform: 'translateY(-90px) rotate(20deg) scale(.6)', opacity: 0 }], { duration: 520 }).finished.then(() => c.remove()); }
      function split() { const n = S.L.x; S.L.x = 1; S.R.u = S.R.u / n; S.moves++; EM.feedback('correct'); msg.innerHTML = `<span class="ok-t">${t(`قسمنا الطرفين على ${n}.`, `We divided both sides by ${n}.`)}</span>`; draw(true); }
      function win() { EM.feedback('reward'); comp.set('streak', t(`${v('x')} = 3. تحقق: 3×3 + 2 = 11 ✓`, 'x = 3. Check: 3×3 + 2 = 11 ✓').replace(/<[^>]+>/g, ''));
        /* the shell's result screen: stars by accuracy (errors) and economy (moves vs 3), never time */
        setTimeout(() => EM.games.finish('G2', { acc: (100 * S.moves) / (S.moves + S.errs), moves: S.moves, best: 3, from: p.from,
          recap: `${M.m(`3${v('x')} + 2 = 11`)}<br>${M.m(`3${v('x')} = 9`)}<br>${M.m(`${v('x')} = 3`)}` }), 1100); }
      draw(); setTimeout(() => comp.say(t('خذ وزنًا من أي كفة.', 'Take a weight from either pan.')), 600);
      return () => { comp.destroy(); sh.destroy(); };
    } });

  /* ---------- G4 function chase ---------- */
  EM.screen('game-chase', { title: 'لعبة: مطاردة المنحنيات', group: 'games',
    render: () => `${ui.status()}<header class="pl-top">${EM.games.pauseBtn()}
      <div class="grow"><b class="h2">${EM.state.stage === 'bac' ? t('مطاردة المنحنيات', 'Curve chase') : t('مطاردة الدوال', 'Function chase')}</b><div class="cap muted">${EM.state.stage === 'bac' ? t('أزِح المنحني ليمرّ بقيمتيه الحدّيتين', 'Shift the curve through its extrema') : t('المستوى 4 · وضع هادئ', 'Level 4 · calm mode')}</div></div><span class="chip ch-rings" dir="ltr"><b class="num">0</b>/3</span></header>
      <div class="body ch"><div class="card gbox"><svg class="ch-svg" viewBox="0 0 320 240" dir="ltr"></svg></div>
        <div class="ch-f" dir="ltr"></div>
        ${[['a', -2, 2, .5, 'الانفتاح', 'opening'], ['h', -3, 3, .5, 'إزاحة أفقية', 'shift x'], ['k', -3, 3, .5, 'إزاحة رأسية', 'shift y']].map(([k, lo, hi, step, a, e]) => `<label class="sl"><span class="sl-n" dir="ltr">${v(k)}</span><input type="range" dir="ltr" min="${lo}" max="${hi}" step="${step}" data-p="${k}"><span class="sl-v num" dir="ltr"></span><small class="cap muted">${t(a, e)}</small></label>`).join('')}
      </div><div class="foot row" style="gap:10px"><div class="ch-comp"></div>${btn(t('أطلق', 'Launch'), { attrs: 'data-launch', icon: 'play' })}</div>`,
    mount(el, p) {
      const sh = EM.games.shell(el, 'G4', { p }); let launches = 0, ringHits = 0;
      /* G9: parabola in vertex form, target y = (x−1)² − 2.  Bac: the lesson's cubic x³ − 3x shifted, target extrema (0, 2) and (2, −2) through the inflection (1, 0). */
      const bac = EM.state.stage === 'bac';
      const P = bac ? { a: 1, h: 0, k: 0 } : { a: 1, h: 0, k: -2 }; const rings = bac ? [[0, 2], [1, 0], [2, -2]] : [[-1, 2], [1, -2], [3, 2]];
      const svg = el.querySelector('.ch-svg'), fEl = el.querySelector('.ch-f'); const comp = EM.companion.mount(el.querySelector('.ch-comp'), { size: 56, bubble: true });
      const X = (x) => 160 + x * 36, Y = (y) => 130 - y * 26; const f = (x) => bac ? P.a * (x - P.h) ** 3 - 3 * (x - P.h) + P.k : P.a * (x - P.h) ** 2 + P.k;
      let hits = new Set();
      const path = () => { let d = ''; for (let x = -4.4; x <= 4.4; x += .08) { const y = f(x); if (y < -4.5 || y > 4.9) { d += ' '; continue; } d += (d.trim() && !d.endsWith(' ') ? 'L' : 'M') + X(x).toFixed(1) + ' ' + Y(y).toFixed(1); } return d.replace(/ M/g, 'M'); };
      function draw(plane) {
        const near = rings.map(([rx, ry]) => Math.abs(f(rx) - ry) < .3);
        svg.innerHTML = `<g stroke="var(--line)">${[-4, -3, -2, -1, 1, 2, 3, 4].map((k) => `<path d="M${X(k)} 4V236"/>`).join('')}${[-4, -3, -2, -1, 1, 2, 3, 4].map((k) => `<path d="M4 ${Y(k)}H316"/>`).join('')}</g><path d="M4 ${Y(0)}H316M${X(0)} 4V236" stroke="var(--ink-2)"/>
          ${rings.map(([rx, ry], i) => { const h = hits.has(i); /* state by shape, not colour alone (WCAG 1.4.1): target dashed, near solid, hit filled with a tick */
            return `<ellipse cx="${X(rx)}" cy="${Y(ry)}" rx="9" ry="16" fill="${h ? 'var(--ok-bg)' : 'none'}" stroke="${h ? 'var(--ok)' : near[i] ? 'var(--star-c,#E8A100)' : 'var(--ink-2)'}" stroke-width="5" ${!h && !near[i] ? 'stroke-dasharray="5 4"' : ''}/>${h ? `<path d="M${X(rx) - 5} ${Y(ry)}l4 4 7-8" fill="none" stroke="var(--ok)" stroke-width="3" stroke-linecap="round"/>` : ''}`; }).join('')}
          <path d="${path()}" fill="none" stroke="var(--pri)" stroke-width="3" stroke-dasharray="${plane ? '0' : '6 6'}" stroke-linecap="round"/>
          ${plane ? `<g transform="translate(${X(plane)} ${Y(f(plane))})"><path d="M-12 0 L10 -5 L14 0 L10 5Z M-4 -2 L-8 -12 L0 -2Z" fill="var(--ink)"/></g>` : ''}`;
        const A = P.a === 1 ? '' : P.a === -1 ? '−' : String(P.a).replace('-', '−'), u = P.h === 0 ? v('x') : `(${v('x')} ${P.h < 0 ? '+' : '−'} ${Math.abs(P.h)})`, sq = P.h === 0 ? `${v('x')}<sup>${bac ? 3 : 2}</sup>` : `${u}<sup>${bac ? 3 : 2}</sup>`;
        fEl.innerHTML = M.m(`f(${v('x')}) = ${A}${sq}${bac ? ` − 3${u}` : ''}${P.k ? ` ${P.k < 0 ? '−' : '+'} ${Math.abs(P.k)}` : ''}`);
        el.querySelectorAll('[data-p]').forEach((s) => { s.value = P[s.dataset.p]; s.nextElementSibling.textContent = String(P[s.dataset.p]).replace('-', '−'); });
      }
      el.querySelectorAll('[data-p]').forEach((s) => s.addEventListener('input', () => { P[s.dataset.p] = Number(s.value); hits = new Set(); el.querySelector('.ch-rings b').textContent = 0; draw(); }));
      el.querySelector('[data-launch]').addEventListener('click', async () => {
        if (sh.paused) return; launches++; hits = new Set(); for (let x = -4.2; x <= 4.2; x += .12) { rings.forEach(([rx, ry], i) => { if (Math.abs(x - rx) < .07 && Math.abs(f(rx) - ry) < .3) { hits.add(i); EM.feedback('correct'); } }); el.querySelector('.ch-rings b').textContent = hits.size; draw(x); await EM.wait(28); }
        draw(); ringHits += hits.size;
        if (hits.size === 3) setTimeout(() => EM.games.finish('G4', { acc: (100 * ringHits) / (3 * launches), moves: launches, best: 1, from: p.from }), 1400); /* accuracy = rings hit over rings tried */
        if (hits.size === 3) { EM.feedback('reward'); comp.set('streak', bac ? t('الإزاحة لا تغيّر شكل الجدول: عظمى ثم صغرى، بفارق 4.', 'Shifting keeps the table: a max then a min, 4 apart.') : t('ثلاث حلقات. الرأس عند (1, −2).', 'Three rings. Vertex at (1, −2).')); }
        else comp.set('think', bac ? t('للتابع x³ − 3x عظمى عند −1 وصغرى عند 1. كم تزيحه أفقيًا؟', 'x³ − 3x has its max at −1 and min at 1. How far must it shift?') : hits.size ? t('قريب. أين يجب أن يكون الرأس؟', 'Close. Where should the vertex be?') : t('انظر إلى الحلقة السفلى: هي رأس القطع.', 'Look at the lowest ring: it’s the vertex.'));
      });
      draw(); setTimeout(() => comp.say(bac ? t('مرّر المنحني بالحلقات: عظمى، انعطاف، صغرى.', 'Thread the rings: max, inflection, min.') : t('اجعل المسار يمر بالحلقات الثلاث.', 'Thread all three rings.')), 500);
      return () => { comp.destroy(); sh.destroy(); };
    } });

  const css = document.createElement('style');
  css.textContent = `
  .gm-moves{min-height:34px;padding:0 10px}.gm{display:flex;flex-direction:column;gap:10px}.gm-goal{padding:10px 14px !important;font-size:calc(var(--fs)*13.5px)}
  .scale{position:relative;height:250px;margin-top:4px}.beam-svg{position:absolute;inset:0;width:100%;height:100%}
  .beam{position:absolute;left:12px;right:12px;top:56px;height:20px;transition:transform .6s cubic-bezier(.3,1.6,.5,1);transform-origin:50% 50%}
  .beam .bar{position:absolute;inset:6px 0;border-radius:5px;background:var(--ink)}
  .pan{position:absolute;top:10px;width:150px;height:150px;transform-origin:50% 0;transition:transform .6s cubic-bezier(.3,1.6,.5,1)}.pan-L{left:-8px}.pan-R{right:-8px}
  .pan::before{content:"";position:absolute;left:50%;top:0;height:96px;border-left:2px solid var(--ink-2)}
  .pan .dish{position:absolute;left:4px;right:4px;top:96px;height:14px;border-radius:0 0 70px 70px;background:var(--ink-2)}
  .pan-in{position:absolute;left:8px;right:8px;bottom:56px;display:flex;flex-wrap:wrap-reverse;justify-content:center;align-items:flex-end;gap:3px}
  .gm-keys{display:grid;grid-template-columns:repeat(4,1fr);gap:6px;margin:8px 0}.gm-keys .chip{justify-content:center}.wx,.wu{display:grid;place-items:center;cursor:pointer;font-weight:700;transition:transform .15s}.wx{width:40px;height:40px;border-radius:8px;background:var(--pri);color:var(--on-pri);font:italic 700 22px "STIX Math",serif}
  .wu{width:24px;height:24px;border-radius:50%;background:#F3DFA6;color:#1D2742;font:700 12px Inter;box-shadow:inset 0 -3px 0 rgba(0,0,0,.15)}.wx:active,.wu:active{transform:scale(.9)}.wu{position:relative}.half-t{color:var(--pri);font-weight:600;display:inline-flex;gap:6px;align-items:center}.wu::after{content:"";position:absolute;inset:-8px}
  .glow{animation:em-glow 1s ease-in-out infinite;outline:3px solid var(--pri);outline-offset:2px}@keyframes em-glow{50%{transform:translateY(-4px)}}
  .eq{text-align:center;font-size:30px;padding:6px 0;transition:color .3s}.eq.off{color:var(--red)}
  .gm-msg{min-height:44px;text-align:center}.ok-t{color:var(--ok);font-weight:600;display:inline-flex;gap:6px;align-items:center}.bad-t{color:var(--red);font-weight:700}
  .gm-comp{position:absolute;z-index:6;inset-inline-start:14px;bottom:24px;width:72px}
  .win{text-align:center}.win-st{font-size:44px;letter-spacing:6px;color:var(--line)}.win-st .on{color:#F5B400;text-shadow:0 0 16px rgba(245,180,0,.5)}
  body[data-dir="B"] .wx{clip-path:polygon(25% 0,75% 0,100% 25%,100% 75%,75% 100%,25% 100%,0 75%,0 25%);border-radius:0}body[data-dir="B"] .beam .bar{background:var(--gold)}
  body[data-dir="C"] .wx{border-radius:50%;box-shadow:0 0 14px var(--glow)}body[data-dir="A"] .wx{border-radius:4px 8px 5px 7px;box-shadow:2px 3px 0 var(--pri-2)}
  .ch{display:flex;flex-direction:column;gap:8px}.ch-svg{width:100%;display:block}.ch-f{text-align:center;font-size:24px;min-height:40px}
  .sl{display:grid;grid-template-columns:32px 1fr 44px;grid-template-rows:auto auto;align-items:center;column-gap:10px}.sl small{grid-column:2}.sl-n{font:italic 700 22px "STIX Math",serif;text-align:center}.sl input{width:100%;accent-color:var(--pri);height:32px}.sl-v{font-weight:700;text-align:center}
  .ch-comp{width:56px;flex:none}.foot .btn{flex:1}`;
  document.head.appendChild(css);
})();
