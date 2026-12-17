"""Rasterize prototype art. snap.py ills  |  snap.py one <out.png> <w> <h> <js-expr> [stage]"""
import json, subprocess, sys, os, urllib.parse, concurrent.futures as cf
from PIL import Image
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
PAGE = "file:///D:/ENMATH/EN.MATH/kmp/tools/snap.html"
def snap(out, w, h, expr, stage='g9', scale=1):
    q = urllib.parse.urlencode({'e': expr, 'w': w, 'h': h, 'stage': stage})
    import threading; prof = os.path.join(os.environ.get('TEMP', '.'), 'l3snap', str(threading.get_ident()))
    subprocess.run([EDGE, '--headless=new', '--disable-gpu', '--hide-scrollbars', '--allow-file-access-from-files', f'--user-data-dir={prof}',
                    '--default-background-color=00000000', f'--force-device-scale-factor={scale}', f'--window-size={max(int(w), 520)},{max(int(h), 200)}',
                    '--virtual-time-budget=4000', f'--screenshot={out}', f'{PAGE}?{q}'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=60)
    im = Image.open(out).convert('RGBA'); im = im.crop((0, 0, int(int(w) * scale), int(int(h) * scale))); im.save(out)
if __name__ == '__main__':
    if sys.argv[1] == 'chars': pass
    elif sys.argv[1] == 'ills':
        o = json.load(open(os.path.join(os.path.dirname(__file__), 'export.json'), encoding='utf-8'))
        out = r"D:\ENMATH\EN.MATH\kmp\shared\src\commonMain\composeResources\drawable"
        names = list(o['ills'])
        def one(n):
            tmp = os.path.join(os.environ['TEMP'], f'ill_{n}.png')
            snap(tmp, 480, 480, f"EMA.ill('{n}',{{size:480,anim:false}})")
            Image.open(tmp).save(os.path.join(out, 'ill_' + n.replace('-', '_').lower() + '.webp'), 'WEBP', quality=92, method=6)
            return n
        with cf.ThreadPoolExecutor(3) as ex: done = list(ex.map(one, names))
        print('ills', len(done))
    else:
        _, _, out, w, h, expr, *rest = sys.argv
        snap(out, w, h, expr, rest[0] if rest else 'g9', float(rest[1]) if len(rest) > 1 else 1)

def chars():
    """Character composites (3D render + vector effects), full and bust crop, exactly as EMA.char draws them."""
    out = r"D:\ENMATH\EN.MATH\kmp\shared\src\commonMain\composeResources\drawable"
    moods = ['idle', 'welcome', 'think', 'correct', 'wrong', 'cheer', 'celebrate', 'study', 'focus', 'retry', 'rest', 'success', 'achieve']
    jobs = [(k, m, b) for k in ['g9f', 'g9m', 'bacm', 'bacf'] for m in moods for b in (0, 1)]
    def one(j):
        k, m, b = j
        tmp = os.path.join(os.environ['TEMP'], f'ch_{k}_{m}_{b}.png')
        snap(tmp, 600, 600, f"EMA.char('{k}','{m}',{{size:600,anim:false{',crop:' + chr(39) + 'bust' + chr(39) if b else ''}}})")
        Image.open(tmp).save(os.path.join(out, f"char{'b' if b else ''}_{k}_{m}.webp"), 'WEBP', quality=90, method=6)
    with cf.ThreadPoolExecutor(3) as ex: list(ex.map(one, jobs))
    print('chars', len(jobs))
if __name__ == '__main__' and sys.argv[1] == 'chars': chars()
