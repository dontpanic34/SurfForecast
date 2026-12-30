import base64,glob,os,json,io,re
import numpy as np
from PIL import Image
u=lambda b:'data:image/webp;base64,'+base64.b64encode(b).decode();n=lambda f:os.path.basename(f).rsplit('.',1)[0]
b={n(f):u(open(f,'rb').read()) for f in glob.glob('serie/*.webp') if not n(f).startswith('ciel') and not n(f).endswith('-00')}
for f in glob.glob('nuages/*.png'):
    if n(f) in('b2','b5','b8'):continue
    im=Image.open(f)
    if n(f)=='g9':a=np.array(im);a[...,:3]=(252,247,230);im=Image.fromarray(a)
    o=io.BytesIO();im.save(o,'WEBP',quality=84);b[n(f)]=u(o.getvalue())
for f in glob.glob('persos/*.png'):o=io.BytesIO();Image.open(f).save(o,'WEBP',quality=86);b[n(f)]=u(o.getvalue())
h=open('maq.html').read();open('vue-2d-estampe.html','w').write(h.replace('__I__',json.dumps(b)));print(len(b))
