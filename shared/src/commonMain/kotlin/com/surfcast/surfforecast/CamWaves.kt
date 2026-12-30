package com.surfcast.surfforecast

/** Une webcam qui tourne : la photo de toute la plage, et les images repères qui disent où elle regarde. */
data class RotatingCam(val strip: String, val marks: String, val positions: List<Int>, val total: Int)

/** « Vagues seulement » : activé ou non, et la zone gardée, en part de la plage (0 à gauche, 1 à droite). */
data class CamWaves(val on: Boolean = false, val from: Float = 0.10f, val to: Float = 0.82f) {
    fun save(): String = "${if (on) 1 else 0};$from;$to"

    fun moveFrom(x: Float) = copy(from = x.coerceIn(0f, to - MIN_WIDTH))
    fun moveTo(x: Float) = copy(to = x.coerceIn(from + MIN_WIDTH, 1f))

    companion object {
        const val MIN_WIDTH = 0.2f

        fun load(text: String?): CamWaves {
            val p = text.orEmpty().split(";")
            val from = p.getOrNull(1)?.toFloatOrNull()
            val to = p.getOrNull(2)?.toFloatOrNull()
            if (from == null || to == null || !(from >= 0f && to <= 1f && to - from >= MIN_WIDTH - 0.001f)) return CamWaves()
            return CamWaves(p[0] == "1", from, to)
        }

        /** Ce que répond `CamVagues.etat()` : phase, retard en secondes, endroit filmé. */
        fun label(phase: String, delaySeconds: Int): String = when (phase) {
            "rejoue" -> "Vagues · il y a $delaySeconds s"
            "cherche", "avance" -> "Cherche les vagues…"
            else -> "Direct"
        }

        val cams: Map<String, RotatingCam> = mapOf(
            "https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage" to RotatingCam(
                "cam_montalivet.jpg", "cam_montalivet_reperes.png",
                listOf(0, 60, 127, 192, 259, 321, 382, 451, 512, 577, 637, 697, 757, 826, 895, 955, 1020, 1083, 1093), 1573
            )
        )
    }
}
