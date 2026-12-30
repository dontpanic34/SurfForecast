# Autres tailles a partir de l'estampe a 1 m. Seule la bande entre l'horizon et la tete du surfeur change :
# la vague grandit en hauteur et en largeur autour de son centre, le decor reste au pixel pres.
import numpy as np
from PIL import Image,ImageDraw,ImageFont
a=np.array(Image.open('1m-sans-vent.webp').convert('RGB'),float);h,w,_=a.shape;print(w,h)
CX=655
def refait(pts,f):
    # pts : (ligne d'arrivee, ligne de depart), de l'horizon au bas de la bande
    d=[(0,0),(228,228)]+pts+[(540,540),(h-1,h-1)];X=[p[0] for p in d];assert all(q>p for p,q in zip(X,X[1:])),X
    n=np.arange(h);y=np.interp(n,X,[p[1] for p in d]);m=np.convolve(np.pad(y,3,'edge'),np.ones(7)/7,'valid');y=np.where((n>231)&(n<536),m,y)
    # agrandissement en largeur : plein sur la vague, nul a l'horizon et au bord
    haut,pied=pts[-2][0],pts[-1][0]
    kx=np.interp(n,[228,haut,pied,540],[1,f,f,1]);r=np.empty_like(a)
    x=np.arange(w)
    for j in range(h):
        i=int(min(y[j],h-2));t=y[j]-i;l=a[i]*(1-t)+a[i+1]*t
        if kx[j]!=1:
            s=CX+(x-CX)/kx[j];l=np.stack([np.interp(s,x,l[:,c]) for c in range(3)],1)
        r[j]=l
    return Image.fromarray(r.round().clip(0,255).astype('uint8'))
V={'0,5 m':([(300,272),(319,300),(346,316),(368,352),(408,385),(497,515)],1),
 '1,5 m':([(262,272),(284,300),(296,316),(326,356),(332,362),(519,515)],1.25),
 '2 m':([(250,272),(264,300),(270,316),(284,356),(287,362),(523,515)],1.5),
 '2,5 m':([(237,272),(243,300),(246,316),(252,356),(254,362),(527,515)],1.75)}
T=[]
for k in('0,5 m','1 m','1,5 m','2 m','2,5 m'):
    i=Image.open('1m-sans-vent.webp').convert('RGB') if k=='1 m' else refait(*V[k]);i.save('e'+k.replace(' ','').replace(',','')+'.png');T.append((k,i))
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',34)
c=Image.new('RGB',(w*2+12,(h+56)*3),(14,20,28));d=ImageDraw.Draw(c)
for n,(k,i) in enumerate(T):
    X,Y=n%2*(w+12),n//2*(h+56);d.text((X+14,Y+8),k+(' : ton image' if k=='1 m' else ''),font=F,fill='white');c.paste(i,(X,Y+56))
c.resize((c.width*2//3,c.height*2//3)).save('planche.png')
