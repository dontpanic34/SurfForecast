#!/usr/bin/env python3
"""Ajoute au relevé du moment deux modèles de vagues de plus, aux mêmes bouées et aux mêmes heures que les autres :

- « GEFS » : la moyenne des 31 calculs de la NOAA (GEFS-Wave, 25 km, domaine public), lue sur le dépôt ouvert noaa-gefs-pds.
  Open-Meteo accepte le nom ncep_gefswave025 mais ne renvoie que des valeurs vides (constaté le 1er janvier 2027).
  La NOAA publie déjà la moyenne et l'écart entre calculs : 5 champs par échéance, environ 3 Mo, au lieu de 31 fichiers.
  Pas de 3 h ; les heures entre deux restent vides. Période de PIC. « wave_height_spread » : écart type entre les calculs (m).
  Direction : la NOAA fait une moyenne arithmétique, fausse autour du nord (359° et 1° donnent 180°). On ne la garde que si l'écart entre
  calculs est sous 40° : elle est alors à moins de 10° de la vraie moyenne vectorielle (vérifié sur les 31 calculs) ; sinon, vide.
  Écrit aussi gefs/dernier.json : les 8 jours devant chaque spot de France, pour l'appli (cm, dixièmes de s, degrés ; -1 : pas de valeur).
- « MARC » : WAVEWATCH III de l'Ifremer (projet MARC, suite de Previmer, arrêté le 15 décembre 2016), 200 m à la côte, 6 jours, Licence Ouverte.
  Lu aux nœuds les plus proches des bouées (marc_points.json). Période MOYENNE Tm02, et « wave_peak_period » à part.
  Ifremer annonce des arrêts irréguliers jusqu'en février 2027 : sans heure à venir, MARC est absent du relevé, et le fichier le dit.

Le fichier du relevé (data/runs/AAAA-MM-JJ/HHZ.json.gz) reçoit buoy_models[bouée].wave["GEFS"|"MARC"] et « modeles_ajoutes ».
Chaque modèle est indépendant : si l'un échoue, le relevé déjà écrit n'est pas touché pour autant.
Usage : modeles_plus.py <dossier data> [GEFS] [MARC]      Dépendances : numpy, eccodes (GEFS seulement)
"""
import concurrent.futures as cf, datetime as dt, glob, gzip, json, math, os, re, sys, time, urllib.error, urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
CFG = json.load(open(os.path.join(HERE, "spots.json"), encoding="utf-8"))
NOAA = "https://noaa-gefs-pds.s3.amazonaws.com/gefs.{j}/{h}/wave/gridded/gefs.wave.t{h}z.{q}.global.0p25.f{e:03d}.grib2"
MARC = "https://tds1.ifremer.fr/thredds/dodsC/"
UA = {"User-Agent": "SurfLog-collector (https://surflog.fr)"}


def lire(url, debut=None, fin=None, essais=4, delai=60):
    err = None
    for k in range(essais):
        try:
            h = dict(UA, **({} if debut is None else {"Range": f"bytes={debut}-{'' if fin is None else fin}"}))
            return urllib.request.urlopen(urllib.request.Request(url, headers=h), timeout=delai).read()
        except urllib.error.HTTPError as e:
            if e.code in (403, 404):
                raise FileNotFoundError(url)
            err = e
        except OSError as e:
            err = e
        time.sleep(2 + 3 * k)
    raise err


# ---------------------------------------------------------------- GEFS
def grille(message):
    import eccodes, numpy as np
    g = eccodes.codes_new_from_message(message)
    try:
        nj, ni = eccodes.codes_get(g, "Nj"), eccodes.codes_get(g, "Ni")
        if (nj, ni, eccodes.codes_get(g, "latitudeOfFirstGridPointInDegrees"), eccodes.codes_get(g, "longitudeOfFirstGridPointInDegrees")) != (721, 1440, 90, 0):
            raise ValueError("la grille GEFS a changé")
        eccodes.codes_set(g, "missingValue", 9999.0)
        v = eccodes.codes_get_values(g).reshape(nj, ni)
        return np.where(v == 9999.0, np.nan, v)
    finally:
        eccodes.codes_release(g)


def case_en_mer(v, lat, lon):
    """La case de mer la plus proche, à moins de deux cases : près des côtes, la case la plus proche est parfois à terre."""
    y, x = (90 - lat) * 4, (lon % 360) * 4
    L = [(math.hypot(j - y, (i - x) * math.cos(math.radians(lat))), j, i % 1440)
         for j in range(int(y) - 1, int(y) + 3) for i in range(int(x) - 1, int(x) + 3) if v[j, i % 1440] == v[j, i % 1440]]
    return min(L)[1:] if L else None


