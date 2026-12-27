package com.classflow.classflow.widget

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.view.View
import android.widget.RemoteViews
import com.classflow.classflow.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Target view IDs for a single ViewFlipper card slot inside a Stack Widget.
 */
data class StackSlotIds(
    val badgeId: Int,
    val titleId: Int,
    val valueId: Int,
    val subId: Int
)

/**
 * Metadata describing a single pluggable card inside the cat_widgets Stack Widget.
 * Adding a new module in the future only requires implementing [StackCardRenderer]
 * and registering it in [StackCardRegistry].
 */
data class StackCardMeta(
    val id: String,
    val title: String,
    val subtitle: String,
    val supportedSizes: Set<String> = setOf("4x2", "4x1", "2x2")
)

/**
 * Rendering contract for a stack card.
 * Keeps each card decoupled from [StackWidgetProvider] so new cards can be added
 * without rewriting the stack container, navigation, or persistence logic.
 */
interface StackCardRenderer {
    val meta: StackCardMeta
    fun render(
        context: Context,
        rv: RemoteViews,
        sizeKey: String,
        cfg: ExtraWidgetPrefs.Config,
        slot: StackSlotIds
    )
}

/**
 * Central registry of built-in and future stack card modules keyed by [StackCardMeta.id].
 */
object StackCardRegistry {
    private val renderers = LinkedHashMap<String, StackCardRenderer>()

    init {
        register(ClockCardRenderer)
        register(SpeedtestCardRenderer)
        register(BatteryCardRenderer)
        register(TempCardRenderer)
        register(SystemCardRenderer)
        register(SchoolCardRenderer)
        register(CalendarCardRenderer)
        register(ProgressCardRenderer)
        register(MusicCardRenderer)
    }

    /** Register or replace a card module by its unique [StackCardMeta.id]. */
    fun register(renderer: StackCardRenderer) {
        renderers[renderer.meta.id] = renderer
    }

    fun get(id: String): StackCardRenderer? = renderers[id]

    fun allMeta(): List<StackCardMeta> = renderers.values.map { it.meta }

    fun defaultOrder(): List<String> = listOf("clock", "speedtest", "battery", "temp", "school")

    fun resolveOrder(requested: List<String>, sizeKey: String): List<String> {
        val valid = requested.filter { id ->
            val r = renderers[id] ?: return@filter false
            sizeKey in r.meta.supportedSizes
        }
        return if (valid.isNotEmpty()) valid else listOf("clock")
    }
}

private fun bindCard(
    rv: RemoteViews,
    slot: StackSlotIds,
    badge: String,
    title: String,
    value: String,
    sub: String,
    cfg: ExtraWidgetPrefs.Config
) {
    rv.setTextViewText(slot.badgeId, badge)
    rv.setTextViewText(slot.titleId, title)
    rv.setTextViewText(slot.valueId, value)
    rv.setTextViewText(slot.subId, sub)
    rv.setViewVisibility(slot.subId, if (sub.isBlank()) View.GONE else View.VISIBLE)
    rv.setTextColor(slot.badgeId, cfg.accentColor)
    rv.setTextColor(slot.titleId, (cfg.textColor and 0x00FFFFFF) or (0xCC shl 24))
    rv.setTextColor(slot.valueId, cfg.textColor)
    rv.setTextColor(slot.subId, (cfg.textColor and 0x00FFFFFF) or (0xB3 shl 24))
}

private object ClockCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("clock", "Часы", "Время и дата")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val now = Date()
        val time = SimpleDateFormat("HH:mm", Locale.US).format(now)
        val date = SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("ru")).format(now)
            .replaceFirstChar { it.uppercase() }
        bindCard(rv, slot, "ЧАСЫ", date, time, "cat_widgets", cfg)
    }
}

private object CalendarCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("calendar", "Календарь", "Сегодняшняя дата")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_MONTH).toString()
        val month = SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag("ru")).format(cal.time)
            .replaceFirstChar { it.uppercase() }
        val dow = SimpleDateFormat("EEEE", Locale.forLanguageTag("ru")).format(cal.time)
            .replaceFirstChar { it.uppercase() }
        bindCard(rv, slot, "КАЛЕНДАРЬ", month, day, dow, cfg)
    }
}

private object SpeedtestCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("speedtest", "Speedtest", "DL / UL / Ping")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val st = SpeedtestPrefs.load(context)
        val dl = if (st.downloadMbps >= 0) String.format(Locale.US, "%.1f", st.downloadMbps) else "—"
        val ul = if (st.uploadMbps >= 0) String.format(Locale.US, "%.1f", st.uploadMbps) else "—"
        val ping = if (st.pingMs > 0) "${st.pingMs} мс" else "— мс"
        val sub = when {
            st.running -> "Тестирование..."
            st.lastTime.isNotBlank() -> "Ping $ping · ${st.lastTime}"
            else -> "Ping $ping"
        }
        bindCard(rv, slot, "SPEEDTEST", "↓ Скачать / ↑ Загрузить", "$dl / $ul Mbps", sub, cfg)
    }
}

