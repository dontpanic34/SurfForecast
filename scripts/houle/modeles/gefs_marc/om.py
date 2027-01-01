import sys,json; sys.path.insert(0,'/home/user/SurfForecast/scripts/notes'); import sources as S
b=json.load(open('/home/user/SurfForecast/scripts/collect/spots.json'))['buoys']
import urllib.request,urllib.parse
out={}
for n,m in {"MF-WAM":"meteofrance_wave","ECMWF":"ecmwf_wam","GFS":"ncep_gfswave016","DWD-EWAM":"dwd_ewam","DWD-GWAM":"dwd_gwam"}.items():
    out[n]={}
    for a,z in (("2026-10-13","2026-11-20"),("2026-11-21","2026-12-31")):
        V=[v+(f"_previous_day{k}" if k else "") for v in("wave_height","wave_period") for k in range(6)]
        q=dict(latitude=",".join(str(x['lat']) for x in b.values()),longitude=",".join(str(x['lon']) for x in b.values()),hourly=",".join(V),models=m,start_date=a,end_date=z,timezone="GMT")
        R=S.open_meteo("https://marine-api.open-meteo.com/v1/marine?"+urllib.parse.urlencode(q,safe=","),S.poids(len(b),12,41))
        for c,r in zip(b,R):
            h=r['hourly']
            for v in V:
                out[n].setdefault(c,{}).setdefault(v,{}).update({t[:13]:x for t,x in zip(h['time'],h[v]) if x is not None and int(t[11:13])%3==0})
    print(n,S.POIDS['total'],{v:len(out[n]['03302'][v]) for v in V},flush=True)
json.dump(out,open('arch/om.json','w'))
