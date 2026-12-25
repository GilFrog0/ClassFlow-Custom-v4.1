package com.classflow.classflow.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Lightweight particle backdrop for keyboard themes: snow, leaves, rain. */
class KeyboardParticleView(context: Context) : View(context) {
    private data class Particle(
        var x: Float,
        var y: Float,
        var speedY: Float,
        var speedX: Float,
        var size: Float,
        var angle: Float,
        var spin: Float,
        var alpha: Int,
        var color: Int
    )

    private var effect: String = "none"
    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private var lastFrameMs: Long = 0L
    private var running = false

    fun setEffect(newEffect: String) {
        if (effect == newEffect) return
        effect = newEffect
        particles.clear()
        if (effect != "none" && width > 0 && height > 0) {
            seedParticles()
        }
        if (effect == "none") {
            running = false
            invalidate()
        } else if (windowVisibility == VISIBLE) {
            running = true
            lastFrameMs = SystemClock.uptimeMillis()
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        particles.clear()
        if (effect != "none" && w > 0 && h > 0) {
            seedParticles()
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE && effect != "none") {
            running = true
            lastFrameMs = SystemClock.uptimeMillis()
            invalidate()
        } else {
            running = false
        }
    }

    private fun seedParticles() {
        val rng = Random(42 + effect.hashCode())
        val count = when (effect) {
            "rain" -> 30
            "snow" -> 24
            "leaves" -> 12
            else -> 0
        }
        val d = resources.displayMetrics.density
        val leafPalette = intArrayOf(
            Color.rgb(244, 114, 182),
            Color.rgb(251, 146, 60),
            Color.rgb(250, 204, 21),
            Color.rgb(248, 113, 113)
        )
        repeat(count) {
            val x = rng.nextFloat() * width
            val y = rng.nextFloat() * height
            val p = when (effect) {
                "rain" -> Particle(
                    x, y,
                    speedY = (210f + rng.nextFloat() * 140f) * d,
                    speedX = -28f * d,
                    size = (10f + rng.nextFloat() * 10f) * d,
                    angle = 0f, spin = 0f,
                    alpha = 65 + rng.nextInt(80),
                    color = Color.rgb(186, 230, 253)
                )
                "leaves" -> Particle(
                    x, y,
                    speedY = (26f + rng.nextFloat() * 24f) * d,
                    speedX = (-14f + rng.nextFloat() * 28f) * d,
                    size = (5f + rng.nextFloat() * 4.5f) * d,
                    angle = rng.nextFloat() * 360f,
                    spin = -55f + rng.nextFloat() * 110f,
                    alpha = 140 + rng.nextInt(85),
                    color = leafPalette[rng.nextInt(leafPalette.size)]
                )
                else -> Particle(
                    x, y,
                    speedY = (22f + rng.nextFloat() * 30f) * d,
                    speedX = (-10f + rng.nextFloat() * 20f) * d,
                    size = (1.6f + rng.nextFloat() * 2.8f) * d,
                    angle = rng.nextFloat() * 6.28f,
                    spin = 0.8f + rng.nextFloat() * 1.2f,
                    alpha = 120 + rng.nextInt(115),
                    color = Color.WHITE
                )
            }
            particles.add(p)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (effect == "none" || width <= 0 || height <= 0) return
        if (particles.isEmpty()) seedParticles()

        val now = SystemClock.uptimeMillis()
        val dt = ((now - lastFrameMs).coerceIn(1L, 60L)) / 1000f
        lastFrameMs = now
        val d = resources.displayMetrics.density

        for (p in particles) {
            p.y += p.speedY * dt
            when (effect) {
                "rain" -> {
                    p.x += p.speedX * dt
                    paint.color = Color.argb(p.alpha, Color.red(p.color), Color.green(p.color), Color.blue(p.color))
                    paint.strokeWidth = (1.3f * d).coerceAtLeast(1f)
                    canvas.drawLine(p.x, p.y, p.x + p.speedX * 0.05f, p.y + p.size, paint)
                }
                "leaves" -> {
                    p.x += (p.speedX + sin((now / 900.0) + p.alpha).toFloat() * 14f * d) * dt
                    p.angle += p.spin * dt
                    paint.color = Color.argb(p.alpha, Color.red(p.color), Color.green(p.color), Color.blue(p.color))
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.angle)
                    rect.set(-p.size, -p.size * 0.55f, p.size, p.size * 0.55f)
                    canvas.drawOval(rect, paint)
                    canvas.restore()
                }
                else -> {
                    p.angle += p.spin * dt
                    p.x += (p.speedX + cos(p.angle.toDouble()).toFloat() * 12f * d) * dt
                    paint.color = Color.argb(p.alpha, 255, 255, 255)
                    canvas.drawCircle(p.x, p.y, p.size, paint)
                }
            }
            if (p.y > height + p.size * 2) {
                p.y = -p.size * 2
                p.x = (p.x + width * 0.37f) % width
            }
            if (p.x < -p.size * 3) p.x = width + p.size
            if (p.x > width + p.size * 3) p.x = -p.size
        }

        if (running && windowVisibility == VISIBLE) {
            postInvalidateDelayed(33L) // smooth ~30fps
        }
    }
}
