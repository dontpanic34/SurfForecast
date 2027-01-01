# Ajoute le vent sur la mer à data.json ("wg", toutes les heures) et à atl.json ("w", toutes les 3 h)
# pour la semaine déjà figée, sans retélécharger la houle. À lancer après data.py et atl.py.
import json,subprocess,time,datetime
D=json.load(open('data.json'))
d0=datetime.datetime.fromisoformat(D['start']).date(); d1=d0+datetime.timedelta(6)
def vent(lats,lons):
    pts=[(a,o) for a in lats for o in lons]; W=[]
    for i in range(0,len(pts),100):
        c=pts[i:i+100]
        u='https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&hourly=wind_speed_10m,wind_direction_10m&start_date=%s&end_date=%s&timezone=Europe%%2FParis'%(','.join(str(p[0]) for p in c),','.join(str(p[1]) for p in c),d0,d1)
        for k in range(6):
            p=subprocess.run(['curl','-s','-m','90',u],capture_output=True)
            r=json.loads(p.stdout or b'{"reason":"pas de reponse"}')
            if isinstance(r,list): break
            print(r.get('reason'),flush=True); time.sleep(65)
        else: raise SystemExit('echec')
        for q in r:
            h=q['hourly']; W.append([[None if v is None else round(v) for v in h['wind_speed_10m']],[None if v is None else round(v) for v in h['wind_direction_10m']]])
        print(i+len(c),'/',len(pts),flush=True); time.sleep(12)
    return W
W=vent(D['lats'],D['lons'])
D['wg']=W
json.dump(D,open('data.json','w'),separators=(',',':'))
print(D['start'],len(W),len(W[0][0]),sum(v is None for w in W for v in w[0]))
A=json.load(open('atl.json'))
A['w']=[[w[0][::3],w[1][::3]] for w in vent(A['lats'],A['lons'])]
json.dump(A,open('atl.json','w'),separators=(',',':'))
print('atlantique',len(A['w']),len(A['w'][0][0]),sum(v is None for w in A['w'] for v in w[0]))
