"""Liste des spots de la maquette, lue dans SurfSpotsData.kt (branche claude/refonte).
Usage : python3 spots.py  ->  spots.json"""
import json, re, subprocess
SRC = 'origin/claude/refonte:shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt'
COTES = {'Gironde': 'Gironde', 'Landes': 'Landes', 'Pays Basque': 'Pays basque'}
# Doublons en cours de retrait dans l'appli.
DOUBLONS = {'Lacanau Sud', 'La Garonne', "L'Horizon", 'Biscarrosse Plage Nord', 'Biscarrosse Plage Sud',
            "Cap de l'Homy", 'La Lette Blanche', 'Soustons Plage', 'Les Allassins', 'Les Conches'}
# La Sud touche la digue ; position donnée tant que le fichier n'est pas corrigé.
LA_SUD = (43.65847, -1.44353)

txt = subprocess.check_output(['git', 'show', SRC], text=True)
sortie, cote = [], None
for l in txt.splitlines():
    if m := re.search(r'SurfSubRegionItem\("([^"]+)"', l): cote = COTES.get(m[1])
    m = re.search(r'SurfSpotItem\("([^"]+)",\s*([\d.-]+),\s*([\d.-]+)(?:,\s*(\d+))?', l)
    if not (cote and m) or m[1] in DOUBLONS: continue
    lat, lon = float(m[2]), float(m[3])
    if m[1] == 'La Sud' and abs(lat - LA_SUD[0]) > .0008:
        print('La Sud : position du fichier remplacée', lat, lon); lat, lon = LA_SUD
    sortie.append(dict(n=m[1], lat=lat, lon=lon, o=int(m[4]) if m[4] else None, c=cote))
sortie.sort(key=lambda s: -s['lat'])
json.dump(sortie, open('spots.json', 'w'), ensure_ascii=False, indent=0)
print(len(sortie), {c: sum(s['c'] == c for s in sortie) for c in COTES.values()})
