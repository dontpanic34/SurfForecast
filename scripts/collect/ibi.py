"""Prévisions de vagues du modèle IBI de Copernicus Marine (IBI_ANALYSISFORECAST_WAV_005_005, grille de 1/36°, environ 3 km,
# Relance : 3 décembre 2026 (identifiants corrigés).
une valeur par heure, 10 jours de prévision, deux ans d'historique) pour quelques points de la côte.

Usage : python3 ibi.py <dossier de sortie> <date début AAAA-MM-JJ> <date fin AAAA-MM-JJ>
Identifiants : secrets GitHub COPERNICUSMARINE_USERNAME et COPERNICUSMARINE_PASSWORD (jamais dans le dépôt).
Écrit <dossier>/ibi/<début>_<fin>.json.gz et <dossier>/ibi/journal.txt (ce qui s'est passé, erreurs comprises).
"""
import gzip, json, math, os, sys, traceback

PRODUCT = "IBI_ANALYSISFORECAST_WAV_005_005"
DATASETS = ["cmems_mod_ibi_wav_anfc_0.027deg_PT1H-i"]
VARIABLES = ["VHM0", "VTPK", "VTM10", "VMDR", "VHM0_SW1", "VTM01_SW1", "VMDR_SW1", "VHM0_WW"]
# Points : quelques plages, et toutes les bouées de spots.json (pour juger le modèle contre la mesure). On prend la case de mer la plus proche.
POINTS = {
    "Capbreton La Piste": (43.6410, -1.4469),
    "Capbreton Santocha": (43.6477, -1.4456),
    "Hossegor La Gravière": (43.6717, -1.4414),
    "Hossegor La Centrale": (43.6622, -1.4442),
    "Seignosse Les Bourdaines": (43.6997, -1.4390),
}
_CFG = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "spots.json"), encoding="utf-8"))
POINTS.update({"bouee " + c: (b["lat"], b["lon"]) for c, b in _CFG["buoys"].items()})

out_dir = os.path.join(sys.argv[1], "ibi")
start, end = sys.argv[2], sys.argv[3]
os.makedirs(out_dir, exist_ok=True)
log = []
def say(*a):
    line = " ".join(str(x) for x in a)
    print(line); log.append(line)

try:
    import copernicusmarine, numpy as np
    user, pwd = os.environ.get("COPERNICUSMARINE_USERNAME", ""), os.environ.get("COPERNICUSMARINE_PASSWORD", "")
    say("identifiants présents :", bool(user), bool(pwd))
    result = {"source": "Copernicus Marine, " + PRODUCT + " (" + DATASETS[0] + ")", "start": start, "end": end, "points": {}}
    # La grille est ouverte une fois ; seules les cases autour de chaque point sont lues.
    grille = copernicusmarine.open_dataset(dataset_id=DATASETS[0], username=user, password=pwd, variables=VARIABLES,
                                           start_datetime=start + "T00:00:00", end_datetime=end + "T23:00:00")
    for name, (lat, lon) in POINTS.items():
        try:
            ds = grille.sel(latitude=slice(lat - .08, lat + .08), longitude=slice(lon - .08, lon + .08)).load()
            lats, lons = ds["latitude"].values, ds["longitude"].values
            vh = ds["VHM0"].isel(time=0).values
            mer = [(math.hypot((la - lat) * 111.32, (lo - lon) * 111.32 * math.cos(math.radians(lat))), i, j)
                   for i, la in enumerate(lats) for j, lo in enumerate(lons) if not np.isnan(vh[i, j])]
            d, i, j = min(mer)
        except Exception as e:  # hors de la zone du modèle (Méditerranée), ou aucune case de mer
            say(name, ": pas de donnée", repr(e)[:200])
            continue
        cell = ds.isel(latitude=i, longitude=j)
        hours = []
        for k, t in enumerate(cell["time"].values):
            row = {"time": str(t)[:16] + "Z"}
            for v in VARIABLES:
                if v in cell:
                    x = float(cell[v].values[k])
                    row[v] = None if math.isnan(x) else round(x, 2)
            hours.append(row)
        result["points"][name] = {"cell_lat": float(lats[i]), "cell_lon": float(lons[j]), "distance_km": round(d, 2), "hours": hours}
        say(name, ": case", round(float(lats[i]), 4), round(float(lons[j]), 4), "à", round(d, 2), "km")
    if not result["points"]:
        raise SystemExit("aucun point relevé")
    with gzip.open(os.path.join(out_dir, start + "_" + end + ".json.gz"), "wt", encoding="utf-8") as f:
        json.dump(result, f, separators=(",", ":"))
    say("ok")
except SystemExit as e:
    say("arrêt :", e)
except Exception:
    say(traceback.format_exc()[-1500:])
finally:
    open(os.path.join(out_dir, "journal.txt"), "w").write("\n".join(log) + "\n")
