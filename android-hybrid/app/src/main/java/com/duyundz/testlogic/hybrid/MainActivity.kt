package com.duyundz.testlogic.hybrid

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject

/**
 * Hybrid Architecture:
 * Native Kotlin View shell (header + tactile haptic quick-control bar)
 * wrapping the hardware-accelerated React web app inside WebView,
 * connected via @JavascriptInterface to the native Kotlin PredictionEngine & RoadLogic.
 */
class MainActivity : Activity() {

    private lateinit var webView: WebView

    inner class TestLogicBridge {
        @JavascriptInterface
        fun predict(tokensCsv: String): String {
            val tokens = parseTokens(tokensCsv)
            val result = PredictionEngine.predict(tokens.map { it.name })
            val json = JSONObject()
            if (result == null) {
                json.put("ready", false)
                json.put("minSessions", PredictionEngine.MIN_SESSIONS)
            } else {
                json.put("ready", true)
                json.put("firstPercent", result.firstPercent)
                json.put("secondPercent", result.secondPercent)
            }
            return json.toString()
        }

        @JavascriptInterface
        fun stats(tokensCsv: String): String {
            val stats = RoadLogic.computeStats(parseTokens(tokensCsv))
            return JSONObject().apply {
                put("total", stats.total)
                put("lowCount", stats.lowCount)
                put("highCount", stats.highCount)
                put("maxLowStreak", stats.maxLowStreak)
                put("maxHighStreak", stats.maxHighStreak)
                put("dragonRuns", stats.dragonRuns)
            }.toString()
        }

        @JavascriptInterface
        fun engineInfo(): String = "Kotlin+WebView Bridge v2.0"

        @JavascriptInterface
        fun hapticTap() {
            runOnUiThread {
                webView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0E14"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            fitsSystemWindows = true
        }

        // Native Kotlin header strip
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#131822"))
            val padH = dp(14)
            val padV = dp(7)
            setPadding(padH, padV, padH, padV)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val badge = TextView(this).apply {
            text = "K+W HYBRID"
            setTextColor(Color.parseColor("#161103"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(3), dp(8), dp(3))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F59E0B"))
                cornerRadius = dp(6).toFloat()
            }
        }

        val title = TextView(this).apply {
            text = "  TestLogic · Kotlin Shell + WebView"
            setTextColor(Color.parseColor("#F3F6FB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val reloadBtn = TextView(this).apply {
            text = "Tải lại"
            setTextColor(Color.parseColor("#93A0B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setPadding(dp(8), dp(4), dp(4), dp(4))
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                webView.reload()
            }
        }

        header.addView(badge)
        header.addView(title)
        header.addView(reloadBtn)

        // Hardware-accelerated WebView loading bundled React app
        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0E14"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                useWideViewPort = true
                loadWithOverviewMode = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
            }
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            addJavascriptInterface(TestLogicBridge(), "TestLogicBridge")
            loadUrl("file:///android_asset/www/index.html")
        }

        // Native Kotlin tactile quick-control bar forwarding keyboard events into WebView
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#131822"))
            setPadding(dp(8), dp(6), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        fun makeActionButton(label: String, colorHex: String, textHex: String, weight: Float, jsKey: String): Button {
            return Button(this).apply {
                text = label
                isAllCaps = false
                setTextColor(Color.parseColor(textHex))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.DEFAULT_BOLD
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(colorHex))
                    cornerRadius = dp(10).toFloat()
                }
                val lp = LinearLayout.LayoutParams(0, dp(38), weight)
                lp.setMargins(dp(3), 0, dp(3), 0)
                layoutParams = lp
                setOnClickListener {
                    it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    dispatchKeyToWeb(jsKey)
                }
            }
        }

        dock.addView(makeActionButton("Native L", "#10B981", "#FFFFFF", 1.15f, "l"))
        dock.addView(makeActionButton("Hoàn tác", "#242D3E", "#E5EBF5", 0.9f, "Backspace"))
        dock.addView(makeActionButton("Dự đoán", "#F59E0B", "#161103", 1.0f, "Enter"))
        dock.addView(makeActionButton("Native H", "#F43F5E", "#FFFFFF", 1.15f, "h"))

        root.addView(header)
        root.addView(webView)
        root.addView(dock)
        setContentView(root)
    }

    private fun dispatchKeyToWeb(key: String) {
        val safeKey = key.replace("'", "")
        webView.evaluateJavascript(
            "window.dispatchEvent(new KeyboardEvent('keydown',{key:'$safeKey',bubbles:true}));",
            null
        )
    }

    private fun parseTokens(csv: String): List<Token> {
        if (csv.isBlank()) return emptyList()
        return csv.split(",").mapNotNull {
            when (it.trim().uppercase()) {
                "L" -> Token.L
                "H" -> Token.H
                else -> null
            }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }
}
