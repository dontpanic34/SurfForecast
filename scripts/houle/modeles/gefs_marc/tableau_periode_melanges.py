from commun import *
MS=['MF-WAM','ECMWF','GFS','DWD-GWAM','GEFS']
K=lambda n:np.isfinite(y)&np.all([np.isfinite(H[m][n]) for m in MS],0)
def sb(z,o,k):
    r=np.where(k,z-o,np.nan); r=r-np.nanmean(r,1,keepdims=True); return np.sqrt(np.nanmean(r**2))
rm=lambda z,o,k:np.sqrt(np.mean((z-o)[k]**2))
print('# hauteur, biais retiré bouée par bouée')
import warnings; warnings.simplefilter('ignore')
for n in N: k=K(n); print(f'J+{n}',k.sum(),' '.join(f'{m} {sb(H[m][n],y,k):.3f}' for m in MS))
print('# par bouée J+1 : erreur biais')
for i,c in enumerate(codes):
    k=K(1)[i]
    if k.sum()>20: print(c,k.sum(),f'{y[i][k].mean():.1f} m',' | '.join('%s %.2f %+.2f'%(m,rm(H[m][1][i],y[i],k),(H[m][1][i]-y[i])[k].mean()) for m in MS))
print('# mélanges (brut / biais retiré)')
for n in N:
    k=K(n); w={'appli':(.5,.5,0) if n<2 else (5/12,5/12,1/6)}
    Z={'appli':w['appli'][0]*H['MF-WAM'][n]+w['appli'][1]*H['ECMWF'][n]+w['appli'][2]*H['GFS'][n]}
    for g in(.15,.25,.4): Z[f'appli+{g} GEFS']=(1-g)*Z['appli']+g*H['GEFS'][n]
    Z['MF+GFS']=(H['MF-WAM'][n]+H['GFS'][n])/2; Z['MF+EC+GFS']=(H['MF-WAM'][n]+H['ECMWF'][n]+H['GFS'][n])/3; Z['MF+EC+GEFS']=(H['MF-WAM'][n]+H['ECMWF'][n]+H['GEFS'][n])/3
    print(f'J+{n}',' | '.join(f'{a} {rm(z,y,k):.3f}/{sb(z,y,k):.3f}' for a,z in Z.items()))
print('# écart entre calculs et erreur réelle de GEFS et de l appli (biais retiré), par tiers')
for n in(1,3,5):
    k=K(n)&np.isfinite(SP[n]); q=np.quantile(SP[n][k],[1/3,2/3]); A=(5/12*H['MF-WAM'][n]+5/12*H['ECMWF'][n]+H['GFS'][n]/6)
    for a,b in((0,q[0]),(q[0],q[1]),(q[1],9)):
        s=k&(SP[n]>=a)&(SP[n]<b); print(f'J+{n} écart {a:.2f}-{b:.2f} n={s.sum()} hauteur moy {y[s].mean():.2f} GEFS {sb(H["GEFS"][n],y,s):.2f} appli {sb(A,y,s):.2f}')
    r=abs(A-y)[k]; print('  corr écart/|erreur appli|',round(np.corrcoef(SP[n][k],r)[0,1],2),' corr hauteur/|erreur|',round(np.corrcoef(A[k],r)[0,1],2))
print('# période : à la mesure de même sorte. octobre officiel Tp et T02 ; sinon TH1/3')
for lab,o in(('Tp',tp),('T02',t2),('TH1/3',th)):
    for n in(0,1,3,5):
        k=np.isfinite(o)&(y>=.5)&np.all([np.isfinite(P[m][n]) for m in MS],0)
        if k.sum()>50: print(lab,f'J+{n}',k.sum(),' | '.join('%s %.1f %+.1f r%.2f sb%.2f'%(m,rm(P[m][n],o,k),(P[m][n]-o)[k].mean(),np.corrcoef(P[m][n][k],o[k])[0,1],sb(P[m][n],o,k)) for m in MS))
