#!/usr/bin/env python3
"""Fabrique le fichier commun de la houle GEFS (modèle par défaut de Surf-Forecast) pour tous les spots de l'appli.

GEFS, c'est 31 calculs du même modèle américain ; on en montre la moyenne. Aucun téléphone ne va chercher les 31 calculs :
cette tâche lit la moyenne déjà faite par la NOAA (fichiers publics `noaa-gefs-pds`, 0,25 degré, toutes les 3 h) et n'en garde
que les cases de mer voisines des spots (cases.json).

- Hauteur totale et période de pic : la moyenne de la NOAA, contrôlée le 1er janvier 2027 contre les 31 calculs (égales).
- Direction : la NOAA moyenne les degrés un par un, ce qui est faux autour du nord (350 et 10 donnent 180). Une vraie moyenne
  en vecteur demanderait les 31 calculs, 1,4 Go par passage. On la corrige avec le calcul de contrôle (c00) : à plus de
  40 degrés d'écart, c'est lui qu'on garde.
- Coût : environ 150 Mo lus chez la NOAA par passage, aucun appel à Open-Meteo.

Usage : python3 gefs.py <dossier de sortie>        (demande : pip install eccodes numpy)
        python3 gefs.py --cases <SurfSpotsData.kt> <SeaPoints.kt>  refait cases.json quand des spots s'ajoutent
Format (texte) :
  ligne 1 : surflog-gefs 1 <début, s> <pas, h> <nombre de pas> <fabriqué le, s>
  puis une ligne par case : <lat> <lon>;<hauteurs, cm>;<périodes, dixièmes de s>;<directions, degrés>
  chaque série : la première valeur, puis l'écart avec la précédente, séparés par des espaces.
"""
import concurrent.futures, datetime, json, math, os, re, sys, time, urllib.error, urllib.request

import eccodes
import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
BASE = "https://noaa-gefs-pds.s3.amazonaws.com/gefs.%s/%s/wave/gridded/gefs.wave.t%sz.%s.global.0p25.f%03d.grib2"
PAS, FIN = 3, 192   # 8 jours : la semaine de l'appli, même avec un calcul de la veille
ECART_MAX = 40.0


def lire(url, debut=None, fin=None):
    demande = urllib.request.Request(url, headers={} if debut is None else {"Range": "bytes=%d-%s" % (debut, fin)})
    for essai in range(4):
        try:
            with urllib.request.urlopen(demande, timeout=60) as r:
                return r.read()
        except urllib.error.HTTPError as e:
            if e.code in (403, 404):
                raise
            time.sleep(5)
        except (urllib.error.URLError, TimeoutError):
            time.sleep(5)
    raise SystemExit("la NOAA ne répond pas : l'ancien fichier reste en place")


def champs(jour, heure, calcul, echeance, noms):
    """Les champs [noms] d'une échéance, en grilles 721 x 1440 (90 N vers 90 S, 0 vers 359,75 E) ; NaN sur terre."""
    url = BASE % (jour, heure, heure, calcul, echeance)
    index = [l.split(":") for l in lire(url + ".idx").decode().splitlines() if l]
    sortie = {}
    for i, l in enumerate(index):
        if l[3] not in noms or l[3] in sortie:
            continue
        message = lire(url, int(l[1]), int(index[i + 1][1]) - 1 if i + 1 < len(index) else "")
        g = eccodes.codes_new_from_message(message)
        v = eccodes.codes_get_values(g).reshape(721, 1440)
        sortie[l[3]] = np.where(v == eccodes.codes_get(g, "missingValue"), np.nan, v)
        eccodes.codes_release(g)
    return sortie


