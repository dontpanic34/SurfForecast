# Orientation de Capbreton (31 décembre). tl.json : WFS IGN BDTOPO_V3:limite_terre_mer, BBOX=-1.49,43.61,-1.41,43.68,CRS:84
import json,math
G=json.load(open('tl.json'))['features']
pts=[]
for f in G:
    g=f['geometry'];ls=g['coordinates'] if g['type']=='MultiLineString' else [g['coordinates']]
    for l in ls:
        for a,b in zip(l,l[1:]):
            n=max(1,int(math.hypot((b[0]-a[0])*80600,(b[1]-a[1])*111200)/10))
            pts+=[(a[0]+(b[0]-a[0])*i/n,a[1]+(b[1]-a[1])*i/n) for i in range(n)]
print(len(G),len(pts))
def ori(lat,lon,L):
    k=111200*math.cos(math.radians(lat))
    P=[((x-lon)*k,(y-lat)*111200) for x,y in pts]
    P=[p for p in P if math.hypot(*p)<=L/2]
    n=len(P);mx=sum(p[0] for p in P)/n;my=sum(p[1] for p in P)/n
    sxx=sum((p[0]-mx)**2 for p in P);syy=sum((p[1]-my)**2 for p in P);sxy=sum((p[0]-mx)*(p[1]-my) for p in P)
    th=.5*math.atan2(2*sxy,sxx-syy)          # axe de la côte (depuis l'est)
    az=(90-math.degrees(th))%180             # cap de la côte
    sea=(az+270)%360
    if not 180<sea<360: sea=(sea+180)%360
    return round(sea),n,round(math.sqrt(max(0,(sxx+syy)/2-math.hypot((sxx-syy)/2,sxy))/n))
for nom,lat,lon in [("Capbreton (appli)",43.6420,-1.4450),("La Piste",43.6410,-1.4469),("Santocha",43.6477,-1.4456),("Océanides",43.6368,-1.4490)]:
    print(nom,[(L,ori(lat,lon,L)) for L in (600,1200,2500,4000)])
