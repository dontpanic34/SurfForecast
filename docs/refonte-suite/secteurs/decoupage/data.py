import json,re,subprocess
# Lancer depuis ce dossier : python3 data.py puis mkdir tiles && node img.js
R='../../../../'
db=open(R+'shared/src/commonMain/kotlin/com/surfcast/surfforecast/SurfSpotsData.kt').read()
app={}
for sub in ['Gironde','Landes','Pays Basque']:
    blk=db.split('SurfSubRegionItem("%s"'%sub)[1].split('SurfSubRegionItem(')[0]
    for n,a,o in re.findall(r'SurfSpotItem\("([^"]+)", *([\d.]+), *(-[\d.]+)',blk): app[n]=(float(a),float(o))
L={s['nom']:s for s in json.load(open(R+'docs/spots-liste.json'))['spots']}
def pos(n):
    if n in app: return app[n]
    s=L[n];return (s['lat'],s['lon']) if s['lat'] else None
REG={'Gironde':[('Nord Médoc',7,['Le Verdon','La Chambrette','Soulac',"L'Amélie",'Le Gurp','Montalivet','Le Pin Sec']),
('Hourtin · Carcans',3,['Hourtin','Carcans']),('Lacanau',4,['Lacanau','Super Sud (Lacanau)']),
('Le Porge · Cap Ferret',7,['Le Porge','La Jenny','Le Grand Crohot','Le Truc Vert','Le Cap Ferret','Cap Ferret - le chenal']),('La Salie',3,['La Salie'])],
'Landes':[('Biscarrosse · Mimizan',6,['Biscarrosse Plage Nord','Biscarrosse','Biscarrosse Plage Sud','Le Vivier','Mimizan','Lespecier']),
('Contis · Saint-Girons',4,['Contis',"Cap de l'Homy",'Vielle-Saint-Girons','Arnaoutchot (Arna)','La Lette Blanche']),
('Moliets · Vieux-Boucau',5,['Moliets','Messanges','Vieux-Boucau','Soustons Plage']),
('Seignosse',5,['Les Casernes','Le Penon','Les Bourdaines','Seignosse','Les Estagnots']),
('Hossegor · Capbreton',10,['Les Culs Nus','La Nord','La Gravière','Hossegor','La Centrale','La Sud','Notre Dame',"L'Estacade",'Le Prévent','Santocha','Capbreton','La Piste','Les Océanides','La Pointe']),
('Labenne · Ondres',2,['Labenne','Ondres Plage'])],
'Pays basque':[('Anglet',12,['La Barre','Les Cavaliers','Le VVF (Anglet)','Marinella',"Les Sables d'Or",'Anglet','Le Club']),
('Biarritz',5,['La Grande Plage','Biarritz','La Côte des Basques']),('Bidart',4,['Erretegia','Bidart']),
('Guéthary',3,['Parlementia','Guéthary']),('Saint-Jean-de-Luz',4,['Lafitenia','Erromardie','Saint-Jean-de-Luz']),('Hendaye',2,['Hendaye'])]}
allp=[(s,n,*pos(n)) for v in REG.values() for s,_,l in v for n in l if pos(n)]
u="https://marine-api.open-meteo.com/v1/marine?latitude="+",".join(str(x[2]) for x in allp)+"&longitude="+",".join(str(x[3]) for x in allp)+"&hourly=wave_height,swell_wave_period&models=meteofrance_wave&forecast_days=7&timezone=UTC"
subprocess.run(['curl','-sS','-f','-m','60','-o','m.json',u],check=True)
M={x[1]:m['hourly'] for x,m in zip(allp,json.load(open('m.json')))}
def d(a,b,k): return max([abs(x-y) for x,y in zip(M[a][k],M[b][k]) if x is not None and y is not None] or [0])
out={}
for r,v in REG.items():
    out[r]=[]
    for s,c,l in v:
        g=[]
        for n in l:
            if n not in M: continue
            for q in g:
                if all(d(n,j,'wave_height')<=.1 and d(n,j,'swell_wave_period')<=.5 for j in q): q.append(n);break
            else:g.append([n])
        out[r].append(dict(n=s,c=c,g=g,x=[n for n in l if n not in M],pts=[pos(n) for n in l if pos(n)]))
        print(s,'maquette',c,'dépôt',len(l),'->',len(g),g,'sans position',out[r][-1]['x'])
json.dump(out,open('out.json','w'),ensure_ascii=False)
