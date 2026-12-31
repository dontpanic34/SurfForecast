# Lancer depuis ce dossier : python3 comparer.py  (tous les spots placés ; le vent est pris si le service répond)
import json,subprocess,re,os,tempfile
R='../../../'
src=open('../secteurs/decoupage/data.py').read()
src=src.replace("R='../../../../'","R='../../../'").split("allp=")[0]
exec(src)  # app, L, pos, REG (secteurs de la maquette)
REG['Hors secteur']=[('Entre Ondres et Anglet',0,['La Digue (Tarnos)','Tarnos','Boucau'])]
pris={n for v in REG.values() for _,_,l in v for n in l}|{'Carcans Plage','Saint-Girons Plage','Santosha','La Piste (VVF)','Hendaye Plage'}
for s in L.values():
    if s['region'] not in ('Gironde','Landes','Pays basque') and s['lat']:
        REG.setdefault('Autres',[])
        for e in REG['Autres']:
            if e[0]==s['region']: e[2].append(s['nom']);break
        else: REG['Autres'].append((s['region'],0,[s['nom']]))
allp=[(n,*pos(n)) for v in REG.values() for _,_,l in v for n in l if pos(n)]
tmp=tempfile.mkdtemp()
def get(url,q):
    out=[]
    for i in range(0,len(allp),50):
        p=allp[i:i+50];f=f'{tmp}/{i}.json'
        u=url+'?latitude='+','.join(str(x[1]) for x in p)+'&longitude='+','.join(str(x[2]) for x in p)+q+'&forecast_days=7&timezone=UTC'
        if subprocess.run(['curl','-sS','-f','-m','60','-o',f,u]).returncode: return None
        j=json.load(open(f));out+=j if isinstance(j,list) else [j]
    return {x[0]:m for x,m in zip(allp,out)}
M=get('https://marine-api.open-meteo.com/v1/marine','&hourly=wave_height,swell_wave_period&models=meteofrance_wave')
W=get('https://api.open-meteo.com/v1/forecast','&hourly=wind_speed_10m,wind_direction_10m')
def d(D,a,b,k): return max([abs(x-y) for x,y in zip(D[a]['hourly'][k],D[b]['hourly'][k]) if x is not None and y is not None] or [0])
def dirv(a,b):  # écart de direction, seulement quand le vent dépasse 8 km/h
    h,g=W[a]['hourly'],W[b]['hourly']
    return max([min(abs(x-y),360-abs(x-y)) for x,y,v in zip(h['wind_direction_10m'],g['wind_direction_10m'],h['wind_speed_10m']) if x is not None and y is not None and (v or 0)>8] or [0])
def same(a,b):
    s=d(M,a,b,'wave_height')<=.1 and d(M,a,b,'swell_wave_period')<=.5
    return s and (W is None or (d(W,a,b,'wind_speed_10m')<=3 and dirv(a,b)<=20))
print('VENT COMPARÉ' if W else 'VENT NON COMPARÉ','-',len(allp),'spots placés')
tot=0
for r,v in REG.items():
    for s,_,l in v:
        ns=[n for n in l if n in M];g=[]
        for n in ns:
            for q in g:
                if all(same(n,j) for j in q): q.append(n);break
            else:g.append([n])
        tot+=len(g)
        mx=max([d(M,a,b,'wave_height') for a in ns for b in ns] or [0])
        print(f'{r} | {s} : {len(ns)} -> {len(g)} (écart max {mx:.2f} m) :',' / '.join(', '.join(q) for q in g))
print('total',len(allp),'->',tot,'; cellules houle',len({(m['latitude'],m['longitude']) for m in M.values()}))
