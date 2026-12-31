"""python3 5_tri.py <dossier travail> : choisit les points de calcul, compare les spots voisins, propose un tri. Écrit tri.json et affiche les tableaux.
Seuils fixés avant de regarder les spots, d'après l'erreur du modèle aux bouées (4_bouees.py). Voir docs/TRI_SPOTS.md."""
import sys, re, json, itertools, numpy as np
from matplotlib.tri import Triangulation
from commun import spots, km, cap, ecart, fichier, AVANT

# hauteur (écart relatif), période (s), direction (°), orientation de plage (°, « au moins »)
SEUILS = json.load(open(__file__.rsplit("/", 1)[0] + "/seuils.json"))
ABRITES = json.load(open(__file__.rsplit("/", 1)[0] + "/abrites.json"))   # à côté d'une digue (4b_digues.py) : jamais regroupés sur la houle calculée
KM_MAX = 10          # on ne regroupe pas au-delà : le propriétaire accepte « même vent » à 5 ou 10 km, pas plus
# Tous les spots sont lus au même fond, 12 m sous les plus basses mers, droit devant la plage ; 8 m ou 4 m quand 12 m est trop loin, et une paire se compare toujours au même fond
MARGE = dict(WARP=2.5, MARP=.3)  # hauteur d'eau moyenne au-dessus des plus basses mers (ordre de grandeur)
MIN_H = dict(WARP=.5, MARP=.3)   # mers plus petites ignorées

CONNUS = """Biarritz;Hossegor;La Torche;Lacanau;Anglet;Hendaye;Guéthary;Capbreton;Seignosse;Saint-Jean-de-Luz;Bidart;Biscarrosse;Mimizan;Moliets;Messanges;Montalivet;Soulac;Le Cap Ferret;
Les Sables-d'Olonne;Longeville;La Tranche-sur-Mer;Quiberon;Le Porge;Carcans;Hourtin;Montalivet;Le Truc Vert;La Salie;Biscarrosse;Mimizan;Contis;Moliets;Vieux-Boucau;Les Casernes;Le Penon;Les Bourdaines;
Les Estagnots;La Gravière;Les Culs Nus;Santosha;La Piste (VVF);La Centrale;L'Estacade;Le Prévent;La Sud;Labenne Océan;Ondres Plage;Les Cavaliers;Les Sables d'Or;La Grande Plage;La Côte des Basques;Ilbarritz;
Parlementia;Lafitenia;Cenitz;Erromardie;Belharra;La Côte Sauvage;Pointe Espagnole;Chassiron;Les Huttes;Vert Bois;Saint-Trojan;Petit Bec;La Conche des Baleines;
Gros Jonc;Pontaillac;La Sauzaie;L'Aubraie;Sauveterre;Les Conches;La Terrière;Saint-Jean-de-Monts;Sion;Le Phare;Saint-Brevin-l'Océan;La Govelle;La Courance;L'Ermitage;
Le Loch;Les Kaolins;Donnant (Belle-Île);Port Blanc (Quiberon);Penthièvre (l'isthme);Kerhillio;La Barre d'Étel;Sainte-Barbe;Suscinio;
La Palue;Lostmarc'h;Goulien;Pors Carn;Tronoën;Penhors;La Baie des Trépassés;Cabestan;Le Kérou;Pentrez;Pen Hat;Kerloc'h;
Blancs Sablons;Le Dossen;Le Minou;Le Moulin de la Rive;Primel-Trégastel;Le Vougot;Trestraou;Trestel;Tresmeur;Sables-d'Or-les-Pins;Le Val-André;Les Rosaires;
Le Sillon;Longchamp;La Garde Guérin;Siouville;Sciotot;Vauville;Le Rozel;Collignon;Urville-Nacqueville;Étretat;Yport;Pourville;Le Havre;Sainte-Adresse;Trouville;Deauville;Les Petites Dalles;
Wissant;Wimereux;Le Portel;Hardelot;Berck;Malo-les-Bains;Palavas;Le Môle (Cap d'Agde);Leucate-Plage;La Grande-Motte;Carnon;Canet-Plage;
Carro;Le Verdon (Martigues);La Couronne;Le Prado;Les Saintes-Maries-de-la-Mer;L'Almanarre;Les Sablettes;Le Cap Saint-Louis;Bonnegrâce;Brutal Beach;Pampelonne;Cavalaire;Palm Beach;La Salis;
Capo di Feno;Algajola;Lozari;Le Liamone;Le Ricanto;La Tonnara;Sagone;Farinole;L'Ostriconi"""   # à mon jugement : à corriger par le propriétaire
CONNUS = [x.strip() for x in CONNUS.replace("\n", "").split(";")]
DOUTE = {"La Pointe du Cap Ferret", "Le Wharf", "Belharra", "Milady", "Sainte-Barbe (Saint-Jean-de-Luz)", "Pontaillac", "Les Vieilles", "La Barre d'Étel", "Kersiguénou", "Lesconil",
 "Pors Théolen", "Porz Naye", "Boutrouilles", "Déolen", "Le Minou", "Porsmoguer", "Sainte-Anne-du-Portzic", "Carteret", "Dieppe", "Fécamp", "Palavas", "Bonneveine",
 "Villefranche-sur-Mer", "Renécros", "Tizzano"}   # orientations douteuses de docs/SPOTS_AJOUTES.md

