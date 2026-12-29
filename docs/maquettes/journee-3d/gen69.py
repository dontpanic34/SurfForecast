# Le message « La page a planté » s'affichait aussi quand on fermait la page avant la fin du chargement.
# Une fermeture normale est maintenant notée dans le journal ; un vrai plantage, lui, ne laisse pas cette marque.
# Usage (après gen68) : python3 -I gen69.py page.html [...]
import sys
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'fermée normalement' not in h, f + ' : déjà fait'
    a = "try{const j=localStorage.getItem('journalJournee');if(j&&!/PRÊT/.test(j)){"
    assert h.count(a) == 1
    h = h.replace(a, "try{const j=localStorage.getItem('journalJournee');if(j&&!/PRÊT|fermée normalement/.test(j)){")
    b = "let villeK=null;async function choisis(k)"
    assert h.count(b) == 1
    h = h.replace(b, "addEventListener('pagehide',()=>ecrit('fermée normalement'));document.addEventListener('visibilitychange',()=>{if(document.hidden)ecrit('fermée normalement');});\n" + b)
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
