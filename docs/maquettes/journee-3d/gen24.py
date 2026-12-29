# Vue du ciel : un repère planté sur la ville, avec son nom. Il s'efface en descendant ; s'il sort de l'écran, il reste au bord et montre le côté.
s=open('src.html').read()
def rep(a,b):
    global s
    assert s.count(a)==1,(a[:80],s.count(a)); s=s.replace(a,b)
rep('<div id="det" hidden></div></div>','<div id="det" hidden></div></div><div id="lieu"><b><i id="lg">‹ </i>Montalivet<i id="ld"> ›</i></b><u></u><s></s></div>')
rep('</style></head>','''#lieu{left:0;top:0;z-index:1;width:0;height:0;pointer-events:none;opacity:0}#lieu>*{position:absolute}#lieu b{left:0;bottom:64px;transform:translateX(-50%);white-space:nowrap;background:#08141fd9;border:2px solid #ffffff66;border-radius:26px;padding:8px 20px;font-size:28px;line-height:34px;font-weight:700;color:#fff}#lieu i{font-style:normal}#lieu u{left:-2px;bottom:8px;width:4px;height:57px;background:#fff;box-shadow:0 0 5px #000a}#lieu s{left:-9px;top:-17px;width:18px;height:18px;border-radius:9px;background:#8fdcfb;border:3px solid #fff;box-sizing:border-box;box-shadow:0 0 6px #000a}
</style></head>''')
rep("const n=Math.round(za);if(n!==nomV)","""const li=$('lieu'),op=Math.max(0,Math.min(1,(.55-zc)/.25));li.style.opacity=op;if(op>0){const p=[20,8,-95],q=r=>MV[r]*p[0]+MV[4+r]*p[1]+MV[8+r]*p[2]+MV[12+r],w=q(3),x=w>1?434*(1+q(0)/w):434,y=w>1?349*(1-q(1)/w):560,X=Math.max(120,Math.min(748,x)),hors=Math.abs(X-x)>1;
  li.style.transform='translate('+X.toFixed(1)+'px,'+Math.min(470,y).toFixed(1)+'px)';$('lg').hidden=!(hors&&x<X);$('ld').hidden=!(hors&&x>X);for(const k of li.querySelectorAll('u,s'))k.style.visibility=hors?'hidden':'visible';}
 const n=Math.round(za);if(n!==nomV)""")
open('src.html','w').write(s)
