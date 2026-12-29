# Ville en 3D à partir des données IGN de villes.py : photo redressée (côte droite), terrain, bâtiments, arbres. Une sortie JSON par ville.
# Usage : python3 -I geo2.py <clé> <recul en m : distance entre le pied de dune et l'eau>
import json,sys,array,base64,math,random,io
import numpy as np
from PIL import Image
Image.MAX_IMAGE_PIXELS=None
V={'montalivet':(45.3785,-1.16002,270,'Montalivet'),'soulac':(45.5140,-1.1300,305,'Soulac'),'verdon':(45.5480,-1.0960,285,'Le Verdon')}
k=sys.argv[1];la,lo,face,nom=V[k];RECUL=float(sys.argv[2]);face=float(sys.argv[3]) if len(sys.argv)>3 else face
R=1250.;K=1.6;mla=111320;mlo=mla*math.cos(math.radians(la))
F=math.radians(face);S=(math.sin(F),math.cos(F));D=(math.cos(F),-math.sin(F))   # S : vers le large ; D : vers la droite (x négatif)
EN=lambda x,z:(-x*D[0]+z*S[0],-x*D[1]+z*S[1])
XZ=lambda e,n:(-(e*D[0]+n*D[1]),e*S[0]+n*S[1])
dem=np.frombuffer(open(f'{k}/dem.bil','rb').read(),'<f4').reshape(1000,1000);dem=np.where(dem<-50,-1.,dem)
def dem_at(e,n):
    c=np.clip((np.asarray(e)+R)/(2*R)*1000-.5,0,998.99);r=np.clip((R-np.asarray(n))/(2*R)*1000-.5,0,998.99);ci,ri=c.astype(int),r.astype(int);fc,fr=c-ci,r-ri
    return (dem[ri,ci]*(1-fc)+dem[ri,ci+1]*fc)*(1-fr)+(dem[ri+1,ci]*(1-fc)+dem[ri+1,ci+1]*fc)*fr
# Le pied de la dune (ou de la promenade) : premier point au-dessus de 5 m en venant du large.
X=np.arange(-1000,1001,10.);Z=np.arange(500,-700,-2.);pied=[]
for x in X:
    h=dem_at(*EN(x,Z));i=np.where(h>5)[0];pied.append(Z[i[0]] if len(i) else np.nan)
pied=np.array(pied);ok=~np.isnan(pied);pied=np.interp(X,X[ok],pied[ok]);med=np.array([np.median(pied[max(0,i-9):i+10]) for i in range(len(X))])
w=np.exp(-np.arange(-12,13)**2/50.);w/=w.sum();c0=np.convolve(np.pad(med,12,'edge'),w,'valid')+RECUL
print(k,'pied de dune',med[::20].round().tolist())
off=lambda x:np.interp(x,X,c0)
# Photo 1800 x 550 m à 0,6 m
src=np.asarray(Image.open(f'{k}/tout.jpg')).astype(np.float32);PW,PH=3000,916
u,v=np.meshgrid((np.arange(PW)+.5)/PW,(np.arange(PH)+.5)/PH);x=900-1800*u;z=100-550*v;e,n=EN(x,z+off(x))
c=np.clip((e+R)*2-.5,0,4998.9);r=np.clip((R-n)*2-.5,0,4998.9);ci,ri=c.astype(int),r.astype(int);fc,fr=(c-ci)[...,None],(r-ri)[...,None]
im=((src[ri,ci]*(1-fc)+src[ri,ci+1]*fc)*(1-fr)+(src[ri+1,ci]*(1-fc)+src[ri+1,ci+1]*fc)*fr).astype(np.uint8);photo=Image.fromarray(im);photo.save(f'{k}/photo.jpg',quality=82);photo.resize((1500,458)).save(f'{k}/petit.jpg')
def height(x,z):
    x=np.clip(np.asarray(x,float),-990,990);z=np.asarray(z,float);zz=z+off(x);e,n=EN(x,zz)
    return np.maximum(0,dem_at(e,n))*K*np.clip((-z-25)/80,0,1)-.3
