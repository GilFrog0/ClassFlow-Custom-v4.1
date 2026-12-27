package com.classflow.classflow.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.util.TypedValue
import android.widget.RemoteViews
import com.classflow.classflow.R
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.abs

object SpeedtestPrefs {
    private const val PREFS = "cat_widgets_speedtest"
    const val ACTION_RUN = "com.classflow.classflow.SPEEDTEST_RUN"
    const val ACTION_AUTO_TICK = "com.classflow.classflow.SPEEDTEST_AUTO_TICK"

    data class State(
        val downloadMbps: Double = -1.0,
        val uploadMbps: Double = -1.0,
        val pingMs: Int = -1,
        val dlPingMs: Int = -1,
        val ulPingMs: Int = -1,
        val jitterMs: Int = -1,
        val lastTime: String = "",
        val running: Boolean = false,
        val runningStartedAt: Long = 0L,
        val error: String = "",
        val intervalMinutes: Int = 0 // 0 = manual only, else 5 / 15 / 30 / 60
    )

    fun load(context: Context): State {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return State(
            downloadMbps = Double.fromBits(p.getLong("dlBits", (-1.0).toRawBits())),
            uploadMbps = Double.fromBits(p.getLong("ulBits", (-1.0).toRawBits())),
            pingMs = p.getInt("pingMs", -1),
            dlPingMs = p.getInt("dlPingMs", -1),
            ulPingMs = p.getInt("ulPingMs", -1),
            jitterMs = p.getInt("jitterMs", -1),
            lastTime = p.getString("lastTime", "") ?: "",
            running = p.getBoolean("running", false),
            runningStartedAt = p.getLong("runningStartedAt", 0L),
            error = p.getString("error", "") ?: "",
            intervalMinutes = p.getInt("intervalMinutes", 0).coerceIn(0, 240)
        )
    }

    fun saveInterval(context: Context, minutes: Int) {
        val clean = if (minutes <= 0) 0 else minutes.coerceIn(5, 240)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("intervalMinutes", clean)
            .apply()
        schedule(context, clean)
    }

    fun setRunning(context: Context, running: Boolean, error: String = "") {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("running", running)
            .putLong("runningStartedAt", if (running) System.currentTimeMillis() else 0L)
            .putString("error", error)
            .apply()
    }

    /** Returns true if a test is actively running and has not timed out (25s stale guard). */
    fun isActivelyRunning(context: Context): Boolean {
        val s = load(context)
        if (!s.running) return false
        val age = System.currentTimeMillis() - s.runningStartedAt
        if (s.runningStartedAt <= 0L || age > 25_000L) {
            setRunning(context, false, "")
            return false
        }
        return true
    }

    fun hasAnyInstance(context: Context): Boolean {
        return try {
            val mgr = AppWidgetManager.getInstance(context)
            mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest4x2::class.java)).isNotEmpty() ||
                mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest2x2::class.java)).isNotEmpty() ||
                mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest4x1::class.java)).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    fun saveResult(
        context: Context,
        dlMbps: Double,
        ulMbps: Double,
        pingMs: Int,
        dlPingMs: Int,
        ulPingMs: Int,
        jitterMs: Int
    ) {
        val now = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong("dlBits", dlMbps.toRawBits())
            .putLong("ulBits", ulMbps.toRawBits())
            .putInt("pingMs", pingMs)
            .putInt("dlPingMs", dlPingMs)
            .putInt("ulPingMs", ulPingMs)
            .putInt("jitterMs", jitterMs)
            .putString("lastTime", now)
            .putBoolean("running", false)
            .putLong("runningStartedAt", 0L)
            .putString("error", "")
            .apply()
    }

    fun schedule(context: Context, intervalMinutes: Int) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WidgetSpeedtest4x2::class.java).apply {
                setPackage(context.packageName)
                action = ACTION_AUTO_TICK
            }
            val pi = PendingIntent.getBroadcast(
                context,
                8812,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
            if (intervalMinutes >= 5) {
                val intervalMs = intervalMinutes * 60_000L
                val triggerAt = SystemClock.elapsedRealtime() + intervalMs
                // Non-wakeup alarm so we respect battery & HyperOS 4 / One UI 7 doze rules
                am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, triggerAt, intervalMs, pi)
            }
        } catch (_: Exception) {}
    }

    fun hasNetwork(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }
}

