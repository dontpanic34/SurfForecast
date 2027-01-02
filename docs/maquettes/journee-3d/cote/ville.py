# Une « ville » 3D pour un spot : photo redressée (rivage droit), relief, bâtiments (France) et arbres, au format d'app/src/main/assets/villes.
# Usage : python -I ville.py spots.json sortie/ <numéro du spot>
# Images : IGN (France) ; ailleurs Sentinel-2 (10 m) et relief Copernicus GLO-30, tous deux sur AWS.
import sys,os,json,math,io,re,array,base64,random,unicodedata,time,urllib.request
import numpy as np
from PIL import Image
os.environ.update(GDAL_DISABLE_READDIR_ON_OPEN='EMPTY_DIR',AWS_NO_SIGN_REQUEST='YES',CURL_CA_BUNDLE='/root/.ccr/ca-bundle.crt',GDAL_HTTP_MAX_RETRY='3',GDAL_HTTP_RETRY_DELAY='3',GDAL_HTTP_TIMEOUT='60',VSI_CACHE='TRUE')
import rasterio
from rasterio.warp import reproject,Resampling,transform_bounds
from rasterio.windows import from_bounds
from rasterio.transform import from_origin
Image.MAX_IMAGE_PIXELS=None
UA={'User-Agent':'surf-scene-builder/1.0'}
def cle(n): return re.sub(r'[^a-z0-9]+','_',unicodedata.normalize('NFD',n.lower()).encode('ascii','ignore').decode()).strip('_')
def http(u,data=None):
    for i in range(4):
        try: return urllib.request.urlopen(urllib.request.Request(u,data=data,headers={**UA,'Content-Type':'application/json'}),timeout=100).read()
        except Exception as e:
            if i==3: raise
            time.sleep(3*(i+1))

# ---- Grilles locales en mètres autour d'un point (ligne 0 au nord)
def grille(la,lo,R,pas): n=int(2*R/pas); return f'+proj=aeqd +lat_0={la} +lon_0={lo} +units=m +datum=WGS84',from_origin(-R,R,pas,pas),n
def lire(url,la,lo,R,pas,bandes=(1,),mode=Resampling.bilinear):
    crs,tr,n=grille(la,lo,R,pas); out=np.zeros((len(bandes),n,n),'float32')
    with rasterio.open(url) as s:
        b=transform_bounds(crs,s.crs,-R-50,-R-50,R+50,R+50)
        w=from_bounds(*b,s.transform).round_offsets().round_lengths()
        a=s.read(list(bandes),window=w,boundless=True,fill_value=0)
        for i in range(len(bandes)):
            reproject(a[i].astype('float32'),out[i],src_transform=s.window_transform(w),src_crs=s.crs,dst_transform=tr,dst_crs=crs,resampling=mode)
    return out

def scene(la,lo,R,nuages=8):
    "La meilleure image Sentinel-2 récente, sans nuage sur la zone."
    d=R/111320
    q=dict(collections=['sentinel-2-l2a'],bbox=[lo-d/math.cos(math.radians(la)),la-d,lo+d/math.cos(math.radians(la)),la+d],datetime='2023-05-01T00:00:00Z/2026-10-01T00:00:00Z',
           query={'eo:cloud_cover':{'lt':nuages},'s2:nodata_pixel_percentage':{'lt':90}},limit=100)
    f=json.loads(http('https://earth-search.aws.element84.com/v1/search',json.dumps(q).encode()))['features']
    # Été d'abord (soleil haut), puis le moins de nuages.
    f.sort(key=lambda x:(int(x['properties']['datetime'][5:7]) not in (5,6,7,8,9),x['properties']['eo:cloud_cover']))
    for x in f[:60]:
        a=x['assets']
        try:
            scl=lire(a['scl']['href'],la,lo,4100,40,mode=Resampling.nearest)[0]
        except Exception: continue
        if np.mean(scl==0)<.01 and np.mean(np.isin(scl,[3,8,9,10]))<.03: return x
    if nuages<60: return scene(la,lo,R,60)
    raise RuntimeError('pas d’image sans nuage')

