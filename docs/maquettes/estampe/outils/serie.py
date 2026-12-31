# Toutes les tailles et tous les vents a la meme echelle, dans le meme decor.
# Echelle : 1 m = l'image validee par le proprietaire (face de 1,66 m d'apres le surfeur et l'horizon). Pied de vague fixe, crete calculee en perspective.
import numpy as np,sys,os
from PIL import Image,ImageDraw,ImageFilter,ImageFont
from tailles2 import prend,doux
from efface import efface
HZ,OEIL=227,4.42;W,H=1248,832
def lit(f):return np.array(Image.open(f).convert('RGB'),float)
CALME,MOUT=lit('decor-sans-vagues.png'),lit('decor-onshore-sans-vagues.png')
def miroir_vide():
    a=lit('miroir.jpg');g=CALME-np.array(Image.fromarray(CALME.astype('uint8')).filter(ImageFilter.GaussianBlur(14)),float);r=a.copy()
    k=np.ones(161)/161;f=lambda l:np.stack([np.convolve(np.pad(l[:,c],80,'edge'),k,'valid') for c in range(3)],1)
    h,b=f(a[312:330].mean(0)),f(a[398:414].mean(0))
    for y in range(326,560):t=min(1,(y-326)/80);r[y]=h*(1-t)+b*t+g[y]
    return r
MIROIR=miroir_vide()
PLEIN={'gros':((0,150,300,420,500,560,800,840,900,1050,1248),(326,304,284,274,268,278,278,272,290,302,322)),'groson':((0,180,330,420,460,540,700,850,880,960,1080,1248),(356,338,322,312,300,318,322,314,306,326,326,334)),
 'offfort':((0,110,300,420,480,545,740,790,830,960,1248),(436,440,410,396,394,408,406,392,392,400,408))}
# Horizon remonte de 227 a HB : il reste toujours de l'eau visible derriere la vague, on y lit le vent (miroir, rides, moutons).
HB=140
AVANT=True
def etend(a):
    r=a.copy();n=256-HB;t=np.roll(a[226:226+n,::-1],137,1);y=np.arange(HB,256);m=doux(y.astype(float),230,255)[:,None,None];r[HB:256]=t*(1-m)+a[HB:256]*m;return r
# hauteur dessinee (pixels) : de plus en plus serree, pour que la crete ne depasse jamais l'horizon
HAUT={.5:52,1:105,1.5:142,2:152,2.5:172,3:191,3.5:210}
# La signature de chaque vent, dessinee sur l'eau libre : traits plus grands vers le bord. dx, dy : sens du trait ; blanc : part de traits clairs ; mout : moutons.
STYLE={}   # plus aucun trait dessine par le code : l'eau vient de la planche eaux.jpg
# bande de la planche (haut), miroir, contraste, part de la bande gardee (petit = rides plus grosses)
EAUX={'travers':(36,0,1,1),'traversfort':(315,0,1,1),'offleger':(594,0,.85,1),'offfort':(594,1,1.3,1),'on':(873,0,.9,1),'onfort':(873,1,1.05,1)}
def mer(e,cle):   # e : decor plat 800x500 ; pose le plan d'eau genere entre l'horizon et l'ecume du bord
    if cle not in EAUX:return e
    y,mi,ct,pa=EAUX[cle];b=Image.open('eaux.jpg').convert('RGB').crop((39,y+3,825,y+239))
    if mi:b=b.transpose(Image.FLIP_LEFT_RIGHT)
    q=np.array(b.resize((800,262),3),float);a=np.array(e.convert('RGBA'),float);z=a[90:352,:,:3]
    fl=lambda v:np.stack([np.array(Image.fromarray(v[...,k].astype('uint8')).filter(ImageFilter.GaussianBlur(40)),float) for k in range(3)],2)
    lq=fl(q);q=(q-lq)*ct+lq*.55+fl(z)*.45                      # teinte accordee au reste du dessin
    m=np.clip((262-np.arange(262))/22,0,1)[:,None,None];a[90:352,:,:3]=z*(1-m)+q*m
    return Image.fromarray(a.clip(0,255).round().astype('uint8'),'RGBA')
