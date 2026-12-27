package com.classflow.classflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.widget.RemoteViews
import com.classflow.classflow.MainActivity
import com.classflow.classflow.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private fun openMainPi(context: Context, reqCode: Int, route: String = ""): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        if (route.isNotEmpty()) {
            data = Uri.parse("classflow://open/$route")
            putExtra("cf_route", route)
        }
    }
    return PendingIntent.getActivity(
        context,
        reqCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}


/** Общие пользовательские настройки новых виджетов (город, текст ИИ-пилюли, режимы). */
object WidgetCustomPrefs {
    private const val PREFS = "classflow_widget_custom"

    data class Config(
        val weatherCity: String = "Бишкек",
        val weatherLat: Double = 42.8746,
        val weatherLon: Double = 74.5698,
        val aiPillPrompt: String = "Спросить ИИ-ассистента...",
        val progressShowYear: Boolean = true,
        val progressShowDay: Boolean = true,
        val dicePool: String = "all", // all | board | duels | logic
        val sleepDefaultMins: Int = 15
    )

    fun load(context: Context): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Config(
            weatherCity = p.getString("weather_city", "Бишкек")?.takeIf { it.isNotBlank() } ?: "Бишкек",
            weatherLat = p.getString("weather_lat", "42.8746")?.toDoubleOrNull() ?: 42.8746,
            weatherLon = p.getString("weather_lon", "74.5698")?.toDoubleOrNull() ?: 74.5698,
            aiPillPrompt = p.getString("ai_pill_prompt", "Спросить ИИ-ассистента...")?.takeIf { it.isNotBlank() } ?: "Спросить ИИ-ассистента...",
            progressShowYear = p.getBoolean("progress_show_year", true),
            progressShowDay = p.getBoolean("progress_show_day", true),
            dicePool = p.getString("dice_pool", "all") ?: "all",
            sleepDefaultMins = p.getInt("sleep_default_mins", 15).coerceIn(15, 60)
        )
    }

    fun save(
        context: Context,
        weatherCity: String,
        weatherLat: Double,
        weatherLon: Double,
        aiPillPrompt: String,
        progressShowYear: Boolean,
        progressShowDay: Boolean,
        dicePool: String,
        sleepDefaultMins: Int
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("weather_city", weatherCity.ifBlank { "Бишкек" })
            .putString("weather_lat", weatherLat.toString())
            .putString("weather_lon", weatherLon.toString())
            .putString("ai_pill_prompt", aiPillPrompt.ifBlank { "Спросить ИИ-ассистента..." })
            .putBoolean("progress_show_year", progressShowYear)
            .putBoolean("progress_show_day", progressShowDay)
            .putString("dice_pool", dicePool)
            .putInt("sleep_default_mins", sleepDefaultMins.coerceIn(15, 60))
            .apply()
    }
}

/** 1. Прогресс дня и года (dot-matrix + процент + дней осталось). */
class WidgetProgress2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)
    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "progress")
            val cal = Calendar.getInstance()
            val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
            val yearPct = ((dayOfYear * 100) / maxDays).coerceIn(0, 100)
            val daysLeft = (maxDays - dayOfYear).coerceAtLeast(0)
            val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val dayPct = ((mins * 100) / 1440).coerceIn(0, 100)
            val pi = openMainPi(context, 7101)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_progress_2x2)
                rv.setTextViewText(R.id.wp_year_pct, "$yearPct%")
                rv.setTextColor(R.id.wp_year_pct, cfg.textColor)
                rv.setTextViewText(R.id.wp_days_left, "Осталось $daysLeft дн.")
                rv.setTextColor(R.id.wp_days_left, Color.argb(190, Color.red(cfg.textColor), Color.green(cfg.textColor), Color.blue(cfg.textColor)))
                rv.setTextViewText(R.id.wp_day_pct, "День: $dayPct%")
                rv.setTextColor(R.id.wp_day_pct, cfg.accentColor)
                val custom = WidgetCustomPrefs.load(context)
                val vYear = if (custom.progressShowYear) android.view.View.VISIBLE else android.view.View.GONE
                val vDay = if (custom.progressShowDay) android.view.View.VISIBLE else android.view.View.GONE
                rv.setViewVisibility(R.id.wp_year_pct, vYear)
                rv.setViewVisibility(R.id.wp_year_bar, vYear)
                rv.setViewVisibility(R.id.wp_days_left, vYear)
                rv.setViewVisibility(R.id.wp_day_pct, vDay)
                rv.setViewVisibility(R.id.wp_day_bar, vDay)
                rv.setProgressBar(R.id.wp_year_bar, 100, yearPct, false)
                rv.setProgressBar(R.id.wp_day_bar, 100, dayPct, false)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wp_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

