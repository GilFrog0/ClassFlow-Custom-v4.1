package com.classflow.classflow.widget

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Persistence layer for JSON-driven custom simple widgets (2x2, 4x1, 4x2).
 *
 * Lets users add brand-new text/badge/shortcut widgets via JSON mods WITHOUT
 * rebuilding the APK: mods register into [loadLibrary], and each placed widget
 * instance (appWidgetId) can either bind to a saved mod or be edited directly
 * in [CustomWidgetConfigActivity].
 */
object CustomWidgetPrefs {
    private const val PREFS = "cat_widgets_custom"
    private const val KEY_LIB = "mod_library_json"

    const val ALIGN_LEFT = "left"
    const val ALIGN_CENTER = "center"
    const val ALIGN_RIGHT = "right"

    data class Config(
        val modId: String = "",
        val title: String = "",
        val text: String = "cat_widgets",
        val subtitle: String = "",
        val align: String = ALIGN_CENTER,
        val textSp: Int = 22,
        val bold: Boolean = true,
        val tapPackage: String = "",
        val useCustomStyle: Boolean = true,
        val bgStyle: String = "none",
        val bgColor: Int = 0xFF131B2E.toInt(),
        val alphaPercent: Int = 88,
        val borderAlphaPercent: Int = 16,
        val cornerDp: Int = 24,
        val accentColor: Int = 0xFF60A5FA.toInt(),
        val textColor: Int = 0xFFFFFFFF.toInt(),
        val frostedGlass: Boolean = true,
        val edgeLight: Boolean = true,
        val solidPanels: Boolean = false,
        val textScalePercent: Int = 100
    )

    data class ModEntry(
        val id: String,
        val name: String,
        val config: Config
    )

    private fun cleanAlign(raw: String?): String = when (raw?.lowercase(Locale.US)) {
        ALIGN_LEFT, "start" -> ALIGN_LEFT
        ALIGN_RIGHT, "end" -> ALIGN_RIGHT
        else -> ALIGN_CENTER
    }

    /** Resolves lightweight dynamic placeholders inside title/text/subtitle. */
    fun resolveTokens(context: Context, input: String): String {
        if (!input.contains("{")) return input
        var out = input
        val now = Date()
        if (out.contains("{time}")) {
            out = out.replace("{time}", SimpleDateFormat("HH:mm", Locale.US).format(now))
        }
        if (out.contains("{date}")) {
            out = out.replace("{date}", SimpleDateFormat("d MMM", Locale.forLanguageTag("ru")).format(now))
        }
        if (out.contains("{day}")) {
            val day = SimpleDateFormat("EEEE", Locale.forLanguageTag("ru")).format(now)
                .replaceFirstChar { it.uppercase() }
            out = out.replace("{day}", day)
        }
        if (out.contains("{battery}") || out.contains("{temp}")) {
            val bm = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val lvl = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = if (lvl >= 0 && scale > 0) (lvl * 100) / scale else 0
            val tenths = bm?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            val tempC = if (tenths > 0) String.format(Locale.US, "%.0f°C", tenths / 10.0) else "—"
            out = out.replace("{battery}", "$pct%").replace("{temp}", tempC)
        }
        return out
    }