def texture(eau,cle):
    if cle not in STYLE:return eau
    n,l,dy,bl,mt=STYLE[cle];k=2;c=Image.new('RGBA',(W*k,540*k),(0,0,0,0));d=ImageDraw.Draw(c);g=np.random.default_rng(len(cle)*7+n)
    for _ in range(n):
        t=g.random()**1.25;y=HB+7+t*350;u=.75+t*1.05;x=g.uniform(-30,W+30);q=l*u*g.uniform(.6,1.3);h=dy*u*g.uniform(.8,1.2)
        cl=g.random()<bl;d.line([(x*k,y*k),((x+q/2)*k,(y+h/2-(1.2*u if not dy else 0))*k),((x+q)*k,(y+h)*k)],fill=(232,232,218,190) if cl else (30,62,92,205),width=max(2,round(1.5*u*k*.8)),joint='curve')
    for _ in range(mt):
        t=g.random();y=HB+9+t*340;u=.4+t*1.2;x=g.uniform(0,W);q=g.uniform(13,30)*u;r=[]
        for i in range(9):a=i/8;r.append(((x-q+2*q*a)*k,(y-(1-(2*a-1)**2)*5.5*u*g.uniform(.55,1.2))*k))
        r+=[((x+q*1.25)*k,(y+1.5*u)*k),((x-q*1.25)*k,(y+1.5*u)*k)];d.line([((x-q*2.2)*k,(y+2.2*u)*k),((x+q*2.2)*k,(y+2.2*u)*k)],fill=(38,74,104,190),width=3);d.polygon(r,fill=(247,241,226,245))
    c=np.array(c.resize((W,540),3),float);al=c[...,3:]/255;r=eau.copy();r[:540]=r[:540]*(1-al)+c[...,:3]*al;return r
# image : pied, crete moyenne, ligne de crete (x,y) juste au-dessus de la vague, pied et haut de la 2e vague, eau sans vague
C1=[(0,436),(110,440),(300,408),(420,392),(470,376),(520,384),(545,400),(740,398),(772,374),(800,384),(960,396),(1248,404)]
S={'miroir':('miroir.jpg',514,441,[(0,482),(140,468),(300,448),(430,434),(478,424),(520,432),(560,438),(780,430),(820,416),(860,424),(1000,430),(1248,430)],392,338,MIROIR),
 'offleger':('base2.png',512,405,C1,362,300,CALME),
 'offfort':('off.jpg',512,405,[(0,436),(110,440),(300,400),(400,362),(470,360),(545,366),(700,372),(730,358),(800,372),(840,384),(960,396),(1248,404)],362,272,CALME),
 'travers':('travers2.jpg',500,412,[(0,464),(130,456),(300,434),(420,424),(500,404),(560,398),(640,404),(740,404),(780,386),(840,402),(1000,396),(1060,392),(1248,396)],384,312,CALME),
 'traversfort':('travers.jpg',502,430,[(0,450),(130,446),(300,424),(345,396),(420,412),(530,398),(600,420),(690,406),(800,404),(860,422),(1248,422)],382,332,MOUT),
 'on':('on.jpg',512,405,[(0,444),(180,422),(300,412),(440,374),(520,398),(740,394),(780,368),(820,384),(940,390),(1020,402),(1248,406)],368,300,MOUT),
 'onfort':('onfort.jpg',486,430,[(0,430),(40,430),(200,430),(340,410),(450,420),(640,424),(700,418),(810,418),(860,430),(940,424),(1100,426),(1248,440)],372,338,MOUT),
 'gros':('gros.jpg',432,275,[(0,318),(150,296),(300,270),(380,184),(520,190),(590,262),(690,262),(710,186),(840,214),(930,274),(1050,290),(1248,312)],None,None,CALME),
 'groson':('groson.jpg',416,316,[(0,346),(180,326),(330,310),(400,298),(460,276),(540,284),(700,312),(840,304),(880,290),(960,314),(1080,316),(1248,324)],None,None,MOUT)}
