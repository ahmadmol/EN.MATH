"""L3.11 · filmed motion clips of Leen, Karim and Salma from the owner's final full-body videos, the way Yazan's
library was made (tools/clip_cutout.py: same key, same one-transform-per-video placement, same encoding).

    python -I tools/char_clips.py --video g9f "<Downloads>/Untitled video (16).mp4" --video bacm ".../(15).mp4" \
        --video bacf ".../(14).mp4" --work <dir> [--only g9f-wave,bacm-clap] [--encode assets/chars/clips] [--test]

Each video is ONE continuous 10 s take: gestures flow into each other and the figure is at rest only at the very
start. A clip is the span of one gesture, cut at the slowest frames between gestures (measured: the frame-to-frame
change has its minimum there); the player crossfades in and out of it (to the idle clip where there is one, else to
the approved idle still). Ranges below come from the frames, not from the prompt that made the video; left out:
the frames where the notebook pops in or vanishes (Leen 124-127 and 174-179, Karim 120-127 and 169-171, Salma 123-125 and 171-178),
and the swing between eureka and the watch. Never redrawn, never morphed: every output frame is one video frame,
keyed and placed with one scale per video, measured on its neutral frame 0 against the approved idle still
(assets/chars/<kind>-idle.webp): same head size, head top and centre. The videos are 30 fps made from 24 fps; the
repeated frame of every five is dropped by its phase, so a still moment (idle) keeps all its real frames.
Dev-only tool; nothing ships.
"""
import os, sys
from multiprocessing import Pool
import numpy as np
from scipy import ndimage as nd
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import g9_cutout as g9          # noqa: E402
import bac_cutout as bc         # noqa: E402
import clip_cutout as cc        # noqa: E402
from hijab_tone import tone     # noqa: E402

# per character: name -> source ranges (30 fps numbering, inclusive), the frame where the gesture lands, how it ends
# ('back' = back to idle by the player, 'hold' = stays on its last frame, 'loop' = best seamless loop of >= n frames),
# 'partial' = filmed, but only part of the gesture (said in the gallery). 'trim' = (head, tail): output frames
# dropped after the pulldown, where the clip still showed the end of the gesture before it or the start of the next
# one (the bug-fix round: Salma's and Karim's wave ended on the raised finger of the point that follows).
CLIPS = {
    'g9f': {
        'wave': {'r': [(6, 32)], 'peak': 20, 'end': 'back', 'trim': (0, 3)},
        'point': {'r': [(34, 74)], 'peak': 48, 'end': 'back'},
        'clap': {'r': [(74, 96)], 'peak': 84, 'end': 'back', 'trim': (3, 0)},
        'explain': {'r': [(96, 122)], 'peak': 104, 'end': 'back'},
        'write': {'r': [(128, 166)], 'peak': 0, 'end': 'loop', 'loop': 24},
        'think': {'r': [(164, 173)], 'peak': 170, 'end': 'hold', 'partial': 1},
        'eureka': {'r': [(180, 196)], 'peak': 184, 'end': 'hold', 'partial': 1},
        'time': {'r': [(204, 232)], 'peak': 214, 'end': 'back', 'trim': (4, 0)},
        'walk': {'r': [(232, 268)], 'peak': 252, 'end': 'back'},
        'jump': {'r': [(272, 301)], 'peak': 288, 'end': 'back', 'tall': 1},
    },
    'bacm': {
        'idle': {'r': [(0, 25), (24, 1)], 'peak': 0, 'end': 'back', 'partial': 1},
        'wave': {'r': [(25, 40)], 'peak': 34, 'end': 'back', 'trim': (0, 3)},
        'point': {'r': [(40, 60)], 'peak': 50, 'end': 'back'},
        'thumbs': {'r': [(60, 76)], 'peak': 68, 'end': 'back', 'trim': (3, 0)},
        'clap': {'r': [(76, 94)], 'peak': 84, 'end': 'back', 'trim': (3, 2)},
        'explain': {'r': [(96, 119)], 'peak': 104, 'end': 'back'},
        'write': {'r': [(128, 168)], 'peak': 0, 'end': 'loop', 'loop': 24},
        'think': {'r': [(172, 183)], 'peak': 178, 'end': 'hold'},
        'eureka': {'r': [(183, 195)], 'peak': 186, 'end': 'hold'},
        'time': {'r': [(204, 234)], 'peak': 216, 'end': 'back', 'trim': (2, 0)},
        'walk': {'r': [(236, 270)], 'peak': 252, 'end': 'back'},
        'jump': {'r': [(270, 301)], 'peak': 286, 'end': 'back', 'tall': 1},
    },
    'bacf': {
        'wave': {'r': [(4, 34)], 'peak': 18, 'end': 'back', 'trim': (0, 4)},
        'point': {'r': [(36, 58)], 'peak': 48, 'end': 'back'},
        'thumbs': {'r': [(60, 78)], 'peak': 68, 'end': 'back'},
        'clap': {'r': [(80, 94)], 'peak': 86, 'end': 'back', 'trim': (3, 0)},
        'explain': {'r': [(96, 122)], 'peak': 106, 'end': 'back'},
        'write': {'r': [(126, 170)], 'peak': 0, 'end': 'loop', 'loop': 24},
        'think': {'r': [(179, 194)], 'peak': 182, 'end': 'hold'},
        'eureka': {'r': [(195, 200)], 'peak': 198, 'end': 'hold', 'partial': 1},
        'time': {'r': [(212, 236)], 'peak': 220, 'end': 'back', 'trim': (2, 0)},
        'walk': {'r': [(238, 272)], 'peak': 252, 'end': 'back'},
        'jump': {'r': [(272, 301)], 'peak': 286, 'end': 'back', 'tall': 1},
    },
}
# Karim: the Grade 9 key, as Yazan's curls (bc.key fills the gaps between curls as figure, they are backdrop);
# Salma: the BAC key, whose hue rule keeps her purple coat apart from the magenta backdrop
KEY = {'g9f': g9.key, 'bacm': g9.key, 'bacf': bc.key}
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def pulldown(paths):
    """The repeated frame of every five (24 -> 30 fps): its phase, found where the figure moves."""
    sm = [np.asarray(Image.open(p).convert('L').reduce(8), np.float32) for p in paths]
    d = np.array([1e9] + [np.abs(sm[i] - sm[i - 1]).mean() for i in range(1, len(sm))])
    votes = [i % 5 for i in range(40, len(sm)) if d[i] < 0.12]
    ph = max(range(5), key=votes.count)
    return {i for i in range(len(sm)) if i % 5 == ph and d[i] < 0.5}


