"""Carte des fonds raccordée : Litto3D (blocs de 5 m) près du bord, Shom HOMONIM 100 m au large, tout ramené au niveau moyen (NM).
  python3 fonds.py <homonim.glz> <dossier des mosaïques z*.npz> <sortie.npz>
Grille de travail : 0,000125° x 0,00009° (10 m), altitudes en m au-dessus du niveau moyen.
Raccord : l'écart Litto3D - HOMONIM est prolongé vers le large et s'éteint sur 400 m, pour éviter une marche."""
import sys, numpy as np, rasterio
from pyproj import Transformer
from scipy import ndimage as nd
W, E, SO, N = -1.86, -1.40, 43.33, 43.81; DX, DY = 0.000125, 0.00009
# Niveau moyen au-dessus du zéro IGN69, Références altimétriques maritimes du Shom (NM + ZH_ref) : Capbreton, Boucau, Hendaye.
NM = {"z1": 2.41 - 2.094, "z2": 2.53 - 2.143, "z3": 2.52 - 2.218}
def grille(): return np.arange(W + DX / 2, E, DX), np.arange(N - DY / 2, SO, -DY)
def ouvrages_sans(z, lon, lat): return z
if __name__ == "__main__":
    lon, lat = grille(); LO, LA = np.meshgrid(lon, lat); print("grille", LO.shape)
    r = rasterio.open(sys.argv[1]); w = r.window(W - .01, SO - .01, E + .01, N + .01); h = r.read(1, window=w).astype("float32"); t = r.window_transform(w)
    if r.nodata is not None: h[h == r.nodata] = 1
    H = nd.map_coordinates(h, [(LA - t.f) / t.e - .5, (LO - t.c) / t.a - .5], order=1, mode="nearest").astype("float32")
    tr = Transformer.from_crs(4326, 2154, always_xy=True); X, Y = tr.transform(LO, LA)
    L = np.full(H.shape, np.nan, "float32")
    for z, nm in NM.items():
        d = np.load(f"{sys.argv[2]}/{z}.npz"); a = d["moy"].copy(); a[d["part"] < .5] = np.nan
        m = np.isfinite(a); m = nd.binary_erosion(m, iterations=1) | (m & (a > -1)); a[~m] = np.nan      # bord des trous : valeurs douteuses
        # moyenne sur 2 x 2 blocs (10 m)
        v = np.where(m, a, 0); c = nd.uniform_filter(m.astype("float32"), 2); s = nd.uniform_filter(v, 2)
        i = np.round((float(d["y1"]) - Y) / 5).astype(int); j = np.round((X - float(d["x0"])) / 5).astype(int)
        ok = (i >= 0) & (j >= 0) & (i < a.shape[0]) & (j < a.shape[1]); q = np.full(H.shape, np.nan, "float32")
        cc = c[i[ok], j[ok]]; q[ok] = np.where(cc > .4, s[i[ok], j[ok]] / np.maximum(cc, 1e-6), np.nan)
        L = np.where(np.isfinite(L), L, q - nm)
    m = np.isfinite(L); D = L - H
    lim = m & (H < -1) & (L < -1)
    for a, b in ((-30, -20), (-20, -15), (-15, -10), (-10, -5), (-5, -1)):
        k = lim & (H >= a) & (H < b); q = D[k]
        print(f"Litto3D - HOMONIM, fonds {-b} à {-a} m : médiane {np.median(q):+.2f}, 10-90 % {np.percentile(q,10):+.2f} à {np.percentile(q,90):+.2f}, n {k.sum()}")
    Ds = np.clip(np.where(m, D, 0), -8, 8); num = nd.uniform_filter(np.where(lim, Ds, 0), 7); den = nd.uniform_filter(lim.astype("float32"), 7)
    Dm = np.where(den > .02, num / np.maximum(den, 1e-6), 0); ref = den > .02
    dist, (ii, jj) = nd.distance_transform_edt(~ref, return_indices=True); prol = nd.uniform_filter(Dm[ii, jj], 15)
    Z = np.where(m, L, H + prol * np.exp(-(dist * 10 / 400) ** 2)); Z = np.where(~m & (H > 0), np.maximum(H, 0.5), Z)
    np.savez_compressed(sys.argv[3], z=Z.astype("float32"), homonim=H, litto=m, lon=lon, lat=lat)
    print("part Litto3D des fonds de 0 à 15 m, est de 1,80 O :", round(float(m[(Z < 0) & (Z > -15)].mean()), 3))