class WidgetSpeedtest4x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
        val st = SpeedtestPrefs.load(context)
        if (st.intervalMinutes >= 5) {
            SpeedtestPrefs.schedule(context, st.intervalMinutes)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        if (!SpeedtestPrefs.hasAnyInstance(context)) SpeedtestPrefs.schedule(context, 0)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action ?: return
        if (act == SpeedtestPrefs.ACTION_RUN || act == SpeedtestPrefs.ACTION_AUTO_TICK) {
            val appCtx = context.applicationContext
            if (SpeedtestPrefs.isActivelyRunning(appCtx)) return
            val pending = try { goAsync() } catch (_: Throwable) { null }
            runTestAsync(appCtx) {
                try {
                    pending?.finish()
                } catch (_: Exception) {}
            }
        }
    }

    companion object {
        private const val DL_BYTES = 3_000_000 // ~3 MB fast check fitting safely inside goAsync budget
        private const val UL_BYTES = 1_000_000 // ~1 MB fast check fitting safely inside goAsync budget
        private const val TOTAL_BUDGET_MS = 6_500L
        private val runningGuard = AtomicBoolean(false)

        private fun remainingTimeout(deadline: Long, capMs: Int): Int {
            val left = (deadline - SystemClock.elapsedRealtime()).toInt()
            return left.coerceIn(250, capMs)
        }

        private fun measurePingOnce(deadline: Long): Int {
            if (SystemClock.elapsedRealtime() >= deadline - 500L) return -1
            var conn: HttpURLConnection? = null
            return try {
                val timeout = remainingTimeout(deadline, 1200)
                val t0 = SystemClock.elapsedRealtime()
                conn = (URL("https://speed.cloudflare.com/__down?bytes=0").openConnection() as HttpURLConnection).apply {
                    connectTimeout = timeout
                    readTimeout = timeout
                    useCaches = false
                    requestMethod = "GET"
                }
                conn.responseCode
                val dt = (SystemClock.elapsedRealtime() - t0).toInt()
                dt.coerceIn(1, 9999)
            } catch (_: Exception) {
                -1
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }

        private fun measureDownload(deadline: Long): Double {
            if (SystemClock.elapsedRealtime() >= deadline - 500L) return -1.0
            var conn: HttpURLConnection? = null
            return try {
                val phaseDeadline = minOf(deadline, SystemClock.elapsedRealtime() + 2_800L)
                val timeout = remainingTimeout(phaseDeadline, 2500)
                conn = (URL("https://speed.cloudflare.com/__down?bytes=$DL_BYTES").openConnection() as HttpURLConnection).apply {
                    connectTimeout = minOf(timeout, 1800)
                    readTimeout = timeout
                    useCaches = false
                    requestMethod = "GET"
                }
                val buf = ByteArray(16 * 1024)
                var total = 0L
                val t0 = SystemClock.elapsedRealtime()
                conn.inputStream.use { input ->
                    while (SystemClock.elapsedRealtime() < phaseDeadline) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        total += n
                    }
                }
                if (total <= 0L) return -1.0
                val sec = ((SystemClock.elapsedRealtime() - t0) / 1000.0).coerceAtLeast(0.05)
                (total * 8.0) / 1_000_000.0 / sec
            } catch (_: Exception) {
                -1.0
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }

        private fun measureUpload(deadline: Long): Double {
            if (SystemClock.elapsedRealtime() >= deadline - 500L) return -1.0
            var conn: HttpURLConnection? = null
            return try {
                val phaseDeadline = minOf(deadline, SystemClock.elapsedRealtime() + 2_600L)
                val timeout = remainingTimeout(phaseDeadline, 2400)
                val payload = ByteArray(UL_BYTES) { 0x42 }
                conn = (URL("https://speed.cloudflare.com/__up").openConnection() as HttpURLConnection).apply {
                    connectTimeout = minOf(timeout, 1800)
                    readTimeout = timeout
                    useCaches = false
                    doOutput = true
                    requestMethod = "POST"
                    setChunkedStreamingMode(32 * 1024)
                    setRequestProperty("Content-Type", "application/octet-stream")
                }
                var sent = 0
                val t0 = SystemClock.elapsedRealtime()
                conn.outputStream.use { out ->
                    var offset = 0
                    while (offset < payload.size && SystemClock.elapsedRealtime() < phaseDeadline) {
                        val len = minOf(32 * 1024, payload.size - offset)
                        out.write(payload, offset, len)
                        offset += len
                        sent = offset
                    }
                    out.flush()
                }
                if (sent <= 0) return -1.0
                if (SystemClock.elapsedRealtime() < deadline - 250L) { try { conn.responseCode } catch (_: Exception) {} }
                val sec = ((SystemClock.elapsedRealtime() - t0) / 1000.0).coerceAtLeast(0.05)
                (sent * 8.0) / 1_000_000.0 / sec
            } catch (_: Exception) {
                -1.0
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }

        fun runTestAsync(context: Context, onDone: (() -> Unit)? = null) {
            if (!runningGuard.compareAndSet(false, true)) {
                onDone?.invoke()
                return
            }
            if (SpeedtestPrefs.isActivelyRunning(context)) {
                runningGuard.set(false)
                onDone?.invoke()
                return
            }
            if (!SpeedtestPrefs.hasNetwork(context)) {
                runningGuard.set(false)
                SpeedtestPrefs.setRunning(context, false, "Нет сети")
                updateAll(context)
                onDone?.invoke()
                return
            }
            SpeedtestPrefs.setRunning(context, true, "")
            updateAll(context)
            val deadline = SystemClock.elapsedRealtime() + TOTAL_BUDGET_MS
            try {
                thread(name = "cat_widgets_speedtest") {
                try {
                    val pings = mutableListOf<Int>()
                    repeat(2) {
                        val p = measurePingOnce(deadline)
                        if (p > 0) pings.add(p)
                    }
                    val avgPing = if (pings.isNotEmpty()) pings.average().toInt() else -1
                    var jitter = -1
                    if (pings.size >= 2) {
                        var sum = 0
                        for (i in 1 until pings.size) {
                            sum += abs(pings[i] - pings[i - 1])
                        }
                        jitter = sum / (pings.size - 1)
                    }

                    val dl = measureDownload(deadline)
                    val dlPing = measurePingOnce(deadline)
                    val ul = measureUpload(deadline)
                    val ulPing = measurePingOnce(deadline)

                    if (dl < 0 && ul < 0) {
                        SpeedtestPrefs.setRunning(context, false, "Ошибка")
                    } else {
                        SpeedtestPrefs.saveResult(
                            context = context,
                            dlMbps = dl.coerceAtLeast(0.0),
                            ulMbps = ul.coerceAtLeast(0.0),
                            pingMs = avgPing,
                            dlPingMs = dlPing,
                            ulPingMs = ulPing,
                            jitterMs = jitter
                        )
                    }
                } catch (_: Exception) {
                    SpeedtestPrefs.setRunning(context, false, "Ошибка")
                } finally {
                    runningGuard.set(false)
                    updateAll(context)
                    onDone?.invoke()
                }
                }
            } catch (_: Throwable) {
                runningGuard.set(false)
                SpeedtestPrefs.setRunning(context, false, "Ошибка")
                onDone?.invoke()
            }
        }

        fun updateAll(context: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(context)
                val ids4x2 = mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest4x2::class.java))
                if (ids4x2.isNotEmpty()) update(context, mgr, ids4x2)
                val ids2x2 = mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest2x2::class.java))
                if (ids2x2.isNotEmpty()) WidgetSpeedtest2x2.update(context, mgr, ids2x2)
                val ids4x1 = mgr.getAppWidgetIds(ComponentName(context, WidgetSpeedtest4x1::class.java))
                if (ids4x1.isNotEmpty()) WidgetSpeedtest4x1.update(context, mgr, ids4x1)
            } catch (_: Exception) {}
        }

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val st = SpeedtestPrefs.load(context)
            val cfg = ExtraWidgetPrefs.loadFor(context, "speedtest")
            val sc = (cfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)

            val statusText = when {
                st.running -> "Тест..."
                st.error.isNotBlank() -> st.error
                st.lastTime.isNotBlank() -> if (st.intervalMinutes >= 5) "${st.lastTime} · ${st.intervalMinutes}м" else st.lastTime
                else -> "Тап — тест"
            }

            val dlStr = if (st.downloadMbps >= 0) String.format(Locale.US, "%.2f", st.downloadMbps) else "—"
            val ulStr = if (st.uploadMbps >= 0) String.format(Locale.US, "%.2f", st.uploadMbps) else "—"
            val pingParts = buildString {
                append("Ping: ")
                append(if (st.pingMs > 0) "${st.pingMs}" else "—")
                if (st.dlPingMs > 0 && st.ulPingMs > 0) {
                    append(" / ${st.dlPingMs} / ${st.ulPingMs}")
                }
                append(" мс")
            }
            val jitterStr = "Jitter: " + (if (st.jitterMs >= 0) "${st.jitterMs} мс" else "— мс")

            val tapIntent = Intent(context, WidgetSpeedtest4x2::class.java).apply {
                setPackage(context.packageName)
                action = SpeedtestPrefs.ACTION_RUN
            }
            val tapPi = PendingIntent.getBroadcast(
                context,
                8811,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val softText = (cfg.textColor and 0x00FFFFFF) or (0xCC shl 24)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_speedtest_4x2)
                rv.setTextViewText(R.id.wst_status, statusText)
                rv.setTextViewText(R.id.wst_dl_val, dlStr)
                rv.setTextViewText(R.id.wst_ul_val, ulStr)
                rv.setTextViewText(R.id.wst_ping, pingParts)
                rv.setTextViewText(R.id.wst_jitter, jitterStr)

                rv.setTextColor(R.id.wst_title, cfg.accentColor)
                rv.setTextColor(R.id.wst_status, softText)
                rv.setTextColor(R.id.wst_dl_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ul_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ping, cfg.textColor)
                rv.setTextColor(R.id.wst_jitter, softText)

                rv.setTextViewTextSize(R.id.wst_title, TypedValue.COMPLEX_UNIT_SP, 11f * sc)
                rv.setTextViewTextSize(R.id.wst_status, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_dl_label, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_dl_val, TypedValue.COMPLEX_UNIT_SP, 22f * sc)
                rv.setTextViewTextSize(R.id.wst_dl_unit, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_ul_label, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_ul_val, TypedValue.COMPLEX_UNIT_SP, 22f * sc)
                rv.setTextViewTextSize(R.id.wst_ul_unit, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_ping, TypedValue.COMPLEX_UNIT_SP, 11f * sc)
                rv.setTextViewTextSize(R.id.wst_jitter, TypedValue.COMPLEX_UNIT_SP, 11f * sc)

                ExtraWidgetPrefs.applyBg(context, rv, cfg, 320f, 160f)
                rv.setOnClickPendingIntent(R.id.wst_root, tapPi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}


