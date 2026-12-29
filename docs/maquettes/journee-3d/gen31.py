# Plus de menu du bas (un seul écran, plus de vues Jour / Semaine) : la hauteur libérée va à la 3D (+80).
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep('<img src="__BAS__" style="left:0;top:1610px;width:896px">','')
rep('<svg id="g" width="868" height="1016" viewBox="14 0 868 1016"','<svg id="g" width="868" height="1096" viewBox="14 0 868 1096"')
rep("$('g').innerHTML=g.join('')","$('g').innerHTML='<g transform=\"translate(0,80)\">'+g.join('')+'</g>'")
rep('</style></head>','''#card{height:1092px!important}#card #g{height:1092px}#card #scene{height:590px}#sea{top:-108px}
#card #bg3,#card #dos{top:420px!important}#card #pas{top:834px!important}#jours{top:1600px!important}
</style></head>''')
open('src.html','w').write(s)
