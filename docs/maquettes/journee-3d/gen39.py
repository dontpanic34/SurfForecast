# Le mot « HOULE » à droite de la courbe est retiré (demande du propriétaire).
s=open('src.html').read()
a="T(860,Z(779),'HOULE',20,'end','#8ea3b0',700);"
assert s.count(a)==1,s.count(a)
open('src.html','w').write(s.replace(a,''))
