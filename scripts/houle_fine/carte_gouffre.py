"""Deux cartes côte à côte : avec le gouffre, et gouffre comblé (essai).  python3 carte_gouffre.py <w> <w_sg> <fonds.npz> <fonds_sg.npz> <sortie.png>"""
import sys, os, json, math, numpy as np
import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from swan_fin import *
W, Wg, f, fg, out = sys.argv[1:6]; g = (-1.505, 43.615, -1.4275, 43.695, 0.0005, 0.00036); Z = ZONES["z1"]; sp = json.load(open(ICI + "/spots_fins.json"))["z1"]
fig, ax = plt.subplots(1, 2, figsize=(13, 9), constrained_layout=True)
for a, d, fd, t in ((ax[0], W, f, "Avec le gouffre (réalité)"), (ax[1], Wg, fg, "Gouffre comblé (essai)")):
    h = np.load(f"{d}/z1_292.5_13_mi_2/res.npz")["hs"]; F = np.load(fd); zz = bloc({"z": F["z"], "lon": F["lon"], "lat": F["lat"]}, Z)[0]
    X = np.linspace(Z[0], Z[2], h.shape[1]); Y = np.linspace(Z[3], Z[1], h.shape[0]); a.set_facecolor("#e9e2d2")
    im = a.pcolormesh(X, Y, np.where((h <= .02) | (zz > 0), np.nan, h), cmap="turbo", vmin=0, vmax=3, shading="nearest", rasterized=True)
    a.contour(X, Y, zz, levels=[-100, -50, -20, -10, -5], colors="k", linewidths=.5, alpha=.6, linestyles="solid")
    for l, p in segments("z1").values(): a.plot(*zip(*p), color="black", lw=2)
    for s in sp:
        if g[1] < s[1] < g[3] and s[0] not in ("Notre Dame", "La Sud, plage contre la digue nord", "La Sud (point de l'appli)"):
            a.plot(s[2], s[1], "o", ms=5, mfc="white", mec="black"); a.annotate(s[0].split(" (")[0].replace("La Sud, entrée du port", "La Sud, port"), (s[2], s[1]), xytext=(8, 7 if "Sud" in s[0] else (-5 if "Estacade" in s[0] else 0)), textcoords="offset points", fontsize=8, va="center", bbox=dict(boxstyle="round,pad=.15", fc="white", ec="none", alpha=.85))
    a.set_xlim(g[0], g[2] + .006); a.set_ylim(g[1], g[3]); a.set_aspect(1 / math.cos(math.radians(43.65))); a.set_xticks([]); a.set_yticks([]); a.set_title(t)
fig.colorbar(im, ax=ax, shrink=.7, label="hauteur de la houle, Hs (m)"); fig.suptitle("Rôle du gouffre : houle ouest-nord-ouest 2 m, 13 s, mi-marée", fontsize=13)
fig.text(.01, .002, "Fonds : Shom - IGN, Litto3D 2020-2022 ; Shom, MNT HOMONIM. Calcul : SWAN (TU Delft). Traits : 5, 10, 20, 50, 100 m de fond.", fontsize=7)
fig.savefig(out, dpi=130)
