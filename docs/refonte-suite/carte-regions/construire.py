"""Assemble la page autonome : carte.html + spots.json + photos + police Barlow.
Usage : python3 construire.py <dossier de travail> <sortie.html>"""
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
img = {os.path.basename(f)[:-5]: b64(open(f, 'rb').read()) for f in sorted(glob.glob(D + '/morceaux/*.webp'))}
p = open(ici + '/carte.html').read()
for k, v in (('POLICES', css), ('SPOTS', json.dumps(json.load(open(ici + '/spots.json')), ensure_ascii=False)), ('IMAGES', json.dumps(img)), ('MER', open(ici + '/mer.json').read())): p = p.replace(f'/*{k}*/', v)
open(sortie, 'w').write(p); print(len(img), 'morceaux', round(len(p) / 1048576, 2), 'Mo')
