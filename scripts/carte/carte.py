#!/usr/bin/env python3
"""Fabrique les fichiers communs de la carte « Où surfer » : hauteur des vagues, période, direction et vent sur l'Atlantique.

Aucun téléphone ne demande la grille à Open-Meteo : cette tâche la relève quatre fois par jour et écrit huit petits fichiers,
un par modèle (et la moyenne), que l'appli lit tels quels. Usage : python3 carte.py <dossier de sortie>

- Points : points.json (mer seulement), 2 degrés autour de l'Europe et 4 degrés sur tout l'Atlantique.
- Vagues : hauteur totale (houle et mer du vent), période moyenne, direction. Vent : vitesse moyenne et direction à 10 m.
- Moyenne : vagues avec les mêmes poids que l'appli (`waveConsensusWeights`) ; vent, médiane des trois modèles.
- GFS donne 0 m sur ses cases de terre, même au bord : on prend la case de mer voisine, sinon le point est laissé à ses voisins.
- Coût : environ 16 demandes et 1 600 points par passage (moins de 10 000 par jour, 600 par minute : pauses comprises).
Source : Open-Meteo.com (CC BY 4.0), données transformées (arrondies, moyenne, pas de 3 h).

Format (texte, pour que l'hébergeur le compresse tout seul) :
  ligne 1 : surflog-carte 1 <vagues|vent> <modèle> <début, s> <pas, h> <nombre de pas> <fabriqué le, s>
  puis par grille : <nom> <lat sud> <lon ouest> <pas, degrés> <nb lat> <nb lon> <masque : 0 terre, 1 mer, 2 mer sans valeur>
  puis, sur une ligne par grille et par variable (A, D, et P pour les vagues) : les points « 1 » à la suite, tous leurs pas,
  un caractère de ! à ~ (94 valeurs) par pas, écart avec le pas d'avant modulo 94.
"""
import datetime, json, math, os, statistics, sys, time, urllib.error, urllib.request

ICI = os.path.dirname(os.path.abspath(__file__))
VAGUES = {"ECMWF": "ecmwf_wam025", "MF-WAM": "meteofrance_wave", "GFS": "ncep_gfswave025"}
VENT = {"ECMWF": "ecmwf_ifs025", "GFS": "gfs_seamless", "ICON": "icon_seamless"}
MARIN = "https://marine-api.open-meteo.com/v1/marine"
METEO = "https://api.open-meteo.com/v1/forecast"
VV = ("wave_height", "wave_direction", "wave_period")
WW = ("wind_speed_10m", "wind_direction_10m")
PAS, NPAS, N = 3, 58, 94


def lire(url):
    for essai in range(8):
        try:
            with urllib.request.urlopen(url, timeout=90) as r:
                d = json.load(r)
            return d if isinstance(d, list) else [d]
        except (urllib.error.URLError, TimeoutError, ValueError) as e:
            print("nouvel essai :", getattr(e, "reason", e), flush=True)
            time.sleep(65 if getattr(e, "code", 0) == 429 else 10)
    raise SystemExit("Open-Meteo ne répond pas : les anciens fichiers restent en place")


def relever(hote, pts, variables, modeles, jours, pause=13):
    """Par point : {modèle: [séries des variables]} toutes les 3 h ; None = pas de donnée."""
    sortie = []
    for i in range(0, len(pts), 100):
        lot = pts[i:i + 100]
        url = "%s?latitude=%s&longitude=%s&hourly=%s&models=%s&start_date=%s&end_date=%s&timezone=GMT" % (
            hote, ",".join(str(p[0]) for p in lot), ",".join(str(p[1]) for p in lot), ",".join(variables),
            ",".join(modeles.values()), jours[0], jours[1])
        if hote == MARIN:
            url += "&cell_selection=sea"
        for d in lire(url):
            h = d["hourly"]
            r = {}
            for nom, api in modeles.items():
                series = [h.get("%s_%s" % (v, api)) or h.get(v) or [] for v in variables]
                r[nom] = [s[21::PAS][:NPAS] + [None] * (NPAS - len(s[21::PAS][:NPAS])) for s in series]
            sortie.append(r)
        time.sleep(pause)
    return sortie


def prolonger(s):
    """Un trou ou une fin manquante garde la dernière valeur connue ; None si tout manque."""
    connus = [x for x in s if x is not None]
    if len(connus) < NPAS // 2:
        return None
    out, dernier = [], connus[0]
    for x in s:
        dernier = x if x is not None else dernier
        out.append(dernier)
    return out


def poids(heures):   # comme waveConsensusWeights dans l'appli
    gfs = max(0.0, min(1.0, (heures - 36) / 24)) / 6
    return {"MF-WAM": (1 - gfs) / 2, "ECMWF": (1 - gfs) / 2, "GFS": gfs}


def angle(x, y):
    return (math.degrees(math.atan2(y, x)) + 360) % 360


def moyenne_vagues(r):
    """Hauteur, direction et période moyennes ; sans MF-WAM ni ECMWF, GFS seul."""
    out = [[], [], []]
    for t in range(NPAS):
        w = {m: p for m, p in poids(t * PAS - PAS).items() if r.get(m) and p > 0}
        if not w:
            w = {m: 1.0 for m in r if r[m]}
        if not w:
            return None
        s = sum(w.values())
        out[0].append(sum(p * r[m][0][t] for m, p in w.items()) / s)
        out[1].append(angle(sum(p * math.cos(math.radians(r[m][1][t])) for m, p in w.items()),
                            sum(p * math.sin(math.radians(r[m][1][t])) for m, p in w.items())))
        out[2].append(sum(p * r[m][2][t] for m, p in w.items()) / s)
    return out


