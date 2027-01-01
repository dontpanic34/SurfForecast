# interactif-modele.html + polices et webcam de ../encart-boutons/maquette.html + scènes 3D (scenes.js) -> maquette-interactive.html
import re, base64, pathlib
ici = pathlib.Path(__file__).parent
uris = re.findall(r'data:(?:image|font)/\w+;base64,[A-Za-z0-9+/=]+', (ici / '../encart-boutons/maquette.html').read_text())
faces = ''.join('@font-face{font-family:B;font-weight:%d;src:url(%s)}' % (w, u) for w, u in zip((400, 500, 700, 800), uris[:4]))
html = (ici / 'interactif-modele.html').read_text().replace('/*POLICES*/', faces).replace('__CAM__', uris[4])
for n in ('plage-jour', 'ciel-jour', 'plage-nuit', 'ciel-nuit'):
    html = html.replace('__%s__' % n, 'data:image/jpeg;base64,' + base64.b64encode((ici / f'scene-{n}.jpg').read_bytes()).decode())
(ici / 'maquette-interactive.html').write_text(html)
