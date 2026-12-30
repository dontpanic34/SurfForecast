import numpy as np
from PIL import Image,ImageOps,ImageDraw,ImageFont
import ciels as K
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
N=[Image.open(f'nuages/b{i}.png') for i in range(12)]
def ciel(g,quoi):
    c=K.grad(K.JOUR).crop((0,14,1248,250)).resize((1600,180),3).convert('RGBA');L=[]
    for typ,n,(a,b) in quoi:
        for _ in range(n):
            for essai in range(60):
                im=N[g.choice(typ)];r=g.uniform(a,b)*2;im=im.resize((round(im.width*r),round(im.height*r)),3)
                y=int(g.uniform(4,max(6,150-im.height)));x=int(g.uniform(-im.width*.3,1600-im.width*.7))
                if all(x+im.width<p or x>p+q for p,q in L) or essai==59:break
            L.append((x,im.width));im=ImageOps.mirror(im) if g.random()<.5 else im;t=Image.new('RGBA',c.size,(0,0,0,0));t.paste(im,(x,y));c=Image.alpha_composite(c,t)
    return c.convert('RGB').resize((800,90),3)
CU,BA,VO,GR=[0,3,6,9],[1,4,7],[2,5,8],[10,11]
E=[('sansvent-10','Peu nuageux',1,[(CU,2,(.42,.55)),(GR,1,(.45,.6))]),('offleger-15','Peu nuageux, une autre heure',4,[(CU,1,(.5,.6)),(BA,2,(.45,.7))]),('offfort-25','Nuages étirés, offshore fort',7,[(BA,4,(.45,.8))]),('on-20','Assez nuageux, onshore',12,[(CU,4,(.45,.62)),(GR,2,(.5,.65))])]
o=Image.new('RGB',(1612,1080),(14,20,28));d=ImageDraw.Draw(o)
for i,(s,n,gr,q) in enumerate(E):
    im=Image.open(f'serie/{s}.webp').convert('RGBA');p=Image.new('RGB',(800,500));p.paste(ciel(np.random.default_rng(gr),q),(0,0));p.paste(im,(0,0),im);x,y=i%2*812,i//2*540;d.text((x+10,y+5),n,font=F,fill='white');o.paste(p,(x,y+40))
o.save('essai-nuages.png')