def dernier_calcul(maintenant):
    """Le calcul le plus récent dont la dernière échéance utile est arrivée."""
    for recul in range(0, 48, 6):
        t = maintenant - datetime.timedelta(hours=recul)
        t = t.replace(hour=t.hour // 6 * 6, minute=0, second=0, microsecond=0)
        jour, heure = t.strftime("%Y%m%d"), t.strftime("%H")
        try:
            for calcul in ("mean", "c00"):
                lire(BASE % (jour, heure, heure, calcul, FIN) + ".idx")
            return t, jour, heure
        except urllib.error.HTTPError:
            continue
    raise SystemExit("aucun calcul GEFS complet depuis deux jours")


def direction(moyenne, controle):
    """La direction moyenne de la NOAA, sauf quand elle s'éloigne trop du calcul de contrôle (moyenne faussée autour du nord)."""
    ecart = np.abs((moyenne - controle + 180) % 360 - 180)
    return np.where(ecart > ECART_MAX, controle, moyenne)


def serie(valeurs):
    avant, s = 0, []
    for v in valeurs:
        s.append(str(int(v) - avant))
        avant = int(v)
    return " ".join(s)


def refaire_cases(fichiers):
    """Pour chaque spot du catalogue, et chaque point de mer de SeaPoints.kt, la case de mer la plus proche."""
    texte = "\n".join(open(f, encoding="utf-8").read() for f in fichiers)
    spots = [(float(a), float(b)) for a, b in re.findall(r"\b(-?\d{1,2}\.\d{2,}),\s*(-?\d{1,3}\.\d{2,})\b", texte)]
    t, jour, heure = dernier_calcul(datetime.datetime.now(datetime.timezone.utc))
    mer = ~np.isnan(champs(jour, heure, "mean", 24, ("HTSGW",))["HTSGW"])
    cases, loin = set(), 0
    for la, lo in spots:
        ci, cj, mieux = round((90 - la) * 4), round(lo * 4), None
        for i in range(ci - 4, ci + 5):
            for j in range(cj - 4, cj + 5):
                if mer[i, j % 1440]:
                    d = math.hypot(90 - i / 4 - la, (j / 4 - lo) * math.cos(math.radians(la)))
                    if mieux is None or d < mieux[0]:
                        mieux = (d, 90 - i / 4, j / 4)
        if mieux:
            cases.add(mieux[1:])
        else:
            loin += 1
    json.dump(sorted(cases), open(os.path.join(ICI, "cases.json"), "w"), separators=(",", ":"))
    print(len(spots), "spots,", len(cases), "cases,", loin, "sans mer proche")


def main(dossier):
    os.makedirs(dossier, exist_ok=True)
    cases = json.load(open(os.path.join(ICI, "cases.json")))
    li = [round((90 - la) * 4) for la, _ in cases]
    co = [round(lo * 4) % 1440 for _, lo in cases]
    t, jour, heure = dernier_calcul(datetime.datetime.now(datetime.timezone.utc))

    def echeance(h):
        m = champs(jour, heure, "mean", h, ("HTSGW", "PERPW", "DIRPW"))
        c = champs(jour, heure, "c00", h, ("DIRPW",))
        return m["HTSGW"][li, co], m["PERPW"][li, co], direction(m["DIRPW"][li, co], c["DIRPW"][li, co])

    heures = range(0, FIN + 1, PAS)
    with concurrent.futures.ThreadPoolExecutor(8) as lecteurs:
        h, p, d = (np.array(x) for x in zip(*lecteurs.map(echeance, heures)))   # [échéance][case]
    lignes = ["surflog-gefs 1 %d %d %d %d" % (t.timestamp(), PAS, len(heures), time.time())]
    for k, (la, lo) in enumerate(cases):
        if np.isnan(h[:, k]).any() or np.isnan(p[:, k]).any() or np.isnan(d[:, k]).any():
            continue
        lignes.append("%g %g;%s;%s;%s" % (la, lo, serie(np.rint(h[:, k] * 100)), serie(np.rint(p[:, k] * 10)), serie(np.rint(d[:, k]) % 360)))
    if len(lignes) - 1 < 0.9 * len(cases):
        raise SystemExit("trop de cases manquantes : l'ancien fichier reste en place")
    nom = os.path.join(dossier, "gefs.txt")
    with open(nom, "w", encoding="ascii") as f:
        f.write("\n".join(lignes) + "\n")
    print("calcul %s %s h :" % (jour, heure), len(lignes) - 1, "cases,", os.path.getsize(nom), "octets")


if __name__ == "__main__":
    refaire_cases(sys.argv[2:]) if sys.argv[1] == "--cases" else main(sys.argv[1])
