package com.classflow.classflow.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.classflow.classflow.R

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
        StyleInfo("mono_silver", "Монохром")
    )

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
            val a = ((v and 0x3F) * 16) / 63 // subtle 0..16 alpha matte grain
            pixels[i] = (a shl 24) or (bright shl 16) or (bright shl 8) or bright
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        cachedNoise = bmp
        return bmp
    }

    /** Reusable matte frosted-glass overlay (diagonal sheen, cached micro-grain, top specular edge). */
    fun drawFrostedOverlay(canvas: Canvas, rect: RectF, radiusPx: Float, strokePx: Float = 1.2f) {
        val w = rect.width()
        val h = rect.height()
        val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(
                    android.graphics.Color.argb(46, 255, 255, 255),
                    android.graphics.Color.argb(14, 255, 255, 255),
                    android.graphics.Color.argb(8, 255, 255, 255),
                    android.graphics.Color.argb(26, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, sheen)

        val noiseShader = BitmapShader(getFrostedNoise(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = noiseShader
            alpha = 210
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, grainPaint)

        val topHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            shader = android.graphics.LinearGradient(
                rect.left, rect.top, rect.left, rect.top + h * 0.55f,
                android.graphics.Color.argb(64, 255, 255, 255),
                android.graphics.Color.argb(0, 255, 255, 255),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, topHighlight)
    }

    /** Return a mutable copy with frosted overlay applied when enabled. */
    fun applyFrostedIfNeeded(context: Context, src: Bitmap, cornerDp: Float): Bitmap {
        if (!ExtraWidgetPrefs.load(context).frostedGlass) return src
        val out = if (src.isMutable) src else src.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(out)
        val d = context.resources.displayMetrics.density
        val rect = RectF(0f, 0f, out.width.toFloat(), out.height.toFloat())
        drawFrostedOverlay(c, rect, cornerDp * d, (0.85f * d).coerceAtLeast(1f))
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
        frosted: Boolean = false
    ): Bitmap {
        val dm = context.resources.displayMetrics
        val w = (widthDp * dm.density).toInt().coerceIn(120, 640)
        val h = (heightDp * dm.density).toInt().coerceIn(80, 420)
        val r = cornerDp * dm.density
        val stroke = (0.85f * dm.density).coerceAtLeast(1f)

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(stroke / 2f, stroke / 2f, w - stroke / 2f, h - stroke / 2f)

        val resId = drawableFor(bgStyle)
        var drewImage = false
        if (resId != null) {
            try {
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = 1
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val src = BitmapFactory.decodeResource(context.resources, resId, opts)
                if (src != null) {
                    // Center-crop scale to fill widget rect cleanly with zero stretching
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
                    // Gentle dark scrim so white text stays crisp on every style
                    val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0x33000000
                    }
                    canvas.drawRoundRect(rect, r, r, scrim)
                    src.recycle()
                    drewImage = true
                }
            } catch (_: Exception) {}
        }

        if (!drewImage) {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = fallbackBgColor
            }
            canvas.drawRoundRect(rect, r, r, fill)
        }

        if (frosted) {
            drawFrostedOverlay(canvas, rect, r, stroke)
        }

        if (android.graphics.Color.alpha(borderColor) > 0) {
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
