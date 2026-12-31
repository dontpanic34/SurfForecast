import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import json,urllib.request,os,sys,time
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots");os.chdir(DEPOT)
from commun import spots,BOUEES
S=os.environ["TRAVAIL"]
P=[(s["nom"],s["lat"],s["lon"]) for s in spots()]+[("B"+k,v[0],v[1]) for k,v in BOUEES.items()]+[("LARGE",44.0,-2.6)]
out={}
for nom,api in {"MF":"meteofrance_wave","EC":"ecmwf_wam","GFS":"ncep_gfswave016"}.items():
    R=[]
    for i in range(0,len(P),50):
        q=P[i:i+50]
        u="https://marine-api.open-meteo.com/v1/marine?latitude="+",".join(f"{p[1]:.5f}" for p in q)+"&longitude="+",".join(f"{p[2]:.5f}" for p in q)+f"&hourly=wave_height,wave_period,wave_peak_period,wave_direction,swell_wave_height,swell_wave_period,swell_wave_peak_period,swell_wave_direction&models={api}&start_date=2026-11-29&end_date=2027-01-06&timezone=GMT"
        for k in range(6):
            try: r=json.load(urllib.request.urlopen(u,timeout=90)); break
            except Exception as e: print(nom,i,e, getattr(e,'read',lambda:b'')()[:200],flush=True); time.sleep(20)
        R+= r if isinstance(r,list) else [r]
    out[nom]=[dict(lat=r["latitude"],lon=r["longitude"],h=r["hourly"]) for r in R]; print(nom,len(R),flush=True)
json.dump(dict(noms=[p[0] for p in P],mod=out),open(S+"/om.json","w"))
