# Refaire des vues françaises avec l'IGN seul, sans Sentinel-2 (qui n'y sert qu'à placer le rivage et à signaler les doutes).
# Le spot doit avoir « centre » et « cap » dans points.json.
# Usage : python -I ign_seul.py spots.json sortie/ "Nom du spot" ...      (4 à la fois)
import sys,os,json
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import numpy as np,ville
vide={'href':''}
ville.scene=lambda *a:{'id':'IGN seul','assets':{'green':vide,'nir':vide}}
ville.lire=lambda url,la,lo,R,pas,bandes=(1,),mode=None:np.full((len(bandes),int(2*R/pas),int(2*R/pas)),9999,'float32')
ville.rivage=lambda x,la,lo,face:(0.,0.,face,1.,0.,0.,None)
def un(a):
    s,d=a; assert {'centre','cap'}<=set(ville.POINTS[s['nom']])
    i=ville.fabrique(s,d); return f"{s['nom']} : cap {i['face']} pente {i['pente']} {i['ko']} Ko {'; '.join(i['doute'])}"
if __name__=='__main__':
    from concurrent.futures import ProcessPoolExecutor
    S=[s for s in json.load(open(sys.argv[1])) if s['pays']=='France' and s['nom'] in sys.argv[3:]]
    os.makedirs(sys.argv[2],exist_ok=True)
    with ProcessPoolExecutor(4) as p:
        for l in p.map(un,[(s,sys.argv[2]) for s in S]): print(l,flush=True)
