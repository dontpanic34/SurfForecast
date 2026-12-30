# Tailles a partir de deux images a 1 m (memes vagues, meme decor). Trois plans : le fond avec la 2e vague, la vague principale devant, le decor intact.
# Chaque vague grandit autour de son pied, en hauteur et en largeur ; la principale passe devant la deuxieme, comme en vrai.
import numpy as np,sys
from PIL import Image,ImageDraw,ImageFont
HZ=227;P1,P2=512,360;CX1,CX2=655,640
def lit(f):return np.array(Image.open(f).convert('RGB'),float)
def prend(a,x,y):
    h,w,_=a.shape;x=x.clip(0,w-1.001);y=y.clip(0,h-1.001);i,j=np.floor(y).astype(int),np.floor(x).astype(int);t,u=(y-i)[...,None],(x-j)[...,None]
    return (a[i,j]*(1-u)+a[i,j+1]*u)*(1-t)+(a[i+1,j]*(1-u)+a[i+1,j+1]*u)*t
def doux(v,a,b):t=((v-a)/(b-a)).clip(0,1);return t*t*(3-2*t)
def refait(a,f):
    h,w,_=a.shape;Y,X=np.mgrid[0:h,0:w].astype(float)
    # fond : au-dela de la 2e vague l'eau se tasse vers l'horizon ; sous son pied, l'eau plate s'etend
    haut2=max(HZ+6,P2-(P2-268)*f)
    y=np.interp(Y,[0,HZ,haut2,P2,h],[0,HZ,268 if haut2>HZ+6 else P2-(P2-HZ-6)/f,P2,h]);k=1+(f-1)*doux(Y,HZ,haut2+1)
    fond=prend(a,CX2+(X-CX2)/k,y)
    # vague principale : son bord haut se fond dans l'eau plate entre les deux vagues
    k=1+(f-1)*(1-doux(Y,P1,540));y=np.where(Y<P1,P1-(P1-Y)/f,Y);x=CX1+(X-CX1)/k;av=prend(a,x,y)
    m=doux(y,372,398)
    # les gerbes et embruns depassent : on garde ce qui est clair au-dessus de la crete
    m=np.maximum(m,doux(av.min(2),165,215)*doux(y,362,370))[...,None]
    r=fond*(1-m)+av*m;r[:HZ]=np.where(m[:HZ]>0,r[:HZ],a[:HZ]);r[540:]=a[540:]
    return Image.fromarray(r.round().clip(0,255).astype('uint8'))
if __name__=='__main__':
    a,b=lit('1m-sans-vent-2-vagues.webp'),lit('1m-offshore-fort.webp');d=np.abs(a-b).mean(2)
    for n,p,q in(('ciel',0,222),('eau',228,515),('decor',540,832)):print(n,'% change',round(100*(d[p:q]>30).mean(),1))
    F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',34);w,h=1248,832
    c=Image.new('RGB',(w*2+12,(h+56)*3),(14,20,28));D=ImageDraw.Draw(c)
    for i,(im,t) in enumerate(((a,'sans vent'),(b,'offshore fort'))):
        for j,(f,l) in enumerate(((1,'1 m'),(1.5,'1,5 m'),(1.95,'2 m'))):
            q=Image.fromarray(im.astype('uint8')) if f==1 else refait(im,f);D.text((i*(w+12)+14,j*(h+56)+8),l+', '+t,font=F,fill='white');c.paste(q,(i*(w+12),j*(h+56)+56))
    c.resize((c.width*2//3,c.height*2//3)).save('planche2.png')
