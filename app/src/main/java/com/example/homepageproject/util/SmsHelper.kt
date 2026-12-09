package com.example.homepageproject.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.app.Notification
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.homepageproject.R
import java.security.SecureRandom

/**
 * Everything about the OTP code: generate it, normalize the phone number, send it by SMS.
 *
 * Why it works for ANY phone number:
 *  1. The number is normalized first (0812..., 812..., 62812..., +62812... all become +62812...),
 *     so SmsManager always gets a valid international number instead of the raw text the user typed.
 *  2. The number comes from the database (the number the user registered), nothing is hardcoded.
 *  3. If the real SMS cannot arrive (emulator, no SIM, no credit, permission denied),
 *     a local notification that looks like the SMS is shown, so the OTP page can still be completed.
 *     Set SHOW_LOCAL_COPY = false if you only want the real SMS (e.g. for the final demo on a real phone).
 */
object SmsHelper {

    /** Turn this off to disable the notification copy of the SMS. */
    const val SHOW_LOCAL_COPY = true

    private const val TAG = "SmsHelper"
    private const val CHANNEL_ID = "karflex_otp"
    private const val NOTIFICATION_ID = 4821
    private const val DEFAULT_COUNTRY_CODE = "+62"

    /** Four random digits, leading zeros allowed ("0042" is a valid code). */
    fun generateOtp(): String = "%04d".format(SecureRandom().nextInt(10_000))

    /** Example: "0812-3456-7890", "812 3456 7890", "62812 3456 7890" and "+62 812 3456 7890" all become "+6281234567890". */
    fun normalizePhone(raw: String): String {
        val cleaned = raw.filter { it.isDigit() || it == '+' }
        return when {
            cleaned.startsWith("+") -> "+" + cleaned.drop(1).filter { it.isDigit() }
            cleaned.startsWith("00") -> "+" + cleaned.drop(2)
            cleaned.startsWith("0") -> DEFAULT_COUNTRY_CODE + cleaned.drop(1)
            cleaned.startsWith("62") -> "+" + cleaned
            else -> DEFAULT_COUNTRY_CODE + cleaned
        }
    }

    /**
     * Sends the OTP. Returns true if the SMS was handed to the phone's SMS service
     * (false if permission is missing or sending threw an error).
     */
    fun sendOtp(context: Context, rawPhone: String, otp: String): Boolean {
        val message = context.getString(R.string.kf_sms_text, otp)
        var smsSent = false

        val hasSmsPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasSmsPermission) {
            try {
                val smsManager = context.getSystemService(SmsManager::class.java)
                val destination = normalizePhone(rawPhone)
                if (smsManager != null && destination.length > 4) {
                    val parts = smsManager.divideMessage(message)
                    if (parts.size > 1) {
                        smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
                    } else {
                        smsManager.sendTextMessage(destination, null, message, null, null)
                    }
                    smsSent = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send SMS", e)
            }
        }

        if (SHOW_LOCAL_COPY) showLocalCopy(context, message)
        return smsSent
    }

    private fun showLocalCopy(context: Context, message: String) {
        try {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.kf_notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
            val notification = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(context.getString(R.string.kf_notif_title))
                .setContentText(message)
                .setStyle(Notification.BigTextStyle().bigText(message))
                .setAutoCancel(true)
                .build()
            // Does nothing (no crash) if the user denied the notification permission.
            manager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification", e)
        }
    }
}
