# Photos nettes (zoom 10) des secteurs hors de France, mer du large transparente.
import json,os,re,numpy as np,rasterio,math
from rasterio.enums import Resampling
from PIL import Image
from scipy import ndimage as nd
from concurrent.futures import ThreadPoolExecutor
import fonds as cuire
os.environ['GDAL_DISABLE_READDIR_ON_OPEN']='EMPTY_DIR'
Q=1500
def tuile(c):
    la,lo=c; f="cache/h_%d_%d.npy"%c
    if os.path.exists(f): return np.load(f)
    if not os.path.exists("cache/%d_%d.npy"%c): return np.zeros((4,Q,Q),np.uint16)
    n="%s%02d"%('N' if la>=0 else 'S',abs(la))
    u="/vsicurl/https://esa-worldcover-s2.s3.eu-central-1.amazonaws.com/rgbnir/2021/%s/ESA_WorldCover_10m_2021_v200_%s%s%03d_S2RGBNIR.tif"%(n,n,'E' if lo>=0 else 'W',abs(lo))
    with rasterio.open(u) as d: a=d.read(out_shape=(4,Q,Q),resampling=Resampling.average)
    np.save(f,a); return a
S=json.load(open('secteurs.json'))
LA=lambda y:math.degrees(math.atan(math.sinh(math.pi*(1-2*y/1024))))
def un(s):
    i,o=s
    x0,x1,y0,y1=o['photos']; x1+=1; y1+=1
    lo0,lo1=x0/1024*360-180,x1/1024*360-180; la0,la1=LA(y1),LA(y0)
    a0,a1,b0,b1=math.floor(la0),math.ceil(la1),math.floor(lo0),math.ceil(lo1)
    A=np.zeros((4,(a1-a0)*Q,(b1-b0)*Q),np.float32)
    for la in range(a0,a1):
        for lo in range(b0,b1): A[:,(a1-1-la)*Q:(a1-la)*Q,(lo-b0)*Q:(lo-b0+1)*Q]=tuile((la,lo))
    c0,c1=int((lo0-b0)*Q),int((lo1-b0)*Q); A=A[:,:,c0:c1]
    m=cuire.mer(A); x=cuire.ton(A); vide=A[3]<=0
    j=nd.distance_transform_edt(vide,return_distances=False,return_indices=True); x=x[j[0],j[1]]
    d=nd.distance_transform_edt(m); al=np.where(m,np.clip(1-(d-4)/34,0,1)*.85,1)*np.where(vide&m,np.clip(1-d/20,0,1),1)
    h,w=(y1-y0)*256,(x1-x0)*256; Y0,Y1=y0/1024,y1/1024
    P=lambda X:cuire.projeter(X,a0,a1,Q,Y0,Y1,h,w)
    im=Image.fromarray(np.uint8(np.clip(np.dstack([*(P(x[...,c]) for c in range(3)),P(al)]),0,1)*255+.5),'RGBA')
    n='secteur_%02d.webp'%i; im.save(n,quality=44,method=6,alpha_quality=60); print(i,o['nom'],im.size,os.path.getsize(n)//1000,flush=True)
    bg=Image.new('RGBA',im.size,(11,58,90,255)); bg.alpha_composite(im); bg=bg.convert('RGB'); bg.thumbnail((500,900)); return bg
L=[(i,o) for i,o in enumerate(S) if o['pays']!='France']
with ThreadPoolExecutor(3) as p: V=list(p.map(un,L))
W=Image.new('RGB',(5*505,2*905))
for k,v in enumerate(V): W.paste(v,(k%5*505,k//5*905))
W.save('vs.jpg')
