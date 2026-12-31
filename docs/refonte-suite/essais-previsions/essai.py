# Lancer depuis ce dossier : python3 essai.py
import re,json,urllib.request
# spots.json (hors dépôt) : voir ../secteurs/maquette.js
SPOTS=json.load(open('spots.json'))
spots=[]
def add(sec,l): spots.extend((sec,n,a,o) for n,a,o in l)
for var,secs in [('G',[('Nord Médoc',7),('Hourtin-Carcans',3),('Lacanau',4),('Porge-Ferret',7),('La Salie',3)]),('L',[('Biscarrosse-Mimizan',6),('Contis-St-Girons',4),('Moliets-V.Boucau',5),('Seignosse',5),('Hossegor-Capbreton',10),('Labenne-Ondres',2)]),('B',[('Anglet',12),('Biarritz',5),('Bidart',4),('Guéthary',3),('St-Jean-de-Luz',4),('Hendaye',2)])]:
    i=0
    for s,c in secs: add(s,SPOTS[var][i:i+c]); i+=c
db=open('../../../shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt').read()
for sub in ['Vendée','Bretagne']:
    blk=db.split('SurfSubRegionItem("%s"'%sub)[1].split('SurfSubRegionItem(')[0]
    add(sub,[(n,float(a),float(o)) for n,a,o in re.findall(r'SurfSpotItem\("([^"]+)", *([\d.]+), *(-[\d.]+)',blk)])
import time
import os,subprocess
def get(base,q):
    out=[];tag='m' if 'marine' in base else 'w'
    for i in range(0,len(spots),20):
        p=spots[i:i+20];f=f"{tag}{i}.json"
        u=base+"?latitude="+",".join(str(x[2]) for x in p)+"&longitude="+",".join(str(x[3]) for x in p)+q+"&forecast_days=7&timezone=UTC"
        for t in range(6):
            if os.path.exists(f): break
            r=subprocess.run(["curl","-sS","-f","-m","60","-o",f,u],capture_output=True)
            if r.returncode: time.sleep(15*(t+1))
        out+=json.load(open(f))
    return out
M=get("https://marine-api.open-meteo.com/v1/marine","&hourly=wave_height,swell_wave_height,swell_wave_period,wave_direction&models=meteofrance_wave")
try: W=get("https://api.open-meteo.com/v1/forecast","&hourly=wind_speed_10m,wind_direction_10m")
except FileNotFoundError: W=None
json.dump([spots,M,W],open('raw.json','w'))
def diff(i,j,D,k):
    return max([abs(a-b) for a,b in zip(D[i]['hourly'][k],D[j]['hourly'][k]) if a is not None and b is not None] or [0])
def same(i,j): return diff(i,j,M,'wave_height')<=0.1 and diff(i,j,M,'swell_wave_period')<=0.5 and (W is None or diff(i,j,W,"wind_speed_10m")<=3)
groups={}
for i,s in enumerate(spots):
    g=groups.setdefault(s[0],[])
    for c in g:
        if all(same(i,j) for j in c): c.append(i);break
    else:g.append([i])
tot=0
for k,g in groups.items():
    n=sum(map(len,g));tot+=len(g)
    mx=max(diff(a[0],b[0],M,'wave_height') for a in g for b in g)
    print(f"{k}: {n} spots -> {len(g)} (écart max {mx:.2f} m)"," | ".join(", ".join(spots[i][1] for i in c) for c in g))
print(len(spots),tot,"nulls",sum(all(v is None for v in m['hourly']['wave_height']) for m in M))
print("cellules houle",len({(m['latitude'],m['longitude']) for m in M}))
