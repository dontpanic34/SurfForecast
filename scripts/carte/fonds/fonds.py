# Fonds de carte sans mer (mer transparente) à partir des vignettes : Atlantique, Europe, façade. Plus les masques de mer.
import numpy as np,os,sys,math
from PIL import Image
from scipy import ndimage as nd
def charge(la0,la1,lo0,lo1,q):   # q pixels par degré, diviseur de 188
    k=188//q; A=np.zeros((4,(la1-la0)*q,(lo1-lo0)*q),np.float32)
    for la in range(la0,la1):
        for lo in range(lo0,lo1):
            f="cache/%d_%d.npy"%(la,lo)
            if not os.path.exists(f): continue
            a=np.load(f).astype(np.float32); ok=a[3]>0
            m=ok.reshape(q,k,q,k).sum((1,3)); s=(a*ok).reshape(4,q,k,q,k).sum((2,4))/np.maximum(m,1); s*= (m>=k*k/2)
            A[:,(la1-1-la)*q:(la1-la)*q,(lo-lo0)*q:(lo-lo0+1)*q]=s
    return A
def ton(A):
    r,g,b=A[0],A[1],A[2]
    c=np.stack([r,g,b],-1)
    x=np.clip(c/np.array([3600,3500,3250]),0,None); x=x/(1+x*.28)*1.2   # compresse les clairs (désert, neige)
    x=np.clip(x,0,1)**.62
    l=x.mean(-1,keepdims=True); x=np.clip(l+(x-l)*1.22,0,1)
    return x
def mer(A,ferme=0):
    eau=(A[3]<=0)|((A[3]<900)&(A[3]<A[1]*1.25))
    L,n=nd.label(eau); t=np.bincount(L.ravel()); t[0]=0
    gros=t>max(400,eau.size*.0002); return gros[L]
def merc(la): r=math.radians(la); return (1-math.log(math.tan(r)+1/math.cos(r))/math.pi)/2
def projeter(X,la0,la1,q,y0,y1,h,w,ordre=1):
    ys=(np.arange(h)+.5)/h*(y1-y0)+y0; la=np.degrees(np.arctan(np.sinh(np.pi*(1-2*ys)))); src=(la1-la)*q-.5
    xs=(np.arange(w)+.5)*X.shape[1]/w-.5
    i=np.clip(src,0,X.shape[0]-1.001); i0=i.astype(int); f=(i-i0)[:,None]
    R=X[i0]*(1-f)+X[i0+1]*f
    j=np.clip(xs,0,X.shape[1]-1.001); j0=j.astype(int); g=j-j0
    return R[:,j0]*(1-g)+R[:,j0+1]*g
def fond(nom,la0,la1,lo0,lo1,q,Z,qual,Zm):
    A=charge(la0,la1,lo0,lo1,q); m=mer(A); x=ton(A)
    # couleur de la terre prolongée sous la mer et dans les trous, pour un bord propre
    i=nd.distance_transform_edt(m|(A[3]<=0),return_distances=False,return_indices=True); x=x[i[0],i[1]]
    y0,y1=merc(la1),merc(la0); W=256*2**Z; w=round((lo1-lo0)/360*W); h=round((y1-y0)*W)
    R=np.stack([projeter(x[...,c],la0,la1,q,y0,y1,h,w) for c in range(3)],-1); a=projeter((~m).astype(np.float32),la0,la1,q,y0,y1,h,w)
    a=np.clip((a-.25)*2,0,1)
    im=Image.fromarray(np.uint8(np.dstack([R,a])*255+.5),'RGBA'); im.save(nom+'.webp',quality=qual,method=6,alpha_quality=70)
    W=256*2**Zm; w=round((lo1-lo0)/360*W); h=round((y1-y0)*W); k=projeter((~m).astype(np.float32),la0,la1,q,y0,y1,h,w)>.5
    Image.fromarray(np.uint8(~k)*255).convert('1').save(nom+'_mer.png',optimize=True)
    print(nom,im.size,os.path.getsize(nom+'.webp')//1000,'ko, masque',(w,h),os.path.getsize(nom+'_mer.png')//1000,'ko',flush=True)
    bg=Image.new('RGBA',im.size,(14,70,110,255)); bg.alpha_composite(im); bg.convert('RGB').resize((im.size[0]//2,im.size[1]//2)).save(nom+'_vue.jpg')
if __name__=="__main__":
    n=sys.argv[1]
    if n=='atl': fond('fond_atlantique',-40,76,-92,22,47,4.3,60,3.3)
    if n=='eu': fond('fond_europe',20,62,-44,22,47,5.7,60,5)
    if n=='fac': fond('fond_facade',29,50,-12,2,188,7.4,58,5)