/** 2. Оффлайн дуга солнца и фаза луны для Бишкека. */
class WidgetSunMoon2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)
    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "sun_moon")
            val cal = Calendar.getInstance()
            val hr = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
            val custom = WidgetCustomPrefs.load(context)
            val latScale = (kotlin.math.abs(custom.weatherLat) / 42.8746).coerceIn(0.4, 1.45)
            val doy = cal.get(Calendar.DAY_OF_YEAR)
            val decl = 23.44 * sin(2.0 * PI * (doy - 81) / 365.0)
            val halfLen = 6.0 + (decl / 23.44) * (1.9 * latScale)
            val sunrise = (12.6 - halfLen).coerceIn(5.0, 8.8)
            val sunset = (12.6 + halfLen).coerceIn(16.2, 21.0)
            val sunFrac = ((hr - sunrise) / (sunset - sunrise)).toFloat().coerceIn(0f, 1f)
            val isDay = hr in sunrise..sunset
            val moonPhase = ((doy + 2) % 29.53) / 29.53
            val moonLabel = when {
                moonPhase < 0.08 || moonPhase > 0.92 -> "Новолуние"
                moonPhase < 0.42 -> "Растёт"
                moonPhase < 0.58 -> "Полнолуние"
                else -> "Убывает"
            }
            val bmp = renderSunArc(sunFrac, isDay, cfg.accentColor, cfg.textColor)
            val srStr = String.format(Locale.US, "%02d:%02d", sunrise.toInt(), ((sunrise % 1) * 60).toInt())
            val ssStr = String.format(Locale.US, "%02d:%02d", sunset.toInt(), ((sunset % 1) * 60).toInt())
            val pi = openMainPi(context, 7102)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_sun_moon_2x2)
                rv.setImageViewBitmap(R.id.wsm_arc, bmp)
                rv.setTextViewText(R.id.wsm_times, "$srStr · $ssStr")
                rv.setTextColor(R.id.wsm_times, cfg.textColor)
                rv.setTextViewText(R.id.wsm_moon, moonLabel)
                rv.setTextColor(R.id.wsm_moon, cfg.accentColor)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wsm_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }

        private fun renderSunArc(frac: Float, isDay: Boolean, accent: Int, textCol: Int): Bitmap {
            val w = 320
            val h = 150
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            val oval = RectF(34f, 24f, w - 34f, h * 1.45f)
            val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 8f
                color = Color.argb(65, Color.red(textCol), Color.green(textCol), Color.blue(textCol))
                strokeCap = Paint.Cap.ROUND
            }
            c.drawArc(oval, 180f, 180f, false, track)
            val active = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 8f
                color = accent
                strokeCap = Paint.Cap.ROUND
            }
            c.drawArc(oval, 180f, 180f * frac, false, active)
            val rad = PI * (1.0 - frac)
            val cx = oval.centerX() + (oval.width() / 2f) * cos(rad).toFloat()
            val cy = oval.centerY() - (oval.height() / 2f) * sin(rad).toFloat()
            val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDay) Color.parseColor("#FDE68A") else Color.parseColor("#CBD5E1")
            }
            c.drawCircle(cx, cy.coerceIn(18f, h - 18f), 12f, dot)
            return bmp
        }
    }
}

