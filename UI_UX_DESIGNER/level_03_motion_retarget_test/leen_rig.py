"""Isolated test (2026-12-15): Yazan's captured motion drives a full-body 2D skeletal rig built from Leen's approved
A-pose turnaround frame (Downloads/Untitled video (2).mp4, frame 276: arms away from the body, hands and feet drawn).

  <scratch>/mpenv/Scripts/python -I leen_rig.py <scratch> <site>

Capture: MediaPipe Holistic (33 body + 21 per hand) on the very frames of Yazan's clips, in their order (same timing).
Rig: bones torso, head, upper arm, forearm, hand, thigh, shin (+ foot) per side, from MediaPipe on Leen's A-pose.
Layers: body (torso, head, legs) under the two arms; every figure pixel belongs to the bone it is nearest to (in units
of that bone's thickness). Deformation: linear blend skinning per layer (inverse warp). Retargeting: arms by
two-bone IK to Yazan's wrist position relative to his shoulder (normalised by arm length); hands follow Yazan's
wrist->knuckle direction; legs follow his thigh/shin directions with their projected length (foreshortening);
torso and head take his tilt; the root moves with his pelvis. Nothing is drawn; hands keep their A-pose shape.
Writes only to this folder and to <site>/assets/chars/clips/test/.
"""
import sys, os, json, subprocess, numpy as np, cv2, mediapipe as mp
from PIL import Image
from scipy import ndimage as nd
S, SITE = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(SITE, 'tools'))
import g9_cutout as g9, clip_cutout as cc  # noqa: E402

TESTS = ['wave', 'thumbs', 'think', 'clap', 'walk']
HOL = mp.solutions.holistic


def capture(img_u8, static, hol=None):
    r = hol.process(img_u8)
    h, w = img_u8.shape[:2]
    L = lambda lm: np.array([[p.x * w, p.y * h] for p in lm.landmark]) if lm else None
    return L(r.pose_landmarks), L(r.left_hand_landmarks), L(r.right_hand_landmarks)


# ---------- Leen's rest pose
img = cc.rgb(f'{S}/clips/src_L/001.png')   # = frame 276 of Untitled video (2).mp4 (front A-pose)
FG, A = g9.key(img)
comp = (FG * A[..., None] + 128 * (1 - A[..., None])).astype(np.uint8)
with HOL.Holistic(static_image_mode=True, model_complexity=2) as h1:
    P, LH, RH = capture(comp, True, h1)
mid = lambda a, b: (a + b) / 2
def joints(P, LH, RH):
    J = {'pelvis': mid(P[23], P[24]), 'neck': mid(P[11], P[12]), 'nose': P[0]}
    for s, (sh, el, wr, hp, kn, an, to, hand) in {'L': (11, 13, 15, 23, 25, 27, 31, LH), 'R': (12, 14, 16, 24, 26, 28, 32, RH)}.items():
        J.update({'sh' + s: P[sh], 'el' + s: P[el], 'wr' + s: P[wr], 'hip' + s: P[hp], 'kn' + s: P[kn], 'an' + s: P[an], 'to' + s: P[to]})
        J['tip' + s] = hand[9] if hand is not None else P[wr] + 0.45 * (P[wr] - P[el])
        J['hand' + s] = hand is not None
    return J
R0 = joints(P, LH, RH)
print('leen rest: hands found', R0['handL'], R0['handR'])
BONES = [('torso', 'pelvis', 'neck', 'body', .55), ('head', 'neck', 'nose', 'body', .42)]
for s in 'LR':
    BONES += [('ua' + s, 'sh' + s, 'el' + s, 'arm' + s, .17), ('fa' + s, 'el' + s, 'wr' + s, 'arm' + s, .15),
              ('hd' + s, 'wr' + s, 'tip' + s, 'arm' + s, .15), ('th' + s, 'hip' + s, 'kn' + s, 'body', .26),
              ('sn' + s, 'kn' + s, 'an' + s, 'body', .2), ('ft' + s, 'an' + s, 'to' + s, 'body', .16)]
