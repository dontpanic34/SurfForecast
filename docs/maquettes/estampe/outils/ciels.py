# Les ciels, dessines par le code dans le style de l'estampe : degrades, nuages en aplats au trait, lune, pluie en traits fins (facon Hiroshige).
import numpy as np
from PIL import Image,ImageDraw,ImageFilter
W,H=1248,832;B=Image.open('base.jpg').convert('RGB');a=np.array(B,float)
fl=np.array(B.filter(ImageFilter.GaussianBlur(16)),float);G=(a-fl)[4:172];G=np.concatenate([G,G[::-1],G[20:],G])[:420]
def grad(L,h=420):
    y=np.arange(h);r=np.stack([np.interp(y,[l[0] for l in L],[l[1][c] for l in L]) for c in range(3)],1)[:,None,:]+G[:h]*1.1
    return Image.fromarray(np.broadcast_to(r,(h,W,3)).round().clip(0,255).astype('uint8'))
JOUR=[(0,(118,160,190)),(110,(196,212,205)),(170,(246,232,208)),(420,(246,232,208))]
def nuages(im,L,clair,ombre,trait):
    k=3;c=Image.new('RGBA',(W*k,420*k),(0,0,0,0))
    for x,y,s,sh in L:
        m=Image.new('L',(W*k,420*k),0);d=ImageDraw.Draw(m);rng=np.random.default_rng(sh)
        n=int(5+s*2);larg=95*s
        for i in range(n):
            u=(i+.5)/n*2-1;r=(17+13*(1-u*u)+rng.uniform(-3,3))*s**.6;cx,cy=x+u*larg,y-(1-u*u)*13*s-r*.25;d.ellipse([(cx-r*1.5)*k,(cy-r)*k,(cx+r*1.5)*k,(cy+r)*k],fill=255)
        d.rounded_rectangle([(x-larg*1.25)*k,(y-4*s)*k,(x+larg*1.25)*k,(y+15*s**.5)*k],radius=int(9*k*s**.5),fill=255)
        mm=np.array(m)>0;yy=np.arange(420*k)[:,None]/k;t=np.clip((yy-(y-16*s))/(30*s),0,1)[...,None]
        col=np.array(clair)*(1-t)+np.array(ombre)*t;bord=mm&~(np.array(m.filter(ImageFilter.MinFilter(5)))>0)
        px=np.dstack([np.broadcast_to(col,mm.shape+(3,)),mm*255.]);px[bord]=trait+(255,);c.alpha_composite(Image.fromarray(px.astype('uint8'),'RGBA'))
    c=c.resize((W,420),3);im=im.convert('RGBA');im.alpha_composite(c);r=np.array(im.convert('RGB'),float);r+=G*.6;return Image.fromarray(r.round().clip(0,255).astype('uint8'))
P1=[(250,132,1.05,1),(905,104,1.3,2),(610,178,.6,3)]
P2=[(120,86,1.5,4),(520,66,1.7,5),(960,84,1.8,6),(330,146,1.35,7),(760,140,1.5,8),(1160,152,1.3,9),(60,186,1.1,10),(560,192,1.1,11),(980,194,1.05,12)]
def nuit():
    im=grad([(0,(20,32,66)),(150,(44,66,108)),(230,(96,118,146)),(420,(96,118,146))]);d=ImageDraw.Draw(im);rng=np.random.default_rng(5)
    for _ in range(46):
        x,y,r=rng.uniform(10,W-10),rng.uniform(46,190),rng.choice([1,1,1.6]);d.ellipse([x-r,y-r,x+r,y+r],fill=(236,228,204))
    m=Image.new('L',(W*2,840),0);ImageDraw.Draw(m).ellipse([1830,130,1930,296],fill=255);im.paste((246,236,206),(0,0),m.resize((W,420),3));return im
def soir():
    im=grad([(0,(108,118,158)),(90,(206,150,150)),(165,(240,170,112)),(226,(250,206,130)),(420,(250,206,130))])
    m=Image.new('L',(W*2,840),0);ImageDraw.Draw(m).ellipse([740,250,860,449],fill=255);im.paste((226,84,52),(0,0),m.resize((W,420),3));return nuages(im,[(820,120,1.0,2),(1080,158,.6,3),(150,150,.7,1)],(244,190,160),(196,120,120),(110,64,86))
GRIS=[(0,(134,146,156)),(130,(176,184,186)),(226,(206,206,198)),(420,(206,206,198))]
C={'degage':grad(JOUR),'nuages':nuages(grad(JOUR),P1,(252,244,226),(206,216,218),(58,86,116)),
 'couvert':nuages(grad(GRIS),P2,(214,216,210),(164,174,180),(84,102,120)),
 'pluie':nuages(grad([(0,(84,98,114)),(130,(130,142,152)),(226,(168,174,174)),(420,(168,174,174))]),P2,(158,166,170),(104,118,132),(52,68,88)),'soir':soir(),'nuit':nuit()}
for k,im in C.items():im.crop((0,14,W,250)).resize((800,90),3).save(f'serie/ciel-{k}.webp',quality=84)
for k,g in {'jour':JOUR,'gris':GRIS,'sombre':[(0,(84,98,114)),(130,(130,142,152)),(226,(168,174,174)),(420,(168,174,174))],'orage':[(0,(52,62,80)),(130,(96,106,118)),(226,(150,152,146)),(420,(150,152,146))],'soir':[(0,(108,118,158)),(90,(206,150,150)),(165,(240,170,112)),(226,(250,206,130)),(420,(250,206,130))],'nuit':[(0,(20,32,66)),(150,(44,66,108)),(230,(96,118,146)),(420,(96,118,146))],'brume':[(0,(176,190,196)),(130,(214,216,210)),(226,(232,226,212)),(420,(232,226,212))]}.items():
    grad(g).crop((0,14,W,250)).resize((800,90),3).save(f'serie/fond-{k}.webp',quality=88)
# la pluie : traits fins, transparents, sur toute l'image (se repete en hauteur)
k=2;p=Image.new('RGBA',(800*k,500*k),(0,0,0,0));d=ImageDraw.Draw(p);rng=np.random.default_rng(8)
for _ in range(230):
    x,y,l=rng.uniform(-40,840),rng.uniform(0,500),rng.uniform(26,62)
    for o in(0,-500):d.line([(x*k,(y+o)*k),((x-l*.2)*k,(y+o+l)*k)],fill=(236,238,234,150) if rng.random()<.6 else (40,58,82,120),width=2)
p.resize((800,500),3).save('serie/pluie.webp',quality=80)
