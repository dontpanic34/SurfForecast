package com.surfcast.surfforecast

/**
 * Où lire GFS Wave quand la case la plus proche du spot est sur la terre, ou à moitié : « spot;point à 16 km;point à 25 km ». Un champ vide :
 * le spot lui-même convient. Table faite par `scripts/modeles/points_de_mer.py` ; sert à Surflog (16 km) et aux sites du réglage « Modèle ».
 */
internal const val SEA_POINTS = """
Al Hoceima;;35.41,-3.90
Anglet;;43.55,-1.66
Baiona;;42.09,-8.97
Barbâtre;46.84,-2.39;
Baubigny;;49.42,-2.34
Bellangenêt;;47.62,-3.68
Biarritz;;43.56,-1.65
Bidart;;43.49,-1.71
Biscarrosse;;44.45,-1.40
Biville;;49.60,-2.00
Blancs Sablons;;48.43,-4.89
Bonne Source;;47.11,-2.47
Boucau;;43.58,-1.64
Bouznika;;33.92,-7.29
Bray-Dunes;;51.17,2.45
Canet-Plage;;42.68,3.27
Carcans;;45.10,-1.43
Carnota;;42.83,-9.24
Carteret;;49.22,-1.90
Cenitz;;43.49,-1.72
Chassiron;46.11,-1.52;
Comporta;;38.38,-9.11
Costa Nova;;40.64,-8.88
Costa da Caparica;;38.63,-9.37
Diélette;;49.63,-1.96
Doniños;;43.65,-8.37
Donnant (Belle-Île);47.30,-3.38;
Dourveil;;47.71,-3.90
Du Guesclin;48.78,-1.98;
Déolen;;47.90,-4.70
El Cotillo;;28.82,-14.14
Erretegia;;43.50,-1.70
Famara;;29.18,-13.63
Farinole;42.76,9.21;
Fisterra;;42.92,-9.40
Furadouro;;40.87,-8.88
Goulien;;48.29,-4.92
Grand-Village;;45.81,-1.60
Grisgione;42.72,9.60;42.71,9.80
Guéthary;;43.51,-1.69
Hattainville;;49.37,-2.08
Hourtin;45.23,-1.31;
Ibiza Cala Comte;;38.96,1.09
Ilbarritz;;43.50,-1.70
Isla Canela;;36.94,-7.39
Jardim do Mar;32.68,-17.30;
Kerloc'h;;47.92,-4.60
Kermabec;;47.85,-4.50
Kersidan;;47.46,-3.82
Kersiguénou;;48.08,-4.99
L'Amélie;45.52,-1.29;
L'Arinella;;42.68,9.58
L'Aubraie;;46.49,-1.96
L'Océan;;43.56,-1.65
L'Uhabia;;43.50,-1.70
La Barre;;43.57,-1.65
La Baule;;47.11,-2.38
La Cotinière;;45.84,-1.43
La Courance;;47.14,-2.29
La Côte Sauvage;45.72,-1.38;45.72,-1.38
La Côte des Basques;;43.51,-1.70
La Digue (Tarnos);;43.58,-1.64
La Falaise;;47.59,-3.79
La Govelle;;47.17,-2.66
La Grande Côte;45.46,-1.35;45.58,-1.22
La Grande Plage (Quiberon);;47.38,-3.13
La Grande Plage;;43.56,-1.65
La Hoguette;48.74,-2.09;
La Jenny;;44.86,-1.47
La Lagune;;44.58,-1.38
La Madrague (Anglet);;43.56,-1.66
La Mine d'Or;;47.46,-2.64
La Mine;;46.36,-1.75
La Normandelière;;46.54,-1.96
La Palue;;48.14,-5.05
La Petite Chambre d'Amour;;43.55,-1.67
La Pointe du Cap Ferret;;44.40,-1.40
La Roya;;42.81,9.42
La Rémigeasse;;45.73,-1.56
La Salie;;44.49,-1.39
La Tonnara;;41.44,8.97
La Torche;;47.82,-4.50
Labenne Océan;;43.64,-1.60
Lacanau Nord;;45.02,-1.44
Lacanau;;45.01,-1.44
Larache;;35.20,-6.47
Laxe;;43.35,-9.16
Le Cap Ferret;;44.62,-1.40
Le Club;;43.54,-1.67
Le Goudoul;;47.62,-4.21
Le Gouérou;;48.50,-4.91
Le Grand Crohot;;44.83,-1.47
Le Gurp;45.46,-1.29;
Le Kérou;;47.61,-3.67
Le Loch;;47.59,-3.80
Le Minou;;47.89,-4.68
Le Métro;;43.60,-1.63
Le Palus;;48.74,-2.77
Le Pin Sec;45.29,-1.31;
Le Porge;;44.90,-1.46
Le Rozel;;49.48,-2.37
Le Truc Vert;;44.72,-1.39
Le Veillon;;46.36,-1.75
Le Verdon;45.56,-1.34;
Le Vivier;;44.48,-1.39
Le Wharf;;44.50,-1.39
Leffrinckoucke;;51.16,2.39
Les Alcyons;;43.51,-1.68
Les Boulassiers;;46.13,-1.16
Les Cavaliers;;43.56,-1.66
Les Chalets;;43.02,3.32
Les Corsaires;;43.55,-1.66
Les Dunes (Anglet);;43.56,-1.65
Les Dunes;;46.57,-1.99
Les Gouillauds;;45.98,-1.60
Les Grands Sables;;47.67,-3.55
Les Grenettes;;45.99,-1.62
Les Huttes;45.97,-1.52;
Les Sables Vignier;45.96,-1.53;
Les Sables d'Or;;43.55,-1.66
Les Sables-d'Olonne;;46.44,-1.89
Les Saintes-Maries-de-la-Mer;;43.16,4.68
Lesconil;;47.56,-4.30
Leucate-Plage;;42.88,3.19
Lostmarc'h;;48.09,-5.03
Malo-les-Bains;;51.15,2.37
Marbella;;43.52,-1.69
Marinella;;43.55,-1.66
Matosinhos;;41.18,-8.93
Mayarco;;43.49,-1.72
Mehdia;;34.26,-6.88
Milady;;43.51,-1.69
Miramar;;43.55,-1.67
Mohammedia;;33.79,-7.43
Montalivet;45.38,-1.30;45.38,-1.40
Nauzan;45.41,-1.23;45.55,-1.14
Nazaré;;39.65,-9.19
Ondres Plage;;43.65,-1.70
Oualidia;;32.75,-9.15
Pantín;;43.73,-8.18
Parlementia;;43.51,-1.69
Patos;;42.12,-8.96
Paul do Mar;32.72,-17.35;
Pen Hat;;48.11,-4.91
Pen er Malo;;47.60,-3.97
Pentrez;;48.05,-4.76
Petit-Fort-Philippe;;51.14,1.94
Plaisance;;46.16,-1.04
Playa de Palma;39.36,2.68;
Pointe Espagnole;;45.81,-1.38
Pontaillac;45.42,-1.26;45.54,-1.13
Pornichet;;46.98,-2.86
Pors Carn;;47.89,-4.47
Pors ar Vag;;48.36,-4.90
Porsmilin;;47.91,-4.68
Porsmoguer;;48.36,-4.91
Porspoder;;48.66,-4.92
Port-la-Nouvelle;;42.97,3.19
Porto;;41.16,-8.91
Porz Naye;;48.72,-4.73
Póvoa de Varzim;;41.37,-8.90
Rochebonne;48.72,-2.11;
Royan Grande Plage;45.55,-1.13;
Safi;;32.38,-9.42
Saint-Jean-de-Monts;46.64,-2.21;
Saint-Trojan;;45.80,-1.60
Sainte-Anne-la-Palud;;48.08,-4.77
Santa Bárbara;37.92,-25.55;
Sauveterre;;46.52,-1.97
Sciotot;;49.41,-2.35
Sidi Ifni;;29.37,-10.46
Sines;37.96,-9.00;
Siouville;;49.59,-1.99
Soulac;45.60,-1.34;
Super Sud (Lacanau);;44.99,-1.44
Surtainville;;49.39,-2.07
São Pedro de Moel;;39.76,-9.16
Tarnos;;43.58,-1.64
Trez-Bellec;;48.04,-4.81
Tronoën;;47.83,-4.50
Trégana;;47.94,-4.95
Trénez;;47.42,-4.09
Tréompan;;48.65,-4.77
Urville-Nacqueville;49.78,-1.73;
Vagueira;;40.55,-8.90
Valentin;;47.14,-2.64
Vensac;45.41,-1.30;45.41,-1.40
Vert Bois;;45.78,-1.60
Vila do Conde;;41.35,-8.88
Véryac'h;;48.09,-4.61
Zarautz;;43.39,-2.19
"""
