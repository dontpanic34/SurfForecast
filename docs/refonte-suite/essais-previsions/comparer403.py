# Lancer depuis ce dossier : git fetch origin claude/refonte && python3 comparer403.py > resultats-403.txt
# Les spots de France de l'appli, houle et vent sur 7 jours. Un point demandé une seule fois par position arrondie à 0,01°.
import json,re,subprocess,tempfile,time
db=subprocess.check_output(['git','show','origin/claude/refonte:shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt']).decode()
B={'Gironde':[(45.25,'Nord Médoc'),(45.05,'Hourtin · Carcans'),(44.92,'Lacanau'),(44.6,'Le Porge · Cap Ferret'),(0,'La Salie')],
'Landes':[(44.12,'Biscarrosse · Mimizan'),(43.88,'Contis · Saint-Girons'),(43.74,'Moliets · Vieux-Boucau'),(43.682,'Seignosse'),(43.62,'Hossegor · Capbreton'),(0,'Labenne · Ondres')],
'Pays Basque':[(43.5275,'Tarnos · Boucau'),(43.49,'Anglet'),(43.46,'Biarritz'),(43.432,'Bidart'),(43.418,'Guéthary'),(43.385,'Saint-Jean-de-Luz'),(0,'Hendaye')]}
S=[];fr=False
for blk in db.split('SurfSubRegionItem("')[1:]:
    r=blk.split('"')[0]
    if r=='Pays Basque Espagnol': break
    for n,a,o in re.findall(r'SurfSpotItem\("((?:[^"\\]|\\.)+)", *(-?[\d.]+), *(-?[\d.]+)',blk):
        a,o=float(a),float(o)
        S.append((r+(' | '+next(s for m,s in B[r] if a>m) if r in B else ''),n,(round(a,2),round(o,2))))
pts=sorted({s[2] for s in S});tmp=tempfile.mkdtemp()
def get(url,q):
    out={}
    for i in range(0,len(pts),100):
        p=pts[i:i+100];f=f'{tmp}/{i}.json'
        u=url+'?latitude='+','.join(str(x[0]) for x in p)+'&longitude='+','.join(str(x[1]) for x in p)+q+'&forecast_days=7&timezone=UTC'
        if subprocess.run(['curl','-sS','-f','-m','90','-o',f,u]).returncode: return None
        j=json.load(open(f));out.update(zip(p,[m['hourly'] for m in (j if isinstance(j,list) else [j])]));time.sleep(12)
    return out
M=get('https://marine-api.open-meteo.com/v1/marine','&hourly=wave_height,swell_wave_period&models=meteofrance_wave')
W=get('https://api.open-meteo.com/v1/forecast','&hourly=wind_speed_10m,wind_direction_10m')
def d(D,a,b,k): return max([abs(x-y) for x,y in zip(D[a][k],D[b][k]) if x is not None and y is not None] or [0])
def same(a,b):
    if d(M,a,b,'wave_height')>.1 or d(M,a,b,'swell_wave_period')>.5: return False
    if W is None: return True
    dv=max([min(abs(x-y),360-abs(x-y)) for x,y,v in zip(W[a]['wind_direction_10m'],W[b]['wind_direction_10m'],W[a]['wind_speed_10m']) if x is not None and y is not None and (v or 0)>8] or [0])
    return d(W,a,b,'wind_speed_10m')<=3 and dv<=20
vide={p for p in pts if all(v is None for v in M[p]['wave_height'])}
print('PROVISOIRE,','houle et vent' if W else 'HOULE SEULE (vent non obtenu)',':',len(S),'spots,',len(pts),'positions')
tot=0;sec={}
for s,n,p in S: sec.setdefault(s,[]).append((n,p))
for s,l in sec.items():
    g=[]
    for n,p in l:
        if p in vide: continue
        for q in g:
            if all(same(p,j) for _,j in q): q.append((n,p));break
        else:g.append([(n,p)])
    tot+=len(g);x=[n for n,p in l if p in vide]
    print(f'\n{s} : {len(l)-len(x)} spots -> {len(g)}'+(f' (sans houle du modèle : {", ".join(x)})' if x else ''))
    for q in g:
        if len(q)>1: print('  pareils :',', '.join(n for n,_ in q))
print('\nTotal :',len(S),'->',tot,'; sans houle :',sum(p in vide for _,_,p in S))