W_SH = np.linalg.norm(R0['shL'] - R0['shR'])
ys, xs = np.nonzero(A > 0.02); Y0, Y1, X0, X1 = max(0, ys.min() - 260), ys.max() + 120, max(0, xs.min() - 420), min(1080, xs.max() + 420)
CROP = (Y0, Y1, X0, X1)
yy, xx = np.mgrid[Y0:Y1, X0:X1].astype(np.float32)
Q = np.stack([xx, yy], -1)


def seg_d(Q, a, b):
    ab = b - a; t = np.clip(((Q - a) @ ab) / max(ab @ ab, 1e-6), 0, 1)
    return np.linalg.norm(Q - (a + t[..., None] * ab), axis=-1)


# rest assignment: nearest bone in units of its thickness (head/body split by the neck line handled by distance)
Dn = np.stack([seg_d(Q, R0[a], R0[b]) / (r * W_SH) for _, a, b, _, r in BONES], -1)
LAB = Dn.argmin(-1)
layer_of = np.array([['body', 'armL', 'armR'].index(l) for _, _, _, l, _ in BONES])
LAYER = layer_of[LAB]
alpha = A[Y0:Y1, X0:X1]; rgb = FG[Y0:Y1, X0:X1]


def frame_transform(Rt, scale):
    """per bone: matrix mapping target coords -> rest coords (rotation about the joint + axial scale)."""
    M = []
    for (_, a, b, _, _), s in zip(BONES, scale):
        ra, rb, ta, tb = R0[a], R0[b], Rt[a], Rt[b]
        th = np.arctan2(*(tb - ta)[::-1]) - np.arctan2(*(rb - ra)[::-1])
        u = (rb - ra) / max(np.linalg.norm(rb - ra), 1e-6)
        c, sn = np.cos(-th), np.sin(-th)
        Rm = np.array([[c, -sn], [sn, c]])
        Sm = np.eye(2) + (1 / s - 1) * np.outer(u, u)          # undo the axial (foreshortening) scale
        Mx = Sm @ Rm
        M.append((Mx, ra - Mx @ ta))
    return M


def render(Rt, scale):
    cy0, cy1, cx0, cx1 = CROP
    M = frame_transform(Rt, scale)
    Dt = np.stack([seg_d(Q, Rt[a], Rt[b]) / (r * W_SH) for _, a, b, _, r in BONES], -1)
    out = np.zeros(alpha.shape + (4,), np.float32)
    pre = np.dstack([rgb * alpha[..., None], alpha * 255]).astype(np.float32)
    for li in range(3):                                   # body, then both arms on top
        idx = np.nonzero(layer_of == li)[0]
        Wt = np.exp(-(Dt[..., idx] ** 2) / (2 * 0.32 ** 2)) + 1e-9
        Wt /= Wt.sum(-1, keepdims=True)
        src = sum(Wt[..., j:j + 1] * (Q @ M[b][0].T + M[b][1]) for j, b in enumerate(idx))
        mask = (LAYER == li).astype(np.float32)
        lay = pre * mask[..., None]
        wp = cv2.remap(lay, (src[..., 0] - cx0).astype(np.float32), (src[..., 1] - cy0).astype(np.float32), cv2.INTER_LINEAR, borderValue=0)
        wp *= (Dt[..., idx].min(-1) < 1.9)[..., None]   # only inside the limb's own thickness (no far pixels pulled in)
        a_ = wp[..., 3:4] / 255
        out = wp + out * (1 - a_)
    al = out[..., 3] / 255
    col = np.where(al[..., None] > 1e-3, out[..., :3] / np.maximum(al[..., None], 1e-3), 0)
    full_c = np.zeros_like(FG); full_a = np.zeros_like(A)
    full_c[cy0:cy1, cx0:cx1] = col; full_a[cy0:cy1, cx0:cx1] = al
    return full_c, full_a