private object BatteryCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("battery", "Батарея", "Телефон и Bluetooth")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val bm = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val charging = (bm?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val bt = WidgetBatteryRings4x1.readBestEffortBtBattery(context)
        val btText = if (bt != null) "Bluetooth: $bt%" else if (WidgetBatteryRings4x1.hasBtPermission(context)) "Bluetooth: —" else "Нет разрешения BT"
        bindCard(rv, slot, "БАТАРЕЯ", if (charging) "Зарядка ⚡" else "Телефон", "$pct%", btText, cfg)
    }
}

private object TempCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("temp", "Температура", "Батарея и CPU")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val bm = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tenths = bm?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val batC = if (tenths > 0) String.format(Locale.US, "%.0f°C", tenths / 10.0) else "—"
        val cpuC = readBestCpuTemp()
        val cpuStr = if (cpuC != null) String.format(Locale.US, "CPU %.0f°C", cpuC) else "CPU —"
        bindCard(rv, slot, "ТЕМПЕРАТУРА", "Батарея / Процессор", batC, cpuStr, cfg)
    }

    private fun readBestCpuTemp(): Double? {
        return try {
            val dir = File("/sys/class/thermal")
            if (!dir.exists() || !dir.canRead()) return null
            var best: Double? = null
            for (z in dir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: emptyArray()) {
                val tf = File(z, "temp")
                if (tf.exists() && tf.canRead()) {
                    val raw = tf.readText().trim().toDoubleOrNull() ?: continue
                    val c = if (raw > 1000) raw / 1000.0 else if (raw > 150) raw / 10.0 else raw
                    if (c in 15.0..115.0 && (best == null || c > best)) best = c
                }
            }
            best
        } catch (_: Throwable) {
            null
        }
    }
}

private object SystemCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("system", "Система", "ОЗУ и батарея")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalMb = (mi.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1)
        val usedMb = ((mi.totalMem - mi.availMem) / (1024L * 1024L)).toInt().coerceAtLeast(0)
        val pct = ((usedMb * 100f) / totalMb).toInt().coerceIn(0, 100)
        val usedGb = String.format(Locale.US, "%.1f", usedMb / 1024.0)
        val totalGb = String.format(Locale.US, "%.1f", totalMb / 1024.0)
        bindCard(rv, slot, "СИСТЕМА", "ОЗУ занято", "$pct%", "$usedGb / $totalGb ГБ", cfg)
    }
}

private object SchoolCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("school", "Школа", "Текущий или следующий урок")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val look = WidgetEngine.loadLook(context)
        val state = WidgetEngine.computeState(context, look.language)
        val (title, value, sub) = when (state.phase) {
            WidgetPhase.LESSON -> Triple("Идёт урок", state.current?.subject ?: "Урок", "До конца ${((state.secondsLeft + 59) / 60).coerceAtLeast(1)} мин")
            WidgetPhase.BEFORE -> Triple("Скоро урок", state.next?.subject ?: "Урок", state.next?.startTime ?: "")
            WidgetPhase.BREAK -> Triple("Перемена", state.next?.subject ?: "Далее", "Через ${((state.secondsLeft + 59) / 60).coerceAtLeast(1)} мин")
            WidgetPhase.DONE -> Triple("Завершено", "Уроки всё", state.next?.let { "Далее: ${it.subject}" } ?: "")
            WidgetPhase.NO_LESSONS -> Triple("Свободно", "Уроков нет", state.next?.let { "Далее: ${it.subject}" } ?: "")
        }
        bindCard(rv, slot, "ШКОЛА", title, value, sub, cfg)
    }
}

private object ProgressCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("progress", "Прогресс", "День и год в %")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val cal = Calendar.getInstance()
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val daysInYear = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
        val yearPct = ((dayOfYear * 100) / daysInYear).coerceIn(0, 100)
        val dayMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val dayPct = ((dayMins * 100) / 1440).coerceIn(0, 100)
        val daysLeft = (daysInYear - dayOfYear).coerceAtLeast(0)
        bindCard(rv, slot, "ПРОГРЕСС", "Год / День", "$yearPct% · $dayPct%", "Осталось $daysLeft дн.", cfg)
    }
}

private object MusicCardRenderer : StackCardRenderer {
    override val meta = StackCardMeta("music", "Музыка", "Текущий трек")
    override fun render(context: Context, rv: RemoteViews, sizeKey: String, cfg: ExtraWidgetPrefs.Config, slot: StackSlotIds) {
        val sp = context.getSharedPreferences("classflow_music_widget", Context.MODE_PRIVATE)
        val title = sp.getString("lastTitle", null) ?: "Яндекс Музыка"
        val artist = sp.getString("lastArtist", null) ?: "Открой плеер"
        bindCard(rv, slot, "МУЗЫКА", "Сейчас играет", title, artist, cfg)
    }
}
