# Fabrique app/src/main/assets/estampe : la page (tiree de maq.html, sans commandes) et ses images.
import re,glob,os,sys
import numpy as np
from PIL import Image,ImageFilter
D='../ecran-wt/app/src/main/assets/estampe/'
for f in glob.glob(D+'*'):os.remove(f)
nom=lambda f:os.path.basename(f).rsplit('.',1)[0]
for f in glob.glob('serie/*.webp'):
    if not nom(f).startswith('ciel'):open(D+nom(f)+'.webp','wb').write(open(f,'rb').read())
for f in glob.glob('nuages/*.png'):
    if nom(f) in('b2','b5','b8'):continue
    im=Image.open(f)
    if nom(f)=='g9':a=np.array(im);a[...,:3]=(252,247,230);im=Image.fromarray(a)
    im.save(D+nom(f)+'.webp',quality=84)
for f in glob.glob('persos/*.png'):Image.open(f).save(D+nom(f)+'.webp',quality=86)
# le sable sous la scene : la fin du dessin d'origine, puis du sable nu (les chiffres s'y posent)
b=np.array(Image.open('base.jpg').convert('RGB').resize((800,533),3),float);N=190;d0=499;s=np.zeros((N,800,4));v=533-d0-2
s[:v,:,:3]=b[d0:d0+v];bas=b[528:531].mean(0)
fl=lambda l,r:np.stack([np.convolve(np.pad(l[:,k],3*r,'edge'),np.exp(-.5*(np.arange(-3*r,3*r+1)/r)**2)/np.exp(-.5*(np.arange(-3*r,3*r+1)/r)**2).sum(),'valid') for k in range(3)],1)
sable=np.median(b[500:530,330:480].reshape(-1,3),0)
g=np.random.default_rng(5);nz=lambda r:np.array(Image.fromarray(g.normal(128,40,(N,800)).clip(0,255).astype('uint8')).filter(ImageFilter.GaussianBlur(r)),float)-128
q=nz(.6);q=q/q.std()*2.2;q2=nz(9);q2=q2/q2.std()*1.6;tuile=(q+q2)[...,None]*np.ones(3)
for y in range(v,N):
    u=(y-v)/11;l=fl(bas,int(3+min(u,2)*10));w=min(1,.25+u*.75);w=w*w*(3-2*w);s[y,:,:3]=l*(1-w)+sable*w+tuile[y]
s[...,3]=255;pass
Image.fromarray(s.clip(0,255).astype('uint8'),'RGBA').convert('RGB').save(D+'sol.webp',quality=84)
h=open('maq.html').read();js=h[h.index('const CU='):h.rindex('</script>')]
def r(a,b,n=1):
    global js;assert js.count(a)==n,(a[:80],js.count(a));js=js.replace(a,b)
def coupe(a,z,b=''):
    global js;i=js.index(a);j=js.index(z,i);js=js[:i]+b+js[j:]
