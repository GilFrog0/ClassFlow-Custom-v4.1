package com.classflow.classflow.keyboard

import android.content.Context
import org.json.JSONArray

object KeyboardPrefs {
    private const val PREFS = "classflow_kb_prefs"

    data class Config(
        val langRu: Boolean = true,
        val langEn: Boolean = true,
        val activeLang: String = "ru",
        val numberRow: Boolean = true,
        val editorToolbar: Boolean = false,
        val extraSymbols: Boolean = false,
        val keyPreview: Boolean = true,
        val cursorSwipe: Boolean = true,
        val showGlobe: Boolean = true,
        val globeLeft: Boolean = true,
        val separateComma: Boolean = true,
        val commaRightOfGlobe: Boolean = true,
        val haptic: Boolean = true,
        val sound: Boolean = false,
        val spaceLangSwipe: Boolean = true,
        val backspaceWordSwipe: Boolean = true,
        val suggestionBar: Boolean = true,
        val clipboardEnabled: Boolean = true,
        val learnWords: Boolean = true,
        val blockProfanity: Boolean = false,
        val heightDp: Int = 256,
        val bottomPaddingDp: Int = 8,
        val keyAlphaPercent: Int = 88,
        val themeId: String = "dark",
        val customPhotoPath: String = "",
        val animEffect: String = "none", // none | snow | leaves | rain
        val customWords: List<String> = emptyList(),
        val blacklist: List<String> = emptyList(),
        val clipboardHistory: List<String> = emptyList()
    )

    fun load(context: Context): Config {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Config(
            langRu = p.getBoolean("langRu", true),
            langEn = p.getBoolean("langEn", true),
            activeLang = p.getString("activeLang", "ru") ?: "ru",
            numberRow = p.getBoolean("numberRow", true),
            editorToolbar = p.getBoolean("editorToolbar", false),
            extraSymbols = p.getBoolean("extraSymbols", false),
            keyPreview = p.getBoolean("keyPreview", true),
            cursorSwipe = p.getBoolean("cursorSwipe", true),
            showGlobe = p.getBoolean("showGlobe", true),
            globeLeft = p.getBoolean("globeLeft", true),
            separateComma = p.getBoolean("separateComma", true),
            commaRightOfGlobe = p.getBoolean("commaRightOfGlobe", true),
            haptic = p.getBoolean("haptic", true),
            sound = p.getBoolean("sound", false),
            spaceLangSwipe = p.getBoolean("spaceLangSwipe", true),
            backspaceWordSwipe = p.getBoolean("backspaceWordSwipe", true),
            suggestionBar = p.getBoolean("suggestionBar", true),
            clipboardEnabled = p.getBoolean("clipboardEnabled", true),
            learnWords = p.getBoolean("learnWords", true),
            blockProfanity = p.getBoolean("blockProfanity", false),
            heightDp = p.getInt("heightDp", 256).coerceIn(210, 340),
            bottomPaddingDp = p.getInt("bottomPaddingDp", 8).coerceIn(0, 36),
            keyAlphaPercent = p.getInt("keyAlphaPercent", 88).coerceIn(35, 100),
            themeId = p.getString("themeId", "dark") ?: "dark",
            customPhotoPath = p.getString("customPhotoPath", "") ?: "",
            animEffect = p.getString("animEffect", "none") ?: "none",
            customWords = readStringList(p.getString("customWordsJson", null)),
            blacklist = readStringList(p.getString("blacklistJson", null)),
            clipboardHistory = readStringList(p.getString("clipboardJson", null))
        )
    }

