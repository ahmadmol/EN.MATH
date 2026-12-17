"""Time from the app's first frame on screen (coming back from the background) to the first visible motion of the
character. Frames at 60 fps from the recording; the figure region of the profile screen."""
import glob, os, subprocess, sys, numpy as np
from PIL import Image
X0, Y0, X1, Y1 = 150, 130, 390, 520          # the character on the profile screen (540 x 1200 recording)
for lab in sys.argv[1:]:
    res = []
    for v in sorted(glob.glob(f'R/{lab}/rt/back_*.mp4')):
        d = v[:-4]; os.makedirs(d, exist_ok=True)
        subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', v, '-vf', 'fps=60', f'{d}/%04d.png'])
        fs = sorted(glob.glob(f'{d}/*.png'))
        full = [np.asarray(Image.open(f).convert('L'), int) for f in fs]
        # the app appears: the big change of the whole screen (launcher -> app)
        jumps = [np.abs(full[i] - full[i - 1]).mean() for i in range(1, len(full))]
        app = None
        for i in range(1, len(full)):
            if np.abs(full[i][Y0:Y1, X0:X1] - full[i - 1][Y0:Y1, X0:X1]).mean() > 8 and jumps[i - 1] > 3: app = i
        # app = the last big transition frame (window animation end); then wait for the screen to settle
        a = max(i for i in range(1, len(full)) if jumps[i - 1] > 3) if any(j > 3 for j in jumps) else 0
        mot = None
        for i in range(a + 2, len(full)):
            dd = np.abs(full[i][Y0:Y1, X0:X1] - full[i - 1][Y0:Y1, X0:X1])
            if (dd > 12).sum() > 150: mot = i; break
        res.append((a, mot))
        ms = None if mot is None else round((mot - a) * 1000 / 60)
        print(lab, os.path.basename(v), 'app settled at frame', a, 'first motion at', mot, '->', ms, 'ms')
