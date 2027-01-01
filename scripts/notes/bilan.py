"""Écrit bilan-modeles.md (français simple) à partir des résultats de noter.py."""
import datetime as dt
import noter as N

MOIS = "janvier février mars avril mai juin juillet août septembre octobre novembre décembre".split()
U = {"vagues": ("m", 2), "vent": ("km/h", 1)}


def date(d):
    d = dt.date.fromisoformat(d) if isinstance(d, str) else d
    return f"{'1er' if d.day == 1 else d.day} {MOIS[d.month - 1]} {d.year}"


def qui(c):
    """Le premier et ceux qu'on ne peut pas départager."""
    if not c or not c.get("modeles"):
        return "–"
    if not c["assez"]:
        return "pas encore assez de recul"
    return " ou ".join(N.nom(m) for m in [c["premier"]] + c["egalite"][:3])


def suite(T, fam, ech):
    """« J+1 et J+2 ECMWF (0,23 puis 0,25 m) ; J+3 … » : les échéances voisines au même gagnant sont regroupées."""
    groupes = []
    for n in ech:
        c = T.get(n)
        if not c or not c.get("modeles"):
            continue
        q = qui(c)
        e = N.nb(c["modeles"][c["premier"]]["erreur"], U[fam][1]) if c["assez"] else None
        if groupes and groupes[-1][1] == q:
            groupes[-1][0].append(n); groupes[-1][2].append(e)
        else:
            groupes.append([[n], q, [e]])
    out = []
    for ns, q, es in groupes:
        j = N.jn(ns[0]) if len(ns) == 1 else f"{N.jn(ns[0])} à {N.jn(ns[-1])}"
        err = "" if es[0] is None else f" ({es[0]}{'' if len(es) == 1 else ' à ' + es[-1]} {U[fam][0]} d'erreur)"
        out.append(f"{j} {'**' + q + '**' if es[0] else q}{err}")
    return " ; ".join(out) or "pas encore de mesure"


def face_appli(T, ech):
    """Moyenne de l'appli contre le meilleur modèle seul, en pour cent d'erreur (négatif : l'appli fait mieux)."""
    out = []
    for n in ech:
        c = T.get(n)
        if c and c.get("assez") and N.APPLI in c["modeles"]:
            a, b = c["modeles"][N.APPLI]["erreur"], c["modeles"][c["premier"]]["erreur"]
            g, bas, haut = c["contre_appli"]
            mot = "mieux" if haut < 0 else "moins bien" if bas > 0 else "pareil"
            out.append(f"{N.jn(n)} {mot} ({'+' if a >= b else '−'}{abs(100 * (a - b) / b):.0f} %)")
    return " ; ".join(out) or "pas encore assez de recul"


def meilleur_creneau(C):
    if not C:
        return None
    M = {k: v for k, v in C.items() if k not in (N.APPLI, N.HIER)}
    if not M or max(v["n"] for v in M.values()) < N.SEUIL_JOURS:
        return None
    k = max(M, key=lambda m: M[m]["juste"])
    return k, M[k]["juste"], [m for m in M if m != k and M[m]["egal_au_premier"]]


