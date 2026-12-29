import base64
from PIL import Image
im=Image.open('ign/tourne.jpg').resize((1600,1400)); im.save('ign/pt.jpg',quality=80)
s=open('src.html').read().replace('__IMG__','data:image/jpeg;base64,'+base64.b64encode(open('ign/pt.jpg','rb').read()).decode())
Image.open('ign/large_t.jpg').resize((2000,1400)).save('ign/pw.jpg',quality=78)
s=s.replace('__WIDE__','data:image/jpeg;base64,'+base64.b64encode(open('ign/pw.jpg','rb').read()).decode())
s=s.replace('__GEO__',open('geo.json').read())
open('montalivet-3d.html','w').write(s)
