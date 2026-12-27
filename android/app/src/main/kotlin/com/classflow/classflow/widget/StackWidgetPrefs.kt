package com.classflow.classflow.widget

import android.content.Context

/**
 * Persistence layer for the extensible cat_widgets Stack Widget.
 * Stores global stack configuration plus per-appWidgetId active card index and
 * ViewFlipper slot (0/1) so widgets animate cleanly and restore across reboots.
 */
object StackWidgetPrefs {
    private const val PREFS = "cat_widgets_stack"

    const val MODE_ARROWS = "arrows"
    const val MODE_DOTS = "dots"
    const val MODE_EDGE = "edge"

    const val TRANS_SLIDE_FADE = "slide_fade"
    const val TRANS_FADE = "fade"
    const val TRANS_SLIDE = "slide"
    const val TRANS_INSTANT = "instant"

    data class Config(
        val cards: List<String> = StackCardRegistry.defaultOrder(),
        val switchMode: String = MODE_ARROWS,
        val hideControls: Boolean = false,
        val looping: Boolean = true,
        val transition: String = TRANS_SLIDE_FADE // ON by default per user spec
    )

    fun load(context: Context): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val rawCards = p.getString("cards", null)
        val cards = if (rawCards.isNullOrBlank()) {
            StackCardRegistry.defaultOrder()
        } else {
            rawCards.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        val mode = when (p.getString("switchMode", MODE_ARROWS)) {
            MODE_DOTS -> MODE_DOTS
            MODE_EDGE -> MODE_EDGE
            else -> MODE_ARROWS
        }
        val transition = when (p.getString("transition", TRANS_SLIDE_FADE)) {
            TRANS_FADE -> TRANS_FADE
            TRANS_SLIDE -> TRANS_SLIDE
            TRANS_INSTANT -> TRANS_INSTANT
            else -> TRANS_SLIDE_FADE
        }
        return Config(
            cards = if (cards.isEmpty()) StackCardRegistry.defaultOrder() else cards,
            switchMode = mode,
            hideControls = p.getBoolean("hideControls", false),
            looping = p.getBoolean("looping", true),
            transition = transition
        )
    }

    fun save(
        context: Context,
        cards: List<String>,
        switchMode: String,
        hideControls: Boolean,
        looping: Boolean,
        transition: String
    ) {
        val cleanCards = cards.map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { StackCardRegistry.defaultOrder() }
        val cleanMode = when (switchMode) {
            MODE_DOTS, MODE_EDGE -> switchMode
            else -> MODE_ARROWS
        }
        val cleanTrans = when (transition) {
            TRANS_FADE, TRANS_SLIDE, TRANS_INSTANT -> transition
            else -> TRANS_SLIDE_FADE
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("cards", cleanCards.joinToString(","))
            .putString("switchMode", cleanMode)
            .putBoolean("hideControls", hideControls)
            .putBoolean("looping", looping)
            .putString("transition", cleanTrans)
            .apply()
    }

    fun getIndex(context: Context, widgetId: Int): Int {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("idx_$widgetId", 0)
            .coerceAtLeast(0)
    }

    fun setIndex(context: Context, widgetId: Int, index: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("idx_$widgetId", index.coerceAtLeast(0))
            .apply()
    }

    fun getSlot(context: Context, widgetId: Int): Int {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt("slot_$widgetId", 0)
            .coerceIn(0, 1)
    }

    fun setSlot(context: Context, widgetId: Int, slot: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("slot_$widgetId", slot.coerceIn(0, 1))
            .apply()
    }

    fun clearIndex(context: Context, widgetId: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("idx_$widgetId")
            .remove("slot_$widgetId")
            .apply()
    }
}
