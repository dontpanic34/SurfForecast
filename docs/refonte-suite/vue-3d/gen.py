# modele.html + polices et webcam de ../encart-boutons/maquette.html + scènes 3D (rendues par app/src/main/assets/mer3d.html) -> maquette.html
import re, base64, pathlib
ici = pathlib.Path(__file__).parent
uris = re.findall(r'data:(?:image|font)/\w+;base64,[A-Za-z0-9+/=]+', (ici / '../encart-boutons/maquette.html').read_text())
faces = ''.join('@font-face{font-family:B;font-weight:%d;src:url(%s)}' % (w, u) for w, u in zip((400, 500, 700, 800), uris[:4]))
html = (ici / 'modele.html').read_text().replace('/*POLICES*/', faces).replace('__CAM__', uris[4])
for h in (9, 19):
    html = html.replace(f'__S{h}__', 'data:image/jpeg;base64,' + base64.b64encode((ici / f'scene-3d-{h}h.jpg').read_bytes()).decode())
(ici / 'maquette.html').write_text(html)
