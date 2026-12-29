# Zoom à deux doigts : une seule glissade, de la vue du ciel à la vague en passant par le bord. Le bouton dit la vue où l'on est.
import re
s=open('src.html').read()
def rep(a,b):
    global s
    assert s.count(a)==1,(a[:80],s.count(a)); s=s.replace(a,b)
rep("hor=S,vueN=0,vueK=1,vueD=null;","hor=S,zc=1,za=1;")
a=s.index("const VUES=[['Bord'");b=s.index("const ecran=(x,z)")
s=s[:a]+"""const VUES=[['Vue du ciel',()=>[120,190,-430,.16,120,2.3]],['Bord',()=>[10,7.5,-54,.06,S,1700/349]],['Vague',()=>{const b=casse(houle,periode);return[10,3.4+.6*b,Math.max(-40,rupture(b,1)-82),.1,S,4.3];}]];
// zc : zoom affiché (0 = ciel, 1 = bord, 2 = vague), za : zoom demandé. En descendant du ciel, on dépasse d'abord la ville, puis on perd de la hauteur : jamais à travers un immeuble.
let nomV=-1;
function camera(dt){zc=Q.has('h')?za:zc+(za-zc)*(1-Math.exp(-dt/140));if(Math.abs(za-zc)<.0005)zc=za;
 const i=Math.min(1,Math.floor(zc)),k=zc-i,a=VUES[i][1](),b=VUES[i+1][1](),e=i?k:1-Math.pow(1-k,2.5),m=a.map((v,j)=>j===5?v*Math.pow(b[j]/v,k):v+(b[j]-v)*(j===0||j===2?e:k));
 eye=[m[0],m[1],m[2]];yaw=m[3];hor=m[4];FY=m[5];MV=calcMV();$('sky').style.transform='translateY('+(hor-S+(S-hor)*.012).toFixed(1)+'px)';
 const n=Math.round(za);if(n!==nomV){nomV=n;$('vue').textContent=VUES[n][0];}}
const zoomer=v=>{za=Math.min(2,Math.max(0,v));};
$('vue').onpointerdown=e=>e.stopPropagation();$('vue').onclick=()=>zoomer((Math.round(za)+1)%3);
{let d0=0,z0=1;const ec=e=>Math.max(20,Math.hypot(e.touches[0].clientX-e.touches[1].clientX,e.touches[0].clientY-e.touches[1].clientY));
 card.addEventListener('touchstart',e=>{if(e.touches.length===2){e.preventDefault();d0=ec(e);z0=za;pince();}},{passive:false});
 card.addEventListener('touchmove',e=>{if(e.touches.length>1&&d0){e.preventDefault();zoomer(z0+Math.log2(ec(e)/d0)*.9);}},{passive:false});
 for(const n of['touchend','touchcancel'])card.addEventListener(n,e=>{if(e.touches.length<2)d0=0;});
 card.addEventListener('wheel',e=>{e.preventDefault();zoomer(za-e.deltaY*.0015);},{passive:false});}
if(Q.has('v'))za=+Q.get('v');
"""+s[b:]
rep("if(Q.has('v'))setTimeout(()=>vue(+Q.get('v')),0);\n","")
rep(">Vague</button>",">Bord</button>")
# Le premier doigt d'un pincement ne doit ni changer l'heure ni arrêter la journée.
rep("card.onpointerdown=e=>{lire(false);down=true;card.setPointerCapture(e.pointerId);move(e)};","let avant=null;const pince=()=>{down=false;if(avant){const a=avant;avant=null;lire(a[1]);hour=a[0];essai=a[2];sel=-1;ui();}};\ncard.onpointerdown=e=>{if(!e.isPrimary)return;avant=[hour,auto,essai];lire(false);down=true;card.setPointerCapture(e.pointerId);move(e)};")
open('src.html','w').write(s)
