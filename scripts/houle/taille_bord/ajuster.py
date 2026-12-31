#!/usr/bin/env python3
"""Recalcule la part de houle qui arrive devant chaque plage, et écrit parts.json (le seul fichier que l'appli aurait à lire).

part = houle WW3 à 12 m de fond / moyenne de nos modèles (MF-WAM et ECMWF, mer totale, Open-Meteo) aux mêmes heures.
Diviser par le chiffre même de l'appli évite de compter deux fois les fonds déjà vus par nos modèles.
ln(part) = c0 + c1 (cos a - 1) + c2 sin a + c3 ln(période moyenne / 9 s) + c4 ln(hauteur / 2 m), a = direction de houle - orientation de la plage.
Bornée entre min et max, les parts réellement vues.
Usage : python3 ajuster.py <parts.json> <archives WW3 .json.gz…>   (celles de scripts/collect/ww3.py)     Dépendance : numpy
"""
import datetime as dt, gzip, json, os, sys, time, urllib.request
import numpy as np

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(ICI, "..", "tri_spots"))
from commun import spots
CASSE = .692      # étape 3 : calé sur Montalivet, 1,3 m à 14 s au large = 1,6 m au bord (mesures/a5.py)
MARGE = {"WARP": 2.5, "MARP": .3}


def modeles(S, d0, d1):
    """Hauteur, période, direction [heure, spot] : MF-WAM et ECMWF à parts égales, comme l'appli jusqu'à 36 h."""
    M = []
    for api in ("meteofrance_wave", "ecmwf_wam"):
        L = []
        for i in range(0, len(S), 50):
            q = S[i:i + 50]
            u = ("https://marine-api.open-meteo.com/v1/marine?latitude=" + ",".join(f"{s['lat']:.5f}" for s in q) + "&longitude=" + ",".join(f"{s['lon']:.5f}" for s in q)
                 + f"&hourly=wave_height,wave_period,wave_direction&models={api}&start_date={d0:%Y-%m-%d}&end_date={d1:%Y-%m-%d}&timezone=GMT")
            for k in range(6):
                try:
                    r = json.load(urllib.request.urlopen(u, timeout=90)); break
                except OSError as e:
                    err = e; time.sleep(10)
            else:
                raise err
            L += r if isinstance(r, list) else [r]
        M.append([np.array([[np.nan if x is None else x for x in c["hourly"][v]] for c in L], float).T for v in ("wave_height", "wave_period", "wave_direction")])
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


def main():
    sortie, archives = sys.argv[1], sorted(sys.argv[2:], key=os.path.basename)
    pts = {s["nom"]: s for s in json.load(open(os.path.join(ICI, "..", "..", "collect", "ww3_points.json"), encoding="utf-8"))["spots"]}
    digues = json.load(open(os.path.join(ICI, "..", "tri_spots", "abrites.json"), encoding="utf-8"))
    S = [s for s in spots() if s["nom"] in pts]
    val = {}
    for f in archives:
        d = json.load(gzip.open(f)); t = dt.datetime.strptime(d["calcul"], "%Y-%m-%dT%HZ")
        for k, h in enumerate(d["heures"]):
            val[t + dt.timedelta(hours=h)] = [d["spots"][s["nom"]]["h"][k] if s["nom"] in d["spots"] else -1 for s in S]
    T = sorted(val); W = np.array([val[t] for t in T], float) / 100; W[W < 0] = np.nan
    d0, d1 = T[0].date(), T[-1].date(); H, P, D = modeles(S, d0, d1)
    i = np.array([int((t - dt.datetime.combine(d0, dt.time())).total_seconds() // 3600) for t in T]); H, P, D = H[i], P[i], D[i]
    moitie = np.arange(len(T)) < len(T) / 2; L = []
    for k, s in enumerate(S):
        p = pts[s["nom"]]; a = (D[:, k] - s["face"] + 180) % 360 - 180
        ok = np.isfinite(W[:, k] + H[:, k] + P[:, k] + a) & (H[:, k] > .4) & (W[:, k] > .05) & (W[:, k] < .45 * (p["fond"] + MARGE[p["m"]]))   # pas pendant que ça casse déjà à 12 m
        if ok.sum() < 60: continue
        r = np.where(ok, W[:, k] / np.where(H[:, k] > 0, H[:, k], np.nan), np.nan); lim = lambda z: np.percentile(r[z], [2, 98]); c = ajuste(H[ok, k], P[ok, k], a[ok], r[ok]); mi, ma = lim(ok)
        o = dict(nom=s["nom"], face=s["face"], c=[round(float(x), 3) for x in c], min=round(float(mi), 2), max=round(float(ma), 2), vu=[int(x) for x in np.percentile(a[ok], [2, 98])], source="ww3")
        # Contrôle : chaque moitié de la période est prévue par l'autre.
        E = []
        for z in (moitie, ~moitie):
            x, y = ok & z, ok & ~z
            if x.sum() > 30 and y.sum() > 30: E.append((np.clip(np.exp(termes(H[y, k], P[y, k], a[y]) @ ajuste(H[x, k], P[x, k], a[x], r[x])), *lim(x)) / r[y] - 1))
        e = np.sqrt(np.mean(np.concatenate(E) ** 2)) if len(E) == 2 else 9; m = [np.median(r[ok & z]) if (ok & z).any() else np.nan for z in (moitie, ~moitie)]
        if s["nom"] in digues: o["digue"] = 1
        if not (e <= .25 and abs(m[0] / m[1] - 1) <= .15 and ok.sum() >= 150): o["incertain"] = 1
        L.append(o)
    with open(sortie, "w", encoding="utf-8") as f:
        f.write('{"source":"Météo-France / Shom, WW3 côtier (Licence Ouverte 2.0) ; Open-Meteo (CC BY 4.0)","periode":["%s","%s"],"heures":%d,"casse":%s,"spots":[\n' % (d0, d1, len(T), CASSE)
                + ",\n".join(json.dumps(s, ensure_ascii=False, separators=(",", ":")) for s in L) + "\n]}\n")
    print(len(L), "spots,", len(T), "heures ; incertains :", sum("incertain" in s for s in L), "; à côté d'une digue :", sum("digue" in s for s in L), ";", os.path.getsize(sortie), "octets")


if __name__ == "__main__":
    main()
