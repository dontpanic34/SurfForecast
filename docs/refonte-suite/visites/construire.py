"""Assemble visites.html (autonome) : modele.html + fonds/ + police Barlow et texture de claude/refonte.
Usage, depuis ce dossier : python3 construire.py"""
import base64, glob, io, json, os, subprocess
from fontTools import subset
from fontTools.ttLib import TTFont
b64 = lambda b: base64.b64encode(b).decode()
git = lambda f: subprocess.check_output(['git', 'show', 'origin/claude/refonte:' + f])
css = ''
for poids, nom in ((500, '500Medium'), (700, '700Bold'), (800, '800ExtraBold')):
    f = TTFont(io.BytesIO(git(f'docs/refonte/assets/polices/Barlow_{nom}.ttf')))
    s = subset.Subsetter(); s.populate(unicodes=[*range(32, 127), *range(160, 256), 0x152, 0x153, 0x2019]); s.subset(f)
    f.flavor = 'woff2'; o = io.BytesIO(); f.save(o)
    css += f"@font-face{{font-family:Barlow;font-weight:{poids};src:url(data:font/woff2;base64,{b64(o.getvalue())}) format('woff2')}}\n"
eau = 'data:image/webp;base64,' + b64(git('shared/src/commonMain/composeResources/drawable/bg_eau.webp'))
fonds = {os.path.basename(f)[:-5]: 'data:image/webp;base64,' + b64(open(f, 'rb').read()) for f in sorted(glob.glob('fonds/*.webp'))}
p = open('modele.html').read()
for k, v in (('/*POLICES*/', css), ('/*EAU*/', eau), ('/*FONDS*/', json.dumps(fonds)), ('/*ZONES*/', open('fonds.json').read())):
    p = p.replace(k, v)
open('visites.html', 'w').write(p); print(round(len(p) / 1024), 'Ko')
