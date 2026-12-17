"""Yazan's motion library (L3.7): real motion from the owner's four gesture videos, cut out frame by frame.

    python -I tools/clip_cutout.py --video a "<Downloads>/Untitled video (6).mp4" --video b "<Downloads>/Untitled video (7).mp4" \
        --video c "<Downloads>/Untitled video (8).mp4" --video d "<Downloads>/Untitled video (9).mp4" \
        --work <dir> [--only point,clap] [--encode assets/chars/clips]

Every frame is keyed with the Grade 9 magenta key (g9_cutout.key) and placed with ONE transform per video, measured on
its first (neutral) frame against Yazan's approved idle still (assets/chars/g9m-idle.webp): same head size, head top
and torso centre. So every clip, from any of the videos, has the same scale and pivot as the stills, nothing jitters,
and the body's own turn, lean and bounce stay as filmed. Never redrawn, never morphed: every output frame is one video
frame. A source frame is keyed once (cache in <work>/cut_<video>), whatever number of clips use it.

The videos are 30 fps made from 24 fps (every fifth frame is a repeat): repeats are dropped, the clips play at 24 fps.
A clip is one or more source ranges played in order; a range given high-to-low plays backwards. Frames are joined only
where they hold the same pose, so nothing jumps:
  - a gesture that the video never brings back to neutral returns by playing its own way in backwards: from the
    frame of the way in closest to where it ended ('end': 'auto', see auto_out; open), or the whole way (reassure);
    explain keeps the filmed take that follows it (a thumb up, then neutral) rather than a join that would show;
  - reassure starts from neutral through clap's way up (frame 19 = frame 60: hands together in front of the chest).
Book clips (read, write, think, eureka) hold: the book has no filmed way in or out (it pops in at 58-68 and flies
off at 244-250, both left out), so they are the states that last while the student works.
Left out as well: 259-279 of video c (both hands outside the filmed frame at the top of the stretch).

Output per clip: <name>.webm (VP9 with alpha, 480 px: browsers that play it; ~3x smaller than WebP, pausable) and
<name>.webp (animated, 360 px: Safari; the Compose port re-encodes from the frames). Dev-only tool; nothing ships.
"""
import os
import subprocess
import sys
from multiprocessing import Pool

import numpy as np
from scipy import ndimage as nd
from PIL import Image

sys.path.insert(0, os.path.dirname(__file__))
import g9_cutout as g9  # noqa: E402

# per clip: source video, frame ranges (30 fps numbering, inclusive), the frame where the gesture lands (effects burst
# there), and how it ends: 'back' = the filmed return to neutral is in the ranges; 'out': 'auto' = return added here;
# 'hold' = stays on its last frame (book clips); 'loop' = min length of the best seamless loop inside the range.
CLIPS = {
    'point': {'video': 'a', 'ranges': [(2, 58)], 'peak': 22, 'end': 'back'},              # points to the side and back
    'explain': {'video': 'a', 'ranges': [(62, 200)], 'peak': 108, 'end': 'back'},          # explains, approves (thumb), back: one filmed take
    'thumbs': {'video': 'a', 'ranges': [(200, 170), (170, 200)], 'peak': 179, 'end': 'back'},  # thumb up (the filmed return reversed), holds, back
    'open': {'video': 'a', 'ranges': [(252, 300)], 'peak': 280, 'end': 'auto'},           # hands together, arms open wide
    'clap': {'video': 'b', 'ranges': [(0, 62), (19, 0)], 'peak': 30, 'end': 'back'},       # claps; back down from hands-together (62 = 19)
    'reassure': {'video': 'b', 'ranges': [(0, 19), (60, 100), (99, 60), (19, 0)], 'peak': 88, 'end': 'back'},  # open palms, head tilt, and the same way back
    'idle': {'video': 'c', 'ranges': [(0, 57)], 'peak': 0, 'end': 'back'},                 # breathing, weight shift, a blink (57 ~ 0)
    'read': {'video': 'c', 'ranges': [(69, 134)], 'peak': 0, 'end': 'hold'},               # reads, turns a page
    'write': {'video': 'c', 'ranges': [(135, 186)], 'peak': 0, 'end': 'loop', 'loop': 30},  # writes, eyes on the page
    'think': {'video': 'c', 'ranges': [(190, 216)], 'peak': 200, 'end': 'hold'},           # pen to the chin, thinks
    'eureka': {'video': 'c', 'ranges': [(216, 243)], 'peak': 228, 'end': 'hold'},          # from the chin: finger up, smile
    'relax': {'video': 'c', 'ranges': [(280, 300)], 'peak': 0, 'end': 'back'},             # end of the stretch: arms down
    'wave': {'video': 'd', 'ranges': [(9, 50)], 'peak': 27, 'end': 'back'},                # waves hello / goodbye
    'walk': {'video': 'd', 'ranges': [(57, 132)], 'peak': 100, 'end': 'back'},             # walks on the spot, stops
    'jump': {'video': 'd', 'ranges': [(150, 219)], 'peak': 177, 'end': 'back', 'tall': 120},  # crouch, jump, fists up, land
    'time': {'video': 'd', 'ranges': [(236, 290)], 'peak': 258, 'end': 'back'},            # looks at the watch, arm down
}
SIZE = 480   # covers the largest figure on a phone (~170 css px at 2.75x)
WEBP = 360


