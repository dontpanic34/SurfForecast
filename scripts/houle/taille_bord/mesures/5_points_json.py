import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import warnings;warnings.filterwarnings("ignore")
import a3; from a3 import *
import hashlib
O={"source":"Météo-France / Shom, WAVEWATCH III côtier (Licence Ouverte 2.0)","maille":{},"spots":[]}
for m in ("WARP","MARP"):
    f=np.load(f"{S}/ex/full-{m}.npz"); O["maille"][m]=dict(noeuds=len(f["lat"]),signature=hashlib.sha256(f["lat"].astype("<f4").tobytes()+f["lon"].astype("<f4").tobytes()).hexdigest()[:16])
idx={m:np.load(f"{S}/ex/idx-{m}.npy") for m in ("WARP","MARP")}
for q in Q:
    if not q["jeux"]: print("sans point :",q["nom"]); continue
    p=list(q["jeux"].values())[0][0]; O["spots"].append(dict(nom=q["nom"],m=q["m"],n=[int(idx[q["m"]][j]) for j in p["n"]],w=[round(x,3) for x in p["w"]],fond=round(p["fond"],1),lat=round(p["lat"],4),lon=round(p["lon"],4)))
open(DEPOT+"/scripts/collect/ww3_points.json","w").write('{"source":%s,"maille":%s,"spots":[\n'%(json.dumps(O["source"],ensure_ascii=False),json.dumps(O["maille"]))+",\n".join(json.dumps(s,ensure_ascii=False,separators=(",",":")) for s in O["spots"])+"\n]}\n"); print(len(O["spots"]))
AB=json.load(open(DEPOT+"/scripts/houle/tri_spots/abrites.json")); ds=np.abs(np.nanmedian(r[S1],0)/np.nanmedian(r[S2],0)-1); L=[]; ex=[]
for i,q in enumerate(Q):
    if full[0][i] is None: ex.append(q["nom"]); continue
    k=ok[:,i]; d=(DD[0][k,i]-face[i]+180)%360-180; res_=np.sqrt(np.nanmean((TAB[0][k,i]/r[k,i]-1)**2))
    s=dict(nom=q["nom"],face=q["face"],c=[round(float(x),3) for x in full[0][i]],min=round(float(full[1][i][0]),2),max=round(float(full[1][i][1]),2),vu=[int(np.percentile(d,2)),int(np.percentile(d,98))],source="ww3")
    if q["nom"] in AB: s["digue"]=1
    if not np.isfinite(res_) or res_>.25 or ds[i]>.15 or k.sum()<150: s["incertain"]=1
    L.append(s)
print("table :",len(L),"; sans table :",ex,"; incertains : Atl",sum(1 for s in L if s.get("incertain") and Q[nom.index(s["nom"])]["m"]=="WARP"),"/",int(REG.sum()),"Med",sum(1 for s in L if s.get("incertain") and Q[nom.index(s["nom"])]["m"]=="MARP"),"/",int((~REG).sum()))
print("incertains Atl :",[s["nom"] for s in L if s.get("incertain") and Q[nom.index(s["nom"])]["m"]=="WARP"])
K=json.load(open(S+"/K.json"))["K"]
f=DEPOT+"/scripts/houle/taille_bord/parts.json"
open(f,"w").write('{"source":"Météo-France / Shom, WW3 côtier (Licence Ouverte 2.0) ; Open-Meteo (CC BY 4.0)","periode":["2026-12-17","2026-12-31"],"casse":%.3f,"spots":[\n'%K+",\n".join(json.dumps(s,ensure_ascii=False,separators=(",",":")) for s in L)+"\n]}\n")
import os,gzip; print(os.path.getsize(f),"octets,",len(gzip.compress(open(f,"rb").read())),"compressé")
