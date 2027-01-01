# Secteurs de la carte : trace la côte sur les photos de l'IGN (zoom 10) et écrit secteurs.json.
# Aquitaine : les sept secteurs du dessin E (docs/refonte-suite/carte-regions). Ailleurs : secteurs provisoires.
# Nombre de spots : ceux de l'appli (SurfSpotsData.kt) dans le cadre du secteur.
import json,math,os,re,subprocess,sys
from concurrent.futures import ThreadPoolExecutor
import numpy as np
from PIL import Image,ImageFilter
# nom, pays, lat sud, lat nord, lon ouest, lon est
S=[("Cornouaille","France",47.7,48.15,-4.85,-4.1),("Morbihan","France",47.3,47.75,-3.6,-2.8),("Vendée","France",46.2,46.95,-2.4,-1.3),
("Nord-Médoc","France",45.37,45.57,-1.3,-1),("Sud-Médoc","France",44.95,45.37,-1.3,-1),("Le Bassin","France",44.45,44.95,-1.4,-1.1),
("Nord-Landes","France",43.75,44.45,-1.5,-1.2),("Sud-Landes","France",43.53,43.75,-1.6,-1.3),("Le BAB","France",43.464,43.53,-1.6,-1.4),("Sud Pays basque","France",43.35,43.464,-1.8,-1.5),
("Pays basque espagnol","Espagne",43.2,43.5,-3.1,-1.8),("Cantabrie","Espagne",43.3,43.6,-4.4,-3.3),("Galice","Espagne",43.3,43.8,-8.7,-7.6),("Andalousie","Espagne",35.95,36.6,-6.5,-5.55),
("Nord du Portugal","Portugal",40.7,41.9,-9,-8.5),("Centre du Portugal","Portugal",38.6,39.7,-9.6,-9),("Algarve","Portugal",36.9,37.5,-9.1,-8.3),
("Nord du Maroc","Maroc",33.5,34.4,-7.7,-6.4),("Centre du Maroc","Maroc",31.3,32.6,-10,-9),("Sud du Maroc","Maroc",30.3,31,-10,-9.5)]
Z=10; N=256*2**Z
X=lambda lo:(lo+180)/360*N
Y=lambda la:(1-math.asinh(math.tan(math.radians(la)))/math.pi)/2*N
LO=lambda x:x/N*360-180
LA=lambda y:math.degrees(math.atan(math.sinh(math.pi*(1-2*y/N))))
U="https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg&TILEMATRIX=%d&TILECOL=%d&TILEROW=%d"
os.makedirs('tiles',exist_ok=True)
def tuile(c):
    f='tiles/%d_%d_%d.jpg'%(Z,*c)
    if not os.path.exists(f): subprocess.run(['curl','-s','-f','--retry','3','-o',f,U%(Z,*c)],check=True)
    return f
