"""python3 2_extraire.py <dossier ww3> <dossier travail> : garde les points de calcul proches des spots et des bouées,
et les 6 heures d'analyse de chaque calcul (les heures les plus proches de la réalité). Écrit WARP.npz et MARP.npz."""
import sys, glob, netCDF4, numpy as np
from concurrent.futures import ProcessPoolExecutor
from commun import spots, km, BOUEES
VARS = ["hs", "hsts", "t0m1", "ptp", "dir", "phs0", "phs1", "ptp1", "pdir1"]

def lire(a):
    f, idx = a
    d = netCDF4.Dataset(f); t = np.round(d["time"][:6] * 24).astype(int)
    return t, {v: np.ma.filled(d[v][:6, :].astype("f4"), np.nan)[:, idx] for v in VARS}

if __name__ == "__main__":
    src, out = sys.argv[1:3]; S = spots()
    for m in ("WARP", "MARP"):
        F = sorted(glob.glob(f"{src}/{m}-*.nc")); d = netCDF4.Dataset(F[0])
        la, lo = np.asarray(d["latitude"][:]), np.asarray(d["longitude"][:])
        k = np.zeros(len(la), bool)
        for s in S: k |= km(s["lat"], s["lon"], la, lo) < 6
        for b in list(BOUEES.values()) + [(44.0, -2.6)]: k |= km(b[0], b[1], la, lo) < 2.5   # le dernier : le large, pour nos coefficients SWAN
        idx = np.where(k)[0]; num = np.full(len(la), -1); num[idx] = np.arange(len(idx))
        tri = num[np.asarray(d['tri'][:]) - 1]; tri = tri[(tri >= 0).all(1)]
        with ProcessPoolExecutor(4) as ex: R = list(ex.map(lire, [(f, idx) for f in F]))
        t = np.concatenate([r[0] for r in R]); o = np.argsort(t, kind="stable"); t = t[o]; u = np.r_[True, np.diff(t) > 0]
        data = {v: np.concatenate([r[1][v] for r in R])[o][u] for v in VARS}
        np.savez_compressed(f"{out}/{m}.npz", t=t[u], lat=la[idx], lon=lo[idx], tri=tri, **data)
        print(m, len(F), "calculs,", len(idx), "points,", u.sum(), "heures")
