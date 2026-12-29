# Le vent de chaque jour sous la courbe de la semaine (idée de la capture du propriétaire), journal en haut près des réglages.
# Valeurs inventées pour la maquette ; dans l'appli, ce sera le calcul du vent de la semaine de l'affichage Avancé.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep('<svg id="g" width="868" height="1096" viewBox="14 0 868 1096"','<svg id="g" width="868" height="1048" viewBox="14 0 868 1048"')
rep('''</svg><div class="r">'+JOURS''','''</svg><div class="vj">'+[[7,70,1],[15,150,1],[28,95,2],[34,110,2],[19,150,1],[10,250,0],[6,265,0]].map(([v,d,c])=>`<div style="color:${['#2bd47a','#ff9a1f','#ff5a55'][c]}"><svg width="30" height="30" viewBox="-15 -15 30 30"><path transform="rotate(${d})" d="M0-13L9 12 0 6-9 12Z" fill="currentColor"/></svg>${uv2(v)}</div>`).join('')+'</div><div class="r">'+JOURS''')
rep('<div id="jours"></div>','<div id="jours"></div><div id="jrn"><svg width="40" height="44" viewBox="0 0 20 22" fill="none" stroke="#fff" stroke-width="1.7" stroke-linecap="round"><rect x="3" y="1.5" width="15" height="19" rx="2.5"/><path d="M8 6.5h6M8 11h6M8 15.5h6M1.500 6h3M1.500 11h3M1.500 16h3"/></svg></div>')
rep('</style></head>','''#card{height:1048px!important}#card #g{height:1048px}#card #scene{height:546px}#sea{top:-152px}
#card #bg3,#card #dos{top:376px!important}#card #pas{top:790px!important}#jours{top:1556px!important;height:222px!important}
#jours .vj{display:flex;padding:0 6px;height:44px}#jours .vj>div{flex:1;display:flex;align-items:center;justify-content:center;gap:4px;font-size:23px;font-weight:800}
#jrn{position:absolute;left:724px;top:0;width:66px;height:62px;display:flex;align-items:center;justify-content:center;background:#0a151c;z-index:3}
</style></head>''')
rep("'<g transform=\"translate(0,80)\">'","'<g transform=\"translate(0,36)\">'")
open('src.html','w').write(s)
