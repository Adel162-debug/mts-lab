package com.example.homepageproject.auth

import android.graphics.Color
import android.os.Bundle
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
import com.example.homepageproject.R
import com.example.homepageproject.KarflexDatabaseHelper
import com.example.homepageproject.util.PasswordUtil
import com.example.homepageproject.util.UiUtils

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: KarflexDatabaseHelper
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnRegister: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_register)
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
        etPhone = findViewById(R.id.etPhone)
        btnRegister = findViewById(R.id.btnRegister)

        UiUtils.bindPasswordToggle(etPassword, findViewById<ImageView>(R.id.ivTogglePassword))

        findViewById<ImageView>(R.id.ivBack).apply {
            visibility = View.VISIBLE
            setOnClickListener { finish() }
        }

        val tvGoLogin = findViewById<TextView>(R.id.tvGoLogin)
        tvGoLogin.text = UiUtils.linkText(
            this,
            getString(R.string.kf_register_to_login),
            getString(R.string.kf_register_to_login_link)
        )
        // Register is always opened from Login, so finishing goes back to the Login page
        tvGoLogin.setOnClickListener { finish() }

        btnRegister.setOnClickListener { attemptRegister() }
        etPhone.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister()
                true
            } else false
        }
    }

    private fun attemptRegister() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()
        // Spaces, dashes and brackets are allowed while typing, they are removed before saving
        val phone = etPhone.text.toString().filter { it.isDigit() || it == '+' }
        val phoneDigits = phone.count { it.isDigit() }

        // 1. all fields must be filled
        if (username.isEmpty() || password.isEmpty() || etPhone.text.toString().trim().isEmpty()) {
            UiUtils.toast(this, getString(R.string.kf_err_all_empty))
            return
        }
        // 2. username must be unique
        if (db.isUsernameTaken(username)) {
            UiUtils.toast(this, getString(R.string.kf_err_username_taken))
            return
        }
        // 3. password at least 6 characters
        if (password.length < 6) {
            UiUtils.toast(this, getString(R.string.kf_err_password_short))
            return
        }
        // 4. phone number at least 10 digits
        if (phoneDigits < 10) {
            UiUtils.toast(this, getString(R.string.kf_err_phone_short))
            return
        }

        val newId = db.registerUser(username, PasswordUtil.hash(password), phone)
        if (newId == -1L) {
            UiUtils.toast(this, getString(R.string.kf_err_register_failed))
            return
        }

        UiUtils.hideKeyboard(this, btnRegister)
        UiUtils.toast(this, getString(R.string.kf_msg_register_success))
        finish() // back to Login Page
    }
}