/** 3. Кольца батареи 4×1 (телефон + Bluetooth с честным '—' если недоступно). */
class WidgetBatteryRings4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED" -> {
                val lvl = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                if (lvl in 0..100) cachedBtBattery = lvl
                updateAll(context)
            }
            "android.bluetooth.device.action.ACL_DISCONNECTED" -> {
                cachedBtBattery = null
                updateAll(context)
            }
            "android.bluetooth.device.action.ACL_CONNECTED",
            "android.bluetooth.adapter.action.CONNECTION_STATE_CHANGED",
            "android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED",
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED -> updateAll(context)
        }
    }

    companion object {
        @Volatile
        private var cachedBtBattery: Int? = null

        fun updateAll(context: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, WidgetBatteryRings4x1::class.java))
                if (ids.isNotEmpty()) update(context, mgr, ids)
            } catch (_: Throwable) {}
        }

        fun hasBtPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "battery")
            val bm = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val phonePct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
            val charging = (bm?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0

            val btPct = readBestEffortBtBattery(context)
            val bmp = renderRings(phonePct, charging, btPct, cfg.accentColor, cfg.textColor)
            val pi = openMainPi(context, 7103)
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_battery_rings_4x1)
                rv.setImageViewBitmap(R.id.wbr_img, bmp)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 320f, 80f)
                rv.setOnClickPendingIntent(R.id.wbr_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }

        /**
         * Reads Bluetooth battery level safely.
         * Prefers actually connected devices (via reflection isConnected()) over
         * disconnected bonded devices so stale/absent values do not shadow real headsets.
         */
        fun readBestEffortBtBattery(context: Context): Int? {
            if (!hasBtPermission(context)) return null
            return try {
                val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager ?: return null
                val adapter = bm.adapter ?: return null
                if (!adapter.isEnabled) return null
                @Suppress("MissingPermission")
                val bonded = adapter.bondedDevices ?: return null
                var anyConnected = false
                for (d in bonded) {
                    val connected = try {
                        d.javaClass.getMethod("isConnected").invoke(d) as? Boolean ?: false
                    } catch (_: Throwable) {
                        false
                    }
                    if (!connected) continue
                    anyConnected = true
                    val v = try {
                        d.javaClass.getMethod("getBatteryLevel").invoke(d) as? Int ?: -1
                    } catch (_: Throwable) {
                        -1
                    }
                    if (v in 0..100) {
                        cachedBtBattery = v
                        return v
                    }
                }
                if (anyConnected) return cachedBtBattery
                cachedBtBattery = null
                null
            } catch (_: Throwable) {
                null
            }
        }

        /**
         * Renders phone + Bluetooth battery rings inside a 640x160 ARGB_8888 canvas.
         * Geometry keeps safe left/right margins (cx=108 / cx=396, r=46) so the
         * "Bluetooth" label never clips against the rounded right edge on HyperOS 4.
         */
        private fun renderRings(phonePct: Int, charging: Boolean, btPct: Int?, accent: Int, textCol: Int): Bitmap {
            val w = 640
            val h = 160
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            drawRing(c, 108f, 80f, 46f, phonePct, if (charging) "Телефон ⚡" else "Телефон", accent, textCol, 300f)
            drawRing(c, 396f, 80f, 46f, btPct ?: -1, "Bluetooth", Color.parseColor("#10B981"), textCol, 616f)
            return bmp
        }

        private fun drawRing(
            c: Canvas,
            cx: Float,
            cy: Float,
            r: Float,
            pct: Int,
            label: String,
            color: Int,
            textCol: Int,
            maxRightX: Float
        ) {
            val oval = RectF(cx - r, cy - r, cx + r, cy + r)
            val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 11f
                this.color = Color.argb(60, 255, 255, 255)
            }
            c.drawArc(oval, 0f, 360f, false, track)
            if (pct >= 0) {
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 11f
                    strokeCap = Paint.Cap.ROUND
                    this.color = color
                }
                c.drawArc(oval, -90f, (pct * 360f) / 100f, false, fill)
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = textCol
                textSize = 24f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            c.drawText(if (pct >= 0) "$pct%" else "—", cx, cy + 8f, valPaint)

            val labelX = cx + r + 16f
            val maxW = (maxRightX - labelX).coerceAtLeast(40f)
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = Color.argb(200, Color.red(textCol), Color.green(textCol), Color.blue(textCol))
                textSize = 21f
                textAlign = Paint.Align.LEFT
            }
            while (lblPaint.measureText(label) > maxW && lblPaint.textSize > 14f) {
                lblPaint.textSize -= 1f
            }
            c.drawText(label, labelX, cy + 7f, lblPaint)
        }
    }
}

