# Ajoute aux villes de France déjà fabriquées le repère de leur photo (« cadre »), sans toucher au reste du fichier.
# Le repère est recalculé depuis l'IGN puis vérifié contre la photo embarquée (ajusté au besoin : cap et centre).
# Usage : python -I cadre.py villes/ clé=lat,lon,cap ...
# Montalivet, Soulac et Le Verdon (plus anciennes, geo2.py) : clé=lat,lon,cap,dune — le repère suit le pied de dune, à un recul près.
import sys,os,json,math,io,base64
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import ville,numpy as np
from PIL import Image

def gris(a):                                  # contours seulement : insensible à la compression et à la lumière
    a=np.asarray(a,np.float32).mean(axis=2)
    a=a-ville.flou(a,6); return a/(a.std()+1e-6)

def decalage(a,b):
    "Décalage de b par rapport à a (pixels), par corrélation de phase, au dixième près."
    f=np.fft.rfft2(a)*np.conj(np.fft.rfft2(b));c=np.fft.irfft2(f/(np.abs(f)+1e-6),a.shape)
    y,x=np.unravel_index(np.argmax(c),c.shape)
    def fin(m,z,p): return 0 if m-2*z+p==0 else .5*(m-p)/(m-2*z+p)
    dy=y+fin(c[y-1,x],c[y,x],c[(y+1)%c.shape[0],x]);dx=x+fin(c[y,x-1],c[y,x],c[y,(x+1)%c.shape[1]])
    return (dx+c.shape[1]/2)%c.shape[1]-c.shape[1]/2,(dy+c.shape[0]/2)%c.shape[0]-c.shape[0]/2

def pied_de_dune(dem_at,EN):
    "Le repère des trois premières villes (geo2.py) : premier point au-dessus de 5 m en venant du large, lissé (au recul près)."
    X=np.arange(-1000,1001,10.);Z=np.arange(500,-700,-2.);pied=[]
    for x in X:
        i=np.where(dem_at(*EN(x,Z))>5)[0];pied.append(Z[i[0]] if len(i) else np.nan)
    pied=np.array(pied);ok=~np.isnan(pied);pied=np.interp(X,X[ok],pied[ok]);med=np.array([np.median(pied[max(0,i-9):i+10]) for i in range(len(X))])
    w=np.exp(-np.arange(-12,13)**2/50.);w/=w.sum();return X,np.convolve(np.pad(med,12,'edge'),w,'valid')

def un(k,la,lo,face,dune,dos):
    js=f'{dos}/{k}.js';txt=open(js).read()
    ref=Image.open(io.BytesIO(base64.b64decode(txt.split('base64,')[1].split('"')[0]))).convert('RGB').resize((1024,313),Image.LANCZOS)
    R=1250.;src,dem=ville.ign(la,lo,R);dem_at=ville.altitude(dem,R);g_ref=gris(ref)
    petit=np.asarray(Image.fromarray(src.astype(np.uint8)).resize((1600,1600),Image.LANCZOS),np.float32)
    def essai(f,de,dn,r=0.):
        EN0=ville.repere(f);EN=lambda x,z:tuple(v+d for v,d in zip(EN0(x,z),(de,dn)))
        if dune: X,c0=pied_de_dune(dem_at,EN);c0=c0+r
        else: X,c0,_=ville.recul(dem_at,EN,None,True);c0=ville.borne(X,c0)
        im=ville.redresser(petit,R,EN,lambda x:np.interp(x,X,c0),1024,313)
        g=gris(im);return float((g*g_ref).mean()),g,c0
    best=(face,0.,0.,0.)
    if dune: best=max(((face,0.,0.,float(r)) for r in range(-40,321,4)),key=lambda q:essai(*q)[0])
    note,g,c0=essai(*best)
    pas=[1.,8.,8.,4. if dune else 0.]
    for _ in range(40):
        if note>.9: break
        mieux=False
        for i in range(4 if dune else 3):
            for s in(1,-1):
                q=list(best);q[i]+=s*pas[i];n,g2,c2=essai(*q)
                if n>note+.002: best,note,g,c0,mieux=tuple(q),n,g2,c2,True;break
        if not mieux:
            pas=[p/2 for p in pas]
            if pas[1]<.4: break
    # écart restant, en mètres, sur six morceaux de la photo
    res=[]
    for x in range(0,1024-255,256):
        dx,dy=decalage(g_ref[:,x:x+256],g[:,x:x+256]);res.append(math.hypot(dx*1800/1024,dy*550/313))
    f,de,dn,r=best;mla=111320;la2=la+dn/mla;lo2=lo+de/(mla*math.cos(math.radians(la)))
    return dict(cle=k,note=round(note,3),ecart_m=[round(v,1) for v in res],cap=round(f,2),de=round(de,1),dn=round(dn,1),recul=r),ville.cadre(f,la2,lo2,c0)

def ecrit(dos,k,c):
    js=f'{dos}/{k}.js';txt=open(js).read();assert '"cadre"' not in txt
    i=txt.index(', "img": "data:')
    open(js,'w').write(txt[:i]+', "cadre": '+json.dumps(c,separators=(',',':'))+txt[i:])

if __name__=='__main__':
    dos=sys.argv[1]
    for a in sys.argv[2:]:
        k,v=a.split('=');v=v.split(',');la,lo,face=map(float,v[:3])
        info,c=un(k,la,lo,face,'dune' in v,dos);print(json.dumps(info),flush=True)
        if info['note']>.6 and np.median(info['ecart_m'])<2: ecrit(dos,k,c)
        else: print(k,'PAS ÉCRIT')
