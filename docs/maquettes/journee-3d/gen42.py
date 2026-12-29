# Vue Bord / Dune : le vrai sable de l'appli (bg_sable.webp) à la place de l'aplat flou. La tuile sans raccord est tirée
# du sable sec de la photo ; la bande mouillée suit maintenant la marée et la houle.
# Aussi : icônes météo de la carte marée lisibles en thème clair ; le repère « 1 m » ne touche plus la courbe.
import io,base64,numpy as np
from PIL import Image,ImageFilter
R='/tmp/wt-unified/shared/src/commonMain/composeResources/drawable/'
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
# Le haut de la photo (sable sec), sans ses ombres larges, réassemblé en carré qui se répète sans couture.
src=Image.open(R+'bg_sable.webp').convert('RGB').crop((0,4,1600,104))
a=np.asarray(src,float); plat=a-np.asarray(src.filter(ImageFilter.GaussianBlur(16)),float)
moy=a.reshape(-1,3).mean(0)/255
N,P,pas=512,96,48; acc=np.zeros((N,N,3)); w2=np.zeros((N,N)); rng=np.random.default_rng(7)
f=np.sin(np.pi*(np.arange(P)+.5)/P); W=np.outer(f,f)
for j in range(0,N,pas):
    for i in range(0,N,pas):
        y=rng.integers(0,100-P+1); x=rng.integers(0,1600-P); p=plat[y:y+P,x:x+P]
        if rng.random()<.5: p=p[:,::-1]
        if rng.random()<.5: p=p[::-1]
        ix=np.ix_((j+np.arange(P)+rng.integers(-12,13))%N,(i+np.arange(P)+rng.integers(-12,13))%N)
        acc[ix]+=p*W[:,:,None]; w2[ix]+=W*W
tuile=np.clip(moy*255+acc/np.sqrt(w2)[:,:,None],0,255).astype(np.uint8)
o=io.BytesIO(); Image.fromarray(tuile).save(o,'JPEG',quality=88); data=base64.b64encode(o.getvalue()).decode()
M='vec3(%.4f,%.4f,%.4f)'%tuple(tuile.reshape(-1,3).mean(0)/255)

rep("uniform vec3 JR,HZ,eye;\nvec3 photo(){","uniform vec3 JR,HZ,eye;uniform sampler2D sab;uniform float TZ,H,GR;\n"
"// Deux lectures tournées, mélangées par plaques, et une troisième plus large : la répétition ne se voit pas.\n"
"vec3 sableVrai(){const vec3 M="+M+";vec2 u=P/4.5;float m=smoothstep(.38,.62,texture2D(grain,P*.0011).r);\n"
" vec3 d=mix(texture2D(sab,u).rgb-M,texture2D(sab,mat2(.8,.6,-.6,.8)*u*.83+vec2(.37,.61)).rgb-M,m)/sqrt(m*m+(1.-m)*(1.-m));\n"
" vec3 g=texture2D(sab,mat2(.6,-.8,.8,.6)*u*.27+.17).rgb-M;\n"
" return vec3(.79,.67,.49)+d*1.6+g*1.1+(texture2D(grain,P*.0003+.5).r-.5)*.07;}\n"
"vec3 photo(){")
rep("""  vec3 sable=vec3(.70,.61,.48)*(.93+.10*sin(P.y*.55+2.*sin(P.x*.05))*sin(P.x*.021+P.y*.13));
  c=mix(c,sable,smoothstep(-34.,-16.,P.y));
  c*=mix(vec3(1.),vec3(.66,.67,.70),smoothstep(-14.,2.,P.y));
  return mix(c*JR,HZ,.9*smoothstep(500.,6000.,loin));""",
"""  float zs=smoothstep(-34.,-16.,P.y); if(P.y>-34.) c=mix(c,sableVrai(),zs);
  // Sable mouillé jusqu'où monte la lame (marée + houle), avec un bord irrégulier ; il reflète le ciel près de l'eau.
  float lim=TZ-H*3.5-2.+(texture2D(grain,P*.0021).r-.5)*5.+(texture2D(grain,P*.009).r-.5)*1.6;
  float mou=zs*smoothstep(lim-3.,lim+1.,P.y);
  c*=mix(vec3(1.),vec3(.68,.67,.67),mou);
  c*=1.-.16*GR*zs;
  vec3 col=mix(c*JR,HZ,(.20+.12*GR)*zs*smoothstep(lim-1.,lim+8.,P.y));
  return mix(col,HZ,.9*smoothstep(500.,6000.,loin));""")
