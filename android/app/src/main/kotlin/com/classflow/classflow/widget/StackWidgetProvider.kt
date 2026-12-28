package com.classflow.classflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.classflow.classflow.R

/**
 * Shared engine for cat_widgets Stack Widgets (4x2, 4x1, 2x2).
 * Uses [StackCardRegistry] with a true 2-slot ViewFlipper so Slide+Fade, Fade,
 * Slide, and Instant transitions actually animate on card changes, supports
 * arrows / per-dot ACTION_JUMP / edge-tap navigation, minimal mode (hideControls),
 * looping, and persists active card index + flipper slot per appWidgetId.
 */
object StackWidgetEngine {
    const val ACTION_NEXT = "com.classflow.classflow.STACK_NEXT"
    const val ACTION_PREV = "com.classflow.classflow.STACK_PREV"
    const val ACTION_JUMP = "com.classflow.classflow.STACK_JUMP"
    const val EXTRA_INDEX = "cf_stack_index"

    private val DOT_IDS = intArrayOf(
        R.id.wstk_dot_0,
        R.id.wstk_dot_1,
        R.id.wstk_dot_2,
        R.id.wstk_dot_3,
        R.id.wstk_dot_4,
        R.id.wstk_dot_5,
        R.id.wstk_dot_6,
        R.id.wstk_dot_7,
        R.id.wstk_dot_8
    )

