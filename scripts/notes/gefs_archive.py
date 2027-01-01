#!/usr/bin/env python3
"""Vagues de GEFS (moyenne des 31 calculs) aux bouées, de J+1 à J+7, prises dans l'archive publique de la NOAA sur S3.

Open-Meteo n'a pas d'archive par échéance pour GEFS : on lit les vrais fichiers de chaque calcul, parti exactement N × 24 h avant l'heure visée
(la même règle que les autres modèles de la piste « archive »). Une valeur toutes les 6 h, hauteur seule. Point de mer le plus proche, grille 0,25°.
Rangé dans « archive », sous le nom GEFS. Ne demande que ce qui manque encore. Aucune clé, hors quota Open-Meteo.

Usage : gefs_archive.py <dossier data> [--debut AAAA-MM-JJ] [--fin AAAA-MM-JJ]     Dépendances : numpy, eccodes
"""
import argparse, concurrent.futures as cf, datetime as dt, os, sys, time, urllib.error, urllib.request
import eccodes as ec, numpy as np
import relever as R

URL = "https://noaa-gefs-pds.s3.amazonaws.com/gefs.{d:%Y%m%d}/{d:%H}/wave/gridded/gefs.wave.t{d:%H}z.mean.global.0p25.f{f:03d}.grib2"
ECHEANCES, NOM = range(1, 8), "GEFS"


def message(url):
    """Le premier message du fichier est la hauteur significative : on ne télécharge que lui."""
    for k in range(4):
        try:
            q = urllib.request.Request(url, headers={"Range": "bytes=0-599999"})
            b = urllib.request.urlopen(q, timeout=60).read()
            if b[:4] != b"GRIB" or int.from_bytes(b[8:16], "big") > len(b):
                raise ValueError("message incomplet")
            return b[:int.from_bytes(b[8:16], "big")]
        except urllib.error.HTTPError as e:
            if e.code in (403, 404):
                return None
        except (OSError, ValueError):
            pass
        time.sleep(2 * (k + 1))
    return None


def lire(b, points):
    """Valeur au point de mer le plus proche de chaque lieu (trois mailles au plus)."""
    g = ec.codes_new_from_message(b)
    try:
        if ec.codes_get(g, "shortName") != "swh" or ec.codes_get(g, "Ni") != 1440 or ec.codes_get(g, "Nj") != 721:
            raise ValueError("le fichier a changé de forme : " + ec.codes_get(g, "shortName"))
        ec.codes_set(g, "missingValue", -999)
        v = ec.codes_get_values(g).reshape(721, 1440)
    finally:
        ec.codes_release(g)
    out = {}
    for c, (la, lo) in points.items():
        i, j = round((90 - la) * 4), round(lo * 4)
        cand = [(((90 - a / 4) - la) ** 2 + ((o / 4 - lo) * np.cos(np.radians(la))) ** 2, v[a, o % 1440]) for a in range(i - 3, i + 4) for o in range(j - 3, j + 4)]
        cand = [x for x in cand if 0 < x[1] < 30]
        if cand:
            out[c] = float(min(cand)[1])
    return out


def main():
    hier = dt.datetime.now(dt.timezone.utc).date() - dt.timedelta(days=1)
    p = argparse.ArgumentParser()
    p.add_argument("data"); p.add_argument("--debut", default=(hier - dt.timedelta(days=4)).isoformat()); p.add_argument("--fin", default=hier.isoformat())
    a = p.parse_args()
    points = {c: (b["lat"], b["lon"]) for c, b in R.LIEUX["bouees"].items()}
    C = R.Cumul(a.data, a.debut, a.fin)
    faire, d = [], dt.datetime.fromisoformat(a.debut)
    while d.date().isoformat() <= a.fin:
        deja = C.j.get(d.date().isoformat(), {}).get("vagues", {}).get("archive", {}).get(NOM, {})
        for h in (0, 6, 12, 18):
            for n in ECHEANCES:
                if not any(s[h // R.S.PAS] >= 0 for s in deja.get(str(n), {}).get("h", {}).values()):
                    faire.append((d + dt.timedelta(hours=h), n))
        d += dt.timedelta(days=1)
    def un(x):
        t, n = x
        b = message(URL.format(d=t - dt.timedelta(days=n), f=24 * n))
        return t, n, b and lire(b, points)
    rates = 0
    with cf.ThreadPoolExecutor(16) as ex:
        for t, n, V in ex.map(un, faire):
            rates += not V
            for c, v in (V or {}).items():
                C.met(t.strftime("%Y-%m-%dT%H"), "vagues", "archive", NOM, n, "h", c, v)
    mois = {}
    for j, c in C.j.items():
        mois.setdefault(j[:7] if os.path.exists(R.chemin(a.data, j[:7])) and not os.path.exists(R.chemin(a.data, j)) else j, {})[j] = c
    for f, c in mois.items():
        # Un fichier de mois garde ses autres jours.
        entier = dict(R.lire(a.data, f + "-01", f + "-31")) if len(f) == 7 else {}
        R.ecrire(R.chemin(a.data, f), {**entier, **c})
    print(f"GEFS : {len(faire)} fichiers demandés, {rates} absents")
    if len(faire) >= 28 and rates == len(faire):      # un jour entier sans rien : panne ; quelques fichiers absents : la NOAA ne les a pas
        sys.exit("GEFS : rien reçu")


if __name__ == "__main__":
    main()
