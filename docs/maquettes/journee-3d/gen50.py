# Bouton d'essai « Eau A/B/C » : A = eau d'avant (par défaut), B = eau Gemini et écume d'avant,
# C = eau Gemini, déferlante blanche comme avant, dentelle Gemini seulement derrière la vague et au bord.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
rep("uniform sampler2D eau,ecm;","uniform sampler2D eau,ecm;uniform float WE;")
rep("col*=mix(vec3(1.),det,.9);","det=mix(vec3(1.),det,step(.5,WE));col*=mix(vec3(1.),det,.9);")
rep("clamp(fr*1.15+.04,0.,.68));","clamp(fr*1.15+.04,0.,mix(.75,.68,step(.5,WE))));")
a=s.index("vec2 w=p+vec2(fn,lace)*5.+vec2(0.,t*.5);");b=s.index("float dense=",a)
s=s[:a]+"""vec2 w=p*.23+vec2(fn,lace)*1.6+vec2(0.,t*.12);
    float web=(1.-smoothstep(.0,.42,cells(w*.7)))*.7+(1.-smoothstep(.0,.5,cells(w*1.8+4.)))*.3;
    """+s[b:]
rep("float torn=clamp(foam*(.18+1.75*web)+dense*.55,0.,1.);","float torn=clamp(foam*(.5+1.1*web)+dense*.6,0.,1.);")
# l'écume Gemini ne touche que la traîne et le bord
rep("float foam=clamp(max(levre,roll)+trail*.9,0.,1.)*smoothstep(0.,.3,H);",
 "if(WE>1.5){float lg=max(texture2D(ecm,(pd+vec2(fn,lace)*4.)/21.).g,.85*texture2D(ecm,vec2(.8*pd.x+.6*pd.y,-.6*pd.x+.8*pd.y)/9.5+.37).g);trail=zone*smoothstep(.08,.6,lg)*(1.-.5*use);}\n"
 "  float foam=clamp(max(levre,roll)+trail*.9,0.,1.)*smoothstep(0.,.3,H);")
i=s.index("white*=.80+.28*texture2D(ecm");j=s.index("col=mix(col, white, foam);",i);s=s[:i]+s[j:]
i=s.index("\n  // Dentelle qui traîne entre les vagues et au bord.");j=s.index("*smoothstep(0.,.3,H));",i)+len("*smoothstep(0.,.3,H));")
s=s[:i]+"""
  if(WE>1.5){float tr=texture2D(ecm,p/17.+vec2(t*.004,t*.025)).g;col=mix(col,vec3(.92,.95,.96),smoothstep(.15,.6,tr)*(1.-smoothstep(6.,26.+14.*H,p.y))*.75*smoothstep(0.,.3,H));}"""+s[j:]
rep("gl.uniform1i(U('eau'),14);","gl.uniform1f(U('WE'),window.__eau||0);gl.uniform1i(U('eau'),14);")
# Essai en pause à la demande du propriétaire : pas de bouton, seul le rendu A (celui d'avant) est affiché.
open('src.html','w').write(s)
