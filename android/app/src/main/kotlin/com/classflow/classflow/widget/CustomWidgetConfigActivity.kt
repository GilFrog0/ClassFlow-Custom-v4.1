package com.classflow.classflow.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Native configurator for JSON-driven custom widgets (2x2, 4x1, 4x2).
 * Uses shared [WidgetConfigTheme] styling and lets the user pick any installed
 * JSON widget mod OR edit text/title/subtitle/alignment/style directly.
 */
class CustomWidgetConfigActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private var modId = ""
    private var align = CustomWidgetPrefs.ALIGN_CENTER
    private var textSp = 22
    private var bold = true
    private var tapPackage = ""
    private var bgStyle = "none"
    private var bgColor = 0xFF131B2E.toInt()
    private var alphaPercent = 88
    private var borderAlphaPercent = 16
    private var cornerDp = 24
    private var accentColor = 0xFF60A5FA.toInt()
    private var textColor = 0xFFFFFFFF.toInt()
    private var frostedGlass = true
    private var edgeLight = true
    private var solidPanels = false
    private var textScalePercent = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val cfg = CustomWidgetPrefs.loadFor(this, appWidgetId)
        modId = cfg.modId
        align = cfg.align
        textSp = cfg.textSp
        bold = cfg.bold
        tapPackage = cfg.tapPackage
        bgStyle = cfg.bgStyle
        bgColor = cfg.bgColor
        alphaPercent = cfg.alphaPercent
        borderAlphaPercent = cfg.borderAlphaPercent
        cornerDp = cfg.cornerDp.coerceIn(0, 36)
        accentColor = cfg.accentColor
        textColor = cfg.textColor
        frostedGlass = cfg.frostedGlass
        edgeLight = cfg.edgeLight
        solidPanels = cfg.solidPanels
        textScalePercent = cfg.textScalePercent

        val dp = { v: Int -> WidgetConfigTheme.dp(this, v) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(WidgetConfigTheme.BG_ROOT)
            setPadding(dp(16), dp(18), dp(16), dp(14))
        }

        root.addView(TextView(this).apply {
            text = "Свой JSON-виджет"
            textSize = 21f
            setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), 0, dp(2), dp(2))
        })
        root.addView(TextView(this).apply {
            text = "Выбери установленный JSON-мод или настрой текст и стиль вручную"
            textSize = 12f
            setTextColor(WidgetConfigTheme.TEXT_MUTED)
            setPadding(dp(2), 0, dp(2), dp(12))
        })

        val scroll = ScrollView(this).apply { isVerticalScrollBarEnabled = false }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        val textInput = makeInput(cfg.text, "Основной текст (например: GilFrog)")
        val titleInput = makeInput(cfg.title, "Заголовок сверху (необязательно)")
        val subInput = makeInput(cfg.subtitle, "Подпись снизу (можно {time}, {date}, {battery})")

        val bgScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val bgRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val bgChoices = listOf("none" to "Цвет") + WidgetStyleGallery.allStyles.map { it.key to it.title }
        val bgCards = mutableListOf<FrameLayout>()

        fun borderCard(active: Boolean): GradientDrawable = GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
            cornerRadius = 12f * resources.displayMetrics.density
            setStroke(
                dp(if (active) 2 else 1),
                if (active) WidgetConfigTheme.ACCENT_SOFT else Color.parseColor("#33FFFFFF")
            )
        }
        fun refreshBgCards() {
            bgChoices.forEachIndexed { idx, (key, _) ->
                bgCards[idx].foreground = borderCard(bgStyle == key)
            }
        }

        val modLibrary = CustomWidgetPrefs.loadLibrary(this)
        if (modLibrary.isNotEmpty()) {
            val libCard = WidgetConfigTheme.sectionCard(this)
            libCard.addView(WidgetConfigTheme.sectionHeader(this, "Установленные JSON-моды (${modLibrary.size})"))
            val libScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
            val libRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val modButtons = mutableListOf<Button>()
            fun refreshMods() {
                modLibrary.forEachIndexed { idx, entry ->
                    val active = modId == entry.id
                    modButtons[idx].background = WidgetConfigTheme.chipBg(this, active)
                    modButtons[idx].setTextColor(if (active) Color.WHITE else WidgetConfigTheme.TEXT_LABEL)
                }
            }
            for (entry in modLibrary) {
                val b = Button(this).apply {
                    text = entry.name
                    isAllCaps = false
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                    setPadding(dp(14), 0, dp(14), 0)
                    setOnClickListener {
                        val mc = entry.config
                        modId = entry.id
                        textInput.setText(mc.text)
                        titleInput.setText(mc.title)
                        subInput.setText(mc.subtitle)
                        align = mc.align
                        textSp = mc.textSp
                        bold = mc.bold
                        tapPackage = mc.tapPackage
                        bgStyle = mc.bgStyle
                        bgColor = mc.bgColor
                        alphaPercent = mc.alphaPercent
                        borderAlphaPercent = mc.borderAlphaPercent
                        cornerDp = mc.cornerDp.coerceIn(0, 36)
                        accentColor = mc.accentColor
                        textColor = mc.textColor
                        frostedGlass = mc.frostedGlass
                        edgeLight = mc.edgeLight
                        solidPanels = mc.solidPanels
                        textScalePercent = mc.textScalePercent
                        refreshBgCards()
                        refreshMods()
                    }
                }
                modButtons.add(b)
                libRow.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)).apply { rightMargin = dp(6) })
            }
            refreshMods()
            libScroll.addView(libRow)
            libCard.addView(libScroll)
            body.addView(libCard, WidgetConfigTheme.lpMatchWrap(this, 12))
        }

        // Content card
        val contentCard = WidgetConfigTheme.sectionCard(this)
        contentCard.addView(WidgetConfigTheme.sectionHeader(this, "Текст и выравнивание"))
        contentCard.addView(textInput, WidgetConfigTheme.lpMatchWrap(this, 8))
        contentCard.addView(titleInput, WidgetConfigTheme.lpMatchWrap(this, 8))
        contentCard.addView(subInput, WidgetConfigTheme.lpMatchWrap(this, 10))

        val alignOpts = listOf(
            CustomWidgetPrefs.ALIGN_LEFT to "Слева",
            CustomWidgetPrefs.ALIGN_CENTER to "По центру",
            CustomWidgetPrefs.ALIGN_RIGHT to "Справа"
        )
        val alignRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val alignBtns = mutableListOf<Button>()
        fun refreshAlign() {
            alignOpts.forEachIndexed { i, (k, _) ->
                alignBtns[i].background = WidgetConfigTheme.chipBg(this, align == k)
                alignBtns[i].setTextColor(if (align == k) Color.WHITE else WidgetConfigTheme.TEXT_LABEL)
            }
        }
        alignOpts.forEachIndexed { i, (k, lbl) ->
            val b = Button(this).apply {
                text = lbl
                isAllCaps = false
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                setOnClickListener {
                    align = k
                    refreshAlign()
                }
            }
            alignBtns.add(b)
            alignRow.addView(b, LinearLayout.LayoutParams(0, dp(36), 1f).apply {
                if (i < alignOpts.lastIndex) rightMargin = dp(6)
            })
        }
        refreshAlign()
        contentCard.addView(alignRow, WidgetConfigTheme.lpMatchWrap(this, 6))
        contentCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Жирный шрифт", bold) { bold = it })
        body.addView(contentCard, WidgetConfigTheme.lpMatchWrap(this, 12))

        // Style card
        val styleCard = WidgetConfigTheme.sectionCard(this)
        styleCard.addView(WidgetConfigTheme.sectionHeader(this, "Фон (${WidgetStyleGallery.allStyles.size} стилей)"))
        for ((key, label) in bgChoices) {
            val card = FrameLayout(this).apply {
                background = WidgetConfigTheme.rounded(this@CustomWidgetConfigActivity, WidgetConfigTheme.BG_INPUT, 12f)
                clipToOutline = true
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    bgStyle = key
                    refreshBgCards()
                }
            }
            val solidCol = WidgetStyleGallery.solidColorFor(key)
            val resId = WidgetStyleGallery.drawableFor(key)
            if (solidCol != null) {
                card.addView(
                    View(this).apply { setBackgroundColor(solidCol) },
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                )
            } else if (resId != null) {
                card.addView(
                    ImageView(this).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setImageResource(resId)
                    },
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                )
            }
            card.addView(
                TextView(this).apply {
                    text = label
                    textSize = 9.5f
                    maxLines = 2
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    typeface = Typeface.DEFAULT_BOLD
                    setPadding(dp(4), dp(3), dp(4), dp(4))
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#A6090D16"))
                        val r = 12f * resources.displayMetrics.density
                        cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
                    }
                },
                FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
            )
            bgCards.add(card)
            bgRow.addView(card, LinearLayout.LayoutParams(dp(86), dp(68)).apply { rightMargin = dp(8) })
        }
        refreshBgCards()
        bgScroll.addView(bgRow)
        styleCard.addView(bgScroll, WidgetConfigTheme.lpMatchWrap(this, 10))
        styleCard.addView(WidgetConfigTheme.makeSliderRow(this, "Размер текста", 12, 48, textSp, " sp") { textSp = it })
        styleCard.addView(WidgetConfigTheme.makeSliderRow(this, "Прозрачность фона", 0, 100, alphaPercent, "%") { alphaPercent = it })
        styleCard.addView(WidgetConfigTheme.makeSliderRow(this, "Скругление углов", 0, 36, cornerDp, " dp") { cornerDp = it })
        styleCard.addView(WidgetConfigTheme.makeSliderRow(this, "Прозрачность контура", 0, 100, borderAlphaPercent, "%") { borderAlphaPercent = it })
        styleCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Матовое стекло", frostedGlass) { frostedGlass = it })
        styleCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Светящаяся рамка", edgeLight) { edgeLight = it })
        styleCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Плотные панели", solidPanels) { solidPanels = it })
        body.addView(styleCard, WidgetConfigTheme.lpMatchWrap(this, 10))

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val saveBtn = Button(this).apply {
            text = "Сохранить виджет"
            isAllCaps = false
            textSize = 15.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = WidgetConfigTheme.ctaBg(this@CustomWidgetConfigActivity)
            setOnClickListener {
                val finalCfg = CustomWidgetPrefs.Config(
                    modId = modId,
                    title = titleInput.text.toString().trim(),
                    text = textInput.text.toString(),
                    subtitle = subInput.text.toString().trim(),
                    align = align,
                    textSp = textSp,
                    bold = bold,
                    tapPackage = tapPackage,
                    useCustomStyle = true,
                    bgStyle = bgStyle,
                    bgColor = bgColor,
                    alphaPercent = alphaPercent,
                    borderAlphaPercent = borderAlphaPercent,
                    cornerDp = cornerDp,
                    accentColor = accentColor,
                    textColor = textColor,
                    frostedGlass = frostedGlass,
                    edgeLight = edgeLight,
                    solidPanels = solidPanels,
                    textScalePercent = textScalePercent
                )
                if (appWidgetId > 0) {
                    CustomWidgetPrefs.saveFor(this@CustomWidgetConfigActivity, appWidgetId, finalCfg)
                    CustomWidgetEngine.updateById(this@CustomWidgetConfigActivity, appWidgetId)
                    setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
                } else {
                    CustomWidgetEngine.updateAll(this@CustomWidgetConfigActivity)
                    setResult(RESULT_OK)
                }
                Toast.makeText(this@CustomWidgetConfigActivity, "Виджет сохранён", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(saveBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply { topMargin = dp(10) })
        setContentView(root)
    }

    private fun makeInput(value: String, hintText: String): EditText {
        val dp = { v: Int -> WidgetConfigTheme.dp(this, v) }
        return EditText(this).apply {
            hint = hintText
            setText(value)
            setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
            setHintTextColor(WidgetConfigTheme.TEXT_MUTED)
            textSize = 13.5f
            background = WidgetConfigTheme.rounded(this@CustomWidgetConfigActivity, WidgetConfigTheme.BG_INPUT, 12f, WidgetConfigTheme.STROKE_SUBTLE, 1)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isSingleLine = true
        }
    }
}