def load_frames(video, d):
    """Every source frame as a PNG in <d> (decoding them all into memory would take ~2 GB)."""
    os.makedirs(d, exist_ok=True)
    if not os.path.exists(os.path.join(d, '000.png')):
        subprocess.run(['ffmpeg', '-v', 'error', '-i', video, '-fps_mode', 'passthrough', '-start_number', '0',
                        os.path.join(d, '%03d.png')], check=True)
    return sorted(os.path.join(d, f) for f in os.listdir(d))


def rgb(path):
    return np.asarray(Image.open(path).convert('RGB'), np.float32)


def small(path):
    return np.asarray(Image.open(path).convert('RGB').crop((0, 100, 1080, 1500)).reduce(6), np.float32)


def repeats(paths):
    """Indices of frames that only repeat the previous one (the 24 -> 30 fps pulldown)."""
    sm = [np.asarray(Image.open(p).convert('L').reduce(8), np.float32) for p in paths]
    return {i for i in range(1, len(sm)) if np.abs(sm[i] - sm[i - 1]).mean() < 0.12}


def loop_span(paths, a, b, min_len):
    """(i, j): frames i..j-1 loop best (frame j looks most like frame i), at least min_len source frames long."""
    sm = {n: small(paths[n]) for n in range(a, b + 1)}
    best = min(((np.abs(sm[i] - sm[j]).mean(), i, j) for i in range(a, b + 1) for j in range(i + min_len, b + 1)))
    print('   loop', best[1], '->', best[2], 'diff', round(float(best[0]), 2))
    return best[1], best[2]


def auto_out(paths, src):
    """The way back to neutral: end at frame j (late in the clip), then play the way in backwards from k (early in
    the clip), where frames j and k hold the closest pose."""
    sm = {n: small(paths[n]) for n in set(src)}
    L = len(src)
    best = min((np.abs(sm[src[j]] - sm[src[k]]).mean(), j, k)
               for j in range(int(L * 0.7), L) for k in range(1, int(L * 0.55)) if k < j - 8)
    _, j, k = best
    print('   out: end at', src[j], 'then back from', src[k], 'diff', round(float(best[0]), 2))
    return src[:j + 1] + src[k - 1::-1]


def place(fg, a, top, cx, s, top_out, extra):
    """g9.place on a canvas `extra` px taller at the top (the jump leaves the square), same figure position."""
    if not extra:
        return g9.place(fg, a, top, None, cx, s, top_out=top_out)
    im = g9.place(fg, a, top, None, cx, s, top_out=top_out + extra)   # figure lowered by extra in a 720 square ...
    sq = g9.place(fg, a, top, None, cx, s, top_out=top_out)           # ... and the normal square for the bottom part
    out = Image.new('RGBA', (g9.OUT, g9.OUT + extra))
    out.paste(im.crop((0, 0, g9.OUT, extra)), (0, 0))                 # top band: what rises above the square
    out.paste(sq, (0, extra))
    return out


def cut(args):
    src, T, out_path = args
    if os.path.exists(out_path):
        return out_path
    fg, a = g9.key(rgb(src))
    im = place(fg, a, T['top'], T['cx'], T['s'], T['top_out'], T['extra'])
    # carry the figure's edge colours out under the transparent area: chroma subsampling in the video codec then
    # mixes skin into skin, not into black (no dark fringe); alpha is untouched
    arr = np.asarray(im, np.float32).copy()
    solid = arr[..., 3] > 0
    if solid.any():
        dist, (iy, ix) = nd.distance_transform_edt(~solid, return_indices=True)
        ext = arr[iy, ix, :3]
        # only a thin band: further out a flat colour, which costs the codec nothing
        arr[..., :3] = np.where((dist <= 6)[..., None], ext, 128)
    Image.fromarray(arr.astype(np.uint8), 'RGBA').save(out_path)
    return out_path


