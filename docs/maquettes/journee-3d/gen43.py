# Les rafales gardent leur unité : « 18 km/h rafales » (ou nds, Bft).
s=open('src.html').read()
a="<small>rafales</small>"
assert s.count(a)==1,s.count(a)
open('src.html','w').write(s.replace(a,"<small>'+UN[un][0]+' rafales</small>"))
