package com.classflow.classflow.widget

import android.app.ActivityManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.util.TypedValue
import android.widget.RemoteViews
import com.classflow.classflow.MainActivity
import com.classflow.classflow.R
import java.io.File
import java.util.Calendar
import java.util.Locale

object ExtraWidgetPrefs {
    private const val PREFS = "classflow_extra_widgets"
    private const val OVERRIDE_PREFIX = "ov_"

    data class Config(
        val bgColor: Int = 0xFF202126.toInt(),
        val alphaPercent: Int = 88,
        val borderAlphaPercent: Int = 10,
        val cornerDp: Int = 24,
        val accentColor: Int = 0xFF3B82F6.toInt(),
        val textColor: Int = 0xFFFFFFFF.toInt(),
        val bgStyle: String = "none",
        val frostedGlass: Boolean = false,
        val customPhotoPath: String = "",
        val edgeLight: Boolean = false,
        val solidPanels: Boolean = false,
        val textScalePercent: Int = 100,
        val isCustomOverride: Boolean = false
    )

    fun load(context: Context): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Config(
            bgColor = p.getInt("bgColor", 0xFF202126.toInt()),
            alphaPercent = p.getInt("alphaPercent", 88).coerceIn(0, 100),
            borderAlphaPercent = p.getInt("borderAlphaPercent", 10).coerceIn(0, 100),
            cornerDp = p.getInt("cornerDp", 24).coerceIn(0, 36),
            accentColor = p.getInt("accentColor", 0xFF3B82F6.toInt()),
            textColor = p.getInt("textColor", 0xFFFFFFFF.toInt()),
            bgStyle = p.getString("bgStyle", "none") ?: "none",
            frostedGlass = p.getBoolean("frostedGlass", false),
            customPhotoPath = p.getString("customPhotoPath", "") ?: "",
            edgeLight = p.getBoolean("edgeLight", false),
            solidPanels = p.getBoolean("solidPanels", false),
            textScalePercent = p.getInt("textScalePercent", 100).coerceIn(75, 140),
            isCustomOverride = false
        )
    }

    /** Load per-widget custom style if enabled, otherwise inherit global style. */
    fun loadFor(context: Context, widgetKey: String): Config {
        val base = load(context)
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pre = OVERRIDE_PREFIX + widgetKey + "_"
        if (!p.getBoolean(pre + "enabled", false)) return base
        return base.copy(
            bgColor = p.getInt(pre + "bgColor", base.bgColor),
            alphaPercent = p.getInt(pre + "alphaPercent", base.alphaPercent).coerceIn(0, 100),
            borderAlphaPercent = p.getInt(pre + "borderAlphaPercent", base.borderAlphaPercent).coerceIn(0, 100),
            cornerDp = p.getInt(pre + "cornerDp", base.cornerDp).coerceIn(0, 36),
            accentColor = p.getInt(pre + "accentColor", base.accentColor),
            textColor = p.getInt(pre + "textColor", base.textColor),
            bgStyle = p.getString(pre + "bgStyle", base.bgStyle) ?: base.bgStyle,
            frostedGlass = p.getBoolean(pre + "frostedGlass", base.frostedGlass),
            customPhotoPath = p.getString(pre + "customPhotoPath", base.customPhotoPath) ?: base.customPhotoPath,
            edgeLight = p.getBoolean(pre + "edgeLight", base.edgeLight),
            solidPanels = p.getBoolean(pre + "solidPanels", base.solidPanels),
            textScalePercent = p.getInt(pre + "textScalePercent", base.textScalePercent).coerceIn(75, 140),
            isCustomOverride = true
        )
    }

    fun saveFor(
        context: Context,
        widgetKey: String,
        enabled: Boolean,
        alphaPercent: Int,
        borderAlphaPercent: Int,
        cornerDp: Int,
        accentColor: Int? = null,
        bgColor: Int? = null,
        textColor: Int? = null,
        bgStyle: String? = null,
        frostedGlass: Boolean? = null,
        customPhotoPath: String? = null,
        edgeLight: Boolean? = null,
        solidPanels: Boolean? = null,
        textScalePercent: Int? = null
    ) {
        val pre = OVERRIDE_PREFIX + widgetKey + "_"
        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(pre + "enabled", enabled)
            .putInt(pre + "alphaPercent", alphaPercent.coerceIn(0, 100))
            .putInt(pre + "borderAlphaPercent", borderAlphaPercent.coerceIn(0, 100))
            .putInt(pre + "cornerDp", cornerDp.coerceIn(0, 36))
        if (accentColor != null) ed.putInt(pre + "accentColor", accentColor)
        if (bgColor != null) ed.putInt(pre + "bgColor", bgColor)
        if (textColor != null) ed.putInt(pre + "textColor", textColor)
        if (bgStyle != null) ed.putString(pre + "bgStyle", bgStyle)
        if (frostedGlass != null) ed.putBoolean(pre + "frostedGlass", frostedGlass)
        if (customPhotoPath != null) ed.putString(pre + "customPhotoPath", customPhotoPath)
        if (edgeLight != null) ed.putBoolean(pre + "edgeLight", edgeLight)
        if (solidPanels != null) ed.putBoolean(pre + "solidPanels", solidPanels)
        if (textScalePercent != null) ed.putInt(pre + "textScalePercent", textScalePercent.coerceIn(75, 140))
        ed.apply()
    }

    fun clearFor(context: Context, widgetKey: String) {
        val pre = OVERRIDE_PREFIX + widgetKey + "_"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(pre + "enabled", false)
            .apply()
    }

    fun save(
        context: Context,
        bgColor: Int,
        alphaPercent: Int,
        cornerDp: Int,
        accentColor: Int,
        textColor: Int,
        bgStyle: String = "none",
        borderAlphaPercent: Int = 10,
        frostedGlass: Boolean = false,
        customPhotoPath: String = "",
        edgeLight: Boolean = false,
        solidPanels: Boolean = false,
        textScalePercent: Int = 100
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("bgColor", bgColor)
            .putInt("alphaPercent", alphaPercent.coerceIn(0, 100))
            .putInt("borderAlphaPercent", borderAlphaPercent.coerceIn(0, 100))
            .putInt("cornerDp", cornerDp.coerceIn(0, 36))
            .putInt("accentColor", accentColor)
            .putInt("textColor", textColor)
            .putString("bgStyle", bgStyle)
            .putBoolean("frostedGlass", frostedGlass)
            .putString("customPhotoPath", customPhotoPath)
            .putBoolean("edgeLight", edgeLight)
            .putBoolean("solidPanels", solidPanels)
            .putInt("textScalePercent", textScalePercent.coerceIn(75, 140))
            .apply()
    }

    fun applyBg(context: Context, rv: RemoteViews, cfg: Config, widthDp: Float, heightDp: Float) {
        val alphaBg = Color.argb(
            ((cfg.alphaPercent.coerceIn(0, 100) * 255) / 100),
            Color.red(cfg.bgColor),
            Color.green(cfg.bgColor),
            Color.blue(cfg.bgColor)
        )
        val borderAlpha = ((cfg.borderAlphaPercent.coerceIn(0, 100) * 255) / 100)
        val borderCol = Color.argb(borderAlpha, 255, 255, 255)
        val bmp = WidgetStyleGallery.render(
            context = context,
            bgStyle = cfg.bgStyle,
            widthDp = widthDp,
            heightDp = heightDp,
            cornerDp = cfg.cornerDp,
            fallbackBgColor = alphaBg,
            borderColor = borderCol,
            alphaPercent = cfg.alphaPercent,
            frosted = cfg.frostedGlass,
            customPhotoPath = cfg.customPhotoPath,
            edgeLight = cfg.edgeLight,
            accentColor = cfg.accentColor,
            solidPanels = cfg.solidPanels
        )
        rv.setImageViewBitmap(R.id.w_bg, bmp)
    }
}