/** Compact 2x2 Speedtest widget sharing SpeedtestPrefs and Cloudflare test runner. */
class WidgetSpeedtest2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
        val st = SpeedtestPrefs.load(context)
        if (st.intervalMinutes >= 5) SpeedtestPrefs.schedule(context, st.intervalMinutes)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        if (!SpeedtestPrefs.hasAnyInstance(context)) SpeedtestPrefs.schedule(context, 0)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action ?: return
        if (act == SpeedtestPrefs.ACTION_RUN || act == SpeedtestPrefs.ACTION_AUTO_TICK) {
            val appCtx = context.applicationContext
            if (SpeedtestPrefs.isActivelyRunning(appCtx)) return
            val pending = try { goAsync() } catch (_: Throwable) { null }
            WidgetSpeedtest4x2.runTestAsync(appCtx) {
                try { pending?.finish() } catch (_: Exception) {}
            }
        }
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val st = SpeedtestPrefs.load(context)
            val cfg = ExtraWidgetPrefs.loadFor(context, "speedtest")
            val sc = (cfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
            val statusText = when {
                st.running -> "..."
                st.error.isNotBlank() -> st.error
                st.lastTime.isNotBlank() -> st.lastTime
                else -> "Тап"
            }
            val dlStr = if (st.downloadMbps >= 0) String.format(Locale.US, "%.1f", st.downloadMbps) else "—"
            val ulStr = if (st.uploadMbps >= 0) String.format(Locale.US, "%.1f", st.uploadMbps) else "—"
            val pingStr = "Ping: " + (if (st.pingMs > 0) "${st.pingMs} мс" else "— мс")
            val softText = (cfg.textColor and 0x00FFFFFF) or (0xCC shl 24)
            val tapPi = PendingIntent.getBroadcast(
                context,
                8822,
                Intent(context, WidgetSpeedtest2x2::class.java).apply { setPackage(context.packageName); action = SpeedtestPrefs.ACTION_RUN },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_speedtest_2x2)
                rv.setTextViewText(R.id.wst_status, statusText)
                rv.setTextViewText(R.id.wst_dl_val, dlStr)
                rv.setTextViewText(R.id.wst_ul_val, ulStr)
                rv.setTextViewText(R.id.wst_ping, pingStr)

                rv.setTextColor(R.id.wst_title, cfg.accentColor)
                rv.setTextColor(R.id.wst_status, softText)
                rv.setTextColor(R.id.wst_dl_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ul_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ping, softText)

                rv.setTextViewTextSize(R.id.wst_title, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wst_status, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(R.id.wst_dl_val, TypedValue.COMPLEX_UNIT_SP, 16f * sc)
                rv.setTextViewTextSize(R.id.wst_ul_val, TypedValue.COMPLEX_UNIT_SP, 16f * sc)
                rv.setTextViewTextSize(R.id.wst_ping, TypedValue.COMPLEX_UNIT_SP, 10f * sc)

                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wst_root, tapPi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

/** Compact 4x1 Speedtest strip widget sharing SpeedtestPrefs and Cloudflare test runner. */
class WidgetSpeedtest4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
        val st = SpeedtestPrefs.load(context)
        if (st.intervalMinutes >= 5) SpeedtestPrefs.schedule(context, st.intervalMinutes)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        if (!SpeedtestPrefs.hasAnyInstance(context)) SpeedtestPrefs.schedule(context, 0)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action ?: return
        if (act == SpeedtestPrefs.ACTION_RUN || act == SpeedtestPrefs.ACTION_AUTO_TICK) {
            val appCtx = context.applicationContext
            if (SpeedtestPrefs.isActivelyRunning(appCtx)) return
            val pending = try { goAsync() } catch (_: Throwable) { null }
            WidgetSpeedtest4x2.runTestAsync(appCtx) {
                try { pending?.finish() } catch (_: Exception) {}
            }
        }
    }

    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val st = SpeedtestPrefs.load(context)
            val cfg = ExtraWidgetPrefs.loadFor(context, "speedtest")
            val sc = (cfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
            val statusText = when {
                st.running -> "Тест..."
                st.error.isNotBlank() -> st.error
                st.lastTime.isNotBlank() -> st.lastTime
                else -> "Тап — тест"
            }
            val dlStr = if (st.downloadMbps >= 0) String.format(Locale.US, "%.1f Mbps", st.downloadMbps) else "—"
            val ulStr = if (st.uploadMbps >= 0) String.format(Locale.US, "%.1f Mbps", st.uploadMbps) else "—"
            val pingStr = "Ping: " + (if (st.pingMs > 0) "${st.pingMs} мс" else "— мс")
            val softText = (cfg.textColor and 0x00FFFFFF) or (0xCC shl 24)
            val tapPi = PendingIntent.getBroadcast(
                context,
                8841,
                Intent(context, WidgetSpeedtest4x1::class.java).apply { setPackage(context.packageName); action = SpeedtestPrefs.ACTION_RUN },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_speedtest_4x1)
                rv.setTextViewText(R.id.wst_status, statusText)
                rv.setTextViewText(R.id.wst_dl_val, dlStr)
                rv.setTextViewText(R.id.wst_ul_val, ulStr)
                rv.setTextViewText(R.id.wst_ping, pingStr)

                rv.setTextColor(R.id.wst_status, softText)
                rv.setTextColor(R.id.wst_dl_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ul_val, cfg.textColor)
                rv.setTextColor(R.id.wst_ping, cfg.textColor)

                rv.setTextViewTextSize(R.id.wst_dl_val, TypedValue.COMPLEX_UNIT_SP, 15f * sc)
                rv.setTextViewTextSize(R.id.wst_ul_val, TypedValue.COMPLEX_UNIT_SP, 15f * sc)
                rv.setTextViewTextSize(R.id.wst_ping, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
                rv.setTextViewTextSize(R.id.wst_status, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)

                ExtraWidgetPrefs.applyBg(context, rv, cfg, 320f, 80f)
                rv.setOnClickPendingIntent(R.id.wst_root, tapPi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}
