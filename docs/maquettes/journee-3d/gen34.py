# Sous la semaine : « Auj. » et « Dem. » à la place du nom des deux premiers jours (la date reste).
s=open('src.html').read()
a='`<div class="${k?\'\':\'on\'}">${j}<span>'
assert s.count(a)==1,s.count(a)
s=s.replace(a,'`<div class="${k?\'\':\'on\'}">${k<2?[\'Auj.\',\'Dem.\'][k]+\' \'+j.split(\' \').pop():j}<span>')
open('src.html','w').write(s)
