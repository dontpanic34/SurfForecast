from commun import *
e=lambda z,o,k:(np.sqrt(np.mean((z-o)[k]**2)),np.mean((z-o)[k]))
fr=[i for i,c in enumerate(codes) if c not in('03001','03404','01305','01102','08302','01101','06601','02B05','02A01')]
atl=np.zeros_like(y,bool); atl[fr]=1
MS=['MF-WAM','ECMWF','GFS','DWD-GWAM','GEFS']
print('\nMARC (le plus court délai) vs J+0, mêmes heures, avant le 25 déc 12 h')
av=np.array([t<'2026-12-25T12' for t in T])[None,:]
for nom,lo,hi in(('toutes',0,99),('<1',0,1),('1-2',1,2),('2-3',2,3),('>3',3,99)):
    for zt,z in(('atl',atl),('med',~atl)):
        for lab,w in (('<25/12',av),('25-31/12',~av)):
            k=z&w&np.isfinite(y)&(y>=lo)&(y<hi)&np.isfinite(marc['h'])&np.all([np.isfinite(H[m][0]) for m in MS],0)
            if k.sum()>30: print(nom,zt,lab,'n=',k.sum(),'h=',len(set(np.where(k)[1])),'MARC %.2f %+.2f |'%e(marc['h'],y,k),' | '.join('%s %.2f %+.2f'%(m,*e(H[m][0],y,k)) for m in MS))
print('\n# biais retiré / sans 08504')
k=atl&av&np.isfinite(y)&np.isfinite(marc['h'])&np.all([np.isfinite(H[m][0]) for m in MS],0)
def sb(z,o,k):
    r=np.where(k,z-o,np.nan); return np.sqrt(np.nanmean((r-np.nanmean(r,1,keepdims=True))**2))
import warnings; warnings.simplefilter('ignore')
print(k.sum(),'MARC %.3f'%sb(marc['h'],y,k),' '.join('%s %.3f'%(m,sb(H[m][0],y,k)) for m in MS))
for i,c in enumerate(codes):
    q=(av&np.isfinite(y)&np.isfinite(marc['h'])&np.isfinite(H['GFS'][0])&np.isfinite(H['MF-WAM'][0]))[i]
    if q.sum()>20: print(c,q.sum(),f'{y[i][q].mean():.1f} m | MARC %.2f %+.2f | '%e(marc['h'][i],y[i],q)+' | '.join('%s %.2f %+.2f'%(m,*e(H[m][0][i],y[i],q)) for m in('MF-WAM','ECMWF','GFS')))
for lab,o,z in(('T02',t2,marc['t2']),('Tp',tp,marc['tp']),('TH1/3',th,marc['t2'])):
    q=av&(y>=.5)&np.isfinite(o)&np.isfinite(z)&np.isfinite(P['GFS'][0])&np.isfinite(P['MF-WAM'][0])&np.isfinite(P['ECMWF'][0])
    print(lab,q.sum(),'MARC %.1f %+.1f sb%.2f | '%(*e(z,o,q),sb(z,o,q))+' | '.join('%s %.1f %+.1f sb%.2f'%(m,*e(P[m][0],o,q),sb(P[m][0],o,q)) for m in('MF-WAM','ECMWF','GFS')))
# ajout de MARC à l'appli, J+0
A=(H['MF-WAM'][0]+H['ECMWF'][0])/2
for g in(0,.15,.25,.4,.5): print('appli +',g,'MARC',round(np.sqrt(np.mean((((1-g)*A+g*marc['h'])-y)[k]**2)),3),round(sb((1-g)*A+g*marc['h'],y,k),3))
# la prévision unique du 25/12 12Z : par échéance
t0=D.datetime(2026,12,25,12)
for j in range(6):
    w=np.array([j*24<=(D.datetime.fromisoformat(t+':00')-t0).total_seconds()/3600<j*24+24 for t in T])[None,:]
    q=w&np.isfinite(y)&np.isfinite(marc['h'])&np.all([np.isfinite(H[m][j]) for m in MS],0)
    if q.sum()>10: print('calcul du 25 déc, jour',j,'n',q.sum(),'MARC %.2f %+.2f | '%e(marc['h'],y,q)+' | '.join('%s %.2f %+.2f'%(m,*e(H[m][j],y,q)) for m in MS))