class Points:
    """Un « point » = les trois sommets d'une maille du modèle et leurs poids : la valeur est interpolée là où le fond voulu est atteint."""
    def __init__(self, tr):
        self.W = {}
        for m in ("WARP", "MARP"):
            z = dict(np.load(f"{tr}/{m}.npz")); z["fond"] = np.load(f"{tr}/{m}_fond.npy")
            z["ok"] = np.isfinite(z["hs"]).all(0) & np.isfinite(z["t0m1"]).all(0) & (np.nan_to_num(z["hs"]).max(0) > .05) & (z["fond"] > 0)
            for v in ("hs", "hsts", "t0m1", "dir"): z[v] = np.nan_to_num(z[v])      # les sommets sans valeur ont un poids nul
            z["cherche"] = Triangulation(z["lon"], z["lat"], z["tri"]).get_trifinder(); self.W[m] = z
    def rayon(self, s, m, angle, cote, fond, dmax):
        """Avance depuis la plage dans la direction donnée (décalée de `cote` km le long du rivage) jusqu'au fond voulu."""
        z = self.W[m]; r = np.arange(.1, dmax, .05); a = np.radians(angle); f = np.radians(s["face"]); kx = 111.32 * np.cos(np.radians(s["lat"]))
        x = s["lon"] + (r * np.sin(a) + cote * np.cos(f)) / kx; y = s["lat"] + (r * np.cos(a) - cote * np.sin(f)) / 110.574
        e = z["cherche"](x, y); k = np.where(e >= 0)[0]
        if not len(k): return None
        n = z["tri"][e[k]]; X, Y = z["lon"][n], z["lat"][n]; D = (Y[:, 1] - Y[:, 2]) * (X[:, 0] - X[:, 2]) + (X[:, 2] - X[:, 1]) * (Y[:, 0] - Y[:, 2])
        w0 = ((Y[:, 1] - Y[:, 2]) * (x[k] - X[:, 2]) + (X[:, 2] - X[:, 1]) * (y[k] - Y[:, 2])) / D; w1 = ((Y[:, 2] - Y[:, 0]) * (x[k] - X[:, 2]) + (X[:, 0] - X[:, 2]) * (y[k] - Y[:, 2])) / D
        w = np.c_[w0, w1, 1 - w0 - w1]; h = (w * z["fond"][n]).sum(1); j = np.where(h >= fond)[0]
        for j in j[:10]:
            v = w[j] * z["ok"][n[j]]
            if v.sum() > .6: return dict(n=n[j].tolist(), w=(v / v.sum()).tolist(), fond=float(h[j]), km=float(r[k[j]]), lat=float(y[k[j]]), lon=float(x[k[j]]))
        return None
    def candidats(self, s):
        """Pour chaque fond atteint (12, 8, 4 m) : le point retenu, puis les points de contrôle, 300 m de chaque côté au même fond, et un peu moins et plus profond."""
        m = min(self.W, key=lambda m: km(s["lat"], s["lon"], self.W[m]["lat"], self.W[m]["lon"]).min()); jeux = {}; q = 4
        for fond in (12, 8, 4):
            for k, (dmax, angles) in enumerate(((4, (0,)), (5, (-20, 20, -40, 40, -60, 60)))):
                L = [(p["km"], a, p) for a in angles if (p := self.rayon(s, m, s["face"] + a, 0, fond, dmax))]
                if L:
                    _, a, p = min(L, key=lambda x: x[0]); g = lambda c, f: self.rayon(s, m, s["face"] + a, c, f, dmax + 1)
                    jeux[fond] = [p, g(-.3, fond), g(.3, fond), g(0, fond * 10 / 12), g(0, fond * 15 / 12)]; q = min(q, {12: k, 8: 2, 4: 3}[fond]); break
        return m, jeux, q

    def serie(self, m, p, h="hs"):
        z = self.W[m]; n, w = p["n"], np.array(p["w"]); H = np.sqrt((z[h][:, n] ** 2 * w).sum(1)); T = (z["t0m1"][:, n] * w).sum(1); a = np.radians(z["dir"][:, n]); q = w * z["hs"][:, n] ** 2
        return H, T, np.degrees(np.arctan2((np.sin(a) * q).sum(1), (np.cos(a) * q).sum(1))) % 360, H < .45 * (p["fond"] + MARGE[m])   # dernier : pas en train de casser

