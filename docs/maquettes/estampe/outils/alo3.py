# Surfeurs dans l'eau, planche 3 : cutback et bottom avec leur gerbe.
from decoupe import decoupe
from PIL import Image
import os
A=Image.open('alo3.jpg').convert('RGB');B=Image.new('RGB',(960,1152),A.getpixel((20,20)))
for i,(a,b) in enumerate([(0,420),(420,864),(0,437),(437,864)]):B.paste(A.crop((a,i//2*600,b,i//2*600+552)),(i%2*480+8,i//2*576))
B.save('cases.png');decoupe('cases.png','q',2,2)
for i,k in enumerate(['cuth','cutf','bash','basf']):
    im=Image.open(f'nuages/q{i}.png');im.resize((im.width*3//4,im.height*3//4),3).save(f'persos/{k}.png');os.remove(f'nuages/q{i}.png');print(k,im.width*3//4,im.height*3//4)
