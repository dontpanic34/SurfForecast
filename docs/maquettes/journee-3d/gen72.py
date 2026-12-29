# Vent collé en haut de la carte pour toutes les heures ; l'heure choisie reste plus grosse, avec ses lettres
# sous la flèche, et soulignée. L'espace gagné reste vide pour respirer : la courbe et la 3D ne bougent pas.
# Plus de traits d'échelle : un petit repère à côté des deux chiffres. Seul le plus haut de la journée reste écrit.
# Usage (après gen71) : python3 -I gen72.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    # la courbe garde la taille et la place de gen71 : l'espace gagné sous le vent reste vide
    a = h.index("  if(z){ar(Z(676),1.15);"); b = h.index("}});\ng.push('</g>');\n sep(Z(752));", a)
    h = h[:a] + """  const V=y=>522+(y-522)*ZK;
  if(z){ar(V(541),1.15);T(xx,V(572),ROSE[Math.round(from/22.5)%16],21*ZK,'middle',c,800);T(xx,V(597),uv2(v),25*ZK,'middle','#fff',800);g.push(`<path d="M${xx-24} ${V(606)}H${xx+24}" stroke="${c}" stroke-width="5" stroke-linecap="round"/>`);}
  else{ar(V(541),.92);T(xx,V(573),uv2(v),22*ZK,'middle','#dbe7ee',700);""" + h[b:]
    h = remplace(h, "}});\ng.push('</g>');\n sep(Z(752));", "}});\ng.push('</g>');")
    a = h.index(" for(const m of[0,1,2,3,4,5,6])if(m<5||HO[mx]>4.6)"); b = h.index("\n", a)
    h = h[:a] + " for(const m of cadre)if(m===bas||YS(bas)-YS(m)>=20)g.push(`<path d=\"M44 ${YS(m)}H56\" stroke=\"#ffffff59\" stroke-width=\"2\" stroke-linecap=\"round\"/>`);" + h[b:]
    h = remplace(h, "for(const k of[4,mx,N-2])if(", "for(const k of[mx])if(")
    # au bout de la journée, le chiffre passe sous la courbe qui descend
    h = remplace(h, 'T(xs,YS(HO[i])<Z(800)?', 'T(xs,YS(HO[i])<Z(800)||x>800&&YS(HO[i])<Z(845)?')
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
