/* EN.MATH · Level 3 · illustration library (soft clay 3D, one art school). See js/art.js for the engine.
   Rules: key light top-left, extrusion down-right in the material's deep tone, one soft highlight per form,
   a contact shadow under every grounded object, viewBox 0 0 120 120, no outlines, no emoji. */
(function () {
  const { P, f, shadow, hi } = EMA; const I = EMA.I;
  const vb = '0 0 120 120';
  const n = (v) => Math.round(v * 10) / 10;
  const c = (m, i) => P[m][i];
  const WH = '#fff', CR = P.cream[1], INK = P.ink[1];
  const MF = `font-family="'STIX Math','STIX Two Math','Cambria Math',serif"`;
  const IT = ' font-style="italic"';

  /* ── primitives ── */
  const R = (x, y, w, h, r, fl, ex = '') => `<rect x="${n(x)}" y="${n(y)}" width="${n(w)}" height="${n(h)}" rx="${r}" fill="${fl}"${ex}/>`;
  const C = (x, y, r, fl, ex = '') => `<circle cx="${n(x)}" cy="${n(y)}" r="${n(r)}" fill="${fl}"${ex}/>`;
  const E = (x, y, rx, ry, fl, ex = '') => `<ellipse cx="${n(x)}" cy="${n(y)}" rx="${n(rx)}" ry="${n(ry)}" fill="${fl}"${ex}/>`;
  const Pa = (d, fl, ex = '') => `<path d="${d}" fill="${fl}"${ex}/>`;
  const L = (d, s, w = 2, ex = '') => `<path d="${d}" fill="none" stroke="${s}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round"${ex}/>`;
  const Lb = (d, s, w = 2, ex = '') => `<path d="${d}" fill="none" stroke="${s}" stroke-width="${w}"${ex}/>`;
  const J = (s, w = 3) => ` stroke="${s}" stroke-width="${w}" stroke-linejoin="round"`;
  const T = (x, y, s, fl = INK, fs = 16, ex = '', a = 'middle') => `<text x="${n(x)}" y="${n(y)}" ${MF} font-size="${n(fs)}" fill="${fl}" text-anchor="${a}"${ex}>${s}</text>`;
  const G = (cls, b) => (cls ? `<g class="${cls}">${b}</g>` : b);
  const rot = (a, x, y, b) => `<g transform="rotate(${a} ${x} ${y})">${b}</g>`;
  const tr = (x, y, s, b) => `<g transform="translate(${x} ${y})${s !== 1 ? ` scale(${s})` : ''}">${b}</g>`;
  const off = (dx, dy) => ` transform="translate(${dx} ${dy})"`;
  const dash = (a) => ` stroke-dasharray="${a}"`;
  const op = (o) => ` opacity="${o}"`;
  const sh = (x = 60, rx = 40, y = 106, ry = 6, k = 1) => shadow(x, y, rx, ry, k);

  /* ── highlights (always top-left) ── */
  const hc = (x, y, w, h, o = 0.5) => { const r = n(h / 2); return hi(`M${n(x + r)} ${n(y)}h${n(w - h)}a${r} ${r} 0 0 1 0 ${n(h)}h${n(h - w)}a${r} ${r} 0 0 1 0 ${n(-h)}z`, o); };
  const he = (x, y, rx, ry, a = -35, o = 0.5) => { const t = (a * Math.PI) / 180, dx = rx * Math.cos(t), dy = rx * Math.sin(t); return hi(`M${n(x - dx)} ${n(y - dy)}A${n(rx)} ${n(ry)} ${a} 1 0 ${n(x + dx)} ${n(y + dy)}A${n(rx)} ${n(ry)} ${a} 1 0 ${n(x - dx)} ${n(y - dy)}z`, o); };

  /* ── geometry helpers ── */
  const rp = (pts, r = 4) => pts.map((p, i) => {
    const a = pts[(i + pts.length - 1) % pts.length], b = pts[(i + 1) % pts.length], rr = p[2] != null ? p[2] : r;
    const l1 = Math.hypot(a[0] - p[0], a[1] - p[1]), l2 = Math.hypot(b[0] - p[0], b[1] - p[1]);
    const k1 = Math.min(rr, l1 / 2) / l1, k2 = Math.min(rr, l2 / 2) / l2;
    return `${i ? 'L' : 'M'}${n(p[0] + (a[0] - p[0]) * k1)} ${n(p[1] + (a[1] - p[1]) * k1)}Q${n(p[0])} ${n(p[1])} ${n(p[0] + (b[0] - p[0]) * k2)} ${n(p[1] + (b[1] - p[1]) * k2)}`;
  }).join('') + 'Z';
  const starPts = (x, y, r1, r2, k = 5, a0 = -90) => Array.from({ length: k * 2 }, (_, i) => { const r = i % 2 ? r2 : r1, a = ((a0 + (i * 180) / k) * Math.PI) / 180; return [x + r * Math.cos(a), y + r * Math.sin(a)]; });
  const octP = (x, y, s, k = 0.29) => { const q = s * k; return [[x + q, y], [x + s - q, y], [x + s, y + q], [x + s, y + s - q], [x + s - q, y + s], [x + q, y + s], [x, y + s - q], [x, y + q]]; };

  /* ── clay forms ── */
  const ball = (x, y, r, m, o = 0.55) => C(x, y, r, f(m)) + he(x - r * 0.34, y - r * 0.42, r * 0.34, r * 0.19, -35, o);
  const slab = (x, y, w, h, m, d = 5, r = 8, k = 'd') => R(x + d * 0.7, y + d, w, h, r, c(m, 3)) + R(x, y, w, h, r, f(m, k));
  const card = (x, y, w, h, m = 'paper', r = 10) => slab(x, y, w, h, m, 5, r) + (m === 'paper' ? '' : hc(x + r, y + 3.5, w * 0.36, 3.4, 0.45));
  const ext = (d, m, dx = 4, dy = 5) => Pa(d, c(m, 3), off(dx, dy));
  const tileB = (x, y, s, m, inner, cls = '') => G(cls, slab(x, y, s, s, m, s * 0.15, n(s * 0.27)) + hc(x + s * 0.22, y + s * 0.1, s * 0.36, s * 0.1, 0.45) + inner);
  const tile = (x, y, s, m, txt, tc = WH, fs = s * 0.55, cls = 'fl', ex = '') => tileB(x, y, s, m, T(x + s / 2, y + s / 2 + fs * 0.34, txt, tc, fs, ex), cls);
  const frac = (x, y, a, b, col, fs) => T(x, y - fs * 0.24, a, col, fs) + R(x - fs * 0.5, y - fs * 0.08, fs, fs * 0.15, 1, col) + T(x, y + fs * 0.96, b, col, fs);
  const spk = (x, y, s, fl = P.saffron[1], cls = 'tw', k = 0.17) => { const q = s * k; return `<path${cls ? ` class="${cls}"` : ''} d="M${n(x)} ${n(y - s)}Q${n(x + q)} ${n(y - q)} ${n(x + s)} ${n(y)}Q${n(x + q)} ${n(y + q)} ${n(x)} ${n(y + s)}Q${n(x - q)} ${n(y + q)} ${n(x - s)} ${n(y)}Q${n(x - q)} ${n(y - q)} ${n(x)} ${n(y - s)}Z" fill="${fl}"/>`; };
  // 3/4 box: front x,y,w,h; depth goes up-right by dx,dy. Top light, front base, right side shade.
  const box = (x, y, w, h, dx, dy, m, j = 3) => {
    const t = c(m, 0), s = c(m, 2), b = c(m, 1);
    return Pa(`M${n(x + w)} ${n(y)}l${n(dx)} ${n(-dy)}v${n(h)}l${n(-dx)} ${n(dy)}z`, s, J(s, j)) + Pa(`M${n(x)} ${n(y)}h${n(w)}l${n(dx)} ${n(-dy)}h${n(-w)}z`, t, J(t, j)) + Pa(`M${n(x)} ${n(y)}h${n(w)}v${n(h)}h${n(-w)}z`, b, J(b, j));
  };
  const disc = (x, y, rx, ry, h, m) => Pa(`M${x - rx} ${y}v${h}a${rx} ${ry} 0 0 0 ${2 * rx} 0v${-h}z`, f(m, 'h')) + E(x, y, rx, ry, c(m, 0));
  const ah = (x, y, ux, uy, s, fl, ex = '') => { const l = Math.hypot(ux, uy), a = ux / l, b = uy / l, bx = x - a * s, by = y - b * s, w = s * 0.56; return Pa(`M${n(x)} ${n(y)}L${n(bx - b * w)} ${n(by + a * w)}L${n(bx + b * w)} ${n(by - a * w)}Z`, fl, J(fl, 2) + ex); };
  const crv = (d, m, w = 4) => L(d, c(m, 3), w, off(0.8, 1.4)) + L(d, c(m, 1), w);
  const arrow = (x1, y1, x2, y2, m, w = 4.5, hs = 9, deep = 1) => {
    const ux = x2 - x1, uy = y2 - y1, l = Math.hypot(ux, uy), tx = x2 + (ux / l) * hs * 0.8, ty = y2 + (uy / l) * hs * 0.8, d = `M${n(x1)} ${n(y1)}L${n(x2)} ${n(y2)}`;
    return (deep ? L(d, c(m, 3), w, off(0.8, 1.3)) + ah(tx, ty, ux, uy, hs, c(m, 3), off(0.8, 1.3)) : '') + L(d, c(m, 1), w) + ah(tx, ty, ux, uy, hs, c(m, 1));
  };
  const die = (x, y, s, m, fp, tp, pc) => {
    const dx = s * 0.37, dy = s * 0.26, r = s * 0.085;
    return box(x, y, s, s, dx, dy, m, 4) + hc(x + s * 0.12, y + s * 0.07, s * 0.36, s * 0.07, 0.4) + fp.map(([u, v]) => C(x + u * s, y + v * s, r, pc)).join('') + tp.map(([u, v]) => E(x + u * s + v * dx, y - v * dy, r, r * 0.62, pc)).join('');
  };
  const gem = (x, y, s, m) => {
    const gy = y - s * 0.2, ty = y - s * 0.62, by = y + s * 0.95, x0 = x - s, x4 = x + s, t1 = x - s * 0.5, t2 = x + s * 0.5, a = x - s * 0.3, b = x + s * 0.3;
    const F = (pts, col, ex = '') => Pa('M' + pts.map((p) => `${n(p[0])} ${n(p[1])}`).join('L') + 'Z', col, J(col, 2.4) + ex);
    return F([[x0, gy], [a, gy], [x, by]], c(m, 1)) + F([[a, gy], [b, gy], [x, by]], c(m, 2)) + F([[b, gy], [x4, gy], [x, by]], c(m, 3))
      + F([[x0, gy], [t1, ty], [a, gy]], c(m, 0)) + F([[b, gy], [t2, ty], [x4, gy]], c(m, 1)) + F([[t1, ty], [t2, ty], [b, gy], [a, gy]], c(m, 0))
      + Pa(`M${n(t1 + 2)} ${n(ty + 1.5)}H${n(t2 - 5)}L${n(x - s * 0.05)} ${n(gy - 2)}H${n(a + 2)}Z`, WH, op(0.42));
  };
  const gear = (x, y, ro, k, sw, fl, tf) => { const rm = ro - sw / 2, per = (2 * Math.PI * rm) / k; return C(x, y, ro - sw + 1.5, fl) + `<circle cx="${x}" cy="${y}" r="${n(rm)}" fill="none" stroke="${tf}" stroke-width="${sw}" stroke-linecap="round" stroke-dasharray="${n(per * 0.24)} ${n(per * 0.76)}"/>`; };
  const pie = (x, y, rx, ry, h, m1, m2) =>
    Pa(`M${x - rx} ${y}A${rx} ${ry} 0 0 0 ${x + rx} ${y}v${h}A${rx} ${ry} 0 0 1 ${x - rx} ${y + h}Z`, f(m1, 'h'))
    + Pa(`M${x} ${y}L${x + rx} ${y}A${rx} ${ry} 0 1 1 ${x} ${y - ry}Z`, f(m1)) + he(x - rx * 0.5, y - ry * 0.4, rx * 0.2, ry * 0.16, -12, 0.5)
    + G('fl', tr(8, -10, 1, Pa(`M${x} ${y}h${rx}v${h}h${-rx}z`, c(m2, 2)) + Pa(`M${x} ${y}L${x + rx} ${y}A${rx} ${ry} 0 0 0 ${x} ${y - ry}Z`, f(m2))));
  const mag = (x, y, r, m = 'indigo', hm = 'coral') =>
    rot(45, x, y, R(x + r * 0.86, y - r * 0.27, r * 1.25, r * 0.54, n(r * 0.27), f(hm, 'v')) + R(x + r * 0.78, y - r * 0.33, r * 0.34, r * 0.66, 3, f('brass', 'v')))
    + C(x + 2.5, y + 3.5, r, c(m, 3)) + C(x, y, r, f(m)) + C(x, y, r * 0.75, c(m, 3)) + C(x + 0.8, y + 1, r * 0.7, f('sky')) + he(x - r * 0.28, y - r * 0.3, r * 0.3, r * 0.13, -40, 0.75);

  /* ── card bodies, drawn in a local 0..84 box (placed with tr) ── */
  const ax0 = (col = P.slate[1], o = 1) => L('M8 68H76M16 76V8M72 65l4 3-4 3M13 12l3-4 3 4', col, 1.6, o < 1 ? op(o) : '');
  const fnB = () => card(0, 0, 84, 84) + ax0() + crv('M10 74C22 74 26 28 38 28S50 56 60 56S70 40 76 12', 'jade', 4) + ball(38, 28, 4.2, 'coral', 0.6);
  const limB = () => slab(0, 0, 84, 84, 'sky', 5, 10) + hc(10, 3.5, 30, 3.4, 0.45) + ax0(WH, 0.5)
    + L('M10 70C26 68 40 56 53 37.5', c('sky', 3), 4, off(0.8, 1.4)) + L('M10 70C26 68 40 56 53 37.5', CR, 4) + ah(55.5, 34, 13, -18.5, 8, CR)
    + L('M64 24C68 20 72 17 78 15', c('sky', 3), 4, off(0.8, 1.4)) + L('M64 24C68 20 72 17 78 15', CR, 4)
    + L('M59 34V66M18 29H53', CR, 1.4, dash('3 3') + op(0.75)) + C(59, 29, 4.6, c('sky', 1), ` stroke="${CR}" stroke-width="2.6"`);
  const derB = () => slab(0, 0, 84, 84, 'indigo', 5, 10) + hc(10, 3.5, 30, 3.4, 0.4) + ax0(WH, 0.4)
    + L('M10 76Q42 -12 74 76', c('indigo', 3), 4, off(0.8, 1.4)) + L('M10 76Q42 -12 74 76', CR, 4)
    + crv('M8.8 62.4L49.6 17.6', 'saffron', 4.5) + ball(29.2, 39, 5.2, 'coral', 0.6);
  const intB = (bars) => card(0, 0, 84, 84) + ax0()
    + (bars ? R(24, 40, 9.4, 30, 2, f('jade', 'v')) + R(34.4, 40.6, 9.4, 29.4, 2, f('jade', 'v')) + R(44.8, 40.4, 9.4, 29.6, 2, f('jade', 'v')) + R(55.2, 35.5, 9.4, 34.5, 2, f('jade', 'v'))
      : Pa('M24 68V40C30 38 52 44 62 30V68Z', f('jade', 'v'), op(0.92)))
    + L('M8 60C14 50 18 42 24 40C30 38 52 44 62 30C68 22 72 16 78 12', c('indigo', 2), 3.2);
  const cpxB = () => card(0, 0, 84, 84) + ax0()
    + L('M58 26A56.6 56.6 0 0 1 74.6 66', P.slate[1], 1.5, dash('3 3.5')) + L('M58 30V66', P.slate[0], 1.3, dash('3 3'))
    + crv('M16 68L54.5 29.5', 'indigo', 3.6) + L('M30 68A14 14 0 0 0 25.9 58.1', c('saffron', 1), 2.8)
    + ball(58, 26, 5.6, 'coral', 0.6) + T(68, 22, 'z', c('indigo', 2), 13, IT);
  const circB = () => C(47.5, 49, 40, c('plum', 3)) + C(44, 44, 40, f('plum')) + he(27, 20, 9, 4.2, -40, 0.5)
    + C(44, 44, 30, 'none', ` stroke="${CR}" stroke-width="2"` + op(0.5))
    + L('M16.8 56.7L38.8 14.5L71.2 56.7', CR, 2.4) + L('M16.8 56.7L44 44L71.2 56.7', CR, 1.5, dash('3 3') + op(0.7))
    + L('M34.6 22.5A9 9 0 0 0 44.3 21.6', c('saffron', 0), 2.6) + C(44, 44, 2.4, CR)
    + ball(38.8, 14.5, 4, 'saffron', 0.6) + ball(16.8, 56.7, 4, 'saffron', 0.6) + ball(71.2, 56.7, 4, 'saffron', 0.6);
  const trB = () => { const t = rp([[0, 72], [88, 72], [88, 0]], 6); return ext(t, 'jade') + Pa(t, f('jade', 'd')) + he(46, 36, 12, 2.2, -39.3, 0.45) + L('M77 70V61H86', CR, 2.4) + L('M26 71A26 26 0 0 0 20.1 55.5', CR, 2.8) + T(37, 66, 'θ', CR, 14, IT); };
  const cal = () => card(18, 24, 82, 78) + Pa('M18 46V34a10 10 0 0 1 10-10h62a10 10 0 0 1 10 10v12Z', f('coral', 'd')) + hc(30, 27, 26, 3, 0.45)
    + R(35, 14, 7, 18, 3.5, f('slate', 'h')) + R(76, 14, 7, 18, 3.5, f('slate', 'h'))
    + L('M32 60h56.5M32 74h56.5M32 88h56.5', P.paper[2], 8, dash('0 14')) + ball(74, 74, 7, 'jade', 0.4) + L('M70.6 74l2.6 2.6 4.6-5', WH, 2.2);
  const UC = (body, tl) => sh(50, 38, 106, 5) + tr(8, 24, 0.9, body) + tl;
  const U = (ar, en, draw) => ({ vb, ar, en, tags: ['units'], draw });

  /* ───────────────────────── objects ───────────────────────── */
  I.book = { vb, ar: 'كتاب', en: 'Book', tags: ['objects'], draw: () => {
    const x = 28, y = 26, w = 54, h = 76, dx = 11, dy = 8;
    return sh(64, 40, 104) + R(x + dx, y - dy, w, h, 7, c('jade', 3))
      + Pa(`M${x + 3} ${y + 2}L${x + dx + 2} ${y - dy + 3}H${x + w + dx - 3}V${y + h - dy - 3}L${x + w - 2} ${y + h - 2}Z`, f('cream', 'd'), J(CR, 2))
      + L(`M${x + w + 3.5} ${y + 3}V${y + h - 6}M${x + w + 7} ${y}V${y + h - 9}`, P.cream[2], 1.2)
      + Pa(`M${x + 34} ${y}V${y - dy - 9}l3.5 3 3.5-3V${y}z`, f('coral', 'v'))
      + R(x, y, w, h, 7, f('jade', 'd')) + L(`M${x + 11} ${y + 3}V${y + h - 3}`, c('jade', 3), 1.6, op(0.35))
      + R(x + 21, y + 16, 26, 20, 6, CR) + T(x + 34, y + 31, 'π', c('jade', 3), 17)
      + hc(x + 15, y + 5, 22, 3.6, 0.45) + spk(102, 22, 6);
  } };

  const bk = (x, y, w, h, dx, dy, m) => {
    const s = c(m, 2), t = c(m, 0);
    return Pa(`M${x + w} ${y}l${dx} ${-dy}v${h}l${-dx} ${dy}z`, s, J(s)) + Pa(`M${x + w + 1} ${y + 3}l${dx - 2} ${-(dy - 1.5)}v${h - 6}l${-(dx - 2)} ${dy - 1.5}z`, CR)
      + L(`M${x + w + 2} ${y + h / 2}l${dx - 4} ${-(dy - 3)}`, P.cream[2], 1) + Pa(`M${x} ${y}h${w}l${dx} ${-dy}h${-w}z`, t, J(t)) + R(x, y, w, h, 4, f(m, 'v'))
      + R(x + 8, y + 2, 3.5, h - 4, 1.75, c(m, 0), op(0.6)) + R(x + w - 14, y + 2, 3.5, h - 4, 1.75, c(m, 0), op(0.6));
  };
  I.books = { vb, ar: 'كومة كتب', en: 'Stack of books', tags: ['objects'], draw: () =>
    sh(62, 46, 104) + bk(18, 84, 72, 18, 14, 10, 'indigo') + bk(26, 66, 62, 18, 14, 10, 'coral') + bk(20, 48, 68, 18, 14, 10, 'jade') + hc(38, 41, 28, 3, 0.5) + spk(100, 22, 6) };

  I.pencil = { vb, ar: 'قلم رصاص', en: 'Pencil', tags: ['objects'], draw: () =>
    sh(60, 34, 104, 5) + G('fl', rot(-38, 60, 60,
      R(14, 53, 14, 14, 5, f('rose', 'v'))
      + R(28, 53, 58, 4.7, 0, c('saffron', 0)) + R(28, 57.6, 58, 4.8, 0, c('saffron', 1)) + R(28, 62.3, 58, 4.7, 0, c('saffron', 2))
      + Pa('M86 53L100.6 58.6Q103 60 100.6 61.4L86 67Z', f('camel', 'v')) + Pa('M95.5 57.2L100.6 58.6Q103 60 100.6 61.4L95.5 62.8Z', c('ink', 1))
      + R(24, 52, 11, 16, 3, f('slate', 'v')) + L('M28 53v14M31.5 53v14', c('slate', 2), 1) + hc(40, 54, 34, 2.2, 0.55)))
    + spk(104, 22, 5) };

  I.notebook = { vb, ar: 'دفتر', en: 'Notebook', tags: ['objects'], draw: () => {
    const x = 28, y = 14, w = 66, h = 88; let rings = '';
    for (let i = 0; i < 7; i++) rings += R(x - 5, y + 10 + i * 11.6, 17, 4.6, 2.3, f('slate', 'v'));
    let ln = ''; for (let i = 0; i < 5; i++) ln += `M${x + 20} ${y + 24 + i * 12}H${x + w - 12}`;
    return sh(64, 40, 106) + R(x + 4.5, y + 6, w, h, 10, c('indigo', 3)) + R(x, y, w, h, 10, f('indigo', 'd'))
      + R(x + 10, y + 6, w - 16, h - 12, 5, f('paper', 'd')) + L(ln, P.sky[0], 1.5) + rings
      + L('M50 58l8 8 17-21', c('jade', 3), 7, off(1, 1.6)) + L('M50 58l8 8 17-21', c('jade', 1), 7) + spk(104, 16, 6);
  } };

  I.calculator = { vb, ar: 'آلة حاسبة', en: 'Calculator', tags: ['objects'], draw: () => {
    const rows = 'M42 49h24.5M42 62h24.5M42 75h24.5M42 88h24.5', ops = 'M80 49v26.5', d1 = dash('0.5 11.5'), d2 = dash('0.5 12.5');
    return sh(62, 36, 106) + R(34, 18, 60, 88, 12, c('indigo', 3)) + R(30, 12, 60, 88, 12, f('indigo', 'd')) + hc(42, 14.6, 24, 3, 0.45)
      + R(37, 20, 46, 20, 6, c('indigo', 3)) + R(38, 21, 44, 18, 5, f('mint', 'd')) + T(78, 35, '3.14', INK, 12, '', 'end')
      + L(rows, P.cream[3], 9, d1 + off(0.8, 1.6)) + L(rows, CR, 9, d1)
      + L(ops, c('saffron', 3), 9, d2 + off(0.8, 1.6)) + L(ops, c('saffron', 1), 9, d2)
      + C(80.8, 89.6, 4.75, c('coral', 3)) + C(80, 88, 4.75, c('coral', 1));
  } };

  I.geoset = { vb, ar: 'أدوات هندسية', en: 'Geometry set', tags: ['objects'], draw: () => {
    const sq = rp([[16, 96], [16, 22], [76, 96]], 6) + rp([[27, 86], [27, 51], [55, 86]], 3), lg = 'M84 26L68 90', rg = 'M84 26L100 88';
    return sh(60, 46, 106) + Pa(sq, c('sky', 3), off(4, 5) + ' fill-rule="evenodd"') + Pa(sq, f('sky', 'd'), ' fill-rule="evenodd"') + he(21, 42, 7, 2.2, -78, 0.5)
      + L(lg, c('slate', 3), 5, off(0.8, 1.2)) + L(rg, c('slate', 3), 5, off(0.8, 1.2)) + L(lg, c('slate', 1), 5) + L(rg, c('slate', 1), 5)
      + L('M68 90l-1.4 6', c('saffron', 2), 3.4) + R(79, 9, 10, 14, 4, f('brass', 'v')) + ball(84, 26, 5.5, 'brass')
      + rot(-16, 60, 82, R(17, 77, 92, 16, 4, c('saffron', 3)) + R(14, 74, 92, 16, 4, f('saffron', 'v')) + Lb('M20 76.5h80', c('saffron', 3), 5, dash('1.2 4.8')) + Lb('M20 78.5h80', c('saffron', 3), 9, dash('1.2 22.8')) + hc(24, 85, 40, 2.4, 0.45));
  } };

  I.lightbulb = { vb, ar: 'مصباح الفكرة', en: 'Idea bulb', tags: ['objects', 'hint'], draw: () =>
    sh(60, 24, 106, 5) + C(60, 46, 46, 'url(#a-gold-glow)', op(0.55))
    + G('tw', L('M60 4v6M25 17l4.5 4.5M95 17l-4.5 4.5M12 48h6M102 48h6', c('saffron', 1), 3.6))
    + Pa('M47 80C47 70 32 64 32 46A28 28 0 0 1 88 46C88 64 73 70 73 80Z', f('saffron'))
    + L('M53 79V67l3.5-8 3.5 8 3.5-8 3.5 8V79', c('saffron', 3), 2.2, op(0.45)) + he(45, 33, 9, 5, -45, 0.6)
    + R(46, 79, 28, 7.5, 3.75, f('slate', 'v')) + R(47, 86, 26, 7.5, 3.75, f('slate', 'v'))
    + Pa('M52 93.5h16l-2.6 6.4a4 4 0 0 1-3.7 2.6h-3.4a4 4 0 0 1-3.7-2.6z', c('slate', 3)) };

  I.magnifier = { vb, ar: 'عدسة مكبّرة', en: 'Magnifier', tags: ['objects'], draw: () => sh(64, 38, 106) + mag(50, 48, 30) + spk(98, 18, 6) };

  I.backpack = { vb, ar: 'حقيبة مدرسية', en: 'Backpack', tags: ['objects'], draw: () => {
    const b = 'M28 48Q28 24 60 24Q92 24 92 48V94Q92 104 82 104H38Q28 104 28 94Z';
    return sh(62, 40, 106) + L('M48 28Q48 12 60 12Q72 12 72 28', c('indigo', 2), 5)
      + R(22, 52, 10, 44, 5, c('indigo', 3)) + R(88, 52, 10, 44, 5, c('indigo', 3)) + ext(b, 'indigo', 3.5, 3) + Pa(b, f('indigo'))
      + L('M36 46Q60 36 84 46', c('indigo', 3), 2, op(0.45)) + he(42, 34, 9, 4, -25, 0.5)
      + R(37.5, 66.5, 48, 34, 11, c('saffron', 3)) + R(36, 64, 48, 34, 11, f('saffron', 'd')) + L('M43 73H77', c('saffron', 3), 2, op(0.5))
      + R(64, 71, 5, 10, 2.5, f('brass', 'v')) + ball(60, 87, 6.5, 'jade', 0.4) + T(60, 90, 'π', WH, 9);
  } };

  /* ───────────────────────── maths ───────────────────────── */
  I.solids = { vb, ar: 'مجسّمات', en: 'Solids', tags: ['maths'], draw: () =>
    sh(60, 48, 104) + shadow(55, 104, 17, 3.2)
    + box(18, 52, 36, 36, 14, 10, 'indigo') + hc(22, 55.5, 16, 3, 0.4)
    + Pa('M69 84L84.4 24.5Q86 19 87.6 24.5L103 84A17 5.5 0 0 1 69 84Z', f('saffron', 'h'))
    + ball(54, 88, 16, 'coral') + spk(22, 26, 6) };

  const sqrtTile = (x, y, s) => tileB(x, y, s, 'saffron', L(`M${n(x + s * 0.18)} ${n(y + s * 0.56)}l${n(s * 0.1)}-${n(s * 0.05)} ${n(s * 0.12)} ${n(s * 0.24)} ${n(s * 0.16)}-${n(s * 0.5)}h${n(s * 0.26)}`, INK, n(s * 0.08)), 'fl');
  I.symbols = { vb, ar: 'رموز رياضية', en: 'Maths symbols', tags: ['maths'], draw: () =>
    sh(60, 46, 106, 5) + tile(16, 16, 36, 'jade', 'π', WH, 22, '') + sqrtTile(68, 12, 34)
    + tile(14, 62, 36, 'coral', 'Σ', WH, 21, '') + tile(66, 60, 36, 'indigo', 'x²', WH, 19, 'fl2', IT) };

  I.algebra = { vb, ar: 'جبر', en: 'Algebra', tags: ['maths'], draw: () =>
    sh(60, 32, 106, 5) + L('M24 36L12 64M24 36L36 64M96 36L84 64M96 36L108 64', c('slate', 1), 1.4)
    + slab(40, 94, 40, 9, 'slate', 3, 4.5) + R(56, 36, 8, 60, 4, f('slate', 'h'))
    + R(16, 31, 88, 7, 3.5, f('brass', 'v')) + ball(60, 34, 6.5, 'brass')
    + Pa('M10 64h28a14 8 0 0 1-28 0z', f('brass', 'v')) + E(24, 64, 14, 2.4, c('brass', 0))
    + Pa('M82 64h28a14 8 0 0 1-28 0z', f('brass', 'v')) + E(96, 64, 14, 2.4, c('brass', 0))
    + tile(14, 41, 20, 'jade', 'x', WH, 14, '', IT) + tile(87, 44, 18, 'coral', '3', WH, 11, '') + spk(60, 14, 5) };

  I.geometry = { vb, ar: 'هندسة', en: 'Geometry', tags: ['maths'], draw: () => {
    const t = rp([[16, 96], [102, 96], [72, 20]], 6), pr = 'M14 98A28 28 0 0 1 70 98Q70 101 67 101H17Q14 101 14 98Z';
    return sh(60, 46, 106) + ext(t, 'indigo') + Pa(t, f('indigo', 'd')) + he(62, 38, 8, 2.2, -66, 0.45)
      + L('M62.5 32.9A16 16 0 0 0 77.9 34.9', CR, 2.6) + L('M88 94A14 14 0 0 1 96.9 82', CR, 2.6)
      + ext(pr, 'saffron', 3, 4) + Pa(pr, f('saffron', 'd')) + Lb('M19 98A23 23 0 0 1 65 98', c('saffron', 3), 4.5, dash('1 4.4')) + C(42, 97, 3, c('saffron', 3)) + he(28, 80, 6, 2.2, -45, 0.5)
      + spk(28, 26, 5);
  } };

  I.fractions = { vb, ar: 'كسور', en: 'Fractions', tags: ['maths'], draw: () =>
    sh(56, 42, 104) + pie(56, 72, 38, 22, 10, 'saffron', 'coral') + tileB(12, 12, 30, 'jade', frac(27, 26, '1', '4', WH, 12), 'fl2') };

  I.function = { vb, ar: 'التابع', en: 'Function', tags: ['maths'], draw: () => sh(62, 42, 106) + tr(16, 16, 1, fnB()) + T(64, 38, 'f', c('indigo', 1), 15, IT) + spk(106, 16, 5) };
  I.limit = { vb, ar: 'النهاية', en: 'Limit', tags: ['maths'], draw: () => sh(62, 42, 106) + tr(16, 16, 1, limB()) + spk(106, 16, 5) };
  I.derivative = { vb, ar: 'الاشتقاق', en: 'Derivative', tags: ['maths'], draw: () => sh(62, 42, 106) + tr(16, 16, 1, derB()) + spk(106, 16, 5) };
  I.integral = { vb, ar: 'التكامل', en: 'Integral', tags: ['maths'], draw: () => sh(58, 42, 106) + tr(12, 20, 1, intB(false)) + tile(74, 6, 32, 'saffron', '∫', INK, 22, 'fl') };

  I.sequence = { vb, ar: 'المتتالية', en: 'Sequence', tags: ['maths'], draw: () => {
    let fr = '', tp = '', sd = '', dots = '', pl = '';
    for (let i = 0; i < 5; i++) {
      const x = 18 + i * 17, y = 84 - i * 11, h = 100 - y;
      sd += `M${x + 12} ${y}l6-4v${h}l-6 4z`; tp += `M${x} ${y}h12l6-4h-12z`; fr += `M${x} ${y}h12v${h}h-12z`;
      dots += ball(x + 9, y - 13, 5, 'saffron', 0.5); pl += `${i ? 'L' : 'M'}${x + 9} ${y - 13}`;
    }
    return sh(62, 46, 104, 5) + Pa(sd, c('indigo', 2), J(c('indigo', 2))) + Pa(tp, c('indigo', 0), J(c('indigo', 0))) + Pa(fr, c('indigo', 1), J(c('indigo', 1)))
      + G('fl', L(pl, c('saffron', 1), 1.6, dash('2 3.5')) + dots) + spk(22, 30, 5);
  } };

  I.vector3d = { vb, ar: 'شعاع في الفراغ', en: 'Vector in space', tags: ['maths'], draw: () =>
    sh(58, 44, 104, 5) + L('M81.2 35V84.6M36.2 84.6H81.2L89 78', P.slate[1], 1.5, dash('3 3.5'))
    + arrow(44, 78, 44, 26, 'indigo') + arrow(44, 78, 98, 78, 'jade') + arrow(44, 78, 22, 96, 'coral')
    + arrow(44, 78, 75.5, 41.3, 'saffron', 6, 11) + ball(44, 78, 5.5, 'slate') };

  I.complex = { vb, ar: 'الأعداد العقدية', en: 'Complex numbers', tags: ['maths'], draw: () => sh(62, 42, 106) + tr(16, 16, 1, cpxB()) + spk(106, 16, 5) };

  I.probability = { vb, ar: 'الاحتمال', en: 'Probability', tags: ['maths'], draw: () =>
    sh(70, 36, 104) + shadow(42, 76, 24, 4, 0.6)
    + die(16, 38, 36, 'indigo', [[0.25, 0.25], [0.5, 0.5], [0.75, 0.75]], [[0.5, 0.5]], CR)
    + die(52, 62, 36, 'coral', [[0.27, 0.27], [0.73, 0.27], [0.27, 0.73], [0.73, 0.73]], [[0.3, 0.3], [0.7, 0.7]], CR) + spk(102, 22, 5) };

  I.trig = { vb, ar: 'حساب المثلثات', en: 'Trigonometry', tags: ['maths'], draw: () => sh(60, 46, 106) + tr(14, 26, 1, trB()) + spk(32, 34, 6) };
  I.circle = { vb, ar: 'الدائرة', en: 'Circle', tags: ['maths'], draw: () => sh(64, 36, 106) + tr(16, 14, 1, circB()) + spk(104, 18, 5) };

  /* ───────────────────────── rewards ───────────────────────── */
  I.trophy = { vb, ar: 'كأس', en: 'Trophy', tags: ['rewards'], draw: () => {
    const hl = 'M36 30C18 28 18 54 40 56', hr = 'M84 30C102 28 102 54 80 56';
    return sh(60, 36, 106) + L(hl, c('brass', 3), 6, off(1, 1.5)) + L(hl, c('brass', 1), 6) + L(hr, c('brass', 3), 6, off(1, 1.5)) + L(hr, c('brass', 2), 6)
      + R(55, 64, 10, 20, 3, f('brass', 'h'))
      + Pa('M34 24H86V42C86 60 74 70 60 70C46 70 34 60 34 42Z', f('brass')) + E(60, 24, 26, 6, c('brass', 0)) + E(60, 25, 22, 4.2, c('brass', 2))
      + Pa(rp(starPts(60, 46, 10, 4.4), 1.4), WH, op(0.75)) + he(43, 36, 7, 3, -65, 0.55)
      + slab(36, 82, 48, 8, 'brass', 3, 4) + slab(30, 89, 60, 13, 'indigo', 4, 5) + R(48, 93, 24, 5, 2.5, c('brass', 0))
      + spk(100, 16, 6) + spk(20, 18, 3.5, c('saffron', 1), '');
  } };

  I.medal = { vb, ar: 'وسام', en: 'Medal', tags: ['rewards'], draw: () => {
    const st = rp(starPts(60, 73, 11, 4.8), 1.4);
    return sh(62, 28, 106, 5) + Pa(rp([[70, 10], [90, 10], [72, 58], [52, 58]], 3), f('indigo', 'd')) + Pa(rp([[30, 10], [50, 10], [68, 58], [48, 58]], 3), f('coral', 'd'))
      + C(63, 75.5, 27, c('brass', 3)) + C(60, 72, 27, f('brass')) + C(60, 72, 19.5, c('brass', 2)) + C(60.6, 72.8, 18, f('saffron'))
      + Pa(st, c('saffron', 3), off(1, 1.4)) + Pa(st, c('saffron', 0)) + he(47, 59, 7, 3.6, -40, 0.6) + spk(96, 34, 5);
  } };

  I.gem = { vb, ar: 'جوهرة', en: 'Gem', tags: ['rewards'], draw: () => sh(60, 30, 106, 5) + gem(60, 62, 40, 'rose') + spk(98, 24, 6) + spk(18, 32, 3.5, c('saffron', 1), '') };
  I.gems = { vb, ar: 'جواهر', en: 'Gems', tags: ['rewards'], draw: () =>
    sh(60, 46, 106) + rot(-12, 38, 80, gem(38, 80, 21, 'rose')) + rot(10, 82, 80, gem(82, 80, 21, 'rose')) + gem(60, 54, 23, 'rose') };

  I.star = { vb, ar: 'نجمة', en: 'Star', tags: ['rewards'], draw: () => {
    const st = rp(starPts(60, 60, 46, 22), 7);
    return sh(62, 34, 106, 5) + ext(st, 'saffron', 3.5, 5) + Pa(st, f('saffron')) + Pa(rp(starPts(60, 60, 26, 12.5), 5), c('saffron', 0), op(0.3))
      + he(45, 42, 8, 4, -30, 0.55) + spk(102, 18, 6) + spk(16, 26, 3.5, c('saffron', 1), '');
  } };

  I.badge = { vb, ar: 'شارة المستوى', en: 'Level badge', tags: ['rewards'], draw: () => {
    const o = rp(octP(18, 12, 84), 6), sq = R(41, 35, 38, 38, 4, c('saffron', 3)) + rot(45, 60, 54, R(41, 35, 38, 38, 4, c('saffron', 3)));
    return sh(62, 36, 106) + ext(o, 'jade') + Pa(o, f('jade', 'd')) + he(36, 23, 10, 3.6, -18, 0.45)
      + `<g${off(1.2, 1.8)}>${sq}</g>` + R(41, 35, 38, 38, 4, c('saffron', 1)) + rot(45, 60, 54, R(41, 35, 38, 38, 4, c('saffron', 1))) + he(48, 36, 6, 2.4, -30, 0.5)
      + ball(60, 54, 12, 'cream', 0.4) + T(60, 59.5, '7', c('jade', 3), 15) + spk(102, 16, 5);
  } };

  I.flame = { vb, ar: 'شعلة المواظبة', en: 'Streak flame', tags: ['rewards'], draw: () =>
    sh(60, 28, 106, 5)
    + Pa('M58 12Q61 9 63 13C67 30 88 40 88 66C88 88 76 104 59 104C42 104 32 92 32 74C32 60 40 50 46 42C47.5 52 52 56 56 52C60 44 54 26 58 12Z', f('coral'))
    + he(40, 72, 9, 3.2, -72, 0.45)
    + G('fl', Pa('M61 48C68 60 76 70 76 84C76 96 69 102 60 102C51 102 44 96 44 85C44 72 55 64 61 48Z', f('saffron')) + Pa('M60 72C64 80 68 84 68 91C68 97 64 100 60 100C56 100 52 97 52 91C52 85 57 80 60 72Z', c('saffron', 0)))
    + spk(94, 28, 5) };

  I.crown = { vb, ar: 'تاج', en: 'Crown', tags: ['rewards'], draw: () => {
    const cr = rp([[24, 92], [18, 40], [40, 62], [60, 26], [80, 62], [102, 40], [96, 92]], 5);
    return sh(60, 42, 106) + ext(cr, 'brass', 3.5, 4.5) + Pa(cr, f('brass')) + he(32, 58, 6, 2.6, -60, 0.5)
      + R(24.5, 80.5, 76, 18, 7, c('brass', 3)) + R(22, 77, 76, 18, 7, f('brass', 'v')) + hc(30, 79.5, 28, 2.6, 0.45)
      + ball(18, 37, 5.5, 'brass') + ball(60, 22, 6, 'brass') + ball(102, 37, 5.5, 'brass')
      + ball(60, 86, 5.5, 'coral') + ball(38, 86, 4, 'jade') + ball(82, 86, 4, 'jade') + spk(96, 14, 5);
  } };

  I.gift = { vb, ar: 'هدية', en: 'Gift', tags: ['rewards'], draw: () =>
    sh(62, 44, 104) + box(22, 58, 58, 44, 16, 10, 'coral')
    + R(47, 58, 8, 44, 0, c('saffron', 1)) + Pa('M86.7 53.8L89.3 52.2V96.2L86.7 97.8Z', c('saffron', 2))
    + box(18, 46, 66, 13, 17, 11, 'coral') + R(47, 46, 8, 13, 0, c('saffron', 1)) + Pa('M91.1 41.4L93.9 39.6V52.6L91.1 54.4Z', c('saffron', 2))
    + Pa('M47 46h8l17-11h-8z', c('saffron', 0)) + Pa('M25.1 41.4H91.1L93.9 39.6H27.9Z', c('saffron', 0)) + hc(26, 62, 16, 3, 0.4)
    + Pa('M60 40C42 15 25 27 39 40C45 45 54 43 60 40Z', f('saffron')) + Pa('M60 40C78 15 95 27 81 40C75 45 66 43 60 40Z', f('saffron')) + ball(60, 40, 6, 'saffron')
    + spk(102, 18, 6) };

  I.confetti = { vb, ar: 'احتفال', en: 'Confetti', tags: ['rewards'], draw: () =>
    sh(34, 22, 106, 4)
    + tr(-34, -18, 1.2, rot(38, 60, 80, Pa('M46 56L57.6 97Q60 102 62.4 97L74 56Z', f('indigo', 'd')) + Pa('M49.8 68H70.2L68.1 75H51.9Z', c('saffron', 1)) + Pa('M54.3 82H65.7L64 88H56Z', c('saffron', 1)) + E(60, 56, 14, 5, c('indigo', 3))))
    + G('fl', rot(30, 74, 22, R(68, 19, 12, 6, 3, c('coral', 1))) + C(92, 34, 4.5, f('sky')) + rot(-25, 98, 60, R(92, 57, 12, 6, 3, c('jade', 1)))
      + L('M62 30q3.5-6 7 0t7 0', c('rose', 1), 3) + C(50, 18, 3.6, c('saffron', 1)) + Pa(rp([[84, 6], [94, 12], [83, 17]], 1.5), c('saffron', 1))
      + C(108, 40, 3.2, c('rose', 1)) + rot(60, 80, 46, R(76, 43, 9, 4.5, 2.2, c('saffron', 1))) + C(36, 34, 3, c('jade', 1)) + C(104, 78, 3, c('indigo', 1)))
    + spk(22, 22, 5) };

  /* ───────────────────────── study ───────────────────────── */
  I.exam = { vb, ar: 'ورقة امتحان', en: 'Exam paper', tags: ['study'], draw: () => {
    let rows = ''; [42, 57, 72].forEach((y) => { rows += L(`M30 ${y}l3.5 3.5 7-8`, c('jade', 1), 3.2) + R(46, y - 2, 28, 4, 2, P.paper[2]); });
    return sh(58, 42, 106) + rot(-5, 52, 58, card(20, 14, 64, 86) + R(30, 24, 34, 7, 3.5, f('indigo', 'v')) + rows + R(30, 86, 22, 4, 2, P.paper[2]) + ball(72, 27.5, 6, 'coral', 0.5))
      + rot(-40, 84, 66, Pa(rp([[51, 61], [38, 66], [51, 71]], 1.5), f('slate', 'v')) + C(38.8, 66, 1.4, INK) + R(50, 61, 46, 10, 5, f('coral', 'v')) + R(90, 61, 14, 10, 4, c('coral', 2)) + R(86, 58, 16, 3, 1.5, f('brass', 'v')) + hc(56, 62.4, 24, 2, 0.5))
      + spk(100, 18, 5);
  } };

  I.quiz = { vb, ar: 'اختبار قصير', en: 'Quiz', tags: ['study'], draw: () => {
    const opt = (y, sel, l) => R(28, y, 60, 14, 7, sel ? c('jade', 0) : P.paper[2]) + C(36, y + 7, 5.2, sel ? c('jade', 2) : P.slate[1]) + T(36, y + 10.2, l, WH, 8.5)
      + R(46, y + 5, sel ? 24 : 30, 4, 2, sel ? c('jade', 2) : P.slate[0]) + (sel ? L(`M76 ${y + 7}l2.6 2.6 5-5.4`, c('jade', 3), 2.2) : '');
    return sh(60, 40, 106) + card(18, 12, 80, 90) + R(28, 22, 60, 14, 7, f('indigo', 'v')) + T(36, 33, '?', WH, 12) + R(44, 27, 34, 4, 2, WH, op(0.55))
      + opt(44, 1, 'A') + opt(62, 0, 'B') + opt(80, 0, 'C') + spk(104, 14, 6);
  } };

  I.calendar = { vb, ar: 'تقويم', en: 'Calendar', tags: ['study'], draw: () => sh(62, 42, 106) + cal() + spk(104, 16, 5) };

  I.plan = { vb, ar: 'خطة الدراسة', en: 'Study plan', tags: ['study'], draw: () => {
    const row = (y, done) => (done ? R(52, y, 11, 11, 3.5, f('jade', 'd')) + L(`M54.8 ${y + 5.6}l2.2 2.2 4-4.4`, WH, 1.9) : R(52, y, 11, 11, 3.5, P.paper[2])) + R(68, y + 3.5, done ? 22 : 26, 4, 2, done ? P.slate[0] : P.paper[2]);
    return sh(66, 40, 106) + tr(2, 4, 0.6, cal()) + card(44, 34, 58, 66) + row(46, 1) + row(62, 1) + row(78, 0) + spk(106, 24, 5);
  } };

  I.hourglass = { vb, ar: 'ساعة رملية', en: 'Hourglass', tags: ['study', 'focus'], draw: () =>
    sh(60, 34, 104) + disc(60, 88, 32, 6.5, 7, 'brass')
    + Pa('M38 22C38 44 55 50 55 56C55 62 38 68 38 88H82C82 68 65 62 65 56C65 50 82 44 82 22Z', c('sky', 0), op(0.6))
    + Pa('M42.5 36C45 46 55 50 57.2 54H62.8C65 50 75 46 77.5 36Z', f('saffron', 'v')) + E(60, 36, 17.5, 3.2, c('saffron', 0))
    + L('M60 55V80', c('saffron', 1), 1.6) + Pa('M40 87.5C42 77 52 72 60 70C68 72 78 77 80 87.5Z', f('saffron'))
    + R(43, 26, 3.2, 16, 1.6, WH, op(0.7))
    + R(29, 20, 5, 70, 2.5, f('brass', 'h')) + R(86, 20, 5, 70, 2.5, f('brass', 'h')) + disc(60, 14, 32, 6.5, 7, 'brass') + spk(104, 34, 5) };

  I.timer = { vb, ar: 'مؤقّت', en: 'Timer', tags: ['study'], draw: () =>
    sh(60, 34, 106) + R(53, 8, 14, 7, 3.5, f('slate', 'v')) + R(56.5, 13, 7, 16, 2, c('slate', 2)) + rot(45, 86.2, 37.8, R(82.2, 31.3, 8, 7, 3, f('slate', 'v')))
    + C(63.5, 68, 37, c('coral', 3)) + C(60, 64, 37, f('coral')) + he(40, 42, 8, 4, -45, 0.5)
    + C(60, 64, 29, c('coral', 3)) + C(60.6, 64.8, 27.5, f('paper'))
    + C(60, 64, 23, 'none', ` stroke="${P.slate[0]}" stroke-width="3"` + dash('1.4 10.64'))
    + Pa('M60 64V45A19 19 0 0 1 76.5 73.5Z', c('jade', 0), op(0.6)) + L('M60 64L77.3 74', c('indigo', 2), 3) + C(60, 64, 3.6, c('indigo', 2)) };

  I.target = { vb, ar: 'هدف', en: 'Target', tags: ['study'], draw: () =>
    sh(62, 34, 106) + C(64, 63, 40, c('coral', 3)) + C(60, 58, 40, f('coral')) + C(60, 58, 31, f('cream')) + C(60, 58, 22, f('coral')) + C(60, 58, 13, f('cream')) + C(60, 58, 6, c('coral', 1))
    + he(37, 36, 9, 4.5, -45, 0.5)
    + rot(-45, 60, 58, R(61, 58.5, 46, 3.6, 1.8, c('brass', 3)) + R(60, 56.5, 46, 3.6, 1.8, f('brass', 'v')) + Pa(rp([[94, 58], [104, 49], [111, 49], [102, 58]], 1.5), c('jade', 1)) + Pa(rp([[94, 58], [104, 67], [111, 67], [102, 58]], 1.5), c('jade', 2)))
    + spk(26, 22, 5) };

  I.chart = { vb, ar: 'مخطط التقدّم', en: 'Progress chart', tags: ['study'], draw: () =>
    sh(60, 42, 106) + card(16, 20, 84, 80) + L('M24 88H92', P.slate[0], 1.6)
    + R(28, 68, 11, 20, 3, f('jade', 'v')) + R(44, 58, 11, 30, 3, f('jade', 'v')) + R(60, 48, 11, 40, 3, f('jade', 'v')) + R(76, 36, 11, 52, 3, f('jade', 'v'))
    + arrow(26, 66, 86, 24, 'coral', 4, 9) + spk(26, 30, 5) };

  I.skillmap = { vb, ar: 'خريطة المهارات', en: 'Skill map', tags: ['study'], draw: () =>
    sh(60, 44, 106, 5, 0.7) + L('M30 88L58 64L34 34M58 64L92 84', c('slate', 1), 4) + L('M58 64L88 36', c('slate', 1), 4, dash('0.1 7'))
    + ball(30, 88, 10, 'jade') + ball(92, 84, 10, 'jade') + ball(58, 64, 11, 'jade') + ball(88, 36, 9, 'slate')
    + L('M25.5 88l3 3 5.5-6M87.5 84l3 3 5.5-6M53 64l3.4 3.4 6-6.6', WH, 2.4)
    + R(85, 36, 6, 5, 1.5, c('slate', 3)) + L('M86.2 36v-2a1.8 1.8 0 0 1 3.6 0v2', c('slate', 3), 1.4)
    + G('tw', C(34, 34, 17, 'none', ` stroke="${c('saffron', 1)}" stroke-width="2.4"` + op(0.7))) + ball(34, 34, 12, 'saffron') + Pa(rp(starPts(34, 35, 6.5, 2.8), 1), WH) };

  I.gamepad = { vb, ar: 'ألعاب', en: 'Games', tags: ['study'], draw: () => {
    const b = 'M36 38H84C98 38 104 48 107 62C110 78 106 94 96 94C88 94 84 86 78 80H42C36 86 32 94 24 94C14 94 10 78 13 62C16 48 22 38 36 38Z';
    const dp = 'M31 50h8a2 2 0 0 1 2 2v6h6a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-6v6a2 2 0 0 1-2 2h-8a2 2 0 0 1-2-2v-6h-6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h6v-6a2 2 0 0 1 2-2z';
    return sh(60, 46, 104) + ext(b, 'indigo', 3.5, 4.5) + Pa(b, f('indigo')) + he(32, 45, 10, 3.4, -12, 0.45)
      + Pa(dp, c('indigo', 3), off(1, 1.5)) + Pa(dp, CR)
      + ball(86, 52, 4.8, 'saffron') + ball(96, 62, 4.8, 'coral') + ball(86, 72, 4.8, 'jade') + ball(76, 62, 4.8, 'sky')
      + R(51, 50, 7, 3.6, 1.8, c('indigo', 0)) + R(62, 50, 7, 3.6, 1.8, c('indigo', 0)) + spk(104, 22, 5);
  } };

  I.puzzle = { vb, ar: 'لغز', en: 'Puzzle', tags: ['study'], draw: () => {
    const a = 'M18 52h32a4 4 0 0 1 4 4v9a8 8 0 1 1 0 14v9a4 4 0 0 1-4 4h-32a4 4 0 0 1-4-4v-32a4 4 0 0 1 4-4z';
    const b = 'M66 28h32a4 4 0 0 1 4 4v32a4 4 0 0 1-4 4h-32a4 4 0 0 1-4-4v-9a8 8 0 1 0 0-14v-9a4 4 0 0 1 4-4z';
    return sh(38, 30, 102) + shadow(86, 102, 20, 4, 0.5) + ext(a, 'jade') + Pa(a, f('jade', 'd')) + hc(22, 55, 20, 3.4, 0.45)
      + G('fl', ext(b, 'saffron') + Pa(b, f('saffron', 'd')) + hc(70, 31, 20, 3.4, 0.5)) + spk(26, 26, 5);
  } };

  I.rocket = { vb, ar: 'صاروخ الانطلاق', en: 'Rocket', tags: ['study'], draw: () =>
    sh(52, 24, 108, 4, 0.6) + rot(40, 60, 58,
      G('fl', Pa('M52 78C52 92 58 100 60 108C62 100 68 92 68 78Z', f('coral')) + Pa('M55.5 78C55.5 88 59 94 60 99C61 94 64.5 88 64.5 78Z', c('saffron', 1)))
      + Pa('M45 56C35 60 30 70 32 86L46 77Z', f('coral', 'd')) + Pa('M75 56C85 60 90 70 88 86L74 77Z', c('coral', 2))
      + Pa('M60 12C76 24 80 44 77 78H43C40 44 44 24 60 12Z', f('cream')) + Pa('M60 12C66.5 17 71.5 25 74 34Q60 38.5 46 34C48.5 25 53.5 17 60 12Z', f('coral'))
      + C(60, 52, 10, c('slate', 1)) + ball(60, 52, 7.4, 'sky', 0.7) + R(48, 76, 24, 6, 3, f('slate', 'v')) + he(49, 62, 9, 2.4, -82, 0.5))
    + spk(24, 28, 5) };

  /* ───────────────────────── system & empty ───────────────────────── */
  I['empty-box'] = { vb, ar: 'صندوق فارغ', en: 'Empty box', tags: ['system', 'empty'], draw: () => {
    const k = 'camel';
    return sh(62, 44, 104) + Pa('M42 46H98L104 28H48Z', c(k, 1), J(c(k, 1))) + Pa('M24 58H80L98 46H42Z', c(k, 3), J(c(k, 3))) + Pa('M42 46H98L88.6 52.3H32.6Z', c(k, 2))
      + Pa('M80 58L98 46V86L80 98Z', c(k, 2), J(c(k, 2))) + R(24, 58, 56, 40, 3, c(k, 1)) + hc(30, 62, 20, 3, 0.4)
      + Pa('M24 58L42 46L30 33L11 45Z', c(k, 0), J(c(k, 0))) + Pa('M80 58L98 46L111 55L94 68Z', c(k, 1), J(c(k, 1))) + spk(68, 20, 5, P.slate[1]);
  } };

  I['empty-notebook'] = { vb, ar: 'دفتر نظيف', en: 'Clean notebook', tags: ['system', 'empty'], draw: () => {
    const cov = 'M10 36C30 32 44 34 60 40C76 34 90 32 110 36V98C90 94 76 96 60 102C44 96 30 94 10 98Z';
    let ln = ''; for (let i = 0; i < 4; i++) { const y = 48 + i * 11; ln += `M21 ${y - 2}C32 ${y - 5} 44 ${y - 4} 53 ${y}M67 ${y}C76 ${y - 4} 88 ${y - 5} 99 ${y - 2}`; }
    return sh(60, 48, 106) + ext(cov, 'jade', 3, 4) + Pa(cov, f('jade', 'd'))
      + Pa('M15 32C31 28 45 30 58 36V96C45 90 31 88 15 92Z', f('paper', 'd')) + Pa('M62 36C75 30 89 28 105 32V92C89 88 75 90 62 96Z', P.paper[1])
      + L(ln, P.sky[0], 1.4) + Lb('M60 40V94', P.slate[3], 10, dash('3 4.6') + off(0.6, 1)) + Lb('M60 40V94', P.slate[1], 10, dash('3 4.6'))
      + ball(92, 80, 9, 'jade', 0.45) + L('M87.6 80l3 3 5.4-6', WH, 2.4) + spk(102, 18, 6);
  } };

  I['empty-search'] = { vb, ar: 'لا نتائج', en: 'No results', tags: ['system', 'empty'], draw: () =>
    sh(60, 44, 106) + card(16, 14, 62, 82) + R(26, 26, 30, 4, 2, P.paper[2]) + R(26, 36, 20, 4, 2, P.paper[2]) + mag(70, 66, 22) + spk(100, 20, 5) };

  I.lock = { vb, ar: 'قفل', en: 'Lock', tags: ['system'], draw: () => {
    const s = 'M40 52V38a20 20 0 0 1 40 0v14';
    return sh(62, 40, 106) + L(s, c('slate', 3), 9, off(1.5, 2)) + L(s, c('slate', 1), 9) + L('M37.6 44V38a22.4 22.4 0 0 1 8.6-17.6', c('slate', 0), 2.4, op(0.8))
      + slab(24, 48, 72, 50, 'saffron', 6, 13) + hc(36, 52, 26, 4, 0.5)
      + C(60, 68, 6.5, c('saffron', 3)) + Pa('M57.2 70h5.6l1.4 11a2 2 0 0 1-2 2.2h-4.4a2 2 0 0 1-2-2.2z', c('saffron', 3)) + spk(100, 18, 5);
  } };

  I.bell = { vb, ar: 'تنبيه', en: 'Notification', tags: ['system'], draw: () =>
    sh(60, 36, 106, 5) + L('M17 44q-5 9 0 18M103 44q5 9 0 18', c('saffron', 1), 3.4)
    + ball(60, 14, 5, 'saffron') + ball(60, 95, 7, 'saffron')
    + Pa('M60 17C77 17 84 32 84 48V64C84 72 90 76 94 82H26C30 76 36 72 36 64V48C36 32 43 17 60 17Z', f('saffron'))
    + R(22, 80, 76, 11, 5.5, f('saffron', 'v')) + he(46, 34, 8, 4, -55, 0.55)
    + G('tw', ball(88, 24, 9, 'coral', 0.4) + T(88, 28, '3', WH, 11)) };

  I.shield = { vb, ar: 'الخصوصية', en: 'Privacy', tags: ['system'], draw: () => {
    const s = 'M57 13Q60 12 63 13L91 23Q94 24 94 28V54C94 78 80 94 60 104C40 94 26 78 26 54V28Q26 24 29 23Z';
    return sh(62, 30, 108, 5) + ext(s, 'jade', 4, 4.5) + Pa(s, f('jade', 'd'))
      + Pa(s, c('jade', 3), ' transform="translate(11 10.2) scale(.8)"' + op(0.55)) + Pa(s, f('jade'), ' transform="translate(12 11.4) scale(.8)"')
      + he(40, 30, 7, 3.2, -30, 0.5) + ball(60, 55, 11, 'cream', 0.45) + C(60, 53, 3.6, c('jade', 3)) + Pa('M58.2 55h3.6l1.2 8h-6z', c('jade', 3)) + spk(100, 20, 5);
  } };

  I['cloud-off'] = { vb, ar: 'دون اتصال', en: 'Offline', tags: ['system', 'error'], draw: () => {
    const cl = 'M32 86C19 86 12 78 12 69C12 59 20 52 30 52C31 38 43 28 57 28C69 28 78 35 82 46C84 45.5 86 45 88 45C100 45 108 54 108 65C108 77 100 86 88 86Z';
    return sh(60, 42, 104) + ext(cl, 'slate', 3.5, 4.5) + Pa(cl, f('slate')) + he(44, 38, 9, 4, -25, 0.55)
      + L('M36 24L86 96', c('coral', 3), 7, off(1, 1.5)) + L('M36 24L86 96', c('coral', 1), 7);
  } };

  I.update = { vb, ar: 'تحديث', en: 'Update', tags: ['system'], draw: () => {
    const ar = rp([[52, 10], [68, 10], [68, 30], [79, 30], [60, 50], [41, 30], [52, 30]], 3);
    return sh(62, 44, 104) + box(24, 62, 54, 38, 20, 13, 'camel') + hc(28, 65.5, 16, 3, 0.4)
      + Pa('M47 62h8l20-13h-8z', CR) + R(47, 62, 8, 12, 0, CR)
      + G('fl', ext(ar, 'jade', 3, 4) + Pa(ar, f('jade', 'd')) + hc(54.5, 13, 9, 3, 0.5));
  } };

  I.settings = { vb, ar: 'الإعدادات', en: 'Settings', tags: ['system'], draw: () =>
    sh(62, 44, 106) + gear(54, 59, 36, 8, 8.4, c('slate', 3), c('slate', 3)) + gear(50, 54, 36, 8, 8.4, f('slate'), f('slate'))
    + he(32, 34, 8, 3.6, -40, 0.5) + ball(50, 54, 13, 'slate', 0.45) + C(50, 54, 5.5, c('slate', 3))
    + G('spin', gear(89, 90, 18, 6, 6, c('saffron', 3), c('saffron', 3))) + G('spin', gear(86, 86, 18, 6, 6, c('saffron', 1), c('saffron', 1)))
    + ball(86, 86, 7, 'saffron', 0.5) + C(86, 86, 2.6, c('saffron', 3)) };

  I.sparkle = { vb, ar: 'لمعة', en: 'Sparkle', tags: ['system'], draw: () => {
    const s = 36, q = s * 0.2, x = 54, y = 60, d = `M${x} ${y - s}Q${x + q} ${y - q} ${x + s} ${y}Q${x + q} ${y + q} ${x} ${y + s}Q${x - q} ${y + q} ${x - s} ${y}Q${x - q} ${y - q} ${x} ${y - s}Z`;
    return sh(56, 24, 106, 4, 0.5) + Pa(d, c('saffron', 3), off(2.5, 3.5)) + Pa(d, f('saffron')) + he(47, 50, 5, 2.4, -45, 0.6)
      + spk(92, 26, 13, c('coral', 1), 'tw', 0.2) + spk(96, 84, 9, c('jade', 1), 'tw', 0.2);
  } };

  /* ───────────────────────── units · Grade 9 ───────────────────────── */
  I['u-g9-alg-1'] = U('الأعداد والكسور', 'Numbers & fractions', () =>
    sh(58, 46, 104) + box(12, 76, 60, 20, 14, 10, 'jade') + box(72, 76, 20, 20, 14, 10, 'cream')
    + L('M32 76v20M52 76v20M32 76l14-10M52 76l14-10', c('jade', 2), 1.4) + hc(16, 79, 12, 2.6, 0.45)
    + tile(14, 24, 32, 'coral', '7', WH, 19, 'fl2') + tileB(68, 12, 34, 'indigo', frac(85, 28.5, '3', '4', WH, 13), 'fl'));

  I['u-g9-alg-2'] = U('قوى الأعداد العادية والحساب بالرموز', 'Powers & symbolic calculation', () =>
    sh(52, 42, 104) + box(16, 52, 46, 46, 18, 13, 'saffron', 3.5)
    + L('M31.3 52V98M46.7 52V98M16 67.3H62M16 82.7H62M31.3 52L49.3 39M46.7 52L64.7 39M22 47.7H68M28 43.3H74M68 47.7V93.7M74 43.3V89.3M62 67.3L80 54.3M62 82.7L80 69.7', c('saffron', 2), 1.3, op(0.75))
    + hc(19, 55, 10, 2.6, 0.5) + tile(80, 8, 32, 'indigo', 'x<tspan font-size="11" dy="-8">n</tspan>', WH, 18, 'fl', IT));

  I['u-g9-alg-3'] = U('معادلات ومتراجحات', 'Equations & inequalities', () => {
    const fu = rp([[60, 74], [77, 100], [43, 100]], 4);
    return sh(60, 42, 104) + ext(fu, 'slate', 3, 3.5) + Pa(fu, f('slate', 'd'))
      + rot(-12, 60, 74, R(13.5, 72.5, 96, 8, 4, c('camel', 3)) + R(12, 70, 96, 8, 4, f('camel', 'v')) + tile(18, 45, 22, 'jade', 'x', WH, 15, '', IT) + tile(84, 50, 18, 'coral', '3', WH, 11, ''))
      + tile(78, 4, 30, 'saffron', '>', INK, 18, 'fl');
  });

  I['u-g9-alg-4'] = U('جمل المعادلات', 'Systems of equations', () =>
    UC(card(0, 0, 84, 84) + ax0(P.slate[0]) + crv('M8 74L74 16', 'jade', 3.6) + crv('M8 22L76 72', 'coral', 3.6) + ball(40.2, 45.7, 5.5, 'saffron', 0.6),
      tile(80, 8, 32, 'indigo', '{', WH, 20, 'fl')));

  I['u-g9-alg-5'] = U('التابع', 'Functions', () => UC(fnB(), tile(80, 8, 32, 'indigo', 'f', WH, 20, 'fl', IT)));

  I['u-g9-alg-6'] = U('مبادئ الاحتمال والإحصاء', 'Probability & statistics', () =>
    sh(60, 46, 104) + box(62, 74, 10, 22, 6, 4, 'jade') + box(77, 60, 10, 36, 6, 4, 'jade') + box(92, 46, 10, 50, 6, 4, 'jade')
    + die(12, 62, 36, 'coral', [[0.27, 0.27], [0.5, 0.5], [0.73, 0.73]], [[0.5, 0.5]], CR) + spk(30, 30, 5));

  I['u-g9-geo-1'] = U('النسب المثلثية لزاوية حادة', 'Trigonometric ratios', () =>
    sh(56, 44, 104) + tr(10, 28, 0.92, trB()) + tile(14, 12, 32, 'saffron', 'sin', INK, 12, 'fl'));

  I['u-g9-geo-2'] = U('مبرهنة النسب الثلاث', 'Three-ratio theorem', () => {
    const t = rp([[50, 20], [10, 98], [96, 98]], 6);
    return sh(56, 46, 106) + ext(t, 'indigo') + Pa(t, f('indigo', 'd')) + Pa(rp([[50, 20, 6], [28, 62.9, 0], [75.3, 62.9, 0]]), c('indigo', 0), op(0.5))
      + L('M28 62.9H75.3', CR, 2.6) + ball(28, 62.9, 3.8, 'saffron', 0.6) + ball(75.3, 62.9, 3.8, 'saffron', 0.6) + ball(50, 24, 3.4, 'saffron', 0.6)
      + tile(82, 10, 30, 'saffron', '∥', INK, 17, 'fl');
  });

  I['u-g9-geo-3'] = U('الزوايا والمضلعات في الدائرة', 'Angles & polygons in a circle', () =>
    sh(52, 36, 106) + tr(8, 22, 0.92, circB()) + tile(82, 8, 30, 'saffron', '∠', INK, 18, 'fl'));

  I['u-g9-geo-4'] = U('مجسمات ومقاطع', 'Solids & sections', () =>
    sh(58, 46, 104) + box(14, 46, 50, 50, 20, 14, 'indigo', 3.5) + hc(18, 50, 16, 3, 0.4)
    + Pa(rp([[48, 46], [64, 62], [74, 39]], 1.5), c('saffron', 1), op(0.95)) + L('M48.5 46.5L73 39.8', c('saffron', 0), 1.4)
    + Pa('M80 98L91.4 62Q93 58 94.6 62L106 98A13 4.5 0 0 1 80 98Z', f('coral', 'h')) + spk(96, 26, 5));

  /* ───────────────────────── units · Baccalaureate ───────────────────────── */
  const dom = (x, y) => slab(x, y, 16, 40, 'cream', 3.5, 4.5) + R(x + 3, y + 19.3, 10, 1.4, 0.7, P.cream[3]) + C(x + 8, y + 10, 2.5, INK) + C(x + 8, y + 30, 2.5, INK);
  I['u-bac-1'] = U('المتتاليات والإثبات بالتدريج', 'Sequences & induction', () =>
    sh(58, 50, 104) + rot(30, 26, 100, dom(10, 60)) + dom(44, 60) + dom(66, 60) + dom(88, 60) + tile(78, 8, 32, 'indigo', 'n+1', WH, 12, 'fl', IT));

  I['u-bac-2'] = U('التوابع: النهايات والاستمرار', 'Functions: limits & continuity', () => UC(limB(), tile(80, 8, 32, 'coral', '∞', WH, 20, 'fl')));
  I['u-bac-3'] = U('الاشتقاق', 'Derivatives', () => UC(derB(), tile(80, 8, 32, 'saffron', 'f′', INK, 18, 'fl', IT)));

  I['u-bac-4'] = U('نهاية متتالية', 'Limit of a sequence', () => {
    let d = '', pl = '';
    for (let k = 0; k < 8; k++) { const x = 18 + 8.4 * k, y = 40 + 28 * Math.pow(-0.6, k); d += C(x, y, 3.4, f('indigo')); pl += `${k ? 'L' : 'M'}${n(x)} ${n(y)}`; }
    return UC(card(0, 0, 84, 84) + L('M16 76V8', P.slate[1], 1.6) + L('M10 40H78', c('coral', 1), 2.4, dash('4 4')) + L(pl, c('indigo', 0), 1.3, op(0.8)) + d,
      tile(80, 8, 32, 'saffron', 'lim', INK, 12, 'fl'));
  });

  I['u-bac-5'] = U('التابع اللوغاريتمي النيبري', 'Natural logarithm', () =>
    UC(card(0, 0, 84, 84) + ax0() + crv('M18 82C20 70 24 62 32 56C44 47 60 42 78 38', 'jade', 3.6) + ball(22.1, 68, 3.6, 'coral', 0.6),
      tile(80, 8, 32, 'jade', 'ln', WH, 15, 'fl')));

  I['u-bac-6'] = U('التابع الأسي', 'Exponential function', () =>
    UC(card(0, 0, 84, 84) + ax0() + crv('M8 62C30 61 46 56 56 46S68 22 72 10', 'coral', 3.6) + ball(16, 61.4, 3.6, 'indigo', 0.6),
      tile(80, 8, 32, 'indigo', 'e<tspan font-size="11" dy="-8">x</tspan>', WH, 18, 'fl', IT)));

  I['u-bac-7'] = U('التكامل والتوابع الأصلية', 'Integration & antiderivatives', () => UC(intB(true), tile(80, 8, 32, 'coral', '∫', WH, 22, 'fl')));

  I['u-bac-8'] = U('الأشعة في الفراغ', 'Vectors in space', () => {
    const fl = rp([[10, 88], [38, 66], [110, 66], [82, 88]], 5);
    return sh(60, 50, 106, 5) + Pa('M10 88H82L110 66V74L82 96H14Q10 96 10 92Z', c('sky', 2)) + Pa(fl, f('sky', 'd'))
      + L('M80 34V76L40 78', P.slate[2], 1.4, dash('3 3'))
      + arrow(40, 78, 40, 28, 'indigo', 4, 8, 0) + arrow(40, 78, 92, 78, 'jade', 4, 8, 0) + arrow(40, 78, 24, 88, 'coral', 4, 8, 0)
      + arrow(40, 78, 74.6, 40.4, 'saffron', 5.5, 10) + ball(40, 78, 4.5, 'slate');
  });

  I['u-bac-9'] = U('الجداء السلمي في الفراغ', 'Dot product in space', () =>
    UC(card(0, 0, 84, 84) + L('M49.9 18.9L55.5 60.4', P.slate[1], 1.4, dash('3 3')) + arrow(14, 66, 66, 59, 'indigo', 3.6, 8) + arrow(14, 66, 46, 24, 'coral', 3.6, 8)
      + L('M14 66L55.5 60.4', c('saffron', 1), 2.6) + L('M25.9 64.4A12 12 0 0 0 21.3 56.5', c('saffron', 2), 2) + ball(14, 66, 3.6, 'slate'),
      tile(80, 8, 32, 'saffron', 'u·v', INK, 12, 'fl', IT)));

  I['u-bac-10'] = U('المستقيمات والمستويات', 'Lines & planes', () => {
    const pl = rp([[8, 82], [36, 52], [112, 52], [84, 82]], 5);
    return sh(60, 50, 106, 5) + crv('M60 67L73 99', 'coral', 5) + Pa(rp([[8, 82], [84, 82], [112, 52], [112, 58], [84, 88], [8, 88]], 4), c('sky', 2)) + Pa(pl, f('sky', 'd'))
      + crv('M26 74L96 58', 'jade', 4) + crv('M38 14L60 67', 'coral', 5) + ball(60, 67, 5, 'saffron', 0.6) + spk(96, 22, 5);
  });

  I['u-bac-11'] = U('الأعداد العقدية', 'Complex numbers', () => UC(cpxB(), tile(80, 8, 32, 'indigo', 'i', WH, 20, 'fl', IT)));

  I['u-bac-12'] = U('تطبيقات العقدية في الهندسة', 'Complex numbers in geometry', () =>
    UC(card(0, 0, 84, 84) + ax0() + Pa('M30 52L64 46L44 18Z', c('indigo', 0), op(0.45)) + L('M30 52L64 46L44 18Z', c('indigo', 1), 2.4)
      + L('M51.7 48.2A22 22 0 0 0 39 32', c('saffron', 1), 2.6) + ah(37.6, 31.4, -0.925, -0.381, 6.5, c('saffron', 1))
      + ball(30, 52, 4.2, 'coral', 0.6) + ball(64, 46, 4.2, 'jade', 0.6) + ball(44, 18, 4.2, 'indigo', 0.6),
      tile(80, 8, 32, 'coral', 'z', WH, 20, 'fl', IT)));

  I['u-bac-13'] = U('التحليل التوافقي', 'Combinatorics', () =>
    sh(58, 46, 104) + box(12, 84, 76, 14, 18, 12, 'slate', 3) + hc(16, 86.5, 18, 2.4, 0.4)
    + shadow(35, 79, 9, 2.4) + shadow(59, 79, 9, 2.4) + shadow(83, 79, 9, 2.4)
    + ball(34, 70, 10, 'coral') + ball(58, 70, 10, 'jade') + ball(82, 70, 10, 'indigo')
    + L('M36 52Q58 30 78 50', c('saffron', 1), 3) + ah(81.5, 54, 1, 1.1, 8, c('saffron', 1))
    + tile(12, 10, 30, 'saffron', 'n!', INK, 15, 'fl', IT));

  I['u-bac-14'] = U('الاحتمالات', 'Probability', () =>
    sh(54, 46, 104) + tr(8, 20, 0.9, card(0, 0, 84, 84) + L('M12 42L38 22L66 12M38 22L66 32M12 42L38 62L66 52M38 62L66 72', P.slate[1], 2)
      + ball(12, 42, 5, 'indigo') + ball(38, 22, 4.5, 'jade') + ball(38, 62, 4.5, 'coral') + C(66, 12, 3.4, f('saffron')) + C(66, 32, 3.4, f('saffron')) + C(66, 52, 3.4, f('saffron')) + C(66, 72, 3.4, f('saffron')))
    + die(66, 68, 30, 'coral', [[0.27, 0.27], [0.73, 0.73]], [[0.5, 0.5]], CR) + spk(104, 18, 5));
})();
