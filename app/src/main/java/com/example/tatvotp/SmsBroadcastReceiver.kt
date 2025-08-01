package com.example.tatvotp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.phone.SmsRetriever
import java.util.regex.Pattern

class SmsBroadcastReceiver : BroadcastReceiver() {

    private var otpListener: ((String) -> Unit)? = null

    fun setOtpListener(listener: (String) -> Unit) {
        this.otpListener = listener
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (SmsRetriever.SMS_RETRIEVED_ACTION == intent?.action) {
            val extras = intent.extras ?: return
            val status = extras.get(SmsRetriever.EXTRA_STATUS) as? com.google.android.gms.common.api.Status

            if (status?.statusCode == com.google.android.gms.common.api.CommonStatusCodes.SUCCESS) {
                val message = extras.get(SmsRetriever.EXTRA_SMS_MESSAGE) as? String ?: return

                // Extract 4-8 digit OTP using regex
                val pattern = Pattern.compile("\\b\\d{4,8}\\b")
                val matcher = pattern.matcher(message)

                if (matcher.find()) {
                    val otp = matcher.group(0)
                    otpListener?.invoke(otp)
                    Log.d("TatvOtp", "OTP Extracted: $otp")
                }
            } else {
                Log.e("TatvOtp", "SMS retrieval failed: ${status?.statusCode}")
            }
        }
    }
}
