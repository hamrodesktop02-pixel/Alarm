package com.example.alarmapp

import android.content.Context
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.*
import androidx.core.content.ContextCompat

// Custom overlay view to show alarm UI and play YouTube or radio
class AlarmOverlayView(
    context: Context,
    private val type: String,
    private val onStop: () -> Unit
) : FrameLayout(context) {

    private var mediaPlayer: MediaPlayer? = null
    private var webView: WebView? = null

    init {
        setBackgroundColor(Color.parseColor("#CC000000"))
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }

        val title = TextView(context).apply {
            text = "Alarm Ringing!"
            textSize = 26f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 32)
            gravity = Gravity.CENTER
        }
        layout.addView(title)

        if (type == "YOUTUBE") {
            webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.pluginState = WebSettings.PluginState.ON
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                loadUrl("https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=1")
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 800)
            }
            layout.addView(webView)
        } else {
            val radioLabel = TextView(context).apply {
                text = "Playing Radio Stream"
                textSize = 20f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }
            layout.addView(radioLabel)

            mediaPlayer = MediaPlayer().apply {
                setDataSource("https://icecast.radiofrance.fr/fip-hifi.aac")
                setAudioStreamType(android.media.AudioManager.STREAM_MUSIC)
                isLooping = true
                setOnPreparedListener { start() }
                prepareAsync()
            }
        }

        val stopButton = Button(context).apply {
            text = "Stop Alarm"
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_red_dark))
            setTextColor(Color.WHITE)
            setPadding(0, 32, 0, 0)
            setOnClickListener {
                onStop()
            }
        }
        layout.addView(stopButton)

        addView(layout)
    }

    fun start(type: String) {
        // Already handled in init
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        webView?.loadUrl("about:blank")
    }
}
