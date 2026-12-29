s=open('src-test.html').read()
def rep(a,b):
    global s
    assert s.count(a)==1,(a,s.count(a)); s=s.replace(a,b)
rep('<title>Montalivet en 3D</title>','<title>Test de la 3D sur ton téléphone</title>')
import re
a=s.index('const sea=prog(seaVS'); b=s.index('\n',a)
s=s[:a]+'let sea,land,bati,trees,emb,sim,avecMer=false,avecEmb=false;'+s[b:]
a=s.index("if(++loaded<2)return;"); b=s.index("requestAnimationFrame(loop);}",a)
s=s[:a]+"if(++loaded<2)return;pret();}"+s[b+len("requestAnimationFrame(loop);}"):]
rep("  calc(seaG);calc(nearG);gl.viewport","  if(avecMer){calc(seaG);calc(nearG);}gl.viewport")
rep("clean();gl.enable(3042);gl.blendFuncSeparate","if(!avecMer)return;clean();gl.enable(3042);gl.blendFuncSeparate")
rep("if(val('H')>.2){clean()","if(avecEmb&&val('H')>.2){clean()")
s=s.replace("var qual=Q.has('t')?1:.55,","var qual=.4,")
rep("secours=t=>{perdu=true;","secours=t=>{perdu=true;if(window.note)note('CONTEXTE 3D PERDU');")
rep('</head>','<style>#t{position:fixed;inset:0;background:#0d1a22;padding:calc(18px + env(safe-area-inset-top)) 18px;font-size:16px;line-height:1.45;z-index:9;overflow:auto}#t button{font:600 18px system-ui;background:#7cc3ec;color:#08141f;border:0;border-radius:14px;padding:13px 18px;margin:12px 8px 12px 0}#t .l{padding:4px 0;border-bottom:1px solid #ffffff1f}#t .c{color:#ffc957}#t .o{color:#5fe08f}#t .r{color:#ff8a70}#anc{background:#3a2313;border-radius:12px;padding:10px 12px;margin:10px 0}</style></head>')
rep('<canvas id="c"></canvas>','<canvas id="c"></canvas><div id="t"><b style="font-size:23px">Journal de la 3D</b><br>Chaque étape est notée avant de démarrer. Si ça se fige, la dernière ligne jaune dit où.<div id="anc" hidden></div><button id="go" disabled>Chargement…</button><button id="cp" hidden>Copier le journal</button><button id="voir" hidden>Voir la 3D</button><div id="li"></div></div>')
rep('img.src="__IMG__";','''const $=i=>document.getElementById(i),li=$('li'),go=$('go'),dodo=ms=>new Promise(r=>setTimeout(r,ms));
// Le journal est gardé sur le téléphone à chaque ligne : après un plantage, il se réaffiche à la réouverture.
let lignes=[];const garde=()=>{try{localStorage.setItem('journal3d',lignes.join('\\n'))}catch(e){}};
window.note=x=>{lignes.push(x);garde();};
try{const v=localStorage.getItem('journal3d');if(v&&!/TERMINÉ/.test(v)){$('anc').hidden=false;$('anc').innerHTML='<b class="c">Dernier essai, arrêté ici :</b>';for(const x of v.split('\\n')){const d=document.createElement('div');d.textContent=x;$('anc').append(d);}lignes=v.split('\\n');$('cp').hidden=false;}}catch(e){}
$('cp').onclick=async()=>{const x=lignes.join('\\n');try{await navigator.clipboard.writeText(x);$('cp').textContent='Copié';}catch(e){const a=document.createElement('textarea');a.value=x;document.body.append(a);a.select();$('cp').textContent=document.execCommand('copy')?'Copié':'Fais une capture';a.remove();}};
function pret(){go.disabled=false;go.textContent='Lancer le test';}
const fin=()=>gl.readPixels(0,0,1,1,6408,5121,new Uint8Array(4));
addEventListener('error',e=>note('ERREUR '+e.message));
async function etape(nom,f){const d=document.createElement('div');d.className='l';d.innerHTML=nom+' : <b class="c">en cours…</b>';li.append(d);d.scrollIntoView({block:'nearest'});note(nom+' : en cours…');
  await dodo(600);const a=performance.now();let e1='';try{e1=await f()||'';fin();}catch(e){e1='erreur '+e.message;}
  const g=gl.getError();if(g)e1+=' (code '+g+')';const m=Math.round(performance.now()-a);
  d.innerHTML=nom+' : <b class="'+(e1?'r':'o')+'">'+m+' ms</b> ';d.append(e1);lignes[lignes.length-1]=nom+' : '+m+' ms '+e1;garde();await dodo(250);return m;}
// Prépare un programme en trois temps, chacun noté : on voit lequel bloque.
const para=gl.getExtension('KHR_parallel_shader_compile');
const attend=async(o,f)=>{if(para)while(!f.call(gl,o,para.COMPLETION_STATUS_KHR))await dodo(30);};
async function programme(nom,v,f){const mk=async(k,x,q)=>{let o;await etape(nom+', '+q+' ('+Math.round(x.length/100)/10+' ko)',async()=>{o=gl.createShader(k);gl.shaderSource(o,x);gl.compileShader(o);await attend(o,gl.getShaderParameter);return gl.getShaderParameter(o,35713)?'':gl.getShaderInfoLog(o);});return o;};
  const a=await mk(35633,'precision highp float;'+v,'points'),b=await mk(35632,f,'couleurs'),p=gl.createProgram();
  await etape(nom+', assemblage',async()=>{gl.attachShader(p,a);gl.attachShader(p,b);gl.linkProgram(p);await attend(p,gl.getProgramParameter);return gl.getProgramParameter(p,35714)?'':gl.getProgramInfoLog(p);});return p;}
const info=x=>{note(x);const d=document.createElement('div');d.className='l';d.textContent=x;li.append(d);};
go.onclick=async()=>{go.hidden=true;$('anc').hidden=true;lignes=[];
  const x=gl.getExtension('WEBGL_debug_renderer_info');info('Puce : '+(x?gl.getParameter(x.UNMASKED_RENDERER_WEBGL):'?')+', images par point : '+gl.getParameter(35660)+', parallèle : '+(para?'oui':'non'));
  await etape('Photos',()=>{upload(tex,img);upload(texW,wideImg);});
  land=await programme('Plage',landVS,landFS);bati=await programme('Maisons',bVS,bFS);trees=await programme('Arbres',tVS,tFS);
  await etape('Dessin plage et ville',()=>draw(40));
  sim=await programme('Calcul des vagues',simVS,simFS);
  sea=await programme('Dessin de la mer',seaVS,seaFS);
  avecMer=true;await etape('Première image avec la mer',()=>draw(40));
  emb=await programme('Embruns',eVS,eFS);
  avecEmb=true;await etape('Première image avec embruns',()=>draw(40.1));
  let som=0;await etape('Vingt images',async()=>{for(let i=0;i<20;i++){const a=performance.now();draw(40.2+i*.05);fin();som+=performance.now()-a;await dodo(40);}});
  const u=Math.round(som/20);info('TERMINÉ : '+u+' ms par image, '+cv.width+' x '+cv.height);$('cp').hidden=false;$('voir').hidden=false;$('voir').scrollIntoView();};
$('voir').onclick=()=>{$('t').hidden=true;$('t').style.display='none';note('Animation lancée');last=null;requestAnimationFrame(loop);};
img.src="__IMG__";''')
open('src.test.html','w').write(s)
exec(open('build.py').read().replace("open('src.html')","open('src.test.html')").replace("'montalivet-3d.html'","'test.html'"))
