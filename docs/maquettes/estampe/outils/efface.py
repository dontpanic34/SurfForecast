# Efface le surfeur d'origine du decor (800x500) : sable et ecume repris a cote, raccord adouci.
import numpy as np
from PIL import Image,ImageDraw,ImageFilter
from surfeur import P,K
def efface(im):
    a=np.array(im.convert('RGBA')).astype(float);c=a[...,:3];x0,x1,y0,y1=462,600,332,496
    m=Image.new('L',(800,500),0);ImageDraw.Draw(m).polygon([(x*K,y*K) for x,y in P],fill=255);m=np.array(m.filter(ImageFilter.MaxFilter(9)))>0
    Y,X=np.mgrid[y0:y1,x0:x1];M=m[y0:y1,x0:x1]
    # ligne d'eau : le trait fonce entre l'ecume et le sable, de part et d'autre
    def eau(x):
        l=c[392:428,x-2:x+3].mean(1);sab=l[:,0]-l[:,2];i=np.where(sab>42)[0];return 392+(i[0] if len(i) else 16)
    g,d=eau(470),eau(592);dr=[eau(592+k*4) for k in range(14)]
    base=g+(X-470)/122.*(d-g);sx=np.clip(592+(592-X)*.4,592,644);sb=np.interp(sx,592+np.arange(14)*4,dr)   # etire a l'horizontale : l'ecume est faite de traits couches
    t=np.clip((Y-438)/14.,0,1);t=t*t*(3-2*t)
    def ech(xx,yy):
        xx=xx.clip(0,798);yy=yy.clip(0,498);x=xx.astype(int);y=yy.astype(int);u=(xx-x)[...,None];v=(yy-y)[...,None];return (c[y,x]*(1-u)+c[y,x+1]*u)*(1-v)+(c[y+1,x]*(1-u)+c[y+1,x+1]*u)*v
    p=ech(sx.astype(float),Y+sb-base)*(1-t[...,None])+ech(X-112.,Y+0.)*t[...,None]
    o=c[y0:y1,x0:x1];e=o-p;e[M]=0;w=(~M).astype(float)
    # ecart de couleur prolonge doucement a l'interieur
    f=e.copy()
    for _ in range(500):
        n=f.copy();n[1:-1,1:-1]=(f[:-2,1:-1]+f[2:,1:-1]+f[1:-1,:-2]+f[1:-1,2:])/4;f=np.where(M[...,None],n,e)
    c[y0:y1,x0:x1]=np.where(M[...,None],p+(f*.4+f.mean(2,keepdims=True)*.6).clip(-16,16),o);a[...,:3]=c.clip(0,255);return Image.fromarray(a.round().astype('uint8'),'RGBA')