# La texture : unité 6, mipmaps et filtrage anisotrope (le sol est vu très en biais).
rep("const img=new Image(),tex=gl.createTexture();","""const img=new Image(),tex=gl.createTexture();
const sabT=gl.createTexture(),sabPret=new Promise(ok=>{const i=new Image();i.onload=()=>{gl.bindTexture(3553,sabT);gl.texImage2D(3553,0,6407,6407,5121,i);gl.generateMipmap(3553);
 for(const [k,v] of [[10241,9987],[10240,9729],[10242,10497],[10243,10497]])gl.texParameteri(3553,k,v);const x=gl.getExtension('EXT_texture_filter_anisotropic');if(x)gl.texParameterf(3553,34046,8);ok();};i.src='data:image/jpeg;base64,"""+data+"""';});""")
rep("sol=p=>{clean();const U=reg(p,nearG);gl.activeTexture(33984)","sol=p=>{clean();const U=reg(p,nearG);gl.activeTexture(33990);gl.bindTexture(3553,sabT);gl.uniform1i(U('sab'),6);gl.activeTexture(33984)")
rep("await pas('ville',()=>{});","await pas('ville',()=>{});await sabPret;")
# Icônes météo de la carte : un groupe à part, renforcé en thème clair.
rep("for(const[q,ic]of periodes()){","g.push('<g class=\"met\">');for(const[q,ic]of periodes()){")
rep("if(ic==='T')g.push(TEMP(xx,911+EC,1));else T(xx,(lune?918:922)+EC,ic,lune?17:26);}","if(ic==='T')g.push(TEMP(xx,911+EC,1));else T(xx,(lune?918:922)+EC,ic,lune?17:26);}g.push('</g>');")
rep("</style>","body.clair #g .met{filter:brightness(.62) saturate(2) drop-shadow(0 0 .8px #0c2433) drop-shadow(0 0 .8px #0c2433)}\n</style>",s.count("</style>")) if s.count("</style>")==1 else None
if 'body.clair #g .met' not in s: s=s.replace("</style>","body.clair #g .met{filter:brightness(.62) saturate(2) drop-shadow(0 0 .8px #0c2433) drop-shadow(0 0 .8px #0c2433)}\n</style>",1)
# « 1 m » : descendu sous la courbe ; au-dessus du trait si la mer à gauche est très petite.
rep("""y="${YS(m)+(m===1?19:6)}\"""","""y="${YS(m)+(m===1?(Math.min(HO[0],HO[1],HO[2])<.72?-8:28):6)}\"""")
# Rafales : le chiffre puis le mot, comme une unité (« 18 rafales »).
rep("$('raf').textContent='raf. '+uv2(r);","$('raf').innerHTML='<b>'+uv2(r)+'</b><small>rafales</small>';")
rep("<p>raf. ${r}</p>","<p>${r} rafales</p>",2)
rep("<small>raf. ${force===null?gust[i]:Math.round(force*1.4)}</small>","<small>${force===null?gust[i]:Math.round(force*1.4)} rafales</small>")
assert 'raf. ' not in s
rep("$('p2').textContent=b;","$('p2').textContent=b;document.querySelector('#ex .se').style.visibility=a>.05?'':'hidden';")
# Version B : une grille à trois colonnes, chaque détail centré au-dessus de son chiffre (houle secondaire / houle,
# kJ / période, rafales / vent). Les points entre les chiffres sont posés dans l'intervalle pour ne pas décaler le centrage.
g='#raf b{font-size:1.12em;font-weight:800}#raf small{font-size:.8em;margin-left:5px}\n.bC #li>.gw{margin-right:158px!important}\n'
g+='body.bB #bx{display:grid;grid-template-columns:auto auto auto;justify-content:center;align-content:end;column-gap:56px;align-items:baseline}\n'
g+='body.bB #ex,body.bB #li{display:contents}\nbody.bB #ex>span{grid-row:1;justify-self:center}body.bB #ex>span+span::before{content:none}\n'
g+='body.bB #ex .se{grid-column:1}body.bB #ex .kw{grid-column:2}body.bB #ex #raf{grid-column:3}\n'
g+='body.bB #li>div{grid-row:2;justify-self:center;position:relative;margin:0!important}body.bB #li>.gh{grid-column:1}body.bB #li>.gp{grid-column:2}body.bB #li>.gw{grid-column:3}\n'
g+='body.bB #li>.gp::before,body.bB #li>.gw::before{position:absolute;left:-36px;top:0;margin:0;line-height:80px}\n'
k=s.rindex('</style>'); s=s[:k]+g+s[k:]
open('src.html','w').write(s)
