"""Contours du large de la carte des secteurs (SectorSea.kt), calculés une fois pour toutes.
Trait de côte IGN « BDTOPO_V3:limite_terre_mer » (digues comprises), lu en direct sur data.geopf.fr. Licence Ouverte.
Repris de la maquette docs/refonte-suite/carte-regions/mer.py ; écrit le fichier binaire embarqué dans l'appli.
Dépendances : numpy, scipy, contourpy, Pillow.
Usage, depuis la racine du dépôt : python3 scripts/carte/contours_mer.py [dossier de travail]"""
import json, math, os, sys, urllib.request
import numpy as np, contourpy
from PIL import Image, ImageDraw
from scipy import ndimage

Z, DISTANCES = 12, list(range(60, 261, 20))            # grille de 27 m ; distances en mètres, du fondu à la mer unie
def lignes():
    cache = (sys.argv[1] + '/cote.json') if len(sys.argv) > 1 else None
    if cache and os.path.exists(cache): return json.load(open(cache))
    out = []
    while True:
        u = ('https://data.geopf.fr/wfs/ows?SERVICE=WFS&VERSION=2.0.0&REQUEST=GetFeature&TYPENAMES=BDTOPO_V3:limite_terre_mer'
             '&OUTPUTFORMAT=application/json&SRSNAME=EPSG:4326&BBOX=43.20,-2.00,45.75,-0.85,urn:ogc:def:crs:EPSG::4326'
             f'&COUNT=1000&STARTINDEX={len(out)}')
        f = json.load(urllib.request.urlopen(u, timeout=90))['features']; out += f
        if len(f) < 1000: break
    if cache: json.dump(out, open(cache, 'w'))
    return out
def px(lon, lat):
    s = math.sin(math.radians(lat)); n = 256 * 2 ** Z
    return (lon + 180) / 360 * n, (.5 - math.log((1 + s) / (1 - s)) / 4 / math.pi) * n
x0, y0 = px(-1.95, 45.72); x1, y1 = px(-0.90, 43.25); W, H = int(x1 - x0), int(y1 - y0)
im = Image.new('L', (W, H), 0); g = ImageDraw.Draw(im)
for f in lignes():
    c = f['geometry']['coordinates']
    for l in (c if f['geometry']['type'] == 'MultiLineString' else [c]):
        g.line([(x - x0, y - y0) for x, y in (px(p[0], p[1]) for p in l)], fill=1, width=1)
# En Espagne, la couche s'arrête : on ferme la baie d'Hendaye par la côte espagnole approchée.
g.line([(x - x0, y - y0) for x, y in (px(*p) for p in [(-1.792, 43.373), (-1.80, 43.39), (-1.87, 43.385), (-2.0, 43.33)])], fill=1, width=2)
trait = np.array(im, bool)
# La mer : ce qui communique avec le bord ouest sans franchir le trait.
lab, _ = ndimage.label(~ndimage.binary_dilation(trait)); mer = lab == lab[H // 2, 2]
metres = 40075016 / (256 * 2 ** Z) * math.cos(math.radians(44.4))
d = ndimage.distance_transform_edt(~trait) * metres
# Au bord d'une digue qui avance dans la mer, on ne garde qu'une bande étroite de photo (les raccords y passent) :
# la distance se compte depuis la côte débarrassée de ce qui est mince (moins de 220 m), et quatre fois plus vite depuis le reste.
r = int(110 / metres); yy, xx = np.mgrid[-r:r + 1, -r:r + 1]; terre = ~mer
large = ndimage.binary_dilation(ndimage.binary_erosion(terre, xx * xx + yy * yy <= r * r, border_value=1), xx * xx + yy * yy <= r * r)
loin = np.minimum(ndimage.distance_transform_edt(~large) * metres, d * 4)
# Retouches locales : là où un raccord de photos tombe tout près de la côte, la mer unie vient plus près (lat, lon, rayon en m).
for lat_, lon_, rayon in [(43.53381, -1.5224, 320)]:
    cx_, cy_ = px(lon_, lat_); gy, gx = np.ogrid[0:H, 0:W]
    ecart = np.hypot(gx - (cx_ - x0), gy - (cy_ - y0)) * metres
    loin = loin * (1 + 2.2 * np.clip(2 - 2 * ecart / rayon, 0, 1))
def simplifie(p, eps):
    garde = np.zeros(len(p), bool); garde[[0, -1]] = True; pile = [(0, len(p) - 1)]
    while pile:
        a, b = pile.pop()
        if b - a < 2: continue
        u = p[b] - p[a]; n = math.hypot(*u); v = p[a + 1:b] - p[a]
        e = np.abs(u[0] * v[:, 1] - u[1] * v[:, 0]) / n if n else np.hypot(v[:, 0], v[:, 1])
        k = int(e.argmax())
        if e[k] > eps: m = a + 1 + k; garde[m] = True; pile += [(a, m), (m, b)]
    return p[garde]
sortie = []
for dist in DISTANCES:
    champ = np.where(mer, np.minimum(loin, dist + 400), 0.)
    champ = np.pad(champ, 1)                                   # contours fermés au bord de la grille
    anneaux = []
    for l in contourpy.contour_generator(z=champ).lines(dist):
        if len(l) < 12: continue
        l = simplifie(l, .45)
        aire = abs(np.dot(l[:, 0], np.roll(l[:, 1], 1)) - np.dot(l[:, 1], np.roll(l[:, 0], 1))) / 2
        if aire < 60: continue
        n = 256 * 2 ** Z
        anneaux.append([(round((x0 + x - 1 + .5) / n * 2 ** 24), round((y0 + y - 1 + .5) / n * 2 ** 24)) for x, y in l])
    sortie.append(anneaux)
    print(dist, 'm :', len(anneaux), 'contours,', sum(map(len, anneaux)), 'points')
def entier(v, signe=True):
    if signe: v = (v << 1) ^ (v >> 31)
    o = bytearray()
    while True:
        o.append((v & 127) | (128 if v > 127 else 0)); v >>= 7
        if not v: return o
binaire = entier(len(sortie), False)
for anneaux in sortie:
    binaire += entier(len(anneaux), False)
    for a in anneaux:
        binaire += entier(len(a), False); px_, py_ = 0, 0
        for x, y in a: binaire += entier(x - px_) + entier(y - py_); px_, py_ = x, y
FICHIER = 'shared/src/commonMain/composeResources/files/carte/mer.bin'
open(FICHIER, 'wb').write(binaire)
print(FICHIER, os.path.getsize(FICHIER) // 1024, 'Ko')
# aperçu de contrôle
if len(sys.argv) > 1:
    v = np.zeros((H, W, 3), 'uint8'); v[:] = (60, 60, 60); v[mer & (d > DISTANCES[-1])] = (30, 90, 200); v[trait] = 255
    Image.fromarray(v).resize((W // 4, H // 4)).save(sys.argv[1] + '/mer-apercu.png')