    fun loadLibrary(context: Context): List<ModEntry> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LIB, null)
            ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<ModEntry>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                if (id.isEmpty()) continue
                val name = o.optString("name", id).ifBlank { id }
                list.add(
                    ModEntry(
                        id = id,
                        name = name,
                        config = fromJson(context, o)
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun saveMod(context: Context, entry: ModEntry) {
        val current = loadLibrary(context).filter { it.id != entry.id }.toMutableList()
        current.add(0, entry)
        persistLibrary(context, current)
    }

    fun deleteMod(context: Context, modId: String) {
        val current = loadLibrary(context).filter { it.id != modId }
        persistLibrary(context, current)
    }

    private fun persistLibrary(context: Context, list: List<ModEntry>) {
        val arr = JSONArray()
        for (e in list) {
            val o = toJson(e.config).apply {
                put("id", e.id)
                put("name", e.name)
            }
            arr.put(o)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_LIB, arr.toString())
            .apply()
    }

    fun loadFor(context: Context, widgetId: Int): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val extra = ExtraWidgetPrefs.loadFor(context, "custom")
        val fallback = Config(
            bgStyle = extra.bgStyle,
            bgColor = extra.bgColor,
            alphaPercent = extra.alphaPercent,
            borderAlphaPercent = extra.borderAlphaPercent,
            cornerDp = extra.cornerDp.coerceIn(0, 36),
            accentColor = extra.accentColor,
            textColor = extra.textColor,
            frostedGlass = extra.frostedGlass,
            edgeLight = extra.edgeLight,
            solidPanels = extra.solidPanels,
            textScalePercent = extra.textScalePercent
        )
        if (widgetId <= 0) {
            return loadLibrary(context).firstOrNull()?.config ?: fallback
        }
        val pre = "w_${widgetId}_"
        if (!p.getBoolean("${pre}exists", false)) {
            return loadLibrary(context).firstOrNull()?.config ?: fallback
        }
        return Config(
            modId = p.getString("${pre}modId", "") ?: "",
            title = p.getString("${pre}title", "") ?: "",
            text = p.getString("${pre}text", "cat_widgets") ?: "cat_widgets",
            subtitle = p.getString("${pre}subtitle", "") ?: "",
            align = cleanAlign(p.getString("${pre}align", ALIGN_CENTER)),
            textSp = p.getInt("${pre}textSp", 22).coerceIn(12, 48),
            bold = p.getBoolean("${pre}bold", true),
            tapPackage = p.getString("${pre}tapPackage", "") ?: "",
            useCustomStyle = p.getBoolean("${pre}useCustomStyle", true),
            bgStyle = p.getString("${pre}bgStyle", fallback.bgStyle) ?: fallback.bgStyle,
            bgColor = p.getInt("${pre}bgColor", fallback.bgColor),
            alphaPercent = p.getInt("${pre}alphaPercent", fallback.alphaPercent).coerceIn(0, 100),
            borderAlphaPercent = p.getInt("${pre}borderAlphaPercent", fallback.borderAlphaPercent).coerceIn(0, 100),
            cornerDp = p.getInt("${pre}cornerDp", fallback.cornerDp).coerceIn(0, 36),
            accentColor = p.getInt("${pre}accentColor", fallback.accentColor),
            textColor = p.getInt("${pre}textColor", fallback.textColor),
            frostedGlass = p.getBoolean("${pre}frostedGlass", fallback.frostedGlass),
            edgeLight = p.getBoolean("${pre}edgeLight", fallback.edgeLight),
            solidPanels = p.getBoolean("${pre}solidPanels", fallback.solidPanels),
            textScalePercent = p.getInt("${pre}textScalePercent", fallback.textScalePercent).coerceIn(75, 140)
        )
    }

    fun saveFor(context: Context, widgetId: Int, cfg: Config) {
        if (widgetId <= 0) return
        val pre = "w_${widgetId}_"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("${pre}exists", true)
            .putString("${pre}modId", cfg.modId)
            .putString("${pre}title", cfg.title.trim())
            .putString("${pre}text", cfg.text)
            .putString("${pre}subtitle", cfg.subtitle.trim())
            .putString("${pre}align", cleanAlign(cfg.align))
            .putInt("${pre}textSp", cfg.textSp.coerceIn(12, 48))
            .putBoolean("${pre}bold", cfg.bold)
            .putString("${pre}tapPackage", cfg.tapPackage.trim())
            .putBoolean("${pre}useCustomStyle", cfg.useCustomStyle)
            .putString("${pre}bgStyle", cfg.bgStyle.ifBlank { "none" })
            .putInt("${pre}bgColor", cfg.bgColor)
            .putInt("${pre}alphaPercent", cfg.alphaPercent.coerceIn(0, 100))
            .putInt("${pre}borderAlphaPercent", cfg.borderAlphaPercent.coerceIn(0, 100))
            .putInt("${pre}cornerDp", cfg.cornerDp.coerceIn(0, 36))
            .putInt("${pre}accentColor", cfg.accentColor)
            .putInt("${pre}textColor", cfg.textColor)
            .putBoolean("${pre}frostedGlass", cfg.frostedGlass)
            .putBoolean("${pre}edgeLight", cfg.edgeLight)
            .putBoolean("${pre}solidPanels", cfg.solidPanels)
            .putInt("${pre}textScalePercent", cfg.textScalePercent.coerceIn(75, 140))
            .apply()
    }

    fun clearInstance(context: Context, widgetId: Int) {
        val pre = "w_${widgetId}_"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("${pre}exists")
            .remove("${pre}modId")
            .remove("${pre}title")
            .remove("${pre}text")
            .remove("${pre}subtitle")
            .remove("${pre}align")
            .remove("${pre}textSp")
            .remove("${pre}bold")
            .remove("${pre}tapPackage")
            .remove("${pre}useCustomStyle")
            .remove("${pre}bgStyle")
            .remove("${pre}bgColor")
            .remove("${pre}alphaPercent")
            .remove("${pre}borderAlphaPercent")
            .remove("${pre}cornerDp")
            .remove("${pre}accentColor")
            .remove("${pre}textColor")
            .remove("${pre}frostedGlass")
            .remove("${pre}edgeLight")
            .remove("${pre}solidPanels")
            .remove("${pre}textScalePercent")
            .apply()
    }

    fun toStyleConfig(context: Context, cfg: Config): ExtraWidgetPrefs.Config {
        val global = ExtraWidgetPrefs.loadFor(context, "custom")
        if (!cfg.useCustomStyle) return global
        return global.copy(
            bgColor = cfg.bgColor,
            alphaPercent = cfg.alphaPercent,
            borderAlphaPercent = cfg.borderAlphaPercent,
            cornerDp = cfg.cornerDp.coerceIn(0, 36),
            accentColor = cfg.accentColor,
            textColor = cfg.textColor,
            bgStyle = cfg.bgStyle,
            frostedGlass = cfg.frostedGlass,
            edgeLight = cfg.edgeLight,
            solidPanels = cfg.solidPanels,
            textScalePercent = cfg.textScalePercent,
            isCustomOverride = true
        )
    }

    private fun toJson(c: Config): JSONObject = JSONObject().apply {
        put("modId", c.modId)
        put("title", c.title)
        put("text", c.text)
        put("subtitle", c.subtitle)
        put("align", c.align)
        put("textSp", c.textSp)
        put("bold", c.bold)
        put("tapPackage", c.tapPackage)
        put("useCustomStyle", c.useCustomStyle)
        put("bgStyle", c.bgStyle)
        put("bgColor", c.bgColor)
        put("alphaPercent", c.alphaPercent)
        put("borderAlphaPercent", c.borderAlphaPercent)
        put("cornerDp", c.cornerDp)
        put("accentColor", c.accentColor)
        put("textColor", c.textColor)
        put("frostedGlass", c.frostedGlass)
        put("edgeLight", c.edgeLight)
        put("solidPanels", c.solidPanels)
        put("textScalePercent", c.textScalePercent)
    }

    private fun fromJson(context: Context, o: JSONObject): Config {
        val base = ExtraWidgetPrefs.loadFor(context, "custom")
        return Config(
            modId = o.optString("modId", o.optString("id", "")),
            title = o.optString("title", ""),
            text = o.optString("text", "cat_widgets").ifEmpty { "cat_widgets" },
            subtitle = o.optString("subtitle", ""),
            align = cleanAlign(o.optString("align", ALIGN_CENTER)),
            textSp = o.optInt("textSp", 22).coerceIn(12, 48),
            bold = o.optBoolean("bold", true),
            tapPackage = o.optString("tapPackage", ""),
            useCustomStyle = o.optBoolean("useCustomStyle", true),
            bgStyle = o.optString("bgStyle", base.bgStyle),
            bgColor = o.optInt("bgColor", base.bgColor),
            alphaPercent = o.optInt("alphaPercent", base.alphaPercent).coerceIn(0, 100),
            borderAlphaPercent = o.optInt("borderAlphaPercent", base.borderAlphaPercent).coerceIn(0, 100),
            cornerDp = o.optInt("cornerDp", base.cornerDp).coerceIn(0, 36),
            accentColor = o.optInt("accentColor", base.accentColor),
            textColor = o.optInt("textColor", base.textColor),
            frostedGlass = o.optBoolean("frostedGlass", base.frostedGlass),
            edgeLight = o.optBoolean("edgeLight", base.edgeLight),
            solidPanels = o.optBoolean("solidPanels", base.solidPanels),
            textScalePercent = o.optInt("textScalePercent", base.textScalePercent).coerceIn(75, 140)
        )
    }
}
