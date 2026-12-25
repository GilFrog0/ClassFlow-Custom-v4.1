package com.classflow.classflow.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class FolderAppEntry(
    val packageName: String,
    val label: String
)

data class FolderConfig(
    val title: String = "",
    val rows: Int = 3,
    val cols: Int = 3,
    val showLabels: Boolean = false,
    val alphaPercent: Int = 78,
    val cornerDp: Int = 32,
    val bgColor: Int = 0xFF202126.toInt(),
    val useThemeStyle: Boolean = false,
    val packages: List<String> = emptyList(),
    // v4.7 extended One UI popup & widget customization
    val bgStyle: String = "none",
    val strokeAlpha: Int = 10,
    val dimPercent: Int = 74,
    val overlayCols: Int = 3,
    val iconSizeDp: Int = 56,
    val iconShape: String = "squircle", // squircle | circle | square | system
    val showTitle: Boolean = true,
    val titleColor: Int = Color.WHITE,
    val sortMode: String = "manual", // manual | az
    val splitCount: Int = 2 // used by multi-zone split widgets (2 or 4)
)

object FolderStore {
    private const val PREFS = "classflow_folder_widgets"
    private const val KEY_PREFIX = "folder_cfg_"

    /** Deterministic independent folder ID for split-widget slots. */
    fun slotFolderId(widgetId: Int, slotIndex: Int): Int {
        return 100000 + widgetId * 10 + slotIndex.coerceIn(0, 9)
    }

