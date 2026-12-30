import base64,glob,os,json
b={os.path.basename(f)[:-5]:'data:image/webp;base64,'+base64.b64encode(open(f,'rb').read()).decode() for f in glob.glob('serie/*.webp') if not os.path.basename(f)[:-5].endswith(tuple('-%02d'%0 for _ in [0]))}
b={k:v for k,v in b.items() if k.startswith('ciel') or k=='pluie' or k.split('-')[1] in('05','10','15','20','25','30','35')}
print(len(b))
h='''<!DOCTYPE html><html lang="fr"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Vue 2D en estampe</title><style>
*{box-sizing:border-box;margin:0}body{background:#07121a;color:#fff;font:15px/1.4 system-ui,sans-serif;max-width:480px;margin:auto;padding:12px 12px 40px}
#v{position:relative;aspect-ratio:8/5;border-radius:18px;overflow:hidden;background:#123}#v>*{position:absolute;inset:0;width:100%}#ciel{height:18.2%!important}
#t{mix-blend-mode:multiply;height:auto}#sc{position:absolute;inset:0;isolation:isolate}#sc img{position:absolute;inset:0;width:100%;height:100%;transition:opacity .35s}
#p{height:200%!important;background-size:100% 50%;animation:p .55s linear infinite;display:none}@keyframes p{from{transform:translate(0,-50%)}to{transform:translate(0,0)}}
#n{inset:10px auto auto 12px!important;width:auto!important;font-weight:800;font-size:15px;text-shadow:0 1px 5px #000c}#n small{font-weight:600;font-size:14px}
#b{inset:9px 10px auto auto!important;width:auto!important;font:700 13px system-ui;color:#fff;background:#08141fbb;border:0;border-radius:20px;padding:6px 13px}
h2{font-size:13px;margin:16px 0 7px;color:#9fc0d2;font-weight:600}.r{display:flex;flex-wrap:wrap;gap:7px}.r button{border:0;border-radius:20px;padding:9px 13px;background:#17303f;color:#fff;font:600 14px system-ui}.r button.on{background:#8fd8ff;color:#06202e}input{width:100%;accent-color:#8fd8ff;height:30px}p{color:#a9c0cc;font-size:13px;margin-top:16px}
</style><div id="v"><img id="ciel" alt=""><div id="sc"></div><div id="p"></div><div id="n">Montalivet <small>à 16 h</small></div><button id="b">3D</button></div>
<h2>Taille : <b id="m" style="color:#fff"></b></h2><input id="s" type="range" min="0" max="6" value="1" aria-label="Taille"><h2>Vent</h2><div class="r" id="w"></div><h2>Ciel</h2><div class="r" id="c"></div>
<p>Dans l'appli, tout se réglerait seul d'après la prévision de l'heure choisie. Le bouton « 3D » ramènerait à la vue 3D ; il ne fait rien dans cette maquette.</p>
<script>const I=__I__;const M=['05','10','15','20','25','30','35'],W={sansvent:'Sans vent',offleger:'Offshore léger',offfort:'Offshore fort',travers:'De travers',traversfort:'De travers fort',on:'Onshore',onfort:'Onshore fort'},C={degage:['Dégagé','#fff'],nuages:['Nuageux','#f6f7f8'],couvert:['Couvert','#d2d9de'],pluie:['Pluie','#b6c0ca'],soir:['Coucher de soleil','#ffcea8'],nuit:['Nuit','#58689a']};
const $=q=>document.querySelector(q),E={w:'sansvent',c:'degage'};$('#p').style.backgroundImage='url('+I.pluie+')';let ctxs=0;
async function vue(){const n=++ctxs,im=new Image();im.src=I[E.w+'-'+M[$('#s').value]];await im.decode();if(n!==ctxs)return;const k=document.createElement('canvas');k.width=800;k.height=500;const g=k.getContext('2d');g.drawImage(im,0,0);g.globalCompositeOperation='multiply';g.fillStyle=C[E.c][1];g.fillRect(0,0,800,500);g.globalCompositeOperation='destination-in';g.drawImage(im,0,0);
const o=[...$('#sc').children];k.style.cssText='position:absolute;inset:0;width:100%;height:100%';$('#sc').append(k);o.forEach(x=>x.remove());$('#ciel').src=I['ciel-'+E.c];$('#p').style.display=E.c==='pluie'?'block':'none';$('#m').textContent=(M[$('#s').value]/10).toString().replace('.',',')+' m';document.querySelectorAll('[data-k]').forEach(b=>b.classList.toggle('on',E[b.dataset.k]===b.dataset.v))}
const bt=(d,k,o,f)=>Object.keys(o).forEach(v=>{const b=document.createElement('button');b.textContent=f(o[v]);b.dataset.k=k;b.dataset.v=v;b.onclick=()=>{E[k]=v;vue()};$(d).append(b)});bt('#w','w',W,x=>x);bt('#c','c',C,x=>x[0]);$('#s').oninput=vue;vue();</script></html>'''
open('vue-2d-estampe.html','w').write(h.replace('__I__',json.dumps(b)))
