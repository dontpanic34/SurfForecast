# Vagues du large : decoupe de la planche, bas fondu dans l'eau.
from decoupe import decoupe
from PIL import Image
import numpy as np,os,sys
def vagues(f,pre,bornes):
    A=Image.open(f).convert('RGB');F=A.getpixel((8,8));h=max(b-a for a,b in bornes);B=Image.new('RGB',(864,h*len(bornes)),F)
    for i,(a,b) in enumerate(bornes):B.paste(A.crop((0,a,864,b)),(0,i*h+h-(b-a)))
    B.save('cases.png');decoupe('cases.png','q',1,len(bornes))
    for i in range(len(bornes)):
        im=np.array(Image.open(f'nuages/q{i}.png').crop(Image.open(f'nuages/q{i}.png').getbbox())).astype(float);os.remove(f'nuages/q{i}.png')
        al=im[...,3];H,W=al.shape;y=np.arange(H)[:,None];x=np.arange(W)[None];o=al>120
        haut=np.where(o.any(0),o.argmax(0),H);bas=np.where(o.any(0),H-1-o[::-1].argmax(0),0);d=np.maximum(bas-haut,1)      # le bas de chaque colonne se fond dans l'eau
        im[...,3]*=np.clip((bas-3-y)/np.maximum(d*.42,4),0,1)**.8*np.clip(np.minimum(x,W-1-x)/(W*.12),0,1)
        Image.fromarray(im.clip(0,255).astype('uint8'),'RGBA').save(f'persos/{pre}{i+1}.png');print(pre,i+1,W,H)
if __name__=='__main__':vagues('vagues1.jpg','vp',[(90,226),(318,432),(512,640),(724,846),(938,1052)]);vagues('vagues2.jpg','vv',[(60,180),(295,410),(520,640),(768,870),(995,1100)]);vagues('vagues3.jpg','vpb',[(122,232),(326,431),(528,629),(722,829),(931,1024)])
