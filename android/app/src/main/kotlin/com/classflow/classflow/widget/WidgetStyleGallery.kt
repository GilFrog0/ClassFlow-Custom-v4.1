package com.classflow.classflow.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.classflow.classflow.R
import java.io.File

object WidgetStyleGallery {
    data class StyleInfo(val key: String, val title: String)

    val styles: List<StyleInfo> = listOf(
        StyleInfo("neon_cyber", "Неон Кибер"),
        StyleInfo("liquid_glass", "Жидкое стекло"),
        StyleInfo("aurora", "Аврора"),
        StyleInfo("sakura_night", "Ночная сакура"),
        StyleInfo("sunset", "Закат"),
        StyleInfo("cosmic_nebula", "Космос"),
        StyleInfo("winter_frost", "Мороз"),
        StyleInfo("emerald_glow", "Изумруд"),
        StyleInfo("crimson_energy", "Багряный"),
        StyleInfo("obsidian_gold", "Чёрное золото"),
        StyleInfo("lavender_mist", "Лаванда"),
        StyleInfo("ocean_depth", "Океан"),
        StyleInfo("carbon_stealth", "Карбон"),
        StyleInfo("amber_glow", "Янтарь"),
        StyleInfo("mono_silver", "Монохром"),
        StyleInfo("indigo_silk", "Индиго-шёлк"),
        StyleInfo("midnight_pine", "Полночный лес"),
        StyleInfo("rain_bokeh", "Ночной боке"),
        StyleInfo("glacial_glass", "Лёд и стекло"),
        StyleInfo("solar_eclipse", "Затмение"),
        StyleInfo("volcanic_basalt", "Вулканический"),
        StyleInfo("burgundy_waves", "Бордовый шёлк"),
        StyleInfo("arctic_ocean", "Арктика"),
        StyleInfo("biolum_mist", "Биолюминесценция"),
        StyleInfo("copper_dunes", "Медные дюны")
    )

    val solidStyles: List<StyleInfo> = listOf(
        StyleInfo("solid_black", "Чёрный"),
        StyleInfo("solid_graphite", "Графит"),
        StyleInfo("solid_gray", "Серый"),
        StyleInfo("solid_white", "Белый"),
        StyleInfo("solid_pine", "Хвойный"),
        StyleInfo("solid_emerald", "Изумруд"),
        StyleInfo("solid_navy", "Тёмно-синий"),
        StyleInfo("solid_burgundy", "Бордовый"),
        StyleInfo("solid_brown", "Коричневый"),
        StyleInfo("solid_violet", "Фиолетовый"),
        StyleInfo("solid_slate", "Сланцевый"),
        StyleInfo("solid_light_gray", "Светло-серый")
    )

    val allStyles: List<StyleInfo> = styles + solidStyles

    fun solidColorFor(key: String?): Int? = when (key) {
        "solid_black" -> 0xFF111318.toInt()
        "solid_graphite" -> 0xFF262930.toInt()
        "solid_gray" -> 0xFF4B4E54.toInt()
        "solid_white" -> 0xFFF1F2F4.toInt()
        "solid_pine" -> 0xFF234031.toInt()
        "solid_emerald" -> 0xFF2F5D46.toInt()
        "solid_navy" -> 0xFF21344D.toInt()
        "solid_burgundy" -> 0xFF5B323C.toInt()
        "solid_brown" -> 0xFF554330.toInt()
        "solid_violet" -> 0xFF5C4973.toInt()
        "solid_slate" -> 0xFF425052.toInt()
        "solid_light_gray" -> 0xFFA9ADB0.toInt()
        else -> null
    }

    fun isLightSolid(key: String?): Boolean = key == "solid_white" || key == "solid_light_gray"

    fun readableTextColorFor(key: String?, fallback: Int): Int {
        if (!isLightSolid(key)) return fallback
        val lum = (Color.red(fallback) * 0.299 + Color.green(fallback) * 0.587 + Color.blue(fallback) * 0.114)
        return if (lum > 180) 0xFF111827.toInt() else fallback
    }

