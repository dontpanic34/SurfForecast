# Ajoute la plage 3D (photo et relief IGN) et une journée simulée très changeante.
import sys
s=open('src.html').read(); v=open(sys.argv[1]).read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
def cut(a,b,t=v):
    i=t.index(a); return t[i:t.index(b,i)]
# --- la journée ---
a=s.index("const cover=["); b=s.index("const RISE=",a)
s=s[:a]+"""// Journée inventée pour l'essai : nuit claire, matin parfait, la houle grossit, coup de vent et pluie, puis éclaircie le soir.
const cover=[5,5,10,15,20,12,10,25,45,70,95,100,100,85,50,35,20,8],
 rain=[0,0,0,0,0,0,0,0,0,0,.3,.7,1,.3,0,0,0,0],
 wind=[6,7,8,8,9,8,6,5,12,20,32,45,52,40,28,18,10,7], from=[100,100,95,95,100,100,110,130,180,215,235,260,270,300,315,350,40,90], dir=from.map(d=>(d+180)%360),
 gust=[9,10,12,12,13,12,9,8,18,31,48,66,78,62,43,27,15,10], temp=[6,6,5,5,6,8,11,13,14,14,12,11,10,10,9,9,8,7], uv=[0,0,0,0,0,1,1,1,1,1,0,0,0,0,0,0,0,0],
 HO=[1,1,1,1.1,1.2,1.4,1.8,2.2,2.6,2.9,3.3,3.9,4.4,4.3,4,3.6,3.1,2.8], PE=[9,9,9,9,10,11,13,14,14,13,12,12,12,12,12,12,13,13],
 NI=[3,3,3,3,3,4,5,6,3,3,1,0,0,1,2,2,2,2],
 PHR=['Trop petit pour bien marcher','Trop petit pour bien marcher','Trop petit pour bien marcher','Trop petit pour bien marcher','Trop petit pour bien marcher','Bonne taille, vent propre','Très bon : bonne taille, vent propre','Conditions parfaites, fonce !','Léger vent de travers','Le side-on gêne un peu','Le side-on abîme la vague','Onshore fort, ça ferme','Onshore très fort, mer démontée','Side-on fort, ça ferme','Gros, avec du vent de travers','Gros, avec du vent de travers','Gros, creux et puissant','Gros, creux et puissant'];
const wcol=k=>wind[k]<=10?'#ffd83b':wind[k]<=20?'#ff9a1f':'#ff5a55';
"""+s[b:]
rep("const wc=[0,5,6,7].includes(i)?'#ffd83b':'#ff9a1f';","const wc=wcol(i);")
rep("const c=[0,5,6,7].includes(k)?'#ffd83b':'#ff9a1f',s=k===i","const c=wcol(k),s=k===i")
rep("$('mU').textContent='UV '+uv[i];","$('mU').textContent='UV '+uv[i];note(NI[i]);$('ph').textContent=PHR[i];$('vH').textContent=HO[i].toFixed(1).replace('.',',');$('vT').textContent=PE[i];$('kj').textContent=Math.round(1192*HO[i]**2*PE[i]**2/676);")
# courbe de houle : 1 m à 5 m, chaque tronçon à la couleur de sa note
rep("const sw=[[14,S+4],[200,S+4],[380,S+6],[560,S+9],[760,S+14],[882,S+21]], swell=smooth(sw);","const Y=h=>S-8-(h-1)*14,sw=[[14,Y(HO[0])],...HO.map((h,k)=>[X(H0+k),Y(h)]),[882,Y(HO[N-1])]];")
a=s.index(' g.push(`<path d="${swell}" fill="none" stroke="#1b2a30"'); b=s.index('\n',a)
s=s[:a]+""" const seg=[];for(let k=0;k<sw.length-1;k++){const [ax,ay]=sw[k],[cx,cy]=sw[k+1],m=(ax+cx)/2;seg.push([`M${ax},${ay}C${m},${ay} ${m},${cy} ${cx},${cy}`,ax,cx,k]);}
 g.push(seg.map(q=>`<path d="${q[0]}" fill="none" stroke="#0c171d" stroke-width="11" stroke-linecap="round"/>`).join(''));
 const cn=k=>`rgb(${NOTES[NI[Math.max(0,Math.min(N-1,k))]][1]})`;
 g.push('<defs>'+seg.map(q=>`<linearGradient id="q${q[3]}" gradientUnits="userSpaceOnUse" x1="${q[1]}" x2="${q[2]}" y1="0" y2="0"><stop offset="0" stop-color="${cn(q[3]-1)}"/><stop offset="1" stop-color="${cn(q[3])}"/></linearGradient>`).join('')+'</defs>'+seg.map(q=>`<path d="${q[0]}" fill="none" stroke="url(#q${q[3]})" stroke-width="6" stroke-linecap="round"/>`).join(''));"""+s[b:]
