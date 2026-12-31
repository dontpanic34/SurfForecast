"""python3 5_tri.py <dossier travail> : choisit les points de calcul, compare les spots voisins, propose un tri. Écrit tri.json et affiche les tableaux.
Seuils fixés avant de regarder les spots, d'après l'erreur du modèle aux bouées (4_bouees.py). Voir docs/TRI_SPOTS.md."""
import sys, re, json, itertools, numpy as np
from commun import spots, km, cap, ecart, fichier, AVANT

# hauteur (écart relatif), période (s), direction (°), orientation de plage (°, « au moins »)
SEUILS = json.load(open(__file__.rsplit("/", 1)[0] + "/seuils.json"))
KM_MAX = 10          # on ne regroupe pas au-delà : le propriétaire accepte « même vent » à 5 ou 10 km, pas plus
FOND = (8, 30)       # fonds visés, m sous les plus basses mers ; élargis à (5, 60) s'il n'y a rien
CIBLE = 12           # fond auquel on ramène toutes les hauteurs (effet du fond sur la hauteur, vagues de face)
MIN_H = dict(WARP=.5, MARP=.3)   # mers plus petites ignorées

CONNUS = """Lacanau;Le Porge;Carcans;Hourtin;Montalivet;Le Truc Vert;La Salie;Biscarrosse;Mimizan;Contis;Moliets;Vieux-Boucau;Les Casernes;Le Penon;Les Bourdaines;
Les Estagnots;La Gravière;Les Culs Nus;Santosha;La Piste (VVF);Labenne Océan;Ondres Plage;Les Cavaliers;Les Sables d'Or;La Grande Plage;La Côte des Basques;Ilbarritz;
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

def cg(d, T):
    """Vitesse de groupe (théorie linéaire)."""
    w = 2 * np.pi / np.maximum(T, 2); k0 = w * w / 9.81; k = k0 / np.sqrt(np.tanh(k0 * d))
    for _ in range(12): k = k0 / np.tanh(k * d) * .5 + k * .5
    return w / k * .5 * (1 + 2 * k * d / np.sinh(np.minimum(2 * k * d, 500)))

class Points:
    def __init__(self, tr):
        self.W = {}
        for m in ("WARP", "MARP"):
            z = dict(np.load(f"{tr}/{m}.npz")); z["fond"] = np.load(f"{tr}/{m}_fond.npy"); self.W[m] = z
    def candidats(self, s):
        m = min(self.W, key=lambda m: km(s["lat"], s["lon"], self.W[m]["lat"], self.W[m]["lon"]).min()); z = self.W[m]
        r = km(s["lat"], s["lon"], z["lat"], z["lon"]); e = np.radians((cap(s["lat"], s["lon"], z["lat"], z["lon"]) - s["face"] + 180) % 360 - 180)
        ok = np.isfinite(z["hs"]).all(0) & np.isfinite(z["t0m1"]).all(0) & (np.median(z["hs"], 0) > 0.02)
        for lim, dmax, ang, q in ((FOND, 4, 60, 0), ((5, 60), 6, 75, 1), ((2, 200), 6, 180, 2)):
            c = np.where(ok & (z["fond"] >= lim[0]) & (z["fond"] <= lim[1]) & (r < dmax) & (np.abs(e) < np.radians(ang)))[0]
            if len(c): break
        else: return m, [], 3
        cout = np.abs(r[c] * np.sin(e[c])) / .5 + np.abs(np.log(z["fond"][c] / CIBLE)) / np.log(1.5) + r[c] / 3
        o = np.argsort(cout); c = c[o]; cout = cout[o]
        return m, [int(x) for x, y in zip(c[:3], cout[:3]) if y < cout[0] + 2], q
    def serie(self, m, i, h="hs"):
        z = self.W[m]; H, T = z[h][:, i], z["t0m1"][:, i]; d = z["fond"][i] + (2.5 if m == "WARP" else .3)
        H = H * np.sqrt(cg(d, T) / cg(CIBLE + (2.5 if m == "WARP" else .3), T))
        return H, T, z["dir"][:, i], z["hs"][:, i] < .45 * d      # dernier : pas en train de casser

def comparer(P, m, i, j, h="hs"):
    """Écarts types entre deux points : hauteur (relatif), période (s), direction (°)."""
    if i == j: return np.zeros(3)
    a, b = P.serie(m, i, h), P.serie(m, j, h); k = a[3] & b[3] & ((a[0] + b[0]) / 2 > MIN_H[m]) & (np.minimum(a[0], b[0]) > .02)
    if k.sum() < 12: k = a[3] & b[3] & (np.minimum(a[0], b[0]) > .05)
    if k.sum() < 12: return np.full(3, np.nan)
    q = lambda x: float(np.sqrt(np.mean(x[k] ** 2)))
    with np.errstate(all="ignore"): return np.array([q(2 * (a[0] - b[0]) / (a[0] + b[0])), q(a[1] - b[1]), q(ecart(a[2], b[2]))])

def paire(P, A, B):
    """Médiane sur toutes les combinaisons des points possibles, points choisis, et part des combinaisons au-dessus du seuil moyen."""
    if A["m"] != B["m"] or not A["pts"] or not B["pts"]: return None
    X = np.array([comparer(P, A["m"], i, j) for i, j in itertools.product(A["pts"], B["pts"])])
    if np.isnan(X).all(): return None
    s = np.array(SEUILS["moyen"][:3])
    return dict(med=np.nanmedian(X, 0), choix=X[0], part=float(np.mean((X > s).any(1))))

def houle_differente(p, niv="moyen"): return p is None or bool((p["med"] > np.array(SEUILS[niv][:3])).any())

def trier(P, S, C, niv="moyen", orient=True):
    """Dans l'ordre : spots d'avant le 31 décembre, spots connus, les autres. Chacun rejoint le représentant le plus proche qui a la même prévision, sinon il reste."""
    ordre = sorted(range(len(S)), key=lambda i: (not S[i]["avant"], CONNUS.index(S[i]["nom"]) if S[i]["nom"] in CONNUS else 999, i)); reps = []
    for i in ordre:
        s = S[i]; ch = []
        for r in reps:
            t = S[r]; d = C.get((min(i, r), max(i, r)))
            if t["region"] != s["region"] or d is None or d["km"] > KM_MAX or houle_differente(d["p"], niv): continue
            if orient and ecart(s["face"], t["face"]) >= SEUILS[niv][3]: continue
            ch.append((d["km"], r))
        if ch: s["avec"] = min(ch)[1]
        else: s["avec"] = None; reps.append(i)
    return [s["avec"] for s in S]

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
        s["avant"] = s["nom"] in av; s["m"], s["pts"], s["qual"] = P.candidats(s)
    C = {}
    for i, j in itertools.combinations(range(len(S)), 2):
        if S[i]["region"] == S[j]["region"]:
            d = float(km(S[i]["lat"], S[i]["lon"], S[j]["lat"], S[j]["lon"]))
            if d <= KM_MAX: C[i, j] = dict(km=d, p=paire(P, S[i], S[j]))
    return P, S, C

if __name__ == "__main__":
    tr = sys.argv[1]; P, S, C = preparer(tr); regs = list(dict.fromkeys(s["region"] for s in S))
    print("qualité des points (0 bon, 1 élargi, 2 repli, 3 aucun) :", {q: sum(s["qual"] == q for s in S) for q in range(4)}, [s["nom"] for s in S if s["qual"] >= 2])
    R = {}
    for niv in SEUILS:
        for o in (False, True): R[niv, o] = trier(P, S, C, niv, o)
    print("\nrégion ; spots ; houle seule : serré, moyen, large ; houle + orientation : serré, moyen, large")
    T = np.zeros(7, int)
    for r in regs:
        I = [i for i, s in enumerate(S) if s["region"] == r]; L = [len(I)] + [sum(R[n, o][i] is None for i in I) for o in (False, True) for n in SEUILS]; T += L; print(r, *L, sep=" ; ")
    print("TOTAL", *T, sep=" ; ")
    json.dump(dict(spots=[{**s, "avec": R["moyen", True][i], "avec_houle": R["moyen", False][i], "avec_serre": R["serré", True][i], "avec_large": R["large", True][i]} for i, s in enumerate(S)],
        paires=[dict(i=i, j=j, km=c["km"], med=list(c["p"]["med"]), choix=list(c["p"]["choix"]), part=c["p"]["part"]) for (i, j), c in C.items() if c["p"]]), open(f"{tr}/tri.json", "w"))