    fun drawableFor(key: String?): Int? {
        if (key.isNullOrBlank() || key == "none") return null
        return when (key) {
            "neon_cyber" -> R.drawable.cf_bg_neon_cyber
            "liquid_glass" -> R.drawable.cf_bg_liquid_glass
            "aurora" -> R.drawable.cf_bg_aurora
            "sakura_night" -> R.drawable.cf_bg_sakura_night
            "sunset" -> R.drawable.cf_bg_sunset
            "cosmic_nebula" -> R.drawable.cf_bg_cosmic_nebula
            "winter_frost" -> R.drawable.cf_bg_winter_frost
            "emerald_glow" -> R.drawable.cf_bg_emerald_glow
            "crimson_energy" -> R.drawable.cf_bg_crimson_energy
            "obsidian_gold" -> R.drawable.cf_bg_obsidian_gold
            "lavender_mist" -> R.drawable.cf_bg_lavender_mist
            "ocean_depth" -> R.drawable.cf_bg_ocean_depth
            "carbon_stealth" -> R.drawable.cf_bg_carbon_stealth
            "amber_glow" -> R.drawable.cf_bg_amber_glow
            "mono_silver" -> R.drawable.cf_bg_mono_silver
            "indigo_silk" -> R.drawable.cf_bg_indigo_silk
            "midnight_pine" -> R.drawable.cf_bg_midnight_pine
            "rain_bokeh" -> R.drawable.cf_bg_rain_bokeh
            "glacial_glass" -> R.drawable.cf_bg_glacial_glass
            "solar_eclipse" -> R.drawable.cf_bg_solar_eclipse
            "volcanic_basalt" -> R.drawable.cf_bg_volcanic_basalt
            "burgundy_waves" -> R.drawable.cf_bg_burgundy_waves
            "arctic_ocean" -> R.drawable.cf_bg_arctic_ocean
            "biolum_mist" -> R.drawable.cf_bg_biolum_mist
            "copper_dunes" -> R.drawable.cf_bg_copper_dunes
            else -> null
        }
    }

    @Volatile
    private var cachedNoise: Bitmap? = null

