"""Points de calcul tous les 500 m le long de la côte aquitaine (Le Verdon → Hendaye), et découpe de la carte des fonds en zones SWAN.

  python3 cote_points.py <aquitaine.tif> <spots.json> <dossier de sortie>

Entrée : la carte des fonds du Shom découpée sur l'Aquitaine (mer en négatif, voir fonds_shom.py) et les spots connus (pour nommer
les points). Sortie, pour chaque zone Zn : <dossier>/Zn.tif (carte des fonds de la zone) et <dossier>/Zn.json (points au format
de swan_essai.py : [identifiant, lat, lon, direction du large]) ; plus <dossier>/points.json (tous les points, avec le spot le
plus proche) et <dossier>/points.png (contrôle visuel).

Trait de côte : du nord au sud, première terre rencontrée en venant de l'ouest, ligne par ligne (côte nord-sud du Médoc et des
Landes) ; au Pays basque, où la côte tourne, première terre en venant du nord, colonne par colonne. La direction du large en chaque
point est perpendiculaire au trait de côte lissé sur 1,5 km de part et d'autre.
"""
import sys, os, json, math
import numpy as np, rasterio
from rasterio.windows import from_bounds

PAS_M = 500
# Zones SWAN : cœur (latitudes où les points sont gardés) ; le domaine de calcul déborde de 0,04° au nord et au sud.
ZONES = [("Z1", 45.27, 45.575), ("Z2", 44.97, 45.27), ("Z3", 44.67, 44.97), ("Z4", 44.37, 44.67),
         ("Z5", 44.07, 44.37), ("Z6", 43.78, 44.07), ("Z7", 43.56, 43.78), ("Z8", 43.30, 43.56)]
# Zones de vérification : à cheval sur une jonction entre deux zones, pour voir si un saut au raccord est réel (calculées à part).
VERIF = [("V12", 45.20, 45.34)]
LIGNES = (43.47, 45.57)        # latitudes balayées ligne par ligne
COLONNES = (-1.775, -1.565)    # longitudes balayées colonne par colonne (Pays basque)
LON_MIN = -1.95                # pas de terre à chercher plus à l'ouest
DEBORD_LARGE = 0.40            # le domaine s'étend de 0,40° (environ 32 km) vers le large
# Endroits où le balayage tombe dans un plan d'eau abrité, sans houle de l'océan : la passe et l'entrée du bassin d'Arcachon
# (banc d'Arguin, Pyla), et l'estuaire de la Gironde au Verdon. (sud, nord, ouest, est)
EXCLURE = [(44.565, 44.625, -1.40, -1.10), (45.56, 45.60, -1.09, -1.00)]