def cut(args):
    kind, src, T, out_path = args
    if os.path.exists(out_path):
        return out_path
    fg, a = KEY[kind](cc.rgb(src))
    im = cc.place(fg, a, T['top'], T['cx'], T['s'], T['top_out'], T['extra'])
    arr = np.asarray(im, np.float32).copy()
    solid = arr[..., 3] > 0
    if solid.any():   # edge colour carried out under the transparent area for the video codec (as clip_cutout.cut)
        dist, (iy, ix) = nd.distance_transform_edt(~solid, return_indices=True)
        arr[..., :3] = np.where((dist <= 6)[..., None], arr[iy, ix, :3], 128)
    Image.fromarray(arr.astype(np.uint8), 'RGBA').save(out_path)
    return out_path


def encode(paths, enc, kind, name, loop, extra):
    import subprocess
    h = round(cc.SIZE * (g9.OUT + extra) / g9.OUT)
    ims = [tone(kind, Image.open(p)).resize((cc.SIZE, h), Image.LANCZOS) for p in paths]   # tone: Salma's hijab (L3.13)
    tmp = os.path.join(os.path.dirname(enc.rstrip('/\\')) or '.', f'tmp_{kind}_{name}'); os.makedirs(tmp, exist_ok=True)
    for f in os.listdir(tmp):
        os.remove(os.path.join(tmp, f))
    for i, im in enumerate(ims):
        im.save(os.path.join(tmp, f'{i:03d}.png'))
    webm = os.path.join(enc, f'{kind}-{name}.webm')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', '24', '-i', os.path.join(tmp, '%03d.png'), '-c:v', 'libvpx-vp9',
                    '-pix_fmt', 'yuva420p', '-b:v', '0', '-crf', '34', '-row-mt', '1', '-deadline', 'good', '-cpu-used', '2',
                    '-an', webm], check=True)
    fr = []
    for im in ims:
        im = im.resize((cc.WEBP, round(cc.WEBP * h / cc.SIZE)), Image.LANCZOS)
        a = np.asarray(im).copy(); a[a[..., 3] == 0, :3] = 0; fr.append(Image.fromarray(a, 'RGBA'))
    webp = os.path.join(enc, f'{kind}-{name}.webp')
    durs = [42 if i % 3 != 2 else 41 for i in range(len(fr))]
    fr[0].save(webp, 'WEBP', save_all=True, append_images=fr[1:], duration=durs, loop=0 if loop else 1,
               quality=76, alpha_quality=80, method=6, minimize_size=True)
    for f in os.listdir(tmp):
        os.remove(os.path.join(tmp, f))
    os.rmdir(tmp)
    return os.path.getsize(webm) // 1024, os.path.getsize(webp) // 1024


