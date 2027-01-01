"""Archive GEFS (NOAA, S3) : moyenne et écart aux bouées, échéance J+n = 24n+3 h, aux heures 03/09/15/21."""
import sys,json,time,datetime as D,concurrent.futures as cf,urllib.request,numpy as np,eccodes as e
B="https://noaa-gefs-pds.s3.amazonaws.com/gefs.%s/%s/wave/gridded/gefs.wave.t%sz.%s.global.0p25.f%03d.grib2"
b=json.load(open('/home/user/SurfForecast/scripts/collect/spots.json'))['buoys']; C=list(b)
def get(u,r=None):
    for k in range(4):
        try: return urllib.request.urlopen(urllib.request.Request(u,headers={"Range":"bytes=%s-%s"%r} if r else {}),timeout=60).read()
        except Exception as x: err=x; time.sleep(1+k)
    raise err
la=np.array([b[c]['lat'] for c in C]); lo=np.array([b[c]['lon'] for c in C])
def box(m):
    g=e.codes_new_from_message(m); e.codes_set(g,'missingValue',9999.)
    v=e.codes_get_values(g).reshape(721,1440); v=np.where(v==9999,np.nan,v); N=e.codes_get(g,'latitudeOfFirstGridPointInDegrees'); e.codes_release(g)
    if N<0: v=v[::-1]
    o=[]
    for y,x in zip(la,lo):
        # case en mer la plus proche (3x3 autour)
        j,i=(90-y)*4,(x%360)*4; best=(9,np.nan)
        for jj in range(int(j)-1,int(j)+3):
            for ii in range(int(i)-1,int(i)+3):
                w=v[jj,ii%1440]; d=np.hypot(jj-j,(ii-i)*np.cos(np.radians(y)))
                if np.isfinite(w) and d<best[0]: best=(d,w)
        o.append(float(best[1]))
    return o
def one(a):
    t,f=a; d,h=t.strftime('%Y%m%d'),t.strftime('%H'); r={}
    for k,V in (('mean',('HTSGW','PERPW')),('spread',('HTSGW',))):
        u=B%(d,h,h,k,f)
        try: L=[l.split(':') for l in get(u+'.idx').decode().split('\n') if l]
        except Exception as x: return a,None
        for n,l in enumerate(L):
            if l[3] in V: r[k+l[3]]=box(get(u,(l[1],int(L[n+1][1])-1)))
    return a,r
d0,d1=D.datetime(2026,10,13),D.datetime(2026,12,31,18)
J=[]; t=d0
while t<=d1:
    for n in range(6): J.append((t-D.timedelta(days=n),24*n+3))
    t+=D.timedelta(hours=6)
S=int(sys.argv[1]);J=J[S::int(sys.argv[2])]
out={}; T0=time.time()
with cf.ThreadPoolExecutor(10) as p:
    for (t,f),r in p.map(one,J):
        if r: out[f"{(t+D.timedelta(hours=f)).isoformat()[:16]}|{f//24}"]=r
json.dump({'codes':C,'d':out},open(f'arch/g{S}.json','w')); print(S,len(J),len(out),round(time.time()-T0))
