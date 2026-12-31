import warnings;warnings.filterwarnings("ignore")
import a3; from a3 import *
from scipy.optimize import brentq
O=json.load(open(S+"/om.json")); TJ=json.load(open(S+"/table.json")); hh=O["mod"]["MF"][0]["h"]["time"]
def appli(i,k):
    """Houle, période de pic, direction affichées par l'appli à l'heure k (MF-WAM et ECMWF à parts égales), et mer totale, période moyenne"""
    R=[]
    for mod in ("MF","EC"):
        h=O["mod"][mod][i]["h"]; g=lambda v:h[v][k] if h.get(v) and h[v][k] is not None else np.nan
        H_=g("swell_wave_height") if g("swell_wave_height")>0 else g("wave_height"); sp,tp=g("swell_wave_peak_period"),g("wave_peak_period")
        T_=sp if sp>0 else tp if tp>0 else 1.2*g("wave_period"); d=g("swell_wave_direction"); d=g("wave_direction") if np.isnan(d) else d
        R.append((H_,T_,np.sin(np.radians(d)),np.cos(np.radians(d)),g("wave_height"),g("wave_period"),np.sin(np.radians(g("wave_direction"))),np.cos(np.radians(g("wave_direction")))))
    m=np.nanmean(R,0); return dict(H=m[0],T=m[1],d=np.degrees(np.arctan2(m[2],m[3]))%360,Ht=m[4],Tm=m[5],dt=np.degrees(np.arctan2(m[6],m[7]))%360)
def part(i,Ht,Tm,d): return float(np.clip(np.exp(feat(np.array([Ht]),np.array([Tm]),np.array([d]),face[i])@np.array(TJ["co"][i]))[0],*TJ["lim"][i]))
G=9.81
def Ks(T,h):
    w2=(2*np.pi/T)**2; k=brentq(lambda k:G*k*np.tanh(k*h)-w2,1e-5,5); n=.5*(1+2*k*h/np.sinh(2*k*h)); c0=G*T/(2*np.pi); return np.sqrt(c0/(2*n*np.sqrt(w2)/k))
def KG(H,T): return .39*G**.2*(T*H*H)**.4
def casse12(H12,T,h=14.5): return KG(H12/Ks(T,h),T)
if __name__=="__main__":
    i=nom.index("Montalivet"); print("Ks à 14,5 m :",{T_:round(Ks(T_,14.5),2) for T_ in (8,10,12,14,16)})
    print("\nMontalivet, 1,3 m à 14 s au large : part, taille à 12 m, facteur")
    F=[]
    for d in (270,280,290,300):
        for tm in (10,11.7):
            p=part(i,1.3,tm,d);F.append(1.6/casse12(1.3*p,14)); print(d,tm,f"part {p:.2f} H12 {1.3*p:.2f} facteur {F[-1]:.3f}")
    K=1.6/casse12(1.3*part(i,1.3,11.7,285),14); print("facteur retenu K =",round(K,3)," (l'actuel, depuis le large : %.3f)"%(1.6/KG(1.3,14)))
    json.dump(dict(K=K),open(S+"/K.json","w"))
    print("\nCapbreton : moyenne 9 à 15 h UTC")
    for j in ("2026-11-30","2026-12-01"):
        for n in ("Les Océanides","La Piste (VVF)","Santosha","La Sud","La Gravière","Les Estagnots","Montalivet"):
            q=nom.index(n); a=[appli(q,hh.index(f"{j}T{h:02d}:00")) for h in range(9,16)]; m={x:np.mean([b[x] for b in a]) for x in ("H","T","Ht","Tm")}; dm=a[3]["d"];p=np.mean([part(q,b["Ht"],b["Tm"],b["dt"]) for b in a]); h12=m["H"]*p; hb=K*casse12(h12,m["T"]); act=1.6/KG(1.3,14)*KG(m["H"],m["T"])*(1 if n=="Montalivet" else 1.16)
            print(j,f"{n:15s} large {m['H']:.2f} m (mer totale {m['Ht']:.2f}) {m['T']:.1f} s {dm:.0f}° part {p:.2f} -> 12 m {h12:.2f} -> bord {hb:.2f} m | avec bancs x1,16 {1.16*hb:.2f} | appli actuelle {act:.2f}")
    # incertitude : tirage
    rng=np.random.default_rng(0);N=20000; obs=1.6*(1+rng.normal(0,.12,N)); p1=1+rng.normal(0,.08,N); large=1+rng.normal(0,.13,N); p2=1+rng.normal(0,.10,N); exp_=rng.normal(0,.1,N)
    k=obs/(p1**.8); hb=k/1.6*(large*p2)**.8; print("\nmarge : facteur seul ±%.0f %%, taille prévue (écart type) ±%.0f %%, 9 fois sur 10 ±%.0f %%"%(100*np.std(k/1.6),100*np.std(hb),100*np.percentile(np.abs(hb-1),90)))
    # saut WW3 direct / part à la fin de WW3
    t=np.arange(354)
    for l0,nmj in ((24,"J+1"),(48,"J+2"),(72,"J+3")):
        x=[];y=[]
        for rr in range(len(RUN)):
            if RUN[rr]%24: continue
            l=int(np.where(LEAD>=l0)[0][0]);v=RUN[rr]+LEAD[l]
            if v<354: x.append(H[rr][l]); y.append((C[min(l0//24,3)]*TAB[min(l0//24,3)])[v])
        x,y=np.array(x),np.array(y); k=(x>.5)&np.isfinite(y)&REG; s=np.abs(x/y-1)[k]; print("saut si on coupe net à",nmj,": médiane %.0f %%, 90e centile %.0f %%, en mètres %.2f / %.2f"%(100*np.median(s),100*np.percentile(s,90),np.median(np.abs(x-y)[k]),np.percentile(np.abs(x-y)[k],90)))
    # évolution normale en 3 h pour comparer
    w=(C[0]*TAB[0]); e=np.abs(w[3:]/w[:-3]-1)[:,REG]; print("variation normale en 3 h : médiane %.0f %%, 90e %.0f %%"%(100*np.nanmedian(e),100*np.nanpercentile(e,90)))
    print("conditions vues (Atl) : écart houle/plage centiles 2-98",np.nanpercentile(((DD[0]-face+180)%360-180)[:,REG],[2,25,50,75,98]).round(),"direction en Aquitaine",np.nanpercentile(DD[0][:,[nom.index(n) for n in ("Montalivet","Lacanau","Santosha")]],[0,2,50,98,100]).round())
