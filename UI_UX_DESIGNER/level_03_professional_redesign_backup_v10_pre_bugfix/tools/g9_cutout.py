"""Dev-only: cut the approved Grade 9 characters (Yazan, Leen) out of their turnaround videos.

Usage:  python -I tools/g9_cutout.py <yazan.mp4> <leen.mp4> <out_dir> --leen-poses <sheet> --yazan-poses <sheet>
            [--leen-sheet <turnaround>] [--only g9f-think,...] [--preview <dir>]

Approved art: the turnaround videos (1080x1920, A-pose, magenta backdrop) and the pose sheets (tools/ref_g9*_poses.webp,
light backdrop). The poses give every state; the video idle fixes the scale. Nothing is redrawn;
each state uses one real frame (see FRAMES) or one view of the approved turnaround sheet (SHEET), keyed out and framed the same way, so every state of a
character has the same scale and pivot. Output: assets/chars/<kind>-<mood>.webp, 720 px, transparent,
the same names the site (and later Compose drawables) already use. Needs ffmpeg, numpy, scipy, Pillow.

Keying: the backdrop is a smooth magenta gradient, so a quadratic model of it is fitted per frame from the
pixels that are clearly backdrop; alpha comes from "magenta-ness" (min(R,B)-G) and from the distance to that
model, then the colour is un-mixed from the backdrop (no pink fringe on light or dark), the alpha edge is
tightened by a fraction of a pixel and only the figure's own connected region is kept.
"""
import subprocess, sys, os
import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage as nd

# state -> frame number in the video (30 fps). Picked by eye from the turnaround:
# front smile 264-284 · head lowered, eyes up 288-304 (Yazan) · looking up 300-328 · relaxed 3/4 turn 252-260.
FRAMES = {
    'g9m': {'idle': 276, 'welcome': 272, 'study': 296, 'focus': 300, 'think': 324, 'cheer': 280, 'correct': 284,
            'wrong': 290, 'retry': 308, 'success': 282, 'celebrate': 284, 'achieve': 328, 'rest': 258},
    'g9f': {'idle': 276, 'welcome': 268, 'study': 292, 'focus': 288, 'think': 300, 'cheer': 280, 'correct': 284,
            'wrong': 264, 'retry': 272, 'success': 282, 'celebrate': 284, 'achieve': 296, 'rest': 260},
}
# Leen's approved turnaround sheet (1122x1402, light backdrop) adds the open, wide smile the video does not have.
# Only full-figure views are used; the head close-ups (from above / below) do not fit the waist-up frame.
# The sheet that came with it for the boy is the BAC student, not Yazan, so Yazan stays on the video only.
SHEET = {
    'g9f': {'welcome': (315, 600, 560, 1040),    # 3/4 front-right, wide smile: turning to greet
            'cheer': (30, 115, 345, 560),        # front, wide smile
            'correct': (30, 115, 345, 560),
            'success': (40, 600, 300, 1040),     # 3/4 front-left, wide smile
            'celebrate': (40, 600, 300, 1040)},
}
# The approved pose sheets (1122x1402) carry the real poses: waving hello, thinking, studying, celebrating, neutral,
# 3/4 standing, walking. view: (crop box, head columns) in sheet pixels; decorations (?, motion marks, maths props)
# and the soft ribbons behind the figures are dropped by the matte. They win over the video and the turnaround.
POSE_VIEWS = {
    'g9f': {'neutral': ((110, 105, 320, 650), (175, 250)), 'tq': ((330, 105, 530, 650), (380, 470)),
            'wave': ((555, 105, 770, 650), (640, 720)), 'notebook': ((800, 105, 1030, 650), (865, 945)),
            'think': ((255, 720, 470, 1290), (305, 390)), 'read': ((500, 735, 730, 1290), (550, 645)),
            'celebrate': ((760, 715, 1030, 1290), (835, 930))},
    'g9m': {'neutral': ((85, 85, 280, 650), (140, 235)), 'tq': ((300, 95, 475, 650), (360, 460)),
            'wave': ((520, 95, 745, 650), (620, 715)), 'celebrate': ((770, 60, 1010, 650), (885, 985)),
            'book': ((120, 715, 340, 1285), (190, 285)), 'think': ((455, 715, 640, 1285), (490, 590)),
            'walk': ((700, 715, 1010, 1285), (820, 915))},
}
GLOW_MARKS = {('g9m', 'celebrate'), ('g9m', 'wave')}
POSE_STATES = {
    'g9f': {'idle': 'neutral', 'welcome': 'wave', 'study': 'notebook', 'focus': 'read', 'think': 'think',
            'cheer': 'tq', 'correct': 'tq', 'wrong': 'neutral', 'retry': 'tq', 'success': 'celebrate',
            'celebrate': 'celebrate', 'achieve': 'tq', 'rest': 'neutral'},
    'g9m': {'idle': 'neutral', 'welcome': 'wave', 'study': 'book', 'focus': 'book', 'think': 'think',
            'cheer': 'tq', 'correct': 'tq', 'wrong': 'neutral', 'retry': 'walk', 'success': 'celebrate',
            'celebrate': 'celebrate', 'achieve': 'tq', 'rest': 'neutral'},
}
OUT = 720          # square asset, same as the BAC renders
TOP = 54           # head top sits here in every state
SHOW = 0.585       # fraction of the full figure height shown (head to upper thigh, hands included)


