# La marée dans la scène : la mer avance et se retire sur la plage. Dans le tableau, une ligne fine.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep("const wcol=k=>","""// Marée : heures des pleines et basses mers, niveau de 0 (basse) à 1 (haute).
const MAR=[[-3.4,1,''],[2.5,0,'2:30'],[9.08,1,'9:05'],[15.07,0,'15:04'],[21.62,1,'21:37'],[27.8,0,'']];
const niveau=h=>{const k=MAR.findIndex(m=>m[0]>h),[a,u]=MAR[k-1],[b,v]=MAR[k];return u+(v-u)*(.5-.5*Math.cos(Math.PI*(h-a)/(b-a)));};
const wcol=k=>""")
i=s.index("const tide=[["); j=s.index("\n",i); s=s[:i]+"const Ym=h=>820-32*niveau(h),TD='M'+Array.from({length:75},(_,k)=>{const h=H0-.66+k*.2475;return X(h).toFixed(1)+','+Ym(h).toFixed(1);}).join('L');"+s[j:]
rep('<rect x="14" y="772" width="868" height="94" fill="url(#pe)"/>','')
i=s.index(' g.push(`<path d="${TD}V866H14Z"'); j=s.index("\n",i)
s=s[:i]+' g.push(`<path d="${TD}V828H14Z" fill="#5aa9dd" fill-opacity=".20"/><path d="${TD}" fill="none" stroke="#8fcdf5" stroke-width="4"/>`);'+s[j:]
i=s.index("T(62,806,'2:30',20)"); j=s.index(' const y=Y(HO[i]);',i)
s=s[:i]+"""for(const [h,u,t] of MAR)if(t&&h>=H0-.3){if(Math.abs(X(h)-x)>44)T(Math.min(846,X(h)),u?812:806,t,20,'middle','#d5ecfb');}T(26,794,'Marée',19,'start','#9fc3db');
"""+s[j:]
rep("M${x} 768V872","M${x} 768V832"); i=s.index(' g.push(`<circle cx="385" cy="815"'); j=s.index("\n",i)
s=s[:i]+""" g.push(`<circle cx="385" cy="${Ym(11.18)}" r="8" fill="#2ecc71" stroke="#fff" stroke-width="3"/><circle cx="${x}" cy="${Ym(H0+i)}" r="8" fill="#fff" stroke="#111" stroke-width="3"/>`);if(Math.abs(x-385)>50)T(400,Ym(11.18)-10,'Now',18,'start','#45e07f');
 {const h=H0+i,m=MAR.find(q=>q[0]>h+.01);$('mar').innerHTML=(m[1]?'Marée ↑ haute à ':'Marée ↓ basse à ')+(m[2]||'3:45')+' · coef 78 · eau 12°';}"""+s[j:]
i=s.index("T(448,588,'Meilleur moment"); j=s.index(";",i); s=s[:i]+"$('mei').textContent='Meilleur moment : '+(H0+a)+' h à '+(H0+b+1)+' h'"+s[j:]
rep('<div class="rep" id="rH">','<div id="bas"><span id="mar"></span><b id="mei"></b></div><div class="rep" id="rH">')
rep('.rep{transform','#bas{left:16px;right:16px;top:656px;display:flex;justify-content:space-between;font-size:23px;font-weight:600;text-shadow:0 2px 4px #000c,0 0 3px #000b;white-space:nowrap;z-index:2}\n.rep{transform')
# le bas du tableau remonte, la scène gagne 38
rep("g.push(`<rect x=\"14\" y=\"866\"","g.push('<g transform=\"translate(0,-38)\">');g.push(`<rect x=\"14\" y=\"866\"")
rep("'<g transform=\"translate(0,56)\">'+g.join('')+'</g>'","'<g transform=\"translate(0,94)\">'+g.join('')+'</g></g>'")
s=s.replace("height:660px","height:698px"); rep("const HC=660,FY=1700/330","const HC=698,FY=1700/349")
# la mer se déplace avec le niveau
rep("P=vec3(a.x,y,a.y-q.z*50.);","P=vec3(a.x,y,a.y-q.z*50.+TZ);"); rep("varying float BK;${LIT}\nvoid","varying float BK;uniform float TZ;${LIT}\nvoid")
rep("a.y-q.z*30.+WD.y*W*.30*g","a.y-q.z*30.+WD.y*W*.30*g+TZ"); rep("uniform float px,t,H,W;","uniform float px,t,H,W,TZ;")
rep("vec4(a.x,y,a.y,1.);vec2 b","vec4(a.x,y,a.y+TZ,1.);vec2 b"); rep("uniform float top,ty;","uniform float top,ty,TZ;")
rep("z-3.,1.);","z-3.+TZ,1.);"); rep("uniform float c0,dr,zL,zE,mode;","uniform float c0,dr,zL,zE,mode,TZ;")
rep("gl.uniform1f(U('H'),H);","gl.uniform1f(U('TZ'),22-32*niveau(shown));gl.uniform1f(U('H'),H);")
# sable mouillé, puis sec, au lieu de l'eau de la photo aérienne
i=s.index("  c*=vec3(.93,.91,.88);"); j=s.index("  return c*JR;",i)
s=s[:i]+"""  c*=vec3(.93,.91,.88);
  vec3 sable=vec3(.70,.61,.48)*(.93+.10*sin(P.y*.55+2.*sin(P.x*.05))*sin(P.x*.021+P.y*.13));
  c=mix(c,sable,smoothstep(-34.,-16.,P.y));
  c*=mix(vec3(1.),vec3(.66,.67,.70),smoothstep(-14.,2.,P.y));
