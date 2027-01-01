#!/usr/bin/env python3
"""Part de houle au bord pour les spots étrangers couverts par le WW3 côtier de Météo-France et du Shom (Hondarribia à Oyambre).
Même ajustement que la France (ajuster.py, branche des documents) ; explications : docs/TAILLE_AU_BORD_ETRANGER.md.
Un spot n'est retenu que si : la maille au point de calcul ne dépasse pas 1,6 km (la pire des spots français retenus), le fond lu
est de 9 à 15 m, la part est stable (mêmes contrôles qu'en France), et le modèle d'Ifremer, sur un automne jamais vu, la confirme à 25 % près.
Usage : python3 etranger.py <ShoreSizeDataAbroad.kt>     Dépendances : numpy, netCDF4 ; lit releves.json.gz, Open-Meteo (houle du large)
et le serveur d'Ifremer (contrôle seulement, environ une minute ; ses données ne sont pas gardées ici)."""
import datetime as dt, gzip, json, os, sys, time, urllib.request
import netCDF4, numpy as np
from concurrent.futures import ThreadPoolExecutor

ICI = os.path.dirname(os.path.abspath(__file__))
ENTREE_PORT = {"Hondarribia": "le point du catalogue est à l'entrée du port ; la plage est dans l'estuaire, à l'abri"}


def modeles(S, d0, d1):
    """Hauteur, période, direction [heure, spot] : MF-WAM et ECMWF à parts égales, comme l'appli jusqu'à 36 h."""
    M = []
    for api in ("meteofrance_wave", "ecmwf_wam"):
        u = ("https://marine-api.open-meteo.com/v1/marine?latitude=" + ",".join(f"{s['lat']:.5f}" for s in S) + "&longitude=" + ",".join(f"{s['lon']:.5f}" for s in S)
             + f"&hourly=wave_height,wave_period,wave_direction&models={api}&start_date={d0}&end_date={d1}&timezone=GMT")
        for k in range(6):
            try:
                r = json.load(urllib.request.urlopen(u, timeout=90)); break
            except OSError as e:
                err = e; time.sleep(5)
        else:
            raise err
        M.append([np.array([[np.nan if x is None else x for x in c["hourly"][v]] for c in r], float).T for v in ("wave_height", "wave_period", "wave_direction")])
    a, b = M
    x, y = (sum(f(np.radians(m[2])) for m in M) for f in (np.sin, np.cos))
    return (a[0] + b[0]) / 2, (a[1] + b[1]) / 2, np.degrees(np.arctan2(x, y)) % 360


def termes(h, p, a):
    a = np.radians(a)
    return np.stack([np.ones_like(a), np.cos(a) - 1, np.sin(a), np.log(np.maximum(p, 3) / 9), np.log(np.maximum(h, .3) / 2)], -1)


def ajuste(h, p, a, part, garde=4.):
    X, y = termes(h, p, a), np.log(part)
    w, G = np.ones(len(y)), np.diag([0, garde, garde, garde, garde])
    for _ in range(3):
        c = np.linalg.solve(X.T @ (X * w[:, None]) + G, X.T @ (w * y)); e = np.abs(y - X @ c); w = 1 / np.maximum(e / (1.5 * np.median(e) + 1e-6), 1)
    return c


def au_point(H, poids):
    """Hauteur au point de calcul : moyenne en énergie des sommets de la maille."""
    H = np.array(H, float).T / 100; q = np.array(poids) * (H >= 0); q = q / np.where(q.sum(1) > .5, q.sum(1), np.nan)[:, None]
    return np.sqrt((q * np.maximum(H, 0) ** 2).sum(1))


def ifremer(S, d0=dt.datetime(2026, 9, 15), d1=dt.datetime(2026, 12, 9, 18)):
    """Hauteur (cm) du WW3 d'Ifremer toutes les 6 heures aux mêmes points, pour les spots à contrôler."""
    u = "https://tds1.ifremer.fr/thredds/dodsC/MARC-MANCHEGASCOGNENORD-WW3_NORGAS_UG-FOR_FULL_TIME_SERIE"
    d = netCDF4.Dataset(u); n = len(d["time"]); deb = max(0, n - 12000); T = netCDF4.num2date(np.array(d["time"][deb:]), d["time"].units, only_use_cftime_datetimes=False)
    I = [(deb + k, t) for k, t in enumerate(T) if d0 <= t <= d1 and t.hour % 6 == 0 and t.minute < 5]; P = sorted({p for s in S for p in s.get("points_ifremer", [])})
    def lit(L):
        e = netCDF4.Dataset(u); return [(t, [float(x) for p in P for x in [np.ma.filled(e["hs"][k, p].astype(float), np.nan)]]) for k, t in L]
    with ThreadPoolExecutor(8) as ex: R = sorted(x for l in ex.map(lit, [I[j::8] for j in range(8)]) for x in l)
    X = np.nan_to_num(np.array([x for _, x in R]) * 100, nan=-1)
    return [t.strftime("%Y-%m-%dT%H") for t, _ in R], {s["nom"]: [X[:, P.index(p)] for p in s["points_ifremer"]] for s in S if "points_ifremer" in s}


