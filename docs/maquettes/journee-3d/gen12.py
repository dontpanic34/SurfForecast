# Mélange avec le rendu de ChatGPT : les chiffres sur une rangée en bas de la scène, un bandeau, un tableau aéré. Webcam visible.
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
# Rangée de chiffres, devant la mer, sur un voile sombre.
rep('</style>','''#dos{top:462px!important;height:190px!important;z-index:2;padding:0 40px!important;align-items:flex-end;padding-bottom:16px!important;background:linear-gradient(#0000,#06101877 40%,#061018c4)}
#dos .gh,#dos .gp{text-align:center!important;min-width:180px}#dos b{font-size:78px!important;line-height:78px!important;letter-spacing:-2px!important}#dos b small{font-size:34px!important}
#dos .gw{top:auto!important;bottom:18px;left:434px!important}#dos .gw svg{width:138px;height:138px}#dos .gw b{font-size:72px!important;line-height:68px!important}
#bas{top:650px!important;height:46px!important;padding:0 20px!important;align-items:center;justify-content:space-between!important;background:#12303d!important;font-size:24px!important;text-shadow:none!important}#bas b,#bas span{font-weight:700}#bas #mar2,#bas #mei{color:#8fdcfb}
#essai.plie{transform:translateX(150px)}
</style>''')
rep('<span>Houle · <i class="kj"></i> kJ</span><b><i class="vh"></i><small>m</small><svg width="42"','<span>Houle</span><b><i class="vh"></i><small>m</small><svg width="34"')
rep('fill="#fff"/></svg></b></div><div class="gw"','fill="#fff"/></svg></b><span><i class="kj"></i> kJ</span></div><div class="gw"')
rep('<div class="gp"><span>Période</span><b><i class="vt"></i><small>s</small></b>','<div class="gp"><span>Période</span><b><i class="vt"></i><small>s</small></b><span>🌡️ Eau 12°</span>')
rep('<b id="mei"></b>','<b id="mar2"></b><span>☀️ 8 h 42 – 17 h 29</span><b id="mei"></b>')
s,n=re.subn(r"\$\('dos'\)\.style\.transform=`translateY\(.*?px\)`;","",s); assert n==1
rep("'Meilleur moment : '+(H0+a)+' h à '+(H0+b+1)+' h'","'Meilleur : '+(H0+a)+' h à '+(H0+b+1)+' h'")
# Le tableau : traits fins toutes les 3 h, vent toutes les 2 h plus l'heure choisie.
rep(" const mk=k=>"," {const m=MAR.find(q=>q[0]>H0+i);$('mar2').textContent=(m[1]?'↗ Montante':'↘ Descendante')+' · 78';}\n for(const h of[6,9,12,15,18,21])g.push(`<path d=\"M${X(h)} 606V912\" stroke=\"#fff\" stroke-opacity=\".10\" stroke-width=\"2\"/>`);\n const mk=k=>")
rep("wind.forEach((v,k)=>{const c=wcol(k),z=k===i,","wind.forEach((v,k)=>{const c=wcol(k),z=k===i;if(!z&&(k%2||Math.abs(k-i)<2))return;const ")
rep("scale(${z?1.45:1.05})","scale(${z?1.55:1.25})"); rep("z?27:21,'middle',z?'#fff':c","z?28:24,'middle',z?'#fff':c")
rep("T(24,790,'Marée 78',19,'start','#b9d8ea');",""); s,n=re.subn(r"T\(Math\.abs\(x-690\)<50\?620:690,790,'🌡️ 12°',19,'middle','#d5ecfb'\);","",s); assert n==1
rep("for(const h of[6,12,15,21])","for(const h of[6,9,12,15,18,21])")
s,n=re.subn(r" if\(Math\.abs\(x-X\(RISE\)\)>85\).*?'#ff8f5a'\);\n","",s); assert n==1
# Commandes d'essai repliées : on voit la webcam.
rep('<div id="essai"><button id="pli">Masquer','<div id="essai" class="plie"><button id="pli">Essai')
rep("T(X(h),950,h+' h',21","T(X(h),950,h+' h',23")
open('src.html','w').write(s)
