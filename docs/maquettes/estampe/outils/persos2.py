# Decoupe la planche de personnages retenue (persos2.jpg), sans rien redessiner.
from decoupe import decoupe
from PIL import Image
import numpy as np,os
A=Image.open('persos2.jpg').convert('RGB');f=tuple(int(v) for v in np.median(np.array(A)[:40].reshape(-1,3),0));C=[(0,288),(288,576),(576,864),(0,312),(314,576),(576,864)]
B=Image.new('RGB',(990,1152),f)
for i,(a,b) in enumerate(C):B.paste(A.crop((a,i//3*576,b,i//3*576+576)),(i%3*330+4,i//3*576))   # une case plus large : la planche du chien depasse de la sienne
B.save('persos2-cases.png');decoupe('persos2-cases.png','q',3,2);os.makedirs('persos',exist_ok=True)
for i,k in enumerate(['longboard','court','poncho','chien','parapluie','lanterne']):
    im=np.array(Image.open(f'nuages/q{i}.png')).astype(float)
    if k in('poncho','lanterne'):                       # tas de sable : le reste de rose devient sable
        h,w=im.shape[:2];y,x=np.mgrid[0:h,0:w];c=im[...,:3];z=(y>h-(48 if k=='poncho' else 30))&(x>(92 if k=='poncho' else 0))
        rose=z&((c[...,0]-c[...,1]>48)|(im[...,3]<250));l=c.mean(2,keepdims=True);im[...,:3]=np.where(rose[...,None],np.array([1.17,1.0,.76])*l.clip(60,190),c)
    Image.fromarray(im.clip(0,255).astype('uint8'),'RGBA').save(f'persos/{k}.png');os.remove(f'nuages/q{i}.png')
