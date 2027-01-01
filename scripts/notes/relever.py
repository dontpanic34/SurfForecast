#!/usr/bin/env python3
"""Réunit, jour par jour, ce que chaque modèle avait annoncé (J à J+7) et ce qui a été mesuré. Le bilan (noter.py) lit ces fichiers.

Écrit <data>/notes/cumul/AAAA-MM.json.gz (gros rattrapage) ou AAAA-MM-JJ.json.gz (chaque jour). Une valeur toutes les 3 h, en entiers :
vagues h (cm), t (dixièmes de s), d (°) ; vent v et r (dixièmes de km/h), d (°, d'où il vient). -1 : pas de valeur.
Deux pistes, jamais mélangées :
- « archive » : Open-Meteo, calcul parti N × 24 h avant l'heure visée (voir DECALAGE dans noter.py pour ce qu'on pouvait vraiment lire) ;
- « releve » : nos propres lectures (data/runs, data/vent, data/ww3, data/ibi). J+N : la plus fraîche faite entre 24 N - 12 h et 24 N + 12 h avant ;
  l'avance réelle, en heures, est gardée à côté (« avance »).
  Tout modèle présent dans ces fichiers est pris, sans rien changer ici.
Une lecture manquée ou un site en panne ne bloque rien : les derniers jours sont refaits à chaque passage.

Usage : relever.py <dossier data> [--debut AAAA-MM-JJ] [--fin AAAA-MM-JJ] [--quoi mesures,releve,vagues,vent,bouees] [--bouees-archive]
"""
import argparse, datetime as dt, glob, gzip, json, os, sys, time, traceback
import sources as S

HERE = os.path.dirname(os.path.abspath(__file__))
LIEUX = json.load(open(os.path.join(HERE, "lieux.json"), encoding="utf-8"))
CFG = json.load(open(os.path.join(HERE, "..", "collect", "spots.json"), encoding="utf-8"))
FENETRE = 12                     # jours refaits à chaque passage : couvre une panne d'une semaine
H13_VERS_HM0 = 1.065             # mesuré sur l'archive 2026 (1,065 à 1,08 selon la bouée) : le direct ne donne que H1/3
WW3_DELAI, IBI_HEURE = 5, 12     # quand « lu » n'est pas écrit dans le fichier : heures prudentes de mise à disposition
ECH = {"h": 100, "t": 10, "tp": 10, "t02": 10, "te": 10, "th": 10, "v": 10, "r": 10, "d": 1}
MANQUES = []


def chemin(data, jour):
    return os.path.join(data, "notes", "cumul", jour + ".json.gz")


def lire(data, debut, fin):
    """{jour: contenu}. Un fichier d'un jour l'emporte sur celui du mois."""
    out = {}
    for f in sorted(glob.glob(os.path.join(data, "notes", "cumul", "*.json.gz")), key=lambda f: len(os.path.basename(f))):
        nom = os.path.basename(f)[:-8]
        if nom > fin or nom + "~" < debut[:len(nom)]:
            continue
        for j, c in json.load(gzip.open(f, "rt")).items():
            if debut <= j <= fin:
                out[j] = c
    return out


def ecrire(f, contenu):
    os.makedirs(os.path.dirname(f), exist_ok=True)
    brut = json.dumps(contenu, separators=(",", ":"), sort_keys=True).encode()
    if os.path.exists(f) and gzip.open(f).read() == brut:
        return
    with open(f, "wb") as g:
        g.write(gzip.compress(brut, 9, mtime=0))


