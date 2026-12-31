# Houle de tout l'Atlantique (grille de 4°, toutes les 3 h) pour la semaine figée de data.json : écrit atl.json
import json,subprocess,time,datetime
start=json.load(open('data.json'))['start']
d0=datetime.datetime.fromisoformat(start).date(); d1=d0+datetime.timedelta(6)
lons=list(range(-88,17,4)); lats=list(range(-20,73,4))
pts=[(a,o) for a in lats for o in lons]
G=[]
for i in range(0,len(pts),100):
    c=pts[i:i+100]
    u='https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=swell_wave_height,swell_wave_direction,swell_wave_period&start_date=%s&end_date=%s&timezone=Europe%%2FParis&cell_selection=sea'%(','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c),d0,d1)
    for k in range(4):
        p=subprocess.run(['curl','-s','-m','90',u],capture_output=True)
        r=json.loads(p.stdout or b'{"error":true,"reason":"pas de reponse"}')
        if isinstance(r,list): break
        print(r.get('reason')); time.sleep(65)
    else: raise SystemExit('echec')
    for q,d in zip(c,r):
        h=d['hourly']; far=abs(d['latitude']-q[0])>2 or abs(d['longitude']-q[1])>2
        H=h['swell_wave_height'][::3]
        G.append(None if far or all(v is None for v in H) else [[None if v is None else round(v*10) for v in H],[None if v is None else round(v) for v in h['swell_wave_direction'][::3]],[None if v is None else round(v) for v in h['swell_wave_period'][::3]]])
    print(i+len(c),'/',len(pts),flush=True); time.sleep(12)
json.dump({'lons':lons,'lats':lats,'pas':4,'g':G},open('atl.json','w'),separators=(',',':'))
print(sum(x is not None for x in G),'points de mer')