    fun saveFromMap(context: Context, map: Map<String, Any?>) {
        val ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        (map["langRu"] as? Boolean)?.let { ed.putBoolean("langRu", it) }
        (map["langEn"] as? Boolean)?.let { ed.putBoolean("langEn", it) }
        (map["activeLang"] as? String)?.let { ed.putString("activeLang", it) }
        (map["numberRow"] as? Boolean)?.let { ed.putBoolean("numberRow", it) }
        (map["editorToolbar"] as? Boolean)?.let { ed.putBoolean("editorToolbar", it) }
        (map["extraSymbols"] as? Boolean)?.let { ed.putBoolean("extraSymbols", it) }
        (map["keyPreview"] as? Boolean)?.let { ed.putBoolean("keyPreview", it) }
        (map["cursorSwipe"] as? Boolean)?.let { ed.putBoolean("cursorSwipe", it) }
        (map["showGlobe"] as? Boolean)?.let { ed.putBoolean("showGlobe", it) }
        (map["globeLeft"] as? Boolean)?.let { ed.putBoolean("globeLeft", it) }
        (map["separateComma"] as? Boolean)?.let { ed.putBoolean("separateComma", it) }
        (map["commaRightOfGlobe"] as? Boolean)?.let { ed.putBoolean("commaRightOfGlobe", it) }
        (map["haptic"] as? Boolean)?.let { ed.putBoolean("haptic", it) }
        (map["sound"] as? Boolean)?.let { ed.putBoolean("sound", it) }
        (map["spaceLangSwipe"] as? Boolean)?.let { ed.putBoolean("spaceLangSwipe", it) }
        (map["backspaceWordSwipe"] as? Boolean)?.let { ed.putBoolean("backspaceWordSwipe", it) }
        (map["suggestionBar"] as? Boolean)?.let { ed.putBoolean("suggestionBar", it) }
        (map["clipboardEnabled"] as? Boolean)?.let { ed.putBoolean("clipboardEnabled", it) }
        (map["learnWords"] as? Boolean)?.let { ed.putBoolean("learnWords", it) }
        (map["blockProfanity"] as? Boolean)?.let { ed.putBoolean("blockProfanity", it) }
        (map["heightDp"] as? Number)?.let { ed.putInt("heightDp", it.toInt().coerceIn(210, 340)) }
        (map["bottomPaddingDp"] as? Number)?.let { ed.putInt("bottomPaddingDp", it.toInt().coerceIn(0, 36)) }
        (map["keyAlphaPercent"] as? Number)?.let { ed.putInt("keyAlphaPercent", it.toInt().coerceIn(35, 100)) }
        (map["themeId"] as? String)?.let { ed.putString("themeId", it) }
        (map["customPhotoPath"] as? String)?.let { ed.putString("customPhotoPath", it) }
        (map["animEffect"] as? String)?.let { ed.putString("animEffect", it) }
        (map["customWords"] as? List<*>)?.let {
            ed.putString("customWordsJson", writeStringList(it.mapNotNull { w -> w?.toString() }))
        }
        (map["blacklist"] as? List<*>)?.let {
            ed.putString("blacklistJson", writeStringList(it.mapNotNull { w -> w?.toString() }))
        }
        ed.apply()
    }

    fun toMap(c: Config): Map<String, Any> = mapOf(
        "langRu" to c.langRu,
        "langEn" to c.langEn,
        "activeLang" to c.activeLang,
        "numberRow" to c.numberRow,
        "editorToolbar" to c.editorToolbar,
        "extraSymbols" to c.extraSymbols,
        "keyPreview" to c.keyPreview,
        "cursorSwipe" to c.cursorSwipe,
        "showGlobe" to c.showGlobe,
        "globeLeft" to c.globeLeft,
        "separateComma" to c.separateComma,
        "commaRightOfGlobe" to c.commaRightOfGlobe,
        "haptic" to c.haptic,
        "sound" to c.sound,
        "spaceLangSwipe" to c.spaceLangSwipe,
        "backspaceWordSwipe" to c.backspaceWordSwipe,
        "suggestionBar" to c.suggestionBar,
        "clipboardEnabled" to c.clipboardEnabled,
        "learnWords" to c.learnWords,
        "blockProfanity" to c.blockProfanity,
        "heightDp" to c.heightDp,
        "bottomPaddingDp" to c.bottomPaddingDp,
        "keyAlphaPercent" to c.keyAlphaPercent,
        "themeId" to c.themeId,
        "customPhotoPath" to c.customPhotoPath,
        "animEffect" to c.animEffect,
        "customWords" to c.customWords,
        "blacklist" to c.blacklist
    )

    fun setActiveLang(context: Context, lang: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("activeLang", lang).apply()
    }

    fun pushClipboard(context: Context, text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || clean.length > 500) return
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val list = readStringList(p.getString("clipboardJson", null)).toMutableList()
        list.remove(clean)
        list.add(0, clean)
        while (list.size > 15) list.removeAt(list.lastIndex)
        p.edit().putString("clipboardJson", writeStringList(list)).apply()
    }

    fun clearClipboard(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("clipboardJson", "[]").apply()
    }

    fun clearCustomWords(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("customWordsJson", "[]").apply()
    }

    private fun readStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotEmpty() } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }
}
