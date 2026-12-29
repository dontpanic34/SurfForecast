# Mode « Placer » : déplacer et redimensionner chaque élément au doigt ; « C'est OK » enregistre dans la base de l'artefact (reglages/base).
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
P=lambda k:"g.push('<g data-p=\"%s\">');"%k
F="g.push('</g>');"
a="g.push('<rect x=\"34\" y=\"534\" width=\"132\""
rep(a,P('coef')+a)
rep("'#8fdcfb',700);$('hsol')","'#8fdcfb',700);"+F+"$('hsol')")
rep("const P=Array.from({length:125}",P('maree')+"const P=Array.from({length:125}")
rep(" wind.forEach((v,k)=>{const c=wcol(k)",F+P('vent')+"\n wind.forEach((v,k)=>{const c=wcol(k)")
rep(" sep(Z(752));",F+"\n sep(Z(752));")
rep("const pts=sw.map(",P('houle')+"const pts=sw.map(")
rep('/><circle cx="${x}" cy="${YT(x)}"','/></g><g data-p="maree"><circle cx="${x}" cy="${YT(x)}"')
rep('stroke-width="4"/>`);T(xs,YS(HO[i])<Z(800)','stroke-width="4"/></g><g data-p="houle">`);T(xs,YS(HO[i])<Z(800)')
rep('g.push(`<circle cx="${X(10.68)}"',F+P('maree')+'g.push(`<circle cx="${X(10.68)}"')
rep("g.push('<g class=\"met\">');",F+"g.push('<g class=\"met\" data-p=\"icones\">');")
rep("CASES.forEach(([a,b],q)=>{const k=milieu(q),xx=XC(q),l=",P('pastilles')+"CASES.forEach(([a,b],q)=>{const k=milieu(q),xx=XC(q),l=")
rep(" for(const h of[0,3,6,9,12,15,18,21])",F+P('heures')+"\n for(const h of[0,3,6,9,12,15,18,21])")
rep("\n {const m=Math.max(...NI.map(",F+"\n {const m=Math.max(...NI.map(")
rep('<i id="h2"></i> m <i id="p2"></i> s','<span class="s2h"><i id="h2"></i> m</span> <span class="s2p"><i id="p2"></i> s</span>')
rep("(.29*H-hor)","((window.__hz||.29)*H-hor)")
rep("window.repose=()=>","window.regle=(ec,tm)=>{if(ec!=null)EC=ec;if(tm!=null)TM=tm;sel=-1;ui();window.repose();};window.repose=()=>")
rep("g.push(`<rect x=\"14\" y=\"522\" width=\"868\" height=\"${490+E2}\" rx=\"32\" fill=\"#10222d\"/>`);","g.push(`<g data-p=\"fond\"><rect x=\"14\" y=\"522\" width=\"868\" height=\"${490+E2}\" rx=\"32\" fill=\"#10222d\"/></g>`);")
rep('</body></html>','<script>'+open('placer.js').read()+'</script></body></html>')
open('src.html','w').write(s)
