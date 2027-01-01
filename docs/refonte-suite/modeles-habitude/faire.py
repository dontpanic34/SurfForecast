"""Fabrique maquette.html (autonome : police et texture intégrées). Usage : python3 faire.py
Police Barlow et texture prises sur origin/claude/refonte."""
import base64, subprocess, json

def git(chemin):
    return base64.b64encode(subprocess.check_output(['git', 'show', 'origin/claude/refonte:' + chemin])).decode()

polices = ''.join(
    "@font-face{font-family:Barlow;font-weight:%d;src:url(data:font/ttf;base64,%s) format('truetype')}\n"
    % (poids, git('docs/refonte/assets/polices/Barlow_%d%s.ttf' % (poids, nom)))
    for poids, nom in ((500, 'Medium'), (700, 'Bold'), (800, 'ExtraBold')))
eau = git('shared/src/commonMain/composeResources/drawable/bg_eau.webp')

page = open('modele.html').read().replace('__EAU__', 'data:image/webp;base64,' + eau).replace('/*POLICES*/', polices)
open('maquette.html', 'w').write(page)
