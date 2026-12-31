"""Récupère les grilles à 1 m de Litto3D Nouvelle-Aquitaine 2020-2022 (Shom - IGN, 2025, licence ouverte,
https://doi.org/10.17183/LITTO3D_NAQ_2020_2022, zéro IGN69, Lambert 93) sans télécharger les nuages de points :
lecture par morceaux des archives du Shom.

  python3 litto3d.py <dossier> <dalle> [<dalle> ...]      ex. 0335_6295 (coin nord-ouest, en km, dalle de 5 km)
"""
import os, sys, time, py7zr
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from http7z import ouvrir
URL = "https://services.data.shom.fr/INSPIRE/telechargement/prepackageGroup/LITTO3D_NAQ_2020_2022_PACK_DL/prepackage/{0}/file/{0}.7z"
for d in sys.argv[2:]:
    t = time.time(); f = ouvrir(URL.format(d))
    with py7zr.SevenZipFile(f) as z:
        noms = [n for n in z.getnames() if "/MNT1m/" in n and n.endswith(".asc") and ".." not in n]
        z.reset(); z.extract(path=sys.argv[1], targets=noms)
    print(d, len(noms), "km²", f.raw.lu >> 20, "Mo lus sur", f.raw.n >> 20, f"{time.time() - t:.0f} s", flush=True)
