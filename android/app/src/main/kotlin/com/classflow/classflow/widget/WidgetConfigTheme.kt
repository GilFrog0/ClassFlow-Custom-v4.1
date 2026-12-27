package com.classflow.classflow.widget

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

/**
 * Shared visual design tokens and builders for cat_widgets native configurator
 * activities (FolderConfigActivity & StackConfigActivity) so both screens share
 * one crisp, cohesive dark-glass aesthetic.
 */
object WidgetConfigTheme {
    val BG_ROOT: Int = Color.parseColor("#090D16")
    val BG_CARD: Int = Color.parseColor("#131B2E")
    val BG_INPUT: Int = Color.parseColor("#182238")
    val STROKE_SUBTLE: Int = Color.parseColor("#24324D")
    val ACCENT: Int = Color.parseColor("#3B82F6")
    val ACCENT_SOFT: Int = Color.parseColor("#60A5FA")
    val TEXT_PRIMARY: Int = Color.parseColor("#F8FAFC")
    val TEXT_MUTED: Int = Color.parseColor("#94A3B8")
    val TEXT_LABEL: Int = Color.parseColor("#CBD5E1")

    fun dp(ctx: Context, v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

    fun rounded(ctx: Context, fillColor: Int, radiusDp: Float, strokeColor: Int = Color.TRANSPARENT, strokeDp: Int = 1): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = radiusDp * ctx.resources.displayMetrics.density
            if (strokeColor != Color.TRANSPARENT && strokeDp > 0) {
                setStroke(dp(ctx, strokeDp), strokeColor)
            }
        }
    }

    fun sectionCard(ctx: Context): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(ctx, BG_CARD, 18f, STROKE_SUBTLE, 1)
        setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12))
    }

    fun sectionHeader(ctx: Context, text: String): TextView = TextView(ctx).apply {
        this.text = text
        setTextColor(TEXT_LABEL)
        textSize = 12.5f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(ctx, 2), 0, 0, dp(ctx, 8))
    }

    fun chipBg(ctx: Context, active: Boolean): GradientDrawable {
        return if (active) {
            rounded(ctx, ACCENT, 12f, ACCENT_SOFT, 1)
        } else {
            rounded(ctx, BG_INPUT, 12f, STROKE_SUBTLE, 1)
        }
    }

    fun styleSeekBar(sb: SeekBar) {
        sb.progressTintList = ColorStateList.valueOf(ACCENT)
        sb.thumbTintList = ColorStateList.valueOf(Color.WHITE)
        sb.progressBackgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A3956"))
    }

    fun makeSliderRow(
        ctx: Context,
        label: String,
        min: Int,
        max: Int,
        value: Int,
        suffix: String = "",
        onChange: (Int) -> Unit
    ): View {
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(ctx, 4), 0, dp(ctx, 6))
        }
        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleTv = TextView(ctx).apply {
            text = label
            setTextColor(TEXT_PRIMARY)
            textSize = 12.5f
        }
        val badgeTv = TextView(ctx).apply {
            text = "$value$suffix"
            setTextColor(Color.parseColor("#BFDBFE"))
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(ctx, Color.parseColor("#1E3A5F"), 8f)
            setPadding(dp(ctx, 8), dp(ctx, 2), dp(ctx, 8), dp(ctx, 2))
        }
        topRow.addView(titleTv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        topRow.addView(badgeTv)

        val sb = SeekBar(ctx).apply {
            this.max = max - min
            progress = (value - min).coerceIn(0, max - min)
            styleSeekBar(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, p: Int, fromUser: Boolean) {
                    val v = p + min
                    badgeTv.text = "$v$suffix"
                    onChange(v)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        box.addView(topRow)
        box.addView(sb)
        return box
    }

    fun makeSwitchRow(
        ctx: Context,
        label: String,
        checked: Boolean,
        onChange: (Boolean) -> Unit
    ): Switch = Switch(ctx).apply {
        text = label
        setTextColor(TEXT_PRIMARY)
        textSize = 13f
        isChecked = checked
        setPadding(dp(ctx, 2), dp(ctx, 6), dp(ctx, 2), dp(ctx, 6))
        thumbTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(Color.WHITE, Color.parseColor("#CBD5E1"))
        )
        trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(ACCENT, Color.parseColor("#2A3956"))
        )
        setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
    }

    fun ctaBg(ctx: Context): GradientDrawable = rounded(ctx, ACCENT, 16f, ACCENT_SOFT, 1)

    fun lpMatchWrap(ctx: Context, bottomDp: Int = 10): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(ctx, bottomDp)
        }
}
