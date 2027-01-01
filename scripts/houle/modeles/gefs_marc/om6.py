import sys,json; sys.path.insert(0,'/home/user/SurfForecast/scripts/notes'); import sources as S,urllib.parse
b=json.load(open('/home/user/SurfForecast/scripts/collect/spots.json'))['buoys']; o={}
for a,z in (("2026-10-13","2026-11-20"),("2026-11-21","2026-12-31")):
    V=["wave_height_previous_day6","wave_period_previous_day6"]
    q=dict(latitude=",".join(str(x['lat']) for x in b.values()),longitude=",".join(str(x['lon']) for x in b.values()),hourly=",".join(V),models="meteofrance_wave",start_date=a,end_date=z,timezone="GMT")
    for c,r in zip(b,S.open_meteo("https://marine-api.open-meteo.com/v1/marine?"+urllib.parse.urlencode(q,safe=","),60)):
        for v in V: o.setdefault(c,{}).setdefault(v,{}).update({t[:13]:x for t,x in zip(r['hourly']['time'],r['hourly'][v]) if x is not None and int(t[11:13])%3==0})
json.dump(o,open('arch/om6.json','w'))
