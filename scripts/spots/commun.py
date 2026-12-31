import re, json, os, time, urllib.request, urllib.parse, subprocess, numpy as np
import tempfile
# Lecture du catalogue et des couches de l'IGN (data.geopf.fr), avec un cache dans le dossier temporaire.
W=os.path.join(tempfile.gettempdir(),"spots_ign"); os.makedirs(W,exist_ok=True); REPO=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../.."))
KT="shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt"
def spots(rev=None):
    db=open(f"{REPO}/{KT}").read() if rev is None else subprocess.check_output(["git","-C",REPO,"show",f"{rev}:{KT}"]).decode()
    db=db[db.index('name = "France"'):]; db=db[:db.index("SurfCountryItem(")]
    o=[]
    for b in db.split('SurfSubRegionItem("')[1:]:
        r=b.split('"')[0]
        for n,a,l,d,c in re.findall(r'SurfSpotItem\("((?:[^"\\]|\\.)+)", *(-?[\d.]+), *(-?[\d.]+), *(\d+)\),?(.*)',b): o.append(dict(region=r,nom=n,lat=float(a),lon=float(l),face=int(d),note=c.strip(' /')))
    return o
def lire(u,corps=None):
    for k in range(6):
        try: return json.load(urllib.request.urlopen(urllib.request.Request(u,data=corps,headers={"Content-Type":"application/json"} if corps else {}),timeout=90))
        except (OSError,ValueError) as e: err=e; time.sleep(1.5*(k+1))
    raise err
def wfs(t,a,o,dy):
    f=f"{W}/{t}_{a:.5f}_{o:.5f}_{dy}.json"
    if os.path.exists(f): return json.load(open(f))
    dx=dy/np.cos(np.radians(a)); R=[]; i=0
    while True:
        F=lire("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&OUTPUTFORMAT=application/json&SRSNAME=EPSG:4326&COUNT=5000"
          f"&TYPENAMES=BDTOPO_V3:{t}&STARTINDEX={i}&BBOX={a-dy:.5f},{o-dx:.5f},{a+dy:.5f},{o+dx:.5f},urn:ogc:def:crs:EPSG::4326")["features"]
        R+=F
        if len(F)<5000: break
        i+=5000
    json.dump(R,open(f,"w")); return R
def ecart(a,b): return abs((a-b+180)%360-180)
KY=110574
def kx(a): return 111320*np.cos(np.radians(a))
