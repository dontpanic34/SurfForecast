"""python3 5b_quatre.py <dossier travail> : le tri à quatre critères (houle, exposition, forme de la côte, abri). Un spot n'est un doublon que si les
quatre sont pareils. Les 41 spots d'origine ne sont jamais proposés comme doublons. Écrit tri4.json. À lancer après 4b, 4c et 7_aquitaine.py."""
import sys, json, importlib, numpy as np
m = importlib.import_module("5_tri"); sure = importlib.import_module("4d_expositions").sure; ecart = m.ecart; ici = __file__.rsplit("/", 1)[0]
Q = json.load(open(ici + "/seuils4.json")); s0 = np.array(m.SEUILS["moyen"][:3])
FINS = lambda s: s["region"] in ("Landes", "Pays Basque") and s["lat"] <= 43.682      # Hossegor à Hendaye : une autre étude, à fonds fins, est en cours

def criteres(a, b, p, q=Q, niv="moyen"):
    """Pour chaque critère : True si les deux spots diffèrent (None si on ne peut pas juger)."""
    x, y = a["t"], b["t"]; R = dict(houle=None if p is None else m.houle_differente(p, niv), exposition=None, forme=None, abri=None)
    if a["nom"] in m.ABRITES or b["nom"] in m.ABRITES: R["abri"] = True
    if not x or not y: return R
    R["exposition"] = bool(round(float(ecart(x["expo"], y["expo"])), 1) >= q["exposition"])
    if x["creux"] is not None and y["creux"] is not None: R["forme"] = abs(x["creux"] - y["creux"]) >= q["creux"]
    k = {"forêt": "foret", "ville": "ville"}; v = lambda t, d: t[k[d]] if d in k else 1 - t["foret"] - t["ville"]
    sol = x["derriere"] != y["derriere"] and max(abs(v(x, d) - v(y, d)) for d in (x["derriere"], y["derriere"])) >= q["derriere"]
    R["abri"] = bool(R["abri"] or abs(x["dune"] - y["dune"]) >= q["dune"] or sol); return R

def trier(S, C, pareil, saut=lambda i, j: False):
    """Spots d'origine d'abord, puis les plus connus. Un spot rejoint le spot gardé le plus proche qui a les mêmes valeurs."""
    c = lambda i, j: C.get((min(i, j), max(i, j))); va = lambda i, r: c(i, r) is not None and pareil(i, r)
    ordre = sorted(range(len(S)), key=lambda i: (not S[i]["avant"], m.CONNUS.index(S[i]["nom"]) if S[i]["nom"] in m.CONNUS else 999, i)); reps = []
    for i in ordre:
        if S[i]["avant"] or not any(va(i, r) for r in reps): reps.append(i)
    def saute(i, r): return any(o not in (i, r) and c(i, o) and c(o, r) and c(i, o)["km"] < c(i, r)["km"] and c(o, r)["km"] < c(i, r)["km"] and saut(i, o) and saut(o, r) for o in reps)
    while True:
        avec = [None] * len(S); seul = None
        for i in ordre:
            if i in reps: continue
            ch = [(c(i, r)["km"], r) for r in reps if va(i, r) and not saute(i, r)]
            if not ch: seul = i; break
            avec[i] = min(ch)[1]
        if seul is None: return avec
        reps.append(seul)