def frame(video, n):
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', video, '-vf', f"select=eq(n\\,{n})", '-frames:v', '1',
                          '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-'], capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.uint8).reshape(1920, 1080, 3).astype(np.float32)


def bg_model(img, sure):
    h, w, _ = img.shape
    ys, xs = np.nonzero(sure)
    pick = np.random.default_rng(1).choice(len(ys), min(40000, len(ys)), replace=False)
    y, x = ys[pick] / h, xs[pick] / w
    A = np.stack([np.ones_like(x), x, y, x * x, y * y, x * y], 1)
    Y, X = np.mgrid[0:h, 0:w]
    Y, X = Y / h, X / w
    G = np.stack([np.ones_like(X), X, Y, X * X, Y * Y, X * Y], -1)
    out = np.empty_like(img)
    for c in range(3):
        coef, *_ = np.linalg.lstsq(A, img[ys[pick], xs[pick], c], rcond=None)
        out[..., c] = G @ coef
    return out


def key(img):
    m = np.minimum(img[..., 0], img[..., 2]) - img[..., 1]
    border = np.zeros(m.shape, bool); border[:, :60] = border[:, -60:] = True; border[:60] = True
    bm = np.median(m[border])
    sure = (m > bm - 7) & (img.sum(-1) > 250)
    bg = bg_model(img, sure)
    bgm = np.minimum(bg[..., 0], bg[..., 2]) - bg[..., 1]
    # magenta-ness relative to the local backdrop: 1 = backdrop, 0 = figure
    t = np.clip((m - 4) / np.maximum(bgm - 12, 8), 0, 1)
    a_m = 1 - t
    # far from the backdrop colour (dark hair, glasses frames, shadows in folds) -> figure
    d = np.linalg.norm(img - bg, axis=-1)
    a_d = np.clip((d - 60) / 50, 0, 1)
    a = np.maximum(a_m, a_d)
    # keep the figure: the largest solid region, holes inside it filled only where they are not backdrop
    lab, k = nd.label(a > 0.5)
    if k:
        sizes = nd.sum(np.ones_like(a), lab, range(1, k + 1))
        body = lab == (1 + int(np.argmax(sizes)))
        near = nd.binary_dilation(body, iterations=3)
        a = np.where(near, a, 0)
    # tighten the edge by ~0.6 px and soften it, so no backdrop rim survives
    a = np.clip(nd.grey_erosion(a, size=(2, 2)) * 0.8 + a * 0.2, 0, 1)
    a = nd.gaussian_filter(a, 0.55)
    a[a < 0.02] = 0
    # un-mix the colour from the backdrop: C = a*F + (1-a)*B  ->  F = (C - (1-a)B) / a
    aa = np.maximum(a, 0.15)[..., None]
    fg = (img - (1 - aa) * bg) / aa
    fg = np.clip(fg, 0, 255)
    # residual spill on soft edges only: magenta never exceeds green by more than the figure itself allows
    # (video chroma is subsampled, so the tint reaches ~3 px inside the silhouette, e.g. on dark curly hair)
    edge = nd.binary_dilation(a < 0.97, iterations=4)[..., None]
    mm = np.minimum(fg[..., 0], fg[..., 2]) - fg[..., 1]
    exc = np.clip(mm - 2, 0, None)[..., None]
    fix = fg.copy(); fix[..., 0:1] -= exc; fix[..., 2:3] -= exc
    fg = np.where(edge, np.clip(fix, 0, 255), fg)
    return fg, a