coupe('const N={deb','const $=');r("let graine=3,tour=0;$('#p').style.backgroundImage='url('+I.pluie+')';","let graine=3,tour=0,vu=null,haut=0,sol=0;")
coupe("const $=q=>","E={","const toile=(w,h)=>{const k=document.createElement('canvas');k.width=w;k.height=h;return k},K={},$=q=>K[q]=K[q]||toile(q==='#sc'?800:1600,q==='#sc'?500:q==='#ciel'?182+haut:1000),")
r("E={w:'sansvent',c:'peu',n:'inter'}","E={w:'sansvent',c:'peu'}")
r("i.src=I[k];await i.decode();return i","i.src=k+'.webp';await i.decode();return i")
r("const calme=true,","const ")
r("nuit:['Nuit'","nuitc:['Nuit','nuit','#4a5880','#4c5a80',0,[[GR,5,1.25,1.7,40,95],[GR,5,1,1.35,110,172]]],nuit:['Nuit'")
js=re.sub(r"(degage|peu|nuages|couvert|pluie|orage|brume|soir|nuitc|nuit):\['[^']*',",r"\1:['',",js)
js=re.sub(r"(longboard|court|parapluie|filme|cerf|balle|balade|etoiles):\['(?:[^'\\]|\\.)*',",r"\1:['',",js)
# le dessin : une seule fois, sans ondulation
r("g.clearRect(0,0,1600,190);g.drawImage(S.ciel,0,0)","g.clearRect(0,0,1600,182+haut);g.drawImage(S.ciel,0,0)")
r("g.rect(0,0,1600,182);g.clip()","g.rect(0,0,1600,182+haut);g.clip()")
r("60+Math.sin(s*.7)*12+u*20","haut*.7+60+Math.sin(s*.7)*12+u*20")
coupe("// l'eau ondule","g=$('#sc')")
r("const a=calme?0:1;g.drawImage(S.scene,0,0);","g.drawImage(S.scene,0,0);")
coupe("if(a)for(let y=92;y<336;y+=2){const f=Math.min(1,(y-90)/30,(338-y)/24);g.drawImage(S.scene","\n");coupe("if(a)for(let y=92;y<336;y+=2){const f=Math.min(1,(y-90)/30,(338-y)/24);g.drawImage(S.eau","for(const p of S.large)")
r("async function vue(){const n=++tour,c=C[E.c],m=+M[$('#s').value],R=hasard(graine*97+E.c.length*13),A=await Promise.all([im(E.w+'-'+M[$('#s').value]),im('fond-'+c[1])])",
"async function vue(d){const n=++tour,c=C[d.c+(d.couv?'c':'')],m=+d.t,R=hasard(d.g*97+d.c.length*13),A=await Promise.all([im(d.w+'-'+d.t),im('fond-'+c[1]),im('sol'),im('pluie')])")
r("if(n!==tour)return;\nconst toile=(w,h)=>{const k=document.createElement('canvas');k.width=w;k.height=h;return k},ciel=toile(1600,1000);","""if(n!==tour)return;
// l'encart est plus haut que le dessin : du sable dessous pour les chiffres, le reste en ciel
E.w=d.w;E.c=d.c;graine=d.g;const L0=innerWidth,H0=innerHeight,plus=1600*H0/L0-1000;sol=Math.max(0,Math.min(300,plus));haut=Math.max(0,plus-sol);const hs=182+haut,fs=E.c==='soir'?1:Math.min(2.2,hs/182);
const ciel=toile(1600,hs);""")
r("g.drawImage(A[1],0,0,1600,182);","g.drawImage(A[1],0,0,1600,hs);")
r("if(E.c==='nuit'){g.fillStyle='#ece4cc';","if(E.c==='nuit'&&!d.couv){g.fillStyle='#ece4cc';");r("R()*165","R()*(hs-17)")
r("const [k,x,y,t]=c[4],w=L[k].width*t;","const [k,x,y0,t]=c[4],w=L[k].width*t,y=hs-(182-y0)*fs;")
r("const nu=toile(1600,300);","const nu=toile(1600,hs+20);")
r("const y=h0+(h1-h0)*R()-h+","const y=hs-(182-h0-(h1-h0)*R())*(k==='g5'?1:fs)-h+")
r("baig=!m&&doux&&!fort,k=choix(m,E.w,E.c),","baig=!m&&d.bain,k=d.k,")
r("if(!vide)pl=await plage(R,k,t)","if(!vide&&Q[k])pl=await plage(R,k,t)")
coupe("$('#pq').textContent","g=$('#e')")
r("$('#e').className=E.c==='orage'?'on':'';if(ex)","if(ex)")
r("fort=E.w==='onfort'||E.w==='traversfort',","fort=d.vide||E.w==='onfort'||E.w==='traversfort',")
i=js.index("$('#p').style.display");js=js[:i]+"""S.tps=m?44*(.17+.09*R()+graine):3+graine*5;K['#ciel']=null;compose(S.tps,R);dessine(S.tps);
// tout est pose sur une seule image, puis les calques sont rendus a la memoire
const v=document.getElementById('v'),z=Math.min(1600,L0*devicePixelRatio)/1600,H=1600*H0/L0,f=toile(1600*z,H*z),o=Math.min(H-1000,haut);g=f.getContext('2d');g.scale(z,z);g.fillStyle='#e7c99b';g.fillRect(0,0,1600,H);
g.drawImage(K['#ciel'],0,o-haut);const pose1=q=>g.drawImage($(q),0,o,1600,1000);if(E.c==='orage')pose1('#e');pose1('#large');pose1('#sc');if(sol>0)g.drawImage(teint(A[2],t,0,800,A[2].height),0,o+998,1600,A[2].height*2);pose1('#mer');pose1('#qui');pose1('#kv');pose1('#f');
if(d.pluie)for(let y=0;y<H;y+=1000)g.drawImage(A[3],0,y,1600,1000);
v.width=f.width;v.height=f.height;v.getContext('2d').drawImage(f,0,0);for(const q in K){if(K[q])K[q].width=0;delete K[q]}f.width=0;Object.assign(S,{ciel:null,nuages:null,scene:null,eau:null,mer:[],plage:[],large:null,line:[]})}
// l'appli envoie l'heure choisie ; l'image est refaite quand l'encart change de taille
let suite=Promise.resolve(),attend=0;function dire(e){try{App.souci(String(e&&e.message||e))}catch(_){}}
function scene(d){vu=d;if(innerWidth<10||innerHeight<10)return;suite=suite.then(()=>d===vu?vue(d):0).then(()=>{try{App.pret()}catch(_){}} ).catch(dire)}
addEventListener('resize',()=>{clearTimeout(attend);attend=setTimeout(()=>{if(vu)scene(vu={...vu})},130)});
"""
# rien d'autre ne lit les anciennes commandes
assert 'requestAnimationFrame' not in js and 'textContent' not in js
js=js.replace("'use strict'","")
open(D+'index.html','w').write("""<!DOCTYPE html><html lang="fr"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no"><title>Vue 2D</title><style>
html,body{margin:0;height:100%;overflow:hidden;background:#0d1a22}#v{display:block;width:100%;height:100%;object-fit:cover;object-position:50% 100%}
</style><canvas id="v" width="16" height="10"></canvas><script>
// La vue 2D en estampe : une image fixe par heure, sans reseau ni animation. Appelee par Print2DView.kt : scene({t,w,c,couv,pluie,k,bain,vide,g}).
"""+js+"</script></html>\n")
print(sum(os.path.getsize(f) for f in glob.glob(D+'*')),len(glob.glob(D+'*')))
