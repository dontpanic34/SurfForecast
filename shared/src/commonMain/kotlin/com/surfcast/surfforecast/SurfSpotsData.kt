package com.surfcast.surfforecast

data class SurfSpotItem(
    val name: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    // Orientation de la plage : direction (degres, 0-359) vers laquelle elle regarde, c'est-a-dire
    // d'ou vient la houle qui la frappe de face (275 = plein ouest). Sert au score pour :
    //  - la direction de la houle (de face = 1, de travers = moins, a 90 degres = 0) ;
    //  - offshore / onshore : le vent d'onshore vient de la mer (meme direction), l'offshore de
    //    derriere la plage (direction opposee). Valeurs par defaut estimees, modifiables dans
    //    Parametres > Previsions. null = neutre (ancienne regle : plage orientee plein ouest).
    val idealSwellDirection: Int? = null
)

data class SurfSubRegionItem(val name: String, val spots: List<SurfSpotItem>)
data class SurfRegionItem(val name: String, val subRegions: List<SurfSubRegionItem>)
data class SurfCountryItem(val name: String, val regions: List<SurfRegionItem>)

object SurfDatabase {
    val countries = listOf(
        SurfCountryItem(
            name = "France",
            regions = listOf(
                SurfRegionItem(
                    name = "Nouvelle-Aquitaine",
                    subRegions = listOf(
                        SurfSubRegionItem("Gironde", listOf(
                            SurfSpotItem("Le Verdon", 45.5480, -1.0960, 285),
                            SurfSpotItem("La Chambrette", 45.54747, -1.05450, 30), // orientation lue sur la photo
                            SurfSpotItem("Soulac", 45.5140, -1.1300, 305),
                            SurfSpotItem("L'Amélie", 45.4950, -1.1440, 295),
                            SurfSpotItem("Le Gurp", 45.4370, -1.1550, 280),
                            SurfSpotItem("Vensac", 45.40640, -1.16080, 270),
                            SurfSpotItem("Montalivet", 45.3800, -1.1590, 270),
                            SurfSpotItem("Le Pin Sec", 45.26835, -1.16559, 280),
                            SurfSpotItem("Hourtin", 45.1850, -1.1770, 275),
                            SurfSpotItem("Carcans", 45.0830, -1.1960, 275),
                            SurfSpotItem("Lacanau Nord", 45.00950, -1.20220, 275),
                            SurfSpotItem("Lacanau", 44.9980, -1.2050, 275),
                            SurfSpotItem("Lacanau Sud", 44.99440, -1.20320, 275),
                            SurfSpotItem("Super Sud (Lacanau)", 44.97960, -1.20452, 275),
                            SurfSpotItem("Le Porge", 44.8870, -1.2180, 275),
                            SurfSpotItem("La Jenny", 44.8350, -1.2290, 280),
                            SurfSpotItem("Le Grand Crohot", 44.7950, -1.2400, 280),
                            SurfSpotItem("Le Truc Vert", 44.7150, -1.2470, 275),
                            SurfSpotItem("La Garonne", 44.69780, -1.25353, 275),
                            SurfSpotItem("L'Horizon", 44.65490, -1.25940, 275),
                            SurfSpotItem("Le Cap Ferret", 44.6280, -1.2480, 275),
                            SurfSpotItem("La Pointe du Cap Ferret", 44.61790, -1.25430, 205), // orientation douteuse
                            SurfSpotItem("La Lagune", 44.54690, -1.24990, 290),
                            SurfSpotItem("La Salie", 44.5200, -1.2510, 260),
                            SurfSpotItem("Le Wharf", 44.51570, -1.25630, 260) // orientation douteuse
                        )),
                        SurfSubRegionItem("Landes", listOf(
                            SurfSpotItem("Le Vivier", 44.45852, -1.25386, 280),
                            SurfSpotItem("Biscarrosse Plage Nord", 44.44908, -1.25590, 275),
                            SurfSpotItem("Biscarrosse", 44.4480, -1.2540, 275),
                            SurfSpotItem("Biscarrosse Plage Sud", 44.44231, -1.25653, 275),
                            SurfSpotItem("Remember", 44.22200, -1.29850, 275),
                            SurfSpotItem("Mimizan", 44.2080, -1.2980, 280),
                            SurfSpotItem("Lespecier", 44.16436, -1.30733, 280),
                            SurfSpotItem("Contis", 44.0930, -1.3250, 280),
                            SurfSpotItem("Cap de l'Homy", 44.03874, -1.34096, 280),
                            SurfSpotItem("Vielle-Saint-Girons", 43.9530, -1.3650, 280),
                            SurfSpotItem("Arnaoutchot (Arna)", 43.91131, -1.37487, 280),
                            SurfSpotItem("La Lette Blanche", 43.90259, -1.37774, 285),
                            SurfSpotItem("Moliets", 43.8540, -1.3930, 290),
                            SurfSpotItem("Messanges", 43.8160, -1.4050, 280),
                            SurfSpotItem("Les Sablères", 43.79300, -1.41360, 280),
                            SurfSpotItem("Vieux-Boucau", 43.78830, -1.41439, 270), // position approchée
                            SurfSpotItem("Soustons Plage", 43.77608, -1.41833, 280), // orientation lue sur la photo
                            SurfSpotItem("Les Casernes", 43.72331, -1.43287, 280),
                            SurfSpotItem("Le Penon", 43.70895, -1.43649, 280),
                            SurfSpotItem("Les Bourdaines", 43.69804, -1.43820, 275),
                            SurfSpotItem("Seignosse", 43.6980, -1.4360, 270),
                            SurfSpotItem("Les Estagnots", 43.68701, -1.44050, 275), // orientation lue sur la photo
                            SurfSpotItem("Les Culs Nus", 43.67999, -1.44057, 275), // orientation lue sur la photo
                            SurfSpotItem("La Gravière", 43.67168, -1.44145, 270),
                            SurfSpotItem("Hossegor", 43.6650, -1.4420, 280),
                            SurfSpotItem("La Centrale", 43.66220, -1.44420, 290),
                            SurfSpotItem("La Sud", 43.66032, -1.44423, 285),
                            SurfSpotItem("Notre Dame", 43.65769, -1.44581, 270), // position approchée
                            SurfSpotItem("L'Estacade", 43.65479, -1.44548, 285), // orientation lue sur la photo
                            SurfSpotItem("Le Prévent", 43.64989, -1.44590, 285),
                            SurfSpotItem("Santosha", 43.64773, -1.44556, 285),
                            SurfSpotItem("Capbreton", 43.6420, -1.4450, 300),
                            SurfSpotItem("La Piste (VVF)", 43.64103, -1.44694, 290),
                            SurfSpotItem("Les Océanides", 43.63677, -1.44900, 290),
                            SurfSpotItem("La Pointe", 43.62627, -1.45776, 295),
                            SurfSpotItem("Labenne Océan", 43.59973, -1.47329, 295),
                            SurfSpotItem("Ondres Plage", 43.57820, -1.49030, 295),
                            SurfSpotItem("Le Métro", 43.55798, -1.50393, 295),
                            SurfSpotItem("La Digue (Tarnos)", 43.53036, -1.52088, 300) // orientation lue sur la photo
                        )),
                        SurfSubRegionItem("Pays Basque", listOf(
                            SurfSpotItem("Tarnos", 43.5350, -1.5170, 300),
                            SurfSpotItem("Boucau", 43.5326, -1.5199, 300), // plage de la Digue, rive nord de l'Adour
                            SurfSpotItem("La Barre", 43.52690, -1.51900, 295), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Les Cavaliers", 43.52104, -1.52660, 290),
                            SurfSpotItem("Les Dunes (Anglet)", 43.51790, -1.52900, 295),
                            SurfSpotItem("L'Océan", 43.51440, -1.53190, 300),
                            SurfSpotItem("La Madrague (Anglet)", 43.51226, -1.53594, 300),
                            SurfSpotItem("Les Corsaires", 43.50740, -1.53750, 295),
                            SurfSpotItem("Marinella", 43.50409, -1.53891, 300),
                            SurfSpotItem("Anglet", 43.5040, -1.5360, 300),
                            SurfSpotItem("Les Sables d'Or", 43.50200, -1.54085, 300),
                            SurfSpotItem("Le Club", 43.49921, -1.54397, 300),
                            SurfSpotItem("La Petite Chambre d'Amour", 43.49580, -1.54660, 310),
                            SurfSpotItem("Miramar", 43.48830, -1.55550, 305),
                            SurfSpotItem("La Grande Plage", 43.48481, -1.55892, 320),
                            SurfSpotItem("Biarritz", 43.4830, -1.5600, 315),
                            SurfSpotItem("La Côte des Basques", 43.47544, -1.56777, 290),
                            SurfSpotItem("Marbella", 43.46780, -1.57350, 300),
                            SurfSpotItem("Milady", 43.46468, -1.57727, 300), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Ilbarritz", 43.45453, -1.58452, 300),
                            SurfSpotItem("Erretegia", 43.44610, -1.59021, 305),
                            SurfSpotItem("Bidart", 43.4380, -1.5950, 300),
                            SurfSpotItem("L'Uhabia", 43.43160, -1.60010, 335),
                            SurfSpotItem("Parlementia", 43.42786, -1.60700, 325),
                            SurfSpotItem("Les Alcyons", 43.42690, -1.61550, 330),
                            SurfSpotItem("Guéthary", 43.4240, -1.6110, 325),
                            SurfSpotItem("Cenitz", 43.42250, -1.62010, 325),
                            SurfSpotItem("Mayarco", 43.41870, -1.62550, 315),
                            SurfSpotItem("Lafitenia", 43.41403, -1.62812, 310),
                            SurfSpotItem("Erromardie", 43.40768, -1.64013, 330),
                            SurfSpotItem("Saint-Jean-de-Luz", 43.4070, -1.6370, 325),
                            SurfSpotItem("Belharra", 43.40320, -1.69260, 315), // orientation lue sur la photo, orientation douteuse, récif au large
                            SurfSpotItem("Sainte-Barbe (Saint-Jean-de-Luz)", 43.39907, -1.66618, 320), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Les Deux Jumeaux", 43.37840, -1.75770, 320),
                            SurfSpotItem("Hendaye", 43.3730, -1.7740, 340)
                        )),
                        SurfSubRegionItem("Charente-Maritime", listOf(
                            SurfSpotItem("Le Lizay", 46.25630, -1.51740, 325),
                            SurfSpotItem("Petit Bec", 46.25349, -1.51971, 315),
                            SurfSpotItem("La Conche des Baleines", 46.24640, -1.54040, 340),
                            SurfSpotItem("Grignon", 46.20150, -1.52950, 205),
                            SurfSpotItem("La Pergola", 46.18970, -1.43260, 205),
                            SurfSpotItem("Le Pas des Bœufs", 46.17480, -1.38870, 210),
                            SurfSpotItem("Gros Jonc", 46.17180, -1.38050, 215),
                            SurfSpotItem("Les Gouillauds", 46.16702, -1.36869, 220),
                            SurfSpotItem("Les Grenettes", 46.16135, -1.35753, 225), // position approchée
                            SurfSpotItem("Chef de Baie", 46.14769, -1.20995, 195),
                            SurfSpotItem("Chassiron", 46.04175, -1.40322, 330), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Les Boulassiers", 46.00875, -1.33555, 45), // position approchée
                            SurfSpotItem("Les Huttes", 46.00855, -1.39272, 245),
                            SurfSpotItem("Plaisance", 45.99710, -1.31830, 50),
                            SurfSpotItem("Les Sables Vignier", 45.96190, -1.38620, 265),
                            SurfSpotItem("La Cotinière", 45.91637, -1.33043, 225), // position approchée, orientation lue sur la photo
                            SurfSpotItem("La Rémigeasse", 45.89550, -1.28870, 230),
                            SurfSpotItem("Les Allassins", 45.86980, -1.25870, 245),
                            SurfSpotItem("Vert Bois", 45.86600, -1.25780, 250),
                            SurfSpotItem("Grand-Village", 45.85420, -1.24750, 255), // position en retrait de la plage
                            SurfSpotItem("Saint-Trojan", 45.84110, -1.25320, 260),
                            SurfSpotItem("Pointe Espagnole", 45.77902, -1.24155, 290),
                            SurfSpotItem("La Côte Sauvage", 45.73114, -1.23825, 265),
                            SurfSpotItem("La Grande Côte", 45.65250, -1.12470, 220),
                            SurfSpotItem("Nauzan", 45.63790, -1.07730, 205),
                            SurfSpotItem("Pontaillac", 45.62550, -1.05210, 235), // orientation douteuse
                            SurfSpotItem("Royan Grande Plage", 45.61797, -1.01581, 215) // position approchée
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Bretagne & Vendée",
                    subRegions = listOf(
                        SurfSubRegionItem("Vendée", listOf(
                            SurfSpotItem("Barbâtre", 46.94170, -2.18810, 235),
                            SurfSpotItem("Saint-Jean-de-Monts", 46.78590, -2.08380, 210),
                            SurfSpotItem("Les Demoiselles", 46.77070, -2.05210, 225),
                            SurfSpotItem("Les Salins", 46.76159, -2.04205, 225),
                            SurfSpotItem("Les Mouettes", 46.74893, -2.02133, 225),
                            SurfSpotItem("La Pège", 46.73910, -2.00800, 225),
                            SurfSpotItem("Parée Préneau", 46.73602, -1.98655, 225), // position approchée
                            SurfSpotItem("Riez", 46.72040, -1.98310, 240),
                            SurfSpotItem("Sion", 46.71394, -1.97811, 265), // position approchée
                            SurfSpotItem("Les Vieilles", 46.69490, -2.31220, 170), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Saint-Gilles-Croix-de-Vie", 46.6901, -1.9400, 230), // Grande Plage
                            SurfSpotItem("Les Dunes", 46.65557, -1.89590, 250), // position approchée
                            SurfSpotItem("La Sauzaie", 46.64237, -1.89087, 230), // position approchée
                            SurfSpotItem("La Parée", 46.62450, -1.87610, 245),
                            SurfSpotItem("La Normandelière", 46.61360, -1.86170, 225),
                            SurfSpotItem("Sauveterre", 46.55258, -1.83322, 250),
                            SurfSpotItem("L'Aubraie", 46.51710, -1.80797, 260), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Les Sables-d'Olonne", 46.4805, -1.7611, 245), // Tanchet
                            SurfSpotItem("Le Veillon", 46.43438, -1.65860, 220),
                            SurfSpotItem("La Mine", 46.41467, -1.63043, 205),
                            SurfSpotItem("Jard-sur-Mer", 46.4086, -1.5791, 190),
                            SurfSpotItem("Le Rocher", 46.39910, -1.50660, 220),
                            SurfSpotItem("Les Conches", 46.38871, -1.49373, 240),
                            SurfSpotItem("Longeville", 46.3837, -1.4899, 245), // Bud Bud
                            SurfSpotItem("La Terrière", 46.36100, -1.47640, 255),
                            SurfSpotItem("L'Embarcadère", 46.34270, -1.42790, 150),
                            SurfSpotItem("Le Phare", 46.34240, -1.46210, 200),
                            SurfSpotItem("La Tranche-sur-Mer", 46.3400, -1.4380, 170)
                        )),
                        SurfSubRegionItem("Loire-Atlantique", listOf(
                            SurfSpotItem("Valentin", 47.27820, -2.49870, 215),
                            SurfSpotItem("La Govelle", 47.26742, -2.45288, 220), // position approchée
                            SurfSpotItem("La Baule", 47.28150, -2.40020, 175),
                            SurfSpotItem("Pornichet", 47.26760, -2.35130, 230),
                            SurfSpotItem("Bonne Source", 47.24970, -2.33010, 215),
                            SurfSpotItem("La Courance", 47.23981, -2.27228, 160),
                            SurfSpotItem("Préfailles", 47.12770, -2.22230, 215),
                            SurfSpotItem("Saint-Brevin-l'Océan", 47.22720, -2.17860, 240),
                            SurfSpotItem("Gohaud", 47.19090, -2.16220, 280),
                            SurfSpotItem("L'Ermitage", 47.20620, -2.16130, 265)
                        )),
                        SurfSubRegionItem("Morbihan", listOf(
                            SurfSpotItem("La Falaise", 47.76386, -3.52603, 240),
                            SurfSpotItem("Le Loch", 47.75539, -3.51492, 230),
                            SurfSpotItem("Pen er Malo", 47.74580, -3.50700, 245),
                            SurfSpotItem("Les Moules (Fort-Bloqué)", 47.73665, -3.50189, 250), // position approchée
                            SurfSpotItem("Les Kaolins", 47.72370, -3.49280, 235),
                            SurfSpotItem("Toulhars", 47.70800, -3.37860, 130),
                            SurfSpotItem("Gâvres", 47.6950, -3.3460, 180),
                            SurfSpotItem("Le Magouëro", 47.66590, -3.25100, 220),
                            SurfSpotItem("Donnant (Belle-Île)", 47.32628, -3.23600, 255),
                            SurfSpotItem("La Barre d'Étel", 47.65020, -3.20169, 225), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Kerhillio", 47.63320, -3.20113, 245),
                            SurfSpotItem("Quiberon", 47.5180, -3.1550, 260),
                            SurfSpotItem("Port Blanc (Quiberon)", 47.52060, -3.15450, 245),
                            SurfSpotItem("Port Bara", 47.51420, -3.15170, 260),
                            SurfSpotItem("La Guérite", 47.59270, -3.14860, 245),
                            SurfSpotItem("Mané Guen", 47.57650, -3.14010, 260),
                            SurfSpotItem("Sainte-Barbe", 47.60805, -3.13639, 235), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Penthièvre (l'isthme)", 47.55513, -3.13391, 265), // position approchée, orientation lue sur la photo
                            SurfSpotItem("La Grande Plage (Quiberon)", 47.47930, -3.12100, 185),
                            SurfSpotItem("Men-Dû", 47.57650, -3.04780, 160),
                            SurfSpotItem("Suscinio", 47.50470, -2.72880, 170),
                            SurfSpotItem("Penvins", 47.49770, -2.69070, 210),
                            SurfSpotItem("La Mine d'Or", 47.47360, -2.49050, 260)
                        )),
                        SurfSubRegionItem("Finistère Sud", listOf(
                            SurfSpotItem("La Baie des Trépassés", 48.04640, -4.70700, 285),
                            SurfSpotItem("Pors Théolen", 48.06130, -4.67250, 0), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Pen Hat", 48.27550, -4.61810, 230),
                            SurfSpotItem("Porz Naye", 48.28270, -4.61310, 0), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Véryac'h", 48.26200, -4.61260, 165),
                            SurfSpotItem("Cabestan", 48.01200, -4.59770, 225),
                            SurfSpotItem("Saint-Tugen", 48.02322, -4.59333, 210), // position approchée
                            SurfSpotItem("Lervily", 48.00010, -4.56590, 170),
                            SurfSpotItem("Kerloc'h", 48.25780, -4.55850, 185),
                            SurfSpotItem("Lostmarc'h", 48.20970, -4.55400, 250),
                            SurfSpotItem("Kersiguénou", 48.25410, -4.55290, 270), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Goulien", 48.24500, -4.54570, 280),
                            SurfSpotItem("La Palue", 48.20522, -4.54401, 270), // position approchée
                            SurfSpotItem("Kersiny", 48.00550, -4.51360, 190),
                            SurfSpotItem("Morgat", 48.2250, -4.5020, 125),
                            SurfSpotItem("Gwendrez", 47.99170, -4.48170, 235),
                            SurfSpotItem("Pors Poulhan", 47.98500, -4.46280, 195),
                            SurfSpotItem("Penhors", 47.94323, -4.40275, 225), // position approchée
                            SurfSpotItem("Plovan", 47.90910, -4.37960, 245),
                            SurfSpotItem("Trez-Bellec", 48.21330, -4.37540, 240),
                            SurfSpotItem("Kermabec", 47.87620, -4.36040, 255),
                            SurfSpotItem("Pors Carn", 47.83006, -4.35007, 305), // orientation lue sur la photo
                            SurfSpotItem("La Torche", 47.8420, -4.3492, 260), // plage au nord de la pointe
                            SurfSpotItem("Tronoën", 47.85610, -4.32889, 260), // position approchée
                            SurfSpotItem("Le Ris", 48.09470, -4.30290, 320), // orientation lue sur la photo
                            SurfSpotItem("Pentrez", 48.18980, -4.30040, 240),
                            SurfSpotItem("Pors ar Vag", 48.16980, -4.29310, 295),
                            SurfSpotItem("Sainte-Anne-la-Palud", 48.13950, -4.27670, 260),
                            SurfSpotItem("Le Goudoul", 47.79300, -4.23090, 175),
                            SurfSpotItem("Lesconil", 47.79848, -4.21405, 160), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Kersidan", 47.79620, -3.82200, 180),
                            SurfSpotItem("Dourveil", 47.79370, -3.81200, 215),
                            SurfSpotItem("Trénez", 47.78860, -3.70290, 215),
                            SurfSpotItem("Le Kérou", 47.76780, -3.56350, 205),
                            SurfSpotItem("Bellangenêt", 47.76550, -3.55700, 210),
                            SurfSpotItem("Les Grands Sables", 47.76580, -3.54780, 180)
                        )),
                        SurfSubRegionItem("Finistère Nord", listOf(
                            SurfSpotItem("Porsmoguer", 48.40380, -4.77820, 240), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Le Gouérou", 48.45650, -4.77170, 295),
                            SurfSpotItem("Blancs Sablons", 48.36744, -4.76051, 290), // position approchée
                            SurfSpotItem("Porspoder", 48.5329, -4.7528, 300), // Penfoul (Landunvez) ; angle incertain, entre 290 et 330
                            SurfSpotItem("Le Trez-Hir", 48.34930, -4.69890, 125),
                            SurfSpotItem("Porsmilin", 48.35570, -4.67990, 180),
                            SurfSpotItem("Tréompan", 48.57010, -4.67500, 320),
                            SurfSpotItem("Trégana", 48.35260, -4.66600, 205),
                            SurfSpotItem("Déolen", 48.34555, -4.64070, 185), // orientation douteuse
                            SurfSpotItem("Le Minou", 48.33820, -4.61690, 185), // orientation douteuse
                            SurfSpotItem("Sainte-Anne-du-Portzic", 48.36160, -4.55330, 150), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("La Grève Blanche", 48.62960, -4.52960, 350),
                            SurfSpotItem("Le Vougot", 48.63100, -4.45890, 315),
                            SurfSpotItem("Boutrouilles", 48.65460, -4.40900, 0), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Keremma", 48.64990, -4.26990, 345),
                            SurfSpotItem("Moguériec", 48.69350, -4.08740, 340),
                            SurfSpotItem("Le Dossen", 48.70028, -4.05498, 275), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Primel-Trégastel", 48.71290, -3.81080, 25),
                            SurfSpotItem("Poul Rodou", 48.69100, -3.70030, 20),
                            SurfSpotItem("Le Moulin de la Rive", 48.68740, -3.67670, 345),
                            SurfSpotItem("Les Sables Blancs", 48.69226, -3.66308, 325), // orientation lue sur la photo
                            SurfSpotItem("Porz ar Villiec", 48.69410, -3.64790, 355)
                        )),
                        SurfSubRegionItem("Côtes-d'Armor", listOf(
                            SurfSpotItem("Saint-Efflam", 48.66980, -3.60320, 10),
                            SurfSpotItem("Tresmeur", 48.76570, -3.58170, 245),
                            SurfSpotItem("Beg Léguer", 48.73680, -3.55100, 260),
                            SurfSpotItem("Goas Lagorn", 48.74550, -3.54970, 255),
                            SurfSpotItem("Trestraou", 48.81561, -3.45573, 15),
                            SurfSpotItem("Trestrignel", 48.82010, -3.43230, 355),
                            SurfSpotItem("Trestel", 48.81944, -3.35474, 335), // position approchée
                            SurfSpotItem("Port-Blanc (Penvénan)", 48.83576, -3.31052, 5),
                            SurfSpotItem("Le Palus", 48.67570, -2.88240, 50),
                            SurfSpotItem("Port Goret", 48.67190, -2.86490, 350),
                            SurfSpotItem("Les Rosaires", 48.56420, -2.75190, 20),
                            SurfSpotItem("Le Val-André", 48.58917, -2.55424, 305),
                            SurfSpotItem("Caroual", 48.62020, -2.48040, 315),
                            SurfSpotItem("Sables-d'Or-les-Pins", 48.64450, -2.40730, 345),
                            SurfSpotItem("Les Grèves d'en Bas", 48.66170, -2.35380, 315),
                            SurfSpotItem("La Fosse", 48.66600, -2.34540, 320),
                            SurfSpotItem("Cap Fréhel", 48.68831, -2.31813, 0), // position approchée
                            SurfSpotItem("Saint-Cast", 48.63170, -2.25330, 70)
                        )),
                        SurfSubRegionItem("Ille-et-Vilaine", listOf(
                            SurfSpotItem("La Garde Guérin", 48.63470, -2.13600, 325),
                            SurfSpotItem("Longchamp", 48.63680, -2.12230, 340),
                            SurfSpotItem("L'Écluse", 48.63650, -2.05430, 15),
                            SurfSpotItem("Le Sillon", 48.65660, -2.01330, 335),
                            SurfSpotItem("La Hoguette", 48.66160, -2.00020, 320),
                            SurfSpotItem("Rochebonne", 48.66610, -1.99280, 305),
                            SurfSpotItem("Du Guesclin", 48.69260, -1.89960, 330)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Normandie & Nord",
                    subRegions = listOf(
                        SurfSubRegionItem("Manche", listOf(
                            SurfSpotItem("La Baie d'Écalgrain", 49.69130, -1.94010, 265),
                            SurfSpotItem("Urville-Nacqueville", 49.67830, -1.73250, 0),
                            SurfSpotItem("L'Anse du Brick", 49.66880, -1.48780, 315),
                            SurfSpotItem("Collignon", 49.65700, -1.56950, 15),
                            SurfSpotItem("Vauville", 49.63470, -1.85060, 255),
                            SurfSpotItem("Biville", 49.60960, -1.84330, 265),
                            SurfSpotItem("Siouville", 49.55077, -1.81987, 285), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Diélette", 49.54883, -1.86259, 320), // position approchée
                            SurfSpotItem("Sciotot", 49.50120, -1.84620, 255),
                            SurfSpotItem("Le Rozel", 49.48010, -1.84630, 270),
                            SurfSpotItem("Surtainville", 49.46100, -1.83070, 245),
                            SurfSpotItem("Baubigny", 49.42220, -1.82570, 270),
                            SurfSpotItem("Hattainville", 49.39970, -1.82340, 260),
                            SurfSpotItem("Carteret", 49.37787, -1.78695, 220), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Bréville-sur-Mer", 48.87530, -1.57440, 280),
                            SurfSpotItem("Kairon", 48.79450, -1.57220, 270),
                            SurfSpotItem("Carolles", 48.75670, -1.57350, 275)
                        )),
                        SurfSubRegionItem("Normandie", listOf(
                            SurfSpotItem("Omaha Beach", 49.36840, -0.87190, 25),
                            SurfSpotItem("Arromanches", 49.34050, -0.61960, 5),
                            SurfSpotItem("Asnelles", 49.34230, -0.58260, 350),
                            SurfSpotItem("Courseulles-sur-Mer", 49.33600, -0.45140, 5),
                            SurfSpotItem("Luc-sur-Mer", 49.32050, -0.35470, 30),
                            SurfSpotItem("Houlgate", 49.30240, -0.07610, 330),
                            SurfSpotItem("Blonville-sur-Mer", 49.34020, 0.02800, 320),
                            SurfSpotItem("Deauville", 49.36060, 0.06430, 310),
                            SurfSpotItem("Sainte-Adresse", 49.50640, 0.06980, 225),
                            SurfSpotItem("Trouville", 49.37010, 0.08010, 305),
                            SurfSpotItem("Le Havre", 49.49570, 0.08970, 250),
                            SurfSpotItem("Antifer", 49.64700, 0.15310, 265),
                            SurfSpotItem("Étretat", 49.71040, 0.20190, 315),
                            SurfSpotItem("Vaucottes", 49.73800, 0.29090, 340),
                            SurfSpotItem("Yport", 49.74010, 0.30840, 355),
                            SurfSpotItem("Fécamp", 49.76050, 0.36530, 305), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Les Petites Dalles", 49.82540, 0.52390, 315),
                            SurfSpotItem("Saint-Aubin-sur-Mer", 49.89500, 0.87110, 345),
                            SurfSpotItem("Quiberville", 49.90740, 0.92240, 340),
                            SurfSpotItem("Pourville", 49.91568, 1.03101, 345), // position approchée
                            SurfSpotItem("Dieppe", 49.93450, 1.09250, 355), // orientation douteuse
                            SurfSpotItem("Berneval", 49.96590, 1.19470, 335),
                            SurfSpotItem("Le Tréport", 50.06180, 1.36620, 330)
                        )),
                        SurfSubRegionItem("Hauts-de-France", listOf(
                            SurfSpotItem("Bray-Dunes", 51.08050, 2.51420, 335),
                            SurfSpotItem("Leffrinckoucke", 51.06260, 2.44940, 340),
                            SurfSpotItem("Malo-les-Bains", 51.05350, 2.39930, 350),
                            SurfSpotItem("Petit-Fort-Philippe", 51.01150, 2.11370, 320),
                            SurfSpotItem("Wissant", 50.88830, 1.65980, 315),
                            SurfSpotItem("Cap Gris-Nez", 50.87110, 1.58341, 305), // position approchée
                            SurfSpotItem("Wimereux", 50.76860, 1.60500, 310),
                            SurfSpotItem("Le Portel", 50.71170, 1.57150, 280),
                            SurfSpotItem("Équihen-Plage", 50.66730, 1.56870, 260),
                            SurfSpotItem("Hardelot", 50.63660, 1.57570, 270),
                            SurfSpotItem("Berck", 50.40460, 1.55900, 280),
                            SurfSpotItem("Ault", 50.10395, 1.44800, 305),
                            SurfSpotItem("Mers-les-Bains", 50.06730, 1.38220, 320)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Méditerranée",
                    subRegions = listOf(
                        SurfSubRegionItem("Languedoc-Roussillon", listOf(
                            SurfSpotItem("Canet-Plage", 42.70080, 3.03840, 95), // orientation lue sur la photo
                            SurfSpotItem("Leucate-Plage", 42.89820, 3.05460, 100),
                            SurfSpotItem("Le Racou", 42.53820, 3.05630, 40),
                            SurfSpotItem("Port-la-Nouvelle", 43.00950, 3.06190, 125),
                            SurfSpotItem("Les Chalets", 43.10260, 3.11790, 115), // orientation lue sur la photo
                            SurfSpotItem("Le Môle (Cap d'Agde)", 43.28398, 3.52259, 125),
                            SurfSpotItem("La Roquille", 43.28830, 3.52630, 115),
                            SurfSpotItem("La Fontaine", 43.39230, 3.66100, 120),
                            SurfSpotItem("Le Lazaret", 43.39200, 3.67310, 195),
                            SurfSpotItem("Palavas", 43.52770, 3.93500, 150), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Carnon", 43.54050, 3.96790, 160),
                            SurfSpotItem("La Grande-Motte", 43.55700, 4.07430, 195),
                            SurfSpotItem("Le Boucanet", 43.54570, 4.11790, 220)
                        )),
                        SurfSubRegionItem("Provence", listOf(
                            SurfSpotItem("Les Saintes-Maries-de-la-Mer", 43.45660, 4.44490, 150),
                            SurfSpotItem("Les Arnettes", 43.32840, 5.04040, 200),
                            SurfSpotItem("Carro", 43.33060, 5.04170, 165),
                            SurfSpotItem("Le Verdon (Martigues)", 43.33210, 5.05020, 215),
                            SurfSpotItem("La Couronne", 43.33565, 5.05733, 170), // position approchée, orientation lue sur la photo
                            SurfSpotItem("Sausset", 43.32870, 5.11460, 190),
                            SurfSpotItem("Le Rouet", 43.33450, 5.17470, 170),
                            SurfSpotItem("La Pointe Rouge", 43.24470, 5.37100, 310),
                            SurfSpotItem("Le Prado", 43.26270, 5.37140, 230),
                            SurfSpotItem("Bonneveine", 43.25360, 5.37350, 265), // orientation douteuse
                            SurfSpotItem("Le Liouquet", 43.18200, 5.66720, 200)
                        )),
                        SurfSubRegionItem("Côte d'Azur", listOf(
                            SurfSpotItem("Le Cap Saint-Louis", 43.17800, 5.67510, 195),
                            SurfSpotItem("Les Lecques", 43.17610, 5.68970, 230),
                            SurfSpotItem("La Madrague (Saint-Cyr-sur-Mer)", 43.16790, 5.69490, 275),
                            SurfSpotItem("Renécros", 43.13420, 5.74940, 235), // orientation douteuse
                            SurfSpotItem("La Coudoulière", 43.09810, 5.81090, 230),
                            SurfSpotItem("Bonnegrâce", 43.11110, 5.81100, 245),
                            SurfSpotItem("Brutal Beach", 43.10840, 5.81240, 255),
                            SurfSpotItem("Les Sablettes", 43.07860, 5.89572, 185), // orientation lue sur la photo
                            SurfSpotItem("Le Mourillon", 43.10690, 5.94500, 185),
                            SurfSpotItem("L'Almanarre", 43.07751, 6.12636, 235),
                            SurfSpotItem("L'Ayguade", 43.10380, 6.17640, 135),
                            SurfSpotItem("Le Lavandou", 43.13450, 6.36710, 120),
                            SurfSpotItem("Cavalière", 43.15040, 6.43020, 185),
                            SurfSpotItem("Cavalaire", 43.17570, 6.53480, 115),
                            SurfSpotItem("La Nartelle", 43.32160, 6.66540, 85),
                            SurfSpotItem("Pampelonne", 43.22830, 6.66590, 90),
                            SurfSpotItem("Fréjus-Plage", 43.42300, 6.75790, 165),
                            SurfSpotItem("La Napoule", 43.52400, 6.94330, 110),
                            SurfSpotItem("Aérospatiale", 43.53830, 6.95610, 150),
                            SurfSpotItem("Palm Beach", 43.53480, 7.03790, 135),
                            SurfSpotItem("Gazagnaire", 43.53930, 7.03950, 120),
                            SurfSpotItem("La Salis", 43.57050, 7.12900, 35),
                            SurfSpotItem("Villeneuve-Loubet", 43.62924, 7.13406, 115),
                            SurfSpotItem("Le Cros-de-Cagnes", 43.65940, 7.17060, 180),
                            SurfSpotItem("Saint-Laurent-du-Var", 43.65750, 7.19500, 170),
                            SurfSpotItem("Villefranche-sur-Mer", 43.70270, 7.32010, 225) // orientation douteuse
                        )),
                        SurfSubRegionItem("Corse", listOf(
                            SurfSpotItem("Farinole", 42.73470, 9.34430, 285),
                            SurfSpotItem("Grisgione", 42.73370, 9.46130, 95),
                            SurfSpotItem("La Roya", 42.67560, 9.28650, 0),
                            SurfSpotItem("L'Arinella", 42.67150, 9.44680, 85),
                            SurfSpotItem("L'Ostriconi", 42.66240, 9.06040, 300), // orientation lue sur la photo
                            SurfSpotItem("Lozari", 42.64330, 9.01540, 335),
                            SurfSpotItem("Bodri", 42.63000, 8.91320, 320),
                            SurfSpotItem("Algajola", 42.61420, 8.87590, 300),
                            SurfSpotItem("Calvi", 42.55650, 8.77600, 0),
                            SurfSpotItem("Galéria", 42.41380, 8.64484, 15),
                            SurfSpotItem("Arone", 42.20720, 8.57930, 210),
                            SurfSpotItem("Peru", 42.14610, 8.59190, 245),
                            SurfSpotItem("Sagone", 42.11350, 8.69550, 225),
                            SurfSpotItem("Le Liamone", 42.07240, 8.71940, 270),
                            SurfSpotItem("Lava", 41.99230, 8.66780, 225),
                            SurfSpotItem("Capo di Feno", 41.93750, 8.62250, 250),
                            SurfSpotItem("Le Ricanto", 41.92170, 8.78080, 220),
                            SurfSpotItem("Marinella (Ajaccio)", 41.91099, 8.67946, 160), // position en retrait de la plage
                            SurfSpotItem("Travo", 41.90670, 9.40840, 115),
                            SurfSpotItem("Ruppione", 41.83220, 8.78410, 245),
                            SurfSpotItem("Tarco", 41.74890, 9.40360, 90),
                            SurfSpotItem("Cupabia", 41.73660, 8.78220, 235),
                            SurfSpotItem("Pinarello", 41.67450, 9.37570, 65),
                            SurfSpotItem("Arena Bianca", 41.67370, 8.89280, 325),
                            SurfSpotItem("Capu Laurosu", 41.66600, 8.88070, 285),
                            SurfSpotItem("Portigliolo", 41.65340, 8.87500, 290),
                            SurfSpotItem("Campomoro", 41.63050, 8.81580, 20),
                            SurfSpotItem("Tizzano", 41.53560, 8.85210, 240), // orientation lue sur la photo, orientation douteuse
                            SurfSpotItem("Roccapina", 41.49580, 8.93430, 180),
                            SurfSpotItem("La Tonnara", 41.42620, 9.10500, 280)
                        ))
                    )
                )
            )
        ),
        SurfCountryItem(
            name = "Espagne",
            regions = listOf(
                SurfRegionItem(
                    name = "Côte Nord",
                    subRegions = listOf(
                        SurfSubRegionItem("Pays Basque Espagnol", listOf(
                            SurfSpotItem("Hondarribia", 43.385, -1.792, 330),
                            SurfSpotItem("San Sebastián", 43.324, -1.975, 350),
                            SurfSpotItem("Zarautz", 43.287, -2.164, 350),
                            SurfSpotItem("Mundaka", 43.407, -2.698, 350),
                            SurfSpotItem("Sopelana", 43.385, -2.997, 330)
                        )),
                        SurfSubRegionItem("Cantabrie & Asturies", listOf(
                            SurfSpotItem("Laredo", 43.415, -3.428, 10),
                            SurfSpotItem("Berria", 43.465, -3.464, 350),
                            SurfSpotItem("Somo", 43.456, -3.743, 20),
                            SurfSpotItem("Santander", 43.473, -3.785, 30),
                            SurfSpotItem("Oyambre", 43.387, -4.323, 345),
                            SurfSpotItem("Rodiles", 43.5365, -5.367, 350),
                            SurfSpotItem("Gijón", 43.541, -5.656, 0),
                            SurfSpotItem("Xagó", 43.589, -5.835, 350),
                            SurfSpotItem("Salinas", 43.58, -5.956, 350),
                            SurfSpotItem("Navia", 43.547, -6.727, 350)
                        )),
                        SurfSubRegionItem("Galice", listOf(
                            SurfSpotItem("Ribadeo", 43.551, -7.039, 350),
                            SurfSpotItem("Pantín", 43.639, -8.113, 330),
                            SurfSpotItem("Doniños", 43.487, -8.328, 350),
                            SurfSpotItem("A Coruña", 43.371, -8.411, 320),
                            SurfSpotItem("Razo", 43.292, -8.706, 320),
                            SurfSpotItem("Malpica", 43.324, -8.813, 330),
                            SurfSpotItem("Laxe", 43.222, -9.012, 320)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Côte Ouest (Galice)",
                    subRegions = listOf(
                        SurfSubRegionItem("Costa da Morte", listOf(
                            SurfSpotItem("Fisterra", 42.906, -9.262, 280),
                            SurfSpotItem("Carnota", 42.832, -9.1, 270)
                        )),
                        SurfSubRegionItem("Rías Baixas", listOf(
                            SurfSpotItem("A Lanzada", 42.443, -8.877, 280),
                            SurfSpotItem("Montalvo", 42.379, -8.871, 250),
                            SurfSpotItem("Patos", 42.138, -8.823, 260),
                            SurfSpotItem("Baiona", 42.122, -8.845, 250)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Sud-Ouest (Andalousie atlantique)",
                    subRegions = listOf(
                        SurfSubRegionItem("Huelva", listOf(
                            SurfSpotItem("Isla Canela", 37.185, -7.334, 190),
                            SurfSpotItem("Mazagón", 37.135, -6.825, 200),
                            SurfSpotItem("Matalascañas", 37.0, -6.55, 215)
                        )),
                        SurfSubRegionItem("Cadix", listOf(
                            SurfSpotItem("Cádiz La Victoria", 36.512, -6.287, 260),
                            SurfSpotItem("Sancti Petri", 36.379, -6.206, 260),
                            SurfSpotItem("Roche", 36.332, -6.156, 240),
                            SurfSpotItem("Conil", 36.279, -6.092, 220),
                            SurfSpotItem("El Palmar", 36.241, -6.071, 230),
                            SurfSpotItem("Zahara de los Atunes", 36.138, -5.847, 230)
                        )),
                        SurfSubRegionItem("Détroit de Gibraltar", listOf(
                            SurfSpotItem("Bolonia", 36.089, -5.774, 200),
                            SurfSpotItem("Valdevaqueros", 36.067, -5.685, 190),
                            SurfSpotItem("Los Lances", 36.064, -5.635, 190)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Sud-Est & Méditerranée",
                    subRegions = listOf(
                        SurfSubRegionItem("Andalousie méditerranéenne", listOf(
                            SurfSpotItem("Málaga", 36.7, -4.43, 170),
                            SurfSpotItem("Cabo de Gata", 36.738, -2.11, 190)
                        )),
                        SurfSubRegionItem("Murcie & Alicante", listOf(
                            SurfSpotItem("Calblanque", 37.599, -0.748, 140),
                            SurfSpotItem("Alicante San Juan", 38.386, -0.413, 130)
                        )),
                        SurfSubRegionItem("Valence", listOf(
                            SurfSpotItem("Cullera", 39.16, -0.242, 90),
                            SurfSpotItem("Valence Malvarrosa", 39.48, -0.322, 90),
                            SurfSpotItem("Sagunto", 39.67, -0.206, 90)
                        )),
                        SurfSubRegionItem("Catalogne", listOf(
                            SurfSpotItem("Tarragone", 41.113, 1.258, 170),
                            SurfSpotItem("Sitges", 41.23, 1.81, 150),
                            SurfSpotItem("Barcelone", 41.378, 2.196, 150),
                            SurfSpotItem("Palamós", 41.85, 3.128, 110)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Îles (Baléares & Canaries)",
                    subRegions = listOf(
                        SurfSubRegionItem("Baléares", listOf(
                            SurfSpotItem("Ibiza Cala Comte", 38.96, 1.22, 270),
                            SurfSpotItem("Playa de Palma", 39.52, 2.76, 200),
                            SurfSpotItem("Cala Mesquida", 39.712, 3.43, 60),
                            SurfSpotItem("Pollença", 39.9, 3.08, 45),
                            SurfSpotItem("Menorca Cavalleria", 40.083, 4.083, 350)
                        )),
                        SurfSubRegionItem("Canaries", listOf(
                            SurfSpotItem("Famara", 29.1, -13.56, 320),
                            SurfSpotItem("El Quemao", 29.097, -13.67, 330),
                            SurfSpotItem("Corralejo", 28.739, -13.865, 350),
                            SurfSpotItem("El Cotillo", 28.685, -14.017, 320),
                            SurfSpotItem("Las Canteras", 28.138, -15.44, 320),
                            SurfSpotItem("El Médano", 28.048, -16.538, 170),
                            SurfSpotItem("Las Américas", 28.058, -16.727, 200),
                            SurfSpotItem("Puerto de la Cruz", 28.417, -16.546, 350)
                        ))
                    )
                )
            )
        ),
        SurfCountryItem(
            name = "Portugal",
            regions = listOf(
                SurfRegionItem(
                    name = "Façade Atlantique",
                    subRegions = listOf(
                        SurfSubRegionItem("Portugal Nord", listOf(
                            SurfSpotItem("Viana do Castelo", 41.688, -8.841, 270),
                            SurfSpotItem("Esposende", 41.534, -8.786, 270),
                            SurfSpotItem("Póvoa de Varzim", 41.373, -8.769, 270),
                            SurfSpotItem("Vila do Conde", 41.354, -8.743, 270),
                            SurfSpotItem("Matosinhos", 41.183, -8.7, 270),
                            SurfSpotItem("Porto", 41.161, -8.687, 270),
                            SurfSpotItem("Espinho", 41.008, -8.646, 270)
                        )),
                        SurfSubRegionItem("Aveiro & Figueira", listOf(
                            SurfSpotItem("Furadouro", 40.867, -8.657, 270),
                            SurfSpotItem("Costa Nova", 40.643, -8.75, 270),
                            SurfSpotItem("Vagueira", 40.552, -8.771, 270),
                            SurfSpotItem("Figueira da Foz", 40.155, -8.872, 270)
                        )),
                        SurfSubRegionItem("Portugal Centre", listOf(
                            SurfSpotItem("São Pedro de Moel", 39.757, -9.03, 270),
                            SurfSpotItem("Nazaré", 39.605, -9.077, 300),
                            SurfSpotItem("Foz do Arelho", 39.435, -9.227, 270),
                            SurfSpotItem("Baleal", 39.373, -9.34, 350),
                            SurfSpotItem("Peniche", 39.355, -9.378, 270),
                            SurfSpotItem("Consolação", 39.331, -9.333, 270),
                            SurfSpotItem("Santa Cruz", 39.133, -9.383, 270),
                            SurfSpotItem("Ribeira d'Ilhas", 38.998, -9.421, 290),
                            SurfSpotItem("Ericeira", 38.963, -9.418, 290)
                        )),
                        SurfSubRegionItem("Lisbonne & Alentejo", listOf(
                            SurfSpotItem("Praia Grande", 38.823, -9.475, 270),
                            SurfSpotItem("Guincho", 38.732, -9.473, 280),
                            SurfSpotItem("Cascais", 38.694, -9.422, 190),
                            SurfSpotItem("Carcavelos", 38.678, -9.334, 190),
                            SurfSpotItem("Costa da Caparica", 38.643, -9.245, 260),
                            SurfSpotItem("Comporta", 38.38, -8.79, 270),
                            SurfSpotItem("Sines", 37.956, -8.87, 270),
                            SurfSpotItem("Porto Covo", 37.856, -8.792, 270),
                            SurfSpotItem("Vila Nova de Milfontes", 37.724, -8.783, 270),
                            SurfSpotItem("Zambujeira do Mar", 37.523, -8.787, 270),
                            SurfSpotItem("Odeceixe", 37.437, -8.796, 270)
                        )),
                        SurfSubRegionItem("Algarve", listOf(
                            SurfSpotItem("Arrifana", 37.299, -8.871, 260),
                            SurfSpotItem("Amado", 37.166, -8.905, 260),
                            SurfSpotItem("Carrapateira", 37.192, -8.903, 270),
                            SurfSpotItem("Sagres", 37.009, -8.94, 230),
                            SurfSpotItem("Zavial", 37.046, -8.887, 190),
                            SurfSpotItem("Lagos", 37.113, -8.671, 190),
                            SurfSpotItem("Albufeira", 37.078, -8.158, 180),
                            SurfSpotItem("Faro", 37.0, -7.998, 180),
                            SurfSpotItem("Tavira", 37.117, -7.633, 180)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Îles (Madère & Açores)",
                    subRegions = listOf(
                        SurfSubRegionItem("Madère", listOf(
                            SurfSpotItem("Jardim do Mar", 32.748, -17.206, 230),
                            SurfSpotItem("Paul do Mar", 32.755, -17.234, 250),
                            SurfSpotItem("Porto Moniz", 32.868, -17.17, 340),
                            SurfSpotItem("Funchal Formosa", 32.644, -16.94, 180)
                        )),
                        SurfSubRegionItem("Açores", listOf(
                            SurfSpotItem("Santa Bárbara", 37.825, -25.532, 350),
                            SurfSpotItem("Mosteiros", 37.887, -25.82, 280),
                            SurfSpotItem("Quatro Ribeiras", 38.783, -27.219, 350)
                        ))
                    )
                )
            )
        ),
        SurfCountryItem(
            name = "Maroc",
            regions = listOf(
                SurfRegionItem(
                    name = "Côte Nord & Rabat",
                    subRegions = listOf(
                        SurfSubRegionItem("Tanger & Larache", listOf(
                            SurfSpotItem("Cap Spartel", 35.79, -5.919, 270),
                            SurfSpotItem("Asilah", 35.468, -6.035, 270),
                            SurfSpotItem("Larache", 35.199, -6.166, 270)
                        )),
                        SurfSubRegionItem("Rabat & Kénitra", listOf(
                            SurfSpotItem("Mehdia", 34.26, -6.67, 270),
                            SurfSpotItem("Rabat", 34.033, -6.834, 300),
                            SurfSpotItem("Bouznika", 33.786, -7.162, 320),
                            SurfSpotItem("Mohammedia", 33.7, -7.37, 330)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Casablanca & Doukkala",
                    subRegions = listOf(
                        SurfSubRegionItem("Casablanca", listOf(
                            SurfSpotItem("Ain Diab", 33.592, -7.674, 320),
                            SurfSpotItem("Dar Bouazza", 33.537, -7.8, 330)
                        )),
                        SurfSubRegionItem("El Jadida & Safi", listOf(
                            SurfSpotItem("Sidi Bouzid", 33.231, -8.547, 300),
                            SurfSpotItem("Oualidia", 32.736, -9.037, 280),
                            SurfSpotItem("Safi", 32.299, -9.243, 300)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Essaouira",
                    subRegions = listOf(
                        SurfSubRegionItem("Essaouira", listOf(
                            SurfSpotItem("Essaouira", 31.509, -9.77, 280),
                            SurfSpotItem("Sidi Kaouki", 31.358, -9.801, 300)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Agadir & Taghazout",
                    subRegions = listOf(
                        SurfSubRegionItem("Imsouane", listOf(
                            SurfSpotItem("Imsouane", 30.843, -9.823, 290),
                            SurfSpotItem("Imi Ouaddar", 30.659, -9.808, 300)
                        )),
                        SurfSubRegionItem("Taghazout & Agadir", listOf(
                            SurfSpotItem("Killer Point", 30.551, -9.715, 300),
                            SurfSpotItem("Taghazout", 30.544, -9.714, 300),
                            SurfSpotItem("Banana Beach", 30.49, -9.66, 300),
                            SurfSpotItem("Tamraght", 30.48, -9.685, 300),
                            SurfSpotItem("Agadir", 30.412, -9.608, 270)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Sud & Sahara",
                    subRegions = listOf(
                        SurfSubRegionItem("Anti-Atlas", listOf(
                            SurfSpotItem("Mirleft", 29.587, -9.981, 270),
                            SurfSpotItem("Legzira", 29.425, -10.05, 270),
                            SurfSpotItem("Sidi Ifni", 29.367, -10.177, 270)
                        )),
                        SurfSubRegionItem("Sahara", listOf(
                            SurfSpotItem("Dakhla", 23.714, -15.937, 300)
                        ))
                    )
                ),
                SurfRegionItem(
                    name = "Méditerranée",
                    subRegions = listOf(
                        SurfSubRegionItem("Rif & Oriental", listOf(
                            SurfSpotItem("Martil", 35.62, -5.276, 80),
                            SurfSpotItem("Al Hoceima", 35.244, -3.932, 10),
                            SurfSpotItem("Saïdia", 35.09, -2.23, 350)
                        ))
                    )
                )
            )
        )
    )

    // Le catalogue est fixe : mis à plat une seule fois (plusieurs centaines de spots).
    private val flatSpots by lazy { countries.flatMap { it.regions }.flatMap { it.subRegions }.flatMap { it.spots } }

    fun getAllSpots(): List<SurfSpotItem> = flatSpots

    fun findSpotByName(name: String): SurfSpotItem? {
        // Un pic du téléphone (« Mes pics ») passe avant le catalogue : il se comporte comme un spot.
        MyPeaks.find(name)?.let { return MyPeaks.asSpot(it) }
        return getAllSpots().firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
