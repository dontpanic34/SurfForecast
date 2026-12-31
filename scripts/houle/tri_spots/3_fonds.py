"""python3 3_fonds.py <dossier travail> : profondeur (sous les plus basses mers) aux points de calcul, lue sur la carte publique du Shom
(MNT HOMONIM 100 m, service WMS de consultation) en inversant l'échelle de couleurs. Écrit WARP_fond.npy et MARP_fond.npy."""
import sys, io, urllib.request, numpy as np
from PIL import Image
from concurrent.futures import ThreadPoolExecutor
PAL = [(0, None), (15, None), (30, None), (40, None), (100, None), (125, None), (150, None), (1000, None)]
URL = "https://services.data.shom.fr/INSPIRE/wms/r?service=WMS&version=1.3.0&request=GetMap&styles=&crs=EPSG:4326&format=image/png"
LEG = "https://services.data.shom.fr/static/legends/FR/MNT_HOMONIM_TANDEM/Palette_MNT_facade_100m_HOMONIM.PNG"

def ouvrir(u):
    for i in range(4):
        try: return Image.open(io.BytesIO(urllib.request.urlopen(u, timeout=60).read())).convert("RGBA")
        except Exception as e: err = e
    raise err

def palette():
    L = np.asarray(ouvrir(LEG))[:, 15, :3].astype(float)          # carrés de la légende : 0 m est le 3e, tous les 21,7 px
    c = [L[int(53 + 21.65 * i)] for i in range(8)]
    z, rgb = [], []
    for (a, _), (b, _), p, q in zip(PAL, PAL[1:], c, c[1:]):
        for f in np.linspace(0, 1, 60, endpoint=False): z.append(a + f * (b - a)); rgb.append(p + f * (q - p))
    return np.array(z), np.array(rgb), c

def main(tr):
    z, rgb, c = palette(); print("couleurs de 0, 15, 30, 40, 100 m… :", [tuple(int(v) for v in x) for x in c])
    for m in ("WARP", "MARP"):
        d = np.load(f"{tr}/{m}.npz"); la, lo = d["lat"], d["lon"]; out = np.full(len(la), np.nan); res = np.full(len(la), np.nan)
        cases = {}
        for i, k in enumerate(zip(np.floor(la / .1).astype(int), np.floor(lo / .1).astype(int))): cases.setdefault(k, []).append(i)
        def une(kv):
            (a, o), I = kv; I = np.array(I)
            for lay in (["MNT_ATL100m_HOMONIM_PBMA_3857_WMSR"] if m == "WARP" else ["MNT_MED100m_CORSE_HOMONIM_PBMA_3857_WMSR" if o >= 80 else "MNT_MED100m_GDL_CA_HOMONIM_PBMA_3857_WMSR"]):
                g = np.asarray(ouvrir(f"{URL}&layers={lay}&bbox={a/10:.4f},{o/10:.4f},{a/10+.1:.4f},{o/10+.1:.4f}&width=200&height=200")).astype(float)
                y = np.clip(((a / 10 + .1 - la[I]) / .1 * 200).astype(int), 0, 199); x = np.clip(((lo[I] - o / 10) / .1 * 200).astype(int), 0, 199)
                px = g[y, x]; q = np.abs(px[:, None, :3] - rgb[None]).sum(2); j = q.argmin(1)
                out[I] = np.where((px[:, 3] > 0) & (q.min(1) < 40), z[j], 0); res[I] = q.min(1)
        with ThreadPoolExecutor(4) as ex: list(ex.map(une, cases.items()))
        np.save(f"{tr}/{m}_fond.npy", out)
        print(m, len(cases), "cartes ; fonds, quartiles :", np.nanpercentile(out, [0, 25, 50, 75, 100]), "; hors palette :", int((res >= 40).sum()), "sur", len(la))
if __name__ == "__main__": main(sys.argv[1])