def moyenne_vent(r):
    la = [m for m in r if r[m]]
    if not la:
        return None
    out = [[], []]
    for t in range(NPAS):
        out[0].append(statistics.median(r[m][0][t] for m in la))
        out[1].append(angle(sum(r[m][0][t] * math.cos(math.radians(r[m][1][t])) for m in la),
                            sum(r[m][0][t] * math.sin(math.radians(r[m][1][t])) for m in la)))
    return out


def code(genre, v, x):
    """Une valeur en un nombre de 0 à 93 (voir `SeaGrid.kt` pour la lecture)."""
    if v == "D":
        return round(x / 4) % 90
    if v == "P":
        return max(0, min(93, round(x * 4)))
    u, saut = (0.1, 0.35) if genre == "vagues" else (1.0, 3.0)   # fin au début, plus large ensuite
    c = x / u if x < 60 * u else 60 + (x - 60 * u) / saut
    return max(0, min(93, round(c)))


def suite(codes):
    avant, s = 0, []
    for c in codes:
        s.append(chr(33 + (c - avant) % N))
        avant = c
    return "".join(s)


def ecrire(dossier, genre, modele, grilles, valeurs, debut, maintenant):
    noms = "ADP" if genre == "vagues" else "AD"
    lignes = ["surflog-carte 1 %s %s %d %d %d %d" % (genre, modele, debut, PAS, NPAS, maintenant)]
    corps = []
    for g, G in grilles.items():
        masque = ["0"] * (len(G["lats"]) * len(G["lons"]))
        la = []
        for i, r in zip(G["mer"], valeurs[g]):
            masque[i] = "1" if r else "2"
            if r:
                la.append(r)
        if len(la) < len(G["mer"]) * 0.7:
            raise SystemExit("%s %s : trop de points manquants sur %s, rien n'est écrit" % (genre, modele, g))
        lignes.append("%s %g %g %g %d %d %s" % (g, G["lats"][0], G["lons"][0], G["pas"], len(G["lats"]), len(G["lons"]), "".join(masque)))
        for k, v in enumerate(noms):
            corps.append("".join(suite([code(genre, v, x) for x in r[k]]) for r in la))
    nom = "%s-%s.txt" % (genre, modele.lower())
    with open(os.path.join(dossier, nom), "w", encoding="ascii") as f:
        f.write("\n".join(lignes + corps) + "\n")
    print(nom, os.path.getsize(os.path.join(dossier, nom)), flush=True)


def tout_ecrire(dossier, grilles, place, vagues, vent, debut, maintenant):
    for genre, donnees, modeles, moy in (("vagues", vagues, VAGUES, moyenne_vagues), ("vent", vent, VENT, moyenne_vent)):
        for m in ["moyenne", *modeles]:
            val = [moy(r) if m == "moyenne" else r[m] for r in donnees]
            ecrire(dossier, genre, m, grilles, {g: val[a:b] for g, (a, b) in place.items()}, debut, maintenant)


def main(dossier):
    os.makedirs(dossier, exist_ok=True)
    grilles = json.load(open(os.path.join(ICI, "points.json")))
    maintenant = int(time.time())
    jour = datetime.datetime.fromtimestamp(maintenant, datetime.timezone.utc).date()
    jours = (jour - datetime.timedelta(1), jour + datetime.timedelta(7))
    debut = int(datetime.datetime(jour.year, jour.month, jour.day, tzinfo=datetime.timezone.utc).timestamp()) - PAS * 3600
    pts, place = [], {}
    for g, G in grilles.items():
        nlo = len(G["lons"])
        place[g] = (len(pts), len(pts) + len(G["mer"]))
        pts += [(G["lats"][i // nlo], G["lons"][i % nlo]) for i in G["mer"]]

    vagues = relever(MARIN, pts, VV, VAGUES, jours)
    # GFS : 0 m tout le temps n'est pas une prévision, c'est une case de terre. On essaie les cases voisines, vers le large d'abord.
    plat = lambda s: not any(s[0])
    for dla, dlo in [(0, -.25), (.25, 0), (-.25, 0), (0, .25), (0, -.5)]:
        vides = [i for i, r in enumerate(vagues) if plat(r["GFS"]) and any((r["ECMWF"][0] or [0]))]
        if not vides:
            break
        for i, r in zip(vides, relever(MARIN, [(pts[i][0] + dla, pts[i][1] + dlo) for i in vides], VV, {"GFS": VAGUES["GFS"]}, jours)):
            vagues[i]["GFS"] = r["GFS"]
    for r in vagues:
        lus = {m: [prolonger(s) for s in r[m]] for m in VAGUES}
        houle = any(any(lus[m][0] or [0]) for m in ("ECMWF", "MF-WAM"))   # les autres modèles voient des vagues ici
        for m, (h, d, p) in lus.items():
            a_terre = m == "GFS" and h is not None and not any(h) and houle
            r[m] = None if h is None or a_terre else [h, d or [0] * NPAS, p or [0] * NPAS]
    vent = relever(METEO, pts, WW, VENT, jours)
    for r in vent:
        for m in VENT:
            s = [prolonger(x) for x in r[m]]
            r[m] = s if all(s) else None

    tout_ecrire(dossier, grilles, place, vagues, vent, debut, maintenant)


if __name__ == "__main__":
    main(sys.argv[1])
