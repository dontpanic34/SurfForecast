# Houle et vent aux trois spots des favoris de la maquette, ajoutés à data.json (à lancer après data.py).
import json, subprocess, math

# nom, latitude, longitude d'un point en mer juste devant le spot
SPOTS = [("Montalivet", 45.38, -1.25), ("Hourtin", 45.185, -1.27), ("La Gravière", 43.665, -1.52)]
la = ",".join(str(s[1]) for s in SPOTS); lo = ",".join(str(s[2]) for s in SPOTS)

def get(u):
    return json.loads(subprocess.run(["curl", "-s", "--compressed", "-f", "-m", "90", u], capture_output=True, check=True).stdout)

fin = "&forecast_days=7&timezone=Europe%2FParis"
m = get("https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=swell_wave_height,swell_wave_direction,swell_wave_period,wave_height,wave_period,wave_direction&cell_selection=sea%s" % (la, lo, fin))
try:
    w = get("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m,wind_gusts_10m%s" % (la, lo, fin))
except subprocess.CalledProcessError:  # quota du jour épuisé : vent du relevé précédent (même date)
    ancien = json.loads(subprocess.check_output(["git", "show", "0f6e450:docs/refonte-suite/vue-carte/data.json"]))
    assert ancien["start"] == m[0]["hourly"]["time"][0]
    w = [{"hourly": {"time": [ancien["start"]], "wind_speed_10m": x["v"], "wind_direction_10m": x["vd"], "wind_gusts_10m": x["r"]}} for x in ancien["spots"]]
D = json.load(open("data.json"))

# Taille au bord : même calcul que docs/TAILLE_AU_BORD.md (part WW3 du spot, puis Komar-Gaughan calé).
PARTS = json.load(open("../../../scripts/houle/taille_bord/parts.json", encoding="utf-8"))
G = 9.81

def ks(T, h=14.5):
    w2 = (2 * math.pi / T) ** 2; lo, hi = 1e-5, 5.0
    for _ in range(60):
        k = (lo + hi) / 2
        lo, hi = (k, hi) if G * k * math.tanh(k * h) < w2 else (lo, k)
    n = .5 * (1 + 2 * k * h / math.sinh(2 * k * h))
    return math.sqrt(G * T / (2 * math.pi) / (2 * n * math.sqrt(w2) / k))

def au_bord(nom, x):
    s = next(s for s in PARTS["spots"] if s["nom"] == nom)
    r = []
    for hs, T, ht, tm, dt in zip(x["swell_wave_height"], x["swell_wave_period"], x["wave_height"], x["wave_period"], x["wave_direction"]):
        a = math.radians(dt - s["face"]); c = s["c"]
        part = math.exp(c[0] + c[1] * (math.cos(a) - 1) + c[2] * math.sin(a) + c[3] * math.log(max(tm, 3) / 9) + c[4] * math.log(max(ht, .3) / 2))
        part = min(s["max"], max(s["min"], part))
        H0 = hs * part / ks(max(T, 3))
        r.append(round(PARTS["casse"] * .39 * G ** .2 * (max(T, 3) * H0 * H0) ** .4, 2))
    return r

D.pop("spot", None)
D["spots"] = [{"nom": s[0], "lat": s[1], "lon": s[2],
               "h": m[i]["hourly"]["swell_wave_height"], "d": m[i]["hourly"]["swell_wave_direction"], "p": m[i]["hourly"]["swell_wave_period"],
               "b": au_bord(s[0], m[i]["hourly"]),
               "v": w[i]["hourly"]["wind_speed_10m"], "vd": w[i]["hourly"]["wind_direction_10m"], "r": w[i]["hourly"]["wind_gusts_10m"]}
              for i, s in enumerate(SPOTS)]
assert D["start"] == m[0]["hourly"]["time"][0] == w[0]["hourly"]["time"][0]
json.dump(D, open("data.json", "w"), separators=(",", ":"))
for s in D["spots"]:
    print(s["nom"], "au bord", s["b"][0:72:9], "houle", s["h"][0:72:9], s["p"][0:72:18], s["d"][0:72:18], "vent", s["v"][0:72:18])
