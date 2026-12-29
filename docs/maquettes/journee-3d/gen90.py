# L'eau plus crédible. La photo de mer et la photo d'écume étaient déjà dans la page, chargées, mais jamais dessinées (vieil essai A/B/C) :
# - la photo de mer donne le grain (rides, clapot) à deux échelles, en clair et sombre seulement, sans sa couleur ;
#   elle court avec le vent, se calme sans vent, suit la pente des faces, et s'estompe toute seule au loin (images réduites) ;
# - l'eau prend la couleur du ciel de l'heure (rosée au lever), et l'horizon n'est plus une barre noire ;
# - la photo d'écume dessine la dentelle derrière les vagues et au bord, à la place des taches floues ;
# - en vue Bord, la mousse des vagues a un grain fin, qui disparaît en s'éloignant.
# Forme, vitesse, casse des vagues et caméra : inchangées. Le reflet reste réservé à la vue du ciel.
# Usage (après gen88) : python3 -I gen90.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
def bloc(h, a, z, b):
    assert h.count(a) == 1, (h.count(a), a)
    i = h.index(a); j = h.index(z, i)
    return h[:i] + b + h[j:]
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'float ride(' not in h, f + ' : déjà fait'
    # --- la mer : fonctions
    h = remplace(h, "uniform sampler2D eau,ecm;uniform float WE;", "uniform sampler2D eau,ecm;")
    h = remplace(h, "gl.uniform1f(U('WE'),window.__eau||0);", "")
    h = bloc(h, "float cells(vec2 p){", "vec3 sky(vec3 r)", "")
    h = remplace(h, "float tex0(vec2 p){return texture2D(ecm,p/19.+vec2(0.,t*.03)).g;}\n", """// La photo de mer en clair et sombre, centrée sur 0. La photo d'écume : 1 dans les filets, 0 dans les trous.
float ride(vec2 u){float l=dot(texture2D(eau,u).rgb,vec3(8.));return l<.5?0.:clamp(l-7.4,-2.2,2.6);}
float filet(vec2 u){return texture2D(ecm,u).g;}
""")
    # --- le grain de l'eau
    h = bloc(h, "  // Rides : crêtes en travers du vent", "  float depth=", """  // Vue du ciel : rides et reflet d'origine. Dune et Bord : ni reflet ni scintillement, une teinte du ciel que le grain module.
  float HAUT=smoothstep(25.,60.,eye.y);
  float rough=wk*(.62+.38*onsh());
  vec2 wp=vec2(dot(p,WD), dot(p,vec2(-WD.y,WD.x)));
  // Le grain vient de la photo de mer, lue à deux échelles qui se croisent. Vu de près du sol, il suit aussi la hauteur :
  // il monte sur les faces au lieu de s'y étirer. Les risées : de grandes plaques plus ou moins ridées.
  vec2 sp=vec2(p.x,(p.y+h*1.8*(1.-HAUT))*mix(.6,1.,HAUT));
  vec2 g1=vec2(dot(sp,vec2(-WD.y,WD.x)),dot(sp,WD)-t*(.5+2.2*wk))/mix(47.,90.,HAUT), g2=vec2(.8*sp.x-.6*sp.y+t*.35,.6*sp.x+.8*sp.y+t*(.45+.8*wk))/mix(19.,37.,HAUT);
  float ris=vt(wp*vec2(.021,.010)+vec2(-t*.03,3.)), gr=(.62*ride(g1)+.55*ride(g2))*(.55+.9*ris), calme=.52+.48*smoothstep(.05,.55,rough);
  vec3 n=normalize(vec3(-hx/e,1.,-hz/e));
  if(HAUT>0.){
    vec2 q=vec2(wp.x*.20-t*(.3+1.2*wk), wp.y*.085);
    float r=vt(q), ra=(vt(q+vec2(.25,0.))-r)*k, rb=(vt(q+vec2(0.,.25))-r)*.5*k, chop=.10+1.7*rough;
    n=normalize(vec3(-hx/e-(ra*WD.x-rb*WD.y)*chop+gr*.045*calme*k, 1., -hz/e-(ra*WD.y+rb*WD.x)*chop+gr*.07*calme*k));
  }
""")
    h = remplace(h, "vec3 col=mix(vec3(.36,.60,.56), vec3(.055,.33,.38), smoothstep(.6,3.,depth));", "vec3 col=mix(vec3(.38,.595,.575), vec3(.075,.325,.375), smoothstep(.6,3.,depth));")
    h = remplace(h, "col=mix(col, vec3(.035,.17,.27), smoothstep(3.,14.,depth));", "col=mix(col, vec3(.045,.185,.265), smoothstep(3.,14.,depth));")
    h = bloc(h, "  vec2 ew=vec2(dot(p,WD),dot(p,vec2(-WD.y,WD.x)));", "  vec3 v=normalize(eye-P)", "")
    # --- la face : moins de rayures verticales, et moins noire au loin
    h = remplace(h, "col=mix(col,fa*(.86+.28*mix(.5,str,k)),fz*.9);", "col=mix(col,fa*(.94+.12*mix(.5,str,k)),fz*mix(.9,.45,loin));")
    h = remplace(h, "  if(DR>.5){\n    // la face : sombre au pied", "  float loin=smoothstep(200.,1100.,far);\n  if(DR>.5){\n    // la face : sombre au pied")
    # --- teinte du ciel (sol) ou reflet (ciel)
    h = bloc(h, "  // Vue du ciel : reflet d'origine. Dune et Bord", "  // Le blanc : la lèvre qui se jette", """  float hc=clamp(h/max(1.28*HB,.1),0.,1.5), pl=1.-mix(.86,.35,loin)*smoothstep(.15,.7,hc);
  // La teinte du ciel est celle de l'heure (HZ, déjà éclairée : on retire JR, remis à la fin).
  vec3 uni=col;
  if(HAUT<1.){
    vec3 cl=mix(sky(vec3(-v.x,max(abs(v.y),.12),-v.z)), min(HZ/JR,vec3(1.1)), .35);
    float am=gr*calme*mix(1.,.6,loin);
    uni=mix(col, cl, clamp((.30+.14*loin)*pl+am*(.045+.075*pl),0.,.8))*(1.+am*.17);
  }
  if(HAUT>0.){
    vec3 rr=reflect(-v,n); rr.y=abs(rr.y);
    col*=1.+gr*calme*.13;
    col=mix(col, sky(rr), clamp(fr*1.15+.04,0.,.75));
    // Scintillement du soleil sur les rides.
    col+=vec3(1.,.93,.8)*pow(max(dot(rr,sun),0.),90.)*.4*k*k;
    col+=vec3(1.,.95,.85)*pow(max(dot(reflect(-sun,n),v),0.),90.)*.6;
  }
  col=mix(uni,col,HAUT);
""")
    # --- l'écume laissée derrière : des plaques, et dans les plaques la dentelle de la photo
    h = remplace(h, "  float trail=zone*smoothstep(th,th+.16,pat)*(1.-.45*use);\n", """  vec2 fe=vec2(fn,lace)*2.5;
  vec2 pe=vec2(pd.x,pd.y*mix(.55,1.,HAUT))+fe;
  float lg=max(filet(pe/mix(25.,34.,HAUT)), .75*filet(vec2(.8*pe.x+.6*pe.y,-.6*pe.x+.8*pe.y)/11.+.37));
  float web=smoothstep(.03,.62,lg);
  float trail=zone*smoothstep(th-.10,th+.14,pat)*((.30+.30*HAUT)*(1.-use)+.85*web)*(1.-.45*use);
""")
    h = bloc(h, "  if(WE>1.5){float lg=", "  if(DR>.5){levre=0.;", "")
    h = remplace(h, "smoothstep(.52,.74,lace*.7+fn*.4)*.5*smoothstep(0.,.3,H));", "smoothstep(.40,.66,lace*.7+fn*.4)*web*.75*smoothstep(0.,.3,H));")
    h = bloc(h, "    vec2 w=p*.23+vec2(fn,lace)*1.6", "    float dense=", "")
    h = bloc(h, "  if(WE>1.5){float tr=", "  // Le bord : la lame monte", "")
    # --- grain fin de la mousse, seulement de près
    h = remplace(h, "  col=mix(col, white, foam);\n", """  float pres=(1.-smoothstep(80.,135.,far))*step(.02,foam);
  if(pres>0.){vec2 fp=acc>.5?pv:pp;float m1=vt(fp*vec2(4.3,3.1));white*=1.+pres*.22*(m1-.5);foam*=1.-pres*.5*(1.-foam)*(1.-m1);}
  col=mix(col, white, foam);
""")
    h = remplace(h, "  jour=2.*jour-.95;", """  // de près (vue Bord) : le grain fin des bulles, éclairé comme le reste ; plus loin il fourmillerait, il s'efface
  float pres=1.-smoothstep(80.,135.,I.y),ecl=0.;
  if(pres>0.){vec2 mp=RO*pf*vec2(3.1,2.7)+g;float m0=vt(mp),m1=vt(mp*2.3+3.7);
    ecl=pres*(.33*(m0+.5*m1-vt(mp+vec2(-.20,.42))-.5*vt(mp*2.3+vec2(3.2,4.6)))+.10*(m1-.5));
    corps*=1.-pres*.8*(1.-corps)*(1.-m1);}
  jour=2.*jour-.95;""")
    h = remplace(h, "vec3(1.,.995,.975),clamp(jour,0.,1.));", "vec3(1.,.995,.975),clamp(min(jour,1.-.07*pres)+ecl,0.,1.));")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
