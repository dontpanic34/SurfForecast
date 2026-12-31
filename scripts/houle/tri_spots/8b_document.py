"""python3 8b_document.py <dossier travail> > tableaux.md : tableaux du tri à quatre critères pour docs/TRI_SPOTS.md. À lancer après 5b_quatre.py."""
import sys, json, importlib, collections
sure = importlib.import_module("4d_expositions").sure; ecart = importlib.import_module("commun").ecart
D = json.load(open(sys.argv[1] + "/tri4.json")); S = D["spots"]; Q = json.load(open(__file__.rsplit("/", 1)[0] + "/seuils4.json"))
fr = lambda x, n=0: f"{x:.{n}f}".replace(".", ",").replace("-", "−"); g = lambda i, j: D["paires"][f"{min(i, j)}-{max(i, j)}"]; nom = lambda i: S[i]["nom"]
def forme(t):
    c = t["creux"]
    return "?" if c is None else f"anse, {fr(c)} m" if c >= 50 else f"pointe, {fr(-c)} m" if c <= -50 else f"droite ({'+' if c >= 0 else '−'}{abs(c)} m)"
houle = lambda p: f"{p['med'][0]*100:.0f} % · {fr(p['med'][1], 1)} s · {p['med'][2]:.0f}°"
abri = lambda t: f"{fr(t['dune'])} m, {t['derriere']}"
NOMS = dict(exposition="exposition", forme="forme", abri="abri")
def valeurs(i, j, x):
    a, b = S[i]["t"], S[j]["t"]
    if x == "exposition": return f"exposition {fr(a['expo'])}° / {fr(b['expo'])}°"
    if x == "forme": return "forme non mesurée" if a["creux"] is None or b["creux"] is None else f"forme : {forme(a)} / {forme(b)}"
    d = [n for n in (i, j) if S[n]["digue"]]; return ("digue à " + " et ".join(nom(n) for n in d) if d else "") + ("" if d and abs(a["dune"] - b["dune"]) < Q["dune"] else (" ; " if d else "") + f"derrière : {abri(a)} / {abri(b)}")
dbl = [i for i, s in enumerate(S) if s["avec"] is not None]
def tab(I):
    print("| Doublon | De | Distance | Houle, écart | Exposition | Forme | Dune et arrière | Doute |\n|---|---|---|---|---|---|---|---|")
    for i in I: s = S[i]; j = s["avec"]; a, b = s["t"], S[j]["t"]; print(f"| **{s['nom']}** ({s['region']}) | {nom(j)} | {fr(g(i,j)['km'],1)} km | {houle(g(i,j))} | {fr(a['expo'])}° / {fr(b['expo'])}° | {forme(a)} / {forme(b)} | {abri(a)} / {abri(b)} | {' ; '.join(s['doutes'])} |")
net = [i for i in dbl if not S[i]["fins"] and not S[i]["doutes"]]; dou = [i for i in dbl if not S[i]["fins"] and S[i]["doutes"]]; fins = [i for i in dbl if S[i]["fins"]]
print(f"### Nets : {len(net)}\n"); tab(net); print(f"\n### Douteux : {len(dou)}\n"); tab(dou); print(f"\n### Attend l'essai fonds fins : {len(fins)}\n"); tab(fins)
print("\n## Par région\n\n| Région | Spots | Doublons | dont en attente | Sauvés par un des trois nouveaux critères |\n|---|---|---|---|---|"); reg = collections.OrderedDict()
for i, s in enumerate(S): reg.setdefault(s["region"], []).append(i)
for r, I in list(reg.items()) + [("**Total**", range(len(S)))]: print(f"| {r} | {len(I)} | {sum(S[i]['avec'] is not None for i in I)} | {sum(S[i]['avec'] is not None and S[i]['fins'] for i in I)} | {sum(bool(S[i]['sauve']) for i in I)} |")
sv = [i for i, s in enumerate(S) if s["sauve"]]
print(f"\n## Spots sauvés par les nouveaux critères : {len(sv)}\n\nMême houle calculée que le spot de comparaison, mais au moins un autre critère diffère.\n")
for x in NOMS: print(f"- **{NOMS[x].capitalize()}** : {sum(x in S[i]['sauve'] for i in sv)} spots, dont {sum(S[i]['sauve'] == [x] for i in sv)} par ce seul critère : {', '.join(nom(i) for i in sv if S[i]['sauve'] == [x])}.")
def juste(i):
    if len(S[i]["sauve"]) > 1 or S[i]["digue"] or S[S[i]["avec_houle"]]["digue"]: return False
    a, b = S[i]["t"], S[S[i]["avec_houle"]]["t"]; x = S[i]["sauve"][0]
    return dict(exposition=lambda: ecart(a["expo"], b["expo"]) < 12, forme=lambda: a["creux"] is not None and b["creux"] is not None and abs(a["creux"] - b["creux"]) < 60, abri=lambda: a["derriere"] == b["derriere"] and abs(a["dune"] - b["dune"]) < 6)[x]()
print(f"- **Sauvés de justesse** (un seul critère, à peine au-dessus du seuil) : {', '.join(nom(i) for i in sv if juste(i)) or 'aucun'}.")
print("\n| Spot | Même houle que | Distance | Ce qui les sépare |\n|---|---|---|---|")
for i in sv: s = S[i]; j = s["avec_houle"]; print(f"| {s['nom']} ({s['region']}) | {nom(j)} | {fr(g(i,j)['km'],1)} km | {' ; '.join(valeurs(i, j, x) for x in s['sauve'])} |")
V = [(float(ecart(s["t"]["expo"], s["face"])), s) for s in S]; V = sorted([x for x in V if x[0] >= 10], key=lambda x: -x[0])
print(f"\n## Expositions à 10° ou plus de l'appli : {len(V)} spots\n")
for v, titre in ((True, "Mesure sûre"), (False, "Mesure à vérifier sur photo (côte courbe, jetée, embouchure ou position fausse)")):
    L = [x for x in V if sure(x[1]["t"]) == v]; print(f"**{titre} : {len(L)}.** " + " ; ".join(f"{s['nom']} {s['face']}° → {fr(s['t']['expo'])}°" for _, s in L) + ".\n")
P = sorted([s for s in S if s["t"]["trait"] > 400], key=lambda s: -s["t"]["trait"]); print("## Positions à plus de 400 m du rivage\n\n" + ", ".join(f"{s['nom']} ({s['region']}, {s['t']['trait']} m)" for s in P) + ".")
print("\n## Les 403 mesures\n\n« Expo » : mesurée, puis celle de l'appli.")
for r, I in reg.items():
    print(f"\n### {r}\n\n| Spot | Expo | Forme | Dune et arrière | Tri |\n|---|---|---|---|---|")
    for i in I:
        s = S[i]; t = s["t"]; q = f"doublon de {nom(s['avec'])}" + (" (attend l'essai fonds fins)" if s["fins"] else "") if s["avec"] is not None else "à garder" + (", spot d'origine" if s["avant"] else "") + (f", sauvé par : {', '.join(s['sauve'])}" if s["sauve"] else "") + (", digue" if s["digue"] else "")
        print(f"| {s['nom']} | {fr(t['expo'])}°{'' if sure(t) else ' ?'} / {s['face']}° | {forme(t)} | {abri(t)} | {q} |")
