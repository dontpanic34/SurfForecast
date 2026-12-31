# Maquette : la vue 2D estampe avec les six parapluies sans planche. usage : python3 maquette.py sortie.html
import base64,io,json,sys,os
from PIL import Image
ici=os.path.dirname(os.path.abspath(__file__))
h=open(ici+'/../../maquettes/estampe/vue-2d-estampe.html').read()
def r(a,b):
    global h;assert h.count(a)==1,(a[:60],h.count(a));h=h.replace(a,b)
Z=.82   # les personnages de cette planche sont dessines plus grands que les autres
data,Q={},[]
for i in range(6):
    im=Image.open(f'{ici}/persos/pp{i}.png');im=im.resize((round(im.width*Z),round(im.height*Z)),Image.LANCZOS)
    b=io.BytesIO();im.save(b,'WEBP',quality=88);data[f'pp{i}']='data:image/webp;base64,'+base64.b64encode(b.getvalue()).decode()
    Q.append(f"pp{i}:['Il pleut : sous le parapluie',{im.width//2},{im.height-4}]")
r("const Q={",f"Object.assign(I,{json.dumps(data)});let PP=-1;const Q={{{','.join(Q)},")
r("c==='orage'||(c==='pluie'&&(fort||w==='on'||m<5||m>N[E.n][1]))?'parapluie'","c==='orage'||c==='pluie'?'pp'+(PP<0?graine%6:PP)")
r("parapluie:[640,975,1040,968,8,0],","pp2:[760,975,1040,968,8,0],pp3:[640,975,1040,968,8,0],")
r('<h2>Ciel</h2><div class="r" id="c"></div>','<h2>Ciel</h2><div class="r" id="c"></div><h2>Parapluie (ciel « pluie » ou « orage »)</h2><div class="r" id="pp"></div>')
r("</script>","""
['Au hasard','Homme','Femme','Chaussures','Chien','Assise','À deux'].forEach((t,i)=>{const b=document.createElement('button');b.textContent=t;b.onclick=()=>{PP=i-1;[...b.parentNode.children].forEach(x=>x.classList.toggle('on',x===b));vue()};document.getElementById('pp').appendChild(b)});
document.querySelector('#pp button').classList.add('on');document.querySelector('#c [data-v=pluie]').click();
</script>""")
open(sys.argv[1],'w').write(h)