if __name__ == "__main__":
    tr = sys.argv[1]; P, S, C = m.preparer(tr); T = json.load(open(tr + "/terrain.json")); SW = json.load(open(tr + "/swan.json"))["paires"]
    for s in S: s["t"] = T.get(s["nom"])
    print("non mesurés :", [s["nom"] for s in S if not s["t"]])
    def tout(q=Q, niv="moyen", quels=("houle", "exposition", "forme", "abri")):
        K = {k: criteres(S[k[0]], S[k[1]], c["p"], q, niv) for k, c in C.items()}; g = lambda i, j: K[min(i, j), max(i, j)]
        return K, trier(S, C, lambda i, j: all(g(i, j)[x] is False for x in quels), lambda i, j: g(i, j)["houle"] is not False)
    K, A = tout(); g = lambda i, j: K[min(i, j), max(i, j)]; n = lambda A: sum(x is not None for x in A); _, B = tout(quels=("houle",))
    print("doublons :", n(A), "; houle seule :", n(B))
    for x in ("exposition", "forme", "abri"): print("  houle +", x, ":", n(tout(quels=("houle", x))[1]), "; sans le critère", x, ":", n(tout(quels=tuple(k for k in ("houle", "exposition", "forme", "abri") if k != x))[1]))
    for nom, q in (("exposition 8°", dict(Q, exposition=8)), ("exposition 15°", dict(Q, exposition=15)), ("creux 35 m", dict(Q, creux=35)), ("creux 75 m", dict(Q, creux=75)), ("dune 3,5 m", dict(Q, dune=3.5)), ("dune 7,5 m", dict(Q, dune=7.5))): print("  avec", nom, ":", n(tout(q)[1]))
    for v in ("serré", "large"): print("  houle au seuil", v, ":", n(tout(niv=v)[1]))
    I = {s["nom"]: i for i, s in enumerate(S)}; i, j = I["Le Gurp"], I["Montalivet"]; print("contrôle Le Gurp / Montalivet :", g(i, j), S[i]["t"], S[j]["t"])
    # sauvés : doublons sur la houle seule, plus doublons à quatre critères ; ce qui les sépare de leur représentant « houle »
    sauves = {}
    for i, r in enumerate(B):
        if r is not None and A[i] is None: sauves[i] = [x for x in ("exposition", "forme", "abri") if g(i, r)[x] is not False]
    print("sauvés :", len(sauves), {x: sum(x in v for v in sauves.values()) for x in ("exposition", "forme", "abri")}, "par un seul critère :", {x: [S[i]["nom"] for i, v in sauves.items() if v == [x]] for x in ("exposition", "forme", "abri")}, "aucun direct :", [S[i]["nom"] for i, v in sauves.items() if not v])
    def doutes(i, r):
        D = []; x, y = S[i]["t"], S[r]["t"]; k = (min(i, r), max(i, r)); p = C[k]["p"]
        if .3 <= p["part"] <= .7: D.append("houle : le résultat change selon le point de calcul")
        if ecart(x["expo"], y["expo"]) >= 8: D.append("exposition proche du seuil")
        if any(ecart(x[a], y[a]) >= 10 for a in ("expo600", "expo2400") if x[a] is not None and y[a] is not None): D.append("exposition différente si on la mesure sur 600 m ou 2,4 km")
        if abs(x["creux"] - y["creux"]) >= 40: D.append("forme proche du seuil")
        if abs(x["dune"] - y["dune"]) >= 4: D.append("dune proche du seuil")
        for s in (S[i], S[r]):
            t = s["t"]
            if t["trait"] > 400: D.append(f"{s['nom']} : position à {t['trait']} m du rivage")
            if t["trait"] <= 400 and not sure(dict(t, trait=0)): D.append(f"{s['nom']} : exposition mesurée peu sûre")
            if ecart(t["expo"], s["face"]) > 15: D.append(f"{s['nom']} : exposition mesurée loin de celle de l'appli")
        e = SW.get(f"{k[0]}-{k[1]}")
        if e and e > s0[0]: D.append(f"SWAN voit {e*100:.0f} % d'écart de hauteur")
        return D
    json.dump(dict(spots=[dict(nom=s["nom"], region=s["region"], lat=s["lat"], lon=s["lon"], face=s["face"], avant=s["avant"], fins=FINS(s), digue=m.ABRITES.get(s["nom"]), t=s["t"], avec=A[i], avec_houle=B[i], sauve=sauves.get(i),
        doutes=doutes(i, A[i]) if A[i] is not None else []) for i, s in enumerate(S)], paires={f"{i}-{j}": dict(km=c["km"], med=list(c["p"]["med"]) if c["p"] else None, crit=K[i, j]) for (i, j), c in C.items()}), open(tr + "/tri4.json", "w"), ensure_ascii=False, default=lambda x: x.item())
    for i, r in enumerate(A):
        if r is not None: print(S[i]["region"], "|", S[i]["nom"], "->", S[r]["nom"], round(C[min(i, r), max(i, r)]["km"], 1), "|", S[i]["t"]["expo"], S[r]["t"]["expo"], "|", S[i]["t"]["creux"], S[r]["t"]["creux"], "|", S[i]["t"]["dune"], S[r]["t"]["dune"], S[i]["t"]["derriere"], S[r]["t"]["derriere"], "| FINS" if FINS(S[i]) else "", doutes(i, r))
