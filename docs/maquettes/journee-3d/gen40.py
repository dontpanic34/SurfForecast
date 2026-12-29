# Thème clair (le bouton soleil, ou ?theme=clair) : les couleurs claires de l'appli (Color.kt). La 3D et ses chiffres ne changent pas.
# Aussi : lever / coucher du soleil tout en bas à droite de la carte Motivation (Modèles prend sa place) ;
# plus de pastille devant la phrase : la 1re ligne est écrite dans la couleur de la note (ScoreBand.textColor de l'appli).
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep("T(860,559,$('sol').textContent,22,'end','#dbe7ee');","$('hsol').textContent=$('sol').textContent;")
rep('<div id="haut"><div class="mot">','<div id="haut"><span id="hsol"></span><div class="mot">')
BG,SF,VAR,INK,INK2,ACT='#c5d3e2','#d9e3ee','#c9d6e4','#0c2433','#44606f','#134b73'
def f(sel,dec): return ','.join(('body.clair' if x.strip().startswith('.t') else 'body.clair ')+x.strip() for x in sel.split(','))+'{'+dec+'}\n'
css='#hsol{position:absolute;right:14px;top:92px;font-size:19px;line-height:28px;font-weight:700;color:#dbe7ee;white-space:nowrap}#haut #ph2{white-space:nowrap}\n#card #pas{left:auto!important;right:22px!important}\n'
css+='#haut #ph::before{display:none!important}#haut #ph{color:var(--nt,#fff)!important;font-weight:800}\n'
css+=f('#s',f'background:{BG}!important')+f('#haut,#jours',f'background:{SF}!important;color:{INK}')
css+=f('#haut *',f'color:{INK}!important;text-shadow:none!important')+f('#haut #ph2,#haut #hsol',f'color:{INK2}!important')+f('#haut #ph','color:var(--nc)!important')
css+=f('#haut .mot i',f'background:{ACT}!important')+f('#haut svg [stroke="#0a141c"]',f'stroke:{SF}')
# carte marée / vent / houle
for a,b in [('#10222d',SF),('#163a4d',VAR),('#1a2d38','#a9bccd')]: css+=f(f'#g rect[fill="{a}"]',f'fill:{b}')
for a,b in [('#fff',INK),('#dbe7ee',INK),('#9fb1bd',INK2),('#8ea3b0',INK2),('#a9bcc8',INK2),('#8fdcfb',ACT)]: css+=f(f'#g text[fill="{a}"]',f'fill:{b}')
css+=f('#g text[stroke="#10222d"]',f'stroke:{SF}')
# vent : des teintes lisibles sur fond clair (SurfUnitsHelper.windTextColor)
for a,b in [('#ffd83b','#a87b00'),('#ff9a1f','#e65100'),('#ff5a55','#c62828')]:
    css+=f(f'#g [fill="{a}"]',f'fill:{b}')+f(f'#g [stroke="{a}"]',f'stroke:{b}')+f(f'#jours .vj>div[style*="{a}"]',f'color:{b}!important')