private object DeviceStatsReader {
    data class Stats(
        val batteryPct: Int,
        val batteryTempC: Double?,
        val cpuTempC: Double?,
        val ramUsedMb: Int,
        val ramTotalMb: Int
    )

    fun read(context: Context): Stats {
        val bm = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tenths = bm?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val batTemp = if (tenths > 0) tenths / 10.0 else null

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalMb = (mi.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1)
        val availMb = (mi.availMem / (1024L * 1024L)).toInt().coerceAtLeast(0)
        val usedMb = (totalMb - availMb).coerceAtLeast(0)

        var cpuTemp: Double? = null
        try {
            val dir = File("/sys/class/thermal")
            if (dir.exists() && dir.canRead()) {
                val zones = dir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: emptyArray()
                var best: Double? = null
                for (z in zones) {
                    val tf = File(z, "temp")
                    if (tf.exists() && tf.canRead()) {
                        val raw = tf.readText().trim().toDoubleOrNull() ?: continue
                        val c = if (raw > 1000) raw / 1000.0 else if (raw > 150) raw / 10.0 else raw
                        if (c in 15.0..115.0) {
                            if (best == null || c > best) best = c
                        }
                    }
                }
                cpuTemp = best
            }
        } catch (_: Exception) {}

        return Stats(pct, batTemp, cpuTemp, usedMb, totalMb)
    }