def ik(sh, target, L1, L2, bend):
    d = target - sh; dist = np.clip(np.linalg.norm(d), abs(L1 - L2) + 1, L1 + L2 - 0.5)
    base = np.arctan2(d[1], d[0]); al = np.arccos(np.clip((L1 ** 2 + dist ** 2 - L2 ** 2) / (2 * L1 * dist), -1, 1))
    el = sh + L1 * np.array([np.cos(base + bend * al), np.sin(base + bend * al)])
    return el, sh + dist * np.array([np.cos(base), np.sin(base)])


rot = lambda v, t: np.array([v[0] * np.cos(t) - v[1] * np.sin(t), v[0] * np.sin(t) + v[1] * np.cos(t)])
ang = lambda v: np.arctan2(v[1], v[0])
nrm = np.linalg.norm


def retarget(Y, Y0):
    """Leen's target joints for one of Yazan's frames (Y), relative to his first frame of the clip (Y0)."""
    k = nrm(R0['neck'] - R0['pelvis']) / nrm(Y0['neck'] - Y0['pelvis'])
    Rt = {}
    Rt['pelvis'] = R0['pelvis'] + (Y['pelvis'] - Y0['pelvis']) * k
    dt = ang(Y['neck'] - Y['pelvis']) - ang(Y0['neck'] - Y0['pelvis'])
    for j in ('neck', 'shL', 'shR', 'hipL', 'hipR'):
        Rt[j] = Rt['pelvis'] + rot(R0[j] - R0['pelvis'], dt if j[:3] != 'hip' else dt * 0.3)
    dh = ang(Y['nose'] - Y['neck']) - ang(Y0['nose'] - Y0['neck'])
    Rt['nose'] = Rt['neck'] + rot(R0['nose'] - R0['neck'], dt + dh)
    scale = []
    for s in 'LR':
        L1, L2 = nrm(R0['el' + s] - R0['sh' + s]), nrm(R0['wr' + s] - R0['el' + s])
        yl = nrm(Y0['el' + s] - Y0['sh' + s]) + nrm(Y0['wr' + s] - Y0['el' + s])
        tgt = Rt['sh' + s] + (Y['wr' + s] - Y['sh' + s]) * (L1 + L2) / yl
        yv, ye = Y['wr' + s] - Y['sh' + s], Y['el' + s] - Y['sh' + s]
        bend = 1 if (yv[0] * ye[1] - yv[1] * ye[0]) < 0 else -1
        Rt['el' + s], Rt['wr' + s] = ik(Rt['sh' + s], tgt, L1, L2, bend)
        hv = (Y['tip' + s] - Y['wr' + s]) if Y['hand' + s] else (Y['wr' + s] - Y['el' + s])
        Rt['tip' + s] = Rt['wr' + s] + nrm(R0['tip' + s] - R0['wr' + s]) * hv / max(nrm(hv), 1e-6)
        for a, b in (('hip', 'kn'), ('kn', 'an')):
            yv, y0 = Y[b + s] - Y[a + s], Y0[b + s] - Y0[a + s]
            ln = nrm(R0[b + s] - R0[a + s]) * np.clip(nrm(yv) / nrm(y0), 0.62, 1.08)
            Rt[b + s] = Rt[a + s] + ln * yv / max(nrm(yv), 1e-6)
        dsn = ang(Rt['an' + s] - Rt['kn' + s]) - ang(R0['an' + s] - R0['kn' + s])
        Rt['to' + s] = Rt['an' + s] + rot(R0['to' + s] - R0['an' + s], dsn)
    for name, a, b, _, _ in BONES:   # axial scale only for the legs (foreshortening); arms keep their length
        scale.append(np.clip(nrm(Rt[b] - Rt[a]) / max(nrm(R0[b] - R0[a]), 1e-6), 0.6, 1.1) if name[:2] in ('th', 'sn') else 1.0)
    return Rt, scale


