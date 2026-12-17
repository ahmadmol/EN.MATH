/* EN.MATH · Level 3 · art engine
   One art school for the whole app: soft "clay" 3D, key light from the top-left, a gentle rim, contact shadows,
   no outlines. Everything is plain SVG built from a shared palette of materials, so it stays tiny, works offline,
   themes cleanly, and maps to Android VectorDrawable / Lottie layers in Compose (no 3D engine at runtime).
   API
     EMA.svg(vb, body, {size, w, h, cls, label, style})   wrapper
     EMA.shadow(cx, cy, rx, ry, k)                          contact shadow
     EMA.P                                                   palette {mat: [light, base, shade, deep]}
     EMA.f(mat, kind)                                        fill url: kind 'r' radial (default) · 'v' vertical · 'd' diagonal · 'h' cylinder
     EMA.I[name] = {vb, draw(o) → svg body, ar, en, tags}   illustration registry (js/art-ill.js)
     EMA.ill(name, {size, cls, label, anim})                 render an illustration
     EMA.char(kind, mood, {size, crop, anim, label})        render a character (defined below)
*/
(function () {
  const EMA = (window.EMA = window.EMA || {});

  /* ── materials: [light, base, shade, deep] ── */
  const P = (EMA.P = {
    jade: ['#6FDCC0', '#17A889', '#0C7360', '#085244'],
    mint: ['#C9F3E7', '#8EDDC8', '#56B79E', '#2F8A73'],
    saffron: ['#FFE19A', '#F6AE2D', '#C9790C', '#94560A'],
    coral: ['#FFB5A3', '#F47657', '#C24A31', '#8E3120'],
    rose: ['#FFC1D8', '#EE7FAF', '#BF4C80', '#8A2F5A'],
    indigo: ['#A9B4FF', '#5A69E0', '#3640A6', '#232B75'],
    plum: ['#C7A3D6', '#8A5DA0', '#613D74', '#41274F'],
    navy: ['#6377A3', '#33456F', '#1F2C4C', '#141D33'],
    sky: ['#B5E2FF', '#5BB4F0', '#2E7FC0', '#1D5A8C'],
    brass: ['#FFEBB0', '#E4BA55', '#AE8227', '#7A5A17'],
    camel: ['#F1D6A6', '#CFA466', '#9E7640', '#6E5029'],
    cream: ['#FFFFFF', '#F6EFE0', '#DCCDAE', '#B8A682'],
    paper: ['#FFFFFF', '#F3F5F8', '#D3DAE3', '#AEB8C6'],
    slate: ['#C5CED8', '#8C99A8', '#5E6B7A', '#414C59'],
    ink: ['#4A5560', '#2A323A', '#171C21', '#0D1013'],
    skin: ['#FDE3CC', '#F2C29E', '#D59873', '#B07752'],
    skin2: ['#F8D6B6', '#E3AB82', '#C1825A', '#9A6240'],
    hair: ['#7A5440', '#4A3022', '#2C1C13', '#1A100A'],
    hair2: ['#5C4033', '#33231B', '#1E140F', '#120B08'],
    blush: ['#FFD6E4', '#F2A0C0', '#CC6E96', '#9A4569'],
    dusk: ['#C3CAF5', '#7F89D8', '#545DA9', '#373E79'],
    red: ['#FF9E8E', '#EA4B3A', '#B42E21', '#7E1C13'],
    green: ['#A8EBB0', '#3DBB5E', '#24863F', '#165A29'],
  });

  /* ── shared <defs>: injected once per document ── */
  function defs() {
    let g = '';
    for (const [k, [l, b, s]] of Object.entries(P)) {
      g += `<radialGradient id="ar-${k}" cx=".36" cy=".3" r=".82" fx=".32" fy=".24"><stop offset="0" stop-color="${l}"/><stop offset=".5" stop-color="${b}"/><stop offset="1" stop-color="${s}"/></radialGradient>`;
      g += `<linearGradient id="av-${k}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${l}"/><stop offset=".42" stop-color="${b}"/><stop offset="1" stop-color="${s}"/></linearGradient>`;
      g += `<linearGradient id="ad-${k}" x1=".1" y1="0" x2=".9" y2="1"><stop offset="0" stop-color="${l}"/><stop offset=".5" stop-color="${b}"/><stop offset="1" stop-color="${s}"/></linearGradient>`;
      g += `<linearGradient id="ah-${k}" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="${s}"/><stop offset=".28" stop-color="${l}"/><stop offset=".62" stop-color="${b}"/><stop offset="1" stop-color="${s}"/></linearGradient>`;
    }
    g += `<radialGradient id="a-shadow"><stop offset="0" stop-color="#000" stop-opacity=".3"/><stop offset=".55" stop-color="#000" stop-opacity=".12"/><stop offset="1" stop-color="#000" stop-opacity="0"/></radialGradient>`;
    g += `<radialGradient id="a-glow"><stop offset="0" stop-color="#fff" stop-opacity=".95"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>`;
    g += `<radialGradient id="a-gold-glow"><stop offset="0" stop-color="#FFE7A0" stop-opacity=".9"/><stop offset="1" stop-color="#FFE7A0" stop-opacity="0"/></radialGradient>`;
    g += `<linearGradient id="a-shine" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".85"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></linearGradient>`;
    g += `<linearGradient id="a-tilesheen" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".34"/><stop offset=".55" stop-color="#fff" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".08"/></linearGradient>`;
    g += `<filter id="a-soft" x="-30%" y="-30%" width="160%" height="160%"><feGaussianBlur stdDeviation="2.2"/></filter>`;
    return `<svg width="0" height="0" style="position:absolute;width:0;height:0;overflow:hidden" aria-hidden="true" focusable="false"><defs>${g}</defs></svg>`;
  }
  EMA.mount = (doc = document) => {
    if (doc.getElementById('ema-defs')) return;
    const box = doc.createElement('div'); box.id = 'ema-defs'; box.innerHTML = defs();
    (doc.body || doc.documentElement).prepend(box);
  };

  EMA.f = (m, k = 'r') => `url(#a${k}-${m})`;
  EMA.shadow = (cx, cy, rx, ry, k = 1) => `<ellipse class="a-sh" cx="${cx}" cy="${cy}" rx="${rx}" ry="${ry}" fill="url(#a-shadow)" opacity="${k}"/>`;
  EMA.hi = (d, o = 0.55) => `<path d="${d}" fill="#fff" opacity="${o}"/>`;
  EMA.svg = (vb, body, o = {}) => {
    const [, , vw, vh] = vb.split(/\s+/).map(Number);
    const w = o.w || o.size || vw, h = o.h || (o.size ? Math.round((o.size * vh) / vw) : vh);
    const lab = o.label ? `role="img" aria-label="${o.label}"` : 'aria-hidden="true"';
    return `<svg class="art ${o.cls || ''}" viewBox="${vb}" width="${w}" height="${h}" ${lab} ${o.style ? `style="${o.style}"` : ''} focusable="false">${body}</svg>`;
  };

  /* ── illustrations registry (filled by art-ill.js) ── */
  EMA.I = EMA.I || {};
  EMA.ill = (name, o = {}) => {
    const d = EMA.I[name] || EMA.I.sparkle;
    if (!d) return '';
    return EMA.svg(d.vb || '0 0 120 120', d.draw(o), { size: o.size || 96, cls: `ill ill-${name} ${o.anim === false ? '' : 'anim'} ${o.cls || ''}`, label: o.label });
  };

  /* ── motion for all art (idle breathing, blink, wave, pop, float); off under reduced motion ── */
  const css = `
  .art{display:block;overflow:visible;flex:none}
  .art .a-sh{transform-box:fill-box;transform-origin:center}
  .ch .ch-body{transform-box:view-box;transform-origin:100px 200px;animation:ch-breathe 3.6s ease-in-out infinite}
  .ch .ch-head{transform-box:view-box;transform-origin:100px 128px}
  .ch .ch-eye{transform-box:fill-box;transform-origin:center;animation:ch-blink 5.2s infinite}
  .ch .ch-eye.r{animation-delay:.04s}
  .ch.m-welcome .ch-armR{transform-box:view-box;transform-origin:140px 150px;animation:ch-wave 1.6s ease-in-out infinite}
  .ch.m-think .ch-head{animation:ch-tilt 4s ease-in-out infinite}
  .ch.m-wrong .ch-head{animation:ch-shake .7s ease-in-out 1}
  .ch.m-correct,.ch.m-success,.ch.m-cheer{animation:ch-pop .6s cubic-bezier(.3,1.6,.5,1) 1}
  .ch.m-celebrate .ch-body{animation:ch-jump 1.2s cubic-bezier(.4,0,.2,1) infinite}
  .ch.m-rest .ch-body{animation-duration:5.6s}
  .ch .fx-tw{transform-box:fill-box;transform-origin:center;animation:a-twinkle 1.8s ease-in-out infinite}
  .ch .fx-tw:nth-of-type(2n){animation-delay:.5s}.ch .fx-tw:nth-of-type(3n){animation-delay:1s}
  .ch .fx-up{animation:a-rise 2.4s ease-in-out infinite}
  .ch .fx-conf{transform-box:fill-box;transform-origin:center;animation:a-fall 2.6s linear infinite}
  .ill.anim .fl{transform-box:fill-box;transform-origin:center;animation:a-float 4s ease-in-out infinite}
  .ill.anim .fl2{transform-box:fill-box;transform-origin:center;animation:a-float 4.6s ease-in-out .7s infinite}
  .ill.anim .tw{transform-box:fill-box;transform-origin:center;animation:a-twinkle 2s ease-in-out infinite}
  .ill.anim .spin{transform-box:fill-box;transform-origin:center;animation:a-spin 14s linear infinite}
  @keyframes ch-breathe{0%,100%{transform:translateY(0) scaleY(1)}50%{transform:translateY(-1.2px) scaleY(1.008)}}
  @keyframes ch-blink{0%,93%,100%{transform:scaleY(1)}95.5%{transform:scaleY(.08)}}
  @keyframes ch-wave{0%,100%{transform:rotate(0)}25%{transform:rotate(-12deg)}75%{transform:rotate(8deg)}}
  @keyframes ch-tilt{0%,100%{transform:rotate(0)}50%{transform:rotate(-4deg)}}
  @keyframes ch-shake{0%,100%{transform:rotate(0)}20%{transform:rotate(-5deg)}45%{transform:rotate(4deg)}70%{transform:rotate(-2deg)}}
  @keyframes ch-pop{0%{transform:scale(.86) translateY(6px)}100%{transform:scale(1) translateY(0)}}
  @keyframes ch-jump{0%,100%{transform:translateY(0)}35%{transform:translateY(-7px)}55%{transform:translateY(0)}}
  @keyframes a-twinkle{0%,100%{transform:scale(1);opacity:1}50%{transform:scale(.55);opacity:.55}}
  @keyframes a-rise{0%{transform:translateY(4px);opacity:0}30%{opacity:1}100%{transform:translateY(-10px);opacity:0}}
  @keyframes a-fall{0%{transform:translateY(-14px) rotate(0);opacity:0}15%{opacity:1}100%{transform:translateY(26px) rotate(260deg);opacity:0}}
  @keyframes a-float{0%,100%{transform:translateY(0)}50%{transform:translateY(-3.5px)}}
  @keyframes a-spin{to{transform:rotate(360deg)}}
  .art.still,.art.still *{animation:none!important}
  html[data-motion="reduced"] .art *,html[data-motion="reduced"] .art{animation:none!important}
  @media (prefers-reduced-motion: reduce){.art *,.art{animation:none!important}}
  `;
  EMA.style = (doc = document) => {
    if (doc.getElementById('ema-css')) return;
    const s = doc.createElement('style'); s.id = 'ema-css'; s.textContent = css; doc.head.append(s);
  };
  EMA.style();
  if (document.body) EMA.mount(); else document.addEventListener('DOMContentLoaded', () => EMA.mount());
})();