def comparer(P, m, i, j, h="hs"):
    """Écarts types entre deux points : hauteur (relatif), période (s), direction (°)."""
    if i is None or j is None: return np.full(3, np.nan)
    if i["n"] == j["n"] and i["w"] == j["w"]: return np.zeros(3)
    a, b = P.serie(m, i, h), P.serie(m, j, h); k = a[3] & b[3] & ((a[0] + b[0]) / 2 > MIN_H[m]) & (np.minimum(a[0], b[0]) > .02)
    if k.sum() < 12: k = a[3] & b[3] & (np.minimum(a[0], b[0]) > .05)
    if k.sum() < 12: return np.full(3, np.nan)
    q = lambda x: float(np.sqrt(np.mean(x[k] ** 2)))
    with np.errstate(all="ignore"): return np.array([q(2 * (a[0] - b[0]) / (a[0] + b[0])), q(a[1] - b[1]), q(ecart(a[2], b[2]))])

COMBI = [(0, 0), (0, 1), (0, 2), (1, 0), (2, 0), (1, 1), (1, 2), (2, 1), (2, 2), (3, 3), (4, 4)]   # toujours à fond égal

def paire(P, A, B):
    """Médiane sur toutes les combinaisons des points possibles, points choisis, et part des combinaisons au-dessus du seuil moyen."""
    f = [x for x in A["jeux"] if x in B["jeux"]]      # le plus grand fond atteint par les deux
    if A["m"] != B["m"] or not f: return None
    X = np.array([comparer(P, A["m"], A["jeux"][f[0]][i], B["jeux"][f[0]][j]) for i, j in COMBI])
    if np.isnan(X).all(): return None
    s = np.array(SEUILS["moyen"][:3])
    return dict(med=np.nanmedian(X, 0), choix=X[0], part=float(np.mean((X[~np.isnan(X).any(1)] > s).any(1))))

def houle_differente(p, niv="moyen"): return p is None or bool((p["med"] > np.array(SEUILS[niv][:3])).any())

def trier(P, S, C, niv="moyen", orient=True):
    """Dans l'ordre : spots d'avant le 31 décembre, spots connus, les autres. Un spot est gardé si aucun spot déjà gardé n'a la même prévision.
    Ensuite chacun va au spot gardé le plus proche parmi ceux qui conviennent, sans sauter par-dessus un spot gardé dont la houle est différente."""
    c = lambda i, j: C.get((min(i, j), max(i, j))); autre = lambda i, j: houle_differente(c(i, j)["p"], niv)
    va = lambda i, r: c(i, r) is not None and not autre(i, r) and not (orient and ecart(S[i]["face"], S[r]["face"]) >= SEUILS[niv][3])
    ordre = sorted(range(len(S)), key=lambda i: (not S[i]["avant"], CONNUS.index(S[i]["nom"]) if S[i]["nom"] in CONNUS else 999, i)); reps = []
    for i in ordre:
        if not any(va(i, r) for r in reps): reps.append(i)
    def saute(i, r): return any(o not in (i, r) and c(i, o) and c(o, r) and c(i, o)["km"] < c(i, r)["km"] and c(o, r)["km"] < c(i, r)["km"] and autre(i, o) and autre(o, r) for o in reps)
    while True:
        avec = [None] * len(S); seul = None
        for i in ordre:
            if i in reps: continue
            ch = [(c(i, r)["km"], r) for r in reps if va(i, r) and not saute(i, r)]
            if not ch: seul = i; break
            avec[i] = min(ch)[1]
        if seul is None: break
        reps.append(seul)
    # Le représentant d'un groupe est son spot le plus connu, s'il a la même prévision que tous les autres du groupe.
    for r in list(reps):
        G = [i for i in range(len(S)) if avec[i] == r]
        for i in ordre[:ordre.index(r)]:
            if i in G and all(va(i, o) for o in G + [r] if o != i):
                for o in G + [r]: avec[o] = i
                avec[i] = None; break
    if orient: avec = [None if s["nom"] in ABRITES else r for s, r in zip(S, avec)]
    return avec

