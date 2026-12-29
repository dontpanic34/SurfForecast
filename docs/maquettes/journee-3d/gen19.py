# Les trois vues de la première maquette 3D : un bouton fait le tour (bord, vague, vue large), la caméra glisse de l'une à l'autre.
s=open('src.html').read()
def rep(a,b):
    global s
    assert s.count(a)==1,(a[:80],s.count(a)); s=s.replace(a,b)
rep("const HC=698,FY=1700/349,eye=[10,7.5,-54],yaw=.06,pitch=Math.atan((S-HC/2)/(HC/2*FY));\nconst MV=(()=>{const f=","const HC=698;let FY=1700/349,eye=[10,7.5,-54],yaw=.06,hor=S,vueN=0,vueK=1,vueD=null;\nconst calcMV=()=>{const pitch=Math.atan((hor-HC/2)/(HC/2*FY)),f=")
rep("M[c*4+r]=x;}return M;})();\nconst ecran","""M[c*4+r]=x;}return M;};let MV=calcMV();
// Bord : debout sur le sable. Vague : dans l'eau, juste devant l'endroit où ça casse. Large : d'en haut, toute la plage.
const VUES=[['Bord',()=>[10,7.5,-54,.06,S,1700/349]],['Vague',()=>{const b=casse(houle,periode);return[10,3.4+.6*b,Math.max(-40,rupture(b,1)-82),.1,S,4.3];}],['Vue large',()=>[120,190,-430,.16,120,2.3]]];
function camera(dt){vueK=Math.min(1,vueK+dt/1100);const c=VUES[vueN][1](),k=vueK*vueK*(3-2*vueK),d=vueD||c,m=c.map((v,i)=>d[i]+(v-d[i])*k);eye=[m[0],m[1],m[2]];yaw=m[3];hor=m[4];FY=m[5];MV=calcMV();$('sky').style.transform='translateY('+(hor-S+(S-hor)*.012).toFixed(1)+'px)';}
const vue=n=>{vueD=[...eye,yaw,hor,FY];vueN=n%3;vueK=Q.has('h')?1:0;$('vue').textContent=VUES[(vueN+1)%3][0];};
const ecran""")
rep("function draw(t){if(!pret)return;const H=houle","let camT=0;function draw(t){if(!pret)return;camera(Math.min(100,(t-camT)*1000));camT=t;const H=houle")
import re
rep('<div id="dos"','<button id="vue" style="position:absolute;right:24px;top:122px;z-index:3;background:#08141faa;color:#fff;border:2px solid #ffffff55;border-radius:30px;padding:10px 22px;font-weight:600;font-size:26px;font-family:inherit">Vague</button><div id="dos"')
rep("const vue=n=>","$('vue').onpointerdown=e=>e.stopPropagation();$('vue').onclick=()=>vue(vueN+1);\nconst vue=n=>")
rep("const comps=T=>","if(Q.has('v'))setTimeout(()=>vue(+Q.get('v')),0);\nconst comps=T=>")
open('src.html','w').write(s)
