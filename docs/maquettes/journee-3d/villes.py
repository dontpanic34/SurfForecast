# Données IGN d'une ville pour la 3D : photo, relief, bâtiments. Repère : x le long de la côte (négatif à droite face à la mer), z vers le large.
# Usage : python3 -I villes.py <clé>
import math,json,sys,os,urllib.request,urllib.parse
import numpy as np
from PIL import Image
Image.MAX_IMAGE_PIXELS=None
V={'montalivet':(45.3785,-1.16002,270),'soulac':(45.5140,-1.1300,305),'verdon':(45.5480,-1.0960,285)}
k=sys.argv[1];la,lo,face=V[k]
if len(sys.argv)>2: face=float(sys.argv[2])
mla=111320;mlo=111320*math.cos(math.radians(la));os.makedirs(k,exist_ok=True)
def get(u,f):
    if not os.path.exists(f): open(f,'wb').write(urllib.request.urlopen(u,timeout=100).read())
    return open(f,'rb').read()
R=1250; b=f"{la-R/mla},{lo-R/mlo},{la+R/mla},{lo+R/mlo}"
wms=lambda l,w,fmt,bb:f"https://data.geopf.fr/wms-r/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&LAYERS={l}&STYLES=&CRS=EPSG:4326&BBOX={bb}&WIDTH={w}&HEIGHT={w}&FORMAT={fmt}"
# photo en 4 morceaux de 2500 px (0,5 m)
im=Image.new('RGB',(5000,5000))
for i in(0,1):
    for j in(0,1):
        s=la+(0-j)*R/mla; w=lo+(i-1)*R/mlo; f=f'{k}/p{i}{j}.jpg'
        get(wms('ORTHOIMAGERY.ORTHOPHOTOS',2500,'image/jpeg',f"{s},{w},{s+R/mla},{w+R/mlo}"),f); im.paste(Image.open(f),(i*2500,j*2500))
im.save(f'{k}/tout.jpg',quality=90)
d=np.frombuffer(get(wms('ELEVATION.ELEVATIONGRIDCOVERAGE.HIGHRES',1000,'image/x-bil;bits=32',b),f'{k}/dem.bil'),'<f4')
print(k,'relief',d.size,d.min(),d.max())
feats=[]
for st in range(0,16000,4000):
    f=json.loads(get("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&TYPENAMES=BDTOPO_V3:batiment&OUTPUTFORMAT=application/json&SRSNAME=urn:ogc:def:crs:EPSG::4326"+f"&BBOX={b},urn:ogc:def:crs:EPSG::4326&COUNT=4000&STARTINDEX={st}",f'{k}/bat{st}.json'))['features'];feats+=f
    if len(f)<4000: break
json.dump(feats,open(f'{k}/bat.json','w'));print(k,'bâtiments',len(feats))
im.resize((900,900)).save(f'{k}/vue.jpg')
