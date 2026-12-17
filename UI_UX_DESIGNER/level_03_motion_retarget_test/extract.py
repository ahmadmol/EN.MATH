"""Markerless capture: body (33), hands (21+21), face (468) landmarks per source frame of Yazan's videos."""
import sys, os, json, cv2, numpy as np, mediapipe as mp
S = sys.argv[1]
TESTS = {'wave': ('d', 9, 50), 'clap': ('b', 0, 62), 'walk': ('d', 57, 132)}
H = mp.solutions.holistic
out = {}
with H.Holistic(static_image_mode=False, model_complexity=2, refine_face_landmarks=True) as hol:
    for name, (v, a, b) in TESTS.items():
        seq = []
        for n in range(a, b + 1):
            im = cv2.imread(f'{S}/clips/src_{v}/{n:03d}.png'); h, w = im.shape[:2]
            r = hol.process(cv2.cvtColor(im, cv2.COLOR_BGR2RGB))
            L = lambda lm: [[p.x * w, p.y * h, p.z * w, getattr(p, 'visibility', 1.0)] for p in lm.landmark] if lm else None
            seq.append({'f': n, 'pose': L(r.pose_landmarks), 'lh': L(r.left_hand_landmarks), 'rh': L(r.right_hand_landmarks), 'face': bool(r.face_landmarks)})
        out[name] = seq
        ok = lambda k: sum(1 for f in seq if f[k])
        print(name, len(seq), 'frames | body', ok('pose'), 'left hand', ok('lh'), 'right hand', ok('rh'), 'face', ok('face'))
json.dump(out, open(f'{S}/rt/yazan_motion.json', 'w'))
# Leen's stills: can the same tracker read her body at all (needed to map the motion onto her)?
for m in ['idle', 'welcome', 'success']:
    p = f'{sys.argv[2]}/g9f-{m}.webp'
    if not os.path.exists(p): continue
    im = cv2.cvtColor(np.asarray(__import__('PIL.Image', fromlist=['x']).open(p).convert('RGB')), cv2.COLOR_RGB2BGR)
    with H.Holistic(static_image_mode=True, model_complexity=2) as h1:
        r = h1.process(cv2.cvtColor(im, cv2.COLOR_BGR2RGB))
    print('leen', m, 'body', bool(r.pose_landmarks), 'hands', bool(r.left_hand_landmarks), bool(r.right_hand_landmarks), 'face', bool(r.face_landmarks))