rep("T(22,S-6,'2',23,'start');T(22,S+66,'1',23,'start');","T(20,Y(1)+30,'1 m',21,'start');T(20,Y(4)+2,'4 m',21,'start');")
# notes déclarées avant l'affichage
a=s.index("let noteC="); b=s.index("NOTES.forEach(",a); bloc=s[a:b]; c=s.index('\n',b); s=s[:a]+s[c+1:]
i=s.index("let force="); s=s[:i]+bloc+s[i:]
rep(";[...$('notes').children].forEach((b,k)=>b.className=k===i?'on':'');","; ")
# commandes d'essai : lecture de la journée
a=s.index('<div id="essai">'); b=s.index('<script>',a)
s=s[:a]+'<div id="essai"><button id="jour">Pause</button><small>Journée inventée pour l\'essai, elle défile toute seule. Fais glisser ton doigt sur l\'image pour choisir l\'heure.</small></div>'+s[b:]
rep('#essai input{','#jour{display:block;width:100%;background:#7cc3ec;color:#08141f;border:0;border-radius:14px;padding:13px;font:600 17px Inter,Roboto,sans-serif;margin-bottom:10px}#essai input{')
a=s.index("$('iW').oninput"); b=s.index('\n',a); s=s[:a]+"""let auto=!Q.has('h');const lire=x=>{auto=x;$('jour').textContent=x?'Pause':'Faire défiler la journée';};
$('jour').onclick=()=>{if(!auto&&hour>=H0+N-1.05)hour=H0;lire(!auto);};lire(auto);"""+s[b:]
rep("card.onpointerdown=e=>{down=true;","card.onpointerdown=e=>{lire(false);down=true;")
a=s.index("let houle=2,"); b=s.index("let off=",a); s=s[:a]+"let houle=at(HO,hour),periode=at(PE,hour);const vents1=wind.slice();\n"+s[b:]
rep("houle+=(houleV-houle)*e;periode+=(periodeV-periode)*e;","houle=at(HO,shown);periode=at(PE,shown);if(auto){hour+=dt/2600;if(hour>=H0+N-1)hour=H0;ui();}")
rep("let hour=+Q.get('h')||11","let hour=+Q.get('h')||9")
rep("1795*k+370+'px'","1795*k+140+'px'")
# --- la plage ---
PH=cut('const PHOTO=`','const landFS')
i=PH.index("  vec2 uw="); j=PH.index("  vec2 ud=",i); PH=PH[:i]+"  vec3 c=P.y>-60.?vec3(.66,.58,.46):vec3(.30,.33,.24);\n"+PH[j:]
PH=PH.replace("uniform sampler2D img,wide;","uniform sampler2D img;uniform vec3 JR;").replace("  if(u<0.||u>1.||uw.y>1.) c=vec3(.19,.22,.17);\n","").replace("  float u=(2000.-P.x)/4000.;\n","").replace("  return c;","  return c*JR;")
rep("// Embruns : chaque",cut('const landVS=','const PHOTO=')+PH+cut('const landFS=','// Embruns : chaque').replace('vec3(.91,.87,.80)*S','vec3(.91,.87,.80)*S*JR').replace("const tFS",'const tFS_')+"// Embruns : chaque")
rep("gl_FragColor=vec4(C,1.);}`;","gl_FragColor=vec4(C*JR,1.);}`;"); rep("varying vec3 C;void main(){gl_FragColor","varying vec3 C;uniform vec3 JR;void main(){gl_FragColor")
rep("const EN=24000",cut('const G=__GEO__','const buf=d=>').rstrip()+'\n'+cut('const gx=','const EN=')+"const img=new Image(),tex=gl.createTexture();\n"+cut('function upload(','let loaded')+"const EN=24000")
rep("let sea,emb,sim,pin","let sea,emb,sim,pin,land,bati,trees")
rep("eye=[0,19,-4],yaw=.10","eye=[10,7.5,-47],yaw=.06"); rep("1/Math.tan(52*Math.PI/360),eye","1.7/Math.tan(52*Math.PI/360),eye")
rep("pose(225,150),pose(645,185)","pose(225,78),pose(645,98)")
rep(" gl.viewport(0,0,w,h);gl.enable(2929);gl.enable(3042);",""" gl.viewport(0,0,w,h);gl.enable(2929);gl.disable(3042);
 const attr=(p,n,b,size,type=5126,normed=false)=>{const l=gl.getAttribLocation(p,n);gl.enableVertexAttribArray(l);gl.bindBuffer(34962,b);gl.vertexAttribPointer(l,size,type,normed,0,0);},sol=p=>{clean();const U=reg(p,nearG);gl.activeTexture(33984);gl.bindTexture(3553,tex);gl.uniform1i(U('img'),0);};
 sol(land);attr(land,'a',landG.vb,2);attr(land,'h',terr,1);gl.bindBuffer(34963,landG.ib);gl.drawElements(4,landG.n,5123,0);
 sol(bati);attr(bati,'a',bpos,3);attr(bati,'s',bsh,1);gl.drawArrays(4,0,bn);
 sol(trees);attr(trees,'a',tpos,3);attr(trees,'c',tcol,3,5121,true);gl.drawArrays(4,0,tn);
 gl.enable(3042);""")
# hauteur au bord : les petites et moyennes houles se dressaient trop peu à l'image
s=s.replace('1.05*pow(H,1.5)','1.85*pow(H,1.12)'); rep('(.7*H+.12)*prof','(1.05*H+.12)*prof')
rep("await pas('calcul des vagues'","await pas('photo de la plage',()=>{});await new Promise(r=>{img.onload=r;img.src='__IMG__';});upload(tex,img);await pas('plage',()=>{land=prog(landVS,landFS);bati=prog(bVS,bFS);trees=prog(tVS,tFS);});await pas('calcul des vagues'")
rep("'journalRepere'","'journalJournee'",2)
rep("<title>Houle et vent posés dans le décor</title>","<title>Montalivet, une journée qui change</title>")
s=s.replace("const tFS_","const tFS")
open('src.html','w').write(s)
