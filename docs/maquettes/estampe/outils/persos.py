# Personnages au bord de l'eau : planches redessinees (longueur, une seule derive, planche debout nez dans le sable), decoupes en RGBA.
import numpy as np,os
from PIL import Image,ImageDraw,ImageFilter
D=90;Z=4;TR=(46,38,42)                                     # marge ajoutee, surechantillonnage, couleur du trait
def ouvre():
    a=np.array(Image.open('persos.jpg').convert('RGB'),float);fond=np.median(a[:40].reshape(-1,3),0)
    m=np.minimum(a[...,0],a[...,2])-a[...,1];mf=min(fond[0],fond[2])-fond[1];al=(1-(m-10)/(mf-34)).clip(0,1);al[al<.08]=0
    c=((a-(1-al[...,None])*fond)/np.maximum(al,.08)[...,None]).clip(0,255);v=(np.minimum(c[...,0],c[...,2])-c[...,1]).clip(0);c-=v[...,None]*np.array([1,0,1])
    c[...,1]=np.where((al<.995)&(c[...,1]>c[...,[0,2]].max(2)*.98),c[...,[0,2]].max(2)*.96,c[...,1]);r=np.zeros((a.shape[0]+2*D,a.shape[1]+2*D,4));r[D:-D,D:-D]=np.dstack([c,al*255]);return r
R=ouvre();H,W=R.shape[:2]
def masque(p):
    m=Image.new('L',(W*2,H*2),0);ImageDraw.Draw(m).polygon([((x+D)*2,(y+D)*2) for x,y in p],fill=255);return np.array(m.resize((W,H),3),float)/255
def dessus(b,h):
    ab,ah=b[...,3:]/255,h[...,3:]/255;o=ah+ab*(1-ah);return np.dstack([(h[...,:3]*ah+b[...,:3]*ab*(1-ah))/np.maximum(o,1e-4),o*255])
def garde(m):
    r=R.copy();r[...,3]*=m;return r
def cadre(x0,y0,x1,y1):return masque([(x0,y0),(x1,y0),(x1,y1),(x0,y1)])
def bez(a,b,c,n=14):
    t=np.linspace(0,1,n)[:,None];a,b,c=map(np.array,(a,b,c));return (1-t)**2*a+2*t*(1-t)*b+t*t*c
def planche(c,ang,L,dl,derives,longue=False,vert=0,ombre=1):
    """c centre, ang direction du nez (degres, y vers le haut), L longueur, dl demi-largeur ; derives : (avance, ecart, base, vecteur hauteur, couchage)."""
    e=np.array([np.cos(np.radians(ang)),-np.sin(np.radians(ang))]);n=np.array([-e[1],e[0]]);c=np.array(c,float)
    P=lambda u,v:c+e*(u-.5)*L+n*v*dl
    u=(1-np.cos(np.linspace(0,np.pi,90)))/2
    if longue:w=np.sin(np.pi*u.clip(0,1))**.42*(.86+.14*np.sin(np.pi*u))
    else:w=np.where(u<.44,.46+.54*np.sin(np.pi/2*(u/.44).clip(0,1))**.85,np.cos(np.pi/2*((u-.44)/.56).clip(0,1)**1.55)**.8)
    B=np.array([P(a,b) for a,b in zip(u,w)]+[P(a,-b) for a,b in zip(u[::-1],w[::-1])]+([] if longue else [P(.018,0)]))
    k=lambda p:[tuple((q+D)*Z) for q in np.array(p)]
    x0,y0=(B.min(0)-60).astype(int);x1,y1=(B.max(0)+60).astype(int)
    im=Image.new('RGBA',((x1-x0)*Z,(y1-y0)*Z),(0,0,0,0));o=np.array([x0,y0]);k=lambda p:[tuple((np.array(q)-o)*Z) for q in p]
    fm=Image.new('L',im.size,0);ImageDraw.Draw(fm).polygon(k(B),fill=255)
    g=np.random.default_rng(3);t=np.array(Image.fromarray((g.random((9,9))*255).astype('uint8')).resize(im.size,3),float)/255-.5
    col=np.ones(im.size[::-1]+(3,))*np.array([242,222,186.])+t[...,None]*12
    yy,xx=np.mgrid[0:im.size[1],0:im.size[0]];q=np.dstack([xx,yy])/Z+o-c;U=q@e/L+.5;V=q@n/dl
    if vert:col=np.where((U+V*.05<vert)[...,None],np.array([146,176,158.])+t[...,None]*12,col)
    ww=np.interp(U,u,w);col*=np.where(V*ombre>ww*.76,.83,1)[...,None]
    im=Image.fromarray(np.dstack([col.clip(0,255),np.array(fm,float)]).astype('uint8'),'RGBA');d=ImageDraw.Draw(im)
    d.line(k([P(.03,0),P(.975,0)]),fill=(150,112,76,255),width=5)
    d.line(k(list(B)+[B[0],B[1]]),fill=TR+(255,),width=9,joint='curve')
    for av,ec,ba,h,cou in derives:
        f,r=P(av,ec),P(av-ba/L,ec);h=np.array(h,float);tip=r+h-e*cou
        p=np.vstack([bez(f,f+h*.75-e*ba*.25,tip),bez(tip,r+h*.45+e*ba*.12,r)])
        s=[f,r,r+n*4*ombre-e*5+np.array([0,3]),f+n*3*ombre];l=Image.new('RGBA',im.size,(0,0,0,0));ImageDraw.Draw(l).polygon(k(s),fill=(90,84,84,80));im=Image.alpha_composite(im,l);d=ImageDraw.Draw(im)
        d.polygon(k(p),fill=(104,120,122,255));d.line(k(list(p)+[p[0]]),fill=TR+(255,),width=7,joint='curve')
    im=im.resize((x1-x0,y1-y0),3);a=np.array(im,float);a[...,:3]+=g.normal(0,3,a.shape[:2])[...,None]
    r=Image.new('RGBA',(W,H),(0,0,0,0));r.paste(Image.fromarray(a.clip(0,255).astype('uint8'),'RGBA'),(x0+D,y0+D));return np.array(r,float)
