#!/usr/bin/env python3
"""Classe les modèles de vagues contre les bouées Candhis : hauteur, par échéance (J+0 à J+5).

Mesures : branche `data` (data/runs, champ buoys). Prévisions : Open-Meteo aux positions des bouées, telles qu'annoncées J jours avant.
Tous les modèles sont jugés sur les mêmes heures. Usage : python3 classement.py [début AAAA-MM-JJ]   Dépendance : numpy
"""
import gzip, json, subprocess, sys, time, urllib.request, itertools
import datetime as dt
import numpy as np

M = {"MF-WAM": "meteofrance_wave", "ECMWF": "ecmwf_wam", "GFS": "ncep_gfswave016", "DWD-EWAM": "dwd_ewam", "DWD-GWAM": "dwd_gwam"}
B = {"03302": ("Cap Ferret", 44.6525, -1.4467), "06403": ("Saint-Jean-de-Luz", 43.4083, -1.6817), "02911": ("Pierres Noires", 48.2903, -4.9683)}
N = 6


def mesures():
    git = lambda *a: subprocess.check_output(["git", *a])
    y = {c: {} for c in B}
    for f in git("ls-tree", "-r", "--name-only", "origin/data", "data/runs").decode().split():
        for c, v in json.loads(gzip.decompress(git("show", "origin/data:" + f)))["buoys"].items():
            if c in y and v:
                y[c].update({t[:16]: float(x["hs"]) for t, x in v.items() if x.get("hs") and t[14:16] == "00"})
    return y


def previsions(debut, fin, api):
    V = ",".join("wave_height" + (f"_previous_day{n}" if n else "") for n in range(N))
    u = ("https://marine-api.open-meteo.com/v1/marine?latitude=" + ",".join(str(b[1]) for b in B.values()) + "&longitude=" + ",".join(str(b[2]) for b in B.values())
         + f"&hourly={V}&models={api}&start_date={debut}&end_date={fin}&timezone=GMT")
    for k in range(5):
        try:
            r = json.load(urllib.request.urlopen(u, timeout=120))
            return {c: x["hourly"] for c, x in zip(B, r)}
        except OSError as e:
            err = e; time.sleep(10)
    raise err


def main():
    y = mesures()
    jours = sorted(t[:10] for v in y.values() for t in v)
    debut, fin = sys.argv[1] if len(sys.argv) > 1 else "2026-10-13", jours[-1]
    P = {m: previsions(debut, fin, a) for m, a in M.items()}
    T = P["MF-WAM"]["03302"]["time"]
    Y = np.array([[y[c].get(t, np.nan) for t in T] for c in B])
    X = {m: np.array([[[np.nan if v is None else v for v in P[m][c]["wave_height" + (f"_previous_day{n}" if n else "")]] for c in B] for n in range(N)], float) for m in M}
    mel = lambda ms, n: sum(X[m][n] for m in ms) / len(ms)
    print(f"{debut} à {fin} ; {np.isfinite(Y).sum()} mesures horaires sur {len(B)} bouées")
    for titre, sel in (("toutes les mers", np.isfinite(Y)), ("jours de surf (0,5 à 3 m mesurés)", (Y >= .5) & (Y <= 3))):
        print("\n" + titre + " : erreur quadratique (m) / biais (m), mêmes heures pour tous")
        for n in range(N):
            noms = [m for m in M if np.isfinite(X[m][n][sel]).mean() > .7]
            k = sel & np.all([np.isfinite(X[m][n]) for m in noms], axis=0)
            e = lambda Z: (np.sqrt(np.mean((Z - Y)[k] ** 2)), np.mean((Z - Y)[k]))
            r = sorted((e(X[m][n]), m) for m in noms)
            melanges = sorted((e(mel(c, n)), "+".join(c)) for i in (2, 3) for c in itertools.combinations(noms, i))
            actuel = ["MF-WAM", "ECMWF"] + (["GFS"] if n >= 2 else [])
            w = [.5, .5] if n < 2 else [5 / 12, 5 / 12, 1 / 6]
            a = e(sum(p * X[m][n] for p, m in zip(w, actuel)))
            print(f"  J+{n} (n={k.sum()}) : " + " ; ".join(f"{m} {v[0]:.3f}/{v[1]:+.2f}" for v, m in r))
            print(f"        appli {a[0]:.3f}/{a[1]:+.2f} ; meilleur mélange {melanges[0][1]} {melanges[0][0][0]:.3f}/{melanges[0][0][1]:+.2f}")
    print("\nBiais retiré, bouée par bouée (la forme seule : suit-il les montées et les descentes ?), erreur quadratique en m")
    for n in (0, 1, 3, 5):
        noms = [m for m in M if np.isfinite(X[m][n]).mean() > .7]
        k = np.isfinite(Y) & np.all([np.isfinite(X[m][n]) for m in noms], axis=0)
        def f(Z):
            return np.sqrt(np.mean(np.concatenate([((Z - Y)[i][k[i]] - (Z - Y)[i][k[i]].mean()) ** 2 for i in range(len(B))])))
        print(f"  J+{n} : " + " ; ".join(f"{m} {v:.3f}" for v, m in sorted((f(X[m][n]), m) for m in noms)))
    print("\nPar bouée, J+1, toutes les mers (erreur quadratique)")
    for i, (c, b) in enumerate(B.items()):
        k = np.isfinite(Y[i]) & np.all([np.isfinite(X[m][1][i]) for m in M], axis=0)
        print(f"  {b[0]} (n={k.sum()}) : " + " ; ".join(f"{v:.3f} {m}" for v, m in sorted((np.sqrt(np.mean((X[m][1][i] - Y[i])[k] ** 2)), m) for m in M)))


if __name__ == "__main__":
    main()
