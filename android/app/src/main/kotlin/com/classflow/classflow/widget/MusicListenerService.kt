package com.classflow.classflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.view.View
import android.widget.RemoteViews
import com.classflow.classflow.R
import java.util.Locale

data class MusicWidgetStyle(
    val bgColor: Int = 0x3814161D.toInt(),
    val borderColor: Int = 0x38FFFFFF.toInt(),
    val cornerDp: Int = 26,
    val showArtist: Boolean = true,
    val showCornerBadge: Boolean = true,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val subTextColor: Int = 0xBFFFFFFF.toInt(),
    val bgStyle: String = "none"
)

object MusicWidgetPrefs {
    private const val PREF = "cf_music_widget_prefs"
    private const val K_BG = "bgColor"
    private const val K_BORDER = "borderColor"
    private const val K_CORNER = "cornerDp"
    private const val K_ARTIST = "showArtist"
    private const val K_BADGE = "showCornerBadge"
    private const val K_TEXT = "textColor"
    private const val K_SUB = "subTextColor"
    private const val K_STYLE = "bgStyle"

    fun load(context: Context): MusicWidgetStyle {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val def = MusicWidgetStyle()
        return MusicWidgetStyle(
            bgColor = sp.getInt(K_BG, def.bgColor),
            borderColor = sp.getInt(K_BORDER, def.borderColor),
            cornerDp = sp.getInt(K_CORNER, def.cornerDp).coerceIn(0, 40),
            showArtist = sp.getBoolean(K_ARTIST, def.showArtist),
            showCornerBadge = sp.getBoolean(K_BADGE, def.showCornerBadge),
            textColor = sp.getInt(K_TEXT, def.textColor),
            subTextColor = sp.getInt(K_SUB, def.subTextColor),
            bgStyle = sp.getString(K_STYLE, def.bgStyle) ?: "none"
        )
    }

    fun save(
        context: Context,
        bgColor: Int,
        borderColor: Int,
        cornerDp: Int,
        showArtist: Boolean,
        showCornerBadge: Boolean,
        textColor: Int,
        subTextColor: Int,
        bgStyle: String = "none"
    ) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putInt(K_BG, bgColor)
            .putInt(K_BORDER, borderColor)
            .putInt(K_CORNER, cornerDp.coerceIn(0, 40))
            .putBoolean(K_ARTIST, showArtist)
            .putBoolean(K_BADGE, showCornerBadge)
            .putInt(K_TEXT, textColor)
            .putInt(K_SUB, subTextColor)
            .putString(K_STYLE, bgStyle)
            .apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun renderBgBitmap(context: Context, style: MusicWidgetStyle): Bitmap {
        return WidgetStyleGallery.render(
            context = context,
            bgStyle = style.bgStyle,
            widthDp = 320f,
            heightDp = 92f,
            cornerDp = style.cornerDp,
            fallbackBgColor = style.bgColor,
            borderColor = style.borderColor,
            alphaPercent = 96,
            frosted = ExtraWidgetPrefs.load(context).frostedGlass
        )
    }
}

object MusicWidgetHelper {
    const val ACTION_PREV = "com.classflow.classflow.MUSIC_PREV"
    const val ACTION_PLAY_PAUSE = "com.classflow.classflow.MUSIC_PLAY_PAUSE"
    const val ACTION_NEXT = "com.classflow.classflow.MUSIC_NEXT"
    const val ACTION_LIKE = "com.classflow.classflow.MUSIC_LIKE"
    const val ACTION_DISLIKE = "com.classflow.classflow.MUSIC_DISLIKE"
    const val ACTION_REFRESH = "com.classflow.classflow.MUSIC_REFRESH"
    const val YANDEX_PKG = "ru.yandex.music"

    fun isNotificationAccessEnabled(context: Context): Boolean {
        return try {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: ""
            val cn = ComponentName(context, MusicListenerService::class.java).flattenToString()
            flat.contains(cn) || flat.contains(context.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun openNotificationAccessSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
            } catch (_: Exception) {}
        }
    }

