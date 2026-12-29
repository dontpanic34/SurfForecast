# Les phrases du propriétaire (29 décembre) : ligne 1 = le ressenti, avec humour ; ligne 2 = ce qu'on trouve à la plage (houle · vent), sans chiffres.
# phrase(...) porte toutes les règles : c'est elle qu'il faudra porter en Kotlin.
s=open('src.html').read()
i=s.index('function phrase({');j=s.index("// Pour l'essai seulement",i)
s=s[:i]+r'''// n : note (0 Mauvais … 6 Parfait, 2 = à part). r : ce qui pèse le plus. f : force de cette gêne (0 à 3). jour : choisit la variante, fixe toute la journée.
const DITS={parfait:["C'est calé, fonce !","C'est le jour, fonce !"],tresbon:["Y a bon, c'est bien propre !","Y a bon, file à l'eau !"],bon:["Y a de quoi s'amuser !","Y a moyen de se faire plaisir !"],
 correct:["Ça se tente !","Ça peut le faire !"],petit:["Sors la grosse planche !","Jour de longboard !"],mou:["Va falloir pomper un peu !","Va falloir pomper !"],flat:["Va pêcher !","Sors la canne à pêche !"],
 onshore:["Y a de la taille, mais c'est le chantier !"],travers:["Dommage pour le vent !"],offshore:["C'est propre, mais ça souffle !"],gros:["Ça envoie du lourd !"],tropgros:["Ça risque d'être chaud pour toi !"],
 tempete:["Aujourd'hui, c'est canapé !"],orage:["Orage, reste au sec !"],bof:["Pas terrible aujourd'hui"]};
function phrase({n,r,f,h,p,v,g,t,orage,jour=0}){
 const calme=v<5,bord=auBord(h,p),propre=calme||t==='offshore',tempete=g>=90;
 const gene=(r==='vent'||(r==='petit'&&f>0))&&n<4&&f>=0;
 const cle=tempete?'tempete':orage?'orage':r==='flat'?'flat':r==='massif'||r==='tropgros'?'tropgros':
  r==='creux'||r==='gros'?(t==='onshore'&&v>=14?'onshore':'gros'):
  gene&&t==='offshore'?'offshore':gene&&(t==='onshore'||t==='side-on'&&f>=2)&&bord>=1.1?'onshore':gene?'travers':
  r==='petit'?'petit':r==='courte'?'mou':n===6?'parfait':n===5?(propre?'tresbon':'bon'):n===4?'bon':n===3?'correct':'bof';
 const l1=DITS[cle][jour%DITS[cle].length];
 const corps=CORPS.find(c=>bord<c[0]),mot=corps?corps[1]:'énormes';
 const caract=p<8?', molles':p>=12&&bord>=1.1&&bord<2.5?', puissantes':'';
 let vague=h<.4?'Houle quasi inexistante':tempete||r==='massif'?'Houle massive':cle==='tropgros'?(p>=12?'Grosse houle, longue période':'Grosse houle'):
  r==='abrite'?'Spot abrité de la houle':r==='travers'?'Houle mal orientée pour le spot':r==='courte'?'Houle courte, vagues molles':
  bord<.8?'Petites vagues '+mot:n===6&&p>=12&&propre?'Belles lignes, vagues puissantes':r==='vent'&&t==='offshore'&&p>=12?'Belles lignes':'Vagues '+mot+caract;
 const nom={offshore:'Offshore',onshore:'Onshore','side-off':'Side-off','side-on':'Side-on',travers:'Vent de travers'}[t];
 const force=v<12?' léger':v<20?' modéré':v<30?' soutenu':v<45?' fort':t==='onshore'?' violent':' très fort';
 let vent=calme?'Glassy':nom+force;
 const rafales=!calme&&(r==='rafales'||g-v>=15);
 if(rafales)vent+=v>=30?' et rafaleux':', rafales';
 if(r==='clapot')vent=(f>0?'Gros clapot, ':'Léger clapot, ')+(calme?'glassy':vent.charAt(0).toLowerCase()+vent.slice(1));
 else if(r==='avant')vent+=', mer encore agitée';
 else if(!calme&&!rafales&&(t==='onshore'||t==='side-on'))vent+=v>=45?', mer démontée':v>=20?', mer hachée':'';
 if(tempete&&!calme)vent=nom+(t==='onshore'?' violent, mer démontée':' très fort et rafaleux');
 let l2=vague+' · '+vent;
 if(l2.length>50)l2=l2.replace(', mer hachée','').replace(', mer démontée','');
 if(l2.length>50)l2=l2.replace(', puissantes','').replace(' pour le spot','').replace(', longue période','').replace('Belles lignes, vagues puissantes','Belles lignes');
 // Dernier recours, pour tenir sur une ligne : on enlève les précisions, jamais la taille ni le type de vent.
 if(l2.length>62)l2=l2.replace(' et rafaleux','').replace(', rafales','').replace('mer encore agitée','mer agitée').replace(', molles','');
 if(l2.length>62)l2=l2.replace(/ (léger|modéré|soutenu|fort|violent|très fort)(?=,|$)/,'');
 return[l1,l2];}
'''+s[j:]
a="const dit=(n,h,p,v,g,t,o)=>{const[r,f]=raison(n,h,p,v,g,t);return phrase({n,r,f,h,p,v,g,t,orage:o});};"
assert s.count(a)==1
s=s.replace(a,"const dit=(n,h,p,v,g,t,o)=>{const[r,f]=raison(n,h,p,v,g,t);return phrase({n,r,f,h,p,v,g,t,orage:o,jour:+Q.get('jj')||0});};")
open('src.html','w').write(s)
