# Tri des spots

Résultat : `docs/TRI_SPOTS.md`. Rien de tout cela n'est dans l'appli. Il faut `git fetch origin claude/refonte data`, puis `pip install numpy netCDF4 matplotlib pillow`.

```
sh 1_telecharger.sh /tmp/ww3 2026-12-17 2026-12-31   # 25 Go, le serveur garde deux semaines
mkdir -p /tmp/tri
python3 2_extraire.py /tmp/ww3 /tmp/tri   # points proches des spots
python3 3_fonds.py /tmp/tri               # profondeur (carte publique du Shom)
python3 4_bouees.py /tmp/tri              # erreur aux bouées, d'où viennent les seuils de seuils.json
python3 4b_digues.py                      # spots à côté d'une digue (IGN)
python3 5_tri.py /tmp/tri                 # le tri
python3 7_aquitaine.py /tmp/tri           # nos coefficients SWAN en face, et Capbreton
python3 6_controles.py /tmp/tri           # contrôle du choix du point, orientation, sensibilité
python3 8_document.py /tmp/tri            # les tableaux du premier tri (houle et orientation), remplacé
# Tri à quatre critères, celui de docs/TRI_SPOTS.md
python3 4c_terrain.py /tmp/tri            # exposition, forme, dune et arrière de chaque plage (IGN), seuils dans seuils4.json
python3 4d_expositions.py /tmp/tri        # expositions.csv, à côté de celles de l'appli
python3 5b_quatre.py /tmp/tri             # le tri
python3 8b_document.py /tmp/tri           # les tableaux
```

`4c_terrain.py` garde ce qu'il a déjà mesuré : quand un spot a bougé dans l'appli, l'enlever de `terrain.json` et relancer 4b, 4c, 4d, 5, 7, 5b et 8b. `DEPLACES` dans `commun.py` force la position de La Sud ; à vider quand l'appli sera corrigée.
