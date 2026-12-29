# Bords nets de la vague : lissage des contours (anticrénelage) sur la mer, et départ à 75 % de la netteté au lieu de 50 %.
# Plus de reflet du ciel ni de scintillement sur l'eau en vues Dune et Bord ; le reflet reste en vue du ciel (demande du propriétaire). Vus sur la tranche des crêtes, ils faisaient
# des traits blancs hachés. À la place, une teinte douce qui ne dépend ni des rides ni de la pente, et s'efface vers les crêtes.
# La netteté continue de baisser toute seule si le téléphone peine.
# Usage (après gen75) : python3 -I gen76.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "const cv=$('mer'),gl=cv.getContext('webgl',{antialias:false,", "const cv=$('mer'),gl=cv.getContext('webgl',{antialias:true,")
    h = remplace(h, "qual=Q.has('h')?1:.5;", "qual=+Q.get('q')||(Q.has('h')?1:.75);")
    a = h.index("  vec3 rr=reflect(-v,n); rr.y=abs(rr.y);\n"); b = h.index("  // Le blanc : la lèvre qui se jette", a)
    vieux = h[a:b]
    h = h[:a] + """  // Vue du ciel : reflet d'origine. Dune et Bord : teinte du ciel, unie, et les rides ne donnent qu'un léger relief.
  float HAUT=smoothstep(25.,60.,eye.y);
  float hc=clamp(h/max(1.28*HB,.1),0.,1.5), pl=1.-.9*smoothstep(.15,.7,hc);
  vec3 uni=mix(col, sky(vec3(-v.x,max(abs(v.y),.12),-v.z)), (.34+.16*smoothstep(80.,900.,far))*pl);
  uni*=1.+(ra*1.3+aa*.35)*k*(.35+.65*min(rough*2.,1.));
""" + vieux + "  col=mix(uni,col,HAUT);\n" + h[b:]
    # le dos des crêtes, large d'un pixel, ne s'éclaire plus en turquoise
    h = remplace(h, "smoothstep(.45,1.1,h/max(1.28*HB,.1))*smoothstep(0.,.18,-hz/e);", "smoothstep(.45,1.1,h/max(1.28*HB,.1))*smoothstep(0.,.18,-hz/e)*(1.-DR*(1.-smoothstep(25.,60.,eye.y)));")
    h = remplace(h, "col=mix(col, vec3(.16,.66,.55), thin*.65);", "col=mix(col, vec3(.16,.66,.55), thin*.65*(1.-DR*(1.-smoothstep(25.,60.,eye.y))));")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
