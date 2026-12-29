# Curseurs taille et période ; la période compte dans la hauteur au déferlement.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep("uniform float t,H,T,W;\n// WD","uniform float t,H,T,W,HB;\n// WD")
assert s.count('1.85*pow(H,1.12)')>=3; s=s.replace('1.85*pow(H,1.12)','1.28*HB')
rep('(1.05*H+.12)*prof','.76*HB*prof'); rep('2.3*H*amp','1.53*HB*amp',2)
rep("gl.uniform1f(U('H'),H);","gl.uniform1f(U('H'),H);gl.uniform1f(U('HB'),casse(H,T));")
rep("let houle=at(HO,hour)","""// Hauteur au moment de casser (Komar et Gaughan) : 0,39 g^0,2 (T H²)^0,4. À 1,4 m : 1,8 m avec 7 s, 2,1 m avec 11 s, 2,4 m avec 16 s.
const casse=(H,T)=>.6157*Math.pow(T*H*H,.4);
let houle=at(HO,hour)""")
rep("houle=at(HO,shown);periode=at(PE,shown);","const e2=1-Math.exp(-dt/400);houle=essai?houle+(essai[0]-houle)*e2:at(HO,shown);periode=essai?periode+(essai[1]-periode)*e2:at(PE,shown);")
rep('<div id="essai"><button id="jour">','<div id="essai"><b>Taille de la houle</b> <output id="oH"></output><input id="iH" type="range" min="0.2" max="6" step="0.1"><b>Période</b> <output id="oT"></output><input id="iT" type="range" min="4" max="20" step="1"><small id="oC"></small><button id="jour">')
rep("small{color:#9fb1bd}","small{color:#9fb1bd}#oC{display:block;margin:4px 0 14px}")
rep("1795*k+140+'px'","1795*k+330+'px'")
rep("$('ph').textContent=PHR[i];$('vH').textContent=HO[i].toFixed(1).replace('.',',');$('vT').textContent=PE[i];$('kj').textContent=Math.round(1192*HO[i]**2*PE[i]**2/676);",
"chiffres(i);")
rep("let force=Q.get('w')","""// Un curseur bougé : la taille et la période choisies remplacent celles de la journée, jusqu'à ce qu'on la relance.
let essai=Q.get('H')?[+Q.get('H'),+Q.get('T')||11]:null;const vg=(x,n=1)=>x.toFixed(n).replace('.',',');
function chiffres(i){const [h,p]=essai||[HO[i],PE[i]];$('ph').textContent=essai?'Essai : '+vg(h)+' m, '+p+' s':PHR[i];$('vH').textContent=vg(h);$('vT').textContent=p;$('kj').textContent=Math.round(1192*h*h*p*p/676);
 $('oH').textContent=vg(h)+' m';$('oT').textContent=p+' s';$('iH').value=h;$('iT').value=p;$('oC').textContent='Au moment de casser : environ '+vg(.6157*Math.pow(p*h*h,.4))+' m';}
let force=Q.get('w')""")
rep("const lire=x=>{auto=x;","for(const k of['iH','iT'])$(k).oninput=()=>{const h=+$('iH').value,p=+$('iT').value;lire(false);essai=[h,p];chiffres(sel);};\nconst lire=x=>{auto=x;if(x){essai=null;sel=-1;}")
rep("let houle=at(HO,hour),periode=at(PE,hour);","let houle=essai?essai[0]:at(HO,hour),periode=essai?essai[1]:at(PE,hour);")
open('src.html','w').write(s)
