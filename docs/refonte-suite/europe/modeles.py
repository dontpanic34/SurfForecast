# Télécharge les prévisions de la maquette (Open-Meteo) pour chaque modèle et écrit modeles.json.
# Vagues : hauteur totale (houle et mer du vent), direction, période moyenne. Vent : vitesse, direction.
# Grilles : 2° autour de l'Europe, 4° sur l'Atlantique, toutes les 3 h ; spots toutes les heures.
# Semaine figée : changer DEBUT. Environ 6 000 points : une fois par jour au plus (quota). Reprend où il s'est arrêté (cache/).
import json,re,subprocess,time,datetime,os
DEBUT='2026-12-31'
FIN=str(datetime.date.fromisoformat(DEBUT)+datetime.timedelta(6))
VAGUES={'ECMWF':'ecmwf_wam025','MF-WAM':'meteofrance_wave','GFS':'ncep_gfswave025'}
VENT={'ECMWF':'ecmwf_ifs025','GFS':'gfs_seamless','ICON':'icon_seamless'}
GR={'eu':(list(range(24,61,2)),list(range(-30,9,2)),2),'atl':(list(range(-36,73,4)),list(range(-88,17,4)),4)}
SPOTS=[(n,float(a),float(b)) for n,a,b in re.findall(r'\["([^"]+)",(-?[\d.]+),(-?[\d.]+),\d+,[12],"',open('proto.html').read())]
REEF={'Peniche':1.16,'Ericeira':1.25,'Taghazout':1.25,'Capbreton':1.16,'Anglet':1.16}
cal=1.6/(0.39*9.81**.2*(14*1.3*1.3)**.4)
surf=lambda n,a,b:None if a is None else round(0.39*9.81**.2*(max(b or 8,3)*a*a)**.4*cal*REEF.get(n,1),1)
os.makedirs('cache',exist_ok=True)
def get(nom,hote,pts,var,modele):
    f='cache/%s.json'%nom
    if os.path.exists(f): return json.load(open(f))
    R=[]
    for i in range(0,len(pts),100):
        c=pts[i:i+100]
        u='https://%s?latitude=%s&longitude=%s&hourly=%s&start_date=%s&end_date=%s&timezone=Europe%%2FParis&models=%s'%(hote,','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c),var,DEBUT,FIN,modele)
        if 'marine' in hote: u+='&cell_selection=sea'
        for k in range(75):
            p=subprocess.run(['curl','-s','-m','90',u],capture_output=True)
            try: r=json.loads(p.stdout)
            except ValueError: r={'reason':'pas de reponse'}
            if 'hourly' in r: r=[r]   # un seul point demandé
            if isinstance(r,list): break
            print(nom,r.get('reason'),flush=True)
            if 'No data' in str(r.get('reason')): raise SystemExit('pas de données')
            time.sleep(65)
        else: raise SystemExit('echec')
        R+=[[d['latitude'],d['longitude'],[d['hourly'][v] for v in var.split(',')]] for d in r]; time.sleep(13)
    json.dump(R,open(f,'w')); print(nom,len(R),flush=True); return R
M='marine-api.open-meteo.com/v1/marine'; F='api.open-meteo.com/v1/forecast'
VV='wave_height,wave_direction,wave_period'; WW='wind_speed_10m,wind_direction_10m'
ar=lambda l,k=1:[None if v is None else round(v*k) for v in l]
# GFS donne 0 m tout le temps sur ses cases de terre, même au bord : ce n'est pas une prévision
plat=lambda h:not any(h)
def spots_vagues(m,api):
    R=get('vagues_%s_spots%d'%(m,len(SPOTS)),M,[(s[1],s[2]) for s in SPOTS],VV,api)
    for n,(dla,dlo) in enumerate([(0,-.25),(.25,0),(.25,-.25),(0,-.5)]):   # case de mer voisine, vers le large
        v=[i for i,r in enumerate(R) if plat(r[2][0])]
        if not v: break
        for i,r in zip(v,get('vagues_%s_spots%d_large%d'%(m,len(SPOTS),n),M,[(SPOTS[i][1]+dla,SPOTS[i][2]+dlo) for i in v],VV,api)): R[i]=r
    return R
mer={}; out={'debut':DEBUT,'grilles':{},'vagues':{},'vent':{},'spots':{'vagues':{},'vent':{}}}
for m,api in VAGUES.items():
    out['vagues'][m]={}
    for g,(la,lo,pas) in GR.items():
        tous=[(a,o) for a in la for o in lo]; idx=mer.get(g,range(len(tous))); pts=[tous[i] for i in idx]
        R=get('vagues_%s_%s'%(m,g),M,pts,VV,api)
        ok=[abs(r[0]-p[0])<=pas/2 and abs(r[1]-p[1])<=pas/2 and r[2][0][0] is not None for r,p in zip(R,pts)]
        if g not in mer:
            mer[g]=[i for i,o in zip(idx,ok) if o]; R=[r for r,o in zip(R,ok) if o]; ok=[True]*len(R)
            out['grilles'][g]={'lats':la,'lons':lo,'pas':pas,'mer':mer[g]}
        ref=out['vagues']['ECMWF'].get(g) if m!='ECMWF' else None
        if ref: ok=[o and not(plat(r[2][0]) and a and any(a[0])) for r,o,a in zip(R,ok,ref)]
        out['vagues'][m][g]=[[ar(r[2][0][::3],10),ar(r[2][1][::3]),ar(r[2][2][::3])] if o else None for r,o in zip(R,ok)]
    R=spots_vagues(m,api)
    out['spots']['vagues'][m]={s[0]:[[surf(s[0],a,b) for a,b in zip(r[2][0],r[2][2])],ar(r[2][2])] for s,r in zip(SPOTS,R)}
for m,api in VENT.items():
    out['vent'][m]={}
    for g,(la,lo,pas) in GR.items():
        tous=[(a,o) for a in la for o in lo]
        R=get('vent_%s_%s'%(m,g),F,[tous[i] for i in mer[g]],WW,api)
        out['vent'][m][g]=[[ar(r[2][0][::3]),ar(r[2][1][::3])] for r in R]
    R=get('vent_%s_spots%d'%(m,len(SPOTS)),F,[(s[1],s[2]) for s in SPOTS],WW,api)
    out['spots']['vent'][m]={s[0]:[ar(r[2][0]),ar(r[2][1])] for s,r in zip(SPOTS,R)}
json.dump(out,open('modeles.json','w'),separators=(',',':'))
print({g:len(v) for g,v in mer.items()},os.path.getsize('modeles.json'))
for k in ('vagues','vent'):
    for m in out[k]: print(k,m,[sum(x is None or x[0][20] is None for x in out[k][m][g]) for g in GR],{n:out['spots'][k][m][n][0][34] for n in ('Lacanau','La Torche','Peniche')})