    fun openAppPending(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class WidgetTemp2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val s = DeviceStatsReader.read(context)
            val cfg = ExtraWidgetPrefs.loadFor(context, "temp")
            val batStr = if (s.batteryTempC != null) String.format(Locale.US, "%.0f°C", s.batteryTempC) else "Н/Д"
            val cpuStr = if (s.cpuTempC != null) String.format(Locale.US, "%.0f°C", s.cpuTempC) else "Н/Д"
            val barVal = (s.cpuTempC ?: s.batteryTempC ?: 30.0).toInt().coerceIn(0, 60)
            val pi = DeviceStatsReader.openAppPending(context)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_temp_2x2)
                val sc = (cfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
                rv.setTextViewText(R.id.wt_bat_temp, batStr)
                rv.setTextColor(R.id.wt_bat_temp, cfg.textColor)
                rv.setTextViewTextSize(R.id.wt_bat_temp, TypedValue.COMPLEX_UNIT_SP, 22f * sc)
                rv.setTextViewText(R.id.wt_cpu_temp, cpuStr)
                rv.setTextColor(R.id.wt_cpu_temp, cfg.accentColor)
                rv.setTextViewTextSize(R.id.wt_cpu_temp, TypedValue.COMPLEX_UNIT_SP, 22f * sc)
                rv.setProgressBar(R.id.wt_bar, 60, barVal, false)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wt_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

class WidgetSystem4x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val s = DeviceStatsReader.read(context)
            val cfg = ExtraWidgetPrefs.loadFor(context, "system")
            val batTempStr = if (s.batteryTempC != null) String.format(Locale.US, "%.0f°C", s.batteryTempC) else "Н/Д"
            val cpuStr = if (s.cpuTempC != null) String.format(Locale.US, "%.0f°C", s.cpuTempC) else "Н/Д"
            val cpuBar = (s.cpuTempC ?: s.batteryTempC ?: 35.0).toInt().coerceIn(0, 100)
            val ramPct = ((s.ramUsedMb * 100) / s.ramTotalMb).coerceIn(0, 100)
            val ramStr = String.format(Locale.US, "%.1f / %.0f ГБ", s.ramUsedMb / 1024.0, s.ramTotalMb / 1024.0)
            val pi = DeviceStatsReader.openAppPending(context)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_system_4x2)
                val sc = (cfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
                rv.setTextViewText(R.id.ws_bat_val, "${s.batteryPct}% · $batTempStr")
                rv.setTextColor(R.id.ws_bat_val, cfg.textColor)
                rv.setTextViewTextSize(R.id.ws_bat_val, TypedValue.COMPLEX_UNIT_SP, 12f * sc)
                rv.setProgressBar(R.id.ws_bat_bar, 100, s.batteryPct.coerceIn(0, 100), false)
                rv.setTextViewText(R.id.ws_cpu_val, cpuStr)
                rv.setTextColor(R.id.ws_cpu_val, cfg.accentColor)
                rv.setTextViewTextSize(R.id.ws_cpu_val, TypedValue.COMPLEX_UNIT_SP, 12f * sc)
                rv.setProgressBar(R.id.ws_cpu_bar, 100, cpuBar, false)
                rv.setTextViewText(R.id.ws_ram_val, ramStr)
                rv.setTextColor(R.id.ws_ram_val, cfg.textColor)
                rv.setTextViewTextSize(R.id.ws_ram_val, TypedValue.COMPLEX_UNIT_SP, 12f * sc)
                rv.setProgressBar(R.id.ws_ram_bar, 100, ramPct, false)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 320f, 160f)
                rv.setOnClickPendingIntent(R.id.ws_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

class WidgetClock2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "clock")
            val pi = DeviceStatsReader.openAppPending(context)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_clock_2x2)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wc_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