def gefs(bouees, heures, data=None):
    n = dt.datetime.now(dt.timezone.utc).replace(tzinfo=None, minute=0, second=0, microsecond=0)
    n -= dt.timedelta(hours=n.hour % 6)
    visees = [dt.datetime.strptime(t[:13], "%Y-%m-%dT%H") for t in heures]
    for k in range(6):                                # le calcul le plus récent entièrement publié (7 h après son heure environ)
        run = n - dt.timedelta(hours=6 * k)
        a = {"j": run.strftime("%Y%m%d"), "h": run.strftime("%H")}
        ech = [e for e in (int((t - run).total_seconds() // 3600) for t in visees) if e >= 0 and e % 3 == 0 and e <= 240]
        try:
            for q in ("mean", "spread"):
                lire(NOAA.format(q=q, e=max(ech), **a) + ".idx")
            break
        except FileNotFoundError:
            continue
    else:
        raise RuntimeError("aucun calcul GEFS complet")
    spots = json.load(open(os.path.join(HERE, "ww3_points.json"), encoding="utf-8"))["spots"] if data else []
    lieux = dict(bouees, **{"spot:" + s["nom"]: s for s in spots})
    places = {}

    def une(e):
        r = {}
        for q, champs in (("mean", ("HTSGW", "PERPW", "DIRPW")), ("spread", ("HTSGW", "DIRPW"))):
            u = NOAA.format(q=q, e=e, **a)
            L = [x.split(":") for x in lire(u + ".idx").decode().split("\n") if x]
            for i, x in enumerate(L):
                if x[3] in champs and x[4] == "surface":
                    v = grille(lire(u, x[1], int(L[i + 1][1]) - 1 if i + 1 < len(L) else None))
                    if not places:
                        places.update({c: case_en_mer(v, b["lat"], b["lon"]) for c, b in lieux.items()})
                    r[q + x[3]] = {c: float(v[p]) for c, p in places.items() if p and v[p] == v[p]}
        for c in lieux:
            if r["spreadDIRPW"].get(c, 999) >= 40:
                r["meanDIRPW"].pop(c, None)
        return run + dt.timedelta(hours=e), r

    R = dict([une(ech[0])])                           # le premier seul : il fixe les cases de mer
    with cf.ThreadPoolExecutor(8) as pool:
        R.update(pool.map(une, ech[1:]))
    out = {}
    for c in bouees:
        s = lambda nom, d: [None if (x := R.get(t, {}).get(nom, {}).get(c)) is None else (round(x, d) if d else int(round(x)) % 360) for t in visees]
        w = {"wave_height": s("meanHTSGW", 2), "wave_period": s("meanPERPW", 1), "wave_direction": s("meanDIRPW", 0), "wave_height_spread": s("spreadHTSGW", 2)}
        if any(x is not None for x in w["wave_height"]):
            out[c] = w
    if spots:
        ent = lambda nom, k: lambda c: [-1 if c not in r.get(nom, {}) else int(round(r[nom][c] * k)) for r in (R[t] for t in sorted(R))]
        H, P, D, E = ent("meanHTSGW", 100), ent("meanPERPW", 10), ent("meanDIRPW", 1), ent("spreadHTSGW", 100)
        doc = {"source": "NOAA, GEFS-Wave, moyenne des 31 calculs", "calcul": run.strftime("%Y-%m-%dT%HZ"), "periode": "pic",
               "heures": [int((t - run).total_seconds() // 3600) for t in sorted(R)],
               "spots": {s["nom"]: {"h": H(c), "t": P(c), "d": D(c), "ecart": E(c)} for s in spots if places.get(c := "spot:" + s["nom"])}}
        os.makedirs(os.path.join(data, "gefs"), exist_ok=True)
        with open(os.path.join(data, "gefs", "dernier.json"), "w", encoding="utf-8") as f:
            json.dump(doc, f, separators=(",", ":"), ensure_ascii=False)
        print("gefs/dernier.json :", len(doc["spots"]), "spots,", os.path.getsize(f.name), "octets")
    return out, {"calcul": run.strftime("%Y-%m-%dT%HZ"), "periode": "pic", "pas_h": 3, "source": "NOAA, GEFS-Wave, moyenne des 31 calculs (domaine public)"}


# ---------------------------------------------------------------- MARC (Ifremer)
def dods(jeu, demande, delai=90):
    return lire(f"{MARC}{jeu}{demande}".replace("[", "%5B").replace("]", "%5D"), delai=delai, essais=3).decode()


def marc(bouees, heures, data=None):
    cfg = json.load(open(os.path.join(HERE, "marc_points.json"), encoding="utf-8"))
    place, out, calcul = {t[:13]: i for i, t in enumerate(heures)}, {}, None
    for jeu, pts in cfg["jeux"].items():
        N = int(re.search(r"time = (\d+)", dods(jeu, ".dds")).group(1))
        a = N - 200
        x = dods(jeu, f".ascii?time[{a}:1:{N - 1}]").split("-----")[-1].split("]", 1)[1]
        T = [(dt.datetime(1990, 1, 1) + dt.timedelta(seconds=round(float(v) * 86400))).strftime("%Y-%m-%dT%H") for v in x.split(",") if v.strip()]
        print("MARC :", jeu[:40], "jusqu'au", T[-1])
        calcul = max(calcul or "", T[-1])
        garde = [k for k, t in enumerate(T) if t in place]
        if not garde:
            continue
        i0, i1 = a + garde[0], a + garde[-1]

        def un(cn):
            c, n = cn
            b = dods(jeu, ".ascii?" + ",".join(f"{v}[{i0}:1:{i1}][{n}]" for v in ("hs", "t02", "fp", "dir")))
            V = {v: [float(l.split(",")[-1]) for l in b.split("\n" + v + "[", 1)[1].split("\n\n")[0].split("\n") if re.match(r"\[\d+\], ", l)] for v in ("hs", "t02", "fp", "dir")}
            return c, V
        with cf.ThreadPoolExecutor(4) as pool:        # quatre demandes à la fois, pas plus : c'est un serveur de laboratoire
            for c, V in pool.map(un, [(c, n) for c, n in pts.items() if c in bouees]):
                w = {k: [None] * len(heures) for k in ("wave_height", "wave_period", "wave_direction", "wave_peak_period")}
                for t, h, p, f, d in zip(T[garde[0]:garde[-1] + 1], V["hs"], V["t02"], V["fp"], V["dir"]):
                    if t not in place or min(h, p, d) < 0:
                        continue
                    i = place[t]
                    w["wave_height"][i], w["wave_period"][i], w["wave_direction"][i] = round(h * .002, 2), round(p * .01, 1), int(round(d * .1)) % 360
                    w["wave_peak_period"][i] = round(1000 / f, 1) if f > 0 else None
                if any(v is not None for v in w["wave_height"]):
                    out[c] = w
    return out, {"derniere_heure": calcul, "periode": "moyenne Tm02", "pas_h": 1, "source": "Ifremer / LOPS, projet MARC, WAVEWATCH III (Licence Ouverte), ex-Previmer"}


def main():
    data = sys.argv[1]
    veut = sys.argv[2:] or ["GEFS", "MARC"]
    fichier = sorted(glob.glob(os.path.join(data, "runs", "*", "*Z.json.gz")))[-1]
    run = json.load(gzip.open(fichier, "rt", encoding="utf-8"))
    age = dt.datetime.now(dt.timezone.utc) - dt.datetime.strptime(run["run_utc"], "%Y-%m-%dT%H:%MZ").replace(tzinfo=dt.timezone.utc)
    if age > dt.timedelta(hours=2) or not run.get("buoy_models"):
        sys.exit(f"{fichier} : pas de relevé du moment à compléter")
    BM = run["buoy_models"]
    bouees = {c: CFG["buoys"][c] for c in BM}
    heures = next(iter(BM.values()))["time"]
    echecs = []
    for nom, f in (("GEFS", gefs), ("MARC", marc)):
        if nom not in veut:
            continue
        t0 = time.monotonic()
        try:
            r, info = f(bouees, heures, data)
        except Exception as e:
            r, info = {}, {"erreur": str(e)[:200]}
            echecs.append(nom)
        for c, w in r.items():
            BM[c]["wave"][nom] = w
        info["bouees"] = len(r)
        if not r and "erreur" not in info:
            info["etat"] = "aucune heure à venir : production arrêtée chez la source"
        run.setdefault("modeles_ajoutes", {})[nom] = info
        print(nom, info, f"{time.monotonic() - t0:.0f} s")
    provisoire = fichier + ".tmp"                     # remplacé d'un coup : une coupure ne peut pas abîmer le relevé
    with gzip.open(provisoire, "wt", encoding="utf-8") as g:
        json.dump(run, g, separators=(",", ":"), ensure_ascii=False)
    os.replace(provisoire, fichier)
    print(fichier, os.path.getsize(fichier), "octets")
    if echecs:
        sys.exit("échec : " + ", ".join(echecs))


if __name__ == "__main__":
    main()
