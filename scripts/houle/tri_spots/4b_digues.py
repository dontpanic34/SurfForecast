"""python3 4b_digues.py : spots à côté d'une digue, d'une jetée ou d'un brise-lames (BD TOPO de l'IGN, licence ouverte). Écrit abrites.json, lu par 5_tri.py.
Règle : 150 m d'ouvrage au moins à moins de 600 m du spot, dont un morceau avance de 100 m ou plus vers le large. Les épis ne comptent pas."""
import json, urllib.request, numpy as np
from concurrent.futures import ThreadPoolExecutor
from commun import spots
PILOTIS = {"La Salie", "Le Wharf"}   # le wharf de La Salie est sur pilotis : la houle passe dessous
OK = {"Digue", "Jetée", "Jetée de dérivation", "Brise-lames"}
def un(s):
    a, o = s["lat"], s["lon"]; L = []
    u = ("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&TYPENAMES=BDTOPO_V3:construction_lineaire&OUTPUTFORMAT=application/json&SRSNAME=EPSG:4326&COUNT=1000"
         f"&BBOX={a-.0085:.5f},{o-.012:.5f},{a+.0085:.5f},{o+.012:.5f},urn:ogc:def:crs:EPSG::4326")
    for k in range(4):
        try: d = json.load(urllib.request.urlopen(u, timeout=40)); break
        except OSError as e: err = e
    else: raise err
    for f in d["features"]:
        if f["properties"].get("nature_detaillee") not in OK: continue
        c = f["geometry"]["coordinates"]
        while isinstance(c[0][0], list): c = c[0]
        x = np.array([(p[0] - o) * 111320 * np.cos(np.radians(a)) for p in c]); y = np.array([(p[1] - a) * 110574 for p in c])
        k = np.r_[0, np.cumsum(np.hypot(np.diff(x), np.diff(y)))]; t = np.linspace(0, k[-1], max(2, int(k[-1] / 10))); x = np.interp(t, k, x); y = np.interp(t, k, y); r = np.hypot(x, y).min()
        if r < 600: b = np.radians(s["face"]); L.append((int(r), int(k[-1]), int((x * np.sin(b) + y * np.cos(b)).max())))
    return dict(m=min(x[0] for x in L), long=sum(x[1] for x in L), avance=max(x[2] for x in L)) if L else None
if __name__ == "__main__":
    S = spots()
    with ThreadPoolExecutor(6) as ex: R = {s["nom"]: r for s, r in zip(S, ex.map(un, S)) if r and s["nom"] not in PILOTIS and r["long"] >= 150 and r["avance"] >= 100}
    json.dump(R, open(__file__.rsplit("/", 1)[0] + "/abrites.json", "w"), ensure_ascii=False, indent=0); print(len(R), "spots :", ", ".join(R))
