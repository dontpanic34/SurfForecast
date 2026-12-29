# Essai : « Phrases ▸ » sur la carte Motivation fait défiler toutes les phrases (situations et variantes), puis revient à la normale.
s=open('src.html').read()
assert s.count('</body>')==1
s=s.replace('</body>',"""<script>(()=>{const h=document.getElementById('haut'),p1=document.getElementById('ph'),p2=document.getElementById('ph2'),b=document.createElement('button');
b.id='phx';b.style.cssText='position:absolute;left:236px;top:7px;z-index:5;font-weight:700;font-size:20px;font-family:inherit;padding:6px 12px;border-radius:18px;border:1.5px solid #8fdcfb88;background:#08141fd9;color:#8fdcfb;cursor:pointer;white-space:nowrap';h.appendChild(b);
const EX={parfait:[6,'Belles lignes, vagues puissantes · Glassy'],tresbon:[5,'Vagues aux épaules · Offshore léger'],bon:[4,'Vagues taille d’homme · Side-off léger'],correct:[3,'Vagues à la taille · Léger clapot, side-on léger'],
petit:[3,'Petites vagues aux genoux · Glassy'],mou:[3,'Houle courte, vagues molles · Offshore léger'],onshore:[2,'Vagues overhead, puissantes · Onshore fort, mer hachée'],travers:[2,'Vagues overhead · Vent de travers soutenu'],
offshore:[2,'Belles lignes · Offshore fort et rafaleux'],gros:[2,'Vagues double overhead, puissantes · Offshore léger'],tropgros:[1,'Grosse houle, longue période · Side-off modéré'],flat:[1,'Houle quasi inexistante · Glassy'],
tempete:[0,'Houle massive · Onshore violent, mer démontée'],orage:[1,'Vagues overhead · Side-on soutenu, mer hachée'],bof:[1,'Spot abrité de la houle · Offshore léger']};
const L=[];for(const k in EX)for(const t of DITS[k])L.push([EX[k][0],t,EX[k][1]]);
let i=0,avant=null;const O={childList:true,characterData:true,subtree:true},o=new MutationObserver(()=>pose());
function pose(){o.disconnect();b.textContent=i?i+'/'+L.length+' ▸':'Phrases ▸';if(i){const[n,a,c]=L[i-1];if(p1.textContent!==a)p1.textContent=a;if(p2.textContent!==c)p2.textContent=c;if(h.style.getPropertyValue('--n')!==NOTES[n][1])h.style.setProperty('--n',NOTES[n][1]);}
o.observe(p1,O);o.observe(p2,O);o.observe(h,{attributes:true,attributeFilter:['style']});}
for(const n of['pointerdown','pointerup','touchstart'])b.addEventListener(n,e=>e.stopPropagation());
b.onclick=e=>{e.stopPropagation();if(!i)avant=[p1.textContent,p2.textContent,h.style.getPropertyValue('--n')];i=(i+1)%(L.length+1);if(!i){o.disconnect();p1.textContent=avant[0];p2.textContent=avant[1];h.style.setProperty('--n',avant[2]);}pose();};
setTimeout(pose,700);window.nbPhrases=L.length;})();</script></body>""")
open('src.html','w').write(s)