    private fun getFrostedNoise(): Bitmap {
        cachedNoise?.let { if (!it.isRecycled) return it }
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        var seed = 0x5A17C39B
        val pixels = IntArray(size * size)
        for (i in pixels.indices) {
            seed = seed * 1664525 + 1013904223
            val v = (seed ushr 24) and 0xFF
            val bright = if (v > 128) 255 else 0
            val a = ((v and 0x3F) * 16) / 63
            pixels[i] = (a shl 24) or (bright shl 16) or (bright shl 8) or bright
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        cachedNoise = bmp
        return bmp
    }

    /** Liquid Glass double 1px specular rim + subtle micro-grain (zero live blur). */
    fun drawFrostedOverlay(canvas: Canvas, rect: RectF, radiusPx: Float, strokePx: Float = 1.2f) {
        val h = rect.height()
        val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    Color.argb(50, 255, 255, 255),
                    Color.argb(14, 255, 255, 255),
                    Color.argb(6, 255, 255, 255),
                    Color.argb(30, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.34f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, sheen)

        val noiseShader = BitmapShader(getFrostedNoise(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = noiseShader
            alpha = 195
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, grainPaint)

        // Outer 1px specular highlight (top edge)
        val outerHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.top + h * 0.58f,
                Color.argb(92, 255, 255, 255),
                Color.argb(0, 255, 255, 255),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, outerHighlight)

        // Inner 1px secondary specular bevel (Liquid Glass token)
        val inset = strokePx + 1.5f
        val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        val innerHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (strokePx * 0.85f).coerceAtLeast(0.9f)
            shader = LinearGradient(
                innerRect.left, innerRect.top, innerRect.right, innerRect.bottom,
                intArrayOf(
                    Color.argb(42, 255, 255, 255),
                    Color.argb(0, 255, 255, 255),
                    Color.argb(26, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(innerRect, (radiusPx - inset).coerceAtLeast(2f), (radiusPx - inset).coerceAtLeast(2f), innerHighlight)
    }

    /** Optional adaptive accent Edge Light rim around a widget. */
    fun drawEdgeLight(canvas: Canvas, rect: RectF, radiusPx: Float, accentColor: Int, strokePx: Float) {
        val r = Color.red(accentColor)
        val g = Color.green(accentColor)
        val b = Color.blue(accentColor)
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (strokePx * 1.6f).coerceAtLeast(1.8f)
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    Color.argb(170, r, g, b),
                    Color.argb(38, r, g, b),
                    Color.argb(120, r, g, b)
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, rim)
    }

    private fun decodeCustomPhoto(path: String, reqW: Int, reqH: Int): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > reqW * 2 && bounds.outHeight / sample > reqH * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        } catch (_: Exception) {
            null
        }
    }

    /** Return a mutable copy with frosted overlay applied when enabled. */
    fun applyFrostedIfNeeded(context: Context, src: Bitmap, cornerDp: Float): Bitmap {
        val cfg = ExtraWidgetPrefs.load(context)
        if (!cfg.frostedGlass && !cfg.edgeLight) return src
        val out = if (src.isMutable) src else src.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(out)
        val d = context.resources.displayMetrics.density
        val stroke = (0.9f * d).coerceAtLeast(1f)
        val rect = RectF(stroke / 2f, stroke / 2f, out.width - stroke / 2f, out.height - stroke / 2f)
        val maxR = minOf(out.width, out.height) * 0.22f
        val safeR = minOf(cornerDp.coerceIn(8f, 26f) * d, maxR)
        if (cfg.frostedGlass && !cfg.solidPanels) {
            drawFrostedOverlay(c, rect, safeR, stroke)
        }
        if (cfg.edgeLight) {
            drawEdgeLight(c, rect, safeR, cfg.accentColor, stroke)
        }
        return out
    }

    fun render(
        context: Context,
        bgStyle: String?,
        widthDp: Float,
        heightDp: Float,
        cornerDp: Int,
        fallbackBgColor: Int,
        borderColor: Int,
        alphaPercent: Int = 96,
        frosted: Boolean = false,
        customPhotoPath: String = "",
        edgeLight: Boolean = false,
        accentColor: Int = 0xFF3B82F6.toInt(),
        solidPanels: Boolean = false
    ): Bitmap {
        val dm = context.resources.displayMetrics
        val w = (widthDp * dm.density).toInt().coerceIn(120, 640)
        val h = (heightDp * dm.density).toInt().coerceIn(80, 420)
        val r = minOf(cornerDp.coerceIn(0, 26) * dm.density, minOf(w, h) * 0.22f)
        val stroke = (0.85f * dm.density).coerceAtLeast(1f)

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(stroke / 2f, stroke / 2f, w - stroke / 2f, h - stroke / 2f)

        var drewImage = false
        if (!solidPanels && customPhotoPath.isNotBlank()) {
            val src = decodeCustomPhoto(customPhotoPath, w, h)
            if (src != null) {
                val scale = maxOf(w.toFloat() / src.width.toFloat(), h.toFloat() / src.height.toFloat())
                val dx = (w - src.width * scale) * 0.5f
                val dy = (h - src.height * scale) * 0.5f
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate(dx, dy)
                }
                val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                    setLocalMatrix(matrix)
                }
                val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.shader = shader
                    alpha = ((alphaPercent.coerceIn(20, 100) * 255) / 100)
                }
                canvas.drawRoundRect(rect, r, r, imgPaint)
                val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44000000 }
                canvas.drawRoundRect(rect, r, r, scrim)
                src.recycle()
                drewImage = true
            }
        }

        if (!solidPanels && !drewImage) {
            val resId = drawableFor(bgStyle)
            if (resId != null) {
                try {
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = 1
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    val src = BitmapFactory.decodeResource(context.resources, resId, opts)
                    if (src != null) {
                        val scale = maxOf(w.toFloat() / src.width.toFloat(), h.toFloat() / src.height.toFloat())
                        val dx = (w - src.width * scale) * 0.5f
                        val dy = (h - src.height * scale) * 0.5f
                        val matrix = Matrix().apply {
                            setScale(scale, scale)
                            postTranslate(dx, dy)
                        }
                        val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                            setLocalMatrix(matrix)
                        }
                        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            this.shader = shader
                            alpha = ((alphaPercent.coerceIn(20, 100) * 255) / 100)
                        }
                        canvas.drawRoundRect(rect, r, r, imgPaint)
                        val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33000000 }
                        canvas.drawRoundRect(rect, r, r, scrim)
                        src.recycle()
                        drewImage = true
                    }
                } catch (_: Exception) {}
            }
        }

        if (!drewImage) {
            val solid = solidColorFor(bgStyle)
            val baseColor = solid ?: fallbackBgColor
            val alpha = if (solidPanels) 255 else if (solid != null) ((alphaPercent.coerceIn(0, 100) * 255) / 100) else Color.alpha(baseColor)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(alpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
            }
            canvas.drawRoundRect(rect, r, r, fill)
        }

        if (frosted && !solidPanels) {
            drawFrostedOverlay(canvas, rect, r, stroke)
        }

        if (edgeLight) {
            drawEdgeLight(canvas, rect, r, accentColor, stroke)
        } else if (Color.alpha(borderColor) > 0) {
            val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                color = borderColor
            }
            canvas.drawRoundRect(rect, r, r, rim)
        }
        return out
    }
}
