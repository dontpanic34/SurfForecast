import json,re,urllib.request,numpy as np,concurrent.futures as cf,datetime as D,time
T="https://tds1.ifremer.fr/thredds/dodsC/"; A="MARC-MANCHEGASCOGNENORD-WW3_NORGAS_UG-FOR_FULL_TIME_SERIE"; M="MARC-MENOR-WW3_MENOR_UG-FOR_FULL_TIME_SERIE"
P={"03302":4151,"06403":1428,"02911":47039,"02922":51351,"05602":30256,"04403":31223,"08505":25408,"08504":23423,"01705":11875,"08002":84468,"05008":72355,"07609":77764}
P["06402"]=1668
Q={"03001":15492,"03404":49713,"01305":37273,"01102":14277,"08302":18334,"01101":49308,"06601":35813}
def get(u): return urllib.request.urlopen(u.replace('[','%5B').replace(']','%5D'),timeout=280).read().decode()
def num(b,v): 
    s=b.split('\n'+v+'[',1)[1].split('\n\n')[0].split('\n',1)[1]
    return [float(l.split(',')[-1]) for l in s.split('\n') if ',' in l]
def times(d):
    N=int(re.search(r'time = (\d+)',get(T+d+'.dds')).group(1)); a=N-(2050 if d==A else 720)
    b=get(f"{T}{d}.ascii?time[{a}:1:{N-1}]").split('-----')[-1].split(']',1)[1]
    return a,N,[(D.datetime(1990,1,1)+D.timedelta(seconds=round(float(x)*86400))).isoformat()[:16] for x in b.split(',') if x.strip()]
