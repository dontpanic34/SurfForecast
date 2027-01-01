# Télécharge les vignettes (187 px par degré) des composites Sentinel-2 2021 d'ESA WorldCover sur tout l'Atlantique.
import os,re,urllib.request,numpy as np,rasterio
from rasterio.enums import Resampling
from concurrent.futures import ThreadPoolExecutor
os.environ['GDAL_DISABLE_READDIR_ON_OPEN']='EMPTY_DIR'
B="https://esa-worldcover-s2.s3.eu-central-1.amazonaws.com/"
def liste(pref):
    r=[];t=None
    while True:
        u=B+"?list-type=2&prefix="+pref+("&continuation-token="+urllib.request.quote(t,safe='') if t else "")
        x=urllib.request.urlopen(u).read().decode(); r+=re.findall(r'<Key>([^<]+)</Key>',x); m=re.search(r'<NextContinuationToken>([^<]+)',x)
        if not m: return r
        t=m.group(1)
K=[]
def lat(l): return liste("rgbnir/2021/%s%02d/"%('N' if l>=0 else 'S',abs(l)))
with ThreadPoolExecutor(16) as p:
    for r in p.map(lat,range(-40,76)): K+=r
T=[]
for k in K:
    m=re.search(r'_([NS])(\d\d)([EW])(\d\d\d)_',k); la=int(m[2])*(1 if m[1]=='N' else -1); lo=int(m[4])*(1 if m[3]=='E' else -1)
    if -92<=lo<=22: T.append((k,la,lo))
print(len(T),flush=True)
def f(t):
    k,la,lo=t; o="cache/%d_%d.npy"%(la,lo)
    if os.path.exists(o): return
    for e in range(4):
        try:
            with rasterio.open("/vsicurl/"+B+k) as d:
                a=d.read(out_shape=(4,188,188),resampling=Resampling.average); np.save(o,a); return
        except Exception as x: err=x
    print(t,err,flush=True)
with ThreadPoolExecutor(24) as p:
    for i,_ in enumerate(p.map(f,T)):
        if i%500==0: print(i,flush=True)
print("fini")
