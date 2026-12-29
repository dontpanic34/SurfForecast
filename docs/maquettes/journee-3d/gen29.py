# Vue du ciel : un doigt posé, l'autre tourne autour, et la caméra pivote autour du bord de plage, sur un tour complet.
# Le geste choisit au départ entre pincer (zoom) et tourner. L'angle s'efface en descendant vers « Bord ».
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep("let FA=270;","let FA=270,cap=(+Q.get('r')||0)*Math.PI/180,tour=cap,tourV=cap;")
# Le ciel tourne avec la caméra ; le soleil reste à sa place dans le monde.
rep("uniform float t,cov,ra,el,sx;","uniform float t,cov,ra,el,sx,cap;")
rep(" vec3 d=normalize(vec3(p.x*1.05,p.y*.95+.035,1.));"," vec3 d=normalize(vec3(p.x*1.05,p.y*.95+.035,1.)); d.xz=vec2(d.x*cos(cap)+d.z*sin(cap),d.z*cos(cap)-d.x*sin(cap));")
rep("gl.uniform1f(U('sx'),","gl.uniform1f(U('cap'),cap);gl.uniform1f(U('sx'),")
# Caméra : l'œil tourne autour d'un point du rivage, à la hauteur du repère de la ville.
rep("eye=[m[0]+cx,m[1],m[2]];yaw=m[3];","""if(za>.5)tourV=Math.round(tour/6.28319)*6.28319;tour+=(tourV-tour)*(Q.has('h')?1:1-Math.exp(-dt/90));if(Math.abs(tourV-tour)<1e-4){tour=tourV=Math.atan2(Math.sin(tourV),Math.cos(tourV));}
 {const f=Math.max(0,1-zc/.6),a=cap=tour*f*f*(3-2*f),X0=20,Z0=-60,dx=m[0]-X0,dz=m[2]-Z0;eye=[X0+cx+dx*Math.cos(a)-dz*Math.sin(a),m[1],Z0+dx*Math.sin(a)+dz*Math.cos(a)];yaw=m[3]+a;}card.style.touchAction=Math.abs(cap)>.2?'none':'pan-y';""")
rep("x=w>1?434*(1+q(0)/w):434","x=w>1?434*(1+q(0)/w):q(0)>0?9999:-9999")
# Un doigt longe toujours la côte, quel que soit l'angle : vue de côté, c'est le mouvement vertical qui compte.
rep("const d=(e.clientX-cote3.x)/cote3.l,","const d=((e.clientX-cote3.x)*Math.cos(cap)-(e.clientY-cote3.y)*1.4*Math.sin(cap))/cote3.l,")
rep("cote3.x=e.clientX;","cote3.x=e.clientX;cote3.y=e.clientY;")
rep("cote3={x:e.clientX,","cote3={x:e.clientX,y:e.clientY,")
# Deux doigts : pincer ou tourner, le premier des deux mouvements qui se voit.
rep("{let d0=0,z0=1;","{let d0=0,z0=1,a0=0,mode='';const ang=e=>Math.atan2(e.touches[1].clientY-e.touches[0].clientY,e.touches[1].clientX-e.touches[0].clientX);")
rep("d0=ec(e);z0=za;pince();","d0=ec(e);z0=za;a0=ang(e);mode=za<.3?'':'zoom';pince();")
rep("e.preventDefault();zoomer(z0+Math.log2(ec(e)/d0)*.9);","""e.preventDefault();const a=ang(e),da=Math.atan2(Math.sin(a-a0),Math.cos(a-a0)),l=Math.log2(ec(e)/d0);
  if(!mode){if(Math.abs(da)>.12&&Math.abs(da)>Math.abs(l)*.6){mode='tour';a0=a;}else if(Math.abs(l)>.2){mode='zoom';d0=ec(e);}return;}
  if(mode==='tour'){a0=a;tourV-=da;}else zoomer(z0+Math.log2(ec(e)/d0)*.9);""")
# Autour de la photo : la forêt continue jusqu'à l'horizon et se fond dans la brume, il n'y a plus de bord du monde.
rep("precision highp float;varying vec2 P;uniform sampler2D img;uniform vec3 JR;","precision highp float;varying vec2 P;uniform sampler2D img;uniform vec3 JR,HZ,eye;")
rep("uniform vec3 JR,HZ,eye;","uniform sampler2D grain;uniform vec3 JR,HZ,eye;")
rep("  if(near>0.) c=mix(","  float loin=length(eye.xz-P),g1=texture2D(grain,P*.0009).r,g2=texture2D(grain,P*.006+.3).r;\n  if(P.y<-60.) c=mix(vec3(.17,.215,.13),vec3(.33,.36,.24),clamp(.25+.75*(g1-.5)+.9*(g2-.5)*(1.-smoothstep(600.,3500.,loin)),0.,1.));\n  if(near>0.) c=mix(")
rep("  return c*JR;\n","  return mix(c*JR,HZ,.9*smoothstep(500.,6000.,loin));\n")
# Vue du ciel, image réduite : un pixel de la mer peut manquer juste sous le ciel ; le ciel descend un peu plus derrière elle (plus de trait gris).
rep("(hor-S+(S-hor)*.012)","(hor-S+(S-hor)*.035)")
rep("let landG=null,","const foretG=grid([-14000,-5000,-2090,2090,5000,14000],[-14000,-5000,-2000,-540,-60,60]),foretH=buf(new Float32Array(foretG.zs.flatMap((z,r)=>foretG.xs.map((x,c)=>r<4?5:c>1&&c<4?-20:r<5?2:-2))));\nlet landG=null,")
rep("sol(land);attr(land,'a',landG.vb,2);","sol(land);attr(land,'a',foretG.vb,2);attr(land,'h',foretH,1);gl.bindBuffer(34963,foretG.ib);gl.drawElements(4,foretG.n,5123,0);attr(land,'a',landG.vb,2);")
open('src.html','w').write(s)
