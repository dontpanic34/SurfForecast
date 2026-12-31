"""Photo aérienne IGN (BD ORTHO, WMS de la Géoplateforme, licence ouverte) en Lambert 93.
  python3 ortho.py <xmin> <ymin> <xmax> <ymax> <pas m> <sortie.jpg>"""
import sys, requests
x0, y0, x1, y1, r = map(float, sys.argv[1:6])
p = dict(SERVICE="WMS", VERSION="1.3.0", REQUEST="GetMap", LAYERS="ORTHOIMAGERY.ORTHOPHOTOS.BDORTHO", STYLES="", CRS="EPSG:2154",
         BBOX=f"{x0},{y0},{x1},{y1}", WIDTH=int((x1 - x0) / r), HEIGHT=int((y1 - y0) / r), FORMAT="image/jpeg")
q = requests.get("https://data.geopf.fr/wms-r", params=p, timeout=120); q.raise_for_status(); open(sys.argv[6], "wb").write(q.content); print(len(q.content), q.headers["content-type"])