/** 4. Стеклянная пилюля быстрого ИИ-чата 4×1. */
class WidgetAiPill4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)
    companion object {
        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "ai_pill")
            val pi = openMainPi(context, 7104, "ai_chat")
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_ai_pill_4x1)
                val custom = WidgetCustomPrefs.load(context)
                rv.setTextViewText(R.id.wai_title, custom.aiPillPrompt)
                rv.setTextColor(R.id.wai_title, cfg.textColor)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 320f, 64f)
                rv.setOnClickPendingIntent(R.id.wai_root, pi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

/** 5. Статичный кубик / рандомайзер «во что поиграть из 13 игр». */
class WidgetDice2x2 : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ROLL) {
            val p = context.getSharedPreferences("classflow_dice_widget", Context.MODE_PRIVATE)
            val num = Random.nextInt(1, 7)
            val custom = WidgetCustomPrefs.load(context)
            val pool = when (custom.dicePool) {
                "board" -> GAMES_BOARD
                "duels" -> GAMES_DUELS
                "logic" -> GAMES_LOGIC
                else -> GAMES
            }
            val game = pool[Random.nextInt(pool.size)]
            p.edit().putInt("num", num).putString("game", game).apply()
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, WidgetDice2x2::class.java))
            update(context, mgr, ids)
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)

    companion object {
        const val ACTION_ROLL = "com.classflow.classflow.DICE_ROLL"
        private val GAMES = arrayOf(
            "Шахматы", "Шашки", "Морской бой", "Отелло", "Аэрохоккей",
            "Пинг-Понг", "Танки-дуэль", "Сумо-арена", "Реакция", "Дурак",
            "Гомоку", "Четыре в ряд", "Точки и квадраты"
        )
        private val GAMES_BOARD = arrayOf("Шахматы", "Шашки", "Морской бой", "Отелло")
        private val GAMES_DUELS = arrayOf("Аэрохоккей", "Пинг-Понг", "Танки-дуэль", "Сумо-арена", "Реакция")
        private val GAMES_LOGIC = arrayOf("Дурак", "Гомоку", "Четыре в ряд", "Точки и квадраты")

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "dice")
            val p = context.getSharedPreferences("classflow_dice_widget", Context.MODE_PRIVATE)
            val num = p.getInt("num", 6)
            val game = p.getString("game", "Нажми, чтобы бросить") ?: "Нажми"
            val rollIntent = Intent(context, WidgetDice2x2::class.java).apply { action = ACTION_ROLL }
            val rollPi = PendingIntent.getBroadcast(
                context, 7105, rollIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_dice_2x2)
                rv.setTextViewText(R.id.wd_num, "$num")
                rv.setTextColor(R.id.wd_num, cfg.accentColor)
                rv.setTextViewText(R.id.wd_game, game)
                rv.setTextColor(R.id.wd_game, cfg.textColor)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.wd_root, rollPi)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

