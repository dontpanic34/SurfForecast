import os
DEPOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../../.."))
import json,sys,numpy as np
sys.path.insert(0,DEPOT+"/scripts/houle/tri_spots")
from commun import spots,km,BOUEES
from matplotlib.tri import Triangulation
import netCDF4
S=os.environ["TRAVAIL"]
J=json.load(open(S+"/om_prev.json")); sp={s["nom"]:s for s in spots()}
W={}
for m in ("WARP","MARP"):
    d=netCDF4.Dataset(f"{S}/ww3/{m}.nc"); la=np.asarray(d["latitude"][:]);lo=np.asarray(d["longitude"][:]); W[m]=(la,lo,Triangulation(lo,la,np.asarray(d["tri"][:])-1).get_trifinder())
P=[(n,(sp[n]["lat"],sp[n]["lon"]) if n in sp else BOUEES[n[1:]][:2] if n[0]=="B" and n[1:] in BOUEES else (44.0,-2.6)) for n in J["noms"]]
D={}
if __name__!="__main__": J_=J; J={"mod":{},"noms":[]}
for k,L in J["mod"].items():
    d=[float(km(p[1][0],p[1][1],c["lat"],c["lon"])) for p,c in zip(P,L)]; D[k]=np.array(d); print(k,"distance cellule, km : ",np.round(np.percentile(d[:403],[5,25,50,75,95,100]),1))
    ins=0;mx=[]
    for p,c in zip(P[:403],L):
        q=min(W,key=lambda m:km(p[1][0],p[1][1],W[m][0],W[m][1]).min()); e=W[q][2](c["lon"],c["lat"]); ins+=e>=0; mx.append(km(c["lat"],c["lon"],W[q][0],W[q][1]).min())
    print("  centre dans la maille WW3 :",ins,"/403 ; noeud le plus proche, km",np.round(np.percentile(mx,[50,75,90,95,100]),1))
if __name__!="__main__": J=J_
for n in () if __name__!="__main__" else ("Montalivet","Lacanau","La Gravière","Santosha","Hendaye","La Torche","B06403","B03302"):
    i=J["noms"].index(n); print(n,P[i][1],{k:(L[i]["lat"],L[i]["lon"],round(D[k][i],1)) for k,L in J["mod"].items()})
