package com.example.homepageproject.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.homepageproject.R
import com.example.homepageproject.KarflexDatabaseHelper
import com.example.homepageproject.model.User
import com.example.homepageproject.util.PasswordUtil
import com.example.homepageproject.util.SmsHelper
import com.example.homepageproject.util.UiUtils

class LoginActivity : AppCompatActivity() {

    private lateinit var db: KarflexDatabaseHelper
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: AppCompatButton

    // User that passed validation and is waiting for the SMS / notification permission answer
    private var pendingUser: User? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            // Granted or not, continue: SmsHelper falls back to the notification copy
            pendingUser?.let { sendOtpAndOpenOtpPage(it) }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        db = KarflexDatabaseHelper(this)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)

        UiUtils.bindPasswordToggle(etPassword, findViewById<ImageView>(R.id.ivTogglePassword))

        val tvGoRegister = findViewById<TextView>(R.id.tvGoRegister)
        tvGoRegister.text = UiUtils.linkText(
            this,
            getString(R.string.kf_login_to_register),
            getString(R.string.kf_login_to_register_link)
        )
        tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener { attemptLogin() }
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }
    }

    private fun attemptLogin() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        if (username.isEmpty()) {
            UiUtils.toast(this, getString(R.string.kf_err_username_empty))
            return
        }
        if (password.isEmpty()) {
            UiUtils.toast(this, getString(R.string.kf_err_password_empty))
            return
        }

        val user = db.getUserByUsername(username)
        if (user == null) {
            UiUtils.toast(this, getString(R.string.kf_err_user_not_found))
            return
        }
        if (user.passwordHash != PasswordUtil.hash(password)) {
            UiUtils.toast(this, getString(R.string.kf_err_wrong_password))
            return
        }

        UiUtils.hideKeyboard(this, btnLogin)
        pendingUser = user
        requestPermissionsThenSendOtp(user)
    }

    private fun requestPermissionsThenSendOtp(user: User) {
        val missing = listOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.POST_NOTIFICATIONS
        ).filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) sendOtpAndOpenOtpPage(user)
        else permissionLauncher.launch(missing.toTypedArray())
    }

    private fun sendOtpAndOpenOtpPage(user: User) {
        val otp = SmsHelper.generateOtp()
        val smsSent = SmsHelper.sendOtp(this, user.phoneNumber, otp)

        if (smsSent) {
            UiUtils.toast(this, getString(R.string.kf_msg_otp_sent, user.phoneNumber))
        } else if (SmsHelper.SHOW_LOCAL_COPY) {
            UiUtils.toast(this, getString(R.string.kf_msg_otp_sms_failed))
        }

        startActivity(Intent(this, OtpActivity::class.java).apply {
            putExtra(OtpActivity.EXTRA_USER_ID, user.userId)
            putExtra(OtpActivity.EXTRA_USERNAME, user.username)
            putExtra(OtpActivity.EXTRA_PHONE, user.phoneNumber)
            putExtra(OtpActivity.EXTRA_OTP, otp)
        })
        pendingUser = null
        etPassword.text.clear()
    }
}