def texte(J, alertes, notes, W, V, W2, V2):
    T = []
    p = T.append
    ech = range(1, 8)
    vg, vt = J["vagues"]["Aquitaine"], J["vent"]["Aquitaine"]
    p(f"# Alors, quel modèle ? Bilan du {date(dt.datetime.now(dt.timezone.utc).date())}\n")
    p(f"Prévisions de vagues et de vent comparées aux bouées et aux stations, du {date(J['periode'][0])} au {date(J['periode'][1])}. « J+3 » : annoncé environ trois jours avant.\n")
    if alertes:
        p("> ⚠️ **Collecte à réparer** : " + " ; ".join(alertes) + "\n")
    p("## En dix lignes\n")
    lignes = [f"**Vagues, Aquitaine** : {suite(vg, 'vagues', ech)}.",
              f"**Vent, Aquitaine** : {suite(vt, 'vent', ech)}.",
              f"**Moyenne actuelle de l'appli contre le meilleur modèle seul, vagues** : {face_appli(vg, (1, 2, 3, 4, 5, 6))}.",
              f"**La même chose pour le vent** : {face_appli(vt, (1, 2, 3, 4, 5, 6, 7))}."]
    autres = [c for c in N.L["cotes"] if c != "Aquitaine"]
    for fam, nomf in (("vagues", "Vagues"), ("vent", "Vent")):
        lignes.append(f"**{nomf}, ailleurs (J+1, puis J+3)** : " + " ; ".join(f"{c} {qui(J[fam][c].get(1))}, puis {qui(J[fam][c].get(3))}" for c in autres) + ".")
    a = J["creneau_appli"]["Aquitaine"]
    if a.get(1) and a[1][N.APPLI]["n"] >= N.SEUIL_JOURS:
        s = " ; ".join(f"{N.jn(n)} {N.nb(a[n][N.APPLI]['juste'], 0)} %" for n in (1, 2, 3, 5) if a.get(n))
        lignes.append(f"**Le bon créneau, avec l'appli (Aquitaine)** : journée bien annoncée {s} (en disant seulement « comme la veille » : {N.nb(a[1][N.HIER]['juste'], 0)} %).")
    else:
        lignes.append("**Le bon créneau** : pas encore assez de recul.")
    b = [meilleur_creneau(J["creneau"]["Aquitaine " + k].get(1)) for k in ("vagues", "vent")]
    if all(b):
        f = lambda x: f"{x[0]} ({N.nb(x[1], 0)} %" + (", à égalité avec " + ", ".join(x[2][:4]) if x[2] else "") + ")"
        lignes.append(f"**Qui annonce le mieux le créneau à J+1** : pour la taille {f(b[0])} ; pour le vent {f(b[1])}.")
    lignes.append("**Conseil pour la moyenne de l'appli** : " + conseil(J))
    lignes.append("**Nouveaux modèles** : " + partiel_court(J) + nouveaux(J, W2, V2))
    for i, l in enumerate(lignes, 1):
        p(f"{i}. {l}")
    p("")
    p("« ou » : les écarts sont trop petits pour départager. Rien n'est changé dans l'appli.\n")
    dep = {f: sorted({J["depart"][f][n] for n in range(1, 8) if n in J["depart"][f]}) for f in ("vagues", "vent")}
    if dep["vagues"] and dep["vent"]:
        court = [n for n in range(1, 8) if J["depart"]["vent"].get(n, "") > dep["vent"][0]]
        p(f"Recul : vagues depuis le {date(dep['vagues'][0])}, vent depuis le {date(dep['vent'][0])}" + (f", mais seulement depuis le {date(dep['vent'][-1])} pour {', '.join(N.jn(n) for n in court)} (l'archive d'AROME et d'ARPEGE commence là : à confirmer sur une année entière)" if court else "") + ".\n")

    p("## Qui gagne, côte par côte\n")
    for fam, t in (("vagues", "Vagues (hauteur à la bouée)"), ("vent", "Vent (vitesse et direction ensemble, à la station)")):
        p(f"### {t}\n")
        p("| Côte | " + " | ".join(N.jn(n) for n in ech) + " |")
        p("|---" * 8 + "|")
        for c in N.L["cotes"]:
            p(f"| {c} | " + " | ".join(qui(J[fam][c].get(n)) for n in ech) + " |")
        p("")
    for fam, t in (("vagues", "Vagues"), ("vent", "Vent")):
        p(f"## {t} en Aquitaine, le détail\n")
        for n in (1, 3, 5, 7):
            c = J[fam]["Aquitaine"].get(n)
            if not c or not c.get("modeles"):
                continue
            p(f"### {N.jn(n)}\n")
            if not c["assez"]:
                p(f"Pas encore assez de recul ({c['jours']} jours, {c['n']} cas).\n")
                continue
            p(f"{c['n']} cas sur {c['jours']} jours depuis le {date(J['depart'][fam].get(n, J['periode'][0]))}, {c['lieux']} {'bouées' if fam == 'vagues' else 'stations'}, mêmes heures pour tous." + (f" Trop peu de valeurs à cette échéance : {', '.join(N.nom(m) for m in c['ecartes'])}." if c["ecartes"] else "") + "\n")
            T.extend(N.tableau(c, fam))
            p("")
    p("## Le bon créneau\n")
    p("Bon créneau : hauteur surfable à la bouée (0,8 à 2,5 m ; 0,6 à 2 m en Méditerranée) et vent correct (onshore jusqu'à 12 km/h, travers 20, offshore 35). "
      "« Juste » : le créneau conseillé était vraiment bon, ou l'absence de créneau était vraie. « Tenu » : sur les jours annoncés bons. « Vu » : sur les jours vraiment bons.\n")
    p("| Aquitaine | Juste (%) | ± | Tenu (%) | Vu (%) | Jours |\n|---|---|---|---|---|---|")
    for n in (1, 2, 3, 4, 5, 6):
        for k in (N.APPLI, N.HIER):
            x = (a.get(n) or {}).get(k)
            if x and x["n"] >= N.SEUIL_JOURS:
                p(f"| {N.jn(n)}, {k.lower()} | {N.nb(x['juste'], 0)} | {N.nb(x['marge'], 0)} | {N.nb(x['tenu'], 0)} | {N.nb(x['vu'], 0)} | {x['n']} |")
    p("")
    for k, t in (("vagues", "Taille annoncée par chaque modèle, avec le vent mesuré"), ("vent", "Vent annoncé par chaque modèle, avec la taille mesurée")):
        p(f"{t}, Aquitaine, « juste » en % :\n")
        C = J["creneau"]["Aquitaine " + k]
        M = []
        for n in (1, 2, 3, 5):
            M += [m for m in (C.get(n) or {}) if m not in M]
        p("| Modèle | " + " | ".join(N.jn(n) for n in (1, 2, 3, 5)) + " |\n" + "|---" * 5 + "|")
        for m in M:
            p(f"| {m} | " + " | ".join(N.nb(((C.get(n) or {}).get(m) or {}).get("juste") if ((C.get(n) or {}).get(m) or {}).get("n", 0) >= N.SEUIL_JOURS else None, 0) for n in (1, 2, 3, 5)) + " |")
        p("")
    p("## Quel mélange serait meilleur que la moyenne actuelle ?\n")
    p("Mélange choisi sur une quinzaine sur deux, noté sur les autres : le gain annoncé n'est pas une illusion de réglage. « Sûr » : il résiste au tirage des semaines.\n")
    for fam, t in (("vagues", "Vagues"), ("vent", "Vent")):
        u, d = U[fam]
        p(f"| {t} | Meilleur mélange, Aquitaine | Appli | Mélange | Gain | Meilleur mélange, toutes côtes | Gain |\n" + "|---" * 7 + "|")
        for n in ech:
            x, y = (J["melange"][fam][c].get(n) for c in ("Aquitaine", "Toutes"))
            g = lambda z: f"{z['gain']:+.0f} %{' (sûr)' if z['sur'] else ''}".replace("-", "−") if z else "–"
            p(f"| {N.jn(n)} | {N.nom(x['melange']) if x else '–'} | {N.nb(x and x['appli'], d)} | {N.nb(x and x['essai'], d)} | {g(x)} | {N.nom(y['melange']) if y else '–'} | {g(y)} |")
        p("")
    for fam, M in J["partiels"].items():
        u, d = U[fam]
        for m, X in M.items():
            p(f"## {N.nom(m)}, à part\n")
            p(f"Il n'a pas toutes les heures des autres : tout le monde est jugé ici sur ses seules heures. Dernière colonne : ce qu'il ajoute au meilleur mélange fait sans lui.\n")
            for c, t in (("Aquitaine", "Aquitaine"), ("Toutes", "toutes côtes")):
                p(f"| {t} | {N.nom(m)} | Meilleur des autres | Appli | Premier | Ajouté au mélange |\n|---|---|---|---|---|---|")
                for n, x in X[c].items():
                    q, g = x["table"], x["melange"]
                    if not q or not q["assez"] or m not in q["modeles"]:
                        continue
                    e = {k: v["erreur"] for k, v in q["modeles"].items()}
                    b = min((k for k in e if k not in (m, N.APPLI, N.HIER)), key=e.get)
                    p(f"| {N.jn(n)} | {N.nb(e[m], d)} {u} | {N.nom(b)}, {N.nb(e[b], d)} | {N.nb(e.get(N.APPLI), d)} | {qui(q)} | " + (f"{g['gain']:+.0f} %{' (sûr)' if g['sur'] else ''}".replace("-", "−") if g else "–") + " |")
                p("")
    p("## Nos propres lectures (tous les modèles, les nouveaux compris)\n")
    p("Chaque prévision est gardée avec l'heure où elle a été lue. C'est la seule façon de juger les modèles sans archive par échéance : WW3 côtier, IBI, MARC (suite de Previmer).\n")
    vu = False
    for fam, t in (("vagues", "Vagues"), ("vent", "Vent")):
        for n in ech:
            c = J["releve"][fam].get(n)
            if c and (c.get("modeles") or c.get("n")):
                vu = True
                if not c["assez"]:
                    p(f"- {t}, {N.jn(n)} : pas encore assez de recul ({c['jours']} jours sur {N.SEUIL_JOURS}).")
                elif n in (1, 3, 5):
                    p(f"\n{t}, {N.jn(n)}, toutes côtes, {c['jours']} jours :\n")
                    T.extend(N.tableau(c, fam))
                    p("")
    for fam, M in J["tardifs"].items():
        for m, C in M.items():
            p(f"- {N.nom(m)}, arrivé après les autres, comparé à eux sur ses seules heures : " + " ; ".join(f"{N.jn(n)} " + (f"{qui(c)} devant" if c["assez"] else f"{c['jours']} jours sur {N.SEUIL_JOURS}") for n, c in C.items() if c) + ".")
    if not vu:
        p("Lectures commencées le 31 décembre 2026 : pas encore de mesure en face.")
    p("\n## État de la collecte\n")
    for x in alertes:
        p(f"- ⚠️ {x}")
    for x in notes:
        p(f"- {x}")
    p("\n## Ce qu'il faut savoir pour lire\n")
    p(f"""- Aucun gagnant en dessous de {N.SEUIL_JOURS} jours et {N.SEUIL_CAS} cas. ± : marge à 95 %, calculée en tirant des semaines entières.
- « Erreur » : écart moyen, en plus ou en moins. « Biais » : voit trop grand (+) ou trop petit (−). « Sans biais » : ce qui reste si on corrige ce défaut constant.
- « Persistance » : dire « comme il y a N jours ». Un modèle qui ne la bat pas ne sert à rien à cette échéance.
- La bouée mesure au large, pas au bord. Les prévisions jugées sont la mer totale, pas la houle seule.
- Station à terre contre prévision : sur la côte, une part de l'écart vient du relief et du sable. Biarritz (aéroport), Vendays, Lanvéoc et Sète sont hors classement.
- Biscarrosse est sur une dune de 35 m : le vent de mer y est plus fort que partout autour. Vérifié le 1er janvier 2027 : sans elle, la moyenne de l'appli reste première, mais ARPEGE passe devant AROME HD à J+1.
- Vent fort en Aquitaine : tous les modèles en annoncent trop peu (à J+1, environ 10 km/h de moins que la mesure à partir de 30 km/h, Biscarrosse mise à part).
- L'archive ne donne pas les rafales d'ECMWF : à partir de J+4, la colonne « Rafales » de l'appli est pessimiste.
- Archive d'Open-Meteo : son « J+1 » était lisible 12 à 24 h avant l'heure, son « J+3 » 60 à 72 h avant. MF-WAM y paraît un jour plus tard que les autres : c'est corrigé ici.
- Sources : Open-Meteo (CC BY 4.0), Candhis / Cerema (Etalab 2.0), Météo-France et Shom (Licence Ouverte 2.0), NOAA (GEFS, domaine public), Ifremer (MARC), Copernicus Marine.""")
    return "\n".join(T) + "\n"


