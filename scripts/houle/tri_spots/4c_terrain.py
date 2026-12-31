"""python3 4c_terrain.py <dossier travail> : exposition, forme de la côte, dune et terrain derrière la plage, mesurés sur les données de l'IGN.
BD TOPO (limite terre-mer « plus hautes eaux », végétation, bâtiments) et RGE ALTI, licence ouverte. Écrit terrain.json. Reprend où il s'est arrêté.

Seuils (seuils4.json), fixés avant de regarder le tri :
- exposition : 10° (demande du propriétaire). Mesurée sur 1,2 km de côte (600 m de chaque côté) ; aussi sur 600 m et 2,4 km pour contrôle.
- creux : écart maximal entre la côte et la corde tendue entre deux points à 1 km de chaque côté. Vers la terre = anse, vers la mer = pointe.
  50 m : un arc de 50 m de creux sur 2 km tourne de 11° d'un bout à l'autre, donc la même exigence que 10° d'exposition. Au-dessus des festons
  de sable ordinaires (quelques dizaines de mètres) et de la précision du trait (3 m).
- dune : 5 m sur la crête (la plus haute altitude à moins de 300 m derrière le trait, médiane de 9 profils sur 800 m). Un obstacle abrite sur
  environ 10 fois sa hauteur : 5 m de plus = environ 50 m de plus de zone abritée, l'ordre de grandeur de la zone où l'on surfe près du bord.
- derrière : part du terrain à moins de 500 m en forêt, en ville ou ouvert. Différent si le type principal change et que sa part change d'un tiers."""
import sys, os, json, time, urllib.request, numpy as np
from concurrent.futures import ThreadPoolExecutor
from matplotlib.path import Path
from commun import spots, ecart

def lire(u, corps=None):
    for k in range(5):
        try: return json.load(urllib.request.urlopen(urllib.request.Request(u, data=corps, headers={"Content-Type": "application/json"} if corps else {}), timeout=90))
        except (OSError, ValueError) as e: err = e; time.sleep(1.5 * (k + 1))
    raise err

def wfs(t, a, o, dy):
    """Tous les objets d'un type autour d'un point, page par page, en mètres par rapport au point."""
    dx = dy / np.cos(np.radians(a)); R = []; i = 0; kx, ky = 111320 * np.cos(np.radians(a)), 110574
    while True:
        F = lire("https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&OUTPUTFORMAT=application/json&SRSNAME=EPSG:4326&COUNT=5000"
                 f"&TYPENAMES=BDTOPO_V3:{t}&STARTINDEX={i}&BBOX={a-dy:.5f},{o-dx:.5f},{a+dy:.5f},{o+dx:.5f},urn:ogc:def:crs:EPSG::4326")["features"]
        for f in F:
            def plat(c): return [c] if isinstance(c[0][0], (int, float)) else [y for x in c for y in plat(x)]
            for c in plat(f["geometry"]["coordinates"])[:None if t != "batiment" else 1]:
                c = np.array(c)[:, :2]; R.append((f["properties"], np.c_[(c[:, 0] - o) * kx, (c[:, 1] - a) * ky]))
        if len(F) < 5000: return R
        i += 5000

def dense(c, pas=10):
    k = np.r_[0, np.cumsum(np.hypot(*np.diff(c, axis=0).T))]; t = np.arange(0, k[-1], pas)
    return np.c_[np.interp(t, k, c[:, 0]), np.interp(t, k, c[:, 1])]

