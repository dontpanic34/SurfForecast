"""python3 4_bouees.py <dossier travail> : erreur du modèle WW3 aux bouées (hauteur, période, direction). Sert à fixer les seuils AVANT de comparer
les spots. Mesures : pages Candhis (Cerema, licence Etalab 2.0) et branche `data` du dépôt. bouees.json garde les mesures lues."""
import sys, os, re, json, gzip, base64, subprocess, urllib.request, numpy as np, datetime as D
from commun import km, BOUEES, ecart

def candhis(code):
    h = urllib.request.urlopen("https://candhis.cerema.fr/_public_/campagne.php?" + base64.b64encode(f"camp={code}".encode()).decode(), timeout=60).read().decode("utf-8", "replace")
    res = {}
    for m in re.finditer(r"arrDataPHP\[(\d)\]\s*=\s*eval\('(\[\[.*?\]\])'\);", h):
        k = {0: "hs", 1: "th", 2: "dir"}.get(int(m[1]))
        if k:
            for r in json.loads(m[2].replace("\\/", "/")): res.setdefault(r[0].replace(" ", "T"), {})[k] = r[1]
    return res

def mesures(tr):
    f = f"{tr}/bouees.json"
    if os.path.exists(f): return json.load(open(f))
    B = {}
    for c in BOUEES:
        try: B[c] = candhis(c)
        except Exception as e: print(c, "non lue :", str(e)[:80]); B[c] = {}
    L = subprocess.check_output(["git", "ls-tree", "-r", "--name-only", "origin/data", "data/runs"], cwd=os.path.dirname(__file__) + "/../../..").decode().split()
    for p in L:
        if p > "data/runs/2026-12-17":
            for c, v in json.loads(gzip.decompress(subprocess.check_output(["git", "show", "origin/data:" + p])))["buoys"].items():
                if v and c in B: B[c].update({t: x for t, x in v.items()})
    json.dump(B, open(f, "w")); return B

def main(tr):
    B = mesures(tr); W = {m: dict(np.load(f"{tr}/{m}.npz")) for m in ("WARP", "MARP")}; ref = D.datetime(1990, 1, 1); L = []
    print("bouée ; heures ; hauteur mesurée ; erreur type hauteur (m, % après retrait du biais) ; biais ; période pic : erreur type ; direction : erreur type, biais")
    for c, (la, lo, z) in BOUEES.items():
        m, w = min(W.items(), key=lambda x: km(la, lo, x[1]["lat"], x[1]["lon"]).min()); i = int(km(la, lo, w["lat"], w["lon"]).argmin())
        o = {}
        for t, x in B[c].items():
            try: h = (D.datetime.fromisoformat(t[:16]) - ref).total_seconds() / 3600
            except ValueError: continue
            if abs(h - round(h)) < .01 and x.get("hs"): o[round(h)] = x
        P = [(w["hs"][k, i], float(o[h]["hs"]), w["dir"][k, i], float(o[h].get("dir") or np.nan), w["t0m1"][k, i], float(o[h].get("th") or np.nan)) for k, h in enumerate(w["t"]) if h in o]
        if len(P) < 24: continue
        a = np.array(P, float); r = np.log(a[:, 0] / a[:, 1]); dd = (a[:, 2] - a[:, 3] + 180) % 360 - 180; dt = a[:, 4] - a[:, 5]
        x = (len(P), a[:, 1].mean(), np.std(a[:, 0] - a[:, 1]), 100 * np.std(r), 100 * r.mean(), np.nanstd(dt), np.nanstd(dd), np.nanmean(dd)); L.append(x)
        print(c, m, " ".join(f"{v:.2f}" for v in x), f"(point à {km(la, lo, w['lat'][i], w['lon'][i]):.1f} km)")
    print("médiane :", np.round(np.nanmedian(np.array(L)[:, 1:], axis=0), 2))
if __name__ == "__main__": main(sys.argv[1])
