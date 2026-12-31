"""Points à 12 m devant chaque spot (méthode du tri), à partir des fichiers extraits. Écrit pts12.json : noeuds (dans l'extrait) et poids."""
import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import sys,json,glob,importlib,numpy as np
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots"); S=os.environ["TRAVAIL"]
m5=importlib.import_module("5_tri")
def monte():
    for m in ("WARP","MARP"):
        F=sorted(glob.glob(f"{S}/ex/{m}-2026*.npz")); t=[];X={v:[] for v in ("hs","hsts","t0m1","ptp","dir")}
        for f in F:
            z=np.load(f); t.append(z["t"][:6]); [X[v].append(z[v][:6]) for v in X]
        t=np.concatenate(t);u=np.r_[True,np.diff(t)>0]; b=dict(np.load(f"{S}/tri/{m}.npz")); 
        np.savez(f"{S}/tri/{m}.npz",t=t[u],lat=b["lat"],lon=b["lon"],tri=b["tri"],**{v:np.concatenate(X[v])[u] for v in X}); print(m,len(F),"calculs",u.sum(),"heures",flush=True)
if __name__=="__main__":
    monte(); P=m5.Points(S+"/tri"); Q=m5.spots(); out=[]
    for s in Q:
        m,j,q=P.candidats(s); out.append(dict(nom=s["nom"],region=s["region"],lat=s["lat"],lon=s["lon"],face=s["face"],m=m,qual=q,jeux={str(k):v for k,v in j.items()}))
    json.dump(out,open(S+"/pts12.json","w")); print({q:sum(o["qual"]==q for o in out) for q in range(5)})
