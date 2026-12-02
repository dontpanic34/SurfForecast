"""Grand calcul SWAN de tout le golfe (maille d'environ 1 km), qui part des grands fonds et donne la houle le long des bords de
chaque zone fine (calcul imbriqué). Sans lui, les bords des zones fines coupent le plateau du Médoc par 40 à 60 m de fond et
reçoivent la houle du large telle quelle, ce qui fausse les 5 à 10 km voisins.

  python3 swan_mere.py grossir <fonds_large.tif> <mere.tif>
      carte des fonds du golfe ramenée à 0,01° (moyenne par blocs de 10 × 10 cellules du Shom à 0,001°)
  python3 swan_mere.py calcul <mere.tif> <dossier des zones (Zn.tif)> <swan.exe> <direction> <dossier de sortie>
      lance le grand calcul pour une direction, toutes les périodes et tailles ; range <sortie>/<dir>_<tp>_<hs>/<Zn>.nest
"""
import sys, os, glob, subprocess, time, math
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from swan_tableau import PERIODES, TAILLES

def grossir(src, out, f=10):
    import rasterio
    from rasterio.transform import Affine
    r = rasterio.open(src); a = r.read(1).astype("float32")
    ny, nx = a.shape[0] // f * f, a.shape[1] // f * f
    a = a[:ny, :nx].reshape(ny // f, f, nx // f, f)
    sea = (a < -0.3).mean(axis=(1, 3))
    z = np.nanmean(np.where(a < -0.3, a, np.nan), axis=(1, 3))
    z = np.where(sea >= 0.5, z, 1.0).astype("float32")
    t = r.transform; tr = Affine(t.a * f, t.b, t.c, t.d, t.e * f, t.f)
    prof = dict(driver="GTiff", height=z.shape[0], width=z.shape[1], count=1, dtype="float32", crs=r.crs, transform=tr)
    with rasterio.open(out, "w", **prof) as o: o.write(z, 1)
    print("carte du golfe", z.shape, "pas", t.a * f)

def prepare(mere, zones, d, hs, tp, ddir):
    import rasterio
    os.makedirs(d, exist_ok=True)
    r = rasterio.open(mere); a = r.read(1).astype(float); b = r.bounds; dx, dy = r.res; ny, nx = a.shape
    depth = np.where(a < -0.3, -a, -99.0)
    # Estuaire de la Gironde fermé, comme dans les zones fines (ses vasières faisaient perdre toute l'énergie au calcul).
    yy = b.top - (np.arange(ny) + 0.5) * dy; xx = b.left + (np.arange(nx) + 0.5) * dx
    depth[np.ix_(yy > 45.545, (xx > -1.075) & (xx < -0.5))] = -99.0
    np.savetxt(os.path.join(d, "bottom.txt"), depth, fmt="%.1f")
    x0, y0 = b.left + dx / 2, b.bottom + dy / 2
    nests = []
    for zt in sorted(glob.glob(os.path.join(zones, "[ZV]*.tif"))):
        zid = os.path.splitext(os.path.basename(zt))[0]
        z = rasterio.open(zt); zb = z.bounds; zdx, zdy = z.res; zny, znx = z.shape
        # même rectangle que la grille de calcul de la zone fine (swan_essai.py)
        zx0, zy0 = zb.left + zdx / 2, zb.bottom + zdy / 2
        zxl, zyl = (znx - 1) * zdx, (zny - 1) * zdy
        nests.append(f"NGRID '{zid}' {zx0:.6f} {zy0:.6f} 0. {zxl:.6f} {zyl:.6f} {max(2, round(zxl / 0.01))} {max(2, round(zyl / 0.01))}\n"
                     f"NESTOUT '{zid}' '{zid}.nest'")
    inp = f"""PROJECT 'golfe' '01'
SET NAUTICAL
MODE STATIONARY TWODIMENSIONAL
COORDINATES SPHERICAL
CGRID REGULAR {x0:.6f} {y0:.6f} 0. {(nx-1)*dx:.6f} {(ny-1)*dy:.6f} {nx-1} {ny-1} CIRCLE 72 0.04 0.5 30
INPGRID BOTTOM REGULAR {x0:.6f} {y0:.6f} 0. {nx-1} {ny-1} {dx:.8f} {dy:.8f} EXC -99.
READINP BOTTOM 1. 'bottom.txt' 1 0 FREE
BOUND SHAPESPEC JONSWAP 3.3 PEAK DSPR DEGREES
BOUNDSPEC SIDE WEST CCW CONSTANT PAR {hs} {tp} {ddir} 20.
BOUNDSPEC SIDE NORTH CCW CONSTANT PAR {hs} {tp} {ddir} 20.
BOUNDSPEC SIDE SOUTH CCW CONSTANT PAR {hs} {tp} {ddir} 20.
OFF QUADRUPL
OFF WCAPPING
BREAKING
FRICTION JONSWAP CONSTANT 0.038
TRIAD
NUMERIC STOPC 0.005 0.01 0.005 99.5 STAT 60
{chr(10).join(nests)}
COMPUTE
STOP
"""
    open(os.path.join(d, "INPUT"), "w").write(inp)
    return [n.split("'")[1] for n in nests]

def calcul(mere, zones, exe, ddir, out):
    for hs in TAILLES:
        for tp in PERIODES:
            d = f"mere_{ddir}_{tp}_{hs}"
            ids = prepare(mere, zones, d, hs, tp, ddir)
            t = time.time()
            subprocess.run([exe], cwd=d, stdout=open(os.path.join(d, "swan.log"), "w"), stderr=subprocess.STDOUT)
            o = os.path.join(out, f"{ddir}_{tp}_{hs}"); os.makedirs(o, exist_ok=True)
            ok = 0
            for zid in ids:
                f = os.path.join(d, f"{zid}.nest")
                if os.path.exists(f) and os.path.getsize(f) > 0:
                    os.replace(f, os.path.join(o, f"{zid}.nest")); ok += 1
            err = [l.strip() for l in open(os.path.join(d, "PRINT"), errors="replace") if "rror" in l][:3] if os.path.exists(os.path.join(d, "PRINT")) else ["pas de PRINT"]
            print(f"golfe dir {ddir} tp {tp} hs {hs} : {ok}/{len(ids)} bords, {time.time() - t:.0f} s {err}", flush=True)

if __name__ == "__main__":
    if sys.argv[1] == "grossir": grossir(sys.argv[2], sys.argv[3])
    else: calcul(sys.argv[2], sys.argv[3], sys.argv[4], int(sys.argv[5]), sys.argv[6])
