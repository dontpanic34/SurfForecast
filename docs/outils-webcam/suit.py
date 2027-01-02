# suit le direct N secondes : garde les segments en mémoire de travail pour mesurer la rotation
import urllib.request,sys,time,re,os
B="https://deliverys5.quanteec.com/contents/encodings/live/8640ee20-5492-419b-3331-3530-6d61-63-851e-f6cb24da16e6d/"
def g(u):
    for k in range(3):
        try: return urllib.request.urlopen(urllib.request.Request(B+u,headers={'User-Agent':'Mozilla/5.0','Referer':'https://pv.viewsurf.com/'}),timeout=15).read()
        except Exception as e: err=e;time.sleep(.5)
    print('KO',u,err);return b''
os.makedirs('seg',exist_ok=True);fin=time.time()+float(sys.argv[1]);vu=set();first=True;idx=open('seg/liste.txt','w')
while time.time()<fin:
    m=g('media_0.m3u8').decode()
    if first: print(m[:900]);print('...segments',m.count('#EXTINF'),'durée totale',sum(map(float,re.findall(r'#EXTINF:([\d.]+)',m))));first=False
    i=re.search(r'#EXT-X-MAP:URI="([^"]+)"',m)
    if i and not os.path.exists('seg/init'): open('seg/init','wb').write(g(i[1]))
    for d,u in re.findall(r'#EXTINF:([\d.]+).*\n(?:#.*\n)*([^#\n]+)',m):
        if u not in vu: vu.add(u);b=g(u);n='seg/%04d'%len(vu);open(n,'wb').write(b);idx.write(f'{n} {d} {u} {len(b)}\n');idx.flush()
    time.sleep(3)
print('segments gardés',len(vu))
