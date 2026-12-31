"""python3 8_document.py <dossier travail> > tableaux.md : tableaux par région pour docs/TRI_SPOTS.md. À lancer après 5_tri.py et 7_aquitaine.py."""
import sys, json, importlib, numpy as np
m = importlib.import_module("5_tri"); tr = sys.argv[1]; J = json.load(open(f"{tr}/tri.json")); S = J["spots"]; s0 = np.array(m.SEUILS["moyen"][:3])
Q = {(p["i"], p["j"]): p for p in J["paires"]}; SW = json.load(open(f"{tr}/swan.json"))["paires"]; X = {1: "point pris de biais", 2: "point à 8 m de fond", 3: "point à 4 m de fond", 4: "aucun point utilisable"}
g = lambda i, j: Q.get((min(i, j), max(i, j))); fr = lambda x: str(x).replace(".", ","); nom = lambda i: S[i]["nom"]
def ecarts(p): return f"{p['med'][0]*100:.0f} % · {fr(round(p['med'][1], 1))} s · {p['med'][2]:.0f}°"
def solide(p): x = p["part"]; return "net" if x < .3 or x > .7 else "limite"
tot = [0] * 4; vieux = []; vent = []; reg = {}
for i, s in enumerate(S): reg.setdefault(s["region"], []).append(i)
corps = []
for r, I in reg.items():
    k = sum(S[i]["avec"] is None for i in I); h = sum(S[i]["avec_houle"] is None for i in I); a = sum(S[i]["avec_serre"] is None for i in I); b = sum(S[i]["avec_large"] is None for i in I)
    corps.append(f"\n### {r} : {len(I)} spots, {k} à garder\n\nSeuil serré : {a}. Seuil large : {b}. Houle seule, sans l'orientation : {h}.\n\n| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |\n|---|---|---|---|---|---|---|---|")
    for i in I:
        s = S[i]; n = []; j = s["avec"]
        if s["avant"]: n.append("**déjà dans l'appli avant le 31 décembre**")
        if s["qual"]: n.append(X[s["qual"]])
        if s["nom"] in m.DOUTE: n.append("orientation douteuse")
        b = m.ABRITES.get(s["nom"])
        if b: n.append(f"digue ou jetée à {b['m']} m : la houle calculée n'en tient sans doute pas compte")
        if j is None:
            V = [(max(np.array(p["med"]) / s0), o) for o in I if o != i and S[o]["avec"] is None and (p := g(i, o))]
            W = [(p["km"], o) for o in I if o != i and S[o]["avec"] is None and (p := g(i, o)) and not (np.array(p["med"]) > s0).any() and m.ecart(s["face"], S[o]["face"]) >= m.SEUILS["moyen"][3]]
            t = "à garder"
            if W: j = min(W)[1]; t = "à garder (même houle, vent différent)"; vent.append((i, j))
            elif V:
                j = min(V)[1]
                if not (np.array(g(i, j)["med"]) > s0).any(): n.append("écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare")
            elif s["qual"] == 4 or any(g(i, o) is None for o in I if o != i and float(m.km(s["lat"], s["lon"], S[o]["lat"], S[o]["lon"])) <= m.KM_MAX): t = "à garder (non jugé)"
            elif not b: n.append("aucun voisin à moins de 10 km" if not any(g(i, o) for o in I if o != i) else "")
            if b: t = "abrité, à garder à part"
        else:
            t = f"à regrouper avec **{nom(j)}**"
            if s["avant"]: vieux.append((i, j))
            e = SW.get(f"{min(i,j)}-{max(i,j)}")
            if e and e > s0[0]: n.append(f"désaccord : SWAN voit {e*100:.0f} % d'écart de hauteur")
        p = g(i, j) if j is not None else None
        corps.append(f"| {s['nom']} | {t} | {nom(j) if j is not None else '-'} | {fr(round(p['km'], 1)) + ' km' if p else '-'} | {ecarts(p) if p else '-'} | {s['face']}°{' / ' + str(S[j]['face']) + '°' if j is not None else ''} | {solide(p) if p else '-'} | {', '.join(x for x in n if x)} |")
print("## Les spots d'avant le 31 décembre qui seraient regroupés\n\n| Spot | Avec | Distance | Écart de houle | Orientations | Résultat |\n|---|---|---|---|---|---|")
for i, j in vieux: p = g(i, j); print(f"| {nom(i)} | {nom(j)}{' (lui aussi ancien)' if S[j]['avant'] else ''} | {fr(round(p['km'],1))} km | {ecarts(p)} | {S[i]['face']}° / {S[j]['face']}° | {solide(p)} |")
print("\n## Même houle, mais l'orientation change l'effet du vent\n\n| Spot | Même houle que | Distance | Orientations | Écart | Remarque |\n|---|---|---|---|---|---|")
vu = set()
for i, j in vent:
    if (j, i) in vu: continue
    vu.add((i, j)); d = float(m.ecart(S[i]["face"], S[j]["face"])); print(f"| {nom(i)} ({S[i]['region']}) | {nom(j)} | {fr(round(g(i,j)['km'],1))} km | {S[i]['face']}° / {S[j]['face']}° | {d:.0f}° | {'orientation douteuse : ' + ', '.join(nom(x) for x in (i, j) if nom(x) in m.DOUTE) if nom(i) in m.DOUTE or nom(j) in m.DOUTE else ''} |")
print("\n## Détail par région"); print("\n".join(corps))
