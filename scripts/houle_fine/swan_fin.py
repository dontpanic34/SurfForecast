"""Calcul SWAN emboîté : golfe (1 km) -> côte (100 m) -> zone (40 m) -> port (10 m), avec ou sans les ouvrages.
  python3 swan_fin.py <dossier de travail> <swan.exe> <homonim.glz> <fonds.npz> <étape> [zone]
étapes : golfe | cote | zone | port      (réglages physiques identiques à scripts/houle/swan_essai.py : aucun calage)
Le golfe et la côte tournent pour 2 m ; leurs spectres sont mis à l'échelle (fonds de plus de 12 m : calcul presque linéaire)."""
import sys, os, json, math, subprocess, time, re, itertools, shutil, numpy as np
from concurrent.futures import ThreadPoolExecutor
DIRS = [float(x) if "." in x else int(x) for x in os.environ.get("DIRS", "292.5 270").split()]; TPS = [int(x) for x in os.environ.get("TPS", "13 9 16").split()]; HS = [2, 1, 3]; MAREES = {"mi": 0.0, "basse": -1.8, "haute": 1.9}   # vive-eau, par rapport au niveau moyen
ICI = os.path.dirname(os.path.abspath(__file__))
if os.environ.get("MAREE"): MAREES = {os.environ["MAREE"]: MAREES[os.environ["MAREE"]]}
COTE = (-1.85, 43.345, -1.42, 43.795, 0.001, 0.001)
ZONES = {"z1": (-1.505, 43.580, -1.4275, 43.750, 0.0005, 0.00036), "z2": (-1.605, 43.435, -1.505, 43.560, 0.0005, 0.00036), "z3": (-1.830, 43.365, -1.700, 43.420, 0.0005, 0.00036)}
PORTS = {"z1": (-1.4665, 43.6350, -1.4390, 43.6770, 0.000125, 0.00009), "z2": (-1.5600, 43.4880, -1.5150, 43.5420, 0.0001875, 0.000135), "z3": (-1.7980, 43.3700, -1.7500, 43.3980, 0.0001875, 0.000135)}
def dims(g): return round((g[2] - g[0]) / g[4]), round((g[3] - g[1]) / g[5])
def bloc(F, g):
    """moyenne de la carte à 10 m sur les mailles de g ; du nord au sud"""
    nx, ny = dims(g); lon, lat = F["lon"], F["lat"]; z = F["z"]
    from scipy import ndimage as nd
    fy, fx = max(1, round(g[5] / 0.00009)), max(1, round(g[4] / 0.000125))
    s = nd.uniform_filter(z, (fy, fx)) if fy * fx > 1 else z
    X = g[0] + (np.arange(nx + 1)) * g[4]; Y = g[3] - np.arange(ny + 1) * g[5]
    return nd.map_coordinates(s, np.meshgrid((Y - lat[0]) / (lat[1] - lat[0]), (X - lon[0]) / (lon[1] - lon[0]), indexing="ij"), order=1, mode="nearest"), X, Y
def dune(z, g, zone):
    """met au sec ce qui est derrière 150 m de terre continue en venant de l'ouest (lac d'Hossegor, terrains bas) ; pas à Hendaye, qui regarde le nord"""
    if zone == "z3": return z
    n = max(2, round(150 / (g[4] * 80600))); t = np.cumsum(np.pad(z > 3., ((0, 0), (n, 0))), axis=1); plein = (t[:, n:] - t[:, :-n]) >= n
    return np.where(np.maximum.accumulate(plein, axis=1) & (z < 6), 6., z)
def segments(zone):
    from pyproj import Transformer
    t = Transformer.from_crs(2154, 4326, always_xy=True); o = json.load(open(ICI + "/ouvrages.json")).get(zone, {})
    return {n: (v["l"], [t.transform(*p) for p in v["p"]]) for n, v in o.items()}
