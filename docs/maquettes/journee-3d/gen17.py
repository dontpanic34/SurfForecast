# La pluie en vraies photos (averse et battante), qui tombe, s'incline et accélère selon le vent de l'heure.
import re
s=open('src.html').read()
i=s.index('#rain div{');j=s.index('@keyframes r{');k=s.index('\n',j)
s=s[:i]+"""#rain .inc{position:absolute;left:-90%;top:-60%;width:280%;height:220%}#rain .inc div{position:absolute;left:0;top:calc(var(--h)*-1);width:100%;height:calc(100% + var(--h));animation:r linear infinite;will-change:transform}
#rain .a{background:url(__AVERSE__)}#rain .b{background:url(__BATTANTE__)}
#rain .inc .p1{--h:600px;background-size:600px 600px;animation-duration:.52s}#rain .inc .p2{--h:350px;background-size:350px 350px;animation-duration:.46s;background-position:120px 0}
@keyframes r{to{transform:translateY(var(--h))}}"""+s[k:]
a='<div id="rain"><div></div><div></div></div>';assert s.count(a)==1
s=s.replace(a,'<div id="rain"><div class="inc" id="inc"><div class="a p2"></div><div class="a p1"></div><div class="b p2"></div><div class="b p1"></div></div></div>')
a="$('rain').style.opacity=Math.min(.75,r*1.2);";assert s.count(a)==1
# On regarde le large (cap 278°), le nord est à droite : le vent de travers couche la pluie de son côté, le vent de mer la pousse vers nous, le vent de terre l'éloigne.
s=s.replace(a,"pluie(r);")
a="function draw(t){gl.viewport(0,0,cv.width,cv.height);gl.uniform2f(U(";assert s.count(a)==1
s=s.replace(a,"""const inc=$('inc'),couches=[...inc.children];let incl=null,face=0;
function pluie(r){$('rain').style.opacity=r>.02?1:0;if(r<=.02)return;const i=Math.max(0,Math.min(N-1,Math.round(shown))),f=wv(i),av=Math.min(1,r*3),fo=Math.max(0,Math.min(1,(r-.4)/.5)),
 cote=278,ec=(dir[i]-cote)*Math.PI/180,v=Math.max(-34,Math.min(34,Math.atan(Math.sin(ec)*f/34)*57.3)),w=Math.max(-28,Math.min(34,-Math.cos(ec)*f*.8));if(incl===null)face=w;face+=(w-face)*.08;incl=incl===null?v:incl+(v-incl)*.08;inc.style.transform='perspective(1100px) rotateX('+face.toFixed(1)+'deg) skewX('+incl.toFixed(1)+'deg)';
 couches.forEach((c,k)=>{c.style.opacity=(k<2?av*[.8,1][k]:fo*[.65,.95][k-2]).toFixed(2);const an=c.getAnimations()[0];if(an)an.playbackRate=1+Math.min(.5,f/160);});}
"""+a)
open('src.html','w').write(s)
