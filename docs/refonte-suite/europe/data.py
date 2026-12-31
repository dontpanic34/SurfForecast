import json,urllib.request,re,time
def get(url):
    import subprocess
    for k in range(6):
        p=subprocess.run(["curl","-s","-f","-m","90",url],capture_output=True)
        if p.returncode==0:
            r=json.loads(p.stdout); return r if isinstance(r,list) else [r]
        time.sleep(15+10*k)
    raise SystemExit("echec curl %d"%p.returncode)

common='&forecast_days=7&timezone=Europe%2FParis&cell_selection=sea'
lons=list(range(-30,9,2)); lats=list(range(24,61,2))
pts=[(a,o) for a in lats for o in lons]
G=[]
for i in range(0,len(pts),100):
    c=pts[i:i+100]
    u='https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=swell_wave_height,swell_wave_direction,swell_wave_period'%(','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c))
    # une cellule de mer trop loin du point demandé = point à terre
    for p,d in zip(c,get(u+common)):
        h=d['hourly']; far=abs(d['latitude']-p[0])>1 or abs(d['longitude']-p[1])>1
        G.append(None if far or h['swell_wave_height'][0] is None else [[None if v is None else round(v*10) for v in h['swell_wave_height']],[None if v is None else round(v) for v in h['swell_wave_direction']],[None if v is None else round(v) for v in h['swell_wave_period']]])
    time.sleep(2)
# vent sur la mer, même grille
WG=[]
for i in range(0,len(pts),100):
    c=pts[i:i+100]
    u='https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m&forecast_days=7&timezone=Europe%%2FParis'%(','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c))
    for d in get(u):
        h=d['hourly']; WG.append([[None if v is None else round(v) for v in h[k]] for k in ('wind_speed_10m','wind_direction_10m')])
    time.sleep(2)
names=re.findall(r'\["([^"]+)",(-?[\d.]+),(-?[\d.]+),\d+,[12],"',open('proto.html').read())
la=','.join(n[1] for n in names); lo=','.join(n[2] for n in names)
m=get('https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=wave_height%s'%(la,lo,common))
w=get('https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m&forecast_days=7&timezone=Europe%%2FParis'%(la,lo))
S={n[0]:[m[i]['hourly']['wave_height'],w[i]['hourly']['wind_speed_10m'],w[i]['hourly']['wind_direction_10m']] for i,n in enumerate(names)}
json.dump({'lons':lons,'lats':lats,'g':G,'wg':WG,'s':S,'start':m[0]['hourly']['time'][0]},open('data.json','w'),separators=(',',':'))
print(len(G),sum(x is not None for x in G),len(S),m[0]['hourly']['time'][0],[k for k,v in S.items() if v[0][12] is None])
print('max houle ven 10h',max(x[0][34] for x in G if x and x[0][34] is not None)/10, {k:(S[k][0][34],S[k][1][34],S[k][2][34]) for k in ['Montalivet','Capbreton','Peniche','La Torche']})
