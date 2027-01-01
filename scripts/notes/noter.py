#!/usr/bin/env python3
"""Note chaque modèle par échéance (J à J+7) et écrit le bilan. Lit <racine>/data/notes/cumul (voir relever.py).

Règles : mêmes heures et mêmes lieux pour tous les modèles comparés ; incertitude par tirage de semaines entières (deux heures voisines se
ressemblent trop pour compter double) ; aucun gagnant sous SEUIL_JOURS jours ou SEUIL_CAS cas ; l'archive et nos lectures jamais mélangées.
Un modèle nouveau est noté dès qu'il apparaît dans les fichiers, sans rien changer ici.

Usage : noter.py <racine de la branche data> [--debut AAAA-MM-JJ] [--fin AAAA-MM-JJ]     Dépendance : numpy
"""
import argparse, datetime as dt, glob, gzip, itertools, json, os
import numpy as np
import relever as R

L = R.LIEUX
SEUIL_JOURS, SEUIL_CAS, SEUIL_BONS = 45, 300, 15
ECH = range(8)
SURF = {"Méditerranée": (0.6, 2.0)}          # hauteur surfable à la bouée (Hm0, m)
SURF_DEFAUT, GROS, GROS_MED = (0.8, 2.5), 3.0, 2.0
VENT_FORT = 30                               # km/h de vent moyen mesuré
APPLI, HIER = "Moyenne appli", "Persistance"
HORS = ("terres", "rade", "colline")         # stations abritées ou en hauteur : notées à part, hors classement
H = 24 // R.S.PAS
# L'archive compte depuis le départ du calcul, pas depuis sa parution. Comparée à nos propres lectures (octobre 2026 à janvier 2027), sa case
# « J+N » est celle qu'on pouvait lire 12 à 24 h de moins avant l'heure : pareil pour tous, sauf MF-WAM, qui paraît un jour plus tard chez
# Open-Meteo. Sans cette correction, son « J+1 » n'était lisible qu'après coup et il gagnait à tort. Contrôlé à chaque bilan (controle_decalage).
DECALAGE = L["decalage_archive"]
RNG = np.random.default_rng(1)


