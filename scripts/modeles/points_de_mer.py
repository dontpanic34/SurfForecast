#!/usr/bin/env python3
"""Pour chaque spot, le point où lire GFS Wave quand on choisit un site qui l'affiche seul (réglage « Modèle »).

Les cases de GFS Wave font 16 et 25 km : près de la côte, la plus proche est parfois à moitié sur la terre (le 1er janvier 2027 à
Montalivet, 2,1 m contre 6,3 m dans la case voisine), ou tout à fait (zéro vague). On compare à Auto (moyenne de MF-WAM et d'ECMWF lus au spot), pendant le quart des heures le plus gros de 13 jours : c'est par grosse mer que la
case de terre écrase tout. Sous 70 %, on avance vers le large, dans l'axe de la plage, jusqu'à la première case qui s'en approche.
Une case plus forte (spot abrité) est gardée : c'est bien ce que dit ce modèle.

Usage : python3 points_de_mer.py <SurfSpotsData.kt> <SeaPoints.kt>     (refait la table ; à relancer quand des spots s'ajoutent,
puis `scripts/gefs/gefs.py --cases` sur les deux fichiers)
"""
import concurrent.futures, json, math, re, sys, time, urllib.error, urllib.request

MODELES = ["ncep_gfswave016", "ncep_gfswave025", "meteofrance_wave", "ecmwf_wam"]
PAS = [0.0, 0.1, 0.17, 0.25, 0.34, 0.45]   # degrés vers le large
BAS, VISE = 0.7, (0.8, 1.4)


def releve(points):
    url = "https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=wave_height&models=%s&past_days=7&forecast_days=6" % (
        ",".join("%.3f" % p[0] for p in points), ",".join("%.3f" % p[1] for p in points), ",".join(MODELES))
    for essai in range(4):
        try:
            reponse = json.load(urllib.request.urlopen(url, timeout=60))
            break
        except urllib.error.HTTPError as e:
            if e.code != 429 or essai == 3 or b"inute" not in e.read():
                raise
            time.sleep(61)
    sortie = []
    for lieu in reponse:
        sortie.append([[x or 0.0 for x in lieu["hourly"]["wave_height_" + m]] for m in MODELES])
    return sortie


def choisir(points, valeurs, k):
    """Le point à lire pour le modèle [k], ou None si celui du spot convient."""
    mf, ec = valeurs[0][2], valeurs[0][3]
    mer = [(a + b) / 2 if a and b else a or b for a, b in zip(mf, ec)]
    grosses = sorted(range(len(mer)), key=lambda h: -mer[h])[:len(mer) // 4]
    moyenne = lambda serie: sum(serie[h] for h in grosses) / len(grosses)
    repere, valeurs = moyenne(mer), [[moyenne(s) for s in v] for v in valeurs]
    if repere < 0.1 or valeurs[0][k] >= BAS * repere:
        return None
    for p, v in list(zip(points, valeurs))[1:]:
        if VISE[0] * repere <= v[k] <= VISE[1] * repere:
            return p
    utiles = [(abs(math.log(v[k] / repere)), p) for p, v in zip(points, valeurs) if v[k] > 0.05]
    meilleur = min(utiles)[1] if utiles else None
    return None if meilleur == points[0] else meilleur


def main(catalogue, sortie):
    texte = open(catalogue, encoding="utf-8").read()
    spots = [(n, float(a), float(b), int(f) if f.isdigit() else 270)
             for n, a, b, f in re.findall(r'SurfSpotItem\("([^"]+)",\s*(-?[\d.]+),\s*(-?[\d.]+)(?:,\s*(\d+|null))?', texte)]
    tous = [[(round(a + d * math.cos(math.radians(f)), 2) if d else a, round(b + d * math.sin(math.radians(f)) / math.cos(math.radians(a)), 2) if d else b) for d in PAS]
            for _, a, b, f in spots]
    plats = sum(tous, [])
    with concurrent.futures.ThreadPoolExecutor(3) as ex:
        valeurs = sum(ex.map(releve, [plats[i:i + 80] for i in range(0, len(plats), 80)]), [])
    lignes, comptes = [], [0, 0]
    for i, (nom, *_ ) in enumerate(spots):
        v = valeurs[i * len(PAS):(i + 1) * len(PAS)]
        pts = [choisir(tous[i], v, k) for k in (0, 1)]
        if any(pts):
            comptes = [c + (p is not None) for c, p in zip(comptes, pts)]
            lignes.append(nom + ";" + ";".join("%.2f,%.2f" % p if p else "" for p in pts))
    lignes = sorted(set(lignes))
    with open(sortie, "w", encoding="utf-8") as f:
        f.write('''package com.surfcast.surfforecast

/**
 * Où lire GFS Wave quand la case la plus proche du spot est sur la terre, ou à moitié : « spot;point à 16 km;point à 25 km ». Un champ vide :
 * le spot lui-même convient. Table faite par `scripts/modeles/points_de_mer.py` ; ne sert qu'au réglage « Modèle », jamais à Auto.
 */
internal const val SEA_POINTS = """
%s
"""
''' % "\n".join(lignes))
    print(len(spots), "spots,", comptes[0], "déplacés à 16 km,", comptes[1], "à 25 km")


main(sys.argv[1], sys.argv[2])
