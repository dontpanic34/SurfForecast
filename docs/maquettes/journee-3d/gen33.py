# Gagner la place du haut : la recherche, les spots, le journal et les réglages se posent sur la webcam,
# qui monte jusqu'en haut et regagne de la hauteur (256 -> 342).
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
loupe='<svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.600" stroke-linecap="round"><circle cx="10" cy="10" r="6.500"/><path d="M15 15l5.500 5.500"/></svg>'
roue='<svg width="42" height="42" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="4.200"><circle cx="12" cy="12" r="5.500"/><path stroke-width="3" d="M12 2v4M12 18v4M2 12h4M18 12h4M5 5l3 3M16 16l3 3M19 5l-3 3M8 16l-3 3"/></svg>'
rep('<div id="jrn">',f'<div id="lpe" class="rd">{loupe}</div><div id="rg" class="rd">{roue}</div><div id="jrn">')
rep('</style></head>','''img[src^="data"][style*="clip-path"]{display:none}
#cam{top:12px!important;height:340px!important}#cam .lv,#cam .fs{top:100px!important}
#tabs{top:26px!important;background:none!important;z-index:4!important;left:106px!important;width:598px!important}#tabs b{background:#08141fb8!important;color:#dbe7ee!important}#tabs b.on{background:#7cc3ec!important;color:#0c1b24!important}
.rd,#jrn{position:absolute;top:26px!important;width:64px!important;height:64px!important;border-radius:32px;display:flex;align-items:center;justify-content:center;background:#08141fb8!important;z-index:4}
#lpe{left:30px}#jrn{left:722px!important}#rg{left:798px}
</style></head>''')
open('src.html','w').write(s)
