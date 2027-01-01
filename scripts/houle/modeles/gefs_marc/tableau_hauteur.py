from commun import *
print('mesures',np.isfinite(y).sum(),'bouées',(np.isfinite(y).sum(1)>20).sum(),'archive officielle',off)
e=lambda z,o,k:(np.sqrt(np.mean((z-o)[k]**2)),np.mean((z-o)[k]))
fr=[i for i,c in enumerate(codes) if c not in('03001','03404','01305','01102','08302','01101','06601','02B05','02A01')]
atl=np.zeros_like(y,bool); atl[fr]=1
MS=['MF-WAM','ECMWF','GFS','DWD-GWAM','GEFS']
for titre,z in(('TOUTES',np.ones_like(atl)),('ATLANTIQUE-MANCHE',atl),('MÉDITERRANÉE',~atl)):
  for nom,lo,hi in(('toutes tailles',0,99),('<1 m',0,1),('1-2 m',1,2),('2-3 m',2,3),('>3 m',3,99)):
    if titre!='TOUTES' and nom!='toutes tailles' and titre!='ATLANTIQUE-MANCHE': continue
    print('\n##',titre,nom)
    for n in N:
        k=z&np.isfinite(y)&(y>=lo)&(y<hi)&np.all([np.isfinite(H[m][n]) for m in MS],0)
        print(f' J+{n} n={k.sum()} h={len(set(np.where(k)[1]))} |',' | '.join('%s %.2f %+.2f'%(m,*e(H[m][n],y,k)) for m in MS))
