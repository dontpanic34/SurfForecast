# Lit SurfSpotsData.kt : pays, nom, latitude, longitude, orientation.
import re,json,sys,collections
s=open(sys.argv[1]).read();s=s[s.index('object SurfDatabase'):]
out=[];pays=None
for m in re.finditer(r'SurfCountryItem\(\s*name\s*=\s*"([^"]+)"|SurfSpotItem\(\s*(?:name\s*=\s*)?"((?:[^"\\]|\\.)*)"([^)]*)\)',s):
    if m.group(1): pays=m.group(1);continue
    a=m.group(3);n=re.findall(r'-?\d+\.\d+|-?\b\d+\b',re.sub(r'[a-zA-Z_]+\s*=\s*','',a.split('"')[0]))
    la,lo=(float(n[0]),float(n[1])) if len(n)>1 else (0,0)
    face=int(float(n[2])) if len(n)>2 else None
    out.append(dict(pays=pays,nom=m.group(2),lat=la,lon=lo,face=face))
json.dump(out,open('spots.json','w'),ensure_ascii=False,indent=0)
c=collections.Counter(o['pays'] for o in out);print(len(out),dict(c))
print('sans coord',sum(1 for o in out if not o['lat']),'sans orientation',sum(1 for o in out if o['face'] is None))
for p in c: print(p,[o for o in out if o['pays']==p][:2])