    fun findActiveController(context: Context): MediaController? {
        if (!isNotificationAccessEnabled(context)) return null
        return try {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val cn = ComponentName(context, MusicListenerService::class.java)
            val list = msm.getActiveSessions(cn)
            if (list.isEmpty()) return null
            list.firstOrNull { it.packageName == YANDEX_PKG && it.playbackState?.state == PlaybackState.STATE_PLAYING }
                ?: list.firstOrNull { it.packageName == YANDEX_PKG }
                ?: list.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
                ?: list.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    private fun findCustomAction(
        state: PlaybackState?,
        keywords: List<String>,
        exclude: List<String> = emptyList()
    ): PlaybackState.CustomAction? {
        val actions = state?.customActions ?: return null
        for (a in actions) {
            val hay = (a.action + " " + a.name.toString()).lowercase(Locale.ROOT)
            if (exclude.any { hay.contains(it) }) continue
            if (keywords.any { hay.contains(it) }) return a
        }
        return null
    }

    fun findLikeAction(state: PlaybackState?): PlaybackState.CustomAction? =
        findCustomAction(
            state,
            keywords = listOf("like", "heart", "favorite", "fav", "лайк", "нрав"),
            exclude = listOf("dislike", "unlike", "дизлайк", "не нрав")
        )

    fun findDislikeAction(state: PlaybackState?): PlaybackState.CustomAction? =
        findCustomAction(
            state,
            keywords = listOf("dislike", "ban", "unlike", "дизлайк", "не нрав")
        )

    private fun actionPending(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, WidgetMusic4x1::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, WidgetMusic4x1::class.java))
        if (ids.isEmpty()) return

        val style = MusicWidgetPrefs.load(context)
        val bgBmp = MusicWidgetPrefs.renderBgBitmap(context, style)

        val granted = isNotificationAccessEnabled(context)
        val ctrl = if (granted) findActiveController(context) else null
        val meta = ctrl?.metadata
        val state = ctrl?.playbackState

        val rawTitle = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        val rawArtist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)

        val title = when {
            !granted -> "Яндекс Музыка"
            !rawTitle.isNullOrBlank() -> rawTitle
            else -> "Ничего не играет"
        }
        val artist = when {
            !granted -> "Нажми, чтобы включить доступ"
            !rawArtist.isNullOrBlank() -> rawArtist
            ctrl != null -> "Яндекс Музыка"
            else -> "Включи трек в Яндекс Музыке"
        }
        val isPlaying = state?.state == PlaybackState.STATE_PLAYING
        val likeAct = findLikeAction(state)
        val dislikeAct = findDislikeAction(state)

        val openPi = if (!granted) {
            PendingIntent.getActivity(
                context,
                40100,
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            val launch = context.packageManager.getLaunchIntentForPackage(ctrl?.packageName ?: YANDEX_PKG)
                ?: context.packageManager.getLaunchIntentForPackage(YANDEX_PKG)
            if (launch != null) {
                launch.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                PendingIntent.getActivity(
                    context,
                    40101,
                    launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                actionPending(context, ACTION_REFRESH, 40102)
            }
        }

        for (id in ids) {
            val rv = RemoteViews(context.packageName, R.layout.widget_music_4x1)
            rv.setImageViewBitmap(R.id.wmus_bg, bgBmp)
            rv.setTextViewText(R.id.wmus_title, title)
            rv.setTextColor(R.id.wmus_title, style.textColor)
            rv.setTextViewText(R.id.wmus_artist, artist)
            rv.setTextColor(R.id.wmus_artist, style.subTextColor)
            rv.setViewVisibility(R.id.wmus_artist, if (style.showArtist) View.VISIBLE else View.GONE)
            rv.setViewVisibility(R.id.wmus_badge, if (style.showCornerBadge) View.VISIBLE else View.GONE)
            rv.setImageViewResource(R.id.wmus_play, if (isPlaying) R.drawable.cf_ic_pause else R.drawable.cf_ic_play)
            rv.setInt(R.id.wmus_prev, "setColorFilter", style.textColor)
            rv.setInt(R.id.wmus_play, "setColorFilter", style.textColor)
            rv.setInt(R.id.wmus_next, "setColorFilter", style.textColor)
            rv.setInt(R.id.wmus_like, "setColorFilter", style.textColor)
            rv.setInt(R.id.wmus_dislike, "setColorFilter", style.subTextColor)

            rv.setOnClickPendingIntent(R.id.wmus_text_area, openPi)
            rv.setOnClickPendingIntent(R.id.wmus_badge, openPi)
            rv.setOnClickPendingIntent(R.id.wmus_prev, actionPending(context, ACTION_PREV, 40201))
            rv.setOnClickPendingIntent(R.id.wmus_play, actionPending(context, ACTION_PLAY_PAUSE, 40202))
            rv.setOnClickPendingIntent(R.id.wmus_next, actionPending(context, ACTION_NEXT, 40203))

            if (likeAct != null) {
                rv.setViewVisibility(R.id.wmus_like, View.VISIBLE)
                rv.setOnClickPendingIntent(R.id.wmus_like, actionPending(context, ACTION_LIKE, 40204))
            } else {
                rv.setViewVisibility(R.id.wmus_like, View.GONE)
            }

            if (dislikeAct != null) {
                rv.setViewVisibility(R.id.wmus_dislike, View.VISIBLE)
                rv.setOnClickPendingIntent(R.id.wmus_dislike, actionPending(context, ACTION_DISLIKE, 40205))
            } else {
                rv.setViewVisibility(R.id.wmus_dislike, View.GONE)
            }

            mgr.updateAppWidget(id, rv)
        }
    }
}

class WidgetMusic4x1 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        MusicWidgetHelper.updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val act = intent.action ?: return
        if (act !in setOf(
                MusicWidgetHelper.ACTION_PREV,
                MusicWidgetHelper.ACTION_PLAY_PAUSE,
                MusicWidgetHelper.ACTION_NEXT,
                MusicWidgetHelper.ACTION_LIKE,
                MusicWidgetHelper.ACTION_DISLIKE,
                MusicWidgetHelper.ACTION_REFRESH
            )
        ) return

