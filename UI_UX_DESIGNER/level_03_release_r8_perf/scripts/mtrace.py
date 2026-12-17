import re, collections, sys
def pct(a,p):
    a=sorted(a); k=(len(a)-1)*p/100; f=int(k); c=min(f+1,len(a)-1); return a[f]+(a[c]-a[f])*(k-f)
for lab in ['base','new','C']:
    stacks=collections.defaultdict(list); out=[]
    for line in open(f'R/{lab}/trace.txt',encoding='utf-8',errors='ignore'):
        m=re.search(r'^\s*(.+?)-(\d+)\s+\(.*?\)\s+\[\d+\].*?\s([\d.]+): tracing_mark_write: ([BE])\|(\d+)(?:\|(.*))?$',line)
        if not m or not m.group(1).endswith('enmath.l3'): continue      # the app's main thread (comm = package tail)
        tid=int(m.group(2)); ts=float(m.group(3)); e=m.group(4); n=(m.group(6) or '').strip()
        if e=='B': stacks[tid].append((n,ts,len(stacks[tid])))
        elif stacks[tid]: n0,t0,d=stacks[tid].pop(); out.append((t0,ts,d,n0))
    fr=[o for o in out if o[3].startswith('Choreographer#doFrame')]
    ms=[(o[1]-o[0])*1000 for o in fr]
    print(lab,'main-thread doFrame n',len(ms),'p50 %.1f p95 %.1f p99 %.1f max %.1f ms; >16.7ms: %d; >33ms: %d'%(pct(ms,50),pct(ms,95),pct(ms,99),max(ms),sum(x>16.7 for x in ms),sum(x>33 for x in ms)))
    for name in ['decodeBitmap','Recomposer:recompose','traversal']:
        v=[(o[1]-o[0])*1000 for o in out if o[3]==name]
        if v: print('   %-22s n %d p50 %.1f p95 %.1f max %.1f sum %.0f ms'%(name,len(v),pct(v,50),pct(v,95),max(v),sum(v)))
    for L in sorted(fr,key=lambda o:o[0]-o[1])[:2]:
        print('   longest frame %.1f ms:'%((L[1]-L[0])*1000))
        for k in sorted([o for o in out if o[0]>=L[0] and o[1]<=L[1] and o is not L and (o[1]-o[0])*1000>2],key=lambda o:o[0])[:12]:
            print('     ','  '*(k[2]-L[2]),round((k[1]-k[0])*1000,1),k[3][:60])