def photo(x0,y0,x1,y1):
    cs=[(x,y) for x in range(x0//256,x1//256+1) for y in range(y0//256,y1//256+1)]
    I=Image.new('RGB',((x1//256-x0//256+1)*256,(y1//256-y0//256+1)*256))
    with ThreadPoolExecutor(8) as p:
        for c,f in zip(cs,p.map(tuile,cs)): I.paste(Image.open(f),((c[0]-x0//256)*256,(c[1]-y0//256)*256))
    a,b=x0//256*256,y0//256*256; return I.crop((x0-a,y0-b,x1-a,y1-b))
def grand(m):   # plus grande étendue d'un seul tenant
    h,w=m.shape; vu=np.zeros(m.shape,bool); best=[]
    for s in range(0,h*w,37):
        i,j=divmod(s,w)
        if not m[i,j] or vu[i,j]: continue
        vu[i,j]=True; p=[(i,j)]; k=0
        while k<len(p):
            a,b=p[k]; k+=1
            for c,d in((a+1,b),(a-1,b),(a,b+1),(a,b-1)):
                if 0<=c<h and 0<=d<w and m[c,d] and not vu[c,d]: vu[c,d]=True; p.append((c,d))
        if len(p)>len(best): best=p
    r=np.zeros(m.shape,bool); q=np.array(best); r[q[:,0],q[:,1]]=True; return r
def simplifier(p,e):
    if len(p)<3: return p
    a,b=np.array(p[0]),np.array(p[-1]); q=np.array(p); d=b-a; n=np.hypot(*d)
    h=np.abs((q[:,0]-a[0])*d[1]-(q[:,1]-a[1])*d[0])/n if n else np.hypot(*(q-a).T)
    i=int(h.argmax()); return simplifier(p[:i+1],e)[:-1]+simplifier(p[i:],e) if h[i]>e else [p[0],p[-1]]
def cote(s):
    M=40; x0,x1,y0,y1=int(X(s[4])),int(X(s[5])),int(Y(s[3])),int(Y(s[2]))
    a=np.asarray(photo(x0-M,y0-M,x1+M,y1+M)).astype(int); r,g,b=a[...,0],a[...,1],a[...,2]
    mer=(b>r+28)&(b>g-4)&(r<115)
    # bouche les ports et les estuaires : la terre gagne 9 pixels, puis les rend
    I=Image.fromarray((~mer*255).astype('uint8')).filter(ImageFilter.MedianFilter(5)).filter(ImageFilter.MaxFilter(19)).filter(ImageFilter.MinFilter(19))
    m=grand(np.asarray(I)<128); m=~grand(~m)                # une seule mer, une seule terre
    f=np.asarray(Image.fromarray((m*255).astype('uint8')).filter(ImageFilter.GaussianBlur(3)))/255.
    f=f[M:-M,M:-M]; h,w=f.shape; L={}
    def lie(p,q): L.setdefault(p,[]).append(q); L.setdefault(q,[]).append(p)
    n=.5; t=lambda u,v:(n-u)/(v-u); P={}
    for i,j in zip(*np.nonzero((np.minimum.reduce([f[:-1,:-1],f[1:,:-1],f[:-1,1:],f[1:,1:]])<n)&(np.maximum.reduce([f[:-1,:-1],f[1:,:-1],f[:-1,1:],f[1:,1:]])>=n))):
        A,B,C,D=f[i,j],f[i,j+1],f[i+1,j+1],f[i+1,j]; p=[]
        for k,u,v,pt in((('h',i,j),A,B,lambda z:(j+z,i)),(('v',i,j+1),B,C,lambda z:(j+1,i+z)),(('h',i+1,j),D,C,lambda z:(j+z,i+1)),(('v',i,j),A,D,lambda z:(j,i+z))):
            if (u<n)!=(v<n): P[k]=pt(t(u,v)); p.append(k)
        for q in range(0,len(p)-1,2): lie(p[q],p[q+1])
    vu=set(); best=[]
    for d in sorted(L,key=lambda k:len(L[k])):
        if d in vu: continue
        c=[]
        while d is not None: vu.add(d); c.append(P[d]); d=next((q for q in L[d] if q not in vu),None)
        if len(c)>len(best): best=c
    return [[round(LA(y+y0),4),round(LO(x+x0),4)] for x,y in simplifier([(float(x),float(y)) for x,y in best],1.2)]
K=open('../../../shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt').read()
appli=[(float(a),float(b)) for a,b in re.findall(r'SurfSpotItem\("[^"]+",\s*(-?[\d.]+),\s*(-?[\d.]+)',K)]
out=[]
for s in S:
    c=cote(s); n=sum(s[2]<=a<s[3] and s[4]<=b<s[5] for a,b in appli)
    la=[p[0] for p in c]; lo=[p[1] for p in c]
    # photos nettes : tout l'écran autour du secteur (téléphone de 430 x 930)
    dx,dy=(X(max(lo))-X(min(lo)))/N,(Y(min(la))-Y(max(la)))/N
    z=max(8.4,min(9.3,math.log2(430/(256*dy)),math.log2(240/(256*dx))))
    cx,cy=(X(max(lo))+X(min(lo)))/2,(Y(min(la))+Y(max(la)))/2; k=2**(Z-z)
    T=[int((cx-275*k)//256),int((cx+275*k)//256),int((cy-470*k)//256),int((cy+530*k)//256)]
    with ThreadPoolExecutor(8) as p: list(p.map(tuile,[(x,y) for x in range(T[0],T[1]+1) for y in range(T[2],T[3]+1)]))
    out.append({'nom':s[0],'pays':s[1],'spots':n,'cote':c,'photos':T}); print(s[0],n,len(c),round(z,2),(T[1]-T[0]+1)*(T[3]-T[2]+1),flush=True)
json.dump(out,open('secteurs.json','w'),ensure_ascii=False,separators=(',',':'))
u={(x,y) for o in out for x in range(o['photos'][0],o['photos'][1]+1) for y in range(o['photos'][2],o['photos'][3]+1)}
print(len(u),'photos',sum(os.path.getsize('tiles/10_%d_%d.jpg'%c) for c in u)/1e6,'Mo')
# mêmes photos, plus légères, pour la page
os.makedirs('legeres',exist_ok=True)
for c in u:
    f='legeres/%d_%d.webp'%c
    if not os.path.exists(f): Image.open(tuile(c)).save(f,quality=52,method=4)
if len(sys.argv)>1:   # planche de contrôle
    from PIL import ImageDraw
    W=Image.new('RGB',(5*400,4*400))
    for i,(s,o) in enumerate(zip(S,out)):
        x0,x1,y0,y1=int(X(s[4])),int(X(s[5])),int(Y(s[3])),int(Y(s[2])); I=photo(x0,y0,x1,y1); ImageDraw.Draw(I).line([(X(b)-x0,Y(a)-y0) for a,b in o['cote']],fill='yellow',width=5); I.thumbnail((395,395)); W.paste(I,(i%5*400,i//5*400))
    W.save(sys.argv[1])
