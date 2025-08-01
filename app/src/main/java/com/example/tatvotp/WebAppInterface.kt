package com.example.tatvotp

import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebView

class WebAppInterface(private val context: Context, private val webView: WebView) {

    @JavascriptInterface
    fun autofillOTP(otp: String) {
        webView.evaluateJavascript("document.getElementById('otp-input').value='$otp';", null)
    }
}
