import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import warnings;warnings.filterwarnings("ignore")
import a5; from a5 import *
import urllib.request
K=json.load(open(S+"/K.json"))["K"]; out={}
import subprocess,gzip
def vent(la,lo):
    s="montalivet" if la>45 else "hossegor"; o={k:[] for k in ("wind_speed_10m","wind_gusts_10m","wind_direction_10m","temperature_2m","precipitation","cloud_cover")}
    L=subprocess.check_output(["git","ls-tree","-r","--name-only","origin/data","data/runs"],cwd=DEPOT).decode().split()
    for j in ("2026-11-30","2026-12-01","2026-12-02","2026-12-03","2026-12-04","2026-12-05","2026-12-06"):
        f=[x for x in L if j in x][0]; d=json.loads(gzip.decompress(subprocess.check_output(["git","show","origin/data:"+f],cwd=DEPOT)))["spots"][s]; I=[i for i,x in enumerate(d["time"]) if x.startswith(j)]; w=d["wx"].get("AROME_HD") or d["wx"]["ECMWF"]
        for k in o: o[k]+=[(w.get(k) or d["wx"]["ECMWF"][k])[i] for i in I]
    return o
def mer(la,lo):
    u=f"https://marine-api.open-meteo.com/v1/marine?latitude={la}&longitude={lo}&hourly=sea_level_height_msl,sea_surface_temperature&start_date=2026-11-30&end_date=2026-12-06&timezone=GMT"
    return json.load(urllib.request.urlopen(u,timeout=60))["hourly"]
for n in ("Santosha","La Gravière","Montalivet","La Sud"):
    i=nom.index(n);q=Q[i];v=vent(q["lat"],q["lon"]);m=mer(q["lat"],q["lon"]);H=[]
    for k in range(7*24):
        a=appli(i,k+24); p=part(i,a["Ht"],a["Tm"],a["dt"]); H.append(dict(l=round(a["H"],2),t=round(a["T"],1),d=round(a["d"]),p=round(p,2),b=round(float(K*casse12(a["H"]*p,a["T"])),2),v=v["wind_speed_10m"][k],g=v["wind_gusts_10m"][k],vd=v["wind_direction_10m"][k],mer=m["sea_level_height_msl"][k],eau=m["sea_surface_temperature"][k],air=v["temperature_2m"][k],pl=v["precipitation"][k],nu=v["cloud_cover"][k]))
    out[n]=H; print(n,"J midi UTC :",[(h["l"],h["b"],h["t"],h["v"],h["vd"]) for h in H[12::24]]); print("  heures du 30 :",[(h["l"],h["b"]) for h in H[:24:3]],"mer",[h["mer"] for h in H[:24]], H[12])
json.dump(out,open(S+"/maq.json","w"))
