#!/bin/sh
# sh video.sh <dossier des ressources> <dossier de travail> : actuel | A | B, nuit puis jour, dans pluie.mp4.
set -e; R=$(realpath "$1"); W=$(realpath "$2"); ICI=$(dirname "$(realpath "$0")")
python3 "$ICI/maquette.py" "$R"
for h in 23 13; do
  for v in mer3d pluie_a pluie_b; do node "$ICI/prise.js" "$R/$v.html" "$W/$v-$h" $h 150 >/dev/null; done
  t() { echo "drawbox=0:0:iw:44:black@0.75:t=fill,drawtext=text='$1':x=(w-tw)/2:y=12:fontsize=22:fontcolor=white"; }
  ffmpeg -loglevel error -y -framerate 30 -i "$W/mer3d-$h/%03d.png" -framerate 30 -i "$W/pluie_a-$h/%03d.png" -framerate 30 -i "$W/pluie_b-$h/%03d.png" \
   -filter_complex "[0]$(t Actuelle)[x];[1]$(t 'A · Au large')[y];[2]$(t 'B · Fine')[z];[x][y][z]hstack=3" -c:v libx264 -crf 20 -pix_fmt yuv420p "$W/s$h.mp4"
done
printf "file 's23.mp4'\nfile 's13.mp4'\n" > "$W/l.txt"
ffmpeg -loglevel error -y -f concat -i "$W/l.txt" -c copy "$ICI/pluie.mp4"
