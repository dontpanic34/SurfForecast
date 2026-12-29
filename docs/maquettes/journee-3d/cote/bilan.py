import json,glob,os,collections
S=json.load(open('spots.json'));I=[json.load(open(f)) for f in glob.glob('out/*/info.json')]
print(len(I),'villes,',sum(i['ko'] for i in I)//1024,'Mo')
for p in ('France','Espagne','Portugal','Maroc'):
    L=[i for i in I if i['pays']==p];print(p,len(L),'/',sum(s['pays']==p for s in S),sum(i['ko'] for i in L)//1024,'Mo, moyenne',sum(i['ko'] for i in L)//len(L),'Ko, max',max(i['ko'] for i in L),'douteux',sum(bool(i['doute']) for i in L))
c=collections.Counter(d.split(' (')[0].split(' à ')[0].split(' de ')[0] for i in I for d in i['doute']);print(c)
import gzip
t=sum(len(gzip.compress(open(f,'rb').read(),6)) for f in glob.glob('out/*.js'));print('compressé',t//1024//1024,'Mo')
