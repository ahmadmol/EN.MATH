"""Dev-only: cut the approved BAC characters (Karim, Salma) out of their turnaround videos.

Usage:  python -I tools/bac_cutout.py <karim.mp4> <salma.mp4> <out_dir> [--only bacm-think,...] [--preview <dir>]

Same pipeline as g9_cutout.py (whose functions it reuses unchanged): one real video frame per state, magenta key,
colour un-mix, one scale and pivot per character. The approved art for BAC is two A-pose turnaround videos
(1080x1920, magenta) plus two turnaround sheets with the same views; there are no action poses, so each state
takes the closest approved frame (front, 3/4 turn, looking down, looking up, eyes closed, smiling) and the site's
whole-figure motion and light effects do the rest. Nothing is redrawn. Output: assets/chars/bac{m,f}-<mood>.webp.
"""
import os, sys
import numpy as np
from PIL import Image
from scipy import ndimage as nd

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import g9_cutout as g9  # noqa: E402

# state -> frame (30 fps), picked by eye. Karim: front 118-134 · 3/4 turn 10-18 / 100-110 · looking down 138-146 ·
# low camera, looking up 158-181. Salma: 3/4 smile 100 · looking up 160-192 · eyes closed 202-206 · front smile 224-296.
FRAMES = {
    'bacm': {'idle': 122, 'welcome': 106, 'study': 142, 'focus': 138, 'think': 170, 'cheer': 126, 'correct': 130,
             'wrong': 118, 'retry': 18, 'success': 134, 'celebrate': 158, 'achieve': 178, 'rest': 146},
    'bacf': {'idle': 248, 'welcome': 272, 'study': 296, 'focus': 232, 'think': 176, 'cheer': 264, 'correct': 280,
             'wrong': 240, 'retry': 100, 'success': 286, 'celebrate': 256, 'achieve': 216, 'rest': 206},
}


def key(img):
    """g9_cutout.key plus two BAC rules: Salma's purple coat is close to the magenta backdrop in "magenta-ness",
    so hue decides too (the backdrop is red over blue, the coat blue over red), and the inside of the silhouette is
    solid figure (no see-through folds). The spill fix starts a little higher, so the coat keeps its violet."""
    m = np.minimum(img[..., 0], img[..., 2]) - img[..., 1]
    border = np.zeros(m.shape, bool); border[:, :60] = border[:, -60:] = True; border[:60] = True
    bm = np.median(m[border])
    sure = (m > bm - 7) & (img.sum(-1) > 250)
    bg = g9.bg_model(img, sure)
    bgm = np.minimum(bg[..., 0], bg[..., 2]) - bg[..., 1]
    a_m = 1 - np.clip((m - 4) / np.maximum(bgm - 12, 8), 0, 1)
    d = np.linalg.norm(img - bg, axis=-1)
    a_d = np.clip((d - 60) / 50, 0, 1)
    rb, bg_rb = img[..., 0] - img[..., 2], bg[..., 0] - bg[..., 2]
    a_h = np.clip((bg_rb - rb - 22) / 24, 0, 1)
    a = np.maximum(np.maximum(a_m, a_d), a_h)
    lab, k = nd.label(a > 0.5)
    if k:
        sizes = nd.sum(np.ones_like(a), lab, range(1, k + 1))
        body = lab == (1 + int(np.argmax(sizes)))
        a = np.where(nd.binary_dilation(body, iterations=3), a, 0)
    # solid inside: everything more than 3 px inside the outline, unless it is an open pocket of backdrop
    gaps, n = nd.label(a < 0.5)
    open_ids = set(np.unique(gaps[border])) - {0}
    outside = np.isin(gaps, list(open_ids)) & (gaps > 0)
    if n:
        area = nd.sum(np.ones_like(a), gaps, range(1, n + 1))
        small = np.isin(gaps, [i + 1 for i in range(n) if area[i] < 800])
        a = np.where(small & ~outside & (d > 25), 1.0, a)
    depth = nd.distance_transform_edt(~outside)
    a = np.where((depth > 3) & (d > 25), 1.0, a)
    a = np.clip(nd.grey_erosion(a, size=(2, 2)) * 0.8 + a * 0.2, 0, 1)
    a = nd.gaussian_filter(a, 0.55)
    a[a < 0.02] = 0
    aa = np.maximum(a, 0.15)[..., None]
    fg = np.clip((img - (1 - aa) * bg) / aa, 0, 255)
    edge = nd.binary_dilation(a < 0.97, iterations=4)[..., None]
    mm = np.minimum(fg[..., 0], fg[..., 2]) - fg[..., 1]
    exc = np.clip(mm - 16, 0, None)[..., None]
    fix = fg.copy(); fix[..., 0:1] -= exc; fix[..., 2:3] -= exc
    fg = np.where(edge, np.clip(fix, 0, 255), fg)
    return fg, a


def main():
    karim, salma, out_dir = sys.argv[1:4]
    prev = sys.argv[sys.argv.index('--preview') + 1] if '--preview' in sys.argv else None
    only = sys.argv[sys.argv.index('--only') + 1].split(',') if '--only' in sys.argv else None
    os.makedirs(out_dir, exist_ok=True)
    for kind, video in (('bacm', karim), ('bacf', salma)):
        fg, a = key(g9.frame(video, FRAMES[kind]['idle']))
        top0, H0, _, hw0 = g9.frame_box(a)
        s0 = (g9.OUT - g9.TOP) / (g9.SHOW * H0)
        for mood, n in FRAMES[kind].items():
            if only and f'{kind}-{mood}' not in only:
                continue
            fg, a = key(g9.frame(video, n))
            top, H, cx, hw = g9.frame_box(a)
            # the camera moves (closer, lower) between parts of the turnaround: keep the head the idle size
            s = s0 * float(np.clip(hw0 / hw, 0.6, 1.6))
            im = g9.place(fg, a, top, H, cx, s)
            im.save(os.path.join(out_dir, f'{kind}-{mood}.webp'), 'WEBP', quality=90, alpha_quality=100, method=6)
            if prev:
                os.makedirs(prev, exist_ok=True)
                for name, col in (('light', (246, 247, 249)), ('dark', (18, 22, 28))):
                    bgim = Image.new('RGBA', im.size, col + (255,)); bgim.alpha_composite(im)
                    bgim.convert('RGB').save(os.path.join(prev, f'{kind}-{mood}-{name}.png'))
            print(kind, mood, n, 'scale', round(s / s0, 3))


if __name__ == '__main__':
    main()
