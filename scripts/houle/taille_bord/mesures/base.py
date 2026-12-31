import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import json,glob,sys,numpy as np,datetime as dt
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots")
from commun import km,BOUEES,ecart
S=os.environ["TRAVAIL"]; LEAD=np.r_[0:54,np.arange(56,78,3)]
Q=json.load(open(S+"/pts12.json")); T0=int(np.load(f"{S}/tri/WARP.npz")["t"][0]); NH=354+77   # heures depuis le 17/12 0 h
def cyc(a,w,h2):
    r=np.radians(a);q=w*h2; return np.degrees(np.arctan2((np.sin(r)*q).sum(-1),(np.cos(r)*q).sum(-1)))%360
def _lire(m,pts,rep="ex"):
    """pts : liste (noeuds, poids). Rend hs,t0m1,dir [calcul,échéance,point]."""
    n=np.array([p[0] for p in pts]);w=np.array([p[1] for p in pts]); F=sorted(glob.glob(f"{S}/{rep}/{m}-2026*.npz")); H=[];T=[];D=[]
    for f in F:
        z=np.load(f); h=z["hs"][:,n];t=z["t0m1"][:,n];d=z["dir"][:,n]; ok=np.isfinite(h)&np.isfinite(t); W=w*ok; W=W/np.where(W.sum(-1)>.5,W.sum(-1),np.nan)[...,None]; h=np.nan_to_num(h);t=np.nan_to_num(t);d=np.nan_to_num(d)
        H.append(np.sqrt((h**2*W).sum(-1)));T.append((t*W).sum(-1));D.append(cyc(d,W,h**2))
    return np.array(H),np.array(T),np.array(D)
RUN=np.array([(dt.datetime.strptime(f[-17:-4],"%Y-%m-%dT%H")-dt.datetime(2026,12,17)).total_seconds()/3600 for f in sorted(glob.glob(f"{S}/ex/WARP-2026*.npz"))]).astype(int)
def spots12(k=0):
    """hs,t,dir [calcul,échéance,403] au point retenu"""
    out=[np.full((len(RUN),62,403),np.nan) for _ in range(3)]
    for m in ("WARP","MARP"):
        I=[i for i,q in enumerate(Q) if q["m"]==m and q["jeux"] and (list(q["jeux"].values())[0][k])]
        R=_lire(m,[(lambda p:(p["n"],p["w"]))(list(Q[i]["jeux"].values())[0][k]) for i in I])
        for o,r in zip(out,R): o[:,:,I]=r
    return out
def analyse(X):
    """6 premières heures de chaque calcul -> série horaire de 354 h"""
    return X[:,:6].reshape(-1,X.shape[2])
def cellules(mod,J):
    pts=json.load(open(S+"/lg/pts.json")); N=len(J["noms"]); out=[np.full((len(RUN),62,N),np.nan) for _ in range(3)]
    for m in ("WARP","MARP"):
        I=[i for i in range(N) if (p:=pts.get(f"{mod}-{i}")) and p["m"]==m]
        R=_lire(m,[(pts[f"{mod}-{i}"]["j"],pts[f"{mod}-{i}"]["w"]) for i in I],"lg")
        for o,r in zip(out,R): o[:,:,I]=r
    return out
def om(J,mod,var,n=0):
    """[354 h, N] depuis le 17/12"""
    k=var+(f"_previous_day{n}" if n else ""); i0=J["mod"][mod][0]["h"]["time"].index("2026-12-17T00:00")
    return np.array([[np.nan if v is None else v for v in c["h"][k][i0:i0+354]] for c in J["mod"][mod]]).T
