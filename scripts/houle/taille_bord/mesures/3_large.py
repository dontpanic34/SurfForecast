"""WW3 (hs, t0m1, dir) au centre des cellules de MF-WAM, ECMWF et GFS, à toutes les échéances : lecture partielle (Range) des fichiers."""
import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import json,sys,os,subprocess,numpy as np,h5py,datetime as dt
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots")
from commun import km
from matplotlib.tri import Triangulation
from concurrent.futures import ProcessPoolExecutor
S=os.environ["TRAVAIL"]; os.makedirs(S+"/lg",exist_ok=True)
OFF={}; NN={}
for m in ("WARP","MARP"):
    h=h5py.File(f"{S}/ww3/{m}.nc"); OFF[m]={v:(h[v].id.get_chunk_info(0).byte_offset,float(h[v].attrs["scale_factor"][0])) for v in ("hs","t0m1","dir")}; NN[m]=len(h["latitude"])
def blocs(a):
    m,t=a; o=f"{S}/lg/{m}-{t}.npz"
    if os.path.exists(o): return "déjà"
    n=NN[m]; u=f"https://meteofrance-pnt.s3.rbx.io.cloud.ovh.net/pnt/{t}:00:00Z/vague-surcote/WW3-{m}/001/SP1/vague-surcote-WW3-{m}__001__SP1__000H999H__{t}:00:00Z.nc"; k=np.load(f"{S}/lg/n-{m}.npy"); X={}
    for v,(b,sc) in OFF[m].items():
        r=subprocess.run(["curl","-sf","--retry","4","-r",f"{b}-{b+62*n*2-1}",u],capture_output=True).stdout
        if len(r)!=62*n*2: return f"absent {len(r)}"
        z=np.frombuffer(r,"<i2").reshape(62,n)[:,k].astype("f4"); z[z==-32767]=np.nan; X[v]=z*sc
    np.savez(o,**X); return "ok"
if __name__=="__main__":
    from cells import P,J
    pts={}
    for m in ("WARP","MARP"):
        la,lo=(np.load(f"{S}/ex/full-{m}.npz")[x] for x in ("lat","lon")); d=h5py.File(f"{S}/ww3/{m}.nc"); tri=d["tri"][:]-1; tf=Triangulation(lo,la,tri).get_trifinder(); st=np.load if 0 else d["hs"][0]
        ok=np.isfinite(st)&(st!=-32767); keep=[]
        for k in J["mod"]:
            for i,(p,c) in enumerate(zip(P,J["mod"][k])):
                q=km(c["lat"],c["lon"],la,lo); dmin=q.min(); e=int(tf(c["lon"],c["lat"]))
                if e>=0 and ok[tri[e]].all():
                    n=tri[e];A=np.array([lo[n],la[n],np.ones(3)]);w=np.linalg.solve(A,[c["lon"],c["lat"],1])
                else:
                    n=[int(np.where(ok,q,1e9).argmin())]*3;w=np.array([1,0,0.])
                D=float(km(c["lat"],c["lon"],la[n[0]],lo[n[0]]))
                if D<8 and (f"{k}-{i}" not in pts or pts[f"{k}-{i}"]["d"]>D+.5): pts[f"{k}-{i}"]=dict(m=m,n=[int(x) for x in n],w=list(map(float,w)),d=D)
    for m in ("WARP","MARP"):
        k=sorted({x for p in pts.values() if p["m"]==m for x in p["n"]}); np.save(f"{S}/lg/n-{m}.npy",k); num={x:i for i,x in enumerate(k)}
        for p in pts.values():
            if p["m"]==m: p["j"]=[num[x] for x in p["n"]]
        print(m,len(k))
    json.dump(pts,open(S+"/lg/pts.json","w"))
    L=[]; j=dt.datetime(2026,12,17)
    while j<=dt.datetime(2026,12,31,12): L+=[(m,j.strftime("%Y-%m-%dT%H")) for m in ("WARP","MARP")]; j+=dt.timedelta(hours=6)
    L.sort(key=lambda x:x[0]!="WARP")
    with ProcessPoolExecutor(5) as ex: R=list(ex.map(blocs,L))
    print(len(R),{r:R.count(r) for r in set(R)}, [a for a,r in zip(L,R) if r!="ok"][:10])
