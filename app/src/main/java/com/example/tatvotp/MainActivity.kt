package com.example.tatvotp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.example.tatvotp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var smsReceiver: SmsBroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setup view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configure WebView
        setupWebView()

        // Start listening for SMS
        startSmsListener()
    }

    private fun setupWebView() {
        val webView = binding.webview
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true
        webView.loadUrl("https://your-otp-page.com") // TODO: Replace with your URL
    }

    private fun startSmsListener() {
        smsReceiver = SmsBroadcastReceiver().apply {
            setOtpListener { otp ->
                runOnUiThread {
                    Log.d("TatvOtp", "Received OTP: $otp")

                    // Inject OTP into WebView (⚠️ Update the JS logic based on your site's field)
                    binding.webview.evaluateJavascript(
                        "document.querySelector('input[type=number]').value='$otp';",
                        null
                    )
                }
            }
        }

        // Register the BroadcastReceiver (runtime registration is safe without exported flag)
        val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        registerReceiver(smsReceiver, intentFilter,Context.RECEIVER_NOT_EXPORTED)

        // Start the SMS Retriever
        SmsRetriever.getClient(this).startSmsRetriever()
            .addOnSuccessListener {
                Log.d("TatvOtp", "SMS Retriever started successfully.")
            }
            .addOnFailureListener {
                Log.e("TatvOtp", "Failed to start SMS Retriever", it)
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(smsReceiver)
    }
}
