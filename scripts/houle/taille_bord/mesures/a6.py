import warnings;warnings.filterwarnings("ignore")
import a5; from a5 import *
K=json.load(open(S+"/K.json"))["K"]
# extrapolation : ajuster sans les directions d'un bout, juger dessus
E=[];F_=[]
for i in np.where(REG)[0]:
    k0=ok[:,i]&np.isfinite(DD[0][:,i]); 
    if k0.sum()<100: continue
    a=(DD[0][:,i]-face[i]+180)%360-180
    for s in (1,-1):
        th=np.percentile(s*a[k0],80); te=k0&(s*a>th);tr=k0&~te
        if te.sum()<15: continue
        co=ajuste(tr,i); 
        if co is None: continue
        l=np.percentile(r[tr,i],[2,98]);p=np.clip(np.exp(feat(C[0][te,i],P[0][te,i],DD[0][te,i],face[i])@co),*l); E.append(np.sqrt(np.mean((p/r[te,i]-1)**2)))
print("directions jamais vues (20 %% du bout) : erreur sur la part, médiane %.0f %%, 90e %.0f %%"%(100*np.median(E),100*np.percentile(E,90)))
# note : portage de calculateSlotRating (vent offshore 5 km/h, sans rafale ni clapot)
PR=dict(debutant=(31,200,330,5,1),intermediaire=(100,340,570,6,0),confirme=(100,570,950,7,0),avance=(100,900,1700,7.5,0),expert=(100,1300,1e9,8,0))
def note(h,t,dd,lv):
    a,b,cap,mp,deb=PR[lv]; 
    if h<.4: return "flat"
    e=1.962*h*h*t*t*np.cos(np.radians(min(dd*.75,90))); f=e*1.1; ce=cap*1.3
    if cap<1e9 and e>ce: return "trop gros"
    if cap<1e9 and f>ce: return 30
    fit=.6*min(e/a,1) if e<a else .6+.4*(e-a)/(a*1.5) if e<2.5*a else 1
    s=fit*100
    if cap<1e9 and f>cap: s*=np.clip((ce-f)/(ce-cap),0,1)
    if t<mp: s*=max(t/mp,.3)
    s*=1-.3*min(dd,90)/90
    if deb: s*=(.7 if h>1.5 else 1)*(.8 if t>13 else 1)
    return int(round(min(max(s,0),100)))
def cas(titre,n,Hh,Tp,d,tm=None):
    i=nom.index(n);p=part(i,Hh,tm or Tp/1.2,d);h12=Hh*p;hb=K*casse12(h12,Tp);dd=float(ecart(face[i],d)); print(f"\n{titre} : {n}, large {Hh:.1f} m {Tp:.0f} s {d}°, part {p:.2f}, 12 m {h12:.2f} m, bord {hb:.2f} m")
    for lv in PR: print(f"   {lv:14s} actuelle {note(Hh,Tp,dd,lv)} | houle à 12 m {note(h12,Tp,dd,lv)} | taille au bord {note(hb,Tp,dd,lv)}")
cas("petit","Montalivet",.8,10,285); cas("calage","Montalivet",1.3,14,290); cas("30 nov","Santosha",2.15,14,302,11.6); cas("30 nov","La Gravière",2.18,14,302,11.6); cas("moyen","Santosha",1.3,11,295); cas("moyen","La Gravière",1.3,11,295); cas("petit","Hendaye",1.3,11,300)
for n in ("La Gravière","Santosha","La Sud","Montalivet","Les Estagnots","La Piste (VVF)","Lacanau","Anglet","Hendaye"): i=nom.index(n);print(n,"part moyenne à 1,3 m 11 s 295° :",round(part(i,1.3,9.2,295),2))
