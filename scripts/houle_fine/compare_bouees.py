"""Rapport de houle Saint-Jean-de-Luz / Anglet : mesuré (CANDHIS, Cerema) contre SWAN (grille de côte à 100 m, mi-marée, 13 s).
  python3 compare_bouees.py <dossier de travail> <paires.json>"""
import sys, json, numpy as np
from scipy import ndimage as nd
W, P = sys.argv[1], json.load(open(sys.argv[2])); g = (-1.85, 43.345, -1.42, 43.795, 0.001, 0.001)
POS = {"anglet": (-1.6150, 43.53217), "sjl": (-1.681667, 43.408333)}; R = {}
for d in (270, 292.5, 315):
    r = np.load(f"{W}/cote_{d}_13_mi/res.npz"); R[d] = {n: float(nd.map_coordinates(r["hs"], [[(g[3] - la) / g[5]], [(lo - g[0]) / g[4]]], order=1)[0]) for n, (lo, la) in POS.items()}
    print(f"houle {d} : Anglet {R[d]['anglet']/2:.2f}, Saint-Jean-de-Luz {R[d]['sjl']/2:.2f} (part de la houle du large), rapport {R[d]['sjl']/R[d]['anglet']:.2f}")
D = sorted(R); m, p, a = [], [], []
for t, A, B in P:
    k = np.interp(A["d"], D, [R[d]["sjl"] / R[d]["anglet"] for d in D]); m.append(B["h"]); p.append(A["h"] * k); a.append(A["h"])
m, p, a = map(np.array, (m, p, a)); e = lambda x: (float(np.sqrt(((x - m) ** 2).mean())), float((x - m).mean()))
print(f"{len(m)} mesures, {P[0][0]} à {P[-1][0]}, Saint-Jean-de-Luz moyenne {m.mean():.2f} m")
for n, x in (("SWAN x Anglet mesuré", p), ("Anglet mesuré tel quel", a)): q, b = e(x); print(f"{n:26s} erreur quadratique {q:.2f} m ({100*q/m.mean():.0f} %), écart moyen {b:+.2f} m")
