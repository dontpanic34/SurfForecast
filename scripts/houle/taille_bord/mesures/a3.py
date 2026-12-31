import warnings;warnings.filterwarnings("ignore")
from base import *
J=json.load(open(S+"/om_prev.json")); z=np.load(S+"/sp.npz"); H,T,D=z["H"],z["T"],z["D"]; c=np.load(S+"/c.npz"); REG,casse,C=c["REG"],c["casse"],c["C"]; A=analyse(H); nom=[q["nom"] for q in Q]; face=np.array([q["face"] for q in Q],float)
def moy(var,n,ang=False):
    f=min(max((24*n+12-36)/24,0),1)/6; w=dict(MF=(1-f)/2,EC=(1-f)/2,GFS=f); X={k:om(J,k,var,n)[:,:403] for k in w}
    if ang: x=sum(w[k]*np.sin(np.radians(X[k])) for k in w);y=sum(w[k]*np.cos(np.radians(X[k])) for k in w); return np.degrees(np.arctan2(x,y))%360
    X["GFS"]=X["GFS"]/1.2 if var=="wave_period" else X["GFS"]
    return sum(w[k]*X[k] for k in w)
P=[moy("wave_period",n) for n in range(7)];DD=[moy("wave_direction",n,True) for n in range(7)]
ok=np.isfinite(A)&np.isfinite(C[0])&(C[0]>.4)&(A>.05)&~casse; r=np.where(ok,A/C[0],np.nan); t=np.arange(354); S1,S2=t<168,t>=174
def feat(h,p,d,f):
    a=np.radians((d-f+180)%360-180); return np.stack([np.ones_like(a),np.cos(a)-1,np.sin(a),np.log(np.maximum(p,3)/9),np.log(np.maximum(h,.3)/2)],-1)
def ajuste(k,i,lam=4.):
    if k.sum()<30: return None
    X=feat(C[0][k,i],P[0][k,i],DD[0][k,i],face[i]);y=np.log(r[k,i]); m=np.median(y); w=np.ones(len(y))
    for _ in range(3):
        G=np.diag([0,lam,lam,lam,lam]); co=np.linalg.solve(X.T@(X*w[:,None])+G,X.T@(w*y)); e=np.abs(y-X@co); w=1/np.maximum(e/(1.5*np.median(e)+1e-6),1)
    return co
def table(n,co,lim): 
    o=np.full((354,403),np.nan)
    for i in range(403):
        if co[i] is not None: o[:,i]=np.clip(np.exp(feat(C[n][:,i],P[n][:,i],DD[n][:,i],face[i])@co[i]),*lim[i])
    return o
def tout(I): 
    co=[ajuste(ok[:,i]&I,i) for i in range(403)]; lim=[np.nanpercentile(r[ok[:,i]&I,i],[2,98]) if (ok[:,i]&I).sum()>=30 else None for i in range(403)]; cst=np.array([np.nanmedian(r[ok[:,i]&I,i]) if (ok[:,i]&I).sum()>=30 else np.nan for i in range(403)]); return co,lim,cst
a,b=tout(S1),tout(S2); full=tout(t>=0)
if __name__=="__main__": json.dump(dict(co=[None if x is None else list(map(float,x)) for x in full[0]],lim=[None if x is None else list(map(float,x)) for x in full[1]],med=[None if not np.isfinite(x) else float(x) for x in full[2]]),open(S+"/table.json","w"))
TAB=[np.where((t<171)[:,None],table(n,b[0],b[1]),table(n,a[0],a[1])) for n in range(7)]; CST=np.where((t<171)[:,None],b[2],a[2])
if __name__=="__main__":
    print("part empirique = WW3 à 12 m / moyenne de nos modèles")
    for n in ("Montalivet","Lacanau","Les Casernes","Les Estagnots","La Gravière","La Centrale","La Sud","Santosha","La Piste (VVF)","Les Océanides","Labenne Océan","Les Cavaliers","Anglet","Hendaye","La Torche","Siouville"):
        i=nom.index(n);q=np.nanpercentile(r[:,i],[5,50,95]); print(f"{n:16s} {q[1]:.2f} ({q[0]:.2f}-{q[2]:.2f}) ; semaine 1 {np.nanmedian(r[S1,i]):.2f}, semaine 2 {np.nanmedian(r[S2,i]):.2f} ; coefs",np.round(full[0][i],2))
    q=np.nanmedian(r,0); print("part médiane des spots Atl, centiles 5 25 50 75 95 :",np.round(np.nanpercentile(q[REG],[5,25,50,75,95]),2),"Med",np.round(np.nanpercentile(q[~REG],[5,25,50,75,95]),2))
    ds=np.abs(np.nanmedian(r[S1],0)/np.nanmedian(r[S2],0)-1);print("écart de part d'une semaine à l'autre, médiane / 90e : Atl %.0f / %.0f %%, Med %.0f / %.0f %%"%(100*np.nanmedian(ds[REG]),100*np.nanpercentile(ds[REG],90),100*np.nanmedian(ds[~REG]),100*np.nanpercentile(ds[~REG],90)))
    print("\nErreur type relative contre l'analyse WW3 à 12 m (Atl ; Med) (biais Atl) ; la table ne connaît pas la semaine jugée")
    pet=C[0]<3
    for zone,sel in (("toutes",np.ones_like(ok)),("houle < 3 m",pet)):
      print(zone)
      for n in range(7):
        dirx=np.full((354,403),np.nan)
        if n<=3:
            for rr in range(len(RUN)):
                if RUN[rr]%24==0:
                    l=(LEAD>=24*n)&(LEAD<24*n+24);v=RUN[rr]+LEAD[l];o=v<354;dirx[v[o]]=H[rr][l][o]
        ks=ok&(A>.4)&sel&np.isfinite(TAB[n])&np.isfinite(C[n])
        if n<=3: ks&=np.isfinite(dirx)
        f=lambda X:" ; ".join("%.0f"%(100*np.sqrt(np.nanmean(np.where(ks&g,X/A-1,np.nan)**2))) for g in (REG,~REG))+" (%+.0f)"%(100*np.nanmean(np.where(ks&REG,X/A-1,np.nan)))
        print(f"J+{n} n={ks.sum()} : sans part {f(C[n])} | part fixe {f(C[n]*CST)} | part table {f(C[n]*TAB[n])}"+(f" | WW3 direct {f(dirx)}" if n<=3 else ""))
