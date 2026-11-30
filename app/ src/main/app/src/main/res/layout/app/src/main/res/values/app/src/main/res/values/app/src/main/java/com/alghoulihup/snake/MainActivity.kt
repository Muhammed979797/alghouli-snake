package com.alghoulihup.snake

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var gameWebView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableFullScreen()
        setContentView(R.layout.activity_main)

        gameWebView = findViewById(R.id.gameWebView)
        setupWebView()

        if (savedInstanceState == null) {
            gameWebView.loadUrl("file:///android_asset/index.html")
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (gameWebView.canGoBack()) {
                    gameWebView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun enableFullScreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        gameWebView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            builtInZoomControls = false
            displayZoomControls = false
            setSupportZoom(false)
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        gameWebView.webViewClient = WebViewClient()
        gameWebView.webChromeClient = WebChromeClient()
        gameWebView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun closeGame() {
            runOnUiThread {
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameWebView.onResume()
        gameWebView.resumeTimers()
        enableFullScreen()
    }

    override fun onPause() {
        gameWebView.onPause()
        gameWebView.pauseTimers()
        super.onPause()
    }

    override fun onDestroy() {
        gameWebView.removeJavascriptInterface("AndroidBridge")
        gameWebView.destroy()
        super.onDestroy()
    }
}
