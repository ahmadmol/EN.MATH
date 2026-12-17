"""Reference screenshots of every prototype screen (headless Edge, file://, static motion). Usage: capture.py [ids...]"""
import json, subprocess, sys, os, concurrent.futures as cf
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
APP = "file:///D:/ENMATH/EN.MATH/kmp/tools/frame.html"
OUT = r"D:\ENMATH\EN.MATH\kmp\build\ref"
os.makedirs(OUT, exist_ok=True)
o = json.load(open(os.path.join(os.path.dirname(__file__), 'export.json'), encoding='utf-8'))
only = set(sys.argv[1:])
jobs = []
for s in o['screens']:
    if only and s['id'] not in only: continue
    for st in s['stages']:
        for theme in (['light', 'dark'] if os.environ.get('DARK') else ['light']):
            name = f"{s['id']}__{st}" + ('' if theme == 'light' else '__dark') + '.png'
            path = os.path.join(OUT, name)
            if os.path.exists(path) and not only: continue
            url = f"{APP}?screen={s['id']}&stage={st}&theme={theme}&lang=ar&static"
            jobs.append((path, url))
def run(j):
    path, url = j
    import threading; prof = os.path.join(os.environ.get('TEMP', '.'), 'l3edge', str(threading.get_ident()))
    subprocess.run([EDGE, '--headless=new', '--disable-gpu', '--hide-scrollbars', '--allow-file-access-from-files', f'--user-data-dir={prof}',
                    '--force-device-scale-factor=2', '--window-size=520,852', '--virtual-time-budget=2500', f'--screenshot={path}', url],
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=60)
    try:
        from PIL import Image
        im = Image.open(path); im.crop((0, 0, 786, 1704)).save(path)
    except Exception as e: print('fail', path, e)
    return path
with cf.ThreadPoolExecutor(3) as ex:
    for i, p in enumerate(ex.map(run, jobs)): pass
print('captured', len(jobs))
