"""Leen test: Yazan's captured arm angles drive a 2D skeletal rig on Leen's approved idle still (linear blend
skinning, inverse warp). Isolated: writes only to <S>/rt/out."""
import sys, json, numpy as np, mediapipe as mp, cv2
from PIL import Image
S, CH = sys.argv[1], sys.argv[2]
mot = json.load(open(f'{S}/rt/yazan_motion.json'))
src = np.asarray(Image.open(f'{CH}/g9f-idle.webp').convert('RGBA'), np.float32)
h, w = src.shape[:2]
with mp.solutions.holistic.Holistic(static_image_mode=True, model_complexity=2) as hol:
    P = hol.process(np.ascontiguousarray(src[..., :3].astype(np.uint8))).pose_landmarks.landmark
L = lambda i: np.array([P[i].x * w, P[i].y * h])
ang = lambda a, b: np.arctan2(b[1] - a[1], b[0] - a[0])
def arm_angles(f, side):   # upper arm and forearm direction, Yazan
    s, e, wr = [np.array(f['pose'][i][:2]) for i in ((12, 14, 16) if side == 'r' else (11, 13, 15))]
    return ang(s, e), ang(e, wr)
def seg_d(q, a, b):
    ab = b - a; t = np.clip(((q - a) @ ab) / (ab @ ab), 0, 1); return np.linalg.norm(q - (a + t[:, None] * ab), axis=1)
def rot(p, c, t):
    c_, s_ = np.cos(t), np.sin(t); d = p - c; return c + np.stack([d[:, 0] * c_ - d[:, 1] * s_, d[:, 0] * s_ + d[:, 1] * c_], 1)
yy, xx = np.mgrid[0:h, 0:w]; Q = np.stack([xx.ravel(), yy.ravel()], 1).astype(np.float32)
def pose_frame(seq, k, side):
    a0 = arm_angles(seq[0], side); a = arm_angles(seq[k], side)
    s, e, wr = [L(i) for i in ((12, 14, 16) if side == 'r' else (11, 13, 15))]
    d1 = a[0] - a0[0]; d2 = (a[1] - a0[1]) - d1
    e2 = rot(e[None], s, d1)[0]; w2 = rot(rot(wr[None], s, d1), e2, d2)[0]       # target joints
    T = [lambda q: q, lambda q: rot(q, s, -d1), lambda q: rot(rot(q, e2, -d2), s, -d1)]   # target -> source per bone
    D = np.stack([seg_d(Q, s + (s - L(24 if side == 'r' else 23)) * 0, L(24 if side == 'r' else 23)) * 0 + 60,
                  seg_d(Q, s, e2), seg_d(Q, e2, w2 + (w2 - e2) * 0.45)], 1)
    W = np.exp(-(D ** 2) / (2 * 28.0 ** 2)); W /= W.sum(1, keepdims=True)
    src_q = sum(W[:, i:i + 1] * T[i](Q) for i in range(3))
    mx, my = src_q[:, 0].reshape(h, w).astype(np.float32), src_q[:, 1].reshape(h, w).astype(np.float32)
    return cv2.remap(src, mx, my, cv2.INTER_LINEAR, borderValue=0)
for name in ('wave', 'clap', 'walk'):
    seq = [f for f in mot[name] if f['pose']]
    side = 'r' if np.ptp([f['pose'][16][1] for f in seq]) > np.ptp([f['pose'][15][1] for f in seq]) else 'l'
    ks = np.linspace(0, len(seq) - 1, 6).astype(int)
    tiles = []
    for k in ks:
        fr = pose_frame(seq, k, side)
        bg = np.full((h, w, 3), 245, np.float32); a = fr[..., 3:] / 255; tiles.append((fr[..., :3] * a + bg * (1 - a)).astype(np.uint8))
    sheet = Image.fromarray(np.concatenate(tiles, 1)).resize((6 * 300, 300))
    sheet.save(f'{S}/rt/leen_{name}.png'); print(name, 'side', side, 'frames', list(ks))
