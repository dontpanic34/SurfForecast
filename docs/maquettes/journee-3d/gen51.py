# Placer : zoom de la page au pincement ; la 3D ne gonfle pas avec ce zoom.
s=open('src.html').read()
a='stage.getBoundingClientRect().width/896'
assert s.count(a)==2,s.count(a)
s=s.replace(a,'stage.getBoundingClientRect().width/(window.__zoom||1)/896')
open('src.html','w').write(s)
# sans cela, un téléphone élargit la fenêtre quand la page zoomée déborde (la barre grossirait).
s=open('src.html').read()
a='content="width=device-width,initial-scale=1"'
assert s.count(a)==1
s=s.replace(a,'content="width=device-width,initial-scale=1,minimum-scale=1"')
open('src.html','w').write(s)
