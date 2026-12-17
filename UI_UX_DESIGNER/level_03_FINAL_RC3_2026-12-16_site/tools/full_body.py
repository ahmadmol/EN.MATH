"""L3.10 · full-body poses for the moves that need legs (walk, jump, celebrate) of Leen, Karim and Salma.

    python -I tools/full_body.py <Downloads dir>

The approved states are cut at the thighs (a 720 square). This cuts the SAME poses from the SAME pose sheets with the
SAME matte, scale, head position and lift as tools/g9_cutout.py / tools/bac_cutout.py, on a canvas that goes on below
the square, so the legs and feet are the sheet's own drawing. The top 720 rows equal the approved still (checked
below; the still only adds its 26 px bottom fade). Output: assets/chars/full/<kind>-<mood>.webp (720 wide) and
full/360/. Nothing is redrawn. Dev-only tool.
"""
import os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import g9_cutout as g9, bac_cutout as bc  # noqa: E402

DL = sys.argv[1]
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VIDEO = {'g9f': 'Untitled video (2).mp4', 'bacm': 'Untitled video (4).mp4', 'bacf': 'Untitled video (5).mp4'}
SHEET = {'g9f': 'tools/ref_g9f_poses.webp', 'bacm': 'tools/ref_bacm_poses.webp', 'bacf': 'tools/ref_bacf_poses.webp'}
MOODS = {'g9f': ['idle', 'celebrate', 'cheer'], 'bacm': ['idle', 'celebrate', 'retry'], 'bacf': ['idle', 'celebrate', 'retry']}


def place_tall(fg, a, top, cx, s, top_out, h_out):
    """g9.place on a 720 x h_out canvas, without the bottom fade."""
    pre = np.dstack([fg * a[..., None], a * 255]).astype(np.float32)
    h, w = a.shape
    nw, nh = round(w * s), round(h * s)
    P = np.stack([np.asarray(Image.fromarray(pre[..., c]).resize((nw, nh), Image.LANCZOS), np.float32) for c in range(4)], -1)
    al = np.clip(P[..., 3], 0, 255)
    rgb = np.where(al[..., None] > 0.5, P[..., :3] / np.maximum(al[..., None] / 255, 1e-3), 0)
    out = np.zeros((h_out, g9.OUT, 4), np.float32)
    ox, oy = round(g9.OUT / 2 - cx * s), round(top_out - top * s)
    sy0, sx0, dy0, dx0 = max(0, -oy), max(0, -ox), max(0, oy), max(0, ox)
    hh, ww = min(nh - sy0, h_out - dy0), min(nw - sx0, g9.OUT - dx0)
    out[dy0:dy0 + hh, dx0:dx0 + ww, :3] = rgb[sy0:sy0 + hh, sx0:sx0 + ww]
    out[dy0:dy0 + hh, dx0:dx0 + ww, 3] = al[sy0:sy0 + hh, sx0:sx0 + ww]
    out = np.clip(np.rint(out), 0, 255).astype(np.uint8); out[out[..., 3] == 0, :3] = 0
    return Image.fromarray(out, 'RGBA')


for kind in ('g9f', 'bacm', 'bacf'):
    bac = kind != 'g9f'
    FR, PV, PS = (bc.FRAMES, bc.POSE_VIEWS, bc.POSE_STATES) if bac else (g9.FRAMES, g9.POSE_VIEWS, g9.POSE_STATES)
    video = os.path.join(DL, VIDEO[kind])
    fg, a = (bc.key if bac else g9.key)(g9.frame(video, FR[kind]['idle']))
    _, H0, _, hw0 = g9.frame_box(a)
    s0 = (g9.OUT - g9.TOP) / (g9.SHOW * H0)
    poses = np.asarray(Image.open(os.path.join(HERE, SHEET[kind])).convert('RGB'), np.float32)
    (bx0, by0, bx1, by1), _ = PV[kind]['neutral']
    _, an = g9.key_light(poses[by0:by1, bx0:bx1])
    s_pose = s0 * hw0 / g9.frame_box(an)[3]
    cuts = {}
    for mood in MOODS[kind]:
        view = PS[kind][mood]
        (x0, y0, x1, y1), (hx0, hx1) = PV[kind][view]
        crop = poses[y0:y1, x0:x1]
        if bac:
            fg, a = g9.key_light(crop, kind == 'bacm'); fg, a = bc.solid_inside(crop, fg, a)
        else:
            fg, a = g9.key_light(crop, (kind, view) in g9.GLOW_MARKS)
        top, cx, fig_top = g9.head_box(a, (hx0 - x0, hx1 - x0))
        lift = max(0.0, (top - fig_top) * s_pose + 10 - g9.TOP)
        ys = np.nonzero(a.max(1) > 0.05)[0]
        bottom = g9.TOP + lift + (ys.max() - top) * s_pose
        cuts[mood] = (fg, a, top, cx, lift, bottom)
    h_out = int(np.ceil((max(c[5] for c in cuts.values()) + 12) / 8) * 8)   # one height per character: poses line up
    os.makedirs(os.path.join(HERE, 'assets/chars/full/360'), exist_ok=True)
    for mood, (fg, a, top, cx, lift, _) in cuts.items():
        im = place_tall(fg, a, top, cx, s_pose, g9.TOP + lift, h_out)
        ref = np.asarray(Image.open(os.path.join(HERE, f'assets/chars/{kind}-{mood}.webp')).convert('RGBA'), np.float32)
        got = np.asarray(im, np.float32)[:690]
        diff = np.abs(got[..., 3] - ref[:690, :, 3]).mean()
        im.save(os.path.join(HERE, f'assets/chars/full/{kind}-{mood}.webp'), 'WEBP', quality=88, alpha_quality=95, method=6)
        im.resize((360, h_out // 2), Image.LANCZOS).save(os.path.join(HERE, f'assets/chars/full/360/{kind}-{mood}.webp'), 'WEBP', quality=86, alpha_quality=95, method=6)
        print(kind, mood, 'height', h_out, 'alpha diff vs approved still (top 690 rows)', round(float(diff), 2),
              os.path.getsize(os.path.join(HERE, f'assets/chars/full/{kind}-{mood}.webp')) // 1024, 'KB')
