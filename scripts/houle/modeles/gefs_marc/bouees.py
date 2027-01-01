import sys,json,time; sys.path.insert(0,'/home/user/SurfForecast/scripts/notes'); import sources as S
C=sys.argv[1].split(',')
for c in C:
    try:
        x={k:v for k,v in S.bouee_archive(c,2026).items() if k>='2026-10-01'}
        json.dump(x,open(f'arch/b_{c}.json','w')); print(c,len(x),min(x,default=''),max(x,default=''),flush=True)
    except Exception as e: print('!',c,e,flush=True)
    time.sleep(1)
