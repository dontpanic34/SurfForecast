# Retour aux nuages volumétriques habituels (le calcul 3D d'origine) ; les photos posées à plat sont retirées.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
rep("gl.uniform1f(U('cov'),0);","gl.uniform1f(U('cov'),at(cover,shown)/100);")
rep("g.clearRect(0,0,868,386);\n const lum=","g.clearRect(0,0,868,386);return;\n const lum=")
open('src.html','w').write(s)
