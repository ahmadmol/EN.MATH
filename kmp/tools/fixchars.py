import glob, os
from PIL import Image
import snap
D = r"D:\ENMATH\EN.MATH\kmp\shared\src\commonMain\composeResources\drawable"
def bad():
    r = []
    for f in glob.glob(D + r"\char*_*.webp"):
        a = Image.open(f).convert('RGBA').getchannel('A').resize((60, 60))
        cov = sum(1 for p in a.getdata() if p > 128) / 3600
        if cov < 0.12: r.append(f)
    return r
for it in range(4):
    b = bad(); print('round', it, 'bad', len(b))
    if not b: break
    for f in b:
        n = os.path.basename(f)[:-5]; pre, k, m = n.split('_'); bust = pre == 'charb'
        tmp = os.path.join(os.environ['TEMP'], 'fix_' + n + '.png')
        snap.snap(tmp, 600, 600, f"EMA.char('{k}','{m}',{{size:600,anim:false{',crop:' + chr(39) + 'bust' + chr(39) if bust else ''}}})")
        Image.open(tmp).save(f, 'WEBP', quality=90, method=6)
