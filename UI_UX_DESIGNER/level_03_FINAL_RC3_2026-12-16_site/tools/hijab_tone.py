"""Salma's hijab in the filmed clips: the video gave it cream, her approved stills mauve-pink (L3.13).

One constant Lab offset, the same on every frame (so no flicker), moves the clip hijab's mean colour onto the stills'
mean colour and keeps its own light, shadows and folds. The offset is weighted by a mask of the hijab only: light,
near-neutral cloth above the coat line (bridged across the shirt between the lapels), outside the face (with eyes and
mouth) and the hands, joined to the head (so cuffs, the pen and the book stay as they are).
Measured: clip hijab L 74.8 a 6.6 b 5.5 over all 205 frames; stills (idle, welcome, cheer, think, success, focus)
L 76.6 a 11.2 b 0.7.
"""
import numpy as np, scipy.ndimage as nd
from PIL import Image, ImageDraw
from scipy.spatial import ConvexHull

SHIFT = {'bacf': (1.8, 4.6, -4.8)}     # dL, da, db

_M = np.array([[0.4124564, 0.3575761, 0.1804375], [0.2126729, 0.7151522, 0.0721750], [0.0193339, 0.1191920, 0.9503041]])
_W = np.array([0.95047, 1.0, 1.08883])


def rgb2lab(c):
    c = np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4); x = c @ _M.T / _W
    f = np.where(x > 0.008856, np.cbrt(x), 7.787 * x + 16 / 116)
    return np.stack([116 * f[..., 1] - 16, 500 * (f[..., 0] - f[..., 1]), 200 * (f[..., 1] - f[..., 2])], -1)


def lab2rgb(L):
    fy = (L[..., 0] + 16) / 116; f = np.stack([fy + L[..., 1] / 500, fy, fy - L[..., 2] / 200], -1)
    c = np.clip((np.where(f ** 3 > 0.008856, f ** 3, (f - 16 / 116) / 7.787) * _W) @ np.linalg.inv(_M).T, 0, 1)
    return np.where(c <= 0.0031308, 12.92 * c, 1.055 * np.power(c, 1 / 2.4) - 0.055)


def hull(mask):
    ys, xs = np.nonzero(mask)
    if len(xs) < 10: return mask
    p = np.c_[xs, ys]; v = p[ConvexHull(p).vertices]
    im = Image.new('L', mask.shape[::-1], 0); ImageDraw.Draw(im).polygon([tuple(q) for q in v], fill=1)
    return np.asarray(im, bool)

def weight(rgba, coat_hi=345):
    """Hijab weight 0..1: light, near-neutral cloth above the coat line, outside the face, joined to the head."""
    a = rgba[..., 3]; L = rgb2lab(rgba[..., :3])
    C = np.hypot(L[..., 1], L[..., 2]); h = np.degrees(np.arctan2(L[..., 2], L[..., 1])) % 360
    H, W = a.shape; solid = a > 0.5
    ys = np.nonzero(solid.any(1))[0]; y0 = ys[0]
    xc = np.nonzero(solid[y0:y0 + 40].any(0))[0].mean()          # head centre: the top of the hijab
    coat = nd.binary_opening(solid & (C > 9) & (h > 255) & (h < coat_hi), np.ones((3, 3)))
    run = nd.uniform_filter1d(coat.astype(np.float32), 7, axis=0, origin=-3) > 0.99
    top = np.where(run.any(0), run.argmax(0), H).astype(np.float32)
    # the shirt between the lapels: columns round the centre whose coat starts far lower than the lapels' top
    xs = np.arange(W); win = np.abs(xs - xc) < 150
    thr = top[win].min() + 45
    line = top.copy()
    gap = win & (top > thr)                                     # every run of such columns, bridged lapel to lapel
    lab_g, ng = nd.label(gap)
    for sl in nd.find_objects(lab_g):
        l, r = max(sl[0].start - 1, 0), min(sl[0].stop, W - 1)
        line[l:r + 1] = np.interp(xs[l:r + 1], [l, r], [min(top[l], thr), min(top[r], thr)])
    # the face (with eyes and mouth): skin joined to the head, eroded first so a hand touching the chin stays apart
    skin = nd.binary_opening(solid & (C > 20) & (h > 25) & (h < 80), np.ones((3, 3)))
    core = nd.binary_erosion(skin, iterations=6); lab_, n = nd.label(core)
    face = np.zeros_like(skin)
    if n:
        best, bd = 0, 1e9
        for i, sl in enumerate(nd.find_objects(lab_), 1):
            cy, cx = (sl[0].start + sl[0].stop) / 2, (sl[1].start + sl[1].stop) / 2
            sz = (lab_[sl] == i).sum()
            d = abs(cx - xc) + abs(cy - (y0 + 120)) - sz / 50
            if sz > 400 and d < bd: best, bd = i, d
        if best:
            face = nd.binary_dilation(lab_ == best, iterations=6) & skin
            face = nd.binary_dilation(hull(face), iterations=2)
    skin = nd.binary_dilation(nd.binary_fill_holes(skin), iterations=2) | face
    yy = np.arange(H)[:, None]
    above = np.clip((line[None, :] + 4 - yy) / 6, 0, 1)
    neutral = np.clip((21 - C) / 6, 0, 1)
    w = above * neutral * (L[..., 0] > 20) * ~skin
    # keep the cloth joined to the head (drops cuffs, the pen, the book)
    lab2, n2 = nd.label(nd.binary_dilation(w > 0.2, iterations=1) & solid)
    keep = np.zeros(n2 + 1, bool)
    for i, sl in enumerate(nd.find_objects(lab2), 1):
        m = lab2[sl] == i; sz = m.sum(); cx = (np.nonzero(m)[1].mean() + sl[1].start)
        keep[i] = sz >= 600 and abs(cx - xc) < 170
    region = nd.binary_dilation(keep[lab2], iterations=6)        # carries the colour under the transparent edge too
    return w * region, L


def tone(kind, im):
    """The clip frame with the hijab recoloured (other characters: unchanged)."""
    if kind not in SHIFT:
        return im
    x = np.asarray(im.convert('RGBA'), np.float32) / 255
    w, L = weight(x)
    for i, d in enumerate(SHIFT[kind]):
        L[..., i] += w * d
    out = np.asarray(im.convert('RGBA')).copy(); m = w > 0          # every other pixel stays byte for byte
    out[m, :3] = np.round(lab2rgb(L[m]) * 255).astype(np.uint8)
    return Image.fromarray(out, 'RGBA')