def encode(paths, enc, name, loop, extra):
    os.makedirs(enc, exist_ok=True)
    h = round(SIZE * (g9.OUT + extra) / g9.OUT)
    ims = [Image.open(p).resize((SIZE, h), Image.LANCZOS) for p in paths]
    tmp = os.path.join(os.path.dirname(enc.rstrip('/\\')) or '.', 'tmp_' + name); os.makedirs(tmp, exist_ok=True)
    for f in os.listdir(tmp):
        os.remove(os.path.join(tmp, f))
    for i, im in enumerate(ims):
        im.save(os.path.join(tmp, f'{i:03d}.png'))
    webm = os.path.join(enc, f'g9m-{name}.webm')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-framerate', '24', '-i', os.path.join(tmp, '%03d.png'), '-c:v', 'libvpx-vp9',
                    '-pix_fmt', 'yuva420p', '-b:v', '0', '-crf', '34', '-row-mt', '1', '-deadline', 'good', '-cpu-used', '2',
                    '-an', webm], check=True)
    # WebP: transparent pixels as transparent black again (the colour band is only for the video codec)
    fr = []
    for im in ims:
        im = im.resize((WEBP, round(WEBP * h / SIZE)), Image.LANCZOS)
        a = np.asarray(im).copy(); a[a[..., 3] == 0, :3] = 0; fr.append(Image.fromarray(a, 'RGBA'))
    webp = os.path.join(enc, f'g9m-{name}.webp')
    durs = [42 if i % 3 != 2 else 41 for i in range(len(fr))]   # 24 fps as whole milliseconds
    fr[0].save(webp, 'WEBP', save_all=True, append_images=fr[1:], duration=durs, loop=0 if loop else 1,
               quality=76, alpha_quality=80, method=6, minimize_size=True)
    print('  ', os.path.getsize(webm) // 1024, 'KB webm,', os.path.getsize(webp) // 1024, 'KB webp')


def main():
    arg = lambda k: sys.argv[sys.argv.index(k) + 1] if k in sys.argv else None
    videos = {sys.argv[i + 1]: sys.argv[i + 2] for i, v in enumerate(sys.argv) if v == '--video'}
    work = arg('--work')
    only = arg('--only').split(',') if arg('--only') else list(CLIPS)
    enc = arg('--encode')
    here = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    idle = np.asarray(Image.open(os.path.join(here, 'assets/chars/g9m-idle.webp')), np.float32)[..., 3] / 255
    itop, _, icx, ihw = g9.frame_box(idle)
    V = {}
    for vid, path in videos.items():
        if not any(CLIPS[n]['video'] == vid for n in only):
            continue
        frames = load_frames(path, os.path.join(work, 'src_' + vid))
        # one transform per video: its neutral frame 1 against the approved idle still
        _, a1 = g9.key(rgb(frames[1]))
        vtop, _, vcx, vhw = g9.frame_box(a1)
        s = ihw / vhw
        V[vid] = (frames, repeats(frames), {'top': vtop, 'cx': vcx - (icx - g9.OUT / 2) / s, 's': s, 'top_out': itop})
        print('video', vid, 'scale', round(s, 4), 'head top', vtop, 'cx', vcx)

    meta = {}
    with Pool(3) as pool:
        for name in only:
            c = CLIPS[name]
            frames, rep, T0 = V[c['video']]
            ranges = c['ranges']
            if c['end'] == 'loop':
                i, j = loop_span(frames, *ranges[0], c['loop'])
                ranges = [(i, j - 1)]
            src = [n for a, b in ranges for n in (range(a, b + 1) if a <= b else range(a, b - 1, -1)) if n not in rep]
            if c['end'] == 'auto':
                src = auto_out(frames, src)
            extra = c.get('tall', 0)
            T = dict(T0, extra=extra)
            cache = os.path.join(work, f"cut_{c['video']}{'_tall' if extra else ''}"); os.makedirs(cache, exist_ok=True)
            uniq = sorted(set(src))
            pool.map(cut, [(frames[n], T, os.path.join(cache, f'{n:03d}.png')) for n in uniq])
            paths = [os.path.join(cache, f'{n:03d}.png') for n in src]
            peak = min(range(len(src)), key=lambda i: abs(src[i] - c['peak']))
            meta[name] = (round(len(src) * 1000 / 24), round(peak * 1000 / 24))
            print(name, len(src), 'frames', meta[name][0], 'ms, peak', meta[name][1], 'ms')
            if enc:
                encode(paths, enc, name, c['end'] == 'loop', extra)
    print('META', meta)


if __name__ == '__main__':
    main()