def key_light(img, glow_marks=False):
    """Key a figure off the sheet's near-white lavender backdrop (no colour cast to remove, so no despill)."""
    h, w, _ = img.shape
    border = np.zeros((h, w), bool); border[:, :8] = border[:, -8:] = True; border[:8] = border[-8:] = True
    sure = border & (img.min(-1) > 215)
    bg = bg_model(img, sure)
    d = np.linalg.norm(img - bg, axis=-1)
    warm = np.clip((bg[..., 2] - bg[..., 0]) - (img[..., 2] - img[..., 0]), 0, None)   # cream / skin vs lavender
    a = np.clip((np.maximum(d, warm * 1.6) - 11) / 17, 0, 1)
    # the pose sheets draw pale mint / lavender ribbons behind the figures: those are backdrop, never figure
    R, G, B = img[..., 0], img[..., 1], img[..., 2]
    sat = img.max(-1) - img.min(-1)     # ribbons are clearly tinted; cream fabric in cool shade is not
    mint = (img.min(-1) > 165) & ((G - R) > 12) & (G >= B - 2)             # cream fabric never has G above R
    lavender = (img.min(-1) > 165) & (sat > 26) & ((B - R) > 18)
    ribbon = mint | lavender
    a = np.where(ribbon, 0, a)
    lab, k = nd.label(a > 0.5)
    sizes = nd.sum(np.ones_like(a), lab, range(1, k + 1))
    body = lab == (1 + int(np.argmax(sizes)))
    a = np.where(nd.binary_dilation(body, iterations=3), a, 0)
    # light fabric (hijab, hoodie) can come close to the backdrop: inside the silhouette it is figure.
    # small enclosed specks are filled; a large enclosed gap of backdrop colour (arm against body) stays open
    gaps, n = nd.label(a < 0.5)
    open_ids = set(np.unique(gaps[border])) - {0}
    outside = np.isin(gaps, list(open_ids)) & (gaps > 0)
    if n:
        area = nd.sum(np.ones_like(a), gaps, range(1, n + 1))
        small = np.isin(gaps, [i + 1 for i in range(n) if area[i] < 500])
        a = np.where(small & ~outside & ((d > 8) | (warm > 4)), 1.0, a)   # never fill a pocket of backdrop
    depth = nd.distance_transform_edt(~outside)
    a = np.where((depth > 3) & ((d > 12) | (warm > 5)), 1.0, a)
    # the motion marks drawn by a hand or a head leave a soft white glow on the backdrop: on those views only,
    # bluish white near the outline is backdrop (never elsewhere: Leen's see-through lenses look the same)
    if glow_marks:
        glow = (img.min(-1) > 222) & (sat < 16) & ((B - R) > -3) & (depth < 8)
        a = np.where(glow, 0, a)
    # the sheet figures carry a soft light halo from the backdrop: pull the edge in by ~1.5 source px
    a = nd.grey_erosion(nd.grey_erosion(a, size=(2, 2)), size=(2, 2)) * 0.7 + nd.grey_erosion(a, size=(2, 2)) * 0.3
    a = nd.gaussian_filter(a, 0.5); a[a < 0.03] = 0
    aa = np.maximum(a, 0.15)[..., None]
    fg = np.clip((img - (1 - aa) * bg) / aa, 0, 255)
    # edge colour comes from the nearest solid pixel of the figure, so a light rim never survives on dark hair
    core = a > 0.97                     # thin details (glasses frames, hair tips) are their own core
    if core.any():
        dist, (iy, ix) = nd.distance_transform_edt(~core, return_indices=True)
        band = (a > 0) & ~core & (dist <= 2)
        fg = np.where(band[..., None], fg[iy, ix] * 0.75 + fg * 0.25, fg)
    return fg, a


