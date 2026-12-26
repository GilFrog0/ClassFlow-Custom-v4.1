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
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class FolderConfigActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private var allApps: List<FolderAppEntry> = emptyList()
    private var filteredApps: List<FolderAppEntry> = emptyList()
    private val selectedPackages = LinkedHashSet<String>()

    private var gridRows = 3
    private var gridCols = 3
    private var overlayCols = 3
    private var iconSizeDp = 56
    private var iconShape = "squircle"
    private var showLabels = true
    private var showTitle = true
    private var sortMode = "manual"
    private var useThemeStyle = false
    private var bgStyle = "none"
    private var bgColor = 0xFF202126.toInt()
    private var alphaPercent = 78
    private var cornerDp = 32
    private var strokeAlpha = 10
    private var dimPercent = 74
    private var splitCount = 2

    private lateinit var adapter: AppListAdapter
    private lateinit var countText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val cfg = FolderStore.load(this, appWidgetId)
        gridRows = cfg.rows
        gridCols = cfg.cols
        overlayCols = cfg.overlayCols
        iconSizeDp = cfg.iconSizeDp
        iconShape = cfg.iconShape
        showLabels = cfg.showLabels
        showTitle = cfg.showTitle
        sortMode = cfg.sortMode
        useThemeStyle = cfg.useThemeStyle
        bgStyle = cfg.bgStyle
        bgColor = cfg.bgColor
        alphaPercent = cfg.alphaPercent
        cornerDp = cfg.cornerDp
        strokeAlpha = cfg.strokeAlpha
        dimPercent = cfg.dimPercent
        splitCount = cfg.splitCount
        selectedPackages.addAll(cfg.packages)

        allApps = FolderStore.queryLaunchableApps(this)
        filteredApps = allApps

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F1014"))
            setPadding(dp(16), dp(18), dp(16), dp(12))
        }

        val header = TextView(this).apply {
            text = if (intent?.getBooleanExtra("cf_is_container", false) == true) "Весь виджет (мульти-папка)" else "Настройка папки"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(header)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val titleInput = EditText(this).apply {
            hint = "Имя папки"
            setText(cfg.title)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#8892A6"))
            background = cardBg("#202126", 14f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isSingleLine = true
        }
        body.addView(titleInput, lpMatchWrap(bottom = 10))

        // Background style strip with visual mini-previews (none + 25 gallery styles)
        body.addView(sectionLabel("Фон карточки (${WidgetStyleGallery.styles.size} стилей)"))
        val bgScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val bgRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val bgChoices = listOf("none" to "Цвет") + WidgetStyleGallery.styles.map { it.key to it.title }
        val bgCards = mutableListOf<FrameLayout>()

        fun borderCard(active: Boolean): GradientDrawable = GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
            cornerRadius = 12f * resources.displayMetrics.density
            setStroke(
                dp(if (active) 2 else 1),
                if (active) Color.parseColor("#60A5FA") else Color.parseColor("#38FFFFFF")
            )
        }

        fun refreshBgCards() {
            bgChoices.forEachIndexed { idx, (key, _) ->
                bgCards[idx].foreground = borderCard(bgStyle == key)
            }
        }

        for ((key, label) in bgChoices) {
            val card = FrameLayout(this).apply {
                background = cardBg("#1E222B", 12f)
                clipToOutline = true
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    bgStyle = key
                    refreshBgCards()
                }
            }
            val resId = WidgetStyleGallery.drawableFor(key)
            if (resId != null) {
                val thumb = ImageView(this).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageResource(resId)
                }
                card.addView(
                    thumb,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
            }
            val caption = TextView(this).apply {
                text = label
                textSize = 9.5f
                maxLines = 2
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(4), dp(3), dp(4), dp(4))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#9E000000"))
                    val r = 12f * resources.displayMetrics.density
                    cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
                }
            }
            card.addView(
                caption,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM
                )
            )
            bgCards.add(card)
            bgRow.addView(
                card,
                LinearLayout.LayoutParams(dp(86), dp(68)).apply { rightMargin = dp(8) }
            )
        }
        refreshBgCards()
        bgScroll.addView(bgRow)
        body.addView(bgScroll, lpMatchWrap(bottom = 12))

        // Icon shape & sort
        body.addView(sectionLabel("Форма иконок в окне папки"))
        val shapes = listOf("squircle" to "Сквиркл", "circle" to "Круг", "square" to "Квадрат", "system" to "Система")
        val shapeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val shapeButtons = mutableListOf<Button>()
        fun refreshShapes() {
            shapes.forEachIndexed { i, (k, _) ->
                shapeButtons[i].background = cardBg(if (iconShape == k) "#3B82F6" else "#202126", 12f)
                shapeButtons[i].setTextColor(Color.WHITE)
            }
        }
        for ((k, lbl) in shapes) {
            val b = Button(this).apply {
                text = lbl
                isAllCaps = false
                textSize = 11.5f
                setOnClickListener {
                    iconShape = k
                    refreshShapes()
                }
            }
            shapeButtons.add(b)
            shapeRow.addView(b, LinearLayout.LayoutParams(0, dp(36), 1f).apply { rightMargin = dp(4) })
        }
        refreshShapes()
        body.addView(shapeRow, lpMatchWrap(bottom = 10))

        // Sliders
        body.addView(makeSlider("Колонки в открытой папке", 2, 5, overlayCols) { overlayCols = it })
        body.addView(makeSlider("Размер иконок (dp)", 40, 72, iconSizeDp) { iconSizeDp = it })
        body.addView(makeSlider("Прозрачность фона (%)", 0, 100, alphaPercent) { alphaPercent = it })
        body.addView(makeSlider("Скругление углов (dp)", 0, 44, cornerDp) { cornerDp = it })
        body.addView(makeSlider("Прозрачность контура (%)", 0, 100, strokeAlpha) { strokeAlpha = it })
        body.addView(makeSlider("Затемнение фона (%)", 0, 95, dimPercent) { dimPercent = it })

        // Switches
        body.addView(Switch(this).apply {
            text = "Показывать подписи приложений"
            setTextColor(Color.WHITE)
            isChecked = showLabels
            setOnCheckedChangeListener { _, checked -> showLabels = checked }
        })
        body.addView(Switch(this).apply {
            text = "Показывать имя папки сверху"
            setTextColor(Color.WHITE)
            isChecked = showTitle
            setOnCheckedChangeListener { _, checked -> showTitle = checked }
        })
        body.addView(Switch(this).apply {
            text = "Сортировать по алфавиту (А–Я)"
            setTextColor(Color.WHITE)
            isChecked = sortMode == "az"
            setOnCheckedChangeListener { _, checked -> sortMode = if (checked) "az" else "manual" }
        })

        // Grid presets for widget tile preview
        body.addView(sectionLabel("Сетка на виджете (для 2×2 / 3×3)"))
        val gridRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val gridPresets = listOf("2×2" to (2 to 2), "3×3" to (3 to 3), "2×3" to (2 to 3), "4×4" to (4 to 4))
        val gridButtons = mutableListOf<Button>()
        fun refreshGridButtons() {
            gridPresets.forEachIndexed { idx, (_, pair) ->
                val active = gridRows == pair.first && gridCols == pair.second
                gridButtons[idx].background = cardBg(if (active) "#3B82F6" else "#202126", 12f)
                gridButtons[idx].setTextColor(Color.WHITE)
            }
        }
        for ((label, pair) in gridPresets) {
            val btn = Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 12f
                setOnClickListener {
                    gridRows = pair.first
                    gridCols = pair.second
                    refreshGridButtons()
                }
            }
            gridButtons.add(btn)
            gridRow.addView(btn, LinearLayout.LayoutParams(0, dp(36), 1f).apply { rightMargin = dp(4) })
        }
        refreshGridButtons()
        body.addView(gridRow, lpMatchWrap(bottom = 12))

        // App search + independently scrollable list (fixes ScrollView intercept bug)
        countText = TextView(this).apply {
            text = "Выбрано приложений: ${selectedPackages.size}"
            setTextColor(Color.parseColor("#93C5FD"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(6))
        }
        body.addView(countText)

        val searchInput = EditText(this).apply {
            hint = "Поиск приложения..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#8892A6"))
            background = cardBg("#202126", 12f)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            isSingleLine = true
        }
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase() ?: ""
                filteredApps = if (q.isEmpty()) allApps else allApps.filter {
                    it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                }
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        body.addView(searchInput, lpMatchWrap(bottom = 8))

        val listView = ListView(this).apply {
            divider = null
            dividerHeight = dp(4)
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
        adapter = AppListAdapter()
        listView.adapter = adapter
        body.addView(listView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(360)))

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val saveBtn = Button(this).apply {
            text = "Сохранить папку"
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = cardBg("#3B82F6", 14f)
            setOnClickListener {
                val newCfg = FolderConfig(
                    title = titleInput.text.toString().trim(),
                    rows = gridRows,
                    cols = gridCols,
                    showLabels = showLabels,
                    alphaPercent = alphaPercent,
                    cornerDp = cornerDp,
                    bgColor = bgColor,
                    useThemeStyle = useThemeStyle,
                    packages = selectedPackages.toList(),
                    bgStyle = bgStyle,
                    strokeAlpha = strokeAlpha,
                    dimPercent = dimPercent,
                    overlayCols = overlayCols,
                    iconSizeDp = iconSizeDp,
                    iconShape = iconShape,
                    showTitle = showTitle,
                    titleColor = Color.WHITE,
                    sortMode = sortMode,
                    splitCount = splitCount
                )
                FolderStore.save(this@FolderConfigActivity, appWidgetId, newCfg)
                FolderWidgetUpdater.updateAll(this@FolderConfigActivity)
                SplitFolderUpdater.updateAll(this@FolderConfigActivity)
                val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                setResult(RESULT_OK, resultValue)
                Toast.makeText(this@FolderConfigActivity, "Папка сохранена", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(saveBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(10) })

        setContentView(root)
    }

    private fun sectionLabel(text: String): TextView = TextView(this).apply {
        this.text = text
        setTextColor(Color.parseColor("#CBD5E1"))
        textSize = 12.5f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(4), 0, dp(6))
    }

    private fun makeSlider(label: String, min: Int, max: Int, value: Int, onChange: (Int) -> Unit): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(2), 0, dp(4))
        }
        val tv = TextView(this).apply {
            text = "$label: $value"
            setTextColor(Color.WHITE)
            textSize = 12.5f
        }
        val sb = SeekBar(this).apply {
            this.max = max - min
            progress = (value - min).coerceIn(0, max - min)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, p: Int, fromUser: Boolean) {
                    val v = p + min
                    tv.text = "$label: $v"
                    onChange(v)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        box.addView(tv)
        box.addView(sb)
        return box
    }

    private fun cardBg(hex: String, radiusDp: Float): GradientDrawable = GradientDrawable().apply {
        setColor(Color.parseColor(hex))
        cornerRadius = radiusDp * resources.displayMetrics.density
    }

    private fun lpMatchWrap(bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(bottom)
        }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private inner class AppListAdapter : BaseAdapter() {
        override fun getCount(): Int = filteredApps.size
        override fun getItem(position: Int): Any = filteredApps[position]
        override fun getItemId(position: Int): Long = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val entry = filteredApps[position]
            val row = LinearLayout(this@FolderConfigActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = cardBg("#202126", 12f)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            }
            val icon = ImageView(this@FolderConfigActivity).apply {
                FolderStore.loadCachedIcon(this@FolderConfigActivity, entry.packageName, 96)?.let {
                    setImageBitmap(it)
                }
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(10) })
            val label = TextView(this@FolderConfigActivity).apply {
                text = entry.label
                setTextColor(Color.WHITE)
                textSize = 13.5f
            }
            row.addView(label, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            val cb = CheckBox(this@FolderConfigActivity).apply {
                isChecked = selectedPackages.contains(entry.packageName)
                isClickable = false
                isFocusable = false
            }
            row.addView(cb)
            row.setOnClickListener {
                if (selectedPackages.contains(entry.packageName)) selectedPackages.remove(entry.packageName)
                else selectedPackages.add(entry.packageName)
                cb.isChecked = selectedPackages.contains(entry.packageName)
                countText.text = "Выбрано приложений: ${selectedPackages.size}"
            }
            return row
        }
    }
}
