package com.classflow.classflow.widget

import android.content.Context

/**
 * Persistence layer for extensible cat_widgets Stack Widgets.
 * Stores global default template PLUS full per-appWidgetId independent configs
 * (cards, order, switchMode, transition, hideControls, looping, background style,
 * colors, alpha, corner radius, text scale, glass/edge/panel toggles, index, slot)
 * so every placed Stack widget can be customized separately just like Folders.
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
        val title: String = "",
        val cards: List<String> = StackCardRegistry.defaultOrder(),
        val switchMode: String = MODE_ARROWS,
        val hideControls: Boolean = false,
        val looping: Boolean = true,
        val transition: String = TRANS_SLIDE_FADE,
        val useCustomStyle: Boolean = false,
        val bgStyle: String = "none",
        val bgColor: Int = 0xFF131B2E.toInt(),
        val alphaPercent: Int = 88,
        val borderAlphaPercent: Int = 18,
        val cornerDp: Int = 24,
        val accentColor: Int = 0xFF60A5FA.toInt(),
        val textColor: Int = 0xFFFFFFFF.toInt(),
        val textScalePercent: Int = 100,
        val frostedGlass: Boolean = true,
        val edgeLight: Boolean = true,
        val solidPanels: Boolean = false
    )

    private fun parseCards(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return StackCardRegistry.defaultOrder()
        val list = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return if (list.isEmpty()) StackCardRegistry.defaultOrder() else list
    }

    private fun cleanMode(m: String?): String = when (m) {
        MODE_DOTS -> MODE_DOTS
        MODE_EDGE -> MODE_EDGE
        else -> MODE_ARROWS
    }

    private fun cleanTrans(t: String?): String = when (t) {
        TRANS_FADE -> TRANS_FADE
        TRANS_SLIDE -> TRANS_SLIDE
        TRANS_INSTANT -> TRANS_INSTANT
        else -> TRANS_SLIDE_FADE
    }

    /** Loads global default template config (used as initial values for new stack instances). */
    fun load(context: Context): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val extra = ExtraWidgetPrefs.loadFor(context, "stack")
        return Config(
            title = "",
            cards = parseCards(p.getString("cards", null)),
            switchMode = cleanMode(p.getString("switchMode", MODE_ARROWS)),
            hideControls = p.getBoolean("hideControls", false),
            looping = p.getBoolean("looping", true),
            transition = cleanTrans(p.getString("transition", TRANS_SLIDE_FADE)),
            useCustomStyle = false,
            bgStyle = extra.bgStyle,
            bgColor = extra.bgColor,
            alphaPercent = extra.alphaPercent,
            borderAlphaPercent = extra.borderAlphaPercent,
            cornerDp = extra.cornerDp,
            accentColor = extra.accentColor,
            textColor = extra.textColor,
            textScalePercent = extra.textScalePercent,
            frostedGlass = extra.frostedGlass,
            edgeLight = extra.edgeLight,
            solidPanels = extra.solidPanels
        )
    }

    /** Saves global default template config (used by Flutter global defaults panel). */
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
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("cards", cleanCards.joinToString(","))
            .putString("switchMode", cleanMode(switchMode))
            .putBoolean("hideControls", hideControls)
            .putBoolean("looping", looping)
            .putString("transition", cleanTrans(transition))
            .apply()
    }

    /** Loads independent config for a specific [widgetId], falling back to global defaults if unconfigured. */
    fun loadFor(context: Context, widgetId: Int): Config {
        val base = load(context)
        if (widgetId <= 0) return base
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pre = "w_${widgetId}_"
        if (!p.getBoolean("${pre}exists", false)) return base
        val useStyle = p.getBoolean("${pre}useCustomStyle", true)
        return Config(
            title = p.getString("${pre}title", "") ?: "",
            cards = parseCards(p.getString("${pre}cards", null)),
            switchMode = cleanMode(p.getString("${pre}switchMode", base.switchMode)),
            hideControls = p.getBoolean("${pre}hideControls", base.hideControls),
            looping = p.getBoolean("${pre}looping", base.looping),
            transition = cleanTrans(p.getString("${pre}transition", base.transition)),
            useCustomStyle = useStyle,
            bgStyle = p.getString("${pre}bgStyle", base.bgStyle) ?: base.bgStyle,
            bgColor = p.getInt("${pre}bgColor", base.bgColor),
            alphaPercent = p.getInt("${pre}alphaPercent", base.alphaPercent).coerceIn(0, 100),
            borderAlphaPercent = p.getInt("${pre}borderAlphaPercent", base.borderAlphaPercent).coerceIn(0, 100),
            cornerDp = p.getInt("${pre}cornerDp", base.cornerDp).coerceIn(0, 36),
            accentColor = p.getInt("${pre}accentColor", base.accentColor),
            textColor = p.getInt("${pre}textColor", base.textColor),
            textScalePercent = p.getInt("${pre}textScalePercent", base.textScalePercent).coerceIn(75, 140),
            frostedGlass = p.getBoolean("${pre}frostedGlass", base.frostedGlass),
            edgeLight = p.getBoolean("${pre}edgeLight", base.edgeLight),
            solidPanels = p.getBoolean("${pre}solidPanels", base.solidPanels)
        )
    }

    /** Saves an independent config for a specific [widgetId]. */
    fun saveFor(context: Context, widgetId: Int, cfg: Config) {
        if (widgetId <= 0) return
        val pre = "w_${widgetId}_"
        val cleanCards = cfg.cards.map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { StackCardRegistry.defaultOrder() }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("${pre}exists", true)
            .putString("${pre}title", cfg.title.trim())
            .putString("${pre}cards", cleanCards.joinToString(","))
            .putString("${pre}switchMode", cleanMode(cfg.switchMode))
            .putBoolean("${pre}hideControls", cfg.hideControls)
            .putBoolean("${pre}looping", cfg.looping)
            .putString("${pre}transition", cleanTrans(cfg.transition))
            .putBoolean("${pre}useCustomStyle", cfg.useCustomStyle)
            .putString("${pre}bgStyle", cfg.bgStyle.ifBlank { "none" })
            .putInt("${pre}bgColor", cfg.bgColor)
            .putInt("${pre}alphaPercent", cfg.alphaPercent.coerceIn(0, 100))
            .putInt("${pre}borderAlphaPercent", cfg.borderAlphaPercent.coerceIn(0, 100))
            .putInt("${pre}cornerDp", cfg.cornerDp.coerceIn(0, 36))
            .putInt("${pre}accentColor", cfg.accentColor)
            .putInt("${pre}textColor", cfg.textColor)
            .putInt("${pre}textScalePercent", cfg.textScalePercent.coerceIn(75, 140))
            .putBoolean("${pre}frostedGlass", cfg.frostedGlass)
            .putBoolean("${pre}edgeLight", cfg.edgeLight)
            .putBoolean("${pre}solidPanels", cfg.solidPanels)
            .apply()
    }

    /** Converts a stack's config into an [ExtraWidgetPrefs.Config] honoring per-instance style overrides. */
    fun toStyleConfig(context: Context, cfg: Config): ExtraWidgetPrefs.Config {
        val global = ExtraWidgetPrefs.loadFor(context, "stack")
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

    /** Deletes index, slot, and all per-instance settings for a removed [widgetId]. */
    fun clearIndex(context: Context, widgetId: Int) {
        val pre = "w_${widgetId}_"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("idx_$widgetId")
            .remove("slot_$widgetId")
            .remove("${pre}exists")
            .remove("${pre}title")
            .remove("${pre}cards")
            .remove("${pre}switchMode")
            .remove("${pre}hideControls")
            .remove("${pre}looping")
            .remove("${pre}transition")
            .remove("${pre}useCustomStyle")
            .remove("${pre}bgStyle")
            .remove("${pre}bgColor")
            .remove("${pre}alphaPercent")
            .remove("${pre}borderAlphaPercent")
            .remove("${pre}cornerDp")
            .remove("${pre}accentColor")
            .remove("${pre}textColor")
            .remove("${pre}textScalePercent")
            .remove("${pre}frostedGlass")
            .remove("${pre}edgeLight")
            .remove("${pre}solidPanels")
            .apply()
    }
}
