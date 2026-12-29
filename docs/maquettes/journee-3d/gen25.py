# Trois villes vues du ciel : Montalivet, Soulac, Le Verdon (photo IGN redressée sur 1,8 km, relief, bâtiments, arbres), choisies par les onglets.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:90],s.count(a)); s=s.replace(a,b)
def entre(a,b,c):
    global s
    i=s.index(a);j=s.index(b,i);s=s[:i]+c+s[j:]
# --- La photo couvre 1800 x 550 m ---
entre("  vec3 c=P.y>-60.?","  c*=vec3(.93,.91,.88);","""  vec3 c=P.y>-60.?vec3(.66,.58,.46):vec3(.20,.24,.17);
  vec2 ud=vec2((900.-P.x)/1800., (100.-P.y)/550.);
  float near=(1.-smoothstep(840.,898.,abs(P.x)))*smoothstep(-448.,-430.,P.y);
  if(near>0.) c=mix(c, texture2D(img,clamp(ud,0.,1.)).rgb, near);
""")
# --- Une ville se charge et se remplace ---
rep("const G=__GEO__;","")
i=s.index("const gx=i16(G.grid)");j=s.index("tn=tP.length/3",i)+len("tn=tP.length/3")
while s[j] in ';\n': j+=1
s=s[:i]+"""let landG=null,terr,bpos,bsh,bn=0,tpos,tcol,tn=0;
function ville(G,im){if(landG)for(const b of[landG.vb,landG.ub,landG.gb,landG.ib,terr,bpos,bsh,tpos,tcol])gl.deleteBuffer(b);
 const gx=i16(G.grid),bP=i16(G.bpos),tP=i16(G.tpos);landG=grid(Array.from(gx.slice(0,G.nx),v=>v/10),Array.from(gx.slice(G.nx),v=>v/10));
 terr=buf(Float32Array.from(i16(G.terr),v=>v/100));bpos=buf(Float32Array.from(bP,v=>v/10));bsh=buf(Float32Array.from(bytes(G.bsh),v=>v/255));bn=bP.length/3;
 tpos=buf(Float32Array.from(tP,v=>v/10));tcol=buf(bytes(G.tcol));tn=tP.length/3;upload(tex,im);cx=vx=0;$('ln').textContent=G.nom;}
"""+s[j:]
rep("const LIM=600,","const LIM=550,")
rep('<i id="lg">‹ </i>Montalivet<i id="ld">','<i id="lg">‹ </i><span id="ln"></span><i id="ld">')
entre("await pas('photo de la plage'","await pas('plage',","")
rep("await pas('calcul des vagues'","await pas('ville',()=>{});await choisis(Q.get('ville')||'montalivet');await pas('calcul des vagues'")
rep("async function demarre(){","""let villeK=null;async function choisis(k){villeK=k;const V=VILLES[k],im=new Image();await new Promise(r=>{im.onload=r;im.src=V.img;});if(villeK!==k)return;FA=V.face;vise();vents();ville(V,im);
 document.querySelectorAll('#tabs b').forEach(b=>b.className=b.dataset.k===k?'on':'');}
async function demarre(){""")
rep("return{draw,demarre,","return{draw,demarre,choisis,")
# --- L'orientation de chaque plage sert au vent, aux embruns et à la pluie ---
rep("let auto=!Q.has('h'),juin=false;","let FA=270;let auto=!Q.has('h'),juin=false;")
rep("cote=278,ec=(dir[i]-cote)","ec=(dir[i]-FA)")
rep("const DV=dir.map(","let DV;const vise=()=>DV=dir.map(")
rep("[Math.cos((D-8)*r),Math.cos((D-98)*r)];});","[Math.cos((D-FA+270)*r),Math.cos((D-FA+180)*r)];});vise();")
rep("r=dir[i]*Math.PI/180;vx[i]=v*Math.cos(r);vz[i]=-v*Math.sin(r);","r=(dir[i]-FA)*Math.PI/180;vx[i]=v*Math.sin(r);vz[i]=v*Math.cos(r);")
# --- Onglets ---
rep('<div id="card">','<div id="tabs"><b data-k="montalivet">Montalivet</b><b data-k="soulac">Soulac</b><b data-k="verdon">Le Verdon</b></div><div id="card">')
rep('</style></head>','''#tabs{left:112px;top:0;width:616px;height:64px;background:#0d1b23;display:flex;gap:12px;align-items:center;justify-content:center}#tabs b{font-size:27px;font-weight:600;color:#8fa3ad;background:#1b323c;border-radius:30px;padding:10px 26px;line-height:32px;white-space:nowrap}#tabs b.on{background:#7cc3ec;color:#0c1b24;font-weight:700}
</style></head>''')
rep("cv.addEventListener('webglcontextlost',e=>e.preventDefault());","cv.addEventListener('webglcontextlost',e=>e.preventDefault());\ndocument.querySelectorAll('#tabs b').forEach(b=>b.onclick=()=>M.choisis(b.dataset.k));")
rep("<script>","<script>const VILLES=__VILLES__;",s.count("<script>"))
open('src.html','w').write(s)
