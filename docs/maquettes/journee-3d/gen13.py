# Plus de boussole : la flèche du vent seule, avec un petit N fixe au-dessus.
import re
s=open('src.html').read()
s,n=re.subn(r'<svg width="164" height="164" viewBox="-82 -82 164 164"><circle r="78".*?(<g id="gfl")',r'<svg viewBox="-44 -66 88 110"><text y="-46" text-anchor="middle" font-size="21" font-weight="800" fill="#fff" fill-opacity=".8">N</text><path d="M0-43V-37" stroke="#fff" stroke-opacity=".8" stroke-width="2.5"/>\1',s,count=1); assert n==1
a='#dos .gw svg{width:138px;height:138px}'; assert s.count(a)==1
s=s.replace(a,'#dos .gw svg{width:106px;height:132px}')
open('src.html','w').write(s)
