"""Télécharge les photos aériennes IGN (data.geopf.fr) le long de la côte et les range en
morceaux WebP de 512 px à bords fondus. Rien de tout ça ne va dans le dépôt.
Usage : python3 tuiles.py <dossier de travail>   ->  <dossier>/morceaux/z_x_y.webp"""
import json, math, os, sys, time, urllib.request
from concurrent.futures import ThreadPoolExecutor
import numpy as np
from PIL import Image
from scipy import ndimage

D = sys.argv[1]; os.makedirs(D + '/brut', exist_ok=True); os.makedirs(D + '/morceaux', exist_ok=True)
for f in os.listdir(D + '/morceaux'): os.remove(D + '/morceaux/' + f)
URL = ('https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS'
       '&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg&TILEMATRIX=%d&TILECOL=%d&TILEROW=%d')
spots = json.load(open('spots.json'))
def px(lat, lon, z):
    s = math.sin(math.radians(lat)); n = 256 * 2 ** z
    return (lon + 180) / 360 * n, (.5 - math.log((1 + s) / (1 - s)) / 4 / math.pi) * n
# Trait de côte simplifié : les spots, plus quelques points là où la ligne droite s'écarte.
cote = [(s['lat'], s['lon']) for s in spots if s['n'] not in ('La Chambrette', 'Belharra')]
cote += [(45.62, -1.08), (45.575, -1.088), (44.585, -1.225), (43.36, -1.79)]
cote.sort(key=lambda p: -p[0])
# niveau, demi-largeur en km (mer, terre), fondu en km, tronçons (latitudes) ou None, qualité
NIV = [(8, 400, 400, 0, None, 50), (10, 45, 42, 12, None, 42), (12, 2.0, 19.0, 3, None, 38),
       (13, 1.3, 6.0, .9, None, 42),
       (14, 1.1, 3.6, .5, None, 34),
       (15, .8, 1.7, .28, 'spots', 30),
       (16, .55, 1.0, .16, [(43.73, 43.62), (43.545, 43.45)], 32)]
def tuile(a):
    z, x, y = a; f = f'{D}/brut/{z}_{x}_{y}.jpg'
    if not os.path.exists(f):
        for k in range(5):
            try:
                b = urllib.request.urlopen(URL % (z, x, y), timeout=40).read(); break
            except urllib.error.HTTPError as e:
                if e.code == 404: b = b''; break
                time.sleep(2 ** k)
            except Exception: time.sleep(2 ** k)
        else: raise SystemExit(f'échec {a}')
        open(f + '.tmp', 'wb').write(b); os.replace(f + '.tmp', f)
    return f
def dedans(cx, cy, z, X, Y, kpx, mer, terre, fondu, iv, pas=8):
    """Opacité du morceau (512 px) selon la distance à la côte et les tronçons."""
    yy, xx = np.mgrid[0:512:pas, 0:512:pas].astype(float); yy += cy * 512 + pas / 2; xx += cx * 512 + pas / 2
    d = np.full(xx.shape, 1e12); sg = np.ones(xx.shape)
    for i in range(len(X) - 1):
        ax, ay, bx, by = X[i], Y[i], X[i + 1], Y[i + 1]; l = (bx - ax) ** 2 + (by - ay) ** 2
        if not l: continue
        t = np.clip(((xx - ax) * (bx - ax) + (yy - ay) * (by - ay)) / l, 0, 1)
        e = np.hypot(xx - ax - t * (bx - ax), yy - ay - t * (by - ay)); m = e < d
        d[m] = e[m]; sg[m] = np.sign((xx - ax) * (by - ay) - (yy - ay) * (bx - ax))[m]
    a = np.clip((np.where(sg > 0, terre, mer) - d * kpx) / fondu, 0, 1) if fondu else np.ones(d.shape)
    if iv:
        b = np.zeros(d.shape)
        for u, v in iv: b = np.maximum(b, np.clip(np.minimum(yy - u, v - yy) * kpx / fondu, 0, 1))
        a = np.minimum(a, b)
    return a

