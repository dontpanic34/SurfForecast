# Les phrases : ligne 1 (en gros) = le verdict et ce que donnent la vague et le vent ensemble ; ligne 2 = la vague, puis le vent.
# phrase(...) porte toutes les règles et ne dépend de rien d'autre : c'est elle qu'il faudra porter en Kotlin.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep('<div id="vent"></div>','<div class="ph2" id="ph2"></div><div id="vent"></div>')
rep('.ph{left:16px;','.ph2{left:16px;top:112px;font-size:27px;line-height:32px;font-weight:600;color:#fff}.ph{left:16px;')
rep('right:24px;top:122px','right:24px;top:158px')
i=s.index(" PHR=['Trop petit");j=s.index("];",i)
assert s[i-1]=='\n' and s[i-2]==','
s=s[:i-2]+s[j+1:]
i=s.index("// Règle simplifiée pour l'essai");j=s.index("function chiffres(i)")
s=s[:i]+r'''// D'où vient le vent par rapport à la plage : mêmes angles que l'appli (windCategoryFromDegrees).
const typeVent=(de,face)=>{const d=Math.abs(((de-face)%360+540)%360-180);return d>=135?'offshore':d<=45?'onshore':d>102?'side-off':d<78?'side-on':'travers';};
// Hauteur au bord et repère du corps : formule et mots de SwellAtShore.kt (plage douce, 1,3 m à 14 s = 1,6 m).
const auBord=(h,p)=>1.6*Math.pow(p*h*h/(14*1.69),.4);
const CORPS=[[.3,'aux chevilles'],[.6,'aux genoux'],[.8,'à la taille'],[1.1,'à la poitrine'],[1.35,'aux épaules'],[1.7,'taille d\'homme'],[2.5,'overhead'],[3.5,'double overhead']];
// n : note (0 Mauvais, 1 Médiocre, 2 à part, 3 Correct, 4 Bon, 5 Très bon, 6 Parfait). r : ce qui pèse le plus ('' : rien).
// f : force de cette gêne, 0 un peu, 1 nettement, 2 fort, 3 très fort. h, p : houle au large. v : vent ressenti (km/h). g : rafales. t : type de vent.
function phrase({n,r,f,h,p,v,g,t,orage}){
 const calme=v<5, bord=auBord(h,p), V=['Mauvais','Médiocre','Engagé','Correct','Bon','Très bon','Parfait'][n]+' : ';
 const parVent={
  offshore:['l\'offshore creuse la vague','creux, take-off plus dur','offshore trop fort, dur de partir','l\'offshore bloque les vagues'],
  autre:['vagues un peu ridées',n>=4?'le vent gêne un peu':'le vent abîme la vague','le vent est fort, ça ferme','mer démontée']};
 const rien=calme?'vagues bien lisses':t==='offshore'?'vagues propres et bien tenues':'vagues propres';
 const l1=
  g>=90?'Tempête, reste chez toi !':
  orage?'Orage, sors de l\'eau':
  r==='flat'?'Flat, va pêcher !':
  r==='massif'?'Massif, sors le jet !':
  r==='tropgros'?'Trop gros pour toi, à voir sur place':
  r==='abrite'?'Abrité : le spot ne prend pas la houle':
  r==='petit'?'Trop petit'+(f>0?', et le vent s\'en mêle':calme||t==='offshore'?', mais c\'est propre':' pour toi'):
  r==='creux'?V+'gros, creux et puissant':
  r==='gros'?V+(t==='onshore'?'gros, adouci par l\'onshore':'gros, avec du vent de travers'):
  r==='taille'?V+(f>0?'trop petit pour bien marcher':'un peu juste en taille'):
  r==='vent'?V+parVent[t==='offshore'?t:'autre'][f]:
  r==='rafales'?V+(f>0?'les rafales hachent la vague':'quelques rafales gênent'):
  r==='clapot'?V+(f>0?'gros clapot, mer hachée':'un peu de clapot'):
  r==='courte'?V+(f>0?'houle courte, vagues molles':'houle un peu courte'):
  r==='travers'?V+'houle mal orientée pour le spot':
  r==='avant'?V+'mer agitée par le vent d\'avant':
  n===6?V+(calme?'mer lisse':'belles lignes')+', fonce !':V+(n===5&&p>=12?'belles lignes, ':'')+(n===5&&p>=12?(calme?'mer lisse':'mer propre'):rien);
 const corps=CORPS.find(c=>bord<c[0]);
 const caract=r==='creux'||r==='courte'?'':p<8?', molles':p>=12&&bord>=1.1&&bord<2.5?(t==='offshore'&&v>=10?', creuses':', puissantes'):'';
 const vague=h<.4?'Presque pas de vagues':'Vagues '+(corps?corps[1]:'énormes')+caract;
 const nom={offshore:'Offshore',onshore:'Onshore','side-off':'Side-off','side-on':'Side-on',travers:'Vent de travers'}[t];
 const vent=calme?'Glassy':nom+(v<12?' léger':v<20?' modéré':v<30?' soutenu':v<45?' fort':' très fort')+(g-v>=15&&r!=='rafales'?', rafales':'');
 const l2=vague+' · '+vent;return[l1,l2.length>52?l2.replace(', rafales',''):l2];} // une ligne de téléphone : 52 signes

// Pour l'essai seulement : l'appli connaît déjà ce qui pèse (whyFor) ; ici on le devine avec des seuils simples.
const forceVent=(v,t)=>{const q=t==='offshore'?[25,35,50,65]:t==='onshore'||t==='side-on'?[8,14,24,45]:[10,18,28,48];return q.filter(x=>v>=x).length-1;};
function raison(n,h,p,v,g,t){const f=forceVent(v,t);
 if(h<.4)return['flat',0];if(h>=5.5)return['massif',0];if(h>4.5)return['tropgros',0];if(n===2)return t==='offshore'||v<5?['creux',0]:['gros',0];
 if(h<.8)return['petit',f];if(p<7)return['courte',1];if(f>=0)return['vent',f];if(g-v>=18)return['rafales',g-v>=28?1:0];
 return n===3&&h<1.5?['taille',h<1.15?1:0]:['',0];}
// Curseurs d'essai : une note simple, la taille d'abord, puis le vent de l'heure (l'appli a son vrai calcul).
function noteEssai(h,p,v,t){const f=forceVent(v,t);if(h<.8)return 1;if(h>4.5)return 2;if(f>=2)return f>2?0:1;if(p<7)return 1;if(f>=0&&h<=2.6)return f?3:4;if(h>2.6)return 2;if(h<1.1)return 3;
 return p>=13&&h>=1.6?(t==='offshore'||v<5?6:5):4;}
const dit=(n,h,p,v,g,t,o)=>{const[r,f]=raison(n,h,p,v,g,t);return phrase({n,r,f,h,p,v,g,t,orage:o});};
'''+s[j:]
rep("if(essai){const e=phraseEssai(h,p,i);note(e[0]);$('ph').textContent=e[1];}else $('ph').textContent=PHR[i];",
 "{const v=Math.round(wv(i)+.35*Math.max(0,gust[i]-wv(i))),t=typeVent(from[i],FA),n=essai?noteEssai(h,p,v,t):NI[i];if(essai)note(n);[$('ph').textContent,$('ph2').textContent]=dit(n,h,p,v,gust[i],t,orage[i]);}")
rep("NI,PHR,orage}","NI,orage}")
i=s.index("NI[i]=0;PHR[i]=");j=s.index("}}]];let j=0;",i);s=s[:i]+"NI[i]=0;"+s[j:]
rep("FA=V.face;","FA=V.face;sel=-1;ui();")
open('src.html','w').write(s)
