# Première comparaison de GEFS et de MARC aux bouées (1er janvier 2027)
À lancer depuis ce dossier, avec un clone de `main` dans `/home/user/SurfForecast` et la branche `data` récupérée. Dépendances : numpy, eccodes.
`mkdir arch`, puis : `bouees.py <codes séparés par des virgules>` (archive Candhis), `om.py` et `om6.py` (Open-Meteo), `gefs_arch.py 0 4` à `3 4` (NOAA, environ 2 min à quatre), `marc_arch.py` (Ifremer, à relancer jusqu'à 72 / 72), enfin `tableau_hauteur.py`, `tableau_marc.py`, `tableau_periode_melanges.py`.
Résultats et limites : `docs/MODELES_PAR_SITE.md`. Le suivi quotidien est fait par `scripts/notes/` sur `main`.
