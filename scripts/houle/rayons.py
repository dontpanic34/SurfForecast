"""Tracé de rayons inverse (O'Reilly & Guza) sur la carte des fonds EMODnet : rapport entre la houle au bord (profondeur ~10 m)
et la houle du large, pour une houle donnée (direction, période, étalement). Sans réfraction-diffraction ni déferlement."""
import numpy as np, rasterio, math, sys, json
STEP=0.2
r=rasterio.open(sys.argv[1]); a=r.read(1).astype(float)
lat0=(r.bounds.top+r.bounds.bottom)/2; mx=111320*math.cos(math.radians(lat0)); my=110574
west,north=r.bounds.left,r.bounds.top; d=r.res[0]
h=-a; h[h<0.5]=0.0                      # profondeur (m), 0 = terre
def smooth(z,s):
    n=int(3*s); x=np.arange(-n,n+1); k=np.exp(-x**2/(2*s*s)); k/=k.sum()
    z=np.apply_along_axis(lambda v: np.convolve(np.pad(v,n,mode='edge'),k,'valid'),0,z)
    return np.apply_along_axis(lambda v: np.convolve(np.pad(v,n,mode='edge'),k,'valid'),1,z)
land=h<=0
hs=smooth(np.where(land,0,h),float(sys.argv[2]) if len(sys.argv)>2 else 1.5); hs[land]=0
dxm,dym=d*mx,d*my
def disp(T,H):
    w=2*math.pi/T; H=np.maximum(H,0.3); k=w*w/9.81/np.sqrt(np.tanh(w*w/9.81*H))
    for _ in range(30): k=w*w/(9.81*np.tanh(k*H))
    c=w/k; n=0.5*(1+2*k*H/np.sinh(np.minimum(2*k*H,700))); return c,c*n
def interp(F,x,y):  # x,y en mètres depuis le coin nord-ouest (x vers l'est, y vers le sud)
    j=x/dxm; i=y/dym; i0=int(i); j0=int(j)
    if i0<0 or j0<0 or i0>=F.shape[0]-1 or j0>=F.shape[1]-1: return None
    fi,fj=i-i0,j-j0
    return F[i0,j0]*(1-fi)*(1-fj)+F[i0+1,j0]*fi*(1-fj)+F[i0,j0+1]*(1-fi)*fj+F[i0+1,j0+1]*fi*fj
def xy(lat,lon): return ((lon-west)*mx,(north-lat)*my)
def ratio(lat,lon,from_deg,T,spread_n=20,deep=80.0,ds=25.0):
    C,CG=disp(T,hs); C[land]=1e-3; CG[land]=1e-3
    gy,gx=np.gradient(C,dym,dxm)   # gy : dérivée vers le sud
    x0,y0=xy(lat,lon); c_t=interp(C,x0,y0); cg_t=interp(CG,x0,y0)
    # angle mathématique dans un repère x est / y nord ; la grille a y vers le sud
    th_m=math.radians(90-((from_deg+180)%360))      # direction moyenne de propagation
    num=0.0; den=0.0
    for th_t in np.radians(np.arange(0,360,STEP)):    # directions de propagation au bord
        x,y,th=x0,y0,th_t; ok=False
        for _ in range(4000):
            # recul : x -= ds cos, y_nord -= ds sin  (y grille vers le sud : y += ds sin)
            x-=ds*math.cos(th); y+=ds*math.sin(th)
            Hh=interp(hs,x,y)
            if Hh is None: ok=True; break
            if Hh<=0.5: break
            c=interp(C,x,y); cx=interp(gx,x,y); cyn=-interp(gy,x,y)
            th-=ds*(math.sin(th)*cx-math.cos(th)*cyn)/c
            if Hh>=deep: ok=True; break
        if not ok: continue
        c0=interp(C,x,y) or c_t; cg0=interp(CG,x,y) or cg_t
        dth=(th-th_m+math.pi)%(2*math.pi)-math.pi
        Eoff=max(math.cos(dth),0)**spread_n
        num+=Eoff*(c0*cg0)/(c_t*cg_t)*STEP
    # spectre du large intégré
    den=sum(max(math.cos(t),0)**spread_n for t in np.radians(np.arange(-180,180,1.0)))
    return math.sqrt(num/den)
def target(lat,lon,facing,depth=10.0):
    b=math.radians(facing)
    for k in range(1,200):
        la=lat+k*10*math.cos(b)/my; lo=lon+k*10*math.sin(b)/mx
        x,y=xy(la,lo); H=interp(h,x,y)
        if H is not None and H>=depth: return la,lo,k*10
    return lat,lon,None
spots=json.loads(sys.argv[3]); cases=json.loads(sys.argv[4])
for name,la,lo,fac in spots:
    tl,tg,dist=target(la,lo,fac)
    al=math.radians(fac+90); pts=[(tl+o*math.cos(al)/my, tg+o*math.sin(al)/mx) for o in (-200,-100,0,100,200)]
    res=[]
    for fd,T in cases:
        vals=[ratio(pl,pg,fd,TT)**2 for pl,pg in pts for TT in (T-1,T,T+1)]
        res.append(f"{math.sqrt(sum(vals)/len(vals)):.2f} (de {math.sqrt(min(vals)):.2f} à {math.sqrt(max(vals)):.2f})")
    print(f"{name:26s} point à {dist} m de la plage : "+"  ".join(f"{fd}°/{T}s ×{v}" for (fd,T),v in zip(cases,res)))
