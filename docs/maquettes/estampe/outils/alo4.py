# Surfeurs dans l'eau, planche 4 : top turns frontside (tfs) et backside (tbs) avec leur gerbe.
from decoupe import decoupe
from PIL import Image
import os
A=Image.open('alo4.jpg').convert('RGB');B=Image.new('RGB',(960,1240),A.getpixel((10,10)))
for i,(a,b) in enumerate([(0,434),(434,864),(0,434),(434,864)]):B.paste(A.crop((a,(0,600)[i//2],b,(600,1140)[i//2])),(i%2*480+8,i//2*620+8))
B.save('cases.png');decoupe('cases.png','q',2,2)
for i,k in enumerate(['tfsh','tfsf','tbsf','tbsh']):
    im=Image.open(f'nuages/q{i}.png');im.resize((im.width*3//4,im.height*3//4),3).save(f'persos/{k}.png');os.remove(f'nuages/q{i}.png');print(k,im.width*3//4,im.height*3//4)
for k in('topf','toph'):
    if os.path.exists(f'persos/{k}.png'):os.remove(f'persos/{k}.png')
