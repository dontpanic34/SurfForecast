# modele.html + polices et webcam de ../encart-boutons/maquette.html + scène 3D de ../vue-3d -> maquette.html
import re, base64, pathlib
ici = pathlib.Path(__file__).parent
uris = re.findall(r'data:(?:image|font)/\w+;base64,[A-Za-z0-9+/=]+', (ici / '../encart-boutons/maquette.html').read_text())
faces = ''.join('@font-face{font-family:B;font-weight:%d;src:url(%s)}' % (w, u) for w, u in zip((400, 500, 700, 800), uris[:4]))
scene = 'data:image/jpeg;base64,' + base64.b64encode((ici / '../vue-3d/scene-3d-9h.jpg').read_bytes()).decode()
(ici / 'maquette.html').write_text((ici / 'modele.html').read_text().replace('/*POLICES*/', faces).replace('__CAM__', uris[4]).replace('__SCENE__', scene).replace('__CIEL__', 'data:image/jpeg;base64,' + base64.b64encode((ici / 'ciel-montalivet.jpg').read_bytes()).decode()))
