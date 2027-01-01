"""Carte d'une zone : houle autour du port et des digues, avec les spots.
  python3 cartes.py <dossier de travail> <fonds.npz> <zone> <cas ex. 292.5_13_mi_2> <titre> <sortie.png>"""
import sys, os, json, math, numpy as np
import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from swan_fin import *
W, fonds, zone, cas, titre, out = sys.argv[1:7]; F = np.load(fonds); z = F["z"]; ext = [F["lon"][0], F["lon"][-1], F["lat"][-1], F["lat"][0]]
H = float(cas.split("_")[-1]); niv = MAREES[cas.split("_")[2]]; sp = json.load(open(ICI + "/spots_fins.json"))[zone]
def panneau(ax, g, f, port):
    if not os.path.exists(f): ax.set_axis_off(); return None
    h = np.load(f)["hs"]; X = np.linspace(g[0], g[2], h.shape[1]); Y = np.linspace(g[3], g[1], h.shape[0]); zz = bloc({"z": z, "lon": F["lon"], "lat": F["lat"]}, g)[0]
    if port: zz = avec_ouvrages(zz, X, Y, zone, port == "avec")
    m = np.where((h <= 0.02) | (zz > niv - .05), np.nan, h); ax.set_facecolor("#e9e2d2")
    im = ax.pcolormesh(X, Y, m, cmap="turbo", vmin=0, vmax=1.5 * H, shading="nearest", rasterized=True); ax.contour(X, Y, zz, levels=[-20, -10, -5], colors="k", linewidths=.5, alpha=.6)
    if port != "sans":
        for l, p in segments(zone).values(): ax.plot(*zip(*p), color="black", lw=3 if port else 1.5, solid_capstyle="round")
    mx = 0
    for s in sp:
        if not (g[0] < s[2] < g[2] and g[1] < s[1] < g[3]): continue
        if not port and PORTS[zone][1] < s[1] < PORTS[zone][3] and zone != "z3": continue
        ax.plot(s[2], s[1], "o", ms=5, mfc="white", mec="black"); ax.annotate(s[0].split(" (")[0].replace("La Sud, entrée du port", "La Sud, port"), (s[2], s[1]), xytext=(7, 0), textcoords="offset points", fontsize=8, va="center", bbox=dict(boxstyle="round,pad=.15", fc="white", ec="none", alpha=.8))
    ax.set_aspect(1 / math.cos(math.radians((g[1] + g[3]) / 2))); ax.set_xticks([]); ax.set_yticks([]); return im
pq = [v for v in ("avec", "sans") if os.path.exists(f"{W}/{zone}port_{v}_{cas}/res.npz")]
large = zone == "z3"
fig, ax = plt.subplots(*((1 + len(pq), 1) if large else (1, 1 + len(pq))), figsize=(9, 13) if large else (17, 11), constrained_layout=True, squeeze=False); ax = ax.ravel()
im = panneau(ax[0], ZONES[zone], f"{W}/{zone}_{cas}/res.npz", None); ax[0].set_title("Toute la zone (maille 40 m)", fontsize=11)
for a, v in zip(ax[1:], pq): panneau(a, PORTS[zone], f"{W}/{zone}port_{v}_{cas}/res.npz", v); a.set_title("De près, " + ("avec les digues" if v == "avec" else "sans les digues (essai)"), fontsize=11)
fig.colorbar(im, ax=ax.tolist(), shrink=.6, label="hauteur de la houle, Hs (m)"); fig.suptitle(titre, fontsize=14)
fig.text(.01, .002, "Fonds : Shom - IGN, Litto3D Nouvelle-Aquitaine 2020-2022 ; Shom, MNT HOMONIM. Digues : photo IGN. Calcul : SWAN (TU Delft). Traits : 5, 10 et 20 m de fond. Bancs de sable du jour du relevé.", fontsize=7)
fig.savefig(out, dpi=130)
