#!/usr/bin/env python3
"""Relève le vent annoncé par chaque modèle à l'emplacement des stations Météo-France (8 jours), avec l'heure de lecture.

Écrit <data>/vent/AAAA-MM-JJ/HHZ.json.gz. Une seule demande à Open-Meteo pour toutes les stations (environ 35 appels comptés).
Usage : vent_stations.py <dossier data>
"""
import datetime as dt, gzip, json, os, sys, urllib.parse
import sources as S

HERE = os.path.dirname(os.path.abspath(__file__))
VARS = ["wind_speed_10m", "wind_gusts_10m", "wind_direction_10m"]


def main():
    lieux = json.load(open(os.path.join(HERE, "lieux.json"), encoding="utf-8"))["stations"]
    modeles = json.load(open(os.path.join(HERE, "..", "collect", "spots.json"), encoding="utf-8"))["wx_models"]
    codes, now = list(lieux), dt.datetime.now(dt.timezone.utc)
    q = {"latitude": ",".join(str(lieux[c]["lat"]) for c in codes), "longitude": ",".join(str(lieux[c]["lon"]) for c in codes),
         "hourly": ",".join(VARS), "models": ",".join(modeles.values()), "forecast_days": 8, "timezone": "GMT"}
    R = S.open_meteo("https://api.open-meteo.com/v1/forecast?" + urllib.parse.urlencode(q, safe=","), S.poids(len(codes), len(VARS) * len(modeles), 8))
    doc = {"run_utc": now.strftime("%Y-%m-%dT%H:%MZ"), "source": "Open-Meteo (CC BY 4.0)", "station_models": {}}
    for code, r in zip(codes, R):
        h = r["hourly"]
        garde = [i for i, t in enumerate(h["time"]) if int(t[11:13]) % S.PAS == 0]
        vent = {}
        for nom, api in modeles.items():
            V = {v: [h[k][i] for i in garde] for v in VARS for k in (f"{v}_{api}", v) if k in h and (k != v or len(modeles) == 1)}
            V = {v: s for v, s in V.items() if any(x is not None for x in s)}
            if V:
                vent[nom] = V
        doc["station_models"][code] = {"time": [h["time"][i] for i in garde], "wind": vent}
    f = os.path.join(sys.argv[1], "vent", now.strftime("%Y-%m-%d"), now.strftime("%H") + "Z.json.gz")
    os.makedirs(os.path.dirname(f), exist_ok=True)
    with gzip.open(f, "wt", encoding="utf-8") as g:
        json.dump(doc, g, separators=(",", ":"))
    print(f, os.path.getsize(f), "octets", len(codes), "stations")


if __name__ == "__main__":
    main()
