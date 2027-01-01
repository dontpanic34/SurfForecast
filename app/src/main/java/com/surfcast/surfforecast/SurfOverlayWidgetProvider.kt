package com.surfcast.surfforecast

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews

/**
 * Le widget d'écran d'accueil : sans fond, trois colonnes égales comme la bande de la vue Nouveau (vent, houle, marée), une
 * seule taille. Il ne fait aucun appel réseau : il redessine [WidgetDataCache], rempli par l'appli et par [WidgetRefreshWorker].
 * Le temps qui reste avant la marée se décompte tout seul.
 */
class SurfOverlayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        renderWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {

        fun renderWidgets(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
            val model = WidgetDataCache.read(context) ?: return
            val now = System.currentTimeMillis()
            val tides = model.nextTides(now)
            val next = tides.firstOrNull()
            val density = context.resources.displayMetrics.density
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (id in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_surf_live)
                fun text(view: Int, value: String?) {
                    views.setTextViewText(view, value.orEmpty())
                    views.setViewVisibility(view, if (value.isNullOrEmpty()) View.INVISIBLE else View.VISIBLE)
                }
                text(R.id.widget_updated, model.updated)

                text(R.id.widget_wind_title, tr("Vent").uppercase())
                views.setImageViewBitmap(R.id.widget_wind_arrow, arrow(model.windAngle, model.windColor, 18 * density))
                text(R.id.widget_wind_value, model.windValue)
                text(R.id.widget_wind_unit, model.windUnit)
                text(R.id.widget_wind_dir, model.windDir)
                text(R.id.widget_wind_trend, model.windTrend)

                text(R.id.widget_swell_title, tr("Houle").uppercase())
                text(R.id.widget_swell_value, model.swell)
                text(R.id.widget_swell_trend, model.swellTrend)
                text(R.id.widget_air, model.air)

                text(R.id.widget_tide_title, tr("Marée").uppercase())
                text(R.id.widget_tide_coef, next?.coef?.toString())
                text(R.id.widget_tide_time, next?.clock ?: "--:--")
                if (next != null) {
                    views.setViewVisibility(R.id.widget_tide_chevron, View.VISIBLE)
                    views.setImageViewBitmap(R.id.widget_tide_chevron, chevron(next.high, 0xFFFFD873.toInt(), 14 * density))
                    views.setViewVisibility(R.id.widget_tide_count, View.VISIBLE)
                    views.setChronometerCountDown(R.id.widget_tide_count, true)
                    views.setChronometer(R.id.widget_tide_count, SystemClock.elapsedRealtime() + (next.at - now), tr("dans {0}", "%s"), true)
                } else {
                    views.setViewVisibility(R.id.widget_tide_chevron, View.GONE)
                    views.setViewVisibility(R.id.widget_tide_count, View.INVISIBLE)
                }
                for ((i, ids) in listOf(R.id.widget_tide_chevron2 to R.id.widget_tide_time2, R.id.widget_tide_chevron3 to R.id.widget_tide_time3).withIndex()) {
                    val tide = tides.getOrNull(i + 1)
                    text(ids.second, tide?.clock)
                    views.setViewVisibility(ids.first, if (tide == null) View.GONE else View.VISIBLE)
                    if (tide != null) views.setImageViewBitmap(ids.first, chevron(tide.high, 0xE6DBE7EE.toInt(), 9 * density))
                }

                // Partout, un toucher ouvre l'appli.
                for (view in intArrayOf(R.id.widget_root, R.id.widget_col_wind, R.id.widget_col_swell, R.id.widget_col_tide))
                    views.setOnClickPendingIntent(view, open)
                appWidgetManager.updateAppWidget(id, views)
            }
        }

        /** La flèche du vent, tournée vers où il va, dans sa couleur, avec une ombre. */
        private fun arrow(angle: Float, color: Int, size: Float): Bitmap {
            val px = size.toInt().coerceAtLeast(12)
            val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val u = px / 26f
            canvas.rotate(angle - 90f, px / 2f, px / 2f)
            val c = px / 2f
            val path = Path().apply { moveTo(c - 9 * u, c - 8 * u); lineTo(c + 11 * u, c); lineTo(c - 9 * u, c + 8 * u); lineTo(c - 4 * u, c); close() }
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; setShadowLayer(2 * u, 0f, u, 0xCC000000.toInt()) })
            return bitmap
        }

        /** Le chevron d'une marée : vers le haut, la mer pleine ; vers le bas, la mer basse. */
        private fun chevron(high: Boolean, color: Int, width: Float): Bitmap {
            val w = width.toInt().coerceAtLeast(8)
            val h = (w * 0.78f).toInt()
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val u = w / 13f
            val (ends, tip) = if (high) 7.5f to 2.5f else 2.5f to 7.5f
            val path = Path().apply { moveTo(1.5f * u, ends * u); lineTo(6.5f * u, tip * u); lineTo(11.5f * u, ends * u) }
            Canvas(bitmap).drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; style = Paint.Style.STROKE; strokeWidth = 2.2f * u
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
                setShadowLayer(1.5f * u, 0f, u, 0xCC000000.toInt())
            })
            return bitmap
        }

        fun pinWidget(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, SurfOverlayWidgetProvider::class.java)
            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                appWidgetManager.requestPinAppWidget(provider, null, null)
            } else {
                // Certains lanceurs (Xiaomi, Oppo, Huawei...) refusent l'ajout automatique : on l'explique
                // au lieu de ne rien faire.
                android.widget.Toast.makeText(
                    context,
                    "Ton écran d'accueil ne permet pas l'ajout automatique. Appui long sur l'accueil > Widgets > Surf Log.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
