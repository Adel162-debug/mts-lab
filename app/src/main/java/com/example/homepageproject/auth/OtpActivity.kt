package com.example.homepageproject.auth

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.homepageproject.MainActivity
import com.example.homepageproject.R
import com.example.homepageproject.util.SessionManager
import com.example.homepageproject.util.SmsHelper
import com.example.homepageproject.util.UiUtils

class OtpActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_USERNAME = "extra_username"
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_OTP = "extra_otp"
        private const val RESEND_COOLDOWN_MS = 30_000L
    }

    private lateinit var etOtp: EditText
    private lateinit var btnVerify: AppCompatButton
    private lateinit var tvResend: TextView

    private var userId = -1
    private var username = ""
    private var phone = ""
    private var currentOtp = ""
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_otp)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        userId = intent.getIntExtra(EXTRA_USER_ID, -1)
        username = intent.getStringExtra(EXTRA_USERNAME) ?: ""
        phone = intent.getStringExtra(EXTRA_PHONE) ?: ""
        currentOtp = intent.getStringExtra(EXTRA_OTP) ?: ""

        etOtp = findViewById(R.id.etOtp)
        btnVerify = findViewById(R.id.btnVerify)
        tvResend = findViewById(R.id.tvResend)

        // Lock icon instead of the car on this page + back arrow
        findViewById<ImageView>(R.id.ivHeroIcon).setImageResource(R.drawable.ic_kf_lock_big)
        findViewById<ImageView>(R.id.ivBack).apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }

        findViewById<TextView>(R.id.tvOtpSubtitle).text = getString(R.string.kf_otp_subtitle, phone)

        btnVerify.setOnClickListener { verifyOtp() }
        etOtp.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verifyOtp()
                true
            } else false
        }

        startResendCooldown()
    }

    private fun verifyOtp() {
        val input = etOtp.text.toString().trim()

        if (input.isEmpty()) {
            UiUtils.toast(this, getString(R.string.kf_err_otp_empty))
            return
        }
        if (input != currentOtp) {
            UiUtils.toast(this, getString(R.string.kf_err_otp_invalid))
            return
        }

        UiUtils.hideKeyboard(this, btnVerify)
        SessionManager.saveUser(this, userId, username, phone)

        // Go to Home Page and clear Login/OTP from the back stack
        startActivity(Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_USER_ID, userId)
            putExtra(EXTRA_USERNAME, username)
            putExtra(EXTRA_PHONE, phone)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun resendOtp() {
        currentOtp = SmsHelper.generateOtp()
        val smsSent = SmsHelper.sendOtp(this, phone, currentOtp)
        etOtp.text.clear()
        if (smsSent) {
            UiUtils.toast(this, getString(R.string.kf_msg_otp_sent, phone))
        } else if (SmsHelper.SHOW_LOCAL_COPY) {
            UiUtils.toast(this, getString(R.string.kf_msg_otp_sms_failed))
        }
        startResendCooldown()
    }

    private fun showResendLink() {
        tvResend.text = UiUtils.linkText(
            this,
            getString(R.string.kf_otp_resend),
            getString(R.string.kf_otp_resend_link)
        )
        tvResend.isEnabled = true
        tvResend.setOnClickListener { resendOtp() }
    }

    private fun startResendCooldown() {
        timer?.cancel()
        tvResend.isEnabled = false
        tvResend.setOnClickListener(null)
        timer = object : CountDownTimer(RESEND_COOLDOWN_MS, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = ((millisUntilFinished + 999) / 1000).toInt()
                tvResend.text = getString(R.string.kf_otp_resend_wait, seconds)
            }

            override fun onFinish() = showResendLink()
        }.start()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
