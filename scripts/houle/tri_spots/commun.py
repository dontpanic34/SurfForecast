"""Spots de France lus dans l'appli (branche origin/claude/refonte), distances, bouées. Voir LISEZMOI.md."""
import re, subprocess, numpy as np
KT = "shared/src/commonMain/kotlin/com/surfcast/surfforecast/"
AVANT = "18d2d43^"   # dernier état de l'appli avant les ajouts du 31 décembre 2026 (41 spots en France)

def fichier(nom, rev="origin/claude/refonte"):
    return subprocess.check_output(["git", "show", f"{rev}:{KT}{nom}"]).decode()

DEPLACES = {"La Sud": (43.65847, -1.44353)}   # position confirmée par le propriétaire (à côté de la digue), en attendant qu'elle soit corrigée dans l'appli

def spots(rev="origin/claude/refonte"):
    db = fichier("SurfSpotsData.kt", rev)
    db = db[db.index('name = "France"'):]
    fin = db.find("SurfCountryItem(")
    db = db[:fin] if fin > 0 else db
    out = []
    for bloc in db.split('SurfSubRegionItem("')[1:]:
        r = bloc.split('"')[0]
        for n, a, o, d in re.findall(r'SurfSpotItem\("((?:[^"\\]|\\.)+)", *(-?[\d.]+), *(-?[\d.]+)(?:, *(\d+))?', bloc):
            out.append(dict(region=r, nom=n, lat=float(a), lon=float(o), face=int(d) if d else None))
    for s in out:
        if s["nom"] in DEPLACES: s["lat"], s["lon"] = DEPLACES[s["nom"]]
    return out

def km(la, lo, la2, lo2):
    return np.hypot((np.asarray(la2) - la) * 110.574, (np.asarray(lo2) - lo) * 111.32 * np.cos(np.radians(la)))

def cap(la, lo, la2, lo2):
    """Direction (0-360) du premier point vers le second."""
    return np.degrees(np.arctan2((np.asarray(lo2) - lo) * np.cos(np.radians(la)), np.asarray(la2) - la)) % 360

def ecart(a, b):
    return np.abs((np.asarray(a, float) - b + 180) % 360 - 180)

BOUEES = {  # docs/BOUEES_CANDHIS.md : latitude, longitude, fond
 "02922": (48.7283, -4.0717, 30), "02911": (48.2903, -4.9683, 60), "05602": (47.2850, -3.2850, 45), "04403": (47.2398, -2.7805, 30),
 "08505": (46.9238, -2.4679, 18), "08504": (46.8332, -2.2950, 9), "01705": (45.6100, -1.0317, 14), "03302": (44.6525, -1.4467, 54),
 "06403": (43.4083, -1.6817, 20), "08002": (50.2500, 1.3353, 15), "05008": (49.6941, -1.6214, 25), "07609": (49.4750, 0.0842, 8),
 "03001": (43.4110, 4.1625, 32), "03404": (43.3713, 3.7771, 30), "01305": (43.2083, 5.2300, 70), "01102": (43.0097, 3.0861, 13),
 "08302": (42.9667, 6.2048, 98), "01101": (42.9167, 3.1250, 40), "06601": (42.4895, 3.1677, 50), "02B05": (42.2617, 9.6433, 120), "02A01": (41.3226, 8.8775, 150)}