def au_large(S, heures):
    T = [dt.datetime.strptime(t, "%Y-%m-%dT%H") for t in heures]; j0 = dt.datetime.combine(T[0].date(), dt.time())
    i = [int((t - j0).total_seconds() // 3600) for t in T]
    return [x[i] for x in modeles(S, T[0].date(), T[-1].date())]


def main():
    d = json.load(gzip.open(os.path.join(ICI, "releves.json.gz"))); S = d["spots"]; n = len(d["heures"])
    hc, ctl = ifremer(S); L, C = au_large(S, d["heures"]), au_large(S, hc); moitie = np.arange(n) < n / 2; garde = []
    for k, s in enumerate(S):
        H, P, D = (x[:, k] for x in L); W = au_point(s["h"], s["poids"]); a = (D - s["face"] + 180) % 360 - 180; r = W / H
        ok = np.isfinite(r + P + a) & (H > .4) & (W > .05) & (W < .45 * (s["fond"] + 2.5))
        lim = lambda z: np.percentile(r[z], [2, 98]); E = []
        for z in (moitie, ~moitie):
            x, y = ok & z, ok & ~z
            E.append(np.clip(np.exp(termes(H[y], P[y], a[y]) @ ajuste(H[x], P[x], a[x], r[x])), *lim(x)) / r[y] - 1)
        e = np.sqrt(np.mean(np.concatenate(E) ** 2)); m = [np.median(r[ok & z]) for z in (moitie, ~moitie)]
        c = [round(float(x), 3) for x in ajuste(H[ok], P[ok], a[ok], r[ok])]; mi, ma = (round(float(x), 2) for x in lim(ok))
        non = []
        if s["nom"] in ENTREE_PORT: non.append(ENTREE_PORT[s["nom"]])
        if s["maille"] > 1.6: non.append(f"maille de {s['maille']} km")
        if not 9 <= s["fond"] <= 15: non.append(f"fond lu de {s['fond']:.0f} m au lieu de 12")
        if e > .25 or abs(m[0] / m[1] - 1) > .15 or ok.sum() < 150: non.append("part instable")
        ecart = ""
        if s["nom"] in ctl:
            H, P, D = (x[:, k] for x in C); W = au_point(ctl[s["nom"]], s["poids"]); a = (D - s["face"] + 180) % 360 - 180
            o = np.isfinite(W + H + P + a) & (H > .4) & (W > .05) & (W < .45 * (s["fond"] + 2.5))
            q = lambda p: float(np.sqrt(np.mean((H[o] * p / W[o] - 1) ** 2))); f = q(np.clip(np.exp(termes(H[o], P[o], a[o]) @ c), mi, ma))
            ecart = f" ; contrôle Ifremer : {f:.0%} d'écart avec la part, {q(1):.0%} avec la houle du large, {o.sum()} relevés"
            if f > .25: non.append(f"{f:.0%} d'écart avec Ifremer")
        if not non: garde.append(f'    "{s["nom"]}|{s["face"]}|{";".join(map(str, c))}|{mi}|{ma}|0"')
        print(f"{s['nom']} : part {np.median(r[ok]):.2f}, erreur d'une semaine à l'autre {e:.0%}{ecart} ; {'RETENU' if not non else 'non : ' + ', '.join(non)}")
    if len(sys.argv) > 1:
        open(sys.argv[1], "w", encoding="utf-8").write(f'''package com.surfcast.surfforecast

// Fabriqué par scripts/houle/taille_bord_etranger/etranger.py : ne pas modifier à la main. Voir docs/TAILLE_AU_BORD_ETRANGER.md.
// Sources : Météo-France / Shom, WW3 côtier (Licence Ouverte 2.0) ; Open-Meteo (CC BY 4.0) ; contrôle : Ifremer / MARC.
/** Spots hors de France, même format que [SHORE_PARTS]. */
internal val SHORE_PARTS_ABROAD: Array<String> = arrayOf(
''' + ",\n".join(garde) + "\n)\n")


if __name__ == "__main__":
    main()
