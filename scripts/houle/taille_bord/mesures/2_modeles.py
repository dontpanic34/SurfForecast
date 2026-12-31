import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import json,urllib.request,os,sys,time
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots");os.chdir(DEPOT)
from commun import spots,BOUEES
S=os.environ["TRAVAIL"]
P=[(s["nom"],s["lat"],s["lon"]) for s in spots()]+[("B"+k,v[0],v[1]) for k,v in BOUEES.items()]+[("LARGE",44.0,-2.6)]
V=["wave_height","swell_wave_height","wave_direction","wave_period"]
H=",".join(v+(f"_previous_day{n}" if n else "") for v in V for n in range(0,7))
from concurrent.futures import ThreadPoolExecutor
def une(a):
    nom,api,i=a; q=P[i:i+40]
    u="https://marine-api.open-meteo.com/v1/marine?latitude="+",".join(f"{p[1]:.5f}" for p in q)+"&longitude="+",".join(f"{p[2]:.5f}" for p in q)+f"&hourly={H}&models={api}&start_date=2026-12-10&end_date=2026-12-31&timezone=GMT"
    for k in range(6):
        try: r=json.load(urllib.request.urlopen(u,timeout=90)); return r if isinstance(r,list) else [r]
        except Exception as e: print(nom,i,e,getattr(e,'read',lambda:b'')()[:200],flush=True); time.sleep(15)
    raise SystemExit("échec")
out={}
for nom,api in {"MF":"meteofrance_wave","EC":"ecmwf_wam","GFS":"ncep_gfswave016"}.items():
    with ThreadPoolExecutor(3) as ex: R=sum(ex.map(une,[(nom,api,i) for i in range(0,len(P),40)]),[])
    out[nom]=[dict(lat=r["latitude"],lon=r["longitude"],h=r["hourly"]) for r in R]
    h=out[nom][0]["h"]; print(nom,len(R),{k:sum(x is not None for x in v) for k,v in h.items() if k!="time" and "height" in k},flush=True)
json.dump(dict(noms=[p[0] for p in P],mod=out),open(S+"/om_prev.json","w"))
