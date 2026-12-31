"""Part des fonds réellement mesurée par Litto3D devant chaque spot (le reste vient de la carte Shom à 100 m).  python3 couverture.py <fonds.npz>"""
import sys, os, json, numpy as np
from scipy import ndimage as nd
sys.argv = [sys.argv[0], "", sys.argv[1], "z1", ""]
ICI = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, ICI)
F = np.load(sys.argv[2]); z, m, lon, lat = F["z"], F["litto"], F["lon"], F["lat"]; import math
for zone, sp in json.load(open(ICI + "/spots_fins.json")).items():
    for s in sp:
        n, la, lo, f = s[:4]; mx = 111320 * math.cos(math.radians(la)); b = math.radians(f)
        R, C = np.meshgrid(np.arange(-100, 2500, 5.), np.arange(-100, 101, 10.)); X = lo + (R * math.sin(b) + C * math.cos(b)) / mx; Y = la + (R * math.cos(b) - C * math.sin(b)) / 110950
        i = np.clip(np.round((Y - lat[0]) / (lat[1] - lat[0])).astype(int), 0, len(lat) - 1); j = np.clip(np.round((X - lon[0]) / (lon[1] - lon[0])).astype(int), 0, len(lon) - 1)
        zz, mm = z[i, j], m[i, j]; o = [f"{100 * mm[(zz < a) & (zz >= b2)].mean():.0f} %" if ((zz < a) & (zz >= b2)).any() else "-" for a, b2 in ((0, -5), (-5, -10), (-10, -20), (-20, -40))]
        print(zone, f"{n:42s}", "0-5 m", o[0], "| 5-10 m", o[1], "| 10-20 m", o[2], "| 20-40 m", o[3])
