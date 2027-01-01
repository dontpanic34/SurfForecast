from marc_f import *
import os
t0=time.time(); J=[]; tt={}
for d,p in((A,P),(M,Q)):
    a,N,t=times(d); tt[d[:12]]=t
    w=410 if d==A else 720
    J+=[(d,c,n,x,min(x+w,N)) for c,n in p.items() for x in range(a,N,w)]
json.dump(tt,open('arch/mt.json','w'))
def one(j):
    d,c,n,a,b=j; f=f'arch/mm_{c}_{a}.json'
    if os.path.exists(f) or time.time()-t0>95: return
    x=get(T+d+'.ascii?'+','.join(f"{v}[{a}:1:{b-1}][{n}]" for v in('hs','t02','fp')))
    json.dump({v:num(x,v) for v in('hs','t02','fp')},open(f,'w'))
with cf.ThreadPoolExecutor(5) as p:
    for f in [p.submit(one,j) for j in J]:
        try: f.result()
        except Exception as e: print('!',str(e)[:80])
import glob; print(len(glob.glob('arch/mm_*')),'/',len(J),round(time.time()-t0))