    fun load(context: Context, folderId: Int): FolderConfig {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PREFIX + folderId, null)
            ?: return FolderConfig()
        return parse(raw)
    }

    fun save(context: Context, folderId: Int, cfg: FolderConfig) {
        val obj = JSONObject().apply {
            put("title", cfg.title)
            put("rows", cfg.rows.coerceIn(1, 5))
            put("cols", cfg.cols.coerceIn(1, 5))
            put("showLabels", cfg.showLabels)
            put("alphaPercent", cfg.alphaPercent.coerceIn(0, 100))
            put("cornerDp", cfg.cornerDp.coerceIn(0, 48))
            put("bgColor", cfg.bgColor)
            put("useThemeStyle", cfg.useThemeStyle)
            put("bgStyle", cfg.bgStyle)
            put("strokeAlpha", cfg.strokeAlpha.coerceIn(0, 100))
            put("dimPercent", cfg.dimPercent.coerceIn(0, 95))
            put("overlayCols", cfg.overlayCols.coerceIn(2, 5))
            put("iconSizeDp", cfg.iconSizeDp.coerceIn(40, 72))
            put("iconShape", cfg.iconShape)
            put("showTitle", cfg.showTitle)
            put("titleColor", cfg.titleColor)
            put("sortMode", cfg.sortMode)
            put("splitCount", if (cfg.splitCount >= 4) 4 else 2)
            val arr = JSONArray()
            cfg.packages.forEach { arr.put(it) }
            put("packages", arr)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PREFIX + folderId, obj.toString())
            .apply()
    }

    fun listActiveIds(context: Context): List<Map<String, Any>> {
        val mgr = AppWidgetManager.getInstance(context)
        val res = mutableListOf<Map<String, Any>>()

        fun addFolder(id: Int, kind: String, labelPrefix: String = "", parentId: Int = 0, isContainer: Boolean = false) {
            val c = load(context, id)
            val t = c.title.ifBlank { labelPrefix }
            res.add(
                mapOf(
                    "id" to id,
                    "kind" to kind,
                    "title" to t,
                    "rows" to c.rows,
                    "cols" to c.cols,
                    "count" to c.packages.size,
                    "parentId" to parentId,
                    "isContainer" to isContainer
                )
            )
        }

        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetFolder2x2::class.java))) {
            addFolder(id, "2×2")
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetFolder3x3::class.java))) {
            addFolder(id, "3×3")
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder2x1::class.java))) {
            addFolder(id, "2×1", "Весь виджет 2×1", parentId = id, isContainer = true)
            addFolder(slotFolderId(id, 0), "2×1 Л", "Левая папка", parentId = id)
            addFolder(slotFolderId(id, 1), "2×1 П", "Правая папка", parentId = id)
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder4x1::class.java))) {
            addFolder(id, "4×1", "Весь виджет 4×1", parentId = id, isContainer = true)
            val count = 4
            for (s in 0 until count) {
                addFolder(slotFolderId(id, s), "4×1 #${s + 1}", "Папка ${s + 1}", parentId = id)
            }
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder2x2::class.java))) {
            addFolder(id, "2×2", "Весь виджет 2×2", parentId = id, isContainer = true)
            val count = 4
            for (s in 0 until count) {
                addFolder(slotFolderId(id, s), "2×2 #${s + 1}", "Папка ${s + 1}", parentId = id)
            }
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder4x2::class.java))) {
            addFolder(id, "4×2", "Весь виджет 4×2", parentId = id, isContainer = true)
            val count = 4
            for (s in 0 until count) {
                addFolder(slotFolderId(id, s), "4×2 #${s + 1}", "Папка ${s + 1}", parentId = id)
            }
        }
        return res
    }

    fun delete(context: Context, folderId: Int) {
        val edit = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        edit.remove(KEY_PREFIX + folderId)
        for (s in 0..3) {
            edit.remove(KEY_PREFIX + slotFolderId(folderId, s))
        }
        edit.apply()
    }

    private fun parse(raw: String): FolderConfig {
        return try {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("packages") ?: JSONArray()
            val pkgs = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val p = arr.optString(i, "")
                if (p.isNotBlank()) pkgs.add(p)
            }
            FolderConfig(
                title = obj.optString("title", ""),
                rows = obj.optInt("rows", 3).coerceIn(1, 5),
                cols = obj.optInt("cols", 3).coerceIn(1, 5),
                showLabels = obj.optBoolean("showLabels", false),
                alphaPercent = obj.optInt("alphaPercent", 78).coerceIn(0, 100),
                cornerDp = obj.optInt("cornerDp", 32).coerceIn(0, 48),
                bgColor = obj.optInt("bgColor", 0xFF202126.toInt()),
                useThemeStyle = obj.optBoolean("useThemeStyle", false),
                packages = pkgs,
                bgStyle = obj.optString("bgStyle", "none"),
                strokeAlpha = obj.optInt("strokeAlpha", 10).coerceIn(0, 100),
                dimPercent = obj.optInt("dimPercent", 74).coerceIn(0, 95),
                overlayCols = obj.optInt("overlayCols", 3).coerceIn(2, 5),
                iconSizeDp = obj.optInt("iconSizeDp", 56).coerceIn(40, 72),
                iconShape = obj.optString("iconShape", "squircle"),
                showTitle = obj.optBoolean("showTitle", true),
                titleColor = obj.optInt("titleColor", Color.WHITE),
                sortMode = obj.optString("sortMode", "manual"),
                splitCount = if (obj.optInt("splitCount", 2) >= 4) 4 else 2
            )
        } catch (_: Exception) {
            FolderConfig()
        }
    }

    fun orderedPackages(context: Context, cfg: FolderConfig): List<String> {
        return if (cfg.sortMode == "az") {
            cfg.packages.sortedBy { appLabel(context, it).lowercase() }
        } else {
            cfg.packages
        }
    }

    fun queryLaunchableApps(context: Context): List<FolderAppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val list = pm.queryIntentActivities(intent, 0)
        val seen = HashSet<String>()
        val result = mutableListOf<FolderAppEntry>()
        for (ri in list) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (!seen.add(pkg)) continue
            val label = try {
                ri.loadLabel(pm).toString()
            } catch (_: Exception) {
                pkg
            }
            result.add(FolderAppEntry(pkg, label))
        }
        result.sortBy { it.label.lowercase() }
        return result
    }

    fun appLabel(context: Context, packageName: String): String {
        return try {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName.substringAfterLast('.')
        }
    }

    /** Crisp cached ARGB_8888 PNG app icon (144x144) for sharp rendering on One UI 7. */
    fun loadCachedIcon(context: Context, packageName: String, sizePx: Int = 144): Bitmap? {
        val dir = File(context.filesDir, "folder_icons_v2")
        if (!dir.exists()) dir.mkdirs()
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_") + "_${sizePx}.png"
        val file = File(dir, safeName)
        if (file.exists() && file.length() > 0L) {
            BitmapFactory.decodeFile(file.absolutePath)?.let { return it }
        }
        return try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = drawableToBitmap(drawable, sizePx)
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bmp
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    fun shapeIcon(src: Bitmap, shape: String): Bitmap {
        if (shape == "system") return src
        val w = src.width
        val h = src.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val path = Path()
        val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
        when (shape) {
            "circle" -> path.addOval(rect, Path.Direction.CW)
            "square" -> path.addRoundRect(rect, w * 0.14f, h * 0.14f, Path.Direction.CW)
            else -> path.addRoundRect(rect, w * 0.28f, h * 0.28f, Path.Direction.CW) // squircle-like
        }
        c.clipPath(path)
        c.drawBitmap(src, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        return out
    }

    fun createMoreIcon(sizePx: Int = 128, dotColor: Int = Color.WHITE): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 255, 255, 255)
        }
        c.drawCircle(sizePx / 2f, sizePx / 2f, sizePx * 0.44f, bgPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
        val r = sizePx * 0.082f
        val cy = sizePx / 2f
        val gap = sizePx * 0.22f
        c.drawCircle(sizePx / 2f - gap, cy, r, dotPaint)
        c.drawCircle(sizePx / 2f, cy, r, dotPaint)
        c.drawCircle(sizePx / 2f + gap, cy, r, dotPaint)
        return bmp
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bmp
    }
}
