# Bâtiments à leur vraie hauteur : les fichiers des villes les ont multipliés par 1,6. Corrigé au chargement, sans refaire les fichiers.
# Dans bpos, chaque bâtiment = ses murs (ombre > 0, premier point = sol - 1) puis son toit (ombre 0). Usage : python3 -I gen98.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'vraiH' not in h, f + ' : déjà fait'
    h = remplace(h, "bpos=buf(Float32Array.from(bP,v=>v/10));", "bpos=buf(vraiH(Float32Array.from(bP,v=>v/10),bytes(G.bsh)));")
    h = remplace(h, "const img=new Image(),tex=gl.createTexture();", "const vraiH=(p,s)=>{let b=0,toit=true;for(let i=0;i<s.length;i++){if(s[i]){if(toit)b=p[i*3+1]+1;toit=false;}else toit=true;const y=p[i*3+1];if(y>b)p[i*3+1]=b+(y-b)/1.6;}return p;};\nconst img=new Image(),tex=gl.createTexture();")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
