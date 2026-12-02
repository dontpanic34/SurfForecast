"""Découpe une carte des fonds du SHOM (fichiers .7z décompressés : GeoTIFF, ASCII Grid ou NetCDF) sur une zone, en GeoTIFF
lisible par swan_essai.py (valeurs négatives en mer, comme EMODnet). Source : Shom, MNT HOMONIM / TANDEM, Licence Ouverte 2.0.

  python3 fonds_shom.py <dossier décompressé> <ouest> <sud> <est> <nord> <sortie.tif> <journal.txt>
"""
import sys, glob, os
import numpy as np, rasterio
from rasterio.windows import from_bounds
d, w, s, e, n, out, log = sys.argv[1], *map(float, sys.argv[2:6]), sys.argv[6], sys.argv[7]
files = [f for f in glob.glob(os.path.join(d, "**", "*"), recursive=True) if f.lower().endswith((".tif", ".tiff", ".asc", ".nc", ".grd", ".xyz", ".glz"))]
lines = ["fichiers : " + ", ".join(os.path.relpath(f, d) for f in files[:40])]
best = None
for f in files:
    try:
        with rasterio.open(f) as r:
            b = r.bounds; lines.append(f"{os.path.basename(f)} : {r.crs} {r.width}x{r.height} pas {r.res} cadre {tuple(round(x,3) for x in b)}")
            if b.left <= w and b.right >= e and b.bottom <= s and b.top >= n and (best is None or r.res[0] < best[1]):
                best = (f, r.res[0])
    except Exception as ex:
        lines.append(f"{os.path.basename(f)} illisible : {ex}")
if best is None:
    open(log, "w").write("\n".join(lines + ["aucun fichier ne couvre la zone"]) + "\n"); sys.exit(1)
with rasterio.open(best[0]) as r:
    win = from_bounds(w, s, e, n, r.transform)
    a = r.read(1, window=win).astype("float32"); tr = r.window_transform(win)
    nod = r.nodata
    if nod is not None: a = np.where(a == nod, 1.0, a)
    # Le SHOM donne des profondeurs positives (sondes) ou des altitudes négatives selon les produits : on ramène la mer en négatif.
    sea_positive = np.nanmedian(a) > 0 and np.nanmax(a) > 50
    if sea_positive: a = -a
    prof = dict(driver="GTiff", height=a.shape[0], width=a.shape[1], count=1, dtype="float32", crs=r.crs, transform=tr)
    with rasterio.open(out, "w", **prof) as o: o.write(a, 1)
lines.append(f"retenu : {os.path.basename(best[0])}, pas {best[1]}, découpe {a.shape}, mer en positif à l'origine : {sea_positive}, min {np.nanmin(a):.1f} max {np.nanmax(a):.1f}")
open(log, "w").write("\n".join(lines) + "\n"); print("\n".join(lines))
