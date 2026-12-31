"""Relève la houle devant chaque spot dans les calculs de swan_fin.py.
  python3 analyse.py <dossier de travail> <fonds.npz> <zone> <sortie.json>
taille = plus grande Hs entre 10 m de fond et la plage, dans l'axe du spot, moyennée sur 200 m de plage (30 à 50 m aux entrées de port) ;
c6 = Hs au premier point de 6 m de fond (niveau moyen) en venant du large, moyenne sur la même largeur, divisée par la houle du large."""
import sys, json, math, os, itertools, numpy as np
from scipy import ndimage as nd
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from swan_fin import *
W, fonds, zone, out = sys.argv[1:5]; F0 = np.load(fonds); F = {k: F0[k] for k in ("z", "lon", "lat")}
SP = json.load(open(ICI + "/spots_fins.json"))[zone]
def ech(A, g, lo, la, ordre=1):
    return nd.map_coordinates(A, [(g[3] - la) / g[5], (lo - g[0]) / g[4]], order=ordre, mode="nearest")
def rayons(s):
    n, la, lo, f = s[:4]; demi = s[4] if len(s) > 4 else 100; mx = 111320 * math.cos(math.radians(la)); my = 110950; b = math.radians(f)
    r = np.arange(-150, 3000, 5.); c = np.arange(-demi, demi + 1, 10.); R, C = np.meshgrid(r, c)
    X = R * math.sin(b) + C * math.cos(b); Y = R * math.cos(b) - C * math.sin(b)
    return lo + X / mx, la + Y / my
RAY = [rayons(s) for s in SP]
ZP = [nd.map_coordinates(F["z"], [(la - F["lat"][0]) / (F["lat"][1] - F["lat"][0]), (lo - F["lon"][0]) / (F["lon"][1] - F["lon"][0])], order=1, mode="nearest") for lo, la in RAY]
def mesure(k, hs, g):
    lo, la = RAY[k]; z = ZP[k]; H = ech(hs, g, lo, la); T, C = [], []
    dedans = (lo > g[0] + 10 * g[4]) & (lo < g[2]) & (la > g[1] + 10 * g[5]) & (la < g[3] - 10 * g[5])
    for i in range(z.shape[0]):
        d6 = np.nonzero(z[i] < -6)[0]; prof = z[i] < -6
        # premier passage à 10 m et à 6 m en venant du large : le plus loin de la plage en deçà duquel le fond remonte
        def passage(p):
            deep = np.nonzero(z[i] < -p)[0]
            if not len(deep): return None
            j = len(z[i]) - 1
            while j > 0 and z[i][j] < -p: j -= 1
            return j
        j10, j6 = passage(10), passage(6)
        if j10 is None or not dedans[i][max(j10, 0)]: continue
        v = H[i][:j10 + 1]; v = v[v > 0]
        if len(v): T.append(v.max())
        if j6: C.append(max(H[i][j6], 0))
    return (float(np.mean(T)) if T else None, float(np.mean(C)) if C else None)
def dansport(k):
    g = PORTS[zone]; s = SP[k]; return g[0] < s[2] < g[2] and g[1] + .0015 < s[1] < g[3] - .0015
R = []
for D, T, M, H in itertools.product(DIRS, TPS, MAREES, HS):
    c = f"{D}_{T}_{M}_{H}"; A = {}
    for v in ("zone", "avec", "sans", "sansdiffr"):
        p = f"{W}/{zone}_{c}/res.npz" if v == "zone" else f"{W}/{zone}port_{v}_{c}/res.npz"
        if os.path.exists(p): h = np.load(p)["hs"]; A[v] = np.where(h > 0, h, 0)
    for k, s in enumerate(SP):
        e = {"spot": s[0], "dir": D, "tp": T, "maree": M, "hs": H}
        for v, h in A.items():
            if v != "zone" and not dansport(k): continue
            t, c6 = mesure(k, h, ZONES[zone] if v == "zone" else PORTS[zone]); e[v] = [t, c6 / H if c6 is not None else None]
        R.append(e)
json.dump(R, open(out, "w"), ensure_ascii=False); print(len(R))
