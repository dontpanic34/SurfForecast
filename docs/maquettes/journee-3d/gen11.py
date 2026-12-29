# Le surfeur est retiré (demande du propriétaire).
s=open('src.html').read()
a=" if(H>.35){if(!banc)"
assert s.count(a)==1
open('src.html','w').write(s.replace(a," if(false){if(!banc)"))
