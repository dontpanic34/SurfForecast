# Surfeurs dans l'eau, planche 2 : tube, cutback, top turn.
from decoupe import decoupe
from PIL import Image
import os
A=Image.open('alo2.jpg').convert('RGB');B=Image.new('RGB',(990,1152),A.getpixel((20,20)))
for i,(a,b) in enumerate([(0,282),(282,574),(574,864),(0,290),(290,578),(578,864)]):B.paste(A.crop((a,i//3*576,b,i//3*576+576)),(i%3*330+6,i//3*576))
B.save('cases.png');decoupe('cases.png','q',3,2)
for i,k in enumerate(['tubef','tubeh','cutf','cuth','topf','toph']):os.replace(f'nuages/q{i}.png',f'persos/{k}.png')