    fun handleBroadcast(context: Context, intent: Intent, cls: Class<out AppWidgetProvider>, sizeKey: String) {
        val wid = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val act = intent.action ?: return
        if (act == Intent.ACTION_BOOT_COMPLETED) {
            updateAll(context)
            return
        }
        if (wid == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val stackCfg = StackWidgetPrefs.loadFor(context, wid)
        val cards = StackCardRegistry.resolveOrder(stackCfg.cards, sizeKey)
        if (cards.isEmpty()) return
        val cur = StackWidgetPrefs.getIndex(context, wid).coerceIn(0, cards.lastIndex)

        val nextIdx = when (act) {
            ACTION_NEXT -> {
                if (cur + 1 < cards.size) cur + 1
                else if (stackCfg.looping) 0
                else cur
            }
            ACTION_PREV -> {
                if (cur - 1 >= 0) cur - 1
                else if (stackCfg.looping) cards.lastIndex
                else cur
            }
            ACTION_JUMP -> intent.getIntExtra(EXTRA_INDEX, cur).coerceIn(0, cards.lastIndex)
            else -> return
        }
        if (nextIdx != cur) {
            val prevSlot = StackWidgetPrefs.getSlot(context, wid)
            val nextSlot = 1 - prevSlot
            StackWidgetPrefs.setIndex(context, wid, nextIdx)
            StackWidgetPrefs.setSlot(context, wid, nextSlot)
            val mgr = AppWidgetManager.getInstance(context)
            updateOne(context, mgr, wid, cls, sizeKey, animateFromIdx = cur, targetSlot = nextSlot)
        } else {
            val mgr = AppWidgetManager.getInstance(context)
            updateOne(context, mgr, wid, cls, sizeKey)
        }
    }

    fun updateById(context: Context, wid: Int) {
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val info = mgr.getAppWidgetInfo(wid) ?: return
            when (info.provider.className) {
                WidgetStack4x2::class.java.name -> updateOne(context, mgr, wid, WidgetStack4x2::class.java, "4x2")
                WidgetStack4x1::class.java.name -> updateOne(context, mgr, wid, WidgetStack4x1::class.java, "4x1")
                WidgetStack2x2::class.java.name -> updateOne(context, mgr, wid, WidgetStack2x2::class.java, "2x2")
            }
        } catch (_: Throwable) {}
    }

    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        updateFor(context, mgr, WidgetStack4x2::class.java, "4x2")
        updateFor(context, mgr, WidgetStack4x1::class.java, "4x1")
        updateFor(context, mgr, WidgetStack2x2::class.java, "2x2")
    }

    fun updateFor(context: Context, mgr: AppWidgetManager, cls: Class<out AppWidgetProvider>, sizeKey: String) {
        try {
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            for (id in ids) updateOne(context, mgr, id, cls, sizeKey)
        } catch (_: Throwable) {}
    }

    private fun layoutFor(sizeKey: String, transition: String): Int {
        return when (sizeKey) {
            "4x1" -> when (transition) {
                StackWidgetPrefs.TRANS_FADE -> R.layout.widget_stack_4x1_fade
                StackWidgetPrefs.TRANS_SLIDE -> R.layout.widget_stack_4x1_slide
                StackWidgetPrefs.TRANS_INSTANT -> R.layout.widget_stack_4x1_instant
                else -> R.layout.widget_stack_4x1
            }
            "2x2" -> when (transition) {
                StackWidgetPrefs.TRANS_FADE -> R.layout.widget_stack_2x2_fade
                StackWidgetPrefs.TRANS_SLIDE -> R.layout.widget_stack_2x2_slide
                StackWidgetPrefs.TRANS_INSTANT -> R.layout.widget_stack_2x2_instant
                else -> R.layout.widget_stack_2x2
            }
            else -> when (transition) {
                StackWidgetPrefs.TRANS_FADE -> R.layout.widget_stack_4x2_fade
                StackWidgetPrefs.TRANS_SLIDE -> R.layout.widget_stack_4x2_slide
                StackWidgetPrefs.TRANS_INSTANT -> R.layout.widget_stack_4x2_instant
                else -> R.layout.widget_stack_4x2
            }
        }
    }

    private fun slotIdsFor(sizeKey: String, slotIndex: Int): StackSlotIds {
        return if (sizeKey == "4x1") {
            if (slotIndex == 0) {
                StackSlotIds(R.id.wstk_badge_0, R.id.wstk_title_0, R.id.wstk_value_0, R.id.wstk_sub_0)
            } else {
                StackSlotIds(R.id.wstk_badge_1, R.id.wstk_title_1, R.id.wstk_value_1, R.id.wstk_sub_1)
            }
        } else {
            if (slotIndex == 0) {
                StackSlotIds(R.id.wstk_badge, R.id.wstk_title_0, R.id.wstk_value_0, R.id.wstk_sub_0)
            } else {
                StackSlotIds(R.id.wstk_badge, R.id.wstk_title_1, R.id.wstk_value_1, R.id.wstk_sub_1)
            }
        }
    }

    private fun scaleSlotTypography(rv: RemoteViews, sizeKey: String, slot: StackSlotIds, sc: Float) {
        when (sizeKey) {
            "4x1" -> {
                rv.setTextViewTextSize(slot.badgeId, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(slot.titleId, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(slot.valueId, TypedValue.COMPLEX_UNIT_SP, 17f * sc)
                rv.setTextViewTextSize(slot.subId, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
            }
            "2x2" -> {
                rv.setTextViewTextSize(slot.badgeId, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(slot.titleId, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
                rv.setTextViewTextSize(slot.valueId, TypedValue.COMPLEX_UNIT_SP, 20f * sc)
                rv.setTextViewTextSize(slot.subId, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
            }
            else -> {
                rv.setTextViewTextSize(slot.badgeId, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(slot.titleId, TypedValue.COMPLEX_UNIT_SP, 11.5f * sc)
                rv.setTextViewTextSize(slot.valueId, TypedValue.COMPLEX_UNIT_SP, 24f * sc)
                rv.setTextViewTextSize(slot.subId, TypedValue.COMPLEX_UNIT_SP, 11.5f * sc)
            }
        }
    }

    private fun updateOne(
        context: Context,
        mgr: AppWidgetManager,
        wid: Int,
        cls: Class<out AppWidgetProvider>,
        sizeKey: String,
        animateFromIdx: Int? = null,
        targetSlot: Int? = null
    ) {
        val stackCfg = StackWidgetPrefs.loadFor(context, wid)
        val styleCfg = StackWidgetPrefs.toStyleConfig(context, stackCfg)
        val effectiveTransition = if (animateFromIdx != null) stackCfg.transition else StackWidgetPrefs.TRANS_INSTANT
        val layoutRes = layoutFor(sizeKey, effectiveTransition)
        val (wDp, hDp) = when (sizeKey) {
            "4x1" -> 320f to 80f
            "2x2" -> 160f to 160f
            else -> 320f to 160f
        }
        val cards = StackCardRegistry.resolveOrder(stackCfg.cards, sizeKey)
        val idx = StackWidgetPrefs.getIndex(context, wid).coerceIn(0, cards.lastIndex)
        val activeSlot = targetSlot ?: StackWidgetPrefs.getSlot(context, wid)
        val otherSlot = 1 - activeSlot

        val rv = RemoteViews(context.packageName, layoutRes)
        val sc = (styleCfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)

        val activeSlotIds = slotIdsFor(sizeKey, activeSlot)
        val otherSlotIds = slotIdsFor(sizeKey, otherSlot)

        // When animating from a previous card, keep the outgoing card in the other slot
        val outgoingIdx = animateFromIdx?.coerceIn(0, cards.lastIndex) ?: idx
        val outgoingRenderer = StackCardRegistry.get(cards[outgoingIdx]) ?: StackCardRegistry.get("clock")!!
        outgoingRenderer.render(context, rv, sizeKey, styleCfg, otherSlotIds)
        scaleSlotTypography(rv, sizeKey, otherSlotIds, sc)

        val activeRenderer = StackCardRegistry.get(cards[idx]) ?: StackCardRegistry.get("clock")!!
        activeRenderer.render(context, rv, sizeKey, styleCfg, activeSlotIds)
        scaleSlotTypography(rv, sizeKey, activeSlotIds, sc)

        // Trigger ViewFlipper transition to the active slot
        rv.setDisplayedChild(R.id.wstk_flipper, activeSlot)

        // Toggle visible controls according to switchMode & minimal hideControls flag
        val showArrows = !stackCfg.hideControls && stackCfg.switchMode == StackWidgetPrefs.MODE_ARROWS && cards.size > 1
        val showDots = !stackCfg.hideControls && stackCfg.switchMode == StackWidgetPrefs.MODE_DOTS && cards.size > 1
        rv.setViewVisibility(R.id.wstk_prev, if (showArrows) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.wstk_next, if (showArrows) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.wstk_dots_row, if (showDots) View.VISIBLE else View.GONE)

        val effTextColor = WidgetStyleGallery.readableTextColorFor(styleCfg.bgStyle, styleCfg.textColor)
        val activeDotColor = WidgetStyleGallery.readableTextColorFor(styleCfg.bgStyle, styleCfg.accentColor)
        val idleDotColor = (effTextColor and 0x00FFFFFF) or (0x88 shl 24)
        val visibleDotCount = cards.size.coerceAtMost(DOT_IDS.size)
        for (i in DOT_IDS.indices) {
            val dotId = DOT_IDS[i]
            if (showDots && i < visibleDotCount) {
                rv.setViewVisibility(dotId, View.VISIBLE)
                rv.setTextViewText(dotId, if (i == idx) "●" else "○")
                rv.setTextColor(dotId, if (i == idx) activeDotColor else idleDotColor)
                val jumpPi = actionPi(context, cls, ACTION_JUMP, wid, wid * 100 + 20 + i, jumpIndex = i)
                rv.setOnClickPendingIntent(dotId, jumpPi)
            } else {
                rv.setViewVisibility(dotId, View.GONE)
            }
        }

        rv.setTextColor(R.id.wstk_prev, effTextColor)
        rv.setTextColor(R.id.wstk_next, effTextColor)

        // Apply optional custom stack title to badge on 2x2/4x2
        if (sizeKey != "4x1" && stackCfg.title.isNotBlank()) {
            rv.setTextViewText(R.id.wstk_badge, stackCfg.title.trim())
            rv.setViewVisibility(R.id.wstk_badge, View.VISIBLE)
        }

        // Strict click handlers per switchMode (never hijack full slot surface in MODE_EDGE)
        val prevPi = actionPi(context, cls, ACTION_PREV, wid, wid * 100 + 1)
        val nextPi = actionPi(context, cls, ACTION_NEXT, wid, wid * 100 + 2)
        val showEdges = !stackCfg.hideControls && stackCfg.switchMode == StackWidgetPrefs.MODE_EDGE && cards.size > 1
        rv.setViewVisibility(R.id.wstk_edge_left, if (showEdges) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.wstk_edge_right, if (showEdges) View.VISIBLE else View.GONE)
        if (showArrows) {
            rv.setOnClickPendingIntent(R.id.wstk_prev, prevPi)
            rv.setOnClickPendingIntent(R.id.wstk_next, nextPi)
        }
        if (showEdges) {
            rv.setOnClickPendingIntent(R.id.wstk_edge_left, prevPi)
            rv.setOnClickPendingIntent(R.id.wstk_edge_right, nextPi)
        }

        // Apply unified ExtraWidgetPrefs + WidgetStyleGallery background
        ExtraWidgetPrefs.applyBg(context, rv, styleCfg, wDp, hDp)

        mgr.updateAppWidget(wid, rv)
    }

    private fun actionPi(
        context: Context,
        cls: Class<out AppWidgetProvider>,
        action: String,
        wid: Int,
        reqCode: Int,
        jumpIndex: Int? = null
    ): PendingIntent {
        val intent = Intent(context, cls).apply {
            setPackage(context.packageName)
            this.action = action
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
            if (jumpIndex != null) putExtra(EXTRA_INDEX, jumpIndex)
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class WidgetStack4x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        StackWidgetEngine.updateFor(context, mgr, WidgetStack4x2::class.java, "4x2")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) StackWidgetPrefs.clearIndex(context, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        StackWidgetEngine.handleBroadcast(context, intent, WidgetStack4x2::class.java, "4x2")
    }
}

class WidgetStack4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        StackWidgetEngine.updateFor(context, mgr, WidgetStack4x1::class.java, "4x1")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) StackWidgetPrefs.clearIndex(context, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        StackWidgetEngine.handleBroadcast(context, intent, WidgetStack4x1::class.java, "4x1")
    }
}

class WidgetStack2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        StackWidgetEngine.updateFor(context, mgr, WidgetStack2x2::class.java, "2x2")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) StackWidgetPrefs.clearIndex(context, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        StackWidgetEngine.handleBroadcast(context, intent, WidgetStack2x2::class.java, "2x2")
    }
}
