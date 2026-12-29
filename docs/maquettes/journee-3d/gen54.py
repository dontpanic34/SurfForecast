# « Avec lèvre » : un pic qui lève, casse au milieu et s'ouvre des deux côtés ; la mousse reste haute au centre.
# Usage (après gen53) : python3 -I gen54.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'float xpic(' not in h, f + ' : déjà fait'
    # la ligne de casse est un V : pointe au large, au pic ; la crête l'atteint d'abord là, puis de chaque côté
    h = remplace(h, "// d : place dans la vague (0 à la crête, négatif devant, côté plage).",
        "float xpic(float ph){return 12.+22.*sin(floor(ph+.5)*2.4);}\n// d : place dans la vague (0 à la crête, négatif devant, côté plage).")
    a = h.index("  float len=12.+13.*H;\n  st=clamp(")
    b = h.index("\n}", a)
    h = h[:b] + """
  if(DR>.5){
    float Z0=clamp(62.+17.*HB*amp,75.,150.);
    zb=max(Z0-.72*max(abs(p.x-xpic(ph))-7.,0.), Z0*.42);
    st=clamp((zb-p.y+4.*(sn(vec2(p.x*.07,ph*.9))-.5))/(9.+4.*H),0.,1.);
  }""" + h[b:]
    # l'amas de mousse, haut au centre
    h = remplace(h, "float y=mix(green,bore,smoothstep(.35,1.,st));",
        "bore*=1.+DR*(.95*exp(-pow((p.x-xpic(ph))/38.,2.))*(.8+.4*sn(vec2(p.x*.045,t*1.1))));\n  float y=mix(green*(1.+.3*DR*exp(-pow((p.x-xpic(ph))/70.,2.))),bore,smoothstep(.35,1.,st));")
    # faces propres autour du pic
    h = remplace(h, "y+=(.45-.25*smoothstep(6.,14.,T))*H*cross", "y+=(1.-.75*DR)*(.45-.25*smoothstep(6.,14.,T))*H*cross")
    h = remplace(h, "float x=a.x+HX, s=a.y, d,st,zb,ph,amp, len=12.+13.*H;", "float x=a.x+HX, s=a.y, d,st,zb,ph,amp, len=9.+4.*H;")
    h = remplace(h, "*(.25+.7*sn(vec2(x*.3,t*2.2)))", "*(.5+.9*sn(vec2(x*.3,t*2.2)))")
    # le voile d'embruns que le vent de terre rabat vers le large, au-dessus des deux lèvres
    h = remplace(h, "  gl_Position=m*vec4(o,1.);\n}`;\nconst lvFS", """  if(GB>1.5){
    float voile=smoothstep(.02,.15,st)*(1.-smoothstep(.6,.95,st))*smoothstep(-2.,14.,z)*smoothstep(.7,1.6,Y)*max(0.,-onsh())*smoothstep(3.,14.,W+6.);
    voile=max(voile, env*.55*(1.-max(0.,onsh())));
    float n=sn(vec2(x*.22,t*1.7));
    o=vec3(x+s*s*3.*(n-.5), Y*(1.+s*(.6+1.1*n)), z+s*s*Y*1.9+TZ);
    E=voile; D=length(eye-o);
  }
  gl_Position=m*vec4(o,1.);
}`;
const lvFS""")
    h = remplace(h, "  if(GB>.5){\n    float boum=", "  if(GB>.5&&GB<1.5){\n    float boum=")
    h = remplace(h, "  if(GB>.5){\n    float b=fbm", "  if(GB>1.5){\n    float b=fbm(vec2(Q.x*.55+V*1.5,V*3.-t*2.));\n    float a=.9*smoothstep(.03,.25,E)*(1.-V*V)*smoothstep(.12,.6,b);\n    if(a<.015)discard;\n    gl_FragColor=vec4(vec3(.92,.96,.98)*JR,a); return;\n  }\n  if(GB>.5){\n    float b=fbm")
    h = remplace(h, "for(const g of[0,1]){", "for(const g of[0,1,2]){")
    h = remplace(h, "mix(vec3(.015,.2,.25),vec3(.15,.64,.58),", "mix(vec3(.012,.14,.19),vec3(.11,.52,.49),")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