b64=lambda a:base64.b64encode(a.tobytes()).decode()
xs=np.array([math.copysign(abs(t)**1.35,t)*2100 for t in np.linspace(-1,1,256)]);zs=np.array([150-700*(i/139)**1.15 for i in range(140)])
gx,gz=np.meshgrid(xs,zs);terr=np.round(height(gx,gz)*100).astype('<i2')
pos=array.array('h');sh=array.array('B');nb=0;occ=set();rnd=random.Random(3)
def V3(x,y,z,s): pos.extend((int(round(x*10)),int(round(y*10)),int(round(z*10))));sh.append(s)
code=open('/home/user/SurfForecast/docs/maquettes/montalivet-3d/geo.py').read();exec(code[code.index('def area'):code.index('rnd=random')])
for f in json.load(open(f'{k}/bat.json')):
    for poly in f['geometry']['coordinates']:
        ring=[]
        for q in poly[0][:-1]:
            a,b=XZ((q[0]-lo)*mlo,(q[1]-la)*mla);ring.append((a,b-float(off(a))))
        if len(ring)<3: continue
        cx=sum(p[0] for p in ring)/len(ring);cz=sum(p[1] for p in ring)/len(ring)
        if abs(cx)>1000 or cz>-20 or cz<-460: continue
        pr=f['properties'];h=pr.get('hauteur') or (pr.get('nombre_d_etages') or 1)*3;base=float(height(cx,cz));top=base+max(2.5,h)*K
        for p in ring+[(cx,cz)]: occ.add((int(p[0]//8),int(p[1]//8)))
        t0=rnd.choice((228,238,246,252))
        for i in range(len(ring)):
            a,b=ring[i-1],ring[i];l=math.hypot(b[0]-a[0],b[1]-a[1]) or 1;s=max(1,int(t0*(.62+.38*abs((b[1]-a[1])/l))))
            for q,y in((a,base-1),(b,base-1),(b,top),(a,base-1),(b,top),(a,top)): V3(q[0],y,q[1],s)
        if len(ring)<=6:
            for i in range(len(ring)): a,b=ring[i-1],ring[i];V3(a[0],top,a[1],0);V3(b[0],top,b[1],0);V3(cx,top+2.6,cz,0)
        else:
            for t in ears(ring):
                for i in t: V3(ring[i][0],top,ring[i][1],0)
        nb+=1
tp=array.array('h');tc=array.array('B');nt=0
for x0 in np.arange(-890,890,10.5):
    for z0 in np.arange(-445,-60,10.5):
        xx=x0+rnd.uniform(-4,4);zz=z0+rnd.uniform(-4,4);px=im[min(PH-1,int((100-zz)/550*PH)),min(PW-1,int((900-xx)/1800*PW))];r,g,b=map(int,px)
        if not(r+g+b<290 and g>=r-4 and g>=b-6) or (int(xx//8),int(zz//8)) in occ: continue
        rad=rnd.uniform(3.2,5.4);hh=rnd.uniform(5,9);y=float(height(xx,zz));ring=[(xx+rad*math.cos(a*math.pi/3),zz+rad*math.sin(a*math.pi/3)) for a in range(6)]
        kk=rnd.uniform(.85,1.25);col=lambda s:tuple(max(0,min(255,int(c*kk*s+ad))) for c,ad in((r,8),(g,18),(b,8)))
        for i in range(6):
            a,bb=ring[i-1],ring[i];lit=.75+.45*max(0,math.cos((i-.5)*math.pi/3-1.0))
            for q,qy,s in((a,y+hh*.45,lit*.8),(bb,y+hh*.45,lit*.8),((xx,zz),y+hh,lit*1.35)): tp.extend((int(round(q[0]*10)),int(round(qy*10)),int(round(q[1]*10))));tc.extend(col(s))
        nt+=1
grid=np.round(np.concatenate([xs,zs])*10).astype('<i2')
json.dump(dict(nom=nom,nx=256,nz=140,grid=b64(grid),terr=b64(terr),bpos=b64(pos),bsh=b64(sh),tpos=b64(tp),tcol=b64(tc)),open(f'{k}/geo.json','w'))
import os;print(k,'bâtiments',nb,'arbres',nt,'json',os.path.getsize(f'{k}/geo.json')//1024,'Ko photo',os.path.getsize(f'{k}/photo.jpg')//1024,'Ko')
