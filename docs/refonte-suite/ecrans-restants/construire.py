#!/usr/bin/env python3
"""Fabrique ecrans.html (un seul fichier, tout embarqué). À lancer depuis ce dossier : python3 construire.py"""
import importlib, os, sys
sys.dont_write_bytecode = True
from kit import app_image, polices
from style import CSS

SECTIONS = [("e1_niveaux", "1. Comparaison des niveaux du profil"), ("e2_planche", "2. Formulaire de planche"),
            ("e3_reglages", "3. Sous-pages des réglages"), ("e4_clair", "4. Vue Nouveau en thème clair")]
css, corps = CSS, ""
for module, titre in SECTIONS:
    if not os.path.exists(module + ".py"):
        continue
    m = importlib.import_module(module)
    css += m.CSS
    corps += f"<h2>{titre}</h2>" + m.ecrans()
page = ('<!doctype html><html lang="fr"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
        f'<title>Surf Log : écrans restants</title><style>{polices()}:root{{--eau:url({app_image("bg_eau", 700)})}}{css}</style><body>{corps}')
open("ecrans.html", "w").write(page)
print("ecrans.html", len(page) // 1024, "Ko")
