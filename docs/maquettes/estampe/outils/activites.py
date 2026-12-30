# Decoupe la planche des activites et retire les ilots de sable sous les pieds.
from decoupe import decoupe
from PIL import Image,ImageFilter
import numpy as np,os
A=Image.open('activites.jpg').convert('RGB');f=tuple(int(v) for v in np.median(np.array(A)[:40].reshape(-1,3),0));C=[(0,288),(288,580),(580,864),(0,288),(290,574),(576,864)]
B=Image.new('RGB',(990,1152),f)
for i,(a,b) in enumerate(C):B.paste(A.crop((a,i//3*576,b,i//3*576+576)),(i%3*330+4,i//3*576))
B.save('cases.png');decoupe('cases.png','q',3,2)
for i,k in enumerate(['filme','cerf','volant','balle','balade','etoiles']):
    im=np.array(Image.open(f'nuages/q{i}.png')).astype(float);os.remove(f'nuages/q{i}.png');c=im[...,:3];al=im[...,3]
    if k in('filme','balle','balade','etoiles'):
        h,w=al.shape;y=np.arange(h)[:,None];L=c.mean(2);s=c[...,0]-c[...,2]
        bas=y>h*(.685 if k=='filme' else .72);bord=np.array(Image.fromarray(((al<8)*255).astype('uint8')).filter(ImageFilter.MaxFilter(9)))>0
        cand=bas&(al>0)&(((L>125)&(s>14)&(s<92)&(np.abs((c[...,0]-c[...,1])-s*.42)<19))|(bord&(L>135)&(s<100)&(c[...,0]>c[...,1]))|((al<235)&(L>120)))
        F=(al<8);G=F.copy()
        for _ in range(700):
            n=G.copy();n[1:]|=G[:-1];n[:-1]|=G[1:];n[:,1:]|=G[:,:-1];n[:,:-1]|=G[:,1:];n&=cand|F
            if (n==G).all():break
            G=n
        om=np.where(G&~F&~bord,np.clip((192-L)/75,0,.55)*255,0);al[G]=0
        # miettes isolees (grains de sable) : on retire les petits groupes
        o=al>0;lab=np.zeros(al.shape,int);N=0
        for yy,xx in zip(*np.where(o)):
            if lab[yy,xx]:continue
            N+=1;P=[(yy,xx)];lab[yy,xx]=N;t=[]
            while P:
                q=P.pop();t.append(q)
                for u,v in((1,0),(-1,0),(0,1),(0,-1)):
                    a,b=q[0]+u,q[1]+v
                    if 0<=a<h and 0<=b<w and o[a,b] and not lab[a,b]:lab[a,b]=N;P.append((a,b))
            if len(t)<90:
                for q in t:al[q]=0
        om=np.array(Image.fromarray(om.astype('uint8')).filter(ImageFilter.GaussianBlur(.7)),float);z=al<1;im[...,3]=np.where(z,om,al);im[...,:3]=np.where(z[...,None],np.array([112,84,62.]),c)
    r=Image.fromarray(im.clip(0,255).astype('uint8'),'RGBA');b=r.getchannel('A').point(lambda v:255*(v>30)).getbbox();r=r.crop(b);r.save(f'persos/{k}.png');print(k,r.size)
