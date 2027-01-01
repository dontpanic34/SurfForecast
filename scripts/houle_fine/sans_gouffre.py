"""Essai : gouffre de Capbreton comblé.  python3 sans_gouffre.py <fonds.npz> <sortie.npz>
Entre 43,625 et 43,70 N, la profondeur ne dépasse plus celle du profil voisin (Labenne au sud, Seignosse au nord) à la même distance du bord ;
plus au large, même chose entre 43,55 et 43,75 N."""
import sys, numpy as np
from scipy import ndimage as nd
F = np.load(sys.argv[1]); z = F["z"].copy(); lat, lon = F["lat"], F["lon"]; terre = nd.binary_opening(z > 1, iterations=5)
d = nd.distance_transform_edt(~terre, sampling=[(lat[0] - lat[1]) * 110950, (lon[1] - lon[0]) * 80500]); b = np.arange(0, 40000, 50)
def profil(a, c):
    k = (lat > a) & (lat < c); q = np.digitize(d[k].ravel(), b); v = z[k].ravel(); o = np.argsort(q); q, v = q[o], v[o]; u, i = np.unique(q, return_index=True); m = [np.median(x) for x in np.split(v, i[1:])]
    p = np.interp(np.arange(len(b)), u - 1, m); return np.minimum.accumulate(np.where(b < 1500, np.maximum(p, -200), p))
S, N = profil(43.585, 43.610), profil(43.72, 43.745); t = np.clip((lat - 43.60) / .13, 0, 1)[:, None]; p = (1 - t) * np.interp(d, b, S) + t * np.interp(d, b, N)
L = ((lat > 43.56) & (lat < 43.78))[:, None] & (d > 0); w = np.where(L, np.maximum(z, np.minimum(p, -8.)), z)
np.savez_compressed(sys.argv[2], z=w.astype("float32"), litto=F["litto"], lon=lon, lat=lat); print("comblé :", int((w != z).sum()), "mailles, au plus", float((w - z).max()), "m")
