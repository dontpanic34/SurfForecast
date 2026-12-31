Ouvrir ../maquette.html dans un navigateur. Pour reconstruire : node build.js (dans ce dossier).
Le vent sur la mer est provisoire (estimé depuis les spots) tant que `python3 vent.py` n'a pas été lancé (quota Open-Meteo du jour atteint le 31 décembre) ; lancé, relancer node build.js.
atl.py télécharge la houle de tout l’Atlantique (atl.json, nécessaire à build.js), à relancer après data.py.
data.py télécharge les prévisions, puis z.py calcule les vagues aux spots (à lancer après data.py).
Photos aériennes : © IGN. Prévisions : Open-Meteo. Police Barlow : licence jointe.
