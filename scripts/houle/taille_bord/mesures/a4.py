import warnings;warnings.filterwarnings("ignore")
import a3; from a3 import *; from base import _lire
B=json.load(open(S+"/tri/bouees.json")); ref=dt.datetime(2026,12,17); res={}
print("bouée fond n | erreur type (m) par échéance J+0..J+3 : modèles / WW3 direct / modèles × part (autre semaine) ; biais J+0")
tot={}
for c,(la,lo,z) in BOUEES.items():
    m=min(("WARP","MARP"),key=lambda m:km(la,lo,np.load(f"{S}/tri/{m}.npz")["lat"],np.load(f"{S}/tri/{m}.npz")["lon"]).min()); g=np.load(f"{S}/tri/{m}.npz"); d=km(la,lo,g["lat"],g["lon"]); d=np.where(np.isfinite(g["hs"]).all(0),d,99); j=int(d.argmin())
    if d[j]>2: continue
    h=_lire(m,[([j]*3,[1,0,0])])[0][:,:,0]; an=h[:,:6].reshape(-1); y=np.full(354,np.nan)
    for t0,x in B[c].items():
        try: q=(dt.datetime.fromisoformat(t0[:16])-ref).total_seconds()/3600
        except ValueError: continue
        if abs(q-round(q))<.01 and 0<=round(q)<354 and x.get("hs"): y[round(q)]=float(x["hs"])
    if np.isfinite(y).sum()<24: continue
    i=J["noms"].index("B"+c); L=[]
    for n in range(4):
        f=min(max((24*n+12-36)/24,0),1)/6; w=dict(MF=(1-f)/2,EC=(1-f)/2,GFS=f); C_=sum(w[k]*om(J,k,"wave_height",n)[:,i] for k in w); C0=.5*om(J,"MF","wave_height")[:,i]+.5*om(J,"EC","wave_height")[:,i]
        dx=np.full(354,np.nan)
        for rr in range(len(RUN)):
            if RUN[rr]%24==0: l=(LEAD>=24*n)&(LEAD<24*n+24);v=RUN[rr]+LEAD[l];o=v<354;dx[v[o]]=h[rr][l][o]
        t=np.arange(354);p1,p2=np.nanmedian((an/C0)[t<168]),np.nanmedian((an/C0)[t>=174]); pa=C_*np.where(t<171,p2,p1); mi=(dx+pa)/2
        k=np.isfinite(y)&np.isfinite(dx)&np.isfinite(C_); e=lambda X:np.sqrt(np.mean((X-y)[k]**2)); L.append((k.sum(),e(C_),e(dx),e(pa),e(mi),np.mean((C_-y)[k]),np.mean((dx-y)[k]),np.nanmean(y[k])))
    print(c,m,f"{z} m d={d[j]:.1f} moy {L[0][-1]:.1f} m part {p1:.2f}/{p2:.2f} n={[l[0] for l in L]} |","  ".join(f"J+{n} {l[1]:.2f}/{l[2]:.2f}/{l[3]:.2f}/mi {l[4]:.2f}" for n,l in enumerate(L) if l[0]>10),f"| biais {L[0][5]:+.2f} {L[0][6]:+.2f}")
    res[c]=(z,L)
for nm,s in (("14 jours",[c for c in res if res[c][1][0][0]>200]),("2 jours, 25 m ou moins",[c for c in res if res[c][0]<=25 and res[c][1][0][0]<=200]),("toutes",list(res))):
    print(nm,s); 
    for n in range(4):
        q=np.array([res[c][1][n][1:5] for c in s if res[c][1][n][0]>10]); print("  J+%d"%n,len(q),"modèles %.2f  WW3 %.2f  modèles×part %.2f  moyenne des deux %.2f"%tuple(q.mean(0)) if len(q) else "")
