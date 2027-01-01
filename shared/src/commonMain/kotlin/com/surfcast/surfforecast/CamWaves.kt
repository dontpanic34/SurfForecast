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

        /** Vrai quand glisser sur l'image promène vraiment sur la plage : l'endroit filmé est reconnu et la vidéo suit. */
        fun canSlide(phase: String, position: String): Boolean = position.isNotEmpty() && phase in listOf("direct", "rejoue", "verifie", "main")

        /** Ce que répond `CamVagues.etat()` : phase, retard en secondes, endroit filmé. */
        fun label(phase: String, delaySeconds: Int): String = when (phase) {
            "rejoue", "main" -> "Vagues · il y a $delaySeconds s"
            "cherche", "avance" -> "Cherche les vagues…"
            else -> "Direct"
        }

        /**
         * Ce que montre une caméra Viewsurf, d'après sa page : `live|`, `video|2026-12-30T16:00:09+01:00` ou `pano|…` (heure locale du spot).
         * Beaucoup sont de courtes vidéos enregistrées, parfois vieilles de plusieurs jours : jamais « Direct » pour elles. Vide : on ne sait pas.
         */
        fun source(answer: String, today: String): String {
            val type = answer.substringBefore('|')
            val date = answer.substringAfter('|', "")
            if (type == "live") return tr("Direct")
            if ((type != "video" && type != "pano") || date.length < 16) return ""
            val hour = "${date.substring(11, 13).toIntOrNull() ?: return ""} h ${date.substring(14, 16)}"
            return if (date.substring(0, 10) == today) tr("Filmé à {0}", hour) else tr("Filmé le {0} à {1}", "${date.substring(8, 10)}/${date.substring(5, 7)}", hour)
        }

        /** Demande à la page Viewsurf le type et la date de la caméra choisie (`?i=` : son numéro, en base64). */
        const val SOURCE_JS =
            "(function(){try{var c=playerOptions.collection,i=new URLSearchParams(location.search).get('i'),n=i?atob(i).split(':')[0]:''," +
                "m=c.filter(function(o){return o.id===n})[0]||c.filter(function(o){return o['default']})[0]||c[0];" +
                "return m.type+'|'+((m.media&&m.media.date)||'')}catch(e){return ''}})()"

        val cams: Map<String, RotatingCam> = mapOf(
            "https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage" to RotatingCam(
                "cam_montalivet.jpg", "cam_montalivet_reperes.png",
                listOf(0, 60, 127, 192, 259, 321, 382, 451, 512, 577, 637, 697, 757, 826, 895, 955, 1020, 1083, 1093), 1573
            )
        )
    }
}
