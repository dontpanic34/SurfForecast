from base import *
J=json.load(open(S+"/om_prev.json")); H,T,D=spots12(); A=analyse(H); np.savez(S+"/sp.npz",H=H,T=T,D=D)
REG=np.array([q["m"]=="WARP" for q in Q]); HA=np.arange(354)
# deux calculs ont un trou ? vérifie que RUN est régulier
print("calculs",len(RUN),set(np.diff(RUN)))
fond=np.array([list(q["jeux"].values())[0][0]["fond"] if q["jeux"] else np.nan for q in Q]); casse=A>.45*(fond+np.where(REG,2.5,.3))
def cons(n): 
    M={k:om(J,k,"wave_height",n)[:,:403] for k in ("MF","EC","GFS")}
    lead=24*n+12; f=min(max((lead-36)/24,0),1)/6; w=((1-f)/2,(1-f)/2,f); return w[0]*M["MF"]+w[1]*M["EC"]+w[2]*M["GFS"]
C=[cons(n) for n in range(7)]
def err(X,R,k): e=np.where(k,X/R-1,np.nan); d=np.where(k,X-R,np.nan); return np.sqrt(np.nanmean(d**2)),np.sqrt(np.nanmean(e**2)),np.nanmean(e),k.sum()
print("\n1. WW3 direct contre l'analyse WW3 au même point (12 m), Atlantique et Manche / Méditerranée ; heures > 0,5 m, hors déferlement")
for nom,z in (("Atl",REG),("Med",~REG)):
  for tr in ((0,6),(6,24),(24,48),(48,72),(72,78)):
    X=[];R=[]
    for r in range(len(RUN)):
        l=(LEAD>=tr[0])&(LEAD<tr[1]); v=RUN[r]+LEAD[l]; ok=v<354; X.append(H[r][l][ok]);R.append(np.where(casse[v[ok]],np.nan,A[v[ok]]))
    X=np.concatenate(X)[:,z];R=np.concatenate(R)[:,z]; k=np.isfinite(X)&np.isfinite(R)&(R>.5); a=err(X,R,k); p=k&(R<3); b=err(X,R,p); print(nom,tr,"rmse %.2f m, %.0f %%, biais %+.0f %%, n=%d"%(a[0],100*a[1],100*a[2],a[3]),"| <3 m : %.2f m %.0f %%"%(b[0],100*b[1]))
print("\n2. Nos modèles (mer totale, cellule) : échéance J+n contre J+0")
for nom,z in (("Atl",REG),("Med",~REG)):
  for n in range(1,7):
    k=np.isfinite(C[n])&np.isfinite(C[0])&(C[0]>.5)&z; a=err(C[n],C[0],k); print(nom,"J+%d"%n,"rmse %.2f m, %.0f %%, biais %+.0f %%"%(a[0],100*a[1],100*a[2]))
np.savez(S+"/c.npz",C=np.array(C),casse=casse,REG=REG,fond=fond)
