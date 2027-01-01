# Télécharge la houle (Open-Meteo Marine, CC BY 4.0) sur les deux grilles de la maquette et écrit data.json.
# Grille "pres" : golfe de Gascogne, 0,5°. Grille "large" : Atlantique nord-est, 2°. 7 jours, une valeur toutes les 3 h.
import json, subprocess, time, gzip

GRILLES = {"pres": (-12, 1, 42, 50, 0.5), "large": (-36, 4, 30, 60, 2)}
SPOT = (45.38, -1.30)  # Montalivet, point en mer
VARS = "swell_wave_height,swell_wave_direction,swell_wave_period"
stats = {"points": 0, "requetes": 0, "octets": 0, "octets_gz": 0}

def get(pts, extra=""):
    u = ("https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=%s"
         "&forecast_days=7&timezone=Europe%%2FParis&cell_selection=sea%s") % (
        ",".join(str(p[0]) for p in pts), ",".join(str(p[1]) for p in pts), VARS, extra)
    for k in range(5):
        p = subprocess.run(["curl", "-s", "--compressed", "-m", "90", u], capture_output=True)
        r = json.loads(p.stdout or b'{"reason":"pas de reponse"}')
        if isinstance(r, list) or "hourly" in r:
            stats["requetes"] += 1; stats["points"] += len(pts)
            stats["octets"] += len(p.stdout); stats["octets_gz"] += len(gzip.compress(p.stdout))
            return r if isinstance(r, list) else [r]
        print(r.get("reason")); time.sleep(65)
    raise SystemExit("echec")

def serie(h, pas):
    return [[None if v is None else round(v * k) for v in h[n][::pas]]
            for n, k in zip(VARS.split(","), (10, 1, 1))]

out = {}
for nom, (o0, o1, a0, a1, d) in GRILLES.items():
    lons = [o0 + i * d for i in range(int((o1 - o0) / d) + 1)]
    lats = [a0 + i * d for i in range(int((a1 - a0) / d) + 1)]
    pts = [(a, o) for a in lats for o in lons]
    g = []
    for i in range(0, len(pts), 100):
        c = pts[i:i + 100]
        for p, r in zip(c, get(c)):
            h = r["hourly"]
            loin = abs(r["latitude"] - p[0]) > d / 2 or abs(r["longitude"] - p[1]) > d / 2
            g.append(None if loin or h["swell_wave_height"][0] is None else serie(h, 3))
        time.sleep(12)
    out[nom] = {"lons": lons, "lats": lats, "g": g}
    print(nom, len(pts), "points,", sum(x is not None for x in g), "en mer")

r = get([SPOT])[0]
out["spot"] = serie(r["hourly"], 1)
out["start"] = r["hourly"]["time"][0]
json.dump(out, open("data.json", "w"), separators=(",", ":"))

# poids du fichier compact qu'on servirait à l'appli : 3 octets par point de mer et par pas de temps
compact = bytearray()
for nom in GRILLES:
    for x in out[nom]["g"]:
        if x:
            for t in range(len(x[0])):
                h, dr, pe = (x[k][t] or 0 for k in range(3))
                compact += bytes((min(h, 255), round(dr / 2) % 180, min(pe, 255)))
stats["compact"] = len(compact); stats["compact_gz"] = len(gzip.compress(bytes(compact), 9))
stats["data_json"] = len(open("data.json", "rb").read())
print(stats, out["start"])