css+=f('#jours .vj>div[style*="#2bd47a"]','color:#0f7a48!important')
css+=f('#g [stroke="#ffffff1c"],#g [stroke="#ffffff1a"]',f'stroke:{INK}26')+f('#g path[stroke="#38bdf8"]','stroke:#1272b0')+f('#g path[fill="#38bdf8"]','fill:#1f86c4')
css+=f('#g path[stroke^="url"]',f'filter:drop-shadow(0 0 1.5px {INK}cc)')
css+=f('#g circle[fill="#fff"]',f'stroke:{INK}')+f('#g rect[stroke="#fff"]',f'stroke:{INK}')
css+=f('#g rect[fill="#92dcfb"]',f'fill:{ACT}')+f('#g text[fill="#08141f"]','fill:#fff')
css+=f('#card #pg i',f'background:{INK}99;box-shadow:none')+f('#card #pas',f'background:#fff!important;color:{INK}!important;border-color:{INK}33!important')
# semaine
css+=f('#jours .r>div',f'color:{INK}')+f('#jours .r>div.on',f'background:{ACT}!important;color:#fff!important')
css+=f('#jours svg text[fill="#fff"]',f'fill:{INK}')+f('#jours svg text[fill="#8ea3b0"]',f'fill:{INK2}')+f('#jours polyline','stroke:#1272b0')+f('#jours circle','fill:#1272b0;stroke:#fff')+f('#jours .on i','outline:1.500px solid #fff')
# barre du haut (A, B, C) et liste des spots
css+=f('.tA #hl,.tA #hr,.tB #hl,.tB #hr',f'background:{SF}e6!important')+f('#hd button,#hd #tabs b,#hd #hr',f'color:{INK}!important')+f('.tB #hr svg','filter:none')
css+=f('#hd #tabs b.on i',f'background:{ACT}!important;color:#fff!important')+f('.tC #hd #tabs b.on i',f'background:none!important;color:{INK}!important;border-color:{ACT}!important')
css+=f('#menu',f'background:{SF}f7;border-color:{INK}22')+f('#hd #menu button.on',f'color:{ACT}!important')+f('#menu button+button',f'border-color:{INK}1f')
# détail de la houle et fenêtre Modèles
css+=f('#det',f'background:#fffffff2;color:{INK}!important;border-color:{INK}30;text-shadow:none')+f('#det *:not(em)',f'color:{INK}!important;text-shadow:none!important')+f('#det em','color:#6b3fc0!important')
css+=f('#mf',f'background:{SF};color:{INK}')+f('#mf h4,#mf h3 u',f'color:{INK2}')+f('#mf .js div',f'background:{VAR};color:{INK2}')+f('#mf .js b',f'color:{INK}')
css+=f('#mf .js .on',f'background:{ACT};color:#fff')+f('#mf .js .on b','color:#fff')
# les icônes de temps blanches (nuages, pluie) se détachent du fond clair
css+=f('#haut .met',f'filter:drop-shadow(0 0 1.200px {INK}b0)')+f('#g text.emo',f'filter:drop-shadow(0 0 1.200px {INK}b0)')
# les boutons d'essai gardent leur couleur (posés sur fond sombre)
css+='body.clair #haut #phx,body.clair #hd #tt{color:#8fdcfb!important}\n'
rep('</style></head>',css+'</style></head>')
# La 2e ligne ne perd rien à cause du soleil : si elle est trop longue, seule sa taille baisse un peu.
rep('</body>',"""<script>(()=>{const B=document.body,$i=i=>document.getElementById(i);if(new URLSearchParams(location.search).get('theme')==='clair')B.classList.add('clair');
const t=document.querySelector('#hd [aria-label="Thème"]');for(const n of['pointerdown','pointerup','touchstart'])t.addEventListener(n,e=>e.stopPropagation());
t.addEventListener('click',e=>{e.stopPropagation();B.classList.toggle('clair');});
// Couleur de la note : [sur fond sombre (ScoreBand.textColor), sur fond clair].
const NT={'155,28,49':['#ff6f86','#9b1c31'],'229,57,53':['#ff5a55','#c62828'],'255,154,31':['#ff9a1f','#b85400'],'255,210,31':['#ffd21f','#7d6200'],'26,156,130':['#3fd0b0','#0b6e5b'],'43,212,122':['#2bd47a','#127a45'],'15,138,82':['#1faa68','#0a5c37']};
const h=$i('haut'),teinte=()=>{const n=h.style.getPropertyValue('--n').replace(/ /g,''),c=NT[n]||['#fff','#0c2433'];if(h.style.getPropertyValue('--nt')!==c[0]){h.style.setProperty('--nt',c[0]);h.style.setProperty('--nc',c[1]);}};
new MutationObserver(teinte).observe(h,{attributes:true,attributeFilter:['style']});teinte();
const p=$i('ph2'),tient=()=>{p.style.fontSize='';const max=868-24-14-12-$i('hsol').offsetWidth;for(let f=22.5;p.scrollWidth>max&&f>=17;f-=.5)p.style.fontSize=f+'px';};
window.tient=tient;const g=$i('g'),ombre=()=>{for(const x of g.querySelectorAll('text'))if(/[^\\x00-\\u2100]/.test(x.textContent))x.classList.add('emo');};new MutationObserver(ombre).observe(g,{childList:true,subtree:true});ombre();new MutationObserver(tient).observe(p,{childList:true,characterData:true,subtree:true});addEventListener('load',tient);setTimeout(tient,500);})();</script></body>""")
open('src.html','w').write(s)
