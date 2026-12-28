package com.surfcast.surfforecast

// Atlas des nuages (sky_atlas_nuages.webp) : les 4 grands nuages nets de l'ancien atlas (photos détourées, réduites de moitié) et les
// 8 nuages générés en décembre 2026 (docs/maquettes/images-generees/nuage-*.webp). L'atlas flou de la brume (sky_atlas_flou.webp)
// ne sert plus (la brume n'est plus dessinée) : seuls les 4 grands y ont un rectangle.
internal object CloudAtlas {
    /** x, y, largeur, hauteur dans l'atlas net ; x, y, largeur, hauteur dans l'atlas flou. */
    val rects: List<IntArray> = listOf(
        intArrayOf(0, 0, 1158, 462, 0, 0, 1158, 462),
        intArrayOf(1160, 0, 641, 420, 1162, 0, 641, 420),
        intArrayOf(0, 464, 506, 410, 1807, 0, 506, 410),
        intArrayOf(508, 464, 574, 241, 2317, 0, 574, 241),
        intArrayOf(1084, 464, 236, 120, 0, 0, 1, 1),    // 4 petit 1
        intArrayOf(1322, 464, 243, 126, 0, 0, 1, 1),    // 5 petit 2
        intArrayOf(1567, 464, 285, 148, 0, 0, 1, 1),    // 6 moyen 1
        intArrayOf(0, 878, 280, 151, 0, 0, 1, 1),       // 7 moyen 2
        intArrayOf(282, 878, 306, 179, 0, 0, 1, 1),     // 8 gros 1
        intArrayOf(590, 878, 303, 185, 0, 0, 1, 1),     // 9 gros 2
        intArrayOf(895, 878, 311, 117, 0, 0, 1, 1),     // 10 gris (ciel très nuageux)
        intArrayOf(1208, 878, 300, 211, 0, 0, 1, 1)     // 11 pluie
    )
    /**
     * Les nuages tirés au hasard, classés par aire : grands (> 60 000), moyens, petits (<= 12 000). Les grands sont les photos nettes ;
     * les nouveaux gros nuages sont rangés avec les moyens (leur image est petite, on ne les agrandit pas trop). Le gris et celui de
     * pluie n'en font pas partie : [CloudPlan] les met à la place d'un nuage quand le ciel se charge ou qu'il pleut.
     */
    val sprites: List<CloudSprite> = listOf(
        CloudSprite(0, 2316, 924, 311492f),
        CloudSprite(1, 1283, 840, 118865f),
        CloudSprite(2, 1012, 821, 107937f),
        CloudSprite(3, 1148, 482, 67614f),
        CloudSprite(4, 236, 120, 8000f),
        CloudSprite(5, 243, 126, 8000f),
        CloudSprite(6, 285, 148, 20000f),
        CloudSprite(7, 280, 151, 20000f),
        CloudSprite(8, 306, 179, 40000f),
        CloudSprite(9, 303, 185, 40000f)
    )
    const val GREY = 10
    const val RAIN = 11
}
