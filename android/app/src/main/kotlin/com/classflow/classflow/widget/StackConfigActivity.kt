package com.classflow.classflow.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Per-instance native configurator for cat_widgets Stack Widgets (4x2, 4x1, 2x2).
 * Mirrors FolderConfigActivity's structure and styling, replacing the app picker
 * with a reorderable Stack widget/card picker so every Stack on the home screen
 * can be customized completely independently.
 */
class StackConfigActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    private var switchMode = StackWidgetPrefs.MODE_ARROWS
    private var transition = StackWidgetPrefs.TRANS_SLIDE_FADE
    private var hideControls = false
    private var looping = true
    private var bgStyle = "none"
    private var bgColor = 0xFF131B2E.toInt()
    private var alphaPercent = 88
    private var borderAlphaPercent = 18
    private var cornerDp = 24
    private var accentColor = 0xFF60A5FA.toInt()
    private var textColor = 0xFFFFFFFF.toInt()
    private var textScalePercent = 100
    private var frostedGlass = true
    private var edgeLight = true
    private var solidPanels = false

    private val orderedSelectedIds = mutableListOf<String>()
    private var allCards: List<StackCardMeta> = emptyList()
    private var displayedCards: List<StackCardMeta> = emptyList()
    private var searchQuery = ""

    private lateinit var countText: TextView
    private lateinit var adapter: CardPickerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val cfg = StackWidgetPrefs.loadFor(this, appWidgetId)
        switchMode = cfg.switchMode
        transition = cfg.transition
        hideControls = cfg.hideControls
        looping = cfg.looping
        bgStyle = cfg.bgStyle
        bgColor = cfg.bgColor
        alphaPercent = cfg.alphaPercent
        borderAlphaPercent = cfg.borderAlphaPercent
        cornerDp = cfg.cornerDp
        accentColor = cfg.accentColor
        textColor = cfg.textColor
        textScalePercent = cfg.textScalePercent
        frostedGlass = cfg.frostedGlass
        edgeLight = cfg.edgeLight
        solidPanels = cfg.solidPanels

        allCards = StackCardRegistry.allMeta()
        val validIds = allCards.map { it.id }.toSet()
        for (id in cfg.cards) {
            if (id in validIds && id !in orderedSelectedIds) orderedSelectedIds.add(id)
        }
        if (orderedSelectedIds.isEmpty()) orderedSelectedIds.add("clock")
        rebuildDisplayedCards()

        val dp = { v: Int -> WidgetConfigTheme.dp(this, v) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(WidgetConfigTheme.BG_ROOT)
            setPadding(dp(16), dp(18), dp(16), dp(14))
        }

        // Top header bar
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), 0, dp(2), dp(12))
        }
        headerRow.addView(TextView(this).apply {
            text = "Настройка стека"
            textSize = 21f
            setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
            typeface = Typeface.DEFAULT_BOLD
        })
        headerRow.addView(TextView(this).apply {
            text = if (appWidgetId > 0) "Отдельный стек · ID $appWidgetId" else "Индивидуальная конфигурация"
            textSize = 12f
            setTextColor(WidgetConfigTheme.TEXT_MUTED)
            setPadding(0, dp(2), 0, 0)
        })
        root.addView(headerRow)

        val scroll = ScrollView(this).apply { isVerticalScrollBarEnabled = false }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        // Card 1: Name + Background gallery
        val styleCard = WidgetConfigTheme.sectionCard(this)
        styleCard.addView(WidgetConfigTheme.sectionHeader(this, "Название и фон (${WidgetStyleGallery.allStyles.size} стилей)"))

        val titleInput = EditText(this).apply {
            hint = "Имя стека (например: Работа, Дом)"
            setText(cfg.title)
            setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
            setHintTextColor(WidgetConfigTheme.TEXT_MUTED)
            textSize = 13.5f
            background = WidgetConfigTheme.rounded(this@StackConfigActivity, WidgetConfigTheme.BG_INPUT, 12f, WidgetConfigTheme.STROKE_SUBTLE, 1)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isSingleLine = true
        }
        styleCard.addView(titleInput, WidgetConfigTheme.lpMatchWrap(this, 12))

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

        for ((key, label) in bgChoices) {
            val card = FrameLayout(this).apply {
                background = WidgetConfigTheme.rounded(this@StackConfigActivity, WidgetConfigTheme.BG_INPUT, 12f)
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
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM
                )
            )
            bgCards.add(card)
            bgRow.addView(card, LinearLayout.LayoutParams(dp(86), dp(68)).apply { rightMargin = dp(8) })
        }
        refreshBgCards()
        bgScroll.addView(bgRow)
        styleCard.addView(bgScroll)
        body.addView(styleCard, WidgetConfigTheme.lpMatchWrap(this, 12))

        // Card 2: Switch mode & transition
        val behaviorCard = WidgetConfigTheme.sectionCard(this)
        behaviorCard.addView(WidgetConfigTheme.sectionHeader(this, "Режим переключения"))
        val modeOptions = listOf(
            StackWidgetPrefs.MODE_ARROWS to "Стрелки",
            StackWidgetPrefs.MODE_DOTS to "Точки",
            StackWidgetPrefs.MODE_EDGE to "Края"
        )
        behaviorCard.addView(buildChipRow(modeOptions, { switchMode }) { switchMode = it }, WidgetConfigTheme.lpMatchWrap(this, 12))

        behaviorCard.addView(WidgetConfigTheme.sectionHeader(this, "Анимация перехода"))
        val transOptions = listOf(
            StackWidgetPrefs.TRANS_SLIDE_FADE to "Slide+Fade",
            StackWidgetPrefs.TRANS_FADE to "Fade",
            StackWidgetPrefs.TRANS_SLIDE to "Slide",
            StackWidgetPrefs.TRANS_INSTANT to "Без"
        )
        behaviorCard.addView(buildChipRow(transOptions, { transition }) { transition = it }, WidgetConfigTheme.lpMatchWrap(this, 6))

        behaviorCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Зацикливать карточки", looping) { looping = it })
        behaviorCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Минимальный режим (скрыть кнопки)", hideControls) { hideControls = it })
        body.addView(behaviorCard, WidgetConfigTheme.lpMatchWrap(this, 12))

        // Card 3: Appearance sliders & glass toggles
        val lookCard = WidgetConfigTheme.sectionCard(this)
        lookCard.addView(WidgetConfigTheme.sectionHeader(this, "Внешний вид этого стека"))
        lookCard.addView(WidgetConfigTheme.makeSliderRow(this, "Прозрачность фона", 0, 100, alphaPercent, "%") { alphaPercent = it })
        lookCard.addView(WidgetConfigTheme.makeSliderRow(this, "Скругление углов", 0, 36, cornerDp.coerceIn(0, 36), " dp") { cornerDp = it })
        lookCard.addView(WidgetConfigTheme.makeSliderRow(this, "Прозрачность контура", 0, 100, borderAlphaPercent, "%") { borderAlphaPercent = it })
        lookCard.addView(WidgetConfigTheme.makeSliderRow(this, "Размер текста", 75, 140, textScalePercent, "%") { textScalePercent = it })
        lookCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Матовое стекло", frostedGlass) { frostedGlass = it })
        lookCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Светящаяся рамка", edgeLight) { edgeLight = it })
        lookCard.addView(WidgetConfigTheme.makeSwitchRow(this, "Плотные панели", solidPanels) { solidPanels = it })
        body.addView(lookCard, WidgetConfigTheme.lpMatchWrap(this, 12))

        // Card 4: Widget / Card Picker (replaces App Picker!)
        val pickerCard = WidgetConfigTheme.sectionCard(this)
        countText = TextView(this).apply {
            text = "Выбрано виджетов: ${orderedSelectedIds.size}"
            setTextColor(Color.parseColor("#93C5FD"))
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), 0, 0, dp(8))
        }
        pickerCard.addView(countText)

        pickerCard.addView(TextView(this).apply {
            text = "Отметь карточки. Порядок: зажми и перетащи или используй ▲/▼."
            textSize = 11.5f
            setTextColor(WidgetConfigTheme.TEXT_MUTED)
            setPadding(dp(2), 0, 0, dp(8))
        })

        val searchInput = EditText(this).apply {
            hint = "Поиск виджета..."
            setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
            setHintTextColor(WidgetConfigTheme.TEXT_MUTED)
            textSize = 13f
            background = WidgetConfigTheme.rounded(this@StackConfigActivity, WidgetConfigTheme.BG_INPUT, 12f, WidgetConfigTheme.STROKE_SUBTLE, 1)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            isSingleLine = true
        }
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim()?.lowercase() ?: ""
                rebuildDisplayedCards()
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        pickerCard.addView(searchInput, WidgetConfigTheme.lpMatchWrap(this, 8))

        val listView = ListView(this).apply {
            divider = null
            dividerHeight = dp(6)
            isNestedScrollingEnabled = true
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
        adapter = CardPickerAdapter()
        listView.adapter = adapter
        pickerCard.addView(listView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(340)))
        body.addView(pickerCard, WidgetConfigTheme.lpMatchWrap(this, 10))

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        // Primary Save CTA
        val saveBtn = Button(this).apply {
            text = "Сохранить стек"
            isAllCaps = false
            textSize = 15.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = WidgetConfigTheme.ctaBg(this@StackConfigActivity)
            setOnClickListener {
                val finalCards = orderedSelectedIds.ifEmpty { listOf("clock") }
                val newCfg = StackWidgetPrefs.Config(
                    title = titleInput.text.toString().trim(),
                    cards = finalCards,
                    switchMode = switchMode,
                    hideControls = hideControls,
                    looping = looping,
                    transition = transition,
                    useCustomStyle = true,
                    bgStyle = bgStyle,
                    bgColor = bgColor,
                    alphaPercent = alphaPercent,
                    borderAlphaPercent = borderAlphaPercent,
                    cornerDp = cornerDp,
                    accentColor = accentColor,
                    textColor = textColor,
                    textScalePercent = textScalePercent,
                    frostedGlass = frostedGlass,
                    edgeLight = edgeLight,
                    solidPanels = solidPanels
                )
                if (appWidgetId > 0) {
                    StackWidgetPrefs.saveFor(this@StackConfigActivity, appWidgetId, newCfg)
                    StackWidgetPrefs.setIndex(this@StackConfigActivity, appWidgetId, 0)
                    StackWidgetEngine.updateById(this@StackConfigActivity, appWidgetId)
                    setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
                } else {
                    StackWidgetPrefs.save(this@StackConfigActivity, finalCards, switchMode, hideControls, looping, transition)
                    StackWidgetEngine.updateAll(this@StackConfigActivity)
                    setResult(RESULT_OK)
                }
                Toast.makeText(this@StackConfigActivity, "Стек сохранён", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(
            saveBtn,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply { topMargin = dp(10) }
        )

        setContentView(root)
    }

    private fun rebuildDisplayedCards() {
        val byId = allCards.associateBy { it.id }
        val ordered = mutableListOf<StackCardMeta>()
        for (id in orderedSelectedIds) {
            byId[id]?.let { ordered.add(it) }
        }
        for (meta in allCards) {
            if (meta.id !in orderedSelectedIds) ordered.add(meta)
        }
        displayedCards = if (searchQuery.isEmpty()) ordered else ordered.filter {
            it.title.lowercase().contains(searchQuery) ||
                it.subtitle.lowercase().contains(searchQuery) ||
                it.id.lowercase().contains(searchQuery)
        }
    }

    private fun buildChipRow(
        options: List<Pair<String, String>>,
        getSelected: () -> String,
        onSelect: (String) -> Unit
    ): LinearLayout {
        val dp = { v: Int -> WidgetConfigTheme.dp(this, v) }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val btns = mutableListOf<Button>()
        fun refresh() {
            val activeKey = getSelected()
            options.forEachIndexed { i, (k, _) ->
                btns[i].background = WidgetConfigTheme.chipBg(this, k == activeKey)
                btns[i].setTextColor(if (k == activeKey) Color.WHITE else WidgetConfigTheme.TEXT_LABEL)
            }
        }
        options.forEachIndexed { i, (key, label) ->
            val b = Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(4), 0, dp(4), 0)
                setOnClickListener {
                    onSelect(key)
                    refresh()
                }
            }
            btns.add(b)
            row.addView(
                b,
                LinearLayout.LayoutParams(0, dp(38), 1f).apply {
                    if (i < options.lastIndex) rightMargin = dp(6)
                }
            )
        }
        refresh()
        return row
    }

    private inner class CardPickerAdapter : BaseAdapter() {
        override fun getCount(): Int = displayedCards.size
        override fun getItem(position: Int): Any = displayedCards[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val dp = { v: Int -> WidgetConfigTheme.dp(this@StackConfigActivity, v) }
            val meta = displayedCards[position]
            val selectedIdx = orderedSelectedIds.indexOf(meta.id)
            val isSelected = selectedIdx >= 0

            val row = LinearLayout(this@StackConfigActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = WidgetConfigTheme.rounded(
                    this@StackConfigActivity,
                    if (isSelected) Color.parseColor("#1B2844") else WidgetConfigTheme.BG_INPUT,
                    12f,
                    if (isSelected) WidgetConfigTheme.ACCENT else WidgetConfigTheme.STROKE_SUBTLE,
                    1
                )
                setPadding(dp(10), dp(8), dp(8), dp(8))
            }

            val cb = CheckBox(this@StackConfigActivity).apply {
                isChecked = isSelected
                isClickable = false
                isFocusable = false
                buttonTintList = android.content.res.ColorStateList.valueOf(
                    if (isSelected) WidgetConfigTheme.ACCENT_SOFT else WidgetConfigTheme.TEXT_MUTED
                )
            }
            row.addView(cb, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                rightMargin = dp(6)
            })

            val textCol = LinearLayout(this@StackConfigActivity).apply { orientation = LinearLayout.VERTICAL }
            textCol.addView(TextView(this@StackConfigActivity).apply {
                text = if (isSelected) "${selectedIdx + 1}. ${meta.title}" else meta.title
                setTextColor(WidgetConfigTheme.TEXT_PRIMARY)
                textSize = 13.5f
                typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            })
            textCol.addView(TextView(this@StackConfigActivity).apply {
                text = meta.subtitle
                setTextColor(WidgetConfigTheme.TEXT_MUTED)
                textSize = 11f
            })
            row.addView(textCol, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

            if (isSelected && searchQuery.isEmpty()) {
                val upBtn = TextView(this@StackConfigActivity).apply {
                    text = "▲"
                    gravity = Gravity.CENTER
                    textSize = 12f
                    setTextColor(if (selectedIdx > 0) Color.WHITE else Color.parseColor("#475569"))
                    background = WidgetConfigTheme.rounded(this@StackConfigActivity, WidgetConfigTheme.BG_CARD, 8f)
                    setPadding(dp(9), dp(6), dp(9), dp(6))
                    setOnClickListener {
                        if (selectedIdx > 0) {
                            orderedSelectedIds.removeAt(selectedIdx)
                            orderedSelectedIds.add(selectedIdx - 1, meta.id)
                            rebuildDisplayedCards()
                            notifyDataSetChanged()
                        }
                    }
                }
                val downBtn = TextView(this@StackConfigActivity).apply {
                    text = "▼"
                    gravity = Gravity.CENTER
                    textSize = 12f
                    setTextColor(if (selectedIdx < orderedSelectedIds.lastIndex) Color.WHITE else Color.parseColor("#475569"))
                    background = WidgetConfigTheme.rounded(this@StackConfigActivity, WidgetConfigTheme.BG_CARD, 8f)
                    setPadding(dp(9), dp(6), dp(9), dp(6))
                    setOnClickListener {
                        if (selectedIdx < orderedSelectedIds.lastIndex) {
                            orderedSelectedIds.removeAt(selectedIdx)
                            orderedSelectedIds.add(selectedIdx + 1, meta.id)
                            rebuildDisplayedCards()
                            notifyDataSetChanged()
                        }
                    }
                }
                row.addView(upBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    rightMargin = dp(4)
                })
                row.addView(downBtn)
            }

            if (isSelected && searchQuery.isEmpty()) {
                row.setOnLongClickListener { v ->
                    val clip = android.content.ClipData.newPlainText("card_idx", selectedIdx.toString())
                    val shadow = View.DragShadowBuilder(v)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                        v.startDragAndDrop(clip, shadow, selectedIdx, 0)
                    } else {
                        @Suppress("DEPRECATION")
                        v.startDrag(clip, shadow, selectedIdx, 0)
                    }
                    true
                }
                row.setOnDragListener { _, event ->
                    when (event.action) {
                        android.view.DragEvent.ACTION_DROP -> {
                            val fromIdx = (event.localState as? Int) ?: return@setOnDragListener false
                            if (fromIdx in orderedSelectedIds.indices && fromIdx != selectedIdx) {
                                val moved = orderedSelectedIds.removeAt(fromIdx)
                                orderedSelectedIds.add(selectedIdx.coerceIn(0, orderedSelectedIds.size), moved)
                                rebuildDisplayedCards()
                                notifyDataSetChanged()
                            }
                            true
                        }
                        else -> true
                    }
                }
            }

            row.setOnClickListener {
                if (isSelected) {
                    if (orderedSelectedIds.size <= 1) {
                        Toast.makeText(this@StackConfigActivity, "Нужна хотя бы 1 карточка в стеке", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    orderedSelectedIds.remove(meta.id)
                } else {
                    orderedSelectedIds.add(meta.id)
                }
                countText.text = "Выбрано виджетов: ${orderedSelectedIds.size}"
                rebuildDisplayedCards()
                notifyDataSetChanged()
            }
            return row
        }
    }
}