class WidgetCalendar2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        private val months = arrayOf(
            "ЯНВАРЬ", "ФЕВРАЛЬ", "МАРТ", "АПРЕЛЬ", "МАЙ", "ИЮНЬ",
            "ИЮЛЬ", "АВГУСТ", "СЕНТЯБРЬ", "ОКТЯБРЬ", "НОЯБРЬ", "ДЕКАБРЬ"
        )
        private val weekdays = arrayOf(
            "Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"
        )

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "calendar")
            val cal = Calendar.getInstance()
            val m = months[cal.get(Calendar.MONTH).coerceIn(0, 11)]
            val d = cal.get(Calendar.DAY_OF_MONTH).toString()
            val wd = weekdays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
            val pi = DeviceStatsReader.openAppPending(context)
            val softText = Color.argb(190, Color.red(cfg.textColor), Color.green(cfg.textColor), Color.blue(cfg.textColor))
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_calendar_2x2)
                rv.setTextViewText(R.id.wcal_month, m)
                rv.setTextColor(R.id.wcal_month, cfg.accentColor)
                rv.setTextViewText(R.id.wcal_day, d)
                rv.setTextColor(R.id.wcal_day, cfg.textColor)
                rv.setTextViewText(R.id.wcal_weekday, wd)
                rv.setTextColor(R.id.wcal_weekday, softText)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wcal_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

class WidgetMascot2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "mascot")
            val pi = DeviceStatsReader.openAppPending(context)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_mascot_2x2)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wm_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

object ExtraWidgetsUpdater {
    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val tempIds = mgr.getAppWidgetIds(ComponentName(context, WidgetTemp2x2::class.java))
        if (tempIds.isNotEmpty()) WidgetTemp2x2.update(context, mgr, tempIds)
        val sysIds = mgr.getAppWidgetIds(ComponentName(context, WidgetSystem4x2::class.java))
        if (sysIds.isNotEmpty()) WidgetSystem4x2.update(context, mgr, sysIds)
        val clkIds = mgr.getAppWidgetIds(ComponentName(context, WidgetClock2x2::class.java))
        if (clkIds.isNotEmpty()) WidgetClock2x2.update(context, mgr, clkIds)
        val calIds = mgr.getAppWidgetIds(ComponentName(context, WidgetCalendar2x2::class.java))
        if (calIds.isNotEmpty()) WidgetCalendar2x2.update(context, mgr, calIds)
        val mascotIds = mgr.getAppWidgetIds(ComponentName(context, WidgetMascot2x2::class.java))
        if (mascotIds.isNotEmpty()) WidgetMascot2x2.update(context, mgr, mascotIds)
        WidgetSpeedtest4x2.updateAll(context)
        StackWidgetEngine.updateAll(context)
    }
}
