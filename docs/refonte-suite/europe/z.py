import json,re,subprocess,time
D=json.load(open('data.json'))
P=open('proto.html').read()
names=re.findall(r'\["([^"]+)",(-?[\d.]+),(-?[\d.]+),\d+,[12],"',P)
u='https://marine-api.open-meteo.com/v1/marine?latitude=%s&longitude=%s&hourly=wave_height,wave_period&forecast_days=7&timezone=Europe%%2FParis&cell_selection=sea'%(','.join(n[1] for n in names),','.join(n[2] for n in names))
for k in range(6):
    p=subprocess.run(['curl','-s','-f','-m','90',u],capture_output=True)
    if p.returncode==0: break
    time.sleep(20)
m=json.loads(p.stdout)
REEF={'Peniche':1.16,'Ericeira':1.25,'Taghazout':1.25,'Capbreton':1.16,'Anglet':1.16}
cal=1.6/(0.39*9.81**.2*(14*1.3*1.3)**.4)
for i,n in enumerate(names):
    h,t=m[i]['hourly']['wave_height'],m[i]['hourly']['wave_period']
    D['s'][n[0]][0]=[None if a is None else round(0.39*9.81**.2*(max(b or 8,3)*a*a)**.4*cal*REEF.get(n[0],1),1) for a,b in zip(h,t)]
json.dump(D,open('data.json','w'),separators=(',',':'))
print({k:D['s'][k][0][34] for k in ['Montalivet','Capbreton','La Torche','Peniche','Le Porge']})
