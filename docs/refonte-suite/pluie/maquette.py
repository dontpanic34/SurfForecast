#!/usr/bin/env python3
"""Maquette « refaire la pluie » (3D). Fabrique deux copies de mer3d.html où seul le dessin de la pluie change.
Usage : git show origin/unified:app/src/main/assets/mer3d.html > <dossier>/mer3d.html ; python3 maquette.py <dossier>
(<dossier> doit aussi contenir les autres fichiers de app/src/main/assets). Aucun code de l'appli n'est modifié."""
import sys, re, pathlib
d = pathlib.Path(sys.argv[1]); src = (d / 'mer3d.html').read_text()
debut = src.index('void main(){\n  float y=1100.'); fin = src.index('}`));', debut) + 1
commun = '''float H(vec2 i){return fract(sin(dot(i,vec2(127.1,311.7)))*43758.5453);}
float B(vec2 x){vec2 i=floor(x),f=fract(x);f=f*f*(3.-2.*f);return mix(mix(H(i),H(i+vec2(1,0)),f.x),mix(H(i+vec2(0,1)),H(i+vec2(1,1)),f.x),f.y);}
'''
# A « Au large » : aucune goutte ; des rideaux de pluie sous les nuages, jusqu'à l'horizon, qui glissent lentement.
A = commun + '''void main(){float v=(p.y+hy)/(2.*hy), u=p.x/868.-tan(inc.y)*.55*(v-.29);
  float g=u+tm*.012;
  float col=smoothstep(.36,.68,B(vec2(g*5.5,tm*.03))*.65+B(vec2(g*11.,v*2.))*.35);
  float fil=.72+.28*B(vec2(g*90.,v*3.-tm*.5));
  float haut=smoothstep(.02,.16,v), bas=1.-smoothstep(.285,.34,v);
  float a=col*fil*haut*bas*.5 + .13*exp(-pow((v-.29)/.045,2.));
  a*=clamp(op.y,0.,1.);
  gl_FragColor=vec4(vec3(.50,.56,.63)*a,a);}'''
# B « Fine » : peu de gouttes, pâles, lentes, qui s'effacent avant la plage ; les vagues restent lisibles.
Bs = '''void main(){
  float y=1100.*p.y/(1100.*cos(inc.x)+p.y*sin(inc.x)), x=p.x*(1100.-y*sin(inc.x))/1100.-tan(inc.y)*.55*y;vec2 q=vec2(x,y);float v=(p.y+hy)/(2.*hy);
  float g=max(smoothstep(.04,.6,texture2D(n,q/520.+vec2(.34,-ch.x)).r),.7*smoothstep(.1,.7,texture2D(n,q/800.-vec2(0.,ch.y)).r));
  float f=mix(1.,.3,smoothstep(.25,.65,v));
  float a=g*op.y*.5*f + .07*op.y*exp(-pow((v-.29)/.06,2.));
  gl_FragColor=vec4(vec3(.80,.85,.91)*a,a);}'''
for nom, sh, vit in (('a', A, '1.'), ('b', Bs, '.38')):
    s = src[:debut] + sh + src[fin:]
    s = s.replace('uniform vec4 op,ch;uniform sampler2D n;', 'uniform vec4 op,ch;uniform sampler2D n;uniform float hy,tm;')
    s = s.replace("g.uniform2f(g.getUniformLocation(P,'inc')", "g.uniform1f(g.getUniformLocation(P,'tm'),performance.now()/1000);g.uniform2f(g.getUniformLocation(P,'inc')")
    s = s.replace('const vit=1+Math.min(.5,f/160);', 'const vit=(1+Math.min(.5,f/160))*%s;' % vit)
    (d / ('pluie_%s.html' % nom)).write_text(s)
