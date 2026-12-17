"""Side-by-side visual QA: reference (prototype, left) | app render (right), half scale, into kmp/build/cmp/.
Usage: python tools/compare.py [substring ...]   (matches render file names; no args = all renders)"""
import sys, os, glob
from PIL import Image
K = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
R, F, C = os.path.join(K, 'build', 'renders'), os.path.join(K, 'build', 'ref'), os.path.join(K, 'build', 'cmp')
os.makedirs(C, exist_ok=True)
subs = sys.argv[1:]
n = 0
for f in sorted(glob.glob(os.path.join(R, '*.png'))):
    name = os.path.basename(f)
    if subs and not any(s in name for s in subs): continue
    a = Image.open(f).convert('RGB')
    rf = os.path.join(F, name)
    b = Image.open(rf).convert('RGB') if os.path.exists(rf) else Image.new('RGB', a.size, (200, 60, 60))
    w, h = 393, 852
    W = Image.new('RGB', (w * 2 + 12, h), (120, 120, 120))
    W.paste(b.resize((w, h), Image.LANCZOS), (0, 0)); W.paste(a.resize((w, h), Image.LANCZOS), (w + 12, 0))
    out = os.path.join(C, name); W.save(out); n += 1
    print(out)
print(n, 'comparisons (left = site, right = app)')
