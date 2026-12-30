# Decoupe les elements d'une planche sur fond magenta uni : transparence, et le rose retire des bords.
import numpy as np,sys,os
from PIL import Image
def decoupe(f,pre,cols=3,rangs=4):
    a=np.array(Image.open(f).convert('RGB'),float);h,w,_=a.shape;fond=np.median(a[:40].reshape(-1,3),0);print(w,h,'fond',fond)
    m=np.minimum(a[...,0],a[...,2])-a[...,1];mf=min(fond[0],fond[2])-fond[1]
    al=(1-(m-6)/(mf-26)).clip(0,1);al[al<.06]=0
    c=((a-(1-al[...,None])*fond)/np.maximum(al,.06)[...,None]).clip(0,255)
    v=np.minimum(c[...,0],c[...,2])-c[...,1];trop=v.clip(0)[...,None];c-=trop*np.array([1,0,1])      # dernier reste de rose
    g=np.maximum(c[...,0],c[...,2]);c[...,1]=np.where((al<.99)&(c[...,1]>g),g*.97,c[...,1])   # ni lisere vert
    os.makedirs('nuages',exist_ok=True);R=[]
    for j in range(rangs):
        for i in range(cols):
            y0,y1,x0,x1=h*j//rangs,h*(j+1)//rangs,w*i//cols,w*(i+1)//cols;A=al[y0:y1,x0:x1];ys,xs=np.where(A>.15)
            b=(max(0,xs.min()-3),max(0,ys.min()-3),xs.max()+4,ys.max()+4);im=Image.fromarray(np.dstack([c[y0:y1,x0:x1],A*255]).round().astype('uint8'),'RGBA').crop(b);n=f'{pre}{j*cols+i}';im.save(f'nuages/{n}.png');R.append((n,im.size))
    print(R)
if __name__=='__main__':decoupe(sys.argv[1],sys.argv[2])
