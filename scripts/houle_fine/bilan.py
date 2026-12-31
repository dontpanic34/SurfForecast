"""Tableau par spot et contrôles.  python3 bilan.py <mesures.json> <coefficients SWAN actuels.json> <zone>"""
import sys, os, json, math, numpy as np
R = json.load(open(sys.argv[1])); C = json.load(open(sys.argv[2])); zone = sys.argv[3]
SP = json.load(open(os.path.dirname(os.path.abspath(__file__)) + "/spots_fins.json"))[zone]
def br(xs, x): x = max(xs[0], min(xs[-1], x)); i = max(k for k in range(len(xs) - 1) if xs[k] <= x); return i, (x - xs[i]) / (xs[i + 1] - xs[i])
def actuel(la, lo, d, t, h):
    p = min(C["points"], key=lambda p: math.hypot(p["lat"] - la, (p["lon"] - lo) * .72)); (i, a), (j, b), (k, c) = br(C["directions"], d), br(C["periodes"], t), br(C["tailles"], h)
    q = lambda s, x, y: p["c6"][str(float(C["tailles"][s]))][x][y]; return sum(wa * wb * wc * q(k + kk, i + ii, j + jj) for ii, wa in ((0, 1 - a), (1, a)) for jj, wb in ((0, 1 - b), (1, b)) for kk, wc in ((0, 1 - c), (1, c)))
V = lambda e: (e.get("avec") or e["zone"])
D = {}
for e in R: D.setdefault(e["spot"], {})[(e["dir"], e["tp"], e["maree"], e["hs"])] = e
moy = lambda v: float(np.mean(v)) if len(v) else float("nan")
print(f"{'spot':42s} taille/houle ONO  O | c6 fin ONO O | c6 actuel ONO O | port avec/sans | 2 m 13 s ONO mi-marée")
for s in SP:
    E = D[s[0]]; n = s[0]; o = [n]
    r = lambda d: moy([V(e)[0] / k[3] for k, e in E.items() if k[0] == d and V(e)[0]]); c = lambda d: moy([V(e)[1] for k, e in E.items() if k[0] == d and k[2] == "mi" and V(e)[1]])
    a = lambda d: moy([actuel(s[1], s[2], d, k[1], k[3]) for k in E if k[0] == d and k[2] == "mi"]); ps = moy([e["avec"][0] / e["sans"][0] for e in E.values() if e.get("avec") and e.get("sans") and e["sans"][0]])
    ref = E.get((292.5, 13, "mi", 2)); print(f"{n:42s} {r(292.5):.2f} {r(270):.2f} | {c(292.5):.2f} {c(270):.2f} | {a(292.5):.2f} {a(270):.2f} | {ps:.2f} | {V(ref)[0] if ref and V(ref)[0] else float('nan'):.2f} m")
if zone == "z1":
    g = D["La Gravière"]; T = lambda n, k: V(D[n][k])[0]
    for s in SP:
        n = s[0]
        if n == "La Gravière": continue
        K = [k for k in g if T(n, k) and T("La Gravière", k)]; q = [T(n, k) / T("La Gravière", k) for k in K]
        rat = sorted({(k[0]) for k, x in zip(K, q) if x >= 1}); print(f"Gravière plus grosse que {n:42s} {sum(x < 1 for x in q)}/{len(q)}  rapport moyen {moy(q):.2f} (de {min(q):.2f} à {max(q):.2f}) ratés {rat}")
    for n in [s[0] for s in SP if "Sud" in s[0]]:
        q = [e["avec"][0] / e["sans"][0] for e in D[n].values() if e.get("avec") and e.get("sans")]; print("effet du port,", n, [round(x, 2) for x in sorted(q)])
