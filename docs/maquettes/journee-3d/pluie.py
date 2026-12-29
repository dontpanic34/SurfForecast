# Fabrique les deux pluies à partir des photos choisies par le propriétaire (fond noir) : filets verticaux, raccords, transparence.
# Usage : python3 -I pluie.py averse.jpg battante.jpg dossier
import sys
import numpy as np
from PIL import Image
def lit(f): return np.asarray(Image.open(f).convert('L')).astype(np.float32)
def ligne(a,xs):  # échantillonne chaque ligne aux abscisses xs[y]
    return np.stack([np.interp(xs[y],np.arange(a.shape[1]),a[y]) for y in range(a.shape[0])])
def raccord(a,m):
    w=np.linspace(0,1,m,dtype=np.float32)
    for ax in (0,1):
        a=np.moveaxis(a,ax,0);n=a.shape[0]-m;h=a[:n].copy();ww=w.reshape((m,)+(1,)*(a.ndim-1))
        # racine : la densité de pluie reste la même dans la zone mêlée
        h[:m]=np.maximum(a[:m]*np.sqrt(ww),a[n:]*np.sqrt(1-ww));a=np.moveaxis(h,0,ax)
    return a
def fin(a,k):  # retire ce qui est plus large que k points (coulées, taches)
    p=k//2;f=lambda b,o:o(np.stack([np.roll(b,d,1) for d in range(-p,p+1)]),0)
    return a-f(f(a,np.min),np.max)
def ecrit(a,noir,gain,f,cote):
    al=np.clip((a-noir)*gain,0,255).astype(np.uint8);im=np.empty(al.shape+(4,),np.uint8);im[...,:3]=(226,235,243);im[...,3]=al
    Image.fromarray(im).resize((cote,cote),3).save(f,'WEBP',quality=60,alpha_quality=70,method=6);print(f,al.mean().round(1))
a=lit(sys.argv[1]);b=lit(sys.argv[2]);y=np.arange(1024);X=np.arange(1024)
large=a-fin(a,17);a=a-.55*large  # les grosses gouttes floues restent, plus discrètes
ecrit(raccord(ligne(a,[(X-.13*(v-512)).clip(0,1023) for v in y]),160),5,1.9,sys.argv[3]+'/pluie_averse.webp',768)
large=b-fin(b,9);b=np.clip(b-1.*large-12,0,110)
# même densité du haut en bas
m=b.mean(1);m=np.convolve(np.pad(m,100,'edge'),np.ones(201)/201,'valid');b=b*(m.mean()/m)[:,None]
ecrit(raccord(ligne(b,[465+(X[:1000]-500)/1.42*(1+.4*v/1023) for v in y]),160),2,2.1,sys.argv[3]+'/pluie_battante.webp',768)