# ------------------------------------------------------------------ lecture
class Donnees:
    def __init__(self, cumul, fam, piste):
        self.fam, self.jours = fam, sorted(cumul)
        d0 = dt.date.fromisoformat(self.jours[0])
        self.nj = (dt.date.fromisoformat(self.jours[-1]) - d0).days + 1
        self.T = self.nj * H
        self.dates = [d0 + dt.timedelta(days=i) for i in range(self.nj)]
        self.jour = np.repeat(np.arange(self.nj), H)
        self.heure = np.tile(np.arange(H) * R.S.PAS, self.nj)
        self.semaine = np.array([(d - dt.date(2024, 1, 1)).days // 7 for d in self.dates])[self.jour]
        self.ete = np.array([4 <= d.month <= 9 for d in self.dates])[self.jour]
        self.lieux = list(L["bouees" if fam == "vagues" else "stations"])
        self.I = {c: i for i, c in enumerate(self.lieux)}
        self.obs, self.prev = {}, {}
        for j, c in cumul.items():
            k = (dt.date.fromisoformat(j) - d0).days * H
            f = c.get(fam, {})
            for v, x in f.get("mesures", {}).items():
                self.pose(self.obs, v, k, x)
            for m, N in f.get(piste, {}).items():
                for n, V in N.items():
                    n = int(n) - (DECALAGE.get(m, 0) if piste == "archive" else 0)
                    if n < 0:
                        continue
                    for v, x in V.items():
                        self.pose(self.prev.setdefault(m, {}).setdefault(n, {}), v, k, x)
        self.modeles = [m for m in self.prev]
        if piste == "archive":
            self.meme_depart()

    def meme_depart(self):
        """L'archive d'AROME et d'ARPEGE commence en août 2026 : chaque échéance part du jour où tous ses modèles existent, sinon la moyenne de
        l'appli serait jugée sans eux. Un modèle arrivé depuis moins de 90 jours ne raccourcit pas les autres : il est comparé à part."""
        v, self.depart = "h" if self.fam == "vagues" else "v", {}
        for n in ECH:
            d = {m: np.nonzero(np.isfinite(N[n][v]).any(1))[0] for m, N in self.prev.items() if v in N.get(n, {})}
            d = [x[0] for x in d.values() if len(x) and x[0] <= self.T - 90 * H]
            if d:
                self.depart[n] = self.dates[self.jour[max(d)]].isoformat()
                for N in self.prev.values():
                    for x in N.get(n, {}).values():
                        x[:max(d)] = np.nan

    def pose(self, ou, v, k, x):
        a = ou.setdefault(v, np.full((self.T, len(self.lieux)), np.nan))
        for lieu, s in x.items():
            if lieu in self.I:
                s = np.array(s, float)
                s[s < 0] = np.nan
                a[k:k + H, self.I[lieu]] = s / R.ECH.get(v, 1)

    def p(self, m, n, v):
        """Valeurs d'un modèle (ou de la moyenne de l'appli, ou de la persistance) à l'échéance n."""
        if m == HIER:
            s = H * max(n, 1)
            o = self.obs.get(v)
            if o is None:
                return None
            return np.vstack([np.full((min(s, self.T), o.shape[1]), np.nan), o[:-s]])[:self.T]
        if m == APPLI:
            return self.appli(n).get(v)
        return self.prev.get(m, {}).get(n, {}).get(v)

    def appli(self, n):
        """Ce que fait l'appli aujourd'hui (waveConsensusWeights et windConsensus), appliqué à l'échéance n."""
        cache = self.__dict__.setdefault("_appli", {})
        if n in cache:
            return cache[n]
        out = {}
        if self.fam == "vagues":
            P = [self.prev.get(m, {}).get(n, {}) for m in ("MF-WAM", "ECMWF", "GFS")]
            if all("h" in p for p in P):
                fondu = np.clip((24 * n + self.heure - 36) / 24, 0, 1)
                w = np.stack([(1 - fondu / 6) / 2, (1 - fondu / 6) / 2, fondu / 6])[:, :, None]
                out["h"] = sum(np.where(w[k] > 0, w[k] * np.nan_to_num(P[k]["h"]), 0) for k in range(3))
                out["h"][np.any([(w[k] > 0) & np.isnan(P[k]["h"]) for k in range(3)], axis=0)] = np.nan
                out["d"] = angle(sum(w[k] * np.exp(1j * np.radians(np.nan_to_num(P[k]["d"]))) for k in range(3)))
                out["d"][np.isnan(out["h"])] = np.nan
        else:
            P = [self.prev.get(m, {}).get(n, {}) for m in ("ECMWF", "GFS", "AROME_HD", "AROME", "ARPEGE")]
            P = [p for p in P if "v" in p and "d" in p]
            if P:
                out = melange_vent(P, "médiane")
        cache[n] = out
        return out


def angle(z):
    return np.degrees(np.angle(z)) % 360


def melange_vent(P, sorte):
    with np.errstate(all="ignore"):
        import warnings
        warnings.simplefilter("ignore", RuntimeWarning)
        V = np.stack([np.where(np.isnan(p["d"]), np.nan, p["v"]) for p in P])
        z = np.nansum(V * np.exp(1j * np.radians(np.nan_to_num(np.stack([p["d"] for p in P])))), axis=0)
        v = np.nanmedian(V, axis=0) if sorte == "médiane" else np.nanmean(V, axis=0)
        g = np.sort(np.stack([np.fmax(p.get("r", p["v"]), p["v"]) for p in P]), axis=0)[::-1]      # nan en tête après l'inversion
        g = -np.sort(-np.where(np.isnan(g), np.nan, g), axis=0)
        r = np.fmax((np.nanmedian(g, axis=0) + np.nanmean(g[:2], axis=0)) / 2, v)
        d = angle(z)
        d[np.isnan(v)] = np.nan
    return {"v": v, "r": r, "d": d}


def ecart_angle(a, b):
    return np.abs((a - b + 180) % 360 - 180)


def vecteur(v, d):
    return v * np.exp(1j * np.radians(d))


# ------------------------------------------------------------------ mesures d'erreur
def tirages(sem, nb=400):
    """Semaines tirées au hasard avec remise : poids de chaque semaine dans chaque tirage."""
    u = np.unique(sem)
    return u, RNG.multinomial(len(u), np.full(len(u), 1 / len(u)), size=nb)


def moyenne_par_semaine(E, sem):
    """E : (modèles, cas). Somme et nombre par semaine, pour les tirages."""
    u, w = tirages(sem)
    idx = np.searchsorted(u, sem)
    S = np.stack([np.bincount(idx, e, len(u)) for e in E])
    N = np.bincount(idx, minlength=len(u))
    with np.errstate(all="ignore"):
        return (S @ w.T) / (w @ N)          # (modèles, tirages)


def compare(D, n, cote, cle="principal", avec=None):
    """Le tableau d'une échéance sur une côte : mêmes heures, mêmes lieux pour tous. avec : seulement les heures où ce modèle a une valeur."""
    fam = D.fam
    ok = np.array([L["bouees" if fam == "vagues" else "stations"][c]["cote"] == cote or cote == "Toutes" for c in D.lieux])
    if fam == "vent":
        abri = np.array([any(h in L["stations"][c]["site"] for h in HORS) for c in D.lieux])
        ok &= abri if cle == "abri" else ~abri
    vp = "h" if fam == "vagues" else "v"
    if not ok.any() or vp not in D.obs:
        return None
    obs = D.obs[vp][:, ok]
    bon = np.isfinite(obs)
    if fam == "vent":
        bon &= np.isfinite(D.obs["d"][:, ok]) | (obs < 2)
    X = {}
    for m in D.modeles + [APPLI, HIER]:
        p = D.p(m, n, vp)
        if p is None:
            continue
        f = np.isfinite(p[:, ok]) & bon
        if fam == "vent":
            dd = D.p(m, n, "d")
            f &= np.isfinite(dd[:, ok]) if m != HIER else np.isfinite(np.nan_to_num(dd[:, ok]))
        X[m] = f
    if avec is not None:
        if avec not in X:
            return None
        X = {m: f & X[avec] for m, f in X.items()}
    couv = {m: int(f.sum()) for m, f in X.items()}
    vrais = [m for m in X if m not in (APPLI, HIER)]
    if not vrais or max(couv[m] for m in vrais) == 0:
        return None
    maxi = max(couv[m] for m in vrais)
    garde = [m for m in X if couv[m] >= (.8 if m != HIER else .5) * maxi]
    k = np.all([X[m] for m in garde], axis=0)
    t, l = np.nonzero(k)
    if len(t) < 30:
        return dict(n=int(len(t)), jours=int(len(np.unique(D.jour[t]))), assez=False, modeles={}, ecartes=[])
    lieux = np.nonzero(ok)[0][l]
    o, sem, jour = D.obs[vp][t, lieux], D.semaine[t], D.jour[t]
    val = lambda m, v: (lambda a: None if a is None else a[t, lieux])(D.p(m, n, v))
    out = dict(n=int(len(t)), jours=int(len(np.unique(jour))), lieux=int(len(np.unique(lieux))), ecartes=[m for m in vrais if m not in garde and couv[m]], modeles={})
    out["assez"] = out["jours"] >= SEUIL_JOURS and out["n"] >= SEUIL_CAS
    E = []
    if fam == "vent":
        od = np.nan_to_num(D.obs["d"][t, lieux])
        oz = vecteur(o, od)
        face = np.array([L["stations"][c]["face"] for c in D.lieux], float)[lieux]
        jourclair = (D.heure[t] >= 6) & (D.heure[t] <= 18) & (o >= 8)
        co = classe(od, face)
        fort = o >= VENT_FORT
        rafo = D.obs["r"][t, lieux] if "r" in D.obs else np.full(len(o), np.nan)
    else:
        med = np.array([L["bouees"][c]["cote"] == "Méditerranée" for c in D.lieux])[lieux]
        bas, haut = np.where(med, SURF["Méditerranée"][0], SURF_DEFAUT[0]), np.where(med, SURF["Méditerranée"][1], SURF_DEFAUT[1])
        surf, gros = (o >= bas) & (o <= haut), o >= np.where(med, GROS_MED, GROS)
    moy = lambda e, s: round(float(np.mean(e[s])), 3) if s.sum() >= 30 else None
    for m in garde:
        p = val(m, vp)
        e = p - o
        x = dict(biais=round(float(e.mean()), 3))
        if fam == "vagues":
            a = np.abs(e)
            centre = np.zeros(len(D.lieux))
            for i in np.unique(lieux):
                centre[i] = e[lieux == i].mean()
            x.update(erreur=round(float(a.mean()), 3), forme=round(float(np.abs(e - centre[lieux]).mean()), 3), surf=moy(a, surf), gros=moy(a, gros), biais_gros=moy(e, gros))
            d = val(m, "d")
            if d is not None and "d" in D.obs:
                f = np.isfinite(d) & np.isfinite(D.obs["d"][t, lieux])
                x["direction"] = moy(ecart_angle(np.nan_to_num(d), np.nan_to_num(D.obs["d"][t, lieux])), f)
            x.update(periode(D, val(m, "t") if m not in (APPLI, HIER) else None, t, lieux))
        else:
            d = np.nan_to_num(val(m, "d"))
            a = np.abs(vecteur(p, d) - oz)
            x.update(erreur=round(float(a.mean()), 2), vitesse=round(float(np.abs(e).mean()), 2), fort=moy(a, fort), biais_fort=moy(e, fort), direction=moy(ecart_angle(d, od), o >= 10))
            r = val(m, "r")
            if r is not None:
                f = np.isfinite(r) & np.isfinite(rafo)
                x["rafales"], x["biais_rafales"] = moy(np.abs(np.nan_to_num(r) - np.nan_to_num(rafo)), f), moy(np.nan_to_num(r) - np.nan_to_num(rafo), f)
            cp = classe(d, face)
            if jourclair.sum() >= 30:
                x["sens"] = round(100 * float(np.mean(cp[jourclair] == co[jourclair])), 1)
                off, ann = jourclair & (co == 2), jourclair & (cp == 2)
                x["offshore_vu"] = round(100 * float(np.mean(cp[off] == 2)), 1) if off.sum() >= 30 else None
                x["offshore_tenu"] = round(100 * float(np.mean(co[ann] == 2)), 1) if ann.sum() >= 30 else None
        E.append(a)
        out["modeles"][m] = x
    B = moyenne_par_semaine(np.stack(E), sem)
    for i, m in enumerate(garde):
        out["modeles"][m]["marge"] = round(float(np.nanpercentile(B[i], 97.5) - np.nanpercentile(B[i], 2.5)) / 2, 3)
    idx = [i for i, m in enumerate(garde) if m not in (APPLI, HIER)]
    prem = min(idx, key=lambda i: out["modeles"][garde[i]]["erreur"])
    out["premier"] = garde[prem]
    out["egalite"] = [garde[i] for i in sorted(idx, key=lambda i: out["modeles"][garde[i]]["erreur"]) if i != prem and np.nanpercentile(B[i] - B[prem], 2.5) <= 0]
    for autre in (APPLI, HIER):
        if autre in garde:
            d = B[garde.index(autre)] - B[prem]
            out["contre_" + ("appli" if autre == APPLI else "hier")] = [round(float(x), 3) for x in (np.nanmean(d), np.nanpercentile(d, 2.5), np.nanpercentile(d, 97.5))]
    return out


def periode(D, p, t, lieux):
    """Chaque modèle donne sa propre période (pic, moyenne, énergie) : on la compare à celle de la bouée qui lui ressemble le plus."""
    if p is None:
        return {}
    best = None
    for c, nom in (("te", "énergie"), ("tp", "pic"), ("t02", "moyenne T02")):
        if c in D.obs:
            o = D.obs[c][t, lieux]
            f = np.isfinite(o) & np.isfinite(p)
            if f.sum() >= 200:
                e = (p - o)[f]
                r = (float(np.abs(e).mean()), float(e.mean()), nom)
                best = min(best, r) if best else r
    return dict(periode=round(best[0], 2), biais_periode=round(best[1], 2), periode_type=best[2]) if best else {}


def classe(d, face):
    """2 : offshore, 0 : onshore, 1 : de travers, comme l'appli (135° et 45°)."""
    e = ecart_angle(d, face)
    return np.where(e >= 135, 2, np.where(e <= 45, 0, 1))


# ------------------------------------------------------------------ le bon créneau
def creneau_bon(h, v, c, bas, haut):
    """Hauteur surfable et vent qui ne gâche pas : onshore jusqu'à 12 km/h, travers 20, offshore 35."""
    lim = np.choose(c, [12, 20, 35])
    return (h >= bas) & (h <= haut) & (v <= lim), v / lim


def creneaux(W, V, n, cotes, duos):
    """Chaque jour et chaque site : le créneau annoncé était-il bon ? duos : {nom: (modèle de vagues ou None = mesuré, modèle de vent ou None)}."""
    heures = (W.heure >= 9) & (W.heure <= 15) | W.ete & (W.heure >= 6) & (W.heure <= 18)
    res = {k: [] for k in duos}
    for nom, b, s in L["sites"]:
        if L["bouees"][b]["cote"] not in cotes:
            continue
        bas, haut = SURF.get(L["bouees"][b]["cote"], SURF_DEFAUT)
        ib, is_, face = W.I[b], V.I[s], L["stations"][s]["face"]
        serie = lambda D, m, v, i: D.obs[v][:, i] if m is None else (lambda a: None if a is None else a[:, i])(D.p(m, n, v))
        S, ok = {}, heures.copy()
        for k, (mw, mv) in {"vrai": (None, None), **duos}.items():
            if "h" not in W.obs or "d" not in V.obs:
                return None
            x = (serie(W, mw, "h", ib), serie(V, mv, "v", is_), serie(V, mv, "d", is_))
            if any(a is None for a in x):
                return None
            x = (x[0], x[1], np.where(np.nan_to_num(x[1], nan=9) < 2, np.nan_to_num(x[2]), x[2]))
            S[k] = x
            ok &= np.all([np.isfinite(a) for a in x], axis=0)
        ok = ok.reshape(-1, H)
        jours = ok.sum(1) >= 3
        Q = {k: [a.reshape(-1, H) for a in creneau_bon(np.nan_to_num(x[0]), np.nan_to_num(x[1]), classe(np.nan_to_num(x[2]), face), bas, haut)] for k, x in S.items()}
        vrai = Q["vrai"][0] & ok
        for k in duos:
            b_, q = Q[k][0] & ok, np.where(Q[k][0] & ok, Q[k][1], 9)
            choisi = q.argmin(1)
            ann = b_.any(1)
            tenu = vrai[np.arange(len(vrai)), choisi] & ann
            juste = np.where(ann, tenu, ~vrai.any(1))
            res[k].append(np.stack([juste, ann, tenu, vrai.any(1), vrai.any(1) & tenu, W.semaine.reshape(-1, H)[:, 0]])[:, jours].astype(float))
    if not res or not next(iter(res.values())):
        return None
    out, E = {}, []
    for k, x in res.items():
        x = np.concatenate(x, axis=1)
        if not x.shape[1]:
            return None
        pc = lambda a, b: round(100 * a.sum() / b.sum(), 0) if b.sum() >= SEUIL_BONS else None
        out[k] = dict(n=int(x.shape[1]), bons=int(x[3].sum()), juste=round(100 * x[0].mean(), 1), tenu=pc(x[2], x[1]), vu=pc(x[4], x[3]))
        E.append(x[0] * 100)
        sem = x[5]
    B = moyenne_par_semaine(np.stack(E), sem)
    for i, k in enumerate(res):
        out[k]["marge"] = round(float(np.percentile(B[i], 97.5) - np.percentile(B[i], 2.5)) / 2, 1)
        out[k]["egal_au_premier"] = bool(np.percentile(B[int(np.argmax([out[q]["juste"] for q in res]))] - B[i], 2.5) <= 0)
    return out


# ------------------------------------------------------------------ meilleur mélange, vérifié sur des semaines non utilisées pour le choisir
def melange(D, n, cotes, avec=None):
    """avec : un modèle qui n'a pas toutes les heures ; on se limite aux siennes, et on dit ce que vaut le mélange avec et sans lui."""
    fam, vp = D.fam, "h" if D.fam == "vagues" else "v"
    ok = np.array([L["bouees" if fam == "vagues" else "stations"][c]["cote"] in cotes and not (fam == "vent" and any(h in L["stations"][c]["site"] for h in HORS)) for c in D.lieux])
    M = [m for m in D.modeles if D.p(m, n, vp) is not None]
    if not M or vp not in D.obs or not ok.any() or D.p(APPLI, n, vp) is None:
        return None
    if avec and avec not in M:
        return None
    if avec:
        ok = ok & np.isfinite(D.p(avec, n, vp))
    fini = {m: np.isfinite(D.p(m, n, vp)) & np.isfinite(D.obs[vp]) & ok for m in M}
    maxi = max(f.sum() for f in fini.values())
    M = [m for m in M if fini[m].sum() >= .8 * maxi]
    k = np.all([fini[m] for m in M], axis=0) & np.isfinite(D.p(APPLI, n, vp))
    if fam == "vent":
        k &= np.isfinite(D.obs["d"])
    t, l = np.nonzero(k)
    if len(np.unique(D.jour[t])) < SEUIL_JOURS:
        return None
    o, sem = D.obs[vp][t, l], D.semaine[t]
    if fam == "vagues":
        X = np.stack([D.p(m, n, "h")[t, l] for m in M])
        pas = 5
        W = [c for c in itertools.product(range(pas + 1), repeat=len(M)) if sum(c) == pas]
        noms = [" + ".join(f"{100 * w // pas} % {m}" for w, m in sorted(zip(c, M), reverse=True) if w) for c in W]
        E = np.abs(np.array(W, np.float32) / pas @ X.astype(np.float32) - o.astype(np.float32))
        app = np.abs(D.p(APPLI, n, "h")[t, l] - o)
    else:
        oz, E, noms = vecteur(o, D.obs["d"][t, l]), [], []
        P = [{v: D.p(m, n, v)[t, l] for v in ("v", "d")} for m in M]
        for r in range(1, len(M) + 1):
            for c in itertools.combinations(range(len(M)), r):
                for sorte in ("moyenne",) if r < 3 else ("moyenne", "médiane"):
                    x = melange_vent([P[i] for i in c], sorte)
                    E.append(np.abs(vecteur(x["v"], np.nan_to_num(x["d"])) - oz))
                    noms.append((sorte + " de " if r > 1 else "") + ", ".join(M[i] for i in c))
        E = np.stack(E)
        app = np.abs(vecteur(D.p(APPLI, n, "v")[t, l], np.nan_to_num(D.p(APPLI, n, "d")[t, l])) - oz)
    pair = (sem // 2) % 2 == 0                      # quinzaines alternées : on choisit sur les unes, on note sur les autres
    test = np.where(pair, E[E[:, ~pair].mean(1).argmin()], E[E[:, pair].mean(1).argmin()])
    if avec:                                        # à comparer au meilleur mélange sans lui, choisi de la même façon
        i = M.index(avec)
        s = np.array([c[i] == 0 for c in W]) if fam == "vagues" else np.array([avec not in x.replace(",", "").split() for x in noms])
        F = E[s]
        app = np.where(pair, F[F[:, ~pair].mean(1).argmin()], F[F[:, pair].mean(1).argmin()])
    B = moyenne_par_semaine(np.stack([app, test]), sem)
    g = B[0] - B[1]
    i = int(E.mean(1).argmin())
    return dict(melange=noms[i], n=int(len(t)), appli=round(float(app.mean()), 3), essai=round(float(test.mean()), 3),
                gain=round(100 * float((app.mean() - test.mean()) / app.mean()), 1), sur=bool(np.percentile(g, 2.5) > 0))


def controle_decalage(cumul):
    """Nos lectures disent-elles la même chose que l'archive, à l'échéance où on les range ? Sinon le classement serait faussé."""
    alertes = []
    for fam, v in (("vagues", "h"), ("vent", "v")):
        for m in sorted({m for c in cumul.values() for m in c.get(fam, {}).get("releve", {})}):
            E = {}
            for c in cumul.values():
                lu = c.get(fam, {}).get("releve", {}).get(m, {}).get("2", {}).get(v, {})
                for n, V in c.get(fam, {}).get("archive", {}).get(m, {}).items():
                    for lieu, s in lu.items():
                        for a, b in zip(s, V.get(v, {}).get(lieu, [])):
                            if a >= 0 and b >= 0:
                                E.setdefault(int(n), []).append(abs(a - b))
            E = {n: float(np.mean(e)) for n, e in E.items() if len(e) >= 500}
            if len(E) >= 4 and min(E, key=E.get) not in (2 + DECALAGE.get(m, 0), 3 + DECALAGE.get(m, 0)):
                alertes.append(f"{nom(m)} : l'archive ne correspond plus à nos lectures (case J+{min(E, key=E.get)} au lieu de J+{2 + DECALAGE.get(m, 0)}), corriger « decalage_archive » dans lieux.json")
    return alertes


# ------------------------------------------------------------------ état de la collecte
def sante(data, cumul):
    now = dt.datetime.now(dt.timezone.utc).replace(tzinfo=None)
    alertes, notes = [], []
    runs = sorted(glob.glob(os.path.join(data, "runs", "*", "*.json.gz")))
    quand = [dt.datetime.strptime(f.replace(os.sep, "/")[-22:-9], "%Y-%m-%d/%H") for f in runs]
    rec = [q for q in quand if (now - q).total_seconds() < 7 * 86400]
    faits = len({(q.date(), q.hour // 6) for q in rec})
    notes.append(f"{faits} relevés sur 28 attendus ces 7 derniers jours")
    age = (now - quand[-1]).total_seconds() / 3600 if quand else 999
    if age > 24:
        alertes.append(f"Aucun relevé de prévisions depuis {age:.0f} h")
    fin = max(cumul)
    recents = sorted(cumul)[-10:]
    def dernier(fam, var):
        out = {}
        for j in sorted(cumul):
            for lieu, s in cumul[j].get(fam, {}).get("mesures", {}).get(var, {}).items():
                if max(s) >= 0:
                    out[lieu] = j
        return out
    for fam, var, quoi, lim in (("vagues", "h", "bouées", 5), ("vent", "v", "stations de vent", 4)):
        D = dernier(fam, var)
        tous = L["bouees" if fam == "vagues" else "stations"]
        vieux = lambda c: (dt.date.fromisoformat(fin) - dt.date.fromisoformat(D[c])).days if c in D else 999
        muets = [tous[c]["nom"] for c in tous if vieux(c) > lim]
        if len(muets) == len(tous):
            alertes.append(f"Plus aucune mesure de {quoi} depuis le {max(D.values()) if D else '(jamais)'}")
        elif muets:
            notes.append(f"{quoi} sans mesure depuis plus de {lim} jours : {', '.join(muets)}")
        if D:
            notes.append(f"dernière mesure, {quoi} : {max(D.values())}")
        # Attendus : ceux qui étaient là ces deux derniers mois (un modèle sans archive, ou retiré, ne déclenche rien).
        attendus = {m for j in sorted(cumul)[-60:] for m in cumul[j].get(fam, {}).get("archive", {})} | ({"(toutes)"} if not any(cumul[j].get(fam, {}).get("archive") for j in recents) else set())
        vus = {m for j in recents for m in cumul[j].get(fam, {}).get("archive", {})}
        if attendus - vus:
            alertes.append(f"Prévisions absentes ({quoi}) : {', '.join(sorted(attendus - vus))}")
    return alertes, notes


# ------------------------------------------------------------------ bilan
def nom(m):
    return m.replace("_", " ")


def nb(x, d=2):
    return "–" if x is None else f"{x:.{d}f}".replace(".", ",")


def gagnant(c, unite, d, court=False):
    if not c or not c["modeles"]:
        return "pas de mesure"
    if not c["assez"]:
        return f"pas encore assez de recul ({c['jours']} jours sur {SEUIL_JOURS})"
    x = c["modeles"][c["premier"]]
    s = f"**{nom(c['premier'])}** ({nb(x['erreur'], d)} {unite})"
    if c["egalite"]:
        s += " ; à égalité : " + ", ".join(nom(m) for m in c["egalite"])
    return s


def jn(n):
    return "J" if n == 0 else f"J+{n}"


def tableau(c, fam):
    if fam == "vagues":
        cols = [("erreur", "Erreur (m)", 2), ("marge", "± ", 2), ("biais", "Biais (m)", 2), ("forme", "Sans biais (m)", 2), ("surf", "Jours surfables (m)", 2), ("gros", "Grosse mer (m)", 2), ("direction", "Direction (°)", 0), ("periode", "Période (s)", 1), ("periode_type", "Période jugée", None)]
    else:
        cols = [("erreur", "Erreur (km/h)", 1), ("marge", "± ", 1), ("biais", "Biais vitesse", 1), ("fort", "Vent fort", 1), ("biais_fort", "Biais, vent fort", 1), ("rafales", "Rafales", 1), ("direction", "Direction (°)", 0), ("sens", "Off / on bien vu (%)", 0), ("offshore_tenu", "Offshore annoncé et tenu (%)", 0)]
    T = ["| Modèle | " + " | ".join(t for _, t, _ in cols) + " |", "|---" * (len(cols) + 1) + "|"]
    for m, x in sorted(c["modeles"].items(), key=lambda q: q[1]["erreur"]):
        T.append(f"| {nom(m)} | " + " | ".join((x.get(k) or "–") if d is None else nb(x.get(k), d) for k, _, d in cols) + " |")
    return T


def main():
    p = argparse.ArgumentParser()
    p.add_argument("racine"); p.add_argument("--debut", default="2025-12-01"); p.add_argument("--fin", default="9999")
    a = p.parse_args()
    data = os.path.join(a.racine, "data")
    cumul = R.lire(data, a.debut, a.fin)
    W, V = Donnees(cumul, "vagues", "archive"), Donnees(cumul, "vent", "archive")
    cotes = L["cotes"]
    J = {"vagues": {}, "vent": {}, "vent_abri": {}}
    for c in cotes + ["Toutes"]:
        J["vagues"][c] = {n: compare(W, n, c) for n in ECH}
        J["vent"][c] = {n: compare(V, n, c) for n in ECH}
    J["vent_abri"] = {n: compare(V, n, "Aquitaine", "abri") for n in (1, 3)}
    mw = [m for m in W.modeles] + [APPLI, HIER]
    mv = [m for m in V.modeles] + [APPLI, HIER]
    def cre(n, cs, kw, kv):
        """Avec les modèles qui ont des valeurs à cette échéance."""
        def pleins(D, v, M):
            c = {m: 0 if D.p(m, n, v) is None else np.isfinite(D.p(m, n, v)).sum() for m in M if m}
            return [m for m in M if m is None or c[m] > .7 * max([c[q] for q in c if q not in (APPLI, HIER)] + [1])]
        a_, b_ = pleins(W, "h", kw), pleins(V, "v", kv)
        duos = {nom(x or y): (x, y) for x in a_ for y in b_}
        return creneaux(W, V, n, cs, duos) if duos and "h" in W.obs and "d" in V.obs else None
    J["creneau"] = {k: {n: cre(n, cs, kw, kv) for n in ECH} for cs, nc in ((["Aquitaine"], "Aquitaine"), (cotes, "Toutes"))
                    for k, kw, kv in ((nc + " vagues", mw, [None]), (nc + " vent", [None], mv))}
    J["creneau_appli"] = {}
    for cs, nc in ((["Aquitaine"], "Aquitaine"), (cotes, "Toutes")):
        for n in ECH:
            try:
                J["creneau_appli"].setdefault(nc, {})[n] = creneaux(W, V, n, cs, {APPLI: (APPLI, APPLI), HIER: (HIER, HIER)})
            except (KeyError, TypeError):
                J["creneau_appli"].setdefault(nc, {})[n] = None
    J["melange"] = {f: {c: {n: melange(D, n, cs) for n in ECH} for c, cs in (("Aquitaine", ["Aquitaine"]), ("Toutes", cotes))} for f, D in (("vagues", W), ("vent", V))}
    # Un modèle sans toutes les heures (GEFS : une sur deux) est comparé aux autres sur ses seules heures.
    J["partiels"] = {}
    for f, D in (("vagues", W), ("vent", V)):
        for m in sorted({m for n in ECH for m in (J[f]["Toutes"][n] or {}).get("ecartes", [])}):
            J["partiels"].setdefault(f, {})[m] = {c: {n: dict(table=compare(D, n, c, avec=m), melange=melange(D, n, cs, avec=m)) for n in ECH if D.p(m, n, "h" if f == "vagues" else "v") is not None}
                                                  for c, cs in (("Aquitaine", ["Aquitaine"]), ("Toutes", cotes))}
    W2, V2 = Donnees(cumul, "vagues", "releve"), Donnees(cumul, "vent", "releve")
    J["releve"] = {"vagues": {n: compare(W2, n, "Toutes") for n in ECH} if W2.modeles else {}, "vent": {n: compare(V2, n, "Toutes") for n in ECH} if V2.modeles else {}}
    # Un modèle arrivé après les autres n'a pas assez d'heures pour entrer dans leur tableau : il a le sien, sur ses seules heures.
    J["tardifs"] = {}
    for f, D in (("vagues", W2), ("vent", V2)):
        for n in ECH:
            for m in (J["releve"][f].get(n) or {}).get("ecartes", []):
                J["tardifs"].setdefault(f, {}).setdefault(m, {})[n] = compare(D, n, "Toutes", avec=m)
    alertes, notes = sante(data, cumul)
    alertes += controle_decalage(cumul)
    f = os.path.join(data, "notes", "etat.json")
    etat = json.load(open(f, encoding="utf-8")) if os.path.exists(f) else {}
    etat["alertes"], etat["bilan"] = alertes, etat.get("passage")
    json.dump(etat, open(f, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    J["periode"] = [W.jours[0], W.jours[-1]]
    J["depart"] = {"vagues": W.depart, "vent": V.depart}
    json.dump(J, open(os.path.join(data, "notes", "detail.json"), "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    import bilan
    open(os.path.join(a.racine, "bilan-modeles.md"), "w", encoding="utf-8").write(bilan.texte(J, alertes, notes + etat.get("manques", []), W, V, W2, V2))


if __name__ == "__main__":
    main()
