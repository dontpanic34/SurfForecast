# Disposition 1 retenue. La phrase reste toujours là, y compris pendant l'essai des curseurs.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep("$('ph').textContent=essai?'Essai : '+vg(h)+' m, '+p+' s':PHR[i];","if(essai){const e=phraseEssai(h,p,i);note(e[0]);$('ph').textContent=e[1];}else $('ph').textContent=PHR[i];")
rep("function chiffres(i){","""// Règle simplifiée pour l'essai (l'appli a son vrai calcul) : la taille d'abord, puis le vent de l'heure.
function phraseEssai(h,p,i){const w=wcol(i),propre=w==='#ffd83b';
 if(h<.8)return[1,'Trop petit pour bien marcher'];if(w==='#ff5a55')return[i===14?1:NI[i]>1?1:NI[i],h>2.5||i!==14?PHR[i]:'Fort vent de travers, ça ferme'];if(h>4.5)return[2,'Trop gros pour toi, à voir sur place'];
 if(p<7)return[1,'Houle trop courte, vagues molles'];if(!propre)return[3,h>2.5?'Gros, avec du vent de travers':'Le vent de travers gêne un peu'];if(h>2.6)return[2,'Gros, creux et puissant'];if(h<1.1)return[3,'Trop petit pour bien marcher'];
 return p>=13&&h>=1.6?[5,'Très bon : bonne taille, vent propre']:[4,'Bonne taille, vent propre'];}
function chiffres(i){""")
rep('<div id="sty">','<div id="sty" hidden>'); rep('#sty{display:flex;','#sty[hidden]{display:none!important}#sty{display:flex;')
open('src.html','w').write(s)
