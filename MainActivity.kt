package com.cloudplay.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var address: EditText
    private lateinit var status: TextView
    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var originalSystemUi = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 15, 30)
        window.navigationBarColor = Color.rgb(9, 15, 30)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 18)
            setBackgroundColor(Color.rgb(9, 15, 30))
        }

        val title = TextView(this).apply {
            text = "☁  CloudPlay"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Remote Android gaming client · v0.2.0"
            textSize = 14f
            setTextColor(Color.rgb(170, 185, 210))
            setPadding(0, 8, 0, 18)
        }
        root.addView(subtitle, matchWrap())

        address = EditText(this).apply {
            hint = "Paste your cloud Android HTTPS web-client URL"
            setSingleLine(true)
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(14, 8, 14, 8)
            setBackgroundColor(Color.rgb(27, 39, 62))
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
        }
        root.addView(address, LinearLayout.LayoutParams(-1, 54))

        val connect = Button(this).apply {
            text = "CONNECT TO CLOUD PHONE"
            setOnClickListener { connectToServer() }
        }
        val buttonParams = LinearLayout.LayoutParams(-1, 54)
        buttonParams.topMargin = 12
        root.addView(connect, buttonParams)

        status = TextView(this).apply {
            text = "Not connected. A compatible remote Android server and HTTPS web client are required."
            textSize = 13f
            setTextColor(Color.rgb(190, 205, 225))
            setPadding(0, 14, 0, 14)
        }
        root.addView(status, matchWrap())

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view == null) return
                    if (customView != null) {
                        callback?.onCustomViewHidden()
                        return
                    }
                    customView = view
                    customViewCallback = callback
                    originalSystemUi = window.decorView.systemUiVisibility
                    root.visibility = View.GONE
                    addContentView(view, FrameLayout.LayoutParams(-1, -1))
                    window.decorView.systemUiVisibility =
                        (View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
                }

                override fun onHideCustomView() {
                    exitFullscreen()
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val scheme = request?.url?.scheme ?: return true
                    return scheme != "https"
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    status.text = "Web client loaded. Check whether the remote Android session is connected."
                }

                override fun onReceivedError(
                    view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        status.text = "Could not load the cloud web client. Check the URL and connection."
                    }
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))

        val note = TextView(this).apply {
            text = "CloudPlay does not host Android or include MLBB. Use only a trusted HTTPS remote Android web client. Free server time and game compatibility are not guaranteed."
            textSize = 11f
            setTextColor(Color.rgb(145, 160, 185))
            setPadding(0, 12, 0, 0)
        }
        root.addView(note, matchWrap())

        setContentView(root)
    }

    private fun connectToServer() {
        val url = address.text.toString().trim()
        if (url.isBlank()) {
            Toast.makeText(this, "Paste the HTTPS web-client URL first.", Toast.LENGTH_LONG).show()
            return
        }
        if (!url.startsWith("https://")) {
            Toast.makeText(this, "For safety, CloudPlay accepts HTTPS addresses only.", Toast.LENGTH_LONG).show()
            return
        }
        status.text = "Loading remote web client…"
        webView.loadUrl(url)
    }

    private fun exitFullscreen() {
        customView?.let { (it.parent as? android.view.ViewGroup)?.removeView(it) }
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        window.decorView.systemUiVisibility = originalSystemUi
        root.visibility = View.VISIBLE
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (customView != null) {
            exitFullscreen()
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}