/** 6. Таймер сна 15/30/45/60 мин + кнопка громкости 2×1. */
class WidgetSleepTimer2x1 : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_VOLUME -> {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            }
            ACTION_CYCLE -> {
                val p = context.getSharedPreferences("classflow_sleep_widget", Context.MODE_PRIVATE)
                val cur = p.getInt("mins", 0)
                val defMin = WidgetCustomPrefs.load(context).sleepDefaultMins
                val next = when (cur) {
                    0 -> defMin
                    15 -> 30
                    30 -> 45
                    45 -> 60
                    else -> 0
                }
                p.edit().putInt("mins", next).apply()
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, WidgetSleepTimer2x1::class.java))
                update(context, mgr, ids)
            }
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) = update(context, mgr, ids)

    companion object {
        const val ACTION_VOLUME = "com.classflow.classflow.SLEEP_VOLUME"
        const val ACTION_CYCLE = "com.classflow.classflow.SLEEP_CYCLE"

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "sleep")
            val mins = context.getSharedPreferences("classflow_sleep_widget", Context.MODE_PRIVATE).getInt("mins", 0)
            val volPi = PendingIntent.getBroadcast(
                context, 7106,
                Intent(context, WidgetSleepTimer2x1::class.java).apply { action = ACTION_VOLUME },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val cycPi = PendingIntent.getBroadcast(
                context, 7107,
                Intent(context, WidgetSleepTimer2x1::class.java).apply { action = ACTION_CYCLE },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_sleep_timer_2x1)
                rv.setTextViewText(R.id.wsl_timer, if (mins == 0) "Таймер: выкл" else "Сон: $mins мин")
                rv.setTextColor(R.id.wsl_timer, cfg.textColor)
                rv.setOnClickPendingIntent(R.id.wsl_timer_btn, cycPi)
                rv.setOnClickPendingIntent(R.id.wsl_vol_btn, volPi)
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 76f)
                mgr.updateAppWidget(id, rv)
            }
        }
    }
}

