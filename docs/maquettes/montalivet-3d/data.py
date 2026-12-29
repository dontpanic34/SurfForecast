# Photos aériennes IGN (Géoplateforme), tournées pour que le large soit en haut.
import math,os,urllib.request
from PIL import Image
os.makedirs('ign',exist_ok=True)
R=6378137; lat=45.3785; k=1/math.cos(math.radians(lat)); y=R*math.log(math.tan(math.pi/4+math.radians(lat)/2))
def photo(bbox,w,h,name):
    u=f"https://data.geopf.fr/wms-r/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&LAYERS=HR.ORTHOIMAGERY.ORTHOPHOTOS&STYLES=&CRS=EPSG:3857&BBOX={bbox}&WIDTH={w}&HEIGHT={h}&FORMAT=image/jpeg"
    open('ign/brut.jpg','wb').write(urllib.request.urlopen(u,timeout=90).read())
    Image.open('ign/brut.jpg').transpose(Image.ROTATE_270).save('ign/'+name,quality=88)
x=R*math.radians(-1.1565); photo(f"{x-350*k},{y-400*k},{x+350*k},{y+400*k}",1400,1600,'tourne.jpg')
x=R*math.radians(-1.16002); photo(f"{x-150*k},{y-2000*k},{x+2650*k},{y+2000*k}",1400,2000,'large_t.jpg')
import math,urllib.request,json,array
def get(u): return urllib.request.urlopen(u,timeout=120).read()
# relief : 401 x 281 points, x (nord négatif) et z (large positif) comme dans la maquette
lat0,shore=45.3785,-1.16002; mlat,mlon=111320,78200
lonW,lonE=shore-150/mlon, shore+2650/mlon; latS,latN=lat0-2000/mlat, lat0+2000/mlat
u=f"https://data.geopf.fr/wms-r/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap&LAYERS=ELEVATION.ELEVATIONGRIDCOVERAGE.HIGHRES&STYLES=&CRS=EPSG:4326&BBOX={latS},{lonW},{latN},{lonE}&WIDTH=280&HEIGHT=400&FORMAT=image/x-bil;bits=32"
b=get(u); open('ign/dem.bil','wb').write(b); a=array.array('f',b)
print(len(a), min(a), max(a))
feats=[]
for start in range(0,12000,4000):
    u=("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&TYPENAMES=BDTOPO_V3:batiment&OUTPUTFORMAT=application/json&SRSNAME=urn:ogc:def:crs:EPSG::4326"
       f"&BBOX={lat0-1100/mlat},{shore},{lat0+1100/mlat},{shore+1600/mlon},urn:ogc:def:crs:EPSG::4326&COUNT=4000&STARTINDEX={start}")
    f=json.loads(get(u))['features']; feats+=f
    if len(f)<4000: break
json.dump(feats,open('ign/bat.json','w'))
print(len(feats), feats[0]['geometry']['type'], feats[0]['geometry']['coordinates'][0][0][:2], feats[0]['properties'].get('hauteur'))