class Swan:
    def __init__(self):
        t = fichier("PeakCoefficientsData.kt"); g = lambda k: [float(x) for x in re.search(rf"val {k} = \w+\((.*?)\)", t, re.S)[1].replace("\n", " ").split(",") if x.strip()]
        self.D, self.T, self.H, self.la, self.lo = map(np.array, (g("directions"), g("periods"), g("sizes"), g("lat"), g("lon")))
        x = "".join(re.findall(r'"([0-9a-f]+)"', t[t.index("val coefs"):]))
        self.c = np.array([int(x[i:i + 2], 16) for i in range(0, len(x), 2)]).reshape(len(self.la), 2, 11, 6) / 100
    def point(self, s):
        d = km(s["lat"], s["lon"], self.la, self.lo); i = int(d.argmin()); return i if d[i] < 1.5 else None
    def coef(self, i, d, T, H):
        def br(xs, x): x = np.clip(x, xs[0], xs[-1]); k = np.clip(np.searchsorted(xs, x, "right") - 1, 0, len(xs) - 2); return k, (x - xs[k]) / (xs[k + 1] - xs[k])
        (a, fa), (b, fb), (c, fc) = br(self.H, H), br(self.D, d), br(self.T, T); r = 0
        for x, y, z in itertools.product((0, 1), repeat=3): r = r + self.c[i, a + x, b + y, c + z] * abs(1 - x - fa) * abs(1 - y - fb) * abs(1 - z - fc)
        return r

def preparer(tr):
    P = Points(tr); S = spots(); av = {s["nom"] for s in spots(AVANT)}
    for s in S:
        s["avant"] = s["nom"] in av; s["m"], s["jeux"], s["qual"] = P.candidats(s)
    C = {}
    for i, j in itertools.combinations(range(len(S)), 2):
        if S[i]["region"] == S[j]["region"]:
            d = float(km(S[i]["lat"], S[i]["lon"], S[j]["lat"], S[j]["lon"]))
            if d <= KM_MAX: C[i, j] = dict(km=d, p=paire(P, S[i], S[j]))
    return P, S, C

if __name__ == "__main__":
    tr = sys.argv[1]; P, S, C = preparer(tr); regs = list(dict.fromkeys(s["region"] for s in S))
    print("qualité des points (0 : 12 m droit devant ; 1 : 12 m de biais ; 2 : 8 m ; 3 : 4 m ; 4 : aucun) :", {q: sum(s["qual"] == q for s in S) for q in range(5)}, [s["nom"] for s in S if s["qual"] >= 2])
    R = {}
    for niv in SEUILS:
        for o in (False, True): R[niv, o] = trier(P, S, C, niv, o)
    print("\nrégion ; spots ; houle seule : serré, moyen, large ; houle + orientation : serré, moyen, large")
    T = np.zeros(7, int)
    for r in regs:
        I = [i for i, s in enumerate(S) if s["region"] == r]; L = [len(I)] + [sum(R[n, o][i] is None for i in I) for o in (False, True) for n in SEUILS]; T += L; print(r, *L, sep=" ; ")
    print("TOTAL", *T, sep=" ; ")
    json.dump(dict(spots=[{**{k: v for k, v in s.items() if k != 'jeux'}, 'pts': next(iter(s['jeux'].values()), []), "avec": R["moyen", True][i], "avec_houle": R["moyen", False][i], "avec_serre": R["serré", True][i], "avec_large": R["large", True][i]} for i, s in enumerate(S)],
        paires=[dict(i=i, j=j, km=c["km"], med=list(c["p"]["med"]), choix=list(c["p"]["choix"]), part=c["p"]["part"]) for (i, j), c in C.items() if c["p"]]), open(f"{tr}/tri.json", "w"))
