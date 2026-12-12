/* Round 2 · visual identity (direction B, with C's Bac night sky).
   Wordmark · app icon · icon grid · reward marks (rosette reveal, mastery marks §7) · motion principles · palettes with live WCAG contrast.
   Shared helpers used by other screens: EM.ui.wordmark, EM.ui.rewardMark, EM.ui.playReward, EM.ui.masteryMark. */
(function () {
  const { t, ui } = EM; const { icon, btn } = ui;
  const STAR = 'M0 -46 L13 -31 34 -33 31 -13 46 0 31 13 33 34 13 31 0 46 -13 31 -34 33 -31 13 -46 0 -31 -13 -33 -34 -13 -31Z'; /* eight-point star (two squares) */
  const reduced = () => EM.state.motion === 'reduced' || matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* ---------- wordmark: EN·MATH, the dot is an eight-point star (no invented Arabic brand name) ---------- */
  function wordmark(h = 40, o = {}) {
    const w = h * 5.3;
    return `<svg class="wm" width="${w}" height="${h}" viewBox="0 0 265 50" role="img" aria-label="EN.MATH">
      <text x="0" y="40" font-family="Readex Pro, Inter, sans-serif" font-weight="700" font-size="44" letter-spacing="-1" fill="${o.ink || 'var(--ink)'}">EN</text>
      <g transform="translate(78 33) scale(.17)"><path d="${STAR}" fill="${o.gold || 'var(--gold,var(--pri))'}"/></g>
      <text x="92" y="40" font-family="Readex Pro, Inter, sans-serif" font-weight="700" font-size="44" letter-spacing="-1" fill="${o.pri || 'var(--pri)'}">MATH</text></svg>`;
  }
  /* app icon: the star lattice + an x, on the stage colour */
  function appIcon(s = 96, bg = 'var(--pri)', fg = 'var(--on-pri)', gold = 'var(--gold-2,var(--gold))') {
    return `<svg class="appicon" width="${s}" height="${s}" viewBox="0 0 100 100" aria-hidden="true"><rect width="100" height="100" rx="23" fill="${bg}"/>
      <g transform="translate(50 50) scale(.86)" fill="none" stroke="${gold}" stroke-width="2.2" opacity=".9"><path d="${STAR}"/><path d="${STAR}" transform="rotate(22.5) scale(.62)"/></g>
      <text x="50" y="62" text-anchor="middle" font-family="Georgia, 'Times New Roman', serif" font-style="italic" font-weight="700" font-size="40" fill="${fg}">x</text></svg>`;
  }
  /* reward mark: a rosette whose petals fill one per finished part; reveal=true draws it empty, ready for playReward */
  function rewardMark(done, n, size = 120, reveal = false) {
    const pet = Array.from({ length: n }, (_, k) => `<path class="rm-p ${!reveal && k < done ? 'on' : ''}" data-k="${k}" d="M0 -10 C10 -22 9 -38 0 -47 C-9 -38 -10 -22 0 -10Z" transform="rotate(${k * 360 / n})"/>`).join('');
    return `<svg class="rmark ${reveal ? 'reveal' : ''}" width="${size}" height="${size}" viewBox="-60 -60 120 120" role="img" aria-label="${t(`${done} من ${n}`, `${done} of ${n}`)}">
      <g class="rm-rays">${Array.from({ length: 16 }, (_, k) => `<path d="M0 -52V-58" transform="rotate(${k * 22.5})"/>`).join('')}</g>
      <circle r="50" class="rm-ring"/>${pet}<g class="rm-c"><path d="${STAR}" transform="scale(.24)"/></g></svg>`;
  }
  function playReward(host) {
    const svg = host && host.querySelector('.rmark'); if (!svg) return;
    const ps = [...svg.querySelectorAll('.rm-p')];
    if (reduced()) { ps.forEach((p) => p.classList.add('on')); svg.classList.add('done'); return; } /* reduced motion: final state, no movement */
    ps.forEach((p, i) => setTimeout(() => { p.classList.add('on'); EM.anim(p, [{ opacity: 0, transform: `${p.getAttribute('transform').replace(/rotate\(([-\d.]+)\)/, 'rotate($1deg)')} scale(.4)` }, { opacity: 1, transform: `${p.getAttribute('transform').replace(/rotate\(([-\d.]+)\)/, 'rotate($1deg)')} scale(1)` }], { duration: 260, easing: 'cubic-bezier(.2,1.4,.4,1)' }); }, 120 + i * 90));
    setTimeout(() => { svg.classList.add('done'); EM.anim(svg.querySelector('.rm-c'), [{ transform: 'scale(.4) rotate(-45deg)' }, { transform: 'scale(1.15) rotate(0)' }, { transform: 'scale(1)' }], { duration: 520, easing: 'cubic-bezier(.2,.8,.2,1)' });
      EM.anim(svg.querySelector('.rm-rays'), [{ opacity: 0, transform: 'scale(.8)' }, { opacity: 1, transform: 'scale(1.06)' }, { opacity: .85, transform: 'scale(1)' }], { duration: 700 }); }, 160 + ps.length * 90);
  }
  /* mastery marks §7: ○ attempted · ◔ familiar · ◑ proficient · ● mastered (with the star) */
  function masteryMark(level, s = 28) {
    const f = [0, 0, .25, .5, 1][level] || 0; const a = f * 2 * Math.PI; const x = Math.sin(a) * 10, y = -Math.cos(a) * 10;
    const fill = f >= 1 ? '<circle r="10" class="mm-f"/>' : f > 0 ? `<path class="mm-f" d="M0 0V-10A10 10 0 ${f > .5 ? 1 : 0} 1 ${x.toFixed(2)} ${y.toFixed(2)}Z"/>` : '';
    return `<svg class="mmk l${level}" width="${s}" height="${s}" viewBox="-13 -13 26 26" role="img" aria-label="${t(['لم تبدأ', 'محاولة', 'مألوف', 'متمكّن', 'متقن'][level], ['Not started', 'Attempted', 'Familiar', 'Proficient', 'Mastered'][level])}">
      <circle r="10" class="mm-r" ${level === 0 ? 'stroke-dasharray="2 3"' : ''}/>${fill}${level === 4 ? `<path d="${STAR}" transform="scale(.1)" class="mm-s"/>` : ''}</svg>`;
  }
  Object.assign(EM.ui, { wordmark, appIcon, rewardMark, playReward, masteryMark });

  /* ---------- contrast (WCAG 2.x) for the live palette ---------- */
  const parse = (c) => { const m = c.match(/rgba?\(([^)]+)\)/); if (!m) return null; const p = m[1].split(/[ ,/]+/).filter(Boolean).map(Number); return { r: p[0], g: p[1], b: p[2], a: p[3] === undefined ? 1 : p[3] }; };
  const over = (f, b) => ({ r: f.r * f.a + b.r * (1 - f.a), g: f.g * f.a + b.g * (1 - f.a), b: f.b * f.a + b.b * (1 - f.a), a: 1 });
  const L = (c) => { const ch = (v) => { v /= 255; return v <= 0.03928 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4; }; return 0.2126 * ch(c.r) + 0.7152 * ch(c.g) + 0.0722 * ch(c.b); };
  const ratio = (a, b) => { const x = L(a), y = L(b); return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05); };
  function resolve(host, v) { const d = document.createElement('i'); d.style.color = `var(${v})`; host.appendChild(d); const c = getComputedStyle(d).color; d.remove(); return parse(c); }
  const PAIRS = [['--ink', '--bg', 4.5, 'نص على الخلفية', 'Text on background'], ['--ink', '--paper', 4.5, 'نص على البطاقة', 'Text on card'], ['--ink-2', '--paper', 4.5, 'نص ثانوي', 'Secondary text'],
    ['--on-pri', '--pri', 4.5, 'زر أساسي', 'Primary button'], ['--pri', '--paper', 3, 'أيقونة/إطار نشط', 'Active icon/outline'], ['--ok', '--ok-bg', 4.5, 'رسالة صواب', 'Correct message'], ['--red', '--bad-bg', 4.5, 'رسالة خطأ', 'Wrong message'], ['--gold', '--paper', 3, 'ذهب الإتقان (رسومي)', 'Mastery gold (graphic)']];

  /* ---------- the identity screen ---------- */
  const MOTION = [['push', 'دفع شاشة', 'Screen push', 380, 'cubic-bezier(.2,.8,.2,1)', 'انزلاق 24px + تلاشي', 'fade only'], ['sheet', 'ورقة سفلية', 'Bottom sheet', 380, 'cubic-bezier(.2,.8,.2,1)', 'ترتفع من الأسفل', 'fade only'],
    ['ok', 'إجابة صحيحة', 'Correct', 300, 'cubic-bezier(.2,1.3,.4,1)', 'نبضة واحدة للعلامة', 'colour + icon, no bounce'], ['bad', 'إجابة خاطئة', 'Wrong', 260, 'ease-out', 'إزاحة 4px مرتين، بلا وميض أحمر', 'icon only'],
    ['reward', 'كشف الوردة', 'Rosette reveal', 1100, 'stagger 90ms', 'بتلة بعد بتلة ثم النجمة', 'final state instantly'], ['comp', 'رد فعل الرفيق', 'Companion reaction', 600, 'spring', 'تعبير ثم عودة للهدوء', 'expression swap only']];
  const MOTION_TX = { push: ['24px slide + fade', 'تلاشٍ فقط'], sheet: ['rises from the bottom', 'تلاشٍ فقط'], ok: ['one pulse of the mark', 'لون وأيقونة، بلا ارتداد'], bad: ['4px shake twice, no red flash', 'أيقونة فقط'], reward: ['petal by petal, then the star', 'الحالة النهائية فورًا'], comp: ['expression, then back to calm', 'تبديل التعبير فقط'] };
  EM.screen('identity', { title: 'الهوية البصرية', group: 'identity',
    render: () => `${ui.status()}${ui.top({ title: t('الهوية البصرية', 'Visual identity'), sub: t('الاتجاه B · الهندسة الدمشقية', 'Direction B · Damascene geometry') })}<div class="body idn">
      <section class="card framed idn-wm">${wordmark(46)}<p class="cap muted" style="margin:8px 0 0">${t('النقطة نجمة ثمانية: الهندسة الإسلامية رياضيات خالصة. لا اسم عربي مخترع: الاسم التجاري قرار المالك.', 'The dot is an eight-point star: Islamic geometry is pure mathematics. No invented Arabic name: the brand name is the owner’s call.')}</p></section>
      <h3 class="h2">${t('أيقونة التطبيق', 'App icon')}</h3>
      <div class="row idn-icons">${appIcon(84, '#0D5C63', '#FFF8EA', '#E3C46B')}${appIcon(84, '#25306E', '#FFF8EA', '#E8C872')}${appIcon(84, '#0E1230', '#F2EADA', '#E8C872')}<div class="col cap muted" style="gap:4px"><span>${t('التاسع · فيروزي', 'G9 · teal')}</span><span>${t('البكالوريا · نيلي', 'Bac · indigo')}</span><span>${t('ليل البكالوريا', 'Bac night')}</span></div></div>
      <h3 class="h2">${t('مجموعة الأيقونات', 'Icon set')}</h3><p class="cap muted" style="margin-top:0">${t('شبكة 24 · خط 2 · نهايات دائرية · لا أيقونة بلا تسمية نصية في واجهة الطالب.', '24 grid · 2 px stroke · round caps · no icon without a text label in student UI.')}</p>
      <div class="ic-grid">${['home', 'learn', 'book', 'pencil', 'check', 'x', 'hint', 'bulb', 'refresh', 'wrench', 'bolt', 'flag', 'game', 'star', 'lock', 'gem', 'flame', 'shield', 'clock', 'timer', 'calendar', 'target', 'map', 'chart', 'graph', 'calc', 'tools', 'me', 'gear', 'access', 'trophy', 'shop', 'eye', 'sound'].map((k) => `<span class="icg" title="${k}">${icon(k, 24)}<small>${k}</small></span>`).join('')}</div>
      <h3 class="h2">${t('علامات المكافأة', 'Reward marks')}</h3>
      <div class="card rw"><div class="rw-hero">${rewardMark(0, 8, 150, true)}</div>${btn(t('شغّل كشف الوردة', 'Play the rosette reveal'), { kind: 'quiet', block: true, attrs: 'data-play' })}
        <div class="row rw-steps">${[0, 3, 6, 8].map((k) => `<span class="col" style="align-items:center;gap:2px">${rewardMark(k, 8, 52)}<small class="cap muted num">${k}/8</small></span>`).join('')}</div>
        <p class="cap muted" style="margin:6px 0 0">${t('بتلة لكل محطة مكتملة؛ النجمة الذهبية فقط عند الإتقان. المكافأة تُكسب بالتعلم، ولا تُشترى.', 'One petal per finished station; the gold star only at mastery. Earned by learning, never bought.')}</p></div>
      <div class="card"><b class="h2">${t('مستويات الإتقان (§7)', 'Mastery levels (§7)')}</b><div class="row mm-row">${[0, 1, 2, 3, 4].map((l) => `<span class="col" style="align-items:center;gap:4px">${masteryMark(l, 34)}<small class="cap">${t(['لم تبدأ', 'محاولة', 'مألوف', 'متمكّن', 'متقن'][l], ['None', 'Attempted', 'Familiar', 'Proficient', 'Mastered'][l])}</small></span>`).join('')}</div>
        <p class="cap muted" style="margin:6px 0 0">${t('يُقرأ بالشكل (ربع، نصف، كامل) لا باللون وحده.', 'Read by shape (quarter, half, full), not colour alone.')}</p></div>
      <h3 class="h2">${t('مبادئ الحركة', 'Motion principles')}</h3>
      <ol class="mp-pr b2"><li>${t('الحركة تشرح سببًا ونتيجة، لا تزيّن.', 'Motion explains cause and effect; it never decorates.')}</li><li>${t('الخطأ هادئ: لا وميض أحمر، ولا صوت توبيخ، ولا اهتزاز طويل.', 'Mistakes are calm: no red flash, no scolding sound, no long shake.')}</li><li>${t('الاحتفال قصير ومكسوب: أقل من ثانية ونصف، ويمكن تخطيه بنقرة.', 'Celebration is short and earned: under 1.5 s, skippable with a tap.')}</li><li>${t('«حركة مخففة» تحفظ المعنى: الحالة النهائية تظهر فورًا بلونها وأيقونتها.', '“Reduced motion” keeps the meaning: the end state appears at once, with colour and icon.')}</li></ol>
      <div class="col" style="gap:6px">${MOTION.map(([k, a, e, ms, ez, d1, d2]) => `<div class="card mo-row"><button class="chip" data-mo="${k}">${icon('play', 14)} ${t(a, e)}</button><span class="grow cap"><b class="num">${ms}ms</b> · <span dir="ltr" style="overflow-wrap:anywhere">${ez}</span><br><span class="muted">${t(d1, MOTION_TX[k][0])} · ${t('مخففة:', 'reduced:')} ${t(MOTION_TX[k][1], d2)}</span></span><span class="mo-demo" data-demo="${k}"></span></div>`).join('')}</div>
      <h3 class="h2">${t('الألوان والتباين (الحالي)', 'Colour & contrast (current)')}</h3><p class="cap muted" style="margin-top:0">${t('بدّل الاتجاه والمرحلة والمظهر من اللوحة الجانبية: الأرقام تُحسب حيًا. الجدول الكامل لكل التركيبات في CONTRAST.csv (سكربت).', 'Switch direction, stage and theme in the side panel: ratios are computed live. The full table for every combination is CONTRAST.csv (script).')}</p>
      <div class="pal"></div></div>${ui.nav('me')}`,
    mount(el) {
      el.querySelector('[data-play]').addEventListener('click', () => { const h = el.querySelector('.rw-hero'); h.innerHTML = rewardMark(0, 8, 150, true); EM.feedback('reward'); playReward(h); });
      if (EM.current().params.play) setTimeout(() => playReward(el.querySelector('.rw-hero')), 300);
      el.querySelectorAll('[data-mo]').forEach((b) => b.addEventListener('click', () => { const k = b.dataset.mo, d = el.querySelector(`[data-demo="${k}"]`); d.innerHTML = k === 'reward' ? rewardMark(0, 8, 40, true) : k === 'comp' ? '' : `<i class="mo-box ${k}"></i>`;
        const box = d.firstElementChild; EM.feedback(k === 'ok' ? 'correct' : k === 'bad' ? 'wrong' : 'tap');
        if (k === 'push') EM.anim(box, [{ transform: 'translateX(-24px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 380, easing: 'cubic-bezier(.2,.8,.2,1)' });
        if (k === 'sheet') EM.anim(box, [{ transform: 'translateY(24px)', opacity: 0 }, { transform: 'none', opacity: 1 }], { duration: 380, easing: 'cubic-bezier(.2,.8,.2,1)' });
        if (k === 'ok') EM.anim(box, [{ transform: 'scale(.6)' }, { transform: 'scale(1.12)' }, { transform: 'scale(1)' }], { duration: 300, easing: 'cubic-bezier(.2,1.3,.4,1)' });
        if (k === 'bad') EM.anim(box, [{ transform: 'none' }, { transform: 'translateX(4px)' }, { transform: 'translateX(-4px)' }, { transform: 'translateX(4px)' }, { transform: 'none' }], { duration: 260, easing: 'ease-out' });
        if (k === 'reward') playReward(d);
        if (k === 'comp') { const c = EM.companion.mount(d, { size: 40, react: false }); c.set('correct'); setTimeout(() => { c.set('idle'); }, 900); } }));
      const pal = el.querySelector('.pal'), vp = document.querySelector('#viewport') || document.body;
      const paint = () => { const bg = resolve(vp, '--bg');
        pal.innerHTML = `<div class="sw-row">${['--bg', '--paper', '--ink', '--ink-2', '--pri', '--on-pri', '--gold', '--ok', '--red'].map((v) => `<span class="sw2"><i style="background:var(${v})"></i><small dir="ltr">${v.slice(2)}</small></span>`).join('')}</div>
          <table class="ct"><tbody>${PAIRS.map(([f, b, need, a, e]) => { const B = over(resolve(vp, b), bg), Fc = over(resolve(vp, f), B), r = ratio(Fc, B);
            return `<tr><td>${t(a, e)}</td><td dir="ltr" class="num">${r.toFixed(2)}:1</td><td><span class="tag ${r >= need ? 'pass' : 'fail'}">${r >= need ? '✓' : '✗'} ${need === 3 ? '3:1' : 'AA'}</span></td></tr>`; }).join('')}</tbody></table>`; };
      paint();
    } });

  const css = document.createElement('style');
  css.textContent = `
  .rmark .rm-ring{fill:none;stroke:var(--gold,var(--pri));stroke-width:1.5;opacity:.6}.rmark .rm-p{fill:color-mix(in srgb,var(--line) 70%,transparent);stroke:var(--gold,var(--pri));stroke-width:1;transform-box:view-box;transform-origin:0 0}
  .rmark .rm-p.on{fill:var(--gold,var(--pri))}.rmark .rm-c path{fill:var(--paper);stroke:var(--gold,var(--pri));stroke-width:6}.rmark.done .rm-c path,.rmark:not(.reveal) .rm-p.on~.rm-c path{fill:var(--gold-2,var(--gold))}
  .rmark .rm-c{transform-box:fill-box;transform-origin:center}.rmark .rm-rays path{stroke:var(--gold,var(--pri));stroke-width:2;stroke-linecap:round}.rmark .rm-rays{opacity:0;transform-origin:center;transform-box:view-box}.rmark.done .rm-rays{opacity:.85}
  .mmk .mm-r{fill:none;stroke:var(--pri);stroke-width:2}.mmk .mm-f{fill:var(--pri)}.mmk.l4 .mm-f{fill:var(--gold,var(--pri))}.mmk.l4 .mm-r{stroke:var(--gold,var(--pri))}.mmk .mm-s{fill:var(--paper)}.mmk.l0 .mm-r{stroke:var(--ink-2)}
  .idn h3{margin:18px 0 8px}.idn-wm{display:flex;flex-direction:column;align-items:center;padding:22px 14px !important}.idn-icons{gap:10px;align-items:center}.idn-icons .appicon{flex:none;filter:drop-shadow(0 4px 10px rgba(0,0,0,.18))}
  .ic-grid{display:grid;grid-template-columns:repeat(6,1fr);gap:6px}.icg{display:flex;flex-direction:column;align-items:center;gap:2px;padding:8px 0;border-radius:10px;background:var(--paper);box-shadow:inset 0 0 0 1px var(--line);color:var(--ink)}.icg small{font:500 8.5px Inter;color:var(--ink-2)}
  .rw-hero{display:flex;justify-content:center;padding:6px 0 10px}.rw-steps{justify-content:space-around;margin-top:12px}.mm-row{justify-content:space-around;margin-top:10px}
  .mp-pr{padding-inline-start:20px;margin:0 0 10px;display:flex;flex-direction:column;gap:4px}.mo-row{display:flex;align-items:center;gap:10px;padding:10px 12px !important}body.fs-large .idn-icons{flex-wrap:wrap}body.fs-large .idn-icons>.col{flex-basis:100%}body.fs-large .mo-row{flex-wrap:wrap}body.fs-large .mo-row .grow{flex-basis:100%;order:3}body.fs-large .mm-row{flex-wrap:wrap;justify-content:center;gap:10px}.mo-row .chip{min-height:40px;flex:none}
  .mo-demo{width:44px;height:44px;display:grid;place-items:center;flex:none}.mo-box{display:block;width:26px;height:26px;border-radius:7px;background:var(--pri)}.mo-box.ok{background:var(--ok)}.mo-box.bad{background:var(--red)}
  .sw-row{display:grid;grid-template-columns:repeat(9,1fr);gap:4px;margin-bottom:10px}.sw2{display:flex;flex-direction:column;align-items:center;gap:3px}.sw2 i{width:100%;aspect-ratio:1;border-radius:8px;box-shadow:inset 0 0 0 1px var(--line)}.sw2 small{font:500 8px Inter;color:var(--ink-2)}
  .ct{width:100%;border-collapse:collapse;font-size:calc(var(--fs)*13px)}.ct td{padding:6px 4px;border-bottom:1px solid var(--line)}.ct td:nth-child(2){text-align:center;font-family:Inter}.tag.pass{background:var(--ok-bg) !important;color:var(--ok) !important}.tag.fail{background:var(--bad-bg) !important;color:var(--red) !important}
  body[data-dir="A"] .rmark,body[data-dir="A"] .mmk{--gold:#B97D0C;--gold-2:#F2C14E}body[data-dir="A"][data-theme="dark"] .rmark,body[data-dir="A"][data-theme="dark"] .mmk{--gold:#F2C14E;--gold-2:#FFE08A}
  body[data-dir="C"] .rmark,body[data-dir="C"] .mmk{--gold:var(--star-c);--gold-2:color-mix(in srgb,var(--star-c) 60%,#fff)}body[data-dir="C"] .rmark .rm-ring{opacity:.9}
  body.fs-large .ic-grid{grid-template-columns:repeat(4,1fr)}body.fs-large .sw-row{grid-template-columns:repeat(5,1fr)}`;
  document.head.appendChild(css);
})();
