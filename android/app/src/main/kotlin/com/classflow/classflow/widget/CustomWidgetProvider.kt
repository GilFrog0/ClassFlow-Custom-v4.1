package com.classflow.classflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.StyleSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import com.classflow.classflow.R

/**
 * Shared engine for JSON-driven custom simple widgets (2x2, 4x1, 4x2).
 * Allows adding brand-new text/badge/shortcut widgets via JSON mods WITHOUT
 * rebuilding the APK. Every placed instance (appWidgetId) is independent.
 */
object CustomWidgetEngine {
    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        updateFor(context, mgr, WidgetCustom2x2::class.java, "2x2")
        updateFor(context, mgr, WidgetCustom4x1::class.java, "4x1")
        updateFor(context, mgr, WidgetCustom4x2::class.java, "4x2")
    }

    fun updateById(context: Context, wid: Int) {
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val info = mgr.getAppWidgetInfo(wid) ?: return
            when (info.provider.className) {
                WidgetCustom2x2::class.java.name -> updateOne(context, mgr, wid, "2x2")
                WidgetCustom4x1::class.java.name -> updateOne(context, mgr, wid, "4x1")
                WidgetCustom4x2::class.java.name -> updateOne(context, mgr, wid, "4x2")
            }
        } catch (_: Throwable) {}
    }

    fun updateForModId(context: Context, modId: String, newCfg: CustomWidgetPrefs.Config) {
        if (modId.isBlank()) return
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val specs = listOf(
                WidgetCustom2x2::class.java to "2x2",
                WidgetCustom4x1::class.java to "4x1",
                WidgetCustom4x2::class.java to "4x2"
            )
            for ((cls, sizeKey) in specs) {
                val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
                for (id in ids) {
                    val cur = CustomWidgetPrefs.loadFor(context, id)
                    if (cur.modId == modId) {
                        CustomWidgetPrefs.saveFor(context, id, newCfg.copy(modId = modId))
                        updateOne(context, mgr, id, sizeKey)
                    }
                }
            }
        } catch (_: Throwable) {}
    }

    fun updateFor(context: Context, mgr: AppWidgetManager, cls: Class<out AppWidgetProvider>, sizeKey: String) {
        try {
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            for (id in ids) updateOne(context, mgr, id, sizeKey)
        } catch (_: Throwable) {}
    }

    private fun updateOne(context: Context, mgr: AppWidgetManager, wid: Int, sizeKey: String) {
        val layoutRes = when (sizeKey) {
            "4x1" -> R.layout.widget_custom_4x1
            "4x2" -> R.layout.widget_custom_4x2
            else -> R.layout.widget_custom_2x2
        }
        val (wDp, hDp) = when (sizeKey) {
            "4x1" -> 320f to 80f
            "4x2" -> 320f to 160f
            else -> 160f to 160f
        }
        val cfg = CustomWidgetPrefs.loadFor(context, wid)
        val styleCfg = CustomWidgetPrefs.toStyleConfig(context, cfg)
        val sc = (styleCfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
        val rv = RemoteViews(context.packageName, layoutRes)

        val titleStr = CustomWidgetPrefs.resolveTokens(context, cfg.title)
        val bodyStr = CustomWidgetPrefs.resolveTokens(context, cfg.text)
        val subStr = CustomWidgetPrefs.resolveTokens(context, cfg.subtitle)

        val gravity = when (cfg.align) {
            CustomWidgetPrefs.ALIGN_LEFT -> Gravity.START or Gravity.CENTER_VERTICAL
            CustomWidgetPrefs.ALIGN_RIGHT -> Gravity.END or Gravity.CENTER_VERTICAL
            else -> Gravity.CENTER
        }
        val textGravity = when (cfg.align) {
            CustomWidgetPrefs.ALIGN_LEFT -> Gravity.START
            CustomWidgetPrefs.ALIGN_RIGHT -> Gravity.END
            else -> Gravity.CENTER
        }
        rv.setInt(R.id.wc_container, "setGravity", gravity)
        rv.setInt(R.id.wc_title, "setGravity", textGravity)
        rv.setInt(R.id.wc_text, "setGravity", textGravity)
        rv.setInt(R.id.wc_sub, "setGravity", textGravity)

        if (titleStr.isNotBlank()) {
            rv.setViewVisibility(R.id.wc_title, View.VISIBLE)
            rv.setTextViewText(R.id.wc_title, titleStr)
            rv.setTextColor(R.id.wc_title, WidgetStyleGallery.readableTextColorFor(cfg.bgStyle, styleCfg.accentColor))
            rv.setTextViewTextSize(R.id.wc_title, TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)
        } else {
            rv.setViewVisibility(R.id.wc_title, View.GONE)
        }

        val styledBody: CharSequence = if (cfg.bold) {
            SpannableString(bodyStr).apply {
                setSpan(StyleSpan(Typeface.BOLD), 0, length, 0)
            }
        } else {
            bodyStr
        }
        rv.setTextViewText(R.id.wc_text, styledBody)
        val effTextColor = WidgetStyleGallery.readableTextColorFor(cfg.bgStyle, styleCfg.textColor)
        rv.setTextColor(R.id.wc_text, effTextColor)
        rv.setTextViewTextSize(R.id.wc_text, TypedValue.COMPLEX_UNIT_SP, cfg.textSp.toFloat() * sc)

        if (subStr.isNotBlank()) {
            rv.setViewVisibility(R.id.wc_sub, View.VISIBLE)
            rv.setTextViewText(R.id.wc_sub, subStr)
            rv.setTextColor(R.id.wc_sub, (effTextColor and 0x00FFFFFF) or (0xB3 shl 24))
            rv.setTextViewTextSize(R.id.wc_sub, TypedValue.COMPLEX_UNIT_SP, 11f * sc)
        } else {
            rv.setViewVisibility(R.id.wc_sub, View.GONE)
        }

        ExtraWidgetPrefs.applyBg(context, rv, styleCfg, wDp, hDp)

        val tapIntent = if (cfg.tapPackage.isNotBlank()) {
            context.packageManager.getLaunchIntentForPackage(cfg.tapPackage)
        } else {
            null
        } ?: Intent(context, CustomWidgetConfigActivity::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pi = PendingIntent.getActivity(
            context,
            31000 + wid,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        rv.setOnClickPendingIntent(R.id.wc_root, pi)

        mgr.updateAppWidget(wid, rv)
    }
}

class WidgetCustom2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        CustomWidgetEngine.updateFor(context, mgr, WidgetCustom2x2::class.java, "2x2")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) CustomWidgetPrefs.clearInstance(context, id)
    }
}

class WidgetCustom4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        CustomWidgetEngine.updateFor(context, mgr, WidgetCustom4x1::class.java, "4x1")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) CustomWidgetPrefs.clearInstance(context, id)
    }
}

class WidgetCustom4x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) =
        CustomWidgetEngine.updateFor(context, mgr, WidgetCustom4x2::class.java, "4x2")

    override fun onDeleted(context: Context, ids: IntArray) {
        for (id in ids) CustomWidgetPrefs.clearInstance(context, id)
    }
}
