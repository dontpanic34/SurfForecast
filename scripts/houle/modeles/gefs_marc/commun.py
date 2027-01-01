import json,glob,gzip,subprocess,numpy as np,itertools,datetime as D
import sys
R='/home/user/SurfForecast'
G={}; 
for s in range(4):
    x=json.load(open(f'arch/g{s}.json')); G.update(x['d']); codes=x['codes']
om=json.load(open('arch/om.json'))
# mesures : archive officielle (Hm0, Tp, T02) en octobre ; direct (H1/3 x 1,065) pour la suite
Y={c:{} for c in codes}; TP={c:{} for c in codes}; T2={c:{} for c in codes}; TH={c:{} for c in codes}; off=0
for f in glob.glob('arch/b_*.json'):
    c=f[7:-5]
    for t,v in json.load(open(f)).items():
        Y[c][t]=v['h']; off+=1
        if 'tp' in v: TP[c][t]=v['tp']
        if 't02' in v: T2[c][t]=v['t02']
        if 'th' in v: TH[c][t]=v['th']
g=lambda *a:subprocess.check_output(['git','-C',R,*a])
for f in g('ls-tree','-r','--name-only','origin/data','data/runs').decode().split():
    for c,v in json.loads(gzip.decompress(g('show','origin/data:'+f)))['buoys'].items():
        for t,x in v.items():
            if t[14:16]=='00' and c in Y and x.get('hs') and t[:13] not in Y[c]: Y[c][t[:13]]=float(x['hs'])*1.065
            if t[14:16]=='00' and c in Y and x.get('th') and t[:13] not in TH[c]: TH[c][t[:13]]=float(x['th'])
T=[(D.datetime(2026,10,13)+D.timedelta(hours=3*k)).isoformat()[:13] for k in range(80*8)]
def arr(f): return np.array([[f(c,t) for t in T] for c in codes],float)
nn=lambda x:np.nan if x is None else x
y=arr(lambda c,t:Y[c].get(t,np.nan)); tp=arr(lambda c,t:TP[c].get(t,np.nan)); t2=arr(lambda c,t:T2[c].get(t,np.nan)); th=arr(lambda c,t:TH[c].get(t,np.nan))
N=range(6)
# MF-WAM paraît un jour plus tard chez Open-Meteo : sa case J+N est lue dans l'archive à N+1 (même règle que scripts/notes)
for c,x in json.load(open('arch/om6.json')).items(): om['MF-WAM'][c].update(x)
for c in om['MF-WAM']:
    x=om['MF-WAM'][c]
    om['MF-WAM'][c]={v+(f'_previous_day{n}' if n else ''):x[v+f'_previous_day{n+1}'] for v in('wave_height','wave_period') for n in range(6)}
H={m:[arr(lambda c,t:nn(om[m][c]['wave_height'+(f'_previous_day{n}' if n else '')].get(t))) for n in N] for m in om}
P={m:[arr(lambda c,t:nn(om[m][c]['wave_period'+(f'_previous_day{n}' if n else '')].get(t))) for n in N] for m in om}
ci={c:i for i,c in enumerate(codes)}
ge=lambda k:[arr(lambda c,t:G.get(f'{t}:00|{n}',{}).get(k,[np.nan]*99)[ci[c]]) for n in N]
H['GEFS'],P['GEFS'],SP=ge('meanHTSGW'),ge('meanPERPW'),ge('spreadHTSGW')
tt=json.load(open('arch/mt.json')); AT,ME=list(tt.values())
def M(v,f):
    q={c:{} for c in codes}
    for fn in glob.glob('arch/mm_*.json'):
        _,c,a=fn[:-5].split('/')[-1].split('_'); tl,b=(AT,164292) if len(json.load(open(fn))['hs'])!=720 else (ME,45232)
        for i,x in enumerate(json.load(open(fn))[v]):
            if x>0: q[c][tl[int(a)-b+i][:13]]=f(x)
    return arr(lambda c,t:q[c].get(t,np.nan))
marc=dict(h=M('hs',lambda x:x*.002),t2=M('t02',lambda x:x*.01),tp=M('fp',lambda x:1000/x))
