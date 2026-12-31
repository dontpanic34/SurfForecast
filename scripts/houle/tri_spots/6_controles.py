"""python3 6_controles.py <dossier travail> : contrôle du choix des points, causes des différences, orientation, sensibilité. À lancer après 5_tri.py."""
import sys, json, importlib, numpy as np
m = importlib.import_module("5_tri"); km, ecart = m.km, m.ecart
tr = sys.argv[1]; P, S, C = m.preparer(tr); s0 = np.array(m.SEUILS["moyen"][:3])
print("1. Même plage, points déplacés de 300 m au même fond : part des spots au-dessus du seuil moyen (hauteur, période, direction, l'un des trois), et médianes")
tout = []
for r in dict.fromkeys(s["region"] for s in S):
    X = []
    for s in S:
        if s["region"] == r and s["jeux"]:
            p = next(iter(s["jeux"].values())); x = np.array([m.comparer(P, s["m"], p[0], p[k]) for k in (1, 2)])
            if not np.isnan(x).all(): X.append(np.nanmean(x, 0))
    X = np.array(X); tout.append(X); print("  ", r, len(X), np.round((X > s0).mean(0), 2), round((X > s0).any(1).mean(), 2), np.round(np.median(X, 0), 2))
X = np.concatenate(tout); print("   FRANCE", len(X), np.round((X > s0).mean(0), 2), round((X > s0).any(1).mean(), 2), np.round(np.median(X, 0), 3), "9 fois sur 10 sous", np.round(np.percentile(X, 90, 0), 2))
print("2. Paires de voisins (10 km au plus)")
L = [(i, j, c["km"], c["p"]) for (i, j), c in C.items() if c["p"]]; D = [x for x in L if m.houle_differente(x[3])]
M = np.array([x[3]["med"] for x in D]) > s0; print("  ", len(L), "paires,", len(D), "différentes ; hauteur, période, direction en cause :", np.round(M.mean(0), 2), "; une seule en cause :", np.round([(M[:, k] & (M.sum(1) == 1)).mean() for k in range(3)], 2))
print("   résultat fragile (30 à 70 % des combinaisons de points au-dessus du seuil) :", sum(.3 <= x[3]["part"] <= .7 for x in L))
print("3. Orientation : écart d'orientation entre voisins (5 km au plus) ; paires ; écart médian hauteur, période, direction ; part de houles différentes")
for fa, nom in ((lambda s: True, "France"), (lambda s: s["region"] in ("Gironde", "Landes", "Pays Basque"), "Aquitaine")):
    for a, b in ((0, 5), (10, 20), (25, 40), (45, 85), (90, 180)):
        Y = [x for x in L if x[2] <= 5 and a <= ecart(S[x[0]]["face"], S[x[1]]["face"]) <= b and fa(S[x[0]])]
        if len(Y) > 4: print("  ", nom, f"{a} à {b}°", len(Y), np.round(np.median([x[3]["med"] for x in Y], 0), 2), round(np.mean([m.houle_differente(x[3]) for x in Y]), 2), "distance médiane", round(np.median([x[2] for x in Y]), 1))
print("4. Sensibilité, total France (seuil moyen, houle seule puis avec orientation)")
n = lambda C: [sum(x is None for x in m.trier(P, S, C, "moyen", o)) for o in (False, True)]
print("   base", n(C))
for k in (5, 15):
    if k == 5: C2 = {x: y for x, y in C.items() if y["km"] <= 5}; print("   5 km au plus au lieu de 10 :", n(C2))
def refaire(): return {(i, j): dict(km=c["km"], p=m.paire(P, S[i], S[j])) for (i, j), c in C.items()}
b = dict(m.MIN_H); m.MIN_H.update(WARP=1, MARP=.6); print("   mers de plus de 1 m (Méditerranée 0,6 m) seulement :", n(refaire())); m.MIN_H.update(b)
t = {k: P.W[k]["hs"].copy() for k in P.W}
large = np.nanpercentile(P.W["WARP"]["hs"], 95, axis=1); calme = large < np.median(large); print("   moitié la plus calme / la plus grosse des heures (Atlantique, repère au 95e centile :", round(float(np.median(large)), 1), "m) :", end=" ")
for sel in (calme, ~calme):
    W = P.W["WARP"]; g = {v: W[v] for v in ("hs", "t0m1", "dir", "hsts")}
    for v in g: W[v] = g[v][sel]
    C3 = refaire(); print(n(C3), end=" ")
    for v in g: W[v] = g[v]
print()
