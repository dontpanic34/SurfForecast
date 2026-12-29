# Encart marée : une jauge entre les deux flèches. Elle se remplit quand la mer monte et se vide quand elle descend,
# selon le temps écoulé entre les deux marées. Rien d'autre ne bouge. Usage (après gen79) : python3 -I gen80.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="jm"' not in h, f + ' : déjà fait'
    h = remplace(h, "</em>';}).join('')).join('');};\nfunction chiffres(i){", """</em>';}).join('')).join('');
 // part du temps écoulé depuis la marée d'avant ; la jauge monte vers la haute, descend vers la basse
 const av=[...MAR].reverse().find(m=>m[0]<=q),deb=av?av[0]:pro[0]-6.2,part=Math.max(0,Math.min(1,(q-deb)/(pro[0]-deb))),plein=pro[1]?part:1-part;
 $('t3q').insertAdjacentHTML('beforeend','<i class="jm" role="img" aria-label="'+(pro[1]?'monte':'descend')+'"><i style="height:'+(100*plein).toFixed(1)+'%"></i></i>');};
function chiffres(i){""")
    h = remplace(h, "</head>", """<style>#tri .ma{position:relative}#tri .ma>svg:nth-of-type(1){align-self:start}#tri .ma>svg:nth-of-type(2){align-self:end}
#tri .jm{position:absolute;left:4px;top:29px;bottom:29px;width:14px;box-sizing:border-box;border:2px solid #fff;border-radius:7px;background:#0a141c99;overflow:hidden;box-shadow:0 0 0 1px #0a141c80}
#tri .jm>i{position:absolute;left:0;right:0;bottom:0;background:#5cc8ff}</style></head>""")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
