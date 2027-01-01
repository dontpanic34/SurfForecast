# Taille au bord : scripts

Résultat et explications : `docs/TAILLE_AU_BORD.md`. Rien n'est dans l'appli.

- `../../collect/ww3.py` : le relevé (4 fois par jour, 13 Ko chacun). `../../collect/ww3_points.json` : les points lus, à 12 m de fond devant 400 spots.
- `etape-collecte.yml` : ce qu'il faudrait ajouter à `collect-forecasts.yml` sur `main`, **après l'accord du propriétaire**.
- `ajuster.py` : recalcule `parts.json`, le seul fichier que l'appli aurait à lire. `python3 ajuster.py parts.json ww3-du-17-au-31-decembre-2026.json.gz <autres archives>`
- `ww3-du-17-au-31-decembre-2026.json.gz` : les 354 premières heures, déjà extraites (le serveur efface ses fichiers au bout de deux semaines).
- `mesures/` : les scripts d'essai, tels quels. `export TRAVAIL=<dossier>` avec `ww3/WARP.nc` et `ww3/MARP.nc` (un calcul entier de chaque façade), `ex/`, `tri/`, `lg/` ; lancer `1_extraire`, `2_modeles`, `2b_modeles_novembre`, `../../tri_spots/3_fonds.py`, `3_large`, `4_points`, puis `a1` (perte avec l'échéance), `a3` (parts), `a4` (bouées, après `tri_spots/4_bouees.py`), `a5` (casse et saut), `a6` (notes).

Si la maille du modèle change, `ww3.py` s'arrête et le dit : refaire `ww3_points.json` avec `mesures/5_points_json.py`.
Zone Hossegor à Hendaye : l'essai fonds fins pourra remplacer les lignes de ces spots dans `parts.json` (mêmes champs, `"source":"fin"`).
Dépendances : numpy, h5py, netCDF4, scipy, matplotlib, pillow. Sources : Météo-France et Shom (Licence Ouverte 2.0), Open-Meteo (CC BY 4.0), Candhis / Cerema (Etalab 2.0).

- `vers_kotlin.py <ShoreSizeData.kt>` : écrit les parts de l'appli à partir de `parts.json` (sans les parts incertaines).
