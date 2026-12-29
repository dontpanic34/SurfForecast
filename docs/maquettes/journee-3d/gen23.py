# Direction en abrégé, flèches de houle avant les chiffres (la flèche du vent ne pointe plus vers celle de la houle).
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
s,n=re.subn(r"const ROSE=\[[^\]]*\]","const ROSE=['N','NNE','NE','ENE','E','ESE','SE','SSE','S','SSO','SO','OSO','O','ONO','NO','NNO']",s);assert n==1
m=re.search(r'<p class="se"><i id="h2"></i> m (<svg.*?</svg>)</p>',s);s=s.replace(m.group(0),'<p class="se">'+m.group(1)+' <i id="h2"></i> m</p>')
rep("left:172px;top:50px;width:40px","left:-8px;top:50px;width:40px")
rep("#dos .gh>span{width:150px;text-align:center}","#dos .gh>span,#dos .gh .se{margin-left:42px!important}#dos .gh b{margin-left:42px}#dos .gh>span{width:150px;text-align:center}")
rep("grid-template-columns:200px 176px!important","grid-template-columns:120px 190px!important")
rep("#dos .gw p{font-size:23px!important}","#dos .gw p{font-size:27px!important;line-height:30px!important;font-weight:700!important}")
rep("left:434px!important;display:grid","left:452px!important;display:grid")
rep("innerHTML='Principale : '+vg(h)","innerHTML=vg(h)");rep('<em>Secondaire : ','<em>')
# À mi-descente, on garde les yeux sur l'endroit où ça casse.
rep("eye=[m[0]+cx,m[1],m[2]];yaw=m[3];hor=m[4];FY=m[5];","const bas=i?0:Math.sin(Math.PI*k);eye=[m[0]+cx,m[1],m[2]];yaw=m[3];hor=m[4]-190*bas;FY=m[5]*(1-.22*bas);")
rep("e.timeStamp-toucher.t<400","e.timeStamp-toucher.t<600")
open('src.html','w').write(s)
