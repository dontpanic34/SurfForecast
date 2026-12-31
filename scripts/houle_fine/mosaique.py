"""Assemble les grilles Litto3D à 1 m (Lambert 93, IGN69) en une mosaïque de blocs de 5 m : moyenne, maximum, part de mesures.
  python3 mosaique.py <dossier brut> <xmin km> <ymin km> <xmax km> <ymax km> <sortie.npz>"""
import sys, glob, re, os, numpy as np, warnings
from concurrent.futures import ProcessPoolExecutor
warnings.filterwarnings("ignore")
d = sys.argv[1]; X0, Y0, X1, Y1 = map(int, sys.argv[2:6]); B = 5
def lire(f):
    with open(f) as h: e = {k.lower(): float(v) for k, v in (h.readline().split() for _ in range(6))}
    a = np.loadtxt(f, skiprows=6, dtype="float32"); a[(a < -100) | (a > 3000)] = np.nan
    x = e.get("xllcorner", e.get("xllcenter")); y = e.get("yllcorner", e.get("yllcenter"))
    a = a[:1000, :1000]; b = a.reshape(1000 // B, B, 1000 // B, B)
    return round(x / 1000), round(y / 1000), np.nanmean(b, axis=(1, 3)), np.nanmax(b, axis=(1, 3)), np.isfinite(b).mean(axis=(1, 3)).astype("float32")
if __name__ == "__main__":
    fs = []
    for f in glob.glob(d + "/**/MNT1m/*.asc", recursive=True):
        m = re.search(r"FRA_(\d{4})_(\d{4})_", os.path.basename(f)); x, y = int(m[1]), int(m[2]) - 1
        if X0 <= x < X1 and Y0 <= y < Y1: fs.append(f)
    n = 1000 // B; sh = ((Y1 - Y0) * n, (X1 - X0) * n); M = np.full(sh, np.nan, "float32"); H = M.copy(); P = np.zeros(sh, "float32")
    with ProcessPoolExecutor(4) as ex:
        for x, y, m, h, p in ex.map(lire, fs):
            i = (Y1 - 1 - y) * n; j = (x - X0) * n
            if 0 <= i < sh[0] and 0 <= j < sh[1]: M[i:i+n, j:j+n] = m; H[i:i+n, j:j+n] = h; P[i:i+n, j:j+n] = p
    np.savez_compressed(sys.argv[6], moy=M, haut=H, part=P, x0=X0 * 1000, y1=Y1 * 1000, pas=B); print(len(fs), "dalles", sh, np.nanmin(M), np.nanmax(M))
