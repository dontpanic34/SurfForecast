#!/usr/bin/env python3
"""Fabrique l'exemple embarqué de la carte « Où surfer » à partir des prévisions figées de la maquette (modeles.json, 31 décembre 2026).

Il sert tant que la tâche planifiée n'est pas activée ; à retirer ensuite. Usage : python3 exemple.py modeles.json <dossier>
"""
import datetime, json, os, sys
import carte

M = json.load(open(sys.argv[1]))
grilles, place, vagues, vent = {}, {}, [], []
n = 0
for g, G in M["grilles"].items():
    grilles[g] = G
    place[g] = (n, n + len(G["mer"]))
    n += len(G["mer"])
    for j in range(len(G["mer"])):
        for genre, sortie, modeles in (("vagues", vagues, carte.VAGUES), ("vent", vent, carte.VENT)):
            r = {}
            for m in modeles:
                c = M[genre][m][g][j]
                s = [carte.prolonger(list(x) + [None] * (carte.NPAS - len(x))) for x in c] if c else [None]
                # Dans la maquette, la hauteur est en décimètres.
                r[m] = None if any(x is None for x in s) else [[v / 10 for v in s[0]], *s[1:]] if genre == "vagues" else s
            sortie.append(r)
debut = int(datetime.datetime.fromisoformat(M["debut"] + "T00:00:00+01:00").timestamp())
os.makedirs(sys.argv[2], exist_ok=True)
carte.tout_ecrire(sys.argv[2], grilles, place, vagues, vent, debut, debut)
