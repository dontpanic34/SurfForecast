Pour reconstruire la maquette : node build.js (dans ce dossier, avec les polices sous docs/refonte/assets/polices/). Page : proto.html, prévisions : modeles.json.
secteurs.py (avant build.js) trace la côte des secteurs, télécharge les photos nettes (tiles/, legeres/, pas dans le dépôt) et écrit secteurs.json.
modeles.py télécharge les prévisions de chaque modèle (vagues et vent, Europe, Atlantique et spots) et écrit modeles.json. Changer DEBUT pour une autre semaine. Une fois par jour au plus (quota d’Open-Meteo), environ 20 minutes.
Anciens fichiers, plus utilisés : data.py, atl.py, vent.py, z.py, data.json, atl.json.
Photos aériennes : © IGN. Prévisions : Open-Meteo. Police Barlow : licence jointe.
