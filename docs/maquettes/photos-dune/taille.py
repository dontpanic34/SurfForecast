# Change la taille des vagues d'une photo : chaque vague est étirée ou tassée en hauteur, son pied reste en place, l'eau plate autour compense.
import numpy as np,sys
from PIL import Image
def refait(src,bandes,f,sortie,H0=222,H1=612):
    a=np.array(Image.open(src).convert('RGB'),float);h,w,_=a.shape
    # points de repère : ligne d'arrivée -> ligne de départ
    d=[(0,0),(H0,H0)]
    for haut,pied,k,*dep in bandes:
        q=pied+(dep[0] if dep else 0);g=1+(f-1)*k;d+=[(q-(pied-haut)*g,haut),(q,pied)]
    d+=[(H1,H1),(h-1,h-1)];x=[p[0] for p in d];assert all(b>a_+1 for a_,b in zip(x,x[1:])),x
    y=np.interp(np.arange(h),x,[p[1] for p in d])
    # adoucit les raccords, sans toucher l'horizon ni la plage
    n=np.arange(h);m=np.convolve(np.pad(y,4,'edge'),np.ones(9)/9,'valid');y=np.where((n>H0+6)&(n<H1-6),m,y)
    i=np.floor(y).astype(int).clip(0,h-2);t=(y-i)[:,None,None];r=a[i]*(1-t)+a[i+1]*t
    Image.fromarray(r.round().clip(0,255).astype('uint8')).save(sortie)
B={'2m-glassy.webp':[(276,294,1),(307,346,1),(384,446,1),(520,590,.8)],'2m-offshore-fort.webp':[(262,300,.5),(311,352,1),(386,455,1),(500,560,.7)]}
for s,n in(('2m-glassy.webp','g'),('2m-offshore-fort.webp','o')):
    for f,e in((.45,'1'),(.7,'15')): refait(s,B[s],f,f'{n}{e}.png')
# Grosses vagues : les pieds s'écartent pour laisser monter les crêtes.
G={'2m-glassy.webp':[(276,294,.9,-6),(307,346,.9,6),(384,446,1,16),(520,590,.3,6)],'2m-offshore-fort.webp':[(262,300,.4,-10),(311,352,.8,4),(386,455,1,18),(500,560,.4,12)]}
for s,n in(('2m-glassy.webp','g'),('2m-offshore-fort.webp','o')): refait(s,G[s],1.5,n+'35.png')