def sable(cx,cy,l):
    g=np.random.default_rng(int(cx));x=np.linspace(-1,1,26);h=(1-x*x)**1.4*9+g.random(26)*1.6;p=[(cx+a*l,cy-b) for a,b in zip(x,h)]+[(cx+a*l,cy+(1-a*a)*7+g.random()*1.5) for a in x[::-1]]
    r=np.zeros((H,W,4));m=masque(p);t=g.normal(0,5,(H,W));r[...,:3]=np.array([216,180,130.])+t[...,None];r[...,3]=m*255;return r
F={}
# 1 longboard sur la tete : 1,4 fois sa taille, une seule derive (au-dessus, la carene est vers le ciel)
corps=garde(cadre(-80,100,290,520)*(1-cadre(-80,100,99.5,245)))
mains=dessus(np.roll(garde(masque([(107,164),(108,158),(118,152),(129,155),(129,161),(118,165)])),-9,0),garde((masque([(183,167),(184,160),(195,160),(204,166),(208,186),(197,190),(184,178)])).clip(0,1)))
F['longboard']=dessus(dessus(corps,planche((152,166),18.2,432,26,[(.115,0,34,(1,-31),16)],longue=True)),mains)
# 2 qui court : planche a sa taille, trois derives
bras=lambda p:garde(masque(p))
F['court']=dessus(dessus(garde(cadre(300,140,600,520)),planche((468,293),39.8,296,43,[(.17,-.62,19,(4,9),7),(.17,.62,19,(5,11),7),(.085,0,17,(5,10),7)],vert=.3)),bras([(438,212),(456,222),(466,238),(470,262),(481,284),(493,308),(501,321),(494,333),(484,339),(480,331),(481,317),(466,293),(452,270),(446,256),(438,246)]))
# 3 poncho : planche plantee le nez dans le sable, derives en haut
F['poncho']=dessus(dessus(dessus(garde(cadre(600,140,741,500)*(1-masque([(735,380),(745,380),(745,480),(718,474),(700,468),(712,452),(724,440)]).clip(0,1))),planche((790,318),-88,318,39,[(.17,-.62,19,(7,-1),7),(.17,.62,19,(9,-1),7),(.085,0,17,(8,-1),7)],ombre=-1)),sable(794,474,42)),np.zeros((H,W,4)))
# 4 assis avec le chien : la planche ressort de l'autre cote
vieux=masque([(5,935),(108,915),(110,922),(113,934),(118,940),(116,952),(114,962),(118,972),(106,976),(101,984),(100,1003),(5,1003)])+masque([(212,902),(224,902),(219,916),(211,908)])
F['chien']=dessus(planche((166,932),21,322,23,[(.115,0,31,(0,-27),13)],longue=True),garde(cadre(5,790,300,1015)*(1-vieux.clip(0,1))))
# 5 parapluie
F['parapluie']=dessus(dessus(garde(cadre(300,660,600,1060)),planche((469,851),41.4,296,43,[(.17,-.62,19,(4,9),7),(.17,.62,19,(5,11),7),(.085,0,17,(5,10),7)])),bras([(446,770),(460,768),(467,782),(471,805),(476,825),(484,848),(490,866),(498,877),(494,885),(484,893),(477,892),(479,872),(467,855),(455,830),(451,815),(446,800)]))
# 6 lanterne : planche nez dans le sable
lan=garde((masque([(717,955),(724,949),(731,948),(732,936),(743,932),(755,936),(757,948),(764,950),(770,957),(769,1010),(760,1024),(757,1031),(730,1031),(727,1024),(719,1010)])-masque([(735,948),(736,940),(743,937),(752,940),(753,948)])).clip(0,1))
F['lanterne']=dessus(dessus(planche((704,868),-87,318,39,[(.17,-.62,19,(7,-1),7),(.17,.62,19,(9,-1),7),(.085,0,17,(8,-1),7)],ombre=-1),sable(712,1024,62)),lan)
os.makedirs('persos',exist_ok=True);PIED={'longboard':490,'court':485,'poncho':487,'chien':1003,'parapluie':1040,'lanterne':1032}
if __name__=='__main__':
    c=Image.new('RGB',(1500,1010),(226,196,150));X=Y=0
    for i,(k,a) in enumerate(F.items()):
        im=Image.fromarray(a.clip(0,255).round().astype('uint8'),'RGBA');b=im.getchannel('A').point(lambda v:255*(v>25)).getbbox();im=im.crop(b);im.save(f'persos/{k}.png');print(k,im.size,'pied',PIED[k]+D-b[1])
        c.paste(im,(i%3*490+(500-im.width)//2,i//3*500+480-im.height),im)
    c.save('persos.png')
