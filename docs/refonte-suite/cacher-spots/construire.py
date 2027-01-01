"""Assemble la page autonome : carte.html + spots.json + photos + police Barlow.
Copie de ../carte-regions/construire.py pour la maquette « cacher des spots ».
Photos (tuiles.py de carte-regions) jusqu'au niveau 14 seulement, pour un fichier léger.
Usage, depuis ce dossier : python3 construire.py <dossier de travail> cacher-spots.html"""
import base64, glob, io, json, os, subprocess, sys
from fontTools import subset
from fontTools.ttLib import TTFont
D, sortie = sys.argv[1:3]; ici = os.path.dirname(os.path.abspath(__file__)); b64 = lambda b: base64.b64encode(b).decode()
css = ''
for poids, nom in ((500, '500Medium'), (700, '700Bold'), (800, '800ExtraBold')):
    f = TTFont(io.BytesIO(subprocess.check_output(['git', 'show', f'origin/claude/refonte:docs/refonte/assets/polices/Barlow_{nom}.ttf'])))
    s = subset.Subsetter(subset.Options(layout_features=['kern', 'tnum'])); s.populate(unicodes=[*range(32, 127), *range(160, 256), 0x152, 0x153, 0x2019, 0x2013]); s.subset(f)
    f.flavor = 'woff2'; o = io.BytesIO(); f.save(o)
    css += f"@font-face{{font-family:Barlow;font-weight:{poids};src:url(data:font/woff2;base64,{b64(o.getvalue())}) format('woff2')}}\n"
img = {os.path.basename(f)[:-5]: b64(open(f, 'rb').read()) for f in sorted(glob.glob(D + '/morceaux/*.webp')) if int(os.path.basename(f).split('_')[0]) <= 14}
p = open(ici + '/cacher.html').read()
for k, v in (('POLICES', css), ('SPOTS', json.dumps(json.load(open(ici + '/../carte-regions/spots.json')), ensure_ascii=False)), ('IMAGES', json.dumps(img))): p = p.replace(f'/*{k}*/', v)
open(sortie, 'w').write(p); print(len(img), 'morceaux', round(len(p) / 1048576, 2), 'Mo')
