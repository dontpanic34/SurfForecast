# Bloc du bas : km/h à côté du chiffre, houle et période secondaires, kJ sous la période, eau en haut ; toucher le vent change l'unité, toucher la houle ouvre le détail.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
i=s.index('<div class="gh"><span>Houle</span>');j=s.index('<div class="gw" id="gw">')
F='<path d="M0-16L11 14 0 7-11 14Z" fill="%s"/>'
s=s[:i]+'<div class="gh" id="gh"><span>Houle</span><b><i class="vh"></i><small>m</small></b><svg class="fh" viewBox="-17 -17 34 34"><g transform="rotate(115)">'+F%'#fff'+'</g></svg><p class="se"><i id="h2"></i> m <svg width="22" height="22" viewBox="-17 -17 34 34"><g id="f2">'+F%'#c9b3ff'+'</g></svg></p></div>'+s[j:]
rep('<span>🌡️ Eau 12°</span></div></div>','<p class="se"><i id="p2"></i> s</p><span><i class="kj"></i> kJ</span></div><div id="det" hidden></div></div>')
rep('<span id="mC"></span>','<span>Eau 12°</span><span id="mC"></span>')
rep("gap:24px;align-items:center}","gap:20px;align-items:center}")
rep('</style></head>','''#dos .gh{position:relative;text-align:left!important;min-width:215px}#dos .gh>span{width:150px;text-align:center}#dos b{white-space:nowrap}#dos .gh .fh{position:absolute;left:172px;top:50px;width:40px;height:40px}
#dos .gp,#dos .gh{height:170px}#dos .se{margin:0;font-size:27px;line-height:30px;font-weight:700;color:#c9b3ff;white-space:nowrap;text-shadow:0 1px 4px #000c}#dos .gh .se{width:150px;text-align:center}#dos .se svg{vertical-align:-3px}#dos .se i,#det i{font-style:normal}
#dos .gw{grid-template-columns:200px 176px!important;bottom:22px!important}#dos .gw>div{white-space:nowrap;display:flex;align-items:baseline}
#det{position:absolute;left:18px;bottom:196px;background:#0a1822e0;border:2px solid #ffffff30;border-radius:22px;padding:14px 20px;font-size:25px;line-height:37px;font-weight:600;color:#fff;white-space:nowrap}#det[hidden]{display:none}#det em{font-style:normal;color:#c9b3ff}
</style></head>''')
# Unités du vent : km/h, nœuds, Beaufort. Le choix est gardé.
rep("let force=Q.get('w')","""const UN=[['km/h',v=>v],['nds',v=>Math.round(v*.539957)],['Bft',v=>[1,6,12,20,29,39,50,62,75,89,103,118].filter(s=>v>=s).length]];let un=0;try{un=+localStorage.getItem('uniteVent')||0}catch(e){}if(Q.has('u'))un=+Q.get('u');const uv2=v=>UN[un][1](v);
// Houle secondaire d'exemple : hauteur, période, provenance.
const S2=i=>[.5+.3*Math.sin(i/5),Math.round(8+Math.sin(i/6)),232+8*Math.sin(i/4)],HD=295,nomDir=d=>ROSE[Math.round(d/22.5)%16];
let force=Q.get('w')""")
rep("<div><b>${wv(i)}</b><small>km/h</small></div>","<div><b>${uv2(wv(i))}</b><small>${UN[un][0]}</small></div>")
rep('</p><p>raf. ${r}</p>`;$(\'gv\')','</p><p>raf. ${uv2(r)}</p>`;$(\'gv\')')
rep("document.querySelectorAll('.vt').forEach(e=>e.textContent=p);","document.querySelectorAll('.vt').forEach(e=>e.textContent=p);{const[a,b,d]=S2(Math.max(0,sel));$('h2').textContent=vg(a);$('p2').textContent=b;$('f2').setAttribute('transform','rotate('+(d+180)+')');$('det').innerHTML='Principale : '+vg(h)+' m · '+p+' s · '+nomDir(HD)+' ('+HD+'°)<br><em>Secondaire : '+vg(a)+' m · '+b+' s · '+nomDir(d)+' ('+Math.round(d)+'°)</em>';}")
# Un simple toucher (sans glisser) sur un bloc.
rep("cote3={x:e.clientX,","toucher={x:e.clientX,y:e.clientY,t:e.timeStamp};cote3={x:e.clientX,")
rep("card.onpointerup=card.onpointercancel=e=>{if(!e.isPrimary)return;","""let toucher=null;const dans=(k,e)=>{const r=$(k).getBoundingClientRect();return e.clientX>=r.left&&e.clientX<=r.right&&e.clientY>=r.top-6&&e.clientY<=r.bottom+6;};
const tape=e=>{if($('det').hidden===false){$('det').hidden=true;if(dans('gh',e))return;}if(dans('gw',e)){un=(un+1)%3;try{localStorage.setItem('uniteVent',un)}catch(x){}sel=-1;ui();}else if(dans('gh',e))$('det').hidden=false;};
card.onpointerup=card.onpointercancel=e=>{if(!e.isPrimary)return;if(e.type==='pointerup'&&toucher&&cote3&&e.timeStamp-toucher.t<400&&Math.hypot(e.clientX-toucher.x,e.clientY-toucher.y)<9)tape(e);toucher=null;""")
rep("const pince=()=>{down=false;cote3=null;","const pince=()=>{down=false;cote3=null;toucher=null;")
rep("if(Q.has('v'))za=+Q.get('v');","if(Q.has('v'))za=+Q.get('v');if(Q.has('det'))$('det').hidden=false;")
rep("T(xx,760,v,z?28:24","T(xx,760,uv2(v),z?28:24")
open('src.html','w').write(s)
