#!/bin/sh
# Essai fonds fins : enchaînement des calculs (voir docs/ESSAI_FONDS_FINS.md). Environ 5 h sur 4 cœurs et 16 Go.
# Il faut : swan.exe (conda-forge, paquet swan 41.51), le MNT HOMONIM façade Atlantique NM (.glz) du Shom, fonds.npz (fonds.py).
# Usage : sh lancer.sh <dossier de travail> <swan.exe> <homonim.glz> <fonds.npz>
ICI=$(cd "$(dirname "$0")" && pwd); W=$1; export OMP_NUM_THREADS=1
R() { python3 "$ICI/swan_fin.py" "$W" "$SWAN" "$HOM" "$FONDS" "$@"; }
SWAN=$2; HOM=$3; FONDS=$4; mkdir -p "$W"
DIRS="292.5 270" R golfe; DIRS=315 TPS="13 9" R golfe
R cote; DIRS=315 TPS=13 MAREE=mi R cote
R zone z1; CAS='_2$' R port z1
R zone z2; SECTEUR="SECTOR 200. 380. 36" R zone z3
CAS='_2$' VARIANTES=avec R port z2
CAS='_2$' VARIANTES=avec SECTEUR="SECTOR 200. 380. 36" R port z3