/** 7. Погода + AQI для Бишкека (Open-Meteo, без API-ключа, с кэшем). */
class WidgetWeatherAqi2x2 : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action ?: return
        if (act == ACTION_REFRESH || act == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appCtx = context.applicationContext
            val mgr = AppWidgetManager.getInstance(appCtx)
            val ids = mgr.getAppWidgetIds(ComponentName(appCtx, WidgetWeatherAqi2x2::class.java))
            if (ids.isEmpty()) return
            val pending = try { goAsync() } catch (_: Throwable) { null }
            fetchAsync(appCtx, mgr, ids) {
                try { pending?.finish() } catch (_: Exception) {}
            }
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        update(context, mgr, ids)
    }

    companion object {
        const val ACTION_REFRESH = "com.classflow.classflow.WEATHER_REFRESH"
        private val weatherRunning = AtomicBoolean(false)

        fun update(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            val cfg = ExtraWidgetPrefs.loadFor(context, "weather")
            val p = context.getSharedPreferences("classflow_weather_aqi", Context.MODE_PRIVATE)
            val temp = p.getString("temp", "—°") ?: "—°"
            val aqi = p.getString("aqi", "AQI —") ?: "AQI —"
            val custom = WidgetCustomPrefs.load(context)
            val status = p.getString("status", custom.weatherCity) ?: custom.weatherCity
            val refreshPi = PendingIntent.getBroadcast(
                context, 7108,
                Intent(context, WidgetWeatherAqi2x2::class.java).apply {
                    setPackage(context.packageName)
                    action = ACTION_REFRESH
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            for (id in ids) {
                val rv = RemoteViews(context.packageName, R.layout.widget_weather_aqi_2x2)
                rv.setTextViewText(R.id.ww_temp, temp)
                rv.setTextColor(R.id.ww_temp, cfg.textColor)
                rv.setTextViewText(R.id.ww_aqi, aqi)
                rv.setTextColor(R.id.ww_aqi, cfg.accentColor)
                rv.setTextViewText(R.id.ww_city, status)
                rv.setTextColor(R.id.ww_city, Color.argb(190, Color.red(cfg.textColor), Color.green(cfg.textColor), Color.blue(cfg.textColor)))
                ExtraWidgetPrefs.applyBg(context, rv, cfg, 160f, 160f)
                rv.setOnClickPendingIntent(R.id.ww_root, refreshPi)
                mgr.updateAppWidget(id, rv)
            }
        }

        fun onRefreshNow(context: Context, mgr: AppWidgetManager, ids: IntArray) {
            fetchAsync(context.applicationContext, mgr, ids, null)
        }

        private fun fetchAsync(context: Context, mgr: AppWidgetManager, ids: IntArray, onDone: (() -> Unit)?) {
            if (!weatherRunning.compareAndSet(false, true)) {
                onDone?.invoke()
                return
            }
            try {
                Thread {
                    try {
                    val custom = WidgetCustomPrefs.load(context)
                    val lat = String.format(Locale.US, "%.4f", custom.weatherLat)
                    val lon = String.format(Locale.US, "%.4f", custom.weatherLon)
                    var connW: HttpURLConnection? = null
                    val tStr = try {
                        val wUrl = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m")
                        connW = (wUrl.openConnection() as HttpURLConnection).apply {
                            connectTimeout = 3500
                            readTimeout = 3500
                        }
                        val wJson = JSONObject(connW.inputStream.bufferedReader().readText())
                        val t = wJson.getJSONObject("current").getDouble("temperature_2m")
                        String.format(Locale.US, "%+.0f°", t)
                    } finally {
                        try { connW?.disconnect() } catch (_: Exception) {}
                    }

                    var aqiStr = "AQI —"
                    var connA: HttpURLConnection? = null
                    try {
                        val aUrl = URL("https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon&current=european_aqi")
                        connA = (aUrl.openConnection() as HttpURLConnection).apply {
                            connectTimeout = 3500
                            readTimeout = 3500
                        }
                        val aJson = JSONObject(connA.inputStream.bufferedReader().readText())
                        val aqi = aJson.getJSONObject("current").getInt("european_aqi")
                        aqiStr = "AQI $aqi"
                    } catch (_: Exception) {
                    } finally {
                        try { connA?.disconnect() } catch (_: Exception) {}
                    }

                    context.getSharedPreferences("classflow_weather_aqi", Context.MODE_PRIVATE).edit()
                        .putString("temp", tStr)
                        .putString("aqi", aqiStr)
                        .putString("status", "${custom.weatherCity} · обн.")
                        .apply()
                    try {
                        update(context, mgr, ids)
                    } catch (_: Exception) {}
                } catch (_: Exception) {
                    // keep cached values
                } finally {
                        weatherRunning.set(false)
                        onDone?.invoke()
                    }
                }.apply { name = "cat_widgets_weather" }.start()
            } catch (_: Throwable) {
                weatherRunning.set(false)
                onDone?.invoke()
            }
        }
    }
}

object UtilityWidgetsUpdater {
    fun refreshWeather(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, WidgetWeatherAqi2x2::class.java))
        if (ids.isNotEmpty()) {
            WidgetWeatherAqi2x2.onRefreshNow(context, mgr, ids)
        }
    }
    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        fun ids(cls: Class<*>) = mgr.getAppWidgetIds(ComponentName(context, cls))
        ids(WidgetProgress2x2::class.java).takeIf { it.isNotEmpty() }?.let { WidgetProgress2x2.update(context, mgr, it) }
        ids(WidgetSunMoon2x2::class.java).takeIf { it.isNotEmpty() }?.let { WidgetSunMoon2x2.update(context, mgr, it) }
        ids(WidgetBatteryRings4x1::class.java).takeIf { it.isNotEmpty() }?.let { WidgetBatteryRings4x1.update(context, mgr, it) }
        ids(WidgetAiPill4x1::class.java).takeIf { it.isNotEmpty() }?.let { WidgetAiPill4x1.update(context, mgr, it) }
        ids(WidgetDice2x2::class.java).takeIf { it.isNotEmpty() }?.let { WidgetDice2x2.update(context, mgr, it) }
        ids(WidgetSleepTimer2x1::class.java).takeIf { it.isNotEmpty() }?.let { WidgetSleepTimer2x1.update(context, mgr, it) }
        ids(WidgetWeatherAqi2x2::class.java).takeIf { it.isNotEmpty() }?.let { WidgetWeatherAqi2x2.update(context, mgr, it) }
    }
}
