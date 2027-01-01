# Houle et vent aux trois spots des favoris de la maquette, ajoutés à data.json (à lancer après data.py).
import json, subprocess

# nom, latitude, longitude d'un point en mer juste devant le spot
SPOTS = [("Montalivet", 45.38, -1.25), ("Hourtin", 45.185, -1.27), ("Hossegor", 43.665, -1.52)]
la = ",".join(str(s[1]) for s in SPOTS); lo = ",".join(str(s[2]) for s in SPOTS)

def get(u):
    return json.loads(subprocess.run(["curl", "-s", "--compressed", "-f", "-m", "90", u], capture_output=True, check=True).stdout)

fin = "&forecast_days=7&timezone=Europe%2FParis"
m = get("https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=swell_wave_height,swell_wave_direction,swell_wave_period&cell_selection=sea%s" % (la, lo, fin))
w = get("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m,wind_gusts_10m%s" % (la, lo, fin))
D = json.load(open("data.json"))
D.pop("spot", None)
D["spots"] = [{"nom": s[0], "lat": s[1], "lon": s[2],
               "h": m[i]["hourly"]["swell_wave_height"], "d": m[i]["hourly"]["swell_wave_direction"], "p": m[i]["hourly"]["swell_wave_period"],
               "v": w[i]["hourly"]["wind_speed_10m"], "vd": w[i]["hourly"]["wind_direction_10m"], "r": w[i]["hourly"]["wind_gusts_10m"]}
              for i, s in enumerate(SPOTS)]
assert D["start"] == m[0]["hourly"]["time"][0] == w[0]["hourly"]["time"][0]
json.dump(D, open("data.json", "w"), separators=(",", ":"))
for s in D["spots"]:
    print(s["nom"], "houle", s["h"][0:72:9], s["p"][0:72:18], s["d"][0:72:18], "vent", s["v"][0:72:18])
