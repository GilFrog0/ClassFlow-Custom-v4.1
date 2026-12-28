package com.classflow.classflow

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.app.ActivityManager
import android.content.Context
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.provider.OpenableColumns
import com.classflow.classflow.widget.NativeWidgetStyle
import com.classflow.classflow.widget.RightKind
import com.classflow.classflow.widget.StyleArt
import com.classflow.classflow.widget.StyleSpecs
import com.classflow.classflow.widget.Widget2x2
import com.classflow.classflow.widget.Widget4x2
import com.classflow.classflow.widget.Widget4x4
import com.classflow.classflow.widget.WidgetDims
import com.classflow.classflow.widget.WidgetEngine
import com.classflow.classflow.widget.FolderConfigActivity
import com.classflow.classflow.widget.ExtraWidgetPrefs
import com.classflow.classflow.widget.FolderStore
import com.classflow.classflow.widget.FolderWidgetUpdater
import com.classflow.classflow.widget.MediaConfigActivity
import com.classflow.classflow.widget.MediaWidgetUpdater
import com.classflow.classflow.widget.WidgetFolder2x2
import com.classflow.classflow.widget.WidgetFolder3x3
import com.classflow.classflow.widget.WidgetLock
import com.classflow.classflow.widget.WidgetMedia2x2
import com.classflow.classflow.widget.ExtraWidgetsUpdater
import com.classflow.classflow.widget.WidgetCalendar2x2
import com.classflow.classflow.widget.WidgetClock2x2
import com.classflow.classflow.widget.WidgetMascot2x2
import com.classflow.classflow.widget.WidgetSystem4x2
import com.classflow.classflow.widget.WidgetTemp2x2
import com.classflow.classflow.widget.MusicWidgetHelper
import com.classflow.classflow.widget.MusicWidgetPrefs
import com.classflow.classflow.widget.WidgetMusic4x1
import com.classflow.classflow.widget.WidgetUpdater
import com.classflow.classflow.widget.SplitFolderUpdater
import com.classflow.classflow.widget.UtilityWidgetsUpdater
import com.classflow.classflow.widget.WidgetCustomPrefs
import com.classflow.classflow.widget.WidgetSplitFolder2x1
import com.classflow.classflow.widget.WidgetSplitFolder4x1
import com.classflow.classflow.widget.WidgetSplitFolder2x2
import com.classflow.classflow.widget.WidgetSplitFolder4x2
import com.classflow.classflow.widget.WidgetProgress2x2
import com.classflow.classflow.widget.WidgetSunMoon2x2
import com.classflow.classflow.widget.WidgetBatteryRings4x1
import com.classflow.classflow.widget.WidgetAiPill4x1
import com.classflow.classflow.widget.WidgetDice2x2
import com.classflow.classflow.widget.WidgetSleepTimer2x1
import com.classflow.classflow.widget.WidgetWeatherAqi2x2
import com.classflow.classflow.widget.WidgetSpeedtest4x2
import android.Manifest
import androidx.core.app.ActivityCompat
import com.classflow.classflow.widget.SpeedtestPrefs
import com.classflow.classflow.widget.WidgetSpeedtest2x2
import com.classflow.classflow.widget.WidgetSpeedtest4x1
import com.classflow.classflow.widget.StackCardRegistry
import com.classflow.classflow.widget.StackWidgetPrefs
import com.classflow.classflow.widget.StackWidgetEngine
import com.classflow.classflow.widget.StackConfigActivity
import com.classflow.classflow.widget.WidgetStack4x2
import com.classflow.classflow.widget.WidgetStack4x1
import com.classflow.classflow.widget.WidgetStack2x2
import com.classflow.classflow.widget.CustomWidgetPrefs
import com.classflow.classflow.widget.CustomWidgetEngine
import com.classflow.classflow.widget.CustomWidgetConfigActivity
import com.classflow.classflow.widget.WidgetCustom2x2
import com.classflow.classflow.widget.WidgetCustom4x1
import com.classflow.classflow.widget.WidgetCustom4x2
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream

class MainActivity : FlutterActivity() {
    private val channelName = "com.classflow.app/widgets"
    private val reqPickFont = 4401
    private val reqSaveText = 4402
    private val reqPickJson = 4403
    private val reqBtPerm = 4404
    private var pendingFontResult: MethodChannel.Result? = null
    private var pendingSaveResult: MethodChannel.Result? = null
    private var pendingJsonResult: MethodChannel.Result? = null
    private var pendingSaveContent: String = ""

