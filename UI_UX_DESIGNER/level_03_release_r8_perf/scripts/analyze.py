import re, statistics as st, sys, os, collections
R = 'R'
labs = ['base', 'new', 'C']

def startup(l):
    d = collections.defaultdict(list)
    for line in open(f'{R}/{l}/startup.txt'):
        m = re.match(r'(\w+) LaunchState: (\w+) TotalTime: (\d+)', line.strip())
        if m: d[m.group(1)].append((m.group(2), int(m.group(3))))
    return d

def pct(a, p):
    a = sorted(a); k = (len(a) - 1) * p / 100; f = int(k); c = min(f + 1, len(a) - 1)
    return a[f] + (a[c] - a[f]) * (k - f)

def gfx(l, n):
    t = open(f'{R}/{l}/{n}.gfx', encoding='utf-8', errors='ignore').read()
    g = lambda r: (re.search(r, t) or [None, None])[1]
    return dict(frames=g(r'Total frames rendered: (\d+)'), jank=g(r'Janky frames: \d+ \(([\d.]+)%\)'),
                p50=g(r'\n50th percentile: (\d+)ms'), p90=g(r'\n90th percentile: (\d+)ms'), p95=g(r'\n95th percentile: (\d+)ms'), p99=g(r'\n99th percentile: (\d+)ms'),
                g50=g(r'50th gpu percentile: (\d+)ms'), g90=g(r'90th gpu percentile: (\d+)ms'), g95=g(r'95th gpu percentile: (\d+)ms'), g99=g(r'99th gpu percentile: (\d+)ms'),
                slowui=g(r'Number Slow UI thread: (\d+)'), deadline=g(r'Number Frame deadline missed: (\d+)'))

def threads(f):
    d = {}
    for line in open(f, encoding='utf-8', errors='ignore'):
        m = re.match(r'(\d+) \((.*?)\) \S+ (.*)', line.strip())
        if not m: continue
        rest = m.group(3).split(); d[int(m.group(1))] = (m.group(2), int(rest[11]) + int(rest[12]))
    return d

def cpu(l, n):
    a, b = threads(f'{R}/{l}/{n}.t0'), threads(f'{R}/{l}/{n}.t1')
    t0, t1 = map(float, open(f'{R}/{l}/{n}.wall').read().split()); wall = t1 - t0
    pid = min(b)  # main thread tid == pid (smallest)
    grp = collections.Counter()
    for tid, (name, tk) in b.items():
        dt = tk - (a.get(tid, (name, 0))[1])
        key = 'main' if tid == pid else 'RenderThread' if name.startswith('RenderThread') else 'AnimatedImage' if name.startswith('AnimatedImage') else 'Dispatchers' if name.startswith('DefaultDispatch') else 'other'
        grp[key] += dt
    tot = sum(grp.values())
    return {k: round(v / wall, 1) for k, v in grp.items()} | {'total': round(tot / wall, 1)}   # ticks are 1/100 s -> % of one core

def mem(f):
    t = open(f, encoding='utf-8', errors='ignore').read()
    g = lambda r: (re.search(r, t) or [None, None])[1]
    return dict(pss=g(r'TOTAL PSS:\s+(\d+)'), native=g(r'Native Heap:\s+(\d+)'), java=g(r'Java Heap:\s+(\d+)'), graphics=g(r'\n\s+Graphics:\s+(\d+)'),
                acts=g(r'Activities:\s+(\d+)'), views=g(r'Views:\s+(\d+)'))

def trace(l):
    st_ = collections.defaultdict(list); dur = collections.defaultdict(list)
    main = None
    for line in open(f'{R}/{l}/trace.txt', encoding='utf-8', errors='ignore'):
        m = re.search(r'-(\d+)\s+\(.*?\)\s+\[\d+\].*?\s([\d.]+): tracing_mark_write: ([BE])\|(\d+)(?:\|(.*))?$', line)
        if not m: continue
        tid, ts, ev, pid, name = int(m.group(1)), float(m.group(2)), m.group(3), int(m.group(4)), (m.group(5) or '').strip()
        if tid != pid: continue  # main thread only
        if ev == 'B': st_[tid].append((name, ts))
        elif st_[tid]:
            n, t0 = st_[tid].pop(); dur[re.sub(r'\s*\d+$', '', n)].append((ts - t0) * 1000)
    out = {}
    for k in ['Choreographer#doFrame', 'decodeBitmap', 'Recomposer:recompose', 'traversal', 'Record View#draw()']:
        v = dur.get(k, [])
        if v: out[k] = dict(n=len(v), p50=round(pct(v, 50), 2), p95=round(pct(v, 95), 2), p99=round(pct(v, 99), 2), max=round(max(v), 1), sum=round(sum(v), 1))
    return out

print('STARTUP (ms, 10 runs each): median / p90 / min-max')
for l in labs:
    for k, v in startup(l).items():
        ms = [x[1] for x in v]; states = set(x[0] for x in v)
        print(f'  {l:5} {k:5} {states} median {st.median(ms):.0f}  p90 {pct(ms, 90):.0f}  [{min(ms)}-{max(ms)}]')
for n in ['s1_single', 's1b_single', 's2_two', 's3_states', 's3b_states', 's4_nav']:
    print('\n' + n)
    for l in labs:
        print(f'  {l:5} gfx {gfx(l, n)}')
        print(f'  {l:5} cpu% {cpu(l, n)}')
        print(f'  {l:5} mem {mem(f"{R}/{l}/{n}.mem")}')
print('\nLEAK TREND (after 10, 20, 30 more nav loops; then 10 s in background)')
for l in labs:
    for k in ['1', '2', '3', 'bg']:
        print(f'  {l:5} {k:3} {mem(f"{R}/{l}/leak_{k}.mem")}')
print('\nMAIN THREAD (atrace, 12 state changes on the profile)')
for l in labs:
    for k, v in trace(l).items(): print(f'  {l:5} {k:24} {v}')