def refait(nom,m,voile=1,eau=None,teinte=None,cle='',serie=None):
    f0,P,cr,ligne,P2,h2,eau0=S[nom];eau=eau0 if eau is None else eau;a=lit(f0);f=HAUT[m]*(.92 if nom=='groson' else 1)/(P-cr);eau=texture(etend(eau),cle);z=(P2 and h2-16 or 256);zz=(1-doux(np.arange(H).astype(float),z-14,z))[:,None,None];zz[:HB]=0;a=a*(1-zz)+eau*zz
    Y,X=np.mgrid[0:H,0:W].astype(float);fl=1+(f-1)*(.75 if f>1 else 0)
    # fond : l'eau sans vague, et la deuxieme vague qui suit la meme taille
    q=doux(Y,*((h2-14,h2-4) if P2 and eau is eau0 else (HB,HB+2)))*(1-doux(Y,P-14,P+6));q=q[...,None]
    fond=a*(1-q)+eau*q
    if P2:
        g=min(f,1.45,(P2-HZ-3)/(P2-h2));y2=np.where(Y<P2+8,P2-(P2-Y)/g,Y);l2=prend(a,640+(X-640)/(1+(g-1)*(.75 if g>1 else 0)),y2)
        q2=(doux(y2,h2-6,h2+4)*(1-doux(y2,P2,P2+10)))[...,None];q2=q2*(Y>HB)[...,None];fond=fond*(1-q2)+l2*q2
    # grosses houles : les vagues suivantes de la serie, prises dans l'image du meme vent, entre l'horizon et la crete
    if serie:
        _,_,_,_,p2,q0,_=S[serie];src=lit(S[serie][0]);crete=P-HAUT[m]*(.92 if nom=='groson' else 1);place=crete-HB
        for pied,haut,dx,mir,lx in((HB+place*.44,place*.17,430,1,.62),(crete+place*.10,place*.42,-215,0,1.0)):
            g=haut/(p2-q0);yy=p2-(pied-Y)/g;xx=((W-1-X) if mir else X)+dx;xx=640+(xx-640)/lx;xx=np.abs((xx+(W-1))%(2*(W-1))-(W-1))
            l=prend(src,xx,yy);q4=(doux(yy,q0-5,q0+9)*(1-doux(yy,p2-2,p2+13)))[...,None]*(Y>HB+1)[...,None];fond=fond*(1-q4)+l*q4
    k=1+(fl-1)*(1-doux(Y,P,P+34));cx=655;x=cx+(X-cx)/k;y=np.where(Y<P,P-(P-Y)/f,Y);av=prend(a,x,y)
    xs,ys=zip(*ligne);c=np.interp(x,xs,ys);bord=doux(y,c-2,c+7)
    # au-dessus de la crete pleine, seuls embruns et gouttes comptent : clairs sur l'eau
    r=fond*(1-bord[...,None])+av*bord[...,None]
    al=bord
    if nom in PLEIN:   # au-dessus de la crete, on ne garde que le blanc des embruns, le reste laisse voir le fond
        pl=np.interp(x,*PLEIN[nom]);p=doux(y,pl-3,pl+6);b=voile*doux(av.min(2),150,225)*bord*(1-p)*(doux(y,229,264) if nom=='gros' else 1);al=np.maximum(p,b)
        r=fond*(1-al[...,None])+np.where((b>p)[...,None],np.array([246.,240,226]),av)*al[...,None]
    bas=doux(Y,P+34,P+40)[...,None];r=r*(1-bas)+a*bas
    if teinte is not None:
        t=(.42*(1-doux(Y,470,560)))[...,None]*doux(Y,HB,HB+1)[...,None];r=r*(1-t)+(r*.45+np.array(teinte)*.6)*t
    if AVANT:   # la vague du bord seule : tout ce qui est au-dessus de sa crete est transparent, les vagues du large passent derriere
        if nom not in PLEIN:   # au-dessus de la crete il reste l'eau du dessin d'origine : on l'enleve de proche en proche, on garde gouttes et ecume
            ci=c.max(0) if c.ndim>1 else c;xx=np.arange(W);cs=np.interp(cx+(xx-cx)/k[300],xs,ys);yc=np.clip(P-(P-cs)*f,HB+2,P-6).astype(int)
            ref=np.stack([av[(yc+5).clip(0,H-1)+d,xx] for d in (0,2,4)]).mean(0);g=np.ones(31)/31;ref=np.stack([np.convolve(np.pad(ref[:,q],15,'edge'),g,'valid') for q in range(3)],1)
            cand=(np.abs(av-ref[None]).max(2)<24)&(Y<P-8)&(Y<yc[None]+4+20*min(f,1.1)**2);vu=Y<yc[None]+3
            for _ in range(110):
                n=vu.copy();n[1:]|=vu[:-1];n[:,1:]|=vu[:,:-1];n[:,:-1]|=vu[:,1:];n&=cand|(Y<yc[None]+3)
                if (n==vu).all():break
                vu=n
            al=al*np.array(Image.fromarray(((~vu)*255).astype('uint8')).filter(ImageFilter.GaussianBlur(.8)),float)/255
        cc=np.where((b>p)[...,None],np.array([246.,240,226]),av) if nom in PLEIN else av.copy();cc=cc*(1-bas)+a*bas
        if teinte is not None:
            t=(.42*(1-doux(Y,470,560)))[...,None];cc=cc*(1-t)+(cc*.45+np.array(teinte)*.6)*t
        return Image.fromarray(np.dstack([cc,np.maximum(al*(Y>8),bas[...,0])*255]).round().clip(0,255).astype('uint8'),'RGBA')
    # ciel transparent : la meteo se place derriere, les cretes et les embruns passent devant
    A=np.where(Y<HB,al*(Y>8),1.);c=np.where((Y<HB)[...,None],av if nom not in PLEIN else np.where((al>0)[...,None],np.where((bord*0+1)[...,None]*(np.interp(x,*PLEIN[nom])[...,None]-3>y[...,None]),np.array([246.,240,226]),av),av),r)
    return Image.fromarray(np.dstack([c,A*255]).round().clip(0,255).astype('uint8'),'RGBA')
