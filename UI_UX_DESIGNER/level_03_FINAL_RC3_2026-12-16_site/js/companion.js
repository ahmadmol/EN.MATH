/* EN.MATH L3 · the companion ("الرفيق").
   One parametric SVG rig, three original geometric characters drawn for this redesign:
   نقطة Nuqta (the dot) · زاوية Zawiya (the angle) · نجمة Najma (the eight-point star, the app's mark).
   8 moods: idle, think, correct, wrong, streak, sleep, wave, hint. Accessories are cosmetic (gems).
   Compose: a Canvas rig with the same layers; moods are a sealed class, accessories an enum set. */
(function () {
  const INK = '#14201C';
  const COLORS = { mint: '#3CC0A0', indigo: '#8C98F5', saffron: '#F5B13D', coral: '#FF8A6B', rose: '#EE86B6', sky: '#5DB7F2', sand: '#D9B98A', slate: '#8FA3B3' };
  const KINDS = {
    nuqta: { ar: 'نقطة', en: 'Nuqta', face: 70,
      body: '<circle cx="60" cy="70" r="42"/>',
      shade: '<path d="M22 78a38 38 0 0 0 76 0a42 30 0 0 1-76 0z" opacity=".12" fill="#000"/>',
      hi: '<ellipse cx="44" cy="44" rx="13" ry="8" transform="rotate(-28 44 44)" fill="#fff" opacity=".28"/>' },
    zawiya: { ar: 'زاوية', en: 'Zawiya', face: 80,
      body: '<path d="M51 30.5Q60 17 69 30.5L103 94Q110 108 94 108H26Q10 108 17 94Z"/>',
      shade: '<path d="M19 98Q16 108 26 108H94Q104 108 101 98Q60 112 19 98Z" opacity=".12" fill="#000"/>',
      hi: '<ellipse cx="50" cy="52" rx="7" ry="13" transform="rotate(28 50 52)" fill="#fff" opacity=".26"/>' },
    najma: { ar: 'نجمة', en: 'Najma', face: 70,
      body: '<rect x="27" y="37" width="66" height="66" rx="13"/><rect x="27" y="37" width="66" height="66" rx="13" transform="rotate(45 60 70)"/>',
      shade: '<path d="M30 84Q60 112 90 84L90 92Q60 116 30 92Z" opacity=".1" fill="#000"/>',
      hi: '<ellipse cx="46" cy="47" rx="11" ry="6.5" transform="rotate(-30 46 47)" fill="#fff" opacity=".26"/>' },
  };
  function eyes(m, y) {
    const L = 46, R = 74;
    const open = (dx = 0, dy = 0, ry = 7) => `<g class="eyes"><ellipse cx="${L}" cy="${y}" rx="5.2" ry="${ry}" fill="${INK}"/><ellipse cx="${R}" cy="${y}" rx="5.2" ry="${ry}" fill="${INK}"/><circle cx="${L + 1.6 + dx}" cy="${y - 2.6 + dy}" r="1.9" fill="#fff"/><circle cx="${R + 1.6 + dx}" cy="${y - 2.6 + dy}" r="1.9" fill="#fff"/></g>`;
    const arc = (d) => `<g fill="none" stroke="${INK}" stroke-width="4" stroke-linecap="round"><path d="M${L - 6} ${y + d}q6 ${-8 * Math.sign(d || 1)} 12 0"/><path d="M${R - 6} ${y + d}q6 ${-8 * Math.sign(d || 1)} 12 0"/></g>`;
    switch (m) {
      case 'correct': case 'streak': return arc(2);
      case 'sleep': return `<g fill="none" stroke="${INK}" stroke-width="3.4" stroke-linecap="round"><path d="M${L - 6} ${y}q6 5 12 0"/><path d="M${R - 6} ${y}q6 5 12 0"/></g>`;
      case 'think': return open(2.5, -1.5) + `<path d="M${R - 7} ${y - 13}q7 -5 13 0" stroke="${INK}" stroke-width="3" fill="none" stroke-linecap="round"/>`;
      case 'wrong': return open(0, 0, 6.5) + `<g stroke="${INK}" stroke-width="3" fill="none" stroke-linecap="round"><path d="M${L - 7} ${y - 11}l11 3"/><path d="M${R + 7} ${y - 11}l-11 3"/></g>`;
      case 'hint': return open(-1.5, -1) + `<g stroke="${INK}" stroke-width="3" fill="none" stroke-linecap="round"><path d="M${L - 6} ${y - 13}q6 -4 12 0"/><path d="M${R - 6} ${y - 13}q6 -4 12 0"/></g>`;
      default: return open();
    }
  }
  function mouth(m, y) {
    const s = `stroke="${INK}" stroke-width="3.6" fill="none" stroke-linecap="round" stroke-linejoin="round"`;
    switch (m) {
      case 'correct': case 'streak': return `<path d="M49 ${y + 12}q11 15 22 0z" fill="${INK}"/><path d="M53 ${y + 17.5}q7 4 14 0" fill="#FF8A8A" opacity=".9"/>`;
      case 'wrong': return `<path d="M52 ${y + 17}q4-4 8 0t8 0" ${s}/>`;
      case 'think': return `<path d="M54 ${y + 16}l12-1.5" ${s}/>`;
      case 'sleep': return `<ellipse cx="60" cy="${y + 16}" rx="3.2" ry="2.6" fill="${INK}"/>`;
      case 'hint': return `<path d="M54 ${y + 14}q6 5 12 0" ${s}/>`;
      case 'wave': return `<path d="M51 ${y + 13}q9 10 18 0" ${s}/>`;
      default: return `<path d="M52 ${y + 13}q8 8 16 0" ${s}/>`;
    }
  }
  function arms(m, kind, color) {
    const y = kind === 'zawiya' ? 84 : 74;
    const st = `stroke="${color}" stroke-width="9" stroke-linecap="round" fill="none"`;
    if (m === 'wave') return `<path d="M98 ${y}q14 -8 12 -26" ${st} class="arm-wave"/><path d="M22 ${y + 4}q-8 8 -6 16" ${st}/>`;
    if (m === 'correct' || m === 'streak') return `<path d="M98 ${y - 4}q12 -10 10 -26" ${st}/><path d="M22 ${y - 4}q-12 -10 -10 -26" ${st}/>`;
    if (m === 'think') return `<path d="M98 ${y + 6}q-2 14 -18 12" ${st}/>`;
    return '';
  }
  const ACC = {
    glasses: { ar: 'نظارة', en: 'Glasses', price: 60, draw: (y) => `<g fill="none" stroke="${INK}" stroke-width="2.6"><circle cx="46" cy="${y}" r="10"/><circle cx="74" cy="${y}" r="10"/><path d="M56 ${y}q4-3 8 0"/></g>` },
    cap: { ar: 'قبعة التخرّج', en: 'Grad cap', price: 120, draw: (y, k) => { const t = k === 'zawiya' ? 22 : 26; return `<g><path d="M60 ${t - 8}L96 ${t + 2}L60 ${t + 12}L24 ${t + 2}Z" fill="${INK}"/><path d="M40 ${t + 7}v9q20 8 40 0v-9" fill="${INK}"/><path d="M92 ${t + 3}v16" stroke="#F5B13D" stroke-width="2.4"/><circle cx="92" cy="${t + 21}" r="3" fill="#F5B13D"/></g>`; } },
    headphones: { ar: 'سماعات', en: 'Headphones', price: 80, draw: (y, k) => `<g fill="none" stroke="${INK}" stroke-width="5" stroke-linecap="round"><path d="M22 ${y + 4}a38 38 0 0 1 76 0"/></g><rect x="14" y="${y - 2}" width="12" height="20" rx="5" fill="${INK}"/><rect x="94" y="${y - 2}" width="12" height="20" rx="5" fill="${INK}"/>` },
    scarf: { ar: 'وشاح', en: 'Scarf', price: 70, draw: (y) => `<path d="M28 ${y + 26}q32 12 64 0l-2 9q-30 11 -60 0z" fill="#E4573D"/><path d="M76 ${y + 32}l6 18 -10 -2z" fill="#E4573D"/>` },
    pin: { ar: 'شارة النجمة', en: 'Star pin', price: 40, draw: (y) => `<g transform="translate(80 ${y + 26})"><rect x="-6" y="-6" width="12" height="12" rx="2" fill="#F5B13D"/><rect x="-6" y="-6" width="12" height="12" rx="2" fill="#F5B13D" transform="rotate(45)"/></g>` },
  };
  /** companion svg. o: {kind, mood, color, acc:[...], size, cls, label} */
  function cmp(o = {}) {
    const kind = KINDS[o.kind] ? o.kind : 'nuqta';
    const K = KINDS[kind]; const m = o.mood || 'idle';
    const color = COLORS[o.color] || o.color || COLORS.mint;
    const fy = K.face - 4;
    const acc = (o.acc || []).map((a) => ACC[a] && ACC[a].draw(fy, kind)).join('');
    const extra = m === 'sleep' ? '<text x="92" y="30" class="zz">z</text><text x="102" y="18" class="zz" style="animation-delay:.8s">z</text>'
      : m === 'hint' ? `<g transform="translate(96 22)"><circle r="11" fill="#FFE07A"/><path d="M-3 12h6" stroke="${INK}" stroke-width="2.4" stroke-linecap="round"/></g>`
      : m === 'streak' ? '<path d="M100 26c-6 0-10-4-10-9 0-4 3-7 5-9 0 2 1 4 3 4 0-4 2-7 5-9 0 4 2 6 3 8 1 1 2 3 2 5 0 6-3 10-8 10z" fill="#FF9A3D"/>' : '';
    const sz = o.size || 96;
    const label = o.label ? `role="img" aria-label="${o.label}"` : 'aria-hidden="true"';
    return `<svg class="cmp m-${m} ${o.cls || ''}" width="${sz}" height="${Math.round(sz * 1.08)}" viewBox="0 0 120 130" ${label}>
      <ellipse cx="60" cy="122" rx="${kind === 'zawiya' ? 40 : 30}" ry="5" fill="#000" opacity=".1"/>
      <g class="body">${arms(m, kind, color)}<g fill="${color}">${K.body}</g>${K.shade}${K.hi}
        <circle cx="36" cy="${fy + 13}" r="5.5" fill="#FF7A7A" opacity=".32"/><circle cx="84" cy="${fy + 13}" r="5.5" fill="#FF7A7A" opacity=".32"/>
        ${eyes(m, fy)}${mouth(m, fy)}${acc}</g>${extra}</svg>`;
  }
  cmp.KINDS = KINDS; cmp.COLORS = COLORS; cmp.ACC = ACC;
  window.EMC = cmp;
})();
