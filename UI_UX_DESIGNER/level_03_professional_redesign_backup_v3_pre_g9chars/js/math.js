/* EN.MATH L3 · math layout.
   A small TeX-subset → HTML renderer. Every formula is an LTR isolate (dir=ltr, unicode-bidi:isolate) so it never
   mixes with the Arabic text around it. Maps to the Compose `MathLayout` (docs/DESIGN_SYSTEM.md §Maths).
   Supported: \frac \dfrac \sqrt[n]{} ^ _ \lim_{} \int_{}^{} \sum_{}^{} \left( \right) pmatrix bmatrix cases \text{}
   \overline \vec \mathbb, greek, relations, arrows, function names, primes. */
(function () {
  const ITAL = (c) => {
    if (c === 'h') return 'ℎ';
    const code = c.charCodeAt(0);
    if (code >= 97 && code <= 122) return String.fromCodePoint(0x1D44E + code - 97);
    if (code >= 65 && code <= 90) return String.fromCodePoint(0x1D434 + code - 65);
    return c;
  };
  const SYM = {
    infty: '∞', pi: 'π', alpha: 'α', beta: 'β', gamma: 'γ', delta: 'δ', Delta: 'Δ', theta: 'θ', lambda: 'λ', mu: 'μ',
    sigma: 'σ', omega: 'ω', varphi: 'φ', phi: 'φ', epsilon: 'ε', emptyset: '∅', angle: '∠', triangle: '△', circ: '∘',
    deg: '°', ldots: '…', cdots: '⋯', forall: '∀', exists: '∃', partial: '∂', prime: '′', nabla: '∇', ell: 'ℓ',
    '{': '{', '}': '}', '%': '%', '|': '‖', ',': ' ', ';': ' ', quad: ' ', qquad: '  ', '!': '',
  };
  const REL = {
    to: '→', le: '≤', leq: '≤', ge: '≥', geq: '≥', ne: '≠', neq: '≠', approx: '≈', equiv: '≡', Rightarrow: '⇒',
    implies: '⇒', Leftrightarrow: '⇔', iff: '⇔', in: '∈', notin: '∉', subset: '⊂', subseteq: '⊆', perp: '⊥',
    parallel: '∥', mid: '∣', mapsto: '↦', rightarrow: '→', longrightarrow: '⟶', sim: '∼', cong: '≅',
  };
  const BIN = { cdot: '·', times: '×', div: '÷', pm: '±', mp: '∓', cup: '∪', cap: '∩', setminus: '∖', wedge: '∧', vee: '∨' };
  const FN = ['sin', 'cos', 'tan', 'cot', 'ln', 'log', 'exp', 'lim', 'max', 'min', 'arg', 'det', 'Im', 'Re', 'mod', 'gcd', 'card', 'Var', 'P', 'E'];
  const BB = { R: 'ℝ', N: 'ℕ', Z: 'ℤ', Q: 'ℚ', C: 'ℂ' };
  const OPCH = { '+': '+', '-': '−', '=': '=', '<': '<', '>': '>', '*': '×', '/': '/' };

  /* ── tokenizer ── */
  function tokenize(s) {
    const out = []; let i = 0;
    while (i < s.length) {
      const c = s[i];
      if (c === '\\') {
        let j = i + 1;
        if (/[a-zA-Z]/.test(s[j])) { while (j < s.length && /[a-zA-Z]/.test(s[j])) j++; }
        else j++;
        out.push({ t: 'cmd', v: s.slice(i + 1, j) }); i = j; continue;
      }
      if (c === ' ' || c === '\n') { i++; continue; }
      if (/[0-9.]/.test(c)) { let j = i; while (j < s.length && /[0-9.]/.test(s[j])) j++; out.push({ t: 'num', v: s.slice(i, j) }); i = j; continue; }
      out.push({ t: 'ch', v: c }); i++;
    }
    return out;
  }

  /* ── parser → node tree ── */
  function parse(src) {
    const tk = tokenize(src); let p = 0;
    const peek = () => tk[p];
    function group() { // {…} or single atom
      const t = tk[p];
      if (!t) return [];
      if (t.t === 'ch' && t.v === '{') { p++; const g = seq('}'); p++; return g; }
      return [atom()].filter(Boolean);
    }
    function optArg() {
      const t = tk[p];
      if (t && t.t === 'ch' && t.v === '[') { p++; const g = seq(']'); p++; return g; }
      return null;
    }
    function rawText() { // \text{…} raw
      const t = tk[p]; if (!t || t.v !== '{') return '';
      // reconstruct raw text from source by scanning tokens until matching }
      p++; let depth = 1, s = '';
      while (p < tk.length) {
        const u = tk[p];
        if (u.t === 'ch' && u.v === '{') depth++;
        if (u.t === 'ch' && u.v === '}') { depth--; if (!depth) { p++; break; } }
        s += u.t === 'cmd' ? (SYM[u.v] || '') : u.v; p++;
        if (u.t !== 'cmd' && tk[p] && tk[p].t !== 'ch') s += '';
      }
      return s;
    }
    function env(name) {
      // rows split by \\ , cells by &
      const rows = [[[]]];
      while (p < tk.length) {
        const t = tk[p];
        if (t.t === 'cmd' && t.v === 'end') { p++; group(); break; }
        if (t.t === 'cmd' && t.v === '\\') { p++; rows.push([[]]); continue; }
        if (t.t === 'ch' && t.v === '&') { p++; rows[rows.length - 1].push([]); continue; }
        const r = rows[rows.length - 1]; r[r.length - 1].push(atom());
      }
      return { k: 'env', name, rows: rows.filter((r) => r.some((c) => c.length)) };
    }
    function atom() {
      const t = tk[p++]; if (!t) return null;
      let node;
      if (t.t === 'num') node = { k: 'num', v: t.v };
      else if (t.t === 'ch') {
        if (t.v === '{') { const g = seq('}'); p++; node = { k: 'grp', c: g }; }
        else if (OPCH[t.v] && t.v !== '/') node = { k: 'op', v: OPCH[t.v], raw: t.v };
        else if (t.v === "'") node = { k: 'sym', v: '′' };
        else if (/[a-zA-Z]/.test(t.v)) node = { k: 'var', v: t.v };
        else if (t.v === '(' || t.v === ')' || t.v === '[' || t.v === ']') node = { k: 'del', v: t.v };
        else if (t.v === '|') node = { k: 'del', v: '|' };
        else if (t.v === ',') node = { k: 'punc', v: ',' };
        else node = { k: 'sym', v: t.v };
      } else {
        const c = t.v;
        if (c === 'frac' || c === 'dfrac' || c === 'tfrac') node = { k: 'frac', n: group(), d: group(), small: c === 'tfrac' };
        else if (c === 'sqrt') { const idx = optArg(); node = { k: 'sqrt', idx, b: group() }; }
        else if (c === 'text' || c === 'mathrm' || c === 'textrm') node = c === 'text' ? { k: 'text', v: rawText() } : { k: 'rm', c: group() };
        else if (c === 'mathbb') { const g = group(); node = { k: 'sym', v: BB[g[0] && g[0].v] || '?' }; }
        else if (c === 'overline' || c === 'bar') node = { k: 'over', c: group() };
        else if (c === 'vec' || c === 'overrightarrow') node = { k: 'vec', c: group() };
        else if (c === 'caret') node = { k: 'caret' };
        else if (c === 'box') node = { k: 'box' };
        else if (c === 'hl') node = { k: 'hl', c: group() };
        else if (c === 'lim') node = { k: 'lim', v: 'lim' };
        else if (c === 'int' || c === 'sum' || c === 'prod') node = { k: 'big', v: c === 'int' ? '∫' : c === 'sum' ? '∑' : '∏', int: c === 'int' };
        else if (c === 'left') { const d = tk[p++]; const inner = seq('right'); p++; const d2 = tk[p++]; node = { k: 'lr', l: d.t === 'cmd' ? d.v : d.v, r: d2.t === 'cmd' ? d2.v : d2.v, c: inner }; }
        else if (c === 'begin') { const g = group(); const name = g.map((n) => n.v).join(''); node = env(name); }
        else if (FN.includes(c)) node = { k: 'fn', v: c };
        else if (REL[c]) node = { k: 'op', v: REL[c], rel: true };
        else if (BIN[c]) node = { k: 'op', v: BIN[c] };
        else if (c === 'lvert' || c === 'rvert') node = { k: 'del', v: '|' };
        else if (c === 'lbrace') node = { k: 'del', v: '{' };
        else if (c === 'rbrace') node = { k: 'del', v: '}' };
        else if (c in SYM) node = { k: 'sym', v: SYM[c] };
        else node = { k: 'sym', v: c };
      }
      // scripts
      while (tk[p] && tk[p].t === 'ch' && (tk[p].v === '^' || tk[p].v === '_')) {
        const which = tk[p].v; p++;
        const g = group();
        if (node.k === 'lim' || (node.k === 'big' && !node.int)) node[which === '^' ? 'up' : 'lo'] = g;
        else if (node.k === 'sup' || node.k === 'sub' || node.k === 'ss') {
          node = { k: 'ss', b: node.b, sup: which === '^' ? g : node.sup, sub: which === '_' ? g : node.sub };
        } else node = which === '^' ? { k: 'sup', b: node, sup: g } : { k: 'sub', b: node, sub: g };
        if (node.k === 'sup' || node.k === 'sub') { // normalize to ss for combined scripts
          node = { k: 'ss', b: node.b, sup: node.sup, sub: node.sub };
        }
      }
      return node;
    }
    function seq(stop) {
      const out = [];
      while (p < tk.length) {
        const t = tk[p];
        if (stop === '}' && t.t === 'ch' && t.v === '}') break;
        if (stop === ']' && t.t === 'ch' && t.v === ']') break;
        if (stop === 'right' && t.t === 'cmd' && t.v === 'right') break;
        const a = atom(); if (a) out.push(a);
      }
      return out;
    }
    return seq(null);
  }

  /* ── render ── */
  const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  const DEL_SVG = {
    '(': '<path d="M8 0 C2 6 2 34 8 40"/>', ')': '<path d="M2 0 C8 6 8 34 2 40"/>',
    '[': '<path d="M8 0 H3 V40 H8"/>', ']': '<path d="M2 0 H7 V40 H2"/>',
    '|': '<path d="M5 0 V40"/>',
    '{': '<path d="M8.5 0 C4.5 0 5 4 5 10 C5 16 5 19 1.5 20 C5 21 5 24 5 30 C5 36 4.5 40 8.5 40"/>',
    '}': '<path d="M1.5 0 C5.5 0 5 4 5 10 C5 16 5 19 8.5 20 C5 21 5 24 5 30 C5 36 5.5 40 1.5 40"/>',
    '.': '',
  };
  const delim = (d) => (d === '.' ? '' : `<svg class="dl" viewBox="0 0 10 40" preserveAspectRatio="none" aria-hidden="true">${DEL_SVG[d] || ''}</svg>`);
  const tall = (nodes) => JSON.stringify(nodes).match(/"k":"(frac|env|big)"/);

  function render(nodes) {
    let html = ''; let prev = null;
    for (let i = 0; i < nodes.length; i++) {
      const n = nodes[i];
      html += node(n, prev, nodes[i + 1]);
      prev = n;
    }
    return html;
  }
  function isUnary(prev) { return !prev || (prev.k === 'op') || (prev.k === 'del' && (prev.v === '(' || prev.v === '[')) || prev.k === 'punc'; }
  function node(n, prev, next) {
    switch (n.k) {
      case 'caret': return '<span class="caret"></span>';
      case 'box': return '<span class="mbox"></span>';
      case 'hl': return `<span class="hl">${render(n.c)}</span>`;
      case 'num': return `<span class="mn">${n.v}</span>`;
      case 'var': return `<span class="mi">${ITAL(n.v)}</span>`;
      case 'sym': return `<span class="ms">${esc(n.v)}</span>`;
      case 'punc': return `<span class="mp">,</span>`;
      case 'text': return `<span class="mt" dir="auto">${esc(n.v)}</span>`;
      case 'rm': return `<span class="mr">${render(n.c)}</span>`;
      case 'grp': return render(n.c);
      case 'op':
        if ((n.raw === '-' || n.raw === '+' || n.v === '±') && isUnary(prev)) return `<span class="mo u">${n.v}</span>`;
        return `<span class="mo${n.rel ? ' rel' : ''}">${esc(n.v)}</span>`;
      case 'fn': return `<span class="mf">${n.v}</span>`;
      case 'del': return `<span class="md">${esc(n.v)}</span>`;
      case 'frac': return `<span class="fr${n.small ? ' sm' : ''}"><span class="fr-n">${render(n.n)}</span><span class="fr-d">${render(n.d)}</span></span>`;
      case 'sqrt': return `<span class="sq">${n.idx ? `<span class="sq-i">${render(n.idx)}</span>` : ''}<svg class="sq-r" viewBox="0 0 12 40" preserveAspectRatio="none" aria-hidden="true"><path d="M0.5 25 L3.5 23 L7 39 L11.5 1 L12 1"/></svg><span class="sq-b">${render(n.b)}</span></span>`;
      case 'ss': {
        const base = node(n.b, prev, next);
        const up = n.sup ? `<span class="s-up">${render(n.sup)}</span>` : '';
        const lo = n.sub ? `<span class="s-lo">${render(n.sub)}</span>` : '';
        if (n.sup && n.sub) return `${base}<span class="s-both">${up}${lo}</span>`;
        return `${base}${up}${lo}`;
      }
      case 'over': return `<span class="ov">${render(n.c)}</span>`;
      case 'vec': return `<span class="vc">${render(n.c)}</span>`;
      case 'lim': return `<span class="lm"><span class="lm-w">lim</span>${n.lo ? `<span class="lm-u">${render(n.lo)}</span>` : ''}</span>`;
      case 'big':
        if (n.int) return `<span class="bo int">${n.v}</span>`;
        return `<span class="lm bo-sum">${n.up ? `<span class="lm-o">${render(n.up)}</span>` : ''}<span class="bo">${n.v}</span>${n.lo ? `<span class="lm-u">${render(n.lo)}</span>` : ''}</span>`;
      case 'lr': return `<span class="lr${tall(n.c) ? ' tall' : ''}">${delim(n.l)}<span class="lr-c">${render(n.c)}</span>${delim(n.r)}</span>`;
      case 'env': {
        const cols = Math.max(...n.rows.map((r) => r.length));
        const cells = n.rows.map((r) => r.map((c, j) => `<span class="mx-c${n.name === 'cases' && j > 0 ? ' cond' : ''}">${render(c)}</span>`).join('') + '<span></span>'.repeat(cols - r.length)).join('');
        const grid = `<span class="mx ${n.name}" style="grid-template-columns:repeat(${cols},auto)">${cells}</span>`;
        const L = { pmatrix: '(', bmatrix: '[', vmatrix: '|', cases: '{', matrix: '.', aligned: '.' }[n.name] || '.';
        const R = { pmatrix: ')', bmatrix: ']', vmatrix: '|' }[n.name] || '.';
        return `<span class="lr tall">${delim(L)}${grid}${delim(R)}</span>`;
      }
      default: return '';
    }
  }

  /* ── spoken form (aria-label): plain, linear, readable by TalkBack-like readers ── */
  function speak(tex) {
    return tex
      .replace(/\\[dt]?frac\{([^{}]*)\}\{([^{}]*)\}/g, '($1)/($2)')
      .replace(/\\sqrt\{([^{}]*)\}/g, 'sqrt($1)')
      .replace(/\\text\{([^{}]*)\}/g, ' $1 ')
      .replace(/\\(left|right)/g, '')
      .replace(/\\infty/g, '∞').replace(/\\to/g, '→').replace(/\\le/g, '≤').replace(/\\ge/g, '≥').replace(/\\ne/g, '≠')
      .replace(/\\cdot|\\times/g, '×').replace(/\\pi/g, 'π').replace(/\\/g, '').replace(/[{}]/g, '').replace(/\s+/g, ' ').trim();
  }

  const cache = new Map();
  function tex(src) {
    if (cache.has(src)) return cache.get(src);
    let out;
    try { out = render(parse(src)); } catch (e) { out = `<span class="m-err">${esc(src)}</span>`; console.warn('math parse', src, e); }
    cache.set(src, out); return out;
  }
  /** inline maths */
  function M(s, ...vals) { const src = Array.isArray(s) ? String.raw(s, ...vals) : s; return `<span class="m" dir="ltr" role="math" aria-label="${esc(speak(src))}">${tex(src)}</span>`; }
  /** display maths (own line, larger) */
  function MB(s, ...vals) { const src = Array.isArray(s) ? String.raw(s, ...vals) : s; return `<div class="mb" dir="ltr" role="math" aria-label="${esc(speak(src))}"><span class="m">${tex(src)}</span></div>`; }

  /* ══════════════ Graphs (SVG) ══════════════ */
  function plot(o) {
    const W = o.w || 320, H = o.h || 220, pad = 22;
    const { xmin = -5, xmax = 5, ymin = -4, ymax = 4 } = o;
    const sx = (x) => pad + ((x - xmin) / (xmax - xmin)) * (W - 2 * pad);
    const sy = (y) => H - pad - ((y - ymin) / (ymax - ymin)) * (H - 2 * pad);
    let g = '';
    if (o.grid !== false) {
      for (let x = Math.ceil(xmin); x <= xmax; x++) g += `<line x1="${sx(x)}" y1="${pad - 6}" x2="${sx(x)}" y2="${H - pad + 6}" class="g-grid"/>`;
      for (let y = Math.ceil(ymin); y <= ymax; y++) g += `<line x1="${pad - 6}" y1="${sy(y)}" x2="${W - pad + 6}" y2="${sy(y)}" class="g-grid"/>`;
    }
    // axes
    if (ymin <= 0 && ymax >= 0) g += `<line x1="${pad - 8}" y1="${sy(0)}" x2="${W - pad + 10}" y2="${sy(0)}" class="g-axis" marker-end="url(#ga)"/>`;
    if (xmin <= 0 && xmax >= 0) g += `<line x1="${sx(0)}" y1="${H - pad + 8}" x2="${sx(0)}" y2="${pad - 10}" class="g-axis" marker-end="url(#ga)"/>`;
    // ticks labels
    const lab = o.labels !== false;
    if (lab) {
      const stepX = o.stepX || (xmax - xmin > 12 ? 2 : 1), stepY = o.stepY || (ymax - ymin > 12 ? 2 : 1);
      for (let x = Math.ceil(xmin / stepX) * stepX; x <= xmax; x += stepX) if (x !== 0) g += `<text x="${sx(x)}" y="${sy(0) + 14}" class="g-t" text-anchor="middle">${x < 0 ? '−' + -x : x}</text>`;
      for (let y = Math.ceil(ymin / stepY) * stepY; y <= ymax; y += stepY) if (y !== 0) g += `<text x="${sx(0) - 6}" y="${sy(y) + 4}" class="g-t" text-anchor="end">${y < 0 ? '−' + -y : y}</text>`;
      g += `<text x="${W - pad + 8}" y="${sy(0) - 6}" class="g-t g-ax">x</text><text x="${sx(0) + 6}" y="${pad - 8}" class="g-t g-ax">y</text>`;
    }
    // shading under curve
    (o.shade || []).forEach((s) => {
      let d = `M${sx(s.a)} ${sy(0)}`;
      for (let i = 0; i <= 60; i++) { const x = s.a + ((s.b - s.a) * i) / 60; d += ` L${sx(x).toFixed(1)} ${sy(s.f(x)).toFixed(1)}`; }
      d += ` L${sx(s.b)} ${sy(0)} Z`;
      g += `<path d="${d}" class="g-shade"/>`;
    });
    (o.asym || []).forEach((a) => {
      if (a.x !== undefined) g += `<line x1="${sx(a.x)}" y1="${pad - 6}" x2="${sx(a.x)}" y2="${H - pad + 6}" class="g-asym"/>`;
      if (a.y !== undefined) g += `<line x1="${pad - 6}" y1="${sy(a.y)}" x2="${W - pad + 6}" y2="${sy(a.y)}" class="g-asym"/>`;
    });
    (o.fns || []).forEach((fn, k) => {
      let d = '', pen = false; const N = 220;
      for (let i = 0; i <= N; i++) {
        const x = (fn.a ?? xmin) + (((fn.b ?? xmax) - (fn.a ?? xmin)) * i) / N; const y = fn.f(x);
        if (!isFinite(y) || y > ymax + 6 || y < ymin - 6) { pen = false; continue; }
        d += `${pen ? 'L' : 'M'}${sx(x).toFixed(1)} ${sy(y).toFixed(1)} `; pen = true;
      }
      g += `<path d="${d}" class="g-curve${fn.cls ? ' ' + fn.cls : ''}" style="${fn.color ? `stroke:${fn.color};` : ''}${fn.dash ? 'stroke-dasharray:5 5;' : ''}" ${o.draw ? 'pathLength="1"' : ''}/>`;
    });
    (o.lines || []).forEach((l) => { g += `<line x1="${sx(l.x1)}" y1="${sy(l.y1)}" x2="${sx(l.x2)}" y2="${sy(l.y2)}" class="g-line ${l.cls || ''}"/>`; });
    (o.points || []).forEach((pt) => {
      g += `<circle cx="${sx(pt.x)}" cy="${sy(pt.y)}" r="${pt.r || 4.5}" class="g-pt ${pt.cls || ''}${pt.open ? ' open' : ''}"/>`;
      if (pt.label) g += `<text x="${sx(pt.x) + (pt.dx ?? 8)}" y="${sy(pt.y) + (pt.dy ?? -8)}" class="g-pl">${esc(pt.label)}</text>`;
    });
    const id = o.id ? ` id="${o.id}"` : '';
    return `<svg class="graph${o.draw ? ' draw' : ''}"${id} viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${esc(o.alt || 'graph')}"><defs><marker id="ga" viewBox="0 0 8 8" refX="6" refY="4" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0 L8 4 L0 8 z" class="g-arrow"/></marker></defs>${g}</svg>`;
  }
  plot.map = (o) => { const W = o.w || 320, H = o.h || 220, pad = 22; return { sx: (x) => pad + ((x - o.xmin) / (o.xmax - o.xmin)) * (W - 2 * pad), sy: (y) => H - pad - ((y - o.ymin) / (o.ymax - o.ymin)) * (H - 2 * pad), ix: (px) => o.xmin + ((px - pad) / (W - 2 * pad)) * (o.xmax - o.xmin) }; };

  /* ══════════════ Sign table / variation table ══════════════
     cols: x values (TeX). Each row gives cells for [v0, i0, v1, i1, …, vn] (values at points and signs on intervals).
     cell: '+', '-', '0', '||' (undefined), '' (blank), or {v:'TeX', pos:'top'|'bot'|'mid'} in a variation row. */
  function signTable(o) {
    const n = o.xs.length; const cols = 2 * n - 1;
    const head = `<div class="tt-l">${M(o.xLabel || 'x')}</div>` + o.xs.map((x, i) => `<div class="tt-x" style="grid-column:${2 + 2 * i}">${M(x)}</div>`).join('');
    const rows = o.rows.map((r, ri) => {
      let cells = `<div class="tt-l">${M(r.label)}</div>`;
      if (r.kind === 'var') {
        // variation row: values at points (top/bottom), arrows on intervals
        cells += r.cells.map((c, j) => {
          const col = 2 + j;
          if (j % 2 === 1) return `<div class="tt-arr ${c}" style="grid-column:${col}"><svg viewBox="0 0 40 40" preserveAspectRatio="none"><line x1="4" y1="${c === 'up' ? 34 : 6}" x2="36" y2="${c === 'up' ? 6 : 34}" vector-effect="non-scaling-stroke"/></svg></div>`;
          if (!c) return `<div class="tt-v" style="grid-column:${col}"></div>`;
          if (c === '||') return `<div class="tt-v dbl" style="grid-column:${col}"></div>`;
          return `<div class="tt-v ${c.pos || 'mid'}" style="grid-column:${col}">${M(c.v)}</div>`;
        }).join('');
      } else {
        cells += r.cells.map((c, j) => {
          const col = 2 + j;
          if (c === '||') return `<div class="tt-s dbl" style="grid-column:${col}"></div>`;
          const cls = c === '+' ? 'pos' : c === '-' ? 'neg' : c === '0' ? 'zero' : '';
          const ch = c === '-' ? '−' : c;
          const blank = c === '?' ? `<button class="tt-in" data-act="ttin" data-r="${ri}" data-c="${j}" aria-label="choose sign">?</button>` : `<span>${ch}</span>`;
          return `<div class="tt-s ${cls}${j % 2 === 0 ? ' at' : ''}" style="grid-column:${col}">${blank}</div>`;
        }).join('');
      }
      return `<div class="tt-row${r.kind === 'var' ? ' var' : ''}" style="grid-template-columns:var(--tt-l) repeat(${cols}, 1fr)">${cells}</div>`;
    }).join('');
    return `<div class="tt" dir="ltr" role="table" aria-label="${esc(o.alt || 'sign table')}"><div class="tt-row head" style="grid-template-columns:var(--tt-l) repeat(${cols}, 1fr)">${head}</div>${rows}</div>`;
  }

  /* ══════════════ Number line ══════════════ */
  function numberLine(o) {
    const W = o.w || 320, H = 64, pad = 18; const { min = -5, max = 5 } = o;
    const sx = (x) => pad + ((x - min) / (max - min)) * (W - 2 * pad);
    let g = `<line x1="${pad - 10}" y1="34" x2="${W - pad + 10}" y2="34" class="nl-axis"/>`;
    g += `<path d="M${W - pad + 12} 34 l-7 -4 v8 z" class="g-arrow"/><path d="M${pad - 12} 34 l7 -4 v8 z" class="g-arrow"/>`;
    (o.ranges || []).forEach((r) => {
      const a = r.a === -Infinity ? pad - 8 : sx(r.a), b = r.b === Infinity ? W - pad + 8 : sx(r.b);
      g += `<line x1="${a}" y1="34" x2="${b}" y2="34" class="nl-range ${r.cls || ''}"/>`;
    });
    for (let x = min; x <= max; x += (o.step || 1)) {
      g += `<line x1="${sx(x)}" y1="29" x2="${sx(x)}" y2="39" class="nl-tick"/>`;
      if (!o.hideLabels) g += `<text x="${sx(x)}" y="56" class="g-t" text-anchor="middle">${x < 0 ? '−' + -x : x}</text>`;
    }
    (o.points || []).forEach((p) => {
      g += `<circle cx="${sx(p.x)}" cy="34" r="6" class="nl-pt${p.open ? ' open' : ''} ${p.cls || ''}"/>`;
      if (p.label) g += `<text x="${sx(p.x)}" y="18" class="g-pl" text-anchor="middle">${esc(p.label)}</text>`;
    });
    return `<svg class="nline" viewBox="0 0 ${W} ${H}" dir="ltr" role="img" aria-label="${esc(o.alt || 'number line')}">${g}</svg>`;
  }
  numberLine.map = (o) => { const W = o.w || 320, pad = 18; return { sx: (x) => pad + ((x - o.min) / (o.max - o.min)) * (W - 2 * pad), ix: (px) => o.min + ((px - pad) / (W - 2 * pad)) * (o.max - o.min) }; };

  window.EMM = { M, MB, tex, plot, signTable, numberLine, speak };
})();
