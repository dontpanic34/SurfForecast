# Ajoute à data.json le vent sur la mer ("wg") pour la semaine déjà figée, sans retélécharger le reste.
import json,subprocess,time,datetime
D=json.load(open('data.json'))
d0=datetime.datetime.fromisoformat(D['start']).date(); d1=d0+datetime.timedelta(6)
pts=[(a,o) for a in D['lats'] for o in D['lons']]
W=[]
for i in range(0,len(pts),100):
    c=pts[i:i+100]
    u='https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m&start_date=%s&end_date=%s&timezone=Europe%%2FParis'%(','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c),d0,d1)
    for k in range(6):
        p=subprocess.run(['curl','-s','-f','-m','90',u],capture_output=True)
        if p.returncode==0: break
        time.sleep(20+10*k)
    else: raise SystemExit('echec %d'%p.returncode)
    for r in json.loads(p.stdout):
        h=r['hourly']; W.append([[None if v is None else round(v) for v in h['wind_speed_10m']],[None if v is None else round(v) for v in h['wind_direction_10m']]])
    time.sleep(3)
D['wg']=W
json.dump(D,open('data.json','w'),separators=(',',':'))
print(D['start'],len(W),len(W[0][0]),sum(v is None for w in W for v in w[0]))
