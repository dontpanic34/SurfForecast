#!/bin/sh
# sh 1_telecharger.sh <dossier> <premier jour> <dernier jour> : fichiers WW3 côtiers Météo-France / Shom (Licence Ouverte 2.0), environ 200 Mo chacun.
# Le serveur garde environ deux semaines. WARP = Atlantique, MARP = Méditerranée. Compter 25 Go pour 15 jours : hors du dépôt.
mkdir -p "$1"; export D="$1"
j="$2"; while [ "$(date -d "$j" +%s)" -le "$(date -d "$3" +%s)" ]; do for h in 00 06 12 18; do for f in WARP MARP; do echo "$f ${j}T$h"; done; done; j=$(date -d "$j + 1 day" +%F); done |
xargs -P 4 -L 1 sh -c 'o="$D/$0-$1.nc"; [ -s "$o" ] && exit 0
u="https://meteofrance-pnt.s3.rbx.io.cloud.ovh.net/pnt/$1:00:00Z/vague-surcote/WW3-$0/001/SP1/vague-surcote-WW3-$0__001__SP1__000H999H__$1:00:00Z.nc"
curl -sf --retry 4 -o "$o.part" "$u" && mv "$o.part" "$o" || { rm -f "$o.part"; echo "absent : $0 $1"; }'