def cote(s):
    """La ligne de haut de plage qui passe devant le spot (lignes raboutées, petits îlots et flaques écartés)."""
    L = [c for p, c in wfs("limite_terre_mer", s["lat"], s["lon"], .035) if p["niveau"] == "Plus hautes eaux" and len(c) > 1]
    fermee = lambda c: np.hypot(*(c[0] - c[-1])) < 1
    lon = lambda c: np.hypot(*np.diff(c, axis=0).T).sum()
    L = [c for c in L if not (fermee(c) and lon(c) < 3000)]; fini = []
    while L:
        c = L.pop()
        while not fermee(c):
            for i, d in enumerate(L):
                if fermee(d): continue
                if np.hypot(*(c[-1] - d[0])) < 2: c = np.r_[c, d[1:]]
                elif np.hypot(*(c[-1] - d[-1])) < 2: c = np.r_[c, d[::-1][1:]]
                elif np.hypot(*(c[0] - d[-1])) < 2: c = np.r_[d, c[1:]]
                elif np.hypot(*(c[0] - d[0])) < 2: c = np.r_[d[::-1], c[1:]]
                else: continue
                L.pop(i); break
            else: break
        fini.append(c)
    if not fini: return None, None
    D = [dense(c) for c in fini]; r = np.radians(s["face"]); m = np.array([np.sin(r), np.cos(r)]); K = []
    for k, c in enumerate(D):                                          # points du trait tous les 100 m, à moins de 1,5 km
        for i in range(0, len(c), 10):
            if np.hypot(*c[i]) < 3500: K.append((float(np.hypot(*c[i])), k, i))
    K = [x for x in K if x[0] < 1500] or K; K = sorted(K)[:300]       # au-delà de 1,5 km : position fausse dans l'appli, on mesure quand même
    if not K: return None, None
    P = np.array([D[k][i] for _, k, i in K]); z = alti(s, np.r_[P, P + 80 * m, P - 60 * m]).reshape(3, -1); choix = K[0]
    for x, z0, mer, terre in zip(K, *z):                               # le bon rivage : plus bas devant la plage, plus haut derrière
        if mer < z0 - .3 and terre > z0 - .5: choix = x; break
    _, k, i = choix; ferme = fermee(fini[k]); c = D[k]; j = np.arange(max(0, i - 15), min(len(c), i + 16)); i = int(j[np.hypot(*c[j].T).argmin()])
    if ferme: c = np.roll(c, len(c) // 2 - i, 0); i = len(c) // 2
    return raccourcir(c, i, m)

def alti(s, p):
    kx, ky = 111320 * np.cos(np.radians(s["lat"])), 110574
    z = lire("https://data.geopf.fr/altimetrie/1.0/calcul/alti/rest/elevation.json", json.dumps(dict(resource="ign_rge_alti_wld", delimiter="|", zonly="true",
        lon="|".join(f"{s['lon'] + q[0] / kx:.6f}" for q in p), lat="|".join(f"{s['lat'] + q[1] / ky:.6f}" for q in p))).encode())["elevations"]
    return np.array(z, float)

def raccourcir(c, i, m):
    """Coupe les embouchures, les ports et les jetées : le trait part et revient à moins de 200 m après plus de 600 m de détour.
    Une boucle autour de terre n'est coupée que si elle est petite (jetée), pour ne pas sauter un isthme."""
    a = max(0, i - 3); b = min(len(c) - 1, i + 3); t = c[b] - c[a]; gauche = (t[0] * m[1] - t[1] * m[0]) < 0    # la mer est à droite, donc la terre à gauche
    def cote_(d):
        q = [d[0]]; k = 0
        while k < len(d) - 1:
            j = np.where(np.hypot(*(d[k + 60:k + 6000] - d[k]).T) < 200)[0]; saut = 0
            for x in j[::-1][:40]:
                l = d[k:k + 60 + x + 1]; aire = .5 * np.sum(l[:, 0] * np.roll(l[:, 1], -1) - np.roll(l[:, 0], -1) * l[:, 1])
                if (aire > 0) != g or abs(aire) < 150000: saut = 60 + x; break
            k += saut or 1; q.append(d[k])
        return np.array(q)
    g = gauche; av = cote_(c[i:i + 1500]); g = not gauche; ar = cote_(c[max(0, i - 1500):i + 1][::-1])
    q = np.r_[ar[::-1][:-1], av]; return dense(q), int(np.hypot(*(dense(q) - c[i]).T).argmin())

def morceau(c, i, r):
    """La côte d'un seul tenant autour du spot, à moins de r mètres à vol d'oiseau."""
    d = np.hypot(*(c - c[i]).T); a = i; b = i
    while a > 0 and d[a - 1] < r: a -= 1
    while b < len(c) - 1 and d[b + 1] < r: b += 1
    return a, b

def expo(c, i, r, face):
    a, b = morceau(c, i, r); p = c[a:b + 1]
    if len(p) < 5: return None, None
    q = p - p.mean(0); w, v = np.linalg.eigh(q.T @ q); t = v[:, 1]; n = np.degrees(np.arctan2(t[1], -t[0])) % 360   # perpendiculaire à la côte
    if ecart(n, face) > 90: n = (n + 180) % 360
    return round(float(n), 1), round(float(np.sqrt(w[0] / len(p))), 1)

def creux(c, i, r, n):
    a, b = morceau(c, i, r); p = c[a:b + 1]; u = p[-1] - p[0]; l = np.hypot(*u)
    if l < r: return None
    m = np.array([np.sin(np.radians(n)), np.cos(np.radians(n))]); k = np.array([-u[1], u[0]]) / l; k = k if k @ m > 0 else -k
    e = (p - p[0]) @ k; j = np.abs(e).argmax(); return round(float(-e[j]))       # positif : anse, négatif : pointe

def mesure(s):
    c, i = cote(s)
    if c is None: return None
    E = {r: expo(c, i, r, s["face"]) for r in (300, 600, 1200)}; n = E[600][0]
    if n is None: return None
    R = dict(trait=round(float(np.hypot(*c[i]))), expo=n, expo600=E[300][0], expo2400=E[1200][0], irreg=E[600][1], creux=creux(c, i, 1000, n), creux1=creux(c, i, 500, n), creux4=creux(c, i, 2000, n))
    m = np.array([np.sin(np.radians(n)), np.cos(np.radians(n))]); a, b = morceau(c, i, 420); p = c[a:b + 1]; t = np.array([-m[1], m[0]]); x = (p - c[i]) @ t
    dep = [p[np.abs(x - k).argmin()] for k in range(-400, 401, 100) if np.abs(x - k).min() < 30]
    pts = np.array([d - m * r for d in dep for r in range(0, 301, 12)])
    z = alti(s, pts).reshape(len(dep), -1)
    z[z < -100] = np.nan; h = np.nanmax(z, 1); R.update(dune=round(float(np.nanmedian(h)), 1), dune_min=round(float(np.nanmin(h)), 1), dune_max=round(float(np.nanmax(h)), 1), profils=len(dep))
    g = np.array([d - m * r for d in dep for r in range(50, 501, 50)]); foret = np.zeros(len(g), bool); ville = np.zeros(len(g), bool)
    for pr, q in wfs("zone_de_vegetation", s["lat"], s["lon"], .012):
        if any(k in (pr.get("nature") or "") for k in ("Forêt", "Bois")): foret |= Path(q).contains_points(g)
    B = [q.mean(0) for _, q in wfs("batiment", s["lat"], s["lon"], .009)]
    if B: B = np.array(B); ville = np.array([(np.hypot(*(B - x).T) < 40).any() for x in g])
    ville_ = ville; foret &= ~ville_; terre = np.array([True] * len(g)); R.update(foret=round(float(foret.mean()), 2), ville=round(float(ville_.mean()), 2))
    f, v = R["foret"], R["ville"]; R["derriere"] = max((f, "forêt"), (v, "ville"), (1 - f - v, "ouvert"))[1]; return R

if __name__ == "__main__":
    f = sys.argv[1] + "/terrain.json"; R = json.load(open(f)) if os.path.exists(f) else {}; S = [s for s in spots() if s["nom"] not in R]; fin = time.time() + float(sys.argv[2] if len(sys.argv) > 2 else 1e9)
    def un(s):
        if time.time() > fin: return
        try: R[s["nom"]] = mesure(s)
        except Exception as e: print(s["nom"], type(e).__name__, str(e)[:100])
    with ThreadPoolExecutor(6) as ex: list(ex.map(un, S))
    json.dump(R, open(f, "w"), ensure_ascii=False); print(len(R), "spots mesurés")
