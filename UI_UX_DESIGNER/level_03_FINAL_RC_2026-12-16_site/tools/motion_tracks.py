"""L3.10 · motion tracks: Yazan's filmed body motion as data, so every character moves with his timing.

    <venv with mediapipe>/python -I tools/motion_tracks.py <work dir of clip_cutout.py> [only,these] > tracks.json

For every clip of Yazan's library (same source frames, same order, same 24 fps as clip_cutout.py), MediaPipe Pose
gives the torso per frame. A track keeps, per frame: x, y = the torso centre's move (percent of the character's box,
at the scale the clip is placed at), r = the torso's lean (degrees); and on / off = the frames where his gesture lands
and where he lets it go (hands or feet more than half of their largest move away from the start); pre = a quarter of the
way (anticipation), peak = the largest move, up / land = take-off and landing of the jump. Another character
plays the track on its whole approved figure (move + lean, nothing deformed) and shows its own approved pose for the
gesture between on and off. Dev-only tool; nothing it reads ships.
"""
import os, sys, json
import numpy as np, cv2, mediapipe as mp
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import g9_cutout as g9, clip_cutout as cc  # noqa: E402

W = sys.argv[1]
here = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
idle = np.asarray(Image.open(os.path.join(here, 'assets/chars/g9m-idle.webp')), np.float32)[..., 3] / 255
_, _, _, ihw = g9.frame_box(idle)
V = {}
out = {}
only = sys.argv[2].split(',') if len(sys.argv) > 2 else list(cc.CLIPS)
for name, c in cc.CLIPS.items():
    if name not in only:
        continue
    v = c['video']
    if v not in V:
        frames = sorted(os.path.join(W, 'src_' + v, f) for f in os.listdir(os.path.join(W, 'src_' + v)))
        _, a1 = g9.key(cc.rgb(frames[1]))
        V[v] = (frames, cc.repeats(frames), ihw / g9.frame_box(a1)[3])
    frames, rep, s = V[v]
    ranges = c['ranges']
    if c['end'] == 'loop':
        i, j = cc.loop_span(frames, *ranges[0], c['loop']); ranges = [(i, j - 1)]
    src = [n for a, b in ranges for n in (range(a, b + 1) if a <= b else range(a, b - 1, -1)) if n not in rep]
    if c['end'] == 'auto':
        src = cc.auto_out(frames, src)
    cap = {}
    with mp.solutions.pose.Pose(static_image_mode=False, model_complexity=2) as pose:
        for n in sorted(set(src)):
            r = pose.process(cv2.cvtColor(cv2.imread(frames[n]), cv2.COLOR_BGR2RGB))
            cap[n] = np.array([[p.x * 1080, p.y * 1920] for p in r.pose_landmarks.landmark]) if r.pose_landmarks else None
    P = []
    for n in src:
        P.append(cap[n] if cap[n] is not None else P[-1])
    P = np.array(P)
    neck, pelv = (P[:, 11] + P[:, 12]) / 2, (P[:, 23] + P[:, 24]) / 2
    ctr = (neck + pelv) / 2
    L = np.linalg.norm(neck[0] - pelv[0])
    k = 100 * s / g9.OUT                       # source px -> percent of the box
    sm = lambda a: np.convolve(np.pad(a, 2, mode='edge'), [.1, .2, .4, .2, .1], 'valid')
    x, y = sm(ctr[:, 0] - ctr[0, 0]) * k, sm(ctr[:, 1] - ctr[0, 1]) * k
    lean = np.degrees(np.arctan2(neck[:, 0] - pelv[:, 0], pelv[:, 1] - neck[:, 1]))
    r = sm(lean - lean[0])
    # gesture: hands (and feet) away from where they started, relative to the shoulders/hips
    hands = np.max([np.linalg.norm((P[:, w] - P[:, sh]) - (P[0, w] - P[0, sh]), axis=1) for w, sh in ((15, 11), (16, 12))], 0)
    feet = np.max([np.linalg.norm((P[:, f] - P[:, h]) - (P[0, f] - P[0, h]), axis=1) for f, h in ((27, 23), (28, 24))], 0)
    e = np.maximum(hands, feet, ) / L
    e = np.maximum(e, -(ctr[:, 1] - ctr[0, 1]) / L * 2)   # the jump: the whole body rising
    hit = np.nonzero(e > 0.5 * e.max())[0] if e.max() > 0.25 else []
    on, off = (int(hit[0]), int(hit[-1])) if len(hit) else (-1, -1)
    if c['end'] not in ('back', 'auto'):
        off = -1                               # a held / looping motion keeps its pose ...
        on = max(on, 0)                        # ... and one with no clear landing (book in hand) shows it from the start
    # more keys from the same data: anticipation (a quarter of the way), the peak, and for the jump take-off / landing
    pre = int(np.nonzero(e > 0.25 * e.max())[0][0]) if e.max() > 0.25 else -1
    peak = int(np.argmax(e)) if e.max() > 0.25 else -1
    low = int(np.argmax(y))                                   # deepest crouch (y grows downwards)
    air = np.nonzero((np.arange(len(y)) > low) & (y < -1.5))[0] if y.min() < -5 else []
    up, land = (int(air[0]), int(air[-1])) if len(air) else (-1, -1)
    out[name] = {'n': len(src), 'pre': pre, 'peak': peak, 'up': up, 'land': land, 'x': [round(float(a), 1) for a in x], 'y': [round(float(a), 1) for a in y],
                 'r': [round(float(a), 1) for a in r], 'on': on, 'off': off}
    print(name, len(src), 'on', on, 'off', off, 'x', round(float(np.ptp(x)), 1), 'y', round(float(np.ptp(y)), 1),
          'r', round(float(np.ptp(r)), 1), 'e', round(float(e.max()), 2), file=sys.stderr)
print(json.dumps(out, separators=(',', ':')))
