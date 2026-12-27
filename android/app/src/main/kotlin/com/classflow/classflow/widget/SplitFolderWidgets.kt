package com.classflow.classflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.classflow.classflow.R

open class BaseSplitFolderWidget(private val maxSlots: Int, private val layoutRes: Int, private val widthDp: Float, private val heightDp: Float) : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            SplitFolderUpdater.updateOne(context, mgr, id, maxSlots, layoutRes, widthDp, heightDp)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        mgr: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        SplitFolderUpdater.updateOne(context, mgr, appWidgetId, maxSlots, layoutRes, widthDp, heightDp)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            FolderStore.delete(context, id)
        }
    }
}

class WidgetSplitFolder2x1 : BaseSplitFolderWidget(2, R.layout.widget_split_folder_2x1, 160f, 76f)
class WidgetSplitFolder4x1 : BaseSplitFolderWidget(4, R.layout.widget_split_folder_4x1, 320f, 76f)
class WidgetSplitFolder2x2 : BaseSplitFolderWidget(4, R.layout.widget_split_folder_2x2, 160f, 160f)
class WidgetSplitFolder4x2 : BaseSplitFolderWidget(4, R.layout.widget_split_folder_4x2, 320f, 160f)

object SplitFolderUpdater {
    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder2x1::class.java))) {
            updateOne(context, mgr, id, 2, R.layout.widget_split_folder_2x1, 160f, 76f)
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder4x1::class.java))) {
            updateOne(context, mgr, id, 4, R.layout.widget_split_folder_4x1, 320f, 76f)
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder2x2::class.java))) {
            updateOne(context, mgr, id, 4, R.layout.widget_split_folder_2x2, 160f, 160f)
        }
        for (id in mgr.getAppWidgetIds(ComponentName(context, WidgetSplitFolder4x2::class.java))) {
            updateOne(context, mgr, id, 4, R.layout.widget_split_folder_4x2, 320f, 160f)
        }
    }

    fun updateOne(
        context: Context,
        mgr: AppWidgetManager,
        appWidgetId: Int,
        maxSlots: Int,
        layoutRes: Int,
        defaultW: Float,
        defaultH: Float
    ) {
        val rootCfg = FolderStore.load(context, appWidgetId)
        val extraCfg = ExtraWidgetPrefs.loadFor(context, "folder")
        val rv = RemoteViews(context.packageName, layoutRes)

        val opts = mgr.getAppWidgetOptions(appWidgetId)
        val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, defaultW.toInt()).coerceAtLeast(110).toFloat()
        val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, defaultH.toInt()).coerceAtLeast(56).toFloat()

        val bgStyle = when {
            extraCfg.isCustomOverride -> extraCfg.bgStyle
            rootCfg.bgStyle != "none" -> rootCfg.bgStyle
            else -> extraCfg.bgStyle
        }
        val bgColor = when {
            extraCfg.isCustomOverride -> extraCfg.bgColor
            rootCfg.bgStyle != "none" -> rootCfg.bgColor
            else -> extraCfg.bgColor
        }
        val alphaPct = (if (extraCfg.isCustomOverride) extraCfg.alphaPercent else rootCfg.alphaPercent).coerceIn(18, 100)
        val alphaBg = Color.argb((alphaPct * 255) / 100, Color.red(bgColor), Color.green(bgColor), Color.blue(bgColor))
        val strokePct = (if (extraCfg.isCustomOverride) extraCfg.borderAlphaPercent else rootCfg.strokeAlpha).coerceIn(0, 100)
        val strokeCol = Color.argb((strokePct * 255) / 100, 255, 255, 255)

        val effectiveCorner = (if (extraCfg.isCustomOverride) extraCfg.cornerDp else rootCfg.cornerDp).coerceIn(0, 26)
        val bgBmp = WidgetStyleGallery.render(
            context = context,
            bgStyle = bgStyle,
            widthDp = wDp,
            heightDp = hDp,
            cornerDp = effectiveCorner,
            fallbackBgColor = alphaBg,
            borderColor = strokeCol,
            alphaPercent = alphaPct,
            frosted = extraCfg.frostedGlass,
            customPhotoPath = extraCfg.customPhotoPath,
            edgeLight = extraCfg.edgeLight,
            accentColor = extraCfg.accentColor,
            solidPanels = extraCfg.solidPanels
        )
        rv.setImageViewBitmap(R.id.w_bg, bgBmp)

        val zoneIds = intArrayOf(R.id.sf_zone_0, R.id.sf_zone_1, R.id.sf_zone_2, R.id.sf_zone_3)
        val titleIds = intArrayOf(R.id.sf_title_0, R.id.sf_title_1, R.id.sf_title_2, R.id.sf_title_3)
        val iconIds = intArrayOf(R.id.sf_icon_0, R.id.sf_icon_1, R.id.sf_icon_2, R.id.sf_icon_3)
        val countIds = intArrayOf(R.id.sf_count_0, R.id.sf_count_1, R.id.sf_count_2, R.id.sf_count_3)

        val sc = (extraCfg.textScalePercent / 100f).coerceIn(0.75f, 1.4f)
        val activeSlots = maxSlots.coerceIn(2, 4)
        for (slot in 0 until activeSlots) {
            val fid = FolderStore.slotFolderId(appWidgetId, slot)
            val fCfg = FolderStore.load(context, fid)
            val defaultLabel = when (slot) {
                0 -> if (activeSlots == 2) "Левая" else "Папка 1"
                1 -> if (activeSlots == 2) "Правая" else "Папка 2"
                else -> "Папка ${slot + 1}"
            }
            val label = fCfg.title.ifBlank { defaultLabel }
            rv.setTextViewText(titleIds[slot], label)
            rv.setTextColor(titleIds[slot], extraCfg.textColor)
            rv.setTextViewTextSize(titleIds[slot], TypedValue.COMPLEX_UNIT_SP, 11.5f * sc)

            val pkgs = FolderStore.orderedPackages(context, fCfg)
            rv.setTextViewText(countIds[slot], if (pkgs.isEmpty()) "+" else "${pkgs.size}")
            rv.setTextColor(countIds[slot], extraCfg.accentColor)
            rv.setTextViewTextSize(countIds[slot], TypedValue.COMPLEX_UNIT_SP, 10.5f * sc)

            val previewBmp = buildMiniPreview(context, pkgs, fCfg.iconShape)
            rv.setImageViewBitmap(iconIds[slot], previewBmp)
            rv.setViewVisibility(zoneIds[slot], View.VISIBLE)

            val openIntent = Intent(context, FolderOverlayActivity::class.java).apply {
                data = Uri.parse("classflow://split/$appWidgetId/slot/$slot")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, fid)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId * 100 + slot + 1,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            rv.setOnClickPendingIntent(zoneIds[slot], pi)
        }

        mgr.updateAppWidget(appWidgetId, rv)
    }

    /** Crisp 2x2 mini-collage icon preview for each independent folder zone (ARGB_8888). */
    private fun buildMiniPreview(context: Context, packages: List<String>, shape: String): Bitmap {
        val size = 120
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
        }
        c.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 26f, 26f, bg)

        if (packages.isEmpty()) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(200, 255, 255, 255)
                strokeWidth = 7f
                strokeCap = Paint.Cap.ROUND
            }
            val m = size / 2f
            c.drawLine(m - 18f, m, m + 18f, m, p)
            c.drawLine(m, m - 18f, m, m + 18f, p)
            return bmp
        }

        if (packages.size == 1) {
            val raw = FolderStore.loadCachedIcon(context, packages[0], 112)
            if (raw != null) {
                val shaped = FolderStore.shapeIcon(raw, shape)
                val dst = RectF(10f, 10f, size - 10f, size - 10f)
                c.drawBitmap(shaped, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            }
            return bmp
        }

        val pad = 10f
        val gap = 6f
        val cell = (size - pad * 2f - gap) / 2f
        val previewPkgs = packages.take(4)
        for (i in previewPkgs.indices) {
            val col = i % 2
            val row = i / 2
            val left = pad + col * (cell + gap)
            val top = pad + row * (cell + gap)
            val raw = FolderStore.loadCachedIcon(context, previewPkgs[i], 72)
            if (raw != null) {
                val shaped = FolderStore.shapeIcon(raw, shape)
                c.drawBitmap(shaped, null, RectF(left, top, left + cell, top + cell), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            }
        }
        return bmp
    }
}
