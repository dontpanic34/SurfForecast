# Toutes les villes, en reprenant là où on s'est arrêté (un spot déjà fait n'est pas refait).
# Usage : python -I tout.py spots.json sortie/ [pays...]      (4 spots à la fois)
import sys,os,json,time,traceback
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import ville
from concurrent.futures import ProcessPoolExecutor,as_completed
def un(a):
    spot,dos=a;t=time.time()
    try: i=ville.fabrique(spot,dos);return spot['nom'],None,i,round(time.time()-t)
    except Exception as e: return spot['nom'],f'{type(e).__name__}: {e}'[:200],None,round(time.time()-t)
if __name__=='__main__':
    S=json.load(open(sys.argv[1]));dos=sys.argv[2];os.makedirs(dos,exist_ok=True)
    if sys.argv[3:]: S=[s for s in S if s['pays'] in sys.argv[3:]]
    reste=[s for s in S if not(os.path.exists(f"{dos}/{ville.cle(s['nom'])}.js") and os.path.exists(f"{dos}/{ville.cle(s['nom'])}/info.json"))]
    print(len(reste),'à faire sur',len(S),flush=True);err={}
    with ProcessPoolExecutor(4) as p:
        for n,f in enumerate(as_completed([p.submit(un,(s,dos)) for s in reste])):
            nom,e,i,t=f.result()
            if e: err[nom]=e
            print(n+1,nom,e or f"cap {i['face']} pente {i['pente']} {i['ko']} Ko {'; '.join(i['doute'])}",t,'s',flush=True)
    json.dump(err,open(f'{dos}/erreurs.json','w'),ensure_ascii=False,indent=1);print('fini,',len(err),'erreurs')
