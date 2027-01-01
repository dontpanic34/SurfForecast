# Fabrique maquette.html à partir de l'écran reconstitué de ../encart-boutons/maquette.html (polices, webcam, scène).
import re, base64, io, pathlib
import numpy as np
from PIL import Image, ImageFilter
ici = pathlib.Path(__file__).parent
src = (ici / '../encart-boutons/maquette.html').read_text()
uris = re.findall(r'data:(?:image|font)/\w+;base64,[A-Za-z0-9+/=]+', src)
fonts, cam, scene = uris[:4], uris[4], uris[8]
# La scène sans les chiffres de houle (ils sont réécrits par la maquette).
im = np.array(Image.open(io.BytesIO(base64.b64decode(scene.split(',')[1]))).convert('RGB')).astype(float)
for x0, y0, x1, y1 in ((225, 335, 495, 412), (300, 414, 440, 440)):
    sub = im[y0:y1, x0:x1]
    m = np.array(Image.fromarray(((sub @ [.3, .59, .11] > 135) * 255).astype('uint8')).filter(ImageFilter.MaxFilter(9))) > 0
    base = sub.copy(); base[m] = np.median(sub[~m], axis=0)
    for _ in range(600):
        base[m] = ((np.roll(base, 1, 0) + np.roll(base, -1, 0) + np.roll(base, 1, 1) + np.roll(base, -1, 1)) / 4)[m]
    base[m] += np.random.default_rng(1).normal(0, 3, base.shape[:2])[..., None].repeat(3, 2)[m]
    im[y0:y1, x0:x1] = base
b = io.BytesIO(); Image.fromarray(im.clip(0, 255).astype('uint8')).save(b, 'JPEG', quality=90)
scene = 'data:image/jpeg;base64,' + base64.b64encode(b.getvalue()).decode()
faces = ''.join('@font-face{font-family:B;font-weight:%d;src:url(%s)}' % (w, u) for w, u in zip((400, 500, 700, 800), fonts))
html = (ici / 'modele.html').read_text().replace('/*POLICES*/', faces).replace('__CAM__', cam).replace('__SCENE__', scene)
(ici / 'maquette.html').write_text(html)