def head_box(a, hx, s_rel=None):
    """Head top and torso centre for a posed figure: raised hands must not count as the top of the head."""
    x0, x1 = hx
    ys, xs = np.nonzero(a > 0.5)
    inside = (xs >= x0) & (xs <= x1)
    top = ys[inside].min()
    hw = x1 - x0
    band = (ys > top + 1.4 * hw) & (ys < top + 2.6 * hw)
    cx = np.median(xs[band])
    return top, cx, ys.min()


def frame_box(a):
    ys, xs = np.nonzero(a > 0.5)
    top, bottom = ys.min(), ys.max()
    H = bottom - top
    band = (ys > top + 0.18 * H) & (ys < top + 0.45 * H)   # torso, ignores the spread hands
    cx = np.median(xs[band])
    head = ys < top + 0.13 * H                              # hair / hijab, above the shoulders
    hw = np.percentile(xs[head], 99.5) - np.percentile(xs[head], 0.5)
    return top, H, cx, hw


def place(fg, a, top, H, cx, s, top_out=TOP):
    rgba = np.dstack([fg, a * 255]).astype(np.uint8)
    im = Image.fromarray(rgba, 'RGBA')
    # premultiply for a clean resample, then un-premultiply
    pre = np.dstack([fg * a[..., None], a * 255]).astype(np.float32)
    w, h = im.size
    nw, nh = round(w * s), round(h * s)
    chans = [Image.fromarray(pre[..., c]).resize((nw, nh), Image.LANCZOS) for c in range(4)]
    P = np.stack([np.asarray(c, np.float32) for c in chans], -1)
    al = np.clip(P[..., 3], 0, 255)
    rgb = np.where(al[..., None] > 0.5, P[..., :3] / np.maximum(al[..., None] / 255, 1e-3), 0)
    out = np.zeros((OUT, OUT, 4), np.float32)
    ox, oy = round(OUT / 2 - cx * s), round(top_out - top * s)
    sy0, sx0 = max(0, -oy), max(0, -ox)
    dy0, dx0 = max(0, oy), max(0, ox)
    hh, ww = min(nh - sy0, OUT - dy0), min(nw - sx0, OUT - dx0)
    out[dy0:dy0 + hh, dx0:dx0 + ww, :3] = rgb[sy0:sy0 + hh, sx0:sx0 + ww]
    out[dy0:dy0 + hh, dx0:dx0 + ww, 3] = al[sy0:sy0 + hh, sx0:sx0 + ww]
    # fade the bottom crop over 26 px so the figure ends softly, not on a hard cut
    ramp = np.clip((OUT - 1 - np.arange(OUT)) / 26, 0, 1) ** 1.2
    out[..., 3] *= ramp[:, None]
    out = np.clip(np.rint(out), 0, 255).astype(np.uint8)
    out[out[..., 3] == 0, :3] = 0
    im = Image.fromarray(out, 'RGBA')
    if s > 1.4:   # a sheet view is upscaled ~3x: a light unsharp mask on the colour keeps texture, alpha untouched
        # sharpen against the figure's own colours carried outwards, not against black (no bright overshoot)
        arr = np.asarray(im, np.float32)
        solid = arr[..., 3] > 128
        _, (iy, ix) = nd.distance_transform_edt(~solid, return_indices=True)
        ext = arr[iy, ix, :3]
        rgb = Image.fromarray(ext.astype(np.uint8), 'RGB').filter(ImageFilter.UnsharpMask(radius=2.2, percent=55, threshold=1))
        # and the upscaled matte is smoothed so its edge does not show the source pixel steps
        al = im.getchannel('A').filter(ImageFilter.GaussianBlur(1.3))
        al = al.point(lambda v: 0 if v < 10 else min(255, round((v - 10) * 255 / 225)))
        im = Image.merge('RGBA', (*rgb.split(), al))
    return im


