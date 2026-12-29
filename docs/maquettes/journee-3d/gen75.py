# Journées d'exemple demandées : aujourd'hui de 0,9 à 4,5 m ; mercredi 30, journée normale de 1 m à 2,2 m le soir ;
# dimanche 3, de 0 à 2,5 m. Les couleurs de ces deux jours suivent la taille de chaque heure (noteEssai).
# Usage (après gen73, avec ou sans gen74) : python3 -I gen75.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "2.9,3.3,3.9,4.4,4.3,4,3.6,", "2.9,3.4,4,4.5,4.4,4.1,3.6,")
    h = remplace(h, "['mer. 30','2,0',[6,6,5]]", "['mer. 30','1,6',[N30]]")
    h = remplace(h, "['dim. 3','2,1',[4,5,6]]", "['dim. 3','1,2',[N03]]")
    h = remplace(h, "let tiersAuj=null,baseJ=null;", """// houle heure par heure des jours qui montent
const HJ={1:[1,1,1,1,1,1,1.1,1.1,1.2,1.3,1.3,1.4,1.5,1.6,1.7,1.8,1.9,2,2.1,2.1,2.2,2.2,2.2,2.2],
 5:[0,0,0,0,.1,.1,.2,.3,.4,.5,.7,.9,1.1,1.3,1.6,1.8,2,2.2,2.3,2.4,2.5,2.5,2.5,2.5]};
let tiersAuj=null,baseJ=null;""")
    h = remplace(h, "HO[i]=+(w*(1+.07*o)).toFixed(1);", "HO[i]=HJ[k]?HJ[k][i]:+(w*(1+.07*o)).toFixed(1);")
    h = remplace(h, "if(i+.5<RISE||i+.5>SET)NI[i]=Math.min(3,NI[i]);", "if(HJ[k])NI[i]=noteEssai(HO[i],PE[i],Math.round(wind[i]+.35*(gust[i]-wind[i])),typeVent(from[i],FA));if(i+.5<RISE||i+.5>SET)NI[i]=Math.min(3,NI[i]);")
    h = h.replace("[N30]", "[3,3,3]").replace("[N03]", "[3,4,4]")
    # le plus bas du jour reste dans le graphique, même à 0 m
    h = remplace(h, "[bm,YS(bm)+29]", "[bm,YS(bm)+29>Z(888)-4?YS(bm)-12:YS(bm)+29]")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