class Cumul:
    def __init__(self, data, debut, fin):
        self.j = lire(data, debut, fin)
        self.debut, self.fin = debut, fin

    def met(self, t, *cle_valeur):
        """Range une valeur : met("AAAA-MM-JJTHH", clé, clé, …, variable, lieu, valeur)."""
        *cle, var, lieu, v = cle_valeur
        jour = t[:10]
        if not self.debut <= jour <= self.fin or v is None:
            return
        d = self.j.setdefault(jour, {})
        for c in (*cle, var):
            d = d.setdefault(str(c), {})
        n = round(v * ECH[var]) if var in ECH else v
        d.setdefault(lieu, [-1] * (24 // S.PAS))[int(t[11:13]) // S.PAS] = n % 360 if var == "d" else n


def essaie(nom, f):
    try:
        f()
    except S.QuotaEpuise as e:
        MANQUES.append(f"{nom} : quota Open-Meteo épuisé, repris au prochain passage")
        print("!", nom, e, file=sys.stderr)
        return False
    except Exception as e:
        MANQUES.append(f"{nom} : {str(e)[:120]}")
        traceback.print_exc()
    return True


def tranches(debut, fin, n=14):
    a, b = dt.date.fromisoformat(debut), dt.date.fromisoformat(fin)
    while a <= b:
        c = min(b, a + dt.timedelta(days=n - 1))
        yield a.isoformat(), c.isoformat()
        a = c + dt.timedelta(days=1)


def archive(C, famille, lieux, modeles, enregistre):
    suite = True
    for a, b in tranches(C.debut, C.fin):
        for nom, api in modeles.items():
            def un():
                for n, V in S.previsions(famille, api, lieux, a, b).items():
                    for var, L in V.items():
                        for lieu, s in L.items():
                            for t, v in s.items():
                                C.met(t, famille, "archive", nom, n, var, lieu, v)
            suite = suite and essaie(f"{famille} {nom} {a}", un)
        enregistre()
        if not suite:
            return


def mesures_bouees(C, data, avec_archive):
    vues = {}
    for f in sorted(glob.glob(os.path.join(data, "runs", "*", "*.json.gz"))):
        if C.debut <= os.path.basename(os.path.dirname(f)) <= (dt.date.fromisoformat(C.fin) + dt.timedelta(days=4)).isoformat():
            try:
                for code, m in json.load(gzip.open(f, "rt")).get("buoys", {}).items():
                    vues.setdefault(code, {}).update(m)
            except (OSError, ValueError):
                print("! fichier illisible", f, file=sys.stderr)
    for code, m in vues.items():
        if code not in LIEUX["bouees"]:
            continue
        for t, x in m.items():
            # Le direct date la fin de la demi-heure mesurée, l'archive son début : 30 minutes d'écart (vérifié sur octobre 2026).
            q = dt.datetime.fromisoformat(t) - dt.timedelta(minutes=30)
            if q.minute == 0 and q.hour % S.PAS == 0 and x.get("hs"):
                jour = C.j.get(q.date().isoformat(), {})
                deja = jour.get("vagues", {}).get("mesures", {}).get("te", {}).get(code)
                if not (deja and deja[q.hour // S.PAS] > 0):      # l'archive officielle, plus précise, garde la priorité
                    C.met(q.strftime("%Y-%m-%dT%H"), "vagues", "mesures", "h", code, x["hs"] * H13_VERS_HM0)
    if avec_archive:
        for code in LIEUX["bouees"]:
            for an in range(int(C.debut[:4]), int(C.fin[:4]) + 1):
                def un():
                    for k in range(3):
                        try:
                            lu = S.bouee_archive(code, an)
                            break
                        except OSError:
                            if k == 2:
                                raise
                            time.sleep(20)
                    poser_bouee(C, code, lu)
                    time.sleep(2)
                essaie(f"archive bouée {code} {an}", un)


def poser_bouee(C, code, lu):
    for t, x in lu.items():
        for var in ("h", "tp", "t02", "te", "d"):
            if var in x:
                C.met(t, "vagues", "mesures", var, code, x[var])


def mesures_stations(C):
    deps = {}
    for s, v in LIEUX["stations"].items():
        deps.setdefault(v["dep"], []).append(s)
    for dep, ids in deps.items():
        def un():
            for s, m in S.stations(dep, set(ids), C.debut, C.fin).items():
                for t, x in m.items():
                    for var, v in x.items():
                        C.met(t, "vent", "mesures", var, s, v)
        essaie(f"stations du {dep}", un)


def lectures(data, debut, fin):
    """Nos lectures : (famille, modèle, lieu, heure de lecture, [heures visées], {variable: valeurs})."""
    d0 = (dt.date.fromisoformat(debut) - dt.timedelta(days=8)).isoformat()
    fichiers = lambda dossier: [f for f in sorted(glob.glob(os.path.join(data, dossier, "*", "*.json.gz"))) if d0 <= os.path.basename(os.path.dirname(f)) <= fin]
    T = lambda s: dt.datetime.strptime(s[:13].replace(" ", "T"), "%Y-%m-%dT%H")
    U = lambda s: dt.datetime.strptime(s[:16], "%Y-%m-%dT%H:%M")
    for f in fichiers("runs") + fichiers("vent"):
        r = json.load(gzip.open(f, "rt"))
        for lieu, b in (r.get("buoy_models") or {}).items():
            for m, V in b.get("wave", {}).items():
                yield "vagues", m, lieu, U(r["run_utc"]), [T(t) for t in b["time"]], {c: V.get(k) for c, k in (("h", "wave_height"), ("t", "wave_period"), ("d", "wave_direction"))}, r["run_utc"]
        for lieu, b in (r.get("station_models") or {}).items():
            for m, V in b.get("wind", {}).items():
                yield "vent", m, lieu, U(r["run_utc"]), [T(t) for t in b["time"]], {c: V.get(k) for c, k in (("v", "wind_speed_10m"), ("r", "wind_gusts_10m"), ("d", "wind_direction_10m"))}, r["run_utc"]
    for f in fichiers("ww3"):
        r = json.load(gzip.open(f, "rt"))
        t0 = T(r["calcul"].rstrip("Z"))
        for lieu, V in r.get("bouees", {}).items():
            code = lieu.split()[-1]
            nn = lambda s, k: [None if x < 0 else x / k for x in s]
            yield "vagues", "WW3-côtier", code, t0 + dt.timedelta(hours=WW3_DELAI), [t0 + dt.timedelta(hours=h) for h in r["heures_bouees"]], {"h": nn(V["h"], 100), "t": nn(V["t"], 10), "d": nn(V["d"], 1)}, r["calcul"]
    for f in sorted(glob.glob(os.path.join(data, "ibi", "*.json.gz"))):
        if not d0 <= os.path.basename(f)[:10] <= fin:
            continue
        r = json.load(gzip.open(f, "rt"))
        lu = U(r["lu"]) if r.get("lu") else T(r["start"] + "T00") + dt.timedelta(hours=IBI_HEURE)
        for lieu, p in r["points"].items():
            if lieu.startswith("bouee "):
                H = p["hours"]
                yield "vagues", "IBI", lieu[6:], lu, [T(h["time"]) for h in H], {"h": [h.get("VHM0") for h in H], "t": [h.get("VTM10") for h in H], "d": [h.get("VMDR") for h in H]}, r["start"]


def releves(C, data):
    choix = {}
    for fam, m, lieu, lu, temps, V, _ in lectures(data, C.debut, C.fin):
        if lieu not in LIEUX["bouees" if fam == "vagues" else "stations"]:
            continue
        for i, t in enumerate(temps):
            if t.hour % S.PAS or not C.debut <= t.date().isoformat() <= C.fin:
                continue
            avance = (t - lu).total_seconds() / 3600
            n = int((avance + 12) // 24)            # J : lu moins de 12 h avant ; J+1 : 12 à 36 h avant ; J+2 : 36 à 60 h…
            if avance < 0 or n not in S.ECHEANCES:
                continue
            x = {c: s[i] for c, s in V.items() if s and i < len(s) and s[i] is not None}
            k = (fam, m, n, lieu, t)
            if x and (k not in choix or avance < choix[k][0]):       # la lecture la plus fraîche de cette échéance
                choix[k] = (avance, x)
    for (fam, m, n, lieu, t), (avance, x) in choix.items():
        heure = t.strftime("%Y-%m-%dT%H")
        for c, v in x.items():
            C.met(heure, fam, "releve", m, n, c, lieu, v)
        C.met(heure, fam, "releve", m, n, "avance", lieu, round(avance))


def main():
    p = argparse.ArgumentParser()
    p.add_argument("data")
    p.add_argument("--debut"); p.add_argument("--fin")
    p.add_argument("--quoi", default="mesures,releve,vagues,vent")
    p.add_argument("--bouees-archive", action="store_true")
    a = p.parse_args()
    auj = dt.datetime.now(dt.timezone.utc).date()
    fin = a.fin or auj.isoformat()
    debut = a.debut or (auj - dt.timedelta(days=FENETRE)).isoformat()
    quoi = a.quoi.split(",")
    C = Cumul(a.data, debut, fin)

    def enregistre():
        mois = {}
        for j, c in C.j.items():
            mois.setdefault(j[:7] if a.debut else j, {})[j] = c
        for nom, c in mois.items():
            f = chemin(a.data, nom)
            if a.debut and os.path.exists(f):
                c = {**json.load(gzip.open(f, "rt")), **c}
            ecrire(f, c)
        if a.debut:           # le fichier du mois contient tout : les fichiers des mêmes jours sont de trop
            for j in C.j:
                if os.path.exists(chemin(a.data, j)):
                    os.remove(chemin(a.data, j))

    if "releve" in quoi:
        essaie("nos lectures", lambda: releves(C, a.data))
    if "mesures" in quoi:
        essaie("bouées en direct", lambda: mesures_bouees(C, a.data, a.bouees_archive))
        enregistre()
        mesures_stations(C)
    if "bouees" in quoi:
        essaie("archive des bouées", lambda: mesures_bouees(C, a.data, True))
    enregistre()
    if "vagues" in quoi:
        archive(C, "vagues", LIEUX["bouees"], CFG["wave_models"], enregistre)
    if "vent" in quoi:
        archive(C, "vent", LIEUX["stations"], CFG["wx_models"], enregistre)
    f = os.path.join(a.data, "notes", "etat.json")
    etat = json.load(open(f, encoding="utf-8")) if os.path.exists(f) else {}
    if not a.debut:
        etat.update(passage=dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%MZ"), appels_open_meteo=round(S.POIDS["total"]), manques=MANQUES)
    elif "bouees" in quoi and not MANQUES:
        etat["archive_bouees"] = auj.isoformat()
    if MANQUES:
        print("manques :", *MANQUES, sep="\n  ")
    if not a.debut or "bouees" in quoi:
        json.dump(etat, open(f, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(json.dumps(etat, ensure_ascii=False))


if __name__ == "__main__":
    main()
