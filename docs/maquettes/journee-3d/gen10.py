# Seize directions de vent, et une flèche qui tourne en douceur d'une heure à l'autre.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep("const f=wcol(i),n=names[Math.round(from/45)%8]","const f=wcol(i),n=['N','NNE','NE','ENE','E','ESE','SE','SSE','S','SSO','SO','OSO','O','ONO','NO','NNO'][Math.round(from/22.5)%16]")
i=s.index("$('gw').innerHTML="); j=s.index("${fl(0,1.65)}",i)
s=s[:j]+'<g id="gfl" transform="rotate(${flA})"><path transform="scale(1.65)" d="M0-20L14 18 0 9-14 18Z" fill="${f}" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></g>'+s[j+len("${fl(0,1.65)}"):]
rep("{const f=wcol(i),n=[","{flC=dir[i];if(flA===null||Q.has('h'))flA=flC;const f=wcol(i),n=[")
rep("let force=Q.get('w')","let flA=null,flC=0;\nlet force=Q.get('w')")
rep("const e2=1-Math.exp(-dt/400);","const e2=1-Math.exp(-dt/400);flA+=(((flC-flA)%360+540)%360-180)*(1-Math.exp(-dt/220));$('gfl').setAttribute('transform','rotate('+flA.toFixed(1)+')');")
rep("130,180,215,235,260,270,300,315,350,40,90]","130,180,203,228,250,270,300,325,350,40,90]")
open('src.html','w').write(s)