plan = {}
for z, mer, terre, fondu, tr, q in NIV:
    P = [px(*p, z) for p in cote]; X = np.array([p[0] for p in P]); Y = np.array([p[1] for p in P])
    kpx = 40075 * math.cos(math.radians(44.4)) / (256 * 2 ** z)      # km par pixel
    iv = [(px(s['lat'], 0, z)[1] - 1.6 / kpx, px(s['lat'], 0, z)[1] + 1.6 / kpx) for s in spots] if tr == 'spots' else \
         [(px(a, 0, z)[1], px(b, 0, z)[1]) for a, b in tr or []]
    b0, b1 = (px(45.95, -2.6, z), px(43.0, 0, z)) if z < 10 else \
             ((X.min() - mer / kpx, Y.min() - 2 / kpx), (X.max() + terre / kpx, Y.max() + 2 / kpx))
    plan[z] = [(cx, cy, a) for cy in range(int(b0[1] // 512), int(b1[1] // 512) + 1) for cx in range(int(b0[0] // 512), int(b1[0] // 512) + 1)
               if (a := dedans(cx, cy, z, X, Y, kpx, mer, terre, fondu, iv)).max() > .02]
besoin = {(z, cx * 2 + i, cy * 2 + j) for z in plan for cx, cy, _ in plan[z] for i in (0, 1) for j in (0, 1)}
print(len(besoin), 'tuiles'); t0 = time.time()
with ThreadPoolExecutor(20) as ex: list(ex.map(tuile, sorted(besoin)))
print('téléchargées en', round(time.time() - t0), 's', flush=True)

def morceau(z, cx, cy):
    im = Image.new('RGB', (512, 512), 'white')
    for i in (0, 1):
        for j in (0, 1):
            f = f'{D}/brut/{z}_{cx * 2 + i}_{cy * 2 + j}.jpg'
            if os.path.exists(f) and os.path.getsize(f): im.paste(Image.open(f).convert('RGB'), (i * 256, j * 256))
    return im
def vide(A):  # pas de photo : dalles d'un blanc pur, au large
    lab, n = ndimage.label(ndimage.binary_opening(A.min(2) >= 253, iterations=2))
    return np.isin(lab, 1 + np.flatnonzero(ndimage.sum(lab > 0, lab, range(1, n + 1)) > 900)) if n else np.zeros(A.shape[:2], bool)

# Les photos fines (z >= 13) n'ont pas les couleurs du satellite (z <= 12) : on ramène leurs grandes
# teintes vers le satellite, mesurées sur une grille z11 lissée, pour que le zoom ne change pas de couleur.
xs = [c[0] for c in plan[13]]; ys = [c[1] for c in plan[13]]; ox, oy = min(xs) // 2 * 2, min(ys) // 2 * 2
gw, gh = (max(xs) - ox + 2) * 128, (max(ys) - oy + 2) * 128
def grille(z, pas):
    G = np.zeros((gh, gw, 3), 'float32'); M = np.zeros((gh, gw), 'float32'); k = 2 ** (13 - z); t = 512 // pas
    for cx, cy, _ in plan[z]:
        A = np.asarray(morceau(z, cx, cy)).astype('float32'); m = (~vide(A) if z > 12 else np.ones(A.shape[:2])).astype('float32')
        X0, Y0 = int((cx * k - ox) * 128), int((cy * k - oy) * 128)
        if X0 < 0 or Y0 < 0 or X0 + t > gw or Y0 + t > gh: continue
        r = lambda v: v.reshape(t, pas, t, pas, -1).mean((1, 3))
        G[Y0:Y0 + t, X0:X0 + t] = r(A * m[..., None]); M[Y0:Y0 + t, X0:X0 + t] = r(m)[..., 0]
    return G, M
(g13, m13), (g12, m12) = grille(13, 4), grille(12, 2)
# Écart mesuré case par case là où les deux niveaux ont une photo, puis lissé : pas de marche aux bords sans photo.
w = np.minimum(m13, m12); d = (g12 / np.maximum(m12, 1e-6)[..., None] - g13 / np.maximum(m13, 1e-6)[..., None]) * w[..., None]
f = lambda v: ndimage.gaussian_filter(v, 8)
ecart = np.dstack([f(d[..., c]) for c in range(3)]) / np.maximum(f(w), .02)[..., None]

def fabrique(a):
    z, cx, cy, al, q = a
    im = morceau(z, cx, cy); A = np.asarray(im).astype('float32')
    al = np.clip(np.asarray(Image.fromarray((al * 255).astype('uint8')).resize((512, 512), Image.BICUBIC)) / 255., 0, 1)
    if z > 12:
        v = vide(A)
        if v.any(): al = al * np.clip((ndimage.distance_transform_edt(~v) - 3) / 90, 0, 1)
        k = 2 ** (13 - z); u = (np.arange(512) + .5) / 4 * k - .5
        gy, gx = np.meshgrid((cy * k - oy) * 128 + u, (cx * k - ox) * 128 + u, indexing='ij')
        C = np.dstack([ndimage.map_coordinates(ecart[..., c], [gy, gx], order=1, mode='nearest') for c in range(3)])
        A = np.clip(A + C * (.95 - .4 * al)[..., None], 0, 255)
    al = al * al * (3 - 2 * al)
    if al.max() < .02: return 0
    A[al == 0] = 0
    A = np.dstack([A, np.round(al * 15) * 17]) if al.min() < .99 else A
    f = f'{D}/morceaux/{z}_{cx}_{cy}.webp'; Image.fromarray(A.astype('uint8')).save(f, quality=q, method=5, alpha_quality=60)
    return os.path.getsize(f)
if __name__ == '__main__':
    from multiprocessing import get_context
    total = 0
    with get_context('fork').Pool() as p:
        for z, *_, q in NIV:
            r = p.map(fabrique, [(z, *c, q) for c in plan[z]], 4); total += sum(r)
            print(z, sum(v > 0 for v in r), 'morceaux', sum(r) // 1024, 'Ko', flush=True)
    print('total', total // 1024, 'Ko')
