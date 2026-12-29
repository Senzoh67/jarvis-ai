
package com.jarvis.mk3

import android.app.Activity
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView

    private val jarvisUrl =
        "https://senzoh67.github.io/jarvis-ai/web/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode =
                WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {

                val uri = request.url

                val trustedPage =
                    uri.scheme == "https" &&
                    uri.host == "senzoh67.github.io" &&
                    uri.path?.startsWith(
                        "/jarvis-ai/web/"
                    ) == true

                return !trustedPage
            }
        }

        setContentView(webView)

        webView.loadUrl(jarvisUrl)
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