"""+s[j:]
open('src.html','w').write(s)
# Tout sur un seul écran : la page se cale sur la hauteur, les commandes d'essai passent sur la webcam.
s=open('src.html').read()
i=s.index("function fit(){"); j=s.index("\n",i)
s=s[:i]+"function fit(){const k=Math.min(innerWidth/896,innerHeight/1795,.62),x=(innerWidth-896*k)/2;stage.style.transform=`translateX(${x}px) scale(${k})`;const e=$('essai');e.style.left=x+26*k+'px';e.style.width=844*k+'px';e.style.bottom=innerHeight-576*k+'px';}"+s[j:]
rep("html,body{margin:0;","html,body{height:100%;overflow:hidden;margin:0;")
i=s.index("#essai{position:absolute"); j=s.index("}",i)
s=s[:i]+"#essai{position:fixed;box-sizing:border-box;padding:8px 12px 10px;border-radius:14px;background:#0a151de0;font-size:14px;z-index:5}#essai label{display:grid;grid-template-columns:56px 1fr 52px;gap:8px;align-items:center;font-weight:600}#essai.plie{width:auto!important;padding:0;background:none}#essai.plie>:not(#pli){display:none}#pli{float:right;border:0;border-radius:10px;padding:7px 12px;background:#0a151dd0;color:#9fd8f7;font:600 13px Inter,Roboto,sans-serif}#essai output{text-align:right"+s[j:]
rep("#essai input{width:100%;height:34px;","#essai input{width:100%;height:30px;margin:0;"); rep("#essai output{float:right;font-weight:700}","")
rep("padding:13px;font:600 17px Inter,Roboto,sans-serif;margin-bottom:10px}","padding:9px;font:600 15px Inter,Roboto,sans-serif}"); rep("#oC{display:block;margin:4px 0 14px}","#oC{display:block;margin:2px 0 8px;font-size:12.5px}")
i=s.index('<div id="essai">'); j=s.index('<script>',i)
s=s[:i]+'<div id="essai"><button id="pli">Masquer</button><b style="line-height:30px">Essai (journée inventée)</b><label>Houle<input id="iH" type="range" min="0.2" max="6" step="0.1"><output id="oH"></output></label><label>Période<input id="iT" type="range" min="4" max="20" step="1"><output id="oT"></output></label><small id="oC"></small><button id="jour">Pause</button></div>'+s[j:]
rep("const card=$('card');let down","$('pli').onclick=()=>{$('pli').textContent=$('essai').classList.toggle('plie')?'Essai':'Masquer';};\nconst card=$('card');let down")
rep("#bas{left:16px;right:16px;top:656px;","#bas{left:0;right:0;top:630px;height:68px;padding:26px 16px 0;box-sizing:border-box;background:linear-gradient(#0000,#06101899);")
open('src.html','w').write(s)
