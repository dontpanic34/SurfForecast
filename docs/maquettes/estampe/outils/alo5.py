# Planche 5 : cutback et bottom avec tetes simplifiees, et baigneurs.
from decoupe import decoupe
from PIL import Image,ImageDraw
import os
A=Image.open('alo5.jpg').convert('RGB');F=A.getpixel((10,10));C={'cuth':(0,12,418,425),'cutf':(420,12,864,425),'bash':(0,432,436,648),'basf':(436,432,864,648),'bainf':(30,645,290,885),'bainh':(345,645,535,885),'crawl':(560,700,815,815),'flotte':(10,948,350,1112),'nagechien':(296,940,562,1030),'sup':(535,858,848,1112)}
B=Image.new('RGB',(5*470,2*440),F)
for i,(k,b) in enumerate(C.items()):
    c=A.crop(b)
    if k=='flotte':ImageDraw.Draw(c).rectangle((288,0,340,88),fill=F)      # la queue du chien
    if k=='sup':ImageDraw.Draw(c).rectangle((0,60,40,165),fill=F)      # le nez du chien
    B.paste(c,(i%5*470+8,i//5*440+8))
B.save('cases.png');decoupe('cases.png','q',5,2)
for i,k in enumerate(C):
    im=Image.open(f'nuages/q{i}.png');z=.75 if i<4 else .7;im.resize((round(im.width*z),round(im.height*z)),3).save(f'persos/{k}.png');os.remove(f'nuages/q{i}.png');print(k,round(im.width*z),round(im.height*z))
