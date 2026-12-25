package com.classflow.classflow.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.classflow.classflow.MainActivity
import com.classflow.classflow.widget.WidgetStyleGallery
import java.io.File
import kotlin.math.abs

class ClassFlowKeyboardService : InputMethodService() {
    private enum class Page { LETTERS, SYMBOLS, SYMBOLS_ALT, EMOJI, CLIPBOARD }

    private var cfg = KeyboardPrefs.Config()
    private var page = Page.LETTERS
    private var shifted = false
    private var capsLock = false
    private var lastShiftTapMs = 0L
    private var currentImeAction = EditorInfo.IME_ACTION_DONE
    private var isPasswordField = false
    private var showEditorRow = false
    private var lastWordBuffer = StringBuilder()

    private lateinit var rootFrame: FrameLayout
    private lateinit var bgImageView: ImageView
    private lateinit var particleView: KeyboardParticleView
    private lateinit var contentColumn: LinearLayout
    private lateinit var keyArea: LinearLayout
    private var previewPopup: PopupWindow? = null
    private var previewText: TextView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var repeatRunnable: Runnable? = null

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (!cfg.clipboardEnabled || isPasswordField) return@OnPrimaryClipChangedListener
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return@OnPrimaryClipChangedListener
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: return@OnPrimaryClipChangedListener
        KeyboardPrefs.pushClipboard(this, text)
    }

    private val ruRows = listOf(
        listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
        listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
        listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю")
    )
    private val enRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )
    private val symRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "₽", "_", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?")
    )
    private val symAltRows = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ"),
        listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\"),
        listOf("%", "©", "®", "™", "✓", "[", "]")
    )
    private val extraMap = mapOf(
        "й" to "1", "ц" to "2", "у" to "3", "к" to "4", "е" to "5", "н" to "6",
        "г" to "7", "ш" to "8", "щ" to "9", "з" to "0", "х" to "ъ",
        "ф" to "@", "ы" to "#", "в" to "₽", "а" to "_", "п" to "&", "р" to "-",
        "о" to "+", "л" to "(", "д" to ")", "ж" to "/", "э" to "ё",
        "я" to "*", "ч" to "\"", "с" to "'", "м" to ":", "и" to ";", "т" to "!", "ь" to "?",
        "q" to "1", "w" to "2", "e" to "3", "r" to "4", "t" to "5",
        "y" to "6", "u" to "7", "i" to "8", "o" to "9", "p" to "0",
        "a" to "@", "s" to "#", "d" to "$", "f" to "_", "g" to "&", "h" to "-",
        "j" to "+", "k" to "(", "l" to ")",
        "z" to "*", "x" to "\"", "c" to "'", "v" to ":", "b" to ";", "n" to "!", "m" to "?"
    )
    private val emojiList = listOf(
        "😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😎", "🤩", "🥳",
        "🤔", "😅", "😭", "😡", "🤯", "🥺", "😴", "🤗", "🤝", "👍",
        "👎", "👏", "🙌", "🔥", "✨", "❤️", "💙", "💜", "💚", "💯",
        "⚡", "🎉", "🎮", "🎵", "📚", "☀️", "🌙", "❄️", "🌧️", "🍂"
    )

    override fun onCreate() {
        super.onCreate()
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.addPrimaryClipChangedListener(clipListener)
    }

    override fun onDestroy() {
        stopRepeat()
        dismissPreview()
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.removePrimaryClipChangedListener(clipListener)
        super.onDestroy()
    }

    override fun onCreateInputView(): View {
        cfg = KeyboardPrefs.load(this)
        showEditorRow = cfg.editorToolbar

        rootFrame = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        bgImageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        rootFrame.addView(bgImageView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        particleView = KeyboardParticleView(this)
        rootFrame.addView(particleView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        contentColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        keyArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentColumn.addView(keyArea)
        rootFrame.addView(contentColumn)

        applyThemeBackground()
        rebuildUi()
        return rootFrame
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        cfg = KeyboardPrefs.load(this)
        showEditorRow = cfg.editorToolbar
        page = Page.LETTERS
        lastWordBuffer.setLength(0)

        val type = info?.inputType ?: 0
        val variation = type and InputType.TYPE_MASK_VARIATION
        isPasswordField = (type and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT &&
            (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) ||
            (type and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        currentImeAction = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        if (currentImeAction == EditorInfo.IME_ACTION_NONE || currentImeAction == EditorInfo.IME_ACTION_UNSPECIFIED) {
            currentImeAction = EditorInfo.IME_ACTION_DONE
        }
        if (this::rootFrame.isInitialized) {
            applyThemeBackground()
            rebuildUi()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopRepeat()
        dismissPreview()
        super.onFinishInputView(finishingInput)
    }

    private fun dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density).toInt()

    private fun isLightTheme(): Boolean = cfg.themeId == "winter_frost"

    private fun keyBgColor(): Int {
        val alpha = ((cfg.keyAlphaPercent.coerceIn(35, 100) * 255) / 100)
        return when (cfg.themeId) {
            "winter_frost" -> Color.argb(alpha, 255, 255, 255)
            "liquid_glass" -> Color.argb((alpha * 0.65f).toInt(), 42, 48, 62)
            "aurora" -> Color.argb((alpha * 0.72f).toInt(), 20, 32, 48)
            "sakura" -> Color.argb((alpha * 0.72f).toInt(), 48, 28, 42)
            "neon_cyber" -> Color.argb((alpha * 0.76f).toInt(), 24, 20, 44)
            "custom_photo" -> Color.argb((alpha * 0.68f).toInt(), 24, 26, 34)
            else -> Color.argb(alpha, 42, 45, 54)
        }
    }

    private fun fnKeyBgColor(): Int {
        val alpha = ((cfg.keyAlphaPercent.coerceIn(35, 100) * 255) / 100)
        return if (isLightTheme()) {
            Color.argb((alpha * 0.85f).toInt(), 216, 224, 236)
        } else {
            Color.argb((alpha * 0.82f).toInt(), 28, 31, 40)
        }
    }

    private fun keyTextColor(): Int = if (isLightTheme()) Color.rgb(18, 24, 38) else Color.WHITE
    private fun subTextColor(): Int = if (isLightTheme()) Color.argb(150, 30, 41, 59) else Color.argb(165, 226, 232, 240)
    private fun accentColor(): Int = when (cfg.themeId) {
        "sakura" -> Color.rgb(244, 114, 182)
        "aurora" -> Color.rgb(45, 212, 191)
        "neon_cyber" -> Color.rgb(168, 85, 247)
        else -> Color.rgb(59, 130, 246)
    }

    private fun applyThemeBackground() {
        val fallbackColor = if (isLightTheme()) Color.rgb(228, 236, 248) else Color.rgb(18, 20, 26)
        rootFrame.setBackgroundColor(fallbackColor)
        bgImageView.setImageBitmap(null)
        bgImageView.setColorFilter(if (isLightTheme()) 0x22FFFFFF else 0x55000000)

        if (cfg.themeId == "custom_photo" && cfg.customPhotoPath.isNotEmpty()) {
            val f = File(cfg.customPhotoPath)
            if (f.exists()) {
                val bmp = BitmapFactory.decodeFile(f.absolutePath)
                if (bmp != null) {
                    bgImageView.setImageBitmap(bmp)
                }
            }
        } else {
            val resId = WidgetStyleGallery.drawableFor(cfg.themeId)
            if (resId != null) {
                try {
                    val bmp = BitmapFactory.decodeResource(resources, resId, BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    })
                    if (bmp != null) bgImageView.setImageBitmap(bmp)
                } catch (_: Exception) {}
            }
        }
        particleView.setEffect(cfg.animEffect)
    }

    private fun keyDrawable(color: Int, cornerDp: Float = 8f, stroke: Boolean = false): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(cornerDp).toFloat()
            setColor(color)
            if (stroke) {
                setStroke(dp(1), if (isLightTheme()) 0x22000000 else 0x26FFFFFF)
            }
        }

    private fun feedback(view: View) {
        if (cfg.haptic) {
            view.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
            )
        }
        if (cfg.sound) {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.45f)
        }
    }

    private fun showPreview(anchor: View, label: String) {
        if (!cfg.keyPreview) return
        val tv = previewText ?: TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(keyTextColor())
            background = keyDrawable(if (isLightTheme()) Color.WHITE else Color.rgb(32, 36, 48), 10f, true)
            elevation = dp(6).toFloat()
        }.also { previewText = it }
        tv.text = label
        tv.setTextColor(keyTextColor())
        val pop = previewPopup ?: PopupWindow(tv, dp(48), dp(52), false).also {
            it.isTouchable = false
            previewPopup = it
        }
        try {
            val loc = IntArray(2)
            anchor.getLocationInWindow(loc)
            val x = loc[0] + (anchor.width - dp(48)) / 2
            val y = loc[1] - dp(56)
            if (pop.isShowing) {
                pop.update(x, y, dp(48), dp(52))
            } else {
                pop.showAtLocation(rootFrame, Gravity.NO_GRAVITY, x, y)
            }
        } catch (_: Exception) {}
    }

    private fun dismissPreview() {
        try {
            previewPopup?.dismiss()
        } catch (_: Exception) {}
    }

    private fun rebuildUi() {
        contentColumn.setPadding(dp(4), dp(4), dp(4), dp(cfg.bottomPaddingDp + 4))
        keyArea.removeAllViews()

        if (cfg.suggestionBar) {
            keyArea.addView(buildToolbar())
        }
        if (showEditorRow) {
            keyArea.addView(buildEditorRow())
        }

        when (page) {
            Page.EMOJI -> keyArea.addView(buildEmojiPanel())
            Page.CLIPBOARD -> keyArea.addView(buildClipboardPanel())
            else -> {
                if (cfg.numberRow && page == Page.LETTERS) {
                    keyArea.addView(buildSimpleRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), 34))
                }
                val rows = when (page) {
                    Page.SYMBOLS -> symRows
                    Page.SYMBOLS_ALT -> symAltRows
                    else -> if (cfg.activeLang == "en") enRows else ruRows
                }
                val letterAreaH = (cfg.heightDp - (if (cfg.suggestionBar) 38 else 0) - (if (showEditorRow) 34 else 0) - (if (cfg.numberRow && page == Page.LETTERS) 36 else 0)).coerceAtLeast(156)
                val rowH = (letterAreaH / 4).coerceIn(38, 60)

                rows.forEachIndexed { idx, keys ->
                    if (idx == 2) {
                        keyArea.addView(buildShiftRow(keys, rowH))
                    } else {
                        keyArea.addView(buildSimpleRow(keys, rowH))
                    }
                }
                keyArea.addView(buildBottomRow(rowH))
            }
        }
    }

    private fun buildToolbar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36))
            setPadding(dp(2), dp(0), dp(2), dp(2))
        }
        fun toolBtn(label: String, active: Boolean = false, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(if (active) accentColor() else keyTextColor())
                background = keyDrawable(if (active) 0x263B82F6 else 0x00000000, 8f)
                layoutParams = LinearLayout.LayoutParams(0, dp(32), 1f).apply {
                    setMargins(dp(2), 0, dp(2), 0)
                }
                setOnClickListener { feedback(it); onClick() }
            }
        }
        bar.addView(toolBtn("⚙") {
            val i = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("open_keyboard_settings", true)
            }
            startActivity(i)
        })
        bar.addView(toolBtn("😀", page == Page.EMOJI) {
            page = if (page == Page.EMOJI) Page.LETTERS else Page.EMOJI
            rebuildUi()
        })
        if (cfg.clipboardEnabled) {
            bar.addView(toolBtn("📋", page == Page.CLIPBOARD) {
                page = if (page == Page.CLIPBOARD) Page.LETTERS else Page.CLIPBOARD
                rebuildUi()
            })
        }
        bar.addView(toolBtn("↔", showEditorRow) {
            showEditorRow = !showEditorRow
            rebuildUi()
        })
        bar.addView(toolBtn("🎨") {
            val themes = listOf("dark", "liquid_glass", "winter_frost", "aurora", "sakura", "neon_cyber")
            val next = themes[(themes.indexOf(cfg.themeId) + 1) % themes.size]
            cfg = cfg.copy(themeId = next)
            KeyboardPrefs.saveFromMap(this, mapOf("themeId" to next))
            applyThemeBackground()
            rebuildUi()
        })
        bar.addView(toolBtn("🎤") {
            Toast.makeText(this, "Голосовой ввод: бета • отключено", Toast.LENGTH_SHORT).show()
        })
        return bar
    }

    private fun buildEditorRow(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32))
            setPadding(dp(2), 0, dp(2), dp(2))
        }
        fun btn(label: String, weight: Float = 1f, onClick: () -> Unit): TextView = TextView(this).apply {
            text = label
            textSize = 11.5f
            gravity = Gravity.CENTER
            setTextColor(keyTextColor())
            background = keyDrawable(fnKeyBgColor(), 6f)
            layoutParams = LinearLayout.LayoutParams(0, dp(28), weight).apply { setMargins(dp(2), 0, dp(2), 0) }
            setOnClickListener { feedback(it); onClick() }
        }
        row.addView(btn("←") { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT) })
        row.addView(btn("↑") { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_UP) })
        row.addView(btn("↓") { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_DOWN) })
        row.addView(btn("→") { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT) })
        row.addView(btn("Всё", 1.15f) { currentInputConnection?.performContextMenuAction(android.R.id.selectAll) })
        row.addView(btn("Копир.", 1.3f) { currentInputConnection?.performContextMenuAction(android.R.id.copy) })
        row.addView(btn("Встав.", 1.3f) { currentInputConnection?.performContextMenuAction(android.R.id.paste) })
        return row
    }

    private fun buildEmojiPanel(): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(cfg.heightDp.coerceAtLeast(210)))
        }
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        emojiList.chunked(8).forEach { chunk ->
            val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            chunk.forEach { e ->
                r.addView(TextView(this).apply {
                    text = e
                    textSize = 23f
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f)
                    setOnClickListener {
                        feedback(it)
                        currentInputConnection?.commitText(e, 1)
                    }
                })
            }
            grid.addView(r)
        }
        scroll.addView(grid)
        wrap.addView(scroll)

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40))
        }
        footer.addView(actionButton("ABC", 1.5f) { page = Page.LETTERS; rebuildUi() })
        footer.addView(actionButton("⌫", 1.2f) { deleteOneChar() })
        wrap.addView(footer)
        return wrap
    }

    private fun buildClipboardPanel(): View {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(cfg.heightDp.coerceAtLeast(210)))
            setPadding(dp(4), dp(4), dp(4), 0)
        }
        val items = KeyboardPrefs.load(this).clipboardHistory
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (items.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Буфер обмена пока пуст"
                setTextColor(subTextColor())
                gravity = Gravity.CENTER
                setPadding(0, dp(36), 0, dp(36))
            })
        } else {
            items.forEach { clip ->
                list.addView(TextView(this).apply {
                    text = clip
                    maxLines = 2
                    textSize = 13f
                    setTextColor(keyTextColor())
                    background = keyDrawable(keyBgColor(), 10f, true)
                    setPadding(dp(12), dp(9), dp(12), dp(9))
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        setMargins(0, 0, 0, dp(5))
                    }
                    setOnClickListener {
                        feedback(it)
                        currentInputConnection?.commitText(clip, 1)
                    }
                })
            }
        }
        scroll.addView(list)
        wrap.addView(scroll)

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40))
        }
        footer.addView(actionButton("ABC", 1.5f) { page = Page.LETTERS; rebuildUi() })
        footer.addView(actionButton("Очистить", 1.5f) {
            KeyboardPrefs.clearClipboard(this)
            rebuildUi()
        })
        wrap.addView(footer)
        return wrap
    }

    private fun buildSimpleRow(keys: List<String>, rowH: Int): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(rowH))
        }
        keys.forEach { k -> row.addView(charKey(k, 1f)) }
        return row
    }

    private fun buildShiftRow(keys: List<String>, rowH: Int): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(rowH))
        }
        val shiftLabel = when {
            page == Page.SYMBOLS -> "=\\<"
            page == Page.SYMBOLS_ALT -> "123"
            capsLock -> "⇪"
            shifted -> "⇧"
            else -> "⇧"
        }
        val shiftBtn = actionButton(shiftLabel, 1.35f, active = (page == Page.LETTERS && (shifted || capsLock))) {
            when (page) {
                Page.SYMBOLS -> page = Page.SYMBOLS_ALT
                Page.SYMBOLS_ALT -> page = Page.SYMBOLS
                else -> {
                    val now = System.currentTimeMillis()
                    if (shifted && now - lastShiftTapMs < 350L) {
                        capsLock = true
                        shifted = true
                    } else if (capsLock) {
                        capsLock = false
                        shifted = false
                    } else {
                        shifted = !shifted
                    }
                    lastShiftTapMs = now
                }
            }
            rebuildUi()
        }
        row.addView(shiftBtn)
        keys.forEach { k -> row.addView(charKey(k, 1f)) }
        row.addView(backspaceButton())
        return row
    }

    private fun buildBottomRow(rowH: Int): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(rowH))
        }
        row.addView(actionButton(if (page == Page.LETTERS) "#!?" else "АБВ", 1.35f) {
            page = if (page == Page.LETTERS) Page.SYMBOLS else Page.LETTERS
            rebuildUi()
        })
        if (cfg.showGlobe && cfg.globeLeft) row.addView(globeButton())
        if (cfg.separateComma && cfg.commaRightOfGlobe) row.addView(charKey(",", 0.85f))

        row.addView(spaceButton())

        if (cfg.separateComma && !cfg.commaRightOfGlobe) row.addView(charKey(",", 0.85f))
        if (cfg.showGlobe && !cfg.globeLeft) row.addView(globeButton())
        row.addView(charKey(".", 0.85f))
        row.addView(enterButton())
        return row
    }

    private fun charKey(raw: String, weight: Float): View {
        val display = if (page == Page.LETTERS && shifted) raw.uppercase() else raw
        val extra = if (cfg.extraSymbols && page == Page.LETTERS) extraMap[raw] else null

        val frame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
            background = keyDrawable(keyBgColor(), 8f, true)
        }
        val tv = TextView(this).apply {
            text = display
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (raw.length > 1) 14f else 19f)
            setTextColor(keyTextColor())
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        frame.addView(tv)

        if (extra != null) {
            val hint = TextView(this).apply {
                text = extra
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                setTextColor(subTextColor())
                setPadding(0, dp(2), dp(4), 0)
                layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END)
            }
            frame.addView(hint)
        }

        var longPressed = false
        val longRunnable = Runnable {
            if (extra != null) {
                longPressed = true
                showPreview(frame, extra)
                commitChar(extra)
            }
        }
        frame.setOnTouchListener { v, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    longPressed = false
                    feedback(v)
                    showPreview(v, display)
                    if (extra != null) mainHandler.postDelayed(longRunnable, 340L)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    mainHandler.removeCallbacks(longRunnable)
                    dismissPreview()
                    if (!longPressed) {
                        commitChar(display)
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    mainHandler.removeCallbacks(longRunnable)
                    dismissPreview()
                    true
                }
                else -> false
            }
        }
        return frame
    }

    private fun actionButton(label: String, weight: Float, active: Boolean = false, onClick: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (label.length > 2) 12.5f else 16f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(if (active) Color.WHITE else keyTextColor())
            background = keyDrawable(if (active) accentColor() else fnKeyBgColor(), 8f, true)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
            setOnClickListener { feedback(it); onClick() }
        }

    private fun globeButton(): TextView = actionButton("🌐", 0.95f) { toggleLanguage() }

    private fun enterButton(): TextView {
        val label = when (currentImeAction) {
            EditorInfo.IME_ACTION_SEARCH -> "🔍"
            EditorInfo.IME_ACTION_SEND -> "➤"
            EditorInfo.IME_ACTION_NEXT -> "⇥"
            EditorInfo.IME_ACTION_GO -> "→"
            else -> "↵"
        }
        return actionButton(label, 1.35f, active = true) {
            val ic = currentInputConnection ?: return@actionButton
            if (currentImeAction == EditorInfo.IME_ACTION_DONE) {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            } else {
                ic.performEditorAction(currentImeAction)
            }
            lastWordBuffer.setLength(0)
        }
    }

    private fun backspaceButton(): View {
        val tv = TextView(this).apply {
            text = "⌫"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            gravity = Gravity.CENTER
            setTextColor(keyTextColor())
            background = keyDrawable(fnKeyBgColor(), 8f, true)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.35f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
        }
        var downX = 0f
        var swipedWord = false
        tv.setOnTouchListener { v, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.x
                    swipedWord = false
                    feedback(v)
                    deleteOneChar()
                    startRepeat()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (cfg.backspaceWordSwipe && !swipedWord && (downX - ev.x) > dp(28)) {
                        swipedWord = true
                        stopRepeat()
                        deletePreviousWord()
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopRepeat()
                    true
                }
                else -> false
            }
        }
        return tv
    }

    private fun spaceButton(): View {
        val label = if (cfg.langRu && cfg.langEn) {
            if (cfg.activeLang == "en") "‹ English ›" else "‹ Русский ›"
        } else if (cfg.activeLang == "en") "English" else "Русский"

        val tv = TextView(this).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            gravity = Gravity.CENTER
            setTextColor(subTextColor())
            background = keyDrawable(keyBgColor(), 8f, true)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 3.6f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
        }
        var downX = 0f
        var lastMoveX = 0f
        var movedCursor = false
        tv.setOnTouchListener { v, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.x
                    lastMoveX = ev.x
                    movedCursor = false
                    feedback(v)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dxTotal = ev.x - downX
                    val step = ev.x - lastMoveX
                    if (cfg.cursorSwipe && abs(step) >= dp(14)) {
                        movedCursor = true
                        sendDownUpKeyEvents(if (step > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT)
                        lastMoveX = ev.x
                    } else if (!cfg.cursorSwipe && cfg.spaceLangSwipe && abs(dxTotal) >= dp(36)) {
                        movedCursor = true
                        toggleLanguage()
                        downX = ev.x
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!movedCursor) {
                        commitChar(" ")
                    }
                    true
                }
                else -> false
            }
        }
        return tv
    }

    private fun startRepeat() {
        stopRepeat()
        val r = object : Runnable {
            override fun run() {
                deleteOneChar()
                mainHandler.postDelayed(this, 65L)
            }
        }
        repeatRunnable = r
        mainHandler.postDelayed(r, 380L)
    }

    private fun stopRepeat() {
        repeatRunnable?.let { mainHandler.removeCallbacks(it) }
        repeatRunnable = null
    }

    private fun commitChar(s: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(s, 1)
        if (s == " " || s == "\n") {
            lastWordBuffer.setLength(0)
        } else if (cfg.learnWords && !isPasswordField && s.length == 1) {
            lastWordBuffer.append(s)
        }
        if (shifted && !capsLock && page == Page.LETTERS) {
            shifted = false
            rebuildUi()
        }
    }

    private fun deleteOneChar() {
        val ic = currentInputConnection ?: return
        val sel = ic.getSelectedText(0)
        if (!sel.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
        if (lastWordBuffer.isNotEmpty()) lastWordBuffer.deleteCharAt(lastWordBuffer.lastIndex)
    }

    private fun deletePreviousWord() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(40, 0)?.toString() ?: return
        if (before.isEmpty()) return
        var i = before.length
        while (i > 0 && before[i - 1].isWhitespace()) i--
        while (i > 0 && !before[i - 1].isWhitespace()) i--
        ic.deleteSurroundingText(before.length - i, 0)
    }

    private fun toggleLanguage() {
        if (!(cfg.langRu && cfg.langEn)) return
        val next = if (cfg.activeLang == "ru") "en" else "ru"
        cfg = cfg.copy(activeLang = next)
        KeyboardPrefs.setActiveLang(this, next)
        page = Page.LETTERS
        rebuildUi()
    }
}
