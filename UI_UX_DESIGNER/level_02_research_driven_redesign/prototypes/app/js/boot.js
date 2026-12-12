/* Boot: wire the review panel, build the jump list, open the first screen (or the one in the URL hash). */
(function () {
  const st = EM.state;
  const GROUPS = [['entry', 'البداية'], ['home', 'الرئيسية'], ['path', 'المسار والخطة (ج2)'], ['player', 'الدرس والتمارين'], ['exercises', 'أنواع التمارين'], ['assess', 'التقييم (ج2)'], ['review', 'المراجعة والتحفيز (ج2)'], ['games', 'الألعاب'], ['tools', 'الأدوات'], ['identity', 'الهوية (ج2)'], ['lab', 'المختبر']];
  function panel() {
    document.querySelectorAll('#panel .seg').forEach((seg) => {
      const k = seg.dataset.key;
      seg.querySelectorAll('button').forEach((b) => {
        b.classList.toggle('on', String(st[k]) === b.dataset.v);
        b.onclick = () => { EM.set(k, k === 'fs' ? Number(b.dataset.v) : b.dataset.v); panel(); };
      });
    });
    const j = document.getElementById('jump');
    j.innerHTML = GROUPS.map(([g, label]) => { const items = Object.entries(EM.screens).filter(([, d]) => d.group === g && d.jump !== false);
      return items.length ? `<h4>${label}</h4>` + items.map(([id, d]) => `<button data-id="${id}">${d.title}</button>`).join('') : ''; }).join('');
    j.querySelectorAll('button').forEach((b) => (b.onclick = () => EM.reset(b.dataset.id, {}, 'fade')));
    const cur = EM.current(); if (cur) j.querySelectorAll('button').forEach((b) => b.classList.toggle('on', b.dataset.id === cur.id));
  }
  EM.applyBody(); panel();
  let fromHash = decodeURIComponent(location.hash.slice(1)); let auto = '';
  const ai = fromHash.indexOf('&auto='); if (ai >= 0) { auto = fromHash.slice(ai + 6); fromHash = fromHash.slice(0, ai); }
  const [id, q] = fromHash.split('?');
  let params = {}; if (q) q.split('&').forEach((kv) => { const [a, b] = kv.split('='); params[a] = isNaN(b) ? b : Number(b); });
  /* the URL can also set the panel: #home?dir=B&theme=dark */
  ['dir', 'stage', 'theme', 'lang', 'compStyle', 'motion', 'compMode', 'digits'].forEach((k) => { if (params[k] !== undefined) { st[k] = String(params[k]); delete params[k]; } });
  if (params.fs !== undefined) { st.fs = Number(params.fs); delete params.fs; }
  EM.applyBody(); panel();
  EM.go(EM.screens[id] ? id : 'splash', params, 'none');
  /* review automation: #lesson?dir=A&auto=c:.opt:2|c:[data-check]|w:400  (c = click selector[:index] in the current screen, w = wait ms) */
  if (auto) { const steps = auto.split('|'); const cur = () => document.querySelector('#viewport .scr:not(.leaving)');
    const run = (i) => { if (i >= steps.length) return; const [op, ...rest] = steps[i].split(':'); let d = 160;
      if (op === 'w') d = Number(rest[0]); else if (op === 'c') { const last = rest[rest.length - 1]; const idx = /^\d+$/.test(last) && rest.length > 1 ? Number(rest.pop()) : 0; const e = (cur() || document).querySelectorAll(rest.join(':'))[idx] || document.querySelectorAll(rest.join(':'))[idx]; e && e.click(); }
      setTimeout(() => run(i + 1), d); };
    setTimeout(() => run(0), 500); }
  window.addEventListener('keydown', (e) => { if (e.defaultPrevented || document.querySelector('#viewport [role="dialog"], #viewport [aria-modal="true"]')) return; /* a dialog handles its own Escape */
    if (e.key === 'Escape' || (e.key === 'Backspace' && e.target === document.body)) EM.back(); });
})();
/* fit the phone to the window (zoom keeps layout and pointer coordinates consistent) */
if (/[?&]shot/.test(location.search)) document.body.classList.add('shot');
(function () { if (document.body.classList.contains('shot')) return; const fit = () => { const p = document.getElementById('phone'); const z = Math.min(1, (innerHeight - 40) / 872, (innerWidth - 360) / 413); p.style.zoom = Math.max(.5, z); }; fit(); addEventListener('resize', fit); })();