def main(tif, spots_json, out):
    os.makedirs(out, exist_ok=True)
    r = rasterio.open(tif); a = r.read(1).astype(float); b = r.bounds; dx, dy = r.res
    land = a >= 0
    def ij(lat, lon): return int((b.top - lat) / dy), int((lon - b.left) / dx)
    def ll(i, j): return b.top - (i + 0.5) * dy, b.left + (j + 0.5) * dx
    my = 110574.0
    raw = []
    lat = LIGNES[1]
    while lat >= LIGNES[0]:
        i, j0 = ij(lat, LON_MIN)
        row = land[i, j0:]
        k = int(np.argmax(row)) if row.any() else -1
        if k > 0: raw.append(ll(i, j0 + k - 1))          # dernière cellule de mer avant la terre
        lat -= PAS_M / my
    lon = COLONNES[1]
    while lon >= COLONNES[0]:
        mx = 111320 * math.cos(math.radians(43.42))
        i0, j = ij(43.60, lon)
        col = land[i0:, j]
        k = int(np.argmax(col)) if col.any() else -1
        if k > 0: raw.append(ll(i0 + k - 1, j))
        lon -= PAS_M / mx
    # Enlever les doublons (moins de 300 m) au raccord des deux balayages.
    pts = []
    raw = [p for p in raw if not any(s <= p[0] <= n and w <= p[1] <= e for s, n, w, e in EXCLURE)]
    for p in raw:
        if all(dist_m(p, q) > 300 for q in pts): pts.append(p)
    # Direction du large : perpendiculaire à la droite qui passe au mieux par les voisins à moins de 1,5 km, côté mer.
    res = []
    spots = json.load(open(spots_json))
    for n, p in enumerate(pts):
        near = [q for q in pts if dist_m(p, q) <= 1500]
        mx = 111320 * math.cos(math.radians(p[0]))
        X = np.array([[(q[1] - p[1]) * mx, (q[0] - p[0]) * my] for q in near])
        if len(X) >= 3:
            _, _, vt = np.linalg.svd(X - X.mean(0)); tx, ty = vt[0]
            nx_, ny_ = -ty, tx
        else:
            nx_, ny_ = -1.0, 0.0
        az = math.degrees(math.atan2(nx_, ny_)) % 360    # azimut (0 = nord, 270 = ouest)
        if not mer_dans(a, b, dx, dy, p, az): az = (az + 180) % 360
        sp = min(spots, key=lambda s: dist_m(p, (s[1], s[2])))
        d = dist_m(p, (sp[1], sp[2]))
        res.append({"id": f"c{n:04d}", "lat": round(p[0], 5), "lon": round(p[1], 5), "large": round(az),
                    "spot_proche": sp[0], "a_m_du_spot": round(d)})
    json.dump(res, open(os.path.join(out, "points.json"), "w"), ensure_ascii=False, indent=0)
    print(len(res), "points de côte")
    # Zones : un point va dans la zone dont le cœur contient sa latitude ; le Pays basque (colonnes) va dans Z8.
    for zid, s, nlat in ZONES + VERIF:
        mine = [p for p in res if s <= p["lat"] < nlat]
        if not mine: continue
        w = min(p["lon"] for p in mine) - DEBORD_LARGE; e = max(p["lon"] for p in mine) + 0.04
        so, no = s - 0.04, nlat + 0.04
        win = from_bounds(w, so, e, no, r.transform)
        z = r.read(1, window=win).astype("float32"); tr = r.window_transform(win)
        prof = dict(driver="GTiff", height=z.shape[0], width=z.shape[1], count=1, dtype="float32", crs=r.crs, transform=tr)
        with rasterio.open(os.path.join(out, f"{zid}.tif"), "w", **prof) as o: o.write(z, 1)
        json.dump([[p["id"], p["lat"], p["lon"], p["large"]] for p in mine], open(os.path.join(out, f"{zid}.json"), "w"))
        print(zid, len(mine), "points, domaine", z.shape, f"({w:.2f} {so:.2f} {e:.2f} {no:.2f})")
    try:
        import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
        fig, ax = plt.subplots(figsize=(6, 12), dpi=120)
        ax.imshow(np.where(land, np.nan, np.clip(-a, 0, 80)), extent=[b.left, b.right, b.bottom, b.top], cmap="Blues", vmin=0, vmax=80)
        for p in res[::1]:
            ax.plot(p["lon"], p["lat"], ".", ms=2, color="red")
            ax.plot([p["lon"], p["lon"] + 0.02 * math.sin(math.radians(p["large"])) / math.cos(math.radians(p["lat"]))],
                    [p["lat"], p["lat"] + 0.02 * math.cos(math.radians(p["large"]))], lw=0.4, color="black")
        ax.set_aspect(1 / math.cos(math.radians(44.5)))
        plt.savefig(os.path.join(out, "points.png"), bbox_inches="tight")
    except Exception as ex:
        print("pas de dessin :", ex)

def mer_dans(a, b, dx, dy, p, az):
    """Vrai si l'on trouve plus de 5 m d'eau à 1 km du point dans la direction az."""
    my = 110574.0; mx = 111320 * math.cos(math.radians(p[0]))
    la = p[0] + 1000 * math.cos(math.radians(az)) / my; lo = p[1] + 1000 * math.sin(math.radians(az)) / mx
    i = int((b.top - la) / dy); j = int((lo - b.left) / dx)
    return 0 <= i < a.shape[0] and 0 <= j < a.shape[1] and a[i, j] < -5

def dist_m(p, q):
    return math.hypot((p[0] - q[0]) * 110574, (p[1] - q[1]) * 111320 * math.cos(math.radians(p[0])))

if __name__ == "__main__":
    main(*sys.argv[1:4])
