# Planche de vignettes : python planche.py dossier sortie.jpg [clés...]  (mer en haut, terre en bas)
import sys,json,os
from PIL import Image,ImageDraw
d,out=sys.argv[1:3];K=sys.argv[3:]
C=3;W,H=620,190
im=Image.new('RGB',(C*W,((len(K)+C-1)//C)*(H+20)),'white');g=ImageDraw.Draw(im)
for n,k in enumerate(K):
    i=json.load(open(f'{d}/{k}/info.json'));x,y=n%C*W,n//C*(H+20)
    g.text((x+4,y+4),f"{k} ({i['pays'][:3]}) cap {i['face']} / base {i['face_base']}  d={i['dist']}m {'! '+str(len(i['doute'])) if i['doute'] else ''}",fill='black')
    im.paste(Image.open(f'{d}/{k}/photo.jpg').resize((W-4,H)),(x+2,y+20))
im.save(out,quality=80)
