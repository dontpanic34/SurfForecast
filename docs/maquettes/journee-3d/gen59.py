# Sur le sable : titres Vent / Houle / Marée, séparateurs, « 78 coef », haute / basse.
# Semaine : toucher un jour change toute la journée affichée (houle, vent, notes, marées, coef).
# Les heures des autres jours sont inventées à partir des chiffres de la semaine ; les coefs aussi.
# Usage (après gen58) : python3 -I gen59.py page.html [...]
import sys
CSS = """<style>
body.bB #bx{grid-template-columns:276px 212px 128px 232px;column-gap:0;row-gap:2px}
.tt{display:none}
body.bB #bx #ex .tt{display:block;grid-row:1;justify-self:center;font-size:24px;line-height:26px;font-weight:700;color:#fff}
body.bB #bx #ex .t1{grid-column:1}body.bB #bx #ex .t2{grid-column:2 / span 2}body.bB #bx #ex .t3{grid-column:4}
body.bB #bx #li>.gw,body.bB #bx #li>.gh,body.bB #bx #li>.gp,body.bB #bx #ex .mr1{grid-row:2}
body.bB #bx #li>.gh{justify-self:end;margin:0 8px 0 0!important}
body.bB #bx #li>.gp{justify-self:start;margin:0!important}
body.bB #bx #ex #raf,body.bB #bx #ex .kw,body.bB #bx #ex .mr2{grid-row:3;margin:0}
body.bB #bx #ex .se,body.bB #bx #ex .mr3{grid-row:4;margin:0}
body.bB #bx #ex .mr1{margin:0}
body.bB #bx #ex .mr1 small{margin:0 0 0 7px}
body.bB #bx #li>.gh::before,body.bB #bx #ex .mr1::before{content:none}
body.bB #bx::before,body.bB #bx::after{content:'';grid-row:1 / span 4;align-self:stretch;width:2px;border-radius:1px;background:#ffffffa6;box-shadow:0 0 4px #0009}
body.bB #bx::before{grid-column:1;justify-self:end}
body.bB #bx::after{grid-column:4;justify-self:start}
#jours{cursor:pointer}
</style>"""
JOUR = r"""
/* ---- Choix du jour dans la semaine ---- */
const COEFS=[78,71,64,58,55,57,62],VJ=[null,[15,150],[28,95],[34,110],[19,150],[10,250],[6,265]];
let tiersAuj=null,baseJ=null;
function choisirJour(k){
 const A={HO,PE,wind,gust,from,dir,NI,cover,rain,orage};
 if(!baseJ){tiersAuj=tiers();baseJ={MAR:MAR.map(m=>[...m])};for(const n in A)baseJ[n]=[...A[n]];}
 JS=k;essai=null;
 if(!k){for(const n in A)A[n].forEach((_,i)=>A[n][i]=baseJ[n][i]);MAR.splice(0,MAR.length,...baseJ.MAR.map(m=>[...m]));}
 else{const w=+JOURS[k][1].replace(',','.'),[v,d]=VJ[k],n3=JOURS[k][2],jourL=SET-RISE;
  for(let i=0;i<N;i++){const o=Math.sin((i+k*3)/24*6.28);
   HO[i]=+(w*(1+.07*o)).toFixed(1);PE[i]=PJ[k];wind[i]=Math.max(3,Math.round(v*(1+.18*Math.sin((i-8)/24*6.28))));gust[i]=Math.round(wind[i]*1.5);
   dir[i]=d;from[i]=(d+180)%360;NI[i]=n3[Math.max(0,Math.min(2,Math.floor((i+.5-RISE)/jourL*3)))];if(i+.5<RISE||i+.5>SET)NI[i]=Math.min(3,NI[i]);cover[i]=v>25?88:v>12?45:12;rain[i]=0;orage[i]=0;}
  /* une marée toutes les 6 h 12 environ, à la suite de celles d'aujourd'hui */
  const L=[];for(let n=-6;n<40;n++){const t=27.8+6.21*n-24*k;if(t<-7||t>31)continue;const m=Math.round(t*60);L.push([t,((n%2)+2)%2,t>=0&&t<24?Math.floor(m/60)+':'+String(m%60).padStart(2,'0'):'']);}
  MAR.splice(0,MAR.length,...L);}
 sw=faitSw();TD=faitTD();vents();M.vise();sel=-1;ui();}
$('jours').addEventListener('click',e=>{const r=$('jours').getBoundingClientRect(),k=Math.max(0,Math.min(6,Math.floor(((e.clientX-r.left)/r.width*868-6)/856*7)));if(k!==JS)choisirJour(k);});
if(Q.has('js'))setTimeout(()=>choisirJour(+Q.get('js')),0);
"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'choisirJour' not in h, f + ' : déjà fait'
    h = remplace(h, '<div id="bx"><div id="ex">', '<div id="bx"><div id="ex"><span class="tt t1">Vent</span><span class="tt t2">Houle</span><span class="tt t3">Marée</span>')
    h = remplace(h, '<small>coef</small><b>78</b>', '<b id="cof">78</b><small>coef</small>')
    h = remplace(h, "(m[1]?'pleine':'basse')", "(m[1]?'haute':'basse')")
    h = remplace(h, "function chiffres(i){", "function chiffres(i){$('cof').textContent=COEFS[JS];")
    h = remplace(h, "'Coef. 78'", "'Coef. '+COEFS[JS]")
    h = remplace(h, "const HO0=" if "const HO0=" in h else "let RISE=8.7", "let JS=0; // jour choisi dans la semaine, 0 = aujourd'hui\nlet RISE=8.7")
    h = remplace(h, 'r="${k?4:8}" fill="${k?\'#38bdf8\':\'#9be0ff\'}"', 'r="${k!==JS?4:8}" fill="${k!==JS?\'#38bdf8\':\'#9be0ff\'}"')
    h = remplace(h, """`<div class="${k?'':'on'}">""", """`<div class="${k!==JS?'':'on'}">""")
    h = remplace(h, "(t||tiers()).map", "(t||(JS&&tiersAuj)||tiers()).map")
    h = remplace(h, "for(const k of[4,mx,N-2])if(Math.abs(X(k)-x)>80)", "for(const k of[4,mx,N-2])if(Math.abs(X(k)-x)>80&&(k===mx||Math.abs(X(k)-X(mx))>90))")
    # le point vert « maintenant » n'existe qu'aujourd'hui
    h = remplace(h, "g.push(`<circle cx=\"${X(10.68)}\"", "if(!JS)g.push(`<circle cx=\"${X(10.68)}\"")
    h = remplace(h, "$('beau').onclick=()=>jour(j+1);", "$('beau').onclick=()=>{if(JS)choisirJour(0);jour(j+1);};")
    h = remplace(h, "return{draw,demarre,choisis,", "return{draw,demarre,choisis,vise,")
    a = "// La mer à chaque image, le ciel une image sur deux."
    h = remplace(h, a, JOUR + a)
    # COEFS est lu dès le premier affichage : déclaré avec le jour choisi
    h = remplace(h, "const COEFS=[78,71,64,58,55,57,62],VJ=", "const VJ=")
    h = remplace(h, "let JS=0; //", "const COEFS=[78,71,64,58,55,57,62];let JS=0; //")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