        if (!MusicWidgetHelper.isNotificationAccessEnabled(context)) {
            MusicWidgetHelper.openNotificationAccessSettings(context)
            return
        }

        val ctrl = MusicWidgetHelper.findActiveController(context)
        if (ctrl == null) {
            val launch = context.packageManager.getLaunchIntentForPackage(MusicWidgetHelper.YANDEX_PKG)
            if (launch != null) {
                launch.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(launch)
            }
            return
        }

        when (act) {
            MusicWidgetHelper.ACTION_PREV -> ctrl.transportControls.skipToPrevious()
            MusicWidgetHelper.ACTION_NEXT -> ctrl.transportControls.skipToNext()
            MusicWidgetHelper.ACTION_PLAY_PAUSE -> {
                if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) {
                    ctrl.transportControls.pause()
                } else {
                    ctrl.transportControls.play()
                }
            }
            MusicWidgetHelper.ACTION_LIKE -> {
                val a = MusicWidgetHelper.findLikeAction(ctrl.playbackState)
                if (a != null) ctrl.transportControls.sendCustomAction(a, null)
            }
            MusicWidgetHelper.ACTION_DISLIKE -> {
                val a = MusicWidgetHelper.findDislikeAction(ctrl.playbackState)
                if (a != null) ctrl.transportControls.sendCustomAction(a, null)
            }
        }
        MusicWidgetHelper.updateAll(context)
    }
}

class MusicListenerService : NotificationListenerService() {
    private var msm: MediaSessionManager? = null
    private var currentCtrl: MediaController? = null

    private val ctrlCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            MusicWidgetHelper.updateAll(this@MusicListenerService)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            MusicWidgetHelper.updateAll(this@MusicListenerService)
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { list ->
        bindBest(list)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            msm = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val cn = ComponentName(this, MusicListenerService::class.java)
            msm?.addOnActiveSessionsChangedListener(sessionsListener, cn)
            bindBest(msm?.getActiveSessions(cn))
        } catch (_: Exception) {}
        MusicWidgetHelper.updateAll(this)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            currentCtrl?.unregisterCallback(ctrlCallback)
            msm?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {}
        currentCtrl = null
    }

    private fun bindBest(list: List<MediaController>?) {
        val next = list?.firstOrNull {
            it.packageName == MusicWidgetHelper.YANDEX_PKG && it.playbackState?.state == PlaybackState.STATE_PLAYING
        }
            ?: list?.firstOrNull { it.packageName == MusicWidgetHelper.YANDEX_PKG }
            ?: list?.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: list?.firstOrNull()

        if (next?.sessionToken != currentCtrl?.sessionToken) {
            try {
                currentCtrl?.unregisterCallback(ctrlCallback)
            } catch (_: Exception) {}
            currentCtrl = next
            try {
                currentCtrl?.registerCallback(ctrlCallback)
            } catch (_: Exception) {}
        }
        MusicWidgetHelper.updateAll(this)
    }
}