# ---------- Yazan: the frames of each approved clip, in order
here = SITE
idle = np.asarray(Image.open(os.path.join(here, 'assets/chars/g9f-idle.webp')), np.float32)[..., 3] / 255
itop, _, icx, ihw = g9.frame_box(idle)
vtop, _, vcx, vhw = g9.frame_box(A)
s_ = ihw / vhw
T = {'top': vtop, 'cx': vcx - (icx - g9.OUT / 2) / s_, 's': s_, 'top_out': itop}
enc = os.path.join(SITE, 'assets/chars/clips/test'); os.makedirs(enc, exist_ok=True)
meta = {}
for name in TESTS:
    c = cc.CLIPS[name]
    frames = sorted(os.path.join(S, 'clips', 'src_' + c['video'], f) for f in os.listdir(os.path.join(S, 'clips', 'src_' + c['video'])))
    rep = cc.repeats(frames)
    src = [n for a, b in c['ranges'] for n in (range(a, b + 1) if a <= b else range(a, b - 1, -1)) if n not in rep]
    if c['end'] == 'auto':
        src = cc.auto_out(frames, src)
    caps = {}
    with HOL.Holistic(static_image_mode=False, model_complexity=2) as hol:
        for n in sorted(set(src)):
            caps[n] = capture(cv2.cvtColor(cv2.imread(frames[n]), cv2.COLOR_BGR2RGB), False, hol)
    Y0 = joints(*caps[src[0]])
    out = os.path.join(HERE, 'out_' + name); os.makedirs(out, exist_ok=True)
    paths, last = [], None
    for i, n in enumerate(src):
        Pn = caps[n]
        Y = joints(*Pn) if Pn[0] is not None else last
        last = Y
        Rt, sc = retarget(Y, Y0)
        col, al = render(Rt, sc)
        im = g9.place(col, al, T['top'], None, T['cx'], T['s'], top_out=T['top_out'])
        arr = np.asarray(im, np.float32).copy(); solid = arr[..., 3] > 0
        dist, (iy, ix) = nd.distance_transform_edt(~solid, return_indices=True)
        arr[..., :3] = np.where((dist <= 6)[..., None], arr[iy, ix, :3], 128)
        p = os.path.join(out, f'{i:03d}.png'); Image.fromarray(arr.astype(np.uint8), 'RGBA').save(p); paths.append(p)
    cc.encode(paths, enc, name, False, 0)
    for ext in ('webm', 'webp'):
        os.replace(os.path.join(enc, f'g9m-{name}.{ext}'), os.path.join(enc, f'g9f-rig-{name}.{ext}'))
    peak = min(range(len(src)), key=lambda i: abs(src[i] - c['peak']))
    meta[name] = (round(len(src) * 1000 / 24), round(peak * 1000 / 24))
    # side by side with Yazan's approved clip frames, 6 moments
    ks = np.linspace(0, len(src) - 1, 6).astype(int)
    yz = os.path.join(S, 'clips', 'cut_' + c['video'])
    tiles = []
    for kk in ks:
        a1 = Image.open(os.path.join(yz, f'{src[kk]:03d}.png')).convert('RGBA'); b1 = Image.open(paths[kk]).convert('RGBA')
        t = Image.new('RGBA', (1440, 720), (240, 240, 236, 255)); t.alpha_composite(a1, (0, 0)); t.alpha_composite(b1, (720, 0)); tiles.append(t.resize((480, 240)))
    sheet = Image.new('RGB', (480 * 3, 240 * 2), 'white')
    for j, t in enumerate(tiles):
        sheet.paste(t.convert('RGB'), ((j % 3) * 480, (j // 3) * 240))
    sheet.save(os.path.join(HERE, f'compare_{name}.png'))
    print(name, len(src), 'frames', meta[name])
print('META', meta)
