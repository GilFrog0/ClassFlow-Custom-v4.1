package com.classflow.classflow.widget

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

/**
 * One UI-style folder popup overlay (adaptive height, centered editable title above card,
 * quick + and style buttons above-right, customizable translucent card near the thumb).
 */
class FolderOverlayActivity : Activity() {
    private var folderId = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var cfg: FolderConfig

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        folderId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        render()
    }

    override fun onResume() {
        super.onResume()
        if (folderId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            render()
        }
    }

    private fun render() {
        cfg = FolderStore.load(this, folderId)
        val dimAlpha = ((cfg.dimPercent.coerceIn(0, 95) * 255) / 100)
        window.setBackgroundDrawable(ColorDrawable(Color.argb(dimAlpha, 7, 9, 13)))

        val outer = FrameLayout(this).apply {
            setOnClickListener { finish() }
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setOnClickListener { /* keep open when tapping inside header/card */ }
        }

        // Centered large editable folder title (like One UI)
        if (cfg.showTitle) {
            val titleView = TextView(this).apply {
                text = cfg.title.ifBlank { "Имя папки" }
                setTextColor(
                    if (cfg.title.isBlank()) Color.argb(175, 255, 255, 255) else cfg.titleColor
                )
                textSize = 26f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(8), dp(16), dp(12))
                setOnClickListener { showRenameDialog() }
            }
            container.addView(titleView, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            })
        }

        // Action row right above card: (+) add apps, (○) color/style, (⚙) full config
        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), dp(12))
        }

        actionsRow.addView(circleActionBtn("+", 22f) {
            showQuickAddDialog()
        }, LinearLayout.LayoutParams(dp(40), dp(40)).apply { rightMargin = dp(10) })

        actionsRow.addView(circleRingBtn {
            showQuickStyleDialog()
        }, LinearLayout.LayoutParams(dp(40), dp(40)).apply { rightMargin = dp(10) })

        actionsRow.addView(circleActionBtn("⚙", 16f) {
            val i = Intent(this@FolderOverlayActivity, FolderConfigActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, folderId)
            }
            startActivity(i)
        }, LinearLayout.LayoutParams(dp(40), dp(40)))

        container.addView(actionsRow, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        // Adaptive translucent rounded card (One UI style)
        val alpha255 = ((cfg.alphaPercent.coerceIn(10, 100) * 255) / 100)
        val fillColor = Color.argb(alpha255, Color.red(cfg.bgColor), Color.green(cfg.bgColor), Color.blue(cfg.bgColor))
        val strokeColor = Color.argb(((cfg.strokeAlpha.coerceIn(0, 100) * 255) / 100), 255, 255, 255)

        val card = FrameLayout(this).apply {
            val useFrost = ExtraWidgetPrefs.load(this@FolderOverlayActivity).frostedGlass
            if (cfg.bgStyle != "none" || useFrost) {
                try {
                    val bmp = WidgetStyleGallery.render(
                        context = this@FolderOverlayActivity,
                        bgStyle = cfg.bgStyle,
                        widthDp = 340f,
                        heightDp = 380f,
                        cornerDp = cfg.cornerDp,
                        fallbackBgColor = fillColor,
                        borderColor = strokeColor,
                        alphaPercent = cfg.alphaPercent,
                        frosted = useFrost
                    )
                    background = BitmapDrawable(resources, bmp)
                } catch (_: Exception) {
                    background = roundedBg(fillColor, cfg.cornerDp.toFloat(), strokeColor)
                }
            } else {
                background = roundedBg(fillColor, cfg.cornerDp.toFloat(), strokeColor)
            }
            setPadding(dp(14), dp(18), dp(14), dp(18))
            setOnClickListener { /* keep open */ }
        }

        val ordered = FolderStore.orderedPackages(this, cfg)
        if (ordered.isEmpty()) {
            val emptyWrap = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(12), dp(18), dp(12), dp(18))
                setOnClickListener { showQuickAddDialog() }
            }
            val ghostRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            repeat(3) { idx ->
                val ghost = TextView(this).apply {
                    text = if (idx == 1) "+" else ""
                    textSize = 22f
                    setTextColor(Color.argb(180, 255, 255, 255))
                    gravity = Gravity.CENTER
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(16).toFloat()
                        setColor(Color.argb(26, 255, 255, 255))
                        setStroke(dp(1), Color.argb(55, 255, 255, 255))
                    }
                }
                ghostRow.addView(ghost, LinearLayout.LayoutParams(dp(58), dp(58)).apply {
                    leftMargin = dp(8)
                    rightMargin = dp(8)
                })
            }
            emptyWrap.addView(ghostRow)
            val emptyLbl = TextView(this).apply {
                text = "Папка пуста — нажми, чтобы добавить приложения"
                setTextColor(Color.parseColor("#CBD5E1"))
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(14), dp(8), 0)
            }
            emptyWrap.addView(emptyLbl)
            card.addView(emptyWrap, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        } else {
            val cols = cfg.overlayCols.coerceIn(2, 5)
            val rowsNeeded = (ordered.size + cols - 1) / cols
            val iconSize = dp(cfg.iconSizeDp.coerceIn(40, 72))
            val dm = resources.displayMetrics
            val availWidth = (dm.widthPixels - dp(68)).coerceAtLeast(dp(200))
            val cellWidth = availWidth / cols
            val maxCardHeight = (dm.heightPixels * 0.56f).toInt()

            val grid = GridLayout(this).apply {
                columnCount = cols
                useDefaultMargins = false
            }

            for (pkg in ordered) {
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(dp(4), dp(10), dp(4), dp(10))
                    setOnClickListener {
                        packageManager.getLaunchIntentForPackage(pkg)?.let { li ->
                            li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(li)
                        }
                        finish()
                    }
                    setOnLongClickListener {
                        confirmRemoveApp(pkg)
                        true
                    }
                }
                val rawIcon = FolderStore.loadCachedIcon(this, pkg, 144)
                val iconView = ImageView(this).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    if (rawIcon != null) {
                        setImageBitmap(FolderStore.shapeIcon(rawIcon, cfg.iconShape))
                    }
                }
                cell.addView(iconView, LinearLayout.LayoutParams(iconSize, iconSize))

                if (cfg.showLabels) {
                    val lbl = TextView(this).apply {
                        text = FolderStore.appLabel(this@FolderOverlayActivity, pkg)
                        setTextColor(Color.WHITE)
                        textSize = 11.5f
                        gravity = Gravity.CENTER
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                        setPadding(dp(2), dp(6), dp(2), 0)
                    }
                    cell.addView(lbl, LinearLayout.LayoutParams(cellWidth - dp(8), ViewGroup.LayoutParams.WRAP_CONTENT))
                }
                grid.addView(cell, GridLayout.LayoutParams().apply {
                    width = cellWidth
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                })
            }

            val estRowHeight = iconSize + dp(if (cfg.showLabels) 42 else 22)
            val estTotalHeight = rowsNeeded * estRowHeight + dp(36)
            val scroll = ScrollView(this).apply {
                isVerticalScrollBarEnabled = false
                addView(grid)
            }
            val heightParam = if (estTotalHeight > maxCardHeight) {
                maxCardHeight
            } else {
                ViewGroup.LayoutParams.WRAP_CONTENT
            }
            card.addView(scroll, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                heightParam
            ))
        }

        container.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        outer.addView(container, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        ))

        setContentView(outer)
    }

    private fun circleActionBtn(symbol: String, sizeSp: Float, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = symbol
            textSize = sizeSp
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(64, 255, 255, 255))
                setStroke(dp(1), Color.argb(140, 255, 255, 255))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun circleRingBtn(onClick: () -> Unit): View {
        return View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(190, Color.red(cfg.bgColor), Color.green(cfg.bgColor), Color.blue(cfg.bgColor)))
                setStroke(dp(2), Color.WHITE)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun roundedBg(fill: Int, radiusDp: Float, stroke: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radiusDp * resources.displayMetrics.density
            if (Color.alpha(stroke) > 0) setStroke(dp(1), stroke)
        }
    }

    private fun saveAndRefresh(newCfg: FolderConfig) {
        FolderStore.save(this, folderId, newCfg)
        FolderWidgetUpdater.updateAll(this)
        SplitFolderUpdater.updateAll(this)
        render()
    }

    private fun showRenameDialog() {
        val input = EditText(this).apply {
            setText(cfg.title)
            hint = "Имя папки"
            isSingleLine = true
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Название папки")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                saveAndRefresh(cfg.copy(title = input.text.toString().trim()))
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun confirmRemoveApp(pkg: String) {
        val name = FolderStore.appLabel(this, pkg)
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Убрать «$name»?")
            .setPositiveButton("Убрать") { _, _ ->
                saveAndRefresh(cfg.copy(packages = cfg.packages.filterNot { it == pkg }))
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showQuickAddDialog() {
        val allApps = FolderStore.queryLaunchableApps(this)
        var filtered = allApps
        val selected = LinkedHashSet(cfg.packages)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(8))
        }
        val search = EditText(this).apply {
            hint = "Поиск приложения..."
            isSingleLine = true
        }
        root.addView(search)

        val listView = ListView(this)
        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = filtered.size
            override fun getItem(position: Int): Any = filtered[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val entry = filtered[position]
                val row = LinearLayout(this@FolderOverlayActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(4), dp(8), dp(4), dp(8))
                }
                val icon = ImageView(this@FolderOverlayActivity).apply {
                    FolderStore.loadCachedIcon(this@FolderOverlayActivity, entry.packageName, 72)?.let {
                        setImageBitmap(it)
                    }
                }
                row.addView(icon, LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(10) })
                val lbl = TextView(this@FolderOverlayActivity).apply {
                    text = entry.label
                    setTextColor(Color.WHITE)
                    textSize = 14f
                }
                row.addView(lbl, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val cb = CheckBox(this@FolderOverlayActivity).apply {
                    isChecked = selected.contains(entry.packageName)
                    isFocusable = false
                    isClickable = false
                }
                row.addView(cb)
                row.setOnClickListener {
                    if (selected.contains(entry.packageName)) selected.remove(entry.packageName)
                    else selected.add(entry.packageName)
                    cb.isChecked = selected.contains(entry.packageName)
                }
                return row
            }
        }
        listView.adapter = adapter
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase() ?: ""
                filtered = if (q.isEmpty()) allApps else allApps.filter {
                    it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                }
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        root.addView(listView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(340)))

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Приложения в папке")
            .setView(root)
            .setPositiveButton("Сохранить") { _, _ ->
                saveAndRefresh(cfg.copy(packages = selected.toList()))
                Toast.makeText(this, "Сохранено: ${selected.size}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showQuickStyleDialog() {
        var newColor = cfg.bgColor
        var newAlpha = cfg.alphaPercent
        var newCorner = cfg.cornerDp
        var newCols = cfg.overlayCols
        var newShape = cfg.iconShape

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(8))
        }

        val swatches = listOf(
            0xFF202126.toInt(),
            0xFF0A0A0D.toInt(),
            0xFF1E293B.toInt(),
            0xFF2E1065.toInt(),
            0xFF064E3B.toInt(),
            0xFF4C0519.toInt(),
            0xFFF1F5F9.toInt()
        )
        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 0, 0, dp(12))
        }
        val dotViews = mutableListOf<View>()
        fun refreshDots() {
            swatches.forEachIndexed { i, col ->
                dotViews[i].background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(col)
                    if (newColor == col) setStroke(dp(3), Color.parseColor("#3B82F6"))
                    else setStroke(dp(1), Color.argb(90, 255, 255, 255))
                }
            }
        }
        for (col in swatches) {
            val dot = View(this).apply {
                setOnClickListener {
                    newColor = col
                    refreshDots()
                }
            }
            dotViews.add(dot)
            colorRow.addView(dot, LinearLayout.LayoutParams(dp(30), dp(30)).apply {
                leftMargin = dp(5)
                rightMargin = dp(5)
            })
        }
        refreshDots()
        root.addView(colorRow)

        val alphaLbl = TextView(this).apply {
            text = "Непрозрачность: $newAlpha%"
            setTextColor(Color.WHITE)
            textSize = 13f
        }
        root.addView(alphaLbl)
        root.addView(SeekBar(this).apply {
            max = 100
            progress = newAlpha
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    newAlpha = p.coerceIn(10, 100)
                    alphaLbl.text = "Непрозрачность: $newAlpha%"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        val cornerLbl = TextView(this).apply {
            text = "Скругление: ${newCorner}dp"
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(0, dp(8), 0, 0)
        }
        root.addView(cornerLbl)
        root.addView(SeekBar(this).apply {
            max = 44
            progress = newCorner
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    newCorner = p.coerceIn(0, 44)
                    cornerLbl.text = "Скругление: ${newCorner}dp"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        val colsLbl = TextView(this).apply {
            text = "Колонки в окне: $newCols"
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(0, dp(8), 0, 0)
        }
        root.addView(colsLbl)
        root.addView(SeekBar(this).apply {
            max = 3
            progress = (newCols - 2).coerceIn(0, 3)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    newCols = p + 2
                    colsLbl.text = "Колонки в окне: $newCols"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Стиль папки")
            .setView(root)
            .setPositiveButton("Применить") { _, _ ->
                saveAndRefresh(
                    cfg.copy(
                        bgColor = newColor,
                        bgStyle = "none",
                        alphaPercent = newAlpha,
                        cornerDp = newCorner,
                        overlayCols = newCols,
                        iconShape = newShape
                    )
                )
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
