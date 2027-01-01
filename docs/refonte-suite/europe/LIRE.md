Ouvrir ../maquette.html dans un navigateur. Pour reconstruire : node build.js (dans ce dossier).
atl.py télécharge la houle de tout l’Atlantique (atl.json, nécessaire à build.js), à relancer après data.py.
data.py télécharge les prévisions, puis z.py calcule les vagues aux spots (à lancer après data.py).
Photos aériennes : © IGN. Prévisions : Open-Meteo. Police Barlow : licence jointe.
vent.py ajoute le vent sur la mer à data.json et atl.json, à lancer après data.py et atl.py.
