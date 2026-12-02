"""Essai SWAN (modèle de vagues côtier de l'université de Delft) sur une zone de la côte, pour une houle du large donnée.

  python3 swan_essai.py prepare <bathy.tif> <dossier> <hs> <tp> <dir> <points.json>
  python3 swan_essai.py lire <dossier> <sortie.json> <carte.png>

La carte des fonds (EMODnet, environ 100 m) donne la profondeur ; la houle entre par les bords ouest, nord et sud (SWAN ne garde que ce qui entre dans la zone) ; on relève la houle
calculée à 10 m et à 6 m de fond devant chaque plage, et on dessine la carte de la hauteur des vagues.
"""
import sys, os, json, math
import numpy as np

def prepare(tif, d, hs, tp, ddir, pts_json):
    import rasterio
    os.makedirs(d, exist_ok=True)
    r = rasterio.open(tif); a = r.read(1).astype(float); b = r.bounds
    ny, nx = a.shape; dx, dy = r.res
    # Variantes d'essai : « profmin:X » traite comme terre l'eau de moins de X m ; « estuaire » ferme l'estuaire de la Gironde
    # à l'est de la pointe de Grave. Par défaut, terre au-dessus de 0,3 m sous le niveau moyen.
    # L'estuaire est fermé par défaut : ses vasières très peu profondes faisaient perdre toute l'énergie au calcul
    # (zone Le Verdon–Montalivet, houles d'ouest), et il n'y a pas de pic à surfer à l'intérieur.
    var = os.environ.get("SWAN_VARIANTE", "base")
    if var == "base": var = "estuaire"
    seuil = 0.3
    for v in var.split("+"):
        if v.startswith("profmin:"): seuil = float(v.split(":")[1])
    depth = np.where(a < -seuil, -a, -99.0)
    if "estuaire" in var:
        yy = b.top - (np.arange(a.shape[0]) + 0.5) * r.res[1]; xx = b.left + (np.arange(a.shape[1]) + 0.5) * r.res[0]
        depth[np.ix_(yy > 45.545, xx > -1.075)] = -99.0
    np.savetxt(os.path.join(d, "bottom.txt"), depth, fmt="%.1f")          # du nord au sud, d'ouest en est (idla=1)
    x0, y0 = b.left + dx / 2, b.bottom + dy / 2
    xlen, ylen = (nx - 1) * dx, (ny - 1) * dy
    mlat = (b.top + b.bottom) / 2; mx = 111320 * math.cos(math.radians(mlat)); my = 110574
    pts = json.load(open(pts_json)); rows = []; names = []
    def dep(la, lo):
        i = int((b.top - la) / dy); j = int((lo - b.left) / dx)
        return -a[i, j] if 0 <= i < ny and 0 <= j < nx else None
    for name, la, lo, fac in pts:
        for want in (10.0, 6.0):
            for k in range(1, 400):
                pla = la + k * 10 * math.cos(math.radians(fac)) / my; plo = lo + k * 10 * math.sin(math.radians(fac)) / mx
                h = dep(pla, plo)
                if h is not None and h >= want: break
            rows.append(f"{plo:.5f} {pla:.5f}"); names.append([name, want, k * 10])
    open(os.path.join(d, "points.txt"), "w").write("\n".join(rows) + "\n")
    json.dump(names, open(os.path.join(d, "points_noms.json"), "w"))
    # Houle aux bords : par défaut la houle du large, la même tout le long des bords ouest, nord et sud ; avec SWAN_NEST, la houle
    # calculée par le grand calcul du golfe (swan_mere.py) le long des bords de la zone (calcul imbriqué).
    nest = os.environ.get("SWAN_NEST")
    if nest:
        import shutil; shutil.copy(nest, os.path.join(d, "bord.nest"))
        bord = "BOUNDNEST1 NEST 'bord.nest' CLOSED"
    else:
        bord = f"""BOUND SHAPESPEC JONSWAP 3.3 PEAK DSPR DEGREES
BOUNDSPEC SIDE WEST CCW CONSTANT PAR {hs} {tp} {ddir} 20.
BOUNDSPEC SIDE NORTH CCW CONSTANT PAR {hs} {tp} {ddir} 20.
BOUNDSPEC SIDE SOUTH CCW CONSTANT PAR {hs} {tp} {ddir} 20."""
    diffr = os.environ.get("SWAN_DIFFRACTION", "DIFFRACTION")   # réglage de la diffraction (lissage ou arrêt) pour les essais
    inp = f"""PROJECT 'essai' '01'
SET NAUTICAL
MODE STATIONARY TWODIMENSIONAL
COORDINATES SPHERICAL
CGRID REGULAR {x0:.6f} {y0:.6f} 0. {xlen:.6f} {ylen:.6f} {nx-1} {ny-1} CIRCLE 72 0.04 0.5 30
INPGRID BOTTOM REGULAR {x0:.6f} {y0:.6f} 0. {nx-1} {ny-1} {dx:.8f} {dy:.8f} EXC -99.
READINP BOTTOM 1. 'bottom.txt' 1 0 FREE
{bord}
OFF QUADRUPL
OFF WCAPPING
BREAKING
FRICTION JONSWAP CONSTANT 0.038
TRIAD
{diffr}
NUMERIC STOPC 0.005 0.01 0.005 99.5 STAT 60
POINTS 'P' FILE 'points.txt'
TABLE 'P' NOHEADER 'points.tab' XP YP DEP HSIGN TPS DIR
BLOCK 'COMPGRID' NOHEADER 'hs.txt' LAY 1 HSIGN 1.
COMPUTE
STOP
"""
    open(os.path.join(d, "INPUT"), "w").write(inp)
    json.dump({"bounds": [b.left, b.bottom, b.right, b.top], "nx": nx, "ny": ny, "hs": hs, "tp": tp, "dir": ddir}, open(os.path.join(d, "cadre.json"), "w"))
    print("préparé", nx, "x", ny, "points", len(rows))

