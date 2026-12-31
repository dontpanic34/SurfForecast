"""Télécharge chaque calcul WW3 (17-31 décembre), garde les points proches des spots et des bouées à toutes les échéances, efface le fichier."""
import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import sys, os, subprocess, datetime as dt, numpy as np, netCDF4
sys.path.insert(0, DEPOT+"/scripts/houle/tri_spots"); os.chdir(DEPOT)
from commun import spots, km, BOUEES
from concurrent.futures import ProcessPoolExecutor
S = os.environ["TRAVAIL"]; V = ["hs", "t0m1", "ptp", "dir", "hsts"]
LARGE = [(44.0, -2.6)]
def noeuds(m):
    d = netCDF4.Dataset(f"{S}/ww3/{m}.nc"); la, lo = np.asarray(d["latitude"][:]), np.asarray(d["longitude"][:]); k = np.zeros(len(la), bool)
    for s in spots(): k |= km(s["lat"], s["lon"], la, lo) < 6
    for b in list(BOUEES.values()): k |= km(b[0], b[1], la, lo) < 2.5
    for b in LARGE: k |= km(b[0], b[1], la, lo) < 4
    k |= (np.abs(la * 12 - np.round(la * 12)) < .25) & (np.abs(lo * 12 - np.round(lo * 12)) < .25) if False else k
    return np.where(k)[0]
def un(a):
    m, t = a; o = f"{S}/ex/{m}-{t}.npz"
    if os.path.exists(o): return "déjà"
    f = f"{S}/ww3/tmp-{m}-{t}.nc"; n = f"{t}:00:00Z"
    u = f"https://meteofrance-pnt.s3.rbx.io.cloud.ovh.net/pnt/{n}/vague-surcote/WW3-{m}/001/SP1/vague-surcote-WW3-{m}__001__SP1__000H999H__{n}.nc"
    if subprocess.call(["curl", "-sf", "--retry", "4", "-o", f, u]): 
        if os.path.exists(f): os.remove(f)
        return f"absent {m} {t}"
    try:
        d = netCDF4.Dataset(f); d.set_auto_maskandscale(True); idx = np.load(f"{S}/ex/idx-{m}.npy")
        x = {v: np.stack([np.ma.filled(d[v][i, :].astype("f4"), np.nan)[idx] for i in range(len(d["time"]))]).astype("f4") for v in V}
        np.savez(o[:-4] + ".part.npz", t=np.round(d["time"][:] * 24).astype(int), **x); os.rename(o[:-4] + ".part.npz", o)
        return "ok"
    finally: os.remove(f)
if __name__ == "__main__":
    for m in ("WARP", "MARP"):
        i = noeuds(m); np.save(f"{S}/ex/idx-{m}.npy", i); print(m, len(i), flush=True)
    j = dt.datetime(2026, 12, 17); L = []
    while j <= dt.datetime(2026, 12, 31, 18): L += [(m, j.strftime("%Y-%m-%dT%H")) for m in ("WARP", "MARP")]; j += dt.timedelta(hours=6)
    L.sort(key=lambda x: x[0] == "MARP")
    with ProcessPoolExecutor(6) as ex:
        for a, r in zip(L, ex.map(un, L)): print(*a, r, flush=True)
