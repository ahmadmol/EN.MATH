/* EN.MATH D02 · companion3d.js: a real stylised 3D companion in raw WebGL 1.
   Self-made code only: no library, no CDN, no downloaded model or texture (licence: project-owned).
   Technique: a signed-distance-field raymarcher in one fragment shader (smooth-union clay bust, painted face decals on real
   3D eye bulges, soft key + fill + rim light, ambient occlusion, a marched soft shadow and an analytic contact shadow).
   Cast: Lama (lama: plum hijab, mustard sweater, teal pencil) and Waseem (waseem: messy black hair, round glasses, navy zip jacket).
   Integration: wraps EM.companion.mount. When EM.state.compStyle === 'gl' and WebGL works, the host gets this 3D companion with the
   same API { set(mood, line?), say(text), mood, destroy() } and the same .comp-bubble; otherwise the SVG mount runs unchanged.
   One shared, offscreen WebGL context renders every companion and copies the pixels into each host's own 2D canvas, so screens
   never pay for a second context or a second shader compile; it is released (WEBGL_lose_context) shortly after the last destroy().
   Lab: #companion-3d (moods, kind, presence, measurements) and #companion-3d?sheet=1 (all 8 moods as a 2×4 review sheet). */
(function () {
  'use strict';
  const { t } = EM;
  const FILE_BYTES = 49236; /* this file's size, measured with wc -c; shown when fetch() is unavailable (file://) */
  const MOODS = ['idle', 'think', 'correct', 'wrong', 'streak', 'sleep', 'wave', 'hint'];
  const MOOD_AR = { idle: 'هادئ', think: 'يفكّر', correct: 'صواب', wrong: 'همم', streak: 'سلسلة', sleep: 'نائم', wave: 'يحيّي', hint: 'تلميح' };
  const MOOD_EN = { idle: 'Idle', think: 'Thinking', correct: 'Correct', wrong: 'Hmm (wrong)', streak: 'Streak', sleep: 'Asleep', wave: 'Wave', hint: 'Hint' };
  const KIND_MAP = { lama: 'lama', waseem: 'waseem', lina: 'lama', zain: 'waseem', nuqta: 'waseem' };
  const kindOf = (k) => KIND_MAP[k || (EM.state.comp || {}).kind] || 'waseem';
  const kindName = (k) => (k === 'lama' ? t('لمى', 'Lama') : t('وسيم', 'Waseem'));
  const reduced = () => EM.state.motion === 'reduced';
  const presence = () => EM.state.compMode || 'full';
  const esc = (s) => String(s).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));

  /* sRGB hex -> linear rgb (the shader lights in linear space and tone-maps at the end) */
  const lin = (hex) => { const n = parseInt(hex.slice(1), 16); return [n >> 16, (n >> 8) & 255, n & 255].map((c) => Math.pow(c / 255, 2.2)); };
  const PAL = {
    lama: { skin: '#C58A63', top: '#BC861C', hij: '#4B2545', hij2: '#2C1027', iris: '#4A2A17', brow: '#3A2216', acc: '#2B8C99', tee: '#F2EEE6' },
    waseem: { skin: '#E6BA95', top: '#1A2445', hij: '#221C1E', hij2: '#3A3033', iris: '#3A2514', brow: '#1E1819', acc: '#25222A', tee: '#F3F1EC' },
  };

  /* ---------------- shaders ---------------- */
  const VS = 'attribute vec2 aP;void main(){gl_Position=vec4(aP,0.0,1.0);}';
  const FS = `
uniform vec2 uRes;
uniform float uKind, uTheme, uShadow;
uniform vec4 uBody;
uniform mat3 uBodyRot, uHeadRot;
uniform vec4 uLid, uBrow, uMouth, uMouth2;
uniform vec2 uGaze;
uniform float uBlush;
uniform vec3 uAE, uAH, uBE, uBH;
uniform vec4 uDig, uPen;
uniform vec3 cSkin, cTop, cHij, cHij2, cIris, cBrow, cAcc, cTee;
#define GY -1.55
const vec3 SA = vec3(0.55, -0.5, 0.0);
const vec3 HP = vec3(0.0, -0.12, 0.0);
const vec3 HC = vec3(0.0, 0.58, 0.0);
const vec3 EC = vec3(0.33, -0.02, 0.745);
const vec3 ER = vec3(0.155, 0.185, 0.1);
const vec3 LK = vec3(-0.5345, 0.6682, 0.5179);
const vec3 WIN = vec3(0.0, -0.15, 0.94);
const vec3 WINR = vec3(0.69, 0.76, 0.42);

float smin(float a, float b, float k){ float h = clamp(0.5 + 0.5*(b - a)/k, 0.0, 1.0); return mix(b, a, h) - k*h*(1.0 - h); }
float smax(float a, float b, float k){ return -smin(-a, -b, k); }
float sdEll(vec3 p, vec3 r){ float k0 = length(p/r); float k1 = length(p/(r*r)); return k0*(k0 - 1.0)/k1; }
float sdCap(vec3 p, vec3 a, vec3 b, float r){ vec3 pa = p - a, ba = b - a; float h = clamp(dot(pa, ba)/dot(ba, ba), 0.0, 1.0); return length(pa - ba*h) - r; }
float sdRC(vec3 p, vec3 a, vec3 b, float r1, float r2){
  vec3 ba = b - a; float l2 = dot(ba, ba); float rr = r1 - r2; float a2 = l2 - rr*rr; float il2 = 1.0/l2;
  vec3 pa = p - a; float y = dot(pa, ba); float z = y - l2;
  vec3 xv = pa*l2 - ba*y; float x2 = dot(xv, xv); float y2 = y*y*l2; float z2 = z*z*l2;
  float k = sign(rr)*rr*rr*x2;
  if (sign(z)*a2*z2 > k) return sqrt(x2 + z2)*il2 - r2;
  if (sign(y)*a2*y2 < k) return sqrt(x2 + y2)*il2 - r1;
  return (sqrt(x2*a2*il2) + y*rr)*il2 - r1;
}
vec2 opU(vec2 a, vec2 b){ return a.x < b.x ? a : b; }

vec3 toBody(vec3 p){
  vec3 b = uBodyRot*(p - vec3(0.0, GY + uBody.x, 0.0));
  b.y /= uBody.y; b.xz /= uBody.z;
  return b + vec3(0.0, GY, 0.0);
}
vec3 toHead(vec3 b){ return uHeadRot*(b - HP) + HP - HC; }
vec3 eyeL(vec3 q, float s){ vec3 e = q - vec3(EC.x*s, EC.y, EC.z); return vec3(0.94*e.x - 0.34*s*e.z, e.y, 0.34*s*e.x + 0.94*e.z); }

float drape(vec3 b){
  vec3 c = vec3(b.x, b.y, b.z*1.2);
  float d = sdRC(c, vec3(0.0, 0.22, 0.0), vec3(0.0, -0.5, 0.05), 0.46, 0.8)/1.2;
  float hem = -0.7 - 0.13*smoothstep(0.1, 0.6, b.z)*(1.0 - smoothstep(0.0, 0.55, abs(b.x)));
  d = smax(d, hem - b.y, 0.07);
  d = smin(d, sdCap(b, vec3(-0.42, -0.2, 0.5), vec3(0.5, -0.56, 0.55), 0.075), 0.12);
  return d;
}
float hair(vec3 q){
  float d = sdEll(q - vec3(0.0, 0.1, -0.06), vec3(0.965, 0.95, 0.95));
  float hl = mix(-0.5, 0.42, smoothstep(-0.6, 0.62, q.z));
  d = smax(d, hl - q.y, 0.1);
  if (d > 0.4) return d - 0.28;
  d = smin(d, sdRC(q, vec3(-0.44, 0.6, 0.48), vec3(-0.56, 0.4, 0.74), 0.13, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(-0.14, 0.7, 0.52), vec3(-0.24, 0.44, 0.85), 0.14, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(0.16, 0.7, 0.52), vec3(0.3, 0.47, 0.84), 0.14, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(0.45, 0.6, 0.46), vec3(0.62, 0.43, 0.68), 0.12, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(0.05, 0.84, 0.12), vec3(0.18, 1.1, -0.08), 0.15, 0.04), 0.1);
  d = smin(d, sdRC(q, vec3(-0.26, 0.8, 0.2), vec3(-0.38, 1.05, 0.14), 0.14, 0.04), 0.1);
  d = smin(d, sdRC(q, vec3(0.36, 0.78, 0.0), vec3(0.52, 0.98, -0.14), 0.13, 0.04), 0.1);
  d = smin(d, sdRC(q, vec3(-0.72, 0.42, 0.2), vec3(-0.9, 0.2, 0.34), 0.13, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(0.72, 0.42, 0.22), vec3(0.88, 0.22, 0.36), 0.13, 0.05), 0.08);
  d = smin(d, sdRC(q, vec3(-0.5, 0.78, -0.2), vec3(-0.66, 0.95, -0.36), 0.14, 0.04), 0.1);
  d = smin(d, sdRC(q, vec3(0.0, 0.7, -0.5), vec3(0.04, 0.86, -0.78), 0.16, 0.05), 0.1);
  return d;
}
float glasses(vec3 q){
  vec3 g = vec3(abs(q.x), q.y, q.z);
  vec3 l = g - vec3(0.33, -0.015, 0.875);
  l = vec3(0.98*l.x - 0.2*l.z, l.y, 0.2*l.x + 0.98*l.z);
  float rim = length(vec2(length(l.xy) - 0.215, l.z)) - 0.028;
  float br = sdCap(g, vec3(0.0, 0.04, 0.935), vec3(0.12, 0.02, 0.9), 0.022);
  float tm = sdCap(g, vec3(0.535, 0.03, 0.81), vec3(0.88, 0.08, 0.02), 0.022);
  return min(rim, min(br, tm));
}

vec2 map(vec3 p){
  vec3 b = toBody(p);
  float sc = min(uBody.y, uBody.z);
  vec3 SB = vec3(-SA.x, SA.y, SA.z);
  float dT = sdEll(b - vec3(0.0, -0.98, 0.0), vec3(0.8, 0.72, 0.6));
  dT = smin(dT, sdCap(b, vec3(-0.44, -0.43, 0.0), vec3(0.44, -0.43, 0.0), 0.27), 0.3);
  dT = smax(dT, GY - b.y, 0.06);
  float dA = min(sdCap(b, SA, uAE, 0.13), sdCap(b, uAE, uAH, 0.12));
  dA = min(dA, min(sdCap(b, SB, uBE, 0.13), sdCap(b, uBE, uBH, 0.12)));
  vec2 res = vec2(smin(dT, dA, 0.1), dT < dA ? 4.0 : 10.0);
  float hA = length(b - uAH) - 0.145;
  if (uDig.w > 0.01) hA = smin(hA, sdCap(b, uAH, uAH + uDig.xyz*uDig.w, 0.056), 0.05);
  float hB = length(b - uBH) - 0.145;
  float nk = sdCap(b, vec3(0.0, -0.45, 0.0), vec3(0.0, 0.1, 0.0), 0.2);
  res = opU(res, vec2(min(min(hA, hB), nk), 9.0));
  if (uPen.w > 0.5){
    vec3 a = uBH - uPen.xyz*0.2, c = uBH + uPen.xyz*0.42;
    res = opU(res, vec2(min(sdCap(b, a, c, 0.046), sdRC(b, c, c + uPen.xyz*0.17, 0.044, 0.006)), 7.0));
  }
  {
    vec3 q = toHead(b);
    float dDr = uKind < 0.5 ? drape(b) : 1e5;
    float bound = length(q) - 1.3;
    if (bound > min(res.x, dDr)){
      res = opU(res, vec2(min(bound, dDr), 2.0));
    } else {
      float dH = sdEll(q - vec3(0.0, 0.05, 0.0), vec3(0.9, 0.9, 0.86));
      dH = smin(dH, sdEll(q - vec3(0.0, -0.28, 0.1), vec3(0.7, 0.58, 0.66)), 0.25);
      dH = smin(dH, sdEll(q - vec3(0.0, -0.2, 0.82), vec3(0.075, 0.065, 0.07)), 0.08);
      if (uKind > 0.5) dH = smin(dH, sdEll(vec3(abs(q.x), q.y, q.z) - vec3(0.86, -0.07, -0.02), vec3(0.1, 0.17, 0.12)), 0.05);
      res = opU(res, vec2(dH, 1.0));
      res = opU(res, vec2(min(sdEll(eyeL(q, 1.0), ER), sdEll(eyeL(q, -1.0), ER)), 5.0));
      if (uKind < 0.5){
        float hj = smin(sdEll(q - vec3(0.0, 0.04, -0.05), vec3(0.985, 0.97, 0.95)), dDr, 0.3);
        hj = smax(hj, -sdEll(q - WIN, WINR), 0.05);
        res = opU(res, vec2(hj, 2.0));
      } else {
        res = opU(res, vec2(hair(q), 3.0));
        float gb = length(q - vec3(0.0, 0.0, 0.4)) - 1.03;
        res = opU(res, vec2(gb > res.x ? gb : glasses(q), 6.0));
      }
    }
  }
  res.x *= sc;
  return res;
}

vec3 calcN(vec3 p){
  const vec2 k = vec2(1.0, -1.0); const float e = 0.004;
  return normalize(k.xyy*map(p + k.xyy*e).x + k.yyx*map(p + k.yyx*e).x + k.yxy*map(p + k.yxy*e).x + k.xxx*map(p + k.xxx*e).x);
}
float calcAO(vec3 p, vec3 n){
  float occ = 0.0, sca = 1.0;
  for (int i = 0; i < 4; i++){ float h = 0.02 + 0.09*float(i); occ += (h - map(p + h*n).x)*sca; sca *= 0.78; }
  return clamp(1.0 - 2.4*occ, 0.0, 1.0);
}
float softShadow(vec3 ro, vec3 rd){
  float res = 1.0, t = 0.04;
  for (int i = 0; i < 24; i++){
    if (float(i) >= uShadow) break;
    float h = map(ro + rd*t).x;
    res = min(res, 6.0*h/t);
    t += clamp(h, 0.03, 0.22);
    if (res < 0.02 || t > 2.6) break;
  }
  return clamp(res, 0.0, 1.0);
}

float gDec;
vec3 faceCol(vec3 q, float aa){
  vec3 c = cSkin; gDec = 0.0;
  float front = smoothstep(0.3, 0.55, q.z);
  float s = q.x < 0.0 ? -1.0 : 1.0;
  vec2 bq = vec2(abs(q.x) - 0.5, q.y + 0.31)*vec2(6.0, 8.5);
  c = mix(c, vec3(0.86, 0.2, 0.2), exp(-dot(bq, bq))*(0.16 + 0.42*uBlush)*front);
  vec2 bp = vec2(q.x - 0.33*s, q.y - (0.33 + uBrow.x + s*uBrow.z));
  float an = -uBrow.y*s; float ca = cos(an), sa = sin(an);
  bp = vec2(ca*bp.x + sa*bp.y, -sa*bp.x + ca*bp.y);
  float xn = bp.x/0.13;
  float th = (uKind < 0.5 ? 0.026 : 0.032) - 0.008*xn*s;
  float dB = length(vec2(max(abs(bp.x) - 0.13, 0.0), bp.y - 0.02 + 0.03*xn*xn)) - th;
  float mb = smoothstep(aa, -aa, dB)*front; c = mix(c, cBrow, mb); gDec = mb;
  if (uKind < 0.5){
    vec3 e = eyeL(q, s);
    float fl = sdCap(vec3(e.xy, 0.0), vec3(0.13*s, 0.075, 0.0), vec3(0.2*s, 0.13, 0.0), 0.0) - 0.018*(1.0 - smoothstep(0.13, 0.2, abs(e.x)));
    c = mix(c, vec3(0.03, 0.02, 0.02), smoothstep(aa, -aa, fl)*front);
  }
  vec2 mp = vec2(q.x - uMouth.w, q.y + 0.5);
  float mt = uMouth2.x; mp = vec2(cos(mt)*mp.x + sin(mt)*mp.y, -sin(mt)*mp.x + cos(mt)*mp.y);
  float w = uMouth.z; float mx = clamp(mp.x/w, -1.0, 1.0);
  float yc = uMouth.x*0.075*(mx*mx - 0.4);
  float op = uMouth.y;
  float yu = yc + op*0.02*(1.0 - mx*mx);
  float yl = yc - op*0.15*sqrt(max(1.0 - mx*mx, 0.0));
  float dIn = max(max(mp.y - yu, yl - mp.y), abs(mp.x) - w);
  vec3 inside = vec3(0.2, 0.035, 0.05);
  inside = mix(inside, vec3(0.62, 0.17, 0.17), smoothstep(yl + 0.06*op, yl + 0.01, mp.y));
  inside = mix(inside, vec3(0.92, 0.89, 0.84), uMouth2.y*smoothstep(yu - 0.028*op - aa, yu - 0.028*op + aa, mp.y));
  c = mix(c, inside, smoothstep(aa, -aa, dIn)*front*smoothstep(0.02, 0.08, op));
  float dL = length(vec2(max(abs(mp.x) - w, 0.0), mp.y - yc)) - 0.016*(1.0 - 0.35*mx*mx);
  c = mix(c, mix(cBrow, vec3(0.3, 0.06, 0.08), 0.6), smoothstep(aa, -aa, dL)*front*(1.0 - smoothstep(0.1, 0.25, op)));
  return c;
}
vec3 eyeCol(vec3 q, float aa, out float glo){
  float s = q.x < 0.0 ? -1.0 : 1.0;
  vec3 e = eyeL(q, s);
  float u = clamp(e.x/ER.x, -1.0, 1.0), v = e.y/ER.y, av = aa/ER.y;
  float rt = sqrt(max(1.0 - u*u, 0.0));
  float vu = uLid.x*rt + uLid.y*u*u, vl = uLid.z*rt - uLid.w*u*u;
  float open = min(smoothstep(-av, av, vu - v), smoothstep(-av, av, v - vl));
  vec3 c = vec3(0.86, 0.84, 0.8);
  c *= 1.0 - 0.32*smoothstep(0.5, 0.0, vu - v);
  vec2 ip = e.xy - uGaze*vec2(0.048, 0.055);
  float ri = 0.118; float ir = length(ip)/ri;
  vec3 ic = cIris*(0.5 + 1.1*smoothstep(0.3, -0.95, ip.y/ri));
  ic = mix(ic, cIris*0.3, smoothstep(0.72, 1.0, ir));
  ic = mix(ic, vec3(0.006), smoothstep(0.55, 0.48, ir));
  c = mix(c, ic, smoothstep(1.0 + aa/ri, 1.0 - aa/ri, ir));
  float h1 = length(ip - vec2(-0.042, 0.045)) - 0.032;
  float h2 = length(ip - vec2(0.04, -0.048)) - 0.014;
  c = mix(c, vec3(1.0), smoothstep(aa, -aa, min(h1, h2)));
  c = mix(cSkin*0.92, c, open);
  glo = open;
  float th = uKind < 0.5 ? 0.2 : 0.13;
  float lash = smoothstep(av, -av, abs(v - vu - th*0.35) - th*(1.0 - 0.3*u*u));
  float low = smoothstep(av, -av, abs(v - vl) - 0.085)*smoothstep(-0.95, -0.6, uLid.z);
  c = mix(c, vec3(0.025, 0.018, 0.018), max(lash, low));
  return c;
}
vec3 topCol(vec3 b){
  vec3 c = cTop;
  if (uKind < 0.5){
    c *= 0.9 + 0.1*sin(b.x*58.0 + sin(b.y*9.0));
    c *= 1.0 - 0.1*smoothstep(-1.36, -1.42, b.y)*(0.5 + 0.5*sin(b.x*90.0));
  } else {
    float front = smoothstep(0.15, 0.35, b.z);
    float vw = 0.16*smoothstep(-0.8, -0.32, b.y);
    c = mix(c, cTee, smoothstep(0.01, -0.01, abs(b.x) - vw)*front*step(-0.8, b.y));
    c = mix(c, vec3(0.55, 0.57, 0.62), smoothstep(0.018, 0.008, abs(b.x))*smoothstep(-0.76, -0.8, b.y)*front);
    c *= 1.0 - 0.25*smoothstep(0.012, 0.0, abs(abs(b.x) - 0.5))*front*smoothstep(-0.8, -1.2, b.y);
  }
  return c;
}
vec3 penCol(vec3 b){
  float h = dot(b - (uBH - uPen.xyz*0.2), uPen.xyz);
  vec3 c = vec3(0.9, 0.38, 0.45);
  c = mix(c, vec3(0.72, 0.72, 0.74), step(0.07, h));
  c = mix(c, cAcc, step(0.12, h));
  c = mix(c, vec3(0.86, 0.66, 0.42), step(0.62, h));
  c = mix(c, vec3(0.05, 0.05, 0.06), step(0.74, h));
  return c;
}

vec3 shade(vec3 p, vec3 rd, float t, float aa){
  float m = map(p).y;
  vec3 n = calcN(p);
  vec3 b = toBody(p), q = toHead(b);
  vec3 alb = cSkin; float spec = 0.1, shin = 24.0, wrap = 0.5, sss = 0.0, glo = 0.0;
  if (m < 1.5){ alb = faceCol(q, aa); sss = 1.0 - gDec; spec = 0.09*(1.0 - gDec); }
  else if (m < 2.5){
    alb = cHij;
    float dw = sdEll(q - WIN, WINR);
    alb = mix(alb, cHij2, smoothstep(0.075, 0.05, dw)*smoothstep(-0.3, -0.1, q.y));
    alb *= 0.92 + 0.08*sin(atan(b.x, b.z)*7.0 + b.y*3.0);
    spec = 0.09; shin = 16.0;
  }
  else if (m < 3.5){ alb = cHij*(0.85 + 0.3*smoothstep(0.2, 0.9, n.y)); spec = 0.16; shin = 18.0; wrap = 0.35; }
  else if (m < 4.5){ alb = topCol(b); spec = 0.03; shin = 8.0; }
  else if (m < 5.5){ alb = eyeCol(q, aa, glo); spec = mix(0.05, 1.6, glo); shin = mix(20.0, 160.0, glo); wrap = 0.2; sss = 1.0 - glo; }
  else if (m < 6.5){ alb = cAcc; spec = 0.8; shin = 80.0; wrap = 0.2; }
  else if (m < 7.5){ alb = penCol(b); spec = 0.35; shin = 50.0; wrap = 0.3; }
  else if (m < 9.5){ sss = 1.0; }
  else { alb = cTop*(uKind < 0.5 ? 0.95 + 0.05*sin(b.y*60.0) : 1.0); spec = 0.03; shin = 8.0; }
  float ndl = dot(n, LK);
  float dif = clamp((ndl + wrap)/(1.0 + wrap), 0.0, 1.0);
  float sh = dif > 0.0 ? softShadow(p + n*0.012, LK) : 0.0;
  if (m < 1.5) sh = mix(0.45, 1.0, sh);
  float ao = calcAO(p, n);
  vec3 key = vec3(1.0, 0.93, 0.84)*2.3;
  vec3 col = alb*key*dif*mix(0.42, 1.0, sh);
  col += sss*alb*vec3(0.55, 0.14, 0.06)*smoothstep(-0.35, 0.15, ndl)*(1.0 - smoothstep(0.15, 0.7, ndl))*mix(0.5, 1.0, sh);
  float sky = 0.5 + 0.5*n.y;
  col += alb*mix(vec3(0.32, 0.25, 0.22), vec3(0.5, 0.58, 0.75), sky)*0.75*ao;
  vec3 F = normalize(vec3(0.75, 0.05, 0.55));
  col += alb*vec3(0.4, 0.48, 0.7)*clamp(dot(n, F), 0.0, 1.0)*0.4*ao;
  float fr = pow(1.0 - clamp(dot(n, -rd), 0.0, 1.0), 3.0);
  vec3 rimC = mix(vec3(1.0, 0.92, 0.85), vec3(0.75, 0.85, 1.0), uTheme)*(0.5 + 0.6*uTheme);
  col += rimC*fr*smoothstep(-0.2, 0.5, dot(n, normalize(vec3(0.7, 0.35, -0.6))))*ao*0.9;
  vec3 H = normalize(LK - rd);
  col += key*spec*pow(max(dot(n, H), 0.0), shin)*sh*clamp(ndl*3.0, 0.0, 1.0);
  return col;
}
vec3 aces(vec3 x){ return clamp((x*(2.51*x + 0.03))/(x*(2.43*x + 0.59) + 0.14), 0.0, 1.0); }

void main(){
  vec2 uv = (2.0*gl_FragCoord.xy - uRes)/uRes.y;
  vec3 ro = vec3(0.0, 0.55, 9.5);
  vec3 ww = normalize(vec3(0.0, 0.1, 0.0) - ro), uu = normalize(cross(ww, vec3(0.0, 1.0, 0.0))), vv = cross(uu, ww);
  const float FL = 5.1;
  vec3 rd = normalize(uv.x*uu + uv.y*vv + FL*ww);
  float pa = 2.0/(uRes.y*FL);
  vec3 bmn = vec3(-1.8, -1.65, -1.35), bmx = vec3(1.8, 2.0, 1.5);
  vec3 i0 = (bmn - ro)/rd, i1 = (bmx - ro)/rd;
  vec3 tl = min(i0, i1), th = max(i0, i1);
  float tn = max(max(tl.x, tl.y), tl.z), tf = min(min(th.x, th.y), th.z);
  float alpha = 0.0; vec3 col = vec3(0.0);
  if (tn < tf && tf > 0.0){
    float t = max(tn, 0.0), mr = 1e9, tm = t, tHit = -1.0;
    for (int i = 0; i < 96; i++){
      float d = map(ro + rd*t).x;
      float r = d/t; if (r < mr){ mr = r; tm = t; }
      if (d < 0.0006*t){ tHit = t; break; }
      t += d*0.9;
      if (t > tf) break;
    }
    if (tHit > 0.0) alpha = 1.0; else { alpha = clamp(1.0 - mr/pa, 0.0, 1.0); tHit = tm; }
    if (alpha > 0.0) col = shade(ro + rd*tHit, rd, tHit, pa*tHit*0.75);
  }
  float sa = 0.0;
  if (rd.y < 0.0 && alpha < 1.0){
    vec3 g = ro + rd*((GY - ro.y)/rd.y);
    float d0 = map(g + vec3(0.0, 0.04, 0.0)).x;
    float d1 = map(g + vec3(LK.x, 0.0, LK.z)*0.35 + vec3(0.0, 0.3, 0.0)).x;
    sa = 0.3*(1.0 - smoothstep(0.0, 0.55, d1)) + 0.28*(1.0 - smoothstep(0.0, 0.14, d0));
    sa *= mix(1.0, 1.6, uTheme)*smoothstep(1.6, 0.6, length(g.xz*vec2(0.8, 1.2)));
  }
  col = pow(aces(col*0.9), vec3(0.4545));
  gl_FragColor = vec4(col*alpha, alpha) + (1.0 - alpha)*vec4(0.0, 0.0, 0.0, clamp(sa, 0.0, 0.6));
}`;

  /* ---------------- shared renderer: one offscreen context for every companion ---------------- */
  const R = { gl: null, cv: null, loc: {}, compileMs: 0, users: 0, rt: 0, failed: false, tq: null, lose: null, prec: '', w: 0, h: 0 };
  function initGL() {
    if (R.gl && !R.gl.isContextLost()) return true;
    if (R.failed) return false;
    const cv = document.createElement('canvas'); cv.width = 64; cv.height = 64;
    let gl = null;
    try { gl = cv.getContext('webgl', { alpha: true, premultipliedAlpha: true, antialias: false, depth: false, stencil: false, preserveDrawingBuffer: false, powerPreference: 'low-power' }); } catch (e) { gl = null; }
    if (!gl) { R.failed = true; return false; }
    const hp = gl.getShaderPrecisionFormat(gl.FRAGMENT_SHADER, gl.HIGH_FLOAT); R.prec = hp && hp.precision > 0 ? 'highp' : 'mediump';
    const t0 = performance.now();
    const mk = (type, src) => { const s = gl.createShader(type); gl.shaderSource(s, src); gl.compileShader(s); return s; };
    const vs = mk(gl.VERTEX_SHADER, VS), fs = mk(gl.FRAGMENT_SHADER, 'precision ' + R.prec + ' float;\n' + FS);
    const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs); gl.bindAttribLocation(pr, 0, 'aP'); gl.linkProgram(pr);
    const ok = gl.getProgramParameter(pr, gl.LINK_STATUS);
    R.compileMs = performance.now() - t0;
    if (!ok) { console.error('[companion3d] shader failed:', gl.getShaderInfoLog(fs) || gl.getProgramInfoLog(pr)); R.failed = true; const x = gl.getExtension('WEBGL_lose_context'); x && x.loseContext(); return false; }
    gl.useProgram(pr);
    const buf = gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER, buf); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW);
    gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
    gl.disable(gl.BLEND); gl.disable(gl.DEPTH_TEST);
    R.loc = {}; const n = gl.getProgramParameter(pr, gl.ACTIVE_UNIFORMS);
    for (let i = 0; i < n; i++) { const a = gl.getActiveUniform(pr, i); R.loc[a.name] = gl.getUniformLocation(pr, a.name); }
    R.tq = gl.getExtension('EXT_disjoint_timer_query'); R.lose = gl.getExtension('WEBGL_lose_context');
    cv.addEventListener('webglcontextlost', (e) => { e.preventDefault(); if (R.cv === cv) { R.gl = null; R.cv = null; } }, false);
    R.gl = gl; R.cv = cv; R.w = 64; R.h = 64; R.pal = null;
    /* first draw: drivers often finish compiling the program here, so it is timed separately */
    const t1 = performance.now(), I = new Float32Array([1, 0, 0, 0, 1, 0, 0, 0, 1]);
    gl.viewport(0, 0, 8, 8); U('uRes', 8, 8); U('uBody', 0, 1, 1, 0); gl.uniformMatrix3fv(R.loc.uBodyRot, false, I); gl.uniformMatrix3fv(R.loc.uHeadRot, false, I);
    gl.drawArrays(gl.TRIANGLES, 0, 3); gl.readPixels(0, 0, 1, 1, gl.RGBA, gl.UNSIGNED_BYTE, new Uint8Array(4));
    R.firstMs = performance.now() - t1;
    /* software rasterisers (SwiftShader, llvmpipe, WARP) run on the CPU: cap them at 10 fps to protect battery and the review pipeline */
    const dbg = gl.getExtension('WEBGL_debug_renderer_info'); R.renderer = dbg ? String(gl.getParameter(dbg.UNMASKED_RENDERER_WEBGL)) : '';
    R.soft = /swiftshader|llvmpipe|basic render|software|warp/i.test(R.renderer);
    return true;
  }
  function acquire() { clearTimeout(R.rt); if (!initGL()) return false; R.users++; return true; }
  function release() {
    R.users = Math.max(0, R.users - 1); clearTimeout(R.rt);
    if (R.users === 0) R.rt = setTimeout(() => { if (R.users || !R.gl) return; const x = R.lose; R.gl = null; R.cv = null; R.pal = null; x && x.loseContext(); }, 1500);
  }
  const U = (name, ...v) => { const l = R.loc[name]; if (!l) return; const g = R.gl; v.length === 1 ? g.uniform1f(l, v[0]) : v.length === 2 ? g.uniform2f(l, v[0], v[1]) : v.length === 3 ? g.uniform3f(l, v[0], v[1], v[2]) : g.uniform4f(l, v[0], v[1], v[2], v[3]); };
  /* rotation matrix R = Ry(yaw)·Rx(pitch)·Rz(roll), uploaded row-major so GLSL receives its transpose (= inverse) */
  function rot(yaw, pitch, roll) {
    const cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch), cr = Math.cos(roll), sr = Math.sin(roll);
    const X = [[1, 0, 0], [0, cp, -sp], [0, sp, cp]], Y = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]], Z = [[cr, -sr, 0], [sr, cr, 0], [0, 0, 1]];
    const mul = (A, B) => A.map((r) => [0, 1, 2].map((j) => r[0] * B[0][j] + r[1] * B[1][j] + r[2] * B[2][j]));
    return new Float32Array([].concat(...mul(mul(Y, X), Z)));
  }
  /* draw one frame of state s into the w×h corner of the shared canvas, then copy it to ctx */
  function drawInto(s, w, h, ctx) {
    const gl = R.gl; if (!gl) return false;
    if (w > R.w || h > R.h) { R.w = Math.max(R.w, w); R.h = Math.max(R.h, h); R.cv.width = R.w; R.cv.height = R.h; }
    gl.viewport(0, 0, w, h);
    if (R.pal !== s.kind) { const P = PAL[s.kind]; [['cSkin', 'skin'], ['cTop', 'top'], ['cHij', 'hij'], ['cHij2', 'hij2'], ['cIris', 'iris'], ['cBrow', 'brow'], ['cAcc', 'acc'], ['cTee', 'tee']].forEach(([u, k]) => U(u, ...lin(P[k]))); U('uKind', s.kind === 'lama' ? 0 : 1); R.pal = s.kind; }
    const v = s.v;
    U('uRes', w, h); U('uTheme', EM.state.theme === 'dark' ? 1 : 0); U('uShadow', s.shadow || 14);
    U('uBody', v.bounce, v.sy, 1 / Math.sqrt(v.sy), 0);
    gl.uniformMatrix3fv(R.loc.uBodyRot, false, rot(0, v.lean, v.sway));
    gl.uniformMatrix3fv(R.loc.uHeadRot, false, rot(v.hy, v.hp, v.hr));
    const k = Math.min(1, v.blink);
    U('uLid', v.U + (-0.32 - v.U) * k, v.cu + (0.3 - v.cu) * k, v.Lo + (-0.33 - v.Lo) * k, v.cl + (-0.3 - v.cl) * k);
    U('uBrow', v.by, v.ba, v.bs, 0); U('uMouth', v.mc, Math.max(0, v.mo + v.talk), v.mw, v.ms); U('uMouth2', v.mt, v.te, 0, 0);
    U('uGaze', v.gx, v.gy); U('uBlush', v.bl);
    U('uAE', v.aex, v.aey, v.aez); U('uAH', v.ahx, v.ahy, v.ahz); U('uBE', v.bex, v.bey, v.bez); U('uBH', v.bhx, v.bhy, v.bhz);
    const dl = Math.hypot(v.ddx, v.ddy, v.ddz) || 1; U('uDig', v.ddx / dl, v.ddy / dl, v.ddz / dl, v.dlen);
    const pl = Math.hypot(v.px, v.py, v.pz) || 1; U('uPen', v.px / pl, v.py / pl, v.pz / pl, s.kind === 'lama' ? 1 : 0);
    gl.drawArrays(gl.TRIANGLES, 0, 3);
    ctx.clearRect(0, 0, w, h); ctx.drawImage(R.cv, 0, R.h - h, w, h, 0, 0, w, h);
    return true;
  }

  /* ---------------- rig: mood targets ---------------- */
  /* lid [U upper, cu, Lo lower, cl] in eye units; brow [dy, inner angle, asym]; mouth [curve, open, half width, shift]; m2 [tilt, teeth];
     gaze [x,y] with weight gw against the pointer; head [yaw, pitch, roll]; body [lean forward, sway] */
  const FACE = {
    idle: { lid: [1, 0, -1, 0], brow: [0, 0, 0], mouth: [0.55, 0, 0.12, 0], m2: [0, 0], gaze: [0, 0], gw: 0, head: [0, 0, 0.03], body: [0, 0], blush: 0.25 },
    think: { lid: [0.42, 0.06, -1, 0], brow: [0.02, -0.12, 0.07], mouth: [-0.15, 0, 0.07, 0.07], m2: [0.22, 0], gaze: [0.7, 0.8], gw: 0.92, head: [0.16, -0.12, -0.1], body: [0, -0.02], blush: 0.2 },
    correct: { lid: [1, 0, 0.02, 0.85], brow: [0.05, 0.05, 0], mouth: [1, 0.5, 0.15, 0], m2: [0, 1], gaze: [0, 0.1], gw: 0.4, head: [0, 0.02, -0.08], body: [0, 0], blush: 0.8 },
    wrong: { lid: [0.55, -0.05, -1, 0], brow: [0.01, 0.1, 0.05], mouth: [-0.06, 0, 0.085, -0.06], m2: [-0.2, 0], gaze: [-0.45, -0.55], gw: 0.88, head: [-0.12, 0.1, 0.1], body: [0.03, 0.03], blush: 0.2 },
    streak: { lid: [0.06, -0.9, 0.06, 0.9], brow: [0.07, 0.08, 0], mouth: [1, 0.85, 0.17, 0], m2: [0, 1], gaze: [0, 0], gw: 0.5, head: [0, -0.12, 0.08], body: [0, 0], blush: 1 },
    sleep: { lid: [-0.3, 0.35, -0.3, -0.35], brow: [-0.03, 0.05, 0], mouth: [0.1, 0.25, 0.045, 0], m2: [0, 0], gaze: [0, -0.3], gw: 1, head: [0, 0.24, 0.2], body: [0.06, 0.04], blush: 0.35 },
    wave: { lid: [1, 0, -0.45, 0.6], brow: [0.05, 0.03, 0], mouth: [0.9, 0.4, 0.15, 0], m2: [0, 0.6], gaze: [0, 0], gw: 0.3, head: [0.08, 0, -0.1], body: [0, 0], blush: 0.5 },
    hint: { lid: [1.05, 0, -1, 0], brow: [0.08, -0.08, 0.04], mouth: [0.45, 0.3, 0.08, 0.02], m2: [0.05, 0], gaze: [0, 0], gw: 0.6, head: [-0.08, -0.12, 0.1], body: [0.17, 0.04], blush: 0.35 },
  };
  /* arm poses on the +x side: [elbow, hand, digit dir+len]; the B arm mirrors x */
  const ARM = {
    down: [[0.8, -0.8, 0.06], [0.84, -1.1, 0.2]], front: [[0.76, -0.86, 0.32], [0.4, -0.96, 0.62]], sleepy: [[0.78, -0.84, 0.14], [0.56, -1.12, 0.46]],
    chin: [[0.62, -0.92, 0.5], [0.22, -0.4, 0.74]], thumb: [[0.92, -0.84, 0.32], [0.68, -0.5, 0.62], [0, 1, 0.1, 0.16]],
    pump: [[1.02, -0.22, 0.16], [0.92, 0.4, 0.28]], wave: [[1.02, -0.26, 0.14], [1.14, 0.4, 0.22]], finger: [[0.9, -0.62, 0.4], [0.68, -0.12, 0.66], [0, 1, 0.12, 0.22]],
    penThink: [[0.64, -0.92, 0.5], [0.3, -0.56, 0.76]], penUp: [[0.94, -0.62, 0.36], [0.66, -0.16, 0.64]],
  };
  const PEN = { front: [-0.55, 0.8, 0.22], penThink: [-0.35, 0.92, 0.14], penUp: [-0.08, 1, 0.12], sleepy: [-0.7, 0.55, 0.3], down: [-0.2, 0.3, 0.9] };
  const ARMS = {
    lama: { idle: ['down', 'front'], think: ['down', 'penThink'], correct: ['thumb', 'front'], wrong: ['down', 'front'], streak: ['pump', 'front'], sleep: ['down', 'sleepy'], wave: ['wave', 'front'], hint: ['down', 'penUp'] },
    waseem: { idle: ['down', 'down'], think: ['chin', 'down'], correct: ['thumb', 'down'], wrong: ['down', 'down'], streak: ['pump', 'down'], sleep: ['down', 'down'], wave: ['wave', 'down'], hint: ['finger', 'down'] },
  };
  /* spring channels: name -> [stiffness, damping ratio] */
  const CH = { U: [260, 0.9], cu: [260, 0.9], Lo: [220, 0.9], cl: [220, 0.9], by: [160, 0.7], ba: [160, 0.7], bs: [160, 0.7], mc: [180, 0.75], mo: [200, 0.7], mw: [180, 0.8], ms: [140, 0.8], mt: [140, 0.8], te: [200, 1],
    gx: [140, 0.85], gy: [140, 0.85], hy: [60, 0.6], hp: [60, 0.55], hr: [55, 0.6], lean: [45, 0.6], sway: [45, 0.6], sy: [170, 0.32], bl: [60, 1],
    aex: [70, 0.55], aey: [70, 0.55], aez: [70, 0.55], ahx: [70, 0.5], ahy: [70, 0.5], ahz: [70, 0.5], bex: [70, 0.55], bey: [70, 0.55], bez: [70, 0.55], bhx: [70, 0.5], bhy: [70, 0.5], bhz: [70, 0.5],
    ddx: [90, 0.8], ddy: [90, 0.8], ddz: [90, 0.8], dlen: [110, 0.6], px: [70, 0.7], py: [70, 0.7], pz: [70, 0.7] };

  function makeState(kind) {
    const s = { kind, mood: 'idle', x: {}, vel: {}, tgt: {}, v: null, ptr: [0, 0], ptrOn: 0, time: 0, blinkT: 1.6 + Math.random() * 2, blinkP: -1, hop: [], talkUntil: 0, moodT: 0, look: [0, 0], lookT: 2 };
    Object.keys(CH).forEach((k) => { s.x[k] = 0; s.vel[k] = 0; s.tgt[k] = 0; });
    s.tgt.sy = s.x.sy = 1;
    return s;
  }
  function target(s, mood) {
    const f = FACE[mood] || FACE.idle, T = s.tgt;
    [T.U, T.cu, T.Lo, T.cl] = f.lid; [T.by, T.ba, T.bs] = f.brow; [T.mc, T.mo, T.mw, T.ms] = f.mouth; [T.mt, T.te] = f.m2; T.bl = f.blush;
    [T.lean, T.sway] = f.body; T.sy = 1;
    const [a, bName] = ARMS[s.kind][mood] || ARMS[s.kind].idle, A = ARM[a], B = ARM[bName];
    [T.aex, T.aey, T.aez] = A[0]; [T.ahx, T.ahy, T.ahz] = A[1];
    [T.bex, T.bey, T.bez] = [-B[0][0], B[0][1], B[0][2]]; [T.bhx, T.bhy, T.bhz] = [-B[1][0], B[1][1], B[1][2]];
    const d = A[2] || [0, 1, 0, 0]; [T.ddx, T.ddy, T.ddz, T.dlen] = d;
    const pen = PEN[bName] || PEN.front; [T.px, T.py, T.pz] = [-pen[0], pen[1], pen[2]];
    aim(s);
  }
  /* gaze and head blend the pointer with the mood's own look */
  function aim(s) {
    const f = FACE[s.mood] || FACE.idle, w = f.gw, T = s.tgt;
    const px = s.ptrOn ? s.ptr[0] : s.look[0], py = s.ptrOn ? s.ptr[1] : s.look[1];
    T.gx = f.gaze[0] * w + px * (1 - w); T.gy = f.gaze[1] * w + py * (1 - w);
    T.hy = f.head[0] + px * 0.22 * (1 - w); T.hp = f.head[1] - py * 0.12 * (1 - w); T.hr = f.head[2];
  }
  function snap(s) { Object.keys(CH).forEach((k) => { s.x[k] = s.tgt[k]; s.vel[k] = 0; }); s.hop = []; s.talkUntil = 0; compose(s, false); }
  function step(s, dt) {
    s.time += dt; s.moodT += dt;
    Object.keys(CH).forEach((k) => { const [K, z] = CH[k], c = 2 * Math.sqrt(K) * z; s.vel[k] += (K * (s.tgt[k] - s.x[k]) - c * s.vel[k]) * dt; s.x[k] += s.vel[k] * dt; });
    /* blink: a quick close every 2.5-6 s (and sometimes twice) */
    if (s.blinkP < 0) { s.blinkT -= dt; if (s.blinkT <= 0 && s.mood !== 'sleep') s.blinkP = 0; }
    else { s.blinkP += dt / 0.15; if (s.blinkP >= 1) { s.blinkP = -1; s.blinkT = Math.random() < 0.18 ? 0.18 : 2.5 + Math.random() * 3.5; } }
    /* idle look-around when the pointer is quiet */
    if (!s.ptrOn) { s.lookT -= dt; if (s.lookT <= 0) { s.lookT = 1.8 + Math.random() * 2.6; s.look = Math.random() < 0.45 ? [0, 0] : [(Math.random() - 0.5) * 0.9, (Math.random() - 0.4) * 0.5]; aim(s); } }
    compose(s, true);
  }
  /* procedural layers on top of the springs: breathing, hops, wave, fist pump, talking, micro-sway */
  function compose(s, anim) {
    const x = s.x, v = Object.assign({}, x), T = s.time;
    v.blink = s.blinkP >= 0 ? Math.sin(Math.PI * s.blinkP) : 0; v.talk = 0; v.bounce = 0; v.sy = x.sy;
    if (anim) {
      const br = Math.sin(T * 2 * Math.PI / (s.mood === 'sleep' ? 4.6 : 3.4));
      v.sy *= 1 + br * (s.mood === 'sleep' ? 0.022 : 0.012); v.hp += br * 0.012; v.hr += Math.sin(T * 0.7) * 0.018; v.hy += Math.sin(T * 0.43) * 0.02;
      if (s.hop.length) { const k = s.hop[0].p, h = s.hop[0]; v.bounce = h.h * 4 * k * (1 - k); v.sy *= 1 + 0.07 * Math.sin(Math.PI * k); }
      if (s.mood === 'wave' && s.moodT < 2.6) { const w = Math.sin(s.moodT * 11) * Math.min(1, s.moodT * 3); v.ahx += w * 0.1; v.aex += w * 0.03; v.ahz += w * 0.03; }
      if (s.mood === 'streak' && s.moodT < 1.4) { const w = Math.abs(Math.sin(s.moodT * 9)); v.ahy += w * 0.09; v.aey += w * 0.04; }
      if (performance.now() < s.talkUntil) v.talk = 0.12 + 0.12 * Math.sin(T * 17) + 0.06 * Math.sin(T * 29);
    }
    v.sy = Math.max(0.8, Math.min(1.2, v.sy));
    s.v = v;
  }
  function stepHops(s, dt) {
    if (!s.hop.length) return;
    const h = s.hop[0]; h.p += dt / h.d;
    if (h.p >= 1) { s.hop.shift(); s.vel.sy -= 2.4; }
  }
  function setMood(s, mood, anim) {
    s.mood = mood; s.moodT = 0; target(s, mood);
    if (!anim) { snap(s); return; }
    if (mood === 'correct') s.hop = [{ p: 0, d: 0.42, h: 0.22 }];
    if (mood === 'streak') s.hop = [{ p: 0, d: 0.4, h: 0.26 }, { p: 0, d: 0.34, h: 0.14 }];
    if (mood === 'wave') s.vel.hp += 1.4;
    if (mood === 'wrong') s.vel.hr -= 0.5;
  }

  /* ---------------- the animation loop: one rAF for every live companion ---------------- */
  const live = new Set(); let raf = 0, lastT = 0;
  const running = (c) => c.alive && c.visible && !document.hidden && !reduced() && c.host.style.display !== 'none';
  function kick() { if (!raf && [...live].some(running)) { lastT = performance.now(); raf = requestAnimationFrame(frame); } }
  function frame(now) {
    raf = 0; const dt = Math.min(0.05, Math.max(0, (now - lastT) / 1000)); lastT = now; let any = false;
    live.forEach((c) => {
      if (!c.host.isConnected) { c.api.destroy(); return; }
      if (!running(c)) return; any = true;
      stepHops(c.s, dt); step(c.s, dt);
      if (now - c.last >= (R.soft ? Math.max(c.minFrame, 100) : c.minFrame) - 1) { c.last = now; c.render(); }
    });
    if (any) raf = requestAnimationFrame(frame);
  }
  document.addEventListener('visibilitychange', kick);
  window.addEventListener('pointermove', (ev) => {
    live.forEach((c) => {
      if (!c.alive || reduced()) return; const r = c.cv.getBoundingClientRect(); if (!r.width) return;
      const dx = (ev.clientX - (r.left + r.width / 2)) / 160, dy = -(ev.clientY - (r.top + r.height * 0.38)) / 160;
      c.s.ptr = [Math.max(-1, Math.min(1, dx)), Math.max(-1, Math.min(1, dy))]; c.s.ptrOn = 1; clearTimeout(c.ptrT); c.ptrT = setTimeout(() => { c.s.ptrOn = 0; aim(c.s); }, 2500);
      aim(c.s); c.poke();
    });
  }, { passive: true });

  /* ---------------- mount ---------------- */
  function mountGL(host, o = {}) {
    /* hidden presence: nothing is shown, so no GL context is spent (the SVG mount applies the same hide rule) */
    if (presence() === 'hidden' && !o.always) return null;
    if (!acquire()) return null;
    const kind = KIND_MAP[o.kind] || kindOf();
    const size = o.size || 120, cssH = Math.round(size * 236 / 200), dpr = Math.min(2, window.devicePixelRatio || 1);
    const still = reduced();
    const scale = o.scale || Math.min(1, Math.sqrt((still ? 400000 : o.maxPx || 90000) / (size * cssH * dpr * dpr)));
    host.classList.add('comp-host', 'comp-gl'); host.style.width = size + 'px';
    const cname = ((EM.state.comp || {}).name || '').trim() || kindName(kind);
    host.innerHTML = `<div class="comp-art" role="img" aria-label="${esc(cname)}"><canvas class="c3-cv" style="width:${size}px;height:${cssH}px"></canvas><span class="c3-zz" aria-hidden="true" hidden>z<small>z</small></span></div>${o.bubble ? '<div class="comp-bubble" hidden></div>' : ''}`;
    const art = host.querySelector('.comp-art'), cv = host.querySelector('canvas'), zz = host.querySelector('.c3-zz'), bub = host.querySelector('.comp-bubble');
    cv.width = Math.max(16, Math.round(size * dpr * scale)); cv.height = Math.max(16, Math.round(cssH * dpr * scale));
    const ctx = cv.getContext('2d');
    const s = makeState(kind); s.shadow = o.measure ? 20 : 14;
    let alive = true, sleepT = 0, backT = 0;
    const times = [], gpu = []; let q = null;
    const c = { host, cv, s, alive: true, visible: false, last: 0, minFrame: 1000 / (o.fps || 30), ptrT: 0 };
    c.render = () => {
      if (!R.gl && !initGL()) return;
      const t0 = performance.now();
      let qq = null;
      if (o.measure && R.tq && !q) { qq = R.tq.createQueryEXT(); R.tq.beginQueryEXT(R.tq.TIME_ELAPSED_EXT, qq); }
      drawInto(s, cv.width, cv.height, ctx);
      if (qq) { R.tq.endQueryEXT(R.tq.TIME_ELAPSED_EXT); q = qq; }
      if (o.measure) { R.gl.finish(); times.push(performance.now() - t0); if (times.length > 120) times.shift(); }
      if (q && R.tq.getQueryObjectEXT(q, R.tq.QUERY_RESULT_AVAILABLE_EXT)) {
        if (!R.gl.getParameter(R.tq.GPU_DISJOINT_EXT)) { gpu.push(R.tq.getQueryObjectEXT(q, R.tq.QUERY_RESULT_EXT) / 1e6); if (gpu.length > 120) gpu.shift(); }
        R.tq.deleteQueryEXT(q); q = null;
      }
      zz.hidden = s.mood !== 'sleep';
    };
    const stillFrame = () => { if (!alive) return; snap(s); c.render(); };
    const say = (text, ms = 2600) => {
      if (!bub || !text || presence() !== 'full') return; bub.textContent = text; bub.hidden = false;
      EM.anim(bub, [{ opacity: 0, transform: 'translateY(6px) scale(.96)' }, { opacity: 1, transform: 'none' }], { duration: 240 });
      clearTimeout(bub._t); bub._t = setTimeout(() => { if (alive) bub.hidden = true; }, ms);
      if (!reduced()) s.talkUntil = performance.now() + Math.min(1800, 300 + text.length * 45);
    };
    const set = (m, text) => {
      if (!alive) return; setMood(s, MOODS.includes(m) ? m : 'idle', !reduced());
      if (text !== undefined) say(text === true ? EM.companion.line(m) : text);
      clearTimeout(backT);
      if (!['idle', 'sleep', 'think'].includes(m) && o.settle !== false) backT = setTimeout(() => { if (alive) { setMood(s, o.mood || 'idle', !reduced()); if (reduced()) stillFrame(); } }, 2400);
      if (reduced()) stillFrame(); else kick();
      poke();
    };
    const poke = () => {
      clearTimeout(sleepT); if (!alive || o.doze === false) return;
      if (s.mood === 'sleep' && !o.mood) { set('wave'); return; }
      sleepT = setTimeout(() => { if (alive && s.mood === 'idle') { setMood(s, 'sleep', !reduced()); if (reduced()) stillFrame(); } }, o.dozeMs || 20000);
    };
    c.poke = poke;
    const tap = () => { EM.feedback('tap'); set(s.mood === 'sleep' ? 'wave' : ['wave', 'think', 'hint'][Math.floor(Math.random() * 3)], true); };
    const offFb = o.react === false ? () => {} : EM.on('feedback', ({ kind: k }) => { const m = { correct: 'correct', wrong: 'wrong', reward: 'streak' }[k]; if (m) set(m); });
    const io = 'IntersectionObserver' in window ? new IntersectionObserver((en) => { c.visible = en[en.length - 1].isIntersecting; if (c.visible) { reduced() ? stillFrame() : kick(); } }, { rootMargin: '40px' }) : null;
    if (io) io.observe(cv); else c.visible = true;
    setMood(s, o.mood || 'idle', false);
    art.addEventListener('click', tap);
    live.add(c);
    if (!io) { reduced() ? stillFrame() : kick(); }
    if (o.greet) setTimeout(() => set('wave', o.greet === true ? true : o.greet), 350);
    const api = {
      set, say, get mood() { return s.mood; }, kind, gl: true,
      destroy() { if (!alive) return; alive = false; c.alive = false; clearTimeout(sleepT); clearTimeout(backT); clearTimeout(c.ptrT); if (bub) clearTimeout(bub._t); io && io.disconnect(); offFb(); art.removeEventListener('click', tap); live.delete(c); if (q && R.tq && R.gl) R.tq.deleteQueryEXT(q); release(); },
      stats() { return { times: times.slice(), gpu: gpu.slice(), w: cv.width, h: cv.height, cssW: size, cssH, dpr, scale }; },
    };
    c.api = api; host._comp = api;
    return api;
  }

  /* render one settled mood into a 2D canvas (review sheets); returns the time it took */
  function stillInto(canvas, kind, mood) {
    if (!acquire()) return -1;
    const s = makeState(KIND_MAP[kind] || 'waseem'); setMood(s, mood, false); s.blinkP = -1;
    const t0 = performance.now(); drawInto(s, canvas.width, canvas.height, canvas.getContext('2d')); R.gl.finish();
    const ms = performance.now() - t0; release(); return ms;
  }

  /* ---------------- wrap the SVG companion ---------------- */
  const svgMount = EM.companion.mount;
  EM.companion.mount = function (host, o = {}) {
    if (EM.state.compStyle === 'gl') { const api = mountGL(host, o); if (api) return api; }
    return svgMount(host, o);
  };
  EM.companion3d = {
    available: () => initGL(), mount: mountGL, still: stillInto, kindOf, MOODS,
    info: () => ({ compileMs: R.compileMs, firstMs: R.firstMs, prec: R.prec, timer: !!R.tq, ok: !!R.gl, failed: R.failed, soft: R.soft }),
  };

  /* ---------------- styles ---------------- */
  const css = document.createElement('style');
  css.textContent = `.comp-gl .comp-art{position:relative;line-height:0}.comp-gl canvas{display:block}
  .c3-zz{position:absolute;top:6%;inset-inline-end:8%;font:700 17px/1 Inter,sans-serif;color:var(--ink-2,#666);opacity:.75;direction:ltr}.c3-zz small{font-size:12px;margin-left:2px;vertical-align:9px}
  body:not([data-motion="reduced"]) .c3-zz{animation:c3-zz 2.6s ease-in-out infinite}@keyframes c3-zz{50%{transform:translateY(-5px);opacity:.35}}
  .c3-stage{display:flex;flex-direction:column;align-items:center;padding-top:70px !important;min-height:330px;justify-content:flex-end}
  .c3-stage .comp-bubble{inset-inline-start:auto;inset-inline-end:-6px}
  .c3-off{min-height:200px;display:grid;place-items:center;text-align:center}
  .c3-lbl{display:block;margin:12px 0 6px}.c3-row{display:flex;flex-wrap:wrap;gap:6px}.c3-row .chip{cursor:pointer}
  .c3-meas{margin-top:14px}.c3-meas h3{margin:0 0 6px}.c3-m{display:flex;justify-content:space-between;gap:10px;padding:7px 0;border-top:1px solid var(--line);font-size:calc(var(--fs)*13px)}
  .c3-m:first-of-type{border-top:0}.c3-m bdi{font-weight:600;text-align:end}
  .c3-sheet{display:grid;grid-template-columns:1fr 1fr;gap:6px 8px;margin-top:2px}
  .c3-tile{margin:0;position:relative;display:flex;flex-direction:column;align-items:center;border-radius:14px;background:color-mix(in srgb,var(--paper) 70%,transparent);box-shadow:inset 0 0 0 1px var(--line);padding:2px 0 4px}
  .c3-tile canvas{display:block;width:100%;height:auto}.c3-tile figcaption{font-size:calc(var(--fs)*12px);font-weight:600;display:flex;gap:6px;align-items:baseline}
  .c3-tile figcaption bdi{font-weight:500;color:var(--ink-2);font-size:11px}.c3-tile .c3-zz{display:block}`;
  document.head.appendChild(css);

  /* ---------------- lab screen ---------------- */
  let labKind = null;
  const stat = (a) => { if (!a.length) return [NaN, NaN]; const s = a.slice().sort((x, y) => x - y); const at = (p) => s[Math.min(s.length - 1, Math.floor(p * (s.length - 1) + 0.5))]; return [at(0.5), at(0.95)]; };
  const num = (s) => `<bdi dir="ltr" class="num">${s}</bdi>`;
  const chipBtn = (label, attrs, on) => `<button class="chip ${on ? 'on' : ''}" ${attrs} aria-pressed="${on ? 'true' : 'false'}">${label}</button>`;
  function render(p) {
    const ui = EM.ui, kind = KIND_MAP[p.kind] || labKind || kindOf(); labKind = kind;
    const kinds = `<div class="c3-row" role="group" aria-label="${t('الشخصية', 'Character')}">${['lama', 'waseem'].map((k) => chipBtn(kindName(k), `data-kind="${k}"`, k === kind)).join('')}</div>`;
    if (p.sheet) {
      return `${ui.status()}${ui.top({ title: t('ورقة الحالات الثماني', 'All 8 moods'), sub: t(`${kindName(kind)} · WebGL · لقطات ثابتة`, `${kindName(kind)} · WebGL · still frames`) })}
      <div class="body"><div class="c3-sheet">${MOODS.map((m) => `<figure class="c3-tile"><canvas data-m="${m}" aria-hidden="true"></canvas>${m === 'sleep' ? '<span class="c3-zz" aria-hidden="true">z<small>z</small></span>' : ''}<figcaption>${t(MOOD_AR[m], MOOD_EN[m])}<bdi dir="ltr">${m}</bdi></figcaption></figure>`).join('')}</div>
      <div style="margin-top:10px">${kinds}</div></div>`;
    }
    const pres = presence();
    return `${ui.status()}${ui.top({ title: t('الرفيق ثلاثي الأبعاد (WebGL)', '3D companion (WebGL)'), sub: t('WebGL خام بلا مكتبات · رسم بدوال المسافة', 'Raw WebGL, no libraries · SDF raymarching') })}
    <div class="body">
      <div class="card c3-stage"><div class="c3-hero"></div>${pres === 'hidden' ? `<p class="c3-off muted b2">${t('الحضور «مخفي»: لا يظهر الرفيق في التطبيق.', 'Presence “hidden”: the companion does not appear in the app.')}</p>` : ''}</div>
      <span class="c3-lbl cap muted">${t('الحالة', 'Mood')}</span>
      <div class="c3-row" role="group" aria-label="${t('الحالة', 'Mood')}">${MOODS.map((m) => chipBtn(t(MOOD_AR[m], MOOD_EN[m]), `data-m="${m}"`, m === 'idle')).join('')}</div>
      <span class="c3-lbl cap muted">${t('الشخصية', 'Character')}</span>${kinds}
      <span class="c3-lbl cap muted">${t('الحضور', 'Presence')}</span>
      <div class="c3-row" role="group" aria-label="${t('الحضور', 'Presence')}">${[['full', 'كامل', 'Full'], ['quiet', 'هادئ', 'Quiet'], ['hidden', 'مخفي', 'Hidden']].map(([k, a, e]) => chipBtn(t(a, e), `data-pres="${k}"`, k === pres)).join('')}</div>
      <div class="card c3-meas"><h3 class="h2">${t('القياس', 'Measurements')}</h3><div class="c3-mm">…</div>
        <p class="cap muted" style="margin:8px 0 0">${t('أرقام هذا الجهاز فقط. معالج SwiftShader البرمجي لا يمثّل معالج رسوميات الهاتف.', 'This device only. Software SwiftShader is not representative of a phone GPU.')}</p></div>
      <div style="margin-top:12px">${ui.btn(t('ورقة الحالات الثماني', 'Sheet of all 8 moods'), { kind: 'quiet', block: true, attrs: `data-sheet="1"` })}</div>
    </div>`;
  }
  function mount(el, p) {
    const kind = labKind;
    el.querySelectorAll('[data-kind]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); labKind = b.dataset.kind; EM.replace('companion-3d', Object.assign({}, p, { kind: labKind }), 'none'); }));
    if (p.sheet) {
      const tiles = [...el.querySelectorAll('canvas[data-m]')]; const dpr = Math.min(2, window.devicePixelRatio || 1);
      if (!EM.companion3d.available()) { el.querySelector('.c3-sheet').innerHTML = `<p class="muted">${t('WebGL غير متاح على هذا الجهاز.', 'WebGL is not available on this device.')}</p>`; return; }
      const go = () => tiles.forEach((cv) => { const w = cv.parentElement.clientWidth || 170; cv.width = Math.round(w * dpr); cv.height = Math.round(w * 0.8 * dpr); cv.style.height = Math.round(w * 0.8) + 'px'; stillInto(cv, kind, cv.dataset.m); });
      requestAnimationFrame(go); return;
    }
    const host = el.querySelector('.c3-hero');
    let comp = null, fileBytes = FILE_BYTES;
    const mm = el.querySelector('.c3-mm');
    if (EM.companion3d.available()) comp = mountGL(host, { size: Math.min(330, p.size || 210), bubble: true, settle: false, kind, measure: true, fps: 60, maxPx: 110000, doze: false });
    if (!comp) { comp = svgMount(host, { size: 180, bubble: true, settle: false }); }
    if (p.mood && MOODS.includes(p.mood)) { comp.set(p.mood); el.querySelectorAll('[data-m]').forEach((x) => x.classList.toggle('on', x.dataset.m === p.mood)); }
    el.querySelector('[data-sheet]').addEventListener('click', () => { EM.feedback('tap'); EM.go('companion-3d', { sheet: 1, kind }); });
    el.querySelectorAll('[data-m]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); comp.set(b.dataset.m, true); el.querySelectorAll('[data-m]').forEach((x) => { x.classList.toggle('on', x === b); x.setAttribute('aria-pressed', x === b ? 'true' : 'false'); }); }));
    el.querySelectorAll('[data-pres]').forEach((b) => b.addEventListener('click', () => { EM.feedback('tap'); const v = b.dataset.pres; document.querySelectorAll('#panel .seg[data-key="compMode"] button').forEach((x) => x.classList.toggle('on', x.dataset.v === v)); EM.set('compMode', v); }));
    if (location.protocol.startsWith('http') && window.fetch) fetch('js/companion3d.js', { cache: 'no-store' }).then((r) => r.blob()).then((b) => { fileBytes = b.size; upd(); }).catch(() => {});
    const f = (x, d = 1) => (isFinite(x) ? x.toFixed(d) : '–');
    const upd = () => {
      const i = EM.companion3d.info(), st = comp && comp.stats ? comp.stats() : null;
      const [md, p95] = st ? stat(st.times) : [NaN, NaN]; const [gmd] = st ? stat(st.gpu) : [NaN];
      const rows = [
        [t('حجم الملف', 'File size'), `${fileBytes.toLocaleString('en')} B · ${f(fileBytes / 1024)} KB`],
        [t('تجميع المظلِّل وربطه', 'Shader compile + link'), i.ok || i.compileMs ? `${f(i.compileMs)} ms · ${i.prec}` : t('غير متاح', 'n/a')],
        [t('أول رسم (يُكمل التجميع)', 'First draw (driver finishes compile)'), isFinite(i.firstMs) ? `${f(i.firstMs)} ms` : '–'],
        [t('زمن الإطار: الوسيط / p95', 'Frame time: median / p95'), st ? `${f(md, 2)} / ${f(p95, 2)} ms · ${st.times.length} f` : '–'],
        [t('حجم اللوحة', 'Canvas size'), st ? `${st.w}×${st.h} px · CSS ${st.cssW}×${st.cssH} · DPR ${st.dpr} · ×${f(st.scale, 2)}` : '–'],
        [t('توقيت GPU', 'GPU timer'), i.timer ? `EXT_disjoint_timer_query ✓${st && st.gpu.length ? ' · ' + f(gmd, 2) + ' ms' : ''}` : t('غير متاح', 'unavailable')],
        [t('المسار', 'Path'), presence() === 'hidden' ? t('مخفي: لا رسم', 'hidden: nothing drawn') : comp && comp.gl ? (i.soft ? t('WebGL برمجي · 10 إطارات/ث', 'WebGL software · 10 fps cap') : t('WebGL ثلاثي الأبعاد', 'WebGL 3D')) : t('بديل SVG', 'SVG fallback')],
      ];
      if (p.log) console.info('[companion3d] ' + rows.map((r) => r[1]).join(' | '));
      mm.innerHTML = rows.map(([a, b]) => `<div class="c3-m"><span>${a}</span>${/[؀-ۿ]/.test(b) ? `<b>${b}</b>` : num(b)}</div>`).join('');
    };
    upd(); const iv = setInterval(upd, 500);
    return () => { clearInterval(iv); comp && comp.destroy(); };
  }
  EM.screen('companion-3d', { title: 'الرفيق ثلاثي الأبعاد (WebGL)', group: 'lab', render, mount });
})();
