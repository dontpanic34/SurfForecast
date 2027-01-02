import numpy as np,subprocess,sys
# décalage horizontal d'une image à la suivante (1 par seconde), sur le bas fixe de l'image
f=sys.argv[1];w,h=480,270
r=subprocess.run(['ffmpeg','-v','error','-threads','2','-i',f,'-vf','fps=1,scale=480:270,format=gray','-f','rawvideo','-'],capture_output=True).stdout
A=np.frombuffer(r,np.uint8).reshape(-1,h,w).astype(float)[:,180:,:]
def dec(a,b):
    best=None
    for d in range(-60,61):
        x=a[:,max(0,d):w+min(0,d)];y=b[:,max(0,-d):w+min(0,-d)]
        x=x-x.mean();y=y-y.mean();c=(x*y).sum()/np.sqrt((x*x).sum()*(y*y).sum())
        if best is None or c>best[0]:best=(c,d)
    return best
x=0;P=[0];C=[]
for i in range(1,len(A)):
    c,d=dec(A[i-1],A[i]);x+=d;P.append(x);C.append(c)
P=np.array(P)
print('images',len(A),'ressemblance min %.2f'%min(C));print('position toutes les 5 s (largeur image=480):',P[::5].tolist())
