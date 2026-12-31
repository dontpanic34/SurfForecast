# Lancer depuis ce dossier : python3 fonds.py
# Effet des fonds seul : par secteur, la même houle du large (99 jours, MFWAM) × le coefficient SWAN (6 m) de chaque spot.
import json,subprocess,tempfile,math
src=open('../secteurs/decoupage/data.py').read().replace("R='../../../../'","R='../../../'").split("allp=")[0]
exec(src)  # app, L, pos, REG
REG={k:v for k,v in REG.items() if k!='Gironde'}
REG['Pays basque']=[('Tarnos · Boucau',0,['La Digue (Tarnos)','Tarnos','Boucau'])]+REG['Pays basque']
C=json.loads(subprocess.check_output(['git','show','origin/data:data/swan/aquitaine/coefficients.json']))
D,P,T=C['directions'],C['periodes'],C['tailles']
def km(a,b,c,d): return math.hypot((a-c)*110.574,(b-d)*111.32*math.cos(math.radians(a)))
def point(n):
    lat,lon=pos(n);p=min(C['points'],key=lambda p:km(lat,lon,p['lat'],p['lon']))
    return p,km(lat,lon,p['lat'],p['lon'])
def br(xs,x):
    x=max(xs[0],min(xs[-1],x))
    i=max(k for k in range(len(xs)-1) if xs[k]<=x)
    return i,(x-xs[i])/(xs[i+1]-xs[i])
def coef(p,d,t,h):
    (i,fi),(j,fj),(k,fk)=br(D,d),br(P,t),br(T,h)
    def at(s):
        a=p['c6'][str(float(T[s]))]
        v=lambda x:a[x][j]*(1-fj)+a[x][j+1]*fj
        return v(i)*(1-fi)+v(i+1)*fi
    return at(k)*(1-fk)+at(k+1)*fk
tmp=tempfile.mkdtemp()
def swell(secs):
    names=[n for s,_,l in secs for n in l if pos(n)]
    u='https://marine-api.open-meteo.com/v1/marine?latitude='+','.join(str(pos(n)[0]) for n in names)+'&longitude='+','.join(str(pos(n)[1]) for n in names)+'&hourly=wave_height,wave_direction,wave_period,wave_peak_period&models=meteofrance_wave&past_days=92&forecast_days=7&timezone=UTC'
    f=tmp+'/m.json';subprocess.run(['curl','-sS','-f','-m','90','-o',f,u],check=True)
    return dict(zip(names,[m['hourly'] for m in json.load(open(f))]))
def pct(v,q): v=sorted(v);return v[int(q*(len(v)-1))]
tot={}
for r,secs in REG.items():
    M=swell(secs)
    for s,_,l in secs:
        ns=[n for n in l if n in M]
        ref=max(ns,key=lambda n:sum(x or 0 for x in M[n]['wave_height']));h=M[ref]
        hours=[(H,d,(tp or t*1.2)) for H,d,t,tp in zip(h['wave_height'],h['wave_direction'],h['wave_period'],h['wave_peak_period']) if H and d is not None and t]
        V={};far=[]
        for n in ns:
            p,dist=point(n)
            if dist>1.5: far.append(f'{n} ({dist:.1f} km)');continue
            V[n]=[H*coef(p,d,t,H) for H,d,t in hours]
        for seuil in (0.2,0.3):
            g=[]
            for n in V:
                for q in g:
                    if all(pct([abs(a-b) for a,b in zip(V[n],V[m])],.9)<=seuil for m in q): q.append(n);break
                else:g.append([n])
            tot.setdefault((r,seuil),[0,0]);tot[(r,seuil)][0]+=len(V);tot[(r,seuil)][1]+=len(g)
            if seuil==0.2: main=g
            else: n3=len(g)
        mean=lambda n:sum(V[n])/len(V[n])
        print(f'{r} | {s} : {len(V)} -> {len(main)} (à 0,3 m : {n3}) ['+f'{len(hours)} h]')
        for q in main: print('     ',', '.join(f'{n} {mean(n):.2f}' for n in q))
        if far: print('      hors calcul :',far)
print(tot)
