import base64,io
from PIL import Image
R='/tmp/wt-unified/shared/src/commonMain/composeResources/drawable/'
s=Image.open('/root/.claude/uploads/004dc712-1e07-5f68-9686-5a616b488fef/d0ec97dd-image.png').convert('RGB');k=1080/896
def b(im,f='JPEG',**o):
    x=io.BytesIO();im.save(x,f,**o);return 'data:image/%s;base64,'%f.lower()+base64.b64encode(x.getvalue()).decode()
c=lambda a,z:s.crop((0,round(a*k),1080,round(z*k)))
h=open('src.html').read()
h=h.replace('__HAUT__',b(c(165,752),quality=88)).replace('__BAS__',b(c(1775,1960),quality=88))
h=h.replace('__MER__',b(Image.open(R+'bg_surface_ridee.webp').convert('RGB').crop((0,70,1600,330)),quality=82))
import base64 as _b
brut=lambda f:'data:image/webp;base64,'+_b.b64encode(open(f,'rb').read()).decode()
h=h.replace('__SABLE__',b(Image.open(R+'bg_sable.webp').convert('RGB'),quality=80)).replace('__AVERSE__',brut('pluie_averse.webp')).replace('__BATTANTE__',brut('pluie_battante.webp'))
import json
C='../cote/';VI={}
for k,f in(('montalivet',270),('soulac',305),('verdon',285)):
    g=json.load(open(C+k+'/geo.json'));g['face']=f;g['img']='data:image/jpeg;base64,'+_b.b64encode(open(C+k+'/photo.jpg','rb').read()).decode();VI[k]=g
h=h.replace('__VILLES__',json.dumps(VI,ensure_ascii=False))
open('repere.html','w').write(h)
