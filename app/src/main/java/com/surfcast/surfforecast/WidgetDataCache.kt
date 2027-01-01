package com.surfcast.surfforecast

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.core.content.edit
import kotlinx.datetime.LocalDate

/**
 * Cache des widgets d'écran d'accueil : l'appli et [WidgetRefreshWorker] y écrivent le [WidgetModel] du spot favori
 * (fav_0) dès qu'ils ont des données fraîches. Les widgets se contentent de le relire, sans appel réseau.
 */
object WidgetDataCache {
    private const val PREFS = "surf_prefs"
    private const val KEY = "widget_model"

    fun push(context: Context, spotName: String, forecast: List<HourlyUiModel>, tides: Map<LocalDate, DailyTideInfo>) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val widgetSpot = prefs.getString("fav_0", "Montalivet") ?: "Montalivet"
        if (widgetSpot != spotName) return
        val model = widgetModel(SharedPreferencesStore(prefs), spotName, forecast, tides) ?: return
        prefs.edit { putString(KEY, model.encode()) }
        refreshAll(context)
    }

    fun read(context: Context): WidgetModel? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)?.let { WidgetModel.decode(it) }

    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, SurfOverlayWidgetProvider::class.java))
        if (ids.isNotEmpty()) SurfOverlayWidgetProvider.renderWidgets(context, manager, ids)
    }
}
