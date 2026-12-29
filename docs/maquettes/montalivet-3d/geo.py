import json,array,base64,math,random
from PIL import Image
lat0,shore=45.3785,-1.16002; mlat,mlon=111320,78200; K=1.6   # hauteurs un peu accentuées
dem=array.array('f',open('ign/dem.bil','rb').read()); W,Hh=280,400   # colonnes : ouest→est ; lignes : nord→sud
def ground(x,z):
    c=min(W-1.001,max(0,(150-z)/2800*(W-1))); r=min(Hh-1.001,max(0,(x+2000)/4000*(Hh-1)))
    ci,ri=int(c),int(r); fc,fr=c-ci,r-ri
    g=lambda i,j: max(0,dem[j*W+i])
    return (g(ci,ri)*(1-fc)+g(ci+1,ri)*fc)*(1-fr)+(g(ci,ri+1)*(1-fc)+g(ci+1,ri+1)*fc)*fr
def height(x,z):  # z = celui de la maquette
    near=max(0,min(1,(398-abs(x))/98)); u=(2000-x)/4000
    zt=z+(u-.5)*80*(1-near)
    f=max(0,min(1,(-z-25)/80)); return ground(x,zt)*K*f-.3
def to_world(lon,lat):
    x=-(lat-lat0)*mlat; zt=(shore-lon)*mlon
    near=max(0,min(1,(398-abs(x))/98)); u=(2000-x)/4000
    return x, zt-(u-.5)*80*(1-near)
# grille du terrain
def b64(a): return base64.b64encode(a.tobytes()).decode()
xs=[math.copysign(abs(t)**1.35,t)*2100 for t in [i/255*2-1 for i in range(256)]]
zs=[150-2850*(i/219)**1.25 for i in range(220)]
terr=array.array('h')
for z in zs:
    for x in xs: terr.append(int(round(height(x,z)*100)))
grid=array.array('h',[int(round(v*10)) for v in xs]+[int(round(v*10)) for v in zs])
# bâtiments : x,y,z en décimètres + teinte (0 = toit, photo ; 1..255 = mur)
pos=array.array('h'); sh=array.array('B'); n=0
def v(x,y,z,s): pos.extend((int(round(x*10)),int(round(y*10)),int(round(z*10)))); sh.append(s)
def area(p): return sum(p[i-1][0]*p[i][1]-p[i][0]*p[i-1][1] for i in range(len(p)))/2
def inside(q,a,b,c):
    s=lambda p1,p2,p3:(p1[0]-p3[0])*(p2[1]-p3[1])-(p2[0]-p3[0])*(p1[1]-p3[1])
    d=(s(q,a,b),s(q,b,c),s(q,c,a)); return not(min(d)<0 and max(d)>0)
def ears(p):
    idx=list(range(len(p))); 
    if area(p)<0: idx.reverse()
    out=[]; guard=0
    while len(idx)>3 and guard<500:
        guard+=1
        for k in range(len(idx)):
            i,j,l=idx[k-1],idx[k],idx[(k+1)%len(idx)]
            a,b,c=p[i],p[j],p[l]
            if (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])<=0: continue
            if any(inside(p[m],a,b,c) for m in idx if m not in(i,j,l) and p[m]not in(a,b,c)): continue
            out.append((i,j,l)); idx.pop(k); break
        else: break
    if len(idx)==3: out.append(tuple(idx))
    return out
rnd=random.Random(3); occupied=set()
for f in json.load(open('ign/bat.json')):
    for poly in f['geometry']['coordinates']:
        ring=[to_world(c[0],c[1]) for c in poly[0][:-1]]
        if len(ring)<3: continue
        cx=sum(p[0] for p in ring)/len(ring); cz=sum(p[1] for p in ring)/len(ring)
        if abs(cx)>1000 or cz>-20 or cz<-1500: continue
        pr=f['properties']; h=pr.get('hauteur') or (pr.get('nombre_d_etages') or 1)*3
        base=height(cx,cz); top=base+max(2.5,h)*K
        for p in ring: occupied.add((int(p[0]//8),int(p[1]//8)))
        occupied.add((int(cx//8),int(cz//8)))
        tint=rnd.choice((228,238,246,252))
        for i in range(len(ring)):
            a,b=ring[i-1],ring[i]; dx,dz=b[0]-a[0],b[1]-a[1]; l=math.hypot(dx,dz) or 1
            s=max(1,int(tint*(.62+.38*abs(dz/l))))
            for q,y in ((a,base-1),(b,base-1),(b,top),(a,base-1),(b,top),(a,top)): v(q[0],y,q[1],s)
        if len(ring)<=6:   # toit à pans
            for i in range(len(ring)):
                a,b=ring[i-1],ring[i]
                v(a[0],top,a[1],0); v(b[0],top,b[1],0); v(cx,top+2.6,cz,0)
        else:
            for t in ears(ring):
                for i in t: v(ring[i][0],top,ring[i][1],0)
        n+=1
# arbres : là où la photo est vert sombre, près de la ville
img=Image.open('ign/large_t.jpg').convert('RGB'); IW,IH=img.size
tp=array.array('h'); tc=array.array('B'); nt=0
x=-750.0
while x<750:
    z=-1100.0
    while z<-70:
        xx=x+rnd.uniform(-4,4); zz=z+rnd.uniform(-4,4); z+=9.5
        u=(2000-xx)/4000; near=max(0,min(1,(398-abs(xx))/98)); zt=zz+(u-.5)*80*(1-near)
        r,g,b=img.getpixel((min(IW-1,max(0,int(u*IW))),min(IH-1,max(0,int((150-zt)/2800*IH)))))
        if not (r+g+b<290 and g>=r-4 and g>=b-6): continue
        if (int(xx//8),int(zz//8)) in occupied: continue
        rad=rnd.uniform(3.2,5.4); hh=rnd.uniform(5,9); y=height(xx,zz)
        ring=[(xx+rad*math.cos(a*math.pi/3),zz+rad*math.sin(a*math.pi/3)) for a in range(6)]
        k=rnd.uniform(.85,1.25); col=lambda s:tuple(min(255,int(c*k*s+add)) for c,add in ((r,8),(g,18),(b,8)))
        for i in range(6):
            a,bb=ring[i-1],ring[i]; lit=.75+.45*max(0,math.cos((i-.5)*math.pi/3-1.0))
            for q,qy,s in ((a,y+hh*.45,lit*.8),(bb,y+hh*.45,lit*.8),((xx,zz),y+hh,lit*1.35),(a,y+hh*.45,lit*.55),((xx,zz),y,lit*.4),(bb,y+hh*.45,lit*.55)):
                tp.extend((int(round(q[0]*10)),int(round(qy*10)),int(round(q[1]*10)))); tc.extend(col(s))
        nt+=1
    x+=9.5
json.dump(dict(nx=256,nz=220,grid=b64(grid),terr=b64(terr),bpos=b64(pos),bsh=b64(sh),tpos=b64(tp),tcol=b64(tc)),open('geo.json','w'))
print('bâtiments',n,'sommets',len(sh),'arbres',nt)