def main():
    yazan, leen, out_dir = sys.argv[1:4]
    prev = sys.argv[sys.argv.index('--preview') + 1] if '--preview' in sys.argv else None
    sheet = sys.argv[sys.argv.index('--leen-sheet') + 1] if '--leen-sheet' in sys.argv else None
    arg = lambda k: sys.argv[sys.argv.index(k) + 1] if k in sys.argv else None
    poses = {'g9f': arg('--leen-poses'), 'g9m': arg('--yazan-poses')}
    poses = {k: np.asarray(Image.open(v).convert('RGB'), np.float32) for k, v in poses.items() if v}
    sheet_img = np.asarray(Image.open(sheet).convert('RGB'), np.float32) if sheet else None
    only = sys.argv[sys.argv.index('--only') + 1].split(',') if '--only' in sys.argv else None
    os.makedirs(out_dir, exist_ok=True)
    for kind, video in (('g9m', yazan), ('g9f', leen)):
        # one scale per character: measured on the idle frame, so all states line up (same pivot, same size)
        fg, a = key(frame(video, FRAMES[kind]['idle']))
        top0, H0, _, hw0 = frame_box(a)
        s0 = (OUT - TOP) / (SHOW * H0)
        pose_cut = {}
        if kind in poses:
            # one scale for the whole pose sheet, from its neutral figure (arms down, head free) vs the video idle
            (bx0, by0, bx1, by1), _ = POSE_VIEWS[kind]['neutral']
            _, an = key_light(poses[kind][by0:by1, bx0:bx1])
            _, _, _, hwn = frame_box(an)
            s_pose = s0 * hw0 / hwn
        for mood, n in FRAMES[kind].items():
            box = SHEET.get(kind, {}).get(mood) if sheet_img is not None and kind == 'g9f' else None
            if only and f'{kind}-{mood}' not in only:
                continue
            view = POSE_STATES.get(kind, {}).get(mood) if kind in poses else None
            if view:
                if view not in pose_cut:
                    (x0, y0, x1, y1), (hx0, hx1) = POSE_VIEWS[kind][view]
                    fg, a = key_light(poses[kind][y0:y1, x0:x1], (kind, view) in GLOW_MARKS)
                    top, cx, fig_top = head_box(a, (hx0 - x0, hx1 - x0))
                    # a raised fist or hand above the head: lower the figure just enough to keep it in frame
                    lift = max(0.0, (top - fig_top) * s_pose + 10 - TOP)
                    im = place(fg, a, top, None, cx, s_pose, top_out=TOP + lift)
                    pose_cut[view] = im
                im = pose_cut[view]
                s, n = s_pose, f'pose:{view}'
            elif box:
                x0, y0, x1, y1 = box
                fg, a = key_light(sheet_img[y0:y1, x0:x1])
                top, H, cx, hw = frame_box(a)
                s = s0 * hw0 / hw            # another source: match the idle head size exactly
                n = f'sheet{box}'
            else:
                fg, a = key(frame(video, n))
                top, H, cx, hw = frame_box(a)
                # the camera moves between frames: keep the head the same size as in idle (clamped to +-14 %)
                s = s0 * float(np.clip(hw0 / hw, 0.86, 1.14))
            if not view:
                im = place(fg, a, top, H, cx, s)
            im.save(os.path.join(out_dir, f'{kind}-{mood}.webp'), 'WEBP', quality=90, alpha_quality=100, method=6)
            if prev:
                os.makedirs(prev, exist_ok=True)
                for name, col in (('light', (246, 247, 249)), ('dark', (18, 22, 28))):
                    bgim = Image.new('RGBA', im.size, col + (255,)); bgim.alpha_composite(im)
                    bgim.convert('RGB').save(os.path.join(prev, f'{kind}-{mood}-{name}.png'))
            print(kind, mood, n, 'scale', round(s / s0, 3))


if __name__ == '__main__':
    main()
