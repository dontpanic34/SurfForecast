"""Effet local des digues du port : hauteur avec / sans, dans des boîtes de 50 à 100 m, pour SWAN et pour la pente douce.
  python3 ombre.py <dossier SWAN> <cas> <pente_douce.npz>"""
import sys, os, json, numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from swan_fin import *
from pyproj import Transformer; from scipy import ndimage as nd
W, cas, pd = sys.argv[1:4]; t = Transformer.from_crs(2154, 4326, always_xy=True); P = np.load(pd); g = PORTS["z1"]
B = {"200 m au large de l'entrée": (341020, 341100, 6294120, 6294220), "50 m devant l'entrée": (341180, 341235, 6294140, 6294200), "chenal, juste entre les digues": (341285, 341340, 6294160, 6294200), "chenal, 150 m dedans": (341380, 341450, 6294125, 6294165),
     "plage au nord, 0 à 80 m de la digue": (341270, 341330, 6294235, 6294310), "plage de l'Estacade, 0 à 80 m": (341330, 341430, 6294020, 6294095), "plage de l'Estacade, 100 à 200 m": (341300, 341420, 6293900, 6294000)}
for n, (x0, x1, y0, y1) in B.items():
    X, Y = np.meshgrid(np.arange(x0, x1, 5.), np.arange(y0, y1, 5.)); lo, la = t.transform(X, Y); o = []
    for v in ("avec", "sans"):
        h = np.load(f"{W}/z1port_{v}_{cas}/res.npz")["hs"]; o.append(nd.map_coordinates(h, [(g[3] - la) / g[5], (lo - g[0]) / g[4]], order=0))
    for v in ("avec", "sans"): o.append(nd.map_coordinates(P[v], [(Y - P["y"][0]) / 5, (X - P["x"][0]) / 5], order=0))
    m = (o[0] > .02) & (o[1] > .02) & (o[2] > .01) & (o[3] > .01); r = lambda a, b: float(np.sqrt((a[m] ** 2).mean() / (b[m] ** 2).mean())) if m.any() else float("nan")
    print(f"{n:38s} SWAN {r(o[0], o[1]):.2f}   pente douce {r(o[2], o[3]):.2f}   (Hs SWAN avec : {o[0][m].mean():.2f} m)")
