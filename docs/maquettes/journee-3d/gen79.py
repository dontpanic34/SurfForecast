# La casse dépend de la période (avec lèvre) : plusieurs petits pics en désordre sous 8 s, le pic qui s'ouvre
# des deux côtés de 11 à 14 s (inchangé), et une grande partie de la ligne qui tombe presque d'un coup après 18 s.
# ecart(x,k) : distance au pic le plus proche de la vague k ; pente() : retard de la casse par mètre d'écart.
# Même formule en GLSL et en JavaScript, à changer ensemble. Usage (après gen78) : python3 -I gen79.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
GLSL = """
float pente(){return .72-.69*smoothstep(14.,18.,T);}
float ecart(float x,float k){
  float dx=x-12.-22.*sin(k*2.4),e=abs(dx),c=1.-smoothstep(8.,11.,T);
  if(c>0.){float m=999.,n=floor(dx/46.+.5);
    for(int i=-1;i<2;i++){float j=n+float(i);m=min(m,abs(dx-46.*j-11.*sin(j*2.1+k*1.7))+8.+8.*sin(j*4.3+k*2.9));}
    e=mix(e,m,c);}
  return e;
}`;"""
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'float ecart(' not in h, f + ' : déjà fait'
    h = remplace(h, "float force(){return min(W/45.,1.3);}`;", "float force(){return min(W/45.,1.3);}" + GLSL)
    h = remplace(h, "max(Z0-.72*max(abs(x-xpic(ph))-5.,0.),Z0*.42)", "max(Z0-pente()*max(ecart(x,floor(ph+.5))-5.,0.),Z0*.42)")
    h = remplace(h, "float dx=p.x-xpic(ph),Z0", "float dx=ecart(p.x,floor(ph+.5)),Z0")
    h = remplace(h, "exp(-pow((p.x-xpic(ph))/70.,2.))", "exp(-pow(ecart(p.x,floor(ph+.5))/70.,2.))")
    h = remplace(h, "float xpic(float ph){return 12.+22.*sin(floor(ph+.5)*2.4);}\n", "")
    h = remplace(h, "-.72*max(abs(p.x-12.-22.*sin(id*2.4))-5.,0.)", "-pente()*max(ecart(p.x,id)-5.,0.)")
    # courte période : la mousse baisse vite aussi, sinon les rangs s'empilent et cachent les pics
    h = remplace(h, "float gros=smoothstep(4.,5.6,HB);", "float gros=max(smoothstep(4.,5.6,HB),1.-smoothstep(8.,11.,T));")
    h = remplace(h, "vues=[],gr=st(4,5.6,HB);", "vues=[],gr=Math.max(st(4,5.6,HB),1-st(8,11,T)),pe=.72-.69*st(14,18,T),pc=1-st(8,11,T);")
    h = remplace(h, ",dx=x-xp,zb=Math.max(Z0-.72*Math.max(Math.abs(dx)-5,0),Z0*.42),", ",dx=ecart(x-xp,k,pc),zb=Math.max(Z0-pe*Math.max(dx-5,0),Z0*.42),")
    h = remplace(h, "const casse=(H,T)=>", "const ecart=(dx,k,c)=>{const e=Math.abs(dx);if(!c)return e;let m=999;const n=Math.floor(dx/46+.5);for(let j=n-1;j<n+2;j++)m=Math.min(m,Math.abs(dx-46*j-11*Math.sin(j*2.1+k*1.7))+8+8*Math.sin(j*4.3+k*2.9));return e+(m-e)*c;};\nconst casse=(H,T)=>")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
