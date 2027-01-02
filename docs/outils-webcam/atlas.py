import sys;sys.path.insert(0,'.')
import numpy as np,subprocess,json
from PIL import Image
src=open('pos.py').read().split("x=0;P=[0]")[0];sys.argv=['x','ref.mp4'];exec(src)
x=0;P=[0]
for i in range(1,len(A)): x+=dec(A[i-1],A[i])[1];P.append(x)
P=np.array(P);P0=P.min();P=P-P0;a=int(np.where(P==0)[0][-1]);b=int(np.where(P==P.max())[0][0]);print('de',a,'à',b,'max',P.max())
r=subprocess.run(['ffmpeg','-v','error','-i','ref.mp4','-vf','fps=1,scale=960:540','-pix_fmt','rgb24','-f','rawvideo','-'],capture_output=True).stdout
C=np.frombuffer(r,np.uint8).reshape(-1,540,960,3)
K=[];n=-99
for i in range(a,b+1):
    if P[i]-n>=60 or i==b: K.append(i);n=P[i]
at=np.vstack([np.array(Image.fromarray(C[i][360:]).resize((120,22),Image.BOX)) for i in K])
A_='../nuit/ecran-wt/app/src/main/assets/'
Image.fromarray(at).save(A_+'cam_montalivet_reperes.png')
T=int(P.max())+480;S=np.zeros((540,T*2,3),np.uint8)
S[:,:960]=C[a];S[:,-960:]=C[b]
for i in range(a+1,b):
    p=P[i];w=max(12,P[i+1]-P[i-1]);l=int(p+240-w/2);
    if l>240: S[:,l*2:(l+w)*2]=C[i][:,(l-p)*2:(l-p+w)*2]
# bord droit : la dernière image prend le relais depuis son milieu
S[:,(P[b]+240)*2:]=C[b][:,480:]
im=Image.fromarray(S[205:480]);im=im.resize((1000,int(1000*275/(T*2))));im=im.point(lambda v:min(255,int(v*1.35)));im.save(A_+'cam_montalivet.jpg',quality=80)
json.dump({'pos':[int(P[i]) for i in K],'total':T,'P':P.tolist()},open('atlas.json','w'));print(len(K),[int(P[i]) for i in K],T,im.size)
