# Appui long sur la marée : on change sa hauteur (la 3D récupère la place). « 21:37 » ne touche plus la pastille Modèles.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
rep("let EC=+Q.get('ec')||0;","let EC=+Q.get('ec')||0;let TM=1,TMon=Q.has('tp');try{TM=+localStorage.getItem('hMaree')||1}catch(e){}if(Q.has('tm'))TM=+Q.get('tm');")
rep("const Z=y=>y<=572?y:y<888?572+(y-572)*(316+EC)/316:y+EC,ZK=1+EC/500;",
 "const Z0=y=>y<=572?y:y<888?572+(y-572)*(316+EC)/316:y+EC,ZK=1+EC/500,BT=Z0(572+96*TM),D=BT-Z0(668),E2=Math.round(EC+D),Z=y=>y>=668?Z0(y)+D:Z0(y);document.body.style.setProperty('--e',E2+'px');")
rep("YT=x=>Z(590+(Yx(x)-788)*1.1)","YT=x=>Z0(572+(18+(Yx(x)-788)*1.1)*TM)")
rep('height="${490+EC}"','height="${490+E2}"')
rep("V${Z(668)}H34Z","V${BT}H34Z")
rep("u?YT(X(h))-10:YT(X(h))+25","u&&X(h)<690?YT(X(h))-10:YT(X(h))+25")
i=s.index("for(const[q,ic]of periodes())");j=s.index("$('g').innerHTML=`<g transform",i);k=s.index("tint();}",j)
seg=s[i:k].replace('+EC','+E2').replace('36-EC','36-E2')
s=s[:i]+seg+s[k:]
# zone d'appui et contour pendant le réglage
rep("$('g').innerHTML=`<g transform","g.push(`<rect id=\"zm\" x=\"14\" y=\"522\" width=\"868\" height=\"${BT-522+4}\" rx=\"24\" fill=\"#fff\" fill-opacity=\"${TMon?.08:0}\" stroke=\"#9be0ff\" stroke-width=\"${TMon?4:0}\" stroke-dasharray=\"12 8\"/>`);if(TMon)T(448,BT-6,'↕ hauteur de la marée',22,'middle','#9be0ff',800);$('g').innerHTML=`<g transform")
s=s.replace('</body>','''<script>(()=>{const g=document.getElementById('g');let t=null,a=null;
 const ech=()=>{const r=(g.ownerSVGElement||g).getBoundingClientRect();return r.width/896||1;};
 addEventListener('pointerdown',e=>{const z=document.getElementById('zm');if(!z)return;const r=z.getBoundingClientRect();if(e.clientY<r.top||e.clientY>r.bottom||e.clientX<r.left||e.clientX>r.right||e.target.closest('#pas'))return;
  a={x:e.clientX,y:e.clientY,y0:e.clientY};t=setTimeout(()=>{t=null;a.on=true;a.m=TM;a.y0=a.y;TMon=true;sel=-1;ui();},450);},true);
 addEventListener('pointermove',e=>{if(!a)return;a.y=e.clientY;if(a.on){e.stopPropagation();e.preventDefault();TM=Math.max(.6,Math.min(1.3,a.m-(e.clientY-a.y0)/ech()/96));sel=-1;ui();window.repose&&window.repose();}else if(Math.hypot(e.clientX-a.x,e.clientY-a.y0)>10){clearTimeout(t);a=null;}},true);
 const fin=e=>{clearTimeout(t);if(a&&a.on){e.stopPropagation();TMon=false;try{localStorage.setItem('hMaree',TM)}catch(x){}sel=-1;ui();}a=null;};
 addEventListener('pointerup',fin,true);addEventListener('pointercancel',fin,true);
})();</script></body>''') if '</body>' in s else s+'<script></script>'
rep("root.style.setProperty('--e',EC+'px');sel=-1;ui();if(typeof pose==='function'&&P)pose();};","sel=-1;ui();if(typeof pose==='function'&&P)pose();};window.repose=()=>{if(typeof pose==='function'&&P)pose();};")
open('src.html','w').write(s)
