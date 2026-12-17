"""Dev-only: cut the approved BAC characters (Karim, Salma) out of their turnaround videos.

Usage:  python -I tools/bac_cutout.py <karim.mp4> <salma.mp4> <out_dir> --karim-poses tools/ref_bacm_poses.webp
            --salma-poses tools/ref_bacf_poses.webp [--only bacm-think,...] [--preview <dir>]

Same pipeline as g9_cutout.py (whose functions it reuses unchanged): one real video frame per state, magenta key,
colour un-mix, one scale and pivot per character. The approved art for BAC is two A-pose turnaround videos
(1080x1920, magenta), two turnaround sheets and two pose sheets (tools/ref_bac*_poses.webp: neutral, wave, confident
3/4, thinking, holding a book, reading/writing, celebration, walking). Every state comes from a pose (POSE_STATES), keyed
off the light backdrop and placed at the scale of the video idle (head width), exactly as for Grade 9; FRAMES (video
frames) is the fallback when no pose sheet is given. Nothing is redrawn. Output: assets/chars/bac{m,f}-<mood>.webp.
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


# pose sheets (1122x1402): view -> (crop box, head columns) in sheet pixels
POSE_VIEWS = {
    'bacm': {'neutral': ((55, 90, 275, 640), (125, 205)), 'wave': ((300, 90, 535, 640), (400, 485)),
             'confident': ((600, 90, 800, 640), (655, 740)), 'think': ((875, 90, 1065, 640), (918, 1000)),
             'book': ((70, 725, 265, 1275), (125, 210)), 'read': ((325, 725, 535, 1275), (402, 490)),
             'celebrate': ((565, 715, 825, 1275), (640, 722)), 'walk': ((855, 725, 1085, 1280), (928, 1015))},
    'bacf': {'neutral': ((55, 80, 255, 620), (112, 200)), 'wave': ((320, 80, 535, 620), (388, 478)),
             'confident': ((595, 80, 810, 620), (640, 728)), 'think': ((880, 80, 1085, 620), (930, 1018)),
             'book': ((55, 710, 255, 1260), (112, 200)), 'read': ((315, 710, 535, 1260), (372, 470)),
             'celebrate': ((575, 710, 815, 1260), (625, 718)), 'walk': ((850, 710, 1105, 1265), (928, 1018))},
}
_S = {'idle': 'neutral', 'welcome': 'wave', 'study': 'book', 'focus': 'read', 'think': 'think', 'cheer': 'confident',
      'correct': 'confident', 'wrong': 'neutral', 'retry': 'walk', 'success': 'celebrate', 'celebrate': 'celebrate',
      'achieve': 'confident', 'rest': 'neutral'}
POSE_STATES = {'bacm': _S, 'bacf': _S}


def solid_inside(img, fg, a, max_hole=600):
    """Pose-sheet fix: white details inside the figure (the book's EN.MATH letters, the page edges) are close to the
    light backdrop, so the sheet matte leaves them see-through. Small enclosed holes are figure; so is every pixel
    more than 3 px from a remaining gap. Real pockets of backdrop (an arm on the hip) are large and stay open."""
    gaps, n = nd.label(a < 0.5)
    edge_ids = set(np.unique(np.concatenate([gaps[0], gaps[-1], gaps[:, 0], gaps[:, -1]]))) - {0}
    if n:
        area = nd.sum(np.ones_like(a), gaps, range(1, n + 1))
        small = [i + 1 for i in range(n) if area[i] < max_hole and (i + 1) not in edge_ids]
        hole = np.isin(gaps, small)
        a = np.where(hole, 1.0, a); fg = np.where(hole[..., None], img, fg)
    depth = nd.distance_transform_edt(a >= 0.5)
    inner = (depth > 3) & (a < 1)
    a = np.where(inner, 1.0, a); fg = np.where(inner[..., None], img, fg)
    return fg, a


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
    arg = lambda k: sys.argv[sys.argv.index(k) + 1] if k in sys.argv else None
    prev = arg('--preview')
    only = arg('--only').split(',') if arg('--only') else None
    poses = {'bacm': arg('--karim-poses'), 'bacf': arg('--salma-poses')}
    poses = {k: np.asarray(Image.open(v).convert('RGB'), np.float32) for k, v in poses.items() if v}
    os.makedirs(out_dir, exist_ok=True)
    for kind, video in (('bacm', karim), ('bacf', salma)):
        # one scale per character, from the video idle; the pose sheet is matched to it by head width
        fg, a = key(g9.frame(video, FRAMES[kind]['idle']))
        top0, H0, _, hw0 = g9.frame_box(a)
        s0 = (g9.OUT - g9.TOP) / (g9.SHOW * H0)
        if kind in poses:
            (bx0, by0, bx1, by1), _ = POSE_VIEWS[kind]['neutral']
            _, an = g9.key_light(poses[kind][by0:by1, bx0:bx1])
            s_pose = s0 * hw0 / g9.frame_box(an)[3]
        cut = {}
        for mood, n in FRAMES[kind].items():
            if only and f'{kind}-{mood}' not in only:
                continue
            view = POSE_STATES[kind][mood] if kind in poses else None
            if view:
                if view not in cut:
                    (x0, y0, x1, y1), (hx0, hx1) = POSE_VIEWS[kind][view]
                    crop = poses[kind][y0:y1, x0:x1]
                    # Karim's curls: the soft white haze of the sheet backdrop around the hair is backdrop (glow rule);
                    # never for Salma, whose hijab is that pale itself
                    fg, a = g9.key_light(crop, kind == 'bacm')
                    fg, a = solid_inside(crop, fg, a)
                    top, cx, fig_top = g9.head_box(a, (hx0 - x0, hx1 - x0))
                    lift = max(0.0, (top - fig_top) * s_pose + 10 - g9.TOP)   # raised hands stay in frame
                    cut[view] = g9.place(fg, a, top, None, cx, s_pose, top_out=g9.TOP + lift)
                im, s, n = cut[view], s_pose, f'pose:{view}'
            else:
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
