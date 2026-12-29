# Échelle de la courbe de houle : régulière de 0 à 3 m (là où il surfe), resserrée de 3 à 5 m, arrêtée à 5 m.
# Au-dessus de 5 m, la courbe reste en haut et seul le chiffre change.
# Usage (après gen73) : python3 -I gen74.py page.html [...]
import sys
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    a = "ech1=h=>330*Math.min(h,2.5)+184*Math.max(0,Math.min(h,4)-2.5)+70*Math.max(0,Math.min(h,6)-4)"
    assert h.count(a) == 1
    h = h.replace(a, "ech1=h=>330*Math.min(h,3)+125*Math.max(0,Math.min(h,5)-3)")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