def main():
    arg = lambda k: sys.argv[sys.argv.index(k) + 1] if k in sys.argv else None
    videos = {sys.argv[i + 1]: sys.argv[i + 2] for i, v in enumerate(sys.argv) if v == '--video'}
    work, enc = arg('--work'), arg('--encode')
    only = arg('--only').split(',') if arg('--only') else None
    meta = {}
    for kind, path in videos.items():
        frames = cc.load_frames(path, os.path.join(work, 'src_' + kind))
        rep = pulldown(frames)
        idle = np.asarray(Image.open(os.path.join(HERE, f'assets/chars/{kind}-idle.webp')), np.float32)[..., 3] / 255
        itop, iH, icx, ihw = g9.frame_box(idle)
        _, a0 = KEY[kind](cc.rgb(frames[0]))
        vtop, _, vcx, _ = g9.frame_box(a0)
        # frame_box measures the head over the top 13 % of the figure: on a still cut at the thighs that is the head,
        # on a full-body frame it reaches the shoulders. So: the head over the SAME depth below its top (the still's
        # band, divided by the scale), solved by iteration
        s = 1.0
        for _ in range(8):
            ys, xs = np.nonzero(a0 > 0.5); band = ys < vtop + 0.13 * iH / s
            s = ihw / (np.percentile(xs[band], 99.5) - np.percentile(xs[band], 0.5))
        T0 = {'top': vtop, 'cx': vcx - (icx - g9.OUT / 2) / s, 's': s, 'top_out': itop}
        print(kind, 'scale', round(s, 3), 'repeats', len(rep), flush=True)
        if '--test' in sys.argv:
            T = dict(T0, extra=0)
            for n in (0, 90, 150, 288):
                cut((kind, frames[n], T, os.path.join(work, f'test_{kind}_{n:03d}.png')))
            continue
        for name, c in CLIPS[kind].items():
            if only and f'{kind}-{name}' not in only:
                continue
            ranges = c['r']
            if c['end'] == 'loop':
                i, j = cc.loop_span(frames, *ranges[0], c['loop'])
                ranges = [(i, j - 1)]
            src = [n for a, b in ranges for n in (range(a, b + 1) if a <= b else range(a, b - 1, -1)) if n not in rep]
            h, t = c.get('trim', (0, 0)); src = src[h:len(src) - t]
            extra = 0
            if c.get('tall'):   # how far the figure rises above the square: measured on the highest frame
                tops = []
                for n in src[::2]:
                    _, a = KEY[kind](cc.rgb(frames[n]))
                    ys = np.nonzero(a.max(1) > 0.3)[0]
                    tops.append((ys.min() - vtop) * s + itop)
                extra = int(np.ceil(max(0, -min(tops) + 12) / 24) * 24)
            T = dict(T0, extra=extra)
            cache = os.path.join(work, f"cut_{kind}{'_tall%d' % extra if extra else ''}"); os.makedirs(cache, exist_ok=True)
            with Pool(3) as pool:
                pool.map(cut, [(kind, frames[n], T, os.path.join(cache, f'{n:03d}.png')) for n in sorted(set(src))])
            paths = [os.path.join(cache, f'{n:03d}.png') for n in src]
            peak = min(range(len(src)), key=lambda i: abs(src[i] - c['peak']))
            meta[f'{kind}-{name}'] = {'ms': round(len(src) * 1000 / 24), 'peak': round(peak * 1000 / 24), 'tall': extra}
            line = f'{kind} {name} {len(src)} frames {meta[f"{kind}-{name}"]}'
            if enc:
                line += ' %d KB webm, %d KB webp' % encode(paths, enc, kind, name, c['end'] == 'loop', extra)
            print(line, flush=True)
    print('META', meta)


if __name__ == '__main__':
    main()
