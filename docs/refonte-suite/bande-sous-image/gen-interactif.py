# interactif-modele.html + polices et webcam de ../encart-boutons/maquette.html + scènes 3D (scenes.js) -> maquette-interactive.html
import re, base64, pathlib
ici = pathlib.Path(__file__).parent
uris = re.findall(r'data:(?:image|font)/\w+;base64,[A-Za-z0-9+/=]+', (ici / '../encart-boutons/maquette.html').read_text())
faces = ''.join('@font-face{font-family:B;font-weight:%d;src:url(%s)}' % (w, u) for w, u in zip((400, 500, 700, 800), uris[:4]))
html = (ici / 'interactif-modele.html').read_text().replace('/*POLICES*/', faces).replace('__CAM__', uris[4])
for n in ('plage-jour', 'ciel-jour', 'plage-nuit', 'ciel-nuit'):
    html = html.replace('__%s__' % n, 'data:image/jpeg;base64,' + base64.b64encode((ici / f'scene-{n}.jpg').read_bytes()).decode())
# la vue 2D de l'appli (estampes.js)
img2d = ','.join("'2d-%d-%s':'data:image/jpeg;base64,%s'" % (j, n, base64.b64encode((ici / f'scene-2d-{j}-{n}.jpg').read_bytes()).decode()) for j in range(7) for n in ('jour', 'nuit'))
# la vue large validée : images IGN et houle Open-Meteo de ../vue-carte/vue-carte.html, dessin de ../vue-carte/proto.html
carte = (ici / '../vue-carte/vue-carte.html').read_text().split('\n')
donnees = '\n'.join(next(l for l in carte if l.startswith('const %s=' % n)) for n in ('TILES', 'DATA'))
moteur = (ici / '../vue-carte/proto.html').read_text()
moteur = moteur[moteur.index('/* carte */'):moteur.index('/* autour de la carte */')]
def remplace(a, b):
    global moteur
    assert moteur.count(a) == 1, a
    moteur = moteur.replace(a, b)
remplace('y<H-100&&!(x<190&&y<100)&&!(x>W-175&&y<44)', 'y<H-14&&!(x<90&&y<34)&&!(x>W-165&&y<44)')
remplace('getBoundingClientRect();W=', 'getBoundingClientRect();if(!r.width)return;W=')
remplace('$("encart")', '$("scene")')
module = '''const Carte=(()=>{const $=id=>document.getElementById(id),cv=$('carte'),g=cv.getContext('2d'),S=()=>DATA.spots[0];let T=14,visible=false,pret=false;
''' + moteur + '''
Promise.all([masque(5),masque(7),document.fonts.load('800 12px B')]).then(()=>{pret=true;if(visible){cadrer();centrer()}});
(function boucle(){if(sale&&visible&&pret){sale=false;dessiner()}requestAnimationFrame(boucle)})();
let vu=false;
return{montre(t,v){if(t!==T){T=t;sale=true}const ouvre=v&&!visible;visible=v;if(ouvre){cadrer();if(!vu&&pret){vu=true;centrer()}sale=true}},centrer(){if(visible&&pret)centrer()},cadrer(){if(visible)cadrer()},etat:()=>({zoom,lon:lonOf(vue.x),pret})}})();'''
html = html.replace('__IMG2D__', img2d).replace('__DONNEES_CARTE__', donnees).replace('__CARTE__', module)
(ici / 'maquette-interactive.html').write_text(html)