def conseil(J):
    """Seulement les mélanges dont le gain est sûr, échéances voisines regroupées."""
    out = []
    for fam, t in (("vagues", "vagues"), ("vent", "vent")):
        bons = [(n, J["melange"][fam]["Aquitaine"].get(n)) for n in range(1, 8)]
        bons = [(n, x) for n, x in bons if x and x["sur"] and x["gain"] >= 3]
        if not bons:
            out.append(f"{t}, garder la moyenne actuelle (aucun mélange nettement meilleur)")
            continue
        g = []
        for n, x in bons:
            if g and g[-1][1] == x["melange"]:
                g[-1][0].append(n); g[-1][2].append(x["gain"]); g[-1][3].append(x["appli"] - x["essai"])
            else:
                g.append([[n], x["melange"], [x["gain"]], [x["appli"] - x["essai"]]])
        out.append(f"{t}, " + " ; ".join(f"{'/'.join(N.jn(n) for n in ns)} {N.nom(m)} ({sum(gs) / len(gs):.0f} % d'erreur en moins, soit {f'{100 * sum(es) / len(es):.0f} cm' if fam == 'vagues' else N.nb(sum(es) / len(es), 1) + ' km/h'})" for ns, m, gs, es in g))
    return " — ".join(out) + "."


def partiel_court(J):
    out = []
    for m, X in J["partiels"].get("vagues", {}).items():
        rang = []
        for n, x in X["Aquitaine"].items():
            q = x["table"]
            if q and q["assez"] and m in q["modeles"]:
                rang.append((n, q["premier"] == m, m in q["egalite"]))
        if rang:
            s = lambda f: ", ".join(N.jn(n) for n, a, b in rang if f(a, b))
            t = [f"{mot} à {s(f)}" for mot, f in (("premier", lambda a, b: a), ("à égalité avec le premier", lambda a, b: b and not a), ("battu", lambda a, b: not a and not b)) if s(f)]
            out.append(f"{N.nom(m)} (archive de la NOAA, vagues en Aquitaine) {' ; '.join(t)}. ")
    return "".join(out)


def nouveaux(J, W2, V2):
    connus = set(N.R.CFG["wave_models"]) & {"MF-WAM", "ECMWF", "GFS", "DWD-EWAM", "DWD-GWAM"}
    neufs = [m for m in W2.modeles if m not in connus]
    if not neufs:
        return "Nos lectures des autres (WW3 côtier, IBI, MARC) commencent."
    c = J["releve"]["vagues"].get(1)
    j = c["jours"] if c else 0
    if c and c.get("assez"):
        return f"J+1 {qui(c)} ; J+3 {qui(J['releve']['vagues'].get(3))}."
    reste = N.SEUIL_JOURS - j
    return f"{', '.join(N.nom(m) for m in neufs)} : {j} jour{'s' if j > 1 else ''} comparé{'s' if j > 1 else ''} sur {N.SEUIL_JOURS}, réponse au plus tôt le {date(dt.date.today() + dt.timedelta(days=reste))}."