    private val maxFontBytes = 10L * 1024L * 1024L
    private val allowedFontMagic = setOf(
        0x00010000,
        0x4F54544F, // "OTTO"
        0x74727565, // "true"
        0x74746366  // "ttcf"
    )

    private val iconAliases = mapOf(
        "face_amber" to "com.classflow.classflow.Icon_face_amber",
        "face_aurora" to "com.classflow.classflow.Icon_face_aurora",
        "face_autumn" to "com.classflow.classflow.Icon_face_autumn",
        "face_blue" to "com.classflow.classflow.Icon_face_blue",
        "face_crimson" to "com.classflow.classflow.Icon_face_crimson",
        "face_emerald" to "com.classflow.classflow.Icon_face_emerald",
        "face_gaming" to "com.classflow.classflow.Icon_face_gaming",
        "face_glasses" to "com.classflow.classflow.Icon_face_glasses",
        "face_ice" to "com.classflow.classflow.Icon_face_ice",
        "face_lavender" to "com.classflow.classflow.Icon_face_lavender",
        "face_main" to "com.classflow.classflow.Icon_face_main",
        "face_newyear" to "com.classflow.classflow.Icon_face_newyear",
        "face_oled_blue" to "com.classflow.classflow.Icon_face_oled_blue",
        "face_sakura" to "com.classflow.classflow.Icon_face_sakura",
        "face_school" to "com.classflow.classflow.Icon_face_school",
        "face_space" to "com.classflow.classflow.Icon_face_space",
        "face_titanium" to "com.classflow.classflow.Icon_face_titanium",
        "face_white" to "com.classflow.classflow.Icon_face_white",
        "face_winter" to "com.classflow.classflow.Icon_face_winter",
        "katana_blue" to "com.classflow.classflow.Icon_katana_blue",
        "katana_bw" to "com.classflow.classflow.Icon_katana_bw",
        "katana_crimson" to "com.classflow.classflow.Icon_katana_crimson",
        "katana_emerald" to "com.classflow.classflow.Icon_katana_emerald",
        "katana_gold" to "com.classflow.classflow.Icon_katana_gold",
        "katana_inverted" to "com.classflow.classflow.Icon_katana_inverted",
        "katana_orig" to "com.classflow.classflow.Icon_katana_orig",
        "user_critical_error" to "com.classflow.classflow.Icon_user_critical_error",
        "user_green_clock" to "com.classflow.classflow.Icon_user_green_clock",
        "user_red_eye" to "com.classflow.classflow.Icon_user_red_eye"
    )

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.statusBarColor = android.graphics.Color.TRANSPARENT
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channelName)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "syncData" -> {
                        val scheduleJson = call.argument<String>("scheduleJson") ?: "{}"
                        val bellsJson = call.argument<String>("bellsJson") ?: "[]"
                        val themeJson = call.argument<String>("themeJson") ?: "{}"
                        WidgetEngine.saveData(this, scheduleJson, bellsJson, themeJson)
                        WidgetUpdater.updateAll(this)
                        FolderWidgetUpdater.updateAll(this)
                        MediaWidgetUpdater.updateAll(this)
                        ExtraWidgetsUpdater.updateAll(this)
                        UtilityWidgetsUpdater.updateAll(this)
                        SplitFolderUpdater.updateAll(this)
                        MusicWidgetHelper.updateAll(this)
                        result.success(true)
                    }
                    "pinWidget" -> {
                        val size = call.argument<String>("size") ?: "4x2"
                        val cls = when (size) {
                            "2x2" -> Widget2x2::class.java
                            "4x4" -> Widget4x4::class.java
                            "lock" -> WidgetLock::class.java
                            "folder2x2" -> WidgetFolder2x2::class.java
                            "folder3x3" -> WidgetFolder3x3::class.java
                            "media2x2" -> WidgetMedia2x2::class.java
                            "temp2x2" -> WidgetTemp2x2::class.java
                            "system4x2" -> WidgetSystem4x2::class.java
                            "speedtest4x2" -> WidgetSpeedtest4x2::class.java
                            "speedtest2x2" -> WidgetSpeedtest2x2::class.java
                            "speedtest4x1" -> WidgetSpeedtest4x1::class.java
                            "stack4x2" -> WidgetStack4x2::class.java
                            "stack4x1" -> WidgetStack4x1::class.java
                            "stack2x2" -> WidgetStack2x2::class.java
                            "custom2x2" -> WidgetCustom2x2::class.java
                            "custom4x1" -> WidgetCustom4x1::class.java
                            "custom4x2" -> WidgetCustom4x2::class.java
                            "clock2x2" -> WidgetClock2x2::class.java
                            "calendar2x2" -> WidgetCalendar2x2::class.java
                            "mascot2x2" -> WidgetMascot2x2::class.java
                            "music4x1" -> WidgetMusic4x1::class.java
                            "splitFolder2x1" -> WidgetSplitFolder2x1::class.java
                            "splitFolder4x1" -> WidgetSplitFolder4x1::class.java
                            "splitFolder2x2" -> WidgetSplitFolder2x2::class.java
                            "splitFolder4x2" -> WidgetSplitFolder4x2::class.java
                            "progress2x2" -> WidgetProgress2x2::class.java
                            "sunMoon2x2" -> WidgetSunMoon2x2::class.java
                            "batteryRings4x1" -> WidgetBatteryRings4x1::class.java
                            "aiPill4x1" -> WidgetAiPill4x1::class.java
                            "dice2x2" -> WidgetDice2x2::class.java
                            "sleepTimer2x1" -> WidgetSleepTimer2x1::class.java
                            "weatherAqi2x2" -> WidgetWeatherAqi2x2::class.java
                            else -> Widget4x2::class.java
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val mgr = AppWidgetManager.getInstance(this)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                mgr.requestPinAppWidget(ComponentName(this, cls), null, null)
                                result.success(true)
                                return@setMethodCallHandler
                            }
                        }
                        result.success(false)
                    }
                    "setAppIcon" -> {
                        val iconId = call.argument<String>("iconId") ?: "face_main"
                        val targetAlias = iconAliases[iconId] ?: iconAliases["face_main"]!!
                        val pm = packageManager
                        for ((_, clsName) in iconAliases) {
                            val state = if (clsName == targetAlias) {
                                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                            } else {
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                            }
                            pm.setComponentEnabledSetting(
                                ComponentName(this, clsName),
                                state,
                                PackageManager.DONT_KILL_APP
                            )
                        }
                        result.success(true)
                    }
                    "pickFontFile" -> {
                        if (pendingFontResult != null) {
                            result.error("BUSY", "Выбор шрифта уже открыт", null)
                            return@setMethodCallHandler
                        }
                        pendingFontResult = result
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                        @Suppress("DEPRECATION")
                        startActivityForResult(intent, reqPickFont)
                    }
                    "saveTextFile" -> {
                        val fileName = call.argument<String>("fileName") ?: "classflow_chat.md"
                        val content = call.argument<String>("content") ?: ""
                        if (pendingSaveResult != null) {
                            result.error("BUSY", "Сохранение уже открыто", null)
                            return@setMethodCallHandler
                        }
                        pendingSaveResult = result
                        pendingSaveContent = content
                        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "text/markdown"
                            putExtra(Intent.EXTRA_TITLE, fileName)
                        }
                        @Suppress("DEPRECATION")
                        startActivityForResult(intent, reqSaveText)
                    }
                    "renderWidgetStyleArt" -> {
                        val styleId = call.argument<String>("style") ?: "neon"
                        val sizeKind = call.argument<String>("size") ?: "4x2"
                        val alpha = ((call.argument<Double>("alpha") ?: 1.0) * 255.0).toInt().coerceIn(0, 255)
                        val wDp = (call.argument<Double>("widthDp") ?: 320.0).toFloat()
                        val hDp = (call.argument<Double>("heightDp") ?: 150.0).toFloat()
                        val style = NativeWidgetStyle.fromId(styleId)
                        val spec = StyleSpecs.of(style)
                        val right = if (sizeKind == "4x2") spec.right else RightKind.NONE
                        val bottom = if (sizeKind == "4x2") spec.bottomRow else false
                        val bmp = StyleArt.background(style, WidgetDims(wDp, hDp), alpha, right, bottom)
                        val baos = ByteArrayOutputStream()
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
                        bmp.recycle()
                        result.success(baos.toByteArray())
                    }
                    "getActiveFolderWidgets" -> {
                        result.success(FolderStore.listActiveIds(this))
                    }
                    "openFolderConfig" -> {
                        val wid = call.argument<Int>("widgetId")
                        val isContainer = call.argument<Boolean>("isContainer") ?: false
                        val intent = Intent(this, FolderConfigActivity::class.java).apply {
                            if (wid != null && wid != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
                            }
                            putExtra("cf_is_container", isContainer)
                        }
                        startActivity(intent)
                        result.success(true)
                    }
                                        "getSpeedtestPrefs" -> {
                        val st = SpeedtestPrefs.load(this)
                        result.success(mapOf(
                            "intervalMinutes" to st.intervalMinutes,
                            "downloadMbps" to st.downloadMbps,
                            "uploadMbps" to st.uploadMbps,
                            "pingMs" to st.pingMs,
                            "dlPingMs" to st.dlPingMs,
                            "ulPingMs" to st.ulPingMs,
                            "jitterMs" to st.jitterMs,
                            "lastTime" to st.lastTime,
                            "running" to st.running,
                            "error" to st.error
                        ))
                    }
                    "saveSpeedtestPrefs" -> {
                        val mins = (call.argument<Number>("intervalMinutes")?.toInt()) ?: 0
                        SpeedtestPrefs.saveInterval(this, mins)
                        WidgetSpeedtest4x2.updateAll(this)
                        result.success(null)
                    }
                    "runSpeedtestNow" -> {
                        WidgetSpeedtest4x2.runTestAsync(applicationContext)
                        result.success(null)
                    }
                    "getExtraWidgetPrefs" -> {
                        val cfg = ExtraWidgetPrefs.load(this)
                        result.success(mapOf(
                            "bgColor" to cfg.bgColor,
                            "alphaPercent" to cfg.alphaPercent,
                            "borderAlphaPercent" to cfg.borderAlphaPercent,
                            "cornerDp" to cfg.cornerDp,
                            "accentColor" to cfg.accentColor,
                            "textColor" to cfg.textColor,
                            "bgStyle" to cfg.bgStyle,
                            "frostedGlass" to cfg.frostedGlass,
                            "customPhotoPath" to cfg.customPhotoPath,
                            "edgeLight" to cfg.edgeLight,
                            "solidPanels" to cfg.solidPanels,
                            "textScalePercent" to cfg.textScalePercent
                        ))
                    }
                    "saveExtraWidgetPrefs" -> {
                        val bg = (call.argument<Number>("bgColor")?.toInt()) ?: 0xFF202126.toInt()
                        val alpha = (call.argument<Number>("alphaPercent")?.toInt()) ?: 96
                        val corner = (call.argument<Number>("cornerDp")?.toInt()) ?: 24
                        val accent = (call.argument<Number>("accentColor")?.toInt()) ?: 0xFF3B82F6.toInt()
                        val text = (call.argument<Number>("textColor")?.toInt()) ?: 0xFFFFFFFF.toInt()
                        val bgStyle = call.argument<String>("bgStyle") ?: "none"
                        val borderAlpha = (call.argument<Number>("borderAlphaPercent")?.toInt()) ?: 10
                        val frostedGlass = call.argument<Boolean>("frostedGlass") ?: false
                        val customPhotoPath = call.argument<String>("customPhotoPath") ?: ""
                        val edgeLight = call.argument<Boolean>("edgeLight") ?: false
                        val solidPanels = call.argument<Boolean>("solidPanels") ?: false
                        val textScalePercent = (call.argument<Number>("textScalePercent")?.toInt()) ?: 100
                        ExtraWidgetPrefs.save(this, bg, alpha, corner, accent, text, bgStyle, borderAlpha, frostedGlass, customPhotoPath, edgeLight, solidPanels, textScalePercent)
                        ExtraWidgetsUpdater.updateAll(this)
                        UtilityWidgetsUpdater.updateAll(this)
                        SplitFolderUpdater.updateAll(this)
                        FolderWidgetUpdater.updateAll(this)
                        MusicWidgetHelper.updateAll(this)
                        WidgetUpdater.updateAll(this)
                        MediaWidgetUpdater.updateAll(this)
                        result.success(true)
                    }
                    "getWidgetStyleOverride" -> {
                        val key = call.argument<String>("widgetKey") ?: ""
                        val cfg = ExtraWidgetPrefs.loadFor(this, key)
                        result.success(mapOf(
                            "enabled" to cfg.isCustomOverride,
                            "bgColor" to cfg.bgColor,
                            "alphaPercent" to cfg.alphaPercent,
                            "borderAlphaPercent" to cfg.borderAlphaPercent,
                            "cornerDp" to cfg.cornerDp,
                            "accentColor" to cfg.accentColor,
                            "textColor" to cfg.textColor,
                            "bgStyle" to cfg.bgStyle,
                            "frostedGlass" to cfg.frostedGlass,
                            "customPhotoPath" to cfg.customPhotoPath,
                            "edgeLight" to cfg.edgeLight,
                            "solidPanels" to cfg.solidPanels,
                            "textScalePercent" to cfg.textScalePercent
                        ))
                    }
                    "saveWidgetStyleOverride" -> {
                        val key = call.argument<String>("widgetKey") ?: ""
                        val enabled = call.argument<Boolean>("enabled") ?: false
                        val alpha = (call.argument<Number>("alphaPercent")?.toInt()) ?: 88
                        val borderAlpha = (call.argument<Number>("borderAlphaPercent")?.toInt()) ?: 10
                        val corner = (call.argument<Number>("cornerDp")?.toInt()) ?: 24
                        val accent = call.argument<Number>("accentColor")?.toInt()
                        val bgColor = call.argument<Number>("bgColor")?.toInt()
                        val textColor = call.argument<Number>("textColor")?.toInt()
                        val bgStyle = call.argument<String>("bgStyle")
                        val frosted = call.argument<Boolean>("frostedGlass")
                        val customPhotoPath = call.argument<String>("customPhotoPath")
                        val edgeLight = call.argument<Boolean>("edgeLight")
                        val solidPanels = call.argument<Boolean>("solidPanels")
                        val textScalePercent = call.argument<Number>("textScalePercent")?.toInt()
                        if (enabled) {
                            ExtraWidgetPrefs.saveFor(this, key, true, alpha, borderAlpha, corner, accent, bgColor, textColor, bgStyle, frosted, customPhotoPath, edgeLight, solidPanels, textScalePercent)
                        } else {
                            ExtraWidgetPrefs.clearFor(this, key)
                        }
                        ExtraWidgetsUpdater.updateAll(this)
                        UtilityWidgetsUpdater.updateAll(this)
                        SplitFolderUpdater.updateAll(this)
                        FolderWidgetUpdater.updateAll(this)
                        MusicWidgetHelper.updateAll(this)
                        WidgetUpdater.updateAll(this)
                        result.success(true)
                    }
                    "getWidgetCustomPrefs" -> {
                        val c = WidgetCustomPrefs.load(this)
                        result.success(mapOf(
                            "weatherCity" to c.weatherCity,
                            "weatherLat" to c.weatherLat,
                            "weatherLon" to c.weatherLon,
                            "aiPillPrompt" to c.aiPillPrompt,
                            "progressShowYear" to c.progressShowYear,
                            "progressShowDay" to c.progressShowDay,
                            "dicePool" to c.dicePool,
                            "sleepDefaultMins" to c.sleepDefaultMins
                        ))
                    }
                    "saveWidgetCustomPrefs" -> {
                        val city = call.argument<String>("weatherCity") ?: "Бишкек"
                        val lat = (call.argument<Number>("weatherLat")?.toDouble()) ?: 42.8746
                        val lon = (call.argument<Number>("weatherLon")?.toDouble()) ?: 74.5698
                        val prompt = call.argument<String>("aiPillPrompt") ?: "Спросить ИИ-ассистента..."
                        val showYear = call.argument<Boolean>("progressShowYear") ?: true
                        val showDay = call.argument<Boolean>("progressShowDay") ?: true
                        val dicePool = call.argument<String>("dicePool") ?: "all"
                        val sleepDef = (call.argument<Number>("sleepDefaultMins")?.toInt()) ?: 15
                        WidgetCustomPrefs.save(this, city, lat, lon, prompt, showYear, showDay, dicePool, sleepDef)
                        UtilityWidgetsUpdater.updateAll(this)
                        UtilityWidgetsUpdater.refreshWeather(this)
                        result.success(true)
                    }
                    "refreshWeatherWidget" -> {
                        UtilityWidgetsUpdater.refreshWeather(this)
                        result.success(true)
                    }
                    "pickJsonFile" -> {
                        if (pendingJsonResult != null) {
                            result.error("BUSY", "Выбор файла уже открыт", null)
                            return@setMethodCallHandler
                        }
                        pendingJsonResult = result
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                        @Suppress("DEPRECATION")
                        startActivityForResult(intent, reqPickJson)
                    }
                    "getMusicWidgetPrefs" -> {
                        val s = MusicWidgetPrefs.load(this)
                        result.success(mapOf(
                            "bgColor" to s.bgColor,
                            "borderColor" to s.borderColor,
                            "cornerDp" to s.cornerDp,
                            "showArtist" to s.showArtist,
                            "showCornerBadge" to s.showCornerBadge,
                            "textColor" to s.textColor,
                            "subTextColor" to s.subTextColor,
                            "bgStyle" to s.bgStyle
                        ))
                    }
                    "saveMusicWidgetPrefs" -> {
                        val bg = (call.argument<Number>("bgColor")?.toInt()) ?: 0x3814161D.toInt()
                        val border = (call.argument<Number>("borderColor")?.toInt()) ?: 0x38FFFFFF.toInt()
                        val corner = (call.argument<Number>("cornerDp")?.toInt()) ?: 26
                        val showArtist = call.argument<Boolean>("showArtist") ?: true
                        val showBadge = call.argument<Boolean>("showCornerBadge") ?: true
                        val text = (call.argument<Number>("textColor")?.toInt()) ?: 0xFFFFFFFF.toInt()
                        val sub = (call.argument<Number>("subTextColor")?.toInt()) ?: 0xBFFFFFFF.toInt()
                        val bgStyle = call.argument<String>("bgStyle") ?: "none"
                        MusicWidgetPrefs.save(this, bg, border, corner, showArtist, showBadge, text, sub, bgStyle)
                        MusicWidgetHelper.updateAll(this)
                        result.success(true)
                    }
                    "resetMusicWidgetPrefs" -> {
                        MusicWidgetPrefs.reset(this)
                        MusicWidgetHelper.updateAll(this)
                        result.success(true)
                    }
                    "isNotificationAccessEnabled" -> {
                        result.success(MusicWidgetHelper.isNotificationAccessEnabled(this))
                    }
                    "openNotificationAccessSettings" -> {
                        MusicWidgetHelper.openNotificationAccessSettings(this)
                        result.success(true)
                    }
                    "openMediaConfig" -> {
                        startActivity(Intent(this, MediaConfigActivity::class.java))
                        result.success(true)
                    }
                    "getDeviceThermalInfo" -> {
                        val bmIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                        val tempTenths = bmIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
                        val batteryTempC = if (tempTenths > 0) tempTenths / 10.0 else null
                        val level = bmIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                        val scale = bmIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else null

                        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                        val mi = ActivityManager.MemoryInfo()
                        am.getMemoryInfo(mi)
                        val totalMb = (mi.totalMem / (1024L * 1024L)).toInt()
                        val availMb = (mi.availMem / (1024L * 1024L)).toInt()
                        val usedMb = (totalMb - availMb).coerceAtLeast(0)

                        var cpuTempC: Double? = null
                        try {
                            val thermalDir = File("/sys/class/thermal")
                            if (thermalDir.exists() && thermalDir.canRead()) {
                                val zones = thermalDir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: emptyArray()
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
                                cpuTempC = best
                            }
                        } catch (_: Exception) {}

                        result.success(
                            mapOf(
                                "batteryTempC" to batteryTempC,
                                "cpuTempC" to cpuTempC,
                                "batteryPct" to batteryPct,
                                "ramUsedMb" to usedMb,
                                "ramTotalMb" to totalMb
                            )
                        )
                    }
                    "openExternalApp" -> {
                        val pkg = call.argument<String>("packageName") ?: ""
                        if (pkg.isEmpty()) {
                            result.success(false)
                            return@setMethodCallHandler
                        }
                        val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(launchIntent)
                            result.success(true)
                        } else {
                            result.success(false)
                        }
                    }
                    "hasBluetoothPermission" -> {
                        result.success(WidgetBatteryRings4x1.hasBtPermission(this))
                    }
                    "requestBluetoothPermission" -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (WidgetBatteryRings4x1.hasBtPermission(this)) {
                                WidgetBatteryRings4x1.updateAll(this)
                                result.success(true)
                            } else {
                                ActivityCompat.requestPermissions(
                                    this,
                                    arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                                    reqBtPerm
                                )
                                result.success(false)
                            }
                        } else {
                            WidgetBatteryRings4x1.updateAll(this)
                            result.success(true)
                        }
                    }
                    "getStackWidgetPrefs" -> {
                        val sc = StackWidgetPrefs.load(this)
                        val available = StackCardRegistry.allMeta().map {
                            mapOf("id" to it.id, "title" to it.title, "subtitle" to it.subtitle)
                        }
                        result.success(mapOf(
                            "cards" to sc.cards,
                            "switchMode" to sc.switchMode,
                            "hideControls" to sc.hideControls,
                            "looping" to sc.looping,
                            "transition" to sc.transition,
                            "availableCards" to available
                        ))
                    }
                    "saveStackWidgetPrefs" -> {
                        val rawCards = call.argument<List<Any>>("cards")
                        val cards = rawCards?.mapNotNull { it as? String } ?: StackCardRegistry.defaultOrder()
                        val mode = call.argument<String>("switchMode") ?: StackWidgetPrefs.MODE_ARROWS
                        val hide = call.argument<Boolean>("hideControls") ?: false
                        val loop = call.argument<Boolean>("looping") ?: true
                        val trans = call.argument<String>("transition") ?: StackWidgetPrefs.TRANS_SLIDE_FADE
                        StackWidgetPrefs.save(this, cards, mode, hide, loop, trans)
                        StackWidgetEngine.updateAll(this)
            CustomWidgetEngine.updateAll(this)
                        result.success(true)
                    }
                    "getStackInstances" -> {
                        try {
                            val mgr = AppWidgetManager.getInstance(this)
                            val list = mutableListOf<Map<String, Any>>()
                            val specs = listOf(
                                Triple(WidgetStack4x2::class.java, "4×2", "4x2"),
                                Triple(WidgetStack4x1::class.java, "4×1", "4x1"),
                                Triple(WidgetStack2x2::class.java, "2×2", "2x2")
                            )
                            for ((cls, label, _) in specs) {
                                val ids = mgr.getAppWidgetIds(ComponentName(this, cls))
                                for (id in ids) {
                                    val c = StackWidgetPrefs.loadFor(this, id)
                                    list.add(mapOf(
                                        "id" to id,
                                        "size" to label,
                                        "title" to c.title,
                                        "cardsCount" to c.cards.size,
                                        "bgStyle" to c.bgStyle,
                                        "useCustomStyle" to c.useCustomStyle
                                    ))
                                }
                            }
                            result.success(list)
                        } catch (e: Exception) {
                            result.success(emptyList<Map<String, Any>>())
                        }
                    }
                    "openStackConfig" -> {
                        val wid = call.argument<Int>("widgetId") ?: AppWidgetManager.INVALID_APPWIDGET_ID
                        if (wid > 0) {
                            val intent = Intent(this, StackConfigActivity::class.java).apply {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
                            }
                            startActivity(intent)
                            result.success(true)
                        } else {
                            result.success(false)
                        }
                    }
                    "saveCustomWidgetMod" -> {
                        try {
                            val modId = call.argument<String>("id")?.trim().orEmpty()
                            val modName = call.argument<String>("name")?.trim().orEmpty().ifEmpty { modId }
                            if (modId.isEmpty()) {
                                result.success(false)
                            } else {
                                val cfg = CustomWidgetPrefs.Config(
                                    modId = modId,
                                    title = call.argument<String>("title") ?: "",
                                    text = call.argument<String>("text") ?: modName,
                                    subtitle = call.argument<String>("subtitle") ?: "",
                                    align = call.argument<String>("align") ?: CustomWidgetPrefs.ALIGN_CENTER,
                                    textSp = (call.argument<Int>("textSp") ?: 22).coerceIn(12, 48),
                                    bold = call.argument<Boolean>("bold") ?: true,
                                    tapPackage = call.argument<String>("tapPackage") ?: "",
                                    useCustomStyle = call.argument<Boolean>("useCustomStyle") ?: true,
                                    bgStyle = call.argument<String>("bgStyle") ?: "none",
                                    bgColor = call.argument<Int>("bgColor") ?: 0xFF131B2E.toInt(),
                                    alphaPercent = (call.argument<Int>("alphaPercent") ?: 88).coerceIn(0, 100),
                                    borderAlphaPercent = (call.argument<Int>("borderAlphaPercent") ?: 16).coerceIn(0, 100),
                                    cornerDp = (call.argument<Int>("cornerDp") ?: 24).coerceIn(0, 36),
                                    accentColor = call.argument<Int>("accentColor") ?: 0xFF60A5FA.toInt(),
                                    textColor = call.argument<Int>("textColor") ?: 0xFFFFFFFF.toInt(),
                                    frostedGlass = call.argument<Boolean>("frostedGlass") ?: true,
                                    edgeLight = call.argument<Boolean>("edgeLight") ?: true,
                                    solidPanels = call.argument<Boolean>("solidPanels") ?: false,
                                    textScalePercent = (call.argument<Int>("textScalePercent") ?: 100).coerceIn(75, 140)
                                )
                                CustomWidgetPrefs.saveMod(this, CustomWidgetPrefs.ModEntry(modId, modName, cfg))
                                CustomWidgetEngine.updateForModId(this, modId, cfg)
                                result.success(true)
                            }
                        } catch (e: Exception) {
                            result.success(false)
                        }
                    }
                    "deleteCustomWidgetMod" -> {
                        val modId = call.argument<String>("id")?.trim().orEmpty()
                        if (modId.isNotEmpty()) {
                            CustomWidgetPrefs.deleteMod(this, modId)
                            result.success(true)
                        } else {
                            result.success(false)
                        }
                    }
                    "getCustomWidgetInstances" -> {
                        try {
                            val mgr = AppWidgetManager.getInstance(this)
                            val list = mutableListOf<Map<String, Any>>()
                            val specs = listOf(
                                Triple(WidgetCustom2x2::class.java, "2×2", "2x2"),
                                Triple(WidgetCustom4x1::class.java, "4×1", "4x1"),
                                Triple(WidgetCustom4x2::class.java, "4×2", "4x2")
                            )
                            for ((cls, label, _) in specs) {
                                val ids = mgr.getAppWidgetIds(ComponentName(this, cls))
                                for (id in ids) {
                                    val c = CustomWidgetPrefs.loadFor(this, id)
                                    list.add(mapOf(
                                        "id" to id,
                                        "size" to label,
                                        "modId" to c.modId,
                                        "text" to c.text,
                                        "bgStyle" to c.bgStyle
                                    ))
                                }
                            }
                            result.success(list)
                        } catch (e: Exception) {
                            result.success(emptyList<Map<String, Any>>())
                        }
                    }
                    "openCustomWidgetConfig" -> {
                        val wid = call.argument<Int>("widgetId") ?: AppWidgetManager.INVALID_APPWIDGET_ID
                        if (wid > 0) {
                            val intent = Intent(this, CustomWidgetConfigActivity::class.java).apply {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
                            }
                            startActivity(intent)
                            result.success(true)
                        } else {
                            result.success(false)
                        }
                    }
                    else -> result.notImplemented()
                }
            }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == reqPickFont) {
            val res = pendingFontResult ?: return
            pendingFontResult = null
            if (resultCode != Activity.RESULT_OK || data?.data == null) {
                res.success(null)
                return
            }
            val uri: Uri = data.data!!
            val name = queryFileName(uri) ?: "custom_font.ttf"
            if (!name.lowercase().endsWith(".ttf") && !name.lowercase().endsWith(".otf")) {
                res.error("INVALID_EXT", "Выберите файл .ttf или .otf", null)
                return
            }
            try {
                val outFile = File(filesDir, "custom_user_font.ttf")
                val validationError = copyValidatedFont(uri, outFile)
                if (validationError != null) {
                    res.error("INVALID_FILE", validationError, null)
                    return
                }
                res.success(mapOf("path" to outFile.absolutePath, "name" to name))
            } catch (e: Exception) {
                res.error("READ_ERR", e.message ?: "Ошибка чтения файла", null)
            }
        } else if (requestCode == reqPickJson) {
            val res = pendingJsonResult ?: return
            pendingJsonResult = null
            if (resultCode != Activity.RESULT_OK || data?.data == null) {
                res.success(null)
                return
            }
            try {
                val text = contentResolver.openInputStream(data.data!!)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                res.success(text)
            } catch (e: Exception) {
                res.error("READ_ERR", e.message ?: "Ошибка чтения файла", null)
            }
        } else if (requestCode == reqSaveText) {
            val res = pendingSaveResult ?: return
            val content = pendingSaveContent
            pendingSaveResult = null
            pendingSaveContent = ""
            if (resultCode != Activity.RESULT_OK || data?.data == null) {
                res.success(false)
                return
            }
            try {
                contentResolver.openOutputStream(data.data!!)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
                res.success(true)
            } catch (e: Exception) {
                res.error("WRITE_ERR", e.message ?: "Ошибка записи файла", null)
            }
        }
    }

    private fun copyValidatedFont(uri: Uri, outFile: File): String? {
        val tempFile = File(outFile.parentFile, "${outFile.name}.tmp")
        try {
            val input = contentResolver.openInputStream(uri) ?: return "Не удалось открыть файл"
            input.use { src ->
                tempFile.outputStream().use { dst ->
                    src.copyTo(dst)
                }
            }
            if (tempFile.length() > maxFontBytes) {
                tempFile.delete()
                return "Файл шрифта превышает допустимый размер (10 МБ)"
            }
            DataInputStream(BufferedInputStream(FileInputStream(tempFile))).use { dis ->
                val magic = try {
                    dis.readInt()
                } catch (_: Exception) {
                    tempFile.delete()
                    return "Файл шрифта повреждён"
                }
                if (magic !in allowedFontMagic) {
                    tempFile.delete()
                    return "Недопустимый формат файла шрифта"
                }
            }
            if (outFile.exists()) outFile.delete()
            if (!tempFile.renameTo(outFile)) {
                tempFile.delete()
                return "Не удалось сохранить файл шрифта"
            }
            return null
        } catch (e: Exception) {
            tempFile.delete()
            return e.message ?: "Ошибка чтения файла"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == reqBtPerm) {
            WidgetBatteryRings4x1.updateAll(this)
            StackWidgetEngine.updateAll(this)
        }
    }

    private fun queryFileName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }
}
