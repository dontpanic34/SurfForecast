# Surfeurs dans l'eau, planche 1 : assis et nose.
from decoupe import decoupe
from PIL import Image
import os
decoupe('alo1.jpg','q',2,2)
for i,k in enumerate(['assise','assis','nosef','noseh']):
    im=Image.open(f'nuages/q{i}.png');im.resize((im.width//2,im.height//2),3).save(f'persos/{k}.png');os.remove(f'nuages/q{i}.png');print(k,im.width//2,im.height//2)