def lire(d, out, png):
    names = json.load(open(os.path.join(d, "points_noms.json"))); cadre = json.load(open(os.path.join(d, "cadre.json")))
    res = {"houle_du_large": {"hs": cadre["hs"], "tp": cadre["tp"], "dir": cadre["dir"]}, "points": []}
    for (name, want, dist), line in zip(names, open(os.path.join(d, "points.tab")).read().split("\n")):
        v = line.split()
        if len(v) < 6: continue
        hs = float(v[3])
        res["points"].append({"spot": name, "profondeur_visee": want, "a_m_de_la_plage": dist, "profondeur": float(v[2]),
                              "hs": hs, "rapport": round(hs / float(cadre["hs"]), 2), "tp": float(v[4]), "dir": float(v[5])})
        print(f"{name:28s} {want:4.0f} m de fond ({dist} m de la plage) : Hs {hs:.2f} m  × {hs/float(cadre['hs']):.2f}")
    json.dump(res, open(out, "w"), ensure_ascii=False, indent=1)
    try:
        import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
        # SWAN écrit le bloc par lignes de 6 valeurs au plus : on lit toutes les valeurs à la suite.
        H = np.array(open(os.path.join(d, "hs.txt")).read().split(), dtype=float).reshape(cadre["ny"], cadre["nx"])
        H = np.where(H <= 0, np.nan, H)
        l, bo, rgt, t = cadre["bounds"]
        fig, ax = plt.subplots(figsize=(7, 7), dpi=150)
        # Comme la carte des fonds (idla=1), SWAN écrit la ligne du nord en premier.
        im = ax.imshow(H, extent=[l, rgt, bo, t], origin="upper", cmap="turbo", vmin=0, vmax=float(cadre["hs"]) * 1.6)
        pts = [(float(b), float(a)) for a, b in (l.split() for l in open(os.path.join(d, "points.txt")) if l.strip())]
        for (name, want, dist), (plat, plon), p in zip(names, pts, res["points"]):
            if want != 6.0: continue
            ax.plot(plon, plat, "o", ms=4, mfc="white", mec="black")
            ax.annotate(f"{name.split(' ', 1)[-1]} {p['hs']:.1f} m", (plon, plat), xytext=(6, 0), textcoords="offset points", fontsize=7,
                        color="black", bbox=dict(boxstyle="round,pad=0.15", fc="white", ec="none", alpha=0.8))
        fig.colorbar(im, ax=ax, fraction=0.04, label="hauteur des vagues Hs (m)")
        ax.set_title(f"SWAN : houle {cadre['hs']} m, {cadre['tp']} s, {cadre['dir']}°")
        ax.set_aspect(1 / math.cos(math.radians((t + bo) / 2)))
        plt.savefig(png, bbox_inches="tight")
    except Exception as e:
        print("carte impossible :", e)

if __name__ == "__main__":
    if sys.argv[1] == "prepare": prepare(sys.argv[2], sys.argv[3], *sys.argv[4:7], sys.argv[7])
    else: lire(sys.argv[2], sys.argv[3], sys.argv[4])