def flou(a,s):
    k=np.exp(-np.arange(-3*s,3*s+1)**2/(2.*s*s));k/=k.sum()
    for ax in(0,1): a=np.apply_along_axis(lambda v:np.convolve(np.pad(v,len(k)//2,'edge'),k,'valid'),ax,a)
    return a

def etiquettes(m):
    "Composantes connexes d'un masque (par segments de ligne, union-find)."
    par=[];runs=[]
    def f(i):
        while par[i]!=i: par[i]=par[par[i]];i=par[i]
        return i
    prev=[]
    for r in range(m.shape[0]):
        d=np.diff(np.concatenate([[0],m[r].view(np.int8),[0]]));cur=[]
        for a,b in zip(np.where(d==1)[0],np.where(d==-1)[0]):
            i=len(par);par.append(i);cur.append((a,b,i));runs.append((r,a,b,i))
            for c,e,j in prev:
                if c<b and a<e: par[f(j)]=f(i)
        prev=cur
    lab=np.zeros(m.shape,int);taille={}
    for r,a,b,i in runs: j=f(i)+1;lab[r,a:b]=j;taille[j]=taille.get(j,0)+b-a
    return lab,taille

def rivage(x,la,lo,face):
    "Le point du rivage le plus proche du spot, côté large, et la direction vers laquelle il regarde (d'après l'eau vue par le satellite)."
    R,pas=4000,10; a=x['assets']
    g=lire(a['green']['href'],la,lo,R,pas)[0];n=lire(a['nir']['href'],la,lo,R,pas)[0]
    eau=((g-n)/(g+n+1e-6)>0.02)|((n<250)&(g<600))    # le large profond est sombre dans les deux bandes
    f=flou(eau.astype('float32'),2)>.5
    lab,t=etiquettes(f)
    gros=[k for k,v in t.items() if v*pas*pas>1.5e6] or [max(t,key=t.get)]
    mer=np.isin(lab,gros)
    s=flou(mer.astype('float32'),18)
    gy,gx=np.gradient(s);gn=-gy                       # vers le nord
    bord=(~mer)&(np.roll(mer,1,0)|np.roll(mer,-1,0)|np.roll(mer,1,1)|np.roll(mer,-1,1))
    bord[:3]=bord[-3:]=False;bord[:,:3]=bord[:,-3:]=False
    r,c=np.where(bord)
    E=(c+.5)*pas-R;N=R-(r+.5)*pas
    az=np.degrees(np.arctan2(gx[r,c],gn[r,c]))%360
    ec=np.abs((az-face+180)%360-180)
    for tol in(60,100,181):
        i=np.where(ec<=tol)[0]
        if len(i): break
    d=np.hypot(E,N)[i]+ec[i]*6
    j=i[np.argmin(d)]
    pres=np.where((np.hypot(E-E[j],N-N[j])<600)&(ec<100))[0]
    if not len(pres): pres=np.array([j])
    v=np.exp(1j*np.radians(az[pres])).mean()
    return E[j],N[j],float(np.degrees(np.angle(v))%360),float(abs(v)),float(np.hypot(E[j],N[j])),float(ec[j]),eau

code=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../montalivet-3d/geo.py')).read();exec(code[code.index('def area'):code.index('rnd=random')])

def cadre(face,la,lo,c0):
    "Cap (degrés), centre et recul du rivage tous les 10 m de -1000 à 1000 : le repère de la photo (lu par PhotoNette.kt)."
    return dict(f=round(float(face),2),la=round(float(la),6),lo=round(float(lo),6),c=[round(float(v),1) for v in c0])

def repere(face):
    F=math.radians(face);S=(math.sin(F),math.cos(F));D=(math.cos(F),-math.sin(F))
    return lambda x,z:(-x*D[0]+z*S[0],-x*D[1]+z*S[1])

def altitude(dem,R):
    def dem_at(e,n):
        c=np.clip((np.asarray(e)+R)/(2*R)*1000-.5,0,998.99);r=np.clip((R-np.asarray(n))/(2*R)*1000-.5,0,998.99);ci,ri=c.astype(int),r.astype(int);fc_,fr_=c-ci,r-ri
        return (dem[ri,ci]*(1-fc_)+dem[ri,ci+1]*fc_)*(1-fr_)+(dem[ri+1,ci]*(1-fc_)+dem[ri+1,ci+1]*fc_)*fr_
    return dem_at

def recul(dem_at,EN,eau,fr,R=1250.):
    "Le rivage le long de la côte, lissé : (abscisses, recul en mètres, courbure)."
    X=np.arange(-1000,1001,10.);Z=np.arange(400,-600,-4.);bord=[]
    for xx_ in X:
        e,n=EN(xx_,Z)
        if fr: terre=dem_at(e,n)>1.8                   # repère fixe (haute mer), indépendant de la marée de la photo
        else:
            c=np.clip(((e+R)/5).astype(int),0,eau.shape[1]-1);r=np.clip(((R-n)/5).astype(int),0,eau.shape[0]-1)
            terre=~eau[r,c]
        # premier morceau de terre d'au moins 40 m
        i=np.where(np.convolve(terre.astype(int),np.ones(10,int),'valid')>=9)[0]
        bord.append(Z[i[0]] if len(i) else np.nan)
    bord=np.array(bord);ok=~np.isnan(bord)
    if not ok.any(): bord[:]=0;ok[:]=True
    bord=np.interp(X,X[ok],bord[ok]);med=np.array([np.median(bord[max(0,i-9):i+10]) for i in range(len(X))])
    w_=np.exp(-np.arange(-12,13)**2/50.);w_/=w_.sum();c0=np.convolve(np.pad(med,12,'edge'),w_,'valid')
    courbure=float(np.ptp(c0[20:-20]))
    return X,c0,courbure

def borne(X,c0):
    # Redressement borné : au-delà, la photo se déforme (caps, presqu'îles).
    m=len(X)//2
    for sens in(1,-1):
        for i in range(m+sens,len(X) if sens>0 else -1,sens): c0[i]=np.clip(c0[i],c0[i-sens]-3,c0[i-sens]+3)
    c0=c0[m]+np.clip(c0-c0[m],-130,130)
    return c0

def redresser(src,R,EN,off,PW,PH):
    "La photo dans le repère de la vue : x le long de la côte (900 à -900 m), z de 100 à -450 m (PhotoNette.kt fait le même calcul)."
    W=src.shape[0];res=W/(2*R)
    u,v=np.meshgrid((np.arange(PW)+.5)/PW,(np.arange(PH)+.5)/PH);px_=900-1800*u;pz=100-550*v;e,n=EN(px_,pz+off(px_))
    c=np.clip((e+R)*res-.5,0,W-1.001);r=np.clip((R-n)*res-.5,0,W-1.001);ci,ri=c.astype(int),r.astype(int);fc_,fr_=(c-ci)[...,None],(r-ri)[...,None]
    return np.clip((src[ri,ci]*(1-fc_)+src[ri,ci+1]*fc_)*(1-fr_)+(src[ri+1,ci]*(1-fc_)+src[ri+1,ci+1]*fc_)*fr_,0,255).astype(np.uint8)

def ign(la1,lo1,R=1250.):
    "Photo (3200 px de côté) et relief (1000 px) de l'IGN autour d'un point."
    mla=111320;mlo=mla*math.cos(math.radians(la1))
    w=1600;src=Image.new('RGB',(2*w,2*w))
    for i in(0,1):
        for j in(0,1):
            s=la1-j*R/mla;ww=lo1+(i-1)*R/mlo
            u=f"https://data.geopf.fr/wms-r/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&LAYERS=ORTHOIMAGERY.ORTHOPHOTOS&STYLES=&CRS=EPSG:4326&BBOX={s},{ww},{s+R/mla},{ww+R/mlo}&WIDTH={w}&HEIGHT={w}&FORMAT=image/jpeg"
            src.paste(Image.open(io.BytesIO(http(u))).convert('RGB'),(i*w,j*w))
    u=f"https://data.geopf.fr/wms-r/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&LAYERS=ELEVATION.ELEVATIONGRIDCOVERAGE.HIGHRES&STYLES=&CRS=EPSG:4326&BBOX={la1-R/mla},{lo1-R/mlo},{la1+R/mla},{lo1+R/mlo}&WIDTH=1000&HEIGHT=1000&FORMAT=image/x-bil;bits=32"
    dem=np.frombuffer(http(u),'<f4').reshape(1000,1000)
    return np.asarray(src).astype(np.float32),np.where(dem<-50,-1.,dem)

_p=os.path.join(os.path.dirname(os.path.abspath(__file__)),'points.json');POINTS=json.load(open(_p)) if os.path.exists(_p) else {}
def fabrique(spot,dossier,leger=True):
    k=cle(spot['nom']);fr=spot['pays']=='France';la,lo,face0=spot['lat'],spot['lon'],spot['face']
    pt=POINTS.get(spot['nom'],{});la,lo=pt.get('lat',la),pt.get('lon',lo)     # la plage de surf, quand le point de la base tombe à côté
    d=f'{dossier}/{k}';os.makedirs(d,exist_ok=True)
    x=scene(la,lo,4000)
    E0,N0,face,coh,dist,ecart,_=rivage(x,la,lo,face0)
    if 'centre' in pt:                                # même endroit qu'avant, seul le cap change (celui du spot)
        E0=(pt['centre'][1]-lo)*111320*math.cos(math.radians(la));N0=(pt['centre'][0]-la)*111320;face=face0
    if 'cap' in pt: face=pt['cap']                    # cap repris de la pente du rivage (affiche `pente` d'info.json), relu à l'œil
    la1=la+N0/111320;lo1=lo+E0/(111320*math.cos(math.radians(la)))
    R=1250.;K=1.6;mla=111320;mlo=mla*math.cos(math.radians(la1))
    F=math.radians(face);S=(math.sin(F),math.cos(F));D=(math.cos(F),-math.sin(F))
    EN=repere(face)
    XZ=lambda e,n:(-(e*D[0]+n*D[1]),e*S[0]+n*S[1])
    bb=f"{la1-R/mla},{lo1-R/mlo},{la1+R/mla},{lo1+R/mlo}"
    # ---- photo source sur la grille locale, ligne 0 au nord
    if fr:
        src,dem=ign(la1,lo1,R)
    else:
        dn=np.stack([lire(x['assets'][b]['href'],la1,lo1,R,2.5,mode=Resampling.cubic)[0] for b in('red','green','blue')],axis=2)
        p_=x['properties']
        if not p_.get('earthsearch:boa_offset_applied') and float(p_.get('s2:processing_baseline','0') or 0)>=4: dn=dn-1000
        src=(255*np.clip(dn/10000/.55,0,1)**(1/1.8)).astype(np.float32)
        dem=np.zeros((1000,1000),'float32')
        for a_,b_ in {(math.floor(la1+i*R/mla),math.floor(lo1+j*R/mlo)) for i in(-1,1) for j in(-1,1)}:
            t=f"Copernicus_DSM_COG_10_{'N' if a_>=0 else 'S'}{abs(a_):02d}_00_{'E' if b_>=0 else 'W'}{abs(b_):03d}_00_DEM"
            try: v=lire(f'/vsicurl/https://copernicus-dem-30m.s3.amazonaws.com/{t}/{t}.tif',la1,lo1,R,2.5)[0]
            except rasterio.errors.RasterioIOError: continue
            dem=np.where(v!=0,v,dem)
    W=src.shape[0];res=W/(2*R)
    dem_at=altitude(dem,R)
    # ---- le rivage le long de la côte : premier point à terre en venant du large
    a=x['assets']
    g_=lire(a['green']['href'],la1,lo1,R,5)[0];n_=lire(a['nir']['href'],la1,lo1,R,5)[0]
    eau=flou((((g_-n_)/(g_+n_+1e-6)>0.02)|((n_<250)&(g_<600))).astype('float32'),2)>.5
    X,c0,courbure=recul(dem_at,EN,eau,fr)
    pente=float(np.degrees(np.arctan(np.polyfit(X[60:141],c0[60:141],1)[0])))      # rivage de travers dans l'image, sur 800 m au centre
    c0=borne(X,c0);off=lambda x:np.interp(x,X,c0)
    PW,PH=3000,916
    im=redresser(src,R,EN,off,PW,PH)
    photo=Image.fromarray(im)
    taille=((2000,611) if leger else (3000,916)) if fr else (900,275)
    photo.resize(taille,Image.LANCZOS).save(f'{d}/photo.jpg',quality=70 if fr and leger else 82)
    hmax=float(np.percentile(dem,99.5))
    def height(x,z):
        x=np.clip(np.asarray(x,float),-990,990);z=np.asarray(z,float);zz=z+off(x);e,n=EN(x,zz)
        h=np.maximum(0,dem_at(e,n))*K
        if hmax*K>45: h=45*np.tanh(h/45)              # falaises et collines tassées : la caméra reste au-dessus
        return h*np.clip((-z-25)/80,0,1)-.3
    b64=lambda a:base64.b64encode(a.tobytes()).decode()
    xs=np.array([math.copysign(abs(t)**1.35,t)*2100 for t in np.linspace(-1,1,256)]);zs=np.array([150-700*(i/139)**1.15 for i in range(140)])
    gx,gz=np.meshgrid(xs,zs);terr=np.round(height(gx,gz)*100).astype('<i2')
    pos=array.array('h');sh=array.array('B');nb=0;occ=set();rnd=random.Random(3)
    def V3(x,y,z,s): pos.extend((int(round(x*10)),int(round(y*10)),int(round(z*10))));sh.append(s)
    feats=[]
    if fr:
        for st in range(0,16000,4000):
            f=json.loads(http("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&TYPENAMES=BDTOPO_V3:batiment&OUTPUTFORMAT=application/json&SRSNAME=urn:ogc:def:crs:EPSG::4326"+f"&BBOX={bb},urn:ogc:def:crs:EPSG::4326&COUNT=4000&STARTINDEX={st}"))['features']
            feats+=f
            if len(f)<4000: break
    lim=2500 if leger else 10**9
    cand=[]
    for f in feats:
        for poly in (f['geometry']['coordinates'] if f['geometry']['type']=='MultiPolygon' else [f['geometry']['coordinates']]):
            ring=[]
            for q in poly[0][:-1]:
                a_,b_=XZ((q[0]-lo1)*mlo,(q[1]-la1)*mla);ring.append((a_,b_-float(off(a_))))
            if len(ring)<3: continue
            cx=sum(p[0] for p in ring)/len(ring);cz=sum(p[1] for p in ring)/len(ring)
            if abs(cx)>1000 or cz>-20 or cz<-460: continue
            cand.append((abs(cx)+abs(cz+200)*2,len(cand),ring,cx,cz,f['properties']))
    # version légère : les bâtiments les plus proches du centre de la vue
    for _,_,ring,cx,cz,pr in sorted(cand)[:lim]:
        h=pr.get('hauteur') or (pr.get('nombre_d_etages') or 1)*3;base=float(height(cx,cz));top=base+max(2.5,h)*K
        for p in ring+[(cx,cz)]: occ.add((int(p[0]//8),int(p[1]//8)))
        t0=rnd.choice((228,238,246,252))
        for i in range(len(ring)):
            a_,b_=ring[i-1],ring[i];l=math.hypot(b_[0]-a_[0],b_[1]-a_[1]) or 1;s=max(1,int(t0*(.62+.38*abs((b_[1]-a_[1])/l))))
            for q,y in((a_,base-1),(b_,base-1),(b_,top),(a_,base-1),(b_,top),(a_,top)): V3(q[0],y,q[1],s)
        if len(ring)<=6:
            for i in range(len(ring)): a_,b_=ring[i-1],ring[i];V3(a_[0],top,a_[1],0);V3(b_[0],top,b_[1],0);V3(cx,top+2.6,cz,0)
        else:
            for t in ears(ring):
                for i in t: V3(ring[i][0],top,ring[i][1],0)
        nb+=1
    tp=array.array('h');tc=array.array('B');nt=0;pas=13. if leger else 10.5
    for x0 in np.arange(-890,890,pas):
        for z0 in np.arange(-445,-60,pas):
            xx=x0+rnd.uniform(-4,4);zz=z0+rnd.uniform(-4,4);px=im[min(PH-1,int((100-zz)/550*PH)),min(PW-1,int((900-xx)/1800*PW))];r_,g2,b2=map(int,px)
            if not(r_+g2+b2<(290 if fr else 240) and g2>=r_-4 and g2>=b2-6) or (int(xx//8),int(zz//8)) in occ: continue
            rad=rnd.uniform(3.2,5.4);hh=rnd.uniform(5,9);y=float(height(xx,zz))
            if y<.5: continue
            ring=[(xx+rad*math.cos(a_*math.pi/3),zz+rad*math.sin(a_*math.pi/3)) for a_ in range(6)]
            kk=rnd.uniform(.85,1.25);col=lambda s:tuple(max(0,min(255,int(c_*kk*s+ad))) for c_,ad in((r_,8),(g2,18),(b2,8)))
            for i in range(6):
                a_,bb_=ring[i-1],ring[i];lit=.75+.45*max(0,math.cos((i-.5)*math.pi/3-1.0))
                for q,qy,s in((a_,y+hh*.45,lit*.8),(bb_,y+hh*.45,lit*.8),((xx,zz),y+hh,lit*1.35)): tp.extend((int(round(q[0]*10)),int(round(qy*10)),int(round(q[1]*10))));tc.extend(col(s))
            nt+=1
    grid=np.round(np.concatenate([xs,zs])*10).astype('<i2')
    geo=dict(nom=spot['nom'],nx=256,nz=140,grid=b64(grid),terr=b64(terr),bpos=b64(pos),bsh=b64(sh),tpos=b64(tp),tcol=b64(tc))
    if fr: geo['cadre']=cadre(face,la1,lo1,c0)         # de quoi redresser à nouveau la photo, sur le téléphone, avec des images plus fines
    geo['img']='data:image/jpeg;base64,'+base64.b64encode(open(f'{d}/photo.jpg','rb').read()).decode()
    texte=json.dumps(geo,ensure_ascii=False)
    if fr: texte=texte.replace(json.dumps(geo['cadre']),json.dumps(geo['cadre'],separators=(',',':')))
    js=f'{dossier}/{k}.js';open(js+'.tmp','w').write('VILLES.'+k+'='+texte+';');os.replace(js+'.tmp',js)
    doute=[]
    def part_eau(zmin,zmax):
        gx_,gz_=np.meshgrid(np.arange(-800,801,20.),np.arange(zmin,zmax,10.));e,n=EN(gx_,gz_+off(gx_))
        c=np.clip(((e+R)/5).astype(int),0,eau.shape[1]-1);r=np.clip(((R-n)/5).astype(int),0,eau.shape[0]-1);return float(eau[r,c].mean())
    devant,derriere=part_eau(50,100),part_eau(-450,-100)
    if not fr and devant<.6: doute.append('pas assez d’eau devant')
    if derriere>.3: doute.append('eau derrière la plage (estuaire, baie ou presqu’île)')
    if dist>1500: doute.append(f'rivage à {dist/1000:.1f} km du point du spot')
    if ecart>50: doute.append(f'orientation {round(face)}° loin de celle de la base {face0}°')
    if coh<.75: doute.append('côte très découpée')
    if courbure>150: doute.append(f'côte courbe ({round(courbure)} m), photo redressée')
    if hmax>60: doute.append(f'relief de {round(hmax)} m tassé')
    info=dict(cle=k,nom=spot['nom'],pays=spot['pays'],face=round(face),face_base=face0,lat=round(la1,5),lon=round(lo1,5),dist=round(dist),courbure=round(courbure),pente=round(pente),
              relief=round(hmax),batiments=nb,arbres=nt,ko=os.path.getsize(js)//1024,photo_ko=os.path.getsize(f'{d}/photo.jpg')//1024,image=x['id'],doute=doute)
    json.dump(info,open(f'{d}/info.json','w'),ensure_ascii=False)
    for f_ in os.listdir(d):
        if f_ not in('photo.jpg','info.json'): os.remove(f'{d}/{f_}')
    return info
if __name__=='__main__':
    spots=json.load(open(sys.argv[1]))
    print(fabrique(spots[int(sys.argv[3])],sys.argv[2],leger=len(sys.argv)<5))
