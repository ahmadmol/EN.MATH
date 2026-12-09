/* Games (EDUCATIONAL_STRATEGY §9, R-PRD-12: the math IS the mechanic).
   SCR-GAM-00 hub · SCR-GAM-G1 Number-line race · SCR-GAM-G2 Equation balance.
   Each game: instructions, play, feedback, pause, result, calm (no timer, reduced motion). Stars come from accuracy, never speed. */
(function () {
  const { t, AR, M, frame, topbar, btn, chip, ring, companion, ico, icoFill, register } = K;

  if (!document.getElementById('gm-style')) {
    const s = document.createElement('style'); s.id = 'gm-style';
    s.textContent = `
      .gm-dock { padding: 12px 20px 18px; border-top: 1px solid var(--outlineVariant); background: var(--surface); }
      .gm-scene { border-radius: 22px; overflow: hidden; display: block; }
      .gm-scene svg { display: block; }
      .gm-seg { flex: 1; height: 8px; border-radius: 4px; background: var(--surfaceContainerHigh); }
      .gm-target { display: flex; align-items: center; justify-content: center; gap: 14px; padding: 10px 16px; border-radius: 20px; background: var(--surfaceContainer); }
      .gm-ctl { display: grid; grid-template-columns: 64px 1fr 64px; gap: 10px; direction: ltr; align-items: center; }
      .gm-ctl .k { height: 52px; border-radius: 16px; display: grid; place-items: center; background: var(--secondaryContainer); color: var(--onSecondaryContainer); font-family: Inter; font-weight: 600; font-size: var(--s15); }
      .gm-ctl .rd { height: 52px; border-radius: 16px; display: flex; align-items: center; justify-content: center; gap: 8px; box-shadow: inset 0 0 0 1.5px var(--outline); font-family: Inter; font-weight: 600; font-size: var(--s20); }
      .gm-ops { display: flex; gap: 8px; direction: ltr; flex-wrap: wrap; }
      .gm-op { min-width: 60px; height: 52px; padding: 0 12px; border-radius: 16px; display: inline-flex; align-items: center; justify-content: center; background: var(--surface); box-shadow: inset 0 0 0 1.5px var(--outline); font-family: var(--font-math); font-size: var(--s20); color: var(--mathInk); flex: 1; }
      .gm-op.on { background: var(--primary); color: var(--onPrimary); box-shadow: none; }
      .gm-op.on .math { color: var(--onPrimary); }
      .gm-step { display: flex; gap: 12px; align-items: flex-start; padding: 8px 0; }
      .gm-step .n { width: 30px; height: 30px; border-radius: 15px; display: grid; place-items: center; flex: none; background: var(--primary); color: var(--onPrimary); font-family: Inter; font-weight: 700; font-size: var(--s14); }
      .gm-tile { border-radius: 16px; padding: 10px 8px; text-align: center; background: var(--surfaceContainer); flex: 1; min-width: 0; }
      .gm-tile .num { display: block; font-size: var(--s20); font-weight: 700; line-height: 1.25; }
      .gm-gate { border-radius: 14px; padding: 8px 4px 6px; text-align: center; background: var(--surfaceContainer); position: relative; }
      .gm-gate .m { font-size: var(--s17); min-height: 34px; display: flex; align-items: center; justify-content: center; }
      .gm-gate .p { font-family: Inter; font-size: var(--s12); color: var(--onSurfaceVariant); direction: ltr; }
      .gm-gate i.d { position: absolute; top: 7px; inset-inline-start: 7px; width: 8px; height: 8px; border-radius: 4px; }
      .gm-calm { display: flex; align-items: center; gap: 8px; margin: 0 16px 6px; padding: 8px 12px; border-radius: 14px; background: var(--primaryContainer); color: var(--onPrimaryContainer); font-size: var(--s13); font-weight: 500; }
      .gm-sheetrow { display: flex; align-items: center; gap: 14px; min-height: 56px; }
      .gm-sheetrow + .gm-sheetrow { border-top: 1px solid var(--outlineVariant); }
      .gm-sheetrow .ic { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; background: var(--surfaceContainer); color: var(--primary); flex: none; }
      body.fs-large .gm-ctl { grid-template-columns: 72px 1fr 72px; }
      body.fs-large .gm-tiles { flex-wrap: wrap; }
      body.fs-large .gm-tiles > * { flex-basis: 40%; }
    `;
    document.head.appendChild(s);
  }

  const vv = (s) => s.replace(/(^|[^a-zA-Z<\/])([a-zA-Z])(?![a-zA-Z>])/g, '$1<i>$2</i>');
  const op = (o) => `<span class="op">${o}</span>`;
  const F = (a, b) => M.m(M.frac(a, b));
  const dock = (inner) => `<div class="gm-dock">${inner}</div>`;
  const stars = (n, size = 30) => [0, 1, 2].map((i) => `<span style="display:inline-flex;color:${i < n ? 'var(--tertiary)' : 'var(--outline)'}">${i < n ? icoFill('star', size) : ico('star', size)}</span>`).join('');
  const segs = (list) => `<div class="row" style="gap:4px;margin-top:7px">${list.map((s) => `<span class="gm-seg" style="${s === 'p' ? 'background:var(--correct)' : s === 'a' ? 'background:var(--secondary)' : s === 'c' ? 'background:transparent;box-shadow:inset 0 0 0 2px var(--primary)' : ''}"></span>`).join('')}</div>`;
  const hud = (o) => `<div class="row" style="gap:10px;padding:6px 12px 6px">
      <span class="iconbtn tonal" style="width:48px;height:48px">${ico('pause', 22)}</span>
      <div class="grow"><div class="row between" style="gap:6px"><span class="t-label-l">${o.label}</span>${o.right || ''}</div>${segs(o.segs)}</div>
      ${o.calm ? `<span style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;flex:none;background:var(--primaryContainer);color:var(--onPrimaryContainer)">${ico('moon', 22)}</span>`
        : ring(o.pct, 48, 5, 'var(--primary)', `<span class="num" style="font-size:var(--s15)">${o.sec}</span>`)}
    </div>${o.calm ? `<div class="gm-calm">${ico('moon', 18)}<span>${t('الوضع الهادئ: بلا مؤقت، وحركة مخففة. خذ وقتك.', 'Calm mode: no timer, reduced motion. Take your time.')}</span></div>` : ''}`;
  const speed = (n, down) => `<span class="row t-label" style="gap:5px;color:var(--onSurfaceVariant)">${t('السرعة', 'Speed')}<span style="display:inline-flex;align-items:flex-end;gap:2px;height:16px;direction:ltr">${[0, 1, 2, 3, 4].map((i) => `<i style="width:4px;height:${6 + i * 2.5}px;border-radius:2px;background:${i < n ? (down ? 'var(--secondary)' : 'var(--correct)') : 'var(--surfaceContainerHigh)'}"></i>`).join('')}</span></span>`;

  /* =====================================================================
     G1 · Number-line race. The car stops where you place it on the line.
     ===================================================================== */
  const car = (cx, by, o = {}) => `<g transform="translate(${cx - 30} ${by - 30})">
      ${o.motion ? `<g stroke="var(--onSurfaceVariant)" stroke-width="2" stroke-linecap="round" opacity=".45"><line x1="-18" y1="9" x2="-4" y2="9"/><line x1="-24" y1="16" x2="-6" y2="16"/><line x1="-14" y1="22" x2="-3" y2="22"/></g>` : ''}
      <path d="M3 21 Q3 14 10 13 L18 12 L25 4 Q27 2 31 2 L42 2 Q46 2 48 5 L53 12 Q58 13 59 17 L59 22 Q59 25 56 25 L6 25 Q3 25 3 22Z" fill="${o.color || 'var(--secondary)'}"/>
      <path d="M27.5 5 L40.5 5 Q42.5 5 43.5 7 L47 12 L22.5 12Z" fill="var(--surface)" opacity=".92"/>
      <line x1="35" y1="4.5" x2="35" y2="12.5" stroke="${o.color || 'var(--secondary)'}" stroke-width="2.2"/>
      <rect x="54" y="15" width="5" height="3.5" rx="1.5" fill="var(--tertiary)"/>
      <circle cx="16" cy="24" r="6" fill="var(--onSurface)"/><circle cx="16" cy="24" r="2.3" fill="var(--surface)"/>
      <circle cx="47" cy="24" r="6" fill="var(--onSurface)"/><circle cx="47" cy="24" r="2.3" fill="var(--surface)"/>
    </g>`;
  /* scene: o = { lo, hi, labels, car, readout, gate:{v,label}, thirds, motion, H } */
  const nlScene = (o) => {
    const W = 353, H = o.H || 248, X0 = 26, X1 = W - 26, px = (v) => X0 + ((v - o.lo) / (o.hi - o.lo)) * (X1 - X0);
    const ROAD = H - 104, LINE = H - 40, BN = Math.max(8, ROAD - 58);
    let tk = '';
    for (let i = 0; i <= 10; i++) {
      const v = o.lo + (o.hi - o.lo) * i / 10, x = px(v), big = i % 10 === 0, mid = i === 5;
      tk += `<line x1="${x}" y1="${LINE - (big ? 12 : mid ? 9 : 6)}" x2="${x}" y2="${LINE + (big ? 12 : mid ? 9 : 6)}" stroke="var(--onSurface)" stroke-width="${big ? 2.4 : 1.6}"/>`;
    }
    const lab = (o.labels || []).map(([v, s]) => `<text x="${px(v)}" y="${LINE + 32}" text-anchor="middle" font-family="STIX Text" font-size="18" fill="var(--mathInk)">${s}</text>`).join('');
    const c = o.car !== undefined ? px(o.car) : null;
    const g = o.gate ? px(o.gate.v) : null;
    return `<svg width="${W}" height="${H}" viewBox="0 0 ${W} ${H}" style="direction:ltr">
      <rect width="${W}" height="${H}" fill="var(--surfaceContainer)"/>
      <circle cx="${W - 58}" cy="${Math.max(30, ROAD - 92)}" r="20" fill="var(--tertiary)" opacity=".75"/>
      <path d="M0 ${ROAD - 30} C 60 ${ROAD - 74}, 110 ${ROAD - 60}, 150 ${ROAD - 40} S 240 ${ROAD - 86}, 290 ${ROAD - 50} S 340 ${ROAD - 52}, ${W} ${ROAD - 62} L${W} ${ROAD} L0 ${ROAD}Z" fill="color-mix(in srgb, var(--primary) 16%, var(--surfaceContainer))"/>
      <path d="M0 ${ROAD - 12} C 70 ${ROAD - 40}, 140 ${ROAD - 10}, 200 ${ROAD - 26} S 300 ${ROAD - 30}, ${W} ${ROAD - 14} L${W} ${ROAD} L0 ${ROAD}Z" fill="color-mix(in srgb, var(--primary) 30%, var(--surfaceContainer))"/>
      ${[[40, 28], [92, 34], [236, 40], [318, 30]].map(([x, d]) => `<rect x="${x - 1.5}" y="${ROAD - d + 8}" width="3" height="12" fill="color-mix(in srgb, var(--onSurface) 40%, transparent)"/><circle cx="${x}" cy="${ROAD - d}" r="9" fill="color-mix(in srgb, var(--primary) 55%, var(--surfaceContainer))"/>`).join('')}
      <rect x="0" y="${ROAD}" width="${W}" height="${LINE - ROAD - 16}" fill="color-mix(in srgb, var(--onSurface) 13%, var(--surfaceContainer))"/>
      <line x1="0" y1="${ROAD + (LINE - ROAD - 16) / 2}" x2="${W}" y2="${ROAD + (LINE - ROAD - 16) / 2}" stroke="var(--surface)" stroke-width="3" stroke-dasharray="16 14" opacity=".8"/>
      <rect x="0" y="${LINE - 16}" width="${W}" height="56" fill="var(--surface)"/>
      ${o.span ? `<line x1="${px(o.span[0])}" y1="${LINE}" x2="${px(o.span[1])}" y2="${LINE}" stroke="var(--secondary)" stroke-width="8" stroke-linecap="round" opacity=".55"/>` : ''}
      <line x1="${X0 - 14}" y1="${LINE}" x2="${X1 + 14}" y2="${LINE}" stroke="var(--onSurface)" stroke-width="2.4"/>
      <path d="M${X1 + 18} ${LINE} l-8 -5 v10z" fill="var(--onSurface)"/>
      ${tk}${lab}
      ${o.thirds ? [1, 2].map((k) => `<line x1="${px(o.lo + k / 3)}" y1="${LINE - 14}" x2="${px(o.lo + k / 3)}" y2="${LINE + 14}" stroke="var(--hint)" stroke-width="2.4"/>`).join('') : ''}
      ${g !== null ? `<g><rect x="${g - 2}" y="${BN + 20}" width="4" height="${LINE - BN - 20}" fill="var(--correct)"/>
        <rect x="${g - 42}" y="${BN}" width="84" height="28" rx="10" fill="var(--correct)"/>
        <text x="${g}" y="${BN + 19}" text-anchor="middle" font-family="STIX Text" font-size="17" fill="var(--surface)">${o.gate.label}</text>
        <circle cx="${g}" cy="${LINE}" r="6" fill="var(--correct)" stroke="var(--surface)" stroke-width="2.5"/></g>` : ''}
      ${c !== null ? `${car(c, LINE - 22, { motion: o.motion, color: o.carColor })}
        <line x1="${c}" y1="${LINE - 22}" x2="${c}" y2="${LINE}" stroke="var(--primary)" stroke-width="2" stroke-dasharray="3 3"/>
        <circle cx="${c}" cy="${LINE}" r="7" fill="${o.carColor || 'var(--primary)'}" stroke="var(--surface)" stroke-width="3"/>
        ${o.readout ? `<g><rect x="${c - 32}" y="${LINE - 92}" width="64" height="28" rx="14" fill="${o.carColor || 'var(--primary)'}"/><path d="M${c - 6} ${LINE - 64.5} l6 7 l6 -7z" fill="${o.carColor || 'var(--primary)'}"/>
          <text x="${c}" y="${LINE - 72.5}" text-anchor="middle" font-family="Inter" font-weight="700" font-size="15" fill="var(--surface)">${o.readout}</text></g>` : ''}` : ''}
    </svg>`;
  };
  const sceneBox = (svg, style = '') => `<div class="gm-scene" style="${style}">${svg}</div>`;
  /* precision lens: a 0.2-wide window around the car, one tick per 0.01 (it never shows the target) */
  const fmt = (v) => v.toFixed(1).replace('-', '−');
  const lens = (lo, val) => {
    const W = 321, X0 = 16, X1 = W - 16, px = (v) => X0 + ((v - lo) / 0.2) * (X1 - X0);
    let tk = '';
    for (let i = 0; i <= 20; i++) { const x = px(lo + i * 0.01), b = i % 10 === 0, m = i % 5 === 0; tk += `<line x1="${x}" y1="${30 - (b ? 11 : m ? 8 : 5)}" x2="${x}" y2="${30 + (b ? 11 : m ? 8 : 5)}" stroke="var(--onSurface)" stroke-width="${b ? 2.2 : 1.3}"/>`; }
    const lab = [0, 0.1, 0.2].map((d) => `<text x="${px(lo + d)}" y="62" text-anchor="middle" font-family="STIX Text" font-size="16" fill="var(--mathInk)">${fmt(lo + d)}</text>`).join('');
    const c = px(val);
    return `<div class="card" style="margin-top:10px;padding:10px 16px 6px">
      <div class="row between t-label"><span class="row" style="gap:6px;font-weight:600">${ico('search', 16)}${t('المكبّر', 'Lens')}</span><span class="muted">${t('كل شَرطة', 'Each tick')} <b class="num" style="direction:ltr;display:inline-block">0.01</b></span></div>
      <svg width="${W}" height="70" style="display:block;direction:ltr;margin-top:2px">
        <line x1="4" y1="30" x2="${W - 4}" y2="30" stroke="var(--onSurface)" stroke-width="2"/>${tk}${lab}
        <path d="M${c - 8} 6 h16 l-8 11z" fill="var(--primary)"/><line x1="${c}" y1="12" x2="${c}" y2="44" stroke="var(--primary)" stroke-width="3" stroke-linecap="round"/>
      </svg></div>`;
  };

  const G1_T = t('سباق خط الأعداد', 'Number-line race');
  const target = (kicker, math) => `<div class="gm-target"><span class="t-label muted" style="max-width:120px">${kicker}</span><span style="font-size:var(--s34);line-height:1">${math}</span></div>`;
  const nudge = (val) => `<div class="gm-ctl"><span class="k">−0.01</span><span class="rd"><span class="t-label muted" style="font-family:var(--font-text);font-weight:500">${t('موضعك', 'At')}</span>${val}</span><span class="k">+0.01</span></div>`;
  const g1Play = (calm) => calm
    ? frame(`${target(t('ضع السيارة عند', 'Park the car at'), M.m(`−${M.sqrt('2')}`))}
        <div style="height:10px"></div>
        ${sceneBox(nlScene({ lo: -2, hi: -1, labels: [[-2, '−2'], [-1.5, '−1.5'], [-1, '−1']], car: -1.4, readout: '−1.40' }))}
        ${lens(-1.5, -1.4)}
        <div class="t-label muted row fs-hide" style="gap:6px;margin-top:10px;justify-content:center">${ico('info', 16)}${t('اسحب السيارة، أو استخدم الأزرار، أو اكتب العدد.', 'Drag the car, use the buttons, or type the number.')}</div>`,
      { top: hud({ label: `${t('البوابة', 'Gate')} <span class="num">6</span> ${t('من', 'of')} <span class="num">8</span>`, segs: ['p', 'p', 'p', 'a', 'p', 'c', '', ''], calm: true }),
        bottom: dock(`${nudge('−1.40')}<div class="row" style="gap:10px;margin-top:10px"><span class="btn outline" style="padding:0 16px">${ico('pencil', 20)}${t('اكتب العدد', 'Type it')}</span>${btn(t('ثبّت هنا', 'Park here'), 'primary grow')}</div>`) })
    : frame(`${target(t('ضع السيارة عند', 'Park the car at'), M.m(M.sqrt('3')))}
        <div style="height:10px"></div>
        ${sceneBox(nlScene({ lo: 1, hi: 2, labels: [[1, '1'], [1.5, '1.5'], [2, '2']], car: 1.7, readout: '1.70', motion: true }))}
        ${lens(1.6, 1.7)}
        <div class="t-label muted row fs-hide" style="gap:6px;margin-top:10px;justify-content:center">${ico('bolt', 16)}${t('كلما اقتربت من العدد، انطلقت أسرع إلى البوابة التالية.', 'The closer you park, the faster you reach the next gate.')}</div>`,
      { top: hud({ label: `${t('البوابة', 'Gate')} <span class="num">3</span> ${t('من', 'of')} <span class="num">8</span>`, right: speed(5), segs: ['p', 'p', 'c', '', '', '', '', ''], pct: 72, sec: '11' }),
        bottom: dock(`${nudge('1.70')}<div style="margin-top:10px">${btn(t('ثبّت السيارة هنا', 'Park here'), 'primary block')}</div>`) });

  const g1Feedback = () => frame(`${target(t('البوابة 4', 'Gate 4'), F('5', '3'))}
      <div style="height:10px"></div>
      ${sceneBox(nlScene({ lo: 1, hi: 2, labels: [[1, '1'], [1.5, '1.5'], [2, '2']], car: 1.5, readout: '1.50', carColor: 'var(--secondary)', gate: { v: 5 / 3, label: '5/3 ≈ 1.67' }, thirds: true, span: [1.5, 5 / 3] }))}
      <div class="row t-label" style="gap:10px;justify-content:center;margin-top:8px;color:var(--onSurfaceVariant)">
        <span class="row" style="gap:5px"><i style="width:14px;height:3px;border-radius:2px;background:var(--hint)"></i>${t('أثلاث الوحدة', 'thirds of 1')}</span>
        <span class="row" style="gap:5px"><i style="width:14px;height:6px;border-radius:3px;background:var(--secondary);opacity:.6"></i>${t('البُعد', 'gap')} <b class="num" style="direction:ltr">0.17</b></span></div>`,
    { top: hud({ label: `${t('البوابة', 'Gate')} <span class="num">4</span> ${t('من', 'of')} <span class="num">8</span>`, right: speed(3, true), segs: ['p', 'p', 'p', 'a', '', '', '', ''], pct: 40, sec: '6' }),
      overlay: `<div style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:var(--secondaryContainer);color:var(--onSecondaryContainer);border-radius:24px 24px 0 0;padding:18px 20px 22px;box-shadow:0 -8px 24px rgba(0,0,0,.1)">
        <div class="row" style="gap:10px"><span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;background:var(--secondary);color:var(--surface)">${ico('target', 20)}</span><span class="t-title-l grow" style="font-size:var(--s20);font-weight:700">${t('قريب، وأبطأتَ قليلًا', 'Close, a little slower')}</span></div>
        <div class="t-body" style="margin-top:10px;color:var(--onSurface)">${t('قسّم المسافة من 1 إلى 2 إلى ثلاثة أثلاث، وخذ ثلثين:', 'Split 1 to 2 into thirds and take two:')}</div>
        <div style="text-align:center;margin-top:6px;font-size:var(--s20)">${M.m(`${M.frac('5', '3')}${op('=')}1${op('+')}${M.frac('2', '3')}${op('≈')}1.67`)}</div>
        <div class="t-body" style="margin-top:6px;color:var(--onSurface)">${t('وضعتَها عند', 'You parked at')} ${M.m(`1.5${op('=')}${M.frac('3', '2')}`)}${t('، أي نصف الوحدة لا ثلثيها.', ': half the unit, not two thirds.')}</div>
        <div class="row fs-col" style="gap:10px;margin-top:14px;align-items:stretch">${btn(t('البوابة التالية', 'Next gate'), 'primary grow').replace('class="btn primary grow', 'style="background:var(--secondary);color:var(--surface)" class="btn primary grow')}</div>
        <div class="t-label" style="text-align:center;margin-top:8px;opacity:.85">${t('الخطأ يكلّف سرعة هذه البوابة فقط.', 'A miss only costs this gate’s speed.')}</div>
      </div>` });

  /* pause sheet (shared) */
  const pauseSheet = (saved, extra = '') => `<div class="scrim"></div>
    <div class="sheet">
      <div class="row" style="gap:12px"><span style="width:48px;height:48px;border-radius:24px;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer);flex:none">${ico('pause', 24)}</span>
        <div class="grow"><div class="t-title-l">${t('اللعبة متوقفة', 'Paused')}</div><div class="t-label muted">${saved}</div></div></div>
      <div style="margin-top:12px">
        <div class="gm-sheetrow"><span class="ic">${ico('moon')}</span><div class="grow"><div class="t-label-l">${t('الوضع الهادئ', 'Calm mode')}</div><div class="t-label muted">${t('بلا مؤقت، وحركة مخففة', 'No timer, reduced motion')}</div></div><span class="switch"></span></div>
        <div class="gm-sheetrow"><span class="ic">${ico('help')}</span><div class="grow t-label-l">${t('كيف تلعب', 'How to play')}</div><span style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 20)}</span></div>
        <div class="gm-sheetrow"><span class="ic">${ico('refresh')}</span><div class="grow t-label-l">${t('ابدأ الجولة من جديد', 'Restart round')}</div><span style="color:var(--onSurfaceVariant)">${ico(AR ? 'chevL' : 'chevR', 20)}</span></div>
        ${extra}
      </div>
      <div class="row fs-col" style="gap:10px;margin-top:16px">${btn(t('اخرج', 'Exit'), 'outline')}${btn(t('تابع', 'Resume'), 'primary grow', 'play')}</div>
    </div>`;

  const instructions = (o) => frame(`
      <div class="gm-scene" style="position:relative">${o.art}</div>
      <div class="t-headline" style="margin-top:14px">${o.title}</div>
      <div class="row fs-wrap" style="gap:6px;margin-top:6px">${o.skills.map((s) => chip(s)).join('')}</div>
      <div style="margin-top:10px">${o.steps.map((s, i) => `<div class="gm-step"><span class="n">${i + 1}</span><span class="t-body" style="line-height:1.5;padding-top:2px">${s}</span></div>`).join('')}</div>
      <div class="card" style="margin-top:6px;padding:12px 14px;display:flex;gap:12px;align-items:center"><span class="row" style="gap:0;flex:none">${stars(3, 20)}</span><span class="t-label" style="line-height:1.45">${o.starRule}</span></div>`,
    { top: `<div class="row between" style="padding:6px 12px"><span class="iconbtn">${ico('x', 24)}</span><span class="t-label-l muted">${t('كيف تلعب', 'How to play')}</span><span style="width:48px"></span></div>`,
      bottom: dock(`<div class="segmented fs-stack" style="height:48px;margin-bottom:12px"><span class="on">${o.modeA}</span><span><span class="row" style="gap:6px">${ico('moon', 16)}${t('هادئ · بلا مؤقت', 'Calm · untimed')}</span></span></div>
        <div class="row fs-col" style="gap:10px">${btn(t('جولة تجريبية', 'Practice run'), 'outline')}${btn(t('ابدأ', 'Start'), 'primary grow', 'play')}</div>`) });

  /* result (shared shell) */
  const resultShell = (o) => frame(`
      <div style="text-align:center">
        <div class="fs-hide" style="display:flex;justify-content:center;margin-top:-4px">${companion('lama', o.pose || 'celebration', 132)}</div>
        <div class="t-headline" style="margin-top:2px">${o.title}</div>
        <div class="row" style="justify-content:center;gap:4px;margin-top:4px">${stars(o.stars, 34)}</div>
        <div class="t-label muted" style="margin-top:4px">${o.sub}</div>
      </div>
      ${o.body}
      <div class="row between" style="margin-top:12px;padding:10px 14px;border-radius:14px;background:var(--surfaceContainer);gap:10px">
        <span class="row" style="gap:8px;color:var(--gem)">${icoFill('gem', 20)}<b class="num" style="direction:ltr">+5</b><span class="t-label muted">${t('جواهر تدريب', 'practice gems')}</span></span>
        <span class="t-label muted" style="text-align:end">${o.evidence}</span>
      </div>`,
    { top: `<div class="row" style="padding:6px 12px"><span class="iconbtn">${ico('x', 24)}</span></div>`,
      bottom: dock(`<div class="row fs-col" style="gap:10px">${btn(t('جولة أخرى', 'Play again'), 'outline', 'refresh')}${btn(o.cta, 'primary grow')}</div>`) });

  const GATES = [
    [F('3', '4'), '0.75', 0], [M.m(`−${M.frac('1', '2')}`), '−0.52', 0.02], [M.m(M.sqrt('3')), '1.70', 0.03], [F('5', '3'), '1.50', 0.17],
    [M.m('|−2.5|'), '2.50', 0], [M.m(`−${M.sqrt('2')}`), '−1.40', 0.01], [F('7', '4'), '1.78', 0.03], [M.m(M.sqrt('5')), '2.20', 0.04],
  ];

  register('SCR-GAM-G1', {
    stage: 'g9', group: 'games', title: 'G1 Number-line race', variants: ['en', 'en-dark', 'fs2'],
    states: {
      instructions: () => instructions({
        title: G1_T,
        art: nlScene({ lo: 1, hi: 2, labels: [[1, '1'], [1.5, '1.5'], [2, '2']], car: 1.42, gate: { v: Math.sqrt(3), label: '√3 ≈ 1.73' }, H: 200, motion: true }),
        skills: [t('الكسور', 'Fractions'), t('الجذور', 'Roots'), t('القيمة المطلقة', 'Absolute value'), t('التقريب', 'Estimation')],
        steps: [t('تظهر على البوابة قيمة: كسر أو جذر أو قيمة مطلقة.', 'A gate shows a value: a fraction, a root or an absolute value.'),
          t('اسحب السيارة إلى موضع هذه القيمة على خط الأعداد، ثم ثبّتها.', 'Drag the car to where that value sits on the number line, then park.'),
          t('كلما اقتربت انطلقت أسرع. وإن ابتعدت، نريك أين القيمة ولماذا.', 'Closer means faster. If you miss, we show where it is and why.')],
        starRule: t('النجوم من الدقة لا من السرعة: ثلاث نجوم إن كانت كل البوابات ضمن 0.05.', 'Stars come from accuracy, not speed: three if every gate is within 0.05.'),
        modeA: t('عادي · 15 ث للبوابة', 'Normal · 15 s per gate'),
      }),
      play: () => g1Play(false),
      feedback: g1Feedback,
      pause: () => { const f = g1Play(false); return f.replace(/<\/div>$/, pauseSheet(t('حُفظت الجولة عند البوابة 3 من 8', 'Saved at gate 3 of 8')) + '</div>'); },
      result: () => resultShell({
        title: t('انتهى السباق!', 'Race complete!'), stars: 2,
        sub: t('7 من 8 بوابات ضمن 0.05 · تجاوزتَ أفضل جولة سابقة لك', '7 of 8 gates within 0.05 · beat your best round'),
        body: `<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:6px;margin-top:14px">${GATES.map(([m, p, e]) => `<div class="gm-gate" style="${e > 0.05 ? 'background:var(--secondaryContainer)' : ''}"><i class="d" style="background:${e > 0.05 ? 'var(--secondary)' : 'var(--correct)'}"></i><div class="m">${m}</div><div class="p">${p}</div></div>`).join('')}</div>
          <div class="card" style="margin-top:10px;padding:12px 14px;display:flex;gap:12px;align-items:center">
            <span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;flex:none;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('bulb', 22)}</span>
            <div class="grow"><div class="t-label-l">${t('أكثر ما أبطأك: الكسور الأكبر من 1', 'What slowed you: fractions above 1')}</div>
            <div class="t-label muted" style="margin-top:3px">${t('حوّلها أولًا:', 'Convert first:')} ${M.m(`${M.frac('5', '3')}${op('=')}1${op('+')}${M.frac('2', '3')}`)}</div></div></div>`,
        evidence: t('تُحسب تدريبًا لمهارة «الترتيب والتقريب»', 'Counts as practice for ordering'),
        cta: t('تدرّب على الكسور الأكبر من 1', 'Practise this skill'),
      }),
      calm: () => g1Play(true),
    },
  });

  /* =====================================================================
     G2 · Equation balance. Operations act on both pans; isolate x in the fewest moves.
     ===================================================================== */
  const item = (it, x, y, w, h) => {
    const gh = it.ghost;
    if (it.k === 'x') return gh ? `<rect x="${x + 1}" y="${y + 1}" width="${w - 2}" height="${h - 2}" rx="7" fill="none" stroke="var(--primary)" stroke-width="2" stroke-dasharray="4 3"/>`
      : `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="8" fill="var(--primary)"/><rect x="${x + 5}" y="${y + 4}" width="${w - 10}" height="3" rx="1.5" fill="var(--onPrimary)" opacity=".25"/><text x="${x + w / 2}" y="${y + h / 2 + 7}" text-anchor="middle" font-family="STIX Text" font-style="italic" font-size="21" fill="var(--onPrimary)">x</text>`;
    if (it.k === 'u') return gh ? `<rect x="${x + 1}" y="${y + 1}" width="${w - 2}" height="${h - 2}" rx="5" fill="none" stroke="var(--secondary)" stroke-width="2" stroke-dasharray="3 3"/>`
      : `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="5" fill="var(--secondary)"/><rect x="${x + 4}" y="${y + 3}" width="${w - 8}" height="3" rx="1.5" fill="var(--surface)" opacity=".45"/>`;
    return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="11" fill="${it.c === 'x' ? 'var(--primaryContainer)' : 'var(--secondaryContainer)'}" stroke="${it.c === 'x' ? 'var(--primary)' : 'var(--secondary)'}" stroke-width="1.5"/><text x="${x + w / 2}" y="${y + h / 2 + 7}" text-anchor="middle" font-family="STIX Text" font-size="21" fill="var(--mathInk)">${it.label}</text>`;
  };
  /* boxes on one row, unit weights in rows of five (ten-frame reading) */
  const stack = (items, cx, base, maxW = 128) => {
    const dim = (it) => (it.k === 'x' ? [32, 32] : it.k === 'u' ? [21, 21] : [it.w, 40]);
    const rows = []; let cur = { w: 0, h: 0, a: [], k: null };
    items.forEach((it) => { const [w, h] = dim(it); const kindBreak = it.k !== 't' && cur.k && cur.k !== it.k; const full = it.k === 'u' && cur.a.length >= 5;
      if (cur.a.length && (kindBreak || full || cur.w + 4 + w > maxW)) { rows.push(cur); cur = { w: 0, h: 0, a: [], k: null }; }
      cur.w += (cur.a.length ? 4 : 0) + w; cur.h = Math.max(cur.h, h); cur.a.push([it, w, h]); cur.k = it.k; });
    rows.push(cur);
    let y = base, out = '';
    rows.forEach((r) => { let x = cx - r.w / 2; r.a.forEach(([it, w, h]) => { out += item(it, x, y - h, w, h); x += w + 4; }); y -= r.h + 4; });
    return out;
  };
  const items = (nx, nu, ghostU = 0, ghostX = 0) => [
    ...Array.from({ length: nx }, (_, i) => ({ k: 'x', ghost: i >= nx - ghostX })),
    ...Array.from({ length: nu }, (_, i) => ({ k: 'u', ghost: i >= nu - ghostU })),
  ];
  /* Roberval-style balance: pans ride on the beam ends and stay level; tilt>0 = right side down */
  const balance = (o) => {
    const W = 353, H = o.H || 250, cx = W / 2, py = H - 58, arm = 104, th = (o.tilt || 0) * Math.PI / 180;
    const lx = cx - arm * Math.cos(th), ly = py - arm * Math.sin(th), rx = cx + arm * Math.cos(th), ry = py + arm * Math.sin(th);
    const pan = (x, y) => `<line x1="${x}" y1="${y}" x2="${x}" y2="${y - 18}" stroke="var(--onSurfaceVariant)" stroke-width="4"/><rect x="${x - 68}" y="${y - 26}" width="136" height="9" rx="4.5" fill="var(--onSurfaceVariant)"/>`;
    const eqc = o.tilt ? 'var(--incorrect)' : 'var(--correct)';
    return `<svg width="${W}" height="${H}" viewBox="0 0 ${W} ${H}" style="direction:ltr;display:block">
      <rect width="${W}" height="${H}" fill="var(--surfaceContainer)"/>
      <g fill="var(--outlineVariant)">${Array.from({ length: 15 * Math.ceil(H / 24) }, (_, i) => `<circle cx="${12 + (i % 15) * 24}" cy="${12 + Math.floor(i / 15) * 24}" r="1.4"/>`).join('')}</g>
      <rect x="0" y="${H - 22}" width="${W}" height="22" fill="color-mix(in srgb, var(--onSurface) 8%, var(--surfaceContainer))"/>
      <path d="M${cx - 54} ${H - 22} L${cx - 34} ${H - 38} L${cx + 34} ${H - 38} L${cx + 54} ${H - 22}Z" fill="var(--onSurfaceVariant)"/>
      <rect x="${cx - 5}" y="${py}" width="10" height="${H - 38 - py}" fill="var(--onSurfaceVariant)"/>
      <line x1="${lx}" y1="${ly}" x2="${rx}" y2="${ry}" stroke="var(--onSurface)" stroke-width="7" stroke-linecap="round"/>
      ${pan(lx, ly)}${pan(rx, ry)}
      ${stack(o.L, lx, ly - 28)}${stack(o.R, rx, ry - 28)}
      ${o.lifted || ''}
      <circle cx="${cx}" cy="${py}" r="17" fill="var(--surface)" stroke="${eqc}" stroke-width="3"/>
      <text x="${cx}" y="${py + 8}" text-anchor="middle" font-family="STIX Text" font-size="24" fill="${eqc}">${o.tilt ? '≠' : '='}</text>
    </svg>`;
  };
  const G2_T = t('ميزان المعادلات', 'Equation balance');
  const eqCard = (hist, eq, moves, par) => `<div class="card" style="padding:10px 14px 12px">
      <div class="row between fs-col" style="gap:8px">${hist ? `<span class="t-label muted row" style="gap:6px;direction:ltr">${hist}</span>` : `<span class="t-label muted">${t('المعادلة الآن', 'Equation now')}</span>`}
        <span class="t-label" style="white-space:nowrap">${t('الحركات', 'Moves')} <b class="num">${moves}</b> · ${t('الأقل', 'Best')} <b class="num">${par}</b></span></div>
      <div style="text-align:center;margin-top:6px;font-size:var(--s30);line-height:1.2">${eq}</div></div>`;
  const opRow = (opsList, on) => `<div class="gm-ops">${opsList.map((o, i) => `<span class="gm-op ${i === on ? 'on' : ''}">${M.m(o)}</span>`).join('')}</div>`;
  const eqm = (a, b) => M.m(vv(a) + op('=') + vv(b));
  const arrow = `<span aria-hidden="true" style="color:var(--onSurfaceVariant)">→</span>`; // moves are applied left to right, like the equation
  const histChip = (s) => `<span style="display:inline-flex;align-items:center;height:24px;padding:0 8px;border-radius:8px;background:var(--surface);color:var(--mathInk)">${M.m(s)}</span>`;

  /* the symbolic record grows beside the picture (dual coding: boxes ⇄ algebra) */
  const ladder = (rows) => `<div class="card" style="margin-top:10px;padding:8px 14px 4px">
      <div class="row between t-label"><span style="font-weight:600">${t('خطواتك بالرموز', 'Your steps in symbols')}</span><span class="muted row" style="gap:4px">${ico('info', 14)}${t('المتقطّع: ما سيُرفع من الكفتين', 'Dashed: lifted from both pans')}</span></div>
      ${rows.map(([e, o, pend], i) => `<div class="row" style="gap:10px;min-height:46px;direction:ltr;${i ? 'border-top:1px dashed var(--outlineVariant)' : ''}">
        <span class="grow" style="font-size:var(--s18);${i < rows.length - 1 ? 'opacity:.65' : ''}">${e}</span>
        ${o ? `<span style="display:inline-flex;align-items:center;gap:4px;height:30px;padding:0 10px;border-radius:10px;${pend ? 'box-shadow:inset 0 0 0 1.5px var(--primary);border:0;background:var(--primaryContainer)' : 'background:var(--surface)'}">${M.m(o)}<span class="t-label muted" style="font-family:var(--font-text);direction:${AR ? 'rtl' : 'ltr'}">${t('للكفتين', 'both')}</span></span>` : ''}</div>`).join('')}
    </div>`;

  const g2Play = () => frame(`
      ${eqCard('', M.m(`2${vv('x')}${op('+')}2${op('=')}10`), 1, 3)}
      <div style="height:10px"></div>
      ${sceneBox(balance({ L: items(2, 2, 2), R: items(0, 10, 2), H: 236 }))}
      ${ladder([[eqm('3x+2', 'x+10'), `−${vv('x')}`], [eqm('2x+2', '10'), '−2', true]])}`,
    { top: hud({ label: `${t('المعادلة', 'Equation')} <span class="num">4</span> ${t('من', 'of')} <span class="num">5</span>`, segs: ['p', 'p', 'a', 'c', ''], pct: 64, sec: '58' }),
      bottom: dock(`<div class="t-label muted" style="margin-bottom:8px">${t('اختر عملية تُطبَّق على الكفتين معًا', 'Pick an operation for both pans')}</div>
        ${opRow([`−${vv('x')}`, '−1', '−2', '÷2', '×2'], 2)}
        <div class="row" style="gap:10px;margin-top:12px"><span class="iconbtn tonal" style="width:52px;height:52px">${ico('refresh', 22)}</span>${btn(`${t('اطرح 2 من الكفتين', 'Subtract 2 from both')}`, 'primary grow')}</div>`) });

  const g2Feedback = () => frame(`
      ${eqCard(`${eqm('3x+2', 'x+10')}${ico('chevR', 14)}${histChip(`−${vv('x')}`)}`, M.m(`2${vv('x')}<span class="op" style="color:var(--incorrect)">≠</span>10`), 1, 3)}
      <div style="height:10px"></div>
      ${sceneBox(balance({ L: items(2, 0), R: items(0, 10), tilt: 9, H: 286,
        lifted: `<g transform="translate(22 34)"><rect width="21" height="21" rx="5" fill="var(--secondary)"/><rect x="25" width="21" height="21" rx="5" fill="var(--secondary)"/><path d="M20 26 q 6 22 30 34" stroke="var(--secondary)" stroke-width="2" stroke-dasharray="3 4" fill="none"/></g>` }))}`,
    { top: hud({ label: `${t('المعادلة', 'Equation')} <span class="num">4</span> ${t('من', 'of')} <span class="num">5</span>`, segs: ['p', 'p', 'a', 'c', ''], pct: 50, sec: '45' }),
      overlay: `<div style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:var(--incorrectContainer);border-radius:24px 24px 0 0;padding:18px 20px 22px;box-shadow:0 -8px 24px rgba(0,0,0,.1)">
        <div class="row" style="gap:10px;color:var(--incorrect)"><span style="width:36px;height:36px;border-radius:18px;display:grid;place-items:center;background:var(--incorrect);color:var(--surface)">${ico('swap', 20)}</span><span class="t-title-l" style="font-size:var(--s20);font-weight:700">${t('مال الميزان', 'The balance tipped')}</span></div>
        <div class="t-body" style="margin-top:10px">${t('رفعتَ 2 من الكفة اليسرى وحدها. التوازن يعني المساواة، فما تطرحه من طرف اطرحه من الآخر:', 'You lifted 2 from the left pan only. Balance means equality: take the same from both sides:')}</div>
        <div style="text-align:center;margin-top:8px;font-size:var(--s20)">${M.m(`2${vv('x')}${op('+')}2${op('−')}<b style="color:var(--incorrect)">2</b>${op('=')}10${op('−')}<b style="color:var(--incorrect)">2</b>`)}</div>
        <div class="row fs-col" style="gap:10px;margin-top:14px;align-items:stretch">${btn(t('أرجِع الوزنين', 'Put them back'), 'outline')}${btn(t('اطرح 2 من الأخرى أيضًا', 'Take 2 from the other too'), 'primary grow').replace('class="btn primary grow', 'style="background:var(--incorrect);color:var(--surface)" class="btn primary grow')}</div>
        <div class="t-label muted" style="text-align:center;margin-top:8px">${t('لا تُحتسب حركة، ولا شيء يُخصم.', 'No move counted, nothing lost.')}</div>
      </div>` });

  const tile = (label, c) => ({ k: 't', label, c, w: Math.max(52, label.replace(/<[^>]+>/g, '').length * 12 + 22) });
  const g2Calm = () => frame(`
      ${eqCard(`<span class="t-label" style="direction:${AR ? 'rtl' : 'ltr'}">${t('المستوى 6 · رموز فقط', 'Level 6 · symbols only')}</span>`, M.m(`5${vv('x')}${op('−')}3${op('=')}2${vv('x')}${op('+')}12`), 0, 3)}
      <div style="height:10px"></div>
      ${sceneBox(balance({ L: [tile('5<tspan font-style="italic">x</tspan>', 'x'), tile('−3', 'u')], R: [tile('2<tspan font-style="italic">x</tspan>', 'x'), tile('+12', 'u')], H: 240 }))}
      <div class="card" style="margin-top:10px;padding:10px 14px;display:flex;gap:10px;align-items:center;background:var(--hintContainer)"><span style="color:var(--hint)">${ico('bulb', 20)}</span><span class="t-label" style="line-height:1.5">${t('فكّر أولًا: أيّ عملية تجمع حدود', 'Think first: which move gathers the')} ${M.m(vv('x'))} ${t('في كفة واحدة؟', 'terms on one pan?')}</span></div>`,
    { top: hud({ label: `${t('المعادلة', 'Equation')} <span class="num">5</span> ${t('من', 'of')} <span class="num">5</span>`, segs: ['p', 'p', 'a', 'p', 'c'], calm: true }),
      bottom: dock(`<div class="t-label muted" style="margin-bottom:8px">${t('اختر عملية تُطبَّق على الكفتين معًا', 'Pick an operation for both pans')}</div>
        ${opRow([`−2${vv('x')}`, '+3', '−12', '÷3', '÷5'], -1)}
        <div class="row" style="gap:10px;margin-top:12px"><span class="iconbtn tonal" style="width:52px;height:52px">${ico('refresh', 22)}</span>${btn(t('اختر عملية أولًا', 'Choose an operation'), 'primary grow').replace('class="btn primary grow', 'style="opacity:.45" class="btn primary grow')}</div>`) });

  const EQS = [
    [eqm('x+5', '12'), eqm('x', '7'), 1, 1], [eqm('3x', '15'), eqm('x', '5'), 1, 1], [eqm('2x+3', '11'), eqm('x', '4'), 3, 2],
    [eqm('3x+2', 'x+10'), eqm('x', '4'), 3, 3], [eqm('5x−3', '2x+12'), eqm('x', '5'), 3, 3],
  ];

  register('SCR-GAM-G2', {
    stage: 'g9', group: 'games', title: 'G2 Equation balance', variants: ['en', 'en-dark', 'fs2'],
    states: {
      instructions: () => instructions({
        title: G2_T,
        art: balance({ L: items(3, 2), R: items(1, 10), H: 210 }),
        skills: [t('حل المعادلات الخطية', 'Linear equations'), t('خصائص المساواة', 'Properties of equality')],
        steps: [t('الميزان متوازن: ما في الكفة اليسرى يساوي ما في اليمنى.', 'The balance is level: the left pan equals the right pan.'),
          t('اختر عملية تُطبَّق على الكفتين معًا، فيبقى الميزان متوازنًا.', 'Pick an operation that acts on both pans, so it stays level.'),
          t('اعزل الصندوق ' + M.m(vv('x')) + ' وحده بأقل عدد من الحركات. تبدأ بالصناديق والأوزان، وتنتهي بالرموز.', 'Leave x alone in the fewest moves. Boxes and weights first, symbols later.')],
        starRule: t('النجوم من الحركات الصحيحة الأقل، لا من الوقت. الحركة الزائدة لا تُخصم، نريك فقط الطريق الأقصر.', 'Stars come from the fewest correct moves, not time. Extra moves cost nothing; we show the shorter path.'),
        modeA: t('عادي · 90 ث للمعادلة', 'Normal · 90 s per equation'),
      }),
      play: g2Play,
      feedback: g2Feedback,
      pause: () => { const f = g2Play(); return f.replace(/<\/div>$/, pauseSheet(t('حُفظت الجولة عند المعادلة 4 من 5', 'Saved at equation 4 of 5')) + '</div>'); },
      result: () => resultShell({
        pose: 'success', title: t('توازنت كلها!', 'All balanced!'), stars: 2,
        sub: t('5 معادلات صحيحة · 4 منها بأقل عدد من الحركات', '5 solved · 4 in the fewest moves'),
        body: `<div class="card raised" style="margin-top:14px;padding:2px 14px">${EQS.map(([e, s, m, p], i) => `<div class="row" style="gap:10px;min-height:46px;${i ? 'border-top:1px solid var(--outlineVariant)' : ''}">
            <span style="color:${m === p ? 'var(--correct)' : 'var(--secondary)'};display:inline-flex">${m === p ? icoFill('check', 18) : icoFill('minus', 18)}</span>
            <span class="grow" style="font-size:var(--s16)">${e}</span>
            <span style="font-size:var(--s16);min-width:52px">${s}</span>
            <span class="t-label" style="min-width:70px;text-align:end;${m === p ? 'color:var(--onSurfaceVariant)' : 'color:var(--secondary);font-weight:600'}">${m === p ? t('بأقل حركات', 'fewest') : t('حركة زائدة', '1 extra')}</span></div>`).join('')}</div>
          <div class="card" style="margin-top:10px;padding:12px 14px">
            <div class="row" style="gap:10px"><span style="width:36px;height:36px;border-radius:11px;display:grid;place-items:center;flex:none;background:var(--secondaryContainer);color:var(--onSecondaryContainer)">${ico('bulb', 20)}</span><span class="t-label-l grow">${t('طريق أقصر للمعادلة', 'A shorter path for')} ${eqm('2x+3', '11')}</span></div>
            <div style="display:grid;grid-template-columns:auto 1fr;gap:8px 12px;align-items:center;margin-top:10px">
              <span class="t-label muted">${t('طريقك', 'Yours')}</span><span class="row" style="gap:6px;direction:ltr;justify-content:${AR ? 'flex-end' : 'flex-start'}">${histChip('−1')}${arrow}${histChip('−2')}${arrow}${histChip('÷2')}</span>
              <span class="t-label" style="color:var(--correct);font-weight:600">${t('الأقصر', 'Shortest')}</span><span class="row" style="gap:6px;direction:ltr;justify-content:${AR ? 'flex-end' : 'flex-start'}">${histChip('−3')}${arrow}${histChip('÷2')}</span>
            </div></div>`,
        evidence: t('تُحسب تدريبًا لمهارة «حل المعادلات»', 'Counts as practice for equations'),
        cta: t('جولة أخرى بالمستوى نفسه', 'Another round, same level'),
      }),
      calm: g2Calm,
    },
  });

  /* =====================================================================
     SCR-GAM-00 · hub
     ===================================================================== */
  const gameCard = (o) => `<div class="card raised" style="padding:0;overflow:hidden">
      <div style="height:140px;overflow:hidden;position:relative">${o.art}
        ${o.badge ? `<span style="position:absolute;top:10px;inset-inline-start:10px">${chip(o.badge, '', 'sparkle').replace('class="chip "', 'class="chip" style="background:var(--surface)"')}</span>` : ''}</div>
      <div class="row" style="gap:12px;padding:12px 16px 14px">
        <div class="grow">
          <div class="t-title">${o.title}</div>
          <div class="t-label muted" style="margin-top:2px">${o.skill} · ${o.sub}</div>
          <div class="row" style="gap:6px;margin-top:6px"><span class="row" style="gap:0">${stars(o.stars, 18)}</span><span class="t-label muted">${t('أفضل جولة', 'Best round')}</span></div>
        </div>
        <span style="width:56px;height:56px;border-radius:28px;display:grid;place-items:center;flex:none;background:var(--primary);color:var(--onPrimary)">${icoFill('play', 24)}</span>
      </div></div>`;
  register('SCR-GAM-00', {
    stage: 'g9', group: 'games', title: 'Games hub', variants: ['en', 'en-dark', 'fs2'],
    states: {
      default: () => frame(`
        <div class="t-body muted" style="margin-top:-4px">${t('في كل لعبة هنا، الرياضيات هي طريقة اللعب نفسها.', 'In every game here, the math is how you play.')}</div>
        <div class="card" style="margin-top:12px;padding:10px 14px;display:flex;gap:12px;align-items:center">
          <span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--primaryContainer);color:var(--onPrimaryContainer);flex:none">${ico('moon', 22)}</span>
          <div class="grow"><div class="t-label-l">${t('الوضع الهادئ لكل الألعاب', 'Calm mode for all games')}</div><div class="t-label muted">${t('بلا مؤقت، وحركة أقل', 'No timer, less motion')}</div></div><span class="switch"></span></div>
        <div class="section-title row between"><span>${t('لوحدتك: الأعداد والكسور', 'For your unit: numbers & fractions')}</span></div>
        ${gameCard({ title: G1_T, art: nlScene({ lo: 1, hi: 2, labels: [[1, '1'], [1.5, '1.5'], [2, '2']], car: 1.2, gate: { v: Math.sqrt(2), label: '√2 ≈ 1.41' }, H: 140, motion: true }),
          badge: t('جديدة', 'New'), stars: 2, sub: t('8 بوابات · نحو 4 دقائق', '8 gates · about 4 min'), skill: t('الترتيب والتقريب', 'Ordering & estimating') })}
        <div style="height:12px"></div>
        ${gameCard({ title: G2_T, art: balance({ L: items(2, 3), R: items(0, 7), H: 200 }).replace('<svg width="353" height="200" viewBox="0 0 353 200"', '<svg width="353" height="140" viewBox="0 50 353 140"'),
          stars: 1, sub: t('5 معادلات · من الصناديق إلى الرموز', '5 equations · boxes to symbols'), skill: t('حل المعادلات', 'Solving equations') })}
        <div class="section-title">${t('تُفتح لاحقًا', 'Unlocks later')}</div>
        <div class="card" style="padding:0">
          ${[['layers', t('سفينة الكسور', 'Fraction ship'), t('حين تصبح مهارة الكسور المتكافئة «مألوفة»', 'When equivalent fractions reach “familiar”')],
             ['swap', t('سلسلة الأعداد', 'Number chain'), t('بعد بحث المقارنة والترتيب', 'After the comparing topic')]].map(([i, n, s], k) => `<div class="row" style="gap:14px;min-height:64px;padding:8px 16px;${k ? 'border-top:1px solid var(--outlineVariant)' : ''}"><span style="width:40px;height:40px;border-radius:12px;display:grid;place-items:center;background:var(--surfaceContainerHigh);color:var(--onSurfaceVariant);flex:none">${ico(i, 22)}</span><div class="grow"><div class="t-label-l">${n}</div><div class="t-label muted">${s}</div></div><span style="color:var(--onSurfaceVariant)">${ico('lock', 20)}</span></div>`).join('')}
        </div>
        <div class="t-label muted row" style="gap:6px;margin:12px 0 8px;align-items:flex-start">${ico('info', 16)}<span>${t('نتائج الألعاب تُحسب تدريبًا: تقوّي تقدير مهارتك، ولا تمنح «الإتقان» وحدها.', 'Game results count as practice: they inform your skill estimate but never grant mastery alone.')}</span></div>`,
        { top: topbar({ title: t('الألعاب', 'Games') }) }),
    },
  });
})();
