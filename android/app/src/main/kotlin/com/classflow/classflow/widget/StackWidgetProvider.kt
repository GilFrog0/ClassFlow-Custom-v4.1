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
 * Uses [StackCardRegistry] to render pluggable cards, supports arrows / dots /
 * edge-tap navigation, minimal mode (hideControls), looping, Slide+Fade transition
 * (default), and persists the active card index per appWidgetId across reboots.
 */
object StackWidgetEngine {
    const val ACTION_NEXT = "com.classflow.classflow.STACK_NEXT"
    const val ACTION_PREV = "com.classflow.classflow.STACK_PREV"
    const val ACTION_JUMP = "com.classflow.classflow.STACK_JUMP"
    const val EXTRA_INDEX = "cf_stack_index"

    fun handleBroadcast(context: Context, intent: Intent, cls: Class<out AppWidgetProvider>, sizeKey: String) {
        val wid = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val act = intent.action ?: return
        if (act == Intent.ACTION_BOOT_COMPLETED) {
            updateAll(context)
            return
        }
        if (wid == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val stackCfg = StackWidgetPrefs.load(context)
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
        StackWidgetPrefs.setIndex(context, wid, nextIdx)
        val mgr = AppWidgetManager.getInstance(context)
        updateOne(context, mgr, wid, cls, sizeKey)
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

    private fun updateOne(
        context: Context,
        mgr: AppWidgetManager,
        wid: Int,
        cls: Class<out AppWidgetProvider>,
        sizeKey: String
    ) {
        val layoutRes = when (sizeKey) {
            "4x1" -> R.layout.widget_stack_4x1
            "2x2" -> R.layout.widget_stack_2x2
            else -> R.layout.widget_stack_4x2
        }
        val (wDp, hDp) = when (sizeKey) {
            "4x1" -> 320f to 80f
            "2x2" -> 160f to 160f
            else -> 320f to 160f
        }
        val styleCfg = ExtraWidgetPrefs.loadFor(context, "stack")
        val stackCfg = StackWidgetPrefs.load(context)
        val cards = StackCardRegistry.resolveOrder(stackCfg.cards, sizeKey)
        val idx = StackWidgetPrefs.getIndex(context, wid).coerceIn(0, cards.lastIndex)
        val cardId = cards[idx]
        val renderer = StackCardRegistry.get(cardId) ?: StackCardRegistry.get("clock")!!

        val rv = RemoteViews(context.packageName, layoutRes)
        val sc = (styleCfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)

        // Render card content decoupled from stack container
        renderer.render(context, rv, sizeKey, styleCfg)

        // Scale typography according to per-widget or global textScalePercent
        when (sizeKey) {
            "4x1" -> {
                rv.setTextViewTextSize(R.id.wstk_badge, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(R.id.wstk_title, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
                rv.setTextViewTextSize(R.id.wstk_value, TypedValue.COMPLEX_UNIT_SP, 17f * sc)
                rv.setTextViewTextSize(R.id.wstk_sub, TypedValue.COMPLEX_UNIT_SP, 10f * sc)
            }
            "2x2" -> {
                rv.setTextViewTextSize(R.id.wstk_badge, TypedValue.COMPLEX_UNIT_SP, 9.5f * sc)
                rv.setTextViewTextSize(R.id.wstk_title, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
                rv.setTextViewTextSize(R.id.wstk_value, TypedValue.COMPLEX_UNIT_SP, 20f * sc)
                rv.setTextViewTextSize(R.id.wstk_sub, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
            }
            else -> {
                rv.setTextViewTextSize(R.id.wstk_badge, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
                rv.setTextViewTextSize(R.id.wstk_title, TypedValue.COMPLEX_UNIT_SP, 11.5f * sc)
                rv.setTextViewTextSize(R.id.wstk_value, TypedValue.COMPLEX_UNIT_SP, 24f * sc)
                rv.setTextViewTextSize(R.id.wstk_sub, TypedValue.COMPLEX_UNIT_SP, 11.5f * sc)
            }
        }

        // Toggle visible controls according to switchMode & minimal hideControls flag
        val showArrows = !stackCfg.hideControls && stackCfg.switchMode == StackWidgetPrefs.MODE_ARROWS && cards.size > 1
        val showDots = !stackCfg.hideControls && stackCfg.switchMode == StackWidgetPrefs.MODE_DOTS && cards.size > 1
        rv.setViewVisibility(R.id.wstk_prev, if (showArrows) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.wstk_next, if (showArrows) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.wstk_dots, if (showDots) View.VISIBLE else View.GONE)

        val dots = buildString {
            for (i in cards.indices) {
                if (i > 0) append(" ")
                append(if (i == idx) "●" else "○")
            }
        }
        rv.setTextViewText(R.id.wstk_dots, dots)
        rv.setTextColor(R.id.wstk_dots, (styleCfg.textColor and 0x00FFFFFF) or (0xCC shl 24))
        rv.setTextColor(R.id.wstk_prev, styleCfg.textColor)
        rv.setTextColor(R.id.wstk_next, styleCfg.textColor)

        // Navigation PendingIntents (arrows, dots, and hidden edge-tap zones)
        val prevPi = actionPi(context, cls, ACTION_PREV, wid, wid * 10 + 1)
        val nextPi = actionPi(context, cls, ACTION_NEXT, wid, wid * 10 + 2)
        rv.setOnClickPendingIntent(R.id.wstk_prev, prevPi)
        rv.setOnClickPendingIntent(R.id.wstk_next, nextPi)
        rv.setOnClickPendingIntent(R.id.wstk_edge_left, prevPi)
        rv.setOnClickPendingIntent(R.id.wstk_edge_right, nextPi)
        rv.setOnClickPendingIntent(R.id.wstk_dots, nextPi)
        // Tapping the main card area cycles to the next card so edge/minimal mode always works
        rv.setOnClickPendingIntent(R.id.wstk_content, nextPi)

        // Apply unified ExtraWidgetPrefs + WidgetStyleGallery background
        ExtraWidgetPrefs.applyBg(context, rv, styleCfg, wDp, hDp)

        mgr.updateAppWidget(wid, rv)
    }

    private fun actionPi(
        context: Context,
        cls: Class<out AppWidgetProvider>,
        action: String,
        wid: Int,
        reqCode: Int
    ): PendingIntent {
        val intent = Intent(context, cls).apply {
            this.action = action
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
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