def distance(X, Y, pts):
    LO, LA = np.meshgrid(X, Y); mx = 111320 * math.cos(math.radians(float(np.mean(Y)))); my = 110950.; d = np.full(LO.shape, 1e9)
    for a, b in zip(pts[:-1], pts[1:]):
        ax, ay, bx, by = a[0] * mx, a[1] * my, b[0] * mx, b[1] * my; px, py = LO * mx, LA * my
        u = np.clip(((px - ax) * (bx - ax) + (py - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2), 0, 1)
        d = np.minimum(d, np.hypot(px - ax - u * (bx - ax), py - ay - u * (by - ay)))
    return d
def avec_ouvrages(z, X, Y, zone, pose):
    """pose=True : mailles des digues au sec ; False : digues enlevées, fond interpolé entre les deux côtés"""
    from scipy.interpolate import griddata
    dm = abs(Y[1] - Y[0]) * 110950.; z = z.copy(); D = [(l, distance(X, Y, p)) for l, p in segments(zone).values()]
    if pose:
        for l, d in D: z[d <= max(l / 2, dm * .5)] = 6.0
    elif D:
        q = np.min([d - l / 2 for l, d in D], axis=0); trou = q < 15; bord = (q >= 15) & (q < 45); i = np.argwhere(bord); j = np.argwhere(trou)
        z[trou] = griddata(i, z[bord], j, "linear", fill_value=0.) if len(j) else z[trou]
    return z
def entree(d, g, z, niveau, bord, nids=(), obst=(), diffraction=False, extra="", spectre=os.environ.get("SECTEUR", "SECTOR 180. 360. 36") + " 0.04 0.3 21"):
    os.makedirs(d, exist_ok=True); nx, ny = dims(g); np.savetxt(d + "/fond.txt", -z, fmt="%.2f"); L, H = (g[2] - g[0]), (g[3] - g[1])
    t = f"""PROJECT 'essai' '01'
SET LEVEL {niveau} NAUTICAL
MODE STATIONARY TWODIMENSIONAL
COORDINATES SPHERICAL
CGRID REGULAR {g[0]:.6f} {g[1]:.6f} 0. {L:.6f} {H:.6f} {nx} {ny} {spectre}
INPGRID BOTTOM REGULAR {g[0]:.6f} {g[1]:.6f} 0. {nx} {ny} {g[4]:.8f} {g[5]:.8f}
READINP BOTTOM 1. 'fond.txt' 1 0 FREE
{bord}
OFF QUADRUPL
OFF WCAPPING
BREAKING
FRICTION JONSWAP CONSTANT 0.038
TRIAD
""" + "".join("OBSTACLE TRANSM 0. LINE " + " ".join(f"{x:.6f} {y:.6f}" for x, y in p[k:k + 2]) + "\n" for _, p in obst for k in range(len(p) - 1))
    if diffraction: t += diffraction + "\n"
    t += "NUMERIC STOPC 0.005 0.01 0.005 99.5 STAT 50\n"
    for n, q in nids: t += f"NGRID '{n}' {q[0]:.6f} {q[1]:.6f} 0. {q[2]-q[0]:.6f} {q[3]-q[1]:.6f} {round((q[2]-q[0])/g[4])} {round((q[3]-q[1])/g[5])}\nNESTOUT '{n}' '{n}.nest'\n"
    t += "BLOCK 'COMPGRID' NOHEADER 'hs.txt' LAY 1 HSIGN 1.\nBLOCK 'COMPGRID' NOHEADER 'dir.txt' LAY 1 DIR 1.\nCOMPUTE\nSTOP\n"
    open(d + "/INPUT", "w").write(extra + t)
def lancer(d, g, exe, garder=("res.npz",)):
    t = time.time(); subprocess.run([exe], cwd=d, stdout=open(d + "/swan.log", "w"), stderr=subprocess.STDOUT)
    nx, ny = dims(g)
    try:
        lire = lambda f: np.array(open(f"{d}/{f}.txt").read().split(), "float32").reshape(ny + 1, nx + 1)
        pr = open(d + "/PRINT", errors="replace").read(); it = re.findall(r"accuracy OK in\s+([\d.]+)", pr)
        np.savez_compressed(d + "/res.npz", hs=lire("hs"), dir=lire("dir")); ok = f"{len(it)} itérations, précision {it[-1] if it else '?'} %"
        if "Severe" in pr or "Terminating" in pr: ok += " ERREUR"
    except Exception as e: ok = f"ÉCHEC {e}"
    for f in os.listdir(d):
        if f.endswith(".txt") or f in ("PRINT",) and "ÉCHEC" not in ok: os.remove(f"{d}/{f}")
    print(os.path.basename(d), ok, f"{time.time() - t:.0f} s", flush=True)
def echelle(src, dst, k):
    """spectres d'un bord multipliés par k (énergie)"""
    with open(src) as a, open(dst, "w") as b:
        f = False
        for l in a:
            b.write(f" {float(l) * k:.8E}\n" if f else l); f = l.startswith("FACTOR")
def nid(f): return f"BOUNDNEST1 NEST '{f}' CLOSED"
def fait(d): return os.path.exists(d + "/res.npz")
def main():
    W, exe, hom, fonds, etape = sys.argv[1:6]; zone = sys.argv[6] if len(sys.argv) > 6 else None; J = []; n = int(os.environ.get("PARA", 4))
    diffr = os.environ.get("DIFFR", "DIFFRACTION 1 0.2 6"); filtre = os.environ.get("CAS")
    if etape == "golfe":
        import rasterio
        r = rasterio.open(hom); f = 10; a = r.read(1, window=rasterio.windows.from_bounds(-5, 43.28, -0.9, 47, r.transform)).astype("float32"); t = r.window_transform(rasterio.windows.from_bounds(-5, 43.28, -0.9, 47, r.transform))
        ny, nx = a.shape[0] // f, a.shape[1] // f; a = a[:ny * f, :nx * f].reshape(ny, f, nx, f); sea = (a < -.3).mean(axis=(1, 3)); z = np.where(sea >= .5, np.where(a < -.3, a, 0).sum(axis=(1, 3)) / np.maximum((a < -.3).sum(axis=(1, 3)), 1), 9.)
        x0 = t.c + .005; y1 = t.f - .005; lat = y1 - np.arange(ny) * .01; lo = x0 + np.arange(nx) * .01; z[np.ix_(lat > 45.545, (lo > -1.075) & (lo < -.5))] = 9
        g = (x0, y1 - (ny - 1) * .01, x0 + (nx - 1) * .01, y1, .01, .01)
        for D, T in itertools.product(DIRS, TPS):
            d = f"{W}/golfe_{D}_{T}"
            if fait(d): continue
            b = "BOUND SHAPESPEC JONSWAP 3.3 PEAK DSPR DEGREES\n" + "\n".join(f"BOUNDSPEC SIDE {s} CCW CONSTANT PAR 2. {T} {D} 20." for s in ("WEST", "NORTH", "SOUTH"))
            entree(d, g, z, 0., b, [("cote", COTE)], spectre="CIRCLE 72 0.04 0.4 25"); J.append((d, g))
    else:
        F0 = np.load(fonds); F = {k: F0[k] for k in ("z", "lon", "lat")}
        cache = {}
        for D, T, (M, niv) in itertools.product(DIRS, TPS, MAREES.items()):
            if etape == "cote":
                d = f"{W}/cote_{D}_{T}_{M}"
                if fait(d): continue
                z = cache.setdefault("c", bloc(F, COTE)[0]); os.makedirs(d, exist_ok=True); shutil.copy(f"{W}/golfe_{D}_{T}/cote.nest", d + "/bord.nest")
                entree(d, COTE, z, niv, nid("bord.nest"), [(k, ZONES[k]) for k in ZONES]); J.append((d, COTE)); continue
            for H in HS:
                c = f"{D}_{T}_{M}_{H}"
                if filtre and not re.search(filtre, c): continue
                if etape == "zone":
                    d = f"{W}/{zone}_{c}"
                    if fait(d): continue
                    if "z" not in cache: z, X, Y = bloc(F, ZONES[zone]); cache["z"] = dune(z, ZONES[zone], zone)
                    os.makedirs(d, exist_ok=True); echelle(f"{W}/cote_{D}_{T}_{M}/{zone}.nest", d + "/bord.nest", (H / 2) ** 2)
                    entree(d, ZONES[zone], cache["z"], niv, nid("bord.nest"), [("port", PORTS[zone])], segments(zone).values()); J.append((d, ZONES[zone]))
                else:
                    for v in os.environ.get("VARIANTES", "avec sans").split():
                        d = f"{W}/{zone}port_{v}_{c}"
                        if fait(d) or (v != "avec" and H != 2): continue
                        g = PORTS[zone]
                        if v not in cache: z, X, Y = bloc(F, g); cache[v] = dune(avec_ouvrages(z, X, Y, zone, v != "sans"), g, zone)
                        os.makedirs(d, exist_ok=True); shutil.copy(f"{W}/{zone}_{c}/port.nest", d + "/bord.nest")
                        entree(d, g, cache[v], niv, nid("bord.nest"), (), segments(zone).values() if v != "sans" else (), diffr if v == "avecdiffr" else ""); J.append((d, g))
    print(len(J), "calculs", flush=True)
    with ThreadPoolExecutor(n) as ex: list(ex.map(lambda j: lancer(*j, exe), J))
if __name__ == "__main__": main()
