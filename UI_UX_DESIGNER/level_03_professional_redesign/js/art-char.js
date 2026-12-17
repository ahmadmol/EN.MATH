/* EN.MATH · Level 3 · the cast
   Four stylized-3D students built on one rig (viewBox 200×200, waist-up). Faces, hair, hijab and clothes are fixed per
   character; a state only changes pose, expression, props and effects, so a character never "becomes someone else".
   Grade 9 is livelier (brighter fabrics, stronger blush, more effects); BAC is calmer (muted fabrics, fewer effects).
   EMA.char(kind, mood, {size, crop:'half'|'bust', label, anim:false})
   Compose: one ImageVector per layer group (body, head, arms, props, fx) + small Animatable transforms. */
(function () {
  const { P, f } = EMA;

  EMA.CHARS = {
    g9f: { stage: 'g9', def: true, sex: 'f', ar: 'لين', en: 'Leen', d: { ar: 'طالبة في التاسع، نشيطة ومتفائلة', en: 'Grade 9, bright and upbeat' }, skin: 'skin', hijab: 'blush', band: 'cream', top: 'jade', lively: true, photo: true },
    g9m: { stage: 'g9', sex: 'm', ar: 'يزن', en: 'Yazan', d: { ar: 'طالب في التاسع، فضولي ومرح', en: 'Grade 9, curious and playful' }, skin: 'skin2', hair: 'hair', top: 'jade', trim: 'saffron', lively: true, style: 'tousled', photo: true },
    bacm: { stage: 'bac', def: true, sex: 'm', ar: 'كريم', en: 'Karim', d: { ar: 'طالب بكالوريا، هادئ ومنظّم', en: 'BAC, calm and organised' }, skin: 'skin', hair: 'hair2', top: 'navy', glasses: true, style: 'neat', photo: true },
    bacf: { stage: 'bac', sex: 'f', ar: 'سلمى', en: 'Salma', d: { ar: 'طالبة بكالوريا، مركّزة وواثقة', en: 'BAC, focused and confident' }, skin: 'skin2', hijab: 'dusk', band: 'dusk', top: 'camel', photo: true },
  };
  EMA.MOODS = [
    { id: 'welcome', ar: 'الترحيب', en: 'Welcome' }, { id: 'study', ar: 'الدراسة', en: 'Studying' },
    { id: 'think', ar: 'التفكير', en: 'Thinking' }, { id: 'focus', ar: 'التركيز', en: 'Focus' },
    { id: 'cheer', ar: 'التشجيع', en: 'Encouraging' }, { id: 'correct', ar: 'إجابة صحيحة', en: 'Correct answer' },
    { id: 'wrong', ar: 'إجابة خاطئة', en: 'Wrong answer' }, { id: 'retry', ar: 'المحاولة مجددًا', en: 'Try again' },
    { id: 'success', ar: 'النجاح', en: 'Success' }, { id: 'celebrate', ar: 'الاحتفال', en: 'Celebration' },
    { id: 'achieve', ar: 'تحقيق إنجاز', en: 'Achievement' }, { id: 'rest', ar: 'الاستراحة', en: 'Break' },
  ];
  /* moods used by the older companion API */
  EMA.MOOD_ALIAS = { idle: 'idle', wave: 'welcome', think: 'think', hint: 'think', correct: 'correct', wrong: 'wrong', streak: 'cheer', sleep: 'rest' };

  const INK = '#2C1C13', LIP = '#9A4A3A', MOUTH = '#7A2C22', TONGUE = '#EE7D6C';
  const SH = { L: [64, 150], R: [136, 150] };

  /* ── pieces ── */
  const sparkle = (x, y, s, c, cls = 'fx-tw') => `<path class="${cls}" d="M${x} ${y - s}Q${x + s * 0.16} ${y - s * 0.16} ${x + s} ${y}Q${x + s * 0.16} ${y + s * 0.16} ${x} ${y + s}Q${x - s * 0.16} ${y + s * 0.16} ${x - s} ${y}Q${x - s * 0.16} ${y - s * 0.16} ${x} ${y - s}Z" fill="${c}"/>`;

  function hand(x, y, type, skin, rot = 0) {
    const S = P[skin];
    const base = `<circle cx="0" cy="0" r="9.4" fill="${f(skin)}"/>`;
    let g = '';
    if (type === 'open') g = `<ellipse cx="0" cy="1" rx="9" ry="10.5" fill="${f(skin)}"/>${[-6, -2, 2.2, 6.2].map((dx, i) => `<rect x="${dx - 2.1}" y="${-15 + Math.abs(i - 1.5) * 1.6}" width="4.2" height="11" rx="2.1" fill="${f(skin, 'v')}"/>`).join('')}<ellipse cx="-9" cy="3" rx="3" ry="5" transform="rotate(-35 -9 3)" fill="${S[1]}"/>`;
    else if (type === 'thumb') g = `${base}<rect x="-3" y="-20" width="6.4" height="14" rx="3.2" fill="${f(skin, 'v')}"/><path d="M-6 -2.5h9M-6 1.5h9M-5.5 5h8" stroke="${S[2]}" stroke-width="1.1" stroke-linecap="round" opacity=".6"/>`;
    else if (type === 'point') g = `${base}<rect x="-2.6" y="-21" width="5.4" height="15" rx="2.7" fill="${f(skin, 'v')}"/><path d="M-6 -1.5h8M-5.5 2.5h7.5" stroke="${S[2]}" stroke-width="1.1" stroke-linecap="round" opacity=".6"/>`;
    else if (type === 'fist') g = `${base}<path d="M-6.5 -3.5h11M-6.5 0.5h11M-6 4.5h10" stroke="${S[2]}" stroke-width="1.1" stroke-linecap="round" opacity=".55"/>`;
    else g = `${base}<ellipse cx="-6" cy="-3" rx="3.2" ry="4.6" transform="rotate(-30 -6 -3)" fill="${S[1]}"/>`;
    return `<g transform="translate(${x} ${y}) rotate(${rot})">${g}<circle cx="-3" cy="-4" r="2.6" fill="#fff" opacity=".28"/></g>`;
  }
  function arm(d, mat, skin, h, cls = '') {
    const M = P[mat];
    return `<g class="${cls}"><path d="${d}" fill="none" stroke="${M[2]}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round" transform="translate(2.2 1.8)"/>
      <path d="${d}" fill="none" stroke="${M[1]}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="${d}" fill="none" stroke="${M[0]}" stroke-width="5" stroke-linecap="round" opacity=".5" transform="translate(-2.6 -2.4)"/>
      ${h ? hand(h[0], h[1], h[2], skin, h[3] || 0) : ''}</g>`;
  }

  function eye(cx, cy, mode, girl, look = [0, 0]) {
    const [dx, dy] = look;
    if (mode === 'happy') return `<path d="M${cx - 7.5} ${cy + 1.5}Q${cx} ${cy - 7.5} ${cx + 7.5} ${cy + 1.5}" fill="none" stroke="${INK}" stroke-width="3.1" stroke-linecap="round"/>`;
    if (mode === 'closed') return `<path d="M${cx - 7.5} ${cy - 0.5}Q${cx} ${cy + 5.5} ${cx + 7.5} ${cy - 0.5}" fill="none" stroke="${INK}" stroke-width="2.7" stroke-linecap="round"/>${girl ? `<path d="M${cx + (cx < 100 ? -7.5 : 7.5)} ${cy - 0.5}l${cx < 100 ? -3 : 3} -2" stroke="${INK}" stroke-width="2" stroke-linecap="round"/>` : ''}`;
    const big = mode === 'wide' ? 1.08 : 1;
    const rx = 8.2 * big, ry = 9.4 * big, ix = cx + dx, iy = cy + 1 + dy;
    let g = `<g class="ch-eye ${cx > 100 ? 'r' : ''}"><ellipse cx="${cx}" cy="${cy}" rx="${rx}" ry="${ry}" fill="#fff"/>
      <ellipse cx="${ix}" cy="${iy}" rx="${5.7 * big}" ry="${6.7 * big}" fill="#3B2418"/>
      <ellipse cx="${ix}" cy="${iy + 2.6}" rx="${4.2 * big}" ry="${3.2 * big}" fill="#7A4E34" opacity=".75"/>
      <ellipse cx="${ix}" cy="${iy}" rx="${3 * big}" ry="${3.6 * big}" fill="#160C07"/>
      <circle cx="${ix + 2}" cy="${iy - 2.6}" r="${2.2 * big}" fill="#fff"/><circle cx="${ix - 2}" cy="${iy + 2.8}" r="1" fill="#fff" opacity=".85"/>
      <path d="M${cx - rx} ${cy - 1.5}Q${cx} ${cy - ry - 3.2} ${cx + rx} ${cy - 1.5}Q${cx} ${cy - ry + 0.6} ${cx - rx} ${cy - 1.5}Z" fill="#C98E6E" opacity=".35"/>`;
    if (mode === 'focus') g += `<path d="M${cx - rx - 1} ${cy - ry - 1}H${cx + rx + 1}V${cy - 3}Q${cx} ${cy - 5.5} ${cx - rx - 1} ${cy - 3}Z" fill="var(--ch-skin)"/>`;
    g += `<path d="M${cx - rx + 0.4} ${cy - 2.6}Q${cx} ${cy - ry - 1.6} ${cx + rx - 0.4} ${cy - 2.6}" fill="none" stroke="${INK}" stroke-width="${girl ? 2.1 : 1.5}" stroke-linecap="round"${mode === 'focus' ? ` transform="translate(0 ${ry - 6.5})"` : ''}/>`;
    if (girl && mode !== 'focus') { const o = cx < 100 ? -1 : 1; g += `<path d="M${cx + o * (rx - 0.8)} ${cy - 3.4}l${o * 3.4} -2.6M${cx + o * (rx - 2.6)} ${cy - 5.8}l${o * 2.4} -2.8" stroke="${INK}" stroke-width="1.7" stroke-linecap="round"/>`; }
    return g + '</g>';
  }
  const BROWS = {
    normal: ['M75 74Q84 69.5 93 72.5', 'M107 72.5Q116 69.5 125 74'],
    up: ['M75 70.5Q84 65.5 93 69', 'M107 69Q116 65.5 125 70.5'],
    worried: ['M75 72.5Q84 72 92.5 67.5', 'M107.5 67.5Q116 72 125 72.5'],
    firm: ['M75 70Q85 70.5 93 74.5', 'M107 74.5Q115 70.5 125 70'],
    think: ['M75 69Q84 63.5 93 68', 'M107 72.5Q116 70.5 125 74'],
    soft: ['M76 73Q84 70.5 92.5 72', 'M107.5 72Q116 70.5 124 73'],
  };
  const MOUTHS = {
    smile: `<path d="M91 108Q100 116.5 109 108" fill="none" stroke="${LIP}" stroke-width="2.8" stroke-linecap="round"/>`,
    soft: `<path d="M94 109.5Q100 113.5 106 109.5" fill="none" stroke="${LIP}" stroke-width="2.6" stroke-linecap="round"/>`,
    grin: `<path d="M88.5 106.5Q100 108 111.5 106.5Q109.5 121.5 100 122.5Q90.5 121.5 88.5 106.5Z" fill="${MOUTH}"/><path d="M90.6 107.6Q100 109.2 109.4 107.6L108.9 111Q100 112.2 91.1 111Z" fill="#fff"/><path d="M94 118.5Q100 114.2 106 118.5Q103.2 122 100 122.1Q96.8 122 94 118.5Z" fill="${TONGUE}"/>`,
    o: `<ellipse cx="100" cy="112" rx="4.2" ry="5" fill="${MOUTH}"/><ellipse cx="100" cy="114.8" rx="2.6" ry="1.6" fill="${TONGUE}"/>`,
    side: `<path d="M95 111.5Q102 108.8 108.5 111.8" fill="none" stroke="${LIP}" stroke-width="2.6" stroke-linecap="round"/>`,
    wavy: `<path d="M91 112.5Q95.5 108.8 100 112.4Q104.5 116 109 112.4" fill="none" stroke="${LIP}" stroke-width="2.6" stroke-linecap="round"/>`,
    firm: `<path d="M93 109Q100 114 107 109" fill="none" stroke="${LIP}" stroke-width="2.8" stroke-linecap="round"/><path d="M95.5 113.4Q100 114.8 104.5 113.4" fill="none" stroke="#C98E6E" stroke-width="1.4" stroke-linecap="round" opacity=".6"/>`,
  };

  /* ── props ── */
  const PROPS = {
    book: () => `<g><rect x="74" y="161" width="52" height="37" rx="5" fill="${P.indigo[3]}"/><rect x="77" y="159" width="48" height="37" rx="5" fill="${f('indigo', 'd')}"/><rect x="121" y="161" width="4" height="33" rx="1.5" fill="${P.paper[1]}"/>
      <rect x="85" y="167" width="30" height="6" rx="3" fill="${P.cream[1]}" opacity=".95"/><g transform="translate(101 184)"><rect x="-5" y="-5" width="10" height="10" rx="1.6" fill="${P.brass[1]}"/><rect x="-5" y="-5" width="10" height="10" rx="1.6" fill="${P.brass[1]}" transform="rotate(45)"/><circle r="2.2" fill="${P.indigo[2]}"/></g>
      <path d="M80 162h20" stroke="#fff" stroke-width="2.4" stroke-linecap="round" opacity=".35"/></g>`,
    desk: () => `<g><rect x="54" y="186" width="92" height="22" rx="4" fill="${P.paper[2]}"/><rect x="54" y="184" width="92" height="20" rx="4" fill="${f('paper', 'v')}"/><path d="M64 191h46M64 197h34" stroke="${P.sky[1]}" stroke-width="1.6" stroke-linecap="round" opacity=".55"/><path d="M114 192.5q4 -3 7 0t7 0" fill="none" stroke="${P.ink[1]}" stroke-width="1.5" stroke-linecap="round"/></g>`,
    pencil: () => `<g transform="rotate(-52 122 182)"><rect x="104" y="178.5" width="34" height="8" rx="2.4" fill="${f('saffron', 'v')}"/><rect x="134" y="178.5" width="7" height="8" rx="2" fill="${P.coral[1]}"/><rect x="131" y="178.5" width="3.4" height="8" fill="${P.slate[1]}"/><path d="M104 178.5L96 182.5L104 186.5Z" fill="${P.cream[2]}"/><path d="M99 181L96 182.5L99 184Z" fill="${P.ink[1]}"/><rect x="106" y="179.5" width="24" height="2" rx="1" fill="#fff" opacity=".45"/></g>`,
    trophy: () => `<g><ellipse cx="84" cy="152" rx="7" ry="8.5" fill="none" stroke="${P.brass[2]}" stroke-width="4.2"/><ellipse cx="116" cy="152" rx="7" ry="8.5" fill="none" stroke="${P.brass[2]}" stroke-width="4.2"/>
      <path d="M83 143H117C117 163 111 172 100 173C89 172 83 163 83 143Z" fill="${f('brass')}"/><ellipse cx="100" cy="143.5" rx="17" ry="3.6" fill="${P.brass[0]}"/>
      <rect x="95.5" y="172" width="9" height="8" rx="1.5" fill="${P.brass[2]}"/><rect x="86" y="179" width="28" height="9" rx="3" fill="${f('brass', 'v')}"/><rect x="86" y="185" width="28" height="4" rx="2" fill="${P.brass[3]}"/>
      <path d="M100 151l2.4 4.8 5.3.8-3.8 3.7.9 5.3-4.8-2.5-4.8 2.5.9-5.3-3.8-3.7 5.3-.8z" fill="#fff" opacity=".85"/><path d="M88 148q2 10 7 16" stroke="#fff" stroke-width="2.4" fill="none" stroke-linecap="round" opacity=".45"/></g>`,
    mug: () => `<g><path d="M113 168q11 0 11 9t-11 9" fill="none" stroke="${P.cream[2]}" stroke-width="4.4"/><rect x="85" y="160" width="30" height="31" rx="7" fill="${f('cream', 'h')}"/><rect x="85" y="171" width="30" height="7" fill="${P.coral[1]}"/><ellipse cx="100" cy="161" rx="15" ry="4" fill="${P.cream[2]}"/><ellipse cx="100" cy="161.6" rx="12" ry="2.8" fill="#7A4A2E"/>
      <path class="fx-up" d="M94 154q-3 -5 0 -9t0 -9" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" opacity=".35"/><path class="fx-up" style="animation-delay:1.1s" d="M104 154q-3 -5 0 -9t0 -9" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" opacity=".35"/></g>`,
  };

  /* ── states: eyes · brows · mouth · arms (back/front) · props · fx ── */
  const down = { L: 'M66 148C55 166 51 190 52 230', R: 'M134 148C145 166 149 190 148 230' };
  const MOODS = {
    idle: { eye: 'open', brow: 'normal', mouth: 'smile', back: ['L', 'R'] },
    welcome: { eye: 'open', brow: 'up', mouth: 'grin', back: ['L'], front: [['R', 'M136 150C152 144 162 128 164 106', [165, 96, 'open', -10], 'ch-armR']] },
    study: { eye: 'open', look: [0, 2], brow: 'soft', mouth: 'soft', prop: 'book', front: [['L', 'M64 150C58 170 64 183 79 182', [80, 181, 'mitt', 20]], ['R', 'M136 150C142 170 136 183 121 182', [120, 181, 'mitt', -20]]] },
    think: { eye: 'open', look: [2.4, -3], brow: 'think', mouth: 'side', back: ['L'], front: [['R', 'M136 150C152 154 146 136 124 127', [121, 125, 'fist', -30]]], fx: 'q' },
    focus: { eye: 'focus', look: [0, 2.5], brow: 'firm', mouth: 'firm', head: 'translate(0 2)', prop: 'desk', prop2: 'pencil', front: [['L', 'M64 150C58 172 68 186 84 191', [86, 190, 'mitt', 30]], ['R', 'M136 150C146 170 138 184 122 188', [120, 187, 'fist', -40]]] },
    cheer: { eye: 'open', brow: 'up', mouth: 'grin', front: [['L', 'M64 150C46 147 42 128 48 113', [48, 106, 'fist', 0]], ['R', 'M136 150C154 147 158 128 152 113', [152, 106, 'fist', 0]]], fx: 'spark2' },
    correct: { eye: 'wide', brow: 'up', mouth: 'grin', back: ['L'], front: [['R', 'M136 150C157 158 161 140 154 129', [153, 123, 'thumb', 0]]], fx: 'spark' },
    wrong: { eye: 'open', look: [-1.5, 0.5], brow: 'worried', mouth: 'wavy', back: ['L'], front: [['R', 'M136 150C163 146 165 102 147 76', [143, 71, 'mitt', 150]]], fx: 'drop' },
    retry: { eye: 'open', brow: 'firm', mouth: 'firm', back: ['L'], front: [['R', 'M136 150C156 146 160 124 158 105', [158, 98, 'point', 0]]], fx: 'spark1' },
    success: { eye: 'happy', brow: 'up', mouth: 'grin', front: [['L', 'M64 150C46 136 39 113 41 90', [41, 82, 'open', -8]], ['R', 'M136 150C154 136 161 113 159 90', [159, 82, 'open', 8]]], fx: 'spark' },
    celebrate: { eye: 'happy', brow: 'up', mouth: 'grin', head: 'rotate(3 100 128)', front: [['L', 'M64 150C44 141 34 119 35 97', [34, 89, 'open', -14]], ['R', 'M136 150C158 136 165 112 159 91', [158, 83, 'open', 10]]], fx: 'confetti' },
    achieve: { eye: 'open', brow: 'up', mouth: 'grin', prop: 'trophy', front: [['L', 'M64 150C57 166 66 176 81 174', [83, 172, 'mitt', 20]], ['R', 'M136 150C143 166 134 176 119 174', [117, 172, 'mitt', -20]]], fx: 'spark' },
    rest: { eye: 'closed', brow: 'soft', mouth: 'soft', prop: 'mug', front: [['L', 'M64 150C58 170 70 181 86 179', [88, 177, 'mitt', 25]], ['R', 'M136 150C142 170 130 181 114 179', [112, 177, 'mitt', -25]]] },
  };
  /* BAC is calmer: the same state, fewer effects */
  const CALM = { spark: 'spark1', spark2: 'spark1', confetti: 'confetti-calm' };

  function fx(kind, lively) {
    const gold = P.brass[1], s = P.saffron[1], c = P.coral[1], j = P.jade[0], i = P.indigo[0];
    switch (kind) {
      case 'spark': return sparkle(166, 66, 7, gold) + sparkle(38, 58, 5, lively ? j : gold) + sparkle(152, 40, 4, lively ? c : '#fff');
      case 'spark1': return sparkle(166, 62, 6, gold);
      case 'spark2': return sparkle(170, 80, 6, s) + sparkle(30, 80, 6, j) + sparkle(100, 18, 5, c);
      case 'q': return `<g class="fx-tw"><circle cx="150" cy="62" r="2.6" fill="currentColor" opacity=".25"/><circle cx="158" cy="50" r="3.8" fill="currentColor" opacity=".25"/></g><g><circle cx="171" cy="32" r="13" fill="${f('paper')}"/><text x="171" y="38.5" text-anchor="middle" font-family="Readex Pro, sans-serif" font-weight="700" font-size="17" fill="${P.indigo[2]}">?</text></g>`;
      case 'drop': return `<path d="M54 52C58.5 58.5 61 63 61 66.5C61 70.4 57.9 73.4 54 73.4C50.1 73.4 47 70.4 47 66.5C47 63 49.5 58.5 54 52Z" fill="${f('sky')}"/><ellipse cx="51.6" cy="65" rx="1.6" ry="2.6" fill="#fff" opacity=".7"/>`;
      case 'confetti': return [[30, 30, s, 0], [58, 14, c, 0.4], [146, 16, j, 0.9], [172, 40, i, 0.2], [44, 60, i, 1.3], [160, 70, s, 1.7], [100, 8, c, 2.1], [128, 30, gold, 1.1], [18, 92, j, 0.6], [182, 98, c, 1.5]]
        .map(([x, y, col, d], k) => (k % 3 ? `<rect class="fx-conf" style="animation-delay:${d}s" x="${x}" y="${y}" width="6" height="9" rx="1.5" fill="${col}" transform="rotate(${k * 37} ${x} ${y})"/>` : `<circle class="fx-conf" style="animation-delay:${d}s" cx="${x}" cy="${y}" r="3.4" fill="${col}"/>`)).join('');
      case 'confetti-calm': return [[34, 34, gold, 0], [166, 30, i, 0.7], [150, 66, gold, 1.4], [48, 70, '#fff', 2]].map(([x, y, col, d]) => sparkle(x, y, 5, col, 'fx-tw')).join('');
      case 'hello': return sparkle(152, 30, 6, gold) + sparkle(166, 50, 3.6, j) + sparkle(40, 44, 4, c);
      case 'zz': return [[146, 44, 9, 0], [158, 30, 11, 0.9], [171, 15, 13, 1.8]].map(([x, y, sz, d]) => `<text class="fx-zz" style="animation-delay:${d}s" x="${x}" y="${y}" font-family="Readex Pro, sans-serif" font-weight="700" font-size="${sz}" fill="${P.indigo[0]}" opacity=".85">z</text>`).join('');
      case 'calm': return sparkle(162, 40, 4, P.sky[0], 'fx-tw') + sparkle(38, 56, 3, P.sky[0], 'fx-tw');
      default: return '';
    }
  }

  function draw(kind, mood) {
    const C = EMA.CHARS[kind] || EMA.CHARS.g9f;
    const M = MOODS[mood] || MOODS.idle;
    const girl = C.sex === 'f', sk = C.skin, top = C.top, T = P[top];
    const fxKind = M.fx && (C.lively ? M.fx : CALM[M.fx] || M.fx);
    const backArms = (M.back || []).map((s) => arm(down[s], top, sk, null)).join('');
    const frontArms = (M.front || []).map(([s, d, h, cls]) => arm(d, top, sk, h, cls)).join('');
    const props = (M.prop ? PROPS[M.prop]() : '') + (M.prop2 ? PROPS[M.prop2]() : '');
    const face = girl
      ? 'M100 46C123 46 137 63 137 86C137 109 121 125 100 125C79 125 63 109 63 86C63 63 77 46 100 46Z'
      : 'M100 38C127 38 143 58 143 84C143 110 125 128 100 128C75 128 57 110 57 84C57 58 73 38 100 38Z';
    const torso = 'M40 202C40 168 56 144 84 137Q100 134 116 137C144 144 160 168 160 202Z';

    /* garment */
    let body = `<path d="${torso}" fill="${f(top)}"/><path d="M146 160C152 172 156 186 156 202H134C140 188 144 174 146 160Z" fill="${T[2]}" opacity=".35"/><path d="M58 158C66 148 76 142 88 140C76 146 68 152 62 162Z" fill="#fff" opacity=".22"/>`;
    if (kind === 'g9m') body += `<path d="M93 141L91 166M107 141L109 166" stroke="${P.cream[1]}" stroke-width="2.4" stroke-linecap="round"/><rect x="88.6" y="164" width="4.6" height="7" rx="2.3" fill="${P.saffron[1]}"/><rect x="106.8" y="164" width="4.6" height="7" rx="2.3" fill="${P.saffron[1]}"/><path d="M66 196Q100 182 134 196" fill="none" stroke="${T[3]}" stroke-width="2" opacity=".45"/>`;
    if (kind === 'bacm') body += `<path d="M85 137L100 158L115 137Z" fill="${f('paper', 'v')}"/><path d="M85 137L100 152L93 157L80.5 141Z" fill="${f('paper', 'd')}"/><path d="M115 137L100 152L107 157L119.5 141Z" fill="${P.paper[1]}"/><path d="M83 137L100 161L117 137" fill="none" stroke="${T[3]}" stroke-width="3.2" stroke-linejoin="round"/><path d="M60 194h80" stroke="${T[3]}" stroke-width="1.6" opacity=".35"/>`;
    if (kind === 'g9f') body += `<path d="M44 196Q100 188 156 196" fill="none" stroke="${P.cream[1]}" stroke-width="3" opacity=".8"/>`;
    if (kind === 'bacf') body += `<circle cx="100" cy="188" r="2.6" fill="${P.brass[1]}"/><circle cx="100" cy="198" r="2.6" fill="${P.brass[1]}"/><path d="M84 176L94 202M116 176L106 202" stroke="${T[3]}" stroke-width="1.8" opacity=".5"/>`;

    let head = '';
    if (girl) {
      const H = P[C.hijab];
      body += `<path d="M62 118C52 130 49 144 50 158C64 168 82 173 100 174C118 173 136 168 150 158C151 144 148 130 138 118Z" fill="${f(C.hijab)}"/>
        <path d="M80 140Q85 156 84 171M120 140Q115 156 116 171" fill="none" stroke="${H[3]}" stroke-width="2" opacity=".2" stroke-linecap="round"/><path d="M55 148C58 138 62 131 68 126C64 135 61 143 60 154Z" fill="#fff" opacity=".2"/>
        <ellipse cx="100" cy="133" rx="30" ry="5" fill="${H[3]}" opacity=".2"/>`;
      head += `<path d="M100 32C131 32 148 55 147 86C146.5 103 143 115 138 124C127 132 114 135 100 135C86 135 73 132 62 124C57 115 53.5 103 53 86C52 55 69 32 100 32Z" fill="${f(C.hijab)}"/>
        <path d="M68 55C76 42 88 36 100 36C89 40.5 79 48 72 61Z" fill="#fff" opacity=".3"/><path d="M138 70C143.5 84 143.5 103 136 120C139.5 103 139.5 86 134 74Z" fill="${H[3]}" opacity=".25"/>
        <path d="${face}" fill="${f(sk)}"/>
        <path d="${face}" fill="none" stroke="#8A4A30" stroke-width="6" opacity=".16"/><path d="${face}" fill="none" stroke="${H[1]}" stroke-width="3.4"/>
        <path d="M67.5 66C75 52 87 47.5 100 47.5C113 47.5 125 52 132.5 66C122 59.5 111 56.5 100 56.5C89 56.5 78 59.5 67.5 66Z" fill="${C.band === 'cream' ? P.cream[1] : H[0]}"/>
        <circle cx="72" cy="124" r="2.6" fill="${P.brass[1]}"/>`;
    } else {
      head += (kind === 'g9m' ? `<path d="M74 137C76 124 124 124 126 137C118 148 82 148 74 137Z" fill="${T[3]}"/><path d="M78 135C82 128 118 128 122 135" fill="none" stroke="${T[0]}" stroke-width="2" opacity=".45"/>` : '')
        + `<ellipse cx="100" cy="140" rx="24" ry="6" fill="${T[3]}" opacity=".3"/><path d="M88 114H112L113 139Q100 146 87 139Z" fill="${f(sk, 'v')}"/><ellipse cx="100" cy="124" rx="13" ry="5" fill="${P[sk][2]}" opacity=".55"/>`
        + `<ellipse cx="57" cy="88" rx="7" ry="10" fill="${f(sk)}"/><ellipse cx="57.5" cy="88.5" rx="3.4" ry="6" fill="${P[sk][2]}" opacity=".5"/><ellipse cx="143" cy="88" rx="7" ry="10" fill="${f(sk)}"/><ellipse cx="142.5" cy="88.5" rx="3.4" ry="6" fill="${P[sk][2]}" opacity=".5"/>`
        + `<path d="${face}" fill="${f(sk)}"/><path d="M132 104C126 120 112 128 100 128C112 124 125 116 132 104Z" fill="${P[sk][2]}" opacity=".4"/>`;
      const hr = P[C.hair];
      head += C.style === 'tousled'
        ? `<path d="M54 88C48 56 66 30 100 29C134 29 152 52 146 88C143 80 140 72 135 66C129 74 118 77 108 72C104 78 94 80 86 75C80 80 70 80 63 74C59 78 56 83 54 88Z" fill="${f(C.hair)}"/><path d="M95 31C99 22 110 19 117 23C110 24.5 105.5 28 103.5 32.5Z" fill="${hr[1]}"/><path d="M58 78C58 86 59 92 61 97H64.5C63.2 91 62.5 85 62.5 78Z" fill="${hr[1]}"/><path d="M142 78C142 86 141 92 139 97H135.5C136.8 91 137.5 85 137.5 78Z" fill="${hr[1]}"/><path d="M71 47C79 38 91 34.5 102 35.5C92 39.5 82 45 76 53Z" fill="#fff" opacity=".2"/>`
        : `<path d="M56 86C52 58 70 34 100 33C130 33 148 54 144 86C141 76 137 68 130 62C118 66 100 64 86 57C76 62 64 72 56 86Z" fill="${f(C.hair)}"/><path d="M84 58C92 45 112 38 133 47C122 45 106 47 96 57Z" fill="${hr[0]}" opacity=".55"/><path d="M58 80C58 87 59 92 61 96H64C63 91 62.5 86 62.5 80Z" fill="${hr[1]}"/><path d="M142 80C142 87 141 92 139 96H136C137 91 137.5 86 137.5 80Z" fill="${hr[1]}"/>`;
    }
    /* features */
    const lk = M.look || [0, 0];
    const eyeMode = M.eye;
    head += `<g style="--ch-skin:${P[sk][1]}">${eye(84, 88, eyeMode, girl, lk)}${eye(116, 88, eyeMode, girl, lk)}</g>`;
    const [bl, br] = BROWS[M.brow] || BROWS.normal;
    const browC = girl ? P.hair2[1] : P[C.hair][1];
    head += `<path d="${bl}" fill="none" stroke="${browC}" stroke-width="${girl ? 2.8 : 3.4}" stroke-linecap="round"/><path d="${br}" fill="none" stroke="${browC}" stroke-width="${girl ? 2.8 : 3.4}" stroke-linecap="round"/>`;
    head += `<path d="M97.6 98.5Q100 101.8 102.4 98.5" fill="none" stroke="${P[sk][3]}" stroke-width="2.2" stroke-linecap="round" opacity=".7"/><circle cx="99" cy="95" r="1.3" fill="#fff" opacity=".5"/>`;
    head += `<ellipse cx="76" cy="104" rx="8" ry="5" fill="#F2907C" opacity="${C.lively ? 0.42 : 0.26}"/><ellipse cx="124" cy="104" rx="8" ry="5" fill="#F2907C" opacity="${C.lively ? 0.42 : 0.26}"/>`;
    head += MOUTHS[M.mouth] || MOUTHS.smile;
    if (C.glasses) head += `<g fill="none" stroke="${P.ink[1]}" stroke-width="2.5"><rect x="71.5" y="78" width="25" height="20.5" rx="9"/><rect x="103.5" y="78" width="25" height="20.5" rx="9"/><path d="M96.5 86Q100 83.5 103.5 86M71.5 85.5L59 83M128.5 85.5L141 83"/></g><rect x="72.7" y="79.2" width="22.6" height="18.1" rx="8" fill="#fff" opacity=".1"/><rect x="104.7" y="79.2" width="22.6" height="18.1" rx="8" fill="#fff" opacity=".1"/><path d="M77 93L84 82M109 93L116 82" stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".55"/>`;

    const bodyOut = girl ? body.replace('<path d="M62 118', backArms + '<path d="M62 118') : body + backArms;
    return `<g class="ch-body">${bodyOut}<g class="ch-head"${M.head ? ` transform="${M.head}"` : ''}>${head}</g>${props}${frontArms}</g>${fxKind ? `<g class="ch-fx">${fx(fxKind, C.lively)}</g>` : ''}`;
  }

  /* the earlier vector drawing, kept as a fallback and for print */
  EMA.charSVG = (kind, mood = 'idle', o = {}) => {
    const k = EMA.CHARS[kind] ? kind : 'g9f';
    const m = MOODS[mood] ? mood : EMA.MOOD_ALIAS[mood] || 'idle';
    const vb = o.crop === 'bust' ? '36 20 128 128' : '0 0 200 200';
    return EMA.svg(vb, draw(k, m), { size: o.size || 120, cls: `ch ch-${k} m-${m} ${o.anim === false ? 'still' : ''} ${o.cls || ''}`, label: o.label });
  };

  /* L3.3: characters are real 3D renders (tools/char3d.html → assets/chars/<kind>-<mood>.webp, 720 px, transparent).
     The light effects (sparkles, question mark, confetti) stay vector and sit on top, so they animate cheaply.
     Compose: the same bitmaps as WebP drawables; motion = the keyframes below as Animatable springs. */
  EMA.CHAR_BASE = (document.currentScript && document.currentScript.src.replace(/js\/art-char\.js.*$/, '')) || '';
  if (!document.getElementById('ema-ch3')) {
    const st = document.createElement('style'); st.id = 'ema-ch3';
    st.textContent = `
    .ch3.ch.m-correct,.ch3.ch.m-success,.ch3.ch.m-cheer{animation:none}
    .ch3{position:relative;display:inline-block;width:var(--s);height:var(--s);aspect-ratio:1/1;flex:none;vertical-align:middle;line-height:0}
    .ch3-in{position:absolute;inset:0;overflow:hidden;border-radius:inherit}
    .ch3 img{display:block;width:100%;height:100%;max-width:none;user-select:none;-webkit-user-drag:none;pointer-events:none;transform-origin:50% 92%;animation:ch3-breathe 4.4s ease-in-out infinite}
    .ch3.bust img{width:156%;height:156%;margin:-8% 0 0 -28%}
    .ch3-fx{position:absolute;inset:0;width:100%;height:100%;overflow:visible;pointer-events:none;color:var(--ink-3,#8b95a1)}
    .ch3 .fx-tw{transform-box:fill-box;transform-origin:center;animation:a-twinkle 1.8s ease-in-out infinite}
    .ch3 .fx-tw:nth-of-type(2n){animation-delay:.5s}.ch3 .fx-tw:nth-of-type(3n){animation-delay:1s}
    .ch3 .fx-conf{transform-box:fill-box;transform-origin:center;animation:a-fall 2.6s linear infinite}
    .ch3.m-welcome img{animation:ch3-rise .7s cubic-bezier(.34,1.4,.5,1) both,ch3-breathe 4.4s .7s ease-in-out infinite}
    .ch3.m-correct img,.ch3.m-cheer img,.ch3.m-success img,.ch3.m-achieve img{animation:ch3-pop .62s cubic-bezier(.34,1.5,.5,1) both,ch3-breathe 4.4s .62s ease-in-out infinite}
    .ch3.m-celebrate img{animation:ch3-jump 1.3s cubic-bezier(.3,.7,.4,1) infinite}
    .ch3.m-wrong img{animation:ch3-shake .55s ease-in-out both,ch3-breathe 4.4s .55s ease-in-out infinite}
    .ch3.m-think img{animation:ch3-tilt 4.6s ease-in-out infinite}
    .ch3.m-rest img{animation-duration:6s}
    .ch3.calm img{animation-duration:6s}
    .ch3.calm.m-celebrate img{animation:ch3-pop .7s cubic-bezier(.34,1.3,.5,1) both}
    @keyframes ch3-breathe{0%,100%{transform:translateY(0) scale(1)}50%{transform:translateY(-1%) scale(1.012,.994)}}
    @keyframes ch3-pop{0%{transform:scale(.86) translateY(4%)}60%{transform:scale(1.04) translateY(-1%)}100%{transform:none}}
    @keyframes ch3-rise{0%{transform:translateY(10%);opacity:0}100%{transform:none;opacity:1}}
    @keyframes ch3-jump{0%,100%{transform:translateY(0)}30%{transform:translateY(-6%) scale(1.02,.98)}55%{transform:translateY(0) scale(1.03,.97)}70%{transform:translateY(-1.5%)}}
    @keyframes ch3-shake{0%,100%{transform:none}20%{transform:translateX(-3%) rotate(-2deg)}45%{transform:translateX(2.5%) rotate(1.5deg)}70%{transform:translateX(-1.5%)}}
    @keyframes ch3-tilt{0%,100%{transform:rotate(0)}50%{transform:rotate(-1.6deg)}}
    .ch3.still img,.ch3.still *,html[data-motion="reduced"] .ch3 img,html[data-motion="reduced"] .ch3 *{animation:none!important}
    @media (prefers-reduced-motion:reduce){.ch3 img,.ch3 *{animation:none!important}}`;
    document.head.appendChild(st);
  }
  /* L3.4 · Grade 9 (Leen, Yazan) are the approved art, cut out of their approved pose sheets (waving, thinking,
     studying, celebrating, neutral, 3/4, walking) at the scale of their videos (tools/g9_cutout.py): one real pose per state, same scale and pivot, nothing redrawn. A state = frame + motion + light effects + an
     optional prop from the illustration library. Motion moves the whole figure only (translate, small rotate,
     uniform scale): no squash, no morphing, no limb animation. BAC renders are untouched by everything below.
     Compose: WebP drawables (360 px for small sizes, 720 px otherwise); each keyframe maps to one Animatable. */
  const PROP = { achieve: 'trophy' };   /* study / focus: the approved poses already hold the book */
  /* a light effect for every state that had none, and a soft glow behind the figure (never on small avatars) */
  const PFX = { welcome: 'hello', rest: 'zz', focus: 'calm' };
  const GLOW = { welcome: P.jade[0], cheer: P.saffron[1], correct: P.jade[0], success: P.brass[1], celebrate: P.brass[1], achieve: P.brass[1], focus: P.sky[0], study: P.sky[0], retry: P.saffron[1], rest: P.indigo[0] };
  /* L3.5 · BAC (Karim, Salma): cut out of their approved pose sheets (wave, confident, thinking, book, reading, celebration,
     walking) at the scale of their videos (tools/bac_cutout.py), one real pose per state, the same mapping as Grade 9. They are
     calm: BAC colours (indigo, brass) for the glow, fainter and slower, the calm effects (one spark, soft sparkles for
     confetti), and no hop loops: a pop, then breathing. Same scale, pivot, preloading, off-screen pause as Grade 9. */
  /* L3.6 · pose hits: a state is played as a short sequence of two approved poses, the way limited animation does it.
     The lead pose shows first, the figure dips a little (anticipation), the state's pose replaces it at the lowest point
     (a 0.1 s overlap, the new pose on top so the body never thins out), then it rises past its rest point and settles
     (overshoot), and the state's own loop starts. Only on full figures of 72 px and more; avatars and Reduced Motion
     show the state's pose directly (the lead image is hidden unless animated). Compose: two Images + one Animatable. */
  const LEAD = { welcome: 'idle', think: 'idle', study: 'idle', focus: 'study', cheer: 'idle', correct: 'idle', retry: 'idle', achieve: 'idle', success: 'cheer', celebrate: 'cheer' };
  const LEAD_SKIP = { g9m: { focus: 1 } };   /* Yazan studies and focuses with the same pose: nothing to sequence */
  const GLOW_CALM = { welcome: P.indigo[0], cheer: P.brass[1], correct: P.indigo[0], success: P.brass[1], celebrate: P.brass[1], achieve: P.brass[1], focus: P.indigo[0], study: P.indigo[0], retry: P.brass[0], rest: P.indigo[0] };
  if (!document.getElementById('ema-ch3p')) {
    const st = document.createElement('style'); st.id = 'ema-ch3p';
    st.textContent = `
    .ch3.photo .ch3-in{animation:ch3p-in .32s ease-out both}
    .ch3.photo img{transform-origin:50% 100%;animation:ch3p-breathe 4.6s ease-in-out infinite}
    .ch3.photo.bust img{position:absolute;left:-55%;top:-4%;width:210%;height:210%;margin:0}
    .ch3-mv{position:absolute;inset:0;transform-origin:50% 100%}
    .ch3.photo.seq .ch3-mv img{position:absolute;inset:0}
    .ch3.photo img.ch3-from{opacity:0}
    .ch3.photo.seq .ch3-mv{animation:ch3p-hit .95s ease-in-out both}
    .ch3.photo.seq.calm .ch3-mv{animation:ch3p-hitc 1.05s ease-in-out both}
    .ch3.photo.seq img.ch3-from{animation:ch3p-out .01s .4s steps(1,end) both}
    .ch3.photo.seq.m-welcome img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-hello 2.2s .95s ease-in-out 1,ch3p-breathe 4.6s 3.15s ease-in-out infinite}
    .ch3.photo.seq.m-study img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-nod 3.6s .95s ease-in-out infinite}
    .ch3.photo.seq.m-focus img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-breathe 6.5s .95s ease-in-out infinite}
    .ch3.photo.seq.m-think img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-tilt 5s .95s ease-in-out infinite}
    .ch3.photo.seq.m-cheer img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-hop 1.6s .95s ease-in-out 2,ch3p-breathe 4.6s 4.15s ease-in-out infinite}
    .ch3.photo.seq.m-correct img.ch3-to,.ch3.photo.seq.m-success img.ch3-to,.ch3.photo.seq.m-achieve img.ch3-to,.ch3.photo.seq.m-retry img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-breathe 4.6s .95s ease-in-out infinite}
    .ch3.photo.seq.m-celebrate img.ch3-to{animation:ch3p-tin .01s .4s steps(1,end) both,ch3p-hop 1.3s .95s cubic-bezier(.3,.7,.4,1) infinite}
    .ch3.photo.seq.calm.m-welcome img.ch3-to{animation:ch3p-tin .01s .44s steps(1,end) both,ch3p-hello 2.6s 1.05s ease-in-out 1,ch3p-breathe 5.6s 3.65s ease-in-out infinite}
    .ch3.photo.seq.calm.m-cheer img.ch3-to,.ch3.photo.seq.calm.m-celebrate img.ch3-to,.ch3.photo.seq.calm.m-correct img.ch3-to,.ch3.photo.seq.calm.m-success img.ch3-to,.ch3.photo.seq.calm.m-achieve img.ch3-to,.ch3.photo.seq.calm.m-retry img.ch3-to{animation:ch3p-tin .01s .44s steps(1,end) both,ch3p-breathe 5.6s 1.05s ease-in-out infinite}
    .ch3.photo.seq.calm.m-study img.ch3-to{animation:ch3p-tin .01s .44s steps(1,end) both,ch3p-nod 4.4s 1.05s ease-in-out infinite}
    .ch3.photo.seq.calm.m-think img.ch3-to{animation:ch3p-tin .01s .44s steps(1,end) both,ch3p-tilt 6s 1.05s ease-in-out infinite}
    .ch3.photo.seq.calm.m-focus img.ch3-to{animation:ch3p-tin .01s .44s steps(1,end) both,ch3p-breathe 7s 1.05s ease-in-out infinite}
    .ch3.photo.seq.calm img.ch3-from{animation:ch3p-out .01s .44s steps(1,end) both}
    .ch3.photo.seq .ch3-fx{transform-origin:50% 40%;animation:ch3p-fxin .5s .4s cubic-bezier(.3,1.4,.5,1) both}
    .ch3.photo.seq .ch3-prop{animation-delay:.6s}
    .ch3.photo.m-idle:not(.bust) .ch3-mv{animation:ch3p-shift 7.3s ease-in-out infinite}
    .ch3.photo.calm.m-idle:not(.bust) .ch3-mv{animation-duration:9.1s}
    .ch3.photo.m-welcome img{animation:ch3p-rise .7s cubic-bezier(.3,1.25,.5,1) both,ch3p-hello 2.2s .7s ease-in-out 1,ch3p-breathe 4.6s 2.9s ease-in-out infinite}
    .ch3.photo.m-study img{animation:ch3p-nod 3.6s ease-in-out infinite}
    .ch3.photo.m-focus img{animation:ch3p-breathe 6.5s ease-in-out infinite}
    .ch3.photo.m-think img{animation:ch3p-tilt 5s ease-in-out infinite}
    .ch3.photo.m-cheer img{animation:ch3p-pop .6s cubic-bezier(.34,1.5,.5,1) both,ch3p-hop 1.6s .6s ease-in-out 2,ch3p-breathe 4.6s 3.8s ease-in-out infinite}
    .ch3.photo.m-correct img,.ch3.photo.m-success img{animation:ch3p-pop .6s cubic-bezier(.34,1.5,.5,1) both,ch3p-breathe 4.6s .6s ease-in-out infinite}
    .ch3.photo.m-wrong img{animation:ch3p-shake .6s ease-in-out both,ch3p-breathe 5.5s .6s ease-in-out infinite}
    .ch3.photo.m-retry img{animation:ch3p-nudge .7s cubic-bezier(.3,1.3,.5,1) both,ch3p-breathe 4.6s .7s ease-in-out infinite}
    .ch3.photo.m-celebrate img{animation:ch3p-hop 1.3s cubic-bezier(.3,.7,.4,1) infinite}
    .ch3.photo.m-achieve img{animation:ch3p-rise .8s cubic-bezier(.3,1.2,.5,1) both,ch3p-breathe 4.6s .8s ease-in-out infinite}
    .ch3.photo.m-rest img{animation:ch3p-sway 7s ease-in-out infinite}
    .ch3-prop{position:absolute;right:1%;bottom:3%;width:34%;height:34%;line-height:0;pointer-events:none;animation:ch3p-prop .5s .25s cubic-bezier(.3,1.4,.5,1) both}
    .ch3-prop .art{width:100%!important;height:100%!important}
    .ch3-glow{position:absolute;inset:4% 6% 16%;border-radius:50%;background:radial-gradient(closest-side,color-mix(in srgb,var(--g) 46%,transparent),transparent);opacity:.55;pointer-events:none;animation:ch3p-glow 3.4s ease-in-out infinite}
    .ch3 .fx-zz{transform-box:fill-box;transform-origin:center;animation:ch3p-zz 2.7s ease-in-out infinite}
    .ch3.ch3-off,.ch3.ch3-off *{animation-play-state:paused!important}
    .ch3.photo.calm.m-idle img{animation-duration:5.6s}
    .ch3.photo.calm.m-cheer img,.ch3.photo.calm.m-celebrate img{animation:ch3p-pop .6s cubic-bezier(.34,1.5,.5,1) both,ch3p-breathe 5.6s .6s ease-in-out infinite}
    .ch3.photo.calm.m-welcome img{animation:ch3p-rise .7s cubic-bezier(.3,1.25,.5,1) both,ch3p-hello 2.6s .7s ease-in-out 1,ch3p-breathe 5.6s 3.3s ease-in-out infinite}
    .ch3.photo.calm.m-study img{animation-duration:4.4s}.ch3.photo.calm.m-think img{animation-duration:6s}.ch3.photo.calm.m-focus img{animation-duration:7s}.ch3.photo.calm.m-rest img{animation-duration:8s}
    .ch3.photo.calm .ch3-glow{animation:ch3p-glowc 4.6s ease-in-out infinite;opacity:.32}
    @keyframes ch3p-glowc{0%,100%{opacity:.26;transform:scale(.97)}50%{opacity:.42;transform:scale(1.01)}}
    @keyframes ch3p-glow{0%,100%{opacity:.38;transform:scale(.96)}50%{opacity:.62;transform:scale(1.02)}}
    @keyframes ch3p-zz{0%{opacity:0;transform:translate(0,30%)}30%{opacity:.85}100%{opacity:0;transform:translate(30%,-60%)}}
    @keyframes ch3p-in{from{opacity:0}to{opacity:1}}
    @keyframes ch3p-hit{0%{transform:none}38%{transform:translateY(1.5%) scale(.986)}62%{transform:translateY(-1.4%) scale(1.012)}82%{transform:translateY(.3%) scale(.998)}100%{transform:none}}
    @keyframes ch3p-hitc{0%{transform:none}38%{transform:translateY(1%) scale(.992)}64%{transform:translateY(-.8%) scale(1.006)}100%{transform:none}}
    @keyframes ch3p-out{from{opacity:1}to{opacity:0}}
    @keyframes ch3p-tin{from{opacity:0}to{opacity:1}}
    @keyframes ch3p-fxin{from{opacity:0;transform:scale(.6)}to{opacity:1;transform:none}}
    @keyframes ch3p-shift{0%,100%{transform:none}30%{transform:rotate(-.45deg) translateX(-.3%)}70%{transform:rotate(.4deg) translateX(.3%)}}
    @keyframes ch3p-breathe{0%,100%{transform:translateY(0)}50%{transform:translateY(-.8%)}}
    @keyframes ch3p-rise{0%{transform:translateY(8%);opacity:0}100%{transform:none;opacity:1}}
    @keyframes ch3p-hello{0%,100%{transform:rotate(0)}30%{transform:rotate(-1.8deg)}65%{transform:rotate(1.2deg)}}
    @keyframes ch3p-nod{0%,100%{transform:translateY(0)}45%{transform:translateY(.9%) rotate(.4deg)}}
    @keyframes ch3p-tilt{0%,100%{transform:rotate(0)}50%{transform:rotate(-1.8deg) translateY(-.5%)}}
    @keyframes ch3p-pop{0%{transform:scale(.9) translateY(4%);opacity:.4}60%{transform:scale(1.03) translateY(-1%);opacity:1}100%{transform:none}}
    @keyframes ch3p-hop{0%,100%{transform:translateY(0)}35%{transform:translateY(-5.5%)}60%{transform:translateY(0)}75%{transform:translateY(-1.2%)}}
    @keyframes ch3p-shake{0%,100%{transform:none}20%{transform:translateX(-2.5%) rotate(-1.5deg)}45%{transform:translateX(2%) rotate(1deg)}70%{transform:translateX(-1%)}}
    @keyframes ch3p-nudge{0%{transform:translateY(3%) scale(.97)}60%{transform:translateY(-1.5%) scale(1.02)}100%{transform:none}}
    @keyframes ch3p-sway{0%,100%{transform:rotate(0) translateY(0)}50%{transform:rotate(.9deg) translateY(-.5%)}}
    @keyframes ch3p-prop{0%{transform:translateY(18%) scale(.7);opacity:0}100%{transform:none;opacity:1}}
    html[data-motion="reduced"] .ch3-prop,html[data-motion="reduced"] .ch3-prop *{animation:none!important}
    @media (prefers-reduced-motion:reduce){.ch3-prop,.ch3-prop *{animation:none!important}}`;
    document.head.appendChild(st);
  }
  /* L3.7 · motion library: real motion filmed by the owner (four videos), cut out frame by frame
     (tools/clip_cutout.py), one clip per gesture, same scale and pivot as the stills. Per kind, so another character
     gets its own library later without touching this code; a kind without clips keeps its poses.
       ms = length, peak = when the gesture lands (the state's light effects and prop appear there, once);
       end: 'back' = ends in neutral, then the figure goes back to idle (a 180 ms crossfade between two neutral
       frames, so nothing jumps; the state's effects fade out with it), 'hold' = stays on its last frame (book
       clips: the book has no filmed way in or out), 'loop' = plays on and on; tall = extra canvas above the square
       (fraction of its side) for the jump, which leaves the square; fx:false = the motion says it, no effects.
     Idle plays its filmed idle, holds 4-8 s, plays again (a blink now and then, never a mechanical loop).
     CLIP_FOR maps the existing states to clips; a list = variants taken in turn. The state's still stays the fallback
     (Reduced Motion, avatars under 72 px, busts, anim:false, a browser that cannot play it). One clip plays per
     figure: a new state replaces the element, so motions and effects never stack.
     Format: WebM VP9 with alpha where it plays (small, pausable), animated WebP otherwise (Safari: plays once, holds);
     fetched once as a Blob, so a replay never hits the network. Plays only while on screen (paused off screen).
     Compose: the frames re-encoded as animated WebP for AnimatedImageDrawable (API 28+), the still below it. */
  EMA.CLIPS = {
    g9m: {
      idle: { ms: 1917, peak: 0, end: 'back', ar: 'السكون الطبيعي', en: 'Natural idle' },
      wave: { ms: 1417, peak: 583, end: 'back', ar: 'التلويح للترحيب والوداع', en: 'Wave hello / goodbye' },
      open: { ms: 2375, peak: 917, end: 'back', ar: 'فتح الذراعين', en: 'Open arms' },
      explain: { ms: 4625, peak: 1500, end: 'back', ar: 'الشرح باليدين', en: 'Explaining' },
      read: { ms: 2208, peak: 0, end: 'hold', ar: 'القراءة وتقليب الصفحة', en: 'Reading, page turn' },
      write: { ms: 1000, peak: 0, end: 'loop', ar: 'الكتابة والتركيز', en: 'Writing, focus' },
      think: { ms: 917, peak: 333, end: 'hold', ar: 'التفكير', en: 'Thinking' },
      eureka: { ms: 917, peak: 375, end: 'hold', ar: 'وجدتُها', en: 'Eureka' },
      thumbs: { ms: 2083, peak: 708, end: 'back', ar: 'رفع الإبهام', en: 'Thumbs up' },
      clap: { ms: 2750, peak: 1000, end: 'back', ar: 'التصفيق', en: 'Clapping' },
      jump: { ms: 2333, peak: 875, end: 'back', tall: 120 / 720, ar: 'القفز والاحتفال', en: 'Jump, celebrate' },
      reassure: { ms: 3958, peak: 1583, end: 'back', ar: 'المواساة بفتح الكفين', en: 'Reassurance' },
      point: { ms: 1875, peak: 625, end: 'back', ar: 'الإشارة بالإصبع', en: 'Pointing' },
      walk: { ms: 2500, peak: 1417, end: 'back', ar: 'المشي والتوقف', en: 'Walk and stop' },
      time: { ms: 1792, peak: 708, end: 'back', ar: 'النظر إلى الساعة', en: 'Checking the time' },
      stretch: { file: 'relax', partial: true, ms: 667, peak: 0, end: 'back', fx: false, ar: 'الاسترخاء بعد التمدد', en: 'Relaxing after the stretch' },
    },
  };
  /* L3.11 · Leen, Karim and Salma: filmed motion from the owner's final full-body videos (tools/char_clips.py), the
     same pipeline, size and pivot as Yazan's clips. Each video is one continuous take, so a gesture is cut at the
     slowest frames around it and the player crossfades in and out (Karim: to his filmed idle; Leen and Salma, who
     have no filmed idle: to their approved idle still). What none of the videos shows (reassure, listen, read,
     stretch; Leen's thumbs-up; Leen's and Salma's idle) keeps the motion plan below (EMA.PLAN). */
  Object.assign(EMA.CLIPS, {
    g9f: {
      wave: { ms: 750, peak: 458, end: 'back', ar: 'التلويح للترحيب والوداع', en: 'Wave hello / goodbye' },
      point: { ms: 1375, peak: 458, end: 'back', ar: 'الإشارة والتوجيه', en: 'Pointing & guidance' },
      clap: { ms: 667, peak: 208, end: 'back', ar: 'التصفيق', en: 'Clapping' },
      explain: { ms: 875, peak: 250, end: 'back', ar: 'الشرح بالكفّين', en: 'Explaining' },
      write: { ms: 875, peak: 0, end: 'loop', ar: 'الكتابة والتركيز', en: 'Writing, focus' },
      think: { ms: 333, peak: 208, end: 'hold', partial: true, note: { ar: 'لحظة قصيرة: القلم عند الذقن والدفتر في اليد، قبل أن يختفي الدفتر في الفيديو', en: 'A short moment: pen at the chin, notebook in hand, before the notebook vanishes in the video' }, ar: 'التفكير', en: 'Thinking' },
      eureka: { ms: 583, peak: 125, end: 'hold', partial: true, note: { ar: 'تبدأ والإصبع مرفوع: لحظة رفعه ضاعت مع اختفاء الدفتر في الفيديو', en: 'Starts with the finger already up: the raise was lost where the notebook vanishes in the video' }, ar: 'وجدتُها', en: 'Eureka' },
      time: { ms: 792, peak: 167, end: 'back', ar: 'النظر إلى الساعة', en: 'Checking the time' },
      walk: { ms: 1208, peak: 625, end: 'back', ar: 'المشي والتوقف', en: 'Walk and stop' },
      jump: { ms: 1000, peak: 500, end: 'back', tall: 96 / 720, ar: 'القفز والاحتفال', en: 'Jump, celebrate' },
    },
    bacm: {
      idle: { ms: 1667, peak: 0, end: 'back', partial: true, note: { ar: 'ثانية من السكون الفعلي في بداية الفيديو، تُعاد ذهابًا وإيابًا', en: 'One second of real stillness from the start of the video, played forth and back' }, ar: 'السكون الطبيعي', en: 'Natural idle' },
      wave: { ms: 417, peak: 292, end: 'back', ar: 'التلويح للترحيب والوداع', en: 'Wave hello / goodbye' },
      point: { ms: 708, peak: 333, end: 'back', ar: 'الإشارة والتوجيه', en: 'Pointing & guidance' },
      thumbs: { ms: 458, peak: 125, end: 'back', ar: 'رفع الإبهام', en: 'Thumbs up' },
      clap: { ms: 417, peak: 125, end: 'back', ar: 'التصفيق', en: 'Clapping' },
      explain: { ms: 792, peak: 250, end: 'back', ar: 'الشرح بالكفّين', en: 'Explaining' },
      write: { ms: 792, peak: 0, end: 'loop', ar: 'الكتابة والتركيز', en: 'Writing, focus' },
      think: { ms: 375, peak: 167, end: 'hold', ar: 'التفكير', en: 'Thinking' },
      eureka: { ms: 458, peak: 125, end: 'hold', ar: 'وجدتُها', en: 'Eureka' },
      time: { ms: 958, peak: 333, end: 'back', ar: 'النظر إلى الساعة', en: 'Checking the time' },
      walk: { ms: 1167, peak: 500, end: 'back', ar: 'المشي والتوقف', en: 'Walk and stop' },
      jump: { ms: 1083, peak: 542, end: 'back', tall: 96 / 720, ar: 'القفز والاحتفال', en: 'Jump, celebrate' },
    },
    bacf: {
      wave: { ms: 875, peak: 458, end: 'back', ar: 'التلويح للترحيب والوداع', en: 'Wave hello / goodbye' },
      point: { ms: 750, peak: 375, end: 'back', ar: 'الإشارة والتوجيه', en: 'Pointing & guidance' },
      thumbs: { ms: 625, peak: 250, end: 'back', ar: 'رفع الإبهام', en: 'Thumbs up' },
      clap: { ms: 375, peak: 83, end: 'back', ar: 'التصفيق', en: 'Clapping' },
      explain: { ms: 875, peak: 333, end: 'back', ar: 'الشرح بالكفّين', en: 'Explaining' },
      write: { ms: 833, peak: 0, end: 'loop', ar: 'الكتابة والتركيز', en: 'Writing, focus' },
      think: { ms: 542, peak: 83, end: 'hold', ar: 'التفكير', en: 'Thinking' },
      eureka: { ms: 208, peak: 83, end: 'hold', partial: true, note: { ar: 'لحظة قصيرة (خُمس ثانية) قبل الانتقال إلى الساعة', en: 'A short moment (a fifth of a second) before the move to the watch' }, ar: 'وجدتُها', en: 'Eureka' },
      time: { ms: 750, peak: 167, end: 'back', ar: 'النظر إلى الساعة', en: 'Checking the time' },
      walk: { ms: 1167, peak: 458, end: 'back', ar: 'المشي والتوقف', en: 'Walk and stop' },
      jump: { ms: 1000, peak: 458, end: 'back', tall: 48 / 720, ar: 'القفز والاحتفال', en: 'Jump, celebrate' },
    },
  });
  /* L3.8 · one motion vocabulary for the four characters: the same ids, events (state) and playback for everyone;
     each character has its own assets under EMA.CLIPS[kind][id]. A character without a filmed clip for a motion
     shows the pose of that motion's state (status 'pose'); 'partial' = filmed, but part of it is unusable;
     'none' = nobody has it filmed. EMA.char(kind, state, { clip: id }) plays it, whatever the character. */
  EMA.MOTIONS = [
    { id: 'idle', state: 'idle', ar: 'السكون الطبيعي والتنفس', en: 'Natural idle & breathing' },
    { id: 'wave', state: 'welcome', ar: 'التلويح للترحيب والوداع', en: 'Welcome & goodbye wave' },
    { id: 'point', state: 'retry', ar: 'الإشارة والتوجيه', en: 'Pointing & guidance' },
    { id: 'explain', state: 'study', ar: 'التعليم والشرح', en: 'Teaching & explaining' },
    { id: 'thumbs', state: 'cheer', ar: 'رفع الإبهام للتشجيع', en: 'Thumbs-up encouragement' },
    { id: 'clap', state: 'success', ar: 'التصفيق', en: 'Clapping' },
    { id: 'reassure', state: 'wrong', ar: 'المواساة', en: 'Reassurance' },
    { id: 'listen', state: 'idle', ar: 'الإصغاء والإيماء', en: 'Attentive listening' },
    { id: 'read', state: 'study', ar: 'القراءة وتقليب الصفحة', en: 'Reading & page turning' },
    { id: 'write', state: 'focus', ar: 'الكتابة والتركيز', en: 'Writing & focus' },
    { id: 'think', state: 'think', ar: 'التفكير', en: 'Thinking' },
    { id: 'eureka', state: 'correct', ar: 'لحظة الاكتشاف', en: 'Eureka moment' },
    { id: 'stretch', state: 'rest', ar: 'التمدد والاسترخاء', en: 'Stretching & relaxation' },
    { id: 'walk', state: 'retry', ar: 'المشي والتوقف', en: 'Walking & stopping' },
    { id: 'jump', state: 'celebrate', ar: 'القفز والاحتفال', en: 'Jumping & celebration' },
    { id: 'time', state: 'focus', ar: 'النظر إلى الساعة', en: 'Checking the time' },
  ];
  EMA.motionStatus = (k, id) => {
    const c = (EMA.CLIPS[k] || {})[id]; if (c) return c.partial ? 'partial' : 'full';
    const P = (EMA.PLAN || {})[id]; if (!P || !EMA.TRACKS) return 'none';
    return typeof P.status === 'object' ? P.status[k] || P.status.all : P.status;
  };
  /* state -> clip. celebrate: the jump; time has no state of its own yet (EMA.char(k, m, { clip: 'time' })). */
  EMA.CLIP_FOR = { g9m: { idle: 'idle', welcome: ['wave', 'open'], study: ['read', 'explain'], focus: 'write', think: 'think', cheer: 'thumbs', correct: 'eureka', wrong: 'reassure', retry: ['walk', 'point'], success: 'clap', celebrate: 'jump', achieve: ['jump', 'clap'], rest: 'stretch' } };
  ['g9f', 'bacm', 'bacf'].forEach((k) => (EMA.CLIP_FOR[k] = Object.assign({}, EMA.CLIP_FOR.g9m, { welcome: 'wave' })));   // L3.11: same events; no filmed 'open'
  /* L3.10 · motion tracks: Yazan's filmed body motion as data (tools/motion_tracks.py, MediaPipe on the frames of his
     clips, 24 fps), so Leen, Karim and Salma move with the same timing, bounce, sway, lean and jump height. Per frame:
     x, y = the move of the torso (percent of the box), r = the lean (degrees); on / off = the frames where his gesture
     lands and where he lets it go (-1: none / held). A character plays a track on its WHOLE approved figure (move and
     lean, nothing deformed, nothing redrawn) and shows its own approved poses by the motion's plan (EMA.PLAN below). This is pose-to-pose animation driven by Yazan's data, not filmed motion
     of that character: the gallery says so. Same events for everyone: EMA.MOTION_FOR (Yazan's state -> motion map).
     Compose: the same arrays drive graphicsLayer(translation, rotation) and a crossfade between two drawables. */
  EMA.TRACKS = {"point":{"n":45,"pre":4,"peak":22,"up":-1,"land":-1,"x":[-0.0,-0.0,-0.1,-0.2,-0.3,-0.4,-0.5,-0.6,-0.7,-0.9,-1.1,-1.3,-1.4,-1.6,-1.7,-1.8,-1.8,-1.8,-1.9,-1.9,-1.9,-1.9,-2.0,-2.0,-2.0,-2.0,-1.9,-1.9,-1.9,-1.8,-1.7,-1.6,-1.5,-1.4,-1.3,-1.2,-1.1,-1.0,-0.9,-0.7,-0.6,-0.6,-0.5,-0.4,-0.4],"y":[0.1,0.2,0.3,0.5,0.7,1.0,1.1,1.2,1.3,1.3,1.3,1.2,1.1,1.0,0.8,0.7,0.6,0.5,0.4,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.4,0.4,0.5,0.5,0.6,0.6,0.6,0.6,0.6,0.6,0.5,0.6,0.6,0.5,0.5,0.5,0.5],"r":[0.0,-0.0,-0.2,-0.5,-0.8,-1.1,-1.3,-1.5,-1.7,-1.9,-2.2,-2.6,-2.9,-3.2,-3.3,-3.4,-3.5,-3.6,-3.7,-3.8,-3.9,-3.9,-4.0,-4.0,-3.9,-3.9,-3.9,-3.8,-3.6,-3.4,-3.2,-2.9,-2.6,-2.3,-1.9,-1.6,-1.3,-0.9,-0.6,-0.2,0.1,0.3,0.5,0.6,0.8],"on":6,"off":32},"explain":{"n":111,"pre":3,"peak":32,"up":-1,"land":-1,"x":[0.0,0.0,0.1,0.2,0.3,0.5,0.7,1.0,1.2,1.5,1.7,1.9,2.1,2.3,2.5,2.6,2.7,2.8,2.8,2.9,3.0,3.0,3.0,3.0,3.0,3.0,3.0,2.8,2.6,2.3,1.9,1.6,1.2,0.9,0.6,0.2,-0.1,-0.4,-0.6,-0.8,-0.9,-1.0,-1.0,-1.0,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.2,-1.2,-1.2,-1.1,-1.1,-1.0,-0.8,-0.6,-0.4,-0.2,-0.1,0.1,0.2,0.4,0.5,0.7,0.8,0.9,0.9,1.0,1.0,1.1,1.1,1.1,1.1,1.2,1.2,1.2,1.2,1.2,1.2,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.2,1.2,1.2,1.3,1.3,1.3,1.2,1.1,1.0,0.8,0.7,0.5,0.4,0.3,0.2,0.1,0.0,-0.0],"y":[0.1,0.2,0.4,0.6,0.7,0.8,0.9,0.9,0.7,0.6,0.5,0.6,0.6,0.7,0.7,0.7,0.8,0.9,0.9,1.0,1.0,1.1,1.1,1.1,1.1,1.0,0.8,0.7,0.5,0.4,0.3,0.3,0.4,0.4,0.5,0.6,0.7,0.8,0.9,0.9,0.9,0.9,0.9,0.9,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.9,1.0,1.1,1.1,1.0,0.9,0.8,0.7,0.7,0.7,0.7,0.7,0.8,0.8,0.9,0.9,0.9,0.9,0.9,0.9,1.0,1.0,1.0,1.0,1.0,1.0,1.0,1.0,0.9,0.9,0.9,0.9,0.9,0.9,0.9,0.9,0.9,0.9,0.9,1.0,1.0,0.9,0.9,0.9,0.9,0.8,0.7,0.6,0.5,0.4,0.4,0.4,0.4,0.4],"r":[0.0,0.1,0.1,0.2,0.3,0.6,1.0,1.4,1.7,1.8,1.8,1.9,1.9,2.1,2.2,2.3,2.3,2.3,2.2,2.2,2.2,2.2,2.2,2.2,2.3,2.5,2.7,2.8,2.7,2.5,2.4,2.4,2.4,2.5,2.5,2.4,2.3,2.2,2.0,1.9,1.8,1.8,1.8,1.9,1.9,1.9,1.9,1.9,2.0,2.0,2.0,2.0,2.0,1.9,1.7,1.3,0.7,0.2,-0.3,-0.7,-0.9,-1.1,-1.3,-1.4,-1.5,-1.6,-1.7,-1.7,-1.7,-1.8,-1.8,-1.9,-2.0,-2.1,-2.1,-2.2,-2.2,-2.2,-2.3,-2.3,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.2,-2.1,-2.1,-2.0,-1.9,-1.7,-1.5,-1.2,-0.8,-0.5,-0.2,-0.0,-0.0,-0.1,-0.1,-0.1,-0.0,0.0],"on":5,"off":96},"thumbs":{"n":50,"pre":8,"peak":24,"up":-1,"land":-1,"x":[0.0,0.1,0.2,0.3,0.4,0.5,0.6,0.8,0.9,1.1,1.2,1.3,1.4,1.3,1.3,1.3,1.3,1.3,1.2,1.2,1.2,1.2,1.2,1.1,1.1,1.1,1.1,1.2,1.2,1.2,1.2,1.2,1.3,1.3,1.3,1.3,1.3,1.4,1.3,1.2,1.1,0.9,0.8,0.6,0.5,0.4,0.3,0.2,0.1,0.0],"y":[0.0,0.0,0.0,0.1,0.1,0.2,0.3,0.4,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.4,0.4,0.4,0.3,0.3,0.3,0.2,0.2,0.2,0.2,0.3,0.3,0.3,0.4,0.4,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.4,0.4,0.3,0.2,0.1,0.1,0.0,0.0,0.0],"r":[-0.1,-0.2,-0.3,-0.4,-0.5,-0.5,-0.6,-0.8,-1.1,-1.5,-1.9,-2.3,-2.5,-2.7,-2.9,-3.0,-3.1,-3.1,-3.1,-3.1,-3.1,-3.1,-3.2,-3.2,-3.2,-3.2,-3.2,-3.2,-3.1,-3.1,-3.1,-3.1,-3.1,-3.1,-3.0,-2.9,-2.7,-2.5,-2.3,-1.9,-1.5,-1.1,-0.8,-0.6,-0.5,-0.5,-0.4,-0.3,-0.2,-0.1],"on":11,"off":38},"open":{"n":57,"pre":3,"peak":10,"up":-1,"land":-1,"x":[-0.0,-0.0,-0.1,-0.1,-0.1,-0.2,-0.2,-0.2,-0.2,-0.1,-0.1,-0.1,-0.0,-0.0,-0.1,-0.2,-0.4,-0.4,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.5,-0.4,-0.4,-0.2,-0.1,-0.0,-0.0,-0.1,-0.1,-0.1,-0.2,-0.2,-0.2,-0.2,-0.1,-0.1,-0.1,-0.0,-0.0],"y":[0.0,0.1,0.3,0.5,0.6,0.8,0.8,0.9,0.8,0.7,0.6,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.6,0.6,0.6,0.7,0.7,0.7,0.7,0.7,0.7,0.7,0.7,0.7,0.7,0.7,0.8,0.8,0.8,0.8,0.7,0.7,0.6,0.6,0.5,0.5,0.5,0.5,0.5,0.5,0.6,0.7,0.8,0.9,0.8,0.8,0.6,0.5,0.3,0.1,0.0],"r":[0.1,0.2,0.3,0.4,0.5,0.5,0.5,0.6,0.8,1.0,1.3,1.6,1.8,1.9,1.8,1.5,1.2,1.0,0.9,1.0,1.0,1.0,1.0,1.1,1.1,1.1,1.1,1.1,1.2,1.2,1.2,1.2,1.2,1.2,1.2,1.2,1.2,1.1,1.0,1.0,1.2,1.5,1.8,1.9,1.8,1.6,1.3,1.0,0.8,0.6,0.5,0.5,0.5,0.4,0.3,0.2,0.1],"on":5,"off":51},"clap":{"n":66,"pre":5,"peak":26,"up":-1,"land":-1,"x":[-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,0.0,0.0,0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.0,0.0,0.0,0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0],"y":[0.0,0.1,0.1,0.2,0.2,0.2,0.2,0.3,0.3,0.3,0.4,0.4,0.4,0.4,0.4,0.4,0.5,0.5,0.5,0.5,0.4,0.4,0.3,0.3,0.3,0.4,0.4,0.4,0.5,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.3,0.3,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.3,0.3,0.3,0.2,0.2,0.2,0.2,0.1,0.1,0.0],"r":[0.0,0.1,0.2,0.2,0.3,0.4,0.5,0.6,0.6,0.7,0.6,0.5,0.4,0.4,0.4,0.5,0.5,0.5,0.6,0.6,0.7,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.9,0.8,0.8,0.8,0.8,0.9,0.9,0.8,0.8,0.8,0.8,0.7,0.6,0.5,0.4,0.4,0.5,0.6,0.7,0.6,0.6,0.5,0.4,0.3,0.2,0.2,0.1,0.0],"on":7,"off":58},"reassure":{"n":95,"pre":5,"peak":15,"up":-1,"land":-1,"x":[-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,0.0,0.0,0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.2,-0.2,-0.2,-0.3,-0.3,-0.3,-0.4,-0.4,-0.5,-0.6,-0.6,-0.7,-0.8,-0.8,-0.8,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.8,-0.8,-0.8,-0.7,-0.6,-0.6,-0.5,-0.4,-0.4,-0.3,-0.3,-0.3,-0.2,-0.2,-0.2,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.0,0.0,0.0,0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0],"y":[0.0,0.1,0.1,0.2,0.2,0.2,0.2,0.3,0.3,0.3,0.4,0.4,0.4,0.4,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.6,0.6,0.7,0.6,0.6,0.5,0.4,0.3,0.3,0.2,0.2,0.2,0.2,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.2,0.2,0.2,0.2,0.3,0.3,0.4,0.5,0.6,0.6,0.7,0.6,0.6,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.4,0.4,0.4,0.4,0.4,0.3,0.3,0.3,0.2,0.2,0.2,0.2,0.1,0.1,0.0],"r":[0.0,0.1,0.2,0.2,0.3,0.4,0.5,0.6,0.6,0.7,0.6,0.5,0.4,0.4,0.5,0.5,0.5,0.6,0.6,0.7,0.7,0.8,0.9,0.9,1.0,1.0,1.0,1.0,1.1,1.1,1.3,1.5,1.7,1.8,1.9,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,2.0,1.9,1.8,1.7,1.5,1.3,1.1,1.1,1.0,1.0,1.0,1.0,0.9,0.9,0.8,0.7,0.7,0.6,0.6,0.5,0.5,0.5,0.4,0.4,0.5,0.6,0.7,0.6,0.6,0.5,0.4,0.3,0.2,0.2,0.1,0.0],"on":7,"off":87},"idle":{"n":46,"pre":-1,"peak":-1,"up":-1,"land":-1,"x":[-0.0,-0.1,-0.1,-0.1,-0.2,-0.2,-0.2,-0.3,-0.3,-0.4,-0.5,-0.7,-0.9,-1.1,-1.4,-1.8,-2.1,-2.5,-2.8,-3.2,-3.5,-3.8,-4.0,-4.2,-4.4,-4.5,-4.5,-4.5,-4.5,-4.4,-4.3,-4.1,-3.8,-3.4,-3.0,-2.6,-2.2,-1.9,-1.6,-1.4,-1.2,-1.1,-1.0,-0.9,-0.8,-0.8],"y":[0.0,0.0,0.0,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.0,0.0,-0.0,-0.1,-0.1,-0.2,-0.3,-0.3,-0.3,-0.3,-0.2,-0.2,-0.3,-0.3,-0.2,-0.2,-0.2,-0.2,-0.2,-0.1,-0.1,-0.0,0.0,0.1,0.1,0.1,0.2,0.2,0.3,0.3,0.4,0.4],"r":[0.1,0.1,0.2,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.3,0.2,0.1,-0.1,-0.2,-0.4,-0.6,-0.9,-1.1,-1.3,-1.4,-1.6,-1.8,-2.0,-2.2,-2.3,-2.4,-2.4,-2.4,-2.2,-1.9,-1.5,-1.1,-0.8,-0.6,-0.5,-0.3,-0.1,0.1,0.3,0.4,0.5,0.5,0.6,0.6,0.6],"on":-1,"off":-1},"read":{"n":53,"pre":5,"peak":21,"up":-1,"land":-1,"x":[0.0,0.0,0.1,0.1,0.1,0.2,0.2,0.2,0.2,0.3,0.4,0.5,0.5,0.6,0.7,0.7,0.7,0.8,0.8,0.8,0.9,1.0,1.0,1.1,1.2,1.2,1.3,1.3,1.3,1.3,1.3,1.3,1.3,1.2,1.2,1.2,1.2,1.1,1.1,1.1,1.1,1.1,1.1,1.0,1.0,1.0,1.0,1.0,1.0,1.0,1.0,1.0,1.0],"y":[0.0,0.0,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.2,0.2,0.3,0.3,0.4,0.4,0.4,0.4,0.5,0.4,0.4,0.4,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.6,0.7,0.7,0.7,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.8,0.9,1.0,1.1,1.1,1.1,1.1,1.1],"r":[-0.0,-0.0,-0.1,-0.2,-0.3,-0.3,-0.4,-0.4,-0.3,-0.3,-0.1,0.1,0.2,0.3,0.3,0.3,0.3,0.4,0.4,0.4,0.5,0.5,0.6,0.5,0.4,0.4,0.3,0.2,0.2,0.3,0.3,0.4,0.4,0.4,0.5,0.5,0.5,0.6,0.6,0.7,0.7,0.8,0.7,0.7,0.7,0.8,0.8,0.8,0.9,1.0,1.0,1.1,1.1],"on":8,"off":-1},"write":{"n":24,"pre":-1,"peak":-1,"up":-1,"land":-1,"x":[0.0,0.0,0.0,0.0,0.0,0.0,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1],"y":[0.0,0.1,0.1,0.1,0.2,0.2,0.2,0.1,0.1,0.1,0.1,0.1,0.1,0.0,0.0,0.0,0.0,0.0,0.1,0.1,0.1,0.1,0.1,0.1],"r":[0.0,0.0,0.1,0.1,0.1,0.1,0.1,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.1,0.1,0.1],"on":0,"off":-1},"think":{"n":22,"pre":-1,"peak":-1,"up":-1,"land":-1,"x":[0.0,0.0,0.0,-0.0,-0.0,-0.1,-0.1,-0.1,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2],"y":[0.0,0.1,0.1,0.1,0.1,0.0,-0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,-0.1,0.0,0.2,0.3],"r":[0.0,0.1,0.1,0.1,-0.1,-0.2,-0.4,-0.5,-0.6,-0.7,-0.8,-0.8,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.9,-0.8,-0.7,-0.5],"on":0,"off":-1},"eureka":{"n":22,"pre":2,"peak":21,"up":-1,"land":-1,"x":[0.0,0.0,0.0,0.1,0.0,0.0,-0.0,-0.1,-0.1,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2],"y":[0.0,0.1,0.1,0.1,-0.0,-0.1,-0.2,-0.4,-0.5,-0.6,-0.6,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7,-0.7],"r":[0.0,0.1,0.3,0.5,0.7,0.9,1.1,1.2,1.4,1.5,1.5,1.6,1.6,1.6,1.6,1.6,1.6,1.6,1.6,1.7,1.7,1.8],"on":3,"off":-1},"wave":{"n":34,"pre":4,"peak":15,"up":-1,"land":-1,"x":[0.0,0.0,0.1,0.2,0.3,0.6,0.9,1.2,1.5,1.8,2.1,2.3,2.6,2.8,2.9,3.0,3.1,3.1,3.1,3.1,3.0,2.8,2.7,2.5,2.3,2.0,1.7,1.4,1.1,0.8,0.5,0.3,0.2,0.1],"y":[-0.0,-0.0,-0.0,0.1,0.2,0.3,0.4,0.5,0.5,0.5,0.5,0.4,0.4,0.4,0.4,0.4,0.4,0.4,0.5,0.5,0.5,0.4,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.5,0.4,0.4,0.3,0.3],"r":[0.0,0.1,0.2,0.3,0.5,0.8,1.0,1.2,1.4,1.5,1.6,1.7,1.9,2.1,2.3,2.4,2.5,2.5,2.5,2.5,2.6,2.6,2.6,2.4,2.2,1.9,1.6,1.3,1.0,0.8,0.6,0.4,0.3,0.3],"on":7,"off":24},"walk":{"n":60,"pre":8,"peak":26,"up":-1,"land":-1,"x":[-0.0,-0.1,-0.2,-0.3,-0.3,-0.3,-0.0,0.3,0.8,1.3,1.8,2.1,2.3,2.4,2.5,2.6,2.6,2.7,2.7,2.7,2.6,2.3,2.0,1.5,1.0,0.6,0.2,-0.1,-0.3,-0.3,-0.3,-0.3,-0.2,-0.1,0.1,0.3,0.6,0.9,1.4,1.8,2.2,2.6,2.9,3.1,3.2,3.2,3.3,3.2,3.2,3.2,3.1,3.1,3.0,2.8,2.6,2.4,2.1,1.9,1.7,1.6],"y":[0.0,0.0,0.1,0.2,0.3,0.6,0.8,1.1,1.3,1.5,1.5,1.5,1.4,1.2,1.0,0.9,0.8,0.9,1.1,1.5,1.9,2.3,2.6,2.7,2.7,2.4,2.1,1.5,0.9,0.4,0.1,-0.1,-0.1,-0.1,0.1,0.4,0.7,1.1,1.5,1.8,1.9,1.9,1.9,1.7,1.5,1.2,0.9,0.6,0.3,0.1,0.0,-0.0,-0.0,-0.0,-0.0,-0.0,-0.0,0.0,0.1,0.1],"r":[-0.0,-0.1,-0.1,-0.1,-0.1,-0.1,-0.0,-0.0,-0.0,0.1,0.4,0.7,1.0,1.2,1.4,1.4,1.2,1.0,0.8,0.6,0.3,0.2,-0.0,-0.0,0.0,-0.0,-0.0,-0.0,0.0,-0.0,-0.1,-0.1,0.0,0.2,0.5,0.9,1.1,1.2,1.2,1.2,1.2,1.1,1.0,1.0,1.0,1.1,1.2,1.3,1.3,1.3,1.2,1.1,0.9,0.7,0.6,0.5,0.5,0.5,0.4,0.4],"on":10,"off":47},"jump":{"n":56,"pre":8,"peak":27,"up":16,"land":36,"x":[-0.0,-0.0,-0.1,-0.1,-0.1,-0.1,-0.2,-0.2,-0.3,-0.2,-0.2,-0.2,-0.2,-0.2,-0.2,-0.1,-0.0,0.1,0.2,0.3,0.4,0.5,0.5,0.6,0.7,0.7,0.8,0.9,0.9,0.9,0.9,0.9,0.8,0.8,0.8,0.7,0.6,0.5,0.3,-0.0,-0.2,-0.4,-0.5,-0.6,-0.6,-0.7,-0.7,-0.6,-0.6,-0.5,-0.5,-0.4,-0.4,-0.3,-0.3,-0.3],"y":[0.1,0.3,0.8,1.7,3.0,4.6,6.2,7.7,9.0,10.0,10.6,10.7,9.7,7.4,3.4,-1.4,-6.1,-9.8,-12.3,-13.6,-14.3,-14.7,-15.0,-15.3,-15.5,-15.7,-15.8,-15.8,-15.8,-15.6,-15.4,-15.0,-14.3,-12.9,-10.4,-7.0,-3.2,0.4,3.1,5.0,6.4,7.3,7.8,8.0,7.8,7.4,6.9,6.3,5.4,4.4,3.2,2.1,1.2,0.6,0.4,0.2],"r":[0.0,0.1,0.1,0.1,0.1,0.1,0.0,-0.1,-0.2,-0.1,-0.0,0.1,0.1,0.1,0.1,0.2,0.5,0.8,1.2,1.4,1.7,1.8,2.0,2.2,2.4,2.6,2.8,3.0,3.1,3.1,3.1,3.1,3.1,3.0,2.9,2.6,2.3,1.9,1.4,0.9,0.4,0.1,-0.1,-0.3,-0.4,-0.4,-0.4,-0.3,-0.2,-0.1,0.0,0.1,0.1,0.1,0.0,-0.1],"on":13,"off":44},"time":{"n":43,"pre":4,"peak":15,"up":-1,"land":-1,"x":[-0.0,-0.1,-0.1,-0.2,-0.4,-0.5,-0.6,-0.7,-0.8,-0.8,-0.9,-0.9,-1.0,-1.0,-1.0,-1.0,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.1,-1.2,-1.2,-1.2,-1.3,-1.3,-1.4,-1.4,-1.4,-1.4,-1.4,-1.3,-1.3,-1.3,-1.3,-1.3],"y":[0.0,0.0,0.1,0.1,0.1,0.0,0.0,0.1,0.2,0.4,0.5,0.5,0.5,0.5,0.5,0.5,0.4,0.4,0.3,0.3,0.2,0.2,0.2,0.2,0.2,0.2,0.3,0.3,0.3,0.3,0.3,0.2,0.2,0.2,0.2,0.2,0.2,0.2,0.1,0.0,0.0,0.0,0.0],"r":[-0.0,-0.1,-0.1,-0.0,0.1,0.3,0.4,0.6,0.8,0.9,0.9,0.8,0.8,0.7,0.6,0.5,0.4,0.3,0.2,0.1,0.1,0.0,-0.0,-0.1,-0.1,-0.1,-0.0,0.1,0.3,0.4,0.5,0.5,0.3,0.2,0.1,-0.0,-0.1,-0.2,-0.2,-0.2,-0.3,-0.3,-0.3],"on":7,"off":31},"stretch":{"n":16,"pre":2,"peak":9,"up":-1,"land":-1,"x":[0.0,0.0,0.0,0.0,-0.0,-0.0,-0.0,-0.0,0.0,0.0,0.0,0.1,0.1,0.1,0.1,0.1],"y":[0.0,0.1,0.1,0.1,0.2,0.2,0.2,0.2,0.1,0.1,0.1,0.1,0.1,0.1,0.1,0.1],"r":[-0.0,-0.1,-0.2,-0.2,-0.3,-0.4,-0.4,-0.5,-0.6,-0.7,-0.7,-0.7,-0.8,-0.8,-0.8,-0.8],"on":3,"off":15}};
  EMA.TRACK_LOOP = { write: 1 };
  EMA.MOTION_FOR = EMA.CLIP_FOR.g9m;
  /* L3.10b · one plan per motion, the same for Leen, Karim and Salma: which approved poses, in which order, at which
     of Yazan's frames (key: a number, or a name from his track: pre = anticipation, on = the gesture lands, peak,
     off = he lets it go, up / land = take-off and landing of the jump, cpeak = the landing of his filmed clip).
     Roles are resolved per character in ROLE (the approved still that shows it). Several poses in one motion where
     the sheets have them (notebook -> open book; thinking -> smile). Where no pose shows the filmed gesture, the
     plan takes the closest one that serves the same moment (sub) and says so (ar/en), with half of Yazan's body
     motion; with no fitting pose at all it stays in idle with Yazan's idle breathing: never a body bounce that only
     mimes hands. full = the poses on their full-body cut (legs and feet), for walking and jumping. */
  const ROLE = {
    g9f: { rest: 'idle', wave: 'welcome', notebook: 'study', read: 'focus', think: 'think', smile: 'cheer', celebrate: 'celebrate', walk: 'cheer' },
    bacm: { rest: 'idle', wave: 'welcome', notebook: 'study', read: 'focus', think: 'think', smile: 'cheer', celebrate: 'celebrate', walk: 'retry' },
    bacf: { rest: 'idle', wave: 'welcome', notebook: 'study', read: 'focus', think: 'think', smile: 'cheer', celebrate: 'celebrate', walk: 'retry' },
  };
  EMA.FULL_H = { g9f: 1384, bacm: 1424, bacf: 1120 };   /* height of the full-body cuts (assets/chars/full), 720 wide */
  EMA.PLAN = {
    idle: { keys: [], status: 'track' },
    wave: { keys: [['on', 'wave'], ['off', 'rest']], status: 'track' },
    open: { keys: [['on', 'wave'], ['off', 'rest']], damp: 0.6, status: 'sub', ar: 'البديل: التلويح للترحيب', en: 'Instead: a welcoming wave' },
    point: { keys: [['on', 'smile'], ['off', 'rest']], damp: 0.5, status: 'sub', ar: 'لا وضعية إشارة؛ البديل: وقفة مشجّعة واثقة', en: 'No pointing pose; instead: an encouraging, confident stance' },
    explain: { keys: [['on', 'notebook'], ['off', 'rest']], damp: 0.5, status: 'sub', ar: 'البديل: تحمل الدفتر في الشرح', en: 'Instead: holding the notebook while explaining' },
    thumbs: { keys: [['on', 'smile'], ['off', 'rest']], damp: 0.5, status: 'sub', ar: 'لا إبهام مرفوع؛ البديل: ابتسامة واثقة', en: 'No thumbs-up pose; instead: a confident smile' },
    clap: { keys: [['on', 'celebrate'], ['off', 'rest']], damp: 0.5, status: 'sub', ar: 'لا وضعية تصفيق؛ البديل: رفع القبضتين احتفالًا', en: 'No clapping pose; instead: fists raised in celebration' },
    reassure: { keys: [], track: 'idle', status: 'sub', ar: 'لا وضعية مواساة؛ البديل: حضور هادئ دون إيماءة', en: 'No reassuring pose; instead: a calm presence, no gesture' },
    listen: { keys: [], track: 'idle', status: 'sub', ar: 'غير مصوّرة؛ البديل: سكون منتبه', en: 'Not filmed; instead: attentive idle' },
    read: { keys: [[0, 'notebook'], ['on', 'read']], status: 'track' },
    write: { keys: [[0, 'read']], status: 'tnear', ar: 'أقرب وضعية: القراءة بتركيز، دون قلم', en: 'Closest pose: focused reading, no pen' },
    think: { keys: [[0, 'think']], status: 'track' },
    eureka: { keys: [[0, 'think'], ['cpeak', 'smile']], status: 'tnear', ar: 'من التفكير إلى ابتسامة الفهم، دون إصبع مرفوع', en: 'From thinking to the smile of understanding, no raised finger' },
    stretch: { keys: [], track: 'idle', status: 'sub', ar: 'لا وضعية تمدد؛ البديل: سكون مسترخٍ', en: 'No stretching pose; instead: relaxed idle' },
    walk: { keys: [['pre', 'walk'], ['off', 'rest']], full: 1, status: { g9f: 'tnear', all: 'track' }, ar: 'لين: وقفة بخطوة (3/4)، لا وضعية مشي', en: 'Leen: a 3/4 stance mid-step, no walking pose' },
    jump: { keys: [['up', 'celebrate'], ['land', 'rest']], full: 1, status: 'track' },
    time: { keys: [], track: 'idle', status: 'sub', ar: 'لا وضعية ساعة؛ يبقى السكون', en: 'No watch pose; stays in idle' },
  };
  const clipTurn = {};
  const clipOf = (k, m) => {
    const c = (EMA.CLIP_FOR[k] || EMA.MOTION_FOR)[m]; if (!Array.isArray(c)) return c;
    const key = k + m; clipTurn[key] = ((clipTurn[key] ?? -1) + 1) % c.length; return c[clipTurn[key]];
  };
  const clipFmt = (() => {
    const ua = navigator.userAgent; const safari = /AppleWebKit/.test(ua) && !/Chrome|Chromium|Android|Edg/.test(ua);
    const v = document.createElement('video');
    return !safari && v.canPlayType && v.canPlayType('video/webm; codecs="vp9"') ? 'webm' : 'webp';
  })();
  const clipBlob = {};
  const clipUrl = (k, n) => {
    const key = `${k}-${((EMA.CLIPS[k] || {})[n] || {}).file || n}`, url = `${EMA.CHAR_BASE}assets/chars/clips/${key}.${clipFmt}`;
    if (!clipBlob[key]) clipBlob[key] = fetch(url).then((r) => (r.ok ? r.blob() : Promise.reject(r.status))).then((b) => URL.createObjectURL(b)).catch(() => url);
    return clipBlob[key];
  };
  const reducedNow = () => document.documentElement.dataset.motion === 'reduced' || (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches);
  const clipInfo = (el) => { const [k, n] = el.dataset.clip.split('|'); return [k, n, (EMA.CLIPS[k] || {})[n] || {}]; };
  /* start (only when on screen and not held), end, return to idle, pause, replay.
     L3.12 · one figure, one body. A clip figure shows its clip OR (when the clip cannot play) its still, never both.
     Each playback has a number (el._tok): starting one cancels the timers of the one before, and any event or timer
     that still arrives from an earlier playback finds another number and does nothing. A new clip (a replay, the
     return to idle) takes the old one's place only once it has its first frame, in one step: a direct cut, never a
     crossfade, so two different bodies are never on screen together. */
  const clipStop = (el) => { el._tok = (el._tok || 0) + 1; ['_ct', '_again', '_ft'].forEach((t) => clearTimeout(el[t])); return el._tok; };
  const live = (el, tok) => el.isConnected && el._tok === tok;
  const firstFrame = (w) => new Promise((ok, no) => {
    if (w.tagName === 'VIDEO') {
      if (w.readyState >= 2) ok(); else { w.addEventListener('loadeddata', () => ok(), { once: true }); w.addEventListener('error', no, { once: true }); }
    } else (w.decode ? w.decode() : Promise.reject()).then(ok, () => (w.complete && w.naturalWidth ? ok() : w.addEventListener('load', () => ok(), { once: true }) || w.addEventListener('error', no, { once: true })));
  });
  const drop = (x) => { if (x.tagName === 'VIDEO') { x.pause(); x.removeAttribute('src'); x.load(); } };   // frees its decoder
  const clipGo = (el) => {
    const v = el.querySelector('.ch3-clip'), tok = el._tok; if (!v || el.classList.contains('done') || el.classList.contains('fail')) return;
    if (v.tagName === 'VIDEO') {
      if (el.classList.contains('ch3-off') || el.classList.contains('hold')) return;
      if (v.readyState < 2) { v.addEventListener('canplay', () => live(el, tok) && clipGo(el), { once: true }); return; }   // e.g. right after a seek
      v.play().then(() => live(el, tok) && el.classList.add('go', 'ready')).catch(() => {});
    } else if (v.tagName === 'IMG' && v.complete && v.naturalWidth) {
      el.classList.add('go', 'ready'); clearTimeout(el._ct);
      if (el.dataset.loop !== '1') el._ct = setTimeout(() => live(el, tok) && el.classList.add('done'), +el.dataset.ms || 2000);
    }
  };
  const clipMedia = (el, src, c, tok) => {
    let v;
    if (clipFmt === 'webm') {
      v = document.createElement('video'); v.muted = true; v.playsInline = true; v.preload = 'auto'; v.loop = c.end === 'loop';
      v.setAttribute('muted', ''); v.setAttribute('playsinline', ''); v.disablePictureInPicture = true;
      v.addEventListener('ended', () => live(el, tok) && clipEnded(el, v));
    } else v = document.createElement('img');
    v.className = 'ch3-clip'; v.setAttribute('aria-hidden', 'true');
    if (c.tall) { v.style.top = `${-c.tall * 100}%`; v.style.height = `${(1 + c.tall) * 100}%`; }
    v.src = src;
    return v;
  };
  const clipEnded = (el, v) => {
    const tok = el._tok; if (!live(el, tok) || v !== el.querySelector('.ch3-clip')) return;
    const [k, n, c] = clipInfo(el);
    if (n === 'idle') {   // idle again after a pause, if still there and on screen
      clearTimeout(el._again);
      el._again = setTimeout(() => { if (live(el, tok) && v === el.querySelector('.ch3-clip')) { v.currentTime = 0; clipGo(el); } }, 4000 + Math.random() * 4000);
      return;
    }
    if (c.end !== 'back') { el.classList.add('done'); return; }
    el.classList.add('toidle');   // the state's effects fade out; the body cuts to idle once idle has its first frame
    const idleClip = (EMA.CLIPS[k] || {}).idle;
    const next = idleClip ? clipUrl(k, 'idle').then((src) => clipMedia(el, src, idleClip, tok)) : Promise.resolve((() => {
      // L3.11: no filmed idle (Leen, Salma): the approved idle still, which breathes
      const w = document.createElement('img'), base = `${EMA.CHAR_BASE}assets/chars/`;
      w.className = 'ch3-clip'; w.alt = ''; w.setAttribute('aria-hidden', 'true'); w.decoding = 'async'; w.draggable = false;
      w.srcset = `${base}360/${k}-idle.webp 360w, ${base}${k}-idle.webp 720w`; w.sizes = `${Math.round(el.offsetWidth) || 160}px`; w.src = `${base}${k}-idle.webp`;
      return w;
    })());
    next.then((w) => firstFrame(w).then(() => {
      if (!live(el, tok) || v !== el.querySelector('.ch3-clip')) return;
      el.classList.remove('tall'); v.replaceWith(w); drop(v);
      if (idleClip) { el.dataset.clip = `${k}|idle`; clipGo(el); } else el.classList.add('done');
    })).catch(() => live(el, tok) && el.classList.add('done'));   // idle cannot show: stays on the gesture's last frame
  };
  const clipLoad = (el) => {
    const tok = clipStop(el), [k, n, c] = clipInfo(el);
    if (!el.dataset.ok) el._ft = setTimeout(() => { if (live(el, tok) && !el.dataset.ok) el.classList.add('fail'); }, 2500);   // never a blank figure
    clipUrl(k, n).then((src) => {
      if (!live(el, tok)) return;
      const v = clipMedia(el, src, c, tok);
      firstFrame(v).then(() => {
        if (!live(el, tok)) return;
        const old = [...el.querySelectorAll('.ch3-clip')];
        if (old.length) { old.slice(1).forEach((x) => { x.remove(); drop(x); }); old[0].replaceWith(v); drop(old[0]); } else el.querySelector('.ch3-mv').append(v);
        el.dataset.ok = '1'; el.classList.remove('fail'); clipGo(el);
      }, () => live(el, tok) && el.classList.add('fail'));
    });
  };
  /* play a plan: the whole figure moves and leans as Yazan did (damped for a substitute); each approved pose shows
     between its keys, and one replaces the other in a single frame (L3.12): never two silhouettes at once. */
  const keyAt = (T, n, x) => (typeof x === 'number' ? x : x === 'cpeak' ? Math.round((((EMA.CLIPS.g9m || {})[n] || {}).peak || 0) * 24 / 1000) : T[x]);
  const trkGo = (el) => {
    const n = el.dataset.trk, P = EMA.PLAN[n] || {}, T = EMA.TRACKS[P.track || n]; if (!T || el.classList.contains('hold')) return;
    (el._an || []).forEach((a) => a.cancel());
    const mv = el.querySelector('.ch3-mv'), layers = [...mv.querySelectorAll('img[data-p]:not([hidden])')];
    const d = P.damp || 1, dur = T.n * 1000 / 24, loop = !!EMA.TRACK_LOOP[n], f = (i) => Math.min(1, Math.max(0, i / T.n));
    const an = [mv.animate(T.x.map((x, i) => ({ transform: `translate(${x * d}%,${T.y[i] * d}%) rotate(${T.r[i] * d}deg)` })), { duration: dur, fill: 'forwards', iterations: loop ? Infinity : 1 })];
    if (layers.length > 1) {
      const seq = [[0, 'rest']].concat((P.keys || []).map(([t, r]) => [keyAt(T, n, t), r]).filter(([t]) => t >= 0)).sort((a, b) => a[0] - b[0]);
      const z = (r) => layers.findIndex((l) => l.dataset.p === r);
      const pts = Object.fromEntries(layers.map((l) => [l.dataset.p, [[0, 0]]]));
      let cur = seq[0][1]; if (seq.length > 1 && seq[1][0] === 0) cur = seq[1][1];
      pts[cur] = [[0, 1]];
      seq.filter(([t]) => t > 0).forEach(([t, r]) => {
        if (r === cur) return;
        const a = f(t);   // L3.12: the new pose replaces the old one in the same frame: never two bodies at once
        pts[r].push([a, 0], [a, 1]); pts[cur].push([a, 1], [a, 0]);
        cur = r;
      });
      layers.forEach((l) => {
        const p = pts[l.dataset.p]; if (p[p.length - 1][0] < 1) p.push([1, p[p.length - 1][1]]);
        an.push(l.animate(p.map(([o, v]) => ({ offset: o, opacity: v })), { duration: dur, fill: 'forwards' }));
      });
    }
    el._an = an; el.classList.add('go', 'ready');
    if (el.classList.contains('ch3-off')) an.forEach((a) => a.pause());
    if (!loop) an[0].finished.then(() => trkEnded(el, n), () => {});
  };
  const trkEnded = (el, n) => {
    if (!el.isConnected) return;
    const P = EMA.PLAN[n] || {}, last = (P.keys || []).slice(-1)[0];
    if (n === 'idle' || P.track === 'idle' || (last && last[1] === 'rest')) {   // back in idle: Yazan's idle again after a pause
      if (n !== 'idle' && P.track !== 'idle') el.classList.add('toidle');
      clearTimeout(el._again);
      el._again = setTimeout(() => {
        if (!el.isConnected) return;
        if (el.dataset.trk !== 'idle' && !el.classList.contains('full')) { el.dataset.trk = 'idle'; el.querySelectorAll('img[data-p]:not([data-p="rest"])').forEach((x) => (x.hidden = true)); }
        else el.dataset.trk = 'idle';
        trkGo(el);
      }, 4000 + Math.random() * 4000);
    }
  };
  const trkRestore = (el) => el.querySelectorAll('img[data-p]').forEach((x) => (x.hidden = false));
  EMA.clipCtl = (el, act) => {
    const tk = el && el.closest ? el.closest('.ch3.trk') || el.querySelector('.ch3.trk') : null;
    if (tk) {
      if (act === 'pause') { tk.classList.add('hold'); clearTimeout(tk._again); (tk._an || []).forEach((a) => a.pause()); }
      else if (act === 'play') { tk.classList.remove('hold'); (tk._an || []).forEach((a) => a.playState !== 'finished' && a.play()); }
      else if (act === 'replay') { clearTimeout(tk._again); tk.classList.remove('hold', 'toidle', 'go'); void tk.offsetWidth; tk.dataset.trk = tk.dataset.trk0; trkRestore(tk); trkGo(tk); }
      return;
    }
    el = el && el.closest ? el.closest('.ch3.clip') || el.querySelector('.ch3.clip') : null; if (!el) return;
    const v = el.querySelector('.ch3-clip');
    if (act === 'pause') { el.classList.add('hold'); clearTimeout(el._again); if (v && v.pause) v.pause(); }
    else if (act === 'play') { el.classList.remove('hold'); if (v && v.tagName === 'VIDEO' && !v.ended) clipGo(el); }
    else if (act === 'replay') {   // always from the clip this figure was made with, even after it went back to idle
      clearTimeout(el._again); el.classList.remove('hold', 'done', 'go', 'toidle');
      el.dataset.clip = el.dataset.clip0; el.classList.toggle('tall', !!clipInfo(el)[2].tall); void el.offsetWidth; clipLoad(el);
    }
  };
  if (!document.getElementById('ema-ch3c')) {
    const st = document.createElement('style'); st.id = 'ema-ch3c';
    st.textContent = `
    .ch3.clip .ch3-clip,.ch3.clip .ch3-leave{position:absolute;inset:0;display:block;width:100%;height:100%;object-fit:contain;pointer-events:none;transform-origin:50% 100%}
    .ch3.clip.tall .ch3-in{overflow:visible}
    .ch3.clip:not(.fail) img.ch3-still{visibility:hidden!important;opacity:0!important}.ch3.clip.fail .ch3-clip{display:none}
    .ch3.clip .ch3-mv,.ch3.clip img.ch3-still,.ch3.clip .ch3-clip{animation:none!important}
    .ch3.clip.done .ch3-clip{animation:ch3p-breathe 4.6s ease-in-out infinite!important}
    .ch3.clip:not(.go):not(.fail) .ch3-fx,.ch3.clip:not(.go):not(.fail) .ch3-prop{opacity:0;animation:none}
    .ch3.clip.go .ch3-fx{transform-origin:50% 40%;animation:ch3p-fxin .5s var(--fxd) cubic-bezier(.3,1.4,.5,1) both}
    .ch3.clip.go .ch3-prop{animation-delay:var(--fxd)}
    .ch3.clip.toidle .ch3-fx{opacity:0!important;transition:opacity .4s}
    .ch3.clip.hold .ch3-fx,.ch3.clip.hold .ch3-prop,.ch3.clip.hold .ch3-glow{animation-play-state:paused}
    .ch3.trk .ch3-in{overflow:visible}
    .ch3.trk .ch3-mv{transform-origin:50% 92%;animation:none;will-change:transform}
    .ch3.trk .ch3-mv img{position:absolute;inset:0;animation:none}
    .ch3.trk .ch3-mv img[data-p]:not([data-p="rest"]){opacity:0}
    .ch3.trk .ch3-mv img[hidden]{display:none}
    .ch3.trk.full .ch3-win{position:absolute;left:-40%;right:-40%;top:-45%;bottom:0;-webkit-mask-image:linear-gradient(to bottom,#000 97.5%,transparent);mask-image:linear-gradient(to bottom,#000 97.5%,transparent)}
    .ch3.trk.full .ch3-mv{inset:auto;left:22.222%;width:55.556%;top:31.034%;height:68.966%}
    .ch3.trk.full .ch3-mv img{bottom:auto;height:var(--fh)}
    .ch3.trk:not(.go) .ch3-fx,.ch3.trk:not(.go) .ch3-prop{opacity:0;animation:none}
    .ch3.trk.go .ch3-fx{transform-origin:50% 40%;animation:ch3p-fxin .5s var(--fxd) cubic-bezier(.3,1.4,.5,1) both}
    .ch3.trk.go .ch3-prop{animation-delay:var(--fxd)}
    .ch3.trk.toidle .ch3-fx{opacity:0!important;transition:opacity .4s}
    .ch3.trk.hold .ch3-fx,.ch3.trk.hold .ch3-prop,.ch3.trk.hold .ch3-glow{animation-play-state:paused}`;
    document.head.appendChild(st);
  }
  /* preload every state of a Grade 9 character once it is first shown, so a state change never flashes */
  const warmed = {};
  const warm = (k) => {
    if (warmed[k]) return; warmed[k] = true;
    setTimeout(() => Object.keys(MOODS).forEach((m) => { const i = new Image(); i.decoding = 'async'; i.src = `${EMA.CHAR_BASE}assets/chars/360/${k}-${m}.webp`; }), 600);
    // L3.11: only the idle clip ahead of time (every gesture returns to it); a gesture loads when first played and is
    // then kept as a blob: no character holds all of its clips in memory at once
    if ((EMA.CLIPS[k] || {}).idle && !reducedNow()) setTimeout(() => clipUrl(k, 'idle'), 900);
  };
  /* pause a Grade 9 character's motion while it is off screen */
  let io = null, scanQ = false;
  const scan = () => {
    scanQ = false;
    if (!('IntersectionObserver' in window)) return;
    io = io || new IntersectionObserver((es) => es.forEach((e) => {
      const el = e.target; el.classList.toggle('ch3-off', !e.isIntersecting);
      if (el.classList.contains('trk')) {
        if (!e.isIntersecting) (el._an || []).forEach((a) => a.pause());
        else if (!el._an) trkGo(el);
        else if (!el.classList.contains('hold')) el._an.forEach((a) => a.playState === 'paused' && a.play());
        return;
      }
      if (!el.classList.contains('clip')) return;
      const v = el.querySelector('video.ch3-clip');
      if (!e.isIntersecting) { if (v) v.pause(); } else if (v && el.classList.contains('go') && !v.ended && !el.classList.contains('hold')) v.play().catch(() => {}); else clipGo(el);
    }));
    document.querySelectorAll('.ch3.photo:not([data-io])').forEach((el) => { el.dataset.io = '1'; io.observe(el); });
    document.querySelectorAll('.ch3.clip:not([data-cl])').forEach((el) => { el.dataset.cl = '1'; clipLoad(el); });
  };
  const queueScan = () => { if (!scanQ) { scanQ = true; requestAnimationFrame(() => requestAnimationFrame(scan)); } };
  /* a screen may insert the figure's HTML later than two frames after EMA.char built it: scan again when one lands */
  let mo = null;
  const watchAdds = () => {
    if (mo || !('MutationObserver' in window) || !document.body) return;
    mo = new MutationObserver((rs) => { if (rs.some((r) => [...r.addedNodes].some((n) => n.nodeType === 1 && (n.matches('.ch3.photo') || n.querySelector('.ch3.photo:not([data-io])'))))) queueScan(); });
    mo.observe(document.body, { childList: true, subtree: true });
  };

  EMA.char = (kind, mood = 'idle', o = {}) => {
    const k = EMA.CHARS[kind] ? kind : 'g9f';
    const m = MOODS[mood] ? mood : EMA.MOOD_ALIAS[mood] || 'idle';
    const C = EMA.CHARS[k], M = MOODS[m];
    const bust = o.crop === 'bust';
    const fxKind = M.fx ? (C.lively ? M.fx : CALM[M.fx] || M.fx) : '';
    const size = o.size || 120;
    const lab = o.label ? ` role="img" aria-label="${o.label}"` : ' aria-hidden="true"';
    const fxSvg = fxKind && !(bust && size < 56) ? `<svg class="ch3-fx" viewBox="${bust ? '36 20 128 128' : '0 0 200 200'}" aria-hidden="true">${fx(fxKind, C.lively)}</svg>` : '';
    if (C.photo) {
      warm(k); queueScan(); watchAdds();
      const pk = fxKind || PFX[m] || '';
      const pfx = pk && !(bust && size < 56) ? `<svg class="ch3-fx" viewBox="${bust ? '36 20 128 128' : '0 0 200 200'}" aria-hidden="true">${fx(pk, C.lively)}</svg>` : '';
      const gc = (C.lively ? GLOW : GLOW_CALM)[m];
      const glow = gc && !bust && size >= 72 ? `<span class="ch3-glow" style="--g:${gc}" aria-hidden="true"></span>` : '';
      const base = `${EMA.CHAR_BASE}assets/chars/`, shown = Math.round(size * (bust ? 2.1 : 1));
      const prop = PROP[m] && !bust && size >= 72 && EMA.ill ? `<span class="ch3-prop" aria-hidden="true">${EMA.ill(PROP[m], { size: Math.round(size * 0.34) })}</span>` : '';
      const img = (mm, cls) => `<img${cls ? ` class="${cls}"` : ''} src="${base}${k}-${mm}.webp" srcset="${base}360/${k}-${mm}.webp 360w, ${base}${k}-${mm}.webp 720w" sizes="${shown}px" alt="" width="${size}" height="${size}" decoding="async" draggable="false">`;
      const cn = o.clip || clipOf(k, m);
      const lk = k;
      const clip = cn && (EMA.CLIPS[lk] || {})[cn] && !bust && size >= 72 && o.anim !== false && !reducedNow() ? EMA.CLIPS[lk][cn] : null;
      if (clip) {
        return `<span class="ch3 ch photo clip ch-${k} m-${m}${clip.tall ? ' tall' : ''}${C.lively ? '' : ' calm'} ${o.cls || ''}" style="--s:${size}px;--fxd:${clip.peak}ms" data-clip="${lk}|${cn}" data-clip0="${lk}|${cn}" data-ms="${clip.ms}" data-loop="${clip.end === 'loop' ? 1 : 0}"${lab}>${glow}<span class="ch3-in"><span class="ch3-mv">${img(m, 'ch3-still')}<span class="ch3-clip"></span></span></span>${prop}${clip.fx === false ? '' : pfx}</span>`;
      }
      const P = cn && (EMA.PLAN || {})[cn], tr = P && EMA.TRACKS[P.track || cn] && ROLE[k] && !bust && size >= 72 && o.anim !== false && !reducedNow() ? EMA.TRACKS[P.track || cn] : null;
      if (tr) {   // L3.10: Yazan's body motion on this character's approved poses, by the motion's plan
        const roles = ['rest'].concat((P.keys || []).map((x) => x[1]).filter((r, i, a) => r !== 'rest' && a.indexOf(r) === i));
        const full = !!P.full, fh = full ? `${(EMA.FULL_H[k] / 720) * 100}%` : '';
        const im = (r) => {
          const mm = ROLE[k][r], src = full ? `${base}full/${k}-${mm}.webp` : `${base}${k}-${mm}.webp`;
          return `<img data-p="${r}" src="${src}" srcset="${full ? `${base}full/360/${k}-${mm}.webp 360w, ${src} 720w` : `${base}360/${k}-${mm}.webp 360w, ${src} 720w`}" sizes="${shown}px" alt="" width="${size}" height="${size}" decoding="async" draggable="false">`;
        };
        const fk = (P.keys || []).find((x) => x[1] !== 'rest'), fxd = fk ? Math.max(0, keyAt(tr, cn, fk[0])) : 0;
        const mvh = `<span class="ch3-mv">${roles.map(im).join('')}</span>`;
        return `<span class="ch3 ch photo trk${full ? ' full' : ''} ch-${k} m-${m}${C.lively ? '' : ' calm'} ${o.cls || ''}" style="--s:${size}px;--fxd:${Math.round(fxd * 1000 / 24)}ms${full ? `;--fh:${fh}` : ''}" data-trk="${cn}" data-trk0="${cn}"${lab}>${glow}<span class="ch3-in">${full ? `<span class="ch3-win">${mvh}</span>` : mvh}</span>${prop}${pfx}</span>`;
      }
      const lead = LEAD[m] && !(LEAD_SKIP[k] || {})[m] && !bust && size >= 72 && o.anim !== false ? LEAD[m] : '';
      return `<span class="ch3 ch photo ch-${k} m-${m}${bust ? ' bust' : ''}${lead ? ' seq' : ''}${C.lively ? '' : ' calm'}${o.anim === false ? ' still' : ''} ${o.cls || ''}" style="--s:${size}px"${lab}>${glow}<span class="ch3-in"><span class="ch3-mv">${lead ? img(lead, 'ch3-from') : ''}${img(m, lead ? 'ch3-to' : '')}</span></span>${prop}${pfx}</span>`;
    }
    return `<span class="ch3 ch ch-${k} m-${m}${bust ? ' bust' : ''}${C.lively ? '' : ' calm'}${o.anim === false ? ' still' : ''} ${o.cls || ''}" style="--s:${size}px"${lab}><span class="ch3-in"><img src="${EMA.CHAR_BASE}assets/chars/${k}-${m}.webp" alt="" width="${size}" height="${size}" decoding="async" draggable="false"></span>${fxSvg}</span>`;
  };
})();
