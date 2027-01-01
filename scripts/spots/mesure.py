# Orientation des spots de France, mesurée sur le trait de côte de l'IGN (haut de plage).
# Usage : python3 scripts/spots/mesure.py [nom du spot ...]
# Affiche : nom, orientation du catalogue, distance au trait de côte (m), orientation mesurée sur 300 m, 600 m, 1,2 km et 2,4 km.
from commun import *
def dense(c,pas=10):
    k=np.r_[0,np.cumsum(np.hypot(*np.diff(c,axis=0).T))]; t=np.arange(0,k[-1],pas)
    return np.c_[np.interp(t,k,c[:,0]),np.interp(t,k,c[:,1])]
def plat(c): return [c] if isinstance(c[0][0],(int,float)) else [y for x in c for y in plat(x)]
def traits(s):
    """lignes de haut de plage raboutées, en mètres autour du spot"""
    a,o=s["lat"],s["lon"]; F=wfs("limite_terre_mer",a,o,.035)
    N=[f for f in F if f["properties"]["niveau"]=="Plus hautes eaux"] or F
    L=[]
    for f in N:
        for c in plat(f["geometry"]["coordinates"]):
            c=np.array(c)[:,:2]
            if len(c)>1: L.append(np.c_[(c[:,0]-o)*kx(a),(c[:,1]-a)*KY])
    fin=[]
    fer=lambda c:np.hypot(*(c[0]-c[-1]))<1
    while L:
        c=L.pop()
        while not fer(c):
            for i,d in enumerate(L):
                if fer(d): continue
                if np.hypot(*(c[-1]-d[0]))<2: c=np.r_[c,d[1:]]
                elif np.hypot(*(c[-1]-d[-1]))<2: c=np.r_[c,d[::-1][1:]]
                elif np.hypot(*(c[0]-d[-1]))<2: c=np.r_[d,c[1:]]
                elif np.hypot(*(c[0]-d[0]))<2: c=np.r_[d[::-1],c[1:]]
                else: continue
                L.pop(i); break
            else: break
        fin.append(c)
    return [d for d in map(dense,fin) if len(d)>4]
def expo(c,i,r,face):
    d=np.hypot(*(c-c[i]).T); a=b=i
    while a>0 and d[a-1]<r: a-=1
    while b<len(c)-1 and d[b+1]<r: b+=1
    p=c[a:b+1]
    if len(p)<5 or b-a>8*r/10: return None      # trait trop replié : jetée, port
    q=p-p.mean(0); w,v=np.linalg.eigh(q.T@q); t=v[:,1]; n=np.degrees(np.arctan2(t[1],-t[0]))%360
    if ecart(n,face)>90: n=(n+180)%360
    return round(float(n)), round(float(np.sqrt(w[0]/len(p))))
def pres(T,x=0,y=0,mini=300):
    """point du trait le plus proche de (x, y) ; traits de moins de `mini` m écartés"""
    B=None
    for c in T:
        if len(c)*10<mini: continue
        d=np.hypot(c[:,0]-x,c[:,1]-y); i=int(d.argmin())
        if B is None or d[i]<B[0]: B=(float(d[i]),c,i)
    return B
def mesure(s,x=0,y=0,face=None,T=None):
    T=T or traits(s); B=pres(T,x,y)
    if B is None: return None
    d,c,i=B; f=s["face"] if face is None else face
    return dict(d=round(d),x=round(float(c[i][0])),y=round(float(c[i][1])),e={r:expo(c,i,r,f) for r in (150,300,600,1200)})
def noms(s):
    a,o=s["lat"],s["lon"]; R=[]
    for t,d in (("detail_orographique",.045),("lieu_dit_non_habite",.03),("zone_d_habitation",.03)):
        for f in wfs(t,a,o,d):
            p=f["properties"]; n=p.get("toponyme")
            if not n: continue
            c=np.concatenate([np.array(q)[:,:2] for q in plat(f["geometry"]["coordinates"])]) if f["geometry"]["type"]!="Point" else np.array([f["geometry"]["coordinates"][:2]])
            c=(c.min(0)+c.max(0))/2; R.append((p.get("nature"),n,float((c[0]-o)*kx(a)),float((c[1]-a)*KY)))
    return R
if __name__=="__main__":
    import sys
    from concurrent.futures import ThreadPoolExecutor
    def un(s):
        m=mesure(s); return f"{s['nom']} : {s['face']}° | {m['d']} m | {[e and e[0] for e in m['e'].values()]}" if m else f"{s['nom']} : pas de trait de côte"
    with ThreadPoolExecutor(8) as p:
        for l in p.map(un,[s for s in spots() if len(sys.argv)<2 or s["nom"] in sys.argv[1:]]): print(l,flush=True)