VENTS=[('sansvent','Sans vent','miroir',('gros',0,MIROIR,(196,222,222))),('offleger','Offshore léger','offleger',('gros',.35,None,None)),('offfort','Offshore fort','offfort',('gros',1,None,None)),('travers','Travers','travers',('gros',0,None,(135,160,170))),('traversfort','Travers fort','traversfort',('groson',1,None,None)),('on','Onshore modéré','on',('groson',1,None,None)),('onfort','Onshore fort','onfort',('groson',1,None,(120,135,135)))]
T=[.5,1,1.5,2,2.5,3,3.5]
def scene(pt,gr,m,cle):return refait(pt,m,cle=cle) if m<2 else refait(gr[0],m,*gr[1:],cle=cle,serie=pt)
CIEL=Image.open('base.jpg').convert('RGB')
if __name__=='__main__':
    os.makedirs('serie',exist_ok=True);F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',20);w,h=300,188
    c=Image.new('RGB',((w+6)*len(T),(h+28)*len(VENTS)),(14,20,28));d=ImageDraw.Draw(c)
    import sys;qui=sys.argv[1:]
    for j,(cle,nom,pt,gr) in enumerate(VENTS):
        if qui and cle not in qui:continue
        # mer plate : l'eau de ce vent, sans aucune vague
        e=S[pt][6];p=texture(etend(e),cle);p=np.dstack([p,np.where(np.arange(H)[:,None]<HB,0,255.)*np.ones((1,W))]);e=efface(Image.fromarray(p.round().clip(0,255).astype('uint8'),'RGBA').crop((0,0,W,780)).resize((800,500),3));v=Image.new('L',(800,500),0);ImageDraw.Draw(v).rectangle((488,334,566,368),fill=255);e.paste(e.crop((92,0,800,500)),(0,0),v.filter(ImageFilter.GaussianBlur(5)).crop((0,0,708,500)));mer(e,cle).save(f'serie/{cle}-00.webp',quality=80)
        if 'plat' in qui:continue
        for i,m in enumerate(T):
            im=scene(pt,gr,m,cle);efface(im.crop((0,0,W,780)).resize((800,500),3)).save(f'serie/{cle}-{int(m*10):02d}.webp',quality=76)
            g=CIEL.copy();g.paste(im,(0,0),im);x,y=i*(w+6),j*(h+28);d.text((x+5,y+2),f'{nom} {m} m'.replace('.',','),font=F,fill='white');c.paste(g.crop((0,0,W,780)).resize((w,h),3),(x,y+28))
    c.save('serie-'+(qui[0] if qui else 'tout')+'.png')
