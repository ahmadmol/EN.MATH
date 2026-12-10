/* The companion: one rig, three renderings, one state machine.
   - Rig: kind (zain | lina | nuqta), skin, outfit hue, outfit (hoodie | jacket | scarf), accessory (none | glasses | headphones | cap | pin), mood.
   - Renderings (EM.state.compStyle):
       '2d'   expressive flat vector with an ink outline and cel shadow (pose swaps, blink only)
       '3d'   stylised "clay/toy" look: gradients, specular highlights, soft contact shadow (pose swaps, blink only)
       'live' flat, no outline, driven by a full state machine: breathing, blink, gaze follows the finger,
              reacts to answers, wakes on touch, dozes when ignored. This is the Rive-style model.
   - Moods: idle think correct wrong streak sleep wave hint.
   API: EM.companion.svg(opts) -> markup
        EM.companion.mount(host, {size, mood, react:true, bubble:true}) -> { set(mood, line?), say(text), destroy() }
        EM.companion.line(mood) -> a short line in the current language (teen tone: short, dry, never shaming)
        EM.companion.KINDS / OUTFITS / ACCESSORIES / HUES / SKINS for the customiser. */
(function () {
  const { t } = EM;
  const HUES = ['#3F5BD8', '#11998E', '#E8890C', '#8E44C9', '#D9480F', '#2B2D42'];
  const SKINS = ['#F6D2B5', '#E7B48F', '#C98C63', '#8D5A3B'];
  const KINDS = [['zain', 'زين', 'Zain'], ['lina', 'لينا', 'Lina'], ['nuqta', 'نقطة', 'Nuqta']];
  const OUTFITS = [['hoodie', 'هودي', 'Hoodie'], ['jacket', 'جاكيت', 'Jacket'], ['scarf', 'وشاح', 'Scarf']];
  const ACCESSORIES = [['none', 'بلا', 'None'], ['glasses', 'نظارة', 'Glasses'], ['headphones', 'سماعات', 'Headphones'], ['cap', 'قبعة', 'Cap'], ['pin', 'شارة', 'Pin']];
  const MOODS = ['idle', 'think', 'correct', 'wrong', 'streak', 'sleep', 'wave', 'hint'];

  const shade = (hex, p) => { const n = parseInt(hex.slice(1), 16); let r = n >> 16, g = (n >> 8) & 255, b = n & 255;
    const f = (c) => Math.max(0, Math.min(255, Math.round(p < 0 ? c * (1 + p) : c + (255 - c) * p)));
    return '#' + ((1 << 24) + (f(r) << 16) + (f(g) << 8) + f(b)).toString(16).slice(1); };

  /* geometry per kind (viewBox 0 0 200 232; humans are a bust, Nuqta a whole creature) */
  const G = {
    human: { hx: 100, hy: 92, eyeY: 97, eyeDX: 19, ew: 8.5, eh: 9.5, browY: 80, mouthY: 121, cheekY: 112, top: 40,
      R: { wave: [[136, 176], [168, 150], [166, 110]], hint: [[136, 178], [166, 176], [186, 150]], think: [[134, 180], [150, 150], [118, 138]], correct: [[136, 178], [164, 164], [160, 132]], streak: [[136, 178], [164, 164], [160, 132]] },
      hand: 9.5, arm: 16 },
    nuqta: { hx: 100, hy: 134, eyeY: 122, eyeDX: 21, ew: 11, eh: 12.5, browY: 100, mouthY: 150, cheekY: 140, top: 62,
      R: { down: [[154, 146], [168, 162], [166, 182]], wave: [[154, 140], [178, 122], [172, 94]], hint: [[154, 146], [174, 146], [190, 128]], think: [[152, 152], [150, 172], [128, 160]], correct: [[154, 140], [176, 130], [170, 108]], streak: [[154, 140], [176, 130], [170, 108]] },
      L: [[46, 146], [32, 162], [34, 182]], hand: 10, arm: 13 },
  };

  const MOUTH = {
    idle: (x, y) => `<path d="M${x - 9} ${y} Q${x} ${y + 6} ${x + 9} ${y}" class="ln"/>`,
    think: (x, y) => `<path d="M${x - 6} ${y + 2} Q${x + 1} ${y - 1} ${x + 7} ${y + 1}" class="ln"/>`,
    correct: (x, y) => `<path d="M${x - 11} ${y - 2} Q${x} ${y + 13} ${x + 11} ${y - 2} Z" class="fillmouth"/><path d="M${x - 6} ${y + 5} Q${x} ${y + 9} ${x + 6} ${y + 5}" fill="#E86A6A" opacity=".8"/>`,
    wrong: (x, y) => `<path d="M${x - 8} ${y + 2} Q${x} ${y + 5} ${x + 9} ${y}" class="ln"/>`,
    streak: (x, y) => `<path d="M${x - 8} ${y + 2} Q${x + 2} ${y + 6} ${x + 11} ${y - 4}" class="ln"/>`,
    sleep: (x, y) => `<ellipse cx="${x}" cy="${y + 2}" rx="3.2" ry="2.6" class="fillmouth"/>`,
    wave: (x, y) => `<path d="M${x - 10} ${y - 1} Q${x} ${y + 11} ${x + 10} ${y - 1} Z" class="fillmouth"/>`,
    hint: (x, y) => `<ellipse cx="${x}" cy="${y + 2}" rx="4.5" ry="5.5" class="fillmouth"/>`,
  };
  /* brows: [left dy, left rot, right dy, right rot]; lids: how far the upper lid comes down (0..1) */
  const BROW = { idle: [0, 0, 0, 0], think: [-5, -6, 1, 5], correct: [-4, 0, -4, 0], wrong: [-2, 9, -2, -9], streak: [1, 4, -6, -6], sleep: [2, 0, 2, 0], wave: [-3, 0, -3, 0], hint: [-3, -4, -3, 4] };
  const LID = { idle: 0, think: .38, correct: 0, wrong: .22, streak: .42, sleep: 1, wave: 0, hint: .05 };

  let uid = 0;
  function svg(o = {}) {
    const st = EM.state, c = Object.assign({}, st.comp, o.comp || {});
    const style = o.style || st.compStyle, mood = o.mood || 'idle', id = 'c' + (++uid);
    const kind = c.kind || 'zain', isN = kind === 'nuqta', g = isN ? G.nuqta : G.human;
    const hue = HUES[hueIndex(c)], skin = SKINS[c.skin || 0], ink = '#1C1B2E', hair = '#2A1C16';
    const d3 = style === '3d', outline = style === '2d';
    const SW = outline ? 3 : 0, sk = outline ? `stroke="${ink}" stroke-width="${SW}" stroke-linejoin="round"` : '';
    const fill = (base, gid) => d3 ? `url(#${id}-${gid})` : base;
    const radial = (gid, base, lift = .35, drop = -.28) => `<radialGradient id="${id}-${gid}" cx="36%" cy="28%" r="78%"><stop offset="0" stop-color="${shade(base, lift)}"/><stop offset=".55" stop-color="${base}"/><stop offset="1" stop-color="${shade(base, drop)}"/></radialGradient>`;
    const defs = `<defs>${d3 ? `${radial('skin', skin)}${radial('body', hue, .28, -.34)}${radial('hijab', shade(hue, .3), .3, -.3)}${radial('hair', hair, .35, -.2)}${radial('crea', hue, .38, -.3)}
      <filter id="${id}-blur" x="-30%" y="-80%" width="160%" height="260%"><feGaussianBlur stdDeviation="4"/></filter>` : ''}
      <clipPath id="${id}-torso"><path d="M46 248 C46 188 66 160 100 160 C134 160 154 188 154 248Z"/></clipPath></defs>`;
    const shadeCol = (base, k = -.16) => shade(base, k);

    /* ---- body ---- */
    let body = '';
    if (isN) {
      const blob = 'M100 64 C150 64 166 96 166 136 C166 186 142 210 100 210 C58 210 34 186 34 136 C34 96 50 64 100 64Z';
      body += `<path d="M100 66 Q96 50 102 38" stroke="${ink}" stroke-width="3" fill="none" stroke-linecap="round"/><circle cx="102" cy="34" r="8" fill="#FFC94D" ${sk}/>
        <path d="${blob}" fill="${fill(hue, 'crea')}" ${sk}/>
        ${d3 ? '' : `<path d="M150 104 C164 128 164 172 140 198 C152 168 154 132 150 104Z" fill="${shadeCol(hue, -.2)}" opacity=".55"/>`}
        <ellipse cx="100" cy="180" rx="40" ry="22" fill="${shade(hue, .6)}" opacity="${d3 ? .5 : .85}"/>`;
      if (c.outfit === 'scarf' || c.outfit === 'hoodie') body += `<path d="M40 164 Q100 188 160 164 L160 176 Q100 200 40 176Z" fill="#FFC94D" ${sk}/>${c.outfit === 'scarf' ? `<path d="M128 182 l10 26 l12 -6 l-8 -24z" fill="#F0A92E" ${sk}/>` : ''}`;
      if (c.outfit === 'jacket') body += `<path d="M86 172 l14 9 l14 -9 l0 18 l-14 -9 l-14 9z" fill="#FFC94D" ${sk}/>`;
    } else {
      const torso = 'M46 248 C46 188 66 160 100 160 C134 160 154 188 154 248Z';
      body += `<g transform="translate(0 -9)"><path d="M88 126 h24 v40 h-24z" fill="${shadeCol(skin, -.1)}"/><ellipse cx="100" cy="134" rx="14" ry="6" fill="${shadeCol(skin, -.25)}" opacity=".45"/>
        <path d="${torso}" fill="${fill(hue, 'body')}" ${sk}/>
        <g clip-path="url(#${id}-torso)">${d3 ? '' : `<path d="M128 166 C146 182 156 206 156 240 H134 C136 214 134 190 128 166Z" fill="${shadeCol(hue, -.22)}" opacity=".55"/>`}
          <path d="M70 196 C72 210 72 224 70 238 M130 196 C128 210 128 224 130 238" stroke="${shadeCol(hue, -.28)}" stroke-width="2.5" fill="none" stroke-linecap="round" opacity=".6"/></g>`;
      if (c.outfit === 'hoodie') body += `<path d="M70 166 C80 150 120 150 130 166 C120 178 80 178 70 166Z" fill="${shadeCol(hue, -.26)}" ${sk}/>
        <path d="M93 174 L91 198 M107 174 L109 198" stroke="${shade(hue, .55)}" stroke-width="3" stroke-linecap="round"/><circle cx="91" cy="200" r="3.2" fill="${shade(hue, .55)}"/><circle cx="109" cy="200" r="3.2" fill="${shade(hue, .55)}"/>
        <path d="M78 214 H122 V232 H78Z" fill="${shadeCol(hue, -.12)}" opacity=".7" rx="4"/>`;
      if (c.outfit === 'jacket') body += `<path d="M86 162 L100 206 L114 162 Z" fill="#F4F1EA" ${sk}/><path d="M86 162 L76 182 L96 198Z M114 162 L124 182 L104 198Z" fill="${shadeCol(hue, -.24)}" ${sk}/><circle cx="100" cy="218" r="3" fill="${shadeCol(hue, -.4)}"/>`;
      if (c.outfit === 'scarf') body += `<path d="M70 158 Q100 178 130 158 L132 172 Q100 194 68 172Z" fill="#FFC94D" ${sk}/><path d="M112 176 l6 36 l13 -4 l-7 -34z" fill="#F0A92E" ${sk}/>`;
      body += '</g>';
    }

    /* ---- head ---- */
    let head = '';
    if (!isN) {
      if (kind === 'lina') {
        head += `<path d="M44 104 C40 52 70 32 100 32 C130 32 160 52 156 104 C156 132 150 150 166 182 C144 168 122 164 100 164 C78 164 56 168 34 182 C50 150 44 132 44 104Z" fill="${fill(shade(hue, .3), 'hijab')}" ${sk}/>
          ${d3 ? '' : `<path d="M140 70 C156 96 152 140 164 178 C150 168 142 150 142 120Z" fill="${shadeCol(shade(hue, .3), -.18)}" opacity=".6"/>`}
          <ellipse cx="100" cy="100" rx="37" ry="41" fill="${fill(skin, 'skin')}" ${sk}/>
          <path d="M64 86 C70 64 130 64 136 86 C124 74 76 74 64 86Z" fill="${shadeCol(shade(hue, .3), -.1)}"/>`;
      } else {
        head += `<circle cx="55" cy="98" r="9.5" fill="${fill(skin, 'skin')}" ${sk}/><circle cx="145" cy="98" r="9.5" fill="${fill(skin, 'skin')}" ${sk}/>
          <path d="M56 98 a3 4 0 0 0 4 0 M144 98 a3 4 0 0 1 -4 0" stroke="${shadeCol(skin, -.3)}" stroke-width="2" fill="none"/>
          <ellipse cx="${g.hx}" cy="${g.hy}" rx="46" ry="45" fill="${fill(skin, 'skin')}" ${sk}/>
          <path d="M56 92 C50 52 76 32 104 34 C134 36 154 56 146 94 C144 82 138 72 130 66 C120 74 98 78 80 70 C72 76 62 82 56 92Z" fill="${fill(hair, 'hair')}" ${sk}/>
          <path d="M80 70 C92 52 116 46 134 58 C122 58 108 62 98 72Z" fill="${shade(hair, .18)}"/>
          ${d3 ? '' : `<path d="M60 92 C64 84 72 78 80 74 C72 82 66 90 62 100Z" fill="${shadeCol(skin, -.2)}" opacity=".5"/>`}`;
      }
    }

    /* ---- light ---- */
    let light = '';
    if (d3) light = isN ? `<ellipse cx="72" cy="94" rx="17" ry="10" fill="#fff" opacity=".42" transform="rotate(-32 72 94)"/><ellipse cx="128" cy="188" rx="18" ry="6" fill="#000" opacity=".08"/>`
      : `<ellipse cx="${kind === 'lina' ? 78 : 74}" cy="${kind === 'lina' ? 70 : 66}" rx="13" ry="7" fill="#fff" opacity=".42" transform="rotate(-30 74 66)"/>${kind === 'lina' ? '' : '<ellipse cx="114" cy="44" rx="10" ry="4" fill="#fff" opacity=".22" transform="rotate(12 114 44)"/>'}`;

    /* ---- face ---- */
    const ex1 = g.hx - g.eyeDX, ex2 = g.hx + g.eyeDX, ey = g.eyeY, ew = g.ew, eh = g.eh;
    const lid = LID[mood] ?? .12, happy = mood === 'correct' || mood === 'wave';
    const lidCol = isN ? hue : skin;
    const eye = (x, side) => {
      if (mood === 'sleep') return `<path d="M${x - 8} ${ey + 1} Q${x} ${ey + 7} ${x + 8} ${ey + 1}" class="ln"/>`;
      if (happy) return `<path d="M${x - 8} ${ey + 3} Q${x} ${ey - 8} ${x + 8} ${ey + 3}" class="ln"/>`;
      const top = ey - eh, cut = top + lid * eh * 2;
      return `<g class="eye"><ellipse cx="${x}" cy="${ey}" rx="${ew}" ry="${eh}" fill="#fff" stroke="${ink}" stroke-width="${outline ? 2.6 : 1.6}"/>
        <g class="pupil"><circle cx="${x + .5}" cy="${ey + 1.5}" r="${ew * .64}" fill="${ink}"/><circle cx="${x + 2.6}" cy="${ey - 1.2}" r="${ew * .22}" fill="#fff"/></g>
        ${lid > 0 ? `<path d="M${x - ew - 1.5} ${top - 2} H${x + ew + 1.5} V${cut} Q${x} ${cut + (side * 0) + 2} ${x - ew - 1.5} ${cut} Z" fill="${lidCol}"/><path d="M${x - ew} ${cut} Q${x} ${cut + 2.5} ${x + ew} ${cut}" class="ln" style="stroke-width:2.6"/>` : ''}</g>`;
    };
    const [l1, r1, l2, r2] = BROW[mood] || BROW.idle, by = g.browY;
    const browCol = isN ? ink : hair;
    const brows = `<path d="M${ex1 - 9} ${by + l1} Q${ex1} ${by - 5 + l1} ${ex1 + 9} ${by + l1}" stroke="${browCol}" stroke-width="4.2" stroke-linecap="round" fill="none" transform="rotate(${r1} ${ex1} ${by})"/>
      <path d="M${ex2 - 9} ${by + l2} Q${ex2} ${by - 5 + l2} ${ex2 + 9} ${by + l2}" stroke="${browCol}" stroke-width="4.2" stroke-linecap="round" fill="none" transform="rotate(${r2} ${ex2} ${by})"/>`;
    const blush = mood === 'correct' || mood === 'streak' ? .5 : .24;
    const cheeks = `<ellipse cx="${ex1 - 7}" cy="${g.cheekY}" rx="7.5" ry="4.2" fill="#FF7A7A" opacity="${blush}"/><ellipse cx="${ex2 + 7}" cy="${g.cheekY}" rx="7.5" ry="4.2" fill="#FF7A7A" opacity="${blush}"/>`;
    const nose = isN ? '' : `<path d="M${g.hx + 1} ${ey + 8} q-4 7 1 9" stroke="${shadeCol(skin, -.35)}" stroke-width="2.4" fill="none" stroke-linecap="round"/>`;
    const face = `<g class="face">${brows}<g class="eyes">${eye(ex1, -1)}${eye(ex2, 1)}</g>${nose}${cheeks}${MOUTH[mood](g.hx, g.mouthY)}</g>`;

    /* ---- arms: humans gesture with one arm only when the mood needs it; Nuqta always has two small arms ---- */
    const limb = (pts, col, handCol) => { const [[a, b], [cx, cy], [hx, hy]] = pts;
      return `${outline ? `<path d="M${a} ${b} Q${cx} ${cy} ${hx} ${hy}" fill="none" stroke="${ink}" stroke-width="${g.arm + 5}" stroke-linecap="round"/>` : ''}
        <path d="M${a} ${b} Q${cx} ${cy} ${hx} ${hy}" fill="none" stroke="${col}" stroke-width="${g.arm}" stroke-linecap="round"/>
        <circle cx="${hx}" cy="${hy}" r="${g.hand}" fill="${handCol}" ${sk}/>
        ${mood === 'streak' ? `<path d="M${hx - 1} ${hy - 7} l0 -9" stroke="${outline ? ink : handCol}" stroke-width="${outline ? 10 : 7}" stroke-linecap="round"/>${outline ? `<path d="M${hx - 1} ${hy - 7} l0 -9" stroke="${handCol}" stroke-width="5" stroke-linecap="round"/>` : ''}` : ''}`; };
    const armCol = d3 ? shade(hue, -.05) : shadeCol(hue, -.12);
    let arms = '';
    if (isN) arms = limb(g.L, shade(hue, -.1), shade(hue, .12)) + limb(g.R[mood] || g.R.down, shade(hue, -.1), shade(hue, .12));
    else if (g.R[mood]) arms = limb(g.R[mood], armCol, skin);

    /* ---- accessory ---- */
    let acc = '';
    const a = c.accessory;
    if (a === 'glasses') acc = `<g fill="rgba(255,255,255,.16)" stroke="${ink}" stroke-width="3"><rect x="${ex1 - 13}" y="${ey - 12}" width="26" height="23" rx="8"/><rect x="${ex2 - 13}" y="${ey - 12}" width="26" height="23" rx="8"/></g><path d="M${ex1 + 13} ${ey - 3} Q${g.hx} ${ey - 8} ${ex2 - 13} ${ey - 3}" stroke="${ink}" stroke-width="3" fill="none"/>`;
    if (a === 'headphones') { const w = isN ? 68 : 52, ty = isN ? 54 : 30;
      acc = `<path d="M${g.hx - w} ${ey} C${g.hx - w} ${ty} ${g.hx + w} ${ty} ${g.hx + w} ${ey}" fill="none" stroke="#24243A" stroke-width="7" stroke-linecap="round"/>
        <rect x="${g.hx - w - 9}" y="${ey - 15}" width="18" height="30" rx="8" fill="${shade(hue, -.1)}" stroke="#24243A" stroke-width="3"/><rect x="${g.hx + w - 9}" y="${ey - 15}" width="18" height="30" rx="8" fill="${shade(hue, -.1)}" stroke="#24243A" stroke-width="3"/>`; }
    if (a === 'cap' && kind === 'zain') acc = `<path d="M55 76 C56 34 144 34 145 76 Z" fill="${shade(hue, -.08)}" ${sk}/><path d="M120 70 C142 66 162 70 170 78 C152 81 132 79 118 77Z" fill="${shade(hue, -.3)}" ${sk}/><circle cx="100" cy="42" r="4" fill="${shade(hue, -.3)}"/>`;
    if (a === 'cap' && kind === 'nuqta') acc = `<path d="M62 86 C66 50 134 50 138 86 Z" fill="${shade(hue, -.25)}" ${sk}/><path d="M118 82 C140 78 158 82 166 90 C150 92 130 90 116 88Z" fill="${shade(hue, -.4)}" ${sk}/>`;
    if (a === 'pin' || (a === 'cap' && kind === 'lina')) { const [px, py] = isN ? [130, 176] : [126, 190];
      acc += `<path d="M${px} ${py - 9} l2.6 5.4 5.9.8-4.3 4.1 1 5.8-5.2-2.7-5.2 2.7 1-5.8-4.3-4.1 5.9-.8z" fill="#FFC94D" stroke="${ink}" stroke-width="1.5"/>`; }

    const shadow = d3 ? `<ellipse cx="100" cy="224" rx="60" ry="9" fill="#141030" opacity=".3" filter="url(#${id}-blur)"/>` : isN ? `<ellipse cx="100" cy="222" rx="56" ry="7" fill="#141030" opacity=".14"/>` : '';
    const zz = mood === 'sleep' ? `<g class="zz" font-family="Inter" font-weight="700" fill="${ink}" opacity=".55"><text x="150" y="${g.top}" font-size="18">z</text><text x="164" y="${g.top - 16}" font-size="13">z</text></g>` : '';
    const spark = mood === 'streak' || mood === 'correct' ? `<g class="spark" fill="#FFC94D"><path d="M28 70 l3 8 8 3-8 3-3 8-3-8-8-3 8-3z"/><path d="M172 50 l2 5 5 2-5 2-2 5-2-5-5-2 5-2z"/></g>` : '';
    const sweat = mood === 'wrong' ? `<path d="M${isN ? 154 : 146} ${isN ? 98 : 70} q5 8 0 12 q-5 -4 0 -12z" fill="#7CC4FF" opacity=".8"/>` : '';

    return `<svg class="comp s-${style} m-${mood}" viewBox="0 0 200 236" role="img" aria-label="${compName(c)}">
      <style>.ln{fill:none;stroke:${ink};stroke-width:3.2;stroke-linecap:round}.fillmouth{fill:#5A1F2E;stroke:${ink};stroke-width:${outline ? 2.5 : 0}}</style>
      ${defs}${shadow}<g class="rig"><g class="breath">${body}${head}${light}${face}${acc}${arms}</g></g>${zz}${spark}${sweat}</svg>`;
  }
  /* default outfit colour follows the direction until the student picks one */
  const hueIndex = (c) => (c.hue === null || c.hue === undefined ? { A: 0, B: 1, C: 3 }[EM.state.dir] || 0 : c.hue);
  const compName = (c) => (c.name && c.name.trim()) || t(...(KINDS.find((k) => k[0] === (c.kind || 'zain')) || KINDS[0]).slice(1));

  const LINES = {
    idle: [['جاهز حين تكون جاهزًا.', 'Ready when you are.'], ['نكمل؟', 'Shall we?']],
    think: [['لنأخذها خطوة خطوة.', 'One step at a time.'], ['همم… ماذا نعرف هنا؟', 'Hmm… what do we know?']],
    correct: [['دقيق. هكذا تمامًا.', 'Precise. Exactly that.'], ['نظيف. التالي.', 'Clean. Next.'], ['واضح أنك فهمتها.', 'You clearly get it.']],
    wrong: [['لا بأس. نجرّب مرة ثانية.', 'Fine. Another go.'], ['خطأ مفيد: لنرَ أين انحرف.', 'Useful mistake: let’s see where it turned.'], ['هذا خطأ شائع، وسهل الإصلاح.', 'Common mistake, easy fix.']],
    streak: [['خمسة أيام. اسمها انضباط.', 'Five days. That’s discipline.'], ['أنت في إيقاع جيد.', 'You’re in a good rhythm.']],
    sleep: [['…', '…']],
    wave: [['أهلًا. نكمل من حيث توقفنا؟', 'Hey. Pick up where we left off?']],
    hint: [['تلميح صغير؟ أنا هنا.', 'Need a nudge? I’m here.']],
  };
  const line = (mood) => { const L = LINES[mood] || LINES.idle; const p = L[Math.floor(Math.random() * L.length)]; return t(p[0], p[1]); };

  /* ---------- the state machine ---------- */
  function mount(host, o = {}) {
    let mood = o.mood || 'idle', alive = true, sleepT = null, backT = null, blinkT = null;
    const live = () => EM.state.compStyle === 'live';
    const mode = () => EM.state.compMode || 'full';
    host.classList.add('comp-host'); if (mode() === 'hidden' && !o.always) host.style.display = 'none'; host.style.width = (o.size || 120) + 'px';
    /* tapping the companion makes it react; at 48 px or more it is a real button (keyboard, name), below that it is decoration */
    const big = (o.size || 120) >= 48;
    host.innerHTML = `<div class="comp-art ${big ? '' : 'deco'}" ${big ? `role="button" tabindex="0" aria-label="${EM.t('الرفيق: انقر ليتفاعل', 'Companion: tap to react')}"` : 'aria-hidden="true"'}></div>${o.bubble ? '<div class="comp-bubble" role="status" aria-live="polite" hidden></div>' : ''}`;
    const art = host.querySelector('.comp-art'), bub = host.querySelector('.comp-bubble');
    const draw = () => { art.innerHTML = svg({ mood, comp: o.comp }); };
    const rig = () => art.querySelector('.rig');
    const play = (m) => { const r = rig(); if (!r) return;
      const K = { correct: [{ transform: 'translateY(0) scale(1,1)' }, { transform: 'translateY(-10px) scale(.97,1.03)' }, { transform: 'translateY(0) scale(1.03,.97)' }, { transform: 'none' }],
        wrong: [{ transform: 'rotate(0)' }, { transform: 'rotate(-4deg)' }, { transform: 'rotate(2deg)' }, { transform: 'none' }],
        streak: [{ transform: 'scale(1)' }, { transform: 'translateY(-14px) scale(1.04)' }, { transform: 'none' }],
        think: [{ transform: 'rotate(0)' }, { transform: 'rotate(-5deg)' }],
        wave: [{ transform: 'rotate(0)' }, { transform: 'rotate(3deg)' }, { transform: 'rotate(-2deg)' }, { transform: 'none' }],
        hint: [{ transform: 'translateX(0)' }, { transform: 'translateX(4px)' }, { transform: 'none' }] }[m];
      r.style.transformOrigin = '100px 220px'; r.style.transformBox = 'view-box';
      if (K) EM.anim(r, K, { duration: m === 'think' ? 400 : 620, fill: m === 'think' ? 'forwards' : 'none', easing: 'cubic-bezier(.3,1.5,.5,1)' });
    };
    const say = (text, ms = 2600) => { if (!bub || !text || mode() !== 'full') return; bub.textContent = text; bub.hidden = false;
      /* keep the bubble inside the phone: shift it sideways if it would be cut off at either edge */
      bub.style.translate = ''; const V = document.getElementById('viewport'); if (V) { const r = bub.getBoundingClientRect(), v = V.getBoundingClientRect();
        const dx = r.left < v.left + 8 ? v.left + 8 - r.left : r.right > v.right - 8 ? v.right - 8 - r.right : 0; if (dx) bub.style.translate = `${Math.round(dx)}px 0`; }
      EM.anim(bub, [{ opacity: 0, transform: 'translateY(6px) scale(.96)' }, { opacity: 1, transform: 'none' }], { duration: 240 });
      clearTimeout(bub._t); bub._t = setTimeout(() => { if (alive) bub.hidden = true; }, ms); };
    const set = (m, text) => { if (!alive) return; mood = m; draw(); play(m); if (text !== undefined) say(text === true ? line(m) : text);
      clearTimeout(backT); if (!['idle', 'sleep', 'think'].includes(m) && o.settle !== false) backT = setTimeout(() => { mood = o.mood || 'idle'; draw(); }, 2400);
      poke(); };
    /* blink (all styles) */
    const blink = () => { const e = art.querySelectorAll('.eye'); e.forEach((g) => { g.style.transformBox = 'fill-box'; g.style.transformOrigin = 'center'; EM.anim(g, [{ transform: 'scaleY(1)' }, { transform: 'scaleY(.1)' }, { transform: 'scaleY(1)' }], { duration: 160 }); });
      blinkT = setTimeout(blink, 2600 + Math.random() * 2600); };
    /* live: gaze, doze, wake */
    const vp = document.getElementById('viewport');
    const gaze = (ev) => { if (!live() || !alive) return; const b = art.getBoundingClientRect(); const dx = ev.clientX - (b.left + b.width / 2), dy = ev.clientY - (b.top + b.height * .4);
      const d = Math.hypot(dx, dy) || 1, k = Math.min(3.6, d / 40); art.querySelectorAll('.pupil').forEach((g) => g.setAttribute('transform', `translate(${(dx / d * k).toFixed(1)} ${(dy / d * k).toFixed(1)})`)); poke(); };
    const poke = () => { if (!live()) return; clearTimeout(sleepT); if (mood === 'sleep') { mood = o.mood || 'idle'; draw(); play('wave'); }
      sleepT = setTimeout(() => { if (alive && mood === 'idle') { mood = 'sleep'; draw(); } }, o.dozeMs || 20000); };
    const tap = () => { EM.feedback('tap'); set(mood === 'sleep' ? 'wave' : (['wave', 'think', 'hint'][Math.floor(Math.random() * 3)]), true); };
    const offFb = o.react === false ? () => {} : EM.on('feedback', ({ kind }) => { const m = { correct: 'correct', wrong: 'wrong', reward: 'streak' }[kind]; if (m) set(m); });
    draw(); blinkT = setTimeout(blink, 1800); vp && vp.addEventListener('pointermove', gaze); if (big) art.addEventListener('click', tap); /* Enter and Space reach it through the viewport's role=button shim (ui.js) */ poke();
    if (o.greet) setTimeout(() => set('wave', o.greet === true ? true : o.greet), 350);
    host._comp = { set, say, get mood() { return mood; }, destroy() { alive = false; clearTimeout(sleepT); clearTimeout(backT); clearTimeout(blinkT); vp && vp.removeEventListener('pointermove', gaze); offFb(); } };
    return host._comp;
  }

  EM.companion = { hueIndex, svg, mount, line, compName, KINDS, OUTFITS, ACCESSORIES, HUES, SKINS, MOODS, shade };

  /* style for the host + live breathing */
  const css = document.createElement('style');
  css.textContent = `.comp-host{position:relative;flex:none}.comp-art{cursor:pointer}.comp-art.deco{cursor:default}.comp-art svg{display:block;width:100%;height:auto;overflow:visible}
  body[data-comp="live"] .comp .breath{animation:em-breath 3.2s ease-in-out infinite;transform-origin:100px 220px;transform-box:view-box}
  body[data-comp="live"] .comp.m-sleep .breath{animation-duration:5s}
  body[data-comp="live"] .comp .zz{animation:em-zz 2.4s ease-in-out infinite}
  @keyframes em-breath{0%,100%{transform:scale(1,1)}50%{transform:scale(1.012,.985) translateY(1.5px)}}
  @keyframes em-zz{0%,100%{transform:translateY(0);opacity:.3}50%{transform:translateY(-6px);opacity:.7}}
  .comp .spark{animation:em-spark .9s ease-out both}@keyframes em-spark{from{opacity:0;transform:scale(.6)}to{opacity:1;transform:none}}
  .comp-bubble{position:absolute;bottom:calc(100% - 6px);inset-inline-start:50%;min-width:120px;max-width:210px;padding:9px 12px;border-radius:16px;background:var(--paper,#fff);color:var(--ink);font-size:calc(var(--fs,1)*13px);font-weight:600;line-height:1.4;box-shadow:0 6px 20px rgba(20,20,50,.14),inset 0 0 0 1px var(--line);z-index:5;width:max-content}
  .comp-bubble::after{content:"";position:absolute;top:100%;inset-inline-start:18px;border:8px solid transparent;border-top-color:var(--paper,#fff)}`;
  document.head.appendChild(css);
})();
